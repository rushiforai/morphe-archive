package app.morphe.extension.newx.updates;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import app.morphe.extension.newx.misc.NewXInAppNotification;
import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.newx.settings.NewXSettingsActivity;
import app.morphe.extension.shared.StringRef;
import app.morphe.extension.shared.Utils;

/**
 * Coordinates automatic background update checks, notifications, and 1-tap APK installation
 * for X Enhanced.
 */
public final class AppUpdateManager {
    public enum State {
        IDLE,
        CHECKING,
        UP_TO_DATE,
        UPDATE_AVAILABLE,
        NEEDS_INSTALL_PERMISSION,
        DOWNLOADING,
        VERIFYING,
        INSTALLING,
        ERROR
    }

    public interface Listener {
        void onUpdateStateChanged(Snapshot snapshot);
    }

    public static final class Snapshot {
        public final State state;
        public final String installedPatchVersion;
        public final String installedAppVersion;
        public final String packageName;
        public final boolean directFeedConfigured;
        public final boolean canInstallPackages;
        @Nullable
        public final UpdateManifest manifest;
        @Nullable
        public final UpdateManifest.ArtifactMatch match;
        public final long downloadedBytes;
        public final long totalBytes;
        public final long lastCheckMs;
        @Nullable
        public final String errorMessage;

        Snapshot(
                State state,
                String installedPatchVersion,
                String installedAppVersion,
                String packageName,
                boolean directFeedConfigured,
                boolean canInstallPackages,
                @Nullable UpdateManifest manifest,
                @Nullable UpdateManifest.ArtifactMatch match,
                long downloadedBytes,
                long totalBytes,
                long lastCheckMs,
                @Nullable String errorMessage
        ) {
            this.state = state;
            this.installedPatchVersion = installedPatchVersion;
            this.installedAppVersion = installedAppVersion;
            this.packageName = packageName;
            this.directFeedConfigured = directFeedConfigured;
            this.canInstallPackages = canInstallPackages;
            this.manifest = manifest;
            this.match = match;
            this.downloadedBytes = downloadedBytes;
            this.totalBytes = totalBytes;
            this.lastCheckMs = lastCheckMs;
            this.errorMessage = errorMessage;
        }
    }

    private static final String CHANNEL_ID = "x_enhanced_updates";
    private static final int NOTIFICATION_ID = 0x58455550;
    private static final long AUTO_CHECK_DELAY_MS = 6_000L;
    private static final String UPDATE_CACHE_DIR = "x_enhanced_updates";
    private static final String PENDING_APK_NAME = "pending_update.apk";

    private static final AppUpdateManager INSTANCE = new AppUpdateManager();
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "x-enhanced-updater");
        thread.setDaemon(true);
        return thread;
    });

    private final Object stateLock = new Object();
    private final CopyOnWriteArrayList<Listener> listeners = new CopyOnWriteArrayList<>();
    private final AtomicBoolean autoCheckScheduled = new AtomicBoolean(false);
    private volatile AtomicBoolean currentCancelFlag;
    private volatile boolean pendingInstallAfterPermission;

    private Snapshot currentSnapshot = new Snapshot(
            State.IDLE,
            "",
            "",
            "",
            false,
            true,
            null,
            null,
            0L,
            0L,
            0L,
            null
    );

    private AppUpdateManager() {
    }

    public static AppUpdateManager getInstance() {
        return INSTANCE;
    }

    /** Called from {@code NewXSettingsHost.install()} at startup. Safe and idempotent. */
    public static void onHostInstalled() {
        if (!AppUpdateConfig.isPatchEnabled()) return;
        if (!INSTANCE.autoCheckScheduled.compareAndSet(false, true)) return;

        try {
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                Context context = safeAppContext(Utils.getContext());
                if (context == null) return;
                long now = System.currentTimeMillis();
                if (!AppUpdateConfig.shouldRunAutoCheck(context, now)) return;
                if (!isNetworkConnected(context)) return;
                INSTANCE.checkForUpdates(context, false);
            }, AUTO_CHECK_DELAY_MS);
        } catch (Throwable ignored) {
            // Never interfere with app startup.
        }
    }

    public void addListener(Context context, Listener listener) {
        if (listener == null) return;
        refreshEnvironmentMetadata(context);
        listeners.addIfAbsent(listener);
        listener.onUpdateStateChanged(snapshot());
    }

    public void removeListener(Listener listener) {
        if (listener != null) listeners.remove(listener);
    }

    public Snapshot snapshot() {
        synchronized (stateLock) {
            return currentSnapshot;
        }
    }

    public void refreshEnvironmentMetadata(Context context) {
        Context appContext = safeAppContext(context);
        if (appContext == null) return;
        synchronized (stateLock) {
            Snapshot prev = currentSnapshot;
            currentSnapshot = new Snapshot(
                    prev.state,
                    AppUpdateConfig.installedPatchVersion(),
                    ApkInstallerHelper.readInstalledVersionName(appContext),
                    appContext.getPackageName(),
                    AppUpdateConfig.isDirectFeedConfigured(appContext),
                    ApkInstallerHelper.hasInstallPackagesPermission(appContext),
                    prev.manifest,
                    prev.match,
                    prev.downloadedBytes,
                    prev.totalBytes,
                    AppUpdateConfig.getLastCheckMs(appContext),
                    prev.errorMessage
            );
        }
        notifyListeners();
    }

    public void checkForUpdates(Context context, boolean manual) {
        Context appContext = safeAppContext(context);
        if (appContext == null) return;

        synchronized (stateLock) {
            State s = currentSnapshot.state;
            if (s == State.CHECKING || s == State.DOWNLOADING || s == State.VERIFYING || s == State.INSTALLING) {
                return;
            }
            updateStateLocked(
                    State.CHECKING,
                    appContext,
                    currentSnapshot.manifest,
                    currentSnapshot.match,
                    0L,
                    0L,
                    null
            );
        }
        notifyListeners();

        EXECUTOR.execute(() -> performCheck(appContext, manual));
    }

    public void startDownloadAndInstall(Context context) {
        Context appContext = safeAppContext(context);
        if (appContext == null) return;

        UpdateManifest manifest;
        UpdateManifest.ArtifactMatch match;
        synchronized (stateLock) {
            manifest = currentSnapshot.manifest;
            match = currentSnapshot.match;
            if (currentSnapshot.state == State.DOWNLOADING
                    || currentSnapshot.state == State.VERIFYING
                    || currentSnapshot.state == State.INSTALLING) {
                return;
            }
        }
        if (manifest == null || match == null || match.artifact == null
                || match.status != UpdateManifest.MatchStatus.READY_IN_PLACE) {
            return;
        }

        if (!ApkInstallerHelper.hasInstallPackagesPermission(appContext)) {
            updateState(
                    State.ERROR,
                    appContext,
                    manifest,
                    match,
                    0L,
                    0L,
                    strOrFallback(
                            "piko_newx_app_updates_mount_note",
                            "Root Mount installs cannot self-update via Android installer. Use Morphe Manager to update."
                    )
            );
            return;
        }

        if (!ApkInstallerHelper.canRequestPackageInstalls(appContext)) {
            pendingInstallAfterPermission = true;
            updateState(State.NEEDS_INSTALL_PERMISSION, appContext, manifest, match, 0L, 0L, null);
            return;
        }
        pendingInstallAfterPermission = false;

        AtomicBoolean cancelFlag = new AtomicBoolean(false);
        currentCancelFlag = cancelFlag;
        UpdateManifest.Artifact artifact = match.artifact;
        updateState(State.DOWNLOADING, appContext, manifest, match, 0L, artifact.sizeBytes, null);

        EXECUTOR.execute(() -> performDownloadAndInstall(appContext, manifest, match, cancelFlag));
    }

    public void resumePendingInstallIfPermitted(Context context) {
        Context appContext = safeAppContext(context);
        if (appContext == null || !pendingInstallAfterPermission) return;
        pendingInstallAfterPermission = false;
        if (ApkInstallerHelper.canRequestPackageInstalls(appContext)) {
            startDownloadAndInstall(appContext);
        }
    }

    public void markPendingPermissionRequest() {
        pendingInstallAfterPermission = true;
    }

    public void clearPendingPermissionRequest() {
        pendingInstallAfterPermission = false;
    }

    public void cancelDownload() {
        pendingInstallAfterPermission = false;
        AtomicBoolean flag = currentCancelFlag;
        if (flag != null) flag.set(true);
    }

    void onInstallResult(boolean success, @Nullable String errorMessage) {
        Snapshot prev = snapshot();
        State nextState = success ? State.UP_TO_DATE
                : (prev.manifest != null ? State.UPDATE_AVAILABLE : State.ERROR);
        synchronized (stateLock) {
            currentSnapshot = new Snapshot(
                    nextState,
                    prev.installedPatchVersion,
                    prev.installedAppVersion,
                    prev.packageName,
                    prev.directFeedConfigured,
                    prev.canInstallPackages,
                    prev.manifest,
                    prev.match,
                    0L,
                    0L,
                    prev.lastCheckMs,
                    success ? null : errorMessage
            );
        }
        notifyListeners();
    }

    void cleanupPendingFile(Context context) {
        Context appContext = safeAppContext(context);
        if (appContext == null) return;
        ApkInstallerHelper.deleteQuietly(pendingApkFile(appContext));
    }

    private void performCheck(Context appContext, boolean manual) {
        try {
            String feedUrl = AppUpdateConfig.effectiveFeedUrl(appContext);
            String queryUrl = feedUrl.isEmpty() ? AppUpdateConfig.GITHUB_LATEST_RELEASE_URL : feedUrl;
            String body = ApkInstallerHelper.fetchUrl(queryUrl);
            UpdateManifest manifest = UpdateManifest.parse(body);

            long now = System.currentTimeMillis();
            AppUpdateConfig.setLastCheckMs(appContext, now);

            String installedPatch = AppUpdateConfig.installedPatchVersion();
            String installedApp = ApkInstallerHelper.readInstalledVersionName(appContext);
            String packageName = appContext.getPackageName();
            String certSha256 = ApkInstallerHelper.readInstalledSigningCertSha256(appContext);
            long versionCode = ApkInstallerHelper.readInstalledVersionCode(appContext);

            boolean available = manifest.isUpdateAvailable(installedPatch, installedApp);
            UpdateManifest.ArtifactMatch match = manifest.selectArtifact(
                    packageName,
                    ApkInstallerHelper.supportedAbis(),
                    certSha256,
                    versionCode
            );

            State nextState = available ? State.UPDATE_AVAILABLE : State.UP_TO_DATE;
            updateState(nextState, appContext, manifest, match, 0L, 0L, null);

            if (!manual && available) {
                String key = manifest.notificationKey();
                if (!key.equals(AppUpdateConfig.getLastNotifiedKey(appContext))) {
                    AppUpdateConfig.setLastNotifiedKey(appContext, key);
                    notifyUpdateAvailable(appContext, manifest);
                }
            }
        } catch (Throwable t) {
            NewXLogger.printException(() -> "Update check failed", t);
            if (manual) {
                String msg = t.getMessage();
                updateState(
                        State.ERROR,
                        appContext,
                        currentSnapshot.manifest,
                        currentSnapshot.match,
                        0L,
                        0L,
                        msg != null && !msg.isEmpty() ? msg : "Update check failed"
                );
            } else {
                synchronized (stateLock) {
                    if (currentSnapshot.state == State.CHECKING) {
                        updateStateLocked(
                                currentSnapshot.manifest != null ? State.UPDATE_AVAILABLE : State.IDLE,
                                appContext,
                                currentSnapshot.manifest,
                                currentSnapshot.match,
                                0L,
                                0L,
                                null
                        );
                    }
                }
                notifyListeners();
            }
        }
    }

    private void performDownloadAndInstall(
            Context appContext,
            UpdateManifest manifest,
            UpdateManifest.ArtifactMatch match,
            AtomicBoolean cancelFlag
    ) {
        UpdateManifest.Artifact artifact = match.artifact;
        if (artifact == null) return;

        File apkFile = pendingApkFile(appContext);
        try {
            final long[] lastNotifyTime = {0L};
            ApkInstallerHelper.downloadAndVerifyApk(
                    artifact.apkUrl,
                    artifact.sha256,
                    apkFile,
                    (downloaded, total) -> {
                        long effectiveTotal = total > 0 ? total : artifact.sizeBytes;
                        long now = System.currentTimeMillis();
                        if (now - lastNotifyTime[0] >= 120L || (effectiveTotal > 0 && downloaded >= effectiveTotal)) {
                            lastNotifyTime[0] = now;
                            updateState(
                                    State.DOWNLOADING,
                                    appContext,
                                    manifest,
                                    match,
                                    downloaded,
                                    effectiveTotal,
                                    null
                            );
                        }
                    },
                    cancelFlag
            );

            if (cancelFlag.get()) {
                ApkInstallerHelper.deleteQuietly(apkFile);
                updateState(State.UPDATE_AVAILABLE, appContext, manifest, match, 0L, 0L, null);
                return;
            }

            updateState(
                    State.VERIFYING,
                    appContext,
                    manifest,
                    match,
                    artifact.sizeBytes,
                    artifact.sizeBytes,
                    null
            );

            String installedCert = ApkInstallerHelper.readInstalledSigningCertSha256(appContext);
            String expectedCert = !artifact.certSha256.isEmpty() ? artifact.certSha256 : installedCert;
            if (!ApkInstallerHelper.verifyArchiveCertSha256(appContext, apkFile, expectedCert)) {
                ApkInstallerHelper.deleteQuietly(apkFile);
                throw new IOException(strOrFallback(
                        "piko_newx_app_updates_install_conflict",
                        "Signature conflict: downloaded APK signing certificate does not match."
                ));
            }

            updateState(
                    State.INSTALLING,
                    appContext,
                    manifest,
                    match,
                    artifact.sizeBytes,
                    artifact.sizeBytes,
                    null
            );
            ApkInstallerHelper.installPackageFile(appContext, apkFile);
        } catch (Throwable t) {
            ApkInstallerHelper.deleteQuietly(apkFile);
            if (cancelFlag.get()) {
                updateState(State.UPDATE_AVAILABLE, appContext, manifest, match, 0L, 0L, null);
                return;
            }
            NewXLogger.printException(() -> "Update download/install failed", t);
            String msg = t.getMessage();
            updateState(
                    State.ERROR,
                    appContext,
                    manifest,
                    match,
                    0L,
                    0L,
                    msg != null && !msg.isEmpty() ? msg : "Update failed"
            );
        } finally {
            if (currentCancelFlag == cancelFlag) {
                currentCancelFlag = null;
            }
        }
    }

    private void notifyUpdateAvailable(Context appContext, UpdateManifest manifest) {
        String versionLabel = manifest.patchVersion;
        String bannerText = strOrFallback(
                "piko_newx_app_updates_in_app_banner",
                "X Enhanced v" + versionLabel + " is available — open Settings > Advanced > App updates",
                versionLabel
        );
        runOnMainThread(() -> NewXInAppNotification.tryShow(bannerText));

        try {
            NotificationManager manager =
                    (NotificationManager) appContext.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager == null || !notificationsAllowed(appContext)) return;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL_ID,
                        strOrFallback("piko_newx_app_updates_channel_name", "X Enhanced app updates"),
                        NotificationManager.IMPORTANCE_DEFAULT
                );
                manager.createNotificationChannel(channel);
            }

            Intent intent = new Intent(appContext, NewXSettingsActivity.class);
            intent.putExtra(NewXSettingsActivity.EXTRA_OPEN_APP_UPDATES, true);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                flags |= PendingIntent.FLAG_IMMUTABLE;
            }
            PendingIntent contentIntent = PendingIntent.getActivity(appContext, NOTIFICATION_ID, intent, flags);

            Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    ? new Notification.Builder(appContext, CHANNEL_ID)
                    : new Notification.Builder(appContext);

            String title = strOrFallback(
                    "piko_newx_app_updates_notify_title",
                    "X Enhanced update available"
            );
            String body = strOrFallback(
                    "piko_newx_app_updates_notify_body",
                    "Version " + versionLabel + " is ready. Tap to view and update.",
                    versionLabel
            );
            builder.setSmallIcon(android.R.drawable.stat_sys_download_done)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setContentIntent(contentIntent)
                    .setAutoCancel(true);
            manager.notify(NOTIFICATION_ID, builder.build());
        } catch (Throwable ignored) {
            // Notification permission or platform restrictions must never crash checks.
        }
    }

    private void updateState(
            State state,
            Context context,
            @Nullable UpdateManifest manifest,
            @Nullable UpdateManifest.ArtifactMatch match,
            long downloadedBytes,
            long totalBytes,
            @Nullable String errorMessage
    ) {
        synchronized (stateLock) {
            updateStateLocked(state, context, manifest, match, downloadedBytes, totalBytes, errorMessage);
        }
        notifyListeners();
    }

    private void updateStateLocked(
            State state,
            Context context,
            @Nullable UpdateManifest manifest,
            @Nullable UpdateManifest.ArtifactMatch match,
            long downloadedBytes,
            long totalBytes,
            @Nullable String errorMessage
    ) {
        currentSnapshot = new Snapshot(
                state,
                AppUpdateConfig.installedPatchVersion(),
                ApkInstallerHelper.readInstalledVersionName(context),
                context.getPackageName(),
                AppUpdateConfig.isDirectFeedConfigured(context),
                ApkInstallerHelper.hasInstallPackagesPermission(context),
                manifest,
                match,
                downloadedBytes,
                totalBytes,
                AppUpdateConfig.getLastCheckMs(context),
                errorMessage
        );
    }

    private void notifyListeners() {
        if (listeners.isEmpty()) return;
        Snapshot snap = snapshot();
        runOnMainThread(() -> {
            for (Listener listener : listeners) {
                try {
                    listener.onUpdateStateChanged(snap);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static File pendingApkFile(Context context) {
        return new File(new File(context.getCacheDir(), UPDATE_CACHE_DIR), PENDING_APK_NAME);
    }

    private static void runOnMainThread(Runnable runnable) {
        try {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                runnable.run();
                return;
            }
            new Handler(Looper.getMainLooper()).post(runnable);
        } catch (Throwable ignored) {
        }
    }

    private static boolean notificationsAllowed(Context context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                return context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        == PackageManager.PERMISSION_GRANTED;
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isNetworkConnected(Context context) {
        try {
            ConnectivityManager cm =
                    (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            Network active = cm.getActiveNetwork();
            if (active == null) return false;
            NetworkCapabilities caps = cm.getNetworkCapabilities(active);
            return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        } catch (Throwable ignored) {
            return true;
        }
    }

    @Nullable
    private static Context safeAppContext(@Nullable Context context) {
        if (context == null) return null;
        Context app = context.getApplicationContext();
        return app != null ? app : context;
    }

    private static String strOrFallback(String key, String fallback) {
        try {
            String value = StringRef.str(key);
            if (value != null && !value.isEmpty() && !value.equals(key)) return value;
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private static String strOrFallback(String key, String fallback, Object... args) {
        try {
            String value = StringRef.str(key, args);
            if (value != null && !value.isEmpty() && !value.equals(key)) return value;
        } catch (Throwable ignored) {
        }
        return fallback;
    }
}
