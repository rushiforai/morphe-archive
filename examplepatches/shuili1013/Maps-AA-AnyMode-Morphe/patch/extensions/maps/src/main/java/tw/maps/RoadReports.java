package tw.maps;

import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * A point that is missing, reported while driving, if that is switched on in Pamogug: in the menu Maps has for reports, on
 * the phone and in the car, with what follows as Maps does it: the page that waits a few seconds and can be undone.
 * What comes of it goes to Pamogug and never to Google. Accidents and the like stay Maps' own.
 */
public final class RoadReports {
    private static final String TAG = "PamogugReports";
    private static final Uri TAPS = Uri.parse("content://tw.pamogug.app.settings/v1/taps");
    /** The numbers of ckec, and the same ones of cgwc. All that has to do with speed or red light cameras. */
    private static final int FIXED = 4;
    private static final int[] CAMERAS = {FIXED, 5, 14, 27, 28, 29, 30}, CAMERAS_OF_OLD = {2, 3, 12};
    /** Where the icon of the page would be loaded from. */
    private static final String PICTURE = "pamogug:";
    /** A tile that was pressed is what the next report is about, that long. */
    private static final long PRESSED_MS = 60_000;
    /** How long the way driven last is still taken for that of now, standing at a light. */
    private static final long HEADING_MS = 180_000;

    /** What can be missing, with the words of server/src/taps.ts. */
    enum Kind {
        SPEED("speed", "測速照相", "Speed camera", CameraPlace.Kind.SPEED),
        RED("red", "闖紅燈照相", "Red light camera", CameraPlace.Kind.ENFORCEMENT),
        BOTH("both", "測速＋闖紅燈", "Speed + red light", CameraPlace.Kind.ENFORCEMENT);

        final String word, chinese, english;
        final CameraPlace.Kind icon;

        Kind(String word, String chinese, String english, CameraPlace.Kind icon) { this.word = word; this.chinese = chinese; this.english = english; this.icon = icon; }
        String name(boolean zh) { return zh ? chinese : english; }
        static Kind of(String word) { for (Kind k : values()) if (k.word.equals(word)) return k; return null; }
    }

    private static final ThreadLocal<Object> asked = new ThreadLocal<>();
    private static Kind pressed;
    private static long pressedAt, headingAt = Long.MIN_VALUE;
    private static double heading = Double.NaN;

    private RoadReports() {}

    public static boolean on() {
        try {
            Context app = NativeCameraEvents.application();
            return app != null && ManagerSettings.roadReports(app);
        } catch (Throwable t) {
            Log.w(TAG, "not known whether on", t);
            return false;
        }
    }

    /** Whether the button is there, which Maps says only [maps] for who has signed in. */
    public static boolean allowed(boolean maps) { return maps || on(); }

    /** What knows the kinds (aocv) is about to say them. */
    public static void asked(Object has) { asked.set(has); }

    /**
     * The kinds Maps offers, those of cameras left out while ours are there. Who has not signed in cannot report to
     * Google, and gets the button for ours alone.
     */
    public static Object kinds(Object list) {
        Object has = asked.get();
        asked.remove();
        if (has == null || !on()) return list;
        try {
            List<Object> left = new ArrayList<>();
            if (signedIn(has)) for (Object kind : (Collection<?>) list) if (!camera(kind)) left.add(kind);
            return immutable(list, left);
        } catch (Throwable t) {
            Log.w(TAG, "kinds stay", t);
            return list;
        }
    }

    private static boolean signedIn(Object has) throws ReflectiveOperationException {
        Object accounts = NativeCameraEvents.get(has, "f");
        if (accounts == null) return false;
        Object current = NativeCameraEvents.call(accounts, "d");
        for (Method m : accounts.getClass().getMethods()) {
            if (m.getName().equals("C") && m.getReturnType() == boolean.class && m.getParameterCount() == 1) { m.setAccessible(true); return (boolean) m.invoke(accounts, current); }
        }
        return false;
    }

    /** One of the three messages that say what a tile is for. */
    private static boolean camera(Object kind) throws ReflectiveOperationException {
        switch (kind.getClass().getSimpleName()) {
            case "cgwd": return among((int) NativeCameraEvents.get(kind, "c"), CAMERAS_OF_OLD);
            case "cgvk":
                Object report = NativeCameraEvents.get(kind, "d");
                return report != null && among((int) NativeCameraEvents.get(report, "c"), CAMERAS);
            case "clgw": return among((int) NativeCameraEvents.get(kind, "b"), CAMERAS);
            default: return false;
        }
    }

    private static boolean among(int number, int[] numbers) { for (int n : numbers) if (n == number) return true; return false; }

    private static Object immutable(Object like, List<Object> list) throws ReflectiveOperationException {
        return Class.forName("com.google.common.collect.ImmutableList", false, like.getClass().getClassLoader()).getMethod("copyOf", Collection.class).invoke(null, list);
    }

    /** The tiles (bnau) of a [menu] (aodh), ours first. */
    public static Object tiles(Object menu, Object list) {
        if (!on()) return list;
        try {
            List<Object> all = new ArrayList<>();
            for (Kind kind : Kind.values()) all.add(tile(menu, kind));
            all.addAll((Collection<?>) list);
            return immutable(list, all);
        } catch (Throwable t) {
            Log.w(TAG, "no tiles of our own", t);
            return list;
        }
    }

    private static Object tile(Object menu, Kind kind) throws ReflectiveOperationException {
        ClassLoader maps = menu.getClass().getClassLoader();
        Class<?> press = Class.forName("bnat", false, maps), message = Class.forName("cgvk", false, maps);
        Object says = message(maps, kind), page = NativeCameraEvents.get(menu, "b");
        Method opens = Class.forName("aodg", false, maps).getMethod("b", message);
        InvocationHandler pressing = (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) return method.getName().equals("equals") ? (Object) (proxy == args[0]) : method.getName().equals("hashCode") ? (Object) System.identityHashCode(proxy) : TAG;
            pressed = kind;
            pressedAt = SystemClock.elapsedRealtime();
            opens.invoke(page, says);
            return null;
        };
        Class<?> words = Class.forName("biej", false, maps), log = Class.forName("bdpe", false, maps), number = Class.forName("bylb", false, maps);
        Object name = Class.forName("bido", false, maps).getMethod("f", CharSequence.class).invoke(null, kind.name(NativeCameraEvents.chinese()));
        Object logged = log.getMethod("d", number).invoke(null, Class.forName("cpws", false, maps).getField("dy").get(null));
        Object makes = NativeCameraEvents.get(menu, "a");
        Method made = Class.forName("bnas", false, maps).getMethod("a", Class.forName("aocr", false, maps), Class.forName("bifc", false, maps), boolean.class, boolean.class, words, press, log);
        made.setAccessible(true);
        return made.invoke(makes, null, icon(maps, kind), false, false, name, Proxy.newProxyInstance(maps, new Class<?>[] {press}, pressing), logged);
    }

    /** What Maps' server would send for such a kind: a report of a fixed camera, with our words. */
    private static Object message(ClassLoader maps, Kind kind) throws ReflectiveOperationException {
        boolean zh = NativeCameraEvents.chinese();
        byte[] report = bytes(new Object[] {1, FIXED, 2, zh ? "回報" + kind.chinese : "Reporting: " + kind.english, 4, zh ? "已回報" + kind.chinese : "Reported: " + kind.english});
        byte[] all = bytes(new Object[] {2, report, 3, PICTURE + kind.word, 5, kind.name(zh)});
        Object like = Class.forName("cgvk", false, maps).getField("a").get(null);
        return NativeCameraEvents.parse(like, all);
    }

    /** A protocol buffer message: number of a field, what is in it, and so on. */
    static byte[] bytes(Object[] fields) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (int i = 0; i < fields.length; i += 2) {
            int field = (int) fields[i];
            Object is = fields[i + 1];
            if (is instanceof Integer) { number(out, field << 3); number(out, (int) is); continue; }
            byte[] in = is instanceof byte[] ? (byte[]) is : ((String) is).getBytes(StandardCharsets.UTF_8);
            number(out, field << 3 | 2);
            number(out, in.length);
            out.write(in, 0, in.length);
        }
        return out.toByteArray();
    }

    private static void number(ByteArrayOutputStream out, int n) {
        for (; n > 127; n >>>= 7) out.write(n & 127 | 128);
        out.write(n);
    }

    private static Object icon(ClassLoader maps, Kind kind) throws ReflectiveOperationException {
        float density = NativeCameraEvents.application().getResources().getDisplayMetrics().density;
        Bitmap drawn = NativeCameraIcons.icon(kind.icon, NativeCameraIcons.CARD_DP, density, false, CameraAheadView.dark);
        return Class.forName("bfry", false, maps).getMethod("be", Bitmap.class).invoke(null, drawn);
    }

    /** The picture (bifc) for where one is to be loaded from (bnek), or null if it is not one of ours. */
    public static Object picture(Object from) {
        try {
            Object address = NativeCameraEvents.get(from, "a");
            Kind kind = address instanceof String && ((String) address).startsWith(PICTURE) ? Kind.of(((String) address).substring(PICTURE.length())) : null;
            return kind == null ? null : icon(from.getClass().getClassLoader(), kind);
        } catch (Throwable t) {
            Log.w(TAG, "no picture", t);
            return null;
        }
    }

    /** The way driven, from where [NativeCameraUi] follows it. NaN when it is not known, as while standing. */
    static void driving(double towards) {
        if (Double.isNaN(towards)) return;
        heading = towards;
        headingAt = SystemClock.elapsedRealtime();
    }

    static double towards(double now, double last, long since) { return !Double.isNaN(now) ? now : since <= HEADING_MS ? last : Double.NaN; }

    /** Whether Maps must not send the report of a [type] (ckec) at [location] (ajua) that is due: then it is ours. */
    public static boolean taken(Object location, Object type) {
        try {
            if (!mine(type)) return false;
        } catch (Throwable t) {
            Log.w(TAG, "a report stays Maps'", t);
            return false;
        }
        // From here on it is never Google's, whatever goes wrong.
        try {
            long now = SystemClock.elapsedRealtime();
            Kind kind = pressed != null && now - pressedAt <= PRESSED_MS ? pressed : Kind.SPEED;
            pressed = null;
            double towards = towards(NativeCameraUi.optional(location, "h"), heading, headingAt == Long.MIN_VALUE ? Long.MAX_VALUE : now - headingAt);
            boolean zh = NativeCameraEvents.chinese();
            if (location == null || Double.isNaN(towards)) {
                say(zh ? "還不知道車行方向，沒有送出。開動後再試一次。" : "Not sent: your direction is not known yet. Try again once you are moving.");
                return true;
            }
            ContentValues tap = new ContentValues();
            tap.put("answer", "new");
            tap.put("kind", kind.word);
            tap.put("lat", ((Number) NativeCameraEvents.get(location, "c")).doubleValue());
            tap.put("lng", ((Number) NativeCameraEvents.get(location, "d")).doubleValue());
            tap.put("heading", (int) Math.round((towards % 360 + 360) % 360) % 360);
            hand(tap);
        } catch (Throwable t) {
            Log.w(TAG, "a report is lost", t);
        }
        return true;
    }

    /** The mark Maps puts on the map for a report of its own. */
    public static boolean unmarked(Object type) {
        try {
            return mine(type);
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean mine(Object type) throws ReflectiveOperationException {
        return type != null && among((int) NativeCameraEvents.get(type, "C"), CAMERAS) && on();
    }

    /** To Pamogug, which keeps it until there is a network. */
    static void hand(ContentValues tap) throws ReflectiveOperationException {
        Context app = NativeCameraEvents.application();
        new Thread(() -> {
            try {
                app.getContentResolver().insert(TAPS, tap);
            } catch (RuntimeException e) {
                Log.w(TAG, "Pamogug did not take it: " + e.getClass().getSimpleName());
            }
        }, TAG).start();
    }

    private static void say(String words) {
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                Toast.makeText(NativeCameraEvents.application(), words, Toast.LENGTH_LONG).show();
            } catch (Throwable t) {
                Log.w(TAG, "not said", t);
            }
        });
    }
}
