package io.github.sabopura.violatv.appearance;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.res.Resources;
import android.content.res.loader.ResourcesLoader;
import android.content.res.loader.ResourcesProvider;
import android.os.ParcelFileDescriptor;
import android.os.Process;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature interface.nocturne, the Nocturne look (decided 2026-11-28): the stage (the stream) alone is lit, and
 * quiet ink colours hold everything around it. Twitch's Android screens take their colours from named colour
 * resources with a dark mode version (background_body, text_base, text_link, ...) and their type from named font
 * resources (roobert_*), in layouts, styles and code alike. While the switch is on when the app starts, a small
 * resource table gives those names Nocturne's values: the ink scale and one lilac accent in dark mode, its day
 * scale in light mode, Inter (which Twitch ships) for Roobert. Android's ResourcesLoader lays it over the app's
 * resources, and every screen made afterwards reads it; with the switch off nothing is laid over, so Twitch is as
 * it was. A name Twitch drops is left out. Screens drawn by React Native read neither: ReactNativeColors gives them
 * Nocturne's colours, and their type stays Twitch's.
 */
// Twitch 32.2.0 needs Android 12 (API 32), and ResourcesLoader came with Android 11.
@SuppressLint("NewApi")
public final class Nocturne {
    private static final int FEATURE = Features.INTERFACE_NOCTURNE;
    /** The names of the table's files in the app's cache. */
    private static final String PREFIX = "violatv-nocturne-";

    /** The night scale: the screen, the surfaces above it, the thin line, three texts, the accent and its text. */
    public static final int BG = 0xFF0C0B11;
    public static final int CHAT_VEIL = 0xD9000000 | BG & 0xFFFFFF;
    public static final int S1 = 0xFF17161D;
    public static final int S2 = 0xFF222028;
    public static final int LINE = 0xFF2A2930;
    public static final int TX1 = 0xFFEDECF1;
    public static final int TX2 = 0xFFB6B4BE;
    public static final int TX3 = 0xFFA09FA8;
    public static final int ACC = 0xFFB3A3F7;
    public static final int ACC_TX = 0xFF161323;
    /** The accent pressed (8% darker in OKLCH), and the track of a switch that is on (the accent 35% over the screen). */
    static final int ACC_PRESSED = 0xFF9A8ADC;
    static final int TRACK = 0xFF3F3A57;
    /**
     * The accent deepened (OKLCH 0.58, 0.14, 292) for the fills Twitch puts white on (a callout, the Log In circle):
     * white reads on it at 4.5:1, and it stands from the screen at 4.3:1, as Twitch's purple does.
     */
    static final int DEEP = 0xFF7D68C5;
    /** A message picked in chat: the accent 10% over the screen. */
    static final int SELECTED = 0xFF1D1A28;

    /** Background of the current destination, shared by the actual tabs and their settings preview. */
    public static final int TAB = 0xFF2E2842;
    public static final int DAY_TAB = 0xFFE5DEFC;
    public static final int TAB_EDGE = 0xFF484164;
    public static final int DAY_TAB_EDGE = 0xFFC8B8F4;

    /** The day scale. */
    public static final int DAY_BG = 0xFFF4F4F7;
    public static final int DAY_S1 = 0xFFFDFDFF;
    public static final int DAY_S2 = 0xFFE9E9ED;
    public static final int DAY_LINE = 0xFFDCDCE0;
    public static final int DAY_TX1 = 0xFF16151C;
    public static final int DAY_TX2 = 0xFF504E58;
    public static final int DAY_TX3 = 0xFF63626B;
    public static final int DAY_ACC = 0xFF6740C0;
    public static final int DAY_ACC_TX = 0xFFFAFAFD;
    static final int DAY_ACC_PRESSED = 0xFF5224A5;
    static final int DAY_TRACK = 0xFFBEB7E7;
    static final int DAY_SELECTED = 0xFFE6E2F2;

    /** The colours both modes give a new value: Twitch's name, its night value, its day value. */
    static final Object[][] COLORS = {
        {"background_body", BG, DAY_BG},
        {"background_base", BG, DAY_S1},
        {"background_alt", S1, DAY_S2},
        {"background_alt2", S2, DAY_S2},
        {"background_float", S2, DAY_S1},
        // The chat lies on this veil over background_base (85% black at night, 95% white by day): the screen's colour at the same strength.
        {"transparent_background", CHAT_VEIL, 0xF2000000 | DAY_S1 & 0xFFFFFF},
        {"message_input_view_bg_color", S1, DAY_S2},
        {"text_base", TX1, DAY_TX1},
        {"text_alt", TX2, DAY_TX2},
        {"text_alt_2", TX3, DAY_TX3},
        {"text_button_secondary", TX1, DAY_TX1},
        {"button_label_secondary", TX1, DAY_TX1},
        {"border_base", LINE, DAY_LINE},
        {"elevation_divider", LINE, DAY_LINE},
        {"list_divider_color", LINE, DAY_LINE},
        // The bottom bar marks the tab shown in the accent, as Twitch does in its purple: its other tabs take the main
        // text (bottom_tab_inactive is text_base), so the main text here would mark none.
        {"bottom_tab_active", ACC, DAY_ACC},
        {"text_link", ACC, DAY_ACC},
        {"text_brand", ACC, DAY_ACC},
        {"text_tab_item_active", ACC, DAY_ACC},
        {"fill_brand", ACC, DAY_ACC},
        {"border_brand", ACC, DAY_ACC},
        {"background_button_brand", ACC, DAY_ACC},
        {"background_button_brand_active", ACC_PRESSED, DAY_ACC_PRESSED},
        {"background_button_brand_hover", ACC_PRESSED, DAY_ACC_PRESSED},
        // The theme's accent (a tab's underline, AppCompat's checks and carets), and a text button's label.
        {"background_accent_alt", ACC, DAY_ACC},
        {"button_label_text", ACC, DAY_ACC},
        {"text_button_brand", ACC_TX, DAY_ACC_TX},
        {"switch_thumb_color_active", ACC, DAY_ACC},
        {"toggle_track_active_themed_color", TRACK, DAY_TRACK},
        {"message_input_button_on", ACC, DAY_ACC},
        {"unread_indicator", ACC, DAY_ACC},
        {"slider_active", ACC, DAY_ACC},
        {"progress_bar_progress", ACC, DAY_ACC},
        {"radio_button_active_themed_color", ACC, DAY_ACC},
        {"radio_button_tint_checked", ACC, DAY_ACC},
        {"checkbox_themed_color_checked", ACC, DAY_ACC},
        {"search_input_background_stroke", ACC, DAY_ACC},
        {"subscribe_cta_text_color", ACC, DAY_ACC},
        {"toggle_thumb_active_themed_color", ACC, DAY_ACC},
        {"special_user_notice_accent", ACC, DAY_ACC},
        // Twitch's raw purple and its accent fill carry white (the Log In circle, the purple callout above chat).
        {"twitch_purple", DEEP, DAY_ACC},
        {"background_accent", DEEP, DAY_ACC},
        // The filled button Twitch puts its white label on (a channel's Follow).
        {"button_background_default", DEEP, DAY_ACC},
        {"selected_message_color", SELECTED, DAY_SELECTED},
    };

    /**
     * Twitch's greys as dark mode reads them where a screen names one itself: each keeps its lightness and takes
     * the ink's hue (OKLCH hue 292, chroma 0.011, and 0.006 from lightness 0.6 up), so nothing is left neutral beside the ink.
     */
    static final Object[][] NIGHT_GREYS = {
        {"hinted_grey_1", 0xFF0E0D13}, {"hinted_grey_2", 0xFF18181D}, {"hinted_grey_3", 0xFF1F1F24}, {"hinted_grey_4", 0xFF27262C},
        {"hinted_grey_5", 0xFF333238}, {"hinted_grey_6", 0xFF3C3B41}, {"hinted_grey_7", 0xFF54535A}, {"hinted_grey_8", 0xFF868589},
        {"hinted_grey_9", 0xFFAEAEB2}, {"hinted_grey_10", 0xFFC9C8CD}, {"hinted_grey_11", 0xFFD4D3D7}, {"hinted_grey_12", 0xFFDEDEE2},
        {"hinted_grey_13", 0xFFE6E6EA}, {"hinted_grey_14", 0xFFEFEFF3}, {"hinted_grey_15", 0xFFF7F7FB},
    };

    /**
     * Roobert's weights and the Inter that stands in: 400 and 600 only, no 700 (Nocturne's two weights). Medium (500)
     * takes 400, as a font missing a weight falls to the one below it: chat's lines are Roobert Medium, and Nocturne's
     * body text is 400.
     */
    static final String[][] FONTS = {
        {"roobert_light", "inter_regular"}, {"roobert_regular", "inter_regular"}, {"roobert_medium", "inter_regular"},
        {"roobert_semibold", "inter_semibold"}, {"roobert_bold", "inter_semibold"}, {"roobert_heavy", "inter_semibold"},
        {"roobert_lightitalic", "inter_regularitalic"}, {"roobert_regularitalic", "inter_regularitalic"},
        {"roobert_mediumitalic", "inter_regularitalic"},
    };

    private Nocturne() {
    }

    /**
     * From the app's start (see AppStart): while the switch is on, lays Nocturne's values over the app's resources.
     * Activities copy the application's loaders when they are made, so every screen from now on has them.
     */
    public static void start(Application app) throws IOException {
        if (!on()) return;
        Resources resources = app.getResources();
        // The resource table keeps Twitch's package name when the app is installed under another one.
        String owner = resources.getResourcePackageName(app.getApplicationInfo().icon);
        File file = tableFile(app, resources, owner);
        if (file == null) return;
        ResourcesLoader loader = new ResourcesLoader();
        // The loader keeps its own copy of the descriptor.
        try (ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)) {
            loader.addProvider(ResourcesProvider.loadFromTable(descriptor, null));
        } catch (IOException unreadable) {
            // The next start builds it anew.
            file.delete();
            throw unreadable;
        }
        resources.addLoaders(loader);
        laid = true;
        // Inter is a little wider than Roobert: the texts Twitch sized for Roobert are fitted on screen.
        NocturneFit.start(app);
    }

    /** Whether this start laid Nocturne's values (Inter in Roobert's place among them) over the app's resources. */
    private static volatile boolean laid;

    /** Whether Twitch's screens in this process are drawn in Nocturne's type, and Nocturne hasn't failed since. */
    static boolean laid() {
        return laid && !Guard.failed(FEATURE);
    }

    /**
     * The table for this install of the app, or null when Twitch has none of the names. Finding the names takes some
     * 10 ms at a start (measured on the emulator, 2026-11-29), so the table is built once and kept in the cache; its
     * file's name holds what it was built from (the install, which a Twitch or ViolaTV update replaces, the package
     * name and Nocturne's values), so it is built anew when one changes.
     */
    static File tableFile(Application app, Resources resources, String owner) throws IOException {
        File cache = app.getCacheDir();
        String key = app.getApplicationInfo().sourceDir + "|" + owner + "|" + Arrays.deepHashCode(COLORS) + "|"
            + Arrays.deepHashCode(NIGHT_GREYS) + "|" + Arrays.deepHashCode(FONTS);
        File file = new File(cache, PREFIX + Integer.toHexString(key.hashCode()) + ".arsc");
        if (file.isFile()) return file;
        ResourceTable table = table(resources, owner);
        if (table.isEmpty()) return null;
        // Older tables go; not this one, which another of the app's processes may have just put in place.
        File[] old = cache.listFiles();
        for (File each : old == null ? new File[0] : old) {
            String name = each.getName();
            if (name.startsWith(PREFIX) && name.endsWith(".arsc") && !name.equals(file.getName())) each.delete();
        }
        // Written beside it and renamed, so another process starting at the same time never reads half a table.
        File written = new File(cache, PREFIX + Process.myPid() + ".tmp");
        try (FileOutputStream out = new FileOutputStream(written)) {
            out.write(table.bytes());
        }
        if (!written.renameTo(file)) written.delete();
        // Something else holding its name leaves this start without the look rather than failing it.
        return file.isFile() ? file : null;
    }

    /** Nocturne's values for the names [resources] of [owner] still has. */
    static ResourceTable table(Resources resources, String owner) {
        Map<String, Integer> ids = new HashMap<>();
        Map<Integer, String> typeNames = new HashMap<>();
        int packageId = 0;
        for (Object[] color : COLORS) packageId = find(resources, owner, "color", (String) color[0], ids, typeNames, packageId);
        for (Object[] grey : NIGHT_GREYS) packageId = find(resources, owner, "color", (String) grey[0], ids, typeNames, packageId);
        for (String[] font : FONTS) {
            packageId = find(resources, owner, "font", font[0], ids, typeNames, packageId);
            packageId = find(resources, owner, "font", font[1], ids, typeNames, packageId);
        }
        // The table names every type up to the highest it uses; the others are looked up by their first entry.
        int highest = 0;
        for (int type : typeNames.keySet()) highest = Math.max(highest, type);
        for (int type = 1; type < highest; type++) {
            if (typeNames.containsKey(type)) continue;
            try {
                typeNames.put(type, resources.getResourceTypeName(packageId << 24 | type << 16));
            } catch (Resources.NotFoundException none) {
                // A type without an entry 0 keeps a stand-in name; nothing in the table is of it.
            }
        }
        ResourceTable table = new ResourceTable(packageId, owner, typeNames);
        for (Object[] color : COLORS) {
            Integer id = ids.get("color/" + color[0]);
            if (id == null) continue;
            table.put(id, (String) color[0], ResourceTable.NIGHT, ResourceTable.COLOR, (int) color[1]);
            table.put(id, (String) color[0], ResourceTable.ANY, ResourceTable.COLOR, (int) color[2]);
        }
        for (Object[] grey : NIGHT_GREYS) {
            Integer id = ids.get("color/" + grey[0]);
            if (id != null) table.put(id, (String) grey[0], ResourceTable.NIGHT, ResourceTable.COLOR, (int) grey[1]);
        }
        for (String[] font : FONTS) {
            Integer roobert = ids.get("font/" + font[0]);
            Integer inter = ids.get("font/" + font[1]);
            if (roobert != null && inter != null) table.put(roobert, font[0], ResourceTable.ANY, ResourceTable.REFERENCE, inter);
        }
        return table;
    }

    /** Notes the id of [name] of [type] in [ids] and its type's name; returns the package id the ids share. */
    private static int find(Resources resources, String owner, String type, String name, Map<String, Integer> ids,
                            Map<Integer, String> typeNames, int packageId) {
        int id = resources.getIdentifier(name, type, owner);
        if (id == 0) return packageId;
        ids.put(type + "/" + name, id);
        typeNames.put(id >> 16 & 0xFF, type);
        return id >>> 24;
    }

    /** Whether the look is on: its switch (read when the app starts, as screens made before keep their look). */
    public static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}
