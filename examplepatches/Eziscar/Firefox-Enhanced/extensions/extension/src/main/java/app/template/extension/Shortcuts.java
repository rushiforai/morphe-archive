package app.template.extension;

import android.app.Application;
import android.content.Context;
import android.graphics.*;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;

/**
 * Draws shortcut icons inside Firefox's own circle. A copy of each icon is saved and shown at
 * once on the next start. A plain black or white logo changes color with light and dark mode.
 */
public final class Shortcuts {
    private Shortcuts() {}

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final HashMap<String, Icon> MEMORY = new HashMap<>();
    private static final HashSet<String> REFRESHED = new HashSet<>();
    private static final long WEEK = 7L * 24 * 60 * 60 * 1000;
    private static final int LARGEST = 192;

    /** What one place in the grid keeps between redraws. */
    private static final class Slot {
        String url;
        float size;
        IconView view;
    }

    /** The composer's "remembered value" methods. The patch replaces the empty texts. */
    private static String composerRead() {
        return "";
    }

    private static String composerWrite() {
        return "";
    }

    private static boolean wants(String key) {
        try {
            Application app = (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            return app.getSharedPreferences("firefox_mods", 0).getBoolean(key, true);
        } catch (Exception e) {
            return true;
        }
    }

    private static int number(Context context, String key, int usual) {
        return context.getSharedPreferences("firefox_mods", 0).getInt(key, usual);
    }

    /** The name under a shortcut; empty when labels are off. */
    public static String label(String title) {
        if (!wants("shortcut_labels")) return "";
        // "Add shortcut" doesn't fit under its button.
        return title.startsWith("Add short") ? "Add" : title;
    }

    /** The circle's color as Compose packs it; zero is fully clear. */
    public static long card(long color) {
        return wants("shortcut_back") ? color : 0L;
    }

    /** Firefox clips each icon to this box (36dp), so it has to be the chosen size itself. */
    public static float favicon(float usual) {
        try {
            return number(Reflect.app(), "shortcut_size", Math.round(usual));
        } catch (Exception e) {
            return usual;
        }
    }

    /** The circle around the icon (60dp) grows when a large icon needs the room. */
    public static float frame(float usual) {
        try {
            int chosen = number(Reflect.app(), "shortcut_size", 36);
            return Math.max(usual, chosen + (wants("shortcut_back") ? 16 : 0));
        } catch (Exception e) {
            return usual;
        }
    }

    /** The shadow under a shortcut; without a circle there is nothing to cast one. */
    public static float elevation(float usual) {
        return wants("shortcut_back") ? usual : 0f;
    }

    /** Takes the place of Firefox's own icon drawing. */
    public static void icon(String url, float size, Object composer) {
        Slot slot = slot(composer);
        slot.url = url;
        slot.size = size;
        if (slot.view != null) slot.view.show(url, size);
        Compose.view(composer, context -> {
            slot.view = new IconView(context);
            slot.view.show(slot.url, slot.size);
            return slot.view;
        });
    }

    /** Compose's "remember", so that a place reused for another site gets the new icon. */
    private static Slot slot(Object composer) {
        try {
            Method read = composer.getClass().getMethod(composerRead());
            read.setAccessible(true);
            Object kept = read.invoke(composer);
            if (kept instanceof Slot) return (Slot) kept;
            Slot slot = new Slot();
            Method write = composer.getClass().getMethod(composerWrite(), Object.class);
            write.setAccessible(true);
            write.invoke(composer, slot);
            return slot;
        } catch (Exception e) {
            android.util.Log.w("FirefoxMods", "Could not keep a shortcut icon", e);
            return new Slot();
        }
    }

    private static final class Icon {
        Bitmap bitmap;
        /** A plain one-color logo that is very light or very dark. */
        boolean pale, deep;
    }

    private static final class IconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private String url = "";
        private float size;
        private Icon icon;

        IconView(Context context) {
            super(context);
        }

        void show(String address, float dp) {
            if (size != dp) {
                size = dp;
                requestLayout();
            }
            if (address == null || address.equals(url)) return;
            url = address;
            icon = saved(getContext(), address);
            invalidate();
            File file = file(getContext(), address);
            boolean old = System.currentTimeMillis() - file.lastModified() > WEEK;
            if (icon == null || (old && REFRESHED.add(address))) load(this, address);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            // The size and corners may have changed in settings meanwhile.
            requestLayout();
            invalidate();
        }

        /** Coming back from settings: the size or corners may be different now. */
        @Override
        public void onWindowFocusChanged(boolean focused) {
            super.onWindowFocusChanged(focused);
            if (!focused) return;
            requestLayout();
            invalidate();
        }

        @Override
        protected void onMeasure(int width, int height) {
            int px = Math.round(number(getContext(), "shortcut_size", Math.round(size))
                    * getResources().getDisplayMetrics().density);
            setMeasuredDimension(resolveSize(px, width), resolveSize(px, height));
        }

        @Override
        protected void onConfigurationChanged(android.content.res.Configuration config) {
            super.onConfigurationChanged(config);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (icon == null) return;
            Bitmap bitmap = icon.bitmap;
            float side = number(getContext(), "shortcut_size", Math.round(size))
                    * getResources().getDisplayMetrics().density;
            float scale = side / Math.max(bitmap.getWidth(), bitmap.getHeight());
            Matrix place = new Matrix();
            place.setScale(scale, scale);
            place.postTranslate((getWidth() - bitmap.getWidth() * scale) / 2,
                    (getHeight() - bitmap.getHeight() * scale) / 2);
            boolean night = Reflect.night(getContext());
            boolean tint = night ? icon.deep : icon.pale;
            paint.setColorFilter(tint ? new PorterDuffColorFilter(
                    night ? 0xFFE6E1E5 : 0xFF1D1B20, PorterDuff.Mode.SRC_IN) : null);
            // Drawn through a shader, so the rounded corners stay smooth.
            BitmapShader shader = new BitmapShader(bitmap, Shader.TileMode.CLAMP,
                    Shader.TileMode.CLAMP);
            shader.setLocalMatrix(place);
            paint.setShader(shader);
            RectF at = new RectF(0, 0, bitmap.getWidth(), bitmap.getHeight());
            place.mapRect(at);
            float round = number(getContext(), "shortcut_round", 24) / 100f
                    * Math.min(at.width(), at.height());
            canvas.drawRoundRect(at, round, round, paint);
        }
    }

    private static File file(Context context, String url) {
        return new File(new File(context.getFilesDir(), "fxmods_icons"),
                Integer.toHexString(url.hashCode()) + "_" + url.length() + ".png");
    }

    /** The saved copy. Read right away: the files are tiny, and waiting would show a gap. */
    private static Icon saved(Context context, String url) {
        Icon icon = MEMORY.get(url);
        if (icon != null) return icon;
        File file = file(context, url);
        if (!file.exists()) return null;
        Bitmap bitmap = BitmapFactory.decodeFile(file.getPath());
        if (bitmap == null) return null;
        icon = prepare(bitmap);
        MEMORY.put(url, icon);
        return icon;
    }

    /**
     * Asks Firefox's own icon loader. Its class names change every build, so members are found
     * by their types: one method starts a full load, another reads what is already in memory.
     */
    private static void load(IconView view, String url) {
        try {
            Application app = Reflect.app();
            Object loader = app.getClass().getMethod("provideFaviconLoader").invoke(app);
            Method fromMemory = null, start = null, sizes = null;
            for (Method method : loader.getClass().getDeclaredMethods()) {
                if (method.getParameterTypes().length != 2) continue;
                if (bitmapField(method.getReturnType()) != null) fromMemory = method;
            }
            Class<?> request = fromMemory.getParameterTypes()[0];
            Class<?> dimensions = fromMemory.getParameterTypes()[1];
            for (Method method : loader.getClass().getDeclaredMethods()) {
                Class<?>[] types = method.getParameterTypes();
                if (types.length == 1 && types[0] == request
                        && method.getReturnType() == dimensions) sizes = method;
                if (types.length == 2 && types[0] == request && types[1] == dimensions
                        && method.getReturnType() != fromMemory.getReturnType()) start = method;
            }
            Object asked = null;
            for (Constructor<?> create : request.getDeclaredConstructors()) {
                Class<?>[] types = create.getParameterTypes();
                if (types.length == 6 && types[0] == String.class && types[5] == int.class) {
                    create.setAccessible(true);
                    // The last number leaves size, resources, color and privacy at their defaults.
                    asked = create.newInstance(url, null, null, null, false, 30);
                }
            }
            fromMemory.setAccessible(true);
            sizes.setAccessible(true);
            start.setAccessible(true);
            Object wanted = sizes.invoke(loader, asked);
            start.invoke(loader, asked, wanted);
            await(view, url, loader, fromMemory, asked, wanted, 0);
        } catch (Exception e) {
            android.util.Log.w("FirefoxMods", "Could not load a shortcut icon", e);
            fallback(view, url);
        }
    }

    private static void await(IconView view, String url, Object loader, Method fromMemory,
            Object request, Object size, int tries) {
        MAIN.postDelayed(() -> {
            try {
                Object result = fromMemory.invoke(loader, request, size);
                Bitmap bitmap = result == null ? null
                        : (Bitmap) bitmapField(result.getClass()).get(result);
                if (bitmap != null) {
                    arrived(view, url, bitmap);
                } else if (tries < 60) {
                    await(view, url, loader, fromMemory, request, size, tries + 1);
                } else {
                    fallback(view, url);
                }
            } catch (Exception e) {
                android.util.Log.w("FirefoxMods", "Could not read a shortcut icon", e);
                fallback(view, url);
            }
        }, tries < 10 ? 50 : 250);
    }

    private static Field bitmapField(Class<?> type) {
        for (Field field : type.getDeclaredFields()) {
            if (field.getType() == Bitmap.class) {
                field.setAccessible(true);
                return field;
            }
        }
        return null;
    }

    private static void arrived(IconView view, String url, Bitmap original) {
        Bitmap copy = shrink(original);
        File file = file(view.getContext(), url);
        Bitmap before = file.exists() ? BitmapFactory.decodeFile(file.getPath()) : null;
        boolean same = before != null && before.sameAs(copy);
        new Thread(() -> {
            if (same) {
                file.setLastModified(System.currentTimeMillis());
                return;
            }
            file.getParentFile().mkdirs();
            try (OutputStream out = new FileOutputStream(file)) {
                copy.compress(Bitmap.CompressFormat.PNG, 100, out);
            } catch (Exception e) {
                android.util.Log.w("FirefoxMods", "Could not save a shortcut icon", e);
            }
        }).start();
        if (same && view.icon != null) return;
        Icon icon = prepare(copy);
        MEMORY.put(url, icon);
        if (url.equals(view.url)) {
            view.icon = icon;
            view.invalidate();
        }
    }

    /** With no icon to be had, the first letter of the site. Not saved, so it is tried again. */
    private static void fallback(IconView view, String url) {
        if (view.icon != null || !url.equals(view.url)) return;
        String host = android.net.Uri.parse(url).getHost();
        if (host == null) host = url;
        if (host.startsWith("www.")) host = host.substring(4);
        Bitmap bitmap = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Reflect.system(view.getContext(), Reflect.night(view.getContext())
                ? "system_accent1_200" : "system_accent1_600", 0xFF7B61FF));
        paint.setTextSize(80);
        paint.setFakeBoldText(true);
        paint.setTextAlign(Paint.Align.CENTER);
        String letter = host.isEmpty() ? "?" : host.substring(0, 1).toUpperCase();
        canvas.drawText(letter, 48, 76, paint);
        Icon icon = new Icon();
        icon.bitmap = bitmap;
        view.icon = icon;
        view.invalidate();
    }

    /** An ordinary bitmap whose pixels can be read, no larger than needed. */
    private static Bitmap shrink(Bitmap bitmap) {
        Bitmap copy = bitmap.copy(Bitmap.Config.ARGB_8888, false);
        int longest = Math.max(copy.getWidth(), copy.getHeight());
        if (longest <= LARGEST) return copy;
        return Bitmap.createScaledBitmap(copy,
                Math.max(1, copy.getWidth() * LARGEST / longest),
                Math.max(1, copy.getHeight() * LARGEST / longest), true);
    }

    /** Notes whether this is a bare one-color logo that one of the themes would hide. */
    private static Icon prepare(Bitmap source) {
        int w = source.getWidth(), h = source.getHeight();
        int[] pixels = new int[w * h];
        source.getPixels(pixels, 0, w, 0, 0, w, h);
        long light = 0, color = 0;
        int seen = 0;
        for (int p : pixels) {
            if (Color.alpha(p) < 128) continue;
            int r = Color.red(p), g = Color.green(p), b = Color.blue(p);
            light += (r * 299 + g * 587 + b * 114) / 1000;
            color += Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b));
            seen++;
        }
        Icon icon = new Icon();
        icon.bitmap = source;
        // A tile or photo covers most of its square and stays as it is.
        if (seen > 0 && seen < w * h * 0.7f && color / seen < 30) {
            icon.pale = light / seen > 200;
            icon.deep = light / seen < 60;
        }
        return icon;
    }
}
