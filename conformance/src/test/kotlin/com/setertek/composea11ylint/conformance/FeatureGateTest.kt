package com.setertek.composea11ylint.conformance

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FeatureGateTest {

    private fun <T> withProps(vararg props: Pair<String, String?>, block: () -> T): T {
        val previous = props.associate { it.first to System.getProperty(it.first) }
        props.forEach { (k, v) -> if (v == null) System.clearProperty(k) else System.setProperty(k, v) }
        try {
            return block()
        } finally {
            previous.forEach { (k, v) -> if (v == null) System.clearProperty(k) else System.setProperty(k, v) }
        }
    }

    @Test
    fun `monetization off unlocks everything (free public launch)`() {
        withProps("composea11y.monetization" to null) {
            val e = FeatureGate.resolve()
            assertTrue(e.has(Feature.CONFORMANCE_REPORT))
            assertTrue(e.has(Feature.CLOUD_HISTORY))
        }
    }

    @Test
    fun `monetization on, free tier unlocks local but not cloud`() {
        withProps("composea11y.monetization" to "true", "composea11y.tier" to "free") {
            val e = FeatureGate.resolve()
            assertTrue(e.has(Feature.CONFORMANCE_REPORT))
            assertTrue(e.has(Feature.XLSX_EXPORT))
            assertTrue(e.has(Feature.HISTORY_TREND))
            assertFalse(e.has(Feature.CLOUD_HISTORY))
            assertFalse(e.has(Feature.HOSTED_STATEMENT))
        }
    }

    @Test
    fun `monetization on, pro tier unlocks everything`() {
        withProps("composea11y.monetization" to "true", "composea11y.tier" to "pro") {
            val e = FeatureGate.resolve()
            assertTrue(e.has(Feature.CLOUD_HISTORY))
            assertTrue(e.has(Feature.CONFORMANCE_REPORT))
        }
    }
}
