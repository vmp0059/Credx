import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { ApiService } from '../../core/api.service';
import { MatchResponse } from '../../core/models';
import { MatchGaugeComponent } from './match-gauge.component';

type WorkMode = 'ANY' | 'REMOTE' | 'ONSITE';

@Component({
  selector: 'app-matches',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, MatchGaugeComponent],
  template: `
    <section class="hero">
      <div class="container">
        <p class="eyebrow">Smart Job Matching · Final result</p>
        <div class="hero-grid">
          <div class="hero-copy">
            <h1>The roles you actually fit — scored, ranked, explained.</h1>
            <p class="lede">
              Every open listing is scored in-house against your skills, role, location and experience.
              No third-party API — just our matching engine.
            </p>
            @if (best()) {
              <div class="hero-stats">
                <div class="stat">
                  <span class="stat-num">{{ matches().length }}</span>
                  <span class="stat-label">open matches</span>
                </div>
                <div class="stat">
                  <span class="stat-num">{{ strongCount() }}</span>
                  <span class="stat-label">strong (70%+)</span>
                </div>
                <div class="stat">
                  <span class="stat-num">{{ best()!.matchScore }}%</span>
                  <span class="stat-label">best match</span>
                </div>
              </div>
            }
          </div>

          @if (best()) {
            <div class="hero-gauge card">
              <app-match-gauge [score]="best()!.matchScore" [size]="220" [thickness]="15" [numSize]="46" />
              <div class="hero-gauge-meta">
                <span class="band" [attr.data-band]="band(best()!.matchScore)">{{ bandLabel(best()!.matchScore) }}</span>
                <h3>{{ best()!.title }}</h3>
                <p class="muted">{{ best()!.companyName }}</p>
              </div>
            </div>
          }
        </div>
      </div>
    </section>

    <section class="container body">
      <!-- filter bar -->
      <div class="filters card">
        <div class="field grow">
          <label for="q">Role or company</label>
          <input id="q" class="input" type="text" placeholder="e.g. Backend, Data, Nimbus" [(ngModel)]="search" (ngModelChange)="onFilterChange()" />
        </div>
        <div class="field">
          <label for="loc">Location</label>
          <input id="loc" class="input" type="text" placeholder="Any location" [(ngModel)]="locationFilter" (ngModelChange)="onFilterChange()" />
        </div>
        <div class="field">
          <label for="mode">Work mode</label>
          <select id="mode" class="select" [(ngModel)]="workMode" (ngModelChange)="onFilterChange()">
            <option value="ANY">Remote or on-site</option>
            <option value="REMOTE">Remote only</option>
            <option value="ONSITE">On-site only</option>
          </select>
        </div>
        <div class="field">
          <label for="min">Min match score</label>
          <select id="min" class="select" [(ngModel)]="minScore" (ngModelChange)="onFilterChange()">
            <option [ngValue]="0">Any score</option>
            <option [ngValue]="40">40%+</option>
            <option [ngValue]="60">60%+</option>
            <option [ngValue]="70">70%+</option>
            <option [ngValue]="80">80%+</option>
          </select>
        </div>
      </div>

      @if (loading()) {
        <div class="state muted">Computing your matches…</div>
      } @else if (needsProfile()) {
        <div class="state card">
          <h3>Finish your profile to see matches</h3>
          <p class="muted">Add your skills, preferred role and experience — the engine needs them to score jobs.</p>
          <a class="btn btn-primary" routerLink="/profile">Complete profile</a>
        </div>
      } @else if (error()) {
        <div class="state card">
          <h3>Couldn’t load matches</h3>
          <p class="muted">{{ error() }}</p>
          <button class="btn btn-secondary" (click)="load()">Try again</button>
        </div>
      } @else {
        <div class="results-head">
          <span class="eyebrow">{{ filtered().length }} listing{{ filtered().length === 1 ? '' : 's' }}</span>
          <span class="spacer"></span>
          <span class="tag mono">ranked by match score</span>
        </div>

        <div class="job-list">
          @for (m of filtered(); track m.jobId) {
            <article class="job card">
              <div class="job-main">
                <div class="job-head">
                  <h3>{{ m.title }}</h3>
                  <span class="band-dot" [attr.data-band]="band(m.matchScore)"></span>
                </div>
                <div class="job-meta">
                  <span class="tag">{{ m.companyName }}</span>
                  <span class="dot">·</span>
                  <span class="tag">{{ m.location || 'Location N/A' }}</span>
                  @if (m.remote) { <span class="chip chip-remote">Remote</span> }
                  @if (m.employmentType) { <span class="chip">{{ m.employmentType }}</span> }
                  @if (m.minExperienceYears != null) {
                    <span class="chip">{{ m.minExperienceYears }}+ yrs</span>
                  }
                </div>

                <p class="job-desc">{{ m.description }}</p>

                @if (m.matchedSkills.length) {
                  <div class="skill-line">
                    <span class="skill-label">You have</span>
                    <div class="chips">
                      @for (s of m.matchedSkills; track s) { <span class="chip chip-matched">✓ {{ s }}</span> }
                    </div>
                  </div>
                }
                @if (m.missingSkills.length) {
                  <div class="skill-line">
                    <span class="skill-label">Nice to add</span>
                    <div class="chips">
                      @for (s of m.missingSkills; track s) { <span class="chip chip-missing">{{ s }}</span> }
                    </div>
                  </div>
                }

                <!-- sub-score breakdown -->
                <div class="breakdown">
                  @for (b of subScores(m); track b.label) {
                    <div class="sub">
                      <div class="sub-top">
                        <span class="sub-label">{{ b.label }}</span>
                        <span class="sub-val">{{ b.value }}</span>
                      </div>
                      <div class="track"><span class="fill" [style.width.%]="b.value"></span></div>
                    </div>
                  }
                </div>
              </div>

              <div class="job-score">
                <app-match-gauge [score]="m.matchScore" [size]="150" [thickness]="12" [numSize]="32" />
                <span class="band" [attr.data-band]="band(m.matchScore)">{{ bandLabel(m.matchScore) }}</span>
                @if (m.applyUrl) {
                  <a class="btn btn-primary btn-sm apply" [href]="m.applyUrl" target="_blank" rel="noopener">Apply →</a>
                }
              </div>
            </article>
          } @empty {
            <div class="state muted">No listings match these filters.</div>
          }
        </div>
      }
    </section>
  `,
  styles: [
    `
      .hero {
        position: relative;
        border-bottom: 1px solid var(--hairline);
        overflow: hidden;
        background: var(--canvas);
      }
      .hero::before {
        content: '';
        position: absolute;
        inset: -40% -10% auto auto;
        width: 620px; height: 620px;
        background:
          radial-gradient(closest-side, rgba(121, 40, 202, 0.20), transparent 70%),
          radial-gradient(closest-side, rgba(0, 124, 240, 0.18), transparent 70%);
        background-position: 60% 0%, 90% 30%;
        background-repeat: no-repeat;
        filter: blur(10px);
        pointer-events: none;
      }
      .hero .container { position: relative; padding-top: 56px; padding-bottom: 56px; }
      .hero-grid { display: grid; grid-template-columns: 1.3fr 0.7fr; gap: 40px; align-items: center; margin-top: 16px; }
      .hero-copy h1 { max-width: 15ch; }
      .lede { margin-top: 14px; font-size: 16px; line-height: 24px; color: var(--body); max-width: 46ch; }
      .hero-stats { display: flex; gap: 28px; margin-top: 24px; }
      .stat { display: flex; flex-direction: column; }
      .stat-num { font-size: 24px; font-weight: 700; color: var(--ink); letter-spacing: -0.03em; font-variant-numeric: tabular-nums; }
      .stat-label { font-size: 12px; color: var(--mute); }
      .hero-gauge { display: flex; flex-direction: column; align-items: center; gap: 10px; box-shadow: var(--shadow-2); }
      .hero-gauge-meta { text-align: center; }
      .hero-gauge-meta h3 { margin-top: 6px; }

      .body { padding-top: 28px; padding-bottom: 80px; }

      .filters {
        display: grid;
        grid-template-columns: 1.6fr 1fr 1fr 1fr;
        gap: 16px;
        padding: 16px;
        margin-bottom: 24px;
      }
      .filters .grow { grid-column: auto; }

      .results-head { display: flex; align-items: center; margin-bottom: 14px; }

      .job-list { display: flex; flex-direction: column; gap: 16px; }
      .job {
        display: grid;
        grid-template-columns: 1fr 190px;
        gap: 28px;
        padding: 22px 24px;
        transition: border-color 0.15s, box-shadow 0.15s;
      }
      .job:hover { border-color: #dcdcdc; box-shadow: var(--shadow-1); }
      .job-head { display: flex; align-items: center; gap: 10px; }
      .band-dot { width: 8px; height: 8px; border-radius: 50%; }
      .job-meta { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; margin-top: 8px; }
      .job-meta .dot { color: var(--faint); }
      .job-desc {
        margin-top: 12px; color: var(--body); font-size: 13.5px; line-height: 20px;
        display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
      }
      .skill-line { display: flex; gap: 10px; margin-top: 12px; align-items: baseline; }
      .skill-label { font-size: 11px; text-transform: uppercase; letter-spacing: 0.04em; color: var(--mute); min-width: 66px; padding-top: 4px; font-family: var(--font-mono); }
      .chips { display: flex; flex-wrap: wrap; gap: 6px; }

      .breakdown { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14px; margin-top: 18px; }
      .sub-top { display: flex; justify-content: space-between; font-size: 11px; margin-bottom: 5px; }
      .sub-label { color: var(--mute); }
      .sub-val { color: var(--ink); font-weight: 600; font-variant-numeric: tabular-nums; }
      .track { height: 5px; background: var(--hairline); border-radius: 3px; overflow: hidden; }
      .fill { display: block; height: 100%; background: var(--ink); border-radius: 3px; }

      .job-score {
        display: flex; flex-direction: column; align-items: center; gap: 8px;
        border-left: 1px solid var(--hairline); padding-left: 20px;
      }
      .apply { margin-top: 2px; }

      .band { font-size: 12px; font-weight: 600; }
      .band[data-band='excellent'], .band-dot[data-band='excellent'] { color: #0a7d33; background: #0a7d33; }
      .band[data-band='strong'], .band-dot[data-band='strong'] { color: #0761d1; background: #0761d1; }
      .band[data-band='possible'], .band-dot[data-band='possible'] { color: #ab570a; background: #ab570a; }
      .band[data-band='low'], .band-dot[data-band='low'] { color: var(--mute); background: var(--faint); }
      .band-dot { color: transparent; }

      .state { padding: 40px; text-align: center; }
      .state.card { display: flex; flex-direction: column; align-items: center; gap: 12px; }
      .state h3 { color: var(--ink); }

      @media (max-width: 900px) {
        .hero-grid { grid-template-columns: 1fr; }
        .hero-gauge { order: -1; }
        .filters { grid-template-columns: 1fr 1fr; }
        .job { grid-template-columns: 1fr; }
        .job-score { border-left: none; border-top: 1px solid var(--hairline); padding-left: 0; padding-top: 18px; flex-direction: row; justify-content: space-between; }
        .breakdown { grid-template-columns: repeat(2, 1fr); }
      }
      @media (max-width: 560px) {
        .filters { grid-template-columns: 1fr; }
        .job-score { flex-direction: column; }
      }
    `,
  ],
})
export class MatchesComponent implements OnInit {
  readonly matches = signal<MatchResponse[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly needsProfile = signal(false);

  search = '';
  locationFilter = '';
  workMode: WorkMode = 'ANY';
  minScore = 0;

  // FormsModule ngModel writes to plain fields; expose them as signals via getters for computed().
  private readonly tick = signal(0);

  readonly best = computed(() => {
    const list = this.matches();
    return list.length ? list[0] : null;
  });
  readonly strongCount = computed(() => this.matches().filter((m) => m.matchScore >= 70).length);

  readonly filtered = computed(() => {
    this.tick();
    const q = this.search.trim().toLowerCase();
    const loc = this.locationFilter.trim().toLowerCase();
    return this.matches().filter((m) => {
      if (m.matchScore < this.minScore) return false;
      if (this.workMode === 'REMOTE' && !m.remote) return false;
      if (this.workMode === 'ONSITE' && m.remote) return false;
      if (q && !(`${m.title} ${m.companyName}`.toLowerCase().includes(q))) return false;
      if (loc && !((m.location || '').toLowerCase().includes(loc))) return false;
      return true;
    });
  });

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.load();
  }

  // ngModelChange bump so the computed recomputes on filter edits.
  onFilterChange(): void {
    this.tick.update((n) => n + 1);
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.needsProfile.set(false);
    this.api.getMatches().subscribe({
      next: (data) => {
        this.matches.set(data);
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        const msg = err?.error?.message || '';
        if (err.status === 404 || /profile is not completed/i.test(msg)) {
          this.needsProfile.set(true);
        } else {
          this.error.set(msg || 'Something went wrong.');
        }
      },
    });
  }

  subScores(m: MatchResponse): { label: string; value: number }[] {
    return [
      { label: 'Skills', value: m.skillScore },
      { label: 'Role', value: m.roleScore },
      { label: 'Location', value: m.locationScore },
      { label: 'Experience', value: m.experienceScore },
    ];
  }

  band(score: number): string {
    if (score >= 80) return 'excellent';
    if (score >= 60) return 'strong';
    if (score >= 40) return 'possible';
    return 'low';
  }

  bandLabel(score: number): string {
    if (score >= 80) return 'Excellent match';
    if (score >= 60) return 'Strong match';
    if (score >= 40) return 'Possible match';
    return 'Low match';
  }
}
