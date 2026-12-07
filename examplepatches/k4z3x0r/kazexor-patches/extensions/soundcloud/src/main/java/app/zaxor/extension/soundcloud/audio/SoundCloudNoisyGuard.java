// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudNoisyGuard.java
// Java / Android API 26+ / Auto-pause safeguard on wired headphone unplug or Bluetooth audio disconnect

package app.zaxor.extension.soundcloud.audio;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.os.Build;
import android.os.SystemClock;
import android.view.KeyEvent;

import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudNoisyGuard {

    private static volatile boolean registered;
    private static volatile int triggerCount;

    private SoundCloudNoisyGuard() {
    }

    public static void register(Context context) {
        if (context == null) return;
        synchronized (SoundCloudNoisyGuard.class) {
            if (registered) return;
            try {
                Context app = context.getApplicationContext();
                if (app == null) app = context;
                BroadcastReceiver receiver = new BroadcastReceiver() {
                    @Override
                    public void onReceive(Context ctx, Intent intent) {
                        if (intent == null) return;
                        if (!AudioManager.ACTION_AUDIO_BECOMING_NOISY.equals(intent.getAction())) return;
                        if (!SoundCloudSettings.isActive("auto_pause_noisy")) return;
                        pauseCleanly(ctx);
                    }
                };
                IntentFilter filter = new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
                if (Build.VERSION.SDK_INT >= 33) {
                    app.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
                } else {
                    app.registerReceiver(receiver, filter);
                }
                registered = true;
            } catch (Throwable t) {
                SoundCloudLogger.warn("NoisyGuard: failed to register receiver", t);
            }
        }
    }

    public static void pauseCleanly(Context ctx) {
        if (ctx == null) return;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null || !am.isMusicActive()) return;
            long now = SystemClock.uptimeMillis();
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
            triggerCount++;
            SoundCloudLogger.info("NoisyGuard: paused playback after audio output disconnect (#" + triggerCount + ")");
        } catch (Throwable t) {
            SoundCloudLogger.warn("NoisyGuard: pause dispatch failed", t);
        }
    }

    public static int getTriggerCount() {
        return triggerCount;
    }
}
