/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Holds lightweight references to Reddit's live RedditSessionManager (com.reddit.session.h)
 * and Session so one-tap toolbar controls genuinely toggle Anonymous (Incognito) browsing
 * without signing the user out when returning to their account.
 */
public final class IncognitoQuickToggleHelper {
    private static final String PREFS_NAME = "redditpatch_incognito_prefs";
    private static final String KEY_LAST_USERNAME = "last_logged_in_username";

    /** Account key used for Incognito / logged-out browsing (never a valid Reddit username). */
    public static final String ANONYMOUS_ACCOUNT = "~anonymous";

    private static final AtomicBoolean INCOGNITO_ACTIVE = new AtomicBoolean(false);
    private static volatile SharedPreferences prefs;
    private static volatile String lastLoggedInUsername;
    private static volatile WeakReference<Runnable> toggleActionRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> sessionManagerRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> nuxControllerRef = new WeakReference<>(null);

    private IncognitoQuickToggleHelper() {}

    /**
     * Reddit's session event factory (builds InternalSessionEvent for "enter_incognito" and "login"). Its obfuscated
     * name differs per Reddit build (tko0 in 2649050, elo0 in 2649001); the Quick anonymous toggle patch replaces
     * this body with the name it found in the APK.
     */
    static String sessionEventFactoryClass() {
        return "tko0";
    }

    /** The factory's static (String, boolean) builder of the "enter_incognito" event: d in 2649050, b in 2650001. */
    static String enterIncognitoBuilderName() {
        return "d";
    }

    /** The factory's static builder of the "login" event, which switches back to an account. */
    static String loginBuilderName() {
        return "e";
    }

    /** RedditSessionManager's dispatch(InternalSessionEvent) method. */
    static String sessionDispatchMethodName() {
        return "D";
    }

    public static void init(Context context) {
        if (context == null) return;
        SharedPreferences sp = context.getApplicationContext()
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs = sp;
        lastLoggedInUsername = sp.getString(KEY_LAST_USERNAME, null);
    }

    public static void registerToggleAction(Runnable action) {
        toggleActionRef = new WeakReference<>(action);
    }

    public static void registerSessionManager(Object sessionManager) {
        if (sessionManager != null) {
            sessionManagerRef = new WeakReference<>(sessionManager);
        }
    }

    public static void registerNuxController(Object nuxController) {
        if (nuxController != null) {
            nuxControllerRef = new WeakReference<>(nuxController);
            captureCurrentUsernameIfLoggedIn();
        }
    }

    public static boolean isQuickToggleReady() {
        return toggleActionRef.get() != null || sessionManagerRef.get() != null;
    }

    public static void setIncognitoActive(boolean active) {
        INCOGNITO_ACTIVE.set(active);
    }

    /**
     * Reads live Session.isIncognito() if available, falling back to cached state.
     */
    public static boolean isIncognitoActive() {
        Object session = getLiveSession();
        if (session != null) {
            try {
                Method isIncog = session.getClass().getMethod("isIncognito");
                Object res = isIncog.invoke(session);
                if (res instanceof Boolean) {
                    boolean live = (Boolean) res;
                    INCOGNITO_ACTIVE.set(live);
                    if (!live) {
                        captureUsernameFromSession(session);
                    }
                    return live;
                }
            } catch (Throwable ignored) {
                // Fall through to cached state.
            }
        }
        return INCOGNITO_ACTIVE.get();
    }

    /**
     * Returns which Reddit identity is active right now: the logged-in username, {@link #ANONYMOUS_ACCOUNT}
     * for Incognito or logged-out sessions, or null when the live session has not been captured yet.
     */
    public static String currentAccountKey() {
        Object session = getLiveSession();
        if (session != null) {
            try {
                Object incog = session.getClass().getMethod("isIncognito").invoke(session);
                if (incog instanceof Boolean && (Boolean) incog) {
                    INCOGNITO_ACTIVE.set(true);
                    return ANONYMOUS_ACCOUNT;
                }
                INCOGNITO_ACTIVE.set(false);
                Object loggedIn = session.getClass().getMethod("isLoggedIn").invoke(session);
                if (loggedIn instanceof Boolean && !(Boolean) loggedIn) return ANONYMOUS_ACCOUNT;
                Object name = session.getClass().getMethod("getUsername").invoke(session);
                if (name instanceof String && isRealUsername((String) name)) {
                    captureUsernameFromSession(session);
                    return (String) name;
                }
            } catch (Throwable ignored) {
                // Fall through to cached state.
            }
        }
        if (INCOGNITO_ACTIVE.get()) return ANONYMOUS_ACCOUNT;
        return null;
    }

    /**
     * Keeps PersistentIncognitoPatch's "user wants Incognito" flag in sync with the live session, so leaving
     * Reddit's own screens (e.g. for r/all) never auto-exits an Incognito session the user entered by any path.
     */
    public static void syncPersistenceWithLiveSession() {
        try {
            if (isIncognitoActive()) {
                IncognitoPersistenceHelper.setUserIncognitoEnabled(true);
            }
        } catch (Throwable ignored) {
        }
    }

    static boolean isRealUsername(String name) {
        return name != null && !name.isEmpty()
            && !"Reddit Incognito".equals(name)
            && !"Reddit for Android".equals(name)
            && !ANONYMOUS_ACCOUNT.equals(name);
    }

    private static Object getLiveSession() {
        Object nux = nuxControllerRef.get();
        if (nux == null) return null;
        try {
            // The coordinator's Session field (d in every build so far), found by type in case it gets renamed.
            for (Field field : nux.getClass().getFields()) {
                if ("com.reddit.session.Session".equals(field.getType().getName())) {
                    return field.get(nux);
                }
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void captureCurrentUsernameIfLoggedIn() {
        Object session = getLiveSession();
        if (session != null) {
            captureUsernameFromSession(session);
        }
    }

    private static void captureUsernameFromSession(Object session) {
        try {
            Method isLoggedIn = session.getClass().getMethod("isLoggedIn");
            Object loggedIn = isLoggedIn.invoke(session);
            if (!(loggedIn instanceof Boolean) || !(Boolean) loggedIn) {
                return;
            }
            Method getUsername = session.getClass().getMethod("getUsername");
            Object nameObj = getUsername.invoke(session);
            if (nameObj instanceof String) {
                String name = (String) nameObj;
                if (isRealUsername(name)) {
                    lastLoggedInUsername = name;
                    SharedPreferences sp = prefs;
                    if (sp != null) {
                        sp.edit().putString(KEY_LAST_USERNAME, name).apply();
                    }
                }
            }
        } catch (Throwable ignored) {
            // Best-effort username capture.
        }
    }

    /**
     * Triggers a genuine one-tap Incognito enter/exit via Reddit's RedditSessionManager
     * (its dispatch(InternalSessionEvent) method). When exiting Incognito, switches
     * directly back to the saved logged-in username instead of logging out.
     */
    public static boolean triggerQuickToggle() {
        Runnable action = toggleActionRef.get();
        if (action != null) {
            if (isIncognitoActive()) {
                IncognitoPersistenceHelper.markExplicitExit();
            } else {
                captureCurrentUsernameIfLoggedIn();
                IncognitoPersistenceHelper.setUserIncognitoEnabled(true);
            }
            action.run();
            return true;
        }

        Object sessionManager = sessionManagerRef.get();
        if (sessionManager == null) {
            return false;
        }

        boolean currentlyIncognito = isIncognitoActive();
        try {
            ClassLoader cl = sessionManager.getClass().getClassLoader();
            Class<?> eventFactory = Class.forName(sessionEventFactoryClass(), false, cl);
            Class<?> eventClass = Class.forName("com.reddit.session.mode.event.InternalSessionEvent", false, cl);
            Method dispatchEvent = sessionManager.getClass().getMethod(sessionDispatchMethodName(), eventClass);

            Object event;
            if (!currentlyIncognito) {
                captureCurrentUsernameIfLoggedIn();
                IncognitoPersistenceHelper.setUserIncognitoEnabled(true);
                Method enterBuilder = eventFactory.getMethod(enterIncognitoBuilderName(), String.class, boolean.class);
                event = enterBuilder.invoke(null, null, false);
                INCOGNITO_ACTIVE.set(true);
            } else {
                String targetUser = lastLoggedInUsername;
                if (targetUser == null || targetUser.isEmpty()) {
                    return false;
                }
                IncognitoPersistenceHelper.markExplicitExit();
                IncognitoPersistenceHelper.setUserIncognitoEnabled(false);
                // The login builder (tko0.e in 2649050) builds InternalSessionEvent("login", username, ...) which switches
                // cleanly back to the user's logged-in account without signing out.
                Method switchBuilder = eventFactory.getMethod(
                    loginBuilderName(),
                    String.class,
                    String.class,
                    boolean.class,
                    boolean.class,
                    String.class,
                    Intent.class,
                    boolean.class,
                    boolean.class,
                    boolean.class,
                    int.class
                );
                event = switchBuilder.invoke(
                    null, targetUser, null, false, false, null, null, false, false, false, 510
                );
                INCOGNITO_ACTIVE.set(false);
            }

            dispatchEvent.invoke(sessionManager, event);
            return true;
        } catch (Throwable t) {
            CrashLogHelper.logException("IncognitoQuickToggleHelper", t);
            return false;
        }
    }
}
