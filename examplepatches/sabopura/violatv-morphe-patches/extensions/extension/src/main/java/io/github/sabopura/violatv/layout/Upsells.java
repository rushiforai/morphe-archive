package io.github.sabopura.violatv.layout;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature G2. While the switch is on, Twitch's offers to pay are left out: Subscribe and Gift a Sub
 * beside Follow, in the chat's header and in a stream's info (the buttons are told gifting is off, and
 * subscribing too unless you are subscribed, so your subscription still shows); the Turbo offer that
 * opens when the app starts; Turbo's offers on React Native's screens (Try Ad-Free on Home's Following tab and the
 * offer in its player, which ask Twitch whether an offer is open to you, and are told none is); and the
 * "Ad-free viewing" label on Settings' Turbo row, which then looks as it does for anyone with Turbo.
 */
public final class Upsells {
    private static final int FEATURE = Features.INTERFACE_UPSELLS;

    private Upsells() {
    }

    /** From React Native's shared hooks (ReactAnswers): an answer's body with no Turbo offer open to you. */
    static byte[] response(byte[] body) {
        try {
            return on() ? HomeResponses.withoutTurboOffers(body) : body;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return body;
        }
    }

    /** Hook (ReplaceCalls of the status's isSubscriptionEnabled where the buttons are made). */
    public static boolean subscribe(Object status) {
        boolean hide = false;
        try {
            hide = on() && !subscribed(status);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return !hide && subscribable(status);
    }

    /** Hook (ReplaceCalls of the status's isGiftingEnabled where the buttons are made). */
    public static boolean gift(Object status) {
        boolean hide = false;
        try {
            hide = on();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return !hide && giftable(status);
    }

    /** Hook (ReplaceCalls of the navigator's call where the landing screen opens the Turbo offer). */
    public static void open(Object navigator, Object host, Object route) {
        boolean skip = false;
        try {
            skip = on() && route != null && route == turboStart();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        if (!skip) navigate(navigator, host, route);
    }

    /** Hook (ReplaceCalls of Settings' Turbo row): draws it without its "Ad-free viewing" label. */
    public static void turboRow(boolean offer, Object onClick, Object modifier, Object other, Object composer, int changed) {
        boolean hide = false;
        try {
            hide = offer && on();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        drawTurboRow(offer && !hide, onClick, modifier, other, composer, changed);
    }

    private static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a call of the status's isSubscriptionEnabled(). */
    static boolean subscribable(Object status) {
        return false;
    }

    /** A bridge: the patch fills this with a call of the status's isGiftingEnabled(). */
    static boolean giftable(Object status) {
        return false;
    }

    /** A bridge: the patch fills this with a call of the status's isSubscribed(). */
    static boolean subscribed(Object status) {
        return false;
    }

    /** A bridge: the patch fills this with a read of the Turbo offer's route. */
    static Object turboStart() {
        return null;
    }

    /** A bridge: the patch fills this with the navigator's call that opens a route. */
    static void navigate(Object navigator, Object host, Object route) {
    }

    /** A bridge: the patch fills this with a call of Settings' Turbo row. */
    static void drawTurboRow(boolean offer, Object onClick, Object modifier, Object other, Object composer, int changed) {
    }
}
