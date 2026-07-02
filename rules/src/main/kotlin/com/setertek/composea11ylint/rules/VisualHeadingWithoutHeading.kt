package com.setertek.composea11ylint.rules

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtCallExpression

/**
 * Rule 5 — visual heading without heading() semantics.  WCAG 1.3.1.  (Lowest priority.)
 *
 * Flags a `Text` whose `style` references a heading-scale typography token
 * (display* / headline* / titleLarge) but which is not marked with `heading()` semantics.
 * Without it, screen-reader users lose heading navigation.
 *
 * False-positive discipline (see the rule spec in CONTRIBUTING.md) — highest FP risk of the set:
 *  - Only fires when `style` is a literal heading token (e.g. MaterialTheme.typography.headlineSmall).
 *    A style passed via variable is not inspected.
 *  - Body / label / title-small styles are not headings and are never flagged.
 *  - Any `heading(` in the Text call clears it.
 */
class VisualHeadingWithoutHeading(config: Config) : Rule(
    config,
    "Text is styled as a heading but not marked with heading() semantics (WCAG 1.3.1). " +
        "Add Modifier.semantics { heading() } so screen readers can navigate by heading.",
) {

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        if (expression.calleeExpression?.text != "Text") return

        val styleText = expression.valueArguments
            .firstOrNull { it.getArgumentName()?.asName?.asString() == "style" }
            ?.getArgumentExpression()?.text ?: return

        val isHeadingStyle = HEADING_TOKENS.any { token ->
            // Whole-token match only: either the style ends with `.<token>`, or `typography.<token>`
            // appears followed by a non-identifier char. The word boundary prevents matching longer
            // tokens that merely start with a heading token (e.g. `titleLargeEmphasized`).
            styleText.endsWith(".$token") || TOKEN_REGEX.getValue(token).containsMatchIn(styleText)
        }
        if (!isHeadingStyle) return

        if (expression.text.contains("heading(")) return

        report(
            Finding(
                Entity.from(expression),
                "Heading-styled Text is missing heading() semantics; screen-reader heading navigation will skip it.",
            ),
        )
    }

    private companion object {
        val HEADING_TOKENS = listOf(
            "displayLarge", "displayMedium", "displaySmall",
            "headlineLarge", "headlineMedium", "headlineSmall",
            "titleLarge",
        )

        // `typography.<token>` used as a whole word (not a prefix of a longer identifier such as
        // `titleLargeEmphasized`). Pre-compiled once per token.
        val TOKEN_REGEX: Map<String, Regex> =
            HEADING_TOKENS.associateWith { Regex("""typography\.${Regex.escape(it)}(?![A-Za-z0-9_])""") }
    }
}
