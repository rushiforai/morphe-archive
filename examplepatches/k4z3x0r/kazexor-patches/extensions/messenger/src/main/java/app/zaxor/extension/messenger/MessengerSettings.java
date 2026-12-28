// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.messenger;

import android.content.Context;
import android.content.SharedPreferences;

/** Runtime switches for the Messenger patches. Every switch defaults to on: applying a patch enables it. */
public final class MessengerSettings {
    static final String LANDSCAPE = "landscape";
    static final String PLAIN_SEARCH = "plainsearch";
    static final String OFFLINE = "offline";
    static final String READ_RECEIPTS = "readreceipts";
    static final String TYPING = "typing";
    static final String TAB_BAR = "tabbar";
    static final String STORIES = "stories";
    static final String FACEBOOK_BUTTON = "fbbutton";
    static final String INBOX_SUBTABS = "subtabs";
    static final String INBOX_PROMOTIONS = "promos";

    private static volatile SharedPreferences prefs;

    private MessengerSettings() {}

    private static volatile Context application;

    static Context context() { return application; }

    public static void init(Context context) {
        application = context.getApplicationContext();
        prefs = context.getApplicationContext().getSharedPreferences("kzx_messenger_patches", Context.MODE_PRIVATE);
    }

    static boolean on(String key) {
        SharedPreferences p = prefs;
        return p == null || p.getBoolean(key, true);
    }

    static String text(String key) {
        SharedPreferences p = prefs;
        return p == null ? "" : p.getString(key, "");
    }

    static void setText(String key, String value) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(key, value).apply();
    }

    static void set(String key, boolean value) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(key, value).apply();
    }

    /** Orientation passed to the app's own setRequestedOrientation calls: UNSPECIFIED (-1) while landscape is on. */
    public static int orientation(int requested) {
        return on(LANDSCAPE) ? -1 : requested;
    }

    /** Search bar hint: null makes the app fall back to its default hint while the switch is on. */
    public static String searchHint(String hint) {
        return on(PLAIN_SEARCH) ? null : hint;
    }

    /** Value the auto mark-read comparison sees: the compared value itself while read receipts are hidden. */
    public static int readFlag(int flag, int compared) {
        return on(READ_RECEIPTS) && !MessengerChat.readAllowed() ? compared : flag;
    }

    // Called from patched code. One method per switch so the injected smali needs no string register.
    public static boolean appearOffline() { return on(OFFLINE); }
    public static boolean blockTyping() { return on(TYPING); }
    public static boolean hideReadReceipts() { return on(READ_RECEIPTS); }

    /** The availability flag published to the server: always false while appearing offline. */
    public static boolean publishedAvailability(boolean available) {
        return !on(OFFLINE) && available;
    }

    public static boolean hideStories() { return on(STORIES); }
    public static boolean hideFacebookButton() { return on(FACEBOOK_BUTTON); }
    public static boolean hideInboxSubtabs() { return on(INBOX_SUBTABS); }
    public static boolean hideInboxPromotions() { return on(INBOX_PROMOTIONS); }
}
