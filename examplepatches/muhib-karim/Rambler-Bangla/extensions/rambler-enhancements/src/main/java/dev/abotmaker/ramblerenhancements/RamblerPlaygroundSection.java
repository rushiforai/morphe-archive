package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.LongConsumer;

/**
 * Interactive Live Dictation Playground &amp; Pipeline Stage Inspector ({@code SECTION_PLAYGROUND}).
 *
 * <p>Lets users test Pure Bangla, Mixed {@code abc→বাংলা}, and English (US) transforms with
 * 150 ms debounced async execution, inspect stage-by-stage diffs and latency, copy output, and
 * launch 1-tap "Fix &amp; Learn" that immediately re-runs the trace on save.</p>
 */
final class RamblerPlaygroundSection {
    static final int LAYOUT_PURE_BANGLA = 1;
    static final int LAYOUT_MIXED_BANGLA = 2;
    static final int LAYOUT_ENGLISH = 3;

    private static final long DEBOUNCE_DELAY_MS = 150L;
    private static final String MOCK_SEARCH_PKG = "com.android.chrome";
    private static final String MOCK_SEARCH_LABEL = "Chrome";

    private static final String SAMPLE_PURE_BANGLA =
            "ami ajke bazar theke panchsho taka diye bhalo am kinlam ar 100% khushi";
    private static final String SAMPLE_MIXED =
            "Amader client meeting ache ajke 5pm, please update send koro";
    private static final String SAMPLE_CONTEXT_LM =
            "আমার বারি ঢাকা আর আমি শবকিছু বুযে লিখতে পারি এবং মনচচে এখন ভালো হবে";
    private static final String SAMPLE_VOICE_SEND =
            "Meet me at 7pm, hit send.";

    private static final ExecutorService TRACE_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "rambler-playground-trace");
        t.setDaemon(true);
        return t;
    });

    static final class State {
        String inputText = "";
        int layoutMode = LAYOUT_PURE_BANGLA;
        Boolean banglaDigitsPreview;
        boolean mockSearchField;
        final Set<String> manuallyToggledStages = new HashSet<>();
        final AtomicInteger generation = new AtomicInteger(0);
        Runnable pendingDebounce;
    }

    private RamblerPlaygroundSection() {
    }

    static void build(Activity activity, LinearLayout container, State state, Handler mainHandler) {
        if (activity == null || container == null || state == null || mainHandler == null) return;
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(activity);
        if (state.banglaDigitsPreview == null) {
            state.banglaDigitsPreview = GboardRamblerScriptFixSettings.isBanglaDigitsEnabled(activity);
        }

        container.addView(RamblerUiFactory.text(activity,
                "Preview Rambler's full Bangla, ITN, punctuation, snippets, and find/replace pipeline live — stage by stage.",
                12f, pal.secondary, false), RamblerUiFactory.matchWrap(activity, 0, 10));

        // Quick-test sample chips (2x2)
        container.addView(RamblerUiFactory.fieldLabel(activity, "Quick-test samples", pal),
                RamblerUiFactory.matchWrap(activity, 0, 6));
        TextView chipPure = pillButton(activity, "Pure Bangla", pal, false);
        TextView chipMixed = pillButton(activity, "Mixed abc→বাংলা", pal, false);
        TextView chipContextLm = pillButton(activity, "Context LM", pal, false);
        TextView chipVoiceSend = pillButton(activity, "Voice Send", pal, false);
        addPairRow(activity, container, chipPure, chipMixed, 6);
        addPairRow(activity, container, chipContextLm, chipVoiceSend, 12);

        // Input card
        LinearLayout inputCard = RamblerUiFactory.card(activity, 14, 10, false);
        LinearLayout inputTop = RamblerUiFactory.rowCenter(activity);
        inputTop.addView(RamblerUiFactory.fieldLabel(activity, "Sample dictated text", pal), RamblerUiFactory.weight1());
        TextView clearBtn = RamblerUiFactory.linkAction(activity, "Clear", 12f, pal.secondary, 8, 2, 2, 2, null);
        inputTop.addView(clearBtn);
        inputCard.addView(inputTop);

        EditText inputEdit = RamblerUiFactory.multiLineInput(
                activity, "Type or paste raw speech (e.g. ami ajke office jabo)…", state.inputText,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS,
                3, 6);
        inputEdit.setBackground(null);
        inputEdit.setGravity(Gravity.TOP | Gravity.START);
        inputEdit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        inputEdit.setTextColor(pal.primary);
        inputEdit.setHintTextColor(pal.secondary);
        inputCard.addView(inputEdit, RamblerUiFactory.matchWrap(activity, 6, 0));
        container.addView(inputCard, RamblerUiFactory.matchWrap(activity, 0, 12));

        // 3-way keyboard mode selector
        container.addView(RamblerUiFactory.fieldLabel(activity, "Keyboard mode", pal),
                RamblerUiFactory.matchWrap(activity, 0, 6));
        LinearLayout modeRow = RamblerUiFactory.row(activity);
        TextView modePureBtn = pillButton(activity, "Pure Bangla", pal, state.layoutMode == LAYOUT_PURE_BANGLA);
        TextView modeMixedBtn = pillButton(activity, "Mixed abc→বাংলা", pal, state.layoutMode == LAYOUT_MIXED_BANGLA);
        TextView modeEnBtn = pillButton(activity, "English (US)", pal, state.layoutMode == LAYOUT_ENGLISH);
        modePureBtn.setContentDescription("Keyboard mode: Pure Bangla");
        modeMixedBtn.setContentDescription("Keyboard mode: Mixed abc→বাংলা");
        modeEnBtn.setContentDescription("Keyboard mode: English (US)");
        modeRow.addView(modePureBtn, RamblerUiFactory.weight1(activity, 0, 3));
        modeRow.addView(modeMixedBtn, RamblerUiFactory.weight1(activity, 3, 3));
        modeRow.addView(modeEnBtn, RamblerUiFactory.weight1(activity, 3, 0));
        container.addView(modeRow, RamblerUiFactory.matchWrap(activity, 0, 8));

        // Preview toggles row
        TextView digitsToggleBtn = pillButton(activity, banglaDigitsLabel(state.banglaDigitsPreview), pal, state.banglaDigitsPreview);
        TextView searchToggleBtn = pillButton(activity, mockSearchLabel(state.mockSearchField), pal, state.mockSearchField);
        addPairRow(activity, container, digitsToggleBtn, searchToggleBtn, 12);

        // Final output card
        LinearLayout outputCard = RamblerUiFactory.card(activity, 14, 12, false);
        LinearLayout outHeader = RamblerUiFactory.rowCenter(activity);
        outHeader.addView(RamblerUiFactory.text(activity, "Final output", 13f, pal.primary, true), RamblerUiFactory.weight1());
        TextView actionPill = RamblerUiFactory.badgePill(activity, "", 10f, pal.accent, pal.selected, 7, 3);
        actionPill.setVisibility(View.GONE);
        outHeader.addView(actionPill, RamblerUiFactory.wrap(activity, 0, 6));
        TextView latencyPill = RamblerUiFactory.badgePill(activity, "— ms", 11f, pal.accent, pal.selected, 8, 3);
        outHeader.addView(latencyPill);
        outputCard.addView(outHeader);

        TextView outputTextView = RamblerUiFactory.text(
                activity, "Type above or tap a sample chip to inspect the pipeline.", 15f, pal.secondary, false);
        outputTextView.setTextIsSelectable(true);
        outputCard.addView(outputTextView, RamblerUiFactory.matchWrap(activity, 8, 10));

        TextView promptPreviewView = RamblerUiFactory.text(activity, "", 11f, pal.secondary, false);
        promptPreviewView.setVisibility(View.GONE);
        outputCard.addView(promptPreviewView, RamblerUiFactory.matchWrap(activity, 0, 8));

        TextView copyBtn = pillButton(activity, "Copy output", pal, false);
        TextView fixLearnBtn = pillButton(activity, "Fix & Learn", pal, true);
        addPairRow(activity, outputCard, copyBtn, fixLearnBtn, 0);
        container.addView(outputCard, RamblerUiFactory.matchWrap(activity, 0, 14));

        // Stage-by-stage trace container
        TextView traceHeader = RamblerUiFactory.fieldLabel(activity, "Pipeline stages", pal);
        container.addView(traceHeader, RamblerUiFactory.matchWrap(activity, 0, 6));
        LinearLayout stagesContainer = RamblerUiFactory.col(activity);
        container.addView(stagesContainer, RamblerUiFactory.matchWrap());

        String[] lastFinalOutput = {""};
        Runnable syncModeButtons = () -> {
            stylePill(activity, modePureBtn, pal, state.layoutMode == LAYOUT_PURE_BANGLA);
            stylePill(activity, modeMixedBtn, pal, state.layoutMode == LAYOUT_MIXED_BANGLA);
            stylePill(activity, modeEnBtn, pal, state.layoutMode == LAYOUT_ENGLISH);
            boolean bnDigits = state.banglaDigitsPreview;
            digitsToggleBtn.setText(banglaDigitsLabel(bnDigits));
            stylePill(activity, digitsToggleBtn, pal, bnDigits);
            searchToggleBtn.setText(mockSearchLabel(state.mockSearchField));
            stylePill(activity, searchToggleBtn, pal, state.mockSearchField);
        };

        Runnable renderEmpty = () -> {
            lastFinalOutput[0] = "";
            latencyPill.setText("0.00 ms");
            actionPill.setVisibility(View.GONE);
            promptPreviewView.setVisibility(View.GONE);
            outputTextView.setText("Type above or tap a sample chip to inspect the pipeline.");
            outputTextView.setTextColor(pal.secondary);
            traceHeader.setText("Pipeline stages");
            stagesContainer.removeAllViews();
        };

        LongConsumer scheduleWithDelay = delayMs -> {
            if (state.pendingDebounce != null) {
                mainHandler.removeCallbacks(state.pendingDebounce);
                state.pendingDebounce = null;
            }
            int gen = state.generation.incrementAndGet();
            String textSnapshot = state.inputText == null ? "" : state.inputText;
            if (textSnapshot.trim().isEmpty()) {
                renderEmpty.run();
                return;
            }
            int layoutSnapshot = state.layoutMode;
            boolean digitsSnapshot = state.banglaDigitsPreview;
            boolean searchSnapshot = state.mockSearchField;
            String mockPkg = searchSnapshot ? MOCK_SEARCH_PKG : "";
            Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;

            Runnable task = () -> TRACE_EXECUTOR.execute(() -> {
                if (gen != state.generation.get()) return;
                RamblerTextPipeline.PipelineTrace trace;
                Throwable error = null;
                try {
                    trace = RamblerTextPipeline.traceTransform(
                            appCtx, textSnapshot, layoutSnapshot, digitsSnapshot, mockPkg, searchSnapshot);
                } catch (Throwable err) {
                    trace = null;
                    error = err;
                }
                RamblerTextPipeline.PipelineTrace resultTrace = trace;
                Throwable resultErr = error;
                mainHandler.post(() -> {
                    if (gen != state.generation.get()
                            || !RamblerUiFactory.isUsable(activity)
                            || stagesContainer.getParent() == null) {
                        return;
                    }
                    if (resultErr != null || resultTrace == null) {
                        lastFinalOutput[0] = textSnapshot;
                        latencyPill.setText("error");
                        actionPill.setVisibility(View.GONE);
                        promptPreviewView.setVisibility(View.GONE);
                        outputTextView.setText(textSnapshot);
                        outputTextView.setTextColor(pal.primary);
                        traceHeader.setText("Pipeline stages (unavailable)");
                        stagesContainer.removeAllViews();
                        return;
                    }
                    String finalText = resultTrace.finalText == null ? "" : resultTrace.finalText;
                    lastFinalOutput[0] = finalText;
                    outputTextView.setText(finalText.isEmpty() ? "(empty output)" : finalText);
                    outputTextView.setTextColor(finalText.isEmpty() ? pal.secondary : pal.primary);
                    latencyPill.setText(formatLatencyMs(resultTrace.totalLatencyUs));

                    String actionLabel = formatMatchedAction(resultTrace.matchedAction);
                    actionPill.setVisibility(actionLabel.isEmpty() ? View.GONE : View.VISIBLE);
                    if (!actionLabel.isEmpty()) actionPill.setText(actionLabel);

                    String promptPreview = resultTrace.effectivePromptPreview;
                    if (promptPreview != null && !promptPreview.trim().isEmpty()) {
                        promptPreviewView.setText("Prompt policy: " + promptPreview.trim());
                        promptPreviewView.setVisibility(View.VISIBLE);
                    } else {
                        promptPreviewView.setVisibility(View.GONE);
                    }
                    renderSteps(activity, pal, stagesContainer, traceHeader, resultTrace.steps, state);
                });
            });

            state.pendingDebounce = task;
            if (delayMs <= 0L) mainHandler.post(task);
            else mainHandler.postDelayed(task, delayMs);
        };

        bindSampleChip(chipPure, state, LAYOUT_PURE_BANGLA, true, SAMPLE_PURE_BANGLA, inputEdit, syncModeButtons, scheduleWithDelay);
        bindSampleChip(chipMixed, state, LAYOUT_MIXED_BANGLA, false, SAMPLE_MIXED, inputEdit, syncModeButtons, scheduleWithDelay);
        bindSampleChip(chipContextLm, state, LAYOUT_PURE_BANGLA, true, SAMPLE_CONTEXT_LM, inputEdit, syncModeButtons, scheduleWithDelay);
        bindSampleChip(chipVoiceSend, state, LAYOUT_MIXED_BANGLA, false, SAMPLE_VOICE_SEND, inputEdit, syncModeButtons, scheduleWithDelay);

        clearBtn.setOnClickListener(v -> {
            state.inputText = "";
            inputEdit.setText("");
            scheduleWithDelay.accept(0L);
        });
        modePureBtn.setOnClickListener(v -> { state.layoutMode = LAYOUT_PURE_BANGLA; syncModeButtons.run(); scheduleWithDelay.accept(0L); });
        modeMixedBtn.setOnClickListener(v -> { state.layoutMode = LAYOUT_MIXED_BANGLA; syncModeButtons.run(); scheduleWithDelay.accept(0L); });
        modeEnBtn.setOnClickListener(v -> { state.layoutMode = LAYOUT_ENGLISH; syncModeButtons.run(); scheduleWithDelay.accept(0L); });
        digitsToggleBtn.setOnClickListener(v -> { state.banglaDigitsPreview = !state.banglaDigitsPreview; syncModeButtons.run(); scheduleWithDelay.accept(0L); });
        searchToggleBtn.setOnClickListener(v -> { state.mockSearchField = !state.mockSearchField; syncModeButtons.run(); scheduleWithDelay.accept(0L); });

        copyBtn.setOnClickListener(v -> {
            String out = lastFinalOutput[0];
            if (out == null || out.isEmpty()) {
                Toast.makeText(activity, "Nothing to copy yet.", Toast.LENGTH_SHORT).show();
                return;
            }
            RamblerProductivityDialogs.copyToClipboard(activity, out);
            Toast.makeText(activity, "Copied output to clipboard.", Toast.LENGTH_SHORT).show();
        });

        fixLearnBtn.setOnClickListener(v -> {
            String target = (lastFinalOutput[0] != null && !lastFinalOutput[0].trim().isEmpty())
                    ? lastFinalOutput[0]
                    : (state.inputText == null ? "" : state.inputText);
            if (target.trim().isEmpty()) {
                Toast.makeText(activity, "Enter sample text first to Fix & Learn.", Toast.LENGTH_SHORT).show();
                return;
            }
            RamblerFixAndLearnDialog.showForText(
                    activity, target,
                    state.mockSearchField ? MOCK_SEARCH_PKG : "",
                    state.mockSearchField ? MOCK_SEARCH_LABEL : "",
                    null, () -> scheduleWithDelay.accept(0L));
        });

        RamblerUiFactory.onTextChanged(inputEdit, updated -> {
            if (!updated.equals(state.inputText)) {
                state.inputText = updated;
                scheduleWithDelay.accept(DEBOUNCE_DELAY_MS);
            }
        });

        syncModeButtons.run();
        if (state.inputText != null && !state.inputText.trim().isEmpty()) {
            scheduleWithDelay.accept(0L);
        }
    }

    private static void bindSampleChip(
            TextView chip, State state, int layoutMode, boolean bnDigits, String sample,
            EditText inputEdit, Runnable syncModeButtons, LongConsumer scheduleWithDelay) {
        chip.setOnClickListener(v -> {
            state.layoutMode = layoutMode;
            state.banglaDigitsPreview = bnDigits;
            state.mockSearchField = false;
            state.inputText = sample;
            syncModeButtons.run();
            inputEdit.setText(sample);
            inputEdit.setSelection(sample.length());
            scheduleWithDelay.accept(0L);
        });
    }

    private static void addPairRow(
            Context ctx, LinearLayout parent, View left, View right, int bottomMarginDp) {
        LinearLayout row = RamblerUiFactory.row(ctx);
        row.addView(left, RamblerUiFactory.weight1(ctx, 0, 4));
        row.addView(right, RamblerUiFactory.weight1(ctx, 4, 0));
        parent.addView(row, RamblerUiFactory.matchWrap(ctx, 0, bottomMarginDp));
    }

    private static void renderSteps(
            Activity activity, RamblerWaveformDialogs.Palette pal,
            LinearLayout stagesContainer, TextView traceHeader,
            List<RamblerTextPipeline.StageStep> steps, State state) {
        stagesContainer.removeAllViews();
        if (steps == null || steps.isEmpty()) {
            traceHeader.setText("Pipeline stages (0)");
            return;
        }
        int changedCount = 0;
        for (RamblerTextPipeline.StageStep step : steps) {
            if (step != null && step.changed) changedCount++;
        }
        traceHeader.setText(String.format(Locale.US, "Pipeline stages (%d changed / %d total)", changedCount, steps.size()));

        boolean rtl = activity.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        for (int i = 0; i < steps.size(); i++) {
            RamblerTextPipeline.StageStep step = steps.get(i);
            if (step == null) continue;
            String stageKey = (step.stage == null ? ("step_" + i) : step.stage) + "#" + i;
            boolean defaultExpanded = step.changed;
            boolean[] expanded = {state.manuallyToggledStages.contains(stageKey) != defaultExpanded};

            LinearLayout card = RamblerUiFactory.col(activity, 13, 10, 13, 10);
            card.setBackground(RamblerUiFactory.rippleBg(
                    activity, step.changed ? pal.selected : pal.surface, 14, 1,
                    step.changed ? pal.accent : pal.stroke, pal.pressed));
            card.setClickable(true);
            card.setFocusable(true);

            LinearLayout topRow = RamblerUiFactory.rowCenter(activity);
            topRow.addView(RamblerUiFactory.badgePill(
                    activity, step.changed ? "CHANGED" : "PASS", 9f,
                    step.changed ? pal.accent : pal.secondary,
                    step.changed ? pal.selected : pal.surfaceAlt, 6, 2),
                    RamblerUiFactory.wrap(activity, 0, 8));
            topRow.addView(RamblerUiFactory.text(activity,
                    (i + 1) + ". " + (step.stage == null ? "Stage" : step.stage),
                    13f, step.changed ? pal.primary : pal.secondary, step.changed),
                    RamblerUiFactory.weight1());
            topRow.addView(RamblerUiFactory.text(activity, formatMicros(step.durationUs), 11f, pal.secondary, false),
                    RamblerUiFactory.wrap(activity, 6, 6));
            TextView chevron = RamblerUiFactory.text(activity, expanded[0] ? "▾" : (rtl ? "◂" : "▸"), 13f, pal.secondary, false);
            topRow.addView(chevron);
            card.addView(topRow);

            if (step.note != null && !step.note.trim().isEmpty()) {
                card.addView(RamblerUiFactory.text(activity, step.note.trim(), 11f, pal.secondary, false),
                        RamblerUiFactory.matchWrap(activity, 3, 0));
            }

            LinearLayout diffBox = RamblerUiFactory.col(activity, 10, 7, 10, 7);
            diffBox.setBackground(RamblerUiFactory.roundedBg(activity, pal.surfaceAlt, 10));
            diffBox.addView(RamblerUiFactory.text(activity, "In:  " + (step.input == null ? "" : step.input), 12f, pal.secondary, false));
            diffBox.addView(RamblerUiFactory.text(activity, "Out: " + (step.output == null ? "" : step.output),
                    12f, step.changed ? pal.primary : pal.secondary, step.changed),
                    RamblerUiFactory.matchWrap(activity, 3, 0));
            diffBox.setVisibility(expanded[0] ? View.VISIBLE : View.GONE);
            card.addView(diffBox, RamblerUiFactory.matchWrap(activity, 7, 0));

            card.setOnClickListener(v -> {
                expanded[0] = !expanded[0];
                if (expanded[0] == defaultExpanded) state.manuallyToggledStages.remove(stageKey);
                else state.manuallyToggledStages.add(stageKey);
                diffBox.setVisibility(expanded[0] ? View.VISIBLE : View.GONE);
                chevron.setText(expanded[0] ? "▾" : (rtl ? "◂" : "▸"));
            });
            stagesContainer.addView(card, RamblerUiFactory.matchWrap(activity, 0, 7));
        }
    }

    static String formatLatencyMs(long totalLatencyUs) {
        double ms = Math.max(0L, totalLatencyUs) / 1000.0;
        return String.format(Locale.US, ms < 10.0 ? "%.2f ms" : "%.1f ms", ms);
    }

    static String formatMicros(long durationUs) {
        long safe = Math.max(0L, durationUs);
        return safe < 1000L ? (safe + " µs") : String.format(Locale.US, "%.2f ms", safe / 1000.0);
    }

    static String formatMatchedAction(Object matchedAction) {
        if (matchedAction == null) return "";
        if (matchedAction instanceof Number num) {
            return switch (num.intValue()) {
                case EditorInfo.IME_ACTION_SEND -> "Triggers SEND";
                case EditorInfo.IME_ACTION_SEARCH -> "Triggers SEARCH";
                case EditorInfo.IME_ACTION_GO -> "Triggers GO";
                case 0 -> "";
                default -> "IME action " + num.intValue();
            };
        }
        String text = matchedAction.toString().trim();
        return (text.isEmpty() || "0".equals(text) || "none".equalsIgnoreCase(text)) ? "" : text;
    }

    private static String banglaDigitsLabel(boolean enabled) {
        return enabled ? "বাংলা digits (০-৯): ON" : "বাংলা digits (০-৯): OFF";
    }

    private static String mockSearchLabel(boolean enabled) {
        return enabled ? "Mock search bar: ON" : "Mock search bar: OFF";
    }

    private static TextView pillButton(
            Context ctx, String label, RamblerWaveformDialogs.Palette pal, boolean selected) {
        return RamblerUiFactory.chipButton(ctx, label, pal, selected, 12, pal.surface, 10, 8);
    }

    private static void stylePill(
            Context ctx, TextView btn, RamblerWaveformDialogs.Palette pal, boolean selected) {
        RamblerUiFactory.styleSelectableChip(ctx, btn, pal, selected, 12, pal.surface);
    }
}
