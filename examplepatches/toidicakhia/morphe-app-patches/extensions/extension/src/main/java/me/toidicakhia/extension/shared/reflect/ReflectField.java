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

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * An accessible reflective field handle. Resolved once through {@link Reflect}, then reused
 * without repeating lookups or {@code setAccessible(true)}.
 */
public final class ReflectField {

    private final Field field;

    public static ReflectField of(Field field) {
        return field == null ? null : new ReflectField(field);
    }

    ReflectField(Field field) {
        this.field = field;
        try {
            field.setAccessible(true);
        } catch (Throwable ignored) {
            // Access is checked again when read or written.
        }
    }

    public String getName() {
        return field.getName();
    }

    public Class<?> getDeclaringClass() {
        return field.getDeclaringClass();
    }

    public Class<?> getType() {
        return field.getType();
    }

    public int getModifiers() {
        return field.getModifiers();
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
        return field.isSynthetic();
    }

    public boolean isStatic() {
        return Modifier.isStatic(field.getModifiers());
    }

    public boolean isFinal() {
        return Modifier.isFinal(field.getModifiers());
    }

    public boolean isEnumConstant() {
        return field.isEnumConstant();
    }

    @SuppressWarnings("unchecked")
    public <T> T get(Object target) {
        try {
            return (T) field.get(target);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw failure("read", error);
        }
    }

    public <T> T getStatic() {
        return get(null);
    }

    public boolean getBoolean(Object target) {
        try {
            return field.getBoolean(target);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw failure("read boolean", error);
        }
    }

    public byte getByte(Object target) {
        try {
            return field.getByte(target);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw failure("read byte", error);
        }
    }

    public char getChar(Object target) {
        try {
            return field.getChar(target);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw failure("read char", error);
        }
    }

    public short getShort(Object target) {
        try {
            return field.getShort(target);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw failure("read short", error);
        }
    }

    public int getInt(Object target) {
        try {
            return field.getInt(target);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw failure("read int", error);
        }
    }

    public long getLong(Object target) {
        try {
            return field.getLong(target);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw failure("read long", error);
        }
    }

    public float getFloat(Object target) {
        try {
            return field.getFloat(target);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw failure("read float", error);
        }
    }

    public double getDouble(Object target) {
        try {
            return field.getDouble(target);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw failure("read double", error);
        }
    }

    public void set(Object target, Object value) {
        try {
            field.set(target, value);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw failure("write", error);
        }
    }

    public void setStatic(Object value) {
        set(null, value);
    }

    public void setBoolean(Object target, boolean value) {
        try {
            field.setBoolean(target, value);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw failure("write boolean", error);
        }
    }

    public void setByte(Object target, byte value) {
        try {
            field.setByte(target, value);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw failure("write byte", error);
        }
    }

    public void setChar(Object target, char value) {
        try {
            field.setChar(target, value);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw failure("write char", error);
        }
    }

    public void setShort(Object target, short value) {
        try {
            field.setShort(target, value);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw failure("write short", error);
        }
    }

    public void setInt(Object target, int value) {
        try {
            field.setInt(target, value);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw failure("write int", error);
        }
    }

    public void setLong(Object target, long value) {
        try {
            field.setLong(target, value);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw failure("write long", error);
        }
    }

    public void setFloat(Object target, float value) {
        try {
            field.setFloat(target, value);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw failure("write float", error);
        }
    }

    public void setDouble(Object target, double value) {
        try {
            field.setDouble(target, value);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw failure("write double", error);
        }
    }

    private ReflectionException failure(String action, Throwable cause) {
        return new ReflectionException("Cannot " + action + " field " + this, cause);
    }

    @Override
    public String toString() {
        return getDeclaringClass().getName() + "." + getName();
    }
}
