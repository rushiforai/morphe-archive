package app.voidhack.extension.applemusic.appearance;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

/** Gắn ô xem trước, ô HEX và bảng màu vào một nhóm cài đặt. */
public final class ColorPicker {
    private ColorPicker() {}

    public static void attach(Activity activity, LinearLayout group, EditText hex, int initial) {
        float d = activity.getResources().getDisplayMetrics().density;
        View preview = new View(activity);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(initial);
        preview.setBackground(circle);

        LinearLayout header = new LinearLayout(activity);
        header.setGravity(android.view.Gravity.CENTER_VERTICAL);
        header.setPadding(0, Math.round(10 * d), 0, Math.round(10 * d));
        header.addView(preview, new LinearLayout.LayoutParams(Math.round(44 * d), Math.round(44 * d)));
        LinearLayout.LayoutParams field = new LinearLayout.LayoutParams(0, -2, 1f);
        field.setMarginStart(Math.round(12 * d));
        header.addView(hex, field);
        group.addView(header);

        boolean[] fromPicker = {false};
        ColorPickerView picker = new ColorPickerView(activity, initial, color -> {
            fromPicker[0] = true;
            hex.setText(String.format("#%06X", color & 0x00FFFFFF));
            fromPicker[0] = false;
        });
        hex.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                String value = s.toString().trim();
                if (!AccentPreferences.isValidHex(value)) return;
                int color = Color.parseColor("#" + value.replace("#", ""));
                circle.setColor(color);
                if (!fromPicker[0]) picker.setColor(color);
            }
        });
        group.addView(picker, new LinearLayout.LayoutParams(-1, -2));
    }
}
