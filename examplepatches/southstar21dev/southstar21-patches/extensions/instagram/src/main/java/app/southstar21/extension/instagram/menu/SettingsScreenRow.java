package app.southstar21.extension.instagram.menu;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.SystemColors;
import java.lang.ref.WeakReference;

import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.menu.SettingsMenu;
import app.southstar21.extension.instagram.menu.SettingsScreenRow;
import app.southstar21.extension.instagram.menu.WhatsNew;

/**
 * The menu's row on Instagram's own Settings and activity screen. Instagram draws that screen in
 * Compose from a list its server sends, so the row can't join the list: it sits above it, in a
 * column that takes the screen's place. HushGram puts its own row there the same way; ours goes
 * right under it, whichever of the two hooks runs first.
 *
 * Called from the settings screen fragment's onCreateView: {@link #creating} when it starts,
 * {@link #withRow} with each view it returns.
 */
public final class SettingsScreenRow {
    /** The key the fragment's arguments keep the screen it shows under, an enum. */
    private static final String SCREEN_ID = "screen_id";
    /** That enum's name for the top screen, Settings and activity. Enum names are kept. */
    private static final String MAIN_SETTINGS_SCREEN = "MAIN_SETTINGS_SCREEN";
    private static final String TAG = "southstar21_settings_row";
    /** HushGram's row on the same screen. */
    private static final String HUSHGRAM_TAG = "hushgram_settings_row";

    /** The fragment whose onCreateView is running. */
    private static WeakReference<Object> creating = new WeakReference<>(null);

    private SettingsScreenRow() {
    }

    @SuppressWarnings("unused")
    public static void creating(Object fragment) {
        creating = new WeakReference<>(fragment);
    }

    /** {@code screen} with the row above it on Settings and activity, else {@code screen}. */
    @SuppressWarnings("unused")
    public static View withRow(View screen) {
        Object fragment = creating.get();
        creating = new WeakReference<>(null);
        try {
            if (screen == null || !isMainScreen(fragment)) return screen;
            return addRow(screen);
        } catch (Throwable t) {
            Log.e(InstagramHooks.TAG, "Settings screen row failed", t);
            return screen;
        }
    }

    @SuppressWarnings("deprecation") // The typed getSerializable is Android 13 and newer.
    private static boolean isMainScreen(Object fragment) throws ReflectiveOperationException {
        if (fragment == null) return false;
        Object arguments = fragment.getClass().getMethod("getArguments").invoke(fragment);
        if (!(arguments instanceof Bundle)) return false;
        Object screen = ((Bundle) arguments).getSerializable(SCREEN_ID);
        return screen instanceof Enum && MAIN_SETTINGS_SCREEN.equals(((Enum<?>) screen).name());
    }

    private static View addRow(View screen) {
        Context context = screen.getContext();
        Colors colors = Colors.of(context);
        if (screen instanceof LinearLayout) {
            // HushGram's column (its row, a line, then the screen): ours goes in under its line.
            LinearLayout column = (LinearLayout) screen;
            if (column.findViewWithTag(TAG) != null) return screen;
            for (int i = 0; i < column.getChildCount(); i++) {
                if (!HUSHGRAM_TAG.equals(column.getChildAt(i).getTag())) continue;
                int at = Math.min(i + 2, column.getChildCount());
                column.addView(row(context, colors), at, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                column.addView(divider(context, colors), at + 1,
                        new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Dims.hairline(context.getResources().getDisplayMetrics().density)));
                return screen;
            }
        }
        if (screen.getParent() != null) return screen;
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setBackgroundColor(colors.background);
        column.addView(row(context, colors), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        column.addView(divider(context, colors), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Dims.hairline(context.getResources().getDisplayMetrics().density)));
        column.addView(screen, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return column;
    }

    private static View divider(Context context, Colors colors) {
        View divider = new View(context);
        divider.setBackgroundColor(colors.divider);
        return divider;
    }

    private static View row(Context context, Colors colors) {
        float density = context.getResources().getDisplayMetrics().density;
        LinearLayout row = new LinearLayout(context);
        row.setTag(TAG);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(density, 56));
        row.setPaddingRelative(dp(density, 16), dp(density, 8), dp(density, 16), dp(density, 8));
        row.setBackground(new RippleDrawable(ColorStateList.valueOf((colors.summary & 0x00FFFFFF) | 0x80000000),
                null, new ColorDrawable(0xFFFFFFFF)));
        row.setClickable(true);
        row.setFocusable(true);

        Icon icon = new Icon(context, colors.title, false);
        int size = dp(density, 28);
        LinearLayout.LayoutParams iconSize = new LinearLayout.LayoutParams(size, size);
        iconSize.setMarginEnd(dp(density, 16));
        row.addView(icon, iconSize);

        TextView title = new TextView(context);
        title.setText("southstar21 Patches");
        title.setTextColor(colors.title);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        row.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        row.addView(new Icon(context, colors.summary, true),
                new LinearLayout.LayoutParams(dp(density, 16), dp(density, 24)));

        row.setOnClickListener(tapped -> {
            Activity activity = activityOf(tapped.getContext());
            if (activity == null) return;
            SettingsMenu.show(activity, icon, "Settings");
        });
        return row;
    }

    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private static int dp(float density, int value) {
        return Dims.dp(density, value);
    }

    /** The settings button's sliders, or the row's chevron, in {@code color}. */
    @SuppressLint("ViewConstructor")
    private static final class Icon extends View {
        private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean chevron;
        private final float density;

        Icon(Context context, int color, boolean chevron) {
            super(context);
            this.chevron = chevron;
            density = context.getResources().getDisplayMetrics().density;
            line.setStyle(Paint.Style.STROKE);
            line.setStrokeCap(Paint.Cap.ROUND);
            line.setStrokeJoin(Paint.Join.ROUND);
            line.setStrokeWidth(2f * density);
            line.setColor(color);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            if (chevron) {
                // Material's chevron: 4.6 dp wide, 9.2 dp tall, pointing the way the row reads.
                float half = 4.6f * density;
                float reach = (getLayoutDirection() == LAYOUT_DIRECTION_RTL ? -half : half) / 2;
                canvas.drawLine(cx - reach, cy - half, cx + reach, cy, line);
                canvas.drawLine(cx + reach, cy, cx - reach, cy + half, line);
                return;
            }
            float size = 24 * density;
            WhatsNew.drawSliders(canvas, cx - size / 2, cy - size / 2, size, line, line, null);
        }
    }

    /**
     * The page, text and line colours of the screen the row joins, from Instagram's theme, or
     * Instagram's own light and dark values when the theme leaves one out.
     */
    private static final class Colors {
        final int background;
        final int title;
        final int summary;
        final int divider;

        private Colors(int background, int title, int summary, int divider) {
            this.background = background;
            this.title = title;
            this.summary = summary;
            this.divider = divider;
        }

        static Colors of(Context context) {
            int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            boolean dark = night == Configuration.UI_MODE_NIGHT_YES;
            return new Colors(
                    themeColor(context, android.R.attr.colorBackground, dark ? 0xFF000000 : 0xFFFFFFFF),
                    themeColor(context, android.R.attr.textColorPrimary, dark ? SystemColors.TEXT_ON_DARK : SystemColors.PREVIEW_DARK),
                    themeColor(context, android.R.attr.textColorSecondary, dark ? 0xFFA8A8A8 : 0xFF737373),
                    dark ? 0xFF262626 : 0xFFDBDBDB);
        }

        private static int themeColor(Context context, int attribute, int fallback) {
            TypedArray theme = context.obtainStyledAttributes(new int[]{attribute});
            try {
                return theme.getColor(0, fallback);
            } finally {
                theme.recycle();
            }
        }
    }
}
