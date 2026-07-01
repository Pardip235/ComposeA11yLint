package com.setertek.composea11ylint.rules

import dev.detekt.api.Config
import dev.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class TouchTargetSizeSpec {

    private val rule = TouchTargetSize(Config.empty)

    @Test
    fun `flags a 24dp clickable element`() {
        val code = """fun S() { Box(modifier = Modifier.size(24.dp).clickable { onTap() }) }"""
        assertEquals(1, rule.lint(code).size)
    }

    @Test
    fun `does not flag a 48dp clickable element`() {
        val code = """fun S() { Box(modifier = Modifier.size(48.dp).clickable { onTap() }) }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag a small NON-clickable element`() {
        val code = """fun S() { Box(modifier = Modifier.size(24.dp)) }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag when minimumInteractiveComponentSize compensates`() {
        val code =
            """fun S() { Box(modifier = Modifier.size(24.dp).clickable { onTap() }.minimumInteractiveComponentSize()) }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag when only one dimension is below 48`() {
        val code = """fun S() { Box(modifier = Modifier.size(width = 60.dp, height = 24.dp).clickable { onTap() }) }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `flags when both width and height are below 48`() {
        val code = """fun S() { Box(modifier = Modifier.size(width = 24.dp, height = 24.dp).clickable { onTap() }) }"""
        assertEquals(1, rule.lint(code).size)
    }

    @Test
    fun `does not flag a non-literal size (not statically determinable)`() {
        val code = """fun S() { Box(modifier = Modifier.size(iconSize).clickable { onTap() }) }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `fires exactly once on the LoginScreen fixture`() {
        val code = javaClass.getResource("/fixtures/LoginScreen.kt")!!.readText()
        assertEquals(1, rule.lint(code).size)
    }

    @Test
    fun `is clean on the PrimaryButton fixture`() {
        val code = javaClass.getResource("/fixtures/PrimaryButton.kt")!!.readText()
        assertEquals(0, rule.lint(code).size)
    }
}
