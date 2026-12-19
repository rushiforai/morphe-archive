package app.larptok.extension.tools;

import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.WeakHashMap;

import app.larptok.extension.LarptokLog;
import app.larptok.extension.LarptokSettings;

/**
 * Hides TikTok's "suggested accounts" cards (Inbox, profiles, Friends tab, feed): every suggestion
 * cell hands its item view here when its bind returns, and it is collapsed to nothing.
 */
public final class SuggestedAccounts {
    public static final String KEY = "hide_suggested_accounts";
    private static final Map<View, int[]> collapsed = new WeakHashMap<>();
    private static Field itemView;
    private static volatile boolean logged;

    private SuggestedAccounts() {
    }

    public static boolean hidden() {
        return LarptokSettings.get(KEY, false);
    }

    public static void onBind(Object cell) {
        try {
            View view = itemView(cell);
            if (view != null) apply(view, hidden());
        } catch (Throwable t) {
            LarptokLog.e("Could not hide a suggested account", t);
        }
    }

    private static View itemView(Object cell) throws IllegalAccessException {
        if (cell == null) return null;
        Field field = itemView;
        if (field == null || !field.getDeclaringClass().isInstance(cell)) {
            field = null;
            for (Class<?> type = cell.getClass(); type != null && field == null; type = type.getSuperclass()) {
                for (Field candidate : type.getDeclaredFields()) {
                    if (candidate.getName().equals("itemView")) {
                        field = candidate;
                        break;
                    }
                }
            }
            if (field == null) return null;
            field.setAccessible(true);
            itemView = field;
        }
        Object value = field.get(cell);
        return value instanceof View ? (View) value : null;
    }

    private static void apply(View view, boolean hide) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        ViewGroup.MarginLayoutParams margins = params instanceof ViewGroup.MarginLayoutParams
                ? (ViewGroup.MarginLayoutParams) params : null;
        synchronized (collapsed) {
            int[] original = collapsed.get(view);
            if (hide) {
                if (original == null && params != null) {
                    collapsed.put(view, margins == null
                            ? new int[]{params.width, params.height, view.getVisibility()}
                            : new int[]{params.width, params.height, view.getVisibility(), margins.leftMargin,
                                    margins.topMargin, margins.rightMargin, margins.bottomMargin});
                }
                if (params != null) {
                    params.width = 0;
                    params.height = 0;
                    if (margins != null) margins.setMargins(0, 0, 0, 0);
                    view.setLayoutParams(params);
                }
                view.setVisibility(View.GONE);
                if (!logged) {
                    logged = true;
                    LarptokLog.i("Hide account suggestions: hid a suggestion card");
                }
                return;
            }
            if (original == null) return;
            collapsed.remove(view);
            if (params != null) {
                params.width = original[0];
                params.height = original[1];
                if (margins != null && original.length == 7) {
                    margins.setMargins(original[3], original[4], original[5], original[6]);
                }
                view.setLayoutParams(params);
            }
            view.setVisibility(original[2]);
        }
    }
}
