package dev.jason.gboardpatches.extension.backuprestore;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import dev.jason.gboardpatches.extension.keyeffects.GboardKeySoundsEngine;
import dev.jason.gboardpatches.extension.keyeffects.GboardKeySoundsArchive;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** Mirrors bounded imported sound-pack files into the typed backup module. */
public final class GboardKeySoundsBackupBridge {
    public static final String MIRROR_PREF_FILE = "gboard_patches_custom_sounds_backup_mirror";
    private static final String KEY_PREFIX = "pack_file:";
    private static final int MAX_FILE_COUNT = 128;
    private static final int MAX_FILE_BYTES = GboardKeySoundsArchive.MAX_AUDIO_FILE_BYTES;
    private static final int MAX_TOTAL_BYTES = GboardKeySoundsArchive.MAX_TOTAL_AUDIO_BYTES;

    private GboardKeySoundsBackupBridge() {
    }

    public static boolean snapshotToMirror(Context context, SharedPreferences mirror) {
        if (context == null || mirror == null) {
            return false;
        }
        File root = GboardKeySoundsEngine.getSoundsRootDir(context);
        Map<String, String> encodedFiles = new LinkedHashMap<>();
        long totalBytes = 0L;
        File[] packDirs = root.listFiles();
        if (packDirs != null) {
            for (File packDir : packDirs) {
                if (packDir == null || !packDir.isDirectory()
                        || packDir.getName().startsWith(".import-")) {
                    continue;
                }
                String packName = safeSegment(packDir.getName());
                if (packName == null) {
                    return false;
                }
                File[] files = packDir.listFiles();
                if (files == null) {
                    continue;
                }
                for (File audio : files) {
                    if (audio == null || !audio.isFile()
                            || !GboardKeySoundsEngine.isSupportedAudioName(audio.getName())) {
                        continue;
                    }
                    String fileName = safeSegment(audio.getName());
                    long length = audio.length();
                    if (fileName == null || length <= 0L || length > MAX_FILE_BYTES
                            || encodedFiles.size() >= MAX_FILE_COUNT
                            || totalBytes + length > MAX_TOTAL_BYTES) {
                        return false;
                    }
                    byte[] bytes = readFile(audio, (int) length);
                    if (bytes == null || bytes.length != length) {
                        return false;
                    }
                    totalBytes += bytes.length;
                    encodedFiles.put(KEY_PREFIX + packName + "/" + fileName,
                            Base64.encodeToString(bytes, Base64.NO_WRAP));
                }
            }
        }

        SharedPreferences.Editor editor = mirror.edit().clear();
        for (Map.Entry<String, String> entry : encodedFiles.entrySet()) {
            editor.putString(entry.getKey(), entry.getValue());
        }
        return editor.commit();
    }

    public static boolean restoreFromMirror(Context context) {
        if (context == null) {
            return false;
        }
        SharedPreferences mirror =
                GboardPatchesSettings.openPreferences(context, MIRROR_PREF_FILE);
        if (mirror == null) {
            return false;
        }
        Map<String, ?> values = mirror.getAll();
        Map<String, byte[]> files = new LinkedHashMap<>();
        long totalBytes = 0L;
        for (Map.Entry<String, ?> entry : values.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (key == null || !key.startsWith(KEY_PREFIX)) {
                continue;
            }
            if (!(value instanceof String encoded) || encoded.length() > 700_000
                    || files.size() >= MAX_FILE_COUNT) {
                return false;
            }
            String relativePath = key.substring(KEY_PREFIX.length());
            int slash = relativePath.indexOf('/');
            if (slash <= 0 || slash != relativePath.lastIndexOf('/')
                    || slash == relativePath.length() - 1) {
                return false;
            }
            String packName = safeSegment(relativePath.substring(0, slash));
            String fileName = safeSegment(relativePath.substring(slash + 1));
            if (packName == null || fileName == null
                    || !GboardKeySoundsEngine.isSupportedAudioName(fileName)) {
                return false;
            }
            byte[] decoded;
            try {
                decoded = Base64.decode(encoded, Base64.DEFAULT);
            } catch (IllegalArgumentException invalidBase64) {
                return false;
            }
            if (decoded.length == 0 || decoded.length > MAX_FILE_BYTES
                    || totalBytes + decoded.length > MAX_TOTAL_BYTES) {
                return false;
            }
            totalBytes += decoded.length;
            files.put(packName + "/" + fileName, decoded);
        }

        File root = GboardKeySoundsEngine.getSoundsRootDir(context);
        File parent = root.getParentFile();
        if (parent == null) {
            return false;
        }
        File stagedRoot = new File(parent, root.getName() + ".restore-" + UUID.randomUUID());
        File previousRoot = new File(parent, root.getName() + ".previous-" + UUID.randomUUID());
        if (!stagedRoot.mkdir()) {
            return false;
        }
        boolean installed = false;
        try {
            for (Map.Entry<String, byte[]> entry : files.entrySet()) {
                int slash = entry.getKey().indexOf('/');
                File packDir = new File(stagedRoot, entry.getKey().substring(0, slash));
                if (!packDir.exists() && !packDir.mkdir()) {
                    return false;
                }
                try (FileOutputStream output =
                             new FileOutputStream(new File(packDir, entry.getKey().substring(slash + 1)))) {
                    output.write(entry.getValue());
                }
            }
            boolean hadRoot = root.exists();
            if (hadRoot && !root.renameTo(previousRoot)) {
                return false;
            }
            if (!stagedRoot.renameTo(root)) {
                if (hadRoot) {
                    previousRoot.renameTo(root);
                }
                return false;
            }
            installed = true;
            GboardKeySoundsEngine.invalidateCache();
            return true;
        } catch (IOException failure) {
            return false;
        } finally {
            deleteRecursive(stagedRoot);
            if (installed) {
                deleteRecursive(previousRoot);
            } else if (previousRoot.exists() && !root.exists()) {
                previousRoot.renameTo(root);
            }
        }
    }

    private static byte[] readFile(File file, int expectedLength) {
        if (expectedLength < 0 || expectedLength > MAX_FILE_BYTES) {
            return null;
        }
        byte[] bytes = new byte[expectedLength];
        try (java.io.FileInputStream input = new java.io.FileInputStream(file)) {
            int offset = 0;
            while (offset < bytes.length) {
                int count = input.read(bytes, offset, bytes.length - offset);
                if (count < 0) {
                    return null;
                }
                offset += count;
            }
            return input.read() == -1 ? bytes : null;
        } catch (IOException failure) {
            return null;
        }
    }

    private static String safeSegment(String value) {
        if (value == null || value.isEmpty() || value.equals(".") || value.equals("..")
                || value.contains("/") || value.contains("\\") || value.indexOf('\0') >= 0) {
            return null;
        }
        return value;
    }

    private static void deleteRecursive(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursive(child);
                }
            }
        }
        file.delete();
    }
}
