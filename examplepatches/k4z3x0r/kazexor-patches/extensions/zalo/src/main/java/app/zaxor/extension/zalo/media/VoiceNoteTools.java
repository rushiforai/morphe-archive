/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.media;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.app.Activity;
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
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Voice note playback speed multiplier (0.75x–2.0x) and 1-tap voice note saver
 * to Music/ZaloVoiceNotes via MediaStore (zero storage permission needed on Android 10+).
 */
public final class VoiceNoteTools {
    private static final String TAG = "VoiceNoteTools";
    public static final int MENU_ITEM_ID = 0x5A58564E; // "ZXVN"
    public static final int TYPE_VOICE_MESSAGE = 6;
    public static final float[] SPEED_STEPS = { 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f };
    private static final long MAX_VOICE_BYTES = 50L * 1024L * 1024L;


    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-voice-save");
        t.setDaemon(true);
        return t;
    });

    private VoiceNoteTools() { }

    static java.util.concurrent.Executor voiceWorker() { return IO_EXECUTOR; }

    public static float normalizeSpeed(float raw) {
        if (!Float.isFinite(raw) || raw < 0.75f) return 1.0f;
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
        int pct = Math.round(norm * 100f);
        ZaxorPrefs.of(context).edit().putInt(ZaxorPrefs.VOICE_PLAYBACK_SPEED_PCT, pct).apply();
    }

    public static boolean isVoiceSpeedMemoryEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.WAVE_V_VOICE_SPEED_MEMORY, false);
    }

    /** The saved setting is authoritative, including an explicit reset to normal speed. */
    public static float resolveRememberedVoiceSpeed(Context context, float requestedSpeed) {
        float norm = normalizeSpeed(requestedSpeed);
        if (!isVoiceSpeedMemoryEnabled(context)) return norm;
        float persisted = playbackSpeed(context);
        if (norm != 1.0f && norm != persisted) setPlaybackSpeed(context, norm);
        return resolveRememberedVoiceSpeedPure(true, norm, persisted);
    }

    public static float resolveRememberedVoiceSpeedPure(
            boolean featureEnabled,
            float requestedSpeed,
            float storedSpeed
    ) {
        float normReq = normalizeSpeed(requestedSpeed);
        if (!featureEnabled) return normReq;
        if (normReq != 1.0f) return normReq;
        return normalizeSpeed(storedSpeed);
    }

    public static String formatSpeed(float speed) {
        return Float.toString(normalizeSpeed(speed)) + "x";
    }

    /** The player register is still live directly after MediaPlayer.start(). */
    public static void onActiveVoicePlayerStart(MediaPlayer player) {
        try {
            if (player == null) return;
            Context context = ZaloEnv.appContext(Patch.VOICE_NOTE_TOOLS);
            if (context == null || ZaxorPrefs.isMasterPaused(context)) return;
            float speed = resolveRememberedVoiceSpeed(context, playbackSpeed(context));
            if (speed == 1.0f && !ZaxorPrefs.of(context).contains(ZaxorPrefs.VOICE_PLAYBACK_SPEED_PCT)) return;
            PlaybackParams params = player.getPlaybackParams();
            if (params == null) params = new PlaybackParams();
            float currentSpeed = params.getSpeed();
            if (Math.abs(currentSpeed - speed) < 0.01f) return;
            if (params.getPitch() <= 0f) params.setPitch(1.0f);
            params.setSpeed(speed);
            player.setPlaybackParams(params);
            if (speed != 1.0f) Hits.voiceNoteTools();
            ZaxorLog.d(Patch.VOICE_NOTE_TOOLS, TAG, "applied voice playback speed=" + formatSpeed(speed));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.VOICE_NOTE_TOOLS, TAG, "apply playback speed failed", failure);
        }
    }

    public static boolean isVoiceMessage(Object message) {
        if (message == null) return false;
        int type = MessageMenuRegistry.extractMessageType(message);
        if (type == TYPE_VOICE_MESSAGE) return true;
        if (MessageMenuRegistry.isScopedDispatcherApplied()) return false;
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

    static File resolveSafeVoiceFile(Context context, String rawPath) {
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

    private static boolean voiceActionAllowed(Context context, Activity activity, String account, String chat) {
        return context != null && activity != null && activity == ZaloEnv.resumedActivity(context)
            && activity.getWindow() != null
            && (activity.getWindow().getAttributes().flags & android.view.WindowManager.LayoutParams.FLAG_SECURE) == 0
            && account != null && !account.trim().isEmpty() && !"0".equals(account)
            && account.equals(ZaloEnv.currentAccount(Patch.VOICE_NOTE_TOOLS))
            && chat != null && !chat.trim().isEmpty() && !"0".equals(chat)
            && !ZaxorPrefs.isMasterPaused(context) && !BiometricLock.isChatLocked(context, chat);
    }

    public static void registerMessageMenu() {
        MessageMenuRegistry.register(new MessageMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, Object message, Object chatSession) {
                if (!isVoiceMessage(message)) return;
                if (MessageMenuRegistry.isScopedDispatcherApplied() && !voiceActionAllowed(context,
                        ZaloEnv.resumedActivity(context), ZaloEnv.currentAccount(Patch.VOICE_NOTE_TOOLS),
                        MessageMenuRegistry.extractSessionConvId(chatSession))) return;
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.VOICE_NOTE_TOOLS, context);
                    int icon = MessageMenuRegistry.resolveDrawableId(context,
                        "zds_ic_download_line_24", "zds_ic_save_line_24", "zds_ic_microphone_line_24");
                    items.add(MessageMenuRegistry.createItem(menuView, MENU_ITEM_ID,
                        vi ? "Lưu tin nhắn thoại" : "Save voice note", icon));
                    if (VoiceCopyEditor.available(context, message, chatSession)) {
                        items.add(MessageMenuRegistry.createItem(menuView, VoiceCopyEditor.ID,
                            vi ? "Chỉnh bản sao tin thoại" : "Edit voice copy", icon));
                    }
                    VoiceTranscriptTool.appendMenuItem(items, menuView, context, message);
                } catch (Exception failure) {
                    ZaxorLog.swallowedOnce(Patch.VOICE_NOTE_TOOLS, TAG, "append voice save item failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, Object message, Object chatSession) {
                if (itemId != VoiceCopyEditor.ID && itemId != VoiceTranscriptTool.MENU_ITEM_TRANSCRIPT_ID
                        && itemId != MENU_ITEM_ID) return false;
                boolean scoped = MessageMenuRegistry.isScopedDispatcherApplied();
                String account = scoped ? ZaloEnv.currentAccount(Patch.VOICE_NOTE_TOOLS) : null;
                String chat = scoped ? MessageMenuRegistry.extractSessionConvId(chatSession) : null;
                Activity activity = scoped ? ZaloEnv.resumedActivity(context) : null;
                if (scoped && (!isVoiceMessage(message) || !voiceActionAllowed(context, activity, account, chat))) {
                    return true;
                }
                if (itemId == VoiceCopyEditor.ID) {
                    if (VoiceCopyEditor.available(context, message, chatSession)) {
                        VoiceCopyEditor.open(context, message, chatSession, IO_EXECUTOR);
                    }
                    return true;
                }
                if (VoiceTranscriptTool.handleMenuClick(itemId, context, message, scoped
                        ? () -> voiceActionAllowed(context, activity, account, chat) : () -> true)) return true;
                if (itemId != MENU_ITEM_ID) return false;
                if (context != null) {
                    String path = MessageMenuRegistry.extractLocalMediaPath(message);
                    saveVoiceFileAsync(context.getApplicationContext(), path, scoped
                        ? () -> voiceActionAllowed(context, activity, account, chat) : () -> true);
                }
                return true;
            }
        });
    }

    private static void saveVoiceFileAsync(Context appContext, String sourcePath,
            java.util.function.BooleanSupplier stillAllowed) {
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
            if (!stillAllowed.getAsBoolean()) return;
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

    static boolean copyToPublicMusic(Context context, File src, String fileName, String mime) {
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
                try {
                    try (OutputStream out = cr.openOutputStream(uri)) {
                        if (out == null || !writeCopy(src, out)) return false;
                    }
                    ContentValues done = new ContentValues();
                    done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                    ok = cr.update(uri, done, null, null) == 1;
                    return ok;
                } finally {
                    if (!ok) cr.delete(uri, null, null);
                }
            }
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC), "ZaloVoiceNotes");
            if (!dir.isDirectory() && !dir.mkdirs()) return false;
            File out = new File(dir, fileName);
            if (!out.createNewFile()) return false;
            boolean saved = false;
            try {
                try (OutputStream os = new FileOutputStream(out)) {
                    if (!writeCopy(src, os)) return false;
                }
                saved = out.isFile() && out.length() > 0L;
                return saved;
            } finally {
                if (!saved) out.delete();
            }
        } catch (Exception failure) {
            ZaxorLog.e(Patch.VOICE_NOTE_TOOLS, TAG, "saving voice note failed", failure);
            return false;
        }
    }

    static boolean writeCopy(File src, OutputStream out) throws java.io.IOException {
        long expected = src.length();
        if (expected <= 0 || expected > MAX_VOICE_BYTES) return false;
        try (InputStream in = new FileInputStream(src)) {
            byte[] buffer = new byte[16384];
            long total = 0;
            int n;
            while ((n = in.read(buffer)) != -1) {
                total += n;
                if (total > expected) return false;
                out.write(buffer, 0, n);
            }
            return total == expected;
        }
    }
}
