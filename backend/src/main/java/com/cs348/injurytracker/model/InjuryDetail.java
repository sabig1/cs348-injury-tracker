package com.cs348.injurytracker.model;

import java.util.List;

public record InjuryDetail(InjuryRow injury, List<InjuryTreatment> treatments) {
}
