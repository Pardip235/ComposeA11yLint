package com.setertek.composea11ylint.report

import dev.detekt.api.ConsoleReport
import dev.detekt.api.Detektion

/**
 * detekt ConsoleReport that prints the one-line ComposeA11yLint summary after a run.
 * Returns null when there are no ComposeA11yLint findings, so it stays quiet on clean runs.
 */
class ComposeA11yConsoleReport : ConsoleReport {
    override val id: String = "composeA11ySummary"
    override fun render(detektion: Detektion): String? {
        val report = detektion.toA11yReport()
        return if (report.findings.isEmpty()) null else ConsoleSummary.render(report)
    }
}
