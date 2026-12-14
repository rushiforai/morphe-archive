/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyAudioGuard.java
// Java 8 / Android API 26+ / Clean-room Audio Engine: Sleep Timer Pro (fade + shake), Per-Device BT/Wired Profiles,
// Ear Health Safe Ceiling, Noisy Auto-Pause, Audio Clarity EQ & Offline Listening Stats / Bedtime Curfew.

package app.zaxor.extension.spotify;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.audiofx.Equalizer;
import android.media.audiofx.LoudnessEnhancer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.widget.Toast;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

@SuppressWarnings("unused")
public final class SpotifyAudioGuard {

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile boolean initialized = false;
    private static volatile String activeDeviceKey = "speaker";
    private static volatile boolean activeOutputIsHeadphone = false;
    private static volatile long lastDisconnectElapsedMs = 0L;

    // Sleep timer state
    private static volatile long sleepEndElapsedMs = 0L;
    private static volatile int sleepFadeGen = 0;
    private static volatile int sleepSavedVolume = -1;
    private static volatile Runnable sleepCheckRunnable = null;
    private static volatile SensorManager shakeSensorManager = null;
    private static volatile SensorEventListener shakeListener = null;
    private static volatile long lastShakeElapsedMs = 0L;

    // EQ / Loudness AudioEffect (session 0 = output mix, non-root)
    private static volatile Equalizer equalizer = null;
    private static volatile LoudnessEnhancer loudnessEnhancer = null;

    // Offline listening stats & ear health tracker (15s heartbeat)
    private static volatile long continuousPlaySec = 0L;
    private static volatile long lastEarAlertElapsedMs = 0L;
    private static volatile long lastCurfewAlertElapsedMs = 0L;
    private static volatile boolean heartbeatRunning = false;
    private static volatile boolean adMutedActive = false;

    private SpotifyAudioGuard() {
    }

    public static void init(final Context appCtx) {
        if (appCtx == null || initialized) return;
        initialized = true;
        registerAudioDeviceMonitor(appCtx);
        registerNoisyReceiver(appCtx);
        registerAdMuteReceiver(appCtx);
        applyEqFromSettings();
        startHeartbeat(appCtx);
    }

    // ---- Media key helper (100% standard Android AudioManager API, non-root) ----

    public static void sendMediaKey(Context ctx, int keyCode) {
        if (ctx == null) return;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            long now = SystemClock.uptimeMillis();
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0));
            am.dispatchMediaKeyEvent(new KeyEvent(now, now + 10L, KeyEvent.ACTION_UP, keyCode, 0));
        } catch (Throwable t) {
            SpotifyLogger.warn("sendMediaKey failed: " + t.getMessage());
        }
    }

    // ---- Per-Device Bluetooth / Wired / Speaker Volume Profiles ----

    private static void registerAudioDeviceMonitor(final Context appCtx) {
        try {
            final AudioManager am = (AudioManager) appCtx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            updateActiveDeviceState(am, false);
            am.registerAudioDeviceCallback(new AudioDeviceCallback() {
                @Override
                public void onAudioDevicesAdded(AudioDeviceInfo[] addedDevices) {
                    String prev = activeDeviceKey;
                    saveVolumeForDevice(prev, am);
                    updateActiveDeviceState(am, true);
                    if (!prev.equals(activeDeviceKey)) {
                        restoreVolumeForDevice(activeDeviceKey, am);
                        enforceEarHealthCeiling(appCtx, am);
                        // Car / BT reconnect auto-play shield: pause spurious auto-start shortly after reconnect
                        if (SpotifySettings.isFeatureActive(SpotifyPatchFeature.NOISY_AUTO_PAUSE_SHIELD)
                                && SystemClock.elapsedRealtime() - lastDisconnectElapsedMs < 60_000L) {
                            MAIN.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    if (am.isMusicActive()) {
                                        sendMediaKey(appCtx, KeyEvent.KEYCODE_MEDIA_PAUSE);
                                    }
                                }
                            }, 900L);
                        }
                    }
                }

                @Override
                public void onAudioDevicesRemoved(AudioDeviceInfo[] removedDevices) {
                    saveVolumeForDevice(activeDeviceKey, am);
                    lastDisconnectElapsedMs = SystemClock.elapsedRealtime();
                    updateActiveDeviceState(am, false);
                    restoreVolumeForDevice(activeDeviceKey, am);
                }
            }, MAIN);
        } catch (Throwable t) {
            SpotifyLogger.warn("AudioDeviceCallback init skipped: " + t.getMessage());
        }
    }

    private static void updateActiveDeviceState(AudioManager am, boolean logChange) {
        try {
            AudioDeviceInfo[] outs = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
            String bestKey = "speaker";
            boolean hp = false;
            for (AudioDeviceInfo d : outs) {
                int type = d.getType();
                if (type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                        || type == AudioDeviceInfo.TYPE_BLE_HEADSET
                        || type == AudioDeviceInfo.TYPE_BLE_SPEAKER) {
                    CharSequence pn = d.getProductName();
                    bestKey = "bt:" + (pn != null ? pn.toString().trim() : "a2dp");
                    hp = (type != AudioDeviceInfo.TYPE_BLE_SPEAKER);
                    break;
                } else if (type == AudioDeviceInfo.TYPE_WIRED_HEADSET
                        || type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES
                        || type == AudioDeviceInfo.TYPE_USB_HEADSET) {
                    CharSequence pn = d.getProductName();
                    bestKey = "wired:" + (pn != null ? pn.toString().trim() : "jack");
                    hp = true;
                }
            }
            activeDeviceKey = bestKey;
            activeOutputIsHeadphone = hp;
            if (logChange) SpotifyLogger.info("Audio route -> " + bestKey + " (hp=" + hp + ")");
        } catch (Throwable ignored) {
        }
    }

    public static String getActiveDeviceKey() {
        return activeDeviceKey;
    }

    private static void saveVolumeForDevice(String key, AudioManager am) {
        if (!SpotifySettings.isFeatureActive(SpotifyPatchFeature.PER_DEVICE_AUDIO_PROFILES)) return;
        if (key == null || key.isEmpty() || am == null) return;
        try {
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            if (max <= 0) return;
            int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            int pct = Math.round((cur * 100f) / max);
            JSONObject obj = loadDeviceProfilesJson();
            obj.put(key, pct);
            SpotifySettings.putString(SpotifySettings.KEY_DEVICE_VOLUMES_JSON, obj.toString());
        } catch (Throwable ignored) {
        }
    }

    private static void restoreVolumeForDevice(String key, AudioManager am) {
        if (!SpotifySettings.isFeatureActive(SpotifyPatchFeature.PER_DEVICE_AUDIO_PROFILES)) return;
        if (key == null || key.isEmpty() || am == null) return;
        try {
            JSONObject obj = loadDeviceProfilesJson();
            if (!obj.has(key)) return;
            int pct = Math.max(0, Math.min(100, obj.optInt(key, 50)));
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int target = Math.round((pct * max) / 100f);
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0);
        } catch (Throwable ignored) {
        }
    }

    public static JSONObject loadDeviceProfilesJson() {
        String raw = SpotifySettings.getString(SpotifySettings.KEY_DEVICE_VOLUMES_JSON, "{}");
        try {
            return new JSONObject(raw != null && !raw.isEmpty() ? raw : "{}");
        } catch (Throwable ignored) {
            return new JSONObject();
        }
    }

    // ---- Ear Health Safe Volume Ceiling ----

    public static int computeSafeVolumeIndex(int currentVol, int maxVol, int ceilingPct) {
        if (maxVol <= 0 || currentVol <= 0) return Math.max(0, currentVol);
        int clampedPct = Math.max(30, Math.min(100, ceilingPct));
        int cap = Math.max(1, (int) Math.floor((maxVol * clampedPct) / 100.0));
        return Math.min(currentVol, cap);
    }

    public static void enforceEarHealthCeiling(Context ctx, AudioManager am) {
        if (!SpotifySettings.isFeatureActive(SpotifyPatchFeature.EAR_HEALTH_GUARD)) return;
        if (!activeOutputIsHeadphone || am == null) return;
        try {
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            int safe = computeSafeVolumeIndex(cur, max, SpotifySettings.getEarHealthMaxPct());
            if (cur > safe) {
                am.setStreamVolume(AudioManager.STREAM_MUSIC, safe, 0);
                SpotifyLogger.info("EarHealth clamped vol " + cur + " -> " + safe + "/" + max);
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Noisy Audio Auto-Pause Receiver ----

    private static void registerNoisyReceiver(final Context appCtx) {
        try {
            BroadcastReceiver rx = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (AudioManager.ACTION_AUDIO_BECOMING_NOISY.equals(intent != null ? intent.getAction() : null)) {
                        if (SpotifySettings.isFeatureActive(SpotifyPatchFeature.NOISY_AUTO_PAUSE_SHIELD)) {
                            sendMediaKey(appCtx, KeyEvent.KEYCODE_MEDIA_PAUSE);
                            SpotifyLogger.info("Noisy output detected -> paused playback");
                        }
                    }
                }
            };
            IntentFilter filter = new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
            if (android.os.Build.VERSION.SDK_INT >= 33) {
                Api33ReceiverHelper.registerNotExported(appCtx, rx, filter);
            } else {
                appCtx.registerReceiver(rx, filter);
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Smart Audio-Ad Auto-Mute (Clean-room metadata watcher) ----

    public static boolean isAdTrackMetadata(String trackId, String trackName, String artistName) {
        if (trackId != null) {
            String lowId = trackId.trim().toLowerCase(Locale.US);
            if (lowId.startsWith("spotify:ad:") || lowId.contains(":ad:")) return true;
        }
        if (trackName != null) {
            String lowTrack = trackName.trim().toLowerCase(Locale.US);
            if ("advertisement".equals(lowTrack) || "spotify".equals(lowTrack) && (artistName == null || artistName.trim().isEmpty())) {
                return true;
            }
        }
        return false;
    }

    private static void registerAdMuteReceiver(final Context appCtx) {
        try {
            BroadcastReceiver rx = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (intent == null) return;
                    if (!SpotifySettings.isFeatureActive(SpotifyPatchFeature.SMART_AUDIO_AD_AUTO_MUTE)) {
                        if (adMutedActive) setStreamMuted(appCtx, false);
                        return;
                    }
                    String id = intent.getStringExtra("id");
                    String track = intent.getStringExtra("track");
                    String artist = intent.getStringExtra("artist");
                    String album = intent.getStringExtra("album");
                    SpotifyExclusiveWeapons.onTrackMetadataBroadcast(id, track, artist, album);
                    SpotifyAudiophileApexSuite.onMetadataForApexEngines(appCtx, id, track, artist, album);
                    boolean isAd = isAdTrackMetadata(id, track, artist);
                    if (isAd && !adMutedActive) {
                        setStreamMuted(appCtx, true);
                        SpotifyLogger.info("Audio ad detected -> auto-muted STREAM_MUSIC");
                    } else if (!isAd && adMutedActive) {
                        setStreamMuted(appCtx, false);
                        SpotifyLogger.info("Music track resumed -> unmuted STREAM_MUSIC");
                    }
                }
            };
            IntentFilter filter = new IntentFilter("com.spotify.music.metadatachanged");
            if (android.os.Build.VERSION.SDK_INT >= 33) {
                Api33ReceiverHelper.registerNotExported(appCtx, rx, filter);
            } else {
                appCtx.registerReceiver(rx, filter);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void setStreamMuted(Context ctx, boolean mute) {
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            am.adjustStreamVolume(AudioManager.STREAM_MUSIC,
                    mute ? AudioManager.ADJUST_MUTE : AudioManager.ADJUST_UNMUTE, 0);
            adMutedActive = mute;
        } catch (Throwable ignored) {
        }
    }

    @android.annotation.TargetApi(33)
    private static final class Api33ReceiverHelper {
        static void registerNotExported(Context ctx, BroadcastReceiver rx, IntentFilter filter) {
            ctx.registerReceiver(rx, filter, Context.RECEIVER_NOT_EXPORTED);
        }
    }

    // ---- Smart Sleep Timer Pro (Fade-Out + Shake-to-Extend) ----

    public static boolean isSleepTimerActive() {
        return sleepEndElapsedMs > SystemClock.elapsedRealtime();
    }

    public static long getSleepRemainingSeconds() {
        long rem = sleepEndElapsedMs - SystemClock.elapsedRealtime();
        return rem > 0L ? (rem / 1000L) : 0L;
    }

    public static void startSleepTimer(final Context ctx, int minutes) {
        if (ctx == null) return;
        cancelSleepTimer(ctx, false);
        int mins = Math.max(1, Math.min(180, minutes));
        sleepEndElapsedMs = SystemClock.elapsedRealtime() + mins * 60_000L;
        final int gen = ++sleepFadeGen;
        SpotifySettings.setFeatureToggledOn(SpotifyPatchFeature.SMART_SLEEP_TIMER_PRO, true);
        registerShakeListener(ctx);
        scheduleSleepTick(ctx.getApplicationContext(), gen);
        SpotifyLogger.info("Sleep Timer Pro started for " + mins + "m");
    }

    public static void extendSleepTimer(Context ctx, int extraMinutes) {
        if (!isSleepTimerActive()) return;
        sleepEndElapsedMs += Math.max(1, extraMinutes) * 60_000L;
        if (sleepSavedVolume >= 0 && ctx != null) {
            try {
                AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
                if (am != null) am.setStreamVolume(AudioManager.STREAM_MUSIC, sleepSavedVolume, 0);
            } catch (Throwable ignored) {
            }
            sleepSavedVolume = -1;
        }
        if (ctx != null) {
            final boolean vi = SpotifySettings.isVietnameseUi();
            MAIN.post(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(ctx,
                            vi ? ("Spotify Aurora: Đã gia hạn hẹn giờ ngủ +" + extraMinutes + " phút")
                                    : ("Spotify Aurora: Sleep timer extended +" + extraMinutes + " min"),
                            Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    public static void cancelSleepTimer(Context ctx, boolean restoreVol) {
        sleepFadeGen++;
        sleepEndElapsedMs = 0L;
        if (sleepCheckRunnable != null) {
            MAIN.removeCallbacks(sleepCheckRunnable);
            sleepCheckRunnable = null;
        }
        unregisterShakeListener();
        if (restoreVol && sleepSavedVolume >= 0 && ctx != null) {
            try {
                AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
                if (am != null) am.setStreamVolume(AudioManager.STREAM_MUSIC, sleepSavedVolume, 0);
            } catch (Throwable ignored) {
            }
        }
        sleepSavedVolume = -1;
    }

    private static void scheduleSleepTick(final Context appCtx, final int gen) {
        sleepCheckRunnable = new Runnable() {
            @Override
            public void run() {
                if (gen != sleepFadeGen || sleepEndElapsedMs <= 0L) return;
                long remMs = sleepEndElapsedMs - SystemClock.elapsedRealtime();
                long fadeMs = SpotifySettings.getSleepFadeSeconds() * 1000L;
                AudioManager am = (AudioManager) appCtx.getSystemService(Context.AUDIO_SERVICE);
                if (remMs <= 0L) {
                    sendMediaKey(appCtx, KeyEvent.KEYCODE_MEDIA_PAUSE);
                    final int restore = sleepSavedVolume;
                    cancelSleepTimer(appCtx, false);
                    if (restore >= 0 && am != null) {
                        MAIN.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    am.setStreamVolume(AudioManager.STREAM_MUSIC, restore, 0);
                                } catch (Throwable ignored) {
                                }
                            }
                        }, 1500L);
                    }
                    SpotifyLogger.info("Sleep Timer Pro completed -> paused playback");
                    return;
                }
                if (fadeMs > 0L && remMs <= fadeMs && am != null) {
                    try {
                        if (sleepSavedVolume < 0) {
                            sleepSavedVolume = am.getStreamVolume(AudioManager.STREAM_MUSIC);
                        }
                        if (sleepSavedVolume > 0) {
                            float frac = Math.max(0f, Math.min(1f, (float) remMs / (float) fadeMs));
                            int target = Math.max(0, Math.round(sleepSavedVolume * frac));
                            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0);
                        }
                    } catch (Throwable ignored) {
                    }
                    MAIN.postDelayed(this, 800L);
                } else {
                    MAIN.postDelayed(this, Math.min(2000L, Math.max(400L, remMs - fadeMs)));
                }
            }
        };
        MAIN.postDelayed(sleepCheckRunnable, 1000L);
    }

    private static void registerShakeListener(final Context ctx) {
        if (!SpotifySettings.isSleepShakeExtendEnabled()) return;
        try {
            SensorManager sm = (SensorManager) ctx.getSystemService(Context.SENSOR_SERVICE);
            if (sm == null) return;
            Sensor accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accel == null) return;
            shakeSensorManager = sm;
            shakeListener = new SensorEventListener() {
                @Override
                public void onSensorChanged(SensorEvent event) {
                    if (!isSleepTimerActive()) {
                        unregisterShakeListener();
                        return;
                    }
                    float gX = event.values[0] / SensorManager.GRAVITY_EARTH;
                    float gY = event.values[1] / SensorManager.GRAVITY_EARTH;
                    float gZ = event.values[2] / SensorManager.GRAVITY_EARTH;
                    double gForce = Math.sqrt(gX * gX + gY * gY + gZ * gZ);
                    long now = SystemClock.elapsedRealtime();
                    if (gForce > 2.45 && (now - lastShakeElapsedMs) > 3500L) {
                        lastShakeElapsedMs = now;
                        extendSleepTimer(ctx.getApplicationContext(), 5);
                    }
                }

                @Override
                public void onAccuracyChanged(Sensor sensor, int accuracy) {
                }
            };
            sm.registerListener(shakeListener, accel, SensorManager.SENSOR_DELAY_UI);
        } catch (Throwable ignored) {
        }
    }

    private static void unregisterShakeListener() {
        try {
            if (shakeSensorManager != null && shakeListener != null) {
                shakeSensorManager.unregisterListener(shakeListener);
            }
        } catch (Throwable ignored) {
        }
        shakeListener = null;
    }

    // ---- Audio Clarity EQ & Loudness Studio (Non-Root AudioEffect) ----

    public static void applyEqFromSettings() {
        boolean active = SpotifySettings.isFeatureActive(SpotifyPatchFeature.AUDIO_CLARITY_EQ);
        if (!active) {
            releaseEffects();
            return;
        }
        try {
            if (equalizer == null) {
                equalizer = new Equalizer(0, 0);
            }
            equalizer.setEnabled(true);
            applyPresetLevels(equalizer, SpotifySettings.getEqPreset());
        } catch (Throwable t) {
            SpotifyLogger.warn("Equalizer unavailable on this device: " + t.getMessage());
        }
        try {
            int gainMb = SpotifySettings.getEqLoudnessMb();
            if (gainMb > 0) {
                if (loudnessEnhancer == null) {
                    loudnessEnhancer = new LoudnessEnhancer(0);
                }
                loudnessEnhancer.setTargetGain(gainMb);
                loudnessEnhancer.setEnabled(true);
            } else if (loudnessEnhancer != null) {
                loudnessEnhancer.setEnabled(false);
            }
        } catch (Throwable t) {
            SpotifyLogger.warn("LoudnessEnhancer unavailable: " + t.getMessage());
        }
    }

    /** Pure EQ preset band curves (millibels) for unit tests & AudioEffect application. */
    public static short[] presetCurveMb(String preset) {
        if ("BASS_BOOST".equalsIgnoreCase(preset)) return new short[]{450, 300, 0, 100, 200};
        if ("VOCAL_CLARITY".equalsIgnoreCase(preset)) return new short[]{-150, 150, 420, 350, 150};
        if ("LATE_NIGHT".equalsIgnoreCase(preset)) return new short[]{-250, 100, 250, 150, -100};
        if ("ACOUSTIC_HI_FI".equalsIgnoreCase(preset)) return new short[]{250, 150, 100, 280, 350};
        return new short[]{0, 0, 0, 0, 0};
    }

    private static void applyPresetLevels(Equalizer eq, String preset) {
        short bands = eq.getNumberOfBands();
        short[] range = eq.getBandLevelRange();
        short[] curve = presetCurveMb(preset);
        for (short b = 0; b < bands; b++) {
            short target = curve[Math.min(b, curve.length - 1)];
            short clamped = (short) Math.max(range[0], Math.min(range[1], target));
            eq.setBandLevel(b, clamped);
        }
    }

    private static void releaseEffects() {
        try {
            if (equalizer != null) {
                equalizer.setEnabled(false);
                equalizer.release();
                equalizer = null;
            }
        } catch (Throwable ignored) {
        }
        try {
            if (loudnessEnhancer != null) {
                loudnessEnhancer.setEnabled(false);
                loudnessEnhancer.release();
                loudnessEnhancer = null;
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Offline Listening Time Stats, Ear Health Reminder & Bedtime Curfew ----

    private static void startHeartbeat(final Context appCtx) {
        if (heartbeatRunning) return;
        heartbeatRunning = true;
        final Runnable beat = new Runnable() {
            @Override
            public void run() {
                try {
                    AudioManager am = (AudioManager) appCtx.getSystemService(Context.AUDIO_SERVICE);
                    boolean playing = am != null && am.isMusicActive();
                    if (playing) {
                        enforceEarHealthCeiling(appCtx, am);
                        if (SpotifySettings.isFeatureActive(SpotifyPatchFeature.LISTENING_STATS_CURFEW)) {
                            recordListeningDeltaSeconds(15L);
                            checkBedtimeCurfew(appCtx);
                        }
                        if (SpotifySettings.isFeatureActive(SpotifyPatchFeature.EAR_HEALTH_GUARD) && activeOutputIsHeadphone) {
                            continuousPlaySec += 15L;
                            int remMin = SpotifySettings.getEarHealthReminderMinutes();
                            long now = SystemClock.elapsedRealtime();
                            if (remMin > 0 && continuousPlaySec >= remMin * 60L && (now - lastEarAlertElapsedMs) > 30 * 60_000L) {
                                lastEarAlertElapsedMs = now;
                                boolean vi = SpotifySettings.isVietnameseUi();
                                Toast.makeText(appCtx,
                                        vi ? ("Spotify Aurora Bảo vệ tai: Bạn đã nghe tai nghe " + (continuousPlaySec / 60L) + " phút, hãy nghỉ tai vài phút!")
                                                : ("Spotify Aurora Ear Health: " + (continuousPlaySec / 60L) + " min continuous headphone listening. Take a short break!"),
                                        Toast.LENGTH_LONG).show();
                            }
                        }
                    } else {
                        continuousPlaySec = 0L;
                    }
                } catch (Throwable ignored) {
                }
                MAIN.postDelayed(this, 15_000L);
            }
        };
        MAIN.postDelayed(beat, 15_000L);
    }

    public static void recordListeningDeltaSeconds(long deltaSec) {
        if (deltaSec <= 0L) return;
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String savedDay = SpotifySettings.getString(SpotifySettings.KEY_STATS_TODAY_DAY, "");
        long todaySec = today.equals(savedDay) ? SpotifySettings.getLong(SpotifySettings.KEY_STATS_TODAY_SEC, 0L) : 0L;
        long totalSec = SpotifySettings.getLong(SpotifySettings.KEY_STATS_TOTAL_SEC, 0L);
        SpotifySettings.putString(SpotifySettings.KEY_STATS_TODAY_DAY, today);
        SpotifySettings.putLong(SpotifySettings.KEY_STATS_TODAY_SEC, todaySec + deltaSec);
        SpotifySettings.putLong(SpotifySettings.KEY_STATS_TOTAL_SEC, totalSec + deltaSec);
    }

    public static long getTodayListeningSeconds() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        if (!today.equals(SpotifySettings.getString(SpotifySettings.KEY_STATS_TODAY_DAY, ""))) return 0L;
        return SpotifySettings.getLong(SpotifySettings.KEY_STATS_TODAY_SEC, 0L);
    }

    public static long getTotalListeningSeconds() {
        return SpotifySettings.getLong(SpotifySettings.KEY_STATS_TOTAL_SEC, 0L);
    }

    private static void checkBedtimeCurfew(Context appCtx) {
        int curfewHour = SpotifySettings.getCurfewHour();
        if (curfewHour < 0) return;
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        boolean pastCurfew = (hour >= curfewHour || hour < 4);
        long now = SystemClock.elapsedRealtime();
        if (pastCurfew && (now - lastCurfewAlertElapsedMs) > 45 * 60_000L) {
            lastCurfewAlertElapsedMs = now;
            boolean vi = SpotifySettings.isVietnameseUi();
            Toast.makeText(appCtx,
                    vi ? ("Spotify Aurora Nhắc ngủ: Đã qua " + curfewHour + ":00 — bật Hẹn giờ ngủ Pro để nghỉ sớm nhé!")
                            : ("Spotify Aurora Curfew: Past " + curfewHour + ":00 — consider enabling Sleep Timer Pro!"),
                    Toast.LENGTH_LONG).show();
        }
    }
}
