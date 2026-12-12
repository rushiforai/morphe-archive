/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.media;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.media.MediaPlayer;
import android.media.PlaybackParams;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.chat.MessageMenuRegistry;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;
import java.lang.ref.WeakReference;

/**
 * Voice note playback speed multiplier (1.0x / 1.25x / 1.5x / 2.0x) and 1-tap voice note saver
 * to Music/ZaloVoiceNotes via MediaStore (zero storage permission needed on Android 10+).
 */
public final class VoiceNoteTools {
    private static final String TAG = "VoiceNoteTools";
    public static final int MENU_ITEM_ID = 0x5A58564E; // "ZXVN"
    public static final int TYPE_VOICE_MESSAGE = 6;
    public static final float[] SPEED_STEPS = { 1.0f, 1.25f, 1.5f, 2.0f };
    private static final long MAX_VOICE_BYTES = 50L * 1024L * 1024L;

    private static volatile String lastPlayedVoicePath;
    private static volatile float lastNonDefaultVoiceSpeed = 1.0f;
    private static final ThreadLocal<WeakReference<Object>> ACTIVE_SOUND_MANAGER = new ThreadLocal<>();

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-voice-save");
        t.setDaemon(true);
        return t;
    });

    private VoiceNoteTools() { }

    /** Baked by {@code VoiceNoteToolsPatch}: path String field name on {@code Lepo}. */
    public static String bakedPlayerPathField() {
        return "b";
    }

    public static float normalizeSpeed(float raw) {
        float best = 1.0f;
        float bestDiff = Float.MAX_VALUE;
        for (float step : SPEED_STEPS) {
            float diff = Math.abs(step - raw);
            if (diff < bestDiff) {
                bestDiff = diff;
                best = step;
            }
        }
        return best;
    }

    public static float playbackSpeed(Context context) {
        if (context == null) return 1.0f;
        int pct = ZaxorPrefs.integer(context, ZaxorPrefs.VOICE_PLAYBACK_SPEED_PCT, 100);
        return normalizeSpeed(pct / 100f);
    }

    public static void setPlaybackSpeed(Context context, float speed) {
        if (context == null) return;
        float norm = normalizeSpeed(speed);
        if (norm > 1.05f) {
            lastNonDefaultVoiceSpeed = norm;
        }
        int pct = Math.round(norm * 100f);
        ZaxorPrefs.of(context).edit().putInt(ZaxorPrefs.VOICE_PLAYBACK_SPEED_PCT, pct).apply();
    }

    public static boolean isVoiceSpeedMemoryEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.WAVE_V_VOICE_SPEED_MEMORY, true);
    }

    /**
     * Remembers the last non-default voice speed (1.25x / 1.5x / 2.0x) across sessions and supplies
     * it whenever the player resets back to 1.0x.
     */
    public static float resolveRememberedVoiceSpeed(Context context, float requestedSpeed) {
        float norm = normalizeSpeed(requestedSpeed);
        if (!isVoiceSpeedMemoryEnabled(context)) {
            return norm;
        }
        if (norm > 1.05f) {
            lastNonDefaultVoiceSpeed = norm;
            setPlaybackSpeed(context, norm);
            return norm;
        }
        float persisted = playbackSpeed(context);
        if (persisted > 1.05f) {
            lastNonDefaultVoiceSpeed = persisted;
            return persisted;
        }
        return lastNonDefaultVoiceSpeed > 1.05f ? lastNonDefaultVoiceSpeed : 1.0f;
    }

    public static float resolveRememberedVoiceSpeedPure(
            boolean featureEnabled,
            float requestedSpeed,
            float storedSpeed
    ) {
        float normReq = normalizeSpeed(requestedSpeed);
        if (!featureEnabled) return normReq;
        if (normReq > 1.05f) return normReq;
        float normStored = normalizeSpeed(storedSpeed);
        return normStored > 1.05f ? normStored : 1.0f;
    }

    public static String formatSpeed(float speed) {
        float norm = normalizeSpeed(speed);
        if (Math.abs(norm - 1.0f) < 0.01f) return "1.0x";
        if (Math.abs(norm - 1.25f) < 0.01f) return "1.25x";
        if (Math.abs(norm - 1.5f) < 0.01f) return "1.5x";
        return "2.0x";
    }

    /** Captures the active SoundManager at {@code start()} entry so high-register frames never pass {@code p0}. */
    public static void beginVoiceStart(Object soundManager) {
        if (soundManager == null) {
            ACTIVE_SOUND_MANAGER.remove();
        } else {
            ACTIVE_SOUND_MANAGER.set(new WeakReference<>(soundManager));
        }
    }

    /** High-register-safe hook invoked right after {@code MediaPlayer.start()}. */
    public static void onActiveVoicePlayerStart(MediaPlayer player) {
        WeakReference<Object> ref = ACTIVE_SOUND_MANAGER.get();
        ACTIVE_SOUND_MANAGER.remove();
        onVoicePlayerStart(player, ref == null ? null : ref.get());
    }

    /** Hooked right after {@code MediaPlayer.start()} in {@code SoundManager.start()}. */
    public static void onVoicePlayerStart(MediaPlayer player, Object soundManager) {
        try {
            if (soundManager != null) {
                try {
                    Field f = ZaloReflectCache.findField(soundManager.getClass(), bakedPlayerPathField());
                    Object val = f != null ? f.get(soundManager) : null;
                    if (val instanceof String && !((String) val).isEmpty()) {
                        lastPlayedVoicePath = (String) val;
                    }
                } catch (Throwable ignored) { }
            }
            if (player == null) return;
            Context context = ZaloEnv.appContext(Patch.VOICE_NOTE_TOOLS);
            float speed = resolveRememberedVoiceSpeed(context, playbackSpeed(context));
            PlaybackParams params = player.getPlaybackParams();
            if (params == null) params = new PlaybackParams();
            float currentSpeed = params.getSpeed();
            if (Math.abs(currentSpeed - speed) < 0.01f) return;
            if (params.getPitch() <= 0f) params.setPitch(1.0f);
            params.setSpeed(speed);
            player.setPlaybackParams(params);
            if (speed > 1.01f) Hits.voiceNoteTools();
            ZaxorLog.d(Patch.VOICE_NOTE_TOOLS, TAG, "applied voice playback speed=" + formatSpeed(speed));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.VOICE_NOTE_TOOLS, TAG, "apply playback speed failed", failure);
        }
    }

    public static String lastPlayedPath() {
        return lastPlayedVoicePath;
    }

    public static boolean isVoiceMessage(Object message) {
        if (message == null) return false;
        int type = MessageMenuRegistry.extractMessageType(message);
        if (type == TYPE_VOICE_MESSAGE) return true;
        String path = MessageMenuRegistry.extractLocalMediaPath(message);
        return isAudioFilePath(path);
    }

    public static boolean isAudioFilePath(String path) {
        if (path == null || path.isEmpty() || !StickerSaver.isSafeCanonicalLocalPath(path)) return false;
        String lower = path.replace('\\', '/').toLowerCase(Locale.ROOT);
        return lower.endsWith(".m4a") || lower.endsWith(".aac") || lower.endsWith(".amr")
            || lower.endsWith(".mp3") || lower.endsWith(".ogg") || lower.endsWith(".opus")
            || lower.endsWith(".wav") || lower.contains("/voice/");
    }

    private static File resolveSafeVoiceFile(Context context, String rawPath) {
        if (rawPath == null || rawPath.isEmpty()) return null;
        try {
            File canonical = new File(rawPath).getCanonicalFile();
            if (!canonical.isFile() || canonical.length() <= 0L || canonical.length() > MAX_VOICE_BYTES) return null;
            String canonPath = canonical.getPath();
            if (!isAudioFilePath(canonPath)) return null;
            if (context != null) {
                String norm = canonPath.replace('\\', '/');
                boolean inRoot = norm.startsWith("/storage/") || norm.startsWith("/sdcard/");
                if (!inRoot) {
                    File[] roots = new File[] {
                        context.getCacheDir(),
                        context.getExternalCacheDir(),
                        context.getExternalFilesDir(null),
                        context.getFilesDir(),
                    };
                    for (File root : roots) {
                        if (root == null) continue;
                        try {
                            if (canonPath.startsWith(root.getCanonicalPath() + File.separator)) {
                                inRoot = true;
                                break;
                            }
                        } catch (Exception ignored) { }
                    }
                }
                if (!inRoot) return null;
            }
            return canonical;
        } catch (Exception ignored) {
            return null;
        }
    }

    public static String detectExtension(String path) {
        if (path == null) return "m4a";
        String lower = path.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".aac")) return "aac";
        if (lower.endsWith(".amr")) return "amr";
        if (lower.endsWith(".mp3")) return "mp3";
        if (lower.endsWith(".ogg")) return "ogg";
        if (lower.endsWith(".opus")) return "opus";
        if (lower.endsWith(".wav")) return "wav";
        return "m4a";
    }

    public static String mimeTypeForExtension(String ext) {
        if ("mp3".equals(ext)) return "audio/mpeg";
        if ("aac".equals(ext)) return "audio/aac";
        if ("amr".equals(ext)) return "audio/amr";
        if ("ogg".equals(ext) || "opus".equals(ext)) return "audio/ogg";
        if ("wav".equals(ext)) return "audio/wav";
        return "audio/mp4";
    }

    public static void registerMessageMenu() {
        MessageMenuRegistry.register(new MessageMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, Object message, Object chatSession) {
                if (!isVoiceMessage(message)) return;
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.VOICE_NOTE_TOOLS, context);
                    int icon = MessageMenuRegistry.resolveDrawableId(context,
                        "zds_ic_download_line_24", "zds_ic_save_line_24", "zds_ic_microphone_line_24");
                    items.add(MessageMenuRegistry.createItem(menuView, MENU_ITEM_ID,
                        vi ? "Lưu tin nhắn thoại" : "Save voice note", icon));
                    VoiceTranscriptTool.appendMenuItem(items, menuView, context, message);
                } catch (Exception failure) {
                    ZaxorLog.swallowedOnce(Patch.VOICE_NOTE_TOOLS, TAG, "append voice save item failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, Object message, Object chatSession) {
                if (VoiceTranscriptTool.handleMenuClick(itemId, context, message)) return true;
                if (itemId != MENU_ITEM_ID) return false;
                if (context != null) {
                    String path = MessageMenuRegistry.extractLocalMediaPath(message);
                    if ((path == null || !new File(path).isFile()) && lastPlayedVoicePath != null) {
                        // Only match lastPlayedVoicePath if its filename/path correlates to this message key
                        // so we never silently export an unrelated previously played voice note.
                        String msgKey = MessageMenuRegistry.extractMessageKey(message);
                        if (msgKey != null && msgKey.length() >= 4 && lastPlayedVoicePath.contains(msgKey)) {
                            File last = new File(lastPlayedVoicePath);
                            if (last.isFile()) path = last.getAbsolutePath();
                        }
                    }
                    saveVoiceFileAsync(context.getApplicationContext(), path);
                }
                return true;
            }
        });
    }

    public static void saveVoiceFileAsync(Context appContext, String sourcePath) {
        boolean vi = ZaloEnv.isVietnamese(Patch.VOICE_NOTE_TOOLS, appContext);
        Handler main = new Handler(Looper.getMainLooper());
        if (sourcePath == null || sourcePath.isEmpty()) {
            main.post(() -> Toast.makeText(appContext,
                vi ? "Hãy bấm nghe tin nhắn thoại trước để tải file về máy"
                    : "Play the voice note once first so it downloads locally",
                Toast.LENGTH_LONG).show());
            return;
        }
        File src = resolveSafeVoiceFile(appContext, sourcePath);
        if (src == null) {
            main.post(() -> Toast.makeText(appContext,
                vi ? "File thoại chưa được tải xuống hoặc không hợp lệ — hãy bấm nghe trước rồi lưu lại"
                    : "Voice file not downloaded or invalid — play it once then save",
                Toast.LENGTH_LONG).show());
            return;
        }
        IO_EXECUTOR.execute(() -> {
            String ext = detectExtension(src.getName());
            String mime = mimeTypeForExtension(ext);
            String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(new Date());
            String fileName = "ZaloVoice_" + stamp + "." + ext;
            boolean saved = copyToPublicMusic(appContext, src, fileName, mime);
            if (saved) Hits.voiceNoteTools();
            main.post(() -> Toast.makeText(appContext,
                saved
                    ? (vi ? "Đã lưu vào Music/ZaloVoiceNotes/" + fileName : "Saved to Music/ZaloVoiceNotes/" + fileName)
                    : (vi ? "Không thể lưu tin nhắn thoại" : "Could not save voice note"),
                Toast.LENGTH_LONG).show());
        });
    }

    private static boolean copyToPublicMusic(Context context, File src, String fileName, String mime) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver cr = context.getContentResolver();
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MUSIC + "/ZaloVoiceNotes");
                values.put(MediaStore.MediaColumns.IS_PENDING, 1);
                Uri uri = cr.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values);
                if (uri == null) return false;
                boolean ok = false;
                try (InputStream in = new FileInputStream(src);
                     OutputStream out = cr.openOutputStream(uri)) {
                    if (out != null) {
                        byte[] buf = new byte[16384];
                        long total = 0L;
                        boolean exceeded = false;
                        int n;
                        while ((n = in.read(buf)) >= 0) {
                            if (n > 0) {
                                total += n;
                                if (total > MAX_VOICE_BYTES) {
                                    exceeded = true;
                                    break;
                                }
                                out.write(buf, 0, n);
                            }
                        }
                        ok = !exceeded && total > 0L;
                    }
                } finally {
                    if (ok) {
                        ContentValues done = new ContentValues();
                        done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                        cr.update(uri, done, null, null);
                    } else {
                        cr.delete(uri, null, null);
                    }
                }
                return ok;
            }
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC), "ZaloVoiceNotes");
            if (!dir.isDirectory() && !dir.mkdirs()) return false;
            File out = new File(dir, fileName);
            boolean exceeded = false;
            long total = 0L;
            try (InputStream in = new FileInputStream(src);
                 OutputStream os = new FileOutputStream(out)) {
                byte[] buf = new byte[16384];
                int n;
                while ((n = in.read(buf)) >= 0) {
                    if (n > 0) {
                        total += n;
                        if (total > MAX_VOICE_BYTES) {
                            exceeded = true;
                            break;
                        }
                        os.write(buf, 0, n);
                    }
                }
            }
            if (exceeded || total <= 0L) {
                //noinspection ResultOfMethodCallIgnored
                out.delete();
                return false;
            }
            return out.isFile() && out.length() > 0L;
        } catch (Exception failure) {
            ZaxorLog.e(Patch.VOICE_NOTE_TOOLS, TAG, "saving voice note failed", failure);
            return false;
        }
    }
}
