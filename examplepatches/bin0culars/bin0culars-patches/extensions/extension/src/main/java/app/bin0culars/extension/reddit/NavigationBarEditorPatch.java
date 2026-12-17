package app.bin0culars.extension.reddit;

import android.content.Context;
import android.content.res.Resources;
import android.text.TextUtils;
import android.util.Log;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@SuppressWarnings("unused")
public final class NavigationBarEditorPatch {

    public interface NavigationTabInterface {
        Enum<?> bin0_getTab();

        int bin0_getLabelResId();

        Object bin0_getIcon();
    }

    public interface NavigationScreenInterface {
        void bin0_openTab(Object tabModel, Object params);

        boolean bin0_openProfileScreen(String destination);
    }

    public interface NavigationTabFactoryInterface {
        Object[] bin0_getTabModels();
    }

    public interface SearchTabFactoryInterface {
        Object bin0_newSearchTab(int labelResId, int clickResId);
    }

    public interface ShortcutTabFactoryInterface {
        Object bin0_newShortcutTab(int labelResId, int clickResId, Object icon);
    }

    private static final String TAG = "bin0culars";
    private static final String KEY_NAV_BAR_TABS = "nav_bar_tabs";
    private static final String KEY_NAV_PROFILE_TOP_BAR = "nav_profile_top_bar";

    private static final Map<String, Integer> offeredTabs = new LinkedHashMap<>();
    private static final Set<String> extraTabs = new HashSet<>();
    private static volatile boolean reorderSupported;
    private static volatile Object[] factoryTabModels;
    private static volatile WeakReference<Object> navigationScreenRef = new WeakReference<>(null);
    private static volatile Object navigationParams;
    private static volatile Object profileTabModel;
    private static volatile Object profileIcon;
    private static volatile Object searchTabModel;

    private NavigationBarEditorPatch() {}

    public static boolean isReorderSupported() {
        return reorderSupported;
    }

    public static boolean isSearchTabSupported() {
        return false; // Modified during patching.
    }

    public static boolean isSearchTabInBar() {
        try {
            if (!isSearchTabSupported()) {
                return false;
            }
            String raw = getRawTabSetting().trim();
            if (raw.isEmpty()) {
                return false;
            }
            for (String part : raw.split(",")) {
                if ("Search".equals(part.trim())) {
                    return true;
                }
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static int getMaxVisibleTabs(boolean searchInBar) {
        if (GlassSearch.isSettingEnabled() && !searchInBar) {
            return 5;
        }
        return 6;
    }

    public static boolean onTabClick(Object model) {
        try {
            if (NavigationShortcuts.onClick(model)) {
                return true;
            }
            if (model != null && !"Post".equals(getTabName(model))) {
                NavigationShortcuts.clearHighlight();
            }
            if (model != null && model == searchTabModel) {
                GlassSearch.invokeSearchAction();
                return true;
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isUnremovable(String name) {
        if ("Profile".equals(name)) {
            return !NavigationProfileButtonPatch.isPatchIncluded();
        }
        if (NavigationShortcuts.AUTO_SCROLL_ID.equals(name)) {
            return BinocularsMods.isEnabled("feed_auto_scroll");
        }
        return "Home".equals(name);
    }

    private static boolean isAutoScrollTabEnabled() {
        return FeedAutoScrollPatch.isPatchIncluded()
                && BinocularsMods.isEnabled("feed_auto_scroll")
                && !FeedAutoScrollPatch.isTablet();
    }

    public static Object getProfileIcon() {
        return profileIcon;
    }

    public static boolean canOpenProfileTab() {
        return navigationScreenRef.get() instanceof NavigationScreenInterface
                && profileTabModel != null
                && navigationParams != null;
    }

    public static void openProfileScreen() {
        openProfileScreen("POSTS");
    }

    public static boolean openSavedScreen() {
        return openProfileScreen("SAVED");
    }

    static boolean openProfileScreen(String destination) {
        try {
            Object screen = navigationScreenRef.get();
            if (screen instanceof NavigationScreenInterface
                    && ((NavigationScreenInterface) screen).bin0_openProfileScreen(destination)) {
                return true;
            }
        } catch (Exception ex) {
            Log.e(TAG, "openProfileScreen failure", ex);
        }
        openProfileTab();
        return false;
    }

    public static void openProfileTab() {
        try {
            Object screen = navigationScreenRef.get();
            Object model = profileTabModel;
            Object params = navigationParams;
            if (screen instanceof NavigationScreenInterface && model != null && params != null) {
                ((NavigationScreenInterface) screen).bin0_openTab(model, params);
            }
        } catch (Exception ex) {
            Log.e(TAG, "openProfileTab failure", ex);
        }
    }

    public static void saveTabLists(List<String> visible, List<String> removed) {
        List<String> tokens = new ArrayList<>(visible.size() + removed.size());
        tokens.addAll(visible);
        for (String name : removed) {
            // Profile removal is stored in the top-bar switch setting, never as -Profile.
            if (!"Profile".equals(name)) {
                tokens.add("-" + name);
            }
        }
        BinocularsMods.putStoredString(KEY_NAV_BAR_TABS, TextUtils.join(",", tokens));
        if (NavigationProfileButtonPatch.isPatchIncluded()) {
            BinocularsMods.setEnabled(KEY_NAV_PROFILE_TOP_BAR, removed.contains("Profile"));
        }
    }

    public static void resetTabSettings() {
        BinocularsMods.putStoredString(KEY_NAV_BAR_TABS, "");
        if (NavigationProfileButtonPatch.isPatchIncluded()) {
            BinocularsMods.setEnabled(KEY_NAV_PROFILE_TOP_BAR, false);
        }
        NavigationShortcuts.clearFavouriteSubreddit();
        CustomFeedShortcut.clearChosen();
    }

    public static boolean isDefaultState() {
        return getRawTabSetting().trim().isEmpty()
                && !isTabRemoved("Profile")
                && NavigationShortcuts.getFavouriteSubreddit() == null
                && CustomFeedShortcut.getChosenPath() == null;
    }

    public static Map<String, Integer> getOfferedTabs() {
        synchronized (offeredTabs) {
            if (!offeredTabs.isEmpty()) {
                return new LinkedHashMap<>(offeredTabs);
            }
        }
        Map<String, Integer> fallback = new LinkedHashMap<>();
        fallback.put("Home", 0);
        fallback.put("Communities", 0);
        fallback.put("Post", 0);
        fallback.put("Chat", 0);
        fallback.put("Inbox", 0);
        fallback.put("Profile", 0);
        return fallback;
    }

    public static boolean isTabRemoved(String name) {
        if (name == null) {
            return false;
        }
        if ("Profile".equals(name)) {
            return NavigationProfileButtonPatch.isPatchIncluded()
                    && BinocularsMods.isEnabled(KEY_NAV_PROFILE_TOP_BAR);
        }
        if (isUnremovable(name)) {
            return false;
        }
        String raw = getRawTabSetting().trim();
        if (raw.isEmpty()) {
            return false;
        }
        for (String part : raw.split(",")) {
            String token = part.trim();
            if (token.startsWith("-") && token.substring(1).trim().equals(name)) {
                return true;
            }
        }
        return false;
    }

    public static void computeTabLists(List<String> outVisible, List<String> outRemoved) {
        computeTabLists(getOfferedTabs().keySet(), outVisible, outRemoved);
    }

    private static String getRawTabSetting() {
        return BinocularsMods.getStoredString(KEY_NAV_BAR_TABS, "");
    }

    private static void computeTabLists(
            Collection<String> appOrder,
            List<String> outVisible,
            List<String> outRemoved) {
        Set<String> extra;
        synchronized (extraTabs) {
            extra = new HashSet<>(extraTabs);
        }
        boolean profileRemoved = isTabRemoved("Profile");
        boolean autoScrollEnabled = isAutoScrollTabEnabled();
        String raw = getRawTabSetting().trim();
        if (raw.isEmpty()) {
            boolean appendAutoScroll = false;
            for (String tab : appOrder) {
                if (NavigationShortcuts.AUTO_SCROLL_ID.equals(tab)) {
                    if (autoScrollEnabled) {
                        appendAutoScroll = true;
                    }
                    continue;
                }
                if (extra.contains(tab) || ("Profile".equals(tab) && profileRemoved)) {
                    outRemoved.add(tab);
                } else {
                    outVisible.add(tab);
                }
            }
            if (appendAutoScroll) {
                outVisible.add(NavigationShortcuts.AUTO_SCROLL_ID);
            }
            return;
        }

        Set<String> appSet = new LinkedHashSet<>(appOrder);
        Set<String> mentioned = new HashSet<>();
        for (String part : raw.split(",")) {
            String token = part.trim();
            if (token.isEmpty()) {
                continue;
            }
            boolean removed = token.startsWith("-");
            String name = removed ? token.substring(1).trim() : token;
            if (name.isEmpty()) {
                continue;
            }
            if (NavigationShortcuts.AUTO_SCROLL_ID.equals(name) && !autoScrollEnabled) {
                continue;
            }
            if ("Profile".equals(name)) {
                if (removed || !mentioned.add(name) || !appSet.contains(name)) {
                    continue;
                }
                if (profileRemoved) {
                    outRemoved.add(name);
                } else {
                    outVisible.add(name);
                }
                continue;
            }
            if (isUnremovable(name) && removed) {
                continue;
            }
            if (!mentioned.add(name) || !appSet.contains(name)) {
                continue;
            }
            if (removed) {
                outRemoved.add(name);
            } else {
                outVisible.add(name);
            }
        }

        // Keep tabs offered by the app that aren't in the setting in their app position relative to neighbours.
        List<String> appList = new ArrayList<>(appOrder);
        boolean appendAutoScroll = false;
        for (int i = 0; i < appList.size(); i++) {
            String tab = appList.get(i);
            if (mentioned.contains(tab)) {
                continue;
            }
            if (NavigationShortcuts.AUTO_SCROLL_ID.equals(tab)) {
                if (autoScrollEnabled) {
                    appendAutoScroll = true;
                }
                continue;
            }
            if (extra.contains(tab) || ("Profile".equals(tab) && profileRemoved)) {
                outRemoved.add(tab);
                continue;
            }
            if ("Profile".equals(tab)) {
                outVisible.add(tab);
                continue;
            }
            int insertAt = -1;
            for (int prev = i - 1; prev >= 0; prev--) {
                int idx = outVisible.indexOf(appList.get(prev));
                if (idx >= 0) {
                    insertAt = idx + 1;
                    break;
                }
            }
            if (insertAt < 0) {
                for (int next = i + 1; next < appList.size(); next++) {
                    int idx = outVisible.indexOf(appList.get(next));
                    if (idx >= 0) {
                        insertAt = idx;
                        break;
                    }
                }
            }
            if (insertAt < 0) {
                outVisible.add(tab);
            } else {
                outVisible.add(insertAt, tab);
            }
        }
        if (appendAutoScroll) {
            outVisible.add(NavigationShortcuts.AUTO_SCROLL_ID);
        }
    }

    public static void setTabFactory(Object factory) {
        try {
            // The tab models are final fields, so reading them once is enough.
            if (factoryTabModels == null && factory instanceof NavigationTabFactoryInterface) {
                factoryTabModels = ((NavigationTabFactoryInterface) factory).bin0_getTabModels();
            }
            if (NavigationShortcuts.isSupported()) {
                NavigationShortcuts.registerLifecycleCallbacksOnce();
            }
        } catch (Exception ex) {
            Log.e(TAG, "setTabFactory failure", ex);
        }
    }

    public static List<?> addHiddenTabModels(List<?> list) {
        try {
            Object[] models = factoryTabModels;
            if (list == null || models == null) {
                return list;
            }

            Set<String> listed = new HashSet<>();
            for (Object item : list) {
                String name = getTabName(item);
                if (name != null) {
                    listed.add(name);
                }
            }

            List<Object> result = new ArrayList<>(list);
            Set<String> added = new HashSet<>();
            for (Object model : models) {
                String name = getTabName(model);
                if (name == null
                        || "Home".equals(name)
                        || "Profile".equals(name)
                        || listed.contains(name)
                        || !added.add(name)) {
                    continue;
                }
                result.add(model);
            }

            if (isSearchTabSupported()
                    && !result.isEmpty()
                    && result.get(0) instanceof SearchTabFactoryInterface) {
                Object searchModel = getOrCreateSearchTabModel(result.get(0));
                if (searchModel != null && added.add("Search")) {
                    result.add(searchModel);
                }
            }

            if (NavigationShortcuts.isSupported() && !result.isEmpty()) {
                boolean autoScrollEnabled = isAutoScrollTabEnabled();
                for (Object shortcutModel : NavigationShortcuts.createModels(result.get(0))) {
                    String shortcutId = NavigationShortcuts.getName(shortcutModel);
                    if (shortcutId == null) {
                        continue;
                    }
                    if (NavigationShortcuts.AUTO_SCROLL_ID.equals(shortcutId) && !autoScrollEnabled) {
                        continue;
                    }
                    if (!listed.contains(shortcutId) && added.add(shortcutId)) {
                        result.add(shortcutModel);
                    }
                }
            }

            synchronized (extraTabs) {
                extraTabs.clear();
                extraTabs.addAll(added);
            }
            return result;
        } catch (Exception ex) {
            Log.e(TAG, "addHiddenTabModels failure", ex);
            return list;
        }
    }

    private static Object getOrCreateSearchTabModel(Object homeModel) {
        Object existing = searchTabModel;
        if (existing != null) {
            return existing;
        }
        Context context = GlassNavPatch.getApplicationContext();
        if (context == null || !(homeModel instanceof NavigationTabInterface)) {
            return null;
        }
        int homeLabelResId = ((NavigationTabInterface) homeModel).bin0_getLabelResId();
        if (homeLabelResId == 0) {
            return null;
        }
        Resources res = context.getResources();
        String pkg = res.getResourcePackageName(homeLabelResId);
        int labelResId = res.getIdentifier("action_search", "string", pkg);
        int clickResId = res.getIdentifier("click_label_search_reddit", "string", pkg);
        if (labelResId == 0 || clickResId == 0) {
            return null;
        }
        Object created = ((SearchTabFactoryInterface) homeModel).bin0_newSearchTab(labelResId, clickResId);
        searchTabModel = created;
        return created;
    }

    private static String getTabName(Object item) {
        // MyCommunities is unused by Reddit's bar, so it carries the injected Search model.
        if (item != null && item == searchTabModel) {
            return "Search";
        }
        String shortcutId = NavigationShortcuts.getName(item);
        if (shortcutId != null) {
            return shortcutId;
        }
        if (item instanceof NavigationTabInterface) {
            Enum<?> tabEnum = ((NavigationTabInterface) item).bin0_getTab();
            if (tabEnum != null) {
                return tabEnum.name();
            }
        }
        return null;
    }

    static List<String> capVisibleTabs(List<String> names, int cap) {
        boolean hasAutoScroll = names.contains(NavigationShortcuts.AUTO_SCROLL_ID);
        int countableSize = names.size() - (hasAutoScroll ? 1 : 0);
        if (countableSize > cap) {
            boolean hasHome = names.contains("Home");
            List<String> capped = new ArrayList<>(names.size());
            int keptCountable = 0;
            int lastCountableIndex = -1;
            for (String name : names) {
                if (NavigationShortcuts.AUTO_SCROLL_ID.equals(name)) {
                    capped.add(name);
                } else if (keptCountable < cap) {
                    lastCountableIndex = capped.size();
                    capped.add(name);
                    keptCountable++;
                }
            }
            if (hasHome && !capped.contains("Home") && lastCountableIndex >= 0) {
                capped.set(lastCountableIndex, "Home");
            }
            return capped;
        }
        return names;
    }

    public static Iterable<?> editNavigationTabs(Iterable<?> tabs, Object screen) {
        return editNavigationTabs(tabs, screen, null);
    }

    public static Iterable<?> editNavigationTabs(Iterable<?> tabs, Object screen, Object params) {
        reorderSupported = true;
        if (tabs == null) {
            return null;
        }

        try {
            navigationScreenRef = new WeakReference<>(screen);
            navigationParams = params;

            Map<String, Integer> seenOffered = new LinkedHashMap<>();
            Map<String, Object> itemsByName = new LinkedHashMap<>();
            List<Object> unmappedItems = new ArrayList<>();
            boolean autoScrollEnabled = isAutoScrollTabEnabled();
            boolean filteredAutoScroll = false;
            for (Object item : tabs) {
                if (item instanceof NavigationTabInterface) {
                    NavigationTabInterface tabItem = (NavigationTabInterface) item;
                    String name = getTabName(item);
                    if (name != null) {
                        if (NavigationShortcuts.AUTO_SCROLL_ID.equals(name) && !autoScrollEnabled) {
                            filteredAutoScroll = true;
                            continue;
                        }
                        // The icon getter is only added with the profile button.
                        if ("Profile".equals(name) && NavigationProfileButtonPatch.isPatchIncluded()) {
                            profileTabModel = item;
                            profileIcon = tabItem.bin0_getIcon();
                        }
                        seenOffered.put(name, tabItem.bin0_getLabelResId());
                        itemsByName.put(name, item);
                        continue;
                    }
                }
                unmappedItems.add(item);
            }

            if (!seenOffered.isEmpty()) {
                synchronized (offeredTabs) {
                    offeredTabs.clear();
                    offeredTabs.putAll(seenOffered);
                }
            }

            boolean hasExtraTabs;
            synchronized (extraTabs) {
                hasExtraTabs = !extraTabs.isEmpty();
            }
            if (!filteredAutoScroll
                    && !hasExtraTabs
                    && getRawTabSetting().trim().isEmpty()
                    && !isTabRemoved("Profile")) {
                return tabs;
            }

            List<String> visibleNames = new ArrayList<>(seenOffered.size());
            List<String> removedNames = new ArrayList<>();
            computeTabLists(seenOffered.keySet(), visibleNames, removedNames);

            int cap = Math.max(1, getMaxVisibleTabs(isSearchTabInBar()) - unmappedItems.size());
            visibleNames = capVisibleTabs(visibleNames, cap);

            List<Object> result = new ArrayList<>(visibleNames.size() + unmappedItems.size());
            for (String name : visibleNames) {
                Object item = itemsByName.get(name);
                if (item != null) {
                    result.add(item);
                }
            }
            result.addAll(unmappedItems);
            return result;
        } catch (Exception ex) {
            Log.e(TAG, "editNavigationTabs failure", ex);
            return tabs;
        }
    }
}
