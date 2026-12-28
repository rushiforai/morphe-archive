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

    /** Summary of the enabled card sizes, e.g. "1/3, 2/3, 3/3" or "1/3, 3/3". */
    private static String sizesText(SharedPreferences preferences) {
        boolean[] on = Styles.enabled(preferences);
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < on.length; i++) {
            if (!on[i]) continue;
            if (text.length() > 0) text.append(", ");
            text.append(Styles.label(i));
        }
        return text.length() == 0 ? Styles.label(Styles.FULL) : text.toString();
    }

    /** The Live cards page. */
    public static void openPage(Activity host) {
        SettingsPage.open(host, null, TITLE, () -> {
            List<SettingsPage.Row> rows = new ArrayList<>();
            addRows(host, rows);
            return rows;
        });
    }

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
            rows.add(SettingsPage.Row.open(LiveApps.label(card),
                    preferences.getBoolean(LiveApps.key(card), false) ? "Shown" : "Not shown",
                    () -> openCard(host, card)));
        }
        rows.add(SettingsPage.Row.note("Tap a card for its settings. On the map, long-press the bar between two open cards to swap their positions."));
        rows.add(SettingsPage.Row.header("Every card"));
        boolean[] on = Styles.enabled(preferences);
        for (int i = 0; i < Styles.LABELS.length; i++) {
            final int idx = i;
            rows.add(SettingsPage.Row.toggle("Size " + Styles.label(idx),
                    Styles.description(idx), on[idx], value -> {
                        boolean[] next = Styles.enabled(preferences);
                        int count = 0;
                        for (boolean b : next) if (b) count++;
                        if (!value && count <= 1) return;   // keep at least one size enabled
                        next[idx] = value;
                        Styles.save(preferences, next);
                    }));
        }
        rows.add(SettingsPage.Row.toggle("Tap to change size",
                "A tap on the card switches between the enabled sizes (1/3, 2/3, 3/3)", TapResize.on(preferences),
                value -> preferences.edit().putBoolean(TapResize.KEY, value).apply()));
        rows.add(SettingsPage.Row.toggle("Move the map aside",
                MapCentre.enabled(preferences) ? "The car stays in view beside the card" : "The card can cover the car",
                MapCentre.enabled(preferences), value -> preferences.edit().putBoolean(MapCentre.KEY, value).apply()));
        rows.add(SettingsPage.Row.toggle("Cards at the bottom in portrait",
                "With the screen upright, the cards lie at the bottom of the map (1/3 or 2/3) instead of at its side"
                        + (MapCentre.enabled(preferences) ? "" : " (needs Move the map aside)"),
                Portrait.on(preferences), value -> preferences.edit().putBoolean(Portrait.KEY, value).apply()));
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
            // No layout choice any more: the cover only (owner, 2026-12-21).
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
                        + "Without lyrics, the 2/3 and 3/3 card shows the album art"));
            } else {
                rows.add(SettingsPage.Row.info("No lyrics", LiveApps.label(card)
                        + " sends no lyrics: the 2/3 and 3/3 card shows the album art instead"));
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

    /** Portrait: the cards at the bottom of the map (owner, 2026-12-26); off, at its side as in landscape. */
    static final class Portrait {
        static final String KEY = "portrait_bottom";

        private Portrait() {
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

        /**
         * The layouts that are on: the cover alone since 1.3.1 (owner, 2026-12-21: no album art variants any more, so
         * no layout button and no setting). The old choices stay in the preferences, unused.
         */
        static List<String> enabled(SharedPreferences preferences, String app) {
            List<String> only = new ArrayList<>();
            only.add(COVER);
            return only;
        }

        /** The layouts that were chosen before 1.3.1 (unused). */
        static List<String> chosen(SharedPreferences preferences, String app) {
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

    /** The card sizes (1/3, 2/3, 3/3) and which are enabled (kept in the card's preferences). */
    static final class Styles {
        static final int THIRD = 0, TWO_THIRDS = 1, FULL = 2;
        static final String KEY = "styles";
        private static final String[] NAMES = {"third", "two_thirds", "full"};
        static final String[] LABELS = {"1/3", "2/3", "3/3"};

        private Styles() {
        }

        static String label(int style) {
            return style >= 0 && style < LABELS.length ? LABELS[style] : LABELS[FULL];
        }

        static String description(int style) {
            return style == THIRD ? "One-third height card"
                    : style == TWO_THIRDS ? "Two-thirds height card"
                    : "Full height card";
        }

        static boolean[] enabled(SharedPreferences preferences) {
            String saved = preferences.getString(KEY, "third,two_thirds,full");
            boolean[] on = new boolean[NAMES.length];
            boolean any = false;
            for (String part : saved.split(",")) {
                int i = index(part.trim());
                if (i >= 0) {
                    on[i] = true;
                    any = true;
                }
            }
            if (!any) on = new boolean[]{true, true, true};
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
            for (int i = 0; i < NAMES.length; i++) if (NAMES[i].equals(name)) return i;
            return -1;
        }

        static String name(int style) {
            return style >= 0 && style < NAMES.length ? NAMES[style] : NAMES[FULL];
        }

        /** [style] if it is on, else the nearest enabled size. */
        static int allowed(int style, boolean[] on) {
            int s = Math.max(0, Math.min(on.length - 1, style));
            if (on[s]) return s;
            for (int i = s; i >= 0; i--) if (on[i]) return i;
            for (int i = s; i < on.length; i++) if (on[i]) return i;
            return FULL;
        }

        /** The size after [style] for a tap: cycles through enabled sizes (1/3 -> 2/3 -> 3/3 -> 1/3). */
        static int next(int style, boolean[] on) {
            for (int step = 1; step <= on.length; step++) {
                int i = (style + step) % on.length;
                if (on[i]) return i;
            }
            return style;
        }
    }
}
