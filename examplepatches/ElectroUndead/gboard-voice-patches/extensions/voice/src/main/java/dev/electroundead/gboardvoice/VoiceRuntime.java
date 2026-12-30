package dev.electroundead.gboardvoice;

import android.Manifest;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.inputmethodservice.InputMethodService;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import android.widget.Toast;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public final class VoiceRuntime {
    private static final String TAG = "GboardVoice";
    private static final int SAMPLE_RATE = 16000;
    private static final int MAX_RECORD_SECONDS = 300; // 5 min safety cap
    private static final long STREAM_PARTIAL_INTERVAL_MS = 1200L;
    private static final long STREAM_MAX_PARTIAL_INTERVAL_MS = 3500L;
    private static final int STREAM_MIN_NEW_SAMPLES = SAMPLE_RATE / 2; // 0.5 s

    private static volatile Context sAppContext;
    private static volatile WeakReference<InputMethodService> sImsRef = new WeakReference<>(null);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "gboard-voice-worker");
        t.setDaemon(true);
        return t;
    });

    private static final AtomicBoolean sRecording = new AtomicBoolean(false);
    private static final AtomicBoolean sPaused = new AtomicBoolean(false);
    private static final AtomicBoolean sDiscard = new AtomicBoolean(false);
    private static final AtomicLong sSessionSeq = new AtomicLong(0L);
    private static final AtomicBoolean sSmartDictationIntercept = new AtomicBoolean(false);
    private static final AtomicBoolean sPreloadQueued = new AtomicBoolean(false);
    private static volatile Thread sRecordThread;
    private static volatile long sRecordStartedAt;
    private static volatile long sElapsedMs = 0L;
    private static volatile String sLastCommittedText = "";
    private static volatile long sLastCommitAt = 0L;
    private static volatile String sStopReason = "unknown";
    private static final AtomicInteger sChunkEpoch = new AtomicInteger(0);
    private static final AtomicBoolean sResetBufferRequested = new AtomicBoolean(false);
    private static final AtomicInteger sSessionCommittedChars = new AtomicInteger(0);
    private static final AtomicInteger sActiveComposingLen = new AtomicInteger(0);
    private static final DirectStreamEditorSync sDirectSync = new DirectStreamEditorSync();
    private static volatile boolean sDirectEditorInsert = false;
    private static volatile boolean sComposingNeedsSpace = false;
    private static volatile String sModalCommittedPrefix = "";
    private static volatile String sModalCurrentPartial = "";
    private static StreamingTranscriptBuffer sWorkerStreamBuffer; // WORKER thread only
    private static long sWorkerStreamSessionId = -1L; // WORKER thread only
    private static TinyAsrNative.LiveSession sWorkerTinySession; // WORKER thread only
    private static long sWorkerTinySessionId = -1L; // WORKER thread only

    private VoiceRuntime() {}

    public static void seedAppContext(Context ctx) {
        if (ctx != null && sAppContext == null) {
            sAppContext = ctx.getApplicationContext();
        }
    }

    public static Context getAppContext() {
        InputMethodService ims = sImsRef.get();
        if (ims != null) {
            seedAppContext(ims);
            return ims.getApplicationContext();
        }
        return sAppContext;
    }

    public static InputMethodService getActiveIms() {
        return sImsRef.get();
    }

    public static boolean isRecording() {
        return sRecording.get();
    }

    public static boolean isPaused() {
        return sPaused.get();
    }

    // ---- Bytecode hook entry points ----

    public static void onInputViewStarted(Object imsObj) {
        if (imsObj instanceof InputMethodService) {
            InputMethodService ims = (InputMethodService) imsObj;
            sImsRef = new WeakReference<>(ims);
            seedAppContext(ims);
            preloadModelIfNeeded(ims.getApplicationContext());
        }
    }

    private static void preloadModelIfNeeded(Context ctx) {
        if (ctx == null || sRecording.get()) return;
        String provider = VoiceSettings.getProvider(ctx);
        final int threads = VoiceSettings.getThreads(ctx);
        if (VoiceSettings.PROVIDER_GIGAAM_DEV.equals(provider)) {
            final File model = VoiceModelManager.resolveActiveModelFile(ctx);
            if (model == null) return;
            if (TranscribeNative.isModelLoaded(model, threads)) return;
            if (!sPreloadQueued.compareAndSet(false, true)) return;
            WORKER.execute(() -> {
                try {
                    if (!TranscribeNative.isModelLoaded(model, threads)) {
                        TranscribeNative.preload(model, threads);
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "Model preload failed", t);
                } finally {
                    sPreloadQueued.set(false);
                }
            });
        } else if (VoiceSettings.PROVIDER_TINYASR.equals(provider)) {
            final File asr = TinyAsrModelManager.resolveActiveModelFile(ctx);
            final File vad = TinyAsrModelManager.resolveVadFile(ctx);
            if (asr == null || vad == null) return;
            if (TinyAsrNative.isModelLoaded(asr, vad, threads)) return;
            if (!sPreloadQueued.compareAndSet(false, true)) return;
            WORKER.execute(() -> {
                try {
                    if (!TinyAsrNative.isModelLoaded(asr, vad, threads)) {
                        TinyAsrNative.preload(asr, vad, threads);
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "TinyASR preload failed", t);
                } finally {
                    sPreloadQueued.set(false);
                }
            });
        }
    }

    public static void onInputWindowHidden() {
        if (sRecording.get()) {
            // Keyboard hidden by app (e.g. scrolling chat in Telegram):
            // finalize and keep the spoken text instead of discarding it.
            // Explicit Collapse (⌄) and Cancel buttons already stop with discard=true before hiding.
            stopAndTranscribe(false, "window_hidden");
        }
    }

    public static boolean onStartRecognition(Object p1, Object p2, Object p3) {
        Context ctx = getAppContext();
        if (ctx == null || !VoiceSettings.isInterceptEnabled(ctx)) {
            return false;
        }
        toggleOrStart(ctx, false);
        return true;
    }

    public static void onStopRecognition() {
        if (sRecording.get()) {
            stopAndTranscribe(false, "stop_recognition");
        }
    }

    /** Handles the Gboard mic button directly, bypassing stock Smart Dictation. */
    public static boolean onVoiceButtonPressed() {
        Context ctx = getAppContext();
        if (ctx == null || !VoiceSettings.isInterceptEnabled(ctx)) {
            return false;
        }
        if (sRecording.get()) {
            stopAndTranscribe(false, "voice_button");
        } else {
            startRecording(ctx);
        }
        return true;
    }

    public static void togglePauseFromOverlay() {
        if (!sRecording.get()) return;
        boolean nowPaused = !sPaused.get();
        sPaused.set(nowPaused);
        InputMethodService ims = sImsRef.get();
        if (ims != null) {
            VoiceDictationOverlay.setPaused(ims, nowPaused, sElapsedMs);
        }
    }

    public static void stopDictationFromOverlay() {
        InputMethodService ims = sImsRef.get();
        if (sRecording.get()) {
            if (ims != null) VoiceDictationOverlay.setStatus(ims, "Распознаю…");
            stopAndTranscribe(false, "overlay_done");
        } else if (ims != null) {
            VoiceDictationOverlay.setStatus(ims, "Распознаю…");
        }
    }

    public static void cancelDictationFromOverlay() {
        InputMethodService ims = sImsRef.get();
        if (sDirectEditorInsert && ims != null) {
            int activeLen = sDirectSync.getCommittedLength();
            if (activeLen > 0) {
                try {
                    InputConnection ic = ims.getCurrentInputConnection();
                    if (ic != null) {
                        CharSequence before = ic.getTextBeforeCursor(Math.min(activeLen + 4, 512), 0);
                        int del = sDirectSync.planCancelDelete(before == null ? null : before.toString());
                        ic.beginBatchEdit();
                        try {
                            ic.finishComposingText();
                            if (del > 0) {
                                ic.deleteSurroundingText(del, 0);
                            }
                        } finally {
                            ic.endBatchEdit();
                        }
                    } else {
                        sDirectSync.reset();
                    }
                } catch (Throwable ignored) {
                    sDirectSync.reset();
                }
            } else {
                sDirectSync.reset();
            }
            sActiveComposingLen.set(0);
            sComposingNeedsSpace = false;
        }
        sChunkEpoch.incrementAndGet();
        sModalCommittedPrefix = "";
        sModalCurrentPartial = "";
        stopAndTranscribe(true, "overlay_cancel");
        if (ims != null) VoiceDictationOverlay.dismiss(ims);
    }

    public static void openSettingsFromOverlay() {
        Context ctx = getAppContext();
        cancelDictationFromOverlay();
        if (ctx != null) openSettings(ctx);
    }

    public static void toggleDictationModeFromOverlay() {
        Context ctx = getAppContext();
        if (ctx == null) return;
        boolean nextStream = !VoiceSettings.isStreamMode(ctx);
        VoiceSettings.setDictationMode(ctx,
                nextStream ? VoiceSettings.DICTATION_MODE_STREAM : VoiceSettings.DICTATION_MODE_MODAL);
        if (sRecording.get()) {
            finishComposingBeforeSwitch();
            stopAndTranscribe(true, "switch_mode");
            final Context appCtx = ctx.getApplicationContext();
            MAIN.postDelayed(() -> startRecording(appCtx, false), 120L);
        }
    }

    public static void toggleInsertTargetFromOverlay() {
        Context ctx = getAppContext();
        if (ctx == null) return;
        boolean nextDirect = !VoiceSettings.isDirectEditorInsert(ctx);
        VoiceSettings.setInsertTarget(ctx,
                nextDirect ? VoiceSettings.INSERT_TARGET_EDITOR : VoiceSettings.INSERT_TARGET_MODAL);
        if (sRecording.get()) {
            finishComposingBeforeSwitch();
            stopAndTranscribe(true, "switch_insert_target");
            final Context appCtx = ctx.getApplicationContext();
            MAIN.postDelayed(() -> startRecording(appCtx, false), 120L);
        }
    }

    private static void finishComposingBeforeSwitch() {
        sDirectSync.reset();
        sActiveComposingLen.set(0);
        sComposingNeedsSpace = false;
    }

    private static int promoteActiveDirectPhrase() {
        int promoted = sDirectSync.getCommittedLength();
        sDirectSync.reset();
        sActiveComposingLen.set(0);
        sComposingNeedsSpace = false;
        if (promoted > 0) {
            sSessionCommittedChars.addAndGet(promoted);
        }
        return promoted;
    }

    private static void requestPhraseBufferReset() {
        sChunkEpoch.incrementAndGet();
        sResetBufferRequested.set(true);
    }

    public static void selectDictatedFromOverlay(boolean forceAll) {
        InputMethodService ims = sImsRef.get();
        if (ims == null) return;
        try {
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) return;
            if (sDirectEditorInsert) {
                int promoted = promoteActiveDirectPhrase();
                if (promoted > 0) {
                    requestPhraseBufferReset();
                }
            }
            ic.finishComposingText();
            int dictated = sSessionCommittedChars.get();
            if (!forceAll && sDirectEditorInsert && dictated > 0) {
                ExtractedText et = ic.getExtractedText(new ExtractedTextRequest(), 0);
                if (et != null && et.text != null) {
                    int end = Math.max(0, Math.min(et.selectionEnd, et.text.length()));
                    int start = Math.max(0, end - dictated);
                    if (end > start) {
                        ic.setSelection(start, end);
                        VoiceDictationOverlay.setStatus(ims, "Выделено надиктованное");
                        toast(ims, "Выделено надиктованное");
                        return;
                    }
                }
            }
            ic.performContextMenuAction(android.R.id.selectAll);
            VoiceDictationOverlay.setStatus(ims, "Выделено всё");
            toast(ims, "Выделено всё");
        } catch (Throwable ignored) {}
    }

    public static void copyFromOverlay() {
        InputMethodService ims = sImsRef.get();
        if (ims == null) return;
        try {
            if (!sDirectEditorInsert) {
                String modalText = buildModalDisplayText().trim();
                if (!modalText.isEmpty()) {
                    ClipboardManager cm = (ClipboardManager) ims.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("dictation", modalText));
                        VoiceDictationOverlay.flashCopyFeedback(ims, "Скопировано в буфер");
                        toast(ims, "Скопировано");
                        return;
                    }
                }
            }
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) {
                VoiceDictationOverlay.setStatus(ims, "Нет текста для копирования");
                return;
            }
            if (sDirectEditorInsert) {
                int promoted = promoteActiveDirectPhrase();
                if (promoted > 0) {
                    requestPhraseBufferReset();
                }
            }
            ic.finishComposingText();
            CharSequence sel = ic.getSelectedText(0);
            String toCopy = sel != null && sel.length() > 0 ? sel.toString() : null;
            if (toCopy == null) {
                int dictated = sSessionCommittedChars.get();
                if (dictated > 0) {
                    CharSequence before = ic.getTextBeforeCursor(dictated, 0);
                    if (before != null && before.length() > 0) {
                        toCopy = before.toString();
                    }
                }
            }
            if (toCopy == null) {
                ExtractedText et = ic.getExtractedText(new ExtractedTextRequest(), 0);
                if (et != null && et.text != null && et.text.length() > 0) {
                    toCopy = et.text.toString();
                }
            }
            if (toCopy != null && !toCopy.isEmpty()) {
                ClipboardManager cm = (ClipboardManager) ims.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("dictation", toCopy));
                    VoiceDictationOverlay.flashCopyFeedback(ims, "Скопировано в буфер");
                    toast(ims, "Скопировано");
                    return;
                }
            }
            ic.performContextMenuAction(android.R.id.copy);
            VoiceDictationOverlay.setStatus(ims, "Нет текста для копирования");
        } catch (Throwable ignored) {}
    }

    public static void clearDictatedFromOverlay(boolean clearAllField) {
        InputMethodService ims = sImsRef.get();
        if (ims == null) return;
        try {
            requestPhraseBufferReset();
            if (clearAllField) {
                sModalCommittedPrefix = "";
                sModalCurrentPartial = "";
                sDirectSync.reset();
                sActiveComposingLen.set(0);
                sSessionCommittedChars.set(0);
                sComposingNeedsSpace = false;
                VoiceDictationOverlay.updateTranscript(ims, "");
                InputConnection ic = ims.getCurrentInputConnection();
                if (ic != null) {
                    ic.finishComposingText();
                    ic.performContextMenuAction(android.R.id.selectAll);
                    ic.commitText("", 1);
                }
                VoiceDictationOverlay.setStatus(ims, "Поле очищено");
                return;
            }
            if (!sDirectEditorInsert) {
                boolean hadModal = !buildModalDisplayText().isEmpty();
                sModalCommittedPrefix = "";
                sModalCurrentPartial = "";
                VoiceDictationOverlay.updateTranscript(ims, "");
                if (hadModal) {
                    VoiceDictationOverlay.setStatus(ims, "Надиктованное удалено");
                    return;
                }
            }
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) return;
            int activeLen = sDirectSync.getCommittedLength();
            sDirectSync.reset();
            sActiveComposingLen.set(0);
            sComposingNeedsSpace = false;
            int dictated = sSessionCommittedChars.getAndSet(0);
            int totalToDelete = activeLen + dictated;
            boolean deletedAny = false;
            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                CharSequence sel = ic.getSelectedText(0);
                if (sel != null && sel.length() > 0) {
                    ic.commitText("", 1);
                    deletedAny = true;
                } else if (totalToDelete > 0) {
                    ic.deleteSurroundingText(totalToDelete, 0);
                    deletedAny = true;
                }
            } finally {
                ic.endBatchEdit();
            }
            if (deletedAny) {
                VoiceDictationOverlay.updateTranscript(ims, "");
            }
            if (deletedAny) {
                VoiceDictationOverlay.setStatus(ims, "Надиктованное удалено");
            } else {
                toast(ims, "Нечего стирать — удержите «Стереть» для очистки всего поля");
            }
        } catch (Throwable ignored) {}
    }

    public static void insertNewlineFromOverlay() {
        InputMethodService ims = sImsRef.get();
        if (ims == null) return;
        try {
            requestPhraseBufferReset();
            if (!sDirectEditorInsert) {
                String current = buildModalDisplayText();
                sModalCommittedPrefix = current + "\n";
                sModalCurrentPartial = "";
                VoiceDictationOverlay.updateTranscript(ims, sModalCommittedPrefix);
                return;
            }
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) return;
            promoteActiveDirectPhrase();
            ic.finishComposingText();
            ic.commitText("\n", 1);
            sSessionCommittedChars.addAndGet(1);
        } catch (Throwable ignored) {}
    }

    public static void deleteLastWordFromOverlay() {
        InputMethodService ims = sImsRef.get();
        if (ims == null) return;
        try {
            requestPhraseBufferReset();
            if (!sDirectEditorInsert) {
                String current = buildModalDisplayText();
                if (!current.isEmpty()) {
                    int i = current.length() - 1;
                    while (i > 0 && Character.isWhitespace(current.charAt(i))) i--;
                    while (i > 0 && !Character.isWhitespace(current.charAt(i - 1))) i--;
                    String trimmed = current.substring(0, i);
                    sModalCommittedPrefix = trimmed;
                    sModalCurrentPartial = "";
                    VoiceDictationOverlay.updateTranscript(ims, trimmed);
                    return;
                }
            }
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) return;
            promoteActiveDirectPhrase();
            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                CharSequence sel = ic.getSelectedText(0);
                if (sel != null && sel.length() > 0) {
                    ic.commitText("", 1);
                    int cur = sSessionCommittedChars.get();
                    sSessionCommittedChars.set(Math.max(0, cur - sel.length()));
                    return;
                }
                CharSequence before = ic.getTextBeforeCursor(64, 0);
                if (before == null || before.length() == 0) return;
                String s = before.toString();
                int i = s.length() - 1;
                while (i > 0 && Character.isWhitespace(s.charAt(i))) i--;
                while (i > 0 && !Character.isWhitespace(s.charAt(i - 1))) i--;
                int count = Math.max(1, s.length() - i);
                ic.deleteSurroundingText(count, 0);
                int cur = sSessionCommittedChars.get();
                sSessionCommittedChars.set(Math.max(0, cur - count));
            } finally {
                ic.endBatchEdit();
            }
        } catch (Throwable ignored) {}
    }

    private static String buildModalDisplayText() {
        return joinModalText(sModalCommittedPrefix, sModalCurrentPartial);
    }

    private static String joinModalText(String prefix, String tail) {
        String p = prefix == null ? "" : prefix;
        String t = tail == null ? "" : tail.trim();
        if (p.isEmpty()) return t;
        if (t.isEmpty()) return p;
        char last = p.charAt(p.length() - 1);
        if (Character.isWhitespace(last) || last == '(' || last == '[' || last == '"') {
            return p + t;
        }
        return p + " " + t;
    }

    public static void switchProviderFromOverlay(String newProvider) {
        Context ctx = getAppContext();
        if (ctx == null || newProvider == null || newProvider.isEmpty()) return;
        String current = VoiceSettings.getProvider(ctx);
        if (newProvider.equals(current)) return;
        VoiceSettings.setProvider(ctx, newProvider);
        boolean wasRecording = sRecording.get();
        if (wasRecording) {
            stopAndTranscribe(true, "switch_provider");
            final Context appCtx = ctx.getApplicationContext();
            MAIN.postDelayed(() -> startRecording(appCtx, false), 120L);
        } else {
            preloadModelIfNeeded(ctx);
        }
    }

    public static boolean onSmartDictationStart(Object dictation) {
        Context ctx = getAppContext();
        if (ctx == null || !VoiceSettings.isInterceptEnabled(ctx)) {
            sSmartDictationIntercept.set(false);
            return false;
        }
        sSmartDictationIntercept.set(true);
        toggleOrStart(ctx, false);
        return true;
    }

    public static void onSmartDictationStop(Object dictation) {
        sSmartDictationIntercept.set(false);
        // Do not let Gboard's internal Smart Dictation idle/failsafe timers abort an active
        // GigaAM overlay recording; explicit Done/Cancel, mic toggle, spacebar release, or
        // hiding the keyboard will stop the session cleanly.
        if (sRecording.get()) {
            Log.i(TAG, "Ignoring stock smart_dictation_stop while GigaAM recording is active");
        }
    }

    public static boolean isSmartDictationActive() {
        Context ctx = getAppContext();
        if (ctx == null || !VoiceSettings.isInterceptEnabled(ctx)) {
            return true; // let stock Smart Dictation run
        }
        return !sSmartDictationIntercept.get();
    }

    // Gboard binds collapse_keyboard to this shared header slot in voice mode.
    private static boolean hitsVoiceCollapse(View view, MotionEvent event) {
        if (view == null) return false;
        int id = view.getResources().getIdentifier("key_pos_header_end_extra_key", "id",
                view.getContext().getPackageName());
        View key = id == 0 ? null : view.getRootView().findViewById(id);
        if (key == null || !key.isShown() || !key.isEnabled()) return false;
        int[] xy = new int[2];
        key.getLocationOnScreen(xy);
        float x = event.getRawX() - xy[0], y = event.getRawY() - xy[1];
        return x >= 0 && x < key.getWidth() && y >= 0 && y < key.getHeight();
    }

    private static final android.os.Handler sGigaTileHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private static volatile boolean sGigaTileLongPressConsumed = false;
    private static volatile boolean sGigaTileTracking = false;
    private static volatile boolean sGigaTileDispatchingCancel = false;
    private static float sGigaTileDownX = 0f;
    private static float sGigaTileDownY = 0f;
    private static java.lang.ref.WeakReference<View> sGigaTileHostRef = new java.lang.ref.WeakReference<>(null);
    private static final Runnable sGigaTileLongPressTask = () -> {
        if (!sGigaTileTracking) return;
        sGigaTileTracking = false;
        sGigaTileLongPressConsumed = true;
        View host = sGigaTileHostRef.get();
        if (host != null) {
            try {
                host.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                long now = android.os.SystemClock.uptimeMillis();
                MotionEvent cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, sGigaTileDownX, sGigaTileDownY, 0);
                sGigaTileDispatchingCancel = true;
                try {
                    host.dispatchTouchEvent(cancel);
                } finally {
                    sGigaTileDispatchingCancel = false;
                    cancel.recycle();
                }
            } catch (Throwable ignored) {}
            openQuickMenu(host.getContext());
        }
    };

    private static void openQuickMenu(Context ctx) {
        if (ctx == null) return;
        try {
            android.content.Intent intent = new android.content.Intent(ctx, VoiceSettingsActivity.class);
            intent.putExtra("quick_menu", true);
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
        } catch (Throwable ignored) {}
    }

    private static boolean hitsGigaTile(View root, MotionEvent event) {
        if (root == null || event == null) return false;
        int[] rootLoc = new int[2];
        root.getLocationOnScreen(rootLoc);
        float rx = rootLoc[0] + event.getX();
        float ry = rootLoc[1] + event.getY();
        return findGigaTileAt(root, rx, ry);
    }

    private static boolean findGigaTileAt(View v, float rx, float ry) {
        if (v == null || v.getVisibility() != View.VISIBLE) return false;
        int[] loc = new int[2];
        v.getLocationOnScreen(loc);
        if (rx < loc[0] || rx > loc[0] + v.getWidth() || ry < loc[1] || ry > loc[1] + v.getHeight()) {
            return false;
        }
        CharSequence cd = v.getContentDescription();
        if (cd != null && "GigaAM".contentEquals(cd)) return true;
        if (v instanceof android.widget.TextView tv) {
            CharSequence t = tv.getText();
            if (t != null && "GigaAM".contentEquals(t)) return true;
        }
        if (v instanceof android.view.ViewGroup vg) {
            for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                if (findGigaTileAt(vg.getChildAt(i), rx, ry)) return true;
            }
        }
        return false;
    }

    public static boolean onSoftKeyboardTouch(View view, MotionEvent event) {
        if (view != null) seedAppContext(view.getContext());
        if (sGigaTileDispatchingCancel) return false;
        if (sRecording.get() && event != null && event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            InputMethodService ims = sImsRef.get();
            if (ims != null && hitsVoiceCollapse(view, event)) {
                stopAndTranscribe(true, "voice_header_collapse");
                ims.requestHideSelf(0);
                return true;
            }
            if (System.currentTimeMillis() - sRecordStartedAt > 350L) {
                stopAndTranscribe(false, "keyboard_touch");
                return true;
            }
        }
        if (!sRecording.get() && view != null && event != null) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                sGigaTileLongPressConsumed = false;
                sGigaTileHandler.removeCallbacks(sGigaTileLongPressTask);
                if (hitsGigaTile(view, event)) {
                    sGigaTileTracking = true;
                    sGigaTileDownX = event.getX();
                    sGigaTileDownY = event.getY();
                    sGigaTileHostRef = new java.lang.ref.WeakReference<>(view);
                    sGigaTileHandler.postDelayed(sGigaTileLongPressTask, 500L);
                } else {
                    sGigaTileTracking = false;
                }
            } else if (action == MotionEvent.ACTION_MOVE && sGigaTileTracking) {
                int slop = android.view.ViewConfiguration.get(view.getContext()).getScaledTouchSlop();
                float dx = event.getX() - sGigaTileDownX;
                float dy = event.getY() - sGigaTileDownY;
                if (dx * dx + dy * dy > slop * slop) {
                    sGigaTileTracking = false;
                    sGigaTileHandler.removeCallbacks(sGigaTileLongPressTask);
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                sGigaTileTracking = false;
                sGigaTileHandler.removeCallbacks(sGigaTileLongPressTask);
                if (sGigaTileLongPressConsumed) {
                    sGigaTileLongPressConsumed = false;
                    return true;
                }
            }
        }
        return false;
    }

    // ---- Public triggers (spacebar / test) ----

    public static void startFromSpacebar(Context ctx) {
        seedAppContext(ctx);
        if (!sRecording.get()) {
            startRecording(ctx, true);
        }
    }

    public static void stopFromSpacebar() {
        if (sRecording.get()) {
            InputMethodService ims = sImsRef.get();
            if (ims != null) VoiceDictationOverlay.setStatus(ims, "Распознаю…");
            stopAndTranscribe(false, "spacebar_release");
        }
    }

    public static void toggleOrStart(Context ctx, boolean forceStart) {
        seedAppContext(ctx);
        if (sRecording.get()) {
            if (!forceStart) stopAndTranscribe(false, "toggle");
            return;
        }
        startRecording(ctx);
    }

    private static void startRecording(Context ctx) {
        startRecording(ctx, false);
    }

    private static void startRecording(Context ctx, boolean pushToTalk) {
        if (ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            toast(ctx, "Нужен доступ к микрофону");
            launchSetup(ctx);
            return;
        }
        String provider = VoiceSettings.getProvider(ctx);
        if (VoiceSettings.PROVIDER_GIGAAM_DEV.equals(provider)) {
            File model = VoiceModelManager.resolveActiveModelFile(ctx);
            if (model == null) {
                toast(ctx, "Модель GigaAM не скачана. Откройте настройки Gboard ASR Patches.");
                openSettings(ctx);
                return;
            }
        } else if (VoiceSettings.PROVIDER_TINYASR.equals(provider)) {
            if (!TinyAsrModelManager.isActiveModelReady(ctx)) {
                toast(ctx, "Модель TinyASR не скачана. Откройте настройки голоса.");
                openSettings(ctx);
                return;
            }
        } else if (VoiceSettings.PROVIDER_ELEVENLABS.equals(provider) && VoiceSettings.getElevenLabsKey(ctx).isEmpty()) {
            toast(ctx, "Укажите API-ключ ElevenLabs в настройках");
            openSettings(ctx);
            return;
        } else if (VoiceSettings.PROVIDER_DEEPGRAM.equals(provider) && VoiceSettings.getDeepgramKey(ctx).isEmpty()) {
            toast(ctx, "Укажите API-ключ Deepgram в настройках");
            openSettings(ctx);
            return;
        } else if (VoiceSettings.PROVIDER_GROQ.equals(provider) && VoiceSettings.getGroqKey(ctx).isEmpty()) {
            toast(ctx, "Укажите API-ключ Groq в настройках");
            openSettings(ctx);
            return;
        }

        if (!sRecording.compareAndSet(false, true)) return;
        sDiscard.set(false);
        sPaused.set(false);
        sElapsedMs = 0L;
        sStopReason = "max_duration";
        final boolean streamMode = VoiceSettings.isStreamMode(ctx);
        final boolean localStreamSupported = streamMode && (VoiceSettings.PROVIDER_GIGAAM_DEV.equals(provider)
                || VoiceSettings.PROVIDER_TINYASR.equals(provider));
        final boolean directEditorInsert = !pushToTalk && localStreamSupported && VoiceSettings.isDirectEditorInsert(ctx);
        sChunkEpoch.incrementAndGet();
        sResetBufferRequested.set(false);
        sSessionCommittedChars.set(0);
        sActiveComposingLen.set(0);
        sDirectSync.reset();
        sDirectEditorInsert = directEditorInsert;
        sComposingNeedsSpace = false;
        sModalCommittedPrefix = "";
        sModalCurrentPartial = "";

        final long sessionId = sSessionSeq.incrementAndGet();
        sRecordStartedAt = System.currentTimeMillis();
        Log.i(TAG, "[s=" + sessionId + "] start mode=" + (streamMode ? "stream" : "modal")
                + " ptt=" + pushToTalk
                + " localStream=" + localStreamSupported
                + " directInsert=" + directEditorInsert + " provider=" + provider);
        final InputMethodService activeIms = sImsRef.get();
        if (activeIms != null) {
            VoiceDictationOverlay.show(activeIms, streamMode, localStreamSupported, directEditorInsert, pushToTalk);
        } else {
            toast(ctx, "Слушаю… (нажмите ещё раз для вставки)");
        }

        final Context appCtx = ctx.getApplicationContext();
        final String activeProvider = provider;
        Thread t = new Thread(() -> recordLoop(appCtx, sessionId, activeProvider, localStreamSupported, directEditorInsert), "gboard-voice-rec");
        sRecordThread = t;
        t.start();
    }

    private static void stopAndTranscribe(boolean discard, String reason) {
        sStopReason = reason == null ? "unknown" : reason;
        if (discard) {
            sDiscard.set(true);
            sSessionSeq.incrementAndGet();
        }
        sPaused.set(false);
        sRecording.set(false);
        if (discard) {
            InputMethodService ims = sImsRef.get();
            if (ims != null) VoiceDictationOverlay.dismiss(ims);
        }
    }

    private static AudioRecord openRecorder(int bufSize) {
        AudioRecord recorder = new AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufSize);
        if (recorder.getState() != AudioRecord.STATE_INITIALIZED) {
            try { recorder.release(); } catch (Throwable ignored) {}
            throw new IllegalStateException("AudioRecord не инициализирован");
        }
        try {
            recorder.startRecording();
        } catch (Throwable t) {
            try { recorder.release(); } catch (Throwable ignored) {}
            throw t;
        }
        return recorder;
    }

    private static void releaseRecorder(AudioRecord recorder) {
        if (recorder == null) return;
        try { recorder.stop(); } catch (Throwable ignored) {}
        try { recorder.release(); } catch (Throwable ignored) {}
    }

    private static void recordLoop(
            Context ctx,
            long sessionId,
            String provider,
            boolean localStreamEnabled,
            boolean directEditorInsert) {
        final boolean isTinyAsr = VoiceSettings.PROVIDER_TINYASR.equals(provider);
        int minBuf = AudioRecord.getMinBufferSize(
                SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
        int bufSize = Math.max(minBuf * 2, SAMPLE_RATE / 2);
        AudioRecord recorder = null;
        List<short[]> chunks = new ArrayList<>();
        int totalSamples = 0;
        int maxSamples = SAMPLE_RATE * MAX_RECORD_SECONDS;
        double peakRms = 0.0;
        final String micSensitivity = VoiceSettings.getMicSensitivity(ctx);
        StreamSpeechGate speechGate = new StreamSpeechGate(micSensitivity);
        final float maxMicGain = speechGate.getMaxGain();
        final float minGainPeak = speechGate.getMinGainPeak();
        final float targetMicPeak = speechGate.getTargetPeak();
        final String[] lastTinyPreview = { "" };
        long lastPartialAt = 0L;
        int lastPartialSamples = 0;
        int tinyPushedSamples = 0;
        final AtomicBoolean partialQueued = new AtomicBoolean(false);
        final AtomicLong adaptiveIntervalMs = new AtomicLong(STREAM_PARTIAL_INTERVAL_MS);

        try {
            short[] buf = new short[2048];
            InputMethodService overlayIms = sImsRef.get();
            long elapsedMs = 0L;
            long lastTickAt = SystemClock.elapsedRealtime();
            long lastLevelAt = 0L;
            while (sRecording.get() && totalSamples < maxSamples) {
                if (sResetBufferRequested.compareAndSet(true, false)) {
                    chunks.clear();
                    totalSamples = 0;
                    lastPartialSamples = 0;
                    tinyPushedSamples = 0;
                    speechGate.reset();
                    lastPartialAt = 0L;
                    WORKER.execute(() -> {
                        if (localStreamEnabled && isTinyAsr) {
                            closeTinySession(sessionId);
                        } else if (localStreamEnabled) {
                            clearStreamBuffer(sessionId);
                        }
                    });
                }
                if (sPaused.get()) {
                    releaseRecorder(recorder);
                    recorder = null;
                    if (totalSamples >= SAMPLE_RATE / 5) {
                        final float[] pausePcm = flattenPcm(chunks, totalSamples);
                        final float pausePeakAbs = speechGate.getSessionPeakAbs();
                        StreamSpeechGate.applyGainInPlace(pausePcm, pausePeakAbs, maxMicGain, minGainPeak, targetMicPeak);
                        final int pushedBeforePause = tinyPushedSamples;
                        final int pauseEpoch = sChunkEpoch.incrementAndGet();
                        chunks.clear();
                        totalSamples = 0;
                        lastPartialSamples = 0;
                        tinyPushedSamples = 0;
                        speechGate.reset();
                        lastTinyPreview[0] = "";
                        lastPartialAt = 0L;
                        InputMethodService pauseIms = sImsRef.get();
                        if (pauseIms != null) {
                            VoiceDictationOverlay.setStatus(pauseIms, "Распознаю…");
                        }
                        WORKER.execute(() -> {
                            try {
                                if (sDiscard.get() || sSessionSeq.get() != sessionId
                                        || sChunkEpoch.get() != pauseEpoch) {
                                    if (localStreamEnabled && isTinyAsr) closeTinySession(sessionId);
                                    return;
                                }
                                String rawText;
                                if (localStreamEnabled && isTinyAsr) {
                                    TinyAsrNative.LiveSession session = sWorkerTinySessionId == sessionId ? sWorkerTinySession : null;
                                    if (session != null) {
                                        try {
                                            int rem = pausePcm.length - pushedBeforePause;
                                            if (rem > 0) {
                                                session.push(pausePcm, pushedBeforePause, rem);
                                            }
                                            rawText = session.finish();
                                        } finally {
                                            sWorkerTinySession = null;
                                            sWorkerTinySessionId = -1L;
                                        }
                                    } else {
                                        rawText = transcribeWithTinyAsrLocal(ctx, pausePcm);
                                    }
                                } else if (localStreamEnabled) {
                                    StreamingTranscriptBuffer streamBuf = getOrCreateStreamBuffer(sessionId);
                                    rawText = streamBuf.decodeFull(
                                            pausePcm,
                                            pausePcm.length,
                                            slice -> transcribeWithGigaAmLocal(ctx, slice),
                                            null);
                                    clearStreamBuffer(sessionId);
                                } else {
                                    rawText = transcribeWithConfiguredProvider(ctx, pausePcm);
                                }
                                String flushed = deduplicatePhrase(rawText);
                                if (sDiscard.get() || sSessionSeq.get() != sessionId
                                        || sChunkEpoch.get() != pauseEpoch) {
                                    return;
                                }
                                if (!flushed.isEmpty()) {
                                    commitPauseFlush(sessionId, pauseEpoch, directEditorInsert, flushed);
                                } else if (sPaused.get()) {
                                    InputMethodService curIms = sImsRef.get();
                                    if (curIms != null) {
                                        VoiceDictationOverlay.setStatus(curIms, "На паузе");
                                    }
                                }
                            } catch (Throwable t) {
                                Log.w(TAG, "[s=" + sessionId + "] pause flush failed", t);
                                if (sPaused.get()) {
                                    InputMethodService curIms = sImsRef.get();
                                    if (curIms != null) {
                                        VoiceDictationOverlay.setStatus(curIms, "На паузе");
                                    }
                                }
                            }
                        });
                    }
                    while (sRecording.get() && sPaused.get() && totalSamples < maxSamples) {
                        if (sResetBufferRequested.compareAndSet(true, false)) {
                            chunks.clear();
                            totalSamples = 0;
                            lastPartialSamples = 0;
                            tinyPushedSamples = 0;
                            speechGate.reset();
                            lastTinyPreview[0] = "";
                            lastPartialAt = 0L;
                            WORKER.execute(() -> {
                                if (localStreamEnabled && isTinyAsr) {
                                    closeTinySession(sessionId);
                                } else if (localStreamEnabled) {
                                    clearStreamBuffer(sessionId);
                                }
                            });
                        }
                        try {
                            Thread.sleep(25L);
                        } catch (InterruptedException ignored) {
                            break;
                        }
                    }
                    lastTickAt = SystemClock.elapsedRealtime();
                    continue;
                }
                if (recorder == null) {
                    recorder = openRecorder(bufSize);
                    lastTickAt = SystemClock.elapsedRealtime();
                }
                int read = recorder.read(buf, 0, buf.length);
                long now = SystemClock.elapsedRealtime();
                if (read > 0) {
                    elapsedMs += now - lastTickAt;
                    lastTickAt = now;
                    sElapsedMs = elapsedMs;
                    short[] copy = new short[read];
                    System.arraycopy(buf, 0, copy, 0, read);
                    chunks.add(copy);
                    totalSamples += read;

                    double sumSquares = 0.0;
                    int chunkMaxAbs = 0;
                    for (short s : copy) {
                        sumSquares += (double) s * (double) s;
                        int a = s == Short.MIN_VALUE ? 32768 : Math.abs((int) s);
                        if (a > chunkMaxAbs) chunkMaxAbs = a;
                    }
                    double rms = Math.sqrt(sumSquares / read);
                    if (rms > peakRms) peakRms = rms;
                    speechGate.observePeakAbs(chunkMaxAbs / 32768.0f);
                    boolean speechSeen = speechGate.onChunkRms(rms);

                    if (overlayIms != null && now - lastLevelAt >= 100L) {
                        lastLevelAt = now;
                        int level = StreamSpeechGate.computeVisualLevel(rms, peakRms);
                        VoiceDictationOverlay.updateLevel(overlayIms, level, elapsedMs);
                    }

                    if (localStreamEnabled && isTinyAsr) {
                        int pendingSamples = totalSamples - tinyPushedSamples;
                        if (!partialQueued.get() && pendingSamples >= 4000) {
                            final float[] delta = flattenPcmRange(chunks, tinyPushedSamples, totalSamples);
                            final float deltaPeakAbs = speechGate.getSessionPeakAbs();
                            StreamSpeechGate.applyGainInPlace(delta, deltaPeakAbs, maxMicGain, minGainPeak, targetMicPeak);
                            tinyPushedSamples = totalSamples;
                            final int epoch = sChunkEpoch.get();
                            partialQueued.set(true);
                            WORKER.execute(() -> {
                                try {
                                    if (!sRecording.get() || sDiscard.get()
                                            || sSessionSeq.get() != sessionId
                                            || sChunkEpoch.get() != epoch) {
                                        return;
                                    }
                                    TinyAsrNative.LiveSession session = getOrCreateTinySession(ctx, sessionId);
                                    String preview = session.push(delta, 0, delta.length);
                                    if (sRecording.get() && !sDiscard.get()
                                            && sSessionSeq.get() == sessionId
                                            && sChunkEpoch.get() == epoch
                                            && preview != null && !preview.isEmpty()
                                            && !preview.equals(lastTinyPreview[0])) {
                                        lastTinyPreview[0] = preview;
                                        Log.i(TAG, "[s=" + sessionId + "] tiny partial chars="
                                                + preview.length() + " direct=" + directEditorInsert);
                                        onStreamPartial(sessionId, epoch, directEditorInsert, preview);
                                    }
                                } catch (Throwable t) {
                                    Log.w(TAG, "[s=" + sessionId + "] TinyASR stream push failed", t);
                                } finally {
                                    partialQueued.set(false);
                                }
                            });
                        }
                    } else if (localStreamEnabled
                            && speechSeen
                            && !partialQueued.get()
                            && totalSamples - lastPartialSamples >= STREAM_MIN_NEW_SAMPLES
                            && now - lastPartialAt >= adaptiveIntervalMs.get()) {
                        lastPartialAt = now;
                        lastPartialSamples = totalSamples;
                        final float[] snapshot = flattenPcm(chunks, totalSamples);
                        final float snapPeakAbs = speechGate.getSessionPeakAbs();
                        StreamSpeechGate.applyGainInPlace(snapshot, snapPeakAbs, maxMicGain, minGainPeak, targetMicPeak);
                        final int epoch = sChunkEpoch.get();
                        partialQueued.set(true);
                        WORKER.execute(() -> {
                            File modelFile = VoiceModelManager.resolveActiveModelFile(ctx);
                            int threads = VoiceSettings.getThreads(ctx);
                            boolean wasModelWarm = modelFile != null && TranscribeNative.isModelLoaded(modelFile, threads);
                            long pt0 = SystemClock.elapsedRealtime();
                            try {
                                if (!sRecording.get() || sDiscard.get()
                                        || sSessionSeq.get() != sessionId
                                        || sChunkEpoch.get() != epoch) {
                                    return;
                                }
                                StreamingTranscriptBuffer streamBuf = getOrCreateStreamBuffer(sessionId);
                                String preview = streamBuf.decodeFull(
                                        snapshot,
                                        snapshot.length,
                                        slice -> transcribeWithGigaAmLocal(ctx, slice),
                                        (idx, from, to, rawChars, totalChars, ms) -> Log.i(
                                                TAG,
                                                "[s=" + sessionId + "] chunk#" + idx
                                                        + " [" + formatSec(from) + ".." + formatSec(to) + "s]"
                                                        + " rawChars=" + rawChars + " totalChars=" + totalChars
                                                        + " ms=" + ms));
                                long pMs = SystemClock.elapsedRealtime() - pt0;
                                Log.i(TAG, "[s=" + sessionId + "] partial dur=" + formatSec(snapshot.length)
                                        + "s chars=" + (preview == null ? 0 : preview.length())
                                        + " direct=" + directEditorInsert + " ms=" + pMs);
                                if (sRecording.get() && !sDiscard.get()
                                        && sSessionSeq.get() == sessionId
                                        && sChunkEpoch.get() == epoch
                                        && preview != null && !preview.isEmpty()) {
                                    onStreamPartial(sessionId, epoch, directEditorInsert, preview);
                                }
                            } catch (Throwable t) {
                                Log.w(TAG, "[s=" + sessionId + "] stream partial failed ("
                                        + formatSec(snapshot.length) + "s)", t);
                            } finally {
                                if (wasModelWarm) {
                                    long spent = SystemClock.elapsedRealtime() - pt0;
                                    long next = Math.max(STREAM_PARTIAL_INTERVAL_MS,
                                            Math.min(STREAM_MAX_PARTIAL_INTERVAL_MS, (spent * 3L) / 2L));
                                    adaptiveIntervalMs.set(next);
                                } else {
                                    adaptiveIntervalMs.set(STREAM_PARTIAL_INTERVAL_MS);
                                }
                                partialQueued.set(false);
                            }
                        });
                    }
                } else {
                    lastTickAt = now;
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "[s=" + sessionId + "] Recording failed", t);
            toast(ctx, "Ошибка записи: " + t.getMessage());
            sRecording.set(false);
            InputMethodService ims = sImsRef.get();
            if (ims != null) VoiceDictationOverlay.dismiss(ims);
            if (localStreamEnabled && isTinyAsr) {
                WORKER.execute(() -> closeTinySession(sessionId));
            }
            return;
        } finally {
            sRecording.set(false);
            sPaused.set(false);
            releaseRecorder(recorder);
        }

        final String stopReason = sStopReason;
        final double sessionPeakRms = peakRms;
        if (sDiscard.get() || sSessionSeq.get() != sessionId || totalSamples < SAMPLE_RATE / 5 || !speechGate.isSpeechSeen()) {
            Log.i(TAG, "[s=" + sessionId + "] aborted reason=" + stopReason
                    + " discard=" + sDiscard.get() + " dur=" + formatSec(totalSamples)
                    + "s peakRms=" + Math.round(sessionPeakRms));
            WORKER.execute(() -> {
                if (localStreamEnabled && isTinyAsr) {
                    closeTinySession(sessionId);
                }
                if (!sDiscard.get() && sSessionSeq.get() == sessionId) {
                    if (directEditorInsert) {
                        MAIN.post(() -> {
                            if (sSessionCommittedChars.get() > 0 || sActiveComposingLen.get() > 0) {
                                finishDirectSession(sessionId, null);
                            } else {
                                toast(ctx, "Речь не распознана");
                                InputMethodService ims = sImsRef.get();
                                if (ims != null) VoiceDictationOverlay.dismiss(ims);
                            }
                        });
                    } else if (!sModalCommittedPrefix.trim().isEmpty()) {
                        commitTextToEditor(sessionId, sModalCommittedPrefix);
                    } else {
                        toast(ctx, "Речь не распознана");
                        InputMethodService ims = sImsRef.get();
                        if (ims != null) VoiceDictationOverlay.dismiss(ims);
                    }
                }
            });
            return;
        }

        final int pushedBeforeFinish = tinyPushedSamples;
        final float[] finalPcm = flattenPcm(chunks, totalSamples);
        final float appliedFinalGain = StreamSpeechGate.applyGainInPlace(
                finalPcm, speechGate.getSessionPeakAbs(), maxMicGain, minGainPeak, targetMicPeak);
        WORKER.execute(() -> {
            try {
                if (sDiscard.get() || sSessionSeq.get() != sessionId) {
                    if (localStreamEnabled && isTinyAsr) closeTinySession(sessionId);
                    return;
                }
                long t0 = System.currentTimeMillis();
                String rawText;
                int chunkCount = 0;
                if (localStreamEnabled && isTinyAsr) {
                    TinyAsrNative.LiveSession session = sWorkerTinySessionId == sessionId ? sWorkerTinySession : null;
                    if (session != null) {
                        try {
                            int remaining = finalPcm.length - pushedBeforeFinish;
                            if (remaining > 0) {
                                session.push(finalPcm, pushedBeforeFinish, remaining);
                            }
                            rawText = session.finish();
                        } finally {
                            sWorkerTinySession = null;
                            sWorkerTinySessionId = -1L;
                        }
                    } else {
                        rawText = transcribeWithTinyAsrLocal(ctx, finalPcm);
                    }
                } else if (localStreamEnabled) {
                    StreamingTranscriptBuffer streamBuf = getOrCreateStreamBuffer(sessionId);
                    rawText = streamBuf.decodeFull(
                            finalPcm,
                            finalPcm.length,
                            slice -> transcribeWithGigaAmLocal(ctx, slice),
                            (idx, from, to, rawChars, totalChars, ms) -> Log.i(
                                    TAG,
                                    "[s=" + sessionId + "] chunk#" + idx
                                            + " [" + formatSec(from) + ".." + formatSec(to) + "s]"
                                            + " rawChars=" + rawChars + " totalChars=" + totalChars
                                            + " ms=" + ms));
                    chunkCount = streamBuf.getChunkCount();
                    clearStreamBuffer(sessionId);
                } else {
                    rawText = transcribeWithConfiguredProvider(ctx, finalPcm);
                }
                String text = deduplicatePhrase(rawText);
                long ms = System.currentTimeMillis() - t0;
                Log.i(TAG, "[s=" + sessionId + "] final mode=" + (localStreamEnabled ? "stream" : "modal")
                        + " reason=" + stopReason
                        + " dur=" + formatSec(finalPcm.length) + "s"
                        + " peakRms=" + Math.round(sessionPeakRms) + " sens=" + micSensitivity + " gain=" + String.format(java.util.Locale.US, "%.1fx", appliedFinalGain)
                        + " chunks=" + chunkCount
                        + " rawChars=" + (rawText == null ? 0 : rawText.length())
                        + " outChars=" + text.length()
                        + " ms=" + ms);
                if (sDiscard.get() || sSessionSeq.get() != sessionId) return;
                if (directEditorInsert) {
                    finishDirectSession(sessionId, text);
                } else {
                    String combined = joinModalText(sModalCommittedPrefix, text);
                    if (!combined.trim().isEmpty()) {
                        commitTextToEditor(sessionId, combined);
                    } else {
                        toast(ctx, "Речь не распознана");
                        InputMethodService ims = sImsRef.get();
                        if (ims != null) VoiceDictationOverlay.dismiss(ims);
                    }
                }
            } catch (Throwable t) {
                Log.e(TAG, "[s=" + sessionId + "] Transcription failed", t);
                toast(ctx, "Ошибка распознавания: " + t.getMessage());
                InputMethodService ims = sImsRef.get();
                if (ims != null) VoiceDictationOverlay.dismiss(ims);
            }
        });
    }

    private static float[] flattenPcm(List<short[]> chunks, int totalSamples) {
        float[] pcm = new float[totalSamples];
        int pos = 0;
        for (short[] c : chunks) {
            for (short s : c) {
                pcm[pos++] = s / 32768.0f;
            }
        }
        return pcm;
    }

    private static float[] flattenPcmRange(List<short[]> chunks, int startSample, int endSample) {
        int len = Math.max(0, endSample - startSample);
        float[] pcm = new float[len];
        if (len == 0) return pcm;
        int cursor = 0;
        int dst = 0;
        for (short[] c : chunks) {
            int chunkEnd = cursor + c.length;
            if (chunkEnd <= startSample) {
                cursor = chunkEnd;
                continue;
            }
            if (cursor >= endSample) break;
            int from = Math.max(0, startSample - cursor);
            int to = Math.min(c.length, endSample - cursor);
            for (int i = from; i < to; i++) {
                pcm[dst++] = c[i] / 32768.0f;
            }
            cursor = chunkEnd;
        }
        return pcm;
    }

    private static TinyAsrNative.LiveSession getOrCreateTinySession(Context ctx, long sessionId) {
        if (sWorkerTinySession != null && sWorkerTinySessionId == sessionId) {
            return sWorkerTinySession;
        }
        if (sWorkerTinySession != null) {
            sWorkerTinySession.close();
            sWorkerTinySession = null;
            sWorkerTinySessionId = -1L;
        }
        File asr = TinyAsrModelManager.resolveActiveModelFile(ctx);
        File vad = TinyAsrModelManager.resolveVadFile(ctx);
        if (asr == null || vad == null) {
            throw new IllegalStateException("Модель TinyASR не скачана");
        }
        String lang = TinyAsrModelManager.resolveEffectiveLanguage(ctx);
        sWorkerTinySession = TinyAsrNative.openLiveSession(asr, vad, lang, VoiceSettings.getThreads(ctx));
        sWorkerTinySessionId = sessionId;
        return sWorkerTinySession;
    }

    private static void closeTinySession(long sessionId) {
        if (sWorkerTinySession != null && sWorkerTinySessionId == sessionId) {
            sWorkerTinySession.close();
            sWorkerTinySession = null;
            sWorkerTinySessionId = -1L;
        }
    }

    private static StreamingTranscriptBuffer getOrCreateStreamBuffer(long sessionId) {
        if (sWorkerStreamBuffer == null || sWorkerStreamSessionId != sessionId) {
            sWorkerStreamBuffer = new StreamingTranscriptBuffer();
            sWorkerStreamSessionId = sessionId;
        }
        return sWorkerStreamBuffer;
    }

    private static void clearStreamBuffer(long sessionId) {
        if (sWorkerStreamSessionId == sessionId) {
            sWorkerStreamBuffer = null;
            sWorkerStreamSessionId = -1L;
        }
    }

    private static String resolveGigaAmLanguage(Context ctx) {
        if (VoiceSettings.isMultilingualVariant(VoiceSettings.getModelVariant(ctx))) {
            return VoiceModelManager.resolveMultilingualEffectiveLanguage(ctx);
        }
        return VoiceSettings.getLanguage(ctx);
    }

    private static String transcribeWithGigaAmLocal(Context ctx, float[] pcm) {
        File model = VoiceModelManager.resolveActiveModelFile(ctx);
        if (model == null) {
            throw new IllegalStateException("Модель GigaAM не скачана");
        }
        return TranscribeNative.transcribe(model, pcm, resolveGigaAmLanguage(ctx), VoiceSettings.getThreads(ctx));
    }

    private static String transcribeWithTinyAsrLocal(Context ctx, float[] pcm) {
        File asr = TinyAsrModelManager.resolveActiveModelFile(ctx);
        File vad = TinyAsrModelManager.resolveVadFile(ctx);
        if (asr == null || vad == null) {
            throw new IllegalStateException("Модель TinyASR не скачана");
        }
        String lang = TinyAsrModelManager.resolveEffectiveLanguage(ctx);
        return TinyAsrNative.transcribeFile(asr, vad, pcm, lang, VoiceSettings.getThreads(ctx));
    }

    private static String formatSec(int samples) {
        return String.format(java.util.Locale.US, "%.1f", samples / (double) SAMPLE_RATE);
    }

    static String deduplicatePhrase(String raw) {
        if (raw == null) return "";
        String t = raw.trim().replaceAll("\\s+", " ");
        if (t.length() < 6) return t;
        String[] words = t.split(" ");
        if (words.length >= 2 && words.length % 2 == 0) {
            int half = words.length / 2;
            boolean same = true;
            for (int i = 0; i < half; i++) {
                if (!words[i].equalsIgnoreCase(words[i + half])) {
                    same = false;
                    break;
                }
            }
            if (same) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < half; i++) {
                    if (i > 0) sb.append(' ');
                    sb.append(words[i]);
                }
                return sb.toString();
            }
        }
        return t;
    }

    public static String transcribeWithConfiguredProvider(Context ctx, float[] pcm) throws Exception {
        String provider = VoiceSettings.getProvider(ctx);
        String lang = VoiceSettings.getLanguage(ctx);
        if (VoiceSettings.PROVIDER_TINYASR.equals(provider)) {
            return transcribeWithTinyAsrLocal(ctx, pcm);
        }
        if (VoiceSettings.PROVIDER_ELEVENLABS.equals(provider)) {
            return CloudAsrClient.transcribeElevenLabs(VoiceSettings.getElevenLabsKey(ctx), pcm, lang);
        }
        if (VoiceSettings.PROVIDER_DEEPGRAM.equals(provider)) {
            return CloudAsrClient.transcribeDeepgram(VoiceSettings.getDeepgramKey(ctx), pcm, lang);
        }
        if (VoiceSettings.PROVIDER_GROQ.equals(provider)) {
            return CloudAsrClient.transcribeGroq(VoiceSettings.getGroqKey(ctx), pcm, lang);
        }
        File model = VoiceModelManager.resolveActiveModelFile(ctx);
        if (model == null) {
            throw new IllegalStateException("Модель GigaAM не скачана");
        }
        return TranscribeNative.transcribe(model, pcm, resolveGigaAmLanguage(ctx), VoiceSettings.getThreads(ctx));
    }

    private static void commitPauseFlush(long sessionId, int epoch, boolean directEditorInsert, String text) {
        String trimmed = text == null ? "" : text.trim();
        if (trimmed.isEmpty()) return;
        if (!directEditorInsert) {
            sModalCommittedPrefix = joinModalText(sModalCommittedPrefix, trimmed);
            sModalCurrentPartial = "";
            InputMethodService ims = sImsRef.get();
            if (ims != null) {
                VoiceDictationOverlay.updateTranscript(ims, sModalCommittedPrefix);
                if (sPaused.get()) {
                    VoiceDictationOverlay.setStatus(ims, "На паузе");
                }
            }
            return;
        }
        MAIN.post(() -> {
            if (sDiscard.get() || sSessionSeq.get() != sessionId || sChunkEpoch.get() != epoch) {
                return;
            }
            InputMethodService ims = sImsRef.get();
            if (ims == null) return;
            try {
                InputConnection ic = ims.getCurrentInputConnection();
                if (ic != null) {
                    applyDirectStreamText(ic, trimmed);
                    promoteActiveDirectPhrase();
                    VoiceSettings.addHistoryEntry(ims, trimmed);
                }
            } catch (Throwable t) {
                Log.w(TAG, "[s=" + sessionId + "] commitPauseFlush failed", t);
            }
            VoiceDictationOverlay.updateTranscript(ims, trimmed);
        });
    }

    private static void applyDirectStreamText(InputConnection ic, String trimmed) {
        if (ic == null || trimmed == null || trimmed.isEmpty()) return;
        if (sDirectSync.getCommittedLength() == 0) {
            CharSequence before = ic.getTextBeforeCursor(2, 0);
            boolean needSpace = false;
            if (before != null && before.length() > 0) {
                char last = before.charAt(before.length() - 1);
                needSpace = !Character.isWhitespace(last) && last != '(' && last != '[' && last != '"';
            }
            sComposingNeedsSpace = needSpace;
        }
        String target = sComposingNeedsSpace ? (" " + trimmed) : trimmed;
        int probeLen = Math.max(sDirectSync.getCommittedLength(), target.length()) + 4;
        CharSequence actualBefore = ic.getTextBeforeCursor(Math.min(probeLen, 512), 0);
        DirectStreamEditorSync.EditPlan plan = sDirectSync.planUpdate(
                target, actualBefore == null ? null : actualBefore.toString());
        if (plan.isNoOp()) {
            return;
        }
        ic.beginBatchEdit();
        try {
            ic.finishComposingText();
            if (plan.deleteChars > 0) {
                ic.deleteSurroundingText(plan.deleteChars, 0);
            }
            if (!plan.appendText.isEmpty()) {
                ic.commitText(plan.appendText, 1);
            }
        } finally {
            ic.endBatchEdit();
        }
        sActiveComposingLen.set(sDirectSync.getCommittedLength());
    }

    private static void onStreamPartial(long sessionId, int epoch, boolean directEditorInsert, String preview) {
        if (!directEditorInsert) {
            sModalCurrentPartial = preview;
            InputMethodService ims = sImsRef.get();
            if (ims != null) {
                VoiceDictationOverlay.updateTranscript(ims, buildModalDisplayText());
            }
            return;
        }
        MAIN.post(() -> {
            if (!sRecording.get() || sDiscard.get()
                    || sSessionSeq.get() != sessionId
                    || sChunkEpoch.get() != epoch) {
                return;
            }
            InputMethodService ims = sImsRef.get();
            if (ims == null) return;
            String trimmed = preview == null ? "" : preview.trim();
            if (trimmed.isEmpty()) return;
            try {
                InputConnection ic = ims.getCurrentInputConnection();
                if (ic != null) {
                    applyDirectStreamText(ic, trimmed);
                }
            } catch (Throwable t) {
                Log.w(TAG, "[s=" + sessionId + "] applyDirectStreamText failed", t);
            }
            VoiceDictationOverlay.updateTranscript(ims, trimmed);
        });
    }

    private static void finishDirectSession(long sessionId, String rawText) {
        MAIN.post(() -> {
            InputMethodService ims = sImsRef.get();
            String trimmed = rawText == null ? "" : rawText.trim();
            if (ims == null) {
                if (!trimmed.isEmpty()) copyToClipboardFallback(getAppContext(), trimmed, true);
                return;
            }
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) {
                VoiceDictationOverlay.dismiss(ims);
                if (!trimmed.isEmpty()) copyToClipboardFallback(ims, trimmed, true);
                return;
            }
            try {
                if (!trimmed.isEmpty()) {
                    applyDirectStreamText(ic, trimmed);
                    promoteActiveDirectPhrase();
                    sLastCommittedText = trimmed;
                    sLastCommitAt = System.currentTimeMillis();
                    VoiceSettings.addHistoryEntry(ims, trimmed);
                    if (VoiceSettings.isCopyToClipboard(ims)) {
                        copyToClipboardFallback(ims, trimmed, false);
                    }
                } else {
                    promoteActiveDirectPhrase();
                    ic.finishComposingText();
                }
            } catch (Throwable t) {
                Log.w(TAG, "[s=" + sessionId + "] finishDirectSession failed", t);
            } finally {
                VoiceDictationOverlay.dismiss(ims);
            }
        });
    }

    private static void commitTextToEditor(long sessionId, String rawText) {
        MAIN.post(() -> {
            String trimmed = rawText.trim();
            if (trimmed.isEmpty()) return;

            InputMethodService ims = sImsRef.get();
            if (ims == null) {
                Log.w(TAG, "[s=" + sessionId + "] commit skipped: no active IMS");
                copyToClipboardFallback(getAppContext(), trimmed, true);
                return;
            }
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) {
                Log.w(TAG, "[s=" + sessionId + "] commit skipped: no InputConnection");
                VoiceDictationOverlay.dismiss(ims);
                copyToClipboardFallback(ims, trimmed, true);
                return;
            }

            long now = System.currentTimeMillis();
            if (trimmed.equalsIgnoreCase(sLastCommittedText) && (now - sLastCommitAt) < 2500L) {
                Log.w(TAG, "[s=" + sessionId + "] Skipped duplicate commit within 2.5s: " + trimmed);
                return;
            }

            CharSequence before = ic.getTextBeforeCursor(Math.max(2, trimmed.length() + 4), 0);
            if (before != null) {
                String beforeTrim = before.toString().trim();
                if (beforeTrim.endsWith(trimmed) && (now - sLastCommitAt) < 5000L) {
                    Log.w(TAG, "[s=" + sessionId + "] Skipped duplicate commit already present before cursor");
                    return;
                }
            }

            String out = trimmed;
            if (before != null && before.length() > 0) {
                char last = before.charAt(before.length() - 1);
                if (!Character.isWhitespace(last) && last != '(' && last != '[' && last != '"') {
                    out = " " + out;
                }
            }
            boolean committed = ic.commitText(out, 1);
            Log.i(TAG, "[s=" + sessionId + "] commitText ok=" + committed + " chars=" + out.length());
            VoiceDictationOverlay.dismiss(ims);
            if (!committed) {
                copyToClipboardFallback(ims, trimmed, true);
                return;
            }
            sLastCommittedText = trimmed;
            sLastCommitAt = now;
            VoiceSettings.addHistoryEntry(ims, trimmed);
            if (VoiceSettings.isCopyToClipboard(ims)) {
                copyToClipboardFallback(ims, trimmed, false);
            }
        });
    }

    private static void copyToClipboardFallback(Context ctx, String trimmed, boolean notify) {
        if (ctx == null) return;
        if (notify) VoiceSettings.addHistoryEntry(ctx, trimmed);
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("GigaAM", trimmed));
                if (notify) toast(ctx, "Клавиатура скрыта — текст скопирован в буфер");
            }
        } catch (Throwable t) {
            Log.w(TAG, "Clipboard copy failed", t);
        }
    }

    private static void launchSetup(Context ctx) {
        try {
            Intent i = new Intent(ctx, VoiceSetupActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
        } catch (Throwable t) {
            Log.e(TAG, "launchSetup failed", t);
        }
    }

    private static void openSettings(Context ctx) {
        try {
            Intent i = new Intent(ctx, VoiceSettingsActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
        } catch (Throwable t) {
            Log.e(TAG, "openSettings failed", t);
        }
    }

    private static void toast(Context ctx, String msg) {
        if (ctx == null) return;
        MAIN.post(() -> Toast.makeText(ctx.getApplicationContext(), msg, Toast.LENGTH_SHORT).show());
    }
}