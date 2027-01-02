package io.github.kelsios.artistfix;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.PowerManager;
import android.os.Process;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Checks followed artists before they are opened, so that their pages are right the first time, and
 * everyone else after the user asked for it. On Wi-Fi that is everything that is due, on mobile data only
 * what is unfinished. Never with battery saver on. The screen can be off: this goes on for as long as
 * Android keeps the app running, for example while music is playing.
 */
final class ArtistScout {

    private static final String TAG = "TidalArtistFix";
    private static final long START_S = 25L;
    private static final long NEXT_S = 2L;
    /** How many are checked together. */
    static final int GROUP = 8;
    private static final long NOT_NOW_S = 60L;
    private static final long ALL_DONE_S = 6L * 60L * 60L;
    /** On mobile data until the app is started again. Each one takes less than a megabyte. */
    private static final int MOST_ON_MOBILE = 24;
    private static final long TRY_AGAIN_MS = 60L * 60_000L;
    /** How often TIDAL is asked for anything new by followed artists, and on mobile data. A few small calls each. */
    private static final long LOOK_MS = 20L * 60L * 60_000L;
    private static final long LOOK_ON_MOBILE_MS = 3L * 24L * 60L * 60_000L;

    private final Context context;
    private final ArtistFixInterceptor fix;
    /** When an artist could not be checked. */
    private final Map<String, Long> failed = new HashMap<>();
    private ScheduledFuture<?> next;
    /** The user asked for it while a check was running. */
    private volatile boolean again;
    private int checkedOnMobile;
    private final ScheduledExecutorService thread = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(() -> {
            Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
            r.run();
        }, "TidalArtistFix-Scout");
        t.setDaemon(true);
        return t;
    });

    ArtistScout(Context context, ArtistFixInterceptor fix) {
        this.context = context;
        this.fix = fix;
    }

    void start() {
        plan(START_S);
    }

    /** For when the user asks for it. */
    ArtistFixInterceptor.Recheck checkNow() {
        again = true;
        plan(0L);
        return !isWanted() ? ArtistFixInterceptor.Recheck.WHEN_OPENED
                : isAllowed(false) ? ArtistFixInterceptor.Recheck.NOW : ArtistFixInterceptor.Recheck.LATER;
    }

    private synchronized void plan(long seconds) {
        if (next != null) {
            next.cancel(false);
        }
        next = thread.schedule(this::step, seconds, TimeUnit.SECONDS);
    }

    private static boolean isWanted() {
        return ArtistFixInterceptor.isEnabled()
                && Prefs.isOn(Prefs.AHEAD);
    }

    private void step() {
        long seconds = NOT_NOW_S;
        if (again) {
            again = false;
            failed.clear();
        }
        try {
            if (ArtistFixInterceptor.isEnabled() && fix.canCall() && ArtistFixInterceptor.book() != null) {
                seconds = work();
            }
        } catch (Throwable t) {
            seconds = ALL_DONE_S;
            Log.w(TAG, "Checking followed artists stopped for now", t);
        }
        plan(again ? 0L : seconds);
    }

    /** @return seconds until the next step */
    private long work() throws InterruptedException {
        long now = System.currentTimeMillis();
        ArtistLibrary library = ArtistFixInterceptor.library();
        // Two small calls a day, also without Wi-Fi: the account's country and the lists of IDs.
        if (library.isDue(now)) {
            boolean read = library.refresh(fix.newLoader(true), now);
            List<String> artists = library.artists();
            Trace.i(read ? "Following " + artists.size() + " artists, " + checked(artists) + " of them checked"
                    : "The list of followed artists could not be read");
            if (!read) {
                return NOT_NOW_S * 10;
            }
        }
        boolean everything = isAllowed(false);
        if (!everything && (!isAllowed(true) || checkedOnMobile >= MOST_ON_MOBILE)) {
            return NOT_NOW_S;
        }
        Set<String> artists = new LinkedHashSet<>(library.artists());
        failed.values().removeIf(at -> ArtistBook.age(now, at) >= TRY_AGAIN_MS);
        artists.addAll(ArtistFixInterceptor.toCheckAgain());
        if (everything) {
            artists.addAll(ArtistFixInterceptor.relatedUnknown());
        }
        List<String> group = new ArrayList<>();
        boolean busy = false;
        for (String id : artists) {
            if (group.size() < GROUP && isDue(id, now) && !failed.containsKey(id)
                    && (everything || ArtistFixInterceptor.book().isUnfinished(id))) {
                // The user has just opened that one.
                boolean running = ArtistFixInterceptor.isBeingChecked(id);
                busy |= running;
                if (!running) {
                    group.add(id);
                }
            }
        }
        if (group.isEmpty()) {
            if (look(library.artists(), everything ? LOOK_MS : LOOK_ON_MOBILE_MS)) {
                return NEXT_S;
            }
            // On mobile data the rest is still waiting for Wi-Fi.
            return everything && !busy && failed.isEmpty() ? ALL_DONE_S : NOT_NOW_S;
        }
        Set<String> again = fix.checkAhead(group);
        if (fix.isOffline()) {
            // Not the artists' fault. They are next when there is a connection.
            return NOT_NOW_S;
        }
        checkedOnMobile += everything ? 0 : group.size();
        for (String id : again) {
            failed.put(id, now);
        }
        return NEXT_S;
    }

    /**
     * Looks for anything new by some of the artists. Those with news are checked in the next step.
     *
     * @return false when that has been done for all of them
     */
    private boolean look(List<String> artists, long everyMs) {
        long now = System.currentTimeMillis();
        int looks = 0;
        for (String id : artists) {
            if (looks < GROUP && !failed.containsKey(id) && ArtistFixInterceptor.homeOf(id).equals(id)
                    && ArtistFixInterceptor.book().isTimeToLook(id, now, everyMs) && fix.canCall()) {
                looks++;
                if (fix.look(id, true) == null) {
                    failed.put(id, now);
                }
            }
        }
        if (looks > 0) {
            Trace.i("Looked for anything new by " + looks + " artists in " + (System.currentTimeMillis() - now) + " ms");
        }
        return looks > 0;
    }

    static int checked(List<String> artists) {
        long now = System.currentTimeMillis();
        int n = 0;
        for (String id : artists) {
            n += isDue(id, now) ? 0 : 1;
        }
        return n;
    }

    /** Never when another profile of the artist opens instead. That one is checked. */
    private static boolean isDue(String id, long now) {
        return ArtistFixInterceptor.book().isDueAhead(id, now) && ArtistFixInterceptor.homeOf(id).equals(id);
    }

    /**
     * Whether artists may be checked now that are not open.
     *
     * @param unfinished true for those that nobody has looked at yet or that have gaps
     */
    boolean isAllowed(boolean unfinished) {
        PowerManager power = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        ConnectivityManager network = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        Network active = network.getActiveNetwork();
        if (!isWanted() || power.isPowerSaveMode() || active == null) {
            return false;
        }
        if (!network.isActiveNetworkMetered()) {
            return true;
        }
        NetworkCapabilities kind = network.getNetworkCapabilities(active);
        return unfinished && Prefs.isOn(Prefs.MOBILE)
                && kind != null && kind.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_ROAMING)
                && network.getRestrictBackgroundStatus() != ConnectivityManager.RESTRICT_BACKGROUND_STATUS_ENABLED;
    }
}
