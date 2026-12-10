export interface LookupItem {
  id: number;
  label: string;
}

export interface TeamItem extends LookupItem {
  sportId: number;
  division: string;
}

export interface AthleteItem extends LookupItem {
  teamId: number;
  sportId: number;
  position: string;
}

export interface LookupBundle {
  sports: LookupItem[];
  teams: TeamItem[];
  athletes: AthleteItem[];
  bodyParts: LookupItem[];
  injuryTypes: LookupItem[];
  treatments: LookupItem[];
  mechanisms: string[];
  statuses: string[];
}

export interface InjuryRow {
  injuryId: number;
  athleteId: number;
  athleteName: string;
  teamId: number;
  teamName: string;
  sportId: number;
  sportName: string;
  bodyPartId: number;
  bodyPartName: string;
  injuryTypeId: number;
  injuryTypeName: string;
  dateOccurred: string;
  dateCleared: string | null;
  severity: number;
  mechanism: string;
  status: string;
  gamesMissed: number;
  notes: string | null;
  daysOut: number;
  treatmentSummary: string;
}

export interface InjuryTreatment {
  treatmentId: number;
  name: string;
  modality: string;
  sessions: number;
}

export interface InjuryDetail {
  injury: InjuryRow;
  treatments: InjuryTreatment[];
}

export interface TreatmentSelection {
  treatmentId: number;
  sessions: number;
}

export interface InjuryRequest {
  athleteId: number | null;
  bodyPartId: number | null;
  injuryTypeId: number | null;
  dateOccurred: string | null;
  dateCleared: string | null;
  severity: number | null;
  mechanism: string | null;
  status: string | null;
  gamesMissed: number | null;
  notes: string | null;
  treatments: TreatmentSelection[];
}

export interface ReportStats {
  totalInjuries: number;
  athletesAffected: number;
  avgSeverity: number | null;
  avgDaysOut: number | null;
  avgGamesMissed: number | null;
  stillOut: number;
}

export interface ReportGroup {
  label: string;
  injuries: number;
  avgSeverity: number | null;
  avgDaysOut: number | null;
}

export interface ReportResponse {
  rows: InjuryRow[];
  stats: ReportStats;
  byInjuryType: ReportGroup[];
}

export interface ReportFilter {
  dateFrom: string | null;
  dateTo: string | null;
  sportId: number | null;
  teamId: number | null;
  bodyPartId: number | null;
  injuryTypeId: number | null;
  minSeverity: number | null;
  status: string | null;
}

// what ApiExceptionHandler sends back on a 400 or 409
export interface ApiErrorBody {
  status: number;
  message: string;
  details: string[];
}
