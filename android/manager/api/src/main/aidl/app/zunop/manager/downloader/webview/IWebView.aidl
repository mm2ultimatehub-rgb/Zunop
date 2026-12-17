// IWebView.aidl
package app.zunop.manager.downloader.webview;

@JavaPassthrough(annotation="@app.zunop.manager.downloader.DownloaderHostApi")
oneway interface IWebView {
    void load(String url);
    void finish();
}