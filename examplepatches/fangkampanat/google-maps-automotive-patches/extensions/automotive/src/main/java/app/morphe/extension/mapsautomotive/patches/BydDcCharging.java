package app.morphe.extension.mapsautomotive.patches;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * This car's fast-charging power for Maps' charging stops (BYD battery's dialog, "Fast charging"): Auto learns it from
 * the car's own DC charges while Maps runs ({@link BydDcCurve.Learner}), or the owner picks the car's peak. With
 * neither, Maps gets the model as before (BYD's table curves; none on DiLink 5). {@link BydDcCurve} builds the curves.
 * <p>
 * The readings come on BYD battery's worker thread; the dialog's choice on the main thread, kept in memory so the next
 * reading uses it. Learned values are kept in SharedPreferences; nothing here holds a position. Its own safe-mode switch
 * ({@link SafeMode#DC_CHARGING}): off, nothing is learned and Maps gets the model as before.
 */
final class BydDcCharging {
    private static final String TAG = "MorpheBydDcCharging";
    private static final String PREFERENCES = "morphe_byd_dc_charging", KEY_CHOICE = "choice_kw", KEY_LEARNED = "learned";
    static final int AUTO = 0;
    /** The dialog's choices: Auto, then the car's peak in kW (charger side). */
    static final int[] CHOICES_KW = {AUTO, 40, 60, 90, 120, 150, 230};
    static final double MOVING_KMH = 1.0;
    /** Why a model has none of this car's curves: no plan; the table keeps its per-temperature curves; building failed. */
    static final int NONE_PLAN = 0, NONE_TABLE = 1, NONE_FAILED = 2;
    static final String[] NONE_NAMES = {"no plan", "table keeps its curves", "failed"};

    private static volatile boolean on;
    private static volatile int choiceKw = AUTO;
    private static SharedPreferences preferences;
    private static final BydDcCurve.Learner learner = new BydDcCurve.Learner();
    private static int lastMileage = -1;
    // The peak the learned bands gave at the last plan (W), 0 for none: for the dialog and the report.
    private static int learnedPeakW;

    private BydDcCharging() {
    }

    /**
     * Once, when BYD battery starts: the choice and what was learned (for the report also with the switch off). Never
     * throws.
     */
    static synchronized void initialize(Context context) {
        try {
            on = SafeMode.on(context, SafeMode.DC_CHARGING);
            SharedPreferences stored = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            Object saved = stored(stored, KEY_LEARNED);
            if (saved instanceof String && !learner.load((String) saved)) ReportLog.w(TAG, "learned DC charging unreadable, starting again");
            if (!on) {
                ReportLog.i(TAG, "dc charging off; sessions=" + learner.sessions);
                return;
            }
            preferences = stored;
            Object choice = stored(stored, KEY_CHOICE);
            choiceKw = choice instanceof Integer ? valid((Integer) choice) : AUTO;
            ReportLog.i(TAG, "dc charging: choice_kw=" + choiceKw + " sessions=" + learner.sessions);
        } catch (Throwable error) {
            on = false;
            ReportLog.w(TAG, "dc charging unavailable", error);
        }
    }

    static boolean on() {
        return on;
    }

    /** The stored choice: AUTO or the peak in kW. */
    static int choice() {
        return choiceKw;
    }

    /** The dialog's choice; the next reading sends it. */
    static synchronized void choose(Context context, int kw) {
        if (!on || choiceKw == valid(kw)) return;
        choiceKw = valid(kw);
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putInt(KEY_CHOICE, choiceKw).apply();
        ReportLog.i(TAG, "fast charging " + (choiceKw == AUTO ? "Auto" : choiceKw + " kW") + " from the next reading");
    }

    // A stored value of any type, or null.
    private static Object stored(SharedPreferences stored, String key) {
        return stored.getAll().get(key);
    }

    private static int valid(int kw) {
        for (int choice : CHOICES_KW) if (choice == kw) return kw;
        return AUTO;
    }

    /**
     * One 10 s reading on the worker thread: [speedKmh] the car's speed, else the GPS speed (NaN without either);
     * [mileage01km] -1 when unknown. Never throws.
     */
    static synchronized void observe(long wall, long elapsed, int energyWh, double soc, int mileage01km, double speedKmh) {
        if (!on) return;
        try {
            boolean moved = mileage01km >= 0 && lastMileage >= 0 && mileage01km != lastMileage;
            lastMileage = mileage01km;
            boolean standing = !moved && !(speedKmh > MOVING_KMH);
            if (learner.observe(wall, elapsed, energyWh, soc, standing)) {
                ReportLog.i(TAG, String.format(java.util.Locale.ROOT, "dc charge counted: %.0f-%.0f%%, peak %d W, sessions %d",
                        learner.lastFromSoc, learner.lastToSoc, learner.lastPeakW, learner.sessions));
                if (preferences != null) preferences.edit().putString(KEY_LEARNED, learner.save()).apply();
            }
        } catch (Throwable error) {
            ReportLog.w(TAG, "dc charging reading failed", error);
        }
    }

    /**
     * What Maps' curves are built from with {@code shape}: the owner's peak, else the peak the learned bands give through
     * the shape (Auto); null when off, in Auto with nothing learned, or a learned peak under {@link BydDcCurve#MIN_PEAK_KW}.
     */
    static synchronized BydDcCurve.Plan plan(BydDcCurve.Shape shape) {
        if (!on) return null;
        if (choiceKw != AUTO) return new BydDcCurve.Plan(choiceKw * 1000, BydDcCurve.Plan.SET, null);
        learnedPeakW = learner.sessions == 0 ? 0 : BydDcCurve.learnedPeakW(shape, learner.bandW);
        if (!inRange(learnedPeakW)) return null;
        return new BydDcCurve.Plan(learnedPeakW, BydDcCurve.Plan.LEARNED, learner.bandW);
    }

    private static boolean inRange(int peakW) {
        return peakW >= BydDcCurve.MIN_PEAK_KW * 1000 && peakW <= BydDcCurve.MAX_PEAK_KW * 1000;
    }

    /**
     * The dialog's line under the chips: [sent] the plan of the model Maps got last, or null with [none] (a NONE_*) saying
     * why. A new choice reaches Maps at the next reading (10 s).
     */
    static synchronized String caption(AppLanguage.Language language, BydDcCurve.Plan sent, int none) {
        String learning = learner.charging() ? language.choose(" · learning this charge", " · กำลังเรียนรู้การชาร์จครั้งนี้",
                " · aprendiendo esta carga") : "";
        if (sent == null && none == NONE_TABLE) {
            return (language.choose("This car's table has BYD's own charging curves by temperature, so Maps times charging stops as before",
                    "ตารางของรถคันนี้มีเส้นชาร์จของ BYD ตามอุณหภูมิ Maps จึงคิดเวลาชาร์จแบบเดิม",
                    "La tabla de este coche tiene las curvas de carga de BYD según la temperatura, así que Maps calcula las paradas de carga como antes")) + learning;
        }
        if (sent == null && none == NONE_FAILED) {
            return (language.choose("The charging curves could not be built, so Maps times charging stops as before",
                    "สร้างเส้นชาร์จไม่สำเร็จ Maps จึงคิดเวลาชาร์จแบบเดิม",
                    "No se pudieron crear las curvas de carga, así que Maps calcula las paradas de carga como antes")) + learning;
        }
        if (choiceKw != AUTO) {
            boolean sentNow = sent != null && BydDcCurve.Plan.SET.equals(sent.source) && sent.peakW == choiceKw * 1000;
            return (sentNow ? language.choose("Maps times charging stops from ", "Maps คิดเวลาชาร์จจาก ", "Maps calcula las paradas de carga con ") + choiceKw + "\u00a0kW"
                    : language.choose("Maps gets " + choiceKw + "\u00a0kW in a few seconds",
                    "Maps จะคิดเวลาชาร์จจาก " + choiceKw + "\u00a0kW ในไม่กี่วินาที",
                    "Maps usará " + choiceKw + "\u00a0kW en unos segundos")) + learning;
        }
        if (sent != null && !BydDcCurve.Plan.LEARNED.equals(sent.source)) {
            return language.choose("Auto: in a few seconds", "อัตโนมัติ: ใช้ในไม่กี่วินาที", "Auto: en unos segundos") + learning;
        }
        if (learner.sessions > 0 && sent == null) {
            return (learnedPeakW == 0
                    ? language.choose("Auto: no DC charge between 10 and 70% with Maps open yet, so Maps times charging stops as before",
                    "อัตโนมัติ: ยังไม่มีการชาร์จ DC ช่วง 10–70% ที่เปิด Maps ไว้ Maps จึงคิดเวลาชาร์จแบบเดิม",
                    "Auto: aún no hay ninguna carga DC entre el 10 y el 70% con Maps abierto, así que Maps calcula las paradas de carga como antes")
                    : String.format(java.util.Locale.ROOT, language.choose(
                    "Auto: the learned %d\u00a0kW is outside %d–%d\u00a0kW, so Maps times charging stops as before",
                    "อัตโนมัติ: ค่าที่เรียนรู้ได้ %d\u00a0kW อยู่นอกช่วง %d–%d\u00a0kW Maps จึงคิดเวลาชาร์จแบบเดิม",
                    "Auto: los %d\u00a0kW aprendidos están fuera de %d–%d\u00a0kW, así que Maps calcula las paradas de carga como antes"),
                    Math.round(learnedPeakW / 1000.0), BydDcCurve.MIN_PEAK_KW, BydDcCurve.MAX_PEAK_KW)) + learning;
        }
        if (sent != null) {
            // The fastest band as the battery took it, averaged over the fast charges; the peak sent is the charger-side
            // figure the curves scale from.
            return String.format(java.util.Locale.ROOT, language.choose(
                    "Auto: from %d DC charges with Maps open, about %d\u00a0kW at the fastest on average",
                    "อัตโนมัติ: จากการชาร์จ DC %d ครั้งที่เปิด Maps ไว้ เฉลี่ยช่วงที่เร็วสุดประมาณ %d\u00a0kW",
                    "Auto: de %d cargas DC con Maps abierto, unos %d\u00a0kW de media en la fase más rápida"),
                    learner.sessions, Math.round(learner.bestBandW() / 1000.0)) + learning;
        }
        return (language.choose("Auto: learned from DC charges with Maps open. None yet, so Maps times charging stops as before",
                "อัตโนมัติ: เรียนรู้จากการชาร์จ DC ที่เปิด Maps ไว้ ยังไม่มีข้อมูล Maps จึงคิดเวลาชาร์จแบบเดิม",
                "Auto: aprende de las cargas DC con Maps abierto. Aún no hay datos, así que Maps calcula las paradas de carga como antes")) + learning;
    }

    /** For the report: the choice, what was learned, and [sent] (what Maps got, or null with [none] saying why). */
    static synchronized JSONObject report(JSONObject sent, int none) throws JSONException {
        JSONArray bands = new JSONArray();
        for (int watts : learner.bandW) bands.put(watts > 0 ? watts : JSONObject.NULL);
        long now = System.currentTimeMillis();
        return new JSONObject()
                .put("on", on)
                .put("choice_kw", on ? choiceKw : JSONObject.NULL)
                .put("sessions", learner.sessions)
                .put("kept_sessions", learner.keptSessions())
                .put("fast_sessions", learner.fastSessions())
                .put("learned_peak_w", learnedPeakW > 0 ? learnedPeakW : JSONObject.NULL)
                .put("bands_w", bands)
                .put("charging_now", learner.charging())
                .put("last_session", learner.lastWall == 0 ? JSONObject.NULL : new JSONObject()
                        .put("age_h", Math.round((now - learner.lastWall) / 360_000.0) / 10.0)
                        .put("peak_w", learner.lastPeakW)
                        .put("from_soc", learner.lastFromSoc)
                        .put("to_soc", learner.lastToSoc))
                .put("sent", sent != null ? sent : JSONObject.NULL)
                .put("not_sent", sent == null && on ? NONE_NAMES[none] : JSONObject.NULL);
    }
}
