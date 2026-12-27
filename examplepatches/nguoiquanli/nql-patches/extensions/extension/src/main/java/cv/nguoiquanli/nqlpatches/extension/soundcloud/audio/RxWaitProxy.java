package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Zero-dependency dynamic Proxy bridge for RxJava 3 Observer / MaybeObserver.
 * Resolves callbacks by signature so it survives R8 obfuscation and requires no RxJava compileOnly jar.
 */
final class RxWaitProxy {

    private RxWaitProxy() {
    }

    static Object awaitFirstObservable(Object observable, Class<?> observerIface, long timeoutMs) {
        if (observable == null || observerIface == null) return null;
        final CountDownLatch latch = new CountDownLatch(1);
        final AtomicBoolean done = new AtomicBoolean(false);
        final AtomicReference<Object> value = new AtomicReference<>(null);
        final AtomicReference<Object> disposable = new AtomicReference<>(null);

        Object proxy = buildObserverProxy(observerIface, done, value, disposable, latch);
        PlaybackBridge.subscribeObservable(observable, proxy);
        try {
            if (!latch.await(timeoutMs, TimeUnit.MILLISECONDS)) {
                done.set(true);
                disposeQuietly(disposable.get());
                return null;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            done.set(true);
            disposeQuietly(disposable.get());
            return null;
        }
        return value.get();
    }

    static Object awaitFirstObservable(Object observable, Class<?> observerIface, long timeoutMs, String[] errOut) {
        if (observable == null || observerIface == null) {
            setErr(errOut, "NULL_INPUT");
            return null;
        }
        final CountDownLatch latch = new CountDownLatch(1);
        final AtomicBoolean done = new AtomicBoolean(false);
        final AtomicReference<Object> value = new AtomicReference<>(null);
        final AtomicReference<Object> disposable = new AtomicReference<>(null);

        Object proxy = buildObserverProxy(observerIface, done, value, disposable, latch, errOut);
        try {
            PlaybackBridge.subscribeObservable(observable, proxy);
        } catch (Throwable t) {
            setErr(errOut, "SUB_THROW:" + t.getClass().getSimpleName() + ":" + t.getMessage());
            return null;
        }
        try {
            if (!latch.await(timeoutMs, TimeUnit.MILLISECONDS)) {
                done.set(true);
                disposeQuietly(disposable.get());
                setErr(errOut, "TIMEOUT");
                return null;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            done.set(true);
            disposeQuietly(disposable.get());
            setErr(errOut, "INTERRUPTED");
            return null;
        }
        return value.get();
    }

    static Object awaitMaybe(Object maybe, Class<?> maybeObserverIface, long timeoutMs, String[] errOut) {
        if (maybe == null || maybeObserverIface == null) {
            setErr(errOut, "NULL_INPUT");
            return null;
        }
        final CountDownLatch latch = new CountDownLatch(1);
        final AtomicBoolean done = new AtomicBoolean(false);
        final AtomicReference<Object> value = new AtomicReference<>(null);
        final AtomicReference<Object> disposable = new AtomicReference<>(null);

        Object proxy = buildObserverProxy(maybeObserverIface, done, value, disposable, latch, errOut);
        try {
            PlaybackBridge.subscribeMaybe(maybe, proxy);
        } catch (Throwable t) {
            setErr(errOut, "SUB_THROW:" + t.getClass().getSimpleName() + ":" + t.getMessage());
            return null;
        }
        try {
            if (!latch.await(timeoutMs, TimeUnit.MILLISECONDS)) {
                done.set(true);
                disposeQuietly(disposable.get());
                setErr(errOut, "TIMEOUT");
                return null;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            done.set(true);
            disposeQuietly(disposable.get());
            setErr(errOut, "INTERRUPTED");
            return null;
        }
        return value.get();
    }

    private static void setErr(String[] errOut, String msg) {
        if (errOut != null && errOut.length > 0 && errOut[0] == null) errOut[0] = msg;
    }

    private static Object buildObserverProxy(
            Class<?> iface,
            AtomicBoolean done,
            AtomicReference<Object> value,
            AtomicReference<Object> disposable,
            CountDownLatch latch,
            String[] errOut
    ) {
        InvocationHandler handler = (proxy, method, args) -> {
            String name = method.getName();
            if ("equals".equals(name) && args != null && args.length == 1) {
                return proxy == args[0];
            }
            if ("hashCode".equals(name)) {
                return System.identityHashCode(proxy);
            }
            if ("toString".equals(name)) {
                return "MorpheRxWaitProxy@" + Integer.toHexString(System.identityHashCode(proxy));
            }
            Class<?>[] params = method.getParameterTypes();
            if (params.length == 0 && method.getReturnType() == void.class) {
                if (done.compareAndSet(false, true)) {
                    setErr(errOut, "COMPLETED_EMPTY");
                    latch.countDown();
                }
                return null;
            }
            if (params.length == 1 && method.getReturnType() == void.class) {
                Class<?> p0 = params[0];
                Object arg = args != null ? args[0] : null;
                if (p0 == Throwable.class) {
                    if (done.compareAndSet(false, true)) {
                        String m = arg instanceof Throwable
                                ? (arg.getClass().getSimpleName() + ":" + ((Throwable) arg).getMessage())
                                : String.valueOf(arg);
                        setErr(errOut, "RX_ERR:" + m);
                        disposeQuietly(disposable.get());
                        latch.countDown();
                    }
                } else if (p0 == Object.class) {
                    if (done.compareAndSet(false, true)) {
                        value.set(arg);
                        disposeQuietly(disposable.get());
                        latch.countDown();
                    }
                } else if (p0.isInterface()) {
                    disposable.set(arg);
                    if (done.get()) {
                        disposeQuietly(arg);
                    }
                }
            }
            return null;
        };
        return Proxy.newProxyInstance(iface.getClassLoader(), new Class<?>[]{iface}, handler);
    }

    static Object awaitMaybe(Object maybe, Class<?> maybeObserverIface, long timeoutMs) {
        if (maybe == null || maybeObserverIface == null) return null;
        final CountDownLatch latch = new CountDownLatch(1);
        final AtomicBoolean done = new AtomicBoolean(false);
        final AtomicReference<Object> value = new AtomicReference<>(null);
        final AtomicReference<Object> disposable = new AtomicReference<>(null);

        Object proxy = buildObserverProxy(maybeObserverIface, done, value, disposable, latch);
        PlaybackBridge.subscribeMaybe(maybe, proxy);
        try {
            if (!latch.await(timeoutMs, TimeUnit.MILLISECONDS)) {
                done.set(true);
                disposeQuietly(disposable.get());
                return null;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            done.set(true);
            disposeQuietly(disposable.get());
            return null;
        }
        return value.get();
    }

    private static Object buildObserverProxy(
            Class<?> iface,
            AtomicBoolean done,
            AtomicReference<Object> value,
            AtomicReference<Object> disposable,
            CountDownLatch latch
    ) {
        InvocationHandler handler = (proxy, method, args) -> {
            String name = method.getName();
            if ("equals".equals(name) && args != null && args.length == 1) {
                return proxy == args[0];
            }
            if ("hashCode".equals(name)) {
                return System.identityHashCode(proxy);
            }
            if ("toString".equals(name)) {
                return "MorpheRxWaitProxy@" + Integer.toHexString(System.identityHashCode(proxy));
            }
            Class<?>[] params = method.getParameterTypes();
            if (params.length == 0 && method.getReturnType() == void.class) {
                // onComplete()
                if (done.compareAndSet(false, true)) {
                    latch.countDown();
                }
                return null;
            }
            if (params.length == 1 && method.getReturnType() == void.class) {
                Class<?> p0 = params[0];
                Object arg = args != null ? args[0] : null;
                if (p0 == Throwable.class) {
                    // onError(Throwable)
                    if (done.compareAndSet(false, true)) {
                        disposeQuietly(disposable.get());
                        latch.countDown();
                    }
                } else if (p0 == Object.class) {
                    // onNext(Object) / onSuccess(Object)
                    if (done.compareAndSet(false, true)) {
                        value.set(arg);
                        disposeQuietly(disposable.get());
                        latch.countDown();
                    }
                } else if (p0.isInterface()) {
                    // onSubscribe(Disposable)
                    disposable.set(arg);
                    if (done.get()) {
                        disposeQuietly(arg);
                    }
                }
            }
            return null;
        };
        return Proxy.newProxyInstance(iface.getClassLoader(), new Class<?>[]{iface}, handler);
    }

    private static void disposeQuietly(Object d) {
        if (d == null) return;
        try {
            for (Method m : d.getClass().getMethods()) {
                if (m.getParameterTypes().length == 0 && m.getReturnType() == void.class) {
                    m.invoke(d);
                    return;
                }
            }
        } catch (Throwable ignored) {
        }
    }
}