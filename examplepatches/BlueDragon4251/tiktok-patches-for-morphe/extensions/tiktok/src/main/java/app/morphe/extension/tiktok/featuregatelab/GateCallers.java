/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 * Forked from: https://github.com/icysymmetra/tiktok-patches-for-morphe
 */
package app.morphe.extension.tiktok.featuregatelab;

/** Identify the origin of a read without relying on minified class names. */
final class GateCallers {
    private static final String SETTINGS = "com.bytedance.ies.abmock.SettingsManager";
    private static final int MAX_GAP = 3;

    private GateCallers() {
    }

    /** The first host frame is the getter into which the patch inserted the call. */
    private static int firstGetter(StackTraceElement[] frames) {
        for (int i = 0; i < frames.length; ++i) {
            String name = frames[i].getClassName();
            if (!name.startsWith("app.morphe.extension.tiktok.featuregatelab.")
                    && !name.equals("java.lang.Thread") && !name.equals("dalvik.system.VMStack")) {
                return i;
            }
        }
        return -1;
    }

    /** A getter with a default delegates through a cache to the getter without one. */
    static boolean nestedSettingsRead(StackTraceElement[] frames) {
        int getter = firstGetter(frames);
        if (getter < 0 || !SETTINGS.equals(frames[getter].getClassName())) return false;
        int limit = Math.min(frames.length, getter + MAX_GAP + 2);
        for (int i = getter + 1; i < limit; ++i) {
            if (SETTINGS.equals(frames[i].getClassName())) return true;
        }
        return false;
    }

    private static boolean namedGetter(String name) {
        return SETTINGS.equals(name)
                || "com.bytedance.android.live_settings.SettingsManager".equals(name)
                || "com.ss.android.vesdk.VEConfigCenter".equals(name)
                || "com.ss.android.ugc.aweme.video.simplayer.PlayerSettingServiceImpl".equals(name)
                || "com.ss.android.ugc.tiktok.pns.activitycenter.EnterActivityCenterAction".equals(name);
    }

    static String caller(StackTraceElement[] frames, boolean includeLocation) {
        int first = firstGetter(frames);
        if (first < 0) return "unknown";
        String owner = frames[first].getClassName();
        int last = first;
        for (int i = first + 1; i < frames.length && i <= last + MAX_GAP + 1; ++i) {
            String name = frames[i].getClassName();
            if (owner.equals(name) || namedGetter(name)) last = i;
        }
        for (int i = last + 1; i < frames.length; ++i) {
            StackTraceElement frame = frames[i];
            String name = frame.getClassName();
            if (name.startsWith("kotlin.") && !name.startsWith("kotlin.jvm.internal.")) continue;
            String caller = name + "#" + frame.getMethodName();
            return includeLocation ? caller + "(" + frame.getFileName() + ":" + frame.getLineNumber() + ")" : caller;
        }
        return "unknown";
    }
}
