package com.setertek.composea11ylint.conformance

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.Test

/**
 * Gson instantiates via Unsafe and skips constructors, so partial/hand-edited JSON can leave
 * non-null-typed fields null at runtime. These tests lock in the coalescing done at each load
 * boundary so a truncated file yields empty defaults instead of an opaque NullPointerException.
 */
class JsonRobustnessTest {

    @Test
    fun `empty findings JSON parses to safe empty defaults`() {
        val f = Findings.parse("{}")
        assertEquals(emptyList<Findings.Finding>(), f.findings)
        assertEquals(0, f.summary.files)
        assertEquals("", f.tool)
    }

    @Test
    fun `findings with a null-field entry does not NPE downstream`() {
        // "message"/"severity" omitted -> null via Gson; the generator dereferences both.
        val json = """{"findings":[{"rule":"MissingContentDescription","file":"A.kt","line":3,"wcag":"1.1.1"}]}"""
        val f = Findings.parse(json)
        assertEquals("", f.findings.single().message)
        assertEquals("", f.findings.single().severity)
        val clauseMap = ClauseMap.load()
        assertDoesNotThrow { ConformanceGenerator.generate(clauseMap, f, ProjectMeta.empty()) }
    }

    @Test
    fun `empty clause map JSON parses to safe empty defaults`() {
        val cm = ClauseMap.parse("{}")
        assertEquals(emptyList<Criterion>(), cm.criteria)
        assertTrue(cm.forRule("Anything") == null)
        assertEquals(emptySet<String>(), cm.automatedRuleIds())
    }

    @Test
    fun `partial project meta JSON falls back to placeholders without NPE`() {
        val meta = ProjectMeta.parse("""{"appName":"Demo"}""")
        assertEquals("Demo", meta.appNameOrPlaceholder())
        assertEquals("«vendor / provider»", meta.vendorOrPlaceholder())
        // platform default is restored even though Gson skipped the constructor.
        assertEquals("Android (Jetpack Compose)", meta.platform)
        assertDoesNotThrow { meta.enforcementBody.ifBlank { "x" } }
    }
}
