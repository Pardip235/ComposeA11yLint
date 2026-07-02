package com.setertek.composea11ylint.conformance

import com.google.gson.Gson
import java.io.File

/**
 * The open engine's stable Findings JSON (produced by the `composeA11yJson` report).
 *
 * Fields are non-null with defaults, but Gson instantiates via Unsafe and skips constructors, so
 * those defaults are NOT applied and any missing JSON field is left null at runtime. [load]/[parse]
 * therefore run [normalized] to coalesce nulls, so the rest of the codebase can rely on non-null.
 */
data class Findings(
    val schemaVersion: Int = 0,
    val tool: String = "",
    val summary: Summary = Summary(),
    val findings: List<Finding> = emptyList(),
) {
    data class Summary(
        val issues: Int = 0,
        val files: Int = 0,
        val high: Int = 0,
        val medium: Int = 0,
        val low: Int = 0,
    )

    data class Finding(
        val rule: String = "",
        val file: String = "",
        val line: Int = 0,
        val severity: String = "",
        val wcag: String = "",
        val message: String = "",
    )

    companion object {
        fun load(path: String): Findings = parse(File(path).readText())

        internal fun parse(json: String): Findings =
            (Gson().fromJson(json, Findings::class.java) ?: Findings()).normalized()
    }
}

@Suppress("USELESS_ELVIS")
private fun Findings.normalized(): Findings = Findings(
    schemaVersion = schemaVersion,
    tool = tool ?: "",
    summary = summary ?: Findings.Summary(),
    findings = (findings ?: emptyList()).map { it.normalized() },
)

@Suppress("USELESS_ELVIS")
private fun Findings.Finding.normalized(): Findings.Finding = Findings.Finding(
    rule = rule ?: "",
    file = file ?: "",
    line = line,
    severity = severity ?: "",
    wcag = wcag ?: "",
    message = message ?: "",
)
