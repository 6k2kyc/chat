package com.gojaengi.review;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 고쟁이 공수1 복습 — 앱 안에 들어 있는 문제·해설 화면(assets/www)을 WebView로 띄웁니다.
 * S펜 옆 버튼을 누르고 있는지는 여기서 직접 읽어 화면(JavaScript)에 알려 줍니다.
 */
public class MainActivity extends Activity {

    /** 앱 내부 전용 주소. 실제 인터넷으로 나가지 않고 assets/www 에서 바로 읽습니다. */
    private static final String HOST = "app.gojaengi.local";

    /** S펜 버튼(또는 지우개 끝)이 눌려 있는지. 터치 처리 스레드와 JavaScript 스레드가 함께 읽습니다. */
    static volatile boolean penButton = false;

    private WebView web;

    /** JavaScript 에서 window.SPen.pressed() 로 호출합니다. */
    public static final class SPenBridge {
        @JavascriptInterface
        public boolean pressed() {
            return penButton;
        }
    }

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        int brand = Color.rgb(12, 90, 64);

        web = new WebView(this);
        web.setBackgroundColor(brand);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.setVerticalScrollBarEnabled(false);
        web.setHorizontalScrollBarEnabled(false);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setTextZoom(100);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setMediaPlaybackRequiresUserGesture(true);

        web.addJavascriptInterface(new SPenBridge(), "SPen");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                if (!HOST.equals(u.getHost())) return null;
                String path = u.getPath();
                if (path == null || path.isEmpty() || "/".equals(path)) path = "/index.html";
                if (path.contains("..")) return notFound();
                try {
                    InputStream in = getAssets().open("www" + path);
                    String mime = mimeOf(path);
                    WebResourceResponse r = new WebResourceResponse(mime, mime.startsWith("text") ? "utf-8" : null, in);
                    Map<String, String> h = new HashMap<>();
                    h.put("Cache-Control", "no-cache");
                    r.setResponseHeaders(h);
                    return r;
                } catch (IOException e) {
                    return notFound();
                }
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                if (HOST.equals(u.getHost())) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, u));
                } catch (Exception ignored) {
                }
                return true;
            }
        });

        setContentView(web);
        if (savedInstanceState != null) web.restoreState(savedInstanceState);
        else web.loadUrl("https://" + HOST + "/index.html");
    }

    private static WebResourceResponse notFound() {
        return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", null, null);
    }

    private static String mimeOf(String path) {
        String p = path.toLowerCase();
        if (p.endsWith(".html")) return "text/html";
        if (p.endsWith(".png")) return "image/png";
        if (p.endsWith(".js")) return "text/javascript";
        if (p.endsWith(".css")) return "text/css";
        if (p.endsWith(".json")) return "application/json";
        return "application/octet-stream";
    }

    /** 펜(스타일러스)에서 온 이벤트라면 옆 버튼 상태를 기록합니다. 손가락 터치는 건드리지 않습니다. */
    private static void track(MotionEvent ev) {
        boolean stylus = false;
        boolean pressed = false;
        for (int i = 0; i < ev.getPointerCount(); i++) {
            int t = ev.getToolType(i);
            if (t == MotionEvent.TOOL_TYPE_STYLUS) stylus = true;
            if (t == MotionEvent.TOOL_TYPE_ERASER) { stylus = true; pressed = true; }
        }
        if (!stylus) return;
        int b = ev.getButtonState();
        int mask = MotionEvent.BUTTON_STYLUS_PRIMARY | MotionEvent.BUTTON_STYLUS_SECONDARY
                | MotionEvent.BUTTON_SECONDARY | MotionEvent.BUTTON_TERTIARY;
        if ((b & mask) != 0) pressed = true;
        int a = ev.getActionMasked();
        if (a == MotionEvent.ACTION_HOVER_EXIT) pressed = false;
        penButton = pressed;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        track(ev);
        return super.dispatchTouchEvent(ev);
    }

    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent ev) {
        track(ev);
        return super.dispatchGenericMotionEvent(ev);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        web.evaluateJavascript("(window.__back && window.__back()) ? 1 : 0", v -> {
            if (!"1".equals(v)) finish();
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        web.saveState(outState);
    }

    @Override
    protected void onPause() {
        web.evaluateJavascript("window.__save && window.__save()", null);
        web.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
    }
}
