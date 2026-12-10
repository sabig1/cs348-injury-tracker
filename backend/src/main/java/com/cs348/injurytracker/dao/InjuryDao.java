package com.cs348.injurytracker.dao;

import com.cs348.injurytracker.model.InjuryDetail;
import com.cs348.injurytracker.model.InjuryRequest;
import com.cs348.injurytracker.model.InjuryRow;
import com.cs348.injurytracker.model.InjuryTreatment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InjuryDao {

    // days_out is done in SQL so an open injury counts up to today instead of
    // coming back NULL. the sub-query turns the many treatment rows into one
    // comma separated string per injury.
    static final String BASE_SELECT = """
            SELECT i.injury_id, i.athlete_id,
                   CONCAT(a.first_name, ' ', a.last_name) AS athlete_name,
                   t.team_id, t.name AS team_name,
                   s.sport_id, s.name AS sport_name,
                   bp.body_part_id, bp.name AS body_part_name,
                   it.injury_type_id, it.name AS injury_type_name,
                   i.date_occurred, i.date_cleared, i.severity, i.mechanism,
                   i.status, i.games_missed, i.notes,
                   DATEDIFF(COALESCE(i.date_cleared, CURDATE()), i.date_occurred) AS days_out,
                   COALESCE(tx.treatment_summary, '') AS treatment_summary
            FROM injuries i
            JOIN athletes a ON a.athlete_id = i.athlete_id
            JOIN teams t ON t.team_id = a.team_id
            JOIN sports s ON s.sport_id = t.sport_id
            JOIN body_parts bp ON bp.body_part_id = i.body_part_id
            JOIN injury_types it ON it.injury_type_id = i.injury_type_id
            LEFT JOIN (SELECT itr.injury_id,
                              GROUP_CONCAT(tc.name ORDER BY tc.name SEPARATOR ', ') AS treatment_summary
                       FROM injury_treatments itr
                       JOIN treatments tc ON tc.treatment_id = itr.treatment_id
                       GROUP BY itr.injury_id) tx ON tx.injury_id = i.injury_id
            """;

    private static final String INSERT_INJURY = """
            INSERT INTO injuries (athlete_id, body_part_id, injury_type_id, date_occurred,
                                  date_cleared, severity, mechanism, status, games_missed, notes)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String UPDATE_INJURY = """
            UPDATE injuries
            SET athlete_id = ?, body_part_id = ?, injury_type_id = ?, date_occurred = ?,
                date_cleared = ?, severity = ?, mechanism = ?, status = ?,
                games_missed = ?, notes = ?
            WHERE injury_id = ?
            """;

    static final RowMapper<InjuryRow> ROW_MAPPER = (rs, rowNum) -> new InjuryRow(
            rs.getInt("injury_id"),
            rs.getInt("athlete_id"),
            rs.getString("athlete_name"),
            rs.getInt("team_id"),
            rs.getString("team_name"),
            rs.getInt("sport_id"),
            rs.getString("sport_name"),
            rs.getInt("body_part_id"),
            rs.getString("body_part_name"),
            rs.getInt("injury_type_id"),
            rs.getString("injury_type_name"),
            toLocalDate(rs, "date_occurred"),
            toLocalDate(rs, "date_cleared"),
            rs.getInt("severity"),
            rs.getString("mechanism"),
            rs.getString("status"),
            rs.getInt("games_missed"),
            rs.getString("notes"),
            rs.getInt("days_out"),
            rs.getString("treatment_summary"));

    private final JdbcTemplate jdbc;

    public InjuryDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static LocalDate toLocalDate(ResultSet rs, String column) throws SQLException {
        Date value = rs.getDate(column);
        return value == null ? null : value.toLocalDate();
    }

    public List<InjuryRow> findAll() {
        return jdbc.query(BASE_SELECT + " ORDER BY i.date_occurred DESC, i.injury_id DESC",
                ROW_MAPPER);
    }

    public Optional<InjuryRow> findById(int injuryId) {
        List<InjuryRow> rows = jdbc.query(BASE_SELECT + " WHERE i.injury_id = ?",
                ROW_MAPPER, injuryId);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    public List<InjuryTreatment> findTreatments(int injuryId) {
        String sql = """
                SELECT itr.treatment_id, tc.name, tc.modality, itr.sessions
                FROM injury_treatments itr
                JOIN treatments tc ON tc.treatment_id = itr.treatment_id
                WHERE itr.injury_id = ?
                ORDER BY tc.name
                """;
        return jdbc.query(sql, (rs, rowNum) -> new InjuryTreatment(
                rs.getInt("treatment_id"),
                rs.getString("name"),
                rs.getString("modality"),
                rs.getInt("sessions")), injuryId);
    }

    public Optional<InjuryDetail> findDetail(int injuryId) {
        return findById(injuryId).map(row -> new InjuryDetail(row, findTreatments(injuryId)));
    }

    // both tables in one transaction, otherwise a bad treatment row would leave
    // the injury saved on its own.
    // READ COMMITTED: this only inserts new rows and never reads data it depends on,
    // so a stricter level adds nothing. it also skips the gap locks MySQL takes under
    // REPEATABLE READ, so two people adding injuries at once don't block each other.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public int create(InjuryRequest request) {
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(connection -> {
            PreparedStatement ps =
                    connection.prepareStatement(INSERT_INJURY, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, request.athleteId());
            ps.setInt(2, request.bodyPartId());
            ps.setInt(3, request.injuryTypeId());
            ps.setDate(4, Date.valueOf(request.dateOccurred()));
            if (request.dateCleared() == null) {
                ps.setNull(5, Types.DATE);
            } else {
                ps.setDate(5, Date.valueOf(request.dateCleared()));
            }
            ps.setInt(6, request.severity());
            ps.setString(7, request.mechanism());
            ps.setString(8, request.status());
            ps.setInt(9, request.gamesMissed());
            ps.setString(10, request.notes());
            return ps;
        }, keyHolder);

        int injuryId = keyHolder.getKey().intValue();
        insertTreatments(injuryId, request);
        return injuryId;
    }

    // easier to delete the treatment rows and put the new ones back than to work
    // out which ones changed.
    // READ COMMITTED: the UPDATE takes a row lock on the injury first, so a second
    // person saving the same injury waits until this commits. the delete and insert of
    // its treatments can't interleave, and the last save wins with a matching set.
    // REPEATABLE READ would add gap locks on injury_treatments and risk deadlocks.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public boolean update(int injuryId, InjuryRequest request) {
        int updated = jdbc.update(UPDATE_INJURY,
                request.athleteId(),
                request.bodyPartId(),
                request.injuryTypeId(),
                Date.valueOf(request.dateOccurred()),
                request.dateCleared() == null ? null : Date.valueOf(request.dateCleared()),
                request.severity(),
                request.mechanism(),
                request.status(),
                request.gamesMissed(),
                request.notes(),
                injuryId);

        if (updated == 0) {
            return false;
        }

        jdbc.update("DELETE FROM injury_treatments WHERE injury_id = ?", injuryId);
        insertTreatments(injuryId, request);
        return true;
    }

    // ON DELETE CASCADE takes care of injury_treatments, in the same transaction.
    // READ COMMITTED: one statement on one row, the row lock is all it needs.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public boolean delete(int injuryId) {
        return jdbc.update("DELETE FROM injuries WHERE injury_id = ?", injuryId) > 0;
    }

    private void insertTreatments(int injuryId, InjuryRequest request) {
        List<InjuryRequest.TreatmentSelection> selections = request.treatmentsOrEmpty();
        if (selections.isEmpty()) {
            return;
        }

        List<Object[]> batch = new ArrayList<>();
        for (InjuryRequest.TreatmentSelection selection : selections) {
            batch.add(new Object[] {injuryId, selection.treatmentId(), selection.sessions()});
        }
        jdbc.batchUpdate(
                "INSERT INTO injury_treatments (injury_id, treatment_id, sessions) VALUES (?, ?, ?)",
                batch);
    }
}
