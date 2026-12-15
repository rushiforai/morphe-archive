/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketApexCreativeStudioDialog.java
// Java / Android API 26+ / Interactive Studio UI for LocketApexCreativeSuite:
// Live Preview, 4 Skin Tones (0-100%), Color Pop HSL, Black Mist + KiraKira, Golden Hour/Blinds/Prism,
// Polaroid All-in-One + 7 VIP Frames, Live Now-Playing Card & 1-Tap Safe Cache Cleaner.

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

@SuppressWarnings("unused")
public final class LocketApexCreativeStudioDialog {

    private LocketApexCreativeStudioDialog() {
    }

    public static void show(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final boolean vi = LocketI18n.isVietnamese();
        final float dp = activity.getResources().getDisplayMetrics().density;

        final Bitmap baseSample = buildPreviewSampleBitmap(480, 480);
        final String[] selectedTone = { "" };
        final float[] toneIntensity = { 0.85f };
        final float[] colorPopHue = { -1f };
        final boolean[] blackMistOn = { false };
        final String[] lightMode = { "" };
        final String[] vipFrame = { LocketApexCreativeSuite.FRAME_20_10 };
        final Bitmap[] currentRendered = { baseSample };

        ScrollView scroll = new ScrollView(activity);
        scroll.setBackgroundColor(0xFF0D111A);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16 * dp);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        // Title
        TextView title = new TextView(activity);
        title.setText(vi ? "✨ Locket Apex Creative Studio (2.4.1)" : "✨ Locket Apex Creative Studio (2.4.1)");
        title.setTextColor(0xFFFFD700);
        title.setTextSize(17f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView subtitle = new TextView(activity);
        subtitle.setText(vi
                ? "Color Pop HSL • Black Mist & KiraKira • 4 Tông Da • 7 Khung VIP Polaroid • Thẻ Nhạc & Dọn Cache"
                : "Color Pop HSL • Black Mist & KiraKira • 4 Skin Tones • 7 VIP Polaroid Frames • Music Card & Cache");
        subtitle.setTextColor(0xFF94A3B8);
        subtitle.setTextSize(12f);
        subtitle.setPadding(0, Math.round(4 * dp), 0, Math.round(12 * dp));
        root.addView(subtitle);

        // Live Preview Image
        final ImageView preview = new ImageView(activity);
        preview.setAdjustViewBounds(true);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams prevLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.round(250 * dp));
        prevLp.bottomMargin = Math.round(12 * dp);
        preview.setLayoutParams(prevLp);
        root.addView(preview);

        final TextView statusLabel = new TextView(activity);
        statusLabel.setTextColor(0xFF38BDF8);
        statusLabel.setTextSize(12f);
        statusLabel.setPadding(0, 0, 0, Math.round(8 * dp));
        root.addView(statusLabel);

        final Runnable rerender = () -> {
            Bitmap img = baseSample;
            if (!selectedTone[0].isEmpty()) {
                img = LocketApexCreativeSuite.applySkinTonePreset(img, selectedTone[0], toneIntensity[0]);
            }
            if (colorPopHue[0] >= 0f) {
                img = LocketApexCreativeSuite.applyColorPopSelective(img, colorPopHue[0], 32f, 1.0f);
            }
            if (blackMistOn[0]) {
                img = LocketApexCreativeSuite.applyBlackMistAndKiraKira(img, 0.85f, 0.90f);
            }
            if (!lightMode[0].isEmpty()) {
                img = LocketApexCreativeSuite.applyGoldenHourAndPrism(img, lightMode[0], 0.80f);
            }
            if (LocketApexCreativeSuite.FRAME_CUSTOM_UPLOAD.equals(vipFrame[0])) {
                Bitmap customFrame = LocketApexCreativeSuite.loadCustomWidgetFrame(activity.getApplicationContext());
                if (customFrame != null) {
                    img = LocketApexCreativeSuite.compositeCustomWidgetFrame(img, customFrame);
                    customFrame.recycle();
                }
            } else if (!vipFrame[0].isEmpty()) {
                String today = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
                img = LocketApexCreativeSuite.renderAllInOnePolaroidCard(
                        img, today, "26°C ☀", "Việt Nam", "Locket Aurora Live", vipFrame[0]);
            }
            currentRendered[0] = img;
            preview.setImageBitmap(img);
            statusLabel.setText(
                    (vi ? "Đang áp: " : "Active: ")
                            + (selectedTone[0].isEmpty() ? "Original" : selectedTone[0])
                            + " (" + Math.round(toneIntensity[0] * 100) + "%)"
                            + (colorPopHue[0] >= 0f ? " • ColorPop" : "")
                            + (blackMistOn[0] ? " • BlackMist+Kira" : "")
                            + (!lightMode[0].isEmpty() ? (" • " + lightMode[0]) : "")
                            + (!vipFrame[0].isEmpty() ? (" • " + vipFrame[0]) : "")
            );
        };

        // Section 1: 4 Skin Tones + Intensity Slider
        root.addView(makeSectionLabel(activity, vi ? "🎨 4 Bộ Màu Tông Da (0–100%)" : "🎨 4 Skin-Tone Presets (0–100%)", dp));
        root.addView(makeChipRow(activity, dp, new String[][]{
                { vi ? "Gốc" : "None", "" },
                { "K-Beauty", LocketApexCreativeSuite.TONE_K_BEAUTY },
                { "Japanese Milk", LocketApexCreativeSuite.TONE_JAPANESE_MILK },
                { "Hong Kong 1997", LocketApexCreativeSuite.TONE_HONG_KONG_1997 },
                { "Moody Coffee", LocketApexCreativeSuite.TONE_MOODY_COFFEE },
        }, val -> {
            selectedTone[0] = val;
            rerender.run();
        }));

        SeekBar intensityBar = new SeekBar(activity);
        intensityBar.setMax(100);
        intensityBar.setProgress(85);
        intensityBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                toneIntensity[0] = progress / 100f;
                rerender.run();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        root.addView(intensityBar);

        // Section 2: Color Pop HSL & Black Mist / Lighting FX
        root.addView(makeSectionLabel(activity, vi ? "✨ Color Pop HSL • Black Mist • Ánh Nắng" : "✨ Color Pop HSL • Black Mist • Lighting FX", dp));
        root.addView(makeChipRow(activity, dp, new String[][]{
                { vi ? "Tắt ColorPop" : "Off", "-1" },
                { vi ? "Giữ Đỏ" : "Pop Red", "0" },
                { vi ? "Giữ Vàng" : "Pop Gold", "45" },
                { vi ? "Giữ Xanh" : "Pop Blue", "215" },
                { vi ? "Giữ Hồng" : "Pop Pink", "330" },
        }, val -> {
            colorPopHue[0] = Float.parseFloat(val);
            rerender.run();
        }));

        root.addView(makeChipRow(activity, dp, new String[][]{
                { "Black Mist + KiraKira", "MIST" },
                { vi ? "Nắng Hoàng Hôn" : "Golden Hour", LocketApexCreativeSuite.LIGHT_GOLDEN_HOUR },
                { vi ? "Rèm Cửa Sổ" : "Window Blinds", LocketApexCreativeSuite.LIGHT_WINDOW_BLINDS },
                { vi ? "Cầu Vồng Prism" : "Rainbow Prism", LocketApexCreativeSuite.LIGHT_RAINBOW_PRISM },
                { vi ? "Tắt Ánh Sáng" : "Clear FX", "CLEAR" },
        }, val -> {
            if ("MIST".equals(val)) {
                blackMistOn[0] = !blackMistOn[0];
            } else if ("CLEAR".equals(val)) {
                blackMistOn[0] = false;
                lightMode[0] = "";
            } else {
                lightMode[0] = val;
            }
            rerender.run();
        }));

        // Section 3: 7 VIP Polaroid Frames + Custom Widget Frame Upload (#18)
        root.addView(makeSectionLabel(activity, vi ? "🖼️ 7 Khung Polaroid VIP & Ảnh Khung Widget Riêng" : "🖼️ 7 VIP Polaroid Frames & Custom Widget Frame", dp));
        root.addView(makeChipRow(activity, dp, new String[][]{
                { vi ? "Tắt khung" : "No Frame", "" },
                { vi ? "🖼️ Ảnh Riêng" : "🖼️ Custom Frame", LocketApexCreativeSuite.FRAME_CUSTOM_UPLOAD },
                { "🌸 20-10", LocketApexCreativeSuite.FRAME_20_10 },
                { "👑 Royal Gold", LocketApexCreativeSuite.FRAME_ROYAL_GOLD },
                { "🎃 Halloween", LocketApexCreativeSuite.FRAME_HALLOWEEN },
                { "🎄 Noel", LocketApexCreativeSuite.FRAME_CHRISTMAS },
                { "💖 Valentine", LocketApexCreativeSuite.FRAME_VALENTINE },
                { "⚡ Cyberpunk", LocketApexCreativeSuite.FRAME_CYBERPUNK },
                { "🥮 Trung Thu", LocketApexCreativeSuite.FRAME_MIDAUTUMN },
        }, val -> {
            vipFrame[0] = val;
            rerender.run();
        }));

        root.addView(makeActionButton(activity, dp, 0xFF0284C7,
                vi ? "📤 Tải Ảnh Riêng Từ Thư Viện Làm Khung Widget" : "📤 Upload Custom Image as Widget Frame",
                () -> {
                    Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    pick.addCategory(Intent.CATEGORY_OPENABLE);
                    pick.setType("image/*");
                    LocketResultActivity.launch(activity, pick, (code, data) -> {
                        if (code == Activity.RESULT_OK && data != null && data.getData() != null) {
                            boolean saved = LocketApexCreativeSuite.saveCustomWidgetFrame(
                                    activity.getApplicationContext(), data.getData());
                            if (saved) {
                                vipFrame[0] = LocketApexCreativeSuite.FRAME_CUSTOM_UPLOAD;
                                rerender.run();
                            }
                            Toast.makeText(activity,
                                    saved ? (vi ? "Đã nạp khung Widget từ ảnh riêng!" : "Loaded custom Widget Frame image!")
                                            : (vi ? "Không thể đọc ảnh khung" : "Failed to load frame image"),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
                }));

        // Private Posting (#17) 1-Tap Toggle
        final TextView privateBtn = (TextView) makeActionButton(activity, dp,
                LocketApexCreativeSuite.isPrivatePostingEnabled() ? 0xFFD97706 : 0xFF334155,
                "", () -> {});
        final Runnable refreshPrivateLabel = () -> {
            boolean on = LocketApexCreativeSuite.isPrivatePostingEnabled();
            privateBtn.setText(vi
                    ? ("🔒 Đăng Riêng Tư (Chỉ Mình Tôi): " + (on ? "ĐANG BẬT" : "ĐANG TẮT"))
                    : ("🔒 Private Posting (Only Me): " + (on ? "ON" : "OFF")));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(on ? 0xFFD97706 : 0xFF334155);
            bg.setCornerRadius(12 * dp);
            privateBtn.setBackground(bg);
        };
        refreshPrivateLabel.run();
        privateBtn.setOnClickListener(v -> {
            boolean next = !LocketApexCreativeSuite.isPrivatePostingEnabled();
            LocketApexCreativeSuite.setPrivatePostingEnabled(activity.getApplicationContext(), next);
            refreshPrivateLabel.run();
            Toast.makeText(activity,
                    next ? (vi ? "Đã bật chế độ Đăng Riêng Tư (Chỉ mình tôi)" : "Private Posting (Only Me) enabled")
                            : (vi ? "Đã tắt chế độ Đăng Riêng Tư" : "Private Posting disabled"),
                    Toast.LENGTH_SHORT).show();
        });
        root.addView(privateBtn);

        // Section 4: 1-Tap Utility Actions (Save Preview, Now-Playing Card, Cache Cleaner)
        root.addView(makeSectionLabel(activity, vi ? "⚡ Tiện Ích 1 Chạm" : "⚡ 1-Tap Utilities", dp));
        root.addView(makeActionButton(activity, dp, 0xFF2563EB,
                vi ? "💾 Lưu Ảnh / Khung Polaroid VIP Vào Thư Viện" : "💾 Save Rendered Polaroid Card to Gallery",
                () -> {
                    boolean ok = saveBitmapToGallery(activity, currentRendered[0], "LocketApex_" + System.currentTimeMillis() + ".png");
                    Toast.makeText(activity,
                            ok ? (vi ? "Đã lưu vào Pictures/LocketAurora!" : "Saved to Pictures/LocketAurora!")
                                    : (vi ? "Không thể lưu ảnh" : "Save failed"),
                            Toast.LENGTH_SHORT).show();
                }));

        root.addView(makeActionButton(activity, dp, 0xFF7C3AED,
                vi ? "🎵 Xuất Thẻ Nhạc Live Now-Playing (Locket-Dio)" : "🎵 Export Live Now-Playing Card (Locket-Dio)",
                () -> {
                    Bitmap card = LocketApexCreativeSuite.buildLiveNowPlayingCard(baseSample, "Now Playing", "Locket Aurora 2.4.1");
                    boolean ok = saveBitmapToGallery(activity, card, "LocketMusicCard_" + System.currentTimeMillis() + ".png");
                    Toast.makeText(activity,
                            ok ? (vi ? "Đã xuất Thẻ Nhạc vào Pictures/LocketAurora!" : "Exported Music Card to Gallery!")
                                    : (vi ? "Xuất thẻ thất bại" : "Export failed"),
                            Toast.LENGTH_SHORT).show();
                }));

        root.addView(makeActionButton(activity, dp, 0xFF059669,
                vi ? "🧹 Dọn Cache Rác Locket Cũ (>7 ngày, Giữ Nick & Vault)" : "🧹 Clean Stale Locket Cache (>7d, Keeps Login & Vault)",
                () -> {
                    long freed = LocketApexCreativeSuite.pruneOldLocketCache(activity.getApplicationContext(), 7);
                    String msg = vi
                            ? ("Đã dọn sạch " + (freed / 1024L) + " KB rác cache tạm (giữ nguyên đăng nhập & Vault)!")
                            : ("Cleaned " + (freed / 1024L) + " KB of stale temp cache (login & Vault preserved)!");
                    Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
                }));

        // Section 5: Wave 14 Apex Live Controls (Kelvin WB, Cinema Ratio, Grain/Vignette, Widget Radius, Archive)
        root.addView(makeSectionLabel(activity,
                vi ? "🚀 Tinh Chỉnh Trực Tiếp Wave 14 (100 Bản Vá)" : "🚀 Wave 14 Live Controls (100 Patches)", dp));

        root.addView(makeChipRow(activity, dp, new String[][]{
                {"3200", "🔥 3200K"},
                {"4600", "🎞️ 4600K"},
                {"5500", "☀️ 5500K"},
                {"7200", "❄️ 7200K"}
        }, val -> {
            int k = Integer.parseInt(val);
            LocketWave14ApexEngine.setKelvinPreset(activity.getApplicationContext(), k);
            Toast.makeText(activity,
                    vi ? ("Đã đặt Cân bằng trắng Kelvin: " + k + "K") : ("Kelvin White Balance set to " + k + "K"),
                    Toast.LENGTH_SHORT).show();
        }));

        root.addView(makeChipRow(activity, dp, new String[][]{
                {LocketWave14ApexEngine.RATIO_ANAMORPHIC, "🎬 2.39:1"},
                {LocketWave14ApexEngine.RATIO_CINEMA_16_9, "📺 16:9"},
                {LocketWave14ApexEngine.RATIO_PORTRAIT_4_5, "📱 4:5"}
        }, val -> {
            LocketWave14ApexEngine.setCinemaAspectMode(activity.getApplicationContext(), val);
            LocketGridDrawable.refreshAll();
            Toast.makeText(activity,
                    vi ? ("Khung tỉ lệ Cinema: " + val) : ("Cinema Aspect Mask: " + val),
                    Toast.LENGTH_SHORT).show();
        }));

        root.addView(makeChipRow(activity, dp, new String[][]{
                {"25", vi ? "Hạt/Vignette 25%" : "Grain/Vig 25%"},
                {"45", vi ? "Hạt/Vignette 45%" : "Grain/Vig 45%"},
                {"70", vi ? "Hạt/Vignette 70%" : "Grain/Vig 70%"}
        }, val -> {
            int pct = Integer.parseInt(val);
            LocketWave14ApexEngine.setGrainStrengthPct(activity.getApplicationContext(), pct);
            LocketWave14ApexEngine.setVignetteStrengthPct(activity.getApplicationContext(), pct);
            Toast.makeText(activity,
                    vi ? ("Độ hạt 35mm & Vignette: " + pct + "%") : ("35mm Grain & Vignette: " + pct + "%"),
                    Toast.LENGTH_SHORT).show();
        }));

        root.addView(makeChipRow(activity, dp, new String[][]{
                {"12", vi ? "Bo góc 12dp" : "Radius 12dp"},
                {"24", vi ? "Bo góc 24dp" : "Radius 24dp"},
                {"36", vi ? "Bo góc 36dp" : "Radius 36dp"}
        }, val -> {
            int r = Integer.parseInt(val);
            LocketWave14ApexEngine.setWidgetCornerRadiusDp(activity.getApplicationContext(), r);
            LocketCleanWidget.requestWidgetRefresh(activity.getApplicationContext());
            Toast.makeText(activity,
                    vi ? ("Bo góc Widget: " + r + "dp") : ("Widget Corner Radius: " + r + "dp"),
                    Toast.LENGTH_SHORT).show();
        }));

        root.addView(makeActionButton(activity, dp, 0xFFDB2777,
                vi ? "✨ Gợi Ý Chụp Ảnh Hôm Nay (Daily Prompt Spark)" : "✨ Today's Creative Photo Prompt",
                () -> {
                    int doy = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR);
                    String prompt = LocketWave14ApexEngine.getDailyPhotoPrompt(doy, vi);
                    Toast.makeText(activity, "✨ " + prompt, Toast.LENGTH_LONG).show();
                }));

        root.addView(makeActionButton(activity, dp, 0xFF0284C7,
                vi ? "📦 Xuất Gói Lưu Trữ Tháng Hiện Tại (.zip → Downloads)" : "📦 Export Monthly Moment Archive (.zip → Downloads)",
                () -> new Thread(() -> {
                    java.io.File zip = LocketWave14ApexEngine.exportMonthlyArchiveZip(activity.getApplicationContext());
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            zip != null
                                    ? (vi ? ("Đã xuất gói lưu trữ: " + zip.getName()) : ("Exported archive: " + zip.getName()))
                                    : (vi ? "Không thể xuất file .zip" : "ZIP export failed"),
                            Toast.LENGTH_LONG).show());
                }, "Wave14ZipExport").start()));

        rerender.run();

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(scroll)
                .setPositiveButton(vi ? "Đóng" : "Close", null)
                .create();
        LocketPatchesEntry.registerDialog(dialog);
        dialog.setOnDismissListener(d -> LocketPatchesEntry.unregisterDialog(dialog));
        dialog.show();
    }

    private static Bitmap buildPreviewSampleBitmap(int w, int h) {
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setShader(new LinearGradient(0, 0, w, h,
                new int[]{0xFF38BDF8, 0xFFF472B6, 0xFFFBBF24},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, bg);

        Paint sun = new Paint(Paint.ANTI_ALIAS_FLAG);
        sun.setColor(0xFFFFFEF0);
        c.drawCircle(w * 0.72f, h * 0.28f, w * 0.11f, sun);

        Paint hill = new Paint(Paint.ANTI_ALIAS_FLAG);
        hill.setColor(0xFF1E293B);
        c.drawCircle(w * 0.30f, h * 0.92f, w * 0.45f, hill);
        hill.setColor(0xFFDC2626);
        c.drawCircle(w * 0.34f, h * 0.62f, w * 0.13f, hill);
        return bmp;
    }

    private static boolean saveBitmapToGallery(Activity activity, Bitmap bmp, String fileName) {
        if (activity == null || bmp == null) return false;
        try {
            ContentResolver cr = activity.getContentResolver();
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
            cv.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            if (Build.VERSION.SDK_INT >= 29) {
                cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/LocketAurora");
            }
            Uri uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) return false;
            try (OutputStream os = cr.openOutputStream(uri)) {
                if (os == null) return false;
                return bmp.compress(Bitmap.CompressFormat.PNG, 100, os);
            }
        } catch (Throwable ignored) {
            return false;
        }
    }

    private interface ChipClick {
        void onSelect(String value);
    }

    private static TextView makeSectionLabel(Activity activity, String text, float dp) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextColor(0xFFE2E8F0);
        tv.setTextSize(13f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(0, Math.round(10 * dp), 0, Math.round(6 * dp));
        return tv;
    }

    private static View makeChipRow(Activity activity, float dp, String[][] items, ChipClick click) {
        HorizontalScrollView hsv = new HorizontalScrollView(activity);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (final String[] item : items) {
            TextView chip = new TextView(activity);
            chip.setText(item[0]);
            chip.setTextColor(Color.WHITE);
            chip.setTextSize(12f);
            chip.setTypeface(Typeface.DEFAULT_BOLD);
            chip.setPadding(Math.round(12 * dp), Math.round(7 * dp), Math.round(12 * dp), Math.round(7 * dp));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF1E293B);
            bg.setCornerRadius(16 * dp);
            bg.setStroke(Math.max(1, Math.round(dp)), 0x44FFFFFF);
            chip.setBackground(bg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = Math.round(8 * dp);
            lp.bottomMargin = Math.round(4 * dp);
            chip.setLayoutParams(lp);
            chip.setOnClickListener(v -> click.onSelect(item[1]));
            row.addView(chip);
        }
        hsv.addView(row);
        return hsv;
    }

    private static View makeActionButton(Activity activity, float dp, int bgColor, String text, Runnable action) {
        TextView btn = new TextView(activity);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(13f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(Math.round(14 * dp), Math.round(11 * dp), Math.round(14 * dp), Math.round(11 * dp));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(14 * dp);
        btn.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Math.round(8 * dp);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(v -> action.run());
        return btn;
    }
}
