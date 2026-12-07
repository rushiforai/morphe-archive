package io.github.sabopura.violatv.rewards;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Retry;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature F2. A channel's Drops notice shows a Drop as claimable by taking on a state that holds it, and
 * claims it when its Claim button is tapped, which hands the notice's presenter a tap event that holds the
 * Drop. While the switch is on, as soon as the notice shows a Drop as claimable, the presenter is handed that
 * same tap event, once per Drop for each start of the app: the same claim, analytics and screen as a tap.
 */
public final class Drops {
    private static final int FEATURE = Features.REWARDS_DROPS;
    /**
     * The Drops claimed since the app started, by their instance ID: one still shown claimable after a wait that
     * doubles is claimed again, a few times (the claim was lost on a weak network: QA 1.1.0, Q6-R3-58).
     */
    static final Retry CLAIMED = new Retry();

    private Drops() {
    }

    /**
     * Hook (ReplaceCalls of the presenter's state change in the notice's lambda): changes it, once, then claims a
     * claimable Drop. An error of the presenter's goes on to Twitch as it would without ViolaTV; one of the claim
     * stops the feature.
     */
    public static void state(Object presenter, Object state) {
        boolean pushed = false;
        try {
            push(presenter, state);
            pushed = true;
            if (Settings.enabled(FEATURE) && !Guard.failed(FEATURE)) claim(presenter, state);
        } catch (Throwable error) {
            if (!pushed) throw error;
            Guard.failed(FEATURE, error);
        }
    }

    /** Hands [presenter] the tap on the Claim button of the Drop [state] holds, if it holds one not claimed yet. */
    static void claim(Object presenter, Object state) {
        Object drop;
        try {
            drop = claimOf(state);
        } catch (ClassCastException notClaimable) {
            return;
        }
        String id = drop == null ? null : String.valueOf(instanceId(drop));
        if (id == null || !CLAIMED.due(id)) return;
        CLAIMED.failed(id);
        handle(handler(presenter, tapCase()), tap(drop));
    }

    /** A bridge: the patch fills this with the Drop's getDropInstanceId(). */
    static String instanceId(Object drop) {
        return null;
    }

    /** A bridge: the patch fills this with the presenter's state change. */
    static void push(Object presenter, Object state) {
    }

    /** A bridge: the patch fills this with a read of the Drop a claimable state holds (a cast that fails for other states). */
    static Object claimOf(Object state) {
        return null;
    }

    /** A bridge: the patch fills this with a new notice lambda for [presenter] and the case [key]. */
    static Object handler(Object presenter, int key) {
        return null;
    }

    /** A bridge: the patch fills this with a new tap on the Claim button for [drop]. */
    static Object tap(Object drop) {
        return null;
    }

    /** A bridge: the patch fills this with the notice lambda's invoke. */
    static Object handle(Object handler, Object event) {
        return null;
    }

    /** A bridge: the patch fills this with the case of the notice's lambda that takes the notice's taps. */
    static int tapCase() {
        return -1;
    }
}
