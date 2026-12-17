package app.zunop.manager.network.downloader

import android.os.Parcelable
import app.zunop.manager.downloader.Downloader
import app.zunop.manager.downloader.Scope

class LoadedDownloader(
    val packageName: String,
    val className: String,
    val name: String,
    val scopeImpl: Scope,
    val impl: Downloader<Parcelable>
)