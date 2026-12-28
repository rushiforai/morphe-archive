/*
 * Copyright (C) 2026 lavinhoque33
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-30.
 * Modified by lavinhoque33, 2026-12-03.
 * Modified by lavin33, 2026-12-04.
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Additional Terms & Attribution Requirements
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Source Credit Preservation (Section 7(b)): This specific copyright notice
 *    and the list of original authors above must be preserved in any copy
 *    or derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin & Modification Marking (Section 7(c)): Modified versions must be
 *    clearly marked as such (e.g., by adding a "Modified by" line or a new
 *    copyright notice) and must not be misrepresented as the original work.
 *
 * 3. Version Control Attribution (Section 7(b)): Any ports or substantial
 *    modifications must retain historical authorship credit in version control
 *    systems (e.g., Git), listing original author(s) appropriately and
 *    modifiers as committers or co-authors.
 *
 * 4. User Interface Attribution (Section 7(b)): Any works containing or
 *    derived from this material must maintain a visible credit or
 *    acknowledgment to the original author(s) within the application's
 *    user interface (e.g., in an "About" or "Credits" section).
 */

package app.morphe.extension.youtube.settings.icons;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Gives the preferences of the RVX settings the icons and the rows of the selected style.
 * <p>
 * The preferences of the patch have the regular icons, and with every icon on, which is the default.
 * This sets the icons of the other styles and takes them off for fewer icons, see the
 * 'Visual preferences icons' patch. The icons are plain drawables, so they are set as a resource of the
 * preference, and a preference that has the icon of another one is found in {@link #ALIASES_ARRAY}.
 */
@SuppressWarnings("deprecation")
public final class SettingsIcons {

    private static final String ICON_SUFFIX = "_icon";

    /**
     * Keys of the preferences that open a screen of the RVX settings, which have an icon without the full set.
     */
    private static final String PARENT_KEYS_ARRAY = "revanced_settings_icon_parent_keys";

    /**
     * Preferences that have the icon of another preference, as {@code key=key of the icon}.
     */
    private static final String ALIASES_ARRAY = "revanced_settings_icon_aliases";

    private static final String ABOUT_KEY_PREFIX = "revanced_about_";

    private static final String SEARCH_ICON = "revanced_settings_search_icon";

    private static final String BACK_ICON = "revanced_settings_toolbar_arrow_left";

    private static final String RVX_ENTRY_ICON = "revanced_settings_key_icon";

    private static final String RVX_ENTRY_CAIRO_ICON = "revanced_settings_cairo_key_icon";

    private static final String ROW_WITH_ICON = "revanced_preference_stock_icon";

    // The row of the 48 dp icons of the regular and bold styles, with the margins of ROW_WITH_ICON.
    private static final String ROW_WITH_BOX_ICON = "revanced_preference_regular_icon";

    // Keeps the space of the icon without one, so rows with and without an icon line up.
    private static final String ROW_RESERVED_ICON = "revanced_preference_reserved_icon";

    private static final String ROW_WITHOUT_ICON = "revanced_preference_no_icon";

    private static Map<String, String> aliases;

    private SettingsIcons() {
    }

    /**
     * Injection point.
     * Called once the preferences of the RVX settings are inflated.
     * <p>
     * Without every icon, a row that opens a screen keeps its icon, and the other rows lose the icon
     * and the space of it, apart from the rows of {@link #PARENT_KEYS_ARRAY}.
     * Every row that keeps an icon gets the row of the style, so the icon and the label have the margins of
     * the app's own settings in every style.
     */
    public static void apply(PreferenceScreen root) {
        SettingsIconStyle style = Settings.SETTINGS_ICON_STYLE.get();
        boolean applyToAll = Settings.SETTINGS_ICON_APPLY_TO_ALL.get();

        if (style == SettingsIconStyle.YOUTUBE) {
            applyYouTubeStyle(root, applyToAll);
            return;
        }

        Set<String> parentKeys = applyToAll ? null : new HashSet<>(Arrays.asList(getParentKeys()));
        int iconRow = getIconRowLayoutIdentifier(style);
        Set<Integer> defaultLayouts = iconRow == 0 ? Collections.emptySet() : getDefaultLayouts(root);

        for (Preference row : getRows(root)) {
            String key = row.getKey();
            if (key == null) continue;

            int icon = getIconIdentifier(key);
            if (icon == 0) continue;

            if (parentKeys != null && !(row instanceof PreferenceScreen) && !parentKeys.contains(key)) {
                clearIcon(row);
                continue;
            }

            // The preferences have every regular icon already.
            if (style != SettingsIconStyle.REGULAR) {
                row.setIcon(icon);
            }

            if (iconRow != 0 && defaultLayouts.contains(row.getLayoutResource())) {
                setIconLayout(row, iconRow);
            }
        }
    }

    /**
     * The row that has the margins of the app's own settings, for the icons of a style: the one of the stock-size
     * icons, or the one of the 48 dp icons of the regular and bold styles.
     *
     * @return The layout, or 0 if the app has none.
     */
    public static int getIconRowLayoutIdentifier(SettingsIconStyle style) {
        return ResourceUtils.getLayoutIdentifier(style.stockSize ? ROW_WITH_ICON : ROW_WITH_BOX_ICON);
    }

    /**
     * The search icon of the selected style, for a view that has no tint of the toolbar.
     *
     * @return The resource of the icon, or 0 if the app has none.
     */
    public static int getSearchIconIdentifier() {
        return ResourceUtils.getDrawableIdentifier(getToolbarIconName(SEARCH_ICON));
    }

    /**
     * The search icon of the selected style, in the color of the toolbar.
     */
    public static Drawable getSearchIconDrawable() {
        return getToolbarIconDrawable(SEARCH_ICON);
    }

    /**
     * The back arrow of the selected style, in the color of the toolbar.
     */
    public static Drawable getBackButtonDrawable() {
        return getToolbarIconDrawable(BACK_ICON);
    }

    private static Drawable getToolbarIconDrawable(String name) {
        Drawable icon = ResourceUtils.getDrawable(getToolbarIconName(name));
        if (icon == null) return null;

        Drawable mutated = icon.mutate();
        mutated.setTint(BaseThemeUtils.getAppForegroundColor());
        return mutated;
    }

    /**
     * The icons of the toolbar are plain drawables, and the bold icon is beside the regular one,
     * which has the name of the toolbar icon. The regular style and an app without the bold icon use it.
     */
    private static String getToolbarIconName(String name) {
        if (!Settings.SETTINGS_ICON_STYLE.get().isBold()) return name;

        String bold = name + SettingsIconStyle.BOLD.suffix;
        return ResourceUtils.getDrawableIdentifier(bold) != 0 ? bold : name;
    }

    /**
     * The YouTube style has icons on the preferences that open a screen and on the about rows, and
     * keeps the space of the icons on the other rows of a screen that has any. Without every icon,
     * only the preferences that open a screen have one.
     */
    private static void applyYouTubeStyle(PreferenceScreen root, boolean applyToAll) {
        int iconRow = ResourceUtils.getLayoutIdentifier(ROW_WITH_ICON);
        int reservedRow = ResourceUtils.getLayoutIdentifier(ROW_RESERVED_ICON);
        int rowWithoutIcon = ResourceUtils.getLayoutIdentifier(ROW_WITHOUT_ICON);
        Set<Integer> defaultLayouts = getDefaultLayouts(root);

        for (PreferenceScreen screen : getScreens(root)) {
            List<Preference> rows = getScreenRows(screen);

            boolean hasIcons = false;
            for (Preference row : rows) {
                hasIcons |= isIconRow(row, applyToAll);
            }

            for (Preference row : rows) {
                clearIcon(row);

                boolean iconRowOfScreen = isIconRow(row, applyToAll);
                if (iconRowOfScreen) {
                    int icon = getIconIdentifier(row.getKey());
                    if (icon != 0) row.setIcon(icon);
                }

                int layout = iconRowOfScreen ? iconRow : (hasIcons ? reservedRow : rowWithoutIcon);
                if (layout != 0 && defaultLayouts.contains(row.getLayoutResource())) {
                    setIconLayout(row, layout);
                }
            }
        }
    }

    static void setIconLayout(Preference row, int layout) {
        if (row.getLayoutResource() == layout) return;

        // setLayoutResource disables recycling. That replaces the pressed row on a preference change,
        // losing both the highlight and the switch thumb animation. We choose the layout before the
        // adapter records its view types, so keep the preference's original recycling policy.
        boolean recyclable = row.isRecycleEnabled();
        row.setLayoutResource(layout);
        if (recyclable) row.setRecycleEnabled(true);
    }

    /**
     * About is informational, so its rows keep their icons like the rows that open a screen.
     */
    private static boolean isIconRow(Preference row, boolean applyToAll) {
        String key = row.getKey();
        return row instanceof PreferenceScreen
                || (applyToAll && key != null && key.startsWith(ABOUT_KEY_PREFIX));
    }

    /**
     * Takes the icon off a preference. {@code setIcon(null)} alone keeps the icon the XML of the preference has,
     * as that one is a resource, and a resource is only set to none by {@code setIcon(0)}.
     */
    private static void clearIcon(Preference row) {
        try {
            row.setIcon(0);
        } catch (Resources.NotFoundException ex) {
            // The preference has no icon resource by now, it is the drawable of it that does not exist.
        }

        row.setIcon((Drawable) null);
    }

    /**
     * The icon of a preference in the selected style.
     *
     * @return The drawable, or 0 if the preference has no icon.
     */
    public static int getIconIdentifier(String key) {
        return getIconIdentifier(key, Settings.SETTINGS_ICON_STYLE.get());
    }

    /**
     * The icon of a preference in a style, such as for the previews of the styles.
     *
     * @return The drawable, or 0 if the preference has no icon.
     */
    public static int getIconIdentifier(String key, SettingsIconStyle style) {
        String regular = getIconKey(key) + ICON_SUFFIX;

        if (style == SettingsIconStyle.YOUTUBE) {
            // The icons of the app are for one preference each, the rounded icons are the ones for all.
            return firstIdentifier(
                    key + ICON_SUFFIX + SettingsIconStyle.YOUTUBE.suffix,
                    regular + SettingsIconStyle.BOLD_STOCK.suffix,
                    regular
            );
        }

        // The regular icon is the one that has no suffix.
        if (style == SettingsIconStyle.REGULAR) return ResourceUtils.getDrawableIdentifier(regular);

        return firstIdentifier(regular + style.suffix, regular);
    }

    /**
     * The icon of the RVX settings entry in the selected style.
     *
     * @param cairo Whether it is the icon of the Cairo layout of the entry, which is smaller.
     * @return The drawable, or 0 if the plain icon of the entry is the one to show.
     */
    public static int getRvxEntryIconIdentifier(boolean cairo) {
        SettingsIconStyle style = Settings.SETTINGS_ICON_STYLE.get();
        RvxSettingsIcon menuIcon = Settings.SETTINGS_MENU_ICON.get();

        if (style == SettingsIconStyle.REGULAR && menuIcon == RvxSettingsIcon.EXTENSION) return 0;

        return getRvxEntryIconIdentifier(menuIcon, style, cairo);
    }

    /**
     * The icon that a choice of the RVX settings menu icon puts on the RVX settings entry in the selected style,
     * such as for the previews of the choices. Unlike {@link #getRvxEntryIconIdentifier(boolean)}, the plain
     * icon of the entry is a drawable of its own here.
     *
     * @return The drawable, or 0 if the app has none for the choice.
     */
    public static int getRvxEntryIconPreviewIdentifier(RvxSettingsIcon menuIcon) {
        return getRvxEntryIconIdentifier(menuIcon, Settings.SETTINGS_ICON_STYLE.get(), false);
    }

    private static int getRvxEntryIconIdentifier(RvxSettingsIcon menuIcon, SettingsIconStyle style, boolean cairo) {
        String entry = cairo ? RVX_ENTRY_CAIRO_ICON : RVX_ENTRY_ICON;
        String icon = entry + "_" + menuIcon.drawableName;
        String defaultIcon = entry + "_" + RvxSettingsIcon.EXTENSION.drawableName;

        if (style == SettingsIconStyle.YOUTUBE) {
            // The app's own icon of the entry, where the app has one.
            return firstIdentifier(
                    entry + SettingsIconStyle.YOUTUBE.suffix,
                    icon + SettingsIconStyle.BOLD_STOCK.suffix,
                    defaultIcon + SettingsIconStyle.BOLD_STOCK.suffix
            );
        }

        return firstIdentifier(
                icon + style.suffix,
                icon + SettingsIconStyle.REGULAR.suffix,
                defaultIcon + SettingsIconStyle.REGULAR.suffix
        );
    }

    private static int firstIdentifier(String... drawableNames) {
        for (String drawableName : drawableNames) {
            int identifier = ResourceUtils.getDrawableIdentifier(drawableName);
            if (identifier != 0) return identifier;
        }

        return 0;
    }

    /**
     * The key of the preference that has the drawable of the icon, which is the preference itself
     * unless it has the icon of another one.
     */
    private static String getIconKey(String key) {
        if (aliases == null) {
            Map<String, String> loaded = new HashMap<>();

            String[] entries = ResourceUtils.getStringArray(ALIASES_ARRAY);
            if (entries != null) {
                for (String entry : entries) {
                    int separator = entry.indexOf('=');
                    if (separator > 0) loaded.put(entry.substring(0, separator), entry.substring(separator + 1));
                }
            }

            aliases = loaded;
        }

        String iconKey = aliases.get(key);
        return iconKey == null ? key : iconKey;
    }

    private static String[] getParentKeys() {
        String[] keys = ResourceUtils.getStringArray(PARENT_KEYS_ARRAY);
        return keys == null ? new String[0] : keys;
    }

    /**
     * The layouts a preference has without one of its own, as the patch only changes those.
     */
    private static Set<Integer> getDefaultLayouts(PreferenceScreen root) {
        Context context = root.getContext();

        Set<Integer> layouts = new HashSet<>();
        layouts.add(root.getLayoutResource());
        layouts.add(new Preference(context).getLayoutResource());
        layouts.add(new SwitchPreference(context).getLayoutResource());
        layouts.add(new ListPreference(context).getLayoutResource());
        return layouts;
    }

    /**
     * Every preference that is a row of a screen, which is not a category.
     */
    private static List<Preference> getRows(PreferenceGroup group) {
        List<Preference> rows = new ArrayList<>();
        collectRows(group, rows);
        return rows;
    }

    private static void collectRows(PreferenceGroup group, List<Preference> rows) {
        for (int i = 0, count = group.getPreferenceCount(); i < count; i++) {
            Preference preference = group.getPreference(i);

            if (!(preference instanceof PreferenceCategory)) {
                rows.add(preference);
            }
            if (preference instanceof PreferenceGroup child) {
                collectRows(child, rows);
            }
        }
    }

    /**
     * The screen and all the screens in it.
     */
    private static List<PreferenceScreen> getScreens(PreferenceScreen root) {
        List<PreferenceScreen> screens = new ArrayList<>();
        collectScreens(root, screens);
        return screens;
    }

    private static void collectScreens(PreferenceGroup group, List<PreferenceScreen> screens) {
        if (group instanceof PreferenceScreen screen) {
            screens.add(screen);
        }

        for (int i = 0, count = group.getPreferenceCount(); i < count; i++) {
            if (group.getPreference(i) instanceof PreferenceGroup child) {
                collectScreens(child, screens);
            }
        }
    }

    /**
     * The rows of a screen. A category belongs to its screen, but a screen in it is a row of the screen.
     */
    private static List<Preference> getScreenRows(PreferenceScreen screen) {
        List<Preference> rows = new ArrayList<>();
        collectScreenRows(screen, rows);
        return rows;
    }

    private static void collectScreenRows(PreferenceGroup group, List<Preference> rows) {
        for (int i = 0, count = group.getPreferenceCount(); i < count; i++) {
            Preference preference = group.getPreference(i);

            if (preference instanceof PreferenceCategory category) {
                collectScreenRows(category, rows);
            } else {
                rows.add(preference);
            }
        }
    }
}
