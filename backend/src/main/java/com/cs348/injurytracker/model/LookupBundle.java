package com.cs348.injurytracker.model;

import java.util.List;

// everything the drop-downs need, in one response
public record LookupBundle(
        List<LookupItem> sports,
        List<TeamItem> teams,
        List<AthleteItem> athletes,
        List<LookupItem> bodyParts,
        List<LookupItem> injuryTypes,
        List<LookupItem> treatments,
        List<String> mechanisms,
        List<String> statuses) {
}
