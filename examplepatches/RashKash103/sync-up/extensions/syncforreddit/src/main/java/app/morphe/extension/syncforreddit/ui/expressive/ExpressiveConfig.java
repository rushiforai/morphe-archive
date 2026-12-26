package app.morphe.extension.syncforreddit.ui.expressive;

import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * Every choice the Expressive style offers, read once and again whenever one changes, since the
 * style is asked on every frame.
 *
 * <p>Expressive is Stock with Material 3 Expressive's shapes, sizes, colors, and motion: nothing
 * is see-through, nothing is replaced, and each part can be turned off on its page.
 */
public final class ExpressiveConfig {
    /** Every key of the style's own begins with this, which no other patch's does. */
    public static final String PREFIX = "sync_up_expressive";
    public static final String STYLE = "sync_up_style";
    public static final String EXPRESSIVE = "expressive";

    /** @return Whether the Expressive style is in this build and is the style chosen. */
    public static boolean styled() {
        return ExpressiveLook.isWatching() && on;
    }

    static volatile boolean on;

    /** @return Whether Expressive's tonal colors answer for what is left on Auto. */
    public static boolean colorsOn() {
        return styled() && colors;
    }

    /** @return Whether Expressive draws the bottom bar and the side bar. */
    public static boolean barOn() {
        return styled() && bar;
    }

    /** Each part, on unless turned off. */
    /** Material's tonal colors for every color left on Auto in Theme management. */
    static boolean colors;
    /** The status bar's strip and the navigation bar in the page's surface colors. */
    static boolean appBars;
    static boolean bar;
    static boolean fab;
    static boolean fabMenu;
    static boolean fabMenuOnTap;
    /** Each of Sync's views drawn the Expressive way, where its own switch is on. */
    static boolean viewList;
    static boolean viewCompact;
    static boolean viewSmallerCards;
    static boolean viewSmallCards;
    static boolean viewCards;
    static boolean viewSlides;
    /** Slides as rounded cards set in from the edges (issue #88). */
    static boolean roundSlides;
    /** The subreddit banner set in from the edges and rounded (issue #88). */
    static boolean roundBanner;
    /** The video's position drawn as a wave (issue #88). */
    static boolean wavySeek;
    /** The post at the head of a thread, drawn with the same controls. */
    static boolean threadPost;
    /** A thread's comments as a segmented group, and a comment's actions as a toolbar. */
    static boolean comments;
    static boolean steppedReplies;
    static boolean joinedReplies;
    /** Each message in the inbox as a rounded card. */
    static boolean inbox;
    /** The composer's fields and switches as groups, its formatting buttons a toolbar. */
    static boolean writing;
    /**
     * Menus as dropdowns: a setting of its own on the Style page, read in any style, which
     * Expressive holds on through its locks. It used to be Expressive's own switch.
     */
    public static final String DROPDOWNS = "sync_up_menus_dropdowns";

    /** Whether a menu or a sort drops down from the button pressed, in whichever style. */
    static boolean dropdowns() {
        return app.morphe.extension.syncforreddit.settings.SyncUpSettings.flag(DROPDOWNS, false);
    }
    static boolean press;
    static boolean votes;

    /** @return Whether the post's vote buttons are drawn as Expressive's connected halves. */
    public static boolean votesOn() {
        return styled() && votes;
    }
    static boolean sheets;
    /** More actions' three-dot menu as a sheet of switches with the actions to drag in order. */
    static boolean actionsEditor;
    static boolean dialogs;
    static boolean settings;
    static boolean loading;
    static boolean type;
    static boolean panes;

    /** Each further part, also on unless turned off. */
    static boolean wideItems;
    static boolean splitSort;
    static boolean wavy;
    static boolean viewer;
    static boolean shapes;

    /** The floating bar's colors: false for the surface, true for the vibrant primary. */
    static boolean vibrant;
    /** The floating button's color: primary, secondary, or tertiary. */
    static String fabColor;
    /**
     * How alike a post's controls are from one view to the next: Sync draws a slide's votes and
     * comment count with other icons, colors, and type than a card's. {@code all} matches all
     * three, {@code icons} the icons alone, and {@code off} leaves each view as Sync draws it.
     */
    static String matching;

    /** @return Whether every view wears the same vote and comment icons. */
    static boolean matchIcons() {
        return !"off".equals(matching);
    }

    /** @return Whether every view's controls share their colors and type as well. */
    static boolean matchLook() {
        return "all".equals(matching);
    }
    /** The floating button's size: 56dp, or 80dp where medium. */
    static boolean fabMedium;

    /** Bumped on every change, so anything already drawn can tell it is out of date. */
    static int generation;

    @Nullable
    private static SharedPreferences listeningTo;

    private ExpressiveConfig() {}

    static {
        read();
    }

    /** Reads every choice again, and starts listening for the next change where it is not. */
    static void read() {
        String style = SyncUpSettings.word(STYLE, "");
        on = EXPRESSIVE.equals(style);
        colors = flag("colors", true);
        appBars = flag("app_bars", true);
        bar = flag("bar", true);
        fab = flag("fab", true);
        fabMenu = flag("fab_menu", true);
        fabMenuOnTap = flag("fab_menu_on_tap", true);
        viewList = flag("view_list", true);
        viewCompact = flag("view_compact", true);
        viewSmallerCards = flag("view_smaller_cards", true);
        viewSmallCards = flag("view_small_cards", true);
        viewCards = flag("view_cards", true);
        viewSlides = flag("view_slides", true);
        roundSlides = flag("round_slides", true);
        roundBanner = flag("round_banner", true);
        wavySeek = flag("wavy_seek", false);
        threadPost = flag("thread_post", true);
        comments = flag("comments", true);
        steppedReplies = flag("stepped_replies", true);
        joinedReplies = flag("joined_replies", false);
        inbox = flag("inbox", true);
        writing = flag("writing", true);
        press = flag("press", true);
        votes = flag("votes", true);
        sheets = flag("sheets", true);
        actionsEditor = flag("actions_editor", true);
        dialogs = flag("dialogs", true);
        settings = flag("settings", true);
        loading = flag("loading", true);
        type = flag("type", true);
        panes = flag("panes", true);
        wideItems = flag("wide_items", true);
        splitSort = flag("split_sort", true);
        wavy = flag("wavy", true);
        viewer = flag("viewer", true);
        shapes = flag("shapes", true);
        vibrant = "vibrant".equals(SyncUpSettings.word(PREFIX + "_toolbar", "standard"));
        fabColor = SyncUpSettings.word(PREFIX + "_fab_color", "primary");
        matching = SyncUpSettings.word(PREFIX + "_matching", "all");
        fabMedium = "medium".equals(SyncUpSettings.word(PREFIX + "_fab_size", "standard"));
        generation++;
        listen();
        try {
            app.morphe.extension.syncforreddit.ui.theme.ThemeColours.forget();
        } catch (Throwable ignored) {
            // Nothing read yet.
        }
        ExpressiveLook.settingsChanged();
    }

    private static boolean flag(String part, boolean fallback) {
        return SyncUpSettings.flag(PREFIX + "_" + part, fallback);
    }

    private static void listen() {
        SharedPreferences store = SyncUpSettings.store();
        if (store == null || store == listeningTo || !SyncUpSettings.ready()) {
            return;
        }
        listeningTo = store;
        SyncUpSettings.whenChanged(PREFIX, ExpressiveConfig::read);
        SyncUpSettings.whenChanged(STYLE, ExpressiveConfig::read);
    }

    /** Starts listening once there are settings to listen to, or another account's. */
    static void follow() {
        SharedPreferences store = SyncUpSettings.store();
        if (store != null && store != listeningTo && SyncUpSettings.ready()) read();
    }
}
