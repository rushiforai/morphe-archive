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
    private static boolean guiding, cruising, phone;
    private static Run run;

    /** Kept between runs: a new route is a new session, and must not repeat the last camera. */
    static final SpeedCameraAlerter alerter = new SpeedCameraAlerter();
    private static final Speeding speeding = new Speeding();
    /** The same for what is said, which goes on for longer than the tone. */
    private static final Speeding saying = new Speeding();
    /** So long after anything that was said comes the first word on that, and between two of them. */
    private static final Reminders speedings = new Reminders(3000, 7000), averages = new Reminders(10_000, 30_000);
    /** How fast it is, in km/h or NaN, and when that was known; and the limit here, or 0. */
    private static volatile double kmh = Double.NaN;
    private static volatile long kmhAt;
    /** The same from the positions themselves, which know earlier that one has set off. */
    private static volatile double driven = Double.NaN;
    private static volatile long drivenAt;
    private static volatile int limitHere;
    /** The average in the zone driven through while that is too high, or below 0; and the limit there. */
    private static volatile int averageHere = Sentences.UNKNOWN, zoneLimit;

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
        update(() -> guiding = cruising = false);
    }

    /** Whether it drives without a destination and is to be warned, about once a second. */
    static void cruising(boolean now) {
        if (now != cruising) update(() -> cruising = now);
    }

    /** The same on the phone, while its map is open. */
    static void onPhone(boolean now) { update(() -> phone = now); }

    /** Whether nothing else tells where one is: no navigation and no car. */
    static synchronized boolean phoneOnly() { return phone && !guiding && !cruising; }

    static synchronized boolean cruisingInCar() { return cruising; }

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
            // Without a destination that service need not be there.
            Context app = service != null ? service.getApplicationContext() : cruising || phone ? NativeCameraEvents.application() : null;
            boolean want = (guiding || cruising || phone) && app != null;
            if (want == (run != null)) return;
            if (want) {
                run = new Run(app);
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

    /** Whether there is a destination. */
    static synchronized boolean navigating() { return guiding; }

    /** A camera or the end of an average speed zone has been passed. Both at about the same time are one. */
    static synchronized void passed() {
        if (run != null) run.passed(Sentences.passed(NativeCameraEvents.chinese()), SystemClock.elapsedRealtime());
    }

    /** An average speed zone begins, or guidance has begun in one. */
    static synchronized void zoneEntered(int limit) {
        if (run != null) run.tell(SpeedCameraAlerter.Sound.ENTERED, Sentences.entered(limit, NativeCameraEvents.chinese()), SystemClock.elapsedRealtime());
    }

    /** One has ended, with this average or a number below 0. */
    static synchronized void zoneLeft(int average) {
        if (run != null) run.passed(Sentences.left(average, NativeCameraEvents.chinese()), SystemClock.elapsedRealtime());
    }

    /** Whether the card for a place is to stay silent because it is said here how far it is. */
    static synchronized boolean says(CameraPlace place) {
        if (run == null || !ManagerSettings.voice(run.app) || ManagerSettings.tones(run.app)) return false;
        // Without a distance there is nothing to say, so Maps' sound stays.
        if (NativeCameraUi.ahead(place.ids().get(0)) == null) return false;
        run.announce(place, tone(place), Double.NaN, Double.NaN, Double.NaN);
        return true;
    }

    /** Maps has sounded its tone for a place: with both, the sentence comes after it. */
    static synchronized void sounded(CameraPlace place) {
        if (run != null && ManagerSettings.voice(run.app) && ManagerSettings.tones(run.app)) run.announce(place, null, Double.NaN, Double.NaN, Double.NaN);
    }

    private static SpeedCameraAlerter.Sound tone(CameraPlace place) {
        return place.speed ? SpeedCameraAlerter.Sound.AHEAD : SpeedCameraAlerter.Sound.ENFORCEMENT;
    }

    /** What is said next may be, or can now. */
    static synchronized void goOn() {
        if (run != null) run.goOn();
    }

    /** The [average] in the zone driven through when it is over the [limit], and otherwise a number below 0. */
    static void average(int average, int limit) {
        zoneLimit = limit;
        averageHere = average;
    }

    /** As the speedometer shows it, or below 0 when it is not known or next to nothing. */
    private static int speed() {
        long since = SystemClock.elapsedRealtime() - Speeding.STALE_MS;
        double now = kmh >= 5 && kmhAt >= since ? kmh : drivenAt >= since ? driven : Double.NaN;
        return now >= 5 ? (int) Math.round(now) : Sentences.UNKNOWN;
    }

    /** Going [speed] m/s where the [limit] of the camera or zone [at] applies; 0 for none. About once a second. */
    static void speeding(long at, int limit, double speed) {
        long now = SystemClock.elapsedRealtime();
        speeding.update(at, limit, speed, now);
        saying.update(at, limit, speed, now);
        kmh = speed * 3.6;
        kmhAt = now;
        limitHere = limit;
        synchronized (SpeedCameraAlerts.class) {
            if (run != null) run.speeding();
        }
    }

    // ---- one stretch of guidance -----------------------------------------------------------

    /** Something that stays as it is. */
    private static final class Plain extends Announcer.Sentence {
        private final String text;

        Plain(String text) { this.text = text; }

        @Override String text(long now) { return text; }
    }

    /** That one is too fast: for as long as one is. */
    private static final class TooFast extends Announcer.Sentence {
        /** Of the camera, or 0 for the one that applies here. */
        private final int limit;

        TooFast(int limit) { this.limit = limit; }

        @Override String text(long now) {
            int speed = speed(), limit = this.limit > 0 ? this.limit : limitHere;
            return limit <= 0 || speed <= limit ? null : Sentences.speeding(speed, limit, NativeCameraEvents.chinese());
        }

        @Override boolean waits() { return true; }
    }

    private static final class TooFastOnAverage extends Announcer.Sentence {
        @Override String text(long now) {
            int average = averageHere;
            return average < 0 ? null : Sentences.average(average, zoneLimit, NativeCameraEvents.chinese());
        }

        @Override boolean waits() { return true; }
    }

    private static final class Run implements LocationListener, Announcer.Out {
        private final Handler main = new Handler(android.os.Looper.getMainLooper());
        private final Context app;
        private final HandlerThread thread = new HandlerThread(TAG);
        private final Handler handler;
        private volatile boolean ended;
        private LocationManager listening;
        private Location previous;
        private long passedAt;
        private final Announcer announcer = new Announcer(this);
        private final MapsVoice voice;
        /** The last place announced, and when: there is a card for it on the phone and another in the car. */
        private String announced = "";
        private long announcedAt;

        Run(Context app) {
            this.app = app;
            thread.start();
            handler = new Handler(thread.getLooper());
            voice = new MapsVoice(app, handler, announcer);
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
                announcer.clear();
                voice.end();
                MapsVoice.nothingNext();
                thread.quitSafely();
            });
        }

        void passed(String text, long now) {
            if (!apart(passedAt, now)) return;
            passedAt = now;
            tell(SpeedCameraAlerter.Sound.PASSED, text, now);
        }

        void tell(SpeedCameraAlerter.Sound sound, String text, long now) { tell(sound, new Plain(text), now); }

        /** The [sound], the sentence or both, as set. Without a sound there is only the sentence. */
        private void tell(SpeedCameraAlerter.Sound sound, Announcer.Sentence sentence, long now) {
            handler.post(() -> {
                boolean tones = ManagerSettings.tones(app), says = ManagerSettings.voice(app);
                if (sound == null && !says) return;
                // Whoever drives into the next zone has left the one before.
                if (says && sound == SpeedCameraAlerter.Sound.ENTERED) announcer.drop(SpeedCameraAlerter.Sound.PASSED);
                announcer.add(new Announcer.Item(sound, says ? sentence : null, tones, now));
                step.run();
            });
        }

        /** Says what is ahead; the position is for a place that is not on the route. */
        void announce(CameraPlace place, SpeedCameraAlerter.Sound sound, double lat, double lng, double heading) {
            long now = SystemClock.elapsedRealtime();
            handler.post(() -> {
                String id = place.ids().get(0);
                if (id.equals(announced) && now - announcedAt < SAME_MS) return;
                announced = id;
                announcedAt = now;
                tell(sound, new Ahead(place, lat, lng, heading), now);
            });
        }

        /** How far it is to a place, for as long as it is ahead. */
        private final class Ahead extends Announcer.Sentence {
            private final CameraPlace place;
            private final double lat, lng, heading;
            /** As far as it is, as far as it will be when the number is heard, and what has been made a sentence of. */
            private int metres, heard, taken, tries;

            Ahead(CameraPlace place, double lat, double lng, double heading) {
                this.place = place; this.lat = lat; this.lng = lng; this.heading = heading;
            }

            @Override String text(long now) {
                CameraAhead.Item item = NativeCameraUi.ahead(place.ids().get(0));
                CameraPlace is = item == null ? place : item.place;
                metres = item != null ? item.metres : previous == null || Double.isNaN(heading) ? 0
                        : (int) SpeedCameraAlerter.ahead(place.cameras.get(0), previous.getLatitude(), previous.getLongitude(), heading);
                boolean chinese = NativeCameraEvents.chinese();
                // With a route it is known on which of two roads one drives, and only what is on that is announced.
                if (metres <= 0) return null;
                heard = Sentences.heard(metres, speed() / 3.6, announcer.making);
                return Sentences.ahead(is, heard, speed(), navigating() ? "" : RoadLevels.get(app).words(is, chinese), chinese);
            }

            @Override void taken() { taken = heard; tries++; }
            @Override boolean right() { return Sentences.right(taken, Sentences.heard(metres, speed() / 3.6, 0), tries > 1); }
            @Override void heard() { if (!navigating()) NativeCameraUi.announced(place.ids().get(0), app); }
            /** Of two places close together the second comes after the sentence for the first. */
            @Override boolean lasts() { return true; }
            /** Its first words take so long. */
            @Override boolean late(long now) { return metres < Math.max(40, speed() / 3.6 * 3); }
        }

        /** Goes on with what is to be heard. */
        private final Runnable step = new Runnable() {
            @Override public void run() {
                handler.removeCallbacks(this);
                if (ended) return;
                long again;
                try {
                    again = announcer.step();
                } catch (Throwable t) {
                    Log.w(TAG, "nothing announced", t);
                    announcer.clear();
                    return;
                }
                if (again >= 0) handler.postDelayed(this, again);
            }
        };

        void goOn() { handler.post(step); }

        @Override public long now() { return SystemClock.elapsedRealtime(); }
        @Override public boolean speaking() { return SpeedCameraAlerts.speaking(app); }
        @Override public boolean voice() { return MapsVoice.on(); }
        @Override public boolean free(long ms) { return MapsVoice.free(ms); }
        @Override public void tone(SpeedCameraAlerter.Sound sound) {
            try {
                play(app, sound);
            } catch (Throwable t) {
                Log.w(TAG, sound + " not sounded", t);
            }
        }
        @Override public void make(Announcer.Item item, String text) { voice.make(item, text); }
        @Override public void say(Announcer.Item item, Announcer.Made made) { voice.say(item, made); }
        @Override public void forget(Announcer.Made made) { voice.forget(made); }
        @Override public void log(String what) { Log.i(TAG, what); }

        /** Says that one is too fast, as often as set. */
        private void remind() {
            if (ended || !ManagerSettings.voice(app)) return;
            // One is counted only when it can be said.
            if (!announcer.isEmpty()) return;
            long now = now();
            int times = ManagerSettings.speedingTimes(app);
            if (speedings.due(saying.sounds(Speeding.UNTIL_SLOWER, now), times, announcer.spoken, now)) {
                tell(ManagerSettings.tones(app) ? null : SpeedCameraAlerter.Sound.TOO_FAST, new TooFast(0), now);
            } else if (averages.due(averageHere >= 0, times, announcer.spoken, now)) {
                tell(null, new TooFastOnAverage(), now);
            }
        }

        /** Sounds the tone again and again for as long as it is to, on this thread, and lets others have it in between. */
        private final Runnable tooFast = new Runnable() {
            private AudioFocusRequest focus;

            @Override public void run() {
                try {
                    boolean sounds = !ended && ManagerSettings.tones(app) && speeding.sounds(ManagerSettings.speedingSound(app), SystemClock.elapsedRealtime());
                    AudioManager audio = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
                    if (!sounds) {
                        if (focus != null) audio.abandonAudioFocusRequest(focus);
                        focus = null;
                        return;
                    }
                    if (!announcer.isEmpty() || SpeedCameraAlerts.speaking(app)) {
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
            handler.post(this::remind);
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
                if (ManagerSettings.voice(app)) voice.prepare();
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
                // For when Maps does not say how fast it is.
                driven = speed * 3.6;
                drivenAt = SystemClock.elapsedRealtime();
                if (phoneOnly()) {
                    double lat = fix.getLatitude(), lng = fix.getLongitude(), fast = speed, towards = heading;
                    long since = fix.getElapsedRealtimeNanos() / 1_000_000;
                    main.post(() -> NativeCameraUi.cruiseOnPhone(lat, lng, fast, towards, since, app));
                }
                SpeedCameraAlerter.Sound sound = alerter.at(cameras, points, fix.getLatitude(), fix.getLongitude(),
                        speed, heading, fix.getElapsedRealtimeNanos() / 1_000_000);
                boolean tooFast = ManagerSettings.tones(app) ? ManagerSettings.speedingSound(app) != Speeding.OFF : ManagerSettings.speedingTimes(app) > 0;
                if (sound == SpeedCameraAlerter.Sound.TOO_FAST && (!tooFast || speeding.follows(SystemClock.elapsedRealtime()))) return;
                if (sound == SpeedCameraAlerter.Sound.NONE) return;
                Log.i(TAG, "not announced by Maps: " + alerter.last);
                if (!ManagerSettings.voice(app)) {
                    if (sound != SpeedCameraAlerter.Sound.TOO_FAST && !navigating()) NativeCameraUi.announced(alerter.last, app);
                    play(app, sound);
                    return;
                }
                SpeedCameraData.Camera camera = null;
                for (SpeedCameraData list : new SpeedCameraData[] {cameras, points}) {
                    if (list != null) for (SpeedCameraData.Camera c : list.near(fix.getLatitude(), fix.getLongitude())) if (c.id.equals(alerter.last)) camera = c;
                }
                if (camera == null) {
                    play(app, sound);
                } else if (sound == SpeedCameraAlerter.Sound.TOO_FAST) {
                    tell(sound, new TooFast(camera.limit), SystemClock.elapsedRealtime());
                } else {
                    CameraAhead.Item item = NativeCameraUi.ahead(camera.id);
                    announce(item != null ? item.place : new CameraPlace(0, java.util.Collections.singletonList(camera)), sound,
                            fix.getLatitude(), fix.getLongitude(), heading);
                }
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
    private static final long PASSED_APART_MS = 2000;
    /** One place is announced again only after this long. */
    private static final long SAME_MS = 120_000;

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
