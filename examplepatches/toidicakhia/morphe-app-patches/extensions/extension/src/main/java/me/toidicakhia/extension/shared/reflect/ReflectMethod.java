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

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;

/**
 * An accessible reflective method handle.
 *
 * <p>Resolved once through {@link Reflect}, then reusable without repeating lookups or
 * {@code setAccessible(true)}. {@link #invoke(Object, Object...)} propagates the target method's
 * exception unchanged (like a normal call) rather than wrapping it in
 * {@link InvocationTargetException}.</p>
 */
public final class ReflectMethod {

    private final Method method;

    public static ReflectMethod of(Method method) {
        return method == null ? null : new ReflectMethod(method);
    }

    ReflectMethod(Method method) {
        this.method = method;
        try {
            method.setAccessible(true);
        } catch (Throwable ignored) {
            // Access is checked again when invoked; public members still work.
        }
    }

    public String getName() {
        return method.getName();
    }

    public Class<?> getDeclaringClass() {
        return method.getDeclaringClass();
    }

    public Class<?> getReturnType() {
        return method.getReturnType();
    }

    public Class<?>[] getParameterTypes() {
        return method.getParameterTypes();
    }

    public int getParameterCount() {
        return method.getParameterCount();
    }

    public int getModifiers() {
        return method.getModifiers();
    }

    public boolean isPublic() {
        return java.lang.reflect.Modifier.isPublic(getModifiers());
    }

    public boolean isPrivate() {
        return java.lang.reflect.Modifier.isPrivate(getModifiers());
    }

    public boolean isProtected() {
        return java.lang.reflect.Modifier.isProtected(getModifiers());
    }

    public boolean isSynthetic() {
        return method.isSynthetic();
    }

    public boolean isStatic() {
        return Modifier.isStatic(method.getModifiers());
    }

    public boolean isAbstract() {
        return Modifier.isAbstract(method.getModifiers());
    }

    public boolean isDefault() {
        return method.isDefault();
    }

    public boolean isAnnotationPresent(Class<? extends Annotation> annotationClass) {
        return method.isAnnotationPresent(annotationClass);
    }

    public boolean matches(String name, int parameterCount) {
        return method.getName().equals(name) && method.getParameterCount() == parameterCount;
    }

    /**
     * Invokes this method and returns the result cast to the caller's expected type.
     * Any exception thrown by the target method is rethrown unchanged.
     */
    @SuppressWarnings("unchecked")
    public <T> T invoke(Object target, Object... args) {
        try {
            return (T) method.invoke(target, args == null ? Reflect.EMPTY_OBJECTS : args);
        } catch (InvocationTargetException error) {
            Throwable targetError = error.getTargetException();
            throw Reflect.sneakyThrow(targetError != null ? targetError : error);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw new ReflectionException("Cannot invoke " + this, error);
        }
    }

    public <T> T invokeStatic(Object... args) {
        return invoke(null, args);
    }

    @Override
    public String toString() {
        return getDeclaringClass().getName() + "." + getName()
                + Arrays.toString(getParameterTypes());
    }
}
