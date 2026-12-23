package app.tikkamasalla.stremio.oneahead.demux;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Matroska over byte ranges. Index from Cues, or a search over Cluster timestamps when there are
 * none. Reads clusters in a flat walk, so known-size and unknown-size clusters are the same case,
 * keeps only the chosen track's frames and skips everything else without holding it.
 */
final class MkvDemuxer implements Demuxer {
    private static final int ID_EBML = 0x1A45DFA3, ID_SEGMENT = 0x18538067, ID_SEEKHEAD = 0x114D9B74,
            ID_SEEK = 0x4DBB, ID_SEEKID = 0x53AB, ID_SEEKPOS = 0x53AC, ID_INFO = 0x1549A966,
            ID_SCALE = 0x2AD7B1, ID_DURATION = 0x4489, ID_TRACKS = 0x1654AE6B, ID_CUES = 0x1C53BB6B,
            ID_CLUSTER = 0x1F43B675, ID_CHAPTERS = 0x1043A770, ID_TAGS = 0x1254C367, ID_ATTACH = 0x1941A469,
            ID_TIMECODE = 0xE7, ID_SIMPLE = 0xA3, ID_GROUP = 0xA0, ID_BLOCK = 0xA1, ID_REFBLOCK = 0xFB,
            ID_VOID = 0xEC, ID_CRC = 0xBF, ID_PREVSIZE = 0xAB, ID_POSITION = 0xA7, ID_SILENT = 0x5854,
            ID_BLOCKDUR = 0x9B, ID_DISCARD = 0x75A2, ID_ADDITIONS = 0x75A1;
    private static final int META_CHUNK = 256 * 1024, PROBE_CHUNK = 128 * 1024;
    /**
     * Bytes per request while walking clusters. Smaller skips more video and makes more requests. A window
     * is mostly read through anyway (measured: 83.5% of the span at 1 MiB on a 4K remux, 96% on a WEB-DL), and
     * 0.16-0.25 s per request capped 1 MiB requests at 3.4-4 MB/s. The buffer is this size whatever the file.
     */
    int streamChunk = 4 * 1024 * 1024;
    /**
     * SP-77j: bytes past the window end the last chunk of a window read may still fetch.
     * Enough for the next element header plus the timestamp that stops the walk; the walk
     * itself still stops on cluster/block time, so delivered audio is unchanged.
     */
    static final int WINDOW_END_MARGIN = 64 * 1024;
    /**
     * SP-77j: the last-chunk cap never shrinks a fetch below this. Bounds the extra
     * requests when the density estimate runs low on a denser-than-average stretch.
     */
    static final int WINDOW_END_FLOOR = 256 * 1024;
    /** SP-77j: files averaging less than this keep full chunks (nothing to save). */
    static final double WINDOW_END_MIN_DENSITY = 32 * 1024; // bytes per second
    /** Audio may sit in the cluster before the one its time points at. */
    private static final long SKEW_US = 1_000_000;
    private static final long PROBE_SCAN_LIMIT = 64L * 1024 * 1024, MAX_ELEMENT = 32L * 1024 * 1024, MAX_BLOCK = 8L * 1024 * 1024;
    /** Search stops once it is this close before the target. */
    private static final long SEARCH_TOLERANCE_US = 30_000_000, SEARCH_TOLERANCE_NO_CHAIN_US = 8_000_000;
    /** Header reads spent walking cluster sizes towards a window start. */
    private static final int CHAIN_STEPS = 48, CHAIN_CHUNK = 4 * 1024;
    /**
     * A keyframe lookup walks element headers and skips the bodies. Headers sit one block apart, so a 4 KB
     * request per header meant one request per block (hundreds, 15-17 s on the device). The first request is
     * small because the keyframe is usually the first block after the Cue; the chunk grows with the bytes
     * walked, so a long walk costs a handful of requests and reads through at most the scan cap.
     */
    private static final long KEYFRAME_SCAN_CAP = 8L * 1024 * 1024;
    private static final int KEYFRAME_CHUNK_FIRST = 64 * 1024, KEYFRAME_CHUNK_MID = 256 * 1024, KEYFRAME_CHUNK_MAX = 1024 * 1024;
    private static final long KEYFRAME_MID_AFTER = 64 * 1024, KEYFRAME_MAX_AFTER = 512 * 1024, KEYFRAME_SOFT_END_MARGIN = 4 * 1024;

    private final RangeInput in;
    private final DemuxLog log;
    private final List<TrackInfo> tracks = new ArrayList<>();
    private final KeyframeLog keyframes = new KeyframeLog();
    private final TreeMap<Long, Long> index = new TreeMap<>(); // first time in a cluster (ticks) to byte position
    private final List<long[]> seeks = new ArrayList<>();
    private long segData, segEnd = -1, firstCluster = -1;
    private long scaleNs = 1_000_000;
    private double durationTicks = -1;
    private int videoTrack = -1;
    private boolean hasCues, unknownSizeSeen;
    private TrackInfo audio;
    private TrackInfo videoInfo;
    /** Test hook: behave as if the file had no Cues. */
    static boolean ignoreCues;

    MkvDemuxer(RangeSource source, DemuxLog log) {
        this(new RangeInput(source, META_CHUNK), log);
    }

    /** SPEED-1: over the input the container was recognised with, so its first bytes are not asked for twice. */
    MkvDemuxer(RangeInput in, DemuxLog log) {
        this.in = in;
        this.log = log;
    }

    @Override
    public List<TrackInfo> tracks() {
        return tracks;
    }

    @Override
    public void select(TrackInfo track) {
        audio = track;
    }

    @Override
    public void setFetchCeiling(long startBytes, long ceilingBytes) {
        in.setFetchCeiling(startBytes, ceilingBytes);
    }

    @Override
    public String videoMime() {
        return videoInfo == null ? null : videoInfo.mime;
    }

    @Override
    public byte[] videoCodecPrivate() {
        return videoInfo == null ? null : videoInfo.codecPrivate;
    }

    @Override
    public int videoNalLengthSize() {
        return videoInfo == null ? 0 : videoInfo.nalLengthSize;
    }

    @Override
    public int videoWidth() {
        return videoInfo == null ? 0 : videoInfo.videoWidth;
    }

    @Override
    public int videoHeight() {
        return videoInfo == null ? 0 : videoInfo.videoHeight;
    }

    /** NAL length size from avcC/hvcC CodecPrivate; 0 when not AVC/HEVC or bad. */
    static void fillVideoNalSize(TrackInfo t) {
        if (t == null || t.codecPrivate == null) {
            if (t != null) {
                t.nalLengthSize = 0;
            }
            return;
        }
        if ("video/avc".equals(t.mime)) {
            VideoConfig.AvcC c = VideoConfig.parseAvcC(t.codecPrivate);
            t.nalLengthSize = c == null ? 0 : c.nalLengthSize;
        } else if ("video/hevc".equals(t.mime)) {
            VideoConfig.HvcC c = VideoConfig.parseHvcC(t.codecPrivate);
            t.nalLengthSize = c == null ? 0 : c.nalLengthSize;
        } else {
            t.nalLengthSize = 0;
        }
    }

    @Override
    public KeyframeLog keyframes() {
        return keyframes;
    }

    @Override
    public double durationSec() {
        return durationTicks < 0 ? -1 : durationTicks * scaleNs / 1e9;
    }

    private long toUs(long ticks) {
        return ticks * scaleNs / 1000;
    }

    private long toTicks(long us) {
        return Math.max(0, us) * 1000 / scaleNs;
    }

    // ------------------------------------------------------------------ head

    /** An element header read at the cursor: id, size (-1 unknown) and the cursor left on the body. */
    private int headerId;
    private long headerSize;

    private boolean readHeader() throws DemuxException {
        if (!in.ensure(1)) return false;
        int il = Ebml.idLen(in.buf()[in.off()]);
        if (il == 0 || !in.ensure(il + 1)) return false;
        int sl = Ebml.sizeLen(in.buf()[in.off() + il]);
        if (sl == 0 || !in.ensure(il + sl)) return false;
        headerId = Ebml.id(in.buf(), in.off(), il);
        headerSize = Ebml.vint(in.buf(), in.off() + il, sl);
        in.skip(il + sl);
        return true;
    }

    private byte[] readBody(long size) throws DemuxException {
        if (size > MAX_ELEMENT) throw new DemuxException(DemuxException.Kind.UNSUPPORTED, "metadata too large: " + size);
        return in.readBytes((int) size);
    }

    @Override
    public void open() throws DemuxException {
        in.seek(0);
        if (!readHeader() || headerId != ID_EBML || headerSize < 0) {
            throw new DemuxException(DemuxException.Kind.UNSUPPORTED, "not Matroska");
        }
        in.skip(headerSize);
        if (!readHeader() || headerId != ID_SEGMENT) throw new DemuxException(DemuxException.Kind.MALFORMED, "no Segment");
        segData = in.pos();
        if (headerSize >= 0) segEnd = segData + headerSize;

        boolean haveInfo = false, haveTracks = false;
        byte[] cues = null; // Parsed last: it needs the timestamp scale and the video track.
        for (int i = 0; i < 128; i++) {
            long at = in.pos();
            if (!readHeader()) break;
            if (headerId == ID_CLUSTER) {
                firstCluster = at;
                break;
            }
            if (headerSize < 0) break;
            if (headerId == ID_SEEKHEAD) {
                visitedSeekHeads.add(at);
                parseSeekHead(readBody(headerSize));
            } else if (headerId == ID_INFO) haveInfo = parseInfo(readBody(headerSize));
            else if (headerId == ID_TRACKS) haveTracks = parseTracks(readBody(headerSize));
            else if (headerId == ID_CUES) cues = readBody(headerSize);
            else in.skip(headerSize);
        }
        // The first SeekHead may point to the rest, including a second SeekHead near the end.
        for (int s = 0; s < seeks.size() && s < 64; s++) {
            int id = (int) seeks.get(s)[0];
            long at = segData + seeks.get(s)[1];
            boolean wanted = (id == ID_SEEKHEAD && !visitedSeekHeads.contains(at))
                    || (id == ID_INFO && !haveInfo) || (id == ID_TRACKS && !haveTracks) || (id == ID_CUES && cues == null);
            if (!wanted || at < segData || (in.source.length() >= 0 && at >= in.source.length())) continue;
            in.seek(at);
            if (!readHeader() || headerId != id || headerSize < 0 || headerSize > MAX_ELEMENT) continue;
            byte[] body = readBody(headerSize);
            if (id == ID_SEEKHEAD) {
                visitedSeekHeads.add(at);
                parseSeekHead(body);
            } else if (id == ID_INFO) haveInfo = parseInfo(body);
            else if (id == ID_TRACKS) haveTracks = parseTracks(body);
            else cues = body;
        }
        if (!haveTracks) throw new DemuxException(DemuxException.Kind.MALFORMED, "no Tracks");
        parseCues(cues);
        if (firstCluster < 0) {
            long[] hit = findCluster(segData, in.source.length() < 0 ? PROBE_SCAN_LIMIT : in.source.length() - segData);
            if (hit == null) throw new DemuxException(DemuxException.Kind.MALFORMED, "no Cluster");
            firstCluster = hit[0];
        }
        if (durationTicks < 0) findEndFromTail();
    }

    private final List<Long> visitedSeekHeads = new ArrayList<>();

    private void parseSeekHead(byte[] b) {
        if (b == null) return;
        for (Ebml e = new Ebml(b, 0, b.length); e.next(); ) {
            if (e.id != ID_SEEK) continue;
            long id = -1, pos = -1;
            for (Ebml c = e.children(); c.next(); ) {
                if (c.id == ID_SEEKID && c.size <= 4) id = c.uint();
                else if (c.id == ID_SEEKPOS && c.size <= 8) pos = c.uint();
            }
            if (id >= 0 && pos >= 0) seeks.add(new long[]{id, pos});
        }
    }

    private boolean parseInfo(byte[] b) {
        if (b == null) return false;
        for (Ebml e = new Ebml(b, 0, b.length); e.next(); ) {
            if (e.id == ID_SCALE && e.size <= 8) scaleNs = Math.max(1, Math.min(1_000_000_000L, e.uint()));
            else if (e.id == ID_DURATION) durationTicks = e.floating();
        }
        return true;
    }

    private boolean parseTracks(byte[] b) {
        if (b == null) return false;
        for (Ebml e = new Ebml(b, 0, b.length); e.next(); ) {
            if (e.id != 0xAE) continue;
            TrackInfo t = new TrackInfo();
            t.language = "eng"; // The specification's default when the element is absent.
            int type = -1;
            String ietf = null;
            boolean sawChannels = false;
            for (Ebml c = e.children(); c.next(); ) {
                switch (c.id) {
                    case 0xD7: t.number = (int) c.uint(); break;
                    case 0x83: type = (int) c.uint(); break;
                    case 0x86: t.codecId = c.string(); break;
                    case 0x63A2: t.codecPrivate = java.util.Arrays.copyOfRange(c.b, c.body, c.body + (int) c.size); break;
                    case 0x23E383: t.defaultDurationNs = c.uint(); break;
                    case 0x22B59C: t.language = c.string(); break;
                    case 0x22B59D: ietf = c.string(); break;
                    case 0x536E: t.name = c.string(); break;
                    case 0x88: t.isDefault = c.uint() != 0; break;
                    case 0x55AF: t.commentary = c.uint() != 0; break;
                    case 0x55AC: t.visualImpaired = c.uint() != 0; break;
                    case 0x56AA: t.codecDelayNs = c.uint(); break;
                    case 0x56BB: t.seekPreRollNs = c.uint(); break;
                    case 0xE1:
                        double rate = -1, output = -1;
                        for (Ebml a = c.children(); a.next(); ) {
                            if (a.id == 0xB5) rate = a.floating();
                            else if (a.id == 0x78B5) output = a.floating();
                            else if (a.id == 0x9F) { t.channels = (int) a.uint(); sawChannels = true; }
                            else if (a.id == 0x6264) t.bitDepth = (int) a.uint();
                        }
                        double shown = output > 0 ? output : rate;
                        t.sampleRate = shown > 0 ? (int) Math.round(shown) : 8000;
                        break;
                    case 0xE0:
                        for (Ebml v = c.children(); v.next(); ) {
                            if (v.id == 0xB0) t.videoWidth = (int) v.uint();
                            else if (v.id == 0xBA) t.videoHeight = (int) v.uint();
                        }
                        break;
                    case 0x6D80: parseEncodings(c, t); break;
                    default: break;
                }
            }
            if (ietf != null && !ietf.isEmpty()) t.language = ietf;
            int pcmEnc = PcmAudioDecoder.matroskaEncoding(t.codecId, t.bitDepth);
            if (pcmEnc != PcmAudioDecoder.ENCODING_INVALID) {
                if (!sawChannels) t.channels = 1; // Matroska Audio.Channels default is 1.
                if (t.channels >= 1 && t.channels <= PcmAudioDecoder.MAX_CHANNELS
                        && t.sampleRate > 0 && t.sampleRate <= PcmAudioDecoder.MAX_SAMPLE_RATE) {
                    t.mime = PcmAudioDecoder.MIME;
                    t.pcmEncoding = pcmEnc;
                }
            } else {
                t.mime = TrackInfo.mimeOfMatroska(t.codecId);
            }
            if (type == 1 && videoTrack < 0) {
                videoTrack = t.number;
                fillVideoNalSize(t);
                videoInfo = t;
            } else if (type == 2) tracks.add(t);
        }
        return true;
    }

    private static void parseEncodings(Ebml encodings, TrackInfo t) {
        for (Ebml e = encodings.children(); e.next(); ) {
            if (e.id != 0x6240) continue;
            long scope = 1, kind = 0, algo = 0;
            byte[] settings = null;
            boolean encrypted = false;
            for (Ebml c = e.children(); c.next(); ) {
                if (c.id == 0x5032) scope = c.uint();
                else if (c.id == 0x5033) kind = c.uint();
                else if (c.id == 0x5035) encrypted = true;
                else if (c.id == 0x5034) {
                    for (Ebml z = c.children(); z.next(); ) {
                        if (z.id == 0x4254) algo = z.uint();
                        else if (z.id == 0x4255) settings = java.util.Arrays.copyOfRange(z.b, z.body, z.body + (int) z.size);
                    }
                }
            }
            if (encrypted || kind != 0 || algo != 3 || (scope & 1) == 0) t.unreadable = true;
            else t.stripPrefix = settings;
        }
    }

    private void parseCues(byte[] b) {
        if (b == null || ignoreCues) return;
        long lastCluster = -1;
        for (Ebml e = new Ebml(b, 0, b.length); e.next(); ) {
            if (e.id != 0xBB) continue;
            long time = -1, position = -1;
            boolean video = false;
            for (Ebml c = e.children(); c.next(); ) {
                if (c.id == 0xB3) time = c.uint();
                else if (c.id == 0xB7) {
                    for (Ebml p = c.children(); p.next(); ) {
                        if (p.id == 0xF7) video |= p.uint() == videoTrack;
                        else if (p.id == 0xF1 && position < 0) position = p.uint();
                    }
                }
            }
            if (time < 0 || position < 0) continue;
            long at = segData + position;
            if (at < segData || (in.source.length() >= 0 && at >= in.source.length())) continue; // Truncated file: index runs past it.
            if (video) keyframes.addIndexed(toUs(time), at);
            if (at != lastCluster && !index.containsKey(time)) index.put(time, at);
            lastCluster = at;
        }
        hasCues = !index.isEmpty();
    }

    // ------------------------------------------------------------------ finding clusters without Cues

    /** Finds the first real Cluster at or after from, scanning at most limit bytes. {position, ticks} or null. */
    private long[] findCluster(long from, long limit) throws DemuxException {
        in.setChunk(PROBE_CHUNK);
        in.setSoftEnd(-1);
        in.seek(from);
        long end = from + limit;
        scan:
        while (in.pos() < end) {
            if (!in.ensure(32) && in.buffered() < 8) return null;
            byte[] b = in.buf();
            int o = in.off(), n = (int) Math.min(in.buffered(), end - in.pos());
            for (int i = 0; i + 8 <= n; i++) {
                if (b[o + i] != 0x1F || b[o + i + 1] != 0x43 || (b[o + i + 2] & 0xFF) != 0xB6 || (b[o + i + 3] & 0xFF) != 0x75) continue;
                long at = in.pos() + i;
                in.seek(at);
                long[] hit = checkCluster(at);
                if (hit != null) return hit;
                in.seek(at + 1); // Video data can look like the ID: go on behind it.
                continue scan;
            }
            in.skip(Math.max(1, n - 7));
        }
        return null;
    }

    /** With the cursor on a Cluster ID: {position, ticks} if the children look right, else null. */
    private long[] checkCluster(long at) throws DemuxException {
        if (!in.ensure(64) && in.buffered() < 16) return null;
        byte[] b = in.buf();
        int o = in.off(), n = in.buffered();
        int sl = Ebml.sizeLen(b[o + 4]);
        if (sl == 0 || 4 + sl >= n) return null;
        long size = Ebml.vint(b, o + 4, sl);
        long limit = Math.max(segEnd, in.source.length());
        if (size >= 0 && limit >= 0 && at + size > limit) return null;
        Ebml e = new Ebml(b, o + 4 + sl, o + n);
        for (int i = 0; i < 3 && e.next(); i++) {
            if (e.id == ID_TIMECODE && e.size >= 1 && e.size <= 8) {
                unknownSizeSeen |= size < 0;
                long ticks = e.uint();
                return durationTicks > 0 && ticks > durationTicks * 1.05 + toTicks(60_000_000) ? null : new long[]{at, ticks};
            }
            if (e.id != ID_CRC && e.id != ID_VOID) return null;
        }
        return null;
    }

    private void findEndFromTail() throws DemuxException {
        long total = in.source.length();
        if (total < 0) return;
        for (long span = 4L * 1024 * 1024; span <= PROBE_SCAN_LIMIT; span *= 4) {
            long from = Math.max(firstCluster, total - span);
            long[] last = null, hit;
            long at = from;
            while ((hit = findCluster(at, total - at)) != null) {
                last = hit;
                at = hit[0] + 4;
            }
            if (last != null) {
                ReadStats scratch = new ReadStats();
                walk(last[0], Long.MIN_VALUE, Long.MAX_VALUE, null, scratch);
                durationTicks = Math.max(last[1], lastTick);
                log.log("duration from tail: " + durationSec());
                return;
            }
            if (from == firstCluster) return;
        }
    }

    /** A cluster position at or before target, narrowed by interpolation over cluster timestamps. */
    private long searchCluster(long targetTicks) throws DemuxException {
        long total = in.source.length();
        if (total < 0 || durationTicks <= 0) return firstCluster;
        long loPos = firstCluster, loTick = 0, hiPos = total, hiTick = (long) durationTicks;
        Map.Entry<Long, Long> known = index.floorEntry(targetTicks);
        if (known != null) {
            loTick = known.getKey();
            loPos = known.getValue();
        }
        known = index.higherEntry(targetTicks);
        if (known != null) {
            hiTick = known.getKey();
            hiPos = known.getValue();
        }
        long spent = 0;
        for (int step = 0; step < 16 && spent < PROBE_SCAN_LIMIT; step++) {
            long tolerance = toTicks(unknownSizeSeen ? SEARCH_TOLERANCE_NO_CHAIN_US : SEARCH_TOLERANCE_US);
            if (targetTicks - loTick <= tolerance) break;
            long width = hiPos - loPos;
            if (width <= PROBE_CHUNK) break;
            double f = hiTick > loTick ? (double) (targetTicks - loTick) / (hiTick - loTick) : 0.5;
            long guess = loPos + (long) (width * Math.max(0.0625, Math.min(0.9375, f)));
            long before = in.source.bytesFetched();
            long[] hit = findCluster(guess, Math.min(hiPos - guess, PROBE_SCAN_LIMIT));
            spent += in.source.bytesFetched() - before;
            if (hit == null) {
                hiPos = guess; // Nothing between the guess and the upper bound: a long cluster.
                continue;
            }
            index.put(hit[1], hit[0]);
            if (hit[1] <= targetTicks) {
                loPos = hit[0];
                loTick = hit[1];
            } else {
                hiPos = hit[0];
                hiTick = hit[1];
            }
        }
        log.log("cluster search: landed " + toUs(targetTicks - loTick) / 1000 + " ms before target, "
                + spent + " bytes");
        return loPos;
    }

    // ------------------------------------------------------------------ reading

    @Override
    public long estimateBytes(long fromUs, long endUs) {
        long total = in.source.length();
        if (hasCues) {
            Map.Entry<Long, Long> first = index.floorEntry(toTicks(fromUs - SKEW_US));
            Map.Entry<Long, Long> last = index.higherEntry(toTicks(endUs + SKEW_US));
            long a = first != null ? first.getValue() : firstCluster;
            long b = last != null ? last.getValue() : total;
            return b >= 0 ? Math.max(0, b - a) : -1;
        }
        double seconds = durationSec();
        if (total < 0 || seconds <= 0) return -1;
        return (long) ((total - firstCluster) * Math.min(1.0, (endUs - fromUs) / 1e6 / seconds));
    }

    @Override
    public ReadStats read(long fromUs, long endUs, FrameSink sink) throws DemuxException {
        ReadStats stats = new ReadStats();
        long startTicks = toTicks(fromUs - SKEW_US);
        long at = firstCluster;
        boolean usedCue = false;
        if (hasCues) {
            Map.Entry<Long, Long> e = index.floorEntry(startTicks);
            if (e != null) {
                if (toUs(startTicks - e.getKey()) <= SEARCH_TOLERANCE_US) {
                    at = e.getValue();
                    usedCue = true;
                } else {
                    // Sparse or stale Cues: the floor is minutes before the window, so a linear
                    // walk from there would fetch whole minutes of pre-window bytes (6x for a
                    // 20 s window). Narrow with the interpolating search instead, which uses
                    // the same index bounds; the walk below then starts near the window.
                    // usedCue stays false: a non-Cluster search result must not blame the Cues.
                    at = searchCluster(startTicks);
                }
            }
        } else if (toUs(startTicks) > SEARCH_TOLERANCE_US) {
            at = searchCluster(startTicks);
        }
        in.setSoftEnd(-1);
        try {
            sparseNote = "no why=" + (SparseReads.enabled ? "source" : "off");
            planEst = "-";
            walkedLong = SparseReads.enabled && in.source.streams();
            if (SparseReads.enabled && in.source.streams()) {
                walkChunk = PROBE_CHUNK;
                walkEnd = usedCue ? cueEnd(at, endUs) : at;
                boolean ranges = usedCue && sparsePays(at, walkEnd, fromUs, endUs);
                sparseNote = usedCue ? "no why=slower" : "no why=no-cues";
                if (ranges) {
                    // From the first Cue at or before the start: clusters without a Cue are found from the one before them.
                    SparseReads.Clusters ahead = new SparseReads.Clusters(in.source,
                            index.subMap(index.floorKey(startTicks), true, toTicks(endUs), true).values(),
                            in.source.length() > 0 ? in.source.length() : Long.MAX_VALUE, audio, scaleNs, endUs);
                    if (ahead.step()) {
                        in.sparse = ahead;
                        sparseNote = "yes";
                    } else {
                        sparseNote = "no why=server";
                    }
                }
            }
            // SPEED-1: with the next Cue this close, reading from the Cue costs less than the requests that would skip a cluster.
            Map.Entry<Long, Long> next = usedCue && walkChunk > 0 ? index.higherEntry(startTicks) : null;
            boolean near = in.sparse != null || next != null && next.getValue() > at && next.getValue() - at < 3L * 1024 * 1024;
            if (near && in.sparse == null) in.source.expect(walkEnd);
            in.setChunk(near ? walkChunk : CHAIN_CHUNK);
            in.seek(at);
            if (usedCue && !startsWithCluster()) {
                log.log("Cues point at no Cluster: dropping them");
                in.sparse = null;
                walkEnd = -1;
                in.source.expect(-1);
                hasCues = false;
                index.clear();
                at = searchCluster(startTicks);
                near = false;
                in.setChunk(CHAIN_CHUNK);
            }
            if (!near) at = chainForward(at, startTicks);
            Map.Entry<Long, Long> after = hasCues ? index.higherEntry(toTicks(endUs + 2 * SKEW_US)) : null;
            // A stale/backward Cue (remux with broken timestamps) can point at or before the walk
            // start; arming it as a hard stop would end the walk immediately or mid-window with
            // truncated=false. Only arm when strictly ahead of the walk start.
            long afterPos = (after != null && after.getValue() > at) ? after.getValue() : -1;
            if (walkChunk <= 0) in.setChunk(streamChunk);
            else if (in.sparse == null) in.source.expect(walkEnd);
            in.setSoftEnd(afterPos);
            walk(at, fromUs, endUs, sink, stats);
        } finally {
            if (in.sparse != null && in.sparse.misses > 0) sparseNote += " misses=" + in.sparse.misses;
            in.sparse = null;
            walkChunk = 0;
            in.source.expect(-1);
        }
        return stats;
    }

    /** SPEED-1: bytes taken per read while one long request (or the ranges fetched ahead) feeds the walk; 0 = a request per chunk. */
    private int walkChunk;
    /** SPEED-1: where the current long request may end. */
    private long walkEnd;
    private String sparseNote = "no why=none";

    @Override
    public String sparseNote() {
        return sparseNote + " plan=" + (sparseNote.startsWith("yes") ? "sparse" : walkedLong ? "long" : "legacy") + " est_s=" + planEst;
    }

    /** About where the window ends: between the Cues around its end, by time. */
    private long cueEnd(long at, long endUs) {
        Map.Entry<Long, Long> a = index.floorEntry(toTicks(endUs)), b = index.higherEntry(toTicks(endUs));
        if (a == null) return at;
        // Past the last Cue: the file's own end.
        long tick = b != null ? b.getKey() : (long) durationTicks, end = b != null ? b.getValue() : in.source.length();
        if (end <= a.getValue() || tick <= a.getKey()) return a.getValue() + WINDOW_END_FLOOR;
        double part = Math.min(1, (double) (toTicks(endUs) - a.getKey()) / (tick - a.getKey()));
        return a.getValue() + (long) (part * (end - a.getValue())) + WINDOW_END_MARGIN;
    }

    /**
     * SPEED-1: true when ranges of sound alone should be done sooner than one long request, at the pace in force for this read and
     * the round trip measured on this device. A step goes over one video frame in every cluster at once; how many clusters go side by
     * side is bounded by the ranges of a request and by the sound held ahead. Within a tenth the plan with fewer bytes is taken.
     */
    private boolean sparsePays(long at, long end, long fromUs, long endUs) {
        double sec = (endUs - Math.max(0, fromUs)) / 1e6, bps = in.source.planBps(), latency = in.source.latencyMs() / 1000;
        if (end <= at || sec <= 0 || audio == null) return false;
        String m = audio.mime == null ? "" : audio.mime;
        double sound = sec * Math.max(1, audio.channels) * (m.endsWith("ac3") ? 16_000 : m.contains("mp4a") || m.endsWith("opus") || m.endsWith("vorbis") || m.endsWith("mpeg") ? 8_000 : 60_000);
        double frames = sec * 24, clusters = Math.max(1, index.subMap(toTicks(fromUs), true, toTicks(endUs), true).size());
        // Requests: bounded by the clusters side by side (long ones hold up the rest) or by the sound that may be held ahead.
        double requests = Math.max(1.5 * frames / Math.min(clusters, SparseReads.MAX_PARTS), 0.75 * frames * sound / clusters / SparseReads.MAX_AHEAD);
        double extra = Math.max(frames * SparseReads.Clusters.STEP, 0.6 * requests * SparseReads.Clusters.perRequest(in.source));
        double sparse = requests * latency + frames * PART_SEC + (sound + extra) / bps;
        double whole = latency + (end - at) / bps;
        planEst = String.format(java.util.Locale.ROOT, "%.1f/%.1f pace=%.1f", sparse, whole, bps / 1e6);
        boolean ranges = SparseReads.force != 0 ? SparseReads.force == 1 : sparse < whole * 1.1;
        planned = ranges ? new double[]{sound + extra, sparse} : new double[]{end - at, whole};
        return ranges;
    }

    private double[] planned;

    /** SP-359: the faster of the two plans {@link #read} chooses from; null where it would search for the start or has no Cues. */
    @Override
    public double[] plannedRead(long fromUs, long endUs) {
        Map.Entry<Long, Long> e = SparseReads.enabled && in.source.streams() && hasCues ? index.floorEntry(toTicks(fromUs - SKEW_US)) : null;
        if (e == null || toUs(toTicks(fromUs - SKEW_US) - e.getKey()) > SEARCH_TOLERANCE_US) return null;
        planned = null;
        sparsePays(e.getValue(), cueEnd(e.getValue(), endUs), fromUs, endUs);
        return planned;
    }

    /** One range's own cost, in seconds (with the factors above, within 15 % of the measured reads of four files, 2026-12-22). */
    static final double PART_SEC = 0.0015;
    private String planEst = "-";
    private boolean walkedLong;

    private boolean startsWithCluster() throws DemuxException {
        return in.ensure(4) && Ebml.id(in.buf(), in.off(), 4) == ID_CLUSTER;
    }

    /**
     * Clusters that end before the window need not be downloaded: a known size says where the next
     * one starts, and its header says whether it is still early. Stops at the first cluster whose
     * successor starts after the target, at an unknown size, or at anything unexpected.
     */
    private long chainForward(long at, long targetTicks) throws DemuxException {
        for (int step = 0; step < CHAIN_STEPS; step++) {
            in.seek(at);
            if (!readHeader() || headerId != ID_CLUSTER || headerSize < 0) return at;
            long next = in.pos() + headerSize;
            if (in.source.length() >= 0 && next >= in.source.length()) return at;
            in.seek(next);
            long[] hit;
            if (!in.ensure(16) || (hit = checkCluster(next)) == null || hit[1] > targetTicks) return at;
            at = next;
        }
        return at;
    }

    private long lastTick = -1;
    // State of one walk; fields because the block handler needs them.
    private long walkClusterTicks;
    private long walkPendingKeyUs;
    private boolean walkDone;

    /**
     * SP-77j I21: the last-chunk cap for the walk from {@code start} over
     * [{@code fromUs}, {@code endUs}]: min(4 MB, bytes to the window end + margin).
     * Bytes to the window end are the file-average density over the time left to the
     * timestamp stop (endUs + 5 s skew, mirroring the walk), refined by the walk's own
     * measured density once past the window start. Returns {@link Long#MAX_VALUE} when
     * the bound is unknown (no duration/size, still region): the walk keeps full chunks.
     */
    private long lastChunkCap(long start, long fromUs, long endUs, long most) {
        long total = in.source.length();
        double durUs = durationSec() * 1e6;
        if (total <= 0 || !(durUs > 0) || !(durUs > fromUs)) return Long.MAX_VALUE;
        double density = (double) Math.max(0, total - start) / (durUs - fromUs);
        long curUs = walkClusterTicks >= 0 ? toUs(walkClusterTicks) : fromUs;
        long dtUs = curUs - fromUs;
        if (dtUs > 0) {
            density = Math.max(density, (double) Math.max(0, in.pos() - start) / dtUs);
        }
        if (!(density * 1e6 >= WINDOW_END_MIN_DENSITY)) return Long.MAX_VALUE;
        long cap = (long) (density * Math.max(0, endUs + 5 * SKEW_US - curUs)) + WINDOW_END_MARGIN;
        if (cap < WINDOW_END_FLOOR) cap = WINDOW_END_FLOOR;
        return Math.min(cap, most);
    }

    /** The flat walk from a position until the window is past or the file ends. */
    private void walk(long start, long fromUs, long endUs, FrameSink sink, ReadStats st) throws DemuxException {
        in.setChunk(walkChunk > 0 ? walkChunk : streamChunk);
        in.seek(start);
        long total = in.source.length();
        long groupEnd = -1, clusterAt = -1;
        walkClusterTicks = -1;
        walkPendingKeyUs = -1;
        walkDone = false;
        while (!walkDone) {
            // SP-77j I21: the last chunk of a window is min(4 MB, bytes to the window
            // end + margin), never a full 4 MB past it. Bytes to the window end come
            // from the file-average density over the time left to the timestamp stop
            // below (refined by the walk's own measured density once past the window
            // start); the walk still stops on cluster/block time, so delivered audio
            // is unchanged. Still regions and unknown sizes keep full chunks, and the
            // cap never drops below the floor, so no request storm either way.
            if (walkChunk > 0) {
                // SPEED-1: one long request up to the window's end; past it (a guess that fell short), as much again as is left.
                if (in.sparse == null && in.pos() >= walkEnd) {
                    long cap = lastChunkCap(start, fromUs, endUs, Long.MAX_VALUE);
                    walkEnd = in.pos() + (cap == Long.MAX_VALUE ? streamChunk : cap);
                    in.source.expect(walkEnd);
                }
            } else if (endUs != Long.MAX_VALUE) {
                long cap = lastChunkCap(start, fromUs, endUs, streamChunk);
                if (cap < streamChunk) in.setChunk((int) cap);
            }
            if (groupEnd >= 0 && in.pos() >= groupEnd) {
                if (walkPendingKeyUs >= 0) keyframes.add(walkPendingKeyUs, true);
                walkPendingKeyUs = -1;
                groupEnd = -1;
            }
            // Fetch-level ceiling (set by AudioWindowReader before read()): the walk
            // iterates per element even when no frame is delivered past the window,
            // so a frame-silent runaway aborts here while the sink checks cannot fire.
            if (in.fetchCeiling() > 0 && in.source.bytesFetched() - in.fetchStart() > in.fetchCeiling()) {
                throw new DemuxException(DemuxException.Kind.BUDGET,
                        "read ceiling: fetched over " + in.fetchCeiling());
            }
            // Cue-byte stop (set by read()): only when cluster timestamps stalled.
            // Cues seek to the window start; the walk stops by Cluster/Block timestamp
            // (pts past endUs) or the fetch ceiling. A stale, sparse or out-of-order Cue
            // can point inside the window (at < afterPos < real end) and pass the > at
            // arm guard, so an unconditional byte stop silently truncates mid-slice.
            // Only trust softEnd when the current cluster time is still before the window
            // start (stale 0 / backward Timecodes): then timestamp stops cannot fire and
            // softEnd is the corrupt-timestamp fallback. Valid timestamps stop by time.
            // Guarded by start: a stale/backward Cue at or before the walk start ends nothing.
            long softEnd = in.softEnd();
            if (softEnd > start && in.pos() >= softEnd && walkClusterTicks >= 0
                    && toUs(walkClusterTicks) < fromUs - SKEW_US) {
                walkDone = true;
                break;
            }
            if (segEnd >= 0 && in.pos() >= segEnd) {
                st.endOfStream = true;
                break;
            }
            long elementAt = in.pos();
            if (!readHeader()) {
                if (in.buffered() == 0 && (in.source.length() < 0 || elementAt >= in.source.length())) {
                    st.endOfStream = true;
                    st.truncated |= segEnd > elementAt;
                    break;
                }
                if (!resync(elementAt, st)) break;
                continue;
            }
            long size = headerSize;
            switch (headerId) {
                case ID_CLUSTER:
                    clusterAt = elementAt;
                    walkClusterTicks = -1;
                    st.clusters++;
                    break;
                case ID_GROUP:
                    if (size < 0) {
                        if (!resync(elementAt, st)) walkDone = true;
                        break;
                    }
                    groupEnd = in.pos() + size;
                    st.blockGroups++;
                    break;
                case ID_TIMECODE:
                    if (size < 1 || size > 8 || !in.ensure((int) size)) {
                        if (!resync(elementAt, st)) walkDone = true;
                        break;
                    }
                    walkClusterTicks = Ebml.uint(in.buf(), in.off(), (int) size);
                    in.skip(size);
                    if (walkClusterTicks < 0) {
                        if (!resync(elementAt, st)) walkDone = true;
                        break;
                    }
                    if (!hasCues && clusterAt >= 0 && index.size() < 16384) index.put(walkClusterTicks, clusterAt);
                    if (endUs != Long.MAX_VALUE && toUs(walkClusterTicks) > endUs + 5 * SKEW_US) walkDone = true;
                    break;
                case ID_SIMPLE:
                case ID_BLOCK:
                    if (size < 4 || walkClusterTicks < 0) {
                        if (!resync(elementAt, st)) walkDone = true;
                        break;
                    }
                    block(size, headerId == ID_SIMPLE, fromUs, endUs, sink, st);
                    break;
                case ID_REFBLOCK:
                    walkPendingKeyUs = -1;
                    in.skip(size);
                    break;
                case ID_VOID:
                case ID_CRC:
                case ID_PREVSIZE:
                case ID_POSITION:
                case ID_SILENT:
                case ID_BLOCKDUR:
                case ID_DISCARD:
                case ID_ADDITIONS:
                case 0xA4: // CodecState
                case 0xA2: // BlockVirtual
                case 0xFA: // ReferencePriority
                case 0xFD: // ReferenceVirtual
                case 0x8E: // Slices
                case 0xAF: // EncryptedBlock
                case ID_SEEKHEAD:
                case ID_INFO:
                case ID_TRACKS:
                case ID_CUES:
                case ID_CHAPTERS:
                case ID_TAGS:
                case ID_ATTACH:
                    if (size < 0) {
                        if (!resync(elementAt, st)) walkDone = true;
                        break;
                    }
                    in.skip(size);
                    break;
                default:
                    if (!resync(elementAt, st)) walkDone = true;
                    break;
            }
            total = in.source.length();
            if (total >= 0 && in.pos() > total) {
                // The last element runs past the file: the file was cut.
                st.endOfStream = true;
                st.truncated = true;
                break;
            }
        }
        st.spanBytes += Math.max(0, (total >= 0 ? Math.min(in.pos(), total) : in.pos()) - start);
    }

    /** Damage: looks for the next Cluster. False when none is near. */

    /**
     * Byte range {payloadOffset, payloadSize} of the first video keyframe block at or after
     * ptsUs, or null when no cues, no video track, or the bounded scan misses. Cue-anchored
     * (index floorEntry, else the first cluster) with an 8 MB scan cap: no full reads. Call
     * after open(); select() is unaffected (only the audio field is set). Additive: the audio
     * walk, estimate and resync paths are untouched.
     */
    @Override
    public long[] videoKeyframeRange(long ptsUs) throws DemuxException {
        try {
            return keyframeScan(ptsUs);
        } finally {
            in.setSoftEnd(-1);
        }
    }

    private long[] keyframeScan(long ptsUs) throws DemuxException {
        if (videoTrack < 0) {
            return null;
        }
        Map.Entry<Long, Long> e = index.floorEntry(toTicks(ptsUs));
        long at = e != null ? e.getValue() : firstCluster;
        if (at < 0) {
            return null;
        }
        // Reads stop at the next Cue after the target (plus room for its first header), or at the scan cap.
        Map.Entry<Long, Long> after = index.higherEntry(toTicks(ptsUs));
        long softEnd = at + KEYFRAME_SCAN_CAP;
        if (after != null && after.getValue() > at) softEnd = Math.min(softEnd, after.getValue() + KEYFRAME_SOFT_END_MARGIN);
        in.setSoftEnd(softEnd);
        in.setChunk(KEYFRAME_CHUNK_FIRST);
        in.seek(at);
        long clusterTicks = -1;
        long scanned = 0;
        while (scanned < KEYFRAME_SCAN_CAP) {
            in.setChunk(scanned < KEYFRAME_MID_AFTER ? KEYFRAME_CHUNK_FIRST
                    : scanned < KEYFRAME_MAX_AFTER ? KEYFRAME_CHUNK_MID : KEYFRAME_CHUNK_MAX);
            long elementAt = in.pos();
            if (!readHeader()) {
                return null;
            }
            scanned += in.pos() - elementAt + Math.max(0, headerSize);
            if (headerId == ID_CLUSTER) {
                clusterTicks = -1;
                continue;
            }
            if (headerSize < 0) {
                return null;
            }
            if (headerId == ID_TIMECODE) {
                if (headerSize < 1 || headerSize > 8 || !in.ensure((int) headerSize)) {
                    return null;
                }
                clusterTicks = Ebml.uint(in.buf(), in.off(), (int) headerSize);
                in.skip(headerSize);
                if (toUs(clusterTicks) > ptsUs + 30_000_000L) {
                    return null;
                }
                continue;
            }
            if (headerId == ID_SIMPLE || headerId == ID_GROUP) {
                long[] hit = videoBlock(headerSize, headerId == ID_SIMPLE, clusterTicks, ptsUs);
                if (hit != null) {
                    return hit;
                }
                continue;
            }
            in.skip(headerSize);
        }
        return null;
    }

    /**
     * Scans one SimpleBlock or BlockGroup body (cursor at its start, size known) for a video
     * keyframe at or after ptsUs (1 s tolerance). Returns its payload {offset, size} or null;
     * the body is always consumed. Mirrors the track/flag parsing of block().
     */
    private long[] videoBlock(long size, boolean simple, long clusterTicks, long ptsUs)
            throws DemuxException {
        if (size < 4 || clusterTicks < 0 || !in.ensure((int) Math.min(size, 12))) {
            in.skip(size);
            return null;
        }
        byte[] b = in.buf();
        int o = in.off();
        if (!simple) {
            // BlockGroup: first sub-element must be the Block; a RefBlock vetoes keyframe.
            long end = in.pos() + size;
            if (!readHeader() || headerId != ID_BLOCK || headerSize < 4) {
                in.seek(end);
                return null;
            }
            long[] hit = videoBlock(headerSize, true, clusterTicks, ptsUs);
            boolean ref = false;
            while (in.pos() < end) {
                if (!readHeader()) {
                    in.seek(end);
                    return null;
                }
                if (headerId == ID_REFBLOCK) {
                    ref = true;
                }
                if (headerSize < 0) {
                    in.seek(end);
                    return ref ? null : hit;
                }
                in.skip(headerSize);
            }
            return ref ? null : hit;
        }
        int tl = Ebml.sizeLen(b[o]);
        if (tl == 0 || tl + 3 > size) {
            in.skip(size);
            return null;
        }
        long track = Ebml.vint(b, o, tl);
        int relative = (short) (((b[o + tl] & 0xFF) << 8) | (b[o + tl + 1] & 0xFF));
        int flags = b[o + tl + 2] & 0xFF;
        long at = in.pos() + tl + 3;
        long len = size - tl - 3;
        in.skip(size);
        if (track != videoTrack || (flags & 0x80) == 0 || len <= 0) {
            return null;
        }
        long t = toUs(clusterTicks + relative);
        return t + 1_000_000L >= ptsUs ? new long[]{at, len} : null;
    }

    private boolean resync(long from, ReadStats st) throws DemuxException {
        st.resyncs++;
        long[] hit = findCluster(from + 1, PROBE_SCAN_LIMIT);
        if (walkChunk <= 0) in.setChunk(streamChunk);
        if (hit == null) {
            st.truncated = true;
            st.endOfStream = in.source.length() >= 0 && from + PROBE_SCAN_LIMIT >= in.source.length();
            return false;
        }
        log.log("resync from " + from + " to " + hit[0]);
        in.seek(hit[0]);
        return true;
    }

    private void block(long size, boolean simple, long fromUs, long endUs, FrameSink sink, ReadStats st) throws DemuxException {
        st.blocks++;
        if (!in.ensure((int) Math.min(size, 12))) {
            st.truncated = true;
            st.endOfStream = true;
            walkDone = true;
            return;
        }
        byte[] b = in.buf();
        int o = in.off();
        int tl = Ebml.sizeLen(b[o]);
        if (tl == 0 || tl + 3 > size) {
            in.skip(size);
            return;
        }
        long track = Ebml.vint(b, o, tl);
        int relative = (short) (((b[o + tl] & 0xFF) << 8) | (b[o + tl + 1] & 0xFF));
        int flags = b[o + tl + 2] & 0xFF;
        long ticks = walkClusterTicks + relative;
        lastTick = Math.max(lastTick, ticks);
        if (audio == null || track != audio.number) {
            if (track == videoTrack) {
                if (!simple) walkPendingKeyUs = toUs(ticks);
                else if ((flags & 0x80) != 0) keyframes.add(toUs(ticks), true);
            }
            st.otherBytes += size;
            in.skip(size);
            return;
        }
        long ptsUs = toUs(ticks) - audio.codecDelayNs / 1000;
        st.maxAudioSkewUs = Math.max(st.maxAudioSkewUs, Math.abs(toUs(relative)));
        if (fromUs != Long.MIN_VALUE && ptsUs > endUs) {
            walkDone = true;
            return;
        }
        if (fromUs != Long.MIN_VALUE && ptsUs + SKEW_US < fromUs) {
            st.otherBytes += size;
            in.skip(size);
            return;
        }
        if (size > MAX_BLOCK) {
            st.resyncs++;
            in.skip(size);
            return;
        }
        if (!in.ensure((int) size)) {
            st.truncated = true;
            st.endOfStream = true;
            walkDone = true;
            return;
        }
        st.audioBytes += size;
        if (sink != null) unlace(in.buf(), in.off() + tl + 3, in.off() + (int) size, flags, ptsUs, fromUs, endUs, sink, st);
        in.skip(size);
    }

    private byte[] prefixed = new byte[0];

    private void unlace(byte[] b, int p, int end, int flags, long ptsUs, long fromUs, long endUs,
                        FrameSink sink, ReadStats st) throws DemuxException {
        int lacing = (flags & 0x06) >> 1;
        st.laceKinds[lacing]++;
        int[] sizes;
        if (lacing == 0) {
            sizes = new int[]{end - p};
        } else {
            st.lacedBlocks++;
            if (p >= end) return;
            int n = (b[p++] & 0xFF) + 1;
            sizes = new int[n];
            long known = 0;
            if (lacing == 1) { // Xiph
                for (int i = 0; i < n - 1; i++) {
                    int v;
                    do {
                        if (p >= end) return;
                        v = b[p++] & 0xFF;
                        sizes[i] += v;
                    } while (v == 255);
                    known += sizes[i];
                }
            } else if (lacing == 3) { // EBML
                for (int i = 0; i < n - 1; i++) {
                    if (p >= end) return;
                    int len = Ebml.sizeLen(b[p]);
                    if (len == 0 || p + len > end) return;
                    long raw = Ebml.rawVint(b, p, len);
                    p += len;
                    long value = i == 0 ? raw : sizes[i - 1] + raw - ((1L << (7 * len - 1)) - 1);
                    if (value < 0 || value > end - p) return;
                    sizes[i] = (int) value;
                    known += value;
                }
            } else { // Fixed
                int each = (end - p) / n;
                for (int i = 0; i < n - 1; i++) sizes[i] = each;
                known = (long) each * (n - 1);
            }
            if (known > end - p) return;
            sizes[n - 1] = (int) (end - p - known);
        }
        long stepNs = audio.defaultDurationNs > 0 ? audio.defaultDurationNs : audio.codecFrameNs();
        int pcmFrame = stepNs == 0 && PcmAudioDecoder.isRawMime(audio.mime)
                ? PcmAudioDecoder.frameSize(audio.pcmEncoding, audio.channels) : 0;
        long accFrames = 0;
        byte[] prefix = audio.stripPrefix;
        for (int i = 0; i < sizes.length; i++) {
            int len = sizes[i];
            long pts = pcmFrame > 0 && audio.sampleRate > 0
                    ? ptsUs + accFrames * 1_000_000L / audio.sampleRate
                    : ptsUs + i * stepNs / 1000;
            if (pcmFrame > 0) accFrames += len / pcmFrame;
            if (len > 0 && (fromUs == Long.MIN_VALUE || (pts >= fromUs && pts <= endUs))) {
                st.frames++;
                if (st.firstPtsUs == Long.MIN_VALUE) st.firstPtsUs = pts;
                st.lastPtsUs = pts;
                if (prefix == null) {
                    sink.onFrame(b, p, len, pts);
                } else {
                    if (prefixed.length < prefix.length + len) prefixed = new byte[prefix.length + len];
                    System.arraycopy(prefix, 0, prefixed, 0, prefix.length);
                    System.arraycopy(b, p, prefixed, prefix.length, len);
                    sink.onFrame(prefixed, 0, prefix.length + len, pts);
                }
            }
            p += len;
        }
    }
}
