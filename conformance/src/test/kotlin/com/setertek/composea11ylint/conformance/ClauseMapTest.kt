package com.setertek.composea11ylint.conformance

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ClauseMapTest {

    private val map = ClauseMap.load()

    @Test
    fun `clause map loads with criteria`() {
        assertTrue(map.criteria.isNotEmpty())
        assertEquals(1, map.version)
    }

    @Test
    fun `each shipped rule maps to the correct EN 301 549 clause`() {
        assertEquals("11.1.1.1", map.forRule("MissingContentDescription")?.en301549)
        assertEquals("11.1.3.1", map.forRule("VisualHeadingWithoutHeading")?.en301549)
        assertEquals("11.4.1.2", map.forRule("ClickableWithoutRole")?.en301549)
        assertEquals("11.4.1.2", map.forRule("CustomComponentMissingSemantics")?.en301549)
    }

    @Test
    fun `TouchTargetSize is WCAG 2_2 and has no EN 301 549 v3_2_1 clause`() {
        val c = map.forRule("TouchTargetSize")
        assertEquals("2.5.8", c?.sc)
        assertEquals("2.2", c?.wcagVersion)
        assertNull(c?.en301549)
    }

    @Test
    fun `sc lookup returns the criterion`() {
        assertEquals("Name, Role, Value", map.forSc("4.1.2")?.title)
        assertEquals("AA", map.forSc("1.4.3")?.level)
    }

    @Test
    fun `all five shipped rules are attributed`() {
        val expected = setOf(
            "MissingContentDescription", "TouchTargetSize", "ClickableWithoutRole",
            "CustomComponentMissingSemantics", "VisualHeadingWithoutHeading",
        )
        assertTrue(map.automatedRuleIds().containsAll(expected))
    }
}
