package com.setertek.composea11ylint.conformance

import java.io.File

/** Totals for one snapshot. */
data class SnapshotSummary(
    val date: String,
    val total: Int,
    val high: Int,
    val medium: Int,
    val low: Int,
)

/**
 * Builds the accessibility trend across [History] snapshots: a per-snapshot totals table and, for
 * the two most recent snapshots, which findings were newly introduced vs fixed.
 */
object Trend {

    // Identity used to diff findings across snapshots. Includes line, so line shifts read as churn —
    // acceptable for a first version; a fuzzier key can be added later.
    private fun identity(f: Findings.Finding) = "${f.rule}|${f.file}|${f.line}|${f.message}"

    fun summarize(snapshotDir: File): SnapshotSummary {
        val fs = Findings.load(File(snapshotDir, "composea11y.json").path).findings
        return SnapshotSummary(
            date = snapshotDir.name,
            total = fs.size,
            high = fs.count { it.severity == "high" },
            medium = fs.count { it.severity == "medium" },
            low = fs.count { it.severity == "low" },
        )
    }

    fun render(historyDir: File): String {
        val snaps = History.snapshots(historyDir)
        val sb = StringBuilder()
        sb.append("# ComposeA11yLint — accessibility trend\n\n")
        if (snaps.isEmpty()) {
            sb.append("No snapshots yet. Run the snapshot task after a detekt run to start the history.\n")
            return sb.toString()
        }

        val summaries = snaps.map { summarize(it) }
        sb.append("| Date | Total | High | Medium | Low | Δ total |\n|---|---|---|---|---|---|\n")
        var prevTotal: Int? = null
        for (s in summaries) {
            val delta = prevTotal?.let { val d = s.total - it; if (d > 0) "+$d" else d.toString() } ?: "—"
            sb.append("| ${s.date} | ${s.total} | ${s.high} | ${s.medium} | ${s.low} | $delta |\n")
            prevTotal = s.total
        }

        if (snaps.size >= 2) {
            val prevFs = Findings.load(File(snaps[snaps.size - 2], "composea11y.json").path).findings
            val currFs = Findings.load(File(snaps.last(), "composea11y.json").path).findings
            val prevIds = prevFs.map { identity(it) }.toSet()
            val currIds = currFs.map { identity(it) }.toSet()
            val introduced = currFs.filter { identity(it) !in prevIds }
            val fixed = prevFs.filter { identity(it) !in currIds }

            sb.append("\n## Since previous snapshot (${summaries[summaries.size - 2].date} → ${summaries.last().date})\n\n")
            sb.append("- Fixed: ${fixed.size}\n")
            sb.append("- New: ${introduced.size}\n")
            if (introduced.isNotEmpty()) {
                sb.append("\n### New findings\n")
                introduced.sortedWith(compareBy({ it.file }, { it.line })).forEach {
                    sb.append("- `${it.file}:${it.line}` [${it.rule}] ${it.message.replace("\n", " ").trim()}\n")
                }
            }
        }
        return sb.toString()
    }
}
