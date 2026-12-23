package app.tikkamasalla.stremio.oneahead.demux;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * SPEED-1: fetches only the bytes a window's sound needs, many ranges to one request, and hands them to the ordinary container walk.
 * The walk itself is unchanged and sees the file's real bytes at their real places, so what is fetched here can only decide how much
 * is downloaded, never what is decoded: a byte that was not fetched ahead is read from the file as before.
 */
abstract class SparseReads {
    /** Ranges to one request. The debrid CDN served 200 and answered 350 with the first range alone (measured 2026-12-22). */
    static final int MAX_PARTS = 128;
    /** Most sound held ahead of the walk (the 4 MB read buffer of the plain path is not used meanwhile). */
    static final int MAX_AHEAD = 6 * 1024 * 1024;
    /** Off: every read goes the plain way (benchmark and tests). */
    static volatile boolean enabled = true;
    /** Matroska plan: 0 the faster one by estimate; 1 ranges, 2 one long request (benchmark and tests). */
    static volatile int force;

    final RangeSource source;
    /** Set when the server stopped answering ranges: the rest of the window is read through. */
    boolean dead;
    /** Reads the walk made outside what was fetched ahead. */
    int misses;

    SparseReads(RangeSource source) {
        this.source = source;
    }

    /** As {@link RangeSource#read}, from what was fetched ahead where possible. */
    abstract int read(long pos, byte[] dst, int off, int len) throws DemuxException;

    final int plain(long pos, byte[] dst, int off, int len) throws DemuxException {
        if (++misses > 8) dead = true; // damage, or a layout not foreseen: read on in long pieces, not in many small requests
        if (dead) source.expect(pos + 4L * 1024 * 1024);
        return source.read(pos, dst, off, len);
    }

    /** MP4: the sample tables name every byte span of the window's sound; they are fetched up to 128 at a time. */
    static final class Spans extends SparseReads {
        /** Gaps up to this are read through: one more range costs the TV about what 16 KB do. */
        static final int GAP = 16 * 1024;
        private final List<long[]> spans; // {start, length}, in the order of the sound
        private RangeSource.Parts now;
        private int next;

        Spans(RangeSource source, List<long[]> spans) {
            super(source);
            this.spans = spans;
        }

        /** Fetches the next batch; false when the server does not do ranges. */
        boolean fill() throws DemuxException {
            RangeSource.Parts p = new RangeSource.Parts(MAX_PARTS);
            now = null;
            long bytes = 0, end = -1;
            while (next < spans.size() && p.n < MAX_PARTS) {
                long[] s = spans.get(next);
                if (p.n > 0 && (s[0] < end || bytes + s[1] > 4L * 1024 * 1024)) break;
                p.add(s[0], (int) s[1]);
                bytes += s[1];
                end = s[0] + s[1];
                next++;
            }
            if (p.n == 0 || !source.readParts(p)) {
                dead = true;
                return false;
            }
            now = p;
            return true;
        }

        @Override
        int read(long pos, byte[] dst, int off, int len) throws DemuxException {
            for (int pass = 0; pass < 2 && !dead; pass++) {
                for (int i = 0; now != null && i < now.n; i++) {
                    long in = pos - now.at[i];
                    if (in < 0 || in >= now.len[i]) continue;
                    int n = (int) Math.min(len, now.len[i] - in);
                    System.arraycopy(now.raw, now.off[i] + (int) in, dst, off, n);
                    return n;
                }
                if (next >= spans.size() || spans.get(next)[0] != pos || !fill()) break;
            }
            return plain(pos, dst, off, len);
        }
    }

    /**
     * Matroska has no index of its sound: a block's place is known only from the header before it. Every cluster is its own chain of
     * headers, so all clusters of the window are walked side by side, one range each per request, stepping over the video frames.
     */
    static final class Clusters extends SparseReads {
        /** Least bytes per step past the wanted place: a header and the small frames behind it. */
        static final int STEP = 4 * 1024;
        /** Bytes a whole request may take without costing more than a quarter of its own round trip: few chains take longer steps. */
        private final int perRequest;
        private static final int ID_CLUSTER = 0x1F43B675, ID_TIMECODE = 0xE7, ID_SIMPLE = 0xA3, ID_GROUP = 0xA0, ID_BLOCK = 0xA1;

        private static final class Chain {
            final long start;
            long pos, stop, ticks = -1;
            byte[] b = new byte[0];
            int off, end, want;
            long sound;
            boolean done;

            Chain(long start) {
                this.start = this.pos = start;
            }
        }

        private final List<Chain> chains = new ArrayList<>();
        private final TreeMap<Long, byte[]> kept = new TreeMap<>();
        private final int track;
        private final long scaleNs, delayNs, endUs;
        /** Nothing from here on is needed (the first sound past the window). */
        private long limit;
        private long held, soundDone, clustersDone;

        Clusters(RangeSource source, Iterable<Long> starts, long limit, TrackInfo track, long scaleNs, long endUs) {
            super(source);
            long last = -1;
            for (long s : starts) if (s > last && s < limit) chains.add(new Chain(last = s)); // a Cue that points backwards is left out
            this.limit = limit;
            this.track = track.number;
            this.delayNs = track.codecDelayNs;
            this.scaleNs = scaleNs;
            this.endUs = endUs;
            this.perRequest = perRequest(source);
        }

        static int perRequest(RangeSource source) {
            return (int) Math.min(1 << 20, source.planBps() / 1000 * source.latencyMs() / 4);
        }

        /** One request: a step for each of the first chains, as many as the memory for sound allows. False when nothing more can be fetched. */
        boolean step() throws DemuxException {
            RangeSource.Parts p = new RangeSource.Parts(MAX_PARTS);
            List<Chain> asked = new ArrayList<>();
            long each = clustersDone > 0 ? soundDone / clustersDone : 64 * 1024, ahead = held;
            for (int i = 0; i < chains.size() && asked.size() < MAX_PARTS && (asked.isEmpty() || ahead < MAX_AHEAD); i++) {
                Chain c = chains.get(i);
                c.stop = stop(i);
                if (c.pos + c.end - c.off >= c.stop) c.done = true;
                if (c.done) continue;
                asked.add(c);
                ahead += Math.max(0, each - c.sound);
            }
            int step = asked.isEmpty() ? 0 : Math.max(STEP, perRequest / asked.size());
            for (Chain c : asked) {
                long from = c.pos + c.end - c.off;
                p.add(from, (int) Math.min(c.want + (p.n == 0 ? 4 * step : step), c.stop - from));
            }
            if (p.n == 0 || !source.readParts(p)) {
                dead = p.n > 0;
                return false;
            }
            for (int i = 0; i < p.n; i++) {
                Chain c = asked.get(i);
                int left = c.end - c.off;
                byte[] b = new byte[left + p.len[i]];
                System.arraycopy(c.b, c.off, b, 0, left);
                System.arraycopy(p.raw, p.off[i], b, left, p.len[i]);
                c.b = b;
                c.off = 0;
                c.end = b.length;
                if (c.start < limit) parse(c);
                else c.done = true;
            }
            while (!chains.isEmpty() && chains.get(0).done) {
                soundDone += chains.remove(0).sound;
                clustersDone++;
            }
            return true;
        }

        private long stop(int i) {
            return Math.min(limit, i + 1 < chains.size() ? chains.get(i + 1).start : Long.MAX_VALUE);
        }

        private void keep(Chain c, int n) {
            kept.put(c.pos, java.util.Arrays.copyOfRange(c.b, c.off, c.off + n));
            held += n;
        }

        private static void advance(Chain c, long n) {
            c.pos += n;
            c.off = (int) Math.min(c.end, c.off + n);
        }

        /** Follows the headers as far as the bytes at hand go, mirroring what MkvDemuxer.walk looks at. */
        private void parse(Chain c) {
            c.want = 0;
            while (true) {
                long stop = stop(chains.indexOf(c));
                if (c.pos >= stop) break;
                int have = c.end - c.off, need = (int) Math.min(12, stop - c.pos);
                if (have < need) return;
                byte[] b = c.b;
                int o = c.off, il = Ebml.idLen(b[o]), sl = il == 0 || il + 1 > have ? 0 : Ebml.sizeLen(b[o + il]);
                if (sl == 0 || il + sl > have) break; // damage: the walk deals with it on its own
                int id = Ebml.id(b, o, il), head = il + sl;
                long size = Ebml.vint(b, o + il, sl);
                if (id == ID_CLUSTER || id == ID_GROUP) {
                    keep(c, head);
                    if (id == ID_CLUSTER) {
                        c.ticks = -1;
                        long next = c.pos + head + size;
                        if (size >= 0 && next < stop && next >= c.pos + have) chains.add(chains.indexOf(c) + 1, new Chain(next));
                    }
                    advance(c, head);
                    continue;
                }
                if (size < 0) break;
                boolean block = id == ID_SIMPLE || id == ID_BLOCK;
                int look = head + (int) (block ? Math.min(size, 12) : id == ID_TIMECODE ? Math.min(size, 8) : 0);
                if (have < look) return;
                if (id == ID_TIMECODE && size >= 1 && size <= 8) {
                    c.ticks = Ebml.uint(b, o + head, (int) size);
                    if (c.ticks * scaleNs / 1000 > endUs + 2_000_000L) limit = Math.min(limit, c.pos + look + 1);
                } else if (block && size >= 4 && c.ticks >= 0) {
                    int tl = Ebml.sizeLen(b[o + head]);
                    if (tl > 0 && tl + 3 <= size && look >= head + tl + 2 && Ebml.vint(b, o + head, tl) == track) {
                        int rel = (short) (((b[o + head + tl] & 0xFF) << 8) | (b[o + head + tl + 1] & 0xFF));
                        if ((c.ticks + rel) * scaleNs / 1000 - delayNs / 1000 > endUs) {
                            limit = Math.min(limit, c.pos + look + 1); // the walk ends at this block
                        } else if (size < 8L * 1024 * 1024) {
                            if (have < head + size) {
                                c.want = (int) (head + size - have);
                                return;
                            }
                            look = (int) (head + size);
                            c.sound += size;
                        }
                    }
                }
                keep(c, look);
                advance(c, head + size);
            }
            c.done = true;
            c.b = new byte[c.off = c.end = 0];
        }

        @Override
        int read(long pos, byte[] dst, int off, int len) throws DemuxException {
            for (Map.Entry<Long, byte[]> e = kept.firstEntry(); e != null && e.getKey() + e.getValue().length <= pos; e = kept.firstEntry()) {
                held -= kept.pollFirstEntry().getValue().length;
            }
            while (true) {
                Map.Entry<Long, byte[]> e = kept.floorEntry(pos);
                if (e != null && pos < e.getKey() + e.getValue().length) {
                    int in = (int) (pos - e.getKey()), n = Math.min(len, e.getValue().length - in);
                    System.arraycopy(e.getValue(), in, dst, off, n);
                    return n;
                }
                if (dead || chains.isEmpty() || pos < chains.get(0).pos || pos >= limit || !step()) return plain(pos, dst, off, len);
            }
        }
    }
}
