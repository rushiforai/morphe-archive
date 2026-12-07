package io.github.sabopura.violatv.layout;

import android.app.Activity;
import android.app.Application;
import android.view.View;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature G5. Twitch's Android screens offer Bits in a few views: the Bits button and picker by the chat's
 * input, the spending trays, and the buttons to buy them. While the switch is on, those views stay hidden
 * after each layout, and come back once it is off (see NamedViews).
 *
 * The chat's header draws Get Bits among its Compose buttons, which have no view of their own: there the feature
 * "Bits above the chat" (no switch of its own, as it needs a place in Twitch's code) tells the header's buttons that
 * Bits are off, as Twitch does where they can't be bought. The header keeps what it was told until its stream opens again.
 */
public final class Bits {
    private static final int FEATURE = Features.INTERFACE_HIDE_BITS;
    private static final int HEADER = Features.INTERFACE_HIDE_BITS_HEADER;
    /** The views that offer Bits, by resource name. */
    static final String[] VIEWS = {"bits_button", "bit_picker", "bits_picker", "bits_spending_container", "one_chat_bits_spending_view_container",
            "one_chat_bits_spend_progress", "bits_spend_progress", "promo_bits_button", "buy_bits_button", "chat_bits_container"};
    static final NamedViews HIDDEN = new NamedViews(VIEWS);
    /** Classes the header's lambda makes that are not the header buttons' eligibility. */
    private static final Set<Class<?>> OTHERS = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private Bits() {
    }

    /** From the app's start (see AppStart): looks at every screen after its layouts. */
    public static void start(Application app) {
        ScreenWatch.add(app, Bits::hide);
    }

    static void hide(Activity activity, View decor) {
        try {
            HIDDEN.look(activity, decor, on());
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            HIDDEN.putBack();
        }
    }

    /**
     * Hook (ReplaceReturn of the lambda that makes the chat header buttons' eligibility, among others R8 merged): the
     * eligibility with Bits off, which leaves Get Bits out of the header.
     */
    public static Object header(Object made) {
        try {
            if (!on() || Guard.failed(HEADER) || made == null || OTHERS.contains(made.getClass())) return made;
            boolean bits;
            try {
                bits = bitsOf(made);
            } catch (ClassCastException notTheEligibility) {
                // The lambda makes other things too: their class is remembered, so the cast is tried once each.
                OTHERS.add(made.getClass());
                return made;
            }
            return bits ? eligibility(followOf(made), subscriptionOf(made), promotionOf(made), false, upgradeOf(made)) : made;
        } catch (Throwable error) {
            Guard.failed(HEADER, error);
            return made;
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of the eligibility's isBitsButtonEnabled (a cast that fails for anything else). */
    static boolean bitsOf(Object eligibility) {
        return false;
    }

    /** A bridge: the patch fills this with a read of the eligibility's followState. */
    static Object followOf(Object eligibility) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the eligibility's subscriptionState. */
    static Object subscriptionOf(Object eligibility) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the eligibility's promoDiscount. */
    static Object promotionOf(Object eligibility) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the eligibility's canShowUpgradeButton. */
    static boolean upgradeOf(Object eligibility) {
        return false;
    }

    /** A bridge: the patch fills this with the eligibility's constructor (follow, subscription, promotion, bits, upgrade). */
    static Object eligibility(Object follow, Object subscription, Object promotion, boolean bits, boolean upgrade) {
        return null;
    }
}
