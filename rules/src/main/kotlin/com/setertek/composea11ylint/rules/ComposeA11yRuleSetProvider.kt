package com.setertek.composea11ylint.rules

import dev.detekt.api.RuleSet
import dev.detekt.api.RuleSetId
import dev.detekt.api.RuleSetProvider

/**
 * Registers every ComposeA11yLint rule with detekt.
 *
 * Rules are listed in build priority order (see the rule spec in CONTRIBUTING.md).
 * All rules are disabled by default in detekt — they are switched on in config/detekt.yml.
 */
class ComposeA11yRuleSetProvider : RuleSetProvider {

    override val ruleSetId = RuleSetId("compose-a11y")

    override fun instance(): RuleSet = RuleSet(
        ruleSetId,
        listOf(
            ::MissingContentDescription,          // Rule 1 — WCAG 1.1.1
            ::TouchTargetSize,                     // Rule 2 — WCAG 2.5.8
            ::ClickableWithoutRole,                // Rule 3 — WCAG 4.1.2
            ::CustomComponentMissingSemantics,     // Rule 4 — WCAG 4.1.2
            ::VisualHeadingWithoutHeading,         // Rule 5 — WCAG 1.3.1
            ::ColorContrast,                        // Rule 6 — WCAG 1.4.3
        ),
    )
}
