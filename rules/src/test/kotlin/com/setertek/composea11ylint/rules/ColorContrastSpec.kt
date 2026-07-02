package com.setertek.composea11ylint.rules

import dev.detekt.api.Config
import dev.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ColorContrastSpec {

    private val rule = ColorContrast(Config.empty)

    @Test
    fun `flags grey on white below 4_5 to 1`() {
        // #999999 on #FFFFFF ~= 2.85:1
        val code =
            """fun S() { Text(text = "x", color = Color(0xFF999999), modifier = Modifier.background(Color(0xFFFFFFFF))) }"""
        assertEquals(1, rule.lint(code).size)
    }

    @Test
    fun `does not flag black on white`() {
        // #000000 on #FFFFFF = 21:1
        val code =
            """fun S() { Text(text = "x", color = Color(0xFF000000), modifier = Modifier.background(Color(0xFFFFFFFF))) }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag a non-literal theme color`() {
        val code =
            """fun S() { Text(text = "x", color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.background(Color(0xFFFFFFFF))) }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag when there is no literal background`() {
        val code = """fun S() { Text(text = "x", color = Color(0xFF999999)) }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag a borderline compliant pair`() {
        // #767676 on #FFFFFF ~= 4.54:1 (>= 4.5)
        val code =
            """fun S() { Text(text = "x", color = Color(0xFF767676), modifier = Modifier.background(Color(0xFFFFFFFF))) }"""
        assertEquals(0, rule.lint(code).size)
    }
}
