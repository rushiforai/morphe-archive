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
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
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
    private static final int TINYASR_LID_MAX_SAMPLES = 25600; // ~1.6 s max initial probe buffer
    private static final int TINYASR_COALESCE_MAX_SAMPLES = 16000; // ~1.0 s max coalesced push if WORKER lags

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
    private static volatile String sDetectedTinyAsrLang = "";
    private static volatile String sUndoText = "";
    private static volatile boolean sUndoModal = false;
    private static volatile long sUndoAtMs = 0L;
    private static StreamingTranscriptBuffer sWorkerStreamBuffer; // WORKER thread only
    private static long sWorkerStreamSessionId = -1L; // WORKER thread only
    private static TinyAsrNative.LiveSession sWorkerTinySession; // WORKER thread only
    private static long sWorkerTinySessionId = -1L; // WORKER thread only
    private static String sWorkerTinySessionLang = null; // WORKER thread only
    private static String sWorkerTinySessionAsrPath = null; // WORKER thread only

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
            if (sRecording.get()) {
                VoiceDictationOverlay.reattachIfActive(ims);
            } else {
                preloadModelIfNeeded(ims.getApplicationContext());
            }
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
            final File vad = TinyAsrModelManager.resolveVadFile(ctx);
            if (vad == null) return;
            final java.util.List<TinyAsrModelManager.ModelPack> readyPacks = TinyAsrModelManager.listReadyPacks(ctx);
            if (readyPacks.isEmpty()) return;
            final java.util.List<File> toPreload = new java.util.ArrayList<>(TinyAsrNative.MAX_CACHED_MODELS);
            for (TinyAsrModelManager.ModelPack p : readyPacks) {
                if (toPreload.size() >= TinyAsrNative.MAX_CACHED_MODELS) break;
                File f = TinyAsrModelManager.resolvePackModelFile(ctx, p.id);
                if (f != null && !TinyAsrNative.isModelLoaded(f, vad, threads)) {
                    toPreload.add(f);
                }
            }
            if (toPreload.isEmpty()) return;
            if (!sPreloadQueued.compareAndSet(false, true)) return;
            WORKER.execute(() -> {
                try {
                    for (File asr : toPreload) {
                        if (!TinyAsrNative.isModelLoaded(asr, vad, threads)) {
                            TinyAsrNative.preload(asr, vad, threads);
                        }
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

    public static void setPausedFromOverlay(boolean paused) {
        if (!sRecording.get()) return;
        if (sPaused.get() == paused) return;
        sPaused.set(paused);
        InputMethodService ims = sImsRef.get();
        if (ims != null) {
            VoiceDictationOverlay.setPaused(ims, paused, sElapsedMs);
        }
    }

    public static long getElapsedMs() {
        return sElapsedMs;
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
                String prevModal = buildModalDisplayText();
                String prevEditor = "";
                InputConnection ic = ims.getCurrentInputConnection();
                if (ic != null) {
                    try {
                        ic.finishComposingText();
                        ExtractedText et = ic.getExtractedText(new ExtractedTextRequest(), 0);
                        if (et != null && et.text != null) {
                            prevEditor = et.text.toString();
                        }
                    } catch (Throwable ignored) {}
                }
                sModalCommittedPrefix = "";
                sModalCurrentPartial = "";
                sDirectSync.reset();
                sActiveComposingLen.set(0);
                sSessionCommittedChars.set(0);
                sComposingNeedsSpace = false;
                VoiceDictationOverlay.updateTranscript(ims, "");
                if (ic != null) {
                    ic.finishComposingText();
                    ic.performContextMenuAction(android.R.id.selectAll);
                    ic.commitText("", 1);
                }
                String saved = !prevEditor.isEmpty() ? prevEditor : prevModal;
                if (!saved.isEmpty()) {
                    sUndoText = saved;
                    sUndoModal = prevEditor.isEmpty();
                    sUndoAtMs = System.currentTimeMillis();
                    VoiceDictationOverlay.showUndoStatus(ims, "Поле очищено");
                } else {
                    VoiceDictationOverlay.setStatus(ims, "Поле очищено");
                }
                return;
            }
            if (!sDirectEditorInsert) {
                String prevModal = buildModalDisplayText();
                boolean hadModal = !prevModal.isEmpty();
                sModalCommittedPrefix = "";
                sModalCurrentPartial = "";
                VoiceDictationOverlay.updateTranscript(ims, "");
                if (hadModal) {
                    sUndoText = prevModal;
                    sUndoModal = true;
                    sUndoAtMs = System.currentTimeMillis();
                    VoiceDictationOverlay.showUndoStatus(ims, "Надиктованное удалено");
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
            String captured = "";
            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                CharSequence sel = ic.getSelectedText(0);
                if (sel != null && sel.length() > 0) {
                    captured = sel.toString();
                    ic.commitText("", 1);
                    deletedAny = true;
                } else if (totalToDelete > 0) {
                    CharSequence before = ic.getTextBeforeCursor(Math.min(totalToDelete, 4000), 0);
                    if (before != null) captured = before.toString();
                    ic.deleteSurroundingText(totalToDelete, 0);
                    deletedAny = true;
                }
            } finally {
                ic.endBatchEdit();
            }
            if (deletedAny) {
                VoiceDictationOverlay.updateTranscript(ims, "");
                if (!captured.isEmpty()) {
                    sUndoText = captured;
                    sUndoModal = false;
                    sUndoAtMs = System.currentTimeMillis();
                    VoiceDictationOverlay.showUndoStatus(ims, "Надиктованное удалено");
                } else {
                    VoiceDictationOverlay.setStatus(ims, "Надиктованное удалено");
                }
            } else {
                toast(ims, "Нечего стирать — удержите «Стереть» для очистки всего поля");
            }
        } catch (Throwable ignored) {}
    }

    public static void undoLastClearFromOverlay() {
        InputMethodService ims = sImsRef.get();
        if (ims == null) return;
        String text = sUndoText;
        long ageMs = System.currentTimeMillis() - sUndoAtMs;
        if (text == null || text.isEmpty() || ageMs > 15000L) {
            sUndoText = "";
            return;
        }
        sUndoText = "";
        try {
            requestPhraseBufferReset();
            if (sUndoModal || !sDirectEditorInsert) {
                sModalCommittedPrefix = text;
                sModalCurrentPartial = "";
                VoiceDictationOverlay.updateTranscript(ims, text);
            } else {
                InputConnection ic = ims.getCurrentInputConnection();
                if (ic != null) {
                    ic.finishComposingText();
                    ic.commitText(text, 1);
                    sSessionCommittedChars.addAndGet(text.length());
                }
                VoiceDictationOverlay.updateTranscript(ims, text);
            }
            VoiceDictationOverlay.setStatus(ims, "Текст возвращён");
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

    public static void pasteFromOverlay() {
        InputMethodService ims = sImsRef.get();
        if (ims == null) return;
        try {
            ClipboardManager cm = (ClipboardManager) ims.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) {
                VoiceDictationOverlay.setStatus(ims, "Буфер пуст");
                return;
            }
            ClipData clip = cm.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) {
                VoiceDictationOverlay.setStatus(ims, "Буфер пуст");
                return;
            }
            CharSequence raw = clip.getItemAt(0).coerceToText(ims);
            String text = raw == null ? "" : raw.toString();
            if (text.isEmpty()) {
                VoiceDictationOverlay.setStatus(ims, "Буфер пуст");
                return;
            }
            requestPhraseBufferReset();
            if (!sDirectEditorInsert) {
                sModalCommittedPrefix = joinModalText(buildModalDisplayText(), text);
                sModalCurrentPartial = "";
                VoiceDictationOverlay.updateTranscript(ims, sModalCommittedPrefix);
                VoiceDictationOverlay.setStatus(ims, "Вставлено");
                return;
            }
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) return;
            promoteActiveDirectPhrase();
            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                ic.commitText(text, 1);
            } finally {
                ic.endBatchEdit();
            }
            sSessionCommittedChars.addAndGet(text.length());
            VoiceDictationOverlay.setStatus(ims, "Вставлено");
        } catch (Throwable ignored) {}
    }

    public static void insertPunctuationFromOverlay(String punct) {
        InputMethodService ims = sImsRef.get();
        if (ims == null || punct == null || punct.isEmpty()) return;
        String token = punct.trim();
        if (token.isEmpty()) return;
        String suffix = token + " ";
        try {
            requestPhraseBufferReset();
            if (!sDirectEditorInsert) {
                String current = buildModalDisplayText();
                while (current.endsWith(" ")) {
                    current = current.substring(0, current.length() - 1);
                }
                sModalCommittedPrefix = current + suffix;
                sModalCurrentPartial = "";
                VoiceDictationOverlay.updateTranscript(ims, sModalCommittedPrefix);
                return;
            }
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) return;
            promoteActiveDirectPhrase();
            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                CharSequence before = ic.getTextBeforeCursor(2, 0);
                if (before != null && before.length() > 0 && before.charAt(before.length() - 1) == ' ') {
                    ic.deleteSurroundingText(1, 0);
                    int cur = sSessionCommittedChars.get();
                    sSessionCommittedChars.set(Math.max(0, cur - 1));
                }
                ic.commitText(suffix, 1);
            } finally {
                ic.endBatchEdit();
            }
            sSessionCommittedChars.addAndGet(suffix.length());
        } catch (Throwable ignored) {}
    }

    public static void sendEditorActionFromOverlay() {
        InputMethodService ims = sImsRef.get();
        if (ims == null) return;
        try {
            String modalText = !sDirectEditorInsert ? buildModalDisplayText().trim() : "";
            if (!sDirectEditorInsert && modalText.isEmpty() && sRecording.get()
                    && !VoiceSettings.isStreamMode(ims)) {
                // Non-stream modal recording with un-transcribed audio: transcribe instead of dropping audio.
                stopDictationFromOverlay();
                return;
            }
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic != null) {
                if (sDirectEditorInsert) {
                    promoteActiveDirectPhrase();
                }
                ic.finishComposingText();
                if (!modalText.isEmpty()) {
                    ic.commitText(modalText, 1);
                    VoiceSettings.addHistoryEntry(ims, modalText);
                }
            }
            sChunkEpoch.incrementAndGet();
            sModalCommittedPrefix = "";
            sModalCurrentPartial = "";
            if (sRecording.get()) {
                stopAndTranscribe(true, "overlay_send");
            }
            VoiceDictationOverlay.dismiss(ims);
            if (ic != null) {
                EditorInfo info = ims.getCurrentInputEditorInfo();
                int action = info != null ? (info.imeOptions & EditorInfo.IME_MASK_ACTION) : EditorInfo.IME_ACTION_NONE;
                boolean handled = false;
                if (action == EditorInfo.IME_ACTION_SEND
                        || action == EditorInfo.IME_ACTION_SEARCH
                        || action == EditorInfo.IME_ACTION_GO
                        || action == EditorInfo.IME_ACTION_DONE
                        || action == EditorInfo.IME_ACTION_NEXT) {
                    handled = ic.performEditorAction(action);
                }
                if (!handled) {
                    ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
                    ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
                }
            }
        } catch (Throwable ignored) {}
    }

    public static String[][] getLanguageChoicesForOverlay(Context ctx) {
        if (ctx == null) return new String[0][0];
        String provider = VoiceSettings.getProvider(ctx);
        if (VoiceSettings.PROVIDER_GIGAAM_DEV.equals(provider)
                && VoiceSettings.isMultilingualVariant(VoiceSettings.getModelVariant(ctx))) {
            String[][] out = new String[VoiceModelManager.MULTILINGUAL_LANGUAGES.length][3];
            for (int i = 0; i < VoiceModelManager.MULTILINGUAL_LANGUAGES.length; i++) {
                String code = VoiceModelManager.MULTILINGUAL_LANGUAGES[i][0];
                String label = VoiceModelManager.MULTILINGUAL_LANGUAGES[i][1];
                String shortCode = VoiceSettings.GIGAAM_MULTI_LANG_AUTO.equals(code) ? "Авто" : code.toUpperCase();
                out[i] = new String[]{code, shortCode, label};
            }
            return out;
        }
        if (VoiceSettings.PROVIDER_TINYASR.equals(provider)) {
            String[][] langOpts = TinyAsrModelManager.collectReadyLanguageOptions(ctx);
            String[][] out = new String[langOpts.length + 2][3];
            out[0] = new String[]{
                    VoiceSettings.TINYASR_LANG_AUTO_VOICE,
                    "Авто·голос",
                    "Авто (по голосу · TinyLID)"
            };
            out[1] = new String[]{
                    VoiceSettings.TINYASR_LANG_AUTO_LAYOUT,
                    "Авто·раскл.",
                    "Авто (по раскладке)"
            };
            for (int i = 0; i < langOpts.length; i++) {
                String code = langOpts[i][0];
                String label = langOpts[i][1];
                out[i + 2] = new String[]{code, code.toUpperCase(java.util.Locale.US), label};
            }
            return out;
        }
        return new String[0][0];
    }

    public static String getCurrentLanguageCodeForOverlay(Context ctx) {
        if (ctx == null) return "";
        String provider = VoiceSettings.getProvider(ctx);
        if (VoiceSettings.PROVIDER_GIGAAM_DEV.equals(provider)
                && VoiceSettings.isMultilingualVariant(VoiceSettings.getModelVariant(ctx))) {
            String eff = VoiceModelManager.resolveMultilingualEffectiveLanguage(ctx);
            return eff.isEmpty() ? "авто" : eff;
        }
        if (VoiceSettings.PROVIDER_TINYASR.equals(provider)) {
            return VoiceSettings.getTinyAsrLanguage(ctx);
        }
        return "";
    }

    public static void setLanguageFromOverlay(String langCode) {
        Context ctx = getAppContext();
        if (ctx == null || langCode == null || langCode.isEmpty()) return;
        String provider = VoiceSettings.getProvider(ctx);
        InputMethodService ims = sImsRef.get();
        if (VoiceSettings.PROVIDER_GIGAAM_DEV.equals(provider)
                && VoiceSettings.isMultilingualVariant(VoiceSettings.getModelVariant(ctx))) {
            VoiceSettings.setGigaAmMultiLanguage(ctx, langCode);
            if (ims != null) {
                VoiceDictationOverlay.refreshLiveHeader(ims);
                VoiceDictationOverlay.setStatus(ims, "Язык: " + VoiceModelManager.getMultilingualLanguageLabel(langCode));
            }
        } else if (VoiceSettings.PROVIDER_TINYASR.equals(provider)) {
            VoiceSettings.setTinyAsrLanguage(ctx, langCode);
            sDetectedTinyAsrLang = "";
            if (sRecording.get()) {
                promoteActiveDirectPhrase();
                requestPhraseBufferReset();
            }
            if (ims != null) {
                VoiceDictationOverlay.refreshLiveHeader(ims);
                VoiceDictationOverlay.setStatus(ims, "Язык TinyASR: " + VoiceSettings.formatTinyAsrLangFull(langCode));
            }
        }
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

    private static final int TILE_NONE = 0;
    private static final int TILE_GIGAAM = 1;
    private static final int TILE_TTS = 2;

    private static final android.os.Handler sGigaTileHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private static volatile boolean sGigaTileLongPressConsumed = false;
    private static volatile int sTrackedTileKind = TILE_NONE;
    private static volatile boolean sGigaTileDispatchingCancel = false;
    private static float sGigaTileDownX = 0f;
    private static float sGigaTileDownY = 0f;
    private static java.lang.ref.WeakReference<View> sGigaTileHostRef = new java.lang.ref.WeakReference<>(null);
    private static final Runnable sGigaTileLongPressTask = () -> {
        int kind = sTrackedTileKind;
        if (kind == TILE_NONE) return;
        sTrackedTileKind = TILE_NONE;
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
            if (kind == TILE_TTS) {
                dev.electroundead.gboardvoice.tts.TtsBridge.showQuickMenuFromAccessPoint(host.getContext());
            } else {
                openQuickMenu(host.getContext());
            }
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

    private static int hitToolbarTileKind(View root, MotionEvent event) {
        if (root == null || event == null) return TILE_NONE;
        int[] rootLoc = new int[2];
        root.getLocationOnScreen(rootLoc);
        float rx = rootLoc[0] + event.getX();
        float ry = rootLoc[1] + event.getY();
        return findToolbarTileKindAt(root, rx, ry);
    }

    private static int matchTileLabel(CharSequence text) {
        if (text == null) return TILE_NONE;
        if ("GigaAM".contentEquals(text)) return TILE_GIGAAM;
        if ("Озвучка".contentEquals(text) || "Read aloud".contentEquals(text)) return TILE_TTS;
        return TILE_NONE;
    }

    private static int findToolbarTileKindAt(View v, float rx, float ry) {
        if (v == null || v.getVisibility() != View.VISIBLE) return TILE_NONE;
        int[] loc = new int[2];
        v.getLocationOnScreen(loc);
        if (rx < loc[0] || rx > loc[0] + v.getWidth() || ry < loc[1] || ry > loc[1] + v.getHeight()) {
            return TILE_NONE;
        }
        int kind = matchTileLabel(v.getContentDescription());
        if (kind != TILE_NONE) return kind;
        if (v instanceof android.widget.TextView tv) {
            kind = matchTileLabel(tv.getText());
            if (kind != TILE_NONE) return kind;
        }
        if (v instanceof android.view.ViewGroup vg) {
            for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                kind = findToolbarTileKindAt(vg.getChildAt(i), rx, ry);
                if (kind != TILE_NONE) return kind;
            }
        }
        return TILE_NONE;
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
                int hitKind = hitToolbarTileKind(view, event);
                if (hitKind != TILE_NONE) {
                    sTrackedTileKind = hitKind;
                    sGigaTileDownX = event.getX();
                    sGigaTileDownY = event.getY();
                    sGigaTileHostRef = new java.lang.ref.WeakReference<>(view);
                    sGigaTileHandler.postDelayed(sGigaTileLongPressTask, 500L);
                } else {
                    sTrackedTileKind = TILE_NONE;
                }
            } else if (action == MotionEvent.ACTION_MOVE && sTrackedTileKind != TILE_NONE) {
                int slop = android.view.ViewConfiguration.get(view.getContext()).getScaledTouchSlop();
                float dx = event.getX() - sGigaTileDownX;
                float dy = event.getY() - sGigaTileDownY;
                if (dx * dx + dy * dy > slop * slop) {
                    sTrackedTileKind = TILE_NONE;
                    sGigaTileHandler.removeCallbacks(sGigaTileLongPressTask);
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                sTrackedTileKind = TILE_NONE;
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
        sDetectedTinyAsrLang = "";
        sUndoText = "";

        final long sessionId = sSessionSeq.incrementAndGet();
        sRecordStartedAt = System.currentTimeMillis();
        Log.i(TAG, "[s=" + sessionId + "] start mode=" + (streamMode ? "stream" : "modal")
                + " ptt=" + pushToTalk
                + " localStream=" + localStreamSupported
                + " directInsert=" + directEditorInsert + " provider=" + provider);
        final InputMethodService activeIms = sImsRef.get();
        if (activeIms != null) {
            VoiceDictationOverlay.show(activeIms, streamMode, localStreamSupported, directEditorInsert, pushToTalk);
            if (VoiceSettings.PROVIDER_TINYASR.equals(provider)
                    && (VoiceSettings.isTinyAsrAutoVoice(ctx) || VoiceSettings.isTinyAsrAutoLayout(ctx))) {
                String mismatchHint = TinyAsrModelManager.buildLayoutMismatchHint(ctx);
                if (mismatchHint != null) {
                    VoiceDictationOverlay.setStatus(activeIms, mismatchHint);
                }
            }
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
        boolean tinyLidPending = isTinyAsr
                && VoiceSettings.isTinyAsrAutoVoice(ctx)
                && TinyAsrModelManager.isLidReady(ctx);
        boolean lidSpeechStarted = false;
        long lidWaitStartAt = SystemClock.elapsedRealtime();
        final AtomicBoolean partialQueued = new AtomicBoolean(false);
        final AtomicInteger tinyQueuedPushes = new AtomicInteger(0);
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
                    tinyLidPending = isTinyAsr
                            && VoiceSettings.isTinyAsrAutoVoice(ctx)
                            && TinyAsrModelManager.isLidReady(ctx);
                    lidSpeechStarted = false;
                    lidWaitStartAt = SystemClock.elapsedRealtime();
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
                if (sPaused.get()) {
                    releaseRecorder(recorder);
                    recorder = null;
                    if (totalSamples >= SAMPLE_RATE / 5) {
                        final List<short[]> pauseChunks = new ArrayList<>(chunks);
                        final int pauseTotalSamples = totalSamples;
                        final float pausePeakAbs = speechGate.getSessionPeakAbs();
                        final int pushedBeforePause = tinyPushedSamples;
                        final int pauseEpoch = sChunkEpoch.incrementAndGet();
                        chunks.clear();
                        totalSamples = 0;
                        lastPartialSamples = 0;
                        tinyPushedSamples = 0;
                        tinyLidPending = isTinyAsr
                                && VoiceSettings.isTinyAsrAutoVoice(ctx)
                                && TinyAsrModelManager.isLidReady(ctx);
                        lidSpeechStarted = false;
                        lidWaitStartAt = SystemClock.elapsedRealtime();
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
                                            if (pauseTotalSamples > pushedBeforePause) {
                                                float[] tail = flattenPcmRange(pauseChunks, pushedBeforePause, pauseTotalSamples);
                                                StreamSpeechGate.applyGainInPlace(tail, pausePeakAbs, maxMicGain, minGainPeak, targetMicPeak);
                                                session.push(tail, 0, tail.length);
                                            }
                                            rawText = session.finish();
                                        } finally {
                                            sWorkerTinySession = null;
                                            sWorkerTinySessionId = -1L;
                                            sWorkerTinySessionLang = null;
                                            sWorkerTinySessionAsrPath = null;
                                        }
                                    } else {
                                        float[] pausePcm = flattenPcm(pauseChunks, pauseTotalSamples);
                                        StreamSpeechGate.applyGainInPlace(pausePcm, pausePeakAbs, maxMicGain, minGainPeak, targetMicPeak);
                                        rawText = transcribeWithTinyAsrLocal(ctx, pausePcm);
                                    }
                                } else if (localStreamEnabled) {
                                    float[] pausePcm = flattenPcm(pauseChunks, pauseTotalSamples);
                                    StreamSpeechGate.applyGainInPlace(pausePcm, pausePeakAbs, maxMicGain, minGainPeak, targetMicPeak);
                                    StreamingTranscriptBuffer streamBuf = getOrCreateStreamBuffer(sessionId);
                                    rawText = streamBuf.decodeFull(
                                            pausePcm,
                                            pausePcm.length,
                                            slice -> transcribeWithGigaAmLocal(ctx, slice),
                                            null);
                                    clearStreamBuffer(sessionId);
                                } else {
                                    float[] pausePcm = flattenPcm(pauseChunks, pauseTotalSamples);
                                    StreamSpeechGate.applyGainInPlace(pausePcm, pausePeakAbs, maxMicGain, minGainPeak, targetMicPeak);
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
                    lidWaitStartAt = lastTickAt;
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
                        // Decouple TinyLID speech trigger from high RMS noise-gate settings (TinyLID
                        // runs neural Silero VAD internally) and enforce a hard wait deadline so
                        // Auto-Voice mode can never stall or drop quiet speech.
                        if (!lidSpeechStarted && TinyAsrNative.isLidSpeechEnergy(rms, speechGate.getNoiseFloor())) {
                            lidSpeechStarted = true;
                        }
                        long lidWaitedMs = Math.max(0L, now - lidWaitStartAt);
                        if (tinyLidPending && !lidSpeechStarted && !speechSeen
                                && lidWaitedMs < TinyAsrNative.LID_MAX_WAIT_MS
                                && pendingSamples > TINYASR_LID_MAX_SAMPLES) {
                            tinyPushedSamples = Math.max(0, totalSamples - 8000);
                            pendingSamples = totalSamples - tinyPushedSamples;
                        }
                        boolean readyToPush;
                        if (tinyLidPending) {
                            readyToPush = TinyAsrNative.shouldFlushLidProbe(
                                    lidSpeechStarted || speechSeen, pendingSamples, lidWaitedMs);
                        } else {
                            // Coalesce into a larger chunk when WORKER is busy so pushes never pile up
                            boolean queueBusy = tinyQueuedPushes.get() >= 2;
                            readyToPush = pendingSamples >= (queueBusy ? TINYASR_COALESCE_MAX_SAMPLES : 4000);
                        }
                        if (readyToPush) {
                            final boolean runLidNow = tinyLidPending;
                            if (runLidNow) tinyLidPending = false;
                            final float[] delta = flattenPcmRange(chunks, tinyPushedSamples, totalSamples);
                            final float deltaPeakAbs = speechGate.getSessionPeakAbs();
                            StreamSpeechGate.applyGainInPlace(delta, deltaPeakAbs, maxMicGain, minGainPeak, targetMicPeak);
                            tinyPushedSamples = totalSamples;
                            final int epoch = sChunkEpoch.get();
                            tinyQueuedPushes.incrementAndGet();
                            WORKER.execute(() -> {
                                try {
                                    if (!sRecording.get() || sDiscard.get()
                                            || sSessionSeq.get() != sessionId
                                            || sChunkEpoch.get() != epoch) {
                                        return;
                                    }
                                    String exactLang = runLidNow ? detectTinyAsrVoiceLang(ctx, delta) : null;
                                    TinyAsrNative.LiveSession session = getOrCreateTinySession(ctx, sessionId, exactLang);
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
                                    tinyQueuedPushes.decrementAndGet();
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
                } else if (read < 0) {
                    Log.w(TAG, "[s=" + sessionId + "] AudioRecord read error=" + read + " — stopping gracefully");
                    sStopReason = "audio_interrupted";
                    break;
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
            final String rescuedPartial = buildModalDisplayText().trim();
            WORKER.execute(() -> {
                if (localStreamEnabled && isTinyAsr) {
                    closeTinySession(sessionId);
                }
                if (!sDiscard.get() && sSessionSeq.get() == sessionId) {
                    if (!rescuedPartial.isEmpty() && "window_hidden".equals(stopReason)) {
                        VoiceSettings.addHistoryEntry(ctx, rescuedPartial);
                    }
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
        final List<short[]> finalChunks = chunks;
        final int finalTotalSamples = totalSamples;
        final float finalPeakAbs = speechGate.getSessionPeakAbs();
        WORKER.execute(() -> {
            try {
                if (sDiscard.get() || sSessionSeq.get() != sessionId) {
                    if (localStreamEnabled && isTinyAsr) closeTinySession(sessionId);
                    return;
                }
                long t0 = System.currentTimeMillis();
                String rawText;
                int chunkCount = 0;
                float appliedFinalGain = 1.0f;
                if (localStreamEnabled && isTinyAsr) {
                    TinyAsrNative.LiveSession session = sWorkerTinySessionId == sessionId ? sWorkerTinySession : null;
                    if (session != null) {
                        try {
                            if (finalTotalSamples > pushedBeforeFinish) {
                                float[] tail = flattenPcmRange(finalChunks, pushedBeforeFinish, finalTotalSamples);
                                appliedFinalGain = StreamSpeechGate.applyGainInPlace(
                                        tail, finalPeakAbs, maxMicGain, minGainPeak, targetMicPeak);
                                session.push(tail, 0, tail.length);
                            }
                            rawText = session.finish();
                        } finally {
                            sWorkerTinySession = null;
                            sWorkerTinySessionId = -1L;
                            sWorkerTinySessionLang = null;
                            sWorkerTinySessionAsrPath = null;
                        }
                    } else {
                        float[] finalPcm = flattenPcm(finalChunks, finalTotalSamples);
                        appliedFinalGain = StreamSpeechGate.applyGainInPlace(
                                finalPcm, finalPeakAbs, maxMicGain, minGainPeak, targetMicPeak);
                        rawText = transcribeWithTinyAsrLocal(ctx, finalPcm);
                    }
                } else if (localStreamEnabled) {
                    float[] finalPcm = flattenPcm(finalChunks, finalTotalSamples);
                    appliedFinalGain = StreamSpeechGate.applyGainInPlace(
                            finalPcm, finalPeakAbs, maxMicGain, minGainPeak, targetMicPeak);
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
                    float[] finalPcm = flattenPcm(finalChunks, finalTotalSamples);
                    appliedFinalGain = StreamSpeechGate.applyGainInPlace(
                            finalPcm, finalPeakAbs, maxMicGain, minGainPeak, targetMicPeak);
                    rawText = transcribeWithConfiguredProvider(ctx, finalPcm);
                }
                String text = deduplicatePhrase(rawText);
                long ms = System.currentTimeMillis() - t0;
                Log.i(TAG, "[s=" + sessionId + "] final mode=" + (localStreamEnabled ? "stream" : "modal")
                        + " reason=" + stopReason
                        + " dur=" + formatSec(finalTotalSamples) + "s"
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

    public static String getDetectedTinyAsrLang() {
        return sDetectedTinyAsrLang;
    }

    private static String detectTinyAsrVoiceLang(Context ctx, float[] pcm) {
        String fallback = TinyAsrModelManager.resolveEffectiveLanguage(ctx);
        File lid = TinyAsrModelManager.resolveLidFile(ctx);
        if (lid == null || pcm == null || pcm.length < 3200) {
            return fallback;
        }
        File vad = TinyAsrModelManager.resolveVadFile(ctx);
        String[] candidates = TinyAsrModelManager.collectLidCandidates(ctx);
        TinyAsrNative.LidResult res = TinyAsrNative.detectLanguage(
                lid, vad, pcm, candidates, VoiceSettings.getThreads(ctx));
        if (res != null && TinyAsrModelManager.shouldAcceptLidResult(res.lang, res.probability)) {
            TinyAsrModelManager.ResolvedPackLang resolved =
                    TinyAsrModelManager.resolveModelForLanguage(ctx, res.lang);
            String picked = resolved.lang;
            Log.i(TAG, "TinyLID detected lang=" + res.lang + " p=" + res.probability
                    + " -> " + picked + " (pack=" + resolved.pack.id + ")");
            if (picked != null && !picked.equalsIgnoreCase(sDetectedTinyAsrLang)) {
                sDetectedTinyAsrLang = picked;
                InputMethodService ims = sImsRef.get();
                if (ims != null) {
                    VoiceDictationOverlay.refreshLiveHeader(ims);
                }
            }
            return picked;
        }
        if (res != null && !res.lang.isEmpty()) {
            Log.i(TAG, "TinyLID low confidence lang=" + res.lang + " p=" + res.probability + " -> fallback=" + fallback);
        } else {
            Log.i(TAG, "TinyLID no speech/empty -> fallback=" + fallback);
        }
        return fallback;
    }

    private static TinyAsrNative.LiveSession getOrCreateTinySession(
            Context ctx, long sessionId, String exactLangOverride) {
        String lang;
        if (exactLangOverride != null && !exactLangOverride.isEmpty()) {
            lang = exactLangOverride;
        } else if (VoiceSettings.isTinyAsrAutoVoice(ctx)
                && sDetectedTinyAsrLang != null && !sDetectedTinyAsrLang.isEmpty()) {
            lang = sDetectedTinyAsrLang;
        } else {
            lang = TinyAsrModelManager.resolveEffectiveLanguage(ctx);
        }
        TinyAsrModelManager.ResolvedPackLang target = TinyAsrModelManager.resolveModelForLanguage(ctx, lang);
        File asr = target.modelFile;
        File vad = TinyAsrModelManager.resolveVadFile(ctx);
        if (asr == null || vad == null) {
            throw new IllegalStateException("Модель TinyASR не скачана");
        }
        String asrPath = asr.getAbsolutePath();
        if (sWorkerTinySession != null
                && sWorkerTinySessionId == sessionId
                && target.lang.equalsIgnoreCase(sWorkerTinySessionLang)
                && asrPath.equals(sWorkerTinySessionAsrPath)) {
            return sWorkerTinySession;
        }
        if (sWorkerTinySession != null) {
            sWorkerTinySession.close();
            sWorkerTinySession = null;
            sWorkerTinySessionId = -1L;
            sWorkerTinySessionLang = null;
            sWorkerTinySessionAsrPath = null;
        }
        sWorkerTinySession = TinyAsrNative.openLiveSession(asr, vad, target.lang, VoiceSettings.getThreads(ctx));
        sWorkerTinySessionId = sessionId;
        sWorkerTinySessionLang = target.lang;
        sWorkerTinySessionAsrPath = asrPath;
        Log.i(TAG, "[s=" + sessionId + "] Opened TinyASR live session lang=" + target.lang
                + " pack=" + target.pack.id);
        return sWorkerTinySession;
    }

    private static void closeTinySession(long sessionId) {
        if (sWorkerTinySession != null && sWorkerTinySessionId == sessionId) {
            sWorkerTinySession.close();
            sWorkerTinySession = null;
            sWorkerTinySessionId = -1L;
            sWorkerTinySessionLang = null;
            sWorkerTinySessionAsrPath = null;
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
        File vad = TinyAsrModelManager.resolveVadFile(ctx);
        String lang = (VoiceSettings.isTinyAsrAutoVoice(ctx) && TinyAsrModelManager.isLidReady(ctx))
                ? detectTinyAsrVoiceLang(ctx, pcm)
                : TinyAsrModelManager.resolveEffectiveLanguage(ctx);
        TinyAsrModelManager.ResolvedPackLang target = TinyAsrModelManager.resolveModelForLanguage(ctx, lang);
        if (target.modelFile == null || vad == null) {
            throw new IllegalStateException("Модель TinyASR не скачана");
        }
        Log.i(TAG, "Transcribe TinyASR file lang=" + target.lang + " pack=" + target.pack.id);
        return TinyAsrNative.transcribeFile(target.modelFile, vad, pcm, target.lang, VoiceSettings.getThreads(ctx));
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
        ic.finishComposingText();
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