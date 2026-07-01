---
name: project-context
description: Load when working on the ComposeA11yLint repo and you need to know what this project is, what is in scope this week, how the engine is architected, or where the findings JSON contract is defined. Trigger for "what is this project", "what are we building", "what's the architecture", "what's in scope", "where does X live", planning a rule, wiring detekt, the findings schema, the Markdown reporter, the Gradle plugin, or onboarding a new agent/subagent to this codebase. Read this before starting any non-trivial task in this repo so the agent shares the same mental model and respects the this-week scope guardrails.
---

# ComposeA11yLint — project context

ComposeA11yLint is a **build-time static analyzer for Jetpack Compose accessibility**. It parses Kotlin/Compose source (AST, via detekt) and flags accessibility issues mapped to WCAG — no device, no emulator, no runtime. The issue is caught in code review / on every commit, not after deploy.

**One-line pitch (put on every surface):** *"Catches Jetpack Compose accessibility issues in your code at build time — before you ever open the app."*

Package: `com.setertek.composea11ylint`. License: Apache-2.0 (free, open source).

## This is "this week" scope only

We are shipping the **smallest useful free thing** to probe demand (installs + GitHub stars), and laying the **engine foundation**. We are NOT building the paid product this week. Before you build anything, confirm it is in scope — see `references/scope-guardrails.md`. If it smells like monetization (license keys, premium/conformance reports, EN 301 549 statement, cloud, billing, formatted .xlsx/PDF), it is **deferred**: write it in `BACKLOG.md`, do not build it.

The full 90-day roadmap lives in `.claude/docs/a11y-compliance-mvp-brief.md` (gitignored, strategy/pricing — do not quote publicly or commit). This week's plan is `.claude/docs/1-week-ship-sheet.md`. Read those only when you need roadmap/positioning context; for day-to-day building, this skill plus its references is enough.

## What ships this week

A detekt-based static analyzer with **3–5 rules** (3 acceptable, 5 the target), runnable locally and in CI, emitting console output + a simple Markdown report. Distributed as a Gradle plugin / GitHub repo (channel we control), submitted to JetBrains Marketplace in parallel. **No source ever leaves the machine. Zero network calls. No telemetry.**

The rules, in priority order, are specified in the `compose-a11y-rules` skill. Build them in that order; cut from the bottom if time runs short.

## Architecture in one screen

```
Compose/Kotlin source ──► detekt custom rules ──► Findings (stable JSON schema)
   (stays local)            (AST / Kotlin PSI)        │
                                                       ├─► console summary  ("N issues across M files")
                                                       └─► Markdown report   (grouped by file, WCAG + fix columns)
```

- **Build on detekt's custom-rule API.** You inherit AST traversal (Kotlin PSI), config handling, CI report formats (sarif/xml/txt), and Gradle wiring for free. Do NOT hand-roll a compiler frontend — that is the difference between a 1-week ship and a 3-week ship.
- **Each rule = one detekt `Rule` class** with a focused unit test using `LoginScreen.kt` + minimal snippets as fixtures.
- **Findings JSON is the contract** between engine and any future reporting layer. Keep it stable — the paid layer will reuse it. Schema in `references/findings-schema.md`.
- **Reporter:** Findings JSON → grouped Markdown report + a one-line console summary. Nothing fancier this week.

Full detail (modules, package layout, build wiring, fixtures): `references/architecture.md`.

## Decisions already made (do not re-litigate)

- Local-first: analysis runs on the customer's machine/CI; source never sent.
- detekt custom rules, not a bespoke compiler frontend.
- Static analysis first; runtime/emulator is a later phase.
- One stack only: Jetpack Compose / Kotlin. SwiftUI / RN are later.
- **5 solid rules beat 20 flaky ones** — false positives are what get a dev tool uninstalled. Precision over coverage, always.

## How to position against existing tools

We are **complementary** to runtime tools (Android Ally, Accessibility Scanner, Google's framework), not competitive. Theirs: runtime, on-device, manual, after deploy. Ours: build-time, source, automatic, in code review. Never collide in name or function with "Android Ally" / "A11y Ally" / "Ally Keys". Naming rules (JetBrains): no "Plugin"/"IntelliJ"/"JetBrains" in the name, no leading-"A" gaming. The name `ComposeA11yLint` is already chosen.

## Working agreement for agents

1. Read `references/scope-guardrails.md` before building — confirm the task is in this-week scope.
2. Reuse the stable findings schema (`references/findings-schema.md`) — don't invent fields.
3. Apply rule logic from the `compose-a11y-rules` skill; don't reinvent verdict rules.
4. Keep context lean — see the `token-efficient-agents` skill for the orchestrator + subagent pattern and progressive disclosure. Don't read the whole repo into context.
5. The strategy briefs in `.claude/docs/` are **private** — never commit them, never paste pricing/positioning into public artifacts (README, marketplace, commits).

## Reference files (load only when needed)

- `references/architecture.md` — module layout, detekt wiring, reporter design, fixtures, test strategy.
- `references/findings-schema.md` — the stable Findings JSON contract + examples.
- `references/scope-guardrails.md` — the ships / deferred line, plus the false-positive discipline.
