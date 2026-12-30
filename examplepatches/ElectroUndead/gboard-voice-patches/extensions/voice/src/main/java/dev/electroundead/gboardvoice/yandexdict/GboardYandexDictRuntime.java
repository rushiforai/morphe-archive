package dev.electroundead.gboardvoice.yandexdict;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Runtime suggestion strip overlay powered by an external YDIC v1 dictionary
 * (converted from Yandex Max / FUTO AOSP v403).
 *
 * Non-invasive: never blocks Gboard input events or interferes with swipe/autocorrect.
 * Shows up to 3 clickable pill suggestions in the top candidates area when typing Cyrillic.
 */
public final class GboardYandexDictRuntime {
    private static final String STRIP_TAG = "gboard_yandex_dict_strip_overlay";
    private static final int MAX_SUGGESTIONS = 3;
    private static final long REFRESH_DEBOUNCE_MS = 28L;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final ExecutorService LOADER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "yandex-dict-loader");
        t.setDaemon(true);
        return t;
    });

    private static volatile WeakReference<InputMethodService> activeServiceRef = new WeakReference<>(null);
    private static volatile WeakReference<ViewGroup> candidatesHostRef = new WeakReference<>(null);
    private static volatile YandexDictEngine engine;
    private static volatile String lastLoadError;
    private static volatile boolean passwordFieldActive;
    private static volatile boolean cyrillicContextActive;
    private static volatile String dismissedForText;
    private static volatile String lastRenderedText;
    private static final int STRIP_CORRECTION_MIN_SCORE = 10000;
    private static final Map<View, Float> HIDDEN_SIBLING_ALPHAS = new WeakHashMap<>();
    private static final Set<View> HIDDEN_CANDIDATE_VIEWS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> HIDDEN_LEAF_CANDIDATES = Collections.newSetFromMap(new WeakHashMap<>());
    private static volatile WeakReference<Object> accessPointsManagerRef = new WeakReference<>(null);
    private static final AtomicBoolean LOADING = new AtomicBoolean(false);

    private static final Runnable REFRESH_RUNNABLE = GboardYandexDictRuntime::refreshSuggestions;

    private GboardYandexDictRuntime() {
    }

    public static YandexDictEngine getLoadedEngine() {
        return engine;
    }

    public static String getLastLoadError() {
        return lastLoadError;
    }

    public static void registerAccessPointsManager(Object manager) {
        if (manager == null) return;
        accessPointsManagerRef = new WeakReference<>(manager);
    }

    public static void onSettingChanged(Context context, boolean enabled) {
        if (!enabled) {
            hideStrip(false);
            return;
        }
        reloadAsync(context);
        scheduleRefresh();
    }

    public static void onHideStockSettingChanged() {
        scheduleRefresh();
    }

    public static void reloadAsync(Context context) {
        if (context == null) return;
        final Context appCtx = context.getApplicationContext();
        if (!LOADING.compareAndSet(false, true)) {
            return;
        }
        LOADER.execute(() -> {
            try {
                File f = GboardYandexDictSettings.resolveActiveDictFile(appCtx);
                if (f == null) {
                    engine = null;
                    lastLoadError = "Файл yandex_max_ru.ydic не найден";
                    return;
                }
                engine = YandexDictEngine.openFile(f);
                lastLoadError = null;
            } catch (Throwable t) {
                engine = null;
                lastLoadError = t.getMessage();
            } finally {
                LOADING.set(false);
                MAIN_HANDLER.post(GboardYandexDictRuntime::refreshSuggestions);
            }
        });
    }

    public static void onInputSessionStarted(Object inputMethodService, EditorInfo editorInfo) {
        if (inputMethodService instanceof InputMethodService ims) {
            activeServiceRef = new WeakReference<>(ims);
            if (engine == null && GboardYandexDictSettings.isEnabled(ims)) {
                reloadAsync(ims);
            }
        }
        clearCorrectionUndo();
        dismissedForText = null;
        cyrillicContextActive = false;
        passwordFieldActive = isPasswordEditor(editorInfo);
        if (passwordFieldActive) {
            hideStrip(false);
        } else {
            scheduleRefresh();
        }
    }

    public static void onSoftKeyBound(View softKeyView) {
        if (softKeyView == null) return;
        ViewGroup host = findCandidatesAreaHost(softKeyView);
        if (host != null) {
            candidatesHostRef = new WeakReference<>(host);
            if (isHideStockActive(softKeyView.getContext())) {
                scheduleRefresh();
            }
        } else if (hasTagContaining(softKeyView, ".for-candidate-key")
                || hasTagContaining(softKeyView, ".candidates-area")) {
            softKeyView.post(() -> {
                ViewGroup h = findCandidatesAreaHost(softKeyView);
                if (h != null) {
                    candidatesHostRef = new WeakReference<>(h);
                    scheduleRefresh();
                }
            });
        }
        // Directly hide newly bound candidate keys only while typing in a Cyrillic context
        // so English/Latin stock suggestions stay visible instead of leaving an empty bar.
        if (hasTagContaining(softKeyView, ".for-candidate-key")) {
            if (cyrillicContextActive && isHideStockActive(softKeyView.getContext())) {
                HIDDEN_LEAF_CANDIDATES.add(softKeyView);
                softKeyView.setAlpha(0f);
                softKeyView.setVisibility(View.INVISIBLE);
            } else if (HIDDEN_LEAF_CANDIDATES.remove(softKeyView)) {
                softKeyView.setAlpha(1f);
                softKeyView.setVisibility(View.VISIBLE);
            }
        }
    }

    private static boolean isHideStockActive(Context context) {
        return !passwordFieldActive
                && context != null
                && GboardYandexDictSettings.isEnabled(context)
                && GboardYandexDictSettings.isHideStockSuggestions(context);
    }

    public static void onInputEvent(Object service) {
        if (service instanceof InputMethodService ims) {
            activeServiceRef = new WeakReference<>(ims);
            if (engine == null && GboardYandexDictSettings.isEnabled(ims)) {
                reloadAsync(ims);
            }
        }
        scheduleRefresh();
    }

    private static final int AUTOCORRECT_MIN_SCORE = 13000;
    private static final long AUTOCORRECT_UNDO_WINDOW_MS = 5000L;
    private static String lastCorrectedText;
    private static String lastCorrectionOriginal;
    private static long lastCorrectionTimeMs;

    /**
     * Autocorrect on space / punctuation: replaces an unknown trailing Cyrillic word with the
     * best dictionary candidate. Backspace right after a correction restores the typed word.
     * Returns true when the key event was consumed.
     */
    public static boolean maybeHandleInputEvent(
            InputMethodService service, boolean backspace, String trigger, boolean typed) {
        if (service == null || passwordFieldActive || !GboardYandexDictSettings.isEnabled(service)
                || !GboardYandexDictSettings.isAutocorrectEnabled(service)) return false;
        InputConnection ic = service.getCurrentInputConnection();
        if (ic == null) return false;
        if (backspace) return maybeUndoCorrection(ic);
        if (trigger == null) {
            if (typed) clearCorrectionUndo();
            return false;
        }
        if (!" ".equals(trigger)) return false;
        YandexDictEngine eng = engine;
        if (eng == null) {
            return false;
        }
        CharSequence before = ic.getTextBeforeCursor(48, 0);
        if (before == null || before.length() == 0) {
            return false;
        }
        String text = before.toString();
        String word = extractTrailingCyrillicWord(text);
        if (word == null || word.length() < 3 || word.indexOf('-') >= 0) {
            return false;
        }
        if (word.length() > 1 && Character.isUpperCase(word.charAt(1))) {
            return false;
        }
        String correction;
        try {
            correction = eng.findCorrection(word, AUTOCORRECT_MIN_SCORE);
        } catch (Throwable t) {
            return false;
        }
        if (correction == null || correction.equalsIgnoreCase(word)) {
            return false;
        }
        correction = matchFirstCharCase(word, correction);
        String committed = correction + trigger;
        ic.beginBatchEdit();
        try {
            ic.finishComposingText();
            ic.deleteSurroundingText(word.length(), 0);
            ic.commitText(committed, 1);
        } finally {
            ic.endBatchEdit();
        }
        lastCorrectedText = committed;
        lastCorrectionOriginal = word + trigger;
        lastCorrectionTimeMs = android.os.SystemClock.uptimeMillis();
        activeServiceRef = new WeakReference<>(service);
        scheduleRefresh();
        return true;
    }

    private static boolean maybeUndoCorrection(InputConnection ic) {
        String corrected = lastCorrectedText;
        String original = lastCorrectionOriginal;
        long at = lastCorrectionTimeMs;
        clearCorrectionUndo();
        if (corrected == null || original == null
                || android.os.SystemClock.uptimeMillis() - at > AUTOCORRECT_UNDO_WINDOW_MS) {
            return false;
        }
        CharSequence before = ic.getTextBeforeCursor(corrected.length(), 0);
        if (before == null || !corrected.contentEquals(before)) {
            return false;
        }
        ic.beginBatchEdit();
        try {
            ic.finishComposingText();
            ic.deleteSurroundingText(corrected.length(), 0);
            ic.commitText(original, 1);
        } finally {
            ic.endBatchEdit();
        }
        scheduleRefresh();
        return true;
    }

    private static void clearCorrectionUndo() {
        lastCorrectedText = null;
        lastCorrectionOriginal = null;
    }

    private static void scheduleRefresh() {
        MAIN_HANDLER.removeCallbacks(REFRESH_RUNNABLE);
        MAIN_HANDLER.postDelayed(REFRESH_RUNNABLE, REFRESH_DEBOUNCE_MS);
    }

    public static void refreshSuggestions() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN_HANDLER.post(GboardYandexDictRuntime::refreshSuggestions);
            return;
        }
        InputMethodService service = activeServiceRef.get();
        ViewGroup host = candidatesHostRef.get();
        if (service == null || host == null || !host.isAttachedToWindow() || passwordFieldActive) {
            hideStrip(false);
            return;
        }
        if (!GboardYandexDictSettings.isEnabled(service)) {
            hideStrip(false);
            return;
        }
        YandexDictEngine eng = engine;
        if (eng == null) {
            reloadAsync(service);
            hideStrip();
            return;
        }
        InputConnection ic = service.getCurrentInputConnection();
        if (ic == null) {
            hideStrip();
            return;
        }
        CharSequence before;
        try {
            before = ic.getTextBeforeCursor(48, 0);
        } catch (Throwable ignored) {
            hideStrip();
            return;
        }
        if (before == null || before.length() == 0) {
            cyrillicContextActive = false;
            hideStrip(false);
            return;
        }
        String text = before.toString();
        boolean cyrillic = YandexDictSiblingPolicy.isCyrillicInputContext(text);
        cyrillicContextActive = cyrillic;
        if (!cyrillic) {
            hideStrip(false);
            return;
        }
        if (text.equals(dismissedForText)) {
            boolean keepHidden = YandexDictSiblingPolicy.shouldKeepStockHiddenOnDismiss(
                    isHideStockActive(service));
            cyrillicContextActive = keepHidden;
            hideStrip(keepHidden, keepHidden);
            return;
        }
        dismissedForText = null;
        lastRenderedText = text;
        String trailingWord = extractTrailingCyrillicWord(text);
        if (trailingWord != null && trailingWord.length() >= 1) {
            List<String> completions = eng.lookupSuggestions(
                    trailingWord, MAX_SUGGESTIONS, STRIP_CORRECTION_MIN_SCORE);
            if (!completions.isEmpty()) {
                showStrip(service, host, trailingWord, completions, false);
                return;
            }
            hideStrip();
            return;
        }
        // If user just typed an inline space after a Cyrillic word, offer trigram + bigram next-word predictions
        if (YandexDictSiblingPolicy.isInlineSpace(text.charAt(text.length() - 1))
                && eng.getBigramContextCount() > 0) {
            String trimmed = text.trim();
            String prev1 = extractTrailingCyrillicWord(trimmed);
            if (prev1 != null && !prev1.isEmpty()) {
                List<String> next = new ArrayList<>(MAX_SUGGESTIONS);
                int prev1Start = trimmed.length() - prev1.length();
                if (prev1Start > 0) {
                    String beforePrev1 = trimmed.substring(0, prev1Start).trim();
                    String prev2 = extractTrailingCyrillicWord(beforePrev1);
                    if (prev2 != null && !prev2.isEmpty()) {
                        next.addAll(eng.lookupNext(prev2 + " " + prev1, MAX_SUGGESTIONS));
                    }
                }
                if (next.size() < MAX_SUGGESTIONS) {
                    for (String cand : eng.lookupNext(prev1, MAX_SUGGESTIONS)) {
                        if (!next.contains(cand)) {
                            next.add(cand);
                            if (next.size() >= MAX_SUGGESTIONS) {
                                break;
                            }
                        }
                    }
                }
                if (!next.isEmpty()) {
                    showStrip(service, host, prev1, next, true);
                    return;
                }
            }
        }
        hideStrip();
    }

    private static void showStrip(
            InputMethodService service,
            ViewGroup host,
            String triggerWord,
            List<String> words,
            boolean isNextWord) {
        ViewGroup parent = (host instanceof FrameLayout)
                ? host
                : (host.getParent() instanceof ViewGroup p ? p : null);
        if (parent == null) return;

        LinearLayout strip = findStrip(parent);
        if (strip == null) {
            strip = new LinearLayout(service);
            strip.setTag(STRIP_TAG);
            strip.setClickable(true);
            strip.setFocusable(false);
            strip.setOrientation(LinearLayout.HORIZONTAL);
            strip.setGravity(Gravity.CENTER_VERTICAL | Gravity.CENTER_HORIZONTAL);
            int padH = dp(service, 6);
            int padV = dp(service, 3);
            strip.setPadding(padH, padV, padH, padV);
            if (parent instanceof FrameLayout) {
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        Gravity.CENTER);
                parent.addView(strip, lp);
            } else {
                parent.addView(strip, new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
            }
        }

        boolean dark = isDarkTheme(service, host);
        strip.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        strip.removeAllViews();

        List<String> renderWords = new ArrayList<>(words);
        for (int i = 0; i < renderWords.size(); i++) {
            final String candidate = renderWords.get(i);
            final String display = isNextWord ? candidate : matchFirstCharCase(triggerWord, candidate);
            TextView pill = new TextView(service);
            pill.setText(display);
            pill.setMaxLines(1);
            pill.setEllipsize(TextUtils.TruncateAt.END);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                pill.setAutoSizeTextTypeUniformWithConfiguration(
                        9, 15, 1, TypedValue.COMPLEX_UNIT_SP);
            }
            pill.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            pill.setGravity(Gravity.CENTER);
            pill.setTextColor(dark ? 0xFFE8EAED : 0xFF1F2329);
            pill.setPadding(dp(service, 6), dp(service, 3), dp(service, 6), dp(service, 3));

            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(dp(service, 14));
            bg.setColor(dark ? 0xFF2D3139 : 0xFFFFFFFF);
            bg.setStroke(dp(service, 1), dark ? 0x33FFFFFF : 0x22000000);
            pill.setBackground(bg);

            float weight = Math.max(1f, Math.min(2.2f, display.length() / 6f));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, weight);
            lp.leftMargin = dp(service, 2);
            lp.rightMargin = dp(service, 2);
            pill.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                commitCandidate(service, triggerWord, display, isNextWord);
            });
            strip.addView(pill, lp);
        }

        TextView closeBtn = new TextView(service);
        closeBtn.setText("\u00D7");
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setTextColor(dark ? 0xAAFFFFFF : 0x99000000);
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(
                dp(service, 28), ViewGroup.LayoutParams.MATCH_PARENT);
        closeLp.leftMargin = dp(service, 2);
        closeBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            dismissedForText = lastRenderedText;
            boolean keepHidden = YandexDictSiblingPolicy.shouldKeepStockHiddenOnDismiss(
                    isHideStockActive(service));
            cyrillicContextActive = keepHidden;
            hideStrip(keepHidden, keepHidden);
        });
        strip.addView(closeBtn, closeLp);

        strip.setVisibility(View.VISIBLE);
        setSiblingsHidden(parent, strip, true, false);
        strip.bringToFront();
    }

    private static void commitCandidate(
            InputMethodService service, String triggerWord, String word, boolean isNextWord) {
        InputConnection ic = service.getCurrentInputConnection();
        if (ic == null) return;
        try {
            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                if (!isNextWord && triggerWord != null && !triggerWord.isEmpty()) {
                    ic.deleteSurroundingText(triggerWord.length(), 0);
                }
                ic.commitText(word + " ", 1);
            } finally {
                ic.endBatchEdit();
            }
        } catch (Throwable ignored) {
        }
        hideStrip(isHideStockActive(service), false);
        scheduleRefresh();
    }

    private static void hideStrip() {
        InputMethodService service = activeServiceRef.get();
        boolean keepHidden = !passwordFieldActive
                && cyrillicContextActive
                && service != null
                && GboardYandexDictSettings.isEnabled(service)
                && GboardYandexDictSettings.isHideStockSuggestions(service);
        hideStrip(keepHidden, keepHidden);
    }

    private static void hideStrip(boolean keepStockHidden) {
        hideStrip(keepStockHidden, keepStockHidden);
    }

    private static void hideStrip(boolean keepStockHidden, boolean revealToolbar) {
        ViewGroup host = candidatesHostRef.get();
        ViewGroup parent = null;
        if (host != null) {
            parent = (host instanceof FrameLayout)
                    ? host
                    : (host.getParent() instanceof ViewGroup p ? p : null);
        }
        LinearLayout strip = parent != null ? findStrip(parent) : null;
        if (strip != null) {
            strip.setVisibility(View.GONE);
        }
        setSiblingsHidden(parent, strip, keepStockHidden, revealToolbar);
    }



    private static void setSiblingsHidden(
            ViewGroup parent, View exclude, boolean keepStockHidden, boolean revealToolbar) {
        boolean stripVisible = exclude != null && exclude.getVisibility() == View.VISIBLE;
        if (parent != null) {
            for (int i = 0; i < parent.getChildCount(); i++) {
                View child = parent.getChildAt(i);
                if (child == exclude) continue;
                boolean isCandidate = isStockCandidateHolder(child);
                YandexDictSiblingPolicy.Action action = YandexDictSiblingPolicy.resolve(stripVisible, keepStockHidden, isCandidate);
                applySiblingAction(child, action);
                if (!stripVisible && !isCandidate && child instanceof ViewGroup vg) {
                    if (keepStockHidden) {
                        hideLeafCandidateKeys(vg);
                    } else {
                        restoreCandidateChildren(vg);
                    }
                }
            }
        }
        if (!stripVisible) {
            // Restore alpha on all previously dimmed views even if parent changed or detached.
            // Never call setVisibility() on candidate holders (breaks suppressedSiblingId).
            Iterator<Map.Entry<View, Float>> it = HIDDEN_SIBLING_ALPHAS.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<View, Float> entry = it.next();
                View view = entry.getKey();
                if (view == null || view == exclude) {
                    it.remove();
                    continue;
                }
                if (keepStockHidden && isStockCandidateHolder(view)) {
                    continue;
                }
                Float saved = entry.getValue();
                view.setAlpha(saved != null && saved > 0f ? saved : 1f);
                it.remove();
            }
            if (!keepStockHidden) {
                Iterator<View> cit = HIDDEN_CANDIDATE_VIEWS.iterator();
                while (cit.hasNext()) {
                    View view = cit.next();
                    cit.remove();
                    if (view == null || view == exclude) continue;
                    view.setAlpha(1f);
                    if (view instanceof ViewGroup vg) {
                        restoreCandidateChildren(vg);
                    }
                }
                Iterator<View> lit = HIDDEN_LEAF_CANDIDATES.iterator();
                while (lit.hasNext()) {
                    View leaf = lit.next();
                    lit.remove();
                    if (leaf == null || leaf == exclude) continue;
                    leaf.setAlpha(1f);
                    leaf.setVisibility(View.VISIBLE);
                }
            }
            if (revealToolbar
                    && YandexDictSiblingPolicy.shouldRevealToolbar(false, keepStockHidden)
                    && hasVisibleStockCandidateHolder(parent)) {
                revealNativeAccessPointsBar();
            }
        }
    }

    static boolean revealNativeAccessPointsBar() {
        return YandexDictSiblingPolicy.invokeNativeAccessPointsShowBar(accessPointsManagerRef.get());
    }

    private static boolean hasVisibleStockCandidateHolder(ViewGroup parent) {
        if (parent == null) return false;
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (isStockCandidateHolder(child) && child.getVisibility() == View.VISIBLE) {
                return true;
            }
        }
        return false;
    }

    private static void hideLeafCandidateKeys(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (hasTagContaining(child, ".for-candidate-key")) {
                HIDDEN_LEAF_CANDIDATES.add(child);
                child.setAlpha(0f);
                child.setVisibility(View.INVISIBLE);
            } else if (child instanceof ViewGroup nested) {
                hideLeafCandidateKeys(nested);
            }
        }
    }

    private static void applySiblingAction(View child, YandexDictSiblingPolicy.Action action) {
        switch (action) {
            case DIM_NON_CANDIDATE -> {
                if (!HIDDEN_SIBLING_ALPHAS.containsKey(child)) {
                    float orig = child.getAlpha();
                    HIDDEN_SIBLING_ALPHAS.put(child, orig > 0f ? orig : 1f);
                }
                child.setAlpha(0f);
            }
            case DIM_CANDIDATE_ONLY -> {
                // Only dim the candidate holder via alpha (never call setVisibility on it so
                // ManagedFrameLayout's suppressedSiblingId on AccessPointsBar stays intact),
                // and hide individual leaf `.for-candidate-key` views inside it so they don't eat taps.
                if (!HIDDEN_SIBLING_ALPHAS.containsKey(child)) {
                    float orig = child.getAlpha();
                    HIDDEN_SIBLING_ALPHAS.put(child, orig > 0f ? orig : 1f);
                }
                HIDDEN_CANDIDATE_VIEWS.add(child);
                child.setAlpha(0f);
                if (child instanceof ViewGroup vg) {
                    hideLeafCandidateKeys(vg);
                }
            }
            case RESTORE_NON_CANDIDATE -> {
                Float saved = HIDDEN_SIBLING_ALPHAS.remove(child);
                if (saved != null) {
                    child.setAlpha(saved > 0f ? saved : 1f);
                }
            }
            case RESTORE_CANDIDATE -> {
                Float saved = HIDDEN_SIBLING_ALPHAS.remove(child);
                HIDDEN_CANDIDATE_VIEWS.remove(child);
                child.setAlpha(saved != null && saved > 0f ? saved : 1f);
                if (child instanceof ViewGroup vg) {
                    restoreCandidateChildren(vg);
                }
            }
        }
    }

    private static boolean isStockCandidateHolder(View view) {
        if (view == null) return false;
        String cls = view.getClass().getSimpleName();
        Object rawTag = view.getTag();
        String tag = rawTag instanceof String str ? str : null;
        String idEntry = null;
        try {
            if (view.getId() != View.NO_ID) {
                idEntry = view.getResources().getResourceEntryName(view.getId());
            }
        } catch (Throwable ignored) {
        }
        return YandexDictSiblingPolicy.isStrictStockCandidate(
                cls, tag, idEntry, containsAccessPointsView(view, 4));
    }

    private static boolean containsAccessPointsView(View view, int depth) {
        if (view == null || depth < 0) return false;
        String cls = view.getClass().getSimpleName();
        if (cls != null && cls.contains("AccessPoints")) {
            return true;
        }
        if (hasTagContaining(view, ".access-point") || hasTagContaining(view, ".for-access-point")) {
            return true;
        }
        if (depth > 0 && view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (containsAccessPointsView(vg.getChildAt(i), depth - 1)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void restoreCandidateChildren(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (hasTagContaining(child, ".for-candidate-key")) {
                HIDDEN_LEAF_CANDIDATES.remove(child);
                child.setAlpha(1f);
                child.setVisibility(View.VISIBLE);
            } else if (child instanceof ViewGroup nested) {
                restoreCandidateChildren(nested);
            }
        }
    }

    private static LinearLayout findStrip(ViewGroup parent) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child instanceof LinearLayout ll && STRIP_TAG.equals(ll.getTag())) {
                return ll;
            }
        }
        return null;
    }

    static String extractTrailingCyrillicWord(String text) {
        if (text == null || text.isEmpty()) return null;
        int end = text.length();
        int start = end;
        while (start > 0 && isCyrillicWordChar(text.charAt(start - 1))) {
            start--;
        }
        if (start == end) return null;
        return text.substring(start, end);
    }

    private static boolean isCyrillicWordChar(char c) {
        return (c >= 'а' && c <= 'я')
                || (c >= 'А' && c <= 'Я')
                || c == 'ё' || c == 'Ё' || c == '-';
    }

    private static String matchFirstCharCase(String trigger, String word) {
        if (trigger != null && !trigger.isEmpty() && Character.isUpperCase(trigger.charAt(0))
                && !word.isEmpty()) {
            return Character.toUpperCase(word.charAt(0)) + word.substring(1);
        }
        return word;
    }

    private static ViewGroup findCandidatesAreaHost(View softKeyView) {
        boolean isCandidate = hasTagContaining(softKeyView, ".for-candidate-key")
                || hasTagContaining(softKeyView, ".candidates-area");
        boolean isAccessPoint = hasTagContaining(softKeyView, ".access-point")
                || hasTagContaining(softKeyView, ".for-access-point");
        View current = softKeyView;
        ViewGroup candidateContainer = null;
        for (int depth = 0; depth < 6 && current != null; depth++) {
            if (current.getParent() instanceof ViewGroup parent) {
                if (hasTagContaining(parent, ".for-candidate-key")) {
                    isCandidate = true;
                }
                String cls = parent.getClass().getSimpleName();
                if (cls != null && cls.contains("Candidate")) {
                    isCandidate = true;
                }
                if (cls != null && cls.contains("AccessPoints")) {
                    isAccessPoint = true;
                }
                if (hasTagContaining(parent, ".candidates-area")) {
                    isCandidate = true;
                    candidateContainer = parent;
                }
                if (isCandidate && parent instanceof FrameLayout) {
                    return parent;
                }
                if (isAccessPoint && parent instanceof FrameLayout && hasCandidateHolderChild(parent)) {
                    return parent;
                }
                current = parent;
            } else {
                break;
            }
        }
        return isCandidate ? candidateContainer : null;
    }

    private static boolean hasCandidateHolderChild(ViewGroup parent) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            if (isStockCandidateHolder(parent.getChildAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasTagContaining(View view, String fragment) {
        Object tag = view == null ? null : view.getTag();
        return tag instanceof String s && s.contains(fragment);
    }

    private static boolean isPasswordEditor(EditorInfo editorInfo) {
        if (editorInfo == null) return false;
        int variation = editorInfo.inputType & InputType.TYPE_MASK_VARIATION;
        int klass = editorInfo.inputType & InputType.TYPE_MASK_CLASS;
        if (klass == InputType.TYPE_CLASS_TEXT) {
            return variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
        }
        return klass == InputType.TYPE_CLASS_NUMBER
                && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
    }

    private static boolean isDarkTheme(Context context, View anchor) {
        int mode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }
}
