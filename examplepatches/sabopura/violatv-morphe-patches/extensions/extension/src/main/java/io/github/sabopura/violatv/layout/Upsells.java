package io.github.sabopura.violatv.layout;

import android.app.Activity;
import android.app.Application;
import android.view.View;

import java.lang.ref.WeakReference;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature G2. While the switch is on, Twitch's offers to pay are left out: Subscribe and Gift a Sub
 * beside Follow, in the chat's header and in a stream's info (the buttons are told gifting is off, and
 * subscribing too unless you are subscribed, so your subscription still shows); the Turbo offer that
 * opens when the app starts, and the one that opens after signing up; Turbo's offers on React Native's screens (Try
 * Ad-Free on Home's Following tab and the offer in its player, which ask Twitch whether an offer is open to you, and
 * are told none is); and the "Ad-free viewing" label on Settings' Turbo row, which then looks as it does for anyone
 * with Turbo. Twitch's Android screens show more offers as views, hidden after each layout by their resource names
 * (see NamedViews): Try Ad-Free on your own profile and above Following, Go Ad-Free in the player during an ad, the
 * player's banner of subscription deals ("Get N% Off Your Next Sub"), the "Tap Follow!" banner of free gift subs, and
 * Subscribe or Gift a Sub on someone's profile.
 */
public final class Upsells {
    private static final int FEATURE = Features.INTERFACE_UPSELLS;
    /** The Turbo offer after signing up: a part with no switch of its own (it needs a place in Twitch's code). */
    private static final int SIGNUP = Features.INTERFACE_UPSELLS_SIGNUP;

    /**
     * The views that offer Turbo or subscriptions, by resource name: Turbo on your profile, above Following and in the
     * player during an ad; the player's banner of subscription deals; the "Tap Follow!" banner of free gift subs, on a
     * profile and in a stream's info; and Subscribe (or Gift a Sub, or Upgrade) in someone's profile's buttons, a name
     * used on other screens too. One walk of the screen finds them all.
     */
    static final NamedViews OFFERS = new NamedViews(new String[] {"own_profile_turbo_button", "following_tab_turbo_button",
            "turbo_upsell_container", "promo_banner_container", "social_gift_subs_banner_compose"},
            "other_user_action_container", "subscribe_button").testIds("channel-profile-turbo-button", "sda-upsell-overlay");
    private static final long RECHECK_MS = 350L;
    private static volatile WeakReference<Activity> current;
    private static volatile WeakReference<View> currentDecor;
    private static boolean rechecking;
    private static final Runnable RECHECK = Upsells::recheck;

    private Upsells() {
    }

    /** From the app's start (see AppStart): looks at every screen after its layouts. */
    public static void start(Application app) {
        ScreenWatch.add(app, new ScreenWatch.Look() {
            @Override
            public void look(Activity activity, View decor) {
                Upsells.look(activity, decor);
            }

            @Override
            public void gone(Activity activity) {
                Upsells.gone(activity);
            }
        });
    }

    static void look(Activity activity, View decor) {
        try {
            boolean enabled = on();
            if (enabled) {
                current = new WeakReference<>(activity);
                currentDecor = new WeakReference<>(decor);
                if (!rechecking) scheduleRecheck(decor);
            } else if (decor != null) {
                decor.removeCallbacks(RECHECK);
            }
            OFFERS.look(activity, decor, enabled);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            OFFERS.putBack();
        }
    }

    static void gone(Activity activity) {
        WeakReference<Activity> ref = current;
        if (ref != null && ref.get() == activity) {
            WeakReference<View> decorRef = currentDecor;
            View decor = decorRef == null ? null : decorRef.get();
            if (decor != null) decor.removeCallbacks(RECHECK);
            current = null;
            currentDecor = null;
        }
    }

    /** Re-walks once after React Native Fabric mounts views asynchronously outside decor's layout pass. */
    static void scheduleRecheck(View decor) {
        if (decor == null) return;
        decor.removeCallbacks(RECHECK);
        decor.postDelayed(RECHECK, RECHECK_MS);
    }

    static void recheck() {
        WeakReference<Activity> actRef = current;
        WeakReference<View> decorRef = currentDecor;
        Activity activity = actRef == null ? null : actRef.get();
        View decor = decorRef == null ? null : decorRef.get();
        if (activity == null || decor == null) return;
        rechecking = true;
        try {
            look(activity, decor);
        } finally {
            rechecking = false;
        }
    }

    /** From React Native's shared hooks (ReactAnswers): an answer's body with no Turbo offer open to you. */
    static byte[] response(byte[] body) {
        try {
            if (!on()) return body;
            WeakReference<View> decorRef = currentDecor;
            scheduleRecheck(decorRef == null ? null : decorRef.get());
            return HomeResponses.withoutTurboOffers(body);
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

    /**
     * Hook (ReplaceCalls of the Turbo router's call where the landing screen offers Turbo right after signing up): the
     * offer doesn't open.
     */
    public static void signup(Object router, Object host, Object screen, Object chat, Object first, Object second) {
        boolean skip = false;
        try {
            skip = on() && !Guard.failed(SIGNUP);
        } catch (Throwable error) {
            Guard.failed(SIGNUP, error);
        }
        if (!skip) offerTurbo(router, host, screen, chat, first, second);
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

    /** A bridge: the patch fills this with the Turbo router's call that opens an offer. */
    static void offerTurbo(Object router, Object host, Object screen, Object chat, Object first, Object second) {
    }

    /** A bridge: the patch fills this with a call of Settings' Turbo row. */
    static void drawTurboRow(boolean offer, Object onClick, Object modifier, Object other, Object composer, int changed) {
    }
}
