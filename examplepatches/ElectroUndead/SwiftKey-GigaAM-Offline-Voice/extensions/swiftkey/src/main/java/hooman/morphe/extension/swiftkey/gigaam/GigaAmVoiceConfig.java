package hooman.morphe.extension.swiftkey.gigaam;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Environment;

import java.io.File;

public final class GigaAmVoiceConfig {
    public static final String PREFS_NAME = "gigaam_swiftkey_prefs";
    public static final String KEY_ENGINE = "voice_engine";
    public static final String ENGINE_GIGAAM = "gigaam";
    public static final String ENGINE_GGUF = "gguf";
    public static final String ENGINE_UKRAINIAN = "ukrainian";
    public static final String ENGINE_SYSTEM = "system";
    public static final String KEY_DICTATION_MODE = "dictation_mode";
    public static final String MODE_STREAMING = "streaming";
    public static final String MODE_ON_STOP = "on_stop";
    public static final String KEY_SILENCE_TIMEOUT_MS = "silence_timeout_ms";
    public static final String KEY_HOLD_TO_TALK = "hold_to_talk";
    public static final String KEY_AUTO_UK_BY_LAYOUT = "auto_uk_by_layout";

    private static volatile Context appContext;

    private GigaAmVoiceConfig() {}

    public static boolean hasUkrainian() { return false; }

    public static void init(Context context) {
        if (context != null && appContext == null) {
            appContext = context.getApplicationContext();
        }
    }

    public static Context getAppContext() {
        if (appContext != null) return appContext;
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Object app = at.getMethod("currentApplication").invoke(null);
            if (app instanceof Context) {
                appContext = ((Context) app).getApplicationContext();
                return appContext;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    public static String getEngine(Context context) {
        Context ctx = context != null ? context.getApplicationContext() : getAppContext();
        if (ctx == null) return ENGINE_GIGAAM;
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String engine = prefs.getString(KEY_ENGINE, ENGINE_GIGAAM);
        return !hasUkrainian() && ENGINE_UKRAINIAN.equals(engine) ? ENGINE_GIGAAM : engine;
    }

    public static boolean isSelectedModelReady(Context context) {
        String eng = getEngine(context);
        if (ENGINE_GGUF.equals(eng)) {
            return findGgufModelFile(context) != null;
        }
        if (ENGINE_UKRAINIAN.equals(eng)) {
            return findUkrainianModelDirectory(context) != null;
        }
        if (ENGINE_GIGAAM.equals(eng)) {
            return findModelDirectory(context) != null;
        }
        return false;
    }

    public static boolean isCustomEngineSelected(Context context) {
        String eng = getEngine(context);
        return ENGINE_GIGAAM.equals(eng) || ENGINE_GGUF.equals(eng) || ENGINE_UKRAINIAN.equals(eng);
    }

    public static boolean isGgufSelected(Context context) {
        return ENGINE_GGUF.equals(getEngine(context));
    }

    public static boolean isUkrainianSelected(Context context) {
        return ENGINE_UKRAINIAN.equals(getEngine(context));
    }

    public static void setEngine(Context context, String engine) {
        if (context == null) return;
        String value = ENGINE_SYSTEM.equals(engine) ? ENGINE_SYSTEM
                : (ENGINE_GGUF.equals(engine) ? ENGINE_GGUF
                : (ENGINE_UKRAINIAN.equals(engine) ? ENGINE_UKRAINIAN : ENGINE_GIGAAM));
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_ENGINE, value)
                .apply();
    }

    public static String getDictationMode(Context context) {
        Context ctx = context != null ? context.getApplicationContext() : getAppContext();
        if (ctx == null) return MODE_STREAMING;
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_DICTATION_MODE, MODE_STREAMING);
    }

    public static boolean isStreamingMode(Context context) {
        return MODE_STREAMING.equals(getDictationMode(context));
    }

    public static void setDictationMode(Context context, String mode) {
        if (context == null) return;
        String value = MODE_ON_STOP.equals(mode) ? MODE_ON_STOP : MODE_STREAMING;
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_DICTATION_MODE, value)
                .apply();
    }

    public static long getSilenceTimeoutMs(Context context) {
        Context ctx = context != null ? context.getApplicationContext() : getAppContext();
        if (ctx == null) return 0L;
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getLong(KEY_SILENCE_TIMEOUT_MS, 0L);
    }

    public static void setSilenceTimeoutMs(Context context, long timeoutMs) {
        if (context == null) return;
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putLong(KEY_SILENCE_TIMEOUT_MS, Math.max(0L, timeoutMs))
                .apply();
    }

    public static boolean isHoldToTalk(Context context) {
        Context ctx = context != null ? context.getApplicationContext() : getAppContext();
        if (ctx == null) return false;
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_HOLD_TO_TALK, false);
    }

    public static void setHoldToTalk(Context context, boolean enabled) {
        if (context == null) return;
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_HOLD_TO_TALK, enabled)
                .apply();
    }

    public static boolean isAutoUkByLayout(Context context) {
        if (!hasUkrainian()) return false;
        Context ctx = context != null ? context.getApplicationContext() : getAppContext();
        if (ctx == null) return true;
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_AUTO_UK_BY_LAYOUT, true);
    }

    public static void setAutoUkByLayout(Context context, boolean enabled) {
        if (context == null) return;
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_AUTO_UK_BY_LAYOUT, enabled)
                .apply();
    }

    public static File findModelDirectory(Context context) {
        File ext = Environment.getExternalStorageDirectory();
        File[] candidates = new File[] {
                context != null ? new File(context.getExternalFilesDir(null), "gigaam_v4") : null,
                context != null ? new File(context.getExternalFilesDir(null), "gigaam") : null,
                new File(ext, "Download/GigaAM"),
                new File(ext, "Download/GigaAM_v4"),
                new File(ext, "GigaAM"),
                new File(ext, "GigaAM/v4"),
                new File(ext, "Android/media/gboardsamsung.com.google.android.inputmethod.latin/gigaam_v4"),
                new File(ext, "Android/media/app.whisperian.client.gigaam/gigaam_v4")
        };
        for (File dir : candidates) {
            if (isValidModelDir(dir)) return dir;
        }
        return null;
    }

    public static File findGgufModelFile(Context context) {
        File ext = Environment.getExternalStorageDirectory();
        File[] dirs = new File[] {
                context != null ? new File(context.getExternalFilesDir(null), "gguf") : null,
                context != null ? context.getExternalFilesDir(null) : null,
                new File(ext, "Download/GigaAM"),
                new File(ext, "Download"),
                new File(ext, "GigaAM"),
                new File(ext, "Android/media/gboardsamsung.com.google.android.inputmethod.latin/gguf")
        };
        File fallback = null;
        for (File dir : dirs) {
            if (dir == null || !dir.isDirectory()) continue;
            File[] files = dir.listFiles();
            if (files == null) continue;
            for (File f : files) {
                if (!f.isFile()) continue;
                String n = f.getName().toLowerCase();
                if (n.endsWith(".gguf")) {
                    if (n.contains("gigaam-dev") || n.contains("gigaam")) return f;
                    if (fallback == null) fallback = f;
                }
            }
        }
        return fallback;
    }

    public static File findUkrainianModelDirectory(Context context) {
        if (!hasUkrainian()) return null;
        File ext = Environment.getExternalStorageDirectory();
        File[] candidates = new File[] {
                context != null ? new File(context.getExternalFilesDir(null), "gigaam_uk") : null,
                new File(ext, "Download/GigaAM_uk"),
                new File(ext, "GigaAM_uk"),
                context != null ? new File(ext, "Android/media/" + context.getPackageName() + "/files/gigaam_uk") : null
        };
        for (File dir : candidates) {
            if (isValidUkrainianModelDir(dir)) return dir;
        }
        return null;
    }

    public static boolean isValidUkrainianModelDir(File dir) {
        if (dir == null || !dir.isDirectory()) return false;
        return findUkrainianModelFile(dir) != null
                && new File(dir, "tokens.txt").isFile();
    }

    public static File findUkrainianModelFile(File dir) {
        if (dir == null || !dir.isDirectory()) return null;
        File exact = new File(dir, "model.int8.onnx");
        if (exact.isFile()) return exact;
        return findFile(dir, "model");
    }

    public static boolean isValidModelDir(File dir) {
        if (dir == null || !dir.isDirectory()) return false;
        return findFile(dir, "encoder") != null
                && findFile(dir, "decoder") != null
                && findFile(dir, "joiner") != null
                && new File(dir, "tokens.txt").isFile();
    }

    public static File findFile(File dir, String prefix) {
        if (dir == null || !dir.isDirectory()) return null;
        File[] files = dir.listFiles();
        if (files == null) return null;
        File fallback = null;
        for (File f : files) {
            String n = f.getName().toLowerCase();
            if (f.isFile() && n.startsWith(prefix) && n.endsWith(".onnx")) {
                if (n.contains("int8")) return f;
                fallback = f;
            }
        }
        return fallback;
    }
}
