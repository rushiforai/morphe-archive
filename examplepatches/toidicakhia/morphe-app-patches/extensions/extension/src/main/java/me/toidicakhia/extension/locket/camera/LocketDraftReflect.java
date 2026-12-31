/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
// Shared reflective draft finalization, metadata, and CaptureState installation helpers
// for Locket 2.6.2 (used by LocketVideoUpload and LocketDraftController).

package me.toidicakhia.extension.locket.camera;

import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.UUID;
import me.toidicakhia.extension.locket.debug.LocketLogger;

final class LocketDraftReflect {

    static final long MAX_DRAFT_DURATION_MS = 60_000L;

    private LocketDraftReflect() {}

    static Object finalizeDraft(Object draftStore, UUID draftId, UUID session, File pendingImage, File pendingVideo)
            throws Exception {
        // 🐉 video-upload-826f9f
        Class<?> captureClass = Class.forName("mdb");
        Class<?> sourceClass = Class.forName("oo4");
        Object source = sourceClass.getField("a").get(null);
        Object capture = captureClass
                .getConstructor(UUID.class, UUID.class, File.class, File.class, sourceClass)
                .newInstance(draftId, session, pendingImage, pendingVideo, source);

        Class<?> functionClass = Class.forName("kotlin.jvm.functions.Function1");
        Class<?> unitClass = Class.forName("kotlin.Unit");
        Field unitField = null;
        for (String name : new String[] {"INSTANCE", "a"}) {
            try {
                unitField = unitClass.getField(name);
                break;
            } catch (NoSuchFieldException ignored) {
            }
        }
        Object unit = unitField != null ? unitField.get(null) : null;
        InvocationHandler ignoreProgress = (proxy, method, args) -> {
            String name = method.getName();
            if (method.getDeclaringClass() == Object.class) {
                if ("toString".equals(name)) {
                    return "LocketDraftReflectProgress";
                }
                if ("hashCode".equals(name)) {
                    return System.identityHashCode(proxy);
                }
                if ("equals".equals(name)) {
                    return proxy == (args != null && args.length > 0 ? args[0] : null);
                }
            }
            return unit;
        };
        Object callback = Proxy.newProxyInstance(
                LocketDraftReflect.class.getClassLoader(), new Class<?>[] {functionClass}, ignoreProgress);
        Method finalize = draftStore.getClass().getMethod("c", captureClass, functionClass);
        return finalize.invoke(draftStore, capture, callback);
    }

    static Object ensureDraftMetadata(Object draft, long durationMs, String sourceTag, String logTag) {
        long draftDurationMs = durationMs > 0L ? Math.min(durationMs, MAX_DRAFT_DURATION_MS) : 0L;
        try {
            Class<?> cropClass = Class.forName("jib");
            Constructor<?> cropCtor = cropClass.getConstructor(float.class, float.class, float.class);
            Object crop = cropCtor.newInstance(0.5f, 0.5f, 1.0f);

            Class<?> factsClass = Class.forName("fh2");
            Constructor<?> factsCtor = null;
            for (Constructor<?> candidate : factsClass.getDeclaredConstructors()) {
                if (candidate.getParameterCount() == 5) {
                    factsCtor = candidate;
                    break;
                }
            }
            if (factsCtor == null) {
                return draft;
            }
            factsCtor.setAccessible(true);

            Object triggerMethod = null;
            Class<?> triggerClass = cropClass.getClassLoader().loadClass("vm2");
            try {
                // vm2.b is SOFTWARE_TAP in Locket 2.6.2 (enum fields are obfuscated).
                triggerMethod = triggerClass.getField("b").get(null);
            } catch (Throwable ignored) {
                Object[] constants = triggerClass.getEnumConstants();
                if (constants != null && constants.length > 0) {
                    triggerMethod = constants[0];
                }
            }
            Object facts = factsCtor.newInstance(false, true, 1.0f, triggerMethod, null);
            for (Method method : factsClass.getDeclaredMethods()) {
                if ("a".equals(method.getName()) && method.getParameterCount() == 7) {
                    method.setAccessible(true);
                    facts = method.invoke(
                            null,
                            facts,
                            null,
                            null,
                            draftDurationMs > 0L ? Long.valueOf(draftDurationMs) : null,
                            sourceTag,
                            Boolean.FALSE,
                            543);
                    break;
                }
            }

            Class<?> draftClass = draft.getClass();
            for (Method method : draftClass.getDeclaredMethods()) {
                if ("a".equals(method.getName())
                        && method.getParameterCount() == 4
                        && method.getParameterTypes()[3] == int.class) {
                    method.setAccessible(true);
                    return method.invoke(null, draft, crop, facts, 0);
                }
            }
            return draft;
        } catch (Throwable error) {
            try {
                LocketLogger.w(logTag, "Could not attach draft metadata", error);
            } catch (Throwable ignored) {
            }
            return draft;
        }
    }

    static Object[] findStateFlow(Object captureVm, Class<?> captureStateClass) throws Exception {
        // 2.6.2: the VM's um2 CaptureState flow is field "m" (exposed read-only
        // as "n"); field "p" is an unrelated holder flow (null in photo mode).
        // Pick the first candidate flow whose value is an um2.
        Object stateFlow = null;
        Object current = null;
        for (String fieldName : new String[] {"m", "p"}) {
            Object candidate;
            try {
                candidate = readField(captureVm, fieldName);
            } catch (Throwable ignored) {
                continue;
            }
            if (candidate == null) {
                continue;
            }
            try {
                Object inner = readField(candidate, "a");
                if (inner != null && inner.getClass().getMethod("getValue") != null) {
                    candidate = inner;
                }
            } catch (Throwable ignored) {
            }
            Object value = invokeNoArg(candidate, "getValue");
            if (stateFlow == null) {
                stateFlow = candidate;
                current = value;
            }
            if (value != null && (captureStateClass == null || captureStateClass.isInstance(value))) {
                stateFlow = candidate;
                current = value;
                break;
            }
        }
        return new Object[] {stateFlow, current};
    }

    /** The draft and the unfinished capture on the camera screen, for {@link #hasNewerCapture}. */
    static Object[] currentCapture(Object captureVm) throws Exception {
        return captureOf(findStateFlow(captureVm, Class.forName("um2"))[1]);
    }

    private static Object[] captureOf(Object state) throws Exception {
        return new Object[] {readField(state, "d"), readField(state, "m")};
    }

    static boolean hasNewerCapture(Object[] before, Object[] now) {
        for (int i = 0; i < now.length; i++) {
            if (now[i] != null && now[i] != before[i]) {
                return true;
            }
        }
        return false;
    }

    static void installDraft(Object captureVm, Object draft, Bitmap preview, long durationMs) throws Exception {
        installDraft(captureVm, draft, preview, durationMs, null);
    }

    /** With {@code before}, fails instead of replacing a capture made since then. */
    static void installDraft(Object captureVm, Object draft, Bitmap preview, long durationMs, Object[] before)
            throws Exception {
        while (!tryInstallDraft(captureVm, draft, preview, durationMs, before)) {
            // The state changed between reading and writing it.
        }
    }

    private static boolean tryInstallDraft(Object captureVm, Object draft, Bitmap preview, long durationMs,
            Object[] before) throws Exception {
        Class<?> captureStateClass = Class.forName("um2");
        Object[] flowAndState = findStateFlow(captureVm, captureStateClass);
        Object stateFlow = flowAndState[0];
        Object current = flowAndState[1];
        if (stateFlow == null || current == null) {
            throw new IllegalStateException("CaptureState MutableStateFlow unavailable");
        }
        if (before != null && hasNewerCapture(before, captureOf(current))) {
            throw new IllegalStateException("A newer capture is on screen");
        }

        Class<?> draftClass = Class.forName("sb9");
        Class<?> provisionalClass = Class.forName("w4c");
        Class<?> phaseClass = Class.forName("gkg");
        Method copy = captureStateClass.getMethod("a", captureStateClass, boolean.class, draftClass, Long.class,
                Bitmap.class, provisionalClass, phaseClass, boolean.class, int.class);

        int keepMask = 2 | 4 | 16 | 32 | 4096 | 32768 | 131072;
        Object next = copy.invoke(
                null,
                current,
                false,
                draft,
                durationMs > 0L ? Long.valueOf(durationMs) : null,
                preview,
                null,
                null,
                false,
                keepMask);
        Method set = stateFlow.getClass().getMethod("m", Object.class, Object.class);
        // Compare-and-set; a null expected value always writes.
        return !Boolean.FALSE.equals(set.invoke(stateFlow, before == null ? null : current, next));
    }

    static long probeDurationMs(File video) {
        MediaMetadataRetriever metadata = new MediaMetadataRetriever();
        try {
            metadata.setDataSource(video.getAbsolutePath());
            String value = metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            return value == null ? 0L : Math.max(0L, Long.parseLong(value));
        } catch (Throwable ignored) {
            return 0L;
        } finally {
            try {
                metadata.release();
            } catch (Throwable ignored) {
            }
        }
    }

    static Object readField(Object target, String name) throws Exception {
        if (target == null) {
            return null;
        }
        Field field = target.getClass().getField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    static UUID readUuidField(Object target, String name) {
        try {
            Object value = readField(target, name);
            return value instanceof UUID ? (UUID) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static Object invokeNoArg(Object target, String name) throws Exception {
        Method method = target.getClass().getMethod(name);
        method.setAccessible(true);
        return method.invoke(target);
    }

    static Object invokeFunction0(Object function) throws Exception {
        if (function == null) {
            return null;
        }
        Method method = function.getClass().getMethod("invoke");
        method.setAccessible(true);
        return method.invoke(function);
    }

    static void deleteTreeQuietly(File file) {
        if (file == null) {
            return;
        }
        try {
            if (file.isDirectory()) {
                File[] children = file.listFiles();
                if (children != null) {
                    for (File child : children) {
                        deleteTreeQuietly(child);
                    }
                }
            }
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        } catch (Throwable ignored) {
        }
    }
}
