// extensions/spotify/src/main/java/app/zaxor/extension/spotify/playback/SpotifyCosmosRouter.java
// Java / Android API 26+ / Reflective lock-guarded wrapper for Spotify's NativeRouter
// Derived from spicetify/morphe-patches (GPL-3.0).

package app.zaxor.extension.spotify.playback;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public interface SpotifyCosmosRouter {

    Cancel resolve(String action, String uri, byte[] body, Callback callback);

    boolean destroyed();

    interface Callback {
        void onResponse(int status, byte[] body);
        void onError(Throwable error);
    }

    interface Cancel {
        void cancel();
    }

    static SpotifyCosmosRouter reflective(Object routerOrHolder) throws ReflectiveOperationException {
        Object nativeRouter = unwrapNativeRouter(routerOrHolder);
        return new Reflective(nativeRouter);
    }

    static Object unwrapNativeRouter(Object candidate) throws ReflectiveOperationException {
        if (candidate == null) {
            throw new IllegalArgumentException("Router candidate is null");
        }
        if ("com.spotify.cosmos.cosmosimpl.NativeRouter".equals(candidate.getClass().getName())) {
            return candidate;
        }
        for (Class<?> cls = candidate.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            for (Field f : cls.getDeclaredFields()) {
                if ("com.spotify.cosmos.cosmosimpl.NativeRouter".equals(f.getType().getName())) {
                    f.setAccessible(true);
                    Object val = f.get(candidate);
                    if (val != null) return val;
                }
            }
        }
        return candidate;
    }

    static void shutdown(Object routerOrHolder) {
        if (routerOrHolder == null) return;
        try {
            Object nr = unwrapNativeRouter(routerOrHolder);
            Reflective gone = Reflective.LIVE.remove(nr);
            if (gone != null) gone.destroy();
        } catch (Throwable ignored) {
        }
    }

    final class Reflective implements SpotifyCosmosRouter {
        static final Map<Object, Reflective> LIVE = Collections.synchronizedMap(new WeakHashMap<>());

        private final ClassLoader loader;
        private final Object nativeRouter;
        private final Class<?> callbackClass;
        private final Constructor<?> newRequest;
        private final Method resolve;
        private final Method getStatus;
        private final Method getBody;
        private final Method release;
        private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
        private volatile boolean destroyed;

        Reflective(Object nativeRouter) throws ReflectiveOperationException {
            this.nativeRouter = nativeRouter;
            this.loader = nativeRouter.getClass().getClassLoader();
            Class<?> requestClass = type("com.spotify.cosmos.cosmos.Request");
            this.callbackClass = type("com.spotify.cosmos.cosmos.ResolveCallback");
            Class<?> responseClass = type("com.spotify.cosmos.cosmos.Response");
            this.newRequest = requestClass.getConstructor(String.class, String.class, byte[].class);
            this.resolve = nativeRouter.getClass().getMethod("resolve", requestClass, callbackClass);
            this.getStatus = responseClass.getMethod("getStatus");
            this.getBody = responseClass.getMethod("getBody");
            this.release = type("com.spotify.cosmos.cosmos.Lifetime").getMethod("release");
            LIVE.put(nativeRouter, this);
        }

        private Class<?> type(String name) throws ClassNotFoundException {
            return Class.forName(name, false, loader);
        }

        @Override
        public Cancel resolve(String action, String uri, byte[] body, Callback callback) {
            Object proxy = Proxy.newProxyInstance(loader, new Class<?>[]{callbackClass},
                    (self, method, args) -> answer(callback, self, method, args));
            try {
                Object request = newRequest.newInstance(action, uri, body);
                lock.readLock().lock();
                try {
                    if (destroyed) throw new IllegalStateException("Spotify router is destroyed");
                    return new Release(resolve.invoke(nativeRouter, request, proxy), proxy);
                } finally {
                    lock.readLock().unlock();
                }
            } catch (ReflectiveOperationException e) {
                throw unchecked(e);
            }
        }

        @Override
        public boolean destroyed() {
            return destroyed;
        }

        void destroy() {
            lock.writeLock().lock();
            try {
                destroyed = true;
            } finally {
                lock.writeLock().unlock();
            }
        }

        private Object answer(Callback callback, Object self, Method method, Object[] args) {
            switch (method.getName()) {
                case "onResolved":
                    resolved(callback, args[0]);
                    return null;
                case "onError":
                    callback.onError((Throwable) args[0]);
                    return null;
                case "equals":
                    return self == args[0];
                case "hashCode":
                    return System.identityHashCode(self);
                case "toString":
                    return "ZaxorSpotifyCallback@" + Integer.toHexString(System.identityHashCode(self));
                default:
                    return null;
            }
        }

        private void resolved(Callback callback, Object response) {
            try {
                int status = (Integer) getStatus.invoke(response);
                byte[] body = (byte[]) getBody.invoke(response);
                callback.onResponse(status, body == null ? new byte[0] : body);
            } catch (Throwable e) {
                callback.onError(e);
            }
        }

        private static RuntimeException unchecked(ReflectiveOperationException e) {
            return new IllegalStateException(e instanceof InvocationTargetException ? e.getCause() : e);
        }

        private final class Release implements Cancel {
            private final Object lifetime;
            @SuppressWarnings("unused")
            private final Object callback;

            Release(Object lifetime, Object callback) {
                this.lifetime = lifetime;
                this.callback = callback;
            }

            @Override
            public void cancel() {
                try {
                    if (lifetime != null) release.invoke(lifetime);
                } catch (ReflectiveOperationException e) {
                    throw unchecked(e);
                }
            }
        }
    }
}
