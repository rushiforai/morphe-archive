package io.github.forsigh.waze.extension.audioapps.drive;

import android.location.Location;
import android.util.Log;

import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Convoy: friends driving together see each other on Waze's map, live. No account and no key: every
 * member types the same convoy code; positions go through free public MQTT brokers, encrypted end to
 * end (AES-GCM). Positions are sent every {@link #SEND_MS} ms while moving, only while the feature is
 * on and Waze is in use. They go to all of {@link #BROKERS} at once: an ad blocker or a network may
 * block some of them, and two members meet as soon as one broker is open to both.
 *
 * <p>What protects them is the code alone. The topic and the key both come out of one slow derivation
 * of it ({@link #derive}), so a guess costs {@link #ROUNDS} hash rounds. A generated code has 60 random
 * bits, out of reach of guessing; one typed by hand is only as strong as the words chosen. The three
 * brokers, and anyone who subscribes to every topic on one of them, still see the topic, when messages
 * pass and how many members send them; the brokers and the network also see IP addresses (the links
 * themselves are not TLS).
 * Whoever has the code reads every name and position, recorded ones included: a new code is the only
 * way to put someone out. A recorded message can be sent again for five minutes.
 */
final class Convoy {
    static final String[] BROKERS = {"broker.hivemq.com", "broker.emqx.io", "test.mosquitto.org"};
    static final int PORT = 1883;
    /** Two seconds apart, a little less so that a position a few ms early is not skipped. */
    static final long SEND_MS = 1800;
    static final long STILL_SEND_MS = 30_000;
    static final long FRIEND_TTL_MS = 120_000;
    /** A link that held this long was a good one: its broker is tried again soon after a cut. */
    static final long STEADY_MS = 60_000;
    /** Messages that may wait on one link; more, and its broker no longer reads. */
    private static final int QUEUE = 16;
    private static final int KEEPALIVE_S = 50;
    /** Letters or digits a code needs, the "WZ" of the generated ones not counted. */
    private static final int MIN_CODE = 12;
    /** Different characters among them, so "111111111111" is not a code. */
    private static final int MIN_DISTINCT = 6;
    private static final int ROUNDS = 200_000;

    /** The members' colors: far from this driver's cyan, from each other and from the map's bright traffic. */
    private static final int[] COLORS = {0xFFF57C00, 0xFFD81B60, 0xFF2E7D32, 0xFF8E24AA};
    /** A member further than this from their last place, in degrees of latitude, is put there at once. */
    private static final double JUMP = 0.01;

    static final class Friend {
        String name;
        int color;
        double lat, lon;
        int kmh;
        int heading; // compass degrees
        long sentAt; // the sender's clock, seconds
        long seenAt;
        private double fromLat, fromLon, fromHeading;
        private long glideMs;
        private long wait = 2000; // between two places, on average

        /** A new place: the member glides to it from where they are drawn. */
        void moveTo(double la, double lo, int degrees, long now) {
            double[] at = at(now);
            boolean near = seenAt != 0 && Math.abs(la - at[0]) + Math.abs(lo - at[1]) < JUMP;
            if (near) wait += (Math.min(4000, now - seenAt) - wait) / 4;
            // longer than the wait for the next place, so a late one finds the member still moving
            glideMs = near ? wait * 3 / 2 : 0;
            fromLat = at[0];
            fromLon = at[1];
            fromHeading = at[2];
            lat = la;
            lon = lo;
            heading = degrees;
            seenAt = now;
        }

        /** Where they are drawn at {@code now}: latitude, longitude, heading. */
        double[] at(long now) {
            if (now - seenAt >= glideMs) return new double[] {lat, lon, heading};
            double part = Math.max(0, now - seenAt) / (double) glideMs;
            double turn = ((heading - fromHeading) % 360 + 540) % 360 - 180; // the short way round
            return new double[] {fromLat + part * (lat - fromLat), fromLon + part * (lon - fromLon),
                    (fromHeading + part * turn + 360) % 360};
        }
    }

    /** The members as the map draws them; asked for every frame. */
    private static final RadarApi.Drivers MEMBERS = new RadarApi.Drivers() {
        @Override
        public List<Object[]> at(long now) {
            List<Object[]> all = new ArrayList<>();
            synchronized (FRIENDS) {
                for (Friend f : FRIENDS.values()) {
                    double[] at = f.at(now);
                    all.add(new Object[] {at[0], at[1], at[2], f.color, f.name});
                }
            }
            return all;
        }
    };

    /**
     * One attempt on one broker and, once {@link #up}, the link. It has a thread that connects then reads,
     * and one that writes, so a broker that stalls holds up nobody else. It lives while it is in
     * {@link #LINKS}; taking it out closes its socket, which stops both threads wherever they are.
     */
    private static final class Link {
        final int index;
        final Socket socket = new Socket();
        final BlockingQueue<byte[]> queue = new ArrayBlockingQueue<>(QUEUE);
        Secrets secrets;
        Thread writer;
        boolean up; // set under the class lock, after the fields around it
        long upAt;
        long pingAt;

        Link(int index) {
            this.index = index;
        }
    }

    private static final Map<String, Friend> FRIENDS = new HashMap<>();
    private static final SecureRandom RNG = new SecureRandom();
    private static final String ME = Long.toHexString(RNG.nextLong());
    /** By broker, with the two arrays below; guarded by the class. */
    private static final Link[] LINKS = new Link[BROKERS.length];
    private static final int[] FAILURES = new int[BROKERS.length];
    private static final long[] RETRY_AT = new long[BROKERS.length];
    private static final Object DERIVING = new Object();
    private static volatile Secrets secrets;
    private static volatile boolean wanted;
    private static volatile boolean active = true;
    private static long sentAt;

    private Convoy() {
    }

    /** The convoy is on, with a code it can use. */
    static boolean ready() {
        return DriveConfig.on(DriveConfig.CONVOY) && usable(DriveConfig.text(DriveConfig.CONVOY_CODE));
    }

    static void configChanged() {
        wanted = ready();
        disconnect();
        synchronized (FRIENDS) {
            FRIENDS.clear();
        }
        RadarApi.mapDrivers(null);
        Hud.clear("convoy");
        retryNow();
    }

    static void onActive(boolean isActive) {
        if (active == isActive) return;
        active = isActive;
        if (!isActive) {
            disconnect();
            RadarApi.mapDrivers(null);
        } else {
            retryNow();
        }
    }

    static void onFix(Location f, float sp, float bearing) {
        if (!active || !DriveConfig.on(DriveConfig.CONVOY)) return;
        String code = DriveConfig.text(DriveConfig.CONVOY_CODE);
        if (!usable(code)) return;
        wanted = true;
        long now = Drive.now();
        connect(code, now);
        List<Link> links = up();
        if (links.isEmpty()) return;
        long every = sp > 2 ? SEND_MS : STILL_SEND_MS;
        if (now - sentAt < every) return;
        sentAt = now;
        try {
            JSONObject o = new JSONObject();
            o.put("i", ME);
            o.put("n", name());
            o.put("la", Math.round(f.getLatitude() * 1e6) / 1e6);
            o.put("lo", Math.round(f.getLongitude() * 1e6) / 1e6);
            o.put("s", Math.round(sp * 3.6f));
            o.put("b", Math.round(bearing));
            o.put("t", System.currentTimeMillis() / 1000);
            Secrets mine = links.get(0).secrets;
            byte[] packet = publishPacket(mine.topic, seal(o.toString().getBytes(StandardCharsets.UTF_8), mine.key));
            for (Link l : links) send(l, packet);
        } catch (Throwable t) {
            Log.w(Drive.TAG, "convoy: " + t);
        }
    }

    static void tick() {
        if (!wanted || !active) return;
        long now = Drive.now();
        for (Link l : up()) {
            if (now - l.pingAt <= KEEPALIVE_S * 1000L - 5000) continue;
            l.pingAt = now;
            send(l, new byte[] {(byte) 0xC0, 0});
        }
        StringBuilder line = new StringBuilder();
        Location me = Drive.fix;
        synchronized (FRIENDS) {
            for (Iterator<Friend> it = FRIENDS.values().iterator(); it.hasNext(); ) {
                Friend fr = it.next();
                if (now - fr.seenAt > FRIEND_TTL_MS) {
                    it.remove();
                    continue;
                }
                if (me != null) {
                    float[] d = new float[1];
                    Location.distanceBetween(me.getLatitude(), me.getLongitude(), fr.lat, fr.lon, d);
                    line.append(line.length() == 0 ? "" : " · ").append(fr.name).append(' ').append(RadarApi.distance((int) d[0]));
                }
            }
        }
        RadarApi.mapDrivers(members() == 0 ? null : MEMBERS);
        if (line.length() > 0) Hud.set("convoy", T.t("Convoy") + ": " + line, Hud.BLUE, 10, 6000);
        else Hud.clear("convoy");
    }

    /** True when coordinates are finite, within WGS84 bounds, and not Null Island (0, 0). Pure. */
    static boolean validCoord(double la, double lo) {
        return !Double.isNaN(la) && !Double.isNaN(lo) && !Double.isInfinite(la) && !Double.isInfinite(lo)
                && Math.abs(la) <= 90 && Math.abs(lo) <= 180 && (la != 0 || lo != 0);
    }

    /** The color fewest of the present members have, the first of them on a tie. Pure. */
    static int color(Collection<Integer> used) {
        int best = COLORS[0];
        for (int c : COLORS) {
            if (Collections.frequency(used, c) < Collections.frequency(used, best)) best = c;
        }
        return best;
    }

    /** What a member's message says, its place already checked. */
    static void read(Friend f, JSONObject o, long now) {
        f.name = cut(o.optString("n", "?"));
        f.kmh = o.optInt("s");
        f.moveTo(o.optDouble("la"), o.optDouble("lo"), Math.floorMod(o.optInt("b"), 360), now);
    }

    private static String name() {
        String n = DriveConfig.text(DriveConfig.CONVOY_NAME).trim();
        if (n.isEmpty()) n = "Waze " + ME.substring(0, 4);
        return cut(n);
    }

    private static String cut(String name) {
        return name.length() > 20 ? name.substring(0, 20) : name;
    }

    // region crypto

    /** What a code gives: where the members meet and what they encrypt with. */
    static final class Secrets {
        final String code;
        final String topic;
        final SecretKeySpec key;

        Secrets(String code, String topic, SecretKeySpec key) {
            this.code = code;
            this.topic = topic;
            this.key = key;
        }
    }

    /** The code as every member must get it, however typed: capital letters and digits only. Pure. */
    static String normalize(String code) {
        String s = Normalizer.normalize(code.toUpperCase(Locale.ROOT), Normalizer.Form.NFKC)
                .replace("\u0130", "I").replace("\u1E9E", "SS"); // the capitals of i (Turkish) and sharp s
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); ) {
            int c = s.codePointAt(i);
            if (Character.isDigit(c)) sb.append(Character.digit(c, 10)); // any script's digits
            else if (Character.isLetter(c)) sb.appendCodePoint(c);
            i += Character.charCount(c);
        }
        return sb.toString();
    }

    /** True when the code is long and varied enough to share positions with. Pure. */
    static boolean usable(String code) {
        String s = normalize(code);
        if (s.startsWith("WZ")) s = s.substring(2); // a generated code cut short stays short
        return s.codePointCount(0, s.length()) >= MIN_CODE && s.codePoints().distinct().count() >= MIN_DISTINCT;
    }

    /**
     * Topic and key from the code (both deterministic, so every member lands on the same ones). Slow on
     * purpose, never on the UI thread. The topic is public: it is a separate HMAC of the derived master,
     * so it gives neither the key nor a quick way to test codes.
     */
    static Secrets derive(String code) throws Exception {
        String norm = normalize(code);
        SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] master = f.generateSecret(new PBEKeySpec(norm.toCharArray(),
                "forsigh-convoy-v2".getBytes(StandardCharsets.UTF_8), ROUNDS, 256)).getEncoded();
        byte[] h = hmac(master, "topic");
        StringBuilder hex = new StringBuilder();
        for (int i = 0; i < 12; i++) hex.append(String.format(Locale.ROOT, "%02x", h[i]));
        return new Secrets(norm, "fwz/c2/" + hex, new SecretKeySpec(hmac(master, "key"), "AES"));
    }

    private static byte[] hmac(byte[] master, String label) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(master, "HmacSHA256"));
        return mac.doFinal(label.getBytes(StandardCharsets.UTF_8));
    }

    /** {@link #derive}, done once per code: the other links find the last result. Under DERIVING only. */
    static Secrets secretsFor(String code) throws Exception {
        Secrets s = secrets;
        if (s == null || !s.code.equals(normalize(code))) {
            long t0 = Drive.now();
            s = derive(code);
            secrets = s;
            Drive.log("convoy: code prepared in " + (Drive.now() - t0) + " ms");
        }
        return s;
    }

    static byte[] seal(byte[] plain, SecretKeySpec key) throws Exception {
        byte[] iv = new byte[12];
        RNG.nextBytes(iv);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
        byte[] ct = c.doFinal(plain);
        byte[] outBytes = new byte[12 + ct.length];
        System.arraycopy(iv, 0, outBytes, 0, 12);
        System.arraycopy(ct, 0, outBytes, 12, ct.length);
        return outBytes;
    }

    static byte[] open(byte[] sealed, SecretKeySpec key) throws Exception {
        if (sealed.length < 29) throw new IOException("short");
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, sealed, 0, 12));
        return c.doFinal(sealed, 12, sealed.length - 12);
    }

    // endregion

    // region MQTT 3.1.1 (QoS 0 only)

    /** Starts an attempt on every broker that has no link and whose waiting time is over. */
    private static void connect(final String code, long now) {
        synchronized (Convoy.class) {
            for (int i = 0; i < LINKS.length; i++) {
                if (LINKS[i] != null || now < RETRY_AT[i]) continue;
                final Link l = new Link(i);
                LINKS[i] = l;
                Thread t = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        String end = "closed";
                        try {
                            join(l, code);
                        } catch (Throwable e) {
                            end = e.getClass().getSimpleName();
                        }
                        drop(l, end);
                    }
                }, "ForsighConvoy");
                t.setDaemon(true);
                t.start();
            }
        }
    }

    /** Connects, then reads until the link ends (by an exception, whatever the reason). */
    private static void join(Link l, String code) throws Exception {
        synchronized (DERIVING) {
            if (!alive(l)) return; // the code changed while another one was being derived
            l.secrets = secretsFor(code);
        }
        Socket s = l.socket;
        s.connect(new InetSocketAddress(BROKERS[l.index], PORT), 8000);
        s.setSoTimeout(8000);
        OutputStream o = s.getOutputStream();
        o.write(connectPacket("fwz" + ME));
        o.flush();
        DataInputStream in = new DataInputStream(s.getInputStream());
        int type = in.readUnsignedByte();
        byte[] body = readBody(in);
        if (type != 0x20 || body.length < 2 || body[1] != 0) throw new IOException("refused");
        o.write(subscribePacket(l.secrets.topic));
        o.flush();
        s.setSoTimeout((KEEPALIVE_S + 30) * 1000);
        synchronized (Convoy.class) {
            if (!alive(l)) return;
            startWriter(l, o);
            l.upAt = l.pingAt = Drive.now();
            l.up = true;
        }
        Drive.log("convoy: connected (" + BROKERS[l.index] + ")");
        while (true) {
            type = in.readUnsignedByte();
            body = readBody(in);
            if ((type & 0xF0) == 0x30) onPublish(l, type, body);
        }
    }

    private static byte[] readBody(DataInputStream in) throws IOException {
        int len = readLength(in);
        if (len > 65_536) throw new IOException("bad length " + len);
        byte[] body = new byte[len];
        in.readFully(body);
        return body;
    }

    private static void startWriter(final Link l, final OutputStream o) {
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    while (true) {
                        o.write(l.queue.take());
                        o.flush();
                    }
                } catch (Throwable e) {
                    drop(l, e.getClass().getSimpleName());
                }
            }
        }, "ForsighConvoy-out");
        t.setDaemon(true);
        l.writer = t;
        t.start();
    }

    /** Hands a packet to the link's writer; never waits. */
    private static void send(Link l, byte[] packet) {
        if (!l.queue.offer(packet)) drop(l, "stalled");
    }

    /** False once the code changed, the convoy went off, Waze was left or the link failed. */
    private static boolean alive(Link l) {
        synchronized (Convoy.class) {
            return LINKS[l.index] == l;
        }
    }

    /** The links that work now. */
    private static List<Link> up() {
        List<Link> links = new ArrayList<>();
        synchronized (Convoy.class) {
            for (Link l : LINKS) {
                if (l != null && l.up) links.add(l);
            }
        }
        return links;
    }

    /** The link failed: its broker is tried again later, each time a little later. */
    private static void drop(Link l, String why) {
        long wait;
        synchronized (Convoy.class) {
            if (!alive(l)) return; // closed on purpose, or dropped by its other thread
            long now = Drive.now();
            if (l.up && now - l.upAt > STEADY_MS) FAILURES[l.index] = 0;
            wait = Math.min(120_000, 5000L << Math.min(5, FAILURES[l.index]++));
            RETRY_AT[l.index] = now + wait;
            close(l);
        }
        Drive.log("convoy: " + BROKERS[l.index] + (l.up ? " lost: " : " failed: ") + why + ", again in " + wait / 1000 + " s");
    }

    private static void disconnect() {
        synchronized (Convoy.class) {
            for (Link l : LINKS) {
                if (l != null) close(l);
            }
        }
    }

    /** Closing never waits, so it may run on the UI thread. */
    private static void close(Link l) {
        LINKS[l.index] = null;
        if (l.writer != null) l.writer.interrupt();
        try {
            l.socket.close();
        } catch (Throwable ignored) {
        }
    }

    private static void retryNow() {
        synchronized (Convoy.class) {
            Arrays.fill(RETRY_AT, 0);
            Arrays.fill(FAILURES, 0);
        }
    }

    private static void onPublish(Link l, int type, byte[] body) {
        try {
            int tl = ((body[0] & 0xFF) << 8) | (body[1] & 0xFF);
            int pos = 2 + tl;
            if (((type >> 1) & 3) > 0) pos += 2; // packet id (not used at QoS 0)
            byte[] sealed = new byte[body.length - pos];
            System.arraycopy(body, pos, sealed, 0, sealed.length);
            JSONObject o = new JSONObject(new String(open(sealed, l.secrets.key), StandardCharsets.UTF_8));
            String id = o.optString("i");
            if (id.isEmpty() || ME.equals(id)) return;
            long sent = o.optLong("t");
            long age = System.currentTimeMillis() / 1000 - sent;
            if (Math.abs(age) > 300) return; // a replay or a wrong clock
            double la = o.optDouble("la");
            double lo = o.optDouble("lo");
            if (!validCoord(la, lo)) return;
            boolean fresh;
            Friend f;
            synchronized (FRIENDS) {
                if (!alive(l)) return;
                f = FRIENDS.get(id);
                fresh = f == null;
                if (f != null && sent <= f.sentAt) return; // the same one by another broker, or a late one
                if (f == null) {
                    f = new Friend();
                    List<Integer> used = new ArrayList<>();
                    for (Friend other : FRIENDS.values()) used.add(other.color);
                    f.color = color(used);
                    FRIENDS.put(id, f);
                }
                read(f, o, Drive.now());
                f.sentAt = sent;
            }
            if (fresh) {
                final String name = f.name;
                Drive.MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        Drive.log("convoy: a member joined");
                        CarNotice.show(T.t("Convoy"), T.f("%1$s is in the convoy", name), 5000);
                    }
                });
            }
        } catch (Throwable ignored) {
            // not ours (another code on a colliding topic) or damaged: dropped
        }
    }

    private static byte[] publishPacket(String t, byte[] payload) throws IOException {
        byte[] tb = t.getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        body.write(tb.length >> 8);
        body.write(tb.length & 0xFF);
        body.write(tb);
        body.write(payload);
        return packet(0x30, body.toByteArray());
    }

    static byte[] connectPacket(String clientId) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        b.write(new byte[] {0, 4, 'M', 'Q', 'T', 'T', 4, 0x02, 0, (byte) KEEPALIVE_S});
        byte[] id = clientId.getBytes(StandardCharsets.UTF_8);
        b.write(id.length >> 8);
        b.write(id.length & 0xFF);
        b.write(id);
        return packet(0x10, b.toByteArray());
    }

    static byte[] subscribePacket(String t) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        b.write(0);
        b.write(1); // packet id 1
        byte[] tb = t.getBytes(StandardCharsets.UTF_8);
        b.write(tb.length >> 8);
        b.write(tb.length & 0xFF);
        b.write(tb);
        b.write(0); // QoS 0
        return packet(0x82, b.toByteArray());
    }

    static byte[] packet(int type, byte[] body) {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        b.write(type);
        int len = body.length;
        do {
            int digit = len % 128;
            len /= 128;
            if (len > 0) digit |= 0x80;
            b.write(digit);
        } while (len > 0);
        b.write(body, 0, body.length);
        return b.toByteArray();
    }

    static int readLength(InputStream in) throws IOException {
        int mult = 1, value = 0, digit, n = 0;
        do {
            digit = in.read();
            if (digit < 0) throw new IOException("eof");
            value += (digit & 127) * mult;
            mult *= 128;
            if (++n > 4) throw new IOException("bad length");
        } while ((digit & 128) != 0);
        return value;
    }

    // endregion

    /** Generates an easy-to-read convoy code of 12 random characters, 60 bits (e.g. "WZ-4K8P-7QXM-R2TB"). */
    static String generateCode() {
        final String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        String code;
        do { // about one draw in 25,000 has too few different characters
            StringBuilder sb = new StringBuilder("WZ");
            for (int i = 0; i < 12; i++) {
                if (i % 4 == 0) sb.append('-');
                sb.append(chars.charAt(RNG.nextInt(chars.length())));
            }
            code = sb.toString();
        } while (!usable(code));
        return code;
    }

    /** The saved code, or a new one when there is none or it is refused. */
    static String codeToShare(String saved) {
        return usable(saved) ? saved : generateCode();
    }

    /** Members seen lately (the settings screen). */
    static int members() {
        synchronized (FRIENDS) {
            return FRIENDS.size();
        }
    }

    static boolean connected() {
        return !up().isEmpty();
    }
}
