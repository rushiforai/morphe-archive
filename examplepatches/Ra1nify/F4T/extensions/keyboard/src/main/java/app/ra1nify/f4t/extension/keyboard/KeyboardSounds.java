package app.ra1nify.f4t.extension.keyboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.concurrent.atomic.AtomicBoolean;

/** Mechanical key sound engine (SoundPool, 3-track classification). */
final class KeyboardSounds {

    private static final String TAG = "F4TKeyboardSounds";
    private static final String ASSETS_DIR = "keyboard_sounds";
    private static final String CACHE_DIR = "f4t_keyboard_sounds";

    static final String KEY_SOUND_ENABLED = "keyboard_sound_enabled";
    static final String KEY_SOUND_STYLE = "keyboard_sound_style";
    static final String KEY_SOUND_VOLUME = "keyboard_sound_volume";
    static final String DEFAULT_STYLE = "RETRO";

    // Style table: key, display title, standard / delete / function files.
    static final String[][] STYLES = {
            {"RETRO", "Retro Typewriter", "retro_keyboard.ogg", "retro_keyboard_back.ogg", "retro_keyboard_function.ogg"},
            {"CALM", "Calm Silent Switch", "calm_keyboard.ogg", "calm_keyboard_back.ogg", "calm_keyboard_function.ogg"},
            {"FUN", "Fun Pop", "fun_keyboard.ogg", "fun_keyboard_back.ogg", "fun_keyboard_function.ogg"},
            {"SPACE", "Sci-Fi Space", "space_keyboard.ogg", "space_keyboard_back.ogg", "space_keyboard.ogg"},
            {"PINK", "Pink Clicky", "pink_keyboard.ogg", "pink_keyboard_back.ogg", "pink_keyboard.ogg"},
            {"WATER_DROP", "Water Drop", "water_drop_sound.mp3", "water_drop_sound.mp3", "water_drop_sound.mp3"},
    };

    /** Upstream English summaries shown under the style dropdown. */
    static String styleSummary(android.content.Context context, String styleKey) {
        if (context != null && styleKey != null) {
            String resolved = KbStrings.get(context,
                    "f4t_kb_sound_" + styleKey.toLowerCase(java.util.Locale.ROOT) + "_summary", null);
            if (resolved != null) return resolved;
        }
        if (styleKey == null) return "Typewriter clicks.";
        switch (styleKey.toUpperCase(java.util.Locale.ROOT)) {
            case "CALM":
                return "Soft muted clicks.";
            case "FUN":
                return "Bubble pop sounds.";
            case "SPACE":
                return "Electronic pulse tones.";
            case "PINK":
                return "High-pitched clicks.";
            case "WATER_DROP":
                return "Water droplet sounds.";
            default:
                return "Typewriter clicks.";
        }
    }

    private static final int TRACK_STANDARD = 0;
    private static final int TRACK_DELETE = 1;
    private static final int TRACK_FUNCTION = 2;

    private static SoundPool soundPool;
    private static final int[] soundIds = {-1, -1, -1};
    private static volatile String currentLoadedStyle;
    private static final AtomicBoolean preloading = new AtomicBoolean(false);
    private static volatile boolean errorLogged;

    private static volatile int lastRingerMode = AudioManager.RINGER_MODE_NORMAL;
    private static volatile long lastRingerCheckTime;

    private KeyboardSounds() {
    }

    // ---- preferences (keys mirror the realOS keyboard module) ----

    static boolean isEnabled() {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs == null) return false;
        try {
            return prefs.getBoolean(KEY_SOUND_ENABLED, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static String styleKey() {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs == null) return DEFAULT_STYLE;
        try {
            String value = prefs.getString(KEY_SOUND_STYLE, DEFAULT_STYLE);
            return value != null ? value : DEFAULT_STYLE;
        } catch (Throwable ignored) {
            return DEFAULT_STYLE;
        }
    }

    static float volume() {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs == null) return 1f;
        try {
            float value = prefs.getFloat(KEY_SOUND_VOLUME, 1f);
            if (value < 0f) return 0f;
            return Math.min(value, 1f);
        } catch (Throwable ignored) {
            return 1f;
        }
    }

    static void setEnabled(boolean enabled) {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs != null) prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply();
        if (!enabled) release();
    }

    static void setStyle(String styleKey) {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs != null) prefs.edit().putString(KEY_SOUND_STYLE, styleKey).apply();
    }

    static void setVolume(float value) {
        SharedPreferences prefs = KeyboardEntry.prefs();
        if (prefs != null) prefs.edit().putFloat(KEY_SOUND_VOLUME, value).apply();
    }

    private static String[] styleFiles(String styleKey) {
        for (String[] style : STYLES) {
            if (style[0].equalsIgnoreCase(styleKey)) return style;
        }
        return STYLES[0];
    }

    // ---- touch entry (injected into the keyboard body view's onTouchEvent) ----

    /** Entry point called from the patched keyboard body onTouchEvent. */
    public static void onKeyboardTouch(View view, MotionEvent event, android.graphics.RectF exactRect) {
        try {
            if (view == null || event == null) return;
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_MOVE) return;

            if (!isEnabled()) {
                if (soundPool != null) release();
                return;
            }
            if (action != MotionEvent.ACTION_DOWN && action != MotionEvent.ACTION_POINTER_DOWN) return;
            if (view.getWidth() <= 0 || view.getHeight() <= 0) return;

            int index = event.getActionIndex();
            float x = event.getX(index);
            float y = event.getY(index);
            // Character area only: the host body view is the persistent letter container.
            if (y < 0f || y > view.getHeight()) return;

            Context context = view.getContext();
            if (context == null) return;
            if (isSilentMode(context)) return;

            String[] style = styleFiles(styleKey());
            ensureLoaded(context.getApplicationContext(), style[0]);

            float vol = volume();
            if (vol <= 0.001f) return;
            play(resolveKeyType(view, x, y, exactRect), vol);
        } catch (Throwable ignored) {
        }
    }

    /** Instant audition used by the settings page style rows. */
    static void playPreview(Context context, String styleKey, float vol) {
        try {
            float safe = Math.max(0f, Math.min(vol, 1f));
            if (safe <= 0.001f || context == null) return;
            String[] style = styleFiles(styleKey);
            ensureLoaded(context.getApplicationContext(), style[0]);
            play(TRACK_STANDARD, safe);
        } catch (Throwable ignored) {
        }
    }

    private static int resolveKeyType(View view, float x, float y, android.graphics.RectF rect) {
        float width = view.getWidth();
        float height = view.getHeight();
        if (width <= 0 || height <= 0) return TRACK_STANDARD;

        // Exact key rect first (realOS tier-1 criteria); geometry fallback below.
        if (rect != null) {
            if (rect.width() > width * 0.26f && rect.bottom >= height * 0.72f) {
                return TRACK_FUNCTION;
            }
            if (rect.right >= width * 0.85f && rect.top >= height * 0.35f
                    && rect.bottom <= height * 0.82f) {
                return TRACK_DELETE;
            }
            if (rect.right >= width * 0.80f && rect.bottom >= height * 0.80f) {
                return TRACK_FUNCTION;
            }
            if (rect.left <= width * 0.20f && rect.top >= height * 0.45f) {
                return TRACK_FUNCTION;
            }
            return TRACK_STANDARD;
        }

        if (x >= width * 0.85f && y >= height * 0.35f && y <= height * 0.80f) return TRACK_DELETE;
        if (y >= height * 0.76f) return TRACK_FUNCTION;
        return TRACK_STANDARD;
    }

    private static boolean isSilentMode(Context context) {
        long now = SystemClock.uptimeMillis();
        if (now - lastRingerCheckTime > 1500L) {
            lastRingerCheckTime = now;
            try {
                AudioManager manager =
                        (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
                if (manager != null) lastRingerMode = manager.getRingerMode();
            } catch (Throwable ignored) {
            }
        }
        return lastRingerMode == AudioManager.RINGER_MODE_SILENT;
    }

    // ---- loading ----

    private static void ensureLoaded(final Context context, final String styleKey) {
        if (styleKey.equals(currentLoadedStyle) && soundIds[TRACK_STANDARD] > 0) return;
        if (!preloading.compareAndSet(false, true)) return;
        Thread thread = new Thread(() -> {
            try {
                loadStyle(context, styleKey);
            } catch (Throwable t) {
                if (!errorLogged) {
                    errorLogged = true;
                    Log.w(TAG, "Failed to preload sound style " + styleKey, t);
                }
            } finally {
                preloading.set(false);
            }
        });
        thread.setName("f4t-keyboard-sounds");
        thread.start();
    }

    private static synchronized void loadStyle(Context context, String styleKey) {
        SoundPool pool = getOrCreatePool();
        for (int i = 0; i < soundIds.length; i++) {
            if (soundIds[i] > 0) {
                try {
                    pool.unload(soundIds[i]);
                } catch (Throwable ignored) {
                }
            }
            soundIds[i] = -1;
        }

        String[] files = styleFiles(styleKey);
        soundIds[TRACK_STANDARD] = loadTrack(pool, context, files[2]);
        soundIds[TRACK_DELETE] = loadTrack(pool, context, files[3]);
        soundIds[TRACK_FUNCTION] = loadTrack(pool, context, files[4]);
        currentLoadedStyle = styleKey;
    }

    private static int loadTrack(SoundPool pool, Context context, String fileName) {
        File extracted = extractAsset(context, fileName);
        if (extracted == null || !extracted.exists()) return -1;
        try {
            return pool.load(extracted.getAbsolutePath(), 1);
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static File extractAsset(Context context, String fileName) {
        File dir = new File(context.getCacheDir(), CACHE_DIR);
        if (!dir.exists()) dir.mkdirs();
        File target = new File(dir, fileName);
        if (target.exists() && target.length() > 0) return target;
        File temporary = new File(dir, fileName + ".tmp");
        InputStream input = null;
        FileOutputStream output = null;
        try {
            input = context.getAssets().open(ASSETS_DIR + "/" + fileName);
            output = new FileOutputStream(temporary);
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            output.flush();
        } catch (Throwable t) {
            if (!errorLogged) {
                errorLogged = true;
                Log.w(TAG, "Failed to extract sound asset " + fileName, t);
            }
            temporary.delete();
            return null;
        } finally {
            try {
                if (input != null) input.close();
            } catch (Throwable ignored) {
            }
            try {
                if (output != null) output.close();
            } catch (Throwable ignored) {
            }
        }
        if (!temporary.renameTo(target)) {
            temporary.delete();
            return null;
        }
        return target;
    }

    private static SoundPool getOrCreatePool() {
        if (soundPool != null) return soundPool;
        soundPool = new SoundPool.Builder()
                .setMaxStreams(8)
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build())
                .build();
        return soundPool;
    }

    private static void play(int track, float vol) {
        SoundPool pool = soundPool;
        if (pool == null) return;
        int id = soundIds[track];
        if (id <= 0) id = soundIds[TRACK_STANDARD];
        if (id <= 0) return;
        try {
            pool.play(id, vol, vol, 1, 0, 1.0f);
        } catch (Throwable ignored) {
        }
    }

    private static synchronized void release() {
        if (soundPool == null && soundIds[TRACK_STANDARD] <= 0 && currentLoadedStyle == null) return;
        soundIds[TRACK_STANDARD] = -1;
        soundIds[TRACK_DELETE] = -1;
        soundIds[TRACK_FUNCTION] = -1;
        if (soundPool != null) {
            try {
                soundPool.release();
            } catch (Throwable ignored) {
            }
            soundPool = null;
        }
        currentLoadedStyle = null;
    }
}
