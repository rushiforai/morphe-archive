package app.southstar21.extension.instagram.look;

import app.southstar21.extension.shared.settings.Icons;
import app.southstar21.extension.instagram.settings.PatchSettings;
import app.southstar21.extension.instagram.settings.SettingsGroup;

/**
 * Look: one color for all of Instagram. Holds the patch's settings, its groups (shared by the menu
 * and the studio), the studio that is its page, and whether the patch was applied.
 */
public final class LookPatch {
    private LookPatch() {
    }

    /** The menu's groups, which are also the studio's (search finds them in either). */
    private static final SettingsGroup[] GROUPS = {
            new SettingsGroup("Color", LookSettings.STYLE, LookSettings.RINGS, LookSettings.BUBBLES,
                    LookSettings.BADGES, LookSettings.HEART, LookSettings.ICONS),
            new SettingsGroup("Background", LookSettings.DARK, LookSettings.LIGHT, LookSettings.TINT),
            new SettingsGroup("Shapes", LookSettings.CORNERS, LookSettings.BUTTONS, LookSettings.AVATARS,
                    LookSettings.POST_CORNERS, LookSettings.POST_CARDS),
            new SettingsGroup("Type", LookSettings.FONT, LookSettings.TEXT_SIZE),
            new SettingsGroup("Layout", LookSettings.DENSITY, LookSettings.LARGE_STORIES,
                    LookSettings.THICK_STORY_BAR, LookSettings.HEADER, LookSettings.HEADER_CUSTOM),
            new SettingsGroup("Glow", LookSettings.GLOW, LookSettings.GLOW_REELS, LookSettings.GLOW_CHATS,
                    LookSettings.GLOW_STRENGTH, LookSettings.GLOW_SPREAD)};

    public static final PatchSettings SETTINGS = new PatchSettings("look",
            "Look",
            "One accent color across Instagram, with backgrounds, shapes, type and layout to match, in one tap.",
            LookPatch::isIncluded,
            // Off until the user picks a look.
            false,
            GROUPS)
            // The studio is the patch's page.
            .studio("Look", LookStudio::open, GROUPS)
            .opensStudio()
            .icon(Icons.Glyph.PALETTE, 0xFF8B5CF6)
            .about("Gives Instagram one accent color, a style's or your own, across its buttons, links, icons, "
                            + "story rings, badges, the like heart and your chat bubbles. Pick a whole look in a "
                            + "tap, or set it yourself: dark mode pure black or tinted, light mode white, "
                            + "paper or tinted, rounder or squarer corners and buttons, rounded profile pictures, "
                            + "one font for the whole app, text size, tighter or roomier spacing, larger stories, "
                            + "a thicker story bar and a greeting or your own text at the top of Home. Posts can "
                            + "have rounded corners, sit on cards and glow in the colors of their own picture, also "
                            + "on Reels and in chats. Look needs Android 11 or newer.",
                    "The colors and sizes are written into a table once and Instagram reads that table from "
                            + "then on, which is also why a change takes a restart. The font and text size are "
                            + "applied once as the app starts. Rounded posts, cards and the glow are applied "
                            + "once per post as it appears, and the glow pauses on Battery Saver.");

    /** The patch makes this return true, so the menu only shows patches that were applied. */
    public static boolean isIncluded() {
        return false;
    }
}
