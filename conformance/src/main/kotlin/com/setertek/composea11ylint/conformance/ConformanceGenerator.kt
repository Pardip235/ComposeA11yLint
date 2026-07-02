package com.setertek.composea11ylint.conformance

/** Per-criterion conformance status derived from findings + the clause map. */
data class CriterionStatus(
    val criterion: Criterion,
    val findingCount: Int,
    val status: Status,
) {
    enum class Status(val label: String) {
        FAILS("Does not fully support"),
        NO_AUTOMATED_ISSUES("No automated issues found"),
        NOT_ASSESSED("Not assessed (manual review required)"),
    }
}

/** The generated compliance documents (Markdown). One entry point so licensing can wrap it later. */
data class GeneratedDocs(
    val conformanceReport: String,
    val accessibilityStatement: String,
    val summaryLine: String,
)

/**
 * Turns the open engine's Findings JSON into EN 301 549 / EAA compliance documents.
 *
 * Honesty by design: static analysis yields only *partial* evidence. Criteria with no automated
 * rule are reported as "Not assessed", and the statement never claims full conformance.
 */
object ConformanceGenerator {

    fun statuses(clauseMap: ClauseMap, findings: Findings): List<CriterionStatus> =
        clauseMap.criteria.map { c ->
            val count = findings.findings.count { it.rule in c.automatedBy }
            val status = when {
                c.automatedBy.isEmpty() -> CriterionStatus.Status.NOT_ASSESSED
                count > 0 -> CriterionStatus.Status.FAILS
                else -> CriterionStatus.Status.NO_AUTOMATED_ISSUES
            }
            CriterionStatus(c, count, status)
        }

    fun generate(clauseMap: ClauseMap, findings: Findings, meta: ProjectMeta): GeneratedDocs {
        val statuses = statuses(clauseMap, findings)
        return GeneratedDocs(
            conformanceReport = renderReport(findings, meta, statuses),
            accessibilityStatement = renderStatement(findings, meta, statuses),
            summaryLine = summaryLine(findings, statuses),
        )
    }

    private fun summaryLine(findings: Findings, statuses: List<CriterionStatus>): String {
        val fails = statuses.count { it.status == CriterionStatus.Status.FAILS }
        return "Conformance: ${findings.findings.size} automated issue(s); " +
            "$fails criterion(s) not fully supported, " +
            "${statuses.count { it.status == CriterionStatus.Status.NOT_ASSESSED }} not assessed."
    }

    // ---- EN 301 549 conformance report -------------------------------------------------------

    private fun renderReport(findings: Findings, meta: ProjectMeta, statuses: List<CriterionStatus>): String {
        val sb = StringBuilder()
        sb.append("# EN 301 549 / WCAG 2.1 AA conformance report — ${meta.appNameOrPlaceholder()}\n\n")
        sb.append("**Platform:** ${meta.platform}  \n")
        sb.append("**Prepared:** ${meta.dateOrPlaceholder()}  \n")
        sb.append("**Tool:** ComposeA11yLint (automated static analysis)\n\n")
        sb.append(DISCLAIMER).append("\n\n")

        sb.append("## Summary\n\n")
        sb.append("${findings.findings.size} automated issue(s) across ${findings.summary.files} file(s).\n\n")
        sb.append("| WCAG SC | Title | Level | EN 301 549 | Status | Issues |\n")
        sb.append("|---|---|---|---|---|---|\n")
        for (s in statuses.sortedBy { it.criterion.sc }) {
            val c = s.criterion
            val en = c.en301549 ?: "— (WCAG ${c.wcagVersion})"
            sb.append("| ").append(c.sc)
                .append(" | ").append(cell(c.title))
                .append(" | ").append(c.level)
                .append(" | ").append(en)
                .append(" | ").append(s.status.label)
                .append(" | ").append(if (s.findingCount == 0) "—" else s.findingCount.toString())
                .append(" |\n")
        }

        val failing = statuses.filter { it.status == CriterionStatus.Status.FAILS }
        if (failing.isNotEmpty()) {
            sb.append("\n## Non-conformances\n")
            for (s in failing.sortedBy { it.criterion.sc }) {
                val c = s.criterion
                val en = c.en301549?.let { " (EN 301 549 $it)" } ?: " (WCAG ${c.wcagVersion})"
                sb.append("\n### WCAG ${c.sc} ${c.title}$en\n\n")
                sb.append("_${c.requirement}_\n\n")
                for (f in findings.findings.filter { it.rule in c.automatedBy }
                    .sortedWith(compareBy({ it.file }, { it.line }))) {
                    sb.append("- `").append(f.file).append(":").append(f.line).append("` — ")
                        .append(f.message.replace("\n", " ").trim()).append("\n")
                }
                c.note?.let { sb.append("\n> Note: ").append(it).append("\n") }
            }
        }
        return sb.toString()
    }

    // ---- EAA Accessibility Statement (draft) -------------------------------------------------

    private fun renderStatement(findings: Findings, meta: ProjectMeta, statuses: List<CriterionStatus>): String {
        val hasFailures = statuses.any { it.status == CriterionStatus.Status.FAILS }
        val sb = StringBuilder()
        sb.append("# Accessibility Statement — ${meta.appNameOrPlaceholder()}\n\n")
        sb.append(
            "${meta.vendorOrPlaceholder()} is committed to making ${meta.appNameOrPlaceholder()} accessible, " +
                "in line with the European Accessibility Act and EN 301 549 (which incorporates WCAG 2.1 level AA).\n\n",
        )

        sb.append("## Compliance status\n\n")
        sb.append(
            if (hasFailures) {
                "**Partially compliant.** Automated checks found non-conformances (listed below); a full " +
                    "manual assessment of the remaining success criteria is pending.\n\n"
            } else {
                "**Partially compliant.** Automated checks found no issues in the criteria they cover; a full " +
                    "manual assessment of the remaining success criteria is pending.\n\n"
            },
        )

        sb.append("## Non-accessible content\n\n")
        val failing = statuses.filter { it.status == CriterionStatus.Status.FAILS }.sortedBy { it.criterion.sc }
        if (failing.isEmpty()) {
            sb.append("Automated analysis found no issues in the checked criteria. Manual assessment is still " +
                "required before conformance can be claimed.\n\n")
        } else {
            sb.append("The following has been identified (by automated analysis) as not fully accessible:\n\n")
            for (s in failing) {
                val c = s.criterion
                val en = c.en301549?.let { " / EN 301 549 $it" } ?: ""
                sb.append("- **WCAG ${c.sc} ${c.title}$en:** ${s.findingCount} issue(s) — ${c.requirement}\n")
            }
            sb.append("\n")
        }

        sb.append("## Preparation of this statement\n\n")
        sb.append("This statement was prepared on ${meta.dateOrPlaceholder()}. Assessment method: automated " +
            "static analysis with ComposeA11yLint, to be complemented by manual review before publication.\n\n")

        sb.append("## Feedback and contact\n\n")
        sb.append("If you encounter accessibility barriers, contact ${meta.contactOrPlaceholder()} " +
            "or use ${meta.feedbackOrPlaceholder()}.\n\n")

        sb.append("## Enforcement procedure\n\n")
        sb.append(
            meta.enforcementBody.ifBlank {
                "«Reference the competent national enforcement body for the EAA in your member state.»"
            },
        ).append("\n\n")

        sb.append("---\n")
        sb.append("> **Draft.** Automated static analysis produces partial evidence only. Complete the " +
            "manual-assessment sections and obtain legal review before publishing this statement.\n")
        return sb.toString()
    }

    private const val DISCLAIMER =
        "> **Scope & limitations.** This report is generated by automated static analysis of Jetpack " +
            "Compose source. It covers only success criteria a rule can evaluate statically and cannot " +
            "confirm full conformance. Criteria without an automated rule are marked *Not assessed* and " +
            "require manual review."

    private fun cell(value: String): String =
        value.replace("\\", "\\\\").replace("|", "\\|").replace("\n", " ").trim()
}
