package app.saketh.extension.theme;

public enum CommunityTheme {
    PARCHMENT("parchment", "Parchment", "Warm paper with fine bookplate corners.",
            new Palette(0xfff5edda, 0xff302219, 0xff66503d, 0xfffaf1e0, 0xff7b431c, 0xffdfc394),
            new Palette(0xff251c17, 0xfff8ecd9, 0xffc8ac90, 0xff251c17, 0xffedbc83, 0xff513824)),
    MIDNIGHT("midnight", "Midnight", "Blue ink with a quiet constellation.",
            new Palette(0xffedf2fc, 0xff192538, 0xff415574, 0xffedf2fc, 0xff2b4781, 0xffc2d3f2),
            new Palette(0xff141c2d, 0xffe8edf9, 0xffa1b0ca, 0xff141c2d, 0xff9fc0ff, 0xff394d71)),
    MOSS("moss", "Moss", "Soft sage with fern fronds at the edges.",
            new Palette(0xffeaf1e4, 0xff203324, 0xff465c47, 0xffedf4e8, 0xff285233, 0xffb8d0ac),
            new Palette(0xff19251c, 0xffeaf1e4, 0xffacc2a8, 0xff19251c, 0xffa7cda0, 0xff314b37)),
    CATPPUCCIN("catppuccin", "Catppuccin", "Latte by day, Mocha by night.",
            new Palette(0xffeff1f5, 0xff4c4f69, 0xff5c5f77, 0xffeff1f5, 0xff7831d8, 0xffdce0e8),
            new Palette(0xff1e1e2e, 0xffcdd6f4, 0xffbac2de, 0xff1e1e2e, 0xffcba6f7, 0xff313244));

    private static final CommunityTheme[] PRESETS = values();

    public final String id, label, description;
    private final Palette day, night;

    CommunityTheme(String id, String label, String description, Palette day, Palette night) {
        this.id = id;
        this.label = label;
        this.description = description;
        this.day = day;
        this.night = night;
    }

    public Palette palette(boolean dark) { return dark ? night : day; }

    public static final class Palette {
        public final int background, text, muted, navigationSurface, accent, indicator;

        private Palette(int background, int text, int muted, int navigationSurface, int accent, int indicator) {
            this.background = background;
            this.text = text;
            this.muted = muted;
            this.navigationSurface = navigationSurface;
            this.accent = accent;
            this.indicator = indicator;
        }
    }

    public static CommunityTheme fromId(String id) {
        for (CommunityTheme theme : PRESETS) {
            if (theme.id.equals(id)) return theme;
        }
        return null;
    }

    public static CommunityTheme forIconPack(String style, CommunityTheme active) {
        if ("stock".equals(style)) return null;
        CommunityTheme pack = fromId(style);
        return pack == null ? active : pack;
    }

    public static String nativeColorRole(String name) {
        if (name.endsWith("_night")) name = name.substring(0, name.length() - 6);
        switch (name) {
            case "neutral_bg": return "backdrop";
            case "bottomBar_color_surface":
            case "aep_navigation_bottom_surface":
            case "neutral_surface": return "base";
            case "neutral_surface_medium":
            case "reader_color_surface": return "panel";
            case "neutral_surface_strong": return "raised";
            case "neutral_content": return "text";
            case "neutral_content_medium":
            case "reader_color_text_medium":
            case "reader_color_bubble_text":
            case "reader_color_farming_icon":
            case "reader_color_battery_healthy": return "muted";
            case "primary_content":
            case "primary_content_weak":
            case "primary_surface_emphasis":
            case "primary_brand":
            case "secondary_content":
            case "secondary_content_weak":
            case "secondary_surface_emphasis":
            case "reader_color_bubble_surface_strong":
            case "bottomBar_color_badge_surface": return "accent";
            case "primary_surface":
            case "secondary_surface":
            case "reader_color_bubble_surface":
            case "reader_color_farming_surface": return "soft";
            case "primary_content_on_emphasis":
            case "primary_content_on_emphasis_weak":
            case "primary_content_on_brand":
            case "primary_content_on_brand_weak":
            case "secondary_content_on_emphasis":
            case "secondary_content_on_emphasis_weak":
            case "reader_color_bubble_text_strong":
            case "bottomBar_color_badge_text": return "on_accent";
            case "neutral_opaque_border": return "border";
            default: return null;
        }
    }
}
