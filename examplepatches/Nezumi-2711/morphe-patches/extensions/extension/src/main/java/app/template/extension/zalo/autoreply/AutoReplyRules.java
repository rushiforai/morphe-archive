package app.template.extension.zalo.autoreply;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Which template answers which message, and the layout of Zalo's create/update/delete requests. No Android or Zalo types. */
final class AutoReplyRules {
    private AutoReplyRules() { }

    static final int EVERYONE = 0;
    static final int STRANGERS = 1;
    static final int SOME_FRIENDS = 2;
    static final int FRIENDS_EXCEPT = 3;

    static final int CREATE = 2091;
    static final int UPDATE = 2092;
    static final int DELETE = 2093;

    /** Most specific receiver first: one message gets one answer. */
    private static final int[] PRIORITY = { SOME_FRIENDS, FRIENDS_EXCEPT, STRANGERS, EVERYONE };

    /**
     * Messages a person sends: text, doodle, photo, voice, sticker, link or contact card, location, video, file, GIF.
     * Call logs, polls, themes, web cards and other notices are left out.
     */
    private static final Set<Integer> ANSWERED_TYPES = new HashSet<>(Arrays.asList(
        0, 2, 3, 4, 6, 10, 12, 18, 19, 22, 23, 25, 28, 31, 32));

    private static final long DAY_MS = 24 * 60 * 60 * 1000L;

    /** Longer than this after it was sent, a message is a re-synced one. */
    static final long MAX_AGE_MS = 5 * 60 * 1000L;

    static final class Template {
        final long id;
        final boolean enabled;
        final long start;
        final long end;
        final String content;
        final int scope;
        final List<Integer> uids;

        Template(long id, boolean enabled, long start, long end, String content, byte scope, List<Integer> uids) {
            this.id = id;
            this.enabled = enabled;
            this.start = start;
            this.end = end;
            this.content = content;
            this.scope = scope;
            this.uids = uids == null ? new ArrayList<>() : new ArrayList<>(uids);
        }

        Template withEnabled(boolean on) {
            return new Template(id, on, start, end, content, (byte) scope, uids);
        }

        private boolean covers(String uid, boolean friend) {
            boolean listed = false;
            for (Integer each : uids) listed |= String.valueOf(each).equals(uid);
            switch (scope) {
                case EVERYONE: return true;
                case STRANGERS: return !friend;
                case SOME_FRIENDS: return listed;
                case FRIENDS_EXCEPT: return friend && !listed;
                default: return false;
            }
        }

        /** Zalo stores one day's start and end instants and repeats them daily; all day is 24 hours. */
        private boolean covers(long now) {
            // shortcut: a fixed 24-hour day, so a range shifts by an hour after a DST change until it is saved again.
            return end > start && Math.floorMod(now - start, DAY_MS) < end - start;
        }
    }

    /** Start and end instants of a daily range given in minutes of the day; an end at or before the start is the next day's. */
    static long[] range(long midnight, int fromMinute, int toMinute) {
        long start = midnight + fromMinute * 60_000L;
        long end = midnight + toMinute * 60_000L;
        return new long[] { start, end > start ? end : end + DAY_MS };
    }

    /** "All day" or "18:00 – 07:30" for a range of {@code length} millis. */
    static String hours(boolean vi, int fromMinute, int toMinute, long length) {
        if (length >= DAY_MS) return vi ? "Cả ngày" : "All day";
        return String.format(Locale.ROOT, "%02d:%02d – %02d:%02d",
            fromMinute / 60, fromMinute % 60, toMinute / 60, toMinute % 60);
    }

    /** Who a template answers; {@code names} holds the known ones of its {@code total} listed friends. */
    static String receivers(boolean vi, int scope, List<String> names, int total) {
        if (scope == EVERYONE) return vi ? "Mọi người" : "Everyone";
        if (scope == STRANGERS) return vi ? "Người lạ" : "Strangers";
        String people;
        if (names.isEmpty()) people = vi ? total + " bạn" : total == 1 ? "1 friend" : total + " friends";
        else if (total == 1) people = names.get(0);
        else if (total == 2 && names.size() == 2) people = names.get(0) + ", " + names.get(1);
        else people = names.get(0) + (vi ? " và " + (total - 1) + " người khác"
            : total == 2 ? " and 1 other" : " and " + (total - 1) + " others");
        if (scope == SOME_FRIENDS) return people;
        if (total == 0) return vi ? "Tất cả bạn bè" : "All friends";
        return (vi ? "Bạn bè, trừ " : "Friends except ") + people;
    }

    static boolean isAnswered(int type) {
        return ANSWERED_TYPES.contains(type);
    }

    /** The one template that answers {@code uid} at {@code now}, or null. */
    static Template pick(List<Template> templates, String uid, boolean friend, long now) {
        for (int scope : PRIORITY) {
            for (Template template : templates) {
                if (template.scope == scope && template.enabled && !template.content.trim().isEmpty()
                    && template.covers(uid, friend) && template.covers(now)) return template;
            }
        }
        return null;
    }

    /** A create, update or delete request: the template, and its recurrence as Zalo's JSON array text. */
    static final class Request {
        final Template template;
        final String recurrence;

        Request(Template template, String recurrence) {
            this.template = template;
            this.recurrence = recurrence;
        }
    }

    /**
     * Reads the parameters of request {@code command}; a create gets {@code newId} and is enabled, a delete only has
     * an id. Throws a RuntimeException when the layout is not the expected one.
     */
    static Request parse(int command, byte[] params, long newId) {
        ByteBuffer in = ByteBuffer.wrap(params).order(ByteOrder.LITTLE_ENDIAN);
        in.get();
        in.getInt();
        text(in);
        in.get();
        in.get();
        long id = command == CREATE ? newId : in.getLong();
        if (command == DELETE) {
            requireEnd(in);
            return new Request(new Template(id, false, 0, 0, "", (byte) -1, null), "[]");
        }
        boolean enabled = command == CREATE || in.get() != 0;
        long start = in.getLong();
        long end = in.getLong();
        String content = text(in);
        byte scope = in.get();
        String recurrence = text(in);
        List<Integer> uids = new ArrayList<>();
        for (int left = in.getInt(); left > 0; left--) uids.add(in.getInt());
        requireEnd(in);
        return new Request(new Template(id, enabled, start, end, content, scope, uids), recurrence);
    }

    private static void requireEnd(ByteBuffer in) {
        if (in.hasRemaining()) throw new IllegalArgumentException(in.remaining() + " unread bytes");
    }

    private static String text(ByteBuffer in) {
        int length = in.getInt();
        if (length < 0 || length > in.remaining()) throw new IllegalArgumentException("text length " + length);
        byte[] bytes = new byte[length];
        in.get(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
