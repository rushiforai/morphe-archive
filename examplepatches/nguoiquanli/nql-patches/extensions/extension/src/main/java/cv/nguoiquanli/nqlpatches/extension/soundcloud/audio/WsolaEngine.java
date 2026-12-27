package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

public final class WsolaEngine {

    private static final int ENCODING_PCM_FLOAT = 4;
    private static final ByteBuffer EMPTY_BUFFER =
            ByteBuffer.allocateDirect(0).order(ByteOrder.nativeOrder());

    private int sampleRate;
    private int channels;
    private boolean isFloat;
    private int bytesPerFrame;

    private volatile float speed = 1.0f;
    private volatile float pitch = 1.0f;
    private float curSpeed = 1.0f;
    private float curPitch = 1.0f;
    private volatile boolean activeInSession;

    private int overlapFrames;
    private int seqFrames;
    private int stepOut;
    private int seekRange;
    private int halfSeek;
    private int coarseStep = 4;
    private float[] hann;
    private float[] prevTail;
    private boolean tailPrimed;
    private double skipAcc;

    private float[] inBuf = new float[0];
    private int inFrames;

    private float[] resInBuf = new float[0];
    private int resInFrames;
    private double resPos;

    private float[] outBuf = new float[0];
    private int outFrames;
    private ByteBuffer directOut = EMPTY_BUFFER;

    private boolean inputEnded;
    private boolean eosFlushed;
    private long inputBytes;
    private long outputBytes;

    public void configure(int sampleRate, int channelCount, int encoding) {
        this.sampleRate = Math.max(8000, sampleRate);
        this.channels = Math.max(1, channelCount);
        this.isFloat = (encoding == ENCODING_PCM_FLOAT);
        this.bytesPerFrame = this.channels * (this.isFloat ? 4 : 2);

        this.overlapFrames = Math.max(64, (this.sampleRate * 10) / 1000);
        this.seqFrames = Math.max(overlapFrames * 3, (this.sampleRate * 44) / 1000);
        this.stepOut = seqFrames - overlapFrames;
        this.seekRange = Math.max(32, (this.sampleRate * 14) / 1000);
        this.halfSeek = seekRange / 2;
        this.coarseStep = Math.max(4, this.sampleRate / 12000);

        this.hann = new float[overlapFrames];
        for (int i = 0; i < overlapFrames; i++) {
            hann[i] = 0.5f * (1.0f - (float) Math.cos(Math.PI * (i + 0.5) / overlapFrames));
        }

        this.prevTail = new float[overlapFrames * this.channels];
        int cap = Math.max(16384, seqFrames * 4) * this.channels;
        if (inBuf.length < cap) inBuf = new float[cap];
        if (resInBuf.length < cap) resInBuf = new float[cap];
        if (outBuf.length < cap) outBuf = new float[cap];
        flush();
    }

    public void setSpeed(float speed) {
        this.speed = Math.max(0.25f, Math.min(4.0f, speed));
    }

    public void setPitch(float pitch) {
        this.pitch = Math.max(0.25f, Math.min(4.0f, pitch));
    }

    private boolean hasNonUnityParams() {
        return Math.abs(speed - 1.0f) >= 0.001f || Math.abs(pitch - 1.0f) >= 0.001f;
    }

    public boolean shouldHandle() {
        return activeInSession || hasNonUnityParams();
    }

    public void flush() {
        // Snap immediately so playback never drifts from 1.0x on start/seek.
        curSpeed = speed;
        curPitch = pitch;
        activeInSession = hasNonUnityParams();
        inFrames = 0;
        resInFrames = 0;
        outFrames = 0;
        resPos = 0.0;
        skipAcc = 0.0;
        tailPrimed = false;
        inputEnded = false;
        eosFlushed = false;
        inputBytes = 0L;
        outputBytes = 0L;
        if (prevTail != null) {
            Arrays.fill(prevTail, 0f);
        }
    }

    public void reset() {
        speed = 1.0f;
        pitch = 1.0f;
        curSpeed = 1.0f;
        curPitch = 1.0f;
        activeInSession = false;
        flush();
    }

    /** Standalone offline float processing for AudioExportEngine. Returns output frames written to {@code dst}. */
    int processOfflineDouble(double[] srcInterleaved, int srcFrames, double[] dstOut) {
        if (srcFrames <= 0) return 0;
        ensureInCapacity(srcFrames);
        int start = inFrames * channels;
        int totalSamples = srcFrames * channels;
        for (int i = 0; i < totalSamples; i++) {
            inBuf[start + i] = (float) srcInterleaved[i];
        }
        inFrames += srcFrames;
        curSpeed = speed;
        curPitch = pitch;
        processPipeline();
        int n = outFrames;
        int nSamples = n * channels;
        if (n > 0 && dstOut.length >= nSamples) {
            for (int i = 0; i < nSamples; i++) {
                dstOut[i] = outBuf[i];
            }
            outFrames = 0;
        }
        return n;
    }

    int drainOfflineDouble(double[] dstOut) {
        queueEndOfStream();
        int n = Math.min(outFrames, dstOut.length / channels);
        int nSamples = n * channels;
        for (int i = 0; i < nSamples; i++) {
            dstOut[i] = outBuf[i];
        }
        if (n < outFrames) {
            int rem = (outFrames - n) * channels;
            System.arraycopy(outBuf, nSamples, outBuf, 0, rem);
            outFrames -= n;
        } else {
            outFrames = 0;
        }
        return n;
    }

    int estimateMaxOfflineOutFrames(int srcFrames) {
        double tempo = Math.max(0.25, (double) speed);
        return outFrames + (int) Math.ceil((inFrames + srcFrames) / tempo) + seqFrames * 2 + 128;
    }

    public void queueInput(ByteBuffer input) {
        if (input == null || !input.hasRemaining() || bytesPerFrame <= 0) return;
        input.order(ByteOrder.nativeOrder());
        int bytes = input.remaining();
        int frames = bytes / bytesPerFrame;
        if (frames <= 0) return;

        activeInSession = true;
        inputBytes += (long) frames * bytesPerFrame;
        ensureInCapacity(frames);
        int start = inFrames * channels;
        int totalSamples = frames * channels;

        if (isFloat) {
            for (int i = 0; i < totalSamples; i++) {
                inBuf[start + i] = input.getFloat();
            }
        } else {
            for (int i = 0; i < totalSamples; i++) {
                inBuf[start + i] = input.getShort() / 32768.0f;
            }
        }
        inFrames += frames;
        curSpeed = speed;
        curPitch = pitch;
        processPipeline();
    }

    public void queueEndOfStream() {
        if (inputEnded) return;
        inputEnded = true;
        if (!eosFlushed) {
            eosFlushed = true;
            float p = curPitch;
            if (tailPrimed) {
                if (Math.abs(p - 1.0f) < 0.005f) {
                    appendOut(prevTail, 0, overlapFrames);
                } else {
                    appendResIn(prevTail, 0, overlapFrames);
                }
                tailPrimed = false;
            }
            if (inFrames > 0) {
                if (Math.abs(p - 1.0f) < 0.005f) {
                    appendOut(inBuf, 0, inFrames);
                } else {
                    appendResIn(inBuf, 0, inFrames);
                }
                inFrames = 0;
            }
            if (Math.abs(p - 1.0f) >= 0.005f && resInFrames > 0) {
                resampleCubic(p);
            }
        }
    }

    public ByteBuffer getOutput() {
        if (outFrames <= 0) return EMPTY_BUFFER;
        int totalSamples = outFrames * channels;
        int byteCount = outFrames * bytesPerFrame;
        if (directOut.capacity() < byteCount) {
            directOut = ByteBuffer.allocateDirect(byteCount).order(ByteOrder.nativeOrder());
        } else {
            directOut.clear();
        }
        if (isFloat) {
            for (int i = 0; i < totalSamples; i++) {
                float v = outBuf[i];
                if (v > 1.0f) v = 1.0f;
                else if (v < -1.0f) v = -1.0f;
                directOut.putFloat(v);
            }
        } else {
            for (int i = 0; i < totalSamples; i++) {
                int s = Math.round(outBuf[i] * 32768.0f);
                if (s > 32767) s = 32767;
                else if (s < -32768) s = -32768;
                directOut.putShort((short) s);
            }
        }
        directOut.flip();
        outFrames = 0;
        outputBytes += byteCount;
        return directOut;
    }

    public boolean isEnded() {
        return inputEnded && outFrames == 0;
    }

    public long getMediaDuration(long playoutDuration) {
        if (outputBytes >= 1024L) {
            long processedIn = inputBytes - ((long) inFrames * bytesPerFrame);
            if (processedIn > 0L) {
                return scaleLargeTimestamp(playoutDuration, processedIn, outputBytes);
            }
        }
        return Math.round((double) speed * playoutDuration);
    }

    private void processPipeline() {
        final float s = curSpeed;
        final float p = curPitch;
        if (Math.abs(s - p) < 0.005f) {
            if (tailPrimed) {
                appendResIn(prevTail, 0, overlapFrames);
                tailPrimed = false;
            }
            if (inFrames > 0) {
                appendResIn(inBuf, 0, inFrames);
                inFrames = 0;
                resampleCubic(p);
            }
            return;
        }

        final double tempo = (double) s / (double) p;
        final boolean directToOut = Math.abs(p - 1.0f) < 0.005f;
        final double nominalSkip = (double) stepOut * tempo;
        final int minReq = Math.max(seekRange + seqFrames, (int) Math.ceil(nominalSkip) + 2);

        while (inFrames >= minReq) {
            if (!tailPrimed) {
                if (directToOut) appendOut(inBuf, 0, stepOut);
                else appendResIn(inBuf, 0, stepOut);
                System.arraycopy(inBuf, stepOut * channels, prevTail, 0, overlapFrames * channels);
                tailPrimed = true;
                skipAcc += nominalSkip - halfSeek;
            } else {
                int bestOff = findBestOverlapOffset();
                int bestBase = bestOff * channels;

                if (directToOut) {
                    writeCrossfadeToOut(bestBase);
                    int mid = stepOut - overlapFrames;
                    if (mid > 0) appendOut(inBuf, bestBase + overlapFrames * channels, mid);
                } else {
                    writeCrossfadeToResIn(bestBase);
                    int mid = stepOut - overlapFrames;
                    if (mid > 0) appendResIn(inBuf, bestBase + overlapFrames * channels, mid);
                }
                System.arraycopy(inBuf, bestBase + stepOut * channels, prevTail, 0, overlapFrames * channels);
                skipAcc += nominalSkip;
            }

            int skip = (int) Math.floor(skipAcc);
            if (skip > 0) {
                skipAcc -= skip;
                consumeIn(skip);
            }
        }

        if (!directToOut && resInFrames >= 4) {
            resampleCubic(p);
        }
    }

    private int findBestOverlapOffset() {
        int ch = channels;
        int ov = overlapFrames;
        int step = coarseStep;

        int bestOff = halfSeek;
        double bestScore = -Double.MAX_VALUE;
        for (int off = 0; off <= seekRange; off += step) {
            double cross = 0.0;
            double energy = 1e-9;
            for (int f = 0; f < ov; f += 2) {
                int ti = f * ch;
                int bi = (off + f) * ch;
                for (int c = 0; c < ch; c++) {
                    float a = prevTail[ti + c];
                    float b = inBuf[bi + c];
                    cross += a * b;
                    energy += b * b;
                }
            }
            double score = cross >= 0.0 ? (cross * cross) / energy : -((cross * cross) / energy);
            if (score > bestScore) {
                bestScore = score;
                bestOff = off;
            }
        }

        int start = Math.max(0, bestOff - step);
        int end = Math.min(seekRange, bestOff + step);
        bestScore = -Double.MAX_VALUE;
        for (int off = start; off <= end; off++) {
            double cross = 0.0;
            double energy = 1e-9;
            int base = off * ch;
            int total = ov * ch;
            for (int i = 0; i < total; i++) {
                float a = prevTail[i];
                float b = inBuf[base + i];
                cross += a * b;
                energy += b * b;
            }
            double score = cross >= 0.0 ? (cross * cross) / energy : -((cross * cross) / energy);
            if (score > bestScore) {
                bestScore = score;
                bestOff = off;
            }
        }
        return bestOff;
    }

    private void writeCrossfadeToOut(int bestBase) {
        ensureOutCapacity(overlapFrames);
        int ch = channels;
        int outPos = outFrames * ch;
        for (int f = 0; f < overlapFrames; f++) {
            float w = hann[f];
            float inv = 1.0f - w;
            int ti = f * ch;
            int bi = bestBase + ti;
            int oi = outPos + ti;
            for (int c = 0; c < ch; c++) {
                outBuf[oi + c] = prevTail[ti + c] * inv + inBuf[bi + c] * w;
            }
        }
        outFrames += overlapFrames;
    }

    private void writeCrossfadeToResIn(int bestBase) {
        ensureResInCapacity(overlapFrames);
        int ch = channels;
        int pos = resInFrames * ch;
        for (int f = 0; f < overlapFrames; f++) {
            float w = hann[f];
            float inv = 1.0f - w;
            int ti = f * ch;
            int bi = bestBase + ti;
            int ri = pos + ti;
            for (int c = 0; c < ch; c++) {
                resInBuf[ri + c] = prevTail[ti + c] * inv + inBuf[bi + c] * w;
            }
        }
        resInFrames += overlapFrames;
    }

    private void resampleCubic(double rate) {
        if (resInFrames < 4) return;
        int ch = channels;
        double pos = resPos;
        int maxIdx = resInFrames - 3;

        while (pos < maxIdx) {
            int i1 = (int) Math.floor(pos);
            float t = (float) (pos - i1);
            int i0 = Math.max(0, i1 - 1);
            int i2 = i1 + 1;
            int i3 = i1 + 2;

            ensureOutCapacity(1);
            int oi = outFrames * ch;
            for (int c = 0; c < ch; c++) {
                float y0 = resInBuf[i0 * ch + c];
                float y1 = resInBuf[i1 * ch + c];
                float y2 = resInBuf[i2 * ch + c];
                float y3 = resInBuf[i3 * ch + c];
                float a0 = -0.5f * y0 + 1.5f * y1 - 1.5f * y2 + 0.5f * y3;
                float a1 = y0 - 2.5f * y1 + 2.0f * y2 - 0.5f * y3;
                float a2 = -0.5f * y0 + 0.5f * y2;
                float a3 = y1;
                outBuf[oi + c] = ((a0 * t + a1) * t + a2) * t + a3;
            }
            outFrames++;
            pos += rate;
        }

        int consumed = Math.max(0, (int) Math.floor(pos) - 1);
        if (consumed > 0 && consumed <= resInFrames) {
            int rem = resInFrames - consumed;
            if (rem > 0) {
                System.arraycopy(resInBuf, consumed * ch, resInBuf, 0, rem * ch);
            }
            resInFrames = rem;
            pos -= consumed;
        }
        resPos = pos;
    }

    private void consumeIn(int frames) {
        int drop = Math.min(frames, inFrames);
        int rem = inFrames - drop;
        if (rem > 0) {
            System.arraycopy(inBuf, drop * channels, inBuf, 0, rem * channels);
        }
        inFrames = rem;
    }

    private void appendOut(float[] src, int srcFloatOffset, int frames) {
        if (frames <= 0) return;
        ensureOutCapacity(frames);
        System.arraycopy(src, srcFloatOffset, outBuf, outFrames * channels, frames * channels);
        outFrames += frames;
    }

    private void appendResIn(float[] src, int srcFloatOffset, int frames) {
        if (frames <= 0) return;
        ensureResInCapacity(frames);
        System.arraycopy(src, srcFloatOffset, resInBuf, resInFrames * channels, frames * channels);
        resInFrames += frames;
    }

    private void ensureInCapacity(int addFrames) {
        int needed = (inFrames + addFrames) * channels;
        if (inBuf.length < needed) inBuf = Arrays.copyOf(inBuf, Math.max(needed, inBuf.length * 2));
    }

    private void ensureResInCapacity(int addFrames) {
        int needed = (resInFrames + addFrames) * channels;
        if (resInBuf.length < needed) resInBuf = Arrays.copyOf(resInBuf, Math.max(needed, resInBuf.length * 2));
    }

    private void ensureOutCapacity(int addFrames) {
        int needed = (outFrames + addFrames) * channels;
        if (outBuf.length < needed) outBuf = Arrays.copyOf(outBuf, Math.max(needed, outBuf.length * 2));
    }

    private static long scaleLargeTimestamp(long value, long mul, long div) {
        if (div <= 0L) return value;
        if (mul == div) return value;
        double factor = (double) mul / (double) div;
        return Math.round(value * factor);
    }
}
