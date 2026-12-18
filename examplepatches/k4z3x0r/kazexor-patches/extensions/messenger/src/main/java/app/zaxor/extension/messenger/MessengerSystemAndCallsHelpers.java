/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Runtime helpers for OwnVersion self-read spoofing and non-root dual-channel Call Recording.
 * 100% Non-Root, Android API 26 compile-clean.
 */
@SuppressWarnings("unused")
public final class MessengerSystemAndCallsHelpers {
    private static final String TAG_CALL_REC_PILL = "zaxor_call_record_pill";

    /** Rewritten at patch time by SpoofPackageVersionPatch when spoofing versionCode. */
    private static volatile int originalVersionCode = 0;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-calls-io");
        t.setDaemon(true);
        return t;
    });

    // Call recording state (temp-file streamed: zero heap OOM!)
    private static final AtomicBoolean RECORDING_ACTIVE = new AtomicBoolean(false);
    private static final Object AUDIO_LOCK = new Object();
    private static File farPcmFile;
    private static File nearPcmFile;
    private static OutputStream farPcmOut;
    private static OutputStream nearPcmOut;
    private static long farPcmBytes;
    private static long nearPcmBytes;
    private static volatile long recordingStartMs;
    private static volatile int detectedSampleRate = 48000;
    private static volatile int detectedNearSampleRate = 0;
    private static volatile long callStartMs;
    private static volatile boolean callInProgress;
    private static final java.util.Map<View, Boolean> ATTACHED_OVERLAYS =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    private MessengerSystemAndCallsHelpers() {}

    // ── Patch-time setter helper ────────────────────────────────────────────

    public static void setOriginalVersionCode(int code) {
        if (code > 0) originalVersionCode = code;
    }

    // ── Spoof Self Version-Code Reads (companion to SpoofPackageVersion) ────

    @SuppressWarnings("deprecation")
    public static int readVersionCode(PackageInfo info) {
        if (info == null) return 0;
        try {
            int orig = originalVersionCode;
            Context ctx = MessengerSettings.getAppContext();
            if (orig > 0 && ctx != null && ctx.getPackageName().equals(info.packageName)) {
                return orig;
            }
        } catch (Throwable ignored) {}
        return info.versionCode;
    }

    public static long readLongVersionCode(PackageInfo info) {
        if (info == null) return 0L;
        try {
            int orig = originalVersionCode;
            Context ctx = MessengerSettings.getAppContext();
            if (orig > 0 && ctx != null && ctx.getPackageName().equals(info.packageName)) {
                return orig;
            }
        } catch (Throwable ignored) {}
        if (Build.VERSION.SDK_INT >= 28) {
            return Api28Helper.getLongVersionCode(info);
        }
        return readVersionCode(info);
    }

    @TargetApi(28)
    private static final class Api28Helper {
        static long getLongVersionCode(PackageInfo info) {
            return info.getLongVersionCode();
        }
    }

    // ── Call Recording (WebRTC Java Audio Seam, Non-Root MediaStore) ────────

    public static boolean isCallAudioPipelineNeeded() {
        return MessengerSettings.isActive(MessengerPatchFeature.RECORD_CALLS);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void appendJavaAudioOverlayLayer(ArrayList layers) {
        if (layers == null || !isCallAudioPipelineNeeded()) return;
        try {
            Class<?> iface = app.zaxor.aurora.AuroraReflectCache.findClass("com.facebook.rsys.overlayconfigmanager.OverlayConfigLayerInterface");
            if (iface == null) return;
            int expectedSchemaLen = 0x194e;
            int observedLen = -1;
            for (Object existing : layers) {
                if (existing != null && iface.isInstance(existing)) {
                    try {
                        Method gv = iface.getMethod("getValues");
                        Object vals = gv.invoke(existing);
                        if (vals instanceof int[] && ((int[]) vals).length > observedLen) {
                            observedLen = ((int[]) vals).length;
                        }
                    } catch (Throwable ignored) {}
                }
            }
            if (observedLen > 0 && observedLen != expectedSchemaLen) {
                MessengerLogger.w("OverlayConfig schema length changed (" + observedLen + " != " + expectedSchemaLen + "); skipping index override safely.");
                return;
            }
            int tableLen = observedLen > 0 ? observedLen : expectedSchemaLen;
            final int[] values = new int[tableLen];
            for (int i = 0; i < values.length; i++) values[i] = -1;
            if (values.length > 0xb1d) {
                values[0xb1c] = 0;
                values[0xb1d] = 0;
            }
            Object proxy = Proxy.newProxyInstance(
                    iface.getClassLoader(),
                    new Class<?>[]{iface},
                    (p, method, args) -> {
                        String n = method.getName();
                        if ("getLayerSource".equals(n)) return 6;
                        if ("getValues".equals(n)) return values;
                        if ("logExposure".equals(n)) return null;
                        if ("toString".equals(n)) return "ZaxorJavaAudioOverlayLayer";
                        if ("hashCode".equals(n)) return System.identityHashCode(p);
                        if ("equals".equals(n)) return p == (args != null && args.length > 0 ? args[0] : null);
                        Class<?> rt = method.getReturnType();
                        if (rt == boolean.class) return Boolean.FALSE;
                        if (rt == int.class) return 0;
                        if (rt == long.class) return 0L;
                        if (rt == float.class) return 0f;
                        if (rt == double.class) return 0d;
                        if (rt == short.class) return (short) 0;
                        if (rt == byte.class) return (byte) 0;
                        if (rt == char.class) return '\0';
                        return null;
                    }
            );
            layers.add(proxy);
        } catch (Throwable t) {
            MessengerLogger.w("appendJavaAudioOverlayLayer skipped: " + t.getMessage());
        }
    }

    public static void onCallPlayoutStarted() {
        callInProgress = true;
        callStartMs = System.currentTimeMillis();
        if (MessengerSettings.isActive(MessengerPatchFeature.RECORD_CALLS)) {
            MAIN.post(MessengerSystemAndCallsHelpers::attachCallRecordPillToCurrent);
        }
    }

    public static void onCallPlayoutStopped() {
        callInProgress = false;
        if (RECORDING_ACTIVE.compareAndSet(true, false)) {
            flushAndSaveCallRecording();
        }
        MAIN.post(MessengerSystemAndCallsHelpers::detachCallOverlays);
    }

    public static void onFarEndPcm(ByteBuffer buf, int bytes) {
        if (buf == null || bytes <= 0) return;
        if (bytes == 960 || bytes == 1920) detectedSampleRate = 48000;
        else if (bytes == 640 || bytes == 1280) detectedSampleRate = 32000;
        else if (bytes == 320) detectedSampleRate = 16000;

        if (RECORDING_ACTIVE.get()) {
            byte[] copy = copyBuffer(buf, bytes);
            synchronized (AUDIO_LOCK) {
                if (farPcmOut != null && farPcmBytes < 96L * 1024L * 1024L) {
                    try {
                        farPcmOut.write(copy, 0, copy.length);
                        farPcmBytes += copy.length;
                    } catch (Throwable ignored) {}
                }
            }
        }
    }

    public static void onNearEndPcm(ByteBuffer buf, int bytes) {
        if (buf == null || bytes <= 0 || !RECORDING_ACTIVE.get()) return;
        if (bytes == 960 || bytes == 1920) detectedNearSampleRate = 48000;
        else if (bytes == 640 || bytes == 1280) detectedNearSampleRate = 32000;
        else if (bytes == 480) detectedNearSampleRate = 24000;
        else if (bytes == 320) detectedNearSampleRate = 16000;
        byte[] copy = copyBuffer(buf, bytes);
        synchronized (AUDIO_LOCK) {
            if (nearPcmOut != null && nearPcmBytes < 96L * 1024L * 1024L) {
                try {
                    nearPcmOut.write(copy, 0, copy.length);
                    nearPcmBytes += copy.length;
                } catch (Throwable ignored) {}
            }
        }
    }

    static boolean isCallActivityClassName(String className) {
        if (className == null || className.isEmpty()) return false;
        String lower = className.toLowerCase(Locale.ROOT);
        if (lower.contains("settings") || lower.contains("preference") || lower.contains("history")) {
            return false;
        }
        return lower.contains("incallactivity")
                || lower.contains("rtccallactivity")
                || lower.contains("voipactivity")
                || lower.contains("videocallactivity")
                || lower.endsWith(".callactivity");
    }

    public static void onActivityResumedForCalls(Activity activity) {
        if (activity == null) return;
        boolean isCallAct = isCallActivityClassName(activity.getClass().getName());
        if (isCallAct && !callInProgress) {
            callInProgress = true;
            callStartMs = System.currentTimeMillis();
        }
        if (!callInProgress) return;
        if (MessengerSettings.isActive(MessengerPatchFeature.RECORD_CALLS)) {
            attachCallRecordPill(activity);
        }
    }

    public static void onActivityDestroyedForCalls(Activity activity) {
        if (activity == null) return;
        if (!isCallActivityClassName(activity.getClass().getName())) return;
        callInProgress = false;
        if (RECORDING_ACTIVE.compareAndSet(true, false)) {
            flushAndSaveCallRecording();
        }
        MAIN.post(MessengerSystemAndCallsHelpers::detachCallOverlays);
    }

    private static void attachCallRecordPillToCurrent() {
        Activity a = MessengerRuntime.getCurrentActivity();
        if (a != null) attachCallRecordPill(a);
    }

    private static void attachCallRecordPill(final Activity activity) {
        try {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            ViewGroup content = activity.findViewById(android.R.id.content);
            if (content == null) return;
            View existing = content.findViewWithTag(TAG_CALL_REC_PILL);
            if (existing != null) return;

            final TextView pill = new TextView(activity);
            pill.setTag(TAG_CALL_REC_PILL);
            pill.setTextColor(Color.WHITE);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            int px = dp(activity, 12);
            int py = dp(activity, 7);
            pill.setPadding(px, py, px, py);
            updateRecordPillStyle(activity, pill, RECORDING_ACTIVE.get());

            pill.setOnClickListener(v -> {
                if (!callInProgress) {
                    detachCallOverlays();
                    return;
                }
                if (RECORDING_ACTIVE.compareAndSet(false, true)) {
                    boolean opened;
                    synchronized (AUDIO_LOCK) {
                        opened = openTempPcmStreamsLocked(activity.getApplicationContext());
                    }
                    if (!opened) {
                        RECORDING_ACTIVE.set(false);
                        updateRecordPillStyle(activity, pill, false);
                        Toast.makeText(activity, MessengerI18n.t(
                                "Không thể tạo tệp tạm ghi âm cuộc gọi.",
                                "Failed to open temporary call recording stream."), Toast.LENGTH_SHORT).show();
                    } else {
                        boolean wantVideo = MessengerSettings.isCallRecordingVideo();
                        boolean videoStarted = wantVideo && MessengerCallVideoRecorder.start(activity);
                        updateRecordPillStyle(activity, pill, true);
                        Toast.makeText(activity, videoStarted
                                ? MessengerI18n.t("Đang quay video + ghi âm cuộc gọi...", "Recording call video + audio...")
                                : MessengerI18n.t("Đang ghi âm cuộc gọi...", "Recording call..."), Toast.LENGTH_SHORT).show();
                    }
                } else if (RECORDING_ACTIVE.compareAndSet(true, false)) {
                    updateRecordPillStyle(activity, pill, false);
                    flushAndSaveCallRecording();
                }
            });

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.END);
            lp.topMargin = dp(activity, 72);
            lp.rightMargin = dp(activity, 14);
            content.addView(pill, lp);
            ATTACHED_OVERLAYS.put(pill, Boolean.TRUE);
        } catch (Throwable ignored) {}
    }

    private static boolean openTempPcmStreamsLocked(Context ctx) {
        closeTempPcmStreamsLocked(true);
        if (ctx == null) return false;
        try {
            File dir = ctx.getCacheDir();
            long stamp = System.currentTimeMillis();
            farPcmFile = new File(dir, "zaxor_call_far_" + stamp + ".pcm");
            nearPcmFile = new File(dir, "zaxor_call_near_" + stamp + ".pcm");
            farPcmOut = new java.io.BufferedOutputStream(new FileOutputStream(farPcmFile), 32768);
            nearPcmOut = new java.io.BufferedOutputStream(new FileOutputStream(nearPcmFile), 32768);
            farPcmBytes = 0L;
            nearPcmBytes = 0L;
            detectedNearSampleRate = 0;
            recordingStartMs = stamp;
            return true;
        } catch (Throwable t) {
            closeTempPcmStreamsLocked(true);
            MessengerLogger.w("openTempPcmStreamsLocked failed: " + t.getMessage());
            return false;
        }
    }

    private static void closeTempPcmStreamsLocked(boolean deleteFiles) {
        try { if (farPcmOut != null) farPcmOut.close(); } catch (Throwable ignored) {}
        try { if (nearPcmOut != null) nearPcmOut.close(); } catch (Throwable ignored) {}
        farPcmOut = null;
        nearPcmOut = null;
        if (deleteFiles) {
            if (farPcmFile != null) {
                //noinspection ResultOfMethodCallIgnored
                farPcmFile.delete();
                farPcmFile = null;
            }
            if (nearPcmFile != null) {
                //noinspection ResultOfMethodCallIgnored
                nearPcmFile.delete();
                nearPcmFile = null;
            }
        }
    }

    private static void updateRecordPillStyle(Context ctx, TextView pill, boolean active) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(ctx, 20));
        bg.setColor(active ? 0xE6D93025 : 0xCC131B2E);
        bg.setStroke(dp(ctx, 1), active ? 0xFFFF8A80 : 0x66FFFFFF);
        pill.setBackground(bg);
        boolean videoMode = MessengerSettings.isCallRecordingVideo();
        pill.setText(active
                ? (MessengerCallVideoRecorder.isActive()
                        ? MessengerI18n.t("⏹ Dừng quay", "⏹ Stop Video")
                        : MessengerI18n.t("⏹ Dừng ghi âm", "⏹ Stop Rec"))
                : (videoMode
                        ? MessengerI18n.t("🎥 Quay Video", "🎥 Rec Video")
                        : MessengerI18n.t("⏺ Ghi âm", "⏺ Record")));
    }

    private static void detachCallOverlays() {
        List<View> views;
        synchronized (ATTACHED_OVERLAYS) {
            views = new ArrayList<>(ATTACHED_OVERLAYS.keySet());
            ATTACHED_OVERLAYS.clear();
        }
        for (View v : views) {
            if (v == null) continue;
            try {
                if (v.getParent() instanceof ViewGroup) {
                    ((ViewGroup) v.getParent()).removeView(v);
                }
            } catch (Throwable ignored) {}
        }
    }

    private static void flushAndSaveCallRecording() {
        final File videoFile = MessengerCallVideoRecorder.stopAndDetachVideoFile();
        final File farFile;
        final File nearFile;
        final long elapsedMs = Math.max(500L, System.currentTimeMillis() - recordingStartMs);
        final int farFallbackRate = detectedSampleRate;
        final int nearFallbackRate = detectedNearSampleRate > 0 ? detectedNearSampleRate : detectedSampleRate;
        synchronized (AUDIO_LOCK) {
            farFile = farPcmFile;
            nearFile = nearPcmFile;
            farPcmFile = null;
            nearPcmFile = null;
            closeTempPcmStreamsLocked(false);
        }
        final long farBytes = (farFile != null && farFile.isFile()) ? farFile.length() : 0L;
        final long nearBytes = (nearFile != null && nearFile.isFile()) ? nearFile.length() : 0L;
        final int farRate = farBytes > 0L
                ? MessengerCallVideoRecorder.inferSampleRateFromBytesAndDuration(farBytes, elapsedMs, farFallbackRate)
                : farFallbackRate;
        final int nearRate = nearBytes > 0L
                ? MessengerCallVideoRecorder.inferSampleRateFromBytesAndDuration(nearBytes, elapsedMs, nearFallbackRate)
                : nearFallbackRate;
        final int rate = (farBytes > 0L && nearBytes > 0L)
                ? Math.max(farRate, nearRate)
                : (nearBytes > 0L ? nearRate : farRate);
        boolean hasAudio = (farFile != null && farFile.isFile() && farFile.length() > 0)
                || (nearFile != null && nearFile.isFile() && nearFile.length() > 0);
        boolean hasVideo = videoFile != null && videoFile.isFile() && videoFile.length() > 0;
        if (!hasAudio && !hasVideo) {
            MessengerLogger.w("flushAndSaveCallRecording: no captured frames or PCM audio (frames="
                    + MessengerCallVideoRecorder.getLastFrameCount()
                    + ", lastVideoError=" + MessengerCallVideoRecorder.getLastErrorReason() + ")");
            Context toastCtx = MessengerSettings.getAppContext();
            if (toastCtx != null) {
                MAIN.post(() -> Toast.makeText(toastCtx, MessengerI18n.t(
                        "Không thu được khung hình/âm thanh cuộc gọi (xem Aurora Diagnostics).",
                        "No call video frames or audio captured (check Aurora Diagnostics)."),
                        Toast.LENGTH_SHORT).show());
            }
            if (farFile != null) { //noinspection ResultOfMethodCallIgnored
                farFile.delete();
            }
            if (nearFile != null) { //noinspection ResultOfMethodCallIgnored
                nearFile.delete();
            }
            if (videoFile != null) { //noinspection ResultOfMethodCallIgnored
                videoFile.delete();
            }
            return;
        }
        final boolean stereo = MessengerSettings.isCallRecordingStereo();
        IO_EXEC.execute(() -> {
            Context ctx = MessengerSettings.getAppContext();
            if (ctx == null) return;
            try {
                String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
                if (hasVideo) {
                    String mp4Name = "MessengerCallVideo_" + stamp + ".mp4";
                    boolean savedMp4 = MessengerCallVideoRecorder.muxAndSaveMp4NonRoot(
                            ctx, mp4Name, videoFile, farFile, nearFile, farRate, nearRate, stereo);
                    if (savedMp4) {
                        MAIN.post(() -> Toast.makeText(ctx, MessengerI18n.t(
                                "Đã lưu video cuộc gọi: Movies/MessengerAurora/" + mp4Name,
                                "Saved call video: Movies/MessengerAurora/" + mp4Name), Toast.LENGTH_LONG).show());
                        return;
                    }
                    MessengerLogger.w("flushAndSaveCallRecording: muxAndSaveMp4NonRoot returned false for " + mp4Name);
                    if (!hasAudio) {
                        MAIN.post(() -> Toast.makeText(ctx, MessengerI18n.t(
                                "Không thể lưu video cuộc gọi vào Movies/MessengerAurora.",
                                "Failed to save call video to Movies/MessengerAurora."), Toast.LENGTH_SHORT).show());
                    }
                }
                if (hasAudio) {
                    String name = "MessengerCall_" + stamp + ".wav";
                    boolean saved = saveStreamedWavNonRoot(ctx, name, farFile, nearFile, rate, stereo);
                    MAIN.post(() -> Toast.makeText(ctx, saved
                            ? MessengerI18n.t("Đã lưu ghi âm cuộc gọi: " + name, "Saved call recording: " + name)
                            : MessengerI18n.t("Không thể lưu tệp ghi âm cuộc gọi.", "Failed to save call recording."),
                            Toast.LENGTH_SHORT).show());
                }
            } catch (Throwable t) {
                MessengerLogger.e("flushAndSaveCallRecording error", t);
            } finally {
                if (videoFile != null) { //noinspection ResultOfMethodCallIgnored
                    videoFile.delete();
                }
                if (farFile != null) { //noinspection ResultOfMethodCallIgnored
                    farFile.delete();
                }
                if (nearFile != null) { //noinspection ResultOfMethodCallIgnored
                    nearFile.delete();
                }
            }
        });
    }

    private static void streamWavToOutput(OutputStream os, File farFile, File nearFile, int sampleRate, boolean stereo) throws Exception {
        long farLen = (farFile != null && farFile.isFile()) ? farFile.length() : 0L;
        long nearLen = (nearFile != null && nearFile.isFile()) ? nearFile.length() : 0L;
        long farSamples = farLen / 2L;
        long nearSamples = nearLen / 2L;
        long frames = Math.max(farSamples, nearSamples);
        int channels = stereo ? 2 : 1;
        int dataSize = (int) Math.min(Integer.MAX_VALUE - 44L, frames * channels * 2L);

        ByteBuffer hdr = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN);
        hdr.put(new byte[]{'R', 'I', 'F', 'F'});
        hdr.putInt(36 + dataSize);
        hdr.put(new byte[]{'W', 'A', 'V', 'E', 'f', 'm', 't', ' '});
        hdr.putInt(16);
        hdr.putShort((short) 1);
        hdr.putShort((short) channels);
        hdr.putInt(sampleRate);
        hdr.putInt(sampleRate * channels * 2);
        hdr.putShort((short) (channels * 2));
        hdr.putShort((short) 16);
        hdr.put(new byte[]{'d', 'a', 't', 'a'});
        hdr.putInt(dataSize);
        os.write(hdr.array());

        java.io.InputStream farIn = farLen > 0 ? new java.io.BufferedInputStream(new java.io.FileInputStream(farFile), 32768) : null;
        java.io.InputStream nearIn = nearLen > 0 ? new java.io.BufferedInputStream(new java.io.FileInputStream(nearFile), 32768) : null;
        try {
            byte[] fBuf = new byte[8192];
            byte[] nBuf = new byte[8192];
            byte[] outBuf = new byte[stereo ? 16384 : 8192];
            long remainingFrames = frames;
            while (remainingFrames > 0) {
                int chunkFrames = (int) Math.min(4096L, remainingFrames);
                int wantBytes = chunkFrames * 2;
                int fRead = readFullyOrZero(farIn, fBuf, wantBytes);
                int nRead = readFullyOrZero(nearIn, nBuf, wantBytes);
                int outPos = 0;
                for (int i = 0; i < chunkFrames; i++) {
                    short fs = (i * 2 + 1 < fRead) ? (short) ((fBuf[i * 2] & 0xFF) | (fBuf[i * 2 + 1] << 8)) : 0;
                    short ns = (i * 2 + 1 < nRead) ? (short) ((nBuf[i * 2] & 0xFF) | (nBuf[i * 2 + 1] << 8)) : 0;
                    if (stereo) {
                        outBuf[outPos++] = (byte) (fs & 0xFF);
                        outBuf[outPos++] = (byte) ((fs >>> 8) & 0xFF);
                        outBuf[outPos++] = (byte) (ns & 0xFF);
                        outBuf[outPos++] = (byte) ((ns >>> 8) & 0xFF);
                    } else {
                        int mixed = Math.max(-32768, Math.min(32767, (int) fs + (int) ns));
                        outBuf[outPos++] = (byte) (mixed & 0xFF);
                        outBuf[outPos++] = (byte) ((mixed >>> 8) & 0xFF);
                    }
                }
                os.write(outBuf, 0, outPos);
                remainingFrames -= chunkFrames;
            }
        } finally {
            try { if (farIn != null) farIn.close(); } catch (Throwable ignored) {}
            try { if (nearIn != null) nearIn.close(); } catch (Throwable ignored) {}
        }
    }

    private static int readFullyOrZero(java.io.InputStream is, byte[] buf, int want) throws Exception {
        if (is == null) return 0;
        int total = 0;
        while (total < want) {
            int n = is.read(buf, total, want - total);
            if (n == -1) break;
            total += n;
        }
        return total;
    }

    @SuppressLint("InlinedApi")
    private static boolean saveStreamedWavNonRoot(Context ctx, String fileName, File farFile, File nearFile, int sampleRate, boolean stereo) {
        Uri insertedUri = null;
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver cr = ctx.getContentResolver();
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, "audio/wav");
                String rel = Build.VERSION.SDK_INT >= 31
                        ? Environment.DIRECTORY_RECORDINGS + "/Messenger Calls"
                        : Environment.DIRECTORY_MUSIC + "/Messenger Calls";
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH, rel);
                cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
                insertedUri = cr.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, cv);
                if (insertedUri == null) return false;
                try (OutputStream os = cr.openOutputStream(insertedUri)) {
                    if (os == null) {
                        cr.delete(insertedUri, null, null);
                        return false;
                    }
                    streamWavToOutput(os, farFile, nearFile, sampleRate, stereo);
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                cr.update(insertedUri, done, null, null);
                return true;
            }
            File dir = new File(ctx.getExternalFilesDir(Environment.DIRECTORY_MUSIC), "Messenger Calls");
            if (!dir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
            }
            File f = new File(dir, fileName);
            try (FileOutputStream fos = new FileOutputStream(f)) {
                streamWavToOutput(fos, farFile, nearFile, sampleRate, stereo);
            }
            return true;
        } catch (Throwable t) {
            if (insertedUri != null && Build.VERSION.SDK_INT >= 29) {
                try { ctx.getContentResolver().delete(insertedUri, null, null); } catch (Throwable ignored) {}
            }
            MessengerLogger.e("saveStreamedWavNonRoot failed", t);
            return false;
        }
    }

    static byte[] buildWav(byte[] far, byte[] near, int sampleRate, boolean stereo) {
        int farSamples = far.length / 2;
        int nearSamples = near.length / 2;
        int frames = Math.max(farSamples, nearSamples);
        int channels = stereo ? 2 : 1;
        int dataSize = frames * channels * 2;
        ByteBuffer out = ByteBuffer.allocate(44 + dataSize).order(ByteOrder.LITTLE_ENDIAN);
        out.put(new byte[]{'R', 'I', 'F', 'F'});
        out.putInt(36 + dataSize);
        out.put(new byte[]{'W', 'A', 'V', 'E', 'f', 'm', 't', ' '});
        out.putInt(16);
        out.putShort((short) 1);
        out.putShort((short) channels);
        out.putInt(sampleRate);
        out.putInt(sampleRate * channels * 2);
        out.putShort((short) (channels * 2));
        out.putShort((short) 16);
        out.put(new byte[]{'d', 'a', 't', 'a'});
        out.putInt(dataSize);
        for (int i = 0; i < frames; i++) {
            short fs = i < farSamples ? (short) ((far[i * 2] & 0xFF) | (far[i * 2 + 1] << 8)) : 0;
            short ns = i < nearSamples ? (short) ((near[i * 2] & 0xFF) | (near[i * 2 + 1] << 8)) : 0;
            if (stereo) {
                out.putShort(fs);
                out.putShort(ns);
            } else {
                int mixed = Math.max(-32768, Math.min(32767, (int) fs + (int) ns));
                out.putShort((short) mixed);
            }
        }
        return out.array();
    }

    private static byte[] copyBuffer(ByteBuffer buf, int len) {
        int avail = Math.min(len, buf.remaining());
        byte[] out = new byte[Math.max(0, avail)];
        if (avail > 0) {
            int pos = buf.position();
            buf.get(out, 0, avail);
            buf.position(pos);
        }
        return out;
    }

    private static int dp(Context ctx, int d) {
        return Math.round(d * ctx.getResources().getDisplayMetrics().density);
    }
}
