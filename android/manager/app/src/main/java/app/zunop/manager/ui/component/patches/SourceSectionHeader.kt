package app.zunop.manager.ui.component.patches

import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import app.zunop.manager.R
import app.zunop.manager.patcher.patch.PatchBundleInfo
import app.zunop.manager.ui.component.TooltipIconButton
import app.zunop.manager.ui.component.haptics.HapticTriStateCheckbox
import app.zunop.manager.util.relativeTime

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SourceSectionHeader(
    bundle: PatchBundleInfo.Scoped,
    expanded: Boolean,
    selectionState: Boolean?,
    onClick: () -> Unit,
    onSelectionClick: () -> Unit,
    onExpandToggle: () -> Unit,
    onDeleteClick: () -> Unit,
    sourceEditMode: Boolean,
    readOnly: Boolean,
    loadIssue: String?
) {
    val toggleableState = when (selectionState) {
        true -> ToggleableState.On
        false -> ToggleableState.Off
        null -> ToggleableState.Indeterminate
    }
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 0f else -90f,
        animationSpec = tween(durationMillis = 250, easing = EaseInOut),
        label = "Zunop source expand state"
    )

    val sourceLabel = when {
        bundle.name.contains("zunop", ignoreCase = true) ->
            stringResource(R.string.zunop_source_original)
        bundle.name.contains("revanced", ignoreCase = true) ->
            stringResource(R.string.zunop_source_upstream)
        else -> stringResource(R.string.zunop_source_custom)
    }
    val sourceColor = when {
        bundle.name.contains("zunop", ignoreCase = true) ->
            MaterialTheme.colorScheme.primaryContainer
        bundle.name.contains("revanced", ignoreCase = true) ->
            MaterialTheme.colorScheme.surfaceContainerHighest
        else -> MaterialTheme.colorScheme.tertiaryContainer
    }
    val sourceTextColor = when {
        bundle.name.contains("zunop", ignoreCase = true) ->
            MaterialTheme.colorScheme.onPrimaryContainer
        bundle.name.contains("revanced", ignoreCase = true) ->
            MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onTertiaryContainer
    }

    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        leadingContent = {
            HapticTriStateCheckbox(
                state = toggleableState,
                onClick = onSelectionClick,
                enabled = !readOnly
            )
        },
        headlineContent = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.zunop_source_caption),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text(
                        text = bundle.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        color = sourceColor,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = sourceLabel,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = sourceTextColor
                        )
                    }
                }
            }
        },
        supportingContent = {
            val patchCount = bundle.patches.size
            val version = bundle.version?.takeIf { it.isNotBlank() }
            val releasedAt = bundle.releasedAt?.relativeTime(LocalContext.current)
            val versionLabel = version?.let {
                if (readOnly && releasedAt != null) "v$it · $releasedAt" else it
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = buildList {
                        versionLabel?.let(::add)
                        add(pluralStringResource(R.plurals.patch_count, patchCount, patchCount))
                    }.joinToString("  ·  "),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                loadIssue?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        trailingContent = {
            if (sourceEditMode) {
                TooltipIconButton(
                    onClick = onDeleteClick,
                    enabled = bundle.uid != 0,
                    tooltip = stringResource(R.string.delete)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.delete)
                    )
                }
            } else {
                TooltipIconButton(
                    onClick = onExpandToggle,
                    tooltip = stringResource(
                        if (expanded) R.string.collapse_content else R.string.expand_content
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = stringResource(
                            if (expanded) R.string.collapse_content else R.string.expand_content
                        ),
                        modifier = Modifier.rotate(arrowRotation)
                    )
                }
            }
        },
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    )
}
