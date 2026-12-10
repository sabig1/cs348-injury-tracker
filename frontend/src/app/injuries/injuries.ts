import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { InjuryApi } from '../injury-api';
import { ApiErrorBody, InjuryRequest, InjuryRow, LookupBundle } from '../models';

type FormField =
  | 'athleteId'
  | 'bodyPartId'
  | 'injuryTypeId'
  | 'dateOccurred'
  | 'severity'
  | 'mechanism'
  | 'status'
  | 'gamesMissed';

@Component({
  selector: 'app-injuries',
  imports: [ReactiveFormsModule],
  templateUrl: './injuries.html',
  styleUrl: './injuries.css',
})
export class Injuries {
  private readonly api = inject(InjuryApi);
  private readonly formBuilder = inject(FormBuilder);

  readonly lookups = signal<LookupBundle | null>(null);
  readonly injuries = signal<InjuryRow[]>([]);

  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly editingId = signal<number | null>(null);
  readonly errors = signal<string[]>([]);
  readonly notice = signal<string | null>(null);

  // treatmentId -> sessions, behind the check-box list
  readonly selectedTreatments = signal<Map<number, number>>(new Map());

  // these two just narrow the athlete drop-down, they are not saved
  readonly sportFilter = signal<number | null>(null);
  readonly teamFilter = signal<number | null>(null);

  readonly form = this.formBuilder.group({
    athleteId: this.formBuilder.control<number | null>(null, Validators.required),
    bodyPartId: this.formBuilder.control<number | null>(null, Validators.required),
    injuryTypeId: this.formBuilder.control<number | null>(null, Validators.required),
    dateOccurred: this.formBuilder.control<string | null>(null, Validators.required),
    dateCleared: this.formBuilder.control<string | null>(null),
    severity: this.formBuilder.control<number | null>(3, [
      Validators.required,
      Validators.min(1),
      Validators.max(5),
    ]),
    mechanism: this.formBuilder.control<string | null>(null, Validators.required),
    status: this.formBuilder.control<string | null>(null, Validators.required),
    gamesMissed: this.formBuilder.control<number | null>(0, [
      Validators.required,
      Validators.min(0),
    ]),
    notes: this.formBuilder.control<string | null>(''),
  });

  readonly visibleTeams = computed(() => {
    const teams = this.lookups()?.teams ?? [];
    const sportId = this.sportFilter();
    return sportId === null ? teams : teams.filter((team) => team.sportId === sportId);
  });

  readonly visibleAthletes = computed(() => {
    const athletes = this.lookups()?.athletes ?? [];
    const sportId = this.sportFilter();
    const teamId = this.teamFilter();
    return athletes.filter(
      (athlete) =>
        (sportId === null || athlete.sportId === sportId) &&
        (teamId === null || athlete.teamId === teamId),
    );
  });

  readonly isEditing = computed(() => this.editingId() !== null);

  constructor() {
    this.reload();
  }

  private reload(): void {
    this.loading.set(true);

    this.api.lookups().subscribe({
      next: (bundle) => {
        this.lookups.set(bundle);
        if (!this.form.controls.mechanism.value) {
          this.form.controls.mechanism.setValue(bundle.mechanisms[0] ?? null);
        }
        if (!this.form.controls.status.value) {
          this.form.controls.status.setValue(bundle.statuses[0] ?? null);
        }
      },
      error: (error) => this.showError(error),
    });

    this.api.injuries().subscribe({
      next: (rows) => {
        this.injuries.set(rows);
        this.loading.set(false);
      },
      error: (error) => {
        this.showError(error);
        this.loading.set(false);
      },
    });
  }

  private refreshList(): void {
    this.api.injuries().subscribe({
      next: (rows) => this.injuries.set(rows),
      error: (error) => this.showError(error),
    });
  }

  onSportChange(value: string): void {
    this.sportFilter.set(value === '' ? null : Number(value));
    this.teamFilter.set(null);
    this.clearAthleteIfHidden();
  }

  onTeamChange(value: string): void {
    this.teamFilter.set(value === '' ? null : Number(value));
    this.clearAthleteIfHidden();
  }

  // otherwise an athlete the filters just hid would stay selected
  private clearAthleteIfHidden(): void {
    const selected = this.form.controls.athleteId.value;
    if (selected !== null && !this.visibleAthletes().some((a) => a.id === selected)) {
      this.form.controls.athleteId.setValue(null);
    }
  }

  isTreatmentSelected(treatmentId: number): boolean {
    return this.selectedTreatments().has(treatmentId);
  }

  sessionsFor(treatmentId: number): number {
    return this.selectedTreatments().get(treatmentId) ?? 1;
  }

  toggleTreatment(treatmentId: number, checked: boolean): void {
    // signals compare by reference, so replace the Map instead of mutating it
    const next = new Map(this.selectedTreatments());
    if (checked) {
      next.set(treatmentId, next.get(treatmentId) ?? 1);
    } else {
      next.delete(treatmentId);
    }
    this.selectedTreatments.set(next);
  }

  setSessions(treatmentId: number, raw: string): void {
    const sessions = Math.max(1, Number(raw) || 1);
    const next = new Map(this.selectedTreatments());
    next.set(treatmentId, sessions);
    this.selectedTreatments.set(next);
  }

  startEdit(row: InjuryRow): void {
    this.errors.set([]);
    this.notice.set(null);
    this.editingId.set(row.injuryId);
    this.sportFilter.set(row.sportId);
    this.teamFilter.set(row.teamId);

    this.form.patchValue({
      athleteId: row.athleteId,
      bodyPartId: row.bodyPartId,
      injuryTypeId: row.injuryTypeId,
      dateOccurred: row.dateOccurred,
      dateCleared: row.dateCleared,
      severity: row.severity,
      mechanism: row.mechanism,
      status: row.status,
      gamesMissed: row.gamesMissed,
      notes: row.notes ?? '',
    });

    // the list row only has the treatment names, the sessions come from here
    this.api.injury(row.injuryId).subscribe({
      next: (detail) =>
        this.selectedTreatments.set(
          new Map(detail.treatments.map((t) => [t.treatmentId, t.sessions])),
        ),
      error: (error) => this.showError(error),
    });

    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  resetForm(): void {
    const bundle = this.lookups();
    this.editingId.set(null);
    this.errors.set([]);
    this.selectedTreatments.set(new Map());
    this.sportFilter.set(null);
    this.teamFilter.set(null);
    this.form.reset({
      athleteId: null,
      bodyPartId: null,
      injuryTypeId: null,
      dateOccurred: null,
      dateCleared: null,
      severity: 3,
      mechanism: bundle?.mechanisms[0] ?? null,
      status: bundle?.statuses[0] ?? null,
      gamesMissed: 0,
      notes: '',
    });
  }

  save(): void {
    this.errors.set([]);
    this.notice.set(null);

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.errors.set(['Please fix the highlighted fields.']);
      return;
    }

    const value = this.form.getRawValue();
    const request: InjuryRequest = {
      athleteId: value.athleteId,
      bodyPartId: value.bodyPartId,
      injuryTypeId: value.injuryTypeId,
      dateOccurred: value.dateOccurred,
      dateCleared: value.dateCleared || null,
      severity: value.severity,
      mechanism: value.mechanism,
      status: value.status,
      gamesMissed: value.gamesMissed,
      notes: value.notes?.trim() ? value.notes.trim() : null,
      treatments: [...this.selectedTreatments()].map(([treatmentId, sessions]) => ({
        treatmentId,
        sessions,
      })),
    };

    this.saving.set(true);
    const editingId = this.editingId();
    const call =
      editingId === null ? this.api.create(request) : this.api.update(editingId, request);

    call.subscribe({
      next: (detail) => {
        this.saving.set(false);
        this.notice.set(
          editingId === null
            ? `Added injury #${detail.injury.injuryId} for ${detail.injury.athleteName}.`
            : `Updated injury #${detail.injury.injuryId} for ${detail.injury.athleteName}.`,
        );
        this.resetForm();
        this.refreshList();
      },
      error: (error) => {
        this.saving.set(false);
        this.showError(error);
      },
    });
  }

  remove(row: InjuryRow): void {
    const confirmed = window.confirm(
      `Delete injury #${row.injuryId} (${row.athleteName}, ${row.injuryTypeName})?`,
    );
    if (!confirmed) {
      return;
    }

    this.errors.set([]);
    this.api.remove(row.injuryId).subscribe({
      next: () => {
        this.notice.set(`Deleted injury #${row.injuryId}.`);
        if (this.editingId() === row.injuryId) {
          this.resetForm();
        }
        this.refreshList();
      },
      error: (error) => this.showError(error),
    });
  }

  invalid(name: FormField): boolean {
    const field = this.form.controls[name];
    return field.invalid && field.touched;
  }

  private showError(error: unknown): void {
    const response = error as HttpErrorResponse;
    const body = response?.error as ApiErrorBody | undefined;

    if (body?.details?.length) {
      this.errors.set(body.details);
    } else if (body?.message) {
      this.errors.set([body.message]);
    } else {
      this.errors.set([response?.message ?? 'The request failed.']);
    }
  }
}
