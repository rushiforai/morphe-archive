/*
 * Portions based on Michii Patches by heyymichii, GPLv3:
 * https://github.com/heyymichii/michii-patches
 *
 * Modifications copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.linkedin;

/** Analytics blocking: MetricQueue.queueMetric returns early when one of these is true. */
@SuppressWarnings("unused")
public final class TrackingPatch {
    private static int blocked;
    private static final java.util.Set<String> HOOKS_SEEN = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /**
     * Injected at the start of MetricQueue.queueMetric, with its arguments: the adapter of an event, the
     * tracker and the builder of an event built by hand. The app reports a profile visit as a ProfileViewEvent
     * and as the page view of its profile screens (p_flagship3_profile_view, p_flagship3_profile_view_base), and
     * a visit is only listed in "Who viewed your profile" when it is reported, so these are dropped.
     */
    public static boolean dropProfileView(Object adapter, Object tracker, Object event) {
        if (!Settings.anonymousProfileViewing()) return false;
        Object subject = event != null ? event : adapter;
        if (subject == null) return false;
        String name = subject.getClass().getName();
        boolean drop = name.endsWith("ProfileViewEvent$Builder")
                || name.endsWith(".PageViewEvent") && String.valueOf(Reflect.get(subject, "pageKey")).contains("profile_view");
        if (drop) Settings.debugLog("profile visit not reported: " + name);
        return drop;
    }

    public static boolean blockTracking() {
        boolean block = Settings.blockTracking();
        if (block && Settings.debug()) {
            // Several hooks share this switch, so name each hooked method the first time it is stopped.
            StackTraceElement caller = Thread.currentThread().getStackTrace()[3];
            if (HOOKS_SEEN.add(caller.getClassName() + "." + caller.getMethodName())) {
                Settings.debugLog("tracking blocked in " + caller.getClassName() + "." + caller.getMethodName());
            }
        }
        // Log only now and then: tracking events are very frequent.
        if (block && (blocked++ % 50) == 0) Settings.debugLog("tracking events blocked: " + blocked);
        return block;
    }

    /** Injected at Tracker.getAdvertiserId: null keeps the app's own lookup, an empty string replaces it. */
    public static String advertiserId() {
        if (!Settings.blockTracking()) return null;
        if (HOOKS_SEEN.add("Tracker.getAdvertiserId")) Settings.debugLog("advertising ID not sent");
        return "";
    }

    /**
     * Injected at the start of FraudProtection.send(String, FPCompletionHandler), which the anti-abuse WebView calls
     * through its collectDeviceSignals bridge. The Microsoft SDK collects a device fingerprint (identifiers, SIM and
     * network details, location, sensors) and sends it to Microsoft, and the handler hands the same data back to the
     * page. When blocked, the handler gets the error path, so the page receives an error instead of waiting forever.
     */
    public static boolean blockFingerprint(Object handler) {
        if (!Settings.blockFingerprinting()) return false;
        Settings.debugLog("device fingerprint not collected");
        if (handler == null) return true;
        try {
            handler.getClass()
                    .getMethod("onComplete", String.class, org.json.JSONObject.class)
                    .invoke(handler, "unavailable", null);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Settings.debugLog("fingerprint handler not answered: " + failure);
        }
        return true;
    }
}
