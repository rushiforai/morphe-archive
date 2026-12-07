package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Handler;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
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
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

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

    private static final ExecutorService TRACE_EXECUTOR = Executors.newSingleThreadExecutor(
            new ThreadFactory() {
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "rambler-playground-trace");
                    t.setDaemon(true);
                    return t;
                }
            });

    static final class State {
        String inputText = "";
        int layoutMode = LAYOUT_PURE_BANGLA;
        Boolean banglaDigitsPreview;
        boolean mockSearchField;
        final Set<String> manuallyToggledStages = new HashSet<String>();
        final AtomicInteger generation = new AtomicInteger(0);
        Runnable pendingDebounce;
    }

    private RamblerPlaygroundSection() {
    }

    static void build(
            Activity activity,
            LinearLayout container,
            State state,
            Handler mainHandler) {
        if (activity == null || container == null || state == null || mainHandler == null) {
            return;
        }
        final RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(activity);
        if (state.banglaDigitsPreview == null) {
            state.banglaDigitsPreview = Boolean.valueOf(
                    GboardRamblerScriptFixSettings.isBanglaDigitsEnabled(activity));
        }

        // Intro caption
        TextView intro = new TextView(activity);
        intro.setText("Preview Rambler's full Bangla, ITN, punctuation, snippets, and find/replace pipeline live — stage by stage.");
        intro.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        intro.setTextColor(pal.secondary);
        LinearLayout.LayoutParams introLp = matchWrap();
        introLp.bottomMargin = dp(activity, 10);
        container.addView(intro, introLp);

        // Quick-test sample chips (2 rows x 2 chips for crisp mobile touch targets)
        TextView sampleHdr = sectionLabel(activity, "Quick-test samples", pal);
        container.addView(sampleHdr, headerLp(activity, 0));

        LinearLayout sampleRow1 = new LinearLayout(activity);
        sampleRow1.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout sampleRow2 = new LinearLayout(activity);
        sampleRow2.setOrientation(LinearLayout.HORIZONTAL);

        TextView chipPure = pillButton(activity, "Pure Bangla", pal, false);
        TextView chipMixed = pillButton(activity, "Mixed abc→বাংলা", pal, false);
        TextView chipContextLm = pillButton(activity, "Context LM", pal, false);
        TextView chipVoiceSend = pillButton(activity, "Voice Send", pal, false);

        sampleRow1.addView(chipPure, weightedLp(activity, 0, 4));
        sampleRow1.addView(chipMixed, weightedLp(activity, 4, 0));
        sampleRow2.addView(chipContextLm, weightedLp(activity, 0, 4));
        sampleRow2.addView(chipVoiceSend, weightedLp(activity, 4, 0));

        LinearLayout.LayoutParams sr1Lp = matchWrap();
        sr1Lp.bottomMargin = dp(activity, 6);
        container.addView(sampleRow1, sr1Lp);
        LinearLayout.LayoutParams sr2Lp = matchWrap();
        sr2Lp.bottomMargin = dp(activity, 12);
        container.addView(sampleRow2, sr2Lp);

        // Input card
        LinearLayout inputCard = new LinearLayout(activity);
        inputCard.setOrientation(LinearLayout.VERTICAL);
        inputCard.setPadding(dp(activity, 14), dp(activity, 10), dp(activity, 14), dp(activity, 10));
        inputCard.setBackground(RamblerWaveformDialogs.tileBackground(activity, false));

        LinearLayout inputTop = new LinearLayout(activity);
        inputTop.setOrientation(LinearLayout.HORIZONTAL);
        inputTop.setGravity(Gravity.CENTER_VERTICAL);

        TextView inputLbl = new TextView(activity);
        inputLbl.setText("Sample dictated text");
        inputLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        inputLbl.setTypeface(Typeface.DEFAULT_BOLD);
        inputLbl.setTextColor(pal.accent);
        inputTop.addView(inputLbl, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView clearBtn = new TextView(activity);
        clearBtn.setText("Clear");
        clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        clearBtn.setTypeface(Typeface.DEFAULT_BOLD);
        clearBtn.setTextColor(pal.secondary);
        clearBtn.setPadding(dp(activity, 8), dp(activity, 2), dp(activity, 2), dp(activity, 2));
        clearBtn.setClickable(true);
        clearBtn.setFocusable(true);
        inputTop.addView(clearBtn);
        inputCard.addView(inputTop);

        EditText inputEdit = new EditText(activity);
        inputEdit.setHint("Type or paste raw speech (e.g. ami ajke office jabo)…");
        inputEdit.setText(state.inputText);
        if (!state.inputText.isEmpty()) {
            inputEdit.setSelection(state.inputText.length());
        }
        inputEdit.setBackground(null);
        inputEdit.setGravity(Gravity.TOP | Gravity.START);
        inputEdit.setMinLines(3);
        inputEdit.setMaxLines(6);
        inputEdit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        inputEdit.setTextColor(pal.primary);
        inputEdit.setHintTextColor(pal.secondary);
        inputEdit.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        LinearLayout.LayoutParams editLp = matchWrap();
        editLp.topMargin = dp(activity, 6);
        inputCard.addView(inputEdit, editLp);

        LinearLayout.LayoutParams inputCardLp = matchWrap();
        inputCardLp.bottomMargin = dp(activity, 12);
        container.addView(inputCard, inputCardLp);

        // 3-way keyboard mode selector
        container.addView(sectionLabel(activity, "Keyboard mode", pal), headerLp(activity, 0));

        LinearLayout modeRow = new LinearLayout(activity);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView modePureBtn = pillButton(activity, "Pure Bangla", pal,
                state.layoutMode == LAYOUT_PURE_BANGLA);
        TextView modeMixedBtn = pillButton(activity, "Mixed abc→বাংলা", pal,
                state.layoutMode == LAYOUT_MIXED_BANGLA);
        TextView modeEnBtn = pillButton(activity, "English (US)", pal,
                state.layoutMode == LAYOUT_ENGLISH);

        modeRow.addView(modePureBtn, weightedLp(activity, 0, 3));
        modeRow.addView(modeMixedBtn, weightedLp(activity, 3, 3));
        modeRow.addView(modeEnBtn, weightedLp(activity, 3, 0));

        LinearLayout.LayoutParams modeRowLp = matchWrap();
        modeRowLp.bottomMargin = dp(activity, 8);
        container.addView(modeRow, modeRowLp);

        // Preview toggles row: Bengali digits preview + Mock search bar
        LinearLayout togglesRow = new LinearLayout(activity);
        togglesRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView digitsToggleBtn = pillButton(
                activity,
                banglaDigitsLabel(state.banglaDigitsPreview.booleanValue()),
                pal,
                state.banglaDigitsPreview.booleanValue());
        TextView searchToggleBtn = pillButton(
                activity,
                mockSearchLabel(state.mockSearchField),
                pal,
                state.mockSearchField);
        togglesRow.addView(digitsToggleBtn, weightedLp(activity, 0, 4));
        togglesRow.addView(searchToggleBtn, weightedLp(activity, 4, 0));

        LinearLayout.LayoutParams togglesLp = matchWrap();
        togglesLp.bottomMargin = dp(activity, 12);
        container.addView(togglesRow, togglesLp);

        // Final Output Card
        LinearLayout outputCard = new LinearLayout(activity);
        outputCard.setOrientation(LinearLayout.VERTICAL);
        outputCard.setPadding(dp(activity, 14), dp(activity, 12), dp(activity, 14), dp(activity, 12));
        outputCard.setBackground(RamblerWaveformDialogs.tileBackground(activity, false));

        LinearLayout outHeader = new LinearLayout(activity);
        outHeader.setOrientation(LinearLayout.HORIZONTAL);
        outHeader.setGravity(Gravity.CENTER_VERTICAL);

        TextView outTitle = new TextView(activity);
        outTitle.setText("Final output");
        outTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        outTitle.setTypeface(Typeface.DEFAULT_BOLD);
        outTitle.setTextColor(pal.primary);
        outHeader.addView(outTitle, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView actionPill = new TextView(activity);
        actionPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        actionPill.setTypeface(Typeface.DEFAULT_BOLD);
        actionPill.setTextColor(pal.accent);
        actionPill.setPadding(dp(activity, 7), dp(activity, 3), dp(activity, 7), dp(activity, 3));
        actionPill.setBackground(badgeBackground(activity, pal, true));
        actionPill.setVisibility(View.GONE);
        LinearLayout.LayoutParams actPillLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actPillLp.rightMargin = dp(activity, 6);
        outHeader.addView(actionPill, actPillLp);

        TextView latencyPill = new TextView(activity);
        latencyPill.setText("— ms");
        latencyPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        latencyPill.setTypeface(Typeface.DEFAULT_BOLD);
        latencyPill.setTextColor(pal.accent);
        latencyPill.setPadding(dp(activity, 8), dp(activity, 3), dp(activity, 8), dp(activity, 3));
        latencyPill.setBackground(badgeBackground(activity, pal, true));
        outHeader.addView(latencyPill);
        outputCard.addView(outHeader);

        TextView outputTextView = new TextView(activity);
        outputTextView.setText("Type above or tap a sample chip to inspect the pipeline.");
        outputTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        outputTextView.setTextColor(pal.secondary);
        outputTextView.setTextIsSelectable(true);
        LinearLayout.LayoutParams outTextLp = matchWrap();
        outTextLp.topMargin = dp(activity, 8);
        outTextLp.bottomMargin = dp(activity, 10);
        outputCard.addView(outputTextView, outTextLp);

        TextView promptPreviewView = new TextView(activity);
        promptPreviewView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        promptPreviewView.setTextColor(pal.secondary);
        promptPreviewView.setVisibility(View.GONE);
        LinearLayout.LayoutParams promptLp = matchWrap();
        promptLp.bottomMargin = dp(activity, 8);
        outputCard.addView(promptPreviewView, promptLp);

        LinearLayout outActions = new LinearLayout(activity);
        outActions.setOrientation(LinearLayout.HORIZONTAL);
        TextView copyBtn = pillButton(activity, "Copy output", pal, false);
        TextView fixLearnBtn = pillButton(activity, "Fix & Learn", pal, true);
        outActions.addView(copyBtn, weightedLp(activity, 0, 4));
        outActions.addView(fixLearnBtn, weightedLp(activity, 4, 0));
        outputCard.addView(outActions, matchWrap());

        LinearLayout.LayoutParams outCardLp = matchWrap();
        outCardLp.bottomMargin = dp(activity, 14);
        container.addView(outputCard, outCardLp);

        // Stage-by-stage trace container
        TextView traceHeader = sectionLabel(activity, "Pipeline stages", pal);
        container.addView(traceHeader, headerLp(activity, 0));

        LinearLayout stagesContainer = new LinearLayout(activity);
        stagesContainer.setOrientation(LinearLayout.VERTICAL);
        container.addView(stagesContainer, matchWrap());

        final String[] lastFinalOutput = {""};
        final RamblerTextPipeline.PipelineTrace[] lastTrace = {null};

        Runnable syncModeButtons = () -> {
            stylePill(activity, modePureBtn, pal, state.layoutMode == LAYOUT_PURE_BANGLA);
            stylePill(activity, modeMixedBtn, pal, state.layoutMode == LAYOUT_MIXED_BANGLA);
            stylePill(activity, modeEnBtn, pal, state.layoutMode == LAYOUT_ENGLISH);
            boolean bnDigits = state.banglaDigitsPreview.booleanValue();
            digitsToggleBtn.setText(banglaDigitsLabel(bnDigits));
            stylePill(activity, digitsToggleBtn, pal, bnDigits);
            searchToggleBtn.setText(mockSearchLabel(state.mockSearchField));
            stylePill(activity, searchToggleBtn, pal, state.mockSearchField);
        };

        final Runnable[] scheduleTraceRef = new Runnable[1];
        final LongRunnable[] scheduleWithDelayRef = new LongRunnable[1];

        Runnable renderEmpty = () -> {
            lastFinalOutput[0] = "";
            lastTrace[0] = null;
            latencyPill.setText("0.00 ms");
            actionPill.setVisibility(View.GONE);
            promptPreviewView.setVisibility(View.GONE);
            outputTextView.setText("Type above or tap a sample chip to inspect the pipeline.");
            outputTextView.setTextColor(pal.secondary);
            traceHeader.setText("Pipeline stages");
            stagesContainer.removeAllViews();
        };

        scheduleWithDelayRef[0] = delayMs -> {
            if (state.pendingDebounce != null) {
                mainHandler.removeCallbacks(state.pendingDebounce);
                state.pendingDebounce = null;
            }
            final int gen = state.generation.incrementAndGet();
            final String textSnapshot = state.inputText == null ? "" : state.inputText;
            if (textSnapshot.trim().isEmpty()) {
                renderEmpty.run();
                return;
            }
            final int layoutSnapshot = state.layoutMode;
            final boolean digitsSnapshot = state.banglaDigitsPreview.booleanValue();
            final boolean searchSnapshot = state.mockSearchField;
            final String mockPkg = searchSnapshot ? MOCK_SEARCH_PKG : "";
            final Context appCtx = activity.getApplicationContext() != null
                    ? activity.getApplicationContext()
                    : activity;

            Runnable task = () -> TRACE_EXECUTOR.execute(() -> {
                if (gen != state.generation.get()) {
                    return;
                }
                RamblerTextPipeline.PipelineTrace trace;
                Throwable error = null;
                try {
                    trace = RamblerTextPipeline.traceTransform(
                            appCtx,
                            textSnapshot,
                            layoutSnapshot,
                            digitsSnapshot,
                            mockPkg,
                            searchSnapshot);
                } catch (Throwable err) {
                    trace = null;
                    error = err;
                }
                final RamblerTextPipeline.PipelineTrace resultTrace = trace;
                final Throwable resultErr = error;
                mainHandler.post(() -> {
                    if (gen != state.generation.get()
                            || activity.isFinishing()
                            || activity.isDestroyed()
                            || stagesContainer.getParent() == null) {
                        return;
                    }
                    if (resultErr != null || resultTrace == null) {
                        lastFinalOutput[0] = textSnapshot;
                        lastTrace[0] = null;
                        latencyPill.setText("error");
                        actionPill.setVisibility(View.GONE);
                        promptPreviewView.setVisibility(View.GONE);
                        outputTextView.setText(textSnapshot);
                        outputTextView.setTextColor(pal.primary);
                        traceHeader.setText("Pipeline stages (unavailable)");
                        stagesContainer.removeAllViews();
                        return;
                    }
                    lastTrace[0] = resultTrace;
                    String finalText = resultTrace.finalText == null ? "" : resultTrace.finalText;
                    lastFinalOutput[0] = finalText;
                    outputTextView.setText(finalText.isEmpty() ? "(empty output)" : finalText);
                    outputTextView.setTextColor(finalText.isEmpty() ? pal.secondary : pal.primary);
                    latencyPill.setText(formatLatencyMs(resultTrace.totalLatencyUs));

                    String actionLabel = formatMatchedAction(resultTrace.matchedAction);
                    if (actionLabel.isEmpty()) {
                        actionPill.setVisibility(View.GONE);
                    } else {
                        actionPill.setText(actionLabel);
                        actionPill.setVisibility(View.VISIBLE);
                    }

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
            if (delayMs <= 0L) {
                mainHandler.post(task);
            } else {
                mainHandler.postDelayed(task, delayMs);
            }
        };

        scheduleTraceRef[0] = () -> scheduleWithDelayRef[0].run(0L);

        // Wire sample chips
        chipPure.setOnClickListener(v -> {
            state.layoutMode = LAYOUT_PURE_BANGLA;
            state.banglaDigitsPreview = Boolean.TRUE;
            state.mockSearchField = false;
            state.inputText = SAMPLE_PURE_BANGLA;
            syncModeButtons.run();
            inputEdit.setText(SAMPLE_PURE_BANGLA);
            inputEdit.setSelection(SAMPLE_PURE_BANGLA.length());
            scheduleWithDelayRef[0].run(0L);
        });
        chipMixed.setOnClickListener(v -> {
            state.layoutMode = LAYOUT_MIXED_BANGLA;
            state.banglaDigitsPreview = Boolean.FALSE;
            state.mockSearchField = false;
            state.inputText = SAMPLE_MIXED;
            syncModeButtons.run();
            inputEdit.setText(SAMPLE_MIXED);
            inputEdit.setSelection(SAMPLE_MIXED.length());
            scheduleWithDelayRef[0].run(0L);
        });
        chipContextLm.setOnClickListener(v -> {
            state.layoutMode = LAYOUT_PURE_BANGLA;
            state.banglaDigitsPreview = Boolean.TRUE;
            state.mockSearchField = false;
            state.inputText = SAMPLE_CONTEXT_LM;
            syncModeButtons.run();
            inputEdit.setText(SAMPLE_CONTEXT_LM);
            inputEdit.setSelection(SAMPLE_CONTEXT_LM.length());
            scheduleWithDelayRef[0].run(0L);
        });
        chipVoiceSend.setOnClickListener(v -> {
            state.layoutMode = LAYOUT_MIXED_BANGLA;
            state.banglaDigitsPreview = Boolean.FALSE;
            state.mockSearchField = false;
            state.inputText = SAMPLE_VOICE_SEND;
            syncModeButtons.run();
            inputEdit.setText(SAMPLE_VOICE_SEND);
            inputEdit.setSelection(SAMPLE_VOICE_SEND.length());
            scheduleWithDelayRef[0].run(0L);
        });

        clearBtn.setOnClickListener(v -> {
            state.inputText = "";
            inputEdit.setText("");
            scheduleWithDelayRef[0].run(0L);
        });

        modePureBtn.setOnClickListener(v -> {
            state.layoutMode = LAYOUT_PURE_BANGLA;
            syncModeButtons.run();
            scheduleWithDelayRef[0].run(0L);
        });
        modeMixedBtn.setOnClickListener(v -> {
            state.layoutMode = LAYOUT_MIXED_BANGLA;
            syncModeButtons.run();
            scheduleWithDelayRef[0].run(0L);
        });
        modeEnBtn.setOnClickListener(v -> {
            state.layoutMode = LAYOUT_ENGLISH;
            syncModeButtons.run();
            scheduleWithDelayRef[0].run(0L);
        });

        digitsToggleBtn.setOnClickListener(v -> {
            state.banglaDigitsPreview = Boolean.valueOf(!state.banglaDigitsPreview.booleanValue());
            syncModeButtons.run();
            scheduleWithDelayRef[0].run(0L);
        });
        searchToggleBtn.setOnClickListener(v -> {
            state.mockSearchField = !state.mockSearchField;
            syncModeButtons.run();
            scheduleWithDelayRef[0].run(0L);
        });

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
                Toast.makeText(activity, "Enter sample text first to Fix & Learn.", Toast.LENGTH_SHORT)
                        .show();
                return;
            }
            String mockPkg = state.mockSearchField ? MOCK_SEARCH_PKG : "";
            String mockLabel = state.mockSearchField ? MOCK_SEARCH_LABEL : "";
            RamblerFixAndLearnDialog.showForText(
                    activity,
                    target,
                    mockPkg,
                    mockLabel,
                    null,
                    scheduleTraceRef[0]);
        });

        inputEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String updated = s == null ? "" : s.toString();
                if (!updated.equals(state.inputText)) {
                    state.inputText = updated;
                    scheduleWithDelayRef[0].run(DEBOUNCE_DELAY_MS);
                }
            }
        });

        syncModeButtons.run();
        if (state.inputText != null && !state.inputText.trim().isEmpty()) {
            scheduleWithDelayRef[0].run(0L);
        }
    }

    private interface LongRunnable {
        void run(long value);
    }

    private static void renderSteps(
            Activity activity,
            RamblerWaveformDialogs.Palette pal,
            LinearLayout stagesContainer,
            TextView traceHeader,
            List<RamblerTextPipeline.StageStep> steps,
            State state) {
        stagesContainer.removeAllViews();
        if (steps == null || steps.isEmpty()) {
            traceHeader.setText("Pipeline stages (0)");
            return;
        }
        int changedCount = 0;
        for (RamblerTextPipeline.StageStep step : steps) {
            if (step != null && step.changed) {
                changedCount++;
            }
        }
        traceHeader.setText(String.format(
                Locale.US, "Pipeline stages (%d changed / %d total)", changedCount, steps.size()));

        for (int i = 0; i < steps.size(); i++) {
            final RamblerTextPipeline.StageStep step = steps.get(i);
            if (step == null) {
                continue;
            }
            final String stageKey = (step.stage == null ? ("step_" + i) : step.stage) + "#" + i;
            final boolean defaultExpanded = step.changed;
            final boolean[] expanded = {
                    state.manuallyToggledStages.contains(stageKey) != defaultExpanded
            };

            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(activity, 13), dp(activity, 10), dp(activity, 13), dp(activity, 10));
            card.setBackground(stageCardBackground(activity, pal, step.changed));
            card.setClickable(true);
            card.setFocusable(true);

            LinearLayout topRow = new LinearLayout(activity);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView badge = new TextView(activity);
            badge.setText(step.changed ? "CHANGED" : "PASS");
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setTextColor(step.changed ? pal.accent : pal.secondary);
            badge.setPadding(dp(activity, 6), dp(activity, 2), dp(activity, 6), dp(activity, 2));
            badge.setBackground(badgeBackground(activity, pal, step.changed));
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            badgeLp.rightMargin = dp(activity, 8);
            topRow.addView(badge, badgeLp);

            TextView nameView = new TextView(activity);
            nameView.setText((i + 1) + ". " + (step.stage == null ? "Stage" : step.stage));
            nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            nameView.setTypeface(step.changed ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            nameView.setTextColor(step.changed ? pal.primary : pal.secondary);
            topRow.addView(nameView, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

            TextView durView = new TextView(activity);
            durView.setText(formatMicros(step.durationUs));
            durView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            durView.setTextColor(pal.secondary);
            LinearLayout.LayoutParams durLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            durLp.leftMargin = dp(activity, 6);
            durLp.rightMargin = dp(activity, 6);
            topRow.addView(durView, durLp);

            TextView chevron = new TextView(activity);
            chevron.setText(expanded[0] ? "▾" : "▸");
            chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            chevron.setTextColor(pal.secondary);
            topRow.addView(chevron);
            card.addView(topRow);

            if (step.note != null && !step.note.trim().isEmpty()) {
                TextView noteView = new TextView(activity);
                noteView.setText(step.note.trim());
                noteView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                noteView.setTextColor(pal.secondary);
                LinearLayout.LayoutParams noteLp = matchWrap();
                noteLp.topMargin = dp(activity, 3);
                card.addView(noteView, noteLp);
            }

            LinearLayout diffBox = new LinearLayout(activity);
            diffBox.setOrientation(LinearLayout.VERTICAL);
            diffBox.setPadding(dp(activity, 10), dp(activity, 7), dp(activity, 10), dp(activity, 7));
            GradientDrawable diffBg = new GradientDrawable();
            diffBg.setColor(pal.surfaceAlt);
            diffBg.setCornerRadius(dp(activity, 10));
            diffBox.setBackground(diffBg);

            TextView beforeView = new TextView(activity);
            beforeView.setText("In:  " + (step.input == null ? "" : step.input));
            beforeView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            beforeView.setTextColor(pal.secondary);
            diffBox.addView(beforeView);

            TextView afterView = new TextView(activity);
            afterView.setText("Out: " + (step.output == null ? "" : step.output));
            afterView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            afterView.setTypeface(step.changed ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            afterView.setTextColor(step.changed ? pal.primary : pal.secondary);
            LinearLayout.LayoutParams afterLp = matchWrap();
            afterLp.topMargin = dp(activity, 3);
            diffBox.addView(afterView, afterLp);

            LinearLayout.LayoutParams diffLp = matchWrap();
            diffLp.topMargin = dp(activity, 7);
            diffBox.setVisibility(expanded[0] ? View.VISIBLE : View.GONE);
            card.addView(diffBox, diffLp);

            card.setOnClickListener(v -> {
                expanded[0] = !expanded[0];
                if (expanded[0] == defaultExpanded) {
                    state.manuallyToggledStages.remove(stageKey);
                } else {
                    state.manuallyToggledStages.add(stageKey);
                }
                diffBox.setVisibility(expanded[0] ? View.VISIBLE : View.GONE);
                chevron.setText(expanded[0] ? "▾" : "▸");
            });

            LinearLayout.LayoutParams cardLp = matchWrap();
            cardLp.bottomMargin = dp(activity, 7);
            stagesContainer.addView(card, cardLp);
        }
    }

    static String formatLatencyMs(long totalLatencyUs) {
        double ms = Math.max(0L, totalLatencyUs) / 1000.0;
        if (ms < 10.0) {
            return String.format(Locale.US, "%.2f ms", ms);
        }
        return String.format(Locale.US, "%.1f ms", ms);
    }

    static String formatMicros(long durationUs) {
        long safe = Math.max(0L, durationUs);
        if (safe < 1000L) {
            return safe + " µs";
        }
        return String.format(Locale.US, "%.2f ms", safe / 1000.0);
    }

    static String formatMatchedAction(Object matchedAction) {
        if (matchedAction == null) {
            return "";
        }
        if (matchedAction instanceof Number) {
            int code = ((Number) matchedAction).intValue();
            if (code == EditorInfo.IME_ACTION_SEND) {
                return "Triggers SEND";
            }
            if (code == EditorInfo.IME_ACTION_SEARCH) {
                return "Triggers SEARCH";
            }
            if (code == EditorInfo.IME_ACTION_GO) {
                return "Triggers GO";
            }
            return code == 0 ? "" : ("IME action " + code);
        }
        String text = matchedAction.toString().trim();
        if (text.isEmpty() || "0".equals(text) || "none".equalsIgnoreCase(text)) {
            return "";
        }
        return text;
    }

    private static String banglaDigitsLabel(boolean enabled) {
        return enabled ? "বাংলা digits (০-৯): ON" : "বাংলা digits (০-৯): OFF";
    }

    private static String mockSearchLabel(boolean enabled) {
        return enabled ? "Mock search bar: ON" : "Mock search bar: OFF";
    }

    private static TextView sectionLabel(
            Context context, String text, RamblerWaveformDialogs.Palette pal) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(pal.accent);
        return tv;
    }

    private static TextView pillButton(
            Context context,
            String label,
            RamblerWaveformDialogs.Palette pal,
            boolean selected) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setGravity(Gravity.CENTER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        btn.setPadding(dp(context, 10), dp(context, 8), dp(context, 10), dp(context, 8));
        btn.setClickable(true);
        btn.setFocusable(true);
        stylePill(context, btn, pal, selected);
        return btn;
    }

    private static void stylePill(
            Context context,
            TextView btn,
            RamblerWaveformDialogs.Palette pal,
            boolean selected) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(context, 12));
        bg.setColor(selected ? pal.selected : pal.surface);
        bg.setStroke(dp(context, 1), selected ? pal.accent : pal.stroke);
        GradientDrawable mask = new GradientDrawable();
        mask.setCornerRadius(dp(context, 12));
        mask.setColor(Color.WHITE);
        btn.setBackground(new RippleDrawable(ColorStateList.valueOf(pal.pressed), bg, mask));
        btn.setTextColor(selected ? pal.accent : pal.primary);
        btn.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
    }

    private static RippleDrawable stageCardBackground(
            Context context, RamblerWaveformDialogs.Palette pal, boolean changed) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(context, 14));
        bg.setColor(changed ? pal.selected : pal.surface);
        bg.setStroke(dp(context, 1), changed ? pal.accent : pal.stroke);
        GradientDrawable mask = new GradientDrawable();
        mask.setCornerRadius(dp(context, 14));
        mask.setColor(Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(pal.pressed), bg, mask);
    }

    private static GradientDrawable badgeBackground(
            Context context, RamblerWaveformDialogs.Palette pal, boolean highlight) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(context, 999));
        bg.setColor(highlight ? pal.selected : pal.surfaceAlt);
        return bg;
    }

    private static LinearLayout.LayoutParams headerLp(Context context, int topDp) {
        LinearLayout.LayoutParams lp = matchWrap();
        lp.topMargin = dp(context, topDp);
        lp.bottomMargin = dp(context, 6);
        return lp;
    }

    private static LinearLayout.LayoutParams weightedLp(
            Context context, int leftDp, int rightDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        lp.leftMargin = dp(context, leftDp);
        lp.rightMargin = dp(context, rightDp);
        return lp;
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static int dp(Context context, int value) {
        return RamblerWaveformDialogs.dp(context, value);
    }
}
