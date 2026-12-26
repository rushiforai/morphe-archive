package app.noam.extension.bump;

import android.animation.ObjectAnimator;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.net.Uri;
import android.os.FileUtils;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Bump's map without Google. Google only sends its map to an app signed by amo, so without root it stays empty.
 * Bump also has Mapbox's map engine inside, for the globe of its recap, and that one draws any map it's given: here
 * it's OpenStreetMap's, from OpenFreeMap, in Bump's own colors, with Esri's photos for the satellite look.
 */
public final class FreeMap {
    static final String CREDIT = "OpenFreeMap © OpenMapTiles, data from OpenStreetMap";
    static final String PHOTOS = "Esri, Maxar, Earthstar Geographics";
    private static final String LOOK_KEY = "map_look";
    /** The SHA-256 of amo's certificate. */
    private static final String AMO = "b86168fdbd92fcaa9e23a63b154754dec9dc7d817e9e913d0093e0966883e383";
    /** The longest a map stays covered, like when the internet is slow. */
    private static final int COVER_MS = 3000;
    /** How long a map names its sources. */
    private static final int CREDIT_MS = 7000;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    /** Bump's styles filled in for this phone, by look and language. */
    private static final Map<String, String> STYLES = new HashMap<>();
    /** The engines that draw the free map. The recap has one of its own. */
    private static final Set<Object> ENGINES = Collections.newSetFromMap(new WeakHashMap<>());
    /** Whether a map's style is the free one, by what loads that style. */
    private static final Map<Object, Boolean> LOADERS = new WeakHashMap<>();
    private static final Set<Layer> LAYERS = Collections.newSetFromMap(new WeakHashMap<>());
    private static Boolean needed;
    /** Whether the map being put together now is a free one. */
    private static boolean drawing;
    /** The look of the last map, kept for the next start. */
    private static String look = Utils.getString(LOOK_KEY, "light");

    private FreeMap() {
    }

    /** With root the app keeps amo's signature, and Google's map with it. */
    public static boolean needed() {
        Context context = Utils.context();
        if (needed == null && context != null) {
            needed = !context.getPackageManager().hasSigningCertificate(context.getPackageName(),
                    new Signature(AMO).toByteArray(), PackageManager.CERT_INPUT_SHA256);
        }
        return needed != null && needed;
    }

    /** Bump asked for its Google engine and gets this one. */
    public static void engine(Object engine) {
        ENGINES.add(engine);
    }

    /** An engine starts on a map. */
    public static void drawing(Object engine) {
        drawing = ENGINES.contains(engine);
    }

    /** The style of a map in one of Bump's looks: Dark, Light or Satellite. */
    public static String style(Object loader, Object wanted, String bumps) {
        if (!LOADERS.computeIfAbsent(loader, key -> drawing)) return bumps;
        String name = wanted.toString().toLowerCase(Locale.ROOT);
        // The language tag, because getLanguage() can still say "iw" for Hebrew.
        String language = Locale.getDefault().toLanguageTag().split("-")[0];
        if (!look.equals(name)) {
            look = name;
            Utils.setString(LOOK_KEY, name);
            MAIN.post(() -> LAYERS.forEach(Layer::credit));
        }
        return STYLES.computeIfAbsent(name + language, key -> fill(name, language));
    }

    /** The style file, with the look's values in place of their names ("@road") and the names in the phone's language. */
    private static String fill(String look, String language) {
        try (InputStream file = Utils.context().getAssets().open("noam/map.json")) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            FileUtils.copy(file, bytes);
            String style = bytes.toString("UTF-8");
            JSONObject looks = new JSONObject(style).getJSONObject("metadata");
            JSONObject values = looks.getJSONObject(looks.has(look) ? look : "light");
            for (Iterator<String> names = values.keys(); names.hasNext();) {
                String name = names.next();
                Object value = values.get(name);
                style = style.replace("\"@" + name + "\"", value instanceof String ? JSONObject.quote((String) value) : value.toString());
            }
            return style.replace("@lang", language);
        } catch (Exception error) {
            throw new IllegalStateException(error);
        }
    }

    /** A map was made: puts a layer over it, and hears a held spot for "Fake my location". */
    public static void made(FrameLayout map) {
        if (!drawing) return;
        Layer layer = new Layer(map);
        LAYERS.add(layer);

        if (!Features.fakeLocation()) return;
        GestureDetector hold = new GestureDetector(map.getContext(), new GestureDetector.SimpleOnGestureListener() {
            @Override
            public void onLongPress(MotionEvent event) {
                held(map, event.getX(), event.getY());
            }
        });
        map.setOnTouchListener((view, event) -> {
            hold.onTouchEvent(event);
            return false;
        });
    }

    /**
     * Covers a map with the color of its land until it's drawn, because the engine starts out black. Then it lets the
     * map through and names its sources in the corner for a while.
     */
    private static final class Layer extends TextView {
        private boolean drawn;

        Layer(FrameLayout map) {
            super(map.getContext());
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
            setTypeface(Ui.regular(map.getContext()));
            setBackgroundColor(look.equals("light") ? 0xFFF5F3F3 : look.equals("dark") ? 0xFF1C2A40 : 0xFF0C1420);
            map.addView(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            postDelayed(this::show, COVER_MS);
            try {
                Class<?> loaded = Class.forName("com.mapbox.maps.MapLoadedCallback");
                Object listener = Proxy.newProxyInstance(loaded.getClassLoader(), new Class<?>[] {loaded}, (proxy, method, arguments) ->
                        method.getDeclaringClass() == Object.class ? method.invoke(this, arguments) : post(this::show));
                Object engine = engineOf(map);
                engine.getClass().getMethod("subscribeMapLoaded", loaded).invoke(engine, listener);
            } catch (ReflectiveOperationException ignored) {
                // Then it shows when the time is up.
            }
        }

        private void show() {
            if (drawn) return;
            drawn = true;
            int[] place = new int[2];
            getLocationInWindow(place);
            WindowInsets insets = getRootWindowInsets();
            int bar = insets == null ? 0 : insets.getInsets(WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout()).top;
            int edge = Ui.dp(getContext(), 12);
            setPadding(edge, Math.max(Ui.dp(getContext(), 4), bar - place[1]), edge, 0);
            ObjectAnimator.ofInt(getBackground(), "alpha", 0).setDuration(400).start();
            credit();
        }

        /** Names the sources of the look the map has. */
        void credit() {
            if (!drawn) return;
            boolean photos = look.equals("satellite"), light = look.equals("light");
            setText(photos ? PHOTOS + "\n" + CREDIT : CREDIT);
            setTextColor(light ? 0xFF1F2A37 : 0xFFFFFFFF);
            setShadowLayer(Ui.dp(getContext(), 2), 0, 0, light ? 0xFFFFFFFF : 0xFF10192A);
            animate().cancel();
            setAlpha(1);
            animate().alpha(0).setStartDelay(CREDIT_MS).setDuration(600);
        }
    }

    static void showLicense(Context context) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.openstreetmap.org/copyright"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (ActivityNotFoundException ignored) {
            // No browser on this phone.
        }
    }

    private static void held(FrameLayout map, double x, double y) {
        try {
            Object engine = engineOf(map);
            Class<?> pixel = Class.forName("com.mapbox.maps.ScreenCoordinate");
            Object spot = engine.getClass().getMethod("coordinateForPixel", pixel)
                    .invoke(engine, pixel.getConstructor(double.class, double.class).newInstance(x, y));
            MapPick.longPress((double) spot.getClass().getMethod("latitude").invoke(spot),
                    (double) spot.getClass().getMethod("longitude").invoke(spot));
        } catch (ReflectiveOperationException ignored) {
            // A map without the question is better than a crash.
        }
    }

    private static Object engineOf(FrameLayout map) throws ReflectiveOperationException {
        return map.getClass().getMethod("getMapboxMap").invoke(map);
    }
}
