package com.setertek.composea11ylint.conformance

import java.io.File
import kotlin.system.exitProcess

private val USAGE = """
ComposeA11yLint conformance generator

Usage:
  conformance                                       print the clause map (inspect / verify)
  conformance <findings.json> [meta.json] [outDir]   generate compliance docs from a findings JSON
  conformance snapshot <findings.json> [meta.json] [historyDir]
                                                    snapshot into historyDir/<date>/ and update trend.md

Notes:
  - <findings.json> is the `composeA11yJson` report; produce it by running detekt on your app first.
  - A leading ~ is expanded to your home directory. Use "-" for [meta.json] to skip metadata.
  - Default outDir = ./conformance-out ; default historyDir = ./history

Generate outputs: conformance-report.md, accessibility-statement.md, conformance-audit.xlsx
Snapshot outputs: history/<date>/ (findings + the three docs) and history/trend.md
""".trimIndent()

fun main(args: Array<String>) {
    val clauseMap = ClauseMap.load()

    when (args.getOrNull(0)) {
        null -> {
            printClauseMap(clauseMap)
            println()
            println(USAGE)
        }
        "snapshot" -> runSnapshot(clauseMap, args.drop(1))
        else -> runGenerate(clauseMap, args.toList())
    }
}

private fun runGenerate(clauseMap: ClauseMap, args: List<String>) {
    val findingsFile = requireFindings(args.getOrNull(0))
    val meta = loadMeta(args.getOrNull(1))
    val outDir = resolveFile(args.getOrNull(2) ?: "conformance-out").apply { mkdirs() }
    val ent = FeatureGate.resolve()
    printEntitlements()

    val findings = Findings.load(findingsFile.path)
    warnIfSchemaUnsupported(findings)
    val docs = ConformanceGenerator.generate(clauseMap, findings, meta)
    println(docs.summaryLine)

    writeGated(ent, Feature.CONFORMANCE_REPORT, "conformance report") {
        File(outDir, "conformance-report.md").apply { writeText(docs.conformanceReport) }
    }
    writeGated(ent, Feature.ACCESSIBILITY_STATEMENT, "accessibility statement") {
        File(outDir, "accessibility-statement.md").apply { writeText(docs.accessibilityStatement) }
    }
    writeGated(ent, Feature.XLSX_EXPORT, ".xlsx export") {
        File(outDir, "conformance-audit.xlsx").apply { XlsxWriter.write(this, clauseMap, findings, meta) }
    }
}

private fun runSnapshot(clauseMap: ClauseMap, args: List<String>) {
    val findingsFile = requireFindings(args.getOrNull(0))
    val meta = loadMeta(args.getOrNull(1))
    val historyDir = resolveFile(args.getOrNull(2) ?: "history").apply { mkdirs() }
    val ent = FeatureGate.resolve()
    printEntitlements()

    warnIfSchemaUnsupported(Findings.load(findingsFile.path))
    val dir = History.snapshot(findingsFile, historyDir, clauseMap, meta, entitlements = ent)
    println("Snapshot written to ${dir.path}")
    writeGated(ent, Feature.HISTORY_TREND, "trend report") {
        File(historyDir, "trend.md").apply { writeText(Trend.render(historyDir)) }
    }
}

/** Runs [write] only if [feature] is entitled; otherwise prints a short note. */
private fun writeGated(ent: Entitlements, feature: Feature, label: String, write: () -> File) {
    if (ent.has(feature)) {
        println("Wrote ${write().path}")
    } else {
        println("Skipped $label (requires Pro — set COMPOSEA11Y_TIER=pro or a license).")
    }
}

private fun printEntitlements() {
    if (FeatureGate.monetizationEnabled()) {
        println("Tier: ${FeatureGate.resolveTier()} (monetization on)")
    }
}

// ---- shared helpers --------------------------------------------------------------------------

/**
 * The Findings JSON schema this generator understands. The engine (`:rules`) and this module release
 * independently, so a newer engine may emit a schema this build predates. We warn rather than fail:
 * unknown fields are ignored and the report stays honest, but the user should update conformance.
 */
private const val SUPPORTED_SCHEMA = 1

private fun warnIfSchemaUnsupported(findings: Findings) {
    if (findings.schemaVersion > SUPPORTED_SCHEMA) {
        System.err.println(
            "Warning: findings schemaVersion=${findings.schemaVersion} is newer than this generator " +
                "supports (=$SUPPORTED_SCHEMA). The report may omit new data — update " +
                "io.github.pardip235:composea11ylint-conformance.",
        )
    }
}

private fun requireFindings(arg: String?): File {
    val file = arg?.let { resolveFile(it) }
    if (file == null || !file.isFile) {
        System.err.println("Findings JSON not found: ${file?.path ?: "(none provided)"}")
        System.err.println(
            "Generate it first — run detekt on your app (writes the composeA11yJson report, " +
                "e.g. app/build/reports/detekt/composea11y.json) and pass that path.",
        )
        exitProcess(1)
    }
    return file
}

private fun loadMeta(arg: String?): ProjectMeta {
    val a = arg?.takeIf { it.isNotBlank() && it != "-" } ?: return ProjectMeta.empty()
    val f = resolveFile(a)
    if (!f.isFile) {
        System.err.println("Note: metadata file not found (${f.path}); using placeholders.")
        return ProjectMeta.empty()
    }
    return ProjectMeta.load(f.path)
}

/** Expand a leading `~` to the user's home directory. */
private fun resolveFile(path: String): File {
    val expanded = when {
        path == "~" -> System.getProperty("user.home")
        path.startsWith("~/") -> System.getProperty("user.home") + path.substring(1)
        else -> path
    }
    return File(expanded)
}

private fun printClauseMap(map: ClauseMap) {
    println("ComposeA11yLint conformance — clause map v${map.version}")
    println(map.standard)
    map.criteria.sortedBy { it.sc }.forEach { c ->
        val en = c.en301549 ?: "(no EN 301 549 clause)"
        val coverage = if (c.automatedBy.isEmpty()) "manual review" else "auto: ${c.automatedBy.joinToString()}"
        println("WCAG ${c.sc} (${c.level}, ${c.wcagVersion})  ${c.title} -> EN $en [$coverage]")
    }
}
