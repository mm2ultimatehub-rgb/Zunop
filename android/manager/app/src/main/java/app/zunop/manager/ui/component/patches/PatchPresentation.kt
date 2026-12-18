package app.zunop.manager.ui.component.patches

import app.zunop.manager.R

/**
 * Presentation-only metadata for the Zunop patch catalogue.
 *
 * The upstream patch name remains the stable identity used by dependencies,
 * selection persistence and the patcher. This model only changes what the
 * user sees in the Manager UI.
 */
enum class PatchCategory(val labelResource: Int) {
    ADS(R.string.zunop_patch_category_ads),
    PLAYBACK(R.string.zunop_patch_category_playback),
    APPEARANCE(R.string.zunop_patch_category_appearance),
    PRIVACY(R.string.zunop_patch_category_privacy),
    DOWNLOADS(R.string.zunop_patch_category_downloads),
    GENERAL(R.string.zunop_patch_category_general)
}

data class PatchPresentation(
    val titleResource: Int?,
    val category: PatchCategory,
    val searchableText: String
)

private val zunopPatchTitles = mapOf(
    "Zunop App Branding" to R.string.zunop_patch_branding_title,
    "Zunop Large Screen Compatibility" to R.string.zunop_patch_large_screen_title,
    "Zunop App Orientation" to R.string.zunop_patch_orientation_title,
    "Zunop Production Manifest" to R.string.zunop_patch_production_title
)

private fun String.containsAny(vararg terms: String) =
    terms.any { contains(it, ignoreCase = true) }

fun presentPatch(name: String, description: String?): PatchPresentation {
    val searchableText = listOfNotNull(name, description).joinToString(" ")
    val category = when {
        searchableText.containsAny("advert", " ad", "ads", "sponsor", "promoted") ->
            PatchCategory.ADS
        searchableText.containsAny("playback", "player", "video", "audio", "shorts", "speed", "quality", "background") ->
            PatchCategory.PLAYBACK
        searchableText.containsAny("privacy", "tracking", "analytics", "fingerprint", "spoof", "telemetry") ->
            PatchCategory.PRIVACY
        searchableText.containsAny("download", "offline", "export", "save file") ->
            PatchCategory.DOWNLOADS
        searchableText.containsAny("theme", "color", "colour", "icon", "layout", "appearance", "branding", "toolbar", "button", "orientation", "screen") ->
            PatchCategory.APPEARANCE
        else -> PatchCategory.GENERAL
    }

    return PatchPresentation(
        titleResource = zunopPatchTitles[name],
        category = category,
        searchableText = searchableText
    )
}

/** A conservative fallback for technical identifiers; ordinary names stay untouched. */
fun cleanPatchDisplayName(name: String): String {
    val cleaned = name.replace(Regex("[-_]+"), " ").replace(Regex("\\s+"), " ").trim()
    return cleaned.ifEmpty { name }
}
