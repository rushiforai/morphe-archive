// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/ZaxorAudioProcessor.java
// Java / Android API 26+ / Media3 software AudioProcessor injected into DefaultAudioSink
// Derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.audio;

import androidx.media3.common.audio.AudioProcessor;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import app.zaxor.extension.soundcloud.dsp.EffectParams;
import app.zaxor.extension.soundcloud.dsp.SoftEffects;

public final class ZaxorAudioProcessor implements AudioProcessor {
    private static final ByteBuffer EMPTY = ByteBuffer.allocateDirect(0).order(ByteOrder.nativeOrder());

    private final SoftEffects effects = new SoftEffects();
    private final SoundCloudSilenceSkipper silenceSkipper = new SoundCloudSilenceSkipper();
    private boolean active;
    private int sampleRate;
    private int channelCount;
    private int encoding;
    private boolean inputEnded;
    private ByteBuffer output = EMPTY;
    private ByteBuffer buffer = EMPTY;

    ZaxorAudioProcessor() {
        effects.setParams(SoundCloudAudioStudio.currentParams());
        SoundCloudAudioStudio.register(this);
    }

    void setParams(EffectParams params) {
        effects.setParams(params);
    }

    void onNewTrack() {
        effects.onNewTrack();
    }

    SoftEffects getEffects() {
        return effects;
    }

    @Override
    public AudioFormat g(AudioFormat format) {
        active = format != null && SoftEffects.supports(format.c) && format.b > 0 && format.a > 0;
        if (!active) {
            return AudioFormat.e;
        }
        sampleRate = format.a;
        channelCount = format.b;
        encoding = format.c;
        effects.configure(format.a, format.b, format.c);
        silenceSkipper.reset();
        return format;
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void c(ByteBuffer input) {
        int size = input.remaining();
        if (size == 0) return;
        if (silenceSkipper.shouldSkip(input, sampleRate, channelCount, encoding)) {
            output = EMPTY;
            return;
        }
        if (buffer.capacity() < size) {
            buffer = ByteBuffer.allocateDirect(size).order(ByteOrder.nativeOrder());
        }
        buffer.clear();
        effects.process(input, buffer);
        buffer.flip();
        output = buffer;
    }

    @Override
    public void d() {
        inputEnded = true;
    }

    @Override
    public ByteBuffer e() {
        ByteBuffer result = output;
        output = EMPTY;
        return result;
    }

    @Override
    public boolean b() {
        return inputEnded && output == EMPTY;
    }

    @Override
    public void flush() {
        output = EMPTY;
        inputEnded = false;
        effects.flush();
        silenceSkipper.reset();
    }

    @Override
    public void reset() {
        flush();
        buffer = EMPTY;
        active = false;
    }
}
