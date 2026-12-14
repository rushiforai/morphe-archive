package app.template.extension.hevalcontrols.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Intent;

import org.junit.Before;
import org.junit.Test;

/**
 * The AppComponentFactory hook's decision. The Android stubs answer defaults (getAction() is null),
 * so the action cases run on the package-private (className, action, host) seam.
 */
public class MountHostTest {
    private static final String HOST = "com.example.app.HostActivity";
    private static final String OTHER = "com.example.app.MainActivity";

    @Before
    public void disarm() {
        MountHost.armed = false;
    }

    @Test
    public void onlyTheHostWithOurActionBecomesTheScreen() {
        assertEquals(MountHost.ACTIVITY, MountHost.className(HOST, MountHost.ACTION, HOST));
        assertEquals("app.template.extension.hevalcontrols.ui.HevalControlsActivity", MountHost.ACTIVITY);
        assertEquals("app.template.extension.hevalcontrols.OPEN", MountHost.ACTION);
    }

    @Test
    public void noActionOrAnotherActionKeepsTheHost() {
        assertEquals(HOST, MountHost.className(HOST, null, HOST));
        assertEquals(HOST, MountHost.className(HOST, Intent.ACTION_VIEW, HOST));
        assertEquals(HOST, MountHost.className(HOST, "android.intent.action.MAIN", HOST));
        assertEquals(HOST, MountHost.className(HOST, MountHost.ACTION + "X", HOST));
    }

    @Test
    public void anotherClassKeepsItsName() {
        assertEquals(OTHER, MountHost.className(OTHER, MountHost.ACTION, HOST));
        assertEquals(OTHER, MountHost.className(OTHER, null, HOST));
        assertNull(MountHost.className(null, MountHost.ACTION, HOST));
    }

    @Test
    public void noHostChosenNeverSwaps() {
        assertEquals(HOST, MountHost.className(HOST, MountHost.ACTION, ""));
        assertEquals(HOST, MountHost.className(HOST, MountHost.ACTION, null));
        assertEquals("", MountHost.className("", MountHost.ACTION, ""));
    }

    @Test
    public void theUnpatchedStubHasNoHost() {
        assertEquals("", MountHost.hostActivity());
    }

    @Test
    public void factoryCallArmsAndPassesThrough() {
        // Null intent: unchanged, and the hook counts as armed.
        assertEquals(HOST, MountHost.className(HOST, null));
        assertTrue(MountHost.armed);

        MountHost.armed = false;
        // A stub Intent answers a null action, and the unpatched stub has no host: unchanged.
        assertEquals(HOST, MountHost.className(HOST, new Intent(MountHost.ACTION)));
        assertTrue(MountHost.armed);

        MountHost.armed = false;
        assertNull(MountHost.className(null, null));
        assertTrue(MountHost.armed);
    }
}
