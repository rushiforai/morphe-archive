package app.morphe.extension.swiftkey.mods.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import app.morphe.extension.swiftkey.CustomLayoutsRuntime;
import app.morphe.extension.swiftkey.mods.theme.ThemeStudioRuntime;

import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Exports and restores all mod state (SharedPreferences, imported custom layouts,
 * and Theme Studio profiles/icons/assets) as a single portable .zip archive.
 */
public final class ModBackup {
    private static final String TAG = "SwiftKeyModBackup";
    private static final String ENTRY_MANIFEST = "manifest.json";
    private static final String ENTRY_PREFS = "prefs.json";
    private static final String DIR_LAYOUTS = "custom_layouts/";
    private static final String DIR_THEME = "theme_studio/";
    private static final String SKIP_THEME_FILE = "last_raw_style.json";
    private static final int MAX_BACKUP_BYTES = 24 * 1024 * 1024;
    private static final int MAX_ENTRY_BYTES = 4 * 1024 * 1024;

    public static final class Summary {
        public final int prefs;
        public final int layouts;
        public final int themeFiles;

        public Summary(int prefs, int layouts, int themeFiles) {
            this.prefs = prefs;
            this.layouts = layouts;
            this.themeFiles = themeFiles;
        }

        public boolean isEmpty() {
            return prefs == 0 && layouts == 0 && themeFiles == 0;
        }
    }

    private ModBackup() {
    }

    /** Writes a full backup archive to {@code out} and returns counts of saved items. */
    public static Summary exportBackup(Context context, OutputStream out) throws Exception {
        int prefCount = 0;
        int layoutCount = 0;
        int themeCount = 0;

        try (ZipOutputStream zos = new ZipOutputStream(out)) {
            // 1. Mod SharedPreferences with explicit value types.
            SharedPreferences sp = ModSettings.preferences(context);
            JSONObject prefsJson = new JSONObject();
            Map<String, ?> all = sp.getAll();
            for (Map.Entry<String, ?> e : all.entrySet()) {
                String k = e.getKey();
                Object v = e.getValue();
                if (k == null || v == null) continue;
                JSONObject typed = new JSONObject();
                if (v instanceof Boolean) {
                    typed.put("t", "b").put("v", v);
                } else if (v instanceof Integer) {
                    typed.put("t", "i").put("v", v);
                } else if (v instanceof Long) {
                    typed.put("t", "l").put("v", v);
                } else if (v instanceof Float) {
                    typed.put("t", "f").put("v", ((Float) v).doubleValue());
                } else if (v instanceof String) {
                    typed.put("t", "s").put("v", v);
                } else {
                    continue;
                }
                prefsJson.put(k, typed);
                prefCount++;
            }
            writeZipText(zos, ENTRY_PREFS, prefsJson.toString(2));

            // 2. Custom layout overrides.
            if (CustomLayoutsRuntime.isPatchEnabled()) {
                File layoutsDir = CustomLayoutsRuntime.getOverridesDir(context);
                if (layoutsDir != null && layoutsDir.isDirectory()) {
                    File[] files = layoutsDir.listFiles();
                    if (files != null) {
                        for (File f : files) {
                            if (!f.isFile() || !f.getName().endsWith(".json") || f.length() == 0) continue;
                            byte[] data = readFileBytes(f, MAX_ENTRY_BYTES);
                            if (data == null || data.length == 0) continue;
                            writeZipBytes(zos, DIR_LAYOUTS + f.getName(), data);
                            layoutCount++;
                        }
                    }
                }
            }

            // 3. Theme Studio configs, icons, and custom assets (excluding cache file last_raw_style.json).
            if (ThemeStudioRuntime.isPatchEnabled()) {
                File studioDir = ThemeStudioRuntime.getStudioDir(context);
                if (studioDir != null && studioDir.isDirectory()) {
                    themeCount += addDirectoryToZip(zos, studioDir, "", DIR_THEME);
                }
            }

            // 4. Manifest metadata.
            JSONObject manifest = new JSONObject();
            manifest.put("version", 1);
            manifest.put("createdAt", System.currentTimeMillis());
            manifest.put("prefs", prefCount);
            manifest.put("layouts", layoutCount);
            manifest.put("themeFiles", themeCount);
            writeZipText(zos, ENTRY_MANIFEST, manifest.toString(2));
            zos.flush();
        }
        Log.i(TAG, "Backup exported: prefs=" + prefCount + " layouts=" + layoutCount + " themeFiles=" + themeCount);
        return new Summary(prefCount, layoutCount, themeCount);
    }

    /** Restores settings, custom layouts, and Theme Studio files from a backup archive. */
    public static Summary restoreBackup(Context context, byte[] zipBytes) throws Exception {
        if (zipBytes == null || zipBytes.length < 4 || zipBytes.length > MAX_BACKUP_BYTES) {
            throw new IllegalArgumentException("Invalid backup archive size");
        }
        int prefCount = 0;
        int layoutCount = 0;
        int themeCount = 0;
        boolean sawAnyBackupEntry = false;

        File layoutsDir = CustomLayoutsRuntime.getOverridesDir(context);
        File studioDir = ThemeStudioRuntime.getStudioDir(context);

        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    zis.closeEntry();
                    continue;
                }
                String name = normalizeEntryName(entry.getName());
                if (name == null || name.isEmpty() || name.endsWith(".tmp")) {
                    zis.closeEntry();
                    continue;
                }

                if (ENTRY_MANIFEST.equals(name)) {
                    sawAnyBackupEntry = true;
                } else if (ENTRY_PREFS.equals(name)) {
                    byte[] data = readStreamBytes(zis, MAX_ENTRY_BYTES);
                    if (data != null && data.length > 0) {
                        prefCount += restorePrefs(context, new String(data, StandardCharsets.UTF_8));
                        sawAnyBackupEntry = true;
                    }
                } else if (name.startsWith(DIR_LAYOUTS) && name.endsWith(".json")) {
                    String fileName = name.substring(DIR_LAYOUTS.length());
                    if (!fileName.contains("/") && fileName.length() > 5 && layoutsDir != null) {
                        byte[] data = readStreamBytes(zis, MAX_ENTRY_BYTES);
                        if (data != null && CustomLayoutsRuntime.validateLayoutBytes(data)) {
                            String entryName = fileName.substring(0, fileName.length() - 5);
                            if (CustomLayoutsRuntime.saveOverride(context, entryName, data)) {
                                layoutCount++;
                                sawAnyBackupEntry = true;
                            }
                        }
                    }
                } else if (name.startsWith(DIR_THEME)) {
                    String rel = name.substring(DIR_THEME.length());
                    if (!rel.isEmpty() && !SKIP_THEME_FILE.equals(rel) && studioDir != null) {
                        byte[] data = readStreamBytes(zis, MAX_ENTRY_BYTES);
                        if (data != null && data.length > 0) {
                            File target = new File(studioDir, rel);
                            if (writeFileAtomic(target, data)) {
                                themeCount++;
                                sawAnyBackupEntry = true;
                            }
                        }
                    }
                }
                zis.closeEntry();
            }
        }

        if (!sawAnyBackupEntry) {
            throw new IllegalArgumentException("Archive is not a SwiftKey mod backup");
        }
        if (layoutCount > 0) {
            CustomLayoutsRuntime.refreshOverrides(context);
            CustomLayoutsRuntime.clearLayoutCachesAndReload();
        }
        if (themeCount > 0) {
            ThemeStudioRuntime.reloadFromDisk(context);
        }
        Log.i(TAG, "Backup restored: prefs=" + prefCount + " layouts=" + layoutCount + " themeFiles=" + themeCount);
        return new Summary(prefCount, layoutCount, themeCount);
    }

    private static int restorePrefs(Context context, String json) throws Exception {
        JSONObject obj = new JSONObject(json);
        SharedPreferences sp = ModSettings.preferences(context);
        SharedPreferences.Editor ed = sp.edit();
        int count = 0;
        Iterator<String> keys = obj.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            JSONObject typed = obj.optJSONObject(key);
            if (typed == null) continue;
            String type = typed.optString("t", "");
            switch (type) {
                case "b":
                    ed.putBoolean(key, typed.optBoolean("v", false));
                    count++;
                    break;
                case "i":
                    ed.putInt(key, typed.optInt("v", 0));
                    count++;
                    break;
                case "l":
                    ed.putLong(key, typed.optLong("v", 0L));
                    count++;
                    break;
                case "f":
                    ed.putFloat(key, (float) typed.optDouble("v", 0.0));
                    count++;
                    break;
                case "s":
                    ed.putString(key, typed.optString("v", ""));
                    count++;
                    break;
                default:
                    break;
            }
        }
        ed.apply();
        return count;
    }

    private static int addDirectoryToZip(ZipOutputStream zos, File dir, String relPrefix, String zipPrefix) throws Exception {
        int count = 0;
        File[] children = dir.listFiles();
        if (children == null) return 0;
        for (File child : children) {
            String name = child.getName();
            if (name.endsWith(".tmp")) continue;
            String rel = relPrefix.isEmpty() ? name : relPrefix + "/" + name;
            if (child.isDirectory()) {
                count += addDirectoryToZip(zos, child, rel, zipPrefix);
            } else if (child.isFile() && child.length() > 0 && !SKIP_THEME_FILE.equals(rel)) {
                byte[] data = readFileBytes(child, MAX_ENTRY_BYTES);
                if (data != null && data.length > 0) {
                    writeZipBytes(zos, zipPrefix + rel, data);
                    count++;
                }
            }
        }
        return count;
    }

    private static String normalizeEntryName(String raw) {
        if (raw == null) return null;
        String s = raw.replace('\\', '/').trim();
        while (s.startsWith("/")) s = s.substring(1);
        if (s.contains("..")) return null;
        return s;
    }

    private static void writeZipText(ZipOutputStream zos, String name, String text) throws Exception {
        writeZipBytes(zos, name, text.getBytes(StandardCharsets.UTF_8));
    }

    private static void writeZipBytes(ZipOutputStream zos, String name, byte[] data) throws Exception {
        ZipEntry entry = new ZipEntry(name);
        zos.putNextEntry(entry);
        zos.write(data);
        zos.closeEntry();
    }

    private static byte[] readFileBytes(File file, int maxBytes) throws Exception {
        if (file.length() > maxBytes) return null;
        try (FileInputStream in = new FileInputStream(file)) {
            return readStreamBytes(in, maxBytes);
        }
    }

    private static byte[] readStreamBytes(java.io.InputStream in, int maxBytes) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int total = 0;
        int n;
        while ((n = in.read(buf)) > 0) {
            total += n;
            if (total > maxBytes) return null;
            out.write(buf, 0, n);
        }
        return out.toByteArray();
    }

    private static boolean writeFileAtomic(File target, byte[] data) {
        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            return false;
        }
        File tmp = new File(parent, target.getName() + ".tmp");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(data);
            out.flush();
        } catch (Throwable t) {
            tmp.delete();
            return false;
        }
        if (target.exists() && !target.delete()) {
            tmp.delete();
            return false;
        }
        if (!tmp.renameTo(target)) {
            tmp.delete();
            return false;
        }
        return true;
    }
}
