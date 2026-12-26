package app.morphe.extension.syncforreddit.ui.fonts;

import android.content.res.AssetManager;
import android.graphics.Typeface;
import android.os.Build;

import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * Fonts as families rather than single files, and one family for the whole app.
 *
 * <p>Sync asks {@code t7.r0.d(int)} for every font it draws in, by number: 1 to 15 for its own
 * files. Its Roboto and Google Sans numbers are what every view starts at, and each says a weight
 * (1 light, 9 regular, 2 medium, 3 bold, 8 italic, and the Google Sans ones the same), so those
 * are drawn in the app font at that weight, which is how the defaults follow it. Roboto Slab,
 * Roboto Condensed, and Roboto Mono are deliberate looks and are left as they are.
 *
 * <p>A family picked for one part of one view is kept as {@code 1000 + family × 10 + weight}, its
 * weight carried from what that part had, so a title stays medium and a description regular. The
 * numbers from 100 to 109 are what an earlier build kept and are still drawn, and so are 200 to
 * 299, which a test build kept before there was room for more families. Every font this
 * hands out is noted, so {@link Everywhere} can tell Sync's and ours from the system's.
 *
 * <p>A font from the app's own files still falls back to the system's for any character it does
 * not have, so no script draws as boxes.
 */
public final class Fonts {
    private Fonts() {}

    /** The app font, kept in our own settings. */
    public static final String KEY = "sync_up_font";
    /** Whether text Sync does not draw in its own fonts follows the app font too. */
    public static final String EVERYWHERE = "sync_up_font_everywhere";

    /** Sync's own fonts as they are, which is the app font by default. */
    public static final String SYNC = "sync";

    /** Each family, in the order of their numbers: its key and how it is drawn. */
    static final String[] FAMILIES = {
            "system", "roboto", "google_sans", "inter", "geist", "figtree", "manrope",
            "plusjakartasans", "nunito", "lora", "atkinsonhyperlegiblenext", "spacegrotesk",
            "lexend", "shantellsans", "fredoka", "caveat", "pixelifysans", "playpensans",
            "patrickhand",
            "roboto_slab", "roboto_condensed", "roboto_mono",
            "googlesansflex",
    };
    static final int ROBOTO = 1;
    static final int GOOGLE_SANS = 2;
    static final int SLAB = 19;
    static final int CONDENSED = 20;
    static final int MONO = 21;

    /** The weights a family is drawn at, by index; the last is the regular weight in italic. */
    static final int[] WEIGHTS = {300, 400, 500, 600, 700, 400};
    static final int ITALIC = 5;

    /** What a family picked in a font list is offered as, before its weight is known. */
    static final int PICKED = 300;
    /** "App font" in a font list. */
    static final int APP_FONT = 299;
    /**
     * Where the families' kept numbers start: far past the list's own entries at {@link #PICKED},
     * so any number of families fits without the two meeting.
     */
    static final int FAMILY = 1000;

    /**
     * A kept number in today's terms. A test build kept families from 200, with Slab, Condensed,
     * and Mono at 8, 9, and 10, which ran into the list's own numbers at 300.
     */
    static int current(int kept) {
        // Only what that build could have kept: one of its eleven families at one of the six
        // weights. 299 is the list's own "App font" entry and must reach the caller as it is.
        if (kept < 200 || kept >= 300 || (kept - 200) % 10 >= WEIGHTS.length) return kept;
        int family = (kept - 200) / 10;
        if (family >= 8) family += SLAB - 8;
        return FAMILY + family * 10 + (kept - 200) % 10;
    }

    /** Every typeface handed out, by number and family, and which ones they are. */
    private static final Map<String, Typeface> made = new HashMap<>();
    private static final Map<Typeface, Boolean> ours = new WeakHashMap<>();
    /** Fonts whose letters reach past their own width, and so are clipped at a view's end. */
    private static final Map<Typeface, Boolean> overhanging = new WeakHashMap<>();
    /** Whether any such font has been handed out, so nothing is looked at until one is. */
    static volatile boolean anyOverhanging;

    /** The app font as last read, so the answer to every font asked for is quick. */
    private static volatile String appFont;

    /** @return The family the app is drawn in, or {@link #SYNC} for Sync's own fonts. */
    public static String appFont() {
        String known = appFont;
        if (known != null) return known;
        // Before Sync knows whose settings are in use there is nothing to read the font from,
        // so Sync's own is answered and nothing is kept.
        if (!SyncUpSettings.ready()) return SYNC;
        String read = SyncUpSettings.word(KEY, SYNC);
        held = app.morphe.extension.syncforreddit.settings.StyleLocks.locked(KEY) != null;
        appFont = read == null || read.isEmpty() ? SYNC : read;
        return appFont;
    }

    /** Whether a style holds the app font, as last read with it. */
    private static volatile boolean held;

    /**
     * @return The family a style holds the app font at, which every part is drawn in while it
     *         holds it, or -1 where no style does.
     */
    private static int heldFamily() {
        String app = appFont();
        return held ? indexOf(app) : -1;
    }

    /** Forgets the app font, after it has been changed. */
    static void forget() {
        appFont = null;
        held = false;
    }

    /** @return Whether the font was one Sync or this bundle handed out, not the system's. */
    static boolean isOurs(@Nullable Typeface typeface) {
        synchronized (ours) {
            return typeface != null && ours.containsKey(typeface);
        }
    }

    /**
     * Answers {@code t7.r0.d(int)} before Sync does.
     *
     * @return The font for a number, or null where Sync's own answer stands.
     */
    @Nullable
    public static Typeface typeface(int asked) {
        int number = current(asked);
        try {
            // While a style holds the app font, a family picked for one part is drawn in the
            // style's family instead, at that part's weight: the style is the whole look, and a
            // part's size, which is chosen with its family, still applies.
            int style = heldFamily();
            if (style >= 0) {
                if (number >= 100 && number <= 109) return family(style, (number % 2 == 0) ? 1 : 3);
                if (number >= FAMILY && number < FAMILY + FAMILIES.length * 10) {
                    int weight = (number - FAMILY) % 10;
                    return family(style, weight < WEIGHTS.length ? weight : 1);
                }
                if (number != APP_FONT && !(number >= PICKED && number < PICKED + FAMILIES.length)
                        && weightOf(number) < 0) {
                    // Sync's Slab, Condensed, and Mono, picked for a part.
                    return family(style, 1);
                }
            }
            // An earlier build's single fonts: a family, regular or semibold.
            if (number >= 100 && number <= 109) {
                return family(3 + (number - 100) / 2, (number % 2 == 0) ? 1 : 3);
            }
            // The font list's own entries, each drawn in itself as the list is shown: the app
            // font, and each family, at their regular weight.
            if (number == APP_FONT) {
                int family = indexOf(appFont());
                return family < 0 ? syncFile(9) : family(family, 1);
            }
            if (number >= PICKED && number < PICKED + FAMILIES.length) {
                return family(number - PICKED, 1);
            }
            if (number >= FAMILY && number < FAMILY + FAMILIES.length * 10) {
                int family = (number - FAMILY) / 10;
                int weight = (number - FAMILY) % 10;
                if (weight < WEIGHTS.length) return family(family, weight);
                return null;
            }
            int weight = weightOf(number);
            if (weight < 0) {
                // Slab, Condensed, and Mono are left to Sync.
                return null;
            }
            String app = appFont();
            if (SYNC.equals(app)) {
                // Sync's own font, noted so it is known as one of Sync's.
                return syncFile(number);
            }
            int family = indexOf(app);
            return family < 0 ? syncFile(number) : family(family, weight);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "fonts: could not answer for " + number + ": " + ex);
            return null;
        }
    }

    /** @return The weight index one of Sync's sans fonts says, or -1 for any other. */
    static int weightOf(int number) {
        switch (number) {
            case 1: return 0;
            case 9: case 11: return 1;
            case 2: case 12: return 2;
            case 3: case 13: return 4;
            case 8: case 14: return ITALIC;
            default: return -1;
        }
    }

    /** @return The weight index a kept font number stands for, whatever kind it is. */
    static int weightOfAny(int kept) {
        int number = current(kept);
        if (number >= FAMILY && number < FAMILY + FAMILIES.length * 10) {
            int weight = (number - FAMILY) % 10;
            return weight < WEIGHTS.length ? weight : 1;
        }
        if (number >= 100 && number <= 109) return number % 2 == 0 ? 1 : 3;
        int sans = weightOf(number);
        if (sans >= 0) return sans;
        switch (number) {
            case 5: return 0;
            case 7: return 4;
            default: return 1;
        }
    }

    static int indexOf(String family) {
        for (int at = 0; at < FAMILIES.length; at++) {
            if (FAMILIES[at].equals(family)) return at;
        }
        return -1;
    }

    /** One of Sync's own files, by its number. */
    @Nullable
    static Typeface syncFile(int number) {
        String file = SYNC_FILES.get(number);
        return file == null ? null : asset(file, -1, false);
    }

    private static final Map<Integer, String> SYNC_FILES = new HashMap<>();
    static {
        SYNC_FILES.put(1, "Roboto-Light.ttf");
        SYNC_FILES.put(2, "Roboto-Medium.ttf");
        SYNC_FILES.put(3, "Roboto-Bold.ttf");
        SYNC_FILES.put(4, "Roboto-Slab.ttf");
        SYNC_FILES.put(5, "RobotoSlab-Light.ttf");
        SYNC_FILES.put(6, "RobotoCondensed-Regular.ttf");
        SYNC_FILES.put(7, "RobotoCondensed-Bold.ttf");
        SYNC_FILES.put(8, "Roboto-Italic.ttf");
        SYNC_FILES.put(9, "Roboto-Regular.ttf");
        SYNC_FILES.put(11, "ProductSans-Regular.ttf");
        SYNC_FILES.put(12, "GoogleSans-Medium.ttf");
        SYNC_FILES.put(13, "GoogleSans-Bold.ttf");
        SYNC_FILES.put(14, "GoogleSans-Italic.ttf");
        SYNC_FILES.put(15, "Roboto-Mono.ttf");
    }

    /** A family at one of {@link #WEIGHTS}. */
    static Typeface family(int family, int weightIndex) {
        int weight = WEIGHTS[Math.max(0, Math.min(WEIGHTS.length - 1, weightIndex))];
        boolean italic = weightIndex == ITALIC;
        switch (FAMILIES[family]) {
            case "system":
                return system(weight, italic);
            case "roboto":
                return italic ? asset("Roboto-Italic.ttf", -1, false)
                        : asset(weight <= 300 ? "Roboto-Light.ttf" : weight == 400 ? "Roboto-Regular.ttf"
                        : weight <= 600 ? "Roboto-Medium.ttf" : "Roboto-Bold.ttf", -1, false);
            case "google_sans":
                return italic ? asset("GoogleSans-Italic.ttf", -1, false)
                        : asset(weight <= 400 ? "ProductSans-Regular.ttf"
                        : weight <= 600 ? "GoogleSans-Medium.ttf" : "GoogleSans-Bold.ttf", -1, false);
            case "roboto_slab":
                return styled(asset(weight <= 300 ? "RobotoSlab-Light.ttf" : "Roboto-Slab.ttf", -1, false),
                        weight >= 600, italic);
            case "roboto_condensed":
                return styled(asset(weight >= 600 ? "RobotoCondensed-Bold.ttf"
                        : "RobotoCondensed-Regular.ttf", -1, false), false, italic);
            case "roboto_mono":
                return styled(asset("Roboto-Mono.ttf", -1, false), weight >= 600, italic);
            case "patrickhand":
                // A single upright file, made bold or italic by the system.
                return styled(asset("sync_up_fonts/patrickhand.ttf", -1, false),
                        weight >= 600, italic);
            default:
                return asset("sync_up_fonts/" + FAMILIES[family] + ".ttf", weight, italic);
        }
    }

    /** The phone's own font at a weight. */
    private static Typeface system(int weight, boolean italic) {
        String key = "system:" + weight + ":" + italic;
        synchronized (made) {
            Typeface known = made.get(key);
            if (known != null) return known;
        }
        Typeface typeface;
        if (Build.VERSION.SDK_INT >= 28) {
            typeface = Typeface.create(Typeface.SANS_SERIF, weight, italic);
        } else {
            String name = weight <= 300 ? "sans-serif-light"
                    : weight == 500 || weight == 600 ? "sans-serif-medium" : "sans-serif";
            typeface = Typeface.create(name, style(weight >= 700, italic));
        }
        return note(key, typeface);
    }

    /**
     * The axes a family is drawn with besides its weight. Shantell Sans is offered for being
     * silly, and is at its most informal and bounciest only with both turned up.
     */
    private static String moreAxes(String path) {
        return path.endsWith("/shantellsans.ttf") ? ", 'INFM' 100, 'BNCE' 100" : "";
    }

    /** A font from the app's files, at a weight where it is variable and the phone can say one. */
    private static Typeface asset(String path, int weight, boolean italic) {
        String key = path + ":" + weight + ":" + italic;
        synchronized (made) {
            Typeface known = made.get(key);
            if (known != null) return known;
        }
        AssetManager assets = Utils.getContext().getAssets();
        Typeface typeface;
        try {
            if (weight > 0 && Build.VERSION.SDK_INT >= 26) {
                typeface = new Typeface.Builder(assets, path)
                        .setFontVariationSettings("'wght' " + weight + moreAxes(path))
                        .build();
                // The builder answers nothing, rather than throwing, where it cannot load the
                // font at a weight, and nothing is taken as Sync's own font. Load it plainly.
                if (typeface == null) {
                    Logger.printInfo(() -> "fonts: " + path + " could not be set to " + weight
                            + ", so it is drawn at its own weight");
                    typeface = Typeface.createFromAsset(assets, path);
                    if (weight >= 600) typeface = Typeface.create(typeface, Typeface.BOLD);
                }
            } else {
                typeface = Typeface.createFromAsset(assets, path);
                // Below Android 8 a variable font is drawn at its default weight, so bold is
                // asked of it as a style instead.
                if (weight >= 600) typeface = Typeface.create(typeface, Typeface.BOLD);
            }
            if (italic) typeface = styled(typeface, false, true);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "fonts: could not load " + path + ": " + ex);
            typeface = Typeface.DEFAULT;
        }
        return note(key, typeface);
    }

    /** A font made bold or italic by the system where it has no such file of its own. */
    private static Typeface styled(Typeface typeface, boolean bold, boolean italic) {
        if (!bold && !italic) return typeface;
        Typeface made = Typeface.create(typeface, style(bold, italic));
        synchronized (ours) {
            ours.put(made, true);
        }
        return made;
    }

    /** One of the four styles, named, since Android takes them as a choice and not as flags. */
    private static int style(boolean bold, boolean italic) {
        if (bold && italic) return Typeface.BOLD_ITALIC;
        if (bold) return Typeface.BOLD;
        return italic ? Typeface.ITALIC : Typeface.NORMAL;
    }

    private static Typeface note(String key, Typeface typeface) {
        synchronized (made) {
            made.put(key, typeface);
        }
        // Caveat slants, and its letters reach as much as a quarter of the size past their own
        // width, so a view sized to its text cuts off the top of a final "d".
        if (key.contains("/caveat.ttf")) {
            synchronized (overhanging) {
                overhanging.put(typeface, true);
            }
            anyOverhanging = true;
        }
        synchronized (ours) {
            ours.put(typeface, true);
        }
        return typeface;
    }

    /** @return Whether a font's letters reach past their own width. */
    static boolean overhangs(@Nullable Typeface typeface) {
        if (typeface == null || !anyOverhanging) return false;
        synchronized (overhanging) {
            return overhanging.containsKey(typeface);
        }
    }

    // ---- The font list Sync offers for each part of each view ----

    /**
     * What a font list shows as chosen: the kept number turned back into the entry it came from,
     * so every number ever kept is found in the list, which Sync insists on.
     */
    public static int shown(int asked) {
        int kept = current(asked);
        if (kept >= FAMILY && kept < FAMILY + FAMILIES.length * 10) {
            return PICKED + (kept - FAMILY) / 10;
        }
        if (kept >= 100 && kept <= 109) return PICKED + 3 + (kept - 100) / 2;
        if (weightOf(kept) >= 0) return APP_FONT;
        switch (kept) {
            case 4: case 5: return PICKED + SLAB;
            case 6: case 7: return PICKED + CONDENSED;
            case 15: return PICKED + MONO;
            default: return APP_FONT;
        }
    }

    /**
     * What a font list keeps for an entry chosen in it: a family at the weight that part already
     * had, or for the app font, the Sync font that says that weight, which follows the app font.
     */
    public static String saved(String key, String chosen) {
        try {
            int picked = Integer.parseInt(chosen);
            int before = com.laurencedawson.reddit_sync.singleton.SettingsSingleton.d().e(key);
            int weight = weightOfAny(before);
            if (picked == APP_FONT) {
                if (weightOf(before) >= 0) return Integer.toString(before);
                return Integer.toString(SANS_AT[weight]);
            }
            if (picked >= PICKED && picked < PICKED + FAMILIES.length) {
                return Integer.toString(FAMILY + (picked - PICKED) * 10 + weight);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "fonts: could not keep " + chosen + " for " + key + ": " + ex);
        }
        return chosen;
    }

    /**
     * The same font at another weight: a family keeps its family, one of Sync's sans fonts stays
     * one (and so goes on following the app font), and anything else becomes its family.
     */
    static int atWeight(int asked, int weight) {
        int kept = current(asked);
        if (kept >= FAMILY && kept < FAMILY + FAMILIES.length * 10) {
            return FAMILY + (kept - FAMILY) / 10 * 10 + weight;
        }
        if (weightOf(kept) >= 0) return SANS_AT[weight];
        int family;
        if (kept >= 100 && kept <= 109) family = 3 + (kept - 100) / 2;
        else if (kept == 4 || kept == 5) family = SLAB;
        else if (kept == 6 || kept == 7) family = CONDENSED;
        else if (kept == 15) family = MONO;
        else return SANS_AT[weight];
        return FAMILY + family * 10 + weight;
    }

    /** Sync's Roboto font for each weight index, which follows the app font. */
    private static final int[] SANS_AT = {1, 9, 2, 2, 3, 8};
}
