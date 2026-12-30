package app.southstar21.extension.instagram.liquidglass;

import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The round play and mute buttons Instagram shows in the middle of a paused reel. Each is an icon
 * on a dark circle. A style puts a drawable of its own in the circle's place ({@link #dress}):
 * the buttons, their icons, their taps and the way they fade all stay Instagram's.
 */
final class ReelCenterButtons {
    static final int PLAY = 0, MUTE = 1, COUNT = 2;

    private static final long SEARCH_EVERY_MS = 150;

    private final int boxId, overlayId;
    private final int[] ids;
    /** Each button wearing a drawable of ours. */
    private final WeakHashMap<View, Worn> worn = new WeakHashMap<>();

    /** What each reel's page has its overlay in, so a frame reads a few children and searches nothing. */
    private final WeakHashMap<View, Holder> holders = new WeakHashMap<>();

    private static final class Holder {
        final WeakReference<ViewGroup> view;
        final long searchedAt;

        Holder(ViewGroup view, long searchedAt) {
            this.view = new WeakReference<>(view);
            this.searchedAt = searchedAt;
        }
    }

    /** What a button wears, and what it had. */
    private static final class Worn {
        final Drawable ours;
        /** Its circle, while that was its background. */
        Drawable background;
        /** Its circle, while that is one of the drawables in it: faded out. */
        GradientDrawable circle;

        Worn(Drawable ours) {
            this.ours = ours;
        }
    }

    /** Makes the drawable a button wears. */
    interface Look {
        Drawable make(int which, View button);
    }

    ReelCenterButtons(Resources res, String pkg) {
        boxId = res.getIdentifier("clips_pause_and_mute_component", "id", pkg);
        overlayId = res.getIdentifier("clips_item_overlay_component", "id", pkg);
        ids = new int[]{res.getIdentifier("clips_pause_button", "id", pkg),
                res.getIdentifier("clips_mute_button", "id", pkg)};
    }

    /** What holds the buttons on a reel's page while they show, or null. It comes and goes beside the reel's overlay. */
    private View box(View page) {
        if (boxId == 0) return null;
        Holder h = holders.get(page);
        ViewGroup around = h == null ? null : h.view.get();
        View box = null;
        boolean held = false;
        if (around != null && around.isAttachedToWindow()) {
            for (int i = 0; i < around.getChildCount(); i++) {
                View child = around.getChildAt(i);
                if (child.getId() == boxId) box = child;
                held |= child.getId() == overlayId;
            }
        }
        if (box == null && !held) {
            // A page is searched once; one without an overlay, a few times a second.
            long now = SystemClock.uptimeMillis();
            if (h != null && now - h.searchedAt < SEARCH_EVERY_MS) return null;
            View overlay = overlayId == 0 ? null : page.findViewById(overlayId);
            around = overlay != null && overlay.getParent() instanceof ViewGroup ? (ViewGroup) overlay.getParent() : null;
            holders.put(page, new Holder(around, now));
            box = page.findViewById(boxId);
        }
        return box != null && box.isShown() ? box : null;
    }

    /** Puts the buttons showing on {@code page} into {@code out}, null where there is none, and returns whether there are any. */
    boolean find(View page, View[] out) {
        View box = box(page);
        boolean any = false;
        for (int i = 0; i < COUNT; i++) {
            View v = box == null || ids[i] == 0 ? null : box.findViewById(ids[i]);
            // Some accounts get wide ones with words, which stay as they are.
            boolean round = v != null && v.isShown() && v.getWidth() > 0 && Math.abs(v.getWidth() - v.getHeight()) <= 2;
            out[i] = round ? v : null;
            any |= round;
        }
        return any;
    }

    /**
     * Has {@code button} wear what {@code look} makes, in place of its circle. Cheap once it does,
     * so it can run each frame: Instagram makes a new circle whenever the button changes.
     *
     * @return what it wears, or null while its circle can't be found
     */
    Drawable dress(View button, int which, Look look) {
        Worn w = worn.get(button);
        Drawable background = button.getBackground();
        GradientDrawable circle = background == null || w != null && background == w.ours ? circleIn(button) : null;
        if (w != null && background == w.ours) {
            if (circle != null) fade(w, circle);
            return w.ours;
        }
        boolean own = circleOf(background) != null;
        if (!own && circle == null) return null;
        if (w == null) worn.put(button, w = new Worn(look.make(which, button)));
        w.background = own ? background : null;
        if (circle != null) fade(w, circle);
        int l = button.getPaddingLeft(), t = button.getPaddingTop(), r = button.getPaddingRight(), b = button.getPaddingBottom();
        button.setBackground(w.ours);
        button.setPadding(l, t, r, b);
        // Its shadow reaches past the button.
        if (button.getParent() instanceof ViewGroup) ((ViewGroup) button.getParent()).setClipChildren(false);
        return w.ours;
    }

    private static void fade(Worn w, GradientDrawable circle) {
        if (w.circle != circle && w.circle != null) w.circle.setAlpha(0xFF);
        w.circle = circle;
        if (circle.getAlpha() != 0) circle.setAlpha(0);
    }

    /** Gives every button its circle back, but for those in {@code keep} (which may be null). */
    void undress(List<View> keep) {
        if (worn.isEmpty()) return;
        for (Map.Entry<View, Worn> e : new ArrayList<>(worn.entrySet())) {
            View button = e.getKey();
            if (button == null || keep != null && keep.contains(button)) continue;
            Worn w = e.getValue();
            if (w.circle != null) w.circle.setAlpha(0xFF);
            if (button.getBackground() == w.ours) button.setBackground(w.background);
            worn.remove(button);
        }
    }

    /** Takes ours off a view Instagram has since used for something else. */
    void undressReused() {
        if (worn.isEmpty()) return;
        List<View> still = new ArrayList<>();
        for (View v : worn.keySet()) {
            if (v != null && (v.getId() == ids[PLAY] || v.getId() == ids[MUTE])) still.add(v);
        }
        undress(still);
    }

    private static boolean isCircle(Drawable d) {
        return d instanceof GradientDrawable && ((GradientDrawable) d).getShape() == GradientDrawable.OVAL;
    }

    /** The circle among the drawables Litho drew into {@code button} itself, or null. */
    private static GradientDrawable circleIn(View button) {
        try {
            Method drawables = DRAWABLES.get(button.getClass());
            if (drawables == null) {
                drawables = button.getClass().getMethod("getDrawables");
                DRAWABLES.put(button.getClass(), drawables);
            }
            Object list = drawables.invoke(button);
            if (!(list instanceof List)) return null;
            for (Object d : (List<?>) list) {
                GradientDrawable circle = circleOf(d);
                if (circle != null) return circle;
            }
        } catch (Exception e) {
            // Not drawn by Litho: only its background counts.
        }
        return null;
    }

    /** {@code d} itself if it's a circle, or the circle in it: Litho puts drawables into some of its own. */
    private static GradientDrawable circleOf(Object d) {
        if (!(d instanceof Drawable)) return null;
        if (isCircle((Drawable) d)) return (GradientDrawable) d;
        try {
            for (Field f : inner(d.getClass())) {
                Object in = f.get(d);
                if (in instanceof Drawable && isCircle((Drawable) in)) return (GradientDrawable) in;
            }
        } catch (Exception e) {
            // Not one to look into.
        }
        return null;
    }

    private static final HashMap<Class<?>, Method> DRAWABLES = new HashMap<>();
    private static final HashMap<Class<?>, Field[]> INNER = new HashMap<>();

    /** The fields of one of the app's own drawables that hold another. */
    private static Field[] inner(Class<?> c) {
        Field[] known = INNER.get(c);
        if (known != null) return known;
        ArrayList<Field> out = new ArrayList<>();
        for (Class<?> k = c; k != null && !k.getName().startsWith("android."); k = k.getSuperclass()) {
            for (Field f : k.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || !Drawable.class.isAssignableFrom(f.getType())) continue;
                f.setAccessible(true);
                out.add(f);
            }
        }
        known = out.toArray(new Field[0]);
        INNER.put(c, known);
        return known;
    }
}
