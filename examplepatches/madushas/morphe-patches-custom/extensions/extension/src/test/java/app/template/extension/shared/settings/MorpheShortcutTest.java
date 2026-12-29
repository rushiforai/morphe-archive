package app.template.extension.shared.settings;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Launcher shortcut target migration rules for upgraded installs. */
public class MorpheShortcutTest {

    private static final String PKG = "pdb.app";
    private static final String VIEW = "android.intent.action.VIEW";
    private static final String PDB_SETTINGS =
            "app.template.extension.pdb.PdbSettingsActivity";
    private static final String PDB_EXTRAS =
            "app.template.extension.pdb.PdbExtrasActivity";

    @Test
    public void sameTargetIsANoOp() {
        assertFalse(MorpheShortcut.needsPublish(
                true, VIEW, PKG, PDB_SETTINGS, PKG, PDB_SETTINGS));
    }

    @Test
    public void changedTargetIsUpdated() {
        assertTrue(MorpheShortcut.needsPublish(
                true, VIEW, PKG, PDB_EXTRAS, PKG, PDB_SETTINGS));
    }

    @Test
    public void migratedLegacyPdbShortcutIsUpdated() {
        // Upgraded Pdb installs still carry id morphe_settings with the removed
        // PdbExtrasActivity component; ensure() must replace it with PdbSettingsActivity.
        assertTrue(MorpheShortcut.needsPublish(
                true, VIEW, PKG, PDB_EXTRAS, PKG, PDB_SETTINGS));
        assertFalse(MorpheShortcut.matchesTarget(
                VIEW, PKG, PDB_EXTRAS, PKG, PDB_SETTINGS));
    }

    @Test
    public void legacyPhaseAiIdIsCleanedUp() {
        assertTrue(MorpheShortcut.isLegacyShortcutId("morphe_phaseai_settings"));
        assertFalse(MorpheShortcut.isLegacyShortcutId(MorpheShortcut.SHORTCUT_ID));
    }

    @Test
    public void absentOrMalformedShortcutIsPublished() {
        assertTrue(MorpheShortcut.needsPublish(
                false, null, null, null, PKG, PDB_SETTINGS));
        assertTrue(MorpheShortcut.needsPublish(
                true, VIEW, PKG, null, PKG, PDB_SETTINGS));
        assertTrue(MorpheShortcut.needsPublish(
                true, null, PKG, PDB_SETTINGS, PKG, PDB_SETTINGS));
        assertTrue(MorpheShortcut.needsPublish(
                true, "com.example.OTHER_ACTION", PKG, PDB_SETTINGS, PKG, PDB_SETTINGS));
        assertTrue(MorpheShortcut.needsPublish(
                true, VIEW, "other.pkg", PDB_SETTINGS, PKG, PDB_SETTINGS));
    }
}
