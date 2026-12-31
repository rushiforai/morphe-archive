package app.tikkamasalla.stremio.introskip;

import app.tikkamasalla.stremio.oneahead.ListenerSource;
import app.tikkamasalla.stremio.oneahead.OneAheadResult;
import app.tikkamasalla.stremio.oneahead.OneAheadShow;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * "Test: skip sources" switch (pure, no Android classes). One predicate decides, by source tag,
 * which candidate segments a testing mode withholds from the merge. Lookups and background jobs
 * still run and log; only their segments are kept out, so the sources that remain behave as if
 * the others had found nothing. {@link #ALL} withholds nothing and is today's behaviour.
 */
public final class TestSources {
    public static final String ALL = "all";
    public static final String NO_CHAPTERS = "no-chapters";
    public static final String DEVICE_ONLY = "device-only";
    public static final String DB_ONLY = "db-only";
    /** Per-part modes: exactly one part acts (see {@link #partOf}); every other tagged source is withheld. */
    public static final String CHAPTERS_ONLY = "chapters-only";
    public static final String TEXT_ONLY = "text-only";
    public static final String THEME_ONLY = "theme-only";
    public static final String LISTENER_ONLY = "listener-only";
    public static final String DETECTOR_ONLY = "detector-only";

    /** The chapter marks of the file, and anything derived from them ("chapter ...", tail-chapter). */
    public static final int CHAPTER = 1;
    /** Online databases (TheIntroDB, IntroDB.app, SkipDB, AniSkip) and the owner's own times. */
    public static final int DATABASE = 2;
    /** Chapter marks borrowed from another release of the episode (audio-verified). */
    public static final int BORROWED = 3;
    /** On-device results: audio detector, theme backup, credits text, subtitle and live cue previews, the look-ahead listener's intro match. */
    public static final int DEVICE = 4;
    /** Inferred from what remains (post-ed-tail) or unknown: never withheld by tag. */
    public static final int OTHER = 0;

    /** Parts: the finer split of the kinds, for the per-part modes. {@link #PART_OTHER} is never withheld. */
    public static final int PART_OTHER = 0, PART_CHAPTER = 1, PART_DATABASE = 2, PART_BORROWED = 3,
            PART_TEXT = 4, PART_THEME = 5, PART_LISTENER = 6, PART_DETECTOR = 7, PART_CUE = 8;

    private TestSources() {
    }

    /** Stored value to one of the modes; anything unknown is {@link #ALL}. */
    public static String normalize(String stored) {
        if (NO_CHAPTERS.equals(stored) || DEVICE_ONLY.equals(stored) || DB_ONLY.equals(stored)
                || onlyPart(stored) > 0) {
            return stored;
        }
        return ALL;
    }

    /** The one part a per-part mode lets act; 0 for All, the four classic modes and unknown values. */
    public static int onlyPart(String mode) {
        if (CHAPTERS_ONLY.equals(mode)) return PART_CHAPTER;
        if (TEXT_ONLY.equals(mode)) return PART_TEXT;
        if (THEME_ONLY.equals(mode)) return PART_THEME;
        if (LISTENER_ONLY.equals(mode)) return PART_LISTENER;
        if (DETECTOR_ONLY.equals(mode)) return PART_DETECTOR;
        return PART_OTHER;
    }

    /** The part a source tag belongs to: the on-device kind split into text, theme, listener, detector and cues. */
    public static int partOf(String source) {
        int kind = kindOf(source);
        if (kind == CHAPTER) return PART_CHAPTER;
        if (kind == DATABASE) return PART_DATABASE;
        if (kind == BORROWED) return PART_BORROWED;
        if (kind != DEVICE) return PART_OTHER;
        if (OneAheadResult.TEXT.equals(source)) return PART_TEXT;
        if (OneAheadResult.THEME.equals(source)) return PART_THEME;
        if (ListenerSource.SOURCE.equals(source)) return PART_LISTENER;
        String s = source.toLowerCase(Locale.US);
        if (s.startsWith("subtitle-cue") || s.startsWith("live-cue") || "sub-recap".equals(s)) return PART_CUE;
        return PART_DETECTOR;
    }

    public static int kindOf(String source) {
        if (source == null) return OTHER;
        String s = source.toLowerCase(Locale.US);
        if (s.startsWith("aniskip") || s.startsWith("introdb") || s.startsWith("skipdb")
                || OwnTimes.isOwn(source)) {
            return DATABASE;
        }
        if (source.startsWith("chapter ") || s.startsWith("tail-chapter")) return CHAPTER;
        if (OneAheadResult.BORROWED.equals(source)) return BORROWED;
        if (OneAheadShow.isOneAhead(source) || s.startsWith("subtitle-cue") || s.startsWith("live-cue")
                || "sub-recap".equals(s) || ListenerSource.SOURCE.equals(source)) {
            return DEVICE;
        }
        return OTHER;
    }

    /** True when the mode withholds sources of this kind. */
    public static boolean withholdsKind(String mode, int kind) {
        if (kind == OTHER) return false;
        String m = normalize(mode);
        if (ALL.equals(m)) return false;
        int only = onlyPart(m);
        // A part mode: chapters act only in chapters-only; the on-device kind is judged per source by withholds().
        if (only > 0) return kind != CHAPTER || only != PART_CHAPTER;
        if (kind == CHAPTER) return true; // every non-all mode ignores the file's chapter marks
        if (NO_CHAPTERS.equals(m)) return false;
        if (DEVICE_ONLY.equals(m)) return kind == DATABASE || kind == BORROWED;
        return kind == DEVICE || kind == BORROWED; // db-only
    }

    public static boolean withholds(String mode, String source) {
        int only = onlyPart(normalize(mode));
        if (only > 0) {
            int part = partOf(source);
            return part != PART_OTHER && part != only;
        }
        return withholdsKind(mode, kindOf(source));
    }

    /**
     * The hand-off string the external player receives (OneAheadShow.encode), filtered by mode:
     * unchanged for all and when nothing in it is withheld; null when nothing is left.
     */
    public static String filterHandoff(String mode, String encoded) {
        if (encoded == null || ALL.equals(normalize(mode))) return encoded;
        OneAheadShow.Handoff h = OneAheadShow.decode(encoded);
        if (h == null) return encoded;
        List<OneAheadShow.Seg> kept = new ArrayList<OneAheadShow.Seg>();
        for (OneAheadShow.Seg s : h.segs) if (!withholds(mode, s.source)) kept.add(s);
        if (kept.size() == h.segs.size()) return encoded;
        return kept.isEmpty() ? null : OneAheadShow.encode(h.size, h.hash, h.durSec, kept);
    }
}
