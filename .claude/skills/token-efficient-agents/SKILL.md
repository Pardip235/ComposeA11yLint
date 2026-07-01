---
name: token-efficient-agents
description: How to work on the ComposeA11yLint repo with Cowork and agents/subagents while spending the fewest tokens. Load this before any multi-file or multi-step task — scaffolding the engine, implementing several rules, running an audit, refactoring across files — or whenever you're about to read a lot of code, spawn subagents, or aren't sure how to keep context lean. Trigger for "do this efficiently", "without burning tokens", "use subagents", "how should I split this work", or onboarding a fresh agent. This is the recommended working method for the repo.
---

# Token-efficient work on ComposeA11yLint

The expensive resource is **context** — every token read sits in the window for the rest of the task. The cheapest agent is the one that reads the least to do the job correctly. This skill is the recommended method for keeping audits and engine work fast and cheap. It generalizes the orchestrator + cache pattern proven in the `compose-a11y-audit` skill.

## The five habits (in priority order)

### 1. Scope before you read
Never read whole files to find out what's relevant. Use `grep`/`glob` first: search for `@Composable`, `fun .*Screen`, `Modifier.clickable`, the call site you care about. Build a worklist of *which* files and *which* line ranges matter, then read only those slices with `Read`'s `offset`/`limit`. Reading a 600-line file to use 30 lines is the most common waste.

### 2. Progressive disclosure — load one reference at a time
The skills here are deliberately split: a thin `SKILL.md` plus `references/` files. Load a reference only at the step that needs it. Implementing rule 2? Open the rule-2 section, not the whole rule catalog, not all the guideline files. The `compose-a11y-audit` skill ships per-guideline reference files for exactly this reason — pull `guideline-wcag22.md` only when mapping WCAG, not by default.

### 3. Thin orchestrator + focused subagents
For anything spanning multiple files or screens, keep the **top-level context lean** and fan work out:

- **Orchestrator** does cheap scoping (grep/glob, read the cache, build the worklist) and never reads every file body itself.
- **One subagent per unit of work** (per screen, per rule) gets a **tight payload**: only the code slice it needs + only the relevant reference + a summary of shared context — never the whole repo.
- Subagent returns a **compact structured result** (JSON rows, a diff, a verdict) — not a narrative and not the files it read. The orchestrator merges results.

Subagent payload template:
```
Task: <implement rule X / audit screen Y>.
Inputs: <the single composable or file slice>, <the one relevant reference section>.
Shared context (do not re-read): <cache/worklist summary>.
Return ONLY: <JSON rows | unified diff | verdict>. No prose, no file dumps.
```

Launch independent subagents in parallel (one message, multiple tool calls). Don't also run the same search yourself after delegating it — wait for the result.

### 4. Cache verdicts so shared work happens once
Compose UIs reuse components (`PrimaryButton`, `AppTextField`, cards). Audit/reason about a reusable component **once**, store the verdict keyed by a content hash, and on later features reference the cached verdict instead of re-reading the composable. This is the single biggest saver on a real codebase. The `compose-a11y-audit` skill implements this as `.a11y-audit/component-cache.json` with a `cache_tool.py` hasher — reuse that machinery rather than re-deriving it. Cache only reusable, self-contained components; never cache whole screens.

### 5. Return conclusions, not transcripts
When a subagent or search finishes, keep the **conclusion**, drop the raw material. Don't echo file contents back into the main thread "to be safe." Don't re-read a file you just edited to verify — the edit tool already confirmed success. Summaries over dumps, every time.

## Anti-patterns (these quietly burn tokens)

- Reading the entire repo "to get context" before a narrow task. (Grep first.)
- Loading every `references/` file up front. (Load on demand.)
- Doing all screens inline in one fat context instead of fanning out to subagents.
- Re-auditing a component already in the cache.
- Re-reading a file right after editing it to confirm the change.
- Pasting long tool outputs back into the conversation as a "recap".
- Spawning a subagent and then redundantly doing its work in the main thread too.

## When subagents aren't available (plain Cowork/claude.ai)

Run the same steps **inline, one unit at a time**, still honoring the cache and progressive disclosure. The cache and grep-first scoping save tokens even without parallel subagents — the orchestration shape is what changes, not the discipline.

## Quick decision guide

- Single small edit, known file → just do it; no orchestration overhead.
- Touches 3+ files or several rules/screens → orchestrator + subagents.
- Anything involving reusable components on a real codebase → use the component cache.
- Need a guideline/WCAG detail → load that one reference section, then drop it.
