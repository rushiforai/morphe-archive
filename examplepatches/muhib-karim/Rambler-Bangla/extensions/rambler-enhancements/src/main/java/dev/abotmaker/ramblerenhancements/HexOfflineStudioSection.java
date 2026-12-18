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
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;

/** Renders the {@code SECTION_OFFLINE_VOICE} settings studio inside {@link RamblerEnhancementsActivity}. */
final class HexOfflineStudioSection {
    static final String TAG_READINESS_CARD = "hex_offline_readiness_card";
    static final String TAG_PROGRESS_CARD = "hex_offline_progress_card";
    static final String TAG_NMT_TOGGLE_ROW = "hex_offline_nmt_toggle_row";

    interface SafHost {
        void launchImportHexWords();
        void launchExportHexWords();
        void refreshUi();
    }

    private static final WeakHashMap<Context, Boolean> TRANSLATE_PACKS_EXPANDED = new WeakHashMap<>();
    private static final WeakHashMap<LinearLayout, StudioProgressController> ATTACHED_PROGRESS_CONTROLLERS =
            new WeakHashMap<>();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private HexOfflineStudioSection() {}

    static void setTranslatePacksExpandedForTesting(Context ctx, boolean expanded) {
        if (ctx != null) {
            TRANSLATE_PACKS_EXPANDED.put(ctx, expanded);
        }
    }

    static boolean isTranslatePacksExpanded(Context ctx) {
        return ctx != null && Boolean.TRUE.equals(TRANSLATE_PACKS_EXPANDED.get(ctx));
    }

    static void build(
            RamblerEnhancementsActivity act,
            LinearLayout container,
            SafHost safHost) {
        detachProgressController(container);

        if (!RamblerEnhancementsSettings.isOfflineVoiceAvailable(act)) {
            RamblerUiFactory.addDisabledRowWithSecretTap(
                    act,
                    container,
                    "Offline Voice Studio",
                    "Coming soon \u2014 100% on-device voice typing is being rebuilt to use the exact same interface as Rambler+ (Floating Voice Toolbar, Circular Orb & animations) and will unlock once every feature passes full end-to-end verification.",
                    "Coming soon",
                    () -> RamblerOfflineDevUnlockHelper.handleSecretTap(act, safHost::refreshUi));
            return;
        }

        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(act);
        HexOfflineSettings.Snapshot hex = HexOfflineSettings.snapshot(act);
        HexVocabularyStore.VocabSnapshot vocab = HexVocabularyStore.snapshot(act);
        List<HexLearnedFixesStore.FixRule> fixes = HexLearnedFixesStore.readAll(act);
        RamblerVoiceTranslateSettings.Snapshot tCfg = RamblerVoiceTranslateSettings.snapshot(act);
        HexOfflineSettings.DiagnosticsSnapshot diag = HexOfflineSettings.readDiagnostics(act);
        List<RamblerDirectAsrModelManager.ModelPackDescriptor> visibleAsrPacks =
                RamblerOfflineModelCatalog.getVisibleOfflineVoicePacks();
        Context appCtx = act.getApplicationContext() != null ? act.getApplicationContext() : act;
        long deviceRamMb = RamblerOfflineModelCatalog.queryDeviceTotalRamMb(act);

        // Wrapper root inside container ensures navigating to another section detaches progress listener cleanly
        LinearLayout studioRoot = RamblerUiFactory.col(act);
        container.addView(studioRoot, RamblerUiFactory.matchWrap());

        // 1. Top Offline Readiness Card (Mic permission, Native runtime, Active ASR packs)
        buildReadinessCard(act, studioRoot, pal, visibleAsrPacks);

        // 2. On-Device ASR & Collapsible Translation Packs
        RamblerUiFactory.addSectionHeader(act, studioRoot, "On-device ASR & translation packs", pal);
        LinearLayout engineRow = RamblerUiFactory.addSettingsRow(
                act, studioRoot, "Preferred ASR engine",
                HexOfflineSettings.displayEngineName(hex.engine), "Select", true,
                () -> showEnginePicker(act, safHost));
        applyTouchAndA11y(act, engineRow, "Preferred ASR engine: " + HexOfflineSettings.displayEngineName(hex.engine));

        ProgressViews progressViews = buildProgressCard(act, studioRoot, pal, safHost);
        StudioProgressController progressController =
                new StudioProgressController(act, safHost, progressViews);
        attachProgressController(container, studioRoot, progressController);
        progressController.bindSnapshot(RamblerDirectAsrModelManager.getProgressSnapshot());

        for (RamblerDirectAsrModelManager.ModelPackDescriptor pack : visibleAsrPacks) {
            addPackCatalogRow(act, studioRoot, appCtx, safHost, pack, deviceRamMb);
        }

        List<RamblerDirectAsrModelManager.ModelPackDescriptor> translatePacks =
                RamblerOfflineModelCatalog.getOfflineTranslatePacks();
        int installedNmtCount = 0;
        for (RamblerDirectAsrModelManager.ModelPackDescriptor tp : translatePacks) {
            if (RamblerDirectAsrModelManager.isPackInstalled(act, tp)) {
                installedNmtCount++;
            }
        }
        boolean translateExpanded = isTranslatePacksExpanded(act);
        String nmtSummary = translateExpanded
                ? "Tap to collapse optional on-device translation packs."
                : (installedNmtCount > 0
                ? installedNmtCount + " of " + translatePacks.size() + " translation pack(s) installed \u00B7 Tap to expand"
                : translatePacks.size() + " optional on-device translation packs \u00B7 Tap to expand");
        LinearLayout nmtToggleRow = RamblerUiFactory.addSettingsRow(
                act,
                studioRoot,
                "Offline translation packs (optional)",
                nmtSummary,
                translateExpanded ? "Hide" : "Show",
                true,
                () -> {
                    TRANSLATE_PACKS_EXPANDED.put(act, !translateExpanded);
                    safHost.refreshUi();
                });
        nmtToggleRow.setTag(TAG_NMT_TOGGLE_ROW);
        applyTouchAndA11y(act, nmtToggleRow,
                "Offline translation packs (optional), " + (translateExpanded ? "expanded" : "collapsed"));
        if (translateExpanded) {
            for (RamblerDirectAsrModelManager.ModelPackDescriptor pack : translatePacks) {
                addPackCatalogRow(act, studioRoot, appCtx, safHost, pack, deviceRamMb);
            }
        }

        // 3. Hex Writing Style & Formatting
        RamblerUiFactory.addSectionHeader(act, studioRoot, "Hex post-processing & style", pal);
        LinearLayout styleRow = RamblerUiFactory.rowCenter(act);
        String[] styles = {
                HexOfflineSettings.STYLE_POLISHED,
                HexOfflineSettings.STYLE_CASUAL,
                HexOfflineSettings.STYLE_FORMAL,
                HexOfflineSettings.STYLE_NOTES,
                HexOfflineSettings.STYLE_VERBATIM
        };
        for (int i = 0; i < styles.length; i++) {
            String sid = styles[i];
            boolean selected = sid.equals(hex.style);
            String styleName = HexOfflineSettings.displayStyleName(sid);
            TextView chip = RamblerUiFactory.chipButton(
                    act, styleName, pal, selected, 10, pal.surface, 8, 8);
            chip.setContentDescription("Writing style: " + styleName + (selected ? ", selected" : ""));
            chip.setOnClickListener(v -> {
                HexOfflineSettings.writeStyle(act, sid);
                safHost.refreshUi();
            });
            styleRow.addView(chip, RamblerUiFactory.weight1(act, i == 0 ? 0 : 3, i == styles.length - 1 ? 0 : 3));
        }
        studioRoot.addView(styleRow, RamblerUiFactory.matchWrap(act, 0, 10));

        addBool(act, studioRoot, "Remove fillers & stutters",
                "Strips um/uh/\u0986\u09B9/\u0989\u09AE stutters (preserving Bengali reduplications like \u09A7\u09C0\u09B0\u09C7 \u09A7\u09C0\u09B0\u09C7).",
                hex.removeFillers, v -> {
                    HexOfflineSettings.writeBoolean(act, HexOfflineSettings.PREF_KEY_REMOVE_FILLERS, v);
                    safHost.refreshUi();
                });
        addBool(act, studioRoot, "Smart lists (1. / bullets)",
                "Formats explicit \"number one ... number two\" or Notes clauses automatically.",
                hex.smartLists, v -> {
                    HexOfflineSettings.writeBoolean(act, HexOfflineSettings.PREF_KEY_SMART_LISTS, v);
                    safHost.refreshUi();
                });
        addBool(act, studioRoot, "Spoken numbers & percentages",
                "Converts spoken numbers (twenty five -> 25 / \u09E8\u09EB on Bengali keyboard).",
                hex.spokenNumbers, v -> {
                    HexOfflineSettings.writeBoolean(act, HexOfflineSettings.PREF_KEY_SPOKEN_NUMBERS, v);
                    safHost.refreshUi();
                });
        addBool(act, studioRoot, "Spoken punctuation & edit commands",
                "Converts \u09A6\u09BE\u09DC\u09BF/period/comma/new line and runs voice commands (scratch that, \u09AC\u09BE\u09A4\u09BF\u09B2 \u0995\u09B0\u09CB).",
                hex.punctuationCommands, v -> {
                    HexOfflineSettings.writeBoolean(act, HexOfflineSettings.PREF_KEY_PUNCTUATION_COMMANDS, v);
                    HexOfflineSettings.writeBoolean(act, HexOfflineSettings.PREF_KEY_VOICE_EDIT_COMMANDS, v);
                    safHost.refreshUi();
                });
        LinearLayout sigRow = RamblerUiFactory.addSettingsRow(act, studioRoot, "Default signature suffix",
                hex.signature.isEmpty() ? "None configured (optional line appended after dictation)." : hex.signature,
                hex.signature.isEmpty() ? "Off" : "Set", true, () ->
                        RamblerUiFactory.showTextInputDialog(act, "Dictation signature",
                                "Optional signature line appended to Offline dictations.", hex.signature,
                                false, false, val -> {
                                    HexOfflineSettings.writeString(act, HexOfflineSettings.PREF_KEY_SIGNATURE, val);
                                    safHost.refreshUi();
                                }));
        applyTouchAndA11y(act, sigRow, "Default signature suffix");

        // 4. Humming Streaming & Header Display
        RamblerUiFactory.addSectionHeader(act, studioRoot, "Humming streaming & voice bar", pal);
        addBool(act, studioRoot, "Instant VAD pause streaming",
                "Stream partial words live during brief speech pauses (Humming 400ms segmentation).",
                hex.vadStreaming, v -> {
                    HexOfflineSettings.writeBoolean(act, HexOfflineSettings.PREF_KEY_VAD_STREAMING, v);
                    safHost.refreshUi();
                });
        addBool(act, studioRoot, "Show live partial text in header",
                "Display live spoken words and translate status inside the voice header while dictating.",
                !hex.voiceOnlyBar, showPartial -> {
                    HexOfflineSettings.writeBoolean(
                            act, HexOfflineSettings.PREF_KEY_VOICE_ONLY_BAR, !showPartial);
                    safHost.refreshUi();
                });
        addBool(act, studioRoot, "Dictation audio feedback sounds",
                "Play crisp start & commit tones when Offline dictation starts or inserts.",
                hex.soundsEnabled, v -> {
                    HexOfflineSettings.writeBoolean(act, HexOfflineSettings.PREF_KEY_SOUNDS_ENABLED, v);
                    safHost.refreshUi();
                });

        // 5. Universal Dictation Translation Mode
        RamblerUiFactory.addSectionHeader(act, studioRoot, "Universal dictation translation", pal);
        addBool(act, studioRoot, "Translation mode enabled",
                "Dictate in " + RamblerVoiceTranslateSettings.displayName(tCfg.sourceLang)
                        + " and output in " + RamblerVoiceTranslateSettings.displayName(tCfg.targetLang)
                        + " across Offline, Rambler+, and Standard modes.",
                tCfg.enabled, v -> {
                    RamblerVoiceTranslateSettings.writeEnabled(act, v);
                    RamblerVoiceTranslateRuntime.notifySettingsChanged();
                    safHost.refreshUi();
                });
        addBool(act, studioRoot, "Show Translate button under strip",
                "Exposes Voice Translate in toolbar catalog, Second Toolbar row, and strip pill.",
                tCfg.showButtonUnderStrip, v -> {
                    RamblerVoiceTranslateSettings.writeBoolean(
                            act, RamblerVoiceTranslateSettings.PREF_KEY_UNDER_STRIP_BUTTON, v);
                    RamblerToolbarAccessPoint.refreshRegisteredControllers(act);
                    RamblerVoiceTranslateRuntime.notifySettingsChanged();
                    safHost.refreshUi();
                });
        addBool(act, studioRoot, "Always show Translate pill under strip",
                "Keep the Translate pill visible under the toolbar even in Standard & Rambler+ modes.",
                tCfg.alwaysShowUnderStrip, v -> {
                    RamblerVoiceTranslateSettings.writeBoolean(
                            act, RamblerVoiceTranslateSettings.PREF_KEY_ALWAYS_SHOW_UNDER_STRIP, v);
                    RamblerVoiceTranslateRuntime.notifySettingsChanged();
                    safHost.refreshUi();
                });
        addBool(act, studioRoot, "Show 1-tap Undo original chip after translation",
                "Offers an Undo chip on the suggestion strip to revert translated text to raw dictation.",
                tCfg.showUndoOriginalChip, v -> {
                    RamblerVoiceTranslateSettings.writeBoolean(
                            act, RamblerVoiceTranslateSettings.PREF_KEY_UNDO_CHIP, v);
                    safHost.refreshUi();
                });

        // 6. .hexwords Custom Vocabulary & Replacements
        RamblerUiFactory.addSectionHeader(act, studioRoot, "Vocabulary & replacements (.hexwords)", pal);
        LinearLayout vocabRow = RamblerUiFactory.addSettingsRow(act, studioRoot, "Offline vocabulary & replacements",
                vocab.words.size() + " custom word(s) \u00B7 " + vocab.replacements.size() + " replacement rule(s)",
                "Manage", true, () -> showVocabDialog(act, vocab, safHost));
        applyTouchAndA11y(act, vocabRow, "Offline vocabulary and replacements");

        LinearLayout hexActions = RamblerUiFactory.rowCenter(act);
        TextView impBtn = RamblerUiFactory.chipButton(act, "Import .hexwords", pal, false, 10, pal.surface, 10, 10);
        impBtn.setContentDescription("Import .hexwords vocabulary file");
        impBtn.setOnClickListener(v -> safHost.launchImportHexWords());
        hexActions.addView(impBtn, RamblerUiFactory.weight1(act, 0, 4));

        TextView expBtn = RamblerUiFactory.chipButton(act, "Export .hexwords", pal, false, 10, pal.surface, 10, 10);
        expBtn.setContentDescription("Export .hexwords vocabulary file");
        expBtn.setOnClickListener(v -> safHost.launchExportHexWords());
        hexActions.addView(expBtn, RamblerUiFactory.weight1(act, 4, 4));

        boolean canUndo = HexVocabularyStore.canUndoLastImport(act);
        TextView undoBtn = RamblerUiFactory.chipButton(act, "Undo import", pal, canUndo, 10, pal.surface, 10, 10);
        undoBtn.setContentDescription("Undo last .hexwords import");
        undoBtn.setAlpha(canUndo ? 1f : 0.45f);
        undoBtn.setEnabled(canUndo);
        undoBtn.setOnClickListener(v -> {
            if (HexVocabularyStore.undoLastImport(act)) {
                Toast.makeText(act, "Reverted last .hexwords import.", Toast.LENGTH_SHORT).show();
                safHost.refreshUi();
            }
        });
        hexActions.addView(undoBtn, RamblerUiFactory.weight1(act, 4, 0));
        studioRoot.addView(hexActions, RamblerUiFactory.matchWrap(act, 0, 10));

        // 7. 2-Strike Learned Fixes
        addBool(act, studioRoot, "Learn from my fixes (2-strike rule)",
                "Learns spelling corrections after two matching edits offline (never in passwords/incognito).",
                hex.learnFromFixes, v -> {
                    HexOfflineSettings.writeBoolean(act, HexOfflineSettings.PREF_KEY_LEARN_FROM_FIXES, v);
                    safHost.refreshUi();
                });
        LinearLayout fixesRow = RamblerUiFactory.addSettingsRow(act, studioRoot, "Offline learned fixes",
                fixes.size() + " tracked correction rule(s)", "Inspect", !fixes.isEmpty(),
                fixes.isEmpty() ? null : () -> showLearnedFixesDialog(act, fixes, safHost));
        applyTouchAndA11y(act, fixesRow, "Offline learned fixes");

        // 8. Live Diagnostics Card
        RamblerUiFactory.addSectionHeader(act, studioRoot, "Session diagnostics & latency", pal);
        String diagBody = diag.hasData()
                ? String.format(Locale.US,
                "Engine: %s\nCapture: %d ms \u00B7 ASR: %d ms \u00B7 Hex post: %d ms \u00B7 RTF: %.2fx\nOutput: %s",
                diag.engineUsed, diag.captureMs, diag.asrMs, diag.postMs, diag.rtf, diag.preview)
                : "No Offline dictation session recorded yet.";
        RamblerUiFactory.addSettingsRow(act, studioRoot, "Last Offline session telemetry",
                diagBody, diag.hasData() ? String.format(Locale.US, "%.2fx RTF", diag.rtf) : "Idle", false, null);

        if (!RamblerEnhancementsSettings.isOfflineVoicePubliclyAvailable()
                && RamblerEnhancementsSettings.isOfflineVoiceDevUnlocked(act)) {
            LinearLayout lockRow = RamblerUiFactory.addSettingsRow(
                    act,
                    studioRoot,
                    "Lock Offline Voice preview",
                    "Re-locks Offline Voice as Coming soon and restores Rambler+ voice typing.",
                    "Developer Preview",
                    true,
                    () -> {
                        RamblerEnhancementsSettings.writeOfflineVoiceDevUnlocked(act, false);
                        RamblerOfflineVoiceSelectorRuntime.refreshVoiceMicIcon();
                        Toast.makeText(act, "Offline Voice preview locked", Toast.LENGTH_SHORT).show();
                        safHost.refreshUi();
                    });
            applyTouchAndA11y(act, lockRow, "Lock Offline Voice preview");
        }
    }

    private static void buildReadinessCard(
            RamblerEnhancementsActivity act,
            LinearLayout container,
            RamblerWaveformDialogs.Palette pal,
            List<RamblerDirectAsrModelManager.ModelPackDescriptor> visibleAsrPacks) {
        RamblerUiFactory.addSectionHeader(act, container, "Offline readiness", pal);
        LinearLayout card = RamblerUiFactory.card(act, 16, 13, false);
        card.setTag(TAG_READINESS_CARD);

        // 1) Microphone permission
        boolean micGranted = RamblerEnhancementsActivity.hasRecordAudioPermission(act);
        LinearLayout micRow = RamblerUiFactory.rowCenter(act);
        int minTouch = RamblerUiFactory.dp(act, 48);
        micRow.setMinimumHeight(minTouch);
        LinearLayout micText = RamblerUiFactory.col(act);
        micText.addView(RamblerUiFactory.text(act, "Microphone permission", 14.5f, pal.primary, true));
        micText.addView(RamblerUiFactory.text(
                act,
                micGranted ? "Granted for offline voice capture." : "Required before starting offline dictation.",
                12.5f, pal.secondary, false), RamblerUiFactory.matchWrap(act, 2, 0));
        micRow.addView(micText, RamblerUiFactory.weight1(act, 0, 10));

        TextView micAction = RamblerUiFactory.chipButton(
                act, micGranted ? "Granted" : "Grant", pal, micGranted, 99, pal.surface, 14, 6);
        micAction.setContentDescription(micGranted
                ? "Microphone permission granted"
                : "Grant microphone permission");
        micAction.setEnabled(!micGranted);
        micAction.setClickable(!micGranted);
        micAction.setFocusable(!micGranted);
        if (!micGranted) {
            View.OnClickListener grantClick = v -> act.requestMicrophonePermissionFromStudio();
            micAction.setOnClickListener(grantClick);
            micRow.setClickable(true);
            micRow.setFocusable(true);
            micRow.setContentDescription("Microphone permission not granted. Tap to grant.");
            micRow.setOnClickListener(grantClick);
        } else {
            micRow.setContentDescription("Microphone permission granted.");
        }
        micRow.addView(micAction);
        card.addView(micRow, RamblerUiFactory.matchWrap(act, 0, 10));

        // 2) Native runtime ready (human-readable diagnostic only; never raw JSON dialog)
        boolean nativeOk = RamblerDirectAsrModelManager.hasNativeRuntimeSupport(act);
        boolean abiOk = RamblerOfflineNativeLoader.hasArm64AbiSupport();
        String nativeErr = RamblerOfflineNativeLoader.getLastError();
        String nativeSummary;
        if (nativeOk) {
            nativeSummary = "ONNX Runtime & Sherpa-ONNX (arm64-v8a) ready.";
        } else if (!abiOk) {
            nativeSummary = "Unsupported CPU ABI (arm64-v8a required for offline ASR).";
        } else if (nativeErr != null && !nativeErr.trim().isEmpty()) {
            nativeSummary = "Runtime diagnostic: " + nativeErr.trim();
        } else {
            nativeSummary = "Offline native runtime assets unavailable in this build.";
        }
        LinearLayout nativeRow = RamblerUiFactory.rowCenter(act);
        LinearLayout nativeText = RamblerUiFactory.col(act);
        nativeText.addView(RamblerUiFactory.text(act, "Native runtime ready", 14.5f, pal.primary, true));
        nativeText.addView(RamblerUiFactory.text(act, nativeSummary, 12.5f, pal.secondary, false),
                RamblerUiFactory.matchWrap(act, 2, 0));
        nativeRow.addView(nativeText, RamblerUiFactory.weight1(act, 0, 10));
        TextView nativeBadge = RamblerUiFactory.text(
                act, nativeOk ? "Yes" : "Unavailable", 13f, nativeOk ? pal.accent : pal.secondary, true);
        nativeRow.addView(nativeBadge);
        card.addView(nativeRow, RamblerUiFactory.matchWrap(act, 0, 10));

        // 3) Active ASR packs count
        int installedAsrCount = 0;
        for (RamblerDirectAsrModelManager.ModelPackDescriptor pack : visibleAsrPacks) {
            if (RamblerDirectAsrModelManager.isPackInstalled(act, pack)) {
                installedAsrCount++;
            }
        }
        boolean vadInstalled = RamblerDirectAsrModelManager.isPackInstalled(
                act, RamblerOfflineModelCatalog.PACK_SILERO_VAD);
        String asrSummary = installedAsrCount > 0
                ? installedAsrCount + " of " + visibleAsrPacks.size() + " ASR pack(s) ready"
                + (vadInstalled ? " \u00B7 Silero VAD ready." : " \u00B7 Silero VAD auto-managed.")
                : "No ASR pack installed yet. Download Shobdo Ear FC22 or Whisper Tiny below.";
        LinearLayout asrRow = RamblerUiFactory.rowCenter(act);
        LinearLayout asrText = RamblerUiFactory.col(act);
        asrText.addView(RamblerUiFactory.text(act, "Active ASR packs", 14.5f, pal.primary, true));
        asrText.addView(RamblerUiFactory.text(act, asrSummary, 12.5f, pal.secondary, false),
                RamblerUiFactory.matchWrap(act, 2, 0));
        asrRow.addView(asrText, RamblerUiFactory.weight1(act, 0, 10));
        String asrBadgeText = installedAsrCount > 0 ? ("Installed (" + installedAsrCount + ")") : "Download below";
        TextView asrBadge = RamblerUiFactory.text(
                act, asrBadgeText, 13f, installedAsrCount > 0 ? pal.accent : pal.secondary, true);
        asrRow.addView(asrBadge);
        card.addView(asrRow, RamblerUiFactory.matchWrap());

        container.addView(card, RamblerUiFactory.matchWrap(act, 0, 10));
    }

    private static ProgressViews buildProgressCard(
            RamblerEnhancementsActivity act,
            LinearLayout container,
            RamblerWaveformDialogs.Palette pal,
            SafHost safHost) {
        LinearLayout card = RamblerUiFactory.card(act, 16, 12, false);
        card.setTag(TAG_PROGRESS_CARD);
        card.setVisibility(View.GONE);

        LinearLayout header = RamblerUiFactory.rowCenter(act);
        LinearLayout textCol = RamblerUiFactory.col(act);
        TextView titleView = RamblerUiFactory.text(act, "Downloading model...", 14f, pal.primary, true);
        TextView statusView = RamblerUiFactory.text(act, "", 12.5f, pal.secondary, false);
        textCol.addView(titleView);
        textCol.addView(statusView, RamblerUiFactory.matchWrap(act, 2, 0));
        header.addView(textCol, RamblerUiFactory.weight1(act, 0, 10));

        TextView cancelBtn = RamblerUiFactory.chipButton(
                act, "Cancel", pal, false, 99, pal.surface, 14, 6);
        cancelBtn.setContentDescription("Cancel active model download");
        cancelBtn.setOnClickListener(v -> {
            RamblerDirectAsrModelManager.cancelDownload();
            safHost.refreshUi();
        });
        header.addView(cancelBtn);
        card.addView(header, RamblerUiFactory.matchWrap(act, 0, 8));

        ProgressBar bar = new ProgressBar(act, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        bar.setProgress(0);
        bar.setContentDescription("Model pack download progress");
        card.addView(bar, RamblerUiFactory.matchWrap());

        container.addView(card, RamblerUiFactory.matchWrap(act, 0, 10));
        return new ProgressViews(card, titleView, statusView, bar, cancelBtn);
    }

    private static void addPackCatalogRow(
            RamblerEnhancementsActivity act,
            LinearLayout container,
            Context appCtx,
            SafHost safHost,
            RamblerDirectAsrModelManager.ModelPackDescriptor pack,
            long deviceRamMb) {
        boolean installed = RamblerDirectAsrModelManager.isPackInstalled(act, pack);
        boolean fitsRam = RamblerOfflineModelCatalog.fitsDeviceRam(pack, deviceRamMb);
        String sizeStr = String.format(Locale.US, "%.1f MB", pack.sizeBytes / (1024.0 * 1024.0));
        String ramNote = pack.minRamMb > 0 ? (" \u00B7 Min " + (pack.minRamMb / 1000.0) + " GB RAM") : "";
        String summary = pack.description + " (" + sizeStr + ramNote + ")"
                + (fitsRam ? "" : " [Low RAM warning]");
        String badge = installed ? "Installed" : "Get";
        LinearLayout row = RamblerUiFactory.addSettingsRow(act, container, pack.displayName, summary, badge, true, () -> {
            if (installed) {
                RamblerEnhancementsActivity.showTrackedDialog(act,
                        new AlertDialog.Builder(act)
                                .setTitle("Remove offline pack?")
                                .setMessage("Delete " + pack.displayName + " from local storage?")
                                .setPositiveButton("Delete", (d, w) -> {
                                    RamblerDirectAsrModelManager.deletePack(appCtx, pack.id);
                                    RamblerOfflineVoiceBackendClient.getInstance().unloadIdleIfBound();
                                    Toast.makeText(act, "Deleted " + pack.displayName, Toast.LENGTH_SHORT).show();
                                    safHost.refreshUi();
                                })
                                .setNegativeButton("Keep", null));
            } else {
                RamblerDirectAsrModelManager.downloadPackAsync(
                        appCtx, pack, new StudioDownloadCallback(appCtx, safHost, act));
                Toast.makeText(act, "Downloading " + pack.displayName + "...", Toast.LENGTH_SHORT).show();
            }
        });
        applyTouchAndA11y(act, row, pack.displayName + ", " + (installed ? "installed, tap to manage" : "tap to download"));
    }

    private static void addBool(
            Context act, LinearLayout container, String title, String summary, boolean checked,
            java.util.function.Consumer<Boolean> onToggle) {
        LinearLayout row = RamblerUiFactory.addToggleRow(act, container, title, null, summary, checked, onToggle);
        applyTouchAndA11y(act, row, title + ". " + summary);
    }

    private static void applyTouchAndA11y(Context ctx, View view, String contentDesc) {
        if (view == null) return;
        view.setMinimumHeight(RamblerUiFactory.dp(ctx, 48));
        if (contentDesc != null && !contentDesc.isEmpty()) {
            view.setContentDescription(contentDesc);
        }
    }

    private static void attachProgressController(
            LinearLayout container,
            LinearLayout studioRoot,
            StudioProgressController controller) {
        ATTACHED_PROGRESS_CONTROLLERS.put(container, controller);
        container.addOnAttachStateChangeListener(controller);
        studioRoot.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                controller.register();
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                controller.unregister();
            }
        });
        if (container.isAttachedToWindow()) {
            controller.register();
        }
    }

    private static void detachProgressController(LinearLayout container) {
        if (container == null) return;
        StudioProgressController prev = ATTACHED_PROGRESS_CONTROLLERS.remove(container);
        if (prev != null) {
            container.removeOnAttachStateChangeListener(prev);
            prev.unregister();
        }
    }

    private static void showEnginePicker(RamblerEnhancementsActivity act, SafHost host) {
        String[] ids = {
                HexOfflineSettings.ENGINE_AUTO,
                HexOfflineSettings.ENGINE_SHOBDO_BANGLA,
                HexOfflineSettings.ENGINE_WHISPER_TINY
        };
        String[] labels = new String[ids.length];
        for (int i = 0; i < ids.length; i++) labels[i] = HexOfflineSettings.displayEngineName(ids[i]);
        RamblerEnhancementsActivity.showTrackedDialog(act,
                new AlertDialog.Builder(act)
                        .setTitle("Preferred offline ASR engine")
                        .setItems(labels, (d, which) -> {
                            HexOfflineSettings.writeEngine(act, ids[which]);
                            host.refreshUi();
                        })
                        .setNegativeButton("Cancel", null));
    }

    private static void showVocabDialog(
            RamblerEnhancementsActivity act, HexVocabularyStore.VocabSnapshot vocab, SafHost host) {
        String[] items = {"+ Add custom word", "+ Add word replacement (from -> to)"};
        RamblerEnhancementsActivity.showTrackedDialog(act,
                new AlertDialog.Builder(act)
                        .setTitle("Hex vocabulary (" + vocab.words.size() + " words, "
                                + vocab.replacements.size() + " replacements)")
                        .setItems(items, (d, which) -> {
                            if (which == 0) {
                                RamblerUiFactory.showTextInputDialog(act, "Add custom word",
                                        "Proper noun or jargon preserved during Hex cleanup.", "",
                                        true, false, word -> {
                                            if (HexVocabularyStore.addWord(act, word)) {
                                                Toast.makeText(act, "Added word.", Toast.LENGTH_SHORT).show();
                                                host.refreshUi();
                                            }
                                        });
                            } else {
                                RamblerUiFactory.showTextInputDialog(act, "Add replacement (from -> to)",
                                        "Format: heard -> output (e.g. rambler bangla -> Rambler Bangla)", "",
                                        true, false, raw -> {
                                            String[] parts = raw.split("->", 2);
                                            if (parts.length == 2 && HexVocabularyStore.upsertReplacement(
                                                    act, parts[0], parts[1])) {
                                                Toast.makeText(act, "Saved replacement rule.", Toast.LENGTH_SHORT).show();
                                                host.refreshUi();
                                            } else {
                                                Toast.makeText(act, "Use format: from -> to", Toast.LENGTH_SHORT).show();
                                            }
                                        });
                            }
                        })
                        .setNegativeButton("Close", null));
    }

    private static void showLearnedFixesDialog(
            RamblerEnhancementsActivity act, List<HexLearnedFixesStore.FixRule> fixes, SafHost host) {
        String[] labels = new String[fixes.size()];
        for (int i = 0; i < fixes.size(); i++) {
            HexLearnedFixesStore.FixRule r = fixes.get(i);
            String st = r.contradictions > 0 ? "Blocked" : (r.promoted ? (r.enabled ? "Active" : "Paused") : "Pending");
            labels[i] = r.heard + " \u2192 " + r.meant + " [" + st + " \u00D7" + r.count + "]";
        }
        RamblerEnhancementsActivity.showTrackedDialog(act,
                new AlertDialog.Builder(act)
                        .setTitle("Offline learned fixes (" + fixes.size() + ")")
                        .setItems(labels, (d, which) -> {
                            HexLearnedFixesStore.FixRule chosen = fixes.get(which);
                            HexLearnedFixesStore.setRuleEnabled(act, chosen.id, !chosen.enabled);
                            host.refreshUi();
                        })
                        .setNeutralButton("Clear all", (d, w) -> {
                            HexLearnedFixesStore.clearAll(act);
                            host.refreshUi();
                        })
                        .setNegativeButton("Close", null));
    }

    private static final class ProgressViews {
        final LinearLayout card;
        final TextView titleView;
        final TextView statusView;
        final ProgressBar progressBar;
        final TextView cancelBtn;

        ProgressViews(
                LinearLayout card,
                TextView titleView,
                TextView statusView,
                ProgressBar progressBar,
                TextView cancelBtn) {
            this.card = card;
            this.titleView = titleView;
            this.statusView = statusView;
            this.progressBar = progressBar;
            this.cancelBtn = cancelBtn;
        }
    }

    private static final class StudioProgressController
            implements View.OnAttachStateChangeListener, RamblerDirectAsrModelManager.ProgressListener {
        private final WeakReference<RamblerEnhancementsActivity> actRef;
        private final SafHost safHost;
        private final ProgressViews views;
        private boolean registered;
        private boolean sawInProgress;

        StudioProgressController(
                RamblerEnhancementsActivity act,
                SafHost safHost,
                ProgressViews views) {
            this.actRef = new WeakReference<>(act);
            this.safHost = safHost;
            this.views = views;
        }

        void register() {
            if (!registered) {
                registered = true;
                RamblerDirectAsrModelManager.addProgressListener(this);
                bindSnapshot(RamblerDirectAsrModelManager.getProgressSnapshot());
            }
        }

        void unregister() {
            if (registered) {
                registered = false;
                RamblerDirectAsrModelManager.removeProgressListener(this);
            }
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            register();
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            unregister();
        }

        @Override
        public void onSnapshotChanged(RamblerDirectAsrModelManager.DownloadProgressSnapshot snapshot) {
            MAIN_HANDLER.post(() -> bindSnapshot(snapshot));
        }

        void bindSnapshot(RamblerDirectAsrModelManager.DownloadProgressSnapshot snap) {
            RamblerEnhancementsActivity act = actRef.get();
            if (!RamblerUiFactory.isUsable(act)) return;
            if (snap == null || !snap.inProgress) {
                views.card.setVisibility(View.GONE);
                if (sawInProgress && snap != null
                        && (snap.completed || (snap.errorMessage != null && !snap.errorMessage.isEmpty()))) {
                    sawInProgress = false;
                    safHost.refreshUi();
                }
                return;
            }
            sawInProgress = true;
            views.card.setVisibility(View.VISIBLE);
            RamblerDirectAsrModelManager.ModelPackDescriptor pack =
                    RamblerDirectAsrModelManager.findPackById(snap.packId);
            String label = pack != null ? pack.displayName : snap.packId;
            views.titleView.setText((snap.verifying ? "Preparing " : "Downloading ") + label);
            views.statusView.setText(snap.statusMessage);
            boolean indeterminate = snap.verifying && snap.percent <= 0;
            views.progressBar.setIndeterminate(indeterminate);
            if (!indeterminate) {
                views.progressBar.setProgress(snap.percent);
            }
        }
    }

    private static final class StudioDownloadCallback implements RamblerDirectAsrModelManager.DownloadCallback {
        private final Context appCtx;
        private final SafHost safHost;
        private final WeakReference<RamblerEnhancementsActivity> actRef;

        StudioDownloadCallback(Context appCtx, SafHost safHost, RamblerEnhancementsActivity act) {
            this.appCtx = appCtx;
            this.safHost = safHost;
            this.actRef = new WeakReference<>(act);
        }

        @Override
        public void onProgress(RamblerDirectAsrModelManager.DownloadProgressSnapshot snapshot) {
            // Live UI updates flow through ProgressListener attached to the view lifecycle.
        }

        @Override
        public void onCompleted(
                RamblerDirectAsrModelManager.ModelPackDescriptor pack,
                File packDir,
                String verifiedSha256) {
            if (appCtx != null && pack != null) {
                HexOfflineSettings.DiagnosticsSnapshot diag = HexOfflineSettings.readDiagnostics(appCtx);
                if (!diag.hasData()) {
                    HexOfflineSettings.writeString(appCtx, HexOfflineSettings.PREF_KEY_ENGINE,
                            HexOfflineSettings.ENGINE_AUTO);
                }
            }
            RamblerEnhancementsActivity act = actRef.get();
            if (RamblerUiFactory.isUsable(act)) {
                act.runOnUiThread(() -> {
                    if (!RamblerUiFactory.isUsable(act)) return;
                    Toast.makeText(act, "Installed " + (pack != null ? pack.displayName : "pack"),
                            Toast.LENGTH_SHORT).show();
                    safHost.refreshUi();
                });
            }
        }

        @Override
        public void onError(String packId, String message) {
            RamblerEnhancementsActivity act = actRef.get();
            if (RamblerUiFactory.isUsable(act)) {
                act.runOnUiThread(() -> {
                    if (!RamblerUiFactory.isUsable(act)) return;
                    Toast.makeText(act, "Download failed: " + message, Toast.LENGTH_LONG).show();
                    safHost.refreshUi();
                });
            }
        }
    }
}
