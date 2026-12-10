package app.bin0culars.extension.reddit;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import kotlin.jvm.functions.Function1;

public final class GlassNavPatch {

    // Reddit's button row height.
    public static final float BAR_ROW_HEIGHT_DP = 50f;

    private static final float RAIL_THRESHOLD_HEIGHT_DP = 500f;
    private static final float RAIL_HEADER_HEIGHT_DP = 60f;
    private static final float RAIL_TAB_HEIGHT_DP = 64f;
    private static final float RAIL_GAP_DP = 12f;
    private static final String LABEL_MODE_BESIDE = "selected_inline";
    private static final float LABEL_GAP_DP = 6f;

    private static volatile Context appContext;
    private static volatile float cachedDensity = -1f;
    private static volatile Boolean cachedIsDark;
    private static volatile int railTabCount;
    static volatile boolean railInUse;
    static volatile float railWidthPx;
    static volatile float railCapsuleWidthPx;
    static volatile long lastPageColor;
    private static volatile Object navState;
    static volatile Method navStateGetValue;
    static volatile Method navStateSetValue;
    private static volatile boolean navStateInitialized;
    private static volatile Object cachedRowPolicy;
    private static volatile int[] itemWidths;
    // Track selection per bar instance so multiple active activities do not overwrite each other.
    private static final List<BarSelection> barSelections = new ArrayList<>();
    private static volatile Object measuringBar;
    private static volatile boolean measureSawSelected;

    private static final class BarSelection {
        final WeakReference<Object> bar;
        String label;

        BarSelection(Object bar, String label) {
            this.bar = new WeakReference<>(bar);
            this.label = label;
        }
    }

    private static final Function1<Object, Object> BAR_DRAW =
            new Function1<Object, Object>() {
                @Override
                public Object invoke(Object scope) {
                    try {
                        if (BinocularsMods.isEnabled("glass_navigation")) {
                            drawBarCapsule(scope);
                        }
                    } catch (Throwable ignored) {
                    } finally {
                        try {
                            drawContent(scope);
                        } catch (Throwable ignored) {
                        }
                    }
                    return null;
                }
            };

    private static final Function1<Object, Object> RAIL_DRAW =
            new Function1<Object, Object>() {
                @Override
                public Object invoke(Object scope) {
                    try {
                        if (BinocularsMods.isEnabled("glass_navigation")) {
                            drawRailCapsule(scope);
                        }
                    } catch (Throwable ignored) {
                    } finally {
                        try {
                            drawContent(scope);
                        } catch (Throwable ignored) {
                        }
                    }
                    return null;
                }
            };

    private GlassNavPatch() {}

    private static void updateDarkTheme(long color) {
        try {
            int argb = (int) (color >>> 32);
            int r = (argb >> 16) & 0xFF;
            int g = (argb >> 8) & 0xFF;
            int b = argb & 0xFF;
            double luminance = (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255.0;
            cachedIsDark = luminance < 0.5;
        } catch (Throwable ignored) {
        }
    }

    public static long barColor(long original) {
        try {
            updateDarkTheme(original);

            if (!BinocularsMods.isEnabled("glass_navigation")) {
                int s = DynamicColorsPatch.surfaceArgb(isDarkTheme());
                return s != 0 ? ((long) s & 0xFFFFFFFFL) << 32 : original;
            }
            return original & 0x00FFFFFFFFFFFFFFL;
        } catch (Throwable ignored) {
            return original;
        }
    }

    public static long barBackdrop(long color) {
        try {
            if (BinocularsMods.isEnabled("glass_navigation")) {
                return color & 0x00FFFFFFFFFFFFFFL;
            }
            return color;
        } catch (Throwable ignored) {
            return color;
        }
    }

    public static long pageColor(Object colors) {
        try {
            if (BinocularsMods.isEnabled("glass_navigation")) {
                long c = feedColor(colors);
                lastPageColor = c;
                return c;
            }
            return stripColor(colors);
        } catch (Throwable ignored) {
            return stripColor(colors);
        }
    }

    public static void railThemeColor(long color) {
        try {
            updateDarkTheme(color);
        } catch (Throwable ignored) {
        }
    }

    public static void railTabs(Object tabs) {
        try {
            railInUse = true;
            GlassSearch.setHooksApplied();
            if (tabs instanceof List) {
                railTabCount = ((List<?>) tabs).size();
            } else {
                railTabCount = 0;
            }
        } catch (Throwable ignored) {
            railTabCount = 0;
        }
    }

    public static float barElevation(float original) {
        try {
            if (BinocularsMods.isEnabled("glass_navigation")) {
                return 0f;
            }
            return original;
        } catch (Throwable ignored) {
            return original;
        }
    }

    @SuppressWarnings("rawtypes")
    public static Function1 barDraw(Function1 original) {
        try {
            if (BinocularsMods.isEnabled("glass_navigation")) {
                return BAR_DRAW;
            }
            return original;
        } catch (Throwable ignored) {
            return original;
        }
    }

    @SuppressWarnings("rawtypes")
    public static Function1 railDraw() {
        try {
            return RAIL_DRAW;
        } catch (Throwable ignored) {
            return RAIL_DRAW;
        }
    }

    public static boolean padContentForBottomNav(boolean original) {
        try {
            if (BinocularsMods.isEnabled("glass_navigation")) {
                return false;
            }
            return original;
        } catch (Throwable ignored) {
            return original;
        }
    }

    public static boolean showLabel(boolean selected) {
        try {
            if (!BinocularsMods.isEnabled("glass_navigation")) {
                return true;
            }
            String mode = BinocularsMods.getChoice("glass_navigation_label_mode");
            if ("selected".equals(mode) || LABEL_MODE_BESIDE.equals(mode)) {
                return selected;
            }
            return !"never".equals(mode);
        } catch (Throwable ignored) {
            return true;
        }
    }

    static boolean labelBesideIcon() {
        try {
            return GlassPill.isActive()
                    && LABEL_MODE_BESIDE.equals(BinocularsMods.getChoice("glass_navigation_label_mode"));
        } catch (Throwable ignored) {
            return false;
        }
    }

    static void cacheNavStateMethods(Object state) throws NoSuchMethodException {
        if (state == null || (navStateGetValue != null && navStateSetValue != null)) {
            return;
        }
        Class<?> cls = state.getClass();
        Method getter = cls.getMethod("getValue");
        Method setter = cls.getMethod("setValue", Object.class);
        getter.setAccessible(true);
        setter.setAccessible(true);
        navStateGetValue = getter;
        navStateSetValue = setter;
    }

    private static Object ensureNavState() {
        if (navStateInitialized) {
            return navState;
        }
        synchronized (GlassNavPatch.class) {
            if (!navStateInitialized) {
                try {
                    Object state = createNavState(null);
                    if (state != null) {
                        cacheNavStateMethods(state);
                        navState = state;
                    }
                } catch (Throwable ignored) {
                    navState = null;
                    navStateGetValue = null;
                    navStateSetValue = null;
                } finally {
                    navStateInitialized = true;
                }
            }
            return navState;
        }
    }

    private static String getBarLabel(Object bar) {
        if (bar == null) {
            return null;
        }
        synchronized (barSelections) {
            for (int i = barSelections.size() - 1; i >= 0; i--) {
                BarSelection entry = barSelections.get(i);
                Object ref = entry.bar.get();
                if (ref == null) {
                    barSelections.remove(i);
                } else if (ref == bar) {
                    return entry.label;
                }
            }
        }
        return null;
    }

    private static void setBarLabel(Object bar, String label) {
        if (bar == null) {
            return;
        }
        synchronized (barSelections) {
            boolean updated = false;
            for (int i = barSelections.size() - 1; i >= 0; i--) {
                BarSelection entry = barSelections.get(i);
                Object ref = entry.bar.get();
                if (ref == null) {
                    barSelections.remove(i);
                } else if (ref == bar) {
                    entry.label = label;
                    updated = true;
                }
            }
            if (!updated) {
                barSelections.add(new BarSelection(bar, label));
            }
        }
    }

    private static void invalidateBars() {
        try {
            Object state = ensureNavState();
            Method getter = navStateGetValue;
            Method setter = navStateSetValue;
            if (state == null || setter == null) {
                return;
            }
            Object v = getter != null ? getter.invoke(state) : null;
            if (v instanceof String) {
                setter.invoke(state, (Object) null);
                setter.invoke(state, v);
            } else {
                setter.invoke(state, new Object());
            }
        } catch (Throwable ignored) {
        }
    }

    private static void writeNavState(String label) {
        try {
            Object state = ensureNavState();
            Method getter = navStateGetValue;
            Method setter = navStateSetValue;
            if (state == null || setter == null) {
                return;
            }
            // Reset first when unchanged because mutableStateOf uses structural equality.
            if (getter != null && label.equals(getter.invoke(state))) {
                setter.invoke(state, (Object) null);
            }
            setter.invoke(state, label);
        } catch (Throwable ignored) {
        }
    }

    public static void onNavButton(Object item, boolean selected) {
        try {
            if (selected && item != null) {
                GlassSlidingPill.onSelected(navItemLabel(item));
            }
            if (!labelBesideIcon() || item == null) {
                return;
            }
            Object bar = measuringBar;
            if (!selected) {
                if (bar == null) {
                    invalidateBars();
                }
                return;
            }
            if (bar != null) {
                measureSawSelected = true;
            }
            String label = navItemLabel(item);
            if (label == null) {
                return;
            }
            if (bar != null) {
                if (!label.equals(getBarLabel(bar))) {
                    setBarLabel(bar, label);
                    writeNavState(label);
                }
            } else {
                writeNavState(label);
            }
        } catch (Throwable ignored) {
        }
    }

    public static Object navButtonPolicy(Object columnPolicy, boolean selected) {
        try {
            if (!selected || !labelBesideIcon()) {
                return columnPolicy;
            }
            Object policy = cachedRowPolicy;
            if (policy == null) {
                policy = newRowPolicy(null, null, null);
                if (policy != null) {
                    cachedRowPolicy = policy;
                }
            }
            return policy != null ? policy : columnPolicy;
        } catch (Throwable ignored) {
            return columnPolicy;
        }
    }

    public static Object labelGap(Object spacerModifier) {
        try {
            if (spacerModifier != null && labelBesideIcon()) {
                return padding(spacerModifier, LABEL_GAP_DP, 0f, 0f, 0f, 0);
            }
            return spacerModifier;
        } catch (Throwable ignored) {
            return spacerModifier;
        }
    }

    public static void navItemWidths(int[] widths, int total, List<?> items) {
        itemWidths = null;
        measuringBar = null;
        try {
            if (!labelBesideIcon() || widths == null || items == null) {
                return;
            }
            int n = widths.length;
            if (n < 2 || n != items.size()) {
                return;
            }
            measuringBar = items;
            measureSawSelected = false;
            Object state = ensureNavState();
            Method getter = navStateGetValue;
            // Always read snapshot state while active so Compose re-measures when selection moves.
            Object stateValue = (state != null && getter != null) ? getter.invoke(state) : null;
            String selectedLabel = getBarLabel(items);
            if (selectedLabel == null && stateValue instanceof String) {
                selectedLabel = (String) stateValue;
            }
            if (selectedLabel == null) {
                return;
            }
            int selectedIndex = -1;
            for (int i = 0; i < n; i++) {
                Object item = items.get(i);
                if (item != null && selectedLabel.equals(tabLabel(item))) {
                    selectedIndex = i;
                    break;
                }
            }
            if (selectedIndex < 0) {
                return;
            }
            int unit = total / (n + 1);
            for (int i = 0; i < n; i++) {
                widths[i] = unit;
            }
            widths[selectedIndex] = total - unit * (n - 1);
            itemWidths = widths;
        } catch (Throwable ignored) {
        }
    }

    public static void navRowLayout(int[] widths, int[] positions, List<?> items) {
        try {
            GlassSlidingPill.onRowLayout(widths, positions, items);
        } catch (Throwable ignored) {
        }
    }

    public static Object navRowModifier(Object modifier) {
        try {
            return GlassSlidingPill.rowModifier(modifier);
        } catch (Throwable ignored) {
            return modifier;
        }
    }

    public static int navItemWidth(int original, List<?> measured) {
        try {
            if (measured != null && measured.size() == 0) {
                Object bar = measuringBar;
                if (bar != null && !measureSawSelected) {
                    String prev = getBarLabel(bar);
                    if (prev != null && !prev.isEmpty()) {
                        setBarLabel(bar, "");
                        invalidateBars();
                    }
                }
                measuringBar = null;
            }
            int[] w = itemWidths;
            if (w == null || measured == null) {
                return original;
            }
            int i = measured.size();
            return i < w.length ? w[i] : original;
        } catch (Throwable ignored) {
            return original;
        }
    }

    public static Object navItemModifier(boolean selected, Object modifier) {
        try {
            return GlassPill.navItemModifier(selected, modifier);
        } catch (Throwable ignored) {
            return modifier;
        }
    }

    public static float buttonTopSpace(float original) {
        try {
            return GlassPill.isActive() ? 0f : original;
        } catch (Throwable ignored) {
            return original;
        }
    }

    public static float barRowHeight(float original) {
        try {
            if (!BinocularsMods.isEnabled("glass_navigation")) {
                return original;
            }
            float baseCapsuleDp = BAR_ROW_HEIGHT_DP + 10f;
            float capsuleDp = baseCapsuleDp * BinocularsMods.getInt("glass_navigation_height") / 100f;
            return original + Math.max(0f, capsuleDp - baseCapsuleDp);
        } catch (Throwable ignored) {
            return original;
        }
    }

    public static Object barModifier(Object modifier) {
        try {
            if (!BinocularsMods.isEnabled("glass_navigation")) {
                return modifier;
            }
            boolean wasRail = railInUse;
            railInUse = false;
            if (wasRail) {
                GlassSearch.onConfigurationChanged();
            }
            int width = BinocularsMods.getInt("glass_navigation_width");
            float density = getDensity();
            float screenWidthDp = Resources.getSystem().getDisplayMetrics().widthPixels / density;
            float pad = (width == 100 ? 0f : screenWidthDp * (100 - width) / 200f)
                    + capsuleInsetDp(width);
            float startPad = pad;
            float endPad = pad;
            if (GlassSearch.isSearchButtonActive() && !GlassSearch.isSearchInBar()) {
                float reserve = GlassSearch.buttonDiameterDp() + GlassSearch.BUTTON_GAP_DP;
                if (GlassSearch.isButtonOnLeft()) {
                    startPad += reserve;
                } else {
                    endPad += reserve;
                }
            }
            if (startPad <= 0f && endPad <= 0f) {
                return modifier;
            }
            return padding(modifier, startPad, 0f, endPad, 0f, 0);
        } catch (Throwable ignored) {
            return modifier;
        }
    }

    static Context getApplicationContext() {
        if (appContext != null) {
            return appContext;
        }
        try {
            appContext = (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null);
        } catch (Throwable ignored) {
        }
        return appContext;
    }

    private static boolean isAppNightMode() {
        try {
            Context context = getApplicationContext();
            Resources res = context != null ? context.getResources() : Resources.getSystem();
            int uiMode = res.getConfiguration().uiMode;
            return (uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean isDarkTheme() {
        Boolean dark = cachedIsDark;
        if (dark != null) {
            return dark;
        }
        return isAppNightMode();
    }

    static boolean glassIsDark() {
        try {
            String tint = BinocularsMods.getChoice("glass_navigation_tint");
            if ("light".equals(tint)) {
                return false;
            } else if ("dark".equals(tint)) {
                return true;
            }
            return isDarkTheme();
        } catch (Throwable ignored) {
            return isDarkTheme();
        }
    }

    static long getCapsuleColor() {
        try {
            boolean effectiveDark = glassIsDark();
            int s = DynamicColorsPatch.surfaceArgb(effectiveDark);
            int rgb = s != 0 ? (s & 0xFFFFFF) : (effectiveDark ? 0x1C1C1E : 0xF2F2F7);
            int opacity = BinocularsMods.getInt("glass_navigation_opacity_percent");
            if (GlassStyle.isSolid()) {
                opacity = Math.max(opacity, 85);
            }
            float factor = GlassBlur.blurActive() ? 0.6f : 1.0f;
            int alpha = Math.round(255f * opacity / 100f * factor);
            int argb = (alpha << 24) | rgb;
            return ((long) argb & 0xFFFFFFFFL) << 32;
        } catch (Throwable ignored) {
            int alpha = Math.round(255f * 70f / 100f);
            int argb = (alpha << 24) | 0x1C1C1E;
            return ((long) argb & 0xFFFFFFFFL) << 32;
        }
    }

    static float getDensity() {
        if (cachedDensity <= 0f) {
            try {
                Context context = getApplicationContext();
                Resources res = context != null ? context.getResources() : Resources.getSystem();
                cachedDensity = res.getDisplayMetrics().density;
            } catch (Throwable ignored) {
                return 1.0f;
            }
        }
        return cachedDensity;
    }

    static long packFloats(float x, float y) {
        return ((long) Float.floatToRawIntBits(x) << 32) | (Float.floatToRawIntBits(y) & 0xFFFFFFFFL);
    }

    private static float capsuleInsetDp(int widthPercent) {
        return 20f * widthPercent / 100f;
    }

    static float capsuleSideGapPx(float totalWidthPx) {
        float density = getDensity();
        int widthPercent = BinocularsMods.getInt("glass_navigation_width");
        float pad = totalWidthPx * (100 - widthPercent) / 200f;
        float inset = capsuleInsetDp(widthPercent) * density;
        return pad + inset;
    }

    static float barRowHeightPx() {
        return barRowHeight(BAR_ROW_HEIGHT_DP) * getDensity();
    }

    static float capsuleHeightPx() {
        float density = getDensity();
        int heightPercent = BinocularsMods.getInt("glass_navigation_height");
        return (BAR_ROW_HEIGHT_DP + 10f) * density * heightPercent / 100f;
    }

    private static void drawBarCapsule(Object scope) {
        railInUse = false;
        long size = drawScopeSize(scope);
        float width = Float.intBitsToFloat((int) (size >>> 32));

        float density = getDensity();
        float left = capsuleSideGapPx(width);
        float capsuleWidth = width - (2f * left);
        if (GlassSearch.isSearchButtonActive() && !GlassSearch.isSearchInBar()) {
            float reserve = (GlassSearch.buttonDiameterDp() + GlassSearch.BUTTON_GAP_DP) * density;
            capsuleWidth -= reserve;
            if (GlassSearch.isButtonOnLeft()) {
                left += reserve;
            }
        }

        float capsuleHeight = capsuleHeightPx();
        float top = (barRowHeightPx() - capsuleHeight) / 2f;

        if (capsuleWidth <= 0f || capsuleHeight <= 0f) {
            return;
        }

        float radius = BinocularsMods.isEnabled("glass_navigation_round")
                ? capsuleHeight / 2f
                : 18f * density;
        long topLeft = packFloats(left, top);
        long capsuleSize = packFloats(capsuleWidth, capsuleHeight);
        long cornerRadius = packFloats(radius, radius);
        long color = getCapsuleColor();

        GlassStyle.drawShadow(scope, left, top, capsuleWidth, capsuleHeight, radius);
        GlassBlur.drawBar(scope, left, top, capsuleWidth, capsuleHeight, radius);
        drawRoundRect(scope, color, topLeft, capsuleSize, cornerRadius, null, 1.0f, 0xF0);
        GlassShine.drawFinish(scope, left, top, capsuleWidth, capsuleHeight, radius);
    }

    private static void drawRailCapsule(Object scope) {
        railInUse = true;
        long size = drawScopeSize(scope);
        float width = Float.intBitsToFloat((int) (size >>> 32));
        float height = Float.intBitsToFloat((int) size);

        float density = getDensity();
        float heightDp = height / density;

        float left = RAIL_GAP_DP * density;
        float capsuleWidth = width - (2f * RAIL_GAP_DP * density);
        float prevRailWidth = railWidthPx;
        railWidthPx = width;
        railCapsuleWidthPx = capsuleWidth;
        if (width != prevRailWidth) {
            new Handler(Looper.getMainLooper()).post(GlassSearch::onConfigurationChanged);
        }
        float top;
        float capsuleHeight;

        int n = railTabCount;
        if (heightDp > RAIL_THRESHOLD_HEIGHT_DP && n > 0) {
            float tabsHeight = (n * RAIL_TAB_HEIGHT_DP) + ((n - 1) * RAIL_GAP_DP);
            float tabsTop = RAIL_HEADER_HEIGHT_DP + (heightDp - RAIL_HEADER_HEIGHT_DP - tabsHeight) / 2f;
            top = (tabsTop - RAIL_GAP_DP) * density;
            capsuleHeight = (tabsHeight + (2f * RAIL_GAP_DP)) * density;
        } else {
            top = 16f * density;
            capsuleHeight = height - 32f * density;
        }

        if (capsuleWidth <= 0f || capsuleHeight <= 0f) {
            return;
        }

        float radius = BinocularsMods.isEnabled("glass_navigation_round")
                ? capsuleWidth / 2f
                : 18f * density;
        long topLeft = packFloats(left, top);
        long capsuleSize = packFloats(capsuleWidth, capsuleHeight);
        long cornerRadius = packFloats(radius, radius);
        long color = getCapsuleColor();

        GlassStyle.drawShadow(scope, left, top, capsuleWidth, capsuleHeight, radius);
        drawRoundRect(scope, color, topLeft, capsuleSize, cornerRadius, null, 1.0f, 0xF0);
        GlassShine.drawFinish(scope, left, top, capsuleWidth, capsuleHeight, radius);
    }

    static Object padding(
            Object modifier, float start, float top, float end, float bottom, int mask) {
        return modifier;
    }

    static void drawRoundRect(
            Object scope,
            long color,
            long topLeft,
            long size,
            long radius,
            Object style,
            float alpha,
            int mask) {}

    static long drawScopeSize(Object scope) {
        return 0L;
    }

    static void drawContent(Object scope) {}

    private static long feedColor(Object colors) {
        return 0L;
    }

    private static long stripColor(Object colors) {
        return 0L;
    }

    static Object createNavState(Object initial) {
        return null;
    }

    static String navItemLabel(Object item) {
        return null;
    }

    static String tabLabel(Object item) {
        return null;
    }

    // Parameters are scratch registers for the bridge.
    static Object newRowPolicy(Object scratch0, Object scratch1, Object scratch2) {
        return null;
    }
}
