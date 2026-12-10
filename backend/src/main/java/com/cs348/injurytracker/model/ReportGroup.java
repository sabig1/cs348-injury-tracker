package com.cs348.injurytracker.model;

public record ReportGroup(String label, long injuries, Double avgSeverity, Double avgDaysOut) {
}
