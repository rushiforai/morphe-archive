package widgetify.extension;

import android.net.http.SslError;
import android.os.Build;
import android.webkit.GeolocationPermissions;
import android.webkit.PermissionRequest;
import android.webkit.SslErrorHandler;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Toast;

/** Strict opt-in policy; do not make security decisions using URL matching. */
public final class SecureWebView {
    private SecureWebView() {}

    public static void clearSsl(WebView view) {
        if (view == null) return;
        try { view.clearSslPreferences(); event("ssl_preferences_cleared"); }
        catch (RuntimeException ex) { event("ssl_preferences_clear_failed"); }
    }

    public static void rejectSsl(WebView view, SslErrorHandler handler, SslError error) {
        // Resolve exactly once, before optional UI/diagnostic work. No proceed path.
        if (handler == null) { event("ssl_handler_missing"); return; }
        handler.cancel();
        int code = -1;
        boolean match = false;
        try {
            if (error != null) {
                code = error.getPrimaryError();
                String failed = error.getUrl();
                String current = view == null ? null : view.getUrl();
                String original = view == null ? null : view.getOriginalUrl();
                match = failed != null && !failed.isEmpty() && (failed.equals(current) || failed.equals(original));
            }
        } catch (RuntimeException ignored) { }
        // SSL callback has no isForMainFrame. Match is a hint only, not a trust rule.
        event("ssl_cancelled code=" + code + " scope=" + (match ? "page_url_match" : "other_or_unknown"));
        try {
            if (match && view != null && view.isShown() && view.hasWindowFocus())
                Toast.makeText(view.getContext(), "Secure WebView: invalid TLS certificate. Connection blocked.", Toast.LENGTH_SHORT).show();
        } catch (RuntimeException ignored) { }
    }

    @SuppressWarnings("deprecation")
    public static void denyFileAccess(WebSettings settings, boolean ignored) {
        settings.setAllowFileAccess(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
    }
    public static void denyContentAccess(WebSettings settings, boolean ignored) {
        settings.setAllowContentAccess(false);
        settings.setGeolocationEnabled(false);
    }
    public static void blockMixedContent(WebSettings settings, int ignored) {
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        if (Build.VERSION.SDK_INT >= 26) Api26.enableSafeBrowsing(settings);
        event("settings_hardened");
    }
    private static final class Api26 {
        static void enableSafeBrowsing(WebSettings settings) { settings.setSafeBrowsingEnabled(true); }
    }

    public static void denyPermission(PermissionRequest request, String[] ignored) {
        if (request != null) request.deny();
        event("permission_denied");
    }
    public static void denyLocation(GeolocationPermissions.Callback callback, String origin, boolean ignoredAllow, boolean ignoredRetain) {
        if (callback != null) callback.invoke(origin, false, false);
        event("geolocation_denied");
    }
    public static void safeBrowsingBlocked(int threat) { event("safe_browsing_blocked threat=" + threat); }

    private static void event(String message) {
        try {
            Class.forName("widgetify.extension.Diagnostics").getMethod("securityEvent", String.class).invoke(null, message);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) { }
    }
}
