package com.setertek.composea11ylint.report

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ReporterSpec {

    // f1 quotes -> exercises JSON escaping; f3 pipe -> exercises Markdown cell escaping.
    private val report = A11yReport(
        listOf(
            RuleCatalog.finding(
                "MissingContentDescription", "ui/login/LoginScreen.kt", 36,
                "Image contentDescription is junk (\"ic_logo\").",
            ),
            RuleCatalog.finding(
                "TouchTargetSize", "ui/login/LoginScreen.kt", 52,
                "Touch target 24dp is below the 48dp minimum.",
            ),
            RuleCatalog.finding(
                "VisualHeadingWithoutHeading", "ui/home/HomeScreen.kt", 10,
                "Heading | needs heading().",
            ),
        ),
    )

    @Test
    fun `catalog maps wcag and severity by rule id`() {
        val f = RuleCatalog.finding("CustomComponentMissingSemantics", "A.kt", 1, "msg")
        assertEquals("4.1.2", f.wcag)
        assertEquals(Severity.MEDIUM, f.severity)
        val unknown = RuleCatalog.finding("NopeRule", "A.kt", 1, "msg")
        assertEquals(Severity.MEDIUM, unknown.severity)
    }

    @Test
    fun `summary counts issues, files and severities`() {
        val s = report.summary
        assertEquals(3, s.issues)
        assertEquals(2, s.files)
        assertEquals(2, s.high)
        assertEquals(0, s.medium)
        assertEquals(1, s.low)
    }

    @Test
    fun `json has schema header, summary and enriched fields`() {
        val json = JsonReporter.render(report)
        assertTrue(json.contains("\"schemaVersion\": 1"))
        assertTrue(json.contains("\"tool\": \"ComposeA11yLint\""))
        assertTrue(json.contains("\"issues\": 3"))
        assertTrue(json.contains("\"files\": 2"))
        assertTrue(json.contains("\"high\": 2"))
        assertTrue(json.contains("\"wcag\": \"1.1.1\""))
        assertTrue(json.contains("\"line\": 36"))
    }

    @Test
    fun `json escapes quotes so output stays valid`() {
        val json = JsonReporter.render(report)
        // the raw message's quotes must appear escaped as \"
        assertTrue(json.contains("\\\"ic_logo\\\""))
    }

    @Test
    fun `markdown has header, totals, per-file tables sorted, and escapes pipes`() {
        val md = MarkdownReporter.render(report)
        assertTrue(md.contains("# ComposeA11yLint report"))
        assertTrue(md.contains("**3** issues across **2** files"))
        assertTrue(md.contains("## `ui/login/LoginScreen.kt`"))
        assertTrue(md.contains("| Line | Rule | Severity | WCAG | Detail |"))
        assertTrue(md.contains("| 36 |"))
        assertTrue(md.contains("MissingContentDescription"))
        // pipe inside a message is escaped so it doesn't break the table
        assertTrue(md.contains("Heading \\| needs heading()."))
        // files sorted: home before login
        assertTrue(md.indexOf("HomeScreen.kt") < md.indexOf("LoginScreen.kt"))
    }

    @Test
    fun `console summary is a single line`() {
        assertEquals(
            "ComposeA11yLint: 3 issues across 2 files (2 high, 0 medium, 1 low)",
            ConsoleSummary.render(report),
        )
    }

    @Test
    fun `empty report renders cleanly across all three formats`() {
        val empty = A11yReport(emptyList())
        assertEquals("ComposeA11yLint: no accessibility issues found.", ConsoleSummary.render(empty))
        assertTrue(MarkdownReporter.render(empty).contains("No accessibility issues found"))
        val json = JsonReporter.render(empty)
        assertTrue(json.contains("\"issues\": 0"))
        assertTrue(json.contains("\"findings\": []"))
        assertFalse(json.contains("\"rule\":"))
    }
}
