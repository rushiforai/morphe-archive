package dev.jason.gboardpatches.extension.advancedvoice;

import android.content.Context;
import android.util.Log;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.rambler.*;

public final class GboardAdvancedVoiceRuntime {
    private static final String TAG = "GboardPatches", LOG_PREFIX = "[gboard-advanced-voice] ";
    private static final int ADV_KEY = 0x7f140971, PUNC_KEY = 0x7f140972;
    private static final AtomicBoolean ZH_TW_MDD_REQUESTED = new AtomicBoolean(), MDD_REQUESTED = new AtomicBoolean();
    private static final AtomicInteger INFO_LOG_COUNT = new AtomicInteger(), ERROR_LOG_COUNT = new AtomicInteger();
    private static final Map<ClassLoader, WeakReference<Handles>> HANDLES_BY_LOADER = new WeakHashMap<>();

    private GboardAdvancedVoiceRuntime() {}

    public static void seedApplicationContext(Context ctx) {
        try { GboardAdvancedVoiceRuntimeSettings.seedApplicationContext(ctx); }
        catch (Throwable f) { logError("constructor context seed failed", f); }
    }

    public static Object afterFlagValue(Object receiver, Object stockResult) {
        if (!GboardAdvancedVoiceRuntimeSettings.isEnabled()) return stockResult;
        try {
            String flagName = readFlagName(receiver);
            boolean rambler = GboardAdvancedVoiceStockPolicy.isTargetFlagName(flagName)
                    && GboardRamblerOfficialSelectionRuntime.isRamblerSelectedForProcess();
            Object res = GboardRamblerStockPolicy.maybeForceStockRouteValue(
                    flagName, GboardAdvancedVoiceStockPolicy.maybeForceStockFlag(flagName, stockResult, rambler));
            if (Boolean.FALSE.equals(stockResult) && Boolean.TRUE.equals(res)) logInfo("forced " + flagName + " via nxw#g()");
            return res;
        } catch (Throwable f) { logError("flag override failed", f); return stockResult; }
    }

    public static boolean afterNativeReadiness(boolean stock) {
        return checkNativeReadiness(stock, "promoted ric#a() after memoized dictation_jni readiness succeeded", "native readiness check failed");
    }

    public static boolean after1803NativeSplitReadiness(boolean stock) {
        return checkNativeReadiness(stock, "promoted scn#a() after dictation_jni load succeeded", "18.0.3 native split readiness check failed");
    }

    private static boolean checkNativeReadiness(boolean stock, String infoMsg, String errMsg) {
        if (stock || !GboardAdvancedVoiceRuntimeSettings.isEnabled()) return stock;
        try {
            Handles h = handles(runtimeClassLoader());
            boolean promoted = GboardAdvancedVoicePolicy.shouldPromoteNativeReadiness(
                    Boolean.valueOf(stock), readMemoizedNativeReadiness(h.nativeField, h.nativeMethod));
            if (promoted) logInfo(infoMsg);
            return promoted;
        } catch (Throwable f) { logError(errMsg, f); return stock; }
    }

    public static void afterInitialVoiceSettings(Context context, Object controller) {}

    public static void afterMddProviderConstructed(Object provider) {
        if (!GboardAdvancedVoiceRuntimeSettings.isZhTwPunctuationInterventionEnabled() || provider == null) return;
        try {
            Handles h = handles(provider.getClass().getClassLoader());
            if (maybeRequestExactZhTwMdd(true, null, ZH_TW_MDD_REQUESTED, provider, h.mddScopeField, h.mddRequestCtor, h.mddLaunchMethod)) {
                logInfo("requested stock zh-TW MDD provisioning group=mdd.zh");
            }
        } catch (Throwable f) { logError("zh-TW MDD request failed", f); }
    }

    public static Object includeExactZhTwSupportedLocale(Object stockLocales) {
        if (!GboardAdvancedVoiceRuntimeSettings.isZhTwPunctuationInterventionEnabled() || !(stockLocales instanceof Set<?> stock)) return stockLocales;
        Locale zhTw = Locale.forLanguageTag("zh-TW");
        if (stock.contains(zhTw)) return stockLocales;
        LinkedHashSet<Object> expanded = new LinkedHashSet<>(stock);
        expanded.add(zhTw);
        return expanded;
    }

    public static boolean beforeFormatterConstructed(Locale locale, Object orationContext, boolean formatterDisabled) {
        if (!formatterDisabled || !GboardAdvancedVoiceRuntimeSettings.isZhTwPunctuationInterventionEnabled()) return formatterDisabled;
        try {
            Handles h = handles(orationContext == null ? runtimeClassLoader() : orationContext.getClass().getClassLoader());
            Object[] args = {locale, orationContext, null, null, formatterDisabled};
            if (maybeEnableExactZhTwFormatter(args, h.orationConfigField, h.defaultConfigField, h.disableAdvField)) logInfo("enabled stock formatter locale=zh-TW");
            return (Boolean) args[4];
        } catch (Throwable f) { logError("zh-TW formatter gate failed", f); return formatterDisabled; }
    }

    static String readFlagName(Object receiver) throws ReflectiveOperationException {
        if (receiver == null) return null;
        Field f = GboardReflect.findField(receiver.getClass(), "a");
        if (f == null) throw new NoSuchFieldException("a");
        return f.getType() == String.class ? (String) f.get(receiver) : null;
    }

    static boolean readMemoizedNativeReadiness(Field sf, Method sm) throws ReflectiveOperationException {
        Object sup = sf == null || sm == null ? null : sf.get(null);
        return sup != null && Boolean.TRUE.equals(sm.invoke(sup));
    }

    static boolean maybeRequestExactZhTwMdd(boolean enabled, Throwable fail, AtomicBoolean guard,
            Object provider, Field scopeField, Constructor<?> reqCtor, Method launch) throws Throwable {
        if (!enabled || fail != null || guard == null || provider == null || scopeField == null
                || reqCtor == null || launch == null || !guard.compareAndSet(false, true)) return false;
        try {
            Object scope = scopeField.get(provider);
            if (scope == null) throw new IllegalStateException("qzh.d MDD scope is null");
            Object req = reqCtor.newInstance(provider, Locale.forLanguageTag("zh-TW"), null);
            if (launch.invoke(null, scope, null, req, 3) == null) throw new IllegalStateException("aavi.aq returned null for zh-TW MDD request");
            return true;
        } catch (Throwable t) { guard.set(false); throw t; }
    }

    static boolean maybeEnableExactZhTwFormatter(Object[] args, Field orationCfg, Field defCfg, Field disAdv) throws ReflectiveOperationException {
        if (args == null || args.length <= 4 || !(args[0] instanceof Locale loc) || args[1] == null
                || orationCfg == null || defCfg == null || disAdv == null) return false;
        Object cfg = orationCfg.get(args[1]);
        if (cfg == null && (cfg = defCfg.get(null)) == null) return false;
        Object orig = args[4];
        Object enf = GboardAdvancedVoicePolicy.maybeEnableExactZhTwFormatter(loc, disAdv.getBoolean(cfg), orig);
        if (!Boolean.TRUE.equals(orig) || !Boolean.FALSE.equals(enf)) return false;
        args[4] = Boolean.FALSE;
        return true;
    }

    static boolean maybeRestoreInitialVoiceSettings(boolean enabled, Throwable fail, Object cur, Object init,
            Object ctx, Object ctrl, Method prefFactory, Method readBool, Method avail, Method checked)
            throws ReflectiveOperationException {
        if (!enabled || fail != null || cur == null || cur != init || ctx == null || ctrl == null
                || prefFactory == null || readBool == null || avail == null || checked == null) return false;
        Object prefs = prefFactory.invoke(null, ctx);
        if (prefs == null) return false;
        Object adv = readBool.invoke(prefs, ADV_KEY, true), punc = readBool.invoke(prefs, PUNC_KEY, true);
        if (!(adv instanceof Boolean) || !(punc instanceof Boolean)) return false;
        try {
            checked.invoke(ctrl, ADV_KEY, adv); checked.invoke(ctrl, PUNC_KEY, punc);
            avail.invoke(ctrl, ADV_KEY, true); avail.invoke(ctrl, PUNC_KEY, true);
            return true;
        } catch (Throwable f) {
            for (Method m : new Method[]{avail, checked}) for (int k : new int[]{ADV_KEY, PUNC_KEY})
                try { m.invoke(ctrl, k, false); } catch (Throwable ignored) {}
            logError("INITIAL voice settings apply failed", f);
            return false;
        }
    }

    private static Handles handles(ClassLoader cl) throws Exception {
        ClassLoader res = cl != null ? cl : runtimeClassLoader();
        synchronized (HANDLES_BY_LOADER) {
            WeakReference<Handles> ref = HANDLES_BY_LOADER.get(res);
            Handles c = ref == null ? null : ref.get();
            if (c != null) return c;
            c = new Handles(res);
            HANDLES_BY_LOADER.put(res, new WeakReference<>(c));
            return c;
        }
    }

    private static ClassLoader runtimeClassLoader() {
        ClassLoader cl = GboardAdvancedVoiceRuntime.class.getClassLoader();
        if (cl == null) throw new IllegalStateException("Advanced Voice runtime has no ClassLoader");
        return cl;
    }

    private static void logInfo(String msg) {
        if (INFO_LOG_COUNT.getAndIncrement() < 30) try { Log.i(TAG, LOG_PREFIX + msg); } catch (Throwable ignored) {}
    }

    private static void logError(String msg, Throwable t) {
        if (ERROR_LOG_COUNT.getAndIncrement() < 8) try { Log.w(TAG, LOG_PREFIX + msg, t); } catch (Throwable ignored) {}
    }

    private static final class Handles {
        final Field nativeField, orationConfigField, defaultConfigField, disableAdvField, mddScopeField;
        final Method nativeMethod, mddLaunchMethod;
        final Constructor<?> mddRequestCtor;

        Handles(ClassLoader cl) throws Exception {
            nativeField = f(c(cl, "scn"), "b"); nativeMethod = m(c(cl, "vpu"), "iM");
            Class<?> orCls = c(cl, "enl"), cfgCls = c(cl, "enf");
            orationConfigField = f(orCls, "c");
            if (!cfgCls.isAssignableFrom(orationConfigField.getType())) throw new NoSuchFieldException("enl.c is not enf configuration data");
            defaultConfigField = f(cfgCls, "a");
            if (!Modifier.isStatic(defaultConfigField.getModifiers()) || defaultConfigField.getType() != cfgCls) throw new NoSuchFieldException("enf.a is not the static enf default");
            if ((disableAdvField = f(cfgCls, "H")).getType() != boolean.class) throw new NoSuchFieldException("enf.H is not boolean");
            Class<?> prov = c(cl, "rtu"), scope = c(cl, "absf");
            mddScopeField = f(prov, "d");
            if (!scope.isAssignableFrom(mddScopeField.getType())) throw new NoSuchFieldException("rtu.d is not an absf scope");
            (mddRequestCtor = c(cl, "rtt").getDeclaredConstructor(prov, Locale.class, c(cl, "ablu"))).setAccessible(true);
            mddLaunchMethod = m(c(cl, "absj"), "L", scope, c(cl, "absg"), c(cl, "abnt"), int.class);
        }

        private static Class<?> c(ClassLoader cl, String n) throws ClassNotFoundException {
            Class<?> cls = GboardReflect.classOrNull(n, cl); if (cls == null) throw new ClassNotFoundException(n); return cls;
        }
        private static Field f(Class<?> cls, String n) throws NoSuchFieldException {
            Field fld = GboardReflect.findField(cls, n); if (fld == null) throw new NoSuchFieldException(n); return fld;
        }
        private static Method m(Class<?> cls, String n, Class<?>... p) throws NoSuchMethodException {
            Method mth = GboardReflect.findMethod(cls, n, p); if (mth == null) throw new NoSuchMethodException(n); return mth;
        }
    }

    public static boolean shouldCheckNative(boolean stock) { return !stock && GboardAdvancedVoiceRuntimeSettings.isEnabled(); }
    public static boolean claimMddRequest() { return GboardAdvancedVoiceRuntimeSettings.isZhTwPunctuationInterventionEnabled() && MDD_REQUESTED.compareAndSet(false, true); }
    public static void resetMddRequest() { MDD_REQUESTED.set(false); }
    public static boolean formatterGate(Locale loc, boolean cfgDisabled, boolean stockDisabled) {
        return GboardAdvancedVoiceRuntimeSettings.isZhTwPunctuationInterventionEnabled()
                ? Boolean.TRUE.equals(GboardAdvancedVoicePolicy.maybeEnableExactZhTwFormatter(loc, cfgDisabled, Boolean.valueOf(stockDisabled)))
                : stockDisabled;
    }
}
