package app.zunop.manager.ui.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import app.zunop.manager.R
import app.zunop.manager.data.platform.NetworkInfo
import app.zunop.manager.domain.manager.PreferencesManager
import app.zunop.manager.domain.repository.ManagerUpdateRepository
import app.zunop.manager.util.toast
import app.zunop.manager.util.uiSafe

class UpdatesSettingsViewModel(
    prefs: PreferencesManager,
    private val app: Application,
    private val managerUpdateRepository: ManagerUpdateRepository,
    private val network: NetworkInfo,
) : ViewModel() {
    val managerAutoUpdates = prefs.managerAutoUpdates
    val showManagerUpdateDialogOnLaunch = prefs.showManagerUpdateDialogOnLaunch
    val useManagerPrereleases = prefs.useManagerPrereleases
    val managerVersion = managerUpdateRepository.version
    val updateReleasedAt = managerUpdateRepository.releasedAt
    val hasUpdate = managerUpdateRepository.hasUpdate

    suspend fun checkUpdates(showToast: Boolean = true): Boolean {
        var hasUpdate = false

        uiSafe(app, R.string.failed_to_check_updates, "Failed to check for updates") {
            if (managerUpdateRepository.getUpdateOrNull(true) != null) {
                hasUpdate = true
            } else if (showToast) {
                app.toast(app.getString(R.string.no_update_available))
            }
        }

        return hasUpdate
    }

    fun clearAvailableManagerUpdate() {
        managerUpdateRepository.clearState()
    }
}