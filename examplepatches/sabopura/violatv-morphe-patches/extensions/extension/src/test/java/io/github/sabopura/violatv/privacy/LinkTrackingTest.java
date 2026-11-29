package io.github.sabopura.violatv.privacy;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** Branch's tracking-off mode: read as on and kept on while the switch is on. */
public class LinkTrackingTest {
    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(Features.DEFAULT_ON.clone());
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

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
    public void offBranchKeepsItsOwnState() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.PRIVACY_LINK_TRACKING] = false;
        switches(values);
        assertFalse(LinkTracking.preference("bnc_tracking_state", false));
        assertFalse(LinkTracking.keepOff(false));
    }

    @Test
    public void aFailureLeavesBranchAlone() throws ReflectiveOperationException {
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.PRIVACY_LINK_TRACKING));
        assertFalse(LinkTracking.preference("bnc_tracking_state", false));
        assertTrue(Guard.failed(Features.PRIVACY_LINK_TRACKING));
        assertFalse(LinkTracking.keepOff(false));
    }
}
