package io.github.sabopura.violatv.watch;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Application;
import android.app.NotificationManager;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import java.text.Normalizer;
import java.util.Calendar;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.BooleanSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONObject;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature H5 (keep an eye on favorite channels). While the switch is on and something is listed to look for, a
 * periodic job of ViolaTV's own (WatchJob, declared in the manifest) asks Twitch's public GQL, without the account,
 * whether the listed channels are live, with their title and game, and notifies what Situations finds worth watching
 * and, with Starts soon ticked, a channel near the time it usually starts (Soon). With Morning digest ticked, another
 * job makes the digest of last night (Digest) at its first run in a morning while the phone charges on Wi-Fi.
 *
 * Android's JobScheduler runs it: the same way WorkManager runs Twitch's own background work, which ViolaTV can't
 * reach (it is shrunk and renamed each version). Android puts the job off while the phone dozes and spreads it to
 * its maintenance windows, and it needs a network and a battery that isn't low (each run starts the app's process if
 * it isn't running). From Android 14 the job lives in a namespace of its own, apart
 * from WorkManager's; before, its number is far above the ones WorkManager counts up from 0. Twitch holds no
 * permission to start after the phone boots, so the job comes back at the next start of the app.
 *
 * The schedule follows the settings at the app's start and when the settings screen is left; the job itself checks
 * the switch first, so a pause or a switch turned off since stops it at its next run.
 */
public final class Watch {
    static final int FEATURE = Features.INTERFACE_WATCH;
    /** The most channels looked at: one ask of about 400 bytes each. */
    static final int MOST = 20;
    /** A user name, as written or as in a twitch.tv link, an @ in front or not. */
    static final Pattern NAME = Pattern.compile("(?:https?://)?(?:www\\.|m\\.)?(?:twitch\\.tv/)?@?([A-Za-z0-9_]{1,25})/?");
    /** The job's number: "VT" and 1, far above WorkManager's, which counts up from 0. */
    static final int LOOK_JOB = 0x56540001;
    /** The morning digest's job (H7). */
    static final int MORNING_JOB = 0x56540002;
    static final String NAMESPACE = "violatv";
    /** Where the watch keeps what it was told, the channels' rhythms and the digest (in this app only). */
    public static final String FILE = "violatv_watch";
    static final String POST = "android.permission.POST_NOTIFICATIONS";
    static final int ASK = 0x5654;
    /** Android's version: a field so tests can be any phone. */
    static int sdk = Build.VERSION.SDK_INT;
    /** Scheduling and the job's work run here, one at a time, off the screen's thread. */
    static Executor worker = Executors.newSingleThreadExecutor();

    private Watch() {
    }

    /** From the app's start (see AppStart). */
    public static void start(Application app) {
        refresh(app);
    }

    /** Schedules the job as the settings are now, or takes it away; the settings screen calls it when left. */
    public static void refresh(Context context) {
        try {
            Context app = context.getApplicationContext();
            worker.execute(() -> schedule(app));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** The switch turned on: Android 13 and later ask for the permission to notify, unless the app has it. */
    public static void askToNotify(Activity activity) {
        try {
            if (sdk >= 33 && activity.checkSelfPermission(POST) != PackageManager.PERMISSION_GRANTED) activity.requestPermissions(new String[] {POST}, ASK);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /**
     * On the worker: each periodic job while it has work, none otherwise. The look needs any network and a battery
     * that isn't low; the morning digest's job runs hourly only while the phone charges on an unmetered network
     * (Wi-Fi), and makes the digest at its first run in the morning. A stopped feature has no work, so its jobs go.
     */
    static synchronized void schedule(Context app) {
        try {
            JobScheduler jobs = jobs(app);
            keep(app, jobs, LOOK_JOB, looking(), Long.parseLong(Settings.choice(Features.CHOICE_INTERFACE_WATCH_EVERY)) * 60_000L, false);
            keep(app, jobs, MORNING_JOB, digesting(), 60 * 60_000L, true);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /**
     * Job [id] scheduled every [every] milliseconds while [wanted], on Wi-Fi and charging when [charging], with a
     * battery that isn't low otherwise; cancelled when not [wanted].
     */
    static void keep(Context app, JobScheduler jobs, int id, boolean wanted, long every, boolean charging) {
        JobInfo pending = jobs.getPendingJob(id);
        if (!wanted) {
            if (pending != null) jobs.cancel(id);
            return;
        }
        // Scheduling again starts the period over, so an app opened often would keep putting the next run off.
        if (pending != null && pending.getIntervalMillis() == every && pending.isRequireBatteryNotLow() == !charging) return;
        JobInfo.Builder job = new JobInfo.Builder(id, new ComponentName(app, WatchJob.class));
        job.setPeriodic(every);
        job.setRequiredNetworkType(charging ? JobInfo.NETWORK_TYPE_UNMETERED : JobInfo.NETWORK_TYPE_ANY);
        job.setRequiresCharging(charging);
        job.setRequiresBatteryNotLow(!charging);
        jobs.schedule(job.build());
        Log.i(Guard.TAG, "watch: job " + Integer.toHexString(id) + " every " + every / 60_000 + " minutes, " + logins().length + " channels");
    }

    /** Whether the morning digest's job has work: the switch on, channels listed, and Morning digest ticked. */
    static boolean digesting() {
        return on() && logins().length > 0 && Settings.checked(Features.CHECK_INTERFACE_WATCH_MORNING);
    }

    /**
     * The morning digest's run (WatchJob, on the worker): its first run in a morning makes the digest; others do
     * nothing. A run Android stopped ([stopped]) keeps nothing, and the next one makes it.
     */
    static synchronized void morning(Context app, BooleanSupplier stopped) {
        try {
            if (!digesting()) {
                schedule(app);
                return;
            }
            Calendar now = Calendar.getInstance();
            SharedPreferences store = app.getSharedPreferences(FILE, Context.MODE_PRIVATE);
            if (!Digest.morning(now) || Digest.day(now).equals(store.getString(Digest.MADE, ""))) return;
            JSONObject card = Digest.make(app, logins(), Digest.from(now), now.getTimeInMillis(), stopped);
            if (card == null || stopped.getAsBoolean()) return;
            store.edit().putString(Digest.KEY, card.toString()).putString(Digest.MADE, Digest.day(now)).commit();
            Digest.settle(app);
            boolean posted = Digest.post(app, card);
            Log.i(Guard.TAG, "watch: morning digest of " + card.getJSONArray("channels").length() + " channels" + (posted ? ", notified" : ""));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** Whether the periodic job has work: the switch on, channels listed, and something to look for. */
    static boolean looking() {
        if (!on() || logins().length == 0) return false;
        return Settings.words(Features.LIST_INTERFACE_WATCH_GAMES).length > 0 || Settings.words(Features.LIST_INTERFACE_WATCH_WORDS).length > 0
                || Settings.checked(Features.CHECK_INTERFACE_WATCH_TOGETHER) || Settings.checked(Features.CHECK_INTERFACE_WATCH_SOON);
    }

    /**
     * The job's run (WatchJob, on the worker): looks at the channels and notifies what is new. A failed ask waits for
     * the next run, and so does a run Android stopped ([stopped]): it notifies nothing and keeps nothing as told.
     */
    static synchronized void look(Context app, BooleanSupplier stopped) {
        try {
            if (!looking()) {
                schedule(app);
                return;
            }
            List<Live> channels = Live.ask(logins());
            if (channels == null || stopped.getAsBoolean()) return;
            SharedPreferences store = app.getSharedPreferences(FILE, Context.MODE_PRIVATE);
            Seen seen = Seen.read(store, System.currentTimeMillis());
            // When blocked, consume every reason so allowing notifications later cannot release a backlog.
            boolean allowed = app.getSystemService(NotificationManager.class).areNotificationsEnabled();
            List<Situations.Note> notes = Situations.find(channels, Settings.words(Features.LIST_INTERFACE_WATCH_GAMES),
                    Settings.words(Features.LIST_INTERFACE_WATCH_WORDS), Settings.checked(Features.CHECK_INTERFACE_WATCH_TOGETHER),
                    seen, allowed ? Situations.MOST : Integer.MAX_VALUE);
            if (Settings.checked(Features.CHECK_INTERFACE_WATCH_SOON)) {
                // Soon enough that the next look would be late: the period chosen, and Android's leeway.
                int lead = Integer.parseInt(Settings.choice(Features.CHOICE_INTERFACE_WATCH_EVERY)) + 5;
                notes.addAll(Soon.find(channels, store, seen, Calendar.getInstance(), lead, stopped));
            }
            if (stopped.getAsBoolean()) return;
            seen.write(store);
            int posted = allowed ? Notes.post(app, notes, quiet(Settings.choice(Features.CHOICE_INTERFACE_WATCH_QUIET), Calendar.getInstance())) : 0;
            Log.i(Guard.TAG, "watch: " + channels.size() + " channels, " + notes.size() + " new, " + posted + " notified");
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** The listed channels' user names, lower case, each once, up to MOST; a line that is no user name is skipped. */
    static String[] logins() {
        Set<String> names = new LinkedHashSet<>();
        for (String word : Settings.words(Features.LIST_INTERFACE_WATCH_CHANNELS)) {
            // Full-width letters as their plain forms, as the other lists of names read them (QA 1.1.0, R1a-4).
            Matcher name = NAME.matcher(Normalizer.normalize(word, Normalizer.Form.NFKC));
            if (name.matches() && names.size() < MOST) names.add(name.group(1).toLowerCase(Locale.ROOT));
        }
        return names.toArray(new String[0]);
    }

    /** Whether [now] falls in the sleeping hours [hours] ("23-7", or "off"): notifications then come without sound. */
    static boolean quiet(String hours, Calendar now) {
        String[] ends = hours.split("-");
        if (ends.length != 2) return false;
        int from = Integer.parseInt(ends[0]);
        int to = Integer.parseInt(ends[1]);
        int hour = now.get(Calendar.HOUR_OF_DAY);
        return from > to ? hour >= from || hour < to : hour >= from && hour < to;
    }

    static JobScheduler jobs(Context app) {
        JobScheduler jobs = app.getSystemService(JobScheduler.class);
        return sdk >= 34 ? named(jobs) : jobs;
    }

    @TargetApi(34)
    static JobScheduler named(JobScheduler jobs) {
        return jobs.forNamespace(NAMESPACE);
    }
}
