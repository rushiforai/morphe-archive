package local.ozon;

import java.util.ArrayList;

/** Operates on Composer's temporary list. Never modifies the server models or their IDs. */
public final class FeedLayout {
    private FeedLayout() {}

    // Layout.kt identifies the widget types in the APK. Each entry describes one adapter item.
    public static void compact(ArrayList<Object> items, byte[] kinds) {
        if (items.size() != kinds.length) return;
        boolean home = false;
        for (byte kind : kinds) {
            if (kind == 'N') home = true;
            if (kind == 'C') return; // A separate row of buttons must stay aligned with its tiles.
        }
        if (!home) return;

        int write = 0;
        int read = 0;
        while (read < kinds.length) {
            if (kinds[read] != 'T') {
                items.set(write++, items.get(read++));
                continue;
            }

            // Hold one unpaired product across a category bar or scroll anchor. The next
            // product completes the row. Stop at any unrecognized widget, even a hidden one.
            Object pending = null;
            while (true) {
                Object tile = items.get(read++);
                if (pending == null) {
                    pending = tile;
                } else {
                    items.set(write++, pending);
                    items.set(write++, tile);
                    pending = null;
                }
                int next = read;
                boolean keepBar = false;
                while (next < kinds.length && isGap(kinds[next])) {
                    if (kinds[next] == 'F' || kinds[next] == 'A') keepBar = true;
                    next++;
                }
                if (next == kinds.length || kinds[next] != 'T') {
                    // Pagination can temporarily end with an odd tile. Never lose that tile.
                    if (pending != null) items.set(write++, pending);
                    if (read < next && kinds[read] == '_') read++;
                    if (next == kinds.length && !keepBar) read = next;
                    break;
                }
                if (keepBar) {
                    for (int i = read; i < next; i++) {
                        if (kinds[i] != '_' && kinds[i] != 'B') items.set(write++, items.get(i));
                    }
                }
                read = next;
            }
        }
        if (write < items.size()) items.subList(write, items.size()).clear();
    }

    private static boolean isGap(byte kind) {
        return kind == '_' || kind == 'I' || kind == 'S' || kind == 'B' || kind == 'F' || kind == 'A';
    }
}
