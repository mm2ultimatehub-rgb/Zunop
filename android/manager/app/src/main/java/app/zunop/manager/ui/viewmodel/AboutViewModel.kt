package app.zunop.manager.ui.viewmodel

import androidx.lifecycle.ViewModel
import app.zunop.manager.domain.manager.PreferencesManager

class AboutViewModel(
    prefs: PreferencesManager,
) : ViewModel() {
    val showDeveloperSettings = prefs.showDeveloperSettings

    companion object {
        const val DEVELOPER_OPTIONS_TAPS = 5
    }
}
