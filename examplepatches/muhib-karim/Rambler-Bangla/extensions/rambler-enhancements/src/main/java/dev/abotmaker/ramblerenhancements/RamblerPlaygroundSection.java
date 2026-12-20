package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.text.InputType;
import android.util.TypedValue;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.LongConsumer;

/** Interactive Live Dictation Playground &amp; Pipeline Stage Inspector ({@code SECTION_PLAYGROUND}). */
final class RamblerPlaygroundSection {
    static final int LAYOUT_PURE_BANGLA = 1, LAYOUT_MIXED_BANGLA = 2, LAYOUT_ENGLISH = 3;
    private static final long DEBOUNCE_DELAY_MS = 150L;
    private static final String MOCK_SEARCH_PKG = "com.android.chrome", MOCK_SEARCH_LABEL = "Chrome";
    private static final String SAMPLE_PURE_BANGLA = "ami ajke bazar theke panchsho taka diye bhalo am kinlam ar 100% khushi",
            SAMPLE_MIXED = "Amader client meeting ache ajke 5pm, please update send koro",
            SAMPLE_CONTEXT_LM = "আমার বারি ঢাকা আর আমি শবকিছু বুযে লিখতে পারি এবং মনচচে এখন ভালো হবে",
            SAMPLE_VOICE_SEND = "Meet me at 7pm, hit send.";
    private static final ExecutorService TRACE_EXECUTOR = Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r, "rambler-playground-trace"); t.setDaemon(true); return t; });

    static final class State {
        String inputText = ""; int layoutMode = LAYOUT_PURE_BANGLA; Boolean banglaDigitsPreview; boolean mockSearchField;
        final Set<String> manuallyToggledStages = new HashSet<>(); final AtomicInteger generation = new AtomicInteger(0); Runnable pendingDebounce;
    }

    private RamblerPlaygroundSection() {}

    static void build(Activity activity, LinearLayout container, State state, Handler mainHandler) {
        if (activity == null || container == null || state == null || mainHandler == null) return;
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(activity);
        if (state.banglaDigitsPreview == null) state.banglaDigitsPreview = GboardRamblerScriptFixSettings.isBanglaDigitsEnabled(activity);

        container.addView(RamblerUiFactory.text(activity, "Preview Rambler's full Bangla, ITN, punctuation, snippets, and find/replace pipeline live — stage by stage.",
                12f, pal.secondary, false), RamblerUiFactory.matchWrap(activity, 0, 10));
        container.addView(RamblerUiFactory.fieldLabel(activity, "Quick-test samples", pal), RamblerUiFactory.matchWrap(activity, 0, 6));
        TextView chipPure = pill(activity, "Pure Bangla", pal, false), chipMixed = pill(activity, "Mixed abc→বাংলা", pal, false),
                chipCtxLm = pill(activity, "Context LM", pal, false), chipVoiceSend = pill(activity, "Voice Send", pal, false);
        addPairRow(activity, container, chipPure, chipMixed, 6); addPairRow(activity, container, chipCtxLm, chipVoiceSend, 12);

        LinearLayout inCard = RamblerUiFactory.card(activity, 14, 10, false), inTop = RamblerUiFactory.rowCenter(activity);
        inTop.addView(RamblerUiFactory.fieldLabel(activity, "Sample dictated text", pal), RamblerUiFactory.weight1());
        TextView clearBtn = RamblerUiFactory.linkAction(activity, "Clear", 12f, pal.secondary, 8, 2, 2, 2, null); inTop.addView(clearBtn); inCard.addView(inTop);
        EditText inEdit = RamblerUiFactory.multiLineInput(activity, "Type or paste raw speech (e.g. ami ajke office jabo)…",
                state.inputText, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, 3, 6);
        inEdit.setBackground(null); inEdit.setGravity(Gravity.TOP | Gravity.START);
        inEdit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f); inEdit.setTextColor(pal.primary); inEdit.setHintTextColor(pal.secondary);
        inCard.addView(inEdit, RamblerUiFactory.matchWrap(activity, 6, 0)); container.addView(inCard, RamblerUiFactory.matchWrap(activity, 0, 12));

        container.addView(RamblerUiFactory.fieldLabel(activity, "Keyboard mode", pal), RamblerUiFactory.matchWrap(activity, 0, 6));
        LinearLayout modeRow = RamblerUiFactory.row(activity);
        TextView mPure = pill(activity, "Pure Bangla", pal, state.layoutMode == LAYOUT_PURE_BANGLA),
                mMixed = pill(activity, "Mixed abc→বাংলা", pal, state.layoutMode == LAYOUT_MIXED_BANGLA),
                mEn = pill(activity, "English (US)", pal, state.layoutMode == LAYOUT_ENGLISH);
        mPure.setContentDescription("Keyboard mode: Pure Bangla"); mMixed.setContentDescription("Keyboard mode: Mixed abc→বাংলা"); mEn.setContentDescription("Keyboard mode: English (US)");
        modeRow.addView(mPure, RamblerUiFactory.weight1(activity, 0, 3)); modeRow.addView(mMixed, RamblerUiFactory.weight1(activity, 3, 3)); modeRow.addView(mEn, RamblerUiFactory.weight1(activity, 3, 0));
        container.addView(modeRow, RamblerUiFactory.matchWrap(activity, 0, 8));

        TextView digitsBtn = pill(activity, digitsLabel(state.banglaDigitsPreview), pal, state.banglaDigitsPreview),
                searchBtn = pill(activity, searchLabel(state.mockSearchField), pal, state.mockSearchField);
        addPairRow(activity, container, digitsBtn, searchBtn, 12);

        LinearLayout outCard = RamblerUiFactory.card(activity, 14, 12, false), outHdr = RamblerUiFactory.rowCenter(activity);
        outHdr.addView(RamblerUiFactory.text(activity, "Final output", 13f, pal.primary, true), RamblerUiFactory.weight1());
        TextView actionPill = RamblerUiFactory.badgePill(activity, "", 10f, pal.accent, pal.selected, 7, 3),
                latencyPill = RamblerUiFactory.badgePill(activity, "— ms", 11f, pal.accent, pal.selected, 8, 3);
        actionPill.setVisibility(View.GONE); outHdr.addView(actionPill, RamblerUiFactory.wrap(activity, 0, 6)); outHdr.addView(latencyPill); outCard.addView(outHdr);

        TextView outText = RamblerUiFactory.text(activity, "Type above or tap a sample chip to inspect the pipeline.", 15f, pal.secondary, false);
        outText.setTextIsSelectable(true); outCard.addView(outText, RamblerUiFactory.matchWrap(activity, 8, 10));
        TextView promptView = RamblerUiFactory.text(activity, "", 11f, pal.secondary, false); promptView.setVisibility(View.GONE);
        outCard.addView(promptView, RamblerUiFactory.matchWrap(activity, 0, 8));
        TextView copyBtn = pill(activity, "Copy output", pal, false), fixLearnBtn = pill(activity, "Fix & Learn", pal, true);
        addPairRow(activity, outCard, copyBtn, fixLearnBtn, 0); container.addView(outCard, RamblerUiFactory.matchWrap(activity, 0, 14));

        TextView traceHdr = RamblerUiFactory.fieldLabel(activity, "Pipeline stages", pal);
        container.addView(traceHdr, RamblerUiFactory.matchWrap(activity, 0, 6));
        LinearLayout stagesBox = RamblerUiFactory.col(activity); container.addView(stagesBox, RamblerUiFactory.matchWrap());

        String[] lastFinal = {""};
        Runnable sync = () -> {
            stylePill(activity, mPure, pal, state.layoutMode == LAYOUT_PURE_BANGLA); stylePill(activity, mMixed, pal, state.layoutMode == LAYOUT_MIXED_BANGLA);
            stylePill(activity, mEn, pal, state.layoutMode == LAYOUT_ENGLISH);
            digitsBtn.setText(digitsLabel(state.banglaDigitsPreview)); stylePill(activity, digitsBtn, pal, state.banglaDigitsPreview);
            searchBtn.setText(searchLabel(state.mockSearchField)); stylePill(activity, searchBtn, pal, state.mockSearchField);
        };
        LongConsumer schedule = delayMs -> {
            if (state.pendingDebounce != null) { mainHandler.removeCallbacks(state.pendingDebounce); state.pendingDebounce = null; }
            int gen = state.generation.incrementAndGet(); String snap = state.inputText == null ? "" : state.inputText;
            if (snap.trim().isEmpty()) {
                lastFinal[0] = ""; latencyPill.setText("0.00 ms"); actionPill.setVisibility(View.GONE); promptView.setVisibility(View.GONE);
                outText.setText("Type above or tap a sample chip to inspect the pipeline."); outText.setTextColor(pal.secondary); traceHdr.setText("Pipeline stages"); stagesBox.removeAllViews(); return;
            }
            int lSnap = state.layoutMode; boolean dSnap = state.banglaDigitsPreview, sSnap = state.mockSearchField;
            Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
            Runnable task = () -> TRACE_EXECUTOR.execute(() -> {
                if (gen != state.generation.get()) return;
                RamblerTextPipeline.PipelineTrace tr = null; Throwable err = null;
                try { tr = RamblerTextPipeline.traceTransform(appCtx, snap, lSnap, dSnap, sSnap ? MOCK_SEARCH_PKG : "", sSnap); } catch (Throwable t) { err = t; }
                RamblerTextPipeline.PipelineTrace res = tr; Throwable rErr = err;
                mainHandler.post(() -> {
                    if (gen != state.generation.get() || !RamblerUiFactory.isUsable(activity) || stagesBox.getParent() == null) return;
                    if (rErr != null || res == null) {
                        lastFinal[0] = snap; latencyPill.setText("error"); actionPill.setVisibility(View.GONE); promptView.setVisibility(View.GONE);
                        outText.setText(snap); outText.setTextColor(pal.primary); traceHdr.setText("Pipeline stages (unavailable)"); stagesBox.removeAllViews(); return;
                    }
                    String f = res.finalText == null ? "" : res.finalText; lastFinal[0] = f;
                    outText.setText(f.isEmpty() ? "(empty output)" : f); outText.setTextColor(f.isEmpty() ? pal.secondary : pal.primary);
                    latencyPill.setText(formatLatencyMs(res.totalLatencyUs));
                    String act = formatMatchedAction(res.matchedAction);
                    actionPill.setVisibility(act.isEmpty() ? View.GONE : View.VISIBLE); if (!act.isEmpty()) actionPill.setText(act);
                    String p = res.effectivePromptPreview;
                    if (p != null && !p.trim().isEmpty()) { promptView.setText("Prompt policy: " + p.trim()); promptView.setVisibility(View.VISIBLE); } else promptView.setVisibility(View.GONE);
                    renderSteps(activity, pal, stagesBox, traceHdr, res.steps, state);
                });
            });
            state.pendingDebounce = task; if (delayMs <= 0L) mainHandler.post(task); else mainHandler.postDelayed(task, delayMs);
        };

        bindSample(chipPure, state, LAYOUT_PURE_BANGLA, true, SAMPLE_PURE_BANGLA, inEdit, sync, schedule);
        bindSample(chipMixed, state, LAYOUT_MIXED_BANGLA, false, SAMPLE_MIXED, inEdit, sync, schedule);
        bindSample(chipCtxLm, state, LAYOUT_PURE_BANGLA, true, SAMPLE_CONTEXT_LM, inEdit, sync, schedule);
        bindSample(chipVoiceSend, state, LAYOUT_MIXED_BANGLA, false, SAMPLE_VOICE_SEND, inEdit, sync, schedule);
        clearBtn.setOnClickListener(v -> { state.inputText = ""; inEdit.setText(""); schedule.accept(0L); });
        mPure.setOnClickListener(v -> { state.layoutMode = LAYOUT_PURE_BANGLA; sync.run(); schedule.accept(0L); });
        mMixed.setOnClickListener(v -> { state.layoutMode = LAYOUT_MIXED_BANGLA; sync.run(); schedule.accept(0L); });
        mEn.setOnClickListener(v -> { state.layoutMode = LAYOUT_ENGLISH; sync.run(); schedule.accept(0L); });
        digitsBtn.setOnClickListener(v -> { state.banglaDigitsPreview = !state.banglaDigitsPreview; sync.run(); schedule.accept(0L); });
        searchBtn.setOnClickListener(v -> { state.mockSearchField = !state.mockSearchField; sync.run(); schedule.accept(0L); });
        copyBtn.setOnClickListener(v -> {
            if (lastFinal[0] == null || lastFinal[0].isEmpty()) { Toast.makeText(activity, "Nothing to copy yet.", Toast.LENGTH_SHORT).show(); return; }
            RamblerProductivityDialogs.copyToClipboard(activity, lastFinal[0]); Toast.makeText(activity, "Copied output to clipboard.", Toast.LENGTH_SHORT).show();
        });
        fixLearnBtn.setOnClickListener(v -> {
            String target = (lastFinal[0] != null && !lastFinal[0].trim().isEmpty()) ? lastFinal[0] : (state.inputText == null ? "" : state.inputText);
            if (target.trim().isEmpty()) { Toast.makeText(activity, "Enter sample text first to Fix & Learn.", Toast.LENGTH_SHORT).show(); return; }
            RamblerFixAndLearnDialog.showForText(activity, target, state.mockSearchField ? MOCK_SEARCH_PKG : "", state.mockSearchField ? MOCK_SEARCH_LABEL : "", null, () -> schedule.accept(0L));
        });
        RamblerUiFactory.onTextChanged(inEdit, u -> { if (!u.equals(state.inputText)) { state.inputText = u; schedule.accept(DEBOUNCE_DELAY_MS); } });
        sync.run(); if (state.inputText != null && !state.inputText.trim().isEmpty()) schedule.accept(0L);
    }

    private static void bindSample(TextView chip, State state, int mode, boolean bnDig, String s, EditText edit, Runnable sync, LongConsumer sched) {
        chip.setOnClickListener(v -> { state.layoutMode = mode; state.banglaDigitsPreview = bnDig; state.mockSearchField = false; state.inputText = s; sync.run(); edit.setText(s); edit.setSelection(s.length()); sched.accept(0L); });
    }
    private static void addPairRow(Context ctx, LinearLayout parent, View l, View r, int bottomDp) {
        LinearLayout row = RamblerUiFactory.row(ctx); row.addView(l, RamblerUiFactory.weight1(ctx, 0, 4)); row.addView(r, RamblerUiFactory.weight1(ctx, 4, 0));
        parent.addView(row, RamblerUiFactory.matchWrap(ctx, 0, bottomDp));
    }

    private static void renderSteps(Activity activity, RamblerWaveformDialogs.Palette pal, LinearLayout stagesBox, TextView traceHdr, List<RamblerTextPipeline.StageStep> steps, State state) {
        stagesBox.removeAllViews();
        if (steps == null || steps.isEmpty()) { traceHdr.setText("Pipeline stages (0)"); return; }
        int changed = 0; for (RamblerTextPipeline.StageStep s : steps) if (s != null && s.changed) changed++;
        traceHdr.setText(String.format(Locale.US, "Pipeline stages (%d changed / %d total)", changed, steps.size()));
        boolean rtl = activity.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        for (int i = 0; i < steps.size(); i++) {
            RamblerTextPipeline.StageStep st = steps.get(i); if (st == null) continue;
            String key = (st.stage == null ? ("step_" + i) : st.stage) + "#" + i; boolean defExp = st.changed;
            boolean[] exp = {state.manuallyToggledStages.contains(key) != defExp};
            LinearLayout card = RamblerUiFactory.col(activity, 13, 10, 13, 10), top = RamblerUiFactory.rowCenter(activity);
            card.setBackground(RamblerUiFactory.rippleBg(activity, st.changed ? pal.selected : pal.surface, 14, 1, st.changed ? pal.accent : pal.stroke, pal.pressed));
            card.setClickable(true); card.setFocusable(true);
            top.addView(RamblerUiFactory.badgePill(activity, st.changed ? "CHANGED" : "PASS", 9f, st.changed ? pal.accent : pal.secondary, st.changed ? pal.selected : pal.surfaceAlt, 6, 2), RamblerUiFactory.wrap(activity, 0, 8));
            top.addView(RamblerUiFactory.text(activity, (i + 1) + ". " + (st.stage == null ? "Stage" : st.stage), 13f, st.changed ? pal.primary : pal.secondary, st.changed), RamblerUiFactory.weight1());
            top.addView(RamblerUiFactory.text(activity, formatMicros(st.durationUs), 11f, pal.secondary, false), RamblerUiFactory.wrap(activity, 6, 6));
            TextView chev = RamblerUiFactory.text(activity, exp[0] ? "▾" : (rtl ? "◂" : "▸"), 13f, pal.secondary, false); top.addView(chev); card.addView(top);
            if (st.note != null && !st.note.trim().isEmpty()) card.addView(RamblerUiFactory.text(activity, st.note.trim(), 11f, pal.secondary, false), RamblerUiFactory.matchWrap(activity, 3, 0));
            LinearLayout diff = RamblerUiFactory.col(activity, 10, 7, 10, 7); diff.setBackground(RamblerUiFactory.roundedBg(activity, pal.surfaceAlt, 10));
            diff.addView(RamblerUiFactory.text(activity, "In:  " + (st.input == null ? "" : st.input), 12f, pal.secondary, false));
            diff.addView(RamblerUiFactory.text(activity, "Out: " + (st.output == null ? "" : st.output), 12f, st.changed ? pal.primary : pal.secondary, st.changed), RamblerUiFactory.matchWrap(activity, 3, 0));
            diff.setVisibility(exp[0] ? View.VISIBLE : View.GONE); card.addView(diff, RamblerUiFactory.matchWrap(activity, 7, 0));
            card.setOnClickListener(v -> { exp[0] = !exp[0]; if (exp[0] == defExp) state.manuallyToggledStages.remove(key); else state.manuallyToggledStages.add(key); diff.setVisibility(exp[0] ? View.VISIBLE : View.GONE); chev.setText(exp[0] ? "▾" : (rtl ? "◂" : "▸")); });
            stagesBox.addView(card, RamblerUiFactory.matchWrap(activity, 0, 7));
        }
    }

    static String formatLatencyMs(long us) { double ms = Math.max(0L, us) / 1000.0; return String.format(Locale.US, ms < 10.0 ? "%.2f ms" : "%.1f ms", ms); }
    static String formatMicros(long us) { long s = Math.max(0L, us); return s < 1000L ? (s + " µs") : String.format(Locale.US, "%.2f ms", s / 1000.0); }
    static String formatMatchedAction(Object act) {
        if (act == null) return "";
        if (act instanceof Number num) return switch (num.intValue()) { case EditorInfo.IME_ACTION_SEND -> "Triggers SEND"; case EditorInfo.IME_ACTION_SEARCH -> "Triggers SEARCH"; case EditorInfo.IME_ACTION_GO -> "Triggers GO"; case 0 -> ""; default -> "IME action " + num.intValue(); };
        String t = act.toString().trim(); return (t.isEmpty() || "0".equals(t) || "none".equalsIgnoreCase(t)) ? "" : t;
    }
    private static String digitsLabel(boolean on) { return on ? "বাংলা digits (০-৯): ON" : "বাংলা digits (০-৯): OFF"; }
    private static String searchLabel(boolean on) { return on ? "Mock search bar: ON" : "Mock search bar: OFF"; }
    private static TextView pill(Context ctx, String l, RamblerWaveformDialogs.Palette pal, boolean sel) { return RamblerUiFactory.chipButton(ctx, l, pal, sel, 12, pal.surface, 10, 8); }
    private static void stylePill(Context ctx, TextView b, RamblerWaveformDialogs.Palette pal, boolean sel) { RamblerUiFactory.styleSelectableChip(ctx, b, pal, sel, 12, pal.surface); }
}
