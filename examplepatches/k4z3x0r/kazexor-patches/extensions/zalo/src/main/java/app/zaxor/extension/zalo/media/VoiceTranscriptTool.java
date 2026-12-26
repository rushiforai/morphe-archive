/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/media/VoiceTranscriptTool.java
// Java / Android API 26+ / On-Device Voice-to-Text Transcript Engine (MediaCodec -> 16kHz PCM -> SpeechRecognizer)

package app.zaxor.extension.zalo.media;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.speech.RecognitionListener;
import android.speech.SpeechRecognizer;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.chat.MessageMenuRegistry;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * on-device Voice-to-Text transcript tool for Zalo voice messages.
 *
 * <p>Decodes local {@code .amr/.m4a/.aac/.ogg/.opus} voice notes via {@link MediaExtractor} and
 * {@link MediaCodec}, downmixes and resamples to 16 kHz mono 16-bit PCM, and feeds the PCM stream
 * directly into Android's on-device {@link SpeechRecognizer} over a {@link ParcelFileDescriptor}
 * pipe on Android 13+ (API 33+) — zero external servers, zero audio upload. On Android 8–12
 * (API 26–32), displays audio metadata &amp; clean guidance so it never crashes.
 */
public final class VoiceTranscriptTool {
    private static final String TAG = "VoiceTranscriptTool";
    public static final int MENU_ITEM_TRANSCRIPT_ID = 0x5A585654; // "ZXVT"
    public static final int TARGET_SAMPLE_RATE = 16_000;
    private static final int MAX_DECODE_PCM_BYTES = 16_000 * 2 * 90; // Cap at 90s of 16kHz 16-bit mono (~2.88 MB)

    private static final ExecutorService DECODE_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-voice-transcript");
        t.setDaemon(true);
        return t;
    });

    private VoiceTranscriptTool() { }

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.VOICE_TRANSCRIPT_ENABLED, false);
    }

    /**
     * Pure-JVM linear downmixer &amp; resampler converting arbitrary signed 16-bit little-endian PCM
     * into 16 kHz mono 16-bit PCM suitable for Android's on-device {@code SpeechRecognizer}.
     */
    public static byte[] resampleTo16kMono(byte[] inputPcm, int srcSampleRate, int srcChannels) {
        if (inputPcm == null || inputPcm.length < 2 || srcSampleRate <= 0) {
            return new byte[0];
        }
        int channels = Math.max(1, Math.min(8, srcChannels));
        int bytesPerFrame = channels * 2;
        int srcFrames = inputPcm.length / bytesPerFrame;
        if (srcFrames <= 0) return new byte[0];

        short[] mono = new short[srcFrames];
        ByteBuffer inBuf = ByteBuffer.wrap(inputPcm).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = 0; i < srcFrames; i++) {
            int sum = 0;
            for (int ch = 0; ch < channels; ch++) {
                sum += inBuf.getShort(i * bytesPerFrame + ch * 2);
            }
            mono[i] = (short) (sum / channels);
        }

        if (srcSampleRate == TARGET_SAMPLE_RATE) {
            byte[] direct = new byte[srcFrames * 2];
            ByteBuffer.wrap(direct).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(mono);
            return direct;
        }

        double ratio = (double) srcSampleRate / TARGET_SAMPLE_RATE;
        int outFrames = Math.max(1, (int) Math.floor(srcFrames / ratio));
        int maxFrames = MAX_DECODE_PCM_BYTES / 2;
        if (outFrames > maxFrames) outFrames = maxFrames;
        byte[] out = new byte[outFrames * 2];
        ByteBuffer outBuf = ByteBuffer.wrap(out).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = 0; i < outFrames; i++) {
            double srcPos = i * ratio;
            int idx0 = (int) srcPos;
            int idx1 = Math.min(srcFrames - 1, idx0 + 1);
            double frac = srcPos - idx0;
            int sample = (int) Math.round(mono[idx0] * (1.0 - frac) + mono[idx1] * frac);
            if (sample > Short.MAX_VALUE) sample = Short.MAX_VALUE;
            if (sample < Short.MIN_VALUE) sample = Short.MIN_VALUE;
            outBuf.putShort(i * 2, (short) sample);
        }
        return out;
    }

    /** Pure-JVM helper computing approximate duration in seconds for 16kHz mono 16-bit PCM. */
    public static float pcmDurationSeconds(int pcmByteCount) {
        if (pcmByteCount <= 0) return 0f;
        return pcmByteCount / (float) (TARGET_SAMPLE_RATE * 2);
    }

    /** Pure-JVM language tag selector matching Zalo UI locale. */
    public static String resolveLanguageTag(boolean vietnamese) {
        return vietnamese ? "vi-VN" : Locale.getDefault().toLanguageTag();
    }

    /** Registers the 1-tap "Chuyển giọng nói thành chữ" menu action on voice notes. */
    public static void appendMenuItem(List<Object> items, Object menuView, Context context, Object message) {
        if (!isEnabled(context) || !VoiceNoteTools.isVoiceMessage(message)) return;
        try {
            boolean vi = ZaloEnv.isVietnamese(Patch.VOICE_NOTE_TOOLS, context);
            int icon = MessageMenuRegistry.resolveDrawableId(context,
                "zds_ic_translate_line_24", "zds_ic_microphone_line_24", "zds_ic_copy_line_24");
            items.add(MessageMenuRegistry.createItem(menuView, MENU_ITEM_TRANSCRIPT_ID,
                vi ? "Chuyển giọng nói thành chữ" : "Transcribe voice note", icon));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.VOICE_NOTE_TOOLS, TAG, "append transcript item failed", failure);
        }
    }

    static boolean handleMenuClick(int itemId, Context context, Object message,
            java.util.function.BooleanSupplier stillAllowed) {
        if (itemId != MENU_ITEM_TRANSCRIPT_ID) return false;
        if (context == null || !isEnabled(context) || !stillAllowed.getAsBoolean()) return true;
        String path = MessageMenuRegistry.extractLocalMediaPath(message);
        transcribeFile(context, path, () -> isEnabled(context) && stillAllowed.getAsBoolean());
        return true;
    }

    private static void transcribeFile(Context context, String rawPath, java.util.function.BooleanSupplier stillAllowed) {
        Activity activity = ZaloEnv.topActivity(context);
        Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        boolean vi = ZaloEnv.isVietnamese(Patch.VOICE_NOTE_TOOLS, appCtx);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        if (rawPath == null || rawPath.isEmpty() || !new File(rawPath).isFile()) {
            Toast.makeText(activity,
                vi ? "Hãy bấm nghe tin nhắn thoại một lần trước để tải file về máy rồi chuyển chữ"
                    : "Play the voice note once first so it downloads locally before transcribing",
                Toast.LENGTH_LONG).show();
            return;
        }
        File file = VoiceNoteTools.resolveSafeVoiceFile(appCtx, rawPath);
        if (file == null) {
            Toast.makeText(activity,
                vi ? "Tệp tin nhắn thoại không hợp lệ" : "Invalid voice note file",
                Toast.LENGTH_SHORT).show();
            return;
        }
        Hits.voiceNoteTools();
        showTranscriptDialog(activity, file, vi, stillAllowed);
    }

    private static void showTranscriptDialog(Activity activity, File audioFile, boolean vi,
            java.util.function.BooleanSupplier stillAllowed) {
        boolean dark = ZaloUi.isDarkMode(activity,
            activity.getWindow() == null ? null : activity.getWindow().getDecorView());

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(activity, 18), ZaloUi.px(activity, 16),
            ZaloUi.px(activity, 18), ZaloUi.px(activity, 14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ZaloUi.dialogColor(activity, dark));
        bg.setCornerRadius(ZaloUi.px(activity, 18));
        bg.setStroke(Math.max(1, ZaloUi.px(activity, 1)), dark ? 0x33FFFFFF : 0x1A000000);
        box.setBackground(bg);

        TextView title = ZaloUi.text(activity,
            vi ? "Chuyển giọng nói thành chữ (Offline)" : "On-Device Voice Transcript", dark);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);

        TextView statusView = ZaloUi.text(activity,
            vi ? "Đang giải mã âm thanh 16kHz..." : "Decoding audio to 16kHz PCM...", dark);
        statusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        statusView.setTextColor(dark ? 0xFF7CC4FF : 0xFF005CE6);
        statusView.setPadding(0, ZaloUi.px(activity, 4), 0, ZaloUi.px(activity, 10));
        box.addView(statusView);

        ScrollView scroll = new ScrollView(activity);
        TextView transcriptView = ZaloUi.text(activity, "", dark);
        transcriptView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        transcriptView.setTextIsSelectable(true);
        transcriptView.setLineSpacing(0f, 1.28f);
        transcriptView.setPadding(ZaloUi.px(activity, 12), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 12), ZaloUi.px(activity, 10));
        GradientDrawable textBg = new GradientDrawable();
        textBg.setColor(dark ? 0xFF1A202D : 0xFFF3F6FA);
        textBg.setCornerRadius(ZaloUi.px(activity, 12));
        transcriptView.setBackground(textBg);
        scroll.addView(transcriptView);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(activity, 170));
        box.addView(scroll, scrollLp);

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actLp.topMargin = ZaloUi.px(activity, 12);

        TextView copyBtn = makeBtn(activity, vi ? "Sao chép" : "Copy", dark, true);
        copyBtn.setEnabled(false);
        copyBtn.setAlpha(0.45f);
        copyBtn.setOnClickListener(v -> {
            if (!stillAllowed.getAsBoolean()) {
                dialog.dismiss();
                return;
            }
            CharSequence txt = transcriptView.getText();
            if (txt != null && txt.length() > 0) {
                ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("ZaloVoiceTranscript", txt));
                Toast.makeText(activity, vi ? "Đã sao chép văn bản" : "Transcript copied", Toast.LENGTH_SHORT).show();
            }
        });
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp1.rightMargin = ZaloUi.px(activity, 8);
        actions.addView(copyBtn, lp1);

        TextView closeBtn = makeBtn(activity, vi ? "Đóng" : "Close", dark, false);
        actions.addView(closeBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        box.addView(actions, actLp);

        dialog.setContentView(box);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.90f);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        final AtomicBoolean cancelled = new AtomicBoolean(false);
        final SpeechRecognizer[] recognizerHolder = new SpeechRecognizer[1];
        Runnable cleanup = () -> {
            cancelled.set(true);
            SpeechRecognizer sr = recognizerHolder[0];
            recognizerHolder[0] = null;
            if (sr != null) {
                try {
                    sr.cancel();
                    sr.destroy();
                } catch (Throwable ignored) { }
            }
        };
        closeBtn.setOnClickListener(v -> {
            cleanup.run();
            dialog.dismiss();
        });
        dialog.setOnDismissListener(d -> cleanup.run());
        dialog.show();

        Handler main = new Handler(Looper.getMainLooper());
        DECODE_EXECUTOR.execute(() -> {
            try {
                if (cancelled.get() || !stillAllowed.getAsBoolean()) return;
                byte[] pcm = decodeFileTo16kMonoPcm(audioFile);
                if (cancelled.get()) return;
                if (pcm.length == 0) {
                    main.post(() -> {
                        statusView.setText(vi ? "Không thể giải mã tệp âm thanh" : "Could not decode voice file");
                        transcriptView.setText(vi
                            ? "Không đọc được dữ liệu âm thanh từ tệp thoại này."
                            : "Unable to extract audio track from this voice note.");
                    });
                    return;
                }
                float durSec = pcmDurationSeconds(pcm.length);
                if (!VoiceTranscriptApi33.isSupported()) {
                    main.post(() -> {
                        statusView.setText(String.format(Locale.US,
                            vi ? "Đã giải mã %.1fs âm thanh (API %d)" : "Decoded %.1fs audio (API %d)",
                            durSec, Build.VERSION.SDK_INT));
                        transcriptView.setText(vi
                            ? "Nhận dạng giọng nói trực tiếp từ tệp âm thanh yêu cầu Android 13 (API 33) trở lên. "
                                + "Bạn có thể dùng nút 'Lưu tin nhắn thoại' để xuất tệp .m4a!"
                            : "Direct file-pipe SpeechRecognizer requires Android 13 (API 33+). "
                                + "Use 'Save voice note' to export the audio file.");
                    });
                    return;
                }
                main.post(() -> {
                    if (cancelled.get() || activity.isFinishing() || activity.isDestroyed()) return;
                    if (!stillAllowed.getAsBoolean()) {
                        dialog.dismiss();
                        return;
                    }
                    statusView.setText(String.format(Locale.US,
                        vi ? "Đang nhận dạng (%.1fs • %s)..." : "Transcribing (%.1fs • %s)...",
                        durSec, resolveLanguageTag(vi)));
                    startApi33Recognition(activity, pcm, vi, statusView, transcriptView, copyBtn, cancelled, recognizerHolder,
                        stillAllowed);
                });
            } catch (Throwable failure) {
                ZaxorLog.w(Patch.VOICE_NOTE_TOOLS, TAG, "voice decode failed", failure);
                main.post(() -> {
                    if (cancelled.get() || !stillAllowed.getAsBoolean()) return;
                    statusView.setText(vi ? "Giải mã thất bại" : "Decoding failed");
                    transcriptView.setText(failure.getClass().getSimpleName());
                });
            }
        });
    }

    private static void startApi33Recognition(
            Activity activity,
            byte[] pcm,
            boolean vi,
            TextView statusView,
            TextView transcriptView,
            TextView copyBtn,
            AtomicBoolean cancelled,
            SpeechRecognizer[] holder,
            java.util.function.BooleanSupplier stillAllowed) {
        try {
            ParcelFileDescriptor[] pipe = ParcelFileDescriptor.createPipe();
            ParcelFileDescriptor readEnd = pipe[0];
            ParcelFileDescriptor writeEnd = pipe[1];
            SpeechRecognizer sr = VoiceTranscriptApi33.createRecognizer(activity);
            holder[0] = sr;

            sr.setRecognitionListener(new RecognitionListener() {
                @Override public void onReadyForSpeech(Bundle params) { }
                @Override public void onBeginningOfSpeech() { }
                @Override public void onRmsChanged(float rmsdB) { }
                @Override public void onBufferReceived(byte[] buffer) { }
                @Override public void onEndOfSpeech() { }
                @Override public void onEvent(int eventType, Bundle params) { }

                @Override
                public void onPartialResults(Bundle partialResults) {
                    if (cancelled.get() || partialResults == null || !stillAllowed.getAsBoolean()) return;
                    ArrayList<String> list = partialResults.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (list != null && !list.isEmpty() && list.get(0) != null && !list.get(0).isEmpty()) {
                        transcriptView.setText(list.get(0));
                    }
                }

                @Override
                public void onResults(Bundle results) {
                    try { readEnd.close(); } catch (Throwable ignored) { }
                    if (cancelled.get() || !stillAllowed.getAsBoolean()) return;
                    ArrayList<String> list = results == null ? null
                        : results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    String best = (list != null && !list.isEmpty()) ? list.get(0) : "";
                    if (best != null && !best.trim().isEmpty()) {
                        statusView.setText(vi ? "Hoàn tất nhận dạng trên thiết bị" : "On-device transcription complete");
                        transcriptView.setText(best.trim());
                        copyBtn.setEnabled(true);
                        copyBtn.setAlpha(1f);
                    } else {
                        statusView.setText(vi ? "Không phát hiện lời nói rõ ràng" : "No clear speech detected");
                    }
                }

                @Override
                public void onError(int error) {
                    if (cancelled.get()) return;
                    statusView.setText(vi
                        ? ("Nhận dạng chưa sẵn sàng (mã " + error + ")")
                        : ("Speech recognizer error (" + error + ")"));
                    if (transcriptView.getText() == null || transcriptView.getText().length() == 0) {
                        transcriptView.setText(vi
                            ? "Hãy kiểm tra gói ngôn ngữ Tiếng Việt trong Cài đặt hệ thống -> Google -> Nhận dạng giọng nói ngoại tuyến."
                            : "Please check your Android on-device Speech Recognition language pack in System Settings.");
                    }
                    try { readEnd.close(); } catch (Throwable ignored) { }
                }
            });

            Intent intent = VoiceTranscriptApi33.buildAudioPipeIntent(readEnd, TARGET_SAMPLE_RATE, resolveLanguageTag(vi));
            sr.startListening(intent);

            // Feed PCM bytes asynchronously in real-time-friendly chunks, then close writeEnd to signal EOF.
            DECODE_EXECUTOR.execute(() -> {
                try (OutputStream out = new ParcelFileDescriptor.AutoCloseOutputStream(writeEnd)) {
                    int chunk = 3200; // 100ms of 16kHz 16-bit mono
                    for (int off = 0; off < pcm.length && !cancelled.get() && stillAllowed.getAsBoolean(); off += chunk) {
                        int len = Math.min(chunk, pcm.length - off);
                        out.write(pcm, off, len);
                    }
                    out.flush();
                } catch (Throwable ignored) { }
            });
        } catch (Throwable failure) {
            ZaxorLog.w(Patch.VOICE_NOTE_TOOLS, TAG, "API 33 SpeechRecognizer start failed", failure);
            statusView.setText(vi ? "Không thể khởi chạy SpeechRecognizer" : "SpeechRecognizer unavailable");
            transcriptView.setText(failure.getClass().getSimpleName());
        }
    }

    static int rawLimit(int rate, int channels) throws java.io.IOException {
        if (rate < 8000 || rate > 48000 || channels < 1 || channels > 2)
            throw new java.io.IOException("Unsupported voice format");
        return rate * channels * 2 * 90;
    }

    /** Decodes any Android-supported audio file into 16 kHz mono 16-bit PCM bytes. */
    static byte[] decodeFileTo16kMonoPcm(File audioFile) throws Exception {
        MediaExtractor extractor = new MediaExtractor();
        MediaCodec codec = null;
        try {
            extractor.setDataSource(audioFile.getAbsolutePath());
            int audioTrack = -1;
            MediaFormat format = null;
            for (int i = 0; i < extractor.getTrackCount(); i++) {
                MediaFormat f = extractor.getTrackFormat(i);
                String mime = f.getString(MediaFormat.KEY_MIME);
                if (mime != null && mime.startsWith("audio/")) {
                    audioTrack = i;
                    format = f;
                    break;
                }
            }
            if (audioTrack < 0 || format == null) return new byte[0];
            extractor.selectTrack(audioTrack);
            String mime = format.getString(MediaFormat.KEY_MIME);
            int sampleRate = format.containsKey(MediaFormat.KEY_SAMPLE_RATE)
                ? format.getInteger(MediaFormat.KEY_SAMPLE_RATE) : TARGET_SAMPLE_RATE;
            int channels = format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)
                ? format.getInteger(MediaFormat.KEY_CHANNEL_COUNT) : 1;

            codec = MediaCodec.createDecoderByType(mime);
            codec.configure(format, null, null, 0);
            codec.start();

            ByteArrayOutputStream rawPcm = new ByteArrayOutputStream(32_768);
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            boolean sawInputEos = false;
            boolean sawOutputEos = false;
            int maxRawBytes = rawLimit(sampleRate, channels);
            long deadline = android.os.SystemClock.elapsedRealtime() + 20_000L;

            while (!sawOutputEos && rawPcm.size() < maxRawBytes) {
                if (Thread.currentThread().isInterrupted() || android.os.SystemClock.elapsedRealtime() >= deadline)
                    throw new java.io.IOException("Voice decode timeout");
                if (!sawInputEos) {
                    int inIdx = codec.dequeueInputBuffer(10_000);
                    if (inIdx >= 0) {
                        ByteBuffer inBuf = codec.getInputBuffer(inIdx);
                        if (inBuf != null) {
                            int sampleSize = extractor.readSampleData(inBuf, 0);
                            if (sampleSize < 0) {
                                codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                                sawInputEos = true;
                            } else {
                                codec.queueInputBuffer(inIdx, 0, sampleSize, extractor.getSampleTime(), 0);
                                extractor.advance();
                            }
                        }
                    }
                }
                int outIdx = codec.dequeueOutputBuffer(info, 10_000);
                if (outIdx >= 0) {
                    ByteBuffer outBuf = codec.getOutputBuffer(outIdx);
                    if (outBuf != null && info.size > 0) {
                        byte[] chunk = new byte[Math.min(info.size, maxRawBytes - rawPcm.size())];
                        outBuf.position(info.offset);
                        outBuf.get(chunk);
                        rawPcm.write(chunk);
                    }
                    codec.releaseOutputBuffer(outIdx, false);
                    if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        sawOutputEos = true;
                    }
                } else if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    MediaFormat outFmt = codec.getOutputFormat();
                    if (rawPcm.size() != 0 || (outFmt.containsKey(MediaFormat.KEY_PCM_ENCODING)
                            && outFmt.getInteger(MediaFormat.KEY_PCM_ENCODING) != android.media.AudioFormat.ENCODING_PCM_16BIT))
                        throw new java.io.IOException("Unsupported PCM format");
                    if (outFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                        sampleRate = outFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE);
                    }
                    if (outFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                        channels = outFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
                    }
                    maxRawBytes = rawLimit(sampleRate, channels);
                }
            }
            return resampleTo16kMono(rawPcm.toByteArray(), sampleRate, channels);
        } finally {
            if (codec != null) {
                try { codec.stop(); } catch (Throwable ignored) { }
                try { codec.release(); } catch (Throwable ignored) { }
            }
            try { extractor.release(); } catch (Throwable ignored) { }
        }
    }

    private static TextView makeBtn(Activity activity, String label, boolean dark, boolean primary) {
        TextView btn = ZaloUi.text(activity, label, dark);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(ZaloUi.px(activity, 12), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 12), ZaloUi.px(activity, 10));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(activity, 10));
        if (primary) {
            bg.setColor(ZaloUi.accentColor(dark));
            btn.setTextColor(Color.WHITE);
        } else {
            bg.setColor(dark ? 0xFF232B3D : 0xFFEBF0F8);
        }
        btn.setBackground(bg);
        return btn;
    }
}
