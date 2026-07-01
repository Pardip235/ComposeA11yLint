package com.setertek.composea11ylint.report

/** The one-line console summary printed after a run. */
object ConsoleSummary {

    fun render(report: A11yReport): String {
        val s = report.summary
        if (s.issues == 0) return "ComposeA11yLint: no accessibility issues found."
        return "ComposeA11yLint: ${s.issues} issues across ${s.files} files " +
            "(${s.high} high, ${s.medium} medium, ${s.low} low)"
    }
}
