package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.SystemClock;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicBoolean;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.patches.GmsCoreSupportPatch;

/**
 * MicroG-RE versions that break Maps Car (from 0.2.2). MicroG-RE 7.5.0 sent Maps' token requests as Google Play
 * services' own, so signed-in Maps lost its map data and routes. The report server lists such versions
 * (GET /v1/microg; the owner sets them in the viewer), so a bad MicroG-RE release needs no new patches:
 * from a version up to another (or up to now), the version to use instead, a link and a short note in Thai and
 * English (Spanish shows the English note, as the server sends only those). The server is asked with each update check (also "Check now"), and while "Check once a day" is on also
 * between them every 6 h or as soon as MicroG-RE's version changed. When the installed MicroG-RE (MicroG-RE's own
 * signing key) is in the range of an answer fetched for that same MicroG-RE version, Maps shows the note once per
 * MicroG-RE version and notice, at its start or when it comes to the front, and Send to car's check counts it as a
 * problem. An answer fetched for another MicroG-RE version waits for the next answer: the range may have closed with
 * the version now installed. The notice is stored in the update check's file (UpdateCheck.State), which both of the
 * app's processes read and write under its lock.
 */
public final class MicroGNotice {
    static final String TAG = "MorpheGmsCore";
    static final String PATH = "/v1/microg";
    /** The server is asked again 6 h after its last answer, 1 h after a failure. */
    static final long DUE_MS = 6 * 60 * 60_000L, RETRY_MS = 60 * 60_000L;
    static final int MAX_NOTE = 400, MAX_URL = 2048;
    private static final String MAPS_ACTIVITY = "com.google.android.maps.MapsActivity";
    /** A dialog that is opening counts for 10 s, so Maps' start and its first resume open one dialog. */
    private static final long OPENING_MS = 10_000;

    private static final AtomicBoolean registered = new AtomicBoolean();
    /**
     * Main thread: the Maps screen in front; the notice a dialog was opened for, the screen it went on and since when,
     * so that screen gets it once and another screen only after 10 s (a dialog that never showed).
     */
    private static WeakReference<Activity> front = new WeakReference<>(null);
    private static WeakReference<Activity> openHost = new WeakReference<>(null);
    private static String opening;
    private static long openingSince;

    private MicroGNotice() {
    }

    // Plain Java from here to the Android code, so it can be checked off the device.

    /** Whether this build asks the server: one is set when the bundle was built. */
    static boolean asks(String serverUrl, String key) {
        return serverUrl != null && !serverUrl.isEmpty() && key != null && !key.isEmpty();
    }

    /**
     * Whether the server is due: never answered, its last answer 6 h ago or in the future, or MicroG-RE's version is
     * not the one of the last answer; not within 1 h of a failure. [installed]: MicroG-RE's version, null when not
     * installed or another build.
     */
    static boolean due(UpdateCheck.State s, String installed, long now) {
        if (s.microgFailedAt > 0 && now >= s.microgFailedAt && now - s.microgFailedAt < RETRY_MS) return false;
        if (s.microgCheckedAt > 0 && !orEmpty(installed).equals(orEmpty(s.microgAskedFor))) return true;
        return s.microgCheckedAt <= 0 || s.microgCheckedAt > now || now - s.microgCheckedAt >= DUE_MS;
    }

    private static String orEmpty(String text) {
        return text == null ? "" : text;
    }

    /** Applies the server's answer: 200 a notice, 204 none; anything else keeps the stored notice. For the log. */
    static String apply(UpdateCheck.State s, UpdateCheck.OfferResponse response, String installed, long now) {
        if (response.status == 204) {
            clear(s);
            answered(s, installed, now);
            return "no MicroG-RE notice";
        }
        if (response.status == 200) {
            try {
                JSONObject json = new JSONObject(response.body == null ? "" : response.body);
                String from = UpdateCheck.text(json, "bad_from"), to = UpdateCheck.text(json, "bad_to"),
                        use = UpdateCheck.text(json, "use"), url = UpdateCheck.text(json, "url");
                if (UpdateCheck.version(from) == null) throw new JSONException("no bad_from");
                if (to != null && (UpdateCheck.version(to) == null || UpdateCheck.compare(to, from) < 0)) throw new JSONException("bad_to");
                if (use != null && UpdateCheck.version(use) == null) throw new JSONException("use");
                if (url != null && (!url.startsWith("https://") || url.length() > MAX_URL)) throw new JSONException("url");
                s.microgFrom = from;
                s.microgTo = to;
                s.microgUse = use;
                s.microgUrl = url;
                s.microgNoteTh = note(UpdateCheck.text(json, "note_th"));
                s.microgNoteEn = note(UpdateCheck.text(json, "note_en"));
                String set = UpdateCheck.text(json, "updated_at");
                s.microgSetAt = set == null ? "" : set;
                answered(s, installed, now);
                return "MicroG-RE notice for " + from + (to == null ? " and later" : " to " + to) + (use == null ? "" : ", use " + use);
            } catch (JSONException | RuntimeException error) {
                failed(s, now, UpdateCheck.RESPONSE);
                return "MicroG-RE notice unreadable";
            }
        }
        String why = response.status > 0 ? "http " + response.status : response.failure == null ? UpdateCheck.NETWORK : response.failure;
        failed(s, now, why);
        return "MicroG-RE notice not read (" + why + ")";
    }

    /** A note as shown: trimmed, at most MAX_NOTE characters; null when empty. */
    static String note(String text) {
        if (text == null) return null;
        String trimmed = text.trim();
        if (trimmed.isEmpty()) return null;
        return trimmed.length() <= MAX_NOTE ? trimmed : trimmed.substring(0, MAX_NOTE - 1).trim() + "…";
    }

    private static void clear(UpdateCheck.State s) {
        s.microgFrom = s.microgTo = s.microgUse = s.microgUrl = s.microgNoteTh = s.microgNoteEn = s.microgSetAt = null;
    }

    private static void answered(UpdateCheck.State s, String installed, long now) {
        s.microgCheckedAt = now;
        s.microgFailedAt = 0;
        s.microgFailure = null;
        s.microgAskedFor = orEmpty(installed);
    }

    private static void failed(UpdateCheck.State s, long now, String why) {
        s.microgFailedAt = now;
        s.microgFailure = why;
    }

    /** Whether MicroG-RE [version] is in the stored range. */
    static boolean matches(UpdateCheck.State s, String version) {
        if (s.microgFrom == null || version == null) return false;
        Integer fromOrder = UpdateCheck.compare(version, s.microgFrom);
        if (fromOrder == null || fromOrder < 0) return false;
        if (s.microgTo == null) return true;
        Integer toOrder = UpdateCheck.compare(version, s.microgTo);
        return toOrder != null && toOrder <= 0;
    }

    /** What a shown dialog is stored as: the MicroG-RE version and the notice. */
    static String shownKey(UpdateCheck.State s, String version) {
        return version + "|" + s.microgFrom + "|" + orEmpty(s.microgTo) + "|" + orEmpty(s.microgSetAt);
    }

    /** Whether the stored notice applies to [version]: in its range, and fetched while that version was installed. */
    static boolean applies(UpdateCheck.State s, String version) {
        return matches(s, version) && s.microgCheckedAt > 0 && version.equals(s.microgAskedFor);
    }

    /** Whether Maps shows the notice for [version]: it applies, and this notice was not shown for this version. */
    static boolean shouldShow(UpdateCheck.State s, String version) {
        return applies(s, version) && !shownKey(s, version).equals(s.microgShown);
    }

    static String title(AppLanguage.Language language) {
        return language.choose("This Morphe MicroG has a problem", "Morphe MicroG รุ่นนี้มีปัญหา",
                "Este Morphe MicroG tiene un problema");
    }

    /** The dialog's text: the note (or a plain one), then the version to use and the link. */
    static String message(UpdateCheck.State s, String version, AppLanguage.Language language) {
        String note = language.isThai() ? s.microgNoteTh : s.microgNoteEn;
        if (note == null) note = language.isThai() ? s.microgNoteEn : s.microgNoteTh;
        StringBuilder text = new StringBuilder(note != null ? note : language.choose(
                "Morphe MicroG " + version + " keeps Maps from working properly.",
                "Morphe MicroG " + version + " ทำให้ Maps ทำงานไม่ปกติ",
                "Morphe MicroG " + version + " impide que Maps funcione correctamente."));
        if (s.microgUse != null) {
            text.append("\n\n").append(language.choose("Use Morphe MicroG " + s.microgUse + " instead.",
                    "ให้ใช้ Morphe MicroG " + s.microgUse + " แทน", "Usa Morphe MicroG " + s.microgUse + " en su lugar."));
        }
        if (s.microgUrl != null) text.append("\n").append(s.microgUrl);
        return text.toString();
    }

    /** Send to car's line for the problem. */
    static String fixLine(UpdateCheck.State s, String version, AppLanguage.Language language) {
        return language.choose("Morphe MicroG " + version + " has a problem with Maps",
                        "Morphe MicroG " + version + " มีปัญหากับ Maps",
                        "Morphe MicroG " + version + " tiene un problema con Maps")
                + (s.microgUse == null ? "" : language.choose(". Use " + s.microgUse + " instead.",
                " ให้ใช้ " + s.microgUse + " แทน", ". Usa " + s.microgUse + " en su lugar."));
    }

    /** For the problem report (provider.microg_notice). */
    static JSONObject report(UpdateCheck.State s, String version) throws JSONException {
        JSONObject notice = s.microgFrom == null ? null : new JSONObject().put("bad_from", s.microgFrom)
                .put("bad_to", s.microgTo == null ? JSONObject.NULL : s.microgTo)
                .put("use", s.microgUse == null ? JSONObject.NULL : s.microgUse)
                .put("set_at", s.microgSetAt == null ? JSONObject.NULL : s.microgSetAt);
        return new JSONObject().put("asks", s.auto)
                .put("notice", notice == null ? JSONObject.NULL : notice)
                .put("checked_at", s.microgCheckedAt > 0 ? ReportBuilder.formatUtc(s.microgCheckedAt) : JSONObject.NULL)
                .put("failed_at", s.microgFailedAt > 0 ? ReportBuilder.formatUtc(s.microgFailedAt) : JSONObject.NULL)
                .put("failure", s.microgFailure == null ? JSONObject.NULL : s.microgFailure)
                .put("asked_for", s.microgAskedFor == null ? JSONObject.NULL : s.microgAskedFor)
                .put("microg_re_version", version == null ? JSONObject.NULL : version)
                .put("matches", matches(s, version))
                .put("applies", applies(s, version))
                .put("shown", version != null && matches(s, version) && shownKey(s, version).equals(s.microgShown));
    }

    // Android.

    /** MicroG-RE's version name; null when it is not installed, has no name or is another build (another signing key). */
    static String installedVersion(Context context) {
        return installedVersion(context, MicroG.PACKAGE);
    }

    /** The same for [packageName], MicroG.PACKAGE or MicroG.OLD_PACKAGE: both are signed with one key. */
    @SuppressWarnings("deprecation")
    static String installedVersion(Context context, String packageName) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(packageName, PackageManager.GET_SIGNATURES);
            if (!GmsCoreSupportPatch.MICROG_RE_SIGNER.equals(GmsCoreSupportPatch.sha256(info.signatures))) return null;
            return info.versionName;
        } catch (PackageManager.NameNotFoundException | RuntimeException error) {
            return null;
        }
    }

    static boolean asks() {
        return asks(ReportPatch.URL, ReportPatch.KEY);
    }

    /**
     * From Maps' start (GmsCoreSupportPatch.checkGmsCore, main thread): follows the Maps screen from now on, and shows
     * the stored notice when it applies. True when it shows, so Maps' other MicroG-RE dialogs wait for the next start.
     */
    public static boolean atStart(Activity activity) {
        try {
            if (registered.compareAndSet(false, true)) {
                activity.getApplication().registerActivityLifecycleCallbacks(new Lifecycle());
            }
            String version = installedVersion(activity);
            if (version == null) return false;
            UpdateCheck.State state = UpdateCheck.read(activity);
            if (!shouldShow(state, version)) return false;
            show(activity, state, version);
            return true;
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "MicroG-RE notice not checked at start", error);
            return false;
        }
    }

    /** After the server answered (any thread): shows the notice on the Maps screen in front, if it applies. */
    static void afterCheck(Context context, UpdateCheck.State state) {
        try {
            String version = installedVersion(context);
            if (version == null || !shouldShow(state, version)) return;
            Utils.runOnMainThread(() -> {
                Activity activity = front.get();
                if (activity != null) show(activity, state, version);
            });
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "MicroG-RE notice not shown after the check", error);
        }
    }

    /** Main thread. Marked as shown once the dialog is on screen: a start that ends before it shows tries again. */
    private static void show(Activity activity, UpdateCheck.State state, String version) {
        String key = shownKey(state, version);
        long now = SystemClock.elapsedRealtime();
        if (key.equals(opening) && (openHost.get() == activity || now - openingSince < OPENING_MS)) return;
        opening = key;
        openingSince = now;
        openHost = new WeakReference<>(activity);
        AppLanguage.Language language = UiDensityPatch.language(activity);
        String title = title(language), message = message(state, version, language);
        Context app = activity.getApplicationContext();
        // A delay, as Maps' other start dialogs, so the activity finishes its start first.
        Utils.runOnMainThreadDelayed(() -> {
            try {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    if (key.equals(opening)) opening = null;
                    return;
                }
                Dialog dialog = new M3.Builder(activity)
                        .setTitle(title)
                        .setMessage(message)
                        .setPositiveButton(language.choose("OK", "ตกลง", "Aceptar"), null)
                        .setCancelable(true)
                        .create();
                Utils.showDialog(activity, dialog, true, shown -> markShown(app, key, version));
            } catch (RuntimeException error) {
                if (key.equals(opening)) opening = null;
                ReportLog.w(TAG, "MicroG-RE notice not shown", error);
            }
        }, 100);
    }

    private static void markShown(Context app, String key, String version) {
        try {
            Utils.runOnBackgroundThread(() -> {
                if (UpdateCheck.update(app, s -> s.microgShown = key) != null) {
                    ReportLog.i(TAG, "MicroG-RE notice shown for " + version);
                }
            });
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "MicroG-RE notice not marked as shown", error);
        }
    }

    /** Follows the Maps screen in front; when one comes to the front, the stored notice shows if it applies. */
    private static final class Lifecycle implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(Activity activity) {
            if (!MAPS_ACTIVITY.equals(activity.getClass().getName())) return;
            front = new WeakReference<>(activity);
            try {
                Context app = activity.getApplicationContext();
                Utils.runOnBackgroundThread(() -> {
                    String version = installedVersion(app);
                    if (version == null) return;
                    UpdateCheck.State state = UpdateCheck.read(app);
                    if (!shouldShow(state, version)) return;
                    Utils.runOnMainThread(() -> {
                        if (front.get() == activity) show(activity, state, version);
                    });
                });
            } catch (RuntimeException error) {
                ReportLog.w(TAG, "MicroG-RE notice not checked on resume", error);
            }
        }

        @Override
        public void onActivityPaused(Activity activity) {
            if (front.get() == activity) front = new WeakReference<>(null);
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
        }
    }
}
