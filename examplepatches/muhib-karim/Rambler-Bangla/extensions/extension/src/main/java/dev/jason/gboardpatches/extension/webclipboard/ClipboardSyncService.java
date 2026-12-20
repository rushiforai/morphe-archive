package dev.jason.gboardpatches.extension.webclipboard;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.net.Uri;
import android.os.*;
import android.util.Log;
import android.widget.Toast;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsActivity;

public final class ClipboardSyncService extends Service {
    private static final String TAG = "GboardWebClipboard", LOG_PREFIX = "[gboard-clipboard-sync]", SERVICE_LABEL = "Web Clipboard";
    private static final String BIND_FAILED_TOAST = "Web Clipboard could not start on this port.";
    private static final String ACTION_START_OR_UPDATE = "dev.jason.gboardpatches.extension.webclipboard.action.START_OR_UPDATE";
    private static final String ACTION_STOP = "dev.jason.gboardpatches.extension.webclipboard.action.STOP";
    private static final String ACTION_LOCAL_CLIP = "dev.jason.gboardpatches.extension.webclipboard.action.LOCAL_CLIP";
    private static final String EXTRA_TEXT = "text", NOTIFICATION_CHANNEL_ID = "web_clipboard", INCOMING_IMAGE_DIR_NAME = "clipboard_image";
    static final String EXTRA_IS_SENSITIVE = GboardWebClipboardCaptureBootstrap.EXTRA_IS_SENSITIVE;
    static final String INCOMING_IMAGE_PREFIX = "web-clip-";
    private static final int NOTIFICATION_ID = 1002, MAX_INCOMING_IMAGE_FILES = 20;
    private static final long DUPLICATE_SUPPRESSION_WINDOW_MS = 750L;
    private static final AtomicLong START_COMMAND_SEQUENCE = new AtomicLong(1L), INCOMING_IMAGE_SEQUENCE = new AtomicLong(1L), LAST_HISTORY_CLIP_ID = new AtomicLong(0L);
    private static volatile ClipboardSyncService activeService;
    private static volatile ClipboardSyncWebPortal activePortal;

    private final Object incomingImageFileLock = new Object(), lastPublishedLock = new Object();
    private final WebClipboardEchoSuppressor webClipboardEchoSuppressor = new WebClipboardEchoSuppressor(DUPLICATE_SUPPRESSION_WINDOW_MS);
    private final WebClipboardEchoSuppressor webImageEchoSuppressor = new WebClipboardEchoSuppressor(DUPLICATE_SUPPRESSION_WINDOW_MS);
    private final ExecutorService clipboardPublishExecutor = Executors.newSingleThreadExecutor();
    private ClipboardManager serviceClipboardManager;
    private ClipboardManager.OnPrimaryClipChangedListener serviceClipboardListener;
    private boolean foregroundRefused, currentPairingRequired;
    private volatile ClipboardSyncWebPortal webPortal;
    private int currentPortalPort;
    private String currentPairingCode = WebClipboardPreferences.DEFAULT_PAIRING_CODE, currentLoopbackIngressToken = WebClipboardPreferences.DEFAULT_LOOPBACK_INGRESS_TOKEN;
    private String lastPublishedText = "", lastPublishedImageHash = "";
    private long lastPublishedAtElapsedMs, lastPublishedImageAtElapsedMs;

    public static void startOrUpdate(Context context) {
        if (context != null && WebClipboardLocalNetworkPermission.isGranted(context)) dispatch(context, ACTION_START_OR_UPDATE, null, false);
    }

    public static void requestStop(Context context) { if (context != null) dispatch(context, ACTION_STOP, null, true); }

    public static void submitLocalClipboard(Context context, String text) {
        if (context != null && hasText(text) && !isManualIncognitoActive()) dispatch(context, ACTION_LOCAL_CLIP, text, false);
    }

    private static void dispatch(Context context, String action, String extraText, boolean stopOnError) {
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        Intent i = new Intent(app, ClipboardSyncService.class).setAction(action);
        if (extraText != null) i.putExtra(EXTRA_TEXT, extraText);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) app.startForegroundService(i);
            else app.startService(i);
        } catch (Throwable t) {
            Log.w(TAG, "Failed service action " + action, t);
            if (stopOnError) app.stopService(new Intent(app, ClipboardSyncService.class));
        }
    }

    public static List<ClipboardSyncWebPortal.ConnectedClientSnapshot> getConnectedClientSnapshots() {
        ClipboardSyncWebPortal p = activePortal;
        return p == null ? Collections.emptyList() : p.getConnectedClients();
    }

    public static List<WebClipboardPairingGuard.ActiveBlock> getActivePairingBlocks() {
        ClipboardSyncWebPortal p = activePortal;
        return p == null ? Collections.emptyList() : p.getActivePairingBlocks();
    }

    public static boolean kickConnectedClient(String clientId) { ClipboardSyncWebPortal p = activePortal; return p != null && p.kickClient(clientId); }

    public static boolean publishPhoneClipboardIfActive(String text) {
        ClipboardSyncService s = activeService;
        if (s == null || s.webPortal == null || !hasText(text) || isManualIncognitoActive()) return false;
        s.publishClipboardToPortal(text);
        return true;
    }

    @Override
    public void onCreate() {
        try {
            super.onCreate();
            activeService = this;
            ensureNotificationChannel();
            try { startForeground("Starting Web Clipboard"); }
            catch (RuntimeException e) { foregroundRefused = true; stopSelf(); return; }
            WebClipboardTileController.markRuntimeActive(this, false);
            registerClipboardListener();
            refreshWebPortal();
        } catch (Throwable t) { Log.w(TAG, "Web Clipboard service onCreate failed", t); stopSelf(); }
    }

    @Override
    public void onTimeout(int startId, int fgsType) {
        try { Log.w(TAG, LOG_PREFIX + " foreground service timeout type=" + fgsType); stopWebPortal(); } catch (Throwable ignored) {}
        stopSelf();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            if (foregroundRefused) { stopSelf(); return START_NOT_STICKY; }
            String action = intent != null ? intent.getAction() : ACTION_START_OR_UPDATE;
            START_COMMAND_SEQUENCE.getAndIncrement();
            if (ACTION_STOP.equals(action)) {
                SharedPreferences prefs = WebClipboardPreferences.preferences(this);
                if (!WebClipboardTileController.shouldStopService(prefs)) { refreshWebPortal(); return START_STICKY; }
                stopSelf();
                return START_NOT_STICKY;
            }
            if (ACTION_LOCAL_CLIP.equals(action)) {
                String text = intent != null ? intent.getStringExtra(EXTRA_TEXT) : null;
                if (!isManualIncognitoActive() && hasText(text)) publishClipboardToPortal(text);
            }
            refreshWebPortal();
            return START_STICKY;
        } catch (Throwable t) { Log.w(TAG, "Web Clipboard service onStartCommand failed", t); return START_NOT_STICKY; }
    }

    @Override
    public void onDestroy() {
        try {
            if (activeService == this) activeService = null;
            unregisterClipboardListener();
            clipboardPublishExecutor.shutdownNow();
            stopWebPortal();
            WebClipboardTileController.requestTileRefresh(this);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) stopForeground(STOP_FOREGROUND_REMOVE);
            else stopForeground(true);
        } catch (Throwable t) { Log.w(TAG, "Web Clipboard service onDestroy cleanup failed", t); }
        finally { super.onDestroy(); }
    }

    @Override public IBinder onBind(Intent intent) { return null; }

    private void refreshWebPortal() {
        SharedPreferences prefs = WebClipboardPreferences.preferences(this);
        boolean enabled = WebClipboardPreferences.isEnabled(prefs), pairingReq = WebClipboardPreferences.isPairingRequired(prefs);
        int port = WebClipboardPreferences.getPort(prefs);
        String code = WebClipboardPreferences.getPairingCode(prefs), token = WebClipboardPreferences.getLoopbackIngressToken(prefs);
        boolean needsRestart = webPortal == null || currentPortalPort != port || currentPairingRequired != pairingReq
                || !currentPairingCode.equals(code) || !currentLoopbackIngressToken.equals(token);
        if (!WebClipboardLocalNetworkPermission.isGranted(this)) { stopWebPortal(); WebClipboardTileController.markRuntimeActive(this, false); stopSelf(); return; }
        if (!enabled) { stopWebPortal(); stopSelf(); return; }
        if (needsRestart) { stopWebPortal(); if (!startWebPortal(port, pairingReq, code, token)) return; }
        else WebClipboardTileController.markRuntimeActive(this, true);
        updateNotification("Open " + firstUrl(port)); WebClipboardTileController.requestTileRefresh(this);
    }

    private boolean startWebPortal(int port, boolean pairingReq, String pairingCode, String token) {
        ClipboardSyncWebPortal.ClipboardBridge bridge = new ClipboardSyncWebPortal.ClipboardBridge() {
            @Override public void applyDesktopClipboard(String text) { applyWebClipboardToPhone(text); }
            @Override public void applyDesktopClipboardImage(byte[] bytes, String mime, String name) { applyWebClipboardImageToPhone(bytes, mime, name); }
        };
        ClipboardSyncWebPortal portal = new ClipboardSyncWebPortal(port, bridge, ClipboardSyncWebPortal.WebAssets.from(this),
                new File(getCacheDir(), "web-clipboard-media"), new ClipboardSyncWebPortal.SecurityConfig(pairingReq, pairingCode, token));
        Context app = getApplicationContext() != null ? getApplicationContext() : this;
        portal.setPairingBlockListener((source, at) -> WebClipboardPreferences.recordPairingBlock(WebClipboardPreferences.preferences(app), source, at));
        try {
            portal.start();
            webPortal = portal; activePortal = portal;
            currentPortalPort = port; currentPairingRequired = pairingReq; currentPairingCode = pairingCode; currentLoopbackIngressToken = token;
            seedPortalFromCurrentClipboard(portal); WebClipboardTileController.markRuntimeActive(this, true);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Failed to start Web Clipboard portal", t); portal.stop();
            SharedPreferences prefs = WebClipboardPreferences.preferences(this);
            WebClipboardTileController.setEnabled(prefs, false); WebClipboardTileController.setRuntimeActive(prefs, false);
            new android.os.Handler(android.os.Looper.getMainLooper()).post(
                    () -> Toast.makeText(getApplicationContext(), BIND_FAILED_TOAST, Toast.LENGTH_LONG).show());
            WebClipboardTileController.requestTileRefresh(this); stopSelf();
            return false;
        }
    }

    private void stopWebPortal() {
        ClipboardSyncWebPortal p = webPortal; webPortal = null;
        if (activePortal == p) activePortal = null;
        currentPortalPort = 0; currentPairingRequired = false;
        currentPairingCode = WebClipboardPreferences.DEFAULT_PAIRING_CODE; currentLoopbackIngressToken = WebClipboardPreferences.DEFAULT_LOOPBACK_INGRESS_TOKEN;
        if (p != null) p.stop();
        WebClipboardTileController.markRuntimeActive(this, false);
    }

    private void registerClipboardListener() {
        ClipboardManager cm = getSystemService(ClipboardManager.class);
        if (cm == null) return;
        ClipboardManager.OnPrimaryClipChangedListener listener = () -> {
            try { dispatchPrimaryClip(cm, null); }
            catch (Throwable t) { Log.w(TAG, LOG_PREFIX + " clipboard listener callback failed", t); }
        };
        try { cm.addPrimaryClipChangedListener(listener); serviceClipboardManager = cm; serviceClipboardListener = listener; }
        catch (Throwable t) { Log.w(TAG, "Failed to register clipboard listener", t); }
    }

    private void unregisterClipboardListener() {
        if (serviceClipboardManager != null && serviceClipboardListener != null) {
            try { serviceClipboardManager.removePrimaryClipChangedListener(serviceClipboardListener); } catch (Throwable ignored) {}
        }
        serviceClipboardManager = null;
        serviceClipboardListener = null;
    }

    private void applyWebClipboardToPhone(String text) {
        ClipboardManager cm = hasText(text) ? resolveClipboardManager() : null;
        if (cm == null) return;
        try { webClipboardEchoSuppressor.markWebApplied(text, SystemClock.elapsedRealtime()); cm.setPrimaryClip(ClipData.newPlainText(ClipboardSyncIngressContract.WEB_CLIPBOARD_LABEL, text)); }
        catch (Throwable t) { webClipboardEchoSuppressor.clearWebApplied(); Log.w(TAG, "Failed to apply web clipboard", t); return; }
        updateNotification("Clipboard applied from Web");
    }

    private void applyWebClipboardImageToPhone(byte[] imageBytes, String mimeType, String fileName) {
        if (imageBytes == null || imageBytes.length == 0 || imageBytes.length > WebClipboardMediaStore.MAX_IMAGE_BYTES) throw new IllegalArgumentException("Invalid clipboard image payload");
        String resolvedMime = WebClipboardMediaStore.detectMimeType(imageBytes, mimeType);
        if (resolvedMime == null) throw new IllegalArgumentException("Unsupported clipboard image type");
        ClipboardManager cm = resolveClipboardManager(); if (cm == null) throw new IllegalStateException("ClipboardManager unavailable");
        long ts = nextMonotonicClipTimestampMs(System.currentTimeMillis());
        File target = writeIncomingImageFile(imageBytes, resolvedMime, ts);
        Uri uri = new Uri.Builder().scheme("content").authority(getPackageName() + ".fileprovider").appendPath(INCOMING_IMAGE_DIR_NAME).appendPath(target.getName()).build();
        try {
            webImageEchoSuppressor.markWebApplied(WebClipboardMediaStore.sha256Hex(imageBytes), SystemClock.elapsedRealtime());
            cm.setPrimaryClip(new ClipData(new ClipDescription(ClipboardSyncIngressContract.WEB_CLIPBOARD_LABEL, new String[]{resolvedMime}), new ClipData.Item(uri)));
        } catch (Throwable t) { throw new IllegalStateException("Failed to apply web clipboard image", t); }
        insertImageIntoClipboardHistoryBestEffort(uri, ts); updateNotification("Image applied from Web");
    }

    private ClipboardManager resolveClipboardManager() { return serviceClipboardManager != null ? serviceClipboardManager : getSystemService(ClipboardManager.class); }
    static long nextMonotonicClipTimestampMs(long nowMs) { return LAST_HISTORY_CLIP_ID.updateAndGet(prev -> Math.max(Math.max(1L, nowMs), prev + 1L)); }

    private File writeIncomingImageFile(byte[] imageBytes, String mimeType, long timestampMs) {
        synchronized (incomingImageFileLock) {
            File dir = new File(getFilesDir(), INCOMING_IMAGE_DIR_NAME);
            if (!dir.exists() && !dir.mkdirs() && !dir.isDirectory()) throw new IllegalStateException("Unable to create incoming image directory");
            File target = new File(dir, INCOMING_IMAGE_PREFIX + timestampMs + "-" + INCOMING_IMAGE_SEQUENCE.getAndIncrement() + WebClipboardMediaStore.extensionForMimeType(mimeType));
            try (FileOutputStream out = new FileOutputStream(target)) { out.write(imageBytes); out.flush(); }
            catch (Throwable t) { throw new IllegalStateException("Failed to write incoming image file", t); }
            File[] files = dir.listFiles((d, name) -> name != null && name.startsWith(INCOMING_IMAGE_PREFIX));
            if (files != null && files.length > MAX_INCOMING_IMAGE_FILES) {
                Arrays.sort(files, Comparator.comparingLong(File::lastModified).thenComparing(File::getName).reversed());
                String keepName = target.getName(); int kept = 0;
                for (File f : files) { if (keepName.equals(f.getName()) || kept < MAX_INCOMING_IMAGE_FILES) kept++; else try { f.delete(); } catch (Throwable ignored) {} }
            }
            return target;
        }
    }

    private void insertImageIntoClipboardHistoryBestEffort(Uri contentUri, long timestampMs) {
        if (contentUri == null) return;
        try {
            Uri clipsUri = new Uri.Builder().scheme("content").authority(getPackageName() + ".clipboard_content").appendPath("clips").build();
            ContentValues v = new ContentValues();
            v.put("_id", timestampMs); v.put("text", ""); v.put("html_text", ""); v.put("timestamp", timestampMs);
            v.put("item_type", 0); v.put("entity_type", 0); v.put("uri", contentUri.toString()); v.put("sensitive", false);
            getContentResolver().insert(clipsUri, v);
        } catch (Throwable t) { Log.w(TAG, LOG_PREFIX + " clipboard history image insert skipped", t); }
    }

    private void seedPortalFromCurrentClipboard(ClipboardSyncWebPortal portal) {
        if (portal != null) dispatchPrimaryClip(resolveClipboardManager(), portal);
    }

    private void dispatchPrimaryClip(ClipboardManager cm, ClipboardSyncWebPortal seedPortal) {
        if (isManualIncognitoActive()) return;
        ClipData clip = currentPrimaryClip(cm);
        if (clip == null || GboardWebClipboardCaptureBootstrap.isWebClipboardEcho(clip) || isSensitiveClip(clip)) return;
        Uri img = GboardWebClipboardCaptureBootstrap.extractImageClipUri(this, clip);
        if (img != null) {
            publishClipboardImageUriToPortal(img, GboardWebClipboardCaptureBootstrap.resolveImageClipMimeType(this, clip, img));
            return;
        }
        CharSequence cs = extractClipboardText(clip);
        if (cs == null || cs.length() == 0) return;
        String text = cs.toString();
        if (seedPortal != null) {
            synchronized (lastPublishedLock) { lastPublishedText = text; lastPublishedAtElapsedMs = SystemClock.elapsedRealtime(); }
            seedPortal.publishPhoneClipboard(text);
        } else if (!webClipboardEchoSuppressor.shouldSuppressClipboardEvent(text, SystemClock.elapsedRealtime())) {
            publishClipboardToPortal(text);
        }
    }

    private void publishClipboardImageUriToPortal(Uri imageUri, String declaredMimeType) {
        if (imageUri == null || isManualIncognitoActive()) return;
        try {
            clipboardPublishExecutor.execute(() -> {
                try {
                    ClipboardSyncWebPortal portal = webPortal;
                    if (portal == null || isManualIncognitoActive()) return;
                    byte[] bytes = GboardWebClipboardCaptureBootstrap.readUriBytesBounded(this, imageUri, WebClipboardMediaStore.MAX_IMAGE_BYTES);
                    String mime = bytes == null || bytes.length == 0 ? null : WebClipboardMediaStore.detectMimeType(bytes, declaredMimeType);
                    if (mime == null) return;
                    String sha = WebClipboardMediaStore.sha256Hex(bytes); long now = SystemClock.elapsedRealtime();
                    if (webImageEchoSuppressor.shouldSuppressClipboardEvent(sha, now)
                            || (sha.equals(lastPublishedImageHash) && now - lastPublishedImageAtElapsedMs <= DUPLICATE_SUPPRESSION_WINDOW_MS)) return;
                    lastPublishedImageHash = sha; lastPublishedImageAtElapsedMs = now;
                    if (portal.publishPhoneClipboardImage(bytes, mime, imageUri.getLastPathSegment())) updateNotification("Image available");
                } catch (Throwable t) { Log.w(TAG, LOG_PREFIX + " failed to publish image", t); }
            });
        } catch (RejectedExecutionException ignored) {}
    }
    private ClipData currentPrimaryClip(ClipboardManager cm) { try { return cm != null && cm.hasPrimaryClip() ? cm.getPrimaryClip() : null; } catch (Throwable ignored) { return null; } }
    static boolean isSensitiveClip(ClipData clipData) { return GboardWebClipboardCaptureBootstrap.isSensitiveClip(clipData); }
    static boolean isManualIncognitoActive() { return GboardWebClipboardCaptureBootstrap.isManualIncognitoActive(); }
    private void publishClipboardToPortal(String text) {
        if (!hasText(text) || isManualIncognitoActive()) return;
        try {
            clipboardPublishExecutor.execute(() -> {
                ClipboardSyncWebPortal portal = webPortal;
                if (portal == null || !hasText(text) || isManualIncognitoActive()) return;
                long now = SystemClock.elapsedRealtime();
                synchronized (lastPublishedLock) {
                    if (text.equals(lastPublishedText) && now - lastPublishedAtElapsedMs <= DUPLICATE_SUPPRESSION_WINDOW_MS) return;
                    lastPublishedText = text; lastPublishedAtElapsedMs = now;
                }
                portal.publishPhoneClipboard(text); updateNotification("Clipboard available");
            });
        } catch (RejectedExecutionException ignored) {}
    }
    private CharSequence extractClipboardText(ClipData clip) {
        try { return clip != null && clip.getItemCount() > 0 && !isSensitiveClip(clip) ? clip.getItemAt(0).coerceToText(this) : null; } catch (Throwable ignored) { return null; }
    }

    private void startForeground(String statusText) {
        Notification n = buildNotification(statusText);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) startForeground(NOTIFICATION_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE);
        else startForeground(NOTIFICATION_ID, n);
    }
    private void updateNotification(String s) { NotificationManager nm = getSystemService(NotificationManager.class); if (nm != null) nm.notify(NOTIFICATION_ID, buildNotification(s)); }
    private Notification buildNotification(String statusText) {
        PendingIntent pi = PendingIntent.getActivity(this, 0, new Intent(this, GboardPatchesSettingsActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ? new Notification.Builder(this, NOTIFICATION_CHANNEL_ID) : new Notification.Builder(this);
        return b.setContentTitle(SERVICE_LABEL).setContentText(statusText).setSmallIcon(android.R.drawable.stat_notify_sync).setContentIntent(pi).setOngoing(true).build();
    }
    private void ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm == null) return;
        NotificationChannel ch = new NotificationChannel(NOTIFICATION_CHANNEL_ID, SERVICE_LABEL, NotificationManager.IMPORTANCE_LOW);
        ch.setDescription("Foreground status for the phone-hosted Web Clipboard service."); nm.createNotificationChannel(ch);
    }
    private String firstUrl(int port) { List<String> u = WebClipboardEndpointResolver.resolveUrls(port); return u.isEmpty() ? "http://<phone LAN IP>:" + port + "/" : u.get(0); }
    private static boolean hasText(String s) { return s != null && !s.isEmpty(); }
}
