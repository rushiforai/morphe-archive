package dev.materialtidal.extension.tidal.cache;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.inputmethod.InputMethodManager;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.Lifecycle;

import java.lang.ref.WeakReference;
import java.util.List;

/**
 * Retains root navigation tab fragments (Home, Search/Explore, Collection, etc.) inside
 * {@link FragmentManager} via {@code hide}/{@code show} + {@code setMaxLifecycle} instead of
 * destroying and re-creating Compose/RecyclerView hierarchies on every tab switch.
 */
public final class TabFragmentCacheController {

    private static final String TAB_TAG_PREFIX = "mt_tab_";
    private static final String KEY_FRAGMENT_CLASS = "key:fragmentClass";
    private static final String KEY_TAG = "key:tag";
    private static final String KEY_FORCE_REOPEN = "argument:forceReopen";
    private static final String KEY_NAV_TAB = "argument:navigationTab";
    private static final String KEY_PRESELECTED_TAB = "key:preselectedTab";
    private static final String KEY_HASHCODE = "key:hashcode";
    private static final String KEY_SHARED_VIEW_ID = "key:sharedViewId";
    private static final String KEY_ENTER_ANIM = "key:enterAnimation";
    private static final String KEY_EXIT_ANIM = "key:exitAnimation";
    private static final String KEY_POP_ENTER_ANIM = "key:popEnterAnimation";
    private static final String KEY_POP_EXIT_ANIM = "key:popExitAnimation";

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static volatile WeakReference<FragmentActivity> activeActivityRef = new WeakReference<>(null);
    private static volatile int lastSeenThemeGen = -1;

    private TabFragmentCacheController() {
    }

    public static boolean interceptNavigate(
            Object mainActivityObj,
            int containerId,
            Bundle args,
            Intent intent,
            boolean addToBackStack
    ) {
        if (!DynamicCacheConfig.isTabPreservationEnabled()
                || !(mainActivityObj instanceof FragmentActivity)
                || args == null
                || containerId == 0) {
            return false;
        }
        FragmentActivity activity = (FragmentActivity) mainActivityObj;
        activeActivityRef = new WeakReference<>(activity);
        if (activity.isFinishing() || activity.isDestroyed()) {
            return false;
        }
        FragmentManager fm;
        try {
            fm = activity.getSupportFragmentManager();
            if (fm.isStateSaved()) {
                return false;
            }
        } catch (Throwable ignored) {
            return false;
        }

        try {
            @SuppressWarnings("deprecation")
            Object clsObj = args.getSerializable(KEY_FRAGMENT_CLASS);
            if (!(clsObj instanceof Class<?>)) {
                return false;
            }
            Class<?> fragClass = (Class<?>) clsObj;
            String tag = args.getString(KEY_TAG);
            if (tag == null || tag.isEmpty()) {
                return false;
            }

            // If shared-element transition is requested, let native navigator handle it unless we already hold tabs.
            int sharedViewId = args.getInt(KEY_SHARED_VIEW_ID, 0);
            if (sharedViewId != 0 && activity.findViewById(sharedViewId) != null) {
                if (!hasManagedRootTabs(fm)) {
                    return false;
                }
            }

            int curThemeGen = DynamicCacheRegistry.getThemeGeneration();
            if (lastSeenThemeGen != -1 && lastSeenThemeGen != curThemeGen) {
                evictInactiveTabsInternal(fm);
            }
            lastSeenThemeGen = curThemeGen;

            boolean forceReopen = args.getBoolean(KEY_FORCE_REOPEN, false);
            String resolvedTab = resolveTabName(fragClass, args, intent);

            if (!addToBackStack && isCacheableRootTab(resolvedTab) && !forceReopen) {
                return handleRootTabSwitch(activity, fm, containerId, fragClass, args, resolvedTab);
            }

            if (addToBackStack && hasManagedRootTabs(fm)) {
                return handleSubPagePush(activity, fm, containerId, fragClass, args, tag, forceReopen);
            }
        } catch (Throwable ignored) {
            return false;
        }
        return false;
    }

    private static boolean handleRootTabSwitch(
            FragmentActivity activity,
            FragmentManager fm,
            int containerId,
            Class<?> fragClass,
            Bundle args,
            String tabName
    ) throws Exception {
        String rootTag = TAB_TAG_PREFIX + tabName;
        Fragment existing = fm.findFragmentByTag(rootTag);

        // If user re-taps the currently active root tab at depth 0, let native Lll7 handle scroll-to-top!
        if (existing != null
                && existing.isAdded()
                && !existing.isHidden()
                && fm.getBackStackEntryCount() == 0
                && existing.getClass() == fragClass) {
            return false;
        }

        hideKeyboard(activity);

        if (fm.getBackStackEntryCount() > 0) {
            fm.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            existing = fm.findFragmentByTag(rootTag);
        }

        if (existing != null && existing.getClass() != fragClass) {
            FragmentTransaction rm = fm.beginTransaction();
            rm.remove(existing);
            rm.commitNowAllowingStateLoss();
            existing = null;
        }

        FragmentTransaction tx = fm.beginTransaction();
        tx.setReorderingAllowed(true);

        List<Fragment> all = fm.getFragments();
        for (int i = 0; i < all.size(); i++) {
            Fragment f = all.get(i);
            if (f == null || !f.isAdded() || f == existing) {
                continue;
            }
            if (f.getId() != containerId) {
                continue;
            }
            String fTag = f.getTag();
            if (fTag != null && fTag.startsWith(TAB_TAG_PREFIX)) {
                if (!f.isHidden()) {
                    tx.hide(f);
                }
                tx.setMaxLifecycle(f, Lifecycle.State.STARTED);
            } else {
                tx.remove(f);
            }
        }

        if (existing != null) {
            ensureNavTabArg(existing.getArguments(), tabName);
            tx.show(existing);
            tx.setMaxLifecycle(existing, Lifecycle.State.RESUMED);
            DynamicCacheRegistry.recordTabReuseHit();
        } else {
            Fragment created = (Fragment) fragClass.getDeclaredConstructor().newInstance();
            Bundle copyArgs = new Bundle(args);
            ensureNavTabArg(copyArgs, tabName);
            created.setArguments(copyArgs);
            tx.add(containerId, created, rootTag);
            tx.setMaxLifecycle(created, Lifecycle.State.RESUMED);
        }

        tx.commitAllowingStateLoss();
        return true;
    }

    private static boolean handleSubPagePush(
            FragmentActivity activity,
            FragmentManager fm,
            int containerId,
            Class<?> fragClass,
            Bundle args,
            String tag,
            boolean forceReopen
    ) throws Exception {
        Fragment top = resolveTopFragment(fm, containerId);
        if (!forceReopen && top != null && top.getArguments() != null) {
            Bundle prevArgs = top.getArguments();
            if (prevArgs.containsKey(KEY_HASHCODE) && args.containsKey(KEY_HASHCODE)
                    && prevArgs.getInt(KEY_HASHCODE) == args.getInt(KEY_HASHCODE)) {
                return true;
            }
        }

        hideKeyboard(activity);

        Fragment created = (Fragment) fragClass.getDeclaredConstructor().newInstance();
        Bundle copyArgs = new Bundle(args);
        if (!copyArgs.containsKey(KEY_NAV_TAB) && top != null && top.getArguments() != null) {
            String parentTab = top.getArguments().getString(KEY_NAV_TAB);
            if (parentTab != null) {
                copyArgs.putString(KEY_NAV_TAB, parentTab);
            }
        }
        created.setArguments(copyArgs);

        FragmentTransaction tx = fm.beginTransaction();
        tx.setReorderingAllowed(true);

        int enter = copyArgs.getInt(KEY_ENTER_ANIM, 0);
        int exit = copyArgs.getInt(KEY_EXIT_ANIM, 0);
        int popEnter = copyArgs.getInt(KEY_POP_ENTER_ANIM, 0);
        int popExit = copyArgs.getInt(KEY_POP_EXIT_ANIM, 0);
        if (enter != 0 || exit != 0 || popEnter != 0 || popExit != 0) {
            tx.setCustomAnimations(enter, exit, popEnter, popExit);
        }

        List<Fragment> all = fm.getFragments();
        for (int i = 0; i < all.size(); i++) {
            Fragment f = all.get(i);
            if (f != null && f.isAdded() && !f.isHidden() && f.getId() == containerId) {
                tx.hide(f);
                tx.setMaxLifecycle(f, Lifecycle.State.STARTED);
            }
        }

        tx.add(containerId, created, tag);
        tx.setMaxLifecycle(created, Lifecycle.State.RESUMED);
        tx.addToBackStack(tag);
        tx.commitAllowingStateLoss();
        return true;
    }

    public static void evictInactiveTabsIfPossible() {
        FragmentActivity act = activeActivityRef.get();
        if (act != null && !act.isFinishing() && !act.isDestroyed()) {
            evictInactiveTabs(act);
        }
    }

    public static void evictInactiveTabs(Activity activity) {
        if (!(activity instanceof FragmentActivity)) {
            return;
        }
        final FragmentActivity fa = (FragmentActivity) activity;
        Runnable r = () -> {
            try {
                if (fa.isFinishing() || fa.isDestroyed()) {
                    return;
                }
                FragmentManager fm = fa.getSupportFragmentManager();
                if (!fm.isStateSaved()) {
                    evictInactiveTabsInternal(fm);
                }
            } catch (Throwable ignored) {
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            r.run();
        } else {
            MAIN_HANDLER.post(r);
        }
    }

    private static void evictInactiveTabsInternal(FragmentManager fm) {
        List<Fragment> list = fm.getFragments();
        if (list.isEmpty()) {
            return;
        }
        FragmentTransaction tx = null;
        for (int i = 0; i < list.size(); i++) {
            Fragment f = list.get(i);
            if (f != null && f.isAdded() && f.isHidden()) {
                String t = f.getTag();
                if (t != null && t.startsWith(TAB_TAG_PREFIX)) {
                    if (tx == null) {
                        tx = fm.beginTransaction();
                    }
                    tx.remove(f);
                }
            }
        }
        if (tx != null) {
            tx.commitAllowingStateLoss();
        }
    }

    private static boolean hasManagedRootTabs(FragmentManager fm) {
        List<Fragment> list = fm.getFragments();
        for (int i = 0; i < list.size(); i++) {
            Fragment f = list.get(i);
            if (f != null && f.isAdded() && f.getTag() != null && f.getTag().startsWith(TAB_TAG_PREFIX)) {
                return true;
            }
        }
        return false;
    }

    private static Fragment resolveTopFragment(FragmentManager fm, int containerId) {
        int count = fm.getBackStackEntryCount();
        if (count > 0) {
            String name = fm.getBackStackEntryAt(count - 1).getName();
            if (name != null) {
                Fragment f = fm.findFragmentByTag(name);
                if (f != null) {
                    return f;
                }
            }
        }
        List<Fragment> list = fm.getFragments();
        for (int i = list.size() - 1; i >= 0; i--) {
            Fragment f = list.get(i);
            if (f != null && f.isAdded() && !f.isHidden() && f.getId() == containerId) {
                return f;
            }
        }
        return null;
    }

    private static String resolveTabName(Class<?> fragClass, Bundle args, Intent intent) {
        if (intent != null && intent.getExtras() != null) {
            String pre = intent.getExtras().getString(KEY_PRESELECTED_TAB);
            if (pre != null && !pre.isEmpty()) {
                return pre;
            }
        }
        String argTab = args.getString(KEY_NAV_TAB);
        if (argTab != null && !argTab.isEmpty()) {
            return argTab;
        }
        String clsName = fragClass.getName();
        if (clsName.contains("HomeScreenFragment")) {
            return "HOME";
        }
        if (clsName.contains("MyCollectionScreenFragment")) {
            return "COLLECTION";
        }
        if (clsName.contains("UnifiedSearchView") || clsName.contains("Search")) {
            return "SEARCH";
        }
        String tag = args.getString(KEY_TAG, "");
        String lowTag = tag.toLowerCase();
        if (lowTag.contains("search")) {
            return "SEARCH";
        }
        if (clsName.contains("UploadTabs") || clsName.contains("studiohome")) {
            return "UPLOADS";
        }
        if (clsName.contains("FeedView") || clsName.contains("FeedContainerFragment")) {
            return "FEED";
        }
        return null;
    }

    private static boolean isCacheableRootTab(String tab) {
        return "HOME".equals(tab)
                || "SEARCH".equals(tab)
                || "COLLECTION".equals(tab)
                || "UPLOADS".equals(tab)
                || "FEED".equals(tab);
    }

    private static void ensureNavTabArg(Bundle b, String tabName) {
        if (b != null && tabName != null && !b.containsKey(KEY_NAV_TAB)) {
            b.putString(KEY_NAV_TAB, tabName);
        }
    }

    private static void hideKeyboard(Activity activity) {
        try {
            View focus = activity.getCurrentFocus();
            if (focus != null) {
                InputMethodManager imm =
                        (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
