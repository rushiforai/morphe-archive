/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted from jizzy002 (SysAdminDoc/HushGram#1040) for Melo.
 * See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.morphe.extension.instagram.patches.download;

import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Logger;

/**
 * Adds Instagram's native Save menu action when long-pressing plain gallery photos and videos in
 * direct messages. Ephemeral / visual media (view once or replayable) are explicitly excluded.
 */
@SuppressWarnings("unused")
public final class DmMediaSave {
    private DmMediaSave() {
    }

    interface Native {
        boolean hasPlainMedia(Object message);

        Object visualMedia(Object message);
    }

    private static final Native NATIVE = new Native() {
        @Override
        public boolean hasPlainMedia(Object message) {
            return DmMediaSave.hasPlainMedia(message);
        }

        @Override
        public Object visualMedia(Object message) {
            return DmMediaSave.visualMedia(message);
        }
    };

    public static boolean offer(int allowed, Object message) {
        return offer(allowed != 0, message, NATIVE);
    }

    static boolean offer(boolean allowed, Object message, Native reads) {
        if (allowed) return true;
        try {
            if (message == null || !Pref.dmMediaSave()) return false;
            if (!reads.hasPlainMedia(message)) return false;
            return reads.visualMedia(message) == null;
        } catch (Throwable failure) {
            Logger.printException(() -> "DmMediaSave offer failure", failure);
            return false;
        }
    }

    /** Rewritten at patch time by SaveDmMediaPatch. */
    @SuppressWarnings({"unused", "SameReturnValue"})
    public static boolean hasPlainMedia(Object message) {
        return false;
    }

    /** Rewritten at patch time by SaveDmMediaPatch. */
    @SuppressWarnings({"unused", "SameReturnValue"})
    public static Object visualMedia(Object message) {
        return null;
    }
}
