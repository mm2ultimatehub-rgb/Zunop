package app.zunop.manager.ui.screen.settings.update

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.paging.compose.collectAsLazyPagingItems
import app.zunop.manager.domain.repository.ChangelogSource
import app.zunop.manager.ui.component.AppTopBar
import app.zunop.manager.ui.component.ChangelogList
import app.zunop.manager.ui.viewmodel.ChangelogsViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangelogsSettingsScreen(
    source: ChangelogSource,
    onBackClick: () -> Unit,
    vm: ChangelogsViewModel = koinViewModel { parametersOf(source) }
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    val changelogs = vm.changelogs.collectAsLazyPagingItems()

    Scaffold(
        topBar = {
            AppTopBar(
                title = {},
                scrollBehavior = scrollBehavior,
                onBackClick = onBackClick
            )
        },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    ) { paddingValues ->
        ChangelogList(changelogs = changelogs, modifier = Modifier.padding(paddingValues))
    }
}