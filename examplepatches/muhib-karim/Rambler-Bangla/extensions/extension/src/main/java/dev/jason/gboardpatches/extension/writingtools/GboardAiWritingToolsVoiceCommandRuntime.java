package dev.jason.gboardpatches.extension.writingtools;

import android.content.Context;
import android.util.Log;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import dev.jason.gboardpatches.extension.core.GboardReflect;

public final class GboardAiWritingToolsVoiceCommandRuntime {
    private static final String TAG = "GboardPatches", LOG_PREFIX = "[gboard-writing-tools-voice-commands-18.0.3] ";
    private static final int PROTO_CACHE_LIMIT = 8;
    private static final AtomicInteger INFO_LOG_COUNT = new AtomicInteger(), ERROR_LOG_COUNT = new AtomicInteger();
    private static final IdentityHashMap<Object, Object> PROTO_REPLACEMENTS = new IdentityHashMap<>();
    private static final Object GEN_AI_LOCK = new Object(), SMART_EDIT_LOCK = new Object();
    private static final IdentityHashMap<Object, GenAiInitCall> GEN_AI_INIT_CALLS = new IdentityHashMap<>();
    private static final IdentityHashMap<Object, Boolean> GEN_AI_SMART_REFRESHES = new IdentityHashMap<>(), GEN_AI_RETRY_ATTEMPTED = new IdentityHashMap<>();
    private static final ThreadLocal<Boolean> GEN_AI_RETRY_IN_PROGRESS = new ThreadLocal<>();
    private static final IdentityHashMap<Class<?>, Object> SMART_EDIT_FALLBACK_MODULES = new IdentityHashMap<>();

    private GboardAiWritingToolsVoiceCommandRuntime() {}

    public static boolean applyGenAiInitClientType(Object ct, boolean s) { return applyInit(ct, s, "GenAI init client-type gate failed"); }
    public static boolean applySmartEditInitClientType(Object ct, boolean s) { return applyInit(ct, s, "SmartEdit init client-type gate failed"); }
    private static boolean applyInit(Object ct, boolean s, String err) {
        try { return applyUnknownClientTypeGate(isFeatureEnabled(), ct, s); } catch (Throwable t) { logError(err, t); return s; }
    }

    public static void rememberGenAiInitCall(Object handler, Object mgr, Object mod) {
        if (handler == null || mgr == null || mod == null) return;
        synchronized (GEN_AI_LOCK) {
            GEN_AI_INIT_CALLS.put(mgr, new GenAiInitCall(handler, mod));
            if (!Boolean.TRUE.equals(GEN_AI_RETRY_IN_PROGRESS.get())) GEN_AI_RETRY_ATTEMPTED.remove(mgr);
        }
    }
    public static void beginGenAiRefresh(Object mgr) { if (mgr != null) synchronized (GEN_AI_LOCK) { GEN_AI_SMART_REFRESHES.remove(mgr); } }
    public static void observeGenAiRefreshClientType(Object mgr, Object ct) {
        if (mgr != null && GboardAiWritingToolsVoiceCommandPolicy.isSmartDictationClientType(ct instanceof Enum<?> e ? e.name() : null)) {
            synchronized (GEN_AI_LOCK) { GEN_AI_SMART_REFRESHES.put(mgr, Boolean.TRUE); }
        }
    }
    public static void finishGenAiRefresh(Object mgr) {
        try { finishGenAiRefresh(isFeatureEnabled(), mgr); } catch (Throwable t) { logError("GenAI manager refresh retry failed", t); }
    }
    static boolean finishGenAiRefresh(boolean en, Object mgr) {
        boolean saw;
        synchronized (GEN_AI_LOCK) { saw = GEN_AI_SMART_REFRESHES.remove(mgr) != null; }
        return retryGenAiManager(en, saw, mgr);
    }

    public static boolean shouldEnableSmartEditModule(Object flag) {
        try { return shouldEnableSmartEditModule(isFeatureEnabled(), flag); } catch (Throwable t) { logError("SmartEdit module predicate failed", t); return false; }
    }
    public static void afterCommandAmbiguityConstructed(Object r) {
        try { applyCommandAmbiguityCapability(isFeatureEnabled(), r); } catch (Throwable t) { logError("command ambiguity capability failed", t); }
    }
    public static Object applyClassifierModelessFlagValue(Object s) {
        try { return applyClassifierModelessFlagValue(isFeatureEnabled(), s); } catch (Throwable t) { logError("classifier modeless flag failed", t); return s; }
    }
    public static Object applyClassificationRegexVersion(Object s) {
        try { return applyClassificationRegexVersion(isFeatureEnabled(), s); } catch (Throwable t) { logError("classification regex version failed", t); return s; }
    }
    public static Object applyVoiceCommandLanguages(Object fr, Object s) {
        try { return maybeMergeVoiceCommandLanguages(isFeatureEnabled(), fr, s); } catch (Throwable t) { logError("voice-command language merge failed", t); return s; }
    }

    static boolean applyUnknownClientTypeGate(boolean en, Object ct, boolean s) {
        String n = ct instanceof Enum<?> e ? e.name() : null;
        boolean p = GboardAiWritingToolsVoiceCommandPolicy.shouldPromoteUnknownClientType(en, s, n);
        if (p) logInfo("promoted transient clientType=" + n);
        return p || s;
    }

    public static Object restoreSmartEditGeneratorModule(Object s, Object mm, Object rc) {
        try { return restoreSmartEditGeneratorModule(isFeatureEnabled(), s, mm, rc); }
        catch (Throwable t) { logError("SmartEdit generator module restore failed", t); return s; }
    }

    static Object restoreSmartEditGeneratorModule(boolean en, Object stock, Object mm, Object reqCls) {
        if (!en || stock != null || mm == null || !(reqCls instanceof Class<?> mc) || !"hhf".equals(mc.getSimpleName())) return stock;
        try {
            synchronized (SMART_EDIT_LOCK) { Object c = SMART_EDIT_FALLBACK_MODULES.get(mc); if (c != null) return c; }
            Method lm = GboardReflect.findMethod(mm.getClass(), "b", Class.class);
            if (lm == null || Modifier.isStatic(lm.getModifiers())) return stock;
            Object loaded = lm.invoke(mm, mc);
            if (loaded != null) return mc.isInstance(loaded) ? loaded : stock;
            synchronized (SMART_EDIT_LOCK) {
                Object c = SMART_EDIT_FALLBACK_MODULES.get(mc);
                if (c != null) return c;
                ClassLoader cl = mc.getClassLoader() != null ? mc.getClassLoader() : mm.getClass().getClassLoader();
                String name = mc.getName();
                Class<?> impl = Class.forName(name.substring(0, name.length() - 3) + "hhi", true, cl);
                if (!mc.isAssignableFrom(impl)) return stock;
                Constructor<?> ctor = impl.getDeclaredConstructor(); ctor.setAccessible(true);
                Object fb = ctor.newInstance(), ctx = reqField(mm.getClass(), "b").get(mm);
                findMethod(impl, "fw", p -> p.length == 2 && ctx != null && p[0].isInstance(ctx) && "pab".equals(p[1].getSimpleName()), "hhi#fw(context,pab)")
                        .invoke(fb, ctx, null);
                SMART_EDIT_FALLBACK_MODULES.put(mc, fb);
                logInfo("restored missing SmartEdit generator module=" + name);
                return fb;
            }
        } catch (InvocationTargetException e) { logError("SmartEdit generator module restore failed", e.getCause() == null ? e : e.getCause()); return stock; }
        catch (Throwable t) { logError("SmartEdit generator module restore failed", t); return stock; }
    }

    private static boolean retryGenAiManager(boolean en, boolean saw, Object mgr) {
        if (!en || !saw || mgr == null) return false;
        try {
            GenAiInitCall ic; boolean tried;
            synchronized (GEN_AI_LOCK) { ic = GEN_AI_INIT_CALLS.get(mgr); tried = GEN_AI_RETRY_ATTEMPTED.containsKey(mgr); }
            if (!GboardAiWritingToolsVoiceCommandPolicy.shouldRetryGenAiManager(en, saw, isGenAiMissing(mgr), ic != null, tried)) return false;
            synchronized (GEN_AI_LOCK) { if (GEN_AI_RETRY_ATTEMPTED.containsKey(mgr)) return false; GEN_AI_RETRY_ATTEMPTED.put(mgr, Boolean.TRUE); }
            Method im = findMethod(ic.handler.getClass(), "c", p -> p.length == 2 && p[0].isInstance(mgr) && p[1].isInstance(ic.module), "GenAI init method c(manager,module)");
            GEN_AI_RETRY_IN_PROGRESS.set(Boolean.TRUE);
            im.invoke(ic.handler, mgr, ic.module);
            boolean restored = !isGenAiMissing(mgr);
            logInfo("retried GenAI manager after Smart Dictation refresh restored=" + restored);
            return restored;
        } catch (Throwable t) { logError("GenAI manager refresh retry failed", t); return false; }
        finally { GEN_AI_RETRY_IN_PROGRESS.remove(); }
    }

    private static boolean isGenAiMissing(Object mgr) throws ReflectiveOperationException {
        return mgr != null && reqField(mgr.getClass(), "genAiVoiceEditManager").get(mgr) == null;
    }

    private interface ParamMatcher { boolean matches(Class<?>[] params); }
    private static Field reqField(Class<?> c, String n) throws NoSuchFieldException {
        Field f = GboardReflect.findField(c, n); if (f == null) throw new NoSuchFieldException(n); return f;
    }
    private static Method findMethod(Class<?> root, String n, ParamMatcher m, String desc) throws NoSuchMethodException {
        for (Class<?> t = root; t != null; t = t.getSuperclass()) for (Method x : t.getDeclaredMethods())
            if (x.getName().equals(n) && x.getReturnType() == void.class && !Modifier.isStatic(x.getModifiers()) && m.matches(x.getParameterTypes())) {
                x.setAccessible(true); return x;
            }
        throw new NoSuchMethodException(desc);
    }

    static boolean shouldEnableSmartEditModule(boolean en, Object flag) throws ReflectiveOperationException {
        Field f = flag == null ? null : reqField(flag.getClass(), "a");
        return GboardAiWritingToolsVoiceCommandPolicy.shouldPromoteModulePredicate(en, f != null && f.getType() == String.class ? (String) f.get(flag) : null, false);
    }

    static void applyCommandAmbiguityCapability(boolean en, Object recv) throws ReflectiveOperationException {
        if (!en || recv == null) return;
        Field f = reqField(recv.getClass(), "b");
        if (f.getType() == boolean.class && GboardAiWritingToolsVoiceCommandPolicy.shouldPromoteCommandAmbiguityCapability(en, f.getBoolean(recv))) {
            f.setBoolean(recv, true);
            logInfo("promoted local targeted-edit capability");
        }
    }

    static Object applyClassifierModelessFlagValue(boolean en, Object s) { return GboardAiWritingToolsVoiceCommandPolicy.maybeOverrideClassifierModelessFlag(en, s); }
    static Object applyClassificationRegexVersion(boolean en, Object s) { return GboardAiWritingToolsVoiceCommandPolicy.maybeOverrideRegexVersion(en, s); }

    @SuppressWarnings("unchecked")
    static synchronized Object maybeMergeVoiceCommandLanguages(boolean en, Object fr, Object stock) {
        if (!en || fr == null || stock == null) return stock;
        try {
            if (!GboardAiWritingToolsVoiceCommandPolicy.VOICE_COMMAND_LANGUAGES_FLAG.equals(GboardReflect.invoke(fr, "h"))) return stock;
            Object cached = PROTO_REPLACEMENTS.get(stock);
            if (cached != null) return cached;
            Field lf = GboardReflect.findField(stock.getClass(), "b");
            if (lf == null || !(lf.get(stock) instanceof List<?> orig)) return stock;
            List<String> ol = (List<String>) orig, merged = GboardAiWritingToolsVoiceCommandPolicy.mergeRequiredLanguages(ol);
            if (merged == ol) return stock;
            Constructor<?> pc = stock.getClass().getDeclaredConstructor(), lc = orig.getClass().getDeclaredConstructor();
            pc.setAccessible(true); lc.setAccessible(true);
            Object cp = pc.newInstance(), clObj = lc.newInstance();
            if (!(clObj instanceof List<?>)) return stock;
            ((List<String>) clObj).addAll(merged);
            lf.set(cp, clObj);
            Method fin = GboardReflect.findMethod(stock.getClass().getSuperclass(), "ca");
            if (fin == null) throw new NoSuchMethodException("ca");
            fin.invoke(cp);
            if (PROTO_REPLACEMENTS.size() >= PROTO_CACHE_LIMIT) PROTO_REPLACEMENTS.clear();
            PROTO_REPLACEMENTS.put(stock, cp);
            logInfo("merged voice-command languages=" + clObj);
            return cp;
        } catch (Throwable t) { logError("voice-command proto reflection failed", t); return stock; }
    }

    private static boolean isFeatureEnabled() {
        Context c = GboardAiWritingToolsRuntime.resolveContext();
        return c != null && GboardAiWritingToolsSettings.snapshot(c).featureEnabled;
    }
    private static void logInfo(String msg) { if (INFO_LOG_COUNT.incrementAndGet() <= 30) try { Log.i(TAG, LOG_PREFIX + msg); } catch (Throwable ignored) {} }
    private static void logError(String msg, Throwable t) { if (ERROR_LOG_COUNT.incrementAndGet() <= 10) try { Log.w(TAG, LOG_PREFIX + msg, t); } catch (Throwable ignored) {} }
    private static final class GenAiInitCall {
        final Object handler, module;
        GenAiInitCall(Object h, Object m) { this.handler = h; this.module = m; }
    }
}
