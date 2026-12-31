package app.spotifybyd.extension.resume;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.browse.MediaBrowser;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import app.spotifybyd.extension.SpotifyPlayer;

/**
 * Plays on after a restart: connects to the app's own player and presses play until the song really plays.
 * <p>
 * It looks twice a second ({@link #look}). Play is pressed with longer and longer waits in between, because the
 * internet of a car may take a minute to come up, and right away when it does. It is not pressed while the player is
 * loading, during a call, or while another app has the sound. It stops for good when the song has played for a few
 * seconds, when the driver pauses it, when another app keeps the sound, or after two minutes.
 */
final class Resume implements Runnable {
    private static final String TAG = WasPlaying.TAG;
    private static final long LOOK_MS = 500;
    private static final long LONGEST_MS = 120_000;
    /** The player shows the last song within this time after connecting; if it doesn't, play is pressed anyway. */
    private static final long SONG_MS = 4_500;
    private static final long CONNECT_MS = 10_000, CONNECT_AGAIN_MS = 1_000;
    /** Played this long, it plays: a player may say so for a moment before it has any sound. */
    private static final long PLAYS_MS = 3_000;
    /** A pause after this long is the driver's. */
    private static final long HEARD_MS = 1_500;
    private static final long OTHER_KEEPS_MS = 15_000;
    /** Loading for longer than this, play is pressed again. */
    private static final long STUCK_MS = 20_000;
    /** The waits after each press of play; the last one is kept. */
    private static final long[] WAITS_MS = {2_000, 3_000, 5_000, 8_000, 12_000, 20_000, 30_000};

    private final Context app;
    private final Runnable done;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final AudioManager audio;
    private final ConnectivityManager net;
    private boolean ended;

    private MediaBrowser door;
    private MediaController player;
    private long connectedAt, connectAt, connectUntil;

    private long deadline, nextPress, playingSince, loadingSince, otherSince;
    private int presses;
    private volatile boolean online;

    private final ConnectivityManager.NetworkCallback network = new ConnectivityManager.NetworkCallback() {
        @Override
        public void onCapabilitiesChanged(Network n, NetworkCapabilities can) {
            boolean works = can.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    && (android.os.Build.VERSION.SDK_INT < 23 || can.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED));
            if (works && !online) main.post(() -> nextPress = 0);
            online = works;
        }

        @Override
        public void onLost(Network n) {
            online = false;
        }
    };

    Resume(Context context, Runnable done) {
        app = context.getApplicationContext();
        this.done = done;
        audio = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
        net = (ConnectivityManager) app.getSystemService(Context.CONNECTIVITY_SERVICE);
    }

    void start() {
        Log.i(TAG, "A song was playing when the head unit went off: playing on");
        deadline = now() + LONGEST_MS;
        try {
            net.registerNetworkCallback(new NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).build(), network);
        } catch (RuntimeException e) {
            Log.w(TAG, "Network", e);
        }
        main.post(this);
    }

    void stop() {
        if (ended) return;
        ended = true;
        main.removeCallbacks(this);
        try {
            net.unregisterNetworkCallback(network);
        } catch (RuntimeException notRegistered) {
            Log.d(TAG, "Network: " + notRegistered);
        }
        disconnect();
    }

    private void end(String why) {
        Log.i(TAG, why);
        stop();
        done.run();
    }

    @Override
    public void run() {
        if (ended) return;
        try {
            look();
        } catch (RuntimeException e) {
            Log.w(TAG, "Player", e);
            disconnect();
        }
        if (!ended) main.postDelayed(this, LOOK_MS);
    }

    private void look() {
        long now = now();
        int mode = audio.getMode();
        if (mode == AudioManager.MODE_RINGTONE || mode == AudioManager.MODE_IN_CALL || mode == AudioManager.MODE_IN_COMMUNICATION) {
            deadline += LOOK_MS;    // a call doesn't use up the time
            otherSince = playingSince = 0;
            return;
        }
        if (now > deadline) {
            end("The song didn't start within " + LONGEST_MS / 1_000 + " s (" + presses + " tries)");
            return;
        }
        if (player == null) {
            connect(now);
            return;
        }

        PlaybackState state = player.getPlaybackState();
        switch (state == null ? PlaybackState.STATE_NONE : state.getState()) {
            case PlaybackState.STATE_PLAYING:
                loadingSince = otherSince = 0;
                if (playingSince == 0) playingSince = now;
                if (now - playingSince >= PLAYS_MS) end("The song plays (" + presses + " tries)");
                return;
            case PlaybackState.STATE_BUFFERING:
            case PlaybackState.STATE_CONNECTING:
            case PlaybackState.STATE_SKIPPING_TO_NEXT:
            case PlaybackState.STATE_SKIPPING_TO_PREVIOUS:
            case PlaybackState.STATE_SKIPPING_TO_QUEUE_ITEM:
                playingSince = 0;
                if (loadingSince == 0) loadingSince = now;
                if (now - loadingSince < STUCK_MS) return;
                loadingSince = 0;
                break;
            default:
                loadingSince = 0;
                // Without internet the player may give up by itself, so only a pause with internet is the driver's.
                if (playingSince != 0 && now - playingSince >= HEARD_MS && online) {
                    end("Paused by the driver or another app");
                    return;
                }
                playingSince = 0;
        }

        if (otherHasSound()) {
            if (otherSince == 0) otherSince = now;
            if (now - otherSince >= OTHER_KEEPS_MS) end("Another app has the sound");
            return;
        }
        otherSince = 0;
        if (now < nextPress || !hasSong() && now - connectedAt < SONG_MS) return;
        nextPress = now + WAITS_MS[Math.min(presses++, WAITS_MS.length - 1)];
        player.getTransportControls().play();
    }

    private boolean hasSong() {
        MediaMetadata song = player.getMetadata();
        if (song == null) return false;
        CharSequence title = song.getText(MediaMetadata.METADATA_KEY_TITLE);
        return title != null && title.length() > 0;
    }

    /** Whether another app has the sound: BYD's head unit tells which app it is, another Android only that one plays. */
    private boolean otherHasSound() {
        try {
            Object owner = AudioManager.class.getMethod("getCurrentAudioFocusPackage").invoke(audio);
            return owner != null && !owner.toString().isEmpty() && !owner.toString().equals(app.getPackageName());
        } catch (ReflectiveOperationException | RuntimeException notThisHeadUnit) {
            return audio.isMusicActive();
        }
    }

    // ---- The connection to the app's own player ----

    private void connect(long now) {
        if (door != null && now > connectUntil) disconnect();
        if (door != null || now < connectAt) return;
        connectAt = now + CONNECT_AGAIN_MS;
        connectUntil = now + CONNECT_MS;
        ComponentName service = service();
        if (service == null) {
            end("This app has no player");
            return;
        }
        MediaBrowser[] mine = new MediaBrowser[1];
        door = mine[0] = new MediaBrowser(app, service, new MediaBrowser.ConnectionCallback() {
            @Override
            public void onConnected() {
                if (mine[0] != door) return;
                player = new MediaController(app, door.getSessionToken());
                connectedAt = now();
            }

            @Override
            public void onConnectionFailed() {
                if (mine[0] == door) disconnect();
            }

            @Override
            public void onConnectionSuspended() {
                if (mine[0] == door) disconnect();
            }
        }, null);
        door.connect();
    }

    private void disconnect() {
        MediaBrowser old = door;
        door = null;
        player = null;
        if (old == null) return;
        try {
            old.disconnect();
        } catch (RuntimeException alreadyClosed) {
            Log.d(TAG, "Player: " + alreadyClosed);
        }
    }

    private ComponentName service() {
        String spotify = SpotifyPlayer.service(app);
        if (spotify != null) return new ComponentName(app, spotify);
        Intent any = new Intent("android.media.browse.MediaBrowserService").setPackage(app.getPackageName());
        for (ResolveInfo found : app.getPackageManager().queryIntentServices(any, 0)) {
            if (found.serviceInfo != null) return new ComponentName(app, found.serviceInfo.name);
        }
        return null;
    }

    private static long now() {
        return SystemClock.elapsedRealtime();
    }
}
