package dev.jason.gboardpatches.extension.ocr;

import android.content.Context;
import android.os.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import static dev.jason.gboardpatches.extension.ocr.GboardOcrRuntime.*;

final class GboardOcrModuleInstaller {
    interface Callback { void onSuccess(); void onFailure(Throwable failure); }
    interface AvailabilityCallback { void onResult(boolean installed); void onFailure(Throwable failure); }
    interface TaskCompletion { void onComplete(Object task) throws Throwable; }

    private GboardOcrModuleInstaller() {}

    static void request(Context ctx, GboardOcrEngine engine, Callback cb) {
        if (ctx == null || engine == null || cb == null) {
            if (cb != null) notifyOnMain(() -> cb.onFailure(new IllegalArgumentException("Missing OCR module install argument")));
            return;
        }
        try {
            ClassLoader cl = requireClassLoader();
            List<Object> apis = createOptionalApis(engine, cl);
            Object client = createClient(ctx, cl);
            Class<?> statusCls = reqClass("lmw", cl);
            AtomicBoolean done = new AtomicBoolean();
            Object listener = newArgAProxy(cl, statusCls, s -> handleStatus(client, s, done, cb), false);
            Object req = newObj(reqClass("srk", cl), new Class<?>[]{List.class, statusCls}, apis, listener);
            Object task = reqMethod(reqClass("lnn", cl), "c", req.getClass()).invoke(client, req);
            if (task == null) throw new IllegalStateException("ModuleInstall returned no task");
            attachTaskCompletion(task, ct -> {
                try {
                    if (!Boolean.TRUE.equals(GboardReflect.invoke(ct, "g"))) {
                        finishInstall(client, listener, done, () -> cb.onFailure(taskFailureOrDefault(ct, "OCR module install request failed")));
                        return;
                    }
                    Object resp = GboardReflect.invoke(ct, "e");
                    if ((int) readField(resp, "a") == 0 || (boolean) readField(resp, "b")) finishInstall(client, listener, done, cb::onSuccess);
                } catch (Throwable f) { finishInstall(client, listener, done, () -> cb.onFailure(unwrap(f))); }
            });
        } catch (Throwable f) { notifyOnMain(() -> cb.onFailure(unwrap(f))); }
    }

    static void checkAvailability(Context ctx, GboardOcrEngine engine, AvailabilityCallback cb) {
        if (ctx == null || engine == null || cb == null) {
            if (cb != null) notifyOnMain(() -> cb.onFailure(new IllegalArgumentException("Missing OCR module availability argument")));
            return;
        }
        try {
            ClassLoader cl = requireClassLoader();
            List<Object> apis = createOptionalApis(engine, cl);
            Object client = createClient(ctx, cl), apiArr = Array.newInstance(reqClass("lhq", cl), apis.size());
            for (int i = 0; i < apis.size(); i++) Array.set(apiArr, i, apis.get(i));
            Object task = reqMethod(client.getClass(), "a", apiArr.getClass()).invoke(client, apiArr);
            if (task == null) { notifyOnMain(() -> cb.onResult(true)); return; }
            attachTaskCompletion(task, ct -> {
                try {
                    if (!Boolean.TRUE.equals(GboardReflect.invoke(ct, "g"))) {
                        notifyOnMain(() -> cb.onFailure(taskFailureOrDefault(ct, "OCR module availability request failed")));
                        return;
                    }
                    boolean installed = (boolean) readField(GboardReflect.invoke(ct, "e"), "a");
                    notifyOnMain(() -> cb.onResult(installed));
                } catch (Throwable f) { notifyOnMain(() -> cb.onFailure(unwrap(f))); }
            });
        } catch (Throwable f) { notifyOnMain(() -> cb.onFailure(unwrap(f))); }
    }

    private static ClassLoader requireClassLoader() {
        ClassLoader cl = GboardOcrModuleInstaller.class.getClassLoader();
        if (cl == null) throw new IllegalStateException("Gboard class loader unavailable");
        return cl;
    }

    private static List<Object> createOptionalApis(GboardOcrEngine engine, ClassLoader cl) throws Throwable {
        Object arr = buildModuleRequestArray(selectedOptionalModuleNames(engine), null, cl);
        if (arr == null || !arr.getClass().isArray() || Array.getLength(arr) == 0) throw new IllegalStateException("Could not build OCR module request array");
        return Collections.singletonList(newObj(reqClass("zmb", cl), new Class<?>[]{arr.getClass()}, arr));
    }

    private static Object createClient(Context ctx, ClassLoader cl) throws Throwable {
        Context app = ctx.getApplicationContext();
        return newObj(reqClass("lnn", cl), new Class<?>[]{Context.class}, app == null ? ctx : app);
    }

    private static void attachTaskCompletion(Object task, TaskCompletion completion) throws Throwable {
        ClassLoader cl = task.getClass().getClassLoader();
        registerCompletionListener(task, reqClass("med", cl != null ? cl : requireClassLoader()), completion);
    }

    static Method resolveCompletionRegistration(Class<?> taskCls, Class<?> listenerCls) throws NoSuchMethodException {
        if (taskCls == null || listenerCls == null || !listenerCls.isInterface()) throw new NoSuchMethodException("Expected task class and completion listener interface");
        Method m = taskCls.getMethod("l", listenerCls);
        if (m.getReturnType() != void.class || Modifier.isStatic(m.getModifiers()) || !Modifier.isPublic(m.getModifiers())) {
            throw new NoSuchMethodException("Expected public instance void task completion registration");
        }
        m.setAccessible(true);
        return m;
    }

    static void registerCompletionListener(Object task, Class<?> listenerCls, TaskCompletion completion) throws Throwable {
        ClassLoader cl = task.getClass().getClassLoader();
        resolveCompletionRegistration(task.getClass(), listenerCls).invoke(
                task, newArgAProxy(cl != null ? cl : requireClassLoader(), listenerCls, completion, true));
    }

    private static Object newArgAProxy(ClassLoader cl, Class<?> iface, TaskCompletion handler, boolean swallowErrors) {
        return Proxy.newProxyInstance(cl, new Class<?>[]{iface}, (proxy, m, args) -> {
            if (m.getDeclaringClass() == Object.class) return switch (m.getName()) {
                case "toString" -> "GboardOcrModuleInstallListener";
                case "hashCode" -> System.identityHashCode(proxy);
                case "equals" -> args != null && args.length == 1 && proxy == args[0];
                default -> null;
            };
            if ("a".equals(m.getName()) && args != null && args.length == 1) {
                try { handler.onComplete(args[0]); } catch (Throwable t) { if (!swallowErrors) throw t; }
            }
            return null;
        });
    }

    private static void handleStatus(Object client, Object status, AtomicBoolean done, Callback cb) {
        try {
            int state = (int) readField(status, "b"), err = (int) readField(status, "e");
            if (state == 4) finishInstall(client, null, done, cb::onSuccess);
            else if (state == 3 || state == 5) finishInstall(client, null, done, () -> cb.onFailure(
                    new IllegalStateException("OCR module download " + (state == 3 ? "canceled" : "failed") + " with error code " + err)));
        } catch (Throwable f) { finishInstall(client, null, done, () -> cb.onFailure(unwrap(f))); }
    }

    private static void finishInstall(Object client, Object listener, AtomicBoolean done, Runnable action) {
        if (!done.compareAndSet(false, true)) return;
        if (listener != null) try { reqMethod(client.getClass(), "b", listener.getClass().getInterfaces()[0]).invoke(client, listener); } catch (Throwable ignored) {}
        notifyOnMain(action);
    }

    private static Throwable taskFailureOrDefault(Object task, String fallback) {
        Object r = GboardReflect.invoke(task, "d");
        return r instanceof Throwable t ? t : new IllegalStateException(fallback);
    }

    @SuppressWarnings("unchecked")
    private static <T> T readField(Object target, String name) {
        try { Field f = target.getClass().getField(name); f.setAccessible(true); return (T) f.get(target); }
        catch (Throwable f) { throw new IllegalStateException("Could not read " + name, unwrap(f)); }
    }

    private static void notifyOnMain(Runnable r) {
        Looper main;
        try { main = Looper.getMainLooper(); } catch (Throwable ignored) { runSafely(r); return; }
        if (main == null || Looper.myLooper() == main) runSafely(r);
        else new Handler(main).post(() -> runSafely(r));
    }
    private static void runSafely(Runnable r) { try { r.run(); } catch (Throwable ignored) {} }
    private static Throwable unwrap(Throwable f) {
        while (f instanceof InvocationTargetException ite && ite.getCause() != null) f = ite.getCause();
        return f;
    }
}

interface GboardOcrModuleInstallRequester { void request(Context c, GboardOcrEngine e, GboardOcrModuleInstaller.Callback cb); }
interface GboardOcrModuleAvailabilityChecker { void check(Context c, GboardOcrEngine e, GboardOcrModuleInstaller.AvailabilityCallback cb); }
