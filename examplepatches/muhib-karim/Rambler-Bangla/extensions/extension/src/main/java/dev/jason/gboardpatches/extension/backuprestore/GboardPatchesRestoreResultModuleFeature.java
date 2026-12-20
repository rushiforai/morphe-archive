package dev.jason.gboardpatches.extension.backuprestore;

import android.content.Context;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import java.util.*;

/** One module's restored keys: attention first, then removed, then matched. */
final class GboardPatchesRestoreResultModuleFeature implements GboardPatchesSettingsContract.Feature {
    static final String CAT_ATTENTION = "attention", CAT_REMOVED = "removed", CAT_MATCHED = "matched";
    private enum Group { ATTENTION, REMOVED, MATCHED }
    private final Context context;
    private final GboardPatchesBackupManager.ModuleResult module;

    GboardPatchesRestoreResultModuleFeature(Context context, GboardPatchesBackupManager.ModuleResult module) {
        this.context = context; this.module = module;
    }

    @Override public String getEntryTitle() { return GboardPatchesBackupModuleLabels.label(context, module.getModuleId(), module.getModuleName()); }
    @Override public String getEntrySummary() { return null; }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context active = host != null && host.getContext() != null ? host.getContext() : context;
        List<GboardInteractiveDiffView.DiffItem> items = buildResultItems(active, module);
        int attention = 0, removed = 0, matched = 0;
        for (GboardInteractiveDiffView.DiffItem i : items) {
            if (CAT_ATTENTION.equals(i.categoryId)) attention++; else if (CAT_REMOVED.equals(i.categoryId)) removed++; else matched++;
        }
        List<GboardInteractiveCardsUi.FilterTab> tabs = new ArrayList<>();
        tabs.add(new GboardInteractiveCardsUi.FilterTab(GboardInteractiveDiffView.CATEGORY_ALL,
                GboardSettingsText.get(active, R.string.gboard_patches_interactive_all) + " (" + items.size() + ")"));
        GboardInteractiveDiffView.addCountTab(tabs, active, CAT_ATTENTION, R.string.gboard_patches_backup_restore_result_attention_title, attention);
        GboardInteractiveDiffView.addCountTab(tabs, active, CAT_REMOVED, R.string.gboard_patches_backup_restore_result_group_removed, removed);
        GboardInteractiveDiffView.addCountTab(tabs, active, CAT_MATCHED, R.string.gboard_patches_backup_restore_result_group_matched, matched);
        GboardPatchesRestoreResultFeature.Counts counts = GboardPatchesRestoreResultFeature.Counts.of(module);
        boolean success = module.getStatus() == GboardPatchesBackupManager.ModuleStatus.SUCCESS && counts.attention == 0;
        String statusText = GboardPatchesRestoreResultFeature.moduleStatus(context, module.getStatus())
                + (module.getMessage() != null ? " · " + module.getMessage() : "");
        String totals = counts.summary(context);
        return new GboardPatchesSettingsContract.Screen(getEntryTitle(), GboardSettingsText.get(context, R.string.gboard_patches_backup_restore_result_title),
                getEntryTitle(), null, Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        GboardSettingsText.get(context, R.string.gboard_patches_backup_restore_result_module_overall),
                        totals.isEmpty() ? statusText : statusText + "\n" + totals,
                        success ? GboardPatchesSettingsContract.StatusTone.INFO : GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.singletonList(GboardInteractiveDiffView.diffSection(active, items, tabs,
                        GboardSettingsText.get(context, R.string.gboard_patches_backup_restore_result_no_keys),
                        GboardSettingsText.get(context, R.string.gboard_patches_backup_filter_no_match))),
                GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    static List<GboardInteractiveDiffView.DiffItem> buildResultItems(Context ctx, GboardPatchesBackupManager.ModuleResult module) {
        if (module == null || module.getKeys().isEmpty()) return Collections.emptyList();
        List<GboardInteractiveDiffView.DiffItem> items = new ArrayList<>();
        for (Group group : Group.values()) {
            String badge = GboardSettingsText.get(ctx, switch (group) {
                case ATTENTION -> R.string.gboard_patches_backup_restore_result_attention_title;
                case REMOVED -> R.string.gboard_patches_backup_restore_result_group_removed;
                case MATCHED -> R.string.gboard_patches_backup_restore_result_group_matched;
            });
            String cat = switch (group) { case ATTENTION -> CAT_ATTENTION; case REMOVED -> CAT_REMOVED; case MATCHED -> CAT_MATCHED; };
            GboardInteractiveDiffView.Tone tone = switch (group) {
                case ATTENTION -> GboardInteractiveDiffView.Tone.ATTENTION;
                case REMOVED -> GboardInteractiveDiffView.Tone.REMOVED;
                case MATCHED -> GboardInteractiveDiffView.Tone.RESTORED;
            };
            String hint = switch (group) {
                case ATTENTION -> null;
                case REMOVED -> GboardSettingsText.get(ctx, R.string.gboard_patches_backup_key_removed);
                case MATCHED -> GboardSettingsText.get(ctx, R.string.gboard_patches_backup_key_restored);
            };
            for (GboardPatchesBackupManager.KeyResult k : module.getKeys()) {
                Group kGroup = switch (k.getStatus()) { case RESTORED -> Group.MATCHED; case REMOVED -> Group.REMOVED; case FAILED, PREVIOUS_VALUE_RESTORED -> Group.ATTENTION; };
                if (kGroup != group) continue;
                String note = group == Group.ATTENTION ? GboardPatchesRestoreResultFeature.keyStatus(ctx, k.getStatus()) : hint;
                items.add(new GboardInteractiveDiffView.DiffItem(k.getKey(), cat, badge, tone, null, null, null, null, note,
                        note != null && !note.isEmpty() ? k.getKey() + " (" + note + ")" : k.getKey()));
            }
        }
        return items;
    }
}
