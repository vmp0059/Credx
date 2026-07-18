# CredX — 8-Minute Demo Script

> Spoken lines are plain text. `[Bracketed italics]` are stage directions — what to click/show.
> Total ≈ 8:00. Have the backend running and the app open on the **sign-in screen** before you start.

---

## 0:00 – 0:40 · Hook + the problem  (40s)

"Every student hits the same wall at placement season: hundreds of job postings, and no honest way to know which ones they actually fit. Job boards show you *everything* and rank by keywords or recency — not by *you*.

CredX fixes that. You build one profile, and every open role gets scored against it with a transparent **Match Score** — and, importantly, we do the matching **entirely in-house, with no third-party or AI API**. That constraint isn't a limitation we worked around; it's the whole point of the engineering."

---

## 0:40 – 2:10 · What we built + architecture  (90s)

`[Stay on the sign-in screen — the split layout with the dark gradient panel is a good backdrop.]`

"Two pieces. A **Spring Boot** backend and an **Angular 19** single-page app.

The backend is layered cleanly — controllers, services, repositories. Auth is **JWT on Spring Security**, with two roles: students and employers. Data lives in **PostgreSQL** — students, jobs, skills, and the joins between them.

The important part is what the browser talks to: **only our own API.** A match request goes browser → our API → our database and back. No call goes out to a job board or an AI service to compute a score. The intelligence — skill detection, the scoring model, résumé parsing — all runs in our own process.

The frontend is standalone Angular components with a typed HTTP client that only ever hits our API, in a deliberately restrained design system — near-black on near-white, one accent gradient saved for the score gauge.

Let me show you the whole flow."

---

## 2:10 – 2:45 · Sign up  (35s)

`[Click "Create an account". Type an email + password. Submit.]`

"A student signs up — this returns a JWT that the app stores and attaches to every request. Spring Security validates it on the way in and knows this is a *student*, which gates what they can see.

`[App lands on the Profile page.]`

And we're dropped straight into building the profile — because the profile is what the whole engine runs on."

---

## 2:45 – 4:15 · Profile + résumé auto-fill  (90s)

"They *could* fill this by hand — preferred role, location, experience, skills.

`[Type a preferred role e.g. "Backend Engineer", location "Remote", experience "1".]`

But here's the feature I like most. Instead of typing skills one by one —

`[Click the "Auto-fill from your résumé" upload zone and pick a PDF résumé.]`

— they upload a résumé. Watch the skills panel.

`[Skills populate; the file name and a "Found N skills" note appear.]`

That just read the PDF **locally** — Apache PDFBox pulls the text, and our own skill dictionary picks out the technologies — and auto-filled the profile. **No LLM, no external parser, nothing left our server.** That matters for a platform handling résumés and GPA.

`[Point at the filename chip and the Quick-add row.]`

It shows exactly which file it read, and the quick-add chips stay available — and they're smart: they only offer skills you don't already have.

`[Click "Save & see matches".]`

Save — and now the engine runs."

---

## 4:15 – 6:30 · Matches dashboard + how scoring works  (135s)

`[Matches dashboard loads. Let the hero gauge and stats land for a second.]`

"This is the payoff. Every open job, scored and ranked. Up top, the headline result — our best match with a big gauge — and a quick summary: how many matches, how many are strong, the top score.

`[Scroll to the first job card.]`

Now the part judges care about: **this number is not a guess, and it's not a black box.** Look at the four bars under each card — **Skill, Role, Location, Experience.** The Match Score is a **weighted blend** of those four:

- **Skills carry 50%** — we scan the job's description against our skill dictionary to find what it *actually asks for*, then measure how much of that you have. And it's precise: `Java` does **not** match `JavaScript`.
- **Role is 20%** — how well your preferred role lines up with the job title.
- **Location is 15%** — remote, or a match on your preferred city.
- **Experience is 15%** — you versus the job's minimum.

`[Point at the top card, e.g. the 72% Backend Intern.]`

So this 72% is literally: half from skills, plus role, plus location, plus experience — and we show you the breakdown *and* which skills matched, right here with the green ticks, and which ones you're missing.

`[Point at the matched "✓" chips and the "nice to add" chips.]`

That last part is quietly powerful — it's not just a score, it's *advice*: 'add these two skills and this jumps into the 90s.' Every number on this screen is explainable back to a rule we wrote."

---

## 6:30 – 7:10 · Filters  (40s)

`[Use the filter bar: pick "Remote only", then bump "Min match score".]`

"And it's a real dashboard — filter by role or company, by location, by work mode, by a minimum score. Watch the list re-rank live.

`[Show the list narrowing.]`

Everything's instant because it's all computed on our side against data we already hold — there's no third party in the loop to be slow or rate-limit us on stage."

---

## 7:10 – 8:00 · The constraint + close  (50s)

"So, to bring it back to the brief. The rule was **no direct API call.** We didn't dodge that by faking a score on the frontend — we *earned* it: a real skill-extraction step, a real multi-criteria scoring model, real local PDF parsing. Nameable computer science, not a prompt to someone else's model.

And it buys us three things that actually matter: it's **explainable** — every score decomposes into reasons; it's **private** — résumés and GPA never leave our infrastructure to be scored; and it's **dependable** — no external uptime, rate limit, or latency between a student and their matches.

That's CredX: build a profile once — or just drop in a résumé — and see the roles you genuinely fit, with the honesty of a score you can actually inspect. Thank you."

---

## Cheat sheet — numbers to remember

| Thing | Value |
|---|---|
| Match Score weights | Skill **50** · Role **20** · Location **15** · Experience **15** |
| Stack | Spring Boot 3.3.5 (Java 17) · Angular 19 · PostgreSQL · JWT |
| Résumé parsing | Apache PDFBox + local skill dictionary (no external API) |
| Worked example | Java/Spring student → Backend Intern = **72%** (44·.5 + 100·.2 + 100·.15 + 100·.15) |

## If asked "why not use an LLM / OpenRouter for parsing?"
"Because the brief forbids direct third-party API calls — and an LLM is exactly that. We get the same résumé-to-skills result locally with PDFBox and our own dictionary, so we keep the score explainable, private, and dependency-free."

## Timing safety valve
If you're running long, compress the **Filters** section to 15 seconds ("and you can filter live by role, location, remote, and score") and go straight to the close.
