package app.morphe.extension.instagram.patches.savedtab;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Fragment;
import android.content.Context;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * HushGram Settings > Tab bar integration and long-press Quick Settings dialogs
 * for {@link InstagramSavedTabFilter}.
 */
@SuppressWarnings("deprecation")
final class InstagramSavedTabSettings {

    private static final String HUSHGRAM_TOGGLE_CLASS =
            "app.hushgram.extension.instagram.settings.HushgramPreferenceFragment$Toggle";
    private static final String HUSHGRAM_ROW_CLASS =
            "app.hushgram.extension.instagram.settings.HushgramPreferenceFragment$Row";

    private InstagramSavedTabSettings() {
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
        List<Preference> added = new ArrayList<>(4);

        SwitchPreference enabledToggle = createStyledToggle(context);
        enabledToggle.setKey(InstagramSavedTabFilter.PREF_ENABLED);
        enabledToggle.setTitle("Show Saved tab on tab bar");
        enabledToggle.setSummary(
                "Adds a Saved bookmark button to the bottom tab bar and opens Saved natively inside the tab bar."
        );
        enabledToggle.setPersistent(false);
        enabledToggle.setChecked(InstagramSavedTabFilter.isEnabled(context));

        Preference positionRow = createStyledRow(context);
        positionRow.setKey(InstagramSavedTabFilter.PREF_POSITION);
        positionRow.setTitle("Saved tab position");
        positionRow.setSummary(InstagramSavedTabFilter.positionLabel(InstagramSavedTabFilter.getPosition(context)));
        positionRow.setPersistent(false);
        positionRow.setEnabled(InstagramSavedTabFilter.isEnabled(context));

        SwitchPreference profileIconToggle = createStyledToggle(context);
        profileIconToggle.setKey(InstagramSavedTabFilter.PREF_SWAP_PROFILE_ICON);
        profileIconToggle.setTitle("Replace profile photo with icon");
        profileIconToggle.setSummary(
                "Swaps your profile picture on the tab bar with a clean vector profile icon."
        );
        profileIconToggle.setPersistent(false);
        profileIconToggle.setChecked(InstagramSavedTabFilter.isSwapProfileIconEnabled(context));

        SwitchPreference reelsHandleTopToggle = createStyledToggle(context);
        reelsHandleTopToggle.setKey(InstagramSavedTabFilter.PREF_REELS_HANDLE_TOP);
        reelsHandleTopToggle.setTitle("Move Reels handle to top");
        reelsHandleTopToggle.setSummary(
                "Moves the creator @handle and Follow button from the bottom of Reels to the top of the screen."
        );
        reelsHandleTopToggle.setPersistent(false);
        reelsHandleTopToggle.setChecked(InstagramSavedTabFilter.isReelsHandleOnTopEnabled(context));

        enabledToggle.setOnPreferenceChangeListener((pref, newValue) -> {
            boolean checked = Boolean.TRUE.equals(newValue);
            InstagramSavedTabFilter.setEnabled(context, checked);
            positionRow.setEnabled(checked);
            return true;
        });

        positionRow.setOnPreferenceClickListener(pref -> {
            showPositionPickerDialog(pref.getContext(), chosen -> {
                InstagramSavedTabFilter.setPosition(pref.getContext(), chosen);
                positionRow.setSummary(InstagramSavedTabFilter.positionLabel(chosen));
            });
            return true;
        });

        profileIconToggle.setOnPreferenceChangeListener((pref, newValue) -> {
            InstagramSavedTabFilter.setSwapProfileIconEnabled(context, Boolean.TRUE.equals(newValue));
            return true;
        });

        reelsHandleTopToggle.setOnPreferenceChangeListener((pref, newValue) -> {
            InstagramSavedTabFilter.setReelsHandleOnTopEnabled(context, Boolean.TRUE.equals(newValue));
            return true;
        });

        category.addPreference(enabledToggle);
        category.addPreference(positionRow);
        category.addPreference(profileIconToggle);
        category.addPreference(reelsHandleTopToggle);
        added.add(enabledToggle);
        added.add(positionRow);
        added.add(profileIconToggle);
        added.add(reelsHandleTopToggle);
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

    private static Preference createStyledRow(@NonNull Context context) {
        try {
            Class<?> rowCls = Class.forName(HUSHGRAM_ROW_CLASS);
            Constructor<?> ctor = rowCls.getDeclaredConstructor(Context.class);
            ctor.setAccessible(true);
            Object instance = ctor.newInstance(context);
            if (instance instanceof Preference) {
                return (Preference) instance;
            }
        } catch (Throwable ignored) {
        }
        return new Preference(context);
    }

    @SuppressWarnings("unchecked")
    static void injectIntoHushgramFragmentIfNeeded(@NonNull Fragment fragment) {
        try {
            if (!(fragment instanceof PreferenceFragment)) return;
            PreferenceFragment pf = (PreferenceFragment) fragment;
            PreferenceScreen screen = pf.getPreferenceScreen();
            Context context = fragment.getContext();
            if (screen == null || context == null) return;
            if (screen.findPreference(InstagramSavedTabFilter.PREF_ENABLED) != null) return;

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
                        if (rows != null) {
                            for (Preference r : rows) {
                                if (InstagramSavedTabFilter.PREF_ENABLED.equals(r.getKey())) return;
                            }
                        }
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

            if (searchableRows != null) {
                List<Preference> catRows = searchableRows.get(tabBarCat);
                if (catRows != null) {
                    catRows.addAll(added);
                }
            }

            try {
                Field aliasesField = fragment.getClass().getDeclaredField("searchAliases");
                aliasesField.setAccessible(true);
                Object obj = aliasesField.get(fragment);
                if (obj instanceof Map) {
                    Map<Preference, String> aliases = (Map<Preference, String>) obj;
                    for (Preference p : added) {
                        aliases.put(p, "saved bookmark profile icon reels handle follow top tab bar " + p.getTitle());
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

    interface PositionCallback {
        void onPicked(String positionValue);
    }

    static void showPositionPickerDialog(
            @NonNull Context context,
            @NonNull PositionCallback callback
    ) {
        try {
            int current = InstagramSavedTabFilter.positionIndex(InstagramSavedTabFilter.getPosition(context));
            new AlertDialog.Builder(context)
                    .setTitle("Saved tab position")
                    .setSingleChoiceItems(InstagramSavedTabFilter.POSITION_LABELS, current, (dialog, which) -> {
                        if (which >= 0 && which < InstagramSavedTabFilter.POSITION_VALUES.length) {
                            callback.onPicked(InstagramSavedTabFilter.POSITION_VALUES[which]);
                        }
                        dialog.dismiss();
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        } catch (Throwable ignored) {
        }
    }

    static void showQuickSettingsDialog(@NonNull Activity activity) {
        try {
            String currentPos = InstagramSavedTabFilter.positionLabel(InstagramSavedTabFilter.getPosition(activity));
            boolean swapProfile = InstagramSavedTabFilter.isSwapProfileIconEnabled(activity);
            boolean reelsTop = InstagramSavedTabFilter.isReelsHandleOnTopEnabled(activity);
            String[] actions = new String[]{
                    "Saved position (" + currentPos + ")",
                    "Profile icon instead of photo: " + (swapProfile ? "ON" : "OFF"),
                    "Reels handle on top: " + (reelsTop ? "ON" : "OFF"),
                    "Hide Saved tab from tab bar",
            };
            new AlertDialog.Builder(activity)
                    .setTitle("Tab bar & Reels options")
                    .setItems(actions, (dialog, which) -> {
                        if (which == 0) {
                            showPositionPickerDialog(activity, chosen -> InstagramSavedTabFilter.setPosition(activity, chosen));
                        } else if (which == 1) {
                            InstagramSavedTabFilter.setSwapProfileIconEnabled(activity, !swapProfile);
                        } else if (which == 2) {
                            InstagramSavedTabFilter.setReelsHandleOnTopEnabled(activity, !reelsTop);
                        } else if (which == 3) {
                            InstagramSavedTabFilter.setEnabled(activity, false);
                            Toast.makeText(
                                    activity,
                                    "Saved tab hidden. Re-enable anytime in HushGram Settings > Tab bar.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        } catch (Throwable ignored) {
        }
    }
}
