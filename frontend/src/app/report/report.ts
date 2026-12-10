import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { InjuryApi } from '../injury-api';
import { ApiErrorBody, LookupBundle, ReportFilter, ReportResponse } from '../models';

@Component({
  selector: 'app-report',
  imports: [ReactiveFormsModule],
  templateUrl: './report.html',
  styleUrl: './report.css',
})
export class Report {
  private readonly api = inject(InjuryApi);
  private readonly formBuilder = inject(FormBuilder);

  readonly lookups = signal<LookupBundle | null>(null);
  readonly result = signal<ReportResponse | null>(null);
  readonly running = signal(false);
  readonly errors = signal<string[]>([]);
  readonly lastRunAt = signal<string | null>(null);

  readonly filters = this.formBuilder.group({
    dateFrom: this.formBuilder.control<string | null>(null),
    dateTo: this.formBuilder.control<string | null>(null),
    sportId: this.formBuilder.control<number | null>(null),
    teamId: this.formBuilder.control<number | null>(null),
    bodyPartId: this.formBuilder.control<number | null>(null),
    injuryTypeId: this.formBuilder.control<number | null>(null),
    minSeverity: this.formBuilder.control<number | null>(null),
    status: this.formBuilder.control<string | null>(null),
  });

  // a form's value isn't a signal, so a computed() reading it directly never
  // updates. copying valueChanges into a signal is what makes visibleTeams work.
  private readonly filterValues = toSignal(this.filters.valueChanges, {
    initialValue: this.filters.getRawValue(),
  });

  readonly visibleTeams = computed(() => {
    const teams = this.lookups()?.teams ?? [];
    const sportId = this.filterValues().sportId ?? null;
    return sportId === null ? teams : teams.filter((team) => team.sportId === sportId);
  });

  readonly activeFilterCount = computed(
    () =>
      Object.values(this.filterValues() as Record<string, unknown>).filter(
        (value) => value !== null && value !== '' && value !== undefined,
      ).length,
  );

  constructor() {
    this.api.lookups().subscribe({
      next: (bundle) => this.lookups.set(bundle),
      error: (error) => this.showError(error),
    });

    this.run();
  }

  onSportChange(): void {
    this.filters.controls.teamId.setValue(null);
  }

  run(): void {
    this.errors.set([]);
    this.running.set(true);

    const value = this.filters.getRawValue();
    const filter: ReportFilter = {
      dateFrom: value.dateFrom || null,
      dateTo: value.dateTo || null,
      sportId: value.sportId,
      teamId: value.teamId,
      bodyPartId: value.bodyPartId,
      injuryTypeId: value.injuryTypeId,
      minSeverity: value.minSeverity,
      status: value.status || null,
    };

    this.api.report(filter).subscribe({
      next: (response) => {
        this.result.set(response);
        this.lastRunAt.set(new Date().toLocaleTimeString());
        this.running.set(false);
      },
      error: (error) => {
        this.showError(error);
        this.running.set(false);
      },
    });
  }

  reset(): void {
    this.filters.reset();
    this.run();
  }

  // AVG() over no rows is null, show a dash rather than NaN
  format(value: number | null | undefined, digits = 1): string {
    return value === null || value === undefined ? '-' : value.toFixed(digits);
  }

  private showError(error: unknown): void {
    const response = error as HttpErrorResponse;
    const body = response?.error as ApiErrorBody | undefined;

    if (body?.details?.length) {
      this.errors.set(body.details);
    } else if (body?.message) {
      this.errors.set([body.message]);
    } else {
      this.errors.set([response?.message ?? 'The report could not be run.']);
    }
  }
}
