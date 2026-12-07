package app.zaxor.extension.maps;

import app.waze.elevenlabs.extension.MapsBridge;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;
import nl.johninnl.navigation.startup.ProviderSpeech;

/**
 * Unified, conflict-free voice synthesis router for Google Maps turn-by-turn navigation.
 *
 * Coordinates three synthesis sources cleanly on a single speech-queue hook:
 *   1. ElevenLabs AI voice (when ElevenLabs patch is active, enabled, and configured)
 *   2. Android System TTS engine (when System Voice patch is active and toggled ON; strips SSML)
 *   3. Stock Google Maps synthesizer fallback (exact method-name bound at patch time, preserves RuntimeException/Error)
 */
public final class VoiceSynthesisRouter {
    private static volatile Field textField;
    private static final ConcurrentHashMap<Class<?>, Method> STOCK_METHODS = new ConcurrentHashMap<>();

    private VoiceSynthesisRouter() {}

    /** Rewritten at patch time to Maps' exact obfuscated synthesizer method name (e.g. "b"). */
    public static String stockMethodName() { return ""; }

    /**
     * Attempts custom synthesis (ElevenLabs -> System TTS) before Maps' stock synthesizer runs.
     * Returns true if custom audio was written to outputPath; returns false otherwise.
     */
    public static boolean tryCustom(Object instruction, String outputPath) {
        ZaxorMapsPrefs.recordHit("voice.synthesize");
        if (ZaxorMapsPrefs.isMasterPaused() || outputPath == null) {
            return false;
        }
        // 1. ElevenLabs AI TTS takes priority if configured and enabled
        if (ZaxorMapsPrefs.elevenLabsPatched()) {
            try {
                if (MapsBridge.tryElevenLabsOnly(instruction, outputPath)) {
                    ZaxorMapsPrefs.recordHit("voice.elevenlabs");
                    return true;
                }
            } catch (Throwable ignored) {}
        }

        // 2. Android System TTS (DriveDeck / Sherpa-ONNX / RHVoice / Samsung / Google)
        if (ZaxorMapsPrefs.systemVoicePatched() && ZaxorMapsPrefs.SYSTEM_VOICE) {
            try {
                String text = extractPlainText(instruction);
                if (text != null && !text.isEmpty()
                        && ProviderSpeech.synthesizeToFile(text, outputPath)) {
                    ZaxorMapsPrefs.recordHit("voice.system_tts");
                    return true;
                }
            } catch (Throwable ignored) {}
        }
        return false;
    }

    /** Replaces `synthesizer.<stockMethodName>(instruction, route, outputPath)Z` cleanly when result register aliases an input. */
    public static boolean synthesize(Object synthesizer, Object instruction, Object route, String outputPath) {
        if (tryCustom(instruction, outputPath)) return true;
        return callStock(synthesizer, instruction, route, outputPath);
    }

    private static boolean callStock(Object synthesizer, Object instruction, Object route, String outputPath) {
        if (synthesizer == null) return false;
        try {
            Method m = resolveStockMethod(synthesizer.getClass(), instruction);
            if (m == null) return false;
            return Boolean.TRUE.equals(m.invoke(synthesizer, instruction, route, outputPath));
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) throw (RuntimeException) cause;
            if (cause instanceof Error) throw (Error) cause;
            return false;
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }

    private static Method resolveStockMethod(Class<?> type, Object instruction) {
        Method cached = STOCK_METHODS.get(type);
        if (cached != null) return cached;
        String expectedName = stockMethodName();
        Method found = null;
        for (Method dm : type.getMethods()) {
            if (!expectedName.isEmpty() && !expectedName.equals(dm.getName())) continue;
            Class<?>[] pts = dm.getParameterTypes();
            if (dm.getReturnType() == boolean.class && pts.length == 3
                    && pts[2] == String.class && !pts[1].isPrimitive()
                    && (instruction == null || pts[0].isInstance(instruction))) {
                if (found != null) return null; // Refuse ambiguous match
                found = dm;
            }
        }
        if (found != null) {
            found.setAccessible(true);
            STOCK_METHODS.put(type, found);
        }
        return found;
    }

    static String stripSsml(String raw) {
        if (raw == null) return null;
        String clean = raw.replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
        return clean.isEmpty() ? null : clean;
    }

    private static String extractPlainText(Object instruction) {
        if (instruction == null) return null;
        try {
            Field f = textField;
            if (f == null || f.getDeclaringClass() != instruction.getClass()) {
                Field candidate = null;
                try {
                    Field a = instruction.getClass().getDeclaredField("a");
                    if (a.getType() == String.class) candidate = a;
                } catch (NoSuchFieldException ignored) {}
                if (candidate == null) {
                    for (Field df : instruction.getClass().getDeclaredFields()) {
                        if (df.getType() == String.class) {
                            candidate = df;
                            break;
                        }
                    }
                }
                if (candidate != null) {
                    candidate.setAccessible(true);
                    textField = candidate;
                    f = candidate;
                }
            }
            if (f != null) {
                Object val = f.get(instruction);
                if (val instanceof String) return stripSsml((String) val);
            }
        } catch (Throwable ignored) {}
        return null;
    }
}
