package app.template.extension.mydialog;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The entry row anchors on the settings page's footer label. On a patched build the
 * footer label is rewritten ("Device ID" -> "ID ⚡<patch version>") by the FAB patch,
 * so matching the raw label alone hid the row on every patched build (the reported
 * "cant find a menu" bug). The matcher must accept both states and stay stable when
 * the patch version in the label bumps.
 */
public class MyDialogEntryTest {

    @Test
    public void ignoresGenericMainScreenSettingsLabel() {
        assertFalse(MyDialogEntry.isFooterMarker("Settings"));
    }

    @Test
    public void matchesTheSettingsScreenFirstRow() {
        assertTrue(MyDialogEntry.isFooterMarker("Username"));
    }

    @Test
    public void matchesTheRawFooterLabel() {
        assertTrue(MyDialogEntry.isFooterMarker("Device ID"));
    }

    @Test
    public void matchesThePatchedFooterLabel() {
        assertTrue(MyDialogEntry.isFooterMarker("ID \u26a15.4"));
    }

    @Test
    public void staysStableWhenThePatchVersionBumps() {
        assertTrue(MyDialogEntry.isFooterMarker("ID \u26a118.9"));
        assertTrue(MyDialogEntry.isFooterMarker("ID \u26a10.7.5"));
    }

    @Test
    public void matchesWhenTheLabelCarriesTheValueSuffix() {
        // The footer row's TextView may render label+value together.
        assertTrue(MyDialogEntry.isFooterMarker("Device ID: 7712345678"));
        assertTrue(MyDialogEntry.isFooterMarker("ID \u26a15.4: 7712345678"));
    }

    @Test
    public void rejectsUnrelatedSettingsText() {
        assertFalse(MyDialogEntry.isFooterMarker("Device"));
        assertFalse(MyDialogEntry.isFooterMarker("ID"));
        assertFalse(MyDialogEntry.isFooterMarker("Sign Out"));
        assertFalse(MyDialogEntry.isFooterMarker("Terms and conditions"));
        assertFalse(MyDialogEntry.isFooterMarker("Device ID Card"));
        assertFalse(MyDialogEntry.isFooterMarker("App Version"));
        assertFalse(MyDialogEntry.isFooterMarker("Help center"));
    }
}