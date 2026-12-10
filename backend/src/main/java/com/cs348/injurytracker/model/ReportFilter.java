package com.cs348.injurytracker.model;

import java.time.LocalDate;

// null means "don't filter on this one"
public record ReportFilter(
        LocalDate dateFrom,
        LocalDate dateTo,
        Integer sportId,
        Integer teamId,
        Integer bodyPartId,
        Integer injuryTypeId,
        Integer minSeverity,
        String status) {
}
