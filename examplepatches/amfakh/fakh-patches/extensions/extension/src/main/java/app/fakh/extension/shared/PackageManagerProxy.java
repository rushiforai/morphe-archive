/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.shared;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;

/**
 * Lets a patch change what the app reads about packages, by wrapping the system IPackageManager held in ActivityThread
 * with a dynamic proxy. Pure reflection, no root, no native code.
 *
 * The approach (replacing ActivityThread.sPackageManager with a proxy) is the one used by
 * ApkSignatureKillerEx (https://github.com/L-JINBIN/ApkSignatureKillerEx), reimplemented here as a
 * Binder-interface proxy rather than its ART field edits, which do not hold on recent Android.
 */
final class PackageManagerProxy {
    /** Changes in place what a call returned. */
    interface Rewriter {
        void rewrite(String method, Object result);
    }

    private PackageManagerProxy() {
    }

    /**
     * Installs the proxy, which forwards every call to the real IPackageManager and hands its result to {@code rewriter}.
     * An ApplicationPackageManager created after this reads sPackageManager, so it picks up the proxy.
     *
     * @return the proxy, or null while the process has no IPackageManager yet
     */
    static Object install(Rewriter rewriter) throws ReflectiveOperationException {
        Field field = Class.forName("android.app.ActivityThread").getDeclaredField("sPackageManager");
        field.setAccessible(true);
        Object real = field.get(null);
        if (real == null) return null;
        Class<?> type = Class.forName("android.content.pm.IPackageManager");
        Object proxied = Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
            Object result;
            try {
                result = method.invoke(real, args);
            } catch (InvocationTargetException e) {
                throw e.getCause() != null ? e.getCause() : e;
            }
            rewriter.rewrite(method.getName(), result);
            return result;
        });
        field.set(null, proxied);
        return proxied;
    }
}
