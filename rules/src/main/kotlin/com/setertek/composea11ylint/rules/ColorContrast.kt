package com.setertek.composea11ylint.rules

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtValueArgument
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.round

/**
 * Rule — text contrast below the WCAG 1.4.3 (Contrast Minimum) 4.5:1 threshold.
 *
 * Flags a `Text(...)` call that has BOTH:
 *  1. a `color = Color(0x........)` argument with a **literal** hex value, and
 *  2. a `modifier = ...` argument whose chain contains `.background(Color(0x........))`
 *     with a **literal** hex value,
 * when the WCAG contrast ratio between the two colors is below 4.5:1.
 *
 * False-positive discipline (precision-first — a missed issue is far cheaper than a false positive):
 *  - Only **literal `Color(0x...)`** values are read. If either color is a variable, a theme value
 *    (e.g. `MaterialTheme.colorScheme.onSurface`), or any non-literal, the ratio cannot be
 *    determined statically → never flagged.
 *  - Requires a **literal background on the same Text**. A background inherited from a parent
 *    composable or the theme cannot be resolved statically, so such cases are intentionally
 *    OUT OF SCOPE and never flagged.
 *  - Uses the 4.5:1 threshold for all text. Large-text (3:1) is NOT attempted because the font
 *    size is not resolved here; treating everything as normal text is the conservative choice
 *    (it can only ever under-report, never over-report).
 */
class ColorContrast(config: Config) : Rule(
    config,
    "Text color contrast is below the 4.5:1 minimum against its background (WCAG 1.4.3). " +
        "Increase the contrast between the text color and its background.",
) {

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        if (expression.calleeExpression?.text != "Text") return

        val args = expression.valueArguments
        val colorArg = args.firstOrNull { it.getArgumentName()?.asName?.asString() == "color" } ?: return
        val modifierArg = args.firstOrNull { it.getArgumentName()?.asName?.asString() == "modifier" } ?: return

        val textRgb = literalColorRgb(colorArg.getArgumentExpression()?.text) ?: return
        val bgRgb = backgroundColorRgb(modifierArg) ?: return

        val ratio = contrastRatio(textRgb, bgRgb)
        if (ratio >= MIN_RATIO) return

        val shown = String.format("%.2f", round(ratio * 100.0) / 100.0)
        report(
            Finding(
                Entity.from(expression),
                "Text contrast $shown:1 is below the 4.5:1 minimum (WCAG 1.4.3).",
            ),
        )
    }

    /**
     * Reads the literal hex of the first `.background(Color(0x........))` in the modifier chain.
     * Returns null if there is no literal-color background on this Text.
     */
    private fun backgroundColorRgb(modifierArg: KtValueArgument): IntArray? {
        val chain = modifierArg.getArgumentExpression()?.text ?: return null
        val match = BACKGROUND_COLOR_REGEX.find(chain) ?: return null
        return hexToRgb(match.groupValues[1])
    }

    /** Parses a literal `Color(0x........)` expression text to RGB; null for anything non-literal. */
    private fun literalColorRgb(exprText: String?): IntArray? {
        val text = exprText?.replace(" ", "") ?: return null
        val match = COLOR_LITERAL_REGEX.matchEntire(text) ?: return null
        return hexToRgb(match.groupValues[1])
    }

    /** Takes the low 24 bits of a hex string (`RRGGBB` or `AARRGGBB`) as R, G, B (0-255). */
    private fun hexToRgb(hex: String): IntArray? {
        val value = hex.toLongOrNull(16) ?: return null
        val rgb = value and 0xFFFFFF
        val r = ((rgb shr 16) and 0xFF).toInt()
        val g = ((rgb shr 8) and 0xFF).toInt()
        val b = (rgb and 0xFF).toInt()
        return intArrayOf(r, g, b)
    }

    private fun contrastRatio(a: IntArray, b: IntArray): Double {
        val la = relativeLuminance(a)
        val lb = relativeLuminance(b)
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    private fun relativeLuminance(rgb: IntArray): Double {
        val r = linearize(rgb[0])
        val g = linearize(rgb[1])
        val b = linearize(rgb[2])
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    private fun linearize(channel: Int): Double {
        val c = channel / 255.0
        return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }

    private companion object {
        const val MIN_RATIO = 4.5
        // Matches a whole literal `Color(0x........)` argument.
        val COLOR_LITERAL_REGEX = Regex("""Color\(0x([0-9A-Fa-f]+)\)""")
        // Matches `.background(Color(0x........))` anywhere in a modifier chain.
        val BACKGROUND_COLOR_REGEX = Regex("""\.background\(\s*Color\(0x([0-9A-Fa-f]+)\)""")
    }
}
