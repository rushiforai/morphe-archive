package software.santodan.extension.monetchannels;

/** Set by the patch only after the original native contracts have been validated. */
public final class NativeLayout {
    public static boolean modern = false;
    public static boolean v111 = false;
    /** 1.1.2 bindings, keyed by the 1.1.0 names used throughout the runtime. */
    public static boolean v112 = false;
    /** 1.1.10 bindings, keyed the same way; never set together with v111/v112. */
    public static boolean v1110 = false;
    /** Any-version patch only: "key=a.type#member;" pairs resolved from this APK. Empty for reviewed layouts. */
    public static String bindings = "";
    private static java.util.Map<String, String> parsed;

    static boolean bound() { return !bindings.isEmpty(); }
    private static synchronized String binding(String key) {
        if (parsed == null) {
            java.util.Map<String, String> values = new java.util.HashMap<>();
            for (String pair : bindings.split(";")) { int at = pair.indexOf('='); if (at > 0) values.put(pair.substring(0, at), pair.substring(at + 1)); }
            parsed = values;
        }
        String value = parsed.get(key);
        if (value == null) throw new IllegalStateException("Monet binding " + key + " is missing");
        return value;
    }
    /** Raw bound value. */
    static String value(String key) { return binding(key); }
    /** Class holding a bound member. */
    static Class<?> owner(String key) throws ClassNotFoundException { String value = binding(key); return Class.forName(value.substring(0, value.indexOf('#'))); }
    /** Bound member name, or the reviewed one. */
    static String member(String key, String reviewed) { return bound() ? binding(key).substring(binding(key).indexOf('#') + 1) : reviewed; }
    static int[] numbers(String key) {
        String value = binding(key); if (value.isEmpty()) return new int[0];
        String[] parts = value.split(","); int[] result = new int[parts.length];
        for (int n = 0; n < parts.length; n++) result[n] = Integer.parseInt(parts[n]);
        return result;
    }
    static String label() {
        return bound() ? "Catalog content (any version)" : v1110 ? "Catalog content 1.1.10" : v112 ? "Catalog content 1.1.2" : v111 ? "Catalog content 1.1.1" : modern ? "Catalog content 1.1.0" : "Catalog content v2";
    }
    public static String type(String name) {
        if (bound()) return binding(name);
        if (v1110) switch (name) {
            case "a.c32": return "a.ym0";
            case "a.do4": return "a.l03";
            case "a.f24": return "a.eu4";
            case "a.gt4": return "a.g06";
            case "a.in1": return "a.xy1";
            case "a.ip4": return "a.go5";
            case "a.jw1": return "a.r92";
            case "a.k88": return "a.es5";
            case "a.kv1": return "a.s82";
            case "a.lv1": return "a.t82";
            case "a.mv1": return "a.u82";
            case "a.p35": return "a.g40";
            case "a.pt5": return "a.zh7";
            case "a.uu1": return "a.c82";
            case "a.vr4": return "a.wr5";
            case "a.vs0": return "a.r31";
            case "a.vt5": return "a.fi7";
            case "a.vv0": return "a.a61";
            case "a.wr4": return "a.xr5";
            case "a.wu1": return "a.e82";
            case "a.yp7": return "a.cw8";
            default: return name;
        }
        if (v112) switch (name) {
            case "a.c32": return "a.gf4";
            case "a.do4": return "a.sk4";
            case "a.f24": return "a.ea4";
            case "a.gt4": return "a.h35";
            case "a.in1": return "a.ap1";
            case "a.ip4": return "a.zy4";
            case "a.jw1": return "a.ty1";
            case "a.k88": return "a.td5";
            case "a.kv1": return "a.vx1";
            case "a.lv1": return "a.wx1";
            case "a.mv1": return "a.xx1";
            case "a.p35": return "a.s39";
            case "a.pt5": return "a.i86";
            case "a.uu1": return "a.fx1";
            case "a.vr4": return "a.q15";
            case "a.vs0": return "a.iv0";
            case "a.vt5": return "a.n86";
            case "a.vv0": return "a.rx0";
            case "a.wr4": return "a.r15";
            case "a.wu1": return "a.hx1";
            case "a.yp7": return "a.ke3";
            default: return name;
        }
        if (!v111) return name;
        switch (name) {
            case "a.c32": return "a.b42";
            case "a.do4": return "a.ss4";
            case "a.f24": return "a.b84";
            case "a.gt4": return "a.lz4";
            case "a.in1": return "a.ap1";
            case "a.ip4": return "a.ov4";
            case "a.jw1": return "a.iy1";
            case "a.k88": return "a.lz7";
            case "a.kv1": return "a.jx1";
            case "a.lv1": return "a.kx1";
            case "a.mv1": return "a.lx1";
            case "a.nv1": return "a.mx1";
            case "a.p35": return "a.zl0";
            case "a.pt5": return "a.n46";
            case "a.uu1": return "a.tw1";
            case "a.vr4": return "a.ay4";
            case "a.vs0": return "a.mu0";
            case "a.vt5": return "a.s46";
            case "a.vv0": return "a.mx0";
            case "a.wr4": return "a.by4";
            case "a.wu1": return "a.vw1";
            case "a.yp7": return "a.m42";
            default: return name;
        }
    }
    private NativeLayout() {}
}
