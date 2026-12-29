package me.rukh.waze.cardj;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Process;
import android.util.Log;
import java.lang.reflect.Method;

/**
 * Caller-authenticated BroadcastReceiver hosted inside Morphe-patched Waze.
 *
 * Accepts join-request and dismiss broadcasts ONLY from rukhOS (`me.rukh.corollalink`) verified
 * via Android 14+ OS sender identity ({@code getSentFromPackage()}), or an optional patch-time
 * shared token for ADB testing.
 */
public final class WazeCarDjReceiver extends BroadcastReceiver {
    private static final String TAG = "WazeCarDj";

    public static final String ACTION_SHOW_JOIN_ALERT = "me.rukh.waze.ACTION_AUX_JOIN_REQUEST";
    public static final String ACTION_DISMISS_ALERT = "me.rukh.waze.ACTION_AUX_DISMISS";
    public static final String ACTION_PING = "me.rukh.waze.ACTION_AUX_PING";

    /** Patched at build time if the user customizes patch options. */
    public static String allowedPackage = "me.rukh.corollalink";
    public static String bridgeToken = "";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;
        final String action = intent.getAction();
        if (action == null) return;

        if (!isAuthorized(intent)) {
            Log.w(TAG, "Rejected unauthorized broadcast action=" + action);
            return;
        }

        if (ACTION_PING.equals(action)) {
            WazeCarDjBridge.replyPing(context);
            return;
        }

        if (ACTION_DISMISS_ALERT.equals(action)) {
            String guestId = intent.getStringExtra("guest_id");
            WazeCarDjBridge.dismissAlert(guestId == null ? "" : guestId.trim());
            return;
        }

        if (ACTION_SHOW_JOIN_ALERT.equals(action)) {
            String guestId = intent.getStringExtra("guest_id");
            String guestName = intent.getStringExtra("guest_name");
            long durationMs = intent.getLongExtra("duration_ms", 30_000L);
            if (guestId == null || guestId.trim().isEmpty()) {
                Log.w(TAG, "Missing guest_id on ACTION_AUX_JOIN_REQUEST");
                return;
            }
            WazeCarDjBridge.showJoinAlert(context, guestId.trim(), guestName, durationMs);
        }
    }

    private boolean isAuthorized(Intent intent) {
        if (bridgeToken != null && !bridgeToken.isEmpty()) {
            String supplied = intent.getStringExtra("token");
            if (bridgeToken.equals(supplied)) return true;
        }

        if (Build.VERSION.SDK_INT >= 34) {
            try {
                Method pkgMethod = BroadcastReceiver.class.getMethod("getSentFromPackage");
                String senderPkg = (String) pkgMethod.invoke(this);
                if (allowedPackage != null && allowedPackage.equals(senderPkg)) {
                    return true;
                }
                Method uidMethod = BroadcastReceiver.class.getMethod("getSentFromUid");
                Integer senderUidObj = (Integer) uidMethod.invoke(this);
                int senderUid = senderUidObj == null ? -1 : senderUidObj;
                if (senderUid == Process.SHELL_UID || senderUid == Process.ROOT_UID) {
                    return true;
                }
                Log.w(TAG, "Sender identity mismatch: pkg=" + senderPkg + " uid=" + senderUid);
                return false;
            } catch (Throwable t) {
                Log.w(TAG, "Sender identity reflection check failed: " + t.getMessage());
                return false;
            }
        }
        return false;
    }
}
