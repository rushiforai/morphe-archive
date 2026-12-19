package p;

/** Encore's grays, whose constructor takes no values, as in Spotify. */
public final class GrayRamp {
    public final long a;
    public final long b;
    public final long c;
    public final long d;
    public final long e;
    public final long g;

    public GrayRamp() {
        a = ddp.h(0xFF121212L);
        b = ddp.h(0xFF181818L);
        c = ddp.h(0xFF282828L);
        d = ddp.h(0xFF333333L);
        e = ddp.h(0xFF535353L);
        g = ddp.h(0xFFB3B3B3L);
    }
}
