/*
 * Copyright (C) 2026 Jellyfinsta / HushGram contributors
 *
 * Derived from SysAdminDoc/HushGram ChatMenuPlacement (GPLv3).
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.patches.direct;

import android.graphics.Rect;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import app.jellyfinsta.extension.instagram.settings.SettingsStatus;
import app.jellyfinsta.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;

/**
 * Repositions Instagram's chat long-press menu above the pressed row when it would otherwise
 * overflow or clip behind the bottom navigation dock.
 */
@SuppressWarnings("unused")
public final class ChatMenuPlacement {
    static final String TAB_BAR = "tab_bar";
    static final String COMPOSE_VIEW = "AndroidComposeView";
    static final long PRESS_MAX_AGE_MS = 3000L;

    @Nullable
    private static Class<?> touchOwner;
    @Nullable
    private static Field touchField;
    private static int cachedTabBarId = -1;

    private ChatMenuPlacement() {}

    public static void show(PopupWindow popup, View anchor, int x, int y) {
        if (popup == null || anchor == null) return;
        int[] adjusted = null;
        try {
            if (SettingsStatus.previewChats && Pref.previewChatsMenuPlacement()) {
                adjusted = place(popup, anchor, y);
            }
        } catch (Throwable t) {
            Logger.printDebug(() -> "ChatMenuPlacement: placement fallback: " + t.getMessage());
        }
        if (adjusted == null) {
            popup.showAsDropDown(anchor, x, y);
            return;
        }
        if (adjusted[1] > 0) {
            popup.setHeight(adjusted[1]);
        }
        popup.showAsDropDown(anchor, x, adjusted[0]);
    }

    @Nullable
    private static int[] place(PopupWindow popup, View anchor, int y) {
        int height = popup.getHeight();
        if (height <= 0 || !anchor.isAttachedToWindow()) return null;

        int[] loc = new int[2];
        anchor.getLocationOnScreen(loc);
        int anchorTop = loc[1];
        int anchorBottom = anchorTop + anchor.getHeight();

        Rect frame = new Rect();
        anchor.getWindowVisibleDisplayFrame(frame);
        int room = frame.height();
        int finger = isList(anchorTop, anchorBottom, room)
                ? finger(anchor, SystemClock.uptimeMillis())
                : -1;
        int[] press = press(anchorTop, anchorBottom, finger, room);

        int bottom = frame.bottom;
        View bar = tabBar(anchor);
        if (bar != null) {
            bar.getLocationOnScreen(loc);
            int barTop = loc[1];
            if (barTop >= press[1]) {
                bottom = Math.min(bottom, barTop);
            }
        }

        int base = popup.getOverlapAnchor() ? anchorTop : anchorBottom;
        int[] placed = place(height, press[0], press[1], frame.top, bottom, base + y);
        return placed == null ? null : new int[]{placed[0] - base, placed[1]};
    }

    static boolean isList(int anchorTop, int anchorBottom, int room) {
        return anchorBottom - anchorTop > room / 2;
    }

    static int[] press(int anchorTop, int anchorBottom, int finger, int room) {
        if (!isList(anchorTop, anchorBottom, room)) {
            return new int[]{anchorTop, anchorBottom};
        }
        if (finger >= anchorTop && finger <= anchorBottom) {
            return new int[]{finger, finger};
        }
        return new int[]{anchorTop, anchorTop};
    }

    @Nullable
    static int[] place(int height, int pressTop, int pressBottom, int top, int bottom, int stockTop) {
        if (bottom <= top) return null;
        if (stockTop >= top && stockTop + height <= bottom) return null;
        if (height > bottom - top) return new int[]{top, bottom - top};
        if (pressBottom >= top && pressBottom + height <= bottom) return new int[]{pressBottom, 0};
        if (pressTop <= bottom && pressTop - height >= top) return new int[]{pressTop - height, 0};
        return bottom - pressBottom >= pressTop - top
                ? new int[]{bottom - height, 0}
                : new int[]{top, 0};
    }

    private static int finger(View anchor, long now) {
        View compose = composeView(anchor, 2);
        if (compose == null) return -1;
        Field field = touchField(compose.getClass());
        if (field == null) return -1;
        try {
            return fingerY((MotionEvent) field.get(compose), now);
        } catch (IllegalAccessException ignored) {
            return -1;
        }
    }

    static int fingerY(@Nullable MotionEvent touch, long now) {
        if (touch == null || now - touch.getEventTime() > PRESS_MAX_AGE_MS) return -1;
        switch (touch.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_DOWN:
            case MotionEvent.ACTION_POINTER_UP:
                return Math.round(touch.getRawY());
            default:
                return -1;
        }
    }

    @Nullable
    static View composeView(View view, int depth) {
        if (COMPOSE_VIEW.equals(view.getClass().getSimpleName())) return view;
        if (depth <= 0 || !(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View found = composeView(group.getChildAt(i), depth - 1);
            if (found != null) return found;
        }
        return null;
    }

    @Nullable
    static Field touchField(Class<?> type) {
        if (type == touchOwner) return touchField;
        Field found = null;
        int count = 0;
        for (Field field : type.getDeclaredFields()) {
            if (field.getType() != MotionEvent.class || Modifier.isStatic(field.getModifiers())) continue;
            found = field;
            count++;
        }
        if (count == 1) {
            found.setAccessible(true);
        } else {
            found = null;
        }
        touchOwner = type;
        touchField = found;
        return found;
    }

    @Nullable
    private static View tabBar(View anchor) {
        if (cachedTabBarId == -1) {
            cachedTabBarId = ResourceUtils.getIdentifier(ResourceType.ID, TAB_BAR);
        }
        if (cachedTabBarId == 0) return null;
        View bar = anchor.getRootView().findViewById(cachedTabBarId);
        return bar != null && bar.isShown() && bar.getHeight() > 0 ? bar : null;
    }
}
