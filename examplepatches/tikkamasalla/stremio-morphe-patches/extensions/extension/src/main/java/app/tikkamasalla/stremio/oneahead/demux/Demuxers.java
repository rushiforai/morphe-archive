package app.tikkamasalla.stremio.oneahead.demux;

/**
 * Public opener for the container demuxers (the implementations stay package-private).
 * Sniffs the EBML magic like AudioWindowReader.openDemuxer; that path is untouched.
 */
public final class Demuxers {
    private Demuxers() {
    }

    /** Reads the index only (metadata); never media data. */
    public static Demuxer open(RangeSource source, DemuxLog log) throws DemuxException {
        byte[] head = new byte[12];
        int got = source.read(0, head, 0, head.length);
        if (got < 12) {
            throw new DemuxException(DemuxException.Kind.MALFORMED, "file too short");
        }
        Demuxer d;
        if (head[0] == 0x1A && head[1] == 0x45 && (head[2] & 0xFF) == 0xDF && (head[3] & 0xFF) == 0xA3) {
            d = new MkvDemuxer(source, log);
        } else {
            d = new Mp4Demuxer(source, log);
        }
        d.open();
        return d;
    }
}
