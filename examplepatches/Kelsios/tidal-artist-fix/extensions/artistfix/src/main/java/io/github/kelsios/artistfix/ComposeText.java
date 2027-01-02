package io.github.kelsios.artistfix;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Finds a text on a screen built with Compose and keeps telling where it is while it scrolls. There
 * are no Android views for such texts, so this reads Compose's own layout tree.
 *
 * <p>Only looks, never changes anything. Members are found by what they return and not only by name,
 * because names carry suffixes that differ between versions of Compose. Pure Java, main thread only.
 */
final class ComposeText {

    /** Something this needs is not there. The message says what, for the log. */
    static final class NotSupported extends Exception {
        NotSupported(String message) {
            super(message);
        }
    }

    private static final String COORDINATES = "androidx.compose.ui.layout.LayoutCoordinates";
    private static final int MAX_NODES = 5000;

    /** How to read one element of the tree. The same for all of them. */
    private static final class Reader {
        final Class<?> node;
        final List<Method> children;
        final Method semantics;
        final Method coordinates;
        final Method isPlaced;
        final Method isAttached;
        final Method size;
        final Method position;

        Reader(Class<?> node) throws NotSupported {
            this.node = node;
            Class<?> layout;
            try {
                layout = Class.forName(COORDINATES, false, node.getClassLoader());
            } catch (ClassNotFoundException e) {
                throw new NotSupported("no " + COORDINATES);
            }
            children = getters(node, "children", null);
            semantics = first(getters(node, "semantics", "SemanticsConfiguration"), node, "semantics");
            List<Method> places = new ArrayList<>();
            for (Method m : getters(node, "coordinat", null)) {
                if (layout.isAssignableFrom(m.getReturnType())) {
                    places.add(m);
                }
            }
            // The text itself first, then the text with its margins.
            places.sort((a, b) -> rank(a.getName()) - rank(b.getName()));
            coordinates = first(places, node, "coordinates");
            isPlaced = method(node, "isPlaced", boolean.class);
            isAttached = method(layout, "isAttached", boolean.class);
            size = method(layout, "getSize", long.class);
            position = method(layout, "localToRoot", long.class, long.class);
            if (children.isEmpty()) {
                throw new NotSupported("no children in " + membersOf(node));
            }
        }

        private static int rank(String name) {
            return name.equals("getCoordinates") ? 0 : name.startsWith("getInner") ? 1 : 2;
        }
    }

    private static Reader reader;
    /** Looked up once, because it is used for every frame. */
    private static Class<?> settledClass;
    private static Method settle;

    private final Object node;
    private final String wanted;

    private ComposeText(Object node, String wanted) {
        this.node = node;
        this.wanted = wanted;
    }

    /**
     * @param composeView Compose's own Android view
     * @param text        what to look for
     * @param minHeight   lower places do not count, in pixels
     * @return the tallest place, or null
     */
    static ComposeText find(Object composeView, String text, float minHeight) throws NotSupported {
        try {
            Object root = method(composeView.getClass(), "getRoot", null).invoke(composeView);
            if (reader == null || reader.node != root.getClass()) {
                reader = new Reader(root.getClass());
            }
            String wanted = "Text : [" + text.trim() + "]";
            ComposeText best = null;
            float bestHeight = minHeight;
            ArrayDeque<Object> open = new ArrayDeque<>();
            open.add(root);
            for (int n = 0; n < MAX_NODES && !open.isEmpty(); n++) {
                Object node = open.poll();
                ComposeText found = new ComposeText(node, wanted);
                if (found.isStillThere()) {
                    float[] place = found.place();
                    if (place != null && place[3] >= bestHeight) {
                        best = found;
                        bestHeight = Math.max(place[3], bestHeight + 1);
                    }
                }
                open.addAll(childrenOf(node));
            }
            return best;
        } catch (IllegalAccessException | InvocationTargetException | RuntimeException e) {
            throw new NotSupported(String.valueOf(e.getCause() == null ? e : e.getCause()));
        }
    }

    /** False when Compose has used the same element for another text since. */
    boolean isStillThere() {
        try {
            Object semantics = reader.semantics.invoke(node);
            return semantics != null && String.valueOf(semantics).contains(wanted);
        } catch (IllegalAccessException | InvocationTargetException | RuntimeException e) {
            return false;
        }
    }

    /** {left, top, width, height} within Compose's view, or null when it is not on the page any more. */
    float[] place() {
        try {
            if (!Boolean.TRUE.equals(reader.isPlaced.invoke(node))) {
                return null;
            }
            Object coordinates = reader.coordinates.invoke(node);
            if (coordinates == null || !Boolean.TRUE.equals(reader.isAttached.invoke(coordinates))) {
                return null;
            }
            // Two numbers packed into one: floats for a position, ints for a size.
            long at = (Long) reader.position.invoke(coordinates, 0L);
            long size = (Long) reader.size.invoke(coordinates);
            return new float[]{Float.intBitsToFloat((int) (at >> 32)), Float.intBitsToFloat((int) at),
                    (int) (size >> 32), (int) size};
        } catch (IllegalAccessException | InvocationTargetException | RuntimeException e) {
            return null;
        }
    }

    /** Has Compose finish what it would otherwise do while drawing, so that {@link #place} is up to date. */
    static void settle(Object composeView) {
        try {
            if (settledClass != composeView.getClass()) {
                settledClass = composeView.getClass();
                settle = null;
                settle = method(settledClass, "measureAndLayout", void.class, boolean.class);
            }
            if (settle != null) {
                settle.invoke(composeView, true);
            }
        } catch (NotSupported | IllegalAccessException | InvocationTargetException | RuntimeException e) {
            // Then it may be one frame behind.
        }
    }

    // ---- Reading the tree ----

    private static List<Object> childrenOf(Object node) throws IllegalAccessException, InvocationTargetException {
        for (Method m : reader.children) {
            List<Object> list = elements(m.invoke(node), 0);
            if (list != null) {
                return list;
            }
        }
        return Collections.emptyList();
    }

    /** Compose has list types of its own: an array and how much of it is used. */
    @SuppressWarnings("unchecked")
    private static List<Object> elements(Object list, int depth) throws IllegalAccessException {
        if (list instanceof List) {
            return new ArrayList<>((List<Object>) list);
        }
        if (list == null || depth > 1) {
            return null;
        }
        Object[] content = null;
        int size = -1;
        Object inner = null;
        for (Class<?> c = list.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                f.setAccessible(true);
                if (f.getType().isArray() && !f.getType().getComponentType().isPrimitive()) {
                    content = (Object[]) f.get(list);
                } else if (f.getType() == int.class && f.getName().toLowerCase(java.util.Locale.ROOT).contains("size")) {
                    size = f.getInt(list);
                } else if (f.getName().equals("vector")) {
                    inner = f.get(list);
                }
            }
        }
        if (content == null || size < 0 || size > content.length) {
            return elements(inner, depth + 1);
        }
        List<Object> out = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            out.add(content[i]);
        }
        return out;
    }

    /** Getters whose name contains a word, "getChildren…" before others such as "getZSortedChildren". */
    private static List<Method> getters(Class<?> type, String word, String returned) {
        List<Method> out = new ArrayList<>();
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                String name = m.getName().toLowerCase(java.util.Locale.ROOT);
                if (m.getParameterTypes().length == 0 && !Modifier.isStatic(m.getModifiers()) && !m.isSynthetic()
                        && name.startsWith("get") && name.contains(word) && !m.getReturnType().isPrimitive()
                        && (returned == null || m.getReturnType().getSimpleName().equals(returned))) {
                    m.setAccessible(true);
                    out.add(m);
                }
            }
        }
        out.sort((a, b) -> {
            boolean plainA = a.getName().toLowerCase(java.util.Locale.ROOT).startsWith("get" + word);
            boolean plainB = b.getName().toLowerCase(java.util.Locale.ROOT).startsWith("get" + word);
            return plainA != plainB ? (plainA ? -1 : 1) : a.getName().compareTo(b.getName());
        });
        return out;
    }

    private static Method first(List<Method> methods, Class<?> type, String what) throws NotSupported {
        if (methods.isEmpty()) {
            throw new NotSupported("no " + what + " in " + membersOf(type));
        }
        return methods.get(0);
    }

    /** Names can end in "-abc" or "$ui_release". */
    private static Method method(Class<?> type, String name, Class<?> returned, Class<?>... parameters) throws NotSupported {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if ((m.getName().equals(name) || m.getName().startsWith(name + "-") || m.getName().startsWith(name + "$"))
                        && (returned == null || m.getReturnType() == returned) && !m.isSynthetic()
                        && java.util.Arrays.equals(m.getParameterTypes(), parameters)) {
                    m.setAccessible(true);
                    return m;
                }
            }
        }
        throw new NotSupported("no " + name + " in " + membersOf(type));
    }

    /** For the log: what there is instead. */
    private static String membersOf(Class<?> type) {
        StringBuilder out = new StringBuilder(type.getName()).append(" {");
        for (Method m : type.getDeclaredMethods()) {
            if (m.getParameterTypes().length < 2) {
                out.append(m.getName()).append(' ');
            }
        }
        return out.append('}').toString();
    }
}
