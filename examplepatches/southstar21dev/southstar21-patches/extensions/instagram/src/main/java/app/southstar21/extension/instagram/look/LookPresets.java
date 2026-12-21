package app.southstar21.extension.instagram.look;

import java.util.LinkedHashMap;
import java.util.Map;

import app.southstar21.extension.instagram.settings.Setting;

/** Whole looks the studio applies in one tap: a value for every Look setting, built from Instagram's own. */
public final class LookPresets {
    private LookPresets() {
    }

    static final int GLASS_KEEP = -1;

    /** One look: a value for every Look setting, a header text, and whether Liquid Glass is on. */
    static final class Preset {
        final String name;
        /** One line for the card's description. */
        final String note;
        final Map<Setting, Integer> values = new LinkedHashMap<>();
        final String headerText;
        /** GLASS_KEEP leaves Liquid Glass alone; 1 turns the light glass on. */
        final int glass;

        Preset(String name, String note, String headerText, int glass) {
            this.name = name;
            this.note = note;
            this.headerText = headerText;
            this.glass = glass;
            // Start from Instagram's own look; each look then changes what makes it itself.
            values.put(LookSettings.STYLE, LookSettings.STYLE_INSTAGRAM);
            values.put(LookSettings.DARK, LookSettings.SURFACE_INSTAGRAM);
            values.put(LookSettings.LIGHT, LookSettings.LIGHT_WHITE);
            values.put(LookSettings.TINT, LookSettings.TINT.getDefault());
            values.put(LookSettings.RINGS, 1);
            values.put(LookSettings.BUBBLES, 1);
            values.put(LookSettings.BADGES, 1);
            values.put(LookSettings.HEART, 0);
            values.put(LookSettings.ICONS, 0);
            values.put(LookSettings.CORNERS, LookSettings.CORNERS_INSTAGRAM);
            values.put(LookSettings.BUTTONS, LookSettings.BUTTONS_INSTAGRAM);
            values.put(LookSettings.AVATARS, LookSettings.AVATARS_CIRCLE);
            values.put(LookSettings.FONT, LookSettings.FONT_INSTAGRAM);
            values.put(LookSettings.TEXT_SIZE, 100);
            values.put(LookSettings.DENSITY, LookSettings.DENSITY_INSTAGRAM);
            values.put(LookSettings.LARGE_STORIES, 0);
            values.put(LookSettings.THICK_STORY_BAR, 0);
            values.put(LookSettings.HEADER, LookSettings.HEADER_LOGO);
            values.put(LookSettings.POST_CORNERS, 0);
            values.put(LookSettings.POST_CARDS, 0);
            values.put(LookSettings.GLOW, LookSettings.GLOW_OFF);
            values.put(LookSettings.GLOW_REELS, 0);
            values.put(LookSettings.GLOW_CHATS, 0);
            values.put(LookSettings.GLOW_STRENGTH, LookSettings.GLOW_STRENGTH.getDefault());
            values.put(LookSettings.GLOW_SPREAD, LookSettings.GLOW_SPREAD.getDefault());
        }

        Preset set(Setting s, int value) {
            values.put(s, value);
            return this;
        }
    }

    /** The looks, in the order the studio shows them. Worked out from the design of each. */
    static final Preset[] ALL = {
            new Preset("Instagram", "As it ships", "", GLASS_KEEP),
            new Preset("Glass", "Dark and clear, with a soft glow. Turns Liquid Glass on", "", 1)
                    .set(LookSettings.STYLE, LookSettings.STYLE_GRAPE)
                    .set(LookSettings.DARK, LookSettings.SURFACE_BLACK)
                    .set(LookSettings.CORNERS, LookSettings.CORNERS_ROUND)
                    .set(LookSettings.BUTTONS, LookSettings.BUTTONS_PILL)
                    .set(LookSettings.FONT, LookSettings.FONT_INTER).set(LookSettings.POST_CORNERS, 18)
                    .set(LookSettings.GLOW, LookSettings.GLOW_PICTURE).set(LookSettings.GLOW_STRENGTH, 70),
            new Preset("Paper", "Warm and quiet, in a serif", "", GLASS_KEEP)
                    .set(LookSettings.STYLE, LookSettings.STYLE_SAND)
                    .set(LookSettings.DARK, LookSettings.SURFACE_BLACK)
                    .set(LookSettings.LIGHT, LookSettings.LIGHT_PAPER)
                    .set(LookSettings.CORNERS, LookSettings.CORNERS_SOFT)
                    .set(LookSettings.FONT, LookSettings.FONT_NEWSREADER)
                    .set(LookSettings.HEADER, LookSettings.HEADER_GREETING)
                    .set(LookSettings.POST_CORNERS, 22).set(LookSettings.POST_CARDS, 1),
            new Preset("Soft", "Rosy and round, with a soft glow. Turns Liquid Glass on", "", 1)
                    .set(LookSettings.STYLE, LookSettings.STYLE_ROSE)
                    .set(LookSettings.DARK, LookSettings.SURFACE_TINTED)
                    .set(LookSettings.LIGHT, LookSettings.LIGHT_TINTED).set(LookSettings.TINT, 9)
                    .set(LookSettings.CORNERS, LookSettings.CORNERS_ROUND)
                    .set(LookSettings.BUTTONS, LookSettings.BUTTONS_PILL)
                    .set(LookSettings.AVATARS, LookSettings.AVATARS_ROUNDED)
                    .set(LookSettings.FONT, LookSettings.FONT_NUNITO)
                    .set(LookSettings.DENSITY, LookSettings.DENSITY_ROOMY)
                    .set(LookSettings.POST_CORNERS, 28).set(LookSettings.POST_CARDS, 1)
                    .set(LookSettings.GLOW, LookSettings.GLOW_PICTURE).set(LookSettings.GLOW_STRENGTH, 57)
                    .set(LookSettings.GLOW_SPREAD, 75),
            new Preset("Minimal", "Mono and square, in Inter", "", GLASS_KEEP)
                    .set(LookSettings.STYLE, LookSettings.STYLE_MONO).set(LookSettings.DARK, LookSettings.SURFACE_BLACK)
                    .set(LookSettings.CORNERS, LookSettings.CORNERS_SQUARE)
                    .set(LookSettings.BUTTONS, LookSettings.BUTTONS_SQUARE)
                    .set(LookSettings.FONT, LookSettings.FONT_INTER)
                    .set(LookSettings.DENSITY, LookSettings.DENSITY_COMPACT),
            new Preset("Neon", "Bright glow that follows the video. Turns Liquid Glass on", "", 1)
                    .set(LookSettings.STYLE, LookSettings.STYLE_OCEAN)
                    .set(LookSettings.DARK, LookSettings.SURFACE_BLACK)
                    .set(LookSettings.HEART, 1).set(LookSettings.ICONS, 1)
                    .set(LookSettings.CORNERS, LookSettings.CORNERS_ROUND)
                    .set(LookSettings.BUTTONS, LookSettings.BUTTONS_PILL)
                    .set(LookSettings.FONT, LookSettings.FONT_SPACE_GROTESK).set(LookSettings.POST_CORNERS, 14)
                    .set(LookSettings.GLOW, LookSettings.GLOW_VIDEO).set(LookSettings.GLOW_REELS, 1)
                    .set(LookSettings.GLOW_STRENGTH, 85).set(LookSettings.GLOW_SPREAD, 80),
            new Preset("Calm", "Green and light, on soft cards. Turns Liquid Glass on", "", 1)
                    .set(LookSettings.STYLE, LookSettings.STYLE_FOREST)
                    .set(LookSettings.DARK, LookSettings.SURFACE_TINTED)
                    .set(LookSettings.LIGHT, LookSettings.LIGHT_TINTED).set(LookSettings.TINT, 6)
                    .set(LookSettings.CORNERS, LookSettings.CORNERS_ROUND)
                    .set(LookSettings.BUTTONS, LookSettings.BUTTONS_PILL)
                    .set(LookSettings.FONT, LookSettings.FONT_DM_SANS)
                    .set(LookSettings.DENSITY, LookSettings.DENSITY_ROOMY)
                    .set(LookSettings.POST_CORNERS, 24).set(LookSettings.POST_CARDS, 1),
            new Preset("Bold", "Orange, large stories, thick story bar", "", GLASS_KEEP)
                    .set(LookSettings.STYLE, LookSettings.STYLE_EMBER)
                    .set(LookSettings.DARK, LookSettings.SURFACE_BLACK)
                    .set(LookSettings.HEART, 1).set(LookSettings.ICONS, 1)
                    .set(LookSettings.AVATARS, LookSettings.AVATARS_ROUNDED)
                    .set(LookSettings.FONT, LookSettings.FONT_SPACE_GROTESK).set(LookSettings.LARGE_STORIES, 1)
                    .set(LookSettings.THICK_STORY_BAR, 1)
                    .set(LookSettings.GLOW, LookSettings.GLOW_PICTURE).set(LookSettings.GLOW_STRENGTH, 50)
                    .set(LookSettings.GLOW_SPREAD, 60)};
}
