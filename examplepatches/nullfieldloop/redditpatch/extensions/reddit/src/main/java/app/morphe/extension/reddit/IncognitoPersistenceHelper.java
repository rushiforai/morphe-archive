/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tracks whether the user explicitly requested exiting Anonymous (Incognito) browsing
 * so automatic backgrounding/inactivity timeouts do not exit Incognito unexpectedly.
 */
public final class IncognitoPersistenceHelper {
    private static final AtomicBoolean INCOGNITO_USER_ENABLED = new AtomicBoolean(false);
    private static final AtomicBoolean PERSISTENCE_ENABLED = new AtomicBoolean(true);

    private IncognitoPersistenceHelper() {}

    public static void setPersistenceEnabled(boolean enabled) {
        PERSISTENCE_ENABLED.set(enabled);
    }

    public static boolean isPersistenceEnabled() {
        return PERSISTENCE_ENABLED.get();
    }

    /**
     * Called when the user explicitly toggles Anonymous/Incognito mode on or off.
     */
    public static void setUserIncognitoEnabled(boolean enabled) {
        INCOGNITO_USER_ENABLED.set(enabled);
    }

    /**
     * Called when the user explicitly toggles Anonymous/Incognito mode off.
     */
    public static void markExplicitExit() {
        INCOGNITO_USER_ENABLED.set(false);
    }

    /**
     * Hooked into RedditDeepLinkActivity, which normally exits Incognito before opening any deep link
     * (including posts opened from r/all). Returns the value Reddit should treat as "session is incognito":
     * false keeps the Incognito session and routes the link inside it.
     */
    public static boolean incognitoForDeepLinkExit(boolean sessionIsIncognito) {
        if (sessionIsIncognito && PERSISTENCE_ENABLED.get()) {
            INCOGNITO_USER_ENABLED.set(true);
            return false;
        }
        return sessionIsIncognito;
    }

    /**
     * Hooked into Reddit's Incognito session foreground check (o6r.d), which only runs for Incognito sessions.
     * Reddit skips its inactivity-timeout and swiped-away exits when this returns true, so persistent Incognito
     * survives backgrounding, process death and app restarts. Turning persistence off restores Reddit's behaviour.
     */
    public static boolean keepIncognitoOnForeground(boolean suppressed) {
        if (PERSISTENCE_ENABLED.get()) {
            INCOGNITO_USER_ENABLED.set(true);
            return true;
        }
        return suppressed;
    }

    /**
     * Returns true only when persistence is enabled AND the user has explicitly turned
     * Anonymous/Incognito mode on (never blocks normal login/session transitions).
     */
    public static boolean shouldBlockAutoExit() {
        return PERSISTENCE_ENABLED.get() && INCOGNITO_USER_ENABLED.get();
    }
}
