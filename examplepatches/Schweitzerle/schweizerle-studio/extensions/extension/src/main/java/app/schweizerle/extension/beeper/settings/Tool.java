package app.schweizerle.extension.beeper.settings;

import java.util.ArrayList;
import java.util.List;

/** A part of Beeper the studio can edit, and the screen it belongs to. */
enum Tool {
    INBOX_SCENE(Screen.INBOX, "Hintergrund", SectionIcon.Glyph.PICTURE),
    HEADER(Screen.INBOX, "Kopfzeile", SectionIcon.Glyph.HEADER),
    ROWS(Screen.INBOX, "Chatliste", SectionIcon.Glyph.LIST),
    DECOR(Screen.INBOX, "Dekor", SectionIcon.Glyph.DECOR),
    CHAT_SCENE(Screen.CHAT, "Hintergrund", SectionIcon.Glyph.PICTURE),
    BUBBLES(Screen.CHAT, "Nachrichten", SectionIcon.Glyph.BUBBLES),
    MOMENTS(Screen.CHAT, "Datum", SectionIcon.Glyph.MOMENTS),
    DETAILS(Screen.CHAT, "Reaktionen & Co.", SectionIcon.Glyph.DETAILS),
    TILES(Screen.MENUS, "Kacheln", SectionIcon.Glyph.TILES),
    POPUP(Screen.MENUS, "Dropdowns", SectionIcon.Glyph.POPUP);

    /** The tabs of the studio: whole looks first, then Beeper's screens one by one. */
    enum Screen {
        LOOKS("Looks", SectionIcon.Glyph.LOOKS),
        INBOX("Postfach", SectionIcon.Glyph.INBOX),
        CHAT("Chat", SectionIcon.Glyph.CHAT),
        MENUS("Menüs", SectionIcon.Glyph.MENU);

        final String title;
        final SectionIcon.Glyph glyph;

        Screen(String title, SectionIcon.Glyph glyph) {
            this.title = title;
            this.glyph = glyph;
        }

        List<Tool> tools() {
            List<Tool> tools = new ArrayList<>();
            for (Tool tool : Tool.values()) if (tool.screen == this) tools.add(tool);
            return tools;
        }

        static Screen named(String name) {
            for (Screen screen : values()) if (screen.name().equals(name)) return screen;
            return LOOKS;
        }
    }

    final Screen screen;
    final String title;
    final SectionIcon.Glyph glyph;

    Tool(Screen screen, String title, SectionIcon.Glyph glyph) {
        this.screen = screen;
        this.title = title;
        this.glyph = glyph;
    }

    /** Parts come and go with new versions. Null for a name that is not known any more. */
    static Tool named(String name) {
        for (Tool tool : values()) if (tool.name().equals(name)) return tool;
        return null;
    }
}
