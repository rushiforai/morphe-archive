package app.template.extension.sofascore;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;

/**
 * Runtime hook of "Open links in browser". Patched into the app's Custom Tabs opener (after its data
 * sharing opt-out check) while the switch is on; the patch gates the call. It picks the browser the
 * way the app's own fallback does (the default handler of https://example.com, never the system
 * chooser nor Sofascore itself, else the system browser selector), so a link cannot re-enter the app.
 * Answers false on anything unusual, so the app's own opener then runs as stock.
 */
@SuppressWarnings("unused")
public final class ExternalLinks {

    private ExternalLinks() { }

    /** Whether [url] is a plain web address (http or https). Pure. */
    static boolean isWebUrl(String url) {
        if (url == null) return false;
        String lower = url.trim().toLowerCase(java.util.Locale.ROOT);
        return lower.startsWith("http://") || lower.startsWith("https://");
    }

    /** Whether the resolved handler cannot be used as the browser: none, the system chooser ("android") or this app. Pure. */
    static boolean isExcludedBrowser(String handlerPackage, String ownPackage) {
        return handlerPackage == null || handlerPackage.equals("android") || handlerPackage.equals(ownPackage);
    }

    /** Opens [url] in the user's browser. True when a browser was started, false to let the stock opener run. */
    public static boolean open(Context context, String url) {
        try {
            if (context == null || !isWebUrl(url)) return false;
            Uri uri = Uri.parse(url.trim());
            PackageManager packages = context.getPackageManager();
            Intent probe = new Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com"));
            ResolveInfo resolved = packages.resolveActivity(probe, PackageManager.MATCH_DEFAULT_ONLY);
            ActivityInfo info = resolved == null ? null : resolved.activityInfo;
            String browser = info == null ? null : info.packageName;
            Intent intent;
            if (!isExcludedBrowser(browser, context.getPackageName())) {
                intent = new Intent(Intent.ACTION_VIEW, uri).setPackage(browser);
            } else {
                intent = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_BROWSER);
                intent.setData(uri);
            }
            if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Throwable failure) {
            return false;
        }
    }
}
