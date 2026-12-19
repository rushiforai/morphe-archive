package app.template.extension.extension;

import android.app.Activity;
import android.app.Application;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import static app.template.extension.extension.OverlayTheme.dp;
import static app.template.extension.extension.OverlayTheme.toast;

/**
 * One small floating button drawn over the app's current screen. Tapping it opens a short
 * menu: the sort mode (off / most / top / best rated), "4★+", "Hide ads" and "Ranked list"
 * (everything loaded so far, across pages). It can be dragged anywhere and remembers where
 * it was left.
 *
 * <p>On a product page it becomes a trend line that opens Price History; pressing and holding
 * opens the sort menu instead.
 */
final class SortOverlay {

    private SortOverlay() {}

    private static final String TAG_VIEW = "morphe-sort-overlay";
    private static final int FAB_DP = 48;
    private static final int EDGE_DP = 8;
    private static final long AUTO_COLLAPSE_MS = 7000;

    private static boolean sInstalled;
    private static final Object sPdpLock = new Object();
    private static WeakReference<Activity> sResumedActivity;
    private static WeakReference<Activity> sPdpActivity;
    private static int sPdpClaimedEpoch = -1;
    private static long sSeq;
    private static long sNotedAtSeq;
    private static final Map<Activity, Long> sActivitySeqs = new WeakHashMap<>();
    private static final Map<Window, Boolean> sWrappedWindows =
        Collections.synchronizedMap(new WeakHashMap<Window, Boolean>());

    /** The current Application via the hidden ActivityThread accessor; null if unavailable. */
    static Application app() {
        try {
            return (Application) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }

    /** Registers the lifecycle hook once; safe to call from any thread. */
    static synchronized void install() {
        if (sInstalled) return;
        Application application = app();
        if (application == null) return;
        sInstalled = true;
        Handler main = new Handler(Looper.getMainLooper());
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity activity) { handleResumed(activity); }
            @Override public void onActivityPaused(Activity activity) { handlePaused(activity); }
            @Override public void onActivityCreated(Activity a, Bundle b) {
                synchronized (sPdpLock) {
                    sActivitySeqs.put(a, ++sSeq);
                }
            }
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {}
        });
        // The listing that triggered us is already on screen: attach to it too.
        main.post(new Runnable() {
            @Override public void run() { attachToResumed(); }
        });
    }

    /** Returns the currently resumed Activity if alive, or null. */
    static Activity resumedActivity() {
        synchronized (sPdpLock) {
            Activity a = sResumedActivity != null ? sResumedActivity.get() : null;
            return (a != null && !a.isFinishing() && !a.isDestroyed()) ? a : null;
        }
    }

    /** Claims the PDP epoch immediately if an activity is already resumed (e.g. async response). */
    static void onProductNoted(int epoch) {
        synchronized (sPdpLock) {
            if (epoch < sPdpClaimedEpoch) return;
            sNotedAtSeq = ++sSeq;
            Activity resumed = sResumedActivity != null ? sResumedActivity.get() : null;
            if (resumed != null && !resumed.isFinishing() && !resumed.isDestroyed()) {
                sPdpClaimedEpoch = epoch;
                sPdpActivity = new WeakReference<>(resumed);
            }
        }
    }

    private static void handleResumed(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        synchronized (sPdpLock) {
            sResumedActivity = new WeakReference<>(activity);
            if (ProductPage.current() != null) {
                int epoch = ProductPage.epoch();
                Long actSeqObj = sActivitySeqs.get(activity);
                long actSeq = actSeqObj != null ? actSeqObj : 0L;
                if (sPdpClaimedEpoch != epoch || actSeq > sNotedAtSeq) {
                    // Unclaimed PDP or newly created Activity launched right after ProductPage.note().
                    sPdpClaimedEpoch = epoch;
                    sPdpActivity = new WeakReference<>(activity);
                } else {
                    Activity owner = sPdpActivity != null ? sPdpActivity.get() : null;
                    if (owner != null && owner != activity) {
                        // Returned to an older Activity (listing or previous screen) -> clear PDP.
                        ProductPage.clear();
                    }
                }
            }
        }
        ListingReturn.onResumed(activity);
        attach(activity);
        View content = activity.findViewById(android.R.id.content);
        if (content != null) {
            View fab = content.findViewWithTag(TAG_VIEW);
            if (fab instanceof Fab) ((Fab) fab).resume();
        }
    }

    private static void handlePaused(Activity activity) {
        if (activity == null) return;
        synchronized (sPdpLock) {
            if (sResumedActivity != null && sResumedActivity.get() == activity) {
                sResumedActivity = null;
            }
        }
        View content = activity.findViewById(android.R.id.content);
        if (content != null) {
            View fab = content.findViewWithTag(TAG_VIEW);
            if (fab instanceof Fab) ((Fab) fab).pause();
        }
    }

    private static void attachToResumed() {
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Object thread = at.getMethod("currentActivityThread").invoke(null);
            Field f = at.getDeclaredField("mActivities");
            f.setAccessible(true);
            Map<?, ?> records = (Map<?, ?>) f.get(thread);
            for (Object rec : records.values()) {
                Field paused = rec.getClass().getDeclaredField("paused");
                Field activity = rec.getClass().getDeclaredField("activity");
                paused.setAccessible(true);
                activity.setAccessible(true);
                if (!paused.getBoolean(rec)) handleResumed((Activity) activity.get(rec));
            }
        } catch (Throwable t) {
            SortByRatingsHelper.log("overlay: could not find resumed activity: " + t);
        }
    }

    private static void attach(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        View content = activity.findViewById(android.R.id.content);
        if (!(content instanceof ViewGroup)) return;
        final ViewGroup root = (ViewGroup) content;
        if (root.findViewWithTag(TAG_VIEW) != null) return;

        final OverlayTheme theme = OverlayTheme.of(activity);
        final Fab fab = new Fab(activity, theme);
        fab.setTag(TAG_VIEW);
        fab.setContentDescription("Sort and filter");

        final LinearLayout menu = new LinearLayout(activity);
        menu.setOrientation(LinearLayout.VERTICAL);
        int menuPad = dp(activity, 6);
        menu.setPadding(menuPad, menuPad, menuPad, menuPad);
        GradientDrawable card = OverlayTheme.round(dp(activity, 14), theme.surface);
        card.setStroke(Math.max(1, dp(activity, 1)), theme.accent);
        menu.setBackground(card);
        menu.setElevation(dp(activity, 10));
        menu.setClickable(true);
        menu.setVisibility(View.GONE);

        LinearLayout menuHead = new LinearLayout(activity);
        menuHead.setOrientation(LinearLayout.HORIZONTAL);
        menuHead.setGravity(Gravity.CENTER_VERTICAL);
        menuHead.setPadding(dp(activity, 6), dp(activity, 1), dp(activity, 2), dp(activity, 3));
        TextView menuTitle = new TextView(activity);
        menuTitle.setText("Morphe");
        menuTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        menuTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        menuTitle.setTextColor(theme.subtle);
        menuTitle.setSingleLine(true);
        menuHead.addView(menuTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView gearBtn = new TextView(activity);
        gearBtn.setText("⚙");
        gearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        gearBtn.setTextColor(theme.subtle);
        gearBtn.setGravity(Gravity.CENTER);
        gearBtn.setContentDescription("Settings");
        gearBtn.setClickable(true);
        menuHead.addView(gearBtn, new LinearLayout.LayoutParams(dp(activity, 24), dp(activity, 24)));

        final CompactRow four = compactRow(activity, theme, "4★+ only");
        final CompactRow ads = compactRow(activity, theme, "Hide ads");
        final CompactRow activeFilter = compactRow(activity, theme, "Filters");
        View divider = new View(activity);
        divider.setBackgroundColor(theme.stroke);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(activity, 1)));
        divLp.setMargins(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 4));

        LinearLayout inlineRow = new LinearLayout(activity);
        inlineRow.setOrientation(LinearLayout.HORIZONTAL);
        final CompactBox ranked = compactBox(activity, theme, "List");
        final CompactBox saved = compactBox(activity, theme, "Saved");
        LinearLayout.LayoutParams boxLp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        LinearLayout.LayoutParams boxLp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        boxLp2.leftMargin = dp(activity, 4);
        inlineRow.addView(ranked.root, boxLp1);
        inlineRow.addView(saved.root, boxLp2);

        final TextView askAiBtn = new TextView(activity);
        askAiBtn.setText("✦ Ask AI");
        askAiBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        askAiBtn.setTypeface(null, android.graphics.Typeface.BOLD);
        askAiBtn.setGravity(Gravity.CENTER);
        askAiBtn.setSingleLine(true);
        askAiBtn.setMinimumHeight(dp(activity, 40));
        askAiBtn.setPadding(dp(activity, 10), dp(activity, 9), dp(activity, 10), dp(activity, 9));
        int aiTint = (theme.accent & 0x00FFFFFF) | 0x18000000;
        GradientDrawable aiBg = OverlayTheme.round(dp(activity, 9), aiTint);
        aiBg.setStroke(Math.max(1, dp(activity, 1)), (theme.accent & 0x00FFFFFF) | 0x44000000);
        askAiBtn.setBackground(aiBg);
        askAiBtn.setTextColor(theme.accent);
        askAiBtn.setClickable(true);
        LinearLayout.LayoutParams aiLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        aiLp.topMargin = dp(activity, 4);

        menu.addView(menuHead);
        menu.addView(four.root);
        menu.addView(ads.root, rowGapLp(activity));
        menu.addView(activeFilter.root, rowGapLp(activity));
        menu.addView(divider, divLp);
        menu.addView(inlineRow);
        menu.addView(askAiBtn, aiLp);

        final Runnable[] menuBack = new Runnable[2];
        final Runnable[] hideHolder = new Runnable[1];
        final Runnable collapse = new Runnable() {
            @Override public void run() {
                if (hideHolder[0] != null) hideHolder[0].run();
            }
        };
        final Runnable scheduleCollapse = new Runnable() {
            @Override public void run() {
                menu.removeCallbacks(collapse);
                menu.postDelayed(collapse, AUTO_COLLAPSE_MS);
            }
        };
        final Runnable hideMenu = new Runnable() {
            @Override public void run() {
                menu.removeCallbacks(collapse);
                menu.setVisibility(View.GONE);
                if (menuBack[1] != null) menuBack[1].run();
            }
        };
        hideHolder[0] = hideMenu;
        setupMenuBackCallback(activity, fab, hideMenu, menuBack);

        final Runnable refresh = new Runnable() {
            @Override public void run() {
                if (!fab.isAttachedToWindow() || fab.paused) return;
                boolean product = ProductPage.current() != null;
                boolean show = product || SortState.listingRecent();
                fab.setVisibility(show ? View.VISIBLE : View.GONE);
                if (!show) {
                    hideMenu.run();
                    FilterMemory.clearActive();
                }
                fab.setProduct(product);
                int filterCount = product ? 0 : FilterMemory.activeCount();
                boolean hasFilter = filterCount > 0;
                fab.setFilterActive(hasFilter);
                activeFilter.root.setVisibility(hasFilter ? View.VISIBLE : View.GONE);
                if (hasFilter) {
                    paintCompactRow(activity, theme, activeFilter, true, String.valueOf(filterCount));
                }
                paintCompactRow(activity, theme, four, SortState.minFour(), SortState.minFour() ? "On" : null);
                paintCompactRow(activity, theme, ads, SortState.hideAds(), SortState.hideAds() ? "On" : null);
                paintCompactBox(ranked, String.valueOf(RankedStore.size()));
                paintCompactBox(saved, String.valueOf(SavedStore.size(activity)));
                askAiBtn.setVisibility(AiSettings.isAiEnabled(activity) ? View.VISIBLE : View.GONE);
                if (!fab.dragging) {
                    position(activity, root, fab, menu, menu.getVisibility() == View.VISIBLE);
                }
                fab.removeCallbacks(this);
                fab.postDelayed(this, 1500);
            }
        };
        fab.refreshTask = refresh;

        four.root.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                boolean on = !SortState.minFour();
                SortState.setMinFour(on);
                toast(activity, on ? "4★+: new results will hide products rated below 4"
                                   : "4★+: off");
                scheduleCollapse.run();
                refresh.run();
            }
        });
        ads.root.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                boolean on = !SortState.hideAds();
                SortState.setAds(on);
                toast(activity, on ? "Ads: new results will load without ads"
                                   : "Ads: shown again");
                scheduleCollapse.run();
                refresh.run();
            }
        });
        activeFilter.root.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hideMenu.run();
                FilterPanel.show(activity, refresh);
            }
        });
        ranked.root.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hideMenu.run();
                RankedPanel.show(activity);
            }
        });
        saved.root.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hideMenu.run();
                RankedPanel.showSaved(activity);
            }
        });
        askAiBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hideMenu.run();
                RankedPanel.showAi(activity);
            }
        });
        gearBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                hideMenu.run();
                SettingsSheet.show(activity, refresh);
            }
        });

        final Runnable toggleMenu = new Runnable() {
            @Override public void run() {
                boolean open = menu.getVisibility() != View.VISIBLE;
                if (open) {
                    menu.setVisibility(View.VISIBLE);
                    if (menuBack[0] != null) menuBack[0].run();
                    position(activity, root, fab, menu, true);
                    scheduleCollapse.run();
                } else {
                    hideMenu.run();
                }
            }
        };

        // Support TalkBack / accessibility activation.
        fab.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (ProductPage.current() != null) {
                    hideMenu.run();
                    PriceHistory.open(activity, ProductPage.current());
                } else {
                    toggleMenu.run();
                }
            }
        });

        // Tap toggles menu (or opens Price History on a PDP); hold on PDP opens menu; drag moves FAB.
        final int slop = ViewConfiguration.get(activity).getScaledTouchSlop();
        final long longPressMs = ViewConfiguration.getLongPressTimeout();
        fab.setOnTouchListener(new View.OnTouchListener() {
            private float downX, downY, startTx, startTy;
            private int pointerId = MotionEvent.INVALID_POINTER_ID;
            private boolean longPressed;
            private final Runnable onHold = new Runnable() {
                @Override public void run() {
                    if (!fab.dragging && ProductPage.current() != null) {
                        longPressed = true;
                        fab.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                        hideMenu.run();
                        PdpToolsSheet.show(activity, ProductPage.current(), null, null, null);
                    }
                }
            };

            @Override public boolean onTouch(View v, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        pointerId = e.getPointerId(0);
                        downX = e.getRawX();
                        downY = e.getRawY();
                        startTx = fab.getTranslationX();
                        startTy = fab.getTranslationY();
                        fab.dragging = false;
                        longPressed = false;
                        fab.removeCallbacks(onHold);
                        if (ProductPage.current() != null) fab.postDelayed(onHold, longPressMs);
                        return true;
                    case MotionEvent.ACTION_MOVE: {
                        int idx = e.findPointerIndex(pointerId);
                        if (idx < 0) return true;
                        float dx = e.getRawX() - downX, dy = e.getRawY() - downY;
                        if (!fab.dragging && Math.hypot(dx, dy) > slop) {
                            fab.dragging = true;
                            fab.removeCallbacks(onHold);
                            hideMenu.run();
                        }
                        if (fab.dragging) {
                            float[] clamped = clamp(root, fab, startTx + dx, startTy + dy);
                            fab.setTranslationX(clamped[0]);
                            fab.setTranslationY(clamped[1]);
                        }
                        return true;
                    }
                    case MotionEvent.ACTION_UP:
                        fab.removeCallbacks(onHold);
                        pointerId = MotionEvent.INVALID_POINTER_ID;
                        if (fab.dragging) {
                            fab.dragging = false;
                            savePosition(root, fab);
                        } else if (!longPressed) {
                            fab.performClick();
                        }
                        return true;
                    case MotionEvent.ACTION_CANCEL:
                        fab.removeCallbacks(onHold);
                        pointerId = MotionEvent.INVALID_POINTER_ID;
                        if (fab.dragging) {
                            fab.dragging = false;
                            position(activity, root, fab, menu, menu.getVisibility() == View.VISIBLE);
                        }
                        return true;
                    default:
                        return true;
                }
            }
        });

        root.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                if (!fab.dragging && (r - l != or - ol || b - t != ob - ot)) {
                    position(activity, root, fab, menu, menu.getVisibility() == View.VISIBLE);
                }
            }
        });

        watchWindow(activity, fab, menu, hideMenu, refresh);

        int size = dp(activity, FAB_DP);
        root.addView(fab, new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.START));
        root.addView(menu, new FrameLayout.LayoutParams(
            dp(activity, 208), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START));
        fab.setElevation(dp(activity, 6));
        fab.post(refresh);
    }

    /**
     * Wraps the activity window's callback once to:
     * 1) dismiss the open menu on outside taps or Back, and
     * 2) clear product mode when Back is pressed.
     */
    private static void watchWindow(Activity activity, final View fab, final View menu,
                                    final Runnable hideMenu, final Runnable refresh) {
        try {
            final Window window = activity.getWindow();
            if (window == null || Boolean.TRUE.equals(sWrappedWindows.get(window))) return;
            final Window.Callback original = window.getCallback();
            if (original == null) return;
            sWrappedWindows.put(window, Boolean.TRUE);
            window.setCallback((Window.Callback) java.lang.reflect.Proxy.newProxyInstance(
                original.getClass().getClassLoader(), new Class<?>[]{Window.Callback.class},
                new java.lang.reflect.InvocationHandler() {
                    @Override public Object invoke(Object proxy, java.lang.reflect.Method method, Object[] args)
                            throws Throwable {
                        String name = method.getName();
                        if ("dispatchTouchEvent".equals(name) && args != null && args.length == 1
                                && args[0] instanceof MotionEvent) {
                            MotionEvent ev = (MotionEvent) args[0];
                            if (ev.getActionMasked() == MotionEvent.ACTION_DOWN
                                    && menu.getVisibility() == View.VISIBLE
                                    && !hit(menu, ev) && !hit(fab, ev)) {
                                hideMenu.run();
                            }
                        } else if ("dispatchKeyEvent".equals(name) && args != null && args.length == 1
                                && args[0] instanceof android.view.KeyEvent) {
                            android.view.KeyEvent key = (android.view.KeyEvent) args[0];
                            if (key.getKeyCode() == android.view.KeyEvent.KEYCODE_BACK
                                    && !key.isCanceled() && key.getRepeatCount() == 0) {
                                int action = key.getAction();
                                if (menu.getVisibility() == View.VISIBLE
                                        && (action == android.view.KeyEvent.ACTION_DOWN
                                            || action == android.view.KeyEvent.ACTION_UP)) {
                                    if (action == android.view.KeyEvent.ACTION_UP) hideMenu.run();
                                    return Boolean.TRUE;
                                }
                                if (ListingReturn.armed(activity)
                                        && (action == android.view.KeyEvent.ACTION_DOWN
                                            || action == android.view.KeyEvent.ACTION_UP)) {
                                    // Opened from the Ranked sheet: the app's stack was reset, so
                                    // Back would skip the search. Re-open it instead.
                                    if (action == android.view.KeyEvent.ACTION_UP) {
                                        if (ListingReturn.returnToListing(activity)) {
                                            ProductPage.clear();
                                            fab.post(refresh);
                                        } else {
                                            activity.onBackPressed();
                                        }
                                    }
                                    return Boolean.TRUE;
                                }
                                if (action == android.view.KeyEvent.ACTION_UP && ProductPage.current() != null) {
                                    ProductPage.clear();
                                    fab.post(refresh);
                                }
                            }
                        }
                        try {
                            return method.invoke(original, args);
                        } catch (java.lang.reflect.InvocationTargetException e) {
                            throw e.getCause() != null ? e.getCause() : e;
                        }
                    }
                }));
        } catch (Throwable ignored) {
            // without it, product mode simply lasts until the next page request
        }
    }

    /** Registers/unregisters an API 33+ OnBackInvokedCallback while the popup menu is open. */
    private static void setupMenuBackCallback(Activity activity, View fab, final Runnable hideMenu,
                                              final Runnable[] menuBack) {
        if (Build.VERSION.SDK_INT < 33) return;
        try {
            final Object dispatcher = activity.getClass().getMethod("getOnBackInvokedDispatcher").invoke(activity);
            if (dispatcher == null) return;
            final Class<?> cbClass = Class.forName("android.window.OnBackInvokedCallback");
            final java.lang.reflect.Method reg = dispatcher.getClass()
                .getMethod("registerOnBackInvokedCallback", int.class, cbClass);
            final java.lang.reflect.Method unreg = dispatcher.getClass()
                .getMethod("unregisterOnBackInvokedCallback", cbClass);
            final Object cb = java.lang.reflect.Proxy.newProxyInstance(
                cbClass.getClassLoader(), new Class<?>[]{cbClass},
                new java.lang.reflect.InvocationHandler() {
                    @Override public Object invoke(Object proxy, java.lang.reflect.Method m, Object[] args) {
                        if ("onBackInvoked".equals(m.getName())) hideMenu.run();
                        return null;
                    }
                });
            final boolean[] registered = {false};
            menuBack[0] = new Runnable() {
                @Override public void run() {
                    if (registered[0]) return;
                    try {
                        reg.invoke(dispatcher, 1000000 /* PRIORITY_OVERLAY */, cb);
                        registered[0] = true;
                    } catch (Throwable ignored) {}
                }
            };
            menuBack[1] = new Runnable() {
                @Override public void run() {
                    if (!registered[0]) return;
                    registered[0] = false;
                    try {
                        unreg.invoke(dispatcher, cb);
                    } catch (Throwable ignored) {}
                }
            };
            fab.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {}
                @Override public void onViewDetachedFromWindow(View v) { menuBack[1].run(); }
            });
        } catch (Throwable ignored) {}
    }

    private static boolean hit(View v, MotionEvent ev) {
        int[] loc = new int[2];
        v.getLocationOnScreen(loc);
        float x = ev.getRawX(), y = ev.getRawY();
        return x >= loc[0] && x <= loc[0] + v.getWidth()
            && y >= loc[1] && y <= loc[1] + v.getHeight();
    }

    /** Returns {left, top, right, bottom} safe insets inside {@code root}. */
    private static int[] safeInsets(ViewGroup root) {
        int l = 0, t = 0, r = 0, b = 0;
        WindowInsets wi = root.getRootWindowInsets();
        if (wi != null) {
            l = Math.max(0, wi.getSystemWindowInsetLeft());
            t = Math.max(0, wi.getSystemWindowInsetTop());
            r = Math.max(0, wi.getSystemWindowInsetRight());
            b = Math.max(0, wi.getSystemWindowInsetBottom());
            if (Build.VERSION.SDK_INT >= 28) {
                DisplayCutout cutout = wi.getDisplayCutout();
                if (cutout != null) {
                    l = Math.max(l, cutout.getSafeInsetLeft());
                    t = Math.max(t, cutout.getSafeInsetTop());
                    r = Math.max(r, cutout.getSafeInsetRight());
                    b = Math.max(b, cutout.getSafeInsetBottom());
                }
            }
        }
        return new int[]{l, t, r, b};
    }

    /** Where the button goes by default: bottom-right corner, above the app's bottom bar. */
    private static float[] defaultPosition(Activity activity, ViewGroup root, View fab, int[] ins) {
        float x = root.getWidth() - ins[2] - fab.getLayoutParams().width - dp(activity, EDGE_DP);
        float y = root.getHeight() - ins[3] - fab.getLayoutParams().height - dp(activity, 72);
        return new float[]{x, y};
    }

    private static float[] clamp(ViewGroup root, View fab, float x, float y) {
        int[] ins = safeInsets(root);
        int w = fab.getLayoutParams().width, h = fab.getLayoutParams().height;
        float minX = ins[0], minY = ins[1];
        float maxX = Math.max(minX, root.getWidth() - ins[2] - w);
        float maxY = Math.max(minY, root.getHeight() - ins[3] - h);
        return new float[]{Math.max(minX, Math.min(maxX, x)), Math.max(minY, Math.min(maxY, y))};
    }

    private static void savePosition(ViewGroup root, View fab) {
        int[] ins = safeInsets(root);
        int w = fab.getLayoutParams().width, h = fab.getLayoutParams().height;
        float freeX = Math.max(1, root.getWidth() - ins[0] - ins[2] - w);
        float freeY = Math.max(1, root.getHeight() - ins[1] - ins[3] - h);
        SortState.setFabPosition((fab.getTranslationX() - ins[0]) / freeX,
            (fab.getTranslationY() - ins[1]) / freeY);
    }

    /** Puts the button at its saved place and the menu next to it, on the side with room. */
    private static void position(Activity activity, ViewGroup root, View fab, View menu, boolean withMenu) {
        if (root.getWidth() == 0 || root.getHeight() == 0) return;
        int[] ins = safeInsets(root);
        int w = fab.getLayoutParams().width, h = fab.getLayoutParams().height;
        float[] saved = SortState.fabPosition();
        float x, y;
        if (saved[0] >= 0 && saved[1] >= 0) {
            float freeX = Math.max(1, root.getWidth() - ins[0] - ins[2] - w);
            float freeY = Math.max(1, root.getHeight() - ins[1] - ins[3] - h);
            x = ins[0] + saved[0] * freeX;
            y = ins[1] + saved[1] * freeY;
        } else {
            float[] def = defaultPosition(activity, root, fab, ins);
            x = def[0];
            y = def[1];
        }
        float[] c = clamp(root, fab, x, y);
        fab.setTranslationX(c[0]);
        fab.setTranslationY(c[1]);
        if (!withMenu) return;
        int maxMw = Math.max(dp(activity, 160), root.getWidth() - ins[0] - ins[2] - dp(activity, 16));
        int targetMw = Math.min(maxMw, dp(activity, 208));
        menu.measure(View.MeasureSpec.makeMeasureSpec(targetMw, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(root.getHeight(), View.MeasureSpec.AT_MOST));
        int mw = menu.getMeasuredWidth(), mh = menu.getMeasuredHeight(), gap = dp(activity, 8);
        boolean fabOnRight = c[0] + w / 2f > root.getWidth() / 2f;
        boolean fabLow = c[1] + h / 2f > root.getHeight() / 2f;
        float mx = fabOnRight ? c[0] + w - mw : c[0];
        float my = fabLow ? c[1] - mh - gap : c[1] + h + gap;
        float minMx = ins[0] + gap, minMy = ins[1] + gap;
        float maxMx = Math.max(minMx, root.getWidth() - ins[2] - mw - gap);
        float maxMy = Math.max(minMy, root.getHeight() - ins[3] - mh - gap);
        menu.setTranslationX(Math.max(minMx, Math.min(maxMx, mx)));
        menu.setTranslationY(Math.max(minMy, Math.min(maxMy, my)));
    }

    private static final class CompactRow {
        final LinearLayout root;
        final TextView title;
        final TextView pill;

        CompactRow(LinearLayout root, TextView title, TextView pill) {
            this.root = root;
            this.title = title;
            this.pill = pill;
        }
    }

    private static LinearLayout.LayoutParams rowGapLp(Activity activity) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(activity, 2);
        return lp;
    }

    private static CompactRow compactRow(Activity activity, OverlayTheme theme, String label) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(activity, 40));
        row.setPadding(dp(activity, 10), dp(activity, 6), dp(activity, 10), dp(activity, 6));
        row.setClickable(true);

        TextView title = new TextView(activity);
        title.setText(label);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        title.setSingleLine(true);
        row.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView pill = new TextView(activity);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        pill.setSingleLine(true);
        pill.setPadding(dp(activity, 8), dp(activity, 2), dp(activity, 8), dp(activity, 2));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.leftMargin = dp(activity, 8);
        row.addView(pill, plp);
        return new CompactRow(row, title, pill);
    }

    private static void paintCompactRow(Activity activity, OverlayTheme theme, CompactRow r,
                                        boolean on, String pillText) {
        int tint = (theme.accent & 0x00FFFFFF) | 0x18000000;
        r.root.setBackground(on ? OverlayTheme.round(dp(activity, 10), tint) : null);
        r.title.setTextColor(on ? theme.accent : theme.onSurface);
        r.title.setTypeface(null, on ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        if (pillText == null) {
            r.pill.setVisibility(View.GONE);
        } else {
            r.pill.setVisibility(View.VISIBLE);
            r.pill.setText(pillText);
            r.pill.setBackground(OverlayTheme.round(dp(activity, 99), on ? theme.accent : theme.chip));
            r.pill.setTextColor(on ? theme.onAccent : theme.subtle);
            r.pill.setTypeface(null, on ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        }
    }

    private static final class CompactBox {
        final LinearLayout root;
        final TextView count;

        CompactBox(LinearLayout root, TextView count) {
            this.root = root;
            this.count = count;
        }
    }

    private static CompactBox compactBox(Activity activity, OverlayTheme theme, String label) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER);
        box.setMinimumHeight(dp(activity, 40));
        box.setPadding(dp(activity, 10), dp(activity, 9), dp(activity, 10), dp(activity, 9));
        GradientDrawable bg = OverlayTheme.round(dp(activity, 9), theme.chip);
        bg.setStroke(Math.max(1, dp(activity, 1)), theme.stroke);
        box.setBackground(bg);
        box.setClickable(true);

        TextView title = new TextView(activity);
        title.setText(label);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setTextColor(theme.onSurface);
        title.setSingleLine(true);
        box.addView(title);

        TextView count = new TextView(activity);
        count.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        count.setTypeface(null, android.graphics.Typeface.BOLD);
        count.setTextColor(theme.subtle);
        count.setSingleLine(true);
        count.setPadding(dp(activity, 5), dp(activity, 1), dp(activity, 5), dp(activity, 1));
        int badgeBg = theme.dark ? 0x1FFFFFFF : 0x12000000;
        count.setBackground(OverlayTheme.round(dp(activity, 99), badgeBg));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = dp(activity, 5);
        box.addView(count, clp);
        return new CompactBox(box, count);
    }

    private static void paintCompactBox(CompactBox box, String countText) {
        box.count.setText(countText);
    }

    /** The round button: three shrinking bars (a sort glyph) or a trend line on product pages. */
    private static final class Fab extends View {
        private final OverlayTheme theme;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean product;
        private boolean filterActive;
        boolean dragging;
        boolean paused;
        Runnable refreshTask;
        private final TrendIcon trend;

        Fab(Activity activity, OverlayTheme theme) {
            super(activity);
            this.theme = theme;
            this.trend = new TrendIcon(theme.accent);
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(theme.surface);
            // A visible ring in the brand colour: a white button on a white page would vanish.
            bg.setStroke(dp(activity, 2), theme.accent);
            setBackground(bg);
            setClickable(true);
        }

        void pause() {
            paused = true;
            if (refreshTask != null) removeCallbacks(refreshTask);
        }

        void resume() {
            paused = false;
            if (refreshTask != null) {
                removeCallbacks(refreshTask);
                post(refreshTask);
            }
        }

        /** On a product page the button is the price-history trend line instead of the sort glyph. */
        void setProduct(boolean on) {
            if (on != product) {
                product = on;
                setContentDescription(on ? "Price history" : "Sort and filter");
                invalidate();
            }
        }

        void setFilterActive(boolean on) {
            if (on != filterActive) {
                filterActive = on;
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float u = getResources().getDisplayMetrics().density;
            if (product) {
                int size = (int) (24 * u);
                int l = (getWidth() - size) / 2, t = (getHeight() - size) / 2;
                trend.setBounds(l, t, l + size, t + size);
                trend.draw(canvas);
                return;
            }
            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            paint.setColor(theme.accent);
            float[] widths = {18 * u, 13 * u, 8 * u};
            float barH = 2.5f * u, gap = 4.5f * u;
            float top = cy - (3 * barH + 2 * gap) / 2f;
            for (int i = 0; i < 3; i++) {
                float l = cx - 9 * u, t = top + i * (barH + gap);
                canvas.drawRoundRect(new RectF(l, t, l + widths[i], t + barH), barH, barH, paint);
            }
            if (filterActive) {
                paint.setColor(theme.surface);
                canvas.drawCircle(cx + 12.5f * u, cy - 11.5f * u, 6f * u, paint);
                paint.setColor(theme.accent);
                canvas.drawCircle(cx + 12.5f * u, cy - 11.5f * u, 4.2f * u, paint);
            }
        }
    }
}
