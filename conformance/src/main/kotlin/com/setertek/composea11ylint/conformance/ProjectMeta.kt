package com.setertek.composea11ylint.conformance

import com.google.gson.Gson
import java.io.File

/**
 * Project details the compliance documents need but the findings JSON doesn't carry.
 * Supplied as a small `project-meta.json`. Placeholders are used when a field is blank.
 */
data class ProjectMeta(
    val appName: String = "",
    val vendor: String = "",
    val contactEmail: String = "",
    val feedbackUrl: String = "",
    val statementDate: String = "",          // ISO date the statement was prepared/reviewed
    val targetComplianceDate: String = "",   // when remaining issues are expected to be fixed
    val platform: String = "Android (Jetpack Compose)",
    val enforcementBody: String = "",        // national EAA enforcement contact (member-state specific)
) {
    fun appNameOrPlaceholder() = appName.ifBlank { "«app name»" }
    fun vendorOrPlaceholder() = vendor.ifBlank { "«vendor / provider»" }
    fun contactOrPlaceholder() = contactEmail.ifBlank { "«contact email»" }
    fun feedbackOrPlaceholder() = feedbackUrl.ifBlank { "«feedback URL / form»" }
    fun dateOrPlaceholder() = statementDate.ifBlank { "«YYYY-MM-DD»" }

    companion object {
        fun load(path: String): ProjectMeta = parse(File(path).readText())

        internal fun parse(json: String): ProjectMeta =
            (Gson().fromJson(json, ProjectMeta::class.java) ?: ProjectMeta()).normalized()

        fun empty(): ProjectMeta = ProjectMeta()
    }
}

// Gson instantiates via Unsafe and skips constructors, so defaults are NOT applied and missing JSON
// fields are left null despite the non-null Kotlin types. Coalesce so the *OrPlaceholder helpers and
// direct field reads (platform, enforcementBody) never NPE.
@Suppress("USELESS_ELVIS")
private fun ProjectMeta.normalized(): ProjectMeta = ProjectMeta(
    appName = appName ?: "",
    vendor = vendor ?: "",
    contactEmail = contactEmail ?: "",
    feedbackUrl = feedbackUrl ?: "",
    statementDate = statementDate ?: "",
    targetComplianceDate = targetComplianceDate ?: "",
    platform = platform ?: "Android (Jetpack Compose)",
    enforcementBody = enforcementBody ?: "",
)
