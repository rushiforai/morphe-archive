/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.runtime;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.DeadObjectException;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PatternMatcher;
import android.os.Process;
import android.os.RemoteException;
import android.util.Log;

import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import app.morphe.extension.music.patches.discordrpc.DiscordRpcPatch;
import app.morphe.extension.music.patches.jam.JamUI;
import app.morphe.extension.shared.patches.PatchStatus;
import app.morphe.extension.shared.patches.PoTokenProviderPatch;
import app.morphe.extension.youtube.patches.OverrideYouTubeMusicButtonsPatch;
import app.morphe.extension.youtube.patches.ghostplay.GhostExternalLinks;
import app.morphe.extension.youtube.patches.VideoDelayPatch;
import app.morphe.extension.youtube.patches.VideoDelayReceiver;

/** A process-wide connection for the original YouTube and YouTube Music packages. */
public final class RuntimeClient implements Application.ActivityLifecycleCallbacks {
    private static final String TAG = "RVXRuntime";
    private static final ComponentName SERVICE = new ComponentName(RuntimeProtocol.PACKAGE, RuntimeProtocol.SERVICE);
    private static final long BIND_TIMEOUT_MS = 10_000;
    private static volatile Status snapshot = new Status("", "missing", 0);
    private static RuntimeClient instance;

    /** A snapshot of the installed companion and the capabilities negotiated by this app. */
    public static final class Status {
        public final String version;
        public final String state;
        public final boolean jam;
        public final boolean videoDelay;
        public final boolean ghost;
        public final boolean discord;
        public final boolean discovery;
        public final boolean localProvider;
        private final int mask;

        private Status(String version, String state, int capabilities) {
            this.version = version;
            this.state = state;
            jam = (capabilities & RuntimeProtocol.JAM) != 0;
            videoDelay = (capabilities & RuntimeProtocol.VIDEO_DELAY) != 0;
            ghost = (capabilities & RuntimeProtocol.GHOST) != 0;
            discord = (capabilities & RuntimeProtocol.DISCORD) != 0;
            discovery = (capabilities & RuntimeProtocol.DISCOVERY) != 0;
            localProvider = (capabilities & RuntimeProtocol.LOCAL_PROVIDER) != 0;
            mask = capabilities;
        }
    }

    public static Status status() {
        return snapshot;
    }

    public static boolean supportsJam() {
        return snapshot.jam;
    }

    public static boolean isMounted(Context context) {
        return RuntimeProtocol.appCapabilities(context.getPackageName()) != 0 && !PatchStatus.GmsCoreSupport();
    }

    public static void refresh(Context context) {
        if (!isMounted(context) || !(context.getApplicationContext() instanceof Application application)) return;

        synchronized (RuntimeClient.class) {
            if (instance == null) start(application);
            else instance.requestDiscovery();
        }
    }

    public static synchronized void start(Application application) {
        if (instance != null || !isMounted(application)) return;

        RuntimeClient client = new RuntimeClient(application);
        instance = client;
        client.worker.execute(client::initialize);
    }

    private final Application application;
    private final String packageName;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ThreadPoolExecutor worker = new ThreadPoolExecutor(
            0, 1, 10, TimeUnit.SECONDS, new LinkedBlockingQueue<>());
    private final AtomicBoolean discoveryQueued = new AtomicBoolean();

    // Owned by the serial worker.
    private boolean enabled;
    private int offered;
    private Connection connection;

    // Owned by the activity lifecycle on the main thread.
    private int startedActivities;

    private RuntimeClient(Application application) {
        this.application = application;
        packageName = application.getPackageName();
    }

    private void initialize() {
        try {
            if (!isMainProcess()) return;
            if (!RuntimeProtocol.trusted(application, packageName)) {
                publish("", "disconnected", 0);
                return;
            }

            if (PatchStatus.PoTokenProvider()) offered |= RuntimeProtocol.LOCAL_PROVIDER;
            if (RuntimeProtocol.MUSIC.equals(packageName)) {
                if (JamUI.isPatchIncluded()) offered |= RuntimeProtocol.JAM;
                if (DiscordRpcPatch.isPatchIncluded()) offered |= RuntimeProtocol.DISCORD;
            } else {
                if (VideoDelayPatch.isPatchIncluded()) offered |= RuntimeProtocol.VIDEO_DELAY;
                if (GhostExternalLinks.isPatchIncluded()) offered |= RuntimeProtocol.GHOST;
                if (OverrideYouTubeMusicButtonsPatch.isPatchIncluded()) offered |= RuntimeProtocol.DISCOVERY;
            }

            watchPackage();
            application.registerActivityLifecycleCallbacks(this);
            enabled = true;
            discover();
        } catch (RuntimeException exception) {
            publish("", "disconnected", 0);
            Log.w(TAG, "Client startup failed: " + packageName, exception);
        }
    }

    private boolean isMainProcess() {
        String mainProcess = application.getApplicationInfo().processName;
        if (Build.VERSION.SDK_INT >= 28) {
            return mainProcess.equals(Application.getProcessName());
        }

        ActivityManager manager = application.getSystemService(ActivityManager.class);
        List<ActivityManager.RunningAppProcessInfo> processes =
                manager == null ? null : manager.getRunningAppProcesses();
        if (processes != null) {
            int pid = Process.myPid();
            for (ActivityManager.RunningAppProcessInfo process : processes) {
                if (process.pid == pid) return mainProcess.equals(process.processName);
            }
        }
        return false;
    }

    private void watchPackage() {
        IntentFilter filter = new IntentFilter(Intent.ACTION_PACKAGE_ADDED);
        filter.addAction(Intent.ACTION_PACKAGE_REMOVED);
        filter.addAction(Intent.ACTION_PACKAGE_REPLACED);
        filter.addAction(Intent.ACTION_PACKAGE_CHANGED);
        filter.addDataScheme("package");
        filter.addDataSchemeSpecificPart(RuntimeProtocol.PACKAGE, PatternMatcher.PATTERN_LITERAL);

        // Only protected system broadcasts match the filter.
        BroadcastReceiver receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                requestDiscovery();
            }
        };
        application.registerReceiver(receiver, filter);
    }

    private void requestDiscovery() {
        if (!discoveryQueued.compareAndSet(false, true)) return;

        worker.execute(() -> {
            discoveryQueued.set(false);
            if (enabled) discover();
        });
    }

    private void discover() {
        PackageInfo info = visibleRuntime();
        if (info == null) return;

        try {
            if (!application.getPackageManager().getServiceInfo(SERVICE, 0).exported) {
                reset(versionName(info), "incompatible");
                return;
            }
        } catch (PackageManager.NameNotFoundException | SecurityException exception) {
            reset(versionName(info), "incompatible");
            return;
        }

        if (connection != null && connection.matches(info) && !"disconnected".equals(snapshot.state)) return;

        unbind();
        bind(info);
    }

    private PackageInfo visibleRuntime() {
        try {
            PackageInfo info = RuntimeProtocol.signedPackageInfo(application, RuntimeProtocol.PACKAGE);
            if (RuntimeProtocol.trusted(info, RuntimeProtocol.PACKAGE)) return info;

            reset(versionName(info), "untrusted");
        } catch (PackageManager.NameNotFoundException exception) {
            // An app without an Android package-visibility grant cannot distinguish hidden from absent.
            reset("", "missing");
        } catch (SecurityException exception) {
            reset("", "untrusted");
        }
        return null;
    }

    private void bind(PackageInfo info) {
        Connection source = new Connection(info);
        connection = source;
        publish(source.version, "connecting", 0);
        Log.i(TAG, "Runtime visibility=trusted: " + packageName);

        try {
            if (application.bindService(new Intent().setComponent(SERVICE), source, Context.BIND_AUTO_CREATE)) {
                main.postDelayed(source.timeout, BIND_TIMEOUT_MS);
                return;
            }
        } catch (SecurityException exception) {
            reset(source.version, "incompatible");
            return;
        }

        Log.w(TAG, "Runtime bind refused: " + packageName);
        reset(source.version, "disconnected");
    }

    private void unbind() {
        Connection oldConnection = connection;
        if (oldConnection == null) return;

        connection = null;
        oldConnection.callback = null;
        main.removeCallbacks(oldConnection.timeout);
        try {
            application.unbindService(oldConnection);
        } catch (IllegalArgumentException exception) {
            // A failed bind may not have created a framework registration.
        }
    }

    private static String versionName(PackageInfo info) {
        return info.versionName == null ? "" : info.versionName;
    }

    private static void publish(String version, String state, int capabilities) {
        Status latest = snapshot;
        if (latest.mask == capabilities && latest.version.equals(version) && latest.state.equals(state)) return;

        snapshot = new Status(version, state, capabilities);
    }

    private void reset(String version, String state) {
        publish(version, state, 0);
        unbind();
    }

    private void register(Connection source, IBinder endpoint) {
        if (connection != source) return;
        main.removeCallbacks(source.timeout);

        // Reauthenticate on automatic Android reconnect as well as the initial connection.
        PackageInfo info = visibleRuntime();
        if (info == null) return;
        if (!source.matches(info)) {
            reset(versionName(info), "disconnected");
            discover();
            return;
        }

        ClientCallback callback = new ClientCallback(source);
        source.callback = callback;
        publish(source.version, "connecting", 0);
        try {
            int accepted = RuntimeProtocol.negotiate(endpoint, packageName, callback, offered);
            if (accepted == RuntimeProtocol.REGISTRATION_REJECTED) {
                Log.w(TAG, "Runtime registration refused: " + packageName);
                reset(source.version, "incompatible");
                return;
            }

            publish(source.version, "connected", accepted);
            Log.i(TAG, "Runtime registered: " + packageName);
            main.post(() -> {
                if (source.callback != callback) return;
                Status ready = snapshot;
                if (ready.jam) JamUI.runtimeReady(application);
                if (ready.discord) DiscordRpcPatch.runtimeReady(application);
                if (ready.ghost) GhostExternalLinks.runtimeReady(application);
                if (ready.discovery) OverrideYouTubeMusicButtonsPatch.runtimeReady(application);
            });
        } catch (DeadObjectException exception) {
            // Android will reconnect this binding if the service restarts.
            source.callback = null;
            publish(source.version, "disconnected", 0);
            Log.i(TAG, "Runtime died during registration: " + packageName);
        } catch (RemoteException exception) {
            Log.w(TAG, "Runtime registration failed: " + packageName, exception);
            reset(source.version, "disconnected");
        } catch (RuntimeException exception) {
            Log.w(TAG, "Runtime registration incompatible: " + packageName, exception);
            reset(source.version, "incompatible");
        }
    }

    @Override
    public void onActivityStarted(Activity activity) {
        // A grant can make the installed companion visible without a package broadcast.
        if (startedActivities++ == 0 && ("missing".equals(snapshot.state) || "disconnected".equals(snapshot.state))) {
            requestDiscovery();
        }
    }

    @Override
    public void onActivityStopped(Activity activity) {
        if (startedActivities > 0) startedActivities--;
    }

    @Override public void onActivityCreated(Activity activity, Bundle state) {}
    @Override public void onActivityResumed(Activity activity) {}
    @Override public void onActivityPaused(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
    @Override public void onActivityDestroyed(Activity activity) {}

    private final class Connection implements ServiceConnection {
        private final long lastUpdateTime;
        private final String version;
        private final Runnable timeout;
        private volatile ClientCallback callback;

        private Connection(PackageInfo info) {
            lastUpdateTime = info.lastUpdateTime;
            version = versionName(info);
            timeout = () -> worker.execute(() -> {
                if (connection == this && callback == null && "connecting".equals(snapshot.state)) {
                    Log.w(TAG, "Runtime bind timed out: " + packageName);
                    reset(version, "disconnected");
                }
            });
        }

        private boolean matches(PackageInfo info) {
            return lastUpdateTime == info.lastUpdateTime && version.equals(versionName(info));
        }

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            worker.execute(() -> register(this, service));
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            worker.execute(() -> {
                if (connection != this) return;

                callback = null;
                main.removeCallbacks(timeout);
                publish(version, "disconnected", 0);
                Log.i(TAG, "Runtime disconnected: " + packageName);
            });
        }

        @Override
        public void onBindingDied(ComponentName name) {
            worker.execute(() -> {
                if (connection != this) return;

                Log.i(TAG, "Runtime binding died: " + packageName);
                reset(version, "disconnected");
                discover();
            });
        }

        @Override
        public void onNullBinding(ComponentName name) {
            worker.execute(() -> {
                if (connection != this) return;

                Log.w(TAG, "Runtime returned no binding: " + packageName);
                reset(version, "incompatible");
            });
        }
    }

    private final class ClientCallback extends RuntimeProtocol.Callback {
        private final Connection source;

        private ClientCallback(Connection source) {
            this.source = source;
        }

        @Override
        protected boolean ping() {
            if (!isAuthorized()) return false;

            Log.i(TAG, "Runtime ping accepted: " + packageName);
            return true;
        }

        @Override
        protected boolean delay(int millis) {
            if ((offered & RuntimeProtocol.VIDEO_DELAY) == 0 || !isAuthorized()) return false;

            try {
                VideoDelayReceiver.saveRuntimeDelay(millis);
                Log.i(TAG, "Runtime delay applied: " + packageName);
                return true;
            } catch (RuntimeException exception) {
                Log.w(TAG, "Runtime delay failed: " + packageName, exception);
                return false;
            }
        }

        @Override
        protected IBinder localBroker() {
            return snapshot.localProvider && isAuthorized() ? PoTokenProviderPatch.runtimeBroker() : null;
        }

        private boolean isAuthorized() {
            return source.callback == this && RuntimeProtocol.caller(application, RuntimeProtocol.PACKAGE);
        }
    }
}
