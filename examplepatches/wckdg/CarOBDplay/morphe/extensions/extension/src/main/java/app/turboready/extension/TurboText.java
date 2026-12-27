package app.turboready.extension;

/**
 * Java port of the TurboReady data contract and subtitle format
 * (shared/contract/com/turboready/core/TurboStateContract.kt in this repo). Keep both in sync.
 *
 * Pure Java without Android classes, so it can be tested on the JVM. Kotlin is not used in the
 * extension on purpose: YouTube Music ships its own (shrunk) Kotlin classes, and the patcher would
 * keep those instead of ours.
 */
public final class TurboText {
    // Keys of the broadcast extras and provider columns.
    public static final String ACTION = "com.turboready.action.STATE";
    public static final String PERMISSION = "com.turboready.permission.READ_STATE";
    public static final String URI = "content://com.turboready.state/current";
    static final String K_STATE = "state", K_COLOR = "color", K_TEMP = "temp", K_SOURCE = "src",
            K_LABEL = "label", K_COOLDOWN = "cd", K_TIME = "ts", K_CONNECTED = "conn",
            K_COOLDOWN_TOTAL = "cdTotal", K_OIL = "oil", K_COOLANT = "cool", K_BOOST = "boost",
            K_BOOST_PEAK = "boostMax", K_READY_AT = "readyAt";

    /** TurboReady sends a heartbeat every 3 s; anything older means it is gone. */
    public static final long MAX_AGE_MS = 10_000L;

    /** Reads one raw value by key (broadcast extra or cursor column), null when absent. */
    public interface Getter {
        Object get(String key);
    }

    /** One state message from TurboReady. */
    public static final class Payload {
        public final String state;       // UNKNOWN, COLD, WARM, READY, COOLDOWN, DONE
        public final int color;          // ARGB colour of the state
        public final Integer temp;       // °C, null = no data
        public final String source;      // "OIL" or "COOL"
        public final String label;       // EASY / ALMOST / PUSH / SAFE TO SWITCH OFF ... (already localised)
        public final Integer cooldownSec;// seconds left, null = no countdown
        public final long timeMs;        // wall clock ms when produced
        public final boolean connected;  // live data (car or demo)
        // Contract version 2, for the engine panel. Null = not sent (older TurboReady) or no data.
        public Integer cooldownTotal;    // seconds the countdown started from
        public Integer oil;              // °C
        public Integer coolant;          // °C
        public Integer boostCbar;        // boost now, bar × 100
        public Integer boostPeakCbar;    // highest boost since engine start, bar × 100
        public Integer readyAt;          // °C at which the shown temperature counts as warm

        public Payload(String state, int color, Integer temp, String source, String label,
                       Integer cooldownSec, long timeMs, boolean connected) {
            this.state = state;
            this.color = color;
            this.temp = temp;
            this.source = source;
            this.label = label == null ? "" : label;
            this.cooldownSec = cooldownSec;
            this.timeMs = timeMs;
            this.connected = connected;
        }
    }

    private TurboText() {
    }

    /** Tolerant reader: numbers may arrive as numbers or strings. Null when there is no state. */
    public static Payload read(Getter g) {
        Object st = g.get(K_STATE);
        if (!(st instanceof String)) return null;
        Integer color = asInt(g.get(K_COLOR));
        Long time = asLong(g.get(K_TIME));
        Integer conn = asInt(g.get(K_CONNECTED));
        Object src = g.get(K_SOURCE);
        Object label = g.get(K_LABEL);
        Payload p = new Payload((String) st, color == null ? 0 : color, asInt(g.get(K_TEMP)),
                src instanceof String ? (String) src : null, label instanceof String ? (String) label : "",
                asInt(g.get(K_COOLDOWN)), time == null ? 0L : time, conn != null && conn == 1);
        p.cooldownTotal = asInt(g.get(K_COOLDOWN_TOTAL));
        p.oil = asInt(g.get(K_OIL));
        p.coolant = asInt(g.get(K_COOLANT));
        p.boostCbar = asInt(g.get(K_BOOST));
        p.boostPeakCbar = asInt(g.get(K_BOOST_PEAK));
        p.readyAt = asInt(g.get(K_READY_AT));
        return p;
    }

    /** Recent and worth showing. Old or missing data must leave the music app untouched. */
    public static boolean usable(Payload p, long nowMs) {
        if (p == null || !p.connected || "UNKNOWN".equals(p.state)) return false;
        long age = nowMs - p.timeMs;
        return age >= -5_000L && age <= MAX_AGE_MS;
    }

    /** Coloured circle for the state: Android Auto draws the text in one colour only. */
    public static String dot(String state) {
        if ("COLD".equals(state)) return "\uD83D\uDD34";       // 🔴
        if ("WARM".equals(state)) return "\uD83D\uDFE0";       // 🟠
        if ("READY".equals(state)) return "\uD83D\uDFE2";      // 🟢
        if ("COOLDOWN".equals(state) || "DONE".equals(state)) return "\uD83D\uDD35"; // 🔵
        return "";
    }

    /** Engine part only, e.g. "🟢 85 °C PUSH" or "🔵 TURBO 45 s · 93 °C", or null when nothing should be shown. */
    public static String engine(Payload p, long nowMs) {
        if (!usable(p, nowMs)) return null;
        if ("DONE".equals(p.state)) return dot(p.state) + " " + p.label;
        if (p.temp == null) return null;
        String src = "COOL".equals(p.source) ? "H2O " : "";
        // The countdown leads during cooldown: the line is cut with "…" when it is too long.
        if (p.cooldownSec != null) return dot(p.state) + " TURBO " + p.cooldownSec + " s · " + src + p.temp + " °C";
        return (dot(p.state) + " " + src + p.temp + " °C " + p.label).trim();
    }

    /**
     * "engine · artist" (engineFirst, the default: a long artist list is cut, not the engine state),
     * or "artist · engine". The artist unchanged when there is nothing to show.
     */
    public static CharSequence withArtist(CharSequence artist, String engine, boolean engineFirst) {
        if (engine == null) return artist;
        if (artist == null || artist.toString().trim().isEmpty()) return engine;
        return engineFirst ? engine + " · " + artist : artist + " · " + engine;
    }

    private static Integer asInt(Object o) {
        if (o instanceof Number) return ((Number) o).intValue();
        if (o instanceof String) {
            try {
                return Integer.parseInt((String) o);
            } catch (NumberFormatException ignored) {
            }
        }
        return null;
    }

    private static Long asLong(Object o) {
        if (o instanceof Number) return ((Number) o).longValue();
        if (o instanceof String) {
            try {
                return Long.parseLong((String) o);
            } catch (NumberFormatException ignored) {
            }
        }
        return null;
    }
}
