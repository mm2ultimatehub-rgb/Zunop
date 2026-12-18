package app.zunop.manager.ui.component.patches

import app.zunop.manager.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PatchPresentationTest {
    @Test
    fun originalZunopPatchIdsGetFriendlyDisplayTitles() {
        assertEquals(R.string.zunop_patch_branding_title, presentPatch("Zunop App Branding", null).titleResource)
        assertEquals(R.string.zunop_patch_large_screen_title, presentPatch("Zunop Large Screen Compatibility", null).titleResource)
        assertEquals(R.string.zunop_patch_orientation_title, presentPatch("Zunop App Orientation", null).titleResource)
        assertEquals(R.string.zunop_patch_production_title, presentPatch("Zunop Production Manifest", null).titleResource)
    }

    @Test
    fun upstreamNamesRemainSearchableAndAreNotReplaced() {
        val originalName = "Remove ads"
        val presentation = presentPatch(originalName, "Removes advertisements from the app.")
        assertEquals(null, presentation.titleResource)
        assertTrue(presentation.searchableText.contains(originalName))
        assertEquals(PatchCategory.ADS, presentation.category)
    }

    @Test
    fun categoriesAreInferredFromNameAndDescription() {
        assertEquals(PatchCategory.PLAYBACK, presentPatch("Background playback", null).category)
        assertEquals(PatchCategory.PRIVACY, presentPatch("Disable tracking", null).category)
        assertEquals(PatchCategory.DOWNLOADS, presentPatch("Export media", null).category)
        assertEquals(PatchCategory.APPEARANCE, presentPatch("Custom theme", null).category)
        assertEquals(PatchCategory.GENERAL, presentPatch("Miscellaneous utility", null).category)
    }

    @Test
    fun technicalIdentifiersAreCleanedOnlyForDisplay() {
        assertEquals("Remove ads", cleanPatchDisplayName("Remove_ads"))
        assertEquals("Custom theme", cleanPatchDisplayName("Custom-theme"))
    }
}
