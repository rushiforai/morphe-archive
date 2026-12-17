package app.morphe.extension.instagram.patches.layout;

import android.app.Fragment;
import android.content.Context;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Optional HushGram Settings &gt; Tab bar integration for included Instagram layout patches
 * ("Replace profile photo with icon" and "Move Reels handle to top").
 */
@SuppressWarnings("deprecation")
final class InstagramLayoutSettings {

    private static final String HUSHGRAM_TOGGLE_CLASS =
            "app.hushgram.extension.instagram.settings.HushgramPreferenceFragment$Toggle";

    private InstagramLayoutSettings() {
    }

    @Nullable
    static PreferenceCategory findOrCreateTabBarCategory(
            @NonNull PreferenceScreen screen,
            @NonNull Context context
    ) {
        PreferenceCategory tabBarCat = findTabBarCategory(screen);
        if (tabBarCat != null) return tabBarCat;

        PreferenceCategory created = new PreferenceCategory(context);
        created.setTitle("Tab bar");
        screen.addPreference(created);
        return created;
    }

    @Nullable
    static PreferenceCategory findTabBarCategory(@NonNull PreferenceScreen screen) {
        PreferenceCategory lastCategory = null;
        for (int i = 0; i < screen.getPreferenceCount(); i++) {
            Preference pref = screen.getPreference(i);
            if (!(pref instanceof PreferenceCategory)) continue;
            PreferenceCategory cat = (PreferenceCategory) pref;
            lastCategory = cat;

            CharSequence title = cat.getTitle();
            if (title != null && title.toString().equalsIgnoreCase("Tab bar")) {
                return cat;
            }
            for (int j = 0; j < cat.getPreferenceCount(); j++) {
                String key = cat.getPreference(j).getKey();
                if (key == null) continue;
                if (key.contains("glass_tab_bar")
                        || key.contains("hide_reels_tab")
                        || key.contains("tab_bar_layout")
                        || key.contains("tab_order")) {
                    return cat;
                }
            }
        }
        return lastCategory;
    }

    static List<Preference> addPreferencesToCategory(
            @NonNull PreferenceCategory category,
            @NonNull Context context
    ) {
        List<Preference> added = new ArrayList<>(2);

        if (InstagramLayoutCoordinator.isProfileIconPatchIncluded()
                && category.findPreference(InstagramLayoutCoordinator.PREF_SWAP_PROFILE_ICON) == null) {
            SwitchPreference profileIconToggle = createStyledToggle(context);
            profileIconToggle.setKey(InstagramLayoutCoordinator.PREF_SWAP_PROFILE_ICON);
            profileIconToggle.setTitle("Replace profile photo with icon");
            profileIconToggle.setSummary(
                    "Swaps your profile picture on the tab bar with a clean vector profile icon."
            );
            profileIconToggle.setPersistent(false);
            profileIconToggle.setChecked(InstagramLayoutCoordinator.isSwapProfileIconEnabled(context));
            profileIconToggle.setOnPreferenceChangeListener((pref, newValue) -> {
                InstagramLayoutCoordinator.setSwapProfileIconEnabled(
                        context, Boolean.TRUE.equals(newValue));
                return true;
            });
            category.addPreference(profileIconToggle);
            added.add(profileIconToggle);
        }

        if (InstagramLayoutCoordinator.isReelsTopHandlePatchIncluded()
                && category.findPreference(InstagramLayoutCoordinator.PREF_REELS_HANDLE_TOP) == null) {
            SwitchPreference reelsHandleTopToggle = createStyledToggle(context);
            reelsHandleTopToggle.setKey(InstagramLayoutCoordinator.PREF_REELS_HANDLE_TOP);
            reelsHandleTopToggle.setTitle("Move Reels handle to top");
            reelsHandleTopToggle.setSummary(
                    "Moves the creator @handle and Follow button from the bottom of Reels to the top of the screen."
            );
            reelsHandleTopToggle.setPersistent(false);
            reelsHandleTopToggle.setChecked(InstagramLayoutCoordinator.isReelsHandleOnTopEnabled(context));
            reelsHandleTopToggle.setOnPreferenceChangeListener((pref, newValue) -> {
                InstagramLayoutCoordinator.setReelsHandleOnTopEnabled(
                        context, Boolean.TRUE.equals(newValue));
                return true;
            });
            category.addPreference(reelsHandleTopToggle);
            added.add(reelsHandleTopToggle);
        }

        return added;
    }

    private static SwitchPreference createStyledToggle(@NonNull Context context) {
        try {
            Class<?> toggleCls = Class.forName(HUSHGRAM_TOGGLE_CLASS);
            Constructor<?> ctor = toggleCls.getDeclaredConstructor(Context.class);
            ctor.setAccessible(true);
            Object instance = ctor.newInstance(context);
            if (instance instanceof SwitchPreference) {
                return (SwitchPreference) instance;
            }
        } catch (Throwable ignored) {
        }
        return new SwitchPreference(context);
    }

    @SuppressWarnings("unchecked")
    static void injectIntoHushgramFragmentIfNeeded(@NonNull Fragment fragment) {
        try {
            if (!InstagramLayoutCoordinator.isProfileIconPatchIncluded()
                    && !InstagramLayoutCoordinator.isReelsTopHandlePatchIncluded()) {
                return;
            }
            if (!(fragment instanceof PreferenceFragment)) return;
            PreferenceFragment pf = (PreferenceFragment) fragment;
            PreferenceScreen screen = pf.getPreferenceScreen();
            Context context = fragment.getContext();
            if (screen == null || context == null) return;

            boolean needsProfile = InstagramLayoutCoordinator.isProfileIconPatchIncluded()
                    && screen.findPreference(InstagramLayoutCoordinator.PREF_SWAP_PROFILE_ICON) == null;
            boolean needsReels = InstagramLayoutCoordinator.isReelsTopHandlePatchIncluded()
                    && screen.findPreference(InstagramLayoutCoordinator.PREF_REELS_HANDLE_TOP) == null;
            if (!needsProfile && !needsReels) return;

            PreferenceCategory tabBarCat = null;
            Map<PreferenceCategory, List<Preference>> searchableRows = null;
            try {
                Field f = fragment.getClass().getDeclaredField("searchableRows");
                f.setAccessible(true);
                Object obj = f.get(fragment);
                if (obj instanceof Map) {
                    searchableRows = (Map<PreferenceCategory, List<Preference>>) obj;
                    for (Map.Entry<PreferenceCategory, List<Preference>> entry : searchableRows.entrySet()) {
                        PreferenceCategory cat = entry.getKey();
                        List<Preference> rows = entry.getValue();
                        if (isTabBarCategory(cat, rows)) {
                            tabBarCat = cat;
                            break;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }

            if (tabBarCat == null) {
                tabBarCat = findTabBarCategory(screen);
            }
            if (tabBarCat == null) return;

            Context rowContext = tabBarCat.getContext() != null ? tabBarCat.getContext() : context;
            List<Preference> added = addPreferencesToCategory(tabBarCat, rowContext);
            if (added.isEmpty()) return;

            if (searchableRows != null) {
                List<Preference> catRows = searchableRows.get(tabBarCat);
                if (catRows != null) {
                    for (Preference p : added) {
                        if (!catRows.contains(p)) {
                            catRows.add(p);
                        }
                    }
                }
            }

            try {
                Field aliasesField = fragment.getClass().getDeclaredField("searchAliases");
                aliasesField.setAccessible(true);
                Object obj = aliasesField.get(fragment);
                if (obj instanceof Map) {
                    Map<Preference, String> aliases = (Map<Preference, String>) obj;
                    for (Preference p : added) {
                        aliases.put(p, "profile icon reels handle follow top tab bar " + p.getTitle());
                    }
                }
            } catch (Throwable ignored) {
            }

            try {
                Method filter = fragment.getClass().getDeclaredMethod("filterSettings");
                filter.setAccessible(true);
                filter.invoke(fragment);
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean isTabBarCategory(
            @Nullable PreferenceCategory cat,
            @Nullable List<Preference> rows
    ) {
        if (cat == null) return false;
        CharSequence title = cat.getTitle();
        if (title != null && title.toString().equalsIgnoreCase("Tab bar")) return true;
        if (rows != null) {
            for (Preference r : rows) {
                String key = r.getKey();
                if (key == null) continue;
                if (key.contains("glass_tab_bar")
                        || key.contains("hide_reels_tab")
                        || key.contains("tab_bar_layout")
                        || key.contains("tab_order")) {
                    return true;
                }
            }
        }
        return false;
    }
}
