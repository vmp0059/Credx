import { CommonModule } from '@angular/common';
import { Component, Input, computed, signal } from '@angular/core';

/**
 * The Match Score gauge — a 180° arc with a grey track, a gradient value arc,
 * a needle, and the score in the centre. The one place we let the Vercel mesh
 * gradient onto the page outside the hero: it is the "final result" of the PS.
 */
@Component({
  selector: 'app-match-gauge',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="gauge" [style.width.px]="size">
      <svg [attr.viewBox]="'0 0 200 118'" width="100%" aria-hidden="true">
        <defs>
          <linearGradient [attr.id]="gid" x1="0" y1="0" x2="200" y2="0" gradientUnits="userSpaceOnUse">
            <stop offset="0" stop-color="#007cf0" />
            <stop offset="0.5" stop-color="#7928ca" />
            <stop offset="1" stop-color="#ff4d4d" />
          </linearGradient>
        </defs>
        <!-- track -->
        <path [attr.d]="trackPath" fill="none" stroke="#ebebeb" [attr.stroke-width]="thickness" stroke-linecap="round" />
        <!-- value -->
        <path
          [attr.d]="valuePath()"
          fill="none"
          [attr.stroke]="'url(#' + gid + ')'"
          [attr.stroke-width]="thickness"
          stroke-linecap="round"
        />
        <!-- ticks -->
        @for (t of ticks; track t) {
          <line [attr.x1]="t.x1" [attr.y1]="t.y1" [attr.x2]="t.x2" [attr.y2]="t.y2" stroke="#c4c4c4" stroke-width="1.2" />
        }
        <!-- needle -->
        <line
          x1="100"
          y1="100"
          [attr.x2]="needle().x"
          [attr.y2]="needle().y"
          stroke="#171717"
          stroke-width="3"
          stroke-linecap="round"
        />
        <circle cx="100" cy="100" r="5.5" fill="#171717" />
      </svg>
      <div class="readout" [style.top.%]="58">
        <span class="num" [style.font-size.px]="numSize">{{ display() }}</span><span class="pct" [style.font-size.px]="numSize * 0.45">%</span>
      </div>
    </div>
  `,
  styles: [
    `
      .gauge { position: relative; margin-inline: auto; }
      svg { display: block; }
      .readout {
        position: absolute; left: 0; right: 0; text-align: center;
        display: flex; align-items: baseline; justify-content: center; gap: 1px;
        font-family: var(--font-sans);
      }
      .num { font-weight: 700; color: var(--ink); letter-spacing: -0.03em; font-variant-numeric: tabular-nums; }
      .pct { font-weight: 600; color: var(--mute); }
    `,
  ],
})
export class MatchGaugeComponent {
  @Input() size = 160;
  @Input() thickness = 13;
  @Input() numSize = 34;

  @Input() set score(v: number) {
    this._score.set(Math.max(0, Math.min(100, Math.round(v || 0))));
  }
  private _score = signal(0);
  readonly display = computed(() => this._score());

  readonly gid = 'mg-' + Math.random().toString(36).slice(2, 9);

  private readonly cx = 100;
  private readonly cy = 100;
  private readonly r = 82;

  readonly trackPath = this.arc(0, 100);
  readonly valuePath = computed(() => this.arc(0, this._score()));

  readonly ticks = Array.from({ length: 6 }, (_, i) => {
    const t = i / 5;
    const a = this.angle(t);
    const outer = this.pt(this.r + 9, a);
    const inner = this.pt(this.r + 2, a);
    return { x1: outer.x, y1: outer.y, x2: inner.x, y2: inner.y };
  });

  readonly needle = computed(() => this.pt(this.r - 20, this.angle(this._score() / 100)));

  private angle(t: number): number {
    // 180° (left) → 0° (right)
    return 180 - 180 * t;
  }

  private pt(radius: number, angleDeg: number): { x: number; y: number } {
    const rad = (angleDeg * Math.PI) / 180;
    return { x: this.cx + radius * Math.cos(rad), y: this.cy - radius * Math.sin(rad) };
  }

  private arc(fromPct: number, toPct: number): string {
    const a0 = this.angle(fromPct / 100);
    const a1 = this.angle(Math.max(fromPct, toPct) / 100);
    const start = this.pt(this.r, a0);
    const end = this.pt(this.r, a1);
    const largeArc = a0 - a1 > 180 ? 1 : 0;
    if (Math.abs(a0 - a1) < 0.01) {
      // zero-length: draw a tiny dot-less path
      return `M ${start.x} ${start.y}`;
    }
    return `M ${start.x} ${start.y} A ${this.r} ${this.r} 0 ${largeArc} 1 ${end.x} ${end.y}`;
  }
}
