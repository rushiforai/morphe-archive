package dev.roa.extension.github;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import app.morphe.extension.shared.Logger;

/**
 * Helpers de navegación entre la app nativa de GitHub, el WebView mejorado y el navegador externo.
 */
public final class GitHubNavigator {
    private static final String PKG = "com.github.android";
    private static final String DEEP_LINK_ACTIVITY = "com.github.android.activities.DeepLinkActivity";
    private static final String WEBVIEW_ACTIVITY = "com.github.android.activities.WebViewActivity";

    public static String normalizeOwnerRepo(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.startsWith("https://github.com/")) {
            trimmed = trimmed.substring("https://github.com/".length());
        } else if (trimmed.startsWith("http://github.com/")) {
            trimmed = trimmed.substring("http://github.com/".length());
        } else if (trimmed.startsWith("github.com/")) {
            trimmed = trimmed.substring("github.com/".length());
        }
        if (trimmed.endsWith(".git")) {
            trimmed = trimmed.substring(0, trimmed.length() - 4);
        }
        while (trimmed.startsWith("/")) {
            trimmed = trimmed.substring(1);
        }
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        String[] parts = trimmed.split("/");
        if (parts.length >= 2 && !parts[0].isEmpty() && !parts[1].isEmpty()) {
            return parts[0] + "/" + parts[1];
        }
        return "";
    }

    public static void openRepoInApp(Activity activity, String ownerRepo) {
        openRepoInApp((Context) activity, ownerRepo);
    }

    public static void openRepoInApp(Context context, String ownerRepo) {
        if (context == null) return;
        String clean = normalizeOwnerRepo(ownerRepo);
        if (clean.isEmpty()) {
            toast(context, "[err] formato esperado: owner/repo");
            return;
        }
        RoaSettings.LAST_REPO.save(clean);
        Uri uri = Uri.parse("https://github.com/" + clean);
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            intent.setComponent(new ComponentName(PKG, DEEP_LINK_ACTIVITY));
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Exception ex) {
            Logger.printException(() -> "DeepLinkActivity fallback for " + clean, ex);
            openInEnhancedWebView(context, uri.toString(), clean);
        }
    }

    public static void openInEnhancedWebView(Activity activity, String url, String title) {
        openInEnhancedWebView((Context) activity, url, title);
    }

    public static void openInEnhancedWebView(Context context, String url, String title) {
        if (context == null || url == null || url.isEmpty()) return;
        try {
            Intent intent = new Intent();
            intent.setComponent(new ComponentName(PKG, WEBVIEW_ACTIVITY));
            intent.putExtra("EXTRA_URL", url);
            intent.putExtra("EXTRA_TITLE", title);
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Exception ex) {
            Logger.printException(() -> "WebViewActivity fallback for " + url, ex);
            openInExternalBrowser(context, url);
        }
    }

    public static void openInExternalBrowser(Context context, String url) {
        if (context == null || url == null || url.isEmpty()) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception ex) {
            toast(context, "[err] no se pudo abrir la URL");
        }
    }

    public static void launchInternalActivity(Activity activity, String className) {
        launchInternalActivity((Context) activity, className);
    }

    public static void launchInternalActivity(Context context, String className) {
        if (context == null || className == null) return;
        try {
            Intent intent = new Intent();
            intent.setComponent(new ComponentName(PKG, className));
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Exception ex) {
            Logger.printException(() -> "Failed launching " + className, ex);
            toast(context, "[err] pantalla no disponible");
        }
    }

    public static void copyToClipboard(Context context, String label, String text) {
        if (context == null) return;
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(label, text));
                toast(context, "[copy] " + label);
            }
        } catch (Exception ex) {
            toast(context, "[err] fallo al copiar");
        }
    }

    public static void toast(Context context, String message) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        Toast.makeText(app != null ? app : context, message, Toast.LENGTH_SHORT).show();
    }

    private GitHubNavigator() {
    }
}
