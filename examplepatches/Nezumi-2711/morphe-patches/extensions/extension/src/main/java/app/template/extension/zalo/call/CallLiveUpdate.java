package app.template.extension.zalo.call;

import android.annotation.TargetApi;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.lock.ChatLock;
import app.template.extension.zalo.lock.LockStore;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.Avatars;
import app.template.extension.zalo.vault.TextBackup;

/**
 * "Show calls in Live Updates": asks Android 16+ to promote Zalo's call and missed-call notifications to a
 * status bar chip. Only the platform's own API is used, so it depends on the device whether a chip appears.
 */
public final class CallLiveUpdate {
    private CallLiveUpdate() { }

    private static final Patch PATCH = Patch.SHOW_CALLS_IN_LIVE_UPDATES;
    private static final int ANDROID_16 = 36;
    private static final int ICON_PX = 192;
    /** Android drops the chip text when less than half of it fits, so a long name must be cut. */
    private static final int MAX_NAME = 16;
    /** Notification.EXTRA_REQUEST_PROMOTED_ONGOING, which SDK 36.0 does not declare. */
    private static final String REQUEST_PROMOTED = "android.requestPromotedOngoing";

    enum Kind {
        INCOMING(0xFF4ADE80, "Gọi đến", "Incoming"),
        OUTGOING(0xFF6CB2FF, "Đang gọi", "Calling"),
        /** Video and group calls. */
        ONGOING(0xFF4ADE80, null, null),
        /** 1-1 voice call: on vivo the caller's avatar takes the place of the icon. */
        ONGOING_VOICE(0xFF4ADE80, null, null),
        MISSED(0xFFFF766D, "Gọi nhỡ", "Missed");

        final int color;
        final String vietnamese;
        final String english;

        Kind(int color, String vietnamese, String english) {
            this.color = color;
            this.vietnamese = vietnamese;
            this.english = english;
        }
    }

    /**
     * Hook on the result of Zalo's notification builder ({@code myu.d()}), which both {@code notify} and
     * {@code startForeground} use. Returns {@code original} untouched unless the call can be promoted.
     */
    public static Notification promote(Notification original) {
        if (Build.VERSION.SDK_INT < ANDROID_16) return original;
        try {
            return promoted(original);
        } catch (Throwable failure) {
            NezumiLog.e(PATCH, "CallLiveUpdate", "promotion failed", failure);
            return original;
        }
    }

    @TargetApi(ANDROID_16)
    private static Notification promoted(Notification original) throws Exception {
        if (original == null || original.extras == null) return original;
        Bundle extras = original.extras;
        String type = extras.getString("EXTRA_KEY_TYPE");
        if (!isCall(type)) return original;
        Context context = ZaloEnv.appContext(PATCH);
        if (!NezumiPrefs.bool(context, NezumiPrefs.CALL_LIVE_UPDATES, true)) return original;
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null || !manager.canPostPromotedNotifications()) return original;
        if (isPrivate(context, threadOf(type, extras.getString("EXTRA_KEY_SUB_TYPE")))) return original;

        Icon small = original.getSmallIcon();
        // Zalo sets the time only once the call is connected. EXTRA_SHOW_WHEN is no help: Android 17 keeps it true.
        Kind kind = kindOf(type, original.when != 0,
            context.getResources().getResourceEntryName(small.getResId()));

        // The builder edits the notification it is given, so a failure must not leave the original half changed.
        Notification.Builder builder = Notification.Builder.recoverBuilder(context, original.clone())
            .setOngoing(true)
            .setColorized(false)
            .setSmallIcon(chipIcon(context, kind, small, original.getLargeIcon()));
        if (kind.vietnamese == null) builder.setUsesChronometer(true);
        else {
            boolean vietnamese = ZaloEnv.isVietnamese(PATCH, context);
            // Zalo puts the caller's name in the text of a missed call; the title is "[Missed audio call]".
            builder.setShortCriticalText(kind == Kind.MISSED
                ? missedText(vietnamese, extras.getCharSequence(Notification.EXTRA_TEXT))
                : vietnamese ? kind.vietnamese : kind.english);
        }
        Bundle request = new Bundle();
        request.putBoolean(REQUEST_PROMOTED, true);
        Notification result = builder.addExtras(request).build();
        return result.hasPromotableCharacteristics() ? result : original;
    }

    static boolean isCall(String type) {
        return "incall".equals(type) || "miss_call_zalo".equals(type) || "miss_call_stranger_zalo".equals(type);
    }

    /** {@code icon} is Zalo's small icon name: ic_[video_]call_(incoming|outgoing)_*; group calls use the video ones. */
    static Kind kindOf(String type, boolean connected, String icon) {
        if (!"incall".equals(type)) return Kind.MISSED;
        if (connected) return icon.startsWith("ic_video_call") ? Kind.ONGOING : Kind.ONGOING_VOICE;
        return icon.contains("outgoing") ? Kind.OUTGOING : Kind.INCOMING;
    }

    /** "Nhỡ: name", or only the state when Zalo gives no name. */
    static String missedText(boolean vietnamese, CharSequence caller) {
        String name = caller == null ? "" : caller.toString().trim();
        // str_dpn_miss_call_stranger: the prefix would take the room of the name.
        for (String stranger : new String[]{"Người lạ: ", "Stranger: "}) {
            if (name.startsWith(stranger)) name = name.substring(stranger.length()).trim();
        }
        if (name.isEmpty()) return vietnamese ? Kind.MISSED.vietnamese : Kind.MISSED.english;
        if (name.codePointCount(0, name.length()) > MAX_NAME) {
            name = name.substring(0, name.offsetByCodePoints(0, MAX_NAME - 1)).trim() + "…";
        }
        return (vietnamese ? "Nhỡ: " : "Missed: ") + name;
    }

    /** The 1-1 chat of the call, or null for a group call (its chip carries neither a name nor an avatar). */
    private static String threadOf(String type, String subType) {
        if (!"incall".equals(type)) return subType;
        if (GroupCallRecorder.isGroupFlag()) return null;
        long peer = CallRecorder.callPeerUid();
        return peer == 0 ? null : String.valueOf(peer);
    }

    private static boolean isPrivate(Context context, String thread) {
        if (thread == null) return false;
        return ChatLock.mode(thread) == LockStore.ALWAYS
            || TextBackup.hiddenChats(context, ZaloEnv.currentAccount(PATCH)).contains(thread);
    }

    private static Icon chipIcon(Context context, Kind kind, Icon small, Icon avatar) {
        // Android draws small icons as a one-colour shape, which turns an avatar into a plain disc. vivo keeps the colours.
        if (kind == Kind.ONGOING_VOICE && avatar != null && "vivo".equalsIgnoreCase(Build.MANUFACTURER)) {
            return Icon.createWithBitmap(Avatars.circle(draw(avatar.loadDrawable(context)), ICON_PX));
        }
        Drawable icon = small.loadDrawable(context).mutate();
        icon.setTint(kind.color);
        return Icon.createWithBitmap(draw(icon));
    }

    private static Bitmap draw(Drawable drawable) {
        Bitmap bitmap = Bitmap.createBitmap(ICON_PX, ICON_PX, Bitmap.Config.ARGB_8888);
        drawable.setBounds(0, 0, ICON_PX, ICON_PX);
        drawable.draw(new Canvas(bitmap));
        return bitmap;
    }
}
