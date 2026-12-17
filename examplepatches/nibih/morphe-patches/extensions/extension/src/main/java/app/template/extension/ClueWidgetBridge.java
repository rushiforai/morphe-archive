package app.template.extension;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Build;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Caches Clue's cycle, phase, and symptom prediction data into SharedPreferences so custom
 * home-screen widgets stay accurate (using the user's real cycle length and Clue's computed
 * phases) without touching obfuscated DB internals.
 */
@SuppressWarnings("unused")
public class ClueWidgetBridge {

    private static final String PREFS_NAME = "clue_better_widgets";
    private static final String KEY_CYCLE_START = "cycle_start";
    private static final String KEY_CYCLE_END = "cycle_end";
    private static final String KEY_CYCLE_LENGTH = "cycle_length";
    private static final String KEY_LAST_CYCLE_LENGTH = "last_cycle_length";
    private static final String KEY_PERIOD_LENGTH = "period_length";
    private static final String KEY_PHASES = "cycle_phases";
    private static final String KEY_PREDICTIONS = "symptom_predictions";
    private static final String KEY_DEFAULT_THEME = "widget_default_theme";
    private static final String KEY_DEFAULT_OPACITY = "widget_default_opacity";
    private static final String PREFIX_WIDGET_THEME = "widget_theme_";
    private static final String PREFIX_WIDGET_OPACITY = "widget_opacity_";

    // Anchored directly inside Cycle(...) so end=null never accidentally matches a Phase's end date.
    private static final Pattern CYCLE_RE =
            Pattern.compile("Cycle\\(start=(\\d{4}-\\d{2}-\\d{2}),\\s*end=(null|\\d{4}-\\d{2}-\\d{2})");
    private static final Pattern CYCLE_LEN_RE = Pattern.compile("cycleLength=(\\d+)");
    private static final Pattern LAST_CYCLE_LEN_RE = Pattern.compile("lastCycleLength=(\\d+)");
    private static final Pattern PERIOD_LEN_RE = Pattern.compile("periodLength=(\\d+)");
    private static final Pattern PHASE_RE =
            Pattern.compile("Phase\\(type=([^,\\)]+),\\s*start=(\\d{4}-\\d{2}-\\d{2}),\\s*end=(\\d{4}-\\d{2}-\\d{2})");
    private static final Pattern PRED_RANGE_RE =
            Pattern.compile("PredictionRange\\(type=([^,\\)]+),\\s*startDay=(\\d+),\\s*endDay=(\\d+)\\)");

    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("MMM d", Locale.US);

    private static volatile Context appContext;

    public static void init(Context context) {
        if (context != null) {
            appContext = context.getApplicationContext();
        }
    }

    public static void onCurrentCycle(Object response) {
        try {
            Context ctx = appContext;
            if (ctx == null || response == null) return;

            String text = String.valueOf(response);
            SharedPreferences.Editor ed = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
            boolean changed = false;

            Matcher mCycle = CYCLE_RE.matcher(text);
            if (mCycle.find()) {
                ed.putString(KEY_CYCLE_START, mCycle.group(1));
                String endVal = mCycle.group(2);
                if ("null".equals(endVal)) {
                    ed.remove(KEY_CYCLE_END);
                } else {
                    ed.putString(KEY_CYCLE_END, endVal);
                }
                changed = true;
            }

            Matcher mLen = CYCLE_LEN_RE.matcher(text);
            if (mLen.find()) {
                ed.putInt(KEY_CYCLE_LENGTH, Integer.parseInt(mLen.group(1)));
                changed = true;
            }
            Matcher mLastLen = LAST_CYCLE_LEN_RE.matcher(text);
            if (mLastLen.find()) {
                ed.putInt(KEY_LAST_CYCLE_LENGTH, Integer.parseInt(mLastLen.group(1)));
                changed = true;
            }
            Matcher mPer = PERIOD_LEN_RE.matcher(text);
            if (mPer.find()) {
                ed.putInt(KEY_PERIOD_LENGTH, Integer.parseInt(mPer.group(1)));
                changed = true;
            }

            Matcher mPhase = PHASE_RE.matcher(text);
            StringBuilder phases = new StringBuilder();
            while (mPhase.find()) {
                if (phases.length() > 0) phases.append('|');
                phases.append(mPhase.group(1).trim())
                        .append(':')
                        .append(mPhase.group(2))
                        .append(':')
                        .append(mPhase.group(3));
            }
            if (phases.length() > 0) {
                ed.putString(KEY_PHASES, phases.toString());
                changed = true;
            }

            if (changed) {
                ed.apply();
                refreshAllWidgets(ctx);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onAnalysis(Object analysis) {
        try {
            Context ctx = appContext;
            if (ctx == null || analysis == null) return;

            String text = String.valueOf(analysis);
            SharedPreferences.Editor ed = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
            boolean changed = false;

            Matcher mLen = CYCLE_LEN_RE.matcher(text);
            if (mLen.find()) {
                ed.putInt(KEY_CYCLE_LENGTH, Integer.parseInt(mLen.group(1)));
                changed = true;
            }
            Matcher mLastLen = LAST_CYCLE_LEN_RE.matcher(text);
            if (mLastLen.find()) {
                ed.putInt(KEY_LAST_CYCLE_LENGTH, Integer.parseInt(mLastLen.group(1)));
                changed = true;
            }
            Matcher mPer = PERIOD_LEN_RE.matcher(text);
            if (mPer.find()) {
                ed.putInt(KEY_PERIOD_LENGTH, Integer.parseInt(mPer.group(1)));
                changed = true;
            }

            if (changed) {
                ed.apply();
                refreshAllWidgets(ctx);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onSymptomPredictions(Object response) {
        try {
            Context ctx = appContext;
            if (ctx == null || response == null) return;

            String text = String.valueOf(response);
            Matcher m = PRED_RANGE_RE.matcher(text);
            StringBuilder sb = new StringBuilder();
            while (m.find()) {
                if (sb.length() > 0) sb.append('|');
                sb.append(m.group(1).trim())
                        .append(':')
                        .append(m.group(2))
                        .append(':')
                        .append(m.group(3));
            }
            if (sb.length() > 0) {
                ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .putString(KEY_PREDICTIONS, sb.toString())
                        .apply();
                refreshAllWidgets(ctx);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void refreshAllWidgets(Context context) {
        if (context == null) return;
        ClueCompactWidgetProvider.updateAll(context);
        ClueDiscreetWidgetProvider.updateAll(context);
        ClueDashboardWidgetProvider.updateAll(context);
    }

    public static PendingIntent createLaunchIntent(Context context) {
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (intent == null) {
            intent = new Intent();
            intent.setClassName(context.getPackageName(), "com.helloclue.ui.MainActivity");
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return PendingIntent.getActivity(context, 0, intent, flags);
    }

    private static final class PhaseEntry {
        final String type;
        final LocalDate start;
        final LocalDate end;

        PhaseEntry(String type, LocalDate start, LocalDate end) {
            this.type = type;
            this.start = start;
            this.end = end;
        }
    }

    public static String readTheme(Context context) {
        return "auto"; // Patched at build time by BetterWidgetsPatch.
    }

    public static String getWidgetTheme(Context context, int appWidgetId) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String specific = prefs.getString(PREFIX_WIDGET_THEME + appWidgetId, null);
            if (specific != null && !specific.isEmpty()) return specific;
            String globalDefault = prefs.getString(KEY_DEFAULT_THEME, null);
            if (globalDefault != null && !globalDefault.isEmpty()) return globalDefault;
        } catch (Throwable ignored) {
        }
        return readTheme(context);
    }

    public static int getWidgetOpacity(Context context, int appWidgetId) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String specificKey = PREFIX_WIDGET_OPACITY + appWidgetId;
            if (prefs.contains(specificKey)) {
                return clampOpacity(prefs.getInt(specificKey, 100));
            }
            if (prefs.contains(KEY_DEFAULT_OPACITY)) {
                return clampOpacity(prefs.getInt(KEY_DEFAULT_OPACITY, 100));
            }
        } catch (Throwable ignored) {
        }
        return "transparent".equals(getWidgetTheme(context, appWidgetId)) ? 0 : 100;
    }

    public static String resolveEffectiveTheme(Context context, String configuredTheme) {
        if ("auto".equals(configuredTheme)) {
            int nightMask = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            return nightMask == Configuration.UI_MODE_NIGHT_YES ? "dark" : "clue";
        }
        return configuredTheme != null && !configuredTheme.isEmpty() ? configuredTheme : "clue";
    }

    public static void saveWidgetStyle(
            Context context,
            int appWidgetId,
            String theme,
            int opacity,
            boolean applyToAll
    ) {
        try {
            int safeOpacity = clampOpacity(opacity);
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor ed = prefs.edit();
            if (applyToAll) {
                // Remove per-widget overrides so every existing and future widget adopts the new global style.
                for (String key : prefs.getAll().keySet()) {
                    if (key.startsWith(PREFIX_WIDGET_THEME) || key.startsWith(PREFIX_WIDGET_OPACITY)) {
                        ed.remove(key);
                    }
                }
                ed.putString(KEY_DEFAULT_THEME, theme);
                ed.putInt(KEY_DEFAULT_OPACITY, safeOpacity);
            } else {
                ed.putString(PREFIX_WIDGET_THEME + appWidgetId, theme);
                ed.putInt(PREFIX_WIDGET_OPACITY + appWidgetId, safeOpacity);
            }
            ed.apply();
        } catch (Throwable ignored) {
        }
    }

    public static void deleteWidgetStyle(Context context, int[] appWidgetIds) {
        if (appWidgetIds == null || appWidgetIds.length == 0) return;
        try {
            SharedPreferences.Editor ed = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
            for (int id : appWidgetIds) {
                ed.remove(PREFIX_WIDGET_THEME + id);
                ed.remove(PREFIX_WIDGET_OPACITY + id);
            }
            ed.apply();
        } catch (Throwable ignored) {
        }
    }

    public static int resolveSystemColor(Context context, String name, int fallback) {
        try {
            int resId = context.getResources().getIdentifier(name, "color", "android");
            if (resId != 0) {
                return context.getResources().getColor(resId, context.getTheme());
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    /**
     * Returns {titleColor, secondaryColor, mutedColor} for the resolved effective theme.
     */
    public static int[] resolveTextColors(Context context, String effectiveTheme) {
        if ("dark".equals(effectiveTheme) || "amoled".equals(effectiveTheme)) {
            return new int[]{0xFFFCFCF8, 0xB8FCFCF8, 0x80FCFCF8};
        }
        if ("transparent".equals(effectiveTheme)) {
            return new int[]{0xFFFFFFFF, 0xE0FFFFFF, 0xB8FFFFFF};
        }
        if ("material_you".equals(effectiveTheme)) {
            int title = resolveSystemColor(context, "system_neutral1_50", 0xFFF5F5F5);
            int secondary = resolveSystemColor(context, "system_neutral2_200", 0xFFD0D0D0);
            int muted = resolveSystemColor(context, "system_neutral2_300", 0xFFA8A8A8);
            return new int[]{title, secondary, muted};
        }
        return new int[]{0xFF2B2B28, 0xFF6E6A65, 0xFF8C8780};
    }

    public static String cardBgDrawableName(String effectiveTheme) {
        if ("dark".equals(effectiveTheme)) return "clue_bg_dark";
        if ("amoled".equals(effectiveTheme)) return "clue_bg_amoled";
        if ("transparent".equals(effectiveTheme)) return "clue_bg_transparent";
        if ("material_you".equals(effectiveTheme)) return "clue_bg_material_you";
        return "clue_bg_light";
    }

    public static String tileBgDrawableName(String effectiveTheme) {
        if ("dark".equals(effectiveTheme)) return "clue_tile_dark";
        if ("amoled".equals(effectiveTheme)) return "clue_tile_amoled";
        if ("transparent".equals(effectiveTheme)) return "clue_tile_transparent";
        if ("material_you".equals(effectiveTheme)) return "clue_tile_material_you";
        return "clue_tile_light";
    }

    public static void refreshAllWidgetsNow(Context context) {
        ClueCompactWidgetProvider.updateAll(context);
        ClueDashboardWidgetProvider.updateAll(context);
        ClueDiscreetWidgetProvider.updateAll(context);
    }

    private static int clampOpacity(int opacity) {
        return Math.max(0, Math.min(100, opacity));
    }

    public static final class Snapshot {
        public final String compactTitle;
        public final String compactSubtitle;
        public final String phaseBadge;
        public final String phaseKey;
        public final String discreetText;
        public final String dashHeader;
        public final String dashPeriodLine;
        public final String dashFertileLine;
        public final String dashFooterLine;
        public final int cycleDay;
        public final int cycleLength;
        public final int periodLength;
        public final int fertileStartDay;
        public final int fertileEndDay;
        public final int ovulationDay;
        public final int pmsStartDay;
        public final int pmsEndDay;
        public final boolean synced;

        Snapshot(
                String compactTitle,
                String compactSubtitle,
                String phaseBadge,
                String phaseKey,
                String discreetText,
                String dashHeader,
                String dashPeriodLine,
                String dashFertileLine,
                String dashFooterLine,
                int cycleDay,
                int cycleLength,
                int periodLength,
                int fertileStartDay,
                int fertileEndDay,
                int ovulationDay,
                int pmsStartDay,
                int pmsEndDay,
                boolean synced
        ) {
            this.compactTitle = compactTitle;
            this.compactSubtitle = compactSubtitle;
            this.phaseBadge = phaseBadge;
            this.phaseKey = phaseKey;
            this.discreetText = discreetText;
            this.dashHeader = dashHeader;
            this.dashPeriodLine = dashPeriodLine;
            this.dashFertileLine = dashFertileLine;
            this.dashFooterLine = dashFooterLine;
            this.cycleDay = cycleDay;
            this.cycleLength = cycleLength;
            this.periodLength = periodLength;
            this.fertileStartDay = fertileStartDay;
            this.fertileEndDay = fertileEndDay;
            this.ovulationDay = ovulationDay;
            this.pmsStartDay = pmsStartDay;
            this.pmsEndDay = pmsEndDay;
            this.synced = synced;
        }
    }

    public static Snapshot computeSnapshot(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String startStr = prefs.getString(KEY_CYCLE_START, null);
            if (startStr == null) {
                return new Snapshot(
                        "Clue",
                        "Open Clue once to sync",
                        "",
                        "none",
                        "--",
                        "Clue",
                        "Not synced",
                        "--",
                        "Open Clue once to sync",
                        1, 28, 5, 0, 0, 0, 0, 0, false
                );
            }

            LocalDate start = LocalDate.parse(startStr);
            LocalDate today = LocalDate.now();
            int cycleDay = (int) ChronoUnit.DAYS.between(start, today) + 1;
            if (cycleDay < 1) cycleDay = 1;

            int storedCycleLen = prefs.getInt(KEY_CYCLE_LENGTH, 0);
            int lastCycleLen = prefs.getInt(KEY_LAST_CYCLE_LENGTH, 0);
            int cycleLen = storedCycleLen > 0 ? storedCycleLen : (lastCycleLen > 0 ? lastCycleLen : 28);
            int periodLen = prefs.getInt(KEY_PERIOD_LENGTH, 5);
            if (periodLen <= 0) periodLen = 5;

            List<PhaseEntry> phases = parsePhases(prefs.getString(KEY_PHASES, null));

            // 1. Check Clue's actual Period phase(s) first (most accurate for both ongoing and predicted).
            PhaseEntry activePeriodPhase = null;
            LocalDate predictedNextPeriod = null;
            for (PhaseEntry p : phases) {
                if ("Period".equalsIgnoreCase(p.type)) {
                    if (!today.isBefore(p.start) && !today.isAfter(p.end)) {
                        activePeriodPhase = p;
                    } else if (p.start.isAfter(today)) {
                        if (predictedNextPeriod == null || p.start.isBefore(predictedNextPeriod)) {
                            predictedNextPeriod = p.start;
                        }
                    }
                }
            }

            // 2. Otherwise use Cycle.end + 1 day if Cycle.end is a real future/cycle-end date,
            //    or Cycle.start + user's actual cycleLength (e.g. 24 days).
            LocalDate nextPeriod = predictedNextPeriod;
            if (nextPeriod == null) {
                String endStr = prefs.getString(KEY_CYCLE_END, null);
                if (endStr != null) {
                    try {
                        LocalDate endDate = LocalDate.parse(endStr);
                        // Guard against short non-cycle end dates; a cycle is >= 14 days.
                        if (ChronoUnit.DAYS.between(start, endDate) >= 13) {
                            nextPeriod = endDate.plusDays(1);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            if (nextPeriod == null) {
                nextPeriod = start.plusDays(cycleLen);
            }

            long daysUntil = ChronoUnit.DAYS.between(today, nextPeriod);
            String activePhase = findBestActivePhase(phases, today);
            String fertileSummary = findFertileSummary(phases, today);

            String title;
            String dashHeader;
            String discreet;
            String periodLine;
            if (activePeriodPhase != null) {
                int pDay = (int) ChronoUnit.DAYS.between(activePeriodPhase.start, today) + 1;
                long left = Math.max(ChronoUnit.DAYS.between(today, activePeriodPhase.end), 0);
                int totalDays = (int) ChronoUnit.DAYS.between(activePeriodPhase.start, activePeriodPhase.end) + 1;
                title = left > 0
                        ? "Period Day " + pDay + " \u00B7 " + left + "d left"
                        : "Period Day " + pDay;
                dashHeader = "Period Day " + pDay;
                discreet = "P" + pDay;
                periodLine = "Day " + pDay + " of " + totalDays;
            } else if (phases.isEmpty() && cycleDay <= periodLen) {
                int left = Math.max(periodLen - cycleDay, 0);
                title = left > 0
                        ? "Period Day " + cycleDay + " \u00B7 " + left + "d left"
                        : "Period Day " + cycleDay;
                dashHeader = "Period Day " + cycleDay;
                discreet = "P" + cycleDay;
                periodLine = "Day " + cycleDay + " of " + periodLen;
            } else if (daysUntil > 0) {
                title = "Period in " + daysUntil + (daysUntil == 1 ? " day" : " days");
                dashHeader = title;
                discreet = "D" + cycleDay + " \u00B7 -" + daysUntil + "d";
                periodLine = nextPeriod.format(SHORT_DATE) + " \u00B7 " + daysUntil + "d";
            } else if (daysUntil == 0) {
                title = "Period expected today";
                dashHeader = title;
                discreet = "D" + cycleDay + " \u00B7 0d";
                periodLine = "Expected today";
            } else {
                long late = -daysUntil;
                title = "Period " + late + "d late";
                dashHeader = title;
                discreet = "D" + cycleDay + " \u00B7 +" + late + "d";
                periodLine = late + "d late";
            }

            String preds = formatMatchingPredictions(prefs.getString(KEY_PREDICTIONS, null), cycleDay);
            String shortAvgLine = (storedCycleLen > 0 || lastCycleLen > 0)
                    ? cycleLen + "d cycle \u00B7 " + periodLen + "d"
                    : periodLen + "d period";

            String subtitle;
            if (preds != null) {
                subtitle = "Day " + cycleDay + " of " + cycleLen + " \u00B7 " + preds;
            } else {
                subtitle = "Cycle Day " + cycleDay + " of " + cycleLen;
            }

            String badge = activePhase != null ? activePhase : "";
            String phaseKey = resolvePhaseKey(activePhase, activePeriodPhase != null || (phases.isEmpty() && cycleDay <= periodLen));
            String dashFertile = fertileSummary != null ? fertileSummary : shortAvgLine;
            String dashFooter = preds != null
                    ? "Predicted: " + preds
                    : "Cycle Day " + cycleDay + " of " + cycleLen;

            // Compute 1-based cycle day ranges for Cycle Ring & Timeline Bar graphs.
            int graphPeriodLen = periodLen;
            if (activePeriodPhase != null) {
                graphPeriodLen = Math.max((int) ChronoUnit.DAYS.between(activePeriodPhase.start, activePeriodPhase.end) + 1, 1);
            }
            int fertileStartDay = 0;
            int fertileEndDay = 0;
            int ovulationDay = 0;
            int pmsStartDay = 0;
            int pmsEndDay = 0;
            for (PhaseEntry p : phases) {
                int sDay = (int) ChronoUnit.DAYS.between(start, p.start) + 1;
                int eDay = (int) ChronoUnit.DAYS.between(start, p.end) + 1;
                if (eDay < 1 || sDay > cycleLen) continue;
                String lower = p.type.toLowerCase(Locale.US);
                if (lower.contains("ovul")) {
                    ovulationDay = Math.max(1, Math.min(sDay, cycleLen));
                } else if (lower.contains("fertile") || lower.contains("conception")) {
                    int cs = Math.max(1, sDay);
                    int ce = Math.min(cycleLen, eDay);
                    fertileStartDay = fertileStartDay == 0 ? cs : Math.min(fertileStartDay, cs);
                    fertileEndDay = fertileEndDay == 0 ? ce : Math.max(fertileEndDay, ce);
                } else if ("pms".equals(lower)) {
                    pmsStartDay = Math.max(1, sDay);
                    pmsEndDay = Math.min(cycleLen, eDay);
                }
            }
            if (ovulationDay > 0 && fertileStartDay == 0) {
                fertileStartDay = Math.max(1, ovulationDay - 3);
                fertileEndDay = Math.min(cycleLen, ovulationDay + 1);
            }

            return new Snapshot(
                    title, subtitle, badge, phaseKey, discreet, dashHeader, periodLine, dashFertile, dashFooter,
                    cycleDay, cycleLen, graphPeriodLen,
                    fertileStartDay, fertileEndDay, ovulationDay, pmsStartDay, pmsEndDay, true
            );
        } catch (Throwable t) {
            return new Snapshot("Clue", "Tap to open", "", "none", "--", "Clue", "Tap to open", "--", "",
                    1, 28, 5, 0, 0, 0, 0, 0, false);
        }
    }

    private static String resolvePhaseKey(String activePhase, boolean inPeriod) {
        if (inPeriod) return "period";
        if (activePhase == null || activePhase.isEmpty()) return "none";
        String lower = activePhase.toLowerCase(Locale.US);
        if (lower.contains("period")) return "period";
        if (lower.contains("fertile") || lower.contains("ovul")) return "fertile";
        if (lower.contains("pms")) return "pms";
        return "none";
    }

    private static List<PhaseEntry> parsePhases(String raw) {
        List<PhaseEntry> out = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        for (String entry : raw.split("\\|")) {
            String[] parts = entry.split(":");
            if (parts.length != 3) continue;
            try {
                out.add(new PhaseEntry(parts[0], LocalDate.parse(parts[1]), LocalDate.parse(parts[2])));
            } catch (Throwable ignored) {
            }
        }
        return out;
    }

    private static int phasePriority(String type) {
        if ("Period".equalsIgnoreCase(type)) return 100;
        if ("Ovulation".equalsIgnoreCase(type)) return 90;
        if ("Pms".equalsIgnoreCase(type)) return 80;
        if ("ConceptionHigh".equalsIgnoreCase(type)) return 75;
        if ("Fertile".equalsIgnoreCase(type) || "Conception".equalsIgnoreCase(type)) return 70;
        if (type.startsWith("Early") || type.startsWith("Mid") || type.startsWith("Late")) return 50;
        return 30;
    }

    private static String findBestActivePhase(List<PhaseEntry> phases, LocalDate today) {
        PhaseEntry best = null;
        int bestPrio = -1;
        for (PhaseEntry p : phases) {
            if (!today.isBefore(p.start) && !today.isAfter(p.end)) {
                int prio = phasePriority(p.type);
                if (prio > bestPrio) {
                    best = p;
                    bestPrio = prio;
                }
            }
        }
        return best != null ? formatPhaseName(best.type) : null;
    }

    private static String findFertileSummary(List<PhaseEntry> phases, LocalDate today) {
        PhaseEntry active = null;
        PhaseEntry upcoming = null;
        for (PhaseEntry p : phases) {
            String lower = p.type.toLowerCase(Locale.US);
            if (!lower.contains("fertile") && !lower.contains("ovul") && !lower.contains("conception")) {
                continue;
            }
            if (!today.isBefore(p.start) && !today.isAfter(p.end)) {
                if (active == null || phasePriority(p.type) > phasePriority(active.type)) {
                    active = p;
                }
            } else if (today.isBefore(p.start)) {
                if (upcoming == null || p.start.isBefore(upcoming.start)) {
                    upcoming = p;
                }
            }
        }
        if (active != null) {
            String label = formatPhaseName(active.type);
            return active.start.equals(active.end)
                    ? label + ": today (" + active.start.format(SHORT_DATE) + ")"
                    : label + ": active (" + active.start.format(SHORT_DATE) + "\u2013" + active.end.format(SHORT_DATE) + ")";
        }
        if (upcoming != null) {
            long days = ChronoUnit.DAYS.between(today, upcoming.start);
            return formatPhaseName(upcoming.type) + ": in " + days + "d (" + upcoming.start.format(SHORT_DATE) + ")";
        }
        return null;
    }

    private static String formatPhaseName(String raw) {
        if ("Pms".equalsIgnoreCase(raw)) return "PMS";
        if ("ConceptionHigh".equalsIgnoreCase(raw)) return "High fertility";
        if ("Fertile".equalsIgnoreCase(raw)) return "Fertile window";
        // Split CamelCase (e.g. EarlyFollicular -> Early follicular)
        String spaced = raw.replaceAll("([a-z])([A-Z])", "$1 $2").replace('_', ' ').replace('-', ' ').trim();
        if (spaced.isEmpty()) return raw;
        return Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1).toLowerCase(Locale.US);
    }

    private static String formatMatchingPredictions(String raw, int cycleDay) {
        if (raw == null || raw.isEmpty()) return null;
        Set<String> matched = new LinkedHashSet<>();
        for (String entry : raw.split("\\|")) {
            String[] parts = entry.split(":");
            if (parts.length != 3) continue;
            try {
                int s = Integer.parseInt(parts[1]);
                int e = Integer.parseInt(parts[2]);
                if (cycleDay >= s && cycleDay <= e) {
                    matched.add(prettifyLabel(parts[0]));
                    if (matched.size() >= 3) break;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        if (matched.isEmpty()) return null;
        List<String> list = new ArrayList<>(matched);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) out.append(", ");
            out.append(list.get(i));
        }
        return out.toString();
    }

    private static String prettifyLabel(String raw) {
        String spaced = raw.replace('_', ' ').replace('-', ' ').trim();
        if (spaced.isEmpty()) return raw;
        return Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1).toLowerCase(Locale.US);
    }
}
