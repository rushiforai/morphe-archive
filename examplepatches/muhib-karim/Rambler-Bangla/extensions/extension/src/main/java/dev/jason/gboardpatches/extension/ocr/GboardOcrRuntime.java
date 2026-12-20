package dev.jason.gboardpatches.extension.ocr;

import android.app.Application;
import android.content.Context;
import android.os.*;
import android.util.Log;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import dev.jason.gboardpatches.extension.core.GboardReflect;

@SuppressWarnings("unused")
public final class GboardOcrRuntime {
    private static final String TAG = "GboardPatches", THIN_CREATOR = "com.google.android.gms.vision.text.mlkit.TextRecognizerCreator";
    private static final AtomicInteger FAILURE_LOG_COUNT = new AtomicInteger();
    private static volatile Context applicationContext;
    private static volatile GboardOcrEngine engineOverrideForTests;
    private static volatile Boolean thickAvailabilityOverrideForTests;

    private GboardOcrRuntime() {}

    public static Object applyFlagValue(String flag, Object stock) {
        try {
            if (("enable_ocr".equals(flag) || "config_ocr".equals(flag)) && stock instanceof Boolean) return Boolean.TRUE;
            if ("enabled_ocr_language_tags".equals(flag) && stock instanceof String) return "*";
        } catch (Throwable f) { logFailure("failed to apply OCR flag value", f); }
        return stock;
    }

    public static String applyConfigLabel(String s) { return nonNull(selectedEngine().getConfigLabel(), s); }
    public static String applyLanguageHint(String s) { return nonNull(selectedEngine().getLanguageHint(), s); }
    public static String applyOptionalModuleName(String s) { return nonNull(selectedEngine().getOptionalModuleName(), s); }

    public static String applyLoggingLibrary(String s) {
        try { return selectedEngine().getLoggingLibraryName(isSelectedThickClientAvailable()); }
        catch (Throwable f) { logFailure("failed to select OCR logging library", f); return s; }
    }
    public static String applyModuleId(String s) {
        try { return selectedEngine().getModuleId(isSelectedThickClientAvailable()); }
        catch (Throwable f) { logFailure("failed to select OCR module id", f); return s; }
    }
    public static boolean applyModuleAvailability(boolean s) {
        try { return isSelectedThickClientAvailable(); }
        catch (Throwable f) { logFailure("failed to resolve OCR module availability", f); return s; }
    }

    public static Object applyOptionalModuleRequest(Object stock) {
        try {
            GboardOcrEngine e = selectedEngine();
            if (!e.usesPayloadAwareThinInit() || (stock instanceof Object[] a && a.length == 0)) return stock;
            String[] names = selectedOptionalModuleNames(e);
            return requestArrayMatches(stock, names) ? stock : buildModuleRequestArray(names, stock, GboardOcrRuntime.class.getClassLoader());
        } catch (Throwable f) { logFailure("failed to build OCR optional module request", f); return stock; }
    }

    public static void afterThinInit(Object delegate) {
        try { if (delegate != null && delegate.getClass().getClassLoader() != null) replaceThinRecognizerIfNeeded(delegate); }
        catch (Throwable f) { logFailure("failed to replace OCR thin recognizer", f); }
    }

    static GboardOcrEngine selectedEngine() {
        if (engineOverrideForTests != null) return engineOverrideForTests;
        try { Context ctx = resolveContext(); return ctx == null ? GboardOcrEngine.LATIN : GboardOcrSettings.readEngine(ctx); }
        catch (Throwable f) { logFailure("failed to read OCR engine setting", f); return GboardOcrEngine.LATIN; }
    }

    static String[] selectedOptionalModuleNames(GboardOcrEngine e) {
        if (!e.usesPayloadAwareThinInit()) return e.getRequestFeatureNames();
        Set<String> names = new LinkedHashSet<>();
        names.add("vision.ocr");
        names.addAll(Arrays.asList(e.getRequestFeatureNames()));
        return names.toArray(new String[0]);
    }

    static Object buildModuleRequestArray(String[] names, Object cur, ClassLoader fallbackCl) throws Throwable {
        Class<?> comp = resolveComponentType(cur, fallbackCl);
        if (comp == null) return cur;
        Constructor<?> ctor = comp.getDeclaredConstructor(String.class, int.class, long.class, boolean.class);
        ctor.setAccessible(true);
        Object arr = Array.newInstance(comp, names.length);
        for (int i = 0; i < names.length; i++) Array.set(arr, i, ctor.newInstance(names[i], -1, 1L, Boolean.FALSE));
        return arr;
    }

    static boolean requestArrayMatches(Object res, String[] exp) {
        if (!(res instanceof Object[] reqs) || reqs.length != exp.length) return false;
        for (int i = 0; i < reqs.length; i++) if (!exp[i].equals(GboardReflect.getField(reqs[i], "a"))) return false;
        return true;
    }

    static boolean shouldUsePayloadAwareThinCreator(Object cfg) {
        GboardOcrEngine e = selectedEngine();
        return cfg != null && e.usesPayloadAwareThinInit() && e.getLanguageHint().equals(GboardReflect.invoke(cfg, "c"))
                && e.getThinModuleId().equals(GboardReflect.invoke(cfg, "f")) && !Boolean.TRUE.equals(GboardReflect.invoke(cfg, "g"));
    }

    static ThinPayloadSpec buildSelectedThinPayloadSpec() {
        GboardOcrEngine e = selectedEngine();
        return new ThinPayloadSpec(e.getConfigLabel(), e.getOptionalModuleName(), true, e.getLanguageOption(), e.getLanguageHint());
    }

    static boolean replaceThinRecognizerIfNeeded(Object receiver) throws Throwable {
        if (!shouldUsePayloadAwareThinCreator(GboardReflect.getField(receiver, "b"))) return false;
        if (!(GboardReflect.getField(receiver, "a") instanceof Context ctx)) return false;
        Object rec = createPayloadAwareThinRecognizer(receiver.getClass().getClassLoader(), ctx, buildSelectedThinPayloadSpec(), selectedEngine().getThinModuleId());
        if (rec == null) return false;
        Field rf = GboardReflect.findField(receiver.getClass(), "f");
        if (rf == null) { releaseRecognizerBestEffort(rec); return false; }
        try {
            if (rf.get(receiver) != null) GboardReflect.invoke(receiver, "b");
            rf.set(receiver, rec);
            return true;
        } catch (Throwable f) { releaseRecognizerBestEffort(rec); throw f; }
    }

    private static String nonNull(String v, String def) { return v == null ? def : v; }

    private static boolean isSelectedThickClientAvailable() throws Throwable {
        if (thickAvailabilityOverrideForTests != null) return thickAvailabilityOverrideForTests;
        ClassLoader cl = GboardOcrRuntime.class.getClassLoader();
        if (cl == null) return false;
        Object mlCtx = GboardReflect.invoke(reqMethod(reqClass("zlw", cl), "b").invoke(null), "a");
        if (!(mlCtx instanceof Context ctx)) return false;
        String id = selectedEngine().getThickModuleId();
        Object av = id == null ? null : reqMethod(reqClass("lpv", cl), "a", Context.class, String.class).invoke(null, ctx, id);
        return av instanceof Number n && n.intValue() > 0;
    }

    private static Object createPayloadAwareThinRecognizer(ClassLoader cl, Context ctx, ThinPayloadSpec spec, String moduleId) throws Throwable {
        if (cl == null || ctx == null || spec == null || moduleId == null) return null;
        Class<?> lpv = reqClass("lpv", cl), emv = reqClass("emv", cl);
        Object loader = reqMethod(lpv, "d", Context.class, reqClass("lpu", cl), String.class).invoke(null, ctx, reqField(lpv, "b").get(null), moduleId);
        IBinder cb = loader == null ? null : (IBinder) GboardReflect.invokeWith(loader, "c", new Class<?>[]{String.class}, THIN_CREATOR);
        if (cb == null) return null;
        Object creator = newObj(reqClass("aaic", cl), new Class<?>[]{IBinder.class}, cb);
        Object payload = newObj(reqClass("aaih", cl), new Class<?>[]{String.class, String.class, String.class, boolean.class, int.class, String.class, boolean.class},
                spec.configLabel, spec.optionalModule, null, spec.enableOptionalModule, spec.languageOption, spec.languageHint, false);
        Parcel req = (Parcel) GboardReflect.invoke(creator, "a");
        reqMethod(emv, "d", Parcel.class, IInterface.class).invoke(null, req, newObj(reqClass("lpi", cl), new Class<?>[]{Object.class}, ctx));
        reqMethod(emv, "c", Parcel.class, Parcelable.class).invoke(null, req, payload);
        Parcel reply = (Parcel) GboardReflect.invokeWith(creator, "z", new Class<?>[]{int.class, Parcel.class}, 2, req);
        try {
            IBinder b = reply.readStrongBinder();
            return b == null ? null : newObj(reqClass("aaib", cl), new Class<?>[]{IBinder.class}, b);
        } finally { reply.recycle(); }
    }

    private static void releaseRecognizerBestEffort(Object rec) {
        try {
            Parcel req = (Parcel) GboardReflect.invoke(rec, "a");
            if (req != null) GboardReflect.invokeWith(rec, "C", new Class<?>[]{int.class, Parcel.class}, 2, req);
        } catch (Throwable ignored) {}
    }

    private static Class<?> resolveComponentType(Object cur, ClassLoader fallbackCl) throws ClassNotFoundException {
        if (cur instanceof Object[] reqs) {
            Class<?> c = cur.getClass().getComponentType();
            if (c != null && c != Object.class) return c;
            if (reqs.length > 0 && reqs[0] != null) return reqs[0].getClass();
        }
        return fallbackCl == null ? null : reqClass("lfy", fallbackCl);
    }

    static Class<?> reqClass(String n, ClassLoader cl) throws ClassNotFoundException {
        Class<?> c = GboardReflect.classOrNull(n, cl); if (c == null) throw new ClassNotFoundException(n); return c;
    }
    static Method reqMethod(Class<?> cls, String n, Class<?>... p) throws NoSuchMethodException {
        Method m = GboardReflect.findMethod(cls, n, p); if (m == null) throw new NoSuchMethodException(n); return m;
    }
    static Field reqField(Class<?> cls, String n) throws NoSuchFieldException {
        Field f = GboardReflect.findField(cls, n); if (f == null) throw new NoSuchFieldException(n); return f;
    }
    static Object newObj(Class<?> cls, Class<?>[] p, Object... args) throws Throwable {
        Constructor<?> c = cls.getDeclaredConstructor(p); c.setAccessible(true); return c.newInstance(args);
    }

    private static Context resolveContext() {
        if (applicationContext != null) return applicationContext;
        Context ctx = appFrom("android.app.ActivityThread", "currentApplication");
        if (ctx == null) ctx = appFrom("android.app.AppGlobals", "getInitialApplication");
        return ctx == null ? null : (applicationContext = ctx);
    }

    private static Context appFrom(String cls, String method) {
        try {
            Method m = GboardReflect.findMethod(GboardReflect.classOrNull(cls, null), method);
            Object v = m == null ? null : m.invoke(null);
            if (!(v instanceof Application app)) return null;
            Context c = app.getApplicationContext();
            return c == null ? app : c;
        } catch (Throwable f) { logFailure("failed to resolve application context", f); return null; }
    }

    private static void logFailure(String msg, Throwable f) {
        if (FAILURE_LOG_COUNT.getAndIncrement() < 8) try { Log.w(TAG, "[gboard-ocr] " + msg, f); } catch (Throwable ignored) {}
    }

    static void setEngineOverrideForTests(GboardOcrEngine e) { engineOverrideForTests = e; }
    static void setThickAvailabilityOverrideForTests(Boolean a) { thickAvailabilityOverrideForTests = a; }
    static void resetForTests() { engineOverrideForTests = null; thickAvailabilityOverrideForTests = null; applicationContext = null; FAILURE_LOG_COUNT.set(0); }

    static final class ThinPayloadSpec {
        final String configLabel, optionalModule, languageHint;
        final boolean enableOptionalModule;
        final int languageOption;
        ThinPayloadSpec(String cl, String om, boolean en, int lo, String lh) {
            this.configLabel = cl; this.optionalModule = om; this.enableOptionalModule = en; this.languageOption = lo; this.languageHint = lh;
        }
    }
}
