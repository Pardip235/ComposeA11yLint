# Scope guardrails — what ships this week vs what is deferred

Read this before building. If a task is not in SHIPS or in the rule set, it is next phase: write it in `BACKLOG.md` and move on. Protecting the week from scope creep is the single most important discipline.

## SHIPS this week (free, open source)

- A static analyzer for Jetpack Compose with **3–5 rules** (3 acceptable, 5 the target).
- Runs **locally and in CI**; no source ever leaves the machine.
- **Local output only:** console summary + a simple Markdown report file.
- Distributed as a Gradle plugin / GitHub repo (channel we control) — primary.
- Submitted to JetBrains Marketplace in parallel (don't gate launch on its 2–4 day review).

## DEFERRED — do NOT build this week

- License keys / entitlement gating
- Premium / paid reports
- EN 301 549 conformance report + Accessibility Statement
- Cloud dashboard, history, team features
- Payment / billing
- Formatted `.xlsx` / branded PDF output
- SwiftUI / React Native
- Runtime / emulator analysis

Anything that smells like monetization is next phase. This week is free-tool-only. The `.xlsx` tracker is the *future* carrot you mention in the README to gauge paid demand — you do not build it now.

## The false-positive discipline (non-negotiable)

**5 rock-solid rules beat 20 flaky ones.** False positives are the #1 reason a dev tool gets uninstalled, and they destroy the trust the whole funnel depends on. Therefore:

- A rule fires **only when the violation is statically determinable.** If a value is dynamic or reached through indirection you can't resolve, **stay silent** — a missed issue is far cheaper than a false alarm.
- Day 4 is a deliberate false-positive shakeout against a real open-source Compose app. Tune until clean.
- Prefer shipping 3 rules with near-zero false positives over 5 rules that misfire.

## README guardrail

The README's job is to (1) make the **build-time / source-code** distinction obvious vs runtime tools, and (2) passively capture paid-tier interest with a single line like "⭐ if you'd want EN 301 549 conformance reports" — **without building any of it.** Keep all strategy/pricing out of public text; that lives only in the gitignored `.claude/docs/` briefs.

## Decision gate (end of week)

The deliverable of the week is a **demand signal**: installs/downloads, GitHub stars/clones, and especially anyone asking "can it do compliance reports / EN 301 549 / Accessibility Statement?" — that sentence validates the paid thesis. Meaningful installs + compliance questions → build the paid layer. Crickets → cheap lesson, reassess before investing more.
