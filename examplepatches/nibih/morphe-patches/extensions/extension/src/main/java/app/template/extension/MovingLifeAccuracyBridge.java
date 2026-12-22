package app.template.extension;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;

/**
 * Improves MovingLife's 4-electrode and 8-electrode body composition calculations:
 * - Fixes region/locale and activity level inputs on com.example.jnipack.Info
 * - Replaces crude vendor BMR/AMR with Katch-McArdle / Mifflin-St Jeor / Cunningham
 * - Supports optional DEXA/caliper calibration offset while preserving 8-electrode segments
 * - Supports Sun et al. (2003) clinical BIA or 50/50 blend on 4-electrode scales
 * - Enforces exact BMI, Fat + FFM = Weight, and plausibility guardrails
 */
@SuppressWarnings("unused")
public class MovingLifeAccuracyBridge {

    public static String readBmrFormula() {
        return "katch_mcardle"; // Patched at build time by MovingLifeAccuracyPatch.
    }

    public static String readActivityLevel() {
        return "auto"; // Patched at build time by MovingLifeAccuracyPatch.
    }

    public static String readRegionMode() {
        return "locale"; // Patched at build time by MovingLifeAccuracyPatch.
    }

    public static String readFourEleModel() {
        return "vendor"; // Patched at build time by MovingLifeAccuracyPatch.
    }

    public static String readFatOffsetPct() {
        return "0.0"; // Patched at build time by MovingLifeAccuracyPatch.
    }

    private static String effectiveBmrFormula() {
        return MovingLifePrefs.getBmrFormula(null);
    }

    private static String effectiveActivityLevel() {
        return MovingLifePrefs.getActivityLevel(null);
    }

    private static float effectiveFatOffsetPct() {
        return MovingLifePrefs.getFatOffsetPct(null);
    }

    /**
     * US Navy (DoD / Hodgdon-Beckett) circumference body-fat % formula.
     * Returns -1f if required tape measurements are missing or invalid.
     */
    public static float computeUsNavyBodyFat(int sex, float heightCm, float neckCm, float waistCm, float hipCm) {
        if (heightCm <= 100f || heightCm > 250f || neckCm <= 15f || waistCm <= 35f) return -1f;
        try {
            double bf;
            if (sex == 1) {
                double diff = waistCm - neckCm;
                if (diff <= 5.0) return -1f;
                bf = 495.0 / (1.0324 - 0.19077 * Math.log10(diff) + 0.15456 * Math.log10(heightCm)) - 450.0;
            } else {
                if (hipCm <= 45f) return -1f;
                double sum = waistCm + hipCm - neckCm;
                if (sum <= 15.0) return -1f;
                bf = 495.0 / (1.29579 - 0.35004 * Math.log10(sum) + 0.22100 * Math.log10(heightCm)) - 450.0;
            }
            if (!Double.isFinite(bf) || bf < 2.0 || bf > 68.0) return -1f;
            return round1(clamp((float) bf, 3.0f, 65.0f));
        } catch (Throwable ignored) {
            return -1f;
        }
    }

    public static float computeWhtr(float waistCm, float heightCm) {
        if (waistCm <= 30f || heightCm <= 100f) return -1f;
        return round2(waistCm / heightCm);
    }

    public static String whtrCategory(float whtr) {
        if (whtr <= 0f) return "Not measured";
        if (whtr < 0.40f) return "Very lean";
        if (whtr < 0.50f) return "Optimal health";
        if (whtr < 0.60f) return "Elevated risk";
        return "High risk";
    }

    /**
     * Returns {proteinG, carbsG, fatG} for daily nutrition coaching.
     */
    public static int[] computeDailyMacros(int targetKcal, float ffmKg, String mode) {
        int safeKcal = Math.max(1200, Math.min(5500, targetKcal));
        float pMult = "cut".equals(mode) ? 2.15f : ("bulk".equals(mode) ? 1.90f : 2.00f);
        int proteinG = Math.max(65, Math.min(280, Math.round(Math.max(30f, ffmKg) * pMult)));
        int proteinKcal = proteinG * 4;
        float fatShare = "cut".equals(mode) ? 0.25f : 0.27f;
        int fatG = Math.max(35, Math.round((safeKcal * fatShare) / 9.0f));
        int fatKcal = fatG * 9;
        int remKcal = Math.max(160, safeKcal - proteinKcal - fatKcal);
        int carbsG = Math.round(remKcal / 4.0f);
        return new int[]{proteinG, carbsG, fatG};
    }

    /**
     * Unified clinical BMR calculation shared across live scans, historical DAO loads,
     * and cold-start SQLite bootstrap.
     */
    public static int computeClinicalBmr(
            float weightKg,
            float heightCm,
            int age,
            int sex,
            float ffmKg,
            String formula,
            float fallbackVendorBmr
    ) {
        if ("vendor".equals(formula) && fallbackVendorBmr >= 700f) {
            return Math.max(700, Math.min(4500, Math.round(fallbackVendorBmr)));
        }
        double bmr;
        if ("mifflin".equals(formula)) {
            bmr = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age) + (sex == 1 ? 5.0 : -161.0);
        } else if ("cunningham".equals(formula)) {
            bmr = 500.0 + (22.0 * ffmKg);
        } else {
            bmr = 370.0 + (21.6 * ffmKg);
        }
        return Math.max(700, Math.min(4500, (int) Math.round(bmr)));
    }

    /**
     * Calendar-day 7-day EMA goal ETA projection (in days from today).
     * Returns 0 if already at target, -1 if trend is flat/opposite or span < 2 days,
     * or positive estimated days to reach targetKg based on real elapsed calendar days.
     */
    public static long computeEmaEtaDays(long[] tsSec, float[] weightsKg, float targetKg) {
        if (tsSec == null || weightsKg == null || tsSec.length < 3 || tsSec.length != weightsKg.length) {
            return -1L;
        }
        int n = tsSec.length;
        float currentW = weightsKg[n - 1];
        double rem = targetKg - currentW;
        if (Math.abs(rem) < 0.2) return 0L;

        double spanDays = (tsSec[n - 1] - tsSec[0]) / 86400.0;
        if (spanDays < 2.0) return -1L;

        // Unbiased OLS linear regression over real elapsed calendar days (handles daily, 2x/day, or weekly cadence).
        double sumX = 0.0, sumY = 0.0;
        long t0 = tsSec[0];
        for (int i = 0; i < n; i++) {
            sumX += (tsSec[i] - t0) / 86400.0;
            sumY += weightsKg[i];
        }
        double meanX = sumX / n;
        double meanY = sumY / n;
        double num = 0.0, den = 0.0;
        for (int i = 0; i < n; i++) {
            double dx = ((tsSec[i] - t0) / 86400.0) - meanX;
            num += dx * (weightsKg[i] - meanY);
            den += dx * dx;
        }
        if (den < 1e-6) return -1L;
        double slopePerDay = num / den;
        if ((rem < 0.0 && slopePerDay < -0.015) || (rem > 0.0 && slopePerDay > 0.015)) {
            return Math.min(3650L, Math.max(1L, Math.round(rem / slopePerDay)));
        }
        return -1L;
    }

    public static String formatEmaEtaLine(
            java.util.List<MovingLifeWidgetBridge.WeighInEntry> history,
            float currentKg,
            float targetKg,
            long endSec
    ) {
        if (history != null && history.size() >= 3) {
            int start = Math.max(0, history.size() - 30);
            int len = history.size() - start;
            long[] ts = new long[len];
            float[] ws = new float[len];
            for (int i = 0; i < len; i++) {
                MovingLifeWidgetBridge.WeighInEntry e = history.get(start + i);
                ts[i] = e.tsSec;
                ws[i] = e.weightKg;
            }
            String line = formatEtaFromSeries(ts, ws, currentKg, targetKg, endSec, "You've reached your target weight!");
            if (line != null) return line;
        }
        return "Target date: " + formatLocalDate(endSec) + " · Follow daily calorie target";
    }

    public static String formatFatEmaEtaLine(
            java.util.List<MovingLifeWidgetBridge.WeighInEntry> history,
            float currentFatPct,
            float targetFatPct,
            long endSec
    ) {
        if (history != null && history.size() >= 3) {
            int start = Math.max(0, history.size() - 30);
            long[] ts = new long[history.size() - start];
            float[] fs = new float[history.size() - start];
            int n = 0;
            for (int i = start; i < history.size(); i++) {
                MovingLifeWidgetBridge.WeighInEntry e = history.get(i);
                if (e.fatPct > 1f && e.tsSec > 0L) {
                    ts[n] = e.tsSec;
                    fs[n] = e.fatPct;
                    n++;
                }
            }
            if (n >= 3) {
                String line = formatEtaFromSeries(
                        java.util.Arrays.copyOf(ts, n), java.util.Arrays.copyOf(fs, n),
                        currentFatPct, targetFatPct, endSec, "You've reached your target!");
                if (line != null) return line;
            }
        }
        return "Target date: " + formatLocalDate(endSec) + " · Follow daily calorie target";
    }

    private static String formatEtaFromSeries(
            long[] ts, float[] vals, float current, float target, long endSec, String reachedText
    ) {
        java.time.format.DateTimeFormatter fmt =
                java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);
        java.time.LocalDate deadline = java.time.Instant.ofEpochSecond(endSec)
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        if (Math.abs(target - current) < 0.2f) {
            return reachedText;
        }
        long days = computeEmaEtaDays(ts, vals, target);
        if (days == 0L) return reachedText;
        if (days > 0L) {
            java.time.LocalDate eta = java.time.LocalDate.now().plusDays(days);
            long diff = deadline.toEpochDay() - eta.toEpochDay();
            String vs = diff >= 0 ? (diff + "d ahead of schedule") : ((-diff) + "d behind schedule");
            return "Est. " + eta.format(fmt) + " (" + vs + ")";
        }
        return null;
    }

    private static String formatLocalDate(long endSec) {
        java.time.format.DateTimeFormatter fmt =
                java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);
        return java.time.Instant.ofEpochSecond(endSec)
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate().format(fmt);
    }

    public static void prepareInfo(Object infoObj) {
        if (infoObj == null) return;
        try {
            String regionMode = readRegionMode();
            if ("locale".equals(regionMode)) {
                String currentNat = getStringField(infoObj, "bhNationality");
                if (currentNat == null || currentNat.isEmpty() || "CN".equalsIgnoreCase(currentNat)) {
                    String country = Locale.getDefault().getCountry();
                    if (country != null && !country.isEmpty()) {
                        setField(infoObj, "bhNationality", country.toUpperCase(Locale.US));
                    }
                }
            }

            int overrideLevel = parseActivityLevelOverride(effectiveActivityLevel());
            if (overrideLevel >= 0) {
                setField(infoObj, "bhActivityLevel", overrideLevel);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void refineEightElectrodeResult(Object infoObj, Object resObj) {
        if (infoObj == null || resObj == null) return;
        try {
            int status = getIntField(resObj, "result", -1);
            if (status != 0 && getFloatField(resObj, "bhBodyFatRate", 0f) <= 0f) return;

            float weightKg = getFloatField(infoObj, "bhWeightKg", 0f);
            float heightCm = getFloatField(infoObj, "bhHeightCm", 0f);
            int age = getIntField(infoObj, "bhAge", 30);
            int sex = getIntField(infoObj, "bhSex", 1);
            int actLevel = getIntField(infoObj, "bhActivityLevel", 1);
            if (weightKg <= 5f || weightKg > 400f || heightCm <= 50f || heightCm > 260f) return;

            float heightM = heightCm / 100f;
            float exactBmi = round1(weightKg / (heightM * heightM));
            setField(resObj, "bhBMI", exactBmi);
            setField(resObj, "bhIdealWeightKg", round1(22.0f * heightM * heightM));

            float origFatRate = getFloatField(resObj, "bhBodyFatRate", 0f);
            if (origFatRate <= 1f || origFatRate >= 75f) return;

            float offset = effectiveFatOffsetPct();
            float newFatRate = clamp(origFatRate + offset, 3f, 70f);
            float origFatKg = getFloatField(resObj, "bhBodyFatKg", weightKg * (origFatRate / 100f));
            float newFatKg = weightKg * (newFatRate / 100f);
            float newFfmKg = Math.max(weightKg - newFatKg, 5f);

            setField(resObj, "bhBodyFatRate", round1(newFatRate));
            setField(resObj, "bhBodyFatKg", round2(newFatKg));
            setField(resObj, "bhBodyFatFreeMassKg", round2(newFfmKg));

            // Keep segmental fat & muscle ratios consistent if a calibration offset was applied.
            if (Math.abs(newFatRate - origFatRate) >= 0.05f && origFatKg > 0.1f) {
                float origFfm = Math.max(weightKg - origFatKg, 5f);
                float fatScale = newFatKg / origFatKg;
                float ffmScale = newFfmKg / origFfm;

                scaleFloatField(resObj, "bhMuscleKg", ffmScale, 2);
                scaleFloatField(resObj, "bhSkeletalMuscleKg", ffmScale, 2);
                scaleFloatField(resObj, "bhWaterKg", ffmScale, 2);
                scaleFloatField(resObj, "bhProteinKg", ffmScale, 2);
                scaleFloatField(resObj, "bhBodyFatSubCutKg", fatScale, 2);

                setField(resObj, "bhMuscleRate", round1((getFloatField(resObj, "bhMuscleKg", 0f) / weightKg) * 100f));
                setField(resObj, "bhSkeletalMuscleRate", round1((getFloatField(resObj, "bhSkeletalMuscleKg", 0f) / weightKg) * 100f));
                setField(resObj, "bhWaterRate", round1((getFloatField(resObj, "bhWaterKg", 0f) / weightKg) * 100f));
                setField(resObj, "bhProteinRate", round1((getFloatField(resObj, "bhProteinKg", 0f) / weightKg) * 100f));
                setField(resObj, "bhBodyFatSubCutRate", round1((getFloatField(resObj, "bhBodyFatSubCutKg", 0f) / weightKg) * 100f));

                String[] segFatKg = {"bhBodyFatKgLeftArm", "bhBodyFatKgRightArm", "bhBodyFatKgLeftLeg", "bhBodyFatKgRightLeg", "bhBodyFatKgTrunk"};
                String[] segFatRate = {"bhBodyFatRateLeftArm", "bhBodyFatRateRightArm", "bhBodyFatRateLeftLeg", "bhBodyFatRateRightLeg", "bhBodyFatRateTrunk"};
                String[] segMuscleKg = {"bhMuscleKgLeftArm", "bhMuscleKgRightArm", "bhMuscleKgLeftLeg", "bhMuscleKgRightLeg", "bhMuscleKgTrunk"};
                for (String f : segFatKg) scaleFloatField(resObj, f, fatScale, 2);
                for (String f : segFatRate) scaleFloatField(resObj, f, fatScale, 1);
                for (String f : segMuscleKg) scaleFloatField(resObj, f, ffmScale, 2);
            }

            applyClinicalEnergy(resObj, weightKg, heightCm, age, sex, actLevel, newFfmKg);
            refineAndPublishClinicalMetrics(resObj, true, weightKg, heightCm, age, sex, actLevel, newFatRate, newFfmKg);

            float muscleRate = getFloatField(resObj, "bhMuscleRate", 0f);
            MovingLifeWidgetBridge.recordMeasurement(weightKg, newFatRate, muscleRate, exactBmi, getIntField(resObj, "bhBMR", 0));
        } catch (Throwable ignored) {
        }
    }

    public static void refineFourElectrodeResult(Object infoObj, Object resObj) {
        if (infoObj == null || resObj == null) return;
        try {
            int status = getIntField(resObj, "result", -1);
            if (status != 0 && getFloatField(resObj, "bhBodyFatRate", 0f) <= 0f) return;

            float weightKg = getFloatField(infoObj, "bhWeightKg", 0f);
            float heightCm = getFloatField(infoObj, "bhHeightCm", 0f);
            int age = getIntField(infoObj, "bhAge", 30);
            int sex = getIntField(infoObj, "bhSex", 1);
            int actLevel = getIntField(infoObj, "bhActivityLevel", 1);
            if (weightKg <= 5f || weightKg > 400f || heightCm <= 50f || heightCm > 260f) return;

            float heightM = heightCm / 100f;
            float exactBmi = round1(weightKg / (heightM * heightM));
            setField(resObj, "bhBMI", exactBmi);
            setField(resObj, "bhIdealWeightKg", round1(22.0f * heightM * heightM));

            float origFatRate = getFloatField(resObj, "bhBodyFatRate", 0f);
            if (origFatRate <= 1f || origFatRate >= 75f) return;

            float modelFatRate = origFatRate;
            String fourModel = readFourEleModel();
            float res50 = getFloatField(resObj, "bhRes", 0f);
            if (("sun2003".equals(fourModel) || "blend".equals(fourModel)) && res50 >= 250f && res50 <= 1200f) {
                float sunFfm = computeSun2003Ffm(weightKg, heightCm, res50, sex);
                if (sunFfm > 10f && sunFfm < weightKg * 0.96f) {
                    float sunFatRate = clamp(((weightKg - sunFfm) / weightKg) * 100f, 3f, 70f);
                    modelFatRate = "sun2003".equals(fourModel) ? sunFatRate : (origFatRate + sunFatRate) * 0.5f;
                }
            }

            float offset = effectiveFatOffsetPct();
            float newFatRate = clamp(modelFatRate + offset, 3f, 70f);
            float origFatKg = getFloatField(resObj, "bhBodyFatKg", weightKg * (origFatRate / 100f));
            float newFatKg = weightKg * (newFatRate / 100f);
            float newFfmKg = Math.max(weightKg - newFatKg, 5f);

            setField(resObj, "bhBodyFatRate", round1(newFatRate));
            setField(resObj, "bhBodyFatKg", round2(newFatKg));
            setField(resObj, "bhBodyFatFreeMassKg", round2(newFfmKg));

            if (Math.abs(newFatRate - origFatRate) >= 0.05f && origFatKg > 0.1f) {
                float origFfm = Math.max(weightKg - origFatKg, 5f);
                float fatScale = newFatKg / origFatKg;
                float ffmScale = newFfmKg / origFfm;

                scaleFloatField(resObj, "bhMuscleKg", ffmScale, 2);
                scaleFloatField(resObj, "bhSkeletalMuscleKg", ffmScale, 2);
                scaleFloatField(resObj, "bhWaterKg", ffmScale, 2);
                scaleFloatField(resObj, "bhProteinKg", ffmScale, 2);
                scaleFloatField(resObj, "bhBodyFatSubCutKg", fatScale, 2);

                setField(resObj, "bhMuscleRate", round1((getFloatField(resObj, "bhMuscleKg", 0f) / weightKg) * 100f));
                setField(resObj, "bhSkeletalMuscleRate", round1((getFloatField(resObj, "bhSkeletalMuscleKg", 0f) / weightKg) * 100f));
                setField(resObj, "bhWaterRate", round1((getFloatField(resObj, "bhWaterKg", 0f) / weightKg) * 100f));
                setField(resObj, "bhProteinRate", round1((getFloatField(resObj, "bhProteinKg", 0f) / weightKg) * 100f));
                setField(resObj, "bhBodyFatSubCutRate", round1((getFloatField(resObj, "bhBodyFatSubCutKg", 0f) / weightKg) * 100f));
            }

            applyClinicalEnergy(resObj, weightKg, heightCm, age, sex, actLevel, newFfmKg);
            refineAndPublishClinicalMetrics(resObj, false, weightKg, heightCm, age, sex, actLevel, newFatRate, newFfmKg);

            float muscleRate = getFloatField(resObj, "bhMuscleRate", 0f);
            MovingLifeWidgetBridge.recordMeasurement(weightKg, newFatRate, muscleRate, exactBmi, getIntField(resObj, "bhBMR", 0));
        } catch (Throwable ignored) {
        }
    }

    /**
     * Non-destructively refines historical SWeight rows as GreenDAO loads them from SQLite.
     * Pre-patch rows receive optional 4-electrode model & fatOffsetPct once; all rows get
     * idempotent exact BMI, clinical BMR, and clinical AMR.
     */
    public static void refineLoadedSWeight(Object sWeightObj) {
        if (sWeightObj == null) return;
        try {
            float weightKg = invokeFloatGetter(sWeightObj, "getWeight", 0f);
            if (weightKg <= 5f || weightKg > 400f) return;

            Object ext = invokeObjGetter(sWeightObj, "getWeightExtendData");
            if (ext == null) return;

            int heightCmInt = getDeclaredIntField(ext, "height", 0);
            if (heightCmInt <= 50 || heightCmInt > 260) return;
            float heightCm = (float) heightCmInt;
            float heightM = heightCm / 100f;
            int age = getDeclaredIntField(ext, "age", 30);
            int sex = getDeclaredIntField(ext, "sex", 1);
            int actLevel = getDeclaredIntField(ext, "activity", 1);
            int overrideAct = parseActivityLevelOverride(effectiveActivityLevel());
            if (overrideAct >= 0) actLevel = overrideAct;

            float exactBmi = round1(weightKg / (heightM * heightM));
            setDeclaredField(sWeightObj, "bmi", exactBmi);

            float origFatRate = invokeFloatGetter(sWeightObj, "getFat", 0f);
            if (origFatRate <= 1f || origFatRate >= 75f) return;

            long rawTs = invokeLongGetter(sWeightObj, "getTimestamp", 0L);
            long tsSec = rawTs > 1_000_000_000_000L ? (rawTs / 1000L) : rawTs;
            long firstPatchTs = MovingLifeWidgetBridge.getFirstPatchTimestampSec();
            boolean isPrePatch = tsSec > 0L && firstPatchTs > 0L && tsSec < firstPatchTs;

            float newFatRate = origFatRate;
            if (isPrePatch) {
                boolean isHand = invokeBoolGetter(sWeightObj, "isHand", false);
                if (!isHand) {
                    double res50 = invokeDoubleGetter(sWeightObj, "getLfRfImpedance", 0.0);
                    String fourModel = readFourEleModel();
                    if (("sun2003".equals(fourModel) || "blend".equals(fourModel)) && res50 >= 250.0 && res50 <= 1200.0) {
                        float sunFfm = computeSun2003Ffm(weightKg, heightCm, (float) res50, sex);
                        if (sunFfm > 10f && sunFfm < weightKg * 0.96f) {
                            float sunFatRate = clamp(((weightKg - sunFfm) / weightKg) * 100f, 3f, 70f);
                            newFatRate = "sun2003".equals(fourModel) ? sunFatRate : (origFatRate + sunFatRate) * 0.5f;
                        }
                    }
                }
                float offset = effectiveFatOffsetPct();
                newFatRate = clamp(newFatRate + offset, 3f, 70f);
            }

            float origFfmKg = Math.max(weightKg * (1f - origFatRate / 100f), 5f);
            float newFfmKg = Math.max(weightKg * (1f - newFatRate / 100f), 5f);

            if (isPrePatch && Math.abs(newFatRate - origFatRate) >= 0.05f) {
                float ffmScale = newFfmKg / origFfmKg;
                setDeclaredField(sWeightObj, "fat", round1(newFatRate));
                float origMuscle = invokeFloatGetter(sWeightObj, "getMuscle", 0f);
                if (origMuscle > 0f) setDeclaredField(sWeightObj, "muscle", round1(origMuscle * ffmScale));
                float origMoisture = invokeFloatGetter(sWeightObj, "getMoisture", 0f);
                if (origMoisture > 0f) setDeclaredField(sWeightObj, "moisture", round1(origMoisture * ffmScale));
            }

            String formula = effectiveBmrFormula();
            int bmrInt = (int) invokeFloatGetter(sWeightObj, "getBmr", 0f);
            int amrInt = (int) invokeFloatGetter(sWeightObj, "getAmr", 0f);
            if (!"vendor".equals(formula)) {
                double bmr;
                if ("mifflin".equals(formula)) {
                    boolean isMale = (sex == 1);
                    bmr = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age) + (isMale ? 5.0 : -161.0);
                } else if ("cunningham".equals(formula)) {
                    bmr = 500.0 + (22.0 * newFfmKg);
                } else {
                    bmr = 370.0 + (21.6 * newFfmKg);
                }
                bmrInt = Math.max(700, Math.min(4500, (int) Math.round(bmr)));
                amrInt = Math.max(bmrInt, Math.min(7000, (int) Math.round(bmrInt * activityMultiplier(actLevel))));
                setDeclaredField(sWeightObj, "bmr", (float) bmrInt);
                setDeclaredField(sWeightObj, "amr", (float) amrInt);
            }
            if (bmrInt <= 0) bmrInt = Math.max(700, (int) Math.round(370.0 + 21.6 * newFfmKg));
            if (amrInt <= 0) amrInt = (int) Math.round(bmrInt * activityMultiplier(actLevel));

            float boneKg = invokeFloatGetter(sWeightObj, "getBoneWeight", 0f);
            if (boneKg <= 0.3f) {
                float bonePctSaved = invokeFloatGetter(sWeightObj, "getBone", 0f);
                boneKg = bonePctSaved > 0.5f ? (weightKg * bonePctSaved / 100f) : defaultBoneKg(newFfmKg, sex);
            }
            float waterPct = invokeFloatGetter(sWeightObj, "getMoisture", 0f);
            float waterKg = waterPct > 15f ? (weightKg * waterPct / 100f) : (newFfmKg * 0.732f);
            float[] comp = conserveFourCompartment(weightKg, newFfmKg, waterKg, boneKg, sex);
            float finalWaterPct = round1((comp[0] / weightKg) * 100f);
            float finalBonePct = round1((comp[1] / weightKg) * 100f);
            float finalProteinPct = round1((comp[2] / weightKg) * 100f);

            float normFfmi = computeNormFfmi(newFfmKg, heightM);
            float smi = round2((newFfmKg * 0.45f) / (heightM * heightM));
            float bsa = computeMostellerBsa(heightCm, weightKg);
            float ci = computeSolidCardiacIndex(0f, bsa, age, sex);
            int vfal = Math.max(1, (int) invokeFloatGetter(sWeightObj, "getVisceralFat", 5f));

            int metaAge = computeMetabolicAge(age, bmrInt, newFfmKg, sex);
            int boneAge = computeBoneAge(age, comp[1], newFfmKg, sex);
            int muscleAge = computeMuscleAge(age, normFfmi, sex);
            int bodyScore = computeBodyScore(newFatRate, normFfmi, vfal, finalWaterPct, exactBmi, sex);
            int bodyAge = computeBodyAge(age, metaAge, muscleAge, newFatRate, vfal, sex);
            setDeclaredField(sWeightObj, "bodyScore", bodyScore);

            int hrMax = (int) Math.round(208.0 - 0.7 * Math.max(10, Math.min(95, age)));
            int hrLow = (int) Math.round(hrMax * 0.60);
            int hrHigh = (int) Math.round(hrMax * 0.70);

            String rowUid = invokeStringGetter(sWeightObj, "getUserId");
            if (!MovingLifeWidgetBridge.isActiveUser(rowUid)) {
                return;
            }

            MovingLifeWidgetBridge.recordInsights(
                    tsSec, age, metaAge, boneAge, muscleAge, bodyScore,
                    normFfmi, smi, ci, bsa, hrLow, hrHigh,
                    finalWaterPct, finalProteinPct, finalBonePct, round2(newFfmKg), amrInt
            );

            float muscleRate = invokeFloatGetter(sWeightObj, "getMuscle", 0f);
            float muscleKgEst = muscleRate > 1f ? (weightKg * muscleRate / 100f) : (newFfmKg * 0.78f);
            publishExtendedComparisons(
                    tsSec, null, false, weightKg, newFatRate, muscleKgEst,
                    newFfmKg, comp[0], 0f, age, sex, actLevel, normFfmi, ci, vfal, exactBmi, bodyAge
            );

            // Capture 8-electrode historical segments & multi-point weight history for Fitness Lab.
            MovingLifeWidgetBridge.recordHistorySample(tsSec, weightKg);
            float hLArmM = invokeFloatGetter(sWeightObj, "getMuscleWeightLeftArm", 0f);
            float hRArmM = invokeFloatGetter(sWeightObj, "getMuscleWeightRightArm", 0f);
            float hLLegM = invokeFloatGetter(sWeightObj, "getMuscleWeightLeftLeg", 0f);
            float hRLegM = invokeFloatGetter(sWeightObj, "getMuscleWeightRightLeg", 0f);
            float hTrunkM = invokeFloatGetter(sWeightObj, "getMuscleWeightTrunk", 0f);
            if (hLArmM > 0.1f || hTrunkM > 1f) {
                MovingLifeWidgetBridge.recordSegments(
                        tsSec,
                        hLArmM, hRArmM, hLLegM, hRLegM, hTrunkM,
                        invokeFloatGetter(sWeightObj, "getFatWeightLeftArm", 0f),
                        invokeFloatGetter(sWeightObj, "getFatWeightRightArm", 0f),
                        invokeFloatGetter(sWeightObj, "getFatWeightLeftLeg", 0f),
                        invokeFloatGetter(sWeightObj, "getFatWeightRightLeg", 0f),
                        invokeFloatGetter(sWeightObj, "getFatWeightTrunk", 0f)
                );
            }

            MovingLifeWidgetBridge.seedIfEmpty(weightKg, round1(newFatRate), muscleRate, exactBmi, bmrInt);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Publishes full clinical metrics & 6 body ages directly from a raw SWEIGHT SQLite row
     * on first app launch so Fitness Lab and widgets are populated immediately.
     */
    public static void publishFromDbRow(
            long tsSec,
            float weightKg,
            float rawFatRate,
            float rawWaterPct,
            float rawMusclePct,
            float rawBone,
            float rawBmr,
            float rawAmr,
            int heightCmInt,
            int age,
            int sex,
            int actLevel,
            double res50
    ) {
        publishFromDbRow(tsSec, weightKg, rawFatRate, rawWaterPct, rawMusclePct, rawBone,
                rawBmr, rawAmr, heightCmInt, age, sex, actLevel, res50, 0, -1f, -1f);
    }

    public static void publishFromDbRow(
            long tsSec,
            float weightKg,
            float rawFatRate,
            float rawWaterPct,
            float rawMusclePct,
            float rawBone,
            float rawBmr,
            float rawAmr,
            int heightCmInt,
            int age,
            int sex,
            int actLevel,
            double res50,
            int rawVfal,
            float armSymPct,
            float legSymPct
    ) {
        if (weightKg <= 5f || weightKg > 400f || heightCmInt <= 50 || heightCmInt > 260) return;
        try {
            int overrideAct = parseActivityLevelOverride(effectiveActivityLevel());
            if (overrideAct >= 0) actLevel = overrideAct;
            float heightCm = (float) heightCmInt;
            float heightM = heightCm / 100f;
            float exactBmi = round1(weightKg / (heightM * heightM));

            float baseFatRate = (rawFatRate > 1f && rawFatRate < 75f)
                    ? rawFatRate
                    : clamp((1.20f * exactBmi) + (0.23f * age) - (10.8f * (sex == 1 ? 1f : 0f)) - 5.4f, 6f, 55f);
            float fatRate = clamp(baseFatRate + effectiveFatOffsetPct(), 3f, 70f);
            float ffmKg = Math.max(weightKg * (1f - fatRate / 100f), 5f);

            int bmrInt = computeClinicalBmr(weightKg, heightCm, age, sex, ffmKg, effectiveBmrFormula(), rawBmr);
            int amrInt = Math.max(bmrInt, Math.min(7000, (int) Math.round(bmrInt * activityMultiplier(actLevel))));

            float boneKg = (rawBone > 0.8f && rawBone < 8f) ? rawBone
                    : (rawBone > 0.5f && rawBone <= 12f ? (weightKg * rawBone / 100f) : defaultBoneKg(ffmKg, sex));
            float waterKg = rawWaterPct > 15f ? (weightKg * rawWaterPct / 100f) : (ffmKg * 0.732f);
            float[] comp = conserveFourCompartment(weightKg, ffmKg, waterKg, boneKg, sex);
            float finalWaterPct = round1((comp[0] / weightKg) * 100f);
            float finalBonePct = round1((comp[1] / weightKg) * 100f);
            float finalProteinPct = round1((comp[2] / weightKg) * 100f);

            float normFfmi = computeNormFfmi(ffmKg, heightM);
            float smi = round2((ffmKg * 0.45f) / (heightM * heightM));
            float bsa = computeMostellerBsa(heightCm, weightKg);
            float ci = computeSolidCardiacIndex(0f, bsa, age, sex);
            int vfal = (rawVfal >= 1 && rawVfal <= 35)
                    ? rawVfal
                    : Math.max(1, Math.min(25, Math.round(Math.max(1f, (exactBmi - 16f) * 0.9f))));

            int metaAge = computeMetabolicAge(age, bmrInt, ffmKg, sex);
            int boneAge = computeBoneAge(age, comp[1], ffmKg, sex);
            int muscleAge = computeMuscleAge(age, normFfmi, sex);
            int bodyScore = computeBodyScore(fatRate, normFfmi, vfal, finalWaterPct, exactBmi, sex);
            int bodyAge = computeBodyAge(age, metaAge, muscleAge, fatRate, vfal, sex);

            int hrMax = (int) Math.round(208.0 - 0.7 * Math.max(10, Math.min(95, age)));
            int hrLow = (int) Math.round(hrMax * 0.60);
            int hrHigh = (int) Math.round(hrMax * 0.70);

            MovingLifeWidgetBridge.recordInsights(
                    tsSec, age, metaAge, boneAge, muscleAge, bodyScore,
                    normFfmi, smi, ci, bsa, hrLow, hrHigh,
                    finalWaterPct, finalProteinPct, finalBonePct, round2(ffmKg), amrInt
            );

            float muscleKgEst = rawMusclePct > 5f ? (weightKg * rawMusclePct / 100f) : (ffmKg * 0.78f);
            publishExtendedComparisons(
                    tsSec, null, false, weightKg, fatRate, muscleKgEst,
                    ffmKg, comp[0], 0f, age, sex, actLevel, normFfmi, ci, vfal, exactBmi, bodyAge,
                    armSymPct, legSymPct
            );
            float effMusclePct = rawMusclePct > 5f ? rawMusclePct : round1((muscleKgEst / weightKg) * 100f);
            MovingLifeWidgetBridge.writeLatestMeasurement(tsSec, weightKg, round1(fatRate), effMusclePct, exactBmi, bmrInt);
        } catch (Throwable ignored) {
        }
    }

    private static void refineAndPublishClinicalMetrics(
            Object resObj,
            boolean isEight,
            float weightKg,
            float heightCm,
            int age,
            int sex,
            int actLevel,
            float fatRate,
            float ffmKg
    ) {
        float heightM = heightCm / 100f;
        float exactBmi = round1(weightKg / (heightM * heightM));

        // 1. 4-compartment conservation (Water + Bone + Protein == FFM)
        float rawWaterKg = getFloatField(resObj, "bhWaterKg", 0f);
        float rawBoneKg = getFloatField(resObj, "bhBoneKg", 0f);
        float[] comp = conserveFourCompartment(weightKg, ffmKg, rawWaterKg, rawBoneKg, sex);
        float waterKg = comp[0];
        float boneKg = comp[1];
        float proteinKg = comp[2];

        setField(resObj, "bhWaterKg", round2(waterKg));
        setField(resObj, "bhWaterRate", round1((waterKg / weightKg) * 100f));
        setField(resObj, "bhBoneKg", round2(boneKg));
        setField(resObj, "bhBoneRate", round1((boneKg / weightKg) * 100f));
        setField(resObj, "bhProteinKg", round2(proteinKg));
        setField(resObj, "bhProteinRate", round1((proteinKg / weightKg) * 100f));

        if (isEight) {
            float icw = getFloatField(resObj, "bhWaterICWKg", 0f);
            float ecw = getFloatField(resObj, "bhWaterECWKg", 0f);
            if (icw > 1f && ecw > 1f) {
                float sum = icw + ecw;
                setField(resObj, "bhWaterICWKg", round2(waterKg * (icw / sum)));
                setField(resObj, "bhWaterECWKg", round2(waterKg * (ecw / sum)));
            } else {
                setField(resObj, "bhWaterICWKg", round2(waterKg * 0.62f));
                setField(resObj, "bhWaterECWKg", round2(waterKg * 0.38f));
            }
        }

        // 2. Exact SMI & Normalized FFMI
        float normFfmi = computeNormFfmi(ffmKg, heightM);
        float smi;
        if (isEight) {
            float armL = getFloatField(resObj, "bhMuscleKgLeftArm", 0f);
            float armR = getFloatField(resObj, "bhMuscleKgRightArm", 0f);
            float legL = getFloatField(resObj, "bhMuscleKgLeftLeg", 0f);
            float legR = getFloatField(resObj, "bhMuscleKgRightLeg", 0f);
            float asm = armL + armR + legL + legR;
            smi = asm > 2f ? round2(asm / (heightM * heightM)) : round2((ffmKg * 0.45f) / (heightM * heightM));
            setField(resObj, "bhSMI", smi);

            float waist = getFloatField(resObj, "bhWaistCircumference", 0f);
            float hip = getFloatField(resObj, "bhHipCircumference", 0f);
            if (waist > 30f && hip > 40f) {
                setField(resObj, "bhWHR", round2(waist / hip));
            }
        } else {
            smi = round2((ffmKg * 0.45f) / (heightM * heightM));
        }

        // 3. Solid Cardiac Index (Mosteller BSA-anchored)
        float bsa = computeMostellerBsa(heightCm, weightKg);
        float rawCi = getFloatField(resObj, "bhCI", 0f);
        float ci = computeSolidCardiacIndex(rawCi, bsa, age, sex);
        setField(resObj, "bhCI", ci);

        // 4. Tanaka (2001) Zone 2 Fat-Burning Heart Rate
        int hrMax = (int) Math.round(208.0 - 0.7 * Math.max(10, Math.min(95, age)));
        int hrLow = (int) Math.round(hrMax * 0.60);
        int hrHigh = (int) Math.round(hrMax * 0.70);
        setField(resObj, "bhFatBurningHeartRateLow", hrLow);
        setField(resObj, "bhFatBurningHeartRateHigh", hrHigh);

        // 5. Body Score + Body Age + Fun Ages (Metabolic / Bone / Muscle)
        int bmrInt = getIntField(resObj, "bhBMR", (int) Math.round(370.0 + 21.6 * ffmKg));
        int amrInt = getIntField(resObj, "bhAMR", (int) Math.round(bmrInt * activityMultiplier(actLevel)));
        int vfal = Math.max(1, getIntField(resObj, "bhVFAL", 5));

        int metaAge = computeMetabolicAge(age, bmrInt, ffmKg, sex);
        int boneAge = computeBoneAge(age, boneKg, ffmKg, sex);
        int muscleAge = computeMuscleAge(age, normFfmi, sex);
        int bodyScore = computeBodyScore(fatRate, normFfmi, vfal, (waterKg / weightKg) * 100f, exactBmi, sex);
        int bodyAge = computeBodyAge(age, metaAge, muscleAge, fatRate, vfal, sex);

        setField(resObj, "bhBodyScore", bodyScore);
        setField(resObj, "bhBodyAge", bodyAge);

        long nowSec = System.currentTimeMillis() / 1000L;
        MovingLifeWidgetBridge.recordInsights(
                nowSec,
                age, metaAge, boneAge, muscleAge, bodyScore,
                normFfmi, smi, ci, bsa, hrLow, hrHigh,
                round1((waterKg / weightKg) * 100f),
                round1((proteinKg / weightKg) * 100f),
                round1((boneKg / weightKg) * 100f),
                round2(ffmKg),
                amrInt
        );

        float muscleKg = getFloatField(resObj, "bhMuscleKg", ffmKg * 0.78f);
        float ecwKg = isEight ? getFloatField(resObj, "bhWaterECWKg", 0f) : 0f;
        publishExtendedComparisons(
                nowSec, resObj, isEight, weightKg, fatRate, muscleKg,
                ffmKg, waterKg, ecwKg, age, sex, actLevel, normFfmi, ci, vfal, exactBmi, bodyAge
        );
        MovingLifeWidgetBridge.recordHistorySample(nowSec, weightKg);
        if (isEight) {
            MovingLifeWidgetBridge.recordSegments(
                    nowSec,
                    getFloatField(resObj, "bhMuscleKgLeftArm", 0f),
                    getFloatField(resObj, "bhMuscleKgRightArm", 0f),
                    getFloatField(resObj, "bhMuscleKgLeftLeg", 0f),
                    getFloatField(resObj, "bhMuscleKgRightLeg", 0f),
                    getFloatField(resObj, "bhMuscleKgTrunk", 0f),
                    getFloatField(resObj, "bhBodyFatKgLeftArm", 0f),
                    getFloatField(resObj, "bhBodyFatKgRightArm", 0f),
                    getFloatField(resObj, "bhBodyFatKgLeftLeg", 0f),
                    getFloatField(resObj, "bhBodyFatKgRightLeg", 0f),
                    getFloatField(resObj, "bhBodyFatKgTrunk", 0f)
            );
        }
    }

    private static void publishExtendedComparisons(
            long tsSec,
            Object resObj,
            boolean isEight,
            float weightKg,
            float fatRate,
            float muscleKg,
            float ffmKg,
            float waterKg,
            float ecwKg,
            int age,
            int sex,
            int actLevel,
            float normFfmi,
            float ci,
            int vfal,
            float bmi,
            int bodyAge
    ) {
        publishExtendedComparisons(tsSec, resObj, isEight, weightKg, fatRate, muscleKg, ffmKg, waterKg,
                ecwKg, age, sex, actLevel, normFfmi, ci, vfal, bmi, bodyAge, -1f, -1f);
    }

    private static void publishExtendedComparisons(
            long tsSec,
            Object resObj,
            boolean isEight,
            float weightKg,
            float fatRate,
            float muscleKg,
            float ffmKg,
            float waterKg,
            float ecwKg,
            int age,
            int sex,
            int actLevel,
            float normFfmi,
            float ci,
            int vfal,
            float bmi,
            int bodyAge,
            float presetArmSym,
            float presetLegSym
    ) {
        float ecwTbw = (ecwKg > 0.5f && waterKg > 1f) ? clamp(ecwKg / waterKg, 0.30f, 0.48f) : 0.382f;
        int hydrationAge = computeHydrationAge(age, waterKg / Math.max(ffmKg, 5f), ecwTbw);
        int cardioAge = computeCardioAge(age, ci, vfal, bmi, sex);

        float armSym = presetArmSym;
        float legSym = presetLegSym;
        if (isEight && resObj != null) {
            float lArm = getFloatField(resObj, "bhMuscleKgLeftArm", 0f);
            float rArm = getFloatField(resObj, "bhMuscleKgRightArm", 0f);
            if (lArm > 0.2f && rArm > 0.2f) {
                armSym = round1((Math.min(lArm, rArm) / Math.max(lArm, rArm)) * 100f);
            }
            float lLeg = getFloatField(resObj, "bhMuscleKgLeftLeg", 0f);
            float rLeg = getFloatField(resObj, "bhMuscleKgRightLeg", 0f);
            if (lLeg > 0.5f && rLeg > 0.5f) {
                legSym = round1((Math.min(lLeg, rLeg) / Math.max(lLeg, rLeg)) * 100f);
            }
        }

        float fatKg = Math.max(1f, weightKg * (fatRate / 100f));
        float mfr = round2(muscleKg / fatKg);
        int fatPctile = computeBodyFatTopPercentile(fatRate, age, sex);
        int ffmiPctile = computeFfmiTopPercentile(normFfmi, sex);
        float waterTargetL = round1(Math.max(1.5f, Math.min(5.0f, weightKg * (0.033f + actLevel * 0.004f))));

        MovingLifeWidgetBridge.recordExtendedComparisons(
                tsSec, sex, bodyAge, hydrationAge, cardioAge,
                round3(ecwTbw), armSym, legSym, mfr, fatPctile, ffmiPctile, waterTargetL
        );
    }

    private static int computeHydrationAge(int age, float ffmHydration, float ecwTbw) {
        int safeAge = Math.max(16, Math.min(85, age));
        double hydDelta = (0.732 - ffmHydration) * 90.0;
        double ecwDelta = (ecwTbw - 0.380) * 140.0;
        return Math.max(16, Math.min(85, (int) Math.round(safeAge + hydDelta + ecwDelta)));
    }

    private static int computeCardioAge(int age, float ci, int vfal, float bmi, int sex) {
        int safeAge = Math.max(16, Math.min(85, age));
        double expectedCi = (sex == 1 ? 3.25 : 3.05) - Math.max(0, safeAge - 25) * 0.012;
        double ciDelta = (expectedCi - ci) * 10.0;
        double vfalDelta = (vfal - 7) * 0.65;
        double bmiDelta = Math.max(0f, bmi - 25f) * 0.5;
        return Math.max(16, Math.min(85, (int) Math.round(safeAge + ciDelta + vfalDelta + bmiDelta)));
    }

    private static int computeBodyFatTopPercentile(float fatRate, int age, int sex) {
        // Approximate NHANES age/sex median body fat % & spread -> Top X% (lower fat = better rank)
        float median = (sex == 1 ? 23.0f : 33.0f) + Math.max(0, age - 25) * 0.12f;
        float sd = sex == 1 ? 6.5f : 7.5f;
        double z = (fatRate - median) / sd;
        int pct = (int) Math.round(50.0 * (1.0 + Math.tanh(0.79788 * z)));
        return Math.max(1, Math.min(99, pct));
    }

    private static int computeFfmiTopPercentile(float normFfmi, int sex) {
        // Higher FFMI = better rank (Top 1% .. Top 99%)
        float median = sex == 1 ? 18.6f : 15.2f;
        float sd = sex == 1 ? 1.8f : 1.5f;
        double z = (median - normFfmi) / sd;
        int pct = (int) Math.round(50.0 * (1.0 + Math.tanh(0.79788 * z)));
        return Math.max(1, Math.min(99, pct));
    }

    private static float round3(float v) {
        return Math.round(v * 1000f) / 1000f;
    }

    private static float defaultBoneKg(float ffmKg, int sex) {
        return ffmKg * (sex == 1 ? 0.044f : 0.040f);
    }

    private static float[] conserveFourCompartment(float weightKg, float ffmKg, float rawWaterKg, float rawBoneKg, int sex) {
        float boneKg = (rawBoneKg >= 1.0f && rawBoneKg <= ffmKg * 0.09f) ? rawBoneKg : defaultBoneKg(ffmKg, sex);
        float minWater = ffmKg * 0.66f;
        float maxWater = ffmKg * 0.78f;
        float waterKg = (rawWaterKg >= minWater && rawWaterKg <= maxWater) ? rawWaterKg : (ffmKg * 0.732f);
        if (waterKg + boneKg >= ffmKg * 0.90f) {
            waterKg = ffmKg * 0.732f;
        }
        float proteinKg = Math.max(ffmKg * 0.12f, ffmKg - waterKg - boneKg);
        return new float[]{waterKg, boneKg, proteinKg};
    }

    private static float computeNormFfmi(float ffmKg, float heightM) {
        float ffmi = ffmKg / (heightM * heightM);
        return round1(ffmi + 6.1f * (1.8f - heightM));
    }

    private static float computeMostellerBsa(float heightCm, float weightKg) {
        return round2((float) Math.sqrt((heightCm * weightKg) / 3600.0));
    }

    private static float computeSolidCardiacIndex(float rawCi, float bsa, int age, int sex) {
        if (rawCi >= 2.2f && rawCi <= 4.6f) return round2(rawCi);
        double base = (sex == 1 ? 3.25 : 3.05) - Math.max(0, age - 25) * 0.012;
        double bsaAdj = (1.85 - bsa) * 0.15;
        return round2((float) Math.max(2.35, Math.min(4.25, base + bsaAdj)));
    }

    private static int computeMetabolicAge(int age, int bmrInt, float ffmKg, int sex) {
        int safeAge = Math.max(16, Math.min(85, age));
        double expectedBmr = 370.0 + 21.6 * ffmKg;
        double ratio = expectedBmr > 100.0 ? (bmrInt / expectedBmr) : 1.0;
        double delta = (1.0 - ratio) * 25.0 + (sex == 1 ? 0.0 : 0.0);
        return Math.max(16, Math.min(85, (int) Math.round(safeAge + delta)));
    }

    private static int computeBoneAge(int age, float boneKg, float ffmKg, int sex) {
        int safeAge = Math.max(16, Math.min(85, age));
        float expectedBone = defaultBoneKg(ffmKg, sex);
        float ratio = expectedBone > 0.5f ? (boneKg / expectedBone) : 1.0f;
        int delta = Math.round((1.0f - ratio) * 28f);
        return Math.max(16, Math.min(85, safeAge + delta));
    }

    private static int computeMuscleAge(int age, float normFfmi, int sex) {
        int safeAge = Math.max(16, Math.min(85, age));
        float targetFfmi = sex == 1 ? 19.5f : 16.0f;
        int delta = Math.round((targetFfmi - normFfmi) * 2.2f);
        return Math.max(16, Math.min(85, safeAge + delta));
    }

    private static int computeBodyAge(int age, int metaAge, int muscleAge, float fatRate, int vfal, int sex) {
        int safeAge = Math.max(16, Math.min(85, age));
        float idealFat = sex == 1 ? 15.0f : 23.0f;
        float fatPenalty = (fatRate - idealFat) * 0.35f;
        float vfalPenalty = (vfal - 6) * 0.55f;
        double raw = (safeAge * 0.40) + (metaAge * 0.30) + (muscleAge * 0.30) + fatPenalty + vfalPenalty;
        return Math.max(Math.max(16, safeAge - 12), Math.min(Math.min(85, safeAge + 15), (int) Math.round(raw)));
    }

    private static int computeBodyScore(float fatRate, float normFfmi, int vfal, float waterPct, float bmi, int sex) {
        float idealFat = sex == 1 ? 15.0f : 23.0f;
        float fatPen = Math.max(0f, Math.abs(fatRate - idealFat) - 3f) * 1.1f;
        float ffmiBonus = Math.min(6f, Math.max(-8f, (normFfmi - (sex == 1 ? 18.5f : 15.5f)) * 1.5f));
        float vfalPen = Math.max(0f, vfal - 9) * 1.5f;
        float bmiPen = Math.max(0f, Math.abs(bmi - 22.0f) - 2.5f) * 1.2f;
        float hydPen = (waterPct < 45f || waterPct > 68f) ? 4f : 0f;
        int score = Math.round(90f + ffmiBonus - fatPen - vfalPen - bmiPen - hydPen);
        return Math.max(35, Math.min(100, score));
    }

    private static void applyClinicalEnergy(
            Object resObj,
            float weightKg,
            float heightCm,
            int age,
            int sex,
            int actLevel,
            float ffmKg
    ) {
        String formula = effectiveBmrFormula();
        if ("vendor".equals(formula)) return;

        double bmr;
        if ("mifflin".equals(formula)) {
            boolean isMale = (sex == 1);
            bmr = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age) + (isMale ? 5.0 : -161.0);
        } else if ("cunningham".equals(formula)) {
            bmr = 500.0 + (22.0 * ffmKg);
        } else {
            // Default: Katch-McArdle (gold standard when lean body mass is known)
            bmr = 370.0 + (21.6 * ffmKg);
        }

        int bmrInt = Math.max(700, Math.min(4500, (int) Math.round(bmr)));
        double mult = activityMultiplier(actLevel);
        int amrInt = Math.max(bmrInt, Math.min(7000, (int) Math.round(bmrInt * mult)));

        setField(resObj, "bhBMR", bmrInt);
        setField(resObj, "bhAMR", amrInt);
        setField(resObj, "bhDCI", amrInt);
    }

    /**
     * Sun et al. (2003) NIH/NHANES DEXA-validated 50kHz BIA fat-free mass equation.
     */
    private static float computeSun2003Ffm(float weightKg, float heightCm, float resOhm, int sex) {
        double h2r = (heightCm * heightCm) / resOhm;
        if (sex == 1) {
            return (float) (-10.678 + 0.262 * weightKg + 0.652 * h2r + 0.015 * resOhm);
        } else {
            return (float) (-9.529 + 0.168 * weightKg + 0.696 * h2r + 0.016 * resOhm);
        }
    }

    private static double activityMultiplier(int actLevel) {
        switch (actLevel) {
            case 0: return 1.20; // Sedentary
            case 1: return 1.375; // Lightly active
            case 2: return 1.55; // Moderately active
            case 3: return 1.725; // Very active / Athlete
            case 4: return 1.90; // Extra active
            default: return 1.375;
        }
    }

    private static int parseActivityLevelOverride(String raw) {
        if ("sedentary".equals(raw)) return 0;
        if ("light".equals(raw)) return 1;
        if ("moderate".equals(raw)) return 2;
        if ("athlete".equals(raw)) return 3;
        return -1;
    }

    private static void scaleFloatField(Object target, String name, float scale, int decimals) {
        float val = getFloatField(target, name, -1f);
        if (val > 0f) {
            float scaled = val * scale;
            setField(target, name, decimals == 1 ? round1(scaled) : round2(scaled));
        }
    }

    private static float getFloatField(Object obj, String name, float fallback) {
        try {
            Field f = obj.getClass().getField(name);
            return f.getFloat(obj);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static int getIntField(Object obj, String name, int fallback) {
        try {
            Field f = obj.getClass().getField(name);
            return f.getInt(obj);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static String getStringField(Object obj, String name) {
        try {
            Field f = obj.getClass().getField(name);
            Object v = f.get(obj);
            return v instanceof String ? (String) v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void setField(Object obj, String name, Object value) {
        try {
            Field f = obj.getClass().getField(name);
            f.set(obj, value);
        } catch (Throwable ignored) {
        }
    }

    private static float parseFloatSafe(String raw, float fallback) {
        try {
            return Float.parseFloat(raw.trim());
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    private static float round1(float v) {
        return Math.round(v * 10f) / 10f;
    }

    private static float round2(float v) {
        return Math.round(v * 100f) / 100f;
    }

    private static float invokeFloatGetter(Object obj, String method, float fallback) {
        try {
            Method m = obj.getClass().getMethod(method);
            Object v = m.invoke(obj);
            return v instanceof Number ? ((Number) v).floatValue() : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static double invokeDoubleGetter(Object obj, String method, double fallback) {
        try {
            Method m = obj.getClass().getMethod(method);
            Object v = m.invoke(obj);
            return v instanceof Number ? ((Number) v).doubleValue() : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static long invokeLongGetter(Object obj, String method, long fallback) {
        try {
            Method m = obj.getClass().getMethod(method);
            Object v = m.invoke(obj);
            return v instanceof Number ? ((Number) v).longValue() : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static boolean invokeBoolGetter(Object obj, String method, boolean fallback) {
        try {
            Method m = obj.getClass().getMethod(method);
            Object v = m.invoke(obj);
            return v instanceof Boolean ? (Boolean) v : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static Object invokeObjGetter(Object obj, String method) {
        try {
            Method m = obj.getClass().getMethod(method);
            return m.invoke(obj);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String invokeStringGetter(Object obj, String method) {
        Object v = invokeObjGetter(obj, method);
        return v instanceof String ? (String) v : null;
    }

    private static int getDeclaredIntField(Object obj, String name, int fallback) {
        Class<?> cur = obj.getClass();
        while (cur != null && cur != Object.class) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                return f.getInt(obj);
            } catch (Throwable ignored) {
                cur = cur.getSuperclass();
            }
        }
        return fallback;
    }

    private static void setDeclaredField(Object obj, String name, Object value) {
        Class<?> cur = obj.getClass();
        while (cur != null && cur != Object.class) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                f.set(obj, value);
                return;
            } catch (Throwable ignored) {
                cur = cur.getSuperclass();
            }
        }
    }
}
