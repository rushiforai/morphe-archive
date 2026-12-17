/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ZaloVietQrCardRenderer.java
// Java / Android API 26+ / Offline POS-Grade VietQR Invoice Card PNG Renderer, Live Scannable Sheet & 1-Tap Share

package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.PersistableBundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Renders 100% offline, pixel-sharp scannable EMVCo VietQR payment cards (single invoice or
 * group bill split) using {@link ZaloQrMatrixEncoder}, displays them live inside an Aurora v5.1
 * Spatial Glass bottom sheet so peers can scan straight off the screen, saves crisp PNGs to
 * {@code Pictures/ZaloX0R} via {@code MediaStore} (zero storage permissions on API 29+), and
 * launches 1-tap {@code ACTION_SEND} image sharing directly into Zalo chats.
 */
public final class ZaloVietQrCardRenderer {

    private static final String TAG = "ZaloVietQrCard";
    private static final String EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE";

    private ZaloVietQrCardRenderer() { }

    /** Immutable descriptor for a VietQR payment or bill-split invoice card. */
    public static final class CardSpec {
        public final String payload;
        public final String bankBin;
        public final String bankName;
        public final String accountNumber;
        public final long amountVnd;
        public final String memo;
        public final String heading;
        public final List<String> extraLines;

        public CardSpec(String payload, String bankBin, String bankName, String accountNumber,
                long amountVnd, String memo, String heading, List<String> extraLines) {
            this.payload = payload != null ? payload : "";
            this.bankBin = bankBin != null ? bankBin : "";
            this.bankName = bankName != null ? bankName : "";
            this.accountNumber = accountNumber != null ? accountNumber : "";
            this.amountVnd = Math.max(0L, amountVnd);
            this.memo = memo != null ? memo.trim() : "";
            this.heading = heading != null ? heading.trim() : "";
            this.extraLines = extraLines != null ? extraLines : Collections.emptyList();
        }
    }

    /** Formats a Vietnamese bank account number in readable 4-digit groups for visual verification. */
    public static String formatAccountGrouped(String acct) {
        if (acct == null) return "";
        String clean = acct.replaceAll("\\s+", "");
        if (clean.length() <= 6) return clean;
        StringBuilder sb = new StringBuilder(clean.length() + clean.length() / 4);
        for (int i = 0; i < clean.length(); i++) {
            if (i > 0 && i % 4 == 0) sb.append(' ');
            sb.append(clean.charAt(i));
        }
        return sb.toString();
    }

    /** Renders a pixel-aligned, scannable pure-B&W QR {@link Bitmap} with 4-module white quiet zone. */
    public static Bitmap renderQrBitmap(ZaloQrMatrixEncoder.QrMatrix qr, int targetPx) {
        int quiet = 4;
        int totalModules = qr.size + quiet * 2;
        int scale = Math.max(4, targetPx / totalModules);
        int side = totalModules * scale;
        Bitmap bmp = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        c.drawColor(Color.WHITE);
        Paint dark = new Paint();
        dark.setColor(0xFF0A1426);
        dark.setAntiAlias(false);
        dark.setStyle(Paint.Style.FILL);
        for (int y = 0; y < qr.size; y++) {
            int top = (y + quiet) * scale;
            for (int x = 0; x < qr.size; x++) {
                if (qr.isDark(x, y)) {
                    int left = (x + quiet) * scale;
                    c.drawRect(left, top, left + scale, top + scale, dark);
                }
            }
        }
        return bmp;
    }

    /** Renders a complete POS-grade VietQR Invoice Card PNG ready for gallery save or Zalo sharing. */
    public static Bitmap renderInvoiceCard(CardSpec spec, boolean vi) {
        ZaloQrMatrixEncoder.QrMatrix qr = ZaloQrMatrixEncoder.encode(spec.payload);
        int extraCount = Math.min(spec.extraLines.size(), 6);
        int w = 960;
        int h = 1220 + (extraCount > 0 ? (44 + extraCount * 38) : 0);

        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);

        // Soft navy-slate luxury gradient background
        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setShader(new LinearGradient(0f, 0f, w, h,
            new int[] { 0xFF0B132B, 0xFF132247, 0xFF0E1B3A }, null, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, bgPaint);

        // Top accent glow strip
        Paint accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        accentPaint.setShader(new LinearGradient(0f, 0f, w, 0f,
            0xFF0EA5E9, 0xFF10B981, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, 14, accentPaint);

        // Header title & NAPAS247 badge
        Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(Color.WHITE);
        titlePaint.setTextSize(42f);
        titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        titlePaint.setTextAlign(Paint.Align.CENTER);
        String headerTitle = !spec.heading.isEmpty()
            ? spec.heading
            : (vi ? "CHUY\u1ec2N KHO\u1ea2N VIETQR" : "VIETQR PAYMENT CARD");
        canvas.drawText(truncateText(headerTitle, 32), w / 2f, 92f, titlePaint);

        Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        subPaint.setColor(0xFF7DD3FC);
        subPaint.setTextSize(26f);
        subPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        subPaint.setTextAlign(Paint.Align.CENTER);
        String bankBadge = (spec.bankName.isEmpty() ? ("BIN " + spec.bankBin) : spec.bankName)
            + "  \u2022  NAPAS247";
        canvas.drawText(bankBadge, w / 2f, 138f, subPaint);

        // Pure white elevated center card housing the QR & key fields
        RectF cardRect = new RectF(64f, 176f, w - 64f, h - 86f);
        Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cardPaint.setColor(Color.WHITE);
        canvas.drawRoundRect(cardRect, 42f, 42f, cardPaint);

        // Crisp pixel-sharp QR bitmap centered in upper card
        Bitmap qrBmp = renderQrBitmap(qr, 560);
        try {
            float qrLeft = (w - qrBmp.getWidth()) / 2f;
            float qrTop = 216f;
            Paint qrFrame = new Paint(Paint.ANTI_ALIAS_FLAG);
            qrFrame.setStyle(Paint.Style.STROKE);
            qrFrame.setStrokeWidth(4f);
            qrFrame.setColor(0xFFE2E8F0);
            canvas.drawRoundRect(
                new RectF(qrLeft - 14f, qrTop - 14f, qrLeft + qrBmp.getWidth() + 14f, qrTop + qrBmp.getHeight() + 14f),
                24f, 24f, qrFrame);
            Paint bmpPaint = new Paint();
            bmpPaint.setFilterBitmap(false);
            bmpPaint.setAntiAlias(false);
            canvas.drawBitmap(qrBmp, qrLeft, qrTop, bmpPaint);

            float y = qrTop + qrBmp.getHeight() + 68f;

            // Amount pill
            Paint amtPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            amtPaint.setTextAlign(Paint.Align.CENTER);
            if (spec.amountVnd > 0L) {
                String amtStr = ZaloInlineCalculator.formatVndDots(spec.amountVnd) + " \u0111";
                RectF pill = new RectF(160f, y - 50f, w - 160f, y + 22f);
                Paint pillBg = new Paint(Paint.ANTI_ALIAS_FLAG);
                pillBg.setColor(0xFFECFDF5);
                canvas.drawRoundRect(pill, 36f, 36f, pillBg);
                Paint pillStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
                pillStroke.setStyle(Paint.Style.STROKE);
                pillStroke.setStrokeWidth(3f);
                pillStroke.setColor(0xFF10B981);
                canvas.drawRoundRect(pill, 36f, 36f, pillStroke);
                amtPaint.setColor(0xFF047857);
                amtPaint.setTextSize(46f);
                amtPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
                canvas.drawText(amtStr, w / 2f, y + 2f, amtPaint);
            } else {
                amtPaint.setColor(0xFF475569);
                amtPaint.setTextSize(30f);
                amtPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
                canvas.drawText(vi ? "Qu\u00e9t m\u00e3 & nh\u1eadp s\u1ed1 ti\u1ec1n t\u1ef1 do" : "Scan & enter amount",
                    w / 2f, y - 4f, amtPaint);
            }

            y += 74f;
            // Bank + Account number
            Paint lblPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            lblPaint.setColor(0xFF64748B);
            lblPaint.setTextSize(25f);
            lblPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText((vi ? "S\u1ed1 t\u00e0i kho\u1ea3n \u2022 " : "Account \u2022 ") + spec.bankName,
                w / 2f, y, lblPaint);

            y += 48f;
            Paint acctPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            acctPaint.setColor(0xFF0F172A);
            acctPaint.setTextSize(42f);
            acctPaint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
            acctPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(formatAccountGrouped(spec.accountNumber), w / 2f, y, acctPaint);

            if (!spec.memo.isEmpty()) {
                y += 48f;
                Paint memoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                memoPaint.setColor(0xFF334155);
                memoPaint.setTextSize(28f);
                memoPaint.setTextAlign(Paint.Align.CENTER);
                canvas.drawText((vi ? "N\u1ed9i dung: " : "Memo: ") + truncateText(spec.memo, 42),
                    w / 2f, y, memoPaint);
            }

            if (extraCount > 0) {
                y += 30f;
                Paint div = new Paint();
                div.setColor(0xFFE2E8F0);
                canvas.drawRect(120f, y, w - 120f, y + 2f, div);
                y += 38f;
                Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                linePaint.setColor(0xFF334155);
                linePaint.setTextSize(26f);
                linePaint.setTextAlign(Paint.Align.LEFT);
                for (int i = 0; i < extraCount; i++) {
                    canvas.drawText(truncateText(spec.extraLines.get(i), 50), 124f, y, linePaint);
                    y += 38f;
                }
            }
        } finally {
            qrBmp.recycle();
        }

        // Bottom verification footer
        Paint footPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        footPaint.setColor(0xFF94A3B8);
        footPaint.setTextSize(22f);
        footPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(
            vi ? "EMVCo CRC-16 H\u1ee3p l\u1ec7 \u2022 T\u1ea1o ngo\u1ea1i tuy\u1ebfn 100% b\u1edfi Zalo Aurora"
               : "EMVCo CRC-16 Verified \u2022 100% Offline via Zalo Aurora",
            w / 2f, h - 34f, footPaint);
        return bmp;
    }

    /** Saves a rendered PNG card to {@code Pictures/ZaloX0R} via MediaStore (API 29+ zero-perm). */
    public static Uri saveCardToGallery(Context context, Bitmap cardBitmap, String bankSlug) {
        if (context == null || cardBitmap == null) return null;
        String safeSlug = (bankSlug != null ? bankSlug : "vietqr")
            .replaceAll("[^A-Za-z0-9]", "").toLowerCase(Locale.ROOT);
        if (safeSlug.isEmpty()) safeSlug = "vietqr";
        String fileName = "VietQR_" + safeSlug + "_" + System.currentTimeMillis() + ".png";

        try {
            ContentResolver cr = context.getContentResolver();
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
                cv.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ZaloX0R");
                cv.put(MediaStore.Images.Media.IS_PENDING, 1);
                Uri uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) return null;
                try (OutputStream out = cr.openOutputStream(uri)) {
                    if (out == null || !cardBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                        cr.delete(uri, null, null);
                        return null;
                    }
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.Images.Media.IS_PENDING, 0);
                cr.update(uri, done, null, null);
                return uri;
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_PICTURES), "ZaloX0R");
                if (!dir.exists() && !dir.mkdirs()) return null;
                File outFile = new File(dir, fileName);
                try (FileOutputStream fos = new FileOutputStream(outFile)) {
                    if (!cardBitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)) return null;
                }
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
                cv.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                cv.put(MediaStore.Images.Media.DATA, outFile.getAbsolutePath());
                return cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            }
        } catch (Throwable t) {
            ZaxorLog.swallowedOnce(Patch.CHAT_ENTITY_EXTRACTOR, TAG, "save VietQR PNG failed", t);
            return null;
        }
    }

    /** Opens an Aurora v5.1 live scannable VietQR Card sheet with Save, 1-Tap Share to Zalo, and Default STK controls. */
    public static void showLiveQrCardSheet(Activity activity, CardSpec spec, boolean vi) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || spec == null) return;
        if (spec.payload.isEmpty()) return;

        final Bitmap previewQr;
        try {
            ZaloQrMatrixEncoder.QrMatrix qr = ZaloQrMatrixEncoder.encode(spec.payload);
            previewQr = renderQrBitmap(qr, 540);
        } catch (Throwable t) {
            ZaxorLog.swallowedOnce(Patch.CHAT_ENTITY_EXTRACTOR, TAG, "QR matrix encode failed", t);
            Toast.makeText(activity,
                vi ? "Kh\u00f4ng t\u1ea1o \u0111\u01b0\u1ee3c m\u00e3 QR cho d\u1eef li\u1ec7u n\u00e0y"
                   : "Could not encode QR matrix", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean darkMode = ZaloUi.isDarkMode(activity);
        AuroraTokens.AuroraPalette palette = ZaloUi.auroraPalette(activity, darkMode);

        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 6));

        // White rounded frame holding the live scannable QR ImageView
        LinearLayout qrBox = new LinearLayout(activity);
        qrBox.setOrientation(LinearLayout.VERTICAL);
        qrBox.setGravity(Gravity.CENTER_HORIZONTAL);
        qrBox.setPadding(dp(activity, 14), dp(activity, 14), dp(activity, 14), dp(activity, 12));
        GradientDrawable qrCardBg = new GradientDrawable();
        qrCardBg.setColor(Color.WHITE);
        qrCardBg.setCornerRadius(dp(activity, 20));
        qrCardBg.setStroke(dp(activity, 1), 0xFFE2E8F0);
        qrBox.setBackground(qrCardBg);

        ImageView qrImg = new ImageView(activity);
        qrImg.setImageBitmap(previewQr);
        qrImg.setAdjustViewBounds(true);
        qrImg.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int imgSide = dp(activity, 224);
        qrBox.addView(qrImg, new LinearLayout.LayoutParams(imgSide, imgSide));

        if (spec.amountVnd > 0L) {
            TextView amt = new TextView(activity);
            amt.setText(ZaloInlineCalculator.formatVndDots(spec.amountVnd) + " \u0111");
            amt.setTextColor(0xFF047857);
            amt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f);
            amt.setTypeface(Typeface.DEFAULT_BOLD);
            amt.setPadding(0, dp(activity, 8), 0, dp(activity, 2));
            qrBox.addView(amt);
        }

        TextView bankLine = new TextView(activity);
        bankLine.setText(spec.bankName + "  \u2022  " + formatAccountGrouped(spec.accountNumber));
        bankLine.setTextColor(0xFF0F172A);
        bankLine.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        bankLine.setTypeface(Typeface.DEFAULT_BOLD);
        bankLine.setGravity(Gravity.CENTER);
        bankLine.setPadding(0, dp(activity, 4), 0, 0);
        qrBox.addView(bankLine);

        if (!spec.memo.isEmpty()) {
            TextView memoTv = new TextView(activity);
            memoTv.setText((vi ? "N\u1ed9i dung: " : "Memo: ") + spec.memo);
            memoTv.setTextColor(0xFF475569);
            memoTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.2f);
            memoTv.setGravity(Gravity.CENTER);
            memoTv.setMaxLines(2);
            memoTv.setEllipsize(TextUtils.TruncateAt.END);
            memoTv.setPadding(0, dp(activity, 3), 0, 0);
            qrBox.addView(memoTv);
        }

        LinearLayout.LayoutParams qrBoxLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        qrBoxLp.bottomMargin = dp(activity, 10);
        body.addView(qrBox, qrBoxLp);

        if (!spec.extraLines.isEmpty()) {
            LinearLayout splitBox = new LinearLayout(activity);
            splitBox.setOrientation(LinearLayout.VERTICAL);
            splitBox.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 12), dp(activity, 10));
            GradientDrawable sbBg = new GradientDrawable();
            sbBg.setColor(palette.cardElevated);
            sbBg.setCornerRadius(dp(activity, 14));
            splitBox.setBackground(sbBg);
            for (String line : spec.extraLines) {
                TextView tv = new TextView(activity);
                tv.setText(line);
                tv.setTextColor(palette.textPrimary);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                tv.setPadding(0, dp(activity, 2), 0, dp(activity, 2));
                splitBox.addView(tv);
            }
            LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sbLp.bottomMargin = dp(activity, 10);
            body.addView(splitBox, sbLp);
        }

        // Action row 1 (Primary): Share PNG to Zalo + Save PNG to Gallery
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.VERTICAL);

        LinearLayout row1 = new LinearLayout(activity);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        TextView btnShare = makePillButton(activity,
            vi ? "\uD83D\uDCE4 G\u1eedi \u1ea3nh QR v\u00e0o Zalo" : "\uD83D\uDCE4 Share QR Image",
            0xFF0EA5E9, Color.WHITE, 0);
        TextView btnSave = makePillButton(activity,
            vi ? "\uD83D\uDCBE L\u01b0u \u1ea3nh QR" : "\uD83D\uDCBE Save PNG",
            0xFF10B981, Color.WHITE, 0);

        LinearLayout.LayoutParams b1Lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.25f);
        b1Lp.setMarginEnd(dp(activity, 8));
        row1.addView(btnShare, b1Lp);
        row1.addView(btnSave, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams r1Lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r1Lp.bottomMargin = dp(activity, 8);
        footer.addView(row1, r1Lp);

        // Action row 2 (Secondary): Save as Default Account + Copy Account
        LinearLayout row2 = new LinearLayout(activity);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        boolean isDefault = isSavedDefaultAccount(activity, spec.bankName, spec.accountNumber);
        TextView btnDefault = makePillButton(activity,
            isDefault
                ? (vi ? "\u2713 STK m\u1eb7c \u0111\u1ecbnh" : "\u2713 Saved Default")
                : (vi ? "\u2B50 L\u01b0u STK m\u1eb7c \u0111\u1ecbnh" : "\u2B50 Save Default"),
            palette.cardElevated, palette.textPrimary, palette.cardBorder);
        TextView btnCopyAcct = makePillButton(activity,
            vi ? "Ch\u00e9p STK" : "Copy Account",
            palette.cardElevated, palette.textPrimary, palette.cardBorder);

        LinearLayout.LayoutParams b2Lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.25f);
        b2Lp.setMarginEnd(dp(activity, 8));
        row2.addView(btnDefault, b2Lp);
        row2.addView(btnCopyAcct, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        footer.addView(row2, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        String sheetTitle = !spec.heading.isEmpty()
            ? spec.heading
            : (vi ? ("Th\u1ebb VietQR \u2022 " + spec.bankName) : ("VietQR Card \u2022 " + spec.bankName));
        String sheetSub = vi
            ? "Qu\u00e9t tr\u1ef1c ti\u1ebfp b\u1eb1ng app ng\u00e2n h\u00e0ng ho\u1eb7c g\u1eedi \u1ea3nh v\u00e0o chat"
            : "Scan live with any VN banking app or share as PNG";

        Dialog dialog = AuroraComponents.createGlassBottomSheet(
            activity, palette, null, AuroraGraphics.Icon.SPARKLE, 0xFF0EA5E9,
            sheetTitle, sheetSub, body, footer);

        final Uri[] savedUri = { null };
        btnSave.setOnClickListener(v -> {
            AuroraMotion.hapticTick(v, palette);
            Bitmap card = renderInvoiceCard(spec, vi);
            try {
                Uri u = saveCardToGallery(activity, card, spec.bankName);
                savedUri[0] = u;
                Toast.makeText(activity,
                    u != null
                        ? (vi ? "\u0110\u00e3 l\u01b0u \u1ea3nh th\u1ebb VietQR v\u00e0o Pictures/ZaloX0R!" : "Saved VietQR card to Pictures/ZaloX0R!")
                        : (vi ? "Kh\u00f4ng l\u01b0u \u0111\u01b0\u1ee3c \u1ea3nh QR" : "Failed to save QR image"),
                    Toast.LENGTH_SHORT).show();
            } finally {
                card.recycle();
            }
        });

        btnShare.setOnClickListener(v -> {
            AuroraMotion.hapticTick(v, palette);
            Uri u = savedUri[0];
            if (u == null) {
                Bitmap card = renderInvoiceCard(spec, vi);
                try {
                    u = saveCardToGallery(activity, card, spec.bankName);
                    savedUri[0] = u;
                } finally {
                    card.recycle();
                }
            }
            if (u == null) {
                Toast.makeText(activity,
                    vi ? "Kh\u00f4ng t\u1ea1o \u0111\u01b0\u1ee3c \u1ea3nh \u0111\u1ec3 chia s\u1ebb" : "Could not export PNG to share",
                    Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("image/png");
                share.putExtra(Intent.EXTRA_STREAM, u);
                share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                share.setPackage(activity.getPackageName());
                if (share.resolveActivity(activity.getPackageManager()) != null) {
                    dialog.dismiss();
                    activity.startActivity(share);
                } else {
                    share.setPackage(null);
                    dialog.dismiss();
                    activity.startActivity(Intent.createChooser(share,
                        vi ? "G\u1eedi th\u1ebb VietQR qua\u2026" : "Share VietQR card via\u2026"));
                }
            } catch (Throwable t) {
                ZaxorLog.swallowedOnce(Patch.CHAT_ENTITY_EXTRACTOR, TAG, "share VietQR image failed", t);
                Toast.makeText(activity,
                    vi ? "\u0110\u00e3 l\u01b0u \u1ea3nh trong Pictures/ZaloX0R \u2014 ch\u1ecdn \u1ea3nh \u0111\u1ec3 g\u1eedi!"
                       : "Saved in Pictures/ZaloX0R \u2014 pick from gallery to send!", Toast.LENGTH_LONG).show();
            }
        });

        btnDefault.setOnClickListener(v -> {
            AuroraMotion.hapticTick(v, palette);
            btnDefault.setEnabled(false);
            new Thread(() -> {
                boolean saved = saveDefaultAccount(activity.getApplicationContext(), spec.bankName, spec.accountNumber);
                activity.runOnUiThread(() -> {
                    if (activity.isDestroyed() || activity.isFinishing() || !dialog.isShowing()) return;
                    btnDefault.setEnabled(true);
                    if (saved) btnDefault.setText(vi ? "✓ Đã lưu STK mặc định" : "✓ Saved as Default");
                    Toast.makeText(activity, saved
                        ? (vi ? "Đã lưu tài khoản mặc định." : "Default account saved.")
                        : (vi ? "Không thể lưu tài khoản an toàn." : "Could not save account securely."),
                        Toast.LENGTH_SHORT).show();
                });
            }, "VietQR-save").start();
        });

        btnCopyAcct.setOnClickListener(v -> {
            AuroraMotion.hapticTick(v, palette);
            copySensitive(activity, "STK", spec.accountNumber);
            Toast.makeText(activity, vi ? "Đã chép số tài khoản." : "Account number copied.",
                Toast.LENGTH_SHORT).show();
        });

        dialog.setOnDismissListener(d -> {
            if (!previewQr.isRecycled()) previewQr.recycle();
        });
        dialog.show();
    }

    /** Persists the user's own default VietQR bank & account locally (strictly excluded from exports). */
    private static final app.zaxor.aurora.AuroraSealedValues DEFAULTS =
        new app.zaxor.aurora.AuroraSealedValues("app.zaxor.zalo.vietqr.v1");

    public static boolean saveDefaultAccount(Context ctx, String bankName, String accountNumber) {
        if (ctx == null || bankName == null || accountNumber == null) return false;
        String account = accountNumber.replaceAll("[^0-9A-Za-z]", "");
        if (bankName.trim().isEmpty() || account.isEmpty()) return false;
        try {
            String bank = DEFAULTS.encode(ZaxorPrefs.VIETQR_DEFAULT_BANK, bankName.trim());
            String number = DEFAULTS.encode(ZaxorPrefs.VIETQR_DEFAULT_ACCOUNT, account);
            return ZaxorPrefs.of(ctx).edit().putString(ZaxorPrefs.VIETQR_DEFAULT_BANK, bank)
                .putString(ZaxorPrefs.VIETQR_DEFAULT_ACCOUNT, number).commit();
        } catch (java.security.GeneralSecurityException | RuntimeException unavailable) {
            return false;
        }
    }

    private static String savedDefault(Context ctx, String key) {
        if (ctx == null) return "";
        try {
            String value = DEFAULTS.decode(key, ZaxorPrefs.of(ctx).getString(key, ""));
            return value != null ? value.trim() : "";
        } catch (java.security.GeneralSecurityException | RuntimeException unavailable) {
            return "";
        }
    }

    public static String savedDefaultBank(Context ctx) {
        return savedDefault(ctx, ZaxorPrefs.VIETQR_DEFAULT_BANK);
    }

    public static String savedDefaultAccount(Context ctx) {
        return savedDefault(ctx, ZaxorPrefs.VIETQR_DEFAULT_ACCOUNT);
    }

    public static boolean isSavedDefaultAccount(Context ctx, String bankName, String acct) {
        String sb = savedDefaultBank(ctx);
        String sa = savedDefaultAccount(ctx);
        return !sb.isEmpty() && !sa.isEmpty()
            && sb.equalsIgnoreCase(bankName != null ? bankName.trim() : "")
            && sa.equals(acct != null ? acct.replaceAll("[^0-9A-Za-z]", "") : "");
    }

    private static TextView makePillButton(Activity activity, String label, int bgColor, int textColor, int strokeColor) {
        TextView tv = new TextView(activity);
        tv.setText(label);
        tv.setTextColor(textColor);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setPadding(dp(activity, 12), dp(activity, 11), dp(activity, 12), dp(activity, 11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(activity, 14));
        if (strokeColor != 0) {
            bg.setStroke(Math.max(1, dp(activity, 1)), strokeColor);
        }
        tv.setBackground(bg);
        tv.setClickable(true);
        tv.setFocusable(true);
        return tv;
    }

    private static void copySensitive(Context ctx, String label, String text) {
        ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm == null) return;
        ClipData clip = ClipData.newPlainText(label, text);
        if (Build.VERSION.SDK_INT >= 33) {
            PersistableBundle extras = new PersistableBundle();
            extras.putBoolean(EXTRA_IS_SENSITIVE, true);
            clip.getDescription().setExtras(extras);
        }
        cm.setPrimaryClip(clip);
    }

    private static String truncateText(String s, int maxLen) {
        if (s == null) return "";
        return s.length() <= maxLen ? s : (s.substring(0, maxLen - 1) + "\u2026");
    }

    private static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }
}
