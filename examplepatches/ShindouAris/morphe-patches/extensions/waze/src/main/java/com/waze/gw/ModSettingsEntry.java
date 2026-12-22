package com.waze.gw;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.BitmapFactory;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.IOException;
import java.io.InputStream;

/** Entry on the host's settings page. The surrounding Waze screen owns its theme. */
final class ModSettingsEntry {
    private ModSettingsEntry() {}

    static void attach(LinearLayout list) {
        if (list.findViewWithTag("mod_settings_row") != null) return;
        Context context = list.getContext();
        String title = Gateway.modMenuTitle();
        View row = hostRow(context, title);
        if (row == null) row = fallbackRow(context, title);
        row.setTag("mod_settings_row");
        row.setMinimumHeight(dp(context, 60));
        row.setFocusable(true);
        row.setContentDescription(title);
        row.setOnClickListener(v -> Gateway.openModSettings(v.getContext()));
        list.addView(row, Math.min(1, list.getChildCount()), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    // Waze classes are available at runtime only. Use its real label, icon box, ripple
    // and separator without depending on obfuscated setter names.
    private static View hostRow(Context context, String title) {
        try {
            View row = (View) context.getClassLoader()
                    .loadClass("com.waze.settings.tree.views.WazeSettingsView")
                    .getConstructor(Context.class).newInstance(context);
            TextView label = row.findViewById(Gateway.modResourceId(context,"settingsViewKey","id"));
            ImageView icon = row.findViewById(Gateway.modResourceId(context,"settingsViewIcon","id"));
            View value = row.findViewById(Gateway.modResourceId(context,"settingsViewValue","id"));
            if (label == null || icon == null || value == null) return null;
            value.setVisibility(View.GONE);
            label.setText(title);
            styleIcon(icon);
            return row;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            return null;
        }
    }

    private static void styleIcon(ImageView icon) {
        Context context = icon.getContext();
        int accent = AmbientTheme.color(context);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(accent);
        icon.setBackground(circle);
        int inset = dp(context, 8);
        icon.setPadding(inset, inset, inset, inset);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setImageResource(android.R.drawable.ic_menu_preferences);
        try (InputStream in = context.getAssets().open("settings_ui/settings_suggest.png")) {
            android.graphics.Bitmap glyph = BitmapFactory.decodeStream(in);
            if (glyph != null) icon.setImageBitmap(glyph);
        } catch (IOException ignored) { }
        icon.setColorFilter(SettingsTheme.primaryText(accent));
        icon.setVisibility(View.VISIBLE);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static int color(Context context, String name, int fallback) {
        int id = Gateway.modResourceId(context, name, "color");
        try {
            return id == 0 ? fallback : context.getColor(id);
        } catch (Resources.NotFoundException missing) {
            return fallback;
        }
    }

    /** Keep the settings reachable if a future host removes or renames its view. */
    private static View fallbackRow(Context context, String title) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int gap = dp(context, 16);
        int edge = dp(context, 10);
        row.setPaddingRelative(edge, edge, gap, edge);
        row.setBackground(new RippleDrawable(
                ColorStateList.valueOf(color(context,"background_variant",0x24000000)),
                new ColorDrawable(color(context,"background_default",0)), null));
        ImageView icon = new ImageView(context);
        styleIcon(icon);
        row.addView(icon, dp(context,40), dp(context,40));
        TextView label = new TextView(context);
        label.setText(title);
        label.setTextSize(16);
        label.setTextColor(color(context,"content_default",label.getCurrentTextColor()));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        lp.setMarginStart(gap);
        row.addView(label,lp);
        return row;
    }
}
