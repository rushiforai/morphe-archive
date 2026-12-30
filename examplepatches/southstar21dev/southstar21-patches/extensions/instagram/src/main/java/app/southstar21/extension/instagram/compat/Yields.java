package app.southstar21.extension.instagram.compat;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;

import android.content.Context;

import app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.instagram.look.LookPatch;
import app.southstar21.extension.instagram.look.LookSettings;
import app.southstar21.extension.instagram.settings.Settings;
import app.southstar21.extension.shared.settings.Tr;

/**
 * The parts of these patches that stand down while a HushGram or Piko setting is on. Mostly Look:
 * two patches painting the same thing fight over it, so while theirs is on, Look's part stays as
 * Instagram has it and theirs shows alone. The same goes for the navigation bar next to HushGram's
 * Glass tab bar, for the header and the sheets, and for the bar's glass, which crashes Instagram
 * next to HushGram's frosted edges. Our own setting is kept: it comes back once theirs is off.
 * <p>
 * Read once per launch, like Look itself, which paints Instagram as it starts.
 */
public final class Yields {
    /** A part of these patches that another patch set can take over. */
    public enum Part {
        /** The whole navigation bar. */
        BAR,
        /** The navigation bar's glass: the bar is drawn Solid. */
        GLASS_BAR,
        /** The style's color and everything drawn in it: rings, badges, the heart, icons, tints. */
        COLORS,
        /** The background in dark mode. */
        DARK,
        /** The background in light mode. */
        LIGHT,
        FONT,
        HEADER,
        /** The story rings' colors. */
        STORY_RINGS,
        LARGE_STORIES,
        THICK_STORY_BAR,
        /** Post corners and posts as cards. */
        POST_SHAPES,
        /** The glow behind posts. */
        GLOW_POSTS,
        /** The glow in the bars around a reel. */
        GLOW_REELS,
        GLASS_CHATS,
        FROSTED_EDGES,
        /** The blur under Home's and Explore's top bar, with the glass behind its buttons. */
        HEADER_GLASS,
        /** The glass or shapes behind the buttons in Home's header. Explore keeps ours. */
        HOME_BUTTONS,
        /** The share menu and the comments, as glass or Material 3 Expressive. */
        SHEETS,
        /**
         * The blur under the navigation bar (the glass bar's and Frosted screen edges'): drawn
         * plain. Checked live, every frame, by {@link #bottomEdgesYieldNow}.
         */
        BOTTOM_EDGES
    }

    /** One of their settings and the parts of Look it takes over. */
    public static final class Yield {
        public final Compatibility.Source source;
        final String id;
        /** Their setting, as their settings name it. */
        public final String theirs;
        /** The section of their settings it's in. */
        public final String section;
        /** Our part, as our menu names it. */
        public final String ours;
        /** What both change, e.g. "Both change Instagram's font." */
        public final String problem;
        /** Whose version shows while theirs is on, e.g. "HushGram's font is used". */
        public final String result;
        final Set<Part> parts;
        private final BooleanSupplier theirsOn;
        private final BooleanSupplier oursOn;
        /** On even while HushGram is paused: a patch with no switch, in Instagram's resources. */
        private final boolean ignoresPause;

        Yield(Compatibility.Source source, String id, String theirs, String section, String ours, String problem,
              String result, BooleanSupplier theirsOn, BooleanSupplier oursOn, boolean ignoresPause,
              Part... parts) {
            this.source = source;
            this.id = id;
            this.theirs = theirs;
            this.section = section;
            this.ours = ours;
            this.problem = problem;
            this.result = result;
            this.theirsOn = theirsOn;
            this.oursOn = oursOn;
            this.ignoresPause = ignoresPause;
            this.parts = EnumSet.copyOf(Arrays.asList(parts));
        }

        /** Look's part as the Look studio names it, e.g. "Style"; the whole name for another patch's. */
        public String lookPart() {
            return ours.startsWith(LOOK) ? ours.substring(LOOK.length()) : ours;
        }

        /** Where their setting is, e.g. "HushGram settings > Layout > Accent color". */
        public String where() {
            return section == null ? Tr.f("%s settings", source.title) + " > " + theirs
                    : Tr.f("%s settings", source.title) + " > " + section + " > " + theirs;
        }

        /**
         * The launch toast. Short, since Android cuts a toast after two lines, and "Look's Font"
         * rather than "Look > Font", which reads as "greater than" out loud.
         */
        public String toastText() {
            if (parts.contains(Part.GLASS_BAR)) {
                return Tr.f("%1$s's %2$s is on, so the bar is Solid. See Compatibility.", source.title, theirs);
            }
            if (parts.contains(Part.BOTTOM_EDGES)) {
                return Tr.f("%1$s's %2$s is on, so the blur under the bar is plain. See Compatibility.", source.title, theirs);
            }
            return Tr.f("%1$s's %2$s overlaps %3$s. See Compatibility.", source.title, theirs, Tr.path(ours));
        }

        /** A patch with no switch: it's in Instagram's resources, or nothing. */
        boolean ignoresPause() {
            return ignoresPause;
        }

        /** Whether their setting is on right now, so Look's part stands down. */
        boolean theirsOn() {
            try {
                if (!source.installed()) return false;
                if (!ignoresPause && source.paused()) return false;
                return theirsOn.getAsBoolean();
            } catch (Throwable t) {
                return false;
            }
        }

        /** Whether our part is set to change something, so standing down takes something away. */
        boolean oursOn() {
            try {
                return oursOn.getAsBoolean();
            } catch (Throwable t) {
                return false;
            }
        }
    }

    private static volatile Set<Part> taken;
    /** The start of every {@link Yield#ours} of Look's: each is written out whole, so it can be translated. */
    private static final String LOOK = "Look > ";

    private Yields() {
    }


    /** {@code on} with Look itself on. */
    private static BooleanSupplier look(BooleanSupplier on) {
        return () -> LookPatch.SETTINGS.isActive() && on.getAsBoolean();
    }

    /** Every known overlap, in the order the menu lists them. */
    static List<Yield> all() {
        Compatibility.Source h = Compatibility.Source.HUSHGRAM;
        Compatibility.Source p = Compatibility.Source.PIKO;
        return Arrays.asList(
                new Yield(h, "glass_tab_bar", "Glass tab bar", "Liquid glass", "Navigation bar",
                        "Both restyle the tab bar. Together the bar grows over the whole screen.",
                        "HushGram's bar is used",
                        () -> bandsInBuild() && HushGram.bool("hushgram_glass_tab_bar", false),
                        LiquidGlassNavBarPatch::barChosen, false, Part.BAR),
                new Yield(h, "bar_screen_edges", "Frosted edges on Home and Search", "Liquid glass", "Navigation bar",
                        "With both on, Instagram closes as soon as it opens: the glass bar and HushGram's "
                                + "frosted edges keep blurring each other.",
                        "the bar is drawn Solid instead of glass",
                        () -> HushGram.bool("hushgram_glass_screen_edges", false),
                        () -> LiquidGlassNavBarPatch.barActive() && !LiquidGlassNavBarPatch.solidChosen(), false,
                        Part.GLASS_BAR, Part.BOTTOM_EDGES),
                new Yield(h, "bar_top_bar_band", "See-through top bar", "Liquid glass", "Navigation bar",
                        "With both on, Instagram closes on Messages, Explore and profiles: HushGram's frosted "
                                + "band under their top bars and the blur under the bar keep drawing each other.",
                        "the blur under the bar is drawn plain",
                        () -> bandsInBuild() && HushGram.bool(SEE_THROUGH_TOP_BAR, false),
                        LiquidGlassNavBarPatch::barActive, false, Part.BOTTOM_EDGES),
                new Yield(h, "bar_activity_edges", "Frosted edges on Activity", "Liquid glass", "Navigation bar",
                        "With both on, Instagram closes on Activity: HushGram's frosted edges and the blur "
                                + "under the bar keep drawing each other.",
                        "the blur under the bar is drawn plain",
                        () -> bandsInBuild() && HushGram.bool(ACTIVITY_EDGES, false),
                        LiquidGlassNavBarPatch::barActive, false, Part.BOTTOM_EDGES),
                new Yield(h, "header_top_bar", "See-through top bar", "Liquid glass", "Glass settings > Header glass",
                        "Both blur the feed under Home's top bar.",
                        "HushGram's top bar is used",
                        () -> HushGram.inBuild("homeTopBar") && HushGram.bool(SEE_THROUGH_TOP_BAR, false),
                        LiquidGlassNavBarPatch::headerGlassChosen, false, Part.HEADER_GLASS),
                new Yield(h, "header_buttons", "Glass buttons on Home's header", "Liquid glass",
                        "Navigation bar > Header buttons",
                        "Both put something behind the buttons at the top of Home.",
                        "HushGram's glass discs are used",
                        () -> bandsInBuild() && HushGram.bool("hushgram_glass_home_buttons", false),
                        LiquidGlassNavBarPatch::headerButtonsChosen, false, Part.HOME_BUTTONS),
                new Yield(h, "sheets", "Glass share and comments sheets", "Liquid glass",
                        "Navigation bar > Share menu and comments",
                        "Both restyle the share menu and the comments. Together a blurred band shows above the "
                                + "sheet, or it turns grey.",
                        "HushGram's sheets are used",
                        () -> bandsInBuild() && HushGram.bool("hushgram_glass_sheets", false),
                        LiquidGlassNavBarPatch::sheetsChosen, false, Part.SHEETS),
                new Yield(h, "look_accent", "Accent color", "Layout", "Look > Style",
                        "Both color Instagram's buttons, links and story rings.",
                        "HushGram's color is used",
                        () -> HushGram.inBuild("accentColor") && HushGram.bool("hushgram_accent_color", false),
                        look(Yields::colorsOn), false, Part.COLORS),
                new Yield(h, "look_black", "Pure black dark mode", null, "Look > Dark mode",
                        "Both set the background of dark mode.",
                        "HushGram's black is used",
                        () -> HushGram.inBuild("pureBlack"),
                        look(() -> LookSettings.DARK.get() != LookSettings.SURFACE_INSTAGRAM), true, Part.DARK),
                new Yield(h, "look_font", "Font", "Layout", "Look > Font",
                        "Both change Instagram's font.",
                        "HushGram's font is used",
                        () -> HushGram.inBuild("font") && !"INSTAGRAM".equals(HushGram.string("hushgram_font", "INSTAGRAM")),
                        look(() -> LookSettings.FONT.get() != LookSettings.FONT_INSTAGRAM), false, Part.FONT),
                new Yield(h, "look_header", "Home header text", "Layout", "Look > Home header",
                        "Both change the title at the top of Home.",
                        "HushGram's header is used",
                        () -> HushGram.inBuild("headerText")
                                && (!HushGram.string("hushgram_header_text", "").isEmpty()
                                || !HushGram.string("hushgram_header_picture", "").isEmpty()),
                        look(() -> LookSettings.HEADER.get() != LookSettings.HEADER_LOGO), false, Part.HEADER),
                new Yield(h, "look_ring_color", "Ring color", "Stories > Story ring size", "Look > Story rings",
                        "Both color the ring around new stories.",
                        "HushGram's ring color is used",
                        () -> HushGram.inBuild("storyRingSize") && HushGram.bool("hushgram_story_ring", true)
                                && !"INSTAGRAM".equals(HushGram.string("hushgram_story_ring_color", "INSTAGRAM")),
                        look(() -> LookSettings.RINGS.get() && colorsOn()), false, Part.STORY_RINGS),
                new Yield(h, "look_ring_size", "Story ring size", "Stories", "Look > Large stories",
                        "Both change how big stories are at the top of Home.",
                        "HushGram's size is used",
                        () -> HushGram.inBuild("storyRingSize") && HushGram.bool("hushgram_story_ring", true)
                                && !"INSTAGRAM".equals(HushGram.string("hushgram_story_ring_size", "INSTAGRAM")),
                        look(LookSettings.LARGE_STORIES::get), false, Part.LARGE_STORIES),
                new Yield(h, "look_story_bar", "Thicker story progress bar", "Stories", "Look > Thicker story bar",
                        "Both make the progress bar at the top of a story thicker.",
                        "HushGram's bar is used",
                        () -> HushGram.inBuild("storyProgressBar") && HushGram.bool("hushgram_thicker_story_bar", false),
                        look(LookSettings.THICK_STORY_BAR::get), false, Part.THICK_STORY_BAR),
                new Yield(h, "look_post_corners", "Rounded corners on posts", "Feed", "Look > Post corners and cards",
                        "Both round the corners of posts in your feed.",
                        "HushGram's corners are used",
                        () -> HushGram.inBuild("roundedPostCorners")
                                && HushGram.bool("hushgram_rounded_post_corners", false),
                        look(() -> LookSettings.POST_CORNERS.get() > 0 || LookSettings.POST_CARDS.get()), false,
                        Part.POST_SHAPES),
                new Yield(h, "look_ambient", "Ambient light", "Feed", "Look > Glow",
                        "Both light up the space around posts with their colors.",
                        "HushGram's light is used",
                        () -> HushGram.inBuild("ambientLight") && HushGram.bool("hushgram_ambient_light", false),
                        look(() -> LookSettings.GLOW.get() != LookSettings.GLOW_OFF), false,
                        Part.GLOW_POSTS, Part.GLOW_REELS),
                new Yield(h, "look_reel_bars", "Blur the bars around a reel", "Liquid glass", "Look > Glow on Reels",
                        "Both fill the space around a reel that doesn't cover the whole screen.",
                        "HushGram's blur is used",
                        () -> HushGram.inBuild("reelBlurBars") && HushGram.bool("hushgram_blur_reel_bars", false),
                        look(() -> LookSettings.GLOW.get() != LookSettings.GLOW_OFF && LookSettings.GLOW_REELS.get()),
                        false, Part.GLOW_REELS),
                new Yield(h, "look_glass_chat", "Glass in chats", "Messages", "Glass settings > Glass chats",
                        "Both add glass to chats.",
                        "HushGram's glass is used",
                        () -> HushGram.inBuild("glassChat") && HushGram.bool("hushgram_glass_chat", false),
                        LiquidGlassNavBarPatch::glassChatsChosen, false, Part.GLASS_CHATS),
                new Yield(h, "look_screen_edges", "Frosted edges on Home and Search", "Liquid glass", "Glass settings > Frosted screen edges",
                        "Both frost the top and bottom of Home and Search.",
                        "HushGram's edges are used",
                        () -> HushGram.bool("hushgram_glass_screen_edges", false),
                        LiquidGlassNavBarPatch::frostedEdgesChosen, false, Part.FROSTED_EDGES),
                new Yield(p, "look_material_you", "Material You", "Theme", "Look > Style and backgrounds",
                        "Both recolor all of Instagram.",
                        "Piko's colors are used",
                        () -> Piko.inBuild("theme") && Piko.bool("material_you_theme", false),
                        look(() -> colorsOn() || LookSettings.DARK.get() != LookSettings.SURFACE_INSTAGRAM
                                || LookSettings.LIGHT.get() != LookSettings.LIGHT_WHITE),
                        false, Part.COLORS, Part.DARK, Part.LIGHT),
                new Yield(p, "look_amoled", "AMOLED", "Theme", "Look > Dark mode",
                        "Both set the background of dark mode.",
                        "Piko's black is used",
                        () -> Piko.inBuild("theme") && Piko.bool("amoled_theme", false),
                        look(() -> LookSettings.DARK.get() != LookSettings.SURFACE_INSTAGRAM), false, Part.DARK),
                new Yield(p, "look_piko_font", "Custom font", "Font", "Look > Font",
                        "Both change Instagram's font.",
                        "Piko's font is used",
                        Yields::pikoFontOn,
                        look(() -> LookSettings.FONT.get() != LookSettings.FONT_INSTAGRAM), false, Part.FONT),
                new Yield(p, "look_piko_rings", "Customise story ring size", "Stories", "Look > Large stories",
                        "Both change how big stories are at the top of Home.",
                        "Piko's size is used",
                        () -> Piko.inBuild("customiseStoryRingSize")
                                && !"100".equals(Piko.string("customise_story_ring_size", "100")),
                        look(LookSettings.LARGE_STORIES::get), false, Part.LARGE_STORIES)
        );
    }

    private static final String SCREEN_EDGES = "hushgram_glass_screen_edges",
            SEE_THROUGH_TOP_BAR = "hushgram_see_through_home_top_bar",
            ACTIVITY_EDGES = "hushgram_glass_activity_edges";
    /** Whether HushGram's frosted bands are in this build (its Glass tab bar patch); null until asked. */
    private static volatile Boolean bandsInBuild;

    private static boolean bandsInBuild() {
        Boolean known = bandsInBuild;
        if (known == null) bandsInBuild = known = HushGram.inBuild("glassTabBar");
        return known;
    }

    /**
     * Whether the blur under the navigation bar has to be drawn plain right now. HushGram's frosted
     * bands (See-through top bar on Messages, Explore and profiles; Frosted edges on Home, Search
     * and Activity) record every view under its tab bar, our blur included, and are drawn on the
     * page our blur records: each ends up drawing the other, and Instagram closes in Android's
     * renderer. Read live, every frame, as HushGram reads them, so turning one on mid-session is
     * safe too. HushGram's pause isn't trusted here (it only applies from the next start): the
     * blur is drawn plain whenever one is set. Never throws.
     */
    public static boolean bottomEdgesYieldNow() {
        try {
            if (!HushGram.installed() || !bandsInBuild()) return false;
            return HushGram.bool(SEE_THROUGH_TOP_BAR, false) || HushGram.bool(SCREEN_EDGES, false)
                    || HushGram.bool(ACTIVITY_EDGES, false);
        } catch (Throwable t) {
            return false;
        }
    }

    /** Whether Look's colors change anything: a style other than Instagram's, or a tinted background. */
    private static boolean colorsOn() {
        return LookSettings.STYLE.get() != LookSettings.STYLE_INSTAGRAM || LookSettings.HEART.get()
                || LookSettings.ICONS.get() || LookSettings.DARK.get() == LookSettings.SURFACE_TINTED
                || LookSettings.LIGHT.get() == LookSettings.LIGHT_TINTED;
    }

    /** Piko's font: its phone font switch, or a font file it keeps. */
    private static boolean pikoFontOn() {
        if (!Piko.inBuild("customFont")) return false;
        if (Piko.bool("use_system_font", false)) return true;
        Context context = Settings.applicationOrNull();
        if (context == null) return false;
        File file = new File(context.getFilesDir(), "custom_font.ttf");
        return file.isFile() && file.length() > 0;
    }

    /**
     * Whether Look's {@code part} stands down this launch because HushGram or Piko changes the
     * same thing. Never throws; false when neither is installed.
     */
    public static boolean yields(Part part) {
        Set<Part> now = taken();
        return now.contains(part);
    }

    private static Set<Part> taken() {
        if (taken != null) return taken;
        Set<Part> parts = EnumSet.noneOf(Part.class);
        try {
            if (!HushGram.installed() && !Piko.installed()) {
                taken = parts;
                return parts;
            }
            // Their settings are read from their preferences: without a context yet, nothing is
            // known, and it's looked at again next time.
            if (Settings.applicationOrNull() == null) return parts;
            for (Yield yield : all()) if (yield.theirsOn()) parts.addAll(yield.parts);
        } catch (Throwable ignored) {
            // Nothing stands down.
        }
        taken = parts;
        return parts;
    }

    /** The overlaps of {@code source}, on or not, for the menu. */
    public static List<Yield> known(Compatibility.Source source) {
        List<Yield> list = new ArrayList<>();
        for (Yield yield : all()) if (yield.source == source) list.add(yield);
        return list;
    }

    /**
     * The overlaps where Look has stood down: theirs is on and Look's part was set to change
     * something. Empty without HushGram and Piko.
     */
    public static List<Yield> active(Compatibility.Source source) {
        if (!source.installed()) return Collections.emptyList();
        List<Yield> list = new ArrayList<>();
        for (Yield yield : all()) {
            if (yield.source == source && yield.theirsOn() && yield.oursOn()) list.add(yield);
        }
        return list;
    }

    /**
     * The overlaps where HushGram or Piko take over a part of Look right now (theirs is on),
     * whatever Look is set to, for the Look studio's note. Empty without HushGram and Piko.
     */
    public static List<Yield> takingOverLook() {
        List<Yield> list = new ArrayList<>();
        for (Yield yield : all()) if (yield.ours.startsWith(LOOK) && yield.theirsOn()) list.add(yield);
        return list;
    }

    /** Every overlap where Look has stood down, of any source. */
    public static List<Yield> active() {
        List<Yield> list = new ArrayList<>();
        for (Compatibility.Source source : Compatibility.Source.values()) list.addAll(active(source));
        return list;
    }

    /** Whether {@code yield} has Look standing down right now. */
    public static boolean isOn(Yield yield) {
        return yield.theirsOn() && yield.oursOn();
    }

    /** The id the one-time warning remembers it by. */
    static String seenId(Yield yield) {
        return "look:" + yield.id;
    }
}
