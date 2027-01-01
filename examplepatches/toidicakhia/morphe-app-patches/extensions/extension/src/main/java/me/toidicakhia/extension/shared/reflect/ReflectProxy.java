/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.shared.reflect;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Dynamic proxy helpers with a reflection-friendly {@link Handler} that receives a
 * {@link ReflectMethod}, plus lookup helpers for wrapped proxy handlers.
 */
public final class ReflectProxy {

    @FunctionalInterface
    public interface Handler {
        Object invoke(Object proxy, ReflectMethod method, Object[] args) throws Throwable;
    }

    private static final ConcurrentHashMap<Method, ReflectMethod> METHOD_CACHE =
            new ConcurrentHashMap<>();

    private static final class HandlerAdapter implements InvocationHandler {
        final Handler handler;

        HandlerAdapter(Handler handler) {
            this.handler = handler;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            ReflectMethod reflected = METHOD_CACHE.get(method);
            if (reflected == null) {
                reflected = new ReflectMethod(method);
                ReflectMethod existing = METHOD_CACHE.putIfAbsent(method, reflected);
                if (existing != null) {
                    reflected = existing;
                }
            }
            return handler.invoke(proxy, reflected, args);
        }
    }

    private ReflectProxy() {}

    public static <T> T newProxy(ClassLoader loader, Class<?>[] interfaces, Handler handler) {
        if (interfaces == null || handler == null) {
            throw new ReflectionException("Proxy interfaces and handler must not be null");
        }
        try {
            @SuppressWarnings("unchecked")
            T proxy = (T) Proxy.newProxyInstance(loader, interfaces, new HandlerAdapter(handler));
            return proxy;
        } catch (IllegalArgumentException | LinkageError | SecurityException error) {
            throw new ReflectionException("Cannot create proxy for " + describe(interfaces), error);
        }
    }

    public static <T> T newProxy(ClassLoader loader, Class<?> iface, Handler handler) {
        if (iface == null) {
            throw new ReflectionException("Proxy interface must not be null");
        }
        return newProxy(loader, new Class<?>[] {iface}, handler);
    }

    public static <T> T newProxy(Class<?> iface, Handler handler) {
        if (iface == null) {
            throw new ReflectionException("Proxy interface must not be null");
        }
        return newProxy(iface.getClassLoader(), new Class<?>[] {iface}, handler);
    }

    public static boolean isProxy(Object value) {
        return value != null && Proxy.isProxyClass(value.getClass());
    }

    /**
     * Returns the original {@link Handler} passed to {@link #newProxy}, or the raw JDK handler
     * for proxies created outside this utility. Returns {@code null} when {@code value} is not a
     * proxy.
     */
    public static Object handlerOf(Object value) {
        if (!isProxy(value)) {
            return null;
        }
        try {
            InvocationHandler handler = Proxy.getInvocationHandler(value);
            if (handler instanceof HandlerAdapter) {
                return ((HandlerAdapter) handler).handler;
            }
            return handler;
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static String describe(Class<?>[] interfaces) {
        StringBuilder builder = new StringBuilder("[");
        for (int i = 0; i < interfaces.length; i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(interfaces[i] != null ? interfaces[i].getName() : "null");
        }
        return builder.append(']').toString();
    }
}
