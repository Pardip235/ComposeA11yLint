package com.setertek.composea11ylint.conformance

/** Capabilities that can be gated. Local ones are free; cloud ones are the future paid tier. */
enum class Feature {
    CONFORMANCE_REPORT,        // local
    ACCESSIBILITY_STATEMENT,   // local
    XLSX_EXPORT,               // local
    HISTORY_TREND,             // local
    CLOUD_HISTORY,             // cloud (future paid)
    TEAM_ROLLUPS,              // cloud (future paid)
    HOSTED_STATEMENT,          // cloud (future paid)
}

enum class Tier { FREE, PRO }

/** The set of unlocked features. */
data class Entitlements(val features: Set<Feature>) {
    fun has(feature: Feature): Boolean = feature in features

    companion object {
        fun all(): Entitlements = Entitlements(Feature.values().toSet())
    }
}

/**
 * The single choke point that decides which features are unlocked.
 *
 * Today `monetizationEnabled()` is false by default, so EVERYTHING is unlocked — the free public
 * launch. When you flip it on (system property `composea11y.monetization=true` or env
 * `COMPOSEA11Y_MONETIZATION=true`), entitlements come from [TIER_FEATURES]. The free/paid split
 * lives entirely in that one map: today all LOCAL features are free and only cloud/hosted features
 * need PRO. Changing the split later is a one-line edit here.
 *
 * Milestone 5: replace [resolveTier] with validation of a signed license token (Ed25519) instead of
 * a plain env var. Nothing else in the codebase needs to change.
 */
object FeatureGate {

    private val LOCAL: Set<Feature> = setOf(
        Feature.CONFORMANCE_REPORT,
        Feature.ACCESSIBILITY_STATEMENT,
        Feature.XLSX_EXPORT,
        Feature.HISTORY_TREND,
    )

    private val TIER_FEATURES: Map<Tier, Set<Feature>> = mapOf(
        Tier.FREE to LOCAL,
        Tier.PRO to Feature.values().toSet(),
    )

    fun monetizationEnabled(): Boolean = flag("composea11y.monetization", "COMPOSEA11Y_MONETIZATION")

    fun resolveTier(): Tier =
        when (setting("composea11y.tier", "COMPOSEA11Y_TIER")?.lowercase()) {
            "pro" -> Tier.PRO
            else -> Tier.FREE
        }

    /** Free launch → everything unlocked; once monetization is on → tier-based entitlements. */
    fun resolve(): Entitlements =
        if (!monetizationEnabled()) Entitlements.all()
        else Entitlements(TIER_FEATURES[resolveTier()].orEmpty())

    private fun setting(property: String, env: String): String? =
        System.getProperty(property) ?: System.getenv(env)

    private fun flag(property: String, env: String): Boolean =
        setting(property, env)?.equals("true", ignoreCase = true) ?: false
}
