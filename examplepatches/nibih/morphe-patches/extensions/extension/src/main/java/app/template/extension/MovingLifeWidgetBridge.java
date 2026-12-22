package app.template.extension;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Stores MovingLife weigh-ins into SharedPreferences and renders the weight + 7-day EMA
 * sparkline bitmap for the MovingLife Weight Trend home-screen widget.
 */
@SuppressWarnings("unused")
public class MovingLifeWidgetBridge {

    private static final String PREFS_NAME = "movinglife_better_widgets";
    private static final String KEY_WEIGHT = "latest_weight";
    private static final String KEY_PREV_WEIGHT = "prev_weight";
    private static final String KEY_FAT = "latest_fat";
    private static final String KEY_MUSCLE = "latest_muscle";
    private static final String KEY_BMI = "latest_bmi";
    private static final String KEY_BMR = "latest_bmr";
    private static final String KEY_DATE = "latest_date";
    private static final String KEY_HISTORY = "weight_history";
    private static final String KEY_FIRST_PATCH_TS = "first_patch_ts_sec";
    private static final String KEY_LATEST_TS = "insights_latest_ts_sec";
    private static final String KEY_META_AGE = "ins_meta_age";
    private static final String KEY_BONE_AGE = "ins_bone_age";
    private static final String KEY_MUSCLE_AGE = "ins_muscle_age";
    private static final String KEY_BODY_SCORE = "ins_body_score";
    private static final String KEY_NORM_FFMI = "ins_norm_ffmi";
    private static final String KEY_SMI = "ins_smi";
    private static final String KEY_CI = "ins_ci";
    private static final String KEY_BSA = "ins_bsa";
    private static final String KEY_HR_LOW = "ins_hr_low";
    private static final String KEY_HR_HIGH = "ins_hr_high";
    private static final String KEY_WATER_PCT = "ins_water_pct";
    private static final String KEY_PROTEIN_PCT = "ins_protein_pct";
    private static final String KEY_BONE_PCT = "ins_bone_pct";
    private static final String KEY_FFM_KG = "ins_ffm_kg";
    private static final String KEY_AMR = "ins_amr";
    private static final String KEY_CHRONO_AGE = "ins_chrono_age";
    private static final String KEY_BODY_AGE = "ins_body_age";
    private static final String KEY_SEX = "ins_sex";
    private static final String KEY_HYD_AGE = "ins_hyd_age";
    private static final String KEY_CARDIO_AGE = "ins_cardio_age";
    private static final String KEY_ECW_TBW = "ins_ecw_tbw";
    private static final String KEY_ARM_SYM = "ins_arm_sym";
    private static final String KEY_LEG_SYM = "ins_leg_sym";
    private static final String KEY_MFR = "ins_mfr";
    private static final String KEY_FAT_PCTILE = "ins_fat_pctile";
    private static final String KEY_FFMI_PCTILE = "ins_ffmi_pctile";
    private static final String KEY_WATER_TARGET_L = "ins_water_target_l";
    private static final String KEY_PLAN_W_START = "plan_w_start";
    private static final String KEY_PLAN_W_TARGET = "plan_w_target";
    private static final String KEY_PLAN_F_START = "plan_f_start";
    private static final String KEY_PLAN_F_TARGET = "plan_f_target";
    private static final String KEY_PLAN_START_SEC = "plan_start_sec";
    private static final String KEY_PLAN_END_SEC = "plan_end_sec";
    private static final String KEY_TS_HISTORY = "weight_ts_history";
    private static final String KEY_SEG_TS = "seg_latest_ts";
    private static final String KEY_SEG_DATA = "seg_data_csv";

    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("MMM d", Locale.US);
    private static final ExecutorService DB_EXECUTOR = Executors.newSingleThreadExecutor();
    private static volatile Handler mainHandler;
    private static final Object ASYNC_LOCK = new Object();
    private static final List<Runnable> ASYNC_CALLBACKS = new ArrayList<>();
    private static boolean asyncRunning = false;
    private static boolean asyncRerun = false;
    private static boolean asyncForce = false;
    private static volatile String lastWidgetDataKey = "";
    private static volatile Context appContext;
    private static volatile long firstPatchTsSec = 0L;
    private static volatile List<UserProfile> cachedProfiles = new ArrayList<>();
    private static volatile UserProfile activeProfile = null;
    private static volatile List<WeighInEntry> cachedHistory = new ArrayList<>();
    private static volatile TapeSnapshot dbTapeSnapshot = null;
    private static volatile int unclaimedCount = 0;
    private static volatile int latestHeartRate = 0;
    private static volatile int latestVfal = 0;
    private static volatile float latestHeightCm = 170f;
    private static volatile long lastBootstrapMs = 0L;
    private static volatile String lastBootstrapUid = "";

    public static final class UserProfile {
        public final String userId;
        public final String name;
        public final int sex;
        public final float heightCm;
        public final int age;
        public final int activity;
        public final boolean imperial;
        public final boolean primary;

        UserProfile(String userId, String name, int sex, float heightCm, int age, int activity, boolean imperial, boolean primary) {
            this.userId = userId;
            this.name = name;
            this.sex = sex;
            this.heightCm = heightCm;
            this.age = age;
            this.activity = activity;
            this.imperial = imperial;
            this.primary = primary;
        }
    }

    public static final class WeighInEntry {
        public final long tsSec;
        public final float weightKg;
        public final float fatPct;
        public final float leanKg;
        public final float bmi;
        public final int bmr;
        public final float waterPct;
        public final float musclePct;
        public final float boneKg;
        public final int heartRate;

        WeighInEntry(long tsSec, float weightKg, float fatPct, float leanKg, float bmi, int bmr,
                     float waterPct, float musclePct, float boneKg, int heartRate) {
            this.tsSec = tsSec;
            this.weightKg = weightKg;
            this.fatPct = fatPct;
            this.leanKg = leanKg;
            this.bmi = bmi;
            this.bmr = bmr;
            this.waterPct = waterPct;
            this.musclePct = musclePct;
            this.boneKg = boneKg;
            this.heartRate = heartRate;
        }
    }

    public static final class TapeSnapshot {
        public final float neck, shoulder, chest, waist, hip;
        public final float leftArm, rightArm, leftThigh, rightThigh, leftCalf, rightCalf;
        public final boolean hasAny;

        TapeSnapshot(float neck, float shoulder, float chest, float waist, float hip,
                     float leftArm, float rightArm, float leftThigh, float rightThigh, float leftCalf, float rightCalf) {
            this.neck = neck;
            this.shoulder = shoulder;
            this.chest = chest;
            this.waist = waist;
            this.hip = hip;
            this.leftArm = leftArm;
            this.rightArm = rightArm;
            this.leftThigh = leftThigh;
            this.rightThigh = rightThigh;
            this.leftCalf = leftCalf;
            this.rightCalf = rightCalf;
            this.hasAny = neck > 5f || waist > 20f || hip > 20f || chest > 20f || leftArm > 5f || leftThigh > 10f;
        }
    }

    public static List<UserProfile> getProfiles() { return cachedProfiles; }
    public static UserProfile getActiveProfile() { return activeProfile; }
    public static List<WeighInEntry> getRichHistory() { return cachedHistory; }
    public static int getUnclaimedCount() { return unclaimedCount; }
    public static int getLatestHeartRate() { return latestHeartRate; }
    public static int getLatestVfal() { return latestVfal; }
    public static void setLatestVfal(int vfal) { if (vfal > 0 && vfal <= 35) latestVfal = vfal; }
    public static float getLatestHeightCm() { return latestHeightCm; }
    public static Context getAppContext() { return appContext; }

    public static boolean isActiveUser(String userId) {
        if (cachedProfiles.size() <= 1) return true;
        UserProfile active = activeProfile;
        if (active == null || active.userId == null || active.userId.isEmpty()) return true;
        return userId != null && active.userId.equals(userId);
    }

    public static boolean hasExistingLocalWeights(Context context) {
        if (context == null) return false;
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            if (prefs.getFloat(KEY_WEIGHT, 0f) > 5f) return true;
            String[] dbNames = context.databaseList();
            if (dbNames == null) return false;
            for (String dbName : dbNames) {
                if (skipDbName(dbName)) continue;
                File dbFile = context.getDatabasePath(dbName);
                if (dbFile == null || !dbFile.isFile() || !dbFile.canRead()) continue;
                SQLiteDatabase db = null;
                Cursor c = null;
                try {
                    db = SQLiteDatabase.openDatabase(dbFile.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
                    if (!hasTable(db, "SWEIGHT")) continue;
                    c = db.rawQuery("SELECT 1 FROM SWEIGHT WHERE WEIGHT > 5 LIMIT 1", null);
                    if (c != null && c.moveToFirst()) return true;
                } catch (Throwable ignored) {
                } finally {
                    if (c != null) {
                        try { c.close(); } catch (Throwable ignored) {}
                    }
                    closeQuiet(db);
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static TapeSnapshot getTapeSnapshot(Context ctx) {
        TapeSnapshot db = dbTapeSnapshot;
        float[] m = MovingLifePrefs.getManualTape(ctx);
        float neck = m[0] > 5f ? m[0] : (db != null ? db.neck : 0f);
        float waist = m[1] > 20f ? m[1] : (db != null ? db.waist : 0f);
        float hip = m[2] > 20f ? m[2] : (db != null ? db.hip : 0f);
        float chest = m[3] > 20f ? m[3] : (db != null ? db.chest : 0f);
        float lArm = m[4] > 5f ? m[4] : (db != null ? db.leftArm : 0f);
        float rArm = m[4] > 5f ? m[4] : (db != null ? db.rightArm : 0f);
        float lThigh = m[5] > 10f ? m[5] : (db != null ? db.leftThigh : 0f);
        float rThigh = m[5] > 10f ? m[5] : (db != null ? db.rightThigh : 0f);
        float shoulder = db != null ? db.shoulder : 0f;
        float lCalf = db != null ? db.leftCalf : 0f;
        float rCalf = db != null ? db.rightCalf : 0f;
        return new TapeSnapshot(neck, shoulder, chest, waist, hip, lArm, rArm, lThigh, rThigh, lCalf, rCalf);
    }

    public static void init(Context context) {
        if (context == null) return;
        appContext = context.getApplicationContext();
        MovingLifePrefs.init(appContext);
        try {
            SharedPreferences prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            long ts = prefs.getLong(KEY_FIRST_PATCH_TS, 0L);
            if (ts <= 0L) {
                ts = System.currentTimeMillis() / 1000L;
                prefs.edit().putLong(KEY_FIRST_PATCH_TS, ts).apply();
            }
            firstPatchTsSec = ts;
        } catch (Throwable ignored) {
        }
    }

    /**
     * Queues database bootstrap on a single background thread and delivers the callback on the main thread.
     * Calls made while a pass is running are coalesced into one follow-up pass.
     */
    public static void bootstrapAsync(Context context, boolean forceRecomputeLatest, Runnable onDone) {
        if (context == null) return;
        init(context);
        final Context app = context.getApplicationContext();
        synchronized (ASYNC_LOCK) {
            if (onDone != null) ASYNC_CALLBACKS.add(onDone);
            if (forceRecomputeLatest) asyncForce = true;
            if (asyncRunning) {
                asyncRerun = true;
                return;
            }
            asyncRunning = true;
        }
        DB_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                while (true) {
                    boolean forceNow;
                    synchronized (ASYNC_LOCK) {
                        forceNow = asyncForce;
                        asyncForce = false;
                        asyncRerun = false;
                    }
                    try {
                        bootstrapFromLocalDb(app, forceNow);
                    } catch (Throwable ignored) {
                    }
                    List<Runnable> done = null;
                    synchronized (ASYNC_LOCK) {
                        if (!asyncRerun) {
                            done = new ArrayList<>(ASYNC_CALLBACKS);
                            ASYNC_CALLBACKS.clear();
                            asyncRunning = false;
                        }
                    }
                    if (done != null) {
                        final List<Runnable> callbacks = done;
                        postMain(new Runnable() {
                            @Override
                            public void run() {
                                for (Runnable cb : callbacks) {
                                    try {
                                        cb.run();
                                    } catch (Throwable ignored) {
                                    }
                                }
                            }
                        });
                        return;
                    }
                }
            }
        });
    }

    /**
     * Synchronous bootstrap, kept for background workers (Health Connect, exports, task callbacks).
     * UI entry points should call {@link #bootstrapAsync(Context, boolean, Runnable)}.
     */
    public static void bootstrapFromLocalDb(Context context) {
        bootstrapFromLocalDb(context, false);
    }

    public static void bootstrapFromLocalDb(Context context, boolean forceRecomputeLatest) {
        if (context == null) return;
        init(context);
        try {
            long nowMs = System.currentTimeMillis();
            String wantedUid = MovingLifePrefs.getSelectedUserId(context);
            String wantedNorm = wantedUid != null ? wantedUid : "";
            if (!forceRecomputeLatest && (nowMs - lastBootstrapMs) < 3000L
                    && !cachedHistory.isEmpty()
                    && (wantedNorm.isEmpty() || wantedNorm.equals(lastBootstrapUid))) {
                return;
            }

            String[] dbNames = context.databaseList();
            if (dbNames == null) return;

            // Pass 1: Load user profiles first so we know which USER_ID to filter by.
            List<UserProfile> foundProfiles = new ArrayList<>();
            for (String dbName : dbNames) {
                if (skipDbName(dbName)) continue;
                File dbFile = context.getDatabasePath(dbName);
                if (dbFile == null || !dbFile.isFile() || !dbFile.canRead()) continue;
                SQLiteDatabase db = null;
                try {
                    db = SQLiteDatabase.openDatabase(dbFile.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
                    if (hasTable(db, "SUSER_INFO")) {
                        loadProfilesFromDb(db, foundProfiles);
                    }
                } catch (Throwable ignored) {
                } finally {
                    closeQuiet(db);
                }
            }

            String activeUid = resolveActiveProfile(context, foundProfiles);
            String activeNorm = activeUid != null ? activeUid : "";
            boolean profileChanged = !lastBootstrapUid.isEmpty() && !activeNorm.equals(lastBootstrapUid);
            if (forceRecomputeLatest || profileChanged) {
                cachedHistory = new ArrayList<>();
                dbTapeSnapshot = null;
                latestHeartRate = 0;
                latestVfal = 0;
                clearProfileSnapshotPrefs(context);
            }

            // Pass 2: Load weights, plan, circumferences, and unclaimed count for the active user.
            for (String dbName : dbNames) {
                if (skipDbName(dbName)) continue;
                File dbFile = context.getDatabasePath(dbName);
                if (dbFile == null || !dbFile.isFile() || !dbFile.canRead()) continue;
                SQLiteDatabase db = null;
                try {
                    db = SQLiteDatabase.openDatabase(dbFile.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
                    if (hasTable(db, "SWEIGHT")) {
                        loadWeightsFromDb(context, db, activeUid);
                    }
                    if (hasTable(db, "SUSER_PLAN")) {
                        loadActivePlanFromDb(db, activeUid);
                    }
                    if (hasTable(db, "SCIRCUMFERENCE")) {
                        loadCircumferenceFromDb(db, activeUid);
                    }
                    if (hasTable(db, "SWEIGHT_UNCLAIM")) {
                        loadUnclaimedCountFromDb(db);
                    }
                } catch (Throwable ignored) {
                } finally {
                    closeQuiet(db);
                }
            }
            lastBootstrapUid = activeNorm;
            lastBootstrapMs = System.currentTimeMillis();
            notifyWidgetsIfDataChanged(context);
        } catch (Throwable ignored) {
        }
    }

    private static void postMain(Runnable action) {
        Handler h = mainHandler;
        if (h == null) {
            synchronized (ASYNC_LOCK) {
                h = mainHandler;
                if (h == null) {
                    h = new Handler(Looper.getMainLooper());
                    mainHandler = h;
                }
            }
        }
        h.post(action);
    }

    private static void notifyWidgetsIfDataChanged(Context context) {
        if (context == null) return;
        List<WeighInEntry> hist = cachedHistory;
        String key = hist.isEmpty() ? "empty" : (hist.size() + ":" + hist.get(hist.size() - 1).tsSec
                + ":" + String.format(Locale.US, "%.2f", hist.get(hist.size() - 1).weightKg));
        String prev = lastWidgetDataKey;
        if (!key.equals(prev)) {
            lastWidgetDataKey = key;
            if (!prev.isEmpty()) {
                final Context app = context.getApplicationContext();
                postMain(new Runnable() {
                    @Override
                    public void run() {
                        refreshAllWidgets(app);
                    }
                });
            }
        }
    }

    private static void clearProfileSnapshotPrefs(Context context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                .remove(KEY_WEIGHT).remove(KEY_PREV_WEIGHT).remove(KEY_FAT).remove(KEY_MUSCLE)
                .remove(KEY_BMI).remove(KEY_BMR).remove(KEY_DATE)
                .remove(KEY_LATEST_TS).remove(KEY_TS_HISTORY).remove(KEY_HISTORY)
                .remove(KEY_SEG_TS).remove(KEY_SEG_DATA)
                .remove(KEY_PLAN_W_START).remove(KEY_PLAN_W_TARGET)
                .remove(KEY_PLAN_F_START).remove(KEY_PLAN_F_TARGET)
                .remove(KEY_PLAN_START_SEC).remove(KEY_PLAN_END_SEC)
                .remove(KEY_BODY_SCORE).remove(KEY_BODY_AGE).remove(KEY_CHRONO_AGE)
                .remove(KEY_META_AGE).remove(KEY_BONE_AGE).remove(KEY_MUSCLE_AGE)
                .remove(KEY_HYD_AGE).remove(KEY_CARDIO_AGE).remove(KEY_FFM_KG)
                .remove(KEY_AMR).remove(KEY_WATER_PCT).remove(KEY_PROTEIN_PCT).remove(KEY_BONE_PCT)
                .remove(KEY_ARM_SYM).remove(KEY_LEG_SYM)
                .apply();
    }

    private static boolean skipDbName(String dbName) {
        return dbName == null || dbName.endsWith("-journal") || dbName.endsWith("-wal") || dbName.endsWith("-shm");
    }

    private static void closeQuiet(SQLiteDatabase db) {
        if (db != null) try { db.close(); } catch (Throwable ignored) {}
    }

    private static void loadProfilesFromDb(SQLiteDatabase db, List<UserProfile> out) {
        Cursor c = null;
        try {
            c = db.rawQuery(
                    "SELECT USER_ID, NAME, ANOTHER_NAME, SEX, BIRTHDAY, HEIGHT, ACTIVITY, UNIT_SYSTEM, WEIGHT_SYMBOL, PRIMARY_USER, LOGIN " +
                            "FROM SUSER_INFO WHERE USER_ID IS NOT NULL AND USER_ID != ''",
                    null
            );
            if (c == null) return;
            while (c.moveToNext()) {
                String uid = c.getString(0);
                String name = c.getString(1);
                String alt = c.getString(2);
                String display = (name != null && !name.trim().isEmpty()) ? name.trim()
                        : ((alt != null && !alt.trim().isEmpty()) ? alt.trim() : "Profile");
                int sex = c.getInt(3);
                int age = parseAgeFromBirthday(c.getString(4), 28);
                float h = parseFloatString(c.getString(5), 170f);
                if (h < 50f || h > 260f) h = 170f;
                int act = c.isNull(6) ? 1 : c.getInt(6);
                String unitSys = c.getString(7);
                String wSym = c.getString(8);
                boolean imp = (unitSys != null && unitSys.toLowerCase(Locale.US).contains("imp"))
                        || (wSym != null && wSym.toLowerCase(Locale.US).contains("lb"));
                boolean prim = c.getInt(9) != 0 || c.getInt(10) != 0;
                out.add(new UserProfile(uid, display, sex, h, age, act, imp, prim));
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) try { c.close(); } catch (Throwable ignored) {}
        }
    }

    private static String resolveActiveProfile(Context ctx, List<UserProfile> profiles) {
        if (profiles.isEmpty()) return null;
        cachedProfiles = profiles;
        String wanted = MovingLifePrefs.getSelectedUserId(ctx);
        UserProfile picked = null;
        if (wanted != null && !wanted.isEmpty()) {
            for (UserProfile p : profiles) {
                if (wanted.equals(p.userId)) {
                    picked = p;
                    break;
                }
            }
        }
        if (picked == null) {
            for (UserProfile p : profiles) {
                if (p.primary) {
                    picked = p;
                    break;
                }
            }
        }
        if (picked == null) picked = profiles.get(0);
        activeProfile = picked;
        if (picked.heightCm > 50f) latestHeightCm = picked.heightCm;
        MovingLifePrefs.initUnitFromDbIfUnset(ctx, picked.imperial);
        return picked.userId;
    }

    private static int parseAgeFromBirthday(String bday, int fallback) {
        return computeAgeFromBirthday(bday, LocalDate.now(), fallback);
    }

    /**
     * Exact age from ISO-like (yyyy-MM-dd, yyyy/MM/dd, yyyyMMdd) or year-only birthday strings.
     */
    public static int computeAgeFromBirthday(String bday, LocalDate today, int fallback) {
        if (bday == null || today == null) return fallback;
        String raw = bday.trim();
        if (raw.length() < 4) return fallback;
        try {
            int year;
            int month = 0;
            int day = 0;
            String norm = raw.replace('/', '-').replace('.', '-');
            if (norm.length() >= 10 && norm.charAt(4) == '-' && norm.charAt(7) == '-') {
                year = Integer.parseInt(norm.substring(0, 4));
                month = Integer.parseInt(norm.substring(5, 7));
                day = Integer.parseInt(norm.substring(8, 10));
                LocalDate.of(year, month, day);
            } else if (norm.length() >= 8 && Character.isDigit(norm.charAt(0))
                    && Character.isDigit(norm.charAt(7)) && norm.indexOf('-') < 0) {
                year = Integer.parseInt(norm.substring(0, 4));
                month = Integer.parseInt(norm.substring(4, 6));
                day = Integer.parseInt(norm.substring(6, 8));
                LocalDate.of(year, month, day);
            } else {
                year = Integer.parseInt(norm.substring(0, 4));
            }
            int age = today.getYear() - year;
            if (month > 0 && (today.getMonthValue() < month
                    || (today.getMonthValue() == month && today.getDayOfMonth() < day))) {
                age--;
            }
            return (age >= 10 && age <= 100) ? age : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static float parseFloatString(String s, float fallback) {
        if (s == null || s.isEmpty()) return fallback;
        try {
            return Float.parseFloat(s.trim());
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static boolean hasTable(SQLiteDatabase db, String tableName) {
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name=?", new String[]{tableName});
            return c != null && c.moveToFirst();
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (c != null) try { c.close(); } catch (Throwable ignored) {}
        }
    }

    private static void loadWeightsFromDb(Context ctx, SQLiteDatabase db, String activeUid) {
        Cursor c = null;
        try {
            boolean allowFallback = cachedProfiles.size() <= 1;
            String cols = "SELECT TIMESTAMP, WEIGHT, BMI, FAT, MOISTURE, MUSCLE, BONE, BMR, AMR, HEART_RATE, EXTEND_DATA, LF_RF_IMPEDANCE FROM SWEIGHT ";
            if (activeUid != null && !activeUid.isEmpty()) {
                c = db.rawQuery(cols + "WHERE WEIGHT > 5 AND USER_ID = ? ORDER BY TIMESTAMP DESC LIMIT 180", new String[]{activeUid});
                if (c != null && c.getCount() == 0 && allowFallback) {
                    c.close();
                    c = null;
                }
            }
            if (c == null && (allowFallback || activeUid == null || activeUid.isEmpty())) {
                c = db.rawQuery(cols + "WHERE WEIGHT > 5 ORDER BY TIMESTAMP DESC LIMIT 180", null);
            }
            if (c == null) return;

            float liveFatOffset = MovingLifePrefs.getFatOffsetPct(ctx);
            String liveBmrFormula = MovingLifePrefs.getBmrFormula(ctx);

            List<WeighInEntry> rev = new ArrayList<>();
            boolean firstRow = true;
            UserProfile prof = activeProfile;
            while (c.moveToNext()) {
                long rawTs = c.getLong(0);
                long tsSec = rawTs > 1_000_000_000_000L ? (rawTs / 1000L) : rawTs;
                float weight = c.getFloat(1);
                if (weight <= 5f || weight > 400f) continue;
                float fat = c.getFloat(3);
                float moisture = c.getFloat(4);
                float muscle = c.getFloat(5);
                float bone = c.getFloat(6);
                float bmr = c.getFloat(7);
                float amr = c.getFloat(8);
                int hr = c.getInt(9);
                String extJson = c.getString(10);
                double imp = c.getDouble(11);

                int heightCm = prof != null ? Math.round(prof.heightCm) : 170;
                int age = prof != null ? prof.age : 28;
                int sex = prof != null ? prof.sex : 1;
                int activity = prof != null ? prof.activity : 1;
                int extVfal = 0;
                float extBoneKg = 0f;
                float sLArmM = 0f, sRArmM = 0f, sLLegM = 0f, sRLegM = 0f, sTrunkM = 0f;
                float sLArmF = 0f, sRArmF = 0f, sLLegF = 0f, sRLegF = 0f, sTrunkF = 0f;

                if (extJson != null && !extJson.isEmpty()) {
                    try {
                        JSONObject j = new JSONObject(extJson);
                        int h = j.optInt("height", 0);
                        if (h > 50 && h <= 260) heightCm = h;
                        int a = j.optInt("age", 0);
                        if (a >= 10 && a <= 100) age = a;
                        if (j.has("sex")) sex = j.optInt("sex", sex);
                        if (j.has("activity")) activity = j.optInt("activity", activity);
                        extVfal = (int) Math.round(j.optDouble("visceralFat", 0.0));
                        extBoneKg = (float) j.optDouble("boneWeight", 0.0);
                        if (firstRow) {
                            sLArmM = (float) j.optDouble("muscleWeightLeftArm", 0.0);
                            sRArmM = (float) j.optDouble("muscleWeightRightArm", 0.0);
                            sLLegM = (float) j.optDouble("muscleWeightLeftLeg", 0.0);
                            sRLegM = (float) j.optDouble("muscleWeightRightLeg", 0.0);
                            sTrunkM = (float) j.optDouble("muscleWeightTrunk", 0.0);
                            sLArmF = (float) j.optDouble("fatWeightLeftArm", 0.0);
                            sRArmF = (float) j.optDouble("fatWeightRightArm", 0.0);
                            sLLegF = (float) j.optDouble("fatWeightLeftLeg", 0.0);
                            sRLegF = (float) j.optDouble("fatWeightRightLeg", 0.0);
                            sTrunkF = (float) j.optDouble("fatWeightTrunk", 0.0);
                        }
                    } catch (Throwable ignored) {
                    }
                }

                float heightM = heightCm / 100f;
                float exactBmi = Math.round((weight / (heightM * heightM)) * 10f) / 10f;
                float baseFat = (fat > 1f && fat < 75f) ? fat
                        : Math.max(6f, Math.min(55f, (1.20f * exactBmi) + (0.23f * age) - (10.8f * (sex == 1 ? 1f : 0f)) - 5.4f));
                float effFat = Math.max(3f, Math.min(70f, Math.round((baseFat + liveFatOffset) * 10f) / 10f));
                float leanKg = Math.max(5f, weight * (1f - effFat / 100f));
                float origFfm = Math.max(5f, weight * (1f - baseFat / 100f));
                float ffmScale = leanKg / origFfm;
                float origFatKg = Math.max(0.5f, weight * (baseFat / 100f));
                float fatScale = (weight * (effFat / 100f)) / origFatKg;

                int effBmr = MovingLifeAccuracyBridge.computeClinicalBmr(weight, heightCm, age, sex, leanKg, liveBmrFormula, bmr);
                float effWater = moisture > 15f
                        ? Math.round(moisture * ffmScale * 10f) / 10f
                        : Math.round((leanKg * 0.732f / weight) * 1000f) / 10f;
                float effMuscle = muscle > 5f ? Math.round(muscle * ffmScale * 10f) / 10f : 0f;
                float boneSource = extBoneKg > 0.8f ? extBoneKg : bone;
                float effBone = (boneSource > 0.8f && boneSource < 8f)
                        ? boneSource
                        : (leanKg * (sex == 1 ? 0.044f : 0.040f));

                rev.add(new WeighInEntry(tsSec, weight, effFat, leanKg, exactBmi, effBmr, effWater, effMuscle, effBone, hr));

                if (firstRow) {
                    firstRow = false;
                    if (hr >= 35 && hr <= 190) latestHeartRate = hr;
                    if (extVfal >= 1 && extVfal <= 35) latestVfal = extVfal;
                    latestHeightCm = (float) heightCm;

                    float armSym = -1f;
                    float legSym = -1f;
                    if (sLArmM > 0.1f || sTrunkM > 1f) {
                        float scLArmM = sLArmM * ffmScale;
                        float scRArmM = sRArmM * ffmScale;
                        float scLLegM = sLLegM * ffmScale;
                        float scRLegM = sRLegM * ffmScale;
                        float scTrunkM = sTrunkM * ffmScale;
                        recordSegments(
                                tsSec,
                                scLArmM, scRArmM, scLLegM, scRLegM, scTrunkM,
                                sLArmF * fatScale, sRArmF * fatScale, sLLegF * fatScale, sRLegF * fatScale, sTrunkF * fatScale
                        );
                        if (scLArmM > 0.2f && scRArmM > 0.2f) {
                            armSym = Math.round((Math.min(scLArmM, scRArmM) / Math.max(scLArmM, scRArmM)) * 1000f) / 10f;
                        }
                        if (scLLegM > 0.5f && scRLegM > 0.5f) {
                            legSym = Math.round((Math.min(scLLegM, scRLegM) / Math.max(scLLegM, scRLegM)) * 1000f) / 10f;
                        }
                    }

                    MovingLifeAccuracyBridge.publishFromDbRow(
                            tsSec, weight, fat, moisture, muscle, boneSource, bmr, amr,
                            heightCm, age, sex, activity, imp, extVfal, armSym, legSym
                    );
                }
            }
            if (!rev.isEmpty()) {
                java.util.Collections.reverse(rev);
                cachedHistory = rev;
                saveHistoryBatch(rev);
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) try { c.close(); } catch (Throwable ignored) {}
        }
    }

    private static void saveHistoryBatch(List<WeighInEntry> chronological) {
        Context ctx = appContext;
        if (ctx == null || chronological == null || chronological.isEmpty()) return;
        try {
            int start = Math.max(0, chronological.size() - 30);
            StringBuilder tsSb = new StringBuilder();
            StringBuilder wSb = new StringBuilder();
            for (int i = start; i < chronological.size(); i++) {
                WeighInEntry e = chronological.get(i);
                if (i > start) {
                    tsSb.append(',');
                    wSb.append(',');
                }
                tsSb.append(e.tsSec).append(':').append(String.format(Locale.US, "%.2f", e.weightKg));
                wSb.append(String.format(Locale.US, "%.2f", e.weightKg));
            }
            SharedPreferences.Editor ed = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                    .putString(KEY_TS_HISTORY, tsSb.toString())
                    .putString(KEY_HISTORY, wSb.toString());
            WeighInEntry latest = chronological.get(chronological.size() - 1);
            ed.putFloat(KEY_WEIGHT, latest.weightKg);
            if (chronological.size() >= 2) {
                ed.putFloat(KEY_PREV_WEIGHT, chronological.get(chronological.size() - 2).weightKg);
            }
            ed.apply();
        } catch (Throwable ignored) {
        }
    }

    private static void loadActivePlanFromDb(SQLiteDatabase db, String activeUid) {
        Cursor c = null;
        try {
            boolean allowFallback = cachedProfiles.size() <= 1;
            String cols = "SELECT WEIGHT_START, WEIGHT_TARGET, FAT_START, FAT_TARGET, START_TIME, END_TIME FROM SUSER_PLAN WHERE COMPLETED = 0 ";
            if (activeUid != null && !activeUid.isEmpty()) {
                c = db.rawQuery(cols + "AND USER_ID = ? ORDER BY UPDATE_TIME DESC LIMIT 1", new String[]{activeUid});
                if (c != null && c.getCount() == 0 && allowFallback) {
                    c.close();
                    c = null;
                }
            }
            if (c == null && (allowFallback || activeUid == null || activeUid.isEmpty())) {
                c = db.rawQuery(cols + "ORDER BY UPDATE_TIME DESC LIMIT 1", null);
            }
            if (c != null && c.moveToFirst()) {
                float wStart = c.getFloat(0);
                float wTarget = c.getFloat(1);
                float fStart = c.getFloat(2);
                float fTarget = c.getFloat(3);
                long startSec = c.getLong(4);
                long endSec = c.getLong(5);
                if (startSec > 1_000_000_000_000L) startSec /= 1000L;
                if (endSec > 1_000_000_000_000L) endSec /= 1000L;
                if (wTarget > 10f || fTarget > 2f) {
                    saveActivePlanPrefs(wStart, wTarget, fStart, fTarget, startSec, endSec);
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) try { c.close(); } catch (Throwable ignored) {}
        }
    }

    private static void loadCircumferenceFromDb(SQLiteDatabase db, String activeUid) {
        Cursor c = null;
        try {
            boolean allowFallback = cachedProfiles.size() <= 1;
            String cols = "SELECT NECK, SHOULDER, CHEST, WAIST, HIP, LEFT_ARM, RIGHT_ARM, LEFT_THIGH, RIGHT_THIGH, LEFT_CALF, RIGHT_CALF FROM SCIRCUMFERENCE ";
            if (activeUid != null && !activeUid.isEmpty()) {
                c = db.rawQuery(cols + "WHERE USER_ID = ? ORDER BY TIMESTAMP DESC LIMIT 1", new String[]{activeUid});
                if (c != null && c.getCount() == 0 && allowFallback) {
                    c.close();
                    c = null;
                }
            }
            if (c == null && (allowFallback || activeUid == null || activeUid.isEmpty())) {
                c = db.rawQuery(cols + "ORDER BY TIMESTAMP DESC LIMIT 1", null);
            }
            if (c != null && c.moveToFirst()) {
                dbTapeSnapshot = new TapeSnapshot(
                        c.getFloat(0), c.getFloat(1), c.getFloat(2), c.getFloat(3), c.getFloat(4),
                        c.getFloat(5), c.getFloat(6), c.getFloat(7), c.getFloat(8), c.getFloat(9), c.getFloat(10)
                );
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) try { c.close(); } catch (Throwable ignored) {}
        }
    }

    private static void loadUnclaimedCountFromDb(SQLiteDatabase db) {
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT COUNT(*) FROM SWEIGHT_UNCLAIM WHERE IS_DELETE = 0 AND STATE = 0", null);
            if (c != null && c.moveToFirst()) {
                unclaimedCount = Math.max(0, c.getInt(0));
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) try { c.close(); } catch (Throwable ignored) {}
        }
    }

    public static void refreshAllWidgets(Context context) {
        if (context == null) return;
        MovingLifeWeightWidgetProvider.updateAll(context);
        MovingLifeCompactWidgetProvider.updateAll(context);
        MovingLifeBodyWidgetProvider.updateAll(context);
    }

    public static long getFirstPatchTimestampSec() {
        return firstPatchTsSec;
    }

    public static void writeLatestMeasurement(long tsSec, float weightKg, float fatPct, float musclePct, float bmi, int bmr) {
        Context ctx = appContext;
        if (ctx == null || weightKg <= 5f || weightKg > 400f) return;
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            long prevTs = prefs.getLong(KEY_LATEST_TS, 0L);
            if (tsSec > 0L && prevTs > 0L && tsSec < prevTs) return;
            SharedPreferences.Editor ed = prefs.edit();
            ed.putFloat(KEY_WEIGHT, weightKg);
            if (fatPct > 0f) ed.putFloat(KEY_FAT, fatPct);
            if (musclePct > 0f) ed.putFloat(KEY_MUSCLE, musclePct);
            if (bmi > 0f) ed.putFloat(KEY_BMI, bmi);
            if (bmr > 0) ed.putInt(KEY_BMR, bmr);
            if (tsSec > 0L) {
                try {
                    String ds = java.time.Instant.ofEpochSecond(tsSec)
                            .atZone(java.time.ZoneId.systemDefault()).toLocalDate().format(SHORT_DATE);
                    ed.putString(KEY_DATE, ds);
                } catch (Throwable ignored) {
                }
            } else if (prefs.getString(KEY_DATE, null) == null) {
                ed.putString(KEY_DATE, "Latest");
            }
            ed.apply();
        } catch (Throwable ignored) {
        }
    }

    public static void seedIfEmpty(float weightKg, float fatPct, float musclePct, float bmi, int bmr) {
        Context ctx = appContext;
        if (ctx == null || weightKg <= 5f || weightKg > 400f) return;
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            if (prefs.getFloat(KEY_WEIGHT, 0f) > 0f && prefs.getFloat(KEY_FAT, 0f) > 0f) return;
            SharedPreferences.Editor ed = prefs.edit();
            if (prefs.getFloat(KEY_WEIGHT, 0f) <= 0f) ed.putFloat(KEY_WEIGHT, weightKg);
            if (fatPct > 0f) ed.putFloat(KEY_FAT, fatPct);
            if (musclePct > 0f) ed.putFloat(KEY_MUSCLE, musclePct);
            if (bmi > 0f) ed.putFloat(KEY_BMI, bmi);
            if (bmr > 0) ed.putInt(KEY_BMR, bmr);
            if (prefs.getString(KEY_DATE, null) == null) ed.putString(KEY_DATE, "Latest");
            ed.apply();
        } catch (Throwable ignored) {
        }
    }

    public static void recordHistorySample(long tsSec, float weightKg) {
        Context ctx = appContext;
        if (ctx == null || tsSec <= 0L || weightKg <= 5f || weightKg > 400f) return;
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String raw = prefs.getString(KEY_TS_HISTORY, "");
            java.util.TreeMap<Long, Float> map = new java.util.TreeMap<>();
            if (raw != null && !raw.isEmpty()) {
                for (String part : raw.split(",")) {
                    int idx = part.indexOf(':');
                    if (idx <= 0) continue;
                    try {
                        long t = Long.parseLong(part.substring(0, idx));
                        float w = Float.parseFloat(part.substring(idx + 1));
                        if (t > 0L && w > 5f && w < 400f) map.put(t, w);
                    } catch (Throwable ignored) {
                    }
                }
            }
            if (map.containsKey(tsSec)) return;
            map.put(tsSec, weightKg);
            while (map.size() > 30) {
                map.pollFirstEntry();
            }
            StringBuilder tsSb = new StringBuilder();
            StringBuilder wSb = new StringBuilder();
            int i = 0;
            for (java.util.Map.Entry<Long, Float> e : map.entrySet()) {
                if (i > 0) {
                    tsSb.append(',');
                    wSb.append(',');
                }
                tsSb.append(e.getKey()).append(':').append(String.format(Locale.US, "%.2f", e.getValue()));
                wSb.append(String.format(Locale.US, "%.2f", e.getValue()));
                i++;
            }
            SharedPreferences.Editor ed = prefs.edit().putString(KEY_TS_HISTORY, tsSb.toString());
            if (map.size() >= 2) {
                ed.putString(KEY_HISTORY, wSb.toString());
                Float latest = map.lastEntry().getValue();
                java.util.Map.Entry<Long, Float> prevEntry = map.lowerEntry(map.lastKey());
                if (latest != null) ed.putFloat(KEY_WEIGHT, latest);
                if (prevEntry != null && prevEntry.getValue() != null) ed.putFloat(KEY_PREV_WEIGHT, prevEntry.getValue());
            }
            ed.apply();
        } catch (Throwable ignored) {
        }
    }

    public static void recordSegments(
            long tsSec,
            float lArmM, float rArmM, float lLegM, float rLegM, float trunkM,
            float lArmF, float rArmF, float lLegF, float rLegF, float trunkF
    ) {
        Context ctx = appContext;
        if (ctx == null || (lArmM <= 0.1f && trunkM <= 1f)) return;
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            long prevTs = prefs.getLong(KEY_SEG_TS, 0L);
            if (tsSec > 0L && prevTs > 0L && tsSec < prevTs) return;
            long effTs = tsSec > 0L ? tsSec : (System.currentTimeMillis() / 1000L);
            String csv = String.format(Locale.US,
                    "%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f",
                    lArmM, rArmM, lLegM, rLegM, trunkM, lArmF, rArmF, lLegF, rLegF, trunkF);
            prefs.edit().putLong(KEY_SEG_TS, effTs).putString(KEY_SEG_DATA, csv).apply();
        } catch (Throwable ignored) {
        }
    }

    public static final class SegmentSnapshot {
        public final boolean available;
        public final float lArmM, rArmM, lLegM, rLegM, trunkM;
        public final float lArmF, rArmF, lLegF, rLegF, trunkF;

        SegmentSnapshot(boolean available, float lArmM, float rArmM, float lLegM, float rLegM, float trunkM,
                        float lArmF, float rArmF, float lLegF, float rLegF, float trunkF) {
            this.available = available;
            this.lArmM = lArmM;
            this.rArmM = rArmM;
            this.lLegM = lLegM;
            this.rLegM = rLegM;
            this.trunkM = trunkM;
            this.lArmF = lArmF;
            this.rArmF = rArmF;
            this.lLegF = lLegF;
            this.rLegF = rLegF;
            this.trunkF = trunkF;
        }
    }

    public static SegmentSnapshot readSegmentSnapshot(Context context) {
        try {
            String raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_SEG_DATA, null);
            if (raw != null && !raw.isEmpty()) {
                String[] p = raw.split(",");
                if (p.length == 10) {
                    return new SegmentSnapshot(
                            true,
                            Float.parseFloat(p[0]), Float.parseFloat(p[1]), Float.parseFloat(p[2]),
                            Float.parseFloat(p[3]), Float.parseFloat(p[4]), Float.parseFloat(p[5]),
                            Float.parseFloat(p[6]), Float.parseFloat(p[7]), Float.parseFloat(p[8]),
                            Float.parseFloat(p[9])
                    );
                }
            }
        } catch (Throwable ignored) {
        }
        return new SegmentSnapshot(false, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
    }

    public static void recordInsights(
            long tsSec,
            int chronoAge,
            int metabolicAge,
            int boneAge,
            int muscleAge,
            int bodyScore,
            float normFfmi,
            float smi,
            float cardiacIndex,
            float bsa,
            int hrLow,
            int hrHigh,
            float waterPct,
            float proteinPct,
            float bonePct,
            float ffmKg,
            int amr
    ) {
        Context ctx = appContext;
        if (ctx == null) return;
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            long prevTs = prefs.getLong(KEY_LATEST_TS, 0L);
            if (tsSec > 0L && prevTs > 0L && tsSec < prevTs) return;
            long effectiveTs = tsSec > 0L ? tsSec : (System.currentTimeMillis() / 1000L);

            prefs.edit()
                    .putLong(KEY_LATEST_TS, effectiveTs)
                    .putInt(KEY_CHRONO_AGE, chronoAge)
                    .putInt(KEY_META_AGE, metabolicAge)
                    .putInt(KEY_BONE_AGE, boneAge)
                    .putInt(KEY_MUSCLE_AGE, muscleAge)
                    .putInt(KEY_BODY_SCORE, bodyScore)
                    .putFloat(KEY_NORM_FFMI, normFfmi)
                    .putFloat(KEY_SMI, smi)
                    .putFloat(KEY_CI, cardiacIndex)
                    .putFloat(KEY_BSA, bsa)
                    .putInt(KEY_HR_LOW, hrLow)
                    .putInt(KEY_HR_HIGH, hrHigh)
                    .putFloat(KEY_WATER_PCT, waterPct)
                    .putFloat(KEY_PROTEIN_PCT, proteinPct)
                    .putFloat(KEY_BONE_PCT, bonePct)
                    .putFloat(KEY_FFM_KG, ffmKg)
                    .putInt(KEY_AMR, amr)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static void recordExtendedComparisons(
            long tsSec,
            int sex,
            int bodyAge,
            int hydrationAge,
            int cardioAge,
            float ecwTbwRatio,
            float armSymPct,
            float legSymPct,
            float muscleToFatRatio,
            int bodyFatPercentile,
            int ffmiPercentile,
            float waterTargetL
    ) {
        Context ctx = appContext;
        if (ctx == null) return;
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            long prevTs = prefs.getLong(KEY_LATEST_TS, 0L);
            if (tsSec > 0L && prevTs > 0L && tsSec < prevTs) return;

            prefs.edit()
                    .putInt(KEY_SEX, sex)
                    .putInt(KEY_BODY_AGE, bodyAge)
                    .putInt(KEY_HYD_AGE, hydrationAge)
                    .putInt(KEY_CARDIO_AGE, cardioAge)
                    .putFloat(KEY_ECW_TBW, ecwTbwRatio)
                    .putFloat(KEY_ARM_SYM, armSymPct)
                    .putFloat(KEY_LEG_SYM, legSymPct)
                    .putFloat(KEY_MFR, muscleToFatRatio)
                    .putInt(KEY_FAT_PCTILE, bodyFatPercentile)
                    .putInt(KEY_FFMI_PCTILE, ffmiPercentile)
                    .putFloat(KEY_WATER_TARGET_L, waterTargetL)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static void recordActivePlan(
            float wStart,
            float wTarget,
            float fStart,
            float fTarget,
            long startSec,
            long endSec
    ) {
        saveActivePlanPrefs(wStart, wTarget, fStart, fTarget, startSec, endSec);
        Context ctx = appContext;
        if (ctx != null) {
            refreshAllWidgets(ctx);
        }
    }

    private static void saveActivePlanPrefs(
            float wStart,
            float wTarget,
            float fStart,
            float fTarget,
            long startSec,
            long endSec
    ) {
        Context ctx = appContext;
        if (ctx == null) return;
        try {
            ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                    .putFloat(KEY_PLAN_W_START, wStart)
                    .putFloat(KEY_PLAN_W_TARGET, wTarget)
                    .putFloat(KEY_PLAN_F_START, fStart)
                    .putFloat(KEY_PLAN_F_TARGET, fTarget)
                    .putLong(KEY_PLAN_START_SEC, startSec)
                    .putLong(KEY_PLAN_END_SEC, endSec)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static final class InsightsSnapshot {
        public final float weightKg;
        public final float fatPct;
        public final float bmi;
        public final int bmr;
        public final int amr;
        public final int chronoAge;
        public final int metabolicAge;
        public final int boneAge;
        public final int muscleAge;
        public final int bodyScore;
        public final float normFfmi;
        public final float smi;
        public final float cardiacIndex;
        public final float bsa;
        public final int hrLow;
        public final int hrHigh;
        public final float waterPct;
        public final float proteinPct;
        public final float bonePct;
        public final float ffmKg;
        public final int sex;
        public final int bodyAge;
        public final int hydrationAge;
        public final int cardioAge;
        public final float ecwTbwRatio;
        public final float armSymPct;
        public final float legSymPct;
        public final float muscleToFatRatio;
        public final int bodyFatPercentile;
        public final int ffmiPercentile;
        public final float waterTargetL;
        public final float planWeightStart;
        public final float planWeightTarget;
        public final float planFatStart;
        public final float planFatTarget;
        public final boolean goalIsFat;
        public final long planStartSec;
        public final long planEndSec;
        public final List<Float> history;

        InsightsSnapshot(
                float weightKg, float fatPct, float bmi, int bmr, int amr,
                int chronoAge, int metabolicAge, int boneAge, int muscleAge, int bodyScore,
                float normFfmi, float smi, float cardiacIndex, float bsa,
                int hrLow, int hrHigh, float waterPct, float proteinPct, float bonePct, float ffmKg,
                int sex, int bodyAge, int hydrationAge, int cardioAge,
                float ecwTbwRatio, float armSymPct, float legSymPct, float muscleToFatRatio,
                int bodyFatPercentile, int ffmiPercentile, float waterTargetL,
                float planWeightStart, float planWeightTarget, float planFatStart, float planFatTarget,
                boolean goalIsFat, long planStartSec, long planEndSec, List<Float> history
        ) {
            this.weightKg = weightKg;
            this.fatPct = fatPct;
            this.bmi = bmi;
            this.bmr = bmr;
            this.amr = amr;
            this.chronoAge = chronoAge;
            this.metabolicAge = metabolicAge;
            this.boneAge = boneAge;
            this.muscleAge = muscleAge;
            this.bodyScore = bodyScore;
            this.normFfmi = normFfmi;
            this.smi = smi;
            this.cardiacIndex = cardiacIndex;
            this.bsa = bsa;
            this.hrLow = hrLow;
            this.hrHigh = hrHigh;
            this.waterPct = waterPct;
            this.proteinPct = proteinPct;
            this.bonePct = bonePct;
            this.ffmKg = ffmKg;
            this.sex = sex;
            this.bodyAge = bodyAge;
            this.hydrationAge = hydrationAge;
            this.cardioAge = cardioAge;
            this.ecwTbwRatio = ecwTbwRatio;
            this.armSymPct = armSymPct;
            this.legSymPct = legSymPct;
            this.muscleToFatRatio = muscleToFatRatio;
            this.bodyFatPercentile = bodyFatPercentile;
            this.ffmiPercentile = ffmiPercentile;
            this.waterTargetL = waterTargetL;
            this.planWeightStart = planWeightStart;
            this.planWeightTarget = planWeightTarget;
            this.planFatStart = planFatStart;
            this.planFatTarget = planFatTarget;
            this.goalIsFat = goalIsFat;
            this.planStartSec = planStartSec;
            this.planEndSec = planEndSec;
            this.history = history;
        }
    }

    public static InsightsSnapshot readInsightsSnapshot(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        float customW = MovingLifePrefs.getCustomGoalWeightKg(context);
        float customFat = MovingLifePrefs.getCustomGoalFatPct(context);
        boolean useFatGoal = "fat".equals(MovingLifePrefs.getGoalType(context)) && customFat > 3f;
        boolean useCustom = useFatGoal || customW > 10f;
        float planWStart = useCustom ? MovingLifePrefs.getCustomGoalStartKg(context) : prefs.getFloat(KEY_PLAN_W_START, 0f);
        float planWTarget = useCustom ? customW : prefs.getFloat(KEY_PLAN_W_TARGET, 0f);
        float latestFat = prefs.getFloat(KEY_FAT, 0f);
        float planFStart = useCustom
                ? (MovingLifePrefs.getCustomGoalStartFatPct(context) > 0f
                        ? MovingLifePrefs.getCustomGoalStartFatPct(context) : latestFat)
                : prefs.getFloat(KEY_PLAN_F_START, 0f);
        float planFTarget = useCustom ? customFat : prefs.getFloat(KEY_PLAN_F_TARGET, 0f);
        long planEndSec = useCustom ? MovingLifePrefs.getCustomGoalEndSec(context) : prefs.getLong(KEY_PLAN_END_SEC, 0L);
        return new InsightsSnapshot(
                prefs.getFloat(KEY_WEIGHT, 0f),
                prefs.getFloat(KEY_FAT, 0f),
                prefs.getFloat(KEY_BMI, 0f),
                prefs.getInt(KEY_BMR, 0),
                prefs.getInt(KEY_AMR, 0),
                prefs.getInt(KEY_CHRONO_AGE, 0),
                prefs.getInt(KEY_META_AGE, 0),
                prefs.getInt(KEY_BONE_AGE, 0),
                prefs.getInt(KEY_MUSCLE_AGE, 0),
                prefs.getInt(KEY_BODY_SCORE, 0),
                prefs.getFloat(KEY_NORM_FFMI, 0f),
                prefs.getFloat(KEY_SMI, 0f),
                prefs.getFloat(KEY_CI, 0f),
                prefs.getFloat(KEY_BSA, 0f),
                prefs.getInt(KEY_HR_LOW, 0),
                prefs.getInt(KEY_HR_HIGH, 0),
                prefs.getFloat(KEY_WATER_PCT, 0f),
                prefs.getFloat(KEY_PROTEIN_PCT, 0f),
                prefs.getFloat(KEY_BONE_PCT, 0f),
                prefs.getFloat(KEY_FFM_KG, 0f),
                prefs.getInt(KEY_SEX, 1),
                prefs.getInt(KEY_BODY_AGE, 0),
                prefs.getInt(KEY_HYD_AGE, 0),
                prefs.getInt(KEY_CARDIO_AGE, 0),
                prefs.getFloat(KEY_ECW_TBW, 0.382f),
                prefs.getFloat(KEY_ARM_SYM, -1f),
                prefs.getFloat(KEY_LEG_SYM, -1f),
                prefs.getFloat(KEY_MFR, 0f),
                prefs.getInt(KEY_FAT_PCTILE, 50),
                prefs.getInt(KEY_FFMI_PCTILE, 50),
                prefs.getFloat(KEY_WATER_TARGET_L, 2.5f),
                planWStart,
                planWTarget,
                planFStart,
                planFTarget,
                useFatGoal,
                prefs.getLong(KEY_PLAN_START_SEC, 0L),
                planEndSec,
                parseHistory(prefs.getString(KEY_HISTORY, null))
        );
    }

    public static void recordMeasurement(float weightKg, float fatPct, float musclePct, float bmi, int bmr) {
        Context ctx = appContext;
        if (ctx == null || weightKg <= 5f || weightKg > 400f) return;
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            float prev = prefs.getFloat(KEY_WEIGHT, 0f);
            List<Float> hist = parseHistory(prefs.getString(KEY_HISTORY, null));
            hist.add(weightKg);
            if (hist.size() > 14) {
                hist = new ArrayList<>(hist.subList(hist.size() - 14, hist.size()));
            }
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < hist.size(); i++) {
                if (i > 0) sb.append(',');
                sb.append(String.format(Locale.US, "%.2f", hist.get(i)));
            }

            SharedPreferences.Editor ed = prefs.edit();
            if (prev > 0f) ed.putFloat(KEY_PREV_WEIGHT, prev);
            ed.putFloat(KEY_WEIGHT, weightKg);
            if (fatPct > 0f) ed.putFloat(KEY_FAT, fatPct);
            if (musclePct > 0f) ed.putFloat(KEY_MUSCLE, musclePct);
            if (bmi > 0f) ed.putFloat(KEY_BMI, bmi);
            if (bmr > 0) ed.putInt(KEY_BMR, bmr);
            ed.putString(KEY_DATE, LocalDate.now().format(SHORT_DATE));
            ed.putString(KEY_HISTORY, sb.toString());
            ed.apply();

            refreshAllWidgets(ctx);
        } catch (Throwable ignored) {
        }
    }

    public static final class Snapshot {
        public final boolean synced;
        public final String weightText;
        public final String deltaText;
        public final String metricsLine;
        public final String dateText;
        public final List<Float> history;
        public final float weightKg;
        public final float fatPct;
        public final float leanKg;
        public final float musclePct;
        public final int bmr;

        Snapshot(boolean synced, String weightText, String deltaText, String metricsLine, String dateText,
                 List<Float> history, float weightKg, float fatPct, float leanKg, float musclePct, int bmr) {
            this.synced = synced;
            this.weightText = weightText;
            this.deltaText = deltaText;
            this.metricsLine = metricsLine;
            this.dateText = dateText;
            this.history = history;
            this.weightKg = weightKg;
            this.fatPct = fatPct;
            this.leanKg = leanKg;
            this.musclePct = musclePct;
            this.bmr = bmr;
        }
    }

    public static Snapshot computeSnapshot(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            float w = prefs.getFloat(KEY_WEIGHT, 0f);
            if (w <= 0f) {
                return new Snapshot(false, "--.- kg", "", "Weigh in once to sync", "MovingLife",
                        new ArrayList<Float>(), 0f, 0f, 0f, 0f, 0);
            }
            float prev = prefs.getFloat(KEY_PREV_WEIGHT, 0f);
            float fat = prefs.getFloat(KEY_FAT, 0f);
            float muscle = prefs.getFloat(KEY_MUSCLE, 0f);
            float bmi = prefs.getFloat(KEY_BMI, 0f);
            int bmr = prefs.getInt(KEY_BMR, 0);
            String date = prefs.getString(KEY_DATE, "Latest");

            boolean imp = MovingLifePrefs.isImperial(context);
            String weightText = MovingLifePrefs.formatWeight(w, imp);
            String deltaText = "";
            if (prev > 0f) {
                deltaText = MovingLifePrefs.formatWeightDelta(w - prev, imp);
            }

            List<String> parts = new ArrayList<>();
            if (fat > 0f) parts.add(String.format(Locale.US, "Fat %.1f%%", fat));
            if (muscle > 0f) parts.add(String.format(Locale.US, "Muscle %.1f%%", muscle));
            if (bmi > 0f) parts.add(String.format(Locale.US, "BMI %.1f", bmi));
            if (bmr > 0) parts.add(bmr + " kcal");

            float customTarget = MovingLifePrefs.getCustomGoalWeightKg(context);
            float pStart = customTarget > 10f ? MovingLifePrefs.getCustomGoalStartKg(context) : prefs.getFloat(KEY_PLAN_W_START, 0f);
            float pTarget = customTarget > 10f ? customTarget : prefs.getFloat(KEY_PLAN_W_TARGET, 0f);
            if (pTarget > 10f && Math.abs(pStart - pTarget) >= 0.2f) {
                float pct = Math.max(0f, Math.min(100f, ((pStart - w) / (pStart - pTarget)) * 100f));
                date = String.format(Locale.US, "Goal %s \u00B7 %.0f%%", MovingLifePrefs.formatWeight(pTarget, imp), pct);
            }

            StringBuilder metrics = new StringBuilder();
            for (int i = 0; i < parts.size(); i++) {
                if (i > 0) metrics.append(" \u00B7 ");
                metrics.append(parts.get(i));
            }
            if (metrics.length() == 0) metrics.append("Weight synced");

            List<Float> hist = parseHistory(prefs.getString(KEY_HISTORY, null));
            float leanKg = (fat > 1f && fat < 75f && w > 5f) ? (w * (1f - fat / 100f)) : 0f;
            return new Snapshot(true, weightText, deltaText, metrics.toString(), date, hist,
                    w, fat, leanKg, muscle, bmr);
        } catch (Throwable ignored) {
            return new Snapshot(false, "--.- kg", "", "Tap to open MovingLife", "MovingLife",
                    new ArrayList<Float>(), 0f, 0f, 0f, 0f, 0);
        }
    }

    public static boolean isDarkMode(Context context) {
        int mask = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mask == Configuration.UI_MODE_NIGHT_YES;
    }

    public static Bitmap renderSparkline(List<Float> values, boolean dark, int widthPx, int heightPx) {
        int defAccent = dark ? 0xFF4FD8D5 : 0xFF006A6A;
        return renderSparkline(values, dark, defAccent, widthPx, heightPx);
    }

    public static Bitmap renderSparkline(List<Float> values, boolean dark, int accentColor, int widthPx, int heightPx) {
        int safeW = Math.max(widthPx, 200);
        int safeH = Math.max(heightPx, 44);
        Bitmap bmp = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);

        int rawColor = dark ? 0x48FFFFFF : 0x38161D1D;
        int trendColor = accentColor;
        int dotColor = dark ? 0xFFF3F6FC : 0xFF161D1D;

        if (values == null || values.size() < 2) {
            Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            linePaint.setColor(rawColor);
            linePaint.setStrokeWidth(Math.max(safeH * 0.07f, 3f));
            linePaint.setStrokeCap(Paint.Cap.ROUND);
            float y = safeH / 2f;
            canvas.drawLine(safeH * 0.25f, y, safeW - safeH * 0.25f, y, linePaint);
            return bmp;
        }

        float min = Float.MAX_VALUE;
        float max = -Float.MAX_VALUE;
        for (float v : values) {
            if (v < min) min = v;
            if (v > max) max = v;
        }
        float span = Math.max(max - min, 0.8f);
        float padX = safeH * 0.22f;
        float padY = safeH * 0.18f;
        float usableW = safeW - 2f * padX;
        float usableH = safeH - 2f * padY;

        Path rawPath = new Path();
        Path emaPath = new Path();
        Path fillPath = new Path();
        double alpha = 2.0 / 8.0;
        double ema = values.get(0);
        float prevX = 0f, prevY = 0f;
        float lastX = 0f, lastY = 0f;

        for (int i = 0; i < values.size(); i++) {
            float v = values.get(i);
            ema = i == 0 ? v : (alpha * v + (1.0 - alpha) * ema);
            float x = padX + usableW * ((float) i / (values.size() - 1));
            float yRaw = padY + usableH * (1f - ((v - min) / span));
            float yEma = padY + usableH * (1f - (((float) ema - min) / span));
            if (i == 0) {
                rawPath.moveTo(x, yRaw);
                emaPath.moveTo(x, yEma);
                fillPath.moveTo(x, safeH - padY * 0.4f);
                fillPath.lineTo(x, yEma);
            } else {
                float midX = (prevX + x) / 2f;
                rawPath.lineTo(x, yRaw);
                emaPath.cubicTo(midX, prevY, midX, yEma, x, yEma);
                fillPath.cubicTo(midX, prevY, midX, yEma, x, yEma);
            }
            prevX = x;
            prevY = yEma;
            lastX = x;
            lastY = yEma;
        }
        fillPath.lineTo(lastX, safeH - padY * 0.4f);
        fillPath.close();

        Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setStyle(Paint.Style.FILL);
        int topFill = (trendColor & 0x00FFFFFF) | (dark ? 0x44000000 : 0x33000000);
        int botFill = (trendColor & 0x00FFFFFF);
        fillPaint.setShader(new android.graphics.LinearGradient(
                0f, padY, 0f, safeH, topFill, botFill, android.graphics.Shader.TileMode.CLAMP));
        canvas.drawPath(fillPath, fillPaint);

        Paint rawPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        rawPaint.setStyle(Paint.Style.STROKE);
        rawPaint.setColor(rawColor);
        rawPaint.setStrokeWidth(Math.max(safeH * 0.05f, 2f));
        rawPaint.setStrokeCap(Paint.Cap.ROUND);
        rawPaint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(rawPath, rawPaint);

        Paint trendPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        trendPaint.setStyle(Paint.Style.STROKE);
        trendPaint.setColor(trendColor);
        trendPaint.setStrokeWidth(Math.max(safeH * 0.085f, 3.6f));
        trendPaint.setStrokeCap(Paint.Cap.ROUND);
        trendPaint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(emaPath, trendPaint);

        Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dotPaint.setStyle(Paint.Style.FILL);
        dotPaint.setColor(dotColor);
        canvas.drawCircle(lastX, lastY, Math.max(safeH * 0.10f, 4.5f), dotPaint);

        return bmp;
    }

    public static PendingIntent createWeighInIntent(Context context) {
        Intent i = new Intent();
        i.setClassName(context.getPackageName(), "com.moving.movinglife.ui.weight.WeightMeasureActivity");
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getActivity(context, 1, i, flags);
    }

    public static PendingIntent createLaunchIntent(Context context) {
        Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (launch == null) {
            launch = new Intent(Intent.ACTION_MAIN);
            launch.setPackage(context.getPackageName());
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return PendingIntent.getActivity(context, 0, launch, flags);
    }

    private static List<Float> parseHistory(String raw) {
        List<Float> out = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        for (String part : raw.split(",")) {
            try {
                float v = Float.parseFloat(part.trim());
                if (v > 5f && v < 400f) out.add(v);
            } catch (Throwable ignored) {
            }
        }
        return out;
    }
}
