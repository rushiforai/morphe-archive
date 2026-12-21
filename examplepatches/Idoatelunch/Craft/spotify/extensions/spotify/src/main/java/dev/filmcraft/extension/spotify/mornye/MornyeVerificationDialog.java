package dev.filmcraft.extension.spotify.mornye;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONObject;

/**
 * Visible user-facing verification dialog matching Mornye's pending-auth flow
 * ({@code mornye://session-grant} and OAuth callback schemes) without claiming
 * global {@code mornye://} intent filters in Spotify's manifest.
 *
 * <p>Users complete any provider verification directly in the visible WebView
 * or their system browser and paste back the callback link. No scripts are
 * injected, no browser headers or user agents are altered, and callback grants,
 * codes, and state nonces are never logged.
 */
public final class MornyeVerificationDialog {
    private static final String TAG = "FilmCraftMornye";

    private static final int BG = Color.parseColor("#121212");
    private static final int CARD = Color.parseColor("#1E1E1E");
    private static final int PILL = Color.parseColor("#2E2E2E");
    private static final int ACCENT = Color.parseColor("#1DB954");
    private static final int TEXT = Color.parseColor("#FFFFFF");
    private static final int MUTED = Color.parseColor("#B3B3B3");
    private static final int DANGER = Color.parseColor("#E5534B");

    private static final int MAX_STATE_LEN = 4096;
    private static final int MAX_SECRET_LEN = 16384;

    private static final Pattern GRANT_REGEX = Pattern.compile("(?:^|[?&#\\s])grant=([^&#\\s]+)");
    private static final Pattern CODE_REGEX = Pattern.compile("(?:^|[?&#\\s])code=([^&#\\s]+)");
    private static final Pattern STATE_REGEX = Pattern.compile("(?:^|[?&#\\s])state=([^&#\\s]+)");

    private static final Set<String> ACTIVE_EXTENSIONS = ConcurrentHashMap.newKeySet();

    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "FilmCraftMornye-Verify");
        t.setDaemon(true);
        return t;
    });

    public interface Callback {
        void onCompleted(boolean verified, String message);
    }

    static final class ParsedCallback {
        final String secret;
        final String state;
        final boolean sessionGrant;

        ParsedCallback(String secret, String state, boolean sessionGrant) {
            this.secret = secret;
            this.state = state;
            this.sessionGrant = sessionGrant;
        }
    }

    private final Activity activity;
    private final Context appContext;
    private final String extensionId;
    private final String extensionKey;
    private final Callback callback;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final AtomicBoolean finished = new AtomicBoolean(false);
    private final AtomicBoolean submitting = new AtomicBoolean(false);

    private AlertDialog dialog;
    private TextView statusView;
    private ProgressBar progressBar;
    private LinearLayout webHost;
    private LinearLayout actionRow;
    private WebView webView;
    private Button browserButton;
    private Button copyButton;
    private Button pasteButton;

    private String authUrl = "";
    private String callbackUrl = "";
    private String expectedScheme = "mornye";
    private String expectedHost = "session-grant";
    private String expectedState = "";

    private MornyeVerificationDialog(Activity activity, String extensionId, Callback callback) {
        this.activity = activity;
        this.appContext = activity.getApplicationContext();
        this.extensionId = extensionId.trim();
        this.extensionKey = this.extensionId.toLowerCase(Locale.US);
        this.callback = callback;
    }

    public static boolean isShowingFor(String extensionId) {
        if (extensionId == null) return false;
        return ACTIVE_EXTENSIONS.contains(extensionId.trim().toLowerCase(Locale.US));
    }

    public static boolean show(Activity activity, String extensionId, Callback callback) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return false;
        }
        String normalized = extensionId == null ? "" : extensionId.trim();
        if (normalized.isEmpty()) {
            return false;
        }
        String key = normalized.toLowerCase(Locale.US);
        if (!ACTIVE_EXTENSIONS.add(key)) {
            return false;
        }
        MornyeVerificationDialog instance = new MornyeVerificationDialog(activity, normalized, callback);
        instance.start();
        return true;
    }

    private void start() {
        main.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                finish(false, "No active screen available for verification.");
                return;
            }
            if (!buildAndShowShell()) {
                finish(false, "Could not open verification dialog.");
                return;
            }
            fetchPendingChallenge();
        });
    }

    private boolean buildAndShowShell() {
        try {
            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(BG);
            root.setPadding(dp(14), dp(12), dp(14), dp(10));

            TextView title = text("Verify " + extensionId, 17, TEXT, true);
            root.addView(title);

            TextView sub = text(
                    "Complete the provider's verification below, or open it in your browser and paste the callback link.",
                    11, MUTED, false);
            sub.setPadding(0, dp(2), 0, dp(6));
            root.addView(sub);

            statusView = text("Requesting verification challenge...", 11, ACCENT, false);
            statusView.setPadding(0, 0, 0, dp(6));
            root.addView(statusView);

            progressBar = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
            progressBar.setMax(100);
            progressBar.setIndeterminate(true);
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(4));
            plp.bottomMargin = dp(6);
            progressBar.setLayoutParams(plp);
            root.addView(progressBar);

            webHost = new LinearLayout(activity);
            webHost.setOrientation(LinearLayout.VERTICAL);
            webHost.setBackground(roundRect(CARD, 10));
            DisplayMetrics dm = activity.getResources().getDisplayMetrics();
            int webHeight = Math.min(dp(420), Math.max(dp(260), (int) (dm.heightPixels * 0.52f)));
            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, webHeight);
            webHost.setLayoutParams(wlp);
            TextView loadingHint = text("Preparing verification page...", 12, MUTED, false);
            loadingHint.setGravity(Gravity.CENTER);
            loadingHint.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            webHost.addView(loadingHint);
            root.addView(webHost);

            actionRow = new LinearLayout(activity);
            actionRow.setOrientation(LinearLayout.HORIZONTAL);
            actionRow.setPadding(0, dp(8), 0, 0);
            browserButton = pillButton("Open Browser", PILL, TEXT, v -> openInBrowser());
            copyButton = pillButton("Copy Link", PILL, TEXT, v -> copyAuthLink());
            pasteButton = pillButton("Paste Callback", ACCENT, Color.BLACK, v -> handlePasteCallback());
            browserButton.setEnabled(false);
            copyButton.setEnabled(false);
            pasteButton.setEnabled(false);
            actionRow.addView(browserButton);
            actionRow.addView(spacerW(6));
            actionRow.addView(copyButton);
            actionRow.addView(spacerW(6));
            actionRow.addView(pasteButton);
            root.addView(actionRow);

            dialog = new AlertDialog.Builder(activity, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
                    .setView(root)
                    .setNegativeButton("Cancel", (d, w) -> finish(false, "Verification cancelled for '" + extensionId + "'."))
                    .create();
            dialog.setCanceledOnTouchOutside(false);
            dialog.setOnDismissListener(d -> {
                destroyWebView();
                if (!finished.get()) {
                    finish(false, "Verification cancelled for '" + extensionId + "'.");
                }
            });
            dialog.show();
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Failed to show verification dialog for " + extensionId, t);
            return false;
        }
    }

    private void fetchPendingChallenge() {
        IO.execute(() -> {
            MornyeDownloadManager manager = MornyeDownloadManager.get(appContext);
            if (!manager.ensureEngineInitialized()) {
                main.post(() -> showErrorAndClose(
                        "Mornye engine unavailable: " + manager.getLastEngineError()));
                return;
            }
            String raw = MornyeNative.getExtensionPendingAuth(extensionId);
            try {
                JSONObject obj = new JSONObject(raw);
                if (!obj.optBoolean("ok", false)) {
                    String err = obj.optString("error", "Could not request verification challenge");
                    main.post(() -> showErrorAndClose(err));
                    return;
                }
                JSONObject data = obj.optJSONObject("data");
                JSONObject pending = data != null ? data.optJSONObject("pending") : null;
                if (pending == null) {
                    main.post(() -> showErrorAndClose(
                            "No verification challenge is currently required for '" + extensionId + "'."));
                    return;
                }
                String url = pending.optString("auth_url", "").trim();
                String cb = pending.optString("callback_url", "").trim();
                String state = pending.optString("state", "").trim();
                if (!isSafeWebUrl(url)) {
                    main.post(() -> showErrorAndClose(
                            "Provider returned an unsupported verification URL scheme (HTTPS required)."));
                    return;
                }
                main.post(() -> onChallengeReady(url, cb, state));
            } catch (Throwable t) {
                Log.w(TAG, "Failed parsing pending auth for " + extensionId, t);
                main.post(() -> showErrorAndClose("Invalid verification response from provider."));
            }
        });
    }

    private void onChallengeReady(String url, String cb, String state) {
        if (finished.get() || activity.isFinishing() || activity.isDestroyed()) return;
        this.authUrl = url;
        this.callbackUrl = cb;
        if (!cb.isEmpty()) {
            Uri cbUri = Uri.parse(cb);
            if (cbUri.getScheme() != null && !cbUri.getScheme().trim().isEmpty()) {
                this.expectedScheme = cbUri.getScheme().trim().toLowerCase(Locale.US);
            }
            if (cbUri.getHost() != null && !cbUri.getHost().trim().isEmpty()) {
                this.expectedHost = cbUri.getHost().trim().toLowerCase(Locale.US);
            }
        }
        String resolvedState = !state.isEmpty() ? state : extractExpectedState(url, cb);
        this.expectedState = resolvedState != null ? resolvedState : "";

        browserButton.setEnabled(true);
        copyButton.setEnabled(true);
        pasteButton.setEnabled(true);

        Log.i(TAG, "Opening visible verification UI for " + extensionId
                + " (callbackScheme=" + expectedScheme + ")");
        mountWebViewOrFallback();
    }

    private void mountWebViewOrFallback() {
        webHost.removeAllViews();
        try {
            WebView wv = new WebView(activity);
            wv.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            WebSettings settings = wv.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            settings.setAllowFileAccess(false);
            settings.setAllowContentAccess(false);
            settings.setAllowFileAccessFromFileURLs(false);
            settings.setAllowUniversalAccessFromFileURLs(false);
            settings.setSaveFormData(false);
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
            settings.setSupportMultipleWindows(false);

            CookieManager cookies = CookieManager.getInstance();
            cookies.setAcceptCookie(true);
            cookies.setAcceptThirdPartyCookies(wv, true);

            wv.setWebChromeClient(new WebChromeClient() {
                @Override
                public void onProgressChanged(WebView view, int newProgress) {
                    if (progressBar == null || submitting.get()) return;
                    progressBar.setIndeterminate(false);
                    progressBar.setProgress(Math.max(0, Math.min(100, newProgress)));
                    progressBar.setVisibility(newProgress >= 100 ? View.INVISIBLE : View.VISIBLE);
                }
            });

            wv.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                    if (request == null || request.getUrl() == null) return false;
                    return handleNavigation(request.getUrl());
                }

                @SuppressWarnings("deprecation")
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    if (url == null) return false;
                    return handleNavigation(Uri.parse(url));
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    if (!submitting.get() && statusView != null && statusView.getCurrentTextColor() != DANGER) {
                        statusView.setText("Complete verification below. This dialog closes automatically when done.");
                        statusView.setTextColor(MUTED);
                    }
                }

                @Override
                public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                    if (request != null && request.isForMainFrame() && !submitting.get() && statusView != null) {
                        statusView.setText("Page error in WebView. Try \"Open Browser\" and then \"Paste Callback\".");
                        statusView.setTextColor(DANGER);
                    }
                }
            });

            webView = wv;
            webHost.addView(wv);
            statusView.setText("Loading verification page...");
            statusView.setTextColor(ACCENT);
            wv.loadUrl(authUrl);
        } catch (Throwable t) {
            Log.w(TAG, "WebView unavailable for verification; using browser fallback", t);
            progressBar.setVisibility(View.INVISIBLE);
            statusView.setText("In-app WebView unavailable. Tap \"Open Browser\", finish verification, then tap \"Paste Callback\".");
            statusView.setTextColor(DANGER);
            TextView fallback = text(
                    "Open the verification page in your system browser. When it finishes and attempts to open a "
                            + expectedScheme + ":// link, copy that link and tap \"Paste Callback\" below.",
                    12, TEXT, false);
            fallback.setPadding(dp(14), dp(14), dp(14), dp(14));
            webHost.addView(fallback);
        }
    }

    private boolean handleNavigation(Uri uri) {
        String scheme = uri.getScheme();
        if (scheme == null) return false;
        String lowerScheme = scheme.toLowerCase(Locale.US);
        if ("https".equals(lowerScheme) || "http".equals(lowerScheme)) {
            return false;
        }
        String raw = uri.toString();
        ParsedCallback parsed = parseCallbackUri(uri, expectedScheme, expectedHost);
        if (parsed != null) {
            Log.i(TAG, "Intercepted verification callback for " + extensionId
                    + " (scheme=" + lowerScheme + ", sessionGrant=" + parsed.sessionGrant + ")");
            submitCallback(parsed);
            return true;
        }
        if ("mornye".equals(lowerScheme) || expectedScheme.equals(lowerScheme)) {
            statusView.setText("Callback link was missing required verification parameters.");
            statusView.setTextColor(DANGER);
            return true;
        }
        // Ignore unknown non-HTTP schemes inside WebView so it doesn't show ERR_UNKNOWN_URL_SCHEME.
        Log.w(TAG, "Blocked unexpected non-HTTP redirect scheme inside verification WebView: " + lowerScheme);
        return !raw.isEmpty();
    }

    private void openInBrowser() {
        if (authUrl.isEmpty()) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(authUrl));
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
            activity.startActivity(intent);
            setStatus("Opened in browser. After verifying, copy the " + expectedScheme + ":// link and tap \"Paste Callback\".", MUTED);
        } catch (Throwable t) {
            setStatus("Could not open browser. Use \"Copy Link\" and open it manually.", DANGER);
        }
    }

    private void copyAuthLink() {
        if (authUrl.isEmpty()) return;
        try {
            ClipboardManager cm = (ClipboardManager) appContext.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Mornye verification URL", authUrl));
                setStatus("Verification link copied to clipboard.", ACCENT);
            }
        } catch (Throwable t) {
            setStatus("Could not copy link to clipboard.", DANGER);
        }
    }

    private void handlePasteCallback() {
        if (submitting.get()) return;
        String clipboardText = "";
        try {
            ClipboardManager cm = (ClipboardManager) appContext.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null
                    && cm.getPrimaryClip().getItemCount() > 0) {
                CharSequence cs = cm.getPrimaryClip().getItemAt(0).coerceToText(appContext);
                if (cs != null) clipboardText = cs.toString().trim();
            }
        } catch (Throwable ignored) {
        }
        ParsedCallback fromClip = parseCallbackForPaste(clipboardText, expectedScheme, expectedHost);
        if (fromClip != null) {
            submitCallback(fromClip);
            return;
        }
        EditText input = new EditText(activity);
        input.setHint(expectedScheme + "://" + expectedHost + "?grant=...&state=...");
        input.setTextColor(TEXT);
        input.setHintTextColor(MUTED);
        input.setSingleLine(false);
        input.setMaxLines(4);
        new AlertDialog.Builder(activity, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
                .setTitle("Paste Verification Callback")
                .setMessage("Paste the " + expectedScheme + ":// callback URL produced after verification.")
                .setView(input)
                .setPositiveButton("Submit", (d, w) -> {
                    String pasted = input.getText().toString().trim();
                    ParsedCallback parsed = parseCallbackForPaste(pasted, expectedScheme, expectedHost);
                    if (parsed == null) {
                        setStatus("Clipboard/input did not contain a valid verification callback link.", DANGER);
                        return;
                    }
                    submitCallback(parsed);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void submitCallback(ParsedCallback parsed) {
        if (finished.get()) return;
        if (!expectedState.isEmpty() && !constantTimeEquals(parsed.state, expectedState)) {
            setStatus("Callback state did not match this verification session. Try again or tap Cancel.", DANGER);
            return;
        }
        if (!submitting.compareAndSet(false, true)) return;

        setStatus("Completing verification with " + extensionId + "...", ACCENT);
        progressBar.setIndeterminate(true);
        progressBar.setVisibility(View.VISIBLE);
        browserButton.setEnabled(false);
        copyButton.setEnabled(false);
        pasteButton.setEnabled(false);

        IO.execute(() -> {
            String raw = MornyeNative.completeAuthCallback(
                    extensionId,
                    parsed.state,
                    parsed.secret,
                    parsed.sessionGrant
            );
            try {
                JSONObject obj = new JSONObject(raw);
                if (obj.optBoolean("ok", false)) {
                    Log.i(TAG, "Verification grant completed for " + extensionId);
                    main.post(() -> finish(true, "Verified " + extensionId + "."));
                } else {
                    String err = obj.optString("error", "Verification failed.");
                    Log.w(TAG, "Verification grant rejected for " + extensionId + ": " + err);
                    main.post(() -> {
                        submitting.set(false);
                        progressBar.setVisibility(View.INVISIBLE);
                        browserButton.setEnabled(!authUrl.isEmpty());
                        copyButton.setEnabled(!authUrl.isEmpty());
                        pasteButton.setEnabled(!authUrl.isEmpty());
                        setStatus(err, DANGER);
                    });
                }
            } catch (Throwable t) {
                Log.w(TAG, "Failed parsing verification completion for " + extensionId, t);
                main.post(() -> {
                    submitting.set(false);
                    progressBar.setVisibility(View.INVISIBLE);
                    browserButton.setEnabled(!authUrl.isEmpty());
                    copyButton.setEnabled(!authUrl.isEmpty());
                    pasteButton.setEnabled(!authUrl.isEmpty());
                    setStatus("Unexpected error completing verification.", DANGER);
                });
            }
        });
    }

    private void showErrorAndClose(String message) {
        if (progressBar != null) progressBar.setVisibility(View.INVISIBLE);
        setStatus(message, DANGER);
        Log.w(TAG, "Verification unavailable for " + extensionId + ": " + message);
        finish(false, message);
    }

    private void finish(boolean verified, String message) {
        if (!finished.compareAndSet(false, true)) return;
        ACTIVE_EXTENSIONS.remove(extensionKey);
        destroyWebView();
        AlertDialog d = dialog;
        dialog = null;
        if (d != null && d.isShowing() && !activity.isFinishing() && !activity.isDestroyed()) {
            try {
                d.dismiss();
            } catch (Throwable ignored) {
            }
        }
        if (callback != null) {
            try {
                callback.onCompleted(verified, message);
            } catch (Throwable t) {
                Log.w(TAG, "Verification callback listener failed", t);
            }
        }
    }

    private void destroyWebView() {
        WebView wv = webView;
        webView = null;
        if (wv == null) return;
        try {
            wv.stopLoading();
            wv.loadUrl("about:blank");
            if (wv.getParent() instanceof ViewGroup) {
                ((ViewGroup) wv.getParent()).removeView(wv);
            }
            wv.removeAllViews();
            wv.destroy();
        } catch (Throwable ignored) {
        }
    }

    private void setStatus(String text, int color) {
        if (statusView == null) return;
        statusView.setText(text);
        statusView.setTextColor(color);
    }

    static boolean isSafeWebUrl(String raw) {
        if (raw == null) return false;
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return false;
        Uri uri = Uri.parse(trimmed);
        String scheme = uri.getScheme();
        String host = uri.getHost();
        return "https".equalsIgnoreCase(scheme) && host != null && !host.trim().isEmpty();
    }

    static ParsedCallback parseCallbackUri(Uri uri, String expectedScheme, String expectedHost) {
        if (uri == null) return null;
        String scheme = uri.getScheme();
        if (scheme == null) return null;
        String lowerScheme = scheme.toLowerCase(Locale.US);
        if ("http".equals(lowerScheme) || "https".equals(lowerScheme)) return null;

        boolean schemeAllowed = "mornye".equals(lowerScheme)
                || (expectedScheme != null && !expectedScheme.isEmpty()
                && expectedScheme.equalsIgnoreCase(lowerScheme));
        if (!schemeAllowed) return null;

        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.US);
        boolean isSessionGrant;
        if ("session-grant".equals(host)
                || (expectedHost != null && "session-grant".equalsIgnoreCase(expectedHost)
                && expectedHost.equalsIgnoreCase(host))) {
            isSessionGrant = true;
        } else if ("callback".equals(host) || "spotify-callback".equals(host)) {
            isSessionGrant = false;
        } else {
            isSessionGrant = nonEmpty(uri.getQueryParameter("grant")) != null
                    || "session-grant".equalsIgnoreCase(expectedHost);
        }

        String secret = isSessionGrant
                ? firstNonEmpty(uri.getQueryParameter("grant"), uri.getQueryParameter("code"))
                : nonEmpty(uri.getQueryParameter("code"));
        String state = nonEmpty(uri.getQueryParameter("state"));
        if (secret == null || state == null) return null;
        if (state.length() > MAX_STATE_LEN || secret.length() > MAX_SECRET_LEN) return null;
        return new ParsedCallback(secret, state, isSessionGrant);
    }

    static ParsedCallback parseCallbackForPaste(String text, String expectedScheme, String expectedHost) {
        return parseCallbackForPaste(text, expectedScheme, expectedHost, 0);
    }

    private static ParsedCallback parseCallbackForPaste(
            String text,
            String expectedScheme,
            String expectedHost,
            int depth
    ) {
        if (depth > 3 || text == null) return null;
        String trimmed = text.trim();
        if (trimmed.isEmpty()) return null;

        try {
            Uri uri = Uri.parse(trimmed);
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.US);
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.US);
            if (!scheme.isEmpty() && !"http".equals(scheme) && !"https".equals(scheme)) {
                ParsedCallback direct = parseCallbackUri(uri, expectedScheme, expectedHost);
                if (direct != null) return direct;
            }
            String grantParam = nonEmpty(uri.getQueryParameter("grant"));
            String codeParam = nonEmpty(uri.getQueryParameter("code"));
            String stateParam = nonEmpty(uri.getQueryParameter("state"));
            String nestedCb = nonEmpty(uri.getQueryParameter("cb"));
            if (grantParam == null && codeParam == null && nestedCb != null) {
                ParsedCallback nested = parseCallbackForPaste(nestedCb, expectedScheme, expectedHost, depth + 1);
                if (nested != null) return nested;
            }
            if (stateParam != null && (grantParam != null || codeParam != null)) {
                boolean isSessionGrant = "session-grant".equals(host)
                        || grantParam != null
                        || "session-grant".equalsIgnoreCase(expectedHost);
                String secret = isSessionGrant ? firstNonEmpty(grantParam, codeParam) : codeParam;
                if (secret != null && stateParam.length() <= MAX_STATE_LEN && secret.length() <= MAX_SECRET_LEN) {
                    return new ParsedCallback(secret, stateParam, isSessionGrant);
                }
            }
        } catch (Throwable ignored) {
        }

        String grant = decodedMatch(trimmed, GRANT_REGEX);
        String code = decodedMatch(trimmed, CODE_REGEX);
        String state = decodedMatch(trimmed, STATE_REGEX);
        if (state == null || (grant == null && code == null)) return null;
        boolean isSessionGrant = grant != null || "session-grant".equalsIgnoreCase(expectedHost);
        String secret = isSessionGrant ? firstNonEmpty(grant, code) : code;
        if (secret == null || state.length() > MAX_STATE_LEN || secret.length() > MAX_SECRET_LEN) return null;
        return new ParsedCallback(secret, state, isSessionGrant);
    }

    static String extractExpectedState(String authUrl, String callbackUrl) {
        String fromCb = extractStateFromUri(callbackUrl, 0);
        if (fromCb != null) return fromCb;
        return extractStateFromUri(authUrl, 0);
    }

    private static String extractStateFromUri(String raw, int depth) {
        if (depth > 3 || raw == null || raw.trim().isEmpty()) return null;
        try {
            Uri uri = Uri.parse(raw.trim());
            String direct = nonEmpty(uri.getQueryParameter("state"));
            if (direct != null) return direct;
            String[] nestedKeys = { "cb", "callback", "callback_url", "redirect_uri" };
            for (String key : nestedKeys) {
                String nested = nonEmpty(uri.getQueryParameter(key));
                if (nested == null) continue;
                String found = extractStateFromUri(nested, depth + 1);
                if (found != null) return found;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null) return false;
        return MessageDigest.isEqual(
                a.getBytes(StandardCharsets.UTF_8),
                b.getBytes(StandardCharsets.UTF_8)
        );
    }

    private static String decodedMatch(String input, Pattern pattern) {
        Matcher m = pattern.matcher(input);
        if (!m.find()) return null;
        String value = nonEmpty(m.group(1));
        if (value == null) return null;
        try {
            return nonEmpty(Uri.decode(value));
        } catch (Throwable t) {
            return null;
        }
    }

    private static String firstNonEmpty(String a, String b) {
        String na = nonEmpty(a);
        return na != null ? na : nonEmpty(b);
    }

    private static String nonEmpty(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private TextView text(String content, int sp, int color, boolean bold) {
        TextView tv = new TextView(activity);
        tv.setText(content);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        if (bold) tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
        return tv;
    }

    private Button pillButton(String label, int bgColor, int fgColor, View.OnClickListener onClick) {
        Button b = new Button(activity);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(fgColor);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        b.setBackground(roundRect(bgColor, 16));
        b.setPadding(dp(10), dp(4), dp(10), dp(4));
        b.setMinimumHeight(dp(34));
        b.setMinHeight(dp(34));
        b.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (onClick != null) b.setOnClickListener(onClick);
        return b;
    }

    private GradientDrawable roundRect(int color, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    private View spacerW(int widthDp) {
        View v = new View(activity);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(widthDp), 1));
        return v;
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, activity.getResources().getDisplayMetrics()));
    }
}
