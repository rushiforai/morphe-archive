package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Injects the clean "Patch settings" row at the top of SoundCloud's Settings screen.
 * Uses transparent surface when the host view already owns a live background so dynamic
 * cover-theme patches never flash black behind the row.
 */
@SuppressWarnings("unused")
public final class MorpheSettingsMenu {

    private static final String WRAPPER_TAG = "morphe_patch_settings_root";

    private MorpheSettingsMenu() {
    }

    public static View wrap(View original) {
        if (original == null) return null;
        if (WRAPPER_TAG.equals(original.getTag()) || original.findViewWithTag(WRAPPER_TAG) != null) {
            return original;
        }
        Context c = original.getContext();
        MorphePrefs.init(c);

        boolean night = isDarkTheme(c);
        int inkColor = night ? Color.WHITE : 0xFF161616;
        int dividerColor = night ? 0x1AFFFFFF : 0x14000000;

        LinearLayout group = new LinearLayout(c);
        group.setTag(WRAPPER_TAG);
        PatchMenu.followSurface(group);
        group.setOrientation(LinearLayout.VERTICAL);
        // Let the live Settings background (incl. DynamicCoverThemeManager) show through immediately
        group.setBackgroundColor(night && DynamicCoverThemeManager.surfaceOverride()!=0 ? resolveSurfaceBg(c,true) : hasVisibleBg(original) ? Color.TRANSPARENT : resolveSurfaceBg(c, night));

        TextView entry = new TextView(c);
        entry.setText(PatchStrings.get(c, "morphe_settings_title", "Patch settings"));
        entry.setTextColor(inkColor);
        entry.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        entry.setTypeface(Typeface.DEFAULT_BOLD);
        entry.setGravity(Gravity.CENTER_VERTICAL);
        entry.setPaddingRelative(dp(c, 16), dp(c, 4), dp(c, 16), dp(c, 4));

        int heightId = resId(c, "dimen", "placeholder_52");
        int minH = heightId != 0 ? c.getResources().getDimensionPixelSize(heightId) : dp(c, 52);
        entry.setMinHeight(Math.max(dp(c, 52), minH));

        int chevronId = resId(c, "drawable", "ic_actions_chevron_right");
        Drawable chevron = chevronId != 0 ? c.getDrawable(chevronId) : null;
        if (chevron == null) {
            chevron = chevronIcon(c, inkColor);
        } else {
            chevron = chevron.mutate();
            chevron.setTint(inkColor);
        }
        entry.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, chevron, null);
        entry.setBackground(new RippleDrawable(
                ColorStateList.valueOf(night ? 0x26FFFFFF : 0x1F000000),
                null,
                new ColorDrawable(Color.WHITE)));

        entry.setOnClickListener(v -> {
            Activity activity = findActivity(v.getContext());
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                MorpheSettingsDialog.show(activity);
            }
        });

        group.addView(entry, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View divider = new View(c);
        divider.setBackgroundColor(dividerColor);
        group.addView(divider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 1))));

        if (original instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) original;
            ViewGroup composeHolder = findComposeParent(parent, 0);
            if (composeHolder != null) {
                for (int i = 0; i < composeHolder.getChildCount(); i++) {
                    View child = composeHolder.getChildAt(i);
                    if (!child.getClass().getName().endsWith(".ComposeView")) continue;
                    if (hasVisibleBg(composeHolder) || hasVisibleBg(original)) {
                        group.setBackgroundColor(Color.TRANSPARENT);
                    }
                    ViewGroup.LayoutParams params = child.getLayoutParams();
                    composeHolder.removeViewAt(i);
                    group.addView(child, new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
                    composeHolder.addView(group, i, params);
                    return original;
                }
            }
        }

        group.addView(original, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return group;
    }

    private static boolean hasVisibleBg(View v) {
        if (v == null) return false;
        Drawable bg = v.getBackground();
        if (bg == null) return false;
        if (bg instanceof ColorDrawable) {
            return Color.alpha(((ColorDrawable) bg).getColor()) > 0;
        }
        return true;
    }

    private static ViewGroup findComposeParent(ViewGroup group, int depth) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getClass().getName().endsWith(".ComposeView")) {
                return group;
            }
        }
        if (depth >= 1) return null;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ViewGroup && !child.getClass().getName().contains("AppBarLayout")) {
                ViewGroup found = findComposeParent((ViewGroup) child, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    public static boolean isDarkTheme(Context c) {
        if (c == null) return true;
        if (c instanceof PatchMenu.OptionsActivity)
            return ((Activity)c).getIntent().getBooleanExtra("night",true);
        TypedValue bg = new TypedValue();
        try {
            if (c.getTheme().resolveAttribute(android.R.attr.colorBackground, bg, true)
                    && bg.type >= TypedValue.TYPE_FIRST_COLOR_INT
                    && bg.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return Color.luminance(bg.data) < 0.5f;
            }
        } catch (Throwable ignored) {
        }
        Configuration cfg = c.getResources().getConfiguration();
        return (cfg.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    public static int resolveSurfaceBg(Context c, boolean dark) {
        if (!dark) return 0xFFF2F2F7;
        int dynamic=DynamicCoverThemeManager.surfaceOverride();
        if (dynamic!=0) return dynamic;
        if (c != null && PatchMenu.hasTheme()) {
            android.content.SharedPreferences prefs = c.getSharedPreferences("nql_soundcloud",0);
            if (prefs.contains("dark")) return prefs.getInt("dark",0xff171717);
        }
        if (c != null) {
            int id = resId(c, "color", "dark_mode_surface");
            if (id != 0) {
                try {
                    return c.getResources().getColor(id, c.getTheme()) | 0xFF000000;
                } catch (Throwable ignored) {
                }
            }
        }
        return 0xFF101012;
    }

    public static int resolveCardBg(int bgColor, boolean dark) {
        if (!dark) return Color.WHITE;
        if (Color.luminance(bgColor) < 0.01f) {
            return 0xFF0E0E10;
        }
        return VisualizerConfig.lerpColor(bgColor, Color.WHITE, 0.07f);
    }

    public static int resolveAccentColor(Context c) {
        if (c != null) {
            int chosen = PatchMenu.accent(c);
            if (chosen != 0) return chosen;
        }
        if (c != null) {
            for (String name : new String[]{"shared_colors_special_action", "soundcloud_orange"}) {
                int id = resId(c, "color", name);
                if (id != 0) {
                    try {
                        int col = c.getResources().getColor(id, c.getTheme()) | 0xFF000000;
                        if (Color.red(col) != 0 || Color.green(col) != 0 || Color.blue(col) != 0) {
                            return col;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        return 0xFFFF5500;
    }

    static Activity findActivity(Context c) {
        for (int i = 0; i < 10 && c != null; i++) {
            if (c instanceof Activity) return (Activity) c;
            if (c instanceof ContextWrapper) {
                c = ((ContextWrapper) c).getBaseContext();
            } else {
                break;
            }
        }
        return null;
    }

    private static int resId(Context c, String type, String name) {
        return c.getResources().getIdentifier(name, type, c.getPackageName());
    }

    private static int dp(Context c, float n) {
        return Math.round(c.getResources().getDisplayMetrics().density * n);
    }

    private static Drawable chevronIcon(Context c, int color) {
        int size = dp(c, 22);
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        canvas.scale(size / 24f, size / 24f);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStrokeWidth(1.8f);
        p.setStrokeCap(Paint.Cap.ROUND);
        canvas.drawLine(9f, 6f, 15f, 12f, p);
        canvas.drawLine(15f, 12f, 9f, 18f, p);
        return new BitmapDrawable(c.getResources(), bmp);
    }
}