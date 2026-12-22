package app.template.extension;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Pure RFC-4180 CSV and structured JSON exporter for MovingLife 2.0 weigh-in history,
 * clinical insights, and body tape measurements.
 */
@SuppressWarnings("unused")
public class MovingLifeExporter {

    private static final DateTimeFormatter ISO_LOCAL = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss", Locale.US);

    public static String csvEscape(String raw) {
        if (raw == null) return "";
        boolean needsQuotes = false;
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == ',' || c == '"' || c == '\n' || c == '\r') {
                needsQuotes = true;
                break;
            }
        }
        if (!needsQuotes) return raw;
        return "\"" + raw.replace("\"", "\"\"") + "\"";
    }

    public static String formatIso(long tsSec) {
        if (tsSec <= 0L) return "";
        try {
            return Instant.ofEpochSecond(tsSec).atZone(ZoneId.systemDefault()).format(ISO_LOCAL);
        } catch (Throwable ignored) {
            return String.valueOf(tsSec);
        }
    }

    public static String buildCsv(Context ctx) {
        MovingLifeWidgetBridge.bootstrapFromLocalDb(ctx);
        List<MovingLifeWidgetBridge.WeighInEntry> list = MovingLifeWidgetBridge.getRichHistory();
        MovingLifeWidgetBridge.UserProfile prof = MovingLifeWidgetBridge.getActiveProfile();
        String profName = prof != null && prof.name != null ? prof.name : "Primary";

        StringBuilder sb = new StringBuilder(Math.max(256, list.size() * 96));
        sb.append("profile,date_local,timestamp_sec,weight_kg,weight_lb,fat_pct,lean_kg,bmi,bmr_kcal,water_pct,muscle_pct,bone_kg,heart_rate_bpm\n");
        for (int i = 0; i < list.size(); i++) {
            MovingLifeWidgetBridge.WeighInEntry e = list.get(i);
            sb.append(csvEscape(profName)).append(',');
            sb.append(csvEscape(formatIso(e.tsSec))).append(',');
            sb.append(e.tsSec).append(',');
            sb.append(String.format(Locale.US, "%.2f", e.weightKg)).append(',');
            sb.append(String.format(Locale.US, "%.2f", MovingLifePrefs.displayWeight(e.weightKg, true))).append(',');
            sb.append(e.fatPct > 0f ? String.format(Locale.US, "%.1f", e.fatPct) : "").append(',');
            sb.append(e.leanKg > 0f ? String.format(Locale.US, "%.2f", e.leanKg) : "").append(',');
            sb.append(e.bmi > 0f ? String.format(Locale.US, "%.1f", e.bmi) : "").append(',');
            sb.append(e.bmr > 0 ? String.valueOf(e.bmr) : "").append(',');
            sb.append(e.waterPct > 0f ? String.format(Locale.US, "%.1f", e.waterPct) : "").append(',');
            sb.append(e.musclePct > 0f ? String.format(Locale.US, "%.1f", e.musclePct) : "").append(',');
            sb.append(e.boneKg > 0f ? String.format(Locale.US, "%.2f", e.boneKg) : "").append(',');
            sb.append(e.heartRate > 0 ? String.valueOf(e.heartRate) : "").append('\n');
        }
        return sb.toString();
    }

    public static String buildJson(Context ctx) {
        MovingLifeWidgetBridge.bootstrapFromLocalDb(ctx);
        try {
            JSONObject root = new JSONObject();
            root.put("app", "MovingLife 2.0");
            root.put("exported_at", formatIso(System.currentTimeMillis() / 1000L));

            MovingLifeWidgetBridge.UserProfile prof = MovingLifeWidgetBridge.getActiveProfile();
            if (prof != null) {
                JSONObject pObj = new JSONObject();
                pObj.put("user_id", prof.userId);
                pObj.put("name", prof.name);
                pObj.put("sex", prof.sex == 1 ? "male" : "female");
                pObj.put("height_cm", prof.heightCm);
                pObj.put("age", prof.age);
                pObj.put("activity", prof.activity);
                root.put("profile", pObj);
            }

            MovingLifeWidgetBridge.InsightsSnapshot ins = MovingLifeWidgetBridge.readInsightsSnapshot(ctx);
            JSONObject iObj = new JSONObject();
            iObj.put("weight_kg", ins.weightKg);
            iObj.put("fat_pct", ins.fatPct);
            iObj.put("lean_kg", ins.ffmKg);
            iObj.put("bmi", ins.bmi);
            iObj.put("bmr_kcal", ins.bmr);
            iObj.put("tdee_kcal", ins.amr);
            iObj.put("body_score", ins.bodyScore);
            iObj.put("body_age", ins.bodyAge);
            iObj.put("metabolic_age", ins.metabolicAge);
            iObj.put("muscle_age", ins.muscleAge);
            iObj.put("bone_age", ins.boneAge);
            iObj.put("hydration_age", ins.hydrationAge);
            iObj.put("cardio_age", ins.cardioAge);
            iObj.put("norm_ffmi", ins.normFfmi);
            iObj.put("smi", ins.smi);
            iObj.put("cardiac_index", ins.cardiacIndex);
            iObj.put("bsa", ins.bsa);
            root.put("latest_insights", iObj);

            MovingLifeWidgetBridge.TapeSnapshot tape = MovingLifeWidgetBridge.getTapeSnapshot(ctx);
            if (tape != null && tape.hasAny) {
                JSONObject tObj = new JSONObject();
                if (tape.neck > 0f) tObj.put("neck_cm", tape.neck);
                if (tape.waist > 0f) tObj.put("waist_cm", tape.waist);
                if (tape.hip > 0f) tObj.put("hip_cm", tape.hip);
                if (tape.chest > 0f) tObj.put("chest_cm", tape.chest);
                if (tape.leftArm > 0f) tObj.put("arm_cm", tape.leftArm);
                if (tape.leftThigh > 0f) tObj.put("thigh_cm", tape.leftThigh);
                root.put("tape_cm", tObj);
            }

            JSONArray arr = new JSONArray();
            List<MovingLifeWidgetBridge.WeighInEntry> list = MovingLifeWidgetBridge.getRichHistory();
            for (int i = 0; i < list.size(); i++) {
                MovingLifeWidgetBridge.WeighInEntry e = list.get(i);
                JSONObject row = new JSONObject();
                row.put("date", formatIso(e.tsSec));
                row.put("timestamp_sec", e.tsSec);
                row.put("weight_kg", e.weightKg);
                row.put("fat_pct", e.fatPct);
                row.put("lean_kg", e.leanKg);
                row.put("bmi", e.bmi);
                row.put("bmr_kcal", e.bmr);
                row.put("water_pct", e.waterPct);
                row.put("muscle_pct", e.musclePct);
                row.put("bone_kg", e.boneKg);
                if (e.heartRate > 0) row.put("heart_rate_bpm", e.heartRate);
                arr.put(row);
            }
            root.put("weigh_ins", arr);
            return root.toString(2);
        } catch (Throwable t) {
            return "{\"error\":\"" + t.getClass().getSimpleName() + "\"}";
        }
    }

    public static void shareExport(final Activity act, final boolean asJson) {
        if (act == null) return;
        MovingLifeWidgetBridge.bootstrapAsync(act, false, new Runnable() {
            @Override
            public void run() {
                if (!act.isFinishing() && !act.isDestroyed()) shareExportReady(act, asJson);
            }
        });
    }

    private static void shareExportReady(Activity act, boolean asJson) {
        try {
            String payload = asJson ? buildJson(act) : buildCsv(act);
            String title = asJson ? "MovingLife 2.0 Export (JSON)" : "MovingLife 2.0 Export (CSV)";
            copyToClipboard(act, payload, title, false);

            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType(asJson ? "text/plain" : "text/csv");
            send.putExtra(Intent.EXTRA_SUBJECT, title);
            send.putExtra(Intent.EXTRA_TEXT, payload);
            act.startActivity(Intent.createChooser(send, title));
        } catch (Throwable ignored) {
            Toast.makeText(act, "Export copied to clipboard", Toast.LENGTH_SHORT).show();
        }
    }

    public static void copyToClipboard(Context ctx, String content, String label, boolean showToast) {
        if (ctx == null || content == null) return;
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(label, content));
                if (showToast) {
                    Toast.makeText(ctx, label + " copied to clipboard", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
