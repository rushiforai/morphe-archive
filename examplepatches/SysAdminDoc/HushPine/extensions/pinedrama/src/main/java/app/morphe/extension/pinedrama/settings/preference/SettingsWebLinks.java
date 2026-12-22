/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.extension.pinedrama.settings.preference;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;

import app.morphe.extension.pinedrama.settings.L10n;

/**
 * External browser intent helpers for HushPine settings links (problem reports, help pages,
 * support links). Extracted from {@link PineDramaPreferenceFragment}.
 */
final class SettingsWebLinks {
    private SettingsWebLinks() {}

    /** A web page in the reader's browser, in a task of its own so it never opens inside PineDrama's. */
    static Intent webPageIntent(String url) {
        return new Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addCategory(Intent.CATEGORY_BROWSABLE)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }

    static void openWebPage(Context context, String url) {
        if (context == null) return;
        try {
            context.startActivity(webPageIntent(url));
        } catch (ActivityNotFoundException | SecurityException missing) {
            // No browser, or none switched on. Uncaught, Android's exception would close PineDrama.
            SettingsActionBanner.showNotice(context, L10n.t(context, "No app on this phone opens web links"));
        }
    }

    /**
     * What Android itself asks to find a browser: a web link with no address on it, which only
     * an app that opens every link answers. An app that claims one site's links doesn't.
     */
    static Intent anyWebPageIntent() {
        return new Intent(Intent.ACTION_VIEW, Uri.fromParts("https", "", null))
                .addCategory(Intent.CATEGORY_BROWSABLE);
    }

    /**
     * A web page in a browser even when an app claims its address. GitHub's app takes a new-issue
     * link into its own composer, which keeps the title and drops every field the bug form is
     * filled through (S25, 2026-10-13), so the report names the browser it goes to: the default
     * one, or the first that answers when none is the default. With no browser found the link is
     * left to open the way any other does.
     */
    static Intent browserPageIntent(Context context, String url) {
        Intent page = webPageIntent(url);
        String browser = browserPackage(context);
        if (browser != null) page.setPackage(browser);
        return page;
    }

    static String browserPackage(Context context) {
        try {
            PackageManager packages = context.getPackageManager();
            Intent anyPage = anyWebPageIntent();
            String chosen = browserNamed(packages.resolveActivity(anyPage, PackageManager.MATCH_DEFAULT_ONLY));
            if (chosen != null) return chosen;
            for (ResolveInfo candidate : packages.queryIntentActivities(anyPage, PackageManager.MATCH_DEFAULT_ONLY)) {
                String name = browserNamed(candidate);
                if (name != null) return name;
            }
        } catch (RuntimeException unreadable) {
            // The plain link still opens somewhere.
        }
        return null;
    }

    /** The package that answered, unless it's Android's own chooser standing in for several. */
    private static String browserNamed(ResolveInfo answer) {
        if (answer == null || answer.activityInfo == null) return null;
        String name = answer.activityInfo.packageName;
        return name == null || "android".equals(name) ? null : name;
    }

    static void openInBrowser(Context context, String url) {
        if (context == null) return;
        try {
            context.startActivity(browserPageIntent(context, url));
        } catch (ActivityNotFoundException | SecurityException refused) {
            // The browser that answered a moment ago is gone or switched off.
            openWebPage(context, url);
        }
    }
}
