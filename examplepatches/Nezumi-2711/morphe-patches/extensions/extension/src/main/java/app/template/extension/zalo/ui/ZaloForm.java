package app.template.extension.zalo.ui;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.InputType;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/**
 * Zalo-styled form dialogs shared by Nezumi settings: a rounded dialog with labelled input boxes,
 * an inline error line and Cancel/Save, plus the numeric setting row built on it.
 */
public final class ZaloForm {
    private ZaloForm() { }

    /** Text color of the inline error line and of warning notes. */
    public static final int ERROR_COLOR = 0xFFE5484D;

    /** Validates and saves the field values; returns an error message, or null to close the dialog. */
    public interface FormHandler {
        String save(String[] values);
    }

    /** The row note shown for a stored number. */
    public interface NumberNote {
        String of(int value);
    }

    public static void formDialog(Context context, boolean dark, String title, String message, String[] labels,
            String[] values, int[] inputTypes, boolean vi, Patch patch, String tag, FormHandler handler) {
        formDialog(context, dark, title, message, labels, values, null, inputTypes, vi, patch, tag, handler);
    }

    /**
     * Shows the form. {@code hints} may be null. A {@link RuntimeException} thrown by {@code handler}
     * is logged under {@code patch}/{@code tag} and shown as "Could not save".
     */
    public static void formDialog(Context context, boolean dark, String title, String message, String[] labels,
            String[] values, String[] hints, int[] inputTypes, boolean vi, Patch patch, String tag,
            FormHandler handler) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = box(context, dark);
        box.addView(heading(context, dark, title));
        if (message != null) {
            TextView body = ZaloUi.text(context, message, dark);
            body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            body.setTextColor(ZaloUi.secondaryText(dark));
            body.setLineSpacing(0, 1.15f);
            body.setPadding(0, px(context, 6), 0, px(context, 2));
            box.addView(body);
        }
        LinearLayout fields = new LinearLayout(context);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setPadding(0, 0, 0, px(context, 4));
        EditText[] inputs = new EditText[labels.length];
        for (int index = 0; index < labels.length; index++) {
            TextView label = ZaloUi.text(context, labels[index], dark);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            label.setTextColor(ZaloUi.secondaryText(dark));
            label.setPadding(px(context, 2), px(context, 14), 0, px(context, 6));
            fields.addView(label);
            boolean last = index == labels.length - 1;
            String hint = hints == null ? null : hints[index];
            EditText input = field(context, dark, fields, inputTypes[index], values[index], hint, last, vi);
            inputs[index] = input;
        }
        ScrollView scroll = new ScrollView(context);
        scroll.addView(fields);
        box.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView error = ZaloUi.text(context, "", dark);
        error.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        error.setTextColor(ERROR_COLOR);
        error.setPadding(px(context, 2), px(context, 10), 0, 0);
        error.setVisibility(View.GONE);
        box.addView(error);
        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        actions.setPadding(0, px(context, 12), 0, 0);
        TextView cancel = ZaloUi.button(context, vi ? "Hủy" : "Cancel", false, dark);
        TextView save = ZaloUi.button(context, vi ? "Lưu" : "Save", true, dark);
        actions.addView(cancel);
        LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveParams.leftMargin = px(context, 8);
        actions.addView(save, saveParams);
        box.addView(actions);
        cancel.setOnClickListener(view -> dialog.dismiss());
        save.setOnClickListener(view -> {
            String[] entered = new String[inputs.length];
            for (int index = 0; index < inputs.length; index++) entered[index] = inputs[index].getText().toString();
            String problem;
            try {
                problem = handler.save(entered);
            } catch (RuntimeException failure) {
                NezumiLog.e(patch, tag, "saving " + title + " failed", failure);
                problem = vi ? "Không lưu được" : "Could not save";
            }
            if (problem == null) {
                for (EditText input : inputs) input.setText("");
                dialog.dismiss();
            } else {
                error.setText(problem);
                error.setVisibility(View.VISIBLE);
            }
        });
        showDialog(dialog, box, context);
    }

    /**
     * One form input: a rounded, filled box with a 1 dp outline that turns Zalo blue (2 dp) while
     * focused, 48 dp tall, and a "Show"/"Hide" toggle for password fields. Returns the EditText.
     */
    private static EditText field(Context context, boolean dark, LinearLayout parent, int inputType, String value,
            String hint, boolean last, boolean vi) {
        boolean password = (inputType & InputType.TYPE_MASK_VARIATION) == InputType.TYPE_TEXT_VARIATION_PASSWORD;
        boolean multiLine = (inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0;
        int fill = dark ? ZaloUi.surface(context, true) : 0xFFF4F5F7;
        int outline = dark ? 0xFF3A3D42 : 0xFFD6DAE0;
        int accent = ZaloUi.accentColor(dark);

        LinearLayout frame = new LinearLayout(context);
        frame.setOrientation(LinearLayout.HORIZONTAL);
        frame.setGravity(multiLine ? Gravity.TOP : Gravity.CENTER_VERTICAL);
        frame.setMinimumHeight(px(context, 48));
        GradientDrawable background = new GradientDrawable();
        background.setColor(fill);
        background.setCornerRadius(px(context, 10));
        background.setStroke(px(context, 1), outline);
        frame.setBackground(background);

        EditText input = new EditText(context);
        input.setInputType(inputType);
        input.setText(value);
        input.setHint(hint);
        input.setHintTextColor(ZaloUi.secondaryText(dark) & 0xB3FFFFFF);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        input.setTextColor(ZaloUi.primaryText(context, dark));
        input.setHighlightColor((accent & 0x00FFFFFF) | 0x40000000);
        input.setBackground(null);
        input.setPadding(px(context, 14), px(context, 12), password ? px(context, 4) : px(context, 14), px(context, 12));
        input.setSingleLine(!multiLine);
        if (multiLine) {
            input.setMinLines(3);
            input.setGravity(Gravity.TOP | Gravity.START);
        }
        if (password) input.setTypeface(Typeface.DEFAULT);
        input.setImeOptions(last ? android.view.inputmethod.EditorInfo.IME_ACTION_DONE
            : android.view.inputmethod.EditorInfo.IME_ACTION_NEXT);
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            GradientDrawable cursor = new GradientDrawable();
            cursor.setColor(accent);
            cursor.setSize(px(context, 2), px(context, 20));
            input.setTextCursorDrawable(cursor);
        }
        input.setOnFocusChangeListener((view, focused) ->
            background.setStroke(px(context, focused ? 2 : 1), focused ? accent : outline));
        frame.addView(input, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        if (password) {
            TextView toggle = ZaloUi.text(context, vi ? "Hiện" : "Show", dark);
            toggle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            toggle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            toggle.setTextColor(accent);
            toggle.setPadding(px(context, 12), px(context, 12), px(context, 14), px(context, 12));
            toggle.setOnClickListener(view -> {
                boolean hidden = (input.getInputType() & InputType.TYPE_MASK_VARIATION)
                    == InputType.TYPE_TEXT_VARIATION_PASSWORD;
                int selection = input.getSelectionEnd();
                input.setInputType(InputType.TYPE_CLASS_TEXT | (hidden
                    ? InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD : InputType.TYPE_TEXT_VARIATION_PASSWORD));
                input.setTypeface(Typeface.DEFAULT);
                input.setSelection(Math.max(0, Math.min(selection, input.length())));
                toggle.setText(hidden ? (vi ? "Ẩn" : "Hide") : (vi ? "Hiện" : "Show"));
            });
            frame.addView(toggle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        parent.addView(frame, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));
        return input;
    }

    /**
     * A row whose note shows an int setting as the number plus {@code unit}; tapping it opens a one-field
     * form that only accepts {@code min..max} and stores the value under {@code key} in {@code prefs}.
     */
    public static View numberRow(LinearLayout group, Context context, boolean dark, boolean vi, SharedPreferences prefs,
            String key, String label, String icon, int fallback, String unit, int min, int max, Patch patch, String tag) {
        return numberRow(group, context, dark, vi, prefs, key, label, icon,
            (vi ? "Từ " : "From ") + min + (vi ? " đến " : " to ") + max + unit + ".",
            (vi ? "Giá trị" : "Value") + " (" + unit.trim() + ")",
            value -> value + unit, fallback, min, max, false, patch, tag);
    }

    /**
     * A row whose note is {@code note} of the stored int (default {@code fallback}); tapping it opens a
     * one-field number form titled {@code label} with {@code message} above a {@code fieldLabel} input.
     * Values outside {@code min..max} are clamped into it when {@code clamp}, otherwise rejected.
     * Returns the row, already added to {@code group}.
     */
    public static View numberRow(LinearLayout group, Context context, boolean dark, boolean vi, SharedPreferences prefs,
            String key, String label, String icon, String message, String fieldLabel, NumberNote note,
            int fallback, int min, int max, boolean clamp, Patch patch, String tag) {
        View row = ZaloUi.row(context, label, ZaloUi.icon(context, icon, dark), true, dark, null);
        Runnable update = () -> ZaloUi.setRowNote(ZaloUi.rowTitle(row), label, note.of(prefs.getInt(key, fallback)),
            ZaloUi.secondaryText(dark));
        update.run();
        row.setOnClickListener(view -> formDialog(context, dark, label, message,
            new String[] { fieldLabel },
            new String[] { Integer.toString(prefs.getInt(key, fallback)) },
            new String[] { Integer.toString(fallback) }, new int[] { InputType.TYPE_CLASS_NUMBER },
            vi, patch, tag, values -> {
                Integer value = clamp ? parseClamped(values[0], min, max) : parseInt(values[0], min, max);
                if (value == null) return (vi ? "Nhập số từ " : "Enter a number from ") + min + " – " + max;
                prefs.edit().putInt(key, value).apply();
                update.run();
                return null;
            }));
        group.addView(row);
        return row;
    }

    /** The trimmed decimal {@code raw} when it lies in {@code min..max}, otherwise null. */
    public static Integer parseInt(String raw, int min, int max) {
        try {
            int value = Integer.parseInt(raw.trim());
            return value < min || value > max ? null : value;
        } catch (NumberFormatException invalid) {
            return null;
        }
    }

    /** The trimmed decimal {@code raw} moved into {@code min..max}, or null when it is not a number. */
    public static Integer parseClamped(String raw, int min, int max) {
        try {
            long value = Long.parseLong(raw.trim());
            return (int) Math.max(min, Math.min(max, value));
        } catch (NumberFormatException invalid) {
            return null;
        }
    }

    /** The rounded dialog card: dialog color, 12 dp corners, 20 dp padding. */
    public static LinearLayout box(Context context, boolean dark) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(px(context, 20), px(context, 20), px(context, 20), px(context, 14));
        GradientDrawable background = new GradientDrawable();
        background.setColor(ZaloUi.dialogColor(context, dark));
        background.setCornerRadius(px(context, 12));
        box.setBackground(background);
        return box;
    }

    /** The bold 18 sp dialog title. */
    public static TextView heading(Context context, boolean dark, String title) {
        TextView heading = ZaloUi.text(context, title, dark);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        heading.setTypeface(Typeface.create(heading.getTypeface(), Typeface.BOLD));
        return heading;
    }

    /** Shows {@code dialog} with {@code content}, transparent window, resized for the keyboard, up to 360 dp wide. */
    public static void showDialog(Dialog dialog, View content, Context context) {
        dialog.setContentView(content);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0x00000000));
            window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        dialog.show();
        if (window != null) {
            int width = Math.min(context.getResources().getDisplayMetrics().widthPixels - px(context, 48), px(context, 360));
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    /** A sheet that rises from the bottom of the screen, for {@link #showSheet}: a drag handle, 20 dp side padding. */
    public static LinearLayout sheet(Context context, boolean dark) {
        LinearLayout sheet = new LinearLayout(context);
        sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable background = new GradientDrawable();
        background.setColor(sheetColor(context, dark));
        float radius = px(context, 20);
        background.setCornerRadii(new float[] { radius, radius, radius, radius, 0, 0, 0, 0 });
        sheet.setBackground(background);
        int side = px(context, 20);
        sheet.setPadding(side, px(context, 8), side, px(context, 16));
        sheet.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(side, px(context, 8), side, px(context, 16) + insets.getSystemWindowInsetBottom());
            return insets;
        });
        View handle = new View(context);
        GradientDrawable bar = new GradientDrawable();
        bar.setColor(dark ? 0xFF4A4D52 : 0xFFD6DAE0);
        bar.setCornerRadius(px(context, 2));
        handle.setBackground(bar);
        LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(px(context, 36), px(context, 4));
        handleParams.gravity = Gravity.CENTER_HORIZONTAL;
        handleParams.bottomMargin = px(context, 12);
        sheet.addView(handle, handleParams);
        return sheet;
    }

    public static int sheetColor(Context context, boolean dark) {
        return ZaloUi.dialogColor(context, dark);
    }

    /** Shows a {@link #sheet} at the bottom of the screen, scrolling when it is higher than that. */
    public static void showSheet(Dialog dialog, View sheet, Context context) {
        ScrollView scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(sheet);
        dialog.setContentView(scroll);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0x00000000));
        window.setGravity(Gravity.BOTTOM);
        window.setWindowAnimations(android.R.style.Animation_InputMethod);
        window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        dialog.show();
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    /** A wheel of 00, 01, ... below {@code count}, turning round and round. */
    public static NumberPicker wheel(Context context, boolean dark, String name, int count) {
        String[] values = new String[count];
        for (int value = 0; value < count; value++) values[value] = String.format(Locale.ROOT, "%02d", value);
        NumberPicker wheel = wheel(context, dark, name, values);
        wheel.setWrapSelectorWheel(true);
        return wheel;
    }

    /** A wheel over {@code values}, from the first to the last; its value is the index. */
    public static NumberPicker wheel(Context context, boolean dark, String name, String[] values) {
        NumberPicker wheel = new NumberPicker(new ContextThemeWrapper(context, dark
            ? android.R.style.Theme_DeviceDefault : android.R.style.Theme_DeviceDefault_Light));
        wheel.setMinValue(0);
        wheel.setMaxValue(values.length - 1);
        wheel.setDisplayedValues(values);
        wheel.setWrapSelectorWheel(false);
        // Wheels only: no keyboard over the dialog.
        wheel.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        wheel.setContentDescription(name);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            wheel.setTextColor(ZaloUi.primaryText(context, dark));
            wheel.setTextSize(px(context, 20));
            wheel.setSelectionDividerHeight(0);
        }
        return wheel;
    }

    private static int px(Context context, float dp) {
        return ZaloUi.px(context, dp);
    }
}
