package app.template.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * MovingLife 2.0 Dark/AMOLED Smart Plan Coach, 6 Body Ages, 4-Compartment Conservation,
 * Macro Split, and Clinical Physiology overlay on PlanActivity and WeightReportActivity.
 */
@SuppressWarnings("unused")
public class MovingLifePlansBridge {

    private static final String PILL_TAG = "ml_insights_coach_pill";
    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);

    public static void onPlanLoaded(Object planObj) {
        if (planObj == null) return;
        try {
            int completed = getIntField(planObj, "completed", 0);
            if (completed != 0) return;
            String uid = getStringField(planObj, "userId");
            if (!MovingLifeWidgetBridge.isActiveUser(uid)) return;

            float wStart = getFloatField(planObj, "weightStart", 0f);
            float wTarget = getFloatField(planObj, "weightTarget", 0f);
            if (wStart <= 5f) wStart = getFloatField(planObj, "weight", 0f);
            float fStart = getFloatField(planObj, "fatStart", 0f);
            if (fStart <= 1f) fStart = getFloatField(planObj, "fat", 0f);
            float fTarget = getFloatField(planObj, "fatTarget", 0f);
            long startSec = normalizeSec(getLongField(planObj, "startTime", 0L));
            long endSec = normalizeSec(getLongField(planObj, "endTime", 0L));

            if (wTarget > 10f || fTarget > 2f) {
                MovingLifeWidgetBridge.recordActivePlan(wStart, wTarget, fStart, fTarget, startSec, endSec);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void attachCoachOverlay(final Activity activity) {
        if (activity == null) return;
        try {
            MovingLifeWidgetBridge.init(activity);
            final View contentView = activity.findViewById(android.R.id.content);
            if (!(contentView instanceof FrameLayout)) return;
            final FrameLayout root = (FrameLayout) contentView;
            root.post(new Runnable() {
                @Override
                public void run() {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    if (root.findViewWithTag(PILL_TAG) != null) return;

                    MovingLifeThemeEngine.LabPalette p = MovingLifeThemeEngine.palette(activity);
                    TextView pill = new TextView(activity);
                    pill.setTag(PILL_TAG);
                    pill.setText("Body Insights");
                    pill.setTextColor(p.onAccent);
                    pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                    pill.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                    pill.setPadding(dp(activity, 16), dp(activity, 11), dp(activity, 16), dp(activity, 11));
                    pill.setElevation(dp(activity, 4));
                    pill.setBackground(MovingLifeThemeEngine.roundedCard(p.accent, 0, dp(activity, 22), 0));

                    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            Gravity.BOTTOM | Gravity.END
                    );
                    lp.rightMargin = dp(activity, 16);
                    lp.bottomMargin = dp(activity, 76);

                    pill.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            showCoachDialog(activity);
                        }
                    });
                    root.addView(pill, lp);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void showCoachDialog(final Activity activity) {
        final Activity act = activity;
        MovingLifeWidgetBridge.bootstrapAsync(act, false, new Runnable() {
            @Override
            public void run() {
                if (!act.isFinishing() && !act.isDestroyed()) showCoachDialogReady(act);
            }
        });
    }

    private static void showCoachDialogReady(Activity activity) {
        MovingLifeWidgetBridge.InsightsSnapshot s = MovingLifeWidgetBridge.readInsightsSnapshot(activity);
        MovingLifeThemeEngine.LabPalette p = MovingLifeThemeEngine.palette(activity);
        boolean imp = MovingLifePrefs.isImperial(activity);

        ScrollView scroll = new ScrollView(activity);
        scroll.setBackground(MovingLifeThemeEngine.roundedCard(p.bg, p.border, dp(activity, 22), dp(activity, 1)));

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(activity, 16), dp(activity, 16), dp(activity, 16), dp(activity, 16));
        scroll.addView(root);

        TextView header = new TextView(activity);
        header.setText("MOVINGLIFE 2.0 INSIGHTS & COACH");
        header.setTextColor(p.accent);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        header.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        header.setLetterSpacing(0.06f);
        root.addView(header);

        if (s.weightKg <= 5f) {
            addTile(activity, root, p, p.textPrimary,
                    "No weigh-in synced yet",
                    "Step on your scale once to populate 6 Body Ages, Cardiac Index, 4-Compartment Conservation, and Macro Coaching.");
        } else {
            int overallBodyAge = s.bodyAge > 0 ? s.bodyAge : s.metabolicAge;
            int ageDiff = overallBodyAge - s.chronoAge;
            String ageDeltaStr = ageDiff == 0 ? "Same as real age"
                    : (ageDiff < 0 ? ((-ageDiff) + " yrs younger") : (ageDiff + " yrs older"));

            addSectionHeader(activity, root, "6 BODY AGES & SCORE", p.textMuted);
            addTile(activity, root, p, p.accent,
                    String.format(Locale.US, "Body Score: %d / 100   \u00B7   Body Age: %d yrs (%s)",
                            s.bodyScore, overallBodyAge, ageDeltaStr),
                    String.format(Locale.US, "Weight: %s   \u00B7   Fat %.1f%%   \u00B7   Lean %s",
                            MovingLifePrefs.formatWeight(s.weightKg, imp), s.fatPct,
                            MovingLifePrefs.formatWeight(s.ffmKg, imp)));

            if (s.chronoAge > 0) {
                LinearLayout ageBox = makeCardBox(activity, p);
                MovingLifeLabCanvas.AgesComparisonView ageView = new MovingLifeLabCanvas.AgesComparisonView(activity, p);
                ageView.setData(s);
                ageBox.addView(ageView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 158)));
                root.addView(ageBox);
            }

            addSectionHeader(activity, root, "4-COMPARTMENT & CLINICAL PHYSIOLOGY", p.textMuted);
            LinearLayout compBox = makeCardBox(activity, p);
            MovingLifeLabCanvas.FourCompartmentBarView compBar = new MovingLifeLabCanvas.FourCompartmentBarView(activity, p);
            compBar.setData(s.waterPct, s.proteinPct, s.fatPct, s.bonePct);
            compBox.addView(compBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 56)));
            root.addView(compBox);

            addTile(activity, root, p, p.textPrimary,
                    String.format(Locale.US, "Cardiac Index: %.2f L/min/m\u00B2   \u00B7   BSA: %.2f m\u00B2", s.cardiacIndex, s.bsa),
                    String.format(Locale.US, "Norm FFMI: %.1f (Top %d%%)   \u00B7   SMI: %.2f kg/m\u00B2\nTanaka Zone 2 HR: %d\u2013%d bpm   \u00B7   ECW/TBW: %.3f",
                            s.normFfmi, s.ffmiPercentile, s.smi, s.hrLow, s.hrHigh, s.ecwTbwRatio));

            addSectionHeader(activity, root, "SMART PLAN & MACRO COACH", p.textMuted);
            int tdee = s.amr > 0 ? s.amr : Math.round(s.bmr * 1.375f);
            int targetKcal = Math.max(1200, tdee);
            String macroMode = "maint";
            if (s.planWeightTarget > 10f && s.planEndSec > 0L) {
                long nowSec = System.currentTimeMillis() / 1000L;
                double daysLeft = Math.max(1.0, (s.planEndSec - nowSec) / 86400.0);
                double kgDelta = s.planWeightTarget - s.weightKg;
                double kgPerWeek = (kgDelta / daysLeft) * 7.0;
                String mode;
                if (Math.abs(kgDelta) < 0.8) {
                    mode = "Body Recomposition";
                    macroMode = "maint";
                } else if (kgDelta < 0) {
                    mode = "Fat Loss Cut";
                    macroMode = "cut";
                } else {
                    mode = "Lean Gain";
                    macroMode = "bulk";
                }
                String paceTag = Math.abs(kgPerWeek) <= 0.75 ? "Sustainable" : "Aggressive";
                int dailyDeltaKcal = (int) Math.round((kgDelta * 7700.0) / daysLeft);
                targetKcal = Math.max(Math.max(1200, s.bmr), Math.min(5000, tdee + dailyDeltaKcal));

                String projection = MovingLifeAccuracyBridge.formatEmaEtaLine(
                        MovingLifeWidgetBridge.getRichHistory(), s.weightKg, s.planWeightTarget, s.planEndSec);
                addTile(activity, root, p, p.accent,
                        String.format(Locale.US, "%s \u00B7 Target %s (%s/wk \u00B7 %s)",
                                mode, MovingLifePrefs.formatWeight(s.planWeightTarget, imp),
                                MovingLifePrefs.formatWeightDelta((float) kgPerWeek, imp), paceTag),
                        String.format(Locale.US, "Daily Calories: %d kcal (TDEE %d kcal)\n%s",
                                targetKcal, tdee, projection));
            } else {
                int cutKcal = Math.max(Math.max(1200, s.bmr), tdee - 440);
                int bulkKcal = tdee + 275;
                addTile(activity, root, p, p.accent,
                        String.format(Locale.US, "Maintenance: %d kcal/day (BMR %d)", tdee, s.bmr),
                        String.format(Locale.US, "Steady Cut: %d kcal/day   \u00B7   Lean Gain: %d kcal/day",
                                cutKcal, bulkKcal));
            }

            int[] macros = MovingLifeAccuracyBridge.computeDailyMacros(targetKcal, s.ffmKg, macroMode);
            LinearLayout mBox = makeCardBox(activity, p);
            MovingLifeLabCanvas.MacroSplitBarView mBar = new MovingLifeLabCanvas.MacroSplitBarView(activity, p);
            mBar.setData(macros[0], macros[1], macros[2]);
            mBox.addView(mBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 56)));
            root.addView(mBox);
        }

        final AlertDialog dlg = new AlertDialog.Builder(activity).setView(scroll).create();
        Window w = dlg.getWindow();
        if (w != null) w.setBackgroundDrawable(new ColorDrawable(0x00000000));

        TextView closeBtn = new TextView(activity);
        closeBtn.setText("Close");
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setTextColor(p.onAccent);
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        closeBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        closeBtn.setPadding(dp(activity, 14), dp(activity, 12), dp(activity, 14), dp(activity, 12));
        closeBtn.setBackground(MovingLifeThemeEngine.roundedCard(p.accent, 0, dp(activity, 14), 0));
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dlg.dismiss(); }
        });
        LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cbLp.topMargin = dp(activity, 10);
        root.addView(closeBtn, cbLp);

        dlg.show();
    }

    private static String computeProjectionLine(List<Float> hist, float currentW, float targetW, long endSec) {
        if (hist == null || hist.size() < 3) {
            return "Deadline: " + Instant.ofEpochSecond(endSec).atZone(ZoneId.systemDefault()).toLocalDate().format(SHORT_DATE);
        }
        double alpha = 2.0 / 8.0;
        double emaStart = hist.get(0);
        double emaEnd = emaStart;
        for (int i = 1; i < hist.size(); i++) {
            emaEnd = alpha * hist.get(i) + (1.0 - alpha) * emaEnd;
        }
        double slopePerEntry = (emaEnd - emaStart) / Math.max(1, hist.size() - 1);
        double remaining = targetW - currentW;
        if (Math.abs(remaining) < 0.2) return "Status: At target weight!";
        if ((remaining < 0 && slopePerEntry < -0.02) || (remaining > 0 && slopePerEntry > 0.02)) {
            long daysEst = Math.min(3650L, Math.max(1L, Math.round(remaining / slopePerEntry)));
            LocalDate eta = LocalDate.now().plusDays(daysEst);
            LocalDate deadline = Instant.ofEpochSecond(endSec).atZone(ZoneId.systemDefault()).toLocalDate();
            long diffDays = deadline.toEpochDay() - eta.toEpochDay();
            String vs = diffDays >= 0 ? (diffDays + "d ahead") : ((-diffDays) + "d behind");
            return "EMA ETA: " + eta.format(SHORT_DATE) + " (" + vs + ")";
        }
        return "EMA Trend: Flat vs. goal \u2014 follow the daily kcal target above.";
    }

    private static LinearLayout makeCardBox(Activity act, MovingLifeThemeEngine.LabPalette p) {
        LinearLayout card = new LinearLayout(act);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(act, 12), dp(act, 10), dp(act, 12), dp(act, 10));
        card.setBackground(MovingLifeThemeEngine.roundedCard(p.surface, p.border, dp(act, 16), dp(act, 1)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(act, 8);
        card.setLayoutParams(lp);
        return card;
    }

    private static void addSectionHeader(Activity act, LinearLayout root, String title, int color) {
        TextView tv = new TextView(act);
        tv.setText(title);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        tv.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        tv.setLetterSpacing(0.06f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(act, 10);
        lp.bottomMargin = dp(act, 5);
        root.addView(tv, lp);
    }

    private static void addTile(Activity act, LinearLayout root, MovingLifeThemeEngine.LabPalette p,
                                int titleColor, String title, String body) {
        LinearLayout card = makeCardBox(act, p);

        TextView tvTitle = new TextView(act);
        tvTitle.setText(title);
        tvTitle.setTextColor(titleColor);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tvTitle.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        card.addView(tvTitle);

        TextView tvBody = new TextView(act);
        tvBody.setText(body);
        tvBody.setTextColor(p.textSecondary);
        tvBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tvBody.setLineSpacing(dp(act, 2), 1f);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bLp.topMargin = dp(act, 3);
        card.addView(tvBody, bLp);

        root.addView(card);
    }

    private static String getStringField(Object obj, String name) {
        try {
            Field f = obj.getClass().getDeclaredField(name);
            f.setAccessible(true);
            Object v = f.get(obj);
            return v instanceof String ? (String) v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static long normalizeSec(long raw) {
        return raw > 1_000_000_000_000L ? (raw / 1000L) : raw;
    }

    private static float getFloatField(Object obj, String name, float fallback) {
        try {
            Field f = obj.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.getFloat(obj);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static int getIntField(Object obj, String name, int fallback) {
        try {
            Field f = obj.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.getInt(obj);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static long getLongField(Object obj, String name, long fallback) {
        try {
            Field f = obj.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.getLong(obj);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static int dp(Activity act, int v) {
        return Math.round(v * act.getResources().getDisplayMetrics().density);
    }
}
