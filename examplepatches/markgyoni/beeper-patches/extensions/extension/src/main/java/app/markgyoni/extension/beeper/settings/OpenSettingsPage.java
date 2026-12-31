package app.markgyoni.extension.beeper.settings;

/**
 * The onClick action of the "Morphe" row in the settings of the app.
 * The patch adds the obfuscated Kotlin Function0 interface to this class.
 */
@SuppressWarnings("unused")
public final class OpenSettingsPage {
    private final Object navigator;

    OpenSettingsPage(Object navigator) {
        this.navigator = navigator;
    }

    public Object invoke() {
        return SettingsPage.open(navigator);
    }
}
