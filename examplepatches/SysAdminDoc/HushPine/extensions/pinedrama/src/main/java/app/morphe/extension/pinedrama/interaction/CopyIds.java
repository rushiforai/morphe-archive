/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.extension.pinedrama.interaction;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.ss.android.ugc.aweme.feed.model.Aweme;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.pinedrama.blockauthor.Reflect;
import app.morphe.extension.pinedrama.settings.L10n;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;

/**
 * Copies a profile's bio on a long press, and adds copy buttons to the share sheet: a profile's
 * display name, username and numeric user ID, or a video's ID.
 *
 * <p>The bio comes from the profile header's signature item, which hands its text view the
 * signature it is about to show. The share sheet's ids come from the package PineDrama builds the
 * sheet from. Its members are renamed, and differently on each build (on 48.2.3 a profile's
 * package keeps the account in {@code LJZL} and a video's keeps the post in {@code LJZI}, the
 * other way round from 48.0.4), so the package is read by the type of
 * what it holds: an account {@code User} or a post {@code Aweme}. The buttons are a row of ours at
 * the bottom of PineDrama's action panel, a FrameLayout that holds just the action list, which is
 * moved up by the row's height. A sheet with no action panel gets the row at the bottom of the
 * apps panel the same way. A member that's missing leaves the bio and the sheet as PineDrama made
 * them.
 */
public final class CopyIds {
    static final String BIO_COPIED = "Bio copied";
    static final String USERNAME_COPIED = "Username copied";
    static final String USER_ID_COPIED = "User ID copied";
    static final String VIDEO_ID_COPIED = "Video ID copied";
    static final String NAME_COPIED = "Name copied";
    static final String COPY_NAME = "Copy name";
    static final String COPY_USERNAME = "Copy username";
    static final String COPY_USER_ID = "Copy user ID";
    static final String COPY_VIDEO_ID = "Copy video ID";
    /** Marks the button row this class adds, so a reattached panel reuses it. */
    static final String ROW_TAG = "hushpine_copy_ids";
    /** PineDrama's account model, by name: the extension has no stub of it to compare against. */
    static final String USER_TYPE = "com.ss.android.ugc.aweme.profile.model.User";

    /** The signature each bio view was last bound with. Main thread only. */
    private static final Map<View, String> BIOS = new WeakHashMap<>();
    /** The bottom margin each moved panel child had before the row took its place. */
    private static final Map<View, Integer> ORIGINAL_MARGINS = new WeakHashMap<>();
    private static volatile WeakReference<Object> sharePackage = new WeakReference<>(null);
    /** The panels last attached; a sheet with both shows the row in the action panel. Main thread only. */
    private static WeakReference<FrameLayout> actionPanel = new WeakReference<>(null);
    private static WeakReference<FrameLayout> appsPanel = new WeakReference<>(null);

    private static final View.OnLongClickListener BIO_LISTENER = CopyIds::copyBio;

    private CopyIds() {
    }

    static boolean enabled() {
        return SettingsStatus.copyIdsEnabled && Settings.COPY_IDS.get();
    }

    /** One button on the sheet: its text, what goes on the clipboard and the toast that says so. */
    static final class Target {
        final String label;
        final String text;
        final String toast;

        Target(String label, String text, String toast) {
            this.label = label;
            this.text = text;
            this.toast = toast;
        }
    }

    // ---- bio ---------------------------------------------------------------------------

    /** From the bio item's bind, with its text view and the signature it's about to show. */
    public static void onBio(@Nullable View view, @Nullable String bio) {
        try {
            if (!(view instanceof TextView) || !enabled()) return;
            BIOS.put(view, bio);
            view.setOnLongClickListener(BIO_LISTENER);
        } catch (Throwable ex) {
            Logger.printException(() -> "Could not make the bio copyable", ex);
        }
    }

    static boolean copyBio(View view) {
        try {
            if (!enabled()) return false;
            String bio = BIOS.get(view);
            if (isBlank(bio) && view instanceof TextView) {
                CharSequence shown = ((TextView) view).getText();
                bio = shown == null ? null : shown.toString();
            }
            if (isBlank(bio)) return false;
            copy("PineDrama bio", bio.trim(), BIO_COPIED);
            return true;
        } catch (Throwable ex) {
            Logger.printException(() -> "Could not copy the bio", ex);
            return false;
        }
    }

    // ---- share sheet -------------------------------------------------------------------

    /** From the share model's constructor, with the package the sheet is being built from. */
    public static void onSharePackage(@Nullable Object sharePackage) {
        CopyIds.sharePackage = new WeakReference<>(sharePackage);
    }

    /** The buttons the sheet built from {@code sharePackage} gets, in order, with Copy bio and IDs on. */
    static List<Target> targetsOf(@Nullable Object sharePackage) {
        if (sharePackage == null || !enabled()) return Collections.emptyList();
        List<Target> targets = new ArrayList<>(3);
        Object user = held(sharePackage, USER_TYPE);
        if (user != null) {
            String name = Reflect.string(user, "getNickname", "nickname");
            String handle = Reflect.string(user, "getUniqueId", "uniqueId");
            String uid = Reflect.string(user, "getUid", "uid");
            if (name != null) targets.add(new Target(COPY_NAME, name, NAME_COPIED));
            if (handle != null) targets.add(new Target(COPY_USERNAME, handle, USERNAME_COPIED));
            if (uid != null) targets.add(new Target(COPY_USER_ID, uid, USER_ID_COPIED));
            return targets;
        }
        Object aweme = held(sharePackage, Aweme.class.getName());
        String aid = aweme instanceof Aweme ? ((Aweme) aweme).getAid() : null;
        if (!isBlank(aid)) targets.add(new Target(COPY_VIDEO_ID, aid.trim(), VIDEO_ID_COPIED));
        return targets;
    }

    /**
     * What the first instance field of {@code holder}'s class or a superclass declared as
     * {@code typeName} holds, or null when none holds one.
     */
    @Nullable
    static Object held(Object holder, String typeName) {
        for (Class<?> type = holder.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !typeName.equals(field.getType().getName())) continue;
                try {
                    field.setAccessible(true);
                    Object value = field.get(holder);
                    if (value != null) return value;
                } catch (Throwable ignored) {
                    // A field that can't be read holds nothing for the sheet.
                }
            }
        }
        return null;
    }

    /** From the action panel's onAttachedToWindow; the row goes in once the panel has its list. */
    public static void onSharePanel(@Nullable View panel) {
        try {
            if (!(panel instanceof FrameLayout)) return;
            FrameLayout frame = (FrameLayout) panel;
            actionPanel = new WeakReference<>(frame);
            frame.post(() -> {
                try {
                    // An apps panel that drew the row before this panel came up hands it over.
                    FrameLayout apps = inSheetOf(frame, appsPanel.get());
                    if (apps != null) showRow(apps, Collections.emptyList());
                    showRow(frame, targetsOf(sharePackage.get()));
                } catch (Throwable ex) {
                    Logger.printException(() -> "Could not add the copy buttons to the share sheet", ex);
                }
            });
        } catch (Throwable ex) {
            Logger.printException(() -> "Could not watch the share sheet for copy buttons", ex);
        }
    }

    /**
     * From the apps panel's onAttachedToWindow, the FrameLayout that holds Copy link and the other
     * apps. The row goes in only when the sheet has no action panel.
     */
    public static void onAppsPanel(@Nullable View panel) {
        try {
            if (!(panel instanceof FrameLayout)) return;
            FrameLayout frame = (FrameLayout) panel;
            appsPanel = new WeakReference<>(frame);
            frame.post(() -> {
                try {
                    boolean hasActions = inSheetOf(frame, actionPanel.get()) != null;
                    showRow(frame, hasActions ? Collections.emptyList() : targetsOf(sharePackage.get()));
                } catch (Throwable ex) {
                    Logger.printException(() -> "Could not add the copy buttons under the share apps", ex);
                }
            });
        } catch (Throwable ex) {
            Logger.printException(() -> "Could not watch the share apps for copy buttons", ex);
        }
    }

    /** {@code other} when it's attached in the same sheet as {@code panel}. */
    @Nullable
    private static FrameLayout inSheetOf(View panel, @Nullable FrameLayout other) {
        if (other == null || other == panel || !other.isAttachedToWindow()) return null;
        return other.getRootView() == panel.getRootView() ? other : null;
    }

    static void showRow(FrameLayout panel, List<Target> targets) {
        LinearLayout row = findRow(panel);
        if (targets.isEmpty()) {
            if (row != null) row.setVisibility(View.GONE);
            reserve(panel, row, 0);
            return;
        }
        Context context = panel.getContext();
        if (row == null) {
            row = new ButtonRow(context);
            row.setTag(ROW_TAG);
            row.setPadding(dp(context, 16), dp(context, 6), dp(context, 16), dp(context, 10));
            panel.addView(row, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        }
        row.removeAllViews();
        int color = textColor(panel);
        for (Target target : targets) {
            row.addView(button(context, target, color));
        }
        row.setVisibility(View.VISIBLE);
        int width = panel.getWidth() > 0 ? panel.getWidth() : context.getResources().getDisplayMetrics().widthPixels;
        row.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        reserve(panel, row, row.getMeasuredHeight());
    }

    /** The share sheet's buttons, left to right, with any that don't fit on a line of their own. */
    static final class ButtonRow extends LinearLayout {
        ButtonRow(Context context) {
            super(context);
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            int width = MeasureSpec.getSize(widthSpec);
            int available = Math.max(0, width - getPaddingLeft() - getPaddingRight());
            int childSpec = MeasureSpec.makeMeasureSpec(available, MeasureSpec.AT_MOST);
            int free = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
            for (int index = 0; index < getChildCount(); index++) {
                getChildAt(index).measure(childSpec, free);
            }
            setMeasuredDimension(width, place(available, false) + getPaddingTop() + getPaddingBottom());
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            place(getWidth() - getPaddingLeft() - getPaddingRight(), true);
        }

        /** Walks the buttons line by line and returns the height they take, laying them out if asked. */
        private int place(int available, boolean layout) {
            boolean rtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
            int gap = dp(getContext(), 6);
            int used = 0;
            int lineTop = 0;
            int lineHeight = 0;
            for (int index = 0; index < getChildCount(); index++) {
                View child = getChildAt(index);
                MarginLayoutParams params = (MarginLayoutParams) child.getLayoutParams();
                int childWidth = child.getMeasuredWidth();
                if (used > 0 && used + childWidth > available) {
                    lineTop += lineHeight + gap;
                    used = 0;
                    lineHeight = 0;
                }
                if (layout) {
                    int start = rtl ? getWidth() - getPaddingRight() - used - childWidth : getPaddingLeft() + used;
                    int childTop = getPaddingTop() + lineTop;
                    child.layout(start, childTop, start + childWidth, childTop + child.getMeasuredHeight());
                }
                used += childWidth + params.getMarginEnd();
                lineHeight = Math.max(lineHeight, child.getMeasuredHeight());
            }
            return lineTop + lineHeight;
        }
    }

    /** Moves PineDrama's own children up by {@code height}, from the margin each had before. */
    private static void reserve(FrameLayout panel, @Nullable View row, int height) {
        for (int index = 0; index < panel.getChildCount(); index++) {
            View child = panel.getChildAt(index);
            if (child == row || !(child.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) continue;
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) child.getLayoutParams();
            Integer original = ORIGINAL_MARGINS.get(child);
            if (original == null) {
                if (height == 0) continue;
                original = params.bottomMargin;
                ORIGINAL_MARGINS.put(child, original);
            }
            int wanted = original + height;
            if (params.bottomMargin != wanted) {
                params.bottomMargin = wanted;
                child.setLayoutParams(params);
            }
        }
    }

    @Nullable
    private static LinearLayout findRow(ViewGroup panel) {
        for (int index = 0; index < panel.getChildCount(); index++) {
            View child = panel.getChildAt(index);
            if (child instanceof LinearLayout && ROW_TAG.equals(child.getTag())) return (LinearLayout) child;
        }
        return null;
    }

    private static TextView button(Context context, Target target, int color) {
        TextView button = new TextView(context);
        button.setText(L10n.t(context, target.label));
        button.setTextColor(color);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        button.setSingleLine(true);
        button.setPadding(dp(context, 12), dp(context, 6), dp(context, 12), dp(context, 6));
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(dp(context, 16));
        background.setColor(Color.argb(28, Color.red(color), Color.green(color), Color.blue(color)));
        button.setBackground(background);
        button.setClickable(true);
        button.setOnClickListener(view -> {
            try {
                copy("PineDrama ID", target.text, target.toast);
            } catch (Throwable ex) {
                Logger.printException(() -> "Could not copy from the share sheet", ex);
            }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMarginEnd(dp(context, 8));
        button.setLayoutParams(params);
        return button;
    }

    /** The panel's own text color when it shows any text, the theme's otherwise. */
    private static int textColor(ViewGroup panel) {
        TextView shown = firstText(panel);
        if (shown != null) return shown.getCurrentTextColor();
        TypedArray attributes = panel.getContext().obtainStyledAttributes(new int[]{android.R.attr.textColorPrimary});
        try {
            return attributes.getColor(0, Color.GRAY);
        } finally {
            attributes.recycle();
        }
    }

    @Nullable
    private static TextView firstText(View view) {
        if (ROW_TAG.equals(view.getTag())) return null;
        if (view instanceof TextView && view.getVisibility() == View.VISIBLE
                && ((TextView) view).getText() != null && ((TextView) view).getText().length() > 0) {
            return (TextView) view;
        }
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            TextView found = firstText(group.getChildAt(index));
            if (found != null) return found;
        }
        return null;
    }

    // ---- shared ------------------------------------------------------------------------

    /**
     * Copies through the shared helper, which marks the clip sensitive. Android 13 and newer show
     * their own copy notice with the text hidden, so the toast says which button it was.
     */
    private static void copy(String clipLabel, String text, String toast) {
        if (GestureActions.copyToClipboard(clipLabel, text)) Utils.showToastShort(L10n.t(toast));
    }

    private static boolean isBlank(@Nullable String text) {
        return text == null || text.trim().isEmpty();
    }

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }
}
