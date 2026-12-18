/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketWave16ApexEngine.java
// Java / Android API 26+ / Clean-room Wave 16 Apex Studio & WebApp-Killer Engine

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.os.Environment;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Runtime engine for Locket Wave 16 Apex Studio features:
 * <ul>
 *   <li>Soft-Skin &amp; Portrait Glow Enhancer (adjustable bitmap beautification pass)</li>
 *   <li>Gradient &amp; Glass Caption Pill Studio (WebApp-style custom gradient caption builder)</li>
 *   <li>One-Tap Close-Friend Send Circles (named recipient presets)</li>
 *   <li>Smart Quick-Fill Caption Chips (Now Playing, Time, Battery, Weather)</li>
 *   <li>On This Day Offline Memory Deck (local DCIM/Locket &amp; drafts memory viewer)</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketWave16ApexEngine {

    private static final String PREFS_NAME = "locket_wave16_apex_prefs";
    private static final String KEY_PORTRAIT_INTENSITY = "portrait_glow_intensity";
    private static final String KEY_ACTIVE_CIRCLE = "active_send_circle";
    private static final String KEY_CUSTOM_CIRCLES = "custom_send_circles";

    private static final String[][] GRADIENT_PRESETS = {
            {"🌅 Sunset Peach", "#FF7E5F", "#FEB47B", "#FFFFFF"},
            {"🌌 Aurora Cyan", "#00C6FF", "#0072FF", "#FFFFFF"},
            {"🧊 Liquid Glass", "#334155", "#0F172A", "#F8FAFC"},
            {"⚡ Neon Cyber", "#F953C6", "#B91D73", "#FFFFFF"},
            {"🍵 Matcha Latte", "#56AB2F", "#A8E063", "#0F172A"},
            {"👑 Obsidian Gold", "#1E1B18", "#B45309", "#FDE68A"},
            {"🌸 Sakura Blush", "#FF9A9E", "#FECFEF", "#1E1B18"},
            {"🌙 Midnight Velvet", "#232526", "#414345", "#E2E8F0"}
    };

    private LocketWave16ApexEngine() {
    }

    private static SharedPreferences prefs(Context ctx) {
        Context c = ctx != null ? ctx.getApplicationContext() : LocketPatchesSettings.getAppContext();
        return c != null ? c.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) : null;
    }

    static int getPresetCount() {
        return GRADIENT_PRESETS.length;
    }

    private static AlertDialog.Builder newDarkDialogBuilder(Activity activity) {
        return new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert);
    }

    private static AlertDialog showDarkGlassDialog(AlertDialog dialog, Activity activity) {
        if (dialog != null && dialog.getWindow() != null && activity != null) {
            float dp = activity.getResources().getDisplayMetrics().density;
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xF211131A);
            bg.setCornerRadius(22f * dp);
            bg.setStroke(Math.max(1, Math.round(1f * dp)), 0x26FFFFFF);
            dialog.getWindow().setBackgroundDrawable(bg);
        }
        if (dialog != null) {
            dialog.show();
        }
        return dialog;
    }

    public static boolean isAnyQuickToolActive() {
        return isPortraitSkinGlowActive()
                || isGradientCaptionStudioActive()
                || isSendCirclesActive()
                || isSmartCaptionChipsActive()
                || isOnThisDayActive();
    }

    // -------------------------------------------------------------------------
    // 1. Soft-Skin & Portrait Glow Enhancer
    // -------------------------------------------------------------------------

    public static boolean isPortraitSkinGlowActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.PORTRAIT_SKIN_GLOW)
                && LocketPatchesSettings.isEnabled(LocketPatchFeature.PORTRAIT_SKIN_GLOW);
    }

    public static int getPortraitGlowIntensity() {
        SharedPreferences p = prefs(null);
        return p != null ? Math.max(0, Math.min(100, p.getInt(KEY_PORTRAIT_INTENSITY, 45))) : 45;
    }

    public static void setPortraitGlowIntensity(int pct) {
        SharedPreferences p = prefs(null);
        if (p != null) {
            p.edit().putInt(KEY_PORTRAIT_INTENSITY, Math.max(0, Math.min(100, pct))).apply();
        }
    }

    /**
     * Applies a subtle, fast portrait soft-skin + warm glow pass to {@code src} when enabled.
     * Uses downsampled bilinear soft-light blend + gentle warm exposure lift so skin tones look
     * smooth and natural without heavy latency.
     */
    public static Bitmap applyPortraitSkinGlow(Bitmap src) {
        if (src == null || src.isRecycled() || !isPortraitSkinGlowActive()) {
            return src;
        }
        return applyPortraitSkinGlowWithIntensity(src, getPortraitGlowIntensity());
    }

    static Bitmap applyPortraitSkinGlowWithIntensity(Bitmap src, int intensity) {
        if (src == null || src.isRecycled() || intensity <= 0) {
            return src;
        }
        int clamped = Math.max(0, Math.min(100, intensity));
        try {
            int w = src.getWidth();
            int h = src.getHeight();
            if (w < 16 || h < 16) {
                return src;
            }
            float strength = clamped / 100f;
            Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(out);

            ColorMatrix cm = new ColorMatrix(new float[]{
                    1f + 0.05f * strength, 0f, 0f, 0f, 6f * strength,
                    0f, 1f + 0.03f * strength, 0f, 0f, 4f * strength,
                    0f, 0f, 1f + 0.01f * strength, 0f, 2f * strength,
                    0f, 0f, 0f, 1f, 0f
            });
            Paint basePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            basePaint.setColorFilter(new ColorMatrixColorFilter(cm));
            canvas.drawBitmap(src, 0f, 0f, basePaint);

            int sw = Math.max(8, w / 8);
            int sh = Math.max(8, h / 8);
            Bitmap small = Bitmap.createScaledBitmap(src, sw, sh, true);
            Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            glowPaint.setAlpha(Math.round(70f * strength));
            canvas.drawBitmap(small, null, new Rect(0, 0, w, h), glowPaint);
            if (!small.isRecycled()) {
                small.recycle();
            }
            return out;
        } catch (Throwable ex) {
            LocketPatchesLogger.warn("Wave16Glow", "Portrait glow skipped: " + ex.getMessage());
            return src;
        }
    }

    private static Bitmap loadPreviewSampleBitmap(Context ctx) {
        try {
            List<File> recent = collectOnThisDayFiles(ctx);
            if (!recent.isEmpty()) {
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inSampleSize = 4;
                Bitmap decoded = BitmapFactory.decodeFile(recent.get(0).getAbsolutePath(), opts);
                if (decoded != null) {
                    return decoded;
                }
            }
        } catch (Throwable ignored) {
        }
        Bitmap synthetic = Bitmap.createBitmap(160, 160, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(synthetic);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new android.graphics.LinearGradient(
                0f, 0f, 160f, 160f,
                new int[]{0xFF2D1B1E, 0xFFB87B64, 0xFFF3C6A5},
                null,
                android.graphics.Shader.TileMode.CLAMP
        ));
        c.drawRect(0f, 0f, 160f, 160f, p);
        return synthetic;
    }

    public static void showPortraitGlowDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        float dp = activity.getResources().getDisplayMetrics().density;
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Math.round(20 * dp), Math.round(14 * dp), Math.round(20 * dp), Math.round(8 * dp));

        final Bitmap sampleBitmap = loadPreviewSampleBitmap(activity);
        final Bitmap[] renderedRef = {null};
        final boolean[] showOriginal = {false};

        final ImageView previewView = new ImageView(activity);
        previewView.setAdjustViewBounds(true);
        previewView.setMaxHeight(Math.round(180 * dp));
        LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        imgLp.bottomMargin = Math.round(10 * dp);
        previewView.setLayoutParams(imgLp);
        root.addView(previewView);

        final int current = getPortraitGlowIntensity();
        final TextView label = new TextView(activity);
        label.setText(LocketI18n.tr("Cường độ làm mịn & bù sáng: ", "Soft-Skin & Glow Intensity: ") + current + "%");
        label.setTextColor(0xFFF8FAFC);
        label.setTextSize(14.5f);
        root.addView(label);

        final SeekBar bar = new SeekBar(activity);
        bar.setMax(100);
        bar.setProgress(current);

        final Runnable refreshPreview = () -> {
            Bitmap prev = renderedRef[0];
            if (showOriginal[0] || bar.getProgress() <= 0) {
                previewView.setImageBitmap(sampleBitmap);
                renderedRef[0] = null;
            } else {
                Bitmap next = applyPortraitSkinGlowWithIntensity(sampleBitmap, bar.getProgress());
                previewView.setImageBitmap(next);
                renderedRef[0] = (next != sampleBitmap) ? next : null;
            }
            if (prev != null && prev != sampleBitmap && prev != renderedRef[0] && !prev.isRecycled()) {
                prev.recycle();
            }
        };
        refreshPreview.run();

        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                showOriginal[0] = false;
                label.setText(LocketI18n.tr("Cường độ làm mịn & bù sáng: ", "Soft-Skin & Glow Intensity: ") + progress + "%");
                refreshPreview.run();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        root.addView(bar);

        final TextView compareBtn = new TextView(activity);
        compareBtn.setText(LocketI18n.tr("👁️ Chạm để so sánh Ảnh Gốc / Sau chỉnh", "👁️ Tap to Compare Before / After"));
        compareBtn.setTextColor(0xFFFDE047);
        compareBtn.setTextSize(13f);
        compareBtn.setGravity(Gravity.CENTER);
        compareBtn.setPadding(Math.round(10 * dp), Math.round(8 * dp), Math.round(10 * dp), Math.round(4 * dp));
        compareBtn.setOnClickListener(v -> {
            showOriginal[0] = !showOriginal[0];
            compareBtn.setText(showOriginal[0]
                    ? LocketI18n.tr("👁️ Đang xem: ẢNH GỐC (chạm xem sau chỉnh)", "👁️ Viewing: ORIGINAL (tap for Glow)")
                    : LocketI18n.tr("👁️ Đang xem: ĐÃ LÀM ĐẸP (chạm xem gốc)", "👁️ Viewing: GLOW (tap for Original)"));
            refreshPreview.run();
        });
        root.addView(compareBtn);

        AlertDialog dialog = newDarkDialogBuilder(activity)
                .setTitle(LocketI18n.tr("Làm Đẹp Da & Bù Sáng", "Soft-Skin & Portrait Glow"))
                .setView(root)
                .setPositiveButton(LocketI18n.tr("Lưu", "Save"), (d, w) -> {
                    setPortraitGlowIntensity(bar.getProgress());
                    LocketIosViewfinderOverlay.attachOrRefresh(activity);
                    Toast.makeText(activity,
                            LocketI18n.tr("Đã lưu Portrait Glow: ", "Saved Portrait Glow: ") + bar.getProgress() + "%",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(LocketI18n.tr("Đóng", "Close"), null)
                .create();
        dialog.setOnDismissListener(d -> {
            previewView.setImageDrawable(null);
            if (renderedRef[0] != null && renderedRef[0] != sampleBitmap && !renderedRef[0].isRecycled()) {
                renderedRef[0].recycle();
            }
            if (sampleBitmap != null && !sampleBitmap.isRecycled()) {
                sampleBitmap.recycle();
            }
        });
        showDarkGlassDialog(dialog, activity);
    }

    // -------------------------------------------------------------------------
    // 2. Gradient & Glass Caption Pill Studio (WebApp-Killer)
    // -------------------------------------------------------------------------

    public static boolean isGradientCaptionStudioActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.GRADIENT_CAPTION_STUDIO)
                && LocketPatchesSettings.isEnabled(LocketPatchFeature.GRADIENT_CAPTION_STUDIO);
    }

    public static void showGradientCaptionStudioDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        float dp = activity.getResources().getDisplayMetrics().density;
        ScrollView scroll = new ScrollView(activity);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Math.round(18 * dp), Math.round(14 * dp), Math.round(18 * dp), Math.round(10 * dp));
        scroll.addView(root);

        final EditText emojiInput = new EditText(activity);
        emojiInput.setHint(LocketI18n.tr("Icon đầu dòng (vd: ✨, 💛, 🔥)", "Prefix emoji (e.g. ✨, 💛, 🔥)"));
        emojiInput.setTextColor(0xFFF8FAFC);
        emojiInput.setHintTextColor(0xFF94A3B8);
        emojiInput.setText("✨");
        root.addView(emojiInput);

        final EditText captionInput = new EditText(activity);
        captionInput.setHint(LocketI18n.tr("Nhập nội dung caption của bạn...", "Type your caption text..."));
        captionInput.setTextColor(0xFFF8FAFC);
        captionInput.setHintTextColor(0xFF94A3B8);
        root.addView(captionInput);

        final int[] selectedIdx = {0};
        final TextView previewPill = new TextView(activity);
        previewPill.setTextSize(15f);
        previewPill.setGravity(Gravity.CENTER);
        previewPill.setPadding(Math.round(16 * dp), Math.round(10 * dp), Math.round(16 * dp), Math.round(10 * dp));
        LinearLayout.LayoutParams prevLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        prevLp.topMargin = Math.round(10 * dp);
        prevLp.bottomMargin = Math.round(10 * dp);
        previewPill.setLayoutParams(prevLp);
        root.addView(previewPill);

        final Runnable updatePreview = () -> {
            String[] p = GRADIENT_PRESETS[selectedIdx[0]];
            GradientDrawable gd = new GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[]{Color.parseColor(p[1]), Color.parseColor(p[2])}
            );
            gd.setCornerRadius(24f * dp);
            previewPill.setBackground(gd);
            previewPill.setTextColor(Color.parseColor(p[3]));
            String emo = emojiInput.getText().toString().trim();
            String txt = captionInput.getText().toString().trim();
            if (txt.isEmpty()) {
                txt = p[0];
            }
            previewPill.setText((emo.isEmpty() ? "" : emo + " ") + txt);
        };
        updatePreview.run();

        for (int i = 0; i < GRADIENT_PRESETS.length; i++) {
            final int idx = i;
            String[] preset = GRADIENT_PRESETS[i];
            TextView row = new TextView(activity);
            row.setText(preset[0] + "  (" + preset[1] + " → " + preset[2] + ")");
            row.setTextColor(Color.parseColor(preset[3]));
            row.setTextSize(13.5f);
            row.setPadding(Math.round(14 * dp), Math.round(9 * dp), Math.round(14 * dp), Math.round(9 * dp));
            GradientDrawable gd = new GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[]{Color.parseColor(preset[1]), Color.parseColor(preset[2])}
            );
            gd.setCornerRadius(14f * dp);
            row.setBackground(gd);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = Math.round(6 * dp);
            row.setLayoutParams(rlp);
            row.setOnClickListener(v -> {
                selectedIdx[0] = idx;
                updatePreview.run();
            });
            root.addView(row);
        }

        showDarkGlassDialog(newDarkDialogBuilder(activity)
                .setTitle(LocketI18n.tr("Studio Khung Caption Gradient", "Gradient & Glass Caption Studio"))
                .setView(scroll)
                .setPositiveButton(LocketI18n.tr("Thêm vào Locket & Chép", "Add to Locket & Copy"), (d, w) -> {
                    String emo = emojiInput.getText().toString().trim();
                    String txt = captionInput.getText().toString().trim();
                    if (txt.isEmpty()) {
                        txt = LocketI18n.tr("Chút vibe hôm nay", "Today's vibe");
                    }
                    String[] p = GRADIENT_PRESETS[selectedIdx[0]];
                    String entry = (emo.isEmpty() ? "✨" : emo) + "|" + txt + "|" + p[1] + "|" + p[2] + "|" + p[3];
                    String existing = LocketPatchesSettings.getCustomCaptionsSpec();
                    String updated = TextUtils.isEmpty(existing) ? entry : (existing + "\n" + entry);
                    LocketPatchesSettings.setCustomCaptionsSpec(activity, updated);
                    String fullText = (emo.isEmpty() ? "" : emo + " ") + txt;
                    injectOrCopyCaption(activity, fullText);
                })
                .setNegativeButton(LocketI18n.tr("Đóng", "Close"), null)
                .create(), activity);
    }

    // -------------------------------------------------------------------------
    // 3. One-Tap Close-Friend Send Circles
    // -------------------------------------------------------------------------

    public static boolean isSendCirclesActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.SEND_CIRCLES_PRESETS)
                && LocketPatchesSettings.isEnabled(LocketPatchFeature.SEND_CIRCLES_PRESETS);
    }

    public static String getActiveSendCircle() {
        SharedPreferences p = prefs(null);
        return p != null ? p.getString(KEY_ACTIVE_CIRCLE, "") : "";
    }

    public static void setActiveSendCircle(String circleSpec) {
        SharedPreferences p = prefs(null);
        if (p != null) {
            p.edit().putString(KEY_ACTIVE_CIRCLE, circleSpec != null ? circleSpec : "").apply();
        }
    }

    public static List<String> getSavedCircles() {
        SharedPreferences p = prefs(null);
        String raw = p != null ? p.getString(KEY_CUSTOM_CIRCLES, "") : "";
        List<String> out = new ArrayList<>();
        if (TextUtils.isEmpty(raw)) {
            out.add("❤️ Người yêu | (Chạm để thêm tên)");
            out.add("🔥 Hội bạn thân | (Chạm để thêm tên)");
            out.add("🏠 Gia đình | (Chạm để thêm tên)");
            return out;
        }
        for (String line : raw.split("\n")) {
            if (!line.trim().isEmpty()) {
                out.add(line.trim());
            }
        }
        return out;
    }

    public static void saveCircles(List<String> circles) {
        SharedPreferences p = prefs(null);
        if (p != null) {
            p.edit().putString(KEY_CUSTOM_CIRCLES, TextUtils.join("\n", circles)).apply();
        }
    }

    public static void showSendCirclesDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        final List<String> circles = getSavedCircles();
        String[] labels = circles.toArray(new String[0]);
        showDarkGlassDialog(newDarkDialogBuilder(activity)
                .setTitle(LocketI18n.tr("Nhóm Gửi Nhanh 1 Chạm", "One-Tap Send Circles"))
                .setItems(labels, (d, which) -> {
                    String chosen = circles.get(which);
                    setActiveSendCircle(chosen);
                    int matched = tryAutoTapCircleNames(activity, chosen);
                    Toast.makeText(activity,
                            matched > 0
                                    ? LocketI18n.tr("Đã chọn nhanh " + matched + " bạn trong nhóm!", "Auto-selected " + matched + " friends!")
                                    : LocketI18n.tr("Đã kích hoạt nhóm: ", "Active circle: ") + chosen.split("\\|")[0].trim(),
                            Toast.LENGTH_SHORT).show();
                })
                .setPositiveButton(LocketI18n.tr("+ Thêm nhóm mới", "+ Add Circle"), (d, w) -> showAddCircleDialog(activity))
                .setNeutralButton(LocketI18n.tr("Đặt lại nhóm", "Reset Circles"), (d, w) -> {
                    SharedPreferences p = prefs(activity);
                    if (p != null) {
                        p.edit().remove(KEY_CUSTOM_CIRCLES).remove(KEY_ACTIVE_CIRCLE).apply();
                    }
                    Toast.makeText(activity,
                            LocketI18n.tr("Đã đặt lại danh sách nhóm mặc định", "Reset send circles to defaults"),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(LocketI18n.tr("Đóng", "Close"), null)
                .create(), activity);
    }

    private static void showAddCircleDialog(final Activity activity) {
        float dp = activity.getResources().getDisplayMetrics().density;
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(Math.round(18 * dp), Math.round(12 * dp), Math.round(18 * dp), Math.round(6 * dp));

        final EditText nameInput = new EditText(activity);
        nameInput.setHint(LocketI18n.tr("Tên nhóm (vd: 🔥 Team Đi Phượt)", "Circle name (e.g. 🔥 Squad)"));
        nameInput.setTextColor(0xFFF8FAFC);
        nameInput.setHintTextColor(0xFF94A3B8);
        box.addView(nameInput);

        final EditText membersInput = new EditText(activity);
        membersInput.setHint(LocketI18n.tr("Tên bạn bè cách nhau dấu phẩy", "Friend names separated by commas"));
        membersInput.setTextColor(0xFFF8FAFC);
        membersInput.setHintTextColor(0xFF94A3B8);
        box.addView(membersInput);

        showDarkGlassDialog(newDarkDialogBuilder(activity)
                .setTitle(LocketI18n.tr("Tạo Nhóm Gửi Nhanh", "Create Send Circle"))
                .setView(box)
                .setPositiveButton(LocketI18n.tr("Lưu nhóm", "Save"), (d, w) -> {
                    String n = nameInput.getText().toString().trim();
                    String m = membersInput.getText().toString().trim();
                    if (!n.isEmpty()) {
                        List<String> list = getSavedCircles();
                        list.add(n + " | " + (m.isEmpty() ? "All" : m));
                        saveCircles(list);
                        Toast.makeText(activity, LocketI18n.tr("Đã lưu nhóm: ", "Saved circle: ") + n, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(LocketI18n.tr("Hủy", "Cancel"), null)
                .create(), activity);
    }

    private static int tryAutoTapCircleNames(Activity activity, String circleSpec) {
        if (activity == null || activity.getWindow() == null || !circleSpec.contains("|")) {
            return 0;
        }
        String rhs = circleSpec.substring(circleSpec.indexOf('|') + 1).trim();
        if (rhs.isEmpty() || rhs.startsWith("(")) {
            return 0;
        }
        List<String> targets = new ArrayList<>();
        for (String s : rhs.split(",")) {
            String t = s.trim().toLowerCase(Locale.ROOT);
            if (!t.isEmpty()) {
                targets.add(t);
            }
        }
        if (targets.isEmpty()) {
            return 0;
        }
        int[] clicks = {0};
        walkAndClickMatches(activity.getWindow().getDecorView(), targets, clicks);
        return clicks[0];
    }

    private static void walkAndClickMatches(View v, List<String> targets, int[] clicks) {
        if (v == null) {
            return;
        }
        CharSequence label = null;
        if (v instanceof TextView) {
            label = ((TextView) v).getText();
        } else if (v.getContentDescription() != null) {
            label = v.getContentDescription();
        }
        if (label != null && label.length() > 0) {
            String lower = label.toString().toLowerCase(Locale.ROOT);
            for (String t : targets) {
                if (lower.contains(t)) {
                    View clickable = findClickableAncestor(v);
                    if (clickable != null) {
                        clickable.performClick();
                        clicks[0]++;
                    }
                    break;
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                walkAndClickMatches(vg.getChildAt(i), targets, clicks);
            }
        }
    }

    private static View findClickableAncestor(View v) {
        View cur = v;
        for (int depth = 0; cur != null && depth < 5; depth++) {
            if (cur.isClickable()) {
                return cur;
            }
            cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // 4. Smart Quick-Fill Caption Chips
    // -------------------------------------------------------------------------

    public static boolean isSmartCaptionChipsActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.SMART_CAPTION_CHIPS)
                && LocketPatchesSettings.isEnabled(LocketPatchFeature.SMART_CAPTION_CHIPS);
    }

    public static void showSmartChipsDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Date now = LocketWave15NativeEngine.resolveEffectiveDate(new Date());
        String timeStr = new SimpleDateFormat("HH:mm · dd/MM/yyyy", Locale.getDefault()).format(now);
        int batteryPct = readBatteryPercent(activity);
        String musicChip = buildNowPlayingChip(activity);

        final String[] chips = {
                "🕒 " + timeStr,
                "🔋 " + batteryPct + "%",
                musicChip,
                "📍 " + LocketI18n.tr("Đang chill tại thành phố", "Chilling in the city"),
                "✨ " + LocketI18n.tr("Khoảnh khắc hôm nay", "Moment of the day")
        };

        showDarkGlassDialog(newDarkDialogBuilder(activity)
                .setTitle(LocketI18n.tr("Chip Chèn Nhanh Caption", "Smart Quick-Fill Chips"))
                .setItems(chips, (d, which) -> injectOrCopyCaption(activity, chips[which]))
                .setNegativeButton(LocketI18n.tr("Đóng", "Close"), null)
                .create(), activity);
    }

    private static int readBatteryPercent(Context ctx) {
        try {
            Intent batt = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (batt != null) {
                int level = batt.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = batt.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                if (level >= 0 && scale > 0) {
                    return Math.round((level * 100f) / scale);
                }
            }
        } catch (Throwable ignored) {
        }
        return 100;
    }

    private static String buildNowPlayingChip(Context ctx) {
        try {
            LocketLiveMusicReader.LiveTrack track = LocketLiveMusicReader.peekLocalLiveTrack(ctx);
            if (track != null && !TextUtils.isEmpty(track.title)) {
                return "🎵 " + track.title + (TextUtils.isEmpty(track.artist) ? "" : " — " + track.artist);
            }
        } catch (Throwable ignored) {
        }
        return "🎵 " + LocketI18n.tr("Đang nghe nhạc chill", "Listening to music");
    }

    private static void injectOrCopyCaption(Activity activity, String text) {
        if (activity == null || TextUtils.isEmpty(text)) {
            return;
        }
        EditText target = findVisibleEditText(activity.getWindow() != null ? activity.getWindow().getDecorView() : null);
        if (target != null) {
            target.setText(text);
            target.setSelection(text.length());
            Toast.makeText(activity, LocketI18n.tr("Đã chèn: ", "Inserted: ") + text, Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("LocketCaption", text));
            }
        } catch (Throwable ignored) {
        }
        Toast.makeText(activity, LocketI18n.tr("Đã chép vào clipboard: ", "Copied to clipboard: ") + text, Toast.LENGTH_SHORT).show();
    }

    private static EditText findVisibleEditText(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) {
            return null;
        }
        if (v instanceof EditText && v.isEnabled()) {
            return (EditText) v;
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                EditText found = findVisibleEditText(vg.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // 5. On This Day Offline Memory Deck
    // -------------------------------------------------------------------------

    public static boolean isOnThisDayActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.ON_THIS_DAY_MEMORIES)
                && LocketPatchesSettings.isEnabled(LocketPatchFeature.ON_THIS_DAY_MEMORIES);
    }

    public static void showOnThisDayDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        List<File> matches = collectOnThisDayFiles(activity);
        float dp = activity.getResources().getDisplayMetrics().density;
        ScrollView scroll = new ScrollView(activity);
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(Math.round(16 * dp), Math.round(12 * dp), Math.round(16 * dp), Math.round(12 * dp));
        scroll.addView(container);

        if (matches.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setText(LocketI18n.tr(
                    "Chưa tìm thấy ảnh Locket lưu cục bộ trong DCIM/Locket. Hãy bật 'Tự động lưu ảnh gửi' để tích lũy kỷ niệm offline!",
                    "No local Locket photos found in DCIM/Locket yet. Enable Auto-Save Sent Moments to build your offline Memory Deck!"
            ));
            empty.setTextColor(0xFFE2E8F0);
            empty.setTextSize(14f);
            container.addView(empty);
        } else {
            SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            int shown = 0;
            for (File f : matches) {
                if (shown >= 8) {
                    break;
                }
                TextView dateTv = new TextView(activity);
                dateTv.setText("🗓️ " + fmt.format(new Date(f.lastModified())) + " · " + f.getName());
                dateTv.setTextColor(0xFFFDE047);
                dateTv.setTextSize(13f);
                dateTv.setPadding(0, Math.round(8 * dp), 0, Math.round(4 * dp));
                container.addView(dateTv);

                try {
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inSampleSize = 4;
                    Bitmap thumb = BitmapFactory.decodeFile(f.getAbsolutePath(), opts);
                    if (thumb != null) {
                        ImageView iv = new ImageView(activity);
                        iv.setImageBitmap(thumb);
                        iv.setAdjustViewBounds(true);
                        iv.setMaxHeight(Math.round(220 * dp));
                        iv.setOnClickListener(v -> {
                            Toast.makeText(activity,
                                    LocketI18n.tr("Mở thư viện để đăng lại kỷ niệm: ", "Opening picker to re-post: ") + f.getName(),
                                    Toast.LENGTH_SHORT).show();
                            LocketGalleryPhotoUploader.openPhotoPicker(activity);
                        });
                        container.addView(iv);
                    }
                } catch (Throwable ignored) {
                }
                shown++;
            }
        }

        showDarkGlassDialog(newDarkDialogBuilder(activity)
                .setTitle(LocketI18n.tr("Kỷ Niệm Ngày Này (Offline)", "On This Day Memories (Offline)"))
                .setView(scroll)
                .setNegativeButton(LocketI18n.tr("Đóng", "Close"), null)
                .create(), activity);
    }

    private static List<File> collectOnThisDayFiles(Context ctx) {
        List<File> exactDay = new ArrayList<>();
        List<File> fallback = new ArrayList<>();
        Calendar today = Calendar.getInstance();
        int targetDay = today.get(Calendar.DAY_OF_MONTH);
        int targetMonth = today.get(Calendar.MONTH);
        int targetYear = today.get(Calendar.YEAR);

        List<File> dirs = new ArrayList<>();
        try {
            File dcim = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM);
            if (dcim != null) {
                dirs.add(new File(dcim, "Locket"));
            }
            if (ctx != null && ctx.getFilesDir() != null) {
                dirs.add(new File(ctx.getFilesDir(), "zaxor_drafts"));
            }
        } catch (Throwable ignored) {
        }

        Calendar cal = Calendar.getInstance();
        for (File dir : dirs) {
            if (dir == null || !dir.isDirectory()) {
                continue;
            }
            File[] files = dir.listFiles();
            if (files == null) {
                continue;
            }
            Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
            for (File f : files) {
                if (!f.isFile()) {
                    continue;
                }
                String lower = f.getName().toLowerCase(Locale.ROOT);
                if (!lower.endsWith(".jpg") && !lower.endsWith(".jpeg") && !lower.endsWith(".png") && !lower.endsWith(".webp")) {
                    continue;
                }
                cal.setTimeInMillis(f.lastModified());
                boolean sameDay = cal.get(Calendar.DAY_OF_MONTH) == targetDay
                        && (cal.get(Calendar.MONTH) != targetMonth || cal.get(Calendar.YEAR) != targetYear);
                if (sameDay) {
                    exactDay.add(f);
                } else if (fallback.size() < 8) {
                    fallback.add(f);
                }
            }
        }
        return !exactDay.isEmpty() ? exactDay : fallback;
    }

    // -------------------------------------------------------------------------
    // Unified Quick-Launcher Sheet for Viewfinder Strip
    // -------------------------------------------------------------------------

    public static void showQuickApexToolsSheet(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        final List<String> labels = new ArrayList<>();
        final List<Runnable> actions = new ArrayList<>();

        if (LocketPatchesSettings.isApplied(LocketPatchFeature.PORTRAIT_SKIN_GLOW)) {
            labels.add(LocketI18n.tr("✨ Làm đẹp da & Bù sáng (" + getPortraitGlowIntensity() + "%)",
                    "✨ Soft-Skin & Portrait Glow (" + getPortraitGlowIntensity() + "%)"));
            actions.add(() -> showPortraitGlowDialog(activity));
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.GRADIENT_CAPTION_STUDIO)) {
            labels.add(LocketI18n.tr("🎨 Studio Khung Caption Gradient", "🎨 Gradient & Glass Caption Studio"));
            actions.add(() -> showGradientCaptionStudioDialog(activity));
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.SEND_CIRCLES_PRESETS)) {
            labels.add(LocketI18n.tr("👥 Nhóm Gửi Nhanh 1 Chạm", "👥 One-Tap Send Circles"));
            actions.add(() -> showSendCirclesDialog(activity));
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.SMART_CAPTION_CHIPS)) {
            labels.add(LocketI18n.tr("⚡ Chip Chèn Nhanh (Nhạc / Giờ / Pin)", "⚡ Smart Quick-Fill Chips"));
            actions.add(() -> showSmartChipsDialog(activity));
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.ON_THIS_DAY_MEMORIES)) {
            labels.add(LocketI18n.tr("🗓️ Kỷ Niệm Ngày Này (Offline)", "🗓️ On This Day Memories"));
            actions.add(() -> showOnThisDayDialog(activity));
        }
        if (labels.isEmpty()) {
            LocketApexCreativeStudioDialog.show(activity);
            return;
        }

        showDarkGlassDialog(newDarkDialogBuilder(activity)
                .setTitle(LocketI18n.tr("Bộ Công Cụ Locket", "Locket Quick Tools"))
                .setItems(labels.toArray(new String[0]), (d, which) -> actions.get(which).run())
                .setNegativeButton(LocketI18n.tr("Đóng", "Close"), null)
                .create(), activity);
    }
}
