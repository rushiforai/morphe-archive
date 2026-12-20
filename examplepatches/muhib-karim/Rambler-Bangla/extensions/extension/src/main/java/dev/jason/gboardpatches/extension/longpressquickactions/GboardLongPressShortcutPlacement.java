package dev.jason.gboardpatches.extension.longpressquickactions;

import java.lang.reflect.Array;

/** Places the editing shortcut inside a key's long-press popup. */
public final class GboardLongPressShortcutPlacement {
    public static final String FIRST = "first", LAST = "last", DEFAULT = LAST;

    private GboardLongPressShortcutPlacement() {}

    public static String normalize(Object value) {
        if (value instanceof String text) {
            String trimmed = text.trim();
            if (FIRST.equalsIgnoreCase(trimmed)) return FIRST;
            if (LAST.equalsIgnoreCase(trimmed)) return LAST;
        }
        return DEFAULT;
    }

    public static boolean isFirst(Object value) { return FIRST.equals(normalize(value)); }
    public static int shortcutIndex(int existingCount, boolean first) { return first ? 0 : Math.max(existingCount, 0); }

    public static Object entries(Class<?> entryType, Object[] existing, Object shortcut, boolean first) {
        Object[] src = existing == null ? new Object[0] : existing;
        Object out = Array.newInstance(entryType, src.length + 1);
        int offset = first ? 1 : 0;
        for (int i = 0; i < src.length; i++) Array.set(out, i + offset, src[i]);
        Array.set(out, shortcutIndex(src.length, first), shortcut);
        return out;
    }

    public static String[] labels(String[] existing, int existingCount, boolean first) {
        int count = Math.max(existingCount, 0), offset = first ? 1 : 0;
        String[] out = new String[count + 1];
        if (existing != null && existing.length == 1 && count > 1) {
            for (int i = 0; i < count; i++) out[i + offset] = existing[0];
        } else if (existing != null) {
            System.arraycopy(existing, 0, out, offset, Math.min(existing.length, count));
        }
        out[shortcutIndex(count, first)] = null;
        return out;
    }

    public static int[] icons(int[] existing, int existingCount, int shortcutIcon, boolean first) {
        int count = Math.max(existingCount, 0), offset = first ? 1 : 0;
        int[] out = new int[count + 1];
        if (existing != null && existing.length == 1 && count > 1) {
            for (int i = 0; i < count; i++) out[i + offset] = existing[0];
        } else if (existing != null) {
            System.arraycopy(existing, 0, out, offset, Math.min(existing.length, count));
        }
        out[shortcutIndex(count, first)] = shortcutIcon;
        return out;
    }
}
