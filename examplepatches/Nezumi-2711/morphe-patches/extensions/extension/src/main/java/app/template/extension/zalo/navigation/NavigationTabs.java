package app.template.extension.zalo.navigation;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Hides and reorders the tabs of Zalo's main navigation bar.
 *
 * <p>Zalo builds the tab list once (y5f.p on 26.11.01) and derives the tab count, every tab's index
 * and the per-position icon and preload arrays from it. {@link #applyTabConfig} runs right after the
 * list is filled and before any of that is read, so everything Zalo derives follows the new order.
 * It only removes tabs, never adds one, so a tab Zalo's server turned off stays off. Tabs are
 * compared by their enum constant name ({@code MESSAGE, PHONEBOOK, GROUP, DISCOVERY, TIMELINE, ME,
 * MORE}), which survives obfuscation.
 */
public final class NavigationTabs {
    private NavigationTabs() { }

    private static final String TAG = "NavigationTabs";

    public static final String MESSAGE = "MESSAGE";
    public static final String PHONEBOOK = "PHONEBOOK";
    public static final String DISCOVERY = "DISCOVERY";
    public static final String TIMELINE = "TIMELINE";
    public static final String ME = "ME";

    /** The tabs shown in Settings, in Zalo's own order. Server-only tabs (GROUP, MORE) go after them. */
    public static final List<String> DEFAULT_ORDER =
        Collections.unmodifiableList(Arrays.asList(MESSAGE, PHONEBOOK, DISCOVERY, TIMELINE, ME));

    /** False once the last built tab list starts with another tab than Messages. */
    private static volatile boolean firstTabIsMessage = true;

    /** MainTabView instances whose header state was synced with the first tab. */
    private static final Set<Object> SYNCED = Collections.synchronizedSet(
        Collections.newSetFromMap(new WeakHashMap<>()));

    // ==================== configuration ====================

    /** Whether the tab can be hidden in Settings. Messages and Me are always shown. */
    public static boolean isHideable(String tab) {
        return hidePrefKey(tab) != null;
    }

    private static String hidePrefKey(String tab) {
        if (PHONEBOOK.equals(tab)) return NezumiPrefs.HIDE_CONTACTS;
        if (DISCOVERY.equals(tab)) return NezumiPrefs.HIDE_DISCOVERY;
        if (TIMELINE.equals(tab)) return NezumiPrefs.HIDE_TIMELINE;
        return null;
    }

    /** Discovery is hidden by default (as with the former Hide Discovery tab patch); the others are shown. */
    private static boolean hiddenByDefault(String tab) {
        return DISCOVERY.equals(tab);
    }

    /** Whether the user hid {@code tab}; without a context the defaults apply. */
    public static boolean isHidden(Context context, String tab) {
        String key = hidePrefKey(tab);
        if (key == null) return false;
        if (context == null) return hiddenByDefault(tab);
        return NezumiPrefs.of(context).getBoolean(key, hiddenByDefault(tab));
    }

    public static void setHidden(Context context, String tab, boolean hidden) {
        String key = hidePrefKey(tab);
        if (key == null || context == null) return;
        NezumiPrefs.of(context).edit().putBoolean(key, hidden).apply();
    }

    /**
     * The configured order of {@link #DEFAULT_ORDER}'s tabs: the stored names in their order,
     * unknown and duplicate names dropped, missing tabs appended in Zalo's order.
     */
    public static List<String> order(Context context) {
        String stored = context == null ? null : NezumiPrefs.of(context).getString(NezumiPrefs.NAV_TAB_ORDER, null);
        return parseOrder(stored);
    }

    static List<String> parseOrder(String stored) {
        List<String> order = new ArrayList<>(DEFAULT_ORDER.size());
        if (stored != null) {
            for (String part : stored.split(",")) {
                String name = part.trim();
                if (DEFAULT_ORDER.contains(name) && !order.contains(name)) order.add(name);
            }
        }
        for (String tab : DEFAULT_ORDER) {
            if (!order.contains(tab)) order.add(tab);
        }
        return order;
    }

    public static void setOrder(Context context, List<String> order) {
        if (context == null) return;
        NezumiPrefs.of(context).edit().putString(NezumiPrefs.NAV_TAB_ORDER, join(parseOrder(join(order)))).apply();
    }

    /** Back to Zalo's order with only Discovery hidden. */
    public static void reset(Context context) {
        if (context == null) return;
        NezumiPrefs.of(context).edit()
            .remove(NezumiPrefs.NAV_TAB_ORDER)
            .remove(NezumiPrefs.HIDE_CONTACTS)
            .remove(NezumiPrefs.HIDE_DISCOVERY)
            .remove(NezumiPrefs.HIDE_TIMELINE)
            .apply();
    }

    /** The whole configuration as one string, to tell whether a settings visit changed it. */
    public static String snapshot(Context context) {
        StringBuilder value = new StringBuilder(join(order(context)));
        for (String tab : DEFAULT_ORDER) {
            if (isHideable(tab)) value.append(';').append(tab).append('=').append(isHidden(context, tab));
        }
        return value.toString();
    }

    private static String join(List<String> order) {
        StringBuilder value = new StringBuilder();
        for (String tab : order) {
            if (value.length() > 0) value.append(',');
            value.append(tab);
        }
        return value.toString();
    }

    // ==================== hooks ====================

    /**
     * Hook in Zalo's tab list builder, called with the freshly built list before its size and tab
     * indexes are read. Removes hidden tabs and sorts the rest by the configured order (stable; tabs
     * outside it go last). Never throws: on any failure the list is left as Zalo built it.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void applyTabConfig(List tabs) {
        try {
            if (tabs == null || tabs.isEmpty()) return;
            Context context = ZaloEnv.appContext(Patch.CUSTOMIZE_NAVIGATION_TABS);
            List<String> order = order(context);
            List<Object> result = new ArrayList<>(tabs.size());
            for (Object tab : tabs) {
                String name = nameOf(tab);
                if (name != null && isHidden(context, name)) continue;
                result.add(tab);
            }
            // Collections.sort is a stable merge sort: equal ranks (the tabs outside the order) keep
            // Zalo's relative order.
            Collections.sort(result, (left, right) -> Integer.compare(rank(order, left), rank(order, right)));
            firstTabIsMessage = result.isEmpty() || MESSAGE.equals(nameOf(result.get(0)));
            if (result.equals(tabs)) return;
            tabs.clear();
            tabs.addAll(result);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOMIZE_NAVIGATION_TABS, TAG, "tab configuration not applied", failure);
        }
    }

    private static int rank(List<String> order, Object tab) {
        int index = order.indexOf(nameOf(tab));
        return index < 0 ? order.size() : index;
    }

    private static String nameOf(Object tab) {
        return tab instanceof Enum ? ((Enum<?>) tab).name() : null;
    }

    /**
     * Hook at the start of MainTabView's resume. Zalo only applies a tab's header and visibility
     * state when a page is selected, and the pager's first layout does not select one, so a first
     * tab other than Messages would keep the Messages header until the first tab switch. Once per
     * MainTabView, post one onPageSelected for the current page.
     */
    public static void onMainTabResumed(Object mainTabView) {
        try {
            if (mainTabView == null || firstTabIsMessage) return;
            if (!SYNCED.add(mainTabView)) return;
            new Handler(Looper.getMainLooper()).post(() -> syncSelectedTab(mainTabView));
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOMIZE_NAVIGATION_TABS, TAG, "first tab sync not scheduled", failure);
        }
    }

    private static void syncSelectedTab(Object mainTabView) {
        try {
            Object pager = pagerOf(mainTabView);
            if (pager == null) {
                // No pager yet: try again on the next resume.
                SYNCED.remove(mainTabView);
                return;
            }
            Object current = pager.getClass().getMethod("getCurrentItem").invoke(pager);
            mainTabView.getClass().getMethod("onPageSelected", int.class).invoke(mainTabView, current);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOMIZE_NAVIGATION_TABS, TAG, "first tab sync failed (onPageSelected)", failure);
        }
    }

    /** MainTabView's main pager: its field typed as (a subclass of) com.zing.v4.view.ViewPager. */
    private static Object pagerOf(Object mainTabView) throws ReflectiveOperationException {
        Class<?> pagerClass = Class.forName("com.zing.v4.view.ViewPager", false,
            mainTabView.getClass().getClassLoader());
        for (Class<?> type = mainTabView.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                if (!pagerClass.isAssignableFrom(field.getType())) continue;
                field.setAccessible(true);
                Object pager = field.get(mainTabView);
                if (pager != null) return pager;
            }
        }
        return null;
    }

    // ==================== applying a change ====================

    /**
     * Applies a changed configuration: rebuilds Zalo's tab list, then restarts the main screen in a
     * fresh task. A plain Activity.recreate() would restore the pager's pages by their old positions.
     */
    public static void applyAfterChange(Context context) {
        refreshTabConfiguration();
        Activity activity = ZaloEnv.activityOf(context);
        if (activity == null || activity.isFinishing() || activity.isChangingConfigurations()) return;
        try {
            Intent launch = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
            if (launch == null) {
                NezumiLog.w(Patch.CUSTOMIZE_NAVIGATION_TABS, TAG, "no launch intent, recreating instead");
                activity.recreate();
                return;
            }
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            activity.startActivity(launch);
            activity.finish();
            activity.overridePendingTransition(0, 0);
        } catch (RuntimeException failure) {
            NezumiLog.e(Patch.CUSTOMIZE_NAVIGATION_TABS, TAG, "relaunch after tab change failed", failure);
        }
    }

    /** y5f.h().o() marks the tab configuration stale, q() rebuilds it (y5f.p, which calls applyTabConfig). */
    private static void refreshTabConfiguration() {
        try {
            Object configuration = Class.forName("y5f").getMethod("h").invoke(null);
            configuration.getClass().getMethod("o").invoke(configuration);
            configuration.getClass().getMethod("q").invoke(configuration);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.CUSTOMIZE_NAVIGATION_TABS, TAG, "tab configuration refresh unavailable (y5f)", failure);
        }
    }
}
