package app.spotifybyd.extension.cluster;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.media.MediaMetadata;
import android.media.browse.MediaBrowser;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Process;
import android.util.Log;

/**
 * "Song on the BYD instrument cluster": shows the song Spotify or YouTube Music plays, its state and its progress on
 * the BYD instrument cluster.
 * <p>
 * Runs in the music app's own process. This class listens to the app's own player and decides when the cluster is told
 * something ({@link Song}: what is playing now; {@link CarCluster}: the car). Nothing is sent outside the car.
 * <p>
 * Logcat tag: {@code SpotifyBydCluster}.
 */
public final class ClusterRelay implements Handler.Callback {
    static final String TAG = "SpotifyBydCluster";

    private static final String SPOTIFY_PLAYER =
            "com.spotify.mediabrowserservice.mediabrowserservice.SpotifyMediaBrowserService";
    private static final String CONNECT_AS = "com.waze";
    /** Everything is sent again this often while a song plays: BYD's MediaController may write over it. */
    private static final long BEAT_MS = 1_500L;
    /** A pause is sent this many times, then the cluster is left to whatever plays next. */
    private static final int PAUSE_SENDS = 2;
    /** This many beats a playing song waits while the radio has the sound: it is about to be paused. */
    private static final int RADIO_BEATS = 3;
    /** The wait before each new try after the player couldn't be reached; the last one is kept. */
    private static final int[] WAIT_SECONDS = {3, 6, 12, 24, 48, 60};

    private static final int OPEN_PLAYER = 1, BEAT = 2;

    private static ClusterRelay instance;

    private final Context app;
    private final CarCluster car;
    private final Handler main = new Handler(Looper.getMainLooper(), this);
    private Link link;
    private int failedTries;

    /** The song on the cluster as far as this relay sent it, null when it shows none of ours. */
    private Song shown;
    private int pausesSent;
    private int beatsWaited;
    private boolean ownerUnknown;

    private ClusterRelay(Context app) {
        this.app = app;
        car = new CarCluster(app, musicSource());
    }

    /** Starts the relay once per process (main thread). */
    static void start(Context app) {
        if (app == null || instance != null) return;
        if (CarCluster.missing(app)) {
            Log.i(TAG, "Not a BYD head unit: no instrument cluster relay");
            return;
        }
        instance = new ClusterRelay(app);
        instance.main.sendEmptyMessage(OPEN_PLAYER);
    }

    // ---- What the patch calls from the music app's own code ----

    /**
     * Injection point: the start of Spotify's onGetRoot (package, user id). Spotify serves only the apps on its list.
     * Spotify 9.2 gives no player root to itself (com.spotify.music), so Spotify itself (this relay) asks as Waze, a
     * navigation app on the list (as Maps' Live card does), which only reads the song and its state.
     */
    public static String callerName(String name, int uid) {
        return uid == Process.myUid() ? CONNECT_AS : name;
    }

    /**
     * Injection point: the start of Spotify's player caller check (user id, package). True for Spotify itself (this
     * relay): Spotify's list checks its original signature, which a patched app no longer has.
     */
    public static boolean trusted(int uid, String name) {
        return uid == Process.myUid();
    }

    /** Injection point (Spotify 8.9): the same, asked after Spotify's caller check said no. */
    public static boolean trustedCaller(String name, int uid) {
        return trusted(uid, name);
    }

    /**
     * Injection point (YouTube Music): the start of its player allowlist check. True for the app itself (this relay).
     * [caller]'s toString() is the calling package's name.
     */
    public static boolean allowCaller(Object caller) {
        try {
            return instance != null && caller != null && instance.app.getPackageName().equals(caller.toString());
        } catch (RuntimeException e) {
            return false;       // YouTube Music's own check then decides
        }
    }

    /**
     * The music source the cluster is told (BYD's MUSIC_SOURCE_* numbers): local music (1), for YouTube Music. For
     * Spotify the patch returns Spotify (18) here. With no source set, or 26, the car showed nothing.
     */
    private static int musicSource() {
        return 1;
    }

    // ---- The player (main thread) ----

    @Override
    public boolean handleMessage(Message message) {
        if (message.what == OPEN_PLAYER) {
            ComponentName player = findPlayer();
            if (player == null) Log.w(TAG, "No player (media browser service) in " + app.getPackageName());
            else (link = new Link()).open(player);
        } else {
            tell(true);
            main.sendEmptyMessageDelayed(BEAT, BEAT_MS);
        }
        return true;
    }

    /** Spotify 9.2's own player service by its name, in any other app the first media browser service it has. */
    private ComponentName findPlayer() {
        ComponentName spotify = new ComponentName(app, SPOTIFY_PLAYER);
        try {
            app.getClassLoader().loadClass(SPOTIFY_PLAYER);
            return spotify;
        } catch (ClassNotFoundException | LinkageError notSpotify) {
            Intent any = new Intent("android.media.browse.MediaBrowserService").setPackage(app.getPackageName());
            for (ResolveInfo found : app.getPackageManager().queryIntentServices(any, 0)) {
                if (found.serviceInfo != null) return new ComponentName(app, found.serviceInfo.name);
            }
            return null;
        }
    }

    /** One connection to the player, from asking for it until it is lost. A lost one is never used again. */
    private final class Link extends MediaController.Callback {
        private MediaBrowser door;
        private MediaController player;
        private boolean lost;

        void open(ComponentName service) {
            try {
                door = new MediaBrowser(app, service, new MediaBrowser.ConnectionCallback() {
                    @Override
                    public void onConnected() {
                        if (!lost) listen();
                    }

                    @Override
                    public void onConnectionFailed() {
                        lose("the player refused the connection");
                    }

                    @Override
                    public void onConnectionSuspended() {
                        lose("the player went away");
                    }
                }, null);
                door.connect();
            } catch (RuntimeException e) {
                lose(e.toString());
            }
        }

        private void listen() {
            try {
                player = new MediaController(app, door.getSessionToken());
                player.registerCallback(this, main);
            } catch (RuntimeException e) {
                lose("no session: " + e);
                return;
            }
            Log.i(TAG, "Connected to the player");
            failedTries = 0;
            main.removeMessages(BEAT);
            main.sendEmptyMessage(BEAT);
        }

        /** Lets go of the player and tries again later: each time in a row it fails, after a longer wait. */
        private void lose(String why) {
            if (lost) return;
            lost = true;
            Log.w(TAG, "Player: " + why);
            main.removeMessages(BEAT);
            if (player != null) player.unregisterCallback(this);
            try {
                if (door != null) door.disconnect();
            } catch (RuntimeException alreadyClosed) {
                Log.d(TAG, "Player: " + alreadyClosed);
            }
            int wait = WAIT_SECONDS[Math.min(failedTries++, WAIT_SECONDS.length - 1)];
            main.sendEmptyMessageDelayed(OPEN_PLAYER, wait * 1_000L);
        }

        @Override
        public void onPlaybackStateChanged(PlaybackState now) {
            if (!lost) tell(false);
        }

        @Override
        public void onMetadataChanged(MediaMetadata now) {
            if (!lost) tell(false);
        }

        @Override
        public void onSessionDestroyed() {
            if (lost) return;
            takeAway();
            lose("its session ended");
        }
    }

    // ---- When the cluster is told what (main thread) ----

    /**
     * Tells the cluster what plays now. The players report the same song many times in a row, so between two [beat]s
     * only a new title or a new state is sent.
     * <p>
     * BYD's MediaController tells the cluster a radio station only once. Anything sent after it would stay there instead
     * of the station, so nothing is sent once another player has the sound.
     */
    private void tell(boolean beat) {
        Song now = link == null || link.player == null ? null : Song.of(link.player, shown);
        if (now == null) return;
        switch (now.state) {
            case Song.STOPPED:
                takeAway();
                return;
            case Song.PAUSED:
                if (now.title == null || !beat && now.sameAs(shown)) return;
                // A song paused before anything played (the app just opened) doesn't take the cluster over.
                if (shown == null) return;
                String owner = soundOwner();
                if (isOther(owner)) {
                    forget();
                    return;
                }
                // Without knowing the owner, a second pause could come after the radio's station.
                if (pausesSent >= (owner == null ? 1 : PAUSE_SENDS)) return;
                pausesSent++;
                break;
            default:
                if (now.title == null || !beat && now.sameAs(shown)) return;
                if (!isRadio(soundOwner())) beatsWaited = 0;
                else if (beatsWaited < RADIO_BEATS) {
                    if (beat) beatsWaited++;
                    return;
                }
                pausesSent = 0;
        }
        shown = now;
        car.show(now);
    }

    /** The player stopped. After a pause the cluster may already show something else, so it is cleared only from play. */
    private void takeAway() {
        if (shown != null && pausesSent == 0 && !isOther(soundOwner())) car.clear();
        forget();
    }

    private void forget() {
        shown = null;
        pausesSent = 0;
    }

    // ---- Who has the sound ----

    /** The app that has the sound (audio focus) now, "" for none, null when this head unit doesn't tell. */
    private String soundOwner() {
        if (ownerUnknown) return null;
        try {
            // BYD's own addition to Android, which its MediaController uses for the same question.
            Object audio = app.getSystemService(Context.AUDIO_SERVICE);
            Object owner = audio.getClass().getMethod("getCurrentAudioFocusPackage").invoke(audio);
            return owner == null ? "" : owner.toString();
        } catch (ReflectiveOperationException | RuntimeException e) {
            ownerUnknown = true;
            Log.i(TAG, "This head unit doesn't tell which app has the sound: " + e);
            return null;
        }
    }

    private boolean isOther(String owner) {
        return owner != null && !owner.isEmpty() && !owner.equals(app.getPackageName());
    }

    /** BYD's Media Center, which plays the radio. */
    private static boolean isRadio(String owner) {
        return owner != null && owner.startsWith("com.byd.") && owner.contains("mediacenter");
    }
}
