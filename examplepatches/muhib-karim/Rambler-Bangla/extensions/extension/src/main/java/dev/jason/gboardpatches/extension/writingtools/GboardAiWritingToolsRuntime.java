package dev.jason.gboardpatches.extension.writingtools;

import android.content.Context;
import android.util.Log;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import dev.jason.gboardpatches.extension.core.GboardReflect;

public final class GboardAiWritingToolsRuntime {
    static final String FLAG_WRITING_HELPER = "writing_helper", FLAG_CONFIG_PROOFREAD = "config_proofread",
            FLAG_WRITING_HELPER_ON_SELECTED_TEXT = "writing_helper_on_selected_text",
            FLAG_WRITING_HELPER_ENABLE_TEXT_STYLIZATION_INTERNAL = "writing_helper_enable_text_stylization_internal",
            FLAG_WRITING_TOOLS = "writing_tools", FLAG_ENABLE_WRITING_TOOLS_COOPERATIVE_MODE = "enable_writing_tools_cooperative_mode",
            FLAG_WRITING_HELPER_SUPPORTED_LANGUAGE_TAGS = "writing_helper_supported_language_tags",
            FLAG_LLM_PC_SUPPORTED_LANGUAGE_TAGS = "llm_pc_supported_language_tags",
            FLAG_WRITING_HELPER_SERVER_TARGET = GboardAiWritingToolsServerConfig.FLAG_WRITING_HELPER_SERVER_TARGET,
            FLAG_GBOARD_IMAGEN_API_HOST = GboardAiWritingToolsServerConfig.FLAG_GBOARD_IMAGEN_API_HOST,
            FLAG_WRITING_HELPER_MODEL_VERSION = GboardAiWritingToolsServerConfig.FLAG_WRITING_HELPER_MODEL_VERSION,
            FLAG_WRITING_HELPER_VOICE_MODEL_VERSION = GboardAiWritingToolsServerConfig.FLAG_WRITING_HELPER_VOICE_MODEL_VERSION,
            FLAG_WRITING_HELPER_TEXT_STYLIZATION_MODEL_VERSION = GboardAiWritingToolsServerConfig.FLAG_WRITING_HELPER_TEXT_STYLIZATION_MODEL_VERSION,
            FLAG_ENABLE_WRITING_TOOLS_FOR_MINORS = "enable_writing_tools_for_minors", FLAG_BACKEND_TYPE = "writing_tools_v2_backend_type",
            FLAG_HYBRID = "writing_tools_enable_hybrid", FLAG_ON_DEVICE_PROOFREAD = "enable_on_device_proofread",
            FLAG_ENABLE_WRITING_TOOLS_VOICE_COMMANDS = "enable_writing_tools_voice_commands",
            FLAG_ENABLE_MODELESS_SMART_EDIT = "enable_nga_lab_modeless_smartedit",
            FLAG_MODELESS_SMART_EDIT_REGEX_VERSION = "nga_lab_modeless_smartedit_regex_version",
            ALL_LANGUAGES_ALLOWLIST_VALUE = "*", MODELESS_SMART_EDIT_REGEX_VERSION = "v3";

    private static final String TAG = "GboardPatches", LOG_PREFIX = "[gboard-writing-tools-18.0.3] ";
    private static final String[] FORCED_SIGNAL_TARGET_SPECS = {"gvu#a", "lvi#b", "gqd#a"};
    private static final Set<String> TRUE_FLAGS = new HashSet<>(Arrays.asList(FLAG_CONFIG_PROOFREAD, FLAG_WRITING_TOOLS,
            FLAG_ENABLE_WRITING_TOOLS_COOPERATIVE_MODE, FLAG_WRITING_HELPER_ON_SELECTED_TEXT, FLAG_WRITING_HELPER_ENABLE_TEXT_STYLIZATION_INTERNAL,
            FLAG_WRITING_HELPER, FLAG_ENABLE_WRITING_TOOLS_FOR_MINORS, FLAG_ENABLE_MODELESS_SMART_EDIT));
    private static final Set<String> ALLOWLIST_FLAGS = new HashSet<>(Arrays.asList(
            FLAG_WRITING_HELPER_SUPPORTED_LANGUAGE_TAGS, FLAG_LLM_PC_SUPPORTED_LANGUAGE_TAGS));

    private static final ConcurrentHashMap<ClassLoader, Set<Object>> FORCED_SIGNALS = new ConcurrentHashMap<>();
    private static final AtomicInteger FLAG_LOG_COUNT = new AtomicInteger(), FLAG_FAILURE_LOG_COUNT = new AtomicInteger(),
            SIGNAL_LOG_COUNT = new AtomicInteger(), SIGNAL_FAILURE_LOG_COUNT = new AtomicInteger(), SETTINGS_REMOVAL_LOG_COUNT = new AtomicInteger();
    private static final ThreadLocal<Integer> SCOPE_DEPTH = new ThreadLocal<>();
    private static volatile Context applicationContext;

    private GboardAiWritingToolsRuntime() {}

    public static Object applyOverriddenFlagValue(Object receiver, Object originalResult) {
        try {
            if (receiver == null) return originalResult;
            String flag = readFlagName(receiver);
            if (!isCandidate(flag, originalResult)) return originalResult;
            Context ctx = resolveContext();
            if (ctx == null) return originalResult;
            GboardAiWritingToolsSettings.Snapshot s = GboardAiWritingToolsSettings.snapshotForFlag(ctx, flag);
            if (s == null) return originalResult;
            Object enf = computeOverrideValue(flag, originalResult, s, null);
            if (enf != originalResult) logLimited(FLAG_LOG_COUNT, "flag=" + flag + ", original=" + describe(originalResult)
                    + ", enforced=" + describe(enf) + ", featureEnabled=" + s.featureEnabled
                    + ", allKeyboards=" + s.allKeyboardsEnabled + ", backendType=" + s.backendType, null);
            return enf;
        } catch (Throwable throwable) {
            logLimited(FLAG_FAILURE_LOG_COUNT,
                    "failed to apply flag override", throwable);
            return originalResult;
        }
    }

    static Object computeOverrideValue(String f, Object orig, GboardAiWritingToolsSettings.Snapshot s,
            GboardAiWritingToolsOfficialPreferences.Snapshot official) {
        if (f == null || s == null || !s.featureEnabled) return orig;
        BackendDecision b = backendDecision(s.backendType);
        if (orig instanceof String str) {
            if (Long.valueOf(1L).equals(b.backendType)) {
                String serverOverride = GboardAiWritingToolsServerConfig.overrideForFlag(f);
                if (serverOverride != null) return serverOverride;
            }
            if (FLAG_MODELESS_SMART_EDIT_REGEX_VERSION.equals(f)) return str.isEmpty() ? MODELESS_SMART_EDIT_REGEX_VERSION : orig;
            return ALLOWLIST_FLAGS.contains(f) && s.allKeyboardsEnabled ? ALL_LANGUAGES_ALLOWLIST_VALUE : orig;
        }
        if (FLAG_BACKEND_TYPE.equals(f)) return orig instanceof Long && b.backendType != null ? b.backendType : orig;
        if (!(orig instanceof Boolean)) return orig;
        if (FLAG_HYBRID.equals(f)) return b.hybridEnabled != null ? b.hybridEnabled : orig;
        if (FLAG_ON_DEVICE_PROOFREAD.equals(f)) return b.onDeviceProofreadEnabled != null ? b.onDeviceProofreadEnabled : orig;
        return FLAG_ENABLE_WRITING_TOOLS_VOICE_COMMANDS.equals(f) || TRUE_FLAGS.contains(f) ? Boolean.TRUE : orig;
    }

    private static boolean isCandidate(String f, Object res) {
        if (res instanceof String) return GboardAiWritingToolsServerConfig.isServerHostFlag(f)
                || GboardAiWritingToolsServerConfig.isServerModelFlag(f)
                || ALLOWLIST_FLAGS.contains(f) || FLAG_MODELESS_SMART_EDIT_REGEX_VERSION.equals(f);
        if (res instanceof Long) return FLAG_BACKEND_TYPE.equals(f);
        return res instanceof Boolean && (TRUE_FLAGS.contains(f) || FLAG_HYBRID.equals(f)
                || FLAG_ON_DEVICE_PROOFREAD.equals(f) || FLAG_ENABLE_WRITING_TOOLS_VOICE_COMMANDS.equals(f));
    }

    static BackendDecision backendDecision(String type) {
        if (GboardAiWritingToolsSettings.BACKEND_PRIVATE_INFERENCE_AICORE.equals(type)) return new BackendDecision(2L, true, true);
        if (GboardAiWritingToolsSettings.BACKEND_PRIVATE_INFERENCE_ASTREA.equals(type)) return new BackendDecision(3L, true, false);
        return GboardAiWritingToolsSettings.BACKEND_GBOARD_SERVER.equals(type)
                ? new BackendDecision(1L, false, false) : new BackendDecision(null, null, null);
    }

    public static boolean applySignalResult(Object signal, boolean originalResult) {
        if (originalResult) return true;
        try {
            Context ctx = resolveContext();
            if (ctx == null || signal == null || !GboardAiWritingToolsSettings.snapshot(ctx).featureEnabled) return false;
            boolean forced = forcedSignals(signal.getClass().getClassLoader()).contains(signal);
            if (forced) logLimited(SIGNAL_LOG_COUNT, "signal=" + describe(signal) + ", original=false, enforced=true", null);
            return forced;
        } catch (Throwable throwable) {
            logLimited(SIGNAL_FAILURE_LOG_COUNT,
                    "failed to evaluate signal", throwable);
            return originalResult;
        }
    }

    public static void enterSettingsControllerScope() { SCOPE_DEPTH.set(currentSettingsControllerScopeDepth() + 1); }
    public static void exitSettingsControllerScope() {
        int next = currentSettingsControllerScopeDepth() - 1;
        if (next <= 0) SCOPE_DEPTH.remove(); else SCOPE_DEPTH.set(next);
    }
    static int currentSettingsControllerScopeDepth() { Integer d = SCOPE_DEPTH.get(); return d == null ? 0 : d; }

    public static boolean shouldBypassSettingsRemoval(int keyResId) {
        try {
            Context ctx = resolveContext();
            if (ctx == null || currentSettingsControllerScopeDepth() <= 0 || !GboardAiWritingToolsSettings.snapshot(ctx).featureEnabled) return false;
            return keyResId == GboardAiWritingToolsOfficialPreferences.PROOFREAD_PREF_KEY
                    || keyResId == GboardAiWritingToolsOfficialPreferences.WRITING_TOOLS_PREF_KEY
                    || keyResId == GboardAiWritingToolsOfficialPreferences.WRITING_TOOLS_CATEGORY_KEY;
        } catch (Throwable throwable) {
            logLimited(SETTINGS_REMOVAL_LOG_COUNT,
                    "failed to evaluate settings removal", throwable);
            return false;
        }
    }

    private static String readFlagName(Object r) throws Throwable {
        Field f = GboardReflect.findField(r.getClass(), "a");
        if (f == null) throw new NoSuchFieldException("a");
        return f.getType() == String.class ? (String) f.get(r) : null;
    }

    private static Set<Object> forcedSignals(ClassLoader loader) throws Throwable {
        Set<Object> cached = FORCED_SIGNALS.get(loader);
        if (cached != null) return cached;
        Set<Object> resolved = Collections.newSetFromMap(new IdentityHashMap<>());
        for (String spec : FORCED_SIGNAL_TARGET_SPECS) {
            int sep = spec.indexOf('#');
            Field f = GboardReflect.findField(Class.forName(spec.substring(0, sep), false, loader), spec.substring(sep + 1));
            Object sig = f == null ? null : f.get(null);
            if (sig != null) resolved.add(sig);
        }
        Set<Object> imm = Collections.unmodifiableSet(resolved), ex = FORCED_SIGNALS.putIfAbsent(loader, imm);
        return ex == null ? imm : ex;
    }

    static Context resolveContext() {
        if (applicationContext != null) return applicationContext;
        Context r = reflectedApplicationContext("android.app.ActivityThread", "currentApplication");
        if (r == null) r = reflectedApplicationContext("android.app.AppGlobals", "getInitialApplication");
        return r == null ? null : (applicationContext = r);
    }

    static Context reflectedApplicationContext(String cls, String method) {
        try {
            Method m = GboardReflect.findMethod(GboardReflect.classOrNull(cls, null), method);
            Object app = m == null ? null : m.invoke(null);
            if (!(app instanceof Context ctx)) return null;
            Context res = ctx.getApplicationContext();
            return res == null ? ctx : res;
        } catch (Throwable ignored) { return null; }
    }

    static String[] forcedSignalTargetSpecsForTesting() { return FORCED_SIGNAL_TARGET_SPECS.clone(); }

    private static String describe(Object v) {
        return v == null ? "null" : (v instanceof Boolean || v instanceof Number || v instanceof CharSequence)
                ? v.getClass().getSimpleName() + "(" + v + ")" : v.getClass().getName();
    }

    private static void logLimited(AtomicInteger counter, String msg, Throwable t) {
        if (counter.incrementAndGet() > 80) return;
        try { if (t == null) Log.w(TAG, LOG_PREFIX + msg); else Log.w(TAG, LOG_PREFIX + msg, t); } catch (Throwable ignored) {}
    }

    static final class BackendDecision {
        final Long backendType;
        final Boolean hybridEnabled, onDeviceProofreadEnabled;
        private BackendDecision(Long bt, Boolean he, Boolean od) { this.backendType = bt; this.hybridEnabled = he; this.onDeviceProofreadEnabled = od; }
    }
}
