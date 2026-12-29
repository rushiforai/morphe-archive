import android.content.Context;
import app.vibegram.extension.settings.VibeGramDiagnostics;
import app.vibegram.extension.settings.VibeGramSettingItem;
import app.vibegram.extension.settings.VibeGramSettingsRegistry;
import app.vibegram.extension.settings.VibeGramSettingsStore;
import app.vibegram.extension.settings.VibeGramStrings;

/**
 * Runtime controller for Unlock Content Restrictions (noforwards copy/forward/save
 * and FLAG_SECURE screenshot bypass) on Telegram Android 13.4.6 (build 74211).
 *
 * Registers under the shared Level-1 "Контент / Content" category (VibeGramChatsGroupScreen).
 */
public final class VibeGramContentRestrictions implements
        VibeGramSettingsRegistry.ResetListener,
        VibeGramSettingsRegistry.ReloadListener,
        VibeGramSettingsRegistry.DiagnosticProvider {
    public static final String KEY_COPY_FORWARD = "unlock_copy_forward";
    public static final String KEY_SCREENSHOTS = "unlock_screenshots";

    private static final boolean DEFAULT_ENABLED = false;

    private static final VibeGramContentRestrictions INSTANCE = new VibeGramContentRestrictions();

    private static volatile boolean initialized;
    private static volatile boolean copyForwardUnlocked = DEFAULT_ENABLED;
    private static volatile boolean screenshotsUnlocked = DEFAULT_ENABLED;

    private VibeGramContentRestrictions() {
    }

    public static void init(Context context) {
        if (initialized) {
            return;
        }
        initialized = true;
        VibeGramLocale.install();
        copyForwardUnlocked = VibeGramSettingsStore.getBoolean(
                context,
                KEY_COPY_FORWARD,
                DEFAULT_ENABLED
        );
        screenshotsUnlocked = VibeGramSettingsStore.getBoolean(
                context,
                KEY_SCREENSHOTS,
                DEFAULT_ENABLED
        );

        VibeGramSettingsRegistry.registerPatchModule("unlock_content_restrictions");
        VibeGramSettingsRegistry.registerResetListener(INSTANCE);
        VibeGramSettingsRegistry.registerReloadListener(INSTANCE);
        VibeGramSettingsRegistry.registerDiagnosticProvider(INSTANCE);
        VibeGramSettingsRegistry.ensureChatsCategory();

        VibeGramSettingsRegistry.registerSectionItem(
                VibeGramSettingsRegistry.CATEGORY_CHATS,
                "vibegram_content_protection",
                20,
                VibeGramStrings.text("Защита контента", "Content protection"),
                null,
                VibeGramSettingItem.toggle(
                        KEY_COPY_FORWARD,
                        VibeGramStrings.text(
                                "Разрешить копирование и пересылку",
                                "Allow copy and forward"
                        ),
                        DEFAULT_ENABLED,
                        new VibeGramSettingItem.OnToggleListener() {
                            @Override
                            public void onToggle(Context ctx, boolean newValue) {
                                copyForwardUnlocked = newValue;
                            }
                        }
                )
        );
        VibeGramSettingsRegistry.registerSectionItem(
                VibeGramSettingsRegistry.CATEGORY_CHATS,
                "vibegram_content_protection",
                20,
                VibeGramStrings.text("Защита контента", "Content protection"),
                VibeGramStrings.text(
                        "Снимает запрет на копирование, сохранение медиа и скриншоты в защищённых чатах и каналах. Экран код-пароля и секретные чаты остаются защищёнными.",
                        "Removes copy, media saving, forwarding, and screenshot restrictions in protected chats and channels. Passcode lock screen and Secret Chats stay protected."
                ),
                VibeGramSettingItem.toggle(
                        KEY_SCREENSHOTS,
                        VibeGramStrings.text("Разрешить скриншоты", "Allow screenshots"),
                        DEFAULT_ENABLED,
                        new VibeGramSettingItem.OnToggleListener() {
                            @Override
                            public void onToggle(Context ctx, boolean newValue) {
                                screenshotsUnlocked = newValue;
                            }
                        }
                )
        );
    }

    public static boolean isCopyForwardUnlocked() {
        return copyForwardUnlocked;
    }

    public static boolean isScreenshotsUnlocked() {
        return screenshotsUnlocked;
    }

    @Override
    public void onReset(Context context) {
        copyForwardUnlocked = DEFAULT_ENABLED;
        screenshotsUnlocked = DEFAULT_ENABLED;
    }

    @Override
    public void onSettingsImported(Context context) {
        copyForwardUnlocked = VibeGramSettingsStore.getBoolean(
                context,
                KEY_COPY_FORWARD,
                DEFAULT_ENABLED
        );
        screenshotsUnlocked = VibeGramSettingsStore.getBoolean(
                context,
                KEY_SCREENSHOTS,
                DEFAULT_ENABLED
        );
    }

    @Override
    public void appendDiagnostics(Context context, StringBuilder sb) {
        boolean copyFwd = VibeGramSettingsStore.getBoolean(
                context, KEY_COPY_FORWARD, DEFAULT_ENABLED
        );
        boolean shots = VibeGramSettingsStore.getBoolean(
                context, KEY_SCREENSHOTS, DEFAULT_ENABLED
        );
        sb.append('\n')
                .append("unlock_content: copy_forward=").append(VibeGramDiagnostics.onOff(copyFwd))
                .append(", screenshots=").append(VibeGramDiagnostics.onOff(shots));
    }
}
