package app.tikkamasalla.stremio.oneahead;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * SP-138: the season's song-end memory. Where a show's opening started and ended, measured from the song's first
 * second, in the episodes the live theme stage VERIFIED (heard to the end). One row per song, episode and speed in
 * {@code theme-ends.tsv} next to the stored songs.
 *
 * <p>Why: TV rounds ZTg / ZTh, early openings. The song is located 6-8 s after the first picture, but the whole
 * opening is only known 7-11 s later, because the stage waits to hear the song to its end. From the third episode
 * of a season on, two other episodes already say where this song's opening ends.
 *
 * <p>Only verified episodes are written (never an episode whose opening was delivered FROM this memory), so the
 * memory cannot feed itself. {@link #recall} answers only when at least {@link #MIN_EPISODES} OTHER episodes agree
 * on the end within {@link #END_TOL_S}, and then gives the smallest end. Fail-soft: every error is "no memory".
 */
final class ThemeEndMemory {
    private ThemeEndMemory() {
    }

    static final String FILE = "theme-ends.tsv";
    /** Other episodes that must agree before the memory answers. */
    static final int MIN_EPISODES = 2;
    /** Only the most recent episodes are asked: an opening that changes mid-season is forgotten after this many. */
    static final int KEEP_EPISODES = 4;
    /** Agreement on the end (s), like ListenerSource.NEIGHBOUR_LEN_TOL_S. */
    static final double END_TOL_S = 2.0;
    /** Rows of another playback speed (a PAL copy plays the song 4 % faster) are another ruler. */
    static final double SPEED_TOL = 0.005;
    static final int MAX_ROWS = 600;
    /** A remembered opening is at least this long (s), like ListenerSource.NEIGHBOUR_MIN_LEN_S. */
    static final double MIN_LEN_S = 25.0;
    static final double MAX_LEN_S = 240.0;
    /** The delivered start lies this close after the song's first second (s): a row outside is not an opening from its start. */
    static final double MAX_START_S = 10.0;
    /** The remembered episodes must also agree on where their judged range began (s), like ThemeLiveAuto.MEMORY_START_TOL_S. */
    static final double START_TOL_S = 3.0;
    private static final Object LOCK = new Object();

    private static final class Row {
        String song, vid;
        double relStart, relEnd, speed;
        long at;
    }

    private static boolean clean(String s) {
        return s != null && !s.isEmpty() && s.indexOf('\t') < 0 && s.indexOf('\n') < 0 && s.indexOf('\r') < 0;
    }

    private static boolean sane(double relStart, double relEnd, double speed) {
        return Double.isFinite(relStart) && Double.isFinite(relEnd) && Double.isFinite(speed) && speed > 0.5 && speed < 2.0
                && relStart >= -2.0 && relStart <= MAX_START_S
                && relEnd - relStart >= MIN_LEN_S && relEnd - relStart <= MAX_LEN_S;
    }

    private static List<Row> read(File f) {
        List<Row> out = new ArrayList<Row>();
        try {
            if (f == null || !f.isFile() || f.length() > 400_000L) return out;
            for (String line : new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8).split("\n")) {
                try {
                    String[] c = line.trim().split("\t");
                    if (c.length < 7 || !"v1".equals(c[0])) continue;
                    Row r = new Row();
                    r.song = c[1];
                    r.vid = c[2];
                    r.relStart = Double.parseDouble(c[3]);
                    r.relEnd = Double.parseDouble(c[4]);
                    r.speed = Double.parseDouble(c[5]);
                    r.at = Long.parseLong(c[6]);
                    if (clean(r.song) && clean(r.vid) && sane(r.relStart, r.relEnd, r.speed)) out.add(r);
                } catch (RuntimeException badLine) {
                    // one bad line never costs the others
                }
            }
        } catch (Throwable bad) {
            out.clear();
        }
        return out;
    }

    /**
     * Writes this verified episode's row (replacing an older row of the same song, episode and speed). True when
     * the row is on disk. Never throws.
     */
    static boolean remember(File dir, String song, String vid, double relStart, double relEnd, double speed, long nowMs) {
        try {
            if (dir == null || !clean(song) || !clean(vid) || !sane(relStart, relEnd, speed)) return false;
            synchronized (LOCK) {
                if (!dir.isDirectory() && !dir.mkdirs()) return false;
                File f = new File(dir, FILE);
                List<Row> rows = read(f);
                List<Row> keep = new ArrayList<Row>();
                for (Row r : rows) {
                    if (r.song.equals(song) && r.vid.equals(vid) && Math.abs(r.speed - speed) <= SPEED_TOL) continue;
                    keep.add(r);
                }
                Row n = new Row();
                n.song = song;
                n.vid = vid;
                n.relStart = relStart;
                n.relEnd = relEnd;
                n.speed = speed;
                n.at = nowMs;
                keep.add(n);
                while (keep.size() > MAX_ROWS) keep.remove(0);
                StringBuilder sb = new StringBuilder();
                for (Row r : keep) {
                    sb.append(String.format(Locale.US, "v1\t%s\t%s\t%.3f\t%.3f\t%.4f\t%d\n",
                            r.song, r.vid, r.relStart, r.relEnd, r.speed, r.at));
                }
                File tmp = new File(dir, FILE + ".tmp");
                Files.write(tmp.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));
                if (!tmp.renameTo(f)) {
                    if (f.exists() && !f.delete()) return false;
                    if (!tmp.renameTo(f)) return false;
                }
                return true;
            }
        } catch (Throwable bad) {
            return false;
        }
    }

    /**
     * What the other measured episodes say about this song at this speed: {earliest delivered start, earliest
     * delivered end, episodes}, both in seconds after the song's first second. Null unless at least
     * {@link #MIN_EPISODES} episodes other than {@code vid} (the most recent {@link #KEEP_EPISODES}) agree on the
     * end within {@link #END_TOL_S} and on the start within {@link #START_TOL_S}. The delivered start is always the
     * playing episode's own; the remembered one is the yardstick for "does this episode begin like the others".
     * A range judged from later in the song is not stored at all ({@link #MAX_START_S}): TV round ZTi, Mushi-Shi
     * S1E4 was judged 28.7-80.7 (a non-song stretch after 20 s). Such a row says the seconds before it were NOT
     * song, so it can neither move another episode's start nor vouch for skipping from the song's first second
     * (review of SP-138). Never throws.
     */
    static double[] recall(File dir, String song, String vid, double speed) {
        try {
            if (dir == null || !clean(song) || !(speed > 0)) return null;
            List<Row> rows;
            synchronized (LOCK) {
                rows = read(new File(dir, FILE));
            }
            Map<String, Row> byEpisode = new LinkedHashMap<String, Row>();
            for (Row r : rows) {
                if (!r.song.equals(song) || Math.abs(r.speed - speed) > SPEED_TOL) continue;
                if (vid != null && r.vid.equals(vid)) continue;
                Row had = byEpisode.get(r.vid);
                if (had == null || r.at >= had.at) {
                    byEpisode.remove(r.vid);
                    byEpisode.put(r.vid, r);
                }
            }
            List<Row> recent = new ArrayList<Row>(byEpisode.values());
            java.util.Collections.sort(recent, new java.util.Comparator<Row>() {
                @Override public int compare(Row a, Row b) {
                    return a.at < b.at ? -1 : a.at > b.at ? 1 : 0;
                }
            });
            while (recent.size() > KEEP_EPISODES) recent.remove(0);
            if (recent.size() < MIN_EPISODES) return null;
            double minEnd = Double.MAX_VALUE, maxEnd = -Double.MAX_VALUE;
            double maxStart = -Double.MAX_VALUE, minStart = Double.MAX_VALUE;
            for (Row r : recent) {
                minEnd = Math.min(minEnd, r.relEnd);
                maxEnd = Math.max(maxEnd, r.relEnd);
                maxStart = Math.max(maxStart, r.relStart);
                minStart = Math.min(minStart, r.relStart);
            }
            if (maxEnd - minEnd > END_TOL_S + 1e-9) return null;
            if (maxStart - minStart > START_TOL_S + 1e-9) return null;
            if (!(minEnd - maxStart >= MIN_LEN_S)) return null;
            return new double[]{minStart, minEnd, recent.size()};
        } catch (Throwable bad) {
            return null;
        }
    }
}
