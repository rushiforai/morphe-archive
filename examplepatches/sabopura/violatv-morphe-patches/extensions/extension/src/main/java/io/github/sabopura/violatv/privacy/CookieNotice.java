package io.github.sabopura.violatv.privacy;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature C5. Twitch reads the viewer's data consent into one model, whose options say whether to show
 * the cookie notice. While the switch is on, that option is off, so the notice doesn't show and nothing is
 * consented to; every other option and choice stays as Twitch read it.
 */
public final class CookieNotice {
    private static final int FEATURE = Features.PRIVACY_COOKIE_NOTICE;

    private CookieNotice() {
    }

    /** Hook (ReplaceReturn of the maker of the consent model): the same model, without the notice. */
    public static Object consent(Object model) {
        try {
            if (!on() || model == null) return model;
            Object options = optionsOf(model);
            if (options == null || !notice(options)) return model;
            Object quiet = options(underage(options), law(options), false, settingsPage(options), dismissButton(options), skipDma(options));
            return model(quiet, vendors(model), gdpr(model), dma(model));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return model;
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    // Bridges: the patch fills each with a read of the model or its options, or with their constructors.

    static Object optionsOf(Object model) {
        return null;
    }

    static Object vendors(Object model) {
        return null;
    }

    static Object gdpr(Object model) {
        return null;
    }

    static Object dma(Object model) {
        return null;
    }

    static boolean underage(Object options) {
        return false;
    }

    static Object law(Object options) {
        return null;
    }

    static boolean notice(Object options) {
        return false;
    }

    static boolean settingsPage(Object options) {
        return false;
    }

    static boolean dismissButton(Object options) {
        return false;
    }

    static boolean skipDma(Object options) {
        return false;
    }

    static Object options(boolean underage, Object law, boolean notice, boolean settingsPage, boolean dismissButton, boolean skipDma) {
        return null;
    }

    static Object model(Object options, Object vendors, Object gdpr, Object dma) {
        return null;
    }
}
