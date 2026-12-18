package app.zunop.manager.ui.component.patches

import app.zunop.manager.patcher.patch.PatchBundleInfo
import app.zunop.manager.patcher.patch.PatchInfo
import app.zunop.manager.ui.viewmodel.PatchesSelectorViewModel.Companion.SHOW_INCOMPATIBLE
import app.zunop.manager.ui.viewmodel.PatchesSelectorViewModel.Companion.SHOW_UNIVERSAL

fun buildBundleSections(
    bundles: List<PatchBundleInfo.Scoped>,
    query: String = "",
    filter: Int,
    collapsedBundleUids: List<Int>,
    selectedPackageNames: Set<String> = emptySet(),
    forceExpanded: Boolean = false
): List<BundleSection> {
    fun PatchInfo.matchesPackageFilter(): Boolean {
        if (selectedPackageNames.isEmpty()) return true
        val packages = compatiblePackages ?: return true
        return packages.any { it.packageName in selectedPackageNames }
    }

    fun PatchInfo.matchesSearchQuery(): Boolean {
        if (query.isBlank()) return true

        val presentation = presentPatch(name, description)
        return presentation.searchableText.contains(query, ignoreCase = true) ||
            cleanPatchDisplayName(name).contains(query, ignoreCase = true) ||
            presentation.category.name.contains(query, ignoreCase = true) ||
            compatiblePackages?.any { pkg ->
                pkg.packageName.contains(query, ignoreCase = true) ||
                    pkg.versions?.any { it.contains(query, ignoreCase = true) } == true
            } == true ||
            options?.any { option ->
                option.name.contains(query, ignoreCase = true) ||
                    option.description.contains(query, ignoreCase = true)
            } == true
    }

    fun List<PatchInfo>.searched() = filter {
        (it.matchesSearchQuery()) && it.matchesPackageFilter()
    }

    return bundles.mapNotNull { bundle ->
        BundleSection(
            bundle = bundle,
            compatible = bundle.compatible.searched(),
            universal = if (filter and SHOW_UNIVERSAL != 0) bundle.universal.searched() else emptyList(),
            incompatible = if (filter and SHOW_INCOMPATIBLE != 0) bundle.incompatible.searched() else emptyList(),
            expanded = forceExpanded || bundle.uid !in collapsedBundleUids
        ).takeIf { query.isBlank() || it.hasVisiblePatches }
    }
}
