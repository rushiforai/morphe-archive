/*
 * Offline Voice Studio UI Section (SECTION_OFFLINE_VOICE): Offline Readiness, 2-Model ASR Catalog,
 * Collapsible Optional NMT Packs, Live Progress Subscription, Hex Styles, .hexwords SAF, and Telemetry.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.app.AlertDialog;
import android.content.Context;
import android.os.*;
import android.view.View;
import android.widget.*;
import org.json.JSONObject;
import java.io.File;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

/** Renders the {@code SECTION_OFFLINE_VOICE} settings studio inside {@link RamblerEnhancementsActivity}. */
final class HexOfflineStudioSection {
    static final String TAG_READINESS_CARD = "hex_offline_readiness_card",
            TAG_PROGRESS_CARD = "hex_offline_progress_card", TAG_ERROR_CARD = "hex_offline_error_card",
            TAG_FIRST_TIME_CARD = "hex_offline_first_time_card", TAG_DOWNLOAD_MIX_CTA = "hex_offline_download_mix_cta",
            TAG_ADD_PARAKEET_CTA = "hex_offline_add_parakeet_cta", TAG_NMT_TOGGLE_ROW = "hex_offline_nmt_toggle_row",
            TAG_ADVANCED_TOGGLE_ROW = "hex_offline_advanced_toggle_row";

    interface SafHost { void launchImportHexWords(); void launchExportHexWords(); void refreshUi(); }

    private static final String[] STYLES = { HexOfflineSettings.STYLE_POLISHED, HexOfflineSettings.STYLE_CASUAL,
            HexOfflineSettings.STYLE_FORMAL, HexOfflineSettings.STYLE_NOTES, HexOfflineSettings.STYLE_VERBATIM };
    private static final String[] DICTATION_LANG_CODES = { "auto", "bn", "en", "hi", "ar", "es", "fr", "de", "ja", "zh", "ur" };
    private static final String[] DICTATION_LANG_LABELS = { "Auto (Keyboard)", "Bangla", "English", "Hindi", "Arabic", "Spanish", "French", "German", "Japanese", "Chinese", "Urdu" };
    private static final WeakHashMap<Context, Boolean> TRANSLATE_PACKS_EXPANDED = new WeakHashMap<>(),
            ADVANCED_EXPANDED = new WeakHashMap<>();
    private static final WeakHashMap<LinearLayout, StudioProgressController> ATTACHED_PROGRESS_CONTROLLERS = new WeakHashMap<>();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final ExecutorService PING_EXECUTOR = Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r, "hex-studio-ping"); t.setDaemon(true); return t; });

    private HexOfflineStudioSection() {}

    static void setTranslatePacksExpandedForTesting(Context ctx, boolean expanded) { if (ctx != null) TRANSLATE_PACKS_EXPANDED.put(ctx, expanded); }
    static boolean isTranslatePacksExpanded(Context ctx) { return ctx != null && Boolean.TRUE.equals(TRANSLATE_PACKS_EXPANDED.get(ctx)); }
    static void setAdvancedExpandedForTesting(Context ctx, boolean expanded) { if (ctx != null) ADVANCED_EXPANDED.put(ctx, expanded); }
    static boolean isAdvancedExpanded(Context ctx) { return ctx != null && Boolean.TRUE.equals(ADVANCED_EXPANDED.get(ctx)); }

    static void build(RamblerEnhancementsActivity act, LinearLayout container, SafHost safHost) {
        detachProgressController(container);
        if (!RamblerEnhancementsSettings.isOfflineVoiceAvailable(act)) {
            RamblerUiFactory.addDisabledRowWithSecretTap(act, container, "Offline Voice Studio",
                    "Coming soon \u2014 100% on-device voice typing is being rebuilt to use the exact same interface as Rambler+ (Floating Voice Toolbar, Circular Orb & animations) and will unlock once every feature passes full end-to-end verification.",
                    "Coming soon", () -> RamblerOfflineDevUnlockHelper.handleSecretTap(act, safHost::refreshUi));
            return;
        }
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(act);
        HexOfflineSettings.Snapshot hex = HexOfflineSettings.snapshot(act);
        HexVocabularyStore.VocabSnapshot vocab = HexVocabularyStore.snapshot(act);
        List<HexLearnedFixesStore.FixRule> fixes = HexLearnedFixesStore.readAll(act);
        HexOfflineSettings.DiagnosticsSnapshot diag = HexOfflineSettings.readDiagnostics(act);
        List<RamblerDirectAsrModelManager.ModelPackDescriptor> asrPacks = RamblerOfflineModelCatalog.getVisibleOfflineVoicePacks();
        Context appCtx = act.getApplicationContext() != null ? act.getApplicationContext() : act;
        long devRamMb = RamblerOfflineModelCatalog.queryDeviceTotalRamMb(act);

        LinearLayout root = RamblerUiFactory.col(act); container.addView(root, RamblerUiFactory.matchWrap());
        buildReadinessCard(act, root, pal, asrPacks, safHost);
        int installedCount = countInstalledPacks(act, asrPacks);
        if (installedCount == 0 && !RamblerDirectAsrModelManager.isDownloadInProgress()) {
            buildFirstTimeSetupCard(act, root, appCtx, pal, safHost);
        }

        RamblerUiFactory.addSectionHeader(act, root, "Offline speech models", pal);
        StudioProgressController pc = new StudioProgressController(act, safHost, buildProgressCard(act, root, pal, safHost));
        attachProgressController(container, root, pc); pc.bindSnapshot(RamblerDirectAsrModelManager.getProgressSnapshot());
        RamblerDirectAsrModelManager.DownloadProgressSnapshot curSnap = RamblerDirectAsrModelManager.getProgressSnapshot();
        for (RamblerDirectAsrModelManager.ModelPackDescriptor p : asrPacks) addPackCatalogRow(act, root, appCtx, safHost, p, devRamMb, curSnap);

        RamblerUiFactory.addSectionHeader(act, root, "Essentials", pal);
        String activeModelSum = HexOfflineSettings.ENGINE_AUTO.equals(hex.engine)
                ? "Auto (Follows keyboard) \u00B7 Bangla & Mix \u2192 TinyASR Bangla (34 MB) \u00B7 English \u2192 Parakeet"
                : (HexOfflineSettings.LANG_AUTO.equals(hex.language)
                        ? HexOfflineSettings.displayEngineName(hex.engine) + " (switches automatically when keyboard language changes)"
                        : HexOfflineSettings.displayEngineName(hex.engine));
        addRowWithA11y(act, root, "Active model", activeModelSum,
                "Select", true, "Active model: " + HexOfflineSettings.displayEngineName(hex.engine), () -> showEnginePicker(act, safHost));
        addRowWithA11y(act, root, "Dictation language", displayDictationLanguage(hex.language),
                "Select", true, "Dictation language: " + displayDictationLanguage(hex.language), () -> showLanguagePicker(act, safHost));

        boolean advExp = isAdvancedExpanded(act);
        addRowWithA11y(act, root, "Advanced options",
                advExp ? "Tap to collapse style, cleanup, vocabulary, overlay, and diagnostics." : "Style, cleanup, vocabulary, overlay, and diagnostics \u00B7 Tap to expand",
                advExp ? "Hide" : "Show", true,
                "Advanced options, " + (advExp ? "expanded" : "collapsed"), () -> { ADVANCED_EXPANDED.put(act, !advExp); safHost.refreshUi(); }).setTag(TAG_ADVANCED_TOGGLE_ROW);
        if (advExp) {
            RamblerUiFactory.addSectionHeader(act, root, "Hex post-processing & style", pal);
            LinearLayout styleRow = RamblerUiFactory.rowCenter(act);
            for (int i = 0; i < STYLES.length; i++) {
                String sid = STYLES[i], name = HexOfflineSettings.displayStyleName(sid); boolean sel = sid.equals(hex.style);
                TextView chip = RamblerUiFactory.chipButton(act, name, pal, sel, 10, pal.surface, 8, 8);
                chip.setContentDescription("Writing style: " + name + (sel ? ", selected" : ""));
                chip.setOnClickListener(v -> { HexOfflineSettings.writeStyle(act, sid); safHost.refreshUi(); });
                styleRow.addView(chip, RamblerUiFactory.weight1(act, i == 0 ? 0 : 3, i == STYLES.length - 1 ? 0 : 3));
            }
            root.addView(styleRow, RamblerUiFactory.matchWrap(act, 0, 10));

            addHexBool(act, root, safHost, "Remove fillers & stutters", "Strips um/uh/\u0986\u09B9/\u0989\u09AE stutters (preserving Bengali reduplications like \u09A7\u09C0\u09B0\u09C7 \u09A7\u09C0\u09B0\u09C7).", HexOfflineSettings.PREF_KEY_REMOVE_FILLERS, hex.removeFillers);
            addHexBool(act, root, safHost, "Smart lists (1. / bullets)", "Formats explicit \"number one ... number two\" or Notes clauses automatically.", HexOfflineSettings.PREF_KEY_SMART_LISTS, hex.smartLists);
            addHexBool(act, root, safHost, "Spoken numbers & percentages", "Converts spoken numbers (twenty five -> 25 / \u09E8\u09EB on Bengali keyboard).", HexOfflineSettings.PREF_KEY_SPOKEN_NUMBERS, hex.spokenNumbers);
            addBool(act, root, "Spoken punctuation & edit commands", "Converts \u09A6\u09BE\u09DC\u09BF/period/comma/new line and runs voice commands (scratch that, \u09AC\u09BE\u09A4\u09BF\u09B2 \u0995\u09B0\u09CB).", hex.punctuationCommands, v -> {
                HexOfflineSettings.writeBoolean(act, HexOfflineSettings.PREF_KEY_PUNCTUATION_COMMANDS, v);
                HexOfflineSettings.writeBoolean(act, HexOfflineSettings.PREF_KEY_VOICE_EDIT_COMMANDS, v); safHost.refreshUi();
            });
            addRowWithA11y(act, root, "Default signature suffix", hex.signature.isEmpty() ? "None configured (optional line appended after dictation)." : hex.signature,
                    hex.signature.isEmpty() ? "Off" : "Set", true, "Default signature suffix",
                    () -> RamblerUiFactory.showTextInputDialog(act, "Dictation signature", "Optional signature line appended to Offline dictations.",
                            hex.signature, false, false, val -> { HexOfflineSettings.writeString(act, HexOfflineSettings.PREF_KEY_SIGNATURE, val); safHost.refreshUi(); }));

            RamblerUiFactory.addSectionHeader(act, root, "Humming streaming & voice bar", pal);
            addHexBool(act, root, safHost, "Live typing preview (experimental)", "Off by default (matches Rambler+ clean insert). Shows partial words while speaking.", HexOfflineSettings.PREF_KEY_VAD_STREAMING, hex.vadStreaming);
            addRowWithA11y(act, root, "Auto-stop on silence",
                    hex.silenceAutoStopMs <= 0 ? "Never (Unlimited \u2014 stays open until you tap Stop)."
                            : ("Stops automatically after " + (hex.silenceAutoStopMs / 1000) + "s of silence."),
                    hex.silenceAutoStopMs <= 0 ? "Never" : ((hex.silenceAutoStopMs / 1000) + "s"),
                    true, "Auto-stop on silence", () -> showAutoStopPicker(act, safHost));
            addBool(act, root, "Show offline controls overlay in header", "Display cancel, live partial text, and finish buttons over the waveform while dictating.", !hex.voiceOnlyBar,
                    show -> { HexOfflineSettings.writeBoolean(act, HexOfflineSettings.PREF_KEY_VOICE_ONLY_BAR, !show); safHost.refreshUi(); });
            addHexBool(act, root, safHost, "Dictation audio feedback sounds", "Play crisp start & commit tones when Offline dictation starts or inserts.", HexOfflineSettings.PREF_KEY_SOUNDS_ENABLED, hex.soundsEnabled);

            RamblerUiFactory.addSectionHeader(act, root, "Vocabulary & replacements (.hexwords)", pal);
            addRowWithA11y(act, root, "Offline vocabulary & replacements", vocab.words.size() + " custom word(s) \u00B7 " + vocab.replacements.size() + " replacement rule(s)",
                    "Manage", true, "Offline vocabulary and replacements", () -> showVocabDialog(act, vocab, safHost));

            LinearLayout hexActions = RamblerUiFactory.rowCenter(act);
            addActionChip(act, hexActions, "Import .hexwords", "Import .hexwords vocabulary file", false, true, pal, 0, 4, safHost::launchImportHexWords);
            addActionChip(act, hexActions, "Export .hexwords", "Export .hexwords vocabulary file", false, true, pal, 4, 4, safHost::launchExportHexWords);
            boolean canUndo = HexVocabularyStore.canUndoLastImport(act);
            addActionChip(act, hexActions, "Undo import", "Undo last .hexwords import", canUndo, canUndo, pal, 4, 0,
                    () -> { if (HexVocabularyStore.undoLastImport(act)) { Toast.makeText(act, "Reverted last .hexwords import.", Toast.LENGTH_SHORT).show(); safHost.refreshUi(); } });
            root.addView(hexActions, RamblerUiFactory.matchWrap(act, 0, 10));

            addHexBool(act, root, safHost, "Learn from my fixes (2-strike rule)", "Learns spelling corrections after two matching edits offline (never in passwords/incognito).", HexOfflineSettings.PREF_KEY_LEARN_FROM_FIXES, hex.learnFromFixes);
            addRowWithA11y(act, root, "Offline learned fixes", fixes.size() + " tracked correction rule(s)",
                    "Inspect", !fixes.isEmpty(), "Offline learned fixes", fixes.isEmpty() ? null : () -> showLearnedFixesDialog(act, fixes, safHost));

            RamblerUiFactory.addSectionHeader(act, root, "Session diagnostics & latency", pal);
            String diagBody = diag.hasData() ? String.format(Locale.US, "Engine: %s\nCapture: %d ms \u00B7 ASR: %d ms \u00B7 Hex post: %d ms \u00B7 RTF: %.2fx\nOutput: %s",
                    diag.engineUsed, diag.captureMs, diag.asrMs, diag.postMs, diag.rtf, diag.preview) : "No Offline dictation session recorded yet.";
            RamblerUiFactory.addSettingsRow(act, root, "Last Offline session telemetry", diagBody, diag.hasData() ? String.format(Locale.US, "%.2fx RTF", diag.rtf) : "Idle", false, null);
            addRowWithA11y(act, root, "Run Offline Self-Check", "Ping :offline_voice worker and inspect loaded runtimes & installed pack counts.",
                    "Run", true, "Run Offline Self-Check", () -> runOfflineSelfCheck(act));
        }

        if (!RamblerDynamicConfig.OFFLINE_VOICE_DEV_BUILD && !RamblerEnhancementsSettings.isOfflineVoicePubliclyAvailable() && RamblerEnhancementsSettings.isOfflineVoiceDevUnlocked(act)) {
            addRowWithA11y(act, root, "Lock Offline Voice preview", "Re-locks Offline Voice as Coming soon and restores Rambler+ voice typing.",
                    "Developer Preview", true, "Lock Offline Voice preview", () -> {
                        RamblerEnhancementsSettings.writeOfflineVoiceDevUnlocked(act, false); RamblerOfflineVoiceSelectorRuntime.refreshVoiceMicIcon();
                        Toast.makeText(act, "Offline Voice preview locked", Toast.LENGTH_SHORT).show(); safHost.refreshUi();
                    });
        }
    }

    static void buildNmtPacksBlock(RamblerEnhancementsActivity act, LinearLayout container, LinearLayout root, Runnable refreshUi) {
        detachProgressController(container);
        SafHost host = new SafHost() {
            @Override public void launchImportHexWords() {}
            @Override public void launchExportHexWords() {}
            @Override public void refreshUi() { refreshUi.run(); }
        };
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(act);
        Context appCtx = act.getApplicationContext() != null ? act.getApplicationContext() : act;
        long devRamMb = RamblerOfflineModelCatalog.queryDeviceTotalRamMb(act);
        List<RamblerDirectAsrModelManager.ModelPackDescriptor> nmtPacks = RamblerOfflineModelCatalog.getOfflineTranslatePacks();
        int nmtCount = 0; for (RamblerDirectAsrModelManager.ModelPackDescriptor tp : nmtPacks) if (RamblerDirectAsrModelManager.isPackInstalled(act, tp)) nmtCount++;
        boolean exp = isTranslatePacksExpanded(act);
        String nmtSum = exp ? "Tap to collapse. Optional offline MarianMT packs for zero-internet translation."
                : (nmtCount > 0 ? nmtCount + " of " + nmtPacks.size() + " installed \u00B7 Optional offline packs for zero-internet translation."
                        : "Optional offline MarianMT packs for zero-internet translation.");
        addRowWithA11y(act, root, "On-Device NMT packs (optional)", nmtSum, exp ? "Hide" : "Show", true,
                "On-Device NMT packs (optional), " + (exp ? "expanded" : "collapsed"), () -> { TRANSLATE_PACKS_EXPANDED.put(act, !exp); host.refreshUi(); }).setTag(TAG_NMT_TOGGLE_ROW);
        if (exp) {
            StudioProgressController pc = new StudioProgressController(act, host, buildProgressCard(act, root, pal, host));
            attachProgressController(container, root, pc); pc.bindSnapshot(RamblerDirectAsrModelManager.getProgressSnapshot());
            RamblerDirectAsrModelManager.DownloadProgressSnapshot curSnap = RamblerDirectAsrModelManager.getProgressSnapshot();
            for (RamblerDirectAsrModelManager.ModelPackDescriptor p : nmtPacks) addPackCatalogRow(act, root, appCtx, host, p, devRamMb, curSnap);
        }
    }

    private static void buildReadinessCard(RamblerEnhancementsActivity act, LinearLayout container, RamblerWaveformDialogs.Palette pal, List<RamblerDirectAsrModelManager.ModelPackDescriptor> asrPacks, SafHost safHost) {
        RamblerUiFactory.addSectionHeader(act, container, "Offline readiness", pal);
        LinearLayout card = RamblerUiFactory.card(act, 16, 13, false); card.setTag(TAG_READINESS_CARD);
        if (RamblerDynamicConfig.OFFLINE_VOICE_DEV_BUILD) {
            LinearLayout devRow = RamblerUiFactory.rowCenter(act);
            addReadinessText(act, devRow, pal, "Dev Preview \u00B7 Offline Unlocked", "Dedicated offline dev build \u2014 automatic updates skipped.");
            devRow.addView(RamblerUiFactory.text(act, "DEV BUILD", 12f, pal.accent, true));
            card.addView(devRow, RamblerUiFactory.matchWrap(act, 0, 10));
        }
        LinearLayout betaRow = RamblerUiFactory.rowCenter(act);
        addReadinessText(act, betaRow, pal, "Offline Mode (Beta)", "Beta stage \u2014 may be error-prone; actively improved across updates.");
        betaRow.addView(RamblerUiFactory.text(act, "BETA", 12f, pal.accent, true));
        card.addView(betaRow, RamblerUiFactory.matchWrap(act, 0, 10));
        boolean micOk = RamblerEnhancementsActivity.hasRecordAudioPermission(act);
        LinearLayout micRow = RamblerUiFactory.rowCenter(act); micRow.setMinimumHeight(RamblerUiFactory.dp(act, 48));
        addReadinessText(act, micRow, pal, "Microphone permission", micOk ? "Granted for offline voice capture." : "Required before starting offline dictation.");
        TextView micBtn = RamblerUiFactory.chipButton(act, micOk ? "Granted" : "Grant", pal, micOk, 99, pal.surface, 14, 6);
        micBtn.setContentDescription(micOk ? "Microphone permission granted" : "Grant microphone permission");
        micBtn.setEnabled(!micOk); micBtn.setClickable(!micOk); micBtn.setFocusable(!micOk);
        if (!micOk) {
            View.OnClickListener click = v -> act.requestMicrophonePermissionFromStudio();
            micBtn.setOnClickListener(click); micRow.setClickable(true); micRow.setFocusable(true);
            micRow.setContentDescription("Microphone permission not granted. Tap to grant."); micRow.setOnClickListener(click);
        } else micRow.setContentDescription("Microphone permission granted.");
        micRow.addView(micBtn); card.addView(micRow, RamblerUiFactory.matchWrap(act, 0, 10));

        boolean nativeOk = RamblerDirectAsrModelManager.hasNativeRuntimeSupport(act), abiOk = RamblerOfflineNativeLoader.hasArm64AbiSupport();
        String nErr = RamblerOfflineNativeLoader.getLastError();
        String nSum = nativeOk ? "TinyASR, ONNX Runtime, Sherpa-ONNX & Whisper (arm64-v8a) ready."
                : (!abiOk ? "Unsupported CPU ABI (arm64-v8a required for offline ASR)." : (nErr != null && !nErr.trim().isEmpty() ? "Runtime diagnostic: " + nErr.trim() : "Offline native runtime assets unavailable in this build."));
        LinearLayout nativeRow = RamblerUiFactory.rowCenter(act);
        TextView nSumV = addReadinessText(act, nativeRow, pal, "Native runtime ready", nSum),
                nBadge = RamblerUiFactory.text(act, nativeOk ? "Yes" : "Unavailable", 13f, nativeOk ? pal.accent : pal.secondary, true);
        nativeRow.addView(nBadge); card.addView(nativeRow, RamblerUiFactory.matchWrap(act, 0, 10));
        if (nativeOk) scheduleIsolatedWorkerPingCheck(act, card, nSumV, nBadge, pal);

        int inst = countInstalledPacks(act, asrPacks);
        boolean tinyOk = RamblerDirectAsrModelManager.isPackInstalled(act, RamblerOfflineModelCatalog.PACK_TINYASR_BN);
        boolean tinyVadOk = RamblerDirectAsrModelManager.isPackInstalled(act, RamblerOfflineModelCatalog.PACK_TINYASR_VAD);
        boolean vadOk = RamblerDirectAsrModelManager.isPackInstalled(act, RamblerOfflineModelCatalog.PACK_SILERO_VAD) || tinyVadOk;
        boolean parakeetOk = RamblerDirectAsrModelManager.isPackInstalled(act, RamblerOfflineModelCatalog.PACK_PARAKEET_FAST);
        LinearLayout asrRow = RamblerUiFactory.rowCenter(act);
        String asrSum = inst > 0
                ? inst + " of " + asrPacks.size() + " model(s) ready" + (vadOk ? " \u00B7 Silero VAD ready." : " \u00B7 Silero VAD auto-managed.")
                        + (!parakeetOk ? " Add Parakeet English (99.5 MB) for English & Latin-script Mix." : "")
                : "Download TinyASR Bangla (Bangla), Parakeet English (English & Mix), or Whisper Small (99 languages) below.";
        addReadinessText(act, asrRow, pal, "Active ASR packs", asrSum);
        asrRow.addView(RamblerUiFactory.text(act, inst > 0 ? ("Installed (" + inst + ")") : "Download below", 13f, inst > 0 ? pal.accent : pal.secondary, true));
        card.addView(asrRow, RamblerUiFactory.matchWrap());
        if (tinyOk && !parakeetOk && !RamblerDirectAsrModelManager.isDownloadInProgress()) {
            RamblerDirectAsrModelManager.ModelPackDescriptor enPack = RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_PARAKEET_FAST);
            if (enPack != null) {
                Context appCtx = act.getApplicationContext() != null ? act.getApplicationContext() : act;
                TextView addEn = RamblerUiFactory.chipButton(act, "Add Parakeet English (99.5 MB)", pal, true, 12, pal.surface, 14, 9);
                addEn.setTag(TAG_ADD_PARAKEET_CTA);
                addEn.setContentDescription("Download Parakeet English for English and Latin-script Mix");
                addEn.setOnClickListener(v -> {
                    RamblerDirectAsrModelManager.downloadPackAsync(appCtx, enPack, new StudioDownloadCallback(appCtx, safHost, act));
                    safHost.refreshUi();
                });
                card.addView(addEn, RamblerUiFactory.matchWrap(act, 10, 0));
            }
        }
        container.addView(card, RamblerUiFactory.matchWrap(act, 0, 10));
    }

    private static int countInstalledPacks(Context act, List<RamblerDirectAsrModelManager.ModelPackDescriptor> packs) {
        int inst = 0; for (RamblerDirectAsrModelManager.ModelPackDescriptor p : packs) if (RamblerDirectAsrModelManager.isPackInstalled(act, p)) inst++;
        return inst;
    }

    private static void buildFirstTimeSetupCard(RamblerEnhancementsActivity act, LinearLayout container, Context appCtx,
            RamblerWaveformDialogs.Palette pal, SafHost host) {
        RamblerDirectAsrModelManager.ModelPackDescriptor tiny = RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_TINYASR_BN);
        RamblerDirectAsrModelManager.ModelPackDescriptor parakeet = RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_PARAKEET_FAST);
        if (tiny == null) return;
        LinearLayout card = RamblerUiFactory.card(act, 16, 14, false); card.setTag(TAG_FIRST_TIME_CARD);
        card.addView(RamblerUiFactory.text(act, "Set up offline dictation (1-tap)", 15f, pal.primary, true));
        card.addView(RamblerUiFactory.text(act,
                "1) TinyASR Bangla (34.2 MB + 1.9 MB VAD) \u2014 Bangla dictation (writes English loanwords in Bengali script; common terms restored in Mixed mode).\n"
                        + "2) Parakeet English (99.5 MB + 0.2 MB VAD) \u2014 English & accurate Latin-script English in Bangla + English Mix (pairs with TinyASR).\n"
                        + "3) Whisper Small (181.3 MB) \u2014 optional, for 99+ other languages.",
                12.5f, pal.secondary, false), RamblerUiFactory.matchWrap(act, 4, 10));
        if (parakeet != null) {
            TextView mixCta = RamblerUiFactory.chipButton(act, "Download Bangla + English Mix (133.7 MB)", pal, true, 12, pal.surface, 14, 10);
            mixCta.setTag(TAG_DOWNLOAD_MIX_CTA);
            mixCta.setContentDescription("Download TinyASR Bangla and Parakeet English together");
            mixCta.setOnClickListener(v -> {
                downloadPacksSequentially(appCtx, Arrays.asList(tiny, parakeet), 0, host, act);
                host.refreshUi();
            });
            card.addView(mixCta, RamblerUiFactory.matchWrap(act, 0, 8));
        }
        TextView cta = RamblerUiFactory.chipButton(act, "Download TinyASR Bangla only (34.2 MB)", pal, parakeet == null, 12, pal.surface, 14, 9);
        cta.setContentDescription("Download recommended TinyASR Bangla offline model");
        cta.setOnClickListener(v -> {
            RamblerDirectAsrModelManager.downloadPackAsync(appCtx, tiny, new StudioDownloadCallback(appCtx, host, act));
            host.refreshUi();
        });
        card.addView(cta, RamblerUiFactory.matchWrap());
        container.addView(card, RamblerUiFactory.matchWrap(act, 0, 10));
    }

    static void downloadPacksSequentially(Context appCtx, List<RamblerDirectAsrModelManager.ModelPackDescriptor> packs,
            int index, SafHost host, RamblerEnhancementsActivity act) {
        if (appCtx == null || packs == null) return;
        int nextIdx = index;
        while (nextIdx < packs.size() && (packs.get(nextIdx) == null || RamblerDirectAsrModelManager.isPackInstalled(appCtx, packs.get(nextIdx)))) {
            nextIdx++;
        }
        if (nextIdx >= packs.size()) return;
        final int curIdx = nextIdx;
        final RamblerDirectAsrModelManager.ModelPackDescriptor pack = packs.get(curIdx);
        final WeakReference<RamblerEnhancementsActivity> actRef = new WeakReference<>(act);
        RamblerDirectAsrModelManager.downloadPackAsync(appCtx, pack, new RamblerDirectAsrModelManager.DownloadCallback() {
            @Override public void onProgress(RamblerDirectAsrModelManager.DownloadProgressSnapshot s) {}
            @Override public void onCompleted(RamblerDirectAsrModelManager.ModelPackDescriptor p, File d, String sha) {
                RamblerEnhancementsActivity a = actRef.get();
                boolean hasMore = false;
                for (int i = curIdx + 1; i < packs.size(); i++) {
                    if (packs.get(i) != null && !RamblerDirectAsrModelManager.isPackInstalled(appCtx, packs.get(i))) { hasMore = true; break; }
                }
                if (RamblerUiFactory.isUsable(a)) {
                    String msg = hasMore ? ("Installed " + p.displayName + " \u2014 starting next model...") : ("Installed " + p.displayName);
                    a.runOnUiThread(() -> { if (RamblerUiFactory.isUsable(a)) { Toast.makeText(a, msg, Toast.LENGTH_SHORT).show(); host.refreshUi(); } });
                }
                if (hasMore) downloadPacksSequentially(appCtx, packs, curIdx + 1, host, a);
            }
            @Override public void onError(String id, String msg) {
                RamblerEnhancementsActivity a = actRef.get();
                if (RamblerUiFactory.isUsable(a)) {
                    a.runOnUiThread(() -> { if (RamblerUiFactory.isUsable(a)) { Toast.makeText(a, "Download failed: " + msg, Toast.LENGTH_LONG).show(); host.refreshUi(); } });
                }
            }
        });
    }

    static void maybeShowFirstTimeDownloadPrompt(RamblerEnhancementsActivity act, SafHost host) {
        if (!RamblerUiFactory.isUsable(act) || !RamblerEnhancementsSettings.isOfflineVoiceAvailable(act)) return;
        List<RamblerDirectAsrModelManager.ModelPackDescriptor> asrPacks = RamblerOfflineModelCatalog.getVisibleOfflineVoicePacks();
        if (countInstalledPacks(act, asrPacks) > 0 || RamblerDirectAsrModelManager.isDownloadInProgress()) return;
        RamblerDirectAsrModelManager.ModelPackDescriptor rec = RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_TINYASR_BN);
        if (rec == null) return;
        Context appCtx = act.getApplicationContext() != null ? act.getApplicationContext() : act;
        RamblerEnhancementsActivity.showTrackedDialog(act, new AlertDialog.Builder(act)
                .setTitle("Download Offline Speech Model")
                .setMessage("Offline mode needs a one-time download (all 3 are optional unless you use those languages):\n\n"
                        + "\u2022 TinyASR Bangla (34.2 MB + 1.9 MB VAD) \u2014 Bangla dictation.\n"
                        + "\u2022 Parakeet English (99.5 MB + 0.2 MB VAD) \u2014 add for English & accurate Latin-script Bangla+English Mix.\n"
                        + "\u2022 Whisper Small (181.3 MB) \u2014 optional, for 99+ other languages.")
                .setPositiveButton("Download (34.2 MB)", (d, w) -> {
                    RamblerDirectAsrModelManager.downloadPackAsync(appCtx, rec, new StudioDownloadCallback(appCtx, host, act));
                    host.refreshUi();
                })
                .setNegativeButton("Later", null));
    }

    private static TextView addReadinessText(Context act, LinearLayout row, RamblerWaveformDialogs.Palette pal, String t, String s) {
        LinearLayout col = RamblerUiFactory.col(act); col.addView(RamblerUiFactory.text(act, t, 14.5f, pal.primary, true));
        TextView sv = RamblerUiFactory.text(act, s, 12.5f, pal.secondary, false); col.addView(sv, RamblerUiFactory.matchWrap(act, 2, 0));
        row.addView(col, RamblerUiFactory.weight1(act, 0, 10)); return sv;
    }

    private static ProgressViews buildProgressCard(RamblerEnhancementsActivity act, LinearLayout container, RamblerWaveformDialogs.Palette pal, SafHost host) {
        LinearLayout card = RamblerUiFactory.card(act, 16, 12, false); card.setTag(TAG_PROGRESS_CARD); card.setVisibility(View.GONE);
        LinearLayout header = RamblerUiFactory.rowCenter(act), textCol = RamblerUiFactory.col(act);
        TextView tv = RamblerUiFactory.text(act, "Downloading model...", 14f, pal.primary, true), sv = RamblerUiFactory.text(act, "", 12.5f, pal.secondary, false);
        textCol.addView(tv); textCol.addView(sv, RamblerUiFactory.matchWrap(act, 2, 0)); header.addView(textCol, RamblerUiFactory.weight1(act, 0, 10));
        TextView action = RamblerUiFactory.chipButton(act, "Cancel", pal, false, 99, pal.surface, 14, 6);
        action.setContentDescription("Cancel active model download"); action.setOnClickListener(v -> { RamblerDirectAsrModelManager.cancelDownload(); host.refreshUi(); });
        header.addView(action); card.addView(header, RamblerUiFactory.matchWrap(act, 0, 8));
        ProgressBar bar = new ProgressBar(act, null, android.R.attr.progressBarStyleHorizontal); bar.setMax(100); bar.setContentDescription("Model pack download progress");
        card.addView(bar, RamblerUiFactory.matchWrap()); container.addView(card, RamblerUiFactory.matchWrap(act, 0, 10));
        return new ProgressViews(card, tv, sv, bar, action);
    }

    private static void addPackCatalogRow(RamblerEnhancementsActivity act, LinearLayout container, Context appCtx, SafHost host,
            RamblerDirectAsrModelManager.ModelPackDescriptor pack, long deviceRamMb, RamblerDirectAsrModelManager.DownloadProgressSnapshot curSnap) {
        boolean inst = RamblerDirectAsrModelManager.isPackInstalled(act, pack);
        boolean activeDl = curSnap != null && curSnap.inProgress && pack.id.equals(curSnap.packId);
        String sz = String.format(Locale.US, "%.1f MB", pack.sizeBytes / (1024.0 * 1024.0)), ram = pack.minRamMb > 0 ? (" \u00B7 Min " + (pack.minRamMb / 1000.0) + " GB RAM") : "";
        String sum = activeDl
                ? RamblerDirectAsrModelManager.formatProgressSummary(curSnap)
                : (pack.description + " (" + sz + ram + ")" + (RamblerOfflineModelCatalog.fitsDeviceRam(pack, deviceRamMb) ? "" : " [Low RAM warning]"));
        String badge = inst ? "Installed" : (activeDl ? (curSnap.verifying ? "Preparing" : (curSnap.percent + "%")) : "Get");
        addRowWithA11y(act, container, pack.displayName, sum, badge, true,
                pack.displayName + ", " + (inst ? "installed, tap to manage" : (activeDl ? ("downloading " + curSnap.percent + " percent") : "tap to download")), () -> {
                    if (inst) RamblerEnhancementsActivity.showTrackedDialog(act, new AlertDialog.Builder(act)
                            .setTitle("Remove offline pack?").setMessage("Delete " + pack.displayName + " from local storage?")
                            .setPositiveButton("Delete", (d, w) -> {
                                RamblerDirectAsrModelManager.deletePack(appCtx, pack.id); RamblerOfflineVoiceBackendClient.getInstance().unloadIdleIfBound();
                                Toast.makeText(act, "Deleted " + pack.displayName, Toast.LENGTH_SHORT).show(); host.refreshUi();
                            }).setNegativeButton("Keep", null));
                    else if (activeDl) { RamblerDirectAsrModelManager.cancelDownload(); host.refreshUi(); }
                    else { RamblerDirectAsrModelManager.downloadPackAsync(appCtx, pack, new StudioDownloadCallback(appCtx, host, act)); host.refreshUi(); }
                });
    }

    private static LinearLayout addRowWithA11y(Context ctx, LinearLayout c, String t, String s, String b, boolean en, String desc, Runnable click) {
        LinearLayout r = RamblerUiFactory.addSettingsRow(ctx, c, t, s, b, en, click);
        if (r != null) { r.setMinimumHeight(RamblerUiFactory.dp(ctx, 48)); if (desc != null && !desc.isEmpty()) r.setContentDescription(desc); }
        return r;
    }

    private static void addActionChip(Context ctx, LinearLayout row, String lbl, String desc, boolean sel, boolean en,
            RamblerWaveformDialogs.Palette pal, int sDp, int eDp, Runnable click) {
        TextView btn = RamblerUiFactory.chipButton(ctx, lbl, pal, sel, 10, pal.surface, 10, 10);
        btn.setContentDescription(desc); btn.setAlpha(en ? 1f : 0.45f); btn.setEnabled(en); btn.setOnClickListener(v -> click.run());
        row.addView(btn, RamblerUiFactory.weight1(ctx, sDp, eDp));
    }
    private static void addHexBool(Context act, LinearLayout c, SafHost h, String t, String s, String k, boolean cur) {
        addBool(act, c, t, s, cur, v -> { HexOfflineSettings.writeBoolean(act, k, v); h.refreshUi(); });
    }
    private static void addBool(Context act, LinearLayout c, String t, String s, boolean chk, Consumer<Boolean> cb) {
        LinearLayout r = RamblerUiFactory.addToggleRow(act, c, t, null, s, chk, cb);
        if (r != null) { r.setMinimumHeight(RamblerUiFactory.dp(act, 48)); r.setContentDescription(t + ". " + s); }
    }

    private static void attachProgressController(LinearLayout cont, LinearLayout root, StudioProgressController c) {
        ATTACHED_PROGRESS_CONTROLLERS.put(cont, c); cont.addOnAttachStateChangeListener(c);
        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { c.register(); }
            @Override public void onViewDetachedFromWindow(View v) { c.unregister(); }
        });
        if (cont.isAttachedToWindow()) c.register();
    }
    private static void detachProgressController(LinearLayout c) {
        StudioProgressController prev = c == null ? null : ATTACHED_PROGRESS_CONTROLLERS.remove(c); if (prev != null) { c.removeOnAttachStateChangeListener(prev); prev.unregister(); }
    }

    static String[] pickerEngineIds() {
        return new String[] { HexOfflineSettings.ENGINE_AUTO, HexOfflineSettings.ENGINE_TINYASR_BN,
                HexOfflineSettings.ENGINE_ZIPFORMER_BN, HexOfflineSettings.ENGINE_PARAKEET_TDT,
                HexOfflineSettings.ENGINE_HEX_WHISPER_SMALL };
    }

    private static void scheduleIsolatedWorkerPingCheck(RamblerEnhancementsActivity act, LinearLayout card, TextView sumV, TextView badgeV, RamblerWaveformDialogs.Palette pal) {
        Context app = act.getApplicationContext();
        WeakReference<RamblerEnhancementsActivity> aR = new WeakReference<>(act); WeakReference<LinearLayout> cR = new WeakReference<>(card);
        WeakReference<TextView> sR = new WeakReference<>(sumV), bR = new WeakReference<>(badgeV);
        PING_EXECUTOR.execute(() -> {
            String errTxt = null;
            try {
                String raw = RamblerOfflineVoiceBackendClient.getInstance().pingIsolatedService(app);
                if (raw != null && raw.trim().startsWith("{")) {
                    JSONObject o = new JSONObject(raw); boolean nOk = o.optBoolean("nativeLoaded", false), hOk = o.optBoolean("hexSpeechLoaded", nOk);
                    String err = o.optString("error", "").trim();
                    if (!o.optBoolean("ok", false) || !nOk || !hOk) errTxt = err.isEmpty() ? "Isolated worker reported an unloaded native library." : "Isolated worker error: " + sanitizePingError(err);
                }
            } catch (Throwable err) {
                String m = err.getMessage(); errTxt = (m != null && !m.trim().isEmpty()) ? "Isolated worker check failed: " + sanitizePingError(m) : "Isolated worker check unavailable.";
            }
            if (errTxt == null) return; String fin = errTxt;
            MAIN_HANDLER.post(() -> {
                LinearLayout lc = cR.get(); TextView ls = sR.get(), lb = bR.get();
                if (!RamblerUiFactory.isUsable(aR.get()) || lc == null || ls == null || !lc.isAttachedToWindow()) return;
                ls.setText(fin); if (lb != null) { lb.setText("Check"); lb.setTextColor(pal.secondary); }
            });
        });
    }

    private static String sanitizePingError(String raw) { String c = raw.replace('\n', ' ').replace('\r', ' ').trim(); return c.length() <= 96 ? c : (c.substring(0, 93) + "..."); }

    private static void showEnginePicker(RamblerEnhancementsActivity act, SafHost host) {
        String[] ids = pickerEngineIds(), labels = new String[ids.length]; for (int i = 0; i < ids.length; i++) labels[i] = HexOfflineSettings.displayEngineName(ids[i]);
        RamblerEnhancementsActivity.showTrackedDialog(act, new AlertDialog.Builder(act).setTitle("Preferred offline ASR engine")
                .setItems(labels, (d, w) -> { HexOfflineSettings.writeEngine(act, ids[w]); host.refreshUi(); }).setNegativeButton("Cancel", null));
    }

    static String displayDictationLanguage(String code) {
        String norm = HexOfflineSettings.normalizeLanguage(code);
        for (int i = 0; i < DICTATION_LANG_CODES.length; i++) if (DICTATION_LANG_CODES[i].equals(norm)) return DICTATION_LANG_LABELS[i];
        return norm.toUpperCase(Locale.ROOT);
    }

    private static void showLanguagePicker(RamblerEnhancementsActivity act, SafHost host) {
        RamblerEnhancementsActivity.showTrackedDialog(act, new AlertDialog.Builder(act).setTitle("Dictation language")
                .setItems(DICTATION_LANG_LABELS, (d, w) -> { HexOfflineSettings.writeLanguage(act, DICTATION_LANG_CODES[w]); host.refreshUi(); }).setNegativeButton("Cancel", null));
    }

    private static void showAutoStopPicker(RamblerEnhancementsActivity act, SafHost host) {
        String[] labels = {"Never (Unlimited)", "5 seconds", "10 seconds", "20 seconds"};
        int[] values = {0, 5000, 10000, 20000};
        RamblerEnhancementsActivity.showTrackedDialog(act, new AlertDialog.Builder(act).setTitle("Auto-stop on silence")
                .setItems(labels, (d, w) -> { HexOfflineSettings.writeInt(act, HexOfflineSettings.PREF_KEY_SILENCE_AUTO_STOP_MS, values[w]); host.refreshUi(); }).setNegativeButton("Cancel", null));
    }

    private static void runOfflineSelfCheck(RamblerEnhancementsActivity act) {
        Context app = act.getApplicationContext() != null ? act.getApplicationContext() : act;
        WeakReference<RamblerEnhancementsActivity> aR = new WeakReference<>(act);
        Toast.makeText(act, "Running offline self-check...", Toast.LENGTH_SHORT).show();
        PING_EXECUTOR.execute(() -> {
            String proc = "unknown", ortVer = "unknown", err = ""; boolean nativeOk = false, hexOk = false, pingOk = false;
            try {
                String raw = RamblerOfflineVoiceBackendClient.getInstance().pingIsolatedService(app);
                if (raw != null && raw.trim().startsWith("{")) {
                    JSONObject o = new JSONObject(raw);
                    pingOk = o.optBoolean("ok", false);
                    proc = o.optString("process", "unknown");
                    ortVer = o.optString("ortVersion", "unknown");
                    nativeOk = o.optBoolean("nativeLoaded", false);
                    hexOk = o.optBoolean("hexSpeechLoaded", false);
                    err = o.optString("error", "").trim();
                } else err = raw == null ? "Empty ping response." : raw.trim();
            } catch (Throwable t) {
                err = (t.getMessage() != null && !t.getMessage().trim().isEmpty()) ? t.getMessage().trim() : t.getClass().getSimpleName();
            }
            int asrCount = 0; for (RamblerDirectAsrModelManager.ModelPackDescriptor p : RamblerOfflineModelCatalog.getVisibleOfflineVoicePacks()) if (RamblerDirectAsrModelManager.isPackInstalled(app, p)) asrCount++;
            int vadCount = RamblerDirectAsrModelManager.isPackInstalled(app, RamblerOfflineModelCatalog.PACK_SILERO_VAD) ? 1 : 0;
            int nmtCount = 0; for (RamblerDirectAsrModelManager.ModelPackDescriptor p : RamblerOfflineModelCatalog.getOfflineTranslatePacks()) if (RamblerDirectAsrModelManager.isPackInstalled(app, p)) nmtCount++;
            String msg = "Status: " + (pingOk ? "OK" : "Check required")
                    + "\nProcess: " + proc
                    + "\nORT version: " + ortVer
                    + "\nnativeLoaded: " + nativeOk
                    + "\nhexSpeechLoaded: " + hexOk
                    + "\nInstalled ASR packs: " + asrCount + " / " + RamblerOfflineModelCatalog.getVisibleOfflineVoicePacks().size()
                    + "\nInstalled VAD packs: " + vadCount + " / 1"
                    + "\nInstalled NMT packs: " + nmtCount + " / " + RamblerOfflineModelCatalog.getOfflineTranslatePacks().size()
                    + (err.isEmpty() ? "" : "\nError: " + sanitizePingError(err));
            MAIN_HANDLER.post(() -> {
                RamblerEnhancementsActivity a = aR.get();
                if (!RamblerUiFactory.isUsable(a)) return;
                RamblerEnhancementsActivity.showTrackedDialog(a, new AlertDialog.Builder(a).setTitle("Offline Self-Check").setMessage(msg).setPositiveButton("OK", null));
            });
        });
    }

    private static void showVocabDialog(RamblerEnhancementsActivity act, HexVocabularyStore.VocabSnapshot vocab, SafHost host) {
        RamblerEnhancementsActivity.showTrackedDialog(act, new AlertDialog.Builder(act)
                .setTitle("Hex vocabulary (" + vocab.words.size() + " words, " + vocab.replacements.size() + " replacements)")
                .setItems(new String[] {"+ Add custom word", "+ Add word replacement (from -> to)"}, (d, which) -> {
                    if (which == 0) RamblerUiFactory.showTextInputDialog(act, "Add custom word", "Proper noun or jargon preserved during Hex cleanup.", "", true, false,
                            w -> { if (HexVocabularyStore.addWord(act, w)) { Toast.makeText(act, "Added word.", Toast.LENGTH_SHORT).show(); host.refreshUi(); } });
                    else RamblerUiFactory.showTextInputDialog(act, "Add replacement (from -> to)", "Format: heard -> output (e.g. rambler bangla -> Rambler Bangla)",
                            "", true, false, raw -> {
                                String[] p = raw.split("->", 2); boolean ok = p.length == 2 && HexVocabularyStore.upsertReplacement(act, p[0], p[1]);
                                Toast.makeText(act, ok ? "Saved replacement rule." : "Use format: from -> to", Toast.LENGTH_SHORT).show(); if (ok) host.refreshUi();
                            });
                }).setNegativeButton("Close", null));
    }

    private static void showLearnedFixesDialog(RamblerEnhancementsActivity act, List<HexLearnedFixesStore.FixRule> fixes, SafHost host) {
        String[] labels = new String[fixes.size()];
        for (int i = 0; i < fixes.size(); i++) {
            HexLearnedFixesStore.FixRule r = fixes.get(i);
            labels[i] = r.heard + " \u2192 " + r.meant + " [" + (r.contradictions > 0 ? "Blocked" : (r.promoted ? (r.enabled ? "Active" : "Paused") : "Pending")) + " \u00D7" + r.count + "]";
        }
        RamblerEnhancementsActivity.showTrackedDialog(act, new AlertDialog.Builder(act).setTitle("Offline learned fixes (" + fixes.size() + ")")
                .setItems(labels, (d, w) -> { HexLearnedFixesStore.setRuleEnabled(act, fixes.get(w).id, !fixes.get(w).enabled); host.refreshUi(); })
                .setNeutralButton("Clear all", (d, w) -> { HexLearnedFixesStore.clearAll(act); host.refreshUi(); }).setNegativeButton("Close", null));
    }

    private static final class ProgressViews {
        final LinearLayout card; final TextView titleView, statusView, actionBtn; final ProgressBar progressBar;
        ProgressViews(LinearLayout c, TextView t, TextView s, ProgressBar p, TextView a) { card = c; titleView = t; statusView = s; progressBar = p; actionBtn = a; }
    }

    private static final class StudioProgressController implements View.OnAttachStateChangeListener, RamblerDirectAsrModelManager.ProgressListener {
        private final WeakReference<RamblerEnhancementsActivity> actRef; private final SafHost host; private final ProgressViews views; private boolean registered, sawInProgress;
        StudioProgressController(RamblerEnhancementsActivity a, SafHost h, ProgressViews v) { actRef = new WeakReference<>(a); host = h; views = v; }
        void register() { if (!registered) { registered = true; RamblerDirectAsrModelManager.addProgressListener(this); bindSnapshot(RamblerDirectAsrModelManager.getProgressSnapshot()); } }
        void unregister() { if (registered) { registered = false; RamblerDirectAsrModelManager.removeProgressListener(this); } }
        @Override public void onViewAttachedToWindow(View v) { register(); }
        @Override public void onViewDetachedFromWindow(View v) { unregister(); }
        @Override public void onSnapshotChanged(RamblerDirectAsrModelManager.DownloadProgressSnapshot s) { MAIN_HANDLER.post(() -> bindSnapshot(s)); }
        void bindSnapshot(RamblerDirectAsrModelManager.DownloadProgressSnapshot s) {
            RamblerEnhancementsActivity act = actRef.get();
            if (!RamblerUiFactory.isUsable(act)) return;
            if (s == null || !s.inProgress) {
                boolean hasErr = s != null && s.errorMessage != null && !s.errorMessage.isEmpty() && !"Download cancelled.".equals(s.statusMessage);
                if (hasErr) {
                    RamblerDirectAsrModelManager.ModelPackDescriptor pack = RamblerDirectAsrModelManager.findPackById(s.packId);
                    views.card.setVisibility(View.VISIBLE);
                    views.card.setTag(TAG_ERROR_CARD);
                    views.titleView.setText("Download failed: " + (pack != null ? pack.displayName : s.packId));
                    views.statusView.setText(s.errorMessage);
                    views.progressBar.setVisibility(View.GONE);
                    views.actionBtn.setText(pack != null ? "Retry" : "Dismiss");
                    views.actionBtn.setOnClickListener(v -> {
                        if (pack != null) {
                            Context appCtx = act.getApplicationContext() != null ? act.getApplicationContext() : act;
                            RamblerDirectAsrModelManager.downloadPackAsync(appCtx, pack, new StudioDownloadCallback(appCtx, host, act));
                        } else views.card.setVisibility(View.GONE);
                    });
                    if (sawInProgress) { sawInProgress = false; host.refreshUi(); }
                    return;
                }
                views.card.setVisibility(View.GONE);
                views.card.setTag(TAG_PROGRESS_CARD);
                if (sawInProgress && s != null && s.completed) { sawInProgress = false; host.refreshUi(); }
                return;
            }
            sawInProgress = true; views.card.setVisibility(View.VISIBLE); views.card.setTag(TAG_PROGRESS_CARD);
            views.progressBar.setVisibility(View.VISIBLE);
            views.actionBtn.setText("Cancel");
            views.actionBtn.setOnClickListener(v -> { RamblerDirectAsrModelManager.cancelDownload(); host.refreshUi(); });
            RamblerDirectAsrModelManager.ModelPackDescriptor pack = RamblerDirectAsrModelManager.findPackById(s.packId);
            views.titleView.setText((s.verifying ? "Preparing " : "Downloading ") + (pack != null ? pack.displayName : s.packId));
            views.statusView.setText(RamblerDirectAsrModelManager.formatProgressSummary(s));
            boolean ind = s.verifying && s.percent <= 0; views.progressBar.setIndeterminate(ind); if (!ind) views.progressBar.setProgress(s.percent);
        }
    }

    private static final class StudioDownloadCallback implements RamblerDirectAsrModelManager.DownloadCallback {
        private final SafHost host; private final WeakReference<RamblerEnhancementsActivity> actRef;
        StudioDownloadCallback(Context appCtx, SafHost h, RamblerEnhancementsActivity a) { host = h; actRef = new WeakReference<>(a); }
        @Override public void onProgress(RamblerDirectAsrModelManager.DownloadProgressSnapshot s) {}
        @Override public void onCompleted(RamblerDirectAsrModelManager.ModelPackDescriptor p, File d, String sha) { postToast("Installed " + (p != null ? p.displayName : "pack"), Toast.LENGTH_SHORT); }
        @Override public void onError(String id, String msg) { postToast("Download failed: " + msg, Toast.LENGTH_LONG); }
        private void postToast(String txt, int dur) {
            RamblerEnhancementsActivity act = actRef.get(); if (!RamblerUiFactory.isUsable(act)) return;
            act.runOnUiThread(() -> { if (RamblerUiFactory.isUsable(act)) { Toast.makeText(act, txt, dur).show(); host.refreshUi(); } });
        }
    }
}
