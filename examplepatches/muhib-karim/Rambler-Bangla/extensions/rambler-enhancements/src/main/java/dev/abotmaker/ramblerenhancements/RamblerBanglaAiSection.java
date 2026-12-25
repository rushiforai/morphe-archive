/*
 * On-Device Bangla AI Settings Section (SECTION_BANGLA_AI): Strictly Opt-In Toggles,
 * Mode Picker, Safe Clipboard Opt-In, Learned Writing Profile Inspector & Reset Controls.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.*;
import android.os.*;
import android.provider.Settings;
import android.view.View;
import android.widget.*;
import java.io.File;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.function.Consumer;

/** Renders {@code SECTION_BANGLA_AI} settings inside {@link RamblerEnhancementsActivity}. */
final class RamblerBanglaAiSection {
    static final String TAG_PRIVACY_HEADER_CARD = "bangla_ai_privacy_header_card", TAG_PROFILE_CARD = "bangla_ai_profile_card",
            TAG_VIEW_PHRASES_BTN = "bangla_ai_view_phrases_btn", TAG_RESET_PROFILE_BTN = "bangla_ai_reset_profile_btn",
            TAG_LLM_TOGGLE_ROW = "bangla_ai_llm_toggle_row", TAG_LLM_PROGRESS_CARD = "bangla_ai_llm_progress_card",
            TAG_CONTEXT_TOGGLE_ROW = "bangla_ai_context_toggle_row",
            TAG_NOTIF_SETTINGS_BTN = "bangla_ai_notif_settings_btn", TAG_A11Y_SETTINGS_BTN = "bangla_ai_a11y_settings_btn";
    private static final String RESTRICTED_SETTINGS_TIP = "Android 13\u201316 Restricted Settings: App Info \u2192 \u22EE \u2192 Allow restricted settings.";
    private static final String BANKING_WARNING = "Banking & MFS warning: Never reads password fields, OTPs, banking apps, bKash, Nagad, Rocket, Upay, wallets, authenticators, or password managers. Stays strictly in RAM and clears when screen turns off.";
    private static final String[] REWRITE_MODES = {
            RamblerBanglaRewriteEngine.MODE_PROOFREAD, RamblerBanglaRewriteEngine.MODE_FORMAL,
            RamblerBanglaRewriteEngine.MODE_CASUAL, RamblerBanglaRewriteEngine.MODE_SHORTER, RamblerBanglaRewriteEngine.MODE_SUMMARIZE
    };
    private static final WeakHashMap<Context, Boolean> LLM_EXPANDED = new WeakHashMap<>(), CONTEXT_EXPANDED = new WeakHashMap<>();
    private static final WeakHashMap<LinearLayout, LlmProgressController> ATTACHED_PROGRESS_CONTROLLERS = new WeakHashMap<>();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private RamblerBanglaAiSection() {}

    static void setLlmExpandedForTesting(Context ctx, boolean expanded) { if (ctx != null) LLM_EXPANDED.put(ctx, expanded); }
    static boolean isLlmExpanded(Context ctx, RamblerBanglaAiSettings.Snapshot snap) {
        return (ctx != null && Boolean.TRUE.equals(LLM_EXPANDED.get(ctx))) || (snap != null && snap.neuralLlmEnabled);
    }
    static void setContextExpandedForTesting(Context ctx, boolean expanded) { if (ctx != null) CONTEXT_EXPANDED.put(ctx, expanded); }
    static boolean isContextExpanded(Context ctx, RamblerBanglaAiSettings.Snapshot snap) {
        return (ctx != null && Boolean.TRUE.equals(CONTEXT_EXPANDED.get(ctx)))
                || (snap != null && (snap.notificationContextEnabled || snap.screenContextEnabled));
    }

    static void build(RamblerEnhancementsActivity act, LinearLayout container, Runnable onRefresh) {
        if (act == null || container == null) return;
        detachProgressController(container);
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(act);
        RamblerBanglaAiSettings.Snapshot snap = RamblerBanglaAiSettings.snapshot(act);
        RamblerWritingStyleStore.StyleSnapshot style = RamblerWritingStyleStore.snapshot(act);

        LinearLayout hdr = RamblerUiFactory.card(act, 16, 13, false); hdr.setTag(TAG_PRIVACY_HEADER_CARD);
        hdr.setContentDescription("100% local on-device Bangla AI. Strictly opt-in, all off by default, never learns in passwords, incognito, or locked Direct Boot.");
        hdr.addView(RamblerUiFactory.text(act, "100% Local On-Device Bangla AI", 15.5f, pal.primary, true));
        hdr.addView(RamblerUiFactory.text(act, "100% local on-device \u00B7 Strictly opt-in (all OFF by default) \u00B7 Never learns in passwords, incognito fields, or Locked Direct-Boot storage.",
                12.5f, pal.secondary, false), RamblerUiFactory.matchWrap(act, 4, 0));
        container.addView(hdr, RamblerUiFactory.matchWrap(act, 0, 12));

        RamblerUiFactory.addSectionHeader(act, container, "On-device AI features (opt-in)", pal);
        addToggle(act, container, "Offline Bangla Rewrite & Summarize", "Proofread, Formal (\u0986\u09AA\u09A8\u09BF), Casual (\u09A4\u09C1\u09AE\u09BF), Shorter & Summarize locally inside the Bangla AI toolbar sheet.",
                snap.rewriteEnabled, v -> { RamblerBanglaAiSettings.writeRewriteEnabled(act, v); notifyToolbar(act, onRefresh); });
        if (snap.rewriteEnabled) {
            String modeLbl = RamblerBanglaRewriteEngine.displayModeLabel(snap.preferredRewriteMode);
            LinearLayout row = RamblerUiFactory.addSettingsRow(act, container, "Default rewrite mode",
                    "Preselected rewrite style when opening the Bangla AI sheet.", modeLbl, true, () -> showRewriteModePicker(act, snap.preferredRewriteMode, onRefresh));
            applyTouchA11y(act, row, "Default rewrite mode: " + modeLbl);
        }
        if (snap.rewriteEnabled || snap.smartRepliesEnabled) {
            addToggle(act, container, "Show Bangla AI toolbar button", "Exposes the Bangla AI button in Gboard's toolbar catalog and Second Toolbar.",
                    snap.showToolbarButton, v -> { RamblerBanglaAiSettings.writeShowToolbarButton(act, v); notifyToolbar(act, onRefresh); });
        }
        String stripNote = RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS ? "" : " (Requires 'At-Mention & Email Strip Suggestions' patch for inline strip chips)";
        addToggle(act, container, "Bangla Smart Replies (Short / Polite / Formal)", "Shows 1-tap Short, Polite, and Formal Bangla reply chips in empty compose bars and the Bangla AI sheet." + stripNote,
                snap.smartRepliesEnabled, v -> { RamblerBanglaAiSettings.writeSmartRepliesEnabled(act, v); notifyToolbar(act, onRefresh); });
        if (snap.smartRepliesEnabled) {
            addToggle(act, container, "Use safe clipboard text as reply prompt", "Opt-in: inspects safe non-sensitive clipboard text as incoming message context for Smart Replies (OFF by default).",
                    snap.clipboardReplyContextEnabled, v -> { RamblerBanglaAiSettings.writeClipboardReplyContextEnabled(act, v); if (onRefresh != null) onRefresh.run(); });
        }
        addToggle(act, container, "Context-Aware Suggestions", "Bangla keyboards use notification context, RBLM v5, and writing style. English (US) phrase chips such as \"say that\" after \"I wanted to\" stay available separately." + stripNote,
                snap.contextSuggestionsEnabled, v -> { RamblerBanglaAiSettings.writeContextSuggestionsEnabled(act, v); if (onRefresh != null) onRefresh.run(); });
        if (snap.contextSuggestionsEnabled) {
            addToggle(act, container, "Prioritize Bangla context chips", "Prioritize context-aware Bangla chips on Gboard's native suggestion strip when available.",
                    snap.prioritizeContextChips, v -> { RamblerBanglaAiSettings.writePrioritizeContextChips(act, v); if (onRefresh != null) onRefresh.run(); });
        }
        addToggle(act, container, "Personal Writing-Style Learning", "CE-only local profile of sentence rhythm, \u0986\u09AA\u09A8\u09BF/\u09A4\u09C1\u09AE\u09BF register, \u0964/. punctuation & 3-hit favorite phrases (excluded from backups).",
                snap.styleLearningEnabled, v -> { RamblerBanglaAiSettings.writeStyleLearningEnabled(act, v); if (onRefresh != null) onRefresh.run(); });

        buildLocalLlmSection(act, container, pal, snap, onRefresh);
        buildIncomingContextSection(act, container, pal, snap, onRefresh);

        RamblerUiFactory.addSectionHeader(act, container, "Learned writing profile (device-only)", pal);
        LinearLayout profCard = RamblerUiFactory.card(act, 16, 13, false); profCard.setTag(TAG_PROFILE_CARD);
        if (style != null && style.hasData()) profCard.addView(RamblerUiFactory.text(act, style.registerSummary(), 12.5f, pal.accent, true), RamblerUiFactory.matchWrap(act, 0, 6));
        int phraseCount = (style != null && style.promotedPhrases != null) ? style.promotedPhrases.size() : 0;
        String reg = style != null && style.hasData() ? ("formal".equals(style.dominantRegister) ? "Formal (\u0986\u09AA\u09A8\u09BF)"
                : ("casual_tumi".equals(style.dominantRegister) ? "Casual (\u09A4\u09C1\u09AE\u09BF)" : ("casual_tui".equals(style.dominantRegister) ? "Casual (\u09A4\u09C1\u0987)" : "Balanced"))) : "No data yet (Balanced)";
        String[][] metrics = {
                {"Preferred register", reg},
                {"Avg words/sentence", (style != null && style.hasData()) ? String.format(Locale.US, "%.1f words/sentence (%d samples)", style.avgWordsPerSentence, style.sampleCount) : "0 samples"},
                {"Ending punctuation", style != null ? ("\u0964 Dari: " + style.dariCount + " \u00B7 . Period: " + style.periodCount + " \u00B7 Bare: " + style.bareCount) : "No punctuation stats yet"},
                {"Script mix", style != null ? ("Pure Bangla: " + style.pureBnCount + " \u00B7 Mixed: " + style.mixedCount + " \u00B7 Digits (\u09E6-\u09EF/0-9): " + style.bnDigitCount + "/" + style.asciiDigitCount) : "No script mix stats yet"},
                {"Promoted phrases count", phraseCount + " promoted phrase" + (phraseCount == 1 ? "" : "s")}
        };
        for (String[] m : metrics) {
            LinearLayout r = RamblerUiFactory.rowCenter(act); r.setMinimumHeight(RamblerUiFactory.dp(act, 32));
            r.addView(RamblerUiFactory.text(act, m[0], 13f, pal.secondary, false), RamblerUiFactory.weight1(act, 0, 8));
            r.addView(RamblerUiFactory.text(act, m[1], 13f, pal.primary, true), RamblerUiFactory.wrap());
            profCard.addView(r, RamblerUiFactory.matchWrap(act, 0, 4));
        }
        LinearLayout actionRow = RamblerUiFactory.rowCenter(act);
        actionRow.addView(profileBtn(act, pal, "View & remove phrases", TAG_VIEW_PHRASES_BTN, "View and remove learned phrases", () -> showPhrasesDialog(act, onRefresh)), RamblerUiFactory.weight1(act, 0, 4));
        actionRow.addView(profileBtn(act, pal, "Reset writing profile", TAG_RESET_PROFILE_BTN, "Reset personal writing profile", () -> showResetConfirmDialog(act, onRefresh)), RamblerUiFactory.weight1(act, 4, 0));
        profCard.addView(actionRow, RamblerUiFactory.matchWrap(act, 8, 0));
        container.addView(profCard, RamblerUiFactory.matchWrap(act, 0, 10));
    }

    private static void buildLocalLlmSection(RamblerEnhancementsActivity act, LinearLayout container,
            RamblerWaveformDialogs.Palette pal, RamblerBanglaAiSettings.Snapshot snap, Runnable onRefresh) {
        RamblerUiFactory.addSectionHeader(act, container, "On-Device Small Bangla LLM (Optional Download)", pal);
        Context appCtx = act.getApplicationContext() != null ? act.getApplicationContext() : act;
        long devRamMb = RamblerOfflineModelCatalog.queryDeviceTotalRamMb(act);
        String ramLabel = devRamMb > 0L ? String.format(Locale.US, "%.1f GB RAM", devRamMb / 1024.0) : "Unknown RAM";
        List<RamblerDirectAsrModelManager.ModelPackDescriptor> llmPacks = RamblerOfflineModelCatalog.getOfflineLlmPacks();
        int installedCount = 0;
        for (RamblerDirectAsrModelManager.ModelPackDescriptor p : llmPacks) if (RamblerDirectAsrModelManager.isPackInstalled(act, p)) installedCount++;
        boolean runtimeReady = RamblerOfflineNativeLoader.hasHexLlmAsset(act), runtimeLoaded = RamblerOfflineNativeLoader.isHexLlmLoaded();
        boolean expanded = isLlmExpanded(act, snap);
        String hdrSummary = ramLabel + " \u00B7 " + installedCount + " of " + llmPacks.size() + " downloaded"
                + (runtimeReady ? (runtimeLoaded ? " \u00B7 LLM runtime loaded" : " \u00B7 Runtime bundled") : " \u00B7 Runtime missing in build")
                + (expanded ? " \u00B7 Tap to collapse." : " \u00B7 Optional Qwen3 0.6B / 1.7B download for Bangla rewrites & replies.");
        LinearLayout toggleRow = RamblerUiFactory.addSettingsRow(act, container, "Configure optional Bangla LLM", hdrSummary,
                expanded ? "Hide" : (snap.neuralLlmEnabled ? "Active" : "Show"), true,
                () -> { LLM_EXPANDED.put(act, !expanded); if (onRefresh != null) onRefresh.run(); });
        if (toggleRow != null) {
            toggleRow.setTag(TAG_LLM_TOGGLE_ROW);
            applyTouchA11y(act, toggleRow, "On-Device Small Bangla LLM, " + (expanded ? "expanded" : "collapsed"));
        }
        if (!expanded) return;

        addToggle(act, container, "Use downloaded Bangla LLM",
                "Uses an installed on-device Qwen3 GGUF pack for Bangla rewrite, draft reply & smart replies when available (" + ramLabel + "). Falls back to instant rule-based engine offline.",
                snap.neuralLlmEnabled, v -> { RamblerBanglaAiSettings.writeNeuralLlmEnabled(act, v); if (onRefresh != null) onRefresh.run(); });

        ProgressViews pv = buildLlmProgressCard(act, container, pal, onRefresh);
        LlmProgressController pc = new LlmProgressController(act, onRefresh, pv);
        attachProgressController(container, pv.card, pc);
        pc.bindSnapshot(RamblerDirectAsrModelManager.getProgressSnapshot());

        String preferredId = snap.preferredLlmPackId == null ? "" : snap.preferredLlmPackId;
        for (RamblerDirectAsrModelManager.ModelPackDescriptor pack : llmPacks) {
            boolean inst = RamblerDirectAsrModelManager.isPackInstalled(act, pack);
            boolean active = inst && pack.id.equals(preferredId);
            String sz = String.format(Locale.US, "%.0f MB", pack.sizeBytes / (1024.0 * 1024.0));
            String minRam = pack.minRamMb > 0 ? String.format(Locale.US, " \u00B7 Min %.1f GB RAM", pack.minRamMb / 1024.0) : "";
            String lowRam = RamblerOfflineModelCatalog.fitsDeviceRam(pack, devRamMb) ? "" : " [Low RAM warning]";
            String sum = pack.description + " (" + sz + minRam + ")" + lowRam;
            String badge = active ? "Active" : (inst ? "Installed" : "Get");
            LinearLayout row = RamblerUiFactory.addSettingsRow(act, container, pack.displayName, sum, badge, true,
                    () -> handleLlmPackClick(act, appCtx, pack, inst, active, onRefresh));
            applyTouchA11y(act, row, pack.displayName + ", " + badge);
        }
    }

    private static void handleLlmPackClick(RamblerEnhancementsActivity act, Context appCtx,
            RamblerDirectAsrModelManager.ModelPackDescriptor pack, boolean installed, boolean active, Runnable onRefresh) {
        if (!installed) {
            if (!RamblerOfflineNativeLoader.hasHexLlmAsset(act)) {
                Toast.makeText(act, "libhexllm.so runtime is not bundled in this build.", Toast.LENGTH_LONG).show();
                return;
            }
            long devRamMb = RamblerOfflineModelCatalog.queryDeviceTotalRamMb(act);
            if (!RamblerOfflineModelCatalog.fitsDeviceRam(pack, devRamMb)) {
                String sz = String.format(Locale.US, "%.0f MB", pack.sizeBytes / (1024.0 * 1024.0));
                String devLabel = devRamMb > 0L ? String.format(Locale.US, "%.1f GB", devRamMb / 1024.0) : "unknown";
                String minLabel = String.format(Locale.US, "%.1f GB", pack.minRamMb / 1024.0);
                RamblerEnhancementsActivity.showTrackedDialog(act, new android.app.AlertDialog.Builder(act)
                        .setTitle("Low RAM warning")
                        .setMessage(pack.displayName + " is a " + sz + " download and recommends at least "
                                + minLabel + " RAM (this device reports " + devLabel + "). "
                                + "It may be slow or fail to load on low-memory devices.")
                        .setPositiveButton("Continue download", (d, w) -> startLlmPackDownload(act, appCtx, pack, onRefresh))
                        .setNegativeButton("Cancel", null));
                return;
            }
            startLlmPackDownload(act, appCtx, pack, onRefresh);
            return;
        }
        String[] actions = active ? new String[]{"Delete pack"} : new String[]{"Use as active LLM", "Delete pack"};
        RamblerEnhancementsActivity.showTrackedDialog(act, new android.app.AlertDialog.Builder(act)
                .setTitle(pack.displayName)
                .setItems(actions, (d, which) -> {
                    if (!active && which == 0) {
                        RamblerBanglaAiSettings.writePreferredLlmPackId(act, pack.id);
                        RamblerBanglaAiSettings.writeNeuralLlmEnabled(act, true);
                        Toast.makeText(act, "Selected " + pack.displayName, Toast.LENGTH_SHORT).show();
                        if (onRefresh != null) onRefresh.run();
                    } else {
                        RamblerUiFactory.showConfirm(act, "Delete " + pack.displayName + "?",
                                "Removes this downloaded LLM file from app storage. Rule-based Bangla AI continues working normally.",
                                "Delete", () -> {
                                    RamblerDirectAsrModelManager.deletePack(appCtx, pack.id);
                                    RamblerOfflineVoiceBackendClient.getInstance().unloadIdleIfBound();
                                    Toast.makeText(act, "Deleted " + pack.displayName, Toast.LENGTH_SHORT).show();
                                    if (onRefresh != null) onRefresh.run();
                                });
                    }
                }).setNegativeButton("Cancel", null));
    }

    private static void startLlmPackDownload(RamblerEnhancementsActivity act, Context appCtx,
            RamblerDirectAsrModelManager.ModelPackDescriptor pack, Runnable onRefresh) {
        RamblerDirectAsrModelManager.downloadPackAsync(appCtx, pack, new LlmDownloadCallback(act, pack, onRefresh));
        Toast.makeText(act, "Downloading " + pack.displayName + "...", Toast.LENGTH_SHORT).show();
    }

    private static final class ProgressViews {
        final LinearLayout card; final TextView titleV, statusV; final ProgressBar bar;
        ProgressViews(LinearLayout card, TextView titleV, TextView statusV, ProgressBar bar) {
            this.card = card; this.titleV = titleV; this.statusV = statusV; this.bar = bar;
        }
    }

    private static ProgressViews buildLlmProgressCard(RamblerEnhancementsActivity act, LinearLayout container,
            RamblerWaveformDialogs.Palette pal, Runnable onRefresh) {
        LinearLayout card = RamblerUiFactory.card(act, 16, 12, false);
        card.setTag(TAG_LLM_PROGRESS_CARD);
        card.setVisibility(View.GONE);
        LinearLayout header = RamblerUiFactory.rowCenter(act), textCol = RamblerUiFactory.col(act);
        TextView titleV = RamblerUiFactory.text(act, "Downloading LLM...", 14f, pal.primary, true);
        TextView statusV = RamblerUiFactory.text(act, "", 12.5f, pal.secondary, false);
        textCol.addView(titleV); textCol.addView(statusV, RamblerUiFactory.matchWrap(act, 2, 0));
        header.addView(textCol, RamblerUiFactory.weight1(act, 0, 10));
        TextView cancel = RamblerUiFactory.chipButton(act, "Cancel", pal, false, 99, pal.surface, 14, 6);
        cancel.setContentDescription("Cancel LLM download");
        cancel.setOnClickListener(v -> { RamblerDirectAsrModelManager.cancelDownload(); if (onRefresh != null) onRefresh.run(); });
        header.addView(cancel);
        card.addView(header, RamblerUiFactory.matchWrap(act, 0, 8));
        ProgressBar bar = new ProgressBar(act, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100); bar.setContentDescription("LLM pack download progress");
        card.addView(bar, RamblerUiFactory.matchWrap());
        container.addView(card, RamblerUiFactory.matchWrap(act, 0, 10));
        return new ProgressViews(card, titleV, statusV, bar);
    }

    private static void buildIncomingContextSection(RamblerEnhancementsActivity act, LinearLayout container,
            RamblerWaveformDialogs.Palette pal, RamblerBanglaAiSettings.Snapshot snap, Runnable onRefresh) {
        RamblerUiFactory.addSectionHeader(act, container, "Automatic Incoming Context (Opt-In)", pal);
        boolean notifGranted = RamblerBanglaNotificationListenerService.isSystemPermissionGranted(act);
        boolean a11yGranted = RamblerBanglaContextAccessibilityService.isSystemPermissionGranted(act);
        boolean expanded = isContextExpanded(act, snap);
        String summary = "Notifications: " + (notifGranted ? "Granted" : "Tap to enable")
                + " \u00B7 Screen: " + (a11yGranted ? "Granted" : "Tap to enable")
                + " \u00B7 RAM-only, banking/MFS excluded."
                + (expanded ? " Tap to collapse." : " Tap to configure.");
        LinearLayout toggleRow = RamblerUiFactory.addSettingsRow(act, container, "Configure automatic incoming context", summary,
                expanded ? "Hide" : ((snap.notificationContextEnabled || snap.screenContextEnabled) ? "Active" : "Show"), true,
                () -> { CONTEXT_EXPANDED.put(act, !expanded); if (onRefresh != null) onRefresh.run(); });
        if (toggleRow != null) {
            toggleRow.setTag(TAG_CONTEXT_TOGGLE_ROW);
            applyTouchA11y(act, toggleRow, "Automatic Incoming Context, " + (expanded ? "expanded" : "collapsed"));
        }
        if (!expanded) return;

        addToggle(act, container, "Read incoming notifications for Smart Replies",
                "Caches only the latest safe non-sensitive chat message in RAM (10 min TTL, never written to disk).",
                snap.notificationContextEnabled, v -> {
                    RamblerBanglaAiSettings.writeNotificationContextEnabled(act, v);
                    if (!v) RamblerBanglaNotificationListenerService.clearAll();
                    if (onRefresh != null) onRefresh.run();
                });
        addPermissionCard(act, container, pal,
                "Notification access permission",
                notifGranted ? "Granted \u00B7 Ready to supply safe incoming reply context."
                        : "Required by Android to read incoming chat notifications.\n" + RESTRICTED_SETTINGS_TIP,
                notifGranted ? "Granted" : "Tap to enable",
                "Open Notification Listener settings",
                TAG_NOTIF_SETTINGS_BTN,
                Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);

        addToggle(act, container, "Read visible chat text in current app (Accessibility)",
                "Optional read-only visible snippets (max 4, 5 min TTL, RAM-only) skipping editable fields, passwords & OTPs.",
                snap.screenContextEnabled, v -> {
                    RamblerBanglaAiSettings.writeScreenContextEnabled(act, v);
                    if (!v) RamblerBanglaContextAccessibilityService.clearAll();
                    if (onRefresh != null) onRefresh.run();
                });
        addPermissionCard(act, container, pal,
                "Accessibility permission",
                (a11yGranted ? "Granted \u00B7 Read-only screen context ready.\n"
                        : "Required by Android for optional visible chat text.\n" + RESTRICTED_SETTINGS_TIP + "\n")
                        + BANKING_WARNING,
                a11yGranted ? "Granted" : "Tap to enable",
                "Open Accessibility settings",
                TAG_A11Y_SETTINGS_BTN,
                Settings.ACTION_ACCESSIBILITY_SETTINGS);
    }

    private static void addPermissionCard(RamblerEnhancementsActivity act, LinearLayout container, RamblerWaveformDialogs.Palette pal,
            String title, String body, String badge, String btnLabel, String btnTag, String settingsAction) {
        LinearLayout card = RamblerUiFactory.card(act, 16, 12, false);
        LinearLayout top = RamblerUiFactory.rowCenter(act);
        top.addView(RamblerUiFactory.text(act, title, 14f, pal.primary, true), RamblerUiFactory.weight1(act, 0, 8));
        boolean granted = "Granted".equals(badge);
        top.addView(RamblerUiFactory.text(act, badge, 12.5f, granted ? pal.accent : pal.secondary, true), RamblerUiFactory.wrap());
        card.addView(top);
        card.addView(RamblerUiFactory.text(act, body, 12f, pal.secondary, false), RamblerUiFactory.matchWrap(act, 4, 8));
        TextView btn = RamblerUiFactory.chipButton(act, btnLabel, pal, !granted, 10, pal.surface, 12, 10);
        btn.setTag(btnTag);
        btn.setContentDescription(btnLabel);
        btn.setOnClickListener(v -> openSystemSettings(act, settingsAction));
        card.addView(btn, RamblerUiFactory.matchWrap());
        container.addView(card, RamblerUiFactory.matchWrap(act, 0, 10));
    }

    private static void openSystemSettings(Context ctx, String action) {
        try {
            Intent intent = new Intent(action);
            if (!(ctx instanceof android.app.Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(ctx, "Could not open Android settings screen.", Toast.LENGTH_SHORT).show();
        }
    }

    private static void attachProgressController(LinearLayout cont, View card, LlmProgressController c) {
        ATTACHED_PROGRESS_CONTROLLERS.put(cont, c);
        cont.addOnAttachStateChangeListener(c);
        card.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { c.register(); }
            @Override public void onViewDetachedFromWindow(View v) { c.unregister(); }
        });
        if (cont.isAttachedToWindow()) c.register();
    }
    private static void detachProgressController(LinearLayout cont) {
        LlmProgressController prev = cont == null ? null : ATTACHED_PROGRESS_CONTROLLERS.remove(cont);
        if (prev != null) { cont.removeOnAttachStateChangeListener(prev); prev.unregister(); }
    }

    private static final class LlmProgressController implements View.OnAttachStateChangeListener, RamblerDirectAsrModelManager.ProgressListener {
        private final WeakReference<RamblerEnhancementsActivity> actRef;
        private final Runnable onRefresh;
        private final ProgressViews views;
        private boolean registered, sawInProgress;
        LlmProgressController(RamblerEnhancementsActivity act, Runnable onRefresh, ProgressViews views) {
            actRef = new WeakReference<>(act); this.onRefresh = onRefresh; this.views = views;
        }
        void register() { if (!registered) { registered = true; RamblerDirectAsrModelManager.addProgressListener(this); bindSnapshot(RamblerDirectAsrModelManager.getProgressSnapshot()); } }
        void unregister() { if (registered) { registered = false; RamblerDirectAsrModelManager.removeProgressListener(this); } }
        @Override public void onViewAttachedToWindow(View v) { register(); }
        @Override public void onViewDetachedFromWindow(View v) { unregister(); }
        @Override public void onSnapshotChanged(RamblerDirectAsrModelManager.DownloadProgressSnapshot s) { MAIN_HANDLER.post(() -> bindSnapshot(s)); }
        void bindSnapshot(RamblerDirectAsrModelManager.DownloadProgressSnapshot s) {
            if (!RamblerUiFactory.isUsable(actRef.get())) return;
            RamblerDirectAsrModelManager.ModelPackDescriptor pack = (s == null || s.packId.isEmpty()) ? null : RamblerDirectAsrModelManager.findPackById(s.packId);
            boolean isLlm = pack != null && RamblerOfflineModelCatalog.ENGINE_TYPE_HEX_LLM.equals(pack.engineType);
            if (s == null || !s.inProgress || (pack != null && !isLlm)) {
                views.card.setVisibility(View.GONE);
                if (sawInProgress && s != null && (s.completed || (s.errorMessage != null && !s.errorMessage.isEmpty()))) {
                    sawInProgress = false;
                    if (onRefresh != null) onRefresh.run();
                }
                return;
            }
            sawInProgress = true; views.card.setVisibility(View.VISIBLE);
            views.titleV.setText((s.verifying ? "Preparing " : "Downloading ") + (pack != null ? pack.displayName : s.packId));
            views.statusV.setText(s.statusMessage);
            boolean ind = s.verifying && s.percent <= 0; views.bar.setIndeterminate(ind); if (!ind) views.bar.setProgress(s.percent);
        }
    }

    private static final class LlmDownloadCallback implements RamblerDirectAsrModelManager.DownloadCallback {
        private final WeakReference<RamblerEnhancementsActivity> actRef;
        private final RamblerDirectAsrModelManager.ModelPackDescriptor pack;
        private final Runnable onRefresh;
        LlmDownloadCallback(RamblerEnhancementsActivity act, RamblerDirectAsrModelManager.ModelPackDescriptor pack, Runnable onRefresh) {
            actRef = new WeakReference<>(act); this.pack = pack; this.onRefresh = onRefresh;
        }
        @Override public void onProgress(RamblerDirectAsrModelManager.DownloadProgressSnapshot s) {}
        @Override public void onCompleted(RamblerDirectAsrModelManager.ModelPackDescriptor p, File dir, String sha) {
            RamblerEnhancementsActivity act = actRef.get();
            if (!RamblerUiFactory.isUsable(act)) return;
            act.runOnUiThread(() -> {
                if (!RamblerUiFactory.isUsable(act)) return;
                RamblerBanglaAiSettings.writePreferredLlmPackId(act, (p != null ? p.id : pack.id));
                RamblerBanglaAiSettings.writeNeuralLlmEnabled(act, true);
                Toast.makeText(act, "Installed " + (p != null ? p.displayName : pack.displayName), Toast.LENGTH_SHORT).show();
                if (onRefresh != null) onRefresh.run();
            });
        }
        @Override public void onError(String id, String msg) {
            RamblerEnhancementsActivity act = actRef.get();
            if (!RamblerUiFactory.isUsable(act)) return;
            act.runOnUiThread(() -> {
                if (!RamblerUiFactory.isUsable(act)) return;
                Toast.makeText(act, "Download failed: " + msg, Toast.LENGTH_LONG).show();
                if (onRefresh != null) onRefresh.run();
            });
        }
    }

    private static TextView profileBtn(RamblerEnhancementsActivity act, RamblerWaveformDialogs.Palette pal, String l, String tag, String desc, Runnable onClick) {
        TextView b = RamblerUiFactory.chipButton(act, l, pal, false, 10, pal.surface, 10, 10);
        b.setTag(tag); b.setContentDescription(desc); b.setOnClickListener(v -> onClick.run()); return b;
    }

    private static void showRewriteModePicker(RamblerEnhancementsActivity act, String curMode, Runnable onRefresh) {
        String[] labels = new String[REWRITE_MODES.length];
        for (int i = 0; i < REWRITE_MODES.length; i++) labels[i] = RamblerBanglaRewriteEngine.displayModeLabel(REWRITE_MODES[i]);
        RamblerUiFactory.showSingleChoiceDialog(act, "Default rewrite mode", labels, REWRITE_MODES, curMode,
                c -> { RamblerBanglaAiSettings.writePreferredRewriteMode(act, c); if (onRefresh != null) onRefresh.run(); });
    }

    private static void showPhrasesDialog(RamblerEnhancementsActivity act, Runnable onRefresh) {
        if (!RamblerUiFactory.isUsable(act)) return;
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(act);
        LinearLayout listBox = RamblerUiFactory.col(act, 16, 8, 16, 8);
        Runnable[] rebuild = new Runnable[1];
        rebuild[0] = () -> {
            listBox.removeAllViews();
            RamblerWritingStyleStore.StyleSnapshot fresh = RamblerWritingStyleStore.snapshot(act);
            List<RamblerWritingStyleStore.PhraseEntry> phrases = fresh != null ? fresh.promotedPhrases : null;
            if (phrases == null || phrases.isEmpty()) {
                listBox.addView(RamblerUiFactory.emptyMessage(act, "No promoted phrases learned yet (phrases promote after 3 repeated uses).", pal)); return;
            }
            for (RamblerWritingStyleStore.PhraseEntry e : phrases) {
                if (e == null || e.phrase == null || e.phrase.isEmpty()) continue;
                LinearLayout row = RamblerUiFactory.setMinTouch(RamblerUiFactory.rowCenter(act, 8, 4, 8, 4), act, false);
                row.setBackground(RamblerUiFactory.subTileBackground(act, pal));
                LinearLayout tc = RamblerUiFactory.col(act);
                tc.addView(RamblerUiFactory.text(act, e.phrase, 14f, pal.primary, true));
                tc.addView(RamblerUiFactory.text(act, "Used " + e.count + " time(s)", 11.5f, pal.secondary, false));
                row.addView(tc, RamblerUiFactory.weight1(act, 0, 8));
                TextView rem = RamblerUiFactory.linkAction(act, "Remove", 13f, pal.accent, 10, 8, 10, 8, () -> {
                    RamblerWritingStyleStore.removePromotedPhrase(act, e.phrase);
                    Toast.makeText(act, "Removed \"" + e.phrase + "\".", Toast.LENGTH_SHORT).show();
                    rebuild[0].run(); if (onRefresh != null) onRefresh.run();
                });
                rem.setContentDescription("Remove phrase " + e.phrase); row.addView(rem);
                listBox.addView(row, RamblerUiFactory.matchWrap(act, 0, 6));
            }
        };
        rebuild[0].run();
        RamblerUiFactory.showContentDialog(act, "Learned phrases", RamblerUiFactory.wrapScroll(act, listBox), null, null, "Close");
    }

    private static void showResetConfirmDialog(RamblerEnhancementsActivity act, Runnable onRefresh) {
        if (!RamblerUiFactory.isUsable(act)) return;
        RamblerUiFactory.showConfirm(act, "Reset writing profile?",
                "Clears all locally learned writing register stats, punctuation tendencies, and promoted phrases. Your feature toggles stay unchanged.", "Reset",
                () -> { RamblerWritingStyleStore.resetAll(act); Toast.makeText(act, "Writing profile reset.", Toast.LENGTH_SHORT).show(); if (onRefresh != null) onRefresh.run(); });
    }

    private static void addToggle(Context ctx, LinearLayout c, String t, String s, boolean checked, java.util.function.Consumer<Boolean> onToggle) {
        applyTouchA11y(ctx, RamblerUiFactory.addToggleRow(ctx, c, t, null, s, checked, onToggle), t + ". " + s);
    }
    private static void applyTouchA11y(Context ctx, View v, String desc) {
        if (v == null) return; v.setMinimumHeight(RamblerUiFactory.dp(ctx, 48)); if (desc != null && !desc.isEmpty()) v.setContentDescription(desc);
    }
    private static void notifyToolbar(RamblerEnhancementsActivity act, Runnable onRefresh) {
        RamblerToolbarAccessPoint.refreshRegisteredControllers(act);
        try { Class.forName("dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarRuntime").getMethod("requestLiveRefresh").invoke(null); } catch (Throwable ignored) {}
        if (onRefresh != null) onRefresh.run();
    }
}
