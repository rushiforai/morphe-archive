package app.template.extension.hevalcontrols.ui;

/**
 * Which settings show an Off / On drawing in their info dialog (issue #275): only options that change how
 * the app looks, where a picture says more than the text. Free of Android types ({@code PreviewSceneTest}).
 * {@link Preview} draws the scenes.
 */
enum PreviewScene {
    /** The bottom bar becomes a floating see-through bar. */
    GLASS_BAR,
    /** The floating bar blurs the page behind it. */
    FROSTED_BAR,
    /** Scores in a match list are hidden. */
    HIDDEN_SCORES,
    /** Match rows get lower, so more fit. */
    COMPACT_ROWS,
    /** The dark theme's grey becomes black. */
    BLACK_THEME,
    /** Team logos go away. */
    NO_LOGOS,
    /** Odds below the matches go away. */
    NO_ODDS,
    /** The page shows through the keyboard. */
    KEYBOARD_GLASS,
    /** The keyboard can be made taller. */
    KEYBOARD_BIGGER,
    /** The space bar loses its language name. */
    KEYBOARD_PLAIN_SPACE,
    /** A button leaves the keyboard's toolbar. */
    KEYBOARD_FEWER_BUTTONS;

    /** Whether the drawing shows a keyboard instead of a match list. */
    boolean isKeyboard() {
        return compareTo(KEYBOARD_GLASS) >= 0;
    }

    /** The scene of a feature, or null. Goes by the id's part after the app, so every app's option shares one drawing. */
    static PreviewScene of(String featureId) {
        if (featureId == null) return null;
        switch (featureId.substring(featureId.indexOf('.') + 1)) {
            case "glass_navigation_bar":
            case "floating_navigation_bar":
                return GLASS_BAR;
            case "glass_navigation_bar_blur":
                return FROSTED_BAR;
            case "spoiler_free":
            case "spoiler_lists":
            case "spoiler_matches":
                return HIDDEN_SCORES;
            case "compact_match_lists":
                return COMPACT_ROWS;
            case "amoled_black":
                return BLACK_THEME;
            case "hide_team_logos":
                return NO_LOGOS;
            case "hide_betting":
            case "hide_betting_content":
                return NO_ODDS;
            case "frosted_glass":
                return KEYBOARD_GLASS;
            case "bigger_size_range":
                return KEYBOARD_BIGGER;
            case "hide_space_label":
                return KEYBOARD_PLAIN_SPACE;
            case "hide_galaxy_ai":
            case "hide_samsung_pass":
            case "hide_translate":
                return KEYBOARD_FEWER_BUTTONS;
            default:
                return null;
        }
    }
}
