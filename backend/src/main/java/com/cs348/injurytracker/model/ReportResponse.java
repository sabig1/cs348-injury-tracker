package com.cs348.injurytracker.model;

import java.util.List;

public record ReportResponse(
        List<InjuryRow> rows,
        ReportStats stats,
        List<ReportGroup> byInjuryType) {
}
