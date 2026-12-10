package com.cs348.injurytracker.dao;

import com.cs348.injurytracker.model.InjuryRow;
import com.cs348.injurytracker.model.ReportFilter;
import com.cs348.injurytracker.model.ReportGroup;
import com.cs348.injurytracker.model.ReportResponse;
import com.cs348.injurytracker.model.ReportStats;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ReportDao {

    // same aliases as InjuryDao.BASE_SELECT so the WHERE clause works on both
    private static final String FILTER_FROM = """
            FROM injuries i
            JOIN athletes a ON a.athlete_id = i.athlete_id
            JOIN teams t ON t.team_id = a.team_id
            JOIN sports s ON s.sport_id = t.sport_id
            JOIN injury_types it ON it.injury_type_id = i.injury_type_id
            """;

    private static final String DAYS_OUT =
            "DATEDIFF(COALESCE(i.date_cleared, CURDATE()), i.date_occurred)";

    private final JdbcTemplate jdbc;

    public ReportDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private record Where(String sql, List<Object> params) {
    }

    // builds the WHERE clause from whichever filters were filled in. values go in
    // as ? parameters, never pasted into the string.
    private Where buildWhere(ReportFilter filter) {
        List<String> conditions = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        if (filter.dateFrom() != null) {
            conditions.add("i.date_occurred >= ?");
            params.add(Date.valueOf(filter.dateFrom()));
        }
        if (filter.dateTo() != null) {
            conditions.add("i.date_occurred <= ?");
            params.add(Date.valueOf(filter.dateTo()));
        }
        if (filter.sportId() != null) {
            conditions.add("s.sport_id = ?");
            params.add(filter.sportId());
        }
        if (filter.teamId() != null) {
            conditions.add("t.team_id = ?");
            params.add(filter.teamId());
        }
        if (filter.bodyPartId() != null) {
            conditions.add("i.body_part_id = ?");
            params.add(filter.bodyPartId());
        }
        if (filter.injuryTypeId() != null) {
            conditions.add("i.injury_type_id = ?");
            params.add(filter.injuryTypeId());
        }
        if (filter.minSeverity() != null) {
            conditions.add("i.severity >= ?");
            params.add(filter.minSeverity());
        }
        if (filter.status() != null && !filter.status().isBlank()) {
            conditions.add("i.status = ?");
            params.add(filter.status());
        }

        String sql = conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);
        return new Where(sql, params);
    }

    private static Double nullableDouble(ResultSet rs, String column) throws SQLException {
        double value = rs.getDouble(column);
        return rs.wasNull() ? null : value;
    }

    private List<InjuryRow> rows(Where where) {
        String sql = InjuryDao.BASE_SELECT + where.sql()
                + " ORDER BY i.date_occurred DESC, i.injury_id DESC";
        return jdbc.query(sql, InjuryDao.ROW_MAPPER, where.params().toArray());
    }

    private ReportStats statistics(Where where) {
        String sql = "SELECT COUNT(*) AS total_injuries,"
                + " COUNT(DISTINCT i.athlete_id) AS athletes_affected,"
                + " AVG(i.severity) AS avg_severity,"
                + " AVG(" + DAYS_OUT + ") AS avg_days_out,"
                + " AVG(i.games_missed) AS avg_games_missed,"
                + " SUM(CASE WHEN i.status <> 'Cleared' THEN 1 ELSE 0 END) AS still_out "
                + FILTER_FROM + where.sql();

        return jdbc.queryForObject(sql, (rs, rowNum) -> new ReportStats(
                rs.getLong("total_injuries"),
                rs.getLong("athletes_affected"),
                nullableDouble(rs, "avg_severity"),
                nullableDouble(rs, "avg_days_out"),
                nullableDouble(rs, "avg_games_missed"),
                rs.getLong("still_out")), where.params().toArray());
    }

    private List<ReportGroup> byInjuryType(Where where) {
        String sql = "SELECT it.name AS label, COUNT(*) AS injuries,"
                + " AVG(i.severity) AS avg_severity,"
                + " AVG(" + DAYS_OUT + ") AS avg_days_out "
                + FILTER_FROM + where.sql()
                + " GROUP BY it.name ORDER BY injuries DESC, label";

        return jdbc.query(sql, (rs, rowNum) -> new ReportGroup(
                rs.getString("label"),
                rs.getLong("injuries"),
                nullableDouble(rs, "avg_severity"),
                nullableDouble(rs, "avg_days_out")), where.params().toArray());
    }

    // the report is three separate SELECTs (rows, summary, breakdown). REPEATABLE READ
    // in one read-only transaction makes all three read the same snapshot, so if
    // someone saves an injury while the report runs, the totals still match the rows.
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public ReportResponse run(ReportFilter filter) {
        Where where = buildWhere(filter);
        return new ReportResponse(rows(where), statistics(where), byInjuryType(where));
    }
}
