package dev.jason.gboardpatches.extension.settings;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardPatchesSettingsScrollStateTest {
    @Test public void nestedBackNavigationRestoresEachParentPosition() {
        GboardPatchesSettingsScrollState state = new GboardPatchesSettingsScrollState(); state.enterFeature(true, 480); state.enterFeature(false, 760);
        assertEquals(760, state.leaveFeature(false)); assertEquals(480, state.leaveFeature(true));
    }
    @Test public void directFeaturePathReturnsToTopForSyntheticAncestors() {
        GboardPatchesSettingsScrollState state = new GboardPatchesSettingsScrollState(); state.resetForDirectPath(2);
        assertEquals(0, state.leaveFeature(false)); assertEquals(0, state.leaveFeature(false)); assertEquals(0, state.leaveFeature(true));
    }
}
