package dev.cliplink.extension.android;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.Service;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import dev.cliplink.extension.core.ClinkServer;
import dev.cliplink.extension.core.Identity;
import dev.cliplink.extension.core.PairedDesktop;
import dev.cliplink.extension.core.PairedStore;
import dev.cliplink.extension.core.ServerConfig;
import dev.cliplink.extension.core.ServerListener;
import dev.cliplink.extension.core.TlsSupport;
import dev.cliplink.extension.sync.SyncCore;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Foreground service of Clipboard Link. It runs the TLS server, advertises the phone with mDNS,
 * and connects the clipboard to the server.
 *
 * <p>The service runs in the Gboard process. The screens read its state through
 * {@link #snapshot()}. This class holds no clipboard content.
 */
public final class ClinkService extends Service {
    private static final String TAG = "ClipboardLink";
    private static final String ACTION_START = "dev.cliplink.action.START";
    private static final String ACTION_PAIR = "dev.cliplink.action.PAIR";

    /** Read-only copy of the service state for the screens. */
    public static final class Snapshot {
        public final boolean running;
        public final boolean advertised;
        public final String advertiseDetail;
        public final int port;
        public final int sessions;
        public final String connectedDesktopName;
        public final boolean pairingWindowOpen;
        /** Reason of the last window close ("success", "expired", ...), or null. */
        public final String lastPairingResult;
        public final String lastPairedName;
        /** A short error text for the user, or null. */
        public final String error;

        Snapshot(boolean running, boolean advertised, String advertiseDetail, int port, int sessions,
                String connectedDesktopName, boolean pairingWindowOpen, String lastPairingResult,
                String lastPairedName, String error) {
            this.running = running;
            this.advertised = advertised;
            this.advertiseDetail = advertiseDetail;
            this.port = port;
            this.sessions = sessions;
            this.connectedDesktopName = connectedDesktopName;
            this.pairingWindowOpen = pairingWindowOpen;
            this.lastPairingResult = lastPairingResult;
            this.lastPairedName = lastPairedName;
            this.error = error;
        }
    }

    private static final class PendingPairing {
        final byte[] secret;
        final long expiresAtSeconds;

        PendingPairing(byte[] secret, long expiresAtSeconds) {
            this.secret = secret;
            this.expiresAtSeconds = expiresAtSeconds;
        }
    }

    // ---- Shared state (written by the service, read by the screens) ----
    private static volatile ClinkService instance;
    private static volatile PendingPairing pending;
    private static volatile boolean running;
    private static volatile boolean advertised;
    private static volatile String advertiseDetail = "";
    private static volatile int port;
    private static final AtomicInteger SESSIONS = new AtomicInteger();
    private static final LinkedHashMap<String, String> CONNECTED_DESKTOPS = new LinkedHashMap<>();
    private static volatile boolean windowOpen;
    private static volatile String lastPairingResult;
    private static volatile String lastPairedName;
    private static volatile String error;
    private static final CopyOnWriteArrayList<Runnable> LISTENERS = new CopyOnWriteArrayList<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean destroyed;
    private volatile boolean replacingPairingWindow;
    private volatile ClinkServer server;
    private volatile SyncCore core;
    private volatile ClinkClipboardBridge bridge;
    private ClinkNsdRegistrar nsd;
    private ClinkNetworkWatcher watcher;
    private String phoneId = "";

    // ---- Static API for the screens and receivers ----

    /** Returns true while a service instance is active (starting or running). */
    public static boolean isActive() {
        ClinkService service = instance;
        return service != null && !service.destroyed;
    }

    /** Starts the service. Call it only when the user turned Clink on. */
    public static void start(Context context) {
        send(context, ACTION_START);
    }

    /** Stops the service. */
    public static void stop(Context context) {
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        app.stopService(new Intent(app, ClinkService.class));
    }

    /**
     * Persists the authoritative image-sync setting on the phone, updates active sync state,
     * and broadcasts the confirmed state to all capable connected peers without restarting.
     */
    public static void setSyncImages(Context context, boolean enabled) {
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        ClinkService service = instance;
        if (service == null) {
            ClinkPrefs.setSyncImages(app, enabled);
            notifyListeners();
            return;
        }
        ClinkServer currentServer = service.server;
        if (currentServer == null) {
            ClinkPrefs.setSyncImages(app, enabled);
            SyncCore currentCore = service.core;
            if (currentCore != null) {
                currentCore.setSyncImages(enabled);
            }
            try {
                service.executor.execute(service::syncAuthoritativeImageState);
            } catch (RejectedExecutionException ignored) {
                // Service is shutting down.
            }
            notifyListeners();
            return;
        }
        ClinkServer.ImageSyncUpdate update = currentServer.stageImageSyncUpdate(() -> {
            ClinkPrefs.setSyncImages(app, enabled);
            boolean confirmed = ClinkPrefs.isSyncImages(app);
            SyncCore currentCore = service.core;
            if (currentCore != null) {
                currentCore.setSyncImages(confirmed);
            }
            return confirmed;
        });
        try {
            service.executor.execute(() -> currentServer.broadcastImageSyncUpdate(update));
        } catch (RejectedExecutionException ignored) {
            // Service is shutting down.
        }
        notifyListeners();
    }

    /** Receives the values that Gboard just inserted into its own clipboard history. */
    public static void onHistoryImageInserted(ContentValues values) {
        try {
            ClinkService service = instance;
            ClinkClipboardBridge current = service == null ? null : service.bridge;
            if (values == null || current == null || !isHistoryImageCaptureActive(current)) {
                return;
            }
            String uri = values.getAsString("uri");
            Long timestamp = values.getAsLong("timestamp");
            Object sensitive = values.get("sensitive");
            if (uri == null || uri.length() > 4096 || timestamp == null
                    || !ClinkClipboardBridge.isRecentHistoryEntry(timestamp)
                    || hasText(values.getAsString("text")) || hasText(values.getAsString("html_text"))
                    || (sensitive != null && !"0".equals(sensitive.toString())
                            && !"false".equalsIgnoreCase(sensitive.toString()))) {
                return;
            }
            current.captureHistoryImage(Uri.parse(uri), timestamp);
        } catch (RuntimeException ignored) {
            // A clipboard capture must not interrupt Gboard's own history insert.
        }
    }

    /** Returns true while at least one paired desktop session is active. */
    static boolean isOnline() {
        return SESSIONS.get() > 0;
    }

    static boolean isHistoryImageCaptureActive(ClinkClipboardBridge source) {
        ClinkService service = instance;
        return service != null && service.bridge == source && running
                && ClinkPrefs.isEnabled(service) && ClinkPrefs.isSyncImages(service);
    }

    private static boolean hasText(String text) {
        return text != null && !text.isEmpty();
    }

    /**
     * Opens a pairing window. Starts the service when it does not run. The secret is copied and
     * the copy is wiped after use. The caller can wipe its own array.
     */
    public static void requestPairing(Context context, byte[] secret16, long expiresAtSeconds) {
        pending = new PendingPairing(secret16.clone(), expiresAtSeconds);
        lastPairingResult = null;
        error = null;
        notifyListeners();
        send(context, ACTION_PAIR);
    }

    /** Closes the pairing window. */
    public static void cancelPairing() {
        ClinkService service = instance;
        ClinkServer current = service == null ? null : service.server;
        if (current != null) {
            current.closePairingWindow();
        }
        PendingPairing waiting = pending;
        pending = null;
        if (waiting != null) {
            Arrays.fill(waiting.secret, (byte) 0);
        }
    }

    /** Removes a paired computer. The service tells the computer when it runs. */
    public static void revoke(Context context, String desktopId) {
        ClinkService service = instance;
        if (service != null && !service.destroyed && service.server != null) {
            try {
                service.executor.execute(() -> {
                    try {
                        ClinkServer current = service.server;
                        if (current != null && !service.destroyed) {
                            current.revoke(desktopId);
                        }
                    } catch (RuntimeException failure) {
                        Log.w(TAG, "revoke failed: " + failure.getClass().getSimpleName());
                    }
                    notifyListeners();
                });
                return;
            } catch (RejectedExecutionException ignored) {
                // Fall back to direct store removal while shutting down.
            }
        }
        try {
            ClinkStorage.pairedStore(context).remove(desktopId);
        } catch (IOException failure) {
            Log.w(TAG, "paired list not readable");
        }
        notifyListeners();
    }

    public static Snapshot snapshot() {
        String connectedName;
        synchronized (CONNECTED_DESKTOPS) {
            connectedName = formatConnectedDesktopLabelLocked();
        }
        return new Snapshot(running, advertised, advertiseDetail, port, SESSIONS.get(), connectedName,
                windowOpen, lastPairingResult, lastPairedName, error);
    }

    private static String formatConnectedDesktopLabelLocked() {
        if (CONNECTED_DESKTOPS.isEmpty()) {
            return null;
        }
        if (CONNECTED_DESKTOPS.size() == 1) {
            return CONNECTED_DESKTOPS.values().iterator().next();
        }
        return String.join(", ", CONNECTED_DESKTOPS.values());
    }

    /** The listener runs on the main thread each time the state changes. */
    public static void addListener(Runnable listener) {
        LISTENERS.addIfAbsent(listener);
    }

    public static void removeListener(Runnable listener) {
        LISTENERS.remove(listener);
    }

    private static void notifyListeners() {
        for (Runnable listener : LISTENERS) {
            MAIN.post(listener);
        }
    }

    private static void send(Context context, String action) {
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        Intent intent = new Intent(app, ClinkService.class).setAction(action);
        try {
            app.startForegroundService(intent);
        } catch (RuntimeException failure) {
            Log.w(TAG, "service not started: " + failure.getClass().getSimpleName());
            error = "The system did not allow the service to start.";
            notifyListeners();
        }
    }

    // ---- Service life cycle ----

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        error = null;
        try {
            ClinkNotifications.ensureChannel(this);
            startForegroundCompat(ClinkNotifications.build(this, "Starting"));
        } catch (RuntimeException failure) {
            fail("The system did not allow the service to run.");
            return;
        }
        if (!TlsSupport.isAvailable()) {
            fail("Clink needs Android 10 or newer.");
            return;
        }
        if (!LocalNetworkPermission.isGranted(this)) {
            fail("Clink needs the local network permission.");
            return;
        }
        try {
            executor.execute(this::initialize);
        } catch (RejectedExecutionException ignored) {
            // Service is already shutting down.
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!destroyed && intent != null && ACTION_PAIR.equals(intent.getAction()) && server != null) {
            try {
                executor.execute(this::applyPendingPairing);
            } catch (RejectedExecutionException ignored) {
                // Service is shutting down.
            }
        }
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        instance = null;
        running = false;
        advertised = false;
        port = 0;
        synchronized (CONNECTED_DESKTOPS) {
            CONNECTED_DESKTOPS.clear();
        }
        SESSIONS.set(0);
        windowOpen = false;
        if (watcher != null) {
            watcher.stop();
        }
        if (nsd != null) {
            nsd.unregister();
        }
        if (bridge != null) {
            bridge.stop();
        }
        final ClinkServer toStop = server;
        server = null;
        executor.shutdown();
        if (toStop != null) {
            // Stopping joins threads. Do it away from the main thread.
            new Thread(toStop::stop, "clink-stop").start();
        }
        notifyListeners();
        super.onDestroy();
    }

    private void startForegroundCompat(Notification notification) {
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(ClinkNotifications.NOTIFICATION_ID, notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE);
        } else {
            startForeground(ClinkNotifications.NOTIFICATION_ID, notification);
        }
    }

    private void fail(String message) {
        error = message;
        running = false;
        updateNotification(message);
        notifyListeners();
        stopSelf();
    }

    private void updateNotification(String text) {
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.notify(ClinkNotifications.NOTIFICATION_ID, ClinkNotifications.build(this, text));
        }
    }

    // ---- Start up (worker thread) ----

    private void initialize() {
        try {
            if (destroyed) {
                return;
            }
            Identity identity = Identity.loadOrCreate(ClinkStorage.identityDir(this), new SecureRandom());
            PairedStore store = ClinkStorage.pairedStore(this);
            phoneId = identity.deviceId();
            boolean initialSyncImages = ClinkPrefs.isSyncImages(this);
            core = new SyncCore(phoneId, initialSyncImages);
            core.setOnline(false);
            ClinkClipboardBridge createdBridge = new ClinkClipboardBridge(this, core);
            ServerConfig config = ServerConfig.builder(ClinkPrefs.phoneName(this))
                    .imageSyncEnabled(initialSyncImages)
                    .build();
            ClinkServer created = new ClinkServer(identity, store, new Events(), config);
            if (destroyed) {
                return;
            }
            created.start();
            if (destroyed) {
                created.stop();
                return;
            }
            bridge = createdBridge;
            server = created;
            syncAuthoritativeImageStateIfNeeded(initialSyncImages);
            port = created.port();

            ClinkNsdRegistrar createdNsd = new ClinkNsdRegistrar(this, (ok, detail) -> {
                if (instance != ClinkService.this || destroyed) {
                    return;
                }
                advertised = ok;
                advertiseDetail = detail;
                notifyListeners();
            });
            nsd = createdNsd;
            if (destroyed) {
                createdNsd.unregister();
                return;
            }
            createdNsd.register(port, phoneId);
            MAIN.post(() -> {
                if (instance != ClinkService.this || destroyed) {
                    return;
                }
                watcher = new ClinkNetworkWatcher(this, () -> {
                    if (destroyed) {
                        return;
                    }
                    try {
                        executor.execute(() -> {
                            ClinkServer current = server;
                            if (!destroyed && current != null && nsd != null) {
                                nsd.register(current.port(), phoneId);
                            }
                        });
                    } catch (RejectedExecutionException ignored) {
                        // Service is shutting down.
                    }
                });
                watcher.start();
            });
            createdBridge.start(created);
            if (destroyed) {
                createdBridge.stop();
                createdNsd.unregister();
                return;
            }
            running = true;
            updateNotification("Waiting for your computer");
            notifyListeners();
            applyPendingPairing();
        } catch (IOException | RuntimeException failure) {
            Log.w(TAG, "start failed: " + failure.getClass().getSimpleName());
            MAIN.post(() -> {
                if (instance == ClinkService.this && !destroyed) {
                    fail("Clink could not start.");
                }
            });
        }
    }

    private void syncAuthoritativeImageStateIfNeeded(boolean startedWith) {
        ClinkServer currentServer = server;
        if (currentServer == null) {
            return;
        }
        final boolean[] changed = new boolean[1];
        ClinkServer.ImageSyncUpdate update = currentServer.stageImageSyncUpdate(() -> {
            boolean confirmed = ClinkPrefs.isSyncImages(this);
            SyncCore currentCore = core;
            if (currentCore != null) {
                currentCore.setSyncImages(confirmed);
            }
            changed[0] = (confirmed != startedWith);
            return confirmed;
        });
        if (changed[0]) {
            currentServer.broadcastImageSyncUpdate(update);
        }
    }

    private void syncAuthoritativeImageState() {
        ClinkServer currentServer = server;
        if (currentServer == null) {
            return;
        }
        final boolean[] changed = new boolean[1];
        ClinkServer.ImageSyncUpdate update = currentServer.stageImageSyncUpdate(() -> {
            boolean confirmed = ClinkPrefs.isSyncImages(this);
            SyncCore currentCore = core;
            if (currentCore != null) {
                currentCore.setSyncImages(confirmed);
            }
            changed[0] = (confirmed != currentServer.isImageSyncEnabled());
            return confirmed;
        });
        if (changed[0]) {
            currentServer.broadcastImageSyncUpdate(update);
        }
    }

    private void applyPendingPairing() {
        PendingPairing request = pending;
        pending = null;
        ClinkServer current = server;
        if (destroyed || request == null || current == null) {
            if (request != null) {
                Arrays.fill(request.secret, (byte) 0);
            }
            return;
        }
        try {
            lastPairingResult = null;
            replacingPairingWindow = true;
            try {
                current.openPairingWindow(request.secret, request.expiresAtSeconds);
            } finally {
                replacingPairingWindow = false;
            }
            windowOpen = true;
            lastPairingResult = null;
        } finally {
            Arrays.fill(request.secret, (byte) 0);
        }
        notifyListeners();
    }

    // ---- Server events ----

    private final class Events implements ServerListener {
        @Override
        public void onSessionOpened(PairedDesktop desktop) {
            if (instance != ClinkService.this) {
                return;
            }
            int count;
            String label;
            synchronized (CONNECTED_DESKTOPS) {
                CONNECTED_DESKTOPS.put(desktop.desktopId, desktop.name);
                count = CONNECTED_DESKTOPS.size();
                label = formatConnectedDesktopLabelLocked();
            }
            SESSIONS.set(count);
            SyncCore current = core;
            if (current != null) {
                current.setOnline(true);
            }
            ClinkClipboardBridge currentBridge = bridge;
            if (currentBridge != null) {
                currentBridge.flushPendingOnReconnect();
            }
            updateNotification("Linked to " + (label != null ? label : desktop.name));
            notifyListeners();
        }

        @Override
        public void onSessionClosed(PairedDesktop desktop) {
            if (instance != ClinkService.this) {
                return;
            }
            int left;
            String label;
            synchronized (CONNECTED_DESKTOPS) {
                CONNECTED_DESKTOPS.remove(desktop.desktopId);
                left = CONNECTED_DESKTOPS.size();
                label = formatConnectedDesktopLabelLocked();
            }
            SESSIONS.set(left);
            SyncCore current = core;
            if (current != null) {
                current.setOnline(left > 0);
            }
            if (left == 0) {
                updateNotification("Waiting for your computer");
            } else if (label != null) {
                updateNotification("Linked to " + label);
            }
            notifyListeners();
        }

        @Override
        public void onPaired(PairedDesktop desktop) {
            if (instance != ClinkService.this || destroyed) {
                return;
            }
            lastPairedName = desktop.name;
            notifyListeners();
        }

        @Override
        public void onPairingWindowClosed(String reason) {
            if (instance != ClinkService.this || destroyed || replacingPairingWindow) {
                return;
            }
            windowOpen = false;
            lastPairingResult = reason;
            notifyListeners();
        }

        @Override
        public void onRevoked(String desktopId) {
            if (instance != ClinkService.this || destroyed) {
                return;
            }
            notifyListeners();
        }

        @Override
        public boolean onSetImageSync(PairedDesktop from, boolean enabled) {
            if (instance != ClinkService.this) {
                return ClinkPrefs.isSyncImages(ClinkService.this);
            }
            ClinkPrefs.setSyncImages(ClinkService.this, enabled);
            boolean confirmed = ClinkPrefs.isSyncImages(ClinkService.this);
            SyncCore current = core;
            if (current != null) {
                current.setSyncImages(confirmed);
            }
            notifyListeners();
            return confirmed;
        }

        @Override
        public void onClipText(PairedDesktop from, String id, String origin, String hash, long ts,
                String text) {
            ClinkClipboardBridge current = bridge;
            if (instance == ClinkService.this && current != null && ClinkPrefs.isEnabled(ClinkService.this)) {
                current.onRemoteText(id, origin, hash, text);
            }
        }

        @Override
        public void onClipImage(PairedDesktop from, String id, String origin, String hash, long ts,
                String mime, int width, int height, byte[] bytes) {
            ClinkClipboardBridge current = bridge;
            if (instance == ClinkService.this && current != null && ClinkPrefs.isEnabled(ClinkService.this)
                    && ClinkPrefs.isSyncImages(ClinkService.this)) {
                current.onRemoteImage(id, origin, hash, mime, width, height, bytes);
            }
        }
    }
}
