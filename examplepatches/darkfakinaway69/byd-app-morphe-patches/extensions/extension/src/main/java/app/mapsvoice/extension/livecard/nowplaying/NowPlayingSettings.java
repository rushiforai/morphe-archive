package app.mapsvoice.extension.livecard.nowplaying;

import static app.mapsvoice.words.Words.t;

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
 * BYD Settings → "Live cards": the cards, each opening its own page. The music card (owner, 2026-12-30: one for every music
 * app, no longer one for YouTube Music and one for Spotify): on or off, the permission it needs, and where the lyrics come
 * from. The card listens to all of them, so it changes at once.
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
        return t(TITLE);
    }

    public static String getSettingsSummary(Context context) {
        try {
            return LiveApps.summary(prefs(context));
        } catch (Throwable error) {
            return "";
        }
    }

    /** Turned on by the Live card patch: its settings are in BYD Settings. */
    public static boolean patched() {
        return false;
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
        for (final String card : LiveApps.order(preferences)) {
            boolean car = CarInfo.KEY.equals(card);
            boolean on = car ? preferences.getBoolean(CarInfo.KEY, false) : LiveApps.musicOn(preferences);
            rows.add(SettingsPage.Row.open(car ? CarInfo.TITLE : LiveApps.MUSIC_TITLE, !on ? "Not shown"
                    : car || MusicAccess.given(host) ? "Shown" : "Shown. Radio and unpatched music apps need ADB access", () -> openCard(host, card)));
        }
        rows.add(SettingsPage.Row.note("Tap a card for its settings."));
    }

    /** One card's page: shown or not first, then its own settings. */
    private static void openCard(Activity host, String card) {
        final SharedPreferences preferences = prefs(host);
        if (CarInfo.KEY.equals(card)) {
            SettingsPage.open(host, null, CarInfo.TITLE, () -> {
                List<SettingsPage.Row> rows = new ArrayList<>();
                rows.add(SettingsPage.Row.toggle("Show this card", "Battery, fuel and more (needs BYD Destroyer Services)",
                        preferences.getBoolean(CarInfo.KEY, false),
                        value -> preferences.edit().putBoolean(CarInfo.KEY, value).apply()));
                rows.add(SettingsPage.Row.open("Appearance", "Car model", () -> {
                    Typeface font = MapsFont.mapsFont(host);
                    CarInfoSettings.open(host, preferences, MapsFont.weighted(font, MapsFont.REGULAR),
                            MapsFont.weighted(font, MapsFont.MEDIUM));
                }));
                return rows;
            });
            return;
        }
        final SettingsPage.Page[] page = new SettingsPage.Page[1];
        final Runnable refresh = () -> { if (page[0] != null) page[0].refresh(); };
        page[0] = SettingsPage.open(host, null, LiveApps.MUSIC_TITLE, () -> {
            List<SettingsPage.Row> rows = new ArrayList<>();
            rows.add(SettingsPage.Row.toggle("Show this card", "The song or radio station playing, with its buttons and lyrics",
                    LiveApps.musicOn(preferences), value -> {
                        LiveApps.setMusic(preferences, value);
                        // Whether the music apps are patched is known once they answered. Never asks for access by itself (owner).
                        if (value) host.getWindow().getDecorView().postDelayed(refresh, 1_500);
                    }));
            addAccessRows(host, rows, refresh);
            addLyricsRows(host, preferences, rows);
            return rows;
        });
    }

    /** What the card can follow: patched music apps as they are; the radio and unpatched ones with ADB access (owner, 2026-12-30). */
    private static void addAccessRows(Activity host, List<SettingsPage.Row> rows, Runnable refresh) {
        boolean given = MusicAccess.given(host), blocked = given && NowPlaying.musicAccessBlocked();
        boolean sees = given && !blocked;
        rows.add(SettingsPage.Row.header("Radio and music apps"));
        rows.add(SettingsPage.Row.info("Radio", sees ? "Works" : blocked ? "Doesn't work on this head unit" : "Needs ADB access"));
        Boolean youTube = NowPlaying.musicAppPatched(MusicApps.YOUTUBE_MUSIC), spotify = NowPlaying.musicAppPatched(MusicApps.SPOTIFY);
        rows.add(SettingsPage.Row.info("YouTube Music", Boolean.TRUE.equals(youTube) ? "Patched: works without ADB access"
                : sees ? "Works, with lyrics"
                : Boolean.FALSE.equals(youTube) ? "Not patched: needs ADB access"
                : "Unpatched YouTube Music needs ADB access. Patched works without it"));
        rows.add(SettingsPage.Row.info("Spotify", Boolean.TRUE.equals(spotify) ? "Patched: works without ADB access, with lyrics"
                : Boolean.FALSE.equals(spotify) ? sees ? "Not patched: has no lyrics, and some buttons may not work. Best patched"
                        : "Not patched: needs ADB access, has no lyrics, and some buttons may not work. Best patched"
                : sees ? "Unpatched Spotify: has no lyrics, and some buttons may not work. Best patched"
                        : "Unpatched Spotify: needs ADB access, has no lyrics, and some buttons may not work. Best patched"));
        rows.add(SettingsPage.Row.note("Patched: with the patch Live card: Now playing support."));
        rows.add(SettingsPage.Row.header("ADB access"));
        String[] only = NowPlaying.musicApps();
        if (blocked) {
            rows.add(SettingsPage.Row.info("Blocked by this head unit", "Only patched music apps work"));
        } else if (given) {
            rows.add(SettingsPage.Row.info("Allowed", only.length == 0 ? "The card follows the radio and any music app"
                    : t("Limited by the Music apps patch option to: {0}", String.join(", ", only))));
        } else {
            rows.add(SettingsPage.Row.open("Allow ADB access", "Needed for Radio, and for YouTube Music and Spotify when not patched",
                    () -> MusicAccessPrompt.ask(host, refresh)));
        }
    }

    /** Where YouTube Music's lyrics come from: a choice only when it is patched, as it then sends Third-party lyrics too. */
    private static void addLyricsRows(Activity host, SharedPreferences preferences, List<SettingsPage.Row> rows) {
        if (!NowPlaying.lyricsEnabled()) {
            rows.add(SettingsPage.Row.header("Lyrics"));
            rows.add(SettingsPage.Row.info("Off", "Turned off by the Lyrics patch option"));
            return;
        }
        if (!Boolean.TRUE.equals(NowPlaying.musicAppPatched(MusicApps.YOUTUBE_MUSIC))) return;
        rows.add(SettingsPage.Row.header("Lyrics"));
        String source = Lyrics.source(preferences);
        int chosen = 0;
        String[] labels = new String[Lyrics.SOURCES.length];
        for (int i = 0; i < labels.length; i++) {
            labels[i] = Lyrics.label(Lyrics.SOURCES[i]);
            if (Lyrics.SOURCES[i].equals(source)) chosen = i;
        }
        rows.add(SettingsPage.Row.segmented("YouTube Music", Lyrics.description(source), labels, chosen,
                which -> preferences.edit().putString(Lyrics.KEY, Lyrics.SOURCES[which]).apply()));
    }

    /** Tap-to-resize is always on (the toggle was removed from Settings). */
    static final class TapResize {
        static final String KEY = "tap_resize";

        private TapResize() {
        }

        static boolean on(SharedPreferences preferences) {
            return true;
        }
    }

    /** Portrait bottom dock is always on (the toggle was removed from Settings). */
    static final class Portrait {
        static final String KEY = "portrait_bottom";

        private Portrait() {
        }

        static boolean on(SharedPreferences preferences) {
            return true;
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
            return YOUTUBE.equals(source) ? "YouTube Music" : THIRD_PARTY.equals(source) ? "Third-party"
                    : "Best available";
        }

        static String description(String source) {
            return YOUTUBE.equals(source) ? "the lyrics YouTube Music shows"
                    : THIRD_PARTY.equals(source) ? "from Morphe's Third-party lyrics only"
                    : "Third-party lyrics, else YouTube Music's";
        }
    }

    /** The Live cards: the music card and Car info (kept in the card's preferences). */
    static final class LiveApps {
        /** The music card, in {@link #ORDER_KEY}. */
        static final String MUSIC = "music", MUSIC_TITLE = "Now playing";
        static final String MUSIC_KEY = "card_shown_music";
        /** The order of the cards (see {@link Order}): {@link #MUSIC}, and Car info's key. */
        static final String ORDER_KEY = "cards_order";
        /** Until 1.5.3-dev.3 each music app had a card of its own, with these ids: in the order, and after "card_shown_". */
        private static final String[] OLD_CARDS = {MusicApps.YOUTUBE_MUSIC, MusicApps.SPOTIFY};

        private LiveApps() {
        }

        /** Every card in the order chosen; until then the music, then Car info. */
        static List<String> order(SharedPreferences preferences) {
            List<String> all = new ArrayList<>();
            all.add(MUSIC);
            if (CarInfo.patched()) all.add(CarInfo.KEY);
            String saved = preferences.getString(ORDER_KEY, null);
            if (saved != null) for (String old : OLD_CARDS) saved = saved.replace(old, MUSIC);   // the first one counts
            return Order.of(saved, all);
        }

        /** Whether the music card is on. Off until turned on: Maps doesn't look for a player before that. */
        static boolean musicOn(SharedPreferences preferences) {
            if (preferences.contains(MUSIC_KEY)) return preferences.getBoolean(MUSIC_KEY, false);
            for (String old : OLD_CARDS) if (preferences.getBoolean("card_shown_" + old, false)) return true;
            return false;
        }

        static void setMusic(SharedPreferences preferences, boolean on) {
            preferences.edit().putBoolean(MUSIC_KEY, on).apply();
        }

        static String summary(SharedPreferences preferences) {
            List<String> on = new ArrayList<>();
            if (musicOn(preferences)) on.add(t(MUSIC_TITLE));
            if (CarInfo.on(preferences)) on.add(t(CarInfo.TITLE));
            return on.isEmpty() ? t("None") : String.join(", ", on);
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
            return new boolean[]{true, true, true};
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
