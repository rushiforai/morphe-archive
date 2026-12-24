package fr.josselinonduty.snapchat.tools;

import android.Manifest;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Call recorder (partial): detects calls in two ways while enabled:
 *  1) TelephonyManager PhoneStateListener (CALL_STATE_OFFHOOK) when READ_PHONE_STATE is granted;
 *  2) AudioManager.getMode() polling (MODE_IN_CALL / MODE_IN_COMMUNICATION) which also works
 *     without telephony permission and catches VoIP / Snapchat calls.
 * While a call is active it records 44.1 kHz mono PCM16 via AudioRecord (VOICE_COMMUNICATION then
 * MIC fallback), finalizes a WAV and publishes to Music/SnapTweaks/CallRecordings via MediaStore
 * (app external file fallback). Remote-party audio capture depends on the device's call audio
 * routing and is not guaranteed without system rights.
 */
public final class CallRecorder {
    private static final String TAG = "SnapTweaksCallRecorder";
    private static final int SAMPLE_RATE = 44100;
    private static PhoneStateListener listener;
    private static TelephonyManager telephony;
    private static AudioManager audioManager;
    private static ScheduledExecutorService modePoller;
    private static Context appCtx;
    private static volatile boolean recording;
    private static volatile boolean stopRequested;
    private static volatile boolean callModeActive;
    private static Thread worker;

    private CallRecorder() {}

    public static synchronized void sync(Context context) {
        if (context == null) return;
        appCtx = context.getApplicationContext();
        Prefs.init(appCtx);
        boolean wanted = Prefs.getBool(Prefs.CALL_RECORDER, false);
        if (wanted) startAll();
        else stopAll();
    }

    private static void startAll() {
        if (appCtx == null) return;
        boolean telephonyOk = false;
        try {
            telephonyOk = appCtx.checkSelfPermission(Manifest.permission.READ_PHONE_STATE)
                    == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {
        }
        if (telephonyOk) startTelephonyListener();
        startModePoller();
        String status = "Listening: telephony=" + (listener != null) + ", audioMode polling=on";
        try {
            Prefs.setString("call_recorder_last_status", status);
        } catch (Throwable ignored) {
        }
        android.util.Log.i(TAG, status);
    }

    private static void startTelephonyListener() {
        if (listener != null || appCtx == null) return;
        try {
            telephony = (TelephonyManager) appCtx.getSystemService(Context.TELEPHONY_SERVICE);
            if (telephony == null) return;
            listener = new PhoneStateListener() {
                @Override
                public void onCallStateChanged(int state, String phoneNumber) {
                    try {
                        if (state == TelephonyManager.CALL_STATE_OFFHOOK) {
                            startRecording();
                        } else if (state == TelephonyManager.CALL_STATE_IDLE) {
                            if (!callModeActive) stopRecording();
                        }
                    } catch (Throwable ignored) {
                    }
                }
            };
            telephony.listen(listener, PhoneStateListener.LISTEN_CALL_STATE);
            android.util.Log.i(TAG, "call state listener registered");
            try {
                if (telephony.getCallState() == TelephonyManager.CALL_STATE_OFFHOOK) startRecording();
            } catch (Throwable ignored) {
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "listen failed: " + t + " (audio-mode polling remains active)");
            listener = null;
            telephony = null;
        }
    }

    private static void startModePoller() {
        if (modePoller != null || appCtx == null) return;
        try {
            audioManager = (AudioManager) appCtx.getSystemService(Context.AUDIO_SERVICE);
        } catch (Throwable ignored) {
            audioManager = null;
        }
        modePoller = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "SnapTweaksCallMode");
            t.setDaemon(true);
            return t;
        });
        modePoller.scheduleWithFixedDelay(CallRecorder::pollAudioMode, 300L, 700L, TimeUnit.MILLISECONDS);
        android.util.Log.i(TAG, "audio mode poller started");
    }

    private static void pollAudioMode() {
        try {
            if (audioManager == null || appCtx == null) return;
            int mode = audioManager.getMode();
            boolean callMode = mode == AudioManager.MODE_IN_CALL || mode == AudioManager.MODE_IN_COMMUNICATION;
            if (callMode && !callModeActive) {
                callModeActive = true;
                startRecording();
            } else if (!callMode && callModeActive) {
                callModeActive = false;
                stopRecording();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void stopAll() {
        stopRecording();
        try {
            if (telephony != null && listener != null) telephony.listen(listener, PhoneStateListener.LISTEN_NONE);
        } catch (Throwable ignored) {
        }
        listener = null;
        telephony = null;
        try {
            if (modePoller != null) modePoller.shutdownNow();
        } catch (Throwable ignored) {
        }
        modePoller = null;
        audioManager = null;
        if (callModeActive) {
            callModeActive = false;
            try {
                Prefs.setString("call_recorder_last_status", "Stopped");
            } catch (Throwable ignored) {
            }
        }
    }

    /** Manual 5s self-test: exercises the same AudioRecord -> WAV -> MediaStore pipeline without a call. */
    public static void testRecording(Context context, int seconds) {
        try {
            if (context != null) {
                appCtx = context.getApplicationContext();
                Prefs.init(appCtx);
            }
            if (appCtx == null) return;
            if (recording) {
                Prefs.setString("call_recorder_last_status", "Already recording");
                return;
            }
            final int sec = Math.max(1, Math.min(30, seconds));
            Prefs.setString("call_recorder_last_status", "Test recording " + sec + "s...");
            startRecording();
            Thread stopper = new Thread(() -> {
                try { Thread.sleep(sec * 1000L); } catch (InterruptedException ignored) {}
                stopRecording();
            }, "SnapTweaksCallTest");
            stopper.setDaemon(true);
            stopper.start();
        } catch (Throwable t) {
            android.util.Log.w(TAG, "testRecording failed: " + t);
        }
    }

    private static String audioSourceName(int source) {
        if (source == MediaRecorder.AudioSource.VOICE_CALL) return "VOICE_CALL";
        if (source == MediaRecorder.AudioSource.VOICE_COMMUNICATION) return "VOICE_COMMUNICATION";
        if (source == MediaRecorder.AudioSource.MIC) return "MIC";
        return String.valueOf(source);
    }

    private static synchronized void startRecording() {
        if (recording || worker != null || appCtx == null) return;
        final Context app = appCtx;
        recording = true;
        stopRequested = false;
        worker = new Thread(() -> recordLoop(app), "SnapTweaksCallRec");
        worker.start();
    }

    private static synchronized void stopRecording() {
        if (!recording && worker == null) return;
        stopRequested = true;
        recording = false;
    }

    private static AudioRecord openRecorder(int source) {
        try {
            int min = AudioRecord.getMinBufferSize(SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
            if (min <= 0) min = 4096;
            int buf = Math.max(min * 2, 8192);
            AudioRecord r = new AudioRecord(source, SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT, buf);
            if (r.getState() == AudioRecord.STATE_INITIALIZED) return r;
            try { r.release(); } catch (Throwable ignored) {}
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void recordLoop(Context app) {
        int source = MediaRecorder.AudioSource.VOICE_CALL;
        AudioRecord rec = openRecorder(source);
        if (rec == null) {
            source = MediaRecorder.AudioSource.VOICE_COMMUNICATION;
            rec = openRecorder(source);
        }
        if (rec == null) {
            source = MediaRecorder.AudioSource.MIC;
            rec = openRecorder(source);
        }
        if (rec == null) {
            recording = false;
            worker = null;
            Prefs.setString("call_recorder_last_status", "Error: AudioRecord unavailable or RECORD_AUDIO denied");
            return;
        }
        final String sourceName = audioSourceName(source);
        File tmpDir = new File(app.getExternalFilesDir(null) != null ? app.getExternalFilesDir(null) : app.getFilesDir(), "snaptweaks_calls");
        if (!tmpDir.exists()) tmpDir.mkdirs();
        File tmp = new File(tmpDir, "call_" + System.currentTimeMillis() + ".wav");
        long pcmBytes = 0L;
        try {
            Prefs.setString("call_recorder_last_status", "Recording call audio (source=" + sourceName + ")...");
            android.util.Log.i(TAG, "recording started source=" + sourceName);
            rec.startRecording();
            try (FileOutputStream os = new FileOutputStream(tmp)) {
                os.write(new byte[44]); // WAV header placeholder
                byte[] buf = new byte[8192];
                while (!stopRequested) {
                    int n = rec.read(buf, 0, buf.length);
                    if (n > 0) {
                        os.write(buf, 0, n);
                        pcmBytes += n;
                    } else if (n < 0) {
                        break;
                    }
                }
            }
            finalizeWav(tmp, pcmBytes);
            Uri out = publish(app, tmp);
            Prefs.setString("call_recorder_last_path", out != null ? out.toString() : tmp.getAbsolutePath());
            Prefs.setString("call_recorder_last_status", "Saved call recording bytes=" + pcmBytes + " source=" + sourceName);
            android.util.Log.i(TAG, "call recording saved source=" + sourceName + " " + (out != null ? out : tmp) + " bytes=" + pcmBytes);
            if (out != null && !out.toString().startsWith("file:")) {
                try { tmp.delete(); } catch (Throwable ignored) {}
            }
        } catch (Throwable t) {
            Prefs.setString("call_recorder_last_status", "Error: " + t.getClass().getSimpleName() + " " + t.getMessage());
            android.util.Log.w(TAG, "record failed: " + t);
        } finally {
            try { rec.stop(); } catch (Throwable ignored) {}
            try { rec.release(); } catch (Throwable ignored) {}
            recording = false;
            worker = null;
        }
    }

    private static void finalizeWav(File file, long dataLen) {
        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            raf.seek(0);
            int sampleRate = SAMPLE_RATE;
            int channels = 1;
            int bits = 16;
            long byteRate = (long) sampleRate * channels * bits / 8;
            long riffLen = Math.min(0xFFFFFFFFL, 36 + dataLen);
            raf.writeBytes("RIFF");
            writeLEInt(raf, (int) riffLen);
            raf.writeBytes("WAVEfmt ");
            writeLEInt(raf, 16);
            writeLEShort(raf, 1);
            writeLEShort(raf, channels);
            writeLEInt(raf, sampleRate);
            writeLEInt(raf, (int) byteRate);
            writeLEShort(raf, channels * bits / 8);
            writeLEShort(raf, bits);
            raf.writeBytes("data");
            writeLEInt(raf, (int) Math.min(0xFFFFFFFFL, dataLen));
        } catch (Throwable ignored) {
        }
    }

    private static void writeLEInt(RandomAccessFile raf, int v) throws Exception {
        raf.write(v & 0xff);
        raf.write((v >> 8) & 0xff);
        raf.write((v >> 16) & 0xff);
        raf.write((v >> 24) & 0xff);
    }

    private static void writeLEShort(RandomAccessFile raf, int v) throws Exception {
        raf.write(v & 0xff);
        raf.write((v >> 8) & 0xff);
    }

    private static Uri publish(Context app, File src) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver res = app.getContentResolver();
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Audio.Media.DISPLAY_NAME, src.getName());
                cv.put(MediaStore.Audio.Media.MIME_TYPE, "audio/x-wav");
                cv.put(MediaStore.Audio.Media.RELATIVE_PATH, Environment.DIRECTORY_MUSIC + "/SnapTweaks/CallRecordings");
                cv.put(MediaStore.Audio.Media.IS_PENDING, 1);
                Uri uri = res.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) return null;
                try (InputStream in = new FileInputStream(src); OutputStream os = res.openOutputStream(uri)) {
                    if (os == null) return null;
                    byte[] buf = new byte[32768];
                    int n;
                    while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.Audio.Media.IS_PENDING, 0);
                res.update(uri, done, null, null);
                return uri;
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "publish failed: " + t);
        }
        return Uri.fromFile(src);
    }
}
