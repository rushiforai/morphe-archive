package fr.josselinonduty.snapchat.ui;

import fr.josselinonduty.snapchat.Loc;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

import java.lang.reflect.Method;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Bridges SnapTweaks views to Snapchat's own native widgets so injected UI matches the app:
 * com.snap.component.button.SnapButtonView (labelled yellow/gray buttons) and
 * com.snap.component.button.SnapSwitch (SwitchCompat). Falls back to Snapchat-coloured
 * TextViews when a native widget cannot be resolved.
 */
public final class NativeUi {
    private static final String BUTTON_CLASS = "com.snap.component.button.SnapButtonView";
    // Obfuscated obfuscated-default-package enum (JADX labels it defpackage.sbu0; dex descriptor is Lsbu0;).
    private static final String STYLE_CLASS = "sbu0";
    private static final String SWITCH_CLASS = "com.snap.component.button.SnapSwitch";
    private static final String TAG = "SnapTweaksNativeUi";
    private static boolean failureLogged;

    private static Class<?> buttonCls;
    private static Class<?> styleCls;
    private static Method setStyleMethod;
    private static Method setLabelMethod;
    private static boolean buttonResolved;

    private static Class<?> switchCls;
    private static boolean switchResolved;

    private NativeUi() {}

    private static synchronized boolean resolveButton() {
        if (buttonResolved) return buttonCls != null && setStyleMethod != null && setLabelMethod != null;
        buttonResolved = true;
        try {
            buttonCls = Class.forName(BUTTON_CLASS);
            try {
                styleCls = Class.forName(STYLE_CLASS);
            } catch (Throwable t1) {
                styleCls = Class.forName("defpackage.sbu0");
            }
            setStyleMethod = buttonCls.getMethod("j", styleCls);
            setLabelMethod = buttonCls.getMethod("o", CharSequence.class);
        } catch (Throwable t) {
            buttonCls = null;
            setStyleMethod = null;
            setLabelMethod = null;
            if (!failureLogged) {
                failureLogged = true;
                android.util.Log.w(TAG, "SnapButtonView unavailable, using fallback: " + t);
            }
        }
        return buttonCls != null && setStyleMethod != null && setLabelMethod != null;
    }

    /** Style field in sbu0: primary large = yellow, secondary large = gray; small variants for chips. */
    private static String styleField(boolean primary, boolean small) {
        if (small) return primary ? "q0" : "m0"; // SMALL_BUTTON_RECTANGLE_YELLOW / GRAY
        return primary ? "X" : "t";              // LARGE_BUTTON_RECTANGLE_YELLOW / GRAY
    }

    private static Object styleValue(boolean primary, boolean small) {
        try {
            if (styleCls == null) return null;
            return styleCls.getField(styleField(primary, small)).get(null);
        } catch (Throwable t) {
            // Fallback: search enum constants by value id (yellow 3/11, gray 1/6).
            try {
                int want = small ? (primary ? 11 : 6) : (primary ? 3 : 1);
                for (Object c : styleCls.getEnumConstants()) {
                    java.lang.reflect.Field b = styleCls.getField("b");
                    if (b.getInt(c) == want) return c;
                }
            } catch (Throwable ignored) {
            }
            return null;
        }
    }

    /** True when real Snapchat SnapButtonView is available on this build. */
    public static boolean hasNativeButton() {
        return resolveButton();
    }

    /** Real Snapchat button when available; Snapchat-coloured rounded TextView otherwise. */
    public static View button(Context c, String label, boolean primary, boolean small, Runnable onClick) {
        if (resolveButton()) {
            try {
                View v = (View) buttonCls.getConstructor(Context.class).newInstance(c);
                Object style = styleValue(primary, small);
                if (style != null) setStyleMethod.invoke(v, style);
                setLabelMethod.invoke(v, label);
                v.setContentDescription(Loc.t(label));
                v.setClickable(true);
                if (onClick != null) v.setOnClickListener(x -> onClick.run());
                return v;
            } catch (Throwable t) {
                if (!failureLogged) {
                    failureLogged = true;
                    android.util.Log.w(TAG, "SnapButtonView create failed, using fallback: " + t);
                }
            }
        }
        TextView tv = BC.text(c, label, small ? 13f : 15f, primary ? BC.onAccent(c) : BC.text(), true);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setContentDescription(Loc.t(label));
        tv.setPadding(BC.dp(c, 14f), BC.dp(c, 10f), BC.dp(c, 14f), BC.dp(c, 10f));
        int fill = primary ? BC.accent(c) : BC.cardAlt();
        GradientDrawable bg = BC.round(fill, BC.dpf(c, 12f));
        tv.setBackground(new RippleDrawable(ColorStateList.valueOf(BC.alpha(0xFFFFFFFF, 0.18f)), bg, null));
        tv.setClickable(true);
        if (onClick != null) tv.setOnClickListener(x -> onClick.run());
        return tv;
    }

    public static View button(Context c, String label, boolean primary, Runnable onClick) {
        return button(c, label, primary, false, onClick);
    }

    /** Re-apply the Snapchat button style (used by selected/unselected chip rows). */
    public static void setButtonStyle(View v, boolean primary, boolean small) {
        if (v == null) return;
        if (resolveButton() && buttonCls != null && buttonCls.isInstance(v)) {
            try {
                Object style = styleValue(primary, small);
                if (style != null) setStyleMethod.invoke(v, style);
                return;
            } catch (Throwable ignored) {
            }
        }
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            tv.setTextColor(primary ? BC.onAccent(v.getContext()) : BC.text());
            GradientDrawable bg = BC.round(primary ? BC.accent(v.getContext()) : BC.cardAlt(),
                    BC.dpf(v.getContext(), 12f));
            tv.setBackground(new RippleDrawable(ColorStateList.valueOf(BC.alpha(0xFFFFFFFF, 0.18f)), bg, null));
        }
    }

    /** Update label of either a native SnapButtonView or the TextView fallback. */
    public static void setButtonLabel(View v, CharSequence label) {
        if (v == null) return;
        if (resolveButton() && buttonCls != null && buttonCls.isInstance(v)) {
            try {
                setLabelMethod.invoke(v, label);
                v.setContentDescription(Loc.t(label));
                return;
            } catch (Throwable ignored) {
            }
        }
        if (v instanceof TextView) {
            ((TextView) v).setText(label);
            v.setContentDescription(Loc.t(label));
        }
    }

    public static boolean isNativeButton(View v) {
        return resolveButton() && v != null && buttonCls != null && buttonCls.isInstance(v);
    }

    private static synchronized boolean resolveSwitch() {
        if (switchResolved) return switchCls != null;
        switchResolved = true;
        try {
            switchCls = Class.forName(SWITCH_CLASS);
        } catch (Throwable t) {
            switchCls = null;
            if (!failureLogged) {
                failureLogged = true;
                android.util.Log.w(TAG, "SnapSwitch unavailable, using fallback: " + t);
            }
        }
        return switchCls != null;
    }

    /** Real Snapchat SnapSwitch (SwitchCompat subclass) or null when unavailable. */
    public static android.widget.CompoundButton nativeSwitch(Context c) {
        if (!resolveSwitch()) return null;
        try {
            Object o = switchCls.getConstructor(Context.class).newInstance(c);
            if (o instanceof android.widget.CompoundButton) return (android.widget.CompoundButton) o;
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Snapchat-style section/title text weight (Avenir Next DemiBold). */
    public static Typeface mediumTypeface(Context c) {
        try {
            return BC.typeface(c, true);
        } catch (Throwable t) {
            return Typeface.DEFAULT_BOLD;
        }
    }
}
