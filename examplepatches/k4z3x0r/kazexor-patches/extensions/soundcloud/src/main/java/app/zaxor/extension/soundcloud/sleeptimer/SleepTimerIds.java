// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/sleeptimer/SleepTimerIds.java
// Java / Android API 26+ / Dynamic runtime resource ID resolver for injected TrackMenuItem rows
// Portions derived from 2kshoka/morphe-patches (GPL-3.0).

package app.zaxor.extension.soundcloud.sleeptimer;

import android.content.Context;

import app.zaxor.extension.soundcloud.SoundCloudSettings;

public final class SleepTimerIds {
    private static volatile int sleepTitleId;
    private static volatile int sleepIconId;

    private SleepTimerIds() {
    }

    public static int sleepTitleId() {
        int id = sleepTitleId;
        if (id != 0) return id;
        id = resolve("zaxor_sc_sleep_timer", "string");
        if (id == 0) id = resolve("app_name", "string");
        if (id == 0) return android.R.string.ok;
        sleepTitleId = id;
        return id;
    }

    public static int sleepIconId() {
        int id = sleepIconId;
        if (id != 0) return id;
        id = resolve("zaxor_sc_sleep_timer_icon", "drawable");
        if (id == 0) id = resolve("ic_actions_timer", "drawable");
        if (id == 0) id = resolve("ic_actions_behind_track", "drawable");
        if (id == 0) return android.R.drawable.ic_menu_recent_history;
        sleepIconId = id;
        return id;
    }

    private static int resolve(String name, String type) {
        Context ctx = SoundCloudSettings.getAppContext();
        if (ctx == null) return 0;
        return ctx.getResources().getIdentifier(name, type, ctx.getPackageName());
    }
}
