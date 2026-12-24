package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import fr.josselinonduty.snapchat.ModOverlay;
import fr.josselinonduty.snapchat.Prefs;

/**
 * Account switcher (backup + restore variant): archives Snapchat's shared_prefs, databases and
 * small files into a timestamped zip under getExternalFilesDir()/SnapTweaks/AccountBackups and can
 * restore the newest archive back into Snapchat's data directories. SnapTweaks' own prefs file is
 * skipped during restore. Live account switching/login automation is not attempted here; restart
 * Snapchat after a restore.
 */
public final class AccountSwitcherBackup {
    private static final String TAG = "SnapTweaksAccountBackup";
    private static final long MAX_TOTAL_BYTES = 64L * 1024L * 1024L;
    private static final long MAX_SINGLE_BYTES = 16L * 1024L * 1024L;
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static volatile boolean running;

    private AccountSwitcherBackup() {}

    public static boolean isRunning() {
        return running;
    }

    public static void run(final Activity activity) {
        final Context ctx = activity != null ? activity.getApplicationContext() : ModOverlay.getAppContext();
        if (ctx == null) return;
        if (running) {
            toast(activity, "Backup already running");
            return;
        }
        running = true;
        Prefs.setString("account_switcher_last_status", "Backing up...");
        new Thread(() -> {
            String status;
            try {
                File out = createBackup(ctx);
                status = "Saved " + out.getName() + " (" + out.length() + " bytes)";
                Prefs.setString("account_switcher_last_path", out.getAbsolutePath());
                Prefs.setString("account_switcher_last_time", String.valueOf(System.currentTimeMillis()));
                android.util.Log.i(TAG, status + " -> " + out);
            } catch (Throwable t) {
                status = "Error: " + t.getClass().getSimpleName() + " " + t.getMessage();
                android.util.Log.w(TAG, "backup failed", t);
            }
            Prefs.setString("account_switcher_last_status", status);
            final String finalStatus = status;
            running = false;
            main.post(() -> toast(activity, finalStatus));
        }, "SnapTweaksAccountBackup").start();
    }

    /** Returns the newest backup archive, or null when none exists. */
    public static File latestBackup(Context context) {
        if (context == null) return null;
        try {
            File base = context.getExternalFilesDir(null);
            if (base == null) base = context.getFilesDir();
            File dir = new File(base, "SnapTweaks/AccountBackups");
            File[] list = dir.listFiles((d, name) -> name.startsWith("snapchat_account_backup_") && name.endsWith(".zip"));
            if (list == null || list.length == 0) return null;
            java.util.Arrays.sort(list, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
            return list[0];
        } catch (Throwable t) {
            return null;
        }
    }

    /** Restores the newest backup zip into Snapchat's own data dirs, preserving SnapTweaks prefs. */
    public static void restoreLatest(final Activity activity) {
        final Context ctx = activity != null ? activity.getApplicationContext() : ModOverlay.getAppContext();
        if (ctx == null) return;
        if (running) {
            toast(activity, "Backup/restore already running");
            return;
        }
        final File zip = latestBackup(ctx);
        if (zip == null) {
            Prefs.setString("account_switcher_last_status", "No backup archive to restore");
            toast(activity, "No backup archive found");
            return;
        }
        running = true;
        Prefs.setString("account_switcher_last_status", "Restoring " + zip.getName() + "...");
        new Thread(() -> {
            String status;
            try {
                int[] res = restore(ctx, zip);
                int files = res[0], skipped = res[1];
                status = "Restored " + files + " files from " + zip.getName()
                        + (skipped > 0 ? " (" + skipped + " skipped)" : "") + " - restart Snapchat";
                Prefs.setString("account_switcher_last_restore_path", zip.getAbsolutePath());
                Prefs.setString("account_switcher_last_restore_time", String.valueOf(System.currentTimeMillis()));
                android.util.Log.i(TAG, status + " -> " + zip);
            } catch (Throwable t) {
                status = "Restore error: " + t.getClass().getSimpleName() + " " + t.getMessage();
                android.util.Log.w(TAG, "restore failed", t);
            }
            Prefs.setString("account_switcher_last_status", status);
            final String finalStatus = status;
            running = false;
            main.post(() -> toast(activity, finalStatus));
        }, "SnapTweaksAccountRestore").start();
    }

    private static int[] restore(Context ctx, File zip) throws Exception {
        String dataDir = ctx.getApplicationInfo().dataDir;
        String filesDir = ctx.getFilesDir().getAbsolutePath();
        String dataPrefix = new File(dataDir).getCanonicalPath() + File.separator;
        String filesPrefix = new File(filesDir).getCanonicalPath() + File.separator;
        String selfPrefs = new File(dataDir, "shared_prefs/fr.josselinonduty.snapchat.xml").getCanonicalPath();
        int count = 0, skipped = 0;
        try (ZipInputStream zis = new ZipInputStream(new BufferedInputStream(new FileInputStream(zip)))) {
            ZipEntry entry;
            byte[] buf = new byte[32768];
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.isDirectory()) continue;
                String name = entry.getName().replace('\\', '/');
                if (name.equals("backup_manifest.json") || name.startsWith("/") || name.contains("..")) continue;
                if (name.endsWith("shared_prefs/fr.josselinonduty.snapchat.xml")) continue;
                if (name.contains("databases/snaptweaks_messages.db")) continue;
                if (name.contains("/.ferrite/")) continue;
                File target;
                if (name.startsWith("data/")) target = new File(dataDir, name.substring(5));
                else if (name.startsWith("files/")) target = new File(filesDir, name.substring(6));
                else continue;
                String canon = target.getCanonicalPath();
                if (!canon.startsWith(dataPrefix) && !canon.startsWith(filesPrefix)) continue;
                if (canon.equals(selfPrefs)) continue;
                File parent = target.getParentFile();
                if (parent != null && !parent.exists()) parent.mkdirs();
                // Read the entry into memory so a failed write does not lose the stream position.
                java.io.ByteArrayOutputStream data = new java.io.ByteArrayOutputStream();
                int n;
                while ((n = zis.read(buf)) > 0) data.write(buf, 0, n);
                byte[] bytes = data.toByteArray();
                if (writeRestoredFile(target, bytes)) {
                    count++;
                } else {
                    skipped++;
                    if (skipped <= 5) android.util.Log.w(TAG, "restore skipped " + name);
                }
            }
        }
        return new int[]{count, skipped};
    }

    private static boolean writeRestoredFile(File target, byte[] bytes) {
        try {
            try (OutputStream out = new FileOutputStream(target, false)) {
                out.write(bytes);
            }
            return true;
        } catch (Throwable first) {
            try {
                //noinspection ResultOfMethodCallIgnored
                target.delete();
                try (OutputStream out = new FileOutputStream(target, false)) {
                    out.write(bytes);
                }
                return true;
            } catch (Throwable second) {
                return false;
            }
        }
    }

    /** Lists recent backup archives (newest first) for the detail page. */
    public static String summary(Context context) {
        if (context == null) return "No backups yet";
        try {
            File base = context.getExternalFilesDir(null);
            if (base == null) base = context.getFilesDir();
            File dir = new File(base, "SnapTweaks/AccountBackups");
            File[] list = dir.listFiles((d, name) -> name.startsWith("snapchat_account_backup_") && name.endsWith(".zip"));
            if (list == null || list.length == 0) return "No backups yet";
            java.util.Arrays.sort(list, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
            StringBuilder sb = new StringBuilder();
            sb.append(list.length).append(" backup(s) in ").append(dir.getAbsolutePath()).append('\n');
            int shown = Math.min(5, list.length);
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
            for (int i = 0; i < shown; i++) {
                File f = list[i];
                if (i > 0) sb.append('\n');
                sb.append(f.getName()).append("  ").append(f.length() / 1024L / 1024L).append(" MB  ")
                        .append(fmt.format(new Date(f.lastModified())));
            }
            if (list.length > shown) sb.append("\n... and ").append(list.length - shown).append(" older");
            return sb.toString();
        } catch (Throwable t) {
            return "Could not list backups: " + t;
        }
    }

    private static File createBackup(Context ctx) throws Exception {
        File base = ctx.getExternalFilesDir(null);
        if (base == null) base = ctx.getFilesDir();
        File dir = new File(base, "SnapTweaks/AccountBackups");
        if (!dir.exists() && !dir.mkdirs()) throw new IllegalStateException("cannot create " + dir);
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        File zipFile = new File(dir, "snapchat_account_backup_" + stamp + ".zip");
        List<File> files = new ArrayList<>();
        collect(new File(ctx.getApplicationInfo().dataDir, "shared_prefs"), files, 0);
        collect(new File(ctx.getApplicationInfo().dataDir, "databases"), files, 0);
        collectFilesDir(ctx.getFilesDir().getAbsolutePath(), ctx.getCacheDir().getAbsolutePath(), files);

        String versionName = "?";
        long versionCode = 0;
        try {
            PackageInfo pi = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
            if (pi.versionName != null) versionName = pi.versionName;
            versionCode = pi.getLongVersionCode();
        } catch (Throwable ignored) {
        }
        long total = 0;
        int count = 0;
        try (ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(zipFile)))) {
            byte[] buf = new byte[32768];
            for (File f : files) {
                long len = f.length();
                if (len <= 0 || total + len > MAX_TOTAL_BYTES) continue;
                String rel = relative(ctx, f);
                if (rel == null) continue;
                ZipEntry entry = new ZipEntry(rel);
                entry.setTime(f.lastModified());
                zos.putNextEntry(entry);
                try (InputStream in = new FileInputStream(f)) {
                    int n;
                    while ((n = in.read(buf)) > 0) zos.write(buf, 0, n);
                }
                zos.closeEntry();
                total += len;
                count++;
            }
            String manifest = "{\n"
                    + "  \"package\": \"" + jsonEscape(ctx.getPackageName()) + "\",\n"
                    + "  \"versionName\": \"" + jsonEscape(versionName) + "\",\n"
                    + "  \"versionCode\": " + versionCode + ",\n"
                    + "  \"createdAt\": " + System.currentTimeMillis() + ",\n"
                    + "  \"files\": " + count + ",\n"
                    + "  \"bytes\": " + total + "\n"
                    + "}\n";
            zos.putNextEntry(new ZipEntry("backup_manifest.json"));
            zos.write(manifest.getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }
        return zipFile;
    }

    private static void collectFilesDir(String filesPath, String cachePath, List<File> out) {
        File files = new File(filesPath);
        File[] children = files.listFiles();
        if (children == null) return;
        int depth = 0;
        for (File child : children) {
            String name = child.getName().toLowerCase(Locale.ROOT);
            if (name.equals("cache") || name.equals("code_cache") || name.contains("snaptweaks")) continue;
            if (child.isFile()) addIfSmall(child, out);
            else if (child.isDirectory() && depth < 2) {
                File[] sub = child.listFiles();
                if (sub == null) continue;
                for (File s : sub) {
                    if (s.isFile() && !cachePath.equals(s.getParent())) addIfSmall(s, out);
                    else if (s.isDirectory() && depth < 1) {
                        File[] sub2 = s.listFiles();
                        if (sub2 == null) continue;
                        for (File s2 : sub2) if (s2.isFile()) addIfSmall(s2, out);
                    }
                }
            }
        }
    }

    private static void collect(File dir, List<File> out, int depth) {
        if (dir == null || depth > 4) return;
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File f : children) {
            if (f.isDirectory()) collect(f, out, depth + 1);
            else addIfSmall(f, out);
        }
    }

    private static void addIfSmall(File f, List<File> out) {
        long len = f.length();
        if (len <= 0 || len > MAX_SINGLE_BYTES) return;
        String low = f.getName().toLowerCase(Locale.ROOT);
        if (low.endsWith(".so") || low.endsWith(".dex") || low.endsWith(".apk")) return;
        out.add(f);
    }

    private static String relative(Context ctx, File f) {
        String data = ctx.getApplicationInfo().dataDir;
        String path = f.getAbsolutePath();
        if (path.startsWith(data + File.separator)) {
            return "data/" + path.substring(data.length() + 1).replace('\\', '/');
        }
        String ext = ctx.getFilesDir().getAbsolutePath();
        if (path.startsWith(ext + File.separator)) {
            return "files/" + path.substring(ext.length() + 1).replace('\\', '/');
        }
        return null;
    }

    private static String jsonEscape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static void toast(final Activity activity, final String msg) {
        try {
            if (activity != null && !activity.isFinishing()) {
                activity.runOnUiThread(() -> Toast.makeText(activity, Loc.t(msg), Toast.LENGTH_LONG).show());
            }
        } catch (Throwable ignored) {
        }
    }
}
