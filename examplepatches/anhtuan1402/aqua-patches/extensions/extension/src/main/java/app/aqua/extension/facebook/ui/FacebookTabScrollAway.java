package app.aqua.extension.facebook.ui;

import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.WindowInsets;

import java.util.Map;
import java.util.WeakHashMap;

import app.aqua.extension.facebook.settings.FacebookPrefs;
import app.aqua.extension.facebook.settings.FacebookSettings;
import app.aqua.extension.glass.TabSource;

/**
 * Controls Facebook's native bottom-tab-bar scroll-away controller (ported from
 * SysAdminDoc/HushFacebook):
 * <ul>
 *   <li>Forces Facebook's {@code bottom_tabs_container} to slide away on scroll when enabled
 *       (bypassing server-side A/B gating) or stay put when disabled.</li>
 *   <li>Snaps bars cleanly all the way back into view when the feed reaches the top.</li>
 *   <li>Skips Facebook's cold-start {@code composerScrollNudge} when scroll-away is active so
 *       Home opens at the top with the tab bar visible.</li>
 *   <li>Adds system navigation bar clearance when the native bar is kept without floating mode.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class FacebookTabScrollAway {
    private static final String TAG = "AquaFbScrollAway";
    private static final int ALL_THE_WAY_BACK = -(1 << 20);
    private static final Map<View, ClearsNavigationBar> CLEARED_PAGERS = new WeakHashMap<>();

    private static volatile boolean slidOnOurSwitch;

    private FacebookTabScrollAway() { }

    private static boolean isBottomTabBarEnabled() {
        return FacebookSettings.liquidGlassNavRegistered()
            && FacebookPrefs.bool(FacebookPrefs.BOTTOM_NAV_BAR, FacebookPrefs.DEFAULT_BOTTOM_NAV_BAR);
    }

    private static boolean isHideOnScrollEnabled() {
        return FacebookPrefs.bool(
            FacebookPrefs.HIDE_TAB_BAR_ON_SCROLL,
            FacebookPrefs.DEFAULT_HIDE_TAB_BAR_ON_SCROLL
        );
    }

    private static boolean isFloatingGlassEnabled() {
        return FacebookPrefs.bool(
            FacebookPrefs.LIQUID_GLASS_NAV,
            FacebookPrefs.DEFAULT_LIQUID_GLASS_NAV
        );
    }

    /** Hooked right after Facebook's bottom-bar check: true forces native scroll-away OFF. */
    public static boolean staysPut() {
        try {
            if (!isBottomTabBarEnabled()) return false;
            return !isHideOnScrollEnabled();
        } catch (Throwable failure) {
            Log.w(TAG, "staysPut check failed", failure);
            return false;
        }
    }

    /** Hooked right after {@link #staysPut()}: true forces native scroll-away ON. */
    public static boolean slidesAway() {
        try {
            if (!isBottomTabBarEnabled()) return false;
            if (!isHideOnScrollEnabled()) return false;
            slidOnOurSwitch = true;
            return true;
        } catch (Throwable failure) {
            Log.w(TAG, "slidesAway check failed", failure);
            return false;
        }
    }

    /**
     * Hooked at the start of Facebook's {@code showCurrentScrollAwayViews} step: when scrolling
     * up at the very top of the feed, returns {@link #ALL_THE_WAY_BACK} so bars don't stop short.
     */
    public static int shownAtTop(Object content, int distance) {
        try {
            if (distance >= 0 || !(content instanceof View)) return distance;
            if (!isBottomTabBarEnabled() || !isHideOnScrollEnabled()) return distance;
            View list = (View) content;
            if (!TabSource.isVerticalList(list) || list.canScrollVertically(-1)) return distance;
            return ALL_THE_WAY_BACK;
        } catch (Throwable failure) {
            Log.w(TAG, "shownAtTop failed", failure);
            return distance;
        }
    }

    /** Skips Facebook's cold-start feed nudge so Home doesn't open pre-scrolled with bars hidden. */
    public static boolean skipsOpeningNudge() {
        try {
            return slidOnOurSwitch && isBottomTabBarEnabled() && isHideOnScrollEnabled();
        } catch (Throwable failure) {
            return false;
        }
    }

    /**
     * Wraps {@code TabBarViewPager.init}'s {@code View.setPadding} call so a kept native bottom
     * bar (floating mode OFF, hide-on-scroll OFF) still clears the system navigation bar inset.
     */
    public static void padsPager(View pager, int left, int top, int right, int bottom) {
        if (pager == null) return;
        pager.setPadding(left, top, right, bottom);
        try {
            if (bottom <= 0 || !isBottomTabBarEnabled() || isHideOnScrollEnabled() || isFloatingGlassEnabled()) {
                return;
            }
            ClearsNavigationBar listening;
            synchronized (CLEARED_PAGERS) {
                listening = CLEARED_PAGERS.get(pager);
                if (listening == null) {
                    listening = new ClearsNavigationBar(bottom);
                    CLEARED_PAGERS.put(pager, listening);
                    pager.addOnLayoutChangeListener(listening);
                }
            }
            listening.facebooks = bottom;
        } catch (Throwable failure) {
            Log.w(TAG, "padsPager failed", failure);
        }
    }

    @SuppressWarnings("deprecation")
    private static int navigationBottom(WindowInsets insets) {
        if (insets == null) return 0;
        return Build.VERSION.SDK_INT >= 30
            ? insets.getInsets(WindowInsets.Type.navigationBars()).bottom
            : insets.getStableInsetBottom();
    }

    private static final class ClearsNavigationBar implements View.OnLayoutChangeListener {
        private volatile int facebooks;
        private int ours = -1;

        ClearsNavigationBar(int facebooks) {
            this.facebooks = facebooks;
        }

        @Override
        public void onLayoutChange(
            View pager,
            int left,
            int top,
            int right,
            int bottom,
            int oldLeft,
            int oldTop,
            int oldRight,
            int oldBottom
        ) {
            try {
                if (isFloatingGlassEnabled() || isHideOnScrollEnabled()) return;
                WindowInsets insets = pager.getRootWindowInsets();
                if (insets == null) return;
                int nav = navigationBottom(insets);
                if (nav <= 0) return;

                int current = pager.getPaddingBottom();
                int fbPad = this.facebooks;
                if (current != fbPad && current != ours) return;

                int[] at = new int[2];
                pager.getLocationInWindow(at);
                int pagerBottom = at[1] + pager.getHeight();
                int windowBottom = pager.getRootView().getHeight();
                int under = Math.max(0, Math.min(nav, pagerBottom - (windowBottom - nav)));
                int wanted = fbPad + under;
                if (wanted == current) return;

                ours = wanted;
                pager.post(() -> {
                    if (pager.getPaddingBottom() != current) return;
                    pager.setPadding(
                        pager.getPaddingLeft(),
                        pager.getPaddingTop(),
                        pager.getPaddingRight(),
                        wanted
                    );
                });
            } catch (Throwable failure) {
                pager.removeOnLayoutChangeListener(this);
            }
        }
    }
}
