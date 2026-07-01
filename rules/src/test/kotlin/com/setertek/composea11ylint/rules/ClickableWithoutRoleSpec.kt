package com.setertek.composea11ylint.rules

import dev.detekt.api.Config
import dev.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ClickableWithoutRoleSpec {

    private val rule = ClickableWithoutRole(Config.empty)

    @Test
    fun `flags an opaque clickable container with a non-text child`() {
        val code =
            """fun S() { Card(modifier = Modifier.clickable { onSelect() }) { Icon(Icons.Default.Check, contentDescription = null) } }"""
        assertEquals(1, rule.lint(code).size)
    }

    @Test
    fun `does not flag when onClickLabel is provided`() {
        val code =
            """fun S() { Card(modifier = Modifier.clickable(onClickLabel = stringResource(R.string.x), onClick = onExpand)) { Icon(y, contentDescription = null) } }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag when a role argument is provided`() {
        val code =
            """fun S() { Card(modifier = Modifier.clickable(role = Role.Button) { onTap() }) { Icon(z, contentDescription = null) } }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag when semantics is set in the chain`() {
        val code =
            """fun S() { Card(modifier = Modifier.clickable { onSelect() }.semantics { role = Role.Button }) { Icon(w, contentDescription = null) } }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag when content has a visible Text label`() {
        val code = """fun S() { Card(modifier = Modifier.clickable { onSelect() }) { Text(label) } }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag a custom-drawn clickable with no child composable`() {
        val code = """fun S() { Box(modifier = Modifier.clickable { onTap() }) { } }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag a clickable with no content block`() {
        val code = """fun S() { Box(modifier = Modifier.size(24.dp).clickable { onTap() }) }"""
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
