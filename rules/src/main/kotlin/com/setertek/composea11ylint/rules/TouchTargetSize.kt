package com.setertek.composea11ylint.rules

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtExpression

/**
 * Rule 2 — touch target below 48dp.  WCAG 2.5.8.
 *
 * Flags a `Modifier.size(...)` whose every statically determinable dp dimension is below 48,
 * when the same modifier chain makes the element interactive (clickable / selectable /
 * toggleable / combinedClickable) and has no size compensation
 * (minimumInteractiveComponentSize / sizeIn / defaultMinSize).
 *
 * False-positive discipline (see .claude/skills/compose-a11y-rules):
 *  - Only **literal dp values** are read (e.g. `24.dp`). A size from a variable, dimension
 *    resource, or any non-literal is not determinable → never flagged.
 *  - If ANY dimension is >= 48dp (e.g. `size(width = 60.dp, height = 24.dp)`) the element is
 *    not flagged — conservative, matching the spec's "both dimensions < 48dp".
 *  - Requires an interaction modifier in the same chain; a small non-interactive box is fine.
 *  - Material components with built-in targets (IconButton, etc.) don't use this chain shape,
 *    so they are not matched.
 */
class TouchTargetSize(config: Config) : Rule(
    config,
    "Clickable element is smaller than the 48dp minimum touch target (WCAG 2.5.8). " +
        "Use sizeIn(minWidth = 48.dp, minHeight = 48.dp) or minimumInteractiveComponentSize().",
) {

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        if (expression.calleeExpression?.text != "size") return

        val dpValues = expression.valueArguments.mapNotNull { dpValueOrNull(it.getArgumentExpression()) }
        if (dpValues.isEmpty()) return            // no determinable dp literal → stay silent
        if (dpValues.any { it >= MIN_TARGET_DP }) return  // a compliant dimension exists → don't flag

        val chain = enclosingChainText(expression)
        if (INTERACTION_MODIFIERS.none { chain.contains(it) }) return       // not interactive
        if (COMPENSATION_MODIFIERS.any { chain.contains(it) }) return       // already compensated

        val shown = dpValues.joinToString(" x ") { it.toCleanString() + "dp" }
        report(
            Finding(
                Entity.from(expression),
                "Touch target $shown is below the 48dp minimum for an interactive element.",
            ),
        )
    }

    /** Reads a literal like `24.dp` / `24f.dp` / `24.0.dp`; returns null for anything non-literal. */
    private fun dpValueOrNull(expr: KtExpression?): Double? {
        val dot = expr as? KtDotQualifiedExpression ?: return null
        if (dot.selectorExpression?.text != "dp") return null
        val number = dot.receiverExpression.text.removeSuffix("f").removeSuffix("F")
        return number.toDoubleOrNull()
    }

    /** Full text of the outermost modifier chain containing [start]. */
    private fun enclosingChainText(start: KtCallExpression): String {
        var node: KtExpression = start
        var parent = node.parent
        while (parent is KtDotQualifiedExpression || parent is KtCallExpression) {
            node = parent as KtExpression
            parent = parent.parent
        }
        return node.text
    }

    private fun Double.toCleanString(): String =
        if (this % 1.0 == 0.0) toInt().toString() else toString()

    private companion object {
        const val MIN_TARGET_DP = 48.0
        val INTERACTION_MODIFIERS = listOf("clickable", "selectable", "toggleable", "combinedClickable")
        val COMPENSATION_MODIFIERS = listOf("minimumInteractiveComponentSize", "sizeIn", "defaultMinSize")
    }
}
