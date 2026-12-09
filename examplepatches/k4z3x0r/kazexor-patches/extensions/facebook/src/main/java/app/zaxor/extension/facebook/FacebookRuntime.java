// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookRuntime.java
// Java / Android API 26+ / Lifecycle bootstrap, FD-anchored SecureDirectoryStream cache cleaner, Deep Link & Shortcut

package app.zaxor.extension.facebook;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import java.io.File;
import java.lang.ref.WeakReference;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SecureDirectoryStream;
import java.nio.file.attribute.BasicFileAttributeView;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Collections;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import app.zaxor.aurora.AuroraComponents;

@SuppressWarnings("unused")
public final class FacebookRuntime {

    private static final String SHORTCUT_ID = "zaxor_facebook_settings";
    private static final int MAX_CLEAN_DEPTH = 16;
    private static final ExecutorService IO_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "FacebookX0R-IO");
        t.setDaemon(true);
        return t;
    });
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicInteger STARTED_COUNT = new AtomicInteger(0);
    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);

    private static volatile Context appContext;
    private static volatile WeakReference<Activity> topActivityRef = new WeakReference<>(null);

    private FacebookRuntime() {}

    public static Context getAppContext() {
        return appContext;
    }

    /** Runs before ContentProvider.onCreate() so early hooks see runningPackageName and applied metadata. */
    public static void onAttachBaseContext(Context base) {
        if (base == null) return;
        try {
            FacebookHooks.setRunningPackage(base.getPackageName());
            FacebookSettings.init(base);
            FacebookSettings.registerBuildMetadata();
        } catch (Throwable ignored) {}
    }

    public static void onApplicationCreate(Application app) {
        if (app == null || !INITIALIZED.compareAndSet(false, true)) return;
        appContext = app.getApplicationContext() != null ? app.getApplicationContext() : app;
        try {
            FacebookSettings.init(appContext);
            FacebookSettings.registerBuildMetadata();
            FacebookHooks.setRunningPackage(appContext.getPackageName());
            FacebookLogger.installCrashGuard(appContext);
            FacebookLogger.i("Facebook X0R initialized (applied="
                    + FacebookSettings.getAppliedCount()
                    + ", safeMode=" + FacebookLogger.isSafeModeActive()
                    + ", pkg=" + appContext.getPackageName() + ")");
            registerLauncherShortcut(appContext);
            IO_EXEC.execute(() -> {
                FacebookSupersetHooks.keepAudienceNetworkOff(appContext);
                FacebookWaveOInnovationsHooks.maybeTrimCacheToBudgetAsync(appContext);
            });
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                    topActivityRef = new WeakReference<>(activity);
                    FacebookWaveOPlayerNavHooks.onActivityTransitionGuard(activity);
                    if (consumeDeepLinkSettings(activity.getIntent())) {
                        MAIN.post(() -> openSettingsHub(activity));
                    }
                    if (activity.getClass().getName().endsWith("FbMainTabActivity")) {
                        FacebookHooks.applyLiquidGlassTabBar(activity);
                    }
                }

                @Override
                public void onActivityStarted(Activity activity) {
                    STARTED_COUNT.incrementAndGet();
                    topActivityRef = new WeakReference<>(activity);
                    FacebookAppLock.onActivityStarted(activity);
                }

                @Override
                public void onActivityResumed(Activity activity) {
                    topActivityRef = new WeakReference<>(activity);
                    FacebookWindowController.applyToActivity(activity);
                    FacebookAppLock.onActivityResumed(activity);
                    FacebookWaveOInnovationsHooks.onActivityResumed(activity);
                    FacebookWaveVHooks.onActivityResumed(activity);
                }

                @Override
                public void onActivityPaused(Activity activity) {
                    FacebookAppLock.onActivityPaused(activity);
                    FacebookWaveOInnovationsHooks.onActivityPaused(activity);
                    FacebookWaveVHooks.onActivityPaused(activity);
                }

                @Override
                public void onActivityStopped(Activity activity) {
                    boolean cfgChange = activity != null && activity.isChangingConfigurations();
                    if (activity != null && !cfgChange) {
                        AuroraComponents.dismissAllForActivity(activity);
                    }
                    if (STARTED_COUNT.decrementAndGet() <= 0) {
                        STARTED_COUNT.set(0);
                        if (!cfgChange) {
                            FacebookAppLock.onAppBackgrounded(activity != null ? activity : topActivityRef.get());
                        }
                    }
                }

                @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
                @Override public void onActivityDestroyed(Activity activity) {}
            });
        } catch (Throwable t) {
            FacebookLogger.e("Facebook X0R init error", t);
        }
    }

    public static void onActivityNewIntent(Activity activity, Intent intent) {
        if (activity == null) return;
        if (!activity.getClass().getName().endsWith("FbMainTabActivity")) return;
        if (consumeDeepLinkSettings(intent)) {
            MAIN.post(() -> openSettingsHub(activity));
        }
    }

    private static boolean consumeDeepLinkSettings(Intent intent) {
        if (intent == null) return false;
        if (!Intent.ACTION_VIEW.equals(intent.getAction())) return false;
        Uri data = intent.getData();
        if (data != null && "zaxor-facebook".equalsIgnoreCase(data.getScheme())
                && "settings".equalsIgnoreCase(data.getHost())) {
            intent.setData(null);
            return true;
        }
        return false;
    }

    public static void openSettingsHub(Activity host) {
        if (host == null || host.isFinishing() || host.isDestroyed()) return;
        if (FacebookAppLock.isCurrentlyLocked()) {
            FacebookAppLock.onActivityResumed(host);
            return;
        }
        try {
            Intent i = new Intent(host, FacebookSettingsActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            host.startActivity(i);
        } catch (Throwable t) {
            FacebookLogger.e("Failed to launch FacebookSettingsActivity", t);
        }
    }

    private static void registerLauncherShortcut(Context ctx) {
        try {
            ShortcutManager sm = ctx.getSystemService(ShortcutManager.class);
            if (sm == null) return;
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("zaxor-facebook://settings"));
            intent.setPackage(ctx.getPackageName());
            ShortcutInfo info = new ShortcutInfo.Builder(ctx, SHORTCUT_ID)
                    .setShortLabel("Facebook X0R")
                    .setLongLabel("Facebook X0R Settings")
                    .setIcon(Icon.createWithResource(ctx, android.R.drawable.ic_menu_preferences))
                    .setIntent(intent)
                    .build();
            sm.setDynamicShortcuts(Collections.singletonList(info));
        } catch (Throwable ignored) {}
    }

    // ---- FD-Anchored SecureDirectoryStream Symlink-Safe Cache Cleaner (Off UI Thread) ----

    public interface CleanCallback {
        void onComplete(long freedBytes);
    }

    public static void cleanCachesAsync(Context ctx, CleanCallback cb) {
        if (ctx == null) {
            if (cb != null) MAIN.post(() -> cb.onComplete(0L));
            return;
        }
        final Context app = ctx.getApplicationContext();
        IO_EXEC.execute(() -> {
            long freed = 0L;
            try {
                freed += cleanDirSafe(app.getCacheDir());
                freed += cleanDirSafe(app.getCodeCacheDir());
            } catch (Throwable ignored) {}
            final long result = freed;
            if (cb != null) MAIN.post(() -> cb.onComplete(result));
        });
    }

    private static long cleanDirSafe(File root) {
        if (root == null || !root.isDirectory()) return 0L;
        try {
            Path rootPath = root.toPath();
            if (Files.isSymbolicLink(rootPath)) return 0L;
            Path realRoot = rootPath.toRealPath();
            try (DirectoryStream<Path> ds = Files.newDirectoryStream(realRoot)) {
                if (ds instanceof SecureDirectoryStream) {
                    return cleanSecureStream((SecureDirectoryStream<Path>) ds, 0);
                }
                return cleanFallbackStream(realRoot, ds, 0);
            }
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static long cleanSecureStream(SecureDirectoryStream<Path> sds, int depth) {
        if (depth > MAX_CLEAN_DEPTH) return 0L;
        long freed = 0L;
        for (Path entry : sds) {
            Path rel = entry.getFileName();
            if (rel == null) continue;
            try {
                BasicFileAttributeView view = sds.getFileAttributeView(
                        rel, BasicFileAttributeView.class, LinkOption.NOFOLLOW_LINKS);
                BasicFileAttributes attrs = view != null ? view.readAttributes() : null;
                if (attrs == null || attrs.isSymbolicLink()) continue;
                if (attrs.isDirectory()) {
                    try (SecureDirectoryStream<Path> childStream =
                                 sds.newDirectoryStream(rel, LinkOption.NOFOLLOW_LINKS)) {
                        freed += cleanSecureStream(childStream, depth + 1);
                    }
                    try { sds.deleteDirectory(rel); } catch (Throwable ignored) {}
                } else if (attrs.isRegularFile()) {
                    long sz = attrs.size();
                    sds.deleteFile(rel);
                    freed += sz;
                }
            } catch (Throwable ignored) {}
        }
        return freed;
    }

    private static long cleanFallbackStream(Path realRoot, DirectoryStream<Path> ds, int depth) {
        if (depth > MAX_CLEAN_DEPTH) return 0L;
        long freed = 0L;
        for (Path child : ds) {
            try {
                BasicFileAttributes attrs = Files.readAttributes(child, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                if (attrs.isSymbolicLink()) continue;
                Path resolved = child.toRealPath();
                if (!resolved.startsWith(realRoot)) continue;
                if (attrs.isDirectory()) {
                    try (DirectoryStream<Path> childDs = Files.newDirectoryStream(resolved)) {
                        freed += cleanFallbackStream(realRoot, childDs, depth + 1);
                    }
                    Files.deleteIfExists(resolved);
                } else if (attrs.isRegularFile()) {
                    long sz = attrs.size();
                    if (Files.deleteIfExists(resolved)) freed += sz;
                }
            } catch (Throwable ignored) {}
        }
        return freed;
    }
}
