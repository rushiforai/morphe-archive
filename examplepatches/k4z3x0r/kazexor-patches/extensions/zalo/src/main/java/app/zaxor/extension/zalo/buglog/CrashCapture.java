/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.buglog;

/**
 * Default uncaught-exception handler that writes the crash to the bug log, then hands it to the
 * handler that was installed before it so Zalo's own crash reporting and the system crash dialog
 * behave exactly as without the patch.
 *
 * <p>Zalo and its crash SDKs install their own handlers after {@code attachBaseContext}, and one
 * branch of Zalo's handler calls {@code System.exit} without delegating. So the handler is
 * re-wrapped on top whenever an activity is created or resumed, and each throwable is logged once
 * even if it passes through several of our wrappers in the chain. The info/warning lines buffered
 * in memory (detailed logging off) are written first, synchronously, so the lead-up survives.
 *
 * <p>The crash line names the patches involved: {@code [patched-by: ...]} for patches that modified
 * a Zalo method on the stack, {@code [zaxor: ...]} for patches whose extension code is on it.
 */
final class CrashCapture implements Thread.UncaughtExceptionHandler {
    private static volatile Throwable lastLogged;

    private final Thread.UncaughtExceptionHandler next;

    private CrashCapture(Thread.UncaughtExceptionHandler next) {
        this.next = next;
    }

    static void ensureInstalled() {
        try {
            Thread.UncaughtExceptionHandler current = Thread.getDefaultUncaughtExceptionHandler();
            if (current instanceof CrashCapture) return;
            Thread.setDefaultUncaughtExceptionHandler(new CrashCapture(current));
        } catch (Throwable ignored) {
            // A SecurityManager or a hostile handler must not break startup.
        }
    }

    @Override
    public void uncaughtException(Thread thread, Throwable failure) {
        try {
            String tName = thread != null ? thread.getName() : "unknown";
            boolean isMain = "main".equals(tName);
            try {
                android.os.Looper mainLooper = android.os.Looper.getMainLooper();
                if (mainLooper != null && thread != null) {
                    isMain = (thread == mainLooper.getThread());
                }
            } catch (Throwable ignored) { }
            if (app.zaxor.extension.zalo.backup.MapsMicroG.isMicrogVtmTeardownNpe(tName, isMain, failure)) {
                ZaxorLog.w(Patch.GOOGLE_MAPS_VIA_MICROG, "MapsMicroG",
                    "Contained MicroG VTM GLThread teardown NPE on " + tName);
                return;
            }
            if (failure != lastLogged) {
                lastLogged = failure;
                String labels = ZaxorLog.attribution().labels(Attribution.framesOf(failure));
                ZaxorLog.fileNow('E', Patch.CORE, "CrashCapture", "uncaught exception in thread \"" + tName + "\"" + labels, failure);
            }
        } catch (Throwable ignored) {
            // Fall through to the original handler no matter what.
        }
        if (next != null) {
            next.uncaughtException(thread, failure);
        } else {
            android.os.Process.killProcess(android.os.Process.myPid());
            System.exit(10);
        }
    }
}
