package io.github.sabopura.violatv.fix;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Keep Twitch's screens as installed. Every few minutes Twitch's React Native code asks assets.twitch.tv whether
 * there is newer code for this app's build, and when there is, has the app download it (about 20 MB) and keep it
 * for the next start, when the React Native host loads it instead of the code in the app. While the switch is on,
 * the download is turned down as a failed one, and the host loads the app's own code without asking the updater
 * which code to launch. That question is what reads and rewrites the kept downloads' records (which one to launch,
 * whether the last one crashed, a check that marks a new one stable after a good start), so a download kept from
 * before stays on the device as it was, and turning the switch off brings Twitch's own choice back.
 */
public final class ShippedScreens {
    /** Where the code in the app is: what the updater answers when nothing was downloaded. */
    static final String IN_THE_APP = "assets://index.android.bundle";
    /** The failure's code: JavaScript takes it as a failed install, as it does the download's own failures. */
    static final String TURNED_DOWN = "VIOLATV_SHIPPED_SCREENS";
    private static final int FEATURE = Features.FIX_SHIPPED_SCREENS;

    private ShippedScreens() {
    }

    /**
     * Hook (ReplaceCalls of the host's question to the updater, which code to launch): the code in the app while
     * on, without asking; else the updater's answer, asked once.
     */
    public static String bundle(Object updater) {
        boolean on = false;
        try {
            on = on();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return on ? IN_THE_APP : launch(updater);
    }

    /**
     * Hook (SkipIf at the download of new code): while on, answers its promise with a failure and skips the download.
     * On any failure, Twitch downloads as usual.
     */
    public static boolean skipUpdate(Object promise) {
        try {
            if (!on()) return false;
            reject(promise, TURNED_DOWN, "ViolaTV keeps the code that came with the app");
            return true;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    private static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a call of the updater's pick of the code to launch. */
    static String launch(Object updater) {
        return null;
    }

    /** A bridge: the patch fills this with a call of React Native's Promise.reject(code, message). */
    static void reject(Object promise, String code, String message) {
    }
}
