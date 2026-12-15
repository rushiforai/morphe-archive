package dev.jason.gboardpatches.extension.calculator;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.lang.ref.WeakReference;

/** Coordinates bounded calculator evaluation with the active editor session. */
public final class GboardCalculatorRuntime {
    private static final int TEXT_LOOKBACK = 256;
    private static final Object LOCK = new Object();
    private static final GboardCalculatorSessionState SESSION_STATE =
            new GboardCalculatorSessionState();
    private static WeakReference<InputMethodService> activeService = new WeakReference<>(null);
    private static WeakReference<View> activeInputView = new WeakReference<>(null);
    private static volatile WeakReference<GboardCalculatorSuggestionView.Handle> activeSuggestion =
            new WeakReference<>(null);
    private static volatile WeakReference<GboardCalculatorDisplaySnapshot> activeDisplay =
            new WeakReference<>(null);
    private static volatile boolean enabledForInputView;
    private static volatile boolean suggestionVisible;
    private static volatile Handler mainHandler;

    private GboardCalculatorRuntime() {
    }

    static boolean isActiveOrVisible() {
        return enabledForInputView || suggestionVisible;
    }

    public static void onInputViewStarted(Object receiver, boolean enabled) {
        GboardCalculatorSafety.run(() -> {
            if (!(receiver instanceof InputMethodService service)) {
                return;
            }
            boolean allowed = enabled && !GboardCalculatorSafety.isSensitiveEditor(service);
            View previousInputView;
            boolean needsHide;
            synchronized (LOCK) {
                previousInputView = activeInputView.get();
                needsHide = suggestionVisible || activeSuggestion.get() != null;
                SESSION_STATE.beginInputView();
                if (activeService.get() != service) {
                    activeService = new WeakReference<>(service);
                }
                activeInputView.clear();
                enabledForInputView = allowed;
            }
            if (needsHide) {
                hideSuggestion(previousInputView);
            }
        });
    }

    static void onSensitiveFieldDetected(View inputView) {
        if (!enabledForInputView && !suggestionVisible) {
            return;
        }
        GboardCalculatorSafety.run(() -> {
            View previousInputView;
            boolean needsHide;
            synchronized (LOCK) {
                previousInputView = activeInputView.get();
                needsHide = suggestionVisible || activeSuggestion.get() != null;
                SESSION_STATE.updateSelection(false);
                enabledForInputView = false;
            }
            if (needsHide) {
                hideSuggestion(inputView != null ? inputView : previousInputView);
            }
        });
    }

    public static void onSelectionUpdated(Object receiver, View inputView,
            int selectionStart, int selectionEnd) {
        if (!enabledForInputView && !suggestionVisible) {
            return;
        }
        GboardCalculatorSafety.run(() -> {
            if (!enabledForInputView) {
                if (suggestionVisible) {
                    hideSuggestion(inputView);
                }
                return;
            }
            if (!(receiver instanceof InputMethodService service)) {
                View previousInputView;
                boolean needsHide;
                synchronized (LOCK) {
                    previousInputView = activeInputView.get();
                    needsHide = suggestionVisible || activeSuggestion.get() != null;
                    SESSION_STATE.updateSelection(false);
                }
                if (needsHide) {
                    hideSuggestion(inputView != null ? inputView : previousInputView);
                }
                return;
            }
            if (GboardCalculatorSafety.isSensitiveEditor(service)) {
                onSensitiveFieldDetected(inputView);
                return;
            }
            boolean collapsed = selectionStart >= 0 && selectionStart == selectionEnd;
            boolean shouldHide;
            boolean needsHide;
            synchronized (LOCK) {
                if (activeService.get() != service) {
                    activeService = new WeakReference<>(service);
                }
                if (activeInputView.get() != inputView) {
                    activeInputView = new WeakReference<>(inputView);
                }
                SESSION_STATE.updateSelection(collapsed);
                shouldHide = !enabledForInputView || !collapsed;
                needsHide = shouldHide && (suggestionVisible || activeSuggestion.get() != null);
            }
            if (shouldHide) {
                if (needsHide) {
                    hideSuggestion(inputView);
                }
                return;
            }
            postToMain(() -> refreshSuggestion(service, inputView));
        });
    }

    public static void onInputWindowHidden() {
        GboardCalculatorSafety.run(() -> {
            View previousInputView;
            boolean needsHide;
            synchronized (LOCK) {
                previousInputView = activeInputView.get();
                needsHide = suggestionVisible || activeSuggestion.get() != null;
                SESSION_STATE.endInputView();
                activeService.clear();
                activeInputView.clear();
                enabledForInputView = false;
            }
            if (needsHide) {
                hideSuggestion(previousInputView);
            }
        });
    }

    static void refreshSuggestion(InputMethodService service, View inputView) {
        try {
            long sessionGeneration;
            boolean stale;
            synchronized (LOCK) {
                sessionGeneration = SESSION_STATE.currentGeneration();
                stale = !enabledForInputView || activeService.get() != service
                        || activeInputView.get() != inputView
                        || !SESSION_STATE.canAccept(sessionGeneration);
            }
            if (stale) {
                hideSuggestionNow(inputView);
                return;
            }
            if (GboardCalculatorSafety.isSensitiveEditor(service)) {
                synchronized (LOCK) {
                    enabledForInputView = false;
                    SESSION_STATE.updateSelection(false);
                }
                hideSuggestionNow(inputView);
                return;
            }
            InputConnection connection = service != null
                    ? service.getCurrentInputConnection() : null;
            CharSequence beforeCursor = connection != null
                    ? connection.getTextBeforeCursor(TEXT_LOOKBACK, 0) : null;
            GboardCalculatorSuggestion.Candidate candidate =
                    GboardCalculatorSuggestion.fromTextBeforeCursor(beforeCursor);
            if (candidate == null) {
                hideSuggestionNow(inputView);
                return;
            }
            GboardCalculatorSuggestionView.Placement placement =
                    GboardCalculatorSuggestionView.resolvePlacement(inputView);
            if (placement == null) {
                hideSuggestionNow(inputView);
                return;
            }
            GboardCalculatorSuggestionView.Handle currentHandle = activeSuggestion.get();
            GboardCalculatorDisplaySnapshot currentDisplay = activeDisplay.get();
            if (currentHandle != null && currentDisplay != null
                    && currentHandle.isAttachedTo(placement.host())
                    && currentDisplay.matchesCurrent(
                            service, inputView, connection, sessionGeneration, candidate)) {
                return;
            }

            hideSuggestionNow(inputView);
            GboardCalculatorDisplaySnapshot display = new GboardCalculatorDisplaySnapshot(
                    service, placement.host(), connection, sessionGeneration, candidate);
            suggestionVisible = true;
            GboardCalculatorSuggestionView.Handle handle =
                    GboardCalculatorSuggestionView.show(
                            placement,
                            candidate,
                            new GboardCalculatorSuggestionView.Actions() {
                                @Override
                                public void accept(boolean insertEquation) {
                                    acceptSuggestion(display, insertEquation);
                                }

                                @Override
                                public void copy() {
                                    copySuggestion(display);
                                }
                            });
            boolean accepted;
            synchronized (LOCK) {
                accepted = SESSION_STATE.canAccept(sessionGeneration)
                        && activeService.get() == service
                        && activeInputView.get() == inputView;
                if (accepted) {
                    activeDisplay = new WeakReference<>(display);
                    activeSuggestion = new WeakReference<>(handle);
                }
            }
            if (!accepted) {
                handle.close();
                suggestionVisible = false;
                return;
            }
        } catch (Throwable ignored) {
            hideSuggestionNow(inputView);
        }
    }

    private static void acceptSuggestion(GboardCalculatorDisplaySnapshot shown,
            boolean insertEquation) {
        View inputView = null;
        try {
            InputMethodService service;
            boolean stale;
            synchronized (LOCK) {
                stale = shown == null
                        || !enabledForInputView
                        || !SESSION_STATE.canAccept(shown.sessionGeneration());
                service = stale ? null : activeService.get();
                inputView = activeInputView.get();
            }
            if (stale) {
                hideSuggestionNow(inputView);
                return;
            }
            if (GboardCalculatorSafety.isSensitiveEditor(service)) {
                hideSuggestionNow(inputView);
                return;
            }
            InputConnection connection = service != null
                    ? service.getCurrentInputConnection() : null;
            if (!shown.matchesCurrent(
                    service, inputView, connection, shown.sessionGeneration())) {
                hideSuggestionNow(inputView);
                return;
            }
            CharSequence beforeCursor = connection.getTextBeforeCursor(TEXT_LOOKBACK, 0);
            GboardCalculatorSuggestion.Candidate current =
                    GboardCalculatorSuggestion.fromTextBeforeCursor(beforeCursor);
            if (!shown.matchesCandidate(current)) {
                refreshSuggestion(service, inputView);
                return;
            }
            connection.beginBatchEdit();
            try {
                if (connection.deleteSurroundingText(current.getDeleteBeforeCursorCount(), 0)) {
                    connection.commitText(
                            insertEquation ? current.getEquation() : current.getResult(), 1);
                }
            } finally {
                connection.endBatchEdit();
            }
            hideSuggestionNow(inputView);
        } catch (Throwable ignored) {
            hideSuggestionNow(inputView);
        }
    }

    private static void copySuggestion(GboardCalculatorDisplaySnapshot shown) {
        View inputView = null;
        try {
            InputMethodService service;
            boolean stale;
            synchronized (LOCK) {
                stale = shown == null
                        || !enabledForInputView
                        || !SESSION_STATE.canAccept(shown.sessionGeneration());
                service = stale ? null : activeService.get();
                inputView = activeInputView.get();
            }
            if (stale) {
                hideSuggestionNow(inputView);
                return;
            }
            if (GboardCalculatorSafety.isSensitiveEditor(service)) {
                hideSuggestionNow(inputView);
                return;
            }
            InputConnection connection = service != null
                    ? service.getCurrentInputConnection() : null;
            if (!shown.matchesCurrent(
                    service, inputView, connection, shown.sessionGeneration())) {
                hideSuggestionNow(inputView);
                return;
            }
            CharSequence beforeCursor = connection.getTextBeforeCursor(TEXT_LOOKBACK, 0);
            GboardCalculatorSuggestion.Candidate current =
                    GboardCalculatorSuggestion.fromTextBeforeCursor(beforeCursor);
            if (!shown.matchesCandidate(current)) {
                refreshSuggestion(service, inputView);
                return;
            }
            ClipboardManager clipboard =
                    (ClipboardManager) service.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard == null) {
                return;
            }
            clipboard.setPrimaryClip(ClipData.newPlainText(
                    "Calculator result", current.getResult()));
            Toast.makeText(service, GboardCalculatorText.localized(
                    "已複製計算結果",
                    "গণনার ফলাফল কপি করা হয়েছে",
                    "Calculator result copied"),
                    Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            // Clipboard access must never escape into Gboard.
        }
    }

    private static void hideSuggestion(View fallbackInputView) {
        postToMain(() -> hideSuggestionNow(fallbackInputView));
    }

    private static void hideSuggestionNow(View fallbackInputView) {
        GboardCalculatorSuggestionView.Handle current;
        View currentInputView;
        synchronized (LOCK) {
            current = activeSuggestion.get();
            activeSuggestion.clear();
            activeDisplay.clear();
            currentInputView = activeInputView.get();
            suggestionVisible = false;
        }
        if (current != null) {
            current.close();
        }
        if (fallbackInputView instanceof FrameLayout fallbackHost) {
            GboardCalculatorSuggestionView.removeFrom(fallbackHost);
        }
        if (currentInputView instanceof FrameLayout host && host != fallbackInputView) {
            GboardCalculatorSuggestionView.removeFrom(host);
        }
    }

    private static void postToMain(Runnable action) {
        if (action == null) {
            return;
        }
        GboardCalculatorSafety.run(() -> {
            Looper mainLooper = Looper.getMainLooper();
            if (Looper.myLooper() == mainLooper) {
                GboardCalculatorSafety.run(action);
            } else {
                Handler handler = mainHandler;
                if (handler == null && mainLooper != null) {
                    handler = new Handler(mainLooper);
                    mainHandler = handler;
                }
                if (handler != null) {
                    handler.post(() -> GboardCalculatorSafety.run(action));
                }
            }
        });
    }
}
