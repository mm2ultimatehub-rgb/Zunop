@file:Suppress("Unused")

package app.zunop.manager.downloaders.apkmirror

import android.net.Uri
import app.zunop.manager.downloader.DownloadUrl
import app.zunop.manager.downloader.Downloader
import app.zunop.manager.downloader.download
import app.zunop.manager.downloader.webview.runWebView
import app.zunop.manager.downloaders.R
import app.zunop.manager.downloaders.shared.Merger
import java.net.URI
import java.nio.file.Files
import java.util.UUID
import java.util.zip.ZipFile
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively
import kotlin.io.path.outputStream

@OptIn(ExperimentalPathApi::class)
val ApkMirrorDownloader = Downloader(R.string.apkmirror) {
    get { packageName, version ->
        runWebView("APKMirror") {
            download { url, _, userAgent ->
                finish(
                    DownloadUrl(
                        url,
                        mapOf("User-Agent" to userAgent)
                    )
                )
            }

            Uri.Builder()
                .scheme("https")
                .authority("www.apkmirror.com")
                .appendQueryParameter("post_type", "app_release")
                .appendQueryParameter("searchtype", "apk")
                .appendQueryParameter("s", version?.let { "$packageName $it" } ?: packageName)
                .appendQueryParameter("bundles[]", "apk_files")
                .toString()
        } to version
    }

    download { downloadUrl, outputStream ->
        val workingDir = Files.createTempDirectory("zunop_apkmirror")
        try {
            if (URI(downloadUrl.url).path.substringAfterLast('/').endsWith(".apk", ignoreCase = true)) {
                val (inputStream, size) = downloadUrl.toDownloadResult()
                inputStream.use {
                    if (size != null) reportSize(size)
                    it.copyTo(outputStream)
                }
            } else {
                val downloadedFile = workingDir.resolve(UUID.randomUUID().toString()).also {
                    it.outputStream().use { output ->
                        downloadUrl.toDownloadResult().first.copyTo(output)
                    }
                }
                val bundleWorkingDir = workingDir.resolve("bundle").also {
                    Files.createDirectories(it)
                }

                ZipFile(downloadedFile.toString()).use { zip ->
                    val extractionRoot = bundleWorkingDir.toAbsolutePath().normalize()
                    zip.entries().asSequence().forEach { entry ->
                        val outputFile = extractionRoot.resolve(entry.name).normalize()
                        require(outputFile.startsWith(extractionRoot)) {
                            "The downloaded bundle contains an unsafe file path."
                        }

                        if (entry.isDirectory) {
                            Files.createDirectories(outputFile)
                        } else {
                            Files.createDirectories(outputFile.parent)
                            zip.getInputStream(entry).use { input ->
                                Files.copy(input, outputFile)
                            }
                        }
                    }
                }

                Merger.merge(bundleWorkingDir).writeApk(outputStream)
            }
        } finally {
            workingDir.toFile().deleteRecursively()
        }
    }
}
