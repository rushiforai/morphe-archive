package app.glassworks.extension.tidal.pill;

import android.util.Log;

import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.AlphaKt;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.ArrayList;
import java.util.List;

import app.glassworks.extension.tidal.settings.GlassworksSettings;

/**
 * Hides and reorders tabs, and moves one tab into its own round pill at the right of the tab bar.
 * <p>
 * Called from bytecode injected into TIDAL's TabBar composables: {@link #tabs} filters the list of
 * {@code TabBarContract$TabType} values before TIDAL builds the tab items, and
 * {@link #setCurrentItem} plus {@link #itemModifier} replace the layout modifier of the separate
 * tab, which is always last.
 * <p>
 * Layout of a split tab bar (row padding and item spacing are TIDAL's 4dp):
 * <pre>
 * | 4 | tab | 4 | tab | 4 |  gap  | 4 | separate tab (48) | 4 |
 * |<------ left pill ------>|       |<------- round pill ------>|
 * </pre>
 * The separate tab is {@code gap + 4 + 48} wide with {@code gap + 4} padding at its start, so its
 * 48dp square is centered in the round pill and the tab before it keeps 4dp to the pill edge.
 */
@SuppressWarnings({"unused", "rawtypes", "unchecked"})
public final class TabBarHook {

    private static final String TAG = "Glassworks";
    private static final String TAB_TYPE_CLASS = "com.tidal.android.feature.appscaffold.ui.TabBarContract$TabType";

    /** Height of a tab item: a 24dp icon with 12dp padding (TabBar.kt). */
    private static final float ITEM_SIZE_DP = 48f;
    /** TIDAL's spacing between tab items, and the tab bar row padding. */
    private static final float ITEM_SPACING_DP = 4f;

    /** Whether the current tab list ends with the separate tab, drawn in its own pill. */
    private static volatile boolean splitActive;
    private static volatile String splitTab = "";

    /** Size of a tab item's selection circle when the bar is collapsed, in dp. */
    private static final float COLLAPSED_ITEM_DP = 48f;
    /** Progress by which the hidden tabs have faded out. */
    private static final float FADE_END = 0.45f;

    /** The TabBar row being composed: its selected index, item count, and the next item's index. */
    private static int rowSelected = -1;
    private static int rowCount;
    private static int itemIndex;
    /** The last selected tab that is not the separate tab, shown while the separate tab is selected. */
    private static int lastRegularSelected;
    /** The tab shown in the circle at the start while the bar is collapsed. */
    private static volatile int anchorIndex = -1;

    /** Click wrappers by TIDAL's click lambda, so the same wrapper is reused on recomposition. */
    private static final Map<Object, Object> CLICKS = Collections.synchronizedMap(new WeakHashMap<>());

    private static Object currentItem;
    private static Class<?> itemClass;
    private static Field itemTabField;

    private TabBarHook() {
    }

    /**
     * Injected after TIDAL builds the ordered list of tab types, before it removes the
     * Upload tab for users without it.
     */
    public static List tabs(List types) {
        if (types == null) {
            return null;
        }
        try {
            List result = new ArrayList();
            for (Object type : types) {
                if (!GlassworksSettings.isTabHidden(name(type))) {
                    result.add(type);
                }
            }
            if (result.isEmpty()) {
                // Never hide every tab.
                result = new ArrayList(types);
            }
            applyOrder(result);

            String separate = GlassworksSettings.isTwoPills() ? GlassworksSettings.getSeparateTab() : "";
            Object separateType = null;
            if (!separate.isEmpty() && result.size() > 1) {
                for (Object type : result) {
                    if (separate.equals(name(type))) {
                        separateType = type;
                        break;
                    }
                }
            }
            if (separateType != null) {
                result.remove(separateType);
                result.add(separateType);
            }
            splitTab = separateType != null ? separate : "";
            splitActive = separateType != null;
            return result;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to change the tabs", t);
            splitActive = false;
            return types;
        }
    }

    /**
     * Sorts the tabs into the order chosen in settings. Tabs not in that order keep their
     * position relative to each other, after the ordered ones.
     */
    private static void applyOrder(List result) {
        String[] order = GlassworksSettings.getTabOrder();
        if (order.length == 0) {
            return;
        }
        List<String> orderList = java.util.Arrays.asList(order);
        List sorted = new ArrayList(result);
        java.util.Collections.sort(sorted, (a, b) -> {
            int ia = orderList.indexOf(name(a));
            int ib = orderList.indexOf(name(b));
            return Integer.compare(ia < 0 ? Integer.MAX_VALUE : ia, ib < 0 ? Integer.MAX_VALUE : ib);
        });
        result.clear();
        result.addAll(sorted);
    }

    /**
     * Injected at the start of the TabBar row composable, with the selected index and the tab items.
     * Switching tabs expands a collapsed bar.
     */
    public static void beginRow(int selected, List items) {
        int count = items != null ? items.size() : 0;
        if (rowSelected >= 0 && selected != rowSelected) {
            CollapseController.expandLater();
        }
        rowSelected = selected;
        rowCount = count;
        itemIndex = 0;
        int separateIndex = splitActive ? count - 1 : -1;
        if (selected >= 0 && selected < count && selected != separateIndex) {
            lastRegularSelected = selected;
        }
        int regular = separateIndex >= 0 ? count - 1 : count;
        anchorIndex = selected >= 0 && selected < count && selected != separateIndex
                ? selected
                : Math.min(lastRegularSelected, regular - 1);
    }

    /**
     * Injected before each tab item is composed, after {@link #itemModifier}, wrapping its click
     * lambda (TIDAL's renamed {@code Function0}). While the bar is collapsed, tapping the tab in
     * the circle at the start expands the bar instead of opening the tab, as in Apple Music.
     */
    public static Object itemClick(Object click) {
        if (click == null) {
            return null;
        }
        final int index = itemIndex - 1;
        try {
            Object cached = CLICKS.get(click);
            if (cached instanceof Proxy && Proxy.getInvocationHandler(cached) instanceof ClickHandler
                    && ((ClickHandler) Proxy.getInvocationHandler(cached)).index == index) {
                return cached;
            }
            Class<?>[] interfaces = click.getClass().getInterfaces();
            if (interfaces.length == 0) {
                return click;
            }
            Object wrapped = Proxy.newProxyInstance(click.getClass().getClassLoader(), interfaces,
                    new ClickHandler(click, index));
            CLICKS.put(click, wrapped);
            return wrapped;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to wrap the tab click", t);
            return click;
        }
    }

    /** Calls TIDAL's tab click, unless it should expand the collapsed bar instead. */
    private static final class ClickHandler implements InvocationHandler {
        final Object original;
        final int index;

        ClickHandler(Object original, int index) {
            this.original = original;
            this.index = index;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "equals":
                        return proxy == args[0];
                    case "hashCode":
                        return System.identityHashCode(proxy);
                    default:
                        return "Glassworks(" + original + ")";
                }
            }
            if ((args == null || args.length == 0) && index == anchorIndex
                    && CollapseController.isCollapsed()) {
                CollapseController.expand();
                return null;
            }
            try {
                return method.invoke(original, args);
            } catch (InvocationTargetException e) {
                throw e.getCause() != null ? e.getCause() : e;
            }
        }
    }

    /** Injected before each tab item is composed, with TIDAL's tab item object. */
    public static void setCurrentItem(Object item) {
        currentItem = item;
    }

    /** Injected before each tab item is composed, replacing its {@code Modifier.weight(1f)}. */
    public static Modifier itemModifier(Modifier modifier) {
        Object item = currentItem;
        currentItem = null;
        int index = itemIndex++;
        if (item == null || modifier == null) {
            return modifier;
        }
        try {
            boolean separate = splitActive && splitTab.equals(name(tabTypeOf(item)));
            // Reading the progress makes the row recompose on every frame of the animation.
            float progress = CollapseController.progress();
            if (progress > 0f && CollapseController.hasTabGeometry() && rowCount > 0) {
                return collapsingItem(index, separate, progress);
            }
            if (!separate) {
                return modifier;
            }
            float start = getSplitGapDp() + ITEM_SPACING_DP;
            Modifier sized = ComposeCompat.width(Modifier.Companion, start + ITEM_SIZE_DP);
            return ComposeCompat.padding(sized, start, 0f, 0f, 0f);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to lay out the tab", t);
            return modifier;
        }
    }

    /**
     * Layout of a tab while the bar collapses. The selected tab (the anchor) shrinks from its
     * share of the row to a 48dp circle and slides to the start, the other tabs shrink to nothing
     * and fade out, and the separate tab stays at the end. Widths replace TIDAL's
     * {@code weight(1f)}; offsets undo the shift that the shrinking tabs before an item cause.
     * <pre>
     * expanded:  | 4 | tab | 4 | tab | 4 | tab | 4 | separate | 4 |
     * collapsed: | 4 | anchor (48) | 4 |    (mini player)    | separate | 4 |
     * </pre>
     */
    private static Modifier collapsingItem(int index, boolean separate, float progress) {
        int count = rowCount;
        boolean split = splitActive && count > 1;
        int separateIndex = split ? count - 1 : -1;
        float rowWidth = CollapseController.tabWidthDp();
        float separateWidth = split ? getSplitGapDp() + ITEM_SPACING_DP + ITEM_SIZE_DP : 0f;
        int regular = split ? count - 1 : count;
        float share = (rowWidth - 2 * ITEM_SPACING_DP - ITEM_SPACING_DP * (count - 1) - separateWidth) / regular;
        if (share <= 0f) {
            return Modifier.Companion;
        }

        int anchor = anchorIndex >= 0 && anchorIndex < count ? anchorIndex : 0;

        float width = widthOf(index, anchor, separateIndex, share, separateWidth, progress);
        float x = startOf(index, anchor, separateIndex, share, separateWidth, progress);

        if (index == separateIndex || separate) {
            float target = rowWidth - ITEM_SPACING_DP - separateWidth;
            float start = getSplitGapDp() + ITEM_SPACING_DP;
            Modifier moved = ComposeCompat.offset(Modifier.Companion, target - x, 0f);
            return ComposeCompat.padding(ComposeCompat.width(moved, separateWidth), start, 0f, 0f, 0f);
        }
        if (index == anchor) {
            float restingX = startOf(index, anchor, separateIndex, share, separateWidth, 0f);
            float target = restingX + (ITEM_SPACING_DP - restingX) * progress;
            return ComposeCompat.width(ComposeCompat.offset(Modifier.Companion, target - x, 0f), width);
        }
        float alpha = Math.max(0f, 1f - progress / FADE_END);
        return ComposeCompat.width(AlphaKt.alpha(Modifier.Companion, alpha), width);
    }

    private static float widthOf(int index, int anchor, int separateIndex, float share, float separateWidth,
                                 float progress) {
        if (index == separateIndex) {
            return separateWidth;
        }
        float collapsed = index == anchor ? COLLAPSED_ITEM_DP : 0f;
        return share + (collapsed - share) * progress;
    }

    /** Start of the item in the row, in dp, as the row lays it out (before offsets). */
    private static float startOf(int index, int anchor, int separateIndex, float share, float separateWidth,
                                 float progress) {
        float x = ITEM_SPACING_DP;
        for (int i = 0; i < index; i++) {
            x += widthOf(i, anchor, separateIndex, share, separateWidth, progress) + ITEM_SPACING_DP;
        }
        return x;
    }

    /** Whether the tab bar pill is drawn split, with the separate tab in its own pill. */
    static boolean isSplitActive() {
        return splitActive && GlassworksSettings.isTwoPills();
    }

    static float getSplitGapDp() {
        return GlassworksSettings.getPillGapDp();
    }

    private static Object tabTypeOf(Object item) throws ReflectiveOperationException {
        Class<?> cls = item.getClass();
        if (cls != itemClass) {
            Class<?> tabType = Class.forName(TAB_TYPE_CLASS, false, cls.getClassLoader());
            Field found = null;
            for (Field field : cls.getDeclaredFields()) {
                if (field.getType() == tabType) {
                    field.setAccessible(true);
                    found = field;
                    break;
                }
            }
            if (found == null) {
                throw new NoSuchFieldException("No tab type field in " + cls.getName());
            }
            itemTabField = found;
            itemClass = cls;
        }
        return itemTabField.get(item);
    }

    private static String name(Object type) {
        return type instanceof Enum ? ((Enum) type).name() : String.valueOf(type);
    }
}
