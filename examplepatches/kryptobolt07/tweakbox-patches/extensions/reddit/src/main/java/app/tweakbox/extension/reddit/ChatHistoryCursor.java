package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

/** One message stream, read in pages that go back in time. Positions already accounted for are never requested. */
final class ChatHistoryCursor {
    static final int PAGE = 100;
    /** Clocks differ a little between senders. Larger steps back mean that positions do not follow time. */
    private static final long SKEW_MS = 60_000;

    /** Messages sent at or after {@code from} and before {@code until}. */
    static final class Window {
        static final Window ALL = new Window(0, Long.MAX_VALUE);
        final long from, until;

        Window(long from, long until) {
            this.from = from;
            this.until = until;
        }
    }

    /** One request: up to {@code limit} events at and before {@code position}. */
    static final class Page {
        final long position;
        final int limit;
        /** No message this request can return was sent later. */
        final long time;

        private Page(long position, long limit, long time) {
            this.position = position;
            this.limit = (int) Math.min(PAGE, limit);
            this.time = time;
        }
    }

    private final ChatHistoryRanges known = new ChatHistoryRanges();
    // SDK observations cannot be treated as durable. Reddit may evict them at any time.
    private final ChatHistoryRanges saved = new ChatHistoryRanges();
    private long head = -1;
    private boolean empty;
    private boolean unordered;
    boolean changed;
    private final String parent;
    private Page asked;
    /** When the thread started and when its last known reply was sent. Zero when unknown. */
    private long started, replied;

    ChatHistoryCursor(String parent) { this.parent = parent; }

    static long sequence(String raw) {
        if (raw == null || raw.isEmpty() || raw.length() > 200) return -1;
        int i = raw.lastIndexOf('.') + 1;
        if (i < raw.length() && Character.isLetter(raw.charAt(i))) i++;
        if (i >= raw.length() || !Character.isDigit(raw.charAt(i))) return -1;
        try {
            long value = Long.parseLong(raw.substring(i));
            return value == Long.MAX_VALUE ? -1 : value;
        } catch (NumberFormatException invalid) { return -1; }
    }

    void observe(long value) { observe(value, 0); }

    void observe(long value, long time) {
        if (value >= 0) known.add(value, value, time, time);
    }

    /**
     * Positions that Reddit's cache holds. {@code active} is the latest known activity. A cache that reaches it also
     * shows where the stream ends, so no request has to ask.
     */
    void observe(ChatHistoryRanges cached, long active) {
        known.add(cached);
        ChatHistoryRanges.Span newest = cached.newest();
        long latest = replied > 0 ? replied : active;
        if (newest != null && (head >= 0 || (latest > 0 && newest.last >= latest))) head(newest.end);
    }

    /** A thread has no message from before it started, and none after its last reply. */
    void bound(long started, long replied) {
        if (started <= this.started && replied <= this.replied) return;
        this.started = Math.max(this.started, started);
        this.replied = Math.max(this.replied, replied);
        changed = true;
    }

    long started() { return started; }
    long replied() { return replied; }

    void record(long value, long time) {
        if (value < 0) return;
        observe(value, time);
        saved.add(value, value, time, time);
        changed = true;
    }

    void head(long value) {
        if (value > head) {
            empty = false;
            head = value;
            changed = true;
        }
    }

    boolean saved(long position) { return saved.at(position) != null; }

    /** Storage now holds these positions. Returns false when it already did. */
    boolean keep(ChatHistoryRanges stored) {
        if (saved.covers(stored)) return false;
        saved.add(stored);
        empty = false;
        changed = true;
        return true;
    }

    long ceiling() { return head; }
    String ranges() { return empty ? "empty" : saved.encode(); }

    void restore(long ceiling, String ranges) {
        if ("empty".equals(ranges)) {
            if (head < 0) empty = true;
            return;
        }
        saved.restore(ranges);
        known.restore(ranges);
        if (head < ceiling) head = ceiling;
    }

    /** Storage dropped messages up to {@code position}. This session still knows them. */
    void forget(long position, long time) {
        saved.cut(position, time);
        empty = false;
        changed = true;
    }

    boolean done() { return next(Window.ALL, 0) == null; }

    /**
     * The newest missing page inside the window, or null when nothing is missing there. {@code active} is the latest
     * activity in the chat. A gap that reaches from after the window into it is searched by halves, so a date far back
     * does not need every page in between.
     */
    Page next(Window window, long active) {
        if (window.from >= window.until || (started > 0 && started >= window.until)) return null;
        long time = replied > 0 ? replied : active > 0 ? active : Long.MAX_VALUE;
        if (replied > 0 && replied < window.from) return null;
        if (head < 0) return empty ? null : new Page(-1, PAGE, time);
        long from = unordered ? 0 : window.from;
        long until = unordered ? Long.MAX_VALUE : window.until;
        long position = head;
        while (position >= 0) {
            ChatHistoryRanges.Span here = known.at(position);
            if (here != null) {
                if (here.first > 0) time = here.first;
                position = here.start - 1;
                continue;
            }
            if (time < from) return null;
            ChatHistoryRanges.Span below = known.below(position);
            if (below != null && below.last > 0 && below.last >= until) {
                position = below.end;
                continue;
            }
            long missing = position - (below == null ? -1 : below.end);
            if (until != Long.MAX_VALUE && time >= until && missing > 2 * PAGE) {
                long middle = position - missing / 2;
                return new Page(middle, middle - (position - missing), until);
            }
            return new Page(position, span(position, missing), Math.min(time, until));
        }
        return null;
    }

    /** A request costs the same for one event as for a page. Take every small hole that fits into this one. */
    private long span(long position, long missing) {
        long floor = Math.max(0, position - PAGE + 1);
        long lowest = position - missing + 1;
        long at = lowest - 1;
        while (at >= floor) {
            ChatHistoryRanges.Span here = known.at(at);
            if (here != null) {
                at = here.start - 1;
                continue;
            }
            ChatHistoryRanges.Span below = known.below(at);
            lowest = below == null ? 0 : below.end + 1;
            at = lowest - 1;
        }
        return position - lowest + 1;
    }

    /** Sent times around everything missing: the newest and the oldest possible. Null when nothing is missing. */
    long[] missing(long active) {
        Page newest = next(Window.ALL, active);
        if (newest == null) return null;
        long oldest = started;
        if (!unordered && head >= 0 && known.at(0) != null) {
            // The lowest hole starts above the first range.
            oldest = Math.max(oldest, known.at(0).last);
        }
        return new long[]{newest.time, oldest};
    }

    String parameters() throws IOException { return parameters(next(Window.ALL, 0)); }

    String parameters(Page page) throws IOException {
        if (page == null) throw new IOException();
        asked = page;
        return "include=timeline%7Crelations&after=0&before=" + page.limit
                + (page.position < 0 ? "" : "&seq=" + page.position)
                + (parent == null ? "" : "&parent=" + ChatDirectoryClient.encode(parent));
    }

    /**
     * Accept the answer to the last request. It holds the newest events at and before the requested position, so every
     * position between that and its oldest event is accounted for, whether or not an event has it.
     */
    void advance(JSONArray events) throws IOException {
        Page page = asked != null ? asked : next(Window.ALL, 0);
        if (page == null) throw new IOException();
        long oldest = Long.MAX_VALUE, newest = -1, first = 0, last = 0;
        boolean created = false;
        for (int i = 0; i < events.length(); i++) {
            JSONObject event = events.optJSONObject(i);
            if (event == null) throw new IOException();
            long seq = sequence(event.optString("seq_id"));
            long time = event.optLong("origin_server_ts");
            if (seq >= 0 && seq < oldest) {
                oldest = seq;
                first = time;
            }
            if (seq > newest) {
                newest = seq;
                last = time;
            }
            if ("m.room.create".equals(event.optString("type"))) created = true;
        }
        if (events.length() != 0 && !created
                && (oldest == Long.MAX_VALUE || (page.position >= 0 && oldest > page.position))) {
            throw new IOException();
        }
        asked = null;
        changed = true;
        if (first > 0 && last > 0 && first > last + SKEW_MS) unordered = true;
        if (head < 0) head = newest;
        long top = Math.max(page.position, newest);
        boolean end = events.length() == 0 || created || oldest == 0;
        if (top < 0) {
            empty = end;
            return;
        }
        long bottom = end ? 0 : oldest;
        known.add(bottom, top, first, last);
        saved.add(bottom, top, first, last);
    }
}
