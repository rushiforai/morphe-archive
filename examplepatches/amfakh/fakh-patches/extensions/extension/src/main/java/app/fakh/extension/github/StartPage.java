/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

import app.fakh.extension.shared.Features;

/**
 * Opens a screen of My Work over Home when the app is started from the launcher, by handing the app the same link
 * that github.com/issues or github.com/pulls would open.
 */
@SuppressWarnings("unused")
public final class StartPage {
    static final String KEY = "fakh_start_page";
    static final String HOME = "home";
    static final String ISSUES = "issues";
    static final String PULLS = "pulls";

    private StartPage() {
    }

    /** The chosen page: {@code "home"} (default), {@code "issues"} or {@code "pulls"}. */
    static String page() {
        String saved = Features.text(KEY, HOME);
        return ISSUES.equals(saved) || PULLS.equals(saved) ? saved : HOME;
    }

    /** The label of a choice in the sheet. */
    static String choice(String page) {
        return app.fakh.extension.shared.I18n.tr(ISSUES.equals(page) ? "Issues" : PULLS.equals(page) ? "Pull requests" : "Home");
    }

    /**
     * Injected at the start of MainActivity.onCreate. A launcher start has no saved state, no link and the MAIN
     * action, which leaves out rotation, a restored task, and every link or notification that opens the app.
     *
     * @param activity the main activity
     * @param saved    the state the system gave back, null for a fresh start
     */
    public static void open(Activity activity, Bundle saved) {
        try {
            if (saved != null || !Features.has(KEY)) return;
            String page = page();
            if (HOME.equals(page)) return;
            Intent started = activity.getIntent();
            if (started == null || started.getData() != null || !Intent.ACTION_MAIN.equals(started.getAction())) return;
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/" + page))
                    .setPackage(activity.getPackageName()));
        } catch (RuntimeException error) {
            Log.w("FakhPatches", "Start page", error);
        }
    }
}
