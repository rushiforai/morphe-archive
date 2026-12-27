package com.theshoqanebi.morphi.agent;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.os.Process;
import android.system.ErrnoException;
import android.system.Os;
import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Ends the app from the agent's own process. */
final class AppStopper {
    private static final int GRACE_MS = 300;
    private static final int WATCH_MS = 1500;

    private final Context context;
    private final ActivityManager activities;

    AppStopper(Context context) {
        this.context = context;
        this.activities = context.getSystemService(ActivityManager.class);
    }

    /** Returns false if a process survived or was started again. */
    boolean stop() throws InterruptedException {
        // Otherwise Android would start a killed app again to show its screen
        // or to continue its service.
        for (ActivityManager.AppTask task : activities.getAppTasks()) {
            try {
                task.finishAndRemoveTask();
            } catch (RuntimeException e) {
                // It ended by itself.
            }
        }
        for (ActivityManager.RunningServiceInfo service : activities.getRunningServices(100)) {
            boolean own = service.service.getPackageName().equals(context.getPackageName());
            if (!own || service.pid == Process.myPid()) continue;
            try {
                context.stopService(new Intent().setComponent(service.service));
            } catch (RuntimeException e) {
                // Its process is killed below in any case.
            }
        }
        Thread.sleep(GRACE_MS);
        Set<Integer> killed = others();
        for (int pid : killed) Process.killProcess(pid);
        Set<Integer> left = killed;
        for (int waited = 0; waited < WATCH_MS; waited += 100) {
            Thread.sleep(100);
            left = others();
            if (!killed.containsAll(left)) return false;
        }
        return left.isEmpty();
    }

    private Set<Integer> others() {
        Set<Integer> result = new HashSet<>();
        List<ActivityManager.RunningAppProcessInfo> running = activities.getRunningAppProcesses();
        if (running != null) {
            for (ActivityManager.RunningAppProcessInfo process : running) {
                if (process.uid == Process.myUid()
                        && Arrays.asList(process.pkgList).contains(context.getPackageName())) {
                    result.add(process.pid);
                }
            }
        }
        String[] packages = context.getPackageManager().getPackagesForUid(Process.myUid());
        if (packages != null && packages.length == 1) addNative(result);
        result.remove(Process.myPid());
        return result;
    }

    /**
     * Programs the app started itself are not in the list above. With a shared
     * user ID they could belong to another app, so they are left out then.
     */
    private static void addNative(Set<Integer> result) {
        String[] names = new File("/proc").list();
        if (names == null) return;
        for (String name : names) {
            if (!name.matches("[0-9]+")) continue;
            try {
                if (Os.stat("/proc/" + name).st_uid == Process.myUid()) {
                    result.add(Integer.parseInt(name));
                }
            } catch (ErrnoException e) {
                // It has ended.
            }
        }
    }
}
