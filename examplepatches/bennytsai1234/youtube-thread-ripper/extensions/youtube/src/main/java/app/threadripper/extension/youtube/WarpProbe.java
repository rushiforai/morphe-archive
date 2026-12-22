package app.threadripper.extension.youtube;

/** Data-plane check shared with Douyin WARP 0.3.0, independent of player URLs. */
final class WarpProbe {
    private static final int UDP = 17;

    private WarpProbe() {}

    /** A root NS query through the tunnel to its existing resolver. No browsing data. */
    static byte[] probe(byte[] source, int id) {
        byte[] packet = new byte[48]; // 45 bytes plus WireGuard padding
        header4(packet, 45, UDP, source, 0, RESOLVER, 0);
        putShort(packet, 20, 49152 | (id & 16383));
        putShort(packet, 22, 53);
        putShort(packet, 24, 25);
        putShort(packet, 28, id);
        packet[30] = 1;
        packet[33] = 1;
        packet[42] = 2;
        packet[44] = 1;
        return packet;
    }

    static boolean probeReply(byte[] packet, int len, byte[] query) {
        return len >= 40 && packet[0] == 0x45 && packet[9] == UDP
                && equal(packet, 12, RESOLVER)
                && getShort(packet, 20) == 53 && getShort(packet, 22) == getShort(query, 20)
                && getShort(packet, 28) == getShort(query, 28) && (packet[30] & 0x80) != 0;
    }

    private static final byte[] RESOLVER = {1, 1, 1, 1};

    private static void header4(byte[] r, int total, int proto, byte[] src, int srcOff, byte[] dst, int dstOff) {
        r[0] = 0x45;
        putShort(r, 2, total);
        r[6] = 0x40; // don't fragment
        r[8] = 64;
        r[9] = (byte) proto;
        System.arraycopy(src, srcOff, r, 12, 4);
        System.arraycopy(dst, dstOff, r, 16, 4);
        putShort(r, 10, checksum(r, 0, 20, 0));
    }

    private static int sum(byte[] b, int off, int len) {
        int s = 0;
        for (int i = 0; i + 1 < len; i += 2) s += (b[off + i] & 0xff) << 8 | (b[off + i + 1] & 0xff);
        if ((len & 1) != 0) s += (b[off + len - 1] & 0xff) << 8;
        return s;
    }

    private static int checksum(byte[] b, int off, int len, int initial) {
        long s = (initial & 0xffffffffL) + sum(b, off, len);
        while ((s >> 16) != 0) s = (s & 0xffff) + (s >> 16);
        return (int) (~s & 0xffff);
    }

    private static boolean equal(byte[] p, int off, byte[] a) {
        for (int i = 0; i < a.length; i++) if (p[off + i] != a[i]) return false;
        return true;
    }

    private static int getShort(byte[] b, int off) {
        return (b[off] & 0xff) << 8 | (b[off + 1] & 0xff);
    }

    private static void putShort(byte[] b, int off, int v) {
        b[off] = (byte) (v >>> 8);
        b[off + 1] = (byte) v;
    }

}
