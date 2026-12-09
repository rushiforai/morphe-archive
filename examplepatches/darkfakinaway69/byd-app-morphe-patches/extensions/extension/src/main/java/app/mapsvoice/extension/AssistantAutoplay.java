package app.mapsvoice.extension;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.media.MediaMetadata;
import android.media.browse.MediaBrowser;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;

import java.lang.ref.WeakReference;

/**
 * YouTube Music: plays the top result of a "play from search" request (MEDIA_PLAY_FROM_SEARCH) instead of only
 * showing the search results.
 *
 * YouTube Music's own media session already knows how to play from a search (Google Assistant and Android Auto use
 * it), but it only takes that command from apps on its allowlist. YouTube Music itself is always on the list, so this
 * connects to its own media browser service from inside the app and sends the command to its session.
 *
 * When the request also asks for BACKGROUND, YouTube Music steps aside (moves its screen to the back) as soon as the
 * song plays, so whatever was open before shows again while the music keeps playing.
 */
@SuppressWarnings("unused")
public final class AssistantAutoplay {
    private static final String TAG = "AssistantAutoplay";
    /** Sent by BYD Destroyer Assistant (com.overlay.byd.destroyer.assistant). */
    public static final String EXTRA_AUTOPLAY = "com.overlay.byd.destroyer.assistant.extra.AUTOPLAY";
    /** true = play without keeping YouTube Music on screen. */
    public static final String EXTRA_BACKGROUND = "com.overlay.byd.destroyer.assistant.extra.BACKGROUND";
    private static final String PLAY_FROM_SEARCH = "android.media.action.MEDIA_PLAY_FROM_SEARCH";
    private static final String BROWSER_SERVICE =
            "com.google.android.apps.youtube.music.mediabrowser.MusicBrowserService";
    /** How long to keep the connection while waiting for the song to start. */
    private static final long WAIT_MS = 20_000;

    private static volatile boolean requested;
    private static volatile boolean background;
    private static final Handler main = new Handler(Looper.getMainLooper());

    /** The screen of YouTube Music that is in front (to move it to the back for BACKGROUND requests). */
    private static volatile WeakReference<Activity> front = new WeakReference<>(null);
    private static boolean tracking;

    private AssistantAutoplay() {
    }

    /** The assistant's package name. */
    private static final String ASSISTANT = "com.overlay.byd.destroyer.assistant";

    /**
     * Injection point: the start of YouTube Music's player allowlist check. True = let this app connect to the
     * player (like Google Assistant), so it can play songs in the background without opening YouTube Music.
     * [caller] is YouTube Music's own "calling app" object; its toString() is the package name.
     */
    public static boolean allowCaller(Object caller) {
        try {
            return caller != null && ASSISTANT.equals(caller.toString());
        } catch (Throwable t) {
            return false;
        }
    }

    /** Changed by the patch when "Every request" is chosen. */
    private static boolean everyRequest() {
        return false;
    }

    /** Injection point: the start of the method that handles the intent MusicActivity was opened with. */
    public static void onIntent(Intent intent) {
        try {
            requested = intent != null
                    && PLAY_FROM_SEARCH.equals(intent.getAction())
                    && (everyRequest() || intent.getBooleanExtra(EXTRA_AUTOPLAY, false));
            background = requested && intent.getBooleanExtra(EXTRA_BACKGROUND, false);
            if (background) track(context());
        } catch (Throwable t) {
            requested = false;   // a bad extra from another app
            background = false;
        }
    }

    /**
     * Injection point: where MusicActivity is about to open the search for [query].
     * Returns true when the song is being played instead, so the search page is skipped.
     */
    public static boolean playInstead(String query) {
        if (!requested) return false;
        requested = false;
        boolean hide = background;
        background = false;
        if (TextUtils.isEmpty(query)) return false;
        Context context = context();
        if (context == null) return false;
        main.post(() -> play(context, query, hide));
        return true;
    }

    private static void play(Context context, String query, boolean hide) {
        final MediaBrowser[] browser = new MediaBrowser[1];
        final boolean[] done = new boolean[1];
        final MediaController[] controller = new MediaController[1];
        final MediaController.Callback[] watch = new MediaController.Callback[1];

        Runnable finish = () -> {
            if (done[0]) return;
            done[0] = true;
            try {
                if (controller[0] != null && watch[0] != null) controller[0].unregisterCallback(watch[0]);
            } catch (Throwable ignored) {
            }
            try {
                browser[0].disconnect();
            } catch (Throwable ignored) {
            }
        };

        try {
            browser[0] = new MediaBrowser(context, new ComponentName(context, BROWSER_SERVICE),
                    new MediaBrowser.ConnectionCallback() {
                        @Override
                        public void onConnected() {
                            try {
                                MediaController c = new MediaController(context, browser[0].getSessionToken());
                                controller[0] = c;
                                // An older song may already be playing: wait for the change to the new one.
                                final boolean[] changed = new boolean[1];
                                watch[0] = new MediaController.Callback() {
                                    @Override
                                    public void onPlaybackStateChanged(PlaybackState state) {
                                        if (state == null) return;
                                        if (state.getState() != PlaybackState.STATE_PLAYING) {
                                            changed[0] = true;
                                        } else if (changed[0]) {
                                            finish.run();
                                            if (hide) stepAside();
                                        }
                                    }

                                    @Override
                                    public void onMetadataChanged(MediaMetadata metadata) {
                                        changed[0] = true;
                                    }
                                };
                                c.registerCallback(watch[0], main);
                                c.getTransportControls().playFromSearch(query, new Bundle());
                                Log.i(TAG, "Playing the top result for: " + query);
                            } catch (Throwable t) {
                                Log.w(TAG, "Could not play, opening the search", t);
                                finish.run();
                                openSearch(context, query);
                            }
                        }

                        @Override
                        public void onConnectionFailed() {
                            Log.w(TAG, "Player connection refused, opening the search");
                            finish.run();
                            openSearch(context, query);
                        }

                        @Override
                        public void onConnectionSuspended() {
                            finish.run();
                        }
                    }, null);
            browser[0].connect();
            main.postDelayed(finish, WAIT_MS);
        } catch (Throwable t) {
            Log.w(TAG, "Could not connect, opening the search", t);
            finish.run();
            openSearch(context, query);
        }
    }

    /** BACKGROUND: the song plays, so YouTube Music's screen goes to the back (the music keeps playing). */
    private static void stepAside() {
        try {
            Activity a = front.get();
            if (a != null && !a.isFinishing()) {
                a.moveTaskToBack(true);
                Log.i(TAG, "Playing in the background");
            }
        } catch (Throwable t) {
            Log.w(TAG, "Could not move to the background", t);
        }
    }

    /** Remembers which YouTube Music screen is in front, so stepAside() can move it to the back. */
    private static void track(Context context) {
        if (tracking || !(context instanceof Application)) return;
        tracking = true;
        ((Application) context).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                front = new WeakReference<>(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                front = new WeakReference<>(activity);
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
        });
    }

    /** What YouTube Music would have done without the patch. */
    private static void openSearch(Context context, String query) {
        try {
            context.startActivity(new Intent(Intent.ACTION_SEARCH)
                    .setPackage(context.getPackageName())
                    .putExtra("query", query)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Throwable ignored) {
        }
    }

    private static Context context() {
        try {
            Object application = Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            if (application instanceof Context) return (Context) application;
        } catch (Throwable ignored) {
        }
        return null;
    }
}
