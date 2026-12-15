package oto.lastfm;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import org.json.JSONObject;

final class LastFm {
    // Built-in Last.fm client credentials from Morphe v2.6.0.
    private static final String DEFAULT_API_KEY = "986d00852eea80eda8b2930e0abf5c46";
    private static final String DEFAULT_SECRET = "1d802c749ccec53103400582fcaebd01";

    static final class Account {
        final String apiKey;
        final String secret;
        final String user;
        final String session;
        final boolean enabled;

        Account(String apiKey, String secret, String user, String session, boolean enabled) {
            this.apiKey = apiKey;
            this.secret = secret;
            this.user = user;
            this.session = session;
            this.enabled = enabled;
        }

        boolean linked() { return !session.isEmpty() && !user.isEmpty(); }

        Account withSession(String name, String key) {
            return new Account(apiKey, secret, name, key, !name.equalsIgnoreCase(user) || enabled);
        }

        boolean usesBuiltInApi() {
            return apiKey.equals(DEFAULT_API_KEY) && secret.equals(DEFAULT_SECRET);
        }

        String id() {
            return LastFmClient.hash("SHA-256", apiKey.toLowerCase(Locale.ROOT) + "\n" + user.toLowerCase(Locale.ROOT));
        }

        LastFmClient client() throws Exception {
            return new LastFmClient(new URL("https://ws.audioscrobbler.com/2.0/"), apiKey, secret);
        }
    }

    private static LastFm instance;
    final ScheduledExecutorService database = Executors.newSingleThreadScheduledExecutor();
    final ScheduledExecutorService network = Executors.newSingleThreadScheduledExecutor();
    private final AndroidStore store;
    volatile Account account = new Account(DEFAULT_API_KEY, DEFAULT_SECRET, "", "", false);
    volatile ScrobbleOptions options;
    private volatile Listening.Track latestNowPlaying;
    private ScheduledFuture<?> delivery;
    private long retry = 15;

    static synchronized LastFm get(Context context) {
        if (instance == null) instance = new LastFm(context.getApplicationContext());
        return instance;
    }

    private LastFm(Context context) {
        store = new AndroidStore(context);
        options = store.options();
        database.execute(() -> {
            try {
                JSONObject saved = store.load();
                String apiKey = saved.optString("apiKey");
                String secret = saved.optString("secret");
                String session = saved.optString("session");
                if (apiKey.isEmpty() && secret.isEmpty() && session.isEmpty()) {
                    apiKey = DEFAULT_API_KEY;
                    secret = DEFAULT_SECRET;
                }
                account = new Account(apiKey, secret, saved.optString("user"), session,
                        saved.optBoolean("enabled", !session.isEmpty()));
            } catch (Exception ignored) {
                // Reconnecting replaces credentials that can no longer be decrypted.
            }
            kick();
        });
        ConnectivityManager manager = context.getSystemService(ConnectivityManager.class);
        if (manager != null) {
            try {
                manager.registerDefaultNetworkCallback(new ConnectivityManager.NetworkCallback() {
                    @Override public void onAvailable(Network available) { kick(); }
                });
            } catch (RuntimeException ignored) {
                // Scheduled delivery also covers network changes.
            }
        }
    }

    void save(Account next) throws Exception {
        JSONObject data = new JSONObject();
        data.put("apiKey", next.apiKey);
        data.put("secret", next.secret);
        data.put("user", next.user);
        data.put("session", next.session);
        data.put("enabled", next.enabled);
        store.save(data);
        account = next;
        kick();
    }

    void enqueue(String accountId, Listening.Play play) {
        ScrobbleOptions activeOptions = options;
        database.execute(() -> {
            Listening.Track metadata = activeOptions.metadata(play.track);
            if (metadata.hasMetadata()) persist(accountId, new Listening.Play(metadata, play.timestamp));
        });
    }

    synchronized void setOption(String name, Object value) {
        store.setOption(name, value);
        options = store.options();
    }

    void clearNowPlaying() { latestNowPlaying = null; }

    void nowPlaying(String accountId, Listening.Track track) {
        Account active = account;
        ScrobbleOptions activeOptions = options;
        latestNowPlaying = track;
        network.execute(() -> {
            if (active != account || !active.linked() || !active.enabled || !accountId.equals(active.id())
                    || !options.nowPlaying || latestNowPlaying != track) return;
            try {
                Listening.Track metadata = activeOptions.metadata(track);
                if (metadata.hasMetadata()) active.client().nowPlaying(active.session, metadata);
            } catch (Exception ignored) {
                // Now Playing is transient and should not be retried after the track has changed.
            }
        });
    }

    void favorite(Listening.Track track, boolean liked) {
        Account active = account;
        ScrobbleOptions activeOptions = options;
        if (!active.linked() || !activeOptions.syncFavorites) return;
        network.execute(() -> {
            if (active != account || !options.syncFavorites) return;
            try {
                Listening.Track metadata = activeOptions.metadata(track);
                if (metadata.hasMetadata()) active.client().favorite(active.session, metadata, liked);
            } catch (Exception ignored) {
                // Favorite sync is independent of the persistent scrobble queue.
            }
        });
    }

    private void persist(String accountId, Listening.Play play) {
        try {
            store.add(accountId, play);
            kick();
        } catch (android.database.sqlite.SQLiteException ignored) {
            database.schedule(() -> persist(accountId, play), 15, TimeUnit.SECONDS);
        }
    }

    synchronized void kick() { schedule(0); }

    private synchronized void schedule(long seconds) {
        if (delivery != null) delivery.cancel(false);
        delivery = network.schedule(this::deliver, seconds, TimeUnit.SECONDS);
    }

    private void deliver() {
        Account active = account;
        if (!active.linked() || !active.enabled) return;
        try {
            String accountId = active.id();
            DeliveryQueue.Entry entry = store.first(accountId);
            if (entry == null) {
                retry = 15;
                return;
            }
            LastFmClient client = active.client();
            DeliveryQueue.Result result = new DeliveryQueue(store).send(accountId, entry, play -> {
                if (active != account) return DeliveryQueue.Result.RETRY;
                Listening.Track track = play.track;
                if (options.fillAlbum && !Listening.Track.known(track.album)) {
                    try {
                        track = client.fillAlbum(track);
                    } catch (Exception ignored) {
                        // Missing album details do not prevent delivery of otherwise valid metadata.
                    }
                }
                return active == account ? client.scrobble(active.session, new Listening.Play(track, play.timestamp))
                        : DeliveryQueue.Result.RETRY;
            });
            if (account != active) return;
            if (result == DeliveryQueue.Result.REAUTHENTICATE) {
                database.execute(() -> {
                    try {
                        if (account == active) save(new Account(active.apiKey, active.secret, active.user, "", active.enabled));
                    } catch (Exception ignored) {
                        schedule(60);
                    }
                });
                return;
            }
            if (result != DeliveryQueue.Result.RETRY) {
                retry = 15;
                schedule(1);
                return;
            }
        } catch (Exception ignored) {
            // Credentials and response bodies are never written to logs.
        }
        schedule(retry);
        retry = Math.min(3600, retry * 2);
    }
}
