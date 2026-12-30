package app.southstar21.extension.youtubemusic.library;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Iterator;
import java.util.List;

/**
 * Library tweaks: finds Liked songs among a page's items, by the page it opens (browse id VLLM), so
 * it works in any language. An item is one of YouTube Music's messages, or holds one.
 */
final class LikedSongs {
    /** The browse id as a message stores a text: its length, then the text. */
    private static final byte[] BROWSE_ID = {4, 'V', 'L', 'L', 'M'};

    private LikedSongs() {
    }

    /**
     * Takes Liked songs out of a page's items. Only ever one: if more look like it, they're something
     * else, and all stay.
     */
    static void remove(List<?> items) {
        int found = -1, index = 0;
        for (Object item : items) {
            if (is(item)) {
                if (found >= 0) return;
                found = index;
            }
            index++;
        }
        if (found < 0) return;
        Iterator<?> iterator = items.iterator();
        for (int i = 0; i <= found; i++) iterator.next();
        iterator.remove();
    }

    private static boolean is(Object item) {
        byte[] data = bytes(item);
        if (data != null) return contains(data, BROWSE_ID);
        if (item == null) return false;
        for (Field field : item.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
            try {
                field.setAccessible(true);
                data = bytes(field.get(item));
                if (data != null && contains(data, BROWSE_ID)) return true;
            } catch (Exception ignored) {
                // Another field may have it.
            }
        }
        return false;
    }

    /** A message's data, or null if it isn't one. */
    private static byte[] bytes(Object message) {
        if (message == null) return null;
        try {
            Method method = message.getClass().getMethod("toByteArray");
            Object data = method.invoke(message);
            return data instanceof byte[] ? (byte[]) data : null;
        } catch (Exception e) {
            return null;
        }
    }

    static boolean contains(byte[] data, byte[] part) {
        next:
        for (int i = 0; i <= data.length - part.length; i++) {
            for (int j = 0; j < part.length; j++) if (data[i + j] != part[j]) continue next;
            return true;
        }
        return false;
    }
}
