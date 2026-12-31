package org.ungoogled.ui;

import android.os.SystemClock;

/**
 * The alerts of our Waze: three beeps when a camera gets near and again at 500 m, then, over the limit, a beep every
 * 3 seconds, every 2 from 500 m, every second from 200 m, until the driver slows down or has passed it.
 */
final class OverLimit {
    private static final long ROAD_MS = 60_000L;
    private static long beepAt, roadAt;
    private static int road;
    /** The camera to beep for once more at 500 m, whatever the speed. */
    private static String again = "";
    /** When the camera of an alert without a route was last seen in front: that alert lives on from there. */
    static volatile long aheadAt;
    /** Beeps asked for since the start: the tests count them, the sounds themselves play later, one after the other. */
    static int beeps;

    private OverLimit() {
    }

    /** From the navigation speedometer: the road's limit, for a camera that has none of its own. */
    static void road(int limit, boolean kmh) {
        road = limit <= 0 ? 0 : kmh ? limit : (int) Math.round(limit * 1.60934);
        roadAt = SystemClock.elapsedRealtime();
    }

    /** The first beeps have just sounded: the next one waits for their end. */
    static void started(MobileSpeedCameras.MobileCamera cam, double metres, boolean loud) {
        beeps++;
        again = metres > 650 ? cam.id : "";
        beepAt = SystemClock.elapsedRealtime() + 700;
        Loud.first(cam, metres, loud);
    }

    /** In km/h, 0 if not known: the camera's, or the road's. */
    static int limit(MobileSpeedCameras.MobileCamera cam) {
        return cam.speedLimitKmh > 0 ? cam.speedLimitKmh : SystemClock.elapsedRealtime() - roadAt < ROAD_MS ? road : 0;
    }

    /** On each position while a camera is ahead. {@code loud}: without a route, navigation's mute does not count. */
    static void tick(MobileSpeedCameras.MobileCamera cam, double metres, float speedMs, boolean loud) {
        long now = SystemClock.elapsedRealtime();
        if (Loud.talking()) return;
        if (metres <= 500 && metres > 0 && again.equals(cam.id)) {
            if (now - beepAt < 1500) return; // the one before is still sounding
            again = "";
            beepAt = now + 700;
            beeps++;
            Chime.mobileCamera(loud);
            return;
        }
        int limit = limit(cam);
        if (limit <= 0 || metres <= 0 || Math.round(speedMs * 3.6f) <= limit || now - beepAt < every(metres)) return;
        beepAt = now;
        beeps++;
        Loud.tooFast();
        int sound = MobileSpeedCameras.MOBILE_SOUND;
        // a word, or three beeps, every second would be unbearable
        if (sound == Chime.SOUND_VOICE_BLITZER || sound == Chime.SOUND_BLITZER_BEEP) Chime.beeps(1, loud);
        else Chime.mobileCamera(loud);
    }

    /** Without a route: only a camera still in front. */
    static void tickAhead(MobileSpeedCameras.MobileCamera cam, double metres, float speedMs,
                          double lat, double lng, float heading) {
        if (!Float.isNaN(heading) && MobileSpeedCameras.angleDiff(
                MobileSpeedCameras.bearingDeg(lat, lng, cam.lat, cam.lng), heading) > 90) return;
        aheadAt = SystemClock.elapsedRealtime();
        AlertCard.ahead(cam, metres);
        tick(cam, metres, speedMs, true);
    }

    /** Positions come about every second, so a little less than the round number. */
    static long every(double metres) {
        return metres > 500 ? 2900 : metres > 200 ? 1900 : 900;
    }
}
