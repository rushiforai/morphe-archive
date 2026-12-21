package app.southstar21.extension.youtubemusic.player;

import android.util.Log;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.litho.LithoPaths;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Player tweaks' button order: the buttons under the song (like, lyrics, comments, save, share,
 * download, mix) in the order picked in the menu.
 * <p>
 * The bar is a Litho collection built from YouTube Music's server data, one child element per
 * button. Elements converts an element's children one index at a time, and the patch passes each
 * index through {@link #childIndex}: for the bar, it hands back the index of the child that
 * belongs in that slot. Each button is told apart by its data (its icon's name, or the panel it
 * opens), which is the same in every language.
 * <p>
 * The space before and after each button is in its data too, and the first and last buttons
 * carry the bar's leading and trailing space. Once a moved button's own layout style is applied,
 * it gets the space of the button that was in its slot.
 */
@SuppressWarnings("unused")
public final class ButtonOrder {
    /** The buttons, by key, in YouTube Music's own order, and their names in the menu. */
    public static final String[] KEYS = {"like", "lyrics", "comments", "save", "share", "download", "mix"};
    public static final String[] NAMES = {"Like", "Lyrics", "Comments", "Save", "Share", "Download", "Mix"};
    /** What each button's data has, checked in this order (like's data mentions other icons too). */
    private static final String[][] MARKERS = {
            {"like", "thumb_up"},
            {"lyrics", "music-lyrics-button"},
            {"comments", "music-comment-panel"},
            {"download", "offlinelist"},
            {"mix", "experimental_mix_"},
            {"share", "experimental_share_"},
            {"save", "playlist_add"},
            // Comments turned off for the song: a greyed-out button that opens no panel, just its icon.
            {"comments", "experimental_text_bubble"},
    };
    private static final String BAR_PATH = LithoPaths.VIDEO_ACTION_BAR;
    private static final String COLLECTION_SUFFIX = "|CellType|CollectionType|";
    /** How far into a button's data its markers are looked for. */
    private static final int MARKER_WINDOW = 1500;

    /** The bar elements seen, and the order of their children: slot to child index. */
    private static final Map<Object, int[]> orders = Collections.synchronizedMap(new WeakHashMap<>());
    /** The setting {@link #orders} and {@link #buttons} were worked out for. */
    private static volatile List<String> orderedFor;
    /**
     * The reordered bars' buttons: the space (leading, trailing) of the slot each one went to, or
     * an empty array for one that keeps its own.
     */
    private static final Map<Object, float[]> buttons = Collections.synchronizedMap(new WeakHashMap<>());
    private static final float[] OWN_SPACE = new float[0];
    /** The space of the button being converted on this thread, from {@link #buttons}. */
    private static final ThreadLocal<float[]> converting = new ThreadLocal<>();
    /** The layout node and space for {@link #styled}, once the button's own style is applied. */
    private static final ThreadLocal<Object[]> pending = new ThreadLocal<>();
    /** A button's own style, under its cell: "...|CellType|" then its template and id, then this. */
    private static final String BUTTON_SUFFIX = "|ContainerType|";
    private static final String BUTTON_TEMPLATE = "|CellType|CollectionType|CellType|video_action_button";
    /**
     * Where a button's data has its view model's input (protobuf field numbers, one message in
     * the next), which has the space before and after the button, in dp: its fields
     * {@link #LEADING_FIELD} and {@link #TRAILING_FIELD}, 0 when left out.
     */
    private static final int[] SPACE_PATH = {3, 1, 168777401, 5, 33555874};
    private static final int LEADING_FIELD = 6;
    private static final int TRAILING_FIELD = 7;
    /** The start and end edges, as layout styles number them for their margins. */
    private static final int START_EDGE = 5;
    private static final int END_EDGE = 6;

    private ButtonOrder() {
    }

    /** Replaced by the patch: the element's number of children. */
    public static int childCount(Object element) {
        return 0;
    }

    /** Replaced by the patch: the element's child at the index. */
    public static Object child(Object element, int index) {
        return null;
    }

    /** Replaced by the patch: an element's data. */
    public static byte[] bytes(Object element) {
        return null;
    }

    /** Replaced by the patch: sets the layout node's margin at the edge, in dp. */
    public static void margin(Object node, int edge, float dp) {
    }

    /**
     * Called by the patch, from Litho's threads, before an element's children are converted:
     * with the conversion context (its path) and the element. Works out the bar's order.
     */
    public static void prepare(Object context, Object element) {
        try {
            if (!PlayerTweaksPatch.isIncluded() || element == null) return;
            List<String> wanted = Settings.buttonOrder();
            // A new order (or Reset): bars YouTube Music builds again from the same elements
            // must not keep the old one.
            if (wanted != orderedFor) {
                orders.clear();
                buttons.clear();
                orderedFor = wanted;
            }
            if (wanted.isEmpty()) return;
            CharSequence path = LithoPaths.path(context);
            if (path == null || !startsWith(path, BAR_PATH) || !endsWith(path, COLLECTION_SUFFIX)) return;
            if (orders.containsKey(element)) return;
            int count = childCount(element);
            List<int[]> ranked = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                int rank = wanted.indexOf(key(bytes(child(element, i))));
                // Buttons not in the list keep their place among themselves, after the ones that are.
                ranked.add(new int[]{rank < 0 ? 1000 + i : rank, i});
            }
            Collections.sort(ranked, (a, b) -> Integer.compare(a[0], b[0]));
            int[] order = new int[count];
            for (int slot = 0; slot < count; slot++) order[slot] = ranked.get(slot)[1];
            float[][] space = new float[count][];
            for (int i = 0; i < count; i++) space[i] = space(bytes(child(element, i)));
            orders.put(element, order);
            for (int slot = 0; slot < count; slot++) {
                Object button = child(element, order[slot]);
                if (button == null) continue;
                float[] slotSpace = space[slot];
                float[] own = space[order[slot]];
                boolean keep = slotSpace == null || own == null || Arrays.equals(slotSpace, own);
                buttons.put(button, keep ? OWN_SPACE : slotSpace);
            }
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Button order", t);
        }
    }

    /** Called by the patch with each child index about to be read: the index to read instead. */
    public static int childIndex(Object element, int index) {
        int[] order = orders.isEmpty() ? null : orders.get(element);
        return order == null || index < 0 || index >= order.length ? index : order[index];
    }

    /** Called by the patch once the child is read: the slot it goes in, for converting it. */
    public static int slotIndex(Object element, int child) {
        int[] order = orders.isEmpty() ? null : orders.get(element);
        if (order == null) return child;
        for (int slot = 0; slot < order.length; slot++) if (order[slot] == child) return slot;
        return child;
    }

    /** Called by the patch as each element is converted: notes a reordered bar's button. */
    public static void converting(Object element) {
        if (buttons.isEmpty() || element == null) return;
        float[] space = buttons.get(element);
        if (space == null) return;
        if (space.length == 2) converting.set(space);
        else converting.remove();
    }

    /**
     * Called with each layout style in Litho, before it's applied: with the path of the component
     * it's for and the component's layout node. For a moved button's own style, notes the space
     * of its slot for {@link #styled}.
     */
    public static void styling(CharSequence path, Object node) {
        pending.remove();
        try {
            if (path == null || node == null || !startsWith(path, BAR_PATH) || !endsWith(path, BUTTON_SUFFIX)) return;
            String text = path.toString();
            int template = text.indexOf(BUTTON_TEMPLATE);
            if (template < 0) return;
            // The template's name and id, then the suffix: three bars.
            int bars = 0;
            for (int i = template + BUTTON_TEMPLATE.length(); i < text.length(); i++) {
                if (text.charAt(i) == '|') bars++;
            }
            if (bars != 3) return;
            float[] space = converting.get();
            converting.remove();
            if (space != null) pending.set(new Object[]{node, space});
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Button order space", t);
        }
    }

    /**
     * Called by the patch once a layout style is applied: a moved button gets the margins of the
     * button that was in its slot, so the first keeps the bar's leading space and the last its
     * trailing space.
     */
    public static void styled() {
        Object[] styled = pending.get();
        if (styled == null) return;
        pending.remove();
        try {
            float[] space = (float[]) styled[1];
            margin(styled[0], START_EDGE, space[0]);
            margin(styled[0], END_EDGE, space[1]);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Button order space", t);
        }
    }

    /** The space (leading, trailing) a button's data gives it, or null if it isn't there. */
    private static float[] space(byte[] data) {
        if (data == null) return null;
        int[] range = {0, data.length};
        for (int field : SPACE_PATH) {
            range = message(data, range[0], range[1], field);
            if (range == null) return null;
        }
        float[] space = new float[2];
        int i = range[0];
        while (i < range[1]) {
            long[] key = varint(data, i, range[1]);
            if (key == null) return null;
            i = (int) key[1];
            int field = (int) (key[0] >>> 3);
            int type = (int) (key[0] & 7);
            if (type == 5 && i + 4 <= range[1]) {
                int bits = (data[i] & 0xff) | (data[i + 1] & 0xff) << 8 | (data[i + 2] & 0xff) << 16 | (data[i + 3] & 0xff) << 24;
                if (field == LEADING_FIELD) space[0] = Float.intBitsToFloat(bits);
                else if (field == TRAILING_FIELD) space[1] = Float.intBitsToFloat(bits);
            }
            i = skip(data, i, range[1], type);
            if (i < 0) return null;
        }
        return space;
    }

    /** The bytes of the first message field with the number, between start and end. */
    private static int[] message(byte[] data, int start, int end, int number) {
        int i = start;
        while (i < end) {
            long[] key = varint(data, i, end);
            if (key == null) return null;
            i = (int) key[1];
            int type = (int) (key[0] & 7);
            if (type == 2 && key[0] >>> 3 == number) {
                long[] length = varint(data, i, end);
                if (length == null || length[1] + length[0] > end) return null;
                return new int[]{(int) length[1], (int) (length[1] + length[0])};
            }
            i = skip(data, i, end, type);
            if (i < 0) return null;
        }
        return null;
    }

    /** Past a field's value of the wire type, or -1. */
    private static int skip(byte[] data, int i, int end, int type) {
        switch (type) {
            case 0:
                long[] value = varint(data, i, end);
                return value == null ? -1 : (int) value[1];
            case 1:
                return i + 8 <= end ? i + 8 : -1;
            case 2:
                long[] length = varint(data, i, end);
                return length == null || length[1] + length[0] > end ? -1 : (int) (length[1] + length[0]);
            case 5:
                return i + 4 <= end ? i + 4 : -1;
            default:
                return -1;
        }
    }

    /** A varint at i: its value and where it ends, or null. */
    private static long[] varint(byte[] data, int i, int end) {
        long value = 0;
        for (int shift = 0; shift < 64 && i < end; shift += 7) {
            byte b = data[i++];
            value |= (long) (b & 0x7f) << shift;
            if (b >= 0) return new long[]{value, i};
        }
        return null;
    }

    /** The button's key from its data, or null for one this doesn't know. */
    private static String key(byte[] data) {
        if (data == null) return null;
        String text = new String(data, 0, Math.min(data.length, MARKER_WINDOW), StandardCharsets.ISO_8859_1);
        for (String[] marker : MARKERS) {
            if (text.contains(marker[1])) return marker[0];
        }
        return null;
    }

    private static boolean startsWith(CharSequence text, String prefix) {
        if (text.length() < prefix.length()) return false;
        for (int i = 0; i < prefix.length(); i++) if (text.charAt(i) != prefix.charAt(i)) return false;
        return true;
    }

    private static boolean endsWith(CharSequence text, String suffix) {
        int start = text.length() - suffix.length();
        if (start < 0) return false;
        for (int i = 0; i < suffix.length(); i++) if (text.charAt(start + i) != suffix.charAt(i)) return false;
        return true;
    }
}
