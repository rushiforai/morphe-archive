package dev.jason.gboardpatches.extension.keyeffects;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Handler;
import android.os.Looper;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Low-latency SoundPool engine for imported custom key sound packs (.zip with .ogg/.wav/.mp3).
 * Supports per-pack role sounds: key (letters), back (Backspace), and function (Space/Enter/Shift),
 * matching Samsung Keys Cafe's 3-sound-per-theme model.
 */
public final class GboardKeySoundsEngine {
    public static final int ROLE_KEY = 0;
    public static final int ROLE_BACK = 1;
    public static final int ROLE_FUNCTION = 2;

    private static final String SOUNDS_DIR_NAME = "gboard_custom_key_sounds";
    private static final Object LOCK = new Object();

    private static SoundPool soundPool;
    private static String loadedPackName = null;
    private static final int[] LOADED_IDS = new int[] {0, 0, 0};
    private static int lastBackStreamId = 0;
    private static final float REPEAT_BACK_VOLUME_SCALE = 0.85f;
    // Quadratic perceptual curve ceiling so 50% matches Samsung Keyboard and 100% is never harsh.
    private static final float MAX_SOUND_POOL_GAIN = 0.45f;
    // Lazy so JVM unit tests calling static helpers don't touch Looper.getMainLooper() in <clinit>.
    private static Handler previewHandler;
    private static int previewGeneration = 0;

    private GboardKeySoundsEngine() {
    }

    public static File getSoundsRootDir(Context context) {
        File dir = new File(context.getFilesDir(), SOUNDS_DIR_NAME);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    private static volatile boolean bundledPacksChecked = false;

    private static void ensureBundledPacksInstalled(Context context) {
        if (bundledPacksChecked || context == null) {
            return;
        }
        synchronized (LOCK) {
            if (bundledPacksChecked) {
                return;
            }
            bundledPacksChecked = true;
            try {
                android.content.res.AssetManager assets = context.getAssets();
                String[] packs = assets.list(SOUNDS_DIR_NAME);
                if (packs == null || packs.length == 0) {
                    return;
                }
                File root = getSoundsRootDir(context);
                byte[] buf = new byte[8192];
                for (String pack : packs) {
                    String[] files = assets.list(SOUNDS_DIR_NAME + "/" + pack);
                    if (files == null || files.length == 0) {
                        continue;
                    }
                    File packDir = new File(root, pack);
                    if (packDir.isDirectory() && hasAudioFiles(packDir)) {
                        continue;
                    }
                    packDir.mkdirs();
                    for (String name : files) {
                        if (!isSupportedAudioName(name)) {
                            continue;
                        }
                        File outFile = new File(packDir, name);
                        try (java.io.InputStream in = assets.open(SOUNDS_DIR_NAME + "/" + pack + "/" + name);
                             FileOutputStream out = new FileOutputStream(outFile)) {
                            int r;
                            while ((r = in.read(buf)) > 0) {
                                out.write(buf, 0, r);
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public static List<String> listInstalledPacks(Context context) {
        if (context == null) {
            return Collections.emptyList();
        }
        ensureBundledPacksInstalled(context);
        File root = new File(context.getFilesDir(), SOUNDS_DIR_NAME);
        if (!root.isDirectory()) {
            return Collections.emptyList();
        }
        File[] children = root.listFiles();
        if (children == null || children.length == 0) {
            return Collections.emptyList();
        }
        List<String> names = new ArrayList<>();
        for (File child : children) {
            if (child.isDirectory() && hasAudioFiles(child)) {
                names.add(child.getName());
            }
        }
        Collections.sort(names, String.CASE_INSENSITIVE_ORDER);
        return names;
    }

    private static boolean hasAudioFiles(File dir) {
        File[] files = dir.listFiles();
        if (files == null) return false;
        for (File f : files) {
            if (f.isFile() && isSupportedAudioName(f.getName())) {
                return true;
            }
        }
        return false;
    }

    public static boolean isSupportedAudioName(String name) {
        if (name == null) return false;
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".ogg") || lower.endsWith(".wav") || lower.endsWith(".mp3");
    }

    /**
     * Imports a .zip archive containing either:
     * - multiple pack folders: "Calm/key.ogg", "Retro/key.ogg", "Retro/back.ogg", ...
     * - or flat audio files at root (stored under the zip filename).
     * Returns the list of imported pack names.
     */
    public static List<String> importSoundPackZip(
            Context context, String displayName, byte[] zipBytes) throws IOException {
        if (context == null || zipBytes == null || zipBytes.length < 22) {
            return Collections.emptyList();
        }
        File root = getSoundsRootDir(context);
        String fallbackPack = sanitizePackName(displayName);
        Map<String, List<String>> importedByPack = new HashMap<>();

        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            ZipEntry entry;
            byte[] buf = new byte[8192];
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    continue;
                }
                String rawName = entry.getName().replace('\\', '/');
                if (rawName.contains("..") || rawName.startsWith("__MACOSX/")) {
                    continue;
                }
                String fileName = rawName.substring(rawName.lastIndexOf('/') + 1);
                if (!isSupportedAudioName(fileName)) {
                    continue;
                }
                String packName;
                int slash = rawName.indexOf('/');
                if (slash > 0) {
                    packName = sanitizePackName(rawName.substring(0, slash));
                } else {
                    packName = fallbackPack;
                }
                File packDir = new File(root, packName);
                if (!packDir.exists()) {
                    packDir.mkdirs();
                }
                String targetFileName = normalizeRoleFilename(fileName);
                File outFile = new File(packDir, targetFileName);
                try (FileOutputStream fos = new FileOutputStream(outFile)) {
                    int n;
                    while ((n = zis.read(buf)) > 0) {
                        fos.write(buf, 0, n);
                    }
                }
                importedByPack.computeIfAbsent(packName, k -> new ArrayList<>()).add(targetFileName);
            }
        }

        List<String> result = new ArrayList<>(importedByPack.keySet());
        Collections.sort(result, String.CASE_INSENSITIVE_ORDER);
        if (!result.isEmpty()) {
            invalidateCache();
            String current = GboardKeyEffectsSettings.getActiveSoundPack(context);
            if (current.isEmpty() || !importedByPack.containsKey(current)) {
                GboardKeyEffectsSettings.writeActiveSoundPack(context, result.get(0));
            }
            if (!GboardKeyEffectsSettings.isCustomSoundEnabled(context)) {
                GboardKeyEffectsSettings.writeCustomSoundEnabled(context, true);
            }
        }
        return result;
    }

    public static void clearAllImportedPacks(Context context) {
        if (context == null) return;
        File root = new File(context.getFilesDir(), SOUNDS_DIR_NAME);
        deleteRecursive(root);
        invalidateCache();
        GboardKeyEffectsSettings.writeActiveSoundPack(context, "");
        GboardKeyEffectsSettings.writeCustomSoundEnabled(context, false);
    }

    private static void deleteRecursive(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] kids = f.listFiles();
            if (kids != null) {
                for (File k : kids) deleteRecursive(k);
            }
        }
        f.delete();
    }

    public static void play(Context context, int role) {
        if (context == null || !GboardKeyEffectsSettings.isCustomSoundEnabled(context)) {
            return;
        }
        String packName = GboardKeyEffectsSettings.getActiveSoundPack(context);
        if (packName.isEmpty()) {
            return;
        }
        playPack(context, packName, role);
    }

    public static void preloadIfEnabled(Context context) {
        if (context == null || !GboardKeyEffectsSettings.isCustomSoundEnabled(context)) {
            return;
        }
        String packName = GboardKeyEffectsSettings.getActiveSoundPack(context);
        if (packName.isEmpty()) {
            return;
        }
        try {
            ensurePackLoaded(context.getApplicationContext(), packName);
        } catch (Throwable ignored) {
        }
    }

    public static void playRepeatBack(Context context) {
        if (context == null || !GboardKeyEffectsSettings.isCustomSoundEnabled(context)) {
            return;
        }
        String packName = GboardKeyEffectsSettings.getActiveSoundPack(context);
        if (packName.isEmpty()) {
            return;
        }
        try {
            // Issue #95: load pack even when ringer is silent so the first press after unmuting plays.
            ensurePackLoaded(context.getApplicationContext(), packName);
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (am != null && am.getRingerMode() != AudioManager.RINGER_MODE_NORMAL) {
                return;
            }
            int soundId = LOADED_IDS[ROLE_BACK];
            if (soundId <= 0) {
                soundId = LOADED_IDS[ROLE_KEY];
            }
            if (soundPool == null || soundId <= 0) {
                return;
            }
            if (lastBackStreamId > 0) {
                try {
                    soundPool.stop(lastBackStreamId);
                } catch (Throwable ignored) {
                }
            }
            float volume = computeGain(GboardKeyEffectsSettings.getCustomSoundVolume(context))
                    * REPEAT_BACK_VOLUME_SCALE;
            lastBackStreamId = soundPool.play(soundId, volume, volume, 1, 0, 1.0f);
        } catch (Throwable ignored) {
        }
    }

    static float computeGain(int percent) {
        int clamped = Math.max(0, Math.min(100, percent));
        float t = clamped / 100.0f;
        return t * t * MAX_SOUND_POOL_GAIN;
    }

    public static void previewPack(Context context, String packName) {
        if (context == null || packName == null || packName.isEmpty()) {
            return;
        }
        playPack(context, packName, ROLE_KEY);
    }

    /**
     * Plays a short sequence (key, key, back, function) so the user can audition all roles in-place.
     *
     * @return false if the device ringer is silent or vibrate so the UI can notify the user.
     */
    public static boolean previewPackSequence(Context context, String packName) {
        if (context == null || packName == null || packName.isEmpty()) {
            return true;
        }
        try {
            Context app = context.getApplicationContext();
            boolean needsLoad;
            synchronized (LOCK) {
                needsLoad = !packName.equals(loadedPackName) || soundPool == null || LOADED_IDS[ROLE_KEY] <= 0;
            }
            ensurePackLoaded(app, packName);
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (am != null && am.getRingerMode() != AudioManager.RINGER_MODE_NORMAL) {
                return false;
            }
            final int gen;
            synchronized (LOCK) {
                previewGeneration++;
                gen = previewGeneration;
            }
            Handler handler = previewHandler();
            if (handler != null) {
                handler.removeCallbacksAndMessages(null);
            }
            final long baseDelay = needsLoad ? 80L : 0L;
            final int[] roles = new int[] {ROLE_KEY, ROLE_KEY, ROLE_BACK, ROLE_FUNCTION};
            final long[] offsets = new long[] {0L, 170L, 360L, 560L};
            for (int i = 0; i < roles.length; i++) {
                final int role = roles[i];
                if (handler != null) {
                    handler.postDelayed(() -> {
                        synchronized (LOCK) {
                            if (gen != previewGeneration) {
                                return;
                            }
                        }
                        playPack(app, packName, role);
                    }, baseDelay + offsets[i]);
                } else if (i == 0) {
                    playPack(app, packName, role);
                }
            }
            return true;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static Handler previewHandler() {
        synchronized (LOCK) {
            if (previewHandler == null) {
                Looper looper = Looper.getMainLooper();
                if (looper != null) {
                    previewHandler = new Handler(looper);
                }
            }
            return previewHandler;
        }
    }

    private static void playPack(Context context, String packName, int role) {
        try {
            // Issue #95: load pack even when ringer is silent so the first press after unmuting plays.
            ensurePackLoaded(context.getApplicationContext(), packName);
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (am != null && am.getRingerMode() != AudioManager.RINGER_MODE_NORMAL) {
                return;
            }
            int clampedRole = (role >= 0 && role <= 2) ? role : ROLE_KEY;
            int soundId = LOADED_IDS[clampedRole];
            if (soundId <= 0) {
                soundId = LOADED_IDS[ROLE_KEY];
            }
            if (soundPool == null || soundId <= 0) {
                return;
            }
            float volume = computeGain(GboardKeyEffectsSettings.getCustomSoundVolume(context));
            soundPool.play(soundId, volume, volume, 1, 0, 1.0f);
        } catch (Throwable ignored) {
        }
    }

    public static void invalidateCache() {
        synchronized (LOCK) {
            if (previewHandler != null) {
                previewHandler.removeCallbacksAndMessages(null);
            }
            previewGeneration++;
            loadedPackName = null;
            Arrays.fill(LOADED_IDS, 0);
            lastBackStreamId = 0;
            if (soundPool != null) {
                try {
                    soundPool.release();
                } catch (Throwable ignored) {
                }
                soundPool = null;
            }
        }
    }

    private static void ensurePackLoaded(Context appContext, String packName) {
        synchronized (LOCK) {
            if (packName.equals(loadedPackName) && soundPool != null && LOADED_IDS[ROLE_KEY] > 0) {
                return;
            }
            if (soundPool != null) {
                try {
                    soundPool.release();
                } catch (Throwable ignored) {
                }
            }
            Arrays.fill(LOADED_IDS, 0);
            AudioAttributes attrs = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            SoundPool pool = new SoundPool.Builder()
                    .setMaxStreams(6)
                    .setAudioAttributes(attrs)
                    .build();
            File packDir = new File(new File(appContext.getFilesDir(), SOUNDS_DIR_NAME), packName);
            File keyFile = findRoleFile(packDir, "key");
            File backFile = findRoleFile(packDir, "back");
            File funcFile = findRoleFile(packDir, "function");
            if (keyFile == null) {
                keyFile = findAnyAudioFile(packDir);
            }
            if (keyFile != null) {
                LOADED_IDS[ROLE_KEY] = pool.load(keyFile.getAbsolutePath(), 1);
            }
            if (backFile != null) {
                LOADED_IDS[ROLE_BACK] = pool.load(backFile.getAbsolutePath(), 1);
            }
            if (funcFile != null) {
                LOADED_IDS[ROLE_FUNCTION] = pool.load(funcFile.getAbsolutePath(), 1);
            }
            soundPool = pool;
            loadedPackName = packName;
        }
    }

    private static File findRoleFile(File dir, String rolePrefix) {
        if (!dir.isDirectory()) return null;
        File[] files = dir.listFiles();
        if (files == null) return null;
        for (File f : files) {
            if (!f.isFile() || !isSupportedAudioName(f.getName())) continue;
            String lower = f.getName().toLowerCase(Locale.ROOT);
            if (lower.startsWith(rolePrefix + ".")) {
                return f;
            }
        }
        return null;
    }

    private static File findAnyAudioFile(File dir) {
        if (!dir.isDirectory()) return null;
        File[] files = dir.listFiles();
        if (files == null) return null;
        for (File f : files) {
            if (f.isFile() && isSupportedAudioName(f.getName())) {
                return f;
            }
        }
        return null;
    }

    static String normalizeRoleFilename(String fileName) {
        String lower = fileName.toLowerCase(Locale.ROOT);
        int dot = lower.lastIndexOf('.');
        String ext = dot >= 0 ? lower.substring(dot) : ".ogg";
        String stem = dot >= 0 ? lower.substring(0, dot) : lower;
        if (stem.contains("back") || stem.contains("del")) {
            return "back" + ext;
        }
        if (stem.contains("func") || stem.contains("space") || stem.contains("enter") || stem.contains("ret")) {
            return "function" + ext;
        }
        return "key" + ext;
    }

    static String sanitizePackName(String raw) {
        if (raw == null) return "Custom";
        String cleaned = raw.trim();
        int dot = cleaned.lastIndexOf('.');
        if (dot > 0 && cleaned.toLowerCase(Locale.ROOT).endsWith(".zip")) {
            cleaned = cleaned.substring(0, dot);
        }
        cleaned = cleaned.replaceAll("[^a-zA-Z0-9а-яА-ЯёЁ _-]", "").trim();
        return cleaned.isEmpty() ? "Custom" : cleaned;
    }
}
