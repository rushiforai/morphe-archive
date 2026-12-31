package app.markgyoni.extension.beeper.settings;

/**
 * The composable content of the Morphe settings page: content(columnScope, composer, changed).
 * The patch adds the obfuscated Kotlin Function3 interface to this class.
 */
@SuppressWarnings("unused")
public final class SettingsPageContent {
    public Object invoke(Object columnScope, Object composer, Object changed) {
        SettingsPage.drawContent(composer);
        return null;
    }
}
