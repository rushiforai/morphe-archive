package app.morphe.extension.mfp.patches;

import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Adapter;
import android.widget.HeaderViewListAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.WeakHashMap;

import app.morphe.extension.mfp.Reflection;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;

/**
 * The weight progress screen (Progress tab, and the screen opened from the dashboard): shows the
 * estimated weekly change for the selected time range above the chart, and on each entry the
 * change since the previous entry, in green toward the goal weight and red away from it.
 */
@SuppressWarnings("unused")
public final class WeightProgressPatch {
    private static final double POUNDS_PER_KILOGRAM = 2.20462;
    private static final String WEIGHT_UNIT_CLASS = "com.myfitnesspal.platform.units.Weight";

    /** Name of the user weight service method that returns the goal weight in pounds. */
    static String goalWeightMethodName() {
        return ""; // Modified during patching.
    }

    /**
     * Entry value views changed by this patch: the app's text, the text shown, and the history
     * version it was computed with.
     */
    private static final Map<TextView, Object[]> shownValues = new WeakHashMap<>();

    /** The progress screen fragment whose view is being created. */
    private static java.lang.ref.WeakReference<Object> creatingFragment = new java.lang.ref.WeakReference<>(null);

    /**
     * Injection point. Called with the progress screen fragment when it starts creating its view.
     */
    public static void onProgressViewCreating(Object fragment) {
        creatingFragment = new java.lang.ref.WeakReference<>(fragment);
    }

    /**
     * Injection point. Called with the progress screen fragment's view, once created.
     */
    public static void onProgressViewCreated(View root) {
        try {
            Object fragment = creatingFragment.get();
            if (root == null || fragment == null) return;
            ListView list = find(root, ListView.class);
            if (list == null) return;
            new Screen(fragment, root, list).attach();
        } catch (Exception ex) {
            Logger.printException(() -> "onProgressViewCreated failure", ex);
        }
    }

    private static <T extends View> T find(View view, Class<T> type) {
        if (type.isInstance(view)) return type.cast(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                T found = find(group.getChildAt(i), type);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static final class Screen {
        private final Object fragment;
        private final View root;
        private final ListView list;
        private final int valueId = ResourceUtils.getIdIdentifier("value");
        private final int chartId = ResourceUtils.getIdIdentifier("vicoContainer");

        private boolean kilograms;
        private double goalPounds;
        /** Every weight entry: time in milliseconds to pounds. Loaded once, in the background. */
        private TreeMap<Long, Double> history;
        private int historyVersion;
        private boolean loading;

        private TextView rate;
        /** The adapter entries the rate was computed from. */
        private List<Object> rateEntries;
        /** The range and history version the rate was computed with. */
        private String rateKey;

        Screen(Object fragment, View root, ListView list) {
            this.fragment = fragment;
            this.root = root;
            this.list = list;
        }

        void attach() {
            readUser();
            if (WeightChart.isPatchIncluded()) WeightRanges.attach(fragment, root);
            list.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    if (!list.isAttachedToWindow()) return true;
                    try {
                        return !update();
                    } catch (Exception ex) {
                        list.getViewTreeObserver().removeOnPreDrawListener(this);
                        Logger.printException(() -> "WeightProgressPatch update failure", ex);
                        return true;
                    }
                }
            });
        }

        /** Unit and goal weight, from the fragment's user weight service. */
        private void readUser() {
            Object service = weightService();
            if (service == null) return;
            try {
                for (Method method : service.getClass().getMethods()) {
                    if (method.getParameterTypes().length == 0 && method.getReturnType().getName().equals(WEIGHT_UNIT_CLASS)) {
                        Object unit = method.invoke(service);
                        kilograms = unit instanceof Enum && ((Enum<?>) unit).name().startsWith("KILOGRAM");
                    }
                }
                String goalName = goalWeightMethodName();
                if (!goalName.isEmpty()) {
                    goalPounds = ((Number) service.getClass().getMethod(goalName).invoke(service)).doubleValue();
                    GoalDate.setGoalPounds(goalPounds);
                }
                Object profile = userProfile();
                if (profile != null) GoalDate.setStartFromProfile(profile);
            } catch (Exception ex) {
                Logger.printDebug(() -> "WeightProgressPatch user weight unavailable: " + ex);
            }
        }

        /**
         * The user's profile (MfpProfile, with the starting weight and its date): from an object
         * the fragment holds whose getUser() returns a user with getUserProfile().
         */
        private Object userProfile() {
            for (Class<?> c = fragment.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field field : c.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                    try {
                        field.setAccessible(true);
                        Object value = Reflection.unwrapLazy(field.get(fragment));
                        Object profile = profileFrom(value, 2);
                        if (profile != null) return profile;
                    } catch (Exception ignored) {
                    }
                }
            }
            return null;
        }

        /** The profile from getUser().getUserProfile() of this object, or of the objects it holds. */
        private static Object profileFrom(Object value, int depth) throws Exception {
            if (value == null) return null;
            for (Method method : value.getClass().getMethods()) {
                if (method.getName().equals("getUser") && method.getParameterTypes().length == 0) {
                    Object user = method.invoke(value);
                    if (user == null) return null;
                    Method getProfile = user.getClass().getMethod("getUserProfile");
                    return getProfile.invoke(user);
                }
            }
            if (depth <= 0 || value.getClass().getName().startsWith("java")) return null;
            for (Field field : value.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                field.setAccessible(true);
                Object inner = Reflection.unwrapLazy(field.get(value));
                if (inner == null || inner == value) continue;
                try {
                    Object profile = profileFrom(inner, depth - 1);
                    if (profile != null) return profile;
                } catch (Exception ignored) {
                }
            }
            return null;
        }

        /** The fragment's user weight service: a method with no parameters returns the unit. */
        private Object weightService() {
            return injected(value -> progressMethod(value) == null && hasUnitGetter(value));
        }

        /** The fragment's progress service: a method takes the measurement type, days and unit. */
        private Object progressService() {
            return injected(value -> progressMethod(value) != null);
        }

        private Object injected(java.util.function.Predicate<Object> match) {
            for (Class<?> c = fragment.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field field : c.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                    try {
                        field.setAccessible(true);
                        Object value = Reflection.unwrapLazy(field.get(fragment));
                        if (value != null && match.test(value)) return value;
                    } catch (Exception ignored) {
                    }
                }
            }
            return null;
        }

        private static boolean hasUnitGetter(Object service) {
            for (Method method : service.getClass().getMethods()) {
                if (method.getParameterTypes().length == 0 && method.getReturnType().getName().equals(WEIGHT_UNIT_CLASS)) {
                    return true;
                }
            }
            return false;
        }

        /** The progress service method that lists entries: (type, days, unit). */
        private static Method progressMethod(Object service) {
            for (Method method : service.getClass().getMethods()) {
                Class<?>[] params = method.getParameterTypes();
                if (params.length == 3 && params[0] == String.class && params[1] == int.class
                        && params[2].getName().equals(WEIGHT_UNIT_CLASS) && List.class.isAssignableFrom(method.getReturnType())) {
                    return method;
                }
            }
            return null;
        }

        private void loadHistory() {
            if (loading) return;
            loading = true;
            Object service = progressService();
            Method method = service == null ? null : progressMethod(service);
            if (method == null) return;
            new Thread(() -> {
                try {
                    Object pounds = null;
                    for (Object constant : method.getParameterTypes()[2].getEnumConstants()) {
                        if (((Enum<?>) constant).name().startsWith("POUND")) pounds = constant;
                    }
                    // Ten years back, so the first entry of the time range has a previous one.
                    List<?> entries = (List<?>) method.invoke(service, "Weight", 3650, pounds);
                    TreeMap<Long, Double> all = new TreeMap<>();
                    for (Object entry : entries) {
                        double[] point = point(entry);
                        if (point != null) all.put((long) point[0], point[1]);
                    }
                    new Handler(Looper.getMainLooper()).post(() -> {
                        history = all;
                        historyVersion++;
                        list.invalidate();
                    });
                } catch (Exception ex) {
                    Logger.printException(() -> "WeightProgressPatch history failure", ex);
                }
            }).start();
        }

        /** @return If views were changed, so the frame should be drawn again. */
        private boolean update() {
            Adapter adapter = list.getAdapter();
            if (adapter instanceof HeaderViewListAdapter) adapter = ((HeaderViewListAdapter) adapter).getWrappedAdapter();
            boolean weight = adapter != null && isWeight(adapter);
            if (WeightChart.isPatchIncluded()) {
                WeightRanges.onWeightShown(fragment, root, weight);
                if (weight && WeightRanges.filterList(adapter)) return true;
            }
            if (!weight) {
                if (rate != null) rate.setVisibility(View.GONE);
                return false;
            }
            if (history == null) loadHistory();

            List<Object> entries = new ArrayList<>();
            for (int i = 0; i < adapter.getCount(); i++) entries.add(adapter.getItem(i));
            if (rateEntries != null && !entries.equals(rateEntries) && history != null) {
                // An entry was added, changed or deleted: load every entry again.
                history = null;
                loading = false;
                loadHistory();
            }
            boolean changed = updateRate(entries);

            int headers = list.getHeaderViewsCount();
            for (int i = 0; i < list.getChildCount(); i++) {
                int position = list.getFirstVisiblePosition() + i - headers;
                if (position < 0 || position >= entries.size()) continue;
                TextView value = list.getChildAt(i).findViewById(valueId);
                if (value != null && showChange(value, entries.get(position), entries)) changed = true;
            }
            return changed;
        }

        /** If the list shows weights, and not another measurement. */
        private boolean isWeight(Adapter adapter) {
            for (Field field : adapter.getClass().getDeclaredFields()) {
                // An enum, though not marked as one in the app.
                if (Enum.class.isAssignableFrom(field.getType()) && field.getType().getName().endsWith("ProgressEntryAdapter$ViewType")) {
                    try {
                        field.setAccessible(true);
                        Object type = field.get(adapter);
                        return type != null && ((Enum<?>) type).name().equals("Weight");
                    } catch (Exception ex) {
                        return false;
                    }
                }
            }
            return false;
        }

        private boolean updateRate(List<Object> entries) {
            String key = WeightRanges.rangeKey(fragment) + "/" + historyVersion;
            if (entries.equals(rateEntries) && key.equals(rateKey) && rate != null && rate.getVisibility() == View.VISIBLE) return false;
            rateEntries = entries;
            rateKey = key;
            List<double[]> samples = new ArrayList<>();
            double[] latest = null;
            for (double[] point : rateSamples(entries)) {
                samples.add(new double[]{point[0], toUnit(point[1])});
                if (latest == null || point[0] > latest[0]) latest = point;
            }
            double perWeek = WeightTrend.weeklyRate(samples);
            TextView view = rateView();
            if (view == null) return false;
            if (Double.isNaN(perWeek) || latest == null) {
                view.setVisibility(View.GONE);
                return true;
            }
            view.setText(WeightTrend.rateText(perWeek, kilograms));
            Integer color = WeightTrend.rateColor(toUnit(latest[1]), perWeek, toUnit(goalPounds));
            view.setTextColor(color != null ? color : secondaryColor());
            view.setVisibility(View.VISIBLE);
            return true;
        }

        /**
         * The entries in the chart's selected range: {time, pounds}. From every entry once
         * loaded, else the list's. Since the starting weight, includes the starting weight.
         */
        private List<double[]> rateSamples(List<Object> entries) {
            List<double[]> points = new ArrayList<>();
            java.time.LocalDate start = WeightRanges.rangeStart(fragment);
            long from = start == null ? Long.MIN_VALUE
                    : start.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
            if (history != null) {
                for (Map.Entry<Long, Double> entry : history.tailMap(from, true).entrySet()) {
                    points.add(new double[]{entry.getKey(), entry.getValue()});
                }
            } else {
                for (Object entry : entries) {
                    double[] point = point(entry);
                    if (point != null && point[0] >= from) points.add(point);
                }
            }
            if (WeightRanges.isSinceStart(fragment) && start != null && GoalDate.startPounds() > 0) {
                boolean found = false;
                for (double[] point : points) {
                    if (point[0] < from + 24 * 60 * 60 * 1000L) found = true;
                }
                if (!found) points.add(new double[]{from, GoalDate.startPounds()});
            }
            return points;
        }

        /** The rate text, added above the chart. */
        private TextView rateView() {
            if (rate != null) return rate;
            View chart = list.findViewById(chartId);
            if (chart == null || !(chart.getParent() instanceof LinearLayout)) return null;
            LinearLayout header = (LinearLayout) chart.getParent();
            TextView view = new TextView(list.getContext());
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            view.setTypeface(Typeface.DEFAULT_BOLD);
            view.setGravity(Gravity.END);
            int padding = Math.round(16 * list.getResources().getDisplayMetrics().density);
            view.setPadding(padding, padding / 2, padding, 0);
            header.addView(view, 0, new LinearLayout.LayoutParams(-1, -2));
            rate = view;
            return view;
        }

        private int secondaryColor() {
            TypedValue value = new TypedValue();
            list.getContext().getTheme().resolveAttribute(android.R.attr.textColorSecondary, value, true);
            try {
                return value.resourceId != 0 ? list.getContext().getColor(value.resourceId) : value.data;
            } catch (Exception ex) {
                return 0xFF8E8E93;
            }
        }

        /** Adds the change since the previous entry after the entry's value. */
        private boolean showChange(TextView value, Object entry, List<Object> entries) {
            CharSequence current = value.getText();
            Object[] shown = shownValues.get(value);
            if (shown != null && shown[1].toString().contentEquals(current)) {
                if ((int) shown[2] == historyVersion) return false;
                current = (CharSequence) shown[0]; // Computed before every entry was loaded.
            }

            double[] point = point(entry);
            if (point == null) return false;
            Double previous = previousPounds((long) point[0], entries);
            if (previous == null) {
                // The first entry: nothing to compare with.
                boolean restore = shown != null && shownValues.remove(value) != null;
                if (restore) value.setText(current);
                return restore;
            }
            double from = WeightTrend.round(toUnit(previous));
            double to = WeightTrend.round(toUnit(point[1]));
            Integer color = WeightTrend.color(from, to, toUnit(goalPounds));

            SpannableStringBuilder text = new SpannableStringBuilder(current);
            int start = text.length();
            text.append("  ").append(WeightTrend.changeText(to - from, kilograms));
            text.setSpan(new RelativeSizeSpan(0.8f), start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            text.setSpan(new ForegroundColorSpan(color != null ? color : secondaryColor()), start, text.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            value.setText(text);
            shownValues.put(value, new Object[]{current, value.getText(), historyVersion});
            return true;
        }

        /** Pounds of the latest entry before this time, from every entry, or else the list. */
        private Double previousPounds(long time, List<Object> entries) {
            TreeMap<Long, Double> all = history;
            if (all == null) {
                all = new TreeMap<>();
                for (Object entry : entries) {
                    double[] point = point(entry);
                    if (point != null) all.put((long) point[0], point[1]);
                }
            }
            Map.Entry<Long, Double> before = all.lowerEntry(time);
            return before == null ? null : before.getValue();
        }

        private double toUnit(double pounds) {
            return kilograms ? pounds / POUNDS_PER_KILOGRAM : pounds;
        }
    }

    /**
     * {time in milliseconds, pounds} of an entry, or null if it is not shown: its time (a Date
     * or ZonedDateTime), first double field (pounds) and first boolean field (shown).
     */
    static double[] point(Object entry) {
        if (entry == null) return null;
        Long time = null;
        Double pounds = null;
        Boolean include = null;
        for (Class<?> c = entry.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                try {
                    field.setAccessible(true);
                    Class<?> type = field.getType();
                    if (time == null && type == Date.class) {
                        Date date = (Date) field.get(entry);
                        if (date != null) time = date.getTime();
                    } else if (time == null && type == ZonedDateTime.class) {
                        ZonedDateTime date = (ZonedDateTime) field.get(entry);
                        if (date != null) time = date.toInstant().toEpochMilli();
                    } else if (type == double.class && pounds == null) {
                        pounds = field.getDouble(entry);
                    } else if (type == boolean.class && include == null) {
                        include = field.getBoolean(entry);
                    }
                } catch (Exception ignored) {
                }
            }
        }
        if (time == null || pounds == null || Boolean.FALSE.equals(include)) return null;
        return new double[]{time, pounds};
    }
}
