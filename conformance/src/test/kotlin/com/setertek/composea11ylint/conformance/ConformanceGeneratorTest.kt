package com.setertek.composea11ylint.conformance

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ConformanceGeneratorTest {

    private val clauseMap = ClauseMap.load()

    private val findings = Findings(
        schemaVersion = 1,
        tool = "ComposeA11yLint",
        summary = Findings.Summary(issues = 3, files = 2, high = 3),
        findings = listOf(
            Findings.Finding("MissingContentDescription", "ui/HomeScreen.kt", 12, "high", "1.1.1", "Icon contentDescription is empty."),
            Findings.Finding("MissingContentDescription", "ui/HomeScreen.kt", 40, "high", "1.1.1", "Image contentDescription is junk."),
            Findings.Finding("TouchTargetSize", "ui/ProfileScreen.kt", 88, "high", "2.5.8", "Touch target 24dp is below 48dp."),
        ),
    )

    private val meta = ProjectMeta(
        appName = "BabyhjelpenApp", vendor = "ABK", contactEmail = "a11y@example.com",
        feedbackUrl = "https://example.com/feedback", statementDate = "2026-07-01",
    )

    private fun statusBySc(sc: String) =
        ConformanceGenerator.statuses(clauseMap, findings).first { it.criterion.sc == sc }

    @Test
    fun `status reflects findings, no-issue, and not-assessed cases`() {
        assertEquals(CriterionStatus.Status.FAILS, statusBySc("1.1.1").status)
        assertEquals(2, statusBySc("1.1.1").findingCount)
        assertEquals(CriterionStatus.Status.FAILS, statusBySc("2.5.8").status)
        assertEquals(CriterionStatus.Status.NO_AUTOMATED_ISSUES, statusBySc("4.1.2").status)
        // 1.4.3 is now automated (ColorContrast) but the sample has no contrast findings.
        assertEquals(CriterionStatus.Status.NO_AUTOMATED_ISSUES, statusBySc("1.4.3").status)
        // 1.4.1 Use of Color has no automated rule -> not assessed.
        assertEquals(CriterionStatus.Status.NOT_ASSESSED, statusBySc("1.4.1").status)
    }

    @Test
    fun `conformance report has table, disclaimer and non-conformance detail`() {
        val md = ConformanceGenerator.generate(clauseMap, findings, meta).conformanceReport
        assertTrue(md.contains("# EN 301 549 / WCAG 2.1 AA conformance report — BabyhjelpenApp"))
        assertTrue(md.contains("Scope & limitations"))
        assertTrue(md.contains("| WCAG SC | Title | Level | EN 301 549 | Status | Issues |"))
        assertTrue(md.contains("### WCAG 1.1.1 Non-text Content (EN 301 549 11.1.1.1)"))
        assertTrue(md.contains("`ui/HomeScreen.kt:12`"))
        // 2.5.8 shows the WCAG 2.2 caveat instead of an EN clause
        assertTrue(md.contains("WCAG 2.2"))
    }

    @Test
    fun `non-conformance findings are sorted numerically by line, not lexicographically`() {
        val many = findings.copy(
            findings = listOf(
                Findings.Finding("MissingContentDescription", "ui/HomeScreen.kt", 100, "high", "1.1.1", "line 100"),
                Findings.Finding("MissingContentDescription", "ui/HomeScreen.kt", 9, "high", "1.1.1", "line 9"),
                Findings.Finding("MissingContentDescription", "ui/HomeScreen.kt", 20, "high", "1.1.1", "line 20"),
            ),
        )
        val md = ConformanceGenerator.generate(clauseMap, many, meta).conformanceReport
        val i9 = md.indexOf("ui/HomeScreen.kt:9")
        val i20 = md.indexOf("ui/HomeScreen.kt:20")
        val i100 = md.indexOf("ui/HomeScreen.kt:100")
        assertTrue(i9 in 0 until i20 && i20 < i100, "expected line order 9 < 20 < 100")
    }

    @Test
    fun `accessibility statement has the required EAA sections and is a draft`() {
        val md = ConformanceGenerator.generate(clauseMap, findings, meta).accessibilityStatement
        assertTrue(md.contains("# Accessibility Statement — BabyhjelpenApp"))
        assertTrue(md.contains("## Compliance status"))
        assertTrue(md.contains("Partially compliant"))
        assertTrue(md.contains("## Non-accessible content"))
        assertTrue(md.contains("WCAG 1.1.1 Non-text Content"))
        assertTrue(md.contains("## Feedback and contact"))
        assertTrue(md.contains("a11y@example.com"))
        assertTrue(md.contains("## Enforcement procedure"))
        assertTrue(md.contains("Draft"))
    }

    @Test
    fun `summary line counts issues, failures and not-assessed`() {
        val line = ConformanceGenerator.generate(clauseMap, findings, meta).summaryLine
        assertTrue(line.contains("3 automated issue(s)"))
        assertTrue(line.contains("2 criterion(s) not fully supported"))
        // Robust to the clause map growing: not-assessed = criteria with no automated rule.
        val expectedNotAssessed = clauseMap.criteria.count { it.automatedBy.isEmpty() }
        assertTrue(line.contains("$expectedNotAssessed not assessed"))
    }
}
