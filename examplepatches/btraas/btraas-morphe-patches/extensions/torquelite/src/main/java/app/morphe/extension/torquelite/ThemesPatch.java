package app.morphe.extension.torquelite;

@SuppressWarnings("unused")
public final class ThemesPatch {
    /** Theme list Torque Pro reads. Lite's own address (ian-hawkins.com) no longer exists. */
    public static final String THEME_LIST_URL = "http://themes.torque-bhp.com/torque/themes.txt";

    private ThemesPatch() {
    }

    /**
     * The list's preview and download links use a "themes*" host, which Pro expands to a mirror.
     * Lite can't, so point them at the main host.
     */
    public static String fixList(String list) {
        if (list == null) return null;
        return list.replace("://themes*.", "://themes.");
    }
}
