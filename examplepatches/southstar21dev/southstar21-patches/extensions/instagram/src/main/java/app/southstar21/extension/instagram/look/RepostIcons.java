package app.southstar21.extension.instagram.look;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import app.southstar21.extension.instagram.Health;

/**
 * The feed's repost button. Instagram draws it from a keyframes animation (raw repost_* and
 * unrepost_*, one file per mode) whose colors are baked in, so neither the theme nor a tint
 * reaches it. The animation's render tree takes a color filter on its paints, though: the patch
 * calls {@link #loaded} once as the button's drawable is made, and with Icons on this gives the
 * tree the color the other post buttons have.
 */
public final class RepostIcons {
    /** Where it records that it stopped working. */
    private static final Health.Feature FEATURE = Health.feature("Look", "Repost icon");

    private RepostIcons() {
    }

    private static volatile boolean failed;
    private static boolean ready;
    private static boolean on;
    /** repost_light, repost_dark, unrepost_light, unrepost_dark. */
    private static int[] ids;
    private static int glyphAttr;
    /** The drawable's render tree root, and its color filter setter, found once per class. */
    private static Class<?> drawableClass;
    private static Field rootField;
    private static Field[] childFields;
    /** Each node class's color filter setter, or null when it has none. */
    private static final HashMap<Class<?>, Method> SETTERS = new HashMap<>();
    private static final HashMap<Class<?>, Field[]> PAINTS = new HashMap<>();

    private static boolean on() {
        if (!ready) {
            ready = true;
            try {
                on = LookEngine.supported() && LookPatch.SETTINGS.isActive() && LookSettings.icons();
            } catch (Throwable t) {
                stop(t);
            }
        }
        return on && !failed;
    }

    private static void stop(Throwable t) {
        Health.report(FEATURE, t);
        failed = true;
    }

    /**
     * Tints a keyframes drawable loaded from raw resource {@code rawId} in the method that picks the
     * repost button's light or dark file.
     */
    private static void loaded(Context context, int rawId, Object drawable) {
        if (!on() || drawable == null || context == null) return;
        try {
            if (ids == null) resolve(context);
            if (!isRepost(rawId)) return;
            int color = glyphColor(context);
            if (color == 0) return;
            tint(drawable, new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN));
        } catch (Throwable t) {
            stop(t);
        }
    }

    /** The raw id of the file being loaded. */
    private static int loadingId;

    /** Called where the button's file id is picked, before it is loaded. Main thread only. */
    @SuppressWarnings("unused")
    public static void loading(int rawId) {
        loadingId = rawId;
    }

    /** Called right after the file is loaded, with the drawable made from the id given to {@link #loading}. */
    @SuppressWarnings("unused")
    public static void loadedLast(Context context, Object drawable) {
        int rawId = loadingId;
        loadingId = 0;
        loaded(context, rawId, drawable);
    }

    private static synchronized void resolve(Context context) {
        if (ids != null) return;
        String pkg = "com.instagram.android";
        android.content.res.Resources res = context.getResources();
        String[] names = {"repost_light", "repost_dark", "unrepost_light", "unrepost_dark"};
        int[] out = new int[names.length];
        for (int i = 0; i < names.length; i++) out[i] = res.getIdentifier(names[i], "raw", pkg);
        glyphAttr = res.getIdentifier("glyphColorPrimary", "attr", pkg);
        ids = out;
    }

    private static boolean isRepost(int rawId) {
        if (rawId == 0) return false;
        for (int id : ids) if (id == rawId) return true;
        return false;
    }

    /** The color the like, comment and share buttons take in this context's theme; 0 if unknown. */
    private static int glyphColor(Context context) {
        if (glyphAttr == 0) return 0;
        TypedValue value = new TypedValue();
        if (!context.getTheme().resolveAttribute(glyphAttr, value, true)) return 0;
        if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            return value.data;
        }
        return value.resourceId != 0 ? context.getColor(value.resourceId) : 0;
    }

    /**
     * Hands the filter to every node of the drawable's render tree; the shape nodes set it on the
     * paints they draw with. The tree's own setter skips the children of a node that also has a
     * single child of its own (the loop's strokes), so the walk follows both.
     */
    private static void tint(Object drawable, ColorFilter filter) throws Exception {
        Class<?> c = drawable.getClass();
        if (c != drawableClass) find(c);
        Object root = rootField.get(drawable);
        if (root == null) return;
        walk(root, filter, 0);
        ((Drawable) drawable).invalidateSelf();
    }

    private static void walk(Object node, ColorFilter filter, int depth) throws Exception {
        if (node == null || depth > 32) return;
        Method set = setter(node.getClass());
        if (set != null) {
            set.invoke(node, filter);
        } else {
            // Trim path strokes have no setter but keep one paint for good.
            for (Field f : paints(node.getClass())) {
                Paint paint = (Paint) f.get(node);
                if (paint != null) paint.setColorFilter(filter);
            }
        }
        for (Field f : childFields) {
            Object v = f.get(node);
            if (v instanceof Object[]) {
                for (Object child : (Object[]) v) walk(child, filter, depth + 1);
            } else {
                walk(v, filter, depth + 1);
            }
        }
    }

    /** A node's own color filter setter: a method of one of its interfaces taking just a ColorFilter. */
    private static Method setter(Class<?> c) {
        synchronized (SETTERS) {
            if (SETTERS.containsKey(c)) return SETTERS.get(c);
            Method found = null;
            for (Class<?> t = c; t != null && t != Object.class && found == null; t = t.getSuperclass()) {
                for (Class<?> i : t.getInterfaces()) {
                    for (Method m : i.getDeclaredMethods()) {
                        Class<?>[] p = m.getParameterTypes();
                        if (p.length == 1 && p[0] == ColorFilter.class && m.getReturnType() == void.class) {
                            m.setAccessible(true);
                            found = m;
                        }
                    }
                }
            }
            SETTERS.put(c, found);
            return found;
        }
    }

    /** A node class's own Paint fields. */
    private static Field[] paints(Class<?> c) {
        synchronized (PAINTS) {
            Field[] out = PAINTS.get(c);
            if (out != null) return out;
            ArrayList<Field> list = new ArrayList<>();
            for (Field f : c.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && f.getType() == Paint.class) {
                    f.setAccessible(true);
                    list.add(f);
                }
            }
            out = list.toArray(new Field[0]);
            PAINTS.put(c, out);
            return out;
        }
    }

    /**
     * Finds the drawable's render tree root: the field whose type (or a parent of it) has a method
     * taking just a ColorFilter. That parent is the tree's node class; its fields of its own type,
     * or arrays of it, are a node's children.
     */
    private static synchronized void find(Class<?> c) throws NoSuchFieldException {
        for (Field f : c.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
            for (Class<?> t = f.getType(); t != null && t != Object.class; t = t.getSuperclass()) {
                if (t.getName().startsWith("android.") || t.getName().startsWith("java.")) break;
                for (Method m : t.getDeclaredMethods()) {
                    Class<?>[] p = m.getParameterTypes();
                    if (p.length == 1 && p[0] == ColorFilter.class && m.getReturnType() == void.class
                            && !Modifier.isStatic(m.getModifiers())) {
                        ArrayList<Field> kids = new ArrayList<>();
                        for (Field k : t.getDeclaredFields()) {
                            if (Modifier.isStatic(k.getModifiers())) continue;
                            Class<?> kt = k.getType();
                            if (kt == t || (kt.isArray() && kt.getComponentType() == t)) {
                                k.setAccessible(true);
                                kids.add(k);
                            }
                        }
                        if (kids.isEmpty()) continue;
                        f.setAccessible(true);
                        rootField = f;
                        childFields = kids.toArray(new Field[0]);
                        drawableClass = c;
                        return;
                    }
                }
            }
        }
        throw new NoSuchFieldException("no render tree in " + c.getName());
    }
}
