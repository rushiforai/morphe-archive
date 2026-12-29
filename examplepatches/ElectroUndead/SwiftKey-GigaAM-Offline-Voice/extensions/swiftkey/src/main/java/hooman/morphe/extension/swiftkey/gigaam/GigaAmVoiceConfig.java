package hooman.morphe.extension.swiftkey.gigaam;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Environment;

import java.io.File;

public final class GigaAmVoiceConfig {
    public static final String PREFS_NAME = "gigaam_swiftkey_prefs";
    public static final String KEY_ENGINE = "voice_engine";
    public static final String ENGINE_GIGAAM = "gigaam";
    public static final String ENGINE_GGUF = "gguf";
    public static final String ENGINE_MULTILINGUAL = "multilingual_v2";
    public static final String KEY_MULTILINGUAL_VARIANT = "multilingual_v2_variant";
    public static final String KEY_MULTILINGUAL_LANG = "multilingual_v2_lang";
    public static final String MULTILINGUAL_LANG_AUTO = "auto";
    public static final String[] MULTILINGUAL_LANG_CODES = {
            "ru", "en", "kk", "ky", "uz", "be", "fr", "es", "ba", "ka", "hy",
            "ro", "tk", "az", "tg", "de", "it", "nl", "pl", "pt", "tt"
    };
    public static final String[] MULTILINGUAL_LANG_LABELS = {
            "Русский (ru)", "English (en)", "Қазақша (kk)", "Кыргызча (ky)",
            "Oʻzbekcha (uz)", "Беларуская (be)", "Français (fr)", "Español (es)",
            "Башҡортса (ba)", "ქართული (ka)", "Հայերեն (hy)", "Română (ro)",
            "Türkmençe (tk)", "Azərbaycan (az)", "Тоҷикӣ (tg)", "Deutsch (de)",
            "Italiano (it)", "Nederlands (nl)", "Polski (pl)", "Português (pt)",
            "Татарча (tt)"
    };
    public static final String MULTILINGUAL_VARIANT_Q4 = "q4_k_m";
    public static final String MULTILINGUAL_VARIANT_Q8 = "q8_0";
    public static final String MULTILINGUAL_VARIANT_ONNX = "onnx_int8";
    public static final String MULTILINGUAL_Q4_FILE = "gigaam-multilingual-v2-e2e-rnnt-Q4_K_M.gguf";
    public static final String MULTILINGUAL_Q8_FILE = "gigaam-multilingual-v2-e2e-rnnt-Q8_0.gguf";
    public static final String ENGINE_TINYASR = "tinyasr";
    public static final String ENGINE_UKRAINIAN = "ukrainian";
    public static final String ENGINE_DEEPGRAM = "deepgram";
    public static final String ENGINE_GROQ = "groq";
    public static final String ENGINE_ELEVENLABS = "elevenlabs";
    public static final String ENGINE_SYSTEM = "system";
    public static final String KEY_DICTATION_MODE = "dictation_mode";
    public static final String MODE_STREAMING = "streaming";
    public static final String MODE_ON_STOP = "on_stop";
    public static final String KEY_SILENCE_TIMEOUT_MS = "silence_timeout_ms";
    public static final String KEY_HOLD_TO_TALK = "hold_to_talk";
    public static final String KEY_VOICE_OVERLAY = "voice_overlay_enabled";
    public static final String KEY_SPACEBAR_RIGHT_VOICE = "spacebar_right_voice";
    public static final String KEY_FILTER_SILENCE_HALLUCINATIONS = "filter_silence_hallucinations";
    public static final String KEY_VAD_SENSITIVITY = "vad_noise_gate_level";
    public static final String KEY_AUTO_UK_BY_LAYOUT = "auto_uk_by_layout";
    public static final String KEY_DEEPGRAM_API_KEY = "deepgram_api_key";
    public static final String KEY_GROQ_API_KEY = "groq_api_key";
    public static final String KEY_ELEVENLABS_API_KEY = "elevenlabs_api_key";
    public static final String KEY_CLOUD_LANGUAGE = "cloud_language";
    public static final String KEY_TINYASR_PACK = "tinyasr_pack";
    public static final String KEY_TINYASR_LANG = "tinyasr_lang";
    public static final String KEY_USE_SHARED_FOLDER = "use_shared_model_folder";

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

    public static boolean isCloudEngine(String engine) {
        return ENGINE_DEEPGRAM.equals(engine)
                || ENGINE_GROQ.equals(engine)
                || ENGINE_ELEVENLABS.equals(engine);
    }

    public static boolean isCloudEngineSelected(Context context) {
        return isCloudEngine(getEngine(context));
    }

    public static String getEngineDisplayName(String engine) {
        if (ENGINE_GGUF.equals(engine)) return "GigaAM v4 Dev";
        if (ENGINE_MULTILINGUAL.equals(engine)) return "GigaAM Multilingual v2";
        if (ENGINE_TINYASR.equals(engine)) return "TinyASR";
        if (ENGINE_UKRAINIAN.equals(engine)) return "GigaAM Ukrainian";
        if (ENGINE_DEEPGRAM.equals(engine)) return "Deepgram";
        if (ENGINE_GROQ.equals(engine)) return "Groq";
        if (ENGINE_ELEVENLABS.equals(engine)) return "ElevenLabs";
        if (ENGINE_SYSTEM.equals(engine)) return "Google / System";
        return "GigaAM v4";
    }

    public static String getMissingModelMessage(Context context) {
        if (context == null || !isCustomEngineSelected(context) || isSelectedModelReady(context)) {
            return null;
        }
        String eng = getEngine(context);
        String name = getEngineDisplayName(eng);
        if (isCloudEngine(eng)) {
            return app.morphe.extension.swiftkey.I18n.tr(
                    "Не задан API-ключ " + name + " — откройте настройки GigaAM (используется системный ввод)",
                    name + " API key not set — open GigaAM settings (using system voice input)",
                    "Falta la clave API de " + name + " — abre ajustes de GigaAM");
        }
        return app.morphe.extension.swiftkey.I18n.tr(
                "Модель " + name + " не скачана — откройте настройки GigaAM (используется системный ввод)",
                name + " model not downloaded — open GigaAM settings (using system voice input)",
                "Modelo " + name + " no descargado — abre ajustes de GigaAM");
    }

    public static boolean isSelectedModelReady(Context context) {
        String eng = getEngine(context);
        if (ENGINE_GGUF.equals(eng)) {
            return findGgufModelFile(context) != null;
        }
        if (ENGINE_MULTILINGUAL.equals(eng)) {
            return isMultilingualReady(context);
        }
        if (ENGINE_TINYASR.equals(eng)) {
            return isTinyAsrReady(context);
        }
        if (ENGINE_UKRAINIAN.equals(eng)) {
            return findUkrainianModelDirectory(context) != null;
        }
        if (ENGINE_GIGAAM.equals(eng)) {
            return findModelDirectory(context) != null;
        }
        if (isCloudEngine(eng)) {
            return !getCloudApiKey(context, eng).isEmpty();
        }
        return false;
    }

    public static boolean isCustomEngineSelected(Context context) {
        String eng = getEngine(context);
        return ENGINE_GIGAAM.equals(eng)
                || ENGINE_GGUF.equals(eng)
                || ENGINE_MULTILINGUAL.equals(eng)
                || ENGINE_TINYASR.equals(eng)
                || ENGINE_UKRAINIAN.equals(eng)
                || isCloudEngine(eng);
    }

    public static boolean isGgufSelected(Context context) {
        return ENGINE_GGUF.equals(getEngine(context));
    }

    public static boolean isUkrainianSelected(Context context) {
        return ENGINE_UKRAINIAN.equals(getEngine(context));
    }

    public static void setEngine(Context context, String engine) {
        if (context == null) return;
        String value;
        if (ENGINE_SYSTEM.equals(engine)) {
            value = ENGINE_SYSTEM;
        } else if (ENGINE_GGUF.equals(engine)) {
            value = ENGINE_GGUF;
        } else if (ENGINE_MULTILINGUAL.equals(engine)) {
            value = ENGINE_MULTILINGUAL;
        } else if (ENGINE_TINYASR.equals(engine)) {
            value = ENGINE_TINYASR;
        } else if (ENGINE_UKRAINIAN.equals(engine)) {
            value = ENGINE_UKRAINIAN;
        } else if (ENGINE_DEEPGRAM.equals(engine)) {
            value = ENGINE_DEEPGRAM;
        } else if (ENGINE_GROQ.equals(engine)) {
            value = ENGINE_GROQ;
        } else if (ENGINE_ELEVENLABS.equals(engine)) {
            value = ENGINE_ELEVENLABS;
        } else {
            value = ENGINE_GIGAAM;
        }
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_ENGINE, value)
                .apply();
    }

    public static String getDeepgramApiKey(Context context) {
        return getPrefString(context, KEY_DEEPGRAM_API_KEY, "").trim();
    }

    public static void setDeepgramApiKey(Context context, String key) {
        setPrefString(context, KEY_DEEPGRAM_API_KEY, key == null ? "" : key.trim());
    }

    public static String getGroqApiKey(Context context) {
        return getPrefString(context, KEY_GROQ_API_KEY, "").trim();
    }

    public static void setGroqApiKey(Context context, String key) {
        setPrefString(context, KEY_GROQ_API_KEY, key == null ? "" : key.trim());
    }

    public static String getElevenLabsApiKey(Context context) {
        return getPrefString(context, KEY_ELEVENLABS_API_KEY, "").trim();
    }

    public static void setElevenLabsApiKey(Context context, String key) {
        setPrefString(context, KEY_ELEVENLABS_API_KEY, key == null ? "" : key.trim());
    }

    public static String getCloudApiKey(Context context, String engine) {
        if (ENGINE_DEEPGRAM.equals(engine)) return getDeepgramApiKey(context);
        if (ENGINE_GROQ.equals(engine)) return getGroqApiKey(context);
        if (ENGINE_ELEVENLABS.equals(engine)) return getElevenLabsApiKey(context);
        return "";
    }

    public static String getCloudLanguage(Context context) {
        String lang = getPrefString(context, KEY_CLOUD_LANGUAGE, "auto").trim();
        return lang.isEmpty() ? "auto" : lang;
    }

    public static void setCloudLanguage(Context context, String lang) {
        String value = (lang == null || lang.trim().isEmpty()) ? "auto" : lang.trim();
        setPrefString(context, KEY_CLOUD_LANGUAGE, value);
    }

    public static String getTinyAsrPack(Context context) {
        String pack = getPrefString(context, KEY_TINYASR_PACK, "en-ru-uk").trim();
        return pack.isEmpty() ? "en-ru-uk" : pack;
    }

    public static void setTinyAsrPack(Context context, String pack) {
        String value = (pack == null || pack.trim().isEmpty()) ? "en-ru-uk" : pack.trim();
        setPrefString(context, KEY_TINYASR_PACK, value);
    }

    public static String getTinyAsrLang(Context context) {
        String lang = getPrefString(context, KEY_TINYASR_LANG, "ru").trim();
        return lang.isEmpty() ? "ru" : lang;
    }

    public static void setTinyAsrLang(Context context, String lang) {
        String value = (lang == null || lang.trim().isEmpty()) ? "ru" : lang.trim();
        setPrefString(context, KEY_TINYASR_LANG, value);
    }

    public static File getTargetTinyAsrDir(Context context) {
        if (isUseSharedFolder(context) && hasAllFilesAccess()) {
            return new File(getSharedRootDir(), "tinyasr");
        }
        return new File(context.getExternalFilesDir(null), "tinyasr");
    }

    public static File findTinyAsrModelFile(Context context) {
        String pack = getTinyAsrPack(context);
        String expected = pack + ".tzf";
        File ext = Environment.getExternalStorageDirectory();
        File shared = new File(ext, "Download/GigaAM/tinyasr");
        File priv = context != null ? new File(context.getExternalFilesDir(null), "tinyasr") : null;
        File[] dirs = isUseSharedFolder(context)
                ? new File[] { shared, new File(ext, "Download/GigaAM"), priv }
                : new File[] { priv, shared, new File(ext, "Download/GigaAM") };
        File fallback = null;
        for (File dir : dirs) {
            if (dir == null || !dir.isDirectory()) continue;
            File exact = new File(dir, expected);
            if (exact.isFile() && exact.length() > 1000000L) return exact;
            File[] files = dir.listFiles();
            if (files == null) continue;
            for (File f : files) {
                if (f.isFile() && f.getName().toLowerCase().endsWith(".tzf") && f.length() > 1000000L) {
                    if (fallback == null) fallback = f;
                }
            }
        }
        return fallback;
    }

    public static File findTinyAsrVadFile(Context context) {
        File model = findTinyAsrModelFile(context);
        if (model != null && model.getParentFile() != null) {
            File sibling = new File(model.getParentFile(), "silero_vad.onnx");
            if (sibling.isFile() && sibling.length() > 100000L) return sibling;
        }
        File ext = Environment.getExternalStorageDirectory();
        File shared = new File(ext, "Download/GigaAM/tinyasr/silero_vad.onnx");
        File priv = context != null ? new File(context.getExternalFilesDir(null), "tinyasr/silero_vad.onnx") : null;
        File[] candidates = isUseSharedFolder(context) ? new File[] { shared, priv } : new File[] { priv, shared };
        for (File f : candidates) {
            if (f != null && f.isFile() && f.length() > 100000L) return f;
        }
        return null;
    }

    public static boolean isTinyAsrReady(Context context) {
        return findTinyAsrModelFile(context) != null && findTinyAsrVadFile(context) != null;
    }

    public static boolean deleteTinyAsrModel(Context context) {
        boolean deleted = false;
        File model = findTinyAsrModelFile(context);
        File dir = model != null ? model.getParentFile() : null;
        if (model != null && model.isFile()) {
            deleted |= model.delete();
        }
        File vad = findTinyAsrVadFile(context);
        if (vad != null && vad.isFile()) {
            deleted |= vad.delete();
        }
        if (dir != null && dir.isDirectory() && isInPrivateAppDir(context, dir)) {
            String[] rem = dir.list();
            if (rem != null && rem.length == 0) dir.delete();
        }
        return deleted;
    }

    private static String getPrefString(Context context, String key, String def) {
        Context ctx = context != null ? context.getApplicationContext() : getAppContext();
        if (ctx == null) return def;
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(key, def);
    }

    private static void setPrefString(Context context, String key, String value) {
        if (context == null) return;
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(key, value)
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

    public static boolean isVoiceOverlayEnabled(Context context) {
        Context ctx = context != null ? context.getApplicationContext() : getAppContext();
        if (ctx == null) return true;
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_VOICE_OVERLAY, true);
    }

    public static void setVoiceOverlayEnabled(Context context, boolean enabled) {
        if (context == null) return;
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_VOICE_OVERLAY, enabled)
                .apply();
    }

    public static boolean isSpacebarRightVoiceEnabled(Context context) {
        Context ctx = context != null ? context.getApplicationContext() : getAppContext();
        if (ctx == null) return true;
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_SPACEBAR_RIGHT_VOICE, true);
    }

    public static void setSpacebarRightVoiceEnabled(Context context, boolean enabled) {
        if (context == null) return;
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_SPACEBAR_RIGHT_VOICE, enabled)
                .apply();
    }

    public static boolean isSilenceHallucinationFilterEnabled(Context context) {
        Context ctx = context != null ? context.getApplicationContext() : getAppContext();
        if (ctx == null) return false;
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_FILTER_SILENCE_HALLUCINATIONS, false);
    }

    public static void setSilenceHallucinationFilterEnabled(Context context, boolean enabled) {
        if (context == null) return;
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_FILTER_SILENCE_HALLUCINATIONS, enabled)
                .apply();
    }

    /** Manual VAD noise gate level: 0 (off / max sensitivity) .. 10 (strongest noise gate). Default 0 (max sensitivity). */
    public static int getVadNoiseGateLevel(Context context) {
        Context ctx = context != null ? context.getApplicationContext() : getAppContext();
        if (ctx == null) return 0;
        int v = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_VAD_SENSITIVITY, 0);
        return Math.max(0, Math.min(10, v));
    }

    public static void setVadNoiseGateLevel(Context context, int level) {
        if (context == null) return;
        int clamped = Math.max(0, Math.min(10, level));
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_VAD_SENSITIVITY, clamped)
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

    public static boolean isUseSharedFolder(Context context) {
        Context ctx = context != null ? context.getApplicationContext() : getAppContext();
        if (ctx == null) return false;
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_USE_SHARED_FOLDER, false);
    }

    public static void setUseSharedFolder(Context context, boolean enabled) {
        if (context == null) return;
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_USE_SHARED_FOLDER, enabled)
                .apply();
    }

    public static boolean hasAllFilesAccess() {
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                return Environment.isExternalStorageManager();
            } catch (Throwable ignored) {
                return false;
            }
        }
        return true;
    }

    public static File getSharedRootDir() {
        return new File(Environment.getExternalStorageDirectory(), "Download/GigaAM");
    }

    public static File getTargetOnnxDir(Context context) {
        if (isUseSharedFolder(context) && hasAllFilesAccess()) {
            return getSharedRootDir();
        }
        return new File(context.getExternalFilesDir(null), "gigaam_v4");
    }

    public static File getTargetGgufDir(Context context) {
        if (isUseSharedFolder(context) && hasAllFilesAccess()) {
            return getSharedRootDir();
        }
        return new File(context.getExternalFilesDir(null), "gguf");
    }

    public static File getTargetUkrainianDir(Context context) {
        if (isUseSharedFolder(context) && hasAllFilesAccess()) {
            return new File(getSharedRootDir(), "uk");
        }
        return new File(context.getExternalFilesDir(null), "gigaam_uk");
    }

    public static File getTargetMultilingualDir(Context context) {
        if (isUseSharedFolder(context) && hasAllFilesAccess()) {
            return new File(getSharedRootDir(), "multilingual_v2");
        }
        return new File(context.getExternalFilesDir(null), "gigaam_multilingual_v2");
    }

    public static boolean isInPrivateAppDir(Context context, File file) {
        if (context == null || file == null) return false;
        File priv = context.getExternalFilesDir(null);
        if (priv == null) return false;
        String p = file.getAbsolutePath();
        String base = priv.getAbsolutePath();
        return p.equals(base) || p.startsWith(base + File.separator);
    }

    public static File findModelDirectory(Context context) {
        File ext = Environment.getExternalStorageDirectory();
        File shared = new File(ext, "Download/GigaAM");
        File priv1 = context != null ? new File(context.getExternalFilesDir(null), "gigaam_v4") : null;
        File priv2 = context != null ? new File(context.getExternalFilesDir(null), "gigaam") : null;
        File[] candidates = isUseSharedFolder(context)
                ? new File[] {
                        shared,
                        new File(ext, "Download/GigaAM_v4"),
                        new File(ext, "GigaAM"),
                        new File(ext, "GigaAM/v4"),
                        priv1,
                        priv2,
                        new File(ext, "Android/media/gboardsamsung.com.google.android.inputmethod.latin/gigaam_v4"),
                        new File(ext, "Android/media/app.whisperian.client.gigaam/gigaam_v4")
                }
                : new File[] {
                        priv1,
                        priv2,
                        shared,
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

    public static String getMultilingualVariant(Context context) {
        Context ctx = context != null ? context.getApplicationContext() : getAppContext();
        if (ctx != null) {
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String saved = prefs.getString(KEY_MULTILINGUAL_VARIANT, null);
            if (MULTILINGUAL_VARIANT_Q4.equals(saved)
                    || MULTILINGUAL_VARIANT_Q8.equals(saved)
                    || MULTILINGUAL_VARIANT_ONNX.equals(saved)) {
                return saved;
            }
        }
        if (findMultilingualGgufFile(context, MULTILINGUAL_VARIANT_Q4) != null) return MULTILINGUAL_VARIANT_Q4;
        if (findMultilingualGgufFile(context, MULTILINGUAL_VARIANT_Q8) != null) return MULTILINGUAL_VARIANT_Q8;
        if (findMultilingualModelDirectory(context) != null) return MULTILINGUAL_VARIANT_ONNX;
        return MULTILINGUAL_VARIANT_Q4;
    }

    public static void setMultilingualVariant(Context context, String variant) {
        if (context == null) return;
        String v = MULTILINGUAL_VARIANT_Q8.equals(variant) ? MULTILINGUAL_VARIANT_Q8
                : (MULTILINGUAL_VARIANT_ONNX.equals(variant) ? MULTILINGUAL_VARIANT_ONNX
                : MULTILINGUAL_VARIANT_Q4);
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_MULTILINGUAL_VARIANT, v)
                .apply();
    }

    public static boolean isMultilingualGgufVariant(String variant) {
        return MULTILINGUAL_VARIANT_Q4.equals(variant) || MULTILINGUAL_VARIANT_Q8.equals(variant);
    }

    public static String getMultilingualGgufFileName(String variant) {
        return MULTILINGUAL_VARIANT_Q8.equals(variant) ? MULTILINGUAL_Q8_FILE : MULTILINGUAL_Q4_FILE;
    }

    public static String getMultilingualVariantShortLabel(String variant) {
        if (MULTILINGUAL_VARIANT_Q8.equals(variant)) return "Q8_0";
        if (MULTILINGUAL_VARIANT_ONNX.equals(variant)) return "ONNX INT8";
        return "Q4_K_M";
    }

    public static boolean isValidMultilingualLang(String code) {
        if (code == null || code.isEmpty()) return false;
        for (String c : MULTILINGUAL_LANG_CODES) {
            if (c.equals(code)) return true;
        }
        return false;
    }

    public static String getMultilingualLang(Context context) {
        Context ctx = context != null ? context.getApplicationContext() : getAppContext();
        if (ctx == null) return MULTILINGUAL_LANG_AUTO;
        String saved = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_MULTILINGUAL_LANG, MULTILINGUAL_LANG_AUTO);
        if (saved == null || MULTILINGUAL_LANG_AUTO.equals(saved)) return MULTILINGUAL_LANG_AUTO;
        String norm = saved.trim().toLowerCase(java.util.Locale.ROOT);
        return isValidMultilingualLang(norm) ? norm : MULTILINGUAL_LANG_AUTO;
    }

    public static void setMultilingualLang(Context context, String lang) {
        if (context == null) return;
        String norm = lang == null ? MULTILINGUAL_LANG_AUTO : lang.trim().toLowerCase(java.util.Locale.ROOT);
        String val = isValidMultilingualLang(norm) ? norm : MULTILINGUAL_LANG_AUTO;
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_MULTILINGUAL_LANG, val)
                .apply();
    }

    /** Returns null for auto-detect or an exact lowercase language code supported by Multilingual v2 GGUF. */
    public static String getMultilingualNativeLangOrNull(Context context) {
        String lang = getMultilingualLang(context);
        return MULTILINGUAL_LANG_AUTO.equals(lang) ? null : lang;
    }

    public static String getMultilingualLangDisplayLabel(String lang) {
        if (lang == null || MULTILINGUAL_LANG_AUTO.equals(lang)) {
            return app.morphe.extension.swiftkey.I18n.tr(
                    "Автоопределение (21 язык)",
                    "Auto-detect (21 languages)",
                    "Detección automática (21 idiomas)");
        }
        for (int i = 0; i < MULTILINGUAL_LANG_CODES.length; i++) {
            if (MULTILINGUAL_LANG_CODES[i].equals(lang)) {
                return MULTILINGUAL_LANG_LABELS[i];
            }
        }
        return lang;
    }

    public static File findMultilingualGgufFile(Context context, String variant) {
        if (!isMultilingualGgufVariant(variant)) return null;
        String fileName = getMultilingualGgufFileName(variant);
        File ext = Environment.getExternalStorageDirectory();
        File shared = new File(ext, "Download/GigaAM/multilingual_v2");
        File priv = context != null ? new File(context.getExternalFilesDir(null), "gigaam_multilingual_v2") : null;
        File[] dirs = isUseSharedFolder(context)
                ? new File[] {
                        shared,
                        new File(ext, "Download/GigaAM_multilingual_v2"),
                        new File(ext, "GigaAM/multilingual_v2"),
                        new File(ext, "Download/GigaAM"),
                        priv
                }
                : new File[] {
                        priv,
                        shared,
                        new File(ext, "Download/GigaAM_multilingual_v2"),
                        new File(ext, "GigaAM/multilingual_v2"),
                        new File(ext, "Download/GigaAM")
                };
        for (File dir : dirs) {
            if (dir == null || !dir.isDirectory()) continue;
            File f = new File(dir, fileName);
            if (f.isFile() && f.length() > 10L * 1024L * 1024L) return f;
        }
        return null;
    }

    public static File findMultilingualLocation(Context context, String variant) {
        if (isMultilingualGgufVariant(variant)) {
            return findMultilingualGgufFile(context, variant);
        }
        return findMultilingualModelDirectory(context);
    }

    public static boolean isMultilingualVariantReady(Context context, String variant) {
        return findMultilingualLocation(context, variant) != null;
    }

    public static String resolveActiveMultilingualVariant(Context context) {
        String selected = getMultilingualVariant(context);
        if (isMultilingualVariantReady(context, selected)) return selected;
        if (isMultilingualVariantReady(context, MULTILINGUAL_VARIANT_Q4)) return MULTILINGUAL_VARIANT_Q4;
        if (isMultilingualVariantReady(context, MULTILINGUAL_VARIANT_Q8)) return MULTILINGUAL_VARIANT_Q8;
        if (isMultilingualVariantReady(context, MULTILINGUAL_VARIANT_ONNX)) return MULTILINGUAL_VARIANT_ONNX;
        return null;
    }

    public static boolean isMultilingualReady(Context context) {
        return resolveActiveMultilingualVariant(context) != null;
    }

    public static File findMultilingualModelDirectory(Context context) {
        File ext = Environment.getExternalStorageDirectory();
        File shared = new File(ext, "Download/GigaAM/multilingual_v2");
        File priv = context != null ? new File(context.getExternalFilesDir(null), "gigaam_multilingual_v2") : null;
        File[] candidates = isUseSharedFolder(context)
                ? new File[] {
                        shared,
                        new File(ext, "Download/GigaAM_multilingual_v2"),
                        new File(ext, "GigaAM/multilingual_v2"),
                        priv
                }
                : new File[] {
                        priv,
                        shared,
                        new File(ext, "Download/GigaAM_multilingual_v2"),
                        new File(ext, "GigaAM/multilingual_v2")
                };
        for (File dir : candidates) {
            if (isValidModelDir(dir)) return dir;
        }
        return null;
    }

    public static File findGgufModelFile(Context context) {
        File ext = Environment.getExternalStorageDirectory();
        File shared = new File(ext, "Download/GigaAM");
        File priv1 = context != null ? new File(context.getExternalFilesDir(null), "gguf") : null;
        File priv2 = context != null ? context.getExternalFilesDir(null) : null;
        File[] dirs = isUseSharedFolder(context)
                ? new File[] {
                        shared,
                        new File(ext, "Download"),
                        new File(ext, "GigaAM"),
                        priv1,
                        priv2,
                        new File(ext, "Android/media/gboardsamsung.com.google.android.inputmethod.latin/gguf")
                }
                : new File[] {
                        priv1,
                        priv2,
                        shared,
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
                    if (n.contains("multilingual")) continue;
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
        File shared = new File(ext, "Download/GigaAM/uk");
        File priv = context != null ? new File(context.getExternalFilesDir(null), "gigaam_uk") : null;
        File[] candidates = isUseSharedFolder(context)
                ? new File[] {
                        shared,
                        new File(ext, "Download/GigaAM_uk"),
                        new File(ext, "GigaAM_uk"),
                        priv,
                        context != null ? new File(ext, "Android/media/" + context.getPackageName() + "/files/gigaam_uk") : null
                }
                : new File[] {
                        priv,
                        shared,
                        new File(ext, "Download/GigaAM_uk"),
                        new File(ext, "GigaAM_uk"),
                        context != null ? new File(ext, "Android/media/" + context.getPackageName() + "/files/gigaam_uk") : null
                };
        for (File dir : candidates) {
            if (isValidUkrainianModelDir(dir)) return dir;
        }
        return null;
    }

    public static boolean deleteOnnxModel(Context context) {
        File dir = findModelDirectory(context);
        return deleteOnnxModelFiles(dir, isInPrivateAppDir(context, dir));
    }

    public static boolean deleteMultilingualVariant(Context context, String variant) {
        if (isMultilingualGgufVariant(variant)) {
            File f = findMultilingualGgufFile(context, variant);
            if (f == null || !f.isFile()) return false;
            File parent = f.getParentFile();
            boolean ok = f.delete();
            if (parent != null && parent.isDirectory()) {
                String[] rem = parent.list();
                if (rem != null && rem.length == 0) parent.delete();
            }
            return ok;
        }
        File dir = findMultilingualModelDirectory(context);
        return deleteOnnxModelFiles(dir, true);
    }

    public static boolean deleteMultilingualModel(Context context) {
        return deleteMultilingualVariant(context, getMultilingualVariant(context));
    }

    public static boolean deleteOnnxModelFiles(File dir, boolean removeDirIfEmpty) {
        if (dir == null || !dir.isDirectory()) return false;
        boolean deletedAny = false;
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (!f.isFile()) continue;
                String n = f.getName().toLowerCase();
                boolean isOnnxPart = (n.endsWith(".onnx") || n.endsWith(".onnx.tmp"))
                        && (n.startsWith("encoder") || n.startsWith("decoder") || n.startsWith("joiner"));
                boolean isTokens = "tokens.txt".equals(n) || "tokens.txt.tmp".equals(n);
                if (isOnnxPart || isTokens) {
                    if (f.delete()) deletedAny = true;
                }
            }
        }
        if (removeDirIfEmpty) {
            String[] rem = dir.list();
            if (rem != null && rem.length == 0) dir.delete();
        }
        return deletedAny;
    }

    public static boolean deleteGgufModel(Context context) {
        File file = findGgufModelFile(context);
        return deleteGgufModelFile(file);
    }

    public static boolean deleteGgufModelFile(File file) {
        if (file == null || !file.isFile()) return false;
        File tmp = new File(file.getAbsolutePath() + ".tmp");
        if (tmp.isFile()) tmp.delete();
        return file.delete();
    }

    public static boolean deleteUkrainianModel(Context context) {
        File dir = findUkrainianModelDirectory(context);
        return deleteUkrainianModelFiles(dir, true);
    }

    public static boolean deleteUkrainianModelFiles(File dir, boolean removeDirIfEmpty) {
        if (dir == null || !dir.isDirectory()) return false;
        boolean deletedAny = false;
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (!f.isFile()) continue;
                String n = f.getName().toLowerCase();
                boolean isModel = (n.endsWith(".onnx") || n.endsWith(".onnx.tmp")) && n.startsWith("model");
                boolean isTokens = "tokens.txt".equals(n) || "tokens.txt.tmp".equals(n);
                if (isModel || isTokens) {
                    if (f.delete()) deletedAny = true;
                }
            }
        }
        if (removeDirIfEmpty) {
            String[] rem = dir.list();
            if (rem != null && rem.length == 0) dir.delete();
        }
        return deletedAny;
    }

    private static File findPrivateOnnxDir(File privateRoot) {
        if (privateRoot == null) return null;
        File d1 = new File(privateRoot, "gigaam_v4");
        if (isValidModelDir(d1)) return d1;
        File d2 = new File(privateRoot, "gigaam");
        if (isValidModelDir(d2)) return d2;
        return null;
    }

    private static boolean hasAnyGgufInDir(File dir) {
        if (dir == null || !dir.isDirectory()) return false;
        File[] files = dir.listFiles();
        if (files == null) return false;
        for (File f : files) {
            if (f.isFile() && f.getName().toLowerCase().endsWith(".gguf")) return true;
        }
        return false;
    }

    private static File findGgufInDir(File dir) {
        if (dir == null || !dir.isDirectory()) return null;
        File[] files = dir.listFiles();
        if (files == null) return null;
        File fallback = null;
        for (File f : files) {
            if (!f.isFile()) continue;
            String n = f.getName().toLowerCase();
            if (n.endsWith(".gguf")) {
                if (n.contains("gigaam-dev") || n.contains("gigaam")) return f;
                if (fallback == null) fallback = f;
            }
        }
        return fallback;
    }

    public static boolean hasPrivateModels(Context context) {
        if (context == null) return false;
        File priv = context.getExternalFilesDir(null);
        if (priv == null) return false;
        return findPrivateOnnxDir(priv) != null
                || isValidModelDir(new File(priv, "gigaam_multilingual_v2"))
                || hasAnyGgufInDir(new File(priv, "gigaam_multilingual_v2"))
                || findGgufInDir(new File(priv, "gguf")) != null
                || isValidUkrainianModelDir(new File(priv, "gigaam_uk"));
    }

    public static long privateModelsBytes(Context context) {
        if (context == null) return 0L;
        File priv = context.getExternalFilesDir(null);
        if (priv == null) return 0L;
        long total = 0L;
        File onnx = findPrivateOnnxDir(priv);
        if (onnx != null) total += sumFiles(onnx);
        File multi = new File(priv, "gigaam_multilingual_v2");
        if (isValidModelDir(multi) || hasAnyGgufInDir(multi)) total += sumFiles(multi);
        File gguf = findGgufInDir(new File(priv, "gguf"));
        if (gguf != null) total += gguf.length();
        File uk = new File(priv, "gigaam_uk");
        if (isValidUkrainianModelDir(uk)) total += sumFiles(uk);
        return total;
    }

    private static long sumFiles(File dir) {
        long sum = 0L;
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isFile()) sum += f.length();
            }
        }
        return sum;
    }

    /** True if every model currently in private app storage already has a copy in Download/GigaAM. */
    public static boolean allPrivateModelsExistInShared(Context context) {
        if (context == null) return false;
        File priv = context.getExternalFilesDir(null);
        if (priv == null) return false;
        File shared = getSharedRootDir();
        boolean any = false;
        if (findPrivateOnnxDir(priv) != null) {
            any = true;
            if (!isValidModelDir(shared)) return false;
        }
        if (isValidModelDir(new File(priv, "gigaam_multilingual_v2"))) {
            any = true;
            if (!isValidModelDir(new File(shared, "multilingual_v2"))) return false;
        }
        if (findGgufInDir(new File(priv, "gguf")) != null) {
            any = true;
            if (findGgufInDir(shared) == null) return false;
        }
        if (isValidUkrainianModelDir(new File(priv, "gigaam_uk"))) {
            any = true;
            if (!isValidUkrainianModelDir(new File(shared, "uk"))) return false;
        }
        return any;
    }

    public static int migrateOrCleanPrivateModelsToShared(Context context) throws java.io.IOException {
        if (context == null) return 0;
        File priv = context.getExternalFilesDir(null);
        if (priv == null) return 0;
        return migratePrivateToShared(priv, getSharedRootDir());
    }

    static int migratePrivateToShared(File privateRoot, File sharedRoot) throws java.io.IOException {
        if (privateRoot == null || sharedRoot == null) return 0;
        int handled = 0;

        File privOnnx = findPrivateOnnxDir(privateRoot);
        if (privOnnx != null) {
            if (isValidModelDir(sharedRoot)) {
                deleteOnnxModelFiles(privOnnx, true);
            } else {
                if (!sharedRoot.exists()) sharedRoot.mkdirs();
                File[] files = privOnnx.listFiles();
                if (files != null) {
                    for (File f : files) {
                        if (!f.isFile()) continue;
                        String n = f.getName().toLowerCase();
                        boolean isPart = (n.endsWith(".onnx") && (n.startsWith("encoder") || n.startsWith("decoder") || n.startsWith("joiner")))
                                || "tokens.txt".equals(n);
                        if (isPart) {
                            moveFile(f, new File(sharedRoot, f.getName()));
                        }
                    }
                }
                deleteOnnxModelFiles(privOnnx, true);
            }
            handled++;
        }

        File privMulti = new File(privateRoot, "gigaam_multilingual_v2");
        if (isValidModelDir(privMulti) || hasAnyGgufInDir(privMulti)) {
            File sharedMulti = new File(sharedRoot, "multilingual_v2");
            if (isValidModelDir(sharedMulti)) {
                deleteOnnxModelFiles(privMulti, true);
            } else {
                if (!sharedMulti.exists()) sharedMulti.mkdirs();
                File[] files = privMulti.listFiles();
                if (files != null) {
                    for (File f : files) {
                        if (!f.isFile()) continue;
                        String n = f.getName().toLowerCase();
                        boolean isPart = (n.endsWith(".onnx") && (n.startsWith("encoder") || n.startsWith("decoder") || n.startsWith("joiner")))
                                || "tokens.txt".equals(n)
                                || n.endsWith(".gguf");
                        if (isPart) {
                            File dst = new File(sharedMulti, f.getName());
                            if (dst.isFile()) f.delete(); else moveFile(f, dst);
                        }
                    }
                }
                deleteOnnxModelFiles(privMulti, true);
            }
            handled++;
        }

        File privGguf = findGgufInDir(new File(privateRoot, "gguf"));
        if (privGguf != null) {
            if (findGgufInDir(sharedRoot) != null) {
                deleteGgufModelFile(privGguf);
            } else {
                if (!sharedRoot.exists()) sharedRoot.mkdirs();
                moveFile(privGguf, new File(sharedRoot, privGguf.getName()));
            }
            handled++;
        }

        File privUk = new File(privateRoot, "gigaam_uk");
        if (isValidUkrainianModelDir(privUk)) {
            File sharedUk = new File(sharedRoot, "uk");
            if (isValidUkrainianModelDir(sharedUk)) {
                deleteUkrainianModelFiles(privUk, true);
            } else {
                if (!sharedUk.exists()) sharedUk.mkdirs();
                File[] files = privUk.listFiles();
                if (files != null) {
                    for (File f : files) {
                        if (!f.isFile()) continue;
                        String n = f.getName().toLowerCase();
                        if ((n.endsWith(".onnx") && n.startsWith("model")) || "tokens.txt".equals(n)) {
                            moveFile(f, new File(sharedUk, f.getName()));
                        }
                    }
                }
                deleteUkrainianModelFiles(privUk, true);
            }
            handled++;
        }

        return handled;
    }

    private static void moveFile(File src, File dst) throws java.io.IOException {
        if (src.renameTo(dst)) return;
        File tmp = new File(dst.getAbsolutePath() + ".tmp");
        byte[] buf = new byte[65536];
        try (java.io.InputStream in = new java.io.FileInputStream(src);
             java.io.OutputStream out = new java.io.FileOutputStream(tmp)) {
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
        }
        if (dst.exists()) dst.delete();
        if (!tmp.renameTo(dst)) {
            tmp.delete();
            throw new java.io.IOException("Failed to move " + src.getName());
        }
        src.delete();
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
