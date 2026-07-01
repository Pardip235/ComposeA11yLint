package com.setertek.composea11ylint.report

/**
 * Renders an [A11yReport] as the stable Findings JSON. This is the contract between the engine
 * and any downstream reporter (the free one here, the paid one later) — additive changes only,
 * never rename a field. Hand-rolled so the module needs no JSON dependency.
 *
 * Shape (see .claude/skills/project-context/references/findings-schema.md):
 * {
 *   "schemaVersion": 1,
 *   "tool": "ComposeA11yLint",
 *   "summary": { "issues", "files", "high", "medium", "low" },
 *   "findings": [ { "rule", "file", "line", "severity", "wcag", "message" } ]
 * }
 */
object JsonReporter {

    const val SCHEMA_VERSION = 1
    const val TOOL = "ComposeA11yLint"

    fun render(report: A11yReport): String {
        val s = report.summary
        val sb = StringBuilder()
        sb.append("{\n")
        sb.append("  \"schemaVersion\": ").append(SCHEMA_VERSION).append(",\n")
        sb.append("  \"tool\": \"").append(TOOL).append("\",\n")
        sb.append("  \"summary\": { ")
            .append("\"issues\": ").append(s.issues).append(", ")
            .append("\"files\": ").append(s.files).append(", ")
            .append("\"high\": ").append(s.high).append(", ")
            .append("\"medium\": ").append(s.medium).append(", ")
            .append("\"low\": ").append(s.low)
            .append(" },\n")
        sb.append("  \"findings\": [")
        report.findings.forEachIndexed { i, f ->
            sb.append(if (i == 0) "\n" else ",\n")
            sb.append("    { ")
                .append("\"rule\": \"").append(esc(f.rule)).append("\", ")
                .append("\"file\": \"").append(esc(f.file)).append("\", ")
                .append("\"line\": ").append(f.line).append(", ")
                .append("\"severity\": \"").append(f.severity.label).append("\", ")
                .append("\"wcag\": \"").append(esc(f.wcag)).append("\", ")
                .append("\"message\": \"").append(esc(f.message)).append("\"")
                .append(" }")
        }
        if (report.findings.isNotEmpty()) sb.append("\n  ")
        sb.append("]\n")
        sb.append("}\n")
        return sb.toString()
    }

    /** Minimal JSON string escaping. */
    private fun esc(value: String): String = buildString {
        for (c in value) {
            when (c) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if (c < ' ') append("\\u%04x".format(c.code)) else append(c)
            }
        }
    }
}
