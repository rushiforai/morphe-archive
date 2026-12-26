package app.morphe.extension.syncforreddit.ui.links;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;

import androidx.annotation.Nullable;

import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.api.Browsers;

/**
 * Makes Sync's "open in browser" buttons reach a browser.
 *
 * <p>Sync opens an address outside itself in two ways: a bare {@code ACTION_VIEW}
 * ({@code LinkHelper.X}) and a Custom Tab ({@code LinkHelper.W}). Neither names a browser, so
 * Android gives the address to whichever app claims it. Sync claims the whole of
 * {@code reddit.com}, {@code redd.it}, {@code v.redd.it}, Imgur, and more. So once a reader turns
 * on "Open supported links" for Sync, every one of those addresses came straight back into Sync:
 * a text post's Open in browser, a comment's, the viewer's, and the poll and video links Sync
 * deliberately sends out.
 *
 * <p>Only an address that would come back to this app is changed. Anything another app or a
 * browser already answers for is left exactly as Sync sends it.
 *
 * @noinspection unused
 */
public final class OpenInBrowser {
    private OpenInBrowser() {}

    /**
     * Called just before Sync's external opener sends its {@code ACTION_VIEW}, with the request
     * it is about to send. Where the address would otherwise come back to this app, names the
     * reader's default browser on it, or, where they have several and none is the default, turns
     * it into Android's chooser with this app left out.
     */
    public static void aim(@Nullable Context context, @Nullable Intent view) {
        try {
            if (context == null || view == null || view.getPackage() != null) return;
            Uri uri = view.getData();
            if (uri == null || !comesBack(context, uri)) return;

            String browser = Browsers.preferred(context);
            if (browser != null) {
                view.addCategory(Intent.CATEGORY_BROWSABLE).setPackage(browser);
                Logger.printInfo(() -> "open in browser: sent " + uri + " to " + browser
                        + " rather than back to Sync");
                return;
            }

            List<String> browsers = Browsers.all(context);
            if (browsers.size() > 1) {
                // The request is Sync's own object, handed on to its starter after this, so it is
                // turned into the chooser in place rather than replaced.
                Intent first = new Intent(view).addCategory(Intent.CATEGORY_BROWSABLE)
                        .setPackage(browsers.get(0));
                view.setAction(Intent.ACTION_CHOOSER);
                view.setData(null);
                view.putExtra(Intent.EXTRA_INTENT, first);
                view.putExtra(Intent.EXTRA_TITLE, CHOOSER_TITLE);
                view.putExtra(Intent.EXTRA_INITIAL_INTENTS, theRest(uri, browsers));
                Logger.printInfo(() -> "open in browser: no default browser, so " + uri
                        + " is offered in " + browsers);
                return;
            }

            String any = Browsers.find(context);
            if (any == null) {
                Logger.printInfo(() -> "open in browser: no browser for " + uri);
                return;
            }
            view.addCategory(Intent.CATEGORY_BROWSABLE).setPackage(any);
            Logger.printInfo(() -> "open in browser: sent " + uri + " to " + any
                    + " rather than back to Sync");
        } catch (Throwable ex) {
            Logger.printInfo(() -> "open in browser: left it to Sync: " + ex);
        }
    }

    /**
     * Called just before Sync launches a Custom Tab, with the request it is about to send. Where
     * the address would otherwise come back to this app, names the reader's default browser on
     * it, so the page still opens as a Custom Tab, in the browser. Where they have several and
     * none is the default, offers Android's chooser of their browsers instead.
     *
     * @return True where the chooser was shown here, so Sync's own launch is skipped.
     */
    public static boolean aim(@Nullable Context context, @Nullable Uri uri, @Nullable Intent tab) {
        try {
            if (context == null || uri == null || tab == null || tab.getPackage() != null) {
                return false;
            }
            if (!comesBack(context, uri)) return false;

            String browser = Browsers.preferred(context);
            if (browser == null) {
                List<String> browsers = Browsers.all(context);
                if (browsers.size() > 1) {
                    Intent first = new Intent(Intent.ACTION_VIEW, uri)
                            .addCategory(Intent.CATEGORY_BROWSABLE).setPackage(browsers.get(0));
                    Intent chooser = Intent.createChooser(first, CHOOSER_TITLE)
                            .putExtra(Intent.EXTRA_INITIAL_INTENTS, theRest(uri, browsers));
                    if (!(context instanceof Activity)) {
                        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    }
                    context.startActivity(chooser);
                    Logger.printInfo(() -> "open in browser: no default browser, so a tab of "
                            + uri + " is offered in " + browsers);
                    return true;
                }
                browser = Browsers.find(context);
            }
            if (browser == null) {
                Logger.printInfo(() -> "open in browser: no browser for a tab of " + uri);
                return false;
            }
            tab.setPackage(browser);
            String opened = browser;
            Logger.printInfo(() -> "open in browser: tab of " + uri + " opened in " + opened
                    + " rather than back in Sync");
        } catch (Throwable ex) {
            Logger.printInfo(() -> "open in browser: left the tab to Sync: " + ex);
        }
        return false;
    }

    private static final String CHOOSER_TITLE = "Open with";

    /**
     * @return One request for each browser after the first, each naming its browser. Android
     *         filters every browser out of the apps it offers for an address an app has been
     *         approved to open, so a chooser built from the address alone would offer nothing
     *         but Sync.
     */
    private static Intent[] theRest(Uri uri, List<String> browsers) {
        Intent[] rest = new Intent[browsers.size() - 1];
        for (int i = 1; i < browsers.size(); i++) {
            rest[i - 1] = new Intent(Intent.ACTION_VIEW, uri)
                    .addCategory(Intent.CATEGORY_BROWSABLE).setPackage(browsers.get(i));
        }
        return rest;
    }

    /**
     * @return Whether Android would hand this address back to this app, either outright or as
     *         one of the choices in the system's chooser.
     */
    static boolean comesBack(Context context, Uri uri) {
        String scheme = uri.getScheme();
        if (scheme == null) return false;
        scheme = scheme.toLowerCase(java.util.Locale.ROOT);
        if (!scheme.equals("http") && !scheme.equals("https")) return false;

        String own = context.getPackageName();
        Intent view = new Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE);
        PackageManager packages = context.getPackageManager();

        ResolveInfo chosen = packages.resolveActivity(view, PackageManager.MATCH_DEFAULT_ONLY);
        String answer = chosen == null || chosen.activityInfo == null
                ? null : chosen.activityInfo.packageName;
        if (own.equals(answer)) return true;
        if (answer != null && !"android".equals(answer)) return false;

        // The chooser answers where several apps could take it and none is the default. Sync
        // being one of them is still Sync being offered for a button that says "browser".
        for (ResolveInfo each : packages.queryIntentActivities(view, PackageManager.MATCH_DEFAULT_ONLY)) {
            if (each.activityInfo != null && own.equals(each.activityInfo.packageName)) {
                return true;
            }
        }
        return false;
    }
}
