package app.southstar21.extension.shared.liquidglass;

/**
 * How Jelly mode feels, in one place: every number that makes a motion stronger or calmer, one
 * group per motion, for both apps. Times are in seconds, sizes in dp unless it says otherwise.
 * Nothing here swings back and forth: a piece goes past its place once, a little, and settles.
 */
public final class JellyFeel {
    /** The spring a part settles on: 1 goes straight to its place, lower goes past it first. */
    public static final float DAMPING = 0.62f;
    /** The same for what follows along, and lets go. */
    public static final float LETTING_GO = 0.72f;

    /** Glass coming out of other glass, and going back: the docked player. */
    public static final class Melting {
        /** How long pieces hold on to each other before they let go. */
        public static final float JOINED = 0.2f;
        public static final float STIFFNESS = 520f;
        public static final float DAMPING = 0.85f;
        /** How thin the neck between two pieces gets before it parts. */
        public static final float WAIST = 14f;
        /** The same for the wide neck between the tab bar and the song bar. */
        public static final float WIDE_WAIST = 26f;
        /** How softly two edges flow into each other. */
        public static final float FLOW = 16f;
        /** A piece's size when it sets off, over its size in its place. */
        public static final float STARTS_AT = 0.9f;

        private Melting() {
        }
    }

    /** The player's three buttons coming out of play as it opens, and going back as it closes. */
    public static final class Opening {
        public static final float JOINED = 0.135f;
        /** The necks at their thickest, about to part, and how softly they flow into the buttons. */
        public static final float NECK = 30f, WAIST = 13f, FLOW = 16f;
        /** How much of the page's way a closing player's buttons take to join. */
        public static final float CLOSING_OVER = 0.3f;
        /** The same when it closes by itself, without a finger: YouTube Music fades it out at once. */
        public static final float CLOSING_FAST_OVER = 0.12f;

        private Opening() {
        }
    }

    /** A press on the player's buttons, to be felt more than seen: they lean, and never join. */
    public static final class Hold {
        /** How long a quick tap holds at least. */
        public static final float LEAST = 0.08f;
        /** Tapped again within this it holds still for that long, rather than moving with each tap. */
        public static final float AGAIN = 0.35f, STILL = 0.3f;
        /** Straight there and back, without going past. */
        public static final float STIFFNESS = 900f, DAMPING = 1f;
        /** How far it follows a finger at most: along the row, and up or down. */
        public static final float FOLLOWS = 4f, UP_DOWN = 3f;

        private Hold() {
        }
    }

    /** Play pressed: both of its neighbours lean in. */
    public static final class Play {
        /** How large the pressed button gets, over its size. */
        public static final float SWELL = 1.045f;
        /** How far the neighbours come. */
        public static final float IN = 3.5f;
        /** How much wider a leaning button gets, over its size, and flatter: its edges reach out softly. */
        public static final float REACH = 0.06f, FLATTER = 0.02f;
        /** How much of play's way after a finger its neighbours go along. */
        public static final float ALONG = 0.3f;

        private Play() {
        }
    }

    /** Previous or next, pressed: only that one leans in to play. */
    public static final class Skip {
        public static final float SWELL = 1.045f;
        public static final float IN = 4f;

        private Skip() {
        }
    }

    /** A tab bar's drop on its way to another tab. */
    public static final class Tabs {
        /** How long a piece holds on to the old tab before it follows. */
        public static final float HOLD = 0.1f;
        /** How far a tapped drop swells, over its size. */
        public static final float SWELL = 1.2f;
        /** How much longer it gets with speed at most, over its size. */
        public static final float STRETCH = 0.11f;
        /** How fast its landing pushes the bar along, in a second, and how much it squashes it. */
        public static final float NUDGE = 30f, SQUASH = 0.6f;

        private Tabs() {
        }
    }

    /** The song bar under a sideways swipe or a pressed button. */
    public static final class Song {
        /** How far the end ahead of the finger reaches out, and the other is pulled in. */
        public static final float OUT = 2.75f, IN = 8.8f;
        /** How much flatter it gets at most. */
        public static final float FLATTER = 2.2f;
        /** How fast it thickens again once let go, over its height in a second. */
        public static final float KICK = 0.95f;
        /** How much larger than itself the glass around a pressed button gets, and its flow. */
        public static final float BULGE = 4.7f, FLOW = 10.7f;

        private Song() {
        }
    }

    // Instagram's own.

    /** The bar getting smaller while a page scrolls, and full size again: its height goes after its width. */
    public static final class Fold {
        public static final float WIDTH_STIFFNESS = 330f, HEIGHT_STIFFNESS = 260f;
        /** How long after the width the height sets off. */
        public static final float LATER = 0.05f;
        /** How fast the height first goes the other way getting smaller, and on getting larger, in a second. */
        public static final float SHRINK_KICK = 2.5f, GROW_KICK = 3f;

        private Fold() {
        }
    }

    /** The header's round buttons. */
    public static final class Header {
        /** A circle's size as it starts growing in, over its own. */
        public static final float STARTS_AT = 0.3f;
        public static final float SWELL = 1.107f;
        /** How far a finger pulls it, dp, and how much longer that makes it at most. */
        public static final float PULL = 4.4f, STRETCH = 0.088f;
        /** How fast it widens as it's let go, in a second. */
        public static final float KICK = 1.2f;

        private Header() {
        }
    }

    /** The share menu and the comments sliding in and out, and the menu's round buttons. */
    public static final class Sheet {
        /** How much lower the top edge is at the sides on the way up, how much rounder, and its dip, dp. */
        public static final float DOME = 18f, ROUNDER = 34f, DIP = 16f;
        /** How far the sheet stays behind Instagram's at most, dp, and how fast it catches up, seconds. */
        public static final float BEHIND = 64f, LANDING = 0.06f;
        /** How much further behind what's on it stays, dp. */
        public static final float LAG = 12f;
        /** How long its edge takes to be flat again once Instagram's sheet has stopped. */
        public static final float SETTLES = 0.42f;
        public static final float BUTTON = 1.087f;

        private Sheet() {
        }
    }

    /** The lens on the Reels seek bar. */
    public static final class Seek {
        /** How much longer it gets with speed at most, over its size. */
        public static final float STRETCH = 0.187f;
        /** The line joining it: how much wider than the lens, and its flow, dp. */
        public static final float LINE = 16.5f, FLOW = 8f;

        private Seek() {
        }
    }

    private JellyFeel() {
    }
}
