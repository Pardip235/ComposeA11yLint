package com.setertek.composea11ylint.rules

import dev.detekt.api.Config
import dev.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class MissingContentDescriptionSpec {

    private val rule = MissingContentDescription(Config.empty)

    @Test
    fun `flags empty contentDescription on Icon`() {
        val code = """fun S() { Icon(painter = p, contentDescription = "") }"""
        assertEquals(1, rule.lint(code).size)
    }

    @Test
    fun `flags junk resource-id contentDescription on Image`() {
        val code = """fun S() { Image(painter = p, contentDescription = "ic_logo") }"""
        assertEquals(1, rule.lint(code).size)
    }

    @Test
    fun `flags generic-word contentDescription`() {
        val code = """fun S() { Icon(painter = p, contentDescription = "icon") }"""
        assertEquals(1, rule.lint(code).size)
    }

    @Test
    fun `does not flag a stringResource label`() {
        val code = """fun S() { Image(painter = p, contentDescription = stringResource(R.string.x)) }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag a real human label`() {
        val code = """fun S() { Icon(painter = p, contentDescription = "Delete message") }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag a real label that merely starts with a resource-id prefix`() {
        val code = """fun S() { Icon(painter = p, contentDescription = "Icon-based navigation") }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag null (decorative is valid)`() {
        val code = """fun S() { Icon(painter = p, contentDescription = null) }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `ignores non Image or Icon calls`() {
        val code = """fun S() { Foo(contentDescription = "") }"""
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `fires exactly on the two Rule-1 issues planted in LoginScreen fixture`() {
        val code = javaClass.getResource("/fixtures/LoginScreen.kt")!!.readText()
        assertEquals(2, rule.lint(code).size)
    }

    @Test
    fun `is clean on the PrimaryButton fixture`() {
        val code = javaClass.getResource("/fixtures/PrimaryButton.kt")!!.readText()
        assertEquals(0, rule.lint(code).size)
    }
}
