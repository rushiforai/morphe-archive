package app.glassworks.extension.tidal.artist;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.util.Log;

import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.SnapshotIntStateKt;

import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import app.glassworks.extension.tidal.pill.ArtworkTint;

/**
 * Colors the artist page from the artist's photo, through TIDAL's own profile theme.
 * <p>
 * TIDAL lets artists pick a page color (ProfilePageColors: background and foreground). When an
 * artist has not picked one, the page is black. With the Glassworks header, such pages get a dark
 * color taken from the artist photo as their background instead; TIDAL's theme then derives every
 * surface from it and fades the photo into it, exactly as for an artist's own color. Artists who
 * picked a color keep it.
 * <p>
 * The photo is downloaded once per URL on a background thread (small, decoded down to about
 * 64px). When its color is ready, a Compose state changes, so the theme recomposes.
 */
final class ArtistColors {

    private static final String TAG = "Glassworks";
    /** Brightness of the page color, so TIDAL's white text stays readable. */
    private static final float PAGE_VALUE = 0.24f;
    private static final int CONNECT_TIMEOUT_MS = 8000;

    private static final Map<String, Integer> COLORS = new ConcurrentHashMap<>();
    private static final Map<String, Boolean> LOADING = new ConcurrentHashMap<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static Handler worker;
    private static MutableIntState version;

    /** Photo URL by colors object (TIDAL's ProfilePageColors, compared by identity), newest last. */
    private static final Map<IdentityKey, String> COVERS = new java.util.LinkedHashMap<IdentityKey, String>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<IdentityKey, String> eldest) {
            return size() > 32;
        }
    };
    private static volatile String lastCover;

    private static Constructor<?> colorsConstructor;
    private static Field[] colorsFields;

    private ArtistColors() {
    }

    private static synchronized MutableIntState version() {
        if (version == null) {
            version = SnapshotIntStateKt.mutableIntStateOf(0);
        }
        return version;
    }

    /** The background of the artist page last themed (ARGB), or null if it has none. */
    private static volatile Integer pageBackground;

    /**
     * The background color of the artist page, for its glass. Reading this in a draw subscribes
     * the drawing to color updates, so the glass is redrawn when the photo's color is ready.
     */
    static Integer pageBackground() {
        version().getIntValue();
        return pageBackground;
    }

    /** Remembers the background of the page colors the page is themed with. */
    private static Object themed(Object colors) {
        try {
            Field[] fields = colors != null ? fields(colors.getClass()) : null;
            Object background = fields != null ? fields[0].get(colors) : null;
            pageBackground = background instanceof Integer ? (Integer) background : null;
        } catch (ReflectiveOperationException | RuntimeException e) {
            pageBackground = null;
        }
        return colors;
    }

    /** Called when the header composes, with its photo URL and its colors object. */
    static void onHeader(String cover, Object colors) {
        lastCover = cover;
        if (colors != null && cover != null) {
            synchronized (COVERS) {
                COVERS.put(new IdentityKey(colors), cover);
            }
        }
        if (cover != null && !cover.isEmpty() && !COLORS.containsKey(cover) && LOADING.putIfAbsent(cover, true) == null) {
            worker().post(() -> load(cover));
        }
    }

    /**
     * The page colors to theme the page with: TIDAL's own when the artist picked some, otherwise
     * a background from the photo once it is known. Reading this subscribes the caller to color
     * updates, so the theme recomposes when the photo's color is ready.
     */
    static Object pageColors(Object colors) {
        if (colors == null) {
            pageBackground = null;
            return null;
        }
        version().getIntValue();
        try {
            Field[] fields = fields(colors.getClass());
            if (fields == null || fields[0].get(colors) != null || fields[1].get(colors) != null) {
                return themed(colors);
            }
            String cover;
            synchronized (COVERS) {
                cover = COVERS.get(new IdentityKey(colors));
            }
            if (cover == null) {
                cover = lastCover;
            }
            Integer color = cover != null ? COLORS.get(cover) : null;
            if (color == null) {
                return themed(colors);
            }
            return themed(colorsConstructor.newInstance(0xFF000000 | color, null));
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.e(TAG, "Failed to color the artist page", e);
            return themed(colors);
        }
    }

    /** The background and foreground Integer fields of ProfilePageColors, in that order. */
    private static synchronized Field[] fields(Class<?> type) throws NoSuchMethodException {
        if (colorsFields == null || colorsFields[0].getDeclaringClass() != type) {
            Field[] found = new Field[2];
            int count = 0;
            for (Field field : type.getDeclaredFields()) {
                if (field.getType() == Integer.class && count < 2) {
                    field.setAccessible(true);
                    found[count++] = field;
                }
            }
            if (count < 2) {
                return null;
            }
            colorsConstructor = type.getDeclaredConstructor(Integer.class, Integer.class);
            colorsConstructor.setAccessible(true);
            colorsFields = found;
        }
        return colorsFields;
    }

    private static void load(String cover) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(imageUrl(cover)).openConnection();
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(CONNECT_TIMEOUT_MS);
            Bitmap bitmap;
            try (InputStream input = connection.getInputStream()) {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = 8;
                bitmap = BitmapFactory.decodeStream(input, null, options);
            }
            if (bitmap == null) {
                return;
            }
            int rgb = ArtworkTint.pickColor(bitmap);
            float[] hsv = new float[3];
            Color.colorToHSV(rgb, hsv);
            hsv[2] = Math.min(hsv[2], PAGE_VALUE);
            COLORS.put(cover, Color.HSVToColor(hsv) & 0xFFFFFF);
            MAIN.post(() -> {
                MutableIntState state = version();
                state.setIntValue(state.getIntValue() + 1);
            });
        } catch (Exception e) {
            Log.w(TAG, "Could not load the artist photo for its color: " + e);
        } finally {
            LOADING.remove(cover);
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * The URL of a small version of the photo. TIDAL gives the photo as an image id (a UUID), served
     * at resources.tidal.com with its dashes as path separators; full URLs are used as they are.
     */
    static String imageUrl(String cover) {
        if (cover.startsWith("http")) {
            return cover;
        }
        return "https://resources.tidal.com/images/" + cover.replace('-', '/') + "/320x320.jpg";
    }

    private static synchronized Handler worker() {
        if (worker == null) {
            HandlerThread thread = new HandlerThread("GlassworksArtistColors");
            thread.start();
            worker = new Handler(thread.getLooper());
        }
        return worker;
    }

    /**
     * Whether the page of the last header has a color from its photo. Reading this subscribes the
     * caller to color updates, so the header recomposes when the color is ready.
     */
    static boolean hasColorForLastHeader() {
        version().getIntValue();
        String cover = lastCover;
        return cover != null && COLORS.containsKey(cover);
    }

    /** The photo color of the last header's page (RGB), or null if it is not known yet. */
    static Integer colorForLastHeader() {
        String cover = lastCover;
        return cover != null ? COLORS.get(cover) : null;
    }

    /** Compares by identity: unthemed artists' colors objects are all equal. */
    private static final class IdentityKey {
        private final WeakReference<Object> ref;
        private final int hash;

        IdentityKey(Object value) {
            ref = new WeakReference<>(value);
            hash = System.identityHashCode(value);
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof IdentityKey && ((IdentityKey) other).ref.get() == ref.get() && ref.get() != null;
        }

        @Override
        public int hashCode() {
            return hash;
        }
    }
}
