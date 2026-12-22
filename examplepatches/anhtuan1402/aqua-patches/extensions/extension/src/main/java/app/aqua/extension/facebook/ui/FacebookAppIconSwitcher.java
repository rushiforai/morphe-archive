package app.aqua.extension.facebook.ui;

import android.app.Activity;
import android.app.Dialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.aqua.extension.facebook.settings.FacebookPrefs;
import app.aqua.extension.facebook.shared.FacebookEnv;
import app.aqua.extension.facebook.shared.FacebookUi;

/**
 * Unlocks Facebook's built-in alternate launcher app icons ({@code LoginActivity.*_ic} aliases)
 * directly from Aqua Settings with a visual preview grid and safe component toggling.
 */
public final class FacebookAppIconSwitcher {
    private static final String TAG = "AquaFbAppIcon";
    private static final String DEFAULT_ALIAS = "com.facebook.katana.LoginActivity";
    private static final String ALIAS_PREFIX = DEFAULT_ALIAS + ".";

    private FacebookAppIconSwitcher() { }

    public static final class IconEntry {
        public final String componentName;
        public final String label;
        public final Drawable icon;
        public final boolean active;

        IconEntry(String componentName, String label, Drawable icon, boolean active) {
            this.componentName = componentName;
            this.label = label;
            this.icon = icon;
            this.active = active;
        }
    }

    /** Returns true if this Facebook APK declares at least one alternate launcher icon alias. */
    public static boolean hasAlternateIcons(Context context) {
        return discoverIcons(context, false).size() > 1;
    }

    /** Returns the user-facing name of the currently active Facebook launcher icon. */
    public static String activeIconLabel(Context context, boolean vi) {
        for (IconEntry entry : discoverIcons(context, vi)) {
            if (entry.active) return entry.label;
        }
        return vi ? "Mặc định" : "Default";
    }

    /** Opens a visual 3-column Facebook-styled icon picker dialog. */
    public static void showIconPickerDialog(Activity activity, boolean dark, boolean vi, Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        List<IconEntry> entries = discoverIcons(activity, vi);
        if (entries.size() <= 1) {
            Toast.makeText(
                activity,
                vi ? "Phiên bản Facebook này không có icon thay thế"
                    : "No alternate app icons available in this Facebook build",
                Toast.LENGTH_SHORT
            ).show();
            return;
        }

        try {
            Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCanceledOnTouchOutside(true);

            int surfaceBg = dark ? 0xFF242526 : 0xFFFFFFFF;
            int surfaceStroke = dark ? 0xFF3A3B3C : 0x14000000;
            int titleColor = dark ? 0xFFE4E6EB : 0xFF050505;
            int subColor = dark ? 0xFFB0B3B8 : 0xFF65676B;
            int accent = FacebookUi.accent(dark);

            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(FacebookUi.roundedRect(
                surfaceBg,
                surfaceStroke,
                Math.max(1, FacebookUi.dp(activity, 1)),
                FacebookUi.dpF(activity, 20f)
            ));
            card.setPadding(
                FacebookUi.dp(activity, 18),
                FacebookUi.dp(activity, 18),
                FacebookUi.dp(activity, 18),
                FacebookUi.dp(activity, 14)
            );

            card.addView(FacebookUi.label(
                activity,
                vi ? "Đổi icon Facebook" : "Change Facebook app icon",
                17.5f,
                titleColor,
                true
            ));

            TextView note = FacebookUi.label(
                activity,
                vi ? "Chọn biểu tượng hiển thị ngoài màn hình chính (launcher có thể mất vài giây để cập nhật)."
                    : "Choose your home screen launcher icon (the launcher may take a few seconds to refresh).",
                12.5f,
                subColor,
                false
            );
            LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            noteLp.topMargin = FacebookUi.dp(activity, 4);
            noteLp.bottomMargin = FacebookUi.dp(activity, 14);
            card.addView(note, noteLp);

            ScrollView scroll = new ScrollView(activity);
            LinearLayout grid = new LinearLayout(activity);
            grid.setOrientation(LinearLayout.VERTICAL);

            int cols = 3;
            for (int rowStart = 0; rowStart < entries.size(); rowStart += cols) {
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                );
                rowLp.bottomMargin = FacebookUi.dp(activity, 10);

                for (int c = 0; c < cols; c++) {
                    int idx = rowStart + c;
                    LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                    );
                    if (c > 0) cellLp.leftMargin = FacebookUi.dp(activity, 8);

                    if (idx >= entries.size()) {
                        row.addView(new View(activity), cellLp);
                        continue;
                    }

                    IconEntry entry = entries.get(idx);
                    LinearLayout cell = new LinearLayout(activity);
                    cell.setOrientation(LinearLayout.VERTICAL);
                    cell.setGravity(Gravity.CENTER_HORIZONTAL);
                    cell.setPadding(
                        FacebookUi.dp(activity, 8),
                        FacebookUi.dp(activity, 10),
                        FacebookUi.dp(activity, 8),
                        FacebookUi.dp(activity, 10)
                    );
                    int cellBg = entry.active
                        ? (dark ? 0x264599FF : 0x160866FF)
                        : (dark ? 0xFF303134 : 0xFFF5F6F7);
                    int cellStroke = entry.active ? accent : (dark ? 0xFF3E4042 : 0x14000000);
                    int strokeW = entry.active ? FacebookUi.dp(activity, 2) : Math.max(1, FacebookUi.dp(activity, 1) / 2);
                    cell.setBackground(FacebookUi.roundedRect(cellBg, cellStroke, strokeW, FacebookUi.dpF(activity, 14f)));

                    ImageView iconView = new ImageView(activity);
                    iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    if (entry.icon != null) {
                        iconView.setImageDrawable(entry.icon);
                    }
                    float iconCorner = FacebookUi.dpF(activity, 13f);
                    iconView.setClipToOutline(true);
                    iconView.setOutlineProvider(new ViewOutlineProvider() {
                        @Override
                        public void getOutline(View view, Outline outline) {
                            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), iconCorner);
                        }
                    });
                    int iconSize = FacebookUi.dp(activity, 52);
                    cell.addView(iconView, new LinearLayout.LayoutParams(iconSize, iconSize));

                    TextView nameView = new TextView(activity);
                    nameView.setText(entry.label);
                    nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                    nameView.setTextColor(entry.active ? accent : titleColor);
                    nameView.setTypeface(entry.active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                    nameView.setGravity(Gravity.CENTER);
                    nameView.setSingleLine(true);
                    LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                    );
                    nameLp.topMargin = FacebookUi.dp(activity, 6);
                    cell.addView(nameView, nameLp);

                    cell.setOnClickListener(v -> {
                        boolean ok = applyIcon(activity, entry.componentName);
                        dialog.dismiss();
                        if (ok) {
                            Toast.makeText(
                                activity,
                                vi ? ("Đã đổi icon Facebook sang \"" + entry.label + "\"")
                                    : ("Changed Facebook icon to \"" + entry.label + "\""),
                                Toast.LENGTH_SHORT
                            ).show();
                            if (onChanged != null) onChanged.run();
                        } else {
                            Toast.makeText(
                                activity,
                                vi ? "Không thể đổi icon trên thiết bị này"
                                    : "Unable to change app icon on this device",
                                Toast.LENGTH_SHORT
                            ).show();
                        }
                    });

                    row.addView(cell, cellLp);
                }
                grid.addView(row, rowLp);
            }

            scroll.addView(grid);
            LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            card.addView(scroll, scrollLp);

            TextView closeBtn = FacebookUi.label(
                activity,
                vi ? "Đóng" : "Close",
                14.5f,
                accent,
                true
            );
            closeBtn.setGravity(Gravity.END);
            closeBtn.setPadding(
                FacebookUi.dp(activity, 12),
                FacebookUi.dp(activity, 10),
                FacebookUi.dp(activity, 6),
                FacebookUi.dp(activity, 4)
            );
            closeBtn.setOnClickListener(v -> dialog.dismiss());
            card.addView(closeBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            dialog.setContentView(card);
            dialog.show();
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(0));
                int maxW = Math.round(activity.getResources().getDisplayMetrics().widthPixels * 0.90f);
                window.setLayout(maxW, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
        } catch (Throwable failure) {
            Log.e(TAG, "Failed showing Facebook icon picker dialog", failure);
        }
    }

    /**
     * Stand-in for Facebook's calls to {@code PackageManager.setComponentEnabledSetting}.
     * Blocks Facebook's component manager from resetting the user's chosen launcher icon alias
     * back to the default icon.
     */
    public static void setComponentEnabledSetting(
        PackageManager pm,
        ComponentName component,
        int newState,
        int flags
    ) {
        if (shouldBlockComponentChange(component, newState)) return;
        pm.setComponentEnabledSetting(component, newState, flags);
    }

    /**
     * Stand-in for Facebook's calls to {@code PackageManager.setComponentEnabledSettings} (API 33+).
     */
    public static void setComponentEnabledSettings(
        PackageManager pm,
        List<PackageManager.ComponentEnabledSetting> settings
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || settings == null) {
            return;
        }
        List<PackageManager.ComponentEnabledSetting> kept = null;
        for (int i = 0; i < settings.size(); i++) {
            PackageManager.ComponentEnabledSetting setting = settings.get(i);
            boolean block = setting != null
                && shouldBlockComponentChange(setting.getComponentName(), setting.getEnabledState());
            if (block && kept == null) {
                kept = new ArrayList<>(settings.subList(0, i));
            } else if (!block && kept != null) {
                kept.add(setting);
            }
        }
        if (kept == null) {
            pm.setComponentEnabledSettings(settings);
        } else if (!kept.isEmpty()) {
            pm.setComponentEnabledSettings(kept);
        }
    }

    private static boolean shouldBlockComponentChange(ComponentName component, int newState) {
        try {
            if (component == null) return false;
            String name = component.getClassName();
            if (name == null) return false;
            boolean isDefault = DEFAULT_ALIAS.equals(name);
            boolean isAlias = name.startsWith(ALIAS_PREFIX);
            if (!isDefault && !isAlias) return false;

            SharedPreferences prefs = FacebookPrefs.of(null);
            String savedAlias = prefs != null ? prefs.getString(FacebookPrefs.APP_ICON_ALIAS, "") : "";
            if (savedAlias == null || savedAlias.isEmpty() || DEFAULT_ALIAS.equals(savedAlias)) {
                return false;
            }
            // User chose an alternate icon: block re-enabling default icon or disabling/changing
            // the chosen alias.
            if (isDefault) {
                return newState != PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
            }
            if (savedAlias.equals(name)) {
                return newState != PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
            }
            return newState == PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Switches the active launcher icon alias cleanly: enables the chosen component first
     * (with {@code DONT_KILL_APP}) before disabling all other launcher aliases so the app
     * never loses its launcher entry or gets terminated mid-switch.
     */
    public static boolean applyIcon(Context context, String chosenComponentName) {
        if (context == null || chosenComponentName == null) return false;
        try {
            PackageManager pm = context.getPackageName() != null ? context.getPackageManager() : null;
            if (pm == null) return false;
            String pkg = context.getPackageName();
            List<String> allAliases = allLauncherAliasNames(context);
            if (!allAliases.contains(chosenComponentName)) return false;

            SharedPreferences prefs = FacebookPrefs.of(context);
            if (prefs != null) {
                prefs.edit().putString(FacebookPrefs.APP_ICON_ALIAS, chosenComponentName).apply();
            }

            pm.setComponentEnabledSetting(
                new ComponentName(pkg, chosenComponentName),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            );
            for (String alias : allAliases) {
                if (alias.equals(chosenComponentName)) continue;
                pm.setComponentEnabledSetting(
                    new ComponentName(pkg, alias),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                );
            }
            return true;
        } catch (Throwable failure) {
            Log.e(TAG, "Failed switching Facebook app icon to " + chosenComponentName, failure);
            return false;
        }
    }

    private static List<String> allLauncherAliasNames(Context context) {
        List<String> names = new ArrayList<>();
        try {
            PackageManager pm = context.getPackageManager();
            Intent query = new Intent(Intent.ACTION_MAIN);
            query.addCategory(Intent.CATEGORY_LAUNCHER);
            query.setPackage(context.getPackageName());
            int flags = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N
                ? PackageManager.MATCH_DISABLED_COMPONENTS
                : PackageManager.GET_DISABLED_COMPONENTS;
            List<ResolveInfo> resolved = pm.queryIntentActivities(query, flags);
            Set<String> seen = new HashSet<>();
            for (ResolveInfo ri : resolved) {
                if (ri == null || ri.activityInfo == null) continue;
                String name = ri.activityInfo.name;
                if (name == null) continue;
                if ((name.equals(DEFAULT_ALIAS) || name.startsWith(ALIAS_PREFIX)) && seen.add(name)) {
                    names.add(name);
                }
            }
        } catch (Throwable ignored) {
        }
        return names;
    }

    private static List<IconEntry> discoverIcons(Context context, boolean vi) {
        List<IconEntry> entries = new ArrayList<>();
        if (context == null) return entries;
        try {
            PackageManager pm = context.getPackageManager();
            String pkg = context.getPackageName();
            Intent query = new Intent(Intent.ACTION_MAIN);
            query.addCategory(Intent.CATEGORY_LAUNCHER);
            query.setPackage(pkg);
            int flags = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N
                ? PackageManager.MATCH_DISABLED_COMPONENTS
                : PackageManager.GET_DISABLED_COMPONENTS;
            List<ResolveInfo> resolved = pm.queryIntentActivities(query, flags);

            int defaultIconRes = 0;
            for (ResolveInfo ri : resolved) {
                if (ri != null && ri.activityInfo != null && DEFAULT_ALIAS.equals(ri.activityInfo.name)) {
                    defaultIconRes = ri.activityInfo.icon;
                    break;
                }
            }

            Set<String> seenNames = new HashSet<>();
            Set<Integer> seenIconRes = new HashSet<>();
            if (defaultIconRes != 0) seenIconRes.add(defaultIconRes);

            for (ResolveInfo ri : resolved) {
                if (ri == null || ri.activityInfo == null) continue;
                ActivityInfo ai = ri.activityInfo;
                String name = ai.name;
                if (name == null) continue;
                boolean isDefault = DEFAULT_ALIAS.equals(name);
                if (!isDefault && !name.startsWith(ALIAS_PREFIX)) continue;
                if (!seenNames.add(name)) continue;

                boolean active = isComponentEnabled(pm, pkg, ai);
                // Deduplicate aliases sharing the exact same icon resource as the default icon
                // (e.g. blue_fb / katana) unless one of them is currently active.
                if (!isDefault && !active && ai.icon != 0 && !seenIconRes.add(ai.icon)) {
                    continue;
                }

                Drawable drawable = null;
                try {
                    drawable = ri.loadIcon(pm);
                } catch (Throwable ignored) {
                }
                entries.add(new IconEntry(name, formatLabel(name, vi), drawable, active));
            }

            Collections.sort(entries, new Comparator<IconEntry>() {
                @Override
                public int compare(IconEntry a, IconEntry b) {
                    if (DEFAULT_ALIAS.equals(a.componentName)) return -1;
                    if (DEFAULT_ALIAS.equals(b.componentName)) return 1;
                    return a.label.compareToIgnoreCase(b.label);
                }
            });
        } catch (Throwable failure) {
            Log.w(TAG, "Failed discovering Facebook app icons", failure);
        }
        return entries;
    }

    private static boolean isComponentEnabled(PackageManager pm, String pkg, ActivityInfo ai) {
        int state = pm.getComponentEnabledSetting(new ComponentName(pkg, ai.name));
        if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) return true;
        if (state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED) return false;
        return ai.enabled;
    }

    private static String formatLabel(String componentName, boolean vi) {
        if (DEFAULT_ALIAS.equals(componentName)) {
            return vi ? "Mặc định" : "Default";
        }
        String suffix = componentName.startsWith(ALIAS_PREFIX)
            ? componentName.substring(ALIAS_PREFIX.length())
            : componentName;
        switch (suffix) {
            case "dreamy_ic": return "Dreamy";
            case "fab_ic": return "Fab";
            case "fierce_ic": return "Fierce";
            case "loved_ic": return "Loved";
            case "quiet_cool": return "Quiet Cool";
            case "vaporwave_ic": return "Vaporwave";
            case "worldcup_ic": return "World Cup";
            case "blue_fb": return "Blue";
            case "katana": return "Classic";
            default: {
                String cleaned = suffix.replace("_ic", "").replace('_', ' ').trim();
                if (cleaned.isEmpty()) return suffix;
                String[] parts = cleaned.split("\\s+");
                StringBuilder sb = new StringBuilder();
                for (String p : parts) {
                    if (p.isEmpty()) continue;
                    if (sb.length() > 0) sb.append(' ');
                    sb.append(Character.toUpperCase(p.charAt(0)));
                    if (p.length() > 1) sb.append(p.substring(1).toLowerCase(Locale.US));
                }
                return sb.toString();
            }
        }
    }
}
