package app.template.extension.zalo.media;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * "Open media with" chooser of the chat picker's gallery button: every installed app that answers the
 * picker's GET_CONTENT intent (Google Photos included, Zalo itself left out) with its icon and name, the
 * current choice marked. Tapping an app hands its package to the caller and closes the dialog.
 */
public final class GalleryPickerDialog {
    private GalleryPickerDialog() { }

    private static final class Choice {
        final String packageName;
        final CharSequence label;
        final Drawable icon;

        Choice(String packageName, CharSequence label, Drawable icon) {
            this.packageName = packageName;
            this.label = label;
            this.icon = icon;
        }
    }

    /** Apps that answer the picker's GET_CONTENT intent, sorted by name; Zalo itself is left out. */
    private static List<Choice> installedChoices(Context context) {
        List<Choice> choices = new ArrayList<>();
        try {
            PackageManager packageManager = context.getPackageManager();
            Set<String> seen = new HashSet<>();
            seen.add(context.getPackageName());
            for (ResolveInfo handler : packageManager.queryIntentActivities(CustomGalleryPicker.getContentIntent(), 0)) {
                if (handler == null || handler.activityInfo == null) continue;
                String packageName = handler.activityInfo.packageName;
                if (!seen.add(packageName)) continue;
                choices.add(new Choice(packageName, handler.loadLabel(packageManager), handler.loadIcon(packageManager)));
            }
        } catch (RuntimeException failure) {
            NezumiLog.e(Patch.CUSTOM_GALLERY_PICKER, "GalleryPickerDialog", "listing gallery apps failed", failure);
        }
        Collections.sort(choices, (a, b) -> a.label.toString().compareToIgnoreCase(b.label.toString()));
        return choices;
    }

    /** Shows the chooser over {@code activity}; {@code onPicked} gets the package of the tapped app. */
    /** Tag of the list of app rows in {@link #content}. */
    public static final String ROWS_TAG = "gallery_choices";

    static void show(Activity activity, String selected, Consumer<String> onPicked) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(content(activity, selected, 0, packageName -> {
            dialog.dismiss();
            onPicked.accept(packageName);
        }));
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0x00000000));
        dialog.show();
        int width = Math.min(activity.getResources().getDisplayMetrics().widthPixels - dp(activity, 48), dp(activity, 320));
        window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    /**
     * The chooser's card: heading, note, one row per gallery app. {@code onPicked} null draws a still
     * preview (What's new) of at most {@code maxRows} rows (0 for all), the {@code selected} app first.
     */
    public static LinearLayout content(Context context, String selected, int maxRows, Consumer<String> onPicked) {
        boolean dark = ZaloUi.isDarkMode(context);
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.CUSTOM_GALLERY_PICKER, context);
        int accent = ZaloUi.accentColor(dark);
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, dp(context, 20), 0, dp(context, 12));
        GradientDrawable background = new GradientDrawable();
        background.setColor(ZaloUi.dialogColor(context, dark));
        background.setCornerRadius(dp(context, 12));
        box.setBackground(background);

        TextView heading = ZaloUi.text(context, vietnamese ? "Mở ảnh bằng" : "Open media with", dark);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        heading.setTypeface(Typeface.create(heading.getTypeface(), Typeface.BOLD));
        heading.setPadding(dp(context, 20), 0, dp(context, 20), dp(context, 8));
        box.addView(heading, matchWrap());

        TextView note = ZaloUi.text(context, vietnamese
            ? "Nhấn giữ nút thư viện ảnh để đổi ứng dụng này sau."
            : "Long-press the gallery button to change this later.", dark);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        note.setTextColor(ZaloUi.secondaryText(dark));
        note.setPadding(dp(context, 20), 0, dp(context, 20), dp(context, 8));
        box.addView(note, matchWrap());

        LinearLayout rows = new LinearLayout(context);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setTag(ROWS_TAG);
        ScrollView scroll = new ScrollView(context);
        scroll.addView(rows, matchWrap());
        box.addView(scroll, matchWrap());

        List<Choice> choices = installedChoices(context);
        if (maxRows > 0) {
            for (int i = 0; i < choices.size(); i++) {
                if (choices.get(i).packageName.equals(selected)) choices.add(0, choices.remove(i));
            }
            if (choices.size() > maxRows) choices = new ArrayList<>(choices.subList(0, maxRows));
        }
        if (choices.isEmpty()) {
            TextView empty = ZaloUi.text(context, vietnamese
                ? "Không tìm thấy ứng dụng nào để mở ảnh." : "No app found to open media.", dark);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            empty.setPadding(dp(context, 20), dp(context, 8), dp(context, 20), dp(context, 8));
            rows.addView(empty, matchWrap());
        }
        for (Choice choice : choices) {
            rows.addView(choiceRow(context, dark, accent, choice.icon, choice.label.toString(),
                choice.packageName.equals(selected), choice.packageName, onPicked), matchWrap());
        }
        return box;
    }

    private static LinearLayout choiceRow(Context context, boolean dark, int accent, Drawable icon,
            String title, boolean checked, String packageName, Consumer<String> onPicked) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(context, 48));
        row.setPadding(dp(context, 14), dp(context, 4), dp(context, 20), dp(context, 4));
        TypedValue ripple = new TypedValue();
        if (onPicked != null && context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)) {
            row.setBackgroundResource(ripple.resourceId);
        }
        RadioButton radio = new RadioButton(context);
        radio.setClickable(false);
        radio.setFocusable(false);
        radio.setChecked(checked);
        radio.setButtonTintList(new ColorStateList(
            new int[][] { { android.R.attr.state_checked }, { } },
            new int[] { accent, ZaloUi.secondaryText(dark) }));
        row.addView(radio, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (icon != null) {
            ImageView image = new ImageView(context);
            image.setImageDrawable(icon);
            LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(dp(context, 28), dp(context, 28));
            imageParams.leftMargin = dp(context, 6);
            row.addView(image, imageParams);
        }
        TextView text = ZaloUi.text(context, title, dark);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        if (checked) {
            text.setTextColor(accent);
            text.setTypeface(Typeface.create(text.getTypeface(), Typeface.BOLD));
        }
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        textParams.leftMargin = dp(context, 10);
        row.addView(text, textParams);
        if (onPicked != null) row.setOnClickListener(view -> onPicked.accept(packageName));
        return row;
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
