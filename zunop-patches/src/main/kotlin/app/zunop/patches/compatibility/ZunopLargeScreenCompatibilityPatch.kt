package app.zunop.patches.compatibility

import app.revanced.patcher.patch.resourcePatch
import org.w3c.dom.Element

/**
 * Adds Android's large-screen install declarations. It does not redesign
 * an application's layouts or guarantee tablet usability.
 */
@Suppress("unused")
val zunopLargeScreenCompatibilityPatch = resourcePatch(
    name = "Zunop Large Screen Compatibility",
    description = "Declares support for large and extra-large Android screens. This can change install filtering, but does not make an app layout tablet-adaptive.",
    use = false,
) {
    apply {
        document("AndroidManifest.xml").use { manifest ->
            val manifestElement = manifest.documentElement
                ?: throw IllegalStateException("AndroidManifest.xml has no root manifest element.")

            var supportsScreens = manifest.getElementsByTagName("supports-screens")
                .item(0) as? Element

            if (supportsScreens == null) {
                supportsScreens = manifest.createElement("supports-screens")
                val application = manifest.getElementsByTagName("application").item(0)
                    ?: throw IllegalStateException("AndroidManifest.xml has no application element.")
                manifestElement.insertBefore(supportsScreens, application)
            }

            supportsScreens.setAttribute("android:largeScreens", "true")
            supportsScreens.setAttribute("android:xlargeScreens", "true")
        }
    }
}
