/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.notifications;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.Setting;

/**
 * The accounts to follow and suggested threads Threads mixes into Activity.
 *
 * <p>Meta's servers send Activity as three lists of entries, and each entry carries the name of its
 * kind, the same name its push notification has. The patch hands every list to {@link #entries} as
 * Threads reads it, before Threads drops the sections that are empty, so a section holding only
 * suggestions goes away with its heading. The entries that stay keep their order.
 *
 * <p>Only the kinds that suggest something are taken out. Threads sends more in the same "From
 * Threads" group whose names don't say whether they're about you, and those stay. Diagnostics counts
 * them by name, so a report shows which ones an account gets.
 *
 * <p>Off, paused, before the settings are ready, or a failure in here, and the list goes back as it
 * came. Each time Activity loads reads the switch, so no restart is needed.
 */
public final class ActivitySuggestions {
    static final String FOLLOWS = "follow suggestions taken out";
    static final String THREADS = "suggested threads taken out";
    static final String NAMELESS = "entries without a name";
    /** Prefix of the count of a kind that stays, followed by one of {@link #UNSURE}. */
    static final String LEFT_IN = "left in: ";
    /** Prefix for a refusal's count label; one label per fixed reason from offBecause(). */
    static final String LEFT_TO_THREADS = "left to Threads: ";
    /** The step a failure is reported under. */
    static final String FILTER = "take suggestions out of Activity";

    /** Threads' names for the entries that suggest something, and what each is counted as. */
    private static final Map<String, String> SUGGESTIONS = suggestions();

    /** Names from the same group that may be about you, so they stay and are only counted. */
    private static final Map<String, String> UNSURE = unsure();

    private ActivitySuggestions() { }

    /** Where Threads has just read one of Activity's lists off the server's answer. Never throws. */
    public static List<?> entries(List<?> entries) {
        try {
            HookStatus.invoked(FamilyNames.HIDE_ACTIVITY_SUGGESTIONS);
            String off = offBecause();
            if (off != null) {
                HookStatus.counted(FamilyNames.HIDE_ACTIVITY_SUGGESTIONS, LEFT_TO_THREADS + off);
                return entries;
            }
            return withoutSuggestions(entries);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_ACTIVITY_SUGGESTIONS, FILTER, failure);
            return entries;
        }
    }

    /** [entries] itself when nothing in it is a suggestion, else a copy without them. */
    private static List<?> withoutSuggestions(List<?> entries) {
        if (entries == null || entries.isEmpty()) return entries;
        List<Object> kept = new ArrayList<>(entries.size());
        for (Object entry : entries) {
            String name = entryName(entry);
            String taken = SUGGESTIONS.get(name);
            if (taken != null) {
                HookStatus.counted(FamilyNames.HIDE_ACTIVITY_SUGGESTIONS, taken);
                continue;
            }
            String unsure = name == null ? NAMELESS : UNSURE.get(name);
            if (unsure != null) HookStatus.counted(FamilyNames.HIDE_ACTIVITY_SUGGESTIONS, unsure);
            kept.add(entry);
        }
        return kept.size() == entries.size() ? entries : kept;
    }

    /** Threads' name for the kind of an entry, or null when it has none. The patch writes the read in. */
    static String entryName(Object entry) {
        return null;
    }

    private static Map<String, String> suggestions() {
        Map<String, String> names = new HashMap<>();
        names.put("text_post_app_people_you_may_follow", FOLLOWS);
        names.put("text_post_app_unconnected_daily_digest", THREADS);
        names.put("threads_app_daily_digest", THREADS);
        return Collections.unmodifiableMap(names);
    }

    private static Map<String, String> unsure() {
        Map<String, String> names = new HashMap<>();
        for (String name : new String[] {
                "text_post_app_strong_starts",
                "text_post_app_location_digest",
                "text_post_app_connected_conversation_digest",
                "text_post_app_hello_world",
                "threads_app_churn_reminders",
                "text_post_app_resurrected_user_post",
                "text_post_app_private_follow_request_reminder",
                "text_post_app_ig_friend_joined",
        }) {
            names.put(name, LEFT_IN + name);
        }
        return Collections.unmodifiableMap(names);
    }

    /** Why the switch doesn't apply now, or null when it's on. Reads no setting before they're ready. */
    private static String offBecause() {
        if (!Utils.settingsReady()) return "settings not ready";
        if (!Settings.HIDE_ACTIVITY_SUGGESTIONS.get()) return Setting.isPaused() ? "HushThreads paused" : "switch off";
        return null;
    }
}
