/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Runtime controller for Chat Reaction Controls:
 * <ul>
 *   <li>Hide reaction bar &amp; suppress accidental quick-heart gestures.</li>
 *   <li>Custom arbitrary Unicode emoji reaction picker button on all {@code ReactionPickerView}
 *   surfaces (both message long-press context menu and bubble quick-reaction popup), dispatching
 *   through Zalo's native Unicode reaction factory ({@code type=100, uid=0}) with full touch
 *   isolation from {@code ReactionPickerContainerView} outside-tap dismissal.</li>
 * </ul>
 */
public final class ReactionControls {
    private static final String TAG = "ReactionControls";
    private static final String BTN_TAG = "zaxor_custom_emoji_btn";
    private static final int RESERVE_DP = 44;
    private static final int TOUCH_SLOP_DP = 8;
    private static final int UNICODE_REACTION_TYPE = 100;
    private static final String DEFAULT_SOURCE = "csc_msg_bubble";
    private static volatile Method setMeasuredDimensionMethod;
    private static volatile WeakReference<ViewGroup> lastActivePicker = new WeakReference<>(null);

    private ReactionControls() { }

    /** Baked by {@code ReactionControlsPatch}: reaction model class name (e.g. "m9l"). */
    public static String bakedReactionModelClass() {
        return "m9l";
    }

    /** Baked by {@code ReactionControlsPatch}: static factory {@code (int, int, String, long) -> model} (e.g. "b"). */
    public static String bakedReactionFactoryMethod() {
        return "b";
    }

    /** Baked by {@code ReactionControlsPatch}: {@code ReactionPickerView}'s String source field (e.g. "d"). */
    public static String bakedPickerSourceField() {
        return "d";
    }

    /** Baked by {@code ReactionControlsPatch}: reaction listener send method name (e.g. "t4"). */
    public static String bakedListenerSendMethod() {
        return "t4";
    }

    /** Baked by {@code ReactionControlsPatch}: reaction listener dismiss method name (e.g. "c2"). */
    public static String bakedListenerDismissMethod() {
        return "c2";
    }

    /** Baked by {@code ReactionControlsPatch}: reaction listener native '+' expand method name (e.g. "i4"). */
    public static String bakedListenerExpandMethod() {
        return "";
    }

    public static boolean isReactionBarHidden(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_REACTION_BAR, false);
    }

    public static boolean isReactionBarHidden() {
        Context context = ZaloEnv.appContext(Patch.REACTION_CONTROLS);
        return isReactionBarHidden(context);
    }

    /** Pure mutual-exclusion helper: hiding the reaction bar suppresses the custom emoji button. */
    public static boolean isCustomEmojiButtonActive(boolean hideBar, boolean customEmojiEnabled) {
        return !hideBar && customEmojiEnabled;
    }

    /** Pure mutual-exclusion helper: hiding the reaction bar also suppresses native expand unlock. */
    public static boolean isNativeExpandReactionActive(boolean hideBar, boolean unlockEnabled) {
        return !hideBar && unlockEnabled;
    }

    /** Enabled by default (non-destructive UX pill) whenever the reaction bar itself is visible. */
    public static boolean isCustomEmojiEnabled(Context context) {
        return isCustomEmojiButtonActive(
            isReactionBarHidden(context),
            ZaxorPrefs.bool(context, ZaxorPrefs.CUSTOM_EMOJI_REACTION, true)
        );
    }

    /** Hooked at entry of Zalo's native expand-reaction picker gate ({@code ReactionPickerView.<init>}). */
    public static boolean isNativeExpandReactionUnlocked() {
        Context context = ZaloEnv.appContext(Patch.REACTION_CONTROLS);
        if (context == null) return false;
        return isNativeExpandReactionActive(
            isReactionBarHidden(context),
            ZaxorPrefs.bool(context, ZaxorPrefs.UNLOCK_NATIVE_EXPAND_REACTION, false)
        );
    }

    /**
     * Pure decision helper: determines whether tapping Zalo's native '+' button should open
     * Aurora's free arbitrary emoji picker instead of Zalo's server-gated zStyle sheet.
     */
    public static boolean shouldRedirectNativeExpandToCustomEmoji(
            boolean hideBar, boolean unlockEnabled, boolean hasUiContext) {
        return isNativeExpandReactionActive(hideBar, unlockEnabled) && hasUiContext;
    }

    /**
     * Replaces {@code ReactionPickerView}'s call to {@code listener.<expand>(source)} when the user
     * taps the native '+' button. Routes directly to Aurora's free arbitrary emoji picker when
     * enabled, and falls back cleanly to Zalo's original listener method otherwise.
     */
    public static void onNativeExpandListenerCall(Object listener, String source) {
        if (listener == null) return;
        try {
            ViewGroup picker = lastActivePicker != null ? lastActivePicker.get() : null;
            Context ctx = picker != null ? picker.getContext() : null;
            if (shouldRedirectNativeExpandToCustomEmoji(
                    ctx != null && isReactionBarHidden(ctx),
                    ctx != null && ZaxorPrefs.bool(ctx, ZaxorPrefs.UNLOCK_NATIVE_EXPAND_REACTION, false),
                    picker != null && ctx != null)) {
                boolean dark = ZaloUi.isDarkMode(ctx, picker);
                boolean vi = ZaloEnv.isVietnamese(Patch.REACTION_CONTROLS, ctx);
                EmojiReactionDialog.show(ctx, dark, vi, emoji -> sendCustomEmoji(picker, listener, emoji));
                return;
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.REACTION_CONTROLS, TAG, "onNativeExpandListenerCall redirect failed", failure);
        }
        invokeOriginalExpand(listener, source);
    }

    private static void invokeOriginalExpand(Object listener, String source) {
        try {
            String expandName = bakedListenerExpandMethod();
            if (expandName == null || expandName.isEmpty()) return;
            Method m = ZaloReflectCache.findMethod(listener.getClass(), expandName, String.class);
            if (m != null) {
                m.invoke(listener, source);
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.REACTION_CONTROLS, TAG, "invokeOriginalExpand failed", failure);
        }
    }

    /**
     * Hooked at entry of {@code ReactionPickerContainerView}'s outside-tap dismissal hit test.
     * Returns {@code true} when {@code event} lands inside our {@code + Emoji bất kỳ} pill so
     * Zalo's container does NOT dismiss the popup before the button's {@code OnClickListener} fires.
     */
    public static boolean isTouchOnCustomEmojiButton(ViewGroup container, MotionEvent event) {
        if (container == null || event == null) return false;
        try {
            View btn = container.findViewWithTag(BTN_TAG);
            if (btn == null || btn.getVisibility() != View.VISIBLE) return false;
            int w = btn.getWidth();
            int h = btn.getHeight();
            if (w <= 0 || h <= 0) return false;
            int[] btnLoc = new int[2];
            btn.getLocationOnScreen(btnLoc);
            int slop = ZaloUi.px(container.getContext(), TOUCH_SLOP_DP);
            float rx = event.getRawX();
            float ry = event.getRawY();
            if (isPointInsideRect(rx, ry, btnLoc[0], btnLoc[1], btnLoc[0] + w, btnLoc[1] + h, slop)) {
                return true;
            }
            // Fallback for container-local MotionEvent coordinates (e.g. hover/synthetic dispatch).
            int[] containerLoc = new int[2];
            container.getLocationOnScreen(containerLoc);
            float localX = event.getX() + containerLoc[0];
            float localY = event.getY() + containerLoc[1];
            return isPointInsideRect(localX, localY, btnLoc[0], btnLoc[1], btnLoc[0] + w, btnLoc[1] + h, slop);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.REACTION_CONTROLS, TAG, "isTouchOnCustomEmojiButton failed", failure);
            return false;
        }
    }

    /** Pure-JVM bounds hit-test helper for unit testing button touch isolation. */
    static boolean isPointInsideRect(float x, float y, int left, int top, int right, int bottom, int slopPx) {
        int s = Math.max(0, slopPx);
        return x >= (left - s) && x <= (right + s) && y >= (top - s) && y <= (bottom + s);
    }

    /** Hooked at exit of {@code ReactionPickerView.<init>} (covers both base picker & context-menu subclass). */
    public static void onReactionPickerCreated(View picker) {
        if (picker == null) return;
        try {
            if (picker instanceof ViewGroup) {
                lastActivePicker = new WeakReference<>((ViewGroup) picker);
            }
            if (isReactionBarHidden(picker.getContext())) {
                picker.setVisibility(View.GONE);
                return;
            }
            onContextMenuPickerCreated(picker);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.REACTION_CONTROLS, TAG, "onReactionPickerCreated failed", failure);
        }
    }

    /** Attaches the Aurora "+ Emoji bất kỳ" pill to any {@code ReactionPickerView} with a valid listener. */
    public static void onContextMenuPickerCreated(View picker) {
        if (!(picker instanceof ViewGroup)) return;
        try {
            Context context = picker.getContext();
            if (isReactionBarHidden(context)) {
                picker.setVisibility(View.GONE);
                return;
            }
            if (!isCustomEmojiEnabled(context)) return;
            ViewGroup vg = (ViewGroup) picker;
            if (vg.findViewWithTag(BTN_TAG) != null) return;

            boolean dark = ZaloUi.isDarkMode(context, picker);
            boolean vi = ZaloEnv.isVietnamese(Patch.REACTION_CONTROLS, context);
            TextView btn = new TextView(context);
            btn.setTag(BTN_TAG);
            btn.setText(vi ? "✨ + Emoji bất kỳ" : "✨ + Any emoji");
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            btn.setTypeface(Typeface.DEFAULT_BOLD);
            btn.setGravity(Gravity.CENTER);
            btn.setClickable(true);
            btn.setFocusable(true);
            btn.setTextColor(dark ? 0xFFF2F6FF : 0xFF005CE6);
            GradientDrawable pill = new GradientDrawable();
            pill.setCornerRadius(ZaloUi.px(context, 18));
            pill.setColor(dark ? 0xEE1D2536 : 0xF5EFF6FF);
            pill.setStroke(ZaloUi.px(context, 1), dark ? 0xFF3E5278 : 0xFFB8D4FF);
            btn.setBackground(pill);
            btn.setElevation(ZaloUi.px(context, 3));
            btn.setPadding(ZaloUi.px(context, 16), ZaloUi.px(context, 6), ZaloUi.px(context, 16), ZaloUi.px(context, 6));
            // Prevent ReactionPickerView.onInterceptTouchEvent from stealing slow taps (>100ms).
            btn.setOnTouchListener((v, ev) -> {
                if (ev != null && ev.getActionMasked() == MotionEvent.ACTION_DOWN) {
                    ViewParent parent = v.getParent();
                    if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                }
                return false;
            });
            btn.setOnClickListener(v -> openEmojiPicker(vg, dark, vi));

            int h = ZaloUi.px(context, 34);
            vg.addView(btn, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, h));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.REACTION_CONTROLS, TAG, "onContextMenuPickerCreated failed", failure);
        }
    }

    /** Hooked at exit of {@code ReactionPickerView.onMeasure(I, I)V}. */
    public static void afterMeasure(View picker) {
        if (!(picker instanceof ViewGroup)) return;
        View btn = ((ViewGroup) picker).findViewWithTag(BTN_TAG);
        if (btn == null || btn.getVisibility() == View.GONE) return;
        try {
            int w = picker.getMeasuredWidth();
            int h = picker.getMeasuredHeight();
            if (w <= 0 || h <= 0) return;
            Method setter = resolveSetMeasuredDimension();
            if (setter != null) {
                setter.invoke(picker, w, h + ZaloUi.px(picker.getContext(), RESERVE_DP));
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.REACTION_CONTROLS, TAG, "afterMeasure failed", failure);
        }
    }

    /** Hooked at exit of {@code ReactionPickerView.onLayout(Z, I, I, I, I)V}. */
    public static void afterLayout(View picker) {
        if (!(picker instanceof ViewGroup)) return;
        View btn = ((ViewGroup) picker).findViewWithTag(BTN_TAG);
        if (btn == null || btn.getVisibility() == View.GONE) return;
        try {
            int pw = picker.getWidth();
            int ph = picker.getHeight();
            int slotH = ZaloUi.px(picker.getContext(), RESERVE_DP);
            if (pw <= 0 || ph < slotH) return;
            int btnH = ZaloUi.px(picker.getContext(), 34);
            btn.measure(
                View.MeasureSpec.makeMeasureSpec(pw - ZaloUi.px(picker.getContext(), 16), View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(btnH, View.MeasureSpec.EXACTLY)
            );
            int bw = btn.getMeasuredWidth();
            int left = Math.max(0, (pw - bw) / 2);
            int top = ph - slotH + (slotH - btnH) / 2;
            btn.layout(left, top, left + bw, top + btnH);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.REACTION_CONTROLS, TAG, "afterLayout failed", failure);
        }
    }

    private static void openEmojiPicker(ViewGroup picker, boolean dark, boolean vi) {
        try {
            Method getListener = ZaloReflectCache.findMethod(picker.getClass(), "getListener");
            Object listener = getListener != null ? getListener.invoke(picker) : null;
            if (listener == null) {
                ZaxorLog.w(Patch.REACTION_CONTROLS, TAG, "reaction listener unavailable on picker");
                return;
            }
            EmojiReactionDialog.show(picker.getContext(), dark, vi, emoji -> sendCustomEmoji(picker, listener, emoji));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.REACTION_CONTROLS, TAG, "openEmojiPicker failed", failure);
        }
    }

    private static String resolvePickerSource(ViewGroup picker) {
        try {
            String fieldName = bakedPickerSourceField();
            if (fieldName != null && !fieldName.isEmpty()) {
                Field f = ZaloReflectCache.findField(picker.getClass(), fieldName);
                if (f != null) {
                    Object val = f.get(picker);
                    if (val instanceof String && !((String) val).trim().isEmpty()) {
                        return (String) val;
                    }
                }
            }
        } catch (Throwable ignored) { }
        return DEFAULT_SOURCE;
    }

    private static Object buildReactionModel(Class<?> modelCls, String emoji) throws Exception {
        long now = System.currentTimeMillis();
        String factoryName = bakedReactionFactoryMethod();
        if (factoryName != null && !factoryName.isEmpty()) {
            Method factory = ZaloReflectCache.findMethod(modelCls, factoryName,
                int.class, int.class, String.class, long.class);
            if (factory != null) {
                Object built = factory.invoke(null, UNICODE_REACTION_TYPE, 0, emoji, now);
                if (built != null) return built;
            }
        }
        Constructor<?> ctor = ZaloReflectCache.findConstructor(modelCls,
            int.class, int.class, int.class, long.class, String.class);
        if (ctor == null) return null;
        return ctor.newInstance(UNICODE_REACTION_TYPE, 0, 1, now, emoji);
    }

    private static void sendCustomEmoji(ViewGroup picker, Object listener, String emoji) {
        try {
            if (listener == null || emoji == null || emoji.isEmpty()) return;
            ClassLoader cl = picker.getClass().getClassLoader();
            Class<?> modelCls = ZaloReflectCache.findClass(cl, bakedReactionModelClass());
            if (modelCls == null) return;
            Object reactionObj = buildReactionModel(modelCls, emoji);
            if (reactionObj == null) return;
            Method sendMethod = ZaloReflectCache.findMethod(listener.getClass(),
                bakedListenerSendMethod(), modelCls, String.class);
            if (sendMethod == null) return;
            sendMethod.invoke(listener, reactionObj, resolvePickerSource(picker));
            try {
                Method dismissMethod = ZaloReflectCache.findMethod(listener.getClass(), bakedListenerDismissMethod());
                if (dismissMethod != null) dismissMethod.invoke(listener);
            } catch (Throwable ignored) { }
            ZaxorLog.i(Patch.REACTION_CONTROLS, TAG, "sent custom emoji reaction");
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.REACTION_CONTROLS, TAG, "sendCustomEmoji failed", failure);
        }
    }

    private static Method resolveSetMeasuredDimension() {
        Method cached = setMeasuredDimensionMethod;
        if (cached != null) return cached;
        Method m = ZaloReflectCache.findMethod(View.class, "setMeasuredDimension", int.class, int.class);
        if (m != null) setMeasuredDimensionMethod = m;
        return m;
    }
}
