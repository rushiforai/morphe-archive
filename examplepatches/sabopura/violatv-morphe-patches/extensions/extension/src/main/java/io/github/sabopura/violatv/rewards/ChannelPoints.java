package io.github.sabopura.violatv.rewards;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Retry;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature F1. While you watch a channel signed in, Twitch offers a bonus every so often as a chest
 * by the chat, which you claim by tapping it. A channel's points provider takes in each new points
 * model; while the switch is on, a model that offers a bonus not yet claimed gets it claimed at once,
 * through the same call a tap makes.
 */
public final class ChannelPoints {
    /** The points model's class, whose name R8 keeps. */
    static final String MODEL = "tv.twitch.android.models.communitypoints.CommunityPointsModel";
    private static final int FEATURE = Features.REWARDS_CHANNEL_POINTS;
    /**
     * The bonuses claimed. A model repeats its offer until the claim comes back, so one is claimed again only when a
     * model still offers it after a wait that doubles, a few times: the claim was lost on a weak network
     * (QA 1.1.0, Q6-R3-58).
     */
    static final Retry CLAIMED = new Retry();

    private ChannelPoints() {
    }

    /**
     * Hook (SkipIf at the entry of the provider's update lambda, which never skips): claims the bonus
     * [value] offers, when it is a points model, through the provider [lambda] holds.
     */
    public static boolean update(Object lambda, Object value) {
        try {
            if (value == null || !MODEL.equals(value.getClass().getName()) || !Settings.enabled(FEATURE) || Guard.failed(FEATURE)) {
                return false;
            }
            Object offer = offer(value);
            String id = offer == null ? null : offerId(offer);
            if (id != null && !id.isEmpty() && CLAIMED.due(id)) {
                CLAIMED.failed(id);
                claim(provider(lambda), id, null);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return false;
    }

    /** A bridge: the patch fills this with a read of the provider the update lambda holds. */
    static Object provider(Object lambda) {
        return null;
    }

    /** A bridge: the patch fills this with a call of the model's getClaim(). */
    static Object offer(Object model) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the offer's ID. */
    static String offerId(Object offer) {
        return null;
    }

    /** A bridge: the patch fills this with a call of the provider's claim (ID, chat mode). */
    static void claim(Object provider, String id, Object mode) {
    }
}
