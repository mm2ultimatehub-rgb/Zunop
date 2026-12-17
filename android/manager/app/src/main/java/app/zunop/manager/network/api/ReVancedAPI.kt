package app.zunop.manager.network.api

import android.util.Log
import app.zunop.manager.domain.manager.PreferencesManager
import app.zunop.manager.domain.manager.base.Preference
import app.zunop.manager.network.dto.ReVancedAnnouncement
import app.zunop.manager.network.dto.ReVancedAsset
import app.zunop.manager.network.dto.ReVancedAssetHistory
import app.zunop.manager.network.dto.ReVancedBranding
import app.zunop.manager.network.dto.ReVancedContact
import app.zunop.manager.network.dto.ReVancedDonation
import app.zunop.manager.network.dto.ReVancedGitRepository
import app.zunop.manager.network.dto.ReVancedInfo
import app.zunop.manager.network.dto.ReVancedSocial
import app.zunop.manager.network.service.HttpService
import app.zunop.manager.network.utils.APIResponse
import app.zunop.manager.network.utils.transform
import io.ktor.client.request.headers
import io.ktor.client.request.url
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
private data class ZunopGitHubRelease(
    @SerialName("tag_name")
    val tagName: String,
    @SerialName("published_at")
    val publishedAt: String? = null,
    @SerialName("created_at")
    val createdAt: String,
    val body: String? = null,
    val prerelease: Boolean = false,
    val draft: Boolean = false,
    val assets: List<ZunopGitHubReleaseAsset> = emptyList(),
) {
    fun hasApk() = assets.any { it.name.endsWith(".apk", ignoreCase = true) }

    fun toZunopAsset(): ReVancedAsset {
        val apk = assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }
            ?: error("This Zunop release does not contain an APK asset.")
        val releaseDate = publishedAt ?: createdAt
        val signature = assets.firstOrNull {
            it.name.endsWith(".apk.sig", ignoreCase = true) ||
                it.name.endsWith(".apk.asc", ignoreCase = true)
        }?.browserDownloadUrl

        return ReVancedAsset(
            downloadUrl = apk.browserDownloadUrl,
            createdAt = Instant.parse(releaseDate).toLocalDateTime(TimeZone.UTC),
            signatureDownloadUrl = signature,
            description = body.orEmpty(),
            version = tagName.removePrefix("v"),
        )
    }
}

@Serializable
private data class ZunopGitHubReleaseAsset(
    val name: String,
    @SerialName("browser_download_url")
    val browserDownloadUrl: String,
)

class ReVancedAPI(
    private val client: HttpService,
    private val prefs: PreferencesManager
) {
    private suspend fun apiUrl() = prefs.api.get()
    private val defaultApiVersion = "v5"

    private suspend inline fun <reified T> request(api: String, apiVersion: String, route: String): APIResponse<T> =
        withContext(Dispatchers.IO) {
            val fullUrl = "$api/$apiVersion/$route"
            try {
                Log.d("API", "Requesting: $fullUrl")
                client.request {
                    url(fullUrl)
                }
            } catch (e: Exception) {
                Log.e("API", "Failed request: $fullUrl", e)
                throw e
            }
        }

    private suspend inline fun <reified T> request(route: String, apiVersion: String = defaultApiVersion) =
        request<T>(apiUrl(), apiVersion, route)

    private suspend fun requestZunopReleases(): APIResponse<List<ZunopGitHubRelease>> =
        withContext(Dispatchers.IO) {
            client.request<List<ZunopGitHubRelease>> {
                url(ZUNOP_RELEASES_URL)
                headers {
                    append("Accept", "application/vnd.github+json")
                    append("X-GitHub-Api-Version", "2022-11-28")
                    append("User-Agent", "Zunop-Android")
                }
            }
        }

    suspend fun getAnnouncements() = request<List<ReVancedAnnouncement>>("announcements")

    // Manager self-updates are served by Zunop GitHub Releases, not by the upstream
    // ReVanced Manager release channel.
    suspend fun getLatestAppInfo(): APIResponse<ReVancedAsset> {
        val preferPrerelease = prefs.useManagerPrereleases.get()
        return requestZunopReleases().transform { releases ->
            val candidates = releases.filterNot(ZunopGitHubRelease::draft)
            val release = candidates.firstOrNull {
                it.prerelease == preferPrerelease && it.hasApk()
            } ?: candidates.firstOrNull(ZunopGitHubRelease::hasApk)
                ?: error("No Zunop APK release is available yet.")
            release.toZunopAsset()
        }
    }

    suspend fun getAppHistory(): APIResponse<List<ReVancedAssetHistory>> =
        requestZunopReleases().transform { releases ->
            releases.filterNot(ZunopGitHubRelease::draft).map { release ->
                val releaseDate = release.publishedAt ?: release.createdAt
                ReVancedAssetHistory(
                    version = release.tagName.removePrefix("v"),
                    createdAt = Instant.parse(releaseDate).toLocalDateTime(TimeZone.UTC),
                    description = release.body.orEmpty(),
                )
            }
        }

    suspend fun getPatchesUpdate() =
        request<ReVancedAsset>("patches\${prefs.usePatchesPrereleases.prereleaseString()}")

    suspend fun getPatchesHistory(apiUrl: String, prerelease: Boolean) =
        request<List<ReVancedAssetHistory>>(apiUrl, defaultApiVersion, "patches/history\${prerelease.prereleaseString()}")

    suspend fun getDownloaderUpdate() =
        request<ReVancedAsset>("manager/downloaders\${prefs.useDownloaderPrerelease.prereleaseString()}")

    suspend fun getContributors() = request<List<ReVancedGitRepository>>("contributors")

    // Application About data is local Zunop metadata rather than upstream brand data.
    suspend fun getInfo(): APIResponse<ReVancedInfo> = APIResponse.Success(
        ReVancedInfo(
            name = "Zunop",
            about = "An independent Android patching workspace built on open-source upstream components.",
            keys = "",
            branding = ReVancedBranding(logo = ""),
            status = "independent",
            contact = ReVancedContact(email = ""),
            socials = listOf(
                ReVancedSocial(
                    name = "GitHub",
                    url = "https://github.com/mm2ultimatehub-rgb/Zunop",
                    preferred = true,
                )
            ),
            donations = ReVancedDonation(wallets = emptyList(), links = emptyList()),
        )
    )

    private companion object {
        const val ZUNOP_RELEASES_URL = "https://api.github.com/repos/mm2ultimatehub-rgb/Zunop/releases?per_page=100"

        suspend fun Preference<Boolean>.prereleaseString() = if (get()) "/prerelease" else ""
        fun Boolean.prereleaseString() = if (this) "/prerelease" else ""
    }
}
