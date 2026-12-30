package app.southstar21.extension.instagram.liquidglass;

import app.southstar21.extension.instagram.compat.Yields;

import android.app.Activity;
import android.content.res.Resources;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import app.southstar21.extension.shared.liquidglass.Jelly;
import app.southstar21.extension.shared.settings.SystemColors;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import app.southstar21.extension.instagram.IgIds;
import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.shared.settings.Icons;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.PatchSettings;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.SettingsGroup;

/**
 * Liquid Glass patch: entry point and settings.
 */
public final class LiquidGlassNavBarPatch {
    static final String TAG = "southstar21/LiquidGlass";

    /**
     * The bars the glass is on. A set: a controller kept as a value here held its bar, the key,
     * so no entry ever went and each recreated activity stayed in memory. The bar's own
     * listeners keep its controller.
     */
    private static final Set<View> installed = Collections.newSetFromMap(new WeakHashMap<>());

    static final IntSetting BLUR_RADIUS = new IntSetting("liquid_glass_blur_radius",
            "Blur radius", "How frosted the glass is.", false,
            0, 40, "dp", LiquidGlassNavBarPatch::blurRadiusDp)
            .help("How much what's behind the bar is blurred. iOS Instagram barely blurs, so you can still make out the feed; higher values frost the glass.");
    static final IntSetting REFRACTION = new IntSetting("liquid_glass_refraction",
            "Refraction", "How strongly the glass edge bends what's behind it.", false,
            0, 100, "%", LiquidGlassNavBarPatch::refractionPercent)
            .help("How strongly the rim of the glass bends what's behind it, like the edge of a thick lens.");
    static final IntSetting EDGE_COLORS = new IntSetting("liquid_glass_edge_colors",
            "Edge colors", "Rainbow fringing at the edge of the selection drop, like real glass.", false,
            0, 100, "%", () -> 50)
            .help("When the selection drop is pressed, its edge splits light into rainbow fringes, strongest at the corners, like real glass. Needs Android 13 or newer.");
    static final BooleanSetting SOUTHSTAR21_STYLE = new BooleanSetting("liquid_glass_southstar21_style",
            "southstar21 style", "Thicker glass, and a press swells the selection into a drop of glass.",
            false, LiquidGlassNavBarPatch::southstar21ByDefault)
            .help("Changes how the bar moves and how thick its glass is. A press swells the selection into a drop of clear glass that wobbles and stretches as you drag it, and the bar shrinks back behind it, leans and glows under your finger.");
    static final BooleanSetting GLASS_WHILE_DRAGGING = new BooleanSetting("liquid_glass_glass_while_dragging",
            "Glass while dragging", "The selection turns into clear glass while you press or drag it.", false,
            false)
            .help("On stock iOS the selected tab's grey capsule stays grey while you press and drag it along "
                    + "the bar. Turn this on and it turns into a piece of clear glass instead, with a lit rim and "
                    + "colored fringes at its edge. Applies to the iOS style; the southstar21 style always uses "
                    + "its glass drop.");
    static final BooleanSetting GLASSY_PILL = new BooleanSetting("liquid_glass_glassy_pill",
            "3D selection pill", "The selected tab's pill gets a glass body with a highlight, rim and shadow.", false,
            false)
            .help("Gives the selected tab's resting capsule a glass body: a shadow, a highlight on top and a bright rim.");
    static final BooleanSetting EXTEND_CONTENT = new BooleanSetting("liquid_glass_extend_content",
            "Content behind bar", "Pages run on under the bar, so it floats over them.", true,
            LiquidGlassNavBarPatch::extendContentBehindBar)
            .help("Pages reach down to the bottom of the screen and scroll on under the bar, so it floats "
                    + "over them like on iOS, and the Liquid Glass has something to show through it. Off, "
                    + "pages stop above the bar as they do on stock Instagram, which also keeps the last row "
                    + "of a list from ending up under the bar. Takes effect after Instagram restarts.");
    static final BooleanSetting SOLID_REELS = new BooleanSetting("liquid_glass_solid_reels",
            "Reels behind solid bar", "With the solid bar, reels run on behind it too.", true, false)
            .help("With the solid bar, each reel runs on behind the bar like the other pages, darkened a "
                    + "little there, with its caption and buttons moved up above it. Off, Reels stops above "
                    + "the bar as it does on stock Instagram. The Liquid Glass bar has its own switch for "
                    + "this, Reels glass. Takes effect after Instagram restarts.");
    static final BooleanSetting SHRINK_ON_SCROLL = new BooleanSetting("liquid_glass_shrink_on_scroll",
            "Shrink while scrolling", "Scrolling down shrinks or hides the bar, scrolling up brings it back.",
            false, true)
            .help("Scrolling down a feed shrinks the bar out of the way, or hides it (see When scrolling), "
                    + "scrolling back up brings it back.");
    /** Stored index of {@link #SCROLL_ACTION}: shrink the bar, or slide it off. */
    static final int SCROLL_SHRINK = 0, SCROLL_HIDE = 1;
    static final ChoiceSetting SCROLL_ACTION = new ChoiceSetting("liquid_glass_scroll_action",
            "When scrolling", "Shrink or hide the bar while you scroll down.", false,
            new String[]{"Shrink", "Hide"}, null, SCROLL_SHRINK)
            .help("What scrolling down does while Shrink while scrolling is on. Shrink makes the bar "
                    + "smaller. Hide slides the whole bar off the bottom of the screen. Scrolling up "
                    + "or switching tab brings it back. Shrunk size only applies to Shrink. The Material 3 "
                    + "Expressive bars fold to the open tab instead of getting smaller, and the docked one stays.");
    static final BooleanSetting HIDE_STATUS_BAR = new BooleanSetting("liquid_glass_hide_status_bar",
            "Hide status bar", "Also hide the Android status bar while the bar is hidden.", false, false)
            .help("Only works with When scrolling set to Hide. Swipe down from the top edge to peek at the status bar.");

    static final BooleanSetting BLUR_VIDEOS = new BooleanSetting("liquid_glass_blur_videos",
            "Blur videos behind the bar", "Plays videos so the glass can see them, and blurs them like the rest "
            + "of the feed.", true, true)
            .help("Instagram plays videos in a separate layer that apps can't read, so over a playing video the "
                    + "glass and the blur at the bottom of the screen had nothing to blur. With this on, videos "
                    + "play the other way Instagram supports, which the glass can see. Takes effect after "
                    + "Instagram restarts.");
    static final BooleanSetting HEADER_BLUR = new BooleanSetting("liquid_glass_header_blur",
            "Header glass", "Home and Explore scroll under a frosted header, up to the top of the "
            + "screen.", true, true)
            .help("Like the blur behind the bar at the bottom: on Home and Explore the feed runs under the "
                    + "header and the status bar, and is blurred and faded towards the top edge of the "
                    + "screen. Takes effect after Instagram restarts.");
    static final BooleanSetting WHITE_HEADER_TITLE = new BooleanSetting("liquid_glass_header_white_title",
            "White title", "The Home header's title turns white once posts scroll under it.", false, true)
            .help("The header on Home sits right over the feed, so Instagram's dark \"For you\" all but "
                    + "disappeared over dark photos. With this on it turns white, with a soft shadow, once "
                    + "posts scroll under it, and keeps Instagram's own color at the top of the feed and "
                    + "while the stories tray hangs below the header.");
    static final BooleanSetting GLASS_HEADER_BUTTONS = new BooleanSetting("liquid_glass_header_buttons",
            "Glass buttons", "The header's icons get glass circles once you scroll, like iOS.", true, true)
            .help("On iOS 26 the buttons in the Home and Explore headers (new post, notifications, saved, "
                    + "more) blend into the header at the top of the feed and get round pieces of glass once "
                    + "it scrolls. Takes effect after Instagram restarts.");
    static final BooleanSetting REELS_BLUR = new BooleanSetting("liquid_glass_reels_blur",
            "Reels glass", "Reels run behind the bar, with a frosted strip under the caption that "
            + "scrolls with each reel.", true, true)
            .help("Like on iOS 26: on the Reels tab each reel reaches down behind the bar, and the strip of "
                    + "it under the caption is a frosted copy of the video. The strip is part of the reel, so "
                    + "it slides away with it while you scroll. Needs the Liquid Glass bar, Blur videos "
                    + "behind the bar and Android 12 or newer. Takes effect after Instagram restarts.");
    static final BooleanSetting REELS_FROSTED_STRIP = new BooleanSetting("liquid_glass_reels_frosted_strip",
            "Frosted strip", "The bottom of each reel, behind the bar, is a frosted copy of the video.", false, true)
            .help("Like on iOS 26: the strip of each reel under its caption, behind the bar, is blurred. Off, "
                    + "the reel stays sharp all the way down behind the bar, and the caption, buttons and seek "
                    + "bar still end above it. Off is also lighter: nothing is blurred while a reel plays.");
    static final BooleanSetting REELS_FULL_SCREEN = new BooleanSetting("liquid_glass_reels_full_screen",
            "Full screen", "Reels fill the whole screen, up behind the status bar, like on iOS 26.", false, true)
            .help("Like on iOS 26: each reel is zoomed to fill the screen from top to bottom, so the video "
                    + "also shows behind the status bar and the clock, and only a little of its sides is cut "
                    + "off. While you swipe between reels the strip behind the status bar holds still, blurred, "
                    + "and comes into focus on the next reel as it arrives. Off, reels fill the page below the "
                    + "status bar, which stays black.");
    static final BooleanSetting REELS_CLEAR_GLASS = new BooleanSetting("liquid_glass_reels_clear_glass",
            "Clear glass", "The bar turns to clearer glass over Reels, so the video shows "
            + "through it.", false, true)
            .help("Like on iOS 26: over a reel the bar is much clearer glass than over the feed, and the video "
                    + "plays on visibly through it. Off, the bar keeps the same tint on every tab, set by "
                    + "Opacity on the bar's page.");
    static final BooleanSetting REELS_LIGHT_BAR = new BooleanSetting("liquid_glass_reels_light_bar",
            "Light bar on Reels", "In light mode the bar stays light over Reels, with dark icons.", false, false)
            .help("Instagram turns its bar dark on Reels, whatever mode your phone is in, so the bar turns to "
                    + "dark glass with white icons there. With this on and your phone in light mode, it keeps "
                    + "the same light look as on the other tabs. In dark mode nothing changes.");
    static final BooleanSetting REELS_GLASS_SEEK = new BooleanSetting("liquid_glass_reels_seek_bar",
            "Glass seek bar", "The seek bar under a reel turns to glass, with a lens as you drag it.", false, true)
            .help("Like the sliders on iOS 26: the seek bar under a reel becomes a thin strip of glass with a "
                    + "white fill for what has played. While you drag it, the strip thickens and the thumb "
                    + "swells into a small glass lens that magnifies the video under it. Off, Instagram's own "
                    + "seek bar shows.");
    static final BooleanSetting REELS_GLASS_BUTTONS = new BooleanSetting("liquid_glass_reels_play_button",
            "Play and mute buttons", "The round buttons in the middle of a reel turn to glass.", false,
            LiquidGlassNavBarPatch::reelsButtonsByDefault)
            .help("Tap a reel and Instagram shows a round play button in the middle, with a mute button beside "
                    + "it. With this on they're round pieces of clear glass with the video behind them. Needs "
                    + "Android 13 or newer.");
    static final BooleanSetting REELS_SEEK_HAPTICS = new BooleanSetting("liquid_glass_reels_seek_haptics",
            "Seek bar haptics", "Ticks as you drag the seek bar.", false, true)
            .help("A soft tap as you take hold of the glass seek bar, a light tick at each tenth of the reel "
                    + "you drag past, a firmer one at its start and its end, and a tap as you let go.");
    static final BooleanSetting REELS_SEEK_ALWAYS = new BooleanSetting("liquid_glass_reels_seek_always",
            "Seek bar on every reel", "Short reels get a seek bar too, always shown.", false, true)
            .help("Instagram only gives longer reels a seek bar, and on some short ones shows it only while "
                    + "you hold the reel. With this on every reel that has a length gets one, shown all the "
                    + "time, so you can always see how far in you are and skip around. Ads keep Instagram's "
                    + "own choice. Applies to reels that load after you change it.");
    /** The bar's style, picked with the two cards on its page: a solid pill, or liquid glass. */
    public static final BooleanSetting SOLID = new BooleanSetting("liquid_glass_solid",
            "Solid", "A plain floating bar: by far the lightest, recommended for older phones.", false,
            LiquidGlassNavBarPatch::solidByDefault);

    /**
     * Material 3 Expressive, the third style card. Kept beside {@link #SOLID}, which is on with
     * it: like the solid bar it shows nothing of what's behind it, and turning Solid off gives glass.
     */
    static final BooleanSetting EXPRESSIVE = new BooleanSetting("expressive_bar_on",
            "Material 3 Expressive", "Bold shapes and springy motion.", false, false);
    /** Stored by index, one less than {@link NavbarStyle#expressive}. */
    static final ChoiceSetting EXPRESSIVE_BAR = new ChoiceSetting("expressive_bar",
            "Bar", "Which Expressive bar.", false,
            new String[]{"Shape toolbar", "Button group", "Named tab", "Docked", "Glow"}, null, 0);
    static final ChoiceSetting EXPRESSIVE_COLORS = new ChoiceSetting("expressive_bar_colors",
            "Colors", "Where the bar's colors come from.", false,
            ExpressiveColors.NAMES, ExpressiveColors.SWATCHES, 0, SystemColors.INDIGO)
            .help("Wallpaper uses the colors Android makes from your wallpaper, like Google's own apps. It needs "
                    + "Android 12 or newer; before that it's Material's purple. The others are fixed colors.");
    static final BooleanSetting EXPRESSIVE_NAMES = new BooleanSetting("expressive_bar_names",
            "Tab names", "Shows each tab's name under its icon. Docked bar only.", false, true)
            .help("The docked bar shows the name of every tab under its icon. Off, it's icons only. The named "
                    + "tab bar always shows the open tab's name, and the others never show names.");

    static final BooleanSetting EXPRESSIVE_REELS = new BooleanSetting("expressive_reels_buttons",
            "Reels buttons", "Like, comment and the others beside a reel sit on round, colored shapes.", false, true);

    static final BooleanSetting EXPRESSIVE_REELS_CENTER = new BooleanSetting("expressive_reels_play_button",
            "Play and mute buttons", "The round buttons in the middle of a reel turn to colored shapes.", false,
            LiquidGlassNavBarPatch::reelsButtonsByDefault);

    static final BooleanSetting SOLID_FULL_SCREEN = new BooleanSetting("solid_reels_full_screen",
            "Full screen Reels", "Reels fill the whole screen, behind the bar and the status bar.", true, false)
            .help("Each reel is zoomed to fill the screen from top to bottom, so the video also shows behind the "
                    + "status bar and runs on behind a floating bar. The docked bar stays under it. Videos then "
                    + "play the way the Liquid Glass bar needs too, which is a little heavier on older phones. "
                    + "Needs Android 12 or newer. Takes effect after Instagram restarts.")
            .caution("You're using the Solid style, which is meant for performance. Turning this on might reduce it.",
                    () -> !expressiveChosen());

    /** Whether the bar is one of the Expressive ones. */
    static boolean expressiveChosen() {
        return SOLID.get() && EXPRESSIVE.get();
    }

    /** False for the docked bar, which pages always end above. */
    static boolean floats() {
        return !expressiveChosen() || EXPRESSIVE_BAR.get() + 1 != ExpressiveLayout.DOCKED;
    }

    /** The Solid switch on another page only knows Solid and glass. */
    public static void leaveExpressive() {
        if (EXPRESSIVE.get()) EXPRESSIVE.set(false);
    }

    /** Picks one of the three styles. */
    static void pickStyle(boolean solid, boolean expressive) {
        if (EXPRESSIVE.get() != expressive) EXPRESSIVE.set(expressive);
        if (SOLID.get() != solid) SOLID.set(solid);
    }

    /**
     * Solid is the default on fresh installs, the lightest bar on any phone. Installs that had the
     * patch before this choice existed keep the liquid glass they had. Decided on first run and
     * stored, so later updates and resetting don't flip it.
     */
    private static boolean solidByDefault() {
        Boolean solid = app.southstar21.extension.instagram.settings.Settings.decideOnce(
                "liquid_glass_solid_default", app.southstar21.extension.instagram.settings.Settings::freshInstall);
        return solid == null || solid;
    }

    /**
     * The southstar21 style is the default on fresh installs only: whoever had the patches before
     * keeps the bar they had, whether they ever touched the setting or not. Decided and stored like
     * {@link #solidByDefault}; off until it can be.
     */
    private static boolean southstar21ByDefault() {
        Boolean fresh = app.southstar21.extension.instagram.settings.Settings.decideOnce(
                "liquid_glass_southstar21_default", app.southstar21.extension.instagram.settings.Settings::freshInstall);
        return fresh != null && fresh;
    }

    /** On for fresh installs only, like {@link #southstar21ByDefault}: everyone else's reels stay as they are. */
    private static boolean reelsButtonsByDefault() {
        Boolean fresh = app.southstar21.extension.instagram.settings.Settings.decideOnce(
                "liquid_glass_reels_buttons_default", app.southstar21.extension.instagram.settings.Settings::freshInstall);
        return fresh != null && fresh;
    }

    static final BooleanSetting TILT_LIGHT = new BooleanSetting("liquid_glass_tilt_light",
            "Tilt light", "The glass catches the light as you tilt the phone.", false, false)
            .help("Like on iOS 26, a glint of light slides along the edge of the glass as you tilt the phone. It "
                    + "uses the motion sensor while the glass is on screen, which costs a little battery. Held at "
                    + "any angle, the glint slowly settles back to the top left.");
    static final String JELLY_HELP = "Glass moves like a soft jelly. The share menu and the comments come up with a "
            + "rounded edge, land softly and flatten, and get rounder on their way out. The bar gets smaller and larger "
            + "again with a soft wobble as you scroll. The header's round buttons grow out from behind their icons, and "
            + "give under a finger. The lens of the Reels seek bar stretches as you drag it. The bar's highlight and "
            + "changing tabs stay as they are. It's for Liquid Glass only. It rests while Android's animations are off "
            + "or battery saver is on.";
    static final BooleanSetting JELLY = new BooleanSetting("liquid_glass_jelly", "Jelly mode",
            "Glass sheets, buttons and the shrinking bar move like a soft jelly.", false, true)
            .badge("EXPERIMENTAL").help(JELLY_HELP);
    static final BooleanSetting GLASS_SHARE_MENU = new BooleanSetting("liquid_glass_share_menu",
            "Glass share menu", "The share sheet becomes a sheet of frosted glass, like on iOS 26.", false, true)
            .help("The menu that opens from the paper plane on a post or reel becomes a sheet of frosted "
                    + "glass with the feed blurred behind it, reaching down to the bottom of the screen. Its "
                    + "search field and the grey share buttons (Add to story, Copy link and the rest) get "
                    + "glass too. Other menus stay as they are. Takes effect the next time you open the menu.");
    static final BooleanSetting GLASS_COMMENTS = new BooleanSetting("liquid_glass_comments",
            "Glass comments", "The comments become a sheet of frosted glass, like the share menu.", false, false)
            .help("The comments that open from the speech bubble on a reel or a post become a sheet of "
                    + "frosted glass with the reel or the feed blurred behind it, reaching down to the bottom "
                    + "of the screen, like the share menu. The field you type a comment in gets glass too. "
                    + "Takes effect the next time you open the comments.");
    static final BooleanSetting GLASS_CHATS = new BooleanSetting("liquid_glass_chats",
            "Glass chats", "The top bar and the message bar of a chat become glass, with the messages under them.",
            false, false)
            .help("In a conversation, the bar at the top (back, name, call buttons) and the message bar at the "
                    + "bottom become iOS 26 style glass, and the messages scroll on underneath them. The "
                    + "look is the Header's, tuned in the Glass studio. On Instagram's newer chat screen the "
                    + "header and the message field float as pills of the navigation bar's glass instead, over "
                    + "a soft blur along the top and bottom. Takes effect the next time you open a chat.");
    static final BooleanSetting CHATS_BLUR = new BooleanSetting("liquid_glass_chats_blur",
            "Blur messages", "Frost the messages behind the bars, like the Home header. Off, the bars are "
            + "nearly solid.", false, true)
            .help("Off is the lightweight glass: a nearly solid tint with a rim and a light, which costs about "
                    + "what a plain bar does. "
                    + "On, the messages behind the bars are blurred too. That is redrawn only while the "
                    + "messages under the bars move: scrolling, a new message, the keyboard.");
    // Read once as the main activity starts, so a change takes a restart.
    static final BooleanSetting FROSTED_EDGES = new BooleanSetting("liquid_glass_frosted_edges",
            "Frosted screen edges", "Blurs the feed at the top and bottom of Home and Explore.", true,
            false)
            .help("Like the scroll edge effect on iOS 26: on Home and Explore the feed blurs and fades as it "
                    + "scrolls under the top of the screen and under the bar. Where the header glass or the "
                    + "Liquid Glass bar already blurs an edge, that edge is left to them. Takes effect after "
                    + "Instagram restarts.");
    static final BooleanSetting SWITCH_AFTER_GLIDE = new BooleanSetting("liquid_glass_switch_after_glide",
            "Switch after the glide", "A tapped tab opens once the selection has glided to it, so the "
            + "page switch doesn't stutter the glide.", false, true)
            .help("Instagram pauses for a moment while it builds the page you tapped. Normally that pause "
                    + "lands right as the selection starts gliding and makes it stutter. With this on, the "
                    + "selection glides over first and the page opens as it arrives, a fraction of a second "
                    + "later. Taps on the selected tab and long presses work as before.");
    static final BooleanSetting HAPTICS = new BooleanSetting("liquid_glass_haptics",
            "Haptics", "A tick when the selection glides over a tab.", false, true)
            .help("A light tick each time the selection glides over another tab while you drag it, and a "
                    + "firmer one as you let go. The southstar21 style ticks on every tab the selection "
                    + "glides over, also after a tap or a page swipe, and not as you let go.");

    public static final PatchSettings SETTINGS = new PatchSettings("liquid_glass",
            "Navigation bar",
            "A new tab bar: a solid pill, iOS 26 style Liquid Glass, or Material 3 Expressive.",
            LiquidGlassNavBarPatch::isIncluded,
            new SettingsGroup("Behavior", EXTEND_CONTENT.appliesWhen(LiquidGlassNavBarPatch::floats),
                    SOLID_REELS.shownWhen(EXTEND_CONTENT).appliesWhen(() -> SOLID.get() && floats()),
                    EXPRESSIVE_REELS.shownWhen(EXPRESSIVE), EXPRESSIVE_REELS_CENTER.shownWhen(EXPRESSIVE),
                    SOLID_FULL_SCREEN.shownWhen(SOLID)
                            .appliesWhen(() -> EXTEND_CONTENT.get() || !floats()), SHRINK_ON_SCROLL,
                    SCROLL_ACTION.shownWhen(SHRINK_ON_SCROLL),
                    HIDE_STATUS_BAR.shownWhen(SHRINK_ON_SCROLL)
                            .appliesWhen(() -> SCROLL_ACTION.get() == SCROLL_HIDE),
                    NavbarStyle.SHRUNK_SIZE.shownWhen(SHRINK_ON_SCROLL)
                            .appliesWhen(() -> SCROLL_ACTION.get() == SCROLL_SHRINK && !expressiveChosen()),
                    SWITCH_AFTER_GLIDE, HAPTICS, BLUR_VIDEOS))
            .header(NavbarPreview::styleCards)
            .heroes(LiveGlassHero::bar, "Solid, glass or Material 3 Expressive")
            .unlisted(SOLID, EXPRESSIVE)
            .customize("Customize solid bar", "Color, shape and selection, with a live preview.",
                    NavbarPreview::solidCustomizer,
                    new SettingsGroup("Bar", NavbarStyle.TINT, NavbarStyle.RIM, NavbarStyle.SHADOW),
                    new SettingsGroup("Shape", NavbarStyle.HEIGHT, NavbarStyle.SIDE_MARGIN,
                            NavbarStyle.BOTTOM_GAP, NavbarStyle.ROUNDNESS, NavbarStyle.TAB_INSET),
                    new SettingsGroup("Selection", NavbarStyle.SELECTION_SHADE, NavbarStyle.SELECTION_WIDTH,
                            NavbarStyle.SELECTION_INSET))
            // The glass and the Expressive bars each have a garage, opened from the card in the header.
            .studio("Garage",
                    (activity, focus, onClose, from) -> Garage.open(activity, null, onClose, focus),
                    new SettingsGroup("Style", "The southstar21 style moves differently: the bar shrinks back "
                            + "and leans under your finger and the selection becomes a drop of glass.",
                            SOUTHSTAR21_STYLE),
                    new SettingsGroup("Glass", "Refraction, Vibrancy, Clear edge, End glare and Tilt light "
                            + "need Android 13+, blur needs Android 12+.",
                            BLUR_RADIUS, REFRACTION, NavbarStyle.OPACITY, NavbarStyle.VIBRANCY,
                            NavbarStyle.EDGE_CLARITY, NavbarStyle.RIM, NavbarStyle.GLARE,
                            NavbarStyle.SHADOW, NavbarStyle.TINT, TILT_LIGHT),
                    new SettingsGroup("Shape", NavbarStyle.HEIGHT, NavbarStyle.SIDE_MARGIN,
                            NavbarStyle.BOTTOM_GAP, NavbarStyle.ROUNDNESS, NavbarStyle.TAB_INSET),
                    new SettingsGroup("Selection", "Edge colors need Android 13+.",
                            NavbarStyle.SELECTION_SHADE, NavbarStyle.SELECTION_WIDTH,
                            NavbarStyle.SELECTION_INSET, GLASSY_PILL, GLASS_WHILE_DRAGGING, EDGE_COLORS,
                            NavbarStyle.DROP_SIZE.shownWhen(SOUTHSTAR21_STYLE)),
                    new SettingsGroup("Expressive bar", EXPRESSIVE_BAR, EXPRESSIVE_NAMES, EXPRESSIVE_COLORS,
                            ExpressiveLook.FILL, ExpressiveLook.SHAPE, ExpressiveLook.SPIN, ExpressiveLook.CORNERS,
                            ExpressiveLook.SIZE, ExpressiveLook.SPREAD, ExpressiveLook.ICONS, ExpressiveLook.GAP,
                            ExpressiveLook.SHADOW, ExpressiveLook.BOUNCE, ExpressiveLook.SPEED, ExpressiveLook.GLOW,
                            ExpressiveLook.EDGES))
            // The solid bar's page when it's chosen; the glass and the Expressive bars have their garages.
            .chooseCustomize(() -> SOLID.get() && !EXPRESSIVE.get() ? 0 : -1)
            .demos(NavbarPreview::demo)
            .icon(Icons.Glyph.GLASS, SystemColors.INDIGO)
            .about("Turns the bottom tab bar into a pill floating over the page, in one of three styles. Solid "
                    + "is a plain bar in the material color, by far the lightest on the phone and the one to pick "
                    + "on an older phone. Liquid Glass is the "
                    + "iOS 26 look: what scrolls behind it is blurred and bent at the edges and the selected "
                    + "tab sits in a glass droplet you can drag along the bar (blur needs Android 12, "
                    + "refraction Android 13). Material 3 Expressive is Google's newest look, with five bars "
                    + "to pick from. All of them can get out of the way while you scroll down.",
                    "It's a look, and doesn't change how anything works.");

    /**
     * The glass beyond the tab bar: the header, Reels and the sheets. Its own entry in the menu, but
     * part of the same patch, and it works together with the navigation bar.
     */
    public static final PatchSettings EFFECTS = new PatchSettings("glass_effects",
            "Liquid Glass",
            "iOS 26 style glass on the header, Reels, the share menu, comments and chats.",
            LiquidGlassNavBarPatch::isIncluded,
            new SettingsGroup("Motion", JELLY),
            new SettingsGroup("Header", "Works together with the navigation bar, which needs to be on.",
                    HEADER_BLUR, GLASS_HEADER_BUTTONS.shownWhen(HEADER_BLUR),
                    WHITE_HEADER_TITLE.shownWhen(HEADER_BLUR)),
            new SettingsGroup("Reels", REELS_BLUR, REELS_FROSTED_STRIP.shownWhen(REELS_BLUR),
                    REELS_FULL_SCREEN.shownWhen(REELS_BLUR),
                    REELS_CLEAR_GLASS.shownWhen(REELS_BLUR), REELS_LIGHT_BAR, REELS_GLASS_SEEK.shownWhen(REELS_BLUR),
                    REELS_SEEK_HAPTICS.shownWhen(REELS_GLASS_SEEK),
                    REELS_SEEK_ALWAYS,
                    REELS_GLASS_BUTTONS.shownWhen(REELS_BLUR)),
            new SettingsGroup("Screen edges", FROSTED_EDGES),
            new SettingsGroup("Sheets", GLASS_SHARE_MENU, GLASS_COMMENTS),
            new SettingsGroup("Chats", GLASS_CHATS, CHATS_BLUR.shownWhen(GLASS_CHATS)))
            // Its page is the Glass studio: the feel every part shares, then each part's own page.
            // Liquid Glass is also the name of a style; this is the glass's own page, whatever the style.
            .pageTitled("Glass settings")
            .studio("Glass settings", GlassStudio::open,
                    new SettingsGroup("Feel", GlassLook.FROST, GlassLook.MILK, GlassLook.RIM),
                    new SettingsGroup("Header", GlassLook.HEADER_REACH, GlassLook.EDGE_ONLY,
                            GlassLook.THIN_TOP_EDGE),
                    new SettingsGroup("Reels", GlassLook.REELS_STRIP),
                    new SettingsGroup("Sheets", GlassLook.SHARE_ROUND, GlassLook.SHARE_BUTTONS,
                            GlassLook.COMMENTS_ROUND, GlassLook.COMMENTS_FIELD))
            .opensStudio()
            // Each part's own glass: only the studio shows it, but a reset clears it too.
            .unlisted(GlassLook.partSettings())
            .unlisted(InstagramStyle.picks())
            .demos(NavbarPreview::demo)
            .icon(Icons.Glyph.DROP, 0xFF32ADE6)
            .about("Brings iOS 26's glass to more of Instagram. On Home and Explore the feed runs on under the "
                    + "header and the status bar and is blurred towards the top of the screen, and the "
                    + "header's buttons get round pieces of glass once you scroll. On Reels each reel runs "
                    + "behind the bar with a frosted strip under its caption that scrolls with it, filling "
                    + "the screen up behind the status bar, and the bar turns to clearer glass. The share "
                    + "menu, and if you like the comments, become "
                    + "sheets of frosted glass. In a chat, the top bar and the message bar can be glass too.",
                    "It's a look, like the navigation bar's. It doesn't change how anything works.");

    static {
        // Instagram checks these switches as it starts, so this runs once then, glass on or off.
        GlassPresets.watchOwned();
    }

    /** Whether a motion of the glass starting now is Jelly mode's (see {@link Jelly#allowed}). */
    static boolean jelly(android.content.Context context) {
        return JELLY.get() && Jelly.allowed(context, true);
    }

    /** Whether one of the {@link #EFFECTS} is switched on, with the entry itself on. */
    static boolean effect(BooleanSetting setting) {
        return EFFECTS.isActive() && setting.get();
    }

    /** Whether Glass chats is set to be on (the other glass on, and its switch). */
    public static boolean glassChatsChosen() {
        return effect(GLASS_CHATS);
    }

    /** Whether Frosted screen edges is set to be on (the other glass on, and its switch). */
    public static boolean frostedEdgesChosen() {
        return effect(FROSTED_EDGES);
    }

    /** Whether the Header glass, or Frosted screen edges in its place, is set to blur Home's top. */
    public static boolean headerGlassChosen() {
        return SETTINGS.isActive() && effect(HEADER_BLUR) || frostedEdgesChosen();
    }

    /** Whether the buttons in Home's header are set to stand on our glass or shapes. */
    public static boolean headerButtonsChosen() {
        return SETTINGS.isActive() && effect(HEADER_BLUR) && GLASS_HEADER_BUTTONS.get()
                || InstagramStyle.expressive(InstagramStyle.HEADER);
    }

    /** Whether the share menu or the comments are set to be our glass or Material 3 Expressive. */
    public static boolean sheetsChosen() {
        return effect(GLASS_SHARE_MENU) || effect(GLASS_COMMENTS)
                || InstagramStyle.expressive(InstagramStyle.SHARE) || InstagramStyle.expressive(InstagramStyle.COMMENTS);
    }

    /** HushGram's glass sheets show alone. */
    static boolean sheetsYield() {
        return app.southstar21.extension.instagram.compat.Yields.yields(
                app.southstar21.extension.instagram.compat.Yields.Part.SHEETS);
    }

    /** Whether the floating bar is set to be on, in any style. */
    public static boolean barChosen() {
        return SETTINGS.isActive();
    }

    /**
     * Whether the floating bar is on this launch, in any style: set to be, and not standing down for
     * HushGram's Glass tab bar, whose height and ours keep pushing each other up (see {@link Yields}).
     */
    public static boolean barActive() {
        return SETTINGS.isActive() && !Yields.yields(Yields.Part.BAR);
    }

    /**
     * Whether Reels run behind the bar with the frosted strip and the zoom: the glass bar,
     * Reels glass and Blur videos all on, on Android 12+ (what {@link ReelsBlur} needs).
     */
    public static boolean reelsBlurActive() {
        return barActive() && !solidNow() && effect(REELS_BLUR) && BLUR_VIDEOS.get()
                && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S;
    }

    /**
     * Whether videos play in Instagram's TextureView player (see {@link #useSurfaceView}): the
     * liquid glass bar with Blur videos on.
     */
    public static boolean blurVideosActive() {
        return barActive() && BLUR_VIDEOS.get() && !solidNow();
    }

    /**
     * Whether Full screen Reels is set for the bar in use, Solid or Expressive. A floating bar
     * needs the pages to run on behind it; the docked one sits under the reel.
     */
    static boolean solidFullScreenSet() {
        // Also while the glass bar is drawn Solid for HushGram's frosted edges: its Reels glass is off then.
        return solidNow() && SOLID_FULL_SCREEN.get() && (EXTEND_CONTENT.get() || !floats());
    }

    private static boolean fullScreenVideosWanted() {
        return barActive() && solidFullScreenSet()
                && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S;
    }

    /** Whether videos have played in the TextureView player since Instagram started, or null before that's known. */
    private static Boolean startedWithTextures;

    /**
     * Whether Reels fill the screen with a Solid or Expressive bar now. The video behind the status bar is
     * a copy, and only the TextureView player can be copied: players made before the setting was
     * turned on are the other kind, so it waits for Instagram to restart.
     */
    public static boolean solidFullScreen() {
        boolean wanted = fullScreenVideosWanted();
        if (startedWithTextures == null) {
            if (app.southstar21.extension.instagram.settings.Settings.preferencesOrNull() == null) return false;
            startedWithTextures = wanted || blurVideosActive();
        }
        return wanted && startedWithTextures;
    }

    /** Full screen Reels with a Solid or Expressive bar, which keeping HushGram's side turns off. */
    public static BooleanSetting solidFullScreenSwitch() {
        return SOLID_FULL_SCREEN;
    }

    /** Reels glass, which keeping HushGram's Show the whole reel turns off (see compat.Overlaps). */
    public static BooleanSetting reelsBlurSwitch() {
        return REELS_BLUR;
    }

    /** Blur videos behind the bar, which keeping HushGram's frame rate matching turns off. */
    public static BooleanSetting blurVideosSwitch() {
        return BLUR_VIDEOS;
    }

    /** Whether the bar is set to Solid. */
    public static boolean solidChosen() {
        return SOLID.get();
    }

    /**
     * Whether the bar is drawn Solid this launch: chosen, or its glass standing down for HushGram's
     * frosted edges, which crash Instagram next to it (see {@link Yields}).
     */
    static boolean solidNow() {
        return SOLID.get() || Yields.yields(Yields.Part.GLASS_BAR);
    }

    /** The patch makes this return true, so the menu only shows patches that were applied. */
    @SuppressWarnings("unused")
    public static boolean isIncluded() {
        return false;
    }

    // The three methods below are overwritten by the patch with the chosen option values,
    // which become the defaults of the settings above: a value already changed in the app stays.

    public static int blurRadiusDp() {
        return 4;
    }

    public static int refractionPercent() {
        return 60;
    }

    public static boolean extendContentBehindBar() {
        return true;
    }

    /**
     * Called by the patch with the video player's answer to "play in a SurfaceView?". A
     * SurfaceView is a layer of its own the glass can't record, so with Blur videos on this says
     * no and Instagram uses its TextureView player, which draws with the rest of the app.
     */
    @SuppressWarnings("unused")
    public static boolean useSurfaceView(boolean original) {
        try {
            // A solid bar can't see videos anyway: keep Instagram's lighter SurfaceView player.
            // Full screen Reels do copy them, behind the status bar.
            if (original && (blurVideosActive() || solidFullScreen())) return false;
        } catch (Throwable t) {
            Log.e(TAG, "SurfaceView check failed", t);
        }
        return original;
    }

    /**
     * Called by the patch as a Reels viewer (the Reels tab, or a reel opened from a post, a profile
     * or Explore) creates its view, so the Reels full screen can find it without looking for it.
     */
    @SuppressWarnings("unused")
    public static void onReelsViewerCreated(View view) {
        try {
            if (view != null && barActive()) ReelsBlur.viewerCreated(view);
        } catch (Throwable t) {
            Log.e(TAG, "Reels viewer hook failed", t);
        }
    }

    /**
     * Called by the patch as Instagram sets the margin above the navigation bar on one of its
     * containers, with the margin it sets: the one to set instead. The gap a full screen reel
     * has taken stays taken (see {@link LiquidGlassController#keepsGap}); anything else is
     * Instagram's.
     */
    @SuppressWarnings("unused")
    public static int navigationGap(View view, int margin) {
        instagramGap = margin;
        try {
            if (view != null && LiquidGlassController.keepsGap(view, margin)) return 0;
        } catch (Throwable t) {
            Log.e(TAG, "Navigation gap hook failed", t);
        }
        return margin;
    }

    /**
     * Called by the patch when Instagram looks up its own scroll behavior for the tab bar, which
     * some accounts get from the server: scrolling collapses the bar to the selected tab, at the
     * left. False while the floating bar is on: Instagram then finds none, and the bar only does
     * what its own When scrolling setting says, instead of being dragged off to the side.
     */
    @SuppressWarnings("unused")
    public static boolean instagramTabBarScrolls() {
        try {
            return !barActive();
        } catch (Throwable t) {
            Log.e(TAG, "Tab bar scroll behavior check failed", t);
            return true;
        }
    }

    /** Instagram's margin from the last {@link #navigationGap} call. Main thread only. */
    private static int instagramGap;

    /**
     * Called by the patch right after each margin is set: Instagram's own margin, put back in the
     * register it shares with the containers set after this one.
     */
    @SuppressWarnings("unused")
    public static int navigationGapMargin() {
        return instagramGap;
    }

    /** Called by {@link InstagramHooks} when the navigation bar or the other glass is switched on. */
    public static void onMainActivityReady(Activity activity) {
        // Glass a look turned on stops being the look's once you change it by hand.
        GlassPresets.watchOwned();
        try {
            if ((EFFECTS.isActive() || SETTINGS.isActive()) && !sheetsYield()) ShareSheetGlass.watch(activity);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to watch for the share sheet", t);
        }
        try {
            FrostedEdges.watch(activity);
        } catch (Throwable t) {
            Log.e(TAG, "Frosted edges couldn't start", t);
        }
        try {
            // Chats open in ModalActivity: this registers for that one whatever the settings (it's
            // cheap), and the setting is checked each time one comes up.
            ChatGlass.watch(activity);
        } catch (Throwable t) {
            Log.e(TAG, "Chat glass couldn't start watching", t);
        }
        try {
            // A reel opened from a chat shows in a modal activity: its Reels glass and sheets.
            ModalReels.watch(activity);
        } catch (Throwable t) {
            Log.e(TAG, "Couldn't start watching chats' reels", t);
        }
        if (!SETTINGS.isActive()) return;
        try {
            // Whatever the style: it can change while Instagram runs.
            ExpressiveScreen.watch(activity);
        } catch (Throwable t) {
            Log.e(TAG, "Expressive buttons couldn't start", t);
        }
        if (barActive()) installTabBar(activity);
    }

    /**
     * Installs on the tab bar before Instagram draws it, so its own bar never shows at launch
     * (issue #14). Called when the main activity starts: its layout is set, but the tab bar may
     * still be on its way, so each frame looks for it until it's there. The frame it turns up in
     * is skipped and drawn again with the pill's layout. {@link #onMainActivityReady} stays as
     * the fallback.
     */
    public static void installBeforeFirstDraw(Activity activity) {
        // Looked up once: until the bar turns up (the whole login screen, say) this runs every frame.
        int barId = IgIds.find(activity, "tab_bar");
        if (barId == 0) return;
        View decor = activity.getWindow().getDecorView();
        decor.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                try {
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        decor.getViewTreeObserver().removeOnPreDrawListener(this);
                        return true;
                    }
                    View bar = activity.findViewById(barId);
                    if (bar == null) return true;
                    decor.getViewTreeObserver().removeOnPreDrawListener(this);
                    if (installed.contains(bar)) return true;
                    // Skip this frame only if the pill went in: it still has the stock layout.
                    return !installTabBar(activity);
                } catch (Throwable t) {
                    decor.getViewTreeObserver().removeOnPreDrawListener(this);
                    Log.e(TAG, "Early tab bar install failed", t);
                    return true;
                }
            }
        });
    }

    /** @return whether the glass was installed now (false if it already was, or failed) */
    private static boolean installTabBar(Activity activity) {
        try {
            View bar = findView(activity, "tab_bar");
            if (!(bar instanceof ViewGroup) || installed.contains(bar)) return false;
            if (!(bar.getParent() instanceof ViewGroup)) return false;

            LiquidGlassController controller = new LiquidGlassController(
                    (ViewGroup) bar,
                    findView(activity, "tab_bar_shadow"),
                    EXTEND_CONTENT.get()
            );
            controller.install();
            installed.add(bar);
            return true;
        } catch (Throwable t) {
            // Never take the app down over a cosmetic patch.
            Log.e(TAG, "Failed to install liquid glass tab bar", t);
            return false;
        }
    }

    /** What decides how a reel sits behind the bar, for a bug report about either page. */
    public static Setting[] reelsSettings() {
        return new Setting[]{REELS_BLUR, REELS_FULL_SCREEN, BLUR_VIDEOS, EXTEND_CONTENT};
    }

    static View findView(Activity activity, String name) {
        int id = IgIds.find(activity, name);
        return id == 0 ? null : activity.findViewById(id);
    }

    /**
     * The settings menu covers Instagram completely ({@code true}) or is about to show it again
     * ({@code false}): Instagram's bar stops redrawing its glass meanwhile. {@code cover} is a view
     * of the menu's: the pause lasts only while it is attached and shown, and only for the bar of
     * its own activity, so a menu torn down without closing (its activity recreated) can't leave
     * the bar stopped.
     */
    public static void pauseBar(View cover, boolean pause) {
        LiquidGlassController.pauseReal(cover, pause);
    }

    /**
     * A sheet ({@code card}) has landed over the windows below it: the live bar previews it hides
     * completely stop until {@link #uncoverStages}, which takes what this returns.
     */
    public static Object coverStagesUnder(View card) {
        return NavbarPreview.coverUnder(card);
    }

    /** What {@link #coverStagesUnder} covered can be seen again (or is about to be). */
    public static void uncoverStages(Object covered) {
        NavbarPreview.uncover(covered);
    }

    /** Whether Instagram drew a frame while its bar was paused: a picture of it is stale until it draws again. */
    public static boolean barDrewWhilePaused() {
        return LiquidGlassController.drewWhilePaused();
    }
}
