import app.vibegram.extension.settings.VibeGramSettingsRegistry;
import app.vibegram.extension.settings.VibeGramStrings;

/**
 * Level-2 group screen for "Оформление" / "Appearance" (AMOLED settings).
 */
public final class VibeGramAppearanceGroupScreen extends VibeGramSettingsGroupScreen {
    public VibeGramAppearanceGroupScreen() {
        super(
                VibeGramSettingsRegistry.CATEGORY_APPEARANCE,
                VibeGramStrings.pick("Оформление", "Appearance")
        );
    }
}
