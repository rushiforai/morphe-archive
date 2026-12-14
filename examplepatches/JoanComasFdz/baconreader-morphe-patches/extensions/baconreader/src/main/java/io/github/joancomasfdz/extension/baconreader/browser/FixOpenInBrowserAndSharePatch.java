// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader.browser;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.text.TextUtils;
import android.view.MenuItem;
import android.webkit.WebBackForwardList;
import android.webkit.WebHistoryItem;
import android.webkit.WebView;

import androidx.annotation.Nullable;

import com.onelouder.baconreader.utils.Utils;

import java.lang.reflect.Field;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;

/**
 * "Fix Open in Browser and Share": once the user has followed a link inside BaconReader's browser, "Open in Browser"
 * and "Share" use the page it shows instead of the address the screen was opened with.
 */
@SuppressWarnings("unused")
public final class FixOpenInBrowserAndSharePatch {
    private FixOpenInBrowserAndSharePatch() {
    }

    /**
     * Injected at the start of BrowserActivity.onOptionsItemSelected. Opens or shares the page the browser shows and
     * returns true, for "Open in Browser" (R.id.action_browser) and "Share" (R.id.action_share) once the user has
     * left the first page. Returns false to let the app handle the item: on the first page, the app opens or shares
     * the post's link, as before.
     */
    public static boolean onMenuItem(Activity activity, MenuItem item) {
        if (activity == null || item == null) return false;
        int id = item.getItemId();
        boolean open = id == ResourceUtils.getIdentifier(ResourceType.ID, "action_browser");
        boolean share = id == ResourceUtils.getIdentifier(ResourceType.ID, "action_share");
        if (!open && !share) return false;
        try {
            WebView webView = webView(activity);
            String url = followedPage(webView);
            if (url == null) return false;
            if (open) {
                openInBrowser(activity, url);
            } else {
                share(activity, url, webView.getTitle());
            }
            return true;
        } catch (Exception ex) {
            Logger.printInfo(() -> "Could not read the browser's page", ex);
            return false;
        }
    }

    @Nullable
    private static WebView webView(Activity activity) throws ReflectiveOperationException {
        Object browser = field(activity, "browser");
        return browser == null ? null : (WebView) field(browser, "webView");
    }

    /**
     * The web page the browser shows, or null while it shows the first page it loaded. The first page is the post's
     * link, or the address BaconReader made of it (a Vimeo player, a resolved image): a redirect before it showed
     * replaces it in the history, so only a page the user went to is another entry.
     */
    @Nullable
    private static String followedPage(@Nullable WebView webView) {
        if (webView == null) return null;
        String url = webView.getUrl();
        if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) return null;
        WebBackForwardList history = webView.copyBackForwardList();
        WebHistoryItem first = history.getSize() == 0 ? null : history.getItemAtIndex(0);
        if (first == null || url.equals(first.getUrl())) return null;
        return url;
    }

    /**
     * BaconReader takes Reddit's links when the user has set them to open in it, and would open a Reddit page in this
     * same screen again: that one goes to the user's browser instead. Any other page goes where Android sends it, to
     * the YouTube app for a video.
     */
    private static void openInBrowser(Activity activity, String url) {
        Uri uri = Uri.parse(url);
        Intent intent = new Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE);
        if (opensInThisApp(activity, intent)) {
            // Android picks the activity for the selector, a web address no app but a browser takes, and gives it the
            // page's address. A browser is never asked for by name, which needs no <queries> in the manifest.
            Intent browser = new Intent(Intent.ACTION_VIEW, Uri.parse(uri.getScheme() + "://"))
                    .addCategory(Intent.CATEGORY_BROWSABLE);
            intent.setSelector(browser);
        }
        try {
            activity.startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            Logger.printInfo(() -> "No browser for " + url, ex);
            Utils.openLinkInBrowser(activity, url);
        }
    }

    private static boolean opensInThisApp(Activity activity, Intent intent) {
        ResolveInfo info = activity.getPackageManager().resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY);
        return info != null && info.activityInfo != null
                && activity.getPackageName().equals(info.activityInfo.packageName);
    }

    /** As the app's "Share", with the page's title as the subject instead of the post's: it's another page. */
    private static void share(Activity activity, String url, @Nullable String title) {
        Intent intent = new Intent(Intent.ACTION_SEND).setType("text/plain");
        if (!TextUtils.isEmpty(title) && !title.equals(url)) {
            intent.putExtra(Intent.EXTRA_SUBJECT, title);
        }
        intent.putExtra(Intent.EXTRA_TEXT, url);
        activity.startActivity(Intent.createChooser(intent, "Share this story"));
    }

    private static Object field(Object object, String name) throws ReflectiveOperationException {
        Field field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(object);
    }
}
