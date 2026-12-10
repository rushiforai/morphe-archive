package app.bin0culars.extension.reddit;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;

public final class GlassSearch {

    static final float BUTTON_GAP_DP = 10f;
    static final float CIRCLE_EXTRA_DP = 8f;
    private static final String TAG = "bin0culars";
    private static final String BOTTOM_NAV_SCREEN = "com.reddit.launch.bottomnav.BottomNavScreen";
    private static final String BOTTOM_SHEET_SCREEN = "com.reddit.screen.ComposeBottomSheetScreen";
    private static final String BUTTON_TAG = "bin0culars_glass_search_button";
    private static final String FADE_TAG = "bin0culars_glass_status_fade";

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Set<Object> OVERLAY_SCREENS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    // Weak keys so a missed detach can't hide the button forever.
    private static final Set<Object> OPEN_SHEETS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    // Weak keys and per-view tracking so another activity detaching can't hide this window's button.
    private static final Set<View> BOTTOM_NAV_VIEWS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    // Weak keys and per-screen order because transitions build both screens and the closing one can be last.
    private static final Map<Object, ScreenState> SCREEN_STATES =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static final Function0<Object> NO_OP_CLICK =
            new Function0<Object>() {
                @Override
                public Object invoke() {
                    return null;
                }
            };

    private static final Function1<Object, Object> CIRCLE_DRAW =
            new Function1<Object, Object>() {
                @Override
                public Object invoke(Object scope) {
                    try {
                        if (isSettingEnabled()) {
                            drawCircle(scope);
                        }
                    } catch (Throwable ignored) {
                    } finally {
                        try {
                            GlassNavPatch.drawContent(scope);
                        } catch (Throwable ignored) {
                        }
                    }
                    return null;
                }
            };

    private static final AtomicBoolean UPDATE_PENDING = new AtomicBoolean(false);
    private static final Runnable UPDATE_RUNNABLE = () -> {
        UPDATE_PENDING.set(false);
        updateButtonState();
    };

    private static volatile Function0<?> searchAction;
    private static volatile WeakReference<Activity> activityRef;
    private static volatile WeakReference<GlassSearchButton> buttonRef;
    private static volatile WeakReference<GlassStatusFade> fadeRef;
    private static volatile boolean hooksApplied;
    private static volatile boolean showBottomNav = true;
    private static long stateOrder;
    private static volatile Object composingScreen;
    private static volatile float lastSlideDownPx;
    private static volatile boolean barAutoHidden;
    private static volatile float lastCircleDiameterPx;
    private static int lastButtonVisibility = View.GONE;

    private static final class ScreenState {
        final boolean showBottomNav;
        long order;
        boolean attached = true;

        ScreenState(boolean showBottomNav, long order) {
            this.showBottomNav = showBottomNav;
            this.order = order;
        }
    }

    private GlassSearch() {}

    static boolean isSettingEnabled() {
        try {
            return BinocularsMods.isEnabled("glass_navigation")
                    && BinocularsMods.isEnabled("glass_navigation_search");
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean isSearchInBar() {
        return NavigationBarEditorPatch.isSearchTabInBar();
    }

    static boolean isButtonOnLeft() {
        try {
            return "left".equals(BinocularsMods.getChoice("glass_navigation_search_side"));
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean isTablet(Context context) {
        try {
            if (GlassNavPatch.railInUse) {
                return true;
            }
            Context ctx = context != null ? context : GlassNavPatch.getApplicationContext();
            Resources res = ctx != null ? ctx.getResources() : Resources.getSystem();
            return res.getConfiguration().screenWidthDp >= 600;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static Function0<?> getSearchAction() {
        return searchAction;
    }

    static Activity getActivity() {
        WeakReference<Activity> ref = activityRef;
        return ref != null ? ref.get() : null;
    }

    static float getCircleDiameterPx() {
        return lastCircleDiameterPx;
    }

    static int tabletButtonClearancePx() {
        GlassSearchButton button = buttonRef != null ? buttonRef.get() : null;
        if (button == null || !isTablet(button.getContext()) || button.getVisibility() == View.GONE) {
            return 0;
        }
        if (!(button.getLayoutParams() instanceof FrameLayout.LayoutParams)) {
            return 0;
        }
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) button.getLayoutParams();
        return lp.bottomMargin + lp.height;
    }

    static boolean isSearchButtonActive() {
        return isSettingEnabled() && hooksApplied;
    }

    public static void setTabsHooksApplied() {
        try {
            GlassTopTabs.setHooksApplied();
        } catch (Throwable ignored) {
        }
    }

    public static Function2<?, ?, ?> wrapBelow(Function2<?, ?, ?> original) {
        try {
            return GlassTopTabs.wrapBelow(original);
        } catch (Throwable ignored) {
            return original;
        }
    }

    public static void inlineTabs(Object composer) {
        try {
            GlassTopTabs.inlineTabs(composer);
        } catch (Throwable ignored) {
        }
    }

    public static Object tabsModifier(Object modifier) {
        try {
            return GlassTopTabs.tabsModifier(modifier);
        } catch (Throwable ignored) {
            return modifier;
        }
    }

    public static float headerTabsHeight(float original) {
        try {
            return GlassTopTabs.headerTabsHeight(original);
        } catch (Throwable ignored) {
            return original;
        }
    }

    public static float tabBarHeight(float original) {
        try {
            return GlassTopTabs.tabBarHeight(original);
        } catch (Throwable ignored) {
            return original;
        }
    }

    public static void setHomePager(Object pager) {
        try {
            GlassTopTabs.setHomePager(pager);
        } catch (Throwable ignored) {
        }
    }

    public static Object tabIndicatorModifier(Object modifier) {
        try {
            return GlassTopTabs.tabIndicatorModifier(modifier);
        } catch (Throwable ignored) {
            return modifier;
        }
    }

    public static boolean tabsEvenly(boolean original) {
        try {
            return GlassTopTabs.tabsEvenly(original);
        } catch (Throwable ignored) {
            return original;
        }
    }

    public static float tabsRowPadding(float original) {
        try {
            return GlassTopTabs.isTabsActive() ? 2f : original;
        } catch (Throwable ignored) {
            return original;
        }
    }

    public static long tabLabelFontSize() {
        try {
            return GlassTabLabel.tabLabelFontSize();
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    public static long tabLabelLineHeight() {
        try {
            return GlassTabLabel.tabLabelLineHeight();
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    public static int tabLabelMask(int original) {
        try {
            return GlassTabLabel.tabLabelMask(original);
        } catch (Throwable ignored) {
            return original;
        }
    }

    public static Object tabItemModifier(Object modifier) {
        try {
            return GlassTabLabel.tabItemModifier(modifier);
        } catch (Throwable ignored) {
            return modifier;
        }
    }

    public static float tabItemTopPadding(float original) {
        try {
            return GlassTabLabel.tabItemTopPadding(original);
        } catch (Throwable ignored) {
            return original;
        }
    }

    public static void setHooksApplied() {
        try {
            if (hooksApplied) {
                return;
            }
            hooksApplied = true;
            if (buttonRef == null || buttonRef.get() == null) {
                MAIN_HANDLER.post(() -> {
                    Activity activity = activityRef != null ? activityRef.get() : null;
                    if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                        onActivityResumed(activity);
                    }
                });
            }
        } catch (Throwable ignored) {
        }
    }

    static float buttonDiameterDp() {
        float density = GlassNavPatch.getDensity();
        return density > 0f ? GlassNavPatch.capsuleHeightPx() / density : 60f;
    }

    public static void setSearchAction(Function0<?> action) {
        try {
            searchAction = action;
            postUpdateButtonState();
        } catch (Throwable ignored) {
        }
    }

    public static Object searchFieldModifier(Object modifier) {
        try {
            if (!isSettingEnabled()) {
                return modifier;
            }
            return graphicsLayer(modifier, 0f, 0f, 0f, 0f, 0f, null, false, 2, 0x6fffb);
        } catch (Throwable ignored) {
            return modifier;
        }
    }

    public static Function0<?> searchFieldClick(Function0<?> original) {
        try {
            if (!isSettingEnabled()) {
                return original;
            }
            return NO_OP_CLICK;
        } catch (Throwable ignored) {
            return original;
        }
    }

    public static Object circleModifier(Object modifier) {
        try {
            if (!isSettingEnabled()) {
                return modifier;
            }
            GlassSearchButton button = buttonRef != null ? buttonRef.get() : null;
            if (button != null && Looper.myLooper() == Looper.getMainLooper()) {
                button.invalidate();
            }
            return GlassBlur.drawWithContent(modifier, CIRCLE_DRAW);
        } catch (Throwable ignored) {
            return modifier;
        }
    }

    public static void onFeedAtTop(boolean atTop) {
        try {
            GlassTopBarState.onFeedAtTop(atTop);
        } catch (Throwable ignored) {
        }
    }

    public static void registerFeed(Object listState, Object feedState) {
        try {
            GlassTopBarState.registerFeed(listState, feedState);
        } catch (Throwable ignored) {
        }
    }

    public static void registerFeedSwapped(Object feedState, Object listState) {
        try {
            GlassTopBarState.registerFeed(listState, feedState);
        } catch (Throwable ignored) {
        }
    }

    public static long topBarColor(long original) {
        try {
            if (!isSettingEnabled()) {
                return original;
            }
            long pageColor = GlassNavPatch.lastPageColor;
            if (pageColor == 0L) {
                return original;
            }
            return GlassTopBarState.isFeedAtTop()
                    ? (pageColor | 0xFF00000000000000L)
                    : (pageColor & 0x00FFFFFFFFFFFFFFL);
        } catch (Throwable ignored) {
            return original;
        }
    }

    public static void setComposingScreen(Object screen) {
        try {
            composingScreen = screen;
        } catch (Throwable ignored) {
        }
    }

    public static void onShowBottomNav(boolean show) {
        try {
            Object screen = composingScreen;
            composingScreen = null;
            if (screen != null) {
                synchronized (SCREEN_STATES) {
                    SCREEN_STATES.put(screen, new ScreenState(show, ++stateOrder));
                }
            }
            applyShowBottomNav(show);
        } catch (Throwable ignored) {
        }
    }

    private static void applyShowBottomNav(boolean show) {
        if (showBottomNav != show) {
            showBottomNav = show;
            updateButtonState();
        }
    }

    private static boolean isBottomSheet(Object screen) {
        if (screen == null) {
            return false;
        }
        if (PostSidePanelPatch.isSheetScreen(screen)) {
            return true;
        }
        for (Class<?> cls = screen.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            if (BOTTOM_SHEET_SCREEN.equals(cls.getName())) {
                return true;
            }
        }
        return false;
    }

    public static void onScreenAttached(Object screen, View view) {
        try {
            if (screen == null) {
                return;
            }
            if (isBottomSheet(screen)) {
                OPEN_SHEETS.add(screen);
            } else if (BOTTOM_NAV_SCREEN.equals(screen.getClass().getName())) {
                if (view != null) {
                    BOTTOM_NAV_VIEWS.add(view);
                }
                OVERLAY_SCREENS.clear();
            } else if (view != null) {
                synchronized (BOTTOM_NAV_VIEWS) {
                    for (View bottomView : BOTTOM_NAV_VIEWS) {
                        if (bottomView != view
                                && bottomView.getParent() != null
                                && view.getParent() == bottomView.getParent()) {
                            OVERLAY_SCREENS.add(screen);
                            break;
                        }
                    }
                }
            }
            synchronized (SCREEN_STATES) {
                ScreenState state = SCREEN_STATES.get(screen);
                if (state != null) {
                    state.attached = true;
                    state.order = ++stateOrder;
                    showBottomNav = state.showBottomNav;
                }
            }
            updateButtonState();
        } catch (Throwable ignored) {
        }
    }

    public static void onScreenDetached(Object screen, View view) {
        try {
            if (screen == null) {
                return;
            }
            OPEN_SHEETS.remove(screen);
            if (BOTTOM_NAV_SCREEN.equals(screen.getClass().getName())) {
                if (view != null) {
                    BOTTOM_NAV_VIEWS.remove(view);
                }
            } else {
                OVERLAY_SCREENS.remove(screen);
            }
            synchronized (SCREEN_STATES) {
                ScreenState state = SCREEN_STATES.get(screen);
                if (state != null) {
                    state.attached = false;
                    ScreenState latest = null;
                    for (ScreenState candidate : SCREEN_STATES.values()) {
                        if (candidate.attached && (latest == null || candidate.order > latest.order)) {
                            latest = candidate;
                        }
                    }
                    if (latest != null) {
                        showBottomNav = latest.showBottomNav;
                    }
                }
            }
            updateButtonState();
        } catch (Throwable ignored) {
        }
    }

    static void onBarSlide(float slideDownPx, boolean hidden) {
        try {
            lastSlideDownPx = slideDownPx;
            barAutoHidden = hidden;
            updateButtonState();
        } catch (Throwable ignored) {
        }
    }

    static void onActivityResumed(Activity activity) {
        try {
            if (activity == null) {
                return;
            }
            activityRef = new WeakReference<>(activity);
            View contentView = activity.findViewById(android.R.id.content);
            if (!(contentView instanceof FrameLayout)) {
                return;
            }
            FrameLayout content = (FrameLayout) contentView;
            View existing = content.findViewWithTag(BUTTON_TAG);
            GlassSearchButton button = existing instanceof GlassSearchButton ? (GlassSearchButton) existing : null;
            View existingFade = content.findViewWithTag(FADE_TAG);
            GlassStatusFade fade = existingFade instanceof GlassStatusFade ? (GlassStatusFade) existingFade : null;

            if (!isSearchButtonActive()) {
                if (button != null) {
                    button.setVisibility(View.GONE);
                }
                if (fade != null) {
                    fade.setVisibility(View.GONE);
                }
                return;
            }

            if (fade == null) {
                fade = new GlassStatusFade(activity);
                fade.setTag(FADE_TAG);
                fade.setVisibility(View.GONE);
                FrameLayout.LayoutParams fadeLp = new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, 0, Gravity.TOP);
                content.addView(fade, fadeLp);
            }

            if (button == null) {
                button = new GlassSearchButton(activity);
                button.setTag(BUTTON_TAG);
                button.setVisibility(View.GONE);
                int diameter = Math.round(GlassNavPatch.capsuleHeightPx());
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        diameter, diameter, Gravity.BOTTOM | Gravity.END);
                content.addView(button, lp);
                final GlassSearchButton added = button;
                final GlassStatusFade addedFade = fade;
                content.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                    if (r - l != or - ol || b - t != ob - ot) {
                        added.updateLayoutParams();
                        addedFade.updateLayoutParams();
                        updateButtonState();
                    }
                });
            }

            fadeRef = new WeakReference<>(fade);
            fade.updateLayoutParams();
            buttonRef = new WeakReference<>(button);
            button.updateLayoutParams();
            updateButtonState();
        } catch (Throwable ignored) {
        }
    }

    static void onConfigurationChanged() {
        try {
            GlassSearchButton button = buttonRef != null ? buttonRef.get() : null;
            if (button != null) {
                button.updateLayoutParams();
            }
            GlassStatusFade fade = fadeRef != null ? fadeRef.get() : null;
            if (fade != null) {
                fade.updateLayoutParams();
            }
            updateButtonState();
        } catch (Throwable ignored) {
        }
    }

    static void invokeSearchAction() {
        try {
            Function0<?> action = getSearchAction();
            if (action != null) {
                action.invoke();
            } else {
                openSearchScreen();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void openSearchScreen() {
        Activity activity = getActivity();
        Context context = activity != null ? activity : GlassNavPatch.getApplicationContext();
        if (context == null) {
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("reddit://reddit/search"));
            intent.setPackage(context.getPackageName());
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            Log.e(TAG, "Search screen not found", ex);
        }
    }

    private static void postUpdateButtonState() {
        if (UPDATE_PENDING.compareAndSet(false, true)) {
            MAIN_HANDLER.post(UPDATE_RUNNABLE);
        }
    }

    private static void updateButtonState() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            postUpdateButtonState();
            return;
        }
        try {
            GlassSearchButton button = buttonRef != null ? buttonRef.get() : null;
            GlassStatusFade fade = fadeRef != null ? fadeRef.get() : null;
            if (button == null && fade == null) {
                return;
            }
            View windowView = button != null ? button : fade;
            boolean showFade = isSearchButtonActive()
                    && hasBottomNavInWindow(windowView)
                    && showBottomNav
                    && OVERLAY_SCREENS.isEmpty();
            boolean shouldShow = showFade && !isSearchInBar();
            if (!showFade) {
                if (button != null && button.getVisibility() != View.GONE) {
                    button.setVisibility(View.GONE);
                }
                if (fade != null && fade.getVisibility() != View.GONE) {
                    fade.setVisibility(View.GONE);
                }
                notifyButtonVisibilityChanged(button);
                return;
            }
            if (fade != null) {
                if (fade.getVisibility() != View.VISIBLE) {
                    fade.setVisibility(View.VISIBLE);
                }
                fade.updateLayoutParams();
                fade.invalidate();
            }
            if (button != null) {
                if (!shouldShow) {
                    if (button.getVisibility() != View.GONE) {
                        button.setVisibility(View.GONE);
                    }
                } else {
                    button.setTranslationY(lastSlideDownPx);
                    if (barAutoHidden || !OPEN_SHEETS.isEmpty()) {
                        if (button.getVisibility() != View.INVISIBLE) {
                            button.setVisibility(View.INVISIBLE);
                        }
                    } else {
                        if (button.getVisibility() != View.VISIBLE) {
                            button.setVisibility(View.VISIBLE);
                        }
                        button.updateLayoutParams();
                        button.invalidate();
                    }
                }
            }
            notifyButtonVisibilityChanged(button);
        } catch (Throwable ignored) {
        }
    }

    private static boolean hasBottomNavInWindow(View windowView) {
        if (windowView == null) {
            return false;
        }
        View rootView = windowView.getRootView();
        synchronized (BOTTOM_NAV_VIEWS) {
            for (View bottomView : BOTTOM_NAV_VIEWS) {
                if (bottomView.isAttachedToWindow() && bottomView.getRootView() == rootView) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void notifyButtonVisibilityChanged(GlassSearchButton button) {
        if (button != null && isTablet(button.getContext())) {
            int visibility = button.getVisibility();
            if (visibility != lastButtonVisibility) {
                lastButtonVisibility = visibility;
                FeedAutoScrollPatch.onSearchButtonChanged();
            }
        }
    }

    private static void drawCircle(Object scope) {
        long size = GlassNavPatch.drawScopeSize(scope);
        float width = Float.intBitsToFloat((int) (size >>> 32));
        float height = Float.intBitsToFloat((int) size);
        if (width <= 0f || height <= 0f) {
            return;
        }
        float density = GlassNavPatch.getDensity();
        float extra = CIRCLE_EXTRA_DP * density;
        float rectWidth;
        float rectHeight;
        if (width > height) {
            rectWidth = width + extra;
            rectHeight = height + extra;
        } else {
            float diameter = Math.max(width, height) + extra;
            rectWidth = diameter;
            rectHeight = diameter;
        }
        if (Math.abs(width - height) <= 2f) {
            lastCircleDiameterPx = rectHeight;
        }
        float left = (width - rectWidth) / 2f;
        float top = (height - rectHeight) / 2f;
        float radius = rectHeight / 2f;
        drawGlassCapsule(scope, left, top, rectWidth, rectHeight, radius);
    }

    static void drawGlassCapsule(Object scope, float left, float top, float width, float height, float radius) {
        long topLeft = packFloats(left, top);
        long rectSize = packFloats(width, height);
        long cornerRadius = packFloats(radius, radius);
        long color = GlassNavPatch.getCapsuleColor();
        GlassStyle.drawShadow(scope, left, top, width, height, radius);
        GlassHeaderBlur.drawShapeBlur(scope, left, top, width, height, radius);
        GlassNavPatch.drawRoundRect(scope, color, topLeft, rectSize, cornerRadius, null, 1.0f, 0xF0);
        GlassShine.drawFinish(scope, left, top, width, height, radius);
    }

    private static long packFloats(float x, float y) {
        return ((long) Float.floatToRawIntBits(x) << 32) | (Float.floatToRawIntBits(y) & 0xFFFFFFFFL);
    }

    static Object graphicsLayer(
            Object modifier,
            float scaleX,
            float scaleY,
            float alpha,
            float shadowElevation,
            float cameraDistance,
            Object shape,
            boolean clip,
            int compositingStrategy,
            int mask) {
        return modifier;
    }
}
