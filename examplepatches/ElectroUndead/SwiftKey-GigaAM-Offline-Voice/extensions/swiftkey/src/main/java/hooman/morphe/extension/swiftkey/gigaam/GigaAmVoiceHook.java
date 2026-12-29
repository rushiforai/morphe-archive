package hooman.morphe.extension.swiftkey.gigaam;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.inputmethodservice.InputMethodService;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;

import java.lang.ref.WeakReference;
import java.lang.reflect.Proxy;

public final class GigaAmVoiceHook {
    private static final String TAG = "SwiftKeyGigaAM";
    private static volatile WeakReference<InputMethodService> activeIms;
    private static volatile int hookedWindowHash = 0;
    private static volatile boolean holdActive = false;
    private static volatile long holdDownMs = 0L;
    private static volatile SpeechRecognizer activeCustomRecognizer;
    private static volatile Activity activeCustomActivity;
    private static volatile boolean customRecognizerFinished = true;
    private static volatile long customRecognizerStartMs = 0L;
    private static volatile long lastNotReadyToastMs = 0L;
    private static String streamingPartialText = "";

    private GigaAmVoiceHook() {}

    public static InputMethodService getActiveInputMethodService() {
        WeakReference<InputMethodService> ref = activeIms;
        return ref == null ? null : ref.get();
    }

    public static void setInputMethodService(InputMethodService ims) {
        if (ims != null) {
            activeIms = new WeakReference<>(ims);
            GigaAmVoiceConfig.init(ims);
            installHoldToTalkHook(ims);
            app.morphe.extension.swiftkey.mods.editor.TextEditOverlay.hide(ims);
            GigaAmVoiceOverlay.cancelAndHideForIms(ims);
            try {
                app.morphe.extension.swiftkey.mods.visual.KeyDrawHook.refreshCandidateSizing();
            } catch (Throwable ignored) {}
        }
    }

    private static void installHoldToTalkHook(InputMethodService ims) {
        try {
            Dialog dlg = ims.getWindow();
            if (dlg == null) return;
            Window win = dlg.getWindow();
            if (win == null) return;
            int hash = System.identityHashCode(win);
            if (hash == hookedWindowHash) return;
            Window.Callback orig = win.getCallback();
            if (orig == null) return;
            Window.Callback proxy = (Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(),
                    new Class<?>[]{Window.Callback.class},
                    (p, method, args) -> {
                        if ("dispatchTouchEvent".equals(method.getName()) && args != null && args.length == 1 && args[0] instanceof MotionEvent) {
                            MotionEvent ev = (MotionEvent) args[0];
                            if (!GigaAmVoiceOverlay.isVisible()) {
                                app.morphe.extension.swiftkey.mods.visual.KeysCafeEffects.handleWindowTouch(ims, win, ev);
                                if (app.morphe.extension.swiftkey.mods.gestures.GestureZonesManager.handleWindowTouch(ims, win, ev)) {
                                    return true;
                                }
                                if (app.morphe.extension.swiftkey.mods.input.SpacebarSwipeGuard.shouldFilterTouch(ims, win, ev)) {
                                    return true;
                                }
                                if (app.morphe.extension.swiftkey.mods.editor.TextEditOverlay.handleWindowTouch(ims, win, ev)) {
                                    return true;
                                }
                                if (GigaAmVoiceOverlay.handleSpacebarTouch(ims, win, ev)) {
                                    return true;
                                }
                            }
                            int action = ev.getActionMasked();
                            if (GigaAmVoiceConfig.isHoldToTalk(ims)) {
                                if (action == MotionEvent.ACTION_DOWN && !GigaAmVoiceOverlay.isVisible()) {
                                    View mic = findMicViewAt(win.getDecorView(), ev.getRawX(), ev.getRawY());
                                    if (mic != null) {
                                        holdActive = true;
                                        holdDownMs = System.currentTimeMillis();
                                        Log.i(TAG, "Hold-to-talk DOWN on mic view");
                                        if (GigaAmVoiceConfig.isVoiceOverlayEnabled(ims) && GigaAmVoiceOverlay.start(ims)) {
                                            return true;
                                        }
                                        notifyModelNotReadyIfNeeded(ims);
                                        mic.performClick();
                                        return true;
                                    }
                                } else if (holdActive && (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL)) {
                                    holdActive = false;
                                    long held = System.currentTimeMillis() - holdDownMs;
                                    if (held >= 400L) {
                                        if (GigaAmVoiceOverlay.isRecording()) {
                                            GigaAmVoiceOverlay.stopAndCommit();
                                        } else {
                                            GigaAmRecognitionService.requestHoldStop();
                                        }
                                    }
                                    return true;
                                } else if (holdActive && action == MotionEvent.ACTION_MOVE) {
                                    return true;
                                }
                            } else if (GigaAmVoiceConfig.isVoiceOverlayEnabled(ims)
                                    && !GigaAmVoiceOverlay.isVisible()
                                    && action == MotionEvent.ACTION_DOWN) {
                                View mic = findMicViewAt(win.getDecorView(), ev.getRawX(), ev.getRawY());
                                if (mic != null) {
                                    if (GigaAmVoiceOverlay.start(ims)) {
                                        Log.i(TAG, "Toolbar mic tap intercepted -> GigaAmVoiceOverlay");
                                        return true;
                                    }
                                    notifyModelNotReadyIfNeeded(ims);
                                }
                            }
                        }
                        return method.invoke(orig, args);
                    });
            win.setCallback(proxy);
            hookedWindowHash = hash;
        } catch (Throwable t) {
            Log.w(TAG, "installHoldToTalkHook failed", t);
        }
    }

    private static View findMicViewAt(View root, float rawX, float rawY) {
        if (root == null || root.getVisibility() != View.VISIBLE) return null;
        int[] loc = new int[2];
        root.getLocationOnScreen(loc);
        if (rawX < loc[0] || rawX > loc[0] + root.getWidth() || rawY < loc[1] || rawY > loc[1] + root.getHeight()) {
            return null;
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                View found = findMicViewAt(vg.getChildAt(i), rawX, rawY);
                if (found != null) return found;
            }
        }
        if (isVoiceMicDescription(root.getContentDescription())) {
            return root;
        }
        return null;
    }

    /**
     * Matches voice/microphone accessibility labels without false-positiving on
     * substrings like "Microsoft" (e.g. "Открыть панель инструментов Microsoft SwiftKey").
     */
    public static boolean isVoiceMicDescription(CharSequence desc) {
        if (desc == null || desc.length() == 0) return false;
        String s = desc.toString().toLowerCase(java.util.Locale.ROOT);
        return s.contains("microphone")
                || s.contains("микрофон")
                || s.contains("voice")
                || s.contains("голос")
                || containsWholeWord(s, "mic")
                || containsWholeWord(s, "voz");
    }

    private static boolean containsWholeWord(String text, String word) {
        int len = word.length();
        int idx = 0;
        while ((idx = text.indexOf(word, idx)) >= 0) {
            boolean startOk = idx == 0 || !Character.isLetter(text.charAt(idx - 1));
            int end = idx + len;
            boolean endOk = end == text.length() || !Character.isLetter(text.charAt(end));
            if (startOk && endOk) return true;
            idx = end;
        }
        return false;
    }

    public static void clearStreamingPartialSync() {
        streamingPartialText = "";
    }

    public static int consumeStreamingPartialLengthSync() {
        String prev = streamingPartialText;
        streamingPartialText = "";
        return prev != null ? prev.length() : 0;
    }

    public static int eraseTrackedPartialSync(InputConnection ic) {
        String prev = streamingPartialText;
        streamingPartialText = "";
        if (ic == null || prev == null || prev.isEmpty()) return 0;
        int len = prev.length();
        CharSequence before = ic.getTextBeforeCursor(len, 0);
        if (before != null && prev.equals(before.toString())) {
            ic.deleteSurroundingText(len, 0);
            return len;
        }
        return 0;
    }

    public static void finishComposingOnStart() {
        streamingPartialText = "";
        WeakReference<InputMethodService> ref = activeIms;
        InputMethodService ims = ref != null ? ref.get() : null;
        if (ims == null) return;
        new Handler(Looper.getMainLooper()).post(() -> {
            streamingPartialText = "";
            try {
                InputConnection ic = ims.getCurrentInputConnection();
                if (ic != null) {
                    ic.finishComposingText();
                }
            } catch (Throwable ignored) {}
        });
    }

    public static boolean setComposingDirectIfEpoch(String text, int expectedEpoch, java.util.concurrent.atomic.AtomicInteger epochRef) {
        WeakReference<InputMethodService> ref = activeIms;
        InputMethodService ims = ref != null ? ref.get() : null;
        if (ims == null) return false;
        final String value = text == null ? "" : text;
        new Handler(Looper.getMainLooper()).post(() -> {
            if (epochRef != null && epochRef.get() != expectedEpoch) return;
            try {
                InputConnection ic = ims.getCurrentInputConnection();
                if (ic != null) {
                    if (value.equals(streamingPartialText)) return;
                    ic.beginBatchEdit();
                    try {
                        ic.finishComposingText();
                        eraseTrackedPartial(ic);
                        if (!value.isEmpty()) {
                            ic.commitText(value, 1);
                        }
                        streamingPartialText = value;
                    } finally {
                        ic.endBatchEdit();
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "setComposingDirectIfEpoch failed", t);
            }
        });
        return true;
    }

    public static boolean commitStreamingFinalIfEpoch(String text, int expectedEpoch, java.util.concurrent.atomic.AtomicInteger epochRef) {
        if (text == null || text.isEmpty()) return false;
        WeakReference<InputMethodService> ref = activeIms;
        InputMethodService ims = ref != null ? ref.get() : null;
        if (ims == null) return false;
        new Handler(Looper.getMainLooper()).post(() -> {
            if (epochRef != null && epochRef.get() != expectedEpoch) return;
            try {
                InputConnection ic = ims.getCurrentInputConnection();
                if (ic != null) {
                    ic.beginBatchEdit();
                    try {
                        ic.finishComposingText();
                        eraseTrackedPartial(ic);
                        ic.commitText(text + " ", 1);
                        streamingPartialText = "";
                    } finally {
                        ic.endBatchEdit();
                    }
                    Log.i(TAG, "commitStreamingFinal: committed " + text.length() + " chars");
                }
            } catch (Throwable t) {
                Log.e(TAG, "commitStreamingFinalIfEpoch failed", t);
            }
        });
        return true;
    }

    public static boolean setComposingDirect(String text) {
        WeakReference<InputMethodService> ref = activeIms;
        InputMethodService ims = ref != null ? ref.get() : null;
        if (ims == null) return false;
        final String value = text == null ? "" : text;
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                InputConnection ic = ims.getCurrentInputConnection();
                if (ic != null) {
                    if (value.equals(streamingPartialText)) return;
                    ic.beginBatchEdit();
                    try {
                        ic.finishComposingText();
                        eraseTrackedPartial(ic);
                        if (!value.isEmpty()) {
                            ic.commitText(value, 1);
                        }
                        streamingPartialText = value;
                    } finally {
                        ic.endBatchEdit();
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "setComposingDirect failed", t);
            }
        });
        return true;
    }

    public static boolean commitStreamingFinal(String text) {
        if (text == null || text.isEmpty()) return false;
        WeakReference<InputMethodService> ref = activeIms;
        InputMethodService ims = ref != null ? ref.get() : null;
        if (ims == null) {
            Log.w(TAG, "commitStreamingFinal: no active InputMethodService");
            return false;
        }
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                InputConnection ic = ims.getCurrentInputConnection();
                if (ic != null) {
                    ic.beginBatchEdit();
                    try {
                        ic.finishComposingText();
                        eraseTrackedPartial(ic);
                        ic.commitText(text + " ", 1);
                        streamingPartialText = "";
                    } finally {
                        ic.endBatchEdit();
                    }
                    Log.i(TAG, "commitStreamingFinal: committed " + text.length() + " chars");
                } else {
                    Log.w(TAG, "commitStreamingFinal: InputConnection is null");
                }
            } catch (Throwable t) {
                Log.e(TAG, "commitStreamingFinal failed", t);
            }
        });
        return true;
    }

    private static void eraseTrackedPartial(InputConnection ic) {
        String prev = streamingPartialText;
        if (prev == null || prev.isEmpty()) return;
        int len = prev.length();
        CharSequence before = ic.getTextBeforeCursor(len, 0);
        if (before != null && prev.equals(before.toString())) {
            ic.deleteSurroundingText(len, 0);
        }
        streamingPartialText = "";
    }

    public static String detectActiveKeyboardLanguage(Context context) {
        try {
            Context ctx = context != null ? context : GigaAmVoiceConfig.getAppContext();
            if (ctx == null) return null;
            InputMethodManager imm = (InputMethodManager) ctx.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm == null) return null;
            InputMethodSubtype sub = imm.getCurrentInputMethodSubtype();
            if (sub == null) return null;
            String tag = "";
            if (android.os.Build.VERSION.SDK_INT >= 24) {
                String lt = sub.getLanguageTag();
                if (lt != null) tag = lt.toLowerCase();
            }
            String loc = sub.getLocale() != null ? sub.getLocale().toLowerCase() : "";
            CharSequence dn = null;
            try {
                dn = sub.getDisplayName(ctx, ctx.getPackageName(), ctx.getApplicationInfo());
            } catch (Throwable ignored) {}
            String name = dn != null ? dn.toString().toLowerCase() : "";
            if (tag.startsWith("uk") || loc.startsWith("uk")
                    || name.contains("украин") || name.contains("україн") || name.contains("ukrain")) {
                return "uk";
            }
            if (tag.startsWith("en") || loc.startsWith("en")
                    || name.contains("english") || name.contains("qwerty")) {
                return "en";
            }
            if (tag.startsWith("ru") || loc.startsWith("ru")
                    || name.contains("русск") || name.contains("russian")) {
                return "ru";
            }
        } catch (Throwable t) {
            Log.w(TAG, "detectActiveKeyboardLanguage failed", t);
        }
        return null;
    }

    public static boolean commitTextDirect(String text) {
        if (text == null || text.isEmpty()) return false;
        WeakReference<InputMethodService> ref = activeIms;
        InputMethodService ims = ref != null ? ref.get() : null;
        if (ims == null) {
            Log.w(TAG, "commitTextDirect: no active InputMethodService");
            return false;
        }
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                InputConnection ic = ims.getCurrentInputConnection();
                if (ic != null) {
                    // Solidify any composing word first (e.g. an open two-thumb swipe word):
                    // commitText would replace the composing region and lose it.
                    try { ic.finishComposingText(); } catch (Throwable ignored) { }
                    ic.commitText(text + " ", 1);
                    Log.i(TAG, "commitTextDirect: committed " + text.length() + " chars");
                } else {
                    Log.w(TAG, "commitTextDirect: InputConnection is null");
                }
            } catch (Throwable t) {
                Log.e(TAG, "commitTextDirect failed", t);
            }
        });
        return true;
    }

    public static ComponentName resolveRecognitionService(PackageManager pm) {
        Context ctx = GigaAmVoiceConfig.getAppContext();
        if (ctx != null && GigaAmVoiceConfig.isCustomEngineSelected(ctx) && GigaAmVoiceConfig.isSelectedModelReady(ctx)) {
            return new ComponentName(ctx.getPackageName(), GigaAmRecognitionService.class.getName());
        }
        return null;
    }

    /**
     * Called from VoiceInputHelperActivity.onCreate (toolbar mic). When a
     * custom engine is selected and its model is downloaded, start our
     * RecognitionService through SpeechRecognizer and consume the tap
     * (returns true) instead of letting the stock flow delegate to an
     * external recognizer activity. A second tap while listening stops it.
     */
    public static void notifyModelNotReadyIfNeeded(Context context) {
        if (context == null) return;
        String msg = GigaAmVoiceConfig.getMissingModelMessage(context);
        if (msg == null || msg.isEmpty()) return;
        long now = android.os.SystemClock.uptimeMillis();
        if (now - lastNotReadyToastMs < 4000L) return;
        lastNotReadyToastMs = now;
        Log.w(TAG, "Custom voice engine not ready: " + GigaAmVoiceConfig.getEngine(context));
        final Context appCtx = context.getApplicationContext();
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                android.widget.Toast.makeText(appCtx, msg, android.widget.Toast.LENGTH_LONG).show();
            } catch (Throwable ignored) {}
        });
    }

    public static boolean tryStartCustom(Activity activity) {
        try {
            Context ctx = activity != null ? activity.getApplicationContext() : GigaAmVoiceConfig.getAppContext();
            if (ctx == null || !GigaAmVoiceConfig.isCustomEngineSelected(ctx)) {
                return false;
            }
            if (!GigaAmVoiceConfig.isSelectedModelReady(ctx)) {
                notifyModelNotReadyIfNeeded(ctx);
                return false;
            }
            if (activity.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                activity.requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 4242);
                return true;
            }
            if (GigaAmVoiceConfig.isVoiceOverlayEnabled(ctx)) {
                InputMethodService ims = getActiveInputMethodService();
                if (ims != null && GigaAmVoiceOverlay.toggle(ims)) {
                    if (activity != null) {
                        try { activity.finish(); } catch (Throwable ignored) { }
                    }
                    return true;
                }
            }
            if (activeCustomRecognizer != null) {
                boolean listening = !customRecognizerFinished
                        && android.os.SystemClock.uptimeMillis() - customRecognizerStartMs <= 60000L;
                if (listening) {
                    // second tap while dictating: toggle off
                    try { activeCustomRecognizer.stopListening(); } catch (Throwable ignored) { }
                    customRecognizerFinished = true;
                    if (activity != null) {
                        try { activity.finish(); } catch (Throwable ignored) { }
                    }
                    return true;
                }
                // Finished/stale recognizer: SpeechRecognizer instances are
                // not reliably reusable after a session ends (startListening
                // on a reused instance fails with ERROR_CLIENT), so tear it
                // down and start a fresh one after a short gap that lets
                // the old service connection fully close.
                destroyCustomRecognizer();
                final Activity act = activity;
                final Context appCtx = ctx;
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override public void run() {
                        beginCustomListening(act, appCtx);
                    }
                }, 300L);
                return true;
            }
            return beginCustomListening(activity, ctx);
        } catch (Throwable t) {
            Log.w(TAG, "tryStartCustom failed", t);
            destroyCustomRecognizer();
            return false;
        }
    }

    private static boolean beginCustomListening(final Activity activity, Context ctx) {
        try {
            SpeechRecognizer recognizer = SpeechRecognizer.createSpeechRecognizer(ctx,
                    new ComponentName(ctx.getPackageName(), GigaAmRecognitionService.class.getName()));
            activeCustomRecognizer = recognizer;
            activeCustomActivity = activity;
            customRecognizerFinished = false;
            customRecognizerStartMs = android.os.SystemClock.uptimeMillis();
            recognizer.setRecognitionListener(new RecognitionListener() {
                @Override public void onReadyForSpeech(Bundle params) { Log.i(TAG, "custom recognizer ready"); }
                @Override public void onBeginningOfSpeech() { }
                @Override public void onRmsChanged(float rmsdB) { }
                @Override public void onBufferReceived(byte[] buffer) { }
                @Override public void onEndOfSpeech() { }
                @Override public void onError(int error) {
                    Log.i(TAG, "custom recognizer error " + error);
                    customRecognizerFinished = true;
                    finishCustom();
                }
                @Override public void onResults(Bundle results) {
                    if (results != null) {
                        java.util.ArrayList<String> list = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                        if (list != null && !list.isEmpty()) {
                            String text = list.get(0);
                            if (text != null && !text.isEmpty()) {
                                commitTextDirect(text);
                            }
                        }
                    }
                    customRecognizerFinished = true;
                    finishCustom();
                }
                @Override public void onPartialResults(Bundle partialResults) { }
                @Override public void onEvent(int eventType, Bundle params) { }
            });
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
            String kbLang = detectActiveKeyboardLanguage(ctx);
            String extraLang;
            if (GigaAmVoiceConfig.isUkrainianSelected(ctx)
                    || (GigaAmVoiceConfig.isAutoUkByLayout(ctx) && "uk".equals(kbLang))) {
                extraLang = "uk-UA";
            } else if ("en".equals(kbLang)) {
                extraLang = "en-US";
            } else {
                extraLang = java.util.Locale.getDefault().toString();
            }
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, extraLang);
            recognizer.startListening(intent);
            Log.i(TAG, "tryStartCustom: listening via GigaAmRecognitionService engine=" + GigaAmVoiceConfig.getEngine(ctx));
            if (activity != null) {
                // Delay finishing the transparent helper a few hundred ms:
                // finishing synchronously right after startListening()
                // sometimes cancels the SpeechRecognizer session before
                // the service connection comes up. The recognizer uses the
                // application context, so it survives the activity anyway;
                // onResults/onError finish the activity immediately.
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override public void run() {
                        try { activity.finish(); } catch (Throwable ignored) { }
                    }
                }, 400L);
            }
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "beginCustomListening failed", t);
            destroyCustomRecognizer();
            return false;
        }
    }

    private static void finishCustom() {
        destroyCustomRecognizer();
        finishCustomActivity();
    }

    private static void finishCustomActivity() {
        Activity a = activeCustomActivity;
        activeCustomActivity = null;
        if (a != null) {
            try { a.finish(); } catch (Throwable ignored) { }
        }
    }

    private static void destroyCustomRecognizer() {
        SpeechRecognizer r = activeCustomRecognizer;
        activeCustomRecognizer = null;
        customRecognizerFinished = true;
        if (r != null) {
            try { r.destroy(); } catch (Throwable ignored) { }
        }
    }
}
