# ComposeA11yLint — agent skill set

Local context for working on this repo with Cowork / agents. Three skills plus the private strategy briefs. Read `project-context` first; it points to everything else.

## Skills

| Skill | Use it when | Key references |
|---|---|---|
| **project-context** | Starting any non-trivial task. What the project is, this-week scope + guardrails, engine architecture, the findings JSON contract. | `architecture.md`, `findings-schema.md`, `scope-guardrails.md` |
| **compose-a11y-rules** | Implementing/testing/tuning a detection rule, or deciding whether a pattern should fire. The 5 rule specs, WCAG mapping, good/bad examples, false-positive guardrail. | — (self-contained) |
| **token-efficient-agents** | Any multi-file / multi-step task. Orchestrator + subagents, progressive disclosure, component caching, scope-before-you-read. | — (self-contained) |

## How they fit together

`project-context` is the map: it sets scope and architecture and defers to `compose-a11y-rules` for verdict logic and to `token-efficient-agents` for *how* to do the work cheaply. Start there, load a rule section or a reference only when a step needs it.

## Recommended flow for a new task

1. Read `project-context/SKILL.md` → confirm the task is in this-week scope (`scope-guardrails.md`).
2. If it spans multiple files/rules, read `token-efficient-agents/SKILL.md` and plan an orchestrator + subagent split.
3. For rule work, open the relevant rule section in `compose-a11y-rules/SKILL.md`.
4. Reuse the stable findings schema; don't invent fields.

## Private briefs (`../docs/`, gitignored)

`a11y-compliance-mvp-brief.md` (full 90-day roadmap, pricing, positioning) and `1-week-ship-sheet.md` (this week's plan) live in `.claude/docs/` and are **gitignored — never commit them and never paste pricing/positioning into public artifacts.** The skills above carry all the technical context you need for day-to-day building; open the briefs only for roadmap or positioning questions.

## Committing

The `.claude/skills/` folder is safe to commit (technical guidance, no secrets) if you want to share it with future collaborators. `.claude/docs/` is excluded by `.gitignore`. If you'd rather keep the skills local too, add `.claude/skills/` to `.gitignore` as well.
