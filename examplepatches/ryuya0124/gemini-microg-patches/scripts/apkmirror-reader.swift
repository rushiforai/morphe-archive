// Read public version tables in an isolated WebKit session on macOS.
import AppKit
import WebKit

let app = NSApplication.shared
app.setActivationPolicy(.prohibited)

func allowed(_ url: URL) -> Bool {
    url.scheme == "https" && url.host == "www.apkmirror.com" &&
        url.user == nil && url.password == nil && url.port == nil &&
        url.query == nil && url.fragment == nil &&
        url.path.range(of: #"^/apk/google-inc/(google-search|google-gemini)(/(google-app|google-gemini)-[0-9-]+(-release)?-release)?/?$"#, options: .regularExpression) != nil
}

final class Reader: NSObject, WKNavigationDelegate {
    let web: WKWebView
    override init() {
        let config = WKWebViewConfiguration()
        config.websiteDataStore = .nonPersistent()
        config.defaultWebpagePreferences.allowsContentJavaScript = false
        web = WKWebView(frame: NSRect(x: 0, y: 0, width: 1024, height: 768), configuration: config)
        super.init()
        web.navigationDelegate = self
    }

    func webView(_ view: WKWebView, decidePolicyFor action: WKNavigationAction,
                 decisionHandler: @escaping (WKNavigationActionPolicy) -> Void) {
        decisionHandler(action.targetFrame?.isMainFrame == true &&
                        action.request.url.map(allowed) == true ? .allow : .cancel)
    }

    func webView(_ view: WKWebView, didFinish navigation: WKNavigation!) {
        guard let url = view.url, allowed(url) else { exit(2) }
        view.evaluateJavaScript("document.documentElement.outerHTML") { value, _ in
            guard let html = value as? String else { exit(3) }
            print(html)
            exit(0)
        }
    }

    func webView(_ view: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: Error) {
        exit(4)
    }
}

guard CommandLine.arguments.count == 2, let url = URL(string: CommandLine.arguments[1]), allowed(url) else { exit(1) }
let reader = Reader()
reader.web.load(URLRequest(url: url, cachePolicy: .reloadIgnoringLocalCacheData, timeoutInterval: 18))
DispatchQueue.main.asyncAfter(deadline: .now() + 24) { exit(5) }
app.run()
