package app.morphe.extension.vtmgo;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * UI, Navigation, Theme, Orientation, and Storefront hooks for VTM GO.
 */
public final class VtmGoUiHooks {

    private static final int BANNER_TAG = 0x56544D03;
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static WeakReference<Activity> activeMainActivity = new WeakReference<>(null);
    private static WeakReference<View> activeStorefrontPager = new WeakReference<>(null);
    private static boolean startupTabApplied = false;

    private VtmGoUiHooks() {
    }

    // -------------------------------------------------------------------------
    // Main Activity lifecycle: Settings init, AMOLED bg, BottomNav tabs, Startup tab
    // -------------------------------------------------------------------------

    public static void onMainActivityCreated(Activity activity) {
        if (activity == null) return;
        activeMainActivity = new WeakReference<>(activity);
        MAIN_HANDLER.post(() -> {
            VtmGoSettings.init(activity);
            if (VtmGoSettings.isAmoledThemeEnabled() && activity.getWindow() != null) {
                activity.getWindow().setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                View decor = activity.getWindow().getDecorView();
                if (decor != null) {
                    decor.setBackgroundColor(Color.BLACK);
                }
            }
            configureSettingsShortcutAndTheme(activity);
        });
    }

    public static void applyNavigationCustomizations(Activity activity) {
        if (activity == null) return;
        activeMainActivity = new WeakReference<>(activity);
        MAIN_HANDLER.post(() -> {
            VtmGoSettings.init(activity);
            configureBottomNav(activity, true);
        });
    }

    /**
     * Re-applies bottom navigation tab visibility live at runtime when toggled in M-Patches Settings.
     */
    public static void refreshNavigationBar() {
        Activity act = activeMainActivity.get();
        if (act != null && !act.isFinishing()) {
            MAIN_HANDLER.post(() -> configureBottomNav(act, false));
        }
    }

    private static void configureSettingsShortcutAndTheme(Activity activity) {
        try {
            Method getBottomNavBar = activity.getClass().getMethod("getBottomNavBar");
            Object navBarObj = getBottomNavBar.invoke(activity);
            if (!(navBarObj instanceof ViewGroup)) return;
            ViewGroup navBar = (ViewGroup) navBarObj;

            if (VtmGoSettings.isAmoledThemeEnabled()) {
                navBar.setBackgroundColor(Color.BLACK);
            }

            Method getMenu = navBar.getClass().getMethod("getMenu");
            Object menuObj = getMenu.invoke(navBar);
            if (!(menuObj instanceof Menu)) return;
            Menu menu = (Menu) menuObj;

            for (int i = 0; i < menu.size(); i++) {
                MenuItem item = menu.getItem(i);
                int id = item.getItemId();
                String entryName = getResourceEntryName(activity, id);
                if (entryName != null && entryName.contains("profile")) {
                    View profileTabView = navBar.findViewById(id);
                    if (profileTabView != null) {
                        profileTabView.setOnLongClickListener(v -> {
                            VtmGoSettingsDialog.show(activity);
                            return true;
                        });
                    }
                    break;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void configureBottomNav(Activity activity, boolean applyStartup) {
        try {
            Method getBottomNavBar = activity.getClass().getMethod("getBottomNavBar");
            Object navBarObj = getBottomNavBar.invoke(activity);
            if (!(navBarObj instanceof ViewGroup)) return;
            ViewGroup navBar = (ViewGroup) navBarObj;

            if (VtmGoSettings.isAmoledThemeEnabled()) {
                navBar.setBackgroundColor(Color.BLACK);
            }

            Method getMenu = navBar.getClass().getMethod("getMenu");
            Object menuObj = getMenu.invoke(navBar);
            if (!(menuObj instanceof Menu)) return;
            Menu menu = (Menu) menuObj;

            boolean hideTrending = VtmGoSettings.getBoolean(VtmGoSettings.KEY_HIDE_TAB_TRENDING, false);
            boolean hideLive = VtmGoSettings.getBoolean(VtmGoSettings.KEY_HIDE_TAB_LIVE, false);
            boolean hideDownloads = VtmGoSettings.getBoolean(VtmGoSettings.KEY_HIDE_TAB_DOWNLOADS, false);

            int profileItemId = -1;
            int targetStartupItemId = -1;
            String startupTab = VtmGoSettings.getStartupTab();

            for (int i = 0; i < menu.size(); i++) {
                MenuItem item = menu.getItem(i);
                int id = item.getItemId();
                String entryName = getResourceEntryName(activity, id);
                if (entryName == null) continue;

                boolean shouldHide = false;
                if (entryName.contains("trending")) {
                    shouldHide = hideTrending;
                } else if (entryName.contains("live")) {
                    shouldHide = hideLive;
                } else if (entryName.contains("downloads")) {
                    shouldHide = hideDownloads;
                }

                if (entryName.contains("trending") || entryName.contains("live") || entryName.contains("downloads")) {
                    item.setVisible(!shouldHide);
                    View tabView = navBar.findViewById(id);
                    if (tabView != null) {
                        tabView.setVisibility(shouldHide ? View.GONE : View.VISIBLE);
                    }
                }

                if (entryName.contains("profile")) {
                    profileItemId = id;
                }

                if (applyStartup && !VtmGoSettings.STARTUP_DEFAULT.equals(startupTab)) {
                    if (VtmGoSettings.STARTUP_HOME.equals(startupTab) && entryName.contains("home")) {
                        targetStartupItemId = id;
                    } else if (VtmGoSettings.STARTUP_LIVE.equals(startupTab) && entryName.contains("live")) {
                        targetStartupItemId = id;
                    } else if (VtmGoSettings.STARTUP_TRENDING.equals(startupTab) && entryName.contains("trending")) {
                        targetStartupItemId = id;
                    } else if (VtmGoSettings.STARTUP_MY_LIST.equals(startupTab) && entryName.contains("my_list")) {
                        targetStartupItemId = id;
                    } else if (VtmGoSettings.STARTUP_PROFILE.equals(startupTab) && entryName.contains("profile")) {
                        targetStartupItemId = id;
                    }
                }
            }

            if (profileItemId != -1) {
                View profileTabView = navBar.findViewById(profileItemId);
                if (profileTabView != null) {
                    profileTabView.setOnLongClickListener(v -> {
                        VtmGoSettingsDialog.show(activity);
                        return true;
                    });
                }
            }

            if (applyStartup && !startupTabApplied && targetStartupItemId != -1) {
                startupTabApplied = true;
                final int tabId = targetStartupItemId;
                MAIN_HANDLER.postDelayed(() -> {
                    try {
                        Method setSelectedItemId = navBar.getClass().getMethod("setSelectedItemId", int.class);
                        setSelectedItemId.invoke(navBar, tabId);
                    } catch (Throwable ignored) {
                    }
                }, 450);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Wraps ProfileFragment / SettingsFragment ComposeView in a FrameLayout and adds a clean,
     * native-looking "M-Patches" banner button with an M logo on the left.
     */
    public static View wrapWithMPatchesBanner(View originalView) {
        if (originalView == null) return null;
        Context ctx = originalView.getContext();
        VtmGoSettings.init(ctx);

        try {
            float d = ctx.getResources().getDisplayMetrics().density;
            boolean amoled = VtmGoSettings.isAmoledThemeEnabled();

            FrameLayout wrapper = new FrameLayout(ctx);
            wrapper.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));
            wrapper.addView(originalView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));

            LinearLayout banner = new LinearLayout(ctx);
            banner.setTag(BANNER_TAG);
            banner.setOrientation(LinearLayout.HORIZONTAL);
            banner.setGravity(Gravity.CENTER_VERTICAL);
            banner.setPadding((int) (14 * d), (int) (12 * d), (int) (16 * d), (int) (12 * d));
            banner.setClickable(true);
            banner.setFocusable(true);

            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setColor(amoled ? 0xF2121218 : 0xF2241E36);
            cardBg.setStroke((int) (1 * d), 0x669F84FF);
            cardBg.setCornerRadius(14 * d);
            banner.setBackground(cardBg);
            banner.setElevation(10 * d);

            // Left M-Patches logo badge
            TextView logo = new TextView(ctx);
            logo.setText("M");
            logo.setTextColor(Color.WHITE);
            logo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            logo.setTypeface(Typeface.DEFAULT_BOLD);
            logo.setGravity(Gravity.CENTER);
            GradientDrawable logoBg = new GradientDrawable();
            logoBg.setColor(0xFF7C4DFF);
            logoBg.setCornerRadius(10 * d);
            logo.setBackground(logoBg);
            LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams((int) (36 * d), (int) (36 * d));
            logoLp.rightMargin = (int) (12 * d);
            banner.addView(logo, logoLp);

            // Center title + subtitle
            LinearLayout textCol = new LinearLayout(ctx);
            textCol.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            textCol.setLayoutParams(colLp);

            TextView title = new TextView(ctx);
            title.setText("M-Patches");
            title.setTextColor(Color.WHITE);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            textCol.addView(title);

            TextView sub = new TextView(ctx);
            sub.setText("v" + VtmGoSettings.PATCHES_VERSION + " • Player, Theme & UI Instellingen");
            sub.setTextColor(0xFFB5B0C9);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            textCol.addView(sub);

            banner.addView(textCol);

            // Right chevron
            TextView chevron = new TextView(ctx);
            chevron.setText("›");
            chevron.setTextColor(0xFFB39DDB);
            chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
            chevron.setTypeface(Typeface.DEFAULT_BOLD);
            banner.addView(chevron);

            banner.setOnClickListener(v -> {
                Activity act = findActivity(ctx);
                if (act == null) act = activeMainActivity.get();
                if (act != null) {
                    VtmGoSettingsDialog.show(act);
                } else {
                    Toast.makeText(ctx, "Unable to open M-Patches settings", Toast.LENGTH_SHORT).show();
                }
            });

            // Dock cleanly right above the bottom navigation bar
            FrameLayout.LayoutParams bannerLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM
            );
            bannerLp.leftMargin = (int) (16 * d);
            bannerLp.rightMargin = (int) (16 * d);
            bannerLp.bottomMargin = (int) (124 * d);
            wrapper.addView(banner, bannerLp);

            return wrapper;
        } catch (Throwable ignored) {
            return originalView;
        }
    }

    // -------------------------------------------------------------------------
    // AMOLED Pure-Black Theme Color Override
    // -------------------------------------------------------------------------

    public static long overrideDarkBackgroundColor(long originalArgb) {
        if (VtmGoSettings.isAmoledThemeEnabled()) {
            return 0xFF000000L;
        }
        return originalArgb;
    }

    public static long overrideDarkSurfaceColor(long originalArgb) {
        if (VtmGoSettings.isAmoledThemeEnabled()) {
            return 0xFF0A0A0AL;
        }
        return originalArgb;
    }

    // -------------------------------------------------------------------------
    // Storefront VTM GO+ Upsell Banner & Paywalled Item Filtering (UI only)
    // -------------------------------------------------------------------------

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static List filterSwimlanes(List swimlanes) {
        if (swimlanes == null || swimlanes.isEmpty()) return swimlanes;
        boolean hideBanners = VtmGoSettings.isHideUpsellBannersEnabled();
        boolean hideExclusivePlus = VtmGoSettings.isHideExclusivePlusRowsEnabled();
        boolean hidePaywalled = VtmGoSettings.isHidePaywalledItemsEnabled();
        if (!hideBanners && !hideExclusivePlus && !hidePaywalled) return swimlanes;

        List filtered = new ArrayList(swimlanes.size());
        for (Object item : swimlanes) {
            if (item == null) continue;
            String className = item.getClass().getName();
            if (hideBanners && isUpsellBannerClass(className)) {
                continue;
            }
            if (hideExclusivePlus && isExclusiveVtmGoPlusSwimlane(item)) {
                continue;
            }
            if (hidePaywalled && isPaywalledSwimlaneOrItem(item)) {
                continue;
            }
            filtered.add(item);
        }
        return filtered;
    }

    private static boolean isExclusiveVtmGoPlusSwimlane(Object item) {
        try {
            Field titleField = findField(item.getClass(), "title");
            if (titleField != null) {
                titleField.setAccessible(true);
                Object titleVal = titleField.get(item);
                if (titleVal != null) {
                    String lower = titleVal.toString().toLowerCase();
                    if (lower.contains("exclusief met vtm go+") || lower.contains("vtm go+")) {
                        return true;
                    }
                }
            }
            String repr = item.toString();
            if (repr != null) {
                String lower = repr.toLowerCase();
                if (lower.contains("exclusief met vtm go+")) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /**
     * Adds clean top clearance to storefront_pager when TopBanner is hidden so Snelkoppelingen
     * starts right below the Alles tonen / Categorieën / Zoeken top bar instead of behind it.
     */
    public static void onStorefrontContainerViewCreated(View rootView) {
        if (rootView == null) return;
        MAIN_HANDLER.post(() -> {
            try {
                Context ctx = rootView.getContext();
                VtmGoSettings.init(ctx);
                int pagerId = ctx.getResources().getIdentifier("storefront_pager", "id", ctx.getPackageName());
                View pager = pagerId != 0 ? rootView.findViewById(pagerId) : null;
                if (pager == null) return;
                activeStorefrontPager = new WeakReference<>(pager);
                applyStorefrontPagerTopClearance(pager);
            } catch (Throwable ignored) {
            }
        });
    }

    private static void applyStorefrontPagerTopClearance(View pager) {
        if (pager == null) return;
        Context ctx = pager.getContext();
        float d = ctx.getResources().getDisplayMetrics().density;
        int topPad = VtmGoSettings.isHideUpsellBannersEnabled()
                ? getStatusBarHeight(ctx) + (int) (72 * d)
                : 0;
        pager.setPadding(pager.getPaddingLeft(), topPad, pager.getPaddingRight(), pager.getPaddingBottom());
        if (pager instanceof ViewGroup) {
            ((ViewGroup) pager).setClipToPadding(false);
        }
    }

    private static int getStatusBarHeight(Context ctx) {
        int resId = ctx.getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resId > 0) {
            return ctx.getResources().getDimensionPixelSize(resId);
        }
        return (int) (28 * ctx.getResources().getDisplayMetrics().density);
    }

    private static boolean isUpsellBannerClass(String className) {
        return className.contains("TopBanner")
                || className.contains("MidBanner")
                || className.contains("MarketingBillboard")
                || className.contains("Upsell");
    }

    private static boolean isPaywalledSwimlaneOrItem(Object item) {
        try {
            Field f = findField(item.getClass(), "premiumProductLogo");
            if (f != null) {
                f.setAccessible(true);
                if (f.get(item) != null) return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // Free Rotation Unlock
    // -------------------------------------------------------------------------

    public static boolean handleFreeRotation(Activity activity) {
        if (activity == null) return false;
        VtmGoSettings.init(activity);
        if (!VtmGoSettings.isUnlockRotationEnabled()) {
            return false;
        }
        try {
            activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR);
        } catch (Throwable ignored) {
        }
        return true;
    }

    // -------------------------------------------------------------------------
    // Runtime Feature Gate Helpers (called directly from Smali)
    // -------------------------------------------------------------------------

    public static boolean shouldBlockAutoPlayNext() {
        return VtmGoSettings.isDisableAutoPlayNextEnabled();
    }

    public static boolean shouldBlockEndRecommendations() {
        return VtmGoSettings.isDisableEndRecommendationsEnabled();
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static String getResourceEntryName(Context ctx, int resId) {
        try {
            return ctx.getResources().getResourceEntryName(resId);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Activity findActivity(Context context) {
        Context c = context;
        while (c instanceof ContextWrapper) {
            if (c instanceof Activity) return (Activity) c;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return null;
    }

    private static Field findField(Class<?> clazz, String name) {
        Class<?> c = clazz;
        while (c != null) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                c = c.getSuperclass();
            }
        }
        return null;
    }
}
