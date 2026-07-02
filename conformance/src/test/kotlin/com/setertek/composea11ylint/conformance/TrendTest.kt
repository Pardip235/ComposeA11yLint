package com.setertek.composea11ylint.conformance

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File
import java.nio.file.Files

class TrendTest {

    private fun snap(historyDir: File, date: String, json: String) {
        File(historyDir, date).apply { mkdirs() }.let { File(it, "composea11y.json").writeText(json) }
    }

    @Test
    fun `trend shows totals and new-vs-fixed between the last two snapshots`() {
        val history = Files.createTempDirectory("history").toFile()
        try {
            snap(
                history, "2026-01-01",
                """{"findings":[
                    {"rule":"TouchTargetSize","file":"A.kt","line":10,"severity":"high","wcag":"2.5.8","message":"24dp"},
                    {"rule":"ClickableWithoutRole","file":"B.kt","line":20,"severity":"high","wcag":"4.1.2","message":"no role"}
                ]}""".trimIndent(),
            )
            // A stays, B fixed, C newly introduced
            snap(
                history, "2026-02-01",
                """{"findings":[
                    {"rule":"TouchTargetSize","file":"A.kt","line":10,"severity":"high","wcag":"2.5.8","message":"24dp"},
                    {"rule":"ColorContrast","file":"C.kt","line":30,"severity":"high","wcag":"1.4.3","message":"2.8:1"}
                ]}""".trimIndent(),
            )

            val md = Trend.render(history)
            assertTrue(md.contains("| 2026-01-01 | 2 |"))
            assertTrue(md.contains("| 2026-02-01 | 2 |"))
            assertTrue(md.contains("Fixed: 1"))
            assertTrue(md.contains("New: 1"))
            assertTrue(md.contains("`C.kt:30` [ColorContrast]"))
        } finally {
            history.deleteRecursively()
        }
    }

    @Test
    fun `empty history renders a friendly message`() {
        val history = Files.createTempDirectory("history-empty").toFile()
        try {
            assertTrue(Trend.render(history).contains("No snapshots yet"))
        } finally {
            history.deleteRecursively()
        }
    }
}
