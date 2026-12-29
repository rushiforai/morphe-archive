import app.vibegram.extension.settings.VibeGramSettingsRegistry;
import app.vibegram.extension.settings.VibeGramStrings;

/**
 * Level-2/3 group screen for "О патче" / "About" (Project metadata, feedback & controls).
 */
public final class VibeGramAboutGroupScreen extends VibeGramSettingsGroupScreen {
    public VibeGramAboutGroupScreen() {
        super(
                VibeGramSettingsRegistry.CATEGORY_ABOUT,
                VibeGramStrings.pick("О патче", "About")
        );
    }
}
