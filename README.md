<div align="center">

# CredX — Smart Job Matching Dashboard

**Students build a profile once; every open role is scored, ranked, and explained against it — with a transparent Match Score and zero third‑party matching APIs.**

[![Java](https://img.shields.io/badge/Java-17-orange)](https://openjdk.org/projects/jdk/17/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Angular](https://img.shields.io/badge/Angular-19-DD0031?logo=angular&logoColor=white)](https://angular.dev/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15%2B-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Security](https://img.shields.io/badge/Auth-JWT%20%2B%20Spring%20Security-informational)](#security)
[![No external matching API](https://img.shields.io/badge/matching-100%25%20in--process-success)](#the-matching-engine)

</div>

---

## What it does

A student signs up, fills in a profile (skills, preferred role, location, experience) — or **uploads a résumé and lets the app read the skills out for them** — and CredX scores **every open job** against that profile. Each listing shows a **Match Score (0–100)** that breaks down into four named sub‑scores, so the ranking is never a black box.

The design brief carried one hard constraint: **no direct third‑party API calls for the matching.** CredX honors it literally — the scoring engine and the résumé skill extractor both run **in‑process, on data we own.** That constraint isn't worked around; it's the reason the algorithm exists.

### Highlights

- 🎯 **Explainable Match Score** — a weighted model over *Skill · Role · Location · Experience*, each sub‑score surfaced on every card.
- 📄 **Local résumé parsing** — upload a PDF/text résumé; Apache PDFBox extracts the text and a local skill dictionary auto‑fills the profile. No LLM, no external API.
- 🔎 **Live filtering** — by role/company, location, work mode (remote/on‑site), and minimum score.
- 🔐 **JWT auth** with role separation (students / employers) on Spring Security.
- 🎨 **Considered UI** — an Angular 19 single‑page app in a restrained, Vercel/Geist‑inspired design system, with a hand‑drawn SVG gauge for the score.

---

## Architecture

```mermaid
flowchart LR
  subgraph Client["Angular 19 SPA"]
    UI["Auth · Profile · Matches dashboard<br/>(SVG Match Score gauge)"]
  end
  subgraph Server["Spring Boot 3.3.5 — self-contained"]
    direction TB
    CTRL["REST controllers<br/>(/auth /students /matches /employers)"]
    SEC["Spring Security + JWT filter"]
    ENGINE["MatchingService<br/>(weighted-sum scoring)"]
    RESUME["ResumeSkillService<br/>(PDFBox + SkillCatalog)"]
    REPO["Spring Data JPA repositories"]
  end
  DB[("PostgreSQL")]

  UI -- "first-party REST/JSON only" --> CTRL
  CTRL --> SEC
  CTRL --> ENGINE
  CTRL --> RESUME
  ENGINE --> REPO
  RESUME --> ENGINE
  REPO --> DB
```

The only network hop a matching request makes is **browser → CredX API**. No outbound call to any job board or AI service is required to compute a score.

> An optional Greenhouse job‑import integration ships in the codebase but is **disabled by default** — the core product runs fully offline of third parties.

---

## The matching engine

Every open job is scored with a **Weighted Sum Model** — a standard multi‑criteria decision technique — over four independent, normalized sub‑scores:

| Criterion | Weight | How it's computed |
|---|:---:|---|
| **Skill fit** | **50%** | The job's title + description is scanned against a local technology dictionary to find the skills it *asks for*; the score is the share of those you have. Matching is token‑level, so `Java` ≠ `JavaScript`. |
| **Role fit** | **20%** | Overlap between your preferred role and the job title (filler words like *engineer/intern* are ignored). |
| **Location fit** | **15%** | Remote jobs score full; otherwise your preferred location is compared to the job's. |
| **Experience fit** | **15%** | Your years vs. the job's minimum; at/above → full, below → a graded penalty. |

```
Match Score = round( 100 · (0.50·Skill + 0.20·Role + 0.15·Location + 0.15·Experience) )
```

The four sub‑scores travel with the score in the API response, so the dashboard renders the breakdown with no second request.

### Worked example

A student with *Java, Spring Boot, Docker, Git*, preferred role *Backend Engineer*, *Remote*, *1 yr* against the seeded **Backend Engineering Intern** (remote, mentions 9 recognizable skills):

| Sub‑score | Value | Reason |
|---|:---:|---|
| Skill | 44 | 4 of the 9 skills the job asks for |
| Role | 100 | "Backend" matches the preferred role |
| Location | 100 | the job is remote |
| Experience | 100 | the job requires 0 years |

`0.50·44 + 0.20·100 + 0.15·100 + 0.15·100 = ` **72** → the number on the gauge.

---

## Tech stack

| Layer | Choice | Why |
|---|---|---|
| Backend | **Spring Boot 3.3.5** (Java 17) | Clean controller / service / repository layering keeps the matching engine isolated and unit‑testable. |
| Security | **Spring Security + JWT** (jjwt) | Stateless auth with `ROLE_STUDENT` / `ROLE_EMPLOYER` separation. |
| Persistence | **Spring Data JPA + PostgreSQL** | Relational model for students, jobs, skills, and their joins. |
| Résumé parsing | **Apache PDFBox** | Local PDF text extraction — no hosted parser. |
| Frontend | **Angular 19** (standalone components, signals) | Typed `HttpClient` against our own API only; lazy‑loaded routes. |
| Design | **Vercel / Geist‑inspired system** | Near‑black ink on a near‑white canvas, hairline cards, one gradient reserved for the gauge. |

---

## Getting started

### Prerequisites
- **JDK 17+**, **Maven**, **Node.js 18+ / npm**, and a running **PostgreSQL**.

### 1. Database
Create the database and a login role (defaults the app expects):
```sql
CREATE ROLE postgres LOGIN PASSWORD 'postgres';
CREATE DATABASE smart_job_matching OWNER postgres;
```
The connection is configured in [`src/main/resources/application.properties`](src/main/resources/application.properties) — adjust `spring.datasource.url` / credentials to match your instance. On first run the schema is created automatically and a set of demo jobs is seeded so there's something to match against.

### 2. Backend  →  http://localhost:8080/api
```bash
mvn spring-boot:run
```
Interactive API docs (Swagger UI): **http://localhost:8080/api/swagger-ui/index.html**

### 3. Frontend  →  http://localhost:4200
```bash
cd frontend
npm install
npm start
```
The dev server proxies `/api` to the backend (see [`frontend/proxy.conf.json`](frontend/proxy.conf.json)), so no CORS setup is needed.

### Try it
Create an account → **upload a résumé** (or add skills by hand) → set a preferred role/location → **Save & see matches**. The dashboard ranks every open job with its Match Score and breakdown.

---

## API overview

All responses are wrapped as `{ success, message, data }`. All endpoints except `/auth/**` require a `Bearer <token>`.

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/auth/register` · `/login` | Create account / sign in → returns JWT |
| `GET`  | `/api/students/me` | Current student profile |
| `PUT`  | `/api/students/me/profile` | Create/update profile |
| `GET` `PUT` | `/api/students/me/skills` | List / replace skills |
| `POST` | `/api/students/me/resume/skills` | **Extract skills from an uploaded résumé (local)** |
| `GET`  | `/api/matches` | **Ranked job matches with sub‑scores** |
| `POST` `GET` | `/api/employers/me/jobs` | Post / list an employer's jobs |
| `GET`  | `/api/employers/me/applicants` | Applicants for an employer's jobs |

---

## Project structure

```
Credx/
├── src/main/java/com/credx/jobmatching/
│   ├── auth/            # register · login · JWT issuance
│   ├── student/         # profile, skills, résumé upload
│   ├── employer/        # company profile, job posting, applicants
│   ├── job/             # job entity & repository
│   ├── matching/
│   │   ├── service/     # MatchingService — the scoring engine
│   │   ├── skill/       # SkillCatalog — shared skill dictionary
│   │   └── controller/  # GET /matches
│   ├── resume/          # ResumeSkillService — PDFBox extraction
│   ├── security/        # JWT filter, user details, entry points
│   └── bootstrap/       # DevJobSeeder — demo jobs on first run
└── frontend/src/app/
    ├── core/            # models, AuthService, ApiService, interceptor, guards
    └── features/
        ├── auth/        # sign in / register
        ├── profile/     # details + skills + résumé auto-fill
        └── matches/     # dashboard, filters, Match Score gauge
```

---

## Design notes

- **Constraint as a feature.** "No direct API call" is met by building the intelligence — token‑level skill detection, a taxonomy‑style weighted model, local PDF parsing — rather than delegating it. Nothing about a score depends on a third party's uptime, rate limit, or privacy policy.
- **Explainability over magic.** A single opaque percentage is easy; four labeled sub‑scores a student can inspect is more useful and more honest.
- **Privacy by construction.** Résumés, GPA, and work‑authorization details never leave the app's own infrastructure to be scored.


## Demo Link
- https://drive.google.com/file/d/1iW71YnkwwHq34ZTkagAHj_9qOKahrLQl/view?usp=drivesdk
