package app.pebblepatches.extension.pebble;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import java.util.ArrayDeque;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import io.rebble.pebblekit2.common.SendDataCallback;
import io.rebble.pebblekit2.common.UniversalRequestResponse;

/**
 * Minimal Java client for the PebbleKit Android 2 IPC protocol.
 * <p>
 * The official client library is Kotlin and depends on kotlinx.coroutines and other libraries,
 * which would clash with the obfuscated copies inside patched apps. This client reimplements the
 * small binder protocol instead: bind to the Pebble app's {@link #ACTION_SEND_DATA} service, then
 * exchange Bundles through {@link UniversalRequestResponse}.
 */
public final class PebbleKitClient {
    private static final String TAG = "PebbleKitClient";

    public static final String ACTION_SEND_DATA = "io.rebble.pebblekit2.SEND_DATA_TO_WATCH";
    public static final String ACTION_RECEIVE_DATA = "io.rebble.pebblekit2.RECEIVE_DATA_FROM_WATCH";

    static final String KEY_ACTION = "ACTION";
    static final String KEY_WATCHAPP_UUID = "WATCHAPP_UUID";
    static final String KEY_WATCH_ID = "WATCH_ID";
    static final String KEY_DATA_DICTIONARY = "DATA_DICTIONARY";
    static final String KEY_TRANSMISSION_RESULTS = "TRANSMISSION_RESULTS";
    public static final String KEY_RESULT_TYPE = "TYPE";

    private static final String ACTION_SEND_DATA_TO_WATCH = "SEND_DATA_TO_WATCH";
    private static final String ACTION_START_APP = "START_APP";
    private static final String ACTION_STOP_APP = "STOP_APP";

    public static final String RESULT_SUCCESS = "SUCCESS";
    public static final String RESULT_WATCH_NOT_CONNECTED = "FAILED_WATCH_NOT_CONNECTED";

    private static final long REQUEST_TIMEOUT_MS = 15_000;

    /**
     * Receives the per-watch transmission results, keyed by watch id with the result type
     * (for example {@link #RESULT_SUCCESS}) as value. {@code null} if the Pebble app was not reachable.
     */
    public interface ResultCallback {
        void onResult(Bundle resultsByWatch);
    }

    private static volatile PebbleKitClient instance;

    private final Context context;
    private final Handler handler;
    private final ArrayDeque<PendingRequest> pendingUntilConnected = new ArrayDeque<>();
    private UniversalRequestResponse service;
    private boolean binding;

    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            handler.post(() -> {
                service = UniversalRequestResponse.Stub.asInterface(binder);
                binding = false;
                while (!pendingUntilConnected.isEmpty()) {
                    PendingRequest pending = pendingUntilConnected.poll();
                    send(pending.request, pending.callback);
                }
            });
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            // Android rebinds automatically when the Pebble app restarts.
            handler.post(() -> service = null);
        }

        @Override
        public void onBindingDied(ComponentName name) {
            handler.post(PebbleKitClient.this::resetBinding);
        }

        @Override
        public void onNullBinding(ComponentName name) {
            handler.post(PebbleKitClient.this::resetBinding);
        }
    };

    private PebbleKitClient(Context context) {
        this.context = context.getApplicationContext();
        HandlerThread thread = new HandlerThread("PebbleKitClient");
        thread.start();
        this.handler = new Handler(thread.getLooper());
    }

    public static PebbleKitClient getInstance(Context context) {
        PebbleKitClient local = instance;
        if (local == null) {
            synchronized (PebbleKitClient.class) {
                local = instance;
                if (local == null) {
                    local = new PebbleKitClient(context);
                    instance = local;
                }
            }
        }
        return local;
    }

    /**
     * Package of the installed Pebble app (Core "Pebble" app or microPebble), or null if none.
     */
    public static String findPebbleApp(Context context) {
        List<ResolveInfo> services = context.getPackageManager()
                .queryIntentServices(new Intent(ACTION_SEND_DATA), 0);
        for (ResolveInfo info : services) {
            if (info.serviceInfo != null) return info.serviceInfo.packageName;
        }
        return null;
    }

    public void sendData(UUID watchappUuid, PebbleDictionary data, ResultCallback callback) {
        Bundle request = new Bundle();
        request.putString(KEY_ACTION, ACTION_SEND_DATA_TO_WATCH);
        request.putString(KEY_WATCHAPP_UUID, watchappUuid.toString());
        request.putBundle(KEY_DATA_DICTIONARY, data.toBundle());
        request(request, callback);
    }

    public void startApp(UUID watchappUuid, ResultCallback callback) {
        Bundle request = new Bundle();
        request.putString(KEY_ACTION, ACTION_START_APP);
        request.putString(KEY_WATCHAPP_UUID, watchappUuid.toString());
        request(request, callback);
    }

    public void stopApp(UUID watchappUuid, ResultCallback callback) {
        Bundle request = new Bundle();
        request.putString(KEY_ACTION, ACTION_STOP_APP);
        request.putString(KEY_WATCHAPP_UUID, watchappUuid.toString());
        request(request, callback);
    }

    /**
     * True if at least one watch accepted the request.
     */
    public static boolean anySuccess(Bundle resultsByWatch) {
        if (resultsByWatch == null) return false;
        for (String watchId : resultsByWatch.keySet()) {
            Bundle result = resultsByWatch.getBundle(watchId);
            if (result != null && RESULT_SUCCESS.equals(result.getString(KEY_RESULT_TYPE))) {
                return true;
            }
        }
        return false;
    }

    private void request(Bundle request, ResultCallback callback) {
        AtomicBoolean done = new AtomicBoolean(false);
        ResultCallback once = results -> {
            if (done.compareAndSet(false, true) && callback != null) callback.onResult(results);
        };
        handler.postDelayed(() -> once.onResult(null), REQUEST_TIMEOUT_MS);

        handler.post(() -> {
            if (service != null) {
                send(request, once);
                return;
            }
            pendingUntilConnected.add(new PendingRequest(request, once));
            if (!binding && !bind()) {
                failPending();
            }
        });
    }

    private void send(Bundle request, ResultCallback callback) {
        try {
            service.request(request, new SendDataCallback.Stub() {
                @Override
                public void onResult(Bundle bundle) {
                    callback.onResult(bundle == null ? null : bundle.getBundle(KEY_TRANSMISSION_RESULTS));
                }
            });
        } catch (RemoteException | RuntimeException e) {
            Log.w(TAG, "Request to the Pebble app failed", e);
            resetBinding();
            callback.onResult(null);
        }
    }

    private boolean bind() {
        String pebbleApp = findPebbleApp(context);
        if (pebbleApp == null) {
            Log.i(TAG, "No Pebble app installed");
            return false;
        }
        Intent intent = new Intent(ACTION_SEND_DATA).setPackage(pebbleApp);
        try {
            binding = context.bindService(intent, connection, Context.BIND_AUTO_CREATE);
        } catch (SecurityException e) {
            Log.w(TAG, "Not allowed to bind to " + pebbleApp, e);
            binding = false;
        }
        return binding;
    }

    private void resetBinding() {
        service = null;
        binding = false;
        try {
            context.unbindService(connection);
        } catch (IllegalArgumentException ignored) {
            // Not bound.
        }
        failPending();
    }

    private void failPending() {
        while (!pendingUntilConnected.isEmpty()) {
            pendingUntilConnected.poll().callback.onResult(null);
        }
    }

    private static final class PendingRequest {
        final Bundle request;
        final ResultCallback callback;

        PendingRequest(Bundle request, ResultCallback callback) {
            this.request = request;
            this.callback = callback;
        }
    }
}
