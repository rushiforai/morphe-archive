package dev.jason.gboardpatches.extension.backuprestore;

import android.content.Context;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import java.util.*;

/** One module's pending restore differences as searchable, status-filterable cards. */
final class GboardPatchesRestorePreviewModuleFeature implements GboardPatchesSettingsContract.Feature {
    static final String CAT_CHANGED = "changed", CAT_ADDED = "added", CAT_REMOVED = "removed";
    private static final GboardPatchesBackupManager.ChangeStatus[] GROUP_ORDER = {
            GboardPatchesBackupManager.ChangeStatus.CHANGED, GboardPatchesBackupManager.ChangeStatus.ADDED, GboardPatchesBackupManager.ChangeStatus.REMOVED };
    private final Context context;
    private final GboardPatchesBackupManager.ModuleChange module;

    GboardPatchesRestorePreviewModuleFeature(Context context, GboardPatchesBackupManager.ModuleChange module) {
        this.context = context; this.module = module;
    }

    @Override public String getEntryTitle() { return GboardPatchesBackupModuleLabels.label(context, module.getModuleId(), module.getModuleName()); }
    @Override public String getEntrySummary() { return null; }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context active = host != null && host.getContext() != null ? host.getContext() : context;
        GboardPatchesRestorePreviewFeature.Counts counts = GboardPatchesRestorePreviewFeature.Counts.of(module);
        List<GboardInteractiveDiffView.DiffItem> items = buildDiffItems(active, module);
        List<GboardInteractiveCardsUi.FilterTab> tabs = new ArrayList<>();
        tabs.add(new GboardInteractiveCardsUi.FilterTab(GboardInteractiveDiffView.CATEGORY_ALL,
                GboardSettingsText.get(active, R.string.gboard_patches_interactive_all) + " (" + counts.differences() + ")"));
        GboardInteractiveDiffView.addCountTab(tabs, active, CAT_CHANGED, R.string.gboard_patches_backup_restore_preview_changed, counts.changed());
        GboardInteractiveDiffView.addCountTab(tabs, active, CAT_ADDED, R.string.gboard_patches_backup_restore_preview_added, counts.added());
        GboardInteractiveDiffView.addCountTab(tabs, active, CAT_REMOVED, R.string.gboard_patches_backup_restore_preview_removed, counts.removed());
        return new GboardPatchesSettingsContract.Screen(getEntryTitle(), text(R.string.gboard_patches_backup_restore_preview_title),
                getEntryTitle(), null, Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        text(R.string.gboard_patches_backup_restore_preview_module_overall),
                        GboardPatchesRestorePreviewFeature.Counts.summary(context, counts), GboardPatchesSettingsContract.StatusTone.INFO)),
                Collections.singletonList(GboardInteractiveDiffView.diffSection(active, items, tabs,
                        text(R.string.gboard_patches_backup_restore_preview_no_changes), text(R.string.gboard_patches_backup_filter_no_match))),
                GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    static List<GboardInteractiveDiffView.DiffItem> buildDiffItems(Context ctx, GboardPatchesBackupManager.ModuleChange module) {
        if (module == null || module.getKeys().isEmpty()) return Collections.emptyList();
        String curLabel = GboardSettingsText.get(ctx, R.string.gboard_patches_diff_current_label);
        String bakLabel = GboardSettingsText.get(ctx, R.string.gboard_patches_diff_backup_label);
        String absent = GboardSettingsText.get(ctx, R.string.gboard_patches_backup_restore_preview_absent);
        List<GboardInteractiveDiffView.DiffItem> items = new ArrayList<>();
        for (GboardPatchesBackupManager.ChangeStatus st : GROUP_ORDER) {
            String badge = GboardSettingsText.get(ctx, switch (st) {
                case ADDED -> R.string.gboard_patches_backup_restore_preview_added;
                case CHANGED -> R.string.gboard_patches_backup_restore_preview_changed;
                case REMOVED -> R.string.gboard_patches_backup_restore_preview_removed;
                case UNCHANGED -> R.string.gboard_patches_backup_restore_preview_unchanged;
            });
            for (GboardPatchesBackupManager.KeyChange k : module.getKeys()) {
                if (k.getStatus() != st) continue;
                String oldV = k.getCurrentValue() != null ? k.getCurrentValue() : absent;
                String newV = k.getBackupValue() != null ? k.getBackupValue() : absent;
                switch (st) {
                    case CHANGED -> items.add(new GboardInteractiveDiffView.DiffItem(k.getKey(), CAT_CHANGED, badge,
                            GboardInteractiveDiffView.Tone.CHANGED, curLabel, oldV, bakLabel, newV, null, k.getKey() + ": " + oldV + " -> " + newV));
                    case ADDED -> items.add(new GboardInteractiveDiffView.DiffItem(k.getKey(), CAT_ADDED, badge,
                            GboardInteractiveDiffView.Tone.ADDED, null, null, bakLabel, newV, null, k.getKey() + " = " + newV));
                    case REMOVED -> items.add(new GboardInteractiveDiffView.DiffItem(k.getKey(), CAT_REMOVED, badge,
                            GboardInteractiveDiffView.Tone.REMOVED, curLabel, oldV, null, null, null, k.getKey() + " = " + oldV));
                    case UNCHANGED -> { }
                }
            }
        }
        return items;
    }

    private String text(int res) { return GboardSettingsText.get(context, res); }
}
