package dev.jason.gboardpatches.extension.keyboard;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.helpfeedback.GboardAnonymousDiagnosticsCollector;
import dev.jason.gboardpatches.extension.helpfeedback.GboardIssueReportUrlBuilder;
import dev.jason.gboardpatches.extension.settings.GboardInteractiveCardsUi;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

public final class GboardHelpFeedbackSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";
    public static final String GITHUB_ISSUES_URL = GboardIssueReportUrlBuilder.GITHUB_ISSUES_URL;
    private static final String EXPORT_FILE_NAME = "rambler-bangla-anonymous-logs.txt";
    private final Context textContext;
    private final AtomicInteger includeLogsSeq = new AtomicInteger(0);
    private volatile Boolean pendingIncludeLogsOverride;

    public GboardHelpFeedbackSettingsFeature(Context context) { this.textContext = context; }

    public static Intent buildIssuesIntent(Context ctx) {
        return buildIssueUrlIntent(ctx, GITHUB_ISSUES_URL);
    }

    public static Intent buildIssueUrlIntent(Context ctx, String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        if (ctx != null && !(ctx instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return intent;
    }

    @Override public String getEntryTitle() { return t(R.string.gboard_patches_help_feedback_title); }
    @Override public String getEntrySummary() { return t(R.string.gboard_patches_help_feedback_summary); }
    @Override public String getEntryBadge(Context context) { return "GitHub"; }
    @Override public int getEntryIcon() { return GboardPatchesIcons.SPARKLE; }
    @Override public String getEntryTone() { return "blue"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_SYSTEM; }
    @Override public boolean isAvailable(Context context) { return true; }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = GboardKeyboardFeatureSupport.ctx(host, textContext);
        boolean includeLogs = effectiveIncludeLogs(ctx);
        AtomicBoolean busy = new AtomicBoolean(false);

        GboardPatchesSettingsContract.Section reportSection = new GboardPatchesSettingsContract.Section(
                t(R.string.gboard_patches_help_feedback_section_report),
                null,
                GboardPatchesSettingsContract.SectionStyle.DEFAULT,
                Arrays.asList(
                        new GboardPatchesSettingsContract.CommandRow(
                                t(R.string.gboard_patches_help_feedback_report_bug_title),
                                t(R.string.gboard_patches_help_feedback_report_bug_summary),
                                true,
                                () -> runWithReport(host, ctx, busy, report -> launchBugReport(host, ctx, report))),
                        new GboardPatchesSettingsContract.CommandRow(
                                t(R.string.gboard_patches_help_feedback_report_voice_title),
                                t(R.string.gboard_patches_help_feedback_report_voice_summary),
                                true,
                                () -> runWithReport(host, ctx, busy, report -> launchVoiceReport(host, ctx, report))),
                        new GboardPatchesSettingsContract.CommandRow(
                                t(R.string.gboard_patches_help_feedback_request_feature_title),
                                t(R.string.gboard_patches_help_feedback_request_feature_summary),
                                true,
                                () -> startUrl(host, ctx, GboardIssueReportUrlBuilder.buildFeatureRequestUrl())),
                        new GboardPatchesSettingsContract.ActionRow(
                                t(R.string.gboard_patches_help_feedback_browse_issues_title),
                                t(R.string.gboard_patches_help_feedback_browse_issues_summary),
                                true,
                                () -> startUrl(host, ctx, GITHUB_ISSUES_URL))));

        GboardPatchesSettingsContract.Section logsSection = new GboardPatchesSettingsContract.Section(
                t(R.string.gboard_patches_help_feedback_section_logs),
                null,
                GboardPatchesSettingsContract.SectionStyle.DEFAULT,
                Arrays.asList(
                        new GboardPatchesSettingsContract.ToggleRow(
                                t(R.string.gboard_patches_help_feedback_include_logs_title),
                                t(R.string.gboard_patches_help_feedback_include_logs_summary),
                                true,
                                includeLogs,
                                enabled -> {
                                    int seq = includeLogsSeq.incrementAndGet();
                                    pendingIncludeLogsOverride = enabled;
                                    boolean saved = GboardPatchesSettings.writeHelpFeedbackIncludeAnonymousLogs(ctx, enabled);
                                    if (saved && includeLogsSeq.get() == seq) {
                                        pendingIncludeLogsOverride = null;
                                    }
                                    GboardPatchesSettingsContract.refresh(host);
                                }),
                        new GboardPatchesSettingsContract.ActionRow(
                                t(R.string.gboard_patches_help_feedback_preview_logs_title),
                                t(R.string.gboard_patches_help_feedback_preview_logs_summary),
                                true,
                                () -> runWithReport(host, ctx, busy, report -> showPreviewDialog(host, ctx, report))),
                        new GboardPatchesSettingsContract.CommandRow(
                                t(R.string.gboard_patches_help_feedback_copy_logs_title),
                                t(R.string.gboard_patches_help_feedback_copy_logs_summary),
                                true,
                                () -> runWithReport(host, ctx, busy, report -> copyReport(ctx, report.formatFullReport()))),
                        new GboardPatchesSettingsContract.CommandRow(
                                t(R.string.gboard_patches_help_feedback_export_logs_title),
                                t(R.string.gboard_patches_help_feedback_export_logs_summary),
                                true,
                                () -> runWithReport(host, ctx, busy, report -> exportReport(host, report.formatFullReport())))));

        GboardPatchesSettingsContract.Section privacySection = new GboardPatchesSettingsContract.Section(
                t(R.string.gboard_patches_help_feedback_section_privacy),
                null,
                GboardPatchesSettingsContract.SectionStyle.DEFAULT,
                Collections.singletonList(new GboardPatchesSettingsContract.InfoRow(
                        t(R.string.gboard_patches_help_feedback_privacy_note_title),
                        t(R.string.gboard_patches_help_feedback_privacy_note_summary),
                        true)));

        String title = t(R.string.gboard_patches_help_feedback_title);
        return new GboardPatchesSettingsContract.Screen(
                title,
                t(R.string.gboard_patches_header_badge),
                title,
                t(R.string.gboard_patches_help_feedback_summary),
                Collections.emptyList(),
                Arrays.asList(reportSection, logsSection, privacySection));
    }

    private void runWithReport(
            GboardPatchesSettingsContract.FeatureHost host,
            Context ctx,
            AtomicBoolean busy,
            Consumer<GboardAnonymousDiagnosticsCollector.Report> consumer) {
        if (!busy.compareAndSet(false, true)) return;
        try {
            GboardAnonymousDiagnosticsCollector.collectAsync(ctx, report -> {
                try {
                    consumer.accept(report);
                } catch (Throwable err) {
                    logWarn("Failed handling anonymous diagnostic report", err);
                } finally {
                    busy.set(false);
                }
            });
        } catch (Throwable err) {
            busy.set(false);
            logWarn("Failed collecting anonymous diagnostic report", err);
            GboardPatchesSettingsContract.showMessage(host, t(R.string.gboard_patches_help_feedback_unavailable_toast));
        }
    }

    private boolean effectiveIncludeLogs(Context ctx) {
        Boolean override = pendingIncludeLogsOverride;
        return override != null ? override : GboardPatchesSettings.readHelpFeedbackIncludeAnonymousLogs(ctx);
    }

    private void launchBugReport(
            GboardPatchesSettingsContract.FeatureHost host,
            Context ctx,
            GboardAnonymousDiagnosticsCollector.Report report) {
        boolean includeLogs = effectiveIncludeLogs(ctx);
        startUrl(host, ctx, GboardIssueReportUrlBuilder.buildBugReportUrl(report, includeLogs));
    }

    private void launchVoiceReport(
            GboardPatchesSettingsContract.FeatureHost host,
            Context ctx,
            GboardAnonymousDiagnosticsCollector.Report report) {
        boolean includeLogs = effectiveIncludeLogs(ctx);
        startUrl(host, ctx, GboardIssueReportUrlBuilder.buildBanglaVoiceReportUrl(report, includeLogs));
    }

    private void showPreviewDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            Context fallbackCtx,
            GboardAnonymousDiagnosticsCollector.Report report) {
        Context dialogCtx = GboardKeyboardFeatureSupport.ctx(host, fallbackCtx);
        if (dialogCtx == null) {
            GboardPatchesSettingsContract.showMessage(host, t(R.string.gboard_patches_help_feedback_unavailable_toast));
            return;
        }
        String fullText = report.formatFullReport();
        GboardPatchesSettingsContract.showManagedDialog(host, onDismiss -> {
            try {
                GboardInteractiveCardsUi.Palette pal = GboardInteractiveCardsUi.Palette.from(dialogCtx);
                int padH = GboardInteractiveCardsUi.dp(dialogCtx, 16);
                int padV = GboardInteractiveCardsUi.dp(dialogCtx, 8);
                LinearLayout container = new LinearLayout(dialogCtx);
                container.setOrientation(LinearLayout.VERTICAL);
                container.setPadding(padH, padV, padH, padV);
                ScrollView vScroll = new ScrollView(dialogCtx);
                vScroll.setFillViewport(false);
                View codeBlock = GboardInteractiveCardsUi.buildCodeBlock(dialogCtx, fullText, pal, null);
                vScroll.addView(codeBlock, new ScrollView.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
                container.addView(vScroll, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));

                AlertDialog dialog = new AlertDialog.Builder(dialogCtx)
                        .setTitle(t(R.string.gboard_patches_help_feedback_preview_dialog_title))
                        .setView(container)
                        .setPositiveButton(t(R.string.gboard_patches_help_feedback_preview_report_action),
                                (d, which) -> launchBugReport(host, dialogCtx, report))
                        .setNeutralButton(t(R.string.gboard_patches_help_feedback_preview_copy_action),
                                (d, which) -> copyReport(dialogCtx, fullText))
                        .setNegativeButton(t(R.string.gboard_patches_dialog_close), null)
                        .create();
                dialog.setOnDismissListener(ignored -> onDismiss.run());
                dialog.show();
                return true;
            } catch (Throwable err) {
                logWarn("Failed to show anonymous logs preview dialog", err);
                return false;
            }
        });
    }

    private void copyReport(Context ctx, String fullText) {
        GboardInteractiveCardsUi.copyToClipboard(
                ctx,
                "Rambler Bangla anonymous logs",
                fullText,
                t(R.string.gboard_patches_help_feedback_copied_toast),
                t(R.string.gboard_patches_help_feedback_clipboard_unavailable_toast));
    }

    private void exportReport(GboardPatchesSettingsContract.FeatureHost host, String fullText) {
        GboardPatchesSettingsContract.createTextDocument(
                host,
                EXPORT_FILE_NAME,
                "text/plain",
                fullText,
                () -> GboardPatchesSettingsContract.showMessage(
                        host, t(R.string.gboard_patches_help_feedback_exported_toast)));
    }

    private void startUrl(GboardPatchesSettingsContract.FeatureHost host, Context ctx, String url) {
        if (ctx == null) {
            GboardPatchesSettingsContract.showMessage(host, t(R.string.gboard_patches_help_feedback_unavailable_toast));
            return;
        }
        try {
            ctx.startActivity(buildIssueUrlIntent(ctx, url));
        } catch (Throwable err) {
            logWarn("Failed to open GitHub Issues: " + url, err);
            GboardPatchesSettingsContract.showMessage(host, t(R.string.gboard_patches_help_feedback_unavailable_toast));
        }
    }

    private String t(int resId) { return GboardKeyboardFeatureSupport.t(textContext, resId); }

    private static void logWarn(String msg, Throwable err) {
        try { Log.w(TAG, msg, err); } catch (Throwable ignored) { }
    }
}
