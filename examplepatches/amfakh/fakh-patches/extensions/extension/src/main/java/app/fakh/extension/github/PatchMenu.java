/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.I18n;

/**
 * The Fakh Patches pages: the app's own Settings screen, filled with the rows of the patches instead of GitHub's. The
 * first page lists the sections of patches and each section opens a page with a row per patch, under a header per
 * group where it has groups. The patch has the screen ask {@link #build} before it adds GitHub's rows, and adds helpers
 * to the fragment that create one row and one header, since the preference API is renamed.
 */
@SuppressWarnings("unused")
public final class PatchMenu {
    private static final String TITLE = "Fakh Patches";
    // The intent extra naming the page: empty for the list of sections, otherwise a section.
    private static final String PAGE = "fakh_page";
    // The key of a row that opens a page, followed by the page.
    private static final String OPENS = "fakh_page:";
    static final String SETTINGS_ACTIVITY = "com.github.android.settings.SettingsActivity";
    private static final String SETTINGS_FRAGMENT = "com.github.android.settings.SettingsFragment";
    private static final String TAG = "FakhPatches";
    /** The features of the theme patches, which the Theme page holds instead of a row each. */
    private static final Set<String> THEME_FEATURES = new HashSet<>(Arrays.asList(
            MaterialYou.MATERIAL_YOU, MaterialYou.AMOLED, ChoiceSheets.FILE_ICON_THEME, CodeThemes.KEY));

    private PatchMenu() {
    }

    /**
     * Fills the screen with the rows of a Fakh Patches page.
     *
     * @param screen  The app's new, empty preference screen.
     * @param context The screen's context.
     * @return False for GitHub's own Settings, which the app then builds itself.
     */
    public static boolean build(Object screen, Context context) {
        String page = page(context);
        if (page == null) return false;
        if (ChoiceSheets.THEME_PAGE.equals(page)) {
            ThemePage.build(MaterialYou.activity(context));
            return true;
        }
        try {
            Method row = helper("fakhRow");
            if (page.isEmpty()) {
                Set<String> sections = new LinkedHashSet<>();
                for (Features.Feature feature : Features.all()) sections.add(feature.section);
                for (String section : sections) {
                    row.invoke(null, screen, OPENS + section, I18n.tr(section), null, null);
                }
                Object backup = helper("fakhHeader").invoke(null, screen, I18n.tr("Backup"), true);
                row.invoke(null, backup, Backup.EXPORT, I18n.tr("Export settings"), null, null);
                row.invoke(null, backup, Backup.IMPORT, I18n.tr("Import settings"), null, null);
                row.invoke(null, backup, Backup.RESET, I18n.tr("Reset to defaults"), null, null);
                row.invoke(null, backup, Backup.REPORT, I18n.tr("Copy diagnostic report"), null, null);
                return true;
            }
            // What the rows go into: the screen, or the header of their group.
            Object parent = screen;
            String group = "";
            boolean themeRow = false;
            for (Features.Feature feature : Features.all()) {
                if (!feature.section.equals(page)) continue;
                // The theme patches share one row, which opens the Theme page.
                if (THEME_FEATURES.contains(feature.id)) {
                    if (!themeRow) {
                        parent = helper("fakhHeader").invoke(null, screen, I18n.tr("Theme"), false);
                        group = "Theme";
                        row.invoke(null, parent, ChoiceSheets.THEME, I18n.tr("Custom Themes"),
                                ChoiceSheets.summary(ChoiceSheets.THEME), null);
                    }
                    themeRow = true;
                    continue;
                }
                if (!feature.group.equals(group)) {
                    // A divider goes between two groups, not above the first.
                    parent = helper("fakhHeader").invoke(null, screen, I18n.tr(feature.group), !group.isEmpty());
                    group = feature.group;
                }
                // The saved side of the landscape bar is chosen from a sheet, not switched.
                String key = NavigationBar.NAV_RIGHT.equals(feature.id) ? ChoiceSheets.NAV_POSITION : feature.id;
                boolean sheet = ChoiceSheets.opens(key);
                CharSequence summary = sheet ? ChoiceSheets.summary(key)
                        : feature.description.isEmpty() ? null : I18n.tr(feature.description);
                if (ConventionalCommits.FEATURE.equals(key)) summary = ConventionalCommits.summary(summary.toString());
                row.invoke(null, parent, key, I18n.tr(feature.title), summary,
                        sheet ? null : Boolean.valueOf(feature.defaultOn));
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(TAG, "Page " + page, error);
        }
        return true;
    }

    /**
     * The title of a Settings screen.
     *
     * @param context  The screen's context.
     * @param original GitHub's title.
     * @return The page's title, or {@code original} for GitHub's own Settings.
     */
    public static String title(Context context, String original) {
        String page = page(context);
        if (page == null) return original;
        // The Theme page is titled like the row that opens it.
        if (ChoiceSheets.THEME_PAGE.equals(page)) return I18n.tr("Custom Themes");
        return page.isEmpty() ? TITLE : I18n.tr(page);
    }

    /** Whether the row with this key opens a page. */
    static boolean opens(String key) {
        return key.startsWith(OPENS);
    }

    /** Opens the page of the row {@code key} over the current screen. */
    static void open(Context context, String key) {
        openPage(context, key.substring(OPENS.length()));
    }

    /** Opens the page named {@code page} over the current screen. */
    static void openPage(Context context, String page) {
        try {
            Intent intent = new Intent(context, Class.forName(SETTINGS_ACTIVITY)).putExtra(PAGE, page);
            if (MaterialYou.activity(context) == null) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (ClassNotFoundException error) {
            Log.w(TAG, "Settings screen", error);
        }
    }

    /** The page a screen was opened for, or null for GitHub's own Settings. */
    private static String page(Context context) {
        Activity activity = MaterialYou.activity(context);
        return activity == null ? null : activity.getIntent().getStringExtra(PAGE);
    }

    /**
     * A helper the patch adds to the fragment: {@code fakhRow(group, key, title, summary, switch default or null)} or
     * {@code fakhHeader(screen, title, divider)}, which returns the header's group.
     */
    private static Method helper(String name) throws ReflectiveOperationException {
        for (Method method : Class.forName(SETTINGS_FRAGMENT).getDeclaredMethods()) {
            if (method.getName().equals(name)) return method;
        }
        throw new NoSuchMethodException(name);
    }
}
