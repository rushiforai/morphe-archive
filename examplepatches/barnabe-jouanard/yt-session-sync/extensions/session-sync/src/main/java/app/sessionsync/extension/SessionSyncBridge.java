package app.sessionsync.extension;

import android.app.Activity;
import android.content.Context;
import android.util.AtomicFile;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

/** Reflection bridge to Morphe's unobfuscated PlaybackSessionPatch and VideoInformation classes. */
final class SessionSyncBridge {
    private static final String TAG = "YtSessionSync";
    private static final String SESSION_PATCH_CLASS =
            "app.morphe.extension.youtube.patches.playback.PlaybackSessionPatch";
    private static final String SNAPSHOT_CLASS =
            "app.morphe.extension.youtube.patches.playback.PlaybackSessionSnapshot";
    private static final String VIDEO_INFO_CLASS =
            "app.morphe.extension.youtube.patches.VideoInformation";
    private static final String PLAYER_TYPE_CLASS =
            "app.morphe.extension.youtube.shared.PlayerType";
    private static final String SHORTS_STATE_CLASS =
            "app.morphe.extension.youtube.shared.ShortsPlayerState";
    private static final String UTILS_CLASS =
            "app.morphe.extension.shared.Utils";

    private static volatile boolean resolved;
    private static Class<?> sessionPatchCls;
    private static Class<?> snapshotCls;
    private static Class<?> videoInfoCls;
    private static Class<?> playerTypeCls;
    private static Class<?> shortsStateCls;

    private static Method enabledMethod;
    private static Method currentAccountMethod;
    private static Method restoreIfReadyMethod;
    private static Method snapshotToJsonMethod;
    private static Method snapshotFromJsonMethod;
    private static Method snapshotVideoIdMethod;
    private static Method snapshotPosMethod;
    private static Method snapshotKindMethod;
    private static Method getVideoTitleMethod;
    private static Method getVideoLengthMethod;
    private static Method lastVideoIdIsShortMethod;
    private static Method playerTypeCurrentMethod;
    private static Method playerTypeIsNoneOrHiddenMethod;
    private static Method shortsIsOpenMethod;
    private static Method utilsGetContextMethod;

    private static Field savedField;
    private static Field checkingStartupField;
    private static Field startupDeadlineField;
    private static Field dismissedVideoField;

    private SessionSyncBridge() {}

    private static synchronized void ensureResolved() {
        if (resolved) return;
        resolved = true;
        try {
            sessionPatchCls = Class.forName(SESSION_PATCH_CLASS);
            snapshotCls = Class.forName(SNAPSHOT_CLASS);

            enabledMethod = accessibleMethod(sessionPatchCls, "enabled");
            currentAccountMethod = accessibleMethod(sessionPatchCls, "currentAccount");
            restoreIfReadyMethod = accessibleMethod(sessionPatchCls, "restoreIfReady", Activity.class);

            savedField = accessibleField(sessionPatchCls, "saved");
            checkingStartupField = accessibleField(sessionPatchCls, "checkingStartup");
            startupDeadlineField = accessibleField(sessionPatchCls, "startupDeadline");
            dismissedVideoField = accessibleField(sessionPatchCls, "dismissedVideo");

            snapshotToJsonMethod = accessibleMethod(snapshotCls, "toJson");
            snapshotFromJsonMethod = accessibleMethod(snapshotCls, "fromJson", String.class);
            snapshotVideoIdMethod = accessibleMethod(snapshotCls, "videoId");
            snapshotPosMethod = accessibleMethod(snapshotCls, "positionMilliseconds");
            snapshotKindMethod = accessibleMethod(snapshotCls, "kind");
        } catch (Throwable t) {
            Log.e(TAG, "Failed to resolve PlaybackSessionPatch bridge", t);
        }

        try {
            videoInfoCls = Class.forName(VIDEO_INFO_CLASS);
            getVideoTitleMethod = accessibleMethod(videoInfoCls, "getVideoTitle");
            getVideoLengthMethod = accessibleMethod(videoInfoCls, "getVideoLength");
            lastVideoIdIsShortMethod = accessibleMethod(videoInfoCls, "lastVideoIdIsShort");
        } catch (Throwable t) {
            Log.w(TAG, "VideoInformation optional bridge unavailable", t);
        }

        try {
            playerTypeCls = Class.forName(PLAYER_TYPE_CLASS);
            playerTypeCurrentMethod = accessibleMethod(playerTypeCls, "getCurrent");
            playerTypeIsNoneOrHiddenMethod = accessibleMethod(playerTypeCls, "isNoneOrHidden");
            shortsStateCls = Class.forName(SHORTS_STATE_CLASS);
            shortsIsOpenMethod = accessibleMethod(shortsStateCls, "isOpen");
        } catch (Throwable t) {
            Log.w(TAG, "PlayerType/ShortsState optional bridge unavailable", t);
        }

        try {
            Class<?> utilsCls = Class.forName(UTILS_CLASS);
            utilsGetContextMethod = accessibleMethod(utilsCls, "getContext");
        } catch (Throwable t) {
            Log.w(TAG, "Utils.getContext bridge unavailable", t);
        }
    }

    static Context getAppContextFallback() {
        ensureResolved();
        if (utilsGetContextMethod == null) return null;
        try {
            Object ctx = utilsGetContextMethod.invoke(null);
            return ctx instanceof Context ? ((Context) ctx).getApplicationContext() : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Method accessibleMethod(Class<?> cls, String name, Class<?>... params) throws Exception {
        Method m = cls.getDeclaredMethod(name, params);
        m.setAccessible(true);
        return m;
    }

    private static Field accessibleField(Class<?> cls, String name) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    static boolean isRestoreEnabled() {
        ensureResolved();
        if (enabledMethod == null) return false;
        try {
            return Boolean.TRUE.equals(enabledMethod.invoke(null));
        } catch (Throwable t) {
            return false;
        }
    }

    static String getCurrentAccount() {
        ensureResolved();
        if (currentAccountMethod == null) return null;
        try {
            return (String) currentAccountMethod.invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }

    static Object getSavedSnapshot() {
        ensureResolved();
        if (savedField == null) return null;
        try {
            return savedField.get(null);
        } catch (Throwable t) {
            return null;
        }
    }

    static void setSavedSnapshot(Object snapshot) {
        ensureResolved();
        if (savedField == null) return;
        try {
            savedField.set(null, snapshot);
        } catch (Throwable t) {
            Log.e(TAG, "setSavedSnapshot failed", t);
        }
    }

    static void setCheckingStartup(boolean value) {
        ensureResolved();
        if (checkingStartupField == null) return;
        try {
            checkingStartupField.setBoolean(null, value);
        } catch (Throwable t) {
            Log.e(TAG, "setCheckingStartup failed", t);
        }
    }

    static void setStartupDeadline(long deadline) {
        ensureResolved();
        if (startupDeadlineField == null) return;
        try {
            startupDeadlineField.setLong(null, deadline);
        } catch (Throwable t) {
            Log.e(TAG, "setStartupDeadline failed", t);
        }
    }

    static void clearDismissedVideo() {
        ensureResolved();
        if (dismissedVideoField == null) return;
        try {
            dismissedVideoField.set(null, null);
        } catch (Throwable ignored) {}
    }

    static void invokeRestoreIfReady(Activity activity) {
        ensureResolved();
        if (restoreIfReadyMethod == null || activity == null) return;
        try {
            restoreIfReadyMethod.invoke(null, activity);
        } catch (Throwable t) {
            Log.e(TAG, "invokeRestoreIfReady failed", t);
        }
    }

    static String snapshotToJson(Object snapshot) {
        ensureResolved();
        if (snapshot == null || snapshotToJsonMethod == null) return null;
        try {
            return (String) snapshotToJsonMethod.invoke(snapshot);
        } catch (Throwable t) {
            Log.e(TAG, "snapshotToJson failed", t);
            return null;
        }
    }

    static Object snapshotFromJson(String json) {
        ensureResolved();
        if (json == null || snapshotFromJsonMethod == null) return null;
        try {
            return snapshotFromJsonMethod.invoke(null, json);
        } catch (Throwable t) {
            Log.e(TAG, "snapshotFromJson failed", t);
            return null;
        }
    }

    static String getSnapshotVideoId(Object snapshot) {
        ensureResolved();
        if (snapshot == null || snapshotVideoIdMethod == null) return "";
        try {
            Object v = snapshotVideoIdMethod.invoke(snapshot);
            return v == null ? "" : v.toString();
        } catch (Throwable t) {
            return "";
        }
    }

    static long getSnapshotPositionMs(Object snapshot) {
        ensureResolved();
        if (snapshot == null || snapshotPosMethod == null) return 0L;
        try {
            Object v = snapshotPosMethod.invoke(snapshot);
            return v instanceof Long ? (Long) v : 0L;
        } catch (Throwable t) {
            return 0L;
        }
    }

    static String getSnapshotKind(Object snapshot) {
        ensureResolved();
        if (snapshot == null || snapshotKindMethod == null) return "";
        try {
            Object v = snapshotKindMethod.invoke(snapshot);
            if (v instanceof Enum<?>) return ((Enum<?>) v).name();
            return v == null ? "" : v.toString();
        } catch (Throwable t) {
            return "";
        }
    }

    static boolean isCurrentVideoShort() {
        ensureResolved();
        try {
            if (shortsIsOpenMethod != null && Boolean.TRUE.equals(shortsIsOpenMethod.invoke(null))) {
                return true;
            }
            if (lastVideoIdIsShortMethod != null && Boolean.TRUE.equals(lastVideoIdIsShortMethod.invoke(null))) {
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    static String getVideoTitle() {
        ensureResolved();
        if (getVideoTitleMethod == null) return "";
        try {
            Object v = getVideoTitleMethod.invoke(null);
            return v == null ? "" : v.toString();
        } catch (Throwable t) {
            return "";
        }
    }

    static long getVideoLengthMs() {
        ensureResolved();
        if (getVideoLengthMethod == null) return 0L;
        try {
            Object v = getVideoLengthMethod.invoke(null);
            return v instanceof Long ? (Long) v : 0L;
        } catch (Throwable t) {
            return 0L;
        }
    }

    static boolean isPlayerIdle() {
        ensureResolved();
        try {
            if (shortsIsOpenMethod != null && Boolean.TRUE.equals(shortsIsOpenMethod.invoke(null))) {
                return false;
            }
            if (playerTypeCurrentMethod != null && playerTypeIsNoneOrHiddenMethod != null) {
                Object current = playerTypeCurrentMethod.invoke(null);
                if (current != null) {
                    return Boolean.TRUE.equals(playerTypeIsNoneOrHiddenMethod.invoke(current));
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    static void writeLocalSessionFile(Context ctx, String json) {
        if (ctx == null || json == null) return;
        AtomicFile af = new AtomicFile(
                new File(ctx.getApplicationContext().getNoBackupFilesDir(), "morphe_playback_session.json")
        );
        FileOutputStream fos = null;
        try {
            fos = af.startWrite();
            fos.write(json.getBytes(StandardCharsets.UTF_8));
            af.finishWrite(fos);
        } catch (Throwable t) {
            if (fos != null) af.failWrite(fos);
            Log.e(TAG, "writeLocalSessionFile failed", t);
        }
    }

    static void deleteLocalSessionFile(Context ctx) {
        if (ctx == null) return;
        try {
            new AtomicFile(
                    new File(ctx.getApplicationContext().getNoBackupFilesDir(), "morphe_playback_session.json")
            ).delete();
        } catch (Throwable ignored) {}
    }
}
