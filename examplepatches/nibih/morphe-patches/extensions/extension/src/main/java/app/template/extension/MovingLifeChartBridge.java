package app.template.extension;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Enhances MovingLife's MPAndroidChart line charts:
 * - Adds a 7-day EMA trend line overlay to smooth out daily water/meal noise
 * - Enables smooth HORIZONTAL_BEZIER curves
 * - Unlocks pinch-to-zoom, double-tap zoom, drag, and smart Y-axis auto-scaling
 */
@SuppressWarnings("unused")
public class MovingLifeChartBridge {

    private static final String TREND_LABEL = "7d EMA Trend";

    public static String readShowTrend() {
        return "true"; // Patched at build time by MovingLifeBetterChartsPatch.
    }

    public static String readSmoothCurves() {
        return "true"; // Patched at build time by MovingLifeBetterChartsPatch.
    }

    public static String readUnlockZoom() {
        return "true"; // Patched at build time by MovingLifeBetterChartsPatch.
    }

    public static void enhanceChart(Object chartObj, Object chartDataObj) {
        if (chartObj == null || chartDataObj == null) return;
        try {
            Class<?> chartCls = chartObj.getClass();
            if (!isLineChart(chartCls)) return;

            if ("true".equals(readUnlockZoom())) {
                invokeBool(chartObj, "setTouchEnabled", true);
                invokeBool(chartObj, "setDragDecelerationEnabled", true);
                invokeBool(chartObj, "setDragEnabled", true);
                invokeBool(chartObj, "setScaleEnabled", true);
                invokeBool(chartObj, "setPinchZoom", true);
                invokeBool(chartObj, "setDoubleTapToZoomEnabled", true);
                invokeBool(chartObj, "setAutoScaleMinMaxEnabled", true);
            }

            List<?> dataSets = getDataSets(chartDataObj);
            if (dataSets == null || dataSets.isEmpty()) return;

            boolean smooth = "true".equals(readSmoothCurves());
            Object bezierMode = smooth ? resolveHorizontalBezierMode() : null;

            Object primarySet = null;
            boolean hasTrend = false;
            for (Object ds : dataSets) {
                if (ds == null) continue;
                if (primarySet == null && ds.getClass().getName().endsWith(".LineDataSet")) {
                    primarySet = ds;
                }
                if (TREND_LABEL.equals(getDataSetLabel(ds))) {
                    hasTrend = true;
                }
                if (smooth && bezierMode != null && ds.getClass().getName().endsWith(".LineDataSet")) {
                    setLineMode(ds, bezierMode);
                }
            }

            if ("true".equals(readShowTrend()) && !hasTrend && primarySet != null) {
                Object trendSet = buildEmaTrendSet(primarySet, bezierMode);
                if (trendSet != null) {
                    @SuppressWarnings("unchecked")
                    List<Object> mutableSets = (List<Object>) dataSets;
                    mutableSets.add(trendSet);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean isLineChart(Class<?> cls) {
        while (cls != null) {
            if ("com.github.mikephil.charting.charts.LineChart".equals(cls.getName())) {
                return true;
            }
            cls = cls.getSuperclass();
        }
        return false;
    }

    private static List<?> getDataSets(Object chartDataObj) {
        try {
            Field f = findField(chartDataObj.getClass(), "OooO");
            if (f != null) {
                Object val = f.get(chartDataObj);
                if (val instanceof List) return (List<?>) val;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Object buildEmaTrendSet(Object primarySet, Object bezierMode) {
        try {
            Field entriesField = findField(primarySet.getClass(), "OooOOo");
            if (entriesField == null) return null;
            Object rawList = entriesField.get(primarySet);
            if (!(rawList instanceof List)) return null;
            List<?> entries = (List<?>) rawList;
            if (entries.size() < 4) return null;

            Class<?> entryCls = Class.forName("com.github.mikephil.charting.data.Entry");
            Constructor<?> entryCtor = entryCls.getConstructor(float.class, float.class);
            Field xField = findField(entryCls, "OooO0Oo");
            Field yField = findField(entryCls, "OooO00o");
            if (xField == null || yField == null) return null;

            List<Object> emaEntries = new ArrayList<>(entries.size());
            double alpha = 2.0 / (7.0 + 1.0); // 7-point EMA
            double ema = Double.NaN;

            for (Object e : entries) {
                if (e == null) continue;
                float x = xField.getFloat(e);
                float y = yField.getFloat(e);
                if (!Float.isFinite(x) || !Float.isFinite(y)) continue;
                ema = Double.isNaN(ema) ? y : (alpha * y + (1.0 - alpha) * ema);
                emaEntries.add(entryCtor.newInstance(x, (float) ema));
            }
            if (emaEntries.size() < 4) return null;

            Class<?> ldsCls = Class.forName("com.github.mikephil.charting.data.LineDataSet");
            Constructor<?> ldsCtor = ldsCls.getConstructor(List.class, String.class);
            Object trendSet = ldsCtor.newInstance(emaEntries, TREND_LABEL);

            if (bezierMode != null) {
                setLineMode(trendSet, bezierMode);
            }
            // Set crisp trend line width via LineDataSet.o000OOo(float)
            try {
                Method setWidth = ldsCls.getMethod("o000OOo", float.class);
                setWidth.invoke(trendSet, 2.2f);
            } catch (Throwable ignored) {
            }
            // Set trend color to Clue/MovingLife Teal (#1C7898) if mColors field exists
            try {
                Field colorsField = findField(ldsCls, "OooO00o");
                if (colorsField != null && List.class.isAssignableFrom(colorsField.getType())) {
                    List<Integer> colors = new ArrayList<>(1);
                    colors.add(0xFF1C7898);
                    colorsField.set(trendSet, colors);
                }
            } catch (Throwable ignored) {
            }

            return trendSet;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object resolveHorizontalBezierMode() {
        try {
            Class<?> modeCls = Class.forName("com.github.mikephil.charting.data.LineDataSet$Mode");
            Object[] constants = modeCls.getEnumConstants();
            if (constants != null && constants.length >= 4) {
                return constants[3]; // HORIZONTAL_BEZIER
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void setLineMode(Object lineDataSet, Object mode) {
        try {
            Method m = lineDataSet.getClass().getMethod("o000000O", mode.getClass());
            m.invoke(lineDataSet, mode);
        } catch (Throwable ignored) {
        }
    }

    private static String getDataSetLabel(Object ds) {
        try {
            Field f = findField(ds.getClass(), "OooO0o0");
            if (f != null && f.getType() == String.class) {
                return (String) f.get(ds);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void invokeBool(Object target, String methodName, boolean arg) {
        try {
            Method m = target.getClass().getMethod(methodName, boolean.class);
            m.invoke(target, arg);
        } catch (Throwable ignored) {
        }
    }

    private static Field findField(Class<?> cls, String name) {
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }
}
