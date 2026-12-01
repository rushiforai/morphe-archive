package dev.zioyre.ramblercustomendpoint.bridge;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.view.View;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * Optional, reflection-only interop with Gboard Rambler Enhancements (abotmaker) when its
 * extension is merged into the same APK. Nothing here links against it, so this patch builds and
 * runs identically whether Rambler Enhancements is installed or not. Every call fails soft.
 */
public final class RamblerEnhancementsBridge {
    public static final String PKG = "dev.abotmaker.ramblerenhancements.";
    static final String TEXT_PIPELINE = PKG + "RamblerTextPipeline";
    static final String WAVEFORM_RUNTIME = PKG + "RamblerWaveformRuntime";
    static final String MUSE_STATS_BRIDGE = PKG + "RamblerMuseStatsBridge";
    static final String INSTRUCTION_RULES = PKG + "RamblerCustomInstructionRules";

    private static volatile ClassLoader loaderOverride;
    private static volatile Method processCommitText;
    private static volatile Method onSpeechLevel;
    private static volatile Method maybeDraw;
    private static volatile boolean resolved;

    private RamblerEnhancementsBridge() {
    }

    /** Test hook: resolve Rambler Enhancements classes from a custom loader. */
    public static void setClassLoaderForTesting(ClassLoader loader) {
        loaderOverride = loader;
        resolved = false;
        processCommitText = null;
        onSpeechLevel = null;
        maybeDraw = null;
    }

    private static Class<?> load(String name) {
        try {
            ClassLoader l = loaderOverride != null
                    ? loaderOverride : RamblerEnhancementsBridge.class.getClassLoader();
            return Class.forName(name, true, l);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static synchronized void resolve() {
        if (resolved) {
            return;
        }
        resolved = true;
        Class<?> pipeline = load(TEXT_PIPELINE);
        if (pipeline != null) {
            processCommitText = method(pipeline, "processCommitText", Object.class, String.class);
        }
        Class<?> waveform = load(WAVEFORM_RUNTIME);
        if (waveform != null) {
            onSpeechLevel = method(waveform, "onSpeechLevel", int.class, Drawable.class, View.class);
            maybeDraw = method(waveform, "maybeDraw", Drawable.class, Canvas.class);
        }
    }

    public static boolean isInstalled() {
        resolve();
        return processCommitText != null || onSpeechLevel != null;
    }

    public static boolean hasTextPipeline() {
        resolve();
        return processCommitText != null;
    }

    public static boolean hasWaveform() {
        resolve();
        return onSpeechLevel != null && maybeDraw != null;
    }

    /**
     * Runs Rambler Enhancements' commit pipeline (snippets, find & replace, trailing-period
     * stripping, voice send/search, stats & local history). Returns the original text on failure.
     */
    public static String processCommitText(Object gboardInputConnection, String text) {
        resolve();
        Method m = processCommitText;
        if (m == null || text == null) {
            return text;
        }
        try {
            Object r = m.invoke(null, gboardInputConnection, text);
            return r instanceof String ? (String) r : text;
        } catch (Throwable ignored) {
            return text;
        }
    }

    public static void onSpeechLevel(int level, Drawable drawable, View view) {
        resolve();
        Method m = onSpeechLevel;
        if (m == null) {
            return;
        }
        try {
            m.invoke(null, level, drawable, view);
        } catch (Throwable ignored) {
            // Optional visual only.
        }
    }

    /** @return true if Rambler Enhancements drew its Hex waveform into {@code canvas}. */
    public static boolean maybeDraw(Drawable drawable, Canvas canvas) {
        resolve();
        Method m = maybeDraw;
        if (m == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(m.invoke(null, drawable, canvas));
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Effective default/per-app custom instruction from Rambler Enhancements, or null. */
    @SuppressWarnings("unchecked")
    public static String resolveCustomInstruction(Context context, String packageName) {
        if (context == null) {
            return null;
        }
        try {
            Class<?> muse = load(MUSE_STATS_BRIDGE);
            Class<?> rules = load(INSTRUCTION_RULES);
            if (muse == null || rules == null) {
                return null;
            }
            Object def = method(muse, "readCustomInstruction", Context.class).invoke(null, context);
            Object ruleList = method(rules, "readRules", Context.class).invoke(null, context);
            Object disabled = method(rules, "readDisabledApps", Context.class).invoke(null, context);
            Method resolveEffective = method(rules, "resolveEffectiveInstruction",
                    String.class, String.class, List.class, Set.class);
            Object r = resolveEffective.invoke(null, packageName, def, ruleList, disabled);
            return r instanceof String ? (String) r : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Rambler Enhancements' MUSE_STATS personal voice dictionary words, or empty. */
    public static List<String> readDictionaryWords(Context context) {
        List<String> out = new ArrayList<>();
        if (context == null) {
            return out;
        }
        try {
            Class<?> muse = load(MUSE_STATS_BRIDGE);
            if (muse == null) {
                return out;
            }
            Object r = method(muse, "readWords", Context.class).invoke(null, context);
            if (r instanceof Collection) {
                for (Object o : (Collection<?>) r) {
                    if (o instanceof String) {
                        out.add((String) o);
                    }
                }
            }
        } catch (Throwable ignored) {
            // Optional.
        }
        return out;
    }

    private static Method method(Class<?> c, String name, Class<?>... params) {
        try {
            Method m = c.getMethod(name, params);
            m.setAccessible(true);
            return m;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
