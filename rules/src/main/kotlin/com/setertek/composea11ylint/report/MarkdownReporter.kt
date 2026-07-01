package com.setertek.composea11ylint.report

/**
 * Renders an [A11yReport] as a simple Markdown report: a header with totals, then one section
 * per file with a table of findings sorted by line. This is the free-tier human-readable output.
 */
object MarkdownReporter {

    fun render(report: A11yReport): String {
        val s = report.summary
        val sb = StringBuilder()

        sb.append("# ComposeA11yLint report\n\n")
        if (report.findings.isEmpty()) {
            sb.append("No accessibility issues found. \n")
            return sb.toString()
        }
        sb.append(
            "**${s.issues}** issues across **${s.files}** files — " +
                "${s.high} high, ${s.medium} medium, ${s.low} low.\n",
        )

        val byFile = report.findings.groupBy { it.file }.toSortedMap()
        for ((file, findings) in byFile) {
            sb.append("\n## `").append(file).append("`\n\n")
            sb.append("| Line | Rule | Severity | WCAG | Detail |\n")
            sb.append("|---|---|---|---|---|\n")
            for (f in findings.sortedBy { it.line }) {
                sb.append("| ").append(f.line)
                    .append(" | ").append(cell(f.rule))
                    .append(" | ").append(f.severity.label)
                    .append(" | ").append(cell(f.wcag))
                    .append(" | ").append(cell(f.message))
                    .append(" |\n")
            }
        }
        return sb.toString()
    }

    /** Escape Markdown table-breaking characters in a cell. */
    private fun cell(value: String): String =
        value.replace("\\", "\\\\").replace("|", "\\|").replace("\n", " ").trim()
}
