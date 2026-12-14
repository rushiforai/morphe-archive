package gtade.boot;

import android.app.Application;
import android.os.Build;
import android.os.Environment;
import android.content.res.AssetManager;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * GameActivity's static init calls start() right after loadLibrary("UE4") (Mod loader patch); classic GTA: SA's
 * GameNative calls startModloader() right after loadLibrary("Game").
 * The mod patches put their files in assets/gtade/{mods,configs,cleo,coop/packs}/, and classic SA's in assets/gtade/files/
 * (any depth). After each (re)patch this copies them to the same folders of Android/data/<game>, where AML, CLEO, SA:COOP
 * and classic SA's modloader load them, then loads AML or modloader. An existing .ini is rebuilt from the new one with
 * the user's values kept (mergeIni) except on lines the patch sets, so renamed or removed settings never leave stale keys
 * or labels. With the Rubbish-DE patch it also builds that mod's model pak into paks/ from the game's own data
 * (RubbishPak). Mod libraries, SA:COOP's packs and paks from an earlier patch that are no longer included are deleted.
 */
public final class Boot {
    private static final String TAG = "GTADEBoot";
    private static final String STATE = "mods/.gtade_patched";  // line 1: APK update time; then installed mod paths
    static final String SET_BY_PATCH = "; set by the patch";
    private static final String RUBBISH_PAK = "904-Rubbish-DE_P.pak";

    public static void start() {
        syncSafely();
        System.loadLibrary("AML");
    }

    /** Classic GTA: SA 2.11: its files go to GTASA/modloader/ in internal storage with All files access, else to
     * Android/data/<game>/files/modloader/; libmodloader.so reads the same one. */
    public static void startModloader() {
        syncSafely();
        askAllFilesAccessOnce();
        try {  // libmodloader.so's game root (modloader-android's android/entry.cpp): it can't ask for All files access
            if (shared != null) android.system.Os.setenv("ML_GAME_ROOT", shared.getPath(), true);
        } catch (Throwable t) {
            Log.w(TAG, "mods stay in Android/data", t);
        }
        System.loadLibrary("modloader");
    }

    private static void syncSafely() {
        try {
            sync();
        } catch (Throwable t) {
            Log.w(TAG, "mod sync failed, starting with the current mods", t);
        }
    }

    /** Every file under the asset folder [dir], as paths relative to assets/gtade/. */
    private static void listTree(AssetManager assets, String dir, List<String> out) throws IOException {
        String[] names = assets.list("gtade/" + dir);
        if (names == null) return;
        for (String n : names) {
            String path = dir + "/" + n;
            String[] sub = assets.list("gtade/" + path);
            if (sub != null && sub.length > 0) listTree(assets, path, out);
            else out.add(path);
        }
    }

    private static boolean allFilesAccess() {
        return Build.VERSION.SDK_INT >= 30 && Environment.isExternalStorageManager();
    }

    /** The first start without All files access opens its page for the game: with it, mods can live in GTASA/modloader/.
     * It waits for the game's screen, which would otherwise cover the page. */
    private static void askAllFilesAccessOnce() {
        try {
            if (Build.VERSION.SDK_INT < 30 || allFilesAccess()) return;
            Application app = (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            File asked = new File(app.getExternalFilesDir(null).getParentFile(), "gtade/asked-all-files-access");
            if (asked.exists()) return;
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityResumed(android.app.Activity activity) {
                    app.unregisterActivityLifecycleCallbacks(this);
                    try {
                        asked.getParentFile().mkdirs();
                        asked.createNewFile();
                        activity.startActivity(new android.content.Intent(
                                android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                android.net.Uri.parse("package:" + app.getPackageName())));
                        android.widget.Toast.makeText(app, "Mods in GTASA/modloader: allow All files access, then restart the game",
                                android.widget.Toast.LENGTH_LONG).show();
                    } catch (Throwable t) {
                        Log.w(TAG, "All files access page not opened", t);
                    }
                }
                @Override public void onActivityCreated(android.app.Activity a, android.os.Bundle b) {}
                @Override public void onActivityStarted(android.app.Activity a) {}
                @Override public void onActivityPaused(android.app.Activity a) {}
                @Override public void onActivityStopped(android.app.Activity a) {}
                @Override public void onActivitySaveInstanceState(android.app.Activity a, android.os.Bundle b) {}
                @Override public void onActivityDestroyed(android.app.Activity a) {}
            });
        } catch (Throwable t) {
            Log.w(TAG, "All files access page not opened", t);
        }
    }

    /** Android/data's modloader/ to GTASA/'s, once: a rename on the same storage, else a copy. Mod Loader's cache is
     * left behind, rebuilt, as it holds full paths. */
    private static void moveMods(File from, File to) {
        if (!from.isDirectory() || to.exists()) return;
        try {
            to.getParentFile().mkdirs();
            deleteTree(new File(from, ".data/cache"));
            if (!from.renameTo(to)) {
                copyTree(from, to);
                deleteTree(from);
            }
            Log.i(TAG, "moved the mods to " + to);
        } catch (Throwable t) {
            Log.w(TAG, "mods not moved to " + to, t);
        }
    }

    private static void copyTree(File from, File to) throws IOException {
        if (from.isDirectory()) {
            to.mkdirs();
            String[] names = from.list();
            if (names != null) for (String n : names) copyTree(new File(from, n), new File(to, n));
            return;
        }
        try (InputStream in = new FileInputStream(from); OutputStream out = new FileOutputStream(to)) {
            byte[] buf = new byte[1 << 16];
            for (int k; (k = in.read(buf)) > 0; ) out.write(buf, 0, k);
        }
    }

    private static void deleteTree(File f) {
        File[] sub = f.listFiles();
        if (sub != null) for (File c : sub) deleteTree(c);
        f.delete();
    }

    private static File shared;  // GTASA/ in internal storage, or null: see sync()

    private static File target(File root, String path) {
        return shared != null && path.startsWith("files/") ? new File(shared, path.substring(6)) : new File(root, path);
    }

    private static void sync() throws Exception {
        Application app = (Application) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
        File root = app.getExternalFilesDir(null).getParentFile();  // Android/data/<game>
        // With All files access, classic SA's files/ go to GTASA/ in internal storage, and startModloader() points
        // libmodloader.so there. Granting it later syncs again, there, after moving the mods out of Android/data
        shared = allFilesAccess() ? new File(Environment.getExternalStorageDirectory(), "GTASA") : null;
        if (shared != null) moveMods(new File(app.getExternalFilesDir(null), "modloader"), new File(shared, "modloader"));
        String stamp = app.getPackageManager().getPackageInfo(app.getPackageName(), 0).lastUpdateTime + (shared != null ? " GTASA" : "");
        File state = new File(root, STATE);
        List<String> old = new ArrayList<>();
        if (state.exists()) {
            try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(state)))) {
                for (String l; (l = r.readLine()) != null; ) old.add(l);
            }
        }
        if (!old.isEmpty() && old.get(0).equals(stamp)) return;  // already synced for this APK

        AssetManager assets = app.getAssets();
        List<String> now = new ArrayList<>();
        List<String> paths = new ArrayList<>();
        for (String dir : new String[]{"mods", "configs", "cleo", "coop/packs"}) {
            String[] names = assets.list("gtade/" + dir);
            if (names != null) for (String n : names) paths.add(dir + "/" + n);
        }
        listTree(assets, "files", paths);
        for (String path : paths) {
            String n = path.substring(path.lastIndexOf('/') + 1);
            File dst = target(root, path);
            // removed again with their patch; settings stay
            if (path.startsWith("mods/") || path.startsWith("coop/packs/") || (path.startsWith("files/") && !n.endsWith(".ini")))
                now.add(path);
            if (n.endsWith(".ini") && dst.exists()) {
                String user = readFile(dst), merged = mergeIni(user, readAsset(assets, "gtade/" + path));
                if (!merged.equals(user)) {
                    writeAtomic(dst, merged.getBytes(StandardCharsets.UTF_8));
                    Log.i(TAG, "updated settings in " + path);
                }
                continue;
            }
            dst.getParentFile().mkdirs();
            File tmp = new File(dst.getPath() + ".tmp");
            try (InputStream in = assets.open("gtade/" + path); OutputStream out = new FileOutputStream(tmp)) {
                byte[] buf = new byte[1 << 16];
                for (int k; (k = in.read(buf)) > 0; ) out.write(buf, 0, k);
            }
            if (!tmp.renameTo(dst)) throw new IllegalStateException("cannot write " + dst);
            Log.i(TAG, "installed " + path);
        }
        String rubbishSlots = readAsset(assets, "gtade/rubbish/slots.json");
        if (rubbishSlots != null) {  // Rubbish-DE patch: its model pak is built from this device's game data
            String path = "paks/" + RUBBISH_PAK;
            try {
                List<String> apks = new ArrayList<>();
                apks.add(app.getApplicationInfo().sourceDir);
                if (app.getApplicationInfo().splitSourceDirs != null)
                    apks.addAll(java.util.Arrays.asList(app.getApplicationInfo().splitSourceDirs));
                File dst = new File(root, path);
                dst.getParentFile().mkdirs();
                RubbishPak.writeFile(dst, RubbishPak.build(apks, rubbishSlots));
                now.add(path);
                Log.i(TAG, "built " + path);
            } catch (Throwable t) {
                Log.w(TAG, "Rubbish-DE pak not built: litter stays invisible", t);
            }
        }
        for (String p : old.subList(Math.min(1, old.size()), old.size())) {
            if (!now.contains(p) && target(root, p).delete()) Log.i(TAG, "removed " + p);
        }
        state.getParentFile().mkdirs();
        try (OutputStream out = new FileOutputStream(state)) {
            out.write((stamp + "\n").getBytes("UTF-8"));
            for (String p : now) out.write((p + "\n").getBytes("UTF-8"));
        }
    }

    private static String readAsset(AssetManager assets, String name) {
        try (InputStream in = assets.open(name)) {
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[1 << 16];
            for (int k; (k = in.read(buf)) > 0; ) out.write(buf, 0, k);
            return out.toString("UTF-8");
        } catch (IOException e) {
            return null;  // not bundled: its patch was not selected
        }
    }

    private static String readFile(File f) throws IOException {
        try (InputStream in = new FileInputStream(f)) {
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[1 << 16];
            for (int k; (k = in.read(buf)) > 0; ) out.write(buf, 0, k);
            return out.toString("UTF-8");
        }
    }

    private static void writeAtomic(File dst, byte[] data) throws IOException {
        File tmp = new File(dst.getPath() + ".tmp");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(data);
            out.getFD().sync();
        }
        if (!tmp.renameTo(dst)) throw new IOException("cannot write " + dst);
    }

    /**
     * The bundled ini (current keys, comments and labels) with the user's value for every key it still has. User
     * sections the bundled ini does not have (their own additions) are kept at the end; keys it dropped are removed.
     */
    static String mergeIni(String user, String bundled) {
        java.util.Map<String, String> values = new java.util.HashMap<>();
        java.util.Map<String, StringBuilder> sections = new java.util.LinkedHashMap<>();
        String section = "";
        for (String l : user.split("\n", -1)) {
            String t = l.trim();
            if (t.startsWith("[")) {
                section = t;
                if (!sections.containsKey(t)) sections.put(t, new StringBuilder());
            }
            if (sections.containsKey(section)) sections.get(section).append(l).append('\n');
            int eq = t.indexOf('=');
            if (eq > 0 && !t.startsWith(";") && !t.startsWith("#"))
                values.put(section + "\n" + t.substring(0, eq).trim(), t.substring(eq + 1).trim());
        }
        StringBuilder out = new StringBuilder();
        section = "";
        String[] lines = bundled.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String l = lines[i], t = l.trim();
            if (t.startsWith("[")) {
                section = t;
                sections.remove(t);
            }
            int eq = l.indexOf('=');
            // A line the patch sets (its options) takes the patch's value at every patch
            String v = eq > 0 && !t.startsWith(";") && !t.startsWith("#") && !l.contains(SET_BY_PATCH)
                    ? values.get(section + "\n" + l.substring(0, eq).trim()) : null;
            out.append(v != null ? l.substring(0, eq + 1) + v : l);
            if (i < lines.length - 1) out.append('\n');
        }
        for (StringBuilder s : sections.values()) {
            while (out.length() > 0 && Character.isWhitespace(out.charAt(out.length() - 1))) out.setLength(out.length() - 1);
            out.append("\n\n").append(s.toString().replaceAll("\\s+$", "")).append('\n');
        }
        return out.toString();
    }
}
