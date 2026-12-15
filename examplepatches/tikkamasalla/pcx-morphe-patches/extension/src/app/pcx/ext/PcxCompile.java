package app.pcx.ext;

import android.app.Application;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;
import java.io.File;
import java.util.concurrent.TimeUnit;

/**
 * A sideloaded APK runs interpreted (dexopt status "verify") until the system compiles it, which can take days. On a rooted phone the app
 * asks for that compile itself: once per installed APK (keyed by the package's lastUpdateTime), on a background thread a little after start,
 * "su -c cmd package compile -m speed -f <package>" with a 120 s limit. Without su, or when it fails, nothing happens and nothing is shown.
 */
public final class PcxCompile {
    private static final String TAG = "PCXCOMPILE";
    private static final String[] SU = {"/system/bin/su", "/system/xbin/su", "/sbin/su", "/su/bin/su", "/debug_ramdisk/su", "/data/adb/ksu/bin/su", "/data/adb/ap/bin/su"};

    private PcxCompile() {
    }

    /** Application.onCreate: starts the check off the main thread (main process only). */
    public static void start(final Application app) {
        try {
            if (Build.VERSION.SDK_INT >= 28 && !app.getPackageName().equals(Application.getProcessName())) return;
            Thread t = new Thread(new Runnable() {
                @Override public void run() {
                    compile(app);
                }
            }, "pcx-compile");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);
            t.start();
        } catch (Throwable ignored) {
        }
    }

    private static void compile(Application app) {
        try {
            String pkg = app.getPackageName();
            long lut = app.getPackageManager().getPackageInfo(pkg, 0).lastUpdateTime;
            SharedPreferences sp = app.getSharedPreferences("pcx_compile", 0);
            if (sp.getLong("done", 0) == lut) return;
            boolean su = false;
            for (String p : SU) su |= new File(p).exists();
            if (!su) return;
            // once per install whatever the outcome (a denied su is not asked again on every start)
            sp.edit().putLong("done", lut).commit();
            Thread.sleep(15000);   // let the first start and the home page load before dex2oat takes the CPU
            long t0 = System.currentTimeMillis();
            Process p = new ProcessBuilder("su", "-c", "cmd package compile -m speed -f " + pkg).redirectErrorStream(true).start();
            p.getOutputStream().close();
            if (!p.waitFor(120, TimeUnit.SECONDS)) {
                p.destroy();
                Log.d(TAG, "compile timed out");
                return;
            }
            Log.d(TAG, "compile exit " + p.exitValue() + " in " + (System.currentTimeMillis() - t0) + " ms");
        } catch (Throwable t) {
            Log.d(TAG, "compile skipped: " + t);
        }
    }
}
