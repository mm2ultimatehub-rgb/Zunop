package app.zunop.manager.patcher.patch

import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PatchCompatibilityTest {
    private fun patch(
        name: String,
        packages: List<CompatiblePackage>? = null
    ) = PatchInfo(name, null, true, packages?.toImmutableList(), null)

    @Test
    fun universalPatchSupportsAnyPackageAndVersion() {
        val info = patch("Universal")

        assertTrue(info.compatibleWith("com.example.one"))
        assertTrue(info.supports("com.example.one", "1.0"))
        assertTrue(info.supports("com.example.two", null))
    }

    @Test
    fun packageWithoutVersionListSupportsEveryVersionForThatPackageOnly() {
        val info = patch(
            "Package scoped",
            listOf(CompatiblePackage("com.example.target", null))
        )

        assertTrue(info.compatibleWith("com.example.target"))
        assertTrue(info.supports("com.example.target", "1.0"))
        assertTrue(info.supports("com.example.target", null))
        assertFalse(info.compatibleWith("com.example.other"))
        assertFalse(info.supports("com.example.other", "1.0"))
    }

    @Test
    fun versionRestrictedPatchRequiresExactSupportedVersion() {
        val info = patch(
            "Version restricted",
            listOf(
                CompatiblePackage(
                    "com.example.target",
                    setOf("5.1.0", "5.2.0").toImmutableSet()
                )
            )
        )

        assertTrue(info.compatibleWith("com.example.target"))
        assertTrue(info.supports("com.example.target", "5.1.0"))
        assertTrue(info.supports("com.example.target", "5.2.0"))
        assertFalse(info.supports("com.example.target", "5.3.0"))
        assertFalse(info.supports("com.example.target", null))
    }

    @Test
    fun scopedBundleSeparatesCompatibleIncompatibleAndUniversalPatches() {
        val packageName = "com.example.target"
        val global = PatchBundleInfo.Global(
            name = "Test bundle",
            version = "1.0",
            releasedAt = null,
            uid = 42,
            patches = listOf(
                patch("Universal"),
                patch("Any target version", listOf(CompatiblePackage(packageName, null))),
                patch(
                    "Only old version",
                    listOf(CompatiblePackage(packageName, setOf("5.1.0").toImmutableSet()))
                ),
                patch("Wrong package", listOf(CompatiblePackage("com.example.other", null)))
            )
        )

        val scoped = global.forPackage(packageName, "5.2.0")

        assertEquals(listOf("Any target version"), scoped.compatible.map { it.name })
        assertEquals(listOf("Only old version"), scoped.incompatible.map { it.name })
        assertEquals(listOf("Universal"), scoped.universal.map { it.name })
        assertEquals(
            listOf("Any target version", "Universal"),
            scoped.patchSequence(allowIncompatible = false).map { it.name }.toList()
        )
        assertEquals(
            listOf("Universal", "Any target version", "Only old version"),
            scoped.patchSequence(allowIncompatible = true).map { it.name }.toList()
        )
    }
}
