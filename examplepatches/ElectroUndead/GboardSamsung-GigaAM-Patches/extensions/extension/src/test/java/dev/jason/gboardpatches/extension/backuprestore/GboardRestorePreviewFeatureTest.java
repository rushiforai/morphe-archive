package dev.jason.gboardpatches.extension.backuprestore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

@RunWith(RobolectricTestRunner.class)
public final class GboardRestorePreviewFeatureTest {

    @Test
    public void previewBuildsStickyPrimaryActionAndFiltersTelemetryNoise() {
        Context ctx = RuntimeEnvironment.getApplication();
        GboardPatchesBackupManager.ModuleChange core =
                new GboardPatchesBackupManager.ModuleChange(
                        "core",
                        "Core Patches settings",
                        Arrays.asList(
                                new GboardPatchesBackupManager.KeyChange(
                                        "pref_amoled_black_enabled",
                                        GboardPatchesBackupManager.ChangeStatus.CHANGED,
                                        "boolean · false",
                                        "boolean · true"),
                                new GboardPatchesBackupManager.KeyChange(
                                        "pref_new_settings_seen_ids",
                                        GboardPatchesBackupManager.ChangeStatus.CHANGED,
                                        "string · old",
                                        "string · new"),
                                new GboardPatchesBackupManager.KeyChange(
                                        "user_contacts_count",
                                        GboardPatchesBackupManager.ChangeStatus.CHANGED,
                                        "int · 3344",
                                        "int · 2776"),
                                new GboardPatchesBackupManager.KeyChange(
                                        "clipboard_pinned_item_char_number",
                                        GboardPatchesBackupManager.ChangeStatus.CHANGED,
                                        "string · 1 2 3",
                                        "string · 1 2"),
                                new GboardPatchesBackupManager.KeyChange(
                                        "pref_frosted_glass_enabled",
                                        GboardPatchesBackupManager.ChangeStatus.UNCHANGED,
                                        "boolean · false",
                                        "boolean · false")));
        GboardPatchesBackupManager.ModuleChange clipboard =
                new GboardPatchesBackupManager.ModuleChange(
                        "clipboard",
                        "Clipboard",
                        Collections.singletonList(
                                new GboardPatchesBackupManager.KeyChange(
                                        "pref_clipboard_enabled",
                                        GboardPatchesBackupManager.ChangeStatus.UNCHANGED,
                                        "boolean · true",
                                        "boolean · true")));
        GboardPatchesBackupManager.RestorePreview preview =
                new GboardPatchesBackupManager.RestorePreview(
                        Arrays.asList(core, clipboard), 0, 4, 0, 2);

        Set<String> selected = new LinkedHashSet<>(Arrays.asList("core", "clipboard"));
        GboardPatchesRestorePreviewFeature feature =
                new GboardPatchesRestorePreviewFeature(
                        ctx, "{}", selected, preview,
                        GboardPatchesBackupManager.RestoreMode.MERGE);

        List<GboardRestorePickerView.ModuleItem> items = feature.buildModuleItems();
        assertEquals(2, items.size());
        assertEquals(1, items.get(0).changeCount());
        assertEquals(0, items.get(1).changeCount());
        assertTrue(feature.canRestoreNow());

        RecordingHost host = new RecordingHost(ctx);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreen(host);
        assertNotNull(screen.getPrimaryAction());
        assertTrue(screen.getPrimaryAction().isEnabled());

        // Deselecting the only module with changes disables primary action with clear "No changes" label
        feature.toggleModuleSelection(host, "core");
        assertFalse(feature.canRestoreNow());
        assertFalse(host.lastPrimaryEnabled);
        assertEquals("No changes", host.lastPrimaryTitle);

        // Selecting all restores primary action
        feature.setModulesSelected(host, Arrays.asList("core", "clipboard"), true);
        assertTrue(feature.canRestoreNow());
        assertTrue(host.lastPrimaryEnabled);

        // Switching to Custom mode enables per-key selection
        feature.switchPickerMode(host, GboardRestorePickerView.PickerMode.CUSTOM);
        assertEquals(GboardRestorePickerView.PickerMode.CUSTOM, feature.getPickerMode());
        assertTrue(feature.canRestoreNow());
        feature.toggleKeySelection(host, "core", "pref_amoled_black_enabled");
        assertFalse(feature.canRestoreNow());
        assertFalse(host.lastPrimaryEnabled);
        feature.toggleKeySelection(host, "core", "pref_amoled_black_enabled");
        assertTrue(feature.canRestoreNow());
        assertTrue(host.lastPrimaryEnabled);
    }

    @Test
    public void resultScreenExposesStickyRestartPrimaryAction() {
        Context ctx = RuntimeEnvironment.getApplication();
        GboardPatchesBackupManager.RestoreResult result =
                new GboardPatchesBackupManager.RestoreResult(
                        true, false, 1, 3, 0, true, null, Collections.emptyList());
        GboardPatchesRestoreResultFeature resultFeature =
                new GboardPatchesRestoreResultFeature(ctx, result);
        GboardPatchesSettingsContract.Screen screen =
                resultFeature.buildScreen(new RecordingHost(ctx));
        assertNotNull(screen.getPrimaryAction());
        assertTrue(screen.getPrimaryAction().isEnabled());
    }

    private static final class RecordingHost implements GboardPatchesSettingsContract.Host {
        private final Context context;
        boolean lastPrimaryEnabled;
        String lastPrimaryTitle;

        RecordingHost(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void refresh() {
        }

        @Override
        public void openFeature(GboardPatchesSettingsContract.Feature feature) {
        }

        @Override
        public void showChoiceDialog(String title, String[] labels, String[] values,
                String currentValue, String customValue, Runnable customAction,
                GboardPatchesSettingsContract.StringValueConsumer valueConsumer) {
        }

        @Override
        public void showPositiveIntegerDialog(String title, String hint, int initialValue,
                GboardPatchesSettingsContract.PositiveIntegerConsumer consumer) {
        }

        @Override
        public void showTextInputDialog(String title, String hint, String initialValue,
                GboardPatchesSettingsContract.TextValueConsumer consumer) {
        }

        @Override
        public void showPreviewDialog(GboardPatchesSettingsContract.PreviewSpec previewSpec) {
        }

        @Override
        public void showManagedDialog(GboardPatchesSettingsContract.ManagedDialogAction action) {
        }

        @Override
        public void createTextDocument(String fileName, String mimeType, String text,
                Runnable completionAction) {
        }

        @Override
        public void openTextDocument(String[] mimeTypes,
                GboardPatchesSettingsContract.StringValueConsumer valueConsumer) {
        }

        @Override
        public void updatePrimaryAction(String title, String summary, boolean enabled) {
            this.lastPrimaryTitle = title;
            this.lastPrimaryEnabled = enabled;
        }
    }
}
