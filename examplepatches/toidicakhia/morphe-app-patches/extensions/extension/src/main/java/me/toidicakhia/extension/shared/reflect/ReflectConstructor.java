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
import java.lang.reflect.InvocationTargetException;

/**
 * An accessible reflective constructor handle. Target constructor exceptions are rethrown
 * unchanged instead of being wrapped in {@link InvocationTargetException}.
 */
public final class ReflectConstructor {

    private final Constructor<?> constructor;

    public static ReflectConstructor of(Constructor<?> constructor) {
        return constructor == null ? null : new ReflectConstructor(constructor);
    }

    ReflectConstructor(Constructor<?> constructor) {
        this.constructor = constructor;
        try {
            constructor.setAccessible(true);
        } catch (Throwable ignored) {
            // Access is checked again when invoked.
        }
    }

    public String getName() {
        return constructor.getName();
    }

    public Class<?> getDeclaringClass() {
        return constructor.getDeclaringClass();
    }

    public Class<?>[] getParameterTypes() {
        return constructor.getParameterTypes();
    }

    public int getParameterCount() {
        return constructor.getParameterCount();
    }

    public int getModifiers() {
        return constructor.getModifiers();
    }

    @SuppressWarnings("unchecked")
    public <T> T newInstance(Object... args) {
        try {
            return (T) constructor.newInstance(args == null ? Reflect.EMPTY_OBJECTS : args);
        } catch (InvocationTargetException error) {
            Throwable targetError = error.getTargetException();
            throw Reflect.sneakyThrow(targetError != null ? targetError : error);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw new ReflectionException("Cannot instantiate " + this, error);
        }
    }

    @Override
    public String toString() {
        return getDeclaringClass().getName() + ".<init>";
    }
}
