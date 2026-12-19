/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketStudioSheets.java
// Java / Android API 26+ / Independent interactive tuning studios (Camera/Media, Flag Lab, Caption Packs, Profile Import)

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public final class LocketStudioSheets {

    private static final String[] CAPTION_PRESETS_VI = {
            "Chilling nhẹ cuối ngày ✨",
            "Góc quen quen, tâm trạng mới 🌙",
            "Đi trốn deadline một xíu ☕",
            "Hôm nay trời đẹp quá trời 🌤️",
            "Đang nghe nhạc cực chill 🎧",
            "Lưu lại khoảnh khắc này 📸"
    };

    private static final String[] CAPTION_PRESETS_EN = {
            "Golden hour check-in ✨",
            "Late night vibes 🌙",
            "Coffee break mode ☕",
            "Captured on 35mm feel 📸",
            "Currently vibing 🎧",
            "Small moment, big memory 🌤️"
    };

    private LocketStudioSheets() {}

    public static void showProTuningDialog(final Activity activity, final Runnable onSaved) {
        if (activity == null || activity.isFinishing()) return;
        final boolean vi = LocketSettings.isVietnamese();

        ScrollView scroll = new ScrollView(activity);
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (18 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);
        scroll.addView(box);

        final EditText jpegIn = addField(activity, box,
                vi ? "Chất lượng JPEG (75–100%)" : "JPEG Upload Quality (75–100%)",
                String.valueOf(LocketSettings.getJpegQualityPct()),
                InputType.TYPE_CLASS_NUMBER);
        final EditText zoomIn = addField(activity, box,
                vi ? "Các mốc Zoom CameraX (vd: 0.5,1,2,3,5)" : "CameraX Zoom Stops (e.g. 0.5,1,2,3,5)",
                LocketSettings.getZoomStops(),
                InputType.TYPE_CLASS_TEXT);
        final EditText filmIn = addField(activity, box,
                vi ? "Bộ lọc phim (classic/cinestill/pastel/noir/sunset)" : "Film Preset (classic/cinestill/pastel/noir/sunset)",
                LocketSettings.getFilmPreset(),
                InputType.TYPE_CLASS_TEXT);
        final EditText reactIn = addField(activity, box,
                vi ? "Thanh cảm xúc nhanh (cách nhau dấu phẩy)" : "Quick Reactions (comma-separated)",
                LocketSettings.getQuickReactions(),
                InputType.TYPE_CLASS_TEXT);
        final EditText accentIn = addField(activity, box,
                vi ? "Màu nhấn HEX (vd: #FFB800)" : "Accent Color HEX (e.g. #FFB800)",
                LocketSettings.getAccentHex(),
                InputType.TYPE_CLASS_TEXT);
        final EditText fontIn = addField(activity, box,
                vi ? "Tỷ lệ cỡ chữ (80–140%)" : "Font Scale (80–140%)",
                String.valueOf(LocketSettings.getFontScalePct()),
                InputType.TYPE_CLASS_NUMBER);
        final EditText hzIn = addField(activity, box,
                vi ? "Tần số quét ưu tiên (60/90/120 Hz)" : "Preferred Refresh Rate (60/90/120 Hz)",
                String.valueOf(LocketSettings.getPreferredRefreshHz()),
                InputType.TYPE_CLASS_NUMBER);
        final EditText widgetIn = addField(activity, box,
                vi ? "Nhịp làm mới Widget tối thiểu (15–240 phút)" : "Widget Min Refresh Interval (15–240 min)",
                String.valueOf(LocketSettings.getWidgetIntervalMinutes()),
                InputType.TYPE_CLASS_NUMBER);
        final EditText dndIn = addField(activity, box,
                vi ? "Giờ im lặng DND (vd: 23-7)" : "Quiet DND Hours (e.g. 23-7)",
                LocketSettings.getDndStartHour() + "-" + LocketSettings.getDndEndHour(),
                InputType.TYPE_CLASS_TEXT);

        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Tinh chỉnh Chuyên sâu Locket" : "Locket Pro Tuning Studio")
                .setView(scroll)
                .setPositiveButton(vi ? "Lưu" : "Save", (d, w) -> {
                    LocketSettings.setJpegQualityPct(parseIntSafe(jpegIn.getText().toString(), 92));
                    LocketSettings.setZoomStops(zoomIn.getText().toString());
                    LocketSettings.setFilmPreset(filmIn.getText().toString());
                    LocketSettings.setQuickReactions(reactIn.getText().toString());
                    LocketSettings.setAccentHex(accentIn.getText().toString());
                    LocketSettings.setFontScalePct(parseIntSafe(fontIn.getText().toString(), 100));
                    LocketSettings.setPreferredRefreshHz(parseIntSafe(hzIn.getText().toString(), 120));
                    LocketSettings.setWidgetIntervalMinutes(parseIntSafe(widgetIn.getText().toString(), 30));
                    String[] parts = dndIn.getText().toString().trim().split("-");
                    if (parts.length == 2) {
                        LocketSettings.setDndWindow(parseIntSafe(parts[0], 23), parseIntSafe(parts[1], 7));
                    }
                    LocketRuntime.applyWindowPreferences(activity);
                    Toast.makeText(activity,
                            vi ? "Đã lưu cấu hình tinh chỉnh!" : "Saved Pro Tuning settings!",
                            Toast.LENGTH_SHORT).show();
                    if (onSaved != null) onSaved.run();
                })
                .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                .show();
    }

    public static void showFlagLabDialog(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        final boolean vi = LocketSettings.isVietnamese();
        Map<String, String> existing = LocketSettings.getRemoteFlagOverrides();

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (18 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);

        TextView summary = new TextView(activity);
        summary.setText((vi ? "Cờ đang ghi đè: " : "Active overrides: ") + existing.size());
        box.addView(summary);

        final EditText keyIn = addField(activity, box,
                vi ? "Tên cờ Remote Config" : "Remote Config Key",
                "",
                InputType.TYPE_CLASS_TEXT);
        final EditText valIn = addField(activity, box,
                vi ? "Giá trị (true/false hoặc chuỗi; để trống để xóa)" : "Value (true/false/string; blank removes)",
                "true",
                InputType.TYPE_CLASS_TEXT);

        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Phòng thí nghiệm Cờ cấu hình" : "Locket Live Flag Lab")
                .setView(box)
                .setPositiveButton(vi ? "Áp dụng" : "Apply", (d, w) -> {
                    String k = keyIn.getText().toString().trim();
                    String v = valIn.getText().toString().trim();
                    if (!k.isEmpty()) {
                        LocketSettings.setRemoteFlagOverride(k, v.isEmpty() ? null : v);
                        Toast.makeText(activity,
                                vi ? ("Đã cập nhật cờ: " + k) : ("Updated flag: " + k),
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    public static void showCaptionPacksDialog(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        final boolean vi = LocketSettings.isVietnamese();
        String now = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        String[] base = vi ? CAPTION_PRESETS_VI : CAPTION_PRESETS_EN;
        final String[] items = new String[base.length + 1];
        items[0] = "◷ " + now;
        System.arraycopy(base, 0, items, 1, base.length);

        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Kho Chú thích & Giờ chính xác" : "Caption Packs & Exact Timestamp")
                .setItems(items, (d, which) -> {
                    try {
                        ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("locket_caption", items[which]));
                            Toast.makeText(activity,
                                    vi ? ("Đã sao chép: " + items[which]) : ("Copied: " + items[which]),
                                    Toast.LENGTH_SHORT).show();
                        }
                    } catch (Throwable ignored) {
                    }
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    public static void showImportProfileDialog(final Activity activity, final Runnable onImported) {
        if (activity == null || activity.isFinishing()) return;
        final boolean vi = LocketSettings.isVietnamese();
        final EditText input = new EditText(activity);
        input.setHint(vi ? "Dán JSON .kxprof tại đây..." : "Paste .kxprof JSON here...");
        input.setMinLines(4);

        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Nhập cấu hình .kxprof" : "Import .kxprof Profile")
                .setView(input)
                .setPositiveButton(vi ? "Nhập" : "Import", (d, w) -> {
                    boolean ok = LocketSettings.importProfileJson(input.getText().toString());
                    Toast.makeText(activity,
                            ok ? (vi ? "Đã nhập cấu hình thành công!" : "Imported profile successfully!")
                                    : (vi ? "JSON không hợp lệ!" : "Invalid profile JSON!"),
                            Toast.LENGTH_SHORT).show();
                    if (ok && onImported != null) onImported.run();
                })
                .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                .show();
    }

    private static EditText addField(Context ctx, LinearLayout parent, String label, String initial, int inputType) {
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextSize(12.5f);
        parent.addView(tv);

        EditText et = new EditText(ctx);
        et.setText(initial);
        et.setInputType(inputType);
        parent.addView(et);
        return et;
    }

    private static int parseIntSafe(String raw, int fallback) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (Throwable ignored) {
            return fallback;
        }
    }
}
