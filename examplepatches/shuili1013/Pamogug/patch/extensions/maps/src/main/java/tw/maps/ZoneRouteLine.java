package tw.maps;

import android.content.Context;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.WeakHashMap;

/**
 * Colours the route teal from the start of an average speed zone to its end. Called by the hooks in ZoneRouteColour.kt.
 *
 * Maps cuts the line of a route wherever the traffic changes, and gives every part the number of a style. Only parts
 * without slow traffic or a closure get another number from us: Maps' own plus OURS. When Maps looks that up in its
 * table of styles, which each map has and swaps between day and night, it gets the style of its own number with other
 * colours. So width, order and the driven part stay as they are, and the line stays in one piece.
 *
 * That works only where the lookup is done in Java. Maps has another renderer (GeoXP), written in C++ and chosen by the
 * server or by the kind of phone: it resolves the numbers by itself, knows none of ours, and leaves a gap in the route. So
 * a line gets our numbers only on a map that is shown not to have it, and whose table has just answered to one of them;
 * see {@link #reasonAgainst}. Such a line stays with its renderer, and every table it may get later asks us again.
 *
 * On a map with the native renderer the zones get a style written out in full, as Maps does for its own dotted lines: it
 * is sent along with the line, so nothing has to be looked up. It is for day or for night; Maps makes the line anew when
 * the map changes from one to the other. The part driven keeps Maps' number, see {@link #written}.
 *
 * Whatever goes wrong, the line is Maps' own.
 */
public final class ZoneRouteLine {
    private static final String TAG = NativeCameraEvents.TAG;
    /** Far above the numbers Maps has, which are a few hundred to some ten thousands. */
    static final int OURS = 1 << 24;
    /** Below this a colour is a grey, a white or a black: a rim or a shadow, which has no hue to change. */
    private static final int GREY = 24;
    /** A ground darker than this is a night map, or a satellite picture. */
    private static final double DARK_GROUND = 90;

    private ZoneRouteLine() {}

    // ---------------------------------------------------------------------------------- routes

    /** The line of a route (bkbe) with its zones, newest last. */
    private static final class Known {
        final WeakReference<Object> line;
        final RouteZones on;

        Known(Object line, RouteZones on) {
            this.line = new WeakReference<>(line); this.on = on;
        }
    }

    private static final List<Known> known = new ArrayList<>();
    private static final Set<String> said = new HashSet<>();

    /** Told by NativeCameraEvents of every route it finds the zones of. */
    static void route(Object line, RouteZones on) {
        synchronized (known) {
            known.removeIf(k -> k.line.get() == null || k.line.get() == line);
            if (!on.matches.isEmpty()) known.add(new Known(line, on));
        }
    }

    /**
     * The changes of style along a line (List of ahvl), as Maps' maker of styles (ahwb) has them, with the zones in it.
     * [part] is what is to be drawn (ahvt), [chosen] whether of the route chosen.
     */
    public static Object coloured(Object maker, Object part, boolean chosen, Object changes) {
        try {
            boolean elsewhere = Boolean.TRUE.equals(forAnother.get());
            forAnother.remove();
            if (elsewhere || !chosen || !maker.getClass().getName().equals("ahwb") || !(boolean) NativeCameraEvents.get(part, "h")) return changes;
            synchronized (known) {
                if (known.isEmpty()) return changes;
            }
            Context app = NativeCameraEvents.application();
            if (app == null || !ManagerSettings.speedCameras(app)) return changes;
            double[][] zones = zones(NativeCameraEvents.get(part, "f"));
            if (zones == null || zones.length == 0) return changes;

            List<?> old = (List<?>) changes;
            if (old.isEmpty()) return changes;
            Object styles = NativeCameraEvents.declared(maker, "e").get(maker);
            int usual = usual(styles, NativeCameraEvents.get(old.get(0), "a"));
            int[] starts = new int[old.size()];
            boolean[] normal = new boolean[starts.length];
            for (int i = 0; i < starts.length; i++) {
                starts[i] = (int) NativeCameraEvents.get(old.get(i), "c");
                normal[i] = number(NativeCameraEvents.get(old.get(i), "a")) == usual;
            }

            String against = reasonAgainst(maker, usual);
            describe(maker, against);
            Object full = null;
            if (NATIVE.equals(against)) full = full(maker, NativeCameraEvents.get(old.get(0), "b"));
            else if (against != null) return changes;

            List<Object> out = new ArrayList<>();
            int ours = 0;
            for (Change c : cut(starts, normal, zones)) {
                Object from = old.get(c.of);
                if (!c.zone && c.at == starts[c.of]) {
                    out.add(from);
                    continue;
                }
                Object style = NativeCameraEvents.get(from, "a");
                if (c.zone) ours++;
                out.add(from.getClass().getConstructor(Object.class, Object.class, int.class, int.class)
                        .newInstance(!c.zone ? style : full != null ? full : numbered(maker, style, OURS + usual), NativeCameraEvents.get(from, "b"), c.at, 0));
            }
            if (ours == 0) return changes;
            say("route line: zones in " + ours + " of " + out.size() + " parts, style " + usual + " as "
                    + NativeCameraEvents.get(old.get(0), "a").getClass().getName());
            return out;
        } catch (Throwable t) {
            failed("route line left as it is", t);
            return changes;
        }
    }

    private static final String NATIVE = "native renderer";

    /** Set while a line is made for whoever passed in the thing to put it into, of which we do not know the renderer. */
    private static final ThreadLocal<Boolean> forAnother = new ThreadLocal<>();

    /** The next line of this thread goes to another map than its maker's, or may do so. */
    public static void elsewhere() { forAnother.set(true); }

    /**
     * Why a line made by [maker] must not get our numbers, or null if it is proven that it can. Asked anew for every line:
     *  - the map says that it does not have the native renderer, by the very test it picks the maker of the line by, and
     *    indeed has none, without which it could not even switch over;
     *  - the styles the line will be looked up in are those of this map;
     *  - the table in them, asked as Maps does for the number, gives our own style.
     */
    static String reasonAgainst(Object maker, int usual) {
        try {
            Object lines = NativeCameraEvents.call(NativeCameraEvents.declared(maker, "g").get(maker), "ag");
            if ((boolean) NativeCameraEvents.call(NativeCameraEvents.get(lines, "b"), "b")) return NATIVE;
            if ((boolean) NativeCameraEvents.call(NativeCameraEvents.get(lines, "f"), "i")) return "native renderer at hand";
            Object styles = NativeCameraEvents.get(NativeCameraEvents.declared(maker, "l").get(maker), "a");
            if (NativeCameraEvents.get(NativeCameraEvents.call(NativeCameraEvents.get(lines, "c"), "D"), "b") != styles) return "styles of another map";
            Object holder = NativeCameraEvents.call(styles, "l"), table = holder == null ? null : NativeCameraEvents.get(holder, "d");
            if (table == null) return "no table yet";
            Object own = own(table, usual, null, null), ours = own(table, OURS + usual, null, null);
            synchronized (made) {
                if (own == null || ours == null || ours == own || made.get(own) != ours) return "table does not answer";
            }
            return null;
        } catch (Throwable t) {
            failed("renderer of the map unknown", t);
            return "unknown renderer";
        }
    }

    /** Says once for every map and answer how it draws; [against] as above. */
    private static void describe(Object maker, String against) {
        String what = "route line: map ";
        try {
            Object map = NativeCameraEvents.declared(maker, "g").get(maker);
            synchronized (maps) {
                Integer number = maps.get(map);
                if (number == null) maps.put(map, number = maps.size() + 1);
                what += number;
            }
            Object view = NativeCameraEvents.call(map, "b");
            if (view instanceof android.view.View) what += " (" + ((android.view.View) view).getWidth() + "x" + ((android.view.View) view).getHeight() + ")";
            Object lines = NativeCameraEvents.call(map, "ag"), choice = NativeCameraEvents.get(lines, "b");
            what += " native " + NativeCameraEvents.call(choice, "b") + "/" + NativeCameraEvents.call(NativeCameraEvents.get(lines, "f"), "i")
                    + ", flag " + NativeCameraEvents.call(NativeCameraEvents.get(choice, "a"), "sP");
            Object level = NativeCameraEvents.get(choice, "h");
            if (level != null) what += ", level check " + NativeCameraEvents.call(level, "g") + " " + NativeCameraEvents.call(level, "h");
        } catch (Throwable t) {
            what += " (" + t + ")";
        }
        say(what + (against == null ? ": zones coloured" : NATIVE.equals(against) ? ": zones coloured by a style in full" : ": Maps' own line, " + against));
    }

    private static final Map<Object, Integer> maps = new WeakHashMap<>();

    /** From and to of each zone in metres along this line, which is a route's or a stretch of it; null if of none known. */
    private static double[][] zones(Object line) throws ReflectiveOperationException {
        int[] points = (int[]) NativeCameraEvents.get(line, "d");
        synchronized (known) {
            for (int k = known.size() - 1; k >= 0; k--) {
                Object whole = known.get(k).line.get();
                if (whole == null || !sameScale(whole, line)) continue;
                int at = stretch((int[]) NativeCameraEvents.get(whole, "d"), points);
                if (at < 0) continue;
                RouteZones on = known.get(k).on;
                double[][] zones = new double[on.matches.size()][];
                for (int i = 0; i < zones.length; i++) {
                    RouteZones.Match m = on.matches.get(i);
                    zones[i] = new double[] {m.from - on.path.metres[at], m.to - on.path.metres[at]};
                }
                return zones;
            }
        }
        return null;
    }

    private static boolean sameScale(Object a, Object b) throws ReflectiveOperationException {
        for (String field : new String[] {"h", "f", "g"}) {
            if ((int) NativeCameraEvents.get(a, field) != (int) NativeCameraEvents.get(b, field)) return false;
        }
        return true;
    }

    /** The point of [whole] from which on it has the points of [part], or -1. Both hold x and y in turns. */
    static int stretch(int[] whole, int[] part) {
        if (part.length < 4) return -1;
        for (int from = 0; from + part.length <= whole.length; from += 2) {
            int i = 0;
            while (i < part.length && whole[from + i] == part[i]) i++;
            if (i == part.length) return from / 2;
        }
        return -1;
    }

    /** From [at] metres on the line is as Maps' change number [of] has it, in our colour if [zone]. */
    static final class Change {
        final int at, of;
        final boolean zone;

        Change(int at, int of, boolean zone) {
            this.at = at; this.of = of; this.zone = zone;
        }

        @Override public String toString() { return at + ":" + of + (zone ? "z" : ""); }
    }

    /**
     * Maps' changes, which begin at [starts] in rising order, with those at the ends of [zones] put in between. Only
     * what is [normal] gets our colour. Every change is further on than the one before, as Maps wants it.
     */
    static List<Change> cut(int[] starts, boolean[] normal, double[][] zones) {
        TreeSet<Integer> places = new TreeSet<>();
        for (int s : starts) places.add(s);
        int first = starts[0];
        for (double[] z : zones) {
            for (double end : z) if (Math.round(end) > first) places.add((int) Math.round(end));
        }
        List<Change> out = new ArrayList<>();
        int of = 0;
        Change last = null;
        for (int at : places) {
            while (of + 1 < starts.length && starts[of + 1] <= at) of++;
            boolean inside = false;
            for (double[] z : zones) inside |= Math.round(z[0]) <= at && at < Math.round(z[1]);
            boolean zone = inside && normal[of];
            if (last != null && last.of == of && last.zone == zone) continue;
            out.add(last = new Change(at, of, zone));
        }
        return out;
    }

    // ---------------------------------------------------------------------------------- numbers

    /** The number in a style: of the newer kind (blor) or the older (bktg), or -1. */
    private static int number(Object style) throws ReflectiveOperationException {
        Object id = null;
        if (style != null && style.getClass().getName().equals("blor")) id = NativeCameraEvents.get(style, "a");
        else if (style != null && style.getClass().getName().equals("bktg")) id = NativeCameraEvents.get(style, "b");
        return id == null ? -1 : (int) NativeCameraEvents.get(id, "c");
    }

    /** The number of the chosen route where nothing is known of the traffic, from the styles (ahwv), of the kind of [like]. */
    private static int usual(Object styles, Object like) throws ReflectiveOperationException {
        Class<?> traffic = Class.forName("cjsh", false, styles.getClass().getClassLoader());
        Method of = styles.getClass().getMethod(like.getClass().getName().equals("bktg") ? "d" : "h", traffic);
        of.setAccessible(true);
        int number = number(of.invoke(styles, traffic.getMethod("a", int.class).invoke(null, 0)));
        if (number <= 0 || number >= OURS) throw new IllegalStateException("style " + number + " of " + like.getClass().getName());
        return number;
    }

    /** A style like [like] with that number. The older kind comes from the map (bkha) the maker draws on. */
    private static Object numbered(Object maker, Object like, int number) throws ReflectiveOperationException {
        if (like.getClass().getName().equals("blor")) return like.getClass().getMethod("c", int.class).invoke(null, number);
        Object map = NativeCameraEvents.get(NativeCameraEvents.declared(maker, "l").get(maker), "a");
        Method of = map.getClass().getMethod("d", long.class);
        of.setAccessible(true);
        return of.invoke(map, (long) number);
    }

    /**
     * Where Maps makes a line another renderer draws, from the bytes of the table, it asks for the general style of each
     * number (bkhy). Nobody could look ours up there: it gets its own back.
     */
    public static Object general(Object style) {
        try {
            int number = number(style);
            if (number < OURS) return style;
            say("route line: made for the other renderer, so without zones");
            return style.getClass().getMethod("c", int.class).invoke(null, number - OURS);
        } catch (Throwable t) {
            failed("route line may lack a part", t);
            return style;
        }
    }

    // ---------------------------------------------------------------------------------- styles in full

    /** Rim and line of Maps' style of the chosen route by day and by night, their widths in dp, and its place above the roads. */
    private static final int[] DAY = {0xFF0E0158, 0xFF4710FB}, NIGHT = {0xFF065A80, 0xFF01E8FF};
    private static final float[] WIDTHS = {18, 14};
    private static final int ORDER = 180002;

    /** Our styles (cilp) with the number of the style of the part driven. */
    private static final Map<Object, Integer> driven = new WeakHashMap<>();

    /** The style (blos) of a zone on the native map of [maker], with [behind] as that of the part driven. */
    private static Object full(Object maker, Object behind) throws ReflectiveOperationException {
        ClassLoader maps = maker.getClass().getClassLoader();
        Object lines = NativeCameraEvents.call(NativeCameraEvents.declared(maker, "g").get(maker), "ag");
        Object screen = NativeCameraEvents.call(NativeCameraEvents.get(lines, "f"), "d");
        Object kind = NativeCameraEvents.declared(screen, "z").get(screen);
        Object style = message(maps, "cilp");
        add(style, "c", everyZoom(maps, kind != null && darkKind(((Enum<?>) kind).name())));
        style = NativeCameraEvents.call(style, "build");
        int number = behind == null ? -1 : number(behind);
        if (number > 0) synchronized (driven) {
            driven.put(style, number);
        }
        return Class.forName("blos", false, maps).getConstructor(Class.forName("cilp", false, maps)).newInstance(style);
    }

    /** Whether a kind of map (cipg) has a dark ground. */
    static boolean darkKind(String name) {
        return name.contains("DARK") || name.contains("LOW_LIGHT") || name.contains("SATELLITE");
    }

    private static Object everyZoom(ClassLoader maps, boolean night) throws ReflectiveOperationException {
        int[] was = night ? NIGHT : DAY;
        int[] ours = colours(new int[] {was[0], was[0], was[1], was[1]}, WIDTHS, NativeCameraIcons.colour(CameraPlace.Kind.ZONE, night));
        Object line = message(maps, "cilb");
        set(line, "g", ORDER, 4);
        for (int i = 0; i < WIDTHS.length; i++) {
            Object stroke = message(maps, "cimu");
            set(stroke, "c", ours[2 * i], 1);
            set(stroke, "e", Math.round(WIDTHS[i] * 8), 8);
            add(line, "c", NativeCameraEvents.call(stroke, "build"));
        }
        Object zoom = message(maps, "cijv");
        set(zoom, "c", 0, 1);
        set(zoom, "f", NativeCameraEvents.call(line, "build"), 8);
        return NativeCameraEvents.call(zoom, "build");
    }

    /** A builder (cnqz) of a message of that class, ready to be written to. */
    private static Object message(ClassLoader maps, String name) throws ReflectiveOperationException {
        Object builder = NativeCameraEvents.call(Class.forName(name, false, maps).getField("a").get(null), "createBuilder");
        NativeCameraEvents.call(builder, "copyOnWrite");
        return builder;
    }

    private static void set(Object builder, String field, Object value, int bit) throws ReflectiveOperationException {
        Object message = NativeCameraEvents.get(builder, "instance");
        message.getClass().getField(field).set(message, value);
        Field has = message.getClass().getField("b");
        has.setInt(message, has.getInt(message) | bit);
    }

    @SuppressWarnings("unchecked")
    private static void add(Object builder, String field, Object value) throws ReflectiveOperationException {
        Object message = NativeCameraEvents.get(builder, "instance");
        Field f = message.getClass().getField(field);
        if (((List<?>) f.get(message)).isEmpty()) {
            // The empty list of all messages, which cannot be added to.
            Class<?> any = Class.forName("cnrh", false, message.getClass().getClassLoader());
            f.set(message, any.getMethod("mutableCopy", f.getType()).invoke(null, f.get(message)));
        }
        ((List<Object>) f.get(message)).add(value);
    }

    private static final ThreadLocal<Object> writing = new ThreadLocal<>();

    /** Maps begins to write a stretch of a line with these styles (bkja). */
    public static void writes(Object styles) { writing.set(styles); }

    /**
     * It has written them into [line] (cnrb of cikz). With styles in full Maps leaves out those of the part driven, which
     * would stay in our colour behind the vehicle; so they are added, one for each style, as with styles by number.
     */
    public static void written(Object line) {
        try {
            Object styles = writing.get();
            writing.remove();
            if (styles == null || !styles.getClass().getName().equals("bkip")) return;
            List<Integer> numbers = new ArrayList<>();
            for (Object style : (List<?>) NativeCameraEvents.call(styles, "a")) {
                synchronized (driven) {
                    numbers.add(driven.get(style));
                }
            }
            if (numbers.contains(null)) return;
            ClassLoader maps = styles.getClass().getClassLoader();
            Object behind = Class.forName("cikr", false, maps).getField("h").get(null);
            Method add = null;
            for (Method m : line.getClass().getMethods()) {
                if (m.getName().equals("s") && m.getParameterTypes().length == 2 && m.getParameterTypes()[1] == Object.class) add = m;
            }
            if (add == null) throw new NoSuchMethodException("cnrb.s");
            Method numbered = Class.forName("blor", false, maps).getMethod("c", int.class);
            for (int number : numbers) add.invoke(line, behind, NativeCameraEvents.get(numbered.invoke(null, number), "a"));
        } catch (Throwable t) {
            failed("part driven stays coloured", t);
        }
    }

    // ---------------------------------------------------------------------------------- tables

    /** Whether a table (blgy) is that of a dark map; and our styles by Maps' own (blgw). */
    private static final Map<Object, Boolean> dark = new WeakHashMap<>();
    private static final Map<Object, Object> made = new WeakHashMap<>();

    /** A map got this table for this kind of map (blfw). */
    public static void table(Object kind, Object table) {
        try {
            if (table == null || kind == null) return;
            int ground = (int) NativeCameraEvents.get(kind, "L");
            boolean night = (boolean) NativeCameraEvents.get(kind, "O") || ground >>> 24 != 0 && light(ground) < DARK_GROUND;
            synchronized (dark) {
                dark.put(table, night);
            }
        } catch (Throwable t) {
            failed("kind of map unknown", t);
        }
    }

    /** The style (blgw) of [number] in a table, or null if it is not one of ours and Maps is to look it up itself. */
    public static Object style(Object table, int number) {
        return number < OURS ? null : style(table, number, null, null);
    }

    /** The same with what else Maps asks by. */
    public static Object style(Object table, int number, Object variants, Object by) {
        if (number < OURS) return null;
        Object own = null;
        try {
            own = own(table, number - OURS, variants, by);
            if (own == null) return null;
            boolean night;
            synchronized (dark) {
                night = Boolean.TRUE.equals(dark.get(table));
            }
            synchronized (made) {
                Object ours = made.get(own);
                if (ours == null) {
                    ours = recoloured(own, night);
                    made.put(own, ours == null ? NONE : ours);
                    say("route line: style " + (number - OURS) + (night ? " by night " : " by day ") + strokes(own) + " -> "
                            + (ours == null ? "nothing to colour" : strokes(ours)));
                }
                return ours == null || ours == NONE ? own : ours;
            }
        } catch (Throwable t) {
            failed("zone left in Maps' colours", t);
            return own;
        }
    }

    /** Kept instead of the style itself, which would keep its key in the map for ever. */
    private static final Object NONE = new Object();

    private static Object own(Object table, int number, Object variants, Object by) throws ReflectiveOperationException {
        for (Method m : table.getClass().getMethods()) {
            Class<?>[] takes = m.getParameterTypes();
            if (variants == null) {
                if (m.getName().equals("b") && takes.length == 1 && takes[0] == int.class) return m.invoke(table, number);
            } else if (m.getName().equals("e") && takes.length == 3 && takes[0] == int.class) {
                return m.invoke(table, number, variants, by);
            }
        }
        throw new NoSuchMethodException("lookup in " + table.getClass().getName());
    }

    /** A copy of a style with the strokes of its line in our colour, at every zoom; null if there is none to colour. */
    private static Object recoloured(Object style, boolean night) throws ReflectiveOperationException {
        Object zooms = NativeCameraEvents.get(style, "c");
        int n = Array.getLength(zooms);
        Class<?> atZoom = zooms.getClass().getComponentType();
        Object copy = Array.newInstance(atZoom, n);
        boolean any = false;
        for (int i = 0; i < n; i++) {
            Object old = Array.get(zooms, i), strokes = strokes(NativeCameraEvents.get(old, "o"), night);
            if (strokes != null) {
                Object builder = NativeCameraEvents.call(old, "f");
                builder.getClass().getField("k").set(builder, strokes);
                old = atZoom.getConstructor(builder.getClass()).newInstance(builder);
                any = true;
            }
            Array.set(copy, i, old);
        }
        if (!any) return null;
        Constructor<?> make = null;
        for (Constructor<?> c : style.getClass().getConstructors()) if (c.getParameterTypes().length == 5) make = c;
        if (make == null) throw new NoSuchMethodException("blgw(5)");
        Object ours = make.newInstance(NativeCameraEvents.get(style, "b"), copy,
                NativeCameraEvents.declared(style, "l").get(style), NativeCameraEvents.get(style, "d"), false);
        // Other styles for some kinds of maps.
        Field others = style.getClass().getField("e");
        Map<?, ?> old = (Map<?, ?>) others.get(style);
        if (old != null) {
            Map<Object, Object> changed = new HashMap<>();
            for (Map.Entry<?, ?> e : old.entrySet()) {
                Object other = e.getValue() == null || e.getValue() == style ? null : recoloured(e.getValue(), night);
                changed.put(e.getKey(), other == null ? e.getValue() == style ? ours : e.getValue() : other);
            }
            others.set(ours, changed);
        }
        return ours;
    }

    /** The strokes (blgv[]) in our colour, or null if none has one to change. */
    private static Object strokes(Object strokes, boolean night) throws ReflectiveOperationException {
        int n = Array.getLength(strokes);
        int[] colours = new int[2 * n];
        float[] widths = new float[n];
        for (int i = 0; i < n; i++) {
            Object s = Array.get(strokes, i);
            colours[2 * i] = (int) NativeCameraEvents.get(s, "b");
            colours[2 * i + 1] = (int) NativeCameraEvents.get(s, "c");
            widths[i] = (float) NativeCameraEvents.get(s, "d");
        }
        int[] ours = colours(colours, widths, NativeCameraIcons.colour(CameraPlace.Kind.ZONE, night));
        if (ours == null) return null;
        Class<?> stroke = strokes.getClass().getComponentType();
        Constructor<?> make = null;
        for (Constructor<?> c : stroke.getConstructors()) if (c.getParameterTypes().length == 10) make = c;
        if (make == null) throw new NoSuchMethodException("blgv(10)");
        Object copy = Array.newInstance(stroke, n);
        for (int i = 0; i < n; i++) {
            Object s = Array.get(strokes, i);
            Object[] rest = new Object[8];
            for (int k = 0; k < 8; k++) rest[k] = NativeCameraEvents.get(s, "dehilmjk".substring(k, k + 1));
            Array.set(copy, i, make.newInstance(ours[2 * i], ours[2 * i + 1], rest[0], rest[1], rest[2], rest[3], rest[4], rest[5], rest[6], rest[7]));
        }
        return copy;
    }

    /**
     * [colours], two of each stroke, turned into [teal]: the narrowest stroke with a hue is the line itself and gets just
     * that, the others are as much darker or lighter than it as they were. Greys stay, and so does what shows through.
     * Null if no stroke has a hue.
     */
    static int[] colours(int[] colours, float[] widths, int teal) {
        int line = -1;
        for (int i = 0; i < widths.length; i++) {
            if (widths[i] > 0 && hue(colours[2 * i]) && (line < 0 || widths[i] <= widths[line])) line = i;
        }
        if (line < 0) return null;
        double was = Math.max(1, light(colours[2 * line]));
        int[] out = colours.clone();
        for (int i = 0; i < out.length; i++) if (hue(out[i])) out[i] = shade(teal, light(out[i]) / was) & 0xFFFFFF | out[i] & 0xFF000000;
        return out;
    }

    private static boolean hue(int c) {
        int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255;
        return c >>> 24 != 0 && Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) >= GREY;
    }

    /** How light a colour looks, 0 to 255. */
    static double light(int c) { return 0.2126 * (c >> 16 & 255) + 0.7152 * (c >> 8 & 255) + 0.0722 * (c & 255); }

    private static int shade(int c, double by) {
        int out = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            double part = c >> shift & 255;
            out |= (int) Math.round(by <= 1 ? part * by : 255 - (255 - part) / by) << shift;
        }
        return out;
    }

    // ---------------------------------------------------------------------------------- log

    /** The strokes of a style where they are widest, for the log. */
    private static String strokes(Object style) throws ReflectiveOperationException {
        Object zooms = NativeCameraEvents.get(style, "c");
        int n = Array.getLength(zooms);
        if (n == 0) return "[]";
        Object last = Array.get(zooms, n - 1), strokes = NativeCameraEvents.get(last, "o");
        StringBuilder out = new StringBuilder("order ").append(NativeCameraEvents.get(last, "E")).append(" [");
        for (int i = 0; i < Array.getLength(strokes); i++) {
            Object s = Array.get(strokes, i);
            out.append(i > 0 ? ", " : "").append(Integer.toHexString((int) NativeCameraEvents.get(s, "b"))).append(' ').append(NativeCameraEvents.get(s, "d"));
        }
        return out.append(']').toString();
    }

    private static void say(String what) {
        synchronized (said) {
            if (said.size() < 200 && said.add(what)) Log.i(TAG, what);
        }
    }

    private static void failed(String what, Throwable t) {
        synchronized (said) {
            if (said.size() < 200 && said.add(what + t)) Log.w(TAG, what, t);
        }
    }
}
