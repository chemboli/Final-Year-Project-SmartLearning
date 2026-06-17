import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { CreateSubmissionRequest, SubmissionResponse } from '../models/models';

@Injectable({ providedIn: 'root' })
export class SubmissionService {
  private readonly apiUrl = `${environment.apiUrl}/submissions`;

  constructor(private http: HttpClient) {}

  submit(file: File, request: CreateSubmissionRequest): Observable<SubmissionResponse> {
    const formData = new FormData();
    formData.append('file', file);
    formData.append(
      'request',
      new Blob([JSON.stringify(request)], { type: 'application/json' })
    );

    return this.http.post<SubmissionResponse>(`${this.apiUrl}/submit`, formData);
  }

  getAssignmentSubmissions(assignmentId: string): Observable<SubmissionResponse[]> {
    return this.http.get<SubmissionResponse[]>(`${this.apiUrl}/assignment/${assignmentId}`);
  }

  getMySubmissions(assignmentId: string): Observable<SubmissionResponse[]> {
    return this.http.get<SubmissionResponse[]>(`${this.apiUrl}/assignment/${assignmentId}/mine`);
  }

  markReviewed(id: string): Observable<SubmissionResponse> {
    return this.http.put<SubmissionResponse>(`${this.apiUrl}/${id}/review`, {});
  }
}
