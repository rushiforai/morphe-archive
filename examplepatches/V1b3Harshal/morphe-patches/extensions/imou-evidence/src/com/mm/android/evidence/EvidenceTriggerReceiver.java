package com.mm.android.evidence;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/**
 * Root/shell-triggerable (android.permission.DUMP protected) diagnostics endpoint.
 * No UI, no network, no destructive operations.
 */
public final class EvidenceTriggerReceiver extends BroadcastReceiver {
    public static final String ACTION_PROBE = "com.mm.android.evidence.ACTION_PROBE";
    public static final String ACTION_CAPTURE = "com.mm.android.evidence.ACTION_CAPTURE";

    @Override
    public void onReceive(Context context, Intent intent) {
        handleBroadcast(this, context, intent);
    }

    /**
     * Handles the evidence trigger actions and returns true when the intent was consumed.
     * Shared with an already-registered DUMP-protected receiver because Morphe mounts do not
     * update PackageManager's cached manifest component list.
     */
    public static boolean handleBroadcast(BroadcastReceiver receiver, Context context, Intent intent) {
        String action = (intent == null) ? null : intent.getAction();
        if (!ACTION_CAPTURE.equals(action) && !ACTION_PROBE.equals(action)) {
            return false;
        }
        String result;
        try {
            result = ACTION_CAPTURE.equals(action)
                    ? EvidenceKeeper.captureLocal(context)
                    : EvidenceKeeper.probe(context);
            receiver.setResultCode(0);
            receiver.setResultData(result);
            Log.i(EvidenceKeeper.TAG, "trigger action=" + action + " result=" + result);
        } catch (Throwable t) {
            result = "error: " + t;
            receiver.setResultCode(1);
            receiver.setResultData(result);
            Log.e(EvidenceKeeper.TAG, "trigger failed action=" + action, t);
        }
        return true;
    }
}
