package app.template.extension.zalo.update;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiBuildInfo;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.settings.SearchIndex;

/**
 * Shows the {@link WhatsNew} entries the user has not seen, once, after an update, and as the last page
 * the release notes of the new patch-bundle version (also alone, after an update with no new entry). Same rules as
 * {@link StarPrompt}: Zalo's launcher Activity only, never during a call, at most one Nezumi dialog per
 * session; it comes first (about 1.5 seconds after the resume), so the update and star dialogs then
 * stay away for the session. A fresh install sees nothing: every entry is marked seen on its first
 * launch. No network access.
 */
public final class WhatsNewPrompt {
    private WhatsNewPrompt() { }

    private static final String TAG = "WhatsNew";
    private static final long SHOW_DELAY_MS = 1500;
    /** Most pages in one carousel; older unseen entries are marked seen without a page. */
    static final int MAX_ENTRIES = 5;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static WeakReference<Activity> resumed = new WeakReference<>(null);
    private static boolean scheduled;
    /** Shown, or found nothing to show, this session. */
    private static boolean done;

    /** Main process only, from {@link UpdateChecker#install}, before {@link StarPrompt#init}. */
    static void init(Context context) {
        try {
            SharedPreferences prefs = NezumiPrefs.of(context);
            // No first-launch record from any earlier Nezumi build: a fresh install, nothing is "new".
            if (!prefs.contains(NezumiPrefs.STAR_FIRST_LAUNCH) && !prefs.contains(NezumiPrefs.WHATS_NEW_SEEN)) {
                markSeen(context, WhatsNew.ALL);
                recordVersion(context);
            }
        } catch (Throwable failure) {
            NezumiLog.swallowed(Patch.CORE, TAG, "init failed", failure);
        }
    }

    static void onResumed(Activity activity) {
        try {
            resumed = new WeakReference<>(activity);
            if (done || scheduled || !eligible(activity)) return;
            scheduled = true;
            MAIN.postDelayed(() -> {
                scheduled = false;
                try {
                    Activity current = resumed.get();
                    if (done || current != activity || !eligible(activity)) return;
                    List<WhatsNew.Entry> entries = unseen(activity);
                    String notes = newNotes(activity);
                    done = true;
                    // Seen at once (entries over the cap too): a crash or a kill while it is open does not
                    // repeat it next launch.
                    recordVersion(activity);
                    if (entries.isEmpty() && notes == null) return;
                    UpdateChecker.shownThisSession = true;
                    markSeen(activity, entries);
                    WhatsNewDialog.show(activity, newest(entries), notes, UpdateChecker.installedVersion());
                } catch (Throwable failure) {
                    NezumiLog.swallowed(Patch.CORE, TAG, "show failed", failure);
                }
            }, SHOW_DELAY_MS);
        } catch (Throwable failure) {
            NezumiLog.swallowed(Patch.CORE, TAG, "resume hook failed", failure);
        }
    }

    static void onPaused(Activity activity) {
        if (resumed.get() == activity) resumed = new WeakReference<>(null);
    }

    /** Long-press on the "Nezumi Patches" row: every entry, seen or not, patch applied or not. */
    public static void showAll(Context context) {
        try {
            WhatsNewDialog.show(context, newest(WhatsNew.ALL), releaseNotes(), UpdateChecker.installedVersion());
        } catch (Throwable failure) {
            NezumiLog.e(Patch.CORE, TAG, "replay failed", failure);
        }
    }

    private static boolean eligible(Activity activity) {
        if (UpdateChecker.shownThisSession || !UpdateChecker.isUsable(activity)) return false;
        return StarPrompt.isLauncher(activity) && !StarPrompt.inCall(activity);
    }

    /** Unseen entries whose patch this APK has, in registry order. */
    static List<WhatsNew.Entry> unseen(Context context) {
        Set<String> seen = seen(context);
        List<WhatsNew.Entry> entries = new ArrayList<>();
        for (WhatsNew.Entry entry : WhatsNew.ALL) {
            if (seen.contains(entry.id)) continue;
            if (entry.settingsKey != null && !SearchIndex.isApplied(entry.settingsKey)) continue;
            if (entry.patchId != null && !NezumiLog.isPatchApplied(entry.patchId)) continue;
            entries.add(entry);
        }
        return entries;
    }

    /** This bundle's release notes when What's new has not run with this version yet, else null. */
    private static String newNotes(Context context) {
        String version = UpdateChecker.installedVersion();
        if ("unknown".equals(version)) return null;
        if (version.equals(NezumiPrefs.of(context).getString(NezumiPrefs.WHATS_NEW_VERSION, null))) return null;
        return releaseNotes();
    }

    /** The baked release notes, or null when the bundle has none worth a page. */
    private static String releaseNotes() {
        String notes = NezumiBuildInfo.releaseNotes();
        return notes == null || Changelog.parse(notes).isEmpty() ? null : notes;
    }

    private static void recordVersion(Context context) {
        String version = UpdateChecker.installedVersion();
        if (!"unknown".equals(version)) {
            NezumiPrefs.of(context).edit().putString(NezumiPrefs.WHATS_NEW_VERSION, version).apply();
        }
    }

    /** The first {@link #MAX_ENTRIES} of {@code entries}: the newest, as the registry lists newest first. */
    static List<WhatsNew.Entry> newest(List<WhatsNew.Entry> entries) {
        return entries.size() <= MAX_ENTRIES ? entries : new ArrayList<>(entries.subList(0, MAX_ENTRIES));
    }

    private static Set<String> seen(Context context) {
        try {
            Set<String> stored = NezumiPrefs.of(context).getStringSet(NezumiPrefs.WHATS_NEW_SEEN, null);
            // A copy: the set getStringSet returns must not be modified.
            return stored == null ? new HashSet<>() : new HashSet<>(stored);
        } catch (ClassCastException wrongType) {
            return new HashSet<>();
        }
    }

    private static void markSeen(Context context, Collection<WhatsNew.Entry> entries) {
        Set<String> seen = seen(context);
        for (WhatsNew.Entry entry : entries) seen.add(entry.id);
        NezumiPrefs.of(context).edit().putStringSet(NezumiPrefs.WHATS_NEW_SEEN, seen).apply();
    }
}
