package io.github.jordanwoodson.extension.shared.twitch;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import io.github.jordanwoodson.extension.shared.Guarded;
import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Twitch's start screen routes only after Branch's link lookup answers. When it never does, the start
 * screen stays up until the app is closed. Route anyway after a few seconds, once.
 *
 * <p>Twitch's route method opens nothing while the intent still holds a Branch link (twitch.app.link): it
 * waits for the address Branch gives for it. Such a start gets the time Branch itself allows, and then
 * loses the link, as Twitch does when Branch reports an error, so that Home opens.
 */
@SuppressWarnings("unused")
public final class TwitchStartup {
    static final String KEY = "fix_stuck_start";
    private static final long FALLBACK_MS = 5000;
    /** Branch's own limits are 10 s to connect and 5.5 s to read: later than this, no answer comes. */
    private static final long BRANCH_LINK_MS = 16_000;
    private static final Set<Activity> routed = Collections.synchronizedSet(
            Collections.newSetFromMap(new WeakHashMap<>()));

    private TwitchStartup() {
    }

    /**
     * Injection point: the start screen's routing. True the first time for this start screen, and every
     * time while the switch is off, as unpatched. A call Twitch ignores, because the intent still holds a
     * Branch link, doesn't count: the one that follows Branch's answer has to go through.
     */
    public static boolean firstRoute(Activity activity) {
        if (!Settings.isEnabled(KEY) || isBranchLink(activity)) return true;
        return routed.add(activity);
    }

    /** Injection point: the start screen's onCreate. {@code route} is its routing method's name. */
    public static void watchStart(Activity activity, String route) {
        if (!Settings.isEnabled(KEY)) return;
        Handler main = Guarded.handler("startup");
        main.postDelayed(() -> {
            if (!waiting(activity)) return;
            if (isBranchLink(activity)) main.postDelayed(() -> route(activity, route), BRANCH_LINK_MS - FALLBACK_MS);
            else route(activity, route);
        }, FALLBACK_MS);
    }

    private static boolean waiting(Activity activity) {
        return !activity.isFinishing() && !activity.isDestroyed() && !routed.contains(activity);
    }

    private static void route(Activity activity, String route) {
        if (!waiting(activity)) return;
        boolean link = isBranchLink(activity);
        Logger.d("startup: no answer from Branch, " + (link ? "opening Home instead of its link" : "routing anyway"));
        try {
            if (link) activity.getIntent().setData(null);
            Method method = activity.getClass().getDeclaredMethod(route);
            method.setAccessible(true);
            method.invoke(activity);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Logger.d("startup: fallback route failed: " + e);
        }
    }

    /** Twitch's own test for a link that only Branch can resolve. */
    private static boolean isBranchLink(Activity activity) {
        Intent intent = activity.getIntent();
        Uri link = intent == null ? null : intent.getData();
        if (link == null || !link.isHierarchical()) return false;
        String host = link.getHost();
        return "twitch.app.link".equals(host) || "twitch.test-app.link".equals(host)
                || link.getQueryParameter("link_click_id") != null;
    }
}
