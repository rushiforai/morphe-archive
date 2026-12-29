package app.morphe.extension.swiftkey.mods.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import app.morphe.extension.swiftkey.CustomLayoutsRuntime;
import app.morphe.extension.swiftkey.mods.theme.ThemeStudioRuntime;
import hooman.morphe.extension.swiftkey.gigaam.GigaAmVoiceConfig;

import org.json.JSONArray;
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
    static final int THEME = 1;
    static final int LAYOUTS = 2;
    static final int SETTINGS = 4;
    static final int CLIPBOARD = 8;
    static final int ALL = THEME | LAYOUTS | SETTINGS | CLIPBOARD;
    private static final String TAG = "SwiftKeyModBackup";
    private static final String ENTRY_MANIFEST = "manifest.json";
    private static final String ENTRY_PREFS = "prefs.json";
    private static final String ENTRY_VOICE_PREFS = "voice_prefs.json";
    private static final String ENTRY_CLIPBOARD = "sk_clipboard.json";
    private static final String DIR_CLIPBOARD_IMAGES = "clipboard_images/";
    private static final String DIR_LAYOUTS = "custom_layouts/";
    private static final String DIR_THEME = "theme_studio/";
    private static final String SKIP_THEME_FILE = "last_raw_style.json";
    static final int MAX_BACKUP_BYTES = 64 * 1024 * 1024;
    private static final int MAX_ENTRY_BYTES = 8 * 1024 * 1024;

    public static final class Summary {
        public final int prefs;
        public final int layouts;
        public final int themeFiles;
        public final int clipboard;
        public final int clipboardImages;

        public Summary(int prefs, int layouts, int themeFiles) {
            this(prefs, layouts, themeFiles, 0, 0);
        }

        public Summary(int prefs, int layouts, int themeFiles, int clipboard) {
            this(prefs, layouts, themeFiles, clipboard, 0);
        }

        public Summary(int prefs, int layouts, int themeFiles, int clipboard, int clipboardImages) {
            this.prefs = prefs;
            this.layouts = layouts;
            this.themeFiles = themeFiles;
            this.clipboard = clipboard;
            this.clipboardImages = clipboardImages;
        }

        public boolean isEmpty() {
            return prefs == 0 && layouts == 0 && themeFiles == 0 && clipboard == 0 && clipboardImages == 0;
        }
    }

    private ModBackup() {
    }

    /** Writes the selected sections to {@code out} and returns counts of saved items. */
    static Summary exportBackup(Context context, OutputStream out, int sections) throws Exception {
        if (sections == 0 || (sections & ~ALL) != 0) {
            throw new IllegalArgumentException("Invalid backup sections");
        }
        int prefCount = 0;
        int layoutCount = 0;
        int themeCount = 0;
        int clipboardCount = 0;
        int clipboardImageCount = 0;

        try (ZipOutputStream zos = new ZipOutputStream(out)) {
            if ((sections & SETTINGS) != 0) {
                JSONObject prefs = encodePrefs(ModSettings.preferences(context).getAll(), false);
                prefCount = prefs.length();
                writeZipText(zos, ENTRY_PREFS, prefs.toString(2));
                SharedPreferences voiceSp = context.getApplicationContext()
                        .getSharedPreferences(GigaAmVoiceConfig.PREFS_NAME, Context.MODE_PRIVATE);
                JSONObject voicePrefs = encodePrefs(voiceSp.getAll(), true);
                if (voicePrefs.length() > 0) {
                    prefCount += voicePrefs.length();
                    writeZipText(zos, ENTRY_VOICE_PREFS, voicePrefs.toString(2));
                }
            }

            // 2. Custom layout overrides.
            if ((sections & LAYOUTS) != 0 && CustomLayoutsRuntime.isPatchEnabled()) {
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
            if ((sections & THEME) != 0 && ThemeStudioRuntime.isPatchEnabled()) {
                File studioDir = ThemeStudioRuntime.getStudioDir(context);
                if (studioDir != null && studioDir.isDirectory()) {
                    themeCount += addDirectoryToZip(zos, studioDir, "", DIR_THEME);
                }
            }

            // 4. SwiftKey local clipboard history, pinned items (sk_clipboard.json), and clipboard images.
            if ((sections & CLIPBOARD) != 0) {
                File clipFile = findClipboardFile(context, false);
                if (clipFile != null && clipFile.isFile() && clipFile.length() > 0) {
                    byte[] data = readFileBytes(clipFile, MAX_ENTRY_BYTES);
                    if (data != null && data.length > 0) {
                        writeZipBytes(zos, ENTRY_CLIPBOARD, data);
                        clipboardCount = Math.max(1, countClipboardEntries(data));
                    }
                }
                File clipImagesDir = findClipboardImagesDir(context, false);
                if (clipImagesDir != null && clipImagesDir.isDirectory()) {
                    clipboardImageCount += addDirectoryToZip(zos, clipImagesDir, "", DIR_CLIPBOARD_IMAGES);
                }
            }

            // 5. Manifest metadata.
            JSONObject manifest = new JSONObject();
            manifest.put("version", 1);
            manifest.put("createdAt", System.currentTimeMillis());
            if (context != null && context.getPackageName() != null) {
                manifest.put("sourcePackage", context.getPackageName());
            }
            manifest.put("prefs", prefCount);
            manifest.put("layouts", layoutCount);
            manifest.put("themeFiles", themeCount);
            manifest.put("clipboard", clipboardCount);
            manifest.put("clipboardImages", clipboardImageCount);
            writeZipText(zos, ENTRY_MANIFEST, manifest.toString(2));
            zos.flush();
        }
        Log.i(TAG, "Backup exported: prefs=" + prefCount + " layouts=" + layoutCount + " themeFiles=" + themeCount + " clipboard=" + clipboardCount + " clipboardImages=" + clipboardImageCount);
        return new Summary(prefCount, layoutCount, themeCount, clipboardCount, clipboardImageCount);
    }

    private static boolean isSecretVoiceKey(String key) {
        return GigaAmVoiceConfig.KEY_DEEPGRAM_API_KEY.equals(key)
                || GigaAmVoiceConfig.KEY_GROQ_API_KEY.equals(key)
                || GigaAmVoiceConfig.KEY_ELEVENLABS_API_KEY.equals(key);
    }

    private static JSONObject encodePrefs(Map<String, ?> all, boolean skipSecretVoiceKeys) throws Exception {
        JSONObject prefs = new JSONObject();
        for (Map.Entry<String, ?> entry : all.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (key == null || value == null) continue;
            if (skipSecretVoiceKeys && isSecretVoiceKey(key)) continue;
            JSONObject typed = new JSONObject();
            if (value instanceof Boolean) {
                typed.put("t", "b").put("v", value);
            } else if (value instanceof Integer) {
                typed.put("t", "i").put("v", value);
            } else if (value instanceof Long) {
                typed.put("t", "l").put("v", value);
            } else if (value instanceof Float) {
                typed.put("t", "f").put("v", ((Float) value).doubleValue());
            } else if (value instanceof String) {
                typed.put("t", "s").put("v", value);
            } else {
                continue;
            }
            prefs.put(key, typed);
        }
        return prefs;
    }

    /** Restores settings, custom layouts, and Theme Studio files from a backup archive. */
    public static Summary restoreBackup(Context context, byte[] zipBytes) throws Exception {
        if (zipBytes == null || zipBytes.length < 4 || zipBytes.length > MAX_BACKUP_BYTES) {
            throw new IllegalArgumentException("Invalid backup archive size");
        }
        int prefCount = 0;
        int layoutCount = 0;
        int themeCount = 0;
        int clipboardCount = 0;
        int clipboardImageCount = 0;
        boolean sawAnyBackupEntry = false;
        String sourcePackage = null;
        byte[] pendingClipboardBytes = null;

        File layoutsDir = CustomLayoutsRuntime.getOverridesDir(context);
        File studioDir = ThemeStudioRuntime.getStudioDir(context);
        File clipImagesDir = findClipboardImagesDir(context, true);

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
                    byte[] data = readStreamBytes(zis, MAX_ENTRY_BYTES);
                    if (data != null && data.length > 0) {
                        try {
                            JSONObject manifest = new JSONObject(new String(data, StandardCharsets.UTF_8));
                            String pkg = manifest.optString("sourcePackage", "");
                            if (!pkg.isEmpty()) sourcePackage = pkg;
                        } catch (Throwable ignored) {}
                    }
                    sawAnyBackupEntry = true;
                } else if (ENTRY_PREFS.equals(name)) {
                    byte[] data = readStreamBytes(zis, MAX_ENTRY_BYTES);
                    if (data != null && data.length > 0) {
                        prefCount += restorePrefs(ModSettings.preferences(context), new String(data, StandardCharsets.UTF_8), false);
                        sawAnyBackupEntry = true;
                    }
                } else if (ENTRY_VOICE_PREFS.equals(name)) {
                    byte[] data = readStreamBytes(zis, MAX_ENTRY_BYTES);
                    if (data != null && data.length > 0) {
                        SharedPreferences voiceSp = context.getApplicationContext()
                                .getSharedPreferences(GigaAmVoiceConfig.PREFS_NAME, Context.MODE_PRIVATE);
                        prefCount += restorePrefs(voiceSp, new String(data, StandardCharsets.UTF_8), true);
                        sawAnyBackupEntry = true;
                    }
                } else if (ENTRY_CLIPBOARD.equals(name)) {
                    byte[] data = readStreamBytes(zis, MAX_ENTRY_BYTES);
                    if (data != null && data.length > 0 && isValidJsonBytes(data)) {
                        pendingClipboardBytes = data;
                        sawAnyBackupEntry = true;
                    }
                } else if (name.startsWith(DIR_CLIPBOARD_IMAGES)) {
                    String rel = name.substring(DIR_CLIPBOARD_IMAGES.length());
                    if (!rel.isEmpty() && clipImagesDir != null) {
                        byte[] data = readStreamBytes(zis, MAX_ENTRY_BYTES);
                        if (data != null && data.length > 0) {
                            File target = new File(clipImagesDir, rel);
                            if (writeFileAtomic(target, data)) {
                                clipboardImageCount++;
                                sawAnyBackupEntry = true;
                            }
                        }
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

        if (pendingClipboardBytes != null) {
            String targetPkg = context != null ? context.getPackageName() : null;
            byte[] rewritten = rewriteClipboardPackage(pendingClipboardBytes, sourcePackage, targetPkg);
            File clipTarget = findClipboardFile(context, true);
            if (clipTarget != null && writeFileAtomic(clipTarget, rewritten)) {
                clipboardCount = Math.max(1, countClipboardEntries(rewritten));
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
        Log.i(TAG, "Backup restored: prefs=" + prefCount + " layouts=" + layoutCount + " themeFiles=" + themeCount + " clipboard=" + clipboardCount + " clipboardImages=" + clipboardImageCount);
        return new Summary(prefCount, layoutCount, themeCount, clipboardCount, clipboardImageCount);
    }

    private static int restorePrefs(SharedPreferences sp, String json, boolean skipSecretVoiceKeys) throws Exception {
        JSONObject obj = new JSONObject(json);
        SharedPreferences.Editor ed = sp.edit();
        int count = 0;
        Iterator<String> keys = obj.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            if (skipSecretVoiceKeys && isSecretVoiceKey(key)) continue;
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

    static File findClipboardImagesDir(Context context, boolean forWrite) {
        if (context == null) return null;
        File filesDir = context.getFilesDir();
        if (filesDir == null) return null;
        File dir = new File(filesDir, "clipboard_images");
        if (dir.isDirectory()) return dir;
        return forWrite ? dir : null;
    }

    static byte[] rewriteClipboardPackage(byte[] data, String sourcePackage, String targetPackage) {
        if (data == null || targetPackage == null || targetPackage.isEmpty()) return data;
        String json = new String(data, StandardCharsets.UTF_8);
        String updated = json
                .replaceAll("content://com\\.touchtype\\.swiftkey(?:\\.[a-zA-Z0-9_]+)*\\.fileprovider/",
                        "content://" + targetPackage + ".fileprovider/")
                .replaceAll("content:\\\\/\\\\/com\\.touchtype\\.swiftkey(?:\\.[a-zA-Z0-9_]+)*\\.fileprovider\\\\/",
                        "content:\\\\/\\\\/" + targetPackage + ".fileprovider\\\\/")
                .replaceAll("(/data/(?:user/\\d+|data)/)com\\.touchtype\\.swiftkey(?:\\.[a-zA-Z0-9_]+)*(/files/clipboard_images/)",
                        "$1" + targetPackage + "$2")
                .replaceAll("(\\\\/data\\\\/(?:user\\\\/\\d+|data)\\\\/)com\\.touchtype\\.swiftkey(?:\\.[a-zA-Z0-9_]+)*(\\\\/files\\\\/clipboard_images\\\\/)",
                        "$1" + targetPackage + "$2");
        if (sourcePackage != null && !sourcePackage.isEmpty() && !sourcePackage.equals(targetPackage)) {
            updated = updated
                    .replace(sourcePackage + ".fileprovider", targetPackage + ".fileprovider")
                    .replace("/" + sourcePackage + "/files/clipboard_images", "/" + targetPackage + "/files/clipboard_images")
                    .replace("\\/" + sourcePackage + "\\/files\\/clipboard_images", "\\/" + targetPackage + "\\/files\\/clipboard_images");
        }
        return updated.equals(json) ? data : updated.getBytes(StandardCharsets.UTF_8);
    }

    static File findClipboardFile(Context context, boolean forWrite) {
        if (context == null) return null;
        File filesDir = context.getFilesDir();
        if (filesDir == null) return null;
        File direct = new File(filesDir, ENTRY_CLIPBOARD);
        if (direct.isFile()) return direct;
        File[] children = filesDir.listFiles();
        if (children != null) {
            for (File child : children) {
                if (child.isDirectory()) {
                    File nested = new File(child, ENTRY_CLIPBOARD);
                    if (nested.isFile()) return nested;
                }
            }
        }
        return forWrite ? direct : null;
    }

    private static boolean isValidJsonBytes(byte[] data) {
        try {
            String s = new String(data, StandardCharsets.UTF_8).trim();
            if (s.startsWith("[")) {
                new JSONArray(s);
                return true;
            }
            if (s.startsWith("{")) {
                new JSONObject(s);
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static int countClipboardEntries(byte[] data) {
        try {
            String s = new String(data, StandardCharsets.UTF_8).trim();
            if (s.startsWith("[")) {
                return new JSONArray(s).length();
            }
            if (s.startsWith("{")) {
                JSONObject obj = new JSONObject(s);
                Iterator<String> it = obj.keys();
                int best = 0;
                while (it.hasNext()) {
                    Object val = obj.opt(it.next());
                    if (val instanceof JSONArray) {
                        int len = ((JSONArray) val).length();
                        if (len > best) best = len;
                    }
                }
                return best > 0 ? best : 1;
            }
        } catch (Throwable ignored) {}
        return 0;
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
