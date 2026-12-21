package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import android.content.Context;
import android.media.AudioDeviceInfo;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 4-point Catmull-Rom cubic Hermite resampler with continuous phase across buffers,
 * plus hardware audio-path sample-rate capability probing.
 */
public final class CubicResampler {

    public static final int[] CANDIDATE_RATES = {44100, 48000, 88200, 96000, 192000};

    private int inRate = 44100;
    private int outRate = 44100;
    private int channels = 2;

    private double step = 1.0;
    private double phase = 0.0;
    private final double[][] history = new double[8][4]; // up to 8 channels, 4 tap history
    private double[] padded = new double[0];

    public void configure(int inRate, int outRate, int channels) {
        this.inRate = Math.max(8000, inRate);
        this.outRate = Math.max(8000, outRate);
        this.channels = Math.max(1, Math.min(8, channels));
        this.step = (double) this.inRate / this.outRate;
        reset();
    }

    public void reset() {
        phase = 0.0;
        for (double[] ch : history) {
            ch[0] = ch[1] = ch[2] = ch[3] = 0.0;
        }
    }

    public int estimateMaxOutFrames(int inFrames) {
        if (inRate == outRate) return inFrames;
        return (int) Math.ceil(inFrames / step) + 8;
    }

    /**
     * Resamples {@code inFrames} from {@code in} into {@code out}. Returns actual output frames produced.
     */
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

        // Prepend 4-sample history for seamless buffer boundaries
        for (int h = 0; h < 4; h++) {
            int base = h * channels;
            for (int c = 0; c < channels; c++) {
                padded[base + c] = history[c][h];
            }
        }
        System.arraycopy(in, 0, padded, 4 * channels, inFrames * channels);

        // Save tail for next buffer
        int tailStart = (totalIn - 4) * channels;
        for (int h = 0; h < 4; h++) {
            int base = tailStart + h * channels;
            for (int c = 0; c < channels; c++) {
                history[c][h] = padded[base + c];
            }
        }

        // Interpolate frames with phase in [1 .. totalIn - 3]
        int outFrames = 0;
        double limit = inFrames + 1.0;
        while (phase < limit) {
            double idx = phase + 1.0; // offset by 1 inside [0..totalIn-1]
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

                // Catmull-Rom spline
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

    /**
     * Checks whether the current audio path supports {@code sampleRate}.
     */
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

        if (ctx != null) {
            Set<Integer> hwRates = queryActiveDeviceRates(ctx);
            if (!hwRates.isEmpty() && !hwRates.contains(sampleRate)) {
                // High rates (>48kHz) should only be advertised if the active DAC/output reports them
                if (sampleRate > 48000) return false;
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
        Set<Integer> out = new LinkedHashSet<>();
        if (ctx == null) return out;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return out;
            AudioDeviceInfo best = pickActiveOutput(am.getDevices(AudioManager.GET_DEVICES_OUTPUTS));
            if (best != null) {
                int[] rates = best.getSampleRates();
                if (rates != null) {
                    for (int r : rates) {
                        if (r > 0) out.add(r);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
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
