package dev.jason.gboardpatches.extension.japaneseqwertyglide;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Romaji glide on the Japanese QWERTY kana layout without the stock Delight5 decoder.
 *
 * <p>The Latin gesture handler supplies strokes on the kana layout. Final strokes are decoded by
 * the bundled sumire-glide engine into hiragana and sent to Mozc as PLAIN_TEXT (Mozc composes
 * PLAIN_TEXT literally, so hiragana is sent, not romaji). Until the engine is loaded, or when this
 * build does not bundle it, a naive nearest-key decoder is used.</p>
 */
final class GboardJapaneseRomajiGlide {
    static final String TAG = "GboardJaRomajiGlide";
    static final int LAYOUT_CHANGED = -10044;
    static final int GESTURE_IN_PROGRESS = -10028;
    static final int GESTURE_FINAL = -10029;
    private static final double CORNER_DEGREES = 50;

    private static final Map<Object, Object> LAYOUTS = new WeakHashMap<Object, Object>();
    private static int failureLogs;

    interface Sender {
        void send(Stroke stroke) throws Exception;

        /** Shows readings in the candidate strip while the glide is still in progress. */
        void preview(Object manager, List<String> readings) throws Exception;

        /** Removes a preview shown by {@link #preview}; a no-op when none is visible. */
        void clearPreview(Object manager) throws Exception;
    }

    static final int PREVIEW_SIZE = 3;
    static final long PREVIEW_INTERVAL_MS = 120;
    private static final Object BACKEND_LOCK = new Object();
    private static Executor previewWorker = newPreviewWorker();
    private static Executor mainThread = newMainThread();
    private static boolean gliding;
    /** Bumped by every key event and input-session change of the kana layout (main thread). */
    private static volatile long editVersion;
    private static boolean previewBusy;
    private static long previewGeneration;
    private static long lastPreviewMs = Long.MIN_VALUE / 2;

    private static Executor newMainThread() {
        final Handler handler = new Handler(Looper.getMainLooper());
        return new Executor() {
            @Override
            public void execute(Runnable task) {
                handler.post(task);
            }
        };
    }

    private static Executor newPreviewWorker() {
        return new ThreadPoolExecutor(1, 1, 0, TimeUnit.MILLISECONDS, new ArrayBlockingQueue<Runnable>(1),
                new ThreadFactory() {
                    @Override
                    public Thread newThread(Runnable task) {
                        Thread worker = new Thread(task, "GboardJaRomajiPreview");
                        worker.setDaemon(true);
                        return worker;
                    }
                }, new ThreadPoolExecutor.DiscardPolicy());
    }

    /** One final kana-layout glide: the Japanese readings plus what an English decoder needs. */
    static final class Stroke {
        final Object context;
        final Object manager;
        final Object layout;
        final Object touch;
        /** Hiragana readings, best first; empty when neither decoder found a reading. */
        final List<GboardRomajiReading> readings;
        /** Letters of the keys nearest to the first and last touch point (empty when unknown). */
        final String startKeys;
        final String endKeys;
        /** {@link #editVersion()} when the stroke ended; a later edit makes its delivery stale. */
        final long editVersion = GboardJapaneseRomajiGlide.editVersion;

        Stroke(Object context, Object manager, Object layout, Object touch, List<GboardRomajiReading> readings) {
            this(context, manager, layout, touch, readings, "", "");
        }

        Stroke(Object context, Object manager, Object layout, Object touch, List<GboardRomajiReading> readings,
                String startKeys, String endKeys) {
            this.context = context;
            this.manager = manager;
            this.layout = layout;
            this.touch = touch;
            this.readings = readings;
            this.startKeys = startKeys;
            this.endKeys = endKeys;
        }
    }

    private static volatile java.lang.ref.WeakReference<Object> imeReference;

    /** Remembers the Japanese IME that handles key events, for UPDATE_COMPOSITION delivery. */
    static void observeIme(Object ime) {
        if (ime != null && japaneseIme() != ime) {
            imeReference = new java.lang.ref.WeakReference<Object>(ime);
        }
    }

    /** True while a kana-layout stroke is in progress (main thread). */
    static boolean isGliding() {
        return gliding;
    }

    static Object japaneseIme() {
        java.lang.ref.WeakReference<Object> reference = imeReference;
        return reference == null ? null : reference.get();
    }

    private GboardJapaneseRomajiGlide() {
    }

    static final class Point {
        final float x;
        final float y;
        /** Elapsed milliseconds since the stroke started, or -1 when unknown. */
        final long timeMs;

        Point(float x, float y) {
            this(x, y, -1);
        }

        Point(float x, float y, long timeMs) {
            this.x = x;
            this.y = y;
            this.timeMs = timeMs;
        }
    }

    /** Letter key of layout.g: code d, center (h, i) and size (j, k) in keyboard pixels. */
    static final class KeyRect {
        final char letter;
        final float x;
        final float y;
        final float width;
        final float height;

        KeyRect(char letter, float x, float y, float width, float height) {
            this.letter = letter;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
    }

    interface BackendFactory {
        GboardRomajiGlideBackend create(Context context) throws Exception;
    }

    private static final BackendFactory SUMIRE_FACTORY = new BackendFactory() {
        @Override
        public GboardRomajiGlideBackend create(Context context) throws Exception {
            return GboardSumireGlideNative.create(context);
        }
    };
    private static final Map<Object, GboardRomajiGlideGeometry> GEOMETRIES =
            new WeakHashMap<Object, GboardRomajiGlideGeometry>();
    private static BackendFactory backendFactory = SUMIRE_FACTORY;
    private static volatile GboardRomajiGlideBackend backend;
    private static boolean backendRequested;
    private static GboardRomajiGlideGeometry appliedGeometry;

    static final class KeyCenter {
        final char letter;
        final float x;
        final float y;

        KeyCenter(char letter, float x, float y) {
            this.letter = letter;
            this.x = x;
            this.y = y;
        }
    }

    /** Handles one handler event of a kana manager. Returns true when the stroke is consumed. */
    static boolean handle(Object context, Object manager, Object event, Sender sender) {
        boolean gesture = false;
        try {
            Object[] actions = (Object[]) field(event, "b");
            if (actions == null || actions.length != 1 || actions[0] == null) {
                return false;
            }
            Object action = actions[0];
            int code = ((Number) field(action, "c")).intValue();
            if (code == LAYOUT_CHANGED) {
                Object layout = field(action, "e");
                synchronized (LAYOUTS) {
                    LAYOUTS.put(manager, layout);
                    GEOMETRIES.put(manager, layout == null ? null : GboardRomajiGlideGeometry.of(keyRects(layout)));
                }
                requestBackend(manager);
                return false;
            }
            gesture = code == GESTURE_IN_PROGRESS || code == GESTURE_FINAL;
            if (!gesture) {
                editVersion++;
                endGlide(manager, sender);
                return false;
            }
            if (code == GESTURE_IN_PROGRESS) {
                if (!gliding) {
                    gliding = true;
                    previewGeneration++;
                    lastPreviewMs = Long.MIN_VALUE / 2;
                }
                submitPreview(manager, field(action, "e"), sender);
                return true;
            }
            endGlide(manager, sender);
            Object touch = field(action, "e");
            Object layout;
            GboardRomajiGlideGeometry geometry;
            synchronized (LAYOUTS) {
                layout = LAYOUTS.get(manager);
                geometry = GEOMETRIES.get(manager);
            }
            List<GboardRomajiReading> readings = decodeWithBackend(geometry, touch);
            if (readings == null) {
                String romaji = decode(layout, touch);
                String hiragana = romaji == null ? null : GboardRomajiKana.toHiragana(romaji);
                log("romaji glide: naive romaji=" + (romaji == null ? "<none>" : romaji)
                        + ", hiragana=" + (hiragana == null ? "<none>" : hiragana));
                if (hiragana != null && !hiragana.isEmpty()) {
                    readings = Collections.singletonList(new GboardRomajiReading(hiragana, 0));
                }
            }
            String[] endpoints = endpointKeys(layout, touch);
            sender.send(new Stroke(context, manager, layout, touch,
                    readings == null ? Collections.<GboardRomajiReading>emptyList() : readings,
                    endpoints[0], endpoints[1]));
            return true;
        } catch (Throwable failure) {
            logFailure("romaji glide: stroke dropped", failure);
            return gesture;
        }
    }

    /** Decodes with sumire-glide when it is loaded; null falls back to the naive decoder. */
    static List<GboardRomajiReading> decodeWithBackend(GboardRomajiGlideGeometry geometry, Object touch) {
        return decodeWithBackend(geometry, touch, true);
    }

    private static List<GboardRomajiReading> decodeWithBackend(GboardRomajiGlideGeometry geometry, Object touch,
            boolean verbose) {
        GboardRomajiGlideBackend current = backend;
        if (current == null || geometry == null || touch == null) {
            if (verbose) {
                log("romaji glide: sumire unavailable (engine=" + (current != null)
                        + ", geometry=" + (geometry != null) + ")");
            }
            return null;
        }
        try {
            List<Point> points = extractPoints(touch);
            if (points.size() < 2) {
                return null;
            }
            long started = System.nanoTime();
            List<GboardRomajiReading> readings;
            // The native engine is not thread-safe: previews decode on a worker, finals on the main thread.
            synchronized (BACKEND_LOCK) {
                if (appliedGeometry != geometry) {
                    current.setLayout(geometry.coords, geometry.mask);
                    appliedGeometry = geometry;
                }
                readings = current.decode(geometry.pack(points));
            }
            if (verbose) {
                log("romaji glide: sumire readings=" + readings + " points=" + points.size()
                        + " micros=" + (System.nanoTime() - started) / 1000);
            }
            return readings.isEmpty() ? null : readings;
        } catch (Throwable failure) {
            logFailure("romaji glide: sumire decode failed", failure);
            return null;
        }
    }

    /** Decodes the stroke so far off the main thread, at most every {@value #PREVIEW_INTERVAL_MS} ms. */
    private static void submitPreview(final Object manager, final Object touch, final Sender sender) {
        long now = SystemClock.uptimeMillis();
        final GboardRomajiGlideGeometry geometry;
        synchronized (LAYOUTS) {
            geometry = GEOMETRIES.get(manager);
        }
        if (previewBusy || touch == null || geometry == null || backend == null
                || now - lastPreviewMs < PREVIEW_INTERVAL_MS) {
            return;
        }
        previewBusy = true;
        lastPreviewMs = now;
        final long generation = previewGeneration;
        previewWorker.execute(new Runnable() {
            @Override
            public void run() {
                final List<GboardRomajiReading> readings = decodeWithBackend(geometry, touch, false);
                mainThread.execute(new Runnable() {
                    @Override
                    public void run() {
                        previewBusy = false;
                        if (!gliding || generation != previewGeneration || readings == null) {
                            return;
                        }
                        List<String> texts = new ArrayList<String>();
                        for (GboardRomajiReading reading : readings) {
                            texts.add(reading.text);
                            if (texts.size() == PREVIEW_SIZE) {
                                break;
                            }
                        }
                        try {
                            sender.preview(manager, texts);
                        } catch (Throwable failure) {
                            logFailure("romaji glide: preview failed", failure);
                        }
                    }
                });
            }
        });
    }

    /** Ends the current glide: stale preview results are dropped and a visible preview is removed. */
    /** False once a key was typed or the input session changed after the stroke ended. */
    static boolean isCurrent(Stroke stroke) {
        return stroke != null && stroke.editVersion == editVersion;
    }

    /**
     * Input-session change: ends any glide, drops pending deliveries and previews, and removes a
     * visible preview through {@code sender}.
     */
    static void resetSession(Object manager, Sender sender) {
        editVersion++;
        if (manager != null && sender != null) {
            endGlide(manager, sender);
        } else {
            gliding = false;
            previewGeneration++;
        }
    }

    private static void endGlide(Object manager, Sender sender) {
        boolean wasGliding = gliding;
        gliding = false;
        previewGeneration++;
        if (wasGliding) {
            try {
                sender.clearPreview(manager);
            } catch (Throwable failure) {
                logFailure("romaji glide: preview cleanup failed", failure);
            }
        }
    }

    /** Starts loading sumire-glide once, off the main thread, from the keyboard's application context. */
    private static void requestBackend(Object manager) {
        synchronized (GEOMETRIES) {
            if (backendRequested || backend != null) {
                return;
            }
            backendRequested = true;
        }
        final Context context;
        try {
            Object value = field(manager, "a");
            if (!(value instanceof Context)) {
                log("romaji glide: sumire skipped (no context)");
                return;
            }
            Context application = ((Context) value).getApplicationContext();
            context = application != null ? application : (Context) value;
        } catch (Throwable failure) {
            logFailure("romaji glide: sumire context unavailable", failure);
            return;
        }
        final BackendFactory factory = backendFactory;
        Thread loader = new Thread(new Runnable() {
            @Override
            public void run() {
                long started = System.nanoTime();
                try {
                    backend = factory.create(context);
                    log("romaji glide: sumire loaded in " + (System.nanoTime() - started) / 1000000 + " ms");
                } catch (Throwable failure) {
                    log("romaji glide: sumire load failed: " + failure);
                    logFailure("romaji glide: sumire load failed", failure);
                }
            }
        }, "GboardJaRomajiGlideLoader");
        loader.setDaemon(true);
        loader.start();
    }

    static List<KeyRect> keyRects(Object layout) throws ReflectiveOperationException {
        List<KeyRect> result = new ArrayList<KeyRect>();
        Object keys = field(layout, "g");
        if (!(keys instanceof List)) {
            return result;
        }
        for (Object key : (List<?>) keys) {
            if (key == null) {
                continue;
            }
            char letter = letter(((Number) field(key, "d")).intValue());
            float[] floats = floats(key);
            if (letter != 0 && floats.length >= 4) {
                result.add(new KeyRect(letter, floats[0], floats[1], floats[2], floats[3]));
            }
        }
        return result;
    }

    static String decode(Object layout, Object touch) throws ReflectiveOperationException {
        if (layout == null || touch == null) {
            log("missing layout=" + (layout == null) + " touch=" + (touch == null));
            return null;
        }
        List<Point> points = extractPoints(touch);
        if (points.size() < 2) {
            log("touch points not found (count=" + points.size() + ")");
            return null;
        }
        List<KeyCenter> origin = keyCenters(layout, false);
        List<KeyCenter> centered = keyCenters(layout, true);
        if (origin.isEmpty()) {
            log("no letter keys with geometry in layout");
            return null;
        }
        double originError = meanDistance(points, origin);
        double centeredError = centered.isEmpty() ? Double.MAX_VALUE : meanDistance(points, centered);
        List<KeyCenter> keys = centeredError < originError ? centered : origin;
        log("naive decode: points=" + points.size() + ", keys=" + keys.size()
                + ", meanDist(origin)=" + originError + " meanDist(centered)=" + centeredError);
        return corners(points, keys);
    }

    /** Collapsed nearest-key path, e.g. "kjhgfdsa". */
    static String path(List<Point> points, List<KeyCenter> keys) {
        StringBuilder builder = new StringBuilder();
        for (Point point : points) {
            append(builder, nearest(point, keys).letter);
        }
        return builder.toString();
    }

    /** Start key, keys at sharp turns, and end key; adjacent duplicates collapsed. */
    static String corners(List<Point> points, List<KeyCenter> keys) {
        List<Point> pruned = new ArrayList<Point>();
        for (Point point : points) {
            if (pruned.isEmpty() || distance(pruned.get(pruned.size() - 1), point) > 1e-3) {
                pruned.add(point);
            }
        }
        StringBuilder builder = new StringBuilder();
        append(builder, nearest(pruned.get(0), keys).letter);
        int window = Math.max(1, pruned.size() / 20);
        for (int index = window; index + window < pruned.size(); index++) {
            if (turnDegrees(pruned.get(index - window), pruned.get(index), pruned.get(index + window))
                    >= CORNER_DEGREES) {
                append(builder, nearest(pruned.get(index), keys).letter);
            }
        }
        append(builder, nearest(pruned.get(pruned.size() - 1), keys).letter);
        return builder.toString();
    }

    private static void append(StringBuilder builder, char letter) {
        if (builder.length() == 0 || builder.charAt(builder.length() - 1) != letter) {
            builder.append(letter);
        }
    }

    static double turnDegrees(Point before, Point at, Point after) {
        double ax = at.x - before.x;
        double ay = at.y - before.y;
        double bx = after.x - at.x;
        double by = after.y - at.y;
        double lengths = Math.hypot(ax, ay) * Math.hypot(bx, by);
        if (lengths == 0) {
            return 0;
        }
        double cos = Math.max(-1, Math.min(1, (ax * bx + ay * by) / lengths));
        return Math.toDegrees(Math.acos(cos));
    }

    static final int ENDPOINT_KEYS = 2;

    /** The {@value #ENDPOINT_KEYS} letters nearest to the first and to the last touch point. */
    static String[] endpointKeys(Object layout, Object touch) {
        try {
            if (layout == null || touch == null) {
                return new String[] {"", ""};
            }
            List<Point> points = extractPoints(touch);
            List<KeyCenter> keys = keyCenters(layout, false);
            if (points.isEmpty() || keys.isEmpty()) {
                return new String[] {"", ""};
            }
            return new String[] {nearestLetters(points.get(0), keys), nearestLetters(points.get(points.size() - 1), keys)};
        } catch (Throwable failure) {
            logFailure("romaji glide: endpoint keys unavailable", failure);
            return new String[] {"", ""};
        }
    }

    private static String nearestLetters(final Point point, List<KeyCenter> keys) {
        List<KeyCenter> sorted = new ArrayList<KeyCenter>(keys);
        Collections.sort(sorted, new Comparator<KeyCenter>() {
            @Override
            public int compare(KeyCenter left, KeyCenter right) {
                return Double.compare(Math.hypot(point.x - left.x, point.y - left.y),
                        Math.hypot(point.x - right.x, point.y - right.y));
            }
        });
        StringBuilder letters = new StringBuilder();
        for (int index = 0; index < sorted.size() && index < ENDPOINT_KEYS; index++) {
            letters.append(sorted.get(index).letter);
        }
        return letters.toString();
    }

    private static KeyCenter nearest(Point point, List<KeyCenter> keys) {
        KeyCenter best = keys.get(0);
        double bestDistance = Double.MAX_VALUE;
        for (KeyCenter key : keys) {
            double d = Math.hypot(point.x - key.x, point.y - key.y);
            if (d < bestDistance) {
                bestDistance = d;
                best = key;
            }
        }
        return best;
    }

    private static double meanDistance(List<Point> points, List<KeyCenter> keys) {
        double sum = 0;
        for (Point point : points) {
            KeyCenter key = nearest(point, keys);
            sum += Math.hypot(point.x - key.x, point.y - key.y);
        }
        return sum / points.size();
    }

    private static double distance(Point a, Point b) {
        return Math.hypot(a.x - b.x, a.y - b.y);
    }

    /** Letter keys of layout.g with code d. Floats ordered by field name are read as (x, y[, w, h]). */
    static List<KeyCenter> keyCenters(Object layout, boolean centerFromOrigin)
            throws ReflectiveOperationException {
        List<KeyCenter> result = new ArrayList<KeyCenter>();
        Object keys = field(layout, "g");
        if (!(keys instanceof List)) {
            return result;
        }
        for (Object key : (List<?>) keys) {
            if (key == null) {
                continue;
            }
            char letter = letter(((Number) field(key, "d")).intValue());
            if (letter == 0) {
                continue;
            }
            float[] floats = floats(key);
            if (floats.length < 2 || (centerFromOrigin && floats.length < 4)) {
                continue;
            }
            float x = floats[0];
            float y = floats[1];
            if (centerFromOrigin) {
                x += floats[2] / 2f;
                y += floats[3] / 2f;
            }
            result.add(new KeyCenter(letter, x, y));
        }
        return result;
    }

    static char letter(int code) {
        if (code >= 'A' && code <= 'Z') {
            return (char) (code + ('a' - 'A'));
        }
        if (code >= 'a' && code <= 'z') {
            return (char) code;
        }
        if (code == '-' || code == 0x30FC) {
            return '-';
        }
        return 0;
    }

    /** Points as a repeated message of (x, y, ...) floats, or as parallel float lists. */
    static List<Point> extractPoints(Object touch) throws ReflectiveOperationException {
        List<Point> points = new ArrayList<Point>();
        List<List<?>> floatLists = new ArrayList<List<?>>();
        for (Field field : instanceFields(touch.getClass())) {
            List<?> items = asList(field.get(touch));
            if (items == null || items.isEmpty()) {
                continue;
            }
            Object first = items.get(0);
            if (first instanceof Float) {
                floatLists.add(items);
                continue;
            }
            if (first == null || first instanceof Number || first instanceof CharSequence) {
                continue;
            }
            if (floats(first).length < 2) {
                continue;
            }
            for (Object item : items) {
                float[] values = floats(item);
                if (values.length >= 2) {
                    points.add(new Point(values[0], values[1], firstLong(item)));
                }
            }
            return points;
        }
        if (floatLists.size() >= 2 && floatLists.get(0).size() == floatLists.get(1).size()) {
            List<?> xs = floatLists.get(0);
            List<?> ys = floatLists.get(1);
            for (int index = 0; index < xs.size(); index++) {
                points.add(new Point(((Number) xs.get(index)).floatValue(),
                        ((Number) ys.get(index)).floatValue()));
            }
        }
        return points;
    }

    private static List<?> asList(Object value) {
        if (value instanceof List) {
            return (List<?>) value;
        }
        if (value != null && value.getClass().isArray()
                && !value.getClass().getComponentType().isPrimitive()) {
            List<Object> items = new ArrayList<Object>();
            for (int index = 0; index < Array.getLength(value); index++) {
                items.add(Array.get(value, index));
            }
            return items;
        }
        return null;
    }

    /** First long field by obfuscated name order (yyv.h is the elapsed time), or -1. */
    static long firstLong(Object target) throws ReflectiveOperationException {
        for (Field field : instanceFields(target.getClass())) {
            if (field.getType() == long.class) {
                return field.getLong(target);
            }
        }
        return -1;
    }

    static float[] floats(Object target) throws ReflectiveOperationException {
        List<Float> values = new ArrayList<Float>();
        for (Field field : instanceFields(target.getClass())) {
            if (field.getType() == float.class) {
                values.add(field.getFloat(target));
            }
        }
        float[] result = new float[values.size()];
        for (int index = 0; index < result.length; index++) {
            result[index] = values.get(index);
        }
        return result;
    }

    /** Declared instance fields of the class only, ordered by obfuscated name (a, b, ..., aa). */
    static List<Field> instanceFields(Class<?> type) {
        List<Field> fields = new ArrayList<Field>();
        for (Field field : type.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                continue;
            }
            field.setAccessible(true);
            fields.add(field);
        }
        Collections.sort(fields, new Comparator<Field>() {
            @Override
            public int compare(Field left, Field right) {
                int byLength = left.getName().length() - right.getName().length();
                return byLength != 0 ? byLength : left.getName().compareTo(right.getName());
            }
        });
        return fields;
    }

    /**
     * Debug logging, off unless enabled with {@code adb shell setprop log.tag.GboardJaRomajiGlide DEBUG}:
     * the messages contain the decoded readings, that is, what the user typed.
     */
    static void log(String text) {
        if (Log.isLoggable(TAG, Log.DEBUG)) {
            Log.d(TAG, text);
        }
    }

    private static Object field(Object target, String name) throws ReflectiveOperationException {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException ignored) {
                // Continue with the superclass.
            }
        }
        throw new NoSuchFieldException(target.getClass().getName() + "." + name);
    }

    private static void logFailure(String message, Throwable failure) {
        if (++failureLogs <= 5) {
            Log.w(TAG, message, failure);
        }
    }

    static void setBackendForTest(GboardRomajiGlideBackend value) {
        backend = value;
        appliedGeometry = null;
        synchronized (GEOMETRIES) {
            backendRequested = true;
        }
    }

    static void setPreviewExecutorsForTest(Executor worker, Executor main) {
        previewWorker = worker;
        mainThread = main;
    }

    static void resetForTest() {
        previewWorker = newPreviewWorker();
        mainThread = newMainThread();
        gliding = false;
        previewBusy = false;
        previewGeneration++;
        lastPreviewMs = Long.MIN_VALUE / 2;
        synchronized (LAYOUTS) {
            LAYOUTS.clear();
            GEOMETRIES.clear();
        }
        backend = null;
        appliedGeometry = null;
        synchronized (GEOMETRIES) {
            backendRequested = true;
        }
        failureLogs = 0;
    }
}
