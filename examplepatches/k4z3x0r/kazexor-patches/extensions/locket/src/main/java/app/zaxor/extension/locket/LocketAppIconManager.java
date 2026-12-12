/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketAppIconManager.java
// Java / Android API 26+ / Dynamic 35-icon launcher alias manager & anti-reset guard

package app.zaxor.extension.locket;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Manages all 35 built-in {@code MainActivity*} launcher aliases declared in Locket's
 * {@code AndroidManifest.xml}.
 *
 * <p>100% non-root: uses standard Android {@link PackageManager#setComponentEnabledSetting}
 * with {@link PackageManager#DONT_KILL_APP} and mirrors the chosen icon into Locket's
 * {@code ChangeIconModule} SharedPreferences cache while preventing Locket's JS
 * {@code ChangeAppIconSheet} from silently resetting unlocked Gold/event icons back to
 * {@code Default} on startup.
 */
@SuppressWarnings("unused")
public final class LocketAppIconManager {

    public static final String DEFAULT_ICON = "Default";
    private static final String MAIN_ACTIVITY_PREFIX = "MainActivity";
    private static final String STOCK_ICON_PREFS = "ChangeIconModule";
    private static final String STOCK_ICON_KEY = "current_icon";
    static final String PREF_LOCKED_CUSTOM_ICON = "lp_custom_app_icon";

    private static volatile boolean allowInternalReset;

    public static final class IconItem {
        public final String iconName;
        public final String componentClassName;
        public final String displayLabel;
        public final String category;
        public final boolean active;
        public final Drawable iconDrawable;

        public IconItem(
                String iconName,
                String componentClassName,
                String displayLabel,
                String category,
                boolean active,
                Drawable iconDrawable
        ) {
            this.iconName = iconName;
            this.componentClassName = componentClassName;
            this.displayLabel = displayLabel;
            this.category = category;
            this.active = active;
            this.iconDrawable = iconDrawable;
        }
    }

    private LocketAppIconManager() {
    }

    /**
     * Hooked at instruction 0 of {@code ChangeIconModule.changeIcon(String)}.
     * Returns {@code true} to block an automatic JS reset to {@code "Default"} when the user
     * has intentionally chosen a custom icon via App Icon Studio.
     */
    public static boolean shouldBlockStockReset(String requestedIconName) {
        if (allowInternalReset) {
            return false;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.APP_ICON_STUDIO)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.APP_ICON_STUDIO)) {
            return false;
        }
        String locked = getLockedCustomIcon();
        if (locked.isEmpty() || DEFAULT_ICON.equalsIgnoreCase(locked)) {
            return false;
        }
        if (requestedIconName == null || DEFAULT_ICON.equalsIgnoreCase(requestedIconName.trim())) {
            LocketPatchesLogger.info("AppIcon", "Blocked automatic JS reset to Default (keeping locked icon: " + locked + ")");
            return true;
        }
        return false;
    }

    /**
     * Native 2.2.3+ anti-reset hook wrapping {@link PackageManager#setComponentEnabledSetting}.
     * Blocks Locket's own background icon-reconciliation job from disabling the user's locked
     * custom launcher alias or re-enabling {@code MainActivityDefault} without user consent.
     */
    public static void guardedSetComponentEnabledSetting(
            PackageManager pm,
            ComponentName componentName,
            int newState,
            int flags
    ) {
        if (pm == null || componentName == null) {
            return;
        }
        if (!allowInternalReset && shouldBlockNativeComponentChange(componentName.getClassName(), newState)) {
            LocketPatchesLogger.info("AppIcon", "Blocked Native 2.2.3 icon auto-reset on " + componentName.getClassName());
            return;
        }
        pm.setComponentEnabledSetting(componentName, newState, flags);
    }

    /** Pure-JVM decision helper for Native 2.2.3 launcher alias reset protection. */
    static boolean shouldBlockNativeComponentChange(String componentClassName, int newState) {
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.APP_ICON_STUDIO)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.APP_ICON_STUDIO)) {
            return false;
        }
        String locked = getLockedCustomIcon();
        if (locked.isEmpty() || DEFAULT_ICON.equalsIgnoreCase(locked)) {
            return false;
        }
        String targetIcon = extractIconName(componentClassName);
        if (targetIcon == null) {
            return false;
        }
        // Block disabling the user's locked custom icon or re-enabling Default automatically.
        if (locked.equalsIgnoreCase(targetIcon) && newState == PackageManager.COMPONENT_ENABLED_STATE_DISABLED) {
            return true;
        }
        return DEFAULT_ICON.equalsIgnoreCase(targetIcon)
                && newState == PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
    }

    /** Returns the user's locked custom icon name (empty if using Default / stock). */
    public static String getLockedCustomIcon() {
        return LocketPatchesSettings.getExtraString(PREF_LOCKED_CUSTOM_ICON, "");
    }

    /** Discovers all launcher icon aliases currently present in the installed APK manifest. */
    public static List<IconItem> discoverAvailableIcons(Context context) {
        List<IconItem> result = new ArrayList<>();
        if (context == null) {
            return result;
        }
        PackageManager pm = context.getPackageManager();
        String pkg = context.getPackageName();
        String activeIcon = getActiveIconName(context);

        try {
            int flags = PackageManager.GET_ACTIVITIES | PackageManager.MATCH_DISABLED_COMPONENTS;
            PackageInfo pi = pm.getPackageInfo(pkg, flags);
            ActivityInfo[] activities = pi != null ? pi.activities : null;
            if (activities == null) {
                return result;
            }
            for (ActivityInfo info : activities) {
                if (info == null || info.name == null) {
                    continue;
                }
                String iconName = extractIconName(info.name);
                if (iconName == null) {
                    continue;
                }
                Drawable drawable = null;
                try {
                    drawable = info.loadIcon(pm);
                } catch (Throwable ignored) {
                }
                boolean isCurrent = iconName.equalsIgnoreCase(activeIcon);
                result.add(new IconItem(
                        iconName,
                        info.name,
                        formatDisplayLabel(iconName),
                        categorizeIcon(iconName),
                        isCurrent,
                        drawable
                ));
            }
        } catch (Throwable t) {
            LocketPatchesLogger.warn("AppIcon", "Failed to enumerate app icons: " + t.getMessage());
        }

        Collections.sort(result, new Comparator<IconItem>() {
            @Override
            public int compare(IconItem a, IconItem b) {
                int rankA = categoryOrder(a.category);
                int rankB = categoryOrder(b.category);
                if (rankA != rankB) {
                    return Integer.compare(rankA, rankB);
                }
                if (DEFAULT_ICON.equals(a.iconName) && !DEFAULT_ICON.equals(b.iconName)) {
                    return -1;
                }
                if (DEFAULT_ICON.equals(b.iconName) && !DEFAULT_ICON.equals(a.iconName)) {
                    return 1;
                }
                return a.displayLabel.compareToIgnoreCase(b.displayLabel);
            }
        });
        return result;
    }

    /** Queries Android PackageManager for the currently enabled MainActivity* alias. */
    public static String getActiveIconName(Context context) {
        if (context == null) {
            return DEFAULT_ICON;
        }
        PackageManager pm = context.getPackageManager();
        String pkg = context.getPackageName();
        try {
            int flags = PackageManager.GET_ACTIVITIES | PackageManager.MATCH_DISABLED_COMPONENTS;
            PackageInfo pi = pm.getPackageInfo(pkg, flags);
            if (pi != null && pi.activities != null) {
                for (ActivityInfo info : pi.activities) {
                    if (info == null || info.name == null) {
                        continue;
                    }
                    String iconName = extractIconName(info.name);
                    if (iconName == null) {
                        continue;
                    }
                    int state = pm.getComponentEnabledSetting(new ComponentName(pkg, info.name));
                    if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                        return iconName;
                    }
                    if (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && info.enabled) {
                        return iconName;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        String locked = getLockedCustomIcon();
        return locked.isEmpty() ? DEFAULT_ICON : locked;
    }

    /**
     * Switches the launcher icon immediately to [targetIconName] (e.g. {@code "BlackOnGold"} or
     * {@code "Default"}) using {@link PackageManager#DONT_KILL_APP}.
     */
    public static boolean applyIcon(Context context, String targetIconName) {
        if (context == null || targetIconName == null || targetIconName.trim().isEmpty()) {
            return false;
        }
        String cleanTarget = targetIconName.trim();
        PackageManager pm = context.getPackageManager();
        String pkg = context.getPackageName();
        List<IconItem> all = discoverAvailableIcons(context);
        IconItem chosen = null;
        for (IconItem item : all) {
            if (item.iconName.equalsIgnoreCase(cleanTarget)) {
                chosen = item;
                break;
            }
        }
        if (chosen == null) {
            LocketPatchesLogger.warn("AppIcon", "Requested icon alias not found in manifest: " + cleanTarget);
            return false;
        }

        allowInternalReset = true;
        try {
            // Enable the target alias first so Android Launcher always sees >= 1 active launcher entry.
            pm.setComponentEnabledSetting(
                    new ComponentName(pkg, chosen.componentClassName),
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP
            );
            for (IconItem item : all) {
                if (item.componentClassName.equals(chosen.componentClassName)) {
                    continue;
                }
                ComponentName cn = new ComponentName(pkg, item.componentClassName);
                int state = pm.getComponentEnabledSetting(cn);
                boolean alreadyDisabledByManifestDefault =
                        state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
                                && !DEFAULT_ICON.equalsIgnoreCase(item.iconName);
                if (state != PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                        && !alreadyDisabledByManifestDefault) {
                    pm.setComponentEnabledSetting(
                            cn,
                            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                            PackageManager.DONT_KILL_APP
                    );
                }
            }

            // Mirror into stock ChangeIconModule SharedPreferences so JS UI agrees with launcher state.
            try {
                SharedPreferences stockPrefs = context.getSharedPreferences(STOCK_ICON_PREFS, Context.MODE_PRIVATE);
                stockPrefs.edit().putString(STOCK_ICON_KEY, chosen.iconName).commit();
            } catch (Throwable ignored) {
            }

            // Lock custom choice (or clear lock when returning to Default).
            if (DEFAULT_ICON.equalsIgnoreCase(chosen.iconName)) {
                LocketPatchesSettings.setExtraString(context, PREF_LOCKED_CUSTOM_ICON, "");
            } else {
                LocketPatchesSettings.setExtraString(context, PREF_LOCKED_CUSTOM_ICON, chosen.iconName);
            }
            LocketPatchesLogger.info("AppIcon", "Switched launcher icon -> " + chosen.iconName);
            return true;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("AppIcon", "Failed to apply icon " + chosen.iconName + ": " + t.getMessage());
            return false;
        } finally {
            allowInternalReset = false;
        }
    }

    /** Extracts the icon suffix from {@code com.locket.Locket.MainActivity<Name>}; returns {@code null} for plain MainActivity. */
    public static String extractIconName(String fullClassName) {
        if (fullClassName == null || fullClassName.isEmpty()) {
            return null;
        }
        int lastDot = fullClassName.lastIndexOf('.');
        String simple = lastDot >= 0 ? fullClassName.substring(lastDot + 1) : fullClassName;
        if (!simple.startsWith(MAIN_ACTIVITY_PREFIX) || simple.length() <= MAIN_ACTIVITY_PREFIX.length()) {
            return null;
        }
        return simple.substring(MAIN_ACTIVITY_PREFIX.length());
    }

    /** Formats a camel-case manifest alias like {@code GoldOnBlackOutline} into {@code Gold On Black Outline}. */
    public static String formatDisplayLabel(String iconName) {
        if (iconName == null || iconName.isEmpty()) {
            return DEFAULT_ICON;
        }
        if ("YearOfTheHorse".equals(iconName)) {
            return "Year of the Horse";
        }
        if ("NoteBook".equals(iconName)) {
            return "Notebook";
        }
        StringBuilder out = new StringBuilder(iconName.length() + 6);
        for (int i = 0; i < iconName.length(); i++) {
            char c = iconName.charAt(i);
            if (i > 0) {
                char prev = iconName.charAt(i - 1);
                boolean upperAfterLower = Character.isUpperCase(c) && Character.isLowerCase(prev);
                boolean digitBoundary = (Character.isDigit(c) && !Character.isDigit(prev))
                        || (!Character.isDigit(c) && Character.isDigit(prev) && c != 'd' && c != 'D');
                if (upperAfterLower || digitBoundary) {
                    out.append(' ');
                }
            }
            out.append(c);
        }
        return out.toString().replace("Gem Bg ", "Gem ").replace("3d ", "3D ").replace("3d", "3D");
    }

    /** Groups manifest icon aliases into clean user-friendly collections. */
    public static String categorizeIcon(String iconName) {
        if (iconName == null) {
            return "Special";
        }
        String low = iconName.toLowerCase(Locale.US);
        if (low.equals("default") || low.contains("gold") || low.equals("pendant")) {
            return "Gold & Classic";
        }
        if (low.startsWith("pastel3d")) {
            return "3D Pastel";
        }
        if (low.startsWith("neon") || low.startsWith("waves")) {
            return "Neon & Waves";
        }
        if (low.startsWith("flowers") || low.startsWith("gembg")) {
            return "Flowers & Gems";
        }
        if (low.startsWith("flat")) {
            return "Minimal Flat";
        }
        return "Special";
    }

    private static int categoryOrder(String category) {
        if ("Gold & Classic".equals(category)) return 0;
        if ("3D Pastel".equals(category)) return 1;
        if ("Neon & Waves".equals(category)) return 2;
        if ("Flowers & Gems".equals(category)) return 3;
        if ("Minimal Flat".equals(category)) return 4;
        return 5;
    }
}
