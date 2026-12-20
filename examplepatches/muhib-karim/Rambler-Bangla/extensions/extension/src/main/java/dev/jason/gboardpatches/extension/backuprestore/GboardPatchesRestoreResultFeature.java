package dev.jason.gboardpatches.extension.backuprestore;

import android.content.Context;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import java.util.*;

/** Post-restore report. */
final class GboardPatchesRestoreResultFeature implements GboardPatchesSettingsContract.Feature {
    private static final int MAX_ATTENTION_ROWS = 30;
    private final Context context;
    private final GboardPatchesBackupManager.RestoreResult result;

    GboardPatchesRestoreResultFeature(Context context, GboardPatchesBackupManager.RestoreResult result) { this.context = context; this.result = result; }
    @Override public String getEntryTitle() { return text(R.string.gboard_patches_backup_restore_result_title); }
    @Override public String getEntrySummary() { return null; }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Counts total = new Counts();
        List<GboardPatchesSettingsContract.Row> attentionRows = new ArrayList<>(), moduleRows = new ArrayList<>();
        for (GboardPatchesBackupManager.ModuleResult module : result.getModules()) {
            Counts c = Counts.of(module); total.add(c);
            String label = GboardPatchesBackupModuleLabels.label(context, module.getModuleId(), module.getModuleName());
            boolean needsAttn = module.getStatus() != GboardPatchesBackupManager.ModuleStatus.SUCCESS;
            for (GboardPatchesBackupManager.KeyResult k : module.getKeys()) {
                if (needsAttention(k.getStatus())) attentionRows.add(new GboardPatchesSettingsContract.InfoRow(k.getKey(), label + " · " + keyStatus(context, k.getStatus()), true));
            }
            if (needsAttn && c.attention == 0) {
                attentionRows.add(new GboardPatchesSettingsContract.InfoRow(label,
                        moduleStatus(context, module.getStatus()) + (module.getMessage() == null ? "" : " · " + module.getMessage()), true));
            }
            if (module.getKeys().isEmpty()) {
                moduleRows.add(new GboardPatchesSettingsContract.InfoRow(label, moduleStatus(context, module.getStatus()) + " · " + text(R.string.gboard_patches_backup_restore_result_no_keys), true));
                continue;
            }
            moduleRows.add(new GboardPatchesSettingsContract.NavigationRow(label,
                    needsAttn ? moduleStatus(context, module.getStatus()) + " · " + c.summary(context) : c.summary(context),
                    c.attention > 0 ? text(R.string.gboard_patches_backup_restore_result_attention_count, c.attention) : null, true,
                    () -> GboardPatchesSettingsContract.openFeature(host, new GboardPatchesRestoreResultModuleFeature(context, module))));
        }
        GboardPatchesSettingsContract.StatusTone tone = result.isSuccess() && attentionRows.isEmpty()
                ? GboardPatchesSettingsContract.StatusTone.INFO : GboardPatchesSettingsContract.StatusTone.WARNING;
        String totals = total.summary(context); int attentionCount = attentionRows.size();
        if (attentionCount > MAX_ATTENTION_ROWS) {
            attentionRows = new ArrayList<>(attentionRows.subList(0, MAX_ATTENTION_ROWS));
            attentionRows.add(new GboardPatchesSettingsContract.InfoRow(text(R.string.gboard_patches_backup_restore_result_attention_more, attentionCount - MAX_ATTENTION_ROWS), null, false));
        }
        List<GboardPatchesSettingsContract.Section> sections = new ArrayList<>();
        sections.add(attentionRows.isEmpty()
                ? new GboardPatchesSettingsContract.Section(text(R.string.gboard_patches_backup_restore_result_attention_title), null,
                        GboardPatchesSettingsContract.SectionStyle.DEFAULT, Collections.singletonList(new GboardPatchesSettingsContract.InfoRow(text(R.string.gboard_patches_backup_restore_result_attention_none), null, true)))
                : new GboardPatchesSettingsContract.Section(GboardRestoreKeyFilter.groupTitle(context, text(R.string.gboard_patches_backup_restore_result_attention_title), attentionCount),
                        text(R.string.gboard_patches_backup_restore_result_attention_hint), GboardPatchesSettingsContract.SectionStyle.DEFAULT, attentionRows));
        if (!moduleRows.isEmpty()) {
            sections.add(new GboardPatchesSettingsContract.Section(GboardRestoreKeyFilter.groupTitle(context, text(R.string.gboard_patches_backup_restore_result_modules_title), moduleRows.size()),
                    null, GboardPatchesSettingsContract.SectionStyle.DEFAULT, moduleRows));
        }
        GboardPatchesSettingsContract.CommandRow restart = result.getRestoredStoreCount() > 0
                ? new GboardPatchesSettingsContract.CommandRow(text(R.string.gboard_patches_restart_action), null, true, () -> GboardPatchesSettingsContract.requestTargetRestart(host)) : null;
        return new GboardPatchesSettingsContract.Screen(getEntryTitle(), "Gboard Patches", getEntryTitle(), null,
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(text(R.string.gboard_patches_backup_restore_result_overall),
                        totals.isEmpty() ? overallSummary() : overallSummary() + "\n" + totals, tone)),
                sections, GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT, restart);
    }

    private String overallSummary() {
        if (result.isSuccess()) return text(result.areMirrorsSynchronized() ? R.string.gboard_patches_backup_restore_result_success : R.string.gboard_patches_backup_restore_result_mirror_pending, result.getRestoredStoreCount(), result.getRestoredEntryCount());
        String summary = result.isPartialSuccess() ? text(R.string.gboard_patches_backup_restore_result_partial, result.getRestoredStoreCount(), result.getRestoredEntryCount(), result.getFailedModuleCount())
                : text(R.string.gboard_patches_backup_restore_result_failed);
        return result.getErrorMessage() == null ? summary : summary + " · " + result.getErrorMessage();
    }

    static boolean needsAttention(GboardPatchesBackupManager.KeyStatus s) { return s == GboardPatchesBackupManager.KeyStatus.FAILED || s == GboardPatchesBackupManager.KeyStatus.PREVIOUS_VALUE_RESTORED; }

    static String moduleStatus(Context ctx, GboardPatchesBackupManager.ModuleStatus s) {
        return GboardSettingsText.get(ctx, switch (s) {
            case SUCCESS -> R.string.gboard_patches_backup_status_success; case PARTIAL -> R.string.gboard_patches_backup_status_partial;
            case FAILED -> R.string.gboard_patches_backup_status_failed; case PREVIOUS_VALUES_RESTORED -> R.string.gboard_patches_backup_status_previous_values_restored;
        });
    }

    static String keyStatus(Context ctx, GboardPatchesBackupManager.KeyStatus s) {
        return GboardSettingsText.get(ctx, switch (s) {
            case RESTORED -> R.string.gboard_patches_backup_key_restored; case REMOVED -> R.string.gboard_patches_backup_key_removed;
            case FAILED -> R.string.gboard_patches_backup_key_failed; case PREVIOUS_VALUE_RESTORED -> R.string.gboard_patches_backup_key_previous_value_restored;
        });
    }

    private String text(int res, Object... args) { return args.length == 0 ? GboardSettingsText.get(context, res) : GboardSettingsText.format(context, res, args); }

    static final class Counts {
        int matched, removed, attention;
        static Counts of(GboardPatchesBackupManager.ModuleResult module) {
            Counts c = new Counts();
            for (GboardPatchesBackupManager.KeyResult k : module.getKeys()) {
                switch (k.getStatus()) { case RESTORED -> c.matched++; case REMOVED -> c.removed++; case FAILED, PREVIOUS_VALUE_RESTORED -> c.attention++; }
            }
            return c;
        }
        void add(Counts o) { matched += o.matched; removed += o.removed; attention += o.attention; }
        String summary(Context ctx) {
            List<String> parts = new ArrayList<>();
            if (matched > 0) parts.add(GboardSettingsText.format(ctx, R.string.gboard_patches_backup_restore_result_count_matched, matched));
            if (removed > 0) parts.add(GboardSettingsText.format(ctx, R.string.gboard_patches_backup_restore_result_count_removed, removed));
            if (attention > 0) parts.add(GboardSettingsText.format(ctx, R.string.gboard_patches_backup_restore_result_count_attention, attention));
            return String.join(" · ", parts);
        }
    }
}
