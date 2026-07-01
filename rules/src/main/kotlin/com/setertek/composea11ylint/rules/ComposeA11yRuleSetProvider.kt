package com.setertek.composea11ylint.rules

import dev.detekt.api.RuleSet
import dev.detekt.api.RuleSetId
import dev.detekt.api.RuleSetProvider

/**
 * Registers every ComposeA11yLint rule with detekt.
 *
 * Rules are listed in build priority order (see .claude/skills/compose-a11y-rules).
 * Only Rule 1 is implemented; rules 2–5 are registered stubs that report nothing yet,
 * so the ruleset compiles and ships while the engine is filled in.
 *
 * All rules are disabled by default in detekt — they are switched on in config/detekt.yml.
 */
class ComposeA11yRuleSetProvider : RuleSetProvider {

    override val ruleSetId = RuleSetId("compose-a11y")

    override fun instance(): RuleSet = RuleSet(
        ruleSetId,
        listOf(
            ::MissingContentDescription,          // Rule 1 — implemented
            ::TouchTargetSize,                     // Rule 2 — stub
            ::ClickableWithoutRole,                // Rule 3 — stub
            ::CustomComponentMissingSemantics,     // Rule 4 — stub
            ::VisualHeadingWithoutHeading,         // Rule 5 — stub
        ),
    )
}
