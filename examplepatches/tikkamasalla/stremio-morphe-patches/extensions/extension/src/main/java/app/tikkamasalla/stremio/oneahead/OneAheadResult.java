package app.tikkamasalla.stremio.oneahead;

import java.util.ArrayList;
import java.util.List;

/** Result handed to the next job (skip wiring): segments for the lowest skip source. */
public final class OneAheadResult {
    public static final String SOURCE = "One-ahead";
    public static final String BORROWED = "Borrowed chapters";
    /** The text-scan result stored beside the audio detector result (credits start only). */
    public static final String TEXT = "text";
    /** Theme-song backup inside the one-ahead job: same lowest priority, never auto over real sources. */
    public static final String THEME = "One-ahead themes";
    /** Bump when Detector gates/config change in a way that can move an edge. */
    public static final int DETECTOR_VERSION = 5;

    public static final class Segment {
        public final String type; // "intro" or "credits"
        public final double start, end;
        public final String source;
        public final boolean eofAgree;
        /** How many references agreed (Detector refCount); 0 when unknown (old files). */
        public final int refCount;
        /** True when the start had a silence edge (start_trough/start_at_trough). */
        public final boolean startTrough;
        /** SP-261b: true on early head-only stores until the job's final store replaces/clears it. */
        public final boolean provisional;
        public Segment(String type, double start, double end, boolean eofAgree) {
            this(type, start, end, eofAgree, SOURCE, 0, false, false);
        }
        public Segment(String type, double start, double end, boolean eofAgree, String source) {
            this(type, start, end, eofAgree, source, 0, false, false);
        }
        public Segment(String type, double start, double end, boolean eofAgree, String source,
                       int refCount, boolean startTrough) {
            this(type, start, end, eofAgree, source, refCount, startTrough, false);
        }
        public Segment(String type, double start, double end, boolean eofAgree, String source,
                       int refCount, boolean startTrough, boolean provisional) {
            this.type = type; this.start = start; this.end = end; this.eofAgree = eofAgree; this.source = source;
            this.refCount = refCount; this.startTrough = startTrough; this.provisional = provisional;
        }
    }

    public final String videoId;
    public final long fileSize, headHash;
    public final int detectorVersion;
    public final List<Segment> segments = new ArrayList<>();
    /** The measured file's own duration, for the external hand-off; 0 on a result loaded from disk. */
    public double fileDurationSec;
    /** SP-354: the worker sets it when the intro is a tight detector span (SP-353 edge test); stored with the record. */
    public boolean introTight;
    /** CR-3: the same for the credits; only for the write that carries it, never stored. */
    public transient boolean creditsTight;
    /** SP-354: the record holds the theme stage's song and no finished worker run: the audio job (credits) is still due. */
    public boolean songOnly;

    public OneAheadResult(String videoId, long fileSize, long headHash, int detectorVersion) {
        this.videoId = videoId; this.fileSize = fileSize; this.headHash = headHash;
        this.detectorVersion = detectorVersion;
    }

    /** A result applies only to the same file identity it was measured on. */
    public boolean appliesTo(long size, long hash) {
        return fileSize != 0 && fileSize == size && headHash != 0 && headHash == hash
                && detectorVersion == DETECTOR_VERSION;
    }

    static OneAheadResult fromDetector(String videoId, EpisodeFeatures target, Detector.Result r) {
        OneAheadResult out = new OneAheadResult(videoId, target.fileSize, target.headHash, DETECTOR_VERSION);
        out.fileDurationSec = target.duration;
        for (Detector.Segment s : r.segments)
            out.segments.add(new Segment(s.type, s.start, s.end, s.gates.contains("eof_agree"),
                    SOURCE, s.refCount,
                    s.gates.contains("start_trough") || s.gates.contains("start_at_trough")));
        return out;
    }
}
