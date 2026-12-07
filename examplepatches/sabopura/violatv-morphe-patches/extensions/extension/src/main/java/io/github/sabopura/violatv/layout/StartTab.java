package io.github.sabopura.violatv.layout;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature G8. When the app opens without a place to go to, Twitch's routing hands the main screen the
 * destination "Default" (its home tab) by the destination's number. While the switch is on, that number
 * is the chosen tab's (Following or Browse) instead; any other destination (a link, a notification) stays.
 * Signed out it does nothing: Home has no Following then, and Twitch answered the chosen tab with its
 * "Welcome to Twitch" sheet at every start, which stayed over the stream opened next (2026-12-01, Q8-2).
 */
public final class StartTab {
    private static final int FEATURE = Features.INTERFACE_START_TAB;
    /** Whether the routing on its way now found the viewer signed out (Twitch routes on the main thread, one at a time). */
    private static volatile boolean signedOut;

    private StartTab() {
    }

    /**
     * Hook (ReplaceCalls of the routing's record of its destination, which comes before it numbers it): notes whether
     * the viewer is signed in, then makes Twitch's call, once.
     */
    public static void record(Object router, Object destination) {
        try {
            signedOut = on() && !signedIn(managerOf(router));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        recordAt(router, destination);
    }

    /** Hook (ReplaceCalls of the destination's Enum.ordinal() in the routing): the chosen tab's number for "Default". */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static int ordinal(Enum<?> destination) {
        try {
            String tab = on() && !signedOut && "Default".equals(destination.name())
                    ? tabName(Settings.choice(Features.CHOICE_INTERFACE_START_TAB_TAB)) : null;
            if (tab != null) return Enum.valueOf((Class) destination.getDeclaringClass(), tab).ordinal();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return destination.ordinal();
    }

    /** The name of Twitch's destination for a choice, or null for the home tab. */
    static String tabName(String choice) {
        if ("following".equals(choice)) return "Following";
        if ("browse".equals(choice)) return "Browse";
        return null;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of the routing's account manager. */
    static Object managerOf(Object router) {
        return null;
    }

    /** A bridge: the patch fills this with the account manager's "signed in?". */
    static boolean signedIn(Object manager) {
        return true;
    }

    /** A bridge: the patch fills this with the routing's record of its destination (Twitch's call, made as it was). */
    static void recordAt(Object router, Object destination) {
    }
}
