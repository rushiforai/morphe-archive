package io.github.sabopura.violatv.playback;

import android.annotation.TargetApi;
import android.media.audiofx.AudioEffect;
import android.media.audiofx.DynamicsProcessing;
import android.os.Build;
import android.util.Log;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature P2. A stream's sound jumps: an alert or an ad that gets through is far louder than the broadcaster's voice,
 * and one channel is far quieter than the next. While the switch is on, the sound of the player on screen goes through
 * Android's DynamicsProcessing on the IVS player's own audio session: one compressor band over the whole range brings
 * loud parts down and, with its make-up gain, quiet ones up, and a limiter catches what is left of a sudden peak.
 *
 * The effect sits on the session alone, so nothing else on the phone is touched. IVS keeps its session while the
 * player lives (its audio track is made again on the same one), so the effect stays through background audio; a new
 * player's session gets a new effect and the old one is let go. Off, when the player leaves the screen, or when the
 * feature fails, the effect is released and the sound is Twitch's. A phone that cannot make the effect (before Android
 * 9, where it came, or one without it) plays as before; a session the effect could not be made on is not tried again,
 * and after [TRIES] such failures neither is any other while the app runs.
 *
 * The multiview's second stream is a player of ViolaTV's own beside Twitch's, so it plays as Twitch's would.
 */
final class EvenSound {
    private static final int FEATURE = Features.PLAYBACK_EVEN_SOUND;
    /** The compressor: from THRESHOLD dBFS up, RATIO to 1, with MAKEUP dB added after it. */
    static final float THRESHOLD = -28f;
    static final float RATIO = 3f;
    static final float KNEE = 10f;
    static final float ATTACK_MS = 15f;
    static final float RELEASE_MS = 400f;
    static final float MAKEUP = 8f;
    /** The limiter after it: nothing goes above LIMIT dBFS. */
    static final float LIMIT = -2f;
    /** The output mix IVS's audio track goes to is stereo; the effect works on that mix. */
    static final int CHANNELS = 2;
    /** Android 9 (API 28) and later have the effect; tests set this. */
    static int sdk = Build.VERSION.SDK_INT;
    private static AudioEffect effect;
    /** The audio session [effect] is on, or 0 for none. */
    private static int session;
    /** How many sessions the effect may fail to be made on before it is not tried again while the app runs. */
    static final int TRIES = 3;
    /** Whether this phone can't make the effect, so it is not tried again while the app runs. */
    private static boolean unavailable;
    /** The last session the effect could not be made on, and how many failed. */
    private static int refused;
    private static int failures;

    private EvenSound() {
    }

    /** Each tick of the player on screen: its session gets the effect (once), or loses it while the switch is off. */
    static void tick(Object player) {
        try {
            if (!on()) {
                release();
                return;
            }
            Object media = OnScreen.media(player);
            if (media == null || unavailable || sdk < Build.VERSION_CODES.P) return;
            int now = sessionOf(media);
            // 0 is no session yet; an effect on it would go on the phone's whole output.
            if (now <= 0 || now == session || now == refused) return;
            release();
            effect = make(now);
            if (effect != null) session = now;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            left();
        }
    }

    /** The player left the screen (or the feature failed): the effect goes, and a player on screen again gets a new one. */
    static void left() {
        try {
            release();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /**
     * The effect on [session], on; null when it can't be made there. That session is left alone and the next is tried
     * (a session gone a moment later fails once), until [TRIES] have failed: then the phone has no such effect.
     */
    @TargetApi(28)
    static AudioEffect make(int session) {
        DynamicsProcessing made = null;
        try {
            made = new DynamicsProcessing(0, session, config());
            made.setEnabled(true);
            return made;
        } catch (RuntimeException refusedHere) {
            if (made != null) made.release();
            refused = session;
            if (++failures >= TRIES) unavailable = true;
            Log.i(Guard.TAG, "Even out the sound: the effect could not be made on the player's sound"
                    + (unavailable ? ", so it is not tried again: " : ": ") + refusedHere);
            return null;
        }
    }

    /**
     * One compressor band over the whole range and a limiter, on both channels. (Android refuses this setup with the
     * time-resolution variant: "bad parameter value".)
     */
    @TargetApi(28)
    private static DynamicsProcessing.Config config() {
        DynamicsProcessing.Config.Builder config = new DynamicsProcessing.Config.Builder(
                DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION, CHANNELS, false, 0, true, 1, false, 0, true);
        DynamicsProcessing.Mbc compressor = new DynamicsProcessing.Mbc(true, true, 1);
        compressor.setBand(0, new DynamicsProcessing.MbcBand(true, 20_000f, ATTACK_MS, RELEASE_MS, RATIO, THRESHOLD, KNEE,
                -90f, 1f, 0f, MAKEUP));
        config.setMbcAllChannelsTo(compressor);
        config.setLimiterAllChannelsTo(new DynamicsProcessing.Limiter(true, true, 0, 1f, 80f, 10f, LIMIT, 0f));
        return config.build();
    }

    /** Lets the effect go, so its session plays as Twitch's own again. */
    static void release() {
        AudioEffect held = effect;
        effect = null;
        session = 0;
        if (held != null) held.release();
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with the IVS player's getAudioSessionId(). */
    static int sessionOf(Object media) {
        return 0;
    }
}
