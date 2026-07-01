package com.setertek.composea11ylint.report

import dev.detekt.api.Detektion
import java.nio.file.Path
import java.nio.file.Paths

/**
 * Maps a detekt result into our stable [A11yReport]. Keeps only ComposeA11yLint's own rules
 * (by rule id present in [RuleCatalog]) so the report never picks up findings from other rulesets
 * that may run in the same detekt invocation.
 */
internal fun Detektion.toA11yReport(): A11yReport =
    A11yReport(
        issues
            .filter { it.ruleInstance.id in RuleCatalog.specs }
            .map { issue ->
                RuleCatalog.finding(
                    rule = issue.ruleInstance.id,
                    file = relativePath(issue.location.path),
                    line = issue.location.source.line,
                    message = issue.message,
                )
            },
    )

/** Present file paths relative to the working directory when possible (keeps reports portable). */
private fun relativePath(path: Path): String = runCatching {
    if (path.isAbsolute) Paths.get("").toAbsolutePath().relativize(path).toString() else path.toString()
}.getOrDefault(path.toString())
