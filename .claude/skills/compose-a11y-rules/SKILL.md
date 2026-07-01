---
name: compose-a11y-rules
description: The rule specification for ComposeA11yLint's detekt engine — what each accessibility rule flags, its WCAG mapping, severity, good/bad Compose examples, and the static-determinability guardrail that prevents false positives. Load this when implementing, testing, tuning, or reviewing any analyzer rule, when deciding whether a code pattern should fire, when writing rule fixtures, or when someone asks "what should rule N flag" / "is this a false positive" / "what WCAG does this map to". This is the authoritative verdict logic; do not reinvent it.
---

# ComposeA11yLint rules — the engine specification

Five rules, in build priority order. Ship whatever is solid by end of week — **3 acceptable, 5 the target.** Cut from the bottom (rule 5 first) if time runs short. Each rule is one detekt `Rule` class with a focused unit test against the fixtures (`LoginScreen.kt` should fire every rule; `PrimaryButton.kt` should pass).

**The golden guardrail (applies to every rule):** fire **only when the violation is statically determinable.** If the value is dynamic, computed, or reached through indirection you can't resolve from the AST, **stay silent.** A missed issue is far cheaper than a false positive — false positives get the tool uninstalled. When in doubt, don't report.

Each finding emits: `rule`, `file`, `line`, `severity`, `wcag`, `element`, optional `current`, and a one-line `fix` (schema in the `project-context` skill → `references/findings-schema.md`).

---

## Rule 1 — missing / empty / junk content description  ·  `missing-content-description`  ·  WCAG 1.1.1  ·  high

Flag an `Image` or `Icon` that is interactive or meaningful and has `contentDescription` that is `null`, `""`, or a **resource-id-looking junk string** (e.g. `"ic_logo"`, `"img_24"`, `"icon"`, `"image"`, matches `^(ic_|img_|image|icon)`).

```kotlin
// FAIL — null on an interactive icon
IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = null) }
// FAIL — junk resource-id string
Image(painterResource(R.drawable.logo), contentDescription = "ic_logo")

// PASS — real label
Image(painterResource(R.drawable.user_avatar),
    contentDescription = stringResource(R.string.avatar_of, user.name))
// PASS — decorative, paired with adjacent text (null is correct here)
Row { Icon(Icons.Default.Warning, contentDescription = null); Text(stringResource(R.string.error)) }
```

Determinability: only flag when `contentDescription` is a literal you can read (`null`, string literal, obvious junk). A `stringResource(...)` or variable → assume intentional, **do not flag**. Decorative icons paired with text legitimately use `null`; don't flag a `null` on a clearly decorative element when you can't prove it's interactive.

---

## Rule 2 — touch target below 48dp  ·  `touch-target-too-small`  ·  WCAG 2.5.8  ·  high

Flag a clickable element with a **statically determinable** `Modifier.size(<48.dp)` (or width/height both < 48dp) and no compensating `sizeIn(min...)`, `defaultMinSize`, or `minimumInteractiveComponentSize()`.

```kotlin
// FAIL — 24dp clickable, no compensation
Box(Modifier.size(24.dp).clickable { onTap() })

// PASS — explicit 48dp
Box(Modifier.size(48.dp).clickable { onTap() })
// PASS — IconButton (48dp default) / minimumInteractiveComponentSize()
IconButton(onClick = onTap) { Icon(...) }
```

Determinability: only when the dp literal is visible in the modifier chain. A size from a variable/dimension resource → don't flag. Material 3's `LocalMinimumInteractiveComponentSize` enforces this by default; a site that overrides it to `Dp.Unspecified` is a red flag (note in `fix` text, but only flag the concrete sub-48 case).

---

## Rule 3 — clickable without role/label  ·  `clickable-without-role`  ·  WCAG 4.1.2  ·  high

Flag `Modifier.clickable { }` on an element that has **no `Role` semantic** and **no accessible label** (no `onClickLabel`, no `semantics { role / contentDescription }`, no child `Text`/labeled content you can see).

```kotlin
// FAIL — opaque clickable, no role, no label
Card(Modifier.clickable { onSelect() }) { Icon(Icons.Default.Check, contentDescription = null) }

// PASS — role declared
Card(Modifier.selectable(selected = isSelected, onClick = onSelect, role = Role.RadioButton)) { ... }
// PASS — click label gives context
Modifier.clickable(onClickLabel = stringResource(R.string.expand_section), onClick = onExpand)
```

Determinability: if the clickable wraps visible labeled content (a `Text` child) it may be acceptable — be conservative and only fire when there is clearly no role AND no resolvable label in the immediate subtree. Standard Material components (`Button`, `IconButton`, `Checkbox`, `Switch`) already carry a role — don't flag those.

---

## Rule 4 — custom component missing semantics  ·  `custom-component-missing-semantics`  ·  WCAG 4.1.2  ·  medium

Flag a **custom interactive composable** (a non-Material composable that takes an `onClick`/`onValueChange` or applies `clickable`/`toggleable`) that has **no `semantics { }` block and no role anywhere** in its modifier chain.

```kotlin
// FAIL — custom toggle, no role, no state, no semantics
@Composable fun PowerToggle(isOn: Boolean, onToggle: () -> Unit) {
    Box(Modifier.clickable { onToggle() }) { /* draws a custom switch */ }
}

// PASS — state + role exposed
Modifier.toggleable(value = isOn, onValueChange = onToggle, role = Role.Switch)
// PASS — explicit semantics
Modifier.semantics { stateDescription = if (isExpanded) "expanded" else "collapsed" }
```

Determinability: only flag composables you can see are interactive (they expose a click/toggle handler or apply an interaction modifier). Don't flag pure layout/display composables. This overlaps rule 3 by design; emit the most specific finding and avoid double-reporting the same line.

---

## Rule 5 — visual heading without `heading()`  ·  `visual-heading-without-heading`  ·  WCAG 1.3.1  ·  low  ·  (cut first if short on time)

Flag a `Text` styled as a heading (a heading-scale typography token, e.g. `MaterialTheme.typography.headlineSmall` / `headlineMedium` / `titleLarge`) that lacks `Modifier.semantics { heading() }`.

```kotlin
// FAIL — looks like a heading, not marked
Text(stringResource(R.string.profile), style = MaterialTheme.typography.headlineSmall)

// PASS — heading semantic present
Text(stringResource(R.string.profile), style = MaterialTheme.typography.headlineSmall,
    modifier = Modifier.semantics { heading() })
```

Determinability: only when the style argument is a recognizable heading-scale token literal. Body/label styles → don't flag. This is the highest-false-positive-risk rule (visual style ≠ semantic heading intent), which is why it is lowest priority and the first to cut.

---

## What is explicitly NOT a rule this week

These exist in the broader audit logic but are **deferred** (too dynamic, runtime-only, or lower signal for a static week-one tool): error/state announcement on dynamic content, color-as-only-signal, focus order, `mergeDescendants` grouping, live regions, `Canvas` semantics, list `collectionInfo`. They live in the full audit reference and may become rules later. Don't implement them now.

## Cross-cutting rules of thumb

- **Don't translate.** Audit/flag in the codebase's language; Norwegian code → Norwegian junk-label detection too.
- **Don't invent.** If a string/size comes from an unseen resource, treat it as intentional and stay silent.
- **One finding per real issue.** When rules 3 and 4 both match a line, emit the more specific one.
- **Be specific in `fix`.** Name the construct and the concrete change ("add `role = Role.Switch`", "set `contentDescription` via `stringResource`").

## Provenance

This spec distills the `compose-a11y-audit` skill's verdict logic (`references/checklist.md`, `role-mapping.md`) down to the static-determinable subset shippable this week. For the fuller per-rule pass/fail catalog and TalkBack role/state mapping, that audit skill is the source.
