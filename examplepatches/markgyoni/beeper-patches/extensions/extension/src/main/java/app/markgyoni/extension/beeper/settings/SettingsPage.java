package app.markgyoni.extension.beeper.settings;

/**
 * The "Morphe" page in the settings of the app.
 *
 * The page is made of the app's own composables, so it looks and works like the other settings pages.
 * Their names are obfuscated, so the "Morphe settings" patch writes the calls to them into the
 * placeholder methods below.
 */
@SuppressWarnings("unused")
public final class SettingsPage {
    /** Opens a page of the app. Only set while the app draws its settings list. */
    private static Object navigator;

    private static Object content;

    private SettingsPage() {
    }

    // region Called by the patched app code.

    /** Called when the app draws its settings list. */
    public static void setSettingsScreen(Object settingsScreen) {
        navigator = getNavigator(settingsScreen);
    }

    /** Called after the last row of the settings list. */
    public static void drawSettingsRow(Object composer) {
        // Not the first row of its group, but the last one.
        drawRow(settingsIcon(), "Morphe", null, false, true, new OpenSettingsPage(navigator), composer);
        navigator = null;
    }

    /** Called instead of the content of the app page that the patch replaces. */
    public static void drawPage(Object navigateBack, Object composer) {
        if (content == null) {
            content = createContent(new SettingsPageContent());
        }
        drawScaffold(navigateBack, content, composer);
    }

    // endregion

    static Object open(Object navigator) {
        return navigator == null ? null : navigate(navigator);
    }

    static void drawContent(Object composer) {
        if (Settings.rows().isEmpty()) {
            drawCard("No settings", "None of the installed patches has settings.", composer);
            return;
        }

        drawCard("Morphe patches", "Turn each patch on or off. Go back to the chat or inbox to see a change.",
                composer);

        String section = null;
        for (Object row : Settings.rows()) {
            String rowSection = row instanceof Setting ? ((Setting) row).section : ((SettingsLink) row).section;
            if (!rowSection.equals(section)) {
                section = rowSection;
                drawHeader(section, composer);
            }
            if (row instanceof Setting) {
                drawSetting((Setting) row, composer);
            } else {
                SettingsLink link = (SettingsLink) row;
                drawRow(linkIcon(), link.title, link.summary, true, true, link, composer);
            }
        }
    }

    private static void drawSetting(Setting setting, Object composer) {
        if (setting.state == null) {
            setting.state = createState(Settings.get(setting));
            setting.titleContent = createText(setting.title);
            setting.summaryContent = createText(setting.summary);
            setting.changeListener = new SettingChangeListener(setting);
        }
        // Reading the state here makes Compose draw the page again when it changes.
        drawSwitch(setting.titleContent, setting.summaryContent, (Boolean) readState(setting.state),
                setting.changeListener, composer);
    }

    // region Placeholders. The patch replaces them with calls to obfuscated app code.

    private static Object getNavigator(Object settingsScreen) {
        return null;
    }

    private static Object navigate(Object navigator) {
        return null;
    }

    private static Object createContent(Object function) {
        return null;
    }

    private static Object createText(String text) {
        return null;
    }

    private static Object createState(Object value) {
        return null;
    }

    private static Object readState(Object state) {
        return null;
    }

    static void writeState(Object state, Object value) {
    }

    private static int settingsIcon() {
        return 0;
    }

    private static int linkIcon() {
        return 0;
    }

    private static void drawRow(int icon, String title, String summary, boolean first, boolean last,
                                Object onClick, Object composer) {
    }

    private static void drawScaffold(Object navigateBack, Object content, Object composer) {
    }

    private static void drawCard(String title, String text, Object composer) {
    }

    private static void drawHeader(String title, Object composer) {
    }

    private static void drawSwitch(Object title, Object summary, boolean checked, Object onChange,
                                   Object composer) {
    }

    // endregion
}
