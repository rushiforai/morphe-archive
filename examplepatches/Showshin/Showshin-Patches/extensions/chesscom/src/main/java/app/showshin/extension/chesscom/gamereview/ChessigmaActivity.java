package app.showshin.extension.chesscom.gamereview;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
    private static final String ANALYSIS_URL = "https://www.chessigma.com/tools/analysis?pgn=";
    private static final String HOME_URL = "https://www.chessigma.com/";
    private static final int MAX_PGN_LENGTH = 10_000;
    private static final int MAX_DEEP_LINK_ENCODED = 6_000;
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

    /** Auto-dismisses Chessigma's "Deep review of your game" / sign-in upsell modals so analysis shows directly. */
    private static final String DISMISS_UPSELL_JS =
        "(function(){"
            + "if(window.__ssClean)return;window.__ssClean=1;"
            + "function hit(t){t=(t||'').toLowerCase();"
            + "return t.indexOf('deep review of your game')>=0"
            + "||t.indexOf('sign in · get it free')>=0"
            + "||t.indexOf('by froggy')>=0"
            + "||(t.indexOf('classic report')>=0&&t.indexOf('puzzles from your blunders')>=0);}"
            + "function sweep(){"
            + "var els=document.querySelectorAll('[role=\"dialog\"],[aria-modal=\"true\"],.fixed,[class*=\"modal\"],[class*=\"overlay\"],[class*=\"backdrop\"]');"
            + "for(var i=0;i<els.length;i++){"
            + "var el=els[i];if(!el||el.style.display==='none')continue;"
            + "var txt=el.innerText||el.textContent||'';"
            + "if(!hit(txt))continue;"
            + "var clicked=false;"
            + "var btns=el.querySelectorAll('button,[role=\"button\"]');"
            + "for(var j=0;j<btns.length;j++){"
            + "var b=btns[j],a=((b.getAttribute('aria-label')||'')+' '+(b.innerText||'')).toLowerCase();"
            + "if(a.indexOf('close')>=0||a.indexOf('dismiss')>=0||a.trim()==='x'||a.trim()==='×'||(b.querySelector('svg')&&!(b.innerText||'').trim())){"
            + "try{b.click();clicked=true;break;}catch(e){}}"
            + "}"
            + "if(!clicked){"
            + "var target=el;"
            + "while(target.parentElement&&target.parentElement!==document.body&&getComputedStyle(target.parentElement).position==='fixed'){target=target.parentElement;}"
            + "target.style.setProperty('display','none','important');"
            + "}"
            + "if(document.body){document.body.style.overflow='';document.body.style.pointerEvents='';}"
            + "if(document.documentElement){document.documentElement.style.overflow='';}"
            + "}"
            + "}"
            + "sweep();"
            + "setTimeout(sweep,400);setTimeout(sweep,1200);setTimeout(sweep,2500);"
            + "if(document.body&&window.MutationObserver){"
            + "new MutationObserver(sweep).observe(document.body,{childList:true,subtree:true});"
            + "}"
            + "})();";

    /** Bridges navigator.clipboard.writeText to Android's ClipboardManager so "Copy FEN" / "Copy PGN" work in WebView. */
    private static final String CLIPBOARD_SHIM_JS =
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

    private static final int BACKGROUND = UiKit.BG;
    private static final int BAR = UiKit.SURFACE;
    private static final int TEXT = UiKit.TEXT;
    private static final int TEXT_SECONDARY = UiKit.MUTED;

    private WebView web;
    private ProgressBar progress;
    private TextView status;
    private String pageUrl;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String pgn = getIntent().getStringExtra(EXTRA_PGN);
        getWindow().setStatusBarColor(BAR);
        getWindow().setNavigationBarColor(BACKGROUND);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BACKGROUND);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(BAR);
        bar.setPadding(dp(12), dp(8), dp(12), dp(8));
        bar.addView(UiKit.backButton(this, this::finish));

        ImageView logo = UiKit.glyph(this, "morphe_logo_chessigma", 0);
        if (logo != null) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(22), dp(22));
            lp.setMarginStart(dp(10));
            bar.addView(logo, lp);
        }

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView title = text("Chessigma", 15, TEXT);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        titles.addView(title);
        TextView sub = text(Strings.t("Game Review with Chessigma"), 11, TEXT_SECONDARY);
        sub.setSingleLine(true);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        titles.addView(sub);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tp.setMarginStart(dp(10));
        tp.setMarginEnd(dp(8));
        bar.addView(titles, tp);

        TextView browser = text(Strings.t("Open in browser"), 12, TEXT);
        browser.setTypeface(Typeface.DEFAULT_BOLD);
        browser.setPadding(dp(11), dp(7), dp(11), dp(7));
        browser.setBackground(UiKit.ripple(this, UiKit.ELEVATED, 10, UiKit.LINE));
        browser.setOnClickListener(view -> {
            if (pageUrl != null) startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(pageUrl)));
        });
        bar.addView(browser);
        root.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setIndeterminate(true);
        progress.setProgressTintList(ColorStateList.valueOf(Accent.current() | 0xFF000000));
        progress.setIndeterminateTintList(ColorStateList.valueOf(Accent.current() | 0xFF000000));
        root.addView(progress, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(2)));

        FrameLayout content = new FrameLayout(this);
        web = new WebView(this);
        web.setBackgroundColor(BACKGROUND);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMediaPlaybackRequiresUserGesture(true);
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
                pageUrl = url;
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
        });
        content.addView(web, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT));
        status = text(Strings.t("Submitting your game to Chessigma…"), 15, TEXT_SECONDARY);
        status.setGravity(Gravity.CENTER);
        content.addView(status, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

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
            bar.setPadding(dp(12), top + dp(8), dp(12), dp(8));
            content.setPadding(0, 0, 0, bottom);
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
            String fallback = url == null ? fallbackUrl(prepared) : null;
            runOnUiThread(() -> {
                if (isFinishing() || web == null) return;
                status.setVisibility(View.GONE);
                if (url != null) {
                    pageUrl = url;
                    web.loadUrl(url);
                } else if (fallback != null) {
                    pageUrl = fallback;
                    web.loadUrl(fallback);
                } else {
                    copyPgn(prepared);
                    Utils.toast(Strings.t("Chessigma submit failed; PGN copied to clipboard."));
                    pageUrl = HOME_URL;
                    web.loadUrl(HOME_URL);
                }
            });
        }, "ChessigmaImport");
        importer.start();
    }

    /** Ensures required PGN headers exist and trims clock comments if over Chessigma's 10k limit. */
    static String preparePgn(String raw) {
        String pgn = raw == null ? "" : raw.trim();
        if (pgn.length() > MAX_PGN_LENGTH) {
            pgn = stripComments(pgn);
        }
        StringBuilder prefix = new StringBuilder();
        if (!pgn.contains("[White ")) prefix.append("[White \"White\"]\n");
        if (!pgn.contains("[Black ")) prefix.append("[Black \"Black\"]\n");
        if (!pgn.contains("[Result ")) prefix.append("[Result \"*\"]\n");
        if (prefix.length() > 0) {
            if (!pgn.startsWith("[")) prefix.append('\n');
            pgn = prefix.append(pgn).toString();
        }
        if (pgn.length() > MAX_PGN_LENGTH) {
            int cut = pgn.lastIndexOf(' ', MAX_PGN_LENGTH);
            pgn = pgn.substring(0, cut > 0 ? cut : MAX_PGN_LENGTH);
        }
        return pgn;
    }

    private static String stripComments(String pgn) {
        return pgn.replaceAll("\\{[^}]*\\}", "").replaceAll("[ \\t]{2,}", " ").trim();
    }

    /** Zero-API Chessigma analysis deep link used when POST /public-api/v1/game is rate-limited (429) or unreachable. */
    static String fallbackUrl(String pgn) {
        String compact = stripComments(pgn);
        if (compact.isEmpty()) return null;
        String encoded = Uri.encode(compact);
        return encoded.length() <= MAX_DEEP_LINK_ENCODED ? ANALYSIS_URL + encoded : null;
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
