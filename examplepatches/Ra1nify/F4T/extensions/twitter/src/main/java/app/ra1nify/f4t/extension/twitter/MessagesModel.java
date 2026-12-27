package app.ra1nify.f4t.extension.twitter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Data models and in-memory store for Harpy-styled Direct Messages (DM).
 *
 * Fed by {@link DmStore} (reading host XChat dmv2 SQLite + CBOR attachments) and
 * live-updated via {@link XChatBridge} write hooks and optimistic sends.
 */
public final class MessagesModel {

    interface Listener {
        void onConversationsChanged(List<Conversation> conversations);

        /** DmStore load/open failure; reason is a short non-secret code. */
        default void onLoadError(String reason) {
        }
    }

    public static final class Attachment {
        static final int KIND_MEDIA = 1;
        static final int KIND_LINK_CARD = 2;
        static final int KIND_POST = 3;

        int kind;
        String attachmentId = "";
        String mediaType = "";
        String mediaHashKey = "";
        String url = "";
        String previewUrl = "";
        String localPath = "";
        String title = "";
        String hostname = "";
        String filename = "";
        long fileSize;
        long durationMs;
        long postId;

        boolean isVideo() {
            return "Video".equalsIgnoreCase(mediaType);
        }

        boolean isGif() {
            return "Gif".equalsIgnoreCase(mediaType) || "GifAsVideo".equalsIgnoreCase(mediaType);
        }

        boolean isAudio() {
            return "Audio".equalsIgnoreCase(mediaType);
        }
    }

    public static final class Conversation {
        String conversationId = "";
        String peerUserId = "";
        String title = "";
        String handle = "";
        String avatarUrl = "";
        String lastMessage = "";
        long lastTimestampMs;
        long latestSequence;
        boolean unread;
        boolean isRequest;
        boolean isGroup;
        boolean archived;
        final List<Message> messages = new ArrayList<>();

        TweetModel toSeedTweet() {
            TweetModel seed = new TweetModel();
            seed.authorName = title;
            seed.authorHandle = handle;
            seed.avatarUrl = avatarUrl;
            return seed;
        }
    }

    public static final class Message {
        static final int ENTRY_MESSAGE = 0;
        static final int ENTRY_CALL_STARTED = 1;
        static final int ENTRY_CALL_ENDED = 2;
        static final int ENTRY_CALL_MISSED = 3;

        String id = "";
        long sequenceNumber;
        int entryKind;
        long senderId;
        String senderName = "";
        String senderHandle = "";
        String text = "";
        String mediaUrl = "";
        long timestampMs;
        boolean outgoing;
        boolean pending;
        String status = "";
        long conversationKeyVersion;
        int contentsEncryptionVersion;
        boolean callAudioOnly;
        long callDurationSeconds;
        String callBroadcastId = "";
        String replyToText = "";
        String replyToSender = "";
        final List<Attachment> attachments = new ArrayList<>();
        final List<String> reactions = new ArrayList<>();

        boolean isCallEntry() {
            return entryKind == ENTRY_CALL_STARTED
                    || entryKind == ENTRY_CALL_ENDED
                    || entryKind == ENTRY_CALL_MISSED;
        }
    }

    /** Read-only XChat key backup / PIN / verification status snapshot (never holds secrets). */
    public static final class SecurityStatus {
        public boolean hasLocalKeypair;
        public long latestLocalKeyVersion;
        public final List<Long> localKeypairVersions = new ArrayList<>();
        public int blockedConversationCount;
        public final List<Long> blockedByVersions = new ArrayList<>();
        public int verifiedPeerCount;
        public boolean hasKeyMaterial;
        public int encryptedConversationCount;
        public String hostBackupState = "";
        public boolean hostBridgeAvailable;

        /** True when XChat has ever been used on this account (keys or encrypted conversations). */
        public boolean hasXchatData() {
            return hasLocalKeypair || hasKeyMaterial || blockedConversationCount > 0
                    || encryptedConversationCount > 0;
        }
    }

    /** Result of a host Juicebox PIN / recovery-code unlock attempt. */
    public static final class KeyRecoveryResult {
        public static final String OK = "OK";
        public static final String INVALID_PIN = "InvalidPin";
        public static final String NOT_REGISTERED = "NotRegistered";
        public static final String INVALID_AUTH = "InvalidAuth";
        public static final String UPGRADE_REQUIRED = "UpgradeRequired";
        public static final String ASSERTION = "Assertion";
        public static final String TRANSIENT = "Transient";
        public static final String RATE_LIMIT_EXCEEDED = "RateLimitExceeded";
        public static final String KEY_RECONSTRUCTION_FAILURE = "KeyReconstructionFailure";
        public static final String NO_JUICEBOX_TOKENS = "NoJuiceboxTokens";
        public static final String UNAVAILABLE = "Unavailable";

        public boolean success;
        public String reason = "";
        public int guessesRemaining = -1;
        public String message = "";
    }

    /** Safety number blocks (12 x 5 digits, exact X cg.d output) + host verified flag. */
    public static final class SafetyNumberResult {
        public String peerUserId = "";
        public boolean verified;
        public final List<String> blocks = new ArrayList<>();
        public long myKeyVersion;
        public long peerKeyVersion;
        public String source = "";
    }

    private static final List<Conversation> CONVERSATIONS = new ArrayList<>();
    private static final List<Listener> LISTENERS = new ArrayList<>();

    private MessagesModel() {
    }

    static List<Conversation> getConversations() {
        List<Conversation> copy;
        synchronized (MessagesModel.class) {
            copy = copyConversationsSnapshot(CONVERSATIONS);
        }
        sortByRecent(copy);
        return Collections.unmodifiableList(copy);
    }

    private static List<Conversation> copyConversationsSnapshot(List<Conversation> source) {
        List<Conversation> copy = new ArrayList<>(source.size());
        for (Conversation src : source) {
            if (src == null) continue;
            Conversation c = new Conversation();
            c.conversationId = src.conversationId;
            c.peerUserId = src.peerUserId;
            c.title = src.title;
            c.handle = src.handle;
            c.avatarUrl = src.avatarUrl;
            c.lastMessage = src.lastMessage;
            c.lastTimestampMs = src.lastTimestampMs;
            c.latestSequence = src.latestSequence;
            c.unread = src.unread;
            c.isRequest = src.isRequest;
            c.isGroup = src.isGroup;
            c.archived = src.archived;
            c.messages.addAll(src.messages);
            copy.add(c);
        }
        return copy;
    }

    /** Newest activity first; stable for equal timestamps. */
    static void sortByRecent(List<Conversation> list) {
        if (list == null || list.size() < 2) return;
        Collections.sort(list, new java.util.Comparator<Conversation>() {
            @Override
            public int compare(Conversation a, Conversation b) {
                return Long.compare(b.lastTimestampMs, a.lastTimestampMs);
            }
        });
    }

    /** Marks a conversation read locally, persists the read sequence, and notifies XChat server. */
    static void markRead(String conversationId) {
        if (conversationId == null || conversationId.isEmpty()) return;
        long readSequence = 0L;
        boolean changed = false;
        synchronized (MessagesModel.class) {
            for (Conversation c : CONVERSATIONS) {
                if (conversationId.equals(c.conversationId)) {
                    if (c.unread) {
                        c.unread = false;
                        changed = true;
                    }
                    if (c.latestSequence > readSequence) readSequence = c.latestSequence;
                }
            }
            if (readSequence > 0L) {
                persistReadSequence(conversationId, readSequence);
            }
        }
        if (readSequence > 0L
                && app.ra1nify.f4t.extension.twitter.backend.HarpyBackend.isInstalled()) {
            app.ra1nify.f4t.extension.twitter.backend.HarpyBackend.get().dm()
                    .markRead(conversationId, readSequence);
        }
        if (changed) notifyListeners();
    }

    /** Appends an optimistic outgoing message immediately while XChat encrypts & uploads it. */
    static void appendOptimisticMessage(String conversationId, Message msg) {
        if (conversationId == null || conversationId.isEmpty() || msg == null) return;
        synchronized (MessagesModel.class) {
            Conversation target = null;
            for (Conversation c : CONVERSATIONS) {
                if (conversationId.equals(c.conversationId)) {
                    target = c;
                    break;
                }
            }
            if (target == null) return;
            target.messages.add(msg);
            if (!msg.text.isEmpty()) {
                target.lastMessage = msg.text;
            } else if (!msg.attachments.isEmpty()) {
                target.lastMessage = "[media]";
            }
            target.lastTimestampMs = Math.max(target.lastTimestampMs, msg.timestampMs);
            target.unread = false;
        }
        notifyListeners();
    }

    /** Finds an existing conversation by ID or inserts a new seed conversation for 1:1 DM. */
    static Conversation ensureConversation(Conversation seed) {
        if (seed == null || seed.conversationId == null || seed.conversationId.isEmpty()) {
            return seed;
        }
        synchronized (MessagesModel.class) {
            for (Conversation existing : CONVERSATIONS) {
                if (seed.conversationId.equals(existing.conversationId)) {
                    return existing;
                }
            }
            CONVERSATIONS.add(0, seed);
        }
        notifyListeners();
        return seed;
    }

    static void addListener(Listener listener) {
        if (listener == null) return;
        List<Conversation> snapshot;
        synchronized (MessagesModel.class) {
            if (!LISTENERS.contains(listener)) LISTENERS.add(listener);
            snapshot = copyConversationsSnapshot(CONVERSATIONS);
        }
        if (!snapshot.isEmpty()) {
            sortByRecent(snapshot);
            listener.onConversationsChanged(Collections.unmodifiableList(snapshot));
        }
    }

    static synchronized void removeListener(Listener listener) {
        LISTENERS.remove(listener);
    }

    private static void persistReadSequence(String conversationId, long sequence) {
        try {
            android.content.Context context = HarpyAccount.getAppContext();
            if (context == null) return;
            android.content.SharedPreferences prefs = context.getSharedPreferences(
                    "f4t_harpy", android.content.Context.MODE_PRIVATE);
            String scope = HarpyAccount.activeScopeKey(context);
            String key = "dmReadSeq_" + scope + "_" + conversationId;
            if (sequence > prefs.getLong(key, 0L)) {
                prefs.edit().putLong(key, sequence).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    /** Drops all cached conversations (account switch); listeners re-render empty. */
    static void clearConversations() {
        synchronized (MessagesModel.class) {
            CONVERSATIONS.clear();
        }
        notifyListeners();
    }

    /** Publishes refreshed conversations from DmStore and notifies all UI listeners. */
    static void submitConversations(List<Conversation> next) {
        List<Conversation> copy = next != null
                ? new ArrayList<>(next) : new ArrayList<Conversation>();
        long now = System.currentTimeMillis();
        synchronized (MessagesModel.class) {
            mergeRecentPendingMessages(copy, CONVERSATIONS, now);
            sortByRecent(copy);
            CONVERSATIONS.clear();
            CONVERSATIONS.addAll(copy);
        }
        notifyListeners();
    }

    /** Publishes a DM load failure to listeners without clearing current conversations. */
    static void submitLoadError(String reason) {
        List<Listener> listeners;
        synchronized (MessagesModel.class) {
            listeners = new ArrayList<>(LISTENERS);
        }
        for (Listener l : listeners) {
            try {
                l.onLoadError(reason);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void mergeRecentPendingMessages(
            List<Conversation> next, List<Conversation> previous, long nowMs) {
        if (next.isEmpty() || previous.isEmpty()) return;
        for (Conversation prevConv : previous) {
            if (prevConv == null || prevConv.conversationId.isEmpty() || prevConv.messages.isEmpty()) {
                continue;
            }
            Conversation nextConv = null;
            for (Conversation c : next) {
                if (c != null && prevConv.conversationId.equals(c.conversationId)) {
                    nextConv = c;
                    break;
                }
            }
            if (nextConv == null) continue;
            for (Message pm : prevConv.messages) {
                if (pm == null || !pm.outgoing || !pm.pending) continue;
                if (nowMs - pm.timestampMs > 30_000L) continue;
                if (!containsEquivalentOutgoing(nextConv.messages, pm)) {
                    nextConv.messages.add(pm);
                    if (!pm.text.isEmpty()) {
                        nextConv.lastMessage = pm.text;
                    }
                    nextConv.lastTimestampMs = Math.max(nextConv.lastTimestampMs, pm.timestampMs);
                }
            }
        }
    }

    private static boolean containsEquivalentOutgoing(List<Message> msgs, Message pending) {
        for (Message m : msgs) {
            if (m == null || !m.outgoing) continue;
            if (!pending.id.isEmpty() && pending.id.equals(m.id)) return true;
            if (Math.abs(m.timestampMs - pending.timestampMs) >= 120_000L) continue;
            if (!pending.text.isEmpty() && pending.text.equals(m.text)) {
                return true;
            }
            if (pending.text.isEmpty() && m.text.isEmpty()
                    && !pending.attachments.isEmpty() && !m.attachments.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static void notifyListeners() {
        List<Listener> listeners;
        List<Conversation> snapshot;
        synchronized (MessagesModel.class) {
            listeners = new ArrayList<>(LISTENERS);
            snapshot = copyConversationsSnapshot(CONVERSATIONS);
        }
        sortByRecent(snapshot);
        List<Conversation> unmodifiable = Collections.unmodifiableList(snapshot);
        for (Listener l : listeners) {
            try {
                l.onConversationsChanged(unmodifiable);
            } catch (Throwable ignored) {
            }
        }
    }
}
