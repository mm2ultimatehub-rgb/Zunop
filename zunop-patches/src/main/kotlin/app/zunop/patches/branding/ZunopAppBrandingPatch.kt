package app.zunop.patches.branding

import app.revanced.patcher.patch.*
import org.w3c.dom.Element

private val displayNameOption = stringOption(
    default = "Zunop",
    name = "Display name",
    description = "The name shown by Android for the patched app. This does not change its package ID.",
    required = true,
) { value ->
    value != null &&
        value.length in 1..40 &&
        value == value.trim() &&
        value.none { character ->
            character.code < 0x20 || character.code == 0x7f
        }
}

/**
 * Applies Zunop's own identity layer without changing the app package name,
 * signing identity, login flow, or application code.
 */
@Suppress("unused")
val zunopAppBrandingPatch = resourcePatch(
    name = "Zunop App Branding",
    description = "Sets a custom Android app label and keeps launcher activity labels in sync. The package ID remains unchanged.",
    use = false,
) {
    displayNameOption()

    apply {
        val displayName = displayNameOption.value
            ?: throw IllegalStateException("A display name must be selected.")

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw IllegalStateException("AndroidManifest.xml has no application element.")

            application.setAttribute("android:label", displayName)

            listOf("activity", "activity-alias").forEach { componentTag ->
                val components = manifest.getElementsByTagName(componentTag)

                for (index in 0 until components.length) {
                    val component = components.item(index) as? Element ?: continue
                    if (component.hasLauncherIntent()) {
                        component.setAttribute("android:label", displayName)
                    }
                }
            }
        }
    }
}

private fun Element.hasLauncherIntent(): Boolean {
    val intentFilters = getElementsByTagName("intent-filter")

    for (filterIndex in 0 until intentFilters.length) {
        val intentFilter = intentFilters.item(filterIndex) as? Element ?: continue
        val actions = intentFilter.getElementsByTagName("action")
        val categories = intentFilter.getElementsByTagName("category")

        val hasMainAction = (0 until actions.length).any { index ->
            (actions.item(index) as? Element)
                ?.getAttribute("android:name") == "android.intent.action.MAIN"
        }
        val hasLauncherCategory = (0 until categories.length).any { index ->
            (categories.item(index) as? Element)
                ?.getAttribute("android:name") == "android.intent.category.LAUNCHER"
        }

        if (hasMainAction && hasLauncherCategory) return true
    }

    return false
}
