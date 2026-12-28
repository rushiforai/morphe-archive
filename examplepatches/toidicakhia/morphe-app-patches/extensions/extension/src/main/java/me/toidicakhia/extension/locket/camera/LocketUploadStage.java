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
package me.toidicakhia.extension.locket.camera;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Follows Locket's own upload queue. Every stage change builds a new queued upload ({@code Ly3e;}),
 * so its constructor tells when a Locket has really been published.
 */
public final class LocketUploadStage {

    /** Told once, off the main thread, how the upload ended. */
    public interface Listener {
        void onFinished(boolean published);
    }

    private static final String TAG = "LocketUploadStage";
    private static final Map<String, Listener> WAITING = new ConcurrentHashMap<>();

    private LocketUploadStage() {}

    public static void watch(UUID draftId, Listener listener) {
        WAITING.put(draftId.toString(), listener);
    }

    public static void forget(UUID draftId) {
        if (draftId != null) {
            WAITING.remove(draftId.toString());
        }
    }

    /** Hook at the end of the queued upload constructor: a = draft id, m = stage. */
    public static void onUpload(Object upload) {
        if (WAITING.isEmpty() || upload == null) {
            return;
        }
        try {
            Object id = read(upload, "a");
            Object stage = read(upload, "m");
            if (!(stage instanceof Enum) || id == null || !WAITING.containsKey(id.toString())) {
                return;
            }
            String name = ((Enum<?>) stage).name();
            LocketLogger.i(TAG, "Upload stage " + name);
            Boolean published = outcome(name);
            Listener listener = published == null ? null : WAITING.remove(id.toString());
            if (listener != null) {
                listener.onFinished(published);
            }
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Upload stage unavailable", error);
        }
    }

    /** Null while Locket is still working on it, including its own retries. */
    static Boolean outcome(String stage) {
        switch (stage) {
            case "PUBLISHED":
                return Boolean.TRUE;
            case "REJECTED":
            case "FAILED":
            case "CANCELLED":
            case "PAUSED_AUTH":
            case "OUTCOME_UNKNOWN":
                return Boolean.FALSE;
            default:
                return null;
        }
    }

    private static Object read(Object target, String name) throws ReflectiveOperationException {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    static void resetForTest() {
        WAITING.clear();
    }
}
