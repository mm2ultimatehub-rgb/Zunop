package app.zunop.patches.orientation

import app.revanced.patcher.patch.resourcePatch
import app.revanced.patcher.patch.stringOption
import org.w3c.dom.Element

private val orientationOption = stringOption(
    default = "System default",
    values = mapOf(
        "System default" to "System default",
        "Portrait" to "Portrait",
        "Landscape" to "Landscape",
        "Follow sensor" to "Follow sensor",
    ),
    name = "Orientation",
    description = "Sets the screen orientation of launcher activities in the patched app.",
    required = true,
) { value ->
    value != null && value in setOf("System default", "Portrait", "Landscape", "Follow sensor")
}

/**
 * Adds a user-selectable orientation policy to the launcher activity.
 * Only the manifest is changed; the original APK and signing identity are untouched.
 */
@Suppress("unused")
val zunopAppOrientationPatch = resourcePatch(
    name = "Zunop App Orientation",
    description = "Choose system default, portrait, landscape, or sensor-driven orientation for the app's launcher activity.",
    use = false,
) {
    orientationOption()

    apply {
        val orientation = when (orientationOption.value) {
            "System default" -> null
            "Portrait" -> "portrait"
            "Landscape" -> "landscape"
            "Follow sensor" -> "fullSensor"
            else -> throw IllegalStateException("A valid orientation must be selected.")
        }

        document("AndroidManifest.xml").use { manifest ->
            val activities = manifest.getElementsByTagName("activity")
            val launcherActivities = mutableListOf<Element>()

            for (index in 0 until activities.length) {
                val activity = activities.item(index) as? Element ?: continue
                if (activity.hasLauncherIntent()) launcherActivities += activity
            }

            if (launcherActivities.isEmpty()) {
                throw IllegalStateException("No launcher activity was found in AndroidManifest.xml.")
            }

            launcherActivities.forEach { activity ->
                if (orientation == null) {
                    activity.removeAttribute("android:screenOrientation")
                } else {
                    activity.setAttribute("android:screenOrientation", orientation)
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
