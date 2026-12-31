package app.aqua.extension.locket.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.BatteryManager;
import android.text.InputFilter;
import android.widget.EditText;
import android.widget.Toast;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

public final class CaptionStudio {
    private CaptionStudio() {}
    static final String MUSIC = "studio_music";
    static final String BATTERY = "studio_battery";
    static final String COLOR = "studio_color";
    static final String NOTES = "studio_notes";
    static final String DATE = "studio_date";
    private static final String[][] PALETTES = {
        {"Biển đêm", "#075985", "#4338CA"}, {"Hoa hồng", "#9D174D", "#BE123C"},
        {"Rừng thông", "#065F46", "#115E59"}, {"Hoàng hôn", "#9A3412", "#A21CAF"}
    };
    private static final String[] MOODS = {"Hôm nay khá ổn", "Tạm nghỉ một nhịp", "Hẹn nhau cuối tuần",
        "Đang sạc lại năng lượng", "Trời đẹp, đi thôi", "Thêm một ngày đáng nhớ"};

    private static int color() {
        return Math.floorMod(LocketSettings.getInt(COLOR, 0), PALETTES.length);
    }
    static String palette() { return PALETTES[color()][0]; }
    static void nextColor() { LocketSettings.setInt(COLOR, (color() + 1) % PALETTES.length); }

    // Text is only offered in the picker. It is never sent automatically.
    public static String[][] options() {
        ArrayList<String[]> rows = new ArrayList<>();
        String[] colors = PALETTES[color()];
        String notes = LocketSettings.getString(NOTES, "");
        for (String line : notes.split("\n")) {
            String text = line.trim();
            if (text.isEmpty() || text.codePointCount(0, text.length()) > 32) continue;
            rows.add(new String[]{"aqua_note_" + rows.size(), text, "💬", colors[1], colors[2]});
            if (rows.size() == 6) break;
        }
        String date = LocketSettings.getString(DATE, "");
        if (!date.isEmpty()) {
            try {
                long days = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(date));
                String label = days == 0 ? "Hôm nay là ngày hẹn" :
                    days > 0 ? "Còn " + days + " ngày" : "Bên nhau " + (-days) + " ngày";
                rows.add(new String[]{"aqua_date", label, days > 0 ? "⏳" : "❤️", colors[1], colors[2]});
            } catch (java.time.DateTimeException ignored) {}
        }
        if (LocketSettings.getBool(BATTERY, false)) {
            Context app = LocketSettings.getAppContext();
            BatteryManager bm = app == null ? null : app.getSystemService(BatteryManager.class);
            if (bm != null) {
                int level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
                if (level >= 0 && level <= 100) rows.add(new String[]{"aqua_battery", "Pin còn " + level + "%",
                    level < 20 ? "🪫" : "🔋", colors[1], colors[2]});
            }
        }
        int pick = ThreadLocalRandom.current().nextInt(MOODS.length);
        rows.add(new String[]{"aqua_mood_" + pick, MOODS[pick], "🎲", colors[1], colors[2]});
        return rows.toArray(new String[0][]);
    }

    static void edit(Activity activity, boolean date) {
        String key = date ? DATE : NOTES;
        EditText field = new EditText(activity);
        field.setHint(date ? "2027-02-14" : "Mỗi dòng một ghi chú");
        field.setSingleLine(date);
        field.setMaxLines(date ? 1 : 6);
        field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(date ? 10 : 390)});
        field.setText(LocketSettings.getString(key, ""));
        AlertDialog dialog = new AlertDialog.Builder(activity)
            .setTitle(date ? "Ngày hẹn / kỷ niệm" : "Ghi chú của tôi")
            .setMessage(date ? "Nhập năm-tháng-ngày. Để trống để tắt." :
                "Tối đa 6 dòng, mỗi dòng 32 ký tự, có thể thêm emoji. Để trống để xóa.")
            .setView(field).setNegativeButton("Hủy", null).setPositiveButton("Lưu", null).create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String value = field.getText().toString().trim();
            if (date && !value.isEmpty()) {
                try { LocalDate.parse(value); }
                catch (java.time.DateTimeException e) { field.setError("Ngày không hợp lệ"); return; }
            } else if (!date) {
                String[] lines = value.split("\n");
                if (lines.length > 6) { field.setError("Chỉ nhập tối đa 6 dòng"); return; }
                for (String line : lines) {
                    if (line.codePointCount(0, line.length()) > 32) {
                        field.setError("Mỗi dòng tối đa 32 ký tự"); return;
                    }
                }
            }
            LocketSettings.setString(key, value);
            Toast.makeText(activity, "Đã lưu. Mở lại Locket để cập nhật.", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
    }
}
