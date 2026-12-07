package io.github.sabopura.violatv.core;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.SystemClock;

import org.json.JSONException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;

/**
 * Reads off the network for a feature, and when one that failed may be asked again (QA 1.1.0, Q6-R2-33, Q13). Which
 * failures pass ([again]): the network's (none, too slow, cut off), an HTTP 408, 429, 3xx or 5xx, and an answer that
 * is not in the form asked ([Unexpected]: a Wi-Fi's login page answering 200 with HTML). An HTTP 404, 410 or other 4xx
 * and an answer too big ([Refused]) are not: the same would come, and the key is not asked again.
 *
 * <p>A table keeps, by key (one list, one image), its failures in a row and when it may be asked again, after a wait
 * that doubles from its first, for its tries; one key's failures never hold back another's. Its reads run on its own
 * threads (the feature's one or two), a key once at a time; at most [WAITING] wait for a thread, the oldest let go. A
 * read starts only while Android sees a network that reaches the internet and the app is in front ([ready]), and while
 * the feature still wants it: else it is let go before it asks, and costs no try (the next sight of the key asks
 * again). Each table keeps its [KEPT] latest keys.
 */
public final class Retry {
    public static final long FIRST_MILLIS = 30_000;
    public static final int TRIES = 5;
    static final int KEPT = 500;
    static final int WAITING = 50;
    /** The failures of a key answered for good: it is never due again. */
    private static final long REFUSED = Long.MAX_VALUE;
    public static LongSupplier clock = SystemClock::elapsedRealtime;
    /** Whether a read may go out now; tests put their own. */
    public static BooleanSupplier ready = Retry::readyNow;
    private final int threads;
    private final long first;
    private final int tries;
    /** By key: failures in a row ([REFUSED] for one answered for good), and when it may be asked again. */
    private final Map<String, long[]> failed = new LinkedHashMap<String, long[]>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, long[]> eldest) {
            return size() > KEPT;
        }
    };
    private final Set<String> running = new HashSet<>();
    /** Where the reads run: made when first needed; tests put their own. */
    public Executor io;

    /** A table for tries made elsewhere ([failed], [due]): a bonus claimed, say. */
    public Retry() {
        this(0, FIRST_MILLIS, TRIES);
    }

    /** A table of [threads] reads at once, each key with [TRIES] after a wait from [FIRST_MILLIS]. */
    public Retry(int threads) {
        this(threads, FIRST_MILLIS, TRIES);
    }

    private Retry(int threads, long first, int tries) {
        this.threads = threads;
        this.first = first;
        this.tries = tries;
    }

    /** A server answered, with something else than what was asked, and would answer the same again. */
    public static final class Refused extends IOException {
        /** The HTTP status it answered with; 0 for an answer that came, but too big or not fit to use. */
        public final int status;

        public Refused(String message) {
            this(message, 0);
        }

        Refused(String message, int status) {
            super(message);
            this.status = status;
        }
    }

    /** An answer that came whole but is not in the form asked (HTML where JSON or an image was): it may pass. */
    public static final class Unexpected extends IOException {
        public Unexpected(String message) {
            super(message);
        }
    }

    /** A read off the network, which throws what failed. */
    public interface Read {
        void run() throws Exception;
    }

    /** Sets up a request before it is sent (a POST's headers and body). */
    public interface Send {
        void to(HttpURLConnection connection) throws IOException;
    }

    /** Whether a later read may well work after [failure] (the table above); a failure of the code itself never. */
    public static boolean again(Exception failure) {
        return failure instanceof IOException && !(failure instanceof Refused) || failure instanceof JSONException;
    }

    /** Throws for an HTTP [status] of [url] other than 200: [Refused] where the same would come again. */
    public static void answered(String url, int status) throws IOException {
        if (status == 200) return;
        String text = url + " answered " + status;
        if (status == 408 || status == 429 || status >= 300 && status < 400 || status >= 500) throw new IOException(text);
        throw new Refused(text, status);
    }

    /**
     * The body at [url], [most] bytes at most and come whole within [totalMillis] (a slow trickle resets the read
     * timeout with each piece, QA 1.1.0, Q6-V6), each wait [timeoutMillis] at most; [send] sets up a POST, null a GET.
     */
    public static byte[] fetch(String url, int most, int timeoutMillis, long totalMillis, Send send) throws IOException {
        long start = System.nanoTime();
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(timeoutMillis);
            connection.setReadTimeout(timeoutMillis);
            if (send != null) send.to(connection);
            answered(url, connection.getResponseCode());
            try (InputStream in = connection.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                for (int read; (read = in.read(buffer)) > 0; ) {
                    if (out.size() + read > most) throw new Refused(url + " answered more than " + most + " bytes");
                    if (System.nanoTime() - start > totalMillis * 1_000_000) throw new IOException(url + " answered slower than " + totalMillis + " ms");
                    out.write(buffer, 0, read);
                }
                return out.toByteArray();
            }
        } finally {
            connection.disconnect();
        }
    }

    /**
     * Whether the phone has a network that reaches the internet, as Android checked it (validated): none in a tunnel,
     * in flight mode, or on a Wi-Fi with no way out or still asking to sign in. Twitch's manifest asks for
     * ACCESS_NETWORK_STATE (32.2.0), and the extension runs inside Twitch.
     */
    @SuppressLint("MissingPermission")
    public static boolean online(Context context) {
        ConnectivityManager connectivity = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivity == null) return true;
        Network active = connectivity.getActiveNetwork();
        NetworkCapabilities can = active == null ? null : connectivity.getNetworkCapabilities(active);
        return can != null && can.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }

    /** Online, with a screen of the app in front or on view (picture in picture); true before the app started. */
    static boolean readyNow() {
        Context context = App.context();
        if (context == null) return true;
        ActivityManager.RunningAppProcessInfo app = new ActivityManager.RunningAppProcessInfo();
        ActivityManager.getMyMemoryState(app);
        return (app.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
                || app.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_VISIBLE) && online(context);
    }

    /** Whether [key] may be asked now: it never failed, or its wait went by and it has tries left. */
    public synchronized boolean due(String key) {
        long[] f = failed.get(key);
        return f == null || f[0] <= tries && clock.getAsLong() >= f[1];
    }

    /** [key] failed in a way that may pass (or was tried, a bonus claimed): the next try waits twice as long as the last. */
    public synchronized void failed(String key) {
        long[] f = failed.get(key);
        if (f == null) failed.put(key, f = new long[2]);
        if (f[0] == REFUSED) return;
        f[0]++;
        f[1] = clock.getAsLong() + (first << Math.min(f[0] - 1, tries));
    }

    /** [key] worked (or was answered for good where the feature takes that as an answer): its failures are forgotten. */
    public synchronized void worked(String key) {
        failed.remove(key);
    }

    /**
     * Reads [key] with [read] on this table's threads, unless it is being read or isn't due: true when it was put in
     * line. Its turn comes while [feature] is on and [wanted] still holds and the network is [ready], or it is let go.
     * A failure counts for the key ([again]: after the wait; else never again); an error of the code stops [feature].
     */
    public boolean read(String key, int feature, BooleanSupplier wanted, Read read) {
        Executor on;
        synchronized (this) {
            if (running.contains(key) || !due(key)) return false;
            running.add(key);
            if (io == null) io = threads();
            on = io;
        }
        try {
            on.execute(new Job(key, () -> Settings.enabled(feature) && !Guard.failed(feature) && wanted.getAsBoolean(), read, feature));
        } catch (Throwable error) {
            end(key);
            throw error;
        }
        return true;
    }

    private Executor threads() {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(threads, threads, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(WAITING), (job, full) -> {
            // The oldest waiting is let go: by now its message flew long ago, or scrolled away. Threads shut down take
            // nothing in: the read is let go (put in line again, it was turned away again, for good: QA 1.1.0, Q13d).
            Runnable dropped = full.isShutdown() ? job : full.getQueue().poll();
            if (dropped instanceof Job) end(((Job) dropped).key);
            if (dropped != job) full.execute(job);
        });
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }

    private synchronized void end(String key) {
        running.remove(key);
    }

    /** A read in line: its key, whether it is still wanted, the read, and the feature it stops when the code fails. */
    final class Job implements Runnable {
        final String key;
        private final BooleanSupplier wanted;
        private final Read read;
        private final int feature;

        Job(String key, BooleanSupplier wanted, Read read, int feature) {
            this.key = key;
            this.wanted = wanted;
            this.read = read;
            this.feature = feature;
        }

        @Override
        public void run() {
            boolean letGo = false;
            try {
                // The network's and the app's state is read off the lock, which the main thread takes for each emote
                // drawn (QA 1.1.0, Q13d). Let go in one step with the check of who wants it: a caller that comes
                // meanwhile either is seen as wanting it, or reads anew.
                if (!ready.getAsBoolean()) return;
                synchronized (Retry.this) {
                    if (!wanted.getAsBoolean()) {
                        // Let go here alone: once more below would take the mark of a read that came for the key since.
                        running.remove(key);
                        letGo = true;
                        return;
                    }
                }
                read.run();
                worked(key);
            } catch (IOException | JSONException failure) {
                if (again(failure)) {
                    failed(key);
                } else {
                    synchronized (Retry.this) {
                        failed.put(key, new long[] {REFUSED, Long.MAX_VALUE});
                    }
                }
            } catch (Throwable error) {
                Guard.failed(feature, error);
            } finally {
                if (!letGo) end(key);
            }
        }
    }
}
