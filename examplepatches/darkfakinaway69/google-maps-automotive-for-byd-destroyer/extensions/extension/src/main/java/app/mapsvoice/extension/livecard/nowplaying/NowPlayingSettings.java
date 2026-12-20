package app.mapsvoice.extension.livecard.nowplaying;

import app.mapsvoice.extension.livecard.MapCentre;
import app.mapsvoice.extension.livecard.carinfo.CarInfo;
import app.mapsvoice.extension.livecard.Order;
import app.mapsvoice.extension.livecard.carinfo.CarInfoSettings;

import app.mapsvoice.extension.settings.SettingsPage;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;

import java.util.ArrayList;
import java.util.List;

/**
 * BYD Settings → "Live cards". Settings for every card first (which apps' cards appear, size, tap to resize,
 * moving the map aside), then a page per app with that app's own settings (its Layouts, and lyrics for YouTube Music).
 * The card listens to all of them, so it changes at once.
 */
@SuppressWarnings("unused")
public final class NowPlayingSettings {
    public static final String TITLE = "Live cards";
    /** The driving side setting before 1.14.1 ("left" or "right"): only read, for the card's first side. */
    static final String OLD_DRIVE_KEY = "drive";

    private NowPlayingSettings() {
    }

    // Injection points: the row's title, subtitle and click action.

    public static String getSettingsTitle(Context context) {
        return TITLE;
    }

    public static String getSettingsSummary(Context context) {
        try {
            SharedPreferences preferences = prefs(context);
            return LiveApps.summary(preferences) + " · " + sizesText(preferences).toLowerCase();
        } catch (Throwable error) {
            return "";
        }
    }

    /** Turned on by the Live card patch: its settings are in BYD Settings. */
    public static boolean patched() {
        return false;
    }

    /** "Small and large", "Small only" or "Large only". */
    private static String sizesText(SharedPreferences preferences) {
        boolean[] on = Styles.enabled(preferences);
        return on[0] && on[1] ? "Small and large" : on[0] ? "Small only" : "Large only";
    }

    /** The Live cards page. */
    public static void openPage(Activity host) {
        SettingsPage.open(host, null, TITLE, () -> {
            List<SettingsPage.Row> rows = new ArrayList<>();
            addRows(host, rows);
            return rows;
        });
    }

    private static final String[] SIZES = {"Small and large", "Small", "Large"};

    /**
     * Live cards (owner, 2026-12-18, like BYD Destroyer Assistant's settings): the cards in their order, each opening its
     * own page with its on/off; then the settings of every card.
     */
    public static void addRows(Activity host, List<SettingsPage.Row> rows) {
        final SharedPreferences preferences = prefs(host);
        rows.add(SettingsPage.Row.header("Cards"));
        List<String> order = LiveApps.order(preferences);
        for (int i = 0; i < order.size(); i++) {
            final String card = order.get(i);
            rows.add(SettingsPage.Row.move(LiveApps.label(card),
                    preferences.getBoolean(LiveApps.key(card), false) ? "Shown" : "Not shown",
                    i == 0 ? null : () -> LiveApps.move(preferences, card, -1),
                    i == order.size() - 1 ? null : () -> LiveApps.move(preferences, card, 1)).opens(() -> openCard(host, card)));
        }
        rows.add(SettingsPage.Row.note("Tap a card for its settings. The arrows set the order you swipe through them in."));
        rows.add(SettingsPage.Row.header("Every card"));
        boolean[] on = Styles.enabled(preferences);
        rows.add(SettingsPage.Row.segmented("Size", null, SIZES, on[0] && on[1] ? 0 : on[0] ? 1 : 2,
                which -> Styles.save(preferences, new boolean[]{which != 2, which != 1})));
        rows.add(SettingsPage.Row.toggle("Tap to change size",
                "A tap on the card switches between small and large", TapResize.on(preferences),
                value -> preferences.edit().putBoolean(TapResize.KEY, value).apply()));
        rows.add(SettingsPage.Row.toggle("Move the map aside",
                MapCentre.enabled(preferences) ? "The car stays in view beside the card" : "The card can cover the car",
                MapCentre.enabled(preferences), value -> preferences.edit().putBoolean(MapCentre.KEY, value).apply()));
    }

    /** One card's page: shown or not first, then its own settings. */
    private static void openCard(Activity host, String card) {
        final SharedPreferences preferences = prefs(host);
        final SettingsPage.Page[] page = new SettingsPage.Page[1];
        page[0] = SettingsPage.open(host, null, LiveApps.label(card), () -> {
            List<SettingsPage.Row> rows = new ArrayList<>();
            boolean car = CarInfo.KEY.equals(card);
            rows.add(SettingsPage.Row.toggle("Show this card",
                    car ? "Battery, fuel and more from the car (needs the BYD Destroyer Services app)" : LiveApps.description(card),
                    preferences.getBoolean(LiveApps.key(card), false),
                    value -> preferences.edit().putBoolean(LiveApps.key(card), value).apply()));
            if (!car) addAppRows(host, preferences, card, rows, () -> { if (page[0] != null) page[0].refresh(); });
            if (car) {
                rows.add(SettingsPage.Row.open("What it shows", "Its sections, your car's colour and sunroof", () -> {
                    Typeface font = MapsFont.mapsFont(host);
                    CarInfoSettings.open(host, preferences, MapsFont.weighted(font, MapsFont.REGULAR),
                            MapsFont.weighted(font, MapsFont.MEDIUM));
                }));
                return rows;
            }
            // Layouts: one of them, or both (the layout button then switches between them, from the one chosen).
            rows.add(SettingsPage.Row.header("Layout"));
            List<String> layouts = Layouts.enabled(preferences, card);
            boolean both = layouts.size() > 1;
            String[] names = {Layouts.label(Layouts.BACKDROP), Layouts.label(Layouts.COVER), "Both"};
            rows.add(SettingsPage.Row.segmented("Large card", Layouts.description(both
                            ? Layouts.defaultFor(preferences, card) : layouts.get(0)), names,
                    both ? 2 : Layouts.COVER.equals(layouts.get(0)) ? 1 : 0, which -> {
                        if (which == 2) {
                            for (String l : Layouts.ALL) Layouts.set(preferences, card, l, true);
                            return;
                        }
                        String keep = which == 0 ? Layouts.BACKDROP : Layouts.COVER;
                        Layouts.set(preferences, card, keep, true);
                        for (String l : Layouts.ALL) if (!l.equals(keep)) Layouts.set(preferences, card, l, false);
                        Layouts.setDefault(preferences, card, keep);
                    }));
            if (both) {
                rows.add(SettingsPage.Row.segmented("Opens in", "The layout button next to the lyrics button switches",
                        new String[]{names[0], names[1]}, Layouts.COVER.equals(Layouts.defaultFor(preferences, card)) ? 1 : 0,
                        which -> Layouts.setDefault(preferences, card, which == 0 ? Layouts.BACKDROP : Layouts.COVER)));
            }
            rows.add(SettingsPage.Row.header("Lyrics"));
            if (LiveApps.YOUTUBE_MUSIC.equals(card)) {
                String source = Lyrics.source(preferences);
                int chosen = 0;
                String[] labels = new String[Lyrics.SOURCES.length];
                for (int i = 0; i < labels.length; i++) {
                    labels[i] = Lyrics.label(Lyrics.SOURCES[i]).replace(" lyrics", "");
                    if (Lyrics.SOURCES[i].equals(source)) chosen = i;
                }
                rows.add(SettingsPage.Row.segmented("From", Lyrics.description(source).split(": ", 2)[1], labels, chosen,
                        which -> preferences.edit().putString(Lyrics.KEY, Lyrics.SOURCES[which]).apply()));
            } else if (LiveApps.SPOTIFY.equals(card)) {
                rows.add(SettingsPage.Row.info("From Spotify", "Spotify's own lyrics, timed when Spotify has them, "
                        + "for Spotify 9.2.14 patched with Live card: Now playing support (ytmusic-spotify-for-byd-destroyer). "
                        + "Without lyrics, the large card shows the album art"));
            } else {
                rows.add(SettingsPage.Row.info("No lyrics", LiveApps.label(card)
                        + " sends no lyrics: the large card shows the album art instead"));
            }
            return rows;
        });
    }

    /**
     * A music card's "App" group (owner, 2026-12-19): which installed copy of YouTube Music or Spotify the card uses,
     * each with its package name. With one copy it is only shown; with several, Automatic or one of them.
     */
    private static void addAppRows(Activity host, SharedPreferences preferences, String card, List<SettingsPage.Row> rows,
                                   Runnable refresh) {
        rows.add(SettingsPage.Row.header("App"));
        String label = LiveApps.label(card);
        String[] option = NowPlaying.musicApps();
        if (option.length > 0) {
            rows.add(SettingsPage.Row.info("Set by the patch", "The Music apps patch option chooses the apps: "
                    + String.join(", ", option)));
            return;
        }
        List<MusicApps.Copy> copies = MusicApps.copies(host, MusicApps.players(host), card);
        if (copies.isEmpty()) {
            rows.add(SettingsPage.Row.info(label + " not found", "Install " + label
                    + " patched with Live card: Now playing support. Any package name works"));
            return;
        }
        if (copies.size() == 1) {
            MusicApps.Copy only = copies.get(0);
            rows.add(SettingsPage.Row.info(only.title(), only.pkg));
            return;
        }
        String picked = MusicApps.chosen(preferences, card);
        MusicApps.Copy used = MusicApps.used(preferences, card, copies);
        boolean pickedThere = false;
        for (MusicApps.Copy c : copies) if (c.pkg.equals(picked)) pickedThere = true;
        boolean automatic = !pickedThere;
        MusicApps.Copy auto = copies.get(0);
        rows.add(SettingsPage.Row.choice("Automatic",
                (picked != null && !pickedThere ? picked + " isn't installed. " : "") + "Uses " + auto.pkg,
                automatic, () -> {
                    MusicApps.choose(preferences, card, null);
                    refresh.run();
                }));
        for (MusicApps.Copy c : copies) {
            rows.add(SettingsPage.Row.choice(c.title(), c.pkg + (MusicApps.isStock(c.pkg) ? " · not renamed" : ""),
                    !automatic && c == used, () -> {
                        MusicApps.choose(preferences, card, c.pkg);
                        refresh.run();
                    }));
        }
        rows.add(SettingsPage.Row.note(copies.size() + " copies of " + label + " are installed. Automatic uses a renamed "
                + "(patched) one before the original, the newest version first."));
    }

    /** Whether a tap on the card changes its size (kept in the card's preferences). */
    static final class TapResize {
        static final String KEY = "tap_resize";

        private TapResize() {
        }

        static boolean on(SharedPreferences preferences) {
            return preferences.getBoolean(KEY, true);
        }
    }

    /** Where the card's lyrics come from (kept in the card's preferences). */
    static final class Lyrics {
        static final String KEY = "lyrics_source";
        static final String BOTH = "both", THIRD_PARTY = "third_party", YOUTUBE = "youtube";
        static final String[] SOURCES = {BOTH, YOUTUBE, THIRD_PARTY};

        private Lyrics() {
        }

        static String source(SharedPreferences preferences) {
            String saved = preferences.getString(KEY, BOTH);
            for (String known : SOURCES) if (known.equals(saved)) return known;
            return BOTH;
        }

        static String label(String source) {
            return YOUTUBE.equals(source) ? "YouTube Music" : THIRD_PARTY.equals(source) ? "Third-party lyrics"
                    : "Best available";
        }

        static String description(String source) {
            return YOUTUBE.equals(source) ? "YouTube Music: the lyrics YouTube Music shows"
                    : THIRD_PARTY.equals(source) ? "Third-party lyrics: from Morphe's Third-party lyrics only"
                    : "Best available: Third-party lyrics, else YouTube Music's";
        }
    }

    /** The apps that have a Live card, and which of them may appear (kept in the card's preferences). */
    static final class LiveApps {
        static final String YOUTUBE_MUSIC = "youtube_music", SPOTIFY = "spotify";
        static final String[] ALL = {YOUTUBE_MUSIC, SPOTIFY};
        static final String KEY_PREFIX = "card_shown_";
        /** The order of the cards (see {@link Order}): the ids of the apps, and Car info's key. */
        static final String ORDER_KEY = "cards_order";

        private LiveApps() {
        }

        /** Every card in the order chosen; until then the music apps (as in the patch option), then Car info. */
        static List<String> order(SharedPreferences preferences) {
            List<String> all = new ArrayList<>();
            for (String pkg : NowPlaying.musicApps()) {
                String app = of(pkg);
                if (app != null && !all.contains(app)) all.add(app);
            }
            for (String app : ALL) if (!all.contains(app)) all.add(app);
            if (CarInfo.patched()) all.add(CarInfo.KEY);
            return Order.of(preferences.getString(ORDER_KEY, null), all);
        }

        static void move(SharedPreferences preferences, String card, int step) {
            preferences.edit().putString(ORDER_KEY, Order.moved(order(preferences), card, step)).apply();
        }

        /** The preference that turns [card] on. */
        static String key(String card) {
            return CarInfo.KEY.equals(card) ? card : KEY_PREFIX + card;
        }

        /** The app a music app's package is: YouTube Music or Spotify under any name ({@link MusicApps}), else null. */
        static String of(String pkg) {
            return MusicApps.of(pkg);
        }

        /**
         * Whether [app]'s card is on. Off until turned on in Settings → Live cards → Cards shown (1.16.28): Maps doesn't
         * look for an app, or connect to it, until its card is on.
         */
        static boolean on(SharedPreferences preferences, String app) {
            return preferences.getBoolean(KEY_PREFIX + app, false);
        }

        /** Whether any app's card is on. */
        static boolean anyOn(SharedPreferences preferences) {
            for (String a : ALL) if (on(preferences, a)) return true;
            return false;
        }

        /** Whether a music app's card may appear (apps without a Live card of their own: always). */
        static boolean shown(SharedPreferences preferences, String pkg) {
            String app = of(pkg);
            return app == null || on(preferences, app);
        }

        /** Turns [app]'s card on or off (all can be off: then no card shows and no app is looked for). */
        static void set(SharedPreferences preferences, String app, boolean on) {
            preferences.edit().putBoolean(KEY_PREFIX + app, on).apply();
        }

        static String label(String app) {
            return CarInfo.KEY.equals(app) ? CarInfo.TITLE : SPOTIFY.equals(app) ? "Spotify" : "YouTube Music";
        }

        static String description(String app) {
            return SPOTIFY.equals(app) ? "The song playing in Spotify (needs Live card: Now playing support from ytmusic-spotify-for-byd-destroyer)"
                    : "The song playing in YouTube Music, with its lyrics";
        }

        static String summary(SharedPreferences preferences) {
            StringBuilder text = new StringBuilder();
            for (String a : ALL) {
                if (!on(preferences, a)) continue;
                if (text.length() > 0) text.append(", ");
                text.append(label(a));
            }
            if (CarInfo.on(preferences)) {
                if (text.length() > 0) text.append(", ");
                text.append(CarInfo.TITLE);
            }
            return text.length() == 0 ? "None" : text.toString();
        }
    }

    /**
     * An app card's Layouts (kept in the card's preferences, per app): Backdrop (the album art fills the card) and
     * Cover (a square album cover at the top). The layout button on the large card goes through the ones that are on;
     * the card opens in the default one.
     */
    static final class Layouts {
        static final String BACKDROP = "background", COVER = "cover";
        static final String[] ALL = {BACKDROP, COVER};
        static final String KEY_PREFIX = "layouts_", DEFAULT_PREFIX = "layout_default_";
        /** The one layout setting before 1.16.19 (the layout last swiped to): the first default. */
        static final String OLD_KEY = "art_layout";

        private Layouts() {
        }

        static String label(String layout) {
            return COVER.equals(layout) ? "Cover" : "Backdrop";
        }

        static String description(String layout) {
            return COVER.equals(layout) ? "A square album cover at the top, the lyrics under it"
                    : "The album art fills the card, behind the song and lyrics";
        }

        /** The layouts that are on, in their order: at least one. */
        static List<String> enabled(SharedPreferences preferences, String app) {
            String saved = preferences.getString(KEY_PREFIX + app, null);
            List<String> on = new ArrayList<>();
            for (String layout : ALL) {
                if (saved == null || ("," + saved + ",").contains("," + layout + ",")) on.add(layout);
            }
            if (on.isEmpty()) on.add(BACKDROP);
            return on;
        }

        /** Turns a layout on or off; the last one stays on, and the default moves off a layout turned off. */
        static void set(SharedPreferences preferences, String app, String layout, boolean value) {
            List<String> on = enabled(preferences, app);
            if (value && !on.contains(layout)) on.add(layout);
            if (!value) {
                if (on.size() < 2) return;
                on.remove(layout);
            }
            StringBuilder text = new StringBuilder();
            for (String l : ALL) {
                if (!on.contains(l)) continue;
                if (text.length() > 0) text.append(',');
                text.append(l);
            }
            SharedPreferences.Editor editor = preferences.edit().putString(KEY_PREFIX + app, text.toString());
            if (!on.contains(defaultFor(preferences, app))) editor.putString(DEFAULT_PREFIX + app, on.get(0));
            editor.apply();
        }

        /** The layout the card opens in: one that is on. */
        static String defaultFor(SharedPreferences preferences, String app) {
            String old = COVER.equals(preferences.getString(OLD_KEY, BACKDROP)) ? COVER : BACKDROP;
            String chosen = preferences.getString(DEFAULT_PREFIX + app, old);
            List<String> on = enabled(preferences, app);
            return on.contains(chosen) ? chosen : on.get(0);
        }

        static void setDefault(SharedPreferences preferences, String app, String layout) {
            preferences.edit().putString(DEFAULT_PREFIX + app, layout).apply();
        }

        /** The layout after [layout] among those on (the layout button). */
        static String next(SharedPreferences preferences, String app, String layout) {
            List<String> on = enabled(preferences, app);
            int at = on.indexOf(layout);
            return on.get((at + 1) % on.size());
        }

        static String summary(SharedPreferences preferences, String app) {
            List<String> on = enabled(preferences, app);
            StringBuilder text = new StringBuilder();
            for (String l : on) {
                if (text.length() > 0) text.append(", ");
                text.append(label(l));
            }
            return text + " · opens in " + label(defaultFor(preferences, app));
        }

        /** Whether a preference is one of these. */
        static boolean isKey(String key) {
            return key != null && (key.startsWith(KEY_PREFIX) || key.startsWith(DEFAULT_PREFIX) || OLD_KEY.equals(key));
        }
    }

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(NowPlayingCard.PREFERENCES, Context.MODE_PRIVATE);
    }

    /** The card styles and which are on (kept in the card's preferences). */
    static final class Styles {
        static final int SMALL = 0, LARGE = 1;
        static final String KEY = "styles";
        private static final String[] NAMES = {"small", "large"};

        private Styles() {
        }

        static boolean[] enabled(SharedPreferences preferences) {
            String saved = preferences.getString(KEY, "small,large");   // both on until chosen (1.16.27)
            boolean[] on = new boolean[NAMES.length];
            boolean any = false;
            for (String part : saved.split(",")) {
                int i = index(part.trim());
                if (i >= 0) {
                    on[i] = true;
                    any = true;
                }
            }
            if (!any) on = new boolean[]{false, true};
            return on;
        }

        static void save(SharedPreferences preferences, boolean[] on) {
            StringBuilder text = new StringBuilder();
            for (int i = 0; i < NAMES.length; i++) {
                if (!on[i]) continue;
                if (text.length() > 0) text.append(',');
                text.append(NAMES[i]);
            }
            preferences.edit().putString(KEY, text.toString()).apply();
        }

        static int index(String name) {
            if ("medium".equals(name)) return LARGE;   // medium was removed (1.12.1)
            for (int i = 0; i < NAMES.length; i++) if (NAMES[i].equals(name)) return i;
            return -1;
        }

        static String name(int style) {
            return NAMES[style];
        }

        /** [style] if it is on, else the other one. */
        static int allowed(int style, boolean[] on) {
            if (on[style]) return style;
            for (int i = style; i >= 0; i--) if (on[i]) return i;
            for (int i = style; i < on.length; i++) if (on[i]) return i;
            return LARGE;
        }

        /** The style after [style] for a tap: large ↔ small, if the other one is on. */
        static int next(int style, boolean[] on) {
            for (int step = 1; step <= on.length; step++) {
                int i = ((style - step) % on.length + on.length) % on.length;
                if (on[i]) return i;
            }
            return style;
        }
    }
}
