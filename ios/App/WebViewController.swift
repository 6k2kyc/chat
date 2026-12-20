import UIKit
import WebKit

/// 앱 번들 안의 www 폴더를 app://localhost/ 주소로 내보냅니다. 인터넷 연결 없이 동작합니다.
final class LocalSchemeHandler: NSObject, WKURLSchemeHandler {
    private let root: URL

    init(root: URL) {
        self.root = root.standardizedFileURL
    }

    func webView(_ webView: WKWebView, start urlSchemeTask: WKURLSchemeTask) {
        guard let url = urlSchemeTask.request.url else {
            urlSchemeTask.didFailWithError(URLError(.badURL))
            return
        }
        var path = url.path
        if path.isEmpty || path == "/" { path = "/index.html" }
        let file = root.appendingPathComponent(String(path.dropFirst())).standardizedFileURL
        guard file.path.hasPrefix(root.path), let data = try? Data(contentsOf: file) else {
            urlSchemeTask.didFailWithError(URLError(.fileDoesNotExist))
            return
        }
        let mime: String
        switch file.pathExtension.lowercased() {
        case "html": mime = "text/html; charset=utf-8"
        case "png": mime = "image/png"
        case "js": mime = "text/javascript; charset=utf-8"
        case "css": mime = "text/css; charset=utf-8"
        case "json": mime = "application/json"
        default: mime = "application/octet-stream"
        }
        let headers = [
            "Content-Type": mime,
            "Content-Length": String(data.count),
            "Cache-Control": "no-cache"
        ]
        if let response = HTTPURLResponse(url: url, statusCode: 200, httpVersion: "HTTP/1.1", headerFields: headers) {
            urlSchemeTask.didReceive(response)
        }
        urlSchemeTask.didReceive(data)
        urlSchemeTask.didFinish()
    }

    func webView(_ webView: WKWebView, stop urlSchemeTask: WKURLSchemeTask) {}
}

/// 문제풀이 화면. 애플펜슬 옆면 더블탭과 Pencil Pro 스퀴즈를 받아 펜 ↔ 지우개를 바꿉니다.
final class WebViewController: UIViewController, UIPencilInteractionDelegate, WKNavigationDelegate {
    private var webView: WKWebView!
    private var lastToggle = Date.distantPast

    override func loadView() {
        let config = WKWebViewConfiguration()
        let root = Bundle.main.bundleURL.appendingPathComponent("www", isDirectory: true)
        config.setURLSchemeHandler(LocalSchemeHandler(root: root), forURLScheme: "app")
        config.websiteDataStore = WKWebsiteDataStore.default()
        let marker = WKUserScript(source: "window.__NATIVE = 'ios';",
                                  injectionTime: .atDocumentStart,
                                  forMainFrameOnly: true)
        config.userContentController.addUserScript(marker)

        let web = WKWebView(frame: .zero, configuration: config)
        web.isOpaque = true
        web.backgroundColor = UIColor(red: 12 / 255, green: 90 / 255, blue: 64 / 255, alpha: 1)
        web.scrollView.backgroundColor = web.backgroundColor
        web.scrollView.isScrollEnabled = false
        web.scrollView.bounces = false
        web.scrollView.contentInsetAdjustmentBehavior = .never
        web.allowsLinkPreview = false
        web.allowsBackForwardNavigationGestures = false
        web.navigationDelegate = self

        let pencil = UIPencilInteraction()
        pencil.delegate = self
        web.addInteraction(pencil)

        webView = web
        view = web
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        if let url = URL(string: "app://localhost/index.html") {
            webView.load(URLRequest(url: url))
        }
        NotificationCenter.default.addObserver(self, selector: #selector(saveInk),
                                               name: UIApplication.willResignActiveNotification, object: nil)
    }

    override var preferredStatusBarStyle: UIStatusBarStyle { .lightContent }

    @objc private func saveInk() {
        webView.evaluateJavaScript("window.__save && window.__save()", completionHandler: nil)
    }

    private func toggleEraser() {
        // 같은 동작이 두 경로로 동시에 들어오는 경우를 막습니다.
        guard Date().timeIntervalSince(lastToggle) > 0.25 else { return }
        lastToggle = Date()
        webView.evaluateJavaScript("window.__pencilTap && window.__pencilTap()", completionHandler: nil)
    }

    // MARK: - Apple Pencil

    /// iPadOS 12.1 ~ 17.4 (2세대 펜슬 더블탭)
    func pencilInteractionDidTap(_ interaction: UIPencilInteraction) {
        if UIPencilInteraction.preferredTapAction == .ignore { return }
        toggleEraser()
    }

    /// iPadOS 17.5 이상 (2세대·Pro 더블탭)
    @available(iOS 17.5, *)
    func pencilInteraction(_ interaction: UIPencilInteraction, didReceiveTap tap: UIPencilInteraction.Tap) {
        if UIPencilInteraction.preferredTapAction == .ignore { return }
        toggleEraser()
    }

    /// iPadOS 17.5 이상 (Apple Pencil Pro 스퀴즈)
    @available(iOS 17.5, *)
    func pencilInteraction(_ interaction: UIPencilInteraction, didReceiveSqueeze squeeze: UIPencilInteraction.Squeeze) {
        guard squeeze.phase == .ended else { return }
        if UIPencilInteraction.preferredSqueezeAction == .ignore { return }
        toggleEraser()
    }

    // MARK: - Navigation

    func webView(_ webView: WKWebView, decidePolicyFor navigationAction: WKNavigationAction,
                 decisionHandler: @escaping (WKNavigationActionPolicy) -> Void) {
        guard let url = navigationAction.request.url else { decisionHandler(.cancel); return }
        if url.scheme == "app" || url.scheme == "about" {
            decisionHandler(.allow)
            return
        }
        if navigationAction.navigationType == .linkActivated {
            UIApplication.shared.open(url)
            decisionHandler(.cancel)
            return
        }
        decisionHandler(.allow)
    }

    func webViewWebContentProcessDidTerminate(_ webView: WKWebView) {
        webView.reload()
    }
}
