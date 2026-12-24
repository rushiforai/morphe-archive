package app.template.extension.zalo.vault;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;

/** Process-wide ZVault state: context, database, executors, in-memory caches and network checks. */
final class VaultServices {
    private VaultServices() { }

    static final String TAG = "ZVault";

    private static volatile Context app;
    private static volatile boolean mainProcess;
    private static volatile Boolean active;
    private static volatile VaultStore store;
    /** Held strongly: SharedPreferences keeps listeners in a weak map. */
    private static SharedPreferences.OnSharedPreferenceChangeListener listener;

    static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** Queue bookkeeping and the upload scheduler. One thread keeps queue state changes ordered. */
    static final ScheduledExecutorService WORKER = Executors.newSingleThreadScheduledExecutor(named("zvault-worker"));
    /** Uploads: at most two in parallel, as the spec asks. */
    static final ExecutorService UPLOADS = Executors.newFixedThreadPool(2, named("zvault-upload"));
    /** Restores and HEAD lookups triggered by the user opening media; kept apart from uploads. */
    static final ExecutorService RESTORES = Executors.newFixedThreadPool(2, named("zvault-restore"));
    /** The chat-database catch-up scan (VaultBackfill); its thread starts only when a scan is scheduled. */
    static final ScheduledExecutorService BACKFILL = Executors.newSingleThreadScheduledExecutor(named("zvault-backfill"));

    /** Listing, looking into and deleting what is in the bucket ({@link VaultCatalog}); one at a time. */
    static final ExecutorService CATALOG = Executors.newSingleThreadExecutor(named("zvault-catalog"));

    /** "owner|gid" to whether it is in the uploaded table; bounded LRU in front of SQLite. */
    private static final Map<String, Boolean> VAULTED = Collections.synchronizedMap(
        new LinkedHashMap<String, Boolean>(256, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                return size() > 4096;
            }
        });
    /** Media whose download failed with Zalo's "deleted on server" codes; restore them from the vault. */
    static final Set<String> SERVER_LOST = Collections.newSetFromMap(new ConcurrentHashMap<>());
    /** One-shot: let the next dispatch for this media run Zalo's original flow. */
    static final Set<String> PASSTHROUGH = Collections.newSetFromMap(new ConcurrentHashMap<>());
    static final Set<String> RESTORING = Collections.newSetFromMap(new ConcurrentHashMap<>());
    static final Set<String> HEAD_PENDING = Collections.newSetFromMap(new ConcurrentHashMap<>());
    /** "owner|gid" of restored files to their last-seen millis, flushed to the LRU table lazily. */
    static final Map<String, Long> RESTORED_SEEN = new ConcurrentHashMap<>();

    private static ThreadFactory named(String name) {
        return runnable -> {
            Thread thread = new Thread(runnable, name);
            thread.setDaemon(true);
            thread.setPriority(Thread.MIN_PRIORITY + 1);
            return thread;
        };
    }

    static void install(Context context) {
        // From attachBaseContext the Application itself is passed; getApplicationContext() can still be null there.
        Context application = context instanceof Application || context.getApplicationContext() == null
            ? context : context.getApplicationContext();
        app = application;
        mainProcess = application.getPackageName().equals(processName());
    }

    static Context context() {
        Context context = app;
        if (context == null) {
            context = ZaloEnv.appContext(Patch.CHAT_FILE_KEEPER);
            if (context != null) install(context);
        }
        return context;
    }

    static boolean isMainProcess() {
        return mainProcess;
    }

    /** Enabled and set up (vault key present). Cached; refreshed when the settings change. */
    static boolean active() {
        Boolean cached = active;
        if (cached != null) return cached;
        Context context = context();
        if (context == null) return false;
        synchronized (VaultServices.class) {
            if (listener == null) {
                listener = (prefs, key) -> active = null;
                VaultConfig.prefs(context).registerOnSharedPreferenceChangeListener(listener);
            }
        }
        boolean value = VaultConfig.enabled(context) && VaultConfig.hasCredentials(context)
            && VaultConfig.vaultKey(context) != null && VaultConfig.vaultSalt(context) != null;
        active = value;
        return value;
    }

    static void invalidate() {
        active = null;
    }

    static VaultStore store() {
        VaultStore current = store;
        if (current == null) {
            synchronized (VaultServices.class) {
                current = store;
                if (current == null) {
                    Context context = context();
                    if (context == null) throw new IllegalStateException("no context");
                    current = new VaultStore(context);
                    store = current;
                }
            }
        }
        return current;
    }

    static S3Client client(Context context) {
        if (!VaultConfig.hasCredentials(context)) return null;
        return new S3Client(VaultConfig.endpoint(context), VaultConfig.region(context), VaultConfig.bucket(context),
            VaultConfig.accessKey(context), VaultConfig.secretKey(context));
    }

    static String key(String owner, String gid) {
        return owner + '|' + gid;
    }

    /** True when the media is recorded as uploaded. May read SQLite on a cache miss. */
    static boolean isVaulted(String owner, String gid) {
        String key = key(owner, gid);
        Boolean cached = VAULTED.get(key);
        if (cached != null) return cached;
        boolean value;
        try {
            value = store().isUploaded(owner, gid);
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "uploaded lookup failed", failure);
            return false;
        }
        VAULTED.put(key, value);
        return value;
    }

    static void rememberVaulted(String owner, String gid) {
        VAULTED.put(key(owner, gid), true);
    }

    static void forgetVaulted(String owner, String gid) {
        VAULTED.remove(key(owner, gid));
    }

    /** Wi-Fi or Ethernet, judged by the active network's transports. */
    static boolean onWifi(Context context) {
        try {
            ConnectivityManager manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (manager == null) return false;
            Network network = manager.getActiveNetwork();
            NetworkCapabilities capabilities = network == null ? null : manager.getNetworkCapabilities(network);
            return capabilities != null && (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "network state unavailable", failure);
            return false;
        }
    }

    static boolean online(Context context) {
        try {
            ConnectivityManager manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (manager == null) return false;
            Network network = manager.getActiveNetwork();
            NetworkCapabilities capabilities = network == null ? null : manager.getNetworkCapabilities(network);
            return capabilities != null && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "network state unavailable", failure);
            return false;
        }
    }

    private static String processName() {
        if (Build.VERSION.SDK_INT >= 28) return Application.getProcessName();
        try (FileInputStream in = new FileInputStream("/proc/self/cmdline")) {
            byte[] buffer = new byte[256];
            int count = in.read(buffer);
            int end = 0;
            while (end < count && buffer[end] != 0) end++;
            return new String(buffer, 0, end, StandardCharsets.UTF_8);
        } catch (IOException failure) {
            return "";
        }
    }
}
