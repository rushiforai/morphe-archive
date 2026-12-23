/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.media.AudioFormat;
import android.media.AudioRecord;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Change my voice in calls (#132): what you say in calls, voice chats and live streams reaches
 * everyone else in one of the voice changer's voices. Telegram's WebRTC engine reads the
 * microphone into one buffer, ten milliseconds at a time, and hands the call that buffer. The
 * call recording hook already sees each block right before the engine hands it on, so
 * {@link #change} changes the block in place there, before the call takes it, and a recording of
 * the call holds the voice the others heard. What you hear stays as it is.
 *
 * <p>The voice and its pitch are read on every block, so a pick in settings takes hold at once.
 * The voice chat menu's row ({@link CallVoiceRow}) can also leave one call alone. With the switch
 * off, this call left alone, the settings paused or a block that isn't 16-bit mono or stereo, the
 * block goes out exactly as the microphone gave it. Off by default.
 *
 * <p>This runs on the engine's audio thread, so a block allocates nothing and waits for nothing:
 * the effect, its delay line and its view of the engine's buffer are made once, when the call, the
 * voice or the pitch changes. The pitch shifter's window is {@link #WINDOW} here, so a word leaves
 * at most that long after it was said, and half that on average.
 */
public final class CallVoice {
    private CallVoice() {}

    static final String FAMILY = CallRecorder.FAMILY;

    /** The pitch setting's range, in semitones on top of the voice's own. */
    public static final int LOWEST = -6, HIGHEST = 6;
    /** The pitch shifter's window, in seconds: the longest it can hold a word back. */
    static final float WINDOW = 0.03f;
    private static final long NEVER = Long.MIN_VALUE;

    /** The effect the microphone has now, rebuilt when the call, the voice or the pitch changes. Only the audio thread writes it. */
    private static volatile Effect current;
    /** When the voice chat menu turned the voice off for the call, or {@link #NEVER}. */
    private static volatile long offAt = NEVER;

    /**
     * The microphone's block, changed in place before the engine hands it to the call. WebRTC
     * sends the first [bytes] of [buffer] from its start, whatever its position says.
     */
    static void change(@Nullable AudioRecord record, @Nullable ByteBuffer buffer, int bytes) {
        boolean changing = false;
        try {
            if (record == null || buffer == null || bytes <= 0 || !on() || leftAlone(CallRecorder.clock.getAsLong())) return;
            changing = true;
            Effect effect = effect(record, Settings.CALL_VOICE.get(), Settings.CALL_VOICE_PITCH.get());
            if (effect.works) effect.apply(buffer, bytes);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "call voice changer", failure);
            if (changing) silence(buffer, bytes);
        }
    }

    /** A block the effect failed on goes out as silence, never in the person's own voice, and the next one starts a fresh effect. */
    private static void silence(ByteBuffer buffer, int bytes) {
        current = null;
        for (int i = 0, end = Math.min(bytes, buffer.capacity()); i < end; i++) buffer.put(i, (byte) 0);
    }

    /** Whether calls get the voice at all: the switch, with HushTelegram not paused. */
    static boolean on() {
        return Utils.settingsReady() && Settings.CALL_VOICE_CHANGER.get() && !HushTelegramPause.isPaused();
    }

    /** This microphone's effect for [voice] and [pitch], the one already running when it fits. */
    static Effect effect(AudioRecord record, String voice, int pitch) {
        Effect effect = current;
        if (effect != null && effect.fits(record, voice, pitch)) return effect;
        boolean installed = PatchFamily.Capability.CALL_VOICE_CHANGER.installed();
        effect = new Effect(record, voice, pitch, installed ? record.getAudioFormat() : AudioFormat.ENCODING_INVALID,
                record.getChannelCount(), record.getSampleRate());
        current = effect;
        HookStatus.counted(FAMILY, effect.works ? "call voice changed" : "call voice left alone");
        return effect;
    }

    /**
     * Whether the voice chat menu left the call going on at [now] alone. Like the record button's
     * choice, that lasts until the call's audio, either side's, has gone quiet, so being muted for
     * a while doesn't bring the voice back. {@link CallRecorder#taking} asks before it notes each
     * block, which is what ends it between two calls.
     */
    static boolean leftAlone(long now) {
        long off = offAt;
        if (off == NEVER) return false;
        long heard = CallRecorder.heardAt();
        boolean over = heard != NEVER && heard >= off ? now - heard >= CallRecorder.IDLE_MS : now - off >= CallRecorder.UNANSWERED_MS;
        if (!over) return true;
        offAt = NEVER;
        return false;
    }

    /** Whether the voice is being changed on the call going on now, as the voice chat menu shows it. */
    static boolean onThisCall() {
        return on() && !leftAlone(CallRecorder.clock.getAsLong());
    }

    /** The voice chat menu's tap: change the voice on this call, or leave this call alone. */
    static void changeThisCall(boolean change) {
        if (change) {
            offAt = NEVER;
            return;
        }
        long now = CallRecorder.clock.getAsLong();
        long heard = CallRecorder.heardAt();
        // Mid-call the choice belongs to the audio already flowing, so it ends with that call.
        offAt = heard != NEVER && now - heard < CallRecorder.IDLE_MS ? heard : now;
    }

    /** The voices a call can have: the voice message ones, without Off, which is what the switch is for. */
    public static List<String> voices() {
        return VoiceChanger.PRESETS.subList(1, VoiceChanger.PRESETS.size());
    }

    /** A saved voice this build knows, or {@link VoiceChanger#MAN}. */
    public static String normalized(@Nullable String saved) {
        return saved != null && !saved.isEmpty() && VoiceChanger.PRESETS.contains(saved) ? saved : VoiceChanger.MAN;
    }

    static void resetForTests() {
        current = null;
        offAt = NEVER;
    }

    /** One microphone's effect, with the state that carries over from one block to the next. */
    static final class Effect {
        private final WeakReference<Object> record;
        final String voice;
        final int pitch;
        /** False for a block this can't read: not 16-bit, more than two channels, or a build without the hook. */
        final boolean works;
        private final int channels;
        private final int rate;
        @Nullable VoiceChanger.Effect sound;
        /** The engine's one buffer in the phone's own byte order, kept so a block makes no new view. */
        @Nullable private ByteBuffer seen;
        @Nullable private ByteBuffer pcm;
        private boolean quiet;

        Effect(Object record, String voice, int pitch, int format, int channels, int rate) {
            this.record = new WeakReference<>(record);
            this.voice = voice;
            this.pitch = pitch;
            this.channels = channels;
            this.rate = rate;
            this.works = (format == AudioFormat.ENCODING_PCM_16BIT || format == AudioFormat.ENCODING_DEFAULT)
                    && (channels == 1 || channels == 2) && rate > 0;
            if (works) sound = sound();
        }

        private VoiceChanger.Effect sound() {
            return VoiceChanger.Effect.live(normalized(voice), Math.max(LOWEST, Math.min(HIGHEST, pitch)), WINDOW, rate);
        }

        boolean fits(Object record, String voice, int pitch) {
            return this.pitch == pitch && this.voice.equals(voice) && this.record.get() == record;
        }

        /** Changes the first [bytes] of the block, 16-bit samples in the phone's own byte order. Stereo goes out the same on both sides. */
        void apply(ByteBuffer buffer, int bytes) {
            if (buffer != seen) {
                pcm = buffer.duplicate().order(ByteOrder.nativeOrder());
                pcm.clear();
                seen = buffer;
            }
            ByteBuffer block = pcm;
            int frames = Math.min(bytes, block.capacity()) / (2 * channels);
            if (silent(block, frames * channels)) {
                // Muted, the engine hands over zeros. What was said just before stays out of them, and so does its echo.
                if (!quiet) sound.forget();
                quiet = true;
                return;
            }
            quiet = false;
            if (channels == 1) {
                for (int i = 0, at = 0; i < frames; i++, at += 2) block.putShort(at, VoiceChanger.Effect.clip(sound.next(block.getShort(at))));
            } else {
                for (int i = 0, at = 0; i < frames; i++, at += 4) {
                    short out = VoiceChanger.Effect.clip(sound.next((block.getShort(at) + block.getShort(at + 2)) * 0.5f));
                    block.putShort(at, out);
                    block.putShort(at + 2, out);
                }
            }
        }

        private static boolean silent(ByteBuffer block, int samples) {
            for (int i = 0, at = 0; i < samples; i++, at += 2) if (block.getShort(at) != 0) return false;
            return true;
        }
    }
}
