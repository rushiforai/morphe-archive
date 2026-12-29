package app.template.extension.phaseai;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The ways into the Morphe settings screen.
 *
 * <p>A long-press shortcut on the app's launcher icon (a dynamic shortcut, not a home-screen
 * icon) and a "Morphe settings" row at the top of the app's own settings screen, drawn over the
 * view the patch hands in. The row is added once per screen instance and tracked with a tag, so
 * re-runs and recreated screens don't stack copies.
 */
public final class PhaseAiSettingsEntry {
    static final String SHORTCUT_ID = "morphe_phaseai_settings";
    static final String ROW_TAG = "morphe_settings_row";
    static final String FAB_TAG = "morphe_phaseai_fab";

    private PhaseAiSettingsEntry() {}

    /**
     * Publishes (or relabels) the long-press launcher shortcut that opens [settingsActivity].
     * Never throws: a launcher that rejects dynamic shortcuts just loses that way in.
     */
    public static void publishLauncherShortcut(Context context, Class<?> settingsActivity) {
        // Shared Morphe shortcut (same id/label/icon across every bundle app), so the
        // generic and Phase AI entry points can never publish duplicate shortcuts.
        app.template.extension.shared.settings.MorpheShortcut.ensure(context, settingsActivity);
    }

    /** Removes our shortcut, if present. */
    public static void removeLauncherShortcut(Context context) {
        try {
            ShortcutManager manager = context.getSystemService(ShortcutManager.class);
            if (manager != null) {
                manager.removeDynamicShortcuts(java.util.Arrays.asList(
                        SHORTCUT_ID,
                        app.template.extension.shared.settings.MorpheShortcut.SHORTCUT_ID));
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Runs once per settings screen: on the next frame, wraps the activity's content view so the
     * Morphe settings row sits above it. Called from a patched settings screen's onCreate; the
     * post lets the host finish building its view first.
     */
    public static void decorateSettingsScreen(Activity activity, Class<?> settingsActivity) {
        try {
            if (activity == null || activity.isFinishing()) return;
            activity.getWindow().getDecorView().post(() -> decorateNow(activity, settingsActivity));
        } catch (Throwable failure) {
            android.util.Log.w("MorpheSettingsEntry", "Could not schedule the settings row", failure);
        }
    }

    private static void decorateNow(Activity activity, Class<?> settingsActivity) {
        try {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            ViewGroup content = activity.findViewById(android.R.id.content);
            if (content == null || content.getChildCount() == 0) return;
            View screen = content.getChildAt(0);
            if (screen == null || screen.findViewWithTag(ROW_TAG) != null) return;
            if (screen.getParent() != content) return; // the host replaced its content; leave it be

            View wrapped = wrapWithSettingsRow(activity, screen, settingsActivity);
            if (wrapped == screen) return;
            // Edge-to-edge hosts (MiniMax's SettingActivity) lay their content behind
            // the status bar. Push our wrapper below the status-bar inset so the row is
            // both visible and tappable; hosts already inset report zero overlap.
            if (wrapped instanceof LinearLayout) {
                int overlap = statusBarOverlap(activity, content);
                if (overlap > 0) ((LinearLayout) wrapped).setPadding(0, overlap, 0, 0);
            }
            content.removeAllViews();
            content.addView(wrapped, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } catch (Throwable failure) {
            android.util.Log.w("MorpheSettingsEntry", "Could not add the settings row", failure);
        }
    }

    /** Top system-bar inset that overlaps [content], or 0 when the host already insets it. */
    private static int statusBarOverlap(Activity activity, View content) {
        try {
            View decor = activity.getWindow() != null
                    ? activity.getWindow().getDecorView() : null;
            if (decor == null) return 0;
            android.view.WindowInsets insets = decor.getRootWindowInsets();
            if (insets == null) return 0;
            int insetTop = insets.getSystemWindowInsetTop();
            int[] location = new int[2];
            content.getLocationOnScreen(location);
            return Math.max(0, insetTop - location[1]);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * Returns [screen] in a column with the Morphe settings row above it, or [screen] as it
     * came when it already carries a row or has a parent of its own.
     */
    public static View wrapWithSettingsRow(Context context, View screen, Class<?> settingsActivity) {
        try {
            if (screen == null || screen.findViewWithTag(ROW_TAG) != null) return screen;
            LinearLayout column = new LinearLayout(context);
            column.setOrientation(LinearLayout.VERTICAL);
            column.addView(row(context, settingsActivity), new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            View divider = new View(context);
            divider.setBackgroundColor(dividerColor(context));
            column.addView(divider, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(context, 1))));
            // Detach first: the screen may still be attached (the decorate path) or not
            // (the onCreateView path); LinearLayout.addView refuses attached children.
            if (screen.getParent() instanceof ViewGroup) {
                ((ViewGroup) screen.getParent()).removeView(screen);
            }
            column.addView(screen, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            return column;
        } catch (Throwable failure) {
            android.util.Log.w("MorpheSettingsEntry", "Could not wrap the settings screen", failure);
            return screen;
        }
    }

    /** The "Morphe settings" row in the host theme's colours; opens [settingsActivity] when tapped. */
    private static View row(final Context context, final Class<?> settingsActivity) {
        LinearLayout rowLayout = new LinearLayout(context);
        rowLayout.setTag(ROW_TAG);
        rowLayout.setOrientation(LinearLayout.HORIZONTAL);
        rowLayout.setGravity(Gravity.CENTER_VERTICAL);
        rowLayout.setMinimumHeight(dp(context, 56));
        int pad = dp(context, 16);
        rowLayout.setPaddingRelative(pad, dp(context, 8), pad, dp(context, 8));
        StateListDrawable background = new StateListDrawable();
        background.addState(new int[]{android.R.attr.state_pressed},
                new ColorDrawable(pressedColor(context)));
        background.addState(new int[]{}, new ColorDrawable(Color.TRANSPARENT));
        rowLayout.setBackground(background);
        rowLayout.setClickable(true);
        rowLayout.setFocusable(true);

        ImageView markView = new ImageView(context);
        int size = dp(context, 26);
        markView.setImageDrawable(new android.graphics.drawable.BitmapDrawable(
                context.getResources(), mark(accentColor(context))));
        markView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams markSize = new LinearLayout.LayoutParams(size, size);
        markSize.setMarginEnd(dp(context, 16));
        rowLayout.addView(markView, markSize);

        TextView title = new TextView(context);
        title.setText("Morphe Settings");
        title.setTextColor(titleColor(context));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        rowLayout.addView(title, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView chevron = new TextView(context);
        chevron.setText("\u203A");
        chevron.setTextColor(summaryColor(context));
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        chevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        rowLayout.addView(chevron, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        rowLayout.setOnClickListener(tapped -> {
            try {
                Activity host = hostOf(context);
                if (host == null) return;
                host.startActivity(new Intent(host, settingsActivity));
            } catch (Throwable failure) {
                android.util.Log.w("MorpheSettingsEntry", "Could not open Morphe settings", failure);
            }
        });
        return rowLayout;
    }

    /** The activity behind [context], or null. */
    private static Activity hostOf(Context context) {
        while (context instanceof android.content.ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((android.content.ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    /** The host accent for the native-styled row/FAB, falling back to the shared accent. */
    private static int accentColor(Context context) {
        try {
            return app.template.extension.shared.settings.MorpheTheme.fromHostTheme(context).accent;
        } catch (Throwable ignored) {
            return 0xFF4A6CF7;
        }
    }

    /** A round "M" badge in the host accent, drawn so the entry needs no resource in the host APK. */
    private static Bitmap mark(int accent) {
        int size = 96;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint disc = new Paint(Paint.ANTI_ALIAS_FLAG);
        disc.setColor(accent);
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, disc);
        Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        text.setColor(app.template.extension.shared.settings.MorpheTheme.onAccentColor(accent));
        text.setTextAlign(Paint.Align.CENTER);
        text.setTypeface(Typeface.DEFAULT_BOLD);
        text.setTextSize(size * 0.5f);
        Paint.FontMetrics metrics = text.getFontMetrics();
        canvas.drawText("M", size / 2f, size / 2f - (metrics.ascent + metrics.descent) / 2f, text);
        return bitmap;
    }

    /**
     * Shows the shared non-movable Morphe "M" FAB in the host accent at the bottom-right
     * corner of the activity's content. Callers must invoke this only while the host is
     * on a settings surface, never on a main/home screen. Uses the same MorpheFab view/tag
     * as the generic menu, so page-scoped hooks and the shared controller never draw
     * duplicate or overlapping buttons.
     */
    public static void showFab(final Activity activity, final Class<?> settingsActivity) {
        if (activity == null || settingsActivity == null) return;
        try {
            activity.runOnUiThread(() -> {
                try {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    int accent = accentColor(activity);
                    app.template.extension.shared.settings.MorpheFab.attach(
                            activity, accent, settingsActivity.getName());
                } catch (Throwable failure) {
                    android.util.Log.w("MorpheSettingsEntry", "Could not show FAB", failure);
                }
            });
        } catch (Throwable failure) {
            android.util.Log.w("MorpheSettingsEntry", "Could not schedule FAB display", failure);
        }
    }

    /** Removes the FAB from the activity's decor/content tree (shared + legacy tags). */
    public static void hideFab(final Activity activity) {
        if (activity == null) return;
        try {
            activity.runOnUiThread(() -> {
                try {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    View decor = activity.getWindow() != null
                            ? activity.getWindow().getDecorView() : null;
                    if (decor instanceof ViewGroup) {
                        removeViewsWithTag((ViewGroup) decor,
                                app.template.extension.shared.settings.MorpheFab.TAG);
                        removeViewsWithTag((ViewGroup) decor, FAB_TAG);
                    }
                    ViewGroup content = activity.findViewById(android.R.id.content);
                    if (content != null) {
                        removeViewsWithTag(content,
                                app.template.extension.shared.settings.MorpheFab.TAG);
                        removeViewsWithTag(content, FAB_TAG);
                    }
                } catch (Throwable ignored) {
                    // Nothing to remove.
                }
            });
        } catch (Throwable ignored) {
            // Nothing to remove.
        }
    }

    private static void removeViewsWithTag(ViewGroup parent, String tag) {
        if (parent == null || tag == null) return;
        for (int i = parent.getChildCount() - 1; i >= 0; i--) {
            View child = parent.getChildAt(i);
            if (child == null) continue;
            if (tag.equals(child.getTag())) {
                parent.removeViewAt(i);
                continue;
            }
            if (child instanceof ViewGroup) removeViewsWithTag((ViewGroup) child, tag);
        }
    }

    /** Creates the circular FAB with "M" icon. */
    private static View createFab(final Activity activity, final Class<?> settingsActivity) {
        ImageView fab = new ImageView(activity);
        fab.setTag(FAB_TAG);
        int size = dp(activity, 56); // Material FAB size
        fab.setLayoutParams(new FrameLayout.LayoutParams(size, size, Gravity.BOTTOM | Gravity.END));
        // Create the circular background with M icon
        GradientDrawable circle = new GradientDrawable();
        int accent = app.template.extension.shared.settings.MorpheTheme.fromHostTheme(activity).accent;
        circle.setColor(accent); // host app accent, shared with the v1.2.0 Morphe FAB
        // SHAPE_OVAL is deprecated; use setCornerRadius for a circle shape
        circle.setShape(GradientDrawable.RECTANGLE); // base shape
        circle.setCornerRadius(size / 2f); // makes it a circle
        // Ripple effect for click feedback
        android.content.res.ColorStateList ripple = android.content.res.ColorStateList.valueOf(
                0x44FFFFFF);
        RippleDrawable rippleDrawable = new RippleDrawable(ripple, circle, null);
        fab.setImageDrawable(rippleDrawable);
        fab.setBackground(rippleDrawable);
        // Draw the M icon on the circle
        Bitmap icon = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(icon);
        Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        text.setColor(Color.WHITE);
        text.setTextAlign(Paint.Align.CENTER);
        text.setTypeface(Typeface.DEFAULT_BOLD);
        text.setTextSize(size * 0.5f);
        Paint.FontMetrics metrics = text.getFontMetrics();
        canvas.drawText("M", size / 2f, size / 2f - (metrics.ascent + metrics.descent) / 2f, text);
        // Use a LayerDrawable to combine the circle background and M icon
        android.graphics.drawable.LayerDrawable layerDrawable = new android.graphics.drawable.LayerDrawable(
                new android.graphics.drawable.Drawable[]{circle,
                        new android.graphics.drawable.BitmapDrawable(activity.getResources(), icon)});
        fab.setImageDrawable(layerDrawable);
        // Size and padding
        int pad = dp(activity, 4);
        fab.setPadding(pad, pad, pad, pad);
        // Click to open settings
        fab.setOnClickListener(v -> {
            try {
                activity.startActivity(new Intent(activity, settingsActivity));
            } catch (Throwable failure) {
                android.util.Log.w("MorpheSettingsEntry", "Could not open settings", failure);
            }
        });
        // Margins from edges
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) fab.getLayoutParams();
        lp.bottomMargin = dp(activity, 16) + getNavigationBarHeight(activity);
        lp.rightMargin = dp(activity, 16) + getStatusBarHeight(activity);
        // Elevation for Material look
        if (Build.VERSION.SDK_INT >= 21) {
            fab.setTranslationZ(dp(activity, 6));
        }
        return fab;
    }

    private static int getStatusBarHeight(Activity activity) {
        try {
            int resource = activity.getResources().getIdentifier(
                    "status_bar_height", "dimen", "android");
            return resource > 0 ? activity.getResources().getDimensionPixelSize(resource) : dp(activity, 24);
        } catch (Throwable ignored) {
            return dp(activity, 24);
        }
    }

    private static int getNavigationBarHeight(Activity activity) {
        try {
            int resource = activity.getResources().getIdentifier(
                    "navigation_bar_height", "dimen", "android");
            return resource > 0 ? activity.getResources().getDimensionPixelSize(resource) : dp(activity, 0);
        } catch (Throwable ignored) {
            return dp(activity, 0);
        }
    }

    private static int dp(Activity activity, int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }

    private static int themeColor(Context context, int attribute, int fallback) {
        try {
            TypedValue value = new TypedValue();
            if (context.getTheme().resolveAttribute(attribute, value, true)) {
                return value.data;
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private static int titleColor(Context context) {
        return themeColor(context, android.R.attr.textColorPrimary, 0xFF1C1B1F);
    }

    private static int summaryColor(Context context) {
        return themeColor(context, android.R.attr.textColorSecondary, 0xFF605D64);
    }

    private static int dividerColor(Context context) {
        return themeColor(context, android.R.attr.dividerHorizontal, 0xFFE0E0E0);
    }

    private static int pressedColor(Context context) {
        int base = summaryColor(context);
        return (base & 0x00FFFFFF) | 0x22000000;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}