package app.showshin.extension.chesscom.gamereview;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.ServiceWorkerClient;
import android.webkit.ServiceWorkerController;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.window.OnBackInvokedDispatcher;

import androidx.annotation.RequiresApi;

import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.showshin.extension.chesscom.UiKit;
import app.showshin.extension.chesscom.Utils;
import app.showshin.extension.chesscom.settings.Strings;
import app.showshin.extension.chesscom.theme.Accent;

/**
 * Full-screen in-app Game Review powered by ChessBird (https://www.chessbird.online/):
 * strips web chrome, ads, trackers, and popups; auto-loads the PGN and starts Stockfish 18 WASM
 * review directly into the review/board UI; flips the board automatically when the signed-in user
 * played Black; patches ChessBird's resetAllActionChipsState() bug so exploring a what-if move
 * after clicking "Best" doesn't reset the board; wires ChessBird's own back arrow to close cleanly.
 * shortcut: relies on ChessBird's DOM IDs (#pgn-input, #load-btn, #start-review-btn, #btn-flip,
 * #btn-report-back, #btn-mobile-analysis-back); update if ChessBird renames those elements.
 */
public final class ChessBirdActivity extends Activity {
    private static final String EXTRA_PGN = "morphe_pgn";
    private static final String HOME_URL = "https://www.chessbird.online/";
    private static final String CHESS_SESSION_PREFS = "com.chess.app.session_preferences";
    private static final String CHESS_PREF_USERNAME = "pref_username";
    private static final Pattern PGN_WHITE = Pattern.compile("\\[White\\s+\"([^\"]+)\"\\]", Pattern.CASE_INSENSITIVE);
    private static final Pattern PGN_BLACK = Pattern.compile("\\[Black\\s+\"([^\"]+)\"\\]", Pattern.CASE_INSENSITIVE);

    private static final String BUGGY_RESET_BEST =
        "if (wasBestActive && (!bestLineState || !bestLineState.isPVNavigating)) {";
    private static final String FIXED_RESET_BEST =
        "if (wasBestActive && (!bestLineState || !bestLineState.isPVNavigating) "
            + "&& !(typeof explorationState !== 'undefined' && explorationState && explorationState.active)) {";

    private static final Object SCRIPT_CACHE_LOCK = new Object();
    private static final long SCRIPT_CACHE_TTL_MS = 7L * 24 * 60 * 60 * 1000;
    private static String cachedScriptUrl;
    private static byte[] cachedScriptBytes;

    private static final String HIDE_CLUTTER_CSS =
        "#telegram-popup-modal,#home-tg-dock,#home-supporters-card,#btn-buy-coffee,"
            + "#btn-report-explore,#btn-mobile-home,#btn-download-app,#hero-install-btn,"
            + ".adsbygoogle,ins.adsbygoogle{display:none!important;visibility:hidden!important;}";

    static void open(Context context, String pgn) {
        Utils.startScreen(context, new Intent(context, ChessBirdActivity.class).putExtra(EXTRA_PGN, pgn));
    }

    /** Removes ChessBird's old service worker once so its script.js request can be intercepted. */
    private static final String SW_CLEANUP_JS =
        "(function(){var done=false;function report(had){if(done)return;done=true;"
            + "try{if(window.__ssClip&&window.__ssClip.swCleaned)window.__ssClip.swCleaned(had?'1':'0');}catch(e){}}"
            + "setTimeout(function(){report(false);},2500);"
            + "try{if(!navigator.serviceWorker){report(false);return;}"
            + "navigator.serviceWorker.getRegistrations().then(function(rs){"
            + "if(!rs||!rs.length){report(false);return;}"
            + "Promise.all(rs.map(function(r){return r.unregister();})).then(function(){report(true);},function(){report(false);});"
            + "},function(){report(false);});}catch(e){report(false);}})();";

    private WebView web;
    private ProgressBar progress;
    private TextView status;
    private String preparedPgn;
    private boolean flipToBlack;
    private boolean serviceWorkerChecked;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String rawPgn = getIntent().getStringExtra(EXTRA_PGN);
        preparedPgn = rawPgn != null ? ChessigmaActivity.preparePgn(rawPgn) : null;
        flipToBlack = isUserBlack(this, preparedPgn);
        int bg = UiKit.bg();
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(bg);

        web = new WebView(this);
        web.setBackgroundColor(bg);
        web.setVisibility(View.INVISIBLE);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMediaPlaybackRequiresUserGesture(true);
        web.addJavascriptInterface(new Bridge(), "__ssClip");
        if (Build.VERSION.SDK_INT >= 24) installServiceWorkerPatch();
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (uri != null && isBlockedRequest(uri)) {
                    return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
                }
                WebResourceResponse patched = interceptSpecialRequest(request);
                if (patched != null) return patched;
                return super.shouldInterceptRequest(view, request);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String host = uri.getHost();
                if (host != null && (host.equals("chessbird.online") || host.endsWith(".chessbird.online"))) {
                    return false;
                }
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                } catch (Throwable ignored) {
                    // No browser for it.
                }
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (url != null && url.contains("chessbird.online")) {
                    if (!serviceWorkerChecked) {
                        serviceWorkerChecked = true;
                        view.evaluateJavascript(SW_CLEANUP_JS, null);
                        return;
                    }
                    injectAutoReview(view);
                } else {
                    revealWeb();
                }
            }

            @RequiresApi(26)
            @Override
            public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                view.destroy();
                web = null;
                finish();
                if (rawPgn != null) open(ChessBirdActivity.this, rawPgn);
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progress.setIndeterminate(false);
                progress.setProgress(newProgress);
                progress.setVisibility(newProgress >= 100 ? View.INVISIBLE : View.VISIBLE);
            }
        });
        root.addView(web, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT));

        status = new TextView(this);
        status.setText(Strings.t("Opening ChessBird…"));
        status.setTextColor(UiKit.MUTED);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        status.setGravity(Gravity.CENTER);
        root.addView(status, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT));

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setIndeterminate(true);
        progress.setProgressTintList(ColorStateList.valueOf(Accent.current() | 0xFF000000));
        progress.setIndeterminateTintList(ColorStateList.valueOf(Accent.current() | 0xFF000000));
        root.addView(progress, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(2), Gravity.TOP));

        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int top, bottom;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
                top = bars.top;
                bottom = bars.bottom;
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
            }
            root.setPadding(0, top, 0, bottom);
            return insets;
        });
        setContentView(root);
        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::back);
        }

        if (savedInstanceState != null) {
            web.restoreState(savedInstanceState);
            revealWeb();
            return;
        }
        if (preparedPgn == null) {
            status.setText(Strings.t("No game to review"));
            progress.setVisibility(View.INVISIBLE);
            return;
        }
        web.loadUrl(HOME_URL);
        // Safety fallback: reveal WebView if page structure changes and auto-start never signals ready.
        root.postDelayed(this::revealWeb, 8_000);
    }

    private void revealWeb() {
        if (isFinishing() || web == null) return;
        if (web.getVisibility() != View.VISIBLE) web.setVisibility(View.VISIBLE);
        if (status != null) status.setVisibility(View.GONE);
    }

    private void injectAutoReview(WebView view) {
        if (view == null || preparedPgn == null) return;
        view.evaluateJavascript(ChessigmaActivity.CLIPBOARD_SHIM_JS, null);
        view.evaluateJavascript(buildAutoReviewJs(preparedPgn, flipToBlack), null);
    }

    /** Returns true if the signed-in Chess.com user matches the PGN's [Black "..."] header. */
    static boolean isUserBlack(Context context, String pgn) {
        if (context == null || pgn == null || pgn.isEmpty()) return false;
        try {
            SharedPreferences sp = context.getSharedPreferences(CHESS_SESSION_PREFS, Context.MODE_PRIVATE);
            if (sp == null || sp.getBoolean("pref_is_guest", false)) return false;
            String username = sp.getString(CHESS_PREF_USERNAME, "");
            if (username == null) return false;
            username = username.trim();
            if (username.isEmpty()) return false;

            Matcher bm = PGN_BLACK.matcher(pgn);
            if (!bm.find()) return false;
            String black = bm.group(1).trim();
            if (!username.equalsIgnoreCase(black)) return false;

            Matcher wm = PGN_WHITE.matcher(pgn);
            if (wm.find() && username.equalsIgnoreCase(wm.group(1).trim())) {
                return false;
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** ChessBird's service worker fetches script.js outside WebViewClient; patch that path too. */
    @RequiresApi(24)
    private void installServiceWorkerPatch() {
        try {
            ServiceWorkerController.getInstance().setServiceWorkerClient(new ServiceWorkerClient() {
                @Override
                public WebResourceResponse shouldInterceptRequest(WebResourceRequest request) {
                    return request == null ? null : interceptSpecialRequest(request);
                }
            });
        } catch (Throwable ignored) {
            // Service worker interception is best-effort; WebViewClient still handles normal loads.
        }
    }

    /** Handles ChessBird's sw.js (disabled) and patched script.js, or null for every other request. */
    private WebResourceResponse interceptSpecialRequest(WebResourceRequest request) {
        if (request == null) return null;
        Uri uri = request.getUrl();
        if (uri == null || !"GET".equalsIgnoreCase(request.getMethod())) return null;
        String path = uri.getPath();
        if (path != null && path.endsWith("/sw.js") && isChessBirdHost(uri)) {
            Utils.log("ChessBird sw.js blocked");
            return new WebResourceResponse("application/javascript", "utf-8",
                new ByteArrayInputStream("/* service worker disabled */".getBytes(StandardCharsets.UTF_8)));
        }
        if (!isChessBirdScript(uri)) return null;
        return fetchAndPatchScript(uri.toString());
    }

    private static boolean isChessBirdHost(Uri uri) {
        String host = uri.getHost();
        if (host == null) return false;
        String h = host.toLowerCase(Locale.ROOT);
        return h.equals("chessbird.online") || h.endsWith(".chessbird.online");
    }

    private static boolean isChessBirdScript(Uri uri) {
        String path = uri.getPath();
        return path != null && path.endsWith("/script.js") && isChessBirdHost(uri);
    }

    /**
     * Fetches ChessBird's main script.js and guards resetAllActionChipsState() against resetting
     * the board while explorationState.active is true (fixes Best + what-if move resetting once).
     * Successful patches are cached in memory and app cache so a slow/failed fetch never loses
     * the patch on later reviews. Returns null on any error so WebView falls back to loading normally.
     */
    private WebResourceResponse fetchAndPatchScript(String urlStr) {
        byte[] cached = readCachedScript(urlStr);
        if (cached != null) {
            Utils.log("ChessBird script cache hit: " + cached.length);
            return scriptResponse(cached);
        }
        String lastError = "unknown";
        for (int attempt = 0; attempt < 2; attempt++) {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(urlStr).openConnection();
                conn.setConnectTimeout(5_000);
                conn.setReadTimeout(12_000);
                conn.setRequestProperty("Accept-Encoding", "identity");
                int code = conn.getResponseCode();
                if (code != 200) {
                    lastError = "HTTP " + code;
                    Utils.log("ChessBird script fetch: HTTP " + code);
                    continue;
                }
                ByteArrayOutputStream out = new ByteArrayOutputStream(256 * 1024);
                byte[] buf = new byte[16 * 1024];
                try (InputStream in = conn.getInputStream()) {
                    int n;
                    while ((n = in.read(buf)) >= 0) out.write(buf, 0, n);
                }
                String body = new String(out.toByteArray(), StandardCharsets.UTF_8);
                boolean patched = body.contains(BUGGY_RESET_BEST);
                byte[] bytes;
                if (patched) {
                    body = body.replace(BUGGY_RESET_BEST, FIXED_RESET_BEST);
                    bytes = body.getBytes(StandardCharsets.UTF_8);
                    cacheScript(urlStr, bytes);
                } else {
                    bytes = out.toByteArray();
                }
                Utils.log("ChessBird script intercept: " + body.length() + " chars, patched=" + patched);
                return scriptResponse(bytes);
            } catch (Throwable t) {
                lastError = String.valueOf(t);
            } finally {
                if (conn != null) conn.disconnect();
            }
        }
        Utils.log("ChessBird script fetch failed after 2 tries: " + lastError);
        return null;
    }

    private static WebResourceResponse scriptResponse(byte[] bytes) {
        return new WebResourceResponse("application/javascript", "utf-8",
            new ByteArrayInputStream(bytes));
    }

    private File scriptCacheFile(String urlStr) {
        File dir = new File(getCacheDir(), "chessbird");
        if (!dir.exists()) dir.mkdirs();
        return new File(dir, "script-" + Integer.toHexString(urlStr.hashCode()) + ".js");
    }

    private byte[] readCachedScript(String urlStr) {
        synchronized (SCRIPT_CACHE_LOCK) {
            if (urlStr.equals(cachedScriptUrl) && cachedScriptBytes != null) return cachedScriptBytes;
        }
        try {
            File file = scriptCacheFile(urlStr);
            if (!file.exists() || file.length() < 1024) return null;
            if (System.currentTimeMillis() - file.lastModified() > SCRIPT_CACHE_TTL_MS) return null;
            byte[] bytes = new byte[(int) file.length()];
            try (InputStream in = new FileInputStream(file)) {
                int off = 0;
                while (off < bytes.length) {
                    int n = in.read(bytes, off, bytes.length - off);
                    if (n < 0) break;
                    off += n;
                }
                if (off != bytes.length) return null;
            }
            synchronized (SCRIPT_CACHE_LOCK) {
                cachedScriptUrl = urlStr;
                cachedScriptBytes = bytes;
            }
            return bytes;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void cacheScript(String urlStr, byte[] bytes) {
        synchronized (SCRIPT_CACHE_LOCK) {
            cachedScriptUrl = urlStr;
            cachedScriptBytes = bytes;
        }
        try (FileOutputStream out = new FileOutputStream(scriptCacheFile(urlStr))) {
            out.write(bytes);
        } catch (Throwable ignored) {
            // Memory cache still covers this process.
        }
    }

    /** Blocks ads, trackers, Firebase/Firestore popups, and payment SDKs while keeping WASM & fonts intact. */
    static boolean isBlockedRequest(Uri uri) {
        String host = uri.getHost();
        if (ChessigmaActivity.isBlockedHost(host)) return true;
        if (host == null) return false;
        String h = host.toLowerCase(Locale.ROOT);
        if (h.equals("cashfree.com") || h.endsWith(".cashfree.com")
            || h.equals("firestore.googleapis.com")
            || h.equals("firebase.googleapis.com")
            || h.equals("firebaseinstallations.googleapis.com")
            || h.equals("firebaselogging.googleapis.com")) {
            return true;
        }
        String path = uri.getPath();
        return h.endsWith("gstatic.com") && path != null && path.contains("/firebasejs/");
    }

    /**
     * Hides web chrome/popups, wires ChessBird's back buttons to close cleanly back to Chess.com,
     * pastes the PGN, starts review automatically, flips the board to Black's perspective when
     * {@code flipToBlack} is true, and reveals the WebView once analyzing begins.
     */
    private static String buildAutoReviewJs(String pgn, boolean flipToBlack) {
        String quotedPgn = JSONObject.quote(pgn == null ? "" : pgn);
        String quotedCss = JSONObject.quote(HIDE_CLUTTER_CSS);
        return "(function(){"
            + "if(!document.getElementById('__ssBirdCss')){"
            + "var st=document.createElement('style');st.id='__ssBirdCss';st.textContent=" + quotedCss + ";"
            + "(document.head||document.documentElement).appendChild(st);"
            + "}"
            + "if(!window.__ssBirdBackHook){window.__ssBirdBackHook=1;"
            + "document.addEventListener('click',function(e){"
            + "var t=e.target&&e.target.closest?e.target.closest('#btn-report-back,#btn-mobile-analysis-back,#btn-desktop-back-home'):null;"
            + "if(!t)return;"
            + "var s=document.body?document.body.getAttribute('data-mobile-state'):'';"
            + "if(s!=='board'){"
            + "e.preventDefault();e.stopImmediatePropagation();"
            + "if(window.__ssClip&&window.__ssClip.close)window.__ssClip.close();"
            + "}"
            + "},true);"
            + "}"
            + "if(window.ScanSnake&&typeof window.ScanSnake.deferComplete==='function'){"
            + "window.ScanSnake.deferComplete=function(){return false;};"
            + "}"
            + "var tg=document.getElementById('telegram-popup-modal');"
            + "if(tg){tg.classList.remove('is-open');tg.setAttribute('aria-hidden','true');}"
            + "if(window.__ssBirdInjected)return;window.__ssBirdInjected=1;"
            + "var pgn=" + quotedPgn + ";"
            + "var wantBlack=" + (flipToBlack ? "true" : "false") + ";"
            + "if(!pgn){if(window.__ssClip&&window.__ssClip.ready)window.__ssClip.ready();return;}"
            + "var loaded=false,started=false,flipped=false,tries=0,flipTries=0,lastClick=0;"
            + "if(wantBlack&&document.body&&window.MutationObserver){"
            + "new MutationObserver(function(){if(!flipped&&document.body.getAttribute('data-mobile-state')==='board'){flipTries=0;setTimeout(tryFlip,200);}})"
            + ".observe(document.body,{attributes:true,attributeFilter:['data-mobile-state']});"
            + "}"
            + "if(wantBlack&&!window.__ssBirdFlipHook){window.__ssBirdFlipHook=1;"
            + "document.addEventListener('click',function(e){"
            + "var b=e.target&&e.target.closest?e.target.closest('#start-review-btn'):null;"
            + "if(b){flipTries=0;setTimeout(tryFlip,200);}"
            + "},true);"
            + "}"
            + "function boardIsBlack(){"
            + "var a1=document.querySelector('#board .square-a1');"
            + "var a8=document.querySelector('#board .square-a8');"
            + "if(!a1||!a8)return null;"
            + "var r1=a1.getBoundingClientRect(),r8=a8.getBoundingClientRect();"
            + "if(!r1.height||!r8.height)return null;"
            + "return r1.top<r8.top;"
            + "}"
            + "function tryFlip(){"
            + "if(!wantBlack||flipped||flipTries++>60)return;"
            + "var black=boardIsBlack();"
            + "if(black===true){flipped=true;return;}"
            + "var boardEl=document.getElementById('board');"
            + "var flipBtn=document.getElementById('btn-flip-dock')||document.getElementById('btn-flip');"
            + "if(black===false&&flipBtn&&boardEl&&Date.now()-lastClick>500){"
            + "lastClick=Date.now();flipBtn.click();"
            + "}"
            + "setTimeout(tryFlip,150);"
            + "}"
            + "function step(){"
            + "tries++;if(started||tries>150){if(window.__ssClip&&window.__ssClip.ready)window.__ssClip.ready();return;}"
            + "if(window.ScanSnake&&typeof window.ScanSnake.deferComplete==='function'){"
            + "window.ScanSnake.deferComplete=function(){return false;};"
            + "}"
            + "if(!loaded){"
            + "var inp=document.getElementById('pgn-input');"
            + "var loadBtn=document.getElementById('load-btn');"
            + "if(inp&&loadBtn){"
            + "inp.value=pgn;"
            + "inp.dispatchEvent(new Event('input',{bubbles:true}));"
            + "loadBtn.click();"
            + "loaded=true;"
            + "if(wantBlack)setTimeout(tryFlip,200);"
            + "}"
            + "}"
            + "if(loaded){"
            + "var startBtn=document.getElementById('start-review-btn');"
            + "if(startBtn&&!startBtn.disabled){"
            + "started=true;"
            + "startBtn.click();"
            + "if(wantBlack){flipTries=0;setTimeout(tryFlip,200);}"
            + "setTimeout(function(){if(window.__ssClip&&window.__ssClip.ready)window.__ssClip.ready();},120);"
            + "return;"
            + "}"
            + "}"
            + "setTimeout(step,120);"
            + "}"
            + "step();"
            + "})();";
    }

    private final class Bridge {
        @JavascriptInterface
        public void copy(String text) {
            if (text == null || text.length() > 50_000) return;
            runOnUiThread(() -> copyPgn(text));
        }

        @JavascriptInterface
        public void swCleaned(String hadServiceWorker) {
            runOnUiThread(() -> {
                if (isFinishing() || web == null) return;
                if ("1".equals(hadServiceWorker)) web.reload();
                else injectAutoReview(web);
            });
        }

        @JavascriptInterface
        public void ready() {
            runOnUiThread(ChessBirdActivity.this::revealWeb);
        }

        @JavascriptInterface
        public void close() {
            runOnUiThread(ChessBirdActivity.this::finish);
        }
    }

    private void copyPgn(String pgn) {
        try {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (clipboard != null) clipboard.setPrimaryClip(ClipData.newPlainText("PGN", pgn));
        } catch (Throwable ignored) {
            // Clipboard unavailable.
        }
    }

    private void back() {
        if (web == null || web.getVisibility() != View.VISIBLE) {
            finish();
            return;
        }
        web.evaluateJavascript(
            "(function(){"
                + "var s=document.body?document.body.getAttribute('data-mobile-state'):'';"
                + "if(s==='board'){"
                + "var b=document.getElementById('btn-mobile-analysis-back');"
                + "if(b){b.click();return 'report';}"
                + "}"
                + "return 'close';"
                + "})();",
            value -> {
                if (value == null || !value.contains("report")) finish();
            }
        );
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        back();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (web != null) web.saveState(outState);
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.stopLoading();
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }
}
