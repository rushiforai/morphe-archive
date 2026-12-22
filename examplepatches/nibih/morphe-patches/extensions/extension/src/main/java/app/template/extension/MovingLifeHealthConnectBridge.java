package app.template.extension;

import android.content.Context;
import android.content.pm.PackageManager;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

/**
 * Runtime Health Connect body-composition sync bridge for the MovingLife Body Composition Companion.
 * Intercepts HealthConnectClient.insertRecords(List, Continuation) and matches each WeightRecord
 * in a batch by timestamp (±120s) and weight (±0.6 kg) against local MovingLife history, appending
 * missing LeanBodyMassRecord, BoneMassRecord, BodyWaterMassRecord, and BasalMetabolicRateRecord
 * records for each permission granted by the user.
 */
@SuppressWarnings("unused")
public class MovingLifeHealthConnectBridge {

    private static final String WEIGHT_RECORD = "androidx.health.connect.client.records.WeightRecord";
    private static final String LEAN_RECORD = "androidx.health.connect.client.records.LeanBodyMassRecord";
    private static final String BONE_RECORD = "androidx.health.connect.client.records.BoneMassRecord";
    private static final String WATER_RECORD = "androidx.health.connect.client.records.BodyWaterMassRecord";
    private static final String BMR_RECORD = "androidx.health.connect.client.records.BasalMetabolicRateRecord";
    private static final String METADATA_CLASS = "androidx.health.connect.client.records.metadata.Metadata";
    private static final String MASS_CLASS = "androidx.health.connect.client.units.Mass";
    private static final String POWER_CLASS = "androidx.health.connect.client.units.Power";

    public static final String PERM_LEAN = "android.permission.health.WRITE_LEAN_BODY_MASS";
    public static final String PERM_BONE = "android.permission.health.WRITE_BONE_MASS";
    public static final String PERM_WATER = "android.permission.health.WRITE_BODY_WATER_MASS";
    public static final String PERM_BMR = "android.permission.health.WRITE_BASAL_METABOLIC_RATE";

    /**
     * Returns {leanGranted, boneGranted, waterGranted, bmrGranted} for the UI checklist.
     */
    public static boolean[] getGrantedSyncPermissions(Context ctx) {
        if (ctx == null) return new boolean[]{false, false, false, false};
        return new boolean[]{
                hasPerm(ctx, PERM_LEAN),
                hasPerm(ctx, PERM_BONE),
                hasPerm(ctx, PERM_WATER),
                hasPerm(ctx, PERM_BMR)
        };
    }

    public static List<?> augmentRecords(List<?> original) {
        if (original == null || original.isEmpty()) return original;
        try {
            List<Object> weightRecords = new ArrayList<>();
            for (int i = 0; i < original.size(); i++) {
                Object rec = original.get(i);
                if (rec != null && WEIGHT_RECORD.equals(rec.getClass().getName())) {
                    weightRecords.add(rec);
                }
            }
            if (weightRecords.isEmpty()) return original;

            Context ctx = MovingLifeWidgetBridge.getAppContext();
            if (ctx == null) return original;

            boolean canLean = hasPerm(ctx, PERM_LEAN);
            boolean canBone = hasPerm(ctx, PERM_BONE);
            boolean canWater = hasPerm(ctx, PERM_WATER);
            boolean canBmr = hasPerm(ctx, PERM_BMR);
            if (!canLean && !canBone && !canWater && !canBmr) return original;

            MovingLifeWidgetBridge.bootstrapFromLocalDb(ctx);
            List<MovingLifeWidgetBridge.WeighInEntry> history = MovingLifeWidgetBridge.getRichHistory();
            MovingLifeWidgetBridge.InsightsSnapshot ins = MovingLifeWidgetBridge.readInsightsSnapshot(ctx);

            ClassLoader cl = weightRecords.get(0).getClass().getClassLoader();
            Class<?> metaCls = Class.forName(METADATA_CLASS, false, cl);
            Class<?> massCls = Class.forName(MASS_CLASS, false, cl);
            Class<?> powerCls = Class.forName(POWER_CLASS, false, cl);

            List<Object> augmented = new ArrayList<>(original);
            int added = 0;

            for (int i = 0; i < weightRecords.size(); i++) {
                Object wr = weightRecords.get(i);
                Instant time = (Instant) wr.getClass().getMethod("getTime").invoke(wr);
                ZoneOffset zoneOffset = (ZoneOffset) wr.getClass().getMethod("getZoneOffset").invoke(wr);
                Object metadata = wr.getClass().getMethod("getMetadata").invoke(wr);
                if (time == null || metadata == null) continue;

                double recWeightKg = extractWeightKg(wr);
                long recTsSec = time.getEpochSecond();

                double leanKg = 0.0;
                double boneKg = 0.0;
                double waterKg = 0.0;
                int bmrKcal = 0;

                MovingLifeWidgetBridge.WeighInEntry match = findMatchingEntry(history, recTsSec, recWeightKg);
                if (match != null) {
                    leanKg = match.leanKg;
                    boneKg = match.boneKg;
                    waterKg = match.waterPct > 15f ? (match.weightKg * match.waterPct / 100.0) : 0.0;
                    bmrKcal = match.bmr;
                } else if (ins.weightKg > 5f && (recWeightKg <= 5.0 || Math.abs(recWeightKg - ins.weightKg) <= 0.5)) {
                    leanKg = ins.ffmKg;
                    boneKg = ins.bonePct > 0.5f ? (ins.weightKg * ins.bonePct / 100.0) : 0.0;
                    waterKg = ins.waterPct > 15f ? (ins.weightKg * ins.waterPct / 100.0) : 0.0;
                    bmrKcal = ins.bmr;
                } else {
                    continue;
                }

                if (canLean && leanKg > 5.0 && leanKg < 260.0
                        && !hasExtraRecord(original, LEAN_RECORD, recTsSec)) {
                    Object rec = createRecord(cl, LEAN_RECORD, Instant.class, ZoneOffset.class, massCls, metaCls,
                            time, zoneOffset, createMassKg(massCls, leanKg), metadata);
                    if (rec != null) { augmented.add(rec); added++; }
                }
                if (canBone && boneKg >= 0.8 && boneKg <= 12.0
                        && !hasExtraRecord(original, BONE_RECORD, recTsSec)) {
                    Object rec = createRecord(cl, BONE_RECORD, Instant.class, ZoneOffset.class, massCls, metaCls,
                            time, zoneOffset, createMassKg(massCls, boneKg), metadata);
                    if (rec != null) { augmented.add(rec); added++; }
                }
                if (canWater && waterKg >= 5.0 && waterKg <= 180.0
                        && !hasExtraRecord(original, WATER_RECORD, recTsSec)) {
                    Object rec = createRecord(cl, WATER_RECORD, Instant.class, ZoneOffset.class, massCls, metaCls,
                            time, zoneOffset, createMassKg(massCls, waterKg), metadata);
                    if (rec != null) { augmented.add(rec); added++; }
                }
                if (canBmr && bmrKcal >= 700 && bmrKcal <= 4500
                        && !hasExtraRecord(original, BMR_RECORD, recTsSec)) {
                    Object rec = createRecord(cl, BMR_RECORD, Instant.class, ZoneOffset.class, powerCls, metaCls,
                            time, zoneOffset, createPowerKcalPerDay(powerCls, bmrKcal), metadata);
                    if (rec != null) { augmented.add(rec); added++; }
                }
            }

            return added > 0 ? augmented : original;
        } catch (Throwable ignored) {
            return original;
        }
    }

    private static boolean hasExtraRecord(List<?> records, String recordClassName, long tsSec) {
        for (int i = 0; i < records.size(); i++) {
            Object rec = records.get(i);
            if (rec == null || !recordClassName.equals(rec.getClass().getName())) continue;
            try {
                Object time = rec.getClass().getMethod("getTime").invoke(rec);
                if (time instanceof Instant && Math.abs(((Instant) time).getEpochSecond() - tsSec) <= 1L) {
                    return true;
                }
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    public static MovingLifeWidgetBridge.WeighInEntry findMatchingEntry(
            List<MovingLifeWidgetBridge.WeighInEntry> history,
            long targetTsSec,
            double targetWeightKg
    ) {
        if (history == null || history.isEmpty()) return null;
        MovingLifeWidgetBridge.WeighInEntry best = null;
        long bestDt = Long.MAX_VALUE;
        for (int i = history.size() - 1; i >= 0; i--) {
            MovingLifeWidgetBridge.WeighInEntry e = history.get(i);
            long dt = Math.abs(e.tsSec - targetTsSec);
            if (dt <= 120L && (targetWeightKg <= 5.0 || Math.abs(e.weightKg - targetWeightKg) <= 0.6)) {
                if (dt < bestDt) {
                    bestDt = dt;
                    best = e;
                }
            }
        }
        return best;
    }

    private static double extractWeightKg(Object weightRecord) {
        try {
            Object massObj = weightRecord.getClass().getMethod("getWeight").invoke(weightRecord);
            if (massObj == null) return 0.0;
            Object kg = massObj.getClass().getMethod("getInKilograms").invoke(massObj);
            return kg instanceof Number ? ((Number) kg).doubleValue() : 0.0;
        } catch (Throwable ignored) {
            return 0.0;
        }
    }

    private static boolean hasPerm(Context ctx, String perm) {
        try {
            return ctx.checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Object createMassKg(Class<?> massCls, double kg) throws Exception {
        try {
            Method m = massCls.getMethod("kilograms", double.class);
            return m.invoke(null, kg);
        } catch (Throwable ignored) {
            Field f = massCls.getField("Companion");
            Object comp = f.get(null);
            Method m = comp.getClass().getMethod("kilograms", double.class);
            return m.invoke(comp, kg);
        }
    }

    private static Object createPowerKcalPerDay(Class<?> powerCls, double kcalPerDay) throws Exception {
        try {
            Method m = powerCls.getMethod("kilocaloriesPerDay", double.class);
            return m.invoke(null, kcalPerDay);
        } catch (Throwable ignored) {
            Field f = powerCls.getField("Companion");
            Object comp = f.get(null);
            Method m = comp.getClass().getMethod("kilocaloriesPerDay", double.class);
            return m.invoke(comp, kcalPerDay);
        }
    }

    private static Object createRecord(
            ClassLoader cl,
            String recordClassName,
            Class<?> tCls,
            Class<?> zCls,
            Class<?> valCls,
            Class<?> metaCls,
            Instant time,
            ZoneOffset zoneOffset,
            Object valueObj,
            Object metadata
    ) {
        if (valueObj == null) return null;
        try {
            Class<?> recCls = Class.forName(recordClassName, false, cl);
            Constructor<?> ctor = recCls.getConstructor(tCls, zCls, valCls, metaCls);
            return ctor.newInstance(time, zoneOffset, valueObj, metadata);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
