package io.github.sabopura.violatv.privacy;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** Skipped while on, left to Twitch while off or failed. */
public class ExperimentRefreshTest extends Switches.TestCase {
    @Test
    public void onSkips() {
        assertTrue(ExperimentRefresh.stop());
    }

    @Test
    public void offLeavesItToTwitch() {
        Switches.defaultsWithOff(Features.PRIVACY_EXPERIMENT_REFRESH);
        assertFalse(ExperimentRefresh.stop());
    }

    @Test
    public void aFailureLeavesItToTwitchFromThenOn() {
        Switches.truncateAt(Features.PRIVACY_EXPERIMENT_REFRESH);
        assertFalse(ExperimentRefresh.stop());
        assertTrue(Guard.failed(Features.PRIVACY_EXPERIMENT_REFRESH));
        Switches.replace(Features.DEFAULT_ON.clone());
        assertFalse(ExperimentRefresh.stop());
    }
}
