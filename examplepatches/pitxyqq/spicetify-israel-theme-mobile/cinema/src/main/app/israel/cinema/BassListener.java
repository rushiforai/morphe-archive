package app.israel.cinema;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.audiofx.Visualizer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import java.util.Arrays;
import java.util.function.Consumer;

/**
 * Listens to the phone's sound output, never the microphone, and reports bass hits. Android files
 * reading the output under the microphone permission, so without it this stays off.
 */
final class BassListener {
    static final int BARS = 24;
    private static final String TAG = "IsraelCinema";
    private static final long STEP_MS = 20;
    /** The loudest sound, in millibels below full, that as-played samples are too coarse for. */
    private static final int FAINT = -3800;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final Consumer<BassDetector.Hit> listener;
    final BassDetector detector = new BassDetector();
    /** The spectrum for the Hub's visualizer, 0..1. */
    final float[] bars = new float[BARS];
    /** Why it can't listen, or null. */
    volatile String problem;
    private volatile Thread thread;
    private volatile boolean resetAsked;

    BassListener(Consumer<BassDetector.Hit> listener) {
        this.listener = listener;
    }

    static boolean allowed(Context context) {
        return context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    boolean listening() {
        return thread != null;
    }

    void songChanged() {
        resetAsked = true;
    }

    void start() {
        if (thread != null) return;
        Thread next = new Thread(this::listen, "Israel Cinema bass");
        next.setDaemon(true);
        thread = next;
        next.start();
    }

    void stop() {
        Thread current = thread;
        thread = null;
        if (current != null) current.interrupt();
    }

    private void listen() {
        Thread self = Thread.currentThread();
        Visualizer visualizer = null;
        try {
            visualizer = new Visualizer(0); // 0 is everything the phone plays
            visualizer.setEnabled(false);
            int[] sizes = Visualizer.getCaptureSizeRange();
            int size = Math.max(sizes[0], Math.min(1024, sizes[1]));
            visualizer.setCaptureSize(size);
            // The waveform exactly as played keeps the jumps that make a beat. It shrinks with the
            // phone's volume, though, so at a very low volume the scaled waveform takes over: there a
            // kick shows as bass crowding out the rest of the sound.
            visualizer.setScalingMode(Visualizer.SCALING_MODE_AS_PLAYED);
            visualizer.setMeasurementMode(Visualizer.MEASUREMENT_MODE_PEAK_RMS);
            boolean scaled = false;
            Visualizer.MeasurementPeakRms loudness = new Visualizer.MeasurementPeakRms();
            int readings = 0;
            visualizer.setEnabled(true);
            problem = null;
            byte[] wave = new byte[size];
            Spectrum spectrum = new Spectrum(size, visualizer.getSamplingRate() / 1000.0, bars);
            StringBuilder trace = Log.isLoggable(TAG, Log.DEBUG) ? new StringBuilder() : null;
            while (thread == self) {
                long started = SystemClock.uptimeMillis();
                if (resetAsked) {
                    resetAsked = false;
                    detector.reset();
                }
                if (++readings % 25 == 0 && visualizer.getMeasurementPeakRms(loudness) == Visualizer.SUCCESS) {
                    boolean faint = loudness.mPeak > -9000 && loudness.mPeak < (scaled ? FAINT + 400 : FAINT);
                    if (faint != scaled && loudness.mPeak > -9000) {
                        scaled = faint;
                        visualizer.setScalingMode(scaled ? Visualizer.SCALING_MODE_NORMALIZED : Visualizer.SCALING_MODE_AS_PLAYED);
                        spectrum.rescale();
                    }
                }
                if (visualizer.getWaveForm(wave) == Visualizer.SUCCESS) {
                    spectrum.read(wave);
                    BassDetector.Hit hit = detector.push(started, spectrum.bass, spectrum.mid);
                    if (trace != null) trace(trace, started, spectrum.bass);
                    if (hit != null) main.post(() -> listener.accept(hit));
                }
                long left = STEP_MS - (SystemClock.uptimeMillis() - started);
                if (left > 0) Thread.sleep(left);
            }
        } catch (InterruptedException stopped) {
            // stop() was called.
        } catch (RuntimeException | UnsatisfiedLinkError e) {
            Log.w(TAG, "Can't listen to the bass", e);
            problem = "This phone won't share its sound output";
            if (thread == self) thread = null;
        } finally {
            if (visualizer != null) visualizer.release();
            Arrays.fill(bars, 0);
        }
    }

    /** For debugging: the levels heard, as "milliseconds:percent", a line for every 50 readings. */
    private static void trace(StringBuilder trace, long time, double bass) {
        trace.append(time % 100_000).append(':').append(Math.round(bass * 100)).append(' ');
        if (trace.length() < 450) return;
        Log.d(TAG, "levels " + trace);
        trace.setLength(0);
    }
}
