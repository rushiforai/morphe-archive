package app.spicetify.extension.spotify.extensions;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

/** A {@code ContextPlayerState} of a 3 minute song, playing as of now. */
final class PlayerStates {
    private final String uri;
    private long position;
    private double speed;
    private boolean advertisement;
    private boolean paused;
    private final Wire.Writer restrictions = new Wire.Writer();
    private String playback = "playback-1";
    private String context;
    private final List<byte[]> next = new ArrayList<>();

    private PlayerStates(String uri) {
        this.uri = uri;
    }

    static PlayerStates of(String uri) {
        return new PlayerStates(uri);
    }

    PlayerStates position(long millis) {
        position = millis;
        return this;
    }

    PlayerStates speed(double times) {
        speed = times;
        return this;
    }

    PlayerStates advertisement(boolean ad) {
        advertisement = ad;
        return this;
    }

    PlayerStates paused(boolean stopped) {
        paused = stopped;
        return this;
    }

    PlayerStates playback(String id) {
        playback = id;
        return this;
    }

    PlayerStates context(String uri) {
        context = uri;
        return this;
    }

    /** One of the songs after this one; a {@code millis} of 0 leaves the length out. */
    PlayerStates next(String uri, long millis) {
        Wire.Writer track = new Wire.Writer();
        track.string(1, uri);
        if (millis > 0) track.message(3, entry("duration", String.valueOf(millis)));
        Wire.Writer provided = new Wire.Writer();
        provided.message(1, track);
        next.add(provided.toByteArray());
        return this;
    }

    PlayerStates noSeeking(String... reasons) {
        for (String reason : reasons) restrictions.string(3, reason);
        return this;
    }

    PlayerStates noPlayNext(String reason) {
        restrictions.string(27, reason);
        return this;
    }

    PlayerStates noQueueView(String reason) {
        restrictions.string(37, reason);
        return this;
    }

    byte[] bytes() {
        Wire.Writer track = new Wire.Writer();
        track.string(1, uri);
        track.string(2, "uid");
        if (advertisement) track.message(3, entry("is_advertisement", "true"));
        Wire.Writer provided = new Wire.Writer();
        provided.message(1, track);
        Wire.Writer state = new Wire.Writer();
        state.varint(1, System.currentTimeMillis());
        if (context != null) state.string(2, context);
        state.message(7, provided);
        state.string(8, playback);
        byte[] rate = ByteBuffer.allocate(9).order(ByteOrder.LITTLE_ENDIAN).put((byte) 0x09).putDouble(speed).array();
        state.bytes(10, rate);
        Wire.Writer at = new Wire.Writer();
        at.varint(1, position);
        state.message(11, at);
        Wire.Writer duration = new Wire.Writer();
        duration.varint(1, 180_000);
        state.message(12, duration);
        state.bool(14, paused);
        state.message(18, restrictions);
        for (byte[] queued : next) state.bytes(21, queued);
        return state.toByteArray();
    }

    private static Wire.Writer entry(String key, String value) {
        Wire.Writer entry = new Wire.Writer();
        entry.string(1, key);
        entry.string(2, value);
        return entry;
    }
}
