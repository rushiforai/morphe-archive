package tw.maps;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The events on a route, as Maps gets them with its directions, with cameras added. Works on the encoded
 * message (cjsk in 26.49), whose field numbers stay the same while the names in the app change with every
 * version. What was there is copied byte for byte and in its order; nothing of the server's is changed or left out.
 *
 * No Android and nothing of Maps in here. The fields are described in notes/native-camera-events.md.
 */
final class CameraEvents {
    /** Field of the message that holds the events on the route itself, in order. */
    private static final int EVENTS = 4;
    /** A camera of the server's this close is the same one. */
    static final double SAME_M = 150;
    private static final int MAX_ADDED = 300;
    private static final int[] RED_LIGHT = {40, 33};
    /** Ours are "TWC" and 40 bits made from Camera.id: a positive number that no id seen in Maps comes near. */
    private static final long OURS = 0x545743L << 40, ID_BITS = (1L << 40) - 1;
    private static final String HOST = "https://maps.gstatic.com/mapfiles/traffic/";
    /** Both are addresses Maps itself has in its code for a speed camera; it loads them as any other icon. */
    private static final String ICON_PNG = HOST + "mapcallout/speed_camera_card_v3.png",
            ICON_SVG = HOST + "svg/mobile_speed_camera_card_v2.svg";

    /** What came of it. [bytes] is null when there was nothing to add. */
    static final class Result {
        byte[] bytes;
        /** What was added, by the id its event got. */
        final Map<Long, CameraPlace> added = new LinkedHashMap<>();
        /** How many were left out because the server has them, and how many events there are now. */
        int known, events;
    }

    private static final class Event {
        int start, end;
        long id;
        int type, metres = -1, length;
    }

    private CameraEvents() {}

    static boolean ours(long id) { return (id & ~ID_BITS) == OURS; }

    static long id(String camera, int pass) {
        long hash = 0xcbf29ce484222325L;
        for (byte b : (camera + "#" + pass).getBytes(StandardCharsets.UTF_8)) hash = (hash ^ b) * 0x100000001b3L;
        return OURS | (hash ^ hash >>> 40) & ID_BITS;
    }

    /** Whether there are any of ours in it. */
    static boolean any(byte[] message) {
        Reader r = new Reader(message, 0, message.length);
        while (r.next()) {
            if (r.field != EVENTS || r.wire != 2) continue;
            Event e = new Event();
            read(e, new Reader(message, r.from, r.to));
            if (ours(e.id)) return true;
        }
        return false;
    }

    /** [places] in order along a route of [length] metres. */
    static Result add(byte[] message, List<CameraPlace> places, double length, boolean chinese) {
        List<Event> events = new ArrayList<>();
        Reader r = new Reader(message, 0, message.length);
        while (r.next()) {
            if (r.field != EVENTS || r.wire != 2) continue;
            Event e = new Event();
            e.start = r.at;
            e.end = r.end;
            read(e, new Reader(message, r.from, r.to));
            events.add(e);
        }
        Result result = new Result();
        List<byte[]> add = new ArrayList<>();
        List<Double> metres = new ArrayList<>();
        Map<String, Integer> seen = new HashMap<>();
        for (CameraPlace p : places) {
            boolean known = false;
            for (Event e : events) {
                if (p.end || ours(e.id) || !camera(e.type) || e.metres < 0) continue;
                known |= p.metres > e.metres - SAME_M && p.metres < e.metres + e.length + SAME_M;
            }
            if (known) {
                result.known++;
            } else if (add.size() < MAX_ADDED) {
                String first = p.end ? "end:" + p.zone.zone.id : p.cameras.get(0).id;
                long id = id(first, seen.merge(first, 1, Integer::sum));
                add.add(event(p, id, length, chinese));
                metres.add(p.metres);
                result.added.put(id, p);
            }
        }
        boolean again = false;
        for (Event e : events) again |= ours(e.id);
        result.events = events.size();
        if (add.isEmpty() && !again) return result;

        ByteArrayOutputStream out = new ByteArrayOutputStream(message.length + 400 * add.size());
        int copied = 0, next = 0;
        for (Event e : events) {
            out.write(message, copied, e.start - copied);
            copied = e.start;
            if (ours(e.id)) {
                // A route kept from before, with what was added to it then.
                copied = e.end;
                result.events--;
                continue;
            }
            while (next < add.size() && metres.get(next) < e.metres) write(out, add.get(next++));
        }
        out.write(message, copied, message.length - copied);
        while (next < add.size()) write(out, add.get(next++));
        result.events += add.size();
        result.bytes = out.toByteArray();
        return result;
    }

    // ---- reading -----------------------------------------------------------------------

    private static void read(Event e, Reader r) {
        while (r.next()) {
            if (r.field == 13 && r.wire == 0) e.type = (int) r.value;
            if (r.field != 22 || r.wire != 2) continue;
            Reader incident = new Reader(r.bytes, r.from, r.to);
            boolean first = true;
            while (incident.next()) {
                if (incident.field == 4 && incident.wire == 2 && first) {
                    first = false;
                    e.id = number(new String(r.bytes, incident.from, incident.to - incident.from, StandardCharsets.UTF_8));
                }
                if (incident.field != 6 || incident.wire != 2) continue;
                Reader place = new Reader(r.bytes, incident.from, incident.to);
                while (place.next()) {
                    if (place.field != 4 || place.wire != 2) continue;
                    Reader stretch = new Reader(r.bytes, place.from, place.to);
                    e.metres = 0;
                    while (stretch.next()) {
                        if (stretch.field == 1 && stretch.wire == 0) e.metres = (int) stretch.value;
                        if (stretch.field == 2 && stretch.wire == 0) e.length = (int) stretch.value;
                    }
                }
            }
        }
    }

    private static long number(String s) {
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException x) {
            return 0;
        }
    }

    /** The kinds of cjpa that are cameras, mobile ones too. */
    private static boolean camera(int type) { return type == 6 || type == 14 || type >= 38 && type <= 41; }

    /** One field after the other of a part of an encoded message. Throws on anything malformed. */
    private static final class Reader {
        final byte[] bytes;
        private final int limit;
        int field, wire, at, from, to, end;
        long value;

        Reader(byte[] bytes, int from, int limit) {
            this.bytes = bytes;
            this.end = from;
            this.limit = limit;
        }

        boolean next() {
            if (end == limit) return false;
            at = end;
            long tag = varint();
            field = (int) (tag >>> 3);
            wire = (int) (tag & 7);
            from = to = end;
            switch (wire) {
                case 0: value = varint(); break;
                case 1: skip(8); break;
                case 2:
                    long size = varint();
                    from = end;
                    skip(size);
                    break;
                case 5: skip(4); break;
                default: throw new IllegalArgumentException("wire type " + wire);
            }
            to = end;
            return true;
        }

        private void skip(long n) {
            if (n < 0 || n > limit - end) throw new IllegalArgumentException("truncated");
            end += (int) n;
        }

        private long varint() {
            long v = 0;
            for (int shift = 0; shift < 64; shift += 7) {
                if (end >= limit) throw new IllegalArgumentException("truncated");
                byte b = bytes[end++];
                v |= (long) (b & 0x7f) << shift;
                if (b >= 0) return v;
            }
            throw new IllegalArgumentException("number too long");
        }
    }

    // ---- writing -----------------------------------------------------------------------

    /**
     * The values of cjpa and ckoh. For enforcement that Maps has no kind for, that of a red light camera: our own
     * title and icon say what it is, and the kind only decides how it is dealt with.
     */
    static int[] type(CameraPlace p) {
        // Where a zone ends nothing is announced. This kind has the least of its own.
        if (p.end) return RED_LIGHT.clone();
        if (p.kind == CameraPlace.Kind.ZONE) return new int[] {38, 31};
        if (p.kind == CameraPlace.Kind.SPEED) return new int[] {6, 13};
        return p.speed ? new int[] {41, 34} : RED_LIGHT.clone();
    }

    /** Whether an event of ours with this cjpa has no speed measured. */
    static boolean slow(int type) { return type == RED_LIGHT[0]; }

    private static void write(ByteArrayOutputStream out, byte[] field) { out.write(field, 0, field.length); }

    private static byte[] event(CameraPlace p, long id, double routeLength, boolean chinese) {
        int[] type = type(p);
        int metres = (int) Math.max(0, Math.min(Math.round(p.metres), Math.floor(routeLength) - 1));
        int length = (int) Math.max(1, Math.min(20, Math.floor(routeLength) - metres));
        String title = p.title(chinese);

        Writer incident = new Writer()
                // The unit for the distance on the card, 0 being kilometres. Without one it is left out.
                .message(2, new Writer().number(3, 0))
                .text(4, Long.toString(id))
                .message(6, new Writer()
                        // Without a style of its own for the callout no icon is drawn; which one it is does not matter.
                        .message(3, new Writer().number(2, 1741))
                        .message(4, new Writer().number(1, metres).number(2, length)))
                .message(18, new Writer().message(2, new Writer().text(1, title)))
                .number(19, type[1])
                // To be shown on the screen and announced, or neither.
                .message(23, new Writer().number(1, p.end ? 1 : 2).number(2, p.end ? 1 : 2));
        if (!p.end) incident.message(13, new Writer().text(1, chinese ? "前方有" + p.spoken(true) : p.spoken(false) + " ahead"));
        if (!p.end && p.speed && p.limit > 0) incident.number(26, p.limit).number(27, 1);
        return new Writer().message(EVENTS, new Writer()
                .number(9, 13)
                .number(13, type[0])
                .message(15, new Writer()
                        .message(5, new Writer().text(1, ICON_PNG).number(2, 0))
                        .message(5, new Writer().text(1, ICON_SVG).number(2, 1)))
                .message(20, new Writer().message(2, new Writer().text(1, title)))
                // Maps puts the distance before it, on one line.
                .message(21, new Writer().message(2, new Writer().text(1, p.about(chinese))))
                .message(22, incident)).out.toByteArray();
    }

    private static final class Writer {
        private final ByteArrayOutputStream out = new ByteArrayOutputStream(64);

        Writer number(int field, int value) {
            varint((long) field << 3);
            varint(value);
            return this;
        }

        Writer text(int field, String s) { return bytes(field, s.getBytes(StandardCharsets.UTF_8)); }

        Writer message(int field, Writer w) { return bytes(field, w.out.toByteArray()); }

        private Writer bytes(int field, byte[] b) {
            varint((long) field << 3 | 2);
            varint(b.length);
            out.write(b, 0, b.length);
            return this;
        }

        private void varint(long v) {
            for (; (v & ~0x7fL) != 0; v >>>= 7) out.write((int) (v & 0x7f | 0x80));
            out.write((int) v);
        }
    }
}
