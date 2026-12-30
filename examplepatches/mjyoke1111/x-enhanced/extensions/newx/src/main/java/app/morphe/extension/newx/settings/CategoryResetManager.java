package app.morphe.extension.newx.settings;

import android.app.Activity;
import android.app.FragmentManager;
import android.content.Context;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import app.morphe.extension.crimera.settings.SettingsActionHandler;
import app.morphe.extension.crimera.settings.SettingsNode;
import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.crimera.settings.SettingsUi;
import app.morphe.extension.crimera.ui.ButtonView;
import app.morphe.extension.crimera.ui.DialogView;
import app.morphe.extension.crimera.ui.TrayView;
import app.morphe.extension.newx.featureswitches.FeatureSwitchStore;
import app.morphe.extension.newx.misc.NavBarConfig;
import app.morphe.extension.newx.misc.ProfileTabsConfig;
import app.morphe.extension.newx.postfilter.PostFilterRuleStore;
import app.morphe.extension.newx.postfilter.VerifiedAccountWhitelistStore;
import app.morphe.extension.newx.timeline.ForYouTopicFilter;
import app.morphe.extension.newx.timeline.TimelineRefreshGate;
import app.morphe.extension.newx.translation.TranslatorConfig;
import app.morphe.extension.newx.ui.Theme;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.Setting;

/**
 * Resets all {@link SettingsNode.ValueItem} settings and associated custom stores within a single
 * NewX settings category (or group such as Translation), with confirmation dialogs and a category
 * picker accessible from Advanced -> Backup and restore.
 */
public final class CategoryResetManager {
    public static final String CATEGORY_TIMELINE = "newx.timeline";
    public static final String CATEGORY_CONTENT = "newx.content";
    public static final String CATEGORY_APPEARANCE = "newx.appearance";
    public static final String CATEGORY_POST_ACTIONS_MEDIA = "newx.post_actions_media";
    public static final String CATEGORY_LINKS = "newx.links";
    public static final String CATEGORY_NAVIGATION = "newx.navigation";
    public static final String CATEGORY_ADVANCED = "newx.advanced";
    public static final String GROUP_TRANSLATION = "newx.content.translation";
    static final String LEGACY_CATEGORY_TRANSLATION = "newx.translation";

    private static final String EMPTY_FEATURE_SWITCH_OVERRIDES_JSON =
            "{\"version\":1,\"overrides\":[]}";
    private static final String TRANSLATION_CACHE_CLASS =
            "app.morphe.extension.newx.translation.TranslationCache";

    /** Summary of a category reset operation. */
    static final class ResetOutcome {
        final int resetCount;
        final boolean restartRecommended;

        ResetOutcome(int resetCount, boolean restartRecommended) {
            this.resetCount = resetCount;
            this.restartRecommended = restartRecommended;
        }
    }

    /** Strategy for resetting non-registry custom stores belonging to a category. */
    interface StoreResetter {
        ResetOutcome resetStores(@Nullable Context context, String canonicalCategoryId);
    }

    /** Descriptor shown in the category reset picker. */
    static final class PickerOption {
        final String id;
        final String title;
        @Nullable final String summary;

        PickerOption(String id, String title, @Nullable String summary) {
            this.id = id;
            this.title = title;
            this.summary = summary;
        }
    }

    private static final StoreResetter DEFAULT_STORE_RESETTER =
            CategoryResetManager::resetCustomStoresForCategory;

    private CategoryResetManager() {
    }

    /**
     * Resets every registry setting (recursing into nested groups, including hidden backing
     * settings) and associated custom stores for {@code categoryId}.
     *
     * @return the number of settings and custom-store entries that differed from their default and
     *         were restored.
     */
    public static int resetCategory(@Nullable Context context, @Nullable String categoryId) {
        return resetCategoryDetailed(context, categoryId).resetCount;
    }

    static ResetOutcome resetCategoryDetailed(
            @Nullable Context context,
            @Nullable String categoryId
    ) {
        if (categoryId == null || categoryId.trim().isEmpty()) {
            return new ResetOutcome(0, false);
        }
        ensureRegistryLoaded();
        String targetId = resolveTargetGroupId(categoryId);
        SettingsNode.Group group = findGroupSafely(targetId);
        return resetCategoryInternal(context, targetId, group, DEFAULT_STORE_RESETTER);
    }

    static ResetOutcome resetCategoryInternal(
            @Nullable Context context,
            String targetId,
            @Nullable SettingsNode.Group group,
            StoreResetter storeResetter
    ) {
        Set<String> visitedSettingKeys = new HashSet<>();
        int[] resetCount = new int[1];
        boolean[] restartRecommended = new boolean[1];

        if (group != null) {
            resetGroupTree(group, visitedSettingKeys, resetCount, restartRecommended);
        }

        if (storeResetter != null) {
            ResetOutcome storeOutcome = storeResetter.resetStores(context, targetId);
            if (storeOutcome != null) {
                resetCount[0] += Math.max(0, storeOutcome.resetCount);
                if (storeOutcome.restartRecommended) {
                    restartRecommended[0] = true;
                }
            }
        }

        return new ResetOutcome(resetCount[0], restartRecommended[0]);
    }

    /**
     * Recursively resets every {@link SettingsNode.ValueItem} (Toggle, SingleChoice, MultiChoice,
     * TextInput) inside {@code group}, including hidden backing items such as download folders,
     * filename templates, and drawer/navbar hidden sets.
     */
    static void resetGroupTree(
            @Nullable SettingsNode.Group group,
            Set<String> visitedSettingKeys,
            int[] resetCount,
            boolean[] restartRecommended
    ) {
        if (group == null || group.children == null) return;
        for (SettingsNode child : group.children) {
            if (child == null) continue;
            if (child instanceof SettingsNode.Group nestedGroup) {
                resetGroupTree(nestedGroup, visitedSettingKeys, resetCount, restartRecommended);
            } else if (child instanceof SettingsNode.ValueItem valueItem) {
                Setting<?> setting = valueItem.setting;
                if (setting == null || !visitedSettingKeys.add(setting.key)) continue;
                if (resetSetting(setting)) {
                    resetCount[0]++;
                    if (requiresRestart(setting)) {
                        restartRecommended[0] = true;
                    }
                }
            }
        }
    }

    /**
     * Resets an arbitrary collection of {@link Setting} instances to their default values.
     *
     * @return count of settings whose stored value actually changed.
     */
    static int resetSettings(@Nullable Iterable<? extends Setting<?>> settings) {
        if (settings == null) return 0;
        Set<String> visited = new HashSet<>();
        int count = 0;
        for (Setting<?> setting : settings) {
            if (setting == null || !visited.add(setting.key)) continue;
            if (resetSetting(setting)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Resets a single {@link Setting} by invoking {@code Setting.resetToDefault()} when available
     * (production Morphe runtime) or falling back to {@code save(defaultValue)} (pure-JVM unit
     * tests where the compile-only library stand-in exposes {@code save(T)}).
     *
     * @return {@code true} if the setting's value differed from {@code defaultValue} prior to reset.
     */
    @SuppressWarnings("unchecked")
    static boolean resetSetting(@Nullable Setting<?> setting) {
        if (setting == null) return false;
        Object before = setting.get();
        Object defaultValue = setting.defaultValue;
        boolean changed = !Objects.equals(before, defaultValue);
        try {
            Method resetMethod = setting.getClass().getMethod("resetToDefault");
            resetMethod.invoke(setting);
        } catch (NoSuchMethodException ignored) {
            saveDefaultFallback(setting, defaultValue);
        } catch (ReflectiveOperationException ignored) {
            saveDefaultFallback(setting, defaultValue);
        }
        return changed;
    }

    @SuppressWarnings("unchecked")
    private static void saveDefaultFallback(Setting<?> setting, @Nullable Object defaultValue) {
        if (defaultValue != null) {
            ((Setting<Object>) setting).save(defaultValue);
        }
    }

    static boolean requiresRestart(@Nullable Setting<?> setting) {
        if (setting == null) return false;
        try {
            Field field = Setting.class.getField("rebootApp");
            return field.getBoolean(setting);
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }

    /**
     * Normalizes category IDs, resolving legacy/short aliases such as {@code "newx.translation"}
     * to {@code "newx.content.translation"} when not registered directly.
     */
    static String resolveTargetGroupId(@Nullable String categoryId) {
        if (categoryId == null) return "";
        String trimmed = categoryId.trim();
        if (LEGACY_CATEGORY_TRANSLATION.equals(trimmed)) {
            if (findGroupSafely(LEGACY_CATEGORY_TRANSLATION) == null) {
                return GROUP_TRANSLATION;
            }
        }
        return trimmed;
    }

    /**
     * Shows a confirmation {@link DialogView} before resetting {@code categoryId}. On confirmation,
     * restores defaults, refreshes the visible screen, displays toast feedback, and prompts to
     * restart if any reset option requires an app restart.
     */
    public static void showResetConfirmDialog(
            @Nullable Activity activity,
            String categoryId,
            @Nullable String categoryTitle
    ) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            String targetId = resolveTargetGroupId(categoryId);
            String displayTitle = resolveCategoryTitle(targetId, categoryTitle);

            DialogView dialog = new DialogView(activity)
                    .setTitle(NewXSettingsHost.strOrFallback(
                            "piko_newx_category_reset_confirm_title",
                            "Reset %s to defaults?",
                            displayTitle
                    ))
                    .setSubtitle(NewXSettingsHost.strOrFallback(
                            "piko_newx_category_reset_confirm_message",
                            "Restore all %s settings to their default values? Custom rules and overrides in this category will also be cleared.",
                            displayTitle
                    ));
            dialog.getDialog().setCanceledOnTouchOutside(true);

            ButtonView cancel = SettingsUi.dialogButton(
                    activity,
                    NewXSettingsHost.strOrFallback("piko_newx_settings_cancel", "Cancel")
            );
            cancel.setOnClickListener(ignored -> dialog.dismiss());

            ButtonView reset = new ButtonView(
                    activity,
                    ButtonView.ButtonStyle.FILLED,
                    NewXSettingsHost.strOrFallback("piko_newx_category_reset_confirm_action", "Reset")
            );
            reset.setOnClickListener(ignored -> {
                dialog.dismiss();
                performConfirmedReset(activity, targetId, displayTitle);
            });

            dialog.addButton(cancel).addButton(reset).show();
        } catch (Throwable throwable) {
            logException("Failed to show category reset confirmation dialog for " + categoryId, throwable);
            showToastSafe(NewXSettingsHost.strOrFallback(
                    "piko_newx_category_reset_failed",
                    "Could not reset category settings"
            ));
        }
    }

    /**
     * Shows a picker sheet listing every NewX settings category (plus Translation) so users can
     * reset any category from Advanced -> Backup and restore.
     */
    public static void showCategoryResetPicker(@Nullable Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            ensureRegistryLoaded();
            List<PickerOption> options = collectPickerOptions();
            if (options.isEmpty()) {
                showToastSafe(NewXSettingsHost.strOrFallback(
                        "piko_newx_category_reset_picker_empty",
                        "No settings categories available"
                ));
                return;
            }

            TrayView tray = new TrayView(activity)
                    .setTitle(NewXSettingsHost.strOrFallback(
                            "piko_newx_category_reset_picker_title",
                            "Reset category settings"
                    ))
                    .setSubtitle(NewXSettingsHost.strOrFallback(
                            "piko_newx_category_reset_picker_summary",
                            "Restore any settings category to its default values"
                    ))
                    .setCanceledOnTouchOutside(true);

            LinearLayout list = new LinearLayout(activity);
            list.setOrientation(LinearLayout.VERTICAL);

            int padH = Theme.dpToPx(activity, 24f);
            int padV = Theme.dpToPx(activity, 14f);
            int summaryTop = Theme.dpToPx(activity, 2f);

            for (int index = 0; index < options.size(); index++) {
                PickerOption option = options.get(index);
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setPadding(padH, padV, padH, padV);
                row.setClickable(true);
                row.setFocusable(true);
                SettingsUi.applyRippleBackground(row);

                TextView titleView = SettingsUi.titleText(activity);
                titleView.setText(option.title);
                row.addView(titleView, new LinearLayout.LayoutParams(-1, -2));

                if (option.summary != null && !option.summary.isEmpty()) {
                    TextView summaryView = SettingsUi.summaryText(activity);
                    summaryView.setText(option.summary);
                    LinearLayout.LayoutParams summaryParams = new LinearLayout.LayoutParams(-1, -2);
                    summaryParams.topMargin = summaryTop;
                    row.addView(summaryView, summaryParams);
                }

                row.setOnClickListener(ignored -> {
                    tray.dismiss();
                    showResetConfirmDialog(activity, option.id, option.title);
                });

                list.addView(row, new LinearLayout.LayoutParams(-1, -2));
                if (index + 1 < options.size()) {
                    list.addView(SettingsUi.divider(activity));
                }
            }

            tray.setScrollableBodyView(list);

            ButtonView cancel = SettingsUi.sheetButton(
                    activity,
                    NewXSettingsHost.strOrFallback("piko_newx_settings_cancel", "Cancel")
            );
            cancel.setOnClickListener(ignored -> tray.dismiss());
            tray.addButton(cancel).show();
        } catch (Throwable throwable) {
            logException("Failed to show category reset picker", throwable);
            showToastSafe(NewXSettingsHost.strOrFallback(
                    "piko_newx_category_reset_failed",
                    "Could not reset category settings"
            ));
        }
    }

    private static void performConfirmedReset(
            Activity activity,
            String targetId,
            String displayTitle
    ) {
        try {
            ResetOutcome outcome = resetCategoryDetailed(activity, targetId);
            if (outcome.resetCount <= 0) {
                showToastSafe(NewXSettingsHost.strOrFallback(
                        "piko_newx_category_reset_already_default",
                        "%s settings are already at defaults",
                        displayTitle
                ));
                return;
            }

            if (outcome.resetCount == 1) {
                showToastSafe(NewXSettingsHost.strOrFallback(
                        "piko_newx_category_reset_done_single",
                        "Reset 1 %s setting to defaults",
                        displayTitle
                ));
            } else {
                showToastSafe(NewXSettingsHost.strOrFallback(
                        "piko_newx_category_reset_done",
                        "Reset %1$d %2$s settings to defaults",
                        outcome.resetCount,
                        displayTitle
                ));
            }

            refreshVisibleSettingsScreen(activity);
            if (outcome.restartRecommended) {
                showRestartPrompt(activity);
            }
        } catch (Throwable throwable) {
            logException("Failed to reset category " + targetId, throwable);
            showToastSafe(NewXSettingsHost.strOrFallback(
                    "piko_newx_category_reset_failed",
                    "Could not reset category settings"
            ));
        }
    }

    @SuppressWarnings("deprecation")
    private static void refreshVisibleSettingsScreen(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            FragmentManager fragmentManager = activity.getFragmentManager();
            if (fragmentManager != null && fragmentManager.getBackStackEntryCount() > 0) {
                // Pop the current category PreferenceFragment so reopening it re-renders fresh defaults.
                fragmentManager.popBackStack();
            }
        } catch (RuntimeException ignored) {
        }
    }

    private static void showRestartPrompt(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        DialogView dialog = new DialogView(activity)
                .setTitle(NewXSettingsHost.strOrFallback("piko_newx_restart_title", "Restart X?"))
                .setSubtitle(NewXSettingsHost.strOrFallback(
                        "piko_newx_restart_summary",
                        "Restart the app now to apply this change."
                ));
        dialog.getDialog().setCanceledOnTouchOutside(true);

        ButtonView cancel = SettingsUi.dialogButton(
                activity,
                NewXSettingsHost.strOrFallback("piko_newx_settings_cancel", "Cancel")
        );
        cancel.setOnClickListener(ignored -> dialog.dismiss());

        ButtonView restart = new ButtonView(
                activity,
                ButtonView.ButtonStyle.FILLED,
                NewXSettingsHost.strOrFallback("piko_newx_restart_now", "Restart now")
        );
        restart.setOnClickListener(ignored -> {
            dialog.dismiss();
            Utils.restartApp(activity);
        });

        dialog.addButton(cancel).addButton(restart).show();
    }

    static List<PickerOption> collectPickerOptions() {
        List<PickerOption> options = new ArrayList<>();
        Set<String> addedIds = new HashSet<>();

        try {
            if (SettingsRegistry.isLoaded()) {
                for (SettingsNode.Category category : SettingsRegistry.catalog()) {
                    if (category == null || !category.visible) continue;
                    if (!addedIds.add(category.id)) continue;
                    options.add(new PickerOption(
                            category.id,
                            resolveCategoryTitle(category.id, safeNodeText(category.title)),
                            safeNodeText(category.summary)
                    ));
                }
                SettingsNode.Group translationGroup = findGroupSafely(GROUP_TRANSLATION);
                if (translationGroup != null && translationGroup.visible && addedIds.add(GROUP_TRANSLATION)) {
                    options.add(new PickerOption(
                            GROUP_TRANSLATION,
                            resolveCategoryTitle(GROUP_TRANSLATION, safeNodeText(translationGroup.title)),
                            safeNodeText(translationGroup.summary)
                    ));
                }
            }
        } catch (Throwable ignored) {
        }

        if (options.isEmpty()) {
            for (String fallbackId : Arrays.asList(
                    CATEGORY_TIMELINE,
                    CATEGORY_CONTENT,
                    GROUP_TRANSLATION,
                    CATEGORY_APPEARANCE,
                    CATEGORY_POST_ACTIONS_MEDIA,
                    CATEGORY_LINKS,
                    CATEGORY_NAVIGATION,
                    CATEGORY_ADVANCED
            )) {
                options.add(new PickerOption(fallbackId, fallbackCategoryTitle(fallbackId), null));
            }
        }
        return options;
    }

    static ResetOutcome resetCustomStoresForCategory(
            @Nullable Context context,
            String canonicalCategoryId
    ) {
        int resetCount = 0;
        boolean restartRecommended = false;

        if (CATEGORY_TIMELINE.equals(canonicalCategoryId)) {
            resetCount += resetForYouTopicFilterStore();
        } else if (CATEGORY_CONTENT.equals(canonicalCategoryId)) {
            resetCount += resetPostFilterStore();
            resetCount += resetVerifiedWhitelistStore();
            resetCount += resetTranslationStores();
        } else if (GROUP_TRANSLATION.equals(canonicalCategoryId)
                || LEGACY_CATEGORY_TRANSLATION.equals(canonicalCategoryId)) {
            resetCount += resetTranslationStores();
        } else if (CATEGORY_POST_ACTIONS_MEDIA.equals(canonicalCategoryId)) {
            int profileTabs = resetProfileTabsStore();
            resetCount += profileTabs;
            if (profileTabs > 0) restartRecommended = true;
        } else if (CATEGORY_NAVIGATION.equals(canonicalCategoryId)) {
            int navBar = resetNavBarStore();
            resetCount += navBar;
            if (navBar > 0) restartRecommended = true;
        } else if (CATEGORY_ADVANCED.equals(canonicalCategoryId)) {
            int featureSwitches = resetFeatureSwitchStore();
            resetCount += featureSwitches;
            if (featureSwitches > 0) restartRecommended = true;
        }

        return new ResetOutcome(resetCount, restartRecommended);
    }

    static int resetForYouTopicFilterStore() {
        try {
            ForYouTopicFilter.Settings settings = ForYouTopicFilter.shared();
            int count = 0;
            if (resetSetting(settings.enabled)) count++;
            if (resetSetting(settings.selectedTopicIds)) count++;
            if (count > 0) {
                TimelineRefreshGate.markForYouFilterRefresh();
            }
            return count;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    static int resetPostFilterStore() {
        try {
            PostFilterRuleStore store = PostFilterRuleStore.shared();
            int count = 0;
            if (!store.isEnabled()) {
                store.setEnabled(true);
                count++;
            }
            if (store.isCorrupted() || !store.snapshot().getRules().isEmpty()) {
                store.resetCorrupted();
                count++;
            }
            return count;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    static int resetVerifiedWhitelistStore() {
        try {
            VerifiedAccountWhitelistStore store = VerifiedAccountWhitelistStore.shared();
            Set<String> accounts = store.snapshot();
            if (accounts == null || accounts.isEmpty()) return 0;
            for (String account : new ArrayList<>(accounts)) {
                store.remove(account);
            }
            return 1;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    static int resetTranslationStores() {
        int count = 0;
        try {
            TranslatorConfig config = TranslatorConfig.shared();
            if (!TranslatorConfig.GOOGLE_ID.equals(config.selectedId())) {
                config.select(TranslatorConfig.GOOGLE_ID);
                count++;
            }
            String targetLanguage = config.targetLanguageSetting();
            if (targetLanguage != null && !targetLanguage.isEmpty()) {
                config.setTargetLanguage("");
                count++;
            }
            Set<String> excluded = config.excludedLanguages();
            if (excluded != null && !excluded.isEmpty()) {
                config.setExcludedLanguages(Collections.emptySet());
                count++;
            }
            List<TranslatorConfig.CustomProvider> providers =
                    new ArrayList<>(config.customProviders());
            if (!providers.isEmpty()) {
                for (TranslatorConfig.CustomProvider provider : providers) {
                    config.removeCustom(provider.id);
                }
                count++;
            }
        } catch (Throwable ignored) {
        }
        clearTranslationCacheSafely();
        return count;
    }

    static void clearTranslationCacheSafely() {
        try {
            Class<?> cacheClass = Class.forName(TRANSLATION_CACHE_CLASS);
            Method clear = cacheClass.getDeclaredMethod("clear");
            clear.setAccessible(true);
            clear.invoke(null);
        } catch (Throwable ignored) {
        }
    }

    static int resetNavBarStore() {
        try {
            return resetNavBarStore(NavBarConfig.shared());
        } catch (Throwable ignored) {
            return 0;
        }
    }

    static int resetNavBarStore(NavBarConfig config) {
        if (config == null) return 0;
        boolean modified = isNavBarModified(config);
        config.reset();
        return modified ? 1 : 0;
    }

    private static boolean isNavBarModified(NavBarConfig config) {
        if (!config.hiddenTabs().isEmpty()) return true;
        for (String fieldName : Arrays.asList("order", "hidden", "replacement")) {
            try {
                Field field = NavBarConfig.class.getDeclaredField(fieldName);
                field.setAccessible(true);
                Object value = field.get(config);
                if (value instanceof Setting<?> setting) {
                    Object current = setting.get();
                    if (current != null && !Objects.equals(current, setting.defaultValue)) {
                        return true;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    static int resetProfileTabsStore() {
        try {
            return resetProfileTabsStore(ProfileTabsConfig.shared());
        } catch (Throwable ignored) {
            return 0;
        }
    }

    static int resetProfileTabsStore(ProfileTabsConfig config) {
        if (config == null) return 0;
        boolean modified = !config.storedOrder().isEmpty() || !config.hiddenTabs().isEmpty();
        config.reset();
        return modified ? 1 : 0;
    }

    static int resetFeatureSwitchStore() {
        try {
            return resetFeatureSwitchStore(FeatureSwitchStore.shared());
        } catch (Throwable ignored) {
            return 0;
        }
    }

    static int resetFeatureSwitchStore(FeatureSwitchStore store) {
        if (store == null) return 0;
        try {
            boolean hasUserOverrides = false;
            for (FeatureSwitchStore.Entry entry : store.snapshot("")) {
                if (entry.hasUserOverride() || entry.hasMismatchedUserOverride()) {
                    hasUserOverrides = true;
                    break;
                }
            }
            if (!hasUserOverrides) return 0;
            store.importOverrides(EMPTY_FEATURE_SWITCH_OVERRIDES_JSON);
            return 1;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static void ensureRegistryLoaded() {
        if (SettingsRegistry.isLoaded()) return;
        try {
            SettingsRegistry.load();
        } catch (Throwable ignored) {
        }
    }

    @Nullable
    private static SettingsNode.Group findGroupSafely(@Nullable String groupId) {
        if (groupId == null || groupId.isEmpty() || !SettingsRegistry.isLoaded()) return null;
        try {
            return SettingsRegistry.getGroup(groupId);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static String resolveCategoryTitle(String categoryId, @Nullable String explicitTitle) {
        if (explicitTitle != null && !explicitTitle.trim().isEmpty()) {
            return explicitTitle.trim();
        }
        SettingsNode.Group group = findGroupSafely(categoryId);
        if (group != null) {
            String resolved = safeNodeText(group.title);
            if (resolved != null && !resolved.isEmpty()) return resolved;
        }
        return fallbackCategoryTitle(categoryId);
    }

    static String fallbackCategoryTitle(@Nullable String categoryId) {
        if (categoryId == null) return "Settings";
        switch (categoryId) {
            case CATEGORY_TIMELINE:
                return "Timeline";
            case CATEGORY_CONTENT:
                return "Content";
            case CATEGORY_APPEARANCE:
                return "Appearance";
            case CATEGORY_POST_ACTIONS_MEDIA:
                return "Posts and media";
            case CATEGORY_LINKS:
                return "Links";
            case CATEGORY_NAVIGATION:
                return "Navigation";
            case CATEGORY_ADVANCED:
                return "Advanced";
            case GROUP_TRANSLATION:
            case LEGACY_CATEGORY_TRANSLATION:
                return "Translation";
            default:
                return "Settings";
        }
    }

    @Nullable
    private static String safeNodeText(@Nullable Object stringRef) {
        if (stringRef == null) return null;
        try {
            String value = stringRef.toString();
            return (value == null || value.trim().isEmpty()) ? null : value.trim();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void showToastSafe(String message) {
        if (message == null || message.isEmpty()) return;
        try {
            Utils.showToastShort(message);
        } catch (Throwable ignored) {
        }
    }

    private static void logException(String message, Throwable throwable) {
        try {
            NewXLogger.printException(() -> message, throwable);
        } catch (Throwable ignored) {
        }
    }

    // -------------------------------------------------------------------------
    // SettingsActionHandler implementations registered by CategoryResetPatch.kt
    // -------------------------------------------------------------------------

    public static final class ResetTimelineAction implements SettingsActionHandler {
        public ResetTimelineAction() {
        }

        @Override
        public void run(Activity activity) {
            showResetConfirmDialog(activity, CATEGORY_TIMELINE, null);
        }
    }

    public static final class ResetContentAction implements SettingsActionHandler {
        public ResetContentAction() {
        }

        @Override
        public void run(Activity activity) {
            showResetConfirmDialog(activity, CATEGORY_CONTENT, null);
        }
    }

    public static final class ResetAppearanceAction implements SettingsActionHandler {
        public ResetAppearanceAction() {
        }

        @Override
        public void run(Activity activity) {
            showResetConfirmDialog(activity, CATEGORY_APPEARANCE, null);
        }
    }

    public static final class ResetPostActionsMediaAction implements SettingsActionHandler {
        public ResetPostActionsMediaAction() {
        }

        @Override
        public void run(Activity activity) {
            showResetConfirmDialog(activity, CATEGORY_POST_ACTIONS_MEDIA, null);
        }
    }

    public static final class ResetLinksAction implements SettingsActionHandler {
        public ResetLinksAction() {
        }

        @Override
        public void run(Activity activity) {
            showResetConfirmDialog(activity, CATEGORY_LINKS, null);
        }
    }

    public static final class ResetNavigationAction implements SettingsActionHandler {
        public ResetNavigationAction() {
        }

        @Override
        public void run(Activity activity) {
            showResetConfirmDialog(activity, CATEGORY_NAVIGATION, null);
        }
    }

    public static final class ResetTranslationAction implements SettingsActionHandler {
        public ResetTranslationAction() {
        }

        @Override
        public void run(Activity activity) {
            showResetConfirmDialog(activity, GROUP_TRANSLATION, null);
        }
    }

    public static final class ResetAdvancedAction implements SettingsActionHandler {
        public ResetAdvancedAction() {
        }

        @Override
        public void run(Activity activity) {
            showResetConfirmDialog(activity, CATEGORY_ADVANCED, null);
        }
    }

    public static final class ResetCategoryPickerAction implements SettingsActionHandler {
        public ResetCategoryPickerAction() {
        }

        @Override
        public void run(Activity activity) {
            showCategoryResetPicker(activity);
        }
    }
}
