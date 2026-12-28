/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.function.Consumer;

/**
 * Builds Kotlin continuations for host suspend functions without naming any renamed class: the
 * interface is Continuation, its no-argument method is getContext and its one-argument method resumeWith.
 */
final class LocketContinuations {
    private LocketContinuations() {}

    /**
     * {@code type} is either the continuation interface or a host continuation class whose constructor
     * takes that interface (the patch clears its abstract flag).
     */
    static Object of(Class<?> type, Consumer<Object> resumed) throws ReflectiveOperationException {
        return of(type, resumed, null);
    }

    /** {@code main}, a host context, lends its dispatcher so the call resumes on that thread. */
    static Object of(Class<?> type, Consumer<Object> resumed, Object main) throws ReflectiveOperationException {
        if (type.isInterface()) return proxy(type, resumed, main);
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            Class<?>[] types = constructor.getParameterTypes();
            if (types.length == 1 && types[0].isInterface()) {
                constructor.setAccessible(true);
                return constructor.newInstance(proxy(types[0], resumed, main));
            }
        }
        throw new NoSuchMethodException("continuation constructor");
    }

    private static Object proxy(Class<?> continuation, Consumer<Object> resumed, Object main)
            throws NoSuchMethodException {
        Class<?> context = null;
        for (Method method : continuation.getMethods()) {
            if (method.getParameterCount() == 0) context = method.getReturnType();
        }
        if (context == null) throw new NoSuchMethodException("getContext");
        Object empty = emptyContext(context, main);
        return newProxy(continuation, (self, method, args) -> {
            if (method.getDeclaringClass() == Object.class) return objectMethod(self, method, args);
            if (args == null) return empty;
            resumed.accept(args[0]);
            return null;
        });
    }

    /** An EmptyCoroutineContext stand-in: no job to be cancelled by, at most a borrowed dispatcher. */
    private static Object emptyContext(Class<?> type, Object main) {
        return newProxy(type, (self, method, args) -> {
            if (method.getDeclaringClass() == Object.class) return objectMethod(self, method, args);
            if (args == null) return null;
            if (args.length == 2) return args[0];                       // fold(initial, operation)
            if (type.isInstance(args[0])) return args[0];               // plus(context)
            if (method.getReturnType() == type) return self;             // minusKey(key)
            Object element = main == null ? null : method.invoke(main, args);
            return isDispatcher(element, type) ? element : null;         // get(key): never the job
        });
    }

    /** A CoroutineDispatcher is the element with a dispatch(context, runnable) method. */
    static boolean isDispatcher(Object element, Class<?> context) {
        if (element == null) return false;
        for (Method method : element.getClass().getMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (types.length == 2 && types[0] == context && types[1] == Runnable.class) return true;
        }
        return false;
    }

    private static Object newProxy(Class<?> type, InvocationHandler handler) {
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler);
    }

    private static Object objectMethod(Object self, Method method, Object[] args) {
        if (method.getName().equals("equals")) return self == args[0];
        if (method.getName().equals("hashCode")) return System.identityHashCode(self);
        return "LocketContinuation";
    }
}
