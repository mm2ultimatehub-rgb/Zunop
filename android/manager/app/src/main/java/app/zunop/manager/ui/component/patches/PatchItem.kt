package app.zunop.manager.ui.component.patches

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.zunop.manager.R
import app.zunop.manager.patcher.patch.PatchInfo
import app.zunop.manager.ui.component.TooltipIconButton
import app.zunop.manager.ui.component.haptics.HapticCheckbox

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PatchItem(
    patch: PatchInfo,
    onOptionsDialog: () -> Unit,
    selected: Boolean,
    onToggle: () -> Unit,
    compatible: Boolean = true,
    readOnly: Boolean = false,
    scopedPackageName: String? = null
) {
    val presentation = remember(patch.name, patch.description) {
        presentPatch(patch.name, patch.description)
    }
    val displayTitle = presentation.titleResource?.let { stringResource(it) }
        ?: cleanPatchDisplayName(patch.name)
    val categoryLabel = stringResource(presentation.category.labelResource)
    val compatibilityLabel = when {
        patch.compatiblePackages == null -> stringResource(R.string.universal)
        scopedPackageName != null -> {
            val target = patch.compatiblePackages.firstOrNull { it.packageName == scopedPackageName }
            when {
                target == null -> null
                target.versions.isNullOrEmpty() -> stringResource(R.string.patches_view_any_version)
                else -> stringResource(R.string.zunop_patch_supported_versions, target.versions.size)
            }
        }
        else -> stringResource(R.string.zunop_patch_supported_apps, patch.compatiblePackages.size)
    }

    val categoryIcon: ImageVector = when (presentation.category) {
        PatchCategory.ADS -> Icons.Outlined.Campaign
        PatchCategory.PLAYBACK -> Icons.Outlined.PlayCircleOutline
        PatchCategory.APPEARANCE -> Icons.Outlined.Palette
        PatchCategory.PRIVACY -> Icons.Outlined.Lock
        PatchCategory.DOWNLOADS -> Icons.Outlined.Download
        PatchCategory.GENERAL -> Icons.Outlined.AutoAwesome
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .animateContentSize()
            .clickable(enabled = !readOnly, onClick = onToggle),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.52f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HapticCheckbox(
                checked = selected,
                onCheckedChange = { onToggle() },
                enabled = compatible && !readOnly
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (compatible) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )

                patch.description?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    PatchTag(
                        text = categoryLabel,
                        icon = categoryIcon,
                        emphasized = true
                    )
                    compatibilityLabel?.let {
                        PatchTag(text = it)
                    }
                    if (!compatible) {
                        PatchTag(
                            text = stringResource(R.string.zunop_patch_incompatible),
                            emphasized = false
                        )
                    }
                }
            }

            if (patch.options?.isNotEmpty() == true) {
                TooltipIconButton(
                    onClick = onOptionsDialog,
                    enabled = compatible || readOnly,
                    tooltip = stringResource(R.string.settings)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.settings),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun PatchTag(
    text: String,
    icon: ImageVector? = null,
    emphasized: Boolean = false
) {
    Surface(
        color = if (emphasized) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHighest,
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon?.let {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = if (emphasized) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = if (emphasized) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
