package app.showshin.extension.chesscom.gamereview;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.webkit.ConsoleMessage;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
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
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import app.showshin.extension.chesscom.UiKit;
import app.showshin.extension.chesscom.Utils;
import app.showshin.extension.chesscom.misc.Network;
import app.showshin.extension.chesscom.settings.Strings;
import app.showshin.extension.chesscom.theme.Accent;

/**
 * In-app WebView for Chessigma: submits the game's PGN to Chessigma's public API (no login needed)
 * and opens the returned game page where Chessigma runs Stockfish WASM in-browser.
 * shortcut: relies on Chessigma's unauthenticated public API (30 req/min global limit); upgrade to
 * an authenticated endpoint or direct PGN paste bridge if Chessigma restricts public submissions.
 */
public final class ChessigmaActivity extends Activity {
    private static final String EXTRA_PGN = "morphe_pgn";
    private static final String API_SUBMIT = "https://www.chessigma.com/public-api/v1/game";
    private static final String HOME_URL = "https://www.chessigma.com/";
    private static final int MAX_PGN_LENGTH = 10_000;
    /** Caches prepared PGN -> Chessigma game URL so reopening the same game never burns the 30 req/min API quota. */
    private static final Map<String, String> SUBMITTED_URLS = new LinkedHashMap<String, String>(32, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > 24;
        }
    };
    private static final String[] BLOCKED_HOSTS = {
        "googletagmanager.com", "google-analytics.com", "doubleclick.net",
        "googlesyndication.com", "googleadservices.com", "adservice.google.com",
        "clarity.ms", "posthog.com", "plausible.io", "connect.facebook.net",
        "hotjar.com", "sentry.io",
    };

    private static final String HIDE_CHROME_CSS =
        ".ltoBar,header.csNavBar,header[data-nav-mobile-header]{display:none!important;visibility:hidden!important;}"
            + ".with-sidebar{padding-top:0!important;}";

    /**
     * Strips Chessigma's promo banner & site navbar, wires its own `<` Back link to close the
     * screen, and clicks "Use normal analysis" (without ever hiding/closing the dialog via X,
     * which leaves Chessigma's reviewChoice gate held and prevents Stockfish from starting).
     */
    private static final String DISMISS_UPSELL_JS =
        "(function(){"
            + "if(!document.getElementById('__ssSigmaCss')){"
            + "var st=document.createElement('style');st.id='__ssSigmaCss';st.textContent="
            + JSONObject.quote(HIDE_CHROME_CSS) + ";"
            + "(document.head||document.documentElement).appendChild(st);"
            + "}"
            + "if(!window.__ssSigmaBackHook){window.__ssSigmaBackHook=1;"
            + "document.addEventListener('click',function(e){"
            + "var a=e.target&&e.target.closest?e.target.closest('a[aria-label=\"Back\"][href=\"/games\"],a.csIconBtn[href=\"/games\"]'):null;"
            + "if(!a)return;"
            + "e.preventDefault();e.stopImmediatePropagation();"
            + "if(window.__ssClip&&window.__ssClip.close)window.__ssClip.close();"
            + "},true);"
            + "}"
            + "if(window.__ssClean)return;window.__ssClean=1;"
            + "var pickedNormal=false;"
            + "function sweep(){"
            + "var lto=document.querySelector('.ltoBar button[aria-label=\"Dismiss\"]');"
            + "if(lto){try{lto.click();}catch(e){}}"
            + "var sgn=document.querySelector('a[href^=\"/signin?next=\"]');"
            + "if(sgn){"
            + "var p=sgn.parentElement;"
            + "for(var k=0;k<4&&p&&p!==document.body;k++){"
            + "var db=p.querySelector('button[aria-label=\"Dismiss\"],button');"
            + "if(db&&((db.innerText||db.textContent||'').toLowerCase().indexOf('dismiss')>=0||(db.getAttribute('aria-label')||'').toLowerCase().indexOf('dismiss')>=0)){try{db.click();break;}catch(e){}}"
            + "p=p.parentElement;"
            + "}"
            + "}"
            + "var btns=document.querySelectorAll('dialog button,dialog a,[role=\"dialog\"] button,[role=\"dialog\"] a,button,a,[role=\"button\"]');"
            + "for(var j=0;j<btns.length;j++){"
            + "var b=btns[j],t=(b.innerText||b.textContent||'').trim().toLowerCase();"
            + "if(!pickedNormal&&(t.indexOf('use normal analysis')>=0||t==='normal analysis')){"
            + "try{b.click();pickedNormal=true;return;}catch(e){}}"
            + "if(t==='maybe later'){"
            + "try{b.click();return;}catch(e){}}"
            + "}"
            + "}"
            + "sweep();"
            + "setTimeout(sweep,400);setTimeout(sweep,1200);setTimeout(sweep,2500);setTimeout(sweep,4500);"
            + "if(document.body&&window.MutationObserver){"
            + "new MutationObserver(sweep).observe(document.body,{childList:true,subtree:true});"
            + "}"
            + "})();";

    /** Bridges navigator.clipboard.writeText to Android's ClipboardManager so "Copy FEN" / "Copy PGN" work in WebView. */
    static final String CLIPBOARD_SHIM_JS =
        "(function(){"
            + "if(window.__ssClipShimmed||!window.__ssClip)return;window.__ssClipShimmed=1;"
            + "var copy=function(t){try{window.__ssClip.copy(t==null?'':String(t));return Promise.resolve();}catch(e){return Promise.reject(e);}};"
            + "try{"
            + "if(navigator.clipboard){"
            + "try{navigator.clipboard.writeText=copy;}catch(e){Object.defineProperty(navigator.clipboard,'writeText',{value:copy,configurable:true});}"
            + "}else{"
            + "Object.defineProperty(navigator,'clipboard',{value:{writeText:copy},configurable:true});"
            + "}"
            + "}catch(e){}"
            + "})();";

    static void open(Context context, String pgn) {
        Utils.startScreen(context, new Intent(context, ChessigmaActivity.class).putExtra(EXTRA_PGN, pgn));
    }

    private WebView web;
    private ProgressBar progress;
    private TextView status;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String pgn = getIntent().getStringExtra(EXTRA_PGN);
        int bg = UiKit.bg();
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(bg);

        web = new WebView(this);
        web.setBackgroundColor(bg);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMediaPlaybackRequiresUserGesture(true);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);
        web.addJavascriptInterface(new ClipboardBridge(), "__ssClip");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (uri != null && isBlockedHost(uri.getHost())) {
                    return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
                }
                return super.shouldInterceptRequest(view, request);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String host = uri.getHost();
                if (host != null && (host.equals("chessigma.com") || host.endsWith(".chessigma.com"))) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                } catch (Throwable ignored) {
                    // No browser for it.
                }
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (url != null && url.contains("chessigma.com")) {
                    view.evaluateJavascript(CLIPBOARD_SHIM_JS, null);
                    view.evaluateJavascript(DISMISS_UPSELL_JS, null);
                }
            }

            @RequiresApi(26)
            @Override
            public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                view.destroy();
                web = null;
                finish();
                if (pgn != null) open(ChessigmaActivity.this, pgn);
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

            @Override
            public boolean onConsoleMessage(ConsoleMessage msg) {
                if (msg != null && msg.messageLevel() == ConsoleMessage.MessageLevel.ERROR) {
                    Utils.log("Chessigma JS error: " + msg.message());
                }
                return super.onConsoleMessage(msg);
            }
        });
        root.addView(web, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT));

        status = text(Strings.t("Submitting your game to Chessigma…"), 15, UiKit.MUTED);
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
            status.setVisibility(View.GONE);
            return;
        }
        if (pgn == null) {
            status.setText(Strings.t("No game to review"));
            progress.setVisibility(View.INVISIBLE);
            return;
        }
        Thread importer = new Thread(() -> {
            String prepared = preparePgn(pgn);
            String url = submitGame(prepared);
            runOnUiThread(() -> {
                if (isFinishing() || web == null) return;
                status.setVisibility(View.GONE);
                if (url != null) {
                    web.loadUrl(url);
                } else {
                    copyPgn(prepared);
                    Utils.toast(Strings.t("Chessigma submit failed; PGN copied to clipboard."));
                    web.loadUrl(HOME_URL);
                }
            });
        }, "ChessigmaImport");
        importer.start();
    }

    /** Ensures required PGN headers exist, separates headers from movetext with a blank line, and trims if over 10k. */
    static String preparePgn(String raw) {
        String pgn = raw == null ? "" : raw.replace("\r\n", "\n").replace('\r', '\n').trim();
        if (pgn.length() > MAX_PGN_LENGTH) {
            pgn = stripComments(pgn);
        }
        StringBuilder headers = new StringBuilder();
        StringBuilder moves = new StringBuilder();
        boolean inMoves = false;
        for (String line : pgn.split("\n")) {
            String trimmed = line.trim();
            if (!inMoves && trimmed.startsWith("[") && trimmed.endsWith("]")) {
                headers.append(trimmed).append('\n');
            } else if (!trimmed.isEmpty() || inMoves) {
                inMoves = true;
                if (moves.length() > 0) moves.append('\n');
                moves.append(line);
            }
        }
        String h = headers.toString();
        StringBuilder prefix = new StringBuilder();
        if (!h.contains("[White ")) prefix.append("[White \"White\"]\n");
        if (!h.contains("[Black ")) prefix.append("[Black \"Black\"]\n");
        if (!h.contains("[Result ")) prefix.append("[Result \"*\"]\n");
        String fullHeaders = prefix.append(h).toString().trim();
        String body = moves.toString().trim();
        pgn = body.isEmpty() ? fullHeaders : fullHeaders + "\n\n" + body;
        if (pgn.length() > MAX_PGN_LENGTH) {
            int cut = pgn.lastIndexOf(' ', MAX_PGN_LENGTH);
            pgn = pgn.substring(0, cut > 0 ? cut : MAX_PGN_LENGTH);
        }
        return pgn;
    }

    private static String stripComments(String pgn) {
        return pgn.replaceAll("\\{[^}]*\\}", "").replaceAll("[ \\t]{2,}", " ").trim();
    }

    static boolean isBlockedHost(String host) {
        if (host == null || host.isEmpty()) return false;
        String h = host.toLowerCase(Locale.ROOT);
        for (String blocked : BLOCKED_HOSTS) {
            if (h.equals(blocked) || h.endsWith("." + blocked)) return true;
        }
        return false;
    }

    /** Submits the PGN to Chessigma's public API (with cache + 429/IO retry); returns game URL or null. */
    private static String submitGame(String pgn) {
        synchronized (SUBMITTED_URLS) {
            String cached = SUBMITTED_URLS.get(pgn);
            if (cached != null) return cached;
        }
        for (int attempt = 0; attempt < 2; attempt++) {
            HttpURLConnection connection = null;
            try {
                connection = Network.openConnection(API_SUBMIT);
                connection.setRequestMethod("POST");
                connection.setConnectTimeout(10_000);
                connection.setReadTimeout(20_000);
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Accept", "application/json");
                byte[] payload = new JSONObject().put("pgn", pgn).toString().getBytes(StandardCharsets.UTF_8);
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(payload);
                }
                int code = connection.getResponseCode();
                if (code == HttpURLConnection.HTTP_CREATED || code == HttpURLConnection.HTTP_OK) {
                    try (InputStream in = connection.getInputStream()) {
                        ByteArrayOutputStream body = new ByteArrayOutputStream();
                        byte[] buffer = new byte[8192];
                        for (int read; (read = in.read(buffer)) != -1; ) body.write(buffer, 0, read);
                        String url = new JSONObject(body.toString("UTF-8")).optString("url", null);
                        if (url != null && (url.startsWith("https://www.chessigma.com/")
                            || url.startsWith("https://chessigma.com/"))) {
                            synchronized (SUBMITTED_URLS) {
                                SUBMITTED_URLS.put(pgn, url);
                            }
                            return url;
                        }
                    }
                    return null;
                }
                Utils.log("Chessigma submit answered " + code);
                if (code == 429 && attempt == 0) {
                    long waitMs = retryAfterMs(connection.getHeaderField("Retry-After"));
                    try {
                        Thread.sleep(waitMs);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        return null;
                    }
                    continue;
                }
                if (code >= 400 && code < 500) return null;
            } catch (Throwable throwable) {
                Utils.logError("Chessigma submit failed (attempt " + (attempt + 1) + ")", throwable);
            } finally {
                if (connection != null) connection.disconnect();
            }
        }
        return null;
    }

    private static long retryAfterMs(String header) {
        if (header != null) {
            try {
                long sec = Long.parseLong(header.trim());
                if (sec > 0) return Math.min(4_000L, sec * 1_000L);
            } catch (NumberFormatException ignored) {
                // Non-numeric Retry-After date; use default brief backoff.
            }
        }
        return 2_000L;
    }

    private final class ClipboardBridge {
        @JavascriptInterface
        public void copy(String text) {
            if (text == null || text.length() > 50_000) return;
            runOnUiThread(() -> copyPgn(text));
        }

        @JavascriptInterface
        public void close() {
            runOnUiThread(ChessigmaActivity.this::finish);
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
        if (web != null && web.canGoBack()) web.goBack();
        else finish();
    }

    @SuppressLint("GestureBackNavigation")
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
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }

    private TextView text(String value, int sp, int color) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(color);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        return text;
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
