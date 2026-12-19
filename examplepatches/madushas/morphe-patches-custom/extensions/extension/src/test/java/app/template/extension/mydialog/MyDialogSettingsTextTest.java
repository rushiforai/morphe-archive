package app.template.extension.mydialog;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Pins the settings menu's section layout and the static note texts so the
 * built-in/permissions info always matches what the patches actually do.
 */
public class MyDialogSettingsTextTest {

    @Test
    public void sectionsAreSplitPrivacyPermissionsViewerBuiltIn() {
        assertEquals(
                java.util.Arrays.asList("Privacy", "Permissions", "Data viewer",
                        "Appearance", "Built-in changes"),
                MyDialogSettingsText.sectionTitles());
    }

    @Test
    public void dataViewerEmptyStateExplainsRedactionAndCapture() {
        String empty = MyDialogSettingsText.dataViewerEmpty();
        assertTrue(empty.contains("balance"));
        assertTrue(empty.contains("Tokens"));
        assertTrue(empty.contains("device"));
    }

    @Test
    public void builtInNoteListsTheRemovedPermissionCluster() {
        String note = MyDialogSettingsText.builtInNote();
        for (String fragment : new String[] {
                "AI assistant removal",
                "hidden feature flags",
                "long-press shortcut",
        }) {
            assertTrue("note should mention " + fragment, note.contains(fragment));
        }
    }

    @Test
    public void permissionsNoteNamesTheStrippedClusterAndKeptFeatures() {
        String note = MyDialogSettingsText.permissionsNote();
        assertTrue(note.contains("AD_ID"));
        assertTrue(note.contains("ACCESS_ADSERVICES"));
        assertTrue(note.contains("install-referrer"));
        assertTrue(note.contains("Firebase Analytics"));
        // the conservative scope must stay visible: features keep their prompts
        assertTrue(note.contains("SMS"));
        assertTrue(note.contains("phone"));
    }

    @Test
    public void permissionsSectionIsInformationalNotAToggle() {
        // No runtime permission toggles ship: the strip is patch-time and cannot
        // be honoured by a switch (the pause semantics exclude manifest residue).
        assertTrue(MyDialogSettingsText.permissionsNote().startsWith("Removed"));
        assertFalse(MyDialogSettingsText.permissionsNote().contains("Toggle"));
    }
}