package io.github.forsigh.waze.extension.audioapps.drive;

import android.os.SystemClock;
import android.util.Log;

import androidx.car.app.AppManager;
import androidx.car.app.Session;
import androidx.car.app.model.Alert;
import androidx.car.app.model.CarText;

import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;

/**
 * The driving assistant on Android Auto. Waze draws the car map itself and takes no extra views, so a
 * notice is an Android Auto alert, like the radar card. The car shows one alert at a time: Waze's own
 * alerts and the radar card go first, a notice only takes a free screen.
 */
public final class CarNotice {
    /** Our alert id; Waze numbers its own from 0, the radar card is 0x52424F54. */
    public static final int ALERT_ID = 0x44525645;
    private static final long MIN_GAP_MS = 3000;
    private static Session session;
    private static String shownText;
    private static long shownAt;

    private CarNotice() {
    }

    /** The car session (handed over by the radar card's hook). */
    public static void attach(Object s) {
        session = s instanceof Session ? (Session) s : null;
        shownText = null;
    }

    public static void detach() {
        session = null;
        shownText = null;
    }

    /** Shows a notice for {@code durationMs} when the car screen is free; false when it could not. Main thread. */
    static boolean show(String title, String subtitle, long durationMs) {
        Session s = session;
        if (s == null || !RadarApi.carActive() || RadarApi.carBusy()) return false;
        String text = title + "|" + subtitle;
        long now = SystemClock.uptimeMillis();
        if (text.equals(shownText) && now - shownAt < durationMs / 2) return true;
        if (now - shownAt < MIN_GAP_MS && !text.equals(shownText)) return false;
        try {
            Alert.Builder b = new Alert.Builder(ALERT_ID, CarText.create(title), Math.max(4000, durationMs));
            if (subtitle != null && !subtitle.isEmpty()) b.setSubtitle(CarText.create(subtitle));
            s.getCarContext().getCarService(AppManager.class).showAlert(b.build());
            shownText = text;
            shownAt = now;
            return true;
        } catch (Throwable t) {
            Log.w(Drive.TAG, "car notice failed", t);
            return false;
        }
    }

    static void hide() {
        Session s = session;
        if (s == null || shownText == null) return;
        shownText = null;
        try {
            s.getCarContext().getCarService(AppManager.class).dismissAlert(ALERT_ID);
        } catch (Throwable ignored) {
        }
    }
}
