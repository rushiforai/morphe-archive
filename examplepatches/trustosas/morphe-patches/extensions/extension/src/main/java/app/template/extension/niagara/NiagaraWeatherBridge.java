package app.template.extension.niagara;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;


import app.template.extension.bridge.BridgeConstants;
import app.template.extension.bridge.BridgeLog;
import app.template.extension.bridge.IWeatherBridge;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.TimeUnit;

/**
 * Niagara Launcher side of the weather bridge.
 *
 * Niagara's weather fetch is redirected to {@link #pull(Context)}, which binds to the patched
 * WeatherMaster over AIDL. That covers the manual pull when the agenda is tapped. When
 * WeatherMaster broadcasts that it has new data, {@link WeatherUpdateReceiver} calls
 * {@link #requestRefresh()}, which runs the same Niagara refresh, so the new data is pulled the
 * same way.
 */
@SuppressWarnings("unused")
public final class NiagaraWeatherBridge {

    private static final String TAG = "WeatherBridge";
    private static final long BIND_TIMEOUT_MS = 15_000L;
    /** WeatherMaster is asked to refresh when its data is older than this (its own web limit). */
    private static final long REFRESH_AFTER_MS = 15L * 60L * 1000L;
    /** How often the watcher looks for stale data, and the first look after startup. */
    private static final long CHECK_INTERVAL_MS = 5L * 60L * 1000L;
    private static final long FIRST_CHECK_DELAY_MS = 20_000L;
    /** After an automatic request that did not bring fresh data, wait this long to try again. */
    private static final long RETRY_AFTER_NO_PROGRESS_MS = 15L * 60L * 1000L;
    /** A reused payload is dropped after this long, so a removed WeatherMaster stops showing old data. */
    private static final long REUSE_MAX_AGE_MS = 3L * 60L * 60L * 1000L;

    private static final long REFRESH_AGAIN_DELAY_MS = 1_500L;
    private static final AtomicBoolean pulling = new AtomicBoolean();
    private static final ExecutorService BACKGROUND = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "weather-bridge-pull");
        thread.setDaemon(true);
        return thread;
    });

    // Strong on purpose: a weak reference had been cleared by the time the broadcast arrived.
    // Niagara keeps one weather repository for the life of the process, so nothing is leaked.
    private static volatile Object repository;
    private static volatile boolean watching;
    private static volatile long nextAutoPullAt;
    private static final AtomicBoolean autoPulling = new AtomicBoolean();
    private static volatile String lastGood;
    private static volatile long lastGoodAt;

    private NiagaraWeatherBridge() {
    }

    /** Registers Niagara's weather repository: from its constructor and from its refresh method. */
    public static void onRepositoryCreated(Object repo) {
        if (repo == repository) {
            return;
        }
        repository = repo;
        BridgeLog.log("weather repository registered");
    }

    /** Same, with a context, which also starts the stale data watcher. */
    public static void onRepositoryCreated(Object repo, Context context) {
        onRepositoryCreated(repo);
        startWatching(context);
    }

    // ---- Stale data watcher -----------------------------------------------------------------

    /**
     * Niagara asks WeatherMaster for fresh weather by itself when what it has is older than 15
     * minutes and the internet is reachable: every few minutes, when a network becomes usable
     * and when the phone is unlocked. WeatherMaster still applies its own limit on web requests.
     */
    private static synchronized void startWatching(Context context) {
        if (watching || context == null) {
            return;
        }
        BridgeLog.init(context);
        BridgeLog.log("stale data watcher started");
        watching = true;
        final Context app = context.getApplicationContext() != null
            ? context.getApplicationContext() : context;
        final Handler main = new Handler(Looper.getMainLooper());
        main.postDelayed(new Runnable() {
            @Override
            public void run() {
                checkStale(app, "timer");
                main.postDelayed(this, CHECK_INTERVAL_MS);
            }
        }, FIRST_CHECK_DELAY_MS);

        try {
            ConnectivityManager manager =
                (ConnectivityManager) app.getSystemService(Context.CONNECTIVITY_SERVICE);
            manager.registerDefaultNetworkCallback(new ConnectivityManager.NetworkCallback() {
                @Override
                public void onCapabilitiesChanged(Network network, NetworkCapabilities caps) {
                    if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) {
                        checkStale(app, "network");
                    }
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "could not watch the network", t);
        }
        try {
            app.registerReceiver(new BroadcastReceiver() {
                @Override
                public void onReceive(Context c, Intent intent) {
                    checkStale(app, "unlock");
                }
            }, new IntentFilter(Intent.ACTION_USER_PRESENT));
        } catch (Throwable t) {
            Log.w(TAG, "could not watch unlocks", t);
        }
    }

    /** Cheap when nothing is due: a few comparisons on the calling thread. */
    private static void checkStale(final Context app, final String source) {
        long now = System.currentTimeMillis();
        if (now < nextAutoPullAt) {
            return;
        }
        String cached = lastGood;
        if (cached != null && now - payloadTimeMillis(cached) < REFRESH_AFTER_MS) {
            return;
        }
        if (!isOnline(app) || !autoPulling.compareAndSet(false, true)) {
            return;
        }
        if (BridgeLog.enabled()) {
            BridgeLog.log("auto refresh starting (" + source + "), cached data age "
                + (cached == null ? "none" : (now - payloadTimeMillis(cached)) / 1000L + " s"));
        }
        BACKGROUND.execute(() -> {
            try {
                String before = lastGood;
                String after = pullBlocking(app, true);
                boolean fresh = after != null
                    && System.currentTimeMillis() - payloadTimeMillis(after) < REFRESH_AFTER_MS;
                nextAutoPullAt = fresh
                    ? 0L : System.currentTimeMillis() + RETRY_AFTER_NO_PROGRESS_MS;
                if (BridgeLog.enabled()) {
                    BridgeLog.log("auto refresh (" + source + ") done: " + (after == null ? "nothing"
                        : (fresh ? "fresh data" : "data still old")));
                }
                if (after != null && !after.equals(before)) {
                    final String json = after;
                    new Handler(Looper.getMainLooper()).post(() -> applyWeather(json));
                }
            } catch (Throwable t) {
                Log.e(TAG, "automatic refresh failed", t);
            } finally {
                autoPulling.set(false);
            }
        });
    }

    private static boolean isOnline(Context app) {
        try {
            ConnectivityManager manager =
                (ConnectivityManager) app.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkCapabilities caps = manager.getNetworkCapabilities(manager.getActiveNetwork());
            return caps != null
                && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        } catch (Throwable t) {
            return true; // Cannot tell: let WeatherMaster try.
        }
    }

    /** The time WeatherMaster last fetched this data, from the payload's own timestamp. */
    private static long payloadTimeMillis(String payload) {
        try {
            return new org.json.JSONObject(payload).optLong("timestamp", 0L) * 1000L;
        } catch (Exception e) {
            return 0L;
        }
    }

    /**
     * Pulls the forecast from WeatherMaster. Returns null when none is available, which the
     * patched call site turns into Niagara's own "no weather data" error. Never throws.
     *
     * Niagara's fetch is a suspending call and can run on the main thread, where waiting for
     * the service would deadlock (its callbacks arrive on the main thread). There the last
     * payload is returned at once, the pull runs in the background, and Niagara is asked to
     * refresh again when it brings something new.
     */
    public static String pull(Context context) {
        BridgeLog.init(context);
        if (BridgeLog.enabled()) {
            BridgeLog.log("Niagara fetch hook on "
                + (Looper.myLooper() == Looper.getMainLooper() ? "the main thread" : "a background thread"));
        }
        try {
            if (context == null) {
                return reuse();
            }
            Context app = context.getApplicationContext() != null
                ? context.getApplicationContext() : context;
            if (Looper.myLooper() == Looper.getMainLooper()) {
                pullInBackground(app);
                return reuse();
            }
            String json = pullBlocking(app, true);
            if (json != null) {
                return json;
            }
        } catch (Throwable t) {
            Log.e(TAG, "pull failed", t);
        }
        return reuse();
    }

    /**
     * @param refresh ask WeatherMaster to refresh stale data first. Only for pulls that Niagara
     *     itself starts (agenda tap, its own refresh), never for pulls caused by WeatherMaster's
     *     broadcast, or each publish would trigger another refresh.
     */
    private static String pullBlocking(Context app, boolean refresh) {
        long started = System.currentTimeMillis();
        if (BridgeLog.enabled()) {
            BridgeLog.log("pull start, refresh=" + refresh);
        }
        for (String packageName : BridgeConstants.WEATHERMASTER_PACKAGES) {
            String json = pullFrom(app, packageName, refresh);
            if (json != null && !json.isEmpty()) {
                lastGood = json;
                lastGoodAt = System.currentTimeMillis();
                if (BridgeLog.enabled()) {
                    BridgeLog.log("pull end after " + (lastGoodAt - started) + " ms: data age "
                        + (lastGoodAt - payloadTimeMillis(json)) / 1000L + " s");
                }
                return json;
            }
        }
        if (BridgeLog.enabled()) {
            BridgeLog.log("pull end after " + (System.currentTimeMillis() - started) + " ms: nothing");
        }
        return null;
    }

    private static void pullInBackground(final Context app) {
        if (!pulling.compareAndSet(false, true)) {
            return;
        }
        BACKGROUND.execute(() -> {
            try {
                String before = lastGood;
                String after = pullBlocking(app, true);
                if (after != null && !after.equals(before)) {
                    // Give the refresh that is running now time to finish, it blocks another one.
                    new Handler(Looper.getMainLooper())
                        .postDelayed(NiagaraWeatherBridge::requestRefresh, REFRESH_AGAIN_DELAY_MS);
                }
            } catch (Throwable t) {
                Log.e(TAG, "background pull failed", t);
            } finally {
                pulling.set(false);
            }
        });
    }

    private static String reuse() {
        String cached = lastGood;
        if (cached != null && System.currentTimeMillis() - lastGoodAt < REUSE_MAX_AGE_MS) {
            return cached;
        }
        return null;
    }

    private static String pullFrom(Context context, String packageName, boolean refresh) {
        final CountDownLatch connected = new CountDownLatch(1);
        final IWeatherBridge[] holder = new IWeatherBridge[1];
        ServiceConnection connection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                holder[0] = IWeatherBridge.Stub.asInterface(service);
                connected.countDown();
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                holder[0] = null;
            }

            @Override
            public void onBindingDied(ComponentName name) {
                connected.countDown();
            }

            @Override
            public void onNullBinding(ComponentName name) {
                connected.countDown();
            }
        };

        Intent intent = new Intent(BridgeConstants.ACTION_BIND)
            .setClassName(packageName, BridgeConstants.SERVICE_CLASS);
        try {
            long bindStarted = System.currentTimeMillis();
            if (!context.bindService(intent, connection, Context.BIND_AUTO_CREATE)) {
                return null;
            }
            if (!connected.await(BIND_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
                Log.w(TAG, "timed out binding to " + packageName);
                return null;
            }
            IWeatherBridge bridge = holder[0];
            if (bridge == null) {
                return null;
            }
            if (BridgeLog.enabled()) {
                BridgeLog.log("bound to " + packageName + " after "
                    + (System.currentTimeMillis() - bindStarted) + " ms");
            }
            if (refresh) {
                try {
                    return bridge.refreshAndGetWeatherJson(REFRESH_AFTER_MS);
                } catch (Exception e) {
                    // A WeatherMaster patched before protocol version 2: plain pull instead.
                    Log.w(TAG, "refresh request not supported, pulling without it", e);
                }
            }
            return bridge.getWeatherJson();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } catch (Exception e) {
            Log.w(TAG, "could not read from " + packageName, e);
            return null;
        } finally {
            try {
                context.unbindService(connection);
                if (BridgeLog.enabled()) {
                    BridgeLog.log("unbound from " + packageName);
                }
            } catch (Exception ignored) {
                // Not bound.
            }
        }
    }

    /**
     * WeatherMaster says it has new data. Pull it in the background, then hand it to Niagara
     * on the main thread the way Niagara's own fetch does, which stores it and redraws the
     * home screen and agenda. {@code done} is called when finished.
     */
    public static void onWeatherBroadcast(Context context, final Runnable done) {
        final Context app = context.getApplicationContext() != null
            ? context.getApplicationContext() : context;
        BACKGROUND.execute(() -> {
            final String json;
            String pulled = null;
            try {
                pulled = pullBlocking(app, false);
            } catch (Throwable t) {
                Log.e(TAG, "pull after broadcast failed", t);
            }
            json = pulled;
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    if (json != null) {
                        applyWeather(json);
                    }
                } finally {
                    if (done != null) {
                        done.run();
                    }
                }
            });
        });
    }

    /** Stores the payload in Niagara and redraws, or falls back to a normal refresh. */
    private static void applyWeather(String json) {
        Object repo = repository;
        if (repo == null) {
            Log.w(TAG, "no weather repository registered, nothing to update");
            return;
        }
        try {
            if (repo instanceof WeatherRepositoryBridge) {
                ((WeatherRepositoryBridge) repo).patch_applyWeather(json);
                BridgeLog.log("applied to Niagara");
            } else {
                java.lang.reflect.Method method =
                    repo.getClass().getMethod("patch_applyWeather", String.class);
                method.setAccessible(true);
                method.invoke(repo, json);
            }
        } catch (Throwable t) {
            Log.e(TAG, "could not apply weather, refreshing instead", t);
            requestRefresh();
        }
    }

    /** Runs Niagara's refresh, which pulls through {@link #pull(Context)}. */
    public static void requestRefresh() {
        Object repo = repository;
        if (repo == null) {
            Log.w(TAG, "no weather repository registered, refresh skipped");
            return;
        }
        try {
            if (repo instanceof WeatherRepositoryBridge) {
                ((WeatherRepositoryBridge) repo).patch_refreshNow();
            } else {
                java.lang.reflect.Method method = repo.getClass().getMethod("patch_refreshNow");
                method.setAccessible(true);
                method.invoke(repo);
            }
        } catch (Throwable t) {
            Log.e(TAG, "refresh request failed", t);
        }
    }
}
