package app.nogoogle.gboard;

import java.util.ArrayList;
import java.util.List;

/**
 * Puts the pinned items at the top of Gboard's clipboard (No-Google settings → Clipboard), patched in by
 * the "Pinned clipboard items first" patch. Gboard's list is the Recent header and its items, the Pinned
 * header and its items, then a third header and its items; here the first two sections trade places. The
 * code that expects Recent first has a copy for the other order, which the patch picks by the list's.
 */
@SuppressWarnings("unused")
public final class PinnedClipboard {
    private PinnedClipboard() {
    }

    /** True when the "Pinned clipboard items first" patch was applied: the patch makes this return true. */
    public static boolean patched() {
        return false;
    }

    /** The headers are constants of Gboard's: the patch puts them here. */
    private static Object recentHeader() {
        return null;
    }

    private static Object pinnedHeader() {
        return null;
    }

    private static Object thirdHeader() {
        return null;
    }

    /** Patched over the items Gboard loaded, right before its clipboard shows them. */
    public static List<Object> pinnedFirst(List<Object> items) {
        if (!NoGoogleSettings.bool(NoGoogleSettings.CLIPBOARD_PINNED_FIRST)) return items;
        int recent = items.indexOf(recentHeader());
        int pinned = items.indexOf(pinnedHeader());
        int third = items.indexOf(thirdHeader());
        if (recent != 0 || pinned < recent || third < pinned) return items;
        List<Object> sorted = new ArrayList<>(items.size());
        sorted.addAll(items.subList(pinned, third));
        sorted.addAll(items.subList(recent, pinned));
        sorted.addAll(items.subList(third, items.size()));
        return sorted;
    }

    /** Patched in at the start of the code that expects Recent first: true runs its copy for this order. */
    public static boolean pinnedOnTop(List<Object> items) {
        return !items.isEmpty() && items.get(0) == pinnedHeader();
    }

    /** The list position of the recent item Gboard expects at [position], counted from a Recent header at 0. */
    public static int listPosition(List<Object> items, int position) {
        return position + Math.max(0, items.indexOf(recentHeader()));
    }

    /** The reverse of {@link #listPosition}. */
    public static int recentPosition(List<Object> items, int position) {
        return position - Math.max(0, items.indexOf(recentHeader()));
    }

    /** Patched over Gboard's reads of a recent item. */
    public static Object recentItem(List<Object> items, int position) {
        return items.get(listPosition(items, position));
    }
}
