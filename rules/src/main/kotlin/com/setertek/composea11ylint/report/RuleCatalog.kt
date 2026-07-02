package com.setertek.composea11ylint.report

/**
 * Static mapping of rule id (the detekt rule class simple name) to its fixed WCAG success
 * criterion and severity. This is the single source of truth that turns a raw detekt finding
 * (file + line + message) into an enriched [A11yFinding] for the report.
 *
 * Keep this in lockstep with the rule classes and the rule spec in CONTRIBUTING.md.
 */
object RuleCatalog {

    data class Spec(val severity: Severity, val wcag: String)

    val specs: Map<String, Spec> = mapOf(
        "MissingContentDescription" to Spec(Severity.HIGH, "1.1.1"),
        "TouchTargetSize" to Spec(Severity.HIGH, "2.5.8"),
        "ClickableWithoutRole" to Spec(Severity.HIGH, "4.1.2"),
        "CustomComponentMissingSemantics" to Spec(Severity.MEDIUM, "4.1.2"),
        "VisualHeadingWithoutHeading" to Spec(Severity.LOW, "1.3.1"),
        "ColorContrast" to Spec(Severity.HIGH, "1.4.3"),
    )

    /** Build an enriched finding, looking up severity + WCAG by rule id. */
    fun finding(rule: String, file: String, line: Int, message: String): A11yFinding {
        val spec = specs[rule] ?: Spec(Severity.MEDIUM, "—")
        return A11yFinding(rule, file, line, spec.severity, spec.wcag, message)
    }
}
