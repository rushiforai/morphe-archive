import app.saketh.extension.theme.CommunityTheme;

/** Run with CommunityTheme.java using javac, then java CommunityThemeCheck. */
public final class CommunityThemeCheck {
    public static void main(String[] args) {
        require(CommunityTheme.fromId("parchment") == CommunityTheme.PARCHMENT, "Restore saved Parchment");
        require(CommunityTheme.fromId("midnight") == CommunityTheme.MIDNIGHT, "Restore saved Midnight");
        require(CommunityTheme.fromId("moss") == CommunityTheme.MOSS, "Restore saved Moss");
        require(CommunityTheme.fromId("catppuccin") == CommunityTheme.CATPPUCCIN, "Restore saved Catppuccin");
        require(CommunityTheme.CATPPUCCIN.palette(false).background == 0xffeff1f5, "Catppuccin day uses Latte Base");
        require(CommunityTheme.CATPPUCCIN.palette(true).background == 0xff1e1e2e, "Catppuccin night uses Mocha Base");
        require(CommunityTheme.fromId("retired-theme") == null, "Unknown preference IDs must keep stock or existing overrides");
        require(CommunityTheme.fromId(null) == null, "Unset preference IDs must keep stock or existing overrides");
        require(CommunityTheme.fromId("") == null, "Empty preference IDs must keep stock or existing overrides");

        require(CommunityTheme.forIconPack("", CommunityTheme.PARCHMENT) == CommunityTheme.PARCHMENT,
                "Match theme must use the active preset's whole pack");
        require(CommunityTheme.forIconPack("", null) == null, "Match theme must keep stock icons without a preset");
        require(CommunityTheme.forIconPack("midnight", CommunityTheme.PARCHMENT) == CommunityTheme.MIDNIGHT,
                "An explicit pack must override the active preset's artwork");
        require(CommunityTheme.forIconPack("moss", null) == CommunityTheme.MOSS,
                "An explicit pack must survive a theme reset");
        require(CommunityTheme.forIconPack("stock", CommunityTheme.MOSS) == null, "Stock icons must override any preset");
        require(CommunityTheme.forIconPack("retired-theme", CommunityTheme.MOSS) == CommunityTheme.MOSS,
                "An unknown pack must act like Match theme");

        require("base".equals(CommunityTheme.nativeColorRole("neutral_surface_night")), "Night surface uses the base role");
        require("backdrop".equals(CommunityTheme.nativeColorRole("neutral_bg")), "The main shell must match the preset without losing contrast with white text");
        require("backdrop".equals(CommunityTheme.nativeColorRole("neutral_bg_night")), "The dark main shell must match the preset too");
        String pageSurface = CommunityTheme.nativeColorRole("neutral_surface");
        require(pageSurface.equals(CommunityTheme.nativeColorRole("bottomBar_color_surface")), "The XML bottom bar must match the page surface");
        require(pageSurface.equals(CommunityTheme.nativeColorRole("bottomBar_color_surface_night")), "The night XML bottom bar must match the page surface");
        require(pageSurface.equals(CommunityTheme.nativeColorRole("aep_navigation_bottom_surface")), "The adaptive bottom bar must match the page surface");
        require("panel".equals(CommunityTheme.nativeColorRole("neutral_surface_medium")), "Cards use the panel role");
        require("accent".equals(CommunityTheme.nativeColorRole("primary_content")), "Actions use the accent role");
        require("accent".equals(CommunityTheme.nativeColorRole("secondary_content_night")), "Secondary actions use the preset accent");
        require("on_accent".equals(CommunityTheme.nativeColorRole("bottomBar_color_badge_text")), "Tab badges use contrasting preset text");
        require("panel".equals(CommunityTheme.nativeColorRole("reader_color_surface_night")), "Reader menus use the preset panel");
        require("soft".equals(CommunityTheme.nativeColorRole("reader_color_bubble_surface")), "Reader bubbles use the preset highlight");
        require(CommunityTheme.nativeColorRole("negative_surface_night") == null, "Error colors remain distinct");
        require(CommunityTheme.nativeColorRole("nonadap_neutral_content") == null, "Fixed light widgets stay stock");
        require(CommunityTheme.nativeColorRole("neutral_content_on_inverse") == null, "Inverse text stays paired with stock");
        require(CommunityTheme.nativeColorRole("reader_color_text") == null, "The reader uses its own palette");
        require(CommunityTheme.nativeColorRole("aep_navigation_rail_surface") == null, "The rail surface stays stock");

        for (CommunityTheme theme : CommunityTheme.values()) {
            require(CommunityTheme.fromId(theme.id) == theme, "Recover persisted ID for " + theme.label);
            require(luminance(theme.palette(false).background) > luminance(theme.palette(true).background),
                    theme.label + " must have a lighter day page");
            require(luminance(theme.palette(false).navigationSurface) > luminance(theme.palette(true).navigationSurface),
                    theme.label + " must have a lighter day navigation bar");
            contrast(theme, "fixed white controls on the app backdrop", 0xffffffff, theme.palette(true).background, 7);
            for (boolean night : new boolean[] {false, true}) {
                CommunityTheme.Palette palette = theme.palette(night);
                if (night) require(palette.navigationSurface == palette.background,
                        theme.label + " bottom bar must also match the dark shell");
                contrast(theme, "body text on page", palette.text, palette.background, 7);
                contrast(theme, "muted text on page", palette.muted, palette.background, 4.5);
                contrast(theme, "inactive label on the navigation bar", palette.muted, palette.navigationSurface, 4.5);
                contrast(theme, "active label on the navigation bar", palette.accent, palette.navigationSurface, 4.5);
                contrast(theme, "active icon on the indicator", palette.accent, palette.indicator, 4.5);
            }
        }
        System.out.println("PASS: theme and icon pack recovery, native color roles and palette contrast");
    }

    private static void contrast(CommunityTheme theme, String role, int foreground, int background, double minimum) {
        String label = theme.label + ": " + role;
        require((foreground >>> 24) == 255 && (background >>> 24) == 255, label + " must use opaque colors");
        double a = luminance(foreground), b = luminance(background);
        double ratio = (Math.max(a, b) + 0.05) / (Math.min(a, b) + 0.05);
        require(ratio >= minimum, label + " contrast must be at least " + minimum + ":1, got " + ratio + ":1");
    }

    private static double luminance(int color) {
        return 0.2126 * linear(color >>> 16) + 0.7152 * linear(color >>> 8) + 0.0722 * linear(color);
    }

    private static double linear(int channel) {
        double sRgb = (channel & 0xff) / 255.0;
        return sRgb <= 0.04045 ? sRgb / 12.92 : Math.pow((sRgb + 0.055) / 1.055, 2.4);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
