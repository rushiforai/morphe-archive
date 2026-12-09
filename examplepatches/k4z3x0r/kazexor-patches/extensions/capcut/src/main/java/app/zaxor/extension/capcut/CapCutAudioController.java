// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutAudioController.java
// Java / Android API 26+ / API 33+ RECEIVER_NOT_EXPORTED headphone auto-pause, ear guard, loudness monitor & BT A2DP badge

package app.zaxor.extension.capcut;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.audiofx.LoudnessEnhancer;
import android.os.Build;
import android.view.KeyEvent;
import android.widget.Toast;

@SuppressWarnings("unused")
public final class CapCutAudioController {
    private static BroadcastReceiver noisyReceiver;
    private static volatile boolean receiverRegistered;
    private static LoudnessEnhancer loudnessEnhancer;
    private static volatile boolean btToastShownThisSession;

    private CapCutAudioController() { }

    public static synchronized void registerNoisyReceiver(Context ctx) {
        if (ctx == null || receiverRegistered) return;
        final Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        noisyReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (intent == null || !AudioManager.ACTION_AUDIO_BECOMING_NOISY.equals(intent.getAction())) return;
                if (!CapCutSettings.isFeatureActive(CapCutPatchFeature.HEADPHONE_DISCONNECT_AUTOPAUSE)) return;
                dispatchMediaPause(context);
                CapCutLogger.recordHit("headphone_disconnect_autopause");
            }
        };
        try {
            IntentFilter filter = new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
            if (Build.VERSION.SDK_INT >= 33) {
                Api33Receiver.registerNotExported(app, noisyReceiver, filter);
            } else {
                app.registerReceiver(noisyReceiver, filter);
            }
            receiverRegistered = true;
        } catch (Throwable ignored) { }
    }

    private static final class Api33Receiver {
        static void registerNotExported(Context app, BroadcastReceiver receiver, IntentFilter filter) {
            app.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
        }
    }

    public static void dispatchMediaPause(Context ctx) {
        if (ctx == null) return;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE));
                am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE));
            }
        } catch (Throwable ignored) { }
    }

    public static void onEnterEditor(Activity activity) {
        if (activity == null) return;
        try {
            AudioManager am = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;

            boolean hasHeadphones = false;
            boolean hasBtA2dp = false;
            AudioDeviceInfo[] outputs = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
            if (outputs != null) {
                for (AudioDeviceInfo dev : outputs) {
                    int type = dev.getType();
                    if (type == AudioDeviceInfo.TYPE_WIRED_HEADSET
                            || type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES
                            || type == AudioDeviceInfo.TYPE_USB_HEADSET
                            || type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                            || type == AudioDeviceInfo.TYPE_BLE_HEADSET) {
                        hasHeadphones = true;
                    }
                    if (type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP) {
                        hasBtA2dp = true;
                    }
                }
            }

            if (hasHeadphones && CapCutSettings.isFeatureActive(CapCutPatchFeature.EAR_HEALTH_VOLUME_GUARD)) {
                int maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                int curVol = am.getStreamVolume(AudioManager.STREAM_MUSIC);
                int safeCap = Math.max(1, Math.round(maxVol * (CapCutSettings.getEarSafePct() / 100f)));
                if (curVol > safeCap) {
                    am.setStreamVolume(AudioManager.STREAM_MUSIC, safeCap, 0);
                    CapCutLogger.recordHit("ear_health_volume_guard");
                }
            }

            if (hasBtA2dp && !btToastShownThisSession
                    && CapCutSettings.isFeatureActive(CapCutPatchFeature.BLUETOOTH_A2DP_LATENCY_BADGE)) {
                btToastShownThisSession = true;
                CapCutLogger.recordHit("bluetooth_a2dp_latency_badge");
                Toast.makeText(activity,
                        CapCutI18n.t("Bluetooth A2DP active (~100-250ms sync delay)",
                                "Đang dùng tai nghe Bluetooth A2DP (độ trễ nhịp ~100-250ms)"),
                        Toast.LENGTH_SHORT).show();
            }

            syncPreviewLoudness();
        } catch (Throwable ignored) { }
    }

    public static synchronized void syncPreviewLoudness() {
        boolean active = CapCutSettings.isFeatureActive(CapCutPatchFeature.PREVIEW_LOUDNESS_MONITOR);
        int gainMb = CapCutSettings.getLoudnessMb();
        try {
            if (!active || gainMb <= 0) {
                releaseLoudness();
                return;
            }
            if (loudnessEnhancer == null) {
                loudnessEnhancer = new LoudnessEnhancer(0);
            }
            loudnessEnhancer.setTargetGain(gainMb);
            loudnessEnhancer.setEnabled(true);
            CapCutLogger.recordHit("preview_loudness_monitor");
        } catch (Throwable ignored) {
            releaseLoudness();
        }
    }

    public static synchronized void releaseLoudness() {
        if (loudnessEnhancer != null) {
            try {
                loudnessEnhancer.setEnabled(false);
                loudnessEnhancer.release();
            } catch (Throwable ignored) { }
            loudnessEnhancer = null;
        }
    }

    public static void onAppBackgrounded(Context ctx) {
        releaseLoudness();
        btToastShownThisSession = false;
        if (CapCutSettings.isFeatureActive(CapCutPatchFeature.BACKGROUND_PREVIEW_AUTOPAUSE)) {
            dispatchMediaPause(ctx);
            CapCutLogger.recordHit("background_preview_autopause");
        }
    }
}
