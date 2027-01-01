package app.voidhack.extension.applemusic.effects;

import java.util.ArrayList;
import java.util.List;

/**
 * Speed (pitch following) for USB Direct, whose DAC runs at a fixed rate: resamples the PCM
 * and maps DAC frames back to song frames so the position and lyrics stay in step.
 */
public final class UsbSpeed {
    /** From DAC frame {@code out}, at song frame {@code media}, the song runs at {@code speed}. */
    private static final class Segment {
        final long out;
        final double media, speed;

        Segment(long out, double media, double speed) {
            this.out = out;
            this.media = media;
            this.speed = speed;
        }
    }

    private static final List<Segment> segments = new ArrayList<>();
    private static long produced;
    private static double phase;
    private static int[] last = new int[0];
    private static long markProduced;
    private static double markPhase;
    private static int[] markLast;
    private static int markSegments;

    /** Start of a new stream or a seek. */
    public static synchronized void reset() {
        segments.clear();
        produced = 0;
        phase = 0;
        last = new int[0];
    }

    public static synchronized byte[] process(byte[] data, int encoding, int channels) {
        return process(data, encoding, channels, FxSpeed.speed);
    }

    static synchronized byte[] process(byte[] data, int encoding, int channels, double speed) {
        markProduced = produced;
        markPhase = phase;
        markLast = last.clone();
        markSegments = segments.size();
        int width = Pcm.width(encoding);
        if (width == 0 || channels <= 0) return data;
        int stride = width * channels, frames = data.length / stride;
        Segment current = segments.isEmpty() ? null : segments.get(segments.size() - 1);
        if (current == null ? speed != 1 : current.speed != speed) {
            double media = current == null ? produced
                    : current.media + (produced - current.out) * current.speed;
            segments.add(new Segment(produced, media, speed));
        }
        // Normal speed passes the original bytes, keeping bit-perfect output.
        if (speed == 1 || frames == 0) {
            produced += frames;
            phase = 0;
            last = new int[0];
            return data;
        }
        boolean floating = encoding == 4;
        boolean carried = last.length == channels;
        // Position in this buffer; -1 is the last frame of the previous one.
        double at = carried ? phase - 1 : 0;
        int count = (int) Math.max(0, Math.ceil((frames - 1 - at) / speed));
        byte[] result = new byte[count * stride];
        for (int i = 0; i < count; i++) {
            double position = at + i * speed;
            int left = (int) Math.floor(position);
            double part = position - left;
            for (int c = 0; c < channels; c++) {
                int a = left < 0 ? last[c] : Pcm.read(data, left * stride + c * width, width);
                int b = Pcm.read(data, Math.min(frames - 1, left + 1) * stride + c * width, width);
                int bits;
                if (floating) {
                    float x = Float.intBitsToFloat(a), y = Float.intBitsToFloat(b);
                    bits = Float.floatToIntBits((float) (x + (y - x) * part));
                } else {
                    bits = (int) Math.round(a + ((double) b - a) * part);
                }
                int to = i * stride + c * width;
                Pcm.write(result, to, width, bits);
            }
        }
        // Where the next output falls, counted from this buffer's last frame.
        phase = at + count * speed - (frames - 1);
        last = new int[channels];
        for (int c = 0; c < channels; c++) last[c] = Pcm.read(data, (frames - 1) * stride + c * width, width);
        produced += count;
        return result;
    }

    /** Undoes the last {@link #process} when the engine could not take its output. */
    public static synchronized void rewind() {
        produced = markProduced;
        phase = markPhase;
        last = markLast;
        while (segments.size() > markSegments) segments.remove(segments.size() - 1);
    }

    /** Song frames covered once the DAC has played {@code played} frames. */
    public static synchronized long mediaFrames(long played) {
        for (int i = segments.size() - 1; i >= 0; i--) {
            Segment segment = segments.get(i);
            if (played >= segment.out) return Math.round(segment.media + (played - segment.out) * segment.speed);
        }
        return played;
    }
}
