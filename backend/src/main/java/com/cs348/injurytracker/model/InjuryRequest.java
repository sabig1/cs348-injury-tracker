package com.cs348.injurytracker.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

// what the injury form posts on save
public record InjuryRequest(
        @NotNull(message = "Athlete is required") Integer athleteId,
        @NotNull(message = "Body part is required") Integer bodyPartId,
        @NotNull(message = "Injury type is required") Integer injuryTypeId,
        @NotNull(message = "Date of injury is required") LocalDate dateOccurred,
        LocalDate dateCleared,
        @NotNull(message = "Severity is required")
        @Min(value = 1, message = "Severity must be between 1 and 5")
        @Max(value = 5, message = "Severity must be between 1 and 5") Integer severity,
        @NotBlank(message = "Mechanism is required") String mechanism,
        @NotBlank(message = "Status is required") String status,
        @NotNull(message = "Games missed is required")
        @Min(value = 0, message = "Games missed cannot be negative") Integer gamesMissed,
        @Size(max = 500, message = "Notes cannot exceed 500 characters") String notes,
        @Valid List<TreatmentSelection> treatments) {

    public record TreatmentSelection(
            @NotNull Integer treatmentId,
            @NotNull @Min(value = 1, message = "Sessions must be at least 1") Integer sessions) {
    }

    public List<TreatmentSelection> treatmentsOrEmpty() {
        return treatments == null ? List.of() : treatments;
    }

    // same rule as the ck_injuries_dates check, but caught here so the user gets
    // a readable message instead of a SQL error
    @AssertTrue(message = "Clearance date cannot be earlier than the date of injury")
    public boolean isClearanceDateInOrder() {
        return dateCleared == null || dateOccurred == null || !dateCleared.isBefore(dateOccurred);
    }

    @AssertTrue(message = "A status of Cleared requires a clearance date")
    public boolean isClearedStatusConsistent() {
        return !"Cleared".equals(status) || dateCleared != null;
    }
}
