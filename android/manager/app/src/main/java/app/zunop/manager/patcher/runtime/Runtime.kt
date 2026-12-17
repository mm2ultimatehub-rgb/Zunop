package app.zunop.manager.patcher.runtime

import android.content.Context
import app.zunop.manager.data.platform.Filesystem
import app.zunop.manager.domain.manager.PreferencesManager
import app.zunop.manager.domain.repository.PatchBundleRepository
import app.zunop.manager.patcher.ProgressEvent
import app.zunop.manager.patcher.aapt.Aapt
import app.zunop.manager.patcher.logger.Logger
import app.zunop.manager.util.Options
import app.zunop.manager.util.PatchSelection
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.io.FileNotFoundException

sealed class Runtime(context: Context) : KoinComponent {
    private val fs: Filesystem by inject()
    private val patchBundlesRepo: PatchBundleRepository by inject()
    protected val prefs: PreferencesManager by inject()

    protected val cacheDir: String = fs.tempDir.absolutePath
    protected val aaptPath = Aapt.binary(context)?.absolutePath
        ?: throw FileNotFoundException("Could not resolve aapt.")
    protected val frameworkPath: String =
        context.cacheDir.resolve("framework").also { it.mkdirs() }.absolutePath

    protected suspend fun bundles() = patchBundlesRepo.bundles.first()

    abstract suspend fun execute(
        inputFile: String,
        outputFile: String,
        packageName: String,
        selectedPatches: PatchSelection,
        options: Options,
        logger: Logger,
        onEvent: (ProgressEvent) -> Unit,
    )
}