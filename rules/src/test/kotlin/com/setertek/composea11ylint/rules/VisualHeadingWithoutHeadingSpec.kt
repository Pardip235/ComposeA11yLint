package com.setertek.composea11ylint.rules

import dev.detekt.api.Config
import dev.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class VisualHeadingWithoutHeadingSpec {

    private val rule = VisualHeadingWithoutHeading(Config.empty)

    @Test
    fun `flags a headline-styled Text without heading semantics`() {
        val code = """fun S() { Text(text = "Sign in", style = MaterialTheme.typography.headlineSmall) }"""
        assertEquals(1, rule.lint(code).size)
    }

    @Test
    fun `flags a titleLarge-styled Text without heading semantics`() {
        val code = """fun S() { Text("Title", style = MaterialTheme.typography.titleLarge) }"""
        assertEquals(1, rule.lint(code).size)
    }

    @Test
    fun `does not flag when heading() semantics is present`() {
        val code =
            """fun S() { Text(text = "P", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() }) }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag a body-styled Text`() {
        val code = """fun S() { Text(text = "x", style = MaterialTheme.typography.bodyLarge) }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag a Text with no style`() {
        val code = """fun S() { Text(text = stringResource(R.string.submit)) }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag a non-literal style (not statically determinable)`() {
        val code = """fun S() { Text("x", style = myCustomStyle) }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag a longer token that merely starts with a heading token`() {
        // titleLargeEmphasized is a distinct (non-heading) Material3 token; the whole-word match
        // must not treat it as titleLarge.
        val code = """fun S() { Text("x", style = MaterialTheme.typography.titleLargeEmphasized) }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `flags a heading style even when chained (e_g_ _copy)`() {
        val code =
            """fun S() { Text("x", style = MaterialTheme.typography.headlineSmall.copy(color = c)) }"""
        assertEquals(1, rule.lint(code).size)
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
