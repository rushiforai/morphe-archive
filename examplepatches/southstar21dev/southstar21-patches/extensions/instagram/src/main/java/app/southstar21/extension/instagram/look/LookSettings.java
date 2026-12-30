package app.southstar21.extension.instagram.look;

import app.southstar21.extension.instagram.compat.Yields;

import android.content.Context;
import android.os.Build;

import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.StringSetting;

/**
 * What Look paints Instagram with. Every change takes a restart: the colors are written into a
 * table once, and Android reads that table from then on.
 */
public final class LookSettings {
    private LookSettings() {
    }

    /** The styles, in the order the studio shows them. */
    public static final String[] STYLE_NAMES = {
            "Instagram", "Grape", "Rose", "Ember", "Forest", "Ocean", "Sand", "Mono", "Wallpaper", "Custom"};
    public static final int STYLE_INSTAGRAM = 0;
    public static final int STYLE_GRAPE = 1;
    public static final int STYLE_ROSE = 2;
    public static final int STYLE_EMBER = 3;
    public static final int STYLE_FOREST = 4;
    public static final int STYLE_OCEAN = 5;
    public static final int STYLE_SAND = 6;
    public static final int STYLE_MONO = 7;
    public static final int STYLE_WALLPAPER = 8;
    public static final int STYLE_CUSTOM = 9;
    /** Each style's accent; 0 for the wallpaper's, resolved when the settings are read. */
    public static final int[] STYLE_COLORS = {
            0xFF4A5DF9, 0xFF8B5CF6, 0xFFF0507F, 0xFFF26B2E, 0xFF2FA36B, 0xFF1E9BD7, 0xFFC9854F, 0xFFEDEDEF,
            0, ChoiceSetting.CUSTOM_COLOR};

    public static final ChoiceSetting STYLE = new ChoiceSetting("look_style", "Style",
            "The color Instagram's blue turns into.", true, STYLE_NAMES, STYLE_COLORS, 1, 0xFF8B5CF6);

    public static final int SURFACE_INSTAGRAM = 0;
    public static final int SURFACE_BLACK = 1;
    public static final int SURFACE_TINTED = 2;
    /**
     * Backgrounds are reached through the look_* colors the patch points Instagram's theme
     * background attributes at, never through Instagram's shared colors (also used for text).
     */
    public static final ChoiceSetting DARK = new ChoiceSetting("look_dark", "Dark mode",
            "The background in dark mode.", true, new String[]{"Instagram gray", "Pure black", "Tinted"}, null,
            SURFACE_BLACK);

    public static final int LIGHT_WHITE = 0;
    public static final int LIGHT_PAPER = 1;
    public static final int LIGHT_TINTED = 2;
    public static final ChoiceSetting LIGHT = new ChoiceSetting("look_light", "Light mode",
            "The background in light mode.", true, new String[]{"White", "Paper", "Tinted"}, null, LIGHT_WHITE);

    public static final IntSetting TINT = new IntSetting("look_tint", "Tint strength",
            "How much of your color the tinted backgrounds take.", true, 2, 20, "%", () -> 7);

    /*
     * Rings, badges, the heart and icons are reached through the patch's look_* theme colors. The
     * like heart and the red notification dots are one theme color in Instagram, so they share
     * a switch; Badges covers the new and list badges and carousel dots.
     */
    public static final BooleanSetting RINGS = new BooleanSetting("look_rings", "Story rings",
            "Shades of your color.", true, true);
    public static final BooleanSetting BUBBLES = new BooleanSetting("look_bubbles", "Your chat bubbles",
            "The messages you send.", true, true);
    public static final BooleanSetting BADGES = new BooleanSetting("look_badges", "Badges",
            "New and list badges, carousel dots.", true, true);
    public static final BooleanSetting HEART = new BooleanSetting("look_heart", "Like heart and red dots",
            "Off keeps Instagram's red.", true, false);
    public static final BooleanSetting ICONS = new BooleanSetting("look_icons", "Icons",
            "Tab bar, top bars and post buttons.", true, false);

    public static final int CORNERS_INSTAGRAM = 0;
    public static final int CORNERS_SOFT = 1;
    public static final int CORNERS_ROUND = 2;
    public static final int CORNERS_SQUARE = 3;
    public static final ChoiceSetting CORNERS = new ChoiceSetting("look_corners", "Corners",
            "Buttons, chips, cards and sheets.", true, new String[]{"Instagram", "Soft", "Round", "Square"}, null,
            CORNERS_INSTAGRAM);

    public static final int BUTTONS_INSTAGRAM = 0;
    public static final int BUTTONS_ROUNDER = 1;
    public static final int BUTTONS_PILL = 2;
    public static final int BUTTONS_SQUARE = 3;
    /** Text buttons only (Follow, Message, Edit profile...); Corners keeps covering the rest. */
    public static final ChoiceSetting BUTTONS = new ChoiceSetting("look_buttons", "Buttons",
            "Follow, Message and other text buttons.", true, new String[]{"Instagram", "Rounder", "Pill", "Square"},
            null, BUTTONS_INSTAGRAM);

    public static final int AVATARS_CIRCLE = 0;
    public static final int AVATARS_ROUNDED = 1;
    public static final ChoiceSetting AVATARS = new ChoiceSetting("look_avatars", "Profile pictures",
            "Some newer screens keep round pictures.", true, new String[]{"Circle", "Rounded square"}, null,
            AVATARS_CIRCLE);

    /* Type: applied once at startup, so a change takes a restart. Not part of the table. */
    public static final String[] FONT_NAMES = {
            "Instagram", "Your phone's", "Inter", "DM Sans", "Nunito", "Space Grotesk", "Newsreader", "From a file"};
    public static final int FONT_INSTAGRAM = 0;
    public static final int FONT_PHONE = 1;
    public static final int FONT_INTER = 2;
    public static final int FONT_DM_SANS = 3;
    public static final int FONT_NUNITO = 4;
    public static final int FONT_SPACE_GROTESK = 5;
    public static final int FONT_NEWSREADER = 6;
    public static final int FONT_FILE = 7;
    public static final ChoiceSetting FONT = new ChoiceSetting("look_font", "Font", "One font for all of Instagram.",
            true, FONT_NAMES, null, FONT_INSTAGRAM)
            .help("Replaces the font in every part of Instagram. Your phone's follows the system font. From a "
                    + "file takes a .ttf or .otf you pick. Text that Instagram draws as a picture stays as it is.");
    public static final IntSetting TEXT_SIZE = new IntSetting("look_text_size", "Text size",
            "Instagram's is 100%.", true, 85, 130, "%", () -> 100)
            .help("Scales the text across Instagram once, as it starts.");

    /*
     * Layout: the thicker story bar goes into the table with the colors; Spacing and Large stories
     * are live hooks, read once per launch.
     */
    public static final int DENSITY_COMPACT = 0;
    public static final int DENSITY_INSTAGRAM = 1;
    public static final int DENSITY_ROOMY = 2;
    public static final ChoiceSetting DENSITY = new ChoiceSetting("look_density", "Spacing",
            "The room between posts and around them.", true, new String[]{"Compact", "Instagram", "Roomy"}, null,
            DENSITY_INSTAGRAM);
    public static final BooleanSetting LARGE_STORIES = new BooleanSetting("look_large_stories", "Large stories",
            "Bigger profile pictures in the stories row.", true, false);
    public static final BooleanSetting THICK_STORY_BAR = new BooleanSetting("look_thick_story_bar",
            "Thicker story bar", "The progress bar at the top of a story, twice as tall.", true, false);

    public static final int HEADER_LOGO = 0;
    public static final int HEADER_GREETING = 1;
    public static final int HEADER_TEXT = 2;
    public static final ChoiceSetting HEADER = new ChoiceSetting("look_header", "Home header",
            "What the top of Home says.", true, new String[]{"Instagram", "Greeting", "Your text"}, null, HEADER_LOGO)
            .help("Instagram keeps its name there. Greeting says hello to you. Your text shows what you type, "
                    + "up to 24 characters.");
    public static final StringSetting HEADER_CUSTOM = new StringSetting("look_header_text", "Header text", null,
            "Your text", 24);

    /*
     * Live effects: not part of the table, so not in Values or its key. Each is applied once when
     * Instagram creates or binds a view, never per frame.
     */
    public static final IntSetting POST_CORNERS = new IntSetting("look_post_corners", "Post corners",
            "Rounds the corners of posts in the feed, and a little of the Search and profile grid "
                    + "tiles. 0 keeps Instagram's square ones.", true, 0, 28, "dp", () -> 0);
    public static final BooleanSetting POST_CARDS = new BooleanSetting("look_post_cards", "Posts as cards",
            "A soft card around each post.", true, false);

    public static final int GLOW_OFF = 0;
    public static final int GLOW_PICTURE = 1;
    /** From the picture, and a playing video's glow follows it, updated once a second. */
    public static final int GLOW_VIDEO = 2;
    public static final ChoiceSetting GLOW = new ChoiceSetting("look_glow", "Glow",
            "A soft light behind each post in its own colors.", true,
            new String[]{"Off", "From the picture", "Follows the video"}, null, GLOW_OFF);
    public static final BooleanSetting GLOW_REELS = new BooleanSetting("look_glow_reels", "On Reels",
            "Fills the bars around a reel that doesn't fill the screen.", true, false);
    public static final BooleanSetting GLOW_CHATS = new BooleanSetting("look_glow_chats", "In chats",
            "Photos and videos in a chat.", true, false);
    public static final IntSetting GLOW_STRENGTH = new IntSetting("look_glow_strength", "Glow strength",
            null, true, 10, 100, "%", () -> 55);
    public static final IntSetting GLOW_SPREAD = new IntSetting("look_glow_spread", "Glow spread",
            null, true, 20, 100, "%", () -> 70);

    /** Everything Look reads, fixed at one moment, so one table matches one set of values. */
    public static final class Values {
        public final int style;
        /** The accent, opaque: the style's color, the custom one or the wallpaper's. */
        public final int accent;
        public final int dark;
        public final int light;
        /** 2 to 20, percent of the accent in tinted backgrounds. */
        public final int tint;
        public final boolean rings, bubbles, badges, heart, icons;
        public final int corners;
        /** 50 to 200, percent of Instagram's story ring width. */
        public final int ringWidth;
        public final int buttons;
        public final int density;
        public final boolean largeStories, thickStoryBar;

        public Values(int style, int accent, int dark, int light, int tint, boolean rings, boolean bubbles,
                      boolean badges, boolean heart, boolean icons, int corners, int ringWidth, int buttons,
                      int density, boolean largeStories, boolean thickStoryBar) {
            this.style = style;
            this.accent = accent | 0xFF000000;
            this.dark = dark;
            this.light = light;
            this.tint = tint;
            this.rings = rings;
            this.bubbles = bubbles;
            this.badges = badges;
            this.heart = heart;
            this.icons = icons;
            this.corners = corners;
            this.ringWidth = ringWidth;
            this.buttons = buttons;
            this.density = density;
            this.largeStories = largeStories;
            this.thickStoryBar = thickStoryBar;
        }

        /**
         * Changes whenever a value in the table does; names the cached table. Spacing and Large
         * stories are live hooks, so they are left out: changing only them needs no new table.
         */
        public String key() {
            return "v5-" + style + "-" + Integer.toHexString(accent) + "-" + dark + "-" + light + "-" + tint + "-"
                    + (rings ? 1 : 0) + (bubbles ? 1 : 0) + (badges ? 1 : 0) + (heart ? 1 : 0) + (icons ? 1 : 0) + "-"
                    + corners + "-" + ringWidth + "-" + buttons + "-" + (thickStoryBar ? 1 : 0);
        }

        /** Nothing for the table: Instagram's own colors and sizes (Spacing and Large stories are live hooks). */
        public boolean isStock() {
            return style == STYLE_INSTAGRAM && dark == SURFACE_INSTAGRAM && light == LIGHT_WHITE && !heart && !icons
                    && corners == CORNERS_INSTAGRAM && ringWidth == 100 && buttons == BUTTONS_INSTAGRAM
                    && !thickStoryBar;
        }
    }

    /**
     * The stored values now, less the parts HushGram or Piko paint themselves while theirs are on
     * (see {@link Yields}): those stay Instagram's.
     */
    public static Values read(Context context) {
        boolean colors = !Yields.yields(Yields.Part.COLORS);
        int style = colors ? STYLE.get() : STYLE_INSTAGRAM;
        int accent;
        if (style == STYLE_WALLPAPER) {
            accent = wallpaperAccent(context);
        } else {
            accent = STYLE.colorAt(style);
        }
        int dark = Yields.yields(Yields.Part.DARK) ? SURFACE_INSTAGRAM : DARK.get();
        int light = Yields.yields(Yields.Part.LIGHT) ? LIGHT_WHITE : LIGHT.get();
        // A tinted background is the style's color.
        if (!colors && dark == SURFACE_TINTED) dark = SURFACE_INSTAGRAM;
        if (!colors && light == LIGHT_TINTED) light = LIGHT_WHITE;
        // The tint strength only matters with a tinted background; leaving it out otherwise keeps
        // one table per look. The story ring width stays Instagram's.
        boolean tinted = dark == SURFACE_TINTED || light == LIGHT_TINTED;
        boolean rings = colors && RINGS.get() && !Yields.yields(Yields.Part.STORY_RINGS);
        return new Values(style, accent, dark, light, tinted ? TINT.get() : TINT.getDefault(), rings,
                colors && BUBBLES.get(), colors && BADGES.get(), colors && HEART.get(), icons(), CORNERS.get(), 100,
                BUTTONS.get(), DENSITY.get(), largeStories(),
                THICK_STORY_BAR.get() && !Yields.yields(Yields.Part.THICK_STORY_BAR));
    }

    /* What each live effect does this launch: its setting, unless HushGram or Piko paints the same. */

    /** Whether Look colors the tab bar and post buttons. */
    public static boolean icons() {
        return ICONS.get() && !Yields.yields(Yields.Part.COLORS);
    }

    public static int font() {
        return Yields.yields(Yields.Part.FONT) ? FONT_INSTAGRAM : FONT.get();
    }

    public static int header() {
        return Yields.yields(Yields.Part.HEADER) ? HEADER_LOGO : HEADER.get();
    }

    public static boolean largeStories() {
        return LARGE_STORIES.get() && !Yields.yields(Yields.Part.LARGE_STORIES);
    }

    public static int postCorners() {
        return Yields.yields(Yields.Part.POST_SHAPES) ? 0 : POST_CORNERS.get();
    }

    public static boolean postCards() {
        return POST_CARDS.get() && !Yields.yields(Yields.Part.POST_SHAPES);
    }

    /** The glow behind posts. */
    public static int postGlow() {
        return Yields.yields(Yields.Part.GLOW_POSTS) ? GLOW_OFF : GLOW.get();
    }

    /** Whether the bars around a reel glow. */
    public static boolean reelGlow() {
        return GLOW.get() != GLOW_OFF && GLOW_REELS.get() && !Yields.yields(Yields.Part.GLOW_REELS);
    }

    /** Android's wallpaper accent on Android 12 and newer, else Grape's. */
    public static int wallpaperAccent(Context context) {
        if (Build.VERSION.SDK_INT >= 31 && context != null) {
            try {
                return context.getResources().getColor(android.R.color.system_accent1_500, null);
            } catch (Throwable ignored) {
                // Falls through.
            }
        }
        return STYLE_COLORS[1];
    }
}
