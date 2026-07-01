# Findings JSON schema — the engine ↔ reporter contract

This is the **stable contract** between the detection engine and any reporter (free now, paid later).
Treat it as versioned: additive changes only, never rename or repurpose a field. The implementation
lives in `rules/src/main/kotlin/com/setertek/composea11ylint/report/` (`JsonReporter`, `A11yReport`,
`RuleCatalog`).

## Top-level report object

```json
{
  "schemaVersion": 1,
  "tool": "ComposeA11yLint",
  "summary": { "issues": 7, "files": 3, "high": 2, "medium": 4, "low": 1 },
  "findings": [ /* array of findings as below */ ]
}
```

## One finding (week-one shape)

```json
{
  "rule": "MissingContentDescription",
  "file": "ui/login/LoginScreen.kt",
  "line": 36,
  "severity": "high",
  "wcag": "1.1.1",
  "message": "Image contentDescription is junk (\"ic_logo\")."
}
```

## Field reference

| Field | Type | Required | Notes |
|---|---|---|---|
| `rule` | string | yes | Rule id = the detekt rule class simple name (e.g. `MissingContentDescription`, `TouchTargetSize`, `ClickableWithoutRole`, `CustomComponentMissingSemantics`, `VisualHeadingWithoutHeading`). |
| `file` | string | yes | Path relative to the analyzed project root. |
| `line` | int | yes | 1-based line of the offending construct. |
| `severity` | string | yes | One of `high` \| `medium` \| `low`. Fixed per rule via `RuleCatalog`. |
| `wcag` | string | yes | WCAG 2.2 success-criterion number, e.g. `1.1.1`, `2.5.8`, `4.1.2`, `1.3.1`. Fixed per rule via `RuleCatalog`. |
| `message` | string | yes | The rule's human-readable detail for this occurrence (what is wrong + the concrete fix hint). |

`severity` and `wcag` are not carried by the raw detekt finding — they are looked up from the rule id
in `RuleCatalog`, the single source of truth that must stay in lockstep with the rule classes and the
`compose-a11y-rules` skill.

## Rules of the contract

- **`schemaVersion` is mandatory.** Bump only for breaking changes; prefer additive optional fields so
  old readers keep working.
- **Never invent fields per-rule.** If a rule needs extra data, add an optional field here first.
- **Deferred to the paid reporter:** structured remediation (separate `element` / `current` /
  `suggested_fix` fields, the EN 301 549 clause mapping, formatted exports). The free engine emits the
  fields above; the paid layer joins on `rule` + `wcag` to add clause numbers and richer fixes. Keep
  that mapping out of the open engine.
