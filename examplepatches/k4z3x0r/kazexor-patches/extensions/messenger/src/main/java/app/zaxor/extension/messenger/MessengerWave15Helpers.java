/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerWave15Helpers.java
// Java / Android API 26+ / Clean-Room Wave L & Wave M (194 -> 214 Exclusive Flagship Suite)
package app.zaxor.extension.messenger;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.pdf.PdfDocument;
import android.media.AudioManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Environment;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Clean-room runtime engine for KazeXor Messenger Wave L (Smart Productivity &amp; Media Powerhouse)
 * and Wave M (Everyday Power Utilities &amp; Anti-Scam) — bringing KazeXor Messenger to 214 patches.
 */
@SuppressWarnings("unused")
public final class MessengerWave15Helpers {
    public static final int MAX_MESSENGER_VIDEO_MB = 24;
    private static final long CACHE_MAX_AGE_MS = 7L * 24L * 60L * 60L * 1000L;

    private static final Pattern BANK_ACCOUNT_PATTERN = Pattern.compile(
            "(?i)(?:stk|tk|so tai khoan|account|vietcombank|vcb|techcombank|tcb|mbbank|mb|acb|bidv|vpbank|tpbank|vietinbank|agribank|momo)[:\\s#-]*([0-9]{8,16})");
    private static final Pattern PARCEL_TRACKING_PATTERN = Pattern.compile(
            "(?i)\\b((?:SPXVN|VN|GHTK|GHN|JT|VTP)[A-Z0-9]{7,16})\\b");
    private static final Pattern SCAM_PATTERN = Pattern.compile(
            "(?i)(tuyen ctv|viec nhe luong cao|nhan qua mien phi|vay tien nhanh|khong the chap|cap nhat vneid|tai khoan bi khoa|nhap ma otp|chuyen khoan xac minh|cuoc goi cong an|san thuong|tang 500k)");
    private static final Pattern URL_PATTERN = Pattern.compile("https?://\\S+");
    private static final Pattern MONEY_PATTERN = Pattern.compile("(?i)\\b\\d{1,3}(?:[.,]\\d{3})+(?:\\s?(?:d|đ|vnd|k|tr))?\\b");

    private static volatile boolean decoyModeActive = false;
    private static volatile TextToSpeech activeTts = null;

    private MessengerWave15Helpers() {}

    // ── 1. Smart Bank & Parcel Extractor ────────────────────────────────────

    public static String extractBankOrParcelCode(String text) {
        if (text == null || text.isEmpty()) return null;
        Matcher mBank = BANK_ACCOUNT_PATTERN.matcher(text);
        if (mBank.find()) return mBank.group(1);
        Matcher mParcel = PARCEL_TRACKING_PATTERN.matcher(text);
        if (mParcel.find()) return mParcel.group(1);
        return null;
    }

    // ── 2. Anti-Scam & Spam Detector (Offline, Zero PII) ────────────────────

    public static boolean isLikelyScamMessage(String text) {
        if (text == null || text.isEmpty()) return false;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_ANTI_SCAM_DETECTOR)) return false;
        String folded = MessengerI18n.fold(text);
        return SCAM_PATTERN.matcher(folded).find();
    }

    // ── 3. Decoy PIN Panic Vault Mode ───────────────────────────────────────

    public static boolean isDecoyModeActive() {
        return decoyModeActive && MessengerSettings.isActive(MessengerPatchFeature.X0R_DECOY_PIN_PANIC_MODE);
    }

    public static boolean tryActivateDecoyPin(String enteredPin) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_DECOY_PIN_PANIC_MODE)) return false;
        String saved = MessengerSettings.getString("msg_x0r_decoy_pin", "");
        if (saved != null && !saved.isEmpty() && saved.equals(enteredPin)) {
            decoyModeActive = true;
            return true;
        }
        return false;
    }

    public static void clearDecoyMode() {
        decoyModeActive = false;
    }

    // ── 4. Late-Night Send Guard & Wrong-Chat Warning ───────────────────────

    public static boolean isWithinLateNightWindow(int hourOfDay) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_LATE_NIGHT_SEND_GUARD)) return false;
        int start = MessengerSettings.getInt("msg_x0r_late_night_start", 23);
        int end = MessengerSettings.getInt("msg_x0r_late_night_end", 6);
        if (start > end) {
            return hourOfDay >= start || hourOfDay < end;
        }
        return hourOfDay >= start && hourOfDay < end;
    }

    public static boolean isLateNightNow() {
        return isWithinLateNightWindow(Calendar.getInstance().get(Calendar.HOUR_OF_DAY));
    }

    public static boolean isProtectedWrongChatThread(String threadKey) {
        if (threadKey == null || threadKey.isEmpty()) return false;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_WRONG_CHAT_SEND_GUARD)) return false;
        String csv = MessengerSettings.getString("msg_x0r_wrong_chat_threads", "");
        if (csv == null || csv.isEmpty()) return false;
        for (String p : csv.split(",")) {
            if (threadKey.equals(p.trim())) return true;
        }
        return false;
    }

    // ── 5. Cellular Media Preload Saver & Smart 24MB Video Cap ──────────────

    @SuppressWarnings("deprecation")
    public static boolean isOnMeteredCellular(Context ctx) {
        if (ctx == null) return false;
        try {
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            NetworkInfo info = cm.getActiveNetworkInfo();
            return info != null && info.isConnected() && info.getType() == ConnectivityManager.TYPE_MOBILE;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean shouldPauseCellularPreload(Context ctx) {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_CELLULAR_MEDIA_SAVER)
                && isOnMeteredCellular(ctx);
    }

    public static int computeTargetVideoBitrateKbps(long durationMs, int targetMb) {
        long sec = Math.max(1L, durationMs / 1000L);
        long safeBytes = Math.max(1L, (long) targetMb * 1024L * 1024L * 92L / 100L);
        long totalKbps = (safeBytes * 8L) / (sec * 1000L);
        long videoKbps = Math.max(350L, Math.min(8000L, totalKbps - 128L));
        return (int) videoKbps;
    }

    // ── 6. Voice Audio Route Lock (Earpiece / Speaker) ──────────────────────

    public static void applyVoiceAudioRouteLock(Context ctx, boolean forceEarpiece) {
        if (ctx == null) return;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_VOICE_AUDIO_ROUTE_LOCK)) return;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            if (forceEarpiece) {
                am.setMode(AudioManager.MODE_IN_COMMUNICATION);
                am.setSpeakerphoneOn(false);
            } else {
                am.setMode(AudioManager.MODE_NORMAL);
                am.setSpeakerphoneOn(true);
            }
        } catch (Throwable ignored) {}
    }

    // ── 7. Sender-Folder Media Organizer ────────────────────────────────────

    public static String sanitizeSenderFolderName(String rawSender) {
        if (rawSender == null || rawSender.trim().isEmpty()) return "General";
        String clean = rawSender.trim().replaceAll("[^a-zA-Z0-9\\u00C0-\\u1EF9 _.-]", "_");
        if (clean.length() > 40) clean = clean.substring(0, 40).trim();
        return clean.isEmpty() ? "General" : clean;
    }

    public static File resolveSenderDownloadDir(String rawSender) {
        File base = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "Zaxor/Messenger");
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_SENDER_FOLDER_ORGANIZER)) {
            return base;
        }
        return new File(base, sanitizeSenderFolderName(rawSender));
    }

    // ── 8. Multi-Photo to PDF Bundler (Native Android PdfDocument) ──────────

    public static File bundleImagesToPdf(List<File> imageFiles, File outPdf) {
        if (imageFiles == null || imageFiles.isEmpty() || outPdf == null) return null;
        PdfDocument pdf = new PdfDocument();
        try {
            int pageNum = 1;
            for (File img : imageFiles) {
                if (img == null || !img.isFile()) continue;
                Bitmap bmp = BitmapFactory.decodeFile(img.getAbsolutePath());
                if (bmp == null) continue;
                PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(
                        Math.max(1, bmp.getWidth()), Math.max(1, bmp.getHeight()), pageNum++).create();
                PdfDocument.Page page = pdf.startPage(info);
                Canvas canvas = page.getCanvas();
                canvas.drawBitmap(bmp, 0f, 0f, new Paint(Paint.FILTER_BITMAP_FLAG));
                pdf.finishPage(page);
                bmp.recycle();
            }
            if (pageNum == 1) return null;
            File parent = outPdf.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            try (FileOutputStream fos = new FileOutputStream(outPdf)) {
                pdf.writeTo(fos);
            }
            return outPdf;
        } catch (Throwable t) {
            MessengerLogger.w("bundleImagesToPdf failed: " + t.getMessage());
            return null;
        } finally {
            pdf.close();
        }
    }

    // ── 9. Auto Media Cache Hygiene (Safe, Zero Login Data Touched) ─────────

    public static long pruneStaleMediaCache(Context ctx) {
        if (ctx == null) return 0L;
        long reclaimed = 0L;
        long cutoff = System.currentTimeMillis() - CACHE_MAX_AGE_MS;
        File cacheDir = ctx.getCacheDir();
        if (cacheDir != null && cacheDir.isDirectory()) {
            reclaimed += deleteStaleFilesRecursive(cacheDir, cutoff, 0);
        }
        return reclaimed;
    }

    private static long deleteStaleFilesRecursive(File dir, long cutoff, int depth) {
        if (dir == null || depth > 5) return 0L;
        File[] children = dir.listFiles();
        if (children == null) return 0L;
        long bytes = 0L;
        for (File f : children) {
            String n = f.getName().toLowerCase(Locale.US);
            if (n.contains("auth") || n.contains("session") || n.contains("prefs")) continue;
            if (f.isDirectory()) {
                bytes += deleteStaleFilesRecursive(f, cutoff, depth + 1);
            } else if (f.isFile() && f.lastModified() > 0 && f.lastModified() < cutoff) {
                long len = f.length();
                if (f.delete()) bytes += len;
            }
        }
        return bytes;
    }

    // ── 10. Unread Mentions & Links Digest + Smart Text Formatter ───────────

    public static List<String> buildImportantDigest(List<String> messages, String myName) {
        List<String> out = new ArrayList<>();
        if (messages == null) return out;
        String tagHint = (myName != null && !myName.trim().isEmpty()) ? ("@" + myName.trim().toLowerCase(Locale.US)) : "@";
        for (String m : messages) {
            if (m == null || m.trim().isEmpty()) continue;
            String low = m.toLowerCase(Locale.US);
            if (low.contains(tagHint) || URL_PATTERN.matcher(m).find() || MONEY_PATTERN.matcher(m).find()) {
                out.add(m.trim());
            }
        }
        return out;
    }

    public static String formatAsQuotedBullets(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "";
        String[] lines = raw.trim().split("\\r?\\n");
        StringBuilder sb = new StringBuilder();
        int idx = 1;
        for (String l : lines) {
            String t = l.trim();
            if (t.isEmpty()) continue;
            if (sb.length() > 0) sb.append('\n');
            sb.append(idx++).append(". ").append(t);
        }
        return sb.toString();
    }

    public static List<String> splitLongMessage(String raw, int maxChunkChars) {
        List<String> chunks = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return chunks;
        int cap = Math.max(200, maxChunkChars);
        int start = 0;
        while (start < raw.length()) {
            int end = Math.min(raw.length(), start + cap);
            chunks.add(raw.substring(start, end));
            start = end;
        }
        return chunks;
    }

    // ── 11. Local Call Duration Ledger ──────────────────────────────────────

    public static void recordCallLedgerEntry(String peerName, long durationSec, boolean missed) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_CALL_DURATION_LEDGER)) return;
        String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
        String status = missed ? "MISSED" : (durationSec + "s");
        String line = ts + " | " + (peerName != null ? peerName : "Contact") + " | " + status;
        String prev = MessengerSettings.getString("msg_x0r_call_ledger_log", "");
        String next = (prev == null || prev.isEmpty()) ? line : (line + "\n" + prev);
        if (next.length() > 16000) next = next.substring(0, 16000);
        MessengerSettings.putString("msg_x0r_call_ledger_log", next);
    }

    // ── 12. Hands-Free Drive TTS Reader & Voice Transcriber Launchers ───────

    public static void speakHandsFreeMessage(final Context ctx, final String text) {
        if (ctx == null || text == null || text.trim().isEmpty()) return;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_DRIVE_TTS_READER)) return;
        try {
            if (activeTts == null) {
                activeTts = new TextToSpeech(ctx.getApplicationContext(), status -> {
                    if (status == TextToSpeech.SUCCESS && activeTts != null) {
                        activeTts.setLanguage(MessengerI18n.isVietnamese() ? new Locale("vi", "VN") : Locale.US);
                        activeTts.speak(text, TextToSpeech.QUEUE_ADD, null, "x0r_tts_" + System.currentTimeMillis());
                    }
                });
            } else {
                activeTts.speak(text, TextToSpeech.QUEUE_ADD, null, "x0r_tts_" + System.currentTimeMillis());
            }
        } catch (Throwable ignored) {}
    }

    public static void launchVoiceTranscriber(Activity act) {
        if (act == null || act.isFinishing()) return;
        try {
            Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, MessengerI18n.isVietnamese() ? "vi-VN" : "en-US");
            i.putExtra(RecognizerIntent.EXTRA_PROMPT, MessengerI18n.t(
                    "Đọc hoặc phát tin nhắn thoại để chuyển sang chữ",
                    "Speak or play voice note to transcribe"));
            act.startActivity(i);
        } catch (Throwable t) {
            Toast.makeText(act, MessengerI18n.t(
                    "Thiết bị chưa cài dịch vụ nhận diện giọng nói.",
                    "No speech recognition service installed on device."), Toast.LENGTH_SHORT).show();
        }
    }

    // ── 13. Custom Location Pin Share Sheet ─────────────────────────────────

    public static void showCustomLocationPinSheet(final Activity act) {
        if (act == null || act.isFinishing()) return;
        LinearLayout content = new LinearLayout(act);
        content.setOrientation(LinearLayout.VERTICAL);

        final EditText coordInput = new EditText(act);
        coordInput.setHint("10.7769, 106.7009");
        coordInput.setTextColor(0xFFF8FAFC);
        coordInput.setHintTextColor(0xFF94A3B8);
        coordInput.setSingleLine(true);
        content.addView(coordInput);

        int accent = MessengerWave13Helpers.getCustomAccentColorInt();
        TextView copyBtn = new TextView(act);
        copyBtn.setText(MessengerI18n.t("📍 Sao chép liên kết bản đồ", "📍 Copy map pin link"));
        copyBtn.setTextColor(Color.WHITE);
        copyBtn.setTypeface(Typeface.DEFAULT_BOLD);
        copyBtn.setGravity(Gravity.CENTER);
        int pad = Math.round(12 * act.getResources().getDisplayMetrics().density);
        copyBtn.setPadding(pad, pad, pad, pad);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor((accent & 0x00FFFFFF) | 0xCC000000);
        bg.setCornerRadius(pad);
        copyBtn.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = pad;
        content.addView(copyBtn, lp);

        final Dialog dlg = MessengerWave13Helpers.showGlassSheetPublic(act,
                MessengerI18n.t("📍 Chia sẻ ghim tọa độ tùy chọn", "📍 Custom Location Pin Share"),
                MessengerI18n.t("Tạo link Google Maps chuẩn xác mà không lộ vị trí nhà riêng",
                        "Generates an exact Google Maps link without exposing your home GPS"),
                accent, content);
        copyBtn.setOnClickListener(v -> {
            String raw = coordInput.getText().toString().trim().replace(" ", "");
            if (raw.isEmpty()) raw = "10.7769,106.7009";
            String link = "https://maps.google.com/?q=" + raw;
            ClipboardManager cm = (ClipboardManager) act.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Location Pin", link));
            Toast.makeText(act, MessengerI18n.t("✅ Đã chép link tọa độ: " + link, "✅ Copied pin link: " + link),
                    Toast.LENGTH_SHORT).show();
            if (dlg != null) dlg.dismiss();
        });
    }

    public static boolean isScrollAnchorLockActive() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_SCROLL_ANCHOR_LOCK);
    }

    public static boolean isStickerFloodCollapserActive() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_STICKER_FLOOD_COLLAPSER);
    }
}
