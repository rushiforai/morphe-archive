package app.morphe.extension.mfp.patches;

import android.app.AlertDialog;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Adapter;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.mfp.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;

/**
 * More time ranges on the measurements screen's weight chart: 2, 3 and 4 weeks, between the
 * app's 1 week and 1 month. The app has a fixed list of ranges, so these show the app's 1 month
 * range with only the entries of the chosen weeks.
 */
@SuppressWarnings({"rawtypes", "unchecked"})
final class WeightRanges {
    /** Days of the ranges in weeks. */
    private static final int[] WEEKS_DAYS = {14, 21, 28};

    /** The app's ranges, by the names of its GraphPeriod constants and their text resources. */
    private static final String[][] APP_RANGES = {
            {"OneWeek", "one_week"},
            {"OneMonth", "one_month"},
            {"TwoMonths", "two_months"},
            {"ThreeMonths", "three_months"},
            {"SixMonths", "six_months"},
            {"OneYear", "one_year"},
            {"AllTime", "all_time"},
            {"StartingWeight", "since_starting_weight"},
    };

    /** The measurements screen fragment showing weights. */
    private static WeakReference<Object> weightFragment = new WeakReference<>(null);

    private WeightRanges() {
    }

    /** Days of the chosen range in weeks, or 0 for one of the app's ranges. */
    static int weeksDays() {
        try {
            int days = Integer.parseInt(Settings.WEIGHT_RANGE_DAYS.get());
            for (int value : WEEKS_DAYS) if (value == days) return days;
        } catch (NumberFormatException ignored) {
        }
        return 0;
    }

    /** Sets the range in weeks to open the measurements screen with, or 0 for none. */
    static void setWeeksDays(int days) {
        Settings.WEIGHT_RANGE_DAYS.save(String.valueOf(days));
    }

    /** Setting value of the start to goal date range. */
    private static final int START_TO_GOAL = -1;

    private static final String START_TO_GOAL_LABEL = "Start to Goal Date";

    /**
     * If the chart shows from the starting weight to the goal date: the app's since starting
     * weight range, with the goal line drawn on to the goal date.
     */
    static boolean startToGoal() {
        Object fragment = weightFragment.get();
        if (fragment == null || GoalDate.goalDate() == null
                || !String.valueOf(START_TO_GOAL).equals(Settings.WEIGHT_RANGE_DAYS.get())) return false;
        Object period = period(fragment);
        return period != null && "StartingWeight".equals(((Enum) period).name());
    }

    /** The days of a range in weeks shown now on the weight screen, or 0. */
    static int activeDays() {
        Object fragment = weightFragment.get();
        int days = weeksDays();
        if (fragment == null || days == 0) return 0;
        Object period = period(fragment);
        return period != null && "OneMonth".equals(((Enum) period).name()) ? days : 0;
    }

    /**
     * The first day of the chart's selected range: as the app, the range's days before today, or
     * the starting weight date. Null for all time, or if not known.
     */
    static LocalDate rangeStart(Object fragment) {
        Object period = period(fragment);
        if (period == null) return null;
        int weeks = activeDays();
        if (weeks > 0) return LocalDate.now().minusDays(weeks - 1);
        switch (((Enum) period).name()) {
            case "OneWeek": return LocalDate.now().minusDays(6);
            case "OneMonth": return LocalDate.now().minusDays(29);
            case "TwoMonths": return LocalDate.now().minusDays(59);
            case "ThreeMonths": return LocalDate.now().minusDays(89);
            case "SixMonths": return LocalDate.now().minusDays(179);
            case "OneYear": return LocalDate.now().minusDays(364);
            case "StartingWeight": return GoalDate.startDate();
            default: return null;
        }
    }

    /** If the chart's selected range is since the starting weight. */
    static boolean isSinceStart(Object fragment) {
        Object period = period(fragment);
        return period != null && activeDays() == 0 && "StartingWeight".equals(((Enum) period).name());
    }

    /** The name of the selected range, with the range in weeks, to tell when it changes. */
    static String rangeKey(Object fragment) {
        Object period = period(fragment);
        return (period == null ? "" : ((Enum) period).name()) + activeDays() + (startToGoal() ? "goal" : "");
    }

    /** Shows the ranges in weeks in the range menu of the weight screen. */
    static void attach(Object fragment, View root) {
        int id = ResourceUtils.getIdIdentifier("button_time_period");
        View button = id == 0 ? null : root.findViewById(id);
        if (button == null) return;
        // The app sets its listener on the button's layout.
        View target = button instanceof ViewGroup && ((ViewGroup) button).getChildCount() > 0 && !button.hasOnClickListeners()
                ? ((ViewGroup) button).getChildAt(0) : button;
        View.OnClickListener ours = v -> {
            if (period(fragment) == null) return;
            showMenu(v.getContext(), fragment);
        };
        button.setOnClickListener(ours);
        if (target != button) target.setOnClickListener(ours);
    }

    /** Called when the weight screen updates: remembers it, and shows the range in weeks. */
    static void onWeightShown(Object fragment, View root, boolean weight) {
        if (!weight) {
            if (weightFragment.get() == fragment) weightFragment = new WeakReference<>(null);
            return;
        }
        weightFragment = new WeakReference<>(fragment);
        if (startToGoal()) {
            int id = ResourceUtils.getIdIdentifier("button_time_period");
            View button = id == 0 ? null : root.findViewById(id);
            TextView label = button == null ? null : findText(button, string(root.getContext(), "since_starting_weight"));
            if (label != null) label.setText(START_TO_GOAL_LABEL);
            return;
        }
        int days = activeDays();
        if (days == 0) return;
        int id = ResourceUtils.getIdIdentifier("button_time_period");
        View button = id == 0 ? null : root.findViewById(id);
        TextView label = button == null ? null : findText(button, string(root.getContext(), "one_month"));
        if (label != null) label.setText(weeksLabel(days));
    }

    /** The entries of the range in weeks, of the entries of the app's month. */
    static List filter(List entries) {
        int days = activeDays();
        if (days == 0 || entries == null) return entries;
        LocalDate first = LocalDate.now().minusDays(days - 1);
        List result = new ArrayList();
        for (Object entry : entries) {
            LocalDate date = date(entry);
            if (date == null || !date.isBefore(first)) result.add(entry);
        }
        return result;
    }

    /** Shows only the entries of the range in weeks in the list. @return If the list changed. */
    static boolean filterList(Adapter adapter) {
        if (activeDays() == 0) return false;
        List shown = new ArrayList();
        for (int i = 0; i < adapter.getCount(); i++) shown.add(adapter.getItem(i));
        List filtered = filter(shown);
        if (filtered.size() == shown.size()) return false;
        try {
            for (Method method : adapter.getClass().getMethods()) {
                Class<?>[] params = method.getParameterTypes();
                if (params.length == 1 && params[0] == List.class && method.getReturnType() == void.class
                        && method.getDeclaringClass() == adapter.getClass()) {
                    method.invoke(adapter, filtered);
                    return true;
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "WeightRanges filterList failure", ex);
        }
        return false;
    }

    private static void showMenu(Context context, Object fragment) {
        List<String> names = new ArrayList<>();
        List<Object[]> choices = new ArrayList<>(); // {app range name, days in weeks}
        int checked = -1;
        String current = ((Enum) period(fragment)).name();
        int weeks = activeDays();
        boolean toGoal = startToGoal();
        for (String[] range : APP_RANGES) {
            if (range[0].equals("OneMonth")) {
                // The ranges in weeks go after 1 week.
                for (int days : WEEKS_DAYS) {
                    if (weeks == days) checked = names.size();
                    names.add(weeksLabel(days));
                    choices.add(new Object[]{"OneMonth", days});
                }
            }
            String label = string(context, range[1]);
            if (label == null || constant(fragment, range[0]) == null) continue;
            if (weeks == 0 && !toGoal && current.equals(range[0])) checked = names.size();
            names.add(label);
            choices.add(new Object[]{range[0], 0});
            if (range[0].equals("StartingWeight") && GoalDate.goalDate() != null) {
                if (toGoal) checked = names.size();
                names.add(START_TO_GOAL_LABEL);
                choices.add(new Object[]{"StartingWeight", START_TO_GOAL});
            }
        }
        new AlertDialog.Builder(context)
                .setSingleChoiceItems(names.toArray(new String[0]), checked, (dialog, which) -> {
                    dialog.dismiss();
                    Object[] choice = choices.get(which);
                    setWeeksDays((int) choice[1]);
                    choose(fragment, (String) choice[0]);
                })
                .show();
    }

    /** Selects an app range, as the app's range menu does. */
    private static void choose(Object fragment, String name) {
        try {
            Object period = constant(fragment, name);
            for (Method method : fragment.getClass().getMethods()) {
                if (!method.getName().equals("onGraphPeriodChanged") || method.getParameterTypes().length != 1) continue;
                Class<?> eventClass = method.getParameterTypes()[0];
                Object event = WeightChart.newInstance(eventClass);
                for (Field field : eventClass.getDeclaredFields()) {
                    if (!Modifier.isStatic(field.getModifiers()) && field.getType().isInstance(period)) {
                        field.setAccessible(true);
                        field.set(event, period);
                    }
                }
                method.invoke(fragment, event);
                return;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "WeightRanges choose failure", ex);
        }
    }

    /** The fragment's current range, a GraphPeriod. */
    private static Object period(Object fragment) {
        Field field = periodField(fragment);
        try {
            return field == null ? null : field.get(fragment);
        } catch (Exception ex) {
            return null;
        }
    }

    private static Field periodField(Object fragment) {
        for (Field field : fragment.getClass().getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) && field.getType().getName().endsWith(".GraphPeriod")) {
                field.setAccessible(true);
                return field;
            }
        }
        return null;
    }

    /** A GraphPeriod constant, by its name. */
    private static Object constant(Object fragment, String name) {
        Field field = periodField(fragment);
        if (field == null) return null;
        try {
            return field.getType().getField(name).get(null);
        } catch (Exception ex) {
            return null;
        }
    }

    private static String weeksLabel(int days) {
        return (days / 7) + " Weeks";
    }

    private static String string(Context context, String name) {
        int id = ResourceUtils.getStringIdentifier(name);
        return id == 0 ? null : context.getString(id);
    }

    private static TextView findText(View view, String text) {
        if (view instanceof TextView && text != null && text.contentEquals(((TextView) view).getText())) return (TextView) view;
        if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                TextView found = findText(((ViewGroup) view).getChildAt(i), text);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static LocalDate date(Object entry) {
        double[] point = WeightProgressPatch.point(entry);
        if (point != null) return Instant.ofEpochMilli((long) point[0]).atZone(ZoneId.systemDefault()).toLocalDate();
        for (Field field : entry.getClass().getDeclaredFields()) {
            if (field.getType() != java.util.Date.class) continue;
            try {
                field.setAccessible(true);
                java.util.Date date = (java.util.Date) field.get(entry);
                if (date != null) return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            } catch (Exception ignored) {
            }
        }
        return null;
    }
}
