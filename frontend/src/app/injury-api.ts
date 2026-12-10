import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  InjuryDetail,
  InjuryRequest,
  InjuryRow,
  LookupBundle,
  ReportFilter,
  ReportResponse,
} from './models';

// ng serve proxies /api to port 8080, see proxy.conf.json
@Injectable({ providedIn: 'root' })
export class InjuryApi {
  private readonly http = inject(HttpClient);

  lookups(): Observable<LookupBundle> {
    return this.http.get<LookupBundle>('/api/lookups');
  }

  injuries(): Observable<InjuryRow[]> {
    return this.http.get<InjuryRow[]>('/api/injuries');
  }

  injury(injuryId: number): Observable<InjuryDetail> {
    return this.http.get<InjuryDetail>(`/api/injuries/${injuryId}`);
  }

  create(request: InjuryRequest): Observable<InjuryDetail> {
    return this.http.post<InjuryDetail>('/api/injuries', request);
  }

  update(injuryId: number, request: InjuryRequest): Observable<InjuryDetail> {
    return this.http.put<InjuryDetail>(`/api/injuries/${injuryId}`, request);
  }

  remove(injuryId: number): Observable<void> {
    return this.http.delete<void>(`/api/injuries/${injuryId}`);
  }

  report(filter: ReportFilter): Observable<ReportResponse> {
    // skip the blanks so the backend only filters on what was actually picked
    let params = new HttpParams();
    for (const [key, value] of Object.entries(filter)) {
      if (value !== null && value !== '' && value !== undefined) {
        params = params.set(key, String(value));
      }
    }
    return this.http.get<ReportResponse>('/api/report', { params });
  }
}
