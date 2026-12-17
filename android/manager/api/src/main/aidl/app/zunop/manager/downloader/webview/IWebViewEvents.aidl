// IWebViewEvents.aidl
package app.zunop.manager.downloader.webview;

import app.zunop.manager.downloader.webview.IWebView;

@JavaPassthrough(annotation="@app.zunop.manager.downloader.DownloaderHostApi")
oneway interface IWebViewEvents {
    void ready(IWebView iface);
    void pageLoad(String url);
    void download(String url, String mimetype, String userAgent);
}