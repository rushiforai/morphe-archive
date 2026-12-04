package dev.jason.gboardpatches.extension.backuprestore;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Map;

import dev.jason.gboardpatches.extension.keyeffects.GboardKeySoundsEngine;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Mirrors all imported custom key sound packs (files/gboard_patches_sounds/<pack>/<file>) into
 * a dedicated SharedPreferences store as Base64 entries during backup export, and unpacks them
 * back to disk on restore so imported Keys Cafe / custom sound packs survive reinstalls.
 */
public final class GboardKeySoundsBackupBridge {
    public static final String MIRROR_PREF_FILE = "gboard_patches_custom_sounds_backup_mirror";
    private static final String SOUNDS_ROOT_DIR = "gboard_patches_sounds";
    private static final String KEY_PREFIX = "pack_file:";
    private static final long MAX_SINGLE_FILE_BYTES = 512L * 1024L;

    private GboardKeySoundsBackupBridge() {
    }

    public static void snapshotToMirror(Context context, SharedPreferences mirror) {
        if (context == null || mirror == null) {
            return;
        }
        try {
            SharedPreferences.Editor editor = mirror.edit();
            editor.clear();

            File root = new File(context.getFilesDir(), SOUNDS_ROOT_DIR);
            File[] packDirs = root.isDirectory() ? root.listFiles() : null;
            if (packDirs != null) {
                for (File packDir : packDirs) {
                    if (packDir == null || !packDir.isDirectory()) {
                        continue;
                    }
                    String packName = sanitizeSegment(packDir.getName());
                    if (packName.isEmpty()) {
                        continue;
                    }
                    File[] audioFiles = packDir.listFiles();
                    if (audioFiles == null) {
                        continue;
                    }
                    for (File audio : audioFiles) {
                        if (audio == null || !audio.isFile()) {
                            continue;
                        }
                        if (!GboardKeySoundsEngine.isSupportedAudioName(audio.getName())) {
                            continue;
                        }
                        if (audio.length() <= 0L || audio.length() > MAX_SINGLE_FILE_BYTES) {
                            continue;
                        }
                        String fileName = sanitizeSegment(audio.getName());
                        if (fileName.isEmpty()) {
                            continue;
                        }
                        byte[] bytes = readAllBytes(audio);
                        if (bytes != null && bytes.length > 0) {
                            String encoded = Base64.encodeToString(bytes, Base64.NO_WRAP);
                            editor.putString(KEY_PREFIX + packName + "/" + fileName, encoded);
                        }
                    }
                }
            }
            editor.commit();
        } catch (Throwable ignored) {
        }
    }

    public static boolean restoreFromMirror(Context context) {
        return restoreFromMirror(context, false);
    }

    public static boolean restoreFromMirror(Context context, boolean merge) {
        if (context == null) {
            return false;
        }
        try {
            SharedPreferences mirror = GboardPatchesSettings.openPreferences(context, MIRROR_PREF_FILE);
            if (mirror == null) {
                return false;
            }
            Map<String, ?> all = mirror.getAll();
            if (all == null || all.isEmpty()) {
                return true;
            }
            File root = new File(context.getFilesDir(), SOUNDS_ROOT_DIR);
            if (!root.exists()) {
                root.mkdirs();
            }
            boolean wroteAny = false;
            for (Map.Entry<String, ?> entry : all.entrySet()) {
                String key = entry.getKey();
                Object val = entry.getValue();
                if (key == null || !key.startsWith(KEY_PREFIX) || !(val instanceof String b64)) {
                    continue;
                }
                String rel = key.substring(KEY_PREFIX.length());
                int slash = rel.indexOf('/');
                if (slash <= 0 || slash >= rel.length() - 1) {
                    continue;
                }
                String packName = sanitizeSegment(rel.substring(0, slash));
                String fileName = sanitizeSegment(rel.substring(slash + 1));
                if (packName.isEmpty() || fileName.isEmpty()
                        || !GboardKeySoundsEngine.isSupportedAudioName(fileName)) {
                    continue;
                }
                byte[] bytes = Base64.decode(b64, Base64.DEFAULT);
                if (bytes == null || bytes.length == 0) {
                    continue;
                }
                File packDir = new File(root, packName);
                if (!packDir.exists()) {
                    packDir.mkdirs();
                }
                File target = new File(packDir, fileName);
                if (merge && target.exists() && target.length() > 0L) {
                    continue;
                }
                try (FileOutputStream fos = new FileOutputStream(target)) {
                    fos.write(bytes);
                }
                wroteAny = true;
            }
            if (wroteAny) {
                GboardKeySoundsEngine.invalidateCache();
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static byte[] readAllBytes(File file) {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = fis.read(buf)) > 0) {
                bos.write(buf, 0, n);
            }
            return bos.toByteArray();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String sanitizeSegment(String raw) {
        if (raw == null) return "";
        return raw.replace("..", "").replace("/", "").replace("\\", "").trim();
    }
}
