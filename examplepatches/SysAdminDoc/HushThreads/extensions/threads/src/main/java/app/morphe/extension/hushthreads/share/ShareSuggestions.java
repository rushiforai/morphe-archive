/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.share;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.Setting;

/**
 * The people Threads suggests on the share sheet.
 *
 * <p>Until something is typed, the sheet lists the chats the account has, one-on-one ones included,
 * and in between them people Threads thinks the post may be for. The patch hands the finished list
 * to {@link #people} right before the sheet gets it, and with the switch on the people are left
 * out. The chats keep their order.
 *
 * <p>Threads keeps its own list, in memory and on disk, as it came. So typing a name still finds
 * anyone, and with the switch off again the next list has the people back.
 *
 * <p>Off, paused, before the settings are ready, or a failure in here, and the list goes back as it
 * came. Each list reads the switch, so no restart is needed.
 */
public final class ShareSuggestions {
    static final String TAKEN_OUT = "suggested people taken out";
    /** Counted once for each list that had nobody to take out. */
    static final String NOBODY = "lists without suggested people";
    /** Prefix for a refusal's count label; one label per fixed reason from offBecause(). */
    static final String LEFT_TO_THREADS = "left to Threads: ";
    /** The step a failure is reported under. */
    static final String FILTER = "take people off the share sheet";

    private ShareSuggestions() { }

    /** Where Threads is about to hand the share sheet its list. Never throws. */
    public static Iterable<?> people(Iterable<?> list) {
        try {
            HookStatus.invoked(FamilyNames.HIDE_SHARE_SUGGESTIONS);
            String off = offBecause();
            if (off != null) {
                HookStatus.counted(FamilyNames.HIDE_SHARE_SUGGESTIONS, LEFT_TO_THREADS + off);
                return list;
            }
            return withoutPeople(list);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_SHARE_SUGGESTIONS, FILTER, failure);
            return list;
        }
    }

    /** [list] itself when there's nobody to take out, else a copy without the people. */
    private static Iterable<?> withoutPeople(Iterable<?> list) {
        if (list == null) return null;
        List<Object> kept = new ArrayList<>();
        int people = 0;
        for (Object entry : list) {
            if (isPerson(entry)) people++;
            else kept.add(entry);
        }
        if (people == 0) {
            HookStatus.counted(FamilyNames.HIDE_SHARE_SUGGESTIONS, NOBODY);
            return list;
        }
        for (int i = 0; i < people; i++) HookStatus.counted(FamilyNames.HIDE_SHARE_SUGGESTIONS, TAKEN_OUT);
        return kept;
    }

    /** Whether an entry is a person rather than a chat. The patch writes the check in. */
    static boolean isPerson(Object entry) {
        return false;
    }

    /** Why the switch doesn't apply now, or null when it's on. Reads no setting before they're ready. */
    private static String offBecause() {
        if (!Utils.settingsReady()) return "settings not ready";
        if (!Settings.HIDE_SHARE_SUGGESTIONS.get()) return Setting.isPaused() ? "HushThreads paused" : "switch off";
        return null;
    }
}
