package com.setertek.composea11ylint.report

/** Severity of a finding, in the stable order high > medium > low. */
enum class Severity(val label: String) {
    HIGH("high"),
    MEDIUM("medium"),
    LOW("low"),
}

/**
 * One accessibility finding. This is the stable shape downstream reporters and tools consume.
 * Richer remediation fields (separate element / current / suggested-fix) can be layered on later;
 * here the rule's [message] carries the human-readable detail.
 */
data class A11yFinding(
    val rule: String,
    val file: String,
    val line: Int,
    val severity: Severity,
    val wcag: String,
    val message: String,
)

/** A whole report: the findings plus a computed [summary]. */
data class A11yReport(val findings: List<A11yFinding>) {

    data class Summary(
        val issues: Int,
        val files: Int,
        val high: Int,
        val medium: Int,
        val low: Int,
    )

    val summary: Summary
        get() = Summary(
            issues = findings.size,
            files = findings.map { it.file }.distinct().size,
            high = findings.count { it.severity == Severity.HIGH },
            medium = findings.count { it.severity == Severity.MEDIUM },
            low = findings.count { it.severity == Severity.LOW },
        )
}
