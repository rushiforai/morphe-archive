package app.template.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Video details page, tablet landscape only: taller hero area and a cinematic TMDb backdrop
 * that fades in over the poster. Any failure leaves the page exactly as the app draws it.
 */
public final class DetailsHero {

    private static final String VIDEO_MODEL = "com.shabakaty.cinemana.domain.models.local.VideoModel";
    static final double HERO_FRACTION = 0.60;

    private static final java.util.WeakHashMap<View, Boolean> INITIAL = new java.util.WeakHashMap<>();
    private DetailsHero() {
    }

    private static final boolean DEBUG = true;
    private static final boolean[] SHOWN = new boolean[8];

    private static void dbg(Context ctx, int slot, final String msg) {
        if (!DEBUG || ctx == null || slot < 0 || slot >= SHOWN.length) return;
        synchronized (SHOWN) {
            if (SHOWN[slot]) return;
            SHOWN[slot] = true;
        }
        DebugLog.log(ctx, msg);
    }

    /** Called at the start of the details page binding (p0 = the binding object). */
    public static void onBind(Object binding) {
        try {
            if (binding == null) return;
            final View root = rootOf(binding);
            if (root == null) return;
            dbg(root.getContext(), 0, "DetailsHero: hook reached");
            if (!isTabletLandscape(root.getContext())) {
                root.post(() -> SeasonDownload.bind(root, binding, null));
                return;
            }
            // A posted bind normally runs first. If drawing wins the race, perform the SAME
            // synchronous setup before the first frame, not just cancel an arbitrary frame.
            final Runnable prepare = new Runnable() {
                private boolean done;
                @Override public void run() {
                    if (done) return;
                    done = true;
                    try {
                        if (!isTabletLandscape(root.getContext())) return;
                        View page = byName(root, "video_info_root");
                        if (page == null) return;
                        Object model = findModel(binding);
                        TmdbImages.Media media = TmdbImages.page(page, model);
                        if (!page.isAttachedToWindow() || VisibleWork96.visible(page))
                            TmdbImages.warmPage(page.getContext(),media);
                        String english = stringField(model, "enTitle");
                        boolean arabic = "ar".equals(java.util.Locale.getDefault().getLanguage());
                        String content = stringField(model, arabic ? "arContent" : "enContent");
                        String story = content != null && !content.isEmpty()
                                ? content : stringField(model, arabic ? "enContent" : "arContent");
                        String title = media == null ? TmdbImages.first(english)
                                : TmdbImages.first(english, media.title, media.alt);
                        sizeHero(page.getContext(), byName(page, "video_info_appbar"));
                        DetailsFrame.apply(page);
                        DetailsBars.apply(page);
                        SeasonSelector.capture(page, binding, model);
                        DetailsContent.apply(page, media, title, story, model == null ? null : TmdbImages.field(model, "duration"));
                        ContinueWatching83.details(page);
                        SeasonDownload.bind(page, binding, model);
                        DetailsBackdrop.apply(page, media);
                        if (media != null) EpisodeStills.refresh(page);
                    } catch (Throwable error) {
                        TmdbImages.log(root.getContext(), "page: " + error.getClass().getSimpleName());
                    }
                }
            };
            // Keep only the latest completed native bind for each view. Never suppress
            // a later bind merely because its media identity matches the previous one.
            boolean enqueue = VisibleWork96.replacePending(root, prepare);
            if (INITIAL.put(root, Boolean.TRUE) == null) {
                final android.view.ViewTreeObserver observer = root.getViewTreeObserver();
                observer.addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
                    @Override public boolean onPreDraw() {
                        android.view.ViewTreeObserver live = root.getViewTreeObserver();
                        if (live.isAlive()) live.removeOnPreDrawListener(this);
                        VisibleWork96.runPending(root);
                        return false; // remeasure once; never waits for metadata or artwork
                    }
                });
            }
            if (enqueue) root.post(() -> VisibleWork96.runPending(root));
        } catch (Throwable ignored) {
        }
    }

    static int pageColor(Context ctx) {
        try {
            int id = ctx.getResources().getIdentifier("colorPrimaryDark", "color", ctx.getPackageName());
            if (id != 0) return ctx.getResources().getColor(id);
        } catch (Throwable ignored) {
        }
        return 0xFF0B0F1A;
    }

    private static boolean isTabletLandscape(Context ctx) {
        Configuration c = ctx.getResources().getConfiguration();
        return c.smallestScreenWidthDp >= 600 && c.orientation == Configuration.ORIENTATION_LANDSCAPE;
    }

    private static void sizeHero(Context ctx, View appbar) {
        if (appbar == null) return;
        ViewGroup.LayoutParams lp = appbar.getLayoutParams();
        if (lp == null) return;
        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        int h = (int) (dm.heightPixels * HERO_FRACTION);
        if (lp.height != h) {
            lp.height = h;
            appbar.setLayoutParams(lp);
        }
    }

    private static View byName(View root, String name) {
        Context ctx = root.getContext();
        int id = ctx.getResources().getIdentifier(name, "id", ctx.getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    // ---------- finding the view root and the video in the binding ----------

    private static View rootOf(Object binding) {
        for (Class<?> c = binding.getClass(); c != null; c = c.getSuperclass()) try {
            Field f = c.getDeclaredField("v");
            f.setAccessible(true);
            Object v = f.get(binding);
            if (v instanceof View) return (View)v;
        } catch (Throwable ignored) {}
        try {
            Method m = binding.getClass().getMethod("getRoot");
            m.setAccessible(true);
            Object r = m.invoke(binding);
            if (r instanceof View) return (View) r;
        } catch (Throwable ignored) {
        }
        for (Class<?> c = binding.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                try {
                    if (!View.class.isAssignableFrom(f.getType())) continue;
                    f.setAccessible(true);
                    Object v = f.get(binding);
                    if (v instanceof View) return ((View) v).getRootView();
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static Object findModel(Object binding) {
        for (Class<?> c = binding.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                try {
                    if (f.getType().isPrimitive() || View.class.isAssignableFrom(f.getType())) continue;
                    f.setAccessible(true);
                    Object v = f.get(binding);
                    if (v == null) continue;
                    String n = v.getClass().getName();
                    if (n.equals(VIDEO_MODEL)) return v;
                    if (n.startsWith("com.shabakaty.downloader.")) {
                        Object viaGetter = modelFromGetter(v);
                        if (viaGetter != null) return viaGetter;
                        Object inner = innerModel(v);
                        if (inner != null) return inner;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    /** The details page keeps the video inside its view model: a no-argument getter returns it. */
    private static Object modelFromGetter(Object holder) {
        try {
            for (Method m : holder.getClass().getDeclaredMethods()) {
                if (m.getParameterTypes().length != 0) continue;
                if (!VIDEO_MODEL.equals(m.getReturnType().getName())) continue;
                m.setAccessible(true);
                Object r = m.invoke(holder);
                if (r != null) return r;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Object innerModel(Object holder) {
        for (Class<?> c = holder.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                try {
                    if (f.getType().isPrimitive()) continue;
                    f.setAccessible(true);
                    Object v = f.get(holder);
                    if (v != null && v.getClass().getName().equals(VIDEO_MODEL)) return v;
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static String stringField(Object o, String name) {
        if (o == null) return null;
        try {
            Field f = o.getClass().getDeclaredField(name);
            f.setAccessible(true);
            Object v = f.get(o);
            return v instanceof String ? (String) v : null;
        } catch (Throwable t) {
            return null;
        }
    }

}
