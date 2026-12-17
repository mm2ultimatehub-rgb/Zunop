package app.zunop.manager.ui.component.patches

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import app.zunop.manager.R
import app.zunop.manager.ui.component.SafeguardDialog

@Composable
fun UniversalPatchWarningDialog(
    onDismiss: () -> Unit
) {
    SafeguardDialog(
        onDismiss = onDismiss,
        title = R.string.warning,
        body = stringResource(R.string.universal_patch_warning_description),
    )
}