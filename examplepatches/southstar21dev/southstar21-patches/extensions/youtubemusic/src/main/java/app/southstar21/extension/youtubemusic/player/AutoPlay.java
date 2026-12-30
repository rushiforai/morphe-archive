package app.southstar21.extension.youtubemusic.player;

import android.Manifest;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;

import java.lang.ref.WeakReference;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Player tweaks: the last song plays by itself when Bluetooth headphones connect, when a wired
 * headset is plugged in, or when YouTube Music is opened, each with its own switch. It presses Play
 * the way a headset's button does, so YouTube Music picks up where it left off. {@link AutoPlayRules}
 * says when it stays quiet.
 * <p>
 * Bluetooth is noticed by {@link HeadphonesReceiver}, which Android starts even while YouTube Music
 * is closed. Android tells no closed app about a wired headset, so that one works while YouTube Music
 * is open or in the background. Neither costs anything while its switch is off.
 */
public final class AutoPlay {
    private static final String MEDIA_BUTTON_RECEIVER = "androidx.media.session.MediaButtonReceiver";
    private static final int PERMISSION_REQUEST = 0x5321;
    /** From a headset showing up until the sound goes to it. */
    private static final long SETTLE_MS = 700;
    /** From YouTube Music opening until it has put its last song back. */
    private static final long OPEN_MS = 1200;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile long startedAt = -1;
    private static AudioDeviceCallback wired;
    private static WeakReference<Activity> opened = new WeakReference<>(null);

    private AutoPlay() {
    }

    /** Since when YouTube Music has been in front (elapsed ms), or 0. */
    private static long inFrontSince;
    /** News this fresh after coming to the front may be old: a frozen app hears of a headset only then. */
    private static final long FRESH_MS = 3000;

    /** Called as the main activity gets or loses focus. */
    static void onFocus(Activity activity) {
        if (!activity.hasWindowFocus()) inFrontSince = 0;
        else if (inFrontSince == 0) inFrontSince = SystemClock.elapsedRealtime();
    }

    /** YouTube Music is in use: in front for a moment already, or behind with its player in the notifications. */
    private static boolean inUse(Context context) {
        return inFrontSince != 0 ? SystemClock.elapsedRealtime() - inFrontSince > FRESH_MS
                : Playback.notificationSession(context) != null;
    }

    /** Called once for each main activity, as it gets focus. */
    static void onActivity(Activity activity) {
        Activity before = opened.get();
        opened = new WeakReference<>(activity);
        watchWired(activity);
        if (!Settings.autoPlayOpen()) return;
        // Built again for a new theme or size, or opened by a link, a widget or another app: not the app being opened.
        if (before != null && before.isChangingConfigurations()) return;
        Intent intent = activity.getIntent();
        if (intent == null || !Intent.ACTION_MAIN.equals(intent.getAction()) || !intent.hasCategory(Intent.CATEGORY_LAUNCHER)) return;
        MAIN.postDelayed(() -> {
            if (!activity.isDestroyed() && activity.hasWindowFocus()) start(activity, AutoPlayRules.APP_OPENED);
        }, OPEN_MS);
    }

    /** A switch changed: listens for what's on, and for nothing else. */
    public static void refresh(Activity activity) {
        watchWired(activity);
    }

    /** The Bluetooth switch changed: its receiver goes on or off, with the permission it needs asked for once it's on. */
    public static void refreshBluetooth(Activity activity) {
        boolean on = Settings.autoPlayBluetooth();
        activity.getPackageManager().setComponentEnabledSetting(new ComponentName(activity, HeadphonesReceiver.class),
                on ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED : PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP);
        if (on && Build.VERSION.SDK_INT >= 31
                && activity.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            activity.requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT}, PERMISSION_REQUEST);
        }
    }

    private static void watchWired(Context context) {
        Context app = context.getApplicationContext();
        AudioManager audio = app.getSystemService(AudioManager.class);
        if (audio == null) return;
        if (!Settings.autoPlayWired()) {
            if (wired != null) audio.unregisterAudioDeviceCallback(wired);
            wired = null;
            return;
        }
        if (wired != null) return;
        wired = new AudioDeviceCallback() {
            /** The first call only lists what's there already. */
            private boolean listed;

            @Override
            public void onAudioDevicesAdded(AudioDeviceInfo[] added) {
                boolean first = !listed;
                listed = true;
                if (first || !hasOutput(added, AudioOutput.WIRED)) return;
                MAIN.postDelayed(() -> {
                    if (inUse(app)) start(app, AutoPlayRules.WIRED);
                }, SETTLE_MS);
            }
        };
        audio.registerAudioDeviceCallback(wired, MAIN);
    }

    private static boolean hasOutput(AudioDeviceInfo[] devices, int kind) {
        for (AudioDeviceInfo device : devices) if (device.isSink() && AudioOutput.kindOf(device.getType()) == kind) return true;
        return false;
    }

    /**
     * Bluetooth headphones connected: plays once the sound can go to them, which takes a moment, or
     * gives up after {@code waitMs}. {@code done} runs either way.
     */
    static void onBluetooth(Context context, long waitMs, Runnable done) {
        AudioManager audio = context.getSystemService(AudioManager.class);
        if (audio == null) {
            done.run();
            return;
        }
        AudioDeviceCallback callback = new AudioDeviceCallback() {
            private boolean found;

            @Override
            public void onAudioDevicesAdded(AudioDeviceInfo[] added) {
                if (found || !hasOutput(added, AudioOutput.BLUETOOTH)) return;
                found = true;
                MAIN.removeCallbacksAndMessages(this);
                audio.unregisterAudioDeviceCallback(this);
                MAIN.postDelayed(() -> {
                    start(context, AutoPlayRules.BLUETOOTH);
                    done.run();
                }, SETTLE_MS);
            }
        };
        audio.registerAudioDeviceCallback(callback, MAIN);
        MAIN.postAtTime(() -> {
            audio.unregisterAudioDeviceCallback(callback);
            done.run();
        }, callback, SystemClock.uptimeMillis() + waitMs);
    }

    private static void start(Context context, int why) {
        try {
            AudioManager audio = context.getSystemService(AudioManager.class);
            if (audio == null) return;
            long now = SystemClock.elapsedRealtime();
            if (!AutoPlayRules.mayStart(why, AudioOutput.current(context), audio.getMode() == AudioManager.MODE_NORMAL,
                    audio.isMusicActive(), startedAt < 0 ? -1 : now - startedAt)) return;
            startedAt = now;
            MediaSession.Token session = Playback.notificationSession(context);
            if (session != null) {
                new MediaController(context, session).getTransportControls().play();
                return;
            }
            // Nothing in the notifications: YouTube Music starts its playback for a headset's Play button.
            for (int action : new int[]{KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP}) {
                context.sendBroadcast(new Intent(Intent.ACTION_MEDIA_BUTTON)
                        .setClassName(context, MEDIA_BUTTON_RECEIVER)
                        .putExtra(Intent.EXTRA_KEY_EVENT, new KeyEvent(action, KeyEvent.KEYCODE_MEDIA_PLAY)));
            }
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Auto play", t);
        }
    }
}
