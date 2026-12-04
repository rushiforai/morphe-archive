package app.template.extension.fotmob;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Open articles in browser" (switch fotmob.open_articles_in_browser). The patch replaces the
 * Context.startActivity call that opens FotMob's in-app article viewer (HtmlWrapperActivity) with
 * [start]. While the switch is on and the intent carries an external http(s) "url", the link goes to
 * the browser; with the switch off, no link, no browser or any failure the original intent is
 * started as before.
 */
@SuppressWarnings("unused")
public final class ExternalArticles {
    static final String FEATURE = "fotmob.open_articles_in_browser";
    private static final String TAG = "Morphe-FotMob";

    private ExternalArticles() {
    }

    /** Replaces the original {@code context.startActivity(intent)}. */
    public static void start(Context context, Intent intent) {
        if (!openInBrowser(context, intent)) context.startActivity(intent);
    }

    private static boolean openInBrowser(Context context, Intent intent) {
        try {
            if (context == null || intent == null || !HevalSettings.isEnabled(FEATURE)) return false;
            String url = intent.getStringExtra("url");
            if (!ArticleLinks.isExternalWebUrl(url)) return false;
            Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(url.trim()));
            view.addCategory(Intent.CATEGORY_BROWSABLE);
            if (!(context instanceof Activity)) view.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(view);
            return true;
        } catch (Throwable failure) {
            // No browser (ActivityNotFoundException) or any other failure: FotMob's own viewer.
            Log.w(TAG, "Article not opened in the browser: " + failure.getClass().getName());
            return false;
        }
    }
}
