package com.setertek.composea11ylint.conformance

import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * The self-use "continuous compliance" store: each snapshot is a dated folder under `history/`
 * containing the findings JSON plus a full evidence bundle (report + statement + .xlsx) generated
 * from it. Diffing snapshots over releases is the proof that conformance is maintained.
 */
object History {

    private val DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    /**
     * Copy [findingsFile] into `history/<date>/composea11y.json` and generate the full evidence
     * bundle there. Returns the snapshot directory.
     */
    fun snapshot(
        findingsFile: File,
        historyDir: File,
        clauseMap: ClauseMap,
        meta: ProjectMeta,
        date: LocalDate = LocalDate.now(),
        entitlements: Entitlements = Entitlements.all(),
    ): File {
        val dir = File(historyDir, date.format(DATE)).apply { mkdirs() }
        val findings = Findings.load(findingsFile.path)

        // The findings JSON (the free artifact's output) is always kept.
        findingsFile.copyTo(File(dir, "composea11y.json"), overwrite = true)

        val docs = ConformanceGenerator.generate(clauseMap, findings, meta)
        if (entitlements.has(Feature.CONFORMANCE_REPORT)) {
            File(dir, "conformance-report.md").writeText(docs.conformanceReport)
        }
        if (entitlements.has(Feature.ACCESSIBILITY_STATEMENT)) {
            File(dir, "accessibility-statement.md").writeText(docs.accessibilityStatement)
        }
        if (entitlements.has(Feature.XLSX_EXPORT)) {
            XlsxWriter.write(File(dir, "conformance-audit.xlsx"), clauseMap, findings, meta)
        }
        return dir
    }

    /** All snapshot folders (dated dirs that contain a composea11y.json), sorted ascending by name. */
    fun snapshots(historyDir: File): List<File> =
        (historyDir.listFiles { f -> f.isDirectory && File(f, "composea11y.json").isFile } ?: emptyArray())
            .sortedBy { it.name }
}
