package com.cs348.injurytracker.dao;

import com.cs348.injurytracker.model.AthleteItem;
import com.cs348.injurytracker.model.LookupBundle;
import com.cs348.injurytracker.model.LookupItem;
import com.cs348.injurytracker.model.TeamItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

// queries that fill the drop-downs and the treatment check-boxes
@Repository
public class LookupDao {

    private final JdbcTemplate jdbc;

    public LookupDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<LookupItem> findSports() {
        return jdbc.query("SELECT sport_id, name FROM sports ORDER BY name",
                (rs, rowNum) -> new LookupItem(rs.getInt("sport_id"), rs.getString("name")));
    }

    public List<TeamItem> findTeams() {
        return jdbc.query("SELECT team_id, name, sport_id, division FROM teams ORDER BY name",
                (rs, rowNum) -> new TeamItem(
                        rs.getInt("team_id"),
                        rs.getString("name"),
                        rs.getInt("sport_id"),
                        rs.getString("division")));
    }

    public List<AthleteItem> findAthletes() {
        String sql = """
                SELECT a.athlete_id,
                       CONCAT(a.last_name, ', ', a.first_name) AS label,
                       a.team_id, t.sport_id, a.position
                FROM athletes a
                JOIN teams t ON t.team_id = a.team_id
                ORDER BY a.last_name, a.first_name
                """;
        return jdbc.query(sql, (rs, rowNum) -> new AthleteItem(
                rs.getInt("athlete_id"),
                rs.getString("label"),
                rs.getInt("team_id"),
                rs.getInt("sport_id"),
                rs.getString("position")));
    }

    public List<LookupItem> findBodyParts() {
        String sql = """
                SELECT body_part_id, CONCAT(name, ' (', region, ')') AS label
                FROM body_parts
                ORDER BY region, name
                """;
        return jdbc.query(sql,
                (rs, rowNum) -> new LookupItem(rs.getInt("body_part_id"), rs.getString("label")));
    }

    public List<LookupItem> findInjuryTypes() {
        return jdbc.query("SELECT injury_type_id, name FROM injury_types ORDER BY name",
                (rs, rowNum) -> new LookupItem(rs.getInt("injury_type_id"), rs.getString("name")));
    }

    public List<LookupItem> findTreatments() {
        return jdbc.query("SELECT treatment_id, name FROM treatments ORDER BY name",
                (rs, rowNum) -> new LookupItem(rs.getInt("treatment_id"), rs.getString("name")));
    }

    // mechanism and status are CHECK constrained columns rather than their own
    // tables, so read the allowed values back off the data
    public List<String> findMechanisms() {
        return jdbc.queryForList("SELECT DISTINCT mechanism FROM injuries ORDER BY mechanism",
                String.class);
    }

    public List<String> findStatuses() {
        return jdbc.queryForList("SELECT DISTINCT status FROM injuries ORDER BY status",
                String.class);
    }

    public LookupBundle findAll() {
        return new LookupBundle(
                findSports(),
                findTeams(),
                findAthletes(),
                findBodyParts(),
                findInjuryTypes(),
                findTreatments(),
                findMechanisms(),
                findStatuses());
    }
}
