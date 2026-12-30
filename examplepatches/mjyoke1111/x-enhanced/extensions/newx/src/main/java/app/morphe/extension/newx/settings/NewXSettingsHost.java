package app.morphe.extension.newx.settings;

import android.app.Activity;
import android.content.Context;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.morphe.extension.crimera.settings.SettingsHost;
import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.crimera.settings.SettingsUi;
import app.morphe.extension.crimera.theme.PikoTheme;
import app.morphe.extension.crimera.ui.ButtonView;
import app.morphe.extension.crimera.ui.DialogView;
import app.morphe.extension.newx.featureswitches.FeatureSwitchStore;
import app.morphe.extension.newx.misc.NavBarConfig;
import app.morphe.extension.newx.misc.NewXDownloadFolders;
import app.morphe.extension.newx.misc.ProfileTabsConfig;
import app.morphe.extension.newx.misc.UpdateFont;
import app.morphe.extension.newx.postfilter.PostFilterRuleStore;
import app.morphe.extension.newx.postfilter.VerifiedAccountWhitelistStore;
import app.morphe.extension.newx.timeline.ForYouTopicFilter;
import app.morphe.extension.newx.translation.TranslatorConfig;
import app.morphe.extension.newx.ui.NewXSettingsTheme;
import app.morphe.extension.newx.updates.AppUpdateManager;
import app.morphe.extension.shared.StringRef;

/** Binds the shared settings system to NewX: its logger, resources, theme and built-in settings. */
public final class NewXSettingsHost {
    private static final String STRING_PREFIX = "piko_newx_";
    private static final String BACKUP_FILE_PREFIX = "piko_newx_settings_";
    private static final String CUSTOM_FONT_ENABLED_ID = "newx.content.custom_font.enabled";
    private static final String CUSTOM_EMOJI_FONT_ENABLED_ID = "newx.content.custom_emoji_font.enabled";

    private NewXSettingsHost() {
    }

    /**
     * Injection point: the patch calls this from the application init hook, before
     * {@code SettingsRegistry.load()}. Safe to call more than once.
     */
    public static void install() {
        PikoTheme.install(new NewXSettingsTheme());
        SettingsHost.install(SettingsHost.builder(NewXLogger.logger(), STRING_PREFIX)
                .backupFilePrefix(BACKUP_FILE_PREFIX)
                .icons("ic_vector_arrow_left", "ic_vector_search_stroke", "ic_vector_close")
                .beforeBackup(NewXSettingsHost::loadStoresForBackup)
                .contributor(BuiltInSettings::register)
                .build());
        NewXSettingsSearchEnhancer.installIfLoaded();
        try {
            AppUpdateManager.onHostInstalled();
        } catch (Throwable throwable) {
            NewXLogger.printException(() -> "Failed to schedule update check", throwable);
        }
    }

    /** Convenience entry point to reset a single category's settings and custom stores. */
    public static int resetCategory(Context context, String categoryId) {
        return CategoryResetManager.resetCategory(context, categoryId);
    }

    /** Convenience entry point to display the per-category reset picker sheet. */
    public static void showCategoryResetPicker(Activity activity) {
        CategoryResetManager.showCategoryResetPicker(activity);
    }

    /** The backup exports whatever settings are loaded, so create the lazily built stores first. */
    static void loadStoresForBackup() {
        FeatureSwitchStore.shared();
        ForYouTopicFilter.shared().enabled.get();
        PostFilterRuleStore.shared();
        TranslatorConfig.shared();
        NavBarConfig.shared();
        ProfileTabsConfig.shared();
        VerifiedAccountWhitelistStore.shared();
    }

    /**
     * Alerts the user after a settings restore when restored features depend on local secrets,
     * SAF folder grants, or private font files that backups intentionally omit or cannot transfer.
     */
    static void showPostRestoreNoticeIfNeeded(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            List<String> items = collectPostRestoreNoticeItems(activity);
            if (items.isEmpty()) return;

            StringBuilder message = new StringBuilder(strOrFallback(
                    "piko_newx_restore_notice_message",
                    "Settings were restored, but the following items require manual setup:"
            ));
            for (String item : items) {
                message.append("\n\n\u2022 ").append(item);
            }

            DialogView dialog = new DialogView(activity)
                    .setTitle(strOrFallback(
                            "piko_newx_restore_notice_title",
                            "Additional setup required"
                    ))
                    .setSubtitle(message.toString());
            dialog.getDialog().setCanceledOnTouchOutside(true);
            ButtonView ok = SettingsUi.dialogButton(
                    activity,
                    strOrFallback("piko_newx_settings_ok", "OK")
            );
            ok.setOnClickListener(ignored -> dialog.dismiss());
            dialog.addButton(ok).show();
        } catch (Throwable throwable) {
            NewXLogger.printException(() -> "Failed to show post-restore setup notice", throwable);
        }
    }

    static List<String> collectPostRestoreNoticeItems(Context context) {
        List<String> items = new ArrayList<>();
        if (context == null) return items;

        if (needsTranslatorApiKeySetup()) {
            items.add(strOrFallback(
                    "piko_newx_restore_notice_translator_keys",
                    "Custom translator API keys are not included in backups. Re-enter them in Content > Translation."
            ));
        }
        if (needsDownloadFolderSetup(context)) {
            items.add(strOrFallback(
                    "piko_newx_restore_notice_download_folders",
                    "Download folder permissions must be granted again in Posts and media > Inline download."
            ));
        }
        if (needsCustomFontSetup(context)) {
            items.add(strOrFallback(
                    "piko_newx_restore_notice_custom_fonts",
                    "Custom font .ttf files are not included in backups. Re-import them in Appearance > Fonts."
            ));
        }
        return items;
    }

    private static boolean needsTranslatorApiKeySetup() {
        try {
            for (TranslatorConfig.CustomProvider provider : TranslatorConfig.shared().customProviders()) {
                if ((provider.type == TranslatorConfig.CustomType.OPENAI
                        || provider.type == TranslatorConfig.CustomType.DEEPL)
                        && (provider.apiKey == null || provider.apiKey.trim().isEmpty())) {
                    return true;
                }
            }
        } catch (RuntimeException ignored) {
        }
        return false;
    }

    private static boolean needsDownloadFolderSetup(Context context) {
        try {
            return NewXDownloadFolders.destinationState(context, NewXDownloadFolders.MediaKind.IMAGES)
                    == NewXDownloadFolders.DestinationState.UNUSABLE
                    || NewXDownloadFolders.destinationState(context, NewXDownloadFolders.MediaKind.VIDEOS)
                    == NewXDownloadFolders.DestinationState.UNUSABLE;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private static boolean needsCustomFontSetup(Context context) {
        try {
            File filesDir = context.getFilesDir();
            if (filesDir == null) return false;
            boolean missingTextFont =
                    SettingsRegistry.getBooleanOrDefault(CUSTOM_FONT_ENABLED_ID, false)
                            && !new File(filesDir, UpdateFont.FONT_FILE_NAME).isFile();
            boolean missingEmojiFont =
                    SettingsRegistry.getBooleanOrDefault(CUSTOM_EMOJI_FONT_ENABLED_ID, false)
                            && !new File(filesDir, UpdateFont.EMOJI_FONT_FILE_NAME).isFile();
            return missingTextFont || missingEmojiFont;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    static String strOrFallback(String key, String fallback) {
        try {
            String value = StringRef.str(key);
            if (value != null && !value.isEmpty() && !value.equals(key)) return value;
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    static String strOrFallback(String key, String fallback, Object... args) {
        if (args == null || args.length == 0) {
            return strOrFallback(key, fallback);
        }
        try {
            String value = StringRef.str(key, args);
            if (value != null && !value.isEmpty() && !value.equals(key)) return value;
        } catch (Throwable ignored) {
        }
        try {
            return String.format(Locale.getDefault(), fallback, args);
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }
}
