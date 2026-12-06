package app.southstar21.extension.instagram.mascot;

/** The mascot's fixed vocabulary: who it is, how it looks, what it wears and where it lives. */
public final class Mascot {
    private Mascot() {
    }

    /** The characters, in the order the studio shows them. Stored by ordinal. */
    public enum Character {
        MOCHI("Mochi", "A soft rice-cake blob. Squishes when you poke it and melts flat when it naps."),
        BITSY("Bitsy", "A pixel critter that moves in crisp little steps, like a pocket game pet."),
        BEAN("Bean", "A knitted bean with stubby arms. Cozy, a little lumpy, made to be held."),
        BOO("Boo", "A shy little ghost. Floats instead of hopping and fades away when you want it gone."),
        LOAF("Loaf", "A cat in loaf position. Mostly sits. Now and then it judges your Reels.");

        public final String title, blurb;

        Character(String title, String blurb) {
            this.title = title;
            this.blurb = blurb;
        }

        public static Character of(int index) {
            Character[] all = values();
            return all[Math.max(0, Math.min(all.length - 1, index))];
        }
    }

    /** Faces. Each character draws all of them. */
    public enum Expression {
        IDLE, HAPPY, LOVE, SURPRISED, WINK, ASLEEP,
        /** Head tilted, eyes up: waiting for something to load. */
        PONDER,
        /** Mouth wide open, eyes shut: a yawn. */
        YAWN
    }

    /** What it wears. Stored by ordinal. */
    public enum Wear {
        NOTHING("Nothing"), CROWN("Crown"), BEANIE("Beanie"), HEADPHONES("Headphones"), BOW("Bow"),
        GLASSES("Glasses"), PARTY_HAT("Party hat");

        public final String title;

        Wear(String title) {
            this.title = title;
        }

        public static Wear of(int index) {
            Wear[] all = values();
            return all[Math.max(0, Math.min(all.length - 1, index))];
        }
    }

    /** Where it lives. Stored by ordinal. */
    public enum Home {
        BAR("On the bar", "Sits on the glass, rides the drop"),
        BUBBLE("Floating bubble", "Park it anywhere"),
        EDGES("Along the edges", "Walks along the sides");

        public final String title, sub;

        Home(String title, String sub) {
            this.title = title;
            this.sub = sub;
        }

        public static Home of(int index) {
            Home[] all = values();
            return all[Math.max(0, Math.min(all.length - 1, index))];
        }
    }

    /**
     * Color choices: 0 keeps the character's own colors, the others turn its hue by
     * {@link #HUE_DEGREES}. Stored by index. The labels are neutral on purpose: a turn gives each
     * character a different color, so the studio names the color it shows (MascotStudio#colorName).
     */
    public static final String[] HUES = {"Own", "Shade 1", "Shade 2", "Shade 3", "Shade 4", "Shade 5", "Shade 6"};
    public static final float[] HUE_DEGREES = {0, -40, -15, 25, 90, 160, 220};

    /** Which screen is showing, as far as the mascot cares. */
    public enum Screen {
        FEED, REELS, OTHER
    }
}
