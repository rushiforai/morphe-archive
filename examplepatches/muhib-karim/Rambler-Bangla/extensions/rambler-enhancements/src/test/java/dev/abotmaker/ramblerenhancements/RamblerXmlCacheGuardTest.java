/*
 * Robolectric tests for RamblerXmlCacheGuard upgrade cache invalidation.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import java.io.File;
import java.io.FileOutputStream;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerXmlCacheGuardTest {
    @Rule public TemporaryFolder tmp = new TemporaryFolder();
    private Application app;

    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication();
        RamblerXmlCacheGuard.resetForTesting();
    }

    @After public void tearDown() {
        RamblerXmlCacheGuard.resetForTesting();
    }

    private static File writeFile(File root, String relPath) throws Exception {
        File f = new File(root, relPath);
        File parent = f.getParentFile();
        if (parent != null && !parent.exists()) assertTrue(parent.mkdirs());
        try (FileOutputStream fos = new FileOutputStream(f)) {
            fos.write(new byte[] {1, 2, 3});
        }
        return f;
    }

    private Context makeDualContext(File ceCache, File ceFiles, File deCache, File deFiles) {
        ContextWrapper deCtx = new ContextWrapper(app) {
            @Override public boolean isDeviceProtectedStorage() { return true; }
            @Override public File getCacheDir() { return deCache; }
            @Override public File getFilesDir() { return deFiles; }
            @Override public SharedPreferences getSharedPreferences(String name, int mode) {
                return app.getSharedPreferences(name + "_de_test", mode);
            }
        };
        return new ContextWrapper(app) {
            @Override public boolean isDeviceProtectedStorage() { return false; }
            @Override public Context createDeviceProtectedStorageContext() { return deCtx; }
            @Override public File getCacheDir() { return ceCache; }
            @Override public File getFilesDir() { return ceFiles; }
        };
    }

    @Test
    public void upgradeFromOldVersionPurgesDeAndCeXmlCachesAndPreservesOtherFiles() throws Exception {
        File ceCache = tmp.newFolder("ce_cache"), ceFiles = tmp.newFolder("ce_files");
        File deCache = tmp.newFolder("de_cache"), deFiles = tmp.newFolder("de_files");
        Context ctx = makeDualContext(ceCache, ceFiles, deCache, deFiles);
        SharedPreferences dePrefs = ctx.createDeviceProtectedStorageContext()
                .getSharedPreferences(RamblerXmlCacheGuard.PREFS_NAME, Context.MODE_PRIVATE);
        dePrefs.edit().putString(RamblerXmlCacheGuard.KEY_LAST_VERSION, "42.0.0")
                .putLong(RamblerXmlCacheGuard.KEY_LAST_APK_MTIME, 1000L).commit();

        File deAuto = writeFile(deCache, "auto_clean/kb_def_test");
        File deKb = writeFile(deCache, "kb_def/stale.bin");
        File deFilesAuto = writeFile(deFiles, "auto_clean/ime_test");
        File deKeep = writeFile(deCache, "other.txt");
        File ceAuto = writeFile(ceCache, "auto_clean/kb_def_test");
        File ceKb = writeFile(ceCache, "kb_def/stale.bin");
        File ceFilesAuto = writeFile(ceFiles, "auto_clean/ime_test");
        File ceKeep = writeFile(ceCache, "other.txt");

        assertTrue(RamblerXmlCacheGuard.maybePurgeStaleCachesInternal(ctx, "44.0.3", 2000L));
        assertFalse(deAuto.exists());
        assertFalse(deKb.exists());
        assertFalse(deFilesAuto.exists());
        assertTrue(deKeep.exists());
        assertFalse(ceAuto.exists());
        assertFalse(ceKb.exists());
        assertFalse(ceFilesAuto.exists());
        assertTrue(ceKeep.exists());
        assertEquals("44.0.3", dePrefs.getString(RamblerXmlCacheGuard.KEY_LAST_VERSION, null));
        assertEquals(2000L, dePrefs.getLong(RamblerXmlCacheGuard.KEY_LAST_APK_MTIME, -1L));
    }

    @Test
    public void sameVersionAndMtimeSkipsPurge() throws Exception {
        File ceCache = tmp.newFolder("ce_cache"), ceFiles = tmp.newFolder("ce_files");
        File deCache = tmp.newFolder("de_cache"), deFiles = tmp.newFolder("de_files");
        Context ctx = makeDualContext(ceCache, ceFiles, deCache, deFiles);

        assertTrue(RamblerXmlCacheGuard.maybePurgeStaleCachesInternal(ctx, "44.0.3", 2000L));
        File freshDe = writeFile(deCache, "auto_clean/new_kb_def");
        File freshCe = writeFile(ceCache, "kb_def/new_kb_def");
        assertFalse(RamblerXmlCacheGuard.maybePurgeStaleCachesInternal(ctx, "44.0.3", 2000L));
        assertTrue(freshDe.exists());
        assertTrue(freshCe.exists());
    }

    @Test
    public void sameVersionWithNewerApkMtimePurgesStaleCache() throws Exception {
        File ceCache = tmp.newFolder("ce_cache"), ceFiles = tmp.newFolder("ce_files");
        File deCache = tmp.newFolder("de_cache"), deFiles = tmp.newFolder("de_files");
        Context ctx = makeDualContext(ceCache, ceFiles, deCache, deFiles);

        assertTrue(RamblerXmlCacheGuard.maybePurgeStaleCachesInternal(ctx, "44.0.3", 2000L));
        File staleDe = writeFile(deCache, "auto_clean/stale_after_dev_reinstall");
        assertTrue(RamblerXmlCacheGuard.maybePurgeStaleCachesInternal(ctx, "44.0.3", 3000L));
        assertFalse(staleDe.exists());
    }
}
