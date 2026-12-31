package io.github.sabopura.violatv.privacy;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** Skipped while on, left to Twitch while off or failed. */
public class ComscoreTest extends Switches.TestCase {
    @Test
    public void onSkips() {
        assertTrue(Comscore.stop());
    }

    @Test
    public void offLeavesItToTwitch() {
        Switches.defaultsWithOff(Features.PRIVACY_COMSCORE);
        assertFalse(Comscore.stop());
    }

    @Test
    public void aFailureLeavesItToTwitchFromThenOn() {
        Switches.truncateAt(Features.PRIVACY_COMSCORE);
        assertFalse(Comscore.stop());
        assertTrue(Guard.failed(Features.PRIVACY_COMSCORE));
        Switches.replace(Features.DEFAULT_ON.clone());
        assertFalse(Comscore.stop());
    }
}
