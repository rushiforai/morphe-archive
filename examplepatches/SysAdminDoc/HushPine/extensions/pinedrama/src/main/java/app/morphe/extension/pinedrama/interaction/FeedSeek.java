/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.extension.pinedrama.interaction;

import app.morphe.extension.shared.Logger;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Where the playing video is, and how to move it.
 *
 * <p>PineDrama's {@code PlayerController} kept its name and so did its progress callback, which
 * runs several times a second while a video plays and carries the position, the length and the
 * id of the video they belong to. The getter for the player the seekbar drags did not: TikTok
 * calls it {@code getPlayerManager()} and each PineDrama build renames it, so it is found by its
 * shape instead, the one method on the controller that takes nothing and hands back a type with
 * {@code seek(float)}. That {@code seek(float percentage)} kept its name and takes a percentage
 * from 0 to 100, while progress positions and lengths are milliseconds. The interface declaring
 * it is renamed too, so that call also goes through reflection on whichever concrete class the
 * manager turns out to be.
 *
 * <p>The id is the point. A post that never reports progress, a photo post or a paused ad,
 * leaves the last video's controller sitting here, and a press would move something that is
 * no longer on screen. So the seek says which video it means and is refused if that is not
 * the one the ticks describe.
 */
public final class FeedSeek {
    private static volatile WeakReference<Object> player = new WeakReference<>(null);
    private static volatile String source;
    private static volatile long positionMs;
    private static volatile long durationMs;
    private static Class<?> seekOwner;
    private static Method seekMethod;
    private static Class<?> managerOwner;
    private static Method managerGetter;

    private FeedSeek() {}

    /**
     * {@code PlayerController.onPlayProgressChange(sourceId, position, duration)}. The source
     * id is the video's own id. A tick with no id belongs to a player holding nothing, and a
     * length of zero leaves a seek with nothing to clamp against, so neither is worth keeping.
     */
    public static void recordProgress(Object controller, String sourceId, long position, long duration) {
        if (controller == null || sourceId == null || sourceId.isEmpty() || duration <= 0) return;
        player = new WeakReference<>(controller);
        source = sourceId;
        positionMs = position;
        durationMs = duration;
    }

    /**
     * Where {@code videoId} was at its last progress tick, in milliseconds, or -1 when the ticks
     * describe another video or none at all. Ticks come several times a second, so it can trail
     * the picture by a fraction of one.
     */
    static long positionOf(String videoId) {
        String playing = source;
        if (videoId == null || playing == null || !playing.equals(videoId) || durationMs <= 0) return -1;
        return positionMs;
    }

    /**
     * Moves {@code videoId} by {@code deltaMs}, kept inside its length. False when that is not
     * the video the player has been reporting, which is the case for anything that scrolled
     * past without ever playing.
     */
    static boolean seekBy(String videoId, long deltaMs) {
        Object controller = player.get();
        String playing = source;
        if (controller == null || durationMs <= 0) return false;
        if (videoId == null || playing == null || !playing.equals(videoId)) return false;

        long target = positionMs + deltaMs;
        if (target < 0) target = 0;
        // A millisecond short of the end, because landing on the end finishes the video.
        if (target >= durationMs) target = durationMs - 1;

        Object manager = managerOf(controller);
        if (manager == null || !seek(manager, target)) return false;

        // A second press counts from where the first one landed. The progress tick that would
        // say so has not arrived yet.
        positionMs = target;
        return true;
    }

    /** Drops the last video's ticks, for tests that need a player holding nothing. */
    static void forget() {
        player = new WeakReference<>(null);
        source = null;
        positionMs = 0;
        durationMs = 0;
    }

    private static Object managerOf(Object controller) {
        Method getter = managerGetter(controller.getClass());
        if (getter == null) return null;
        try {
            return getter.invoke(controller);
        } catch (Exception exception) {
            Logger.printException(() -> "Could not get the playing video's player", exception);
            return null;
        }
    }

    /**
     * The controller's player getter, remembered for the one class the controller is: the one
     * method that takes nothing and returns a type with {@code seek(float)}, in the class or the
     * ones it extends. Null when none fits, or when two differently named methods do, so a build
     * that reshuffles the controller seeks nothing rather than something else.
     */
    private static Method managerGetter(Class<?> type) {
        if (type == managerOwner) return managerGetter;
        managerOwner = type;
        managerGetter = null;
        Method found = null;
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            Method[] methods;
            try {
                methods = current.getDeclaredMethods();
            } catch (Throwable throwable) {
                Logger.printInfo(() -> "Could not read the methods of " + type.getName());
                return null;
            }
            for (Method method : methods) {
                if (method.getParameterTypes().length != 0 || method.isSynthetic()
                        || Modifier.isStatic(method.getModifiers()) || !hasSeek(method.getReturnType())) {
                    continue;
                }
                // A subclass's override of the same method comes first and is the one to keep.
                if (found == null) {
                    found = method;
                } else if (!found.getName().equals(method.getName())) {
                    String first = found.getName();
                    Logger.printInfo(() -> type.getName() + " has two player getters, " + first
                            + " and " + method.getName() + ", so seeking stays off");
                    return null;
                }
            }
        }
        if (found == null) {
            Logger.printInfo(() -> type.getName() + " has no player getter, so seeking stays off");
            return null;
        }
        try {
            found.setAccessible(true);
        } catch (Throwable ignored) {
            // A public getter needs no access change.
        }
        managerGetter = found;
        return found;
    }

    private static boolean hasSeek(Class<?> type) {
        if (type.isPrimitive() || type.isArray()) return false;
        try {
            type.getMethod("seek", float.class);
            return true;
        } catch (Throwable notThere) {
            return false;
        }
    }

    private static boolean seek(Object manager, long targetMs) {
        try {
            Method method = seekMethod(manager.getClass());
            if (method == null) return false;
            // Native 0MhE's seekbar uses target / duration * 100 before 0MI0.seek(F).
            method.invoke(manager, (float) targetMs / durationMs * 100f);
            return true;
        } catch (Exception exception) {
            Logger.printException(() -> "Could not seek the playing video", exception);
            return false;
        }
    }

    /**
     * Remembered for the one class the manager is, which does not change while the app runs.
     * Only ever reached from the gesture, so from the main thread.
     */
    private static Method seekMethod(Class<?> type) {
        if (type == seekOwner) return seekMethod;
        seekOwner = type;
        seekMethod = null;
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod("seek", float.class);
                method.setAccessible(true);
                seekMethod = method;
                break;
            } catch (NoSuchMethodException ignored) {
                // keep climbing
            } catch (Throwable ignored) {
                break;
            }
        }
        return seekMethod;
    }
}
