package io.github.sabopura.violatv.privacy;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** Branch's tracking-off mode: read as on and kept on while the switch is on. */
public class LinkTrackingTest extends Switches.TestCase {
    @Test
    public void onTrackingReadsAsOffAndStaysOff() {
        assertTrue(LinkTracking.preference("bnc_tracking_state", false));
        assertTrue(LinkTracking.keepOff(false));
        assertFalse(LinkTracking.keepOff(true));
    }

    @Test
    public void onOtherPreferencesReadAsStored() {
        assertFalse(LinkTracking.preference("bnc_limit_facebook_tracking", false));
        assertTrue(LinkTracking.preference("bnc_limit_facebook_tracking", true));
        assertTrue(LinkTracking.preference("bnc_tracking_state", true));
    }

    @Test
    public void offBranchKeepsItsOwnState() {
        Switches.defaultsWithOff(Features.PRIVACY_LINK_TRACKING);
        assertFalse(LinkTracking.preference("bnc_tracking_state", false));
        assertFalse(LinkTracking.keepOff(false));
    }

    @Test
    public void aFailureLeavesBranchAlone() {
        Switches.truncateAt(Features.PRIVACY_LINK_TRACKING);
        assertFalse(LinkTracking.preference("bnc_tracking_state", false));
        assertTrue(Guard.failed(Features.PRIVACY_LINK_TRACKING));
        assertFalse(LinkTracking.keepOff(false));
    }
}
