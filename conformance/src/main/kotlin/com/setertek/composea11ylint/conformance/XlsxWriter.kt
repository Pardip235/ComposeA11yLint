package com.setertek.composea11ylint.conformance

import org.apache.poi.ss.usermodel.CellStyle
import org.apache.poi.ss.usermodel.Row
import org.apache.poi.ss.usermodel.Sheet
import org.apache.poi.ss.usermodel.Workbook
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream

/**
 * Writes the conformance data to a formatted .xlsx workbook with three sheets:
 *  - Summary    — app details, totals, and the per-criterion conformance table
 *  - Audit      — one row per finding (WCAG SC, EN clause, severity, file:line, detail)
 *  - Components — per-file rollup (issue count + severity breakdown + criteria touched)
 */
object XlsxWriter {

    fun write(outFile: File, clauseMap: ClauseMap, findings: Findings, meta: ProjectMeta) {
        val statuses = ConformanceGenerator.statuses(clauseMap, findings)
        XSSFWorkbook().use { wb ->
            val header = headerStyle(wb)
            writeSummary(wb, header, meta, findings, statuses)
            writeAudit(wb, header, clauseMap, findings)
            writeComponents(wb, header, findings)
            outFile.parentFile?.mkdirs()
            FileOutputStream(outFile).use { wb.write(it) }
        }
    }

    // ---- sheets ------------------------------------------------------------------------------

    private fun writeSummary(
        wb: Workbook,
        header: CellStyle,
        meta: ProjectMeta,
        findings: Findings,
        statuses: List<CriterionStatus>,
    ) {
        val sheet = wb.createSheet("Summary")
        var r = 0
        fun kv(k: String, v: String) {
            sheet.createRow(r++).let { row ->
                cell(row, 0, k, header)
                cell(row, 1, v)
            }
        }
        cell(sheet.createRow(r++), 0, "ComposeA11yLint conformance summary", header)
        r++
        kv("App", meta.appNameOrPlaceholder())
        kv("Vendor", meta.vendorOrPlaceholder())
        kv("Platform", meta.platform)
        kv("Prepared", meta.dateOrPlaceholder())
        kv("Standard", "EN 301 549 / WCAG 2.1 AA (automated static analysis — partial evidence)")
        r++
        kv("Automated issues", findings.findings.size.toString())
        kv("Files with issues", findings.summary.files.toString())
        kv("Criteria not fully supported", statuses.count { it.status == CriterionStatus.Status.FAILS }.toString())
        kv("Criteria with no automated issues", statuses.count { it.status == CriterionStatus.Status.NO_AUTOMATED_ISSUES }.toString())
        kv("Criteria not assessed (manual)", statuses.count { it.status == CriterionStatus.Status.NOT_ASSESSED }.toString())
        r++

        headerRow(sheet.createRow(r++), header, "WCAG SC", "Title", "Level", "EN 301 549", "Status", "Issues")
        for (s in statuses.sortedBy { it.criterion.sc }) {
            val c = s.criterion
            val row = sheet.createRow(r++)
            cell(row, 0, c.sc)
            cell(row, 1, c.title)
            cell(row, 2, c.level)
            cell(row, 3, c.en301549 ?: "— (WCAG ${c.wcagVersion})")
            cell(row, 4, s.status.label)
            cell(row, 5, s.findingCount.toDouble())
        }
        widths(sheet, 0 to 34, 1 to 40, 3 to 16, 4 to 30)
    }

    private fun writeAudit(wb: Workbook, header: CellStyle, clauseMap: ClauseMap, findings: Findings) {
        val sheet = wb.createSheet("Audit")
        headerRow(
            sheet.createRow(0), header,
            "WCAG SC", "Criterion", "Level", "EN 301 549", "Severity", "Rule", "File", "Line", "Detail",
        )
        findings.findings
            .sortedWith(compareBy({ it.file }, { it.line }))
            .forEachIndexed { i, f ->
                val c = clauseMap.forRule(f.rule)
                val row = sheet.createRow(i + 1)
                cell(row, 0, c?.sc ?: f.wcag)
                cell(row, 1, c?.title ?: "")
                cell(row, 2, c?.level ?: "")
                cell(row, 3, c?.en301549 ?: "")
                cell(row, 4, f.severity)
                cell(row, 5, f.rule)
                cell(row, 6, f.file)
                cell(row, 7, f.line.toDouble())
                cell(row, 8, f.message)
            }
        widths(sheet, 1 to 26, 3 to 14, 5 to 30, 6 to 52, 8 to 80)
    }

    private fun writeComponents(wb: Workbook, header: CellStyle, findings: Findings) {
        val sheet = wb.createSheet("Components")
        headerRow(sheet.createRow(0), header, "File", "Issues", "High", "Medium", "Low", "WCAG criteria")
        val byFile = findings.findings.groupBy { it.file }.toSortedMap()
        var r = 1
        for ((file, fs) in byFile) {
            val row = sheet.createRow(r++)
            cell(row, 0, file)
            cell(row, 1, fs.size.toDouble())
            cell(row, 2, fs.count { it.severity == "high" }.toDouble())
            cell(row, 3, fs.count { it.severity == "medium" }.toDouble())
            cell(row, 4, fs.count { it.severity == "low" }.toDouble())
            cell(row, 5, fs.map { it.wcag }.distinct().sorted().joinToString(", "))
        }
        widths(sheet, 0 to 60, 5 to 28)
    }

    // ---- helpers -----------------------------------------------------------------------------

    private fun headerStyle(wb: Workbook): CellStyle {
        val font = wb.createFont().apply { bold = true }
        return wb.createCellStyle().apply { setFont(font) }
    }

    private fun headerRow(row: Row, style: CellStyle, vararg titles: String) {
        titles.forEachIndexed { i, t -> cell(row, i, t, style) }
    }

    private fun cell(row: Row, col: Int, value: String, style: CellStyle? = null) {
        row.createCell(col).apply {
            setCellValue(value)
            if (style != null) cellStyle = style
        }
    }

    private fun cell(row: Row, col: Int, value: Double) {
        row.createCell(col).setCellValue(value)
    }

    /** Set column widths in approximate character units (pairs of col index -> chars). */
    private fun widths(sheet: Sheet, vararg cols: Pair<Int, Int>) {
        // POI caps column width at 255 characters (255 * 256 units); exceeding it throws.
        for ((col, chars) in cols) sheet.setColumnWidth(col, chars.coerceAtMost(255) * 256)
    }
}
