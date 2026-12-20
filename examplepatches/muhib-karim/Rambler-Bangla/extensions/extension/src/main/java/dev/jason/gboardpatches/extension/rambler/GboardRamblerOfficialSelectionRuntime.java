package dev.jason.gboardpatches.extension.rambler;

import android.content.Context;
import java.lang.reflect.Method;
import dev.jason.gboardpatches.extension.core.GboardReflect;

/** Keeps Agentic capability exposure aligned with Gboard's official selector. */
public final class GboardRamblerOfficialSelectionRuntime {
    private static final ThreadLocal<Integer> VOICE_DEPTH = new ThreadLocal<>(), SUPPRESS_DEPTH = new ThreadLocal<>();
    private static volatile Boolean officialRamblerSelected, ramblerSelectedForProcess;
    private GboardRamblerOfficialSelectionRuntime() {}

    public static boolean shouldEnableAgenticDictation() {
        if (depth(SUPPRESS_DEPTH) > 0) return false;
        if (depth(VOICE_DEPTH) > 0) return true;
        Boolean sel = officialRamblerSelected;
        return Boolean.TRUE.equals(sel != null ? sel : readOfficialSelection());
    }

    /** Latches Rambler's selection for the process once a real reading arrives, except in Voice Settings. */
    public static boolean isRamblerSelectedForProcess() {
        if (depth(VOICE_DEPTH) > 0) return false;
        if (ramblerSelectedForProcess != null) return ramblerSelectedForProcess;
        Boolean sel = officialRamblerSelected != null ? officialRamblerSelected : readOfficialSelection();
        return sel != null && (ramblerSelectedForProcess = sel);
    }

    public static void enterVoiceSettingsScope() { adjust(VOICE_DEPTH, 1); }
    public static void exitVoiceSettingsScope() { adjust(VOICE_DEPTH, -1); }
    public static void updateOfficialSelection(boolean selected) { officialRamblerSelected = selected; }
    public static void enterDefaultSelectionSuppression() { adjust(SUPPRESS_DEPTH, 1); }
    public static void exitDefaultSelectionSuppression() { adjust(SUPPRESS_DEPTH, -1); }
    private static int depth(ThreadLocal<Integer> s) { Integer v = s.get(); return v == null ? 0 : v; }
    private static void adjust(ThreadLocal<Integer> s, int d) { int n = depth(s) + d; if (n <= 0) s.remove(); else s.set(n); }

    private static Boolean readOfficialSelection() {
        try {
            Method m = GboardReflect.findMethod(GboardReflect.classOrNull("android.app.ActivityThread", null), "currentApplication");
            Object app = m == null ? null : m.invoke(null);
            if (!(app instanceof Context ctx)) return null;
            Method sel = GboardReflect.findMethod(GboardReflect.classOrNull("nca", ctx.getClassLoader()), "a", Context.class);
            Object v = sel == null ? null : sel.invoke(null, ctx);
            if (v instanceof Boolean b) return officialRamblerSelected = b;
        } catch (Throwable ignored) {}
        return null;
    }

    static void resetForTests() { VOICE_DEPTH.remove(); SUPPRESS_DEPTH.remove(); officialRamblerSelected = null; ramblerSelectedForProcess = null; }
}
