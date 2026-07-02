package com.setertek.composea11ylint.conformance

import com.google.gson.Gson

/**
 * One accessibility success criterion and how ComposeA11yLint's findings map to it.
 * This is the core IP: WCAG 2.1 AA success criterion <-> EN 301 549 clause <-> Compose rule.
 */
data class Criterion(
    val sc: String,                       // WCAG success-criterion number, e.g. "1.1.1"
    val title: String,                    // WCAG title, e.g. "Non-text Content"
    val level: String,                    // "A" | "AA"
    val wcagVersion: String,              // "2.1" | "2.2"
    val en301549: String?,                // EN 301 549 clause, or null if not (yet) covered by the standard
    val appliesToSoftware: Boolean,       // false for web/document-only criteria (WCAG2ICT)
    val requirement: String,              // plain-language paraphrase of the requirement
    val automatedBy: List<String> = emptyList(), // rule ids that produce automated evidence for this SC
    val note: String? = null,
)

/**
 * The versioned clause map, loaded from the bundled `clause-map.json` resource.
 * Single source of truth for turning findings into EN 301 549 / EAA conformance evidence.
 */
data class ClauseMap(
    val version: Int = 0,
    val standard: String = "",
    val note: String? = null,
    val criteria: List<Criterion> = emptyList(),
) {
    // NOTE: derive lookups from `criteria` on demand. Do NOT cache them in a constructor-initialized
    // field — Gson instantiates this class via Unsafe and skips the constructor, so any such field
    // would be null at runtime.

    /** The criterion a given rule id produces evidence for, if any. */
    fun forRule(ruleId: String): Criterion? = criteria.firstOrNull { ruleId in it.automatedBy }

    /** The criterion for a WCAG success-criterion number, if present. */
    fun forSc(sc: String): Criterion? = criteria.firstOrNull { it.sc == sc }

    /** Rule ids that this map knows how to attribute to a criterion. */
    fun automatedRuleIds(): Set<String> = criteria.flatMapTo(mutableSetOf()) { it.automatedBy }

    companion object {
        fun load(): ClauseMap {
            val json = ClauseMap::class.java.getResource("/clause-map.json")
                ?.readText()
                ?: error("clause-map.json not found on the classpath")
            return parse(json)
        }

        internal fun parse(json: String): ClauseMap =
            (Gson().fromJson(json, ClauseMap::class.java) ?: ClauseMap()).normalized()
    }
}

// Gson instantiates via Unsafe and skips constructors, so defaults are NOT applied and any missing
// JSON field is left null despite the non-null Kotlin types. Coalesce so lookups can rely on non-null.
@Suppress("USELESS_ELVIS")
private fun ClauseMap.normalized(): ClauseMap = ClauseMap(
    version = version,
    standard = standard ?: "",
    note = note,
    criteria = (criteria ?: emptyList()).map { it.normalized() },
)

@Suppress("USELESS_ELVIS")
private fun Criterion.normalized(): Criterion = Criterion(
    sc = sc ?: "",
    title = title ?: "",
    level = level ?: "",
    wcagVersion = wcagVersion ?: "",
    en301549 = en301549,
    appliesToSoftware = appliesToSoftware,
    requirement = requirement ?: "",
    automatedBy = automatedBy ?: emptyList(),
    note = note,
)
