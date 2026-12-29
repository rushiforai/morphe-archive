package app.ayham.extension.music.automix;

import android.media.audiofx.AudioEffect;
import android.os.Build;
import android.util.Log;

import java.util.Locale;

/**
 * The fit's boost on our player (its volume stops at 1): a plain gain and a safety limiter with the
 * decks' ceiling and release (AddonPcm.write bakes the gain into their samples, under AtmosWav's
 * brick-wall limiter with look-ahead; this one has none, a fast attack instead).
 *
 * Not Android's LoudnessEnhancer: it is a compressor, not a gain. On a loud master it pulled the
 * song well under its set level (Judas, 2026-11-28, a +0.01 dB boost: 2.2 to 3.8 dB under, drifting),
 * so the mix decks, at the true level, stepped the volume up when a mix took over.
 *
 * The decks follow what this side really does: where the player has no boost (before Android 9, an
 * effect that could not be made, a preset's equalizer that must be alone, or an equalizer app that took the session's effect from us), the
 * mix turns that song's deck down by the same amount (Engine.deckTrim), so a takeover doesn't step
 * (only when that changes during a mix, or just before one, does the level step by the boost).
 */
final class PlayerBoost {
    private static final String TAG = "AyhamDirect";
    private PlayerBoost() {
    }

    /** A boost under this is not heard, and no effect on the session is the only one sure to change nothing. */
    static final double MIN_DB = 0.05;
    /** The limiter: the decks' ceiling and release (AtmosWav.RELEASE_SEC); a fast attack and no look-ahead, unlike theirs. */
    static final float CEILING_DBFS = (float) AddonPcm.DECK_CEILING_DBFS;
    static final float ATTACK_MS = 1, RELEASE_MS = (float) (app.ayham.extension.music.addons.AtmosWav.RELEASE_SEC * 1000), RATIO = 20;

    /** Set while the last effect could not be made (cleared by the next one made): a player not started yet is not expected to get one either. */
    private static volatile boolean failed;

    /** Whether a boost of [db] gets an effect at all. */
    static boolean wanted(double db) {
        return !Double.isNaN(db) && !Double.isInfinite(db) && db >= MIN_DB;
    }

    /** Whether a player with no audio session yet will most likely get its boost (for a mix's incoming deck). */
    static boolean expected() {
        return Build.VERSION.SDK_INT >= 28 && !failed && !app.ayham.extension.music.features.EqPresets.equalizerAlone();
    }

    /** A boost on one session: heard while the session's effect is ours to set. */
    static final class Boost {
        final AudioEffect fx;
        volatile boolean control = true;

        Boost(AudioEffect fx) {
            this.fx = fx;
        }
    }

    /** Whether [b] (from [attach], null when none) is heard now: an app that took the effect may have set its own gain. */
    static boolean active(Boost b) {
        return b != null && b.control;
    }

    /** The effect on [session] for a boost of [db] (null when none: too small, or no effect could be made). Release it with [release]. */
    static Boost attach(final String id, int session, final double db) {
        if (!wanted(db)) return null;
        if (Build.VERSION.SDK_INT < 28) {
            Log.w(TAG, String.format(Locale.US, "%s: no gain effect before Android 9: it plays %.2f dB under YouTube, the mix decks too", id, db));
            return null;
        }
        if (app.ayham.extension.music.features.EqPresets.equalizerAlone()) {
            Log.i(TAG, String.format(Locale.US, "%s: no boost next to the equalizer on this Android: it plays %.2f dB under YouTube, the mix decks too", id, db));
            return null;
        }
        android.media.audiofx.DynamicsProcessing dp = null;
        try {
            android.media.audiofx.DynamicsProcessing.Config cfg = new android.media.audiofx.DynamicsProcessing.Config.Builder(
                    android.media.audiofx.DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION, 2,
                    false, 0, false, 0, false, 0, true).build();
            dp = new android.media.audiofx.DynamicsProcessing(0, session, cfg);
            // we announce the session to equalizer apps: one may hold this effect at a higher
            // priority, and its settings, not ours, are then heard
            if (!dp.hasControl()) throw new IllegalStateException("the session's dynamics effect is held by another app");
            dp.setInputGainAllChannelsTo((float) db);
            dp.setLimiterAllChannelsTo(new android.media.audiofx.DynamicsProcessing.Limiter(true, true, 0, ATTACK_MS, RELEASE_MS, RATIO, CEILING_DBFS, 0));
            int on = dp.setEnabled(true);
            if (on != AudioEffect.SUCCESS) throw new IllegalStateException("not switched on (" + on + ")");
            final Boost b = new Boost(dp);
            final android.media.audiofx.DynamicsProcessing fx = dp;
            failed = false;
            // taken later: not counted as heard until it comes back (logged once each way); set again
            // when it does, as the other app may have left its own gain on it (audit B2-04)
            dp.setControlStatusListener((effect, granted) -> {
                if (b.control == granted) return;
                b.control = granted;
                if (granted) {
                    try {
                        fx.setInputGainAllChannelsTo((float) db);
                        fx.setLimiterAllChannelsTo(new android.media.audiofx.DynamicsProcessing.Limiter(true, true, 0, ATTACK_MS, RELEASE_MS, RATIO, CEILING_DBFS, 0));
                        fx.setEnabled(true);
                    } catch (Throwable t) {
                        Log.w(TAG, id + ": the boost's effect came back but could not be set again", t);
                    }
                }
                if (granted) Log.i(TAG, String.format(Locale.US, "%s: the boost's effect is ours again (%+.2f dB)", id, db));
                else Log.w(TAG, String.format(Locale.US, "%s: another app took the boost's effect: %.2f dB may be lost, the next mix's deck follows", id, db));
            });
            Log.i(TAG, String.format(Locale.US, "%s: boosted %+.2f dB toward YouTube's loudness (a gain and a %.1f dBFS limiter on session %d)", id, db, CEILING_DBFS, session));
            return b;
        } catch (Throwable t) {
            // made but not set up: nobody else holds it, so it is released here
            if (dp != null) {
                try {
                    dp.release();
                } catch (Throwable ignored) {
                }
            }
            // (another app holding the effect is passing: the next player may still get one)
            if (!(t instanceof IllegalStateException && String.valueOf(t.getMessage()).contains("another app"))) failed = true;
            Log.w(TAG, String.format(Locale.US, "%s: no gain effect: it plays %.2f dB under YouTube, the mix decks too", id, db), t);
            return null;
        }
    }

    static void release(Boost b) {
        if (b == null) return;
        try {
            b.fx.release();
        } catch (Throwable ignored) {
        }
    }
}
