package app.morphe.extension.shared.settings.lock;

import static app.morphe.extension.shared.StringRef.str;

import android.app.Activity;
import android.app.Dialog;
import android.app.Fragment;
import android.content.Context;
import android.preference.Preference;
import android.preference.PreferenceFragment;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Adapter;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Switch;

import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.reddit.settings.preference.RedditSettingsStyle;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.settings.lock.SettingsLockMode.LockScope;
import app.morphe.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.morphe.extension.shared.settings.preference.NewIndicatorSpan;

/**
 * Static runtime hook entry points invoked from bytecode injected by SettingsLockPatch.
 * All hot-path checks immediately return when {@link SettingsLockManager#isLockActive()} is false.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class SettingsLockHooks {

    private static final Set<Fragment> ENTRY_UNLOCK_PROMPTED =
            Collections.newSetFromMap(new WeakHashMap<>());

    private static final WeakHashMap<Fragment, PendingDeepLink> PENDING_DEEP_LINKS =
            new WeakHashMap<>();

    private SettingsLockHooks() {
    }

    /**
     * Registers Settings Lock {@link app.morphe.extension.shared.settings.Setting} fields early
     * when Morphe settings initializes.
     */
    public static void onFragmentCreate() {
        SettingsLockSettings.init();
    }

    /**
     * Hides the preference list view on initial inflation when {@code FULL_SETTINGS} is locked.
     */
    public static void onFragmentCreateView(@Nullable View listView) {
        if (listView == null) {
            return;
        }
        if (SettingsLockManager.isLockActive()
                && SettingsLockManager.getLockScope() == LockScope.FULL_SETTINGS
                && !SettingsLockManager.isFullSettingsUnlocked()) {
            listView.setVisibility(View.INVISIBLE);
            listView.setEnabled(false);
        }
    }

    /**
     * Enforces {@code FULL_SETTINGS} entry challenge and handles any deferred deep-linked screen.
     */
    public static void onFragmentViewCreated(@Nullable PreferenceFragment fragment, @Nullable View view) {
        if (fragment == null || view == null || !SettingsLockManager.isLockActive()) {
            return;
        }
        if (SettingsLockManager.getLockScope() == LockScope.FULL_SETTINGS
                && !SettingsLockManager.isFullSettingsUnlocked()) {
            if (!ENTRY_UNLOCK_PROMPTED.add(fragment)) {
                return;
            }
            Activity activity = fragment.getActivity();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            SettingsLockDialog.showUnlockDialog(
                    activity,
                    null,
                    SettingsLockManager.LOCK_SCREEN_KEY,
                    () -> {
                        SettingsLockManager.markFullSettingsUnlocked();
                        View listView = view.findViewById(android.R.id.list);
                        if (listView != null) {
                            listView.setVisibility(View.VISIBLE);
                            listView.setEnabled(true);
                        }
                        handlePendingDeepLink(fragment);
                    },
                    () -> {
                        if (!activity.isFinishing()) {
                            activity.finish();
                        }
                    }
            );
            return;
        }
        handlePendingDeepLink(fragment);
    }

    /**
     * Re-locks the session and cleans up per-fragment state when leaving Morphe settings.
     */
    public static void onFragmentDestroy(@Nullable PreferenceFragment fragment) {
        if (fragment != null) {
            ENTRY_UNLOCK_PROMPTED.remove(fragment);
            PENDING_DEEP_LINKS.remove(fragment);
        }
        if (SettingsLockManager.isLockActive()) {
            SettingsLockManager.lockSession();
        }
    }

    /**
     * Defers YouTube {@code EXTRA_SCREEN_KEY} deep-link navigation until {@link #onFragmentViewCreated}.
     */
    public static boolean deferDeepLinkIfLocked(@Nullable PreferenceFragment fragment,
                                                @Nullable PreferenceScreen screen,
                                                @Nullable PreferenceScreen rootScreen) {
        if (!SettingsLockManager.isLockActive()
                || fragment == null || screen == null || rootScreen == null) {
            return false;
        }
        PENDING_DEEP_LINKS.put(fragment, new PendingDeepLink(screen, rootScreen));
        return true;
    }

    private static void handlePendingDeepLink(PreferenceFragment fragment) {
        PendingDeepLink pending = PENDING_DEEP_LINKS.remove(fragment);
        if (pending == null) {
            return;
        }
        Activity activity = fragment.getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        String targetKey = SettingsLockManager.findChallengeTargetKey(pending.screen, pending.rootScreen);
        if (targetKey == null) {
            openDeepLinkedScreen(activity, pending.screen, pending.rootScreen);
            return;
        }
        CharSequence rawTitle = NewIndicatorSpan.removeFrom(pending.screen.getTitle());
        String title = rawTitle != null ? rawTitle.toString() : null;
        SettingsLockDialog.showUnlockDialog(
                activity,
                title,
                targetKey,
                () -> {
                    SettingsLockManager.markKeyUnlocked(targetKey);
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        openDeepLinkedScreen(activity, pending.screen, pending.rootScreen);
                    }
                },
                () -> {
                    if (!activity.isFinishing()) {
                        activity.finish();
                    }
                }
        );
    }

    private static void openDeepLinkedScreen(Activity activity,
                                             PreferenceScreen screen,
                                             PreferenceScreen rootScreen) {
        AbstractPreferenceFragment.performClick(screen, rootScreen);
        attachSubScreenListListeners(screen);
        Dialog dialog = screen.getDialog();
        if (dialog != null) {
            dialog.setOnDismissListener(d -> {
                screen.onDismiss(d);
                if (!activity.isFinishing()) {
                    activity.finish();
                }
            });
        }
    }

    /**
     * Intercepts clicks on the root Morphe {@code ListView} when targeting a locked preference.
     */
    public static boolean interceptListViewClick(@Nullable ListView listView,
                                                 @Nullable View view,
                                                 int position,
                                                 long id) {
        if (!SettingsLockManager.isLockActive() || listView == null) {
            return false;
        }
        AbstractPreferenceFragment fragment = AbstractPreferenceFragment.instance.get();
        Adapter adapter = listView.getAdapter();
        if (fragment == null || adapter == null || position < 0 || position >= adapter.getCount()) {
            return false;
        }
        Object item = adapter.getItem(position);
        if (!(item instanceof Preference pref)) {
            return false;
        }
        String targetKey = SettingsLockManager.findChallengeTargetKey(pref, fragment.getPreferenceScreen());
        if (targetKey == null) {
            return false;
        }
        Activity activity = fragment.getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return true;
        }
        CharSequence rawTitle = NewIndicatorSpan.removeFrom(pref.getTitle());
        String title = rawTitle != null ? rawTitle.toString() : null;
        SettingsLockDialog.showUnlockDialog(
                activity,
                title,
                targetKey,
                () -> {
                    SettingsLockManager.markKeyUnlocked(targetKey);
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        listView.performItemClick(view, position, id);
                    }
                },
                null
        );
        return true;
    }

    /**
     * Intercepts clicks inside nested {@link PreferenceScreen} dialogs when targeting a locked item.
     */
    public static boolean interceptSubScreenItemClick(@Nullable AdapterView.OnItemClickListener originalListener,
                                                      @Nullable AdapterView<?> parent,
                                                      @Nullable View view,
                                                      int position,
                                                      long id) {
        if (!SettingsLockManager.isLockActive() || parent == null) {
            return false;
        }
        AbstractPreferenceFragment fragment = AbstractPreferenceFragment.instance.get();
        Adapter adapter = parent.getAdapter();
        if (fragment == null || adapter == null || position < 0 || position >= adapter.getCount()) {
            return false;
        }
        Object item = adapter.getItem(position);
        if (!(item instanceof Preference pref)) {
            return false;
        }
        String targetKey = SettingsLockManager.findChallengeTargetKey(pref, fragment.getPreferenceScreen());
        if (targetKey == null) {
            return false;
        }
        Activity activity = fragment.getActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return true;
        }
        CharSequence rawTitle = NewIndicatorSpan.removeFrom(pref.getTitle());
        String title = rawTitle != null ? rawTitle.toString() : null;
        SettingsLockDialog.showUnlockDialog(
                activity,
                title,
                targetKey,
                () -> {
                    SettingsLockManager.markKeyUnlocked(targetKey);
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        if (originalListener != null) {
                            originalListener.onItemClick(parent, view, position, id);
                        }
                        if (item instanceof PreferenceScreen nestedScreen) {
                            attachSubScreenListListeners(nestedScreen);
                        }
                    }
                },
                null
        );
        return true;
    }

    /**
     * Ensures lock listeners stay attached when descending into nested sub-menus.
     */
    public static void afterAdapterItemClick(@Nullable AdapterView<?> parent, int position) {
        if (!SettingsLockManager.isLockActive() || parent == null) {
            return;
        }
        Adapter adapter = parent.getAdapter();
        if (adapter == null || position < 0 || position >= adapter.getCount()) {
            return;
        }
        Object item = adapter.getItem(position);
        if (item instanceof PreferenceScreen nestedScreen) {
            attachSubScreenListListeners(nestedScreen);
        }
    }

    /**
     * Attaches lock listeners after {@link AbstractPreferenceFragment#onPreferenceTreeClick} opens a screen.
     */
    public static void afterPreferenceTreeClick(@Nullable Preference preference) {
        if (SettingsLockManager.isLockActive() && preference instanceof PreferenceScreen screen) {
            attachSubScreenListListeners(screen);
        }
    }

    private static void attachSubScreenListListeners(@Nullable PreferenceScreen screen) {
        if (screen == null) {
            return;
        }
        Dialog dialog = screen.getDialog();
        if (dialog == null) {
            return;
        }
        ListView listView = dialog.findViewById(android.R.id.list);
        if (listView == null) {
            return;
        }
        AdapterView.OnItemClickListener originalListener = listView.getOnItemClickListener();
        if (originalListener != null && !(originalListener instanceof SubScreenLockItemClickListener)) {
            listView.setOnItemClickListener(new SubScreenLockItemClickListener(originalListener));
        }
    }

    /**
     * Gates Import / Export UI unless the session has full-settings unlock privileges.
     */
    public static boolean interceptImportExport(@Nullable AbstractPreferenceFragment fragment) {
        if (fragment == null || !SettingsLockManager.isLockActive()
                || SettingsLockManager.isFullSettingsUnlocked()) {
            return false;
        }
        Activity activity = fragment.getActivity();
        if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
            SettingsLockDialog.showUnlockDialog(
                    activity,
                    str("morphe_pref_import_export_title"),
                    SettingsLockManager.IMPORT_EXPORT_KEY,
                    () -> {
                        SettingsLockManager.markFullSettingsUnlocked();
                        if (!activity.isFinishing() && !activity.isDestroyed()) {
                            fragment.showImportExportTextDialog();
                        }
                    },
                    null
            );
        }
        return true;
    }

    /**
     * Returns whether importing settings JSON is currently permitted.
     */
    public static boolean canImportSettings() {
        return !SettingsLockManager.isLockActive() || SettingsLockManager.isFullSettingsUnlocked();
    }

    /**
     * Strips sensitive lock keys from imported JSON so lock credentials and pending timers
     * cannot be overwritten or injected via a backup file.
     */
    @Nullable
    public static String sanitizeImportedLockSettings(@Nullable String replacementSettings) {
        if (replacementSettings == null
                || replacementSettings.trim().isEmpty()
                || !replacementSettings.contains(SettingsLockManager.LOCK_KEY_PREFIX)) {
            return replacementSettings;
        }
        try {
            JSONObject json = new JSONObject(replacementSettings);
            boolean modified = json.remove(SettingsLockSettings.PIN_HASH.key) != null;
            if (json.remove(SettingsLockSettings.PENDING_UNLOCKS.key) != null) {
                modified = true;
            }
            String importedScope = json.optString(SettingsLockSettings.SCOPE.key, "");
            if (!importedScope.isEmpty() && !"OFF".equals(importedScope)) {
                String importedMethod = json.optString(SettingsLockSettings.METHOD.key,
                        SettingsLockManager.getUnlockMethod().name());
                if (!"DELAY".equals(importedMethod) && !SettingsLockManager.hasPin()) {
                    json.remove(SettingsLockSettings.SCOPE.key);
                    modified = true;
                }
            }
            return modified ? json.toString(2) : replacementSettings;
        } catch (JSONException ex) {
            Logger.printException(() -> "sanitizeImportedLockSettings failure", ex);
            return replacementSettings;
        }
    }

    /**
     * Returns true when {@code FULL_SETTINGS} is locked for search bar entry gating.
     */
    public static boolean isFullSettingsBlocked() {
        return SettingsLockManager.isLockActive()
                && SettingsLockManager.getLockScope() == LockScope.FULL_SETTINGS
                && !SettingsLockManager.isFullSettingsUnlocked();
    }

    /**
     * Gates clicking the Language shortcut on the search toolbar.
     */
    public static void performLanguageClick(@Nullable Preference language, @Nullable PreferenceScreen screen) {
        if (language == null) {
            return;
        }
        if (!SettingsLockManager.isLockActive()) {
            AbstractPreferenceFragment.performClick(language, screen);
            return;
        }
        String targetKey = SettingsLockManager.findChallengeTargetKey(language, screen);
        if (targetKey == null) {
            AbstractPreferenceFragment.performClick(language, screen);
            return;
        }
        Activity activity = SettingsLockPreferences.resolveActivity(language.getContext());
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        CharSequence rawTitle = NewIndicatorSpan.removeFrom(language.getTitle());
        SettingsLockDialog.showUnlockDialog(
                activity,
                rawTitle != null ? rawTitle.toString() : null,
                targetKey,
                () -> {
                    SettingsLockManager.markKeyUnlocked(targetKey);
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        AbstractPreferenceFragment.performClick(language, screen);
                    }
                },
                null
        );
    }

    /**
     * Wraps search result click actions so locked items and direct switch toggles challenge first.
     */
    public static Runnable wrapSearchClickAction(@Nullable View view,
                                                 @Nullable Preference preference,
                                                 Runnable originalAction) {
        if (preference == null || !SettingsLockManager.isLockActive()) {
            return originalAction;
        }
        return () -> {
            AbstractPreferenceFragment fragment = AbstractPreferenceFragment.instance.get();
            PreferenceScreen rootScreen = fragment != null ? fragment.getPreferenceScreen() : null;
            String targetKey = SettingsLockManager.findChallengeTargetKey(preference, rootScreen);
            if (targetKey == null) {
                originalAction.run();
                if (preference instanceof PreferenceScreen screen) {
                    attachSubScreenListListeners(screen);
                }
                return;
            }
            if (preference instanceof SwitchPreference switchPref) {
                syncSwitchWidgets(view, switchPref.isChecked());
            }
            Activity activity = fragment != null
                    ? fragment.getActivity()
                    : SettingsLockPreferences.resolveActivity(preference.getContext());
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            CharSequence rawTitle = NewIndicatorSpan.removeFrom(preference.getTitle());
            String title = rawTitle != null ? rawTitle.toString() : null;
            SettingsLockDialog.showUnlockDialog(
                    activity,
                    title,
                    targetKey,
                    () -> {
                        SettingsLockManager.markKeyUnlocked(targetKey);
                        if (!activity.isFinishing() && !activity.isDestroyed()) {
                            originalAction.run();
                            if (preference instanceof PreferenceScreen screen) {
                                attachSubScreenListListeners(screen);
                            }
                        }
                    },
                    () -> {
                        if (preference instanceof SwitchPreference switchPref) {
                            syncSwitchWidgets(view, switchPref.isChecked());
                        }
                    }
            );
        };
    }

    /**
     * Intercepts search navigation to a {@link PreferenceScreen} (group header or long-press jump).
     */
    public static boolean interceptSearchTargetScreen(@Nullable PreferenceScreen targetScreen,
                                                      @Nullable PreferenceScreen rootScreen) {
        if (targetScreen == null || !SettingsLockManager.isLockActive()) {
            return false;
        }
        String targetKey = SettingsLockManager.findChallengeTargetKey(targetScreen, rootScreen);
        if (targetKey == null) {
            return false;
        }
        Activity activity = SettingsLockPreferences.resolveActivity(targetScreen.getContext());
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return true;
        }
        CharSequence rawTitle = NewIndicatorSpan.removeFrom(targetScreen.getTitle());
        String title = rawTitle != null ? rawTitle.toString() : null;
        SettingsLockDialog.showUnlockDialog(
                activity,
                title,
                targetKey,
                () -> {
                    SettingsLockManager.markKeyUnlocked(targetKey);
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        AbstractPreferenceFragment.performClick(targetScreen, rootScreen);
                        attachSubScreenListListeners(targetScreen);
                    }
                },
                null
        );
        return true;
    }

    /**
     * Adds the Settings Lock sub-screen and its preferences to Reddit's Miscellaneous category.
     */
    public static void addRedditLockPreferences(@Nullable PreferenceGroup category, @Nullable Context context) {
        if (category == null || context == null) {
            return;
        }
        SettingsLockSettings.init();
        PreferenceScreen lockScreen = RedditSettingsStyle.isModernStyle()
                ? RedditSettingsStyle.createSubPage(
                        category.getPreferenceManager(),
                        context,
                        SettingsLockManager.LOCK_SCREEN_KEY,
                        str("morphe_settings_lock_screen_title"),
                        str("morphe_settings_lock_screen_summary"))
                : category.getPreferenceManager().createPreferenceScreen(context);
        if (lockScreen == null) {
            return;
        }
        if (!RedditSettingsStyle.isModernStyle()) {
            lockScreen.setKey(SettingsLockManager.LOCK_SCREEN_KEY);
            lockScreen.setTitle(str("morphe_settings_lock_screen_title"));
            lockScreen.setSummary(str("morphe_settings_lock_screen_summary"));
        }
        category.addPreference(lockScreen);
        lockScreen.addPreference(new SettingsLockScopePreference(context));
        lockScreen.addPreference(new SettingsLockMethodPreference(context));
        lockScreen.addPreference(new SettingsLockSetPinPreference(context));
        lockScreen.addPreference(new SettingsLockDelayPreference(context));
        lockScreen.addPreference(new SettingsLockManageKeysPreference(context));
        lockScreen.addPreference(new SettingsLockNowPreference(context));
    }

    private static void syncSwitchWidgets(@Nullable View view, boolean checked) {
        if (view instanceof Switch switchWidget) {
            if (switchWidget.isChecked() != checked) {
                switchWidget.setChecked(checked);
                switchWidget.jumpDrawablesToCurrentState();
            }
            return;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                syncSwitchWidgets(group.getChildAt(i), checked);
            }
        }
    }

    private static final class PendingDeepLink {
        final PreferenceScreen screen;
        final PreferenceScreen rootScreen;

        PendingDeepLink(PreferenceScreen screen, PreferenceScreen rootScreen) {
            this.screen = screen;
            this.rootScreen = rootScreen;
        }
    }

    private static final class SubScreenLockItemClickListener implements AdapterView.OnItemClickListener {
        private final AdapterView.OnItemClickListener originalListener;

        SubScreenLockItemClickListener(AdapterView.OnItemClickListener originalListener) {
            this.originalListener = originalListener;
        }

        @Override
        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
            if (interceptSubScreenItemClick(originalListener, parent, view, position, id)) {
                return;
            }
            originalListener.onItemClick(parent, view, position, id);
            afterAdapterItemClick(parent, position);
        }
    }
}
