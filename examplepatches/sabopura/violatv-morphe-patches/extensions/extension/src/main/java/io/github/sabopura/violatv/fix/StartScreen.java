package io.github.sabopura.violatv.fix;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature B2. Twitch's start screen moves on only once Branch, the link service it asks on every
 * start, has answered. When something drops the connection to Branch without refusing it (an ad
 * blocker, a firewall), the answer comes only from Branch's own timeout: 16.5 seconds on the start
 * screen instead of 1.2 (measured on the emulator, 2026-11-25). While the switch is on, a start
 * screen still waiting after [WAIT_MILLIS] does what Twitch does when Branch answers with an error:
 * it drops a Branch link from the launch (Twitch cannot open one without Branch), routes, then runs
 * what follows routing. Branch's late answer then finds both done and is skipped, so a Branch link
 * that Branch resolves only after the wait opens the home screen instead of its destination.
 */
public final class StartScreen {
    /** Twitch normally leaves its start screen within about 1.2 seconds, Branch's answer included. */
    static final long WAIT_MILLIS = 3000;
    private static final int FEATURE = Features.FIX_START_SCREEN;
    private static final Map<Object, Boolean> ROUTED = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, Boolean> FOLLOWED = Collections.synchronizedMap(new WeakHashMap<>());

    private StartScreen() {
    }

    /** Hook (SkipIf at the entry of the start screen's onCreate): starts the wait; never skips. */
    public static boolean onCreate(Object startScreen) {
        try {
            if (on()) {
                WeakReference<Object> screen = new WeakReference<>(startScreen);
                new Handler(Looper.getMainLooper()).postDelayed(() -> fallback(screen), WAIT_MILLIS);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /** Hook (SkipIf at the entry of the start screen's routing): a start screen routes only once. */
    public static boolean alreadyRouted(Object startScreen) {
        try {
            return on() && ROUTED.put(startScreen, Boolean.TRUE) != null;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    /** Hook (SkipIf at the entry of what follows routing): it also runs only once per start screen. */
    public static boolean alreadyFollowed(Object startScreen) {
        try {
            return on() && FOLLOWED.put(startScreen, Boolean.TRUE) != null;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    /** After the wait: answer for Branch as Twitch does on Branch's error, unless Branch already answered. */
    static void fallback(WeakReference<Object> screen) {
        try {
            Object startScreen = screen.get();
            if (startScreen == null || ROUTED.containsKey(startScreen)) return;
            Activity activity = (Activity) startScreen;
            if (activity.isFinishing() || activity.isDestroyed()) return;
            Intent launch = activity.getIntent();
            if (launch != null && isBranchLink(launch.getData())) launch.setData(null);
            route(startScreen);
            afterRoute(startScreen);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    private static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a call of Twitch's test for a Branch link. */
    static boolean isBranchLink(Uri link) {
        return false;
    }

    /** A bridge: the patch fills this with a call of the start screen's routing. */
    static void route(Object startScreen) {
    }

    /** A bridge: the patch fills this with a call of what Twitch runs right after routing. */
    static void afterRoute(Object startScreen) {
    }
}
