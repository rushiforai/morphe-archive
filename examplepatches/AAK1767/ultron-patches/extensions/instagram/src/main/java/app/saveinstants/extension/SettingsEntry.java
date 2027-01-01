/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Derived from HushGram's SettingsScreenRow: the row on Instagram's own Settings and activity
 * screen. Instagram draws that screen in Compose from a list its server sends, so the row can't
 * join the list. It sits above it instead, in the colours of Instagram's light or dark theme, and
 * opens this patch's own Save Instants menu.
 */
package app.saveinstants.extension;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Called from Instagram's settings fragment: {@link #withSettingsRow} wraps the view it returns. */
public final class SettingsEntry {
    /** The key Instagram's settings screen keeps the screen it shows under, an enum. */
    static final String SCREEN_ID = "screen_id";
    /** That enum's name for the top screen, Settings and activity. An enum's name is kept. */
    static final String MAIN_SETTINGS_SCREEN = "MAIN_SETTINGS_SCREEN";
    static final String ROW_TAG = "save_instants_row";
    static final String COLUMN_TAG = "save_instants_column";

    private SettingsEntry() {
    }

    /**
     * Instagram's settings [screen] with the Save Instants row above it when [arguments] name the
     * top settings screen; [screen] as it came for any other screen, and on any failure at all:
     * a fault here must never take Instagram's own settings away.
     */
    public static View withSettingsRow(Bundle arguments, View screen) {
        try {
            if (screen == null || !isMainScreen(arguments)) return screen;
            if (!InstantsVault.captureAvailable() && !Viewer.available() && !CameraGallery.available()) return screen;
            return above(screen);
        } catch (Throwable failure) {
            Logger.printException(() -> "Save Instants: could not add the settings row", failure);
            return screen;
        }
    }

    /** Whether [arguments] are those of the top settings screen rather than one opened from it. */
    @SuppressWarnings("deprecation") // The typed getSerializable is Android 13 and newer.
    static boolean isMainScreen(Bundle arguments) {
        if (arguments == null) return false;
        Object screen = arguments.getSerializable(SCREEN_ID);
        return screen instanceof Enum && MAIN_SETTINGS_SCREEN.equals(((Enum<?>) screen).name());
    }

    /** [screen] under the row, in a column that takes its place, or [screen] as it came when it's already placed. */
    static View above(View screen) {
        if (screen.getParent() != null || COLUMN_TAG.equals(screen.getTag())) return screen;
        Context context = screen.getContext();
        ScreenColors.followNight(context);
        ScreenColors colors = ScreenColors.current();
        LinearLayout column = new LinearLayout(context);
        column.setTag(COLUMN_TAG);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setBackgroundColor(colors.background);
        column.addView(row(context, colors), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        View divider = new View(context);
        divider.setBackgroundColor(colors.outline);
        column.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));
        column.addView(screen, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return column;
    }

    private static View row(Context context, ScreenColors colors) {
        LinearLayout row = new LinearLayout(context);
        row.setTag(ROW_TAG);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(context, 56));
        row.setPaddingRelative(dp(context, 16), dp(context, 8), dp(context, 16), dp(context, 8));
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(ScreenColors.half(colors.summary)),
                null, new ColorDrawable(0xFFFFFFFF)));
        row.setClickable(true);
        row.setFocusable(true);

        ImageView mark = new ImageView(context);
        int size = dp(context, 24);
        mark.setImageDrawable(SettingsIcons.icon(context, SettingsIcons.DOWNLOADS, colors.title));
        mark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams markSize = new LinearLayout.LayoutParams(size, size);
        markSize.setMarginEnd(dp(context, 16));
        row.addView(mark, markSize);

        TextView title = new TextView(context);
        title.setText(L10n.t(context, "Save Instants"));
        title.setTextColor(colors.title);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        row.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageView chevron = new ImageView(context);
        chevron.setImageDrawable(new ScreenColors.Chevron(colors.summary, dp(context, 2)));
        chevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(chevron, new LinearLayout.LayoutParams(dp(context, 16), dp(context, 24)));

        row.setOnClickListener(tapped -> {
            Activity activity = activityOf(tapped.getContext());
            Context host = activity != null ? activity : tapped.getContext();
            try {
                MenuPage.open(host);
            } catch (Throwable failure) {
                Logger.printException(() -> "Save Instants: could not open the menu", failure);
            }
        });
        return row;
    }

    static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }
}
