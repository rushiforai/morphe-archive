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
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Convoy: friends driving together see each other on Waze's map, live. No account and no key: every
 * member types the same convoy code; positions go through a free public MQTT broker, encrypted end to
 * end (AES-GCM, key derived from the code with PBKDF2), on a topic named by a hash of the code. The
 * broker sees neither the code, the names nor the positions. Positions are sent every
 * {@link #SEND_MS} ms while moving, only while the feature is on and Waze is in use.
 */
final class Convoy {
    static final String[] BROKERS = {"broker.hivemq.com", "broker.emqx.io", "test.mosquitto.org"};
    static final int PORT = 1883;
    static final long SEND_MS = 4000;
    static final long STILL_SEND_MS = 30_000;
    static final long FRIEND_TTL_MS = 120_000;
    private static final int KEEPALIVE_S = 50;

    static final class Friend {
        String name;
        double lat, lon;
        int kmh;
        long seenAt;
    }

    private static final Map<String, Friend> FRIENDS = new HashMap<>();
    private static final SecureRandom RNG = new SecureRandom();
    private static final String ME = Long.toHexString(RNG.nextLong());
    private static volatile Socket socket;
    private static volatile OutputStream out;
    private static volatile Thread reader;
    private static volatile String topic;
    private static volatile SecretKeySpec key;
    private static volatile boolean wanted;
    private static volatile boolean active = true;
    private static volatile int gen;
    private static volatile boolean connecting;
    private static long sentAt;
    private static volatile long pingAt;
    private static long labelsAt;
    private static String lastLabelsSig = "";
    private static volatile int brokerIndex;
    private static volatile long retryAt;
    private static volatile int failures;

    private Convoy() {
    }

    static void configChanged() {
        boolean on = DriveConfig.on(DriveConfig.CONVOY) && DriveConfig.text(DriveConfig.CONVOY_CODE).trim().length() >= 4;
        wanted = on;
        disconnect();
        synchronized (FRIENDS) {
            FRIENDS.clear();
        }
        lastLabelsSig = "";
        RadarApi.mapLabels("convoy", null);
        Hud.clear("convoy");
        retryAt = 0;
        failures = 0;
    }

    static void onActive(boolean isActive) {
        if (active == isActive) return;
        active = isActive;
        if (!isActive) {
            disconnect();
        } else {
            retryAt = 0;
        }
    }

    static void onFix(Location f, float sp, float bearing) {
        if (!active || !DriveConfig.on(DriveConfig.CONVOY)) return;
        String code = DriveConfig.text(DriveConfig.CONVOY_CODE).trim();
        if (code.length() < 4) return;
        wanted = true;
        long now = Drive.now();
        if (out == null) {
            if (!connecting && now >= retryAt) connect(code);
            return;
        }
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
            o.put("t", System.currentTimeMillis() / 1000);
            final byte[] payload = seal(o.toString().getBytes(StandardCharsets.UTF_8));
            final String t = topic;
            Drive.io(new Runnable() {
                @Override
                public void run() {
                    publish(t, payload);
                }
            });
        } catch (Throwable t) {
            Log.w(Drive.TAG, "convoy: " + t);
        }
    }

    static void tick() {
        if (!wanted || !active) return;
        long now = Drive.now();
        if (out != null && now - pingAt > KEEPALIVE_S * 1000L - 5000) {
            pingAt = now;
            Drive.io(new Runnable() {
                @Override
                public void run() {
                    write(new byte[] {(byte) 0xC0, 0});
                }
            });
        }
        if (now - labelsAt < 3000) return;
        labelsAt = now;
        List<Object[]> labels = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        Location me = Drive.fix;
        synchronized (FRIENDS) {
            for (Iterator<Friend> it = FRIENDS.values().iterator(); it.hasNext(); ) {
                Friend fr = it.next();
                if (now - fr.seenAt > FRIEND_TTL_MS) {
                    it.remove();
                    continue;
                }
                labels.add(new Object[] {(int) Math.round(fr.lat * 1e6), (int) Math.round(fr.lon * 1e6), 0xFF1565C0, fr.name});
                if (me != null) {
                    float[] d = new float[1];
                    Location.distanceBetween(me.getLatitude(), me.getLongitude(), fr.lat, fr.lon, d);
                    line.append(line.length() == 0 ? "" : " · ").append(fr.name).append(' ').append(RadarApi.distance((int) d[0]));
                }
            }
        }
        String sig = labelsSignature(labels);
        if (!sig.equals(lastLabelsSig)) {
            lastLabelsSig = sig;
            RadarApi.mapLabels("convoy", labels);
        }
        if (line.length() > 0) Hud.set("convoy", T.t("Convoy") + ": " + line, Hud.BLUE, 10, 6000);
        else Hud.clear("convoy");
    }

    /** True when coordinates are finite, within WGS84 bounds, and not Null Island (0, 0). Pure. */
    static boolean validCoord(double la, double lo) {
        return !Double.isNaN(la) && !Double.isNaN(lo) && !Double.isInfinite(la) && !Double.isInfinite(lo)
                && Math.abs(la) <= 90 && Math.abs(lo) <= 180 && (la != 0 || lo != 0);
    }

    /** Stable fingerprint of convoy map labels so map icons only rebuild when a friend moves. Pure. */
    static String labelsSignature(List<Object[]> labels) {
        if (labels == null || labels.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (Object[] l : labels) {
            sb.append(l[0]).append(',').append(l[1]).append(',').append(l[3]).append(';');
        }
        return sb.toString();
    }

    private static String name() {
        String n = DriveConfig.text(DriveConfig.CONVOY_NAME).trim();
        if (n.isEmpty()) n = "Waze " + ME.substring(0, 4);
        return n.length() > 20 ? n.substring(0, 20) : n;
    }

    // region crypto

    /** Topic and key from the code (both deterministic, so every member lands on the same ones). */
    static String[] derive(String code) throws Exception {
        String norm = code.trim().toLowerCase(Locale.ROOT);
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] h = sha.digest(("forsigh-convoy-topic|" + norm).getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for (int i = 0; i < 12; i++) hex.append(String.format(Locale.ROOT, "%02x", h[i]));
        return new String[] {"fwz/c/" + hex, norm};
    }

    private static SecretKeySpec keyFor(String norm) throws Exception {
        SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] k = f.generateSecret(new PBEKeySpec(norm.toCharArray(),
                "forsigh-convoy".getBytes(StandardCharsets.UTF_8), 20_000, 256)).getEncoded();
        return new SecretKeySpec(k, "AES");
    }

    static byte[] seal(byte[] plain) throws Exception {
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

    static byte[] open(byte[] sealed) throws Exception {
        if (sealed.length < 29) throw new IOException("short");
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, sealed, 0, 12));
        return c.doFinal(sealed, 12, sealed.length - 12);
    }

    // endregion

    // region MQTT 3.1.1 (QoS 0 only)

    private static void connect(final String code) {
        if (connecting) return;
        connecting = true;
        final String host = BROKERS[brokerIndex % BROKERS.length];
        final int myGen = gen;
        Drive.io(new Runnable() {
            @Override
            public void run() {
                try {
                    if (out != null || !wanted || !active || gen != myGen) return;
                    Socket s = null;
                    try {
                        String[] d = derive(code);
                        key = keyFor(d[1]);
                        topic = d[0];
                        s = new Socket();
                        s.connect(new InetSocketAddress(host, PORT), 8000);
                        s.setSoTimeout(8000);
                        OutputStream o = s.getOutputStream();
                        o.write(connectPacket("fwz" + ME));
                        o.flush();
                        DataInputStream in = new DataInputStream(s.getInputStream());
                        int type = in.readUnsignedByte();
                        int len = readLength(in);
                        if (len < 0 || len > 65_536) throw new IOException("bad length " + len);
                        byte[] body = new byte[len];
                        in.readFully(body);
                        if (type != 0x20 || len < 2 || body[1] != 0) throw new IOException("refused " + (len >= 2 ? body[1] : -1));
                        o.write(subscribePacket(topic));
                        o.flush();
                        s.setSoTimeout((KEEPALIVE_S + 30) * 1000);
                        synchronized (Convoy.class) {
                            if (!wanted || !active || gen != myGen) {
                                closeQuietly(s);
                                return;
                            }
                            socket = s;
                            out = o;
                        }
                        failures = 0;
                        retryAt = 0;
                        pingAt = Drive.now();
                        Drive.log("convoy: connected (" + host + ")");
                        startReader(in, s);
                    } catch (Throwable t) {
                        closeQuietly(s);
                        failures++;
                        brokerIndex++;
                        retryAt = Drive.now() + Math.min(120_000, 5000L << Math.min(5, failures - 1));
                        Drive.log("convoy: " + host + " failed: " + t.getClass().getSimpleName());
                    }
                } finally {
                    connecting = false;
                }
            }
        });
    }

    private static void startReader(final DataInputStream in, final Socket mySocket) {
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    while (wanted && active && socket == mySocket) {
                        int type = in.readUnsignedByte();
                        int len = readLength(in);
                        if (len < 0 || len > 65_536) break;
                        byte[] body = new byte[len];
                        in.readFully(body);
                        if ((type & 0xF0) == 0x30) onPublish(type, body);
                    }
                } catch (Throwable e) {
                    if (wanted && active && socket == mySocket) {
                        Drive.log("convoy: link lost (" + e.getClass().getSimpleName() + ")");
                    }
                }
                disconnectIf(mySocket);
            }
        }, "ForsighConvoy");
        t.setDaemon(true);
        reader = t;
        t.start();
    }

    private static void onPublish(int type, byte[] body) {
        try {
            int tl = ((body[0] & 0xFF) << 8) | (body[1] & 0xFF);
            int pos = 2 + tl;
            if (((type >> 1) & 3) > 0) pos += 2; // packet id (not used at QoS 0)
            byte[] sealed = new byte[body.length - pos];
            System.arraycopy(body, pos, sealed, 0, sealed.length);
            JSONObject o = new JSONObject(new String(open(sealed), StandardCharsets.UTF_8));
            String id = o.optString("i");
            if (id.isEmpty() || ME.equals(id)) return;
            long age = System.currentTimeMillis() / 1000 - o.optLong("t");
            if (Math.abs(age) > 300) return; // a replay or a wrong clock
            double la = o.optDouble("la");
            double lo = o.optDouble("lo");
            if (!validCoord(la, lo)) return;
            boolean fresh;
            Friend f;
            synchronized (FRIENDS) {
                f = FRIENDS.get(id);
                fresh = f == null;
                if (f == null) {
                    f = new Friend();
                    FRIENDS.put(id, f);
                }
                f.name = o.optString("n", "?");
                f.lat = la;
                f.lon = lo;
                f.kmh = o.optInt("s");
                f.seenAt = Drive.now();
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

    private static void publish(String t, byte[] payload) {
        if (t == null) return;
        try {
            byte[] tb = t.getBytes(StandardCharsets.UTF_8);
            ByteArrayOutputStream body = new ByteArrayOutputStream();
            body.write(tb.length >> 8);
            body.write(tb.length & 0xFF);
            body.write(tb);
            body.write(payload);
            write(packet(0x30, body.toByteArray()));
        } catch (Throwable ignored) {
        }
    }

    private static void write(byte[] packet) {
        OutputStream o = out;
        if (o == null) return;
        try {
            synchronized (Convoy.class) {
                o.write(packet);
                o.flush();
            }
        } catch (Throwable t) {
            disconnect();
        }
    }

    private static void disconnect() {
        final Socket s;
        final OutputStream o;
        synchronized (Convoy.class) {
            gen++;
            o = out;
            out = null;
            s = socket;
            socket = null;
        }
        closeAsync(s, o);
    }

    private static void disconnectIf(Socket expected) {
        final Socket s;
        final OutputStream o;
        synchronized (Convoy.class) {
            if (socket != expected) {
                closeQuietly(expected);
                return;
            }
            o = out;
            out = null;
            s = socket;
            socket = null;
        }
        closeAsync(s, o);
    }

    private static void closeAsync(final Socket s, final OutputStream o) {
        if (s == null && o == null) return;
        Drive.io(new Runnable() {
            @Override
            public void run() {
                if (o != null) {
                    try {
                        o.write(new byte[] {(byte) 0xE0, 0});
                        o.flush();
                    } catch (Throwable ignored) {
                    }
                }
                closeQuietly(s);
            }
        });
    }

    private static void closeQuietly(Socket s) {
        if (s != null) {
            try {
                s.close();
            } catch (Throwable ignored) {
            }
        }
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

    /** Generates a short, easy-to-read 6-character convoy code (e.g. "WZ-4K8P"). */
    static String generateCode() {
        final String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder("WZ-");
        for (int i = 0; i < 4; i++) sb.append(chars.charAt(RNG.nextInt(chars.length())));
        return sb.toString();
    }

    /** Members seen lately (the settings screen). */
    static int members() {
        synchronized (FRIENDS) {
            return FRIENDS.size();
        }
    }

    static boolean connected() {
        return out != null;
    }
}
