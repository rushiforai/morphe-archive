package app.voidhack.extension.applemusic.replay;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Message;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.webkit.ClientCertRequest;
import android.webkit.ConsoleMessage;
import android.webkit.HttpAuthHandler;
import android.webkit.JavascriptInterface;
import android.webkit.JsPromptResult;
import android.webkit.JsResult;
import android.webkit.PermissionRequest;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.SafeBrowsingResponse;
import android.webkit.SslErrorHandler;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.voidhack.extension.applemusic.appearance.MaterialYouAccent;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;
import app.voidhack.extension.applemusic.diagnostics.PatchLog;

/**
 * Runtime hook for Apple Music's Replay WebView ({@code ReplayFragment} / {@code ReplayViewModel}).
 * Intercepts the Replay web bundle, exposes an in-Replay style switcher supporting 2025, 2024,
 * 2023, and original 2026 highlight reel formats, and emits structured diagnostics under
 * {@code adb logcat -s VoidhackReplay25}.
 */
public final class Replay2025Hook {

    public static final String TAG = "VoidhackReplay25";

    private static final String PREFS_NAME = "voidhack_replay_reel";
    private static final String KEY_STYLE_YEAR = "style_year";
    private static final String KEY_APPLY_PAST = "apply_to_past_years";
    private static final String JS_BRIDGE_NAME = "VoidhackReplay";
    private static final String PILL_TAG = "voidhack_replay_style_pill";
    private static final String PILL_DOT_TAG = "voidhack_replay_style_dot";
    private static final String PILL_LABEL_TAG = "voidhack_replay_style_label";
    private static final int APPLE_MUSIC_RED = 0xFFFA2D48;

    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 25_000;
    private static final int MAX_BUNDLE_BYTES = 24 * 1024 * 1024;
    private static final int MAX_CACHE_ENTRIES = 4;

    private static final Map<String, CachedBundle> BUNDLE_CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, CachedBundle>(MAX_CACHE_ENTRIES + 1, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, CachedBundle> eldest) {
                    return size() > MAX_CACHE_ENTRIES;
                }
            });

    private Replay2025Hook() {
    }

    private static final class CachedBundle {
        final byte[] bytes;
        final boolean patched;
        final String appleVersion;
        final String etag;
        final String upstreamAcao;
        final String summary;

        CachedBundle(
                byte[] bytes,
                boolean patched,
                String appleVersion,
                String etag,
                String upstreamAcao,
                String summary
        ) {
            this.bytes = bytes;
            this.patched = patched;
            this.appleVersion = appleVersion;
            this.etag = etag;
            this.upstreamAcao = upstreamAcao;
            this.summary = summary;
        }
    }

    private static final class VoidhackReplayBridge {
        private final Context appContext;

        VoidhackReplayBridge(Context context) {
            this.appContext = context.getApplicationContext();
        }

        @JavascriptInterface
        public int getStyleYear() {
            return readStyleYear(appContext);
        }

        @JavascriptInterface
        public boolean isApplyToPastYears() {
            return readApplyToPastYears(appContext);
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static int readStyleYear(Context context) {
        int raw = prefs(context).getInt(KEY_STYLE_YEAR, ReplayBundleRewriter.STYLE_2025);
        return ReplayBundleRewriter.normalizeStyleYear(raw);
    }

    private static boolean readApplyToPastYears(Context context) {
        return prefs(context).getBoolean(KEY_APPLY_PAST, false);
    }

    private static void saveStylePrefs(Context context, int styleYear, boolean applyToPast) {
        prefs(context)
                .edit()
                .putInt(KEY_STYLE_YEAR, ReplayBundleRewriter.normalizeStyleYear(styleYear))
                .putBoolean(KEY_APPLY_PAST, applyToPast)
                .apply();
    }

    private static boolean isJapanese() {
        return "ja".equalsIgnoreCase(Locale.getDefault().getLanguage());
    }

    private static String styleLabel(int styleYear, boolean applyToPast) {
        boolean ja = isJapanese();
        String base;
        switch (styleYear) {
            case ReplayBundleRewriter.STYLE_2025:
                base = ja ? "2025 形式" : "2025 Style";
                break;
            case ReplayBundleRewriter.STYLE_2024:
                base = ja ? "2024 形式" : "2024 Style";
                break;
            case ReplayBundleRewriter.STYLE_2023:
                base = ja ? "2023 形式" : "2023 Style";
                break;
            case ReplayBundleRewriter.STYLE_ORIGINAL:
            default:
                base = ja ? "2026 標準" : "2026 Default";
                break;
        }
        if (applyToPast && styleYear != ReplayBundleRewriter.STYLE_ORIGINAL) {
            base += ja ? "・全" : " · All";
        }
        return base;
    }

    /**
     * Called from {@code ReplayFragment.onCreateView} immediately before {@code webView.loadUrl(url)}.
     */
    public static void prepareWebView(WebView webView, String url) {
        if (webView == null) {
            PatchLog.w(TAG, "prepareWebView called with null WebView");
            return;
        }
        try {
            Context context = webView.getContext();
            boolean verbose = Log.isLoggable(TAG, Log.VERBOSE);
            if (verbose) {
                try {
                    WebView.setWebContentsDebuggingEnabled(true);
                    PatchLog.v(TAG, "Enabled WebView remote debugging (log.tag.VoidhackReplay25=VERBOSE)");
                } catch (Throwable t) {
                    PatchLog.w(TAG, "Failed to enable WebView remote debugging", t);
                }
            }

            WebSettings settings = webView.getSettings();
            int prevCacheMode = settings.getCacheMode();
            if (prevCacheMode != WebSettings.LOAD_DEFAULT) {
                settings.setCacheMode(WebSettings.LOAD_DEFAULT);
            }

            WebViewClient existingClient = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    ? webView.getWebViewClient()
                    : null;
            WebChromeClient existingChrome = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    ? webView.getWebChromeClient()
                    : null;

            boolean wrappedClient = false;
            if (!(existingClient instanceof ReplayWebViewClient)) {
                webView.setWebViewClient(new ReplayWebViewClient(existingClient));
                wrappedClient = true;
            }

            boolean wrappedChrome = false;
            if (!(existingChrome instanceof ReplayWebChromeClient)) {
                webView.setWebChromeClient(new ReplayWebChromeClient(existingChrome));
                wrappedChrome = true;
            }

            webView.addJavascriptInterface(new VoidhackReplayBridge(context), JS_BRIDGE_NAME);
            installStylePill(webView, url);

            int styleYear = readStyleYear(context);
            boolean applyPast = readApplyToPastYears(context);
            PatchLog.i(TAG, "prepareWebView url=" + ReplayBundleRewriter.sanitizeUrlForLog(url)
                    + " sdk=" + Build.VERSION.SDK_INT
                    + " styleYear=" + styleYear
                    + " applyPast=" + applyPast
                    + " cacheMode=" + prevCacheMode + "->" + settings.getCacheMode()
                    + " wrappedClient=" + wrappedClient
                    + "(" + classNameOf(existingClient) + ")"
                    + " wrappedChrome=" + wrappedChrome
                    + "(" + classNameOf(existingChrome) + ")");
        } catch (Throwable t) {
            PatchLog.e(TAG, "prepareWebView failed", t);
        }
    }

    private static void installStylePill(WebView webView, String initialUrl) {
        try {
            FrameLayout host = findOverlayHost(webView);
            if (host == null) {
                PatchLog.w(TAG, "Could not locate FrameLayout overlay host for style switcher pill");
                return;
            }

            Context context = webView.getContext();
            View existing = host.findViewWithTag(PILL_TAG);
            LinearLayout pill;
            if (existing instanceof LinearLayout) {
                pill = (LinearLayout) existing;
                pill.setVisibility(View.VISIBLE);
            } else {
                if (existing != null) {
                    host.removeView(existing);
                }
                pill = new LinearLayout(context);
                pill.setTag(PILL_TAG);
                pill.setOrientation(LinearLayout.HORIZONTAL);
                pill.setGravity(Gravity.CENTER_VERTICAL);
                pill.setClickable(true);
                pill.setFocusable(true);
                pill.setPadding(dp(context, 13), 0, dp(context, 10), 0);
                pill.setElevation(dp(context, 8));
                if (Build.VERSION.SDK_INT >= 29) {
                    pill.setForceDarkAllowed(false);
                }

                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.RECTANGLE);
                bg.setCornerRadius(dp(context, 999));
                bg.setColor(0xCC1C1C1E);
                bg.setStroke(Math.max(1, dp(context, 1)), 0x42FFFFFF);

                GradientDrawable mask = new GradientDrawable();
                mask.setShape(GradientDrawable.RECTANGLE);
                mask.setCornerRadius(dp(context, 999));
                mask.setColor(Color.WHITE);
                pill.setBackground(new RippleDrawable(ColorStateList.valueOf(0x30FFFFFF), bg, mask));

                View dot = new View(context);
                dot.setTag(PILL_DOT_TAG);
                GradientDrawable dotBg = new GradientDrawable();
                dotBg.setShape(GradientDrawable.OVAL);
                dotBg.setColor(MaterialYouAccent.forSurface(context, true, APPLE_MUSIC_RED));
                dot.setBackground(dotBg);
                LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(context, 6), dp(context, 6));
                dotLp.setMarginEnd(dp(context, 7));
                pill.addView(dot, dotLp);

                TextView label = new TextView(context);
                label.setTag(PILL_LABEL_TAG);
                label.setTextColor(Color.WHITE);
                label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                label.setTypeface(ReplayStyleSheet.resolveAppleFont(
                        context, "semibold", Typeface.create("sans-serif-medium", Typeface.NORMAL)));
                label.setIncludeFontPadding(false);
                label.setSingleLine(true);
                pill.addView(label, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                View chevron = ReplayStyleSheet.createChevronDownView(context, 13, 0xD8FFFFFF);
                LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(dp(context, 13), dp(context, 13));
                chevLp.setMarginStart(dp(context, 4));
                pill.addView(chevron, chevLp);

                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        dp(context, 36),
                        Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
                );
                lp.bottomMargin = dp(context, 18);
                host.addView(pill, lp);
            }

            updateStylePill(pill, readStyleYear(context), readApplyToPastYears(context));
            pill.setOnClickListener(v -> showStyleDialog(webView, pill, initialUrl));
        } catch (Throwable t) {
            PatchLog.w(TAG, "Failed to install Replay style switcher pill", t);
        }
    }

    private static void updateStylePill(LinearLayout pill, int styleYear, boolean applyToPast) {
        View dot = pill.findViewWithTag(PILL_DOT_TAG);
        if (dot != null) {
            dot.setVisibility(styleYear == ReplayBundleRewriter.STYLE_ORIGINAL ? View.GONE : View.VISIBLE);
        }
        View labelView = pill.findViewWithTag(PILL_LABEL_TAG);
        if (labelView instanceof TextView) {
            ((TextView) labelView).setText(styleLabel(styleYear, applyToPast));
        }
    }

    private static FrameLayout findOverlayHost(WebView webView) {
        ViewParent parent = webView.getParent();
        if (parent instanceof View) {
            ViewParent grandParent = ((View) parent).getParent();
            if (grandParent instanceof FrameLayout) {
                return (FrameLayout) grandParent;
            }
        }
        if (parent instanceof FrameLayout) {
            return (FrameLayout) parent;
        }
        return null;
    }

    private static void showStyleDialog(WebView webView, LinearLayout pill, String initialUrl) {
        try {
            Context context = webView.getContext();
            int currentStyle = readStyleYear(context);
            boolean currentApplyPast = readApplyToPastYears(context);

            ReplayStyleSheet.show(context, currentStyle, currentApplyPast, new ReplayStyleSheet.Callbacks() {
                @Override
                public void onApply(int selectedStyle, boolean applyPast) {
                    saveStylePrefs(context, selectedStyle, applyPast);
                    updateStylePill(pill, selectedStyle, applyPast);

                    String curUrl = webView.getUrl();
                    PatchLog.i(TAG, "Style updated: styleYear=" + selectedStyle
                            + " applyPast=" + applyPast
                            + " reloading url=" + ReplayBundleRewriter.sanitizeUrlForLog(curUrl));
                    webView.stopLoading();
                    if (curUrl != null && curUrl.startsWith("http")) {
                        webView.reload();
                    } else if (initialUrl != null && !initialUrl.isEmpty()) {
                        webView.loadUrl(initialUrl);
                    }
                }

                @Override
                public void onHideButton() {
                    pill.setVisibility(View.GONE);
                    PatchLog.i(TAG, "Style switcher pill hidden for this Replay session");
                }
            });
        } catch (Throwable t) {
            PatchLog.e(TAG, "Failed to show Replay style sheet", t);
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }

    /**
     * Called at the start of {@code ReplayViewModel.fetchPageData(url, callbackFn)}.
     */
    public static void onFetchPageData(String url, String callbackFn) {
        try {
            String safeUrl = ReplayBundleRewriter.sanitizeUrlForLog(url);
            if (safeUrl.contains("music-summaries")) {
                PatchLog.i(TAG, "Bridge fetchPageData callback=" + callbackFn + " url=" + safeUrl);
            } else if (Log.isLoggable(TAG, Log.DEBUG)) {
                PatchLog.d(TAG, "Bridge fetchPageData callback=" + callbackFn + " url=" + safeUrl);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Called at the start of {@code ReplayViewModel.shareFromWebView(base64, type, url)}.
     */
    public static void onShareFromWebView(String base64, String type, String url) {
        try {
            int len = base64 != null ? base64.length() : 0;
            PatchLog.i(TAG, "Bridge shareFromWebView type=" + type
                    + " base64Chars=" + len
                    + " url=" + ReplayBundleRewriter.sanitizeUrlForLog(url));
        } catch (Throwable ignored) {
        }
    }

    private static String classNameOf(Object obj) {
        return obj == null ? "null" : obj.getClass().getName();
    }

    private static WebResourceResponse interceptBundle(String url, Map<String, String> requestHeaders) {
        long startNs = System.nanoTime();
        String origin = findHeaderIgnoreCase(requestHeaders, "Origin");

        CachedBundle cached = BUNDLE_CACHE.get(url);
        if (cached != null) {
            PatchLog.i(TAG, "Bundle cache HIT url=" + ReplayBundleRewriter.sanitizeUrlForLog(url)
                    + " patched=" + cached.patched
                    + " bytes=" + cached.bytes.length
                    + " appleVersion=" + cached.appleVersion);
            return buildJsResponse(cached.bytes, cached.upstreamAcao, origin);
        }

        HttpURLConnection conn = null;
        try {
            URL target = new URL(url);
            conn = (HttpURLConnection) target.openConnection();
            conn.setInstanceFollowRedirects(true);
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept-Encoding", "gzip");

            copySafeHeader(requestHeaders, conn, "User-Agent");
            copySafeHeader(requestHeaders, conn, "Accept");
            copySafeHeader(requestHeaders, conn, "Accept-Language");
            copySafeHeader(requestHeaders, conn, "Referer");
            copySafeHeader(requestHeaders, conn, "Origin");

            int status = conn.getResponseCode();
            long fetchMs = (System.nanoTime() - startNs) / 1_000_000L;
            String appleVersion = conn.getHeaderField("x-apple-version-number");
            String etag = conn.getHeaderField("etag");
            String encoding = conn.getContentEncoding();
            String upstreamAcao = conn.getHeaderField("access-control-allow-origin");

            if (status != HttpURLConnection.HTTP_OK) {
                PatchLog.w(TAG, "Upstream bundle HTTP " + status + " in " + fetchMs + "ms; falling back to WebView url="
                        + ReplayBundleRewriter.sanitizeUrlForLog(url));
                return null;
            }

            byte[] rawBytes = readResponseBytes(conn.getInputStream(), encoding);
            String originalJs = new String(rawBytes, StandardCharsets.UTF_8);

            long rewriteStartNs = System.nanoTime();
            ReplayBundleRewriter.RewriteResult result = ReplayBundleRewriter.rewrite(originalJs);
            long rewriteMs = (System.nanoTime() - rewriteStartNs) / 1_000_000L;

            byte[] finalBytes;
            if (result.applied) {
                finalBytes = result.output.getBytes(StandardCharsets.UTF_8);
                PatchLog.i(TAG, "Bundle PATCHED url=" + ReplayBundleRewriter.sanitizeUrlForLog(url)
                        + " appleVersion=" + appleVersion
                        + " etag=" + etag
                        + " encoding=" + encoding
                        + " fetchMs=" + fetchMs
                        + " rewriteMs=" + rewriteMs
                        + " rawBytes=" + rawBytes.length
                        + " patchedBytes=" + finalBytes.length
                        + " " + result.summary());
            } else {
                finalBytes = rawBytes;
                PatchLog.e(TAG, "Bundle rewrite FALLBACK (unpatched) url=" + ReplayBundleRewriter.sanitizeUrlForLog(url)
                        + " appleVersion=" + appleVersion
                        + " etag=" + etag
                        + " fetchMs=" + fetchMs
                        + " rewriteMs=" + rewriteMs
                        + " " + result.summary());
                for (ReplayBundleRewriter.RuleResult failed : result.failedRules()) {
                    PatchLog.e(TAG, "  FAILED rule=" + failed.name
                            + " matches=" + failed.matches
                            + " expectedMin=" + failed.expectedMin);
                }
            }

            CachedBundle entry = new CachedBundle(
                    finalBytes,
                    result.applied,
                    appleVersion,
                    etag,
                    upstreamAcao,
                    result.summary()
            );
            BUNDLE_CACHE.put(url, entry);
            return buildJsResponse(finalBytes, upstreamAcao, origin);
        } catch (Throwable t) {
            long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
            PatchLog.e(TAG, "Bundle intercept failed after " + elapsedMs + "ms; falling back to WebView url="
                    + ReplayBundleRewriter.sanitizeUrlForLog(url), t);
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static WebResourceResponse buildJsResponse(byte[] body, String upstreamAcao, String requestOrigin) {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Content-Type", "application/javascript; charset=utf-8");
        headers.put("Cache-Control", "no-store");
        headers.put("X-Content-Type-Options", "nosniff");
        if (upstreamAcao != null && !upstreamAcao.isEmpty()) {
            headers.put("Access-Control-Allow-Origin", upstreamAcao);
        } else if (isAllowedAppleOrigin(requestOrigin)) {
            headers.put("Access-Control-Allow-Origin", requestOrigin);
            headers.put("Vary", "Origin");
        }
        return new WebResourceResponse(
                "application/javascript",
                "UTF-8",
                200,
                "OK",
                headers,
                new ByteArrayInputStream(body)
        );
    }

    private static boolean isAllowedAppleOrigin(String origin) {
        if (origin == null || origin.isEmpty()) {
            return false;
        }
        try {
            Uri uri = Uri.parse(origin);
            String host = uri.getHost();
            if (host == null) {
                return false;
            }
            String lower = host.toLowerCase(Locale.ROOT);
            return "apple.com".equals(lower) || lower.endsWith(".apple.com");
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void copySafeHeader(Map<String, String> src, HttpURLConnection conn, String name) {
        String value = findHeaderIgnoreCase(src, name);
        if (value != null && !value.isEmpty()) {
            conn.setRequestProperty(name, value);
        }
    }

    private static String findHeaderIgnoreCase(Map<String, String> headers, String target) {
        if (headers == null || headers.isEmpty()) {
            return null;
        }
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            if (entry.getKey() != null && entry.getKey().equalsIgnoreCase(target)) {
                return entry.getValue();
            }
        }
        return null;
    }

    private static byte[] readResponseBytes(InputStream rawStream, String contentEncoding) throws IOException {
        InputStream stream = rawStream;
        if (contentEncoding != null) {
            String lower = contentEncoding.toLowerCase(Locale.ROOT);
            if (lower.contains("gzip")) {
                stream = new GZIPInputStream(rawStream);
            } else if (lower.contains("deflate")) {
                stream = new InflaterInputStream(rawStream);
            }
        }
        try (InputStream in = stream) {
            ByteArrayOutputStream out = new ByteArrayOutputStream(64 * 1024);
            byte[] buf = new byte[16 * 1024];
            int total = 0;
            int n;
            while ((n = in.read(buf)) != -1) {
                total += n;
                if (total > MAX_BUNDLE_BYTES) {
                    throw new IOException("Replay bundle exceeded max size (" + MAX_BUNDLE_BYTES + " bytes)");
                }
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        }
    }

    private static final class ReplayWebViewClient extends WebViewClient {
        private final WebViewClient delegate;

        ReplayWebViewClient(WebViewClient delegate) {
            this.delegate = delegate;
        }

        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            if (request != null && request.getUrl() != null) {
                String method = request.getMethod();
                String url = request.getUrl().toString();
                if ("GET".equalsIgnoreCase(method) && ReplayBundleRewriter.isTargetBundleUrl(url)) {
                    PatchLog.i(TAG, "Intercepting target Replay JS bundle: " + ReplayBundleRewriter.sanitizeUrlForLog(url));
                    WebResourceResponse intercepted = interceptBundle(url, request.getRequestHeaders());
                    if (intercepted != null) {
                        return intercepted;
                    }
                } else if (ReplayBundleRewriter.isReplayAssetUrl(url)) {
                    PatchLog.i(TAG, "Replay Lottie asset request: " + request.getUrl().getPath());
                } else if (Log.isLoggable(TAG, Log.VERBOSE)) {
                    PatchLog.v(TAG, "Req " + method + " " + ReplayBundleRewriter.sanitizeUrlForLog(url));
                }
            }
            return delegate != null
                    ? delegate.shouldInterceptRequest(view, request)
                    : super.shouldInterceptRequest(view, request);
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            if (request != null && request.getUrl() != null) {
                PatchLog.d(TAG, "shouldOverrideUrlLoading url=" + ReplayBundleRewriter.sanitizeUrlForLog(request.getUrl().toString()));
            }
            return delegate != null
                    ? delegate.shouldOverrideUrlLoading(view, request)
                    : super.shouldOverrideUrlLoading(view, request);
        }

        @Override
        @SuppressWarnings("deprecation")
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            PatchLog.d(TAG, "shouldOverrideUrlLoading(legacy) url=" + ReplayBundleRewriter.sanitizeUrlForLog(url));
            return delegate != null
                    ? delegate.shouldOverrideUrlLoading(view, url)
                    : super.shouldOverrideUrlLoading(view, url);
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            PatchLog.i(TAG, "onPageStarted url=" + ReplayBundleRewriter.sanitizeUrlForLog(url));
            if (delegate != null) {
                delegate.onPageStarted(view, url, favicon);
            } else {
                super.onPageStarted(view, url, favicon);
            }
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            PatchLog.i(TAG, "onPageFinished url=" + ReplayBundleRewriter.sanitizeUrlForLog(url));
            if (delegate != null) {
                delegate.onPageFinished(view, url);
            } else {
                super.onPageFinished(view, url);
            }
        }

        @Override
        public void onPageCommitVisible(WebView view, String url) {
            if (delegate != null) {
                delegate.onPageCommitVisible(view, url);
            } else {
                super.onPageCommitVisible(view, url);
            }
        }

        @Override
        public void onLoadResource(WebView view, String url) {
            if (delegate != null) {
                delegate.onLoadResource(view, url);
            } else {
                super.onLoadResource(view, url);
            }
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
            String url = request != null && request.getUrl() != null
                    ? ReplayBundleRewriter.sanitizeUrlForLog(request.getUrl().toString())
                    : "<null>";
            int code = error != null ? error.getErrorCode() : 0;
            CharSequence desc = error != null ? error.getDescription() : "";
            PatchLog.e(TAG, "onReceivedError code=" + code + " desc=" + desc + " url=" + url);
            if (delegate != null) {
                delegate.onReceivedError(view, request, error);
            } else {
                super.onReceivedError(view, request, error);
            }
        }

        @Override
        @SuppressWarnings("deprecation")
        public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
            PatchLog.e(TAG, "onReceivedError(legacy) code=" + errorCode + " desc=" + description
                    + " url=" + ReplayBundleRewriter.sanitizeUrlForLog(failingUrl));
            if (delegate != null) {
                delegate.onReceivedError(view, errorCode, description, failingUrl);
            } else {
                super.onReceivedError(view, errorCode, description, failingUrl);
            }
        }

        @Override
        public void onReceivedHttpError(
                WebView view,
                WebResourceRequest request,
                WebResourceResponse errorResponse
        ) {
            String url = request != null && request.getUrl() != null
                    ? ReplayBundleRewriter.sanitizeUrlForLog(request.getUrl().toString())
                    : "<null>";
            int status = errorResponse != null ? errorResponse.getStatusCode() : 0;
            PatchLog.w(TAG, "onReceivedHttpError status=" + status + " url=" + url);
            if (delegate != null) {
                delegate.onReceivedHttpError(view, request, errorResponse);
            } else {
                super.onReceivedHttpError(view, request, errorResponse);
            }
        }

        @Override
        public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
            PatchLog.e(TAG, "onReceivedSslError error=" + error);
            if (delegate != null) {
                delegate.onReceivedSslError(view, handler, error);
            } else {
                super.onReceivedSslError(view, handler, error);
            }
        }

        @Override
        public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
            if (delegate != null) {
                delegate.doUpdateVisitedHistory(view, url, isReload);
            } else {
                super.doUpdateVisitedHistory(view, url, isReload);
            }
        }

        @Override
        public void onFormResubmission(WebView view, Message dontResend, Message resend) {
            if (delegate != null) {
                delegate.onFormResubmission(view, dontResend, resend);
            } else {
                super.onFormResubmission(view, dontResend, resend);
            }
        }

        @Override
        public void onReceivedClientCertRequest(WebView view, ClientCertRequest request) {
            if (delegate != null) {
                delegate.onReceivedClientCertRequest(view, request);
            } else {
                super.onReceivedClientCertRequest(view, request);
            }
        }

        @Override
        public void onReceivedHttpAuthRequest(WebView view, HttpAuthHandler handler, String host, String realm) {
            if (delegate != null) {
                delegate.onReceivedHttpAuthRequest(view, handler, host, realm);
            } else {
                super.onReceivedHttpAuthRequest(view, handler, host, realm);
            }
        }

        @Override
        public void onReceivedLoginRequest(WebView view, String realm, String account, String args) {
            if (delegate != null) {
                delegate.onReceivedLoginRequest(view, realm, account, args);
            } else {
                super.onReceivedLoginRequest(view, realm, account, args);
            }
        }

        @Override
        public void onScaleChanged(WebView view, float oldScale, float newScale) {
            if (delegate != null) {
                delegate.onScaleChanged(view, oldScale, newScale);
            } else {
                super.onScaleChanged(view, oldScale, newScale);
            }
        }

        @Override
        public void onUnhandledKeyEvent(WebView view, KeyEvent event) {
            if (delegate != null) {
                delegate.onUnhandledKeyEvent(view, event);
            } else {
                super.onUnhandledKeyEvent(view, event);
            }
        }

        @Override
        public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
            PatchLog.e(TAG, "onRenderProcessGone didCrash="
                    + (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && detail != null && detail.didCrash()));
            return delegate != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    ? delegate.onRenderProcessGone(view, detail)
                    : super.onRenderProcessGone(view, detail);
        }

        @Override
        public void onSafeBrowsingHit(
                WebView view,
                WebResourceRequest request,
                int threatType,
                SafeBrowsingResponse callback
        ) {
            if (delegate != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                delegate.onSafeBrowsingHit(view, request, threatType, callback);
            } else {
                super.onSafeBrowsingHit(view, request, threatType, callback);
            }
        }
    }

    private static final class ReplayWebChromeClient extends WebChromeClient {
        private final WebChromeClient delegate;

        ReplayWebChromeClient(WebChromeClient delegate) {
            this.delegate = delegate;
        }

        @Override
        public boolean onConsoleMessage(ConsoleMessage cm) {
            if (cm != null) {
                String msg = cm.message();
                String src = cm.sourceId();
                if (src != null) {
                    int slash = src.lastIndexOf('/');
                    if (slash >= 0 && slash + 1 < src.length()) {
                        src = src.substring(slash + 1);
                    }
                }
                String formatted = "JS [" + cm.messageLevel() + "] " + src + ":" + cm.lineNumber() + " " + msg;
                ConsoleMessage.MessageLevel level = cm.messageLevel();
                if (level == ConsoleMessage.MessageLevel.ERROR) {
                    Log.e(TAG, formatted);
                } else if (level == ConsoleMessage.MessageLevel.WARNING) {
                    Log.w(TAG, formatted);
                } else if (msg != null && (msg.contains("[VoidhackReplay25]")
                        || msg.contains("HighlightsService")
                        || msg.contains("LottieSlide")
                        || msg.contains("VideoShare"))) {
                    Log.i(TAG, formatted);
                } else {
                    Log.d(TAG, formatted);
                }
            }
            return delegate != null ? delegate.onConsoleMessage(cm) : true;
        }

        @Override
        public Bitmap getDefaultVideoPoster() {
            return delegate != null ? delegate.getDefaultVideoPoster() : super.getDefaultVideoPoster();
        }

        @Override
        public void onProgressChanged(WebView view, int newProgress) {
            if (delegate != null) {
                delegate.onProgressChanged(view, newProgress);
            } else {
                super.onProgressChanged(view, newProgress);
            }
        }

        @Override
        public void onReceivedTitle(WebView view, String title) {
            if (delegate != null) {
                delegate.onReceivedTitle(view, title);
            } else {
                super.onReceivedTitle(view, title);
            }
        }

        @Override
        public void onShowCustomView(View view, CustomViewCallback callback) {
            if (delegate != null) {
                delegate.onShowCustomView(view, callback);
            } else {
                super.onShowCustomView(view, callback);
            }
        }

        @Override
        public void onHideCustomView() {
            if (delegate != null) {
                delegate.onHideCustomView();
            } else {
                super.onHideCustomView();
            }
        }

        @Override
        public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
            return delegate != null
                    ? delegate.onJsAlert(view, url, message, result)
                    : super.onJsAlert(view, url, message, result);
        }

        @Override
        public boolean onJsConfirm(WebView view, String url, String message, JsResult result) {
            return delegate != null
                    ? delegate.onJsConfirm(view, url, message, result)
                    : super.onJsConfirm(view, url, message, result);
        }

        @Override
        public boolean onJsPrompt(
                WebView view,
                String url,
                String message,
                String defaultValue,
                JsPromptResult result
        ) {
            return delegate != null
                    ? delegate.onJsPrompt(view, url, message, defaultValue, result)
                    : super.onJsPrompt(view, url, message, defaultValue, result);
        }

        @Override
        public void onPermissionRequest(PermissionRequest request) {
            if (delegate != null) {
                delegate.onPermissionRequest(request);
            } else {
                super.onPermissionRequest(request);
            }
        }

        @Override
        public boolean onShowFileChooser(
                WebView webView,
                ValueCallback<Uri[]> filePathCallback,
                FileChooserParams fileChooserParams
        ) {
            return delegate != null
                    ? delegate.onShowFileChooser(webView, filePathCallback, fileChooserParams)
                    : super.onShowFileChooser(webView, filePathCallback, fileChooserParams);
        }

        @Override
        public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
            return delegate != null
                    ? delegate.onCreateWindow(view, isDialog, isUserGesture, resultMsg)
                    : super.onCreateWindow(view, isDialog, isUserGesture, resultMsg);
        }

        @Override
        public void onCloseWindow(WebView window) {
            if (delegate != null) {
                delegate.onCloseWindow(window);
            } else {
                super.onCloseWindow(window);
            }
        }
    }
}
