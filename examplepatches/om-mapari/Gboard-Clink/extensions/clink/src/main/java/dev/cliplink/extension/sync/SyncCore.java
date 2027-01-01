package dev.cliplink.extension.sync;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/**
 * Echo-safety state machine of the protocol (spec section 7.3). It has no Android code and no
 * I/O. The glue code asks it what to do and then does the work.
 *
 * <p>Rules that it enforces:
 * <ol>
 * <li>Never send a clip to the device in {@code origin}. See {@link #mayForwardTo}.</li>
 * <li>Remember the last 64 clip ids that it has seen. Ignore a repeated id.</li>
 * <li>After the glue writes a remote clip, ignore the local clipboard change events that this
 * write causes. The glue gives the hash of the written content and, for images, the hash of the
 * pixels that it reads back. The memory of the write ends after {@link #ECHO_WINDOW_MS} or when
 * a different local clip arrives.</li>
 * <li>Never send a clip whose hash equals the hash of the last clip that was sent or received.
 * A user who copies the same text again after another clip is not blocked, because the last
 * clip is then a different one.</li>
 * </ol>
 *
 * <p>The class logs only reasons and hash prefixes of 8 characters. It never logs content.
 * All public methods are synchronized.
 */
public final class SyncCore {
    public static final int SEEN_ID_CAPACITY = 64;
    /** How long the hash of a written clip stays in memory. Echo events come in this time. */
    public static final long ECHO_WINDOW_MS = 3000L;

    public enum Kind { TEXT, IMAGE }

    public interface Clock {
        long nowMs();
    }

    public interface IdGenerator {
        String newId();
    }

    /** Receives debug lines. A line never holds clipboard content or secrets. */
    public interface Log {
        void debug(String line);
    }

    /** Answer to {@link #onLocalChange}. */
    public static final class LocalDecision {
        public final boolean send;
        /** Why the clip is not sent. Empty when {@link #send} is true. */
        public final String reason;
        /** New clip id. Set only when {@link #send} is true. */
        public final String clipId;
        /** Time of the copy in ms. Never goes down between two sent clips. */
        public final long ts;
        /** The device id to put in {@code origin}. Set only when {@link #send} is true. */
        public final String origin;

        private LocalDecision(boolean send, String reason, String clipId, long ts, String origin) {
            this.send = send;
            this.reason = reason;
            this.clipId = clipId;
            this.ts = ts;
            this.origin = origin;
        }

        static LocalDecision send(String clipId, long ts, String origin) {
            return new LocalDecision(true, "", clipId, ts, origin);
        }

        static LocalDecision skip(String reason) {
            return new LocalDecision(false, reason, null, 0L, null);
        }

        @Override
        public String toString() {
            return send ? "SEND" : "SKIP(" + reason + ")";
        }
    }

    /** Answer to {@link #onRemoteClip}. */
    public static final class RemoteDecision {
        public final boolean apply;
        public final String reason;

        private RemoteDecision(boolean apply, String reason) {
            this.apply = apply;
            this.reason = reason;
        }

        static RemoteDecision apply() {
            return new RemoteDecision(true, "");
        }

        static RemoteDecision skip(String reason) {
            return new RemoteDecision(false, reason);
        }

        @Override
        public String toString() {
            return apply ? "APPLY" : "SKIP(" + reason + ")";
        }
    }

    private final String ownDeviceId;
    private final Clock clock;
    private final IdGenerator ids;
    private final Log log;

    private boolean syncImages;
    private boolean online = true;

    private final ArrayDeque<String> seenOrder = new ArrayDeque<>();
    private final Set<String> seenIds = new HashSet<>();

    private String lastContentHash;
    private String lastPixelHash;
    private long lastTs;

    private final Set<String> writtenHashes = new HashSet<>();
    private long writtenUntilMs;

    public SyncCore(String ownDeviceId, boolean syncImages, Clock clock, IdGenerator ids, Log log) {
        if (!TextClip.isValidDeviceId(ownDeviceId)) {
            throw new IllegalArgumentException("bad device id");
        }
        this.ownDeviceId = ownDeviceId;
        this.syncImages = syncImages;
        this.clock = clock != null ? clock : new Clock() {
            @Override
            public long nowMs() {
                return System.currentTimeMillis();
            }
        };
        this.ids = ids != null ? ids : new IdGenerator() {
            @Override
            public String newId() {
                return TextClip.newClipId();
            }
        };
        this.log = log != null ? log : new Log() {
            @Override
            public void debug(String line) {
                // No output.
            }
        };
    }

    public SyncCore(String ownDeviceId, boolean syncImages) {
        this(ownDeviceId, syncImages, null, null, null);
    }

    public synchronized void setOnline(boolean value) {
        online = value;
    }

    public synchronized void setSyncImages(boolean value) {
        syncImages = value;
    }

    /** Returns a monotonically increasing local timestamp for catch-up sends. */
    public synchronized long nextTimestamp() {
        long ts = Math.max(clock.nowMs(), lastTs + 1);
        lastTs = ts;
        return ts;
    }

    /** Rule 1: a clip must not go back to the device that made it. */
    public static boolean mayForwardTo(String origin, String peerDeviceId) {
        return origin != null && !origin.equals(peerDeviceId);
    }

    /**
     * Sets what the local clipboard holds now, without sending it. Call it at start and when the
     * connection starts, so that old clips are not sent.
     */
    public synchronized void seedLocal(String contentHash, String pixelHash) {
        lastContentHash = contentHash;
        lastPixelHash = pixelHash;
        clearWritten();
    }

    /** A text copy on this device. Applies the empty-text and size rules, then hashes the text. */
    public synchronized LocalDecision onLocalText(String text) {
        if (text == null || text.isEmpty()) {
            return LocalDecision.skip("empty text");
        }
        if (!TextClip.isSendable(text)) {
            return LocalDecision.skip("text too large");
        }
        return onLocalChange(Kind.TEXT, Hashes.sha256Hex(text), null);
    }

    /**
     * A change of the local clipboard.
     *
     * @param contentHash hash of the content as it is sent (SHA-256 of the UTF-8 text, or of the
     *     encoded image). Can be null for an image when the glue has only the pixel hash.
     * @param pixelHash for an image: hash of the decoded pixels. Otherwise null.
     */
    public synchronized LocalDecision onLocalChange(Kind kind, String contentHash, String pixelHash) {
        if (contentHash == null && pixelHash == null) {
            return skipLocal("no hash");
        }
        if ((contentHash != null && !Hashes.isValidHash(contentHash))
                || (pixelHash != null && !Hashes.isValidHash(pixelHash))) {
            return skipLocal("bad hash");
        }
        long now = clock.nowMs();

        // Rule 3: the event of our own write.
        if (!writtenHashes.isEmpty()) {
            boolean windowOpen = now < writtenUntilMs;
            boolean matches = (contentHash != null && writtenHashes.contains(contentHash))
                    || (pixelHash != null && writtenHashes.contains(pixelHash));
            if (windowOpen && matches) {
                return skipLocal("echo of own write");
            }
            clearWritten(); // A different clip, or the window has ended.
        }

        // Rule 4: the same content as the last clip.
        boolean sameContent = contentHash != null && contentHash.equals(lastContentHash);
        boolean samePixels = pixelHash != null && pixelHash.equals(lastPixelHash);
        if (sameContent || samePixels) {
            return skipLocal("same as last clip");
        }

        // From here the clipboard holds a new clip. Remember it even if we do not send it,
        // so that it is not sent later by mistake.
        lastContentHash = contentHash;
        lastPixelHash = pixelHash;

        if (kind == Kind.IMAGE && !syncImages) {
            return skipLocal("image sync disabled");
        }
        if (!online) {
            return skipLocal("offline");
        }

        String id = ids.newId();
        rememberId(id);
        long ts = Math.max(now, lastTs + 1);
        lastTs = ts;
        log.debug("local clip: send " + kind + " hash=" + Hashes.prefix8(contentHash != null
                ? contentHash : pixelHash));
        return LocalDecision.send(id, ts, ownDeviceId);
    }

    /** A clip arrived from the peer. Decide if the glue must write it to the clipboard. */
    public synchronized RemoteDecision onRemoteClip(String id, String origin, String hash, Kind kind) {
        if (!TextClip.isValidClipId(id)) {
            return skipRemote("bad id");
        }
        if (!TextClip.isValidDeviceId(origin)) {
            return skipRemote("bad origin");
        }
        if (!Hashes.isValidHash(hash)) {
            return skipRemote("bad hash");
        }
        if (origin.equals(ownDeviceId)) {
            return skipRemote("own origin");
        }
        // Rule 2: ignore an id that we have seen.
        if (seenIds.contains(id)) {
            return skipRemote("duplicate id");
        }
        rememberId(id);
        if (kind == Kind.IMAGE && !syncImages) {
            return skipRemote("image sync disabled");
        }
        if (hash.equals(lastContentHash)) {
            return skipRemote("same as last clip");
        }
        log.debug("remote clip: apply " + kind + " hash=" + Hashes.prefix8(hash));
        return RemoteDecision.apply();
    }

    /**
     * Call this after the glue has written a remote clip to the clipboard.
     *
     * @param contentHash the {@code hash} of the remote clip, as it came in the frame
     * @param pixelHash for an image: hash of the decoded pixels that the glue wrote, or that it
     *     reads back from the clipboard. Otherwise null.
     */
    public synchronized void markApplied(Kind kind, String contentHash, String pixelHash) {
        lastContentHash = contentHash;
        lastPixelHash = pixelHash;
        clearWritten();
        if (contentHash != null) {
            writtenHashes.add(contentHash);
        }
        if (pixelHash != null) {
            writtenHashes.add(pixelHash);
        }
        writtenUntilMs = clock.nowMs() + ECHO_WINDOW_MS;
        log.debug("applied remote " + kind + " hash=" + Hashes.prefix8(contentHash));
    }

    /**
     * Adds one more hash to the memory of the last write. Use it when the clipboard returns the
     * clip in another form, for example a re-encoded image that has a different content hash.
     */
    public synchronized void addWrittenAlias(String hash) {
        if (hash != null && Hashes.isValidHash(hash) && !writtenHashes.isEmpty()) {
            writtenHashes.add(hash);
        }
    }

    private void clearWritten() {
        writtenHashes.clear();
        writtenUntilMs = 0L;
    }

    private void rememberId(String id) {
        if (seenIds.contains(id)) {
            return;
        }
        if (seenOrder.size() >= SEEN_ID_CAPACITY) {
            seenIds.remove(seenOrder.pollFirst());
        }
        seenOrder.addLast(id);
        seenIds.add(id);
    }

    private LocalDecision skipLocal(String reason) {
        log.debug("local clip: skip (" + reason + ")");
        return LocalDecision.skip(reason);
    }

    private RemoteDecision skipRemote(String reason) {
        log.debug("remote clip: skip (" + reason + ")");
        return RemoteDecision.skip(reason);
    }
}
