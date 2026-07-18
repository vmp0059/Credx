import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { forkJoin } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { SkillProficiency, SkillRequest, StudentProfileRequest } from '../../core/models';

interface EditableSkill {
  name: string;
  proficiency: SkillProficiency;
}

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <section class="container wrap">
      <header class="head">
        <p class="eyebrow">Step 1 · Your profile</p>
        <h1>Tell the engine about you</h1>
        <p class="muted lede">
          Skills, role and experience drive your Match Scores. The more you add, the sharper the ranking.
        </p>
      </header>

      @if (saved()) {
        <div class="banner">
          <span>Profile saved. Your matches are ready.</span>
          <a class="btn btn-primary btn-sm" routerLink="/matches">View matches →</a>
        </div>
      }

      <div class="grid">
        <!-- profile details -->
        <div class="card">
          <h2>Details</h2>
          <div class="form-grid">
            <div class="field span2">
              <label for="fullName">Full name *</label>
              <input id="fullName" class="input" [(ngModel)]="p.fullName" placeholder="Alex Rao" />
            </div>
            <div class="field">
              <label for="role">Preferred role</label>
              <input id="role" class="input" [(ngModel)]="p.preferredRole" placeholder="Backend Engineer" />
            </div>
            <div class="field">
              <label for="ploc">Preferred location</label>
              <input id="ploc" class="input" [(ngModel)]="p.preferredLocation" placeholder="Remote / Bengaluru" />
            </div>
            <div class="field">
              <label for="exp">Experience (years)</label>
              <input id="exp" class="input" type="number" min="0" max="60" step="0.5" [(ngModel)]="p.experienceYears" placeholder="1" />
            </div>
            <div class="field">
              <label for="cgpa">CGPA</label>
              <input id="cgpa" class="input" type="number" min="0" max="10" step="0.1" [(ngModel)]="p.cgpa" placeholder="8.5" />
            </div>
            <div class="field">
              <label for="degree">Degree</label>
              <input id="degree" class="input" [(ngModel)]="p.degree" placeholder="B.Tech CSE" />
            </div>
            <div class="field">
              <label for="uni">University</label>
              <input id="uni" class="input" [(ngModel)]="p.university" placeholder="State University" />
            </div>
            <div class="field">
              <label for="grad">Graduation year</label>
              <input id="grad" class="input" type="number" min="1950" max="2100" [(ngModel)]="p.graduationYear" placeholder="2025" />
            </div>
            <div class="field">
              <label for="phone">Phone</label>
              <input id="phone" class="input" [(ngModel)]="p.phone" placeholder="Optional" />
            </div>
            <div class="field span2">
              <label for="summary">Profile summary</label>
              <textarea id="summary" class="input" rows="3" [(ngModel)]="p.profileSummary" placeholder="A sentence about what you're looking for."></textarea>
            </div>
          </div>
        </div>

        <!-- skills -->
        <div class="card">
          <h2>Skills</h2>
          <p class="muted small">These are matched against each job's requirements.</p>

          <label class="resume-drop" [class.busy]="resumeBusy()" [class.done]="!!resumeFileName()">
            <input type="file" accept=".pdf,.txt,.md,text/plain,application/pdf" hidden
              (change)="onResumeSelected($event)" [disabled]="resumeBusy()" />
            <span class="resume-ico">{{ resumeFileName() ? '✓' : '📄' }}</span>
            <span class="resume-text">
              <strong>{{ resumeBusy() ? 'Reading your résumé…' : (resumeFileName() ? 'Résumé uploaded' : 'Auto-fill from your résumé') }}</strong>
              <span class="muted">
                {{ resumeFileName()
                    ? resumeFileName() + ' · click to replace'
                    : 'Upload a PDF or text file — we read it locally and pull out your skills.' }}
              </span>
            </span>
          </label>
          @if (resumeFileName()) {
            <div class="resume-file">
              <span class="resume-file-ico">📄</span>
              <span class="resume-file-name">{{ resumeFileName() }}</span>
              <button type="button" class="resume-file-x" (click)="clearResume($event)" aria-label="Remove résumé">×</button>
            </div>
          }
          @if (resumeNote()) { <p class="resume-note">{{ resumeNote() }}</p> }

          <div class="add-skill">
            <input class="input" [(ngModel)]="newSkill" placeholder="Add a skill (e.g. Java)"
              (keydown.enter)="addSkill()" />
            <select class="select prof" [(ngModel)]="newProficiency">
              <option value="BEGINNER">Beginner</option>
              <option value="INTERMEDIATE">Intermediate</option>
              <option value="ADVANCED">Advanced</option>
            </select>
            <button class="btn btn-secondary btn-sm" type="button" (click)="addSkill()">Add</button>
          </div>

          @if (availableSuggestions().length) {
            <p class="muted small suggest-label">Quick add:</p>
            <div class="chips">
              @for (s of availableSuggestions(); track s) {
                <button class="chip clickable" type="button" (click)="quickAdd(s)">+ {{ s }}</button>
              }
            </div>
          }

          @if (skills().length) {
            <div class="skill-list">
              <p class="muted small skill-count">{{ skills().length }} skill{{ skills().length === 1 ? '' : 's' }} added</p>
              @for (s of skills(); track s.name; let i = $index) {
                <div class="skill-row">
                  <span class="skill-name">{{ s.name }}</span>
                  <select class="select prof-inline" [(ngModel)]="s.proficiency">
                    <option value="BEGINNER">Beginner</option>
                    <option value="INTERMEDIATE">Intermediate</option>
                    <option value="ADVANCED">Advanced</option>
                  </select>
                  <button class="remove" type="button" (click)="removeSkill(i)" aria-label="Remove">×</button>
                </div>
              }
            </div>
          }
        </div>
      </div>

      @if (error()) { <div class="alert">{{ error() }}</div> }

      <div class="actions">
        <a class="btn btn-ghost" routerLink="/matches">Skip for now</a>
        <button class="btn btn-primary" type="button" (click)="save()" [disabled]="busy() || !p.fullName.trim()">
          {{ busy() ? 'Saving…' : 'Save & see matches' }}
        </button>
      </div>
    </section>
  `,
  styles: [
    `
      .wrap { padding-top: 40px; padding-bottom: 80px; max-width: 940px; }
      .head { margin-bottom: 24px; }
      .lede { margin-top: 8px; max-width: 52ch; }
      .banner {
        display: flex; align-items: center; justify-content: space-between; gap: 16px;
        background: #f2f8ff; border: 1px solid var(--link-soft); color: var(--link-deep);
        border-radius: var(--r-md); padding: 12px 16px; margin-bottom: 20px; font-size: 14px; font-weight: 500;
      }
      .grid { display: grid; grid-template-columns: 1.35fr 1fr; gap: 20px; align-items: start; }
      .form-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-top: 16px; }
      .span2 { grid-column: 1 / -1; }
      .small { font-size: 13px; margin-top: 4px; }

      .resume-drop {
        display: flex; align-items: center; gap: 12px;
        margin-top: 16px; padding: 14px 16px; cursor: pointer;
        border: 1px dashed var(--hairline); border-radius: var(--r-md);
        background: var(--hairline-soft); transition: border-color 0.15s, background 0.15s;
      }
      .resume-drop:hover { border-color: var(--ink); background: #fff; }
      .resume-drop.busy { opacity: 0.7; cursor: progress; }
      .resume-drop.done { border-style: solid; border-color: #cfe6d4; background: #fff; }
      .resume-drop.done .resume-ico { color: #0a7d33; font-weight: 700; }
      .resume-ico { font-size: 20px; }
      .resume-file {
        display: flex; align-items: center; gap: 8px; margin-top: 10px;
        padding: 8px 10px; border: 1px solid var(--hairline); border-radius: var(--r-sm);
        background: var(--elevated); font-size: 13px;
      }
      .resume-file-ico { font-size: 14px; }
      .resume-file-name { color: var(--ink); font-weight: 500; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; flex: 1; }
      .resume-file-x {
        width: 22px; height: 22px; border: none; background: transparent; color: var(--mute);
        font-size: 16px; cursor: pointer; border-radius: var(--r-sm); flex: none;
      }
      .resume-file-x:hover { background: var(--error-soft); color: var(--error-deep); }
      .skill-count { margin: 0 0 4px; }
      .resume-text { display: flex; flex-direction: column; gap: 2px; font-size: 13px; }
      .resume-text strong { color: var(--ink); font-weight: 600; }
      .resume-text .muted { font-size: 12px; }
      .resume-note {
        margin-top: 10px; font-size: 13px; color: var(--link-deep);
        background: #f2f8ff; border: 1px solid var(--link-soft);
        border-radius: var(--r-sm); padding: 8px 12px;
      }
      .add-skill { display: grid; grid-template-columns: 1fr auto auto; gap: 8px; margin-top: 16px; }
      .prof { width: 140px; }
      .suggest-label { margin-top: 16px; margin-bottom: 8px; }
      .chips { display: flex; flex-wrap: wrap; gap: 8px; }
      .chip.clickable { cursor: pointer; background: var(--elevated); }
      .chip.clickable:hover { border-color: var(--ink); color: var(--ink); }

      .skill-list { display: flex; flex-direction: column; gap: 8px; margin-top: 16px; }
      .skill-row {
        display: grid; grid-template-columns: 1fr 130px 28px; align-items: center; gap: 8px;
        border: 1px solid var(--hairline); border-radius: var(--r-sm); padding: 6px 6px 6px 12px;
      }
      .skill-name { font-weight: 500; color: var(--ink); }
      .prof-inline { height: 30px; font-size: 13px; }
      .remove {
        width: 28px; height: 28px; border: none; background: transparent; color: var(--mute);
        font-size: 18px; cursor: pointer; border-radius: var(--r-sm);
      }
      .remove:hover { background: var(--error-soft); color: var(--error-deep); }

      .alert {
        margin-top: 20px; background: var(--error-soft); color: var(--error-deep);
        border: 1px solid #f5c2c2; border-radius: var(--r-sm); padding: 10px 12px; font-size: 13px;
      }
      .actions { display: flex; justify-content: flex-end; gap: 12px; margin-top: 24px; }

      @media (max-width: 820px) {
        .grid { grid-template-columns: 1fr; }
        .form-grid { grid-template-columns: 1fr; }
      }
    `,
  ],
})
export class ProfileComponent implements OnInit {
  p: StudentProfileRequest = { fullName: '' };
  readonly skills = signal<EditableSkill[]>([]);

  newSkill = '';
  newProficiency: SkillProficiency = 'INTERMEDIATE';
  readonly suggestions = ['Java', 'Spring Boot', 'Python', 'JavaScript', 'React', 'SQL', 'Docker', 'AWS', 'Git', 'Node.js'];

  /** Quick-add chips minus the skills already on the profile — stays visible while adding. */
  readonly availableSuggestions = computed(() => {
    const have = new Set(this.skills().map((s) => s.name.toLowerCase()));
    return this.suggestions.filter((s) => !have.has(s.toLowerCase()));
  });

  readonly busy = signal(false);
  readonly saved = signal(false);
  readonly error = signal<string | null>(null);
  readonly resumeBusy = signal(false);
  readonly resumeNote = signal<string | null>(null);
  readonly resumeFileName = signal<string | null>(null);

  constructor(private api: ApiService, private router: Router) {}

  clearResume(event: Event): void {
    event.preventDefault();
    event.stopPropagation();
    this.resumeFileName.set(null);
    this.resumeNote.set(null);
  }

  onResumeSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;
    this.resumeBusy.set(true);
    this.resumeNote.set(null);
    this.error.set(null);
    this.api.extractResumeSkills(file).subscribe({
      next: (res) => {
        this.resumeBusy.set(false);
        input.value = '';
        this.resumeFileName.set(res.fileName);
        const existing = new Set(this.skills().map((s) => s.name.toLowerCase()));
        const added = res.skills.filter((name) => !existing.has(name.toLowerCase()));
        if (added.length) {
          this.skills.update((list) => [
            ...list,
            ...added.map((name) => ({ name, proficiency: 'INTERMEDIATE' as SkillProficiency })),
          ]);
        }
        this.resumeNote.set(
          added.length
            ? `Found ${res.count} skill${res.count === 1 ? '' : 's'} in ${res.fileName} — added ${added.length} new.`
            : `Read ${res.fileName} — no new skills to add (all ${res.count} already listed).`
        );
      },
      error: (err: HttpErrorResponse) => {
        this.resumeBusy.set(false);
        input.value = '';
        this.error.set(this.readError(err));
      },
    });
  }

  ngOnInit(): void {
    this.api.getProfile().subscribe({
      next: (s) => {
        this.p = {
          fullName: s.fullName ?? '',
          phone: s.phone ?? '',
          location: s.location ?? '',
          degree: s.degree ?? '',
          university: s.university ?? '',
          graduationYear: s.graduationYear ?? undefined,
          cgpa: s.cgpa ?? undefined,
          experienceYears: s.experienceYears ?? undefined,
          preferredRole: s.preferredRole ?? '',
          preferredLocation: s.preferredLocation ?? '',
          githubUrl: s.githubUrl ?? '',
          linkedinUrl: s.linkedinUrl ?? '',
          profileSummary: s.profileSummary ?? '',
        };
        this.skills.set((s.skills ?? []).map((k) => ({ name: k.name, proficiency: k.proficiency })));
      },
      error: () => {
        // No profile yet — start with a blank form. Not an error to the user.
      },
    });
  }

  addSkill(): void {
    const name = this.newSkill.trim();
    if (!name) return;
    if (this.skills().some((s) => s.name.toLowerCase() === name.toLowerCase())) {
      this.newSkill = '';
      return;
    }
    this.skills.update((list) => [...list, { name, proficiency: this.newProficiency }]);
    this.newSkill = '';
  }

  quickAdd(name: string): void {
    if (this.skills().some((s) => s.name.toLowerCase() === name.toLowerCase())) return;
    this.skills.update((list) => [...list, { name, proficiency: 'INTERMEDIATE' }]);
  }

  removeSkill(i: number): void {
    this.skills.update((list) => list.filter((_, idx) => idx !== i));
  }

  save(): void {
    if (!this.p.fullName?.trim()) return;
    this.busy.set(true);
    this.error.set(null);
    this.saved.set(false);

    const body = this.cleaned();
    // Profile must exist before skills can be saved, so save profile first.
    this.api.updateProfile(body).subscribe({
      next: () => {
        const skillReq: SkillRequest[] = this.skills().map((s) => ({ name: s.name, proficiency: s.proficiency }));
        this.api.setSkills(skillReq).subscribe({
          next: () => {
            this.busy.set(false);
            this.saved.set(true);
            window.scrollTo({ top: 0, behavior: 'smooth' });
          },
          error: (err: HttpErrorResponse) => {
            this.busy.set(false);
            this.error.set(this.readError(err));
          },
        });
      },
      error: (err: HttpErrorResponse) => {
        this.busy.set(false);
        this.error.set(this.readError(err));
      },
    });
  }

  private cleaned(): StudentProfileRequest {
    const b: StudentProfileRequest = { fullName: this.p.fullName!.trim() };
    const assign = <K extends keyof StudentProfileRequest>(k: K, v: StudentProfileRequest[K]) => {
      if (v !== undefined && v !== null && String(v).trim?.() !== '') b[k] = v;
    };
    assign('preferredRole', this.p.preferredRole);
    assign('preferredLocation', this.p.preferredLocation);
    assign('degree', this.p.degree);
    assign('university', this.p.university);
    assign('phone', this.p.phone);
    assign('location', this.p.location);
    assign('profileSummary', this.p.profileSummary);
    if (this.p.experienceYears != null && `${this.p.experienceYears}` !== '') b.experienceYears = Number(this.p.experienceYears);
    if (this.p.cgpa != null && `${this.p.cgpa}` !== '') b.cgpa = Number(this.p.cgpa);
    if (this.p.graduationYear != null && `${this.p.graduationYear}` !== '') b.graduationYear = Number(this.p.graduationYear);
    return b;
  }

  private readError(err: HttpErrorResponse): string {
    const e = err?.error;
    if (e?.validationErrors) {
      const first = Object.values(e.validationErrors)[0];
      if (first) return String(first);
    }
    if (e?.message) return e.message;
    if (err.status === 0) return 'Cannot reach the server. Is the backend running on port 8080?';
    return 'Could not save your profile. Please try again.';
  }
}
