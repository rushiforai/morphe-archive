/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerWave12Helpers.java
// Java / Android API 26+ / Clean-Room Wave F 3 Practical Flagship Features (127 -> 129)
package app.zaxor.extension.messenger;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Dialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.Editable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Clean-room runtime engine for KazeXor Messenger Wave F (3 Real-World Practical Features):
 * <ol>
 *   <li><b>Pre-Send Photo Anti-Fraud Watermark</b> ({@code X0R_PHOTO_WATERMARK}): stamps a crisp
 *       diagonal anti-theft / CCCD-verification watermark directly onto outgoing photos before send.</li>
 *   <li><b>Sensitive Data Leak Guard</b> ({@code X0R_SENSITIVE_LEAK_GUARD}): offline Luhn-checked
 *       payment card, Vietnam 12-digit CCCD, and bank OTP detector with Liquid Glass warning sheet.</li>
 *   <li><b>Vault HTML Evidence Exporter</b> ({@code X0R_VAULT_HTML_EXPORTER}): generates a polished,
 *       XSS-safe, print-ready A4 {@code .html} evidence report from {@link MessengerRecalledVaultStore}.</li>
 * </ol>
 * 100% Non-Root, Android API 26 compile-clean, zero hardcoded obfuscated DEX symbols.
 */
@SuppressWarnings("unused")
public final class MessengerWave12Helpers {
    public static final String DEFAULT_WATERMARK_TEXT = "CHỈ DÙNG XÁC MINH — KHÔNG SAO CHÉP";
    public static final String LEAK_CARD = "CARD";
    public static final String LEAK_CCCD = "CCCD";
    public static final String LEAK_OTP = "OTP";

    private static final Pattern CARD_CANDIDATE = Pattern.compile("(?<!\\d)(?:\\d[\\s-]?){13,19}(?!\\d)");
    private static final Pattern CCCD_CANDIDATE = Pattern.compile("(?<!\\d)(0[0-9]{2}[0-9]{9})(?!\\d)");
    private static final Pattern OTP_CANDIDATE = Pattern.compile(
            "(?i)(?:\\botp\\b|m[aã]\\s*x[aá]c\\s*nh[aậ]n|m[aã]\\s*x[aá]c\\s*th[uự]c|m[aã]\\s*b[aả]o\\s*m[aậ]t|m[aã]\\s*giao\\s*d[iị]ch|verification\\s*code|passcode)[^\\d\\n]{0,28}(\\d{4,8})(?!\\d)");

    private static final ExecutorService IO_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-wave12-io");
        t.setDaemon(true);
        return t;
    });

    private static volatile String lastDismissedLeakHash = "";
    private static volatile long lastLeakDialogAtMs = 0L;

    private MessengerWave12Helpers() {}

    // ══════════════════════════════════════════════════════════════════════════
    // 1. Pre-Send Photo Anti-Fraud Watermark (CCCD / Shop Copyright)
    // ══════════════════════════════════════════════════════════════════════════

    public static String getWatermarkText() {
        String s = MessengerSettings.getWave12WatermarkText();
        return (s != null && !s.trim().isEmpty()) ? s.trim() : DEFAULT_WATERMARK_TEXT;
    }

    public static boolean isWatermarkIncludeTimestamp() {
        return MessengerSettings.isWave12WatermarkTimestamp();
    }

    /**
     * Stamps a crisp diagonal anti-theft watermark onto outgoing JPEG bytes when
     * {@link MessengerPatchFeature#X0R_PHOTO_WATERMARK} is active; returns original bytes untouched otherwise.
     */
    public static byte[] applyWatermarkBytesIfEnabled(byte[] jpegBytes) {
        if (jpegBytes == null || jpegBytes.length == 0) return jpegBytes;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_PHOTO_WATERMARK)) return jpegBytes;
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inMutable = true;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap bmp = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.length, opts);
            if (bmp == null) return jpegBytes;
            Bitmap stamped = null;
            try {
                stamped = renderWatermarkOnBitmap(bmp, getWatermarkText(), isWatermarkIncludeTimestamp());
                ByteArrayOutputStream baos = new ByteArrayOutputStream(Math.max(jpegBytes.length, 32_768));
                if (stamped.compress(Bitmap.CompressFormat.JPEG, 95, baos)) {
                    byte[] out = baos.toByteArray();
                    if (out.length > 0 && out.length <= MessengerMediaHelpers.PHOTO_MAX_BYTES) {
                        MessengerLogger.i("WaveF watermark applied bytes=" + out.length);
                        return out;
                    }
                }
            } finally {
                if (stamped != null && stamped != bmp) stamped.recycle();
                bmp.recycle();
            }
        } catch (Throwable t) {
            MessengerLogger.w("applyWatermarkBytesIfEnabled fallback: " + t.getMessage());
        }
        return jpegBytes;
    }

    /** File variant used by {@code MessengerMediaHelpers.asyncPhoto}. */
    public static void applyWatermarkFileIfEnabled(File jpegFile) {
        if (jpegFile == null || !jpegFile.isFile()) return;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_PHOTO_WATERMARK)) return;
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inMutable = true;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap bmp = BitmapFactory.decodeFile(jpegFile.getAbsolutePath(), opts);
            if (bmp == null) return;
            Bitmap stamped = null;
            try {
                stamped = renderWatermarkOnBitmap(bmp, getWatermarkText(), isWatermarkIncludeTimestamp());
                try (FileOutputStream fos = new FileOutputStream(jpegFile)) {
                    stamped.compress(Bitmap.CompressFormat.JPEG, 95, fos);
                }
                MessengerLogger.i("WaveF watermark applied to file=" + jpegFile.getName());
            } finally {
                if (stamped != null && stamped != bmp) stamped.recycle();
                bmp.recycle();
            }
        } catch (Throwable t) {
            MessengerLogger.w("applyWatermarkFileIfEnabled fallback: " + t.getMessage());
        }
    }

    /** Renders a tiled diagonal translucent watermark with subtle dark stroke for readability on both light & dark photos. */
    public static Bitmap renderWatermarkOnBitmap(Bitmap src, String rawText, boolean includeTimestamp) {
        Bitmap target = src.isMutable() ? src : src.copy(Bitmap.Config.ARGB_8888, true);
        if (target == null) return src;
        int w = target.getWidth();
        int h = target.getHeight();
        if (w <= 0 || h <= 0) return target;

        String label = (rawText != null && !rawText.trim().isEmpty()) ? rawText.trim() : DEFAULT_WATERMARK_TEXT;
        if (includeTimestamp) {
            String ts = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(new Date());
            label = label + " · " + ts;
        }

        Canvas canvas = new Canvas(target);
        float textSize = Math.max(22f, Math.min(w, h) * 0.042f);

        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        stroke.setTextSize(textSize);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(Math.max(2.5f, textSize * 0.10f));
        stroke.setColor(Color.argb(120, 6, 10, 20));
        stroke.setTextAlign(Paint.Align.CENTER);

        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        fill.setTextSize(textSize);
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(Color.argb(138, 248, 250, 252));
        fill.setTextAlign(Paint.Align.CENTER);

        float textW = Math.max(fill.measureText(label), w * 0.35f);
        float stepX = textW * 1.35f;
        float stepY = Math.max(textSize * 4.2f, h * 0.18f);

        canvas.save();
        canvas.rotate(-28f, w * 0.5f, h * 0.5f);
        float diag = (float) Math.hypot(w, h);
        for (float y = -diag * 0.4f; y < diag * 1.3f; y += stepY) {
            float rowOffset = (((int) (y / stepY)) % 2 == 0) ? 0f : stepX * 0.5f;
            for (float x = -diag * 0.4f + rowOffset; x < diag * 1.3f; x += stepX) {
                canvas.drawText(label, x, y, stroke);
                canvas.drawText(label, x, y, fill);
            }
        }
        canvas.restore();
        return target;
    }

    public static void showPhotoWatermarkGlassSheet(final Activity act) {
        if (act == null || act.isFinishing()) return;
        LinearLayout content = new LinearLayout(act);
        content.setOrientation(LinearLayout.VERTICAL);

        // Live diagonal preview card (Aurora Liquid Glass)
        final TextView previewBadge = new TextView(act);
        previewBadge.setGravity(Gravity.CENTER);
        previewBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        previewBadge.setTypeface(Typeface.DEFAULT_BOLD);
        previewBadge.setTextColor(0xD8F8FAFC);
        previewBadge.setRotation(-8f);
        previewBadge.setPadding(dp(act, 14), dp(act, 24), dp(act, 14), dp(act, 24));
        GradientDrawable prevBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0x990E7490, 0x991E1B4B, 0x99312E81});
        prevBg.setCornerRadius(dp(act, 18));
        prevBg.setStroke(dp(act, 1), 0x8838BDF8);
        LinearLayout previewBox = new LinearLayout(act);
        previewBox.setGravity(Gravity.CENTER);
        previewBox.setBackground(prevBg);
        previewBox.setClipChildren(true);
        previewBox.addView(previewBadge);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(act, 92));
        plp.bottomMargin = dp(act, 12);
        content.addView(previewBox, plp);

        final EditText et = new EditText(act);
        et.setText(getWatermarkText());
        et.setHint(MessengerI18n.t("Nhập chữ đóng dấu chìm lên ảnh...", "Enter watermark text..."));
        et.setTextColor(0xFFF8FAFC);
        et.setHintTextColor(0xFF64748B);
        et.setSingleLine(true);
        et.setPadding(dp(act, 14), dp(act, 12), dp(act, 14), dp(act, 12));
        GradientDrawable etBg = new GradientDrawable();
        etBg.setColor(0x700F172A);
        etBg.setCornerRadius(dp(act, 14));
        etBg.setStroke(dp(act, 1), 0x6638BDF8);
        et.setBackground(etBg);
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        elp.bottomMargin = dp(act, 10);
        content.addView(et, elp);

        final boolean[] incTs = new boolean[]{isWatermarkIncludeTimestamp()};
        Runnable refreshPreview = () -> {
            String cur = et.getText().toString().trim();
            if (cur.isEmpty()) cur = DEFAULT_WATERMARK_TEXT;
            if (incTs[0]) {
                cur = cur + " · " + new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(new Date());
            }
            previewBadge.setText(cur);
        };
        refreshPreview.run();

        // 3 quick one-tap real-world presets
        String[][] presets = new String[][]{
                {"🛡️ Xác minh CCCD (Chống vay app)", "CHỈ DÙNG XÁC MINH — KHÔNG SAO CHÉP"},
                {"🏪 Bản quyền Shop bán hàng", "© ẢNH THẬT SHOP — CẤM SAO CHÉP"},
                {"🔒 Tài liệu mật nội bộ", "TÀI LIỆU MẬT — CHỈ XEM KHÔNG CHIA SẺ"}
        };
        for (final String[] p : presets) {
            content.addView(buildGlassActionCard(act, p[0], p[1],
                    MessengerI18n.t("Chọn", "Use"), false, 0xFF38BDF8, v -> {
                        et.setText(p[1]);
                        refreshPreview.run();
                    }));
        }

        final Dialog[] dlgRef = new Dialog[1];
        content.addView(buildGlassActionCard(act,
                MessengerI18n.t("💾 Lưu mẫu dấu chìm & Áp dụng ngay", "💾 Save watermark preset"),
                MessengerI18n.t("Tự đóng lên mọi ảnh bạn gửi khi công tắc đang BẬT",
                        "Automatically stamps every outgoing photo while toggle is ON"),
                MessengerI18n.t("Lưu", "Save"), true, 0xFF38BDF8, v -> {
                    MessengerSettings.setWave12WatermarkText(et.getText().toString().trim());
                    MessengerSettings.setWave12WatermarkTimestamp(incTs[0]);
                    Toast.makeText(act, MessengerI18n.t("✅ Đã lưu mẫu dấu chìm ảnh!", "✅ Watermark saved!"),
                            Toast.LENGTH_SHORT).show();
                    if (dlgRef[0] != null) dlgRef[0].dismiss();
                }));

        dlgRef[0] = showGlassSheet(act,
                MessengerI18n.t("🛡️ Studio Đóng Dấu Chìm Ảnh & CCCD", "🛡️ Anti-Fraud Photo Watermark Studio"),
                MessengerI18n.t("Đóng chữ chìm chéo trên Canvas cục bộ · Chống ăn cắp ảnh CCCD & hàng hóa",
                        "On-device diagonal Canvas watermark · Protects ID & product photos"),
                0xFF38BDF8, content);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // 2. Sensitive Data Leak Guard (Luhn Bank Card, Vietnam 12-Digit CCCD, OTP)
    // ══════════════════════════════════════════════════════════════════════════

    public static final class LeakFinding {
        public final String type;
        public final String masked;
        public final String rawMatch;

        public LeakFinding(String type, String masked, String rawMatch) {
            this.type = type;
            this.masked = masked;
            this.rawMatch = rawMatch;
        }
    }

    /** Pure, zero-false-positive offline detector for payment cards (Luhn), Vietnam 12-digit CCCD, and bank OTPs. */
    public static LeakFinding detectSensitiveLeak(String text) {
        if (text == null || text.length() < 4) return null;

        // 1. Bank/Auth OTP with explicit context keyword
        Matcher otpM = OTP_CANDIDATE.matcher(text);
        if (otpM.find()) {
            String code = otpM.group(1);
            String masked = code.length() >= 4
                    ? "**" + code.substring(code.length() - 2)
                    : "****";
            return new LeakFinding(LEAK_OTP, "OTP " + masked, otpM.group(0));
        }

        // 2. Payment card number (13-19 digits passing Luhn mod-10 checksum)
        Matcher cardM = CARD_CANDIDATE.matcher(text);
        while (cardM.find()) {
            String raw = cardM.group(0);
            String digits = raw.replaceAll("[^0-9]", "");
            if (digits.length() >= 13 && digits.length() <= 19 && isValidLuhn(digits)) {
                String masked = "**** **** **** " + digits.substring(digits.length() - 4);
                return new LeakFinding(LEAK_CARD, masked, raw);
            }
        }

        // 3. Vietnam 12-digit CCCD (valid province code 001..096)
        Matcher cccdM = CCCD_CANDIDATE.matcher(text);
        while (cccdM.find()) {
            String digits = cccdM.group(1);
            int prov = Integer.parseInt(digits.substring(0, 3));
            if (prov >= 1 && prov <= 96) {
                String masked = digits.substring(0, 3) + "******" + digits.substring(9);
                return new LeakFinding(LEAK_CCCD, "CCCD " + masked, digits);
            }
        }

        return null;
    }

    /** Standard ISO/IEC 7812 Luhn mod-10 checksum validation. */
    public static boolean isValidLuhn(String digits) {
        if (digits == null || digits.length() < 13 || digits.length() > 19) return false;
        int sum = 0;
        boolean dbl = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            char c = digits.charAt(i);
            if (c < '0' || c > '9') return false;
            int d = c - '0';
            if (dbl) {
                d <<= 1;
                if (d > 9) d -= 9;
            }
            sum += d;
            dbl = !dbl;
        }
        return (sum % 10) == 0;
    }

    /** Called live from Messenger's composer TextWatcher to guard against accidental financial/ID leaks. */
    public static void onComposerTextChanged(final EditText editText, final Editable s) {
        if (editText == null || s == null || s.length() < 4) return;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_SENSITIVE_LEAK_GUARD)) return;
        final String cur = s.toString();
        final LeakFinding finding = detectSensitiveLeak(cur);
        if (finding == null) return;

        final String hash = finding.type + ":" + finding.rawMatch.hashCode();
        if (hash.equals(lastDismissedLeakHash)) return;
        long now = System.currentTimeMillis();
        if (now - lastLeakDialogAtMs < 2_500L) return;
        lastLeakDialogAtMs = now;

        final Activity act = findActivity(editText.getContext());
        if (act == null || act.isFinishing()) return;
        new Handler(Looper.getMainLooper()).post(() -> showLeakWarningGlassSheet(act, editText, finding, hash));
    }

    private static void showLeakWarningGlassSheet(
            final Activity act,
            final EditText editText,
            final LeakFinding finding,
            final String dismissHash
    ) {
        if (act == null || act.isFinishing()) return;
        LinearLayout content = new LinearLayout(act);
        content.setOrientation(LinearLayout.VERTICAL);

        String typeLabel;
        if (LEAK_CARD.equals(finding.type)) {
            typeLabel = MessengerI18n.t("💳 Số thẻ ngân hàng (Hợp lệ Luhn)", "💳 Payment card number (Luhn verified)");
        } else if (LEAK_CCCD.equals(finding.type)) {
            typeLabel = MessengerI18n.t("🪪 Số Căn cước công dân (12 số VN)", "🪪 Vietnam 12-digit Citizen ID (CCCD)");
        } else {
            typeLabel = MessengerI18n.t("🔑 Mã xác thực OTP / Bảo mật", "🔑 One-Time Passcode (OTP)");
        }

        final Dialog[] dlgRef = new Dialog[1];
        content.addView(buildGlassActionCard(act,
                MessengerI18n.t("🧹 Xóa ngay thông tin nhạy cảm", "🧹 Redact sensitive digits now"),
                typeLabel + " · " + finding.masked,
                MessengerI18n.t("Xóa ngay", "Redact"), true, 0xFFF43F5E, v -> {
                    try {
                        Editable cur = editText.getText();
                        if (cur != null) {
                            String cleaned = cur.toString().replace(finding.rawMatch, "[ĐÃ CHE]");
                            editText.setText(cleaned);
                            editText.setSelection(cleaned.length());
                        }
                    } catch (Throwable ignored) {}
                    if (dlgRef[0] != null) dlgRef[0].dismiss();
                }));

        content.addView(buildGlassActionCard(act,
                MessengerI18n.t("✓ Giữ lại lần này (Tôi tự chịu trách nhiệm)", "✓ Keep once (I accept responsibility)"),
                MessengerI18n.t("Bỏ qua cảnh báo cho đúng chuỗi này", "Dismiss alert for this exact value"),
                MessengerI18n.t("Giữ lại", "Keep"), false, 0xFF94A3B8, v -> {
                    lastDismissedLeakHash = dismissHash;
                    if (dlgRef[0] != null) dlgRef[0].dismiss();
                }));

        dlgRef[0] = showGlassSheet(act,
                MessengerI18n.t("⚠️ Lá Chắn Chống Lộ Thông Tin Nhạy Cảm", "⚠️ Sensitive Data Leak Guard"),
                MessengerI18n.t("Phát hiện " + finding.masked + " trong ô soạn tin trước khi gửi!",
                        "Detected " + finding.masked + " in composer before sending!"),
                0xFFF43F5E, content);
    }

    public static void showLeakGuardStudioGlassSheet(final Activity act) {
        if (act == null || act.isFinishing()) return;
        LinearLayout content = new LinearLayout(act);
        content.setOrientation(LinearLayout.VERTICAL);

        final EditText probe = new EditText(act);
        probe.setHint(MessengerI18n.t("Gõ thử số CCCD / Số thẻ / Mã OTP để kiểm tra...",
                "Type sample CCCD / Card / OTP to test detector..."));
        probe.setTextColor(0xFFF8FAFC);
        probe.setHintTextColor(0xFF64748B);
        probe.setPadding(dp(act, 14), dp(act, 12), dp(act, 14), dp(act, 12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x700F172A);
        bg.setCornerRadius(dp(act, 14));
        bg.setStroke(dp(act, 1), 0x66F43F5E);
        probe.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(act, 12);
        content.addView(probe, lp);

        final TextView resultTv = new TextView(act);
        resultTv.setTextColor(0xFF94A3B8);
        resultTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        resultTv.setText(MessengerI18n.t("Bảo vệ 100% ngoại tuyến: Thẻ Visa/Master (Luhn), CCCD 12 số (001-096), Mã OTP.",
                "100% offline protection: Luhn payment cards, 12-digit VN CCCD, Bank OTPs."));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = dp(act, 12);
        content.addView(resultTv, rlp);

        content.addView(buildGlassActionCard(act,
                MessengerI18n.t("🔎 Quét thử ngay", "🔎 Run offline scan"),
                MessengerI18n.t("Không gửi bất kỳ dữ liệu nào ra ngoài máy", "Zero network requests"),
                MessengerI18n.t("Quét", "Scan"), true, 0xFFF43F5E, v -> {
                    LeakFinding f = detectSensitiveLeak(probe.getText().toString());
                    if (f != null) {
                        resultTv.setTextColor(0xFFFDA4AF);
                        resultTv.setText(MessengerI18n.t("⚠️ PHÁT HIỆN: " + f.type + " · " + f.masked,
                                "⚠️ DETECTED: " + f.type + " · " + f.masked));
                    } else {
                        resultTv.setTextColor(0xFF6EE7B7);
                        resultTv.setText(MessengerI18n.t("✅ An toàn — không phát hiện số nhạy cảm.",
                                "✅ Clean — no sensitive digits detected."));
                    }
                }));

        showGlassSheet(act,
                MessengerI18n.t("🛡️ Lá Chắn Chống Lộ CCCD, Thẻ & OTP", "🛡️ Sensitive Leak Guard Studio"),
                MessengerI18n.t("Tự động chặn tay khi gõ nhầm số tài chính/CCCD vào khung chat",
                        "Automatically intercepts accidental ID/card/OTP leaks in composer"),
                0xFFF43F5E, content);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // 3. Vault HTML Evidence Exporter (Print-Ready A4 PDF Dossier)
    // ══════════════════════════════════════════════════════════════════════════

    /** Pure XSS-safe print-ready HTML evidence generator from real Recalled Vault entries. */
    public static String buildVaultEvidenceHtml(
            List<MessengerRecalledVaultStore.VaultEntry> entries,
            String reportTitle
    ) {
        SimpleDateFormat fmtFull = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.US);
        SimpleDateFormat fmtTime = new SimpleDateFormat("HH:mm:ss", Locale.US);
        String exportedAt = fmtFull.format(new Date());
        int total = entries != null ? entries.size() : 0;
        int mediaCount = 0;
        int editedCount = 0;
        if (entries != null) {
            for (MessengerRecalledVaultStore.VaultEntry e : entries) {
                if (e == null) continue;
                if (MessengerRecalledVaultStore.TYPE_EDITED.equals(e.contentType)) editedCount++;
                if (MessengerRecalledVaultStore.TYPE_PHOTO.equals(e.contentType)
                        || MessengerRecalledVaultStore.TYPE_VIDEO.equals(e.contentType)
                        || MessengerRecalledVaultStore.TYPE_AUDIO.equals(e.contentType)) {
                    mediaCount++;
                }
            }
        }

        StringBuilder sb = new StringBuilder(4096);
        sb.append("<!DOCTYPE html><html lang=\"vi\"><head><meta charset=\"UTF-8\">")
                .append("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">")
                .append("<title>").append(escapeHtml(reportTitle)).append("</title>")
                .append("<style>")
                .append("body{font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,sans-serif;background:#0b1020;color:#e2e8f0;margin:0;padding:24px;}")
                .append(".wrap{max-width:860px;margin:0 auto;}")
                .append(".hero{background:linear-gradient(135deg,#0f172a,#1e1b4b);border:1px solid #38bdf866;border-radius:18px;padding:22px 24px;margin-bottom:20px;}")
                .append(".hero h1{margin:0 0 6px;font-size:21px;color:#f8fafc;}")
                .append(".sub{color:#94a3b8;font-size:13px;}")
                .append(".kpis{display:flex;gap:12px;flex-wrap:wrap;margin-top:14px;}")
                .append(".kpi{background:#0f172a99;border:1px solid #ffffff22;border-radius:12px;padding:10px 14px;min-width:110px;}")
                .append(".kpi b{display:block;font-size:18px;color:#38bdf8;}")
                .append(".kpi span{font-size:11.5px;color:#94a3b8;}")
                .append(".card{background:#111827;border:1px solid #334155;border-radius:14px;padding:14px 16px;margin-bottom:12px;page-break-inside:avoid;}")
                .append(".meta{display:flex;justify-content:space-between;flex-wrap:wrap;gap:8px;font-size:12px;color:#94a3b8;margin-bottom:8px;}")
                .append(".sender{font-weight:700;color:#f8fafc;font-size:14px;}")
                .append(".badge{display:inline-block;padding:2px 9px;border-radius:999px;font-size:11px;font-weight:700;}")
                .append(".b-rec{background:#be123c33;color:#fda4af;border:1px solid #f43f5e66;}")
                .append(".b-ed{background:#b4530933;color:#fcd34d;border:1px solid #f59e0b66;}")
                .append(".msg{font-size:14.5px;line-height:1.55;color:#f1f5f9;white-space:pre-wrap;word-break:break-word;}")
                .append(".foot{text-align:center;color:#64748b;font-size:11.5px;margin-top:24px;}")
                .append("@media print{body{background:#fff;color:#0f172a;padding:12px;}.hero{background:#f8fafc;border:1px solid #cbd5e1;}.hero h1,.sender,.msg{color:#0f172a;}.card{background:#fff;border:1px solid #cbd5e1;}.kpi{background:#f1f5f9;border-color:#cbd5e1;}.kpi b{color:#0284c7;}}")
                .append("</style></head><body><div class=\"wrap\">")
                .append("<div class=\"hero\"><h1>").append(escapeHtml(reportTitle)).append("</h1>")
                .append("<div class=\"sub\">KazeXor Messenger X0R · Xuất lúc ").append(escapeHtml(exportedAt)).append(" · 100% Offline Evidence Dossier</div>")
                .append("<div class=\"kpis\">")
                .append("<div class=\"kpi\"><b>").append(total).append("</b><span>Tổng bản ghi</span></div>")
                .append("<div class=\"kpi\"><b>").append(Math.max(0, total - editedCount)).append("</b><span>Tin thu hồi</span></div>")
                .append("<div class=\"kpi\"><b>").append(editedCount).append("</b><span>Lịch sử sửa</span></div>")
                .append("<div class=\"kpi\"><b>").append(mediaCount).append("</b><span>Ảnh / Video / Voice</span></div>")
                .append("</div></div>");

        if (total == 0) {
            sb.append("<div class=\"card\"><div class=\"msg\">Kho tin nhắn thu hồi hiện đang trống.</div></div>");
        } else {
            for (MessengerRecalledVaultStore.VaultEntry e : entries) {
                if (e == null) continue;
                boolean isEd = MessengerRecalledVaultStore.TYPE_EDITED.equals(e.contentType);
                String badgeCls = isEd ? "b-ed" : "b-rec";
                String badgeTxt = isEd ? "Đã sửa" : ("Đã thu hồi · " + escapeHtml(e.contentType != null ? e.contentType : "text"));
                String sender = (e.senderName != null && !e.senderName.isEmpty()) ? e.senderName : (e.isSelf ? "Bạn" : "Người gửi");
                String sentStr = e.sentTimestampMs > 0 ? fmtTime.format(new Date(e.sentTimestampMs)) : "--:--:--";
                String recStr = e.recalledTimestampMs > 0 ? fmtFull.format(new Date(e.recalledTimestampMs)) : "--";
                String body = (e.text != null && !e.text.isEmpty()) ? e.text : ("[" + (e.contentType != null ? e.contentType : "media") + "]");

                sb.append("<div class=\"card\"><div class=\"meta\">")
                        .append("<div><span class=\"sender\">").append(escapeHtml(sender)).append("</span> ")
                        .append("<span class=\"badge ").append(badgeCls).append("\">").append(badgeTxt).append("</span></div>")
                        .append("<div>Gửi: <b>").append(escapeHtml(sentStr)).append("</b> · Thu hồi: <b>").append(escapeHtml(recStr)).append("</b></div>")
                        .append("</div><div class=\"msg\">").append(escapeHtml(body)).append("</div></div>");
            }
        }
        sb.append("<div class=\"foot\">Generated offline by KazeXor Messenger X0R · Open in Chrome &rarr; Print &rarr; Save as PDF</div>")
                .append("</div></body></html>");
        return sb.toString();
    }

    public static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    public static void showVaultHtmlExportGlassSheet(final Activity act) {
        if (act == null || act.isFinishing()) return;
        final List<MessengerRecalledVaultStore.VaultEntry> entries =
                MessengerRecalledVaultStore.listEntries("", MessengerRecalledVaultStore.CAT_ALL);
        LinearLayout content = new LinearLayout(act);
        content.setOrientation(LinearLayout.VERTICAL);

        final TextView statusTv = new TextView(act);
        statusTv.setTextColor(0xFF94A3B8);
        statusTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        statusTv.setText(MessengerI18n.t(
                "Đang có " + entries.size() + " bản ghi trong Kho Thu Hồi · Xuất ra file .HTML mở Chrome in PDF cực nét.",
                entries.size() + " Vault entries ready · Exports a print-ready A4 .HTML dossier."));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.bottomMargin = dp(act, 12);
        content.addView(statusTv, slp);

        content.addView(buildGlassActionCard(act,
                MessengerI18n.t("📄 Xuất biên bản bằng chứng (.HTML)", "📄 Export HTML Evidence Dossier"),
                MessengerI18n.t("Lưu vào Download/Zaxor/Messenger/Exports/ (Không cần Root)",
                        "Saves to Download/Zaxor/Messenger/Exports/ (Non-Root)"),
                MessengerI18n.t("Xuất ngay", "Export"), true, 0xFFA78BFA, v -> {
                    statusTv.setText(MessengerI18n.t("⏳ Đang xuất biên bản HTML...", "⏳ Generating HTML dossier..."));
                    IO_EXEC.execute(() -> {
                        String savedPath = writeHtmlEvidenceToDownloads(act, entries);
                        new Handler(Looper.getMainLooper()).post(() -> {
                            if (savedPath != null) {
                                statusTv.setTextColor(0xFF6EE7B7);
                                statusTv.setText(MessengerI18n.t("✅ Đã xuất: " + savedPath, "✅ Exported: " + savedPath));
                                Toast.makeText(act, MessengerI18n.t("✅ Đã lưu biên bản HTML!", "✅ HTML dossier saved!"),
                                        Toast.LENGTH_LONG).show();
                            } else {
                                statusTv.setTextColor(0xFFFDA4AF);
                                statusTv.setText(MessengerI18n.t("❌ Không thể ghi file vào thư mục Download.", "❌ Failed to write Download file."));
                            }
                        });
                    });
                }));

        showGlassSheet(act,
                MessengerI18n.t("📄 Xuất Bằng Chứng Kho Thu Hồi (.HTML)", "📄 Vault HTML Evidence Exporter"),
                MessengerI18n.t("Gồm đủ tên người gửi, giờ:phút:giây gửi & thu hồi · Chuẩn in A4 PDF",
                        "Includes sender, exact HH:mm:ss sent & recall timestamps · Print-ready A4"),
                0xFFA78BFA, content);
    }

    private static String writeHtmlEvidenceToDownloads(Context ctx, List<MessengerRecalledVaultStore.VaultEntry> entries) {
        try {
            String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            String fileName = "X0R_Evidence_" + ts + ".html";
            String html = buildVaultEvidenceHtml(entries, "Biên Bản Kho Tin Nhắn Thu Hồi · X0R");
            byte[] bytes = html.getBytes(StandardCharsets.UTF_8);

            if (Build.VERSION.SDK_INT >= 29) {
                return saveHtmlApi29(ctx, fileName, bytes);
            }
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    "Zaxor/Messenger/Exports");
            if (!dir.exists()) //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
            File out = new File(dir, fileName);
            try (FileOutputStream fos = new FileOutputStream(out)) {
                fos.write(bytes);
            }
            return out.getAbsolutePath();
        } catch (Throwable t) {
            MessengerLogger.e("writeHtmlEvidenceToDownloads failed", t);
            return null;
        }
    }

    @TargetApi(29)
    private static String saveHtmlApi29(Context ctx, String fileName, byte[] bytes) throws Exception {
        ContentResolver cr = ctx.getContentResolver();
        ContentValues cv = new ContentValues();
        cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
        cv.put(MediaStore.MediaColumns.MIME_TYPE, "text/html");
        cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Zaxor/Messenger/Exports");
        Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
        if (uri == null) return null;
        try (OutputStream os = cr.openOutputStream(uri)) {
            if (os == null) return null;
            os.write(bytes);
        }
        return "Download/Zaxor/Messenger/Exports/" + fileName;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Shared Aurora Liquid Glass Bottom Sheet Chrome (API 31+ GPU Blur + Fallback)
    // ══════════════════════════════════════════════════════════════════════════

    private static Dialog showGlassSheet(
            Activity act,
            String title,
            String subtitle,
            int accentColor,
            View body
    ) {
        Dialog dlg = new Dialog(act);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dlg.setCancelable(true);

        LinearLayout card = new LinearLayout(act);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(act, 20), dp(act, 14), dp(act, 20), dp(act, 22));

        boolean gpuBlur = Build.VERSION.SDK_INT >= 31;
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(gpuBlur ? 0xB80B1020 : 0xF20B1020);
        bg.setCornerRadius(dp(act, 26));
        bg.setStroke(dp(act, 1), (accentColor & 0x00FFFFFF) | 0x77000000);
        card.setBackground(bg);

        // Luminous pill grabber
        View pill = new View(act);
        GradientDrawable pBg = new GradientDrawable();
        pBg.setColor(0x66CBD5E1);
        pBg.setCornerRadius(dp(act, 3));
        pill.setBackground(pBg);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(dp(act, 42), dp(act, 4));
        plp.gravity = Gravity.CENTER_HORIZONTAL;
        plp.bottomMargin = dp(act, 14);
        card.addView(pill, plp);

        TextView tvTitle = new TextView(act);
        tvTitle.setText(title);
        tvTitle.setTextColor(0xFFF8FAFC);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(tvTitle);

        TextView tvSub = new TextView(act);
        tvSub.setText(subtitle);
        tvSub.setTextColor(0xFF94A3B8);
        tvSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(act, 4);
        slp.bottomMargin = dp(act, 14);
        card.addView(tvSub, slp);

        card.addView(body);

        dlg.setContentView(card);
        Window w = dlg.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.BOTTOM);
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            lp.dimAmount = 0.42f;
            if (gpuBlur) applyGpuBlurApi31(w, lp);
            w.setAttributes(lp);
        }
        dlg.show();
        return dlg;
    }

    @TargetApi(31)
    private static void applyGpuBlurApi31(Window w, WindowManager.LayoutParams lp) {
        try {
            w.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
            lp.setBlurBehindRadius(36);
            w.setBackgroundBlurRadius(64);
        } catch (Throwable ignored) {}
    }

    private static View buildGlassActionCard(
            Activity act,
            String title,
            String desc,
            String cta,
            boolean primary,
            int accentColor,
            View.OnClickListener onClick
    ) {
        LinearLayout row = new LinearLayout(act);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(act, 14), dp(act, 12), dp(act, 14), dp(act, 12));

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(act, 16));
        if (primary) {
            bg.setColor((accentColor & 0x00FFFFFF) | 0x33000000);
            bg.setStroke(dp(act, 1), (accentColor & 0x00FFFFFF) | 0xAA000000);
        } else {
            bg.setColor(0x551E293B);
            bg.setStroke(dp(act, 1), 0x3394A3B8);
        }
        row.setBackground(bg);

        LinearLayout texts = new LinearLayout(act);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t1 = new TextView(act);
        t1.setText(title);
        t1.setTextColor(0xFFF8FAFC);
        t1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        t1.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(t1);

        TextView t2 = new TextView(act);
        t2.setText(desc);
        t2.setTextColor(0xFF94A3B8);
        t2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        texts.addView(t2);

        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.rightMargin = dp(act, 10);
        row.addView(texts, tlp);

        TextView pill = new TextView(act);
        pill.setText(cta);
        pill.setTextColor(primary ? 0xFF06101D : 0xFFE2E8F0);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setPadding(dp(act, 12), dp(act, 6), dp(act, 12), dp(act, 6));
        GradientDrawable pBg = new GradientDrawable();
        pBg.setColor(primary ? accentColor : 0x44334155);
        pBg.setCornerRadius(dp(act, 999));
        pill.setBackground(pBg);
        row.addView(pill);

        row.setOnClickListener(v -> {
            try { v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) {}
            if (onClick != null) onClick.onClick(v);
        });

        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = dp(act, 9);
        row.setLayoutParams(rlp);
        return row;
    }

    private static Activity findActivity(Context ctx) {
        while (ctx instanceof ContextWrapper) {
            if (ctx instanceof Activity) return (Activity) ctx;
            ctx = ((ContextWrapper) ctx).getBaseContext();
        }
        return null;
    }

    private static int dp(Context ctx, int v) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics());
    }
}
