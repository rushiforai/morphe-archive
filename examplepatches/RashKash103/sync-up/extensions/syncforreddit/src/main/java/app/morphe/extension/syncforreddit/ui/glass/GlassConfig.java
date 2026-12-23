package app.morphe.extension.syncforreddit.ui.glass;

import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * Every choice the glass look offers, read once and again whenever one of them changes, since
 * the look is drawn on every frame and a settings read per row per frame adds up.
 *
 * <p>Each list's values are words rather than numbers, so a value left behind by a later build
 * that this one does not know falls back to the default rather than being misread.
 */
public final class GlassConfig {
    static final String PREFIX = "sync_up_look";

    /** @return Whether the glass look is in this build and is the style chosen. */
    public static boolean styled() {
        return GlassLook.isWatching() && on;
    }

    /** Which style the app is drawn in: Sync's own, or glass. */
    public static final String STYLE = "sync_up_style";
    public static final String STOCK = "stock";
    public static final String GLASS = "glass";

    /** The whole look, and each part of it. */
    static boolean on;
    static boolean feed;
    static boolean comments;
    /** One pane per thread with etched lines between comments, rather than one per comment. */
    static boolean threadPanes;
    static boolean header;
    static boolean settings;
    static boolean media;
    static boolean sheets;
    /** Whether a sheet from the foot of the screen runs along it, rather than floating. */
    static boolean sheetsAlongTheBottom;
    static boolean composers;
    static boolean dialogs;

    /** The glass itself. */
    static float cornerDp;
    static int lightFill;
    static int darkFill;
    /** The viewer's panes, or nothing where only their buttons are kept. */
    static int mediaFill;
    static boolean edge;
    static boolean frosted;
    static float sideDp;
    static float gapDp;
    static float commentGapDp;

    /** The wash's strength, from 0 to 100, as each of its presets has it. */
    static final int[] WASH_PRESETS = {0, 15, 30, 55, 85};
    static final String[] WASH_NAMES = {"Off", "Faint", "Subtle", "Medium", "Vivid"};

    /** @return Where a wash chosen from the old list sits on the scale. */
    private static int washFrom(String old) {
        switch (old) {
            case "off": return 0;
            case "medium": return 55;
            case "vivid": return 85;
            default: return 30;
        }
    }

    /** @return The wash's strength, from 0 to 100. */
    static int washAmount() {
        return SyncUpSettings.count(PREFIX + "_wash_amount", washFrom(
                SyncUpSettings.word(PREFIX + "_wash", "subtle")));
    }

    /** The wash behind it. */
    static int washLight;
    static int washDark;
    /** 0 where the wash follows the theme's accent. */
    static int hue;

    /** Movement. */
    static boolean motion;
    static boolean arrive;
    static String arrival;
    static float speed;
    static boolean press;
    static boolean waves;
    /** Whether the wash drifts as the phone is tilted. Off unless chosen. */
    static boolean tilt;
    static boolean morphs;
    static float pressedScale;

    /** Bumped on every change, so anything already drawn can tell it is out of date. */
    static int generation;

    @Nullable
    private static SharedPreferences listeningTo;

    private GlassConfig() {}

    static {
        read();
    }

    /** Reads every choice again, and starts listening for the next change where it is not. */
    static void read() {
        // The style chosen on the Style page. A copy set up while the glass look was a switch
        // of its own has that written down once as the style, so the page says what is drawn.
        // The Style row has no default of its own, since one would be written the first time
        // the page is opened, before this has run; it is written here instead.
        String style = SyncUpSettings.word(STYLE, "");
        if (style == null || style.isEmpty()) {
            style = SyncUpSettings.flag(PREFIX + "_glass", false) ? GLASS : STOCK;
            SyncUpSettings.store().edit().putString(STYLE, style).apply();
        }
        on = GLASS.equals(style);
        feed = SyncUpSettings.flag(PREFIX + "_feed", true);
        comments = SyncUpSettings.flag(PREFIX + "_comments", true);
        threadPanes = !"comment".equals(SyncUpSettings.word(PREFIX + "_comment_panes", "thread"));
        header = SyncUpSettings.flag(PREFIX + "_header", true);
        settings = SyncUpSettings.flag(PREFIX + "_settings", true);
        media = SyncUpSettings.flag(PREFIX + "_media", true);
        sheets = SyncUpSettings.flag(PREFIX + "_sheets", true);
        sheetsAlongTheBottom = "bottom".equals(SyncUpSettings.word(PREFIX + "_sheet_position", "float"));
        composers = SyncUpSettings.flag(PREFIX + "_writing", true);
        dialogs = SyncUpSettings.flag(PREFIX + "_dialogs", true);

        switch (SyncUpSettings.word(PREFIX + "_corners", "medium")) {
            case "square": cornerDp = 4; break;
            case "small": cornerDp = 10; break;
            case "large": cornerDp = 22; break;
            case "extra_large": cornerDp = 30; break;
            default: cornerDp = 16;
        }
        switch (SyncUpSettings.word(PREFIX + "_opacity", "medium")) {
            case "light": lightFill = 0x40FFFFFF; break;
            case "strong": lightFill = 0xEBFFFFFF; break;
            default: lightFill = 0x9EFFFFFF;
        }
        // Its own choice, and dimmer by default: white over a dark wash reads far brighter than
        // the same share of white over a light one.
        switch (SyncUpSettings.word(PREFIX + "_dark_opacity", "dim")) {
            case "dimmest": darkFill = 0x05FFFFFF; break;
            case "balanced": darkFill = 0x2EFFFFFF; break;
            case "bright": darkFill = 0x52FFFFFF; break;
            default: darkFill = 0x14FFFFFF;
        }
        // Buttons only unless chosen, which is nearest to Sync's own viewer.
        switch (SyncUpSettings.word(PREFIX + "_media_panes", "none")) {
            case "solid": mediaFill = 0xD91C1C1E; break;
            case "glass": mediaFill = 0x661C1C1E; break;
            case "clear": mediaFill = 0x2E1C1C1E; break;
            default: mediaFill = 0;
        }
        edge = SyncUpSettings.flag(PREFIX + "_edge", true);
        frosted = SyncUpSettings.flag(PREFIX + "_frosted", false);
        switch (SyncUpSettings.word(PREFIX + "_spacing", "normal")) {
            case "tight": sideDp = 6; gapDp = 3; commentGapDp = 1; break;
            case "roomy": sideDp = 18; gapDp = 10; commentGapDp = 4; break;
            default: sideDp = 12; gapDp = 6; commentGapDp = 2;
        }

        // How strong the wash is, from nothing to vivid, as a share. A wash chosen before the
        // scale existed is carried across to the nearest of its presets.
        int amount = SyncUpSettings.count(PREFIX + "_wash_amount", washFrom(
                SyncUpSettings.word(PREFIX + "_wash", "subtle")));
        washLight = Math.round(Math.max(0, Math.min(100, amount)) * 1.4f);
        washDark = Math.round(Math.max(0, Math.min(100, amount)) * 1.3f);
        // Chosen on a color row of Sync's own, eyedropper and presets and all; 0 is the accent.
        hue = app.morphe.extension.syncforreddit.ui.theme.ThemeColours.wash();

        motion = SyncUpSettings.flag(PREFIX + "_motion", true);
        arrive = SyncUpSettings.flag(PREFIX + "_arrive", true);
        arrival = SyncUpSettings.word(PREFIX + "_arrival", "rise_scale");
        switch (SyncUpSettings.word(PREFIX + "_speed", "normal")) {
            case "slow": speed = 1.6f; break;
            case "fast": speed = 0.6f; break;
            default: speed = 1f;
        }
        press = SyncUpSettings.flag(PREFIX + "_press", true);
        waves = SyncUpSettings.flag(PREFIX + "_waves", true);
        tilt = SyncUpSettings.flag(PREFIX + "_tilt", false);
        morphs = SyncUpSettings.flag(PREFIX + "_morphs", true);
        switch (SyncUpSettings.word(PREFIX + "_depth", "normal")) {
            case "subtle": pressedScale = 0.98f; break;
            case "deep": pressedScale = 0.92f; break;
            default: pressedScale = 0.96f;
        }
        generation++;
        listen();
        try {
            GlassLook.settingsChanged();
        } catch (Throwable ignored) {
            // Nothing in front yet.
        }
        // The colors page's preview shows the glass at the opacity chosen beneath it.
        try {
            app.morphe.extension.syncforreddit.ui.theme.PanePreview.redrawGlass();
        } catch (Throwable ignored) {
            // Nothing is open to redraw.
        }
    }

    private static void listen() {
        SharedPreferences store = SyncUpSettings.store();
        if (store == null || store == listeningTo) {
            return;
        }
        listeningTo = store;
        SyncUpSettings.whenChanged(PREFIX, GlassConfig::read);
        SyncUpSettings.whenChanged(STYLE, GlassConfig::read);
        // The wash's color is kept with the theme's, under a key of its own.
        SyncUpSettings.whenChanged(
                app.morphe.extension.syncforreddit.ui.theme.ThemeColours.WASH, GlassConfig::read);
    }

    /** The radius for an inner shape: a picture's corners, a small chip. */
    static float innerDp() {
        return Math.max(4f, cornerDp * 0.6f);
    }
}
