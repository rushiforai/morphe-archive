package app.southstar21.extension.instagram.look;

import java.util.Arrays;
import java.util.HashSet;

/**
 * Decides what a color resource is for, from its name and its value. Explicit names come first; the
 * value rules only ever widen the accent family. Anything unknown is left alone.
 */
final class PaletteRoles {
    private PaletteRoles() {
    }

    static final int NONE = 0;
    /** Instagram's blue family (base: igds_prism_blue_05). */
    static final int ACCENT_BLUE = 1;
    /** Instagram's indigo family (base: igds_prism_indigo_1000). */
    static final int ACCENT_INDIGO = 2;
    static final int LINK = 3;
    /** The direct thread gradient of your own bubbles. */
    static final int BUBBLE = 4;
    static final int ICON = 6;
    /** A background or separator, in both modes. */
    static final int SURFACE = 7;
    /** Secondary text and icons: only ever darkened or lightened a little, to stay readable on a tinted background. */
    static final int SECOND_TEXT = 8;

    /** Roles of the look_* colors the patch adds; see {@link #look}. */
    static final int LOOK_RING = 20;
    static final int LOOK_SURFACE = 21;
    static final int LOOK_ICON = 22;
    static final int LOOK_HEART = 23;
    static final int LOOK_BADGE = 24;
    /** Text or icon on a colored button. Known so it is never taken for something else; Look leaves it. */
    static final int LOOK_ON_COLOR = 25;

    static final int DAY = 1;
    static final int NIGHT = 2;

    private static final HashSet<String> BLUE = set("badge_color", "default_cta_dominant_color",
            "igds_pill_active_text", "survey_options_color", "igds_selected_text_background");
    private static final HashSet<String> INDIGO = set("ai_command_from_others_end_color");
    private static final HashSet<String> LINKS = set("igds_link", "igds_prism_bright_text_link_light",
            "igds_prism_bright_text_link_dark");
    private static final HashSet<String> ICONS = set("igds_primary_icon");

    /**
     * Named backgrounds that only backgrounds use. The shared colors (camera_settings_background,
     * the igds_prism_gray_* steps) are not here: the backgrounds are reached through the look_*
     * theme colors, see {@link #look}.
     */
    private static final HashSet<String> SURFACES = set("igds_elevated_background",
            "igds_elevated_highlight_background", "igds_elevated_separator", "igds_secondary_background",
            "igds_separator", "igds_stroke");
    /**
     * Never changed in any mode. cardview_light_background is Instagram's one white, also text and
     * icons over photos; camera_settings_control_selected is dark mode's primary text.
     */
    private static final HashSet<String> KEEP = set("cardview_light_background", "camera_settings_control_selected");

    private static final HashSet<String> DARK_SECOND = set("igds_prism_gray_04", "igds_secondary_text",
            "igds_secondary_icon");
    private static final HashSet<String> LIGHT_SECOND = set("igds_prism_gray_06", "igds_secondary_text",
            "igds_secondary_icon");

    /** Other services' blues, media tools and Meta's own palettes: never recolored by a value rule. */
    private static final String[] NOT_OURS = {"fbui_", "fds_", "cds_", "horizon", "hatch_", "internal_",
            "igds_internal_", "igds_facebook", "igds_messenger", "igds_SMS", "igds_creation", "igds_gradient",
            "igds_sticker", "igds_search_meta", "igds_whatsapp", "igds_line", "igds_kakao", "igds_snapchat",
            "meta_ai", "ig_meta", "miru_", "sc_", "xav_", "netego", "ama_", "avatar_", "camera_", "basel_", "mk_",
            "persona_", "share_", "voting_", "iab_", "debug", "maplibre", "rp_", "ig_search", "baseline_", "gm3_",
            "material", "mtrl", "design_", "fan_club", "notification_channel", "question_response", "memu",
            "abc_", "accent_material", "default_", "qrcode_", "tool_", "clips_", "reel", "story", "ring_gradient", "ai_command",
            "igds_prism_purple", "igds_prism_lavender", "igds_prism_green", "igds_prism_red", "igds_prism_pink",
            "igds_prism_orange", "igds_prism_yellow"};

    /** Words a bare-valued blue must carry to be taken as an accent by hue alone. */
    private static final String[] HINTS = {"link", "dialog_button", "button_text", "confirm_background",
            "primary_button"};

    /**
     * What a look_* color is: its role, the ring stop (0 palest to RING_STOPS - 1 deepest) or the
     * surface (see SURFACE_NAMES), and its mode.
     */
    static final class LookName {
        final int role;
        final int index;
        final boolean dark;

        LookName(int role, int index, boolean dark) {
            this.role = role;
            this.index = index;
            this.dark = dark;
        }
    }

    /** The story ring's stops in the order of Instagram's gradient, palest first. */
    private static final String[] RING_NAMES = {"ring_yellow", "ring_orange", "ring_red", "ring_pink",
            "ring_lavender", "ring_purple"};
    static final int RING_STOPS = RING_NAMES.length;
    /** The {@link LookName#index} of the primary background among the surfaces. */
    static final int SURFACE_BG = 0;
    /** Index 0, the primary background, is {@link #SURFACE_BG}. */
    private static final String[] SURFACE_NAMES = {"bg", "bg2", "bg3", "elev", "elevhl", "elevsep", "sep", "stroke"};
    /** glyph is the post button icon color. */
    private static final String[] ICON_NAMES = {"icon", "glyph"};
    private static final String[] BADGE_NAMES = {"badge_new", "badge_list", "badge_dots"};
    private static final String[] ON_COLOR_NAMES = {"oncolor", "oncolorp", "oncolorx", "oniconcolor",
            "oniconcolorp", "oniconcolorx", "onbtn"};

    /**
     * Reads a name the patch gave a color: look_&lt;short&gt;_&lt;l|d&gt; with an optional number
     * after the mode (a second original value). Null for anything else, unknown short names included.
     */
    static LookName look(String n) {
        if (!n.startsWith("look_")) return null;
        int end = n.length();
        while (end > 5 && Character.isDigit(n.charAt(end - 1))) end--;
        if (end < 8 || n.charAt(end - 2) != '_') return null;
        char m = n.charAt(end - 1);
        if (m != 'l' && m != 'd') return null;
        String s = n.substring(5, end - 2);
        boolean dark = m == 'd';
        for (int i = 0; i < RING_NAMES.length; i++) if (RING_NAMES[i].equals(s)) return new LookName(LOOK_RING, i, dark);
        for (int i = 0; i < SURFACE_NAMES.length; i++) {
            if (SURFACE_NAMES[i].equals(s)) return new LookName(LOOK_SURFACE, i, dark);
        }
        if (in(BADGE_NAMES, s)) return new LookName(LOOK_BADGE, 0, dark);
        if (in(ON_COLOR_NAMES, s)) return new LookName(LOOK_ON_COLOR, 0, dark);
        if (in(ICON_NAMES, s)) return new LookName(LOOK_ICON, 0, dark);
        if (s.equals("heart")) return new LookName(LOOK_HEART, 0, dark);
        return null;
    }

    private static boolean in(String[] list, String s) {
        for (String x : list) if (x.equals(s)) return true;
        return false;
    }

    private static HashSet<String> set(String... names) {
        return new HashSet<>(Arrays.asList(names));
    }

    /** The role a name has by itself; {@link #NONE} when only its value can say. */
    static int byName(String n) {
        if (BLUE.contains(n)) return ACCENT_BLUE;
        if (INDIGO.contains(n)) return ACCENT_INDIGO;
        if (LINKS.contains(n)) return LINK;
        if (ICONS.contains(n)) return ICON;
        if (SURFACES.contains(n)) return SURFACE;
        if (DARK_SECOND.contains(n) || LIGHT_SECOND.contains(n)) return SECOND_TEXT;
        if (n.startsWith("ring_gradient_colour") && n.length() == 21) return BUBBLE;
        if (n.startsWith("igds_prism_indigo_") && digits(n, 18)) return ACCENT_INDIGO;
        if (n.startsWith("igds_prism_blue_") && digits(n, 16)) return ACCENT_BLUE;
        if (n.startsWith("bds_blue_") && n.length() > 9 && n.charAt(9) >= '0' && n.charAt(9) <= '9'
                && (digits(n, 9) || n.endsWith("_transparent"))) return ACCENT_BLUE;
        if (n.startsWith("blue_5_") && n.endsWith("_transparent")) return ACCENT_BLUE;
        return NONE;
    }

    /** Modes ({@link #DAY}, {@link #NIGHT}) in which a secondary text name is secondary text. */
    static int secondTextModes(String n) {
        return (LIGHT_SECOND.contains(n) ? DAY : 0) | (DARK_SECOND.contains(n) ? NIGHT : 0);
    }

    /** Colors Look never changes, whatever their value or mode. */
    static boolean keep(String n) {
        return KEEP.contains(n);
    }

    /** Names whose value must be Instagram's own blue in a mode before they count as accent. */
    static boolean needsBlueValue(String n) {
        return BLUE.contains(n) || INDIGO.contains(n);
    }

    static boolean notOurs(String n) {
        for (String p : NOT_OURS) if (n.startsWith(p)) return true;
        return false;
    }

    /** True when a bare name has a word that makes its blue value an accent. */
    static boolean hinted(String n) {
        for (String h : HINTS) if (n.contains(h)) return true;
        return false;
    }

    /** All characters from {@code from} on are digits. */
    private static boolean digits(String s, int from) {
        if (s.length() <= from) return false;
        for (int i = from; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }
}
