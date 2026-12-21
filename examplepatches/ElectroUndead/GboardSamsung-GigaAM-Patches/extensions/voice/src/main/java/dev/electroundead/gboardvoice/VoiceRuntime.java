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
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Toast;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

public final class VoiceRuntime {
    private static final String TAG = "GboardVoice";
    private static final int SAMPLE_RATE = 16000;
    private static final int MAX_RECORD_SECONDS = 90;

    private static volatile Context sAppContext;
    private static volatile WeakReference<InputMethodService> sImsRef = new WeakReference<>(null);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "gboard-voice-worker");
        t.setDaemon(true);
        return t;
    });

    private static final AtomicBoolean sRecording = new AtomicBoolean(false);
    private static final AtomicBoolean sDiscard = new AtomicBoolean(false);
    private static final AtomicLong sSessionSeq = new AtomicLong(0L);
    private static final AtomicBoolean sSmartDictationIntercept = new AtomicBoolean(false);
    private static volatile Thread sRecordThread;
    private static volatile long sRecordStartedAt;
    private static volatile String sLastCommittedText = "";
    private static volatile long sLastCommitAt = 0L;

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

    // ---- Bytecode hook entry points ----

    public static void onInputViewStarted(Object imsObj) {
        if (imsObj instanceof InputMethodService) {
            InputMethodService ims = (InputMethodService) imsObj;
            sImsRef = new WeakReference<>(ims);
            seedAppContext(ims);
        }
    }

    public static void onInputWindowHidden() {
        if (sRecording.get()) {
            stopAndTranscribe(true);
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
            stopAndTranscribe(false);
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
        if (sRecording.get()) {
            stopAndTranscribe(false);
        }
    }

    public static boolean isSmartDictationActive() {
        Context ctx = getAppContext();
        if (ctx == null || !VoiceSettings.isInterceptEnabled(ctx)) {
            return true; // let stock Smart Dictation run
        }
        return !sSmartDictationIntercept.get();
    }

    public static boolean onSoftKeyboardTouch(View view, MotionEvent event) {
        if (view != null) seedAppContext(view.getContext());
        if (sRecording.get() && event != null && event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            // Avoid cancelling on the very first touch that started recording (<350 ms)
            if (System.currentTimeMillis() - sRecordStartedAt > 350L) {
                stopAndTranscribe(false);
                return true;
            }
        }
        return false;
    }

    // ---- Public triggers (spacebar / test) ----

    public static void startFromSpacebar(Context ctx) {
        seedAppContext(ctx);
        if (!sRecording.get()) {
            startRecording(ctx);
        }
    }

    public static void stopFromSpacebar() {
        if (sRecording.get()) {
            stopAndTranscribe(false);
        }
    }

    public static void toggleOrStart(Context ctx, boolean forceStart) {
        seedAppContext(ctx);
        if (sRecording.get()) {
            if (!forceStart) stopAndTranscribe(false);
            return;
        }
        startRecording(ctx);
    }

    private static void startRecording(Context ctx) {
        if (ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            toast(ctx, "Нужен доступ к микрофону");
            launchSetup(ctx);
            return;
        }
        String provider = VoiceSettings.getProvider(ctx);
        if (VoiceSettings.PROVIDER_GIGAAM_DEV.equals(provider)) {
            File model = VoiceModelManager.resolveActiveModelFile(ctx);
            if (model == null) {
                toast(ctx, "Модель GigaAM-Dev не скачана. Откройте настройки GigaAM-Dev.");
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
        final long sessionId = sSessionSeq.incrementAndGet();
        sRecordStartedAt = System.currentTimeMillis();
        toast(ctx, "Слушаю… (нажмите ещё раз для вставки)");

        final Context appCtx = ctx.getApplicationContext();
        Thread t = new Thread(() -> recordLoop(appCtx, sessionId), "gboard-voice-rec");
        sRecordThread = t;
        t.start();
    }

    private static void stopAndTranscribe(boolean discard) {
        if (discard) {
            sDiscard.set(true);
            sSessionSeq.incrementAndGet();
        }
        sRecording.set(false);
    }

    private static void recordLoop(Context ctx, long sessionId) {
        int minBuf = AudioRecord.getMinBufferSize(
                SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
        int bufSize = Math.max(minBuf * 2, SAMPLE_RATE / 2);
        AudioRecord recorder = null;
        List<short[]> chunks = new ArrayList<>();
        int totalSamples = 0;
        int maxSamples = SAMPLE_RATE * MAX_RECORD_SECONDS;

        try {
            recorder = new AudioRecord(
                    MediaRecorder.AudioSource.VOICE_RECOGNITION,
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufSize);
            if (recorder.getState() != AudioRecord.STATE_INITIALIZED) {
                throw new IllegalStateException("AudioRecord не инициализирован");
            }
            recorder.startRecording();
            short[] buf = new short[2048];
            while (sRecording.get() && totalSamples < maxSamples) {
                int read = recorder.read(buf, 0, buf.length);
                if (read > 0) {
                    short[] copy = new short[read];
                    System.arraycopy(buf, 0, copy, 0, read);
                    chunks.add(copy);
                    totalSamples += read;
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "Recording failed", t);
            toast(ctx, "Ошибка записи: " + t.getMessage());
            sRecording.set(false);
            return;
        } finally {
            sRecording.set(false);
            if (recorder != null) {
                try { recorder.stop(); } catch (Throwable ignored) {}
                try { recorder.release(); } catch (Throwable ignored) {}
            }
        }

        if (sDiscard.get() || sSessionSeq.get() != sessionId || totalSamples < SAMPLE_RATE / 5) {
            return;
        }
        float[] pcm = new float[totalSamples];
        int pos = 0;
        for (short[] c : chunks) {
            for (short s : c) {
                pcm[pos++] = s / 32768.0f;
            }
        }
        final float[] finalPcm = pcm;
        WORKER.execute(() -> {
            try {
                if (sDiscard.get() || sSessionSeq.get() != sessionId) return;
                long t0 = System.currentTimeMillis();
                String text = deduplicatePhrase(transcribeWithConfiguredProvider(ctx, finalPcm));
                long ms = System.currentTimeMillis() - t0;
                Log.i(TAG, "Transcribed in " + ms + "ms: " + text);
                if (sDiscard.get() || sSessionSeq.get() != sessionId) return;
                if (text != null && !text.isEmpty()) {
                    commitTextToEditor(text);
                } else {
                    toast(ctx, "Речь не распознана");
                }
            } catch (Throwable t) {
                Log.e(TAG, "Transcription failed", t);
                toast(ctx, "Ошибка распознавания: " + t.getMessage());
            }
        });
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
            throw new IllegalStateException("Модель GigaAM-Dev не скачана");
        }
        return TranscribeNative.transcribe(model, pcm, lang, VoiceSettings.getThreads(ctx));
    }

    private static void commitTextToEditor(String rawText) {
        MAIN.post(() -> {
            InputMethodService ims = sImsRef.get();
            if (ims == null) return;
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) return;
            String trimmed = rawText.trim();
            if (trimmed.isEmpty()) return;

            long now = System.currentTimeMillis();
            if (trimmed.equalsIgnoreCase(sLastCommittedText) && (now - sLastCommitAt) < 2500L) {
                Log.w(TAG, "Skipped duplicate commit within 2.5s: " + trimmed);
                return;
            }

            CharSequence before = ic.getTextBeforeCursor(Math.max(2, trimmed.length() + 4), 0);
            if (before != null) {
                String beforeTrim = before.toString().trim();
                if (beforeTrim.endsWith(trimmed) && (now - sLastCommitAt) < 5000L) {
                    Log.w(TAG, "Skipped duplicate commit already present before cursor: " + trimmed);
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
            ic.commitText(out, 1);
            sLastCommittedText = trimmed;
            sLastCommitAt = now;
            VoiceSettings.addHistoryEntry(ims, trimmed);
            if (VoiceSettings.isCopyToClipboard(ims)) {
                try {
                    ClipboardManager cm = (ClipboardManager) ims.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("GigaAM", trimmed));
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "Clipboard copy failed", t);
                }
            }
        });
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