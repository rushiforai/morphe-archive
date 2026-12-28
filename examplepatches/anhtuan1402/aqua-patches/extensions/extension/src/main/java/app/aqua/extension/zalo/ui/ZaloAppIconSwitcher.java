package app.aqua.extension.zalo.ui;

import android.app.Activity;
import android.app.Dialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.aqua.extension.zalo.settings.AquaPrefs;
import app.aqua.extension.zalo.shared.ZaloEnv;

/**
 * Manages Zalo alternate launcher icons,
 * keeps splash & notification icon resources in sync, and guards against unwanted alias resets.
 */
public final class ZaloAppIconSwitcher {
    private static final String TAG = "AquaZaloIcon";

    public static final String KEY_DEFAULT = "default";
    public static final String KEY_NATURE = "nature";
    public static final String KEY_GLITCH = "glitch";
    public static final String KEY_PIXEL = "pixel";
    public static final String KEY_CUSTOM = "custom";

    public static final String ALIAS_DEFAULT = "com.zing.zalo.ui.SplashActivity";
    public static final String ALIAS_NATURE = "com.zing.zalo.ui.SplashNature";
    public static final String ALIAS_GLITCH = "com.zing.zalo.ui.SplashGlitch";
    public static final String ALIAS_PIXEL = "com.zing.zalo.ui.SplashPixel";
    public static final String ALIAS_CUSTOM = "com.zing.zalo.ui.SplashCustom";

    private static final IconChoice DEFAULT_ICON =
        new IconChoice(KEY_DEFAULT, ALIAS_DEFAULT, "Mặc định", "Default", 0xFF0068FF);
    private static final IconChoice[] CHOICES = {
        DEFAULT_ICON,
        new IconChoice(KEY_NATURE, ALIAS_NATURE, "Thiên nhiên", "Nature", 0xFF2E7D32),
        new IconChoice(KEY_GLITCH, ALIAS_GLITCH, "Glitch", "Glitch", 0xFFE91E63),
        new IconChoice(KEY_PIXEL, ALIAS_PIXEL, "Pixel", "Pixel", 0xFF673AB7),
        new IconChoice("ocean", "com.zing.zalo.ui.SplashOcean", "Đại dương", "Ocean", 0xFF008CD9),
        new IconChoice("sunset", "com.zing.zalo.ui.SplashSunset", "Hoàng hôn", "Sunset", 0xFFFD664F),
        new IconChoice("midnight", "com.zing.zalo.ui.SplashMidnight", "Đêm khuya", "Midnight", 0xFF1F2460),
        new IconChoice("sakura", "com.zing.zalo.ui.SplashSakura", "Hoa anh đào", "Sakura", 0xFFFFAACF),
        new IconChoice("monochrome", "com.zing.zalo.ui.SplashMonochrome", "Đơn sắc", "Monochrome", 0xFF121214),
        new IconChoice(KEY_CUSTOM, ALIAS_CUSTOM, "Ảnh cá nhân", "Custom", 0xFF455A64)
    };

    private ZaloAppIconSwitcher() { }

    private static final class IconChoice {
        final String key;
        final String alias;
        final String labelVi;
        final String labelEn;
        final int previewColor;

        IconChoice(String key, String alias, String labelVi, String labelEn, int previewColor) {
            this.key = key;
            this.alias = alias;
            this.labelVi = labelVi;
            this.labelEn = labelEn;
            this.previewColor = previewColor;
        }
    }

    private static IconChoice choiceForKey(String key) {
        for (IconChoice choice : CHOICES) {
            if (choice.key.equals(key)) return choice;
        }
        return DEFAULT_ICON;
    }

    private static IconChoice activeChoice(Context context) {
        if (context == null) return DEFAULT_ICON;
        return choiceForKey(AquaPrefs.of(context).getString(AquaPrefs.ZALO_APP_ICON, KEY_DEFAULT));
    }

    public static String getActiveKey(Context context) {
        return activeChoice(context).key;
    }

    public static String getActiveLabel(Context context, boolean vi) {
        IconChoice choice = activeChoice(context);
        return vi ? choice.labelVi : choice.labelEn;
    }

    /** Returns the notification small icon resource ID synced with the selected app icon. */
    public static int resolveNotificationIcon(Context context, int originalIconRes) {
        if (context == null) return originalIconRes;
        if (!AquaPrefs.bool(context, AquaPrefs.ZALO_APP_ICON_SYNC_NOTIF, AquaPrefs.DEFAULT_ZALO_APP_ICON_SYNC_NOTIF)) {
            return originalIconRes;
        }
        String key = getActiveKey(context);
        if (KEY_DEFAULT.equals(key)) return originalIconRes;
        int resId = context.getResources().getIdentifier(
            "aqua_notif_icon_" + key, "drawable", context.getPackageName()
        );
        return resId != 0 ? resId : originalIconRes;
    }

    /** Guards PackageManager.setComponentEnabledSetting so Zalo cannot reset our chosen icon alias. */
    public static void guardedSetComponentEnabledSetting(
        PackageManager pm,
        ComponentName component,
        int newState,
        int flags
    ) {
        if (pm == null || component == null) return;
        String cls = component.getClassName();
        if (isManagedAlias(cls)) {
            Context ctx = ZaloEnv.appContext();
            if (ctx != null) {
                String activeAlias = activeChoice(ctx).alias;
                int expected = cls.equals(activeAlias)
                    ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    : PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
                if (newState != expected) {
                    return;
                }
            }
        }
        pm.setComponentEnabledSetting(component, newState, flags);
    }

    public static void showPickerDialog(Activity activity, boolean dark, boolean vi, Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        IconChoice active = activeChoice(activity);

        try {
            Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCanceledOnTouchOutside(true);

            int bg = dark ? 0xFF1C1C1E : 0xFFFFFFFF;
            int stroke = dark ? 0xFF333336 : 0x1A000000;
            int titleColor = dark ? 0xFFFFFFFF : 0xFF111111;
            int subColor = dark ? 0xFFAAAAAA : 0xFF666666;
            int accent = ZaloUi.accentColor(dark);

            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setColor(bg);
            cardBg.setCornerRadius(ZaloUi.dp(activity, 20));
            cardBg.setStroke(Math.max(1, ZaloUi.dp(activity, 1)), stroke);
            card.setBackground(cardBg);
            int pad = ZaloUi.dp(activity, 18);
            card.setPadding(pad, pad, pad, ZaloUi.dp(activity, 12));

            TextView title = new TextView(activity);
            title.setText(vi ? "Đổi biểu tượng Zalo" : "Change Zalo app icon");
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            title.setTypeface(title.getTypeface(), Typeface.BOLD);
            title.setTextColor(titleColor);
            card.addView(title);

            TextView subtitle = new TextView(activity);
            subtitle.setText(vi
                ? "Màn hình chính có thể mất vài giây để cập nhật."
                : "Your home screen may take a few seconds to update.");
            subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            subtitle.setTextColor(subColor);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            subLp.topMargin = ZaloUi.dp(activity, 4);
            subLp.bottomMargin = ZaloUi.dp(activity, 12);
            card.addView(subtitle, subLp);

            int width = Math.min(activity.getResources().getDisplayMetrics().widthPixels - ZaloUi.dp(activity, 40),
                ZaloUi.dp(activity, 380));
            float fontScale = activity.getResources().getConfiguration().fontScale;
            ScrollView scroll = new ScrollView(activity);
            GridLayout grid = new GridLayout(activity);
            grid.setColumnCount(width - pad * 2 >= ZaloUi.dp(activity, 276) * fontScale ? 3 : 2);

            for (IconChoice choice : CHOICES) {
                if (choice != DEFAULT_ICON && !aliasExists(activity.getPackageManager(),
                    new ComponentName(activity.getPackageName(), choice.alias))) continue;
                boolean selected = choice == active;
                LinearLayout tile = new LinearLayout(activity);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setGravity(Gravity.CENTER_HORIZONTAL);
                tile.setSelected(selected);
                tile.setPadding(0, ZaloUi.dp(activity, 10), 0, ZaloUi.dp(activity, 10));
                GradientDrawable tileBg = new GradientDrawable();
                tileBg.setCornerRadius(ZaloUi.dp(activity, 14));
                tileBg.setColor(selected ? (dark ? 0xFF2C3E50 : 0xFFEAF3FF) : Color.TRANSPARENT);
                if (selected) {
                    tileBg.setStroke(ZaloUi.dp(activity, 2), accent);
                }
                tile.setBackground(tileBg);

                ImageView iconView = new ImageView(activity);
                Drawable d = loadIconDrawable(activity, choice);
                if (d != null) {
                    iconView.setImageDrawable(d);
                } else {
                    GradientDrawable badge = new GradientDrawable();
                    badge.setShape(GradientDrawable.RECTANGLE);
                    badge.setCornerRadius(ZaloUi.dp(activity, 10));
                    badge.setColor(choice.previewColor);
                    iconView.setBackground(badge);
                }
                LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                    ZaloUi.dp(activity, 52), ZaloUi.dp(activity, 52)
                );
                iconLp.bottomMargin = ZaloUi.dp(activity, 6);
                tile.addView(iconView, iconLp);

                TextView label = new TextView(activity);
                label.setText(vi ? choice.labelVi : choice.labelEn);
                label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                label.setGravity(Gravity.CENTER);
                label.setTextColor(titleColor);
                label.setTypeface(label.getTypeface(), selected ? Typeface.BOLD : Typeface.NORMAL);
                tile.addView(label);

                tile.setOnClickListener(v -> {
                    boolean ok = applyIcon(activity, choice.key);
                    dialog.dismiss();
                    if (ok) {
                        Toast.makeText(
                            activity,
                            vi ? "Đã đổi biểu tượng sang " + choice.labelVi : "Switched icon to " + choice.labelEn,
                            Toast.LENGTH_SHORT
                        ).show();
                        if (onChanged != null) onChanged.run();
                    } else {
                        Toast.makeText(
                            activity,
                            vi ? "Không thể đổi biểu tượng" : "Failed to switch app icon",
                            Toast.LENGTH_SHORT
                        ).show();
                    }
                });

                GridLayout.LayoutParams cell = new GridLayout.LayoutParams();
                cell.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, GridLayout.FILL, 1f);
                cell.width = 0;
                cell.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                cell.bottomMargin = ZaloUi.dp(activity, 6);
                grid.addView(tile, cell);
            }

            scroll.addView(grid);
            card.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1
            ));

            TextView close = new TextView(activity);
            close.setText(vi ? "Đóng" : "Close");
            close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            close.setTextColor(accent);
            close.setGravity(Gravity.END);
            close.setPadding(ZaloUi.dp(activity, 8), ZaloUi.dp(activity, 10), ZaloUi.dp(activity, 8), ZaloUi.dp(activity, 4));
            close.setOnClickListener(v -> dialog.dismiss());
            card.addView(close);

            dialog.setContentView(card);
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
            dialog.show();
        } catch (Throwable t) {
            Log.e(TAG, "Failed to open icon picker", t);
        }
    }

    public static boolean applyIcon(Context context, String key) {
        if (context == null) return false;
        try {
            IconChoice target = choiceForKey(key);
            if (!target.key.equals(key)) return false;
            PackageManager pm = context.getPackageManager();
            String pkg = context.getPackageName();
            ComponentName targetComponent = new ComponentName(pkg, target.alias);
            if (!aliasExists(pm, targetComponent)) return false;

            // Keep a working launcher entry throughout the switch.
            pm.setComponentEnabledSetting(targetComponent, PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP);
            for (IconChoice choice : CHOICES) {
                if (choice == target) continue;
                ComponentName cn = new ComponentName(pkg, choice.alias);
                if (!aliasExists(pm, cn)) continue;
                pm.setComponentEnabledSetting(cn, PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP);
            }
            AquaPrefs.of(context).edit().putString(AquaPrefs.ZALO_APP_ICON, key).apply();
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to apply icon " + key, t);
            return false;
        }
    }

    private static Drawable loadIconDrawable(Context context, IconChoice choice) {
        try {
            if (KEY_DEFAULT.equals(choice.key)) {
                return context.getApplicationInfo().loadIcon(context.getPackageManager());
            }
            int resId = context.getResources().getIdentifier(
                "aqua_icon_" + choice.key, "drawable", context.getPackageName()
            );
            if (resId != 0) {
                return context.getResources().getDrawable(resId, context.getTheme());
            }
        } catch (Throwable ignored) { }
        return null;
    }

    @SuppressWarnings("deprecation")
    private static boolean aliasExists(PackageManager pm, ComponentName cn) {
        try {
            int flags = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N
                ? PackageManager.MATCH_DISABLED_COMPONENTS
                : PackageManager.GET_DISABLED_COMPONENTS;
            pm.getActivityInfo(cn, flags);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean isManagedAlias(String className) {
        for (IconChoice choice : CHOICES) {
            if (choice.alias.equals(className)) return true;
        }
        return false;
    }
}
