package dev.jason.gboardpatches.extension.backuprestore.flagstore;

import android.content.Context;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.backuprestore.GboardInteractiveDiffView;
import dev.jason.gboardpatches.extension.settings.*;
import java.util.*;

/** Read-only complete semantic diff shown before a raw replacement is applied. */
final class GboardFlagStoreDiffSettingsFeature implements GboardPatchesSettingsContract.Feature {
    static final String CAT_CHANGED = "changed", CAT_ADDED = "added", CAT_REMOVED = "removed";
    private final Context context;
    private final String fileName;
    private final byte[] replacement;
    private final GboardFlagStoreDiff.Result diff;

    GboardFlagStoreDiffSettingsFeature(Context context, String fileName, byte[] replacement, GboardFlagStoreDiff.Result diff) {
        this.context = context; this.fileName = fileName; this.replacement = replacement.clone(); this.diff = diff;
    }

    @Override public String getEntryTitle() { return text(R.string.gboard_patches_backup_restore_preview_title); }
    @Override public String getEntrySummary() { return ""; }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context activeCtx = host != null && host.getContext() != null ? host.getContext() : context;
        String summary = text(R.string.gboard_flag_store_diff_summary, diff.getCurrentValueCount(), diff.getReplacementValueCount(),
                diff.count(GboardFlagStoreDiff.Change.CHANGED), diff.count(GboardFlagStoreDiff.Change.ADDED), diff.count(GboardFlagStoreDiff.Change.REMOVED));
        List<GboardInteractiveDiffView.DiffItem> items = buildDiffItems(activeCtx, diff);
        List<GboardInteractiveCardsUi.FilterTab> tabs = new ArrayList<>();
        tabs.add(new GboardInteractiveCardsUi.FilterTab(GboardInteractiveDiffView.CATEGORY_ALL,
                GboardSettingsText.get(activeCtx, R.string.gboard_patches_interactive_all) + " (" + diff.getDifferences().size() + ")"));
        GboardInteractiveDiffView.addCountTab(tabs, activeCtx, CAT_CHANGED, R.string.gboard_patches_backup_restore_preview_changed, diff.count(GboardFlagStoreDiff.Change.CHANGED));
        GboardInteractiveDiffView.addCountTab(tabs, activeCtx, CAT_ADDED, R.string.gboard_patches_backup_restore_preview_added, diff.count(GboardFlagStoreDiff.Change.ADDED));
        GboardInteractiveDiffView.addCountTab(tabs, activeCtx, CAT_REMOVED, R.string.gboard_patches_backup_restore_preview_removed, diff.count(GboardFlagStoreDiff.Change.REMOVED));

        List<GboardPatchesSettingsContract.Section> sections = Collections.singletonList(items.isEmpty()
                ? new GboardPatchesSettingsContract.Section(text(R.string.gboard_flag_store_diff_no_changes),
                        Collections.singletonList(new GboardPatchesSettingsContract.InfoRow(fileName, text(R.string.gboard_flag_store_diff_identical), true)))
                : GboardInteractiveDiffView.diffSection(activeCtx, items, tabs, text(R.string.gboard_flag_store_diff_identical), text(R.string.gboard_patches_backup_filter_no_match)));
        return new GboardPatchesSettingsContract.Screen(getEntryTitle(), "Gboard Patches", getEntryTitle(), null,
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(fileName, summary, GboardPatchesSettingsContract.StatusTone.INFO)),
                sections, GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT,
                new GboardPatchesSettingsContract.DangerRow(text(R.string.gboard_flag_store_replacement_apply_title), null, true,
                        () -> applyAndRestart(host), text(R.string.gboard_flag_store_replacement_apply_confirm_title), text(R.string.gboard_flag_store_replacement_apply_confirm_message)));
    }

    static List<GboardInteractiveDiffView.DiffItem> buildDiffItems(Context ctx, GboardFlagStoreDiff.Result diff) {
        if (diff == null || diff.getDifferences().isEmpty()) return Collections.emptyList();
        String curLabel = GboardSettingsText.get(ctx, R.string.gboard_patches_diff_current_label), repLabel = GboardSettingsText.get(ctx, R.string.gboard_patches_diff_replacement_label),
                bChanged = GboardSettingsText.get(ctx, R.string.gboard_patches_backup_restore_preview_changed), bAdded = GboardSettingsText.get(ctx, R.string.gboard_patches_backup_restore_preview_added),
                bRemoved = GboardSettingsText.get(ctx, R.string.gboard_patches_backup_restore_preview_removed);
        List<GboardInteractiveDiffView.DiffItem> items = new ArrayList<>();
        for (GboardFlagStoreDiff.Change kind : new GboardFlagStoreDiff.Change[] {
                GboardFlagStoreDiff.Change.CHANGED, GboardFlagStoreDiff.Change.ADDED, GboardFlagStoreDiff.Change.REMOVED }) {
            for (GboardFlagStoreDiff.Difference d : diff.getDifferences()) {
                if (d.getChange() != kind) continue;
                switch (kind) {
                    case CHANGED -> items.add(new GboardInteractiveDiffView.DiffItem(d.getKey(), CAT_CHANGED, bChanged,
                            GboardInteractiveDiffView.Tone.CHANGED, curLabel, d.getOldValue(), repLabel, d.getNewValue(), null, d.getKey() + ": " + d.getOldValue() + " -> " + d.getNewValue()));
                    case ADDED -> items.add(new GboardInteractiveDiffView.DiffItem(d.getKey(), CAT_ADDED, bAdded,
                            GboardInteractiveDiffView.Tone.ADDED, null, null, repLabel, d.getNewValue(), null, d.getKey() + " = " + d.getNewValue()));
                    case REMOVED -> items.add(new GboardInteractiveDiffView.DiffItem(d.getKey(), CAT_REMOVED, bRemoved,
                            GboardInteractiveDiffView.Tone.REMOVED, curLabel, d.getOldValue(), null, null, null, d.getKey() + " = " + d.getOldValue()));
                }
            }
        }
        return items;
    }

    private void applyAndRestart(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            GboardFlagStoreManager.stage(host.getContext(), fileName, replacement);
            GboardPatchesSettingsContract.requestTargetRestart(host);
        } catch (Throwable failure) {
            String msg = failure.getMessage();
            GboardPatchesSettingsContract.showMessage(host, text(R.string.gboard_flag_store_replacement_stage_failed) + (msg == null || msg.trim().isEmpty() ? "" : " · " + msg));
        }
    }

    private String text(int res, Object... args) { return args.length == 0 ? GboardSettingsText.get(context, res) : GboardSettingsText.format(context, res, args); }
}
