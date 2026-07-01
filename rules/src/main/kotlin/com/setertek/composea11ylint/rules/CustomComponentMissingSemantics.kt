package com.setertek.composea11ylint.rules

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtNamedFunction

/**
 * Rule 4 — custom interactive component missing semantics.  WCAG 4.1.2.
 *
 * Flags a `@Composable` function that is a reusable interactive widget — it takes an interaction
 * handler parameter (onClick / onToggle / onValueChange / onCheckedChange / onSelect) and applies
 * a raw interaction modifier (clickable / toggleable / selectable / combinedClickable) — but
 * exposes no `semantics` block and no `Role.` anywhere in its body.
 *
 * False-positive discipline (see .claude/skills/compose-a11y-rules):
 *  - Requires BOTH a handler parameter AND a raw interaction modifier, so screen-level composables
 *    that merely contain clickable children are not flagged.
 *  - Any `semantics` or `Role.` in the body (e.g. `toggleable(role = Role.Switch)`) clears it.
 *  - Non-`@Composable` functions are ignored.
 */
class CustomComponentMissingSemantics(config: Config) : Rule(
    config,
    "Custom interactive composable exposes no role or semantics to assistive tech (WCAG 4.1.2). " +
        "Use toggleable/selectable with a Role, or add a Modifier.semantics { } block.",
) {

    override fun visitNamedFunction(function: KtNamedFunction) {
        super.visitNamedFunction(function)

        val isComposable = function.annotationEntries.any { it.shortName?.asString() == "Composable" }
        if (!isComposable) return

        val hasHandlerParam = function.valueParameters.any { param ->
            param.name in HANDLER_NAMES && (param.typeReference?.text?.contains("->") == true)
        }
        if (!hasHandlerParam) return

        val body = function.bodyExpression?.text ?: return
        val isInteractive = INTERACTION_MODIFIERS.any { body.contains(".$it") }
        if (!isInteractive) return

        if (body.contains("semantics") || body.contains("Role.")) return

        report(
            Finding(
                Entity.from(function.nameIdentifier ?: function),
                "Custom interactive composable '${function.name}' declares no role/semantics; " +
                    "a screen reader cannot convey its purpose or state.",
            ),
        )
    }

    private companion object {
        val HANDLER_NAMES = setOf("onClick", "onToggle", "onValueChange", "onCheckedChange", "onSelect")
        val INTERACTION_MODIFIERS = listOf("clickable", "toggleable", "selectable", "combinedClickable")
    }
}
