package app.markgyoni.extension.beeper.settings;

/**
 * The onCheckedChange action of a switch in the Morphe settings page.
 * The patch adds the obfuscated Kotlin Function1 interface to this class.
 */
@SuppressWarnings("unused")
public final class SettingChangeListener {
    private final Setting setting;

    SettingChangeListener(Setting setting) {
        this.setting = setting;
    }

    public Object invoke(Object checked) {
        Settings.set(setting, (Boolean) checked);
        return null;
    }
}
