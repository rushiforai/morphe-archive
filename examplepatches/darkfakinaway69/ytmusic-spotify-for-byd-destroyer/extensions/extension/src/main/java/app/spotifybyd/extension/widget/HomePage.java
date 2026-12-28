package app.spotifybyd.extension.widget;

import android.util.Log;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The covers on YouTube Music's own home page, for Quick picks and the dashboard. YouTube Music's media browser gives
 * such lists only to Premium accounts, so they are read from the page itself whenever the app loads it. Nothing is
 * requested from YouTube for this. The field numbers are those of YouTube's page format (a protobuf message).
 */
public final class HomePage {
    private static final String HOME = "FEmusic_home";
    private static final int COMMAND = 169495254, WATCH = 48687757, WATCH_LIST = 52666186, BROWSE = 48687626;
    /** Where the shelves are in the page, and where a shelf's content is. */
    private static final int[] SHELVES = {9, 58173949, 1, 58174010, 4, 49399797, 1};
    /** The same in the page's next part, which comes when the first one is shown. */
    private static final int[] MORE_SHELVES = {10, 49399797, 1};
    private static final int[] CONTENT = {50195462, 1, 153515154, 172660663, 1, 168777401, 5};
    private static final int MOST = 40, MOST_OF_A_SHELF = 10;

    private static final ExecutorService READER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "BydHomePage");
        t.setPriority(Thread.MIN_PRIORITY);
        t.setDaemon(true);
        return t;
    });

    /** Injection point: YouTube Music got one of its pages ([page]: the protobuf message), from the net or its cache. */
    public static void loaded(Object page) {
        try {
            if (page == null || !MusicWidgets.wantsPicks()) return;
            READER.execute(() -> {
                try {
                    byte[] bytes = (byte[]) page.getClass().getMethod("toByteArray").invoke(page);
                    if (!isHome(bytes)) return;
                    List<Now.Item> items = read(bytes, SHELVES), more = read(bytes, MORE_SHELVES);
                    if (!items.isEmpty()) MusicWidgets.picks(items, false);
                    if (!more.isEmpty()) MusicWidgets.picks(more, true);
                } catch (Throwable t) {
                    Log.w(MusicWidgets.TAG, "Could not read the home page", t);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    /** A page says its own name near its start. */
    static boolean isHome(byte[] page) {
        String start = new String(page, 0, Math.min(page.length, 400), StandardCharsets.ISO_8859_1);
        int at = start.indexOf("browse_id\u0012");
        return at >= 0 && start.startsWith(HOME, at + 11);
    }

    static List<Now.Item> read(byte[] page, int[] shelves) {
        List<Now.Item> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Part shelf : new Part(page).all(shelves)) {
            for (Part content : shelf.all(CONTENT)) {
                List<Now.Item> items = new ArrayList<>();
                // Songs in rows, covers side by side, and the "speed dial" of what was played lately.
                for (Part i : content.all(405953475, 6)) add(items, i.text(2), i.text(3), i.one(1), i.one(4), i.one(5));
                for (Part i : content.all(404005902, 1, 3)) add(items, i.text(1), i.text(2), i.one(3), i.one(4), i.one(5));
                for (Part i : content.all(487343630, 5, 1)) add(items, i.text(1), "", i.one(2), i.one(9), i.one(10));
                int count = 0;
                for (Now.Item i : items) {
                    if (count == MOST_OF_A_SHELF || out.size() == MOST) break;
                    if (!seen.add(i.video != null ? i.video : i.list)) continue;
                    out.add(i);
                    count++;
                }
            }
        }
        return out;
    }

    private static void add(List<Now.Item> to, String title, String subtitle, Part image, Part tap, Part menu) {
        Now.Item item = new Now.Item();
        item.title = title;
        item.subtitle = subtitle;
        item.art = image.address(5);
        for (Part command : tap.all(COMMAND)) {
            Part watch = command.one(WATCH), page = command.one(BROWSE);
            item.video = none(watch.text(1));
            item.list = none(watch.text(2));
            if (item.list == null) item.list = none(command.one(WATCH_LIST).text(2));
            String id = page.text(2);
            if (item.list == null && id.startsWith("VL")) item.list = id.substring(2);
            // An album's page doesn't name its playlist; its menu does ("Play next").
            if (item.list == null && item.video == null && id.startsWith("MPRE")) item.list = menu.albumList(24);
        }
        if (!title.isEmpty() && item.art != null && (item.video != null || item.list != null)) to.add(item);
    }

    private static String none(String s) {
        return s.isEmpty() ? null : s;
    }

    /** A piece of a protobuf message. Anything unexpected in it reads as empty. */
    static final class Part {
        private static final Part EMPTY = new Part(new byte[0]);
        private final byte[] b;
        private final int from, to;

        Part(byte[] bytes) {
            this(bytes, 0, bytes.length);
        }

        private Part(byte[] bytes, int from, int to) {
            b = bytes;
            this.from = from;
            this.to = to;
        }

        /** Every field [number] that has content, in order. */
        List<Part> fields(int number) {
            List<Part> out = new ArrayList<>();
            each((field, part) -> {
                if (field == number) out.add(part);
            });
            return out;
        }

        List<Part> all(int... path) {
            List<Part> at = Collections.singletonList(this);
            for (int number : path) {
                List<Part> next = new ArrayList<>();
                for (Part p : at) next.addAll(p.fields(number));
                at = next;
            }
            return at;
        }

        Part one(int number) {
            List<Part> found = fields(number);
            return found.isEmpty() ? EMPTY : found.get(0);
        }

        String text(int number) {
            return one(number).string();
        }

        private String string() {
            return new String(b, from, to - from, StandardCharsets.UTF_8);
        }

        /** The last picture address in here (they go from small to large). */
        String address(int depth) {
            if (to - from > 12 && b[from] == 'h' && b[from + 1] == 't' && b[from + 2] == 't' && b[from + 3] == 'p') return string();
            if (depth == 0) return null;
            String[] found = {null};
            each((field, part) -> {
                String s = part.address(depth - 1);
                if (s != null) found[0] = s;
            });
            return found[0];
        }

        /** The album's playlist (OLAK...) in one of its menu's commands. */
        String albumList(int depth) {
            if (to - from >= 20 && to - from < 80 && b[from] == 'O' && b[from + 1] == 'L' && b[from + 2] == 'A' && b[from + 3] == 'K') return string();
            if (depth == 0 || to - from < 20) return null;
            String[] found = {null};
            each((field, part) -> {
                if (found[0] == null) found[0] = part.albumList(depth - 1);
            });
            return found[0];
        }

        private interface Visitor {
            void field(int number, Part content);
        }

        private void each(Visitor v) {
            int[] at = {from};
            // Checked as a whole first: text also looks like a few fields before it turns out not to be a message.
            List<Integer> numbers = new ArrayList<>();
            List<Part> parts = new ArrayList<>();
            while (at[0] < to) {
                long key = number(at);
                int field = (int) (key >>> 3), type = (int) (key & 7);
                if (key < 0 || field <= 0) return;
                if (type == 0) {
                    if (number(at) == BAD) return;
                } else if (type == 1) {
                    at[0] += 8;
                } else if (type == 5) {
                    at[0] += 4;
                } else if (type == 2) {
                    long length = number(at);
                    if (length < 0 || length > to - at[0]) return;
                    numbers.add(field);
                    parts.add(new Part(b, at[0], at[0] + (int) length));
                    at[0] += (int) length;
                } else {
                    return;
                }
                if (at[0] > to) return;
            }
            for (int i = 0; i < parts.size(); i++) v.field(numbers.get(i), parts.get(i));
        }

        private static final long BAD = Long.MIN_VALUE;

        private long number(int[] at) {
            long n = 0;
            for (int shift = 0; shift < 70 && at[0] < to; shift += 7) {
                byte x = b[at[0]++];
                n |= (long) (x & 127) << shift;
                if (x >= 0) return n == BAD ? 0 : n;
            }
            return BAD;
        }
    }
}
