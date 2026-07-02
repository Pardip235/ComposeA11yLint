package com.setertek.composea11ylint.conformance

import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.nio.file.Files

class XlsxWriterTest {

    private val clauseMap = ClauseMap.load()

    private val findings = Findings(
        schemaVersion = 1,
        tool = "ComposeA11yLint",
        summary = Findings.Summary(issues = 2, files = 1, high = 2),
        findings = listOf(
            Findings.Finding("MissingContentDescription", "ui/HomeScreen.kt", 12, "high", "1.1.1", "empty content description"),
            Findings.Finding("TouchTargetSize", "ui/HomeScreen.kt", 40, "high", "2.5.8", "touch target 24dp"),
        ),
    )

    @Test
    fun `writes a workbook with the three expected sheets and rows`() {
        val out = Files.createTempFile("conformance", ".xlsx").toFile()
        try {
            XlsxWriter.write(out, clauseMap, findings, ProjectMeta(appName = "TestApp"))
            assertTrue(out.length() > 0, "workbook should be non-empty")

            XSSFWorkbook(out).use { wb ->
                assertEquals(3, wb.numberOfSheets)
                assertNotNull(wb.getSheet("Summary"))
                assertNotNull(wb.getSheet("Audit"))
                assertNotNull(wb.getSheet("Components"))

                val audit = wb.getSheet("Audit")
                assertEquals("WCAG SC", audit.getRow(0).getCell(0).stringCellValue)
                // header + two findings
                assertEquals(3, audit.physicalNumberOfRows)

                // Components: one row per file (+ header) — both findings share one file
                assertEquals(2, wb.getSheet("Components").physicalNumberOfRows)
            }
        } finally {
            out.delete()
        }
    }
}
