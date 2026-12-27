import java.util.List;

/** Stands in for the class of Maps, which tw.maps.ZoneRouteLine reaches by name. The hook is as ZoneRouteColour.kt puts it into its parent. */
public final class ahwb {
    /** Styles by number: 11 usual, 12 slow. */
    public static final class Styles {
        public blor h(cjsh traffic) { return blor.c(traffic == cjsh.UNKNOWN_STYLE ? 11 : 12); }
    }

    /** A map (bkhv) with what makes its lines (buuj): b tells which renderer it has, f holds the native one. */
    public static final class Map {
        public Object b = new Choice();
        public Object f = new Holder();
        public Object c;

        public Map ag() { return this; }
    }

    public static final class Choice {
        public boolean yes;

        public boolean b() { return yes; }
    }

    public static final class Holder {
        public boolean yes;
        public final blxy screen = new blxy();

        public boolean i() { return yes; }

        public Object d() { return screen; }
    }

    /** What the Java renderer looks styles up in (bkvu, bkui, blfh and aiun in one). */
    public static final class Tables {
        public final Object a = this, b = this;
        public Object d;

        public Object D() { return this; }

        public Object l() { return d == null ? null : this; }
    }

    private final Styles e = new Styles();
    public final Map map = new Map();
    public final Tables tables = new Tables();
    private final Object g = map, l = tables;

    public ahwb() { map.c = tables; }

    public Object changed(ahvt part, boolean chosen, List<ahvl> changes) {
        return tw.maps.ZoneRouteLine.coloured(this, part, chosen, changes);
    }

    public static Object general(blor style) { return tw.maps.ZoneRouteLine.general(style); }
}
