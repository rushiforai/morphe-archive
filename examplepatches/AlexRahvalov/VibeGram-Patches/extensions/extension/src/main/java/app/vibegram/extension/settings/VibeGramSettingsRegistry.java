package app.vibegram.extension.settings;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.widget.Toast;
import app.vibegram.extension.BuildConfig;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Central multi-level declarative registry for VibeGram Settings.
 *
 * Level 1 (root screen): ordered list of categories
 * (Ghost Mode -> Content -> Appearance -> ... -> About).
 * Level 2 (group screen): sections sorted by their declared order inside each category.
 *
 * All user-facing strings resolve dynamically via VibeGramStrings so switching
 * Telegram's in-app language updates every screen without restarting the app.
 */
public final class VibeGramSettingsRegistry {
    public static final String CATEGORY_PRIVACY = "vibegram_privacy";
    public static final String CATEGORY_CHATS = "vibegram_chats";
    public static final String CATEGORY_APPEARANCE = "vibegram_appearance";
    public static final String CATEGORY_ABOUT = "vibegram_about";

    private static final String[] PREFERRED_CATEGORY_ORDER = new String[] {
            CATEGORY_PRIVACY,
            CATEGORY_CHATS,
            CATEGORY_APPEARANCE
    };

    // Verified in resources.arsc of Telegram Android 13.4.6 (build 74211): drawable/settings_features.
    private static final int ICON_SETTINGS_FEATURES = 0x7f0807da;
    private static final int ICON_SETTINGS_CHAT = 0x7f0807d6;
    private static final int ABOUT_COLOR_TOP = 0xFF6C78FF;
    private static final int ABOUT_COLOR_BOTTOM = 0xFF4D5BF0;
    private static final int CHATS_COLOR_TOP = 0xFF38BDF8;
    private static final int CHATS_COLOR_BOTTOM = 0xFF2563EB;
    private static final int APPEARANCE_COLOR_TOP = 0xFF8B5CF6;
    private static final int APPEARANCE_COLOR_BOTTOM = 0xFF6D28D9;

    public interface ResetListener {
        void onReset(Context context);
    }

    public interface ReloadListener {
        void onSettingsImported(Context context);
    }

    public interface BackupActionHandler {
        void onExportRequested(Context context, Runnable refreshList);
        void onShareRequested(Context context, Runnable refreshList);
        void onImportRequested(Context context, Runnable refreshList);
    }

    public interface DiagnosticProvider {
        void appendDiagnostics(Context context, StringBuilder sb);
    }

    public interface ConfirmResetHandler {
        void confirmReset(Activity activity, Runnable onConfirmed);
    }

    private static final Object LOCK = new Object();
    private static final Map<String, MutableCategory> REGISTERED_CATEGORIES =
            new LinkedHashMap<String, MutableCategory>();
    private static final Set<String> REGISTERED_MODULES = new LinkedHashSet<String>();
    private static final List<ResetListener> RESET_LISTENERS = new ArrayList<ResetListener>();
    private static final List<ReloadListener> RELOAD_LISTENERS = new ArrayList<ReloadListener>();
    private static final List<DiagnosticProvider> DIAGNOSTIC_PROVIDERS =
            new ArrayList<DiagnosticProvider>();

    private static volatile VibeGramSettingItem.ValueProvider themeModeProvider;
    private static volatile VibeGramSettingsCategory.ScreenFactory aboutScreenFactory;
    private static volatile VibeGramSettingsCategory.ScreenFactory chatsScreenFactory;
    private static volatile VibeGramSettingsCategory.ScreenFactory appearanceScreenFactory;
    private static volatile ConfirmResetHandler confirmResetHandler;
    private static volatile WeakReference<BackupActionHandler> backupActionHandlerRef;
    private static volatile WeakReference<Activity> hostActivityRef;
    private static volatile boolean resetFeedbackShown;
    private static volatile boolean diagnosticsCopiedShown;
    private static volatile boolean bugReportFallbackCopied;

    private static final List<VibeGramSettingsSection> ABOUT_SECTIONS;

    static {
        List<VibeGramSettingItem> infoItems = new ArrayList<VibeGramSettingItem>();
        infoItems.add(VibeGramSettingItem.action(
                "vibegram_about_version",
                VibeGramStrings.text("Версия патча", "Patch version"),
                new VibeGramSettingItem.ValueProvider() {
                    @Override
                    public CharSequence getValue(Context context) {
                        return BuildConfig.VIBEGRAM_VERSION;
                    }
                },
                new VibeGramSettingItem.OnActionClickListener() {
                    @Override
                    public void onClick(Context context, Runnable refreshList) {
                        copyTextToClipboard(context, "VibeGram Version", BuildConfig.VIBEGRAM_VERSION);
                    }
                }
        ));
        infoItems.add(VibeGramSettingItem.info(
                "vibegram_about_target",
                VibeGramStrings.text("Целевая версия", "Target version"),
                "13.4.6 (74211)"
        ));
        infoItems.add(VibeGramSettingItem.info(
                "vibegram_about_actual_tg",
                VibeGramStrings.text("Версия Telegram", "Telegram version"),
                new VibeGramSettingItem.ValueProvider() {
                    @Override
                    public CharSequence getValue(Context context) {
                        return resolveActualTelegramVersion(context);
                    }
                }
        ));
        infoItems.add(VibeGramSettingItem.info(
                "vibegram_about_modules",
                VibeGramStrings.text("Активные модули", "Active modules"),
                new VibeGramSettingItem.ValueProvider() {
                    @Override
                    public CharSequence getValue(Context context) {
                        return String.valueOf(getRegisteredModuleCount());
                    }
                }
        ));
        infoItems.add(VibeGramSettingItem.info(
                "vibegram_about_license",
                VibeGramStrings.text("Лицензия", "License"),
                "GPL-3.0-only"
        ));
        infoItems.add(VibeGramSettingItem.action(
                "vibegram_about_changelog",
                VibeGramStrings.text("Список изменений", "Changelog"),
                new VibeGramSettingItem.ValueProvider() {
                    @Override
                    public CharSequence getValue(Context context) {
                        return "GitHub";
                    }
                },
                new VibeGramSettingItem.OnActionClickListener() {
                    @Override
                    public void onClick(Context context, Runnable refreshList) {
                        VibeGramDiagnostics.openUrl(
                                context,
                                "https://github.com/AlexRahvalov/VibeGram-Patches/blob/main/CHANGELOG.md"
                        );
                    }
                }
        ));
        infoItems.add(VibeGramSettingItem.action(
                "vibegram_about_repo",
                VibeGramStrings.text("Репозиторий", "Repository"),
                new VibeGramSettingItem.ValueProvider() {
                    @Override
                    public CharSequence getValue(Context context) {
                        return "GitHub";
                    }
                },
                new VibeGramSettingItem.OnActionClickListener() {
                    @Override
                    public void onClick(Context context, Runnable refreshList) {
                        VibeGramDiagnostics.openUrl(
                                context,
                                "https://github.com/AlexRahvalov/VibeGram-Patches"
                        );
                    }
                }
        ));

        List<VibeGramSettingItem> feedbackItems = new ArrayList<VibeGramSettingItem>();
        feedbackItems.add(VibeGramSettingItem.action(
                "vibegram_about_bug_report",
                VibeGramStrings.text("Сообщить об ошибке", "Report a bug"),
                new VibeGramSettingItem.ValueProvider() {
                    @Override
                    public CharSequence getValue(Context context) {
                        if (bugReportFallbackCopied) {
                            return VibeGramStrings.pick("Скопировано", "Copied");
                        }
                        return "GitHub";
                    }
                },
                new VibeGramSettingItem.OnActionClickListener() {
                    @Override
                    public void onClick(Context context, Runnable refreshList) {
                        bugReportFallbackCopied = false;
                        diagnosticsCopiedShown = false;
                        resetFeedbackShown = false;
                        String url = VibeGramDiagnostics.buildBugReportUrl(context);
                        boolean opened = VibeGramDiagnostics.openUrl(context, url);
                        if (!opened) {
                            bugReportFallbackCopied = VibeGramDiagnostics.copyDiagnostics(context);
                        }
                        if (refreshList != null) {
                            refreshList.run();
                        }
                    }
                }
        ));
        feedbackItems.add(VibeGramSettingItem.action(
                "vibegram_about_feature_request",
                VibeGramStrings.text("Предложить функцию", "Request a feature"),
                new VibeGramSettingItem.ValueProvider() {
                    @Override
                    public CharSequence getValue(Context context) {
                        return "GitHub";
                    }
                },
                new VibeGramSettingItem.OnActionClickListener() {
                    @Override
                    public void onClick(Context context, Runnable refreshList) {
                        clearFeedbackFlags();
                        VibeGramDiagnostics.openUrl(
                                context,
                                VibeGramDiagnostics.buildFeatureRequestUrl()
                        );
                    }
                }
        ));
        feedbackItems.add(VibeGramSettingItem.action(
                "vibegram_about_copy_diagnostics",
                VibeGramStrings.text("Скопировать диагностику", "Copy diagnostics"),
                new VibeGramSettingItem.ValueProvider() {
                    @Override
                    public CharSequence getValue(Context context) {
                        return diagnosticsCopiedShown
                                ? VibeGramStrings.pick("Скопировано", "Copied")
                                : VibeGramStrings.pick("Буфер обмена", "Clipboard");
                    }
                },
                new VibeGramSettingItem.OnActionClickListener() {
                    @Override
                    public void onClick(Context context, Runnable refreshList) {
                        resetFeedbackShown = false;
                        bugReportFallbackCopied = false;
                        diagnosticsCopiedShown = VibeGramDiagnostics.copyDiagnostics(context);
                        if (refreshList != null) {
                            refreshList.run();
                        }
                    }
                }
        ));

        List<VibeGramSettingItem> backupItems = new ArrayList<VibeGramSettingItem>();
        backupItems.add(VibeGramSettingItem.action(
                "vibegram_about_export_json",
                VibeGramStrings.text("Экспорт настроек (JSON)", "Export settings (JSON)"),
                new VibeGramSettingItem.ValueProvider() {
                    @Override
                    public CharSequence getValue(Context context) {
                        return VibeGramSettingsBackup.getLastBackupLabel(context);
                    }
                },
                new VibeGramSettingItem.OnActionClickListener() {
                    @Override
                    public void onClick(Context context, Runnable refreshList) {
                        clearFeedbackFlags();
                        BackupActionHandler handler = getBackupActionHandler();
                        if (handler != null) {
                            handler.onExportRequested(context, refreshList);
                        }
                    }
                }
        ));
        backupItems.add(VibeGramSettingItem.action(
                "vibegram_about_import_json",
                VibeGramStrings.text("Импорт настроек (JSON)", "Import settings (JSON)"),
                new VibeGramSettingItem.ValueProvider() {
                    @Override
                    public CharSequence getValue(Context context) {
                        return "JSON";
                    }
                },
                new VibeGramSettingItem.OnActionClickListener() {
                    @Override
                    public void onClick(Context context, Runnable refreshList) {
                        clearFeedbackFlags();
                        BackupActionHandler handler = getBackupActionHandler();
                        if (handler != null) {
                            handler.onImportRequested(context, refreshList);
                        }
                    }
                }
        ));

        List<VibeGramSettingItem> resetItems = new ArrayList<VibeGramSettingItem>();
        resetItems.add(VibeGramSettingItem.action(
                "vibegram_about_reset",
                VibeGramStrings.text("Сбросить настройки VibeGram", "Reset VibeGram settings"),
                new VibeGramSettingItem.ValueProvider() {
                    @Override
                    public CharSequence getValue(Context context) {
                        return resetFeedbackShown
                                ? VibeGramStrings.pick("Сброшено", "Reset")
                                : "";
                    }
                },
                new VibeGramSettingItem.OnActionClickListener() {
                    @Override
                    public void onClick(final Context context, final Runnable refreshList) {
                        final Runnable performReset = new Runnable() {
                            @Override
                            public void run() {
                                resetAllSettings(context);
                                diagnosticsCopiedShown = false;
                                bugReportFallbackCopied = false;
                                resetFeedbackShown = true;
                                if (refreshList != null) {
                                    refreshList.run();
                                }
                            }
                        };
                        Activity activity = getHostActivity();
                        ConfirmResetHandler handler = confirmResetHandler;
                        if (handler != null && activity != null) {
                            handler.confirmReset(activity, performReset);
                        } else {
                            performReset.run();
                        }
                    }
                }
        ));

        List<VibeGramSettingsSection> sections = new ArrayList<VibeGramSettingsSection>();
        sections.add(new VibeGramSettingsSection(
                "vibegram_about_info",
                10,
                VibeGramStrings.text("Сведения", "Details"),
                VibeGramStrings.text(
                        "Независимый набор патчей для Telegram Android с нативным интерфейсом и поддержкой тем Telegram.",
                        "An independent patch suite for Telegram Android with native UI and Telegram theme support."
                ),
                infoItems
        ));
        sections.add(new VibeGramSettingsSection(
                "vibegram_about_feedback",
                20,
                VibeGramStrings.text("Обратная связь", "Feedback"),
                VibeGramStrings.text(
                        "Форма ошибки автоматически подставляет только технические данные (версии, устройство, модули и тумблеры) — без аккаунтов и переписок.",
                        "The bug form prefills only technical data (versions, device, modules, and toggles) — never accounts, chats, or personal info."
                ),
                feedbackItems
        ));
        sections.add(new VibeGramSettingsSection(
                "vibegram_about_backup",
                25,
                VibeGramStrings.text("Резервная копия", "Backup"),
                VibeGramStrings.text(
                        "Сохраняет файл в Download/Telegram/VibeGram/config или позволяет отправить его в любой мессенджер. Без аккаунтов, переписок и API-ключей.",
                        "Saves to Download/Telegram/VibeGram/config or shares via any messenger. Never includes accounts, chats, or API keys."
                ),
                backupItems
        ));
        sections.add(new VibeGramSettingsSection(
                "vibegram_about_reset",
                30,
                VibeGramStrings.text("Сброс", "Reset"),
                VibeGramStrings.text(
                        "Возвращает все параметры патчей VibeGram к значениям по умолчанию.",
                        "Restores all VibeGram patch settings to their default values."
                ),
                resetItems
        ));
        ABOUT_SECTIONS = Collections.unmodifiableList(sections);
    }

    private VibeGramSettingsRegistry() {
    }

    public static void setHostActivity(Activity activity) {
        hostActivityRef = activity != null ? new WeakReference<Activity>(activity) : null;
    }

    public static Activity getHostActivity() {
        WeakReference<Activity> ref = hostActivityRef;
        return ref != null ? ref.get() : null;
    }

    public static void setConfirmResetHandler(ConfirmResetHandler handler) {
        confirmResetHandler = handler;
    }

    public static void setBackupActionHandler(BackupActionHandler handler) {
        backupActionHandlerRef = handler != null
                ? new WeakReference<BackupActionHandler>(handler)
                : null;
    }

    private static BackupActionHandler getBackupActionHandler() {
        WeakReference<BackupActionHandler> ref = backupActionHandlerRef;
        return ref != null ? ref.get() : null;
    }

    private static String resolveActualTelegramVersion(Context context) {
        if (context == null) {
            return "unknown";
        }
        try {
            PackageInfo pi = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            String name = pi.versionName != null ? pi.versionName : "";
            int code = pi.versionCode;
            String actual = name + " (" + code + ")";
            if (!"13.4.6".equals(name) || (code != 74211 && (code / 10) != 74211)) {
                return "\u26A0 " + actual;
            }
            return actual;
        } catch (Throwable t) {
            VibeGramLog.warn("registry.tgVersion", t);
            return "unknown";
        }
    }

    private static void copyTextToClipboard(Context context, String label, String text) {
        if (context == null || text == null) {
            return;
        }
        try {
            ClipboardManager cm =
                    (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(label, text));
                Toast.makeText(
                        context,
                        VibeGramStrings.pick("Скопировано", "Copied"),
                        Toast.LENGTH_SHORT
                ).show();
            }
        } catch (Throwable t) {
            VibeGramLog.warn("registry.copy", t);
        }
    }

    public static void registerPatchModule(String moduleId) {
        if (moduleId == null || moduleId.length() == 0) {
            return;
        }
        synchronized (LOCK) {
            REGISTERED_MODULES.add(moduleId);
        }
    }

    public static int getRegisteredModuleCount() {
        synchronized (LOCK) {
            return REGISTERED_MODULES.size();
        }
    }

    public static List<String> getRegisteredModules() {
        synchronized (LOCK) {
            return Collections.unmodifiableList(new ArrayList<String>(REGISTERED_MODULES));
        }
    }

    public static void registerResetListener(ResetListener listener) {
        if (listener == null) {
            return;
        }
        synchronized (LOCK) {
            if (!RESET_LISTENERS.contains(listener)) {
                RESET_LISTENERS.add(listener);
            }
        }
    }

    public static void registerReloadListener(ReloadListener listener) {
        if (listener == null) {
            return;
        }
        synchronized (LOCK) {
            if (!RELOAD_LISTENERS.contains(listener)) {
                RELOAD_LISTENERS.add(listener);
            }
        }
    }

    public static void registerDiagnosticProvider(DiagnosticProvider provider) {
        if (provider == null) {
            return;
        }
        synchronized (LOCK) {
            if (!DIAGNOSTIC_PROVIDERS.contains(provider)) {
                DIAGNOSTIC_PROVIDERS.add(provider);
            }
        }
    }

    public static List<DiagnosticProvider> getDiagnosticProviders() {
        synchronized (LOCK) {
            return Collections.unmodifiableList(
                    new ArrayList<DiagnosticProvider>(DIAGNOSTIC_PROVIDERS)
            );
        }
    }

    public static void resetAllSettings(Context context) {
        VibeGramSettingsStore.clearAll(context);
        List<ResetListener> snapshot;
        synchronized (LOCK) {
            snapshot = new ArrayList<ResetListener>(RESET_LISTENERS);
        }
        for (int i = 0; i < snapshot.size(); i++) {
            try {
                snapshot.get(i).onReset(context);
            } catch (Throwable t) {
                VibeGramLog.warn("registry.onReset", t);
            }
        }
    }

    public static void reloadAllSettings(Context context) {
        List<ReloadListener> snapshot;
        synchronized (LOCK) {
            snapshot = new ArrayList<ReloadListener>(RELOAD_LISTENERS);
        }
        for (int i = 0; i < snapshot.size(); i++) {
            try {
                snapshot.get(i).onSettingsImported(context);
            } catch (Throwable t) {
                VibeGramLog.warn("registry.onReload", t);
            }
        }
    }

    public static void clearResetFeedback() {
        clearFeedbackFlags();
    }

    public static void clearFeedbackFlags() {
        resetFeedbackShown = false;
        diagnosticsCopiedShown = false;
        bugReportFallbackCopied = false;
    }

    public static void setThemeModeProvider(VibeGramSettingItem.ValueProvider provider) {
        themeModeProvider = provider;
    }

    public static CharSequence getThemeModeLabel(Context context) {
        VibeGramSettingItem.ValueProvider provider = themeModeProvider;
        if (provider != null) {
            CharSequence value = provider.getValue(context);
            if (value != null && value.length() > 0) {
                return value;
            }
        }
        return VibeGramStrings.pick("Тема Telegram", "Telegram Theme");
    }

    public static void setAboutScreenFactory(VibeGramSettingsCategory.ScreenFactory factory) {
        aboutScreenFactory = factory;
    }

    public static void setChatsScreenFactory(VibeGramSettingsCategory.ScreenFactory factory) {
        chatsScreenFactory = factory;
    }

    public static void setAppearanceScreenFactory(VibeGramSettingsCategory.ScreenFactory factory) {
        appearanceScreenFactory = factory;
    }

    /**
     * Ensures the shared Level-1 "Content" category exists with consistent icon, color,
     * screen factory, and dynamic subtitle listing active content features.
     */
    public static void ensureChatsCategory() {
        registerCategory(
                CATEGORY_CHATS,
                VibeGramStrings.text("Контент", "Content"),
                new VibeGramSettingItem.ValueProvider() {
                    @Override
                    public CharSequence getValue(Context context) {
                        return buildContentCategorySubtitle(context);
                    }
                },
                "settings_folders",
                ICON_SETTINGS_CHAT,
                CHATS_COLOR_TOP,
                CHATS_COLOR_BOTTOM,
                chatsScreenFactory
        );
    }

    /**
     * Ensures the shared Level-1 "Appearance" category exists with consistent icon, color,
     * screen factory, and dynamic theme-mode subtitle even when AMOLED Theme is not installed.
     */
    public static void ensureAppearanceCategory() {
        registerCategory(
                CATEGORY_APPEARANCE,
                VibeGramStrings.text("Оформление", "Appearance"),
                new VibeGramSettingItem.ValueProvider() {
                    @Override
                    public CharSequence getValue(Context context) {
                        return getThemeModeLabel(context);
                    }
                },
                "settings_chat",
                ICON_SETTINGS_CHAT,
                APPEARANCE_COLOR_TOP,
                APPEARANCE_COLOR_BOTTOM,
                appearanceScreenFactory
        );
    }

    private static CharSequence buildContentCategorySubtitle(Context context) {
        VibeGramSettingsCategory content = getCategory(CATEGORY_CHATS);
        if (content == null) {
            return VibeGramStrings.pick("Настройки контента", "Content settings");
        }
        List<String> activeNames = new ArrayList<String>(4);
        List<VibeGramSettingsSection> sections = content.getSections();
        for (int s = 0; s < sections.size(); s++) {
            List<VibeGramSettingItem> items = sections.get(s).getItems();
            for (int i = 0; i < items.size(); i++) {
                VibeGramSettingItem item = items.get(i);
                if (item.getType() == VibeGramSettingItem.Type.TOGGLE
                        && VibeGramSettingsStore.getBoolean(
                                context,
                                item.getKey(),
                                item.getDefaultBoolean()
                        )) {
                    activeNames.add(shortContentLabel(item.getKey(), item.getTitle()));
                }
            }
        }
        if (activeNames.isEmpty()) {
            return VibeGramStrings.pick("Стандарт", "Default");
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < activeNames.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(activeNames.get(i));
        }
        return sb.toString();
    }

    private static String shortContentLabel(String key, String fallback) {
        if ("hide_sponsored_messages".equals(key)) {
            return VibeGramStrings.pick("Реклама", "Ads");
        }
        if ("hide_stories".equals(key)) {
            return VibeGramStrings.pick("Истории", "Stories");
        }
        if ("unlock_copy_forward".equals(key)) {
            return VibeGramStrings.pick("Копирование", "Copy");
        }
        if ("unlock_screenshots".equals(key)) {
            return VibeGramStrings.pick("Скриншоты", "Screenshots");
        }
        if ("anti_delete_messages".equals(key)) {
            return VibeGramStrings.pick("Удалённые", "Deleted");
        }
        if ("edit_history_enabled".equals(key)) {
            return VibeGramStrings.pick("Правки", "Edits");
        }
        return fallback;
    }

    public static void registerCategory(
            String categoryId,
            String title,
            VibeGramSettingItem.ValueProvider subtitleProvider,
            String iconName,
            int fallbackIconRes,
            int iconColorTop,
            int iconColorBottom,
            VibeGramSettingsCategory.ScreenFactory screenFactory
    ) {
        registerCategory(
                categoryId,
                VibeGramStrings.literal(title),
                subtitleProvider,
                iconName,
                fallbackIconRes,
                iconColorTop,
                iconColorBottom,
                screenFactory
        );
    }

    public static void registerCategory(
            String categoryId,
            VibeGramStrings.TextProvider titleProvider,
            VibeGramSettingItem.ValueProvider subtitleProvider,
            String iconName,
            int fallbackIconRes,
            int iconColorTop,
            int iconColorBottom,
            VibeGramSettingsCategory.ScreenFactory screenFactory
    ) {
        if (categoryId == null) {
            return;
        }
        synchronized (LOCK) {
            MutableCategory category = REGISTERED_CATEGORIES.get(categoryId);
            if (category == null) {
                category = new MutableCategory(categoryId);
                REGISTERED_CATEGORIES.put(categoryId, category);
            }
            if (titleProvider != null) {
                category.titleProvider = titleProvider;
            }
            if (subtitleProvider != null) {
                category.subtitleProvider = subtitleProvider;
            }
            if (iconName != null) {
                category.iconName = iconName;
            }
            if (fallbackIconRes != 0) {
                category.fallbackIconRes = fallbackIconRes;
            }
            if (iconColorTop != 0) {
                category.iconColorTop = iconColorTop;
            }
            if (iconColorBottom != 0) {
                category.iconColorBottom = iconColorBottom;
            }
            if (screenFactory != null) {
                category.screenFactory = screenFactory;
            }
        }
    }

    public static void registerSectionItem(
            String categoryId,
            String sectionId,
            String sectionTitle,
            String sectionFooter,
            VibeGramSettingItem item
    ) {
        registerSectionItem(
                categoryId,
                sectionId,
                VibeGramSettingsSection.DEFAULT_ORDER,
                VibeGramStrings.literal(sectionTitle),
                VibeGramStrings.literal(sectionFooter),
                item
        );
    }

    public static void registerSectionItem(
            String categoryId,
            String sectionId,
            VibeGramStrings.TextProvider sectionTitleProvider,
            VibeGramStrings.TextProvider sectionFooterProvider,
            VibeGramSettingItem item
    ) {
        registerSectionItem(
                categoryId,
                sectionId,
                VibeGramSettingsSection.DEFAULT_ORDER,
                sectionTitleProvider,
                sectionFooterProvider,
                item
        );
    }

    public static void registerSectionItem(
            String categoryId,
            String sectionId,
            int sectionOrder,
            VibeGramStrings.TextProvider sectionTitleProvider,
            VibeGramStrings.TextProvider sectionFooterProvider,
            VibeGramSettingItem item
    ) {
        if (categoryId == null || sectionId == null || item == null) {
            return;
        }
        clearFeedbackFlags();
        synchronized (LOCK) {
            MutableCategory category = REGISTERED_CATEGORIES.get(categoryId);
            if (category == null) {
                category = new MutableCategory(categoryId);
                category.titleProvider = sectionTitleProvider != null
                        ? sectionTitleProvider
                        : VibeGramStrings.literal(categoryId);
                REGISTERED_CATEGORIES.put(categoryId, category);
            }
            category.putSectionItem(
                    sectionId,
                    sectionOrder,
                    sectionTitleProvider,
                    sectionFooterProvider,
                    item
            );
        }
    }

    public static List<VibeGramSettingsCategory> getCategories() {
        List<VibeGramSettingsCategory> result = new ArrayList<VibeGramSettingsCategory>();
        Set<String> added = new LinkedHashSet<String>();
        synchronized (LOCK) {
            for (int i = 0; i < PREFERRED_CATEGORY_ORDER.length; i++) {
                String preferredId = PREFERRED_CATEGORY_ORDER[i];
                MutableCategory category = REGISTERED_CATEGORIES.get(preferredId);
                if (category != null && !category.sections.isEmpty()) {
                    result.add(category.toImmutable());
                    added.add(preferredId);
                }
            }
            for (MutableCategory category : REGISTERED_CATEGORIES.values()) {
                if (!added.contains(category.id) && !category.sections.isEmpty()) {
                    result.add(category.toImmutable());
                    added.add(category.id);
                }
            }
        }
        result.add(buildAboutCategory());
        return Collections.unmodifiableList(result);
    }

    public static VibeGramSettingsCategory getCategory(String categoryId) {
        if (CATEGORY_ABOUT.equals(categoryId)) {
            return buildAboutCategory();
        }
        if (categoryId == null) {
            return null;
        }
        synchronized (LOCK) {
            MutableCategory category = REGISTERED_CATEGORIES.get(categoryId);
            return category != null ? category.toImmutable() : null;
        }
    }

    private static VibeGramSettingsCategory buildAboutCategory() {
        return new VibeGramSettingsCategory(
                CATEGORY_ABOUT,
                VibeGramStrings.text("О патче", "About"),
                new VibeGramSettingItem.ValueProvider() {
                    @Override
                    public CharSequence getValue(Context context) {
                        return "VibeGram " + BuildConfig.VIBEGRAM_VERSION;
                    }
                },
                "settings_features",
                ICON_SETTINGS_FEATURES,
                ABOUT_COLOR_TOP,
                ABOUT_COLOR_BOTTOM,
                ABOUT_SECTIONS,
                aboutScreenFactory
        );
    }

    private static final class MutableCategory {
        final String id;
        VibeGramStrings.TextProvider titleProvider;
        VibeGramSettingItem.ValueProvider subtitleProvider;
        String iconName = "settings_features";
        int fallbackIconRes = ICON_SETTINGS_FEATURES;
        int iconColorTop = ABOUT_COLOR_TOP;
        int iconColorBottom = ABOUT_COLOR_BOTTOM;
        VibeGramSettingsCategory.ScreenFactory screenFactory;
        final Map<String, MutableSection> sections = new LinkedHashMap<String, MutableSection>();
        int nextSeq = 0;

        MutableCategory(String id) {
            this.id = id;
        }

        void putSectionItem(
                String sectionId,
                int order,
                VibeGramStrings.TextProvider sectionTitleProvider,
                VibeGramStrings.TextProvider sectionFooterProvider,
                VibeGramSettingItem item
        ) {
            MutableSection section = sections.get(sectionId);
            if (section == null) {
                section = new MutableSection(
                        sectionId,
                        order,
                        nextSeq++,
                        sectionTitleProvider,
                        sectionFooterProvider
                );
                sections.put(sectionId, section);
            } else {
                if (order != VibeGramSettingsSection.DEFAULT_ORDER) {
                    section.order = order;
                }
                if (sectionTitleProvider != null) {
                    section.titleProvider = sectionTitleProvider;
                }
                if (sectionFooterProvider != null) {
                    section.footerProvider = sectionFooterProvider;
                }
            }
            section.putItem(item);
        }

        VibeGramSettingsCategory toImmutable() {
            List<MutableSection> ordered = new ArrayList<MutableSection>();
            for (MutableSection section : sections.values()) {
                if (!section.items.isEmpty()) {
                    ordered.add(section);
                }
            }
            Collections.sort(ordered, new Comparator<MutableSection>() {
                @Override
                public int compare(MutableSection a, MutableSection b) {
                    if (a.order != b.order) {
                        return a.order < b.order ? -1 : 1;
                    }
                    return a.seq < b.seq ? -1 : (a.seq > b.seq ? 1 : 0);
                }
            });
            List<VibeGramSettingsSection> list = new ArrayList<VibeGramSettingsSection>(ordered.size());
            for (int i = 0; i < ordered.size(); i++) {
                list.add(ordered.get(i).toImmutable());
            }
            return new VibeGramSettingsCategory(
                    id,
                    titleProvider != null ? titleProvider : VibeGramStrings.literal(id),
                    subtitleProvider,
                    iconName,
                    fallbackIconRes,
                    iconColorTop,
                    iconColorBottom,
                    list,
                    screenFactory
            );
        }
    }

    private static final class MutableSection {
        final String id;
        int order;
        final int seq;
        VibeGramStrings.TextProvider titleProvider;
        VibeGramStrings.TextProvider footerProvider;
        final List<VibeGramSettingItem> items = new ArrayList<VibeGramSettingItem>();

        MutableSection(
                String id,
                int order,
                int seq,
                VibeGramStrings.TextProvider titleProvider,
                VibeGramStrings.TextProvider footerProvider
        ) {
            this.id = id;
            this.order = order;
            this.seq = seq;
            this.titleProvider = titleProvider;
            this.footerProvider = footerProvider;
        }

        void putItem(VibeGramSettingItem item) {
            String key = item.getKey();
            if (key != null) {
                for (int i = 0; i < items.size(); i++) {
                    if (key.equals(items.get(i).getKey())) {
                        items.set(i, item);
                        return;
                    }
                }
            }
            items.add(item);
        }

        VibeGramSettingsSection toImmutable() {
            return new VibeGramSettingsSection(id, order, titleProvider, footerProvider, items);
        }
    }
}
