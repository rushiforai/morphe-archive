package app.spicetify.extension.spotify.ads;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

/**
 * SpotAdX: turns off Spotify's audio-ad slots ("preroll" and "stream").
 *
 * Only ad slots are touched. The account type, shuffle, skips and other
 * Free-tier limits are left exactly as Spotify sets them.
 */
public final class AudioAds {
    private static final String SETTINGS_CLIENT = "p.y7a1";
    private static final String SLOTS_CLIENT = "p.v6d1";
    private static final String SETTINGS_SERVICE = "spotify.ads.esperanto.proto.Settings";
    private static final String SLOTS_SERVICE = "spotify.ads.esperanto.proto.Slots";
    private static final String[] AUDIO_SLOTS = {"preroll", "stream"};
    private static final long[] DELAYS_MS = {2_000L, 8_000L, 30_000L};
    private static final long REPEAT_MS = 5 * 60_000L;

    private static volatile Object settingsTransport;
    private static volatile Object slotsTransport;
    private static volatile boolean started;

    private AudioAds() {}

    /** Called at the end of CoroutineClientBase's constructor for every esperanto client. */
    public static void onClient(Object client, Object transport) {
        try {
            if (client == null || transport == null) return;
            String name = client.getClass().getName();
            if (SETTINGS_CLIENT.equals(name)) {
                settingsTransport = transport;
            } else if (SLOTS_CLIENT.equals(name)) {
                slotsTransport = transport;
            } else {
                return;
            }
            start();
        } catch (Throwable ignored) {
            // Never break Spotify's startup.
        }
    }

    private static synchronized void start() {
        if (started) return;
        started = true;
        Thread worker = new Thread(AudioAds::loop, "SpotAdX-audio-ads");
        worker.setDaemon(true);
        worker.start();
    }

    private static void loop() {
        try {
            for (long delay : DELAYS_MS) {
                Thread.sleep(delay);
                applyAll();
            }
            while (true) {
                Thread.sleep(REPEAT_MS);
                applyAll();
            }
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        } catch (Throwable ignored) {
            // Stop quietly rather than crash the app.
        }
    }

    static void applyAll() {
        for (String slot : AUDIO_SLOTS) {
            call(settingsTransport, SETTINGS_SERVICE, "updateSlotEnabled", slotEnabledRequest(slot));
            call(slotsTransport, SLOTS_SERVICE, "ClearAllAds", clearSlotRequest(slot));
        }
    }

    private static void call(Object transport, String service, String method, byte[] request) {
        if (transport == null) return;
        try {
            Class<?> type = Class.forName("com.spotify.esperanto.esperanto.CoroutineTransport");
            Method callSync = type.getMethod("callSync", String.class, String.class, byte[].class);
            callSync.invoke(transport, service, method, request);
        } catch (Throwable ignored) {
            // A failed call only means an ad may still play.
        }
    }

    /** UpdateSlotEnabledRequest { slot_id = 1; enabled = 2 (false) }. */
    static byte[] slotEnabledRequest(String slot) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writeString(out, 1, slot);
        out.write(0x10); // field 2, varint
        out.write(0x00); // false
        return out.toByteArray();
    }

    /** ClearSlotRequest { slot_id = 1 }. */
    static byte[] clearSlotRequest(String slot) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writeString(out, 1, slot);
        return out.toByteArray();
    }

    private static void writeString(ByteArrayOutputStream out, int field, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        out.write((field << 3) | 2);
        int length = bytes.length;
        while ((length & ~0x7F) != 0) {
            out.write((length & 0x7F) | 0x80);
            length >>>= 7;
        }
        out.write(length);
        out.write(bytes, 0, bytes.length);
    }
}
