import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import {
  ApiResponse,
  MatchResponse,
  ResumeSkillsResponse,
  SkillRequest,
  SkillResponse,
  StudentProfileRequest,
  StudentResponse,
} from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  constructor(private http: HttpClient) {}

  getProfile(): Observable<StudentResponse> {
    return this.http
      .get<ApiResponse<StudentResponse>>('/api/students/me')
      .pipe(map((r) => r.data));
  }

  updateProfile(body: StudentProfileRequest): Observable<StudentResponse> {
    return this.http
      .put<ApiResponse<StudentResponse>>('/api/students/me/profile', body)
      .pipe(map((r) => r.data));
  }

  getSkills(): Observable<SkillResponse[]> {
    return this.http
      .get<ApiResponse<SkillResponse[]>>('/api/students/me/skills')
      .pipe(map((r) => r.data));
  }

  setSkills(skills: SkillRequest[]): Observable<SkillResponse[]> {
    return this.http
      .put<ApiResponse<SkillResponse[]>>('/api/students/me/skills', skills)
      .pipe(map((r) => r.data));
  }

  getMatches(): Observable<MatchResponse[]> {
    return this.http
      .get<ApiResponse<MatchResponse[]>>('/api/matches')
      .pipe(map((r) => r.data));
  }

  extractResumeSkills(file: File): Observable<ResumeSkillsResponse> {
    const form = new FormData();
    form.append('file', file);
    return this.http
      .post<ApiResponse<ResumeSkillsResponse>>('/api/students/me/resume/skills', form)
      .pipe(map((r) => r.data));
  }
}
