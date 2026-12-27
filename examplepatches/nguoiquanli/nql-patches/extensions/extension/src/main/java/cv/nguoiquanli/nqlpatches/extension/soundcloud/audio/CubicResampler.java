package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import android.content.Context;
import android.media.AudioDeviceInfo;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.SystemClock;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 4-point Catmull-Rom cubic Hermite resampler with anti-aliasing LPF on decimation,
 * clean start-of-stream phase alignment, and cached hardware sample-rate probing.
 */
public final class CubicResampler {

    public static final int[] CANDIDATE_RATES = {44100, 48000, 88200, 96000, 192000};
    private static final long HW_CACHE_TTL_MS = 1500L;

    private static volatile Set<Integer> cachedHwRates = Collections.emptySet();
    private static volatile boolean hasCachedHwRates;
    private static volatile long cachedHwRatesAtMs;

    private int inRate = 44100;
    private int outRate = 44100;
    private int channels = 2;

    private double step = 1.0;
    private double phase = 0.0;
    private boolean primed;
    private boolean downsampling;
    private final BiquadFilter aaLp1 = new BiquadFilter();
    private final BiquadFilter aaLp2 = new BiquadFilter();
    private final double[][] history = new double[8][4];
    private double[] padded = new double[0];

    public void configure(int inRate, int outRate, int channels) {
        this.inRate = Math.max(8000, inRate);
        this.outRate = Math.max(8000, outRate);
        this.channels = Math.max(1, Math.min(8, channels));
        this.step = (double) this.inRate / this.outRate;
        this.downsampling = this.outRate < this.inRate;
        if (this.downsampling) {
            double cutoff = Math.min(this.outRate * 0.43, this.inRate * 0.44);
            aaLp1.setChannels(this.channels);
            aaLp2.setChannels(this.channels);
            aaLp1.lowPass(cutoff, 0.7071, this.inRate);
            aaLp2.lowPass(cutoff, 0.7071, this.inRate);
        }
        reset();
    }

    public void reset() {
        phase = 0.0;
        primed = false;
        aaLp1.clear();
        aaLp2.clear();
        for (double[] ch : history) {
            ch[0] = ch[1] = ch[2] = ch[3] = 0.0;
        }
    }

    public int estimateMaxOutFrames(int inFrames) {
        if (inRate == outRate) return inFrames;
        return (int) Math.ceil(inFrames / step) + 8;
    }

    public int process(double[] in, int inFrames, double[] out) {
        if (inFrames <= 0) return 0;
        if (inRate == outRate) {
            System.arraycopy(in, 0, out, 0, inFrames * channels);
            return inFrames;
        }

        int totalIn = inFrames + 4;
        int needed = totalIn * channels;
        if (padded.length < needed) {
            padded = new double[needed];
        }

        for (int h = 0; h < 4; h++) {
            int base = h * channels;
            for (int c = 0; c < channels; c++) {
                padded[base + c] = history[c][h];
            }
        }
        System.arraycopy(in, 0, padded, 4 * channels, inFrames * channels);

        if (downsampling) {
            for (int f = 0; f < inFrames; f++) {
                int base = (4 + f) * channels;
                for (int c = 0; c < channels; c++) {
                    padded[base + c] = aaLp2.process(c, aaLp1.process(c, padded[base + c]));
                }
            }
        }

        int tailStart = (totalIn - 4) * channels;
        for (int h = 0; h < 4; h++) {
            int base = tailStart + h * channels;
            for (int c = 0; c < channels; c++) {
                history[c][h] = padded[base + c];
            }
        }

        if (!primed) {
            primed = true;
            // Start directly on in[0] (padded[4]) instead of emitting zero-padded lead-in samples
            phase = 3.0;
        }

        int outFrames = 0;
        double limit = inFrames + 1.0;
        while (phase < limit) {
            double idx = phase + 1.0;
            int i1 = (int) Math.floor(idx);
            double t = idx - i1;
            int i0 = Math.max(0, i1 - 1);
            int i2 = Math.min(totalIn - 1, i1 + 1);
            int i3 = Math.min(totalIn - 1, i1 + 2);

            int outBase = outFrames * channels;
            int b0 = i0 * channels;
            int b1 = i1 * channels;
            int b2 = i2 * channels;
            int b3 = i3 * channels;

            for (int c = 0; c < channels; c++) {
                double y0 = padded[b0 + c];
                double y1 = padded[b1 + c];
                double y2 = padded[b2 + c];
                double y3 = padded[b3 + c];

                double a0 = -0.5 * y0 + 1.5 * y1 - 1.5 * y2 + 0.5 * y3;
                double a1 = y0 - 2.5 * y1 + 2.0 * y2 - 0.5 * y3;
                double a2 = -0.5 * y0 + 0.5 * y2;
                double a3 = y1;
                out[outBase + c] = ((a0 * t + a1) * t + a2) * t + a3;
            }
            outFrames++;
            phase += step;
        }
        phase -= inFrames;
        return outFrames;
    }

    public static boolean isRateSupported(Context ctx, int sampleRate, int channels, int encoding) {
        if (sampleRate <= 0) return true;
        int chMask = channels == 1 ? AudioFormat.CHANNEL_OUT_MONO : AudioFormat.CHANNEL_OUT_STEREO;
        int enc = encoding == 4 ? AudioFormat.ENCODING_PCM_FLOAT : AudioFormat.ENCODING_PCM_16BIT;
        try {
            int minBuf = AudioTrack.getMinBufferSize(sampleRate, chMask, enc);
            if (minBuf <= 0) return false;
        } catch (Throwable ignored) {
            return false;
        }

        if (ctx != null && sampleRate > 48000) {
            Set<Integer> hwRates = queryActiveDeviceRates(ctx);
            if (!hwRates.isEmpty() && !hwRates.contains(sampleRate)) {
                return false;
            }
        }
        return true;
    }

    public static String describeActiveOutputDevice(Context ctx) {
        if (ctx == null) return "Android AudioTrack";
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return "AudioTrack";
            AudioDeviceInfo[] devs = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
            AudioDeviceInfo best = pickActiveOutput(devs);
            if (best == null) {
                return "Native " + AudioTrack.getNativeOutputSampleRate(AudioManager.STREAM_MUSIC) + " Hz";
            }
            String name = best.getProductName() != null ? best.getProductName().toString().trim() : "";
            String kind = deviceTypeName(best.getType());
            return name.isEmpty() ? kind : (kind + " (" + name + ")");
        } catch (Throwable ignored) {
            return "AudioTrack";
        }
    }

    public static Set<Integer> queryActiveDeviceRates(Context ctx) {
        if (ctx == null) return Collections.emptySet();
        long now = SystemClock.uptimeMillis();
        if (hasCachedHwRates && (now - cachedHwRatesAtMs) < HW_CACHE_TTL_MS) {
            return cachedHwRates;
        }
        Set<Integer> out = new LinkedHashSet<>();
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                AudioDeviceInfo best = pickActiveOutput(am.getDevices(AudioManager.GET_DEVICES_OUTPUTS));
                if (best != null) {
                    int[] rates = best.getSampleRates();
                    if (rates != null) {
                        for (int r : rates) {
                            if (r > 0) out.add(r);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        Set<Integer> frozen = Collections.unmodifiableSet(out);
        cachedHwRates = frozen;
        cachedHwRatesAtMs = now;
        hasCachedHwRates = true;
        return frozen;
    }

    private static AudioDeviceInfo pickActiveOutput(AudioDeviceInfo[] devs) {
        if (devs == null || devs.length == 0) return null;
        AudioDeviceInfo fallback = null;
        for (AudioDeviceInfo d : devs) {
            int t = d.getType();
            if (t == AudioDeviceInfo.TYPE_USB_HEADSET || t == AudioDeviceInfo.TYPE_USB_DEVICE) return d;
            if (t == AudioDeviceInfo.TYPE_WIRED_HEADPHONES || t == AudioDeviceInfo.TYPE_WIRED_HEADSET) return d;
            if (t == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP || t == AudioDeviceInfo.TYPE_BLE_HEADSET) fallback = d;
            if (fallback == null && t == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) fallback = d;
        }
        return fallback != null ? fallback : devs[0];
    }

    private static String deviceTypeName(int type) {
        switch (type) {
            case AudioDeviceInfo.TYPE_USB_HEADSET:
            case AudioDeviceInfo.TYPE_USB_DEVICE:
                return "USB DAC";
            case AudioDeviceInfo.TYPE_WIRED_HEADPHONES:
            case AudioDeviceInfo.TYPE_WIRED_HEADSET:
                return "Wired Audio";
            case AudioDeviceInfo.TYPE_BLUETOOTH_A2DP:
            case AudioDeviceInfo.TYPE_BLE_HEADSET:
                return "Bluetooth";
            case AudioDeviceInfo.TYPE_HDMI:
                return "HDMI";
            default:
                return "Speaker";
        }
    }
}