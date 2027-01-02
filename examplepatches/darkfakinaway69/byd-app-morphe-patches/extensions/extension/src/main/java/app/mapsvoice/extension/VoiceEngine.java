package app.mapsvoice.extension;

import static app.mapsvoice.words.Words.t;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.SystemClock;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Navigation voice engine for Google Maps Automotive.
 * <p>
 * Maps 26.10 names Google's TTS app, com.google.android.tts, in four places: its TextToSpeech client; a check right
 * after the engine starts that the engine which answered is that app (any other engine counts as failed, and Maps
 * never asks it for a prompt); a version check; and an analytics list. Each of those names now comes from
 * {@link #mapsEnginePackage}: the chosen engine's package, so Maps binds it and accepts it.
 * <p>
 * Which engine: the patch's option, or what was chosen in Settings → Voice engine. Maps keeps the one it started with, so
 * another choice needs a restart. "Maps' default" keeps Google's name.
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
    /** The engine Maps started with; null until something asked. */
    private static volatile String applied;

    // For Status.
    static volatile String givenEngine, initResult = "-";
    /** The language last asked for, what the engine said to it, and the one used instead (or null); null before the first. */
    private static volatile String[] language;
    static volatile int nameRedirects, prompts, refused, done, failed, lastError;
    /** Google's setting for Maps' voices as Maps last read it, -1 before; and whether the device's was asked for instead. */
    static volatile int voices = -1;
    static volatile boolean onlineSkipped;
    /** What it says (nothing said counts as the first). */
    static final int DEVICE_VOICE = 1, ONLINE_VOICE = 2;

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
     * Injection point: Maps reads which voices to make. While another engine than Google's is chosen, only the device's:
     * else Google's online voice would speak most directions, and the chosen engine none of them.
     */
    public static int voiceSetting(int google) {
        voices = google;
        onlineSkipped = google > DEVICE_VOICE && redirecting();
        Log.i(TAG, "voices found: " + voicesText() + (onlineSkipped ? "; now only the device's" : ""));
        return onlineSkipped ? DEVICE_VOICE : google;
    }

    /** Google's setting in words. */
    static String voicesText() {
        if (voices < 0) return "not made yet (start navigation)";
        if (voices == ONLINE_VOICE) return "Google's online voice only";
        return voices > ONLINE_VOICE ? "both voices" : "device voice only";
    }

    // In time. Maps asks for a direction a little before it is due. Once due, it gives the voice 2 seconds and then plays Google's
    // recorded phrases. And a direction that is due while the engine still makes it counts as failed at once, so the phrases
    // play although the voice would have been ready a moment later.

    /** How long Maps waits for a direction that is due, with another engine than Google's. */
    private static final long WAIT_MS = 6000;
    /** An engine that says nothing for this long has given up. */
    private static final long LOST_MS = 30_000;
    /** The prompts the engine is making, and since when. */
    private static final Map<String, Long> making = new ConcurrentHashMap<>();

    /** Injection point: Maps is about to look at the sound file of prompt {@code id}. True = not finished yet, it is told when it is. */
    public static boolean stillMaking(String id) {
        Long since = id == null ? null : making.get(id);
        if (since == null) return false;
        long ms = SystemClock.elapsedRealtime() - since;
        if (ms > LOST_MS) {
            making.remove(id);
            return false;
        }
        Log.i(TAG, "a direction is due, its voice is still being made (" + ms + " ms so far): waiting");
        return true;
    }

    /** Injection point: how long Maps waits for the voice of a direction that is due, in milliseconds. */
    public static long waitFor(long maps) {
        return maps > 0 && maps < WAIT_MS && redirecting() ? WAIT_MS : maps;
    }

    static void onMaking(String id) {
        if (id != null) making.put(id, SystemClock.elapsedRealtime());
    }

    private static void onOver(String id, String how) {
        Long since = id == null ? null : making.remove(id);
        if (since != null) Log.i(TAG, "prompt " + how + " after " + (SystemClock.elapsedRealtime() - since) + " ms");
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
        language = new String[]{asked, verdict, fallback};
        Log.i(TAG, "language " + asked + ": " + verdict + (fallback != null ? ", using " + fallback : ""));
    }

    static String languageText() {
        String[] l = language;
        if (l == null) return "-";
        String said = l[0] + ": " + t(l[1]);
        return l[2] == null ? said : t("{0}, using {1}", said, l[2]);
    }

    static void onPrompt(String id, int result) {
        prompts++;
        if (result == TextToSpeech.SUCCESS) return;
        refused++;
        onOver(id, "refused");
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
                onOver(id, "made");
                listener.onDone(id);
            }

            @Override
            @SuppressWarnings("deprecation")
            public void onError(String id) {
                failed++;
                onOver(id, "failed");
                listener.onError(id);
            }

            @Override
            public void onError(String id, int errorCode) {
                failed++;
                lastError = errorCode;
                onOver(id, "failed (" + errorCode + ")");
                listener.onError(id, errorCode);
            }

            @Override
            public void onStop(String id, boolean interrupted) {
                onOver(id, "stopped");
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
