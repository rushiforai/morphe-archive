package app.darkbyte.extension.dainikbhaskar;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;

@SuppressWarnings("unused")
public final class DainikBhaskarExtension {

    private static final int API_BTN_TAG = 0x44420001;
    private static final int API_LABEL_TAG = 0x44420003;
    private static final int COLOR_API_1_0 = Color.WHITE;
    private static final int COLOR_API_2_0_LABEL = 0xCCFFFFFF;
    private static final int COLOR_API_2_0_ICON = 0x99FFFFFF;

    private static volatile WeakReference<TextView> apiLabelRef = null;
    private static volatile boolean useApiV1 = false;
    private static volatile boolean isPinned = false;
    private static volatile boolean pendingRetry = false;
    private static volatile boolean autoFallbackDoneForStory = false;
    private static volatile boolean isLoading = false;
    private static volatile long activeStoryId = Long.MIN_VALUE;
    private static volatile String activeFetchedApiVersion = null;
    private static volatile WeakReference<Object> fragmentRef = null;
    private static volatile WeakReference<Object> viewModelRef = null;
    private static volatile WeakReference<Object> subscriptionViewModelRef = null;
    private static volatile WeakReference<ImageView> apiButtonRef = null;
    private static volatile Method refreshMethod = null;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Runnable LOADING_TIMEOUT_RUNNABLE = new Runnable() {
        @Override
        public void run() {
            finishLoading();
        }
    };

    private DainikBhaskarExtension() {
    }

    public static void onFetchStarted() {
        isLoading = true;
        MAIN_HANDLER.removeCallbacks(LOADING_TIMEOUT_RUNNABLE);
        MAIN_HANDLER.postDelayed(LOADING_TIMEOUT_RUNNABLE, 6000L);
        updateLoadingStateOnMainThread(true);
    }

    public static void onNewsDetailDtoParsed(Object dtoObj) {
        if (dtoObj == null) {
            finishLoading();
            return;
        }

        WeakReference<Object> ref = fragmentRef;
        if (ref == null || ref.get() == null) {
            finishLoading();
            return;
        }

        try {
            long storyId = extractStoryId(dtoObj);
            if (storyId != Long.MIN_VALUE && storyId != activeStoryId) {
                activeStoryId = storyId;
                useApiV1 = false;
                isPinned = false;
                pendingRetry = false;
                autoFallbackDoneForStory = false;
                activeFetchedApiVersion = null;
            }

            boolean isLocked = isDtoLocked(dtoObj);

            // Manual mode or initial automation already completed for this news item:
            // do not auto-switch or auto-reload again; leave full control to the user.
            if (isPinned || autoFallbackDoneForStory) {
                if (pendingRetry) {
                    pendingRetry = false;
                    if ("1.0".equals(activeFetchedApiVersion)) {
                        useApiV1 = true;
                    }
                } else if (!isLocked && "1.0".equals(activeFetchedApiVersion) && !isPinned) {
                    useApiV1 = true;
                }
                finishLoading();
                updateButtonAppearanceOnMainThread();
                return;
            }

            // First launch check on API 2.0 for this story:
            autoFallbackDoneForStory = true;

            if (!isLocked) {
                pendingRetry = false;
                finishLoading();
                updateButtonAppearanceOnMainThread();
                return;
            }

            // Locked / restricted response on initial API 2.0 load -> auto-fallback to 1.0 once and reload
            pendingRetry = true;
            useApiV1 = true;
            activeFetchedApiVersion = "1.0";
            updateButtonAppearanceOnMainThread();
            MAIN_HANDLER.post(new Runnable() {
                @Override
                public void run() {
                    triggerRefresh();
                }
            });
        } catch (Throwable t) {
            autoFallbackDoneForStory = true;
            finishLoading();
        }
    }

    private static long extractStoryId(Object dtoObj) {
        Object val = getObjectField(dtoObj, "storyId");
        if (val instanceof Long) {
            return (Long) val;
        }
        return Long.MIN_VALUE;
    }

    private static boolean isDtoLocked(Object dtoObj) {
        String lockType = getStringField(dtoObj, "articleLockType");
        if (lockType != null) {
            String trimmed = lockType.trim();
            if (!trimmed.isEmpty()
                    && !"NONE".equalsIgnoreCase(trimmed)
                    && !"FREE".equalsIgnoreCase(trimmed)
                    && !"UNLOCKED".equalsIgnoreCase(trimmed)
                    && !"NULL".equalsIgnoreCase(trimmed)) {
                return true;
            }
        }

        Object promptObj = getObjectField(dtoObj, "prompt");
        if (promptObj != null) {
            String promptStr = promptObj.toString();
            if (promptStr != null && !promptStr.equals("{}") && !promptStr.equals("null")) {
                String upper = promptStr.toUpperCase();
                if (upper.contains("BLOCKER")
                        || upper.contains("PAYWALL")
                        || upper.contains("LOCK")
                        || upper.contains("PREMIUM")
                        || upper.contains("SUBSCRIBE")) {
                    return true;
                }
            }
        }

        Object templateContent = getObjectField(dtoObj, "templateContent");
        if (templateContent instanceof Collection && ((Collection<?>) templateContent).isEmpty()) {
            return true;
        }

        return false;
    }

    private static String getStringField(Object obj, String fieldName) {
        Object val = getObjectField(obj, fieldName);
        return val instanceof String ? (String) val : null;
    }

    private static Object getObjectField(Object obj, String fieldName) {
        if (obj == null) return null;
        Class<?> cls = obj.getClass();
        while (cls != null && cls != Object.class) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(obj);
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    private static boolean isCurrentStateV1() {
        if ("1.0".equals(activeFetchedApiVersion) && !isPinned && !useApiV1 && !autoFallbackDoneForStory) {
            return true;
        }
        if ("2.0".equals(activeFetchedApiVersion) && !isPinned && useApiV1 && !autoFallbackDoneForStory) {
            return false;
        }
        return useApiV1;
    }

    public static boolean isApiV1Enabled() {
        return isCurrentStateV1();
    }

    public static boolean toggleApiVersion() {
        boolean currentlyV1 = isCurrentStateV1();
        boolean nextV1 = !currentlyV1;
        useApiV1 = nextV1;
        activeFetchedApiVersion = nextV1 ? "1.0" : "2.0";
        isPinned = true;
        autoFallbackDoneForStory = true;
        pendingRetry = false;
        return nextV1;
    }

    public static void setApiVersionAuto(boolean v1) {
        useApiV1 = v1;
        activeFetchedApiVersion = v1 ? "1.0" : "2.0";
    }

    public static boolean isPinned() {
        return isPinned;
    }

    public static void clearPin() {
        isPinned = false;
    }

    public static boolean handleMenuItemTap(int itemId) {
        if (itemId != 4) {
            return false;
        }
        toggleApiVersion();
        updateButtonAppearanceOnMainThread();
        triggerRefresh();
        return true;
    }

    public static String getApiVersion() {
        return isCurrentStateV1() ? "1.0" : "2.0";
    }

    public static String getApiMenuTitle() {
        return "API: " + getShortApiVersionText() + " ✓";
    }

    public static void onApiVersionUsed(String version) {
        if ("1.0".equals(version) || "2.0".equals(version)) {
            activeFetchedApiVersion = version;
            if (!isPinned && !autoFallbackDoneForStory) {
                useApiV1 = "1.0".equals(version);
            }
            updateButtonAppearanceOnMainThread();
        }
    }

    public static void setFragmentRef(Object fragment) {
        if (fragment != null) {
            fragmentRef = new WeakReference<>(fragment);
            viewModelRef = null;
            refreshMethod = null;
            prewarmViewModel(fragment);
        }
    }

    public static void onToolbarReady(Object fragment, Object toolbarObj) {
        setFragmentRef(fragment);
        injectApiToggleButton(toolbarObj);
    }

    private static volatile String sCurrentLoginSource = null;

    public static void setCurrentLoginSource(Object flowDeepLinkData) {
        if (flowDeepLinkData == null) {
            sCurrentLoginSource = null;
            return;
        }
        sCurrentLoginSource = getStringField(flowDeepLinkData, "a");
    }

    public static boolean isCurrentLoginSourceAllowed() {
        String source = sCurrentLoginSource;
        if (source == null) {
            return false;
        }
        String lower = source.trim().toLowerCase();
        if ("profile section".equals(lower)) {
            return true;
        }
        if (lower.contains("e-paper") || lower.contains("epaper")) {
            return true;
        }
        if (lower.contains("coupon") || lower.contains("subscription") || lower.contains("offer") || lower.contains("membership") || lower.contains("reward")) {
            return true;
        }
        return false;
    }

    public static boolean shouldAllowLogin(Object loginDeepLinkData) {
        if (loginDeepLinkData == null) {
            return false;
        }
        String source = getStringField(loginDeepLinkData, "a");
        if (source == null) {
            return false;
        }
        String lower = source.trim().toLowerCase();
        if ("profile section".equals(lower)) {
            return true;
        }
        if (lower.contains("e-paper") || lower.contains("epaper")) {
            return true;
        }
        return false;
    }

    public static void handleLoginScreenCreated(Object loginDeepLinkData, final Object skipButtonObj) {
        if (shouldAllowLogin(loginDeepLinkData)) {
            return;
        }
        if (!(skipButtonObj instanceof View)) {
            return;
        }
        final View skipBtn = (View) skipButtonObj;
        skipBtn.setVisibility(View.VISIBLE);
        skipBtn.post(new Runnable() {
            @Override
            public void run() {
                try {
                    skipBtn.setVisibility(View.VISIBLE);
                    skipBtn.performClick();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static void onSubscriptionFragmentReady(Object fragment) {
        if (fragment == null) return;
        try {
            Method getVm = fragment.getClass().getMethod("j");
            getVm.setAccessible(true);
            final Object vm = getVm.invoke(fragment);
            if (vm != null && "osb".equals(vm.getClass().getName())) {
                subscriptionViewModelRef = new WeakReference<>(vm);
                pushActiveSubscriptionToViewModel(vm, null);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void prewarmViewModel(Object fragment) {
        try {
            Object vm = resolveViewModel(fragment);
            if (vm != null) {
                viewModelRef = new WeakReference<>(vm);
                if (refreshMethod == null) {
                    refreshMethod = vm.getClass().getMethod("refreshNewsDetail", boolean.class);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static Object resolveViewModel(Object fragment) {
        if (fragment == null) return null;
        Class<?> cls = fragment.getClass();
        while (cls != null && cls != Object.class) {
            try {
                Method getVm = cls.getDeclaredMethod("getNewsDetailViewModel");
                getVm.setAccessible(true);
                Object vm = getVm.invoke(fragment);
                if (vm != null) return vm;
            } catch (NoSuchMethodException ignored) {
                cls = cls.getSuperclass();
            } catch (Throwable ignored) {
                break;
            }
        }
        cls = fragment.getClass();
        while (cls != null && cls != Object.class) {
            for (Field f : cls.getDeclaredFields()) {
                try {
                    f.setAccessible(true);
                    Object val = f.get(fragment);
                    if (val != null) {
                        String typeName = val.getClass().getName();
                        if (typeName.contains("NewsDetailViewModel")) {
                            return val;
                        }
                        if (typeName.contains("ViewModelLazy") || typeName.contains("Lazy")) {
                            Method getValue = val.getClass().getMethod("getValue");
                            Object lazyVal = getValue.invoke(val);
                            if (lazyVal != null && lazyVal.getClass().getName().contains("NewsDetailViewModel")) {
                                return lazyVal;
                            }
                        }
                    }
                } catch (Throwable ignored) {}
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    public static void triggerRefresh() {
        onFetchStarted();
        MAIN_HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                triggerRefreshNow();
            }
        }, 250L);
    }

    private static void triggerRefreshNow() {
        WeakReference<Object> ref = fragmentRef;
        Object fragment = ref != null ? ref.get() : null;

        if (fragment != null) {
            try {
                Method getView = fragment.getClass().getMethod("getView");
                Object rootObj = getView.invoke(fragment);
                if (rootObj instanceof View) {
                    ViewGroup swipeLayout = findViewByClassNameFragment((View) rootObj, "SwipeRefreshLayout");
                    if (swipeLayout != null) {
                        try {
                            Method setRefreshing = swipeLayout.getClass().getMethod("setRefreshing", boolean.class);
                            setRefreshing.invoke(swipeLayout, true);
                        } catch (Throwable ignored) {}

                        Object listener = getObjectField(swipeLayout, "mListener");
                        if (listener != null) {
                            try {
                                Method onRefresh = listener.getClass().getMethod("h");
                                onRefresh.invoke(listener);
                                return;
                            } catch (NoSuchMethodException ignored) {
                                try {
                                    Method onRefresh = listener.getClass().getMethod("onRefresh");
                                    onRefresh.invoke(listener);
                                    return;
                                } catch (Throwable ignored2) {}
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }

        try {
            Object vm = viewModelRef != null ? viewModelRef.get() : null;
            if (vm == null) {
                vm = resolveViewModel(fragment);
                if (vm != null) {
                    viewModelRef = new WeakReference<>(vm);
                }
            }
            if (vm != null) {
                if (refreshMethod == null) {
                    refreshMethod = vm.getClass().getMethod("refreshNewsDetail", boolean.class);
                }
                refreshMethod.invoke(vm, true);
            }
        } catch (Throwable ignored) {}
    }

    public static void injectApiToggleButton(Object toolbarObj) {
        if (!(toolbarObj instanceof View)) return;
        final View toolbarView = (View) toolbarObj;
        toolbarView.post(new Runnable() {
            @Override
            public void run() {
                injectApiToggleButtonDeferred(toolbarView);
            }
        });
    }

    private static String getShortApiVersionText() {
        return isCurrentStateV1() ? "1.0" : "2.0";
    }

    @SuppressLint("ResourceType")
    private static Drawable resolveSyncIcon(Context ctx) {
        try {
            int resId = ctx.getResources().getIdentifier("media3_icon_sync", "drawable", ctx.getPackageName());
            if (resId == 0) {
                resId = 0x7f080331;
            }
            Drawable d = ctx.getResources().getDrawable(resId, ctx.getTheme());
            if (d != null) {
                return d;
            }
        } catch (Throwable ignored) {}
        GradientDrawable fallback = new GradientDrawable();
        fallback.setShape(GradientDrawable.OVAL);
        fallback.setColor(Color.WHITE);
        int size = (int) (18 * ctx.getResources().getDisplayMetrics().density);
        fallback.setSize(size, size);
        return fallback;
    }

    private static void injectApiToggleButtonDeferred(View toolbarView) {
        try {
            if (!(toolbarView instanceof ViewGroup)) return;
            ViewGroup toolbarGroup = (ViewGroup) toolbarView;

            View existingBtnView = toolbarGroup.findViewWithTag(API_BTN_TAG);
            View existingLabelView = toolbarGroup.findViewWithTag(API_LABEL_TAG);
            if (existingBtnView instanceof ImageView) {
                ImageView existingBtn = (ImageView) existingBtnView;
                apiButtonRef = new WeakReference<>(existingBtn);
                updateApiButtonTint(existingBtn);
                applyLoadingSpinner(existingBtn, isLoading);
                if (existingLabelView instanceof TextView) {
                    TextView existingLabel = (TextView) existingLabelView;
                    apiLabelRef = new WeakReference<>(existingLabel);
                    updateApiLabel(existingLabel);
                }
                return;
            }

            ViewGroup actionMenuView = findViewByClassNameFragment(toolbarGroup, "ActionMenuView");
            if (actionMenuView == null) return;

            Context ctx = toolbarGroup.getContext();
            float density = ctx.getResources().getDisplayMetrics().density;
            Drawable syncIcon = resolveSyncIcon(ctx);

            final ImageView apiBtn = new ImageView(ctx);
            apiBtn.setTag(API_BTN_TAG);
            int btnPad = (int) (8 * density);
            apiBtn.setPadding(btnPad, 0, (int) (4 * density), 0);
            apiBtn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            if (syncIcon != null) {
                apiBtn.setImageDrawable(syncIcon.mutate());
            }
            updateApiButtonTint(apiBtn);
            apiBtn.setContentDescription(getApiMenuTitle());
            apiBtn.setClickable(true);
            apiBtn.setFocusable(true);

            final TextView apiLabel = new TextView(ctx);
            apiLabel.setTag(API_LABEL_TAG);
            apiLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            apiLabel.setTypeface(Typeface.DEFAULT_BOLD);
            apiLabel.setGravity(Gravity.CENTER_VERTICAL);
            apiLabel.setPadding((int) (2 * density), 0, (int) (8 * density), 0);
            updateApiLabel(apiLabel);

            View.OnClickListener toggleClickListener = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean nowV1 = toggleApiVersion();
                    updateButtonAppearanceOnMainThread();
                    Toast.makeText(
                            v.getContext(),
                            "API: " + (nowV1 ? "1.0" : "2.0"),
                            Toast.LENGTH_SHORT
                    ).show();
                    triggerRefresh();
                }
            };

            apiBtn.setOnClickListener(toggleClickListener);
            apiLabel.setOnClickListener(toggleClickListener);

            ViewGroup.MarginLayoutParams btnLp = new ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            ViewGroup.MarginLayoutParams labelLp = new ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );

            actionMenuView.addView(apiBtn, 0, btnLp);
            actionMenuView.addView(apiLabel, 1, labelLp);

            apiButtonRef = new WeakReference<>(apiBtn);
            apiLabelRef = new WeakReference<>(apiLabel);
            applyLoadingSpinner(apiBtn, isLoading);
            actionMenuView.requestLayout();
            toolbarGroup.requestLayout();
        } catch (Throwable ignored) {
        }
    }

    private static void updateApiLabel(TextView label) {
        if (label == null) return;
        boolean v1 = isCurrentStateV1();
        label.setText(v1 ? "1.0" : "2.0");
        label.setTextColor(v1 ? COLOR_API_1_0 : COLOR_API_2_0_LABEL);
    }

    private static ViewGroup findViewByClassNameFragment(View root, String nameFragment) {
        if (!(root instanceof ViewGroup)) return null;
        if (root.getClass().getName().contains(nameFragment)) {
            return (ViewGroup) root;
        }
        ViewGroup vg = (ViewGroup) root;
        for (int i = 0; i < vg.getChildCount(); i++) {
            ViewGroup found = findViewByClassNameFragment(vg.getChildAt(i), nameFragment);
            if (found != null) return found;
        }
        return null;
    }

    private static void finishLoading() {
        isLoading = false;
        MAIN_HANDLER.removeCallbacks(LOADING_TIMEOUT_RUNNABLE);
        updateLoadingStateOnMainThread(false);
    }

    private static void updateLoadingStateOnMainThread(final boolean loading) {
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                WeakReference<ImageView> ref = apiButtonRef;
                if (ref == null) return;
                ImageView btn = ref.get();
                if (btn == null) return;
                updateApiButtonTint(btn);
                btn.setContentDescription(getApiMenuTitle());
                applyLoadingSpinner(btn, loading);
            }
        });
    }

    private static void updateButtonAppearanceOnMainThread() {
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                WeakReference<ImageView> btnRef = apiButtonRef;
                if (btnRef != null) {
                    ImageView btn = btnRef.get();
                    if (btn != null) {
                        updateApiButtonTint(btn);
                        btn.setContentDescription(getApiMenuTitle());
                    }
                }
                WeakReference<TextView> lblRef = apiLabelRef;
                if (lblRef != null) {
                    TextView lbl = lblRef.get();
                    if (lbl != null) {
                        updateApiLabel(lbl);
                    }
                }
            }
        });
    }

    private static void applyLoadingSpinner(ImageView btn, boolean loading) {
        if (btn == null) return;
        btn.setEnabled(true);
        if (loading) {
            if (btn.getAnimation() == null) {
                RotateAnimation spin = new RotateAnimation(
                        0f, 360f,
                        Animation.RELATIVE_TO_SELF, 0.5f,
                        Animation.RELATIVE_TO_SELF, 0.5f
                );
                spin.setDuration(700L);
                spin.setRepeatCount(Animation.INFINITE);
                spin.setInterpolator(new LinearInterpolator());
                btn.startAnimation(spin);
            }
        } else {
            btn.clearAnimation();
        }
    }

    private static void updateApiButtonTint(ImageView btn) {
        if (btn == null) return;
        int color = isCurrentStateV1() ? COLOR_API_1_0 : COLOR_API_2_0_ICON;
        btn.setColorFilter(color, PorterDuff.Mode.SRC_IN);
    }

    public static boolean forceActivePremiumState(Object emitterObj, Object emittedObj) {
        if (emitterObj == null) return false;
        try {
            Object branchId = getObjectField(emitterObj, "a");
            if (!(branchId instanceof Integer) || ((Integer) branchId) != 13) {
                return false;
            }
            Object target = getObjectField(emitterObj, "b");
            if (target == null || !"osb".equals(target.getClass().getName())) {
                target = subscriptionViewModelRef != null ? subscriptionViewModelRef.get() : null;
            }
            if (target == null || !"osb".equals(target.getClass().getName())) {
                return false;
            }
            subscriptionViewModelRef = new WeakReference<>(target);
            pushActiveSubscriptionToViewModel(target, emittedObj);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void pushActiveSubscriptionToViewModel(Object target, Object emittedObj) {
        try {
            if (target == null || !"osb".equals(target.getClass().getName())) return;
            Object liveDataObj = getObjectField(target, "g");
            if (liveDataObj == null) return;

            Class<?> subDataCls = Class.forName("com.dainikbhaskar.libraries.subscriptioncommons.data.repository.SubscriptionData");
            Class<?> configEntityCls = Class.forName("com.dainikbhaskar.libraries.appcoredatabase.subscriptioncommons.SubscriptionConfigEntity");
            Class<?> userConfigCls = Class.forName("com.dainikbhaskar.libraries.appcoredatabase.subscriptioncommons.SubscribedUserConfigEntity");
            Class<?> kubCls = Class.forName("lsb");
            Class<?> hw3Cls = Class.forName("xv3");

            java.util.List<String> features = new java.util.ArrayList<String>();
            features.add("Complete Ad-Free News & E-Paper Access");
            features.add("Full HD Video & Exclusive Stories");
            features.add("Priority Member Benefits");

            java.lang.reflect.Constructor<?> userCfgCtor = userConfigCls.getDeclaredConstructor(
                    String.class,
                    String.class,
                    String.class,
                    String.class,
                    String.class,
                    java.util.List.class
            );
            userCfgCtor.setAccessible(true);
            Object activeUserCfg = userCfgCtor.newInstance(
                    "Dainik Bhaskar Premium",
                    "Active Subscription",
                    "Dainik Bhaskar Premium",
                    "Active Subscription",
                    "Your premium benefits are active",
                    features
            );

            Object existingSubData = null;
            if (emittedObj != null) {
                Object innerVal = getObjectField(emittedObj, "a");
                if (innerVal != null && subDataCls.isInstance(innerVal)) {
                    existingSubData = innerVal;
                } else if (subDataCls.isInstance(emittedObj)) {
                    existingSubData = emittedObj;
                }
            }

            Object subDataObj;
            if (existingSubData != null) {
                subDataObj = existingSubData;
                Object existingCfg = getObjectField(subDataObj, "b");
                if (existingCfg != null && configEntityCls.isInstance(existingCfg)) {
                    setObjectField(existingCfg, "d", activeUserCfg);
                } else {
                    Object newCfg = createDefaultSubscriptionConfig(configEntityCls, activeUserCfg);
                    if (newCfg != null) {
                        setObjectField(subDataObj, "b", newCfg);
                    }
                }
            } else {
                Object newCfg = createDefaultSubscriptionConfig(configEntityCls, activeUserCfg);
                subDataObj = createSubscriptionDataWithConfig(subDataCls, newCfg);
                if (subDataObj == null) return;
            }

            java.lang.reflect.Constructor<?> kubCtor = kubCls.getDeclaredConstructor(subDataCls);
            kubCtor.setAccessible(true);
            Object kubState = kubCtor.newInstance(subDataObj);

            java.lang.reflect.Constructor<?> hw3Ctor = hw3Cls.getDeclaredConstructor(Object.class);
            hw3Ctor.setAccessible(true);
            final Object eventWrapper = hw3Ctor.newInstance(kubState);

            final Method postMethod = liveDataObj.getClass().getMethod("k", Object.class);
            final Object liveDataTarget = liveDataObj;

            MAIN_HANDLER.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        postMethod.invoke(liveDataTarget, eventWrapper);
                    } catch (Throwable ignored) {
                    }
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static Object createDefaultSubscriptionConfig(Class<?> configEntityCls, Object activeUserCfg) {
        try {
            for (java.lang.reflect.Constructor<?> ctor : configEntityCls.getDeclaredConstructors()) {
                Class<?>[] params = ctor.getParameterTypes();
                if (params.length == 4 && activeUserCfg != null && params[3].isAssignableFrom(activeUserCfg.getClass())) {
                    ctor.setAccessible(true);
                    return ctor.newInstance(null, null, null, activeUserCfg);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Object createSubscriptionDataWithConfig(Class<?> subDataCls, Object cfgObj) {
        try {
            for (java.lang.reflect.Constructor<?> ctor : subDataCls.getDeclaredConstructors()) {
                Class<?>[] params = ctor.getParameterTypes();
                if (params.length == 2 && cfgObj != null && params[1].isAssignableFrom(cfgObj.getClass())) {
                    ctor.setAccessible(true);
                    return ctor.newInstance(null, cfgObj);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Class<?> resolveClass(String primaryName, String fallbackName) {
        try {
            return Class.forName(primaryName);
        } catch (ClassNotFoundException ignored) {
            try {
                return Class.forName(fallbackName);
            } catch (ClassNotFoundException ignoredFallback) {
                return null;
            }
        }
    }

    private static void setObjectField(Object obj, String fieldName, Object value) {
        if (obj == null) return;
        Class<?> cls = obj.getClass();
        while (cls != null && cls != Object.class) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(obj, value);
                return;
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            } catch (Throwable ignored) {
                return;
            }
        }
    }
}