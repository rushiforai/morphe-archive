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

/**
 * JVM-only allocation helper for unit tests that need instances of Android or
 * production classes without running their constructors.
 */
public final class TestReflect {

    private TestReflect() {}

    @SuppressWarnings("unchecked")
    public static <T> T allocateInstance(Class<T> type) {
        try {
            Class<?> unsafeClass = Reflect.loadClass("sun.misc.Unsafe");
            Object unsafe = Reflect.declaredField(unsafeClass, "theUnsafe").getStatic();
            return (T) Reflect.method(unsafeClass, "allocateInstance", Class.class).invoke(unsafe, type);
        } catch (Throwable error) {
            throw new AssertionError("Unable to allocate " + type.getName(), error);
        }
    }
}
