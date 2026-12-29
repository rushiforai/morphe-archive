/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b23e5e6 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026. HushGram's settings look
 * (https://github.com/SysAdminDoc/HushGram), by way of HushThreads.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for HushThreads (Threads), 2026.
 *
 */
package app.hushtelegram.extension.telegram.settings;

import android.content.Context;
import android.view.View;

/**
 * The top of a category's page: a little room under the tabs and nothing else (the 2026-12-28
 * redesign). The page's name went up into the bar beside Back, so the first setting starts right
 * under the tabs. The row stays first on the page, so what reads the page's rows still finds where
 * it starts.
 */
final class PageHero {
    /** Its tag, for the tests. */
    static final String ROW = "hushtelegram_page_hero";
    /** The room it keeps between the tabs and the first card. */
    static final int HEIGHT_DP = 10;

    private PageHero() {
    }

    static View build(Context context) {
        // A Space, which keeps to its own height under any measure, and draws nothing.
        View hook = new android.widget.Space(context);
        hook.setTag(ROW);
        hook.setMinimumHeight(Math.round(HEIGHT_DP * context.getResources().getDisplayMetrics().density));
        hook.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return hook;
    }
}
