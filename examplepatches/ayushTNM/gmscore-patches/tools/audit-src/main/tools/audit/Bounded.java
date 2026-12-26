package tools.audit;

/**
 * Little-endian reads from a byte range, each checked against the range. A read outside the range fails with
 * the check id the range was opened with, never with an index exception.
 */
final class Bounded {
    final byte[] bytes;
    final int start;
    final int end;
    final String check;

    Bounded(byte[] bytes, int start, int end, String check) {
        if (start < 0 || end < start || end > bytes.length) {
            throw new AuditFailure(check, "range " + start + ".." + end + " outside 0.." + bytes.length);
        }
        this.bytes = bytes;
        this.start = start;
        this.end = end;
        this.check = check;
    }

    static Bounded of(byte[] bytes, String check) {
        return new Bounded(bytes, 0, bytes.length, check);
    }

    /** The sub-range {@code [offset, offset + length)}, which must lie inside this range. */
    Bounded slice(long offset, long length) {
        need(offset, length);
        return new Bounded(bytes, (int) offset, (int) (offset + length), check);
    }

    void need(long offset, long length) {
        if (offset < start || length < 0 || offset + length > end) {
            throw new AuditFailure(check, "read of " + length + " bytes at " + offset + " outside " + start + ".." + end);
        }
    }

    int u8(long offset) {
        need(offset, 1);
        return bytes[(int) offset] & 0xFF;
    }

    int u16(long offset) {
        need(offset, 2);
        int at = (int) offset;
        return (bytes[at] & 0xFF) | (bytes[at + 1] & 0xFF) << 8;
    }

    /** An unsigned 32-bit value. */
    long u32(long offset) {
        need(offset, 4);
        int at = (int) offset;
        return ((bytes[at] & 0xFFL) | (bytes[at + 1] & 0xFFL) << 8 | (bytes[at + 2] & 0xFFL) << 16
                | (bytes[at + 3] & 0xFFL) << 24);
    }

    /** A 32-bit value as Java int (bit pattern preserved). */
    int s32(long offset) {
        return (int) u32(offset);
    }

    byte[] copy(long offset, long length) {
        need(offset, length);
        byte[] out = new byte[(int) length];
        System.arraycopy(bytes, (int) offset, out, 0, (int) length);
        return out;
    }

    int length() {
        return end - start;
    }

    void fail(String detail) {
        throw new AuditFailure(check, detail);
    }
}
