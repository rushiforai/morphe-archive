import android.util.SparseIntArray;

import java.util.Map;

/** Stands in for Maps' style, which tw.maps.ZoneRouteLine reaches by name. */
public class blgw {
    public final long b;
    public final blfr[] c;
    public final SparseIntArray d;
    public Map e;
    private final byte[] l;

    public blgw(long b, blfr[] c, byte[] l, SparseIntArray d, boolean lazy) {
        this.b = b; this.c = c; this.l = l; this.d = d;
    }

    public byte zoom(int i) { return l[i]; }
}
