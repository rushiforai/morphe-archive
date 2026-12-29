import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import app.vibegram.extension.settings.VibeGramSettingsCategory;
import app.vibegram.extension.settings.VibeGramSettingsRegistry;
import app.vibegram.extension.settings.VibeGramStrings;
import java.util.ArrayList;
import org.telegram.ui.ActionBar.e;

/**
 * Bridge kept in the unnamed package so smali hooks in Telegram's SettingsActivity (Lh7a)
 * can append a native Settings row via Ld7a.i(...) and open the root VibeGramSettingsScreen.
 */
public final class VibeGramSettingsBridge {
    private static final int ENTRY_ID = 0x56470001;
    private static final Object ENTRY_TAG = new Object();

    // Matches Telegram 13.4.6's squircle badge gradient style (indigo/violet accent).
    private static final int ICON_GRADIENT_TOP = 0xFF6C78FF;
    private static final int ICON_GRADIENT_BOTTOM = 0xFF4D5BF0;

    // Verified in resources.arsc of Telegram Android 13.4.6 (build 74211): drawable/settings_features.
    private static final int FALLBACK_ICON_RES = 0x7f0807da;

    static {
        VibeGramLocale.install();
        VibeGramSettingsRegistry.registerPatchModule("vibegram_settings");
        VibeGramSettingsRegistry.setAboutScreenFactory(
                new VibeGramSettingsCategory.ScreenFactory() {
                    @Override
                    public e createScreen(String categoryId) {
                        return new VibeGramAboutGroupScreen();
                    }
                }
        );
        VibeGramSettingsRegistry.setChatsScreenFactory(
                new VibeGramSettingsCategory.ScreenFactory() {
                    @Override
                    public e createScreen(String categoryId) {
                        return new VibeGramChatsGroupScreen();
                    }
                }
        );
        VibeGramSettingsRegistry.setAppearanceScreenFactory(
                new VibeGramSettingsCategory.ScreenFactory() {
                    @Override
                    public e createScreen(String categoryId) {
                        return new VibeGramAppearanceGroupScreen();
                    }
                }
        );
        VibeGramSettingsRegistry.setConfirmResetHandler(
                new VibeGramSettingsRegistry.ConfirmResetHandler() {
                    @Override
                    public void confirmReset(Activity activity, Runnable onConfirmed) {
                        VibeGramDialogs.showConfirm(
                                activity,
                                VibeGramStrings.pick(
                                        "Сбросить настройки?",
                                        "Reset settings?"
                                ),
                                VibeGramStrings.pick(
                                        "Все параметры VibeGram вернутся к значениям по умолчанию.",
                                        "All VibeGram patch settings will be restored to defaults."
                                ),
                                VibeGramStrings.pick("Сбросить", "Reset"),
                                VibeGramStrings.pick("Отмена", "Cancel"),
                                onConfirmed
                        );
                    }
                }
        );
    }

    private VibeGramSettingsBridge() {
    }

    @SuppressWarnings("unchecked")
    public static void appendSettingsEntry(e host, ArrayList rows) {
        if (host == null || rows == null) {
            return;
        }
        VibeGramLocale.install();
        int iconRes = resolveEntryIcon(host);
        rows.add(h3c.D(null));
        rows.add(h3c.v("VibeGram"));
        h3c row = d7a.i(
                ENTRY_ID,
                ICON_GRADIENT_TOP,
                ICON_GRADIENT_BOTTOM,
                iconRes,
                VibeGramStrings.pick("Настройки VibeGram", "VibeGram Settings"),
                VibeGramStrings.pick("Параметры патчей", "Patch settings"),
                null
        );
        if (row != null) {
            row.H = ENTRY_TAG;
            rows.add(row);
        }
    }

    public static boolean handleSettingsClick(e host, h3c item) {
        if (host == null || item == null) {
            return false;
        }
        if (item.d != ENTRY_ID || item.H != ENTRY_TAG) {
            return false;
        }
        host.presentFragment(new VibeGramSettingsScreen());
        return true;
    }

    private static int resolveEntryIcon(e host) {
        Context context = host.getContext();
        if (context != null) {
            Resources resources = context.getResources();
            if (resources != null) {
                int id = resources.getIdentifier(
                        "settings_features",
                        "drawable",
                        context.getPackageName()
                );
                if (id != 0) {
                    return id;
                }
            }
        }
        return FALLBACK_ICON_RES;
    }
}
