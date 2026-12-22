/*
 * Forked from:
 * https://github.com/ReVanced/revanced-patches/blob/377d4e15016296b45d809697f7f69bce74badd3a/extensions/tiktok/src/main/java/app/revanced/extension/tiktok/settings/preference/TikTokPreferenceFragment.java
 */

package app.czyeru.extension.tiktok.settings.preference;

import android.app.Activity;
import android.app.FragmentManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;
import android.provider.DocumentsContract;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.ListAdapter;
import android.widget.ListView;

import androidx.annotation.NonNull;

import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.shared.settings.Setting;
import app.czyeru.extension.shared.settings.preference.AbstractPreferenceFragment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@SuppressWarnings("deprecation")
public class TikTokPreferenceFragment extends AbstractPreferenceFragment {
    private static final int REQUEST_DOWNLOAD_PATH_FOLDER = 8841;
    private static final String ARG_MENU = "morphe_settings_menu";
    private static final String ARG_SUBMENU = "morphe_settings_submenu";
    private static final String ARG_HIGHLIGHT = "morphe_settings_highlight";
    private static TikTokPreferenceFragment activeFragment;
    private static DownloadPathPreference pendingDownloadPathPreference;

    private List<SettingsMenus.Entry> entries;
    /** The rows the main screen shows while the search field is empty. */
    private final List<Preference> menuRows = new ArrayList<>();
    /** The rows the main screen shows now: the menu rows or the search results. */
    private final List<Preference> shownRows = new ArrayList<>();
    /** The option a search result opened this screen for, to bring into view once. */
    private Preference highlight;

    private static boolean isDarkModeEnabled(Context context) {
        final int currentNightMode = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return currentNightMode == Configuration.UI_MODE_NIGHT_YES;
    }

    public static void openDownloadPathFolderPicker(DownloadPathPreference preference) {
        if (activeFragment == null) {
            app.czyeru.extension.shared.Utils.showToastShort("Folder picker is not available");
            return;
        }

        pendingDownloadPathPreference = preference;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try {
            activeFragment.startActivityForResult(intent, REQUEST_DOWNLOAD_PATH_FOLDER);
        } catch (ActivityNotFoundException exception) {
            pendingDownloadPathPreference = null;
            app.czyeru.extension.shared.Utils.showToastLong("Folder picker is not available on this device");
        }
    }

    @Override
    protected void syncSettingWithPreference(
            @NonNull Preference pref,
            @NonNull Setting setting,
            boolean applySettingToPreference
    ) {
        if (pref instanceof NumberInputPreference) {
            NumberInputPreference numberInputPreference = (NumberInputPreference) pref;
            if (applySettingToPreference) {
                numberInputPreference.setValue(setting.get().toString());
            } else {
                Setting.privateSetValueFromString(setting, numberInputPreference.getValue());
            }
        } else if (pref instanceof RangeValuePreference) {
            RangeValuePreference rangeValuePref = (RangeValuePreference) pref;
            if (applySettingToPreference) {
                rangeValuePref.setValue(setting.get().toString());
            } else {
                Setting.privateSetValueFromString(setting, rangeValuePref.getValue());
            }
        } else if (pref instanceof DownloadPathPreference) {
            DownloadPathPreference downloadPathPref = (DownloadPathPreference) pref;
            if (applySettingToPreference) {
                downloadPathPref.setValue(setting.get().toString());
            } else {
                Setting.privateSetValueFromString(setting, downloadPathPref.getValue());
            }
        } else if (pref instanceof TabSelectionPreference) {
            TabSelectionPreference tabSelectionPref = (TabSelectionPreference) pref;
            if (applySettingToPreference) {
                tabSelectionPref.setValue(setting.get().toString());
            } else {
                Setting.privateSetValueFromString(setting, tabSelectionPref.getValue());
            }
        } else if (pref instanceof LanguageSelectionPreference) {
            LanguageSelectionPreference languagePreference = (LanguageSelectionPreference) pref;
            if (applySettingToPreference) {
                languagePreference.setValue(setting.get().toString());
            } else {
                Setting.privateSetValueFromString(setting, languagePreference.getValue());
            }
        } else if (pref instanceof ShareSheetItemSelectionPreference) {
            ShareSheetItemSelectionPreference shareSheetItemPref = (ShareSheetItemSelectionPreference) pref;
            if (applySettingToPreference) {
                shareSheetItemPref.setValue(setting.get().toString());
            } else {
                Setting.privateSetValueFromString(setting, shareSheetItemPref.getValue());
            }
        } else {
            super.syncSettingWithPreference(pref, setting, applySettingToPreference);
        }
    }

    @Override
    protected boolean prefIsSetToDefault(Preference pref, Setting<?> setting) {
        String defaultValue = setting.defaultValue.toString();
        if (pref instanceof NumberInputPreference) {
            return defaultValue.equals(((NumberInputPreference) pref).getValue());
        }
        if (pref instanceof RangeValuePreference) {
            return defaultValue.equals(((RangeValuePreference) pref).getValue());
        }
        if (pref instanceof DownloadPathPreference) {
            return defaultValue.equals(((DownloadPathPreference) pref).getValue());
        }
        if (pref instanceof TabSelectionPreference) {
            return defaultValue.equals(((TabSelectionPreference) pref).getValue());
        }
        if (pref instanceof LanguageSelectionPreference) {
            return defaultValue.equals(((LanguageSelectionPreference) pref).getValue());
        }
        if (pref instanceof ShareSheetItemSelectionPreference) {
            return defaultValue.equals(((ShareSheetItemSelectionPreference) pref).getValue());
        }

        return super.prefIsSetToDefault(pref, setting);
    }

    @Override
    protected void initialize() {
        final var context = getActivity();
        activeFragment = this;

        // Currently no resources can be compiled for TikTok (fails with aapt error).
        // So all TikTok Strings are hard coded in the extension.
        restartDialogTitle = "Restart required";
        restartDialogMessage = "Restart the app for this change to take effect.";
        restartDialogButtonText = "Restart";
        confirmDialogTitle = "Do you wish to proceed?";

        Utils.setIsDarkModeEnabled(isDarkModeEnabled(context));

        PreferenceScreen preferenceScreen = getPreferenceManager().createPreferenceScreen(context);
        setPreferenceScreen(preferenceScreen);

        entries = SettingsMenus.build(context, getPreferenceManager());
        SettingsMenus.Submenu submenu = argument(ARG_SUBMENU, SettingsMenus.Submenu.class);
        SettingsMenus.Menu menu = argument(ARG_MENU, SettingsMenus.Menu.class);
        if (submenu != null) {
            createSubmenu(context, preferenceScreen, entries, submenu);
        } else if (menu != null) {
            createMenu(context, preferenceScreen, entries, menu);
        } else {
            createMasterMenu(context, preferenceScreen, entries);
        }
        String highlightId = getArguments() == null ? null : getArguments().getString(ARG_HIGHLIGHT);
        for (SettingsMenus.Entry entry : entries) {
            if (entry.id().equals(highlightId)) highlight = entry.preference;
        }
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ListView list = view.findViewById(android.R.id.list);
        if (list != null) {
            list.setBackgroundColor(SettingsUi.background());
            list.setCacheColorHint(SettingsUi.background());
            list.setDivider(new ColorDrawable(SettingsUi.divider()));
            list.setDividerHeight(1);
            list.setClipToPadding(false);
            list.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
            // Lets the search field in the main screen's header keep the focus.
            list.setItemsCanFocus(!menuRows.isEmpty());
        }

        Activity activity = getActivity();
        if (activity == null) {
            return;
        }
        Window window = activity.getWindow();
        window.setStatusBarColor(SettingsUi.background());
        window.setNavigationBarColor(SettingsUi.background());

        View decor = window.getDecorView();
        int visibility = decor.getSystemUiVisibility();
        if (SettingsUi.isDarkMode()) {
            visibility &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                visibility &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
        } else {
            visibility |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                visibility |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
        }
        decor.setSystemUiVisibility(visibility);
    }

    private <T extends Enum<T>> T argument(String name, Class<T> type) {
        Bundle arguments = getArguments();
        String value = arguments == null ? null : arguments.getString(name);
        if (value == null) {
            return null;
        }
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private void createMasterMenu(Context context, PreferenceScreen screen, List<SettingsMenus.Entry> entries) {
        screen.addPreference(SettingsHeaderPreference.master(context, this::closeSettings, this::search));
        for (SettingsMenus.Menu menu : SettingsMenus.Menu.values()) {
            if (!hasOptions(entries, menu)) continue;
            menuRows.add(new SettingsMenuPreference(
                    context,
                    menu.title,
                    null,
                    menu.icon,
                    SettingsMenus.countOn(entries, menu, null),
                    preference -> {
                        open(ARG_MENU, menu.name(), null);
                        return true;
                    }
            ));
        }
        menuRows.add(new MorpheTikTokAboutPreference(context));
        show(screen, menuRows);
    }

    private void search(String query) {
        Context context = getActivity();
        PreferenceScreen screen = getPreferenceScreen();
        if (context == null || screen == null) return;
        if (query.trim().isEmpty()) {
            show(screen, menuRows);
            return;
        }
        List<Preference> results = new ArrayList<>();
        for (SettingsMenus.Entry entry : SettingsMenus.search(entries, query)) {
            results.add(new SettingsMenuPreference(
                    context,
                    String.valueOf(entry.preference.getTitle()),
                    entry.submenu.path(),
                    null,
                    0,
                    preference -> {
                        openResult(entry);
                        return true;
                    }
            ));
        }
        if (results.isEmpty()) {
            results.add(SettingsHeaderPreference.caption(context, "No results"));
        }
        show(screen, results);
    }

    private void show(PreferenceScreen screen, List<Preference> rows) {
        for (Preference row : shownRows) {
            screen.removePreference(row);
        }
        shownRows.clear();
        shownRows.addAll(rows);
        for (Preference row : rows) {
            screen.addPreference(row);
        }
    }

    private void openResult(SettingsMenus.Entry entry) {
        View view = getView();
        if (view != null) {
            InputMethodManager input = (InputMethodManager) view.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (input != null) input.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
        SettingsMenus.Submenu submenu = entry.submenu;
        if (SettingsMenus.of(entries, submenu).size() <= SettingsMenus.INLINE_MAX) {
            open(ARG_MENU, submenu.menu.name(), entry.id());
        } else {
            open(ARG_SUBMENU, submenu.name(), entry.id());
        }
    }

    private void createMenu(Context context, PreferenceScreen screen,
                            List<SettingsMenus.Entry> entries, SettingsMenus.Menu menu) {
        screen.addPreference(SettingsHeaderPreference.section(context, menu.title, this::navigateBack));
        for (SettingsMenus.Submenu submenu : SettingsMenus.Submenu.values()) {
            if (submenu.menu != menu) continue;
            List<SettingsMenus.Entry> options = SettingsMenus.of(entries, submenu);
            if (options.isEmpty()) continue;
            if (options.size() <= SettingsMenus.INLINE_MAX) {
                screen.addPreference(new SettingsGroupPreference(context, submenu.title));
                for (SettingsMenus.Entry entry : options) {
                    screen.addPreference(entry.preference);
                }
                continue;
            }
            screen.addPreference(new SettingsMenuPreference(
                    context,
                    submenu.title,
                    null,
                    submenu.icon,
                    SettingsMenus.countOn(entries, null, submenu),
                    preference -> {
                        open(ARG_SUBMENU, submenu.name(), null);
                        return true;
                    }
            ));
        }
    }

    private void createSubmenu(Context context, PreferenceScreen screen,
                               List<SettingsMenus.Entry> entries, SettingsMenus.Submenu submenu) {
        screen.addPreference(SettingsHeaderPreference.section(context, submenu.title, this::navigateBack));
        for (Map.Entry<String, List<SettingsMenus.Entry>> group : SettingsMenus.grouped(entries, submenu).entrySet()) {
            if (group.getValue().isEmpty()) continue;
            if (group.getKey() != null) {
                screen.addPreference(new SettingsGroupPreference(context, group.getKey()));
            }
            for (SettingsMenus.Entry entry : group.getValue()) {
                screen.addPreference(entry.preference);
            }
        }
    }

    private static boolean hasOptions(List<SettingsMenus.Entry> entries, SettingsMenus.Menu menu) {
        for (SettingsMenus.Entry entry : entries) {
            if (entry.submenu.menu == menu) return true;
        }
        return false;
    }

    private void open(String argument, String value, String highlightId) {
        FragmentManager manager = getFragmentManager();
        if (manager == null || getId() == 0) {
            Utils.showToastShort("Could not open settings section");
            return;
        }

        TikTokPreferenceFragment fragment = new TikTokPreferenceFragment();
        Bundle arguments = new Bundle();
        arguments.putString(argument, value);
        arguments.putString(ARG_HIGHLIGHT, highlightId);
        fragment.setArguments(arguments);

        manager.beginTransaction()
                .setCustomAnimations(
                        android.R.animator.fade_in,
                        android.R.animator.fade_out,
                        android.R.animator.fade_in,
                        android.R.animator.fade_out
                )
                .replace(getId(), fragment)
                .addToBackStack(value)
                .commit();
    }

    private void navigateBack() {
        FragmentManager manager = getFragmentManager();
        if (manager != null) {
            manager.popBackStack();
        }
    }

    private void closeSettings() {
        Activity activity = getActivity();
        if (activity != null) {
            activity.finish();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        activeFragment = this;
        Preference target = highlight;
        highlight = null;
        View view = getView();
        ListView list = view == null ? null : view.findViewById(android.R.id.list);
        if (target != null && list != null) {
            list.post(() -> bringIntoView(list, target));
        }
    }

    private static void bringIntoView(ListView list, Preference target) {
        ListAdapter adapter = list.getAdapter();
        if (adapter == null) return;
        int position = -1;
        for (int index = 0; index < adapter.getCount(); index++) {
            if (adapter.getItem(index) == target) position = index;
        }
        if (position < 0) return;
        list.setSelectionFromTop(position, SettingsUi.dp(list.getContext(), 96));
        final int row = position;
        list.postDelayed(() -> {
            View child = list.getChildAt(row - list.getFirstVisiblePosition());
            if (child == null) return;
            Drawable before = child.getBackground();
            child.setBackgroundColor((SettingsUi.accent() & 0x00FFFFFF) | 0x33000000);
            child.postDelayed(() -> child.setBackground(before), 1600);
        }, 200);
    }

    @Override
    public void onDestroy() {
        if (activeFragment == this) {
            activeFragment = null;
            pendingDownloadPathPreference = null;
        }
        super.onDestroy();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_DOWNLOAD_PATH_FOLDER) {
            return;
        }

        DownloadPathPreference preference = pendingDownloadPathPreference;
        pendingDownloadPathPreference = null;
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null || preference == null) {
            return;
        }

        String relativePath = getRelativePrimaryStoragePath(data.getData());
        if (relativePath == null) {
            app.czyeru.extension.shared.Utils.showToastLong("Only internal storage folders are supported");
            return;
        }

        preference.applyPickedPath(relativePath);
    }

    private static String getRelativePrimaryStoragePath(Uri uri) {
        try {
            String treeDocumentId = DocumentsContract.getTreeDocumentId(uri);
            if (treeDocumentId == null) {
                return null;
            }

            String prefix = "primary:";
            if (!treeDocumentId.startsWith(prefix)) {
                return null;
            }

            return treeDocumentId.substring(prefix.length());
        } catch (Exception ignored) {
            return null;
        }
    }
}

