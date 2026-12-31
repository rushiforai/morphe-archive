package app.markgyoni.extension.beeper.settings;

/** An on/off setting of one patch. The patches register these at patch time. */
final class Setting {
    final String section;
    final String key;
    final String title;
    final String summary;
    final boolean defaultValue;

    /** The saved value, or null before it is loaded. */
    volatile Boolean value;

    /** Compose objects of the settings page. Only the main thread uses them. */
    Object state;
    Object titleContent;
    Object summaryContent;
    SettingChangeListener changeListener;

    Setting(String section, String key, String title, String summary, boolean defaultValue) {
        this.section = section;
        this.key = key;
        this.title = title;
        this.summary = summary;
        this.defaultValue = defaultValue;
    }
}
