package app.voidhack.extension.applemusic.quality;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

/** The paused queue survives process death, but its decoded format does not. */
public final class LastPlaybackQuality {
    private static final String METADATA = "com.apple.android.music.playback.metadata.";
    private static final String STATE = "com.apple.android.music.playback.playbackstate.";
    private static final String VARIANT = STATE + "PLAYBACK_STATE_EXTRA_AUDIO_VARIANT";
    private static final String FORMAT = STATE + "PLAYBACK_STATE_EXTRA_PLAYBACK_FORMAT_";
    private static SharedPreferences last;
    private static volatile long restoredBinauralQueueId = -1;

    private LastPlaybackQuality() {}

    static synchronized void initialize(Context app) {
        last = app.getSharedPreferences("voidhack_last_playback_quality", Context.MODE_PRIVATE);
    }

    public static synchronized void remember(long queueId, String mediaId, int variant, int depth,
            int rate, String codec, String group) {
        if (last == null || queueId == -1 || mediaId == null || mediaId.isEmpty()
                || "0".equals(mediaId) || "-1".equals(mediaId) || variant < 0) return;
        last.edit().putLong("queue", queueId).putString("media", mediaId)
                .putInt("variant", variant).putInt("depth", depth).putInt("rate", rate)
                .putString("codec", codec).putBoolean("binaural", group != null && group.contains("binaural"))
                .apply();
        if (AudioQualityFeatures.playbackQualitySwitch()) SpatialRenditions.onPlayingGroup(queueId, group);
        restoredBinauralQueueId = -1;
    }

    public static synchronized Bundle forBadge(Bundle session, Bundle metadata) {
        restoredBinauralQueueId = -1;
        if (last == null || session == null || metadata == null || session.getInt(VARIANT, -1) >= 0
                || session.containsKey(FORMAT + "CODEC_MIME_TYPE")
                || session.getBoolean("com.apple.android.music.IS_REMOTE_PLAYBACK")
                || session.getBoolean(STATE + "EXTRA_LIVE_STREAM")) return session;
        long queueId = metadata.getLong(METADATA + "ITEM_QUEUE_ID", -1);
        String mediaId = metadata.getString(METADATA + "METADATA_KEY_MEDIA_ID");
        if (queueId == -1 || queueId != last.getLong("queue", -1) || mediaId == null
                || !mediaId.equals(last.getString("media", null))) return session;

        if (last.getBoolean("binaural", false)) restoredBinauralQueueId = queueId;
        Bundle ui = new Bundle(session);
        ui.putInt(VARIANT, last.getInt("variant", -1));
        ui.putInt(FORMAT + "BIT_DEPTH", last.getInt("depth", -1));
        ui.putInt(FORMAT + "SAMPLE_RATE", last.getInt("rate", -1));
        ui.putString(FORMAT + "CODEC_MIME_TYPE", last.getString("codec", null));
        return ui;
    }

    static boolean restoredBinaural(long queueId) {
        return queueId != -1 && queueId == restoredBinauralQueueId;
    }
}
