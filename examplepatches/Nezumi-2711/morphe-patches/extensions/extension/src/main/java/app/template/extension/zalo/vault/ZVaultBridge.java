package app.template.extension.zalo.vault;

/**
 * Typed access to Zalo's obfuscated chat-message classes. Every body here is a placeholder: the
 * ZVault patch replaces each one with smali that uses the members it resolved from fingerprints
 * (message class, download request, rolled checks, message cache, group cache), so no reflection
 * on obfuscated names is needed at runtime. A placeholder that survives means the patch did not
 * run; callers treat the default answers as "unknown" and do nothing.
 *
 * <p>All methods may throw (ClassCastException, NullPointerException, anything Zalo throws);
 * callers wrap them.
 */
public final class ZVaultBridge {
    private ZVaultBridge() { }

    /** {@code message.messageId} (com.zing.zalo.data.entity.chat.message.MessageId). */
    public static Object messageId(Object message) {
        return null;
    }

    /** Zalo's message type: 3/4 photo, 6 voice, 19 video, 22 file. */
    public static int mediaType(Object message) {
        return -1;
    }

    /** Server timestamp of the message, millis. */
    public static long timestamp(Object message) {
        return 0;
    }

    /** The local path the chat download writes and checks ({@code S0(Boolean.TRUE)}). */
    public static String downloadPath(Object message) {
        return null;
    }

    /** The persisted local path of a downloaded file (the field the video player reads). */
    public static String savedPath(Object message) {
        return null;
    }

    /** True while Zalo is downloading this message's media. */
    public static boolean isDownloading(Object message) {
        return false;
    }

    /** Zalo's time-based rolled test for a message ({@code m34.k}). */
    public static boolean rolledByAge(Object message) {
        return false;
    }

    /** Zalo's time-based rolled test on its request object ({@code m34.l(od7)}). */
    public static boolean rolledByAgeRequest(Object request) {
        return false;
    }

    /** Starts Zalo's own download of the media as an AUTO_DOWNLOAD request. */
    public static void startDownload(Object message) {
    }

    /** Re-runs the non-video download dispatch with the caller's request. */
    public static void redispatch(Object message, Object request, boolean flag) {
    }

    /** Re-runs the video (ZMedia) download dispatch with the caller's request. */
    public static void redispatchVideo(Object message, Object request, boolean flag) {
    }

    /** Zalo's video-download success path, fed with a restored file (cache hit). */
    public static void videoRestored(Object message, String path) {
    }

    /** The request's mode enum (VISIBLE, AUTO_DOWNLOAD, DOWNLOAD_TO_FORWARD_ZCLOUD, ...). */
    public static Object requestMode(Object request) {
        return null;
    }

    /** Message by id from Zalo's cache or database; null when unknown. Blocking. */
    public static Object loadMessage(Object messageId) {
        return null;
    }

    /** {clientMsgId, globalMsgId, ownerId, senderId}. */
    public static String[] messageIdParts(Object messageId) {
        return null;
    }

    public static Object newMessageId(String clientMsgId, String globalMsgId, String ownerId, String senderId) {
        return null;
    }

    /** The message a chat row currently shows ({@code if4.getMessage()}). */
    public static Object rowMessage(Object row) {
        return null;
    }

    /** Zalo's play source for a chat video ({@code v9g.T(message)}): local file if saved, else the URL. */
    public static Object playSource(Object message) {
        return null;
    }

    /** Opens the chat media viewer for a row ({@code mm4.S(delegate, row, source)}), main thread only. */
    public static void openMedia(Object delegate, Object row, Object source) {
    }

    /** The local path or URL a play source plays ({@code m5s.a}). */
    public static String sourcePath(Object source) {
        return null;
    }

    /** The video model a ZVideoView plays ({@code ZVideoView.getVideo()}, a {@code phu}); may be null. */
    public static Object videoOf(Object view) {
        return null;
    }

    /** Video model id ({@code phu.a}); the clientMsgId for chat videos. */
    public static String videoId(Object video) {
        return null;
    }

    /** Video model uri ({@code phu.c}): local path or URL. */
    public static String videoUri(Object video) {
        return null;
    }

    /** Video model type ({@code phu.h}); 9 for chat videos. */
    public static int videoType(Object video) {
        return -1;
    }

    /** Video model uid ({@code phu.n}): owner or sender id of a chat video. */
    public static String videoUid(Object video) {
        return null;
    }

    /** Points a video model at another source: {@code phu.c = uri}, {@code phu.d = hlsUrl}. */
    public static void setVideoUri(Object video, String uri, String hlsUrl) {
    }

    /** Opens a ZVideoView's current video again ({@code ZVideoView.n(seekMs)}), main thread only. */
    public static void openVideo(Object view, int seekMs) {
    }

    /** The ZVideoView of a media-viewer video page holder ({@code j1g.D.a}). */
    public static Object viewerPageView(Object holder) {
        return null;
    }

    /** MessageId of a media-viewer page ({@code k1g.a.z}). */
    public static Object pageMessageId(Object page) {
        return null;
    }

    /** Cached message of a media-viewer page ({@code k1g.a.P}); often null. */
    public static Object pageMessage(Object page) {
        return null;
    }

    /**
     * Zalo's stored rolled threshold in days for a preference key such as
     * {@code "ROLLED_MEDIA_THRESHOLD_${UserID}"} ({@code cfj.t(fallback, lrn.d(key), true)}).
     */
    public static int rolledThresholdDays(String key, int fallback) {
        return fallback;
    }

    /** Member count of a group conversation, or -1 when the group is not known. May hit SQLite. */
    public static int groupMemberCount(String ownerId) {
        return -1;
    }

    /** Name of a group conversation ({@code group_<id>}), or null when the group is not known. May hit SQLite. */
    public static String groupName(String ownerId) {
        return null;
    }

    // ==================== chat database (backfill) ====================

    /**
     * True when Zalo's chat database is open for the logged-in account ({@code wv6.b().S()}); opens it
     * first when logged in but not opened yet. Native I/O: never on the main thread.
     */
    public static boolean chatReady() {
        return false;
    }

    /** The logged-in account's uid ({@code CoreUtility.i}); empty when logged out. */
    public static String currentUid() {
        return null;
    }

    /**
     * Every conversation of the logged-in account ({@code yv6.r()}) as Zalo pairs; read them with
     * {@link #threadId} and {@link #threadGroupFlag}. Empty when the chat database is not open.
     */
    public static java.util.List<?> listThreads() {
        return null;
    }

    /** Conversation id (an Integer) of a {@link #listThreads} pair. */
    public static Object threadId(Object pair) {
        return null;
    }

    /** Group flag (an Integer, 1 for groups) of a {@link #listThreads} pair. */
    public static Object threadGroupFlag(Object pair) {
        return null;
    }

    /**
     * Messages of {@code owner} ({@code <uid>} or {@code group_<id>}, never null) of the given types
     * with a database timestamp (millis) above {@code sinceTs}, oldest rowid first, {@code limit} rows
     * from row {@code offset} ({@code yv6.D}). Empty when nothing matches or the database is not open.
     */
    public static java.util.List<?> messagesSince(String owner, int offset, int limit, long[] types, long sinceTs) {
        return null;
    }
}
