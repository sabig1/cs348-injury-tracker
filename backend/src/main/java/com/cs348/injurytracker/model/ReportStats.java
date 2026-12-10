package com.cs348.injurytracker.model;

// the averages are nullable because AVG() over zero rows returns NULL
public record ReportStats(
        long totalInjuries,
        long athletesAffected,
        Double avgSeverity,
        Double avgDaysOut,
        Double avgGamesMissed,
        long stillOut) {
}
