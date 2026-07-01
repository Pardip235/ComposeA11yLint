package com.setertek.composea11ylint.rules

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtExpression

/**
 * Rule 3 — clickable without role/label.  WCAG 4.1.2.
 *
 * Flags `Modifier.clickable {}` / `Modifier.combinedClickable {}` on a container that exposes
 * no role and no accessible label: the clickable has no `onClickLabel` and no `role`, the
 * modifier chain has no `semantics`/`Role.`, and the element's content has a non-text child
 * (e.g. an `Icon`) but no `Text` / `stringResource` to name it.
 *
 * False-positive discipline (see .claude/skills/compose-a11y-rules) — only fires when there is
 * clearly no label:
 *  - `onClickLabel`, a `role` argument, or a `semantics`/`Role.` in the chain → not flagged.
 *  - Content containing `Text(` or `stringResource(` (a visible label) → not flagged.
 *  - Content with no child composable at all (custom-drawn widget) → deferred to Rule 4, not flagged.
 *  - No owning content block found → insufficient evidence, not flagged.
 *  - `selectable`/`toggleable` (which require a role argument) are out of scope here.
 *  - Standard Material components carry their own role and don't use this raw-clickable shape.
 */
class ClickableWithoutRole(config: Config) : Rule(
    config,
    "Clickable element exposes no Role and no accessible label (WCAG 4.1.2). " +
        "Add a role (e.g. Modifier.clickable(onClickLabel = ...)), a semantics block, or a visible Text label.",
) {

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)

        val callee = expression.calleeExpression?.text ?: return
        if (callee != "clickable" && callee != "combinedClickable") return

        // Already labeled / roled on the clickable call itself?
        val argNames = expression.valueArguments.mapNotNull { it.getArgumentName()?.asName?.asString() }
        if ("onClickLabel" in argNames || "role" in argNames) return

        // Role / semantics anywhere in the modifier chain?
        val chain = enclosingChainText(expression)
        if (chain.contains("semantics") || chain.contains("Role.")) return

        // Inspect the owning composable's content block.
        val ownerContent = nearestOwnerContentText(expression) ?: return  // no content block → stay silent
        if (!CHILD_CALL.containsMatchIn(ownerContent)) return              // empty/custom-drawn → Rule 4's job
        if (ownerContent.contains("Text(") || ownerContent.contains("stringResource(")) return // labeled → ok

        report(
            Finding(
                Entity.from(expression),
                "Interactive element has no role and no readable label; a screen reader announces only " +
                    "\"double-tap to activate\".",
            ),
        )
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

    /** Content (trailing-lambda) text of the nearest enclosing capitalized composable call, if any. */
    private fun nearestOwnerContentText(start: KtCallExpression): String? {
        val owner = generateSequence(start.parent) { it.parent }
            .filterIsInstance<KtCallExpression>()
            .firstOrNull { call ->
                call.lambdaArguments.isNotEmpty() &&
                    call.calleeExpression?.text?.firstOrNull()?.isUpperCase() == true
            } ?: return null
        return owner.lambdaArguments.first().getLambdaExpression()?.bodyExpression?.text ?: ""
    }

    private companion object {
        // a child composable invocation, e.g. "Icon(" or "Image("
        val CHILD_CALL = Regex("[A-Z][A-Za-z0-9_]*\\s*\\(")
    }
}
