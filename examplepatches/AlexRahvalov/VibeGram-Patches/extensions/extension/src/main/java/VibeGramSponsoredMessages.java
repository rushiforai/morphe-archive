import android.content.Context;
import app.vibegram.extension.settings.VibeGramDiagnostics;
import app.vibegram.extension.settings.VibeGramSettingItem;
import app.vibegram.extension.settings.VibeGramSettingsRegistry;
import app.vibegram.extension.settings.VibeGramSettingsStore;
import app.vibegram.extension.settings.VibeGramStrings;

/**
 * Runtime controller for Hide Sponsored Messages (channel ads, video ads, feed ads)
 * on Telegram Android 13.4.6 (build 74211).
 *
 * Registers under the shared Level-1 "Контент / Content" category (VibeGramChatsGroupScreen).
 */
public final class VibeGramSponsoredMessages implements
        VibeGramSettingItem.OnToggleListener,
        VibeGramSettingsRegistry.ResetListener,
        VibeGramSettingsRegistry.ReloadListener,
        VibeGramSettingsRegistry.DiagnosticProvider {
    public static final String PREF_KEY = "hide_sponsored_messages";
    private static final boolean DEFAULT_ENABLED = true;

    private static final VibeGramSponsoredMessages INSTANCE = new VibeGramSponsoredMessages();

    private static volatile boolean initialized;
    private static volatile boolean enabled = DEFAULT_ENABLED;

    private VibeGramSponsoredMessages() {
    }

    public static void init(Context context) {
        if (initialized) {
            return;
        }
        initialized = true;
        VibeGramLocale.install();
        enabled = VibeGramSettingsStore.getBoolean(context, PREF_KEY, DEFAULT_ENABLED);

        VibeGramSettingsRegistry.registerPatchModule("hide_sponsored_messages");
        VibeGramSettingsRegistry.registerResetListener(INSTANCE);
        VibeGramSettingsRegistry.registerReloadListener(INSTANCE);
        VibeGramSettingsRegistry.registerDiagnosticProvider(INSTANCE);
        VibeGramSettingsRegistry.ensureChatsCategory();

        VibeGramSettingsRegistry.registerSectionItem(
                VibeGramSettingsRegistry.CATEGORY_CHATS,
                "vibegram_content_feed",
                10,
                VibeGramStrings.text("Лента", "Feed"),
                VibeGramStrings.text(
                        "Скрывает спонсируемые сообщения, видеорекламу, панель историй и кольца историй на аватарах.",
                        "Hides sponsored messages, video ads, the Stories bar, and story rings on avatars."
                ),
                VibeGramSettingItem.toggle(
                        PREF_KEY,
                        VibeGramStrings.text("Скрывать рекламу в каналах", "Hide channel ads"),
                        DEFAULT_ENABLED,
                        INSTANCE
                )
        );
    }

    public static boolean isEnabled() {
        return enabled;
    }

    @Override
    public void onToggle(Context context, boolean newValue) {
        enabled = newValue;
    }

    @Override
    public void onReset(Context context) {
        enabled = DEFAULT_ENABLED;
    }

    @Override
    public void onSettingsImported(Context context) {
        enabled = VibeGramSettingsStore.getBoolean(context, PREF_KEY, DEFAULT_ENABLED);
    }

    @Override
    public void appendDiagnostics(Context context, StringBuilder sb) {
        boolean val = VibeGramSettingsStore.getBoolean(context, PREF_KEY, DEFAULT_ENABLED);
        sb.append('\n').append("hide_sponsored_messages: ").append(VibeGramDiagnostics.onOff(val));
    }
}
