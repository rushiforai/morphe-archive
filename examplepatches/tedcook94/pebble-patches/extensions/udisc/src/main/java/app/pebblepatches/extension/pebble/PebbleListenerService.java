package app.pebblepatches.extension.pebble;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.util.Log;

import java.util.UUID;

import io.rebble.pebblekit2.common.SendDataCallback;
import io.rebble.pebblekit2.common.UniversalRequestResponse;

/**
 * Receives AppMessages and app open/close events from the Pebble app, following the
 * PebbleKit Android 2 protocol. Subclasses must be declared in the manifest as an exported service
 * with the {@link PebbleKitClient#ACTION_RECEIVE_DATA} intent filter.
 * <p>
 * Callbacks run on the main thread.
 */
public abstract class PebbleListenerService extends Service {
    private static final String TAG = "PebbleListenerService";

    private static final String ACTION_RECEIVE_DATA_FROM_WATCH = "ACTION_RECEIVE_DATA_FROM_WATCH";
    private static final String ACTION_APP_OPENED = "APP_OPENED";
    private static final String ACTION_APP_CLOSED = "APP_CLOSED";

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    /**
     * @return true to acknowledge the message, false to reject it.
     */
    protected abstract boolean onMessageReceived(UUID watchappUuid, PebbleDictionary data, String watchId);

    protected void onAppOpened(UUID watchappUuid, String watchId) {
    }

    protected void onAppClosed(UUID watchappUuid, String watchId) {
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    private final UniversalRequestResponse.Stub binder = new UniversalRequestResponse.Stub() {
        @Override
        public void request(Bundle data, SendDataCallback callback) {
            String callingPackage = getPackageManager().getNameForUid(Binder.getCallingUid());
            mainHandler.post(() -> reply(callback, handle(data, callingPackage)));
        }
    };

    private Bundle handle(Bundle data, String callingPackage) {
        // Only the Pebble app that PebbleKitClient talks to may deliver watch data.
        String pebbleApp = PebbleKitClient.findPebbleApp(this);
        if (pebbleApp == null || !pebbleApp.equals(callingPackage)) {
            Log.w(TAG, "Ignoring request from " + callingPackage);
            return new Bundle();
        }

        String watchappUuidString = data.getString(PebbleKitClient.KEY_WATCHAPP_UUID);
        String watchId = data.getString(PebbleKitClient.KEY_WATCH_ID);
        if (watchappUuidString == null || watchId == null) return new Bundle();
        UUID watchappUuid;
        try {
            watchappUuid = UUID.fromString(watchappUuidString);
        } catch (IllegalArgumentException e) {
            return new Bundle();
        }

        String action = data.getString(PebbleKitClient.KEY_ACTION);
        try {
            if (ACTION_RECEIVE_DATA_FROM_WATCH.equals(action)) {
                PebbleDictionary dictionary =
                        PebbleDictionary.fromBundle(data.getBundle(PebbleKitClient.KEY_DATA_DICTIONARY));
                boolean ack = onMessageReceived(watchappUuid, dictionary, watchId);
                Bundle result = new Bundle();
                result.putString(PebbleKitClient.KEY_RESULT_TYPE, ack ? "ACK" : "NACK");
                Bundle reply = new Bundle();
                reply.putBundle(PebbleKitClient.KEY_TRANSMISSION_RESULTS, result);
                return reply;
            } else if (ACTION_APP_OPENED.equals(action)) {
                onAppOpened(watchappUuid, watchId);
            } else if (ACTION_APP_CLOSED.equals(action)) {
                onAppClosed(watchappUuid, watchId);
            }
        } catch (RuntimeException e) {
            Log.e(TAG, "Failed to handle " + action, e);
        }
        return new Bundle();
    }

    private static void reply(SendDataCallback callback, Bundle result) {
        try {
            callback.onResult(result);
        } catch (RemoteException ignored) {
            // The Pebble app went away; nothing to reply to.
        }
    }
}
