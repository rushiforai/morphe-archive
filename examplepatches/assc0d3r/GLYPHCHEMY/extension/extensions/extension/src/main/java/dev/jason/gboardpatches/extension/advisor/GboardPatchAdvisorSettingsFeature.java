package dev.jason.gboardpatches.extension.advisor;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.atmention.AtMentionStore;
import dev.jason.gboardpatches.extension.frostedglass.GboardFrostedGlassSettingsFeature;
import dev.jason.gboardpatches.extension.keyeffects.GboardCustomSoundsSettingsFeature;
import dev.jason.gboardpatches.extension.longpressquickactions.GboardLongPressQuickActionsSettingsFeature;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;
import dev.jason.gboardpatches.extension.spacebargesture.GboardLanguageSettingsFeature;

/** In-settings diagnostics for conflicts, gesture overlaps, missing companions, and synergies. */
public final class GboardPatchAdvisorSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final Context textContext;

    public GboardPatchAdvisorSettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override
    public String getEntryTitle() {
        return text(R.string.gboard_patches_advisor_title);
    }

    @Override
    public String getEntrySummary() {
        try {
            GboardPatchAdvisorSnapshot snapshot = GboardPatchAdvisorSnapshot.capture(textContext);
            List<PatchAdvisorFinding> findings = PatchAdvisorEvaluator.evaluate(
                    snapshot, GboardPatchAdvisorSettings.readDismissed(textContext), false);
            if (findings.isEmpty()) {
                return text(R.string.gboard_patches_advisor_entry_clean);
            }
            return GboardSettingsText.format(textContext,
                    R.string.gboard_patches_advisor_entry_count,
                    issueCount(findings), tipCount(findings));
        } catch (Throwable ignored) {
            return text(R.string.gboard_patches_advisor_summary);
        }
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.SETTINGS;
    }

    @Override
    public String getEntryTone() {
        try {
            GboardPatchAdvisorSnapshot snapshot = GboardPatchAdvisorSnapshot.capture(textContext);
            List<PatchAdvisorFinding> findings = PatchAdvisorEvaluator.evaluate(
                    snapshot, GboardPatchAdvisorSettings.readDismissed(textContext), false);
            return PatchAdvisorEvaluator.countSeverity(
                    findings, PatchAdvisorRule.Severity.HIGH) > 0 ? "red" : "slate";
        } catch (Throwable ignored) {
            return "slate";
        }
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_PATCH_ADVISOR);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        try {
            Context context = host == null ? textContext : host.getContext();
            if (context == null) {
                return errorScreen();
            }
            GboardPatchAdvisorSnapshot snapshot = GboardPatchAdvisorSnapshot.capture(context);
            Set<String> dismissed = GboardPatchAdvisorSettings.readDismissed(context);
            boolean showDismissed = GboardPatchAdvisorSettings.readShowDismissed(context);
            List<PatchAdvisorFinding> findings = PatchAdvisorEvaluator.evaluate(
                    snapshot, dismissed, showDismissed);

            List<GboardPatchesSettingsContract.StatusBlock> statusBlocks =
                    new ArrayList<GboardPatchesSettingsContract.StatusBlock>();
            if (findings.isEmpty()) {
                statusBlocks.add(new GboardPatchesSettingsContract.StatusBlock(
                        text(R.string.gboard_patches_advisor_clean_title),
                        text(R.string.gboard_patches_advisor_clean_summary),
                        GboardPatchesSettingsContract.StatusTone.INFO));
            } else {
                boolean high = PatchAdvisorEvaluator.countSeverity(
                        findings, PatchAdvisorRule.Severity.HIGH) > 0;
                statusBlocks.add(new GboardPatchesSettingsContract.StatusBlock(
                        GboardSettingsText.format(context,
                                R.string.gboard_patches_advisor_status_count,
                                issueCount(findings), tipCount(findings)),
                        text(R.string.gboard_patches_advisor_status_summary),
                        high
                                ? GboardPatchesSettingsContract.StatusTone.WARNING
                                : GboardPatchesSettingsContract.StatusTone.INFO));
            }

            List<GboardPatchesSettingsContract.Section> sections =
                    new ArrayList<GboardPatchesSettingsContract.Section>();
            addSection(context, host, sections, findings,
                    PatchAdvisorRule.Kind.CONFLICT,
                    R.string.gboard_patches_advisor_section_conflicts);
            addSection(context, host, sections, findings,
                    PatchAdvisorRule.Kind.GESTURE_OVERLAP,
                    R.string.gboard_patches_advisor_section_overlaps);
            addSection(context, host, sections, findings,
                    PatchAdvisorRule.Kind.MISSING_COMPANION,
                    R.string.gboard_patches_advisor_section_missing);
            addSection(context, host, sections, findings,
                    PatchAdvisorRule.Kind.ENV_LIMITATION,
                    R.string.gboard_patches_advisor_section_environment);
            addSection(context, host, sections, findings,
                    PatchAdvisorRule.Kind.SYNERGY,
                    R.string.gboard_patches_advisor_section_synergies);
            sections.add(controlsSection(context, host, dismissed, showDismissed));

            return new GboardPatchesSettingsContract.Screen(
                    text(R.string.gboard_patches_advisor_title),
                    text(R.string.gboard_patches_header_badge),
                    text(R.string.gboard_patches_advisor_title),
                    text(R.string.gboard_patches_advisor_summary),
                    statusBlocks,
                    sections,
                    GboardPatchesSettingsContract.RefreshPolicy.none(),
                    GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable ignored) {
            return errorScreen();
        }
    }

    private void addSection(Context context,
            GboardPatchesSettingsContract.FeatureHost host,
            List<GboardPatchesSettingsContract.Section> sections,
            List<PatchAdvisorFinding> findings,
            PatchAdvisorRule.Kind kind,
            int titleRes) {
        List<GboardPatchesSettingsContract.Row> rows =
                new ArrayList<GboardPatchesSettingsContract.Row>();
        for (PatchAdvisorFinding finding : findings) {
            if (finding.getRule().getKind() != kind) {
                continue;
            }
            rows.addAll(rowsForFinding(context, host, finding));
        }
        if (!rows.isEmpty()) {
            sections.add(new GboardPatchesSettingsContract.Section(text(titleRes), rows));
        }
    }

    private List<GboardPatchesSettingsContract.Row> rowsForFinding(Context context,
            GboardPatchesSettingsContract.FeatureHost host,
            PatchAdvisorFinding finding) {
        List<GboardPatchesSettingsContract.Row> rows =
                new ArrayList<GboardPatchesSettingsContract.Row>();
        PatchAdvisorRule rule = finding.getRule();
        rows.add(new GboardPatchesSettingsContract.InfoRow(
                GboardSettingsText.format(context,
                        R.string.gboard_patches_advisor_finding_title,
                        severityLabel(context, rule.getSeverity()),
                        text(rule.getTitleRes())),
                text(rule.getDetailRes()),
                true));

        if (finding.isDismissed()) {
            rows.add(new GboardPatchesSettingsContract.CommandRow(
                    text(R.string.gboard_patches_advisor_restore_title),
                    text(R.string.gboard_patches_advisor_restore_summary),
                    true,
                    () -> {
                        GboardPatchAdvisorSettings.restore(context, rule.getId());
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            return rows;
        }

        if (finding.isQuickFixAvailable()) {
            rows.add(new GboardPatchesSettingsContract.CommandRow(
                    text(R.string.gboard_patches_advisor_quick_fix_title),
                    text(R.string.gboard_patches_advisor_quick_fix_summary),
                    true,
                    () -> applyQuickFix(context, host, rule.getQuickFix())));
        } else if (finding.isRepatchRequired()) {
            rows.add(new GboardPatchesSettingsContract.InfoRow(
                    text(R.string.gboard_patches_advisor_repatch_title),
                    text(R.string.gboard_patches_advisor_repatch_summary),
                    true));
        }

        GboardPatchesSettingsContract.Feature target = targetFeature(context, rule.getTargetFeatureId());
        if (target != null) {
            rows.add(new GboardPatchesSettingsContract.CommandRow(
                    text(R.string.gboard_patches_advisor_open_title),
                    text(R.string.gboard_patches_advisor_open_summary),
                    true,
                    () -> GboardPatchesSettingsContract.openFeature(host, target)));
        }

        rows.add(new GboardPatchesSettingsContract.CommandRow(
                text(R.string.gboard_patches_advisor_dismiss_title),
                text(R.string.gboard_patches_advisor_dismiss_summary),
                true,
                () -> {
                    GboardPatchAdvisorSettings.dismiss(context, rule.getId());
                    GboardPatchesSettingsContract.refresh(host);
                }));
        return rows;
    }

    private GboardPatchesSettingsContract.Section controlsSection(Context context,
            GboardPatchesSettingsContract.FeatureHost host,
            Set<String> dismissed,
            boolean showDismissed) {
        List<GboardPatchesSettingsContract.Row> rows =
                new ArrayList<GboardPatchesSettingsContract.Row>();
        rows.add(new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_advisor_show_dismissed_title),
                text(R.string.gboard_patches_advisor_show_dismissed_summary),
                true,
                showDismissed,
                value -> {
                    GboardPatchAdvisorSettings.writeShowDismissed(context, value);
                    GboardPatchesSettingsContract.refresh(host);
                }));
        rows.add(new GboardPatchesSettingsContract.CommandRow(
                text(R.string.gboard_patches_advisor_copy_report_title),
                text(R.string.gboard_patches_advisor_copy_report_summary),
                true,
                () -> copyReport(context, host)));
        if (GboardPatchAdvisorSettings.hasGlassQuickFixUndo(context)) {
            rows.add(new GboardPatchesSettingsContract.CommandRow(
                    text(R.string.gboard_patches_advisor_undo_fix_title),
                    text(R.string.gboard_patches_advisor_undo_fix_summary),
                    true,
                    () -> {
                        boolean restored = GboardPatchAdvisorSettings.undoGlassQuickFix(context);
                        GboardPatchesSettingsContract.showMessage(host, text(restored
                                ? R.string.gboard_patches_advisor_undo_done
                                : R.string.gboard_patches_advisor_action_failed));
                        GboardPatchesSettingsContract.refresh(host);
                    }));
        }
        if (!dismissed.isEmpty()) {
            rows.add(new GboardPatchesSettingsContract.CommandRow(
                    text(R.string.gboard_patches_advisor_reset_dismissed_title),
                    text(R.string.gboard_patches_advisor_reset_dismissed_summary),
                    true,
                    () -> {
                        GboardPatchAdvisorSettings.resetDismissed(context);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
        }
        return new GboardPatchesSettingsContract.Section(
                text(R.string.gboard_patches_advisor_section_controls), rows);
    }

    private void applyQuickFix(Context context,
            GboardPatchesSettingsContract.FeatureHost host,
            PatchAdvisorRule.QuickFix quickFix) {
        boolean applied;
        switch (quickFix) {
            case ENABLE_AT_MENTION:
                applied = AtMentionStore.setEnabled(context, true);
                break;
            case LOWER_FROSTED_GLASS_OPACITY:
                applied = GboardPatchAdvisorSettings.applyGlassQuickFix(context);
                break;
            case NONE:
            default:
                applied = false;
                break;
        }
        GboardPatchesSettingsContract.showMessage(host, text(applied
                ? R.string.gboard_patches_advisor_fix_done
                : R.string.gboard_patches_advisor_action_failed));
        GboardPatchesSettingsContract.refresh(host);
    }

    private void copyReport(Context context, GboardPatchesSettingsContract.FeatureHost host) {
        try {
            GboardPatchAdvisorSnapshot snapshot = GboardPatchAdvisorSnapshot.capture(context);
            List<PatchAdvisorFinding> findings = PatchAdvisorEvaluator.evaluate(
                    snapshot, GboardPatchAdvisorSettings.readDismissed(context), true);
            String report = GboardPatchAdvisorReportExporter.export(context, snapshot, findings);
            ClipboardManager clipboard = context.getSystemService(ClipboardManager.class);
            if (clipboard == null) {
                GboardPatchesSettingsContract.showMessage(host,
                        text(R.string.gboard_patches_advisor_report_failed));
                return;
            }
            clipboard.setPrimaryClip(ClipData.newPlainText(
                    text(R.string.gboard_patches_advisor_title), report));
            GboardPatchesSettingsContract.showMessage(host,
                    text(R.string.gboard_patches_advisor_report_copied));
        } catch (Throwable ignored) {
            GboardPatchesSettingsContract.showMessage(host,
                    text(R.string.gboard_patches_advisor_report_failed));
        }
    }

    private static GboardPatchesSettingsContract.Feature targetFeature(
            Context context, String targetFeatureId) {
        if (targetFeatureId == null) {
            return null;
        }
        switch (targetFeatureId) {
            case PatchAdvisorCatalog.TARGET_FROSTED_GLASS:
                return new GboardFrostedGlassSettingsFeature(context);
            case PatchAdvisorCatalog.TARGET_SPACEBAR:
                return new GboardLanguageSettingsFeature(context);
            case PatchAdvisorCatalog.TARGET_LONG_PRESS:
                return new GboardLongPressQuickActionsSettingsFeature(context);
            case PatchAdvisorCatalog.TARGET_CUSTOM_SOUNDS:
                return new GboardCustomSoundsSettingsFeature(context);
            default:
                return null;
        }
    }

    private static int issueCount(List<PatchAdvisorFinding> findings) {
        int count = 0;
        for (PatchAdvisorFinding finding : findings) {
            if (finding.getRule().getKind() != PatchAdvisorRule.Kind.SYNERGY) {
                count++;
            }
        }
        return count;
    }

    private static int tipCount(List<PatchAdvisorFinding> findings) {
        return PatchAdvisorEvaluator.countKind(findings, PatchAdvisorRule.Kind.SYNERGY);
    }

    private String severityLabel(Context context, PatchAdvisorRule.Severity severity) {
        switch (severity) {
            case HIGH:
                return text(R.string.gboard_patches_advisor_severity_high);
            case MEDIUM:
                return text(R.string.gboard_patches_advisor_severity_medium);
            case LOW:
            default:
                return text(R.string.gboard_patches_advisor_severity_low);
        }
    }

    private GboardPatchesSettingsContract.Screen errorScreen() {
        return new GboardPatchesSettingsContract.Screen(
                text(R.string.gboard_patches_advisor_title),
                text(R.string.gboard_patches_header_badge),
                text(R.string.gboard_patches_advisor_title),
                text(R.string.gboard_patches_advisor_summary),
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        text(R.string.gboard_patches_advisor_error_title),
                        text(R.string.gboard_patches_advisor_error_summary),
                        GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }

    private String text(int resId) {
        return GboardSettingsText.get(textContext, resId);
    }
}
