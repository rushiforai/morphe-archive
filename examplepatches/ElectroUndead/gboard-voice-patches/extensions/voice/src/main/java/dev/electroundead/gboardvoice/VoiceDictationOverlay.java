package dev.electroundead.gboardvoice;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.WindowInsets;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

public final class VoiceDictationOverlay {
    private static final String TAG_MODAL = "gigaam_dictation_modal";
    private static final String TAG_TITLE = "gigaam_dictation_title";
    private static final String TAG_STATUS = "gigaam_dictation_status";
    private static final String TAG_TIMER = "gigaam_dictation_timer";
    private static final String TAG_PREVIEW = "gigaam_dictation_preview";
    private static final String TAG_PREVIEW_SCROLL = "gigaam_dictation_preview_scroll";
    private static final String TAG_LEVEL = "gigaam_dictation_level";
    private static final String TAG_WAVEFORM = "gigaam_dictation_waveform";
    private static final String TAG_PAUSE_BOX = "gigaam_dictation_pause_box";
    private static final String TAG_PAUSE_ICON = "gigaam_dictation_pause_icon";
    private static final String TAG_COPY_BTN = "gigaam_dictation_copy_btn";
    private static final String TAG_PTT_HINT = "gigaam_dictation_ptt_hint";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final int COLOR_REC_RED = 0xFFEF4444;
    private static final int COLOR_DONE_BLUE = 0xFF2563EB;

    private VoiceDictationOverlay() {}

    public static void show(InputMethodService ims) {
        show(ims, false, true, false, false);
    }

    public static void show(InputMethodService ims, boolean streamMode, boolean localStreamSupported) {
        show(ims, streamMode, localStreamSupported, false, false);
    }

    public static void show(InputMethodService ims, boolean streamMode, boolean localStreamSupported, boolean pushToTalk) {
        show(ims, streamMode, localStreamSupported, localStreamSupported && VoiceSettings.isDirectEditorInsert(ims), pushToTalk);
    }

    public static void show(
            InputMethodService ims,
            boolean streamMode,
            boolean localStreamSupported,
            boolean directEditorInsert,
            boolean pushToTalk) {
        if (ims == null) return;
        MAIN.post(() -> {
            try {
                Dialog window = ims.getWindow();
                if (window == null || window.getWindow() == null) return;
                View decorView = window.getWindow().getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                ViewGroup decor = (ViewGroup) decorView;
                View existing = decor.findViewWithTag(TAG_MODAL);
                if (existing != null && existing.getParent() instanceof ViewGroup) {
                    ((ViewGroup) existing.getParent()).removeView(existing);
                }
                FrameLayout host = findBestFrameHost(decor);
                if (host == null) return;

                if (pushToTalk) {
                    showCompactPushToTalk(ims, host, streamMode && localStreamSupported);
                    return;
                }

                String provider = VoiceSettings.getProvider(ims);
                String engineName = formatProviderShort(ims, provider);
                boolean dark = isDark(ims);
                int bgCol = dark ? 0xF716181F : 0xF7F4F6FA;
                int cardCol = dark ? 0xFF232631 : 0xFFFFFFFF;
                int strokeCol = dark ? 0xFF313545 : 0xFFD6DCE6;
                int fgCol = dark ? 0xFFF8FAFC : 0xFF111827;
                int subCol = dark ? 0xFF9CA3AF : 0xFF4B5563;
                int previewBgCol = dark ? 0xFF1D202A : 0xFFEBF0F7;

                FrameLayout modal = new FrameLayout(ims);
                modal.setTag(TAG_MODAL);
                modal.setClickable(false);
                modal.setFocusable(false);
                modal.setElevation(dp(ims, 24));

                LinearLayout root = new LinearLayout(ims);
                root.setOrientation(LinearLayout.VERTICAL);
                root.setClickable(true);
                root.setFocusable(false);
                final int basePadH = dp(ims, 14);
                final int basePadTop = dp(ims, 10);
                final int basePadBottom = dp(ims, 10);
                int bottomInset = resolveBottomNavInset(ims, decor, host);
                root.setPadding(basePadH, basePadTop, basePadH, basePadBottom + bottomInset);

                GradientDrawable rootBg = new GradientDrawable();
                rootBg.setColor(bgCol);
                float r = dp(ims, 18);
                rootBg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
                rootBg.setStroke(dp(ims, 1), strokeCol);
                root.setBackground(rootBg);
                root.setElevation(dp(ims, 12));

                // 1. Top bar: engine pill | mode pill | insert target pill | spacer | timer | close
                LinearLayout topBar = new LinearLayout(ims);
                topBar.setOrientation(LinearLayout.HORIZONTAL);
                topBar.setGravity(Gravity.CENTER_VERTICAL);

                HorizontalScrollView switcherScroll = new HorizontalScrollView(ims);
                switcherScroll.setHorizontalScrollBarEnabled(false);
                switcherScroll.setVisibility(View.GONE);
                LinearLayout switcherRow = new LinearLayout(ims);
                switcherRow.setOrientation(LinearLayout.HORIZONTAL);
                switcherRow.setGravity(Gravity.CENTER_VERTICAL);
                switcherRow.setPadding(0, dp(ims, 6), 0, dp(ims, 2));

                java.util.List<String[]> quickProviders = new java.util.ArrayList<>();
                if (VoiceFeatures.hasGigaAmEngine(ims)) {
                    quickProviders.add(new String[]{VoiceSettings.PROVIDER_GIGAAM_DEV, "GigaAM"});
                }
                if (VoiceFeatures.hasTinyAsrEngine(ims)) {
                    quickProviders.add(new String[]{VoiceSettings.PROVIDER_TINYASR, "TinyASR"});
                }
                quickProviders.add(new String[]{VoiceSettings.PROVIDER_ELEVENLABS, "ElevenLabs"});
                quickProviders.add(new String[]{VoiceSettings.PROVIDER_DEEPGRAM, "Deepgram"});
                quickProviders.add(new String[]{VoiceSettings.PROVIDER_GROQ, "Groq"});
                for (int i = 0; i < quickProviders.size(); i++) {
                    final String pid = quickProviders.get(i)[0];
                    boolean active = pid.equals(provider);
                    TextView chip = new TextView(ims);
                    chip.setText(quickProviders.get(i)[1]);
                    chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                    chip.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                    chip.setTextColor(active ? Color.WHITE : fgCol);
                    chip.setPadding(dp(ims, 10), dp(ims, 5), dp(ims, 10), dp(ims, 5));
                    chip.setClickable(true);
                    chip.setFocusable(false);
                    chip.setBackground(pill(ims, active ? COLOR_REC_RED : cardCol,
                            active ? COLOR_REC_RED : strokeCol, 12));
                    chip.setOnClickListener(v -> {
                        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        switcherScroll.setVisibility(View.GONE);
                        VoiceRuntime.switchProviderFromOverlay(pid);
                    });
                    LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    clp.rightMargin = dp(ims, 6);
                    switcherRow.addView(chip, clp);
                }

                TextView gearChip = new TextView(ims);
                gearChip.setText("\u2699 Настройки");
                gearChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                gearChip.setTextColor(subCol);
                gearChip.setPadding(dp(ims, 9), dp(ims, 5), dp(ims, 9), dp(ims, 5));
                gearChip.setClickable(true);
                gearChip.setFocusable(false);
                gearChip.setBackground(pill(ims, cardCol, strokeCol, 12));
                gearChip.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    VoiceRuntime.openSettingsFromOverlay();
                });
                switcherRow.addView(gearChip, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                switcherScroll.addView(switcherRow, new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT));

                TextView enginePill = new TextView(ims);
                enginePill.setTag(TAG_TITLE);
                enginePill.setText(engineName + " \u25be");
                enginePill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                enginePill.setTextColor(fgCol);
                enginePill.setTypeface(Typeface.DEFAULT_BOLD);
                enginePill.setSingleLine(true);
                enginePill.setEllipsize(TextUtils.TruncateAt.END);
                enginePill.setPadding(dp(ims, 10), dp(ims, 5), dp(ims, 10), dp(ims, 5));
                enginePill.setBackground(pill(ims, cardCol, strokeCol, 12));
                enginePill.setClickable(true);
                enginePill.setFocusable(false);
                enginePill.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    if (switcherScroll.getVisibility() == View.VISIBLE) {
                        switcherScroll.setVisibility(View.GONE);
                        enginePill.setText(engineName + " \u25be");
                    } else {
                        switcherScroll.setVisibility(View.VISIBLE);
                        enginePill.setText(engineName + " \u25b4");
                    }
                });
                enginePill.setOnLongClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    VoiceRuntime.openSettingsFromOverlay();
                    return true;
                });
                LinearLayout.LayoutParams epLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                epLp.rightMargin = dp(ims, 6);
                topBar.addView(enginePill, epLp);

                boolean isOffline = VoiceSettings.PROVIDER_GIGAAM_DEV.equals(provider)
                        || VoiceSettings.PROVIDER_TINYASR.equals(provider);
                TextView modePill = new TextView(ims);
                modePill.setText(isOffline
                        ? (streamMode ? "Стрим" : "По кнопке")
                        : "Облако");
                modePill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                modePill.setTextColor(localStreamSupported ? COLOR_DONE_BLUE : subCol);
                modePill.setTypeface(Typeface.DEFAULT_BOLD);
                modePill.setSingleLine(true);
                modePill.setPadding(dp(ims, 8), dp(ims, 5), dp(ims, 8), dp(ims, 5));
                modePill.setBackground(pill(ims, cardCol,
                        localStreamSupported ? COLOR_DONE_BLUE : strokeCol, 12));
                if (isOffline) {
                    modePill.setClickable(true);
                    modePill.setFocusable(false);
                    modePill.setOnClickListener(v -> {
                        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        VoiceRuntime.toggleDictationModeFromOverlay();
                    });
                }
                LinearLayout.LayoutParams mpLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                mpLp.rightMargin = dp(ims, 6);
                topBar.addView(modePill, mpLp);

                // Show "→ В поле / → В окно" ONLY during live streaming, where it actually
                // chooses whether words type straight into the editor or into the preview box.
                if (localStreamSupported) {
                    TextView targetPill = new TextView(ims);
                    targetPill.setText(directEditorInsert ? "→ В поле" : "→ В окно");
                    targetPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                    targetPill.setTextColor(directEditorInsert ? COLOR_DONE_BLUE : subCol);
                    targetPill.setTypeface(Typeface.DEFAULT_BOLD);
                    targetPill.setSingleLine(true);
                    targetPill.setPadding(dp(ims, 8), dp(ims, 5), dp(ims, 8), dp(ims, 5));
                    targetPill.setBackground(pill(ims, cardCol,
                            directEditorInsert ? COLOR_DONE_BLUE : strokeCol, 12));
                    targetPill.setClickable(true);
                    targetPill.setFocusable(false);
                    targetPill.setOnClickListener(v -> {
                        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        VoiceRuntime.toggleInsertTargetFromOverlay();
                    });
                    topBar.addView(targetPill, new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                }

                View spacer = new View(ims);
                topBar.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

                TextView timerTv = new TextView(ims);
                timerTv.setTag(TAG_TIMER);
                timerTv.setText("00:00");
                timerTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                timerTv.setTextColor(COLOR_REC_RED);
                timerTv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
                timerTv.setPadding(dp(ims, 6), 0, dp(ims, 4), 0);
                topBar.addView(timerTv, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                TextView closeTv = new TextView(ims);
                closeTv.setText("\u00d7");
                closeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
                closeTv.setTextColor(subCol);
                closeTv.setGravity(Gravity.CENTER);
                closeTv.setClickable(true);
                closeTv.setFocusable(false);
                closeTv.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    VoiceRuntime.cancelDictationFromOverlay();
                });
                topBar.addView(closeTv, new LinearLayout.LayoutParams(dp(ims, 32), dp(ims, 32)));

                root.addView(topBar, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                root.addView(switcherScroll, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                // 2. Center: status / live modal preview + waveform + pause circle
                LinearLayout center = new LinearLayout(ims);
                center.setOrientation(LinearLayout.VERTICAL);
                center.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams centerLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                centerLp.topMargin = dp(ims, 6);
                centerLp.bottomMargin = dp(ims, 8);

                boolean showModalPreviewBox = !directEditorInsert;
                if (showModalPreviewBox) {
                    ScrollView previewScroll = new ScrollView(ims);
                    previewScroll.setTag(TAG_PREVIEW_SCROLL);
                    previewScroll.setFillViewport(false);
                    previewScroll.setVerticalScrollBarEnabled(true);
                    GradientDrawable previewBg = new GradientDrawable();
                    previewBg.setColor(previewBgCol);
                    previewBg.setCornerRadius(dp(ims, 12));
                    previewScroll.setBackground(previewBg);
                    if (!localStreamSupported) {
                        previewScroll.setVisibility(View.GONE);
                    }

                    TextView preview = new TextView(ims);
                    preview.setTag(TAG_PREVIEW);
                    preview.setText("");
                    preview.setHint(localStreamSupported
                            ? "Говорите… текст появится здесь"
                            : "Текст появится после «Паузы» или «Готово»");
                    preview.setHintTextColor(subCol);
                    preview.setTextColor(fgCol);
                    preview.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                    preview.setGravity(Gravity.START | Gravity.TOP);
                    preview.setPadding(dp(ims, 10), dp(ims, 6), dp(ims, 10), dp(ims, 6));
                    previewScroll.addView(preview, new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));
                    LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, dp(ims, 52));
                    previewLp.bottomMargin = dp(ims, 6);
                    center.addView(previewScroll, previewLp);
                }

                TextView statusTv = new TextView(ims);
                statusTv.setTag(TAG_STATUS);
                statusTv.setText(showModalPreviewBox ? "Слушаю…" : "Говорите…");
                statusTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, showModalPreviewBox ? 12 : 14);
                statusTv.setTextColor(showModalPreviewBox ? subCol : fgCol);
                statusTv.setGravity(Gravity.CENTER);
                statusTv.setSingleLine(true);
                statusTv.setEllipsize(TextUtils.TruncateAt.START);
                statusTv.setPadding(dp(ims, 8), 0, dp(ims, 8), 0);
                LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(ims, showModalPreviewBox ? 20 : 24));
                stLp.bottomMargin = dp(ims, 8);
                center.addView(statusTv, stLp);

                LinearLayout waveRow = new LinearLayout(ims);
                waveRow.setOrientation(LinearLayout.HORIZONTAL);
                waveRow.setGravity(Gravity.CENTER);

                WaveformView waveformView = new WaveformView(ims, dark);
                waveformView.setTag(TAG_WAVEFORM);
                LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(dp(ims, 128), dp(ims, 38));
                wlp.rightMargin = dp(ims, 14);
                waveRow.addView(waveformView, wlp);

                FrameLayout pauseBtnBox = new FrameLayout(ims);
                pauseBtnBox.setTag(TAG_PAUSE_BOX);
                GradientDrawable pauseBg = new GradientDrawable();
                pauseBg.setShape(GradientDrawable.OVAL);
                pauseBg.setColor(COLOR_REC_RED);
                pauseBtnBox.setBackground(pauseBg);
                pauseBtnBox.setClickable(true);
                pauseBtnBox.setFocusable(false);
                PausePlayIconView pauseIcon = new PausePlayIconView(ims, Color.WHITE);
                pauseIcon.setTag(TAG_PAUSE_ICON);
                pauseBtnBox.addView(pauseIcon, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                pauseBtnBox.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    VoiceRuntime.togglePauseFromOverlay();
                });
                waveRow.addView(pauseBtnBox, new LinearLayout.LayoutParams(dp(ims, 48), dp(ims, 48)));

                center.addView(waveRow, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                root.addView(center, centerLp);

                // 3. Quick tools bar: Выделить | Копировать | Стереть | ↵
                LinearLayout toolsBar = new LinearLayout(ims);
                toolsBar.setOrientation(LinearLayout.HORIZONTAL);
                toolsBar.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout.LayoutParams toolsLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                toolsLp.bottomMargin = dp(ims, 8);

                TextView selBtn = makeToolBtn(ims, "Выделить", cardCol, strokeCol, fgCol);
                selBtn.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    VoiceRuntime.selectDictatedFromOverlay(false);
                });
                selBtn.setOnLongClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    VoiceRuntime.selectDictatedFromOverlay(true);
                    return true;
                });
                LinearLayout.LayoutParams t1 = new LinearLayout.LayoutParams(0, dp(ims, 34), 1f);
                t1.rightMargin = dp(ims, 6);
                toolsBar.addView(selBtn, t1);

                TextView copyBtn = makeToolBtn(ims, "Копировать", cardCol, strokeCol, fgCol);
                copyBtn.setTag(TAG_COPY_BTN);
                copyBtn.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    VoiceRuntime.copyFromOverlay();
                });
                LinearLayout.LayoutParams t2 = new LinearLayout.LayoutParams(0, dp(ims, 34), 1f);
                t2.rightMargin = dp(ims, 6);
                toolsBar.addView(copyBtn, t2);

                TextView clearBtn = makeToolBtn(ims, "Стереть", cardCol, strokeCol, fgCol);
                clearBtn.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    VoiceRuntime.clearDictatedFromOverlay(false);
                });
                clearBtn.setOnLongClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    VoiceRuntime.clearDictatedFromOverlay(true);
                    return true;
                });
                LinearLayout.LayoutParams t3 = new LinearLayout.LayoutParams(0, dp(ims, 34), 1f);
                t3.rightMargin = dp(ims, 6);
                toolsBar.addView(clearBtn, t3);

                FrameLayout enterBtn = new FrameLayout(ims);
                enterBtn.setBackground(pill(ims, cardCol, strokeCol, 8));
                enterBtn.setClickable(true);
                enterBtn.setFocusable(false);
                enterBtn.addView(new EnterIconView(ims, fgCol), new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                enterBtn.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    VoiceRuntime.insertNewlineFromOverlay();
                });
                toolsBar.addView(enterBtn, new LinearLayout.LayoutParams(dp(ims, 48), dp(ims, 34)));

                root.addView(toolsBar, toolsLp);

                // 4. Bottom action bar: Отмена | ⌫ | Готово
                LinearLayout bottomBar = new LinearLayout(ims);
                bottomBar.setOrientation(LinearLayout.HORIZONTAL);
                bottomBar.setGravity(Gravity.CENTER_VERTICAL);

                TextView cancelBtn = makeActionBtn(ims, "Отмена", cardCol, strokeCol, fgCol);
                cancelBtn.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    VoiceRuntime.cancelDictationFromOverlay();
                });
                LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(0, dp(ims, 40), 1f);
                b1.rightMargin = dp(ims, 8);
                bottomBar.addView(cancelBtn, b1);

                FrameLayout bsBtn = new FrameLayout(ims);
                bsBtn.setBackground(pill(ims, cardCol, strokeCol, 10));
                bsBtn.setClickable(true);
                bsBtn.setFocusable(false);
                bsBtn.addView(new BackspaceIconView(ims, fgCol), new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                bsBtn.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    VoiceRuntime.deleteLastWordFromOverlay();
                });
                LinearLayout.LayoutParams b2 = new LinearLayout.LayoutParams(dp(ims, 54), dp(ims, 40));
                b2.rightMargin = dp(ims, 8);
                bottomBar.addView(bsBtn, b2);

                TextView doneBtn = makeActionBtn(ims, "Готово", COLOR_DONE_BLUE, COLOR_DONE_BLUE, Color.WHITE);
                doneBtn.setOnClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    VoiceRuntime.stopDictationFromOverlay();
                });
                bottomBar.addView(doneBtn, new LinearLayout.LayoutParams(0, dp(ims, 40), 1f));

                root.addView(bottomBar, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                FrameLayout.LayoutParams panelLp = new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
                panelLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
                modal.addView(root, panelLp);

                modal.setOnApplyWindowInsetsListener((v, insets) -> {
                    int dynInset = Math.max(
                            extractNavBottomInset(insets) - host.getPaddingBottom(),
                            resolveBottomNavInset(ims, decor, host));
                    root.setPadding(basePadH, basePadTop, basePadH, basePadBottom + Math.max(0, dynInset));
                    return insets;
                });
                host.addView(modal, new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
                modal.bringToFront();
                modal.requestApplyInsets();
                modal.post(() -> {
                    int postInset = resolveBottomNavInset(ims, decor, host);
                    if (postInset > 0) {
                        root.setPadding(basePadH, basePadTop, basePadH, basePadBottom + postInset);
                    }
                });
            } catch (Throwable ignored) {}
        });
    }

    private static String formatProviderShort(Context ctx, String provider) {
        if (VoiceSettings.PROVIDER_TINYASR.equals(provider)) {
            return "TinyASR (" + TinyAsrModelManager.resolveEffectiveLanguage(ctx) + ")";
        } else if (VoiceSettings.PROVIDER_ELEVENLABS.equals(provider)) {
            return "ElevenLabs";
        } else if (VoiceSettings.PROVIDER_DEEPGRAM.equals(provider)) {
            return "Deepgram";
        } else if (VoiceSettings.PROVIDER_GROQ.equals(provider)) {
            return "Groq";
        }
        if (VoiceSettings.isMultilingualVariant(VoiceSettings.getModelVariant(ctx))) {
            String lang = VoiceModelManager.resolveMultilingualEffectiveLanguage(ctx);
            return "GigaAM v2 (" + (lang.isEmpty() ? "авто" : lang) + ")";
        }
        return "GigaAM";
    }

    private static TextView makeActionBtn(Context ctx, String text, int fill, int stroke, int fg) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTextColor(fg);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setClickable(true);
        tv.setFocusable(false);
        tv.setBackground(pill(ctx, fill, stroke, 10));
        return tv;
    }

    private static TextView makeToolBtn(Context ctx, String text, int fill, int stroke, int fg) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTextColor(fg);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setPadding(dp(ctx, 4), 0, dp(ctx, 4), 0);
        tv.setClickable(true);
        tv.setFocusable(false);
        tv.setBackground(pill(ctx, fill, stroke, 8));
        return tv;
    }

    private static GradientDrawable pill(Context ctx, int fill, int stroke, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fill);
        gd.setCornerRadius(dp(ctx, radiusDp));
        gd.setStroke(dp(ctx, 1), stroke);
        return gd;
    }

    private static void showCompactPushToTalk(InputMethodService ims, FrameLayout host, boolean showStreamPreview) {
        boolean dark = isDark(ims);
        int textPrimary = dark ? 0xFFF2F4F7 : 0xFF14161A;
        int textSecondary = dark ? 0xFF9EA4B0 : 0xFF667085;
        int cardColor = dark ? 0xFF1F2229 : 0xFFFFFFFF;
        int strokeColor = dark ? 0x665A9BFF : 0x4D5A9BFF;
        int previewBgColor = dark ? 0xFF282C35 : 0xFFF3F5F8;
        int accent = 0xFF5A9BFF;

        FrameLayout container = new FrameLayout(ims);
        container.setTag(TAG_MODAL);
        container.setClickable(false);
        container.setFocusable(false);

        LinearLayout card = new LinearLayout(ims);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(ims, 14), dp(ims, 11), dp(ims, 14), dp(ims, 11));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(cardColor);
        cardBg.setCornerRadius(dp(ims, 18));
        cardBg.setStroke(dp(ims, 1), strokeColor);
        card.setBackground(cardBg);
        card.setElevation(dp(ims, 6));

        LinearLayout row = new LinearLayout(ims);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        View dot = new View(ims);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(accent);
        dot.setBackground(dotBg);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(ims, 9), dp(ims, 9));
        dotLp.rightMargin = dp(ims, 8);
        row.addView(dot, dotLp);

        TextView status = new TextView(ims);
        status.setTag(TAG_STATUS);
        status.setText("Слушаю… 0 с");
        status.setTextColor(textPrimary);
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        status.setTypeface(Typeface.DEFAULT_BOLD);
        status.setSingleLine(true);
        row.addView(status, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        ProgressBar level = new ProgressBar(
                ims, null, android.R.attr.progressBarStyleHorizontal);
        level.setTag(TAG_LEVEL);
        level.setMax(100);
        level.setProgress(0);
        level.setProgressTintList(ColorStateList.valueOf(accent));
        level.setProgressBackgroundTintList(ColorStateList.valueOf(
                dark ? 0xFF2D313B : 0xFFE3E6EC));
        LinearLayout.LayoutParams levelLp = new LinearLayout.LayoutParams(0, dp(ims, 6), 1f);
        levelLp.leftMargin = dp(ims, 12);
        levelLp.rightMargin = dp(ims, 10);
        row.addView(level, levelLp);

        TextView hint = new TextView(ims);
        hint.setTag(TAG_PTT_HINT);
        hint.setText("Отпустите пробел");
        hint.setTextColor(textSecondary);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        hint.setSingleLine(true);
        row.addView(hint, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        card.addView(row, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        if (showStreamPreview) {
            ScrollView previewScroll = new ScrollView(ims);
            previewScroll.setTag(TAG_PREVIEW_SCROLL);
            previewScroll.setFillViewport(false);
            previewScroll.setVerticalScrollBarEnabled(false);
            GradientDrawable previewBg = new GradientDrawable();
            previewBg.setColor(previewBgColor);
            previewBg.setCornerRadius(dp(ims, 10));
            previewScroll.setBackground(previewBg);
            previewScroll.setVisibility(View.GONE);

            TextView preview = new TextView(ims);
            preview.setTag(TAG_PREVIEW);
            preview.setText("");
            preview.setTextColor(textPrimary);
            preview.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            preview.setGravity(Gravity.START | Gravity.TOP);
            preview.setPadding(dp(ims, 10), dp(ims, 5), dp(ims, 10), dp(ims, 5));
            previewScroll.addView(preview, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));

            LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(ims, 44));
            previewLp.topMargin = dp(ims, 6);
            card.addView(previewScroll, previewLp);
        }

        int keyboardTopInHost = findKeyboardTopInHost(ims, host);
        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        cardLp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        cardLp.leftMargin = dp(ims, 10);
        cardLp.rightMargin = dp(ims, 10);
        cardLp.topMargin = keyboardTopInHost + dp(ims, 4);
        container.addView(card, cardLp);

        FrameLayout.LayoutParams containerLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
        host.addView(container, containerLp);
    }

    private static int extractNavBottomInset(WindowInsets insets) {
        if (insets == null) return 0;
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                int nav = insets.getInsets(
                        WindowInsets.Type.navigationBars()
                                | WindowInsets.Type.tappableElement()
                                | WindowInsets.Type.displayCutout()).bottom;
                if (nav > 0) return nav;
                return insets.getInsetsIgnoringVisibility(WindowInsets.Type.navigationBars()).bottom;
            }
            if (Build.VERSION.SDK_INT >= 23) {
                return insets.getSystemWindowInsetBottom();
            }
        } catch (Throwable ignored) {}
        return 0;
    }

    private static int resolveBottomNavInset(InputMethodService ims, ViewGroup decor, FrameLayout host) {
        int hostPadBottom = host != null ? Math.max(0, host.getPaddingBottom()) : 0;
        int inset = 0;
        try {
            if (Build.VERSION.SDK_INT >= 23) {
                if (decor != null) {
                    inset = Math.max(inset, extractNavBottomInset(decor.getRootWindowInsets()));
                }
                if (host != null) {
                    inset = Math.max(inset, extractNavBottomInset(host.getRootWindowInsets()));
                }
            }
        } catch (Throwable ignored) {}
        int effectiveInset = Math.max(0, inset - hostPadBottom);

        // Also measure gap between Gboard's own docked keyboard body and the bottom of host:
        // on Android 15+ edge-to-edge IME windows, inputArea reaches the physical screen bottom
        // while Gboard's keyboard_body_view_holder stops right above the 3-button/gesture nav bar.
        if (host != null && host.getHeight() > 0) {
            int[] hostLoc = new int[2];
            host.getLocationOnScreen(hostLoc);
            int hostInnerBottom = hostLoc[1] + host.getHeight() - hostPadBottom;
            int kbBottom = findPriorityViewBottom(host, new String[]{
                    "keyboard_body_view_holder",
                    "key_pos_space",
                    "keyboard_area",
                    "keyboard_holder"
            });
            if (kbBottom > 0) {
                int kbGap = hostInnerBottom - kbBottom;
                if (kbGap > 0 && kbGap <= dp(ims, 96)) {
                    effectiveInset = Math.max(effectiveInset, kbGap);
                }
            }
        }
        return effectiveInset;
    }

    private static int findPriorityViewBottom(View root, String[] namesInPriorityOrder) {
        for (String targetName : namesInPriorityOrder) {
            int found = findSingleNamedViewBottom(root, targetName);
            if (found > 0) return found;
        }
        return -1;
    }

    private static int findSingleNamedViewBottom(View root, String targetName) {
        if (root == null || !root.isShown() || root.getHeight() <= 0) return -1;
        int id = root.getId();
        if (id != View.NO_ID) {
            try {
                String entry = root.getResources().getResourceEntryName(id);
                if (targetName.equals(entry)) {
                    int[] loc = new int[2];
                    root.getLocationOnScreen(loc);
                    return loc[1] + root.getHeight();
                }
            } catch (Throwable ignored) {}
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                int found = findSingleNamedViewBottom(vg.getChildAt(i), targetName);
                if (found > 0) return found;
            }
        }
        return -1;
    }

    private static int findKeyboardTopInHost(InputMethodService ims, FrameLayout host) {
        int[] hostLoc = new int[2];
        host.getLocationOnScreen(hostLoc);
        int hostHeight = host.getHeight();

        int best = findNamedViewTop(host, hostLoc[1], hostHeight, new String[]{
                "keyboard_header_view_holder",
                "keyboard_area",
                "keyboard_holder",
                "key_pos_header_voice",
                "key_pos_header_access_points_menu"
        });
        if (best >= 0) return best;

        int minKeyTop = findMinPrefixViewTop(host, hostLoc[1], hostHeight, "key_pos_");
        if (minKeyTop >= 0) {
            return Math.max(0, minKeyTop - dp(ims, 48));
        }
        return Math.max(0, hostHeight - dp(ims, 290));
    }

    private static int findNamedViewTop(View root, int hostTopOnScreen, int hostHeight, String[] names) {
        if (root == null || !root.isShown() || root.getHeight() <= 0) return -1;
        int id = root.getId();
        if (id != View.NO_ID) {
            try {
                String entry = root.getResources().getResourceEntryName(id);
                for (String n : names) {
                    if (n.equals(entry)) {
                        int[] loc = new int[2];
                        root.getLocationOnScreen(loc);
                        int rel = loc[1] - hostTopOnScreen;
                        if (rel > dp(root.getContext(), 40) && rel < hostHeight - dp(root.getContext(), 40)) {
                            return rel;
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                int found = findNamedViewTop(vg.getChildAt(i), hostTopOnScreen, hostHeight, names);
                if (found >= 0) return found;
            }
        }
        return -1;
    }

    private static int findMinPrefixViewTop(View root, int hostTopOnScreen, int hostHeight, String prefix) {
        if (root == null || !root.isShown() || root.getHeight() <= 0) return -1;
        int best = -1;
        int id = root.getId();
        if (id != View.NO_ID) {
            try {
                String entry = root.getResources().getResourceEntryName(id);
                if (entry != null && entry.startsWith(prefix)) {
                    int[] loc = new int[2];
                    root.getLocationOnScreen(loc);
                    int rel = loc[1] - hostTopOnScreen;
                    if (rel > dp(root.getContext(), 40) && rel < hostHeight - dp(root.getContext(), 20)) {
                        best = rel;
                    }
                }
            } catch (Throwable ignored) {}
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                int childTop = findMinPrefixViewTop(vg.getChildAt(i), hostTopOnScreen, hostHeight, prefix);
                if (childTop >= 0 && (best < 0 || childTop < best)) {
                    best = childTop;
                }
            }
        }
        return best;
    }

    public static void updateLevel(InputMethodService ims, int level, long elapsedMs) {
        if (ims == null) return;
        MAIN.post(() -> {
            try {
                if (!VoiceRuntime.isRecording() || VoiceRuntime.isPaused()) return;
                Dialog window = ims.getWindow();
                if (window == null || window.getWindow() == null) return;
                View decorView = window.getWindow().getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                View modal = ((ViewGroup) decorView).findViewWithTag(TAG_MODAL);
                if (modal == null) return;

                int clamped = Math.max(0, Math.min(100, level));
                View wf = modal.findViewWithTag(TAG_WAVEFORM);
                if (wf instanceof WaveformView) {
                    ((WaveformView) wf).pushLevel(clamped / 100f);
                }
                View bar = modal.findViewWithTag(TAG_LEVEL);
                if (bar instanceof ProgressBar) {
                    ((ProgressBar) bar).setProgress(clamped);
                }
                View timer = modal.findViewWithTag(TAG_TIMER);
                if (timer instanceof TextView) {
                    ((TextView) timer).setText(formatTimerClock(elapsedMs));
                } else {
                    // Compact PTT mode updates status with elapsed seconds
                    View status = modal.findViewWithTag(TAG_STATUS);
                    if (status instanceof TextView) {
                        ((TextView) status).setText("Слушаю… " + formatElapsed(elapsedMs));
                    }
                }
            } catch (Throwable ignored) {}
        });
    }

    public static void setPaused(InputMethodService ims, boolean paused, long elapsedMs) {
        if (ims == null) return;
        MAIN.post(() -> {
            try {
                Dialog window = ims.getWindow();
                if (window == null || window.getWindow() == null) return;
                View decorView = window.getWindow().getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                View modal = ((ViewGroup) decorView).findViewWithTag(TAG_MODAL);
                if (modal == null) return;

                View icon = modal.findViewWithTag(TAG_PAUSE_ICON);
                if (icon instanceof PausePlayIconView) {
                    ((PausePlayIconView) icon).setPaused(paused);
                }
                View box = modal.findViewWithTag(TAG_PAUSE_BOX);
                if (box != null) {
                    GradientDrawable bg = new GradientDrawable();
                    bg.setShape(GradientDrawable.OVAL);
                    bg.setColor(paused ? COLOR_DONE_BLUE : COLOR_REC_RED);
                    box.setBackground(bg);
                }
                View timer = modal.findViewWithTag(TAG_TIMER);
                if (timer instanceof TextView) {
                    ((TextView) timer).setText(formatTimerClock(elapsedMs));
                }
                View status = modal.findViewWithTag(TAG_STATUS);
                if (status instanceof TextView) {
                    ((TextView) status).setText(paused ? "На паузе" : "Слушаю…");
                }
                View bar = modal.findViewWithTag(TAG_LEVEL);
                if (bar instanceof ProgressBar && paused) {
                    ((ProgressBar) bar).setProgress(0);
                }
            } catch (Throwable ignored) {}
        });
    }

    private static String formatTimerClock(long elapsedMs) {
        long totalSec = Math.max(0L, elapsedMs / 1000L);
        long min = totalSec / 60L;
        long sec = totalSec % 60L;
        return (min < 10L ? "0" : "") + min + ":" + (sec < 10L ? "0" : "") + sec;
    }

    private static String formatElapsed(long elapsedMs) {
        long totalSec = Math.max(0L, elapsedMs / 1000L);
        if (totalSec < 60L) return totalSec + " с";
        long rem = totalSec % 60L;
        return (totalSec / 60L) + ":" + (rem < 10L ? "0" : "") + rem;
    }

    public static void updateTranscript(InputMethodService ims, String text) {
        if (ims == null) return;
        MAIN.post(() -> {
            try {
                Dialog window = ims.getWindow();
                if (window == null || window.getWindow() == null) return;
                View decorView = window.getWindow().getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                View modal = ((ViewGroup) decorView).findViewWithTag(TAG_MODAL);
                if (modal == null) return;
                View preview = modal.findViewWithTag(TAG_PREVIEW);
                View scrollView = modal.findViewWithTag(TAG_PREVIEW_SCROLL);
                if (preview instanceof TextView) {
                    if (scrollView != null) scrollView.setVisibility(View.VISIBLE);
                    TextView tv = (TextView) preview;
                    tv.setText(text == null ? "" : text);
                    tv.setVisibility(View.VISIBLE);
                    if (scrollView instanceof ScrollView) {
                        final ScrollView sv = (ScrollView) scrollView;
                        sv.post(() -> sv.fullScroll(View.FOCUS_DOWN));
                    }
                } else {
                    // Direct-editor mode: show latest live phrase in compact status line
                    View status = modal.findViewWithTag(TAG_STATUS);
                    if (status instanceof TextView && text != null && !text.isEmpty()) {
                        ((TextView) status).setText(text);
                    }
                }
            } catch (Throwable ignored) {}
        });
    }

    public static void flashCopyFeedback(InputMethodService ims, String statusText) {
        if (ims == null) return;
        MAIN.post(() -> {
            try {
                Dialog window = ims.getWindow();
                if (window == null || window.getWindow() == null) return;
                View decorView = window.getWindow().getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                View modal = ((ViewGroup) decorView).findViewWithTag(TAG_MODAL);
                if (modal == null) return;
                View status = modal.findViewWithTag(TAG_STATUS);
                if (status instanceof TextView && statusText != null) {
                    ((TextView) status).setText(statusText);
                }
                View copyBtn = modal.findViewWithTag(TAG_COPY_BTN);
                if (copyBtn instanceof TextView) {
                    final TextView tv = (TextView) copyBtn;
                    tv.setText("\u2713 Скопировано");
                    MAIN.postDelayed(() -> {
                        try {
                            if (tv.isAttachedToWindow()) {
                                tv.setText("Копировать");
                            }
                        } catch (Throwable ignored) {}
                    }, 1500L);
                }
            } catch (Throwable ignored) {}
        });
    }

    public static void setStatus(InputMethodService ims, String text) {
        if (ims == null) return;
        MAIN.post(() -> {
            try {
                Dialog window = ims.getWindow();
                if (window == null || window.getWindow() == null) return;
                View decorView = window.getWindow().getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                View modal = ((ViewGroup) decorView).findViewWithTag(TAG_MODAL);
                if (modal == null) return;
                View status = modal.findViewWithTag(TAG_STATUS);
                if (status instanceof TextView) ((TextView) status).setText(text);
                if (text != null && text.startsWith("Распознаю")) {
                    View pttHint = modal.findViewWithTag(TAG_PTT_HINT);
                    if (pttHint != null) {
                        pttHint.setVisibility(View.GONE);
                    }
                    View bar = modal.findViewWithTag(TAG_LEVEL);
                    if (bar instanceof ProgressBar) {
                        ProgressBar pb = (ProgressBar) bar;
                        pb.setIndeterminateTintList(ColorStateList.valueOf(0xFF5A9BFF));
                        pb.setIndeterminate(true);
                    }
                }
            } catch (Throwable ignored) {}
        });
    }

    public static void dismiss(InputMethodService ims) {
        if (ims == null) return;
        MAIN.post(() -> {
            try {
                Dialog window = ims.getWindow();
                if (window == null || window.getWindow() == null) return;
                View decorView = window.getWindow().getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                View modal = ((ViewGroup) decorView).findViewWithTag(TAG_MODAL);
                if (modal != null && modal.getParent() instanceof ViewGroup) {
                    ((ViewGroup) modal.getParent()).removeView(modal);
                }
            } catch (Throwable ignored) {}
        });
    }

    private static FrameLayout findBestFrameHost(ViewGroup root) {
        if (root == null) return null;
        View inputArea = root.findViewById(android.R.id.inputArea);
        if (inputArea instanceof FrameLayout) return (FrameLayout) inputArea;
        if (root instanceof FrameLayout) return (FrameLayout) root;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof FrameLayout) return (FrameLayout) child;
        }
        return null;
    }

    private static boolean isDark(Context ctx) {
        int mode = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }

    private static final class PausePlayIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF r1 = new RectF();
        private final RectF r2 = new RectF();
        private final float d;
        private boolean isPaused = false;

        PausePlayIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint.setColor(color);
            paint.setStyle(Paint.Style.FILL);
        }

        void setPaused(boolean pausedState) {
            this.isPaused = pausedState;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float cx = w / 2f;
            float cy = h / 2f;
            if (!isPaused) {
                float barW = 4.2f * d;
                float barH = 15f * d;
                float gap = 4.2f * d;
                float cr = 1.5f * d;
                r1.set(cx - gap / 2f - barW, cy - barH / 2f, cx - gap / 2f, cy + barH / 2f);
                r2.set(cx + gap / 2f, cy - barH / 2f, cx + gap / 2f + barW, cy + barH / 2f);
                canvas.drawRoundRect(r1, cr, cr, paint);
                canvas.drawRoundRect(r2, cr, cr, paint);
            } else {
                float sz = 7.5f * d;
                float ox = 1.5f * d;
                path.reset();
                path.moveTo(cx - sz * 0.7f + ox, cy - sz);
                path.lineTo(cx + sz + ox, cy);
                path.lineTo(cx - sz * 0.7f + ox, cy + sz);
                path.close();
                canvas.drawPath(path, paint);
            }
        }
    }

    private static final class EnterIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final float d;

        EnterIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f, 2.0f * d));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float cx = w / 2f;
            float cy = h / 2f;
            float iw = 18f * d;
            float ih = 12f * d;
            float left = cx - iw / 2f;
            float right = cx + iw / 2f;
            float top = cy - ih / 2f;
            float midY = cy + ih * 0.22f;
            float head = 4.5f * d;

            path.reset();
            path.moveTo(right, top);
            path.lineTo(right, midY);
            path.lineTo(left, midY);
            path.moveTo(left + head, midY - head);
            path.lineTo(left, midY);
            path.lineTo(left + head, midY + head);
            canvas.drawPath(path, paint);
        }
    }

    private static final class BackspaceIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final float d;

        BackspaceIconView(Context ctx, int color) {
            super(ctx);
            d = ctx.getResources().getDisplayMetrics().density;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f, 2.0f * d));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float cx = w / 2f;
            float cy = h / 2f;
            float iw = 20f * d;
            float ih = 14f * d;
            float left = cx - iw / 2f;
            float right = cx + iw / 2f;
            float top = cy - ih / 2f;
            float bottom = cy + ih / 2f;
            float tipX = left + 5.5f * d;

            path.reset();
            path.moveTo(left, cy);
            path.lineTo(tipX, top);
            path.lineTo(right, top);
            path.lineTo(right, bottom);
            path.lineTo(tipX, bottom);
            path.close();

            float xCx = cx + 2.2f * d;
            float xR = 3.0f * d;
            path.moveTo(xCx - xR, cy - xR);
            path.lineTo(xCx + xR, cy + xR);
            path.moveTo(xCx + xR, cy - xR);
            path.lineTo(xCx - xR, cy + xR);
            canvas.drawPath(path, paint);
        }
    }

    private static final class WaveformView extends View {
        private static final int BARS = 14;
        private final float[] levels = new float[BARS];
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();

        WaveformView(Context ctx, boolean dark) {
            super(ctx);
            paint.setColor(dark ? 0xFF60A5FA : 0xFF2563EB);
            for (int i = 0; i < BARS; i++) levels[i] = 0.15f;
        }

        void pushLevel(float lvl) {
            System.arraycopy(levels, 1, levels, 0, BARS - 1);
            levels[BARS - 1] = Math.max(0.12f, Math.min(1f, lvl));
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            float slot = (float) w / BARS;
            float barW = Math.max(3f, slot * 0.52f);
            float r = barW / 2f;
            for (int i = 0; i < BARS; i++) {
                float bh = Math.max(barW, h * levels[i]);
                float cx = i * slot + slot / 2f;
                float top = (h - bh) / 2f;
                rect.set(cx - barW / 2f, top, cx + barW / 2f, top + bh);
                canvas.drawRoundRect(rect, r, r, paint);
            }
        }
    }
}
