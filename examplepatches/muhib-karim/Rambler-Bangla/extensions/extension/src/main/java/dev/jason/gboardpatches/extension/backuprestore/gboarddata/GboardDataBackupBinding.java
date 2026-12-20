package dev.jason.gboardpatches.extension.backuprestore.gboarddata;

import android.content.Context;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import java.io.OutputStream;
import java.lang.reflect.*;
import java.util.*;

/** Reflection handles into Gboard's own file backup framework. */
public final class GboardDataBackupBinding {
    public static final class Names {
        final String dispatcherClass, registryClass, providerClass, categoryMethod, idMethod;

        public Names(String dispatcherClass, String registryClass, String providerClass, String categoryMethod, String idMethod) {
            this.dispatcherClass = req(dispatcherClass, "dispatcherClass");
            this.registryClass = req(registryClass, "registryClass");
            this.providerClass = req(providerClass, "providerClass");
            this.categoryMethod = req(categoryMethod, "categoryMethod");
            this.idMethod = req(idMethod, "idMethod");
        }

        private static String req(String v, String name) {
            if (v == null || v.trim().isEmpty()) throw new IllegalArgumentException(name + " is required");
            return v;
        }

        @Override public String toString() {
            return dispatcherClass + "/" + registryClass + "/" + providerClass + "#" + categoryMethod + "," + idMethod;
        }
    }

    final Names names;
    final Method registry, dispatcher, immutableMapCopy, category, id, backup, restore, collectorClose;
    final Class<?> providerType;
    final Constructor<?> collectorConstructor;
    final Field collectorQuota;

    private GboardDataBackupBinding(Names names, Method registry, Method dispatcher, Method immutableMapCopy,
            Class<?> providerType, Method category, Method id, Method backup, Method restore,
            Constructor<?> collectorConstructor, Method collectorClose, Field collectorQuota) {
        this.names = names; this.registry = registry; this.dispatcher = dispatcher; this.immutableMapCopy = immutableMapCopy;
        this.providerType = providerType; this.category = category; this.id = id; this.backup = backup;
        this.restore = restore; this.collectorConstructor = collectorConstructor; this.collectorClose = collectorClose;
        this.collectorQuota = collectorQuota;
    }

    public static GboardDataBackupBinding resolve(ClassLoader classLoader, Names names) throws ReflectiveOperationException {
        if (classLoader == null || names == null) throw new IllegalArgumentException("Class loader and names are required");
        Class<?> dispatcherCls = resolveClass(names.dispatcherClass, classLoader);
        Class<?> registryCls = resolveClass(names.registryClass, classLoader);
        Class<?> providerType = resolveClass(names.providerClass, classLoader);
        if (!providerType.isInterface()) throw new IllegalStateException("Backup provider type is not an interface");
        Method dispatcher = uniqueStatic(dispatcherCls, "restore dispatcher", boolean.class, Context.class, Map.class);
        Method registry = uniqueStatic(registryCls, "provider registry", null, Context.class, Class.class);
        Class<?> immutableMapType = registry.getReturnType();
        if (!Map.class.isAssignableFrom(immutableMapType)) throw new IllegalStateException("Provider registry does not return a Map");
        Method immutableMapCopy = uniqueStatic(immutableMapType, "immutable map copy", immutableMapType, Map.class);
        Method category = providerType.getMethod(names.categoryMethod), id = providerType.getMethod(names.idMethod);
        if (category.getReturnType() != String.class || id.getReturnType() != String.class || category.equals(id)) {
            throw new IllegalStateException("Provider category/id accessors are not distinct String methods");
        }
        Method restore = null, backup = null; Constructor<?> ctor = null;
        for (Method m : providerType.getDeclaredMethods()) {
            Class<?>[] p = m.getParameterTypes();
            if (p.length != 1 || Modifier.isStatic(m.getModifiers())) continue;
            if (p[0] == Map.class && Collection.class.isAssignableFrom(m.getReturnType())) restore = requireSingle(restore, m, "provider restore");
            else if (m.getReturnType() == void.class && AutoCloseable.class.isAssignableFrom(p[0])) {
                try { ctor = p[0].getDeclaredConstructor(OutputStream.class); backup = requireSingle(backup, m, "provider backup"); }
                catch (NoSuchMethodException ignored) { }
            }
        }
        if (restore == null || backup == null) throw new IllegalStateException("Provider backup/restore methods are unavailable");
        Class<?> collectorType = ctor.getDeclaringClass();
        ctor.setAccessible(true);
        return new GboardDataBackupBinding(names, registry, dispatcher, immutableMapCopy, providerType, category, id,
                backup, restore, ctor, collectorType.getMethod("close"), singleQuotaField(collectorType));
    }

    private static Class<?> resolveClass(String name, ClassLoader loader) throws ClassNotFoundException {
        Class<?> c = GboardReflect.classOrNull(name, loader);
        if (c == null) throw new ClassNotFoundException(name);
        return c;
    }

    private static Method uniqueStatic(Class<?> owner, String label, Class<?> returnType, Class<?>... params) {
        Method found = null;
        for (Method m : owner.getDeclaredMethods()) {
            if (!Modifier.isStatic(m.getModifiers()) || !Arrays.equals(m.getParameterTypes(), params)) continue;
            if (returnType != null && m.getReturnType() != returnType) continue;
            found = requireSingle(found, m, label);
        }
        if (found == null) throw new IllegalStateException(label + " is unavailable on " + owner.getName());
        found.setAccessible(true);
        return found;
    }

    private static Method requireSingle(Method cur, Method cand, String label) {
        if (cur != null) throw new IllegalStateException(label + " is ambiguous");
        return cand;
    }

    private static Field singleQuotaField(Class<?> collectorType) {
        List<Field> candidates = new ArrayList<>();
        for (Field f : collectorType.getDeclaredFields()) {
            int mod = f.getModifiers();
            if (f.getType() == long.class && !Modifier.isStatic(mod) && !Modifier.isFinal(mod)) candidates.add(f);
        }
        if (candidates.size() != 1) return null;
        Field f = candidates.get(0); f.setAccessible(true); return f;
    }

    public String describe() { return names.toString(); }
}
