package app.voidhack.extension.applemusic.canvas;

import android.app.Activity;
import android.app.Dialog;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.net.Uri;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.util.function.Consumer;
import org.json.JSONObject;

/** Lấy access token từ chính trình phát web của Spotify, bằng phiên đăng nhập của người dùng. */
final class SpotifyToken {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static String token;
    private static long expiresAt;
    private static WebView web;
    private static long loadingSince;
    private static final List<Consumer<String>> waiting = new ArrayList<>();
    private static android.content.Context app;

    private static SharedPreferences saved() {
        return app.getSharedPreferences("voidhack_canvas_token", android.content.Context.MODE_PRIVATE);
    }

    private static final String HOOK = "(function(){if(window.__cv)return;window.__cv=1;"
        + "var f=window.fetch;window.fetch=function(i,n){var u=String(i&&i.url||i);"
        + "return f.apply(this,arguments).then(function(r){if(u.indexOf('clienttoken')>=0)r.clone().json().then(function(j){"
        + "CanvasBridge.onClientToken(j.granted_token.token)});if(u.indexOf('/api/token')>=0)"
        + "r.clone().text().then(function(t){CanvasBridge.onToken(t)});return r;});};})()";

    static void clear() {
        token = null;
        expiresAt = 0;
        SpotifyCanvasClient.clientToken = null;
        if (app != null) saved().edit().clear().apply();
        loadingSince = 0;
        waiting.clear();
        if (web != null) web.destroy();
        web = null;
    }

    /**
     * Đăng nhập bằng cookie sp_dc dán tay: đặt cookie rồi để trình phát web của Spotify tự đổi ra
     * access token. Gọi trên main thread; result nhận false nếu cookie sai hoặc hết hạn.
     */
    static void loginWithCookie(Activity a, String spDc, Consumer<Boolean> result) {
        app = a.getApplicationContext();
        clear();
        CookieManager jar = CookieManager.getInstance();
        jar.setAcceptCookie(true);
        jar.setCookie("https://open.spotify.com",
            "sp_dc=" + spDc + "; Domain=.spotify.com; Path=/; Secure; HttpOnly; Max-Age=31536000");
        jar.flush();
        boolean[] finished = {false};
        get(a, false, t -> {
            if (finished[0]) return;
            finished[0] = true;
            result.accept(true);
        });
        MAIN.postDelayed(() -> {
            if (finished[0]) return;
            finished[0] = true;
            clear();
            jar.setCookie("https://open.spotify.com", "sp_dc=; Max-Age=0; Domain=.spotify.com; Path=/; Secure");
            jar.flush();
            result.accept(false);
        }, 25_000);
    }

    private static final String[] LOGIN_HOSTS = {
            "spotify.com", "scdn.co", "google.com", "gstatic.com", "facebook.com", "apple.com", "recaptcha.net"};

    static String browserUserAgent(String original) {
        return original.replace("; wv", "").replaceAll("Version/[\\d.]+ ", "");
    }

    private static boolean isLoginUrl(Uri uri) {
        String host = uri.getHost();
        if (!"https".equals(uri.getScheme()) || host == null) return false;
        for (String allowed : LOGIN_HOSTS) {
            if (host.equals(allowed) || host.endsWith("." + allowed)) return true;
        }
        return false;
    }

    /** Gọi trên main thread. interactive = true sẽ mở hộp thoại đăng nhập. */
    static void get(Activity a, boolean interactive, Consumer<String> done) {
        app = a.getApplicationContext();
        // Dùng lại token đã lưu để khỏi phải mở trang Spotify mỗi lần khởi động app.
        if (token == null) {
            token = saved().getString("token", null);
            expiresAt = saved().getLong("expires", 0);
            SpotifyCanvasClient.clientToken = saved().getString("client", null);
        }
        if (!interactive && token != null && System.currentTimeMillis() < expiresAt - 60_000) {
            done.accept(token);
            return;
        }
        waiting.add(done);
        if (!interactive && web != null && System.currentTimeMillis() - loadingSince < 20_000) return;
        loadingSince = System.currentTimeMillis();
        if (web != null) web.destroy();
        web = new WebView(a);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        // Bỏ dấu hiệu WebView để trang đăng nhập Spotify coi như Chrome trên điện thoại.
        web.getSettings().setUserAgentString(browserUserAgent(web.getSettings().getUserAgentString()));
        Dialog dialog = interactive ? new Dialog(a, android.R.style.Theme_DeviceDefault_NoActionBar) : null;
        web.addJavascriptInterface(new Object() {
            @JavascriptInterface public void onClientToken(String value) {
                SpotifyCanvasClient.clientToken = value;
                saved().edit().putString("client", value).apply();
            }

            @JavascriptInterface public void onToken(String body) {
                try {
                    JSONObject o = new JSONObject(body);
                    boolean anonymous = o.optBoolean("isAnonymous", true);
                    CanvasSettings.preferences(app).edit().putBoolean("logged_in", !anonymous).apply();
                    if (anonymous) return;
                    String t = o.getString("accessToken");
                    long exp = o.getLong("accessTokenExpirationTimestampMs");
                    MAIN.post(() -> {
                        token = t;
                        expiresAt = exp;
                        saved().edit().putString("token", t).putLong("expires", exp).apply();
                        loadingSince = 0;
                        if (dialog != null) dialog.dismiss();
                        List<Consumer<String>> ready = new ArrayList<>(waiting);
                        waiting.clear();
                        for (Consumer<String> next : ready) next.accept(t);
                    });
                } catch (Exception ignored) {}
            }
        }, "CanvasBridge");
        web.setWebViewClient(new WebViewClient() {
            @Override public void onPageStarted(WebView v, String url, Bitmap icon) {
                if (url.startsWith("https://open.spotify.com")) v.evaluateJavascript(HOOK, null);
            }

            // Chỉ cho đi tới Spotify và các trang đăng nhập liên kết.
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest request) {
                return request.isForMainFrame() && !isLoginUrl(request.getUrl());
            }
        });
        if (dialog != null) {
            dialog.setContentView(web);
            dialog.show();
            web.loadUrl("https://accounts.spotify.com/login?continue=https%3A%2F%2Fopen.spotify.com%2F");
        } else web.loadUrl("https://open.spotify.com/");
    }
}
