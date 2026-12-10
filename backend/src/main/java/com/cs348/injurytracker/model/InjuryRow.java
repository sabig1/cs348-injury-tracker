package com.cs348.injurytracker.model;

import java.time.LocalDate;

// an injury joined to the athlete, team, sport, body part and type
public record InjuryRow(
        int injuryId,
        int athleteId,
        String athleteName,
        int teamId,
        String teamName,
        int sportId,
        String sportName,
        int bodyPartId,
        String bodyPartName,
        int injuryTypeId,
        String injuryTypeName,
        LocalDate dateOccurred,
        LocalDate dateCleared,
        int severity,
        String mechanism,
        String status,
        int gamesMissed,
        String notes,
        int daysOut,
        String treatmentSummary) {
}
