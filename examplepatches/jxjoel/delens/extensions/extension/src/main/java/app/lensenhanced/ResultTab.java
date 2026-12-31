// SPDX-License-Identifier: GPL-3.0-only
package app.lensenhanced;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.*;
import android.content.pm.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.util.DisplayMetrics;
import java.util.*;

/** Package-pinned Custom Tabs protocol. No browser connection or speculative URL loading. */
final class ResultTab {
    static final String BRAVE = "com.brave.browser";
    // AndroidX Browser 1.9 CustomTabsIntent wire format. A null session is intentional.
    // Using the public intent protocol avoids merging AndroidX into the host APK.
    private static final String SUPPORT = "android.support.customtabs.extra.";
    private static final String ANDROIDX = "androidx.browser.customtabs.extra.";

    private static Intent view(String url) {
        return new Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE);
    }

    static String browser(PackageManager pm) {
        // Resolve only a generic HTTPS URL locally. Never use the provider URL for discovery.
        Intent generic = view("https://example.invalid/");
        try {
            Set<String> handlers = new HashSet<>();
            for (ResolveInfo candidate : pm.queryIntentActivities(generic, PackageManager.MATCH_DEFAULT_ONLY)) {
                ActivityInfo activity = candidate.activityInfo;
                if (activity == null || !activity.exported || activity.packageName == null) continue;
                String name = activity.packageName;
                if (BRAVE.equals(name)) return name;
                if (!"com.google.android.googlequicksearchbox".equals(name) && !"android".equals(name)
                        && !"com.android.intentresolver".equals(name)) handlers.add(name);
            }
            ResolveInfo resolved = pm.resolveActivity(generic, PackageManager.MATCH_DEFAULT_ONLY);
            String name = resolved != null && resolved.activityInfo != null ? resolved.activityInfo.packageName : null;
            // With no default, Android may resolve to a chooser instead of a real handler.
            return handlers.contains(name) ? name : null;
        } catch (RuntimeException unavailable) { return null; }
    }

    static void open(Activity host, String browser, String link, int surface) {
        if (browser == null) throw new ActivityNotFoundException();
        Intent tab = view(link).setPackage(browser);
        Bundle session = new Bundle();
        session.putBinder(SUPPORT + "SESSION", null);
        tab.putExtras(session);
        tab.putExtra(ANDROIDX + "COLOR_SCHEME", 2); // COLOR_SCHEME_DARK
        tab.putExtra(SUPPORT + "TOOLBAR_COLOR", surface);
        tab.putExtra(ANDROIDX + "NAVIGATION_BAR_COLOR", surface);

        DisplayMetrics metrics = host.getResources().getDisplayMetrics();
        int size = Math.max(1, Math.round(metrics.density * 24));
        Bitmap close = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        new ReviewIcon(ReviewIcon.Symbol.CLOSE, Color.WHITE, size).draw(new Canvas(close));
        tab.putExtra(SUPPORT + "CLOSE_BUTTON_ICON", close);

        int enter = animation(host, "le_results_up");
        int exit = animation(host, "le_results_down");
        int hold = animation(host, "le_results_hold");
        Bundle start = null;
        if (enter != 0 && exit != 0 && hold != 0) {
            start = ActivityOptions.makeCustomAnimation(host, enter, hold).toBundle();
            tab.putExtra(SUPPORT + "EXIT_ANIMATION_BUNDLE",
                    ActivityOptions.makeCustomAnimation(host, hold, exit).toBundle());
        }

        // Browsers that ignore the partial-tab extras open a standard full-screen tab.
        if (host.getResources().getConfiguration().orientation != Configuration.ORIENTATION_LANDSCAPE
                && !(Build.VERSION.SDK_INT >= 24 && host.isInMultiWindowMode())) {
            int height = host.getWindow().getDecorView().getHeight();
            if (height <= 0) height = metrics.heightPixels;
            if (height > 0) {
                tab.putExtra(ANDROIDX + "INITIAL_ACTIVITY_HEIGHT_PX", Math.max(1, Math.round(height * .76f)));
                tab.putExtra(ANDROIDX + "ACTIVITY_HEIGHT_RESIZE_BEHAVIOR", 1); // ADJUSTABLE
                try {
                    host.startActivity(tab, start);
                    return;
                } catch (ActivityNotFoundException | IllegalArgumentException rejected) {
                    // Retry only the UI launch in this same package, never the image request.
                    tab.removeExtra(ANDROIDX + "INITIAL_ACTIVITY_HEIGHT_PX");
                    tab.removeExtra(ANDROIDX + "ACTIVITY_HEIGHT_RESIZE_BEHAVIOR");
                }
            }
        }
        host.startActivity(tab, start);
    }

    private static int animation(Context context, String name) {
        return context.getResources().getIdentifier(name, "anim", context.getPackageName());
    }
}
