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
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Runtime controller for Chat Reaction Controls:
 * <ul>
 *   <li>Hide reaction bar & suppress accidental quick-heart gestures.</li>
 *   <li>Custom arbitrary Unicode emoji reaction picker button on {@code ReactionPickerInContextMenuView},
 *   dispatching through Zalo's native Unicode reaction factory ({@code type=100, uid=0}).</li>
 * </ul>
 */
public final class ReactionControls {
    private static final String TAG = "ReactionControls";
    private static final String BTN_TAG = "zaxor_custom_emoji_btn";
    private static final int RESERVE_DP = 42;
    private static final int UNICODE_REACTION_TYPE = 100;
    private static volatile Method setMeasuredDimensionMethod;

    private ReactionControls() { }

    /** Baked by {@code ReactionControlsPatch}: reaction model class name (e.g. "m9l"). */
    public static String bakedReactionModelClass() {
        return "m9l";
    }

    /** Baked by {@code ReactionControlsPatch}: reaction listener send method name (e.g. "t4"). */
    public static String bakedListenerSendMethod() {
        return "t4";
    }

    /** Baked by {@code ReactionControlsPatch}: reaction listener dismiss method name (e.g. "c2"). */
    public static String bakedListenerDismissMethod() {
        return "c2";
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

    public static boolean isCustomEmojiEnabled(Context context) {
        return isCustomEmojiButtonActive(
            isReactionBarHidden(context),
            ZaxorPrefs.bool(context, ZaxorPrefs.CUSTOM_EMOJI_REACTION, false)
        );
    }

    /** Hooked at exit of {@code ReactionPickerView.<init>} (also handles {@code ReactionPickerInContextMenuView} subclass). */
    public static void onReactionPickerCreated(View picker) {
        if (picker == null) return;
        try {
            if (isReactionBarHidden(picker.getContext())) {
                picker.setVisibility(View.GONE);
                return;
            }
            if ("com.zing.zalo.ui.widget.reaction.ReactionPickerInContextMenuView".equals(picker.getClass().getName())) {
                onContextMenuPickerCreated(picker);
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.REACTION_CONTROLS, TAG, "onReactionPickerCreated failed", failure);
        }
    }

    /** Hooked at exit of {@code ReactionPickerInContextMenuView.<init>}. */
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
            btn.setText(vi ? "+ Emoji bất kỳ" : "+ Any emoji");
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            btn.setTypeface(Typeface.DEFAULT_BOLD);
            btn.setGravity(Gravity.CENTER);
            btn.setTextColor(dark ? 0xFFEAF0FF : 0xFF0068FF);
            GradientDrawable pill = new GradientDrawable();
            pill.setCornerRadius(ZaloUi.px(context, 16));
            pill.setColor(dark ? 0xFF222938 : 0xFFEBF3FF);
            pill.setStroke(ZaloUi.px(context, 1), dark ? 0xFF33415C : 0xFFC5DCFF);
            btn.setBackground(pill);
            btn.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 6), ZaloUi.px(context, 14), ZaloUi.px(context, 6));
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
            Object listener = findMethod(picker.getClass(), "getListener").invoke(picker);
            if (listener == null) return;
            EmojiReactionDialog.show(picker.getContext(), dark, vi, emoji -> sendCustomEmoji(picker, listener, emoji));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.REACTION_CONTROLS, TAG, "openEmojiPicker failed", failure);
        }
    }

    private static void sendCustomEmoji(ViewGroup picker, Object listener, String emoji) {
        try {
            if (listener == null || emoji == null || emoji.isEmpty()) return;
            ClassLoader cl = picker.getClass().getClassLoader();
            Class<?> modelCls = Class.forName(bakedReactionModelClass(), false, cl);
            Constructor<?> ctor = modelCls.getDeclaredConstructor(
                int.class, int.class, int.class, long.class, String.class);
            ctor.setAccessible(true);
            Object reactionObj = ctor.newInstance(
                UNICODE_REACTION_TYPE, 0, 1, System.currentTimeMillis(), emoji);
            Method sendMethod = findMethod(listener.getClass(),
                bakedListenerSendMethod(), modelCls, String.class);
            sendMethod.invoke(listener, reactionObj, "csc_msg_bubble");
            try {
                Method dismissMethod = findMethod(listener.getClass(), bakedListenerDismissMethod());
                dismissMethod.invoke(listener);
            } catch (Throwable ignored) { }
            ZaxorLog.i(Patch.REACTION_CONTROLS, TAG, "sent custom emoji reaction");
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.REACTION_CONTROLS, TAG, "sendCustomEmoji failed", failure);
        }
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) throws NoSuchMethodException {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) { }
        }
        throw new NoSuchMethodException(cls.getName() + "." + name);
    }

    private static Method resolveSetMeasuredDimension() {
        Method cached = setMeasuredDimensionMethod;
        if (cached != null) return cached;
        try {
            Method m = View.class.getDeclaredMethod("setMeasuredDimension", int.class, int.class);
            m.setAccessible(true);
            setMeasuredDimensionMethod = m;
            return m;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
