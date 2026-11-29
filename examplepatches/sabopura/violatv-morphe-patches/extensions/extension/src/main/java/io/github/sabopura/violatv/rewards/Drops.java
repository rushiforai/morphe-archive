package io.github.sabopura.violatv.rewards;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature F2. A channel's Drops notice shows a Drop as claimable by taking on a state that holds it, and
 * claims it when its Claim button is tapped, which hands the notice's presenter a tap event that holds the
 * Drop. While the switch is on, as soon as the notice shows a Drop as claimable, the presenter is handed that
 * same tap event, once per Drop for each start of the app: the same claim, analytics and screen as a tap.
 */
public final class Drops {
    private static final int FEATURE = Features.REWARDS_DROPS;
    /** The Drops claimed since the app started, by their instance ID. */
    private static final Set<String> CLAIMED = Collections.synchronizedSet(new HashSet<>());

    private Drops() {
    }

    /** Hook (ReplaceCalls of the presenter's state change in the notice's lambda): claims a claimable Drop. */
    public static void state(Object presenter, Object state) {
        boolean pushed = false;
        try {
            push(presenter, state);
            pushed = true;
            if (Settings.enabled(FEATURE) && !Guard.failed(FEATURE)) claim(presenter, state);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        if (!pushed) push(presenter, state);
    }

    /** Hands [presenter] the tap on the Claim button of the Drop [state] holds, if it holds one not claimed yet. */
    static void claim(Object presenter, Object state) {
        Object drop;
        try {
            drop = claimOf(state);
        } catch (ClassCastException notClaimable) {
            return;
        }
        if (drop == null || !CLAIMED.add(String.valueOf(instanceId(drop)))) return;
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
