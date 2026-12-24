package io.github.forsigh.waze.extension.audioapps.radars;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.SurfaceTexture;
import android.graphics.Typeface;
import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;
import android.opengl.GLES11Ext;
import android.opengl.GLES30;
import android.opengl.GLUtils;
import android.os.SystemClock;
import android.util.Log;
import android.view.Surface;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The other drivers on Waze's maps, phone and car: an arrow shaped like this driver's, in their color and
 * lying on the road, with their name above.
 *
 * <p>They are not map markers. Moving one marker makes Waze build the whole content of the map again, about
 * 50 ms of its drawing thread: at ten moves a second the map itself fell from 34 to 18 frames a second. They
 * are drawn here over each frame of the map instead, so they move with every frame. Waze's map engine shows
 * its frames itself, from native code; so, from the first other driver on, it is given a surface of ours in
 * place of the screen's. Its frame then is a picture, put on the screen with the drivers over it. Without
 * other drivers nothing changes for Waze.
 *
 * <p>Where a place is on the screen follows from the four corners Waze reports for each view. All of it runs
 * on Waze's one map drawing thread, in a GL context of its own.
 */
public final class DriverLayer {
    private static final String TAG = "ForsighRadars";
    private static final float ARROW_DP = 40f;
    /** How thick the arrow is, for its width. */
    private static final float THICK = 0.16f;
    /** The side of the arrow's picture, in pixels. */
    private static final int PICTURE = 192;
    /** While the map stands still, the drivers move this often: as often as Waze draws. */
    private static final long STILL_MS = 33;

    private static volatile RadarApi.Drivers drivers;
    private static volatile boolean broken;
    /** Each map's last view change ({@code MapVisibleAreaChanged}), by map id. */
    private static final Map<String, Object> CHANGES = new ConcurrentHashMap<>();
    private static final Map<Object, String> IDS = Collections.synchronizedMap(new WeakHashMap<Object, String>());
    /** Each map renderer's surface. For the map drawing thread, as all below. */
    private static final Map<Object, Layer> LAYERS = new WeakHashMap<>();
    private static Object rendering;

    private DriverLayer() {
    }

    static void set(RadarApi.Drivers source) {
        drivers = source;
    }

    /** A map moved. {@code map} is Waze's native manager of it, whose only text is the map's id. */
    static void onView(Object map, Object change) {
        if (broken) return;
        try {
            String id = IDS.get(map);
            if (id == null) {
                for (Field f : map.getClass().getDeclaredFields()) {
                    if (f.getType() != String.class || Modifier.isStatic(f.getModifiers())) continue;
                    f.setAccessible(true);
                    id = (String) f.get(map);
                }
                if (id == null) return;
                IDS.put(map, id);
            }
            CHANGES.put(id, change);
        } catch (Throwable t) {
            fail(t); // the map's icons go on
        }
    }

    /** Hook: a map gets its surface. The one to draw on is returned. */
    public static Surface onSurface(Object renderer, Surface screen, int width, int height, int dpi) {
        Layer layer = LAYERS.get(renderer);
        if (layer == null) LAYERS.put(renderer, layer = new Layer());
        layer.close();
        layer.screen = screen;
        layer.width = width;
        layer.height = height;
        layer.dpi = dpi;
        if (drivers == null || broken) return screen;
        try {
            return layer.open();
        } catch (Throwable t) {
            fail(t);
            layer.close();
            return screen;
        }
    }

    /** Hook: its surface changes size. */
    public static void onResize(Object renderer, int width, int height, int dpi) {
        Layer layer = LAYERS.get(renderer);
        if (layer != null) layer.resize(width, height, dpi);
    }

    /** Hook: Waze has let go of the surface, which goes away next. */
    public static void onDetached(Object renderer) {
        Layer layer = LAYERS.get(renderer);
        if (layer == null) return;
        layer.close();
        layer.screen = null;
    }

    /** Hook, before Waze draws a frame of the map. */
    public static void beforeFrame(Object renderer) {
        rendering = renderer;
    }

    /** Hook, after it. {@code drawn} is Waze's answer: false when nothing changed and nothing was drawn. */
    public static void afterFrame(String mapId, boolean drawn) {
        Object renderer = rendering;
        rendering = null;
        Layer layer = LAYERS.get(renderer);
        if (layer == null || layer.screen == null || mapId == null) return;
        try {
            if (layer.input != null) {
                if (!broken) layer.show(mapId, drawn);
            } else if (drivers != null && !broken) {
                attachAgain(renderer, layer, mapId);
            }
        } catch (Throwable t) {
            fail(t);
        }
        if (!broken || layer.input == null) return;
        try {
            attachAgain(renderer, layer, mapId); // Waze draws on the screen again
        } catch (Throwable t) {
            Log.w(TAG, "drivers on the map: the screen was not given back", t);
        }
    }

    private static void fail(Throwable t) {
        broken = true;
        Log.w(TAG, "drivers on the map: off for this run", t);
    }

    /** The surface goes and comes, as when Waze leaves the foreground and returns; {@link #onSurface} then chooses. */
    private static void attachAgain(Object renderer, Layer layer, String mapId) throws Exception {
        Method detach = renderer.getClass().getDeclaredMethod("nativeDetach", String.class);
        detach.setAccessible(true);
        detach.invoke(renderer, mapId);
        for (Method m : renderer.getClass().getDeclaredMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (p.length == 4 && p[0] == Surface.class) {
                m.invoke(renderer, layer.screen, layer.width, layer.height, layer.dpi);
                return;
            }
        }
        throw new NoSuchMethodException("surface created");
    }

    // region geometry

    /** From places to pixels, for one view of the map: the ground is flat, so four corners are enough. */
    static final class View {
        private final double lon0, y0, scale;
        /** Row by row; pixels = (first, second) / third. */
        private final double[] m;
        /** A length on the ground that is small on this screen. */
        private final double step;

        private View(double lon0, double y0, double scale, double[] m, double step) {
            this.lon0 = lon0;
            this.y0 = y0;
            this.scale = scale;
            this.m = m;
            this.step = step;
        }

        /** {@code c}: latitude and longitude of the top left, top right, bottom left, bottom right corners. */
        static View of(double[] c, int width, int height) {
            double lat0 = (c[0] + c[2] + c[4] + c[6]) / 4, lon0 = (c[1] + c[3] + c[5] + c[7]) / 4;
            double scale = 6378137 * Math.cos(Math.toRadians(lat0)), y0 = mercator(lat0);
            double[] x = new double[4], y = new double[4];
            for (int i = 0; i < 4; i++) {
                x[i] = Math.toRadians(c[2 * i + 1] - lon0) * scale;
                y[i] = (mercator(c[2 * i]) - y0) * scale;
            }
            // from the screen as a unit square to the ground (Heckbert), then the other way round
            double dx1 = x[1] - x[3], dx2 = x[2] - x[3], sx = x[0] - x[1] - x[2] + x[3];
            double dy1 = y[1] - y[3], dy2 = y[2] - y[3], sy = y[0] - y[1] - y[2] + y[3];
            double det = dx1 * dy2 - dx2 * dy1;
            double g = (sx * dy2 - dx2 * sy) / det, h = (dx1 * sy - sx * dy1) / det;
            double a = x[1] - x[0] + g * x[1], b = x[2] - x[0] + h * x[2], d = y[1] - y[0] + g * y[1], e = y[2] - y[0] + h * y[2];
            double[] m = {(e - y[0] * h) * width, (x[0] * h - b) * width, (b * y[0] - x[0] * e) * width,
                    (y[0] * g - d) * height, (a - x[0] * g) * height, (x[0] * d - a * y[0]) * height,
                    d * h - e * g, b * g - a * h, a * e - b * d};
            for (double v : m) {
                if (Double.isNaN(v) || Double.isInfinite(v)) return null;
            }
            return new View(lon0, y0, scale, m, Math.hypot(x[3] - x[2], y[3] - y[2]) / 1000);
        }

        private static double mercator(double lat) {
            return Math.log(Math.tan(Math.PI / 4 + Math.toRadians(lat) / 2));
        }

        /** The pixel of a place, from the top left; null when it is not in front of the camera. */
        double[] point(double lat, double lon) {
            return pixel(Math.toRadians(lon - lon0) * scale, (mercator(lat) - y0) * scale);
        }

        private double[] pixel(double x, double y) {
            double w = m[6] * x + m[7] * y + m[8];
            if (w * m[8] <= 0) return null; // the middle of the screen is in front of the camera
            return new double[] {(m[0] * x + m[1] * y + m[2]) / w, (m[3] * x + m[4] * y + m[5]) / w};
        }

        /**
         * A picture {@code size} pixels wide lying on the ground there, its top towards {@code heading}:
         * {right x, right y, forward x, forward y} in pixels, then how slanted the ground is seen (0 from
         * above, near 1 along it). Null out of view.
         */
        double[] lying(double lat, double lon, double heading, double size) {
            double x = Math.toRadians(lon - lon0) * scale, y = (mercator(lat) - y0) * scale;
            double[] at = pixel(x, y), east = pixel(x + step, y), north = pixel(x, y + step);
            if (at == null || east == null || north == null) return null;
            double a = east[0] - at[0], b = north[0] - at[0], c = east[1] - at[1], d = north[1] - at[1];
            double p = Math.hypot(a + d, c - b), q = Math.hypot(a - d, b + c);
            double k = 2 * size / (p + q); // the direction seen without foreshortening keeps the full size
            double sin = Math.sin(Math.toRadians(heading)), cos = Math.cos(Math.toRadians(heading));
            double flat = Math.abs(p - q) / (p + q);
            return new double[] {k * (a * cos - b * sin), k * (c * cos - d * sin), k * (a * sin + b * cos), k * (c * sin + d * cos),
                    Math.sqrt(Math.max(0, 1 - flat * flat))};
        }
    }

    // endregion

    /** One map's way to the screen while there are other drivers. */
    private static final class Layer {
        Surface screen;
        int width, height, dpi;
        /** What Waze draws on; null while it draws on the screen itself. */
        Surface input;
        private float density = 1;
        private SurfaceTexture frames;
        private EGLDisplay display;
        private EGLContext context;
        private EGLSurface window;
        private int frameProgram, pictureProgram, matrix, frameTexture;
        private final float[] transform = new float[16];
        private boolean any;
        private long shownAt;
        private double[] last = new double[0];
        private Object viewChange;
        private View view;
        /** Picture name to {texture, width, height}. */
        private final HashMap<String, int[]> pictures = new HashMap<>();
        private final FloatBuffer corners = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asFloatBuffer();

        /** Puts itself between Waze and the screen, which nothing else may hold. */
        Surface open() {
            Current waze = new Current();
            try {
                density = dpi / 160f;
                display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY);
                int[] wanted = {EGL14.EGL_RENDERABLE_TYPE, 0x40 /* ES 3 */, EGL14.EGL_SURFACE_TYPE, EGL14.EGL_WINDOW_BIT,
                        EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8, EGL14.EGL_BLUE_SIZE, 8, EGL14.EGL_ALPHA_SIZE, 8, EGL14.EGL_NONE};
                EGLConfig[] config = new EGLConfig[1];
                int[] count = new int[1];
                if (!EGL14.eglChooseConfig(display, wanted, 0, config, 0, 1, count, 0) || count[0] == 0) throw egl("config");
                context = EGL14.eglCreateContext(display, config[0], EGL14.EGL_NO_CONTEXT,
                        new int[] {EGL14.EGL_CONTEXT_CLIENT_VERSION, 3, EGL14.EGL_NONE}, 0);
                if (context == null || context == EGL14.EGL_NO_CONTEXT) throw egl("context");
                window = EGL14.eglCreateWindowSurface(display, config[0], screen, new int[] {EGL14.EGL_NONE}, 0);
                if (window == null || window == EGL14.EGL_NO_SURFACE) throw egl("window");
                if (!EGL14.eglMakeCurrent(display, window, window, context)) throw egl("current");
                prepare();
                frames = new SurfaceTexture(frameTexture);
                frames.setDefaultBufferSize(width, height);
                input = new Surface(frames);
                Log.i(TAG, "drivers on the map: on, " + width + "x" + height);
                return input;
            } finally {
                waze.back();
            }
        }

        /** Leaves the screen free. */
        void close() {
            if (input != null) input.release();
            if (frames != null) frames.release();
            if (window != null && window != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(display, window);
            if (context != null && context != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(display, context); // and all in it
            input = null;
            frames = null;
            window = null;
            context = null;
            pictures.clear();
            any = false;
            viewChange = null;
        }

        void resize(int width, int height, int dpi) {
            this.width = width;
            this.height = height;
            this.dpi = dpi;
            density = dpi / 160f;
            viewChange = null;
            if (frames != null) frames.setDefaultBufferSize(width, height);
        }

        private static RuntimeException egl(String what) {
            return new IllegalStateException("no " + what + ", EGL error " + EGL14.eglGetError());
        }

        /** Puts Waze's last frame on the screen with the drivers over it, if either has changed. */
        void show(String mapId, boolean drawn) throws Exception {
            long now = SystemClock.elapsedRealtime();
            if (!drawn && (!any || now - shownAt < STILL_MS)) return;
            List<Object[]> seen = seen(mapId);
            double[] places = new double[seen.size() * 4];
            for (int i = 0; i < seen.size(); i++) {
                double[] at = (double[]) seen.get(i)[1], lying = (double[]) seen.get(i)[2];
                System.arraycopy(new double[] {at[0], at[1], lying[2], lying[3]}, 0, places, 4 * i, 4);
            }
            if (!drawn && same(places, last)) return;
            Current waze = new Current();
            try {
                if (!EGL14.eglMakeCurrent(display, window, window, context)) throw egl("current");
                frames.updateTexImage();
                frames.getTransformMatrix(transform);
                int[] size = new int[2];
                EGL14.eglQuerySurface(display, window, EGL14.EGL_WIDTH, size, 0);
                EGL14.eglQuerySurface(display, window, EGL14.EGL_HEIGHT, size, 1);
                GLES30.glViewport(0, 0, size[0], size[1]);
                GLES30.glDisable(GLES30.GL_BLEND);
                GLES30.glUseProgram(frameProgram);
                GLES30.glUniformMatrix4fv(matrix, 1, false, transform, 0);
                GLES30.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, frameTexture);
                quad(new double[] {width / 2.0, height / 2.0}, width, 0, 0, height);
                GLES30.glEnable(GLES30.GL_BLEND);
                GLES30.glUseProgram(pictureProgram);
                for (Object[] s : seen) draw((Object[]) s[0], (double[]) s[1], (double[]) s[2]);
                EGL14.eglSwapBuffers(display, window); // a screen that just went away is no error
                any = true;
            } finally {
                waze.back();
            }
            last = places;
            shownAt = now;
        }

        private static boolean same(double[] a, double[] b) {
            if (a.length != b.length) return false;
            for (int i = 0; i < a.length; i++) {
                if (Math.abs(a[i] - b[i]) > 0.3) return false;
            }
            return true;
        }

        /** The drivers on this screen, {driver, pixel, lying}, the furthest first. */
        private List<Object[]> seen(String mapId) throws Exception {
            List<Object[]> seen = new ArrayList<>();
            RadarApi.Drivers source = drivers;
            Object change = CHANGES.get(mapId);
            if (source == null || change == null) return seen;
            if (change != viewChange) {
                double[] c = MapIcons.screenCorners(change);
                view = c == null ? null : View.of(c, width, height);
                viewChange = change;
            }
            if (view == null) return seen;
            float margin = 2 * ARROW_DP * density;
            for (Object[] d : source.at(SystemClock.elapsedRealtime())) {
                double[] at = view.point((Double) d[0], (Double) d[1]);
                if (at == null || at[0] < -margin || at[1] < -margin || at[0] > width + margin || at[1] > height + margin) continue;
                double[] lying = view.lying((Double) d[0], (Double) d[1], (Double) d[2], ARROW_DP * density);
                if (lying != null) seen.add(new Object[] {d, at, lying});
            }
            Collections.sort(seen, new Comparator<Object[]>() {
                @Override
                public int compare(Object[] a, Object[] b) {
                    return Double.compare(((double[]) a[1])[1], ((double[]) b[1])[1]);
                }
            });
            return seen;
        }

        private void draw(Object[] driver, double[] at, double[] lying) {
            int color = (Integer) driver[3];
            float size = ARROW_DP * density;
            double thick = size * THICK * lying[4];
            int layers = (int) Math.ceil(thick / 1.5);
            int[] side = load("side", 0, null), top = load("arrow", color, null), name = load("name", color, (String) driver[4]);
            for (int i = 0; i < layers; i++) {
                picture(side[0], new double[] {at[0], at[1] - thick * i / layers}, lying[0], lying[1], -lying[2], -lying[3]);
            }
            picture(top[0], new double[] {at[0], at[1] - thick}, lying[0], lying[1], -lying[2], -lying[3]);
            double reach = (Math.abs(lying[1]) + Math.abs(lying[3])) / 2; // the picture's highest corner
            picture(name[0], new double[] {Math.round(at[0]), Math.round(at[1] - thick - reach - 3 * density - name[2] / 2.0)},
                    name[1], 0, 0, name[2]);
        }

        /** A picture centered on {@code at}: the way of its width, then of its height (downwards), in pixels. */
        private void picture(int texture, double[] at, double wx, double wy, double hx, double hy) {
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texture);
            quad(at, wx, wy, hx, hy);
        }

        private void quad(double[] at, double wx, double wy, double hx, double hy) {
            corners.clear();
            for (int i = 0; i < 4; i++) {
                double u = i & 1, v = i >> 1;
                double x = at[0] + (u - 0.5) * wx + (v - 0.5) * hx, y = at[1] + (u - 0.5) * wy + (v - 0.5) * hy;
                corners.put((float) (2 * x / width - 1)).put((float) (1 - 2 * y / height)).put((float) u).put((float) v);
            }
            corners.flip();
            GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, 64, corners, GLES30.GL_STREAM_DRAW);
            GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, 4);
        }

        private void prepare() {
            String vertex = "#version 300 es\nlayout(location=0) in vec4 a;\nuniform mat4 m;\nout vec2 t;\n"
                    + "void main() { gl_Position = vec4(a.xy, 0.0, 1.0); t = ";
            // a frame's matrix counts from the bottom, a picture's rows from the top
            frameProgram = program(vertex + "(m * vec4(a.z, 1.0 - a.w, 0.0, 1.0)).xy; }", "#version 300 es\n"
                    + "#extension GL_OES_EGL_image_external_essl3 : require\nprecision mediump float;\n"
                    + "uniform samplerExternalOES s;\nin vec2 t;\nout vec4 c;\nvoid main() { c = vec4(texture(s, t).rgb, 1.0); }");
            pictureProgram = program(vertex + "a.zw; }", "#version 300 es\nprecision mediump float;\nuniform sampler2D s;\n"
                    + "in vec2 t;\nout vec4 c;\nvoid main() { c = texture(s, t); }");
            matrix = GLES30.glGetUniformLocation(frameProgram, "m");
            int[] id = new int[2];
            GLES30.glGenTextures(1, id, 0);
            GLES30.glGenBuffers(1, id, 1);
            frameTexture = id[0];
            GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, id[1]);
            GLES30.glEnableVertexAttribArray(0);
            GLES30.glVertexAttribPointer(0, 4, GLES30.GL_FLOAT, false, 16, 0);
            GLES30.glBlendFunc(GLES30.GL_ONE, GLES30.GL_ONE_MINUS_SRC_ALPHA);
        }

        private static int program(String vertex, String fragment) {
            int program = GLES30.glCreateProgram();
            shader(program, GLES30.GL_VERTEX_SHADER, vertex);
            shader(program, GLES30.GL_FRAGMENT_SHADER, fragment);
            GLES30.glLinkProgram(program);
            int[] status = new int[1];
            GLES30.glGetProgramiv(program, GLES30.GL_LINK_STATUS, status, 0);
            if (status[0] == 0) throw new IllegalStateException(GLES30.glGetProgramInfoLog(program));
            return program;
        }

        private static void shader(int program, int type, String source) {
            int shader = GLES30.glCreateShader(type);
            GLES30.glShaderSource(shader, source);
            GLES30.glCompileShader(shader);
            GLES30.glAttachShader(program, shader);
            GLES30.glDeleteShader(shader);
        }

        private int[] load(String kind, int color, String text) {
            String key = kind + color + text + density;
            int[] known = pictures.get(key);
            if (known != null) return known;
            Bitmap b = text != null ? name(text, color) : arrow(kind.equals("side") ? null : color);
            int[] id = new int[1];
            GLES30.glGenTextures(1, id, 0);
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, id[0]);
            GLUtils.texImage2D(GLES30.GL_TEXTURE_2D, 0, b, 0);
            smooth();
            int[] made = {id[0], b.getWidth(), b.getHeight()};
            b.recycle();
            if (pictures.size() > 60) { // names come and go
                for (int[] old : pictures.values()) GLES30.glDeleteTextures(1, old, 0);
                pictures.clear();
            }
            pictures.put(key, made);
            return made;
        }

        private static void smooth() {
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR_MIPMAP_LINEAR);
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR);
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_CLAMP_TO_EDGE);
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_CLAMP_TO_EDGE);
            GLES30.glGenerateMipmap(GLES30.GL_TEXTURE_2D); // drawn smaller, and flattened by the view
        }

        /** The shape of Waze's own arrow, front at the top; its side without a color. */
        private static Bitmap arrow(Integer color) {
            Bitmap b = Bitmap.createBitmap(PICTURE, PICTURE, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(b);
            Path path = new Path();
            path.moveTo(0.5f * PICTURE, 0.20f * PICTURE);
            path.lineTo(0.80f * PICTURE, 0.80f * PICTURE);
            path.lineTo(0.5f * PICTURE, 0.72f * PICTURE);
            path.lineTo(0.20f * PICTURE, 0.80f * PICTURE);
            path.close();
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setStyle(Paint.Style.FILL_AND_STROKE);
            p.setStrokeJoin(Paint.Join.ROUND);
            int[] colors = color == null ? new int[] {0xFFB5C6CC} : new int[] {Color.WHITE,
                    Color.rgb(Color.red(color) * 3 / 4, Color.green(color) * 3 / 4, Color.blue(color) * 3 / 4), color};
            float[] widths = {0.34f, 0.26f, 0.14f};
            for (int i = 0; i < colors.length; i++) {
                p.setColor(colors[i]);
                p.setStrokeWidth(widths[i] * PICTURE);
                c.drawPath(path, p);
            }
            return b;
        }

        /** The name in white on a rounded box of the driver's color. */
        private Bitmap name(String text, int color) {
            float dp = density;
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setTextSize(12 * dp);
            int h = Math.round(22 * dp), w = Math.max(h, Math.round(p.measureText(text) + 14 * dp));
            Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(b);
            p.setColor(Color.WHITE);
            c.drawRoundRect(0, 0, w, h, h / 2f, h / 2f, p);
            p.setColor(color);
            c.drawRoundRect(1.5f * dp, 1.5f * dp, w - 1.5f * dp, h - 1.5f * dp, h / 2f, h / 2f, p);
            p.setColor(Color.WHITE);
            p.setTextAlign(Paint.Align.CENTER);
            Paint.FontMetrics fm = p.getFontMetrics();
            c.drawText(text, w / 2f, h / 2f - (fm.ascent + fm.descent) / 2, p);
            return b;
        }
    }

    /** What the thread draws on, to put back. */
    private static final class Current {
        private final EGLDisplay display = EGL14.eglGetCurrentDisplay();
        private final EGLSurface draw = EGL14.eglGetCurrentSurface(EGL14.EGL_DRAW), read = EGL14.eglGetCurrentSurface(EGL14.EGL_READ);
        private final EGLContext context = EGL14.eglGetCurrentContext();

        void back() {
            if (display == EGL14.EGL_NO_DISPLAY) return;
            EGL14.eglMakeCurrent(display, draw, read, context);
        }
    }
}
