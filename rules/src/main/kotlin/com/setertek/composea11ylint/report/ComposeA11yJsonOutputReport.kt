package com.setertek.composea11ylint.report

import dev.detekt.api.Detektion
import dev.detekt.api.OutputReport

/**
 * detekt OutputReport that writes the stable Findings JSON. Enable it by mapping the report id
 * `composeA11yJson` to an output path in your detekt configuration (see README).
 */
class ComposeA11yJsonOutputReport : OutputReport {
    override val id: String = "composeA11yJson"
    override fun render(detektion: Detektion): String = JsonReporter.render(detektion.toA11yReport())
}
