package app.mapsvoice.extension;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

/**
 * Navigation voice engine for Google Maps Automotive.
 * <p>
 * Maps 26.10 names Google's TTS app, com.google.android.tts, in four places: its TextToSpeech client; a check right
 * after the engine starts that the engine which answered is that app (any other engine counts as failed, and Maps
 * never asks it for a prompt); a version check; and an analytics list. Each of those names now comes from
 * {@link #mapsEnginePackage}: the chosen engine's package, so Maps binds it and accepts it.
 * <p>
 * The choice (the patch option, or Settings → Voice engine) is read once per process: a new one applies after Maps
 * restarts. "Maps' default" keeps Google's name.
 * <p>
 * Logcat tag: {@code MapsVoiceEngine}.
 */
@SuppressWarnings("unused")
public final class VoiceEngine {
    static final String TAG = "MapsVoiceEngine";
    static final String GOOGLE_TTS = "com.google.android.tts";
    /** Choices besides an engine package. */
    static final String MAPS = "maps", SYSTEM = "system";
    private static final String PREFERENCES = "maps_voice_engine";
    private static final String KEY_ENGINE = "engine";

    private static volatile Context appContext;
    /** The choice this process uses, read at the first ask. */
    private static volatile String applied;

    // For Status.
    static volatile String givenEngine, initResult = "-", language = "-";
    static volatile int nameRedirects, prompts, refused, done, failed, lastError;
    /** Maps' last voice choice (0 device only, 1 online only, else by its flags), -1 before; whether it was forced. */
    static volatile int mapsChoice = -1;
    static volatile boolean deviceOnly;

    private VoiceEngine() {
    }

    /** The patch's "Voice engine" option: maps, system or an engine package. Settings → Voice engine overrides it. */
    private static String patchedEngine() {
        return SYSTEM;
    }

    // Injection point.

    /** Replaces each "com.google.android.tts" in Maps' code: the chosen engine's package. */
    public static String mapsEnginePackage() {
        try {
            nameRedirects++;
            Context context = context();
            return packageFor(context, applied(context));
        } catch (Throwable error) {
            return GOOGLE_TTS;
        }
    }

    /**
     * Injection point: Maps' voice choice in its TTS provider factory, its setting minus one (0 device voice only,
     * 1 online voice only, else its flags). Returns 0 while another engine is chosen, so only that engine speaks.
     */
    public static int mapsChoice(int choice) {
        try {
            mapsChoice = choice;
            boolean force = choice != 0 && redirecting();
            if (force != deviceOnly) Log.i(TAG, force ? "device voice only (Google's online voice skipped)" : "Maps' own voice choice");
            deviceOnly = force;
            return force ? 0 : choice;
        } catch (Throwable error) {
            return choice;
        }
    }

    // VoiceEngineTts, Maps' client.

    static String engineFor(String asked) {
        String engine;
        try {
            engine = GOOGLE_TTS.equals(asked) ? mapsEnginePackage() : asked;
        } catch (Throwable error) {
            engine = asked;
        }
        if (engine != null && !engine.equals(givenEngine)) Log.i(TAG, "Maps' voice uses " + engine);
        givenEngine = engine;
        return engine;
    }

    /** Whether another engine than Google's is chosen: then its language refusals fall back. */
    static boolean redirecting() {
        try {
            return !MAPS.equals(applied(context()));
        } catch (Throwable error) {
            return false;
        }
    }

    static TextToSpeech.OnInitListener watchInit(TextToSpeech.OnInitListener listener) {
        return status -> {
            initResult = status == TextToSpeech.SUCCESS ? "started" : "failed (" + status + ")";
            Log.i(TAG, "engine " + initResult);
            if (listener != null) listener.onInit(status);
        };
    }

    static void onLanguage(String asked, int result, String fallback) {
        String verdict = result >= TextToSpeech.LANG_AVAILABLE ? "supported"
                : result == TextToSpeech.LANG_MISSING_DATA ? "voice not downloaded"
                : result == TextToSpeech.LANG_NOT_SUPPORTED ? "not supported" : "result " + result;
        language = asked + ": " + verdict + (fallback != null ? ", using " + fallback : "");
        Log.i(TAG, "language " + language);
    }

    static void onPrompt(int result) {
        prompts++;
        if (result != TextToSpeech.SUCCESS) refused++;
    }

    /** Wraps Maps' progress listener to count the prompts the engine finished or failed. */
    static UtteranceProgressListener watchProgress(UtteranceProgressListener listener) {
        if (listener == null) return null;
        return new UtteranceProgressListener() {
            @Override
            public void onStart(String id) {
                listener.onStart(id);
            }

            @Override
            public void onDone(String id) {
                done++;
                listener.onDone(id);
            }

            @Override
            @SuppressWarnings("deprecation")
            public void onError(String id) {
                failed++;
                listener.onError(id);
            }

            @Override
            public void onError(String id, int errorCode) {
                failed++;
                lastError = errorCode;
                listener.onError(id, errorCode);
            }

            @Override
            public void onStop(String id, boolean interrupted) {
                listener.onStop(id, interrupted);
            }

            @Override
            public void onBeginSynthesis(String id, int sampleRate, int audioFormat, int channelCount) {
                listener.onBeginSynthesis(id, sampleRate, audioFormat, channelCount);
            }

            @Override
            public void onAudioAvailable(String id, byte[] audio) {
                listener.onAudioAvailable(id, audio);
            }

            @Override
            public void onRangeStart(String id, int start, int end, int frame) {
                listener.onRangeStart(id, start, end, frame);
            }
        };
    }

    // Choice.

    static String applied(Context context) {
        String choice = applied;
        if (choice != null) return choice;
        synchronized (VoiceEngine.class) {
            if (applied == null) {
                applied = context != null ? stored(context) : normalized(patchedEngine());
                Log.i(TAG, "voice engine: " + applied);
            }
            return applied;
        }
    }

    static String appliedOrNull() {
        return applied;
    }

    /** The saved choice, or the patch option's when none was saved. */
    static String stored(Context context) {
        String saved = null;
        try {
            saved = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY_ENGINE, null);
        } catch (Throwable ignored) {
        }
        return normalized(saved != null ? saved : patchedEngine());
    }

    static boolean save(Context context, String choice) {
        // commit, not apply: Maps closes right after.
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
                .edit().putString(KEY_ENGINE, choice).commit();
    }

    private static String normalized(String value) {
        if (value == null) return SYSTEM;
        String trimmed = value.trim();
        if (trimmed.isEmpty() || SYSTEM.equalsIgnoreCase(trimmed)) return SYSTEM;
        if (MAPS.equalsIgnoreCase(trimmed)) return MAPS;
        return trimmed;
    }

    /**
     * The package for a choice. "System default" is Android's default engine, or the first installed one where none
     * is set (BYD head units), which is the engine Android binds then.
     */
    static String packageFor(Context context, String choice) {
        if (MAPS.equals(choice)) return GOOGLE_TTS;
        if (!SYSTEM.equals(choice)) return choice;
        if (context == null) return GOOGLE_TTS;
        String system = systemDefault(context);
        if (system == null) {
            List<String[]> engines = installedEngines(context);
            if (!engines.isEmpty()) system = engines.get(0)[0];
        }
        return system != null ? system : GOOGLE_TTS;
    }

    // Engines.

    /** The installed text-to-speech engines: package and label, in Android's order. */
    static List<String[]> installedEngines(Context context) {
        List<String[]> engines = new ArrayList<>();
        try {
            PackageManager manager = context.getPackageManager();
            for (ResolveInfo service : manager.queryIntentServices(
                    new Intent(TextToSpeech.Engine.INTENT_ACTION_TTS_SERVICE), PackageManager.MATCH_DEFAULT_ONLY)) {
                if (service.serviceInfo == null) continue;
                String name = service.serviceInfo.packageName;
                boolean seen = false;
                for (String[] engine : engines) if (engine[0].equals(name)) seen = true;
                if (!seen) engines.add(new String[]{name, String.valueOf(service.loadLabel(manager))});
            }
        } catch (Throwable error) {
            Log.w(TAG, "engine list failed", error);
        }
        return engines;
    }

    static String systemDefault(Context context) {
        try {
            return Settings.Secure.getString(context.getContentResolver(), Settings.Secure.TTS_DEFAULT_SYNTH);
        } catch (Throwable error) {
            return null;
        }
    }

    static String engineLabel(Context context, String engine) {
        if (engine == null) return null;
        for (String[] installed : installedEngines(context)) if (installed[0].equals(engine)) return installed[1];
        return null;
    }

    /** Maps' application context: remembered from Settings, else Android's current application. */
    static Context context() {
        Context context = appContext;
        if (context != null) return context;
        try {
            Object application = Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            if (application instanceof Context) appContext = context = (Context) application;
        } catch (Throwable ignored) {
        }
        return context;
    }

    static void remember(Context context) {
        if (appContext == null && context != null) appContext = context.getApplicationContext();
    }
}
