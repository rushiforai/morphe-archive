package app.archivetune.microg.extension;

import android.accounts.AccountManager;
import android.accounts.AuthenticatorDescription;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.webkit.WebView;
import android.widget.Toast;

import java.io.UnsupportedEncodingException;
import java.lang.ref.WeakReference;
import java.net.URLEncoder;

/**
 * Glue between ArchiveTune's login screen and microG (GmsCore).
 *
 * Flow: the login screen's WebView is handed to {@link #loadLogin}. {@link MicroGLoginActivity} lets the
 * user pick a microG account and asks microG for a "weblogin:" token. For that token type microG returns
 * a sign-in URL (the same mechanism Google apps use to open a signed-in WebView). Loading it signs the
 * WebView in with real cookies, after which ArchiveTune's own login pipeline takes over unchanged.
 *
 * Nothing here logs the sign-in URL: it contains a one-time credential.
 */
public final class MicroGAuth {
    static final String TAG = "ATMicroG";

    private static final String LANDING_URL = "https://music.youtube.com/";

    private static final String[] MICROG_PACKAGES = {
            "app.revanced.android.gms",
            "app.morphe.android.gms",
    };

    private static volatile WeakReference<WebView> pendingWebView = new WeakReference<>(null);
    private static volatile String pendingOriginalUrl;
    private static volatile String pendingContinueUrl = LANDING_URL;
    private static volatile String cachedAccountType;

    private MicroGAuth() {
    }

    /**
     * Token types to try, in order. The first mirrors what Google's own apps request for YouTube;
     * the second is the plain form microG itself uses. Both continue to the page the app asked for.
     */
    static String[] webLoginServices() {
        String target = pendingContinueUrl;
        String continueUrl;
        try {
            continueUrl = URLEncoder.encode(target, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            continueUrl = target;
        }
        return new String[]{
                "weblogin:service=youtube&continue=" + continueUrl,
                "weblogin:continue=" + continueUrl,
        };
    }

    // ------------------------------------------------------------------------------------------
    // Hook: replaces `webView.loadUrl(googleSignInUrl)` on ArchiveTune's login screen.
    // ------------------------------------------------------------------------------------------

    public static void loadLogin(WebView webView, String originalUrl) {
        Context context = webView.getContext();
        if (findAccountType(context) == null) {
            Toast.makeText(context, "microG not found. Using Google web sign-in.", Toast.LENGTH_LONG).show();
            webView.loadUrl(originalUrl);
            return;
        }
        pendingWebView = new WeakReference<>(webView);
        pendingOriginalUrl = originalUrl;
        pendingContinueUrl = continueTargetFor(originalUrl);

        if (AutoRelogin.tryStart(context, originalUrl, findAccountType(context))) return;
        startPicker(context);
    }

    /** Shows microG's account picker for the pending login. */
    static void startPicker(Context context) {
        Intent intent = new Intent(context, MicroGLoginActivity.class);
        if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    /**
     * True when ArchiveTune opened the login screen to refresh an expired session for a specific page (a song),
     * rather than because the user tapped Login. Recovery starts on a YouTube page; a normal login starts on
     * Google's sign-in page.
     */
    static boolean isLoginRecovery(String originalUrl) {
        try {
            if (originalUrl == null) return false;
            String host = Uri.parse(originalUrl).getHost();
            return host != null && !host.equalsIgnoreCase("accounts.google.com") && isYouTubeHttps(originalUrl);
        } catch (Throwable t) {
            return false;
        }
    }

    /** microG produced a sign-in URL: load it so the WebView becomes signed in. */
    static void onWebLoginUrl(String url) {
        WebView webView = pendingWebView.get();
        if (webView == null) {
            Log.w(TAG, "Login WebView is gone");
            return;
        }
        Log.i(TAG, "loading microG sign-in url (length " + url.length() + ")");
        webView.post(() -> webView.loadUrl(url));
    }

    /** microG could not sign in (declined, unsupported, cancelled): fall back to the original Google page. */
    static void onWebLoginFailed(Context context, String reason) {
        Log.w(TAG, "microG sign-in failed: " + reason);
        Toast.makeText(context, "microG sign-in failed (" + reason + "). Using Google web sign-in.",
                Toast.LENGTH_LONG).show();
        WebView webView = pendingWebView.get();
        String original = pendingOriginalUrl;
        if (webView != null && original != null) {
            webView.post(() -> webView.loadUrl(original));
        }
    }

    /** The account picker was dismissed: show the original page so the screen is not left blank. */
    static void onPickerDismissed() {
        WebView webView = pendingWebView.get();
        String original = pendingOriginalUrl;
        if (webView != null && original != null) {
            StatusMessages.show(StatusMessages.GOOGLE_PAGE);
            webView.post(() -> webView.loadUrl(original));
        }
    }

    /**
     * Where to land after signing in. ArchiveTune opens the login screen either with Google's sign-in page
     * (normal login) or with a YouTube page that needs a fresh login (login recovery for a specific song).
     * Keep that destination: the sign-in page's own "continue" target, or the YouTube page itself.
     * Anything else lands on YouTube Music.
     */
    static String continueTargetFor(String originalUrl) {
        try {
            if (originalUrl == null) return LANDING_URL;
            Uri uri = Uri.parse(originalUrl);
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase();
            if (host.equals("accounts.google.com")) {
                String target = uri.getQueryParameter("continue");
                return isYouTubeHttps(target) ? target : LANDING_URL;
            }
            return isYouTubeHttps(originalUrl) ? originalUrl : LANDING_URL;
        } catch (Throwable t) {
            return LANDING_URL;
        }
    }

    private static boolean isYouTubeHttps(String url) {
        if (url == null) return false;
        Uri uri = Uri.parse(url);
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase();
        return "https".equalsIgnoreCase(uri.getScheme())
                && (host.equals("youtube.com") || host.endsWith(".youtube.com"));
    }

    /** Finds the account type owned by an installed microG package, or null if none is visible. */
    static String findAccountType(Context context) {
        if (cachedAccountType != null) return cachedAccountType;
        if (context == null) return null;

        for (AuthenticatorDescription description : AccountManager.get(context).getAuthenticatorTypes()) {
            for (String microGPackage : MICROG_PACKAGES) {
                if (microGPackage.equals(description.packageName)) {
                    cachedAccountType = description.type;
                    return cachedAccountType;
                }
            }
        }
        return null;
    }
}
