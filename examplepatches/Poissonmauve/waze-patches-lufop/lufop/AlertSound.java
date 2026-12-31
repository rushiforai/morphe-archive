package io.github.forsigh.waze.extension.audioapps.radars;

import android.media.ToneGenerator;
import android.os.SystemClock;
import android.util.Log;

import io.github.forsigh.waze.extension.audioapps.drive.DriveConfig;
import io.github.forsigh.waze.extension.audioapps.drive.Sound;

/** When and how the alerts beep. Called from the lines apply.py changes. */
public final class AlertSound {
    private static final int NEAR = 500;
    private static final int RATE = 24000; // Sound.SAMPLE_RATE
    private static long beepAt, playedAt;
    /** Three beeps have sounded close to the camera, or shortly before, or the driver is being beeped at anyway. */
    private static boolean reminded;

    private AlertSound() {
    }

    /**
     * On each position with a camera ahead: three beeps when it comes up, three again close to it, and over the limit
     * one beep after another until the driver slows down or has passed it.
     */
    static void onFix(int[] cam, int distance, int kmh, boolean fresh) {
        long now = SystemClock.elapsedRealtime();
        boolean over = cam[2] > 0 && kmh > cam[2] && distance > 0;
        if (fresh) reminded = distance < NEAR + 150;
        boolean remind = distance <= NEAR && !reminded && !over && DriveConfig.on("drv_cam_always");
        int beeps = fresh || remind ? 3 : over && now - beepAt >= every(distance) ? 1 : 0;
        if (beeps == 0) return;
        beepAt = now;
        if (distance <= NEAR) reminded = true;
        if (!fresh) Log.v("ForsighRadars", (remind ? "reminder" : "overspeed") + ": dist=" + distance + "m limit=" + cam[2]
                + " speedKmh=" + kmh);
        if (!DriveConfig.on(DriveConfig.CAM_BEEP)) return; // the driver turned camera beeps off
        for (int i = 0; i < beeps; i++) Sound.tone(Sound.CAMERA, ToneGenerator.TONE_PROP_BEEP2, 320); // one after the other
    }

    /** Over the limit, a beep this often: faster and faster. Positions come about every second. */
    static long every(int metres) {
        return metres > 500 ? 2900 : metres > 200 ? 1900 : 900;
    }

    /** A Bluetooth headset at rest swallows the start of a sound: 0.4 s of a hiss nobody hears goes first. */
    public static short[] wake(short[] beep) {
        long now = SystemClock.elapsedRealtime();
        boolean rested = playedAt == 0 || now - playedAt > 6000;
        playedAt = now;
        if (!rested) return beep;
        int lead = RATE * 2 / 5;
        short[] out = new short[lead + beep.length];
        for (int i = 0; i < lead; i++) out[i] = (short) (Math.random() * 64 - 32); // about -60 dB
        System.arraycopy(beep, 0, out, lead, beep.length);
        return out;
    }
}
