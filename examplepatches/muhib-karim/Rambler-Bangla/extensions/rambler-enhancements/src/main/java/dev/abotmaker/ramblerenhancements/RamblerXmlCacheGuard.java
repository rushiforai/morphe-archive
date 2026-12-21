/*
 * Upgrade-safe Gboard XML / KeyboardDef disk cache guard for versionCode-pinned Morphe patches.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;
import java.io.File;
import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Clears Gboard's versionCode-keyed serialized KeyboardDef/stylesheet disk caches whenever
 * Rambler Bangla upgrades or reinstalls on top of the same stock Gboard versionCode.
 */
public final class RamblerXmlCacheGuard {
    private static final String TAG = "RamblerXmlCacheGuard";
    static final String PREFS_NAME = "rambler_xml_cache_guard";
    static final String KEY_LAST_VERSION = "last_version";
    static final String KEY_LAST_APK_MTIME = "last_apk_mtime";
    private static final String[] CACHE_SUBDIRS = {"auto_clean", "kb_def"};
    private static final String[] FILES_SUBDIRS = {"auto_clean"};
    private static final AtomicBoolean RAN_THIS_PROCESS = new AtomicBoolean(false);

    private RamblerXmlCacheGuard() {}

    public static void maybePurgeStaleCaches(Context ctx) {
        if (ctx == null || !RAN_THIS_PROCESS.compareAndSet(false, true)) return;
        try {
            maybePurgeStaleCachesInternal(ctx, RamblerAutoUpdater.CURRENT_VERSION, resolveApkLastUpdateTime(ctx));
        } catch (Throwable t) {
            Log.w(TAG, "cache guard failed", t);
        }
    }

    static boolean maybePurgeStaleCachesInternal(Context ctx, String currentVersion, long apkMtime) {
        if (ctx == null) return false;
        String ver = currentVersion == null ? "" : currentVersion;
        Context deCtx = safeCreateDeContext(ctx);
        SharedPreferences prefs = deCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        if (prefs == null) return false;
        String storedVer = prefs.getString(KEY_LAST_VERSION, null);
        long storedMtime = prefs.getLong(KEY_LAST_APK_MTIME, -1L);
        if (ver.equals(storedVer) && (apkMtime <= 0L || storedMtime == apkMtime)) {
            return false;
        }
        int deleted = purgeContextCaches(deCtx);
        if (ctx != deCtx) {
            try {
                deleted += purgeContextCaches(ctx);
            } catch (Throwable t) {
                Log.w(TAG, "CE cache purge skipped (storage locked?)", t);
            }
        }
        Log.i(TAG, "Purged stale Gboard XML caches for " + ver + " (prev=" + storedVer + ", deleted=" + deleted + ")");
        prefs.edit().putString(KEY_LAST_VERSION, ver).putLong(KEY_LAST_APK_MTIME, apkMtime).commit();
        return true;
    }

    private static Context safeCreateDeContext(Context ctx) {
        if (Build.VERSION.SDK_INT >= 24) {
            try {
                if (!ctx.isDeviceProtectedStorage()) {
                    Context de = ctx.createDeviceProtectedStorageContext();
                    if (de != null) return de;
                }
            } catch (Throwable ignored) {}
        }
        return ctx;
    }

    private static long resolveApkLastUpdateTime(Context ctx) {
        try {
            PackageManager pm = ctx.getPackageManager();
            String pkg = ctx.getPackageName();
            if (pm == null || pkg == null) return -1L;
            PackageInfo info = pm.getPackageInfo(pkg, 0);
            return info == null ? -1L : info.lastUpdateTime;
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    private static int purgeContextCaches(Context target) {
        if (target == null) return 0;
        int deleted = 0;
        File cacheDir = target.getCacheDir();
        if (cacheDir != null) {
            for (String sub : CACHE_SUBDIRS) deleted += deleteRecursively(new File(cacheDir, sub));
        }
        File filesDir = target.getFilesDir();
        if (filesDir != null) {
            for (String sub : FILES_SUBDIRS) deleted += deleteRecursively(new File(filesDir, sub));
        }
        return deleted;
    }

    private static int deleteRecursively(File f) {
        if (f == null || !f.exists()) return 0;
        int deleted = 0;
        boolean symlink = false;
        if (Build.VERSION.SDK_INT >= 26) {
            try {
                symlink = Files.isSymbolicLink(f.toPath());
            } catch (Throwable ignored) {}
        }
        if (f.isDirectory() && !symlink) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File child : children) deleted += deleteRecursively(child);
            }
        }
        try {
            if (f.delete()) deleted++;
        } catch (Throwable ignored) {}
        return deleted;
    }

    static void resetForTesting() {
        RAN_THIS_PROCESS.set(false);
    }
}
