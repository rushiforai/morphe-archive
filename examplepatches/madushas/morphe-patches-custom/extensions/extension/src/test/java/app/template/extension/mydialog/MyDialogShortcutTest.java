package app.template.extension.mydialog;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/**
 * The launcher long-press shortcut for Morphe settings: dynamic shortcut on the
 * app's own icon (no second home-screen icon), label per the naming convention,
 * icon from the host app's own settings drawable, published at app start.
 */
public class MyDialogShortcutTest {

    @Test
    public void shortcutIdIsStable() {
        assertEquals("morphe_settings", MyDialogShortcut.SHORTCUT_ID);
    }

    @Test
    public void labelFollowsTheNamingConvention() {
        assertEquals("Morphe settings", MyDialogShortcut.shortcutLabel());
    }

    @Test
    public void iconUsesTheHostAppsOwnSettingsDrawable() {
        assertEquals("app_assets_images_icons_settings", MyDialogShortcut.iconResourceName());
    }

    @Test
    public void publishesWhenNoShortcutExistsYet() {
        assertTrue(MyDialogShortcut.needsPublish(Collections.<String>emptyList()));
        assertTrue(MyDialogShortcut.needsPublish(Arrays.asList("other_shortcut")));
    }

    @Test
    public void doesNotPublishTwice() {
        assertFalse(MyDialogShortcut.needsPublish(Arrays.asList("other", MyDialogShortcut.SHORTCUT_ID)));
    }

    @Test
    public void targetActivityIsTheSettingsActivity() {
        assertTrue(MyDialogShortcut.targetActivityClass().isAssignableFrom(MyDialogSettingsActivity.class)
                || MyDialogSettingsActivity.class.isAssignableFrom(MyDialogShortcut.targetActivityClass()));
    }

    @Test
    public void shortcutIsRankedFirst() {
        assertEquals(0, MyDialogShortcut.shortcutRank());
    }
}