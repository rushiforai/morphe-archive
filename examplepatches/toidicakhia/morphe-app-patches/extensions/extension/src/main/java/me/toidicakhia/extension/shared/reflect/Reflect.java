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

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * Shared reflection resolver and cache for runtime hooks.
 *
 * <p>All lookups return already-accessible {@link ReflectField}, {@link ReflectMethod} and
 * {@link ReflectConstructor} handles and cache successful resolutions. Lookups come in two
 * flavours: {@code findX} returns {@code null} when a symbol is absent, while {@code x} throws
 * {@link ReflectionException}. Missing-symbol results are intentionally not cached so a lookup
 * made before a hidden-API exemption can succeed afterwards.</p>
 *
 * <p>Resolution semantics match common target-hunting patches:</p>
 * <ul>
 *   <li>Fields: public fields (including inherited/interface constants) first, then declared
 *       fields walking up the superclass chain.</li>
 *   <li>Methods: declared methods walking up the superclass chain, then public lookup so
 *       interface default/inherited methods are covered.</li>
 *   <li>Constructors: declared constructors on the target class only.</li>
 * </ul>
 */
public final class Reflect {

    static final Object[] EMPTY_OBJECTS = new Object[0];
    private static final Class<?>[] EMPTY_PARAMS = new Class<?>[0];

    private static final ConcurrentHashMap<FieldKey, ReflectField> FIELD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<FieldKey, ReflectField> DECLARED_FIELD_CACHE =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<MethodKey, ReflectMethod> METHOD_CACHE =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<MethodKey, ReflectMethod> DECLARED_METHOD_CACHE =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<MethodCountKey, ReflectMethod> METHOD_COUNT_CACHE =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<ConstructorKey, ReflectConstructor> CONSTRUCTOR_CACHE =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, List<ReflectField>> DECLARED_FIELDS_CACHE =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, List<ReflectField>> PUBLIC_FIELDS_CACHE =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, List<ReflectMethod>> DECLARED_METHODS_CACHE =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, List<ReflectMethod>> METHODS_CACHE =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, List<ReflectConstructor>> DECLARED_CONSTRUCTORS_CACHE =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, List<ReflectConstructor>> PUBLIC_CONSTRUCTORS_CACHE =
            new ConcurrentHashMap<>();

    private Reflect() {}

    // ---------------------------------------------------------------------------------------------
    // Class loading
    // ---------------------------------------------------------------------------------------------

    /** Loads and initializes a class, matching {@code Class.forName(name)}. */
    public static Class<?> loadClass(String name) {
        return loadClass(name, Reflect.class.getClassLoader(), true);
    }

    /** Loads a class from {@code loader} without initializing it. */
    public static Class<?> loadClass(String name, ClassLoader loader) {
        return loadClass(name, loader, false);
    }

    public static Class<?> loadClass(String name, ClassLoader loader, boolean initialize) {
        if (name == null) {
            throw new ReflectionException("Cannot load null class");
        }
        ClassLoader effectiveLoader = loader != null ? loader : Reflect.class.getClassLoader();
        try {
            return Class.forName(name, initialize, effectiveLoader);
        } catch (Throwable error) {
            throw new ReflectionException("Cannot load class " + name, error);
        }
    }

    /** Loads a class, returning {@code null} instead of throwing when it is absent. */
    public static Class<?> findClass(String name) {
        return findClass(name, Reflect.class.getClassLoader(), true);
    }

    /** Loads a class from {@code loader} without initializing it; returns {@code null} if absent. */
    public static Class<?> findClass(String name, ClassLoader loader) {
        return findClass(name, loader, false);
    }

    public static Class<?> findClass(String name, ClassLoader loader, boolean initialize) {
        if (name == null) {
            return null;
        }
        ClassLoader extensionLoader = Reflect.class.getClassLoader();
        ClassLoader effectiveLoader = loader != null ? loader : extensionLoader;
        try {
            return Class.forName(name, initialize, effectiveLoader);
        } catch (Throwable ignored) {
            if (loader != null && loader != extensionLoader) {
                try {
                    return Class.forName(name, initialize, extensionLoader);
                } catch (Throwable ignoredAgain) {
                    return null;
                }
            }
            return null;
        }
    }

    /** Like {@link #findClass(String, ClassLoader)}, returning {@code fallback} when absent. */
    public static Class<?> findClassOr(String name, ClassLoader loader, Class<?> fallback) {
        Class<?> found = findClass(name, loader, false);
        return found != null ? found : fallback;
    }

    // ---------------------------------------------------------------------------------------------
    // Fields
    // ---------------------------------------------------------------------------------------------

    public static ReflectField findField(Class<?> type, String name) {
        if (type == null || name == null) {
            return null;
        }
        FieldKey key = new FieldKey(type, name);
        ReflectField cached = FIELD_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        ReflectField resolved = resolveField(type, name);
        if (resolved == null) {
            return null;
        }
        ReflectField existing = FIELD_CACHE.putIfAbsent(key, resolved);
        return existing != null ? existing : resolved;
    }

    public static ReflectField field(Class<?> type, String name) {
        ReflectField field = findField(type, name);
        if (field == null) {
            throw new ReflectionException("Field '" + name + "' not found on " + describe(type));
        }
        return field;
    }

    public static ReflectField findDeclaredField(Class<?> type, String name) {
        if (type == null || name == null) {
            return null;
        }
        FieldKey key = new FieldKey(type, name);
        ReflectField cached = DECLARED_FIELD_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        try {
            ReflectField resolved = new ReflectField(type.getDeclaredField(name));
            ReflectField existing = DECLARED_FIELD_CACHE.putIfAbsent(key, resolved);
            return existing != null ? existing : resolved;
        } catch (NoSuchFieldException | SecurityException | LinkageError ignored) {
            return null;
        }
    }

    public static ReflectField declaredField(Class<?> type, String name) {
        ReflectField field = findDeclaredField(type, name);
        if (field == null) {
            throw new ReflectionException(
                    "Declared field '" + name + "' not found on " + describe(type));
        }
        return field;
    }

    public static ReflectField findDeclaredFieldMatching(Class<?> type, Predicate<ReflectField> filter) {
        if (type == null || filter == null) {
            return null;
        }
        for (ReflectField field : declaredFields(type)) {
            if (filter.test(field)) {
                return field;
            }
        }
        return null;
    }

    public static ReflectField findFieldMatching(Class<?> type, Predicate<ReflectField> filter) {
        if (type == null || filter == null) {
            return null;
        }
        for (Class<?> current = type; current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (ReflectField field : declaredFields(current)) {
                if (filter.test(field)) {
                    return field;
                }
            }
        }
        for (ReflectField field : publicFields(type)) {
            if (filter.test(field)) {
                return field;
            }
        }
        return null;
    }

    public static List<ReflectField> declaredFields(Class<?> type) {
        if (type == null) {
            return Collections.emptyList();
        }
        List<ReflectField> cached = DECLARED_FIELDS_CACHE.get(type);
        if (cached != null) {
            return cached;
        }
        List<ReflectField> fields = wrapFields(type, false);
        List<ReflectField> existing = DECLARED_FIELDS_CACHE.putIfAbsent(type, fields);
        return existing != null ? existing : fields;
    }

    public static List<ReflectField> publicFields(Class<?> type) {
        if (type == null) {
            return Collections.emptyList();
        }
        List<ReflectField> cached = PUBLIC_FIELDS_CACHE.get(type);
        if (cached != null) {
            return cached;
        }
        List<ReflectField> fields = wrapFields(type, true);
        List<ReflectField> existing = PUBLIC_FIELDS_CACHE.putIfAbsent(type, fields);
        return existing != null ? existing : fields;
    }

    private static List<ReflectField> wrapFields(Class<?> type, boolean publicOnly) {
        try {
            Field[] raw = publicOnly ? type.getFields() : type.getDeclaredFields();
            List<ReflectField> fields = new ArrayList<>(raw.length);
            for (Field field : raw) {
                fields.add(new ReflectField(field));
            }
            return Collections.unmodifiableList(fields);
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
    }

    private static ReflectField resolveField(Class<?> type, String name) {
        // Preserve the public getField order used by many hooks: inherited and interface
        // constants are found before private declared fields.
        try {
            return new ReflectField(type.getField(name));
        } catch (NoSuchFieldException | SecurityException | LinkageError ignored) {
        }
        for (Class<?> current = type; current != null && current != Object.class;
                current = current.getSuperclass()) {
            try {
                return new ReflectField(current.getDeclaredField(name));
            } catch (NoSuchFieldException ignored) {
            } catch (SecurityException | LinkageError ignored) {
                return null;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------------------------------------
    // Methods
    // ---------------------------------------------------------------------------------------------

    public static ReflectMethod findMethod(Class<?> type, String name, Class<?>... parameterTypes) {
        if (type == null || name == null) {
            return null;
        }
        Class<?>[] params = normalizeParams(parameterTypes);
        MethodKey key = new MethodKey(type, name, params);
        ReflectMethod cached = METHOD_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        ReflectMethod resolved = resolveMethod(type, name, params);
        if (resolved == null) {
            return null;
        }
        ReflectMethod existing = METHOD_CACHE.putIfAbsent(key, resolved);
        return existing != null ? existing : resolved;
    }

    public static ReflectMethod method(Class<?> type, String name, Class<?>... parameterTypes) {
        ReflectMethod method = findMethod(type, name, parameterTypes);
        if (method == null) {
            throw new ReflectionException(
                    "Method '" + name + Arrays.toString(normalizeParams(parameterTypes))
                            + "' not found on " + describe(type));
        }
        return method;
    }

    public static ReflectMethod findDeclaredMethod(
            Class<?> type, String name, Class<?>... parameterTypes) {
        if (type == null || name == null) {
            return null;
        }
        Class<?>[] params = normalizeParams(parameterTypes);
        MethodKey key = new MethodKey(type, name, params);
        ReflectMethod cached = DECLARED_METHOD_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        try {
            ReflectMethod resolved = new ReflectMethod(type.getDeclaredMethod(name, params));
            ReflectMethod existing = DECLARED_METHOD_CACHE.putIfAbsent(key, resolved);
            return existing != null ? existing : resolved;
        } catch (NoSuchMethodException | SecurityException | LinkageError ignored) {
            return null;
        }
    }

    public static ReflectMethod declaredMethod(
            Class<?> type, String name, Class<?>... parameterTypes) {
        ReflectMethod method = findDeclaredMethod(type, name, parameterTypes);
        if (method == null) {
            throw new ReflectionException(
                    "Declared method '" + name + Arrays.toString(normalizeParams(parameterTypes))
                            + "' not found on " + describe(type));
        }
        return method;
    }

    public static ReflectMethod findMethodByCount(Class<?> type, String name, int parameterCount) {
        if (type == null || name == null || parameterCount < 0) {
            return null;
        }
        MethodCountKey key = new MethodCountKey(type, name, parameterCount);
        ReflectMethod cached = METHOD_COUNT_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        ReflectMethod resolved = resolveMethodByCount(type, name, parameterCount);
        if (resolved == null) {
            return null;
        }
        ReflectMethod existing = METHOD_COUNT_CACHE.putIfAbsent(key, resolved);
        return existing != null ? existing : resolved;
    }

    public static ReflectMethod methodByCount(Class<?> type, String name, int parameterCount) {
        ReflectMethod method = findMethodByCount(type, name, parameterCount);
        if (method == null) {
            throw new ReflectionException(
                    "Method '" + name + "/" + parameterCount + "' not found on " + describe(type));
        }
        return method;
    }

    public static ReflectMethod findMethodMatching(
            Class<?> type, String name, Predicate<ReflectMethod> filter) {
        if (type == null) {
            return null;
        }
        if (name == null) {
            return findMethodMatching(type, filter);
        }
        for (Class<?> current = type; current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (ReflectMethod method : declaredMethods(current)) {
                if (method.getName().equals(name) && (filter == null || filter.test(method))) {
                    return method;
                }
            }
        }
        for (ReflectMethod method : methods(type)) {
            if (method.getName().equals(name) && (filter == null || filter.test(method))) {
                return method;
            }
        }
        return null;
    }

    public static ReflectMethod findMethodMatching(
            Class<?> type, Predicate<ReflectMethod> filter) {
        if (type == null || filter == null) {
            return null;
        }
        for (Class<?> current = type; current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (ReflectMethod method : declaredMethods(current)) {
                if (filter.test(method)) {
                    return method;
                }
            }
        }
        for (ReflectMethod method : methods(type)) {
            if (filter.test(method)) {
                return method;
            }
        }
        return null;
    }

    public static ReflectMethod findDeclaredMethodMatching(
            Class<?> type, String name, Predicate<ReflectMethod> filter) {
        if (type == null) {
            return null;
        }
        for (ReflectMethod method : declaredMethods(type)) {
            if ((name == null || method.getName().equals(name))
                    && (filter == null || filter.test(method))) {
                return method;
            }
        }
        return null;
    }

    public static List<ReflectMethod> declaredMethods(Class<?> type) {
        if (type == null) {
            return Collections.emptyList();
        }
        List<ReflectMethod> cached = DECLARED_METHODS_CACHE.get(type);
        if (cached != null) {
            return cached;
        }
        List<ReflectMethod> methods = wrapMethods(type, false);
        List<ReflectMethod> existing = DECLARED_METHODS_CACHE.putIfAbsent(type, methods);
        return existing != null ? existing : methods;
    }

    public static List<ReflectMethod> methods(Class<?> type) {
        if (type == null) {
            return Collections.emptyList();
        }
        List<ReflectMethod> cached = METHODS_CACHE.get(type);
        if (cached != null) {
            return cached;
        }
        List<ReflectMethod> methods = wrapMethods(type, true);
        List<ReflectMethod> existing = METHODS_CACHE.putIfAbsent(type, methods);
        return existing != null ? existing : methods;
    }

    private static List<ReflectMethod> wrapMethods(Class<?> type, boolean publicOnly) {
        try {
            Method[] raw = publicOnly ? type.getMethods() : type.getDeclaredMethods();
            List<ReflectMethod> methods = new ArrayList<>(raw.length);
            for (Method method : raw) {
                methods.add(new ReflectMethod(method));
            }
            return Collections.unmodifiableList(methods);
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
    }

    private static ReflectMethod resolveMethod(
            Class<?> type, String name, Class<?>[] parameterTypes) {
        for (Class<?> current = type; current != null && current != Object.class;
                current = current.getSuperclass()) {
            try {
                return new ReflectMethod(current.getDeclaredMethod(name, parameterTypes));
            } catch (NoSuchMethodException ignored) {
            } catch (SecurityException | LinkageError ignored) {
                break;
            }
        }
        try {
            return new ReflectMethod(type.getMethod(name, parameterTypes));
        } catch (NoSuchMethodException | SecurityException | LinkageError ignored) {
            return null;
        }
    }

    private static ReflectMethod resolveMethodByCount(
            Class<?> type, String name, int parameterCount) {
        for (Class<?> current = type; current != null && current != Object.class;
                current = current.getSuperclass()) {
            try {
                for (Method method : current.getDeclaredMethods()) {
                    if (method.getName().equals(name)
                            && method.getParameterCount() == parameterCount) {
                        return new ReflectMethod(method);
                    }
                }
            } catch (SecurityException | LinkageError ignored) {
                break;
            }
        }
        try {
            for (Method method : type.getMethods()) {
                if (method.getName().equals(name)
                        && method.getParameterCount() == parameterCount) {
                    return new ReflectMethod(method);
                }
            }
        } catch (SecurityException | LinkageError ignored) {
        }
        return null;
    }

    // ---------------------------------------------------------------------------------------------
    // Constructors and enum constants
    // ---------------------------------------------------------------------------------------------

    public static ReflectConstructor findConstructor(Class<?> type, Class<?>... parameterTypes) {
        if (type == null) {
            return null;
        }
        Class<?>[] params = normalizeParams(parameterTypes);
        ConstructorKey key = new ConstructorKey(type, params);
        ReflectConstructor cached = CONSTRUCTOR_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        try {
            ReflectConstructor resolved = new ReflectConstructor(type.getDeclaredConstructor(params));
            ReflectConstructor existing = CONSTRUCTOR_CACHE.putIfAbsent(key, resolved);
            return existing != null ? existing : resolved;
        } catch (NoSuchMethodException | SecurityException | LinkageError ignored) {
            return null;
        }
    }

    public static ReflectConstructor constructor(Class<?> type, Class<?>... parameterTypes) {
        ReflectConstructor constructor = findConstructor(type, parameterTypes);
        if (constructor == null) {
            throw new ReflectionException(
                    "Constructor " + Arrays.toString(normalizeParams(parameterTypes))
                            + " not found on " + describe(type));
        }
        return constructor;
    }

    public static ReflectConstructor findConstructorMatching(
            Class<?> type, Predicate<ReflectConstructor> filter) {
        if (type == null || filter == null) {
            return null;
        }
        for (ReflectConstructor constructor : declaredConstructors(type)) {
            if (filter.test(constructor)) {
                return constructor;
            }
        }
        return null;
    }

    public static List<ReflectConstructor> declaredConstructors(Class<?> type) {
        if (type == null) {
            return Collections.emptyList();
        }
        List<ReflectConstructor> cached = DECLARED_CONSTRUCTORS_CACHE.get(type);
        if (cached != null) {
            return cached;
        }
        List<ReflectConstructor> constructors = wrapConstructors(type, false);
        List<ReflectConstructor> existing =
                DECLARED_CONSTRUCTORS_CACHE.putIfAbsent(type, constructors);
        return existing != null ? existing : constructors;
    }

    public static List<ReflectConstructor> publicConstructors(Class<?> type) {
        if (type == null) {
            return Collections.emptyList();
        }
        List<ReflectConstructor> cached = PUBLIC_CONSTRUCTORS_CACHE.get(type);
        if (cached != null) {
            return cached;
        }
        List<ReflectConstructor> constructors = wrapConstructors(type, true);
        List<ReflectConstructor> existing =
                PUBLIC_CONSTRUCTORS_CACHE.putIfAbsent(type, constructors);
        return existing != null ? existing : constructors;
    }

    private static List<ReflectConstructor> wrapConstructors(Class<?> type, boolean publicOnly) {
        try {
            Constructor<?>[] raw =
                    publicOnly ? type.getConstructors() : type.getDeclaredConstructors();
            List<ReflectConstructor> constructors = new ArrayList<>(raw.length);
            for (Constructor<?> constructor : raw) {
                constructors.add(new ReflectConstructor(constructor));
            }
            return Collections.unmodifiableList(constructors);
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
    }

    public static Object[] enumConstants(Class<?> type) {
        if (type == null) {
            return null;
        }
        try {
            return type.getEnumConstants();
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Object enumConstantAt(Class<?> type, int ordinal) {
        Object[] constants = enumConstants(type);
        if (constants == null || ordinal < 0 || ordinal >= constants.length) {
            return null;
        }
        return constants[ordinal];
    }

    public static Object enumConstantByName(Class<?> type, String name) {
        if (type == null || name == null) {
            return null;
        }
        Object[] constants = enumConstants(type);
        if (constants == null) {
            return null;
        }
        for (Object constant : constants) {
            if (constant instanceof Enum && ((Enum<?>) constant).name().equals(name)) {
                return constant;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------------------------------------
    // Convenience field access
    // ---------------------------------------------------------------------------------------------

    public static <T> T readField(Object target, String name) {
        if (target == null) {
            throw new ReflectionException("Cannot read field '" + name + "' from null");
        }
        return field(target.getClass(), name).get(target);
    }

    public static <T> T readFieldOrNull(Object target, String name) {
        if (target == null || name == null) {
            return null;
        }
        ReflectField field = findField(target.getClass(), name);
        if (field == null) {
            return null;
        }
        try {
            return field.get(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static <T> T readStaticField(Class<?> type, String name) {
        return field(type, name).getStatic();
    }

    public static void writeField(Object target, String name, Object value) {
        if (target == null) {
            throw new ReflectionException("Cannot write field '" + name + "' on null");
        }
        field(target.getClass(), name).set(target, value);
    }

    public static void writeStaticField(Class<?> type, String name, Object value) {
        field(type, name).setStatic(value);
    }

    // ---------------------------------------------------------------------------------------------
    // Internal helpers
    // ---------------------------------------------------------------------------------------------

    static Class<?>[] normalizeParams(Class<?>[] parameterTypes) {
        if (parameterTypes == null || parameterTypes.length == 0) {
            return EMPTY_PARAMS;
        }
        return parameterTypes;
    }

    @SuppressWarnings("unchecked")
    static <E extends Throwable> void throwAs(Throwable error) throws E {
        throw (E) error;
    }

    /** Unwraps a JDK {@code InvocationTargetException} to its target, leaving other errors unchanged. */
    public static Throwable unwrap(Throwable error) {
        if (error instanceof java.lang.reflect.InvocationTargetException) {
            Throwable target = ((java.lang.reflect.InvocationTargetException) error).getTargetException();
            if (target != null) {
                return target;
            }
        }
        return error;
    }

    static RuntimeException sneakyThrow(Throwable error) {
        if (error == null) {
            return new ReflectionException("Reflection failure without a cause");
        }
        Reflect.<RuntimeException>throwAs(error);
        return new ReflectionException("Unreachable", error);
    }

    private static String describe(Class<?> type) {
        return type == null ? "<null>" : type.getName();
    }

    private static final class FieldKey {
        final Class<?> owner;
        final String name;

        FieldKey(Class<?> owner, String name) {
            this.owner = owner;
            this.name = name;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof FieldKey)) {
                return false;
            }
            FieldKey key = (FieldKey) other;
            return owner == key.owner && name.equals(key.name);
        }

        @Override
        public int hashCode() {
            return 31 * System.identityHashCode(owner) + name.hashCode();
        }
    }

    private static final class MethodKey {
        final Class<?> owner;
        final String name;
        final Class<?>[] parameterTypes;

        MethodKey(Class<?> owner, String name, Class<?>[] parameterTypes) {
            this.owner = owner;
            this.name = name;
            this.parameterTypes = parameterTypes.length == 0
                    ? EMPTY_PARAMS : parameterTypes.clone();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof MethodKey)) {
                return false;
            }
            MethodKey key = (MethodKey) other;
            return owner == key.owner
                    && name.equals(key.name)
                    && Arrays.equals(parameterTypes, key.parameterTypes);
        }

        @Override
        public int hashCode() {
            int result = 31 * System.identityHashCode(owner) + name.hashCode();
            return 31 * result + Arrays.hashCode(parameterTypes);
        }
    }

    private static final class MethodCountKey {
        final Class<?> owner;
        final String name;
        final int parameterCount;

        MethodCountKey(Class<?> owner, String name, int parameterCount) {
            this.owner = owner;
            this.name = name;
            this.parameterCount = parameterCount;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof MethodCountKey)) {
                return false;
            }
            MethodCountKey key = (MethodCountKey) other;
            return owner == key.owner
                    && name.equals(key.name)
                    && parameterCount == key.parameterCount;
        }

        @Override
        public int hashCode() {
            int result = 31 * System.identityHashCode(owner) + name.hashCode();
            return 31 * result + parameterCount;
        }
    }

    private static final class ConstructorKey {
        final Class<?> owner;
        final Class<?>[] parameterTypes;

        ConstructorKey(Class<?> owner, Class<?>[] parameterTypes) {
            this.owner = owner;
            this.parameterTypes = parameterTypes.length == 0
                    ? EMPTY_PARAMS : parameterTypes.clone();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof ConstructorKey)) {
                return false;
            }
            ConstructorKey key = (ConstructorKey) other;
            return owner == key.owner && Arrays.equals(parameterTypes, key.parameterTypes);
        }

        @Override
        public int hashCode() {
            return 31 * System.identityHashCode(owner) + Arrays.hashCode(parameterTypes);
        }
    }
}
