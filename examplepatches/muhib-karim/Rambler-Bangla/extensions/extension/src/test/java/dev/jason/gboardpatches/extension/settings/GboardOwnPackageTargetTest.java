package dev.jason.gboardpatches.extension.settings;
import java.util.*;
import org.junit.*;
import static org.junit.Assert.*;
/** The patched app only serves and targets its own package, whatever that package is named. */
public final class GboardOwnPackageTargetTest {
    private static final String OFFICIAL = "com.google.android.inputmethod.latin";
    private static final String RENAMED = "dev.jason.com.google.android.inputmethod.latin";
    private static final String CUSTOM = "com.example.keyboard";
    @Test public void settingsTargetsAreOnlyTheOwnPackage() {
        assertEquals(Arrays.asList(CUSTOM), GboardPatchesSettingsActivity.ownTargetSettingsPackages(CUSTOM));
        assertEquals(Arrays.asList(OFFICIAL), GboardPatchesSettingsActivity.ownTargetSettingsPackages(OFFICIAL));
        assertEquals(Collections.emptyList(), GboardPatchesSettingsActivity.ownTargetSettingsPackages(null));
        assertEquals(Collections.emptyList(), GboardPatchesSettingsActivity.ownTargetSettingsPackages(""));
    }
    @Test public void runtimeSettingsAreOnlyServedToTheOwnPackage() {
        assertTrue(GboardPatchesSettingsProvider.isTopRowSwipeSettingsCallerAllowed(CUSTOM, CUSTOM));
        assertTrue(GboardPatchesSettingsProvider.isTopRowSwipeSettingsCallerAllowed(OFFICIAL, OFFICIAL));
        // Another installed copy of Gboard is a different app and is not served.
        assertFalse(GboardPatchesSettingsProvider.isTopRowSwipeSettingsCallerAllowed(CUSTOM, OFFICIAL));
        assertFalse(GboardPatchesSettingsProvider.isTopRowSwipeSettingsCallerAllowed(OFFICIAL, RENAMED));
        assertFalse(GboardPatchesSettingsProvider.isTopRowSwipeSettingsCallerAllowed(CUSTOM, "com.example.spy"));
        assertFalse(GboardPatchesSettingsProvider.isTopRowSwipeSettingsCallerAllowed(null, CUSTOM));
    }
}
