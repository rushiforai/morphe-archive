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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import app.aqua.extension.zalo.settings.AquaPrefs;
import app.aqua.extension.zalo.shared.ZaloEnv;

/**
 * Manages Zalo alternate launcher icons (Default, Nature, Glitch, Pixel, Custom),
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

    private static final String[] ALL_KEYS = {
        KEY_DEFAULT, KEY_NATURE, KEY_GLITCH, KEY_PIXEL, KEY_CUSTOM
    };
    private static final String[] ALL_ALIASES = {
        ALIAS_DEFAULT, ALIAS_NATURE, ALIAS_GLITCH, ALIAS_PIXEL, ALIAS_CUSTOM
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

    public static String getActiveKey(Context context) {
        if (context == null) return KEY_DEFAULT;
        String stored = AquaPrefs.of(context).getString(AquaPrefs.ZALO_APP_ICON, KEY_DEFAULT);
        return stored == null || stored.isEmpty() ? KEY_DEFAULT : stored;
    }

    public static String getActiveLabel(Context context, boolean vi) {
        String key = getActiveKey(context);
        if (KEY_NATURE.equals(key)) return vi ? "Thiên nhiên" : "Nature";
        if (KEY_GLITCH.equals(key)) return "Glitch";
        if (KEY_PIXEL.equals(key)) return "Pixel";
        if (KEY_CUSTOM.equals(key)) return vi ? "Ảnh cá nhân" : "Custom";
        return vi ? "Mặc định" : "Default";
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
                String activeAlias = aliasForKey(getActiveKey(ctx));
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
        List<IconChoice> choices = availableChoices(activity);
        String activeKey = getActiveKey(activity);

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
                ? "Đồng bộ biểu tượng màn hình mở và thông báo theo lựa chọn."
                : "Syncs splash screen and notification icon with your selection.");
            subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            subtitle.setTextColor(subColor);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            subLp.topMargin = ZaloUi.dp(activity, 4);
            subLp.bottomMargin = ZaloUi.dp(activity, 12);
            card.addView(subtitle, subLp);

            ScrollView scroll = new ScrollView(activity);
            LinearLayout rows = new LinearLayout(activity);
            rows.setOrientation(LinearLayout.VERTICAL);

            for (IconChoice choice : choices) {
                boolean selected = choice.key.equals(activeKey);
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(ZaloUi.dp(activity, 12), ZaloUi.dp(activity, 10), ZaloUi.dp(activity, 12), ZaloUi.dp(activity, 10));
                GradientDrawable rowBg = new GradientDrawable();
                rowBg.setCornerRadius(ZaloUi.dp(activity, 14));
                rowBg.setColor(selected ? (dark ? 0xFF2C3E50 : 0xFFEAF3FF) : Color.TRANSPARENT);
                if (selected) {
                    rowBg.setStroke(ZaloUi.dp(activity, 1), accent);
                }
                row.setBackground(rowBg);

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
                    ZaloUi.dp(activity, 44), ZaloUi.dp(activity, 44)
                );
                iconLp.rightMargin = ZaloUi.dp(activity, 12);
                row.addView(iconView, iconLp);

                TextView label = new TextView(activity);
                label.setText(vi ? choice.labelVi : choice.labelEn);
                label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                label.setTextColor(titleColor);
                label.setTypeface(label.getTypeface(), selected ? Typeface.BOLD : Typeface.NORMAL);
                row.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

                if (selected) {
                    TextView check = new TextView(activity);
                    check.setText("✓");
                    check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
                    check.setTextColor(accent);
                    check.setTypeface(check.getTypeface(), Typeface.BOLD);
                    row.addView(check);
                }

                row.setOnClickListener(v -> {
                    boolean ok = applyIcon(activity, choice.key);
                    dialog.dismiss();
                    if (ok) {
                        Toast.makeText(
                            activity,
                            vi ? "Đã đổi biểu tượng sang " + choice.labelVi + " (có thể mất vài giây để launcher cập nhật)"
                                : "Switched icon to " + choice.labelEn + " (launcher may take a few seconds)",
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

                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                );
                rowLp.bottomMargin = ZaloUi.dp(activity, 6);
                rows.addView(row, rowLp);
            }

            scroll.addView(rows);
            card.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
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
                window.setLayout(
                    Math.min(activity.getResources().getDisplayMetrics().widthPixels - ZaloUi.dp(activity, 40), ZaloUi.dp(activity, 380)),
                    ViewGroup.LayoutParams.WRAP_CONTENT
                );
            }
            dialog.show();
        } catch (Throwable t) {
            Log.e(TAG, "Failed to open icon picker", t);
        }
    }

    public static boolean applyIcon(Context context, String key) {
        if (context == null) return false;
        try {
            String targetAlias = aliasForKey(key);
            PackageManager pm = context.getPackageManager();
            String pkg = context.getPackageName();

            AquaPrefs.of(context).edit().putString(AquaPrefs.ZALO_APP_ICON, key).apply();

            for (String alias : ALL_ALIASES) {
                ComponentName cn = new ComponentName(pkg, alias);
                if (!aliasExists(pm, cn)) continue;
                int state = alias.equals(targetAlias)
                    ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    : PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
                pm.setComponentEnabledSetting(cn, state, PackageManager.DONT_KILL_APP);
            }
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to apply icon " + key, t);
            return false;
        }
    }

    private static List<IconChoice> availableChoices(Context context) {
        PackageManager pm = context.getPackageManager();
        String pkg = context.getPackageName();
        List<IconChoice> list = new ArrayList<>();
        list.add(new IconChoice(KEY_DEFAULT, ALIAS_DEFAULT, "Mặc định", "Default", 0xFF0068FF));
        if (aliasExists(pm, new ComponentName(pkg, ALIAS_NATURE))) {
            list.add(new IconChoice(KEY_NATURE, ALIAS_NATURE, "Thiên nhiên", "Nature", 0xFF2E7D32));
        }
        if (aliasExists(pm, new ComponentName(pkg, ALIAS_GLITCH))) {
            list.add(new IconChoice(KEY_GLITCH, ALIAS_GLITCH, "Glitch", "Glitch", 0xFFE91E63));
        }
        if (aliasExists(pm, new ComponentName(pkg, ALIAS_PIXEL))) {
            list.add(new IconChoice(KEY_PIXEL, ALIAS_PIXEL, "Pixel", "Pixel", 0xFF673AB7));
        }
        if (aliasExists(pm, new ComponentName(pkg, ALIAS_CUSTOM))) {
            list.add(new IconChoice(KEY_CUSTOM, ALIAS_CUSTOM, "Ảnh cá nhân", "Custom", 0xFF455A64));
        }
        return list;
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
        for (String alias : ALL_ALIASES) {
            if (alias.equals(className)) return true;
        }
        return false;
    }

    private static String aliasForKey(String key) {
        for (int i = 0; i < ALL_KEYS.length; i++) {
            if (ALL_KEYS[i].equals(key)) return ALL_ALIASES[i];
        }
        return ALIAS_DEFAULT;
    }
}
