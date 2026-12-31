package app.template.extension.zalo.chat;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.settings.NezumiSettings;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.vault.ZVault;

/**
 * "Retry expired media": Zalo hides media by age without asking its server. With the switch on, the places that
 * hide it ask here instead and Zalo tries the server, whose answer still counts.
 *
 * <p>Zalo's age test itself is never changed: Chat File Keeper needs the real answer to know when to restore, and
 * zCloud needs it too. Only the callers that hide media from the user are redirected.
 */
@SuppressWarnings("unused")
public final class ExpiredMedia {
    private ExpiredMedia() { }

    private static final String TAG = "ExpiredMedia";
    /** Zalo's download statuses. */
    private static final int NOT_DOWNLOADED = 2;
    private static final int DOWNLOAD_FAILED = 3;

    /** Media already retried in this process: the server is asked once, then Zalo's "expired" sheet shows again. */
    private static final Set<Object> TRIED = Collections.newSetFromMap(new ConcurrentHashMap<>());
    /** Set while zCloud asks for the large file rule. */
    private static final ThreadLocal<Boolean> RAW = new ThreadLocal<>();

    private static boolean isOn() {
        // The switch can outlive its patch: an APK built without it keeps the old preferences.
        return NezumiSettings.isApplied("attachRetryExpiredMedia")
            && NezumiPrefs.bool(ZaloEnv.appContext(Patch.RETRY_EXPIRED_MEDIA), NezumiPrefs.RETRY_EXPIRED_MEDIA, false);
    }

    private static void failed(Throwable failure) {
        NezumiLog.swallowedOnce(Patch.RETRY_EXPIRED_MEDIA, TAG, "hook failed", failure);
    }

    // ==================== age rule ====================

    /** Replaces the user-facing calls of {@code a84.k}. */
    public static boolean expiredByAge(Object message) {
        try {
            return ExpiredMediaBridge.expiredByAge(message) && !isOn();
        } catch (LinkageError failure) {
            failed(failure);
            return false;
        }
    }

    /** Replaces the media viewer's call of {@code a84.l}. */
    public static boolean expiredByAgeRequest(Object request) {
        try {
            return ExpiredMediaBridge.expiredByAgeRequest(request) && !isOn();
        } catch (LinkageError failure) {
            failed(failure);
            return false;
        }
    }

    // ==================== large files in My Documents ====================

    /** Filters each answer of the large file rule. Also used by Chat File Keeper without this patch. */
    public static boolean bigFileExpired(boolean expired, Object message) {
        return expired && RAW.get() == null && !isOn() && !ZVault.isKept(message);
    }

    /** Replaces zCloud's call of the rule, which must see Zalo's real answer. */
    public static boolean bigFileExpiredRaw(Object message) {
        RAW.set(Boolean.TRUE);
        try {
            return ExpiredMediaBridge.bigFileExpired(message);
        } catch (LinkageError failure) {
            failed(failure);
            return false;
        } finally {
            RAW.remove();
        }
    }

    // ==================== taps on media already marked expired ====================

    /** True the first time for {@code id}. */
    static boolean firstTry(Object id) {
        return id != null && TRIED.add(id);
    }

    private static boolean mayTry(Object message) {
        return isOn() && firstTry(ExpiredMediaBridge.messageId(message));
    }

    /** Before Zalo's "expired" sheet of a chat. True: the download was started again instead. */
    public static boolean retryInChat(Object chatView, Object message) {
        try {
            if (message == null || !ExpiredMediaBridge.isMarked(message) || !mayTry(message)) return false;
            if (ExpiredMediaBridge.isFile(message)) {
                ExpiredMediaBridge.downloadFile(message);
            } else {
                ExpiredMediaBridge.downloadAgain(chatView, message);
            }
            return true;
        } catch (RuntimeException | LinkageError failure) {
            failed(failure);
            return false;
        }
    }

    /** Replaces the "marked expired" test when chat media is opened: a video plays from the server, so just open it. */
    public static boolean isMarkedOnOpen(Object message) {
        try {
            if (!ExpiredMediaBridge.isMarked(message)) return false;
            if (!ExpiredMediaBridge.isVideo(message) || !mayTry(message)) return true;
            ExpiredMediaBridge.setStatus(message, NOT_DOWNLOADED);
        } catch (LinkageError failure) {
            failed(failure);
        }
        return false;
    }

    /** Replaces the "marked expired" test when a file is tapped on a chat's files page; Zalo then downloads it. */
    public static boolean isMarkedOnFilesPage(Object message) {
        try {
            if (!ExpiredMediaBridge.isMarkedOutsideCloud(message)) return false;
            if (!mayTry(message)) return true;
            ExpiredMediaBridge.setStatus(message, DOWNLOAD_FAILED);
        } catch (LinkageError failure) {
            failed(failure);
        }
        return false;
    }

    /** Replaces the test that makes Zalo ignore taps on an expired voice message without zCloud. */
    public static boolean answersVoiceTap(Object row) {
        try {
            if (ExpiredMediaBridge.answersVoiceTap()) return true;
            Object message = ExpiredMediaBridge.rowMessage(row);
            Object id = message == null ? null : ExpiredMediaBridge.messageId(message);
            return id != null && isOn() && !TRIED.contains(id);
        } catch (LinkageError failure) {
            failed(failure);
            return false;
        }
    }
}
