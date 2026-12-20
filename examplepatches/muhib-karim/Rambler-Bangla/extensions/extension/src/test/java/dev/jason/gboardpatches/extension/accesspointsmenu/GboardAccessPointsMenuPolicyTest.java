package dev.jason.gboardpatches.extension.accesspointsmenu;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardAccessPointsMenuPolicyTest {
    @Test public void exactBooleanMirrorsSwitchInBothDirections() {
        assertEquals(Boolean.TRUE, GboardAccessPointsMenuPolicy.mirrorSwitch("enable_access_points_menu_redesign", Boolean.FALSE, true));
        assertEquals(Boolean.FALSE, GboardAccessPointsMenuPolicy.mirrorSwitch("enable_access_points_menu_redesign", Boolean.TRUE, false));
        assertSame(Boolean.TRUE, GboardAccessPointsMenuPolicy.mirrorSwitch("unrelated", Boolean.TRUE, false));
        assertEquals("false", GboardAccessPointsMenuPolicy.mirrorSwitch("enable_access_points_menu_redesign", "false", true));
    }
}
