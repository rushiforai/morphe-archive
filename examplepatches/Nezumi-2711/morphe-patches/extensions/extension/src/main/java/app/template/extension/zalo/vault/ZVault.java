package app.template.extension.zalo.vault;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.Toast;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Hook entry points of the ZVault patch. Every method is called from Zalo bytecode, returns fast,
 * never throws, and does nothing (keeps Zalo's own behaviour) while ZVault is off or not set up.
 *
 * <p>Restore path: Zalo decides a chat media is "rolled" (deleted on its server) by age
 * ({@link #suppressRolled}) or by a server error ({@link #suppressServerRolled}). For media in the
 * vault both answer "not rolled", so Zalo keeps offering the download; the download dispatchers
 * ({@link #interceptDownload}, {@link #interceptVideoDownload}) then fetch the file from the vault,
 * write it to the exact local path Zalo expects and let Zalo's own code show it.
 */
public final class ZVault {
    private ZVault() { }

    private static final String TAG = VaultServices.TAG;
    private static final int ERROR_ROLLED = 2510077;
    private static final int ERROR_ROLLED_ALT = 1505404;
    private static final int HTTP_NOT_FOUND = 404;
    /** A HEAD miss is trusted this long before the vault is asked again. */
    private static final long MISS_TTL_MS = 24L * 60 * 60 * 1000;

    /** Failed video restores, by key: not retried on every bind or open. */
    private static final Map<String, Long> RECENT_FAILED = new ConcurrentHashMap<>();
    private static final long RETRY_AFTER_FAILURE_MS = 60_000L;

    /** ZMedia's video type for chat videos ({@code v4v.h}). */
    private static final int CHAT_VIDEO = 9;
    /** Chat videos seen bound to a message: clientMsgId -> {MessageId, message or null}. */
    private static final int VIDEO_REGISTRY_SIZE = 512;
    private static final Map<String, Object[]> VIDEO_MESSAGES = Collections.synchronizedMap(
        new LinkedHashMap<String, Object[]>(64, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Object[]> eldest) {
                return size() > VIDEO_REGISTRY_SIZE;
            }
        });
    /** Video views that skipped an open while their video was restored, by key (guarded by itself). */
    private static final Map<String, List<WeakReference<View>>> WAITING = new HashMap<>();
    private static final long REOPEN_DELAY_MS = 600;
    /** Video views of the media viewer: only there the user sees a toast (inline rows stay quiet). */
    private static final Map<View, Boolean> VIEWER_VIEWS = Collections.synchronizedMap(new WeakHashMap<>());
    /** Videos the vault does not have: the next open of the view streams it as without ZVault. */
    private static final Set<String> OPEN_PASSTHROUGH = Collections.newSetFromMap(new ConcurrentHashMap<>());
    /** Restores the user was already told about. */
    private static final Set<String> ANNOUNCED = Collections.newSetFromMap(new ConcurrentHashMap<>());

    /** Set while ZVault itself asks Zalo's rolled test, so the hook returns Zalo's real answer. */
    private static final ThreadLocal<boolean[]> RAW = new ThreadLocal<boolean[]>() {
        @Override
        protected boolean[] initialValue() {
            return new boolean[1];
        }
    };

    /** Chat media of one message, read through {@link ZVaultBridge}. */
    static final class Media {
        String cid;
        String gid;
        String owner;
        String sender;
        int type;
        long timestamp;

        String key() {
            return VaultServices.key(owner, gid);
        }
    }

    static boolean isMediaType(int type) {
        return type == 3 || type == 4 || type == 6 || type == 19 || type == 22;
    }

    static Media describe(Object message) {
        if (message == null) return null;
        String[] parts = ZVaultBridge.messageIdParts(ZVaultBridge.messageId(message));
        if (parts == null || parts.length != 4) return null;
        Media media = new Media();
        media.cid = parts[0];
        media.gid = parts[1];
        media.owner = parts[2];
        media.sender = parts[3];
        if (media.gid == null || media.gid.isEmpty() || "0".equals(media.gid) || media.owner == null
                || media.owner.isEmpty()) {
            return null;
        }
        media.type = ZVaultBridge.mediaType(message);
        media.timestamp = ZVaultBridge.timestamp(message);
        return media;
    }

    // ==================== hook health ====================

    /** Last time a hook failed to link in this process; 0 when none did. */
    private static volatile long lastHookFailure;
    /** {@link VaultConfig#HOOK_FAILING_SINCE} is known to be set: skips the preference read on hot paths. */
    private static volatile boolean hookFailureSaved;
    /** The bridge failed to link this session (e.g. the system verifier rejected ZVaultBridge). */
    private static volatile boolean bridgeBroken;

    /**
     * Every hook's catch: logs the failure once. A {@link LinkageError} (e.g. the system verifier
     * rejected ZVaultBridge) breaks every hook, so it also records when hooks started failing: media
     * is only queued from these hooks, so a later start backfills what arrived meanwhile
     * ({@link VaultBackfill}). Any other failure is one odd message and is only logged.
     */
    private static void hookFailed(String message, Throwable failure) {
        NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, message, failure);
        if (!(failure instanceof LinkageError)) return;
        bridgeBroken = true;
        long now = System.currentTimeMillis();
        lastHookFailure = now;
        if (hookFailureSaved) return;
        try {
            Context context = VaultServices.context();
            if (context == null) return;
            SharedPreferences prefs = VaultConfig.prefs(context);
            if (prefs.getLong(VaultConfig.HOOK_FAILING_SINCE, 0) == 0) {
                prefs.edit().putLong(VaultConfig.HOOK_FAILING_SINCE, now).apply();
            }
            hookFailureSaved = true;
        } catch (RuntimeException ignored) {
            // Called from a failing hook: nothing more to do.
        }
    }

    static long lastHookFailure() {
        return lastHookFailure;
    }

    static boolean bridgeBroken() {
        return bridgeBroken;
    }

    /** A bridge call outside the hooks failed to link (the backfill); shown in the status line. */
    static void bridgeFailed() {
        bridgeBroken = true;
    }

    /** The backfill cleared {@link VaultConfig#HOOK_FAILING_SINCE}: the next failure records it again. */
    static void hookFailureCleared() {
        hookFailureSaved = false;
    }

    // ==================== startup ====================

    /** {@code MainApplication.attachBaseContext}, after the super call. */
    public static void install(Context context) {
        try {
            VaultServices.install(context);
            if (VaultServices.isMainProcess()) VaultWorker.scheduleStart();
        } catch (RuntimeException | LinkageError failure) {
            hookFailed("install failed", failure);
        }
    }

    // ==================== backup side ====================

    /** Every message Zalo stores from the network (online, offline, push); enqueues eligible media. */
    public static void onIncomingMessage(Object message) {
        try {
            if (!VaultServices.active()) return;
            Media media = describe(message);
            if (media == null || !isMediaType(media.type)) return;
            String self = ZaloEnv.currentAccount(Patch.CHAT_FILE_KEEPER);
            if (self != null && self.equals(media.sender)) return;
            VaultWorker.enqueue(media);
        } catch (RuntimeException | LinkageError failure) {
            hookFailed("incoming message hook failed", failure);
        }
    }

    /** Zalo has put the messages of its own backup back; ours then adds what is missing. */
    public static void onZaloRestored() {
        try {
            TextRestore.onZaloRestored();
        } catch (RuntimeException | LinkageError failure) {
            hookFailed("restore hook failed", failure);
        }
    }

    /** Zalo deletes one message from its database: by the user, a recall, or its own cleanup. */
    public static void onMessageDeleted(Object message) {
        try {
            String[] id = ZVaultBridge.messageIdParts(ZVaultBridge.messageId(message));
            if (id != null) TextBackup.onMessagesDeleted(id[2], Collections.singletonList(id));
        } catch (RuntimeException | LinkageError failure) {
            hookFailed("message delete hook failed", failure);
        }
    }

    /** Zalo deletes several messages of a conversation; {@code messageIds} are its MessageId objects. */
    public static void onMessagesDeleted(String owner, List<?> messageIds) {
        try {
            List<String[]> ids = new ArrayList<>();
            for (Object messageId : messageIds) ids.add(ZVaultBridge.messageIdParts(messageId));
            TextBackup.onMessagesDeleted(owner, ids);
        } catch (RuntimeException | LinkageError failure) {
            hookFailed("message delete hook failed", failure);
        }
    }

    /** Zalo deletes a whole conversation. */
    public static void onChatDeleted(String owner) {
        try {
            if (owner != null && !owner.isEmpty()) TextBackup.onChatDeleted(owner);
        } catch (RuntimeException | LinkageError failure) {
            hookFailed("conversation delete hook failed", failure);
        }
    }

    /** Zalo's media download tracker: a finished download makes the queued item ready to upload. */
    public static void onMediaEvent(Object message, Object event) {
        try {
            if (!VaultServices.active() || !(event instanceof Enum)) return;
            String name = ((Enum<?>) event).name();
            if (diag()) {
                Media seen = describe(message);
                NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "diag mediaEvent " + name + " type=" + (seen == null ? "?" : seen.type)
                    + " saved=" + ZVaultBridge.savedPath(message) + " via=" + caller());
            }
            if (!"NEW_DOWNLOAD".equals(name) && !"CACHE_DOWNLOAD".equals(name)) return;
            Media media = describe(message);
            if (media == null || !isMediaType(media.type)) return;
            String saved = ZVaultBridge.savedPath(message);
            VaultWorker.onDownloaded(media, saved);
        } catch (RuntimeException | LinkageError failure) {
            hookFailed("media event hook failed", failure);
        }
    }

    // ==================== rolled checks ====================

    /**
     * Start of Zalo's age-based rolled test ({@code a84.l}). True makes it answer "not rolled":
     * only for media recorded in the vault, and never while ZVault asks for the real answer.
     */
    public static boolean suppressRolled(Object request, Object messageId) {
        try {
            if (RAW.get()[0] || messageId == null || !VaultServices.active()) return false;
            String[] parts = ZVaultBridge.messageIdParts(messageId);
            if (parts == null || parts[1] == null || parts[2] == null) return false;
            if (!VaultServices.isVaulted(parts[2], parts[1])) return false;
            VaultServices.RESTORED_SEEN.put(VaultServices.key(parts[2], parts[1]), System.currentTimeMillis());
            return true;
        } catch (RuntimeException | LinkageError failure) {
            hookFailed("rolled hook failed", failure);
            return false;
        }
    }

    /** Whether the vault has a copy, so Zalo's large file rule of My Documents must not hide the file. */
    public static boolean isKept(Object message) {
        try {
            if (message == null || !VaultServices.active()) return false;
            Media media = describe(message);
            return media != null && isMediaType(media.type) && VaultServices.isVaulted(media.owner, media.gid);
        } catch (RuntimeException | LinkageError failure) {
            hookFailed("large file hook failed", failure);
            return false;
        }
    }

    /**
     * Replaces zCloud's own call of the age-based rolled test (ZaloPhoto album thumbnails), so
     * zCloud always sees Zalo's real answer and behaves exactly as without ZVault.
     */
    public static boolean rolledRaw(Object request) {
        boolean[] raw = RAW.get();
        boolean previous = raw[0];
        raw[0] = true;
        try {
            return ZVaultBridge.rolledByAgeRequest(request);
        } finally {
            raw[0] = previous;
        }
    }

    /** Zalo's real age-based answer for {@code message}; false when it cannot be asked. */
    static boolean rolledByAge(Object message) {
        boolean[] raw = RAW.get();
        boolean previous = raw[0];
        raw[0] = true;
        try {
            return ZVaultBridge.rolledByAge(message);
        } catch (RuntimeException | LinkageError failure) {
            hookFailed("rolled test unavailable", failure);
            return false;
        } finally {
            raw[0] = previous;
        }
    }

    /**
     * Start of Zalo's server-error rolled test ({@code h04.V(I)}). For vaulted media, a "deleted on
     * server" error is remembered and answered "not rolled", so Zalo retries the download and the
     * dispatch hook restores it from the vault instead of marking it expired.
     */
    public static boolean suppressServerRolled(Object message, int code) {
        try {
            if (code != ERROR_ROLLED && code != ERROR_ROLLED_ALT && code != HTTP_NOT_FOUND) return false;
            if (!VaultServices.active()) return false;
            Media media = describe(message);
            if (media == null || !isMediaType(media.type)) return false;
            if (VaultServices.isVaulted(media.owner, media.gid)) {
                VaultServices.SERVER_LOST.add(media.key());
                return true;
            }
            // Maybe backed up from another device: look it up for the next attempt.
            VaultRestore.lookUpLater(media);
            return false;
        } catch (RuntimeException | LinkageError failure) {
            hookFailed("server rolled hook failed", failure);
            return false;
        }
    }

    /** Backstop at the start of Zalo's "mark rolled" ({@code h04.V6}): skip it for vaulted media. */
    public static boolean keepUnrolled(Object message) {
        try {
            if (!VaultServices.active()) return false;
            Media media = describe(message);
            if (media == null || !isMediaType(media.type) || !VaultServices.isVaulted(media.owner, media.gid)) {
                return false;
            }
            // Zalo found it gone (e.g. the video viewer's CDN error): the next tap counts as lost.
            VaultServices.SERVER_LOST.add(media.key());
            return true;
        } catch (RuntimeException | LinkageError failure) {
            hookFailed("mark rolled hook failed", failure);
            return false;
        }
    }

    // ==================== restore side ====================

    /**
     * Zalo's non-video download dispatch ({@code h04.E6}), reached only when the local file is
     * missing and no download is running. True means ZVault took over: it restores {@code path}
     * from the vault in the background and then runs the dispatch again, which finds the file.
     */
    public static boolean interceptDownload(Object message, Object request, boolean flag, String path) {
        try {
            if (diag()) {
                Media seen = describe(message);
                NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "diag E6 mode=" + modeName(request) + " type="
                    + (seen == null ? "?" : seen.type) + " path=" + path + " via=" + caller());
            }
            Media media = restorable(message, request);
            if (media == null || path == null || path.isEmpty()) return false;
            String key = media.key();
            if (VaultServices.PASSTHROUGH.remove(key)) return false;
            if (VaultServices.RESTORING.contains(key)) return true;
            if (!isLost(media, message) || new File(path).exists()) return false;
            if (!mayBeInVault(media)) return false;
            boolean visible = "VISIBLE".equals(modeName(request));
            VaultServices.RESTORING.add(key);
            VaultRestore.restoreAsync(media, path, outcome -> {
                if (outcome == VaultRestore.Outcome.RESTORED) {
                    VaultServices.SERVER_LOST.remove(key);
                    ZVaultBridge.redispatch(message, request, flag);
                } else if (outcome == VaultRestore.Outcome.NOT_FOUND) {
                    VaultServices.PASSTHROUGH.add(key);
                    ZVaultBridge.redispatch(message, request, flag);
                } else if (visible) {
                    toastRestoreFailed();
                }
            });
            return true;
        } catch (RuntimeException | LinkageError failure) {
            hookFailed("download hook failed", failure);
            return false;
        }
    }

    /**
     * Start of Zalo's video download dispatch ({@code h04.D6}, ZMedia). Restores into the path the
     * player reads, then reports it through Zalo's own video-download success path.
     */
    public static boolean interceptVideoDownload(Object message, Object request, boolean flag) {
        try {
            if (diag()) {
                Media seen = describe(message);
                String saved = ZVaultBridge.savedPath(message);
                String dl = ZVaultBridge.downloadPath(message);
                NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "diag D6 mode=" + modeName(request) + " flag=" + flag
                    + " type=" + (seen == null ? "?" : seen.type) + " active=" + VaultServices.active()
                    + " lost=" + (seen != null && isLost(seen, message))
                    + " vaulted=" + (seen != null && VaultServices.isVaulted(seen.owner, seen.gid))
                    + " saved=" + saved + " dl=" + dl + " via=" + caller());
            }
            Media media = restorable(message, request);
            if (media == null) return false;
            String key = media.key();
            if (VaultServices.PASSTHROUGH.remove(key)) return false;
            if (VaultServices.RESTORING.contains(key)) return true;
            String saved = ZVaultBridge.savedPath(message);
            String target = saved != null && !saved.isEmpty() ? saved : ZVaultBridge.downloadPath(message);
            if (target == null || target.isEmpty() || new File(target).exists()) return false;
            if (!isLost(media, message) || !mayBeInVault(media)) return false;
            boolean visible = "VISIBLE".equals(modeName(request));
            VaultServices.RESTORING.add(key);
            restoreVideo(media, message, target, outcome -> {
                if (outcome == VaultRestore.Outcome.NOT_FOUND) {
                    VaultServices.PASSTHROUGH.add(key);
                    ZVaultBridge.redispatchVideo(message, request, flag);
                } else if (outcome == VaultRestore.Outcome.FAILED && visible) {
                    toastRestoreFailed();
                }
            });
            return true;
        } catch (RuntimeException | LinkageError failure) {
            hookFailed("video download hook failed", failure);
            return false;
        }
    }

    /**
     * Start of Zalo's "open chat media in the viewer" ({@code fr4.S}, UI thread, before the rolled
     * check). A chat video is streamed from Zalo's server without a download, so a lost video is
     * restored here first: true consumes the tap, the file is restored in the background into the
     * path the player prefers, and the viewer is opened again on the same row once it is there.
     */
    public static boolean interceptVideoOpen(Object delegate, Object row, Object source, Object message) {
        try {
            if (diag()) {
                Media seen = describe(message);
                NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "diag open type=" + (seen == null ? "?" : seen.type)
                    + " active=" + VaultServices.active()
                    + " lost=" + (seen != null && isLost(seen, message))
                    + " vaulted=" + (seen != null && VaultServices.isVaulted(seen.owner, seen.gid))
                    + " saved=" + ZVaultBridge.savedPath(message) + " via=" + caller());
            }
            if (message == null || !VaultServices.active()) return false;
            Media media = describe(message);
            if (media == null || media.type != 19) return false;
            rememberVideo(ZVaultBridge.messageId(message), message, "open");
            String key = media.key();
            if (VaultServices.PASSTHROUGH.remove(key)) return false;
            if (VaultServices.RESTORING.contains(key)) {
                // Inline autoplay may already be restoring this video: say so instead of ignoring the tap.
                ANNOUNCED.add(key);
                toastRestoring();
                return true;
            }
            String target = videoTarget(message);
            if (target == null || target.isEmpty()) return false;
            File file = new File(target);
            if (file.length() > 0) return false;
            if (!isLost(media, message) || !mayBeInVault(media)) return false;
            // An empty leftover would be kept by the restore and skipped by the player.
            if (file.exists()) file.delete();
            VaultServices.RESTORING.add(key);
            ANNOUNCED.add(key);
            toastRestoring();
            restoreVideo(media, message, target, outcome -> {
                if (outcome == VaultRestore.Outcome.RESTORED) {
                    Object shown = sameMessage(row, message);
                    if (shown == null) return;
                    ZVaultBridge.openMedia(delegate, row, ZVaultBridge.playSource(shown));
                } else if (outcome == VaultRestore.Outcome.NOT_FOUND) {
                    if (sameMessage(row, message) == null) return;
                    VaultServices.PASSTHROUGH.add(key);
                    ZVaultBridge.openMedia(delegate, row, source);
                } else {
                    toastRestoreFailed();
                }
            });
            return true;
        } catch (RuntimeException | LinkageError failure) {
            hookFailed("video open hook failed", failure);
            return false;
        }
    }

    /**
     * The media viewer prepares a video page ({@code fgg.b0(ggg)}, UI thread, "prepareVideo"). Records
     * the page's message for {@link #onVideoOpen} and marks the page's video view as a viewer view.
     */
    public static void onViewerPage(Object holder, Object page) {
        try {
            if (!VaultServices.active()) return;
            Object view = ZVaultBridge.viewerPageView(holder);
            if (view instanceof View) VIEWER_VIEWS.put((View) view, Boolean.TRUE);
            rememberVideo(ZVaultBridge.pageMessageId(page), ZVaultBridge.pageMessage(page), "viewer");
        } catch (RuntimeException | LinkageError failure) {
            hookFailed("viewer page hook failed", failure);
        }
    }

    /**
     * Records which message a chat video belongs to, keyed by its clientMsgId (the id ZMedia's video
     * model carries), so {@link #onVideoOpen} can find the message from the video view alone.
     */
    static void rememberVideo(Object messageId, Object message, String via) {
        if (messageId == null) return;
        String[] parts = ZVaultBridge.messageIdParts(messageId);
        if (diag()) {
            NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "diag remember via=" + via + " id=" + (parts == null ? null : parts[0])
                + " message=" + (message != null));
        }
        if (parts == null || parts.length != 4 || parts[0] == null || parts[0].isEmpty() || "0".equals(parts[0])) return;
        VIDEO_MESSAGES.put(parts[0], new Object[] {messageId, message});
    }

    /**
     * Start of ZMedia's "open video" ({@code ZVideoView.m()}): every chat player (viewer page, inline
     * autoplay, play button) turns the view's video model into a data source here. A chat video whose
     * file is on the device is pointed at that file; a lost one is restored first (true skips the
     * open) and the view opens again once the file is there.
     */
    public static boolean onVideoOpen(Object view) {
        try {
            if (!VaultServices.active()) return false;
            Object video = ZVaultBridge.videoOf(view);
            if (video == null || ZVaultBridge.videoType(video) != CHAT_VIDEO) return false;
            String id = ZVaultBridge.videoId(video);
            String uri = diag() ? ZVaultBridge.videoUri(video) : null;
            String[] decision = {"stock"};
            boolean skip = decideOpen(view, video, id, decision);
            if (diag()) {
                NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "diag videoOpen id=" + id + " uri="
                    + (uri == null ? null : uri.substring(0, Math.min(uri.length(), 48)))
                    + " viewer=" + isViewer(view) + " -> " + decision[0] + " via=" + caller());
            }
            return skip;
        } catch (RuntimeException | LinkageError failure) {
            hookFailed("video open hook failed", failure);
            return false;
        }
    }

    private static boolean decideOpen(Object view, Object video, String id, String[] decision) {
        Object[] entry = id == null ? null : VIDEO_MESSAGES.get(id);
        if (entry == null) {
            decision[0] = "unmapped";
            return false;
        }
        Object message = entry[1];
        if (message == null) {
            message = ZVaultBridge.loadMessage(entry[0]);
            if (message == null) {
                decision[0] = "no message";
                return false;
            }
            entry[1] = message;
        }
        Media media = describe(message);
        if (media == null || media.type != 19) {
            decision[0] = "not a video message";
            return false;
        }
        // clientMsgId is per sender; the model's uid is the owner or the sender of the same message.
        String uid = ZVaultBridge.videoUid(video);
        if (uid != null && !uid.isEmpty() && !uid.equals(media.owner) && !uid.equals(media.sender)) {
            decision[0] = "other conversation";
            return false;
        }
        String key = media.key();
        if (OPEN_PASSTHROUGH.remove(key)) {
            decision[0] = "passthrough";
            return false;
        }
        String target = videoTarget(message);
        if (target == null || target.isEmpty()) {
            decision[0] = "no local path";
            return false;
        }
        File file = new File(target);
        if (file.length() > 0) {
            ZVaultBridge.setVideoUri(video, target, "");
            decision[0] = "local";
            return false;
        }
        boolean viewer = isViewer(view);
        if (VaultServices.RESTORING.contains(key)) {
            waitFor(key, view);
            if (viewer && ANNOUNCED.add(key)) toastRestoring();
            decision[0] = "waiting";
            return true;
        }
        Long failedAt = RECENT_FAILED.get(key);
        if (failedAt != null && System.currentTimeMillis() - failedAt < RETRY_AFTER_FAILURE_MS) {
            decision[0] = "failed recently";
            return false;
        }
        if (!isLost(media, message) || !mayBeInVault(media)) {
            decision[0] = "not lost or not vaulted";
            return false;
        }
        if (!viewer && !autoRestoreAllowed()) {
            // An autoplaying row is not a request to watch: keep Zalo's own behaviour on mobile data.
            decision[0] = "inline on mobile data";
            return false;
        }
        waitFor(key, view);
        if (!VaultServices.RESTORING.add(key)) {
            decision[0] = "waiting";
            return true;
        }
        // An empty leftover would be kept by the restore and skipped by the player.
        if (file.exists()) file.delete();
        if (viewer) {
            ANNOUNCED.add(key);
            toastRestoring();
        }
        restoreVideo(media, message, target, outcome -> {
            if (outcome == VaultRestore.Outcome.FAILED && viewer) toastRestoreFailed();
        });
        decision[0] = "restoring";
        return true;
    }

    private static boolean isViewer(Object view) {
        return view instanceof View && VIEWER_VIEWS.containsKey(view);
    }

    private static void waitFor(String key, Object view) {
        if (!(view instanceof View)) return;
        synchronized (WAITING) {
            List<WeakReference<View>> views = WAITING.get(key);
            if (views == null) {
                views = new ArrayList<>(2);
                WAITING.put(key, views);
            }
            for (WeakReference<View> ref : views) {
                if (ref.get() == view) return;
            }
            views.add(new WeakReference<>((View) view));
        }
    }

    /**
     * Restores a chat video into [target]; on the main thread then reports it to Zalo, runs [after]
     * and opens every video view that skipped its open meanwhile (still showing the same video).
     */
    private static void restoreVideo(Media media, Object message, String target, VaultRestore.Callback after) {
        String key = media.key();
        VaultRestore.restoreAsync(media, target, outcome -> {
            ANNOUNCED.remove(key);
            try {
                if (outcome == VaultRestore.Outcome.RESTORED) {
                    VaultServices.SERVER_LOST.remove(key);
                    RECENT_FAILED.remove(key);
                    ZVaultBridge.videoRestored(message, target);
                } else if (outcome == VaultRestore.Outcome.FAILED) {
                    RECENT_FAILED.put(key, System.currentTimeMillis());
                }
                after.done(outcome);
            } finally {
                reopenWaiting(key, media.cid, target, outcome);
            }
        });
    }

    private static void reopenWaiting(String key, String id, String target, VaultRestore.Outcome outcome) {
        List<WeakReference<View>> views;
        synchronized (WAITING) {
            views = WAITING.remove(key);
        }
        if (views == null || outcome == VaultRestore.Outcome.FAILED) return;
        for (WeakReference<View> ref : views) {
            try {
                View view = ref.get();
                if (view == null || !view.isAttachedToWindow()) continue;
                Object video = ZVaultBridge.videoOf(view);
                if (video == null || id == null || !id.equals(ZVaultBridge.videoId(video))) continue;
                if (outcome == VaultRestore.Outcome.RESTORED) {
                    ZVaultBridge.setVideoUri(video, target, "");
                } else {
                    // Not in the vault: this one open streams it as without ZVault.
                    OPEN_PASSTHROUGH.add(key);
                }
                // Let the view finish tearing down the open it skipped (autoplay rows reset their
                // player around it) before opening again; an immediate reopen bails out early.
                view.postDelayed(() -> {
                    try {
                        if (!view.isAttachedToWindow()) return;
                        Object current = ZVaultBridge.videoOf(view);
                        if (current == null || !id.equals(ZVaultBridge.videoId(current))) return;
                        if (diag()) {
                            NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "diag reopen id=" + id + " outcome=" + outcome);
                        }
                        ZVaultBridge.openVideo(view, 0);
                    } catch (RuntimeException | LinkageError failure) {
                        hookFailed("video reopen failed", failure);
                    }
                }, REOPEN_DELAY_MS);
            } catch (RuntimeException | LinkageError failure) {
                hookFailed("video reopen failed", failure);
            }
        }
    }

    /**
     * An autoplaying chat video row picked its play source ({@code nl4.a}, task
     * "ChatRowVideoInline.setVideo", background thread). Always returns {@code source}: Zalo keeps
     * its own behaviour. The video is recorded for {@link #onVideoOpen}, and a lost one is restored
     * quietly so the file is ready when the row's player opens (it waits there if it opens first).
     */
    public static Object onInlineVideo(Object row, Object message, Object source) {
        try {
            if (diag()) {
                Media seen = describe(message);
                NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "diag inline type=" + (seen == null ? "?" : seen.type)
                    + " active=" + VaultServices.active()
                    + " lost=" + (seen != null && isLost(seen, message))
                    + " vaulted=" + (seen != null && VaultServices.isVaulted(seen.owner, seen.gid))
                    + " saved=" + (message == null ? null : ZVaultBridge.savedPath(message))
                    + " source=" + (source == null ? null : ZVaultBridge.sourcePath(source)) + " via=" + caller());
            }
            if (message == null || !VaultServices.active()) return source;
            Media media = describe(message);
            if (media == null || media.type != 19) return source;
            rememberVideo(ZVaultBridge.messageId(message), message, "inline");
            String key = media.key();
            if (VaultServices.RESTORING.contains(key)) return source;
            String target = videoTarget(message);
            if (target == null || target.isEmpty()) return source;
            File file = new File(target);
            if (file.length() > 0) return source;
            Long failedAt = RECENT_FAILED.get(key);
            if (failedAt != null && System.currentTimeMillis() - failedAt < RETRY_AFTER_FAILURE_MS) return source;
            if (!isLost(media, message) || !mayBeInVault(media)) return source;
            if (!autoRestoreAllowed()) return source;
            if (!VaultServices.RESTORING.add(key)) return source;
            if (file.exists()) file.delete();
            restoreVideo(media, message, target, outcome -> { });
            return source;
        } catch (RuntimeException | LinkageError failure) {
            hookFailed("inline video hook failed", failure);
            return source;
        }
    }

    /**
     * Restores nobody asked for (a row scrolled into view and autoplays) follow the Wi-Fi-only
     * setting; a tap or the media viewer always restores.
     */
    private static boolean autoRestoreAllowed() {
        Context context = VaultServices.context();
        return context != null && (!VaultConfig.wifiOnly(context) || VaultServices.onWifi(context));
    }

    /** Where a chat video's file lives: the saved path, else the download path (same as the open hook). */
    private static String videoTarget(Object message) {
        String saved = ZVaultBridge.savedPath(message);
        return saved != null && !saved.isEmpty() ? saved : ZVaultBridge.downloadPath(message);
    }

    /** The message [row] shows now if it is still [message] (rows are recycled), else null. */
    private static Object sameMessage(Object row, Object message) {
        Object shown = ZVaultBridge.rowMessage(row);
        if (shown == null) return null;
        if (shown == message) return shown;
        String[] now = ZVaultBridge.messageIdParts(ZVaultBridge.messageId(shown));
        String[] then = ZVaultBridge.messageIdParts(ZVaultBridge.messageId(message));
        return now != null && Arrays.equals(now, then) ? shown : null;
    }

    /** Media of a plain chat download request (tap or auto-download); null for zCloud, forward, send. */
    private static Media restorable(Object message, Object request) {
        if (!VaultServices.active()) return null;
        String mode = modeName(request);
        if (!"VISIBLE".equals(mode) && !"AUTO_DOWNLOAD".equals(mode)) return null;
        Media media = describe(message);
        return media != null && isMediaType(media.type) ? media : null;
    }

    private static String modeName(Object request) {
        Object mode = request == null ? null : ZVaultBridge.requestMode(request);
        return mode instanceof Enum ? ((Enum<?>) mode).name() : null;
    }

    /** Developer-mode diagnostics for the download hooks. */
    private static boolean diag() {
        Context context = VaultServices.context();
        return context != null && VaultConfig.devMode(context);
    }

    /** Short call chain above the hooked Zalo method, for diagnostics. */
    private static String caller() {
        StackTraceElement[] stack = new Throwable().getStackTrace();
        StringBuilder out = new StringBuilder();
        int shown = 0;
        for (int i = 3; i < stack.length && shown < 6; i++, shown++) {
            if (shown > 0) out.append(" < ");
            out.append(stack[i].getClassName()).append('.').append(stack[i].getMethodName());
        }
        return out.toString();
    }

    /** Zalo no longer has the file: rolled by age, a server error, or the developer simulation. */
    private static boolean isLost(Media media, Object message) {
        if (VaultServices.SERVER_LOST.contains(media.key())) return true;
        Context context = VaultServices.context();
        int minutes = context == null ? 0 : VaultConfig.simulateRolledMinutes(context);
        if (minutes > 0 && media.timestamp > 0
                && System.currentTimeMillis() - media.timestamp > minutes * 60_000L) {
            return true;
        }
        return rolledByAge(message);
    }

    /** Known to be in the vault, or not known to be missing (then a HEAD decides). */
    private static boolean mayBeInVault(Media media) {
        if (VaultServices.isVaulted(media.owner, media.gid)) return true;
        long miss = VaultServices.store().remoteMissAt(media.owner, media.gid);
        return miss == 0 || System.currentTimeMillis() - miss > MISS_TTL_MS;
    }

    private static void toastRestoring() {
        if (android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) {
            VaultServices.MAIN.post(ZVault::toastRestoring);
            return;
        }
        Context context = VaultServices.context();
        if (context == null) return;
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.CHAT_FILE_KEEPER, context);
        Toast.makeText(context, vietnamese ? "Đang khôi phục video từ Chat File Keeper…"
            : "Restoring video from Chat File Keeper…", Toast.LENGTH_SHORT).show();
    }

    private static void toastRestoreFailed() {
        if (android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) {
            VaultServices.MAIN.post(ZVault::toastRestoreFailed);
            return;
        }
        Context context = VaultServices.context();
        if (context == null) return;
        boolean vietnamese = ZaloEnv.isVietnamese(Patch.CHAT_FILE_KEEPER, context);
        Toast.makeText(context, vietnamese ? "Chat File Keeper: không tải được tệp từ máy chủ sao lưu"
            : "Chat File Keeper: could not fetch the file from the backup server", Toast.LENGTH_SHORT).show();
    }
}
