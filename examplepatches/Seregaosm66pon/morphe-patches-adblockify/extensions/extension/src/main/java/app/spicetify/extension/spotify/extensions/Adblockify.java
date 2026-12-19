package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.media.AudioManager;
import android.text.TextUtils;
import android.util.Log;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.InstalledPatches;
import app.spicetify.extension.spotify.settings.PatchSettings;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

/**
 * adblockify, after rxri's desktop {@code adblock/adblock.js}: combines mobile audio-ad muting on
 * {@link Esperanto.PlayerState#advertisement}, Cosmos ad-slot / playtime requests over
 * {@link PlayerBridge}, optional single-shot ad skipping, and diagnostics for the companion
 * bytecode ad patches.
 * <p>
 * Spotify Android enforces Free-tier playback restrictions (forced shuffle, queue edits, seeking)
 * server-side and via Play Integrity, so this port targets ad silencing and ad-slot suppression
 * rather than client-side Premium spoofing.
 */
final class Adblockify extends Port {
    static final String ID = Extensions.ADBLOCKIFY;
    static final String SOURCE = "rxri/spicetify-extensions/adblock/adblock.js";
    static final String SLOTS_URI = "sp://ads/v1/slots";
    static final String PLAYTIME_URI = "sp://ads/v1/testing/playtime";
    static final byte[] PLAYTIME_BODY = "{\"value\":-100000000000}".getBytes(StandardCharsets.UTF_8);

    private static final String KEY_MUTE_ADS = ID + ":mute_ads";
    private static final String KEY_COSMOS = ID + ":cosmos";
    private static final String KEY_SKIP_ADS = ID + ":skip_ads";
    private static final long COSMOS_COOLDOWN_MILLIS = 30_000L;

    interface AudioController {
        boolean isMusicMuted(Context context);

        boolean setMusicMuted(Context context, boolean mute);
    }

    static final AudioController ANDROID_AUDIO = new AudioController() {
        @Override
        public boolean isMusicMuted(Context context) {
            AudioManager manager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (manager == null) return false;
            try {
                return manager.isStreamMute(AudioManager.STREAM_MUSIC);
            } catch (RuntimeException ignored) {
                return false;
            }
        }

        @Override
        public boolean setMusicMuted(Context context, boolean mute) {
            AudioManager manager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (manager == null) return false;
            try {
                manager.adjustStreamVolume(AudioManager.STREAM_MUSIC,
                        mute ? AudioManager.ADJUST_MUTE : AudioManager.ADJUST_UNMUTE, 0);
                return true;
            } catch (RuntimeException e) {
                Log.w("Spicetify", "adblockify couldn't change media mute state", e);
                return false;
            }
        }
    };

    interface Clock {
        long millis();
    }

    private static volatile AudioController audioController = ANDROID_AUDIO;
    private static volatile Clock clock = System::currentTimeMillis;

    private final PlayerBridge.StateListener listener = this::onState;
    private boolean mutedByUs;
    private String lastAdKey;
    private String lastSkippedAdKey;
    private long lastCosmosAt = -COSMOS_COOLDOWN_MILLIS;
    private int mutedAdsCount;
    private String cosmosSummary;
    private String skipSummary;

    Adblockify() {
        super(ID, SOURCE, "adblockify",
                "Mutes audio ads, sends Cosmos adblock resets, and pairs with native ad-blocking patches.");
    }

    static void setTestHooks(AudioController customAudio, Clock customClock) {
        audioController = customAudio == null ? ANDROID_AUDIO : customAudio;
        clock = customClock == null ? System::currentTimeMillis : customClock;
    }

    synchronized void resetState() {
        mutedByUs = false;
        lastAdKey = null;
        lastSkippedAdKey = null;
        lastCosmosAt = -COSMOS_COOLDOWN_MILLIS;
        mutedAdsCount = 0;
        cosmosSummary = null;
        skipSummary = null;
    }

    static void resetCountersForTest() {
        for (Port port : Extensions.PORTS) {
            if (port instanceof Adblockify) ((Adblockify) port).resetState();
        }
    }

    static boolean isMuteAdsEnabled(Context context) {
        return Extensions.preferences(context).getBoolean(KEY_MUTE_ADS, true);
    }

    static void setMuteAdsEnabled(Context context, boolean enabled) {
        Extensions.preferences(context).edit().putBoolean(KEY_MUTE_ADS, enabled).apply();
    }

    static boolean isCosmosEnabled(Context context) {
        return Extensions.preferences(context).getBoolean(KEY_COSMOS, true);
    }

    static void setCosmosEnabled(Context context, boolean enabled) {
        Extensions.preferences(context).edit().putBoolean(KEY_COSMOS, enabled).apply();
    }

    static boolean isSkipAdsEnabled(Context context) {
        return Extensions.preferences(context).getBoolean(KEY_SKIP_ADS, false);
    }

    static void setSkipAdsEnabled(Context context, boolean enabled) {
        Extensions.preferences(context).edit().putBoolean(KEY_SKIP_ADS, enabled).apply();
    }

    @Override
    synchronized void onSwitch(Context context, boolean on) {
        Context app = context.getApplicationContext();
        if (!on) {
            PlayerBridge.removeStateListener(listener);
            restoreAudioIfMuted(app);
            lastAdKey = null;
            lastSkippedAdKey = null;
            cosmosSummary = null;
            skipSummary = null;
            Extensions.status(ID, "Off");
            return;
        }
        if (!Extensions.isOn(app, ID)) return;
        PlayerBridge.addStateListener(listener);
        Esperanto.PlayerState current = PlayerBridge.lastState();
        if (current != null) handleState(app, current);
        if (isCosmosEnabled(app)) {
            long now = clock.millis();
            if (now - lastCosmosAt >= COSMOS_COOLDOWN_MILLIS) {
                lastCosmosAt = now;
                PlayerBridge.post(() -> triggerCosmosReset(app, false));
            }
        } else {
            refreshStatus(current != null && current.advertisement);
        }
    }

    private void onState(Esperanto.PlayerState state) {
        Context app = Extensions.appContext();
        if (app == null || !Extensions.isOn(app, ID)) return;
        handleState(app, state);
    }

    synchronized void handleState(Context app, Esperanto.PlayerState state) {
        if (state == null || !Extensions.isOn(app, ID)) return;
        if (!state.advertisement) {
            restoreAudioIfMuted(app);
            refreshStatus(false);
            return;
        }
        String adKey = adKey(state);
        boolean newAd = !adKey.equals(lastAdKey);
        if (newAd) lastAdKey = adKey;

        if (isMuteAdsEnabled(app)) {
            if (!mutedByUs && !audioController.isMusicMuted(app)) {
                if (audioController.setMusicMuted(app, true)) {
                    mutedByUs = true;
                }
            }
            if (newAd && mutedByUs) mutedAdsCount++;
        } else {
            restoreAudioIfMuted(app);
        }

        if (newAd && isCosmosEnabled(app)) {
            long now = clock.millis();
            if (now - lastCosmosAt >= COSMOS_COOLDOWN_MILLIS) {
                lastCosmosAt = now;
                PlayerBridge.post(() -> triggerCosmosReset(app, false));
            }
        }

        if (isSkipAdsEnabled(app) && !adKey.equals(lastSkippedAdKey)) {
            lastSkippedAdKey = adKey;
            trySkipAd(app);
        }
        refreshStatus(true);
    }

    private synchronized void restoreAudioIfMuted(Context app) {
        if (!mutedByUs) return;
        audioController.setMusicMuted(app, false);
        mutedByUs = false;
    }

    private void trySkipAd(Context app) {
        PlayerBridge.call(Esperanto.CONTEXT_PLAYER, "SkipNext", Esperanto.skipNext(), new PlayerBridge.Result() {
            @Override
            public void done(byte[] body) {
                try {
                    int result = Esperanto.parseResult(body);
                    synchronized (Adblockify.this) {
                        skipSummary = result == Esperanto.FORBIDDEN
                                ? "skip refused by Spotify"
                                : result == Esperanto.OK ? "skipped ad" : "skip error " + result;
                        refreshStatus(isAdCurrentlyPlaying());
                    }
                } catch (Throwable e) {
                    synchronized (Adblockify.this) {
                        skipSummary = "skip unreadable";
                        refreshStatus(isAdCurrentlyPlaying());
                    }
                }
            }

            @Override
            public void failed(String reason) {
                synchronized (Adblockify.this) {
                    skipSummary = "skip failed (" + reason + ")";
                    refreshStatus(isAdCurrentlyPlaying());
                }
            }
        });
    }

    void triggerCosmosReset(Context app, boolean notifyUser) {
        if (!Extensions.isOn(app, ID)) return;
        synchronized (this) {
            lastCosmosAt = clock.millis();
        }
        PlayerBridge.post(PLAYTIME_URI, PLAYTIME_BODY, new PlayerBridge.Result() {
            @Override
            public void done(byte[] body) {
                querySlots(app, "playtime reset ok", notifyUser);
            }

            @Override
            public void failed(String reason) {
                querySlots(app, "playtime " + reason, notifyUser);
            }
        });
    }

    private void querySlots(Context app, String playtimeNote, boolean notifyUser) {
        PlayerBridge.get(SLOTS_URI, new PlayerBridge.Result() {
            @Override
            public void done(byte[] body) {
                List<String> slots = parseSlotIds(new String(body, StandardCharsets.UTF_8));
                String summary = playtimeNote + ", " + slots.size() + " slot(s)";
                synchronized (Adblockify.this) {
                    cosmosSummary = summary;
                    refreshStatus(isAdCurrentlyPlaying());
                }
                if (notifyUser) RandomSong.tell(app, ID, "adblockify: " + summary);
            }

            @Override
            public void failed(String reason) {
                String summary = playtimeNote + ", slots " + reason;
                synchronized (Adblockify.this) {
                    cosmosSummary = summary;
                    refreshStatus(isAdCurrentlyPlaying());
                }
                if (notifyUser) RandomSong.tell(app, ID, "adblockify: " + summary);
            }
        });
    }

    static List<String> parseSlotIds(String json) {
        if (json == null || json.trim().isEmpty()) return Collections.emptyList();
        try {
            Object root = new JSONTokener(json.trim()).nextValue();
            JSONArray array = null;
            if (root instanceof JSONArray) {
                array = (JSONArray) root;
            } else if (root instanceof JSONObject) {
                JSONObject obj = (JSONObject) root;
                array = obj.optJSONArray("adSlots");
                if (array == null) array = obj.optJSONArray("slots");
            }
            if (array == null) return Collections.emptyList();
            List<String> ids = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                Object entry = array.opt(i);
                if (entry instanceof String) {
                    String value = ((String) entry).trim();
                    if (!value.isEmpty()) ids.add(value);
                } else if (entry instanceof JSONObject) {
                    JSONObject slot = (JSONObject) entry;
                    String id = slot.optString("slotId", "");
                    if (id.isEmpty()) id = slot.optString("slot_id", "");
                    if (id.isEmpty()) id = slot.optString("id", "");
                    if (!id.isEmpty()) ids.add(id);
                }
            }
            return ids;
        } catch (JSONException ignored) {
            return Collections.emptyList();
        }
    }

    private static String adKey(Esperanto.PlayerState state) {
        return (state.trackUri == null ? "" : state.trackUri) + " "
                + (state.trackUid == null ? "" : state.trackUid);
    }

    private static boolean isAdCurrentlyPlaying() {
        Esperanto.PlayerState state = PlayerBridge.lastState();
        return state != null && state.advertisement;
    }

    private void refreshStatus(boolean adPlaying) {
        StringBuilder line = new StringBuilder();
        if (adPlaying && mutedByUs) {
            line.append("Muting ad");
        } else if (mutedAdsCount > 0) {
            line.append("Muted ").append(mutedAdsCount).append(mutedAdsCount == 1 ? " ad" : " ads");
        } else {
            line.append("Listening for ads");
        }
        if (cosmosSummary != null) line.append(" • Cosmos: ").append(cosmosSummary);
        if (skipSummary != null) line.append(" • ").append(skipSummary);
        Extensions.status(ID, line.toString());
    }

    @Override
    void settingsRows(LinearLayout rows, LinearLayout whileOn) {
        Context context = rows.getContext();
        SpotifyStyle.toggleRow(rows, "Mute audio ads",
                "Silence media volume whenever Spotify plays an ad, then restore it for music.",
                isMuteAdsEnabled(context), (button, checked) -> {
                    setMuteAdsEnabled(context, checked);
                    if (!checked) {
                        synchronized (this) {
                            restoreAudioIfMuted(context.getApplicationContext());
                        }
                    } else if (Extensions.isOn(context, ID)) {
                        Esperanto.PlayerState state = PlayerBridge.lastState();
                        if (state != null) handleState(context.getApplicationContext(), state);
                    }
                });
        SpotifyStyle.toggleRow(rows, "Cosmos adblock requests",
                "Send sp://ads/v1/testing/playtime and sp://ads/v1/slots requests through the player bridge.",
                isCosmosEnabled(context), (button, checked) -> {
                    setCosmosEnabled(context, checked);
                    if (checked && Extensions.isOn(context, ID)) {
                        PlayerBridge.post(() -> triggerCosmosReset(context.getApplicationContext(), false));
                    }
                });
        SpotifyStyle.toggleRow(rows, "Try skipping ads",
                "Attempt one SkipNext when an ad starts. Free accounts usually reject ad skips.",
                isSkipAdsEnabled(context), (button, checked) -> setSkipAdsEnabled(context, checked));
        SpotifyStyle.actionRow(whileOn, "Send Cosmos reset now",
                "Test sp://ads/v1/testing/playtime and sp://ads/v1/slots right now",
                view -> PlayerBridge.post(() -> triggerCosmosReset(context.getApplicationContext(), true)));
        SpotifyStyle.infoRow(rows, "Companion ad patches", companionSummary());
    }

    static String companionSummary() {
        List<String> active = new ArrayList<>();
        if (InstalledPatches.blockAdSlots() && PatchSettings.blockAdSlotsEnabled()) active.add("Ad slot requests");
        if (InstalledPatches.hideBrandAds() && PatchSettings.hideBrandAdsEnabled()) active.add("Home & Browse");
        if (InstalledPatches.hidePlayerAdCards() && PatchSettings.hidePlayerAdCardsEnabled()) active.add("Player cards");
        if (InstalledPatches.hidePremiumTab() && PatchSettings.hidePremiumTabEnabled()) active.add("Premium tab");
        return active.isEmpty()
                ? "None active in Spicetify → Ads / Home."
                : "Active: " + TextUtils.join(", ", active) + ".";
    }
}
