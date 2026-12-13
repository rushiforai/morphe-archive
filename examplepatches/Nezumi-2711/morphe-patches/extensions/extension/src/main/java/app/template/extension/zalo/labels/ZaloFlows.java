package app.template.extension.zalo.labels;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/**
 * Runs one of Zalo's request flows (a {@code callbackFlow} body such as the label requests {@code y8} and
 * {@code aj1}) and waits for its first result, from a plain thread.
 *
 * <p>Zalo 26.12.01 names: {@code FlowKt.d(x6b)} is {@code callbackFlow} (x6b = kotlin Function2, which
 * the request classes implement), {@code FlowKt.D(Flow, CoroutineScope)} is {@code launchIn},
 * {@code CoroutineScopeKt.a(bf6)} makes a scope from a context ({@code DefaultIoScheduler.c} = IO) and
 * {@code CoroutineScopeKt.b(scope, CancellationException)} cancels it. {@code launchIn} collects with
 * {@code Flow.g(FlowCollector, Continuation)}, so a {@link Proxy} Flow wraps the real one and hands it
 * a {@link Proxy} FlowCollector ({@code FlowCollector.b(Object, Continuation)}) instead: it sees every
 * item, the real flow keeps running on Zalo's own continuation, and the collector returns
 * {@code kotlin.Unit} ({@code ytr.a}) so nothing ever suspends. Items: {@code x5m} loading,
 * {@code z5m} success (value in field a), {@code v5m} failure (Exception in field a). The first
 * terminal item wins; the scope is cancelled afterwards because the producer waits in awaitClose.
 */
final class ZaloFlows {
    private ZaloFlows() { }

    private static final String TAG = "ZaloFlows";
    private static final Patch PATCH = Patch.CONVERSATION_LABELS;

    /** The first terminal item of a flow, or why there was none. */
    static final class Outcome {
        final boolean success;
        final Object value;
        final String error;

        Outcome(boolean success, Object value, String error) {
            this.success = success;
            this.value = value;
            this.error = error;
        }
    }

    /** Runs {@code producer} (an x6b callbackFlow body) and waits up to {@code timeoutMs} for success or failure. */
    static Outcome run(Object producer, long timeoutMs) {
        Object scope = null;
        try {
            ClassLoader loader = Class.forName("x6b").getClassLoader();
            Class<?> flowClass = Class.forName("kotlinx.coroutines.flow.Flow");
            Class<?> collectorClass = Class.forName("kotlinx.coroutines.flow.FlowCollector");
            Class<?> successClass = Class.forName("z5m");
            Class<?> failureClass = Class.forName("v5m");
            Object unit = Class.forName("ytr").getField("a").get(null);
            Object flow = Class.forName("kotlinx.coroutines.flow.FlowKt")
                .getMethod("d", Class.forName("x6b")).invoke(null, producer);

            AtomicReference<Outcome> first = new AtomicReference<>();
            CountDownLatch done = new CountDownLatch(1);
            Object collector = Proxy.newProxyInstance(loader, new Class<?>[] { collectorClass }, (proxy, method, args) -> {
                if (method.getDeclaringClass() == Object.class) return objectMethod(proxy, method, args);
                Object item = args[0];
                Outcome outcome = null;
                if (successClass.isInstance(item)) {
                    outcome = new Outcome(true, successClass.getField("a").get(item), null);
                } else if (failureClass.isInstance(item)) {
                    Object failure = failureClass.getField("a").get(item);
                    outcome = new Outcome(false, null, failure instanceof Throwable ? String.valueOf(((Throwable) failure).getMessage()) : "failure");
                }
                if (outcome != null && first.compareAndSet(null, outcome)) done.countDown();
                return unit;
            });
            Object watched = Proxy.newProxyInstance(loader, new Class<?>[] { flowClass }, (proxy, method, args) -> {
                if (method.getDeclaringClass() == Object.class) return objectMethod(proxy, method, args);
                try {
                    return method.invoke(flow, collector, args[1]);
                } catch (InvocationTargetException failure) {
                    throw failure.getCause() != null ? failure.getCause() : failure;
                }
            });

            scope = newScope();
            launchIn(watched, scope);
            if (!done.await(timeoutMs, TimeUnit.MILLISECONDS)) return new Outcome(false, null, "timeout");
            return first.get();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return new Outcome(false, null, "interrupted");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.w(PATCH, TAG, "flow could not be run", failure);
            return new Outcome(false, null, "unavailable");
        } finally {
            cancel(scope);
        }
    }

    private static Object objectMethod(Object proxy, Method method, Object[] args) {
        switch (method.getName()) {
            case "equals": return proxy == args[0];
            case "hashCode": return System.identityHashCode(proxy);
            default: return "ZaloFlows proxy";
        }
    }

    /** CoroutineScopeKt.a(DefaultIoScheduler.c): a scope on the IO dispatcher with its own Job. */
    private static Object newScope() throws ReflectiveOperationException {
        Object io = Class.forName("kotlinx.coroutines.scheduling.DefaultIoScheduler").getField("c").get(null);
        Class<?> scopeClass = Class.forName("kotlinx.coroutines.CoroutineScope");
        for (Method method : Class.forName("kotlinx.coroutines.CoroutineScopeKt").getMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (Modifier.isStatic(method.getModifiers()) && types.length == 1 && types[0].isInstance(io)
                    && scopeClass.isAssignableFrom(method.getReturnType())) {
                return method.invoke(null, io);
            }
        }
        throw new NoSuchMethodException("CoroutineScopeKt.a(context)");
    }

    /** FlowKt.D(Flow, CoroutineScope): launchIn. */
    private static void launchIn(Object flow, Object scope) throws ReflectiveOperationException {
        Class<?> flowClass = Class.forName("kotlinx.coroutines.flow.Flow");
        Class<?> scopeClass = Class.forName("kotlinx.coroutines.CoroutineScope");
        Class<?> jobClass = Class.forName("kotlinx.coroutines.Job");
        for (Method method : Class.forName("kotlinx.coroutines.flow.FlowKt").getMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (Modifier.isStatic(method.getModifiers()) && types.length == 2 && types[0] == flowClass
                    && types[1] == scopeClass && jobClass.isAssignableFrom(method.getReturnType())) {
                method.invoke(null, flow, scope);
                return;
            }
        }
        throw new NoSuchMethodException("FlowKt.D(flow, scope)");
    }

    /** CoroutineScopeKt.b(scope, null): cancel. */
    private static void cancel(Object scope) {
        if (scope == null) return;
        try {
            Class<?> scopeClass = Class.forName("kotlinx.coroutines.CoroutineScope");
            Class<?> cancellation = Class.forName("java.util.concurrent.CancellationException");
            Method cancel = Class.forName("kotlinx.coroutines.CoroutineScopeKt").getMethod("b", scopeClass, cancellation);
            cancel.invoke(null, scope, null);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "flow scope not cancelled (CoroutineScopeKt.b)", failure);
        }
    }
}
