package com.setertek.composea11ylint.rules

import dev.detekt.api.Config
import dev.detekt.test.lint
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class CustomComponentMissingSemanticsSpec {

    private val rule = CustomComponentMissingSemantics(Config.empty)

    @Test
    fun `flags a custom toggle widget with no role or semantics`() {
        val code = """
            @Composable
            fun PowerToggle(isOn: Boolean, onToggle: () -> Unit) {
                Box(modifier = Modifier.clickable { onToggle() }) { }
            }
        """.trimIndent()
        assertEquals(1, rule.lint(code).size)
    }

    @Test
    fun `does not flag when a Role is declared`() {
        val code = """
            @Composable
            fun PowerToggle(isOn: Boolean, onToggle: () -> Unit) {
                Box(modifier = Modifier.toggleable(value = isOn, onValueChange = onToggle, role = Role.Switch)) { }
            }
        """.trimIndent()
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag a screen-level composable with no handler param`() {
        val code = """
            @Composable
            fun Screen() {
                Box(modifier = Modifier.clickable { foo() }) { }
            }
        """.trimIndent()
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag a composable that is not interactive`() {
        val code = """
            @Composable
            fun Label(onClick: () -> Unit) {
                Text("hi")
            }
        """.trimIndent()
        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `does not flag a non-composable function`() {
        val code = """
            fun helper(onClick: () -> Unit) {
                Modifier.clickable { onClick() }
            }
        """.trimIndent()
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
