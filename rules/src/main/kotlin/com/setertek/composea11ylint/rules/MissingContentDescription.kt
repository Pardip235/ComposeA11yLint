package com.setertek.composea11ylint.rules

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtStringTemplateExpression

/**
 * Rule 1 — missing / empty / junk content description.  WCAG 1.1.1.
 *
 * Flags an `Image` or `Icon` whose `contentDescription` is set to an empty string
 * or a junk / resource-id-looking string literal (e.g. "ic_logo", "img_24", "icon").
 * A screen reader announces these verbatim, which is useless or confusing.
 *
 * False-positive discipline (see the rule spec in CONTRIBUTING.md):
 *  - Only **string literals** are inspected. `stringResource(...)`, variables, or any
 *    non-literal value is assumed intentional and never flagged.
 *  - A bare `contentDescription = null` is NOT flagged here: `null` is the *correct*
 *    value for a decorative element paired with adjacent text, and we cannot prove an
 *    element is interactive from a single call expression. Detecting null-on-interactive
 *    is a documented enhancement (see BACKLOG.md), kept out of v1 to stay high-precision.
 */
class MissingContentDescription(config: Config) : Rule(
    config,
    "Image/Icon has an empty or junk contentDescription; a screen reader announces nothing useful. " +
        "Provide a real label via stringResource, or use contentDescription = null only if purely decorative.",
) {

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)

        val callee = expression.calleeExpression?.text ?: return
        if (callee != "Image" && callee != "Icon") return

        val cdArgument = expression.valueArguments.firstOrNull {
            it.getArgumentName()?.asName?.asString() == "contentDescription"
        } ?: return

        val literal = (cdArgument.getArgumentExpression() as? KtStringTemplateExpression)
            ?.plainLiteralOrNull() ?: return

        val reason = when {
            literal.isBlank() -> "empty"
            looksLikeJunkLabel(literal) -> "junk (\"$literal\")"
            else -> return
        }

        report(
            Finding(
                Entity.from(expression),
                "$callee contentDescription is $reason — screen readers will not convey its meaning.",
            ),
        )
    }

    /** Returns the literal text only when the template is a plain string with no interpolation. */
    private fun KtStringTemplateExpression.plainLiteralOrNull(): String? =
        if (hasInterpolation()) null else entries.joinToString("") { it.text }

    private fun looksLikeJunkLabel(value: String): Boolean {
        val v = value.trim().lowercase()
        if (v in GENERIC_WORDS) return true
        // resource-id shapes only: ic_logo, img_24, icon_back, vector_1, pic-3.
        // The tail is restricted to id characters (no spaces) so a real label that merely starts
        // with one of these prefixes — e.g. "Icon-based navigation" — is NOT flagged.
        return RESOURCE_ID.matches(v)
    }

    private companion object {
        val GENERIC_WORDS = setOf("icon", "image", "img", "button", "picture", "pic", "vector", "drawable")
        val RESOURCE_ID = Regex("^(ic|img|image|icon|pic|vector|drawable)[_-][a-z0-9_]+$")
    }
}
