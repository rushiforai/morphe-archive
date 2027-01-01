package io.github.slyakotdev.extension.tunein;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.ComponentCallbacks;
import android.content.Context;
import android.content.IntentFilter;
import android.util.DisplayMetrics;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Replaces the PairIP-virtualized TuneInApplication.onCreate() path on 43.0.1.
 * The app's real initialization is reconstructed from a trace of the original
 * (unmodified, Play-signed) APK and is driven through reflection so the
 * extension does not need compile-time references to obfuscated app classes.
 */
@SuppressWarnings({"unused", "unchecked"})
public final class TuneInBootstrap {
    private static final String TAG = "SlyakotTuneInBoot";

    private TuneInBootstrap() {
    }

    public static void beforeSuper(Context context) {
        try {
            ClassLoader cl = context.getClassLoader();
            Class<?> appClass = Class.forName("tunein.library.common.TuneInApplication", true, cl);
            Object qja = newInstance(cl, "qja", new Class<?>[]{appClass}, context);
            ((Application) context).registerActivityLifecycleCallbacks(
                    (Application.ActivityLifecycleCallbacks) qja);
        } catch (Throwable t) {
            Log.e(TAG, "beforeSuper failed", t);
            throw propagate(t);
        }
    }

    public static void afterSuper(Context context) {
        try {
            runAfterSuper(context);
        } catch (Throwable t) {
            Log.e(TAG, "afterSuper failed", t);
            throw propagate(t);
        }
    }

    private static void runAfterSuper(Context app) throws Exception {
        ClassLoader cl = app.getClassLoader();
        Class<?> appCls = load(cl, "tunein.library.common.TuneInApplication");
        Class<?> sq2Cls = load(cl, "sq2");

        // c57.onCreate() has already built the media service component nq2.
        Object nq2 = callStatic(cl, "d57", "a", new Class<?>[0]);

        // Build the app Dagger component exactly as the original onCreate did.
        Object tu6 = newInstance(cl, "tu6", new Class<?>[]{Object.class, byte.class}, app, (byte) 20);
        Object gub = newInstance(cl, "gub", new Class<?>[0]);
        Object hu4 = newInstance(cl, "hu4", new Class<?>[]{Object.class, byte.class}, gub, (byte) 11);
        Object yl5 = newInstance(cl, "yl5", new Class<?>[]{byte.class}, (byte) 25);
        Object ao3 = newInstance(cl, "ao3", new Class<?>[]{byte.class}, (byte) 27);
        Object ob9 = newInstance(cl, "ob9", new Class<?>[]{byte.class}, (byte) 20);
        Object sq2 = newInstance(cl, "sq2",
                new Class<?>[]{load(cl, "tu6"), load(cl, "yl5"), load(cl, "hu4"),
                        load(cl, "ao3"), load(cl, "ob9"), load(cl, "nq2")},
                tu6, yl5, hu4, ao3, ob9, nq2);

        // Global injector property: zo5.b = sq2
        Object zo5wp3 = getStaticField(cl, "zo5", "b");
        setField(zo5wp3, "b", sq2);
        // TuneInApplication.k
        setField(app, "k", sq2);

        // Populate the 50 e57/yk8 delegated providers (and the e57.G field).
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "P", "y42", new Class<?>[]{byte.class}, (byte) 18);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "yk8", "b", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 19);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "yk8", "c", "n83", new Class<?>[]{sq2Cls, appCls}, sq2, app);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "yk8", "d", "lo", new Class<?>[]{byte.class}, (byte) 23);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "yk8", "e", "y42", new Class<?>[]{byte.class}, (byte) 24);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "yk8", "g", "lo", new Class<?>[]{byte.class}, (byte) 24);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "yk8", "f", "zk8", new Class<?>[]{byte.class}, (byte) 0);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "yk8", "h", "y42", new Class<?>[]{byte.class}, (byte) 25);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "yk8", "i", "y42", new Class<?>[]{byte.class}, (byte) 26);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "yk8", "j", "y42", new Class<?>[]{byte.class}, (byte) 28);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "yk8", "k", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 20);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "b", "n83", new Class<?>[]{appCls, sq2Cls}, app, sq2);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "c", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 2);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "d", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 9);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "e", "y42", new Class<?>[]{byte.class}, (byte) 22);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "f", "y42", new Class<?>[]{byte.class}, (byte) 22);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "g", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 14);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "h", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 15);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "i", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 16);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "j", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 17);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "k", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 18);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "l", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 12);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "m", "y42", new Class<?>[]{byte.class}, (byte) 23);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "n", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 21);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "p", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 22);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "q", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 23);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "r", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 24);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "s", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 25);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "t", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 26);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "u", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 0);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "v", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 1);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "x", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 3);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "y", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 4);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "o", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 5);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "w", "y42", new Class<?>[]{byte.class}, (byte) 19);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "A", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 6);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "B", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 7);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "z", "an", new Class<?>[]{Object.class, byte.class}, sq2, (byte) 9);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "C", "lo", new Class<?>[]{byte.class}, (byte) 17);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "D", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 8);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "E", "y42", new Class<?>[]{byte.class}, (byte) 20);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "F", "y42", new Class<?>[]{byte.class}, (byte) 21);
        setStaticField(cl, "e57", "G", newInstance(cl, "lo", new Class<?>[]{byte.class}, (byte) 18));
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "H", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 10);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "I", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 11);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "J", "lo", new Class<?>[]{byte.class}, (byte) 19);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "K", "lo", new Class<?>[]{byte.class}, (byte) 20);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "L", "lo", new Class<?>[]{byte.class}, (byte) 21);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "M", "is",
                new Class<?>[]{Object.class, Object.class, byte.class}, app, sq2, (byte) 2);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "N", "lo", new Class<?>[]{byte.class}, (byte) 22);
        setDelegate(app, cl, sq2Cls, appCls, sq2, "e57", "O", "m83", new Class<?>[]{sq2Cls, byte.class}, sq2, (byte) 13);

        // Providers / fields from the rest of the original onCreate.
        callMethod(sq2, "c", new Class<?>[0]); // pb7 (x81), also fetched below
        Object kz2 = provider(cl, nq2, "h0");
        callStatic(cl, "aa1", "f", new Class<?>[]{Object.class}, kz2);
        provider(cl, sq2, "k"); // zv7
        setField(app, "a", provider(cl, sq2, "B0"));
        setField(app, "b", provider(cl, sq2, "t"));
        setField(app, "c", provider(cl, sq2, "C0"));
        setField(app, "d", provider(cl, sq2, "x"));
        Object m09 = provider(cl, sq2, "d");
        callMethod(m09, "g", new Class<?>[0]);
        Object uu7 = newInstance(cl, "uu7", new Class<?>[]{appCls, load(cl, "m09")}, app, m09);
        setField(app, "e", uu7);
        Object s00 = provider(cl, nq2, "t");
        callStatic(cl, "aa1", "f", new Class<?>[]{Object.class}, s00);
        setField(app, "f", s00);
        Object x81 = provider(cl, nq2, "f");
        callStatic(cl, "aa1", "f", new Class<?>[]{Object.class}, x81);
        setField(app, "g", x81);
        setField(app, "h", provider(cl, sq2, "D0"));
        Object n38 = newInstance(cl, "n38", new Class<?>[]{byte.class}, (byte) 0);
        setField(app, "i", n38);

        // Image loader configuration (ex1) and analytics hook.
        Context appContext = (Context) callMethod(app, "getApplicationContext", new Class<?>[0]);
        int color = (Integer) callMethod(app, "getColor", new Class<?>[]{int.class}, 2131099891);
        setStaticField(cl, "ex1", "b", appContext);
        setStaticField(cl, "ex1", "c", color);
        setStaticField(cl, "ex1", "d", newInstance(cl, "zr1", new Class<?>[]{int.class}, color));
        setStaticField(cl, "ex1", "e", newInstance(cl, "tk9", new Class<?>[]{int.class}, color));

        callStatic(cl, "h52", "b", new Class<?>[]{Context.class, boolean.class}, app, true);

        // NetworkRequestExecutor (qq7) and the activity lifecycle tracker (lm1).
        Object tc0 = newInstance(cl, "tc0", new Class<?>[0]);
        setField(tc0, "b", app);
        newInstance(cl, "y89", new Class<?>[]{load(cl, "smb"), int.class}, null, 7);
        Object qq7 = newInstance(cl, "qq7",
                new Class<?>[]{appCls, load(cl, "pb7"), load(cl, "tc0")}, app, x81, tc0);
        setStaticField(cl, "qq7", "f", qq7);

        Object lm1 = newInstance(cl, "lm1", new Class<?>[]{appCls}, app);
        getStaticField(cl, "kr1", "h");
        Object kr1 = callStatic(cl, "va7", "f", new Class<?>[0]);
        Object bxa = getField(lm1, "e");
        Object km1 = callMethod(bxa, "getValue", new Class<?>[0]);
        callHelper(cl, "d$pvryooJi", kr1, km1, app);
        ((Application) app).registerActivityLifecycleCallbacks((Application.ActivityLifecycleCallbacks) lm1);

        // Lifecycle observer registry (i96): esa and the remaining listeners.
        Object ku8 = getStaticField(cl, "ku8", "i");
        Object i96 = getField(ku8, "f");
        Object esa = newInstance(cl, "esa", new Class<?>[]{appCls}, app);
        callHelper(cl, "a$cul7h8JI", i96, esa);

        // PubMatic / consent constant used by the original onCreate.
        Object sb8b = getStaticField(cl, "sb8", "b");
        getField(sb8b, "a");
        String pubmatic = (String) getStaticField(cl,
                "com.pubmatic.sdk.common.taskhandler.oQPd.gASIA", "RrTPWtbNGCkt");
        setStaticField(cl, "sb8", "a", pubmatic);

        // Playback state singleton (ta0).
        Object ta0 = newInstance(cl, "ta0", new Class<?>[]{Context.class}, appContext);
        setStaticField(cl, "ta0", "n", ta0);

        // UI/app lifecycle callbacks.
        Object au5 = newInstance(cl, "au5", new Class<?>[]{load(cl, "pb7")}, x81);
        ((Application) app).registerActivityLifecycleCallbacks((Application.ActivityLifecycleCallbacks) au5);

        Object i76 = callMethod(sq2, "g", new Class<?>[0]);
        Object hm0 = newInstance(cl, "hm0", new Class<?>[]{load(cl, "i76")}, i76);
        Object n41a = newInstance(cl, "n41", new Class<?>[]{byte.class}, (byte) 14);
        Object n41b = newInstance(cl, "n41", new Class<?>[]{byte.class}, (byte) 15);
        Object nl0 = newInstance(cl, "nl0",
                new Class<?>[]{load(cl, "hm0"), load(cl, "n41"), load(cl, "n41")}, hm0, n41a, n41b);
        Object u00 = newInstance(cl, "u00",
                new Class<?>[]{appCls, load(cl, "pb7")}, app, x81);
        setField(nl0, "b", u00);
        ((Application) app).registerComponentCallbacks((ComponentCallbacks) nl0);
        ((Application) app).registerActivityLifecycleCallbacks((Application.ActivityLifecycleCallbacks) nl0);
        callHelper(cl, "a$fJL50m6A", i96, nl0);

        Object ka3 = newInstance(cl, "ka3", new Class<?>[]{Context.class}, app);
        String ka3a = (String) getField(ka3, "a");
        String sb8a = (String) getStaticField(cl, "sb8", "a");
        String ivbe = (String) callStatic(cl, "ivb", "e", new Class<?>[0]);
        String oem = (String) callStatic(cl, "tunein.oem.Info", "a", new Class<?>[]{appCls}, app);
        callStatic(cl, "nj9", "G",
                new Class<?>[]{String.class, String.class, String.class, String.class},
                ka3a, sb8a, ivbe, oem);

        DisplayMetrics dm = new DisplayMetrics();
        Object wm = callMethod(app, "getSystemService", new Class<?>[]{String.class}, "window");
        Object display = callMethod(wm, "getDefaultDisplay", new Class<?>[0]);
        callMethod(display, "getMetrics", new Class<?>[]{DisplayMetrics.class}, dm);
        setStaticField(cl, "h72", "f", dm.widthPixels);
        setStaticField(cl, "h72", "g", dm.heightPixels);

        Object s00Obj = getField(app, "f");
        Object r00 = getField(s00Obj, "c");
        ((Application) app).registerActivityLifecycleCallbacks((Application.ActivityLifecycleCallbacks) r00);
        callHelper(cl, "a$5IH3u7RX", i96, s00Obj);

        Object hu4Instance = getStaticField(cl, "hu4", "d");
        setField(hu4Instance, "b", getField(app, "d"));
        Object bn = newInstance(cl, "bn", new Class<?>[]{Object.class, byte.class}, app, (byte) 18);
        Object fb = getField(app, "b");
        setField(fb, "d", bn);

        // Launch the two application-scope coroutines.
        Object appScope = getField(app, "j");
        Class<?> hg2c = load(cl, "hg2");
        Class<?> vf2c = load(cl, "vf2");
        Class<?> kg2c = load(cl, "kg2");
        Class<?> wo4c = load(cl, "wo4");
        Class<?> ke2c = load(cl, "ke2");
        Object kgb0 = newInstance(cl, "kgb",
                new Class<?>[]{appCls, ke2c, byte.class}, app, null, (byte) 0);
        callStatic(cl, "h72", "I",
                new Class<?>[]{hg2c, vf2c, kg2c, wo4c, int.class},
                appScope, null, null, kgb0, 3);
        callStatic(cl, "sg", "c", new Class<?>[0]);

        // Internal broadcast receiver (n38).
        IntentFilter filter = new IntentFilter();
        for (String action : new String[]{"C0001", "C0002", "C0003", "C0004", "C0005"}) {
            filter.addAction(action);
        }
        callStatic(cl, "de2", "q",
                new Class<?>[]{Context.class, BroadcastReceiver.class, IntentFilter.class, String.class, int.class},
                app, n38, filter, null, 4);

        Object uu7Obj = getField(app, "e");
        callHelper(cl, "a$qbUROzRB", i96, uu7Obj);
        callStatic(cl, "n3b", "a", new Class<?>[]{Context.class}, app);

        Object w77 = provider(cl, nq2, "b0");
        Object dd9 = getField(w77, "b");
        Object f01 = getField(dd9, "k");
        Object kprops = getStaticField(cl, "dd9", "z");
        Object kp = java.lang.reflect.Array.get(kprops, 0);
        callHelper(cl, "a$XqO837cT", f01, dd9, kp);

        Class<?> audioManagerClass = load(cl, "android.media.AudioManager");
        Object audioManager = callMethod(app, "getSystemService",
                new Class<?>[]{Class.class}, audioManagerClass);
        Object ry = newInstance(cl, "ry", new Class<?>[]{audioManagerClass}, audioManager);
        callHelper(cl, "E$Gqsm7sqk", ry);

        Object rmb = provider(cl, nq2, "c0");
        callHelper(cl, "a$a60bPG9e", rmb);
        Object qmb = provider(cl, nq2, "d0");
        callHelper(cl, "a$Y3ynZJcE", qmb);

        Object jw = getStaticField(cl, "itb", "e");
        Object itb = callHelper(cl, "a$nwgi0zfm", jw, app);
        callHelper(cl, "getClass$8C4oITlu", itb);
        setStaticField(cl, "hhf", "i", itb);

        Object kgb1 = newInstance(cl, "kgb",
                new Class<?>[]{appCls, ke2c, byte.class}, app, null, (byte) 1);
        callStatic(cl, "h72", "I",
                new Class<?>[]{hg2c, vf2c, kg2c, wo4c, int.class},
                appScope, null, null, kgb1, 3);

        Log.i(TAG, "TuneInApplication initialization complete");
    }

    private static Object callHelper(ClassLoader cl, String name, Object... args) throws Exception {
        Class<?> c = load(cl, "tunein.library.common.TuneInApplication");
        for (Method m : c.getDeclaredMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == args.length) {
                m.setAccessible(true);
                try {
                    return m.invoke(null, args);
                } catch (InvocationTargetException e) {
                    throw unwrap(e);
                }
            }
        }
        throw new NoSuchMethodException("TuneInApplication." + name + "/" + args.length);
    }

    private static void setDelegate(Context app, ClassLoader cl, Class<?> sq2Cls, Class<?> appCls,
                                    Object sq2, String fieldOwner, String fieldName,
                                    String lambdaClass, Class<?>[] paramTypes, Object... args) throws Exception {
        Object l5 = getStaticField(cl, fieldOwner, fieldName);
        Object lambda = newInstance(cl, lambdaClass, paramTypes, resolveArgs(args, sq2, app));
        setField(l5, "a", lambda);
    }

    private static Object[] resolveArgs(Object[] args, Object sq2, Object app) {
        return args;
    }

    private static Object provider(ClassLoader cl, Object owner, String fieldName) throws Exception {
        Object provider = getField(owner, fieldName);
        return callMethod(provider, "get", new Class<?>[0]);
    }

    static Class<?> load(ClassLoader cl, String name) throws ClassNotFoundException {
        return Class.forName(name, true, cl);
    }

    static Object newInstance(ClassLoader cl, String name, Class<?>[] paramTypes, Object... args) throws Exception {
        Class<?> c = load(cl, name);
        Constructor<?> ctor = c.getDeclaredConstructor(paramTypes);
        ctor.setAccessible(true);
        try {
            return ctor.newInstance(args);
        } catch (InvocationTargetException e) {
            throw unwrap(e);
        }
    }

    static Object callStatic(ClassLoader cl, String clsName, String method, Class<?>[] paramTypes, Object... args) throws Exception {
        return callMethod(load(cl, clsName), null, method, paramTypes, args);
    }

    static Object callMethod(Object target, String method, Class<?>[] paramTypes, Object... args) throws Exception {
        return callMethod(target.getClass(), target, method, paramTypes, args);
    }

    private static Object callMethod(Class<?> start, Object target, String method, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = findMethod(start, method, paramTypes);
        if (m == null) {
            throw new NoSuchMethodException(start.getName() + "." + method + " " + java.util.Arrays.toString(paramTypes));
        }
        m.setAccessible(true);
        try {
            return m.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw unwrap(e);
        }
    }

    private static Method findMethod(Class<?> start, String name, Class<?>[] paramTypes) {
        Class<?> c = start;
        while (c != null) {
            try {
                return c.getDeclaredMethod(name, paramTypes);
            } catch (NoSuchMethodException ignored) {
            }
            c = c.getSuperclass();
        }
        return null;
    }

    static Object getStaticField(ClassLoader cl, String clsName, String field) throws Exception {
        return getField(load(cl, clsName), null, field);
    }

    static void setStaticField(ClassLoader cl, String clsName, String field, Object value) throws Exception {
        setField(load(cl, clsName), null, field, value);
    }

    static Object getField(Object target, String field) throws Exception {
        return getField(target.getClass(), target, field);
    }

    static void setField(Object target, String field, Object value) throws Exception {
        setField(target.getClass(), target, field, value);
    }

    private static Object getField(Class<?> start, Object target, String field) throws Exception {
        Field f = findField(start, field);
        if (f == null) throw new NoSuchFieldException(start.getName() + "." + field);
        f.setAccessible(true);
        return f.get(target);
    }

    private static void setField(Class<?> start, Object target, String field, Object value) throws Exception {
        Field f = findField(start, field);
        if (f == null) throw new NoSuchFieldException(start.getName() + "." + field);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Field findField(Class<?> start, String name) {
        Class<?> c = start;
        while (c != null) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
            }
            c = c.getSuperclass();
        }
        return null;
    }

    private static Exception unwrap(InvocationTargetException e) {
        Throwable cause = e.getCause();
        if (cause instanceof Exception) return (Exception) cause;
        if (cause instanceof Error) throw (Error) cause;
        return new RuntimeException(cause);
    }

    private static RuntimeException propagate(Throwable t) {
        if (t instanceof RuntimeException) return (RuntimeException) t;
        if (t instanceof Error) throw (Error) t;
        return new RuntimeException(t);
    }
}
