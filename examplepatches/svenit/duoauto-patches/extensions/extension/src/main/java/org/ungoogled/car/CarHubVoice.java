package org.ungoogled.car;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.SystemClock;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.LongPredicate;

import org.ungoogled.ui.NavMute;

/**
 * Reads the signs out, as the companion app does: the current limit once when it changes, each sign ahead once
 * per approach, "no cars" every 5 s on such a road, a tunnel once. Played as navigation guidance (music turned
 * down, silent while Maps' navigation voice is Muted or during a call), one at a time, from the recordings the
 * patch put into Maps' assets. Everything runs on [handler]'s thread.
 *
 * Over the limit it is quieter than the companion app: only after 3 s over, then every 10 s while still over,
 * and not again within 10 s of the last warning when the speed goes up and down around the limit.
 */
final class CarHubVoice {
    private static final String TAG = "UA-DUOAUTO";
    private static final String ASSETS = "ungoogled/carhub/voice/";
    private static final int MAX_QUEUE_SIZE = 5;
    private static final long MIN_PLAYBACK_GAP_MS = 1_500L;
    private static final long OVER_SPEED_CONFIRM_MS = 3_000L;
    private static final long OVER_SPEED_REPEAT_MS = 10_000L;
    private static final long OVER_SPEED_COOLDOWN_MS = 10_000L;
    private static final float VOICE_PLAYBACK_SPEED = 1.5f;
    private static final long ENCOUNTER_MISSING_TIMEOUT_MS = 30_000L;
    private static final long PLAYBACK_TIMEOUT_MS = 45_000L;

    private final Context context;
    private final Handler handler;
    private final AudioManager audio;
    private final SharedPreferences settings;
    private final SharedPreferences.OnSharedPreferenceChangeListener settingsListener;
    private final ArrayDeque<CarHubVoiceRules.Event> queue = new ArrayDeque<>();
    private final Set<String> queuedKeys = new HashSet<>();
    private final Map<String, double[]> encounters = new HashMap<>();
    private final CarHubVoiceRules.Current currentVoice = new CarHubVoiceRules.Current();
    private final CarHubVoiceRules.Incoming incoming;
    private final CarHubVoiceRules.Restriction restriction;
    private final CarHubVoiceRules.Tunnel tunnel;
    private final Runnable overSpeedCheck = this::checkOverSpeed;
    private final Runnable restrictionRepeat = this::repeatRestriction;
    private final Runnable playbackTimeout = () -> finish(this.activeKey);
    private final Runnable playbackReady = this::playNext;
    private String activeKey;
    private long focusGeneration;
    private MediaPlayer player;
    private AudioFocusRequest focusRequest;
    private boolean focusHeld, pausedForFocus, pausedForCall;
    private long nextPlaybackAt;
    private String lastDesiredCurrent;
    private boolean overSpeed;
    private long overSince = -1L;
    private long overSpokenAt = -1L;
    private boolean closed;

    CarHubVoice(Context context, Handler handler, LongPredicate contextValid) {
        this.context = context.getApplicationContext();
        this.handler = handler;
        this.audio = this.context.getSystemService(AudioManager.class);
        this.settings = CarHubVoiceSettings.preferences(this.context);
        this.incoming = new CarHubVoiceRules.Incoming(contextValid);
        this.restriction = new CarHubVoiceRules.Restriction(contextValid);
        this.tunnel = new CarHubVoiceRules.Tunnel(contextValid);
        this.settingsListener = (p, key) -> handler.post(() -> {
            if (closed) return;
            if (CarHubVoiceSettings.MUTED.equals(key) && settings.getBoolean(key, false)) stopPlaying();
            if (!masterEnabled()) silence();
            else {
                discardInvalid(SystemClock.elapsedRealtime());
                repeatRestriction();
            }
        });
        settings.registerOnSharedPreferenceChangeListener(settingsListener);
    }

    /** After each answer: the current limit's voice (null: none) and the signs ahead. */
    void update(String currentVoiceKey, List<CarHubUpcoming> alerts, boolean routeChanged, long requestedAt) {
        if (!enabled()) return;
        incoming.update(alerts, requestedAt);
        long now = SystemClock.elapsedRealtime();
        discardInvalid(now);
        syncCall();
        if (routeChanged) {
            for (CarHubVoiceRules.Event event : queue) encounters.remove(event.key);
            queue.clear();
            queuedKeys.clear();
        }
        Set<String> active = new HashSet<>();
        for (CarHubUpcoming alert : alerts) {
            if (alert.voiceKey != null && !alert.id.isEmpty()) active.add(CarHubVoiceRules.Incoming.key(alert));
        }
        queue.removeIf(event -> {
            if (!event.key.startsWith("incoming:") || active.contains(event.key)) return false;
            encounters.remove(event.key);
            return true;
        });
        queuedKeys.removeIf(key -> key.startsWith("incoming:") && !active.contains(key));
        encounters.entrySet().removeIf(entry -> !active.contains(entry.getKey())
                && (routeChanged || entry.getValue()[1] <= 5.0
                || now - entry.getValue()[0] >= ENCOUNTER_MISSING_TIMEOUT_MS));
        String desired = currentVoice.accept(currentVoiceKey);
        if (lastDesiredCurrent != null && !lastDesiredCurrent.equals(desired)) discardQueuedNextSpeed();
        lastDesiredCurrent = desired;
        if (activeKey != null && activeKey.startsWith("current:") && !activeKey.equals("current:" + desired)) {
            String obsolete = activeKey;
            currentVoice.cancelStarted(obsolete.substring("current:".length()));
            finish(obsolete);
            handler.removeCallbacks(playbackReady);
            nextPlaybackAt = 0L;
        }
        queue.removeIf(event -> event.key.startsWith("current:") && !event.voiceKey.equals(desired));
        queuedKeys.removeIf(key -> key.startsWith("current:") && !key.equals("current:" + desired));
        if (currentVoiceKey != null && currentVoice.needsPlayback()) {
            enqueue(new CarHubVoiceRules.Event("current:" + desired, desired, 0));
        }
        for (CarHubUpcoming alert : alerts) {
            if (alert.voiceKey == null || alert.id.isEmpty()) continue;
            if (isTunnel(alert.voiceKey) && tunnel.hasSpoken(alert.voiceKey)) continue;
            String key = CarHubVoiceRules.Incoming.key(alert);
            if (!incoming.canPlay(key, now)) continue;
            double[] encounter = encounters.get(key);
            if (encounter != null) {
                encounter[0] = now;
                encounter[1] = alert.distanceM;
                continue;
            }
            if (enqueue(new CarHubVoiceRules.Event(key, alert.voiceKey, alert.voiceKey.startsWith("next_speed_") ? 2 : 3))) {
                encounters.put(key, new double[]{now, alert.distanceM});
            }
        }
        playNext();
    }

    /** Between answers: the signs ahead, closer. */
    void updateIncoming(List<CarHubUpcoming> alerts, long requestedAt) {
        if (!enabled()) return;
        incoming.update(alerts, requestedAt);
        for (CarHubUpcoming alert : alerts) {
            double[] encounter = encounters.get(CarHubVoiceRules.Incoming.key(alert));
            if (encounter != null) encounter[1] = alert.distanceM;
        }
        discardInvalid(SystemClock.elapsedRealtime());
    }

    void updateCurrentSigns(List<CarHubVoiceRules.Sign> signs, long requestedAt) {
        if (!enabled()) return;
        long now = SystemClock.elapsedRealtime();
        tunnel.update(signs, requestedAt, now);
        queue.removeIf(event -> {
            if (!CarHubVoiceRules.Tunnel.EVENT_KEY.equals(event.key) || event.voiceKey.equals(tunnel.voiceKey())) return false;
            queuedKeys.remove(event.key);
            return true;
        });
        restriction.update(signs, requestedAt);
        discardInvalid(now);
        String tunnelVoice = tunnel.pendingVoice(now);
        if (tunnelVoice != null) enqueue(new CarHubVoiceRules.Event(CarHubVoiceRules.Tunnel.EVENT_KEY, tunnelVoice, 1));
        repeatRestriction();
        playNext();
    }

    /** Each new speed: the over-the-limit warning, with the margin from the settings. */
    void updateSpeed(float speedKph, int limit) {
        if (!enabled()) return;
        syncCall();
        boolean over = limit > 0 && Float.isFinite(speedKph) && speedKph >= 0f
                && speedKph + CarHubVoiceSettings.offset(context) > limit
                && CarHubVoiceSettings.speaks(settings, "over_speed_limit");
        long now = SystemClock.elapsedRealtime();
        if (over && !overSpeed) {
            overSpeed = true;
            overSince = now;
            handler.removeCallbacks(overSpeedCheck);
            handler.postDelayed(overSpeedCheck, OVER_SPEED_CONFIRM_MS);
        } else if (!over && overSpeed) {
            overSpeed = false;
            overSince = -1L;
            handler.removeCallbacks(overSpeedCheck);
            queue.removeIf(event -> "over_speed_limit".equals(event.voiceKey));
            queuedKeys.remove("over_speed");
        }
    }

    private void checkOverSpeed() {
        if (closed || !overSpeed || !enabled()) return;
        long now = SystemClock.elapsedRealtime();
        long sinceLast = overSpokenAt < 0 ? Long.MAX_VALUE : now - overSpokenAt;
        long wait;
        if (now - overSince < OVER_SPEED_CONFIRM_MS) {
            wait = OVER_SPEED_CONFIRM_MS - (now - overSince);
        } else if (sinceLast < OVER_SPEED_COOLDOWN_MS) {
            wait = OVER_SPEED_COOLDOWN_MS - sinceLast;
        } else if (sinceLast < OVER_SPEED_REPEAT_MS && overSpokenAt >= overSince) {
            wait = OVER_SPEED_REPEAT_MS - sinceLast;
        } else {
            if (!callActive() && enqueue(new CarHubVoiceRules.Event("over_speed", "over_speed_limit", 4))) {
                overSpokenAt = now;
                playNext();
            }
            wait = OVER_SPEED_REPEAT_MS;
        }
        handler.postDelayed(overSpeedCheck, Math.max(250L, wait));
    }

    private void repeatRestriction() {
        handler.removeCallbacks(restrictionRepeat);
        if (closed) return;
        long now = SystemClock.elapsedRealtime();
        if (!restriction.canPlay(now) || !CarHubVoiceSettings.speaks(settings, "no_car")) {
            queue.removeIf(event -> CarHubVoiceRules.Restriction.EVENT_KEY.equals(event.key));
            queuedKeys.remove(CarHubVoiceRules.Restriction.EVENT_KEY);
            return;
        }
        if (!enabled()) return;
        syncCall();
        if (!callActive() && restriction.isDue(now)) {
            enqueue(new CarHubVoiceRules.Event(CarHubVoiceRules.Restriction.EVENT_KEY, "no_car", 1));
            playNext();
        }
        handler.postDelayed(restrictionRepeat, 1_000L);
    }

    private boolean canPlayHere(String key, long now) {
        return (!CarHubVoiceRules.Restriction.EVENT_KEY.equals(key)
                || (restriction.canPlay(now) && CarHubVoiceSettings.speaks(settings, "no_car")))
                && tunnel.canPlay(key, now)
                && (!CarHubVoiceRules.Tunnel.EVENT_KEY.equals(key) || CarHubVoiceSettings.speaks(settings, tunnel.voiceKey()));
    }

    private void discardInvalid(long now) {
        queue.removeIf(event -> {
            if (incoming.canPlay(event.key, now) && canPlayHere(event.key, now)) return false;
            queuedKeys.remove(event.key);
            encounters.remove(event.key);
            return true;
        });
    }

    private boolean masterEnabled() {
        return settings.getBoolean(CarHubVoiceSettings.ENABLED, true);
    }

    private boolean enabled() {
        if (closed) return false;
        if (masterEnabled()) return true;
        silence();
        return false;
    }

    private void silence() {
        for (CarHubVoiceRules.Event event : queue) encounters.remove(event.key);
        queue.clear();
        queuedKeys.clear();
        currentVoice.accept(null);
        lastDesiredCurrent = null;
        incoming.update(java.util.Collections.emptyList(), 0L);
        activeKey = null;
        overSpeed = false;
        overSince = -1L;
        handler.removeCallbacks(overSpeedCheck);
        handler.removeCallbacks(restrictionRepeat);
        restriction.update(java.util.Collections.emptyList(), 0L);
        tunnel.clear();
        handler.removeCallbacks(playbackReady);
        handler.removeCallbacks(playbackTimeout);
        nextPlaybackAt = 0L;
        if (player != null) {
            player.release();
            player = null;
        }
        abandonFocus();
        pausedForFocus = false;
        pausedForCall = false;
    }

    /** Muted with the button: what is playing stops, nothing else is forgotten. */
    private void stopPlaying() {
        if (activeKey != null) finish(activeKey);
    }

    private boolean enqueue(CarHubVoiceRules.Event event) {
        if (!CarHubVoiceSettings.speaks(settings, event.voiceKey) || queuedKeys.contains(event.key)
                || event.key.equals(activeKey)) return false;
        if (queue.size() >= MAX_QUEUE_SIZE) return false;
        queue.add(event);
        queuedKeys.add(event.key);
        return true;
    }

    private void playNext() {
        if (!enabled()) return;
        discardInvalid(SystemClock.elapsedRealtime());
        syncCall();
        if (player != null || queue.isEmpty() || callActive()) return;
        List<CarHubVoiceRules.Event> ordered = new ArrayList<>(queue);
        ordered.sort(incoming::compare);
        queue.clear();
        queue.addAll(ordered);
        long delay = nextPlaybackAt - SystemClock.elapsedRealtime();
        if (delay > 0L && !incoming.isUrgent(queue.peekFirst().key)) {
            handler.removeCallbacks(playbackReady);
            handler.postDelayed(playbackReady, delay);
            return;
        }
        CarHubVoiceRules.Event event = queue.removeFirst();
        queuedKeys.remove(event.key);
        if (!CarHubVoiceSettings.speaks(settings, event.voiceKey) || NavMute.muted()
                || settings.getBoolean(CarHubVoiceSettings.MUTED, false)) {
            encounters.remove(event.key);
            playNext();
            return;
        }
        File file = recording(event.voiceKey);
        if (file == null) {
            encounters.remove(event.key);
            playNext();
            return;
        }
        try {
            activeKey = event.key;
            AudioAttributes attributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build();
            if (!requestFocus(attributes)) {
                activeKey = null;
                encounters.remove(event.key);
                nextPlaybackAt = SystemClock.elapsedRealtime() + MIN_PLAYBACK_GAP_MS;
                handler.removeCallbacks(playbackReady);
                handler.postDelayed(playbackReady, MIN_PLAYBACK_GAP_MS);
                return;
            }
            player = new MediaPlayer();
            player.setAudioAttributes(attributes);
            player.setDataSource(file.getAbsolutePath());
            player.prepare();
            player.setVolume(1f, 1f);
            try {
                player.setPlaybackParams(player.getPlaybackParams().setSpeed(VOICE_PLAYBACK_SPEED).setPitch(1f));
            } catch (RuntimeException ignored) {
            }
            player.setOnCompletionListener(done -> finish(event.key));
            player.setOnErrorListener((failed, what, extra) -> {
                finish(event.key);
                return true;
            });
            long now = SystemClock.elapsedRealtime();
            if (!incoming.canPlay(event.key, now)) {
                encounters.remove(event.key);
                finish(event.key);
                return;
            }
            if (!canPlayHere(event.key, now)) {
                finish(event.key);
                return;
            }
            player.start();
            if (CarHubVoiceRules.Restriction.EVENT_KEY.equals(event.key)) restriction.started(now);
            if (CarHubVoiceRules.Tunnel.EVENT_KEY.equals(event.key)
                    || (event.key.startsWith("incoming:") && isTunnel(event.voiceKey))) {
                tunnel.started(event.voiceKey);
                discardQueuedTunnel();
            }
            if (event.key.startsWith("current:")) currentVoice.started(event.voiceKey);
            handler.removeCallbacks(playbackTimeout);
            handler.postDelayed(playbackTimeout, PLAYBACK_TIMEOUT_MS);
        } catch (Exception e) {
            Log.w(TAG, "voice " + event.voiceKey, e);
            encounters.remove(event.key);
            finish(event.key);
        }
    }

    /** The recording, copied once out of Maps' assets: a compressed asset cannot be played in place. */
    private File recording(String voiceKey) {
        if (!voiceKey.matches("[a-z0-9_]+")) return null;
        File file = new File(new File(context.getCacheDir(), "carhub-voice"), voiceKey + ".mp3");
        if (file.length() > 0) return file;
        File parent = file.getParentFile();
        if (parent != null) parent.mkdirs();
        File partial = new File(parent, voiceKey + ".part");
        try (InputStream in = context.getAssets().open(ASSETS + voiceKey + ".mp3");
             OutputStream out = new FileOutputStream(partial)) {
            byte[] buffer = new byte[16_384];
            for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
        } catch (Exception e) {
            Log.w(TAG, "no recording for " + voiceKey);
            partial.delete();
            return null;
        }
        return partial.renameTo(file) ? file : null;
    }

    private static boolean isTunnel(String voiceKey) {
        return "tunnel".equals(voiceKey) || "tunnel_with_light".equals(voiceKey);
    }

    private void discardQueuedNextSpeed() {
        queue.removeIf(event -> {
            if (!event.voiceKey.startsWith("next_speed_")) return false;
            queuedKeys.remove(event.key);
            encounters.remove(event.key);
            return true;
        });
    }

    private void discardQueuedTunnel() {
        queue.removeIf(event -> {
            if (!CarHubVoiceRules.Tunnel.EVENT_KEY.equals(event.key)
                    && !(event.key.startsWith("incoming:") && isTunnel(event.voiceKey))) return false;
            queuedKeys.remove(event.key);
            return true;
        });
    }

    private void finish(String key) {
        if (activeKey == null || !activeKey.equals(key)) return;
        activeKey = null;
        handler.removeCallbacks(playbackTimeout);
        if (player != null) {
            player.release();
            player = null;
        }
        abandonFocus();
        pausedForFocus = false;
        pausedForCall = false;
        nextPlaybackAt = SystemClock.elapsedRealtime() + MIN_PLAYBACK_GAP_MS;
        handler.removeCallbacks(playbackReady);
        handler.postDelayed(playbackReady, MIN_PLAYBACK_GAP_MS);
    }

    private boolean callActive() {
        if (audio == null) return false;
        int mode = audio.getMode();
        return mode == AudioManager.MODE_IN_CALL || mode == AudioManager.MODE_IN_COMMUNICATION;
    }

    private void syncCall() {
        if (player == null) return;
        if (callActive()) {
            if (player.isPlaying()) {
                player.pause();
                pausedForCall = true;
            }
            return;
        }
        if (pausedForCall && !pausedForFocus) {
            long now = SystemClock.elapsedRealtime();
            if (!incoming.canPlay(activeKey, now) || !canPlayHere(activeKey, now)) {
                finish(activeKey);
                return;
            }
            pausedForCall = false;
            player.start();
        }
    }

    private boolean requestFocus(AudioAttributes attributes) {
        if (audio == null || callActive()) return false;
        long generation = ++focusGeneration;
        focusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(attributes)
                .setOnAudioFocusChangeListener(change -> {
                    if (generation != focusGeneration || player == null || !enabled()) return;
                    if (change == AudioManager.AUDIOFOCUS_LOSS) {
                        finish(activeKey);
                    } else if (change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
                        if (player.isPlaying()) {
                            player.pause();
                            pausedForFocus = true;
                        }
                    } else if (change == AudioManager.AUDIOFOCUS_GAIN && pausedForFocus) {
                        long now = SystemClock.elapsedRealtime();
                        if (!incoming.canPlay(activeKey, now) || !canPlayHere(activeKey, now)) {
                            finish(activeKey);
                            return;
                        }
                        pausedForFocus = false;
                        if (callActive()) pausedForCall = true;
                        else player.start();
                    }
                }, handler)
                .build();
        focusHeld = audio.requestAudioFocus(focusRequest) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
        if (!focusHeld) abandonFocus();
        return focusHeld;
    }

    private void abandonFocus() {
        focusGeneration++;
        if (focusHeld && audio != null && focusRequest != null) audio.abandonAudioFocusRequest(focusRequest);
        focusHeld = false;
        focusRequest = null;
    }

    void close() {
        settings.unregisterOnSharedPreferenceChangeListener(settingsListener);
        silence();
        closed = true;
        encounters.clear();
        currentVoice.reset();
        overSpokenAt = -1L;
    }
}
