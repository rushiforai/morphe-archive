/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.settings.preference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.ContextWrapper;
import android.content.pm.PackageInfo;
import android.content.res.Resources;
import android.graphics.Color;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.widget.FrameLayout;
import android.widget.SearchView;
import android.widget.Toolbar;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.util.List;

import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.morphe.extension.shared.settings.preference.NewIndicatorSpan;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
// Keep the process-wide settings registry and its preferences in the same application as the fragment.
@Config(manifest = Config.NONE, sdk = 28,
        instrumentedPackages = "app.morphe.extension.youtube.settings.preference.HomeShortcutImportTest")
@SuppressWarnings("deprecation")
public class HomeShortcutImportTest {
    private static final int CONTAINER = 0x7f010001;
    private static final int SEARCH = 0x7f010002;

    public static class HomeFragment extends YouTubePreferenceFragment {
        SwitchPreference shortcut;
        int languageClicks;

        @Override
        protected void initialize() {
            PreferenceScreen root = getPreferenceManager().createPreferenceScreen(getActivity());
            shortcut = new SwitchPreference(getActivity());
            shortcut.setKey(Settings.SETTINGS_MARK_SEEN_SHORTCUT.key);
            root.addPreference(shortcut);
            setPreferenceScreen(root);
        }

        @Override
        public boolean activateSearchShortcut(List<PreferenceScreen> path, String key) {
            assertTrue(path.isEmpty());
            assertEquals("revanced_language", key);
            languageClicks++;
            return true;
        }
    }

    private static void installResources() {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.49.128";
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);

        // Patched APK resources are absent on the host. Use distinct framework titles for the two actions.
        var base = app.getResources();
        var resources = new Resources(base.getAssets(), base.getDisplayMetrics(), base.getConfiguration()) {
            @Override
            public int getIdentifier(String name, String type, String pkg) {
                return switch (name) {
                    case "revanced_search_view_container" -> CONTAINER;
                    case "revanced_search_view" -> SEARCH;
                    case "revanced_language_title" -> android.R.string.cancel;
                    case "morphe_settings_new_indicator_clear_title" -> android.R.string.ok;
                    case "revanced_settings_title", "revanced_settings_search_title",
                            "revanced_preference_screen_about_title" -> android.R.string.search_go;
                    case "revanced_settings_search_icon", "revanced_settings_custom_checkmark",
                            "revanced_settings_section_language", "revanced_settings_section_info" ->
                            android.R.drawable.ic_menu_search;
                    default -> super.getIdentifier(name, type, pkg);
                };
            }
        };
        Utils.setContext(new ContextWrapper(app) {
            @Override
            public Resources getResources() {
                return resources;
            }
        });
    }

    private static void importWithoutRestart(Activity activity, String text) {
        AbstractPreferenceFragment.settingImportInProgress = true;
        try {
            assertFalse(Setting.importFromJSON(activity, text));
        } finally {
            AbstractPreferenceFragment.settingImportInProgress = false;
        }
    }

    @Test
    public void importAndResetReplaceBothTitleAndClickOnTheExistingHomeItem() {
        installResources();
        Settings.SETTINGS_MARK_SEEN_SHORTCUT.resetToDefault();
        var controller = Robolectric.buildActivity(Activity.class).create();
        Activity activity = controller.get();
        var container = new FrameLayout(activity);
        container.setId(CONTAINER);
        var search = new SearchView(activity);
        search.setId(SEARCH);
        container.addView(search);
        activity.setContentView(container);

        var home = new HomeFragment();
        activity.getFragmentManager().beginTransaction().add(home, null).commitNow();
        var toolbar = new Toolbar(activity);
        home.attachSettingsSearch(activity, toolbar);
        var menu = toolbar.getMenu();
        var item = menu.getItem(0);
        String language = activity.getString(android.R.string.cancel);
        String markSeen = activity.getString(android.R.string.ok);
        assertEquals(language, item.getTitle());

        String key = "\"" + Settings.SETTINGS_MARK_SEEN_SHORTCUT.key + "\":";
        for (String disable : List.of(key + "false", "")) {
            importWithoutRestart(activity, key + "true");
            assertTrue(Settings.SETTINGS_MARK_SEEN_SHORTCUT.get());
            assertTrue(home.shortcut.isChecked());
            assertEquals(markSeen, item.getTitle());
            home.shortcut.setTitle(NewIndicatorSpan.addTo("New setting", Color.RED));
            assertTrue(menu.performIdentifierAction(item.getItemId(), 0));
            assertFalse(NewIndicatorSpan.isIn(home.shortcut.getTitle()));

            importWithoutRestart(activity, disable);
            assertFalse(Settings.SETTINGS_MARK_SEEN_SHORTCUT.get());
            assertFalse(home.shortcut.isChecked());
            assertEquals(language, item.getTitle());
            home.shortcut.setTitle(NewIndicatorSpan.addTo("New setting", Color.RED));
            assertTrue(menu.performIdentifierAction(item.getItemId(), 0));
            assertTrue(NewIndicatorSpan.isIn(home.shortcut.getTitle()));
        }
        assertEquals(2, home.languageClicks);
        controller.destroy();
    }
}
