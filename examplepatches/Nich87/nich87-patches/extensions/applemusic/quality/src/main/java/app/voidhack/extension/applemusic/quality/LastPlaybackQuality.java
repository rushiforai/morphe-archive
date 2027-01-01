package app.voidhack.extension.applemusic.quality;

import android.content.Context;
import android.content.SharedPreferences;

/** The paused queue survives process death, but its decoded format does not. */
public final class LastPlaybackQuality {
    private static volatile SharedPreferences last;
    private static volatile PlaybackBadge saved;

    private LastPlaybackQuality() {}

    static void initialize(Context app) {
        last = app.getSharedPreferences("voidhack_last_playback_quality", Context.MODE_PRIVATE);
        int variant = last.getInt("variant", -1);
        long queue = last.getLong("queue", -1);
        String media = last.getString("media", null);
        if (PlaybackBadge.validItem(queue, media) && variant >= 0
                && (variant >= AudioQualityModels.VARIANT_LOSSLESS || last.getBoolean("decoded", false))) {
            saved = new PlaybackBadge(queue, media, variant, last.getInt("depth", -1), last.getInt("rate", -1),
                    last.getString("codec", null), last.getBoolean("binaural", false));
        }
    }

    static PlaybackBadge saved() {
        return saved;
    }

    static void remember(PlaybackBadge badge) {
        if (last == null) return;
        saved = badge;
        last.edit().putLong("queue", badge.queueId).putString("media", badge.mediaId)
                .putInt("variant", badge.variant).putInt("depth", badge.depth).putInt("rate", badge.rate)
                .putString("codec", badge.codec).putBoolean("binaural", badge.binaural)
                .putBoolean("decoded", true).apply();
    }
}
