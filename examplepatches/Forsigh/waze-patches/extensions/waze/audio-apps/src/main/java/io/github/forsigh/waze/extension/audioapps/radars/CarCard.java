package io.github.forsigh.waze.extension.audioapps.radars;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.SystemClock;
import android.util.Log;

import androidx.car.app.AppManager;
import androidx.car.app.CarContext;
import androidx.car.app.Session;
import androidx.car.app.model.Alert;
import androidx.car.app.model.AlertCallback;
import androidx.car.app.model.CarIcon;
import androidx.car.app.model.CarText;
import androidx.core.graphics.drawable.IconCompat;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.lifecycle.LifecycleOwner;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The radar card on Android Auto. Waze draws its car map itself and takes no extra views, so the card
 * is an Android Auto alert (the box Waze uses for its own alerts): camera type, distance left, speed
 * against limit, and the limit sign as its icon. Waze's own alerts go first: while one is up, the radar
 * goes on one line under Waze's text, and the card comes back once it is gone. Everything runs on the
 * main thread (location callbacks and the car session both live there).
 */
public final class CarCard {
    private static final String TAG = "ForsighRadars";
    /** Our alert's id; Waze numbers its own alerts from 0 upwards. */
    private static final int ALERT_ID = 0x52424F54;
    /** The car keeps an alert this long without news; every update restarts it. */
    private static final long DURATION_MS = 30_000L;
    /** At most one alert update this often, unless the text changed. */
    private static final long MIN_UPDATE_MS = 1_000L;

    private static volatile Session session;
    private static final ThreadLocal<Integer> PENDING_DISPLAY_TYPE = new ThreadLocal<>();
    private static boolean shown;
    private static String shownText;
    private static long shownAt;
    /** A Waze alert is on the car screen until then (0: none). */
    private static long wazeAlertUntil;
    private static int wazeAlertId = -1;
    /** Waze's alert on the car screen, and its own subtitle before the radar line went in. */
    private static Alert wazeAlert;
    private static CarText wazeSubtitle;
    /** The radar line Waze's alert carries while a camera is ahead (null: none), without its distance. */
    private static String radarLine;
    private static int radarMetres;
    /** The camera that line is about, to re-show Waze's alert only when it changes. */
    private static String radarKey;

    private CarCard() {
    }

    /** True when the Android Auto display type is the main head unit (not an instrument cluster). Pure. */
    public static boolean isMainDisplay(int displayType) {
        return displayType == 0; // SessionInfo.DISPLAY_TYPE_MAIN
    }

    /** Hook: entry of {@code WazeCarAppService.onCreateSession(SessionInfo)}. */
    public static void onSessionInfo(Object sessionInfo) {
        try {
            if (sessionInfo == null) {
                PENDING_DISPLAY_TYPE.remove();
                return;
            }
            Object dt = sessionInfo.getClass().getMethod("getDisplayType").invoke(sessionInfo);
            if (dt instanceof Number) PENDING_DISPLAY_TYPE.set(((Number) dt).intValue());
        } catch (Throwable ignored) {
            PENDING_DISPLAY_TYPE.remove();
        }
    }

    /** Hook: Waze created its car session. Starts the camera feed and its location without the phone screen. */
    public static void attach(Object created) {
        Integer displayType = PENDING_DISPLAY_TYPE.get();
        PENDING_DISPLAY_TYPE.remove();
        if (displayType != null && !isMainDisplay(displayType)) return;
        if (!(created instanceof Session)) return;
        Session s = (Session) created;
        if (session == s) return; // both onCreateSession overloads may hand over the same session
        session = s;
        resetState();
        try {
            s.getLifecycle().addObserver(new LifecycleEventObserver() {
                @Override
                public void onStateChanged(LifecycleOwner owner, Lifecycle.Event event) {
                    if (event == Lifecycle.Event.ON_DESTROY && session == s) {
                        session = null;
                        resetState();
                        Radars.carEnded();
                        try {
                            io.github.forsigh.waze.extension.audioapps.drive.CarNotice.detach();
                            io.github.forsigh.waze.extension.audioapps.drive.Drive.carEnded();
                        } catch (Throwable ignored) {
                        }
                    }
                }
            });
            // the car context is not attached yet while the session is being created
            Radars.startForCar(Contexts.app());
            try {
                io.github.forsigh.waze.extension.audioapps.drive.CarNotice.attach(s);
                io.github.forsigh.waze.extension.audioapps.drive.Drive.carStarted();
            } catch (Throwable t) {
                Log.w(TAG, "driving assistant: no car session", t);
            }
            Log.i(TAG, "radars: car session");
        } catch (Throwable t) {
            Log.w(TAG, "radars: no car card", t);
        }
    }

    private static void resetState() {
        shown = false;
        shownText = null;
        shownAt = 0;
        wazeAlertUntil = 0;
        wazeAlertId = -1;
        wazeAlert = null;
        wazeSubtitle = null;
        radarKey = null;
    }

    /** True while the radar card is on the car screen. */
    static boolean radarShown() {
        return shown;
    }

    /** True while the car screen holds the radar card or one of Waze's own alerts. */
    static boolean busy() {
        return shown || SystemClock.uptimeMillis() < wazeAlertUntil;
    }

    /** True while the car screen is up. */
    static boolean active() {
        Session s = session;
        return s != null && s.getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.CREATED);
    }

    /** True when {@code alert} is our own radar card or driving-assistant notice (never blocked as a Waze duplicate). */
    public static boolean isOwnAlert(Object alert) {
        return alert instanceof Alert && isOwnAlertId(((Alert) alert).getId());
    }

    /** Pure ID check for unit tests and {@link #isOwnAlert}. */
    public static boolean isOwnAlertId(int id) {
        return id == ALERT_ID || id == io.github.forsigh.waze.extension.audioapps.drive.CarNotice.ALERT_ID;
    }

    /**
     * Hook: an alert is about to show on the car screen (ours or Waze's); returns the alert to show.
     * The car shows one alert at a time and Waze's go first, so while a camera is ahead its line is
     * added under Waze's own text: both stay on screen.
     */
    public static Object alertShown(Object alert) {
        if (!(alert instanceof Alert)) return alert;
        Alert a = (Alert) alert;
        // ours: the radar card, or a driving-assistant notice (never taken for one of Waze's alerts)
        if (isOwnAlertId(a.getId())) {
            return alert;
        }
        if (a != wazeAlert) { // a re-show of the same alert is our own refresh: keep Waze's timing
            wazeAlert = a;
            wazeSubtitle = a.getSubtitle();
            wazeAlertId = a.getId();
            wazeAlertUntil = SystemClock.uptimeMillis() + a.getDurationMillis();
        }
        shown = false; // Waze's alert takes the box: ours is gone
        withRadarLine(a);
        return alert;
    }

    /** Hook: an alert left the car screen. */
    public static void alertDismissed(int id) {
        if (id == wazeAlertId) {
            wazeAlertUntil = 0;
            wazeAlert = null;
        }
    }

    /** Waze's subtitle, then the radar line when a camera is ahead. */
    private static void withRadarLine(Alert a) {
        CharSequence own = wazeSubtitle == null ? null : wazeSubtitle.toCharSequence();
        String line = radarLine;
        if (line != null) {
            CharSequence title = a.getTitle() == null ? null : a.getTitle().toCharSequence();
            // the same camera in two databases: never two distances a few metres apart on one card
            if (!statesDistance(title + " " + own, radarMetres, Texts.distanceUnits())) {
                line = Texts.distance(radarMetres) + "  ·  " + line;
            }
        }
        CarText subtitle = line == null ? wazeSubtitle
                : CarText.create(own == null || own.length() == 0 ? line : own + "  ·  " + line);
        try {
            java.lang.reflect.Field f = Alert.class.getDeclaredField("mSubtitle");
            f.setAccessible(true);
            f.set(a, subtitle);
        } catch (Throwable t) {
            Log.w(TAG, "radars: no radar line in Waze's alert", t);
        }
    }

    /** A number, and what follows it is where its unit stands. */
    private static final Pattern NUMBER = Pattern.compile("(\\d+(?:[.,]\\d+)?)[\\s\u00a0\u202f]*");

    /**
     * True when {@code text} already gives a distance within 100 m of {@code metres}. Pure.
     * {@code units} are metres, kilometres, feet and miles as the app writes them.
     */
    static boolean statesDistance(String text, int metres, String[] units) {
        if (text == null) return false;
        double[] size = {1, 1000, 0.3048, 1609.344};
        String[][] also = {{"m", "м"}, {"km", "км"}, {"ft"}, {"mi"}};
        Matcher number = NUMBER.matcher(text);
        while (number.find()) {
            double value = Double.parseDouble(number.group(1).replace(',', '.'));
            for (int i = 0; i < size.length; i++) {
                if (Math.abs(value * size[i] - metres) > 100) continue;
                if (unitAt(text, number.end(), units[i])) return true;
                for (String other : also[i]) {
                    if (unitAt(text, number.end(), other)) return true;
                }
            }
        }
        return false;
    }

    /**
     * True when {@code unit} stands at {@code at} as a whole word ("m" is not the start of "min"). Chinese
     * or Japanese text may follow it without a space, and a unit's own dot is not needed.
     */
    private static boolean unitAt(String text, int at, String unit) {
        int length = unit.endsWith(".") ? unit.length() - 1 : unit.length();
        if (length == 0 || !text.regionMatches(true, at, unit, 0, length)) return false;
        if (at + length >= text.length()) return true;
        char next = text.charAt(at + length);
        if (!Character.isLetter(next)) return true;
        Character.UnicodeScript script = Character.UnicodeScript.of(next);
        return script != Character.UnicodeScript.LATIN && script != Character.UnicodeScript.CYRILLIC
                && script != Character.UnicodeScript.GREEK;
    }

    /** Puts Waze's alert back on screen with the current radar line, when the line's camera changed. */
    private static void refreshWazeAlert(String key) {
        if (key == null ? radarKey == null : key.equals(radarKey)) return;
        radarKey = key;
        Session s = session;
        Alert a = wazeAlert;
        if (s == null || a == null || SystemClock.uptimeMillis() >= wazeAlertUntil) return;
        try {
            s.getCarContext().getCarService(AppManager.class).showAlert(a); // the hook adds the line
        } catch (Throwable t) {
            Log.w(TAG, "radars: Waze alert refresh failed", t);
        }
    }

    /** Shows or refreshes the card for a camera {@code distance} meters ahead. */
    static void show(String title, int distance, int speedKmh, int limitKmh) {
        Session s = session;
        if (s == null || !active()) return;
        long now = SystemClock.uptimeMillis();
        boolean over = limitKmh > 0 && speedKmh > limitKmh;
        String unit = Texts.speedUnit();
        // the distance goes first, the limit without its unit: the car cuts Waze's subtitle after two lines
        radarLine = title + (limitKmh > 0 ? " " + Texts.speed(limitKmh) : "");
        radarMetres = distance;
        if (now < wazeAlertUntil) {
            refreshWazeAlert(title + limitKmh + "@" + distance / 100); // every 100 m
            return;
        }
        radarKey = null;
        String subtitle = Texts.distance(distance) + "  ·  "
                + (speedKmh < 0 ? "—" : Texts.speed(speedKmh)) + " / "
                + (limitKmh > 0 ? String.valueOf(Texts.speed(limitKmh)) : "?") + " " + unit;
        String text = title + "|" + subtitle + "|" + over;
        if (shown && text.equals(shownText) && now - shownAt < DURATION_MS / 2) return;
        if (shown && now - shownAt < MIN_UPDATE_MS) return;
        try {
            CarContext context = s.getCarContext();
            Alert alert = new Alert.Builder(ALERT_ID, CarText.create(title), DURATION_MS)
                    .setSubtitle(CarText.create(subtitle))
                    .setIcon(new CarIcon.Builder(IconCompat.createWithBitmap(sign(limitKmh, over))).build())
                    .setCallback(new AlertCallback() {
                        @Override
                        public void onCancel(int reason) {
                            shown = false;
                        }

                        @Override
                        public void onDismiss() {
                            shown = false;
                        }
                    })
                    .build();
            context.getCarService(AppManager.class).showAlert(alert);
            shown = true;
            shownText = text;
            shownAt = now;
        } catch (Throwable t) {
            Log.w(TAG, "radars: car card failed", t);
        }
    }

    /** Takes the card off the car screen. */
    static void hide() {
        radarLine = null;
        refreshWazeAlert(null);
        Session s = session;
        if (s == null || !shown) return;
        shown = false;
        try {
            s.getCarContext().getCarService(AppManager.class).dismissAlert(ALERT_ID);
        } catch (Throwable t) {
            Log.w(TAG, "radars: car card dismiss failed", t);
        }
    }

    /** The limit sign: red ring on white, or all red when over the limit; "!" without a known limit. */
    private static Bitmap sign(int limitKmh, boolean over) {
        int size = 128;
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float r = size / 2f;
        p.setColor(Color.rgb(0xE5, 0x39, 0x35));
        c.drawCircle(r, r, r, p);
        p.setColor(over ? Color.rgb(0xE5, 0x39, 0x35) : Color.WHITE);
        c.drawCircle(r, r, r * 0.78f, p);
        p.setColor(over ? Color.WHITE : Color.BLACK);
        p.setFakeBoldText(true);
        p.setTextAlign(Paint.Align.CENTER);
        String label = limitKmh > 0 ? String.valueOf(Texts.speed(limitKmh)) : "!";
        p.setTextSize(label.length() > 2 ? size * 0.36f : size * 0.46f);
        Paint.FontMetrics fm = p.getFontMetrics();
        c.drawText(label, r, r - (fm.ascent + fm.descent) / 2, p);
        return b;
    }
}
