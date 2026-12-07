package io.github.sabopura.violatv.layout;

import java.util.Map;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature H9. Twitch's React Native screens vibrate through two native modules that run the phone's vibrator
 * themselves, so Android's touch vibration setting never reaches them: Expo's haptics (one method plays every
 * pattern: a success, warning or error notice, or a tap's impact or selection, which is what claiming channel points
 * plays) and React Native's Vibration (Twitch's "impact"). While the switch is on, each ticked kind is skipped at
 * the door. A notice is a pattern found in Expo's table of notice types; every other pattern is a tap's.
 */
public final class QuietHaptics {
    private static final int FEATURE = Features.INTERFACE_QUIET_HAPTICS;

    private QuietHaptics() {
    }

    /** Hook (SkipIf at the entry of Expo's haptics' vibration): whether to skip playing [pattern]. */
    public static boolean expo(Object pattern) {
        try {
            return on() && skips(pattern, noticeTypes());
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    /** Whether [pattern]'s kind is ticked: a notice when [notices] is null (Expo V2 notificationAsync) or holds [pattern], a tap otherwise. */
    static boolean skips(Object pattern, Map<?, ?> notices) {
        boolean notice = notices == null || (pattern != null && notices.containsValue(pattern));
        return Settings.checked(notice ? Features.CHECK_INTERFACE_QUIET_HAPTICS_NOTICES : Features.CHECK_INTERFACE_QUIET_HAPTICS_TAPS);
    }

    /** Hook (SkipIf at the entry of React Native's Vibration, which Twitch plays for a tap): whether to skip it. */
    public static boolean vibration() {
        try {
            return on() && Settings.checked(Features.CHECK_INTERFACE_QUIET_HAPTICS_TAPS);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    private static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of Expo's table of notice types (success, warning, error) to their patterns. */
    static Map<?, ?> noticeTypes() {
        return null;
    }
}
