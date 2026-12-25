/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import android.content.Context;
import android.view.View;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Opt-in Compact Inbox Row Layout ({@code default = false}).
 *
 * <p>Trims excessive vertical spacing inside Zalo's {@code NormalMsgModuleView} list-item layout
 * module so more conversations fit comfortably on screen and long Vietnamese chat titles breathe
 * cleanly, while preserving 100% recycled-row restoration when toggled off.
 */
public final class CompactInboxLayout {
    private static final String TAG = "CompactInboxLayout";

    private static final WeakHashMap<View, Integer> ORIGINAL_PADDING = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> APPLIED_STATE = new WeakHashMap<>();

    private static boolean loggedCompact;
    private static volatile Method mGetListItem;
    private static volatile Field fLayoutParams;
    private static volatile Method mTopPadSetter;
    private static volatile Field fBottomPad;

    private CompactInboxLayout() { }

    /** Baked by {@code CompactInboxLayoutPatch}: layout-params field on Zalo's module base class. */
    public static String bakedLayoutParamsField() {
        return "k";
    }

    /** Baked by {@code CompactInboxLayoutPatch}: top-padding setter {@code (I)V} on module layout params. */
    public static String bakedTopPadSetter() {
        return "K";
    }

    /** Baked by {@code CompactInboxLayoutPatch}: bottom-padding int field on module layout params. */
    public static String bakedBottomPadField() {
        return "n";
    }

    /** Opt-in toggle (default OFF so default Zalo row spacing is untouched unless opted in). */
    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.COMPACT_INBOX_LAYOUT, false);
    }

    /** Pure-JVM helper: trims vertical row padding by 40% while maintaining at least 2px breathing room. */
    public static int computeCompactPaddingPx(int originalPx) {
        if (originalPx <= 2) return Math.max(0, originalPx);
        return Math.max(2, Math.round(originalPx * 0.60f));
    }

    /** Pure-JVM helper: pins an unread badge onto the top-right shoulder of the row avatar. */
    public static int[] computeAvatarBadgeOffsets(int avatarLeft, int avatarTop, int avatarWidth,
            int badgeWidth, int badgeHeight) {
        int x = Math.max(0, avatarLeft + avatarWidth - Math.max(0, badgeWidth) + 2);
        int y = Math.max(0, avatarTop - 2);
        return new int[] { x, y };
    }

    /** Hooked via verifier-safe trampoline after {@code NormalMsgModuleView} binds a conversation row. */
    public static void afterBindRow(View rowView, Object rowModel) {
        app.zaxor.extension.zalo.settings.ConversationTools.bind(rowView, rowModel);
        if (rowView == null) return;
        try {
            Context context = rowView.getContext();
            boolean wantCompact = isEnabled(context);
            Boolean prev = APPLIED_STATE.get(rowView);
            if (prev != null && prev == wantCompact) return;
            if (!wantCompact && prev == null) return;

            Object listItem = resolveListItemModule(rowView);
            if (listItem == null) return;
            Object layoutParams = resolveLayoutParams(listItem);
            if (layoutParams == null) return;

            Field bottomField = resolveBottomPadField(layoutParams.getClass());
            Method topSetter = resolveTopPadSetter(layoutParams.getClass());
            if (bottomField == null || topSetter == null) return;

            Integer savedOriginal = ORIGINAL_PADDING.get(rowView);
            if (savedOriginal == null) {
                savedOriginal = bottomField.getInt(layoutParams);
                ORIGINAL_PADDING.put(rowView, savedOriginal);
            }

            int targetPad = wantCompact ? computeCompactPaddingPx(savedOriginal) : savedOriginal;
            topSetter.invoke(layoutParams, targetPad);
            bottomField.setInt(layoutParams, targetPad);
            APPLIED_STATE.put(rowView, wantCompact);
            rowView.requestLayout();
            if (wantCompact) {
                Hits.compactInboxLayout();
                if (!loggedCompact) {
                    loggedCompact = true;
                    ZaxorLog.i(Patch.COMPACT_INBOX_LAYOUT, TAG, "compact padding applied");
                }
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.COMPACT_INBOX_LAYOUT, TAG, "afterBindRow failed", failure);
        }
    }

    private static Object resolveListItemModule(View rowView) throws Exception {
        Method m = mGetListItem;
        if (m == null || !m.getDeclaringClass().isInstance(rowView)) {
            m = rowView.getClass().getMethod("getMListItemModule");
            mGetListItem = m;
        }
        return m.invoke(rowView);
    }

    private static Object resolveLayoutParams(Object listItem) throws Exception {
        Field f = fLayoutParams;
        if (f == null || !f.getDeclaringClass().isInstance(listItem)) {
            f = findField(listItem.getClass(), bakedLayoutParamsField());
            fLayoutParams = f;
        }
        return f != null ? f.get(listItem) : null;
    }

    private static Method resolveTopPadSetter(Class<?> cls) {
        Method m = mTopPadSetter;
        if (m != null && m.getDeclaringClass().isAssignableFrom(cls)) return m;
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method found = c.getDeclaredMethod(bakedTopPadSetter(), int.class);
                found.setAccessible(true);
                mTopPadSetter = found;
                return found;
            } catch (NoSuchMethodException ignored) { }
        }
        return null;
    }

    private static Field resolveBottomPadField(Class<?> cls) {
        Field f = fBottomPad;
        if (f != null && f.getDeclaringClass().isAssignableFrom(cls)) return f;
        f = findField(cls, bakedBottomPadField());
        if (f != null) fBottomPad = f;
        return f;
    }

    private static Field findField(Class<?> cls, String name) {
        if (name == null || name.isEmpty()) return null;
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) { }
        }
        return null;
    }
}
