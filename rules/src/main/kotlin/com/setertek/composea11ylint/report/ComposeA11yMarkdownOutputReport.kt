package com.setertek.composea11ylint.report

import dev.detekt.api.Detektion
import dev.detekt.api.OutputReport

/**
 * detekt OutputReport that writes the grouped Markdown report. Enable it by mapping the report id
 * `composeA11yMarkdown` to an output path in your detekt configuration (see README).
 */
class ComposeA11yMarkdownOutputReport : OutputReport {
    override val id: String = "composeA11yMarkdown"
    override fun render(detektion: Detektion): String = MarkdownReporter.render(detektion.toA11yReport())
}
