package dev.jason.gboardpatches.extension.calculator;

import android.content.*;
import android.inputmethodservice.InputMethodService;
import android.os.*;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.Toast;
import java.lang.ref.WeakReference;

/** Coordinates bounded calculator evaluation with the active editor session. */
public final class GboardCalculatorRuntime {
    private static final int TEXT_LOOKBACK = 256;
    private static final Object LOCK = new Object();
    private static final GboardCalculatorSessionState SESSION_STATE = new GboardCalculatorSessionState();
    private static WeakReference<InputMethodService> activeService = new WeakReference<>(null);
    private static WeakReference<View> activeInputView = new WeakReference<>(null);
    private static volatile WeakReference<GboardCalculatorSuggestionView.Handle> activeSuggestion = new WeakReference<>(null);
    private static volatile WeakReference<GboardCalculatorDisplaySnapshot> activeDisplay = new WeakReference<>(null);
    private static volatile boolean enabledForInputView, suggestionVisible;
    private static volatile Handler mainHandler;

    private GboardCalculatorRuntime() {}
    static boolean isActiveOrVisible() { return enabledForInputView || suggestionVisible; }

    public static void onInputViewStarted(Object receiver, boolean enabled) {
        GboardCalculatorSafety.run(() -> {
            if (!(receiver instanceof InputMethodService svc)) return;
            boolean allowed = enabled && !GboardCalculatorSafety.isSensitiveEditor(svc);
            View hideTarget = resetSessionLocked(svc, true, allowed, null);
            if (hideTarget != null) hideSuggestion(hideTarget);
        });
    }

    static void onSensitiveFieldDetected(View inputView) {
        if (!isActiveOrVisible()) return;
        GboardCalculatorSafety.run(() -> {
            View hideTarget = resetSessionLocked(null, false, false, inputView);
            if (hideTarget != null) hideSuggestion(hideTarget);
        });
    }

    public static void onSelectionUpdated(Object receiver, View inputView, int selectionStart, int selectionEnd) {
        if (!isActiveOrVisible()) return;
        GboardCalculatorSafety.run(() -> {
            if (!enabledForInputView) { if (suggestionVisible) hideSuggestion(inputView); return; }
            if (!(receiver instanceof InputMethodService svc)) {
                View hideTarget = resetSessionLocked(null, false, enabledForInputView, inputView);
                if (hideTarget != null) hideSuggestion(hideTarget);
                return;
            }
            if (GboardCalculatorSafety.isSensitiveEditor(svc)) { onSensitiveFieldDetected(inputView); return; }
            boolean collapsed = selectionStart >= 0 && selectionStart == selectionEnd, shouldHide, hide;
            synchronized (LOCK) {
                if (activeService.get() != svc) activeService = new WeakReference<>(svc);
                if (activeInputView.get() != inputView) activeInputView = new WeakReference<>(inputView);
                SESSION_STATE.updateSelection(collapsed);
                shouldHide = !enabledForInputView || !collapsed;
                hide = shouldHide && (suggestionVisible || activeSuggestion.get() != null);
            }
            if (shouldHide) { if (hide) hideSuggestion(inputView); return; }
            postToMain(() -> refreshSuggestion(svc, inputView));
        });
    }

    public static void onInputWindowHidden() {
        GboardCalculatorSafety.run(() -> {
            View hideTarget = resetSessionLocked(null, true, false, null);
            if (hideTarget != null) hideSuggestion(hideTarget);
        });
    }

    private static View resetSessionLocked(InputMethodService svc, boolean lifecycleChange, boolean allowed, View fallback) {
        synchronized (LOCK) {
            View prev = activeInputView.get();
            boolean hide = suggestionVisible || activeSuggestion.get() != null;
            if (svc != null) { SESSION_STATE.beginInputView(); if (activeService.get() != svc) activeService = new WeakReference<>(svc); activeInputView.clear(); }
            else if (lifecycleChange) { SESSION_STATE.endInputView(); activeService.clear(); activeInputView.clear(); }
            else SESSION_STATE.updateSelection(false);
            enabledForInputView = allowed;
            if (!hide) return null;
            return fallback != null ? fallback : prev;
        }
    }

    static void refreshSuggestion(InputMethodService svc, View inputView) {
        try {
            long gen; boolean stale;
            synchronized (LOCK) {
                gen = SESSION_STATE.currentGeneration();
                stale = !enabledForInputView || activeService.get() != svc || activeInputView.get() != inputView || !SESSION_STATE.canAccept(gen);
            }
            if (stale) { hideSuggestionNow(inputView); return; }
            if (GboardCalculatorSafety.isSensitiveEditor(svc)) {
                synchronized (LOCK) { enabledForInputView = false; SESSION_STATE.updateSelection(false); }
                hideSuggestionNow(inputView); return;
            }
            InputConnection ic = svc != null ? svc.getCurrentInputConnection() : null;
            GboardCalculatorSuggestion.Candidate candidate = GboardCalculatorSuggestion.fromTextBeforeCursor(ic != null ? ic.getTextBeforeCursor(TEXT_LOOKBACK, 0) : null);
            GboardCalculatorSuggestionView.Placement placement = candidate == null ? null : GboardCalculatorSuggestionView.resolvePlacement(inputView);
            if (placement == null) { hideSuggestionNow(inputView); return; }
            GboardCalculatorSuggestionView.Handle curH = activeSuggestion.get();
            GboardCalculatorDisplaySnapshot curD = activeDisplay.get();
            if (curH != null && curD != null && curH.isAttachedTo(placement.host()) && curD.matchesCurrent(svc, inputView, ic, gen, candidate)) return;
            hideSuggestionNow(inputView);
            GboardCalculatorDisplaySnapshot display = new GboardCalculatorDisplaySnapshot(svc, placement.host(), ic, gen, candidate);
            suggestionVisible = true;
            GboardCalculatorSuggestionView.Handle handle = GboardCalculatorSuggestionView.show(placement, candidate, new GboardCalculatorSuggestionView.Actions() {
                @Override public void accept(boolean eq) { handleSuggestionAction(display, true, eq); }
                @Override public void copy() { handleSuggestionAction(display, false, false); }
            });
            boolean accepted;
            synchronized (LOCK) {
                accepted = SESSION_STATE.canAccept(gen) && activeService.get() == svc && activeInputView.get() == inputView;
                if (accepted) { activeDisplay = new WeakReference<>(display); activeSuggestion = new WeakReference<>(handle); }
            }
            if (!accepted) { handle.close(); suggestionVisible = false; }
        } catch (Throwable ignored) { hideSuggestionNow(inputView); }
    }

    private static void handleSuggestionAction(GboardCalculatorDisplaySnapshot shown, boolean accept, boolean insertEq) {
        View inputView = null;
        try {
            InputMethodService svc; boolean stale;
            synchronized (LOCK) {
                stale = shown == null || !enabledForInputView || !SESSION_STATE.canAccept(shown.sessionGeneration());
                svc = stale ? null : activeService.get(); inputView = activeInputView.get();
            }
            if (stale || GboardCalculatorSafety.isSensitiveEditor(svc)) { hideSuggestionNow(inputView); return; }
            InputConnection ic = svc != null ? svc.getCurrentInputConnection() : null;
            if (!shown.matchesCurrent(svc, inputView, ic, shown.sessionGeneration())) { hideSuggestionNow(inputView); return; }
            GboardCalculatorSuggestion.Candidate cur = GboardCalculatorSuggestion.fromTextBeforeCursor(ic.getTextBeforeCursor(TEXT_LOOKBACK, 0));
            if (!shown.matchesCandidate(cur)) { refreshSuggestion(svc, inputView); return; }
            if (accept) {
                ic.beginBatchEdit();
                try { if (ic.deleteSurroundingText(cur.getDeleteBeforeCursorCount(), 0)) ic.commitText(insertEq ? cur.getEquation() : cur.getResult(), 1); }
                finally { ic.endBatchEdit(); }
                hideSuggestionNow(inputView);
            } else {
                ClipboardManager cm = (ClipboardManager) svc.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm == null) return;
                cm.setPrimaryClip(ClipData.newPlainText("Calculator result", cur.getResult()));
                Toast.makeText(svc, GboardCalculatorText.localized("已複製計算結果", "গণনার ফলাফল কপি করা হয়েছে", "Calculator result copied"), Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable ignored) { if (accept) hideSuggestionNow(inputView); }
    }

    private static void hideSuggestion(View fallback) { postToMain(() -> hideSuggestionNow(fallback)); }

    private static void hideSuggestionNow(View fallback) {
        GboardCalculatorSuggestionView.Handle cur; View curView;
        synchronized (LOCK) { cur = activeSuggestion.get(); activeSuggestion.clear(); activeDisplay.clear(); curView = activeInputView.get(); suggestionVisible = false; }
        if (cur != null) cur.close();
        if (fallback instanceof FrameLayout fh) GboardCalculatorSuggestionView.removeFrom(fh);
        if (curView instanceof FrameLayout h && h != fallback) GboardCalculatorSuggestionView.removeFrom(h);
    }

    private static void postToMain(Runnable action) {
        if (action == null) return;
        GboardCalculatorSafety.run(() -> {
            Looper ml = Looper.getMainLooper();
            if (Looper.myLooper() == ml) { GboardCalculatorSafety.run(action); return; }
            Handler h = mainHandler;
            if (h == null && ml != null) mainHandler = h = new Handler(ml);
            if (h != null) h.post(() -> GboardCalculatorSafety.run(action));
        });
    }
}
