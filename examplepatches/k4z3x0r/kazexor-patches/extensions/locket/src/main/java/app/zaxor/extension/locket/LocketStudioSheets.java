/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketStudioSheets.java
// Java / Android API 26+ / interactive tuning studios (Camera/Media, Flag Lab, Caption Packs, Profile Import)

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.InputType;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import app.zaxor.aurora.AuroraI18n;

public final class LocketStudioSheets {

    private static final String[] CAPTION_PRESETS_VI = {
            "Chilling nhẹ cuối ngày ✨",
            "Góc quen quen, tâm trạng mới 🌙",
            "Đi trốn deadline một xíu ☕",
            "Hôm nay trời đẹp quá trời 🌤️",
            "Đang nghe nhạc cực chill 🎧",
            "Lưu lại khoảnh khắc này 📸",
            "Tết này, gom nắng đầy tay 🧧", "Trăng rằm, bánh ngọt và tụi mình 🥮", "Một mùa hè thật xanh 🌿",
            "Cà phê sáng tỉnh táo cả ngày ☕",
            "Đêm nay thành phố lên đèn 🌃",
            "Vui vẻ không quạu nha 😄",
            "Nhỏ thôi mà thương nhiều 💛",
            "Giáng sinh an lành ấm áp 🎄",
            "Cuối tuần nạp lại năng lượng 🔋",
            "Một ngày bình yên đến lạ 🍃",
            "Ăn ngon ngủ kỹ là chân ái 🍜",
            "Chụp vội một tấm gửi bạn nè 👋"
    };

    private static final String[] CAPTION_PRESETS_EN = {
            "Golden hour check-in ✨",
            "Late night vibes 🌙",
            "Coffee break mode ☕",
            "Captured on 35mm feel 📸",
            "Currently vibing 🎧",
            "Small moment, big memory 🌤️",
            "New year, familiar faces 🧧", "Mooncakes under a full moon 🥮", "A little more summer 🌿"
    };

    private LocketStudioSheets() {}

    private static CheckBox displayChoice(LinearLayout box, LocketSettings.DisplayOption option, String label) {
        CheckBox choice = new CheckBox(box.getContext());
        choice.setText(label);
        choice.setChecked(option.selected());
        box.addView(choice);
        return choice;
    }

    public static void showProTuningDialog(final Activity activity, final Runnable onSaved) {
        if (activity == null || activity.isFinishing() || !LocketSettings.hasProTuning()) return;
        final boolean vi = LocketSettings.isVietnamese();

        ScrollView scroll = new ScrollView(activity);
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (18 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);
        scroll.addView(box);

        final EditText jpegIn = !LocketSettings.isApplied(LocketPatchFeature.HQ_MEDIA) ? null
                : addField(activity, box,
                vi ? "Chất lượng JPEG (75–100%)" : "JPEG Upload Quality (75–100%)",
                String.valueOf(LocketSettings.getJpegQualityPct()),
                InputType.TYPE_CLASS_NUMBER);
        final EditText fontIn = !LocketSettings.isApplied(LocketPatchFeature.CUSTOM_FONT) ? null
                : addField(activity, box,
                vi ? "Tỷ lệ cỡ chữ (80–140%)" : "Font Scale (80–140%)",
                String.valueOf(LocketSettings.getFontScalePct()),
                InputType.TYPE_CLASS_NUMBER);
        final EditText densityIn = !LocketSettings.isApplied(LocketPatchFeature.CUSTOM_FONT) ? null
                : addField(activity, box,
                vi ? "Mật độ giao diện / DPI (75–115%)" : "Compact UI Density / DPI (75–115%)",
                String.valueOf(LocketSettings.getCompactDensityPct()),
                InputType.TYPE_CLASS_NUMBER);
        final boolean display = LocketSettings.isApplied(LocketPatchFeature.REFRESH_AWAKE);
        final CheckBox rate = !display ? null : displayChoice(box, LocketSettings.DisplayOption.RATE,
                AuroraI18n.localize("Request a refresh rate", "Yêu cầu tần số quét"));
        final EditText hzIn = !display ? null
                : addField(activity, box,
                vi ? "Tần số quét ưu tiên (60/90/120 Hz)" : "Preferred Refresh Rate (60/90/120 Hz)",
                String.valueOf(LocketSettings.getPreferredRefreshHz()),
                InputType.TYPE_CLASS_NUMBER);
        final CheckBox awake = !display ? null : displayChoice(box, LocketSettings.DisplayOption.AWAKE,
                AuroraI18n.localize("Keep screen on", "Giữ màn hình sáng"));
        final CheckBox mute = !display ? null : displayChoice(box, LocketSettings.DisplayOption.MUTE,
                AuroraI18n.localize("Mute touch feedback", "Tắt rung khi chạm"));
        if (display) {
            hzIn.setEnabled(rate.isChecked());
            rate.setOnCheckedChangeListener((button, checked) -> hzIn.setEnabled(checked));
        }
        final EditText widgetIn = !LocketSettings.isApplied(LocketPatchFeature.WIDGET_BATTERY) ? null
                : addField(activity, box, AuroraI18n.localize(
                        "Widget interval in battery saver (15–240 min)",
                        "Khoảng cập nhật tiện ích khi tiết kiệm pin (15–240 phút)"),
                String.valueOf(LocketSettings.getWidgetIntervalMinutes()), InputType.TYPE_CLASS_NUMBER);
        final EditText dndIn = !LocketSettings.isApplied(LocketPatchFeature.FRIEND_DND) ? null
                : addField(activity, box,
                vi ? "Giờ im lặng DND (vd: 23-7)" : "Quiet DND Hours (e.g. 23-7)",
                LocketSettings.getDndStartHour() + "-" + LocketSettings.getDndEndHour(),
                InputType.TYPE_CLASS_TEXT);

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(vi ? "Tinh chỉnh Chuyên sâu Locket" : "Locket Pro Tuning Studio")
                .setView(scroll)
                .setNeutralButton(vi ? "Sinh nhật bạn bè" : "Birthdays", (d, w) -> showBirthdayTrackerDialog(activity))
                .setPositiveButton(vi ? "Lưu" : "Save", null)
                .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                .show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            int hz = display && rate.isChecked() ? parseIntSafe(hzIn.getText().toString(), -1) : 0;
            if (display && rate.isChecked() && hz != 60 && hz != 90 && hz != 120) {
                hzIn.setError(AuroraI18n.localize("Choose 60, 90 or 120 Hz", "Chọn 60, 90 hoặc 120 Hz"));
                hzIn.requestFocus();
                return;
            }
            int start = -1, end = -1;
            if (dndIn != null) {
                String[] parts = dndIn.getText().toString().trim().split("-", -1);
                if (parts.length == 2) {
                    start = parseIntSafe(parts[0].trim(), -1);
                    end = parseIntSafe(parts[1].trim(), -1);
                }
                if (start < 0 || start > 23 || end < 0 || end > 23) {
                    dndIn.setError(AuroraI18n.localize("Use hours from 0 to 23, e.g. 23-7",
                            "Nhập hai giờ từ 0 đến 23, ví dụ 23-7"));
                    dndIn.requestFocus();
                    return;
                }
            }
            if (widgetIn != null) {
                int minutes = parseIntSafe(widgetIn.getText().toString(), -1);
                if (minutes < 15 || minutes > 240) {
                    widgetIn.setError(AuroraI18n.localize("Enter 15–240 minutes", "Nhập từ 15 đến 240 phút"));
                    widgetIn.requestFocus();
                    return;
                }
                LocketSettings.setWidgetIntervalMinutes(minutes);
            }
            if (jpegIn != null) {
                LocketSettings.setJpegQualityPct(parseIntSafe(jpegIn.getText().toString(), LocketSettings.getJpegQualityPct()));
            }
            if (fontIn != null) {
                LocketSettings.setFontScalePct(parseIntSafe(fontIn.getText().toString(), LocketSettings.getFontScalePct()));
            }
            if (densityIn != null) {
                LocketSettings.setCompactDensityPct(parseIntSafe(densityIn.getText().toString(), LocketSettings.getCompactDensityPct()));
            }
            if (display) {
                LocketSettings.DisplayOption.RATE.select(rate.isChecked());
                LocketSettings.DisplayOption.AWAKE.select(awake.isChecked());
                LocketSettings.DisplayOption.MUTE.select(mute.isChecked());
                if (rate.isChecked()) LocketSettings.setPreferredRefreshHz(hz);
            }
            if (dndIn != null) LocketSettings.setDndWindow(start, end);
            LocketRuntime.applyWindowPreferences(activity);
            Toast.makeText(activity,
                    vi ? "Đã lưu cấu hình tinh chỉnh!" : "Saved Pro Tuning settings!",
                    Toast.LENGTH_SHORT).show();
            dialog.dismiss();
            if (onSaved != null) onSaved.run();
        });
    }

    static void showWidgetImageStyle(Activity activity, Runnable onSaved) {
        if (!LocketSettings.isActive(LocketPatchFeature.WIDGET_IMAGE_STYLE)) return;
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        EditText radius = addField(activity, box,
                AuroraI18n.localize("Corner radius (0–25% of the short side)", "Bán kính góc (0–25% cạnh ngắn)"),
                String.valueOf(LocketWidgetImageStyle.radiusPercent()), InputType.TYPE_CLASS_NUMBER);
        EditText dim = addField(activity, box,
                AuroraI18n.localize("Dimming from 22:00 to 07:00 (0–75%)", "Giảm sáng từ 22:00 đến 07:00 (0–75%)"),
                String.valueOf(LocketWidgetImageStyle.dimPercent()), InputType.TYPE_CLASS_NUMBER);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(LocketPatchFeature.WIDGET_IMAGE_STYLE.getTitle())
                .setView(box).setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(AuroraI18n.localize("Save", "Lưu"), null).show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (!LocketSettings.isActive(LocketPatchFeature.WIDGET_IMAGE_STYLE)) {
                dialog.dismiss();
                return;
            }
            int corners = parseWidgetStylePercent(radius, 25);
            int brightness = parseWidgetStylePercent(dim, 75);
            if (corners < 0 || brightness < 0) return;
            LocketWidgetImageStyle.setRadiusPercent(corners);
            LocketWidgetImageStyle.setDimPercent(brightness);
            dialog.dismiss();
            onSaved.run();
        });
    }

    static void showZoomStops(Activity activity, Runnable onSaved) {
        if (!LocketSettings.isActive(LocketPatchFeature.ZOOM_TAP_STOPS)) return;
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        EditText input = addField(activity, box,
                AuroraI18n.localize("Separate ratios with commas, for example 0.5,1,2,3",
                        "Ngăn cách các mức bằng dấu phẩy, ví dụ 0.5,1,2,3"),
                LocketSettings.getZoomStops(), InputType.TYPE_CLASS_TEXT);
        input.setSingleLine(true);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(LocketPatchFeature.ZOOM_TAP_STOPS.getTitle())
                .setView(box).setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(AuroraI18n.localize("Save", "Lưu"), null).show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (!LocketSettings.isActive(LocketPatchFeature.ZOOM_TAP_STOPS)) {
                dialog.dismiss();
                return;
            }
            String csv = input.getText().toString();
            if (!LocketZoomRuntime.validEditorInput(csv)) {
                input.setError(AuroraI18n.localize("Enter up to 16 distinct ratios from 0.5 to 10",
                        "Nhập tối đa 16 mức khác nhau từ 0.5 đến 10"));
                return;
            }
            LocketSettings.setZoomStops(csv);
            dialog.dismiss();
            if (onSaved != null) onSaved.run();
        });
    }

    private static int parseWidgetStylePercent(EditText input, int max) {
        try {
            int value = Integer.parseInt(input.getText().toString().trim());
            if (value >= 0 && value <= max) return value;
        } catch (NumberFormatException ignored) {
            // Keep the dialog open until the value is corrected.
        }
        input.setError(AuroraI18n.localize("Enter a value in range", "Hãy nhập giá trị trong khoảng cho phép"));
        return -1;
    }

    static void editReactions(Activity activity, Runnable refresh) {
        boolean vi = LocketSettings.isVietnamese();
        EditText input = new EditText(activity);
        input.setText(LocketSettings.getQuickReactions());
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(vi ? "Biểu cảm nhanh" : "Quick reactions")
                .setMessage(vi ? "Nhập tối đa 8 emoji, cách nhau bằng dấu phẩy." : "Enter up to 8 emoji separated by commas.")
                .setView(input).setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(vi ? "Lưu" : "Save", null).show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String value = input.getText().toString();
            if (!LocketSettings.validReactions(value)) {
                input.setError(vi ? "Kiểm tra emoji trống, trùng hoặc không hợp lệ." : "Check for missing, duplicate or invalid emoji.");
                return;
            }
            LocketSettings.setQuickReactions(value);
            dialog.dismiss();
            refresh.run();
        });
    }

    static void showFlagLabDialog(Activity activity, boolean additional, Runnable onSaved) {
        if (activity == null || activity.isFinishing() || !LocketSettings.isApplied(LocketPatchFeature.FLAG_LAB)) return;
        final boolean vi = LocketSettings.isVietnamese();
        Map<String, String> existing = LocketSettings.getRemoteFlagOverrides();

        LocketSettings.UiFlag[] flags = LocketSettings.UiFlag.group(additional);
        String[] values = vi ? new String[]{"Không ghi đè", "Bật", "Tắt"}
                : new String[]{"No override", "On", "Off"};
        String[] rows = new String[flags.length];
        int[] selected = new int[flags.length];
        for (int i = 0; i < flags.length; i++) {
            String current = existing.get(flags[i].key);
            selected[i] = "true".equals(current) ? 1 : !flags[i].isPreset() && "false".equals(current) ? 2 : 0;
            rows[i] = AuroraI18n.localize(flags[i].en, flags[i].vi) + " · " + values[selected[i]];
        }
        new AlertDialog.Builder(activity)
                .setTitle(additional ? AuroraI18n.localize("Additional options", "Tùy chọn bổ sung")
                        : AuroraI18n.localize("Locket display flags", "Cờ giao diện Locket"))
                .setItems(rows, (dialog, index) -> {
                    LocketSettings.UiFlag flag = flags[index];
                    new AlertDialog.Builder(activity)
                            .setTitle(AuroraI18n.localize(flag.en, flag.vi))
                            .setSingleChoiceItems(flag.isPreset() ? java.util.Arrays.copyOf(values, 2) : values,
                                    selected[index], (choice, which) -> {
                                LocketSettings.setRemoteFlagOverride(flag.key,
                                        which == 0 ? null : Boolean.toString(which == 1));
                                choice.dismiss();
                                if (onSaved != null) onSaved.run();
                                Toast.makeText(activity, vi
                                        ? "Có hiệu lực khi bật Flag Lab và Locket đọc lại cấu hình."
                                        : "Takes effect when Flag Lab is on and Locket reloads settings.",
                                        Toast.LENGTH_LONG).show();
                            })
                            .setNegativeButton(android.R.string.cancel, null)
                            .show();
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    static String dailyPrompt(int day) {
        String[] ideas = {"Find a reflection", "Look for a pair", "Photograph a shadow", "Frame a doorway",
                "Catch a splash of red", "Show a tiny detail", "Follow the evening light"};
        String[] promptsVi = {"Tìm một hình phản chiếu", "Tìm một cặp đôi", "Chụp một chiếc bóng", "Lấy khung cửa làm viền",
                "Tìm một điểm màu đỏ", "Chụp một chi tiết nhỏ", "Đón ánh chiều"};
        int index = Math.floorMod(day - 1, ideas.length);
        return AuroraI18n.localize("Photo idea", "Gợi ý chụp ảnh") + " · " + AuroraI18n.localize(ideas[index], promptsVi[index]);
    }

    /** One text value with validation; an invalid entry keeps the old value and says so. */
    static void editValue(Activity activity, String title, String current, String hint,
            java.util.function.Predicate<String> save, Runnable done) {
        if (activity == null || activity.isFinishing()) return;
        EditText input = new EditText(activity);
        input.setText(current);
        input.setHint(hint);
        input.setContentDescription(title);
        new android.app.AlertDialog.Builder(activity)
                .setTitle(title)
                .setView(input)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    if (!save.test(input.getText().toString())) {
                        android.widget.Toast.makeText(activity, hint, android.widget.Toast.LENGTH_LONG).show();
                    }
                    done.run();
                })
                .show();
    }

    static String[] captionItems(boolean vi, String now) {
        boolean stamp = LocketSettings.isActive(LocketPatchFeature.TIMESTAMPS_COPY);
        boolean captions = LocketSettings.isActive(LocketPatchFeature.CAPTION_PACKS);
        String draft = LocketSettings.getSavedCaptionDraft();
        boolean hasDraft = draft != null && !draft.isEmpty();
        String[] base = vi ? CAPTION_PRESETS_VI : CAPTION_PRESETS_EN;
        String battery = LocketHooks.timeCaption("").replace("·", "").trim();
        int offset = (hasDraft ? 1 : 0) + (stamp ? 1 : 0) + (battery.isEmpty() ? 0 : 1);
        String[] items = new String[offset + (captions ? base.length : 0)];
        int idx = 0;
        if (hasDraft) items[idx++] = draft;
        if (stamp) items[idx++] = "◷ " + now;
        if (!battery.isEmpty()) items[idx++] = battery;
        if (captions) System.arraycopy(base, 0, items, idx, base.length);
        return items;
    }

    public static void showCaptionPacksDialog(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        final boolean vi = LocketSettings.isVietnamese();
        String now = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        final String[] items = captionItems(vi, now);
        if (items.length == 0) return;

        String title = vi ? "Kho Chú thích & Giờ chính xác" : "Caption Packs & Exact Timestamp";
        if (LocketSettings.isActive(LocketPatchFeature.CAPTION_PACKS)) {
            title += "\n" + dailyPrompt(java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR));
        }
        new AlertDialog.Builder(activity)
                .setTitle(title)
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
                .setNeutralButton(vi ? "Lưu nháp caption" : "Save Caption Draft", (d, w) -> showCaptionDraftDialog(activity))
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    private static void showCaptionDraftDialog(final Activity activity) {
        final boolean vi = LocketSettings.isVietnamese();
        final EditText input = new EditText(activity);
        input.setText(LocketSettings.getSavedCaptionDraft());
        input.setHint(vi ? "Nhập caption để giữ lại..." : "Type caption to keep...");
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Nháp Caption cục bộ" : "Local Caption Draft")
                .setView(input)
                .setPositiveButton(vi ? "Lưu" : "Save", (d, w) -> {
                    LocketSettings.setSavedCaptionDraft(input.getText().toString());
                    Toast.makeText(activity, vi ? "Đã lưu nháp!" : "Draft saved!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    public static void showBirthdayTrackerDialog(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        final boolean vi = LocketSettings.isVietnamese();
        final EditText input = new EditText(activity);
        input.setSingleLine(false);
        input.setMinLines(4);
        input.setText(LocketSettings.getBirthdayNotes());
        input.setHint(vi ? "Tên bạn - dd/MM (mỗi người 1 dòng)" : "Friend Name - dd/MM (one per line)");
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Theo dõi Sinh nhật Bạn bè" : "Local Friend Birthday Tracker")
                .setView(input)
                .setPositiveButton(vi ? "Lưu" : "Save", (d, w) -> {
                    LocketSettings.setBirthdayNotes(input.getText().toString());
                    Toast.makeText(activity, vi ? "Đã lưu danh sách sinh nhật!" : "Saved birthday notes!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(android.R.string.cancel, null)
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
                    if (ok) {
                        LocketRuntime.applyWindowPreferences(activity);
                        LocketViewfinderOverlay.syncForActivity(activity);
                        LocketRuntime.syncFloatingPill(activity);
                        if (onImported != null) onImported.run();
                    }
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
