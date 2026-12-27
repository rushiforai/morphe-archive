package tw.maps;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioPlaybackConfiguration;
import android.media.AudioTrack;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;


/**
 * A tone when one of Taiwan's fixed speed cameras is ahead, and another before technology enforcement
 * (科技執法: red lights, right of way, lanes and so on), while Maps guides a car or a motorcycle.
 * Each is off unless switched on in Pamogug.
 *
 * Called by Maps where its NavigationModeController starts and stops a session, and from its
 * NavigationService. That service also runs for the plain map on Android Auto, so on its own it does not
 * mean guidance; but it ends whatever else goes wrong, and with it the use of GPS here.
 *
 * Everything runs on a thread of its own that lives as long as guidance does. Nothing thrown here may
 * reach Maps. The chime and the reading of heading and speed from a fix are taken over, reworked, from
 * Chime and SpeedCameras of Ungoogled Maps / Dutch App Patches (GPLv3).
 */
public final class SpeedCameraAlerts {
    static final String TAG = "PamogugCameras";
    /** The download address given for the CSV on https://data.gov.tw/dataset/7320. */
    private static final String ADDRESS = "https://opdadm.moi.gov.tw/api/v1/no-auth/resource/api/dataset/"
            + "EA5E6FCD-B82D-43B7-A5CF-E9893253187E/resource/21991469-E22B-4D8B-82FB-D5DAD849F024/download";
    static final String SOURCE = "資料來源：內政部警政署「測速執法設置點」 https://data.gov.tw/dataset/7320\n"
            + "依政府資料開放授權條款第1版使用 https://data.gov.tw/license\n";
    private static final String PREFS = "tw_speed_cameras", NEXT_CHECK = "next_check";
    private static final long DAY = 24 * 60 * 60_000L, WEEK = 7 * DAY;
    private static final int MIN_BYTES = 50_000, MAX_BYTES = 2_000_000, TIMEOUT_MS = 15_000;

    private static Context service;
    private static boolean guiding;
    private static Run run;

    /** Kept between runs: a new route is a new session, and must not repeat the last camera. */
    static final SpeedCameraAlerter alerter = new SpeedCameraAlerter();
    private static final Speeding speeding = new Speeding();

    private SpeedCameraAlerts() {}

    // ---- called by Maps ------------------------------------------------------------------

    /** A screen is about to open. Reading the points takes a moment, so it is best done before the first route. */
    public static void opened(Context screen) {
        try {
            Context app = screen.getApplicationContext();
            // Not there yet for the very first one of some devices.
            if (app == null) return;
            Thread thread = new Thread(() -> {
                try {
                    if (ManagerSettings.speedCameras(app) || ManagerSettings.techEnforcement(app)) PointsStore.opened(app);
                } catch (Throwable t) {
                    Log.w(TAG, "points not read ahead", t);
                }
            }, TAG + "Opened");
            thread.setDaemon(true);
            thread.start();
        } catch (Throwable t) {
            Log.w(TAG, "points not read ahead", t);
        }
    }

    /** A session started, after the one before was stopped. Both are enums whose names Maps keeps. */
    public static void sessionStarted(Object mode, Object travel) {
        String by = name(travel);
        update(() -> guiding = "GUIDED_NAV".equals(name(mode)) && ("DRIVE".equals(by) || "TWO_WHEELER".equals(by)));
    }

    public static void sessionStopped() {
        update(() -> guiding = false);
    }

    public static void serviceCreated(Context navigationService) {
        update(() -> service = navigationService);
    }

    public static void serviceDestroyed(Context navigationService) {
        // Its successor may have been created already.
        update(() -> { if (service == navigationService) service = null; });
    }

    /** Not toString(), which one of them overrides. */
    private static String name(Object value) {
        return value instanceof Enum ? ((Enum<?>) value).name() : "";
    }

    private static synchronized void update(Runnable change) {
        try {
            change.run();
            boolean want = guiding && service != null;
            if (want == (run != null)) return;
            if (want) {
                run = new Run(service.getApplicationContext());
            } else {
                Run ending = run;
                run = null;
                ending.end();
                PointsStore.ended();
            }
        } catch (Throwable t) {
            Log.w(TAG, "guidance start or stop", t);
        }
    }

    static synchronized boolean running() { return run != null; }

    /** A camera or the end of an average speed zone has been passed. Both at about the same time are one. */
    static synchronized void passed() {
        if (run != null) run.passed(SystemClock.elapsedRealtime());
    }

    /** An average speed zone begins, or guidance has begun in one. */
    static synchronized void zoneEntered() {
        if (run != null) run.tell(SpeedCameraAlerter.Sound.ENTERED, SystemClock.elapsedRealtime());
    }

    /** Going [speed] m/s where the [limit] of the camera or zone [at] applies; 0 for none. About once a second. */
    static void speeding(long at, int limit, double speed) {
        speeding.update(at, limit, speed, SystemClock.elapsedRealtime());
        synchronized (SpeedCameraAlerts.class) {
            if (run != null) run.speeding();
        }
    }

    // ---- one stretch of guidance -----------------------------------------------------------

    /** To be heard at once if at all: where the car is at [since]. */
    private static final class Told {
        final SpeedCameraAlerter.Sound sound;
        final long since;

        Told(SpeedCameraAlerter.Sound sound, long since) {
            this.sound = sound; this.since = since;
        }
    }

    private static final class Run implements LocationListener {
        private final Context app;
        private final HandlerThread thread = new HandlerThread(TAG);
        private final Handler handler;
        private volatile boolean ended;
        private LocationManager listening;
        private Location previous;
        private long passedAt;
        /** One after the other, the first being the one that sounds or waits. */
        private final Queue<Told> telling = new ConcurrentLinkedQueue<>();

        Run(Context app) {
            this.app = app;
            thread.start();
            handler = new Handler(thread.getLooper());
            handler.post(() -> begin(true));
        }

        void end() {
            ended = true;
            handler.post(() -> {
                try {
                    if (listening != null) listening.removeUpdates(this);
                } catch (Throwable t) {
                    Log.w(TAG, "could not stop location", t);
                }
                handler.removeCallbacksAndMessages(null);
                tooFast.run();
                thread.quitSafely();
            });
        }

        void passed(long now) {
            if (!apart(passedAt, now)) return;
            passedAt = now;
            tell(SpeedCameraAlerter.Sound.PASSED, now);
        }

        void tell(SpeedCameraAlerter.Sound sound, long now) {
            telling.add(new Told(sound, now));
            handler.post(this::tellNext);
        }

        /** Once nobody speaks, or not at all: a little later it says nothing any more. */
        private void tellNext() {
            Told next = telling.peek();
            if (ended || next == null) return;
            try {
                if (SystemClock.elapsedRealtime() - next.since <= TELL_WAIT_MS) {
                    if (speaking(app)) {
                        handler.postDelayed(this::tellNext, 200);
                        return;
                    }
                    play(app, next.sound);
                }
            } catch (Throwable t) {
                Log.w(TAG, next.sound + " not sounded", t);
            }
            telling.poll();
        }

        /** Sounds the tone again and again for as long as it is to, on this thread, and lets others have it in between. */
        private final Runnable tooFast = new Runnable() {
            private AudioFocusRequest focus;

            @Override public void run() {
                try {
                    boolean sounds = !ended && speeding.sounds(ManagerSettings.speedingSound(app), SystemClock.elapsedRealtime());
                    AudioManager audio = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
                    if (!sounds) {
                        if (focus != null) audio.abandonAudioFocusRequest(focus);
                        focus = null;
                        return;
                    }
                    if (!telling.isEmpty() || speaking(app)) {
                        // Directions first, and where the car is.
                        handler.removeCallbacks(this);
                        handler.postDelayed(this, 200);
                        return;
                    }
                    if (focus == null) {
                        // Held throughout, or music would go up and down with every tone.
                        focus = focus();
                        audio.requestAudioFocus(focus);
                        Log.i(TAG, "speeding");
                    }
                    sound(SpeedCameraAlerter.Sound.TOO_FAST);
                    handler.removeCallbacks(this);
                    handler.post(this);
                } catch (Throwable t) {
                    Log.w(TAG, "speeding not sounded", t);
                }
            }
        };

        void speeding() {
            handler.removeCallbacks(tooFast);
            handler.post(tooFast);
        }

        @SuppressLint("MissingPermission")
        private void begin(boolean first) {
            if (ended) return;
            try {
                boolean cameras = ManagerSettings.speedCameras(app);
                if (!cameras && !ManagerSettings.techEnforcement(app)) {
                    // The manager may still have been starting when it was first asked.
                    if (first) handler.postDelayed(() -> begin(false), 5000);
                    return;
                }
                if (app.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    Log.i(TAG, "no precise location");
                    return;
                }
                LocationManager manager = (LocationManager) app.getSystemService(Context.LOCATION_SERVICE);
                listening = manager;
                manager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 0, this, thread.getLooper());
                Log.i(TAG, "watching");
                handler.postDelayed(() -> {
                    PointsStore.start(app);
                    PointsStore.ask(app);
                    if (cameras) refresh(app);
                }, 30_000);
            } catch (Throwable t) {
                Log.w(TAG, "not started", t);
            }
        }

        @Override
        public void onLocationChanged(Location fix) {
            if (ended) return;
            try {
                boolean speedCameras = ManagerSettings.speedCameras(app), enforcement = ManagerSettings.techEnforcement(app);
                if (!speedCameras && !enforcement) {
                    listening.removeUpdates(this);
                    return;
                }
                Points all = PointsStore.get(app);
                SpeedCameraData cameras = speedCameras ? listed(all, false) : null, points = enforcement ? listed(all, true) : null;
                // Perhaps they are only still being read: the next position asks again.
                if (cameras == null && points == null) return;
                if (fix.hasAccuracy() && fix.getAccuracy() > 50) return;
                double speed = fix.hasSpeed() ? fix.getSpeed() : 0;
                boolean bearing = fix.hasBearing() && speed >= 2
                        && (!fix.hasBearingAccuracy() || fix.getBearingAccuracyDegrees() <= 20);
                double heading = bearing ? fix.getBearing() : Double.NaN;
                // Some receivers report neither: then from the last fix that is 8 m or more away.
                double moved = previous == null ? 0 : previous.distanceTo(fix);
                if (moved >= 8) {
                    double seconds = (fix.getElapsedRealtimeNanos() - previous.getElapsedRealtimeNanos()) / 1e9;
                    if (speed < 0.5 && seconds > 0) speed = moved / seconds;
                    if (Double.isNaN(heading) && seconds < 10) heading = previous.bearingTo(fix);
                }
                if (previous == null || moved >= 8) previous = fix;
                SpeedCameraAlerter.Sound sound = alerter.at(cameras, points, fix.getLatitude(), fix.getLongitude(),
                        speed, heading, fix.getElapsedRealtimeNanos() / 1_000_000);
                if (sound == SpeedCameraAlerter.Sound.TOO_FAST && (ManagerSettings.speedingSound(app) == Speeding.OFF
                        || speeding.follows(SystemClock.elapsedRealtime()))) return;
                if (sound == SpeedCameraAlerter.Sound.NONE) return;
                Log.i(TAG, "not announced by Maps: " + alerter.last);
                play(app, sound);
            } catch (Throwable t) {
                Log.w(TAG, "location", t);
            }
        }

        @Override public void onProviderEnabled(String provider) {}
        @Override public void onProviderDisabled(String provider) {}
        @Override public void onStatusChanged(String provider, int status, android.os.Bundle extras) {}
    }

    // ---- the data ------------------------------------------------------------------------

    /** The national list, or null. */
    static SpeedCameraData cameras(Context app) { return listed(PointsStore.get(app), false); }

    /** The local lists of technology enforcement, or null. */
    static SpeedCameraData tech(Context app) { return listed(PointsStore.get(app), true); }

    static SpeedCameraData listed(Points points, boolean local) {
        SpeedCameraData list = points == null ? null : local ? points.tech : points.cameras;
        return list == null || list.cameras.isEmpty() ? null : list;
    }

    /**
     * Downloads the national list once a week at most, on a thread of its own. After a failure, the next day at the
     * earliest. Only while the points have an older one: once Pamogug brings a list of this week, that is enough.
     */
    private static void refresh(Context app) {
        try {
            SharedPreferences prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            long now = System.currentTimeMillis();
            if (now - PointsStore.listAt() < WEEK || !due(prefs.getLong(NEXT_CHECK, 0), now)) return;
            // Before trying, so that nothing makes it try again and again.
            prefs.edit().putLong(NEXT_CHECK, now + DAY).apply();
            Thread thread = new Thread(() -> {
                try {
                    if (!accept(app, download())) return;
                    prefs.edit().putLong(NEXT_CHECK, System.currentTimeMillis() + WEEK).apply();
                } catch (Throwable t) {
                    Log.w(TAG, "data not refreshed: " + t);
                }
            }, TAG + "Refresh");
            thread.setDaemon(true);
            thread.start();
        } catch (Throwable t) {
            Log.w(TAG, "refresh", t);
        }
    }

    /** Also when the clock was set back, which would otherwise put it off for as long. */
    static boolean due(long next, long now) { return now >= next || next - now > WEEK; }

    private static byte[] download() throws IOException {
        HttpURLConnection http = Https.open(new URL(ADDRESS));
        try {
            http.setInstanceFollowRedirects(false);
            http.setConnectTimeout(TIMEOUT_MS);
            http.setReadTimeout(TIMEOUT_MS);
            http.setUseCaches(false);
            http.setRequestProperty("User-Agent", "Mozilla/5.0");
            if (http.getResponseCode() != 200) throw new IOException("HTTP " + http.getResponseCode());
            try (InputStream in = http.getInputStream()) {
                return Points.bytes(in, MAX_BYTES);
            }
        } finally {
            http.disconnect();
        }
    }

    /** Puts [csv] in use and keeps it, if it looks right; otherwise changes nothing. */
    static boolean accept(Context app, byte[] csv) throws IOException {
        if (csv.length < MIN_BYTES || !PointsStore.list(app, csv)) return false;
        PointsStore.write(new File(app.getFilesDir(), "tw_speed_cameras.txt"), SOURCE.getBytes(StandardCharsets.UTF_8));
        Log.i(TAG, "national list refreshed: " + csv.length + " bytes");
        return true;
    }

    // ---- the sound -----------------------------------------------------------------------

    private static final int RATE = 44100;
    private static final long TELL_WAIT_MS = 4000, PASSED_APART_MS = 2000;

    /** Whether something passed [now] is another than what was passed [before], 0 for nothing. */
    static boolean apart(long before, long now) { return before == 0 || now - before > PASSED_APART_MS; }

    /** Whether directions are being spoken, by Maps or anyone. */
    private static boolean speaking(Context app) {
        AudioManager audio = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
        for (AudioPlaybackConfiguration player : audio.getActivePlaybackConfigurations()) {
            if (player.getAudioAttributes().getUsage() == AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE) return true;
        }
        return false;
    }

    /** Plays to the end on the calling thread, as navigation guidance: the car plays it, and music gives way. */
    private static void play(Context app, SpeedCameraAlerter.Sound sound) throws InterruptedException {
        AudioManager audio = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
        AudioFocusRequest focus = focus();
        try {
            audio.requestAudioFocus(focus);
            sound(sound);
            Log.i(TAG, "sounded " + sound);
        } finally {
            audio.abandonAudioFocusRequest(focus);
        }
    }

    private static AudioAttributes guidance() {
        return new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
    }

    private static AudioFocusRequest focus() {
        return new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK).setAudioAttributes(guidance()).build();
    }

    private static void sound(SpeedCameraAlerter.Sound sound) throws InterruptedException {
        short[] pcm = tone(sound);
        AudioTrack track = null;
        try {
            track = new AudioTrack.Builder().setAudioAttributes(guidance())
                    .setAudioFormat(new AudioFormat.Builder().setSampleRate(RATE)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setBufferSizeInBytes(pcm.length * 2).setTransferMode(AudioTrack.MODE_STATIC).build();
            track.write(pcm, 0, pcm.length);
            track.play();
            Thread.sleep(pcm.length * 1000L / RATE + 100);
        } finally {
            if (track != null) track.release();
        }
    }

    static short[] tone(SpeedCameraAlerter.Sound sound) {
        switch (sound) {
            case TOO_FAST: return tone(new int[] {2093, 1568, 2093, 1568, 2093, 1568}, 100, 30);
            // Three equal low notes, where the camera's are two high ones going up.
            case ENFORCEMENT: return tone(new int[] {784, 784, 784}, 110, 70);
            // Two long notes going down to rest, where all others warn.
            case PASSED: return tone(new int[] {1319, 880}, 260, 0);
            // The same going up.
            case ENTERED: return tone(new int[] {880, 1319}, 260, 0);
            default: return tone(new int[] {1319, 1760}, 160, 40);
        }
    }

    /** Bell-like notes after a moment of silence, which a car or Bluetooth link needs to open. */
    private static short[] tone(int[] hertz, int noteMs, int gapMs) {
        int lead = RATE * 150 / 1000, note = RATE * noteMs / 1000, gap = RATE * gapMs / 1000, rise = RATE * 6 / 1000;
        short[] out = new short[lead + hertz.length * (note + gap)];
        for (int n = 0; n < hertz.length; n++) {
            double w = 2 * Math.PI * hertz[n] / RATE;
            for (int i = 0; i < note; i++) {
                double loud = Math.min(1, i / (double) rise) * Math.exp(-4.0 * i / note);
                double wave = (Math.sin(w * i) + 0.25 * Math.sin(2 * w * i)) / 1.25;
                out[lead + n * (note + gap) + i] = (short) (wave * loud * 0.7 * Short.MAX_VALUE);
            }
        }
        return out;
    }
}
