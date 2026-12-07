// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/ui/SoundCloudNavTabs.java
// Java / Android API 26+ / Bottom navigation tab visibility, selection preservation & start tab
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.ui;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import com.soundcloud.android.foundation.navigation.NavigationModel;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudNavTabs {

    private static final String FROM_LAUNCHER_EXTRA = "EXTRA_FROM_LAUNCHER";

    private static volatile CharSequence selectedBeforeRebuild;
    private static WeakReference<Object> startTabAppliedFor = new WeakReference<>(null);

    private SoundCloudNavTabs() {
    }

    public static String tabKey(Object tab) {
        if (tab == null) return null;
        String name = tab.getClass().getSimpleName();
        if (name.contains("HomeNavigationTarget") || name.contains("DiscoveryNavigationTarget")) return "home";
        if (name.contains("StreamNavigationTarget") || name.contains("FeedNavigationTarget")) return "feed";
        if (name.contains("SearchNavigationTarget")) return "search";
        if (name.contains("LibraryNavigationTarget")) return "library";
        return null;
    }

    private static boolean isTabHiddenByUser(String key) {
        if (key == null || !SoundCloudSettings.isActive("customize_bottom_bar")) return false;
        switch (key) {
            case "home":
                return SoundCloudSettings.getBoolean(SoundCloudSettings.KEY_HIDE_TAB_HOME, false);
            case "feed":
                return SoundCloudSettings.getBoolean(SoundCloudSettings.KEY_HIDE_TAB_FEED, false);
            case "search":
                return SoundCloudSettings.getBoolean(SoundCloudSettings.KEY_HIDE_TAB_SEARCH, false);
            default:
                return false; // Library and account/system tabs always stay reachable
        }
    }

    /**
     * Arranges tabs so visible tabs come first and user-hidden navigation tabs (Home/Feed/Search) go last
     * where their menu buttons are hidden cleanly without altering account or subscription navigation tabs.
     */
    public static List<?> arrangeTabs(List<?> tabs) {
        if (tabs == null || tabs.isEmpty()) return tabs;
        if (!SoundCloudSettings.isActive("customize_bottom_bar")) return tabs;
        try {
            List<Object> visible = new ArrayList<>(tabs.size());
            List<Object> hidden = new ArrayList<>();
            for (Object tab : tabs) {
                String key = tabKey(tab);
                if (isTabHiddenByUser(key)) {
                    hidden.add(tab);
                } else {
                    visible.add(tab);
                }
            }
            if (visible.isEmpty() || hidden.isEmpty()) return tabs;
            List<Object> arranged = new ArrayList<>(visible.size() + hidden.size());
            arranged.addAll(visible);
            arranged.addAll(hidden);
            return arranged;
        } catch (Throwable t) {
            SoundCloudLogger.warn("NavTabs.arrangeTabs failed", t);
            return tabs;
        }
    }

    public static boolean sameTabs(Object now, Object before) {
        return Objects.equals(now, before);
    }

    public static void rememberSelection(View navigationBar) {
        selectedBeforeRebuild = null;
        if (navigationBar == null) return;
        try {
            int id = (Integer) navigationBar.getClass().getMethod("getSelectedItemId").invoke(navigationBar);
            Menu menu = (Menu) navigationBar.getClass().getMethod("getMenu").invoke(navigationBar);
            MenuItem item = menu.findItem(id);
            if (item != null) selectedBeforeRebuild = item.getTitle();
        } catch (Throwable ignored) {
        }
    }

    public static void hideButtonsAndApplyStartTab(View navigationBar, NavigationModel model) {
        if (navigationBar == null || model == null) return;
        try {
            List<NavigationModel.Target> tabs = model.getItems();
            if (tabs == null) return;
            Menu menu = (Menu) navigationBar.getClass().getMethod("getMenu").invoke(navigationBar);
            List<String> keys = new ArrayList<>(tabs.size());
            for (int i = 0; i < tabs.size(); i++) {
                NavigationModel.Target tab = tabs.get(i);
                String key = tabKey(tab);
                keys.add(key);
                MenuItem button = menu.findItem(i);
                if (button != null && isTabHiddenByUser(key)) {
                    button.setVisible(false);
                }
            }
            restoreSelection(navigationBar, menu);
            applyStartTab(navigationBar, menu, keys);
        } catch (Throwable t) {
            SoundCloudLogger.warn("NavTabs.hideButtonsAndApplyStartTab failed", t);
        }
    }

    private static void restoreSelection(View navigationBar, Menu menu) throws Exception {
        CharSequence title = selectedBeforeRebuild;
        selectedBeforeRebuild = null;
        if (title == null) return;
        for (int i = 0; i < menu.size(); i++) {
            MenuItem item = menu.getItem(i);
            if (!title.equals(item.getTitle())) continue;
            int selected = (Integer) navigationBar.getClass().getMethod("getSelectedItemId").invoke(navigationBar);
            if (selected != item.getItemId()) {
                item.setChecked(true);
            }
            return;
        }
    }

    private static void applyStartTab(View navigationBar, Menu menu, List<String> placedKeys) {
        if (!SoundCloudSettings.isActive("customize_bottom_bar")) return;
        String wanted = SoundCloudSettings.getStartTab();
        if (wanted == null || wanted.isEmpty()) return;
        Activity activity = activityOf(navigationBar);
        if (activity == null) return;
        Intent intent = activity.getIntent();
        if (intent == null || intent == startTabAppliedFor.get()) return;
        if (!isLauncherStart(intent)) return;

        int idx = placedKeys.indexOf(wanted);
        MenuItem startItem = idx >= 0 ? menu.findItem(idx) : null;
        if (startItem == null || !startItem.isVisible()) return;
        CharSequence targetTitle = startItem.getTitle();

        navigationBar.postDelayed(() -> {
            Intent current = activity.getIntent();
            if (!navigationBar.isAttachedToWindow() || current == null || current == startTabAppliedFor.get()) return;
            try {
                Menu liveMenu = (Menu) navigationBar.getClass().getMethod("getMenu").invoke(navigationBar);
                for (int i = 0; i < liveMenu.size(); i++) {
                    MenuItem item = liveMenu.getItem(i);
                    if (item.isVisible() && Objects.equals(targetTitle, item.getTitle())) {
                        int itemId = item.getItemId();
                        Method getSelected = navigationBar.getClass().getMethod("getSelectedItemId");
                        if ((Integer) getSelected.invoke(navigationBar) != itemId) {
                            navigationBar.getClass().getMethod("setSelectedItemId", int.class).invoke(navigationBar, itemId);
                        }
                        startTabAppliedFor = new WeakReference<>(current);
                        return;
                    }
                }
            } catch (Throwable ignored) {
            }
        }, 650L);
    }

    private static boolean isLauncherStart(Intent intent) {
        if (intent.getData() != null) return false;
        String action = intent.getAction();
        if (action != null && !Intent.ACTION_MAIN.equals(action)) return false;
        Bundle extras = intent.getExtras();
        return intent.hasCategory(Intent.CATEGORY_LAUNCHER)
                || intent.getBooleanExtra(FROM_LAUNCHER_EXTRA, false)
                || extras == null || extras.isEmpty();
    }

    private static Activity activityOf(View view) {
        Context ctx = view.getContext();
        int guard = 0;
        while (ctx instanceof ContextWrapper && !(ctx instanceof Activity) && guard++ < 12) {
            ctx = ((ContextWrapper) ctx).getBaseContext();
        }
        return ctx instanceof Activity ? (Activity) ctx : null;
    }
}
