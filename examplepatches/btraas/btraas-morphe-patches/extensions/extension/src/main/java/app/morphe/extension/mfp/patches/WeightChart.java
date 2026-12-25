package app.morphe.extension.mfp.patches;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.mfp.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;

/**
 * The measurements screen's weight chart, drawn by the app: more or fewer axis labels (and
 * grid lines), and a dashed goal line from the goal's start to the goal weight on its date.
 */
@SuppressWarnings({"unused", "rawtypes", "unchecked"})
public final class WeightChart {
    /** Color of the goal line. */
    private static final int GOAL_LINE_COLOR = 0xFF9E9E9E;

    /** The goal line of the chart being drawn: {start x, start y, end x, end y} in dates and weights. */
    private static volatile double[] goalLine;

    /** The chart's x values (days) of each drawn chart, to the entries they come from. */
    private static final Map<Object, List> chartEntries = new WeakHashMap<>();

    private WeightChart() {
    }

    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    // region Injection points of the chart function

    /** If the chart's entries were limited to a range in weeks. */
    private static volatile boolean filtered;

    /** Injection point. The entries of the chart: those of a range in weeks, if one is chosen. */
    public static List entries(List entries, int colorAttribute) {
        filtered = false;
        try {
            if (colorAttribute != ResourceUtils.getAttrIdentifier("colorBrandTertiary")) return entries;
            List result = WeightRanges.filter(entries);
            filtered = result != entries && !result.isEmpty();
            return filtered ? result : entries;
        } catch (Exception ex) {
            Logger.printException(() -> "WeightChart entries failure", ex);
            return entries;
        }
    }

    /**
     * Injection point. The range of the y axis: {min, max}. Includes the goal line.
     *
     * @param pair A kotlin Pair of Doubles.
     */
    public static Object yRange(List entries, Object pair, int colorAttribute) {
        goalLine = null;
        currentEntries = null;
        weight = colorAttribute != 0 && colorAttribute == ResourceUtils.getAttrIdentifier("colorBrandTertiary");
        try {
            if (!isWeight(entries)) return pair;
            currentEntries = entries;
            if (filtered) pair = weightRange(entries, pair);
            double[] line = goalLineFor(entries);
            goalLine = line;
            if (line == null) return pair;
            double min = number(pair, 0), max = number(pair, 1);
            double low = Math.min(line[1], line[3]), high = Math.max(line[1], line[3]);
            if (low >= min && high <= max) return pair;
            min = Math.floor(Math.min(min, low - 1));
            max = Math.ceil(Math.max(max, high + 1));
            Constructor constructor = pair.getClass().getConstructor(Object.class, Object.class);
            return constructor.newInstance(min, max);
        } catch (Exception ex) {
            Logger.printException(() -> "WeightChart yRange failure", ex);
            return pair;
        }
    }

    /** The app's weight range for these entries: 1 below the lowest to 1 above the highest. */
    private static Object weightRange(List entries, Object pair) throws Exception {
        double low = Double.MAX_VALUE, high = -Double.MAX_VALUE;
        for (Object entry : entries) {
            Double value = chartValue(entry);
            if (value == null) continue;
            low = Math.min(low, value);
            high = Math.max(high, value);
        }
        if (low > high) return pair;
        Constructor constructor = pair.getClass().getConstructor(Object.class, Object.class);
        return constructor.newInstance(Math.floor((low - 1) * 10) / 10, Math.ceil((high + 1) * 10) / 10);
    }

    /** The value the chart draws for an entry: its second double field, in the user's unit. */
    private static Double chartValue(Object entry) {
        int doubles = 0;
        for (Field field : entry.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.getType() != double.class) continue;
            try {
                field.setAccessible(true);
                if (++doubles == 2) return field.getDouble(entry);
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    /** Injection point. The step between y axis labels (and grid lines). */
    public static int yStep(List entries, Object pair, int step) {
        try {
            int labels = labels(Settings.WEIGHT_CHART_Y_LABELS.get());
            if (labels <= 1 || !isWeight(entries)) return step;
            double range = number(pair, 1) - number(pair, 0);
            return Math.max(1, (int) Math.ceil(range / (labels - 1)));
        } catch (Exception ex) {
            Logger.printException(() -> "WeightChart yStep failure", ex);
            return step;
        }
    }

    /** Injection point. The days between x axis labels. */
    public static double xSpacing(List entries, double spacing) {
        try {
            int labels = labels(Settings.WEIGHT_CHART_X_LABELS.get());
            if (labels <= 1 && filtered) return Math.max(1, WeightRanges.activeDays() / 5.0);
            if (labels <= 1 || !isWeight(entries) || entries.size() < 2) return spacing;
            long first = Long.MAX_VALUE, last = Long.MIN_VALUE;
            for (Object entry : entries) {
                LocalDate date = date(entry);
                if (date == null) continue;
                first = Math.min(first, date.toEpochDay());
                last = Math.max(last, date.toEpochDay());
            }
            if (last <= first) return spacing;
            return Math.max(1, Math.ceil((last - first) / (double) (labels - 1)));
        } catch (Exception ex) {
            Logger.printException(() -> "WeightChart xSpacing failure", ex);
            return spacing;
        }
    }

    /** The entries of the chart being drawn. */
    private static volatile List currentEntries;

    /** Injection point. The chart's x values (days), made from the entries of the chart being drawn. */
    public static void register(Object xValues) {
        List entries = currentEntries;
        if (entries == null) return;
        synchronized (chartEntries) {
            chartEntries.put(xValues, entries);
        }
    }

    /** Injection point. The line styles: adds a dashed line for the goal line. */
    public static List lines(List lines) {
        try {
            if (goalLine == null || lines == null || lines.isEmpty()) return lines;
            Object line = lines.get(0);
            Object dashed = copyLine(line, GOAL_LINE_COLOR);
            if (dashed == null) return lines;
            List result = new ArrayList(lines);
            result.add(dashed);
            return result;
        } catch (Exception ex) {
            Logger.printException(() -> "WeightChart lines failure", ex);
            return lines;
        }
    }

    /**
     * Injection point. Called after the chart's series was added to the chart model builder:
     * adds the goal line as a second series.
     */
    public static void addGoalSeries(Object builder, Object xValues) {
        List entries;
        synchronized (chartEntries) {
            entries = chartEntries.get(xValues);
        }
        if (entries == null) return;
        try {
            double[] line = goalLineFor(entries);
            if (line == null) return;
            // The chart's x values are days from a date of the app's: find it from an entry.
            List xs = (List) xValues;
            double offset = Double.NaN;
            double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE;
            for (int i = 0; i < xs.size() && i < entries.size(); i++) {
                double x = ((Number) xs.get(i)).doubleValue();
                minX = Math.min(minX, x);
                maxX = Math.max(maxX, x);
                LocalDate date = date(entries.get(i));
                if (Double.isNaN(offset) && date != null) offset = x - date.toEpochDay();
            }
            if (Double.isNaN(offset)) return;
            ArrayList<Double> goalX = new ArrayList<>();
            ArrayList<Double> goalY = new ArrayList<>();
            goalX.add(line[0] + offset);
            goalY.add(line[1]);
            goalX.add(line[2] + offset);
            goalY.add(line[3]);
            for (Method method : builder.getClass().getMethods()) {
                Class<?>[] params = method.getParameterTypes();
                if (params.length == 2 && params[0].isInstance(goalX) && params[1].isInstance(goalY)
                        && method.getReturnType() == void.class && !Modifier.isStatic(method.getModifiers())) {
                    method.invoke(builder, goalX, goalY);
                    return;
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "WeightChart addGoalSeries failure", ex);
        }
    }

    // endregion

    /**
     * The part of the goal line within the dates of the entries: {start day, start weight,
     * end day, end weight}, in epoch days and the chart's unit. Null without a goal date.
     */
    static double[] goalLineFor(List entries) {
        GoalDate.Goal goal = GoalDate.get();
        if (goal == null || entries == null || entries.isEmpty()) return null;
        long first = Long.MAX_VALUE, last = Long.MIN_VALUE;
        for (Object entry : entries) {
            LocalDate date = date(entry);
            if (date == null) continue;
            first = Math.min(first, date.toEpochDay());
            last = Math.max(last, date.toEpochDay());
        }
        if (first == Long.MAX_VALUE) return null;
        last = Math.max(last, LocalDate.now().toEpochDay());
        double startX = goal.startDate.toEpochDay(), endX = goal.goalDate.toEpochDay();
        if (endX <= startX) return null;
        if (WeightRanges.startToGoal()) last = (long) endX;
        double fromX = Math.max(startX, first), toX = Math.min(endX, last);
        if (toX <= fromX) return null;
        double slope = (goal.goalWeight - goal.startWeight) / (endX - startX);
        boolean kilograms = "kg".equals(Settings.WEIGHT_UNIT_DETECTED.get());
        double fromY = goal.startWeight + slope * (fromX - startX);
        double toY = goal.startWeight + slope * (toX - startX);
        if (kilograms) {
            fromY /= 2.20462;
            toY /= 2.20462;
        }
        return new double[]{fromX, fromY, toX, toY};
    }

    /** If the chart being drawn shows weights: the app draws weight in its tertiary brand color. */
    private static volatile boolean weight;

    private static boolean isWeight(List entries) {
        return weight && entries != null && !entries.isEmpty();
    }

    private static LocalDate date(Object entry) {
        double[] point = WeightProgressPatch.point(entry);
        if (point == null) {
            // Entries the chart shows but the list does not: the time field only.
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
        return Instant.ofEpochMilli((long) point[0]).atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private static int labels(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    /** The first or second value of a kotlin Pair, whose fields are renamed. */
    private static double number(Object pair, int index) throws Exception {
        int found = 0;
        for (Field field : pair.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            Object value = field.get(pair);
            if (!(value instanceof Number)) continue;
            if (found++ == index) return ((Number) value).doubleValue();
        }
        throw new IllegalStateException("Pair value " + index + " not found");
    }

    /**
     * A copy of the chart's line style in another color, dashed: the line class takes its fill,
     * a color fill made from a color; its stroke is replaced by the dashed stroke of the same
     * interface (its "b" class).
     */
    private static Object copyLine(Object line, int color) throws Exception {
        Field fillField = null, strokeField = null;
        for (Field field : line.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            Object value = field.get(line);
            if (value == null) continue;
            if (fillField == null) fillField = field; // The first field: the fill.
            else if (strokeField == null && value.getClass().getEnclosingClass() != null
                    && value.getClass().getEnclosingClass().isInterface()) strokeField = field;
        }
        if (fillField == null || strokeField == null) return null;
        Object fill = newColorFill(fillField.get(line), color);
        if (fill == null) return null;
        Constructor lineConstructor = null;
        for (Constructor constructor : line.getClass().getConstructors()) {
            if (constructor.getParameterTypes().length == 1 && constructor.getParameterTypes()[0].isInstance(fill)) {
                lineConstructor = constructor;
            }
        }
        if (lineConstructor == null) return null;
        Object copy = lineConstructor.newInstance(fill);
        Class<?> strokeInterface = strokeField.get(line).getClass().getEnclosingClass();
        Class<?> dashed = Class.forName(strokeInterface.getName() + "$b", true, line.getClass().getClassLoader());
        Constructor dashedConstructor = dashed.getDeclaredConstructor();
        dashedConstructor.setAccessible(true);
        strokeField.set(copy, dashedConstructor.newInstance());
        return copy;
    }

    /** A new object of a class, without calling a constructor when it has none without parameters. */
    static Object newInstance(Class<?> type) throws Exception {
        try {
            Constructor constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (NoSuchMethodException ex) {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Object unsafe = theUnsafe.get(null);
            return unsafeClass.getMethod("allocateInstance", Class.class).invoke(unsafe, type);
        }
    }

    /**
     * A copy of a color fill in another color: its color object (made from an int) and its
     * Paint are replaced, other fields are copied.
     */
    private static Object newColorFill(Object fill, int color) throws Exception {
        Object copy = newInstance(fill.getClass());
        boolean colored = false;
        for (Class<?> c = fill.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                Object value = field.get(fill);
                if (value instanceof android.graphics.Paint) {
                    android.graphics.Paint paint = new android.graphics.Paint((android.graphics.Paint) value);
                    paint.setColor(color);
                    value = paint;
                } else if (value != null) {
                    for (Constructor constructor : value.getClass().getDeclaredConstructors()) {
                        Class<?>[] params = constructor.getParameterTypes();
                        if (params.length == 1 && params[0] == int.class && value.getClass().getDeclaredFields().length > 0) {
                            constructor.setAccessible(true);
                            value = constructor.newInstance(color);
                            colored = true;
                            break;
                        }
                    }
                }
                field.set(copy, value);
            }
        }
        return colored ? copy : null;
    }
}
