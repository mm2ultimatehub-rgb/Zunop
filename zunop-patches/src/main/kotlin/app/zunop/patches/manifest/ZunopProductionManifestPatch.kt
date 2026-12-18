package app.zunop.patches.manifest

import app.revanced.patcher.patch.resourcePatch
import org.w3c.dom.Element

/**
 * Removes manifest flags that mark an output as a debuggable or test-only build.
 * This patch does not sign the APK or change its certificate.
 */
@Suppress("unused")
val zunopProductionManifestPatch = resourcePatch(
    name = "Zunop Production Manifest",
    description = "Turns off Android debug and test-only manifest flags so the output is not marked as a test build. APK signing remains a separate step.",
    use = false,
) {
    apply {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw IllegalStateException("AndroidManifest.xml has no application element.")

            application.setAttribute("android:debuggable", "false")
            application.setAttribute("android:testOnly", "false")
        }
    }
}
