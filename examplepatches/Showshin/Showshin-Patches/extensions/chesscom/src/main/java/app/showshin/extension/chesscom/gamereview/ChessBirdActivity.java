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
import java.util.Locale;

import app.showshin.extension.chesscom.UiKit;
import app.showshin.extension.chesscom.Utils;
import app.showshin.extension.chesscom.settings.Strings;
import app.showshin.extension.chesscom.theme.Accent;

/**
 * Full-screen in-app Game Review powered by ChessBird (https://www.chessbird.online/):
 * strips web chrome, ads, trackers, and popups; auto-loads the PGN and starts Stockfish 18 WASM
 * review directly into the review/board UI; wires ChessBird's own back arrow to close cleanly.
 * shortcut: relies on ChessBird's DOM IDs (#pgn-input, #load-btn, #start-review-btn,
 * #btn-report-back, #btn-mobile-analysis-back); update if ChessBird renames those elements.
 */
public final class ChessBirdActivity extends Activity {
    private static final String EXTRA_PGN = "morphe_pgn";
    private static final String HOME_URL = "https://www.chessbird.online/";

    private static final String HIDE_CLUTTER_CSS =
        "#telegram-popup-modal,#home-tg-dock,#home-supporters-card,#btn-buy-coffee,"
            + "#btn-report-explore,#btn-mobile-home,#btn-download-app,#hero-install-btn,"
            + ".adsbygoogle,ins.adsbygoogle{display:none!important;visibility:hidden!important;}";

    static void open(Context context, String pgn) {
        Utils.startScreen(context, new Intent(context, ChessBirdActivity.class).putExtra(EXTRA_PGN, pgn));
    }

    private WebView web;
    private ProgressBar progress;
    private TextView status;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String rawPgn = getIntent().getStringExtra(EXTRA_PGN);
        String prepared = rawPgn != null ? ChessigmaActivity.preparePgn(rawPgn) : null;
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
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (uri != null && isBlockedRequest(uri)) {
                    return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
                }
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
                    view.evaluateJavascript(ChessigmaActivity.CLIPBOARD_SHIM_JS, null);
                    view.evaluateJavascript(buildAutoReviewJs(prepared), null);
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
        if (prepared == null) {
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
     * pastes the PGN, starts review automatically, and reveals the WebView once analyzing begins.
     */
    private static String buildAutoReviewJs(String pgn) {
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
            + "if(!pgn){if(window.__ssClip&&window.__ssClip.ready)window.__ssClip.ready();return;}"
            + "var loaded=false,started=false,tries=0;"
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
            + "}"
            + "}"
            + "if(loaded){"
            + "var startBtn=document.getElementById('start-review-btn');"
            + "if(startBtn&&!startBtn.disabled){"
            + "started=true;"
            + "startBtn.click();"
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
            "(function(){var s=document.body?document.body.getAttribute('data-mobile-state'):'';"
                + "if(s==='board'){var b=document.getElementById('btn-mobile-analysis-back');"
                + "if(b){b.click();return '1';}}return '0';})()",
            value -> {
                if (!"\"1\"".equals(value)) finish();
            }
        );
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

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
