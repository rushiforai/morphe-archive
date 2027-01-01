package com.crunchyroll.player.presentation.controls;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Insets;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

public class LiquidGlassContinueWatchingMenuHelper {

    private static final String PREF_CW_DISMISSED = "lg_cw_dismissed_prefs";
    private static final String KEY_DISMISSED_IDS = "dismissed_ep_keys_v2";

    private static final int COLOR_POPUP_BG = 0xF0191A1D; // rgba(25, 26, 29, 0.94)
    private static final int COLOR_POPUP_BORDER = 0x2EFFFFFF;
    private static final int COLOR_DIVIDER = 0x22FFFFFF;
    private static final int COLOR_RIPPLE = 0x28FFFFFF;
    private static final int ICON_CHECK = 1;
    private static final int ICON_SHARE = 2;
    private static final int ICON_REMOVE = 3;
    private static final int ICON_PLUS = 4;
    private static final int ICON_PLAY = 5;
    private static final int ICON_SERIES = 6;
    private static final int ICON_PREFS = 7;
    private static final int ICON_DOWNLOAD = 8;

    private static final WeakHashMap<Object, MenuBinding> menuBindings = new WeakHashMap<Object, MenuBinding>();
    private static final WeakHashMap<Object, Object> feedControllerByMenu = new WeakHashMap<Object, Object>();
    private static volatile Context cachedAppContext = null;

    private static class MenuBinding {
        final Object yrProvider; // yr.e
        final Object cardModel;  // or.g (or.r / or.s)
        final List<?> items;     // List<cz0.l>
        MenuBinding(Object yrProvider, Object cardModel, List<?> items) {
            this.yrProvider = yrProvider;
            this.cardModel = cardModel;
            this.items = items;
        }
    }

    public static void cacheContext(Context ctx) {
        if (ctx != null && cachedAppContext == null) {
            Context app = ctx.getApplicationContext();
            cachedAppContext = (app != null) ? app : ctx;
        }
    }

    private static Context resolveAppContext(Context fallback) {
        if (fallback != null) {
            cacheContext(fallback);
            return cachedAppContext;
        }
        if (cachedAppContext != null) return cachedAppContext;
        try {
            Class<?> atClass = Class.forName("android.app.ActivityThread");
            Method currentApp = atClass.getMethod("currentApplication");
            Object app = currentApp.invoke(null);
            if (app instanceof Context) {
                cachedAppContext = (Context) app;
                return cachedAppContext;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    // Hooked from yr/e.smali right before returning List<cz0.l>
    public static synchronized List<?> registerMenu(Object yrProvider, Object cardModel, List<?> items) {
        if (items == null) return null;
        try {
            MenuBinding binding = new MenuBinding(yrProvider, cardModel, items);
            menuBindings.put(items, binding);
            if (!items.isEmpty() && items.get(0) != null) {
                menuBindings.put(items.get(0), binding);
            }
            if (yrProvider != null) {
                feedControllerByMenu.put(yrProvider, getHomeFeedController(yrProvider));
            }
        } catch (Throwable ignored) {}
        return items;
    }

    // Hooked from cz0/h.smali run()
    public static boolean maybeShowPopup(final Context ctx, final List<?> items, final View anchor, final Object dismissState) {
        if (!LiquidGlassFeatures.isCwGlassMenus()) return false;
        if (ctx == null || items == null || anchor == null) return false;
        cacheContext(ctx);

        MenuBinding binding;
        synchronized (LiquidGlassContinueWatchingMenuHelper.class) {
            binding = menuBindings.get(items);
            if (binding == null && !items.isEmpty()) {
                binding = menuBindings.get(items.get(0));
            }
        }
        if (binding == null && !looksLikeContinueWatchingMenu(items)) {
            try {
                return showGenericCz0Menu(ctx, items, anchor, dismissState);
            } catch (Throwable t) {
                android.util.Log.w("LiquidGlassCW", "Failed showing generic cz0 popup", t);
                return false;
            }
        }

        final MenuBinding resolvedBinding = binding;
        try {
            showFloatingPopup(ctx, items, anchor, dismissState, resolvedBinding);
            return true;
        } catch (Throwable t) {
            android.util.Log.w("LiquidGlassCW", "Failed showing CW popup", t);
            return false;
        }
    }

    private static boolean looksLikeContinueWatchingMenu(List<?> items) {
        if (items == null || items.isEmpty()) return false;
        try {
            for (Object item : items) {
                if (item == null) continue;
                Field aField = item.getClass().getField("a");
                Object my0b = aField.get(item);
                if (my0b != null) {
                    String cn = my0b.getClass().getName();
                    if (cn.startsWith("js.b") || cn.startsWith("yr.b")) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static void showFloatingPopup(
            final Context ctx,
            final List<?> items,
            final View anchor,
            final Object dismissState,
            final MenuBinding binding
    ) {
        final float density = ctx.getResources().getDisplayMetrics().density;
        final DisplayMetrics dm = ctx.getResources().getDisplayMetrics();

        final LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClipToOutline(true);

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setShape(GradientDrawable.RECTANGLE);
        cardBg.setColor(COLOR_POPUP_BG);
        cardBg.setCornerRadius(28f * density);
        cardBg.setStroke(Math.max(1, Math.round(1.0f * density)), COLOR_POPUP_BORDER);
        card.setBackground(cardBg);

        int popupW = Math.min(Math.round(220f * density), dm.widthPixels - Math.round(24f * density));
        int vPad = Math.round(6f * density);
        card.setPadding(0, vPad, 0, vPad);

        final PopupWindow popup = createGlassPopupWindow(ctx, card, popupW, density, new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                notifyComposeDismissed(dismissState);
            }
        });

        // 1. Mark as Watched
        View rowWatched = createMenuRow(ctx, density, ICON_CHECK, "Mark as Watched", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                popup.dismiss();
                handleMarkAsWatched(ctx, anchor, items, binding);
            }
        });
        card.addView(rowWatched, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        card.addView(createDivider(ctx, density));

        // 2. Share
        View rowShare = createMenuRow(ctx, density, ICON_SHARE, "Share", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                popup.dismiss();
                handleShare(ctx, anchor, items, binding);
            }
        });
        card.addView(rowShare, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        card.addView(createDivider(ctx, density));

        // 3. Remove
        View rowRemove = createMenuRow(ctx, density, ICON_REMOVE, "Remove", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                popup.dismiss();
                handleRemoveFromContinueWatching(ctx, anchor, items, binding);
            }
        });
        card.addView(rowRemove, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        showGlassCardAtAnchor(popup, card, anchor, popupW, density);
    }

    private static PopupWindow createGlassPopupWindow(
            Context ctx,
            LinearLayout card,
            int popupW,
            float density,
            PopupWindow.OnDismissListener dismissListener
    ) {
        final PopupWindow popup = new PopupWindow(
                card,
                popupW,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true
        );
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setAnimationStyle(0);
        popup.setOutsideTouchable(true);
        popup.setTouchable(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            popup.setElevation(10f * density);
        }
        if (dismissListener != null) {
            popup.setOnDismissListener(dismissListener);
        }
        return popup;
    }

    private static LinearLayout createGlassCard(Context ctx, float density, int popupW) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClipToOutline(true);

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setShape(GradientDrawable.RECTANGLE);
        cardBg.setColor(COLOR_POPUP_BG);
        cardBg.setCornerRadius(28f * density);
        cardBg.setStroke(Math.max(1, Math.round(1.0f * density)), COLOR_POPUP_BORDER);
        card.setBackground(cardBg);

        int vPad = Math.round(6f * density);
        card.setPadding(0, vPad, 0, vPad);
        return card;
    }

    private static void showGlassCardAtAnchor(PopupWindow popup, LinearLayout card, View anchor, int popupW, float density) {
        DisplayMetrics dm = anchor.getResources().getDisplayMetrics();
        int widthSpec = View.MeasureSpec.makeMeasureSpec(popupW, View.MeasureSpec.EXACTLY);
        int heightSpec = View.MeasureSpec.makeMeasureSpec(dm.heightPixels, View.MeasureSpec.AT_MOST);
        card.measure(widthSpec, heightSpec);
        int popupH = card.getMeasuredHeight();

        int[] anchorLoc = new int[2];
        anchor.getLocationInWindow(anchorLoc);
        int anchorW = anchor.getWidth();
        int anchorH = anchor.getHeight();

        int edgeMargin = Math.round(12f * density);
        int topSafe = getStatusBarTop(anchor, density) + Math.round(8f * density);
        int bottomSafe = dm.heightPixels - getNavBarBottom(anchor, density) - Math.round(12f * density);

        int x = anchorLoc[0] + anchorW - popupW;
        int y = anchorLoc[1] + anchorH + Math.round(6f * density);

        if (x + popupW > dm.widthPixels - edgeMargin) {
            x = dm.widthPixels - popupW - edgeMargin;
        }
        if (x < edgeMargin) {
            x = edgeMargin;
        }
        if (y + popupH > bottomSafe) {
            int flippedY = anchorLoc[1] - popupH - Math.round(6f * density);
            if (flippedY >= topSafe) {
                y = flippedY;
            } else {
                y = Math.max(topSafe, bottomSafe - popupH);
            }
        }
        if (y < topSafe) {
            y = topSafe;
        }

        card.setPivotX(popupW * 0.90f);
        card.setPivotY(0f);
        card.setAlpha(0f);
        card.setScaleX(0.92f);
        card.setScaleY(0.92f);

        View tokenView = (anchor.getRootView() != null) ? anchor.getRootView() : anchor;
        popup.showAtLocation(tokenView, Gravity.NO_GRAVITY, x, y);

        card.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(150)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private static boolean showGenericCz0Menu(
            final Context ctx,
            final List<?> items,
            final View anchor,
            final Object dismissState
    ) {
        if (ctx == null || items == null || items.isEmpty() || anchor == null) return false;
        final float density = ctx.getResources().getDisplayMetrics().density;
        final DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        int popupW = Math.min(Math.round(240f * density), dm.widthPixels - Math.round(24f * density));

        final LinearLayout card = createGlassCard(ctx, density, popupW);
        final PopupWindow popup = createGlassPopupWindow(ctx, card, popupW, density, new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                notifyComposeDismissed(dismissState);
            }
        });

        int added = 0;
        for (final Object item : items) {
            if (item == null) continue;
            Object my0b = getFieldValue(item, "a");
            if (my0b == null) continue;
            Object strIdObj = getFieldValue(my0b, "a");
            if (!(strIdObj instanceof Integer)) continue;
            int strId = (Integer) strIdObj;
            String label = null;
            try { label = ctx.getString(strId); } catch (Throwable ignored) {}
            if (TextUtils.isEmpty(label)) continue;

            boolean enabled = !Boolean.FALSE.equals(getFieldValue(my0b, "c"));
            Integer iconRes = null;
            Object iconObj = getFieldValue(my0b, "b");
            if (iconObj instanceof Integer) iconRes = (Integer) iconObj;

            if (added > 0) {
                card.addView(createDivider(ctx, density));
            }
            Drawable iconDr = resolveMenuItemDrawable(ctx, iconRes, label, density);
            View row = createMenuRowWithDrawable(ctx, density, iconDr, label, enabled, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    popup.dismiss();
                    invokeMenuItemLambda(item, anchor);
                }
            });
            card.addView(row, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            added++;
        }

        if (added == 0) return false;
        showGlassCardAtAnchor(popup, card, anchor, popupW, density);
        return true;
    }

    // Hooked from Lmy0/n;->S(Landroid/view/View;)Landroidx/appcompat/widget/a1;
    public static Object maybeShowNativeActionMenu(final Object my0n, final View anchor) {
        if (!LiquidGlassFeatures.isCwGlassMenus()) return null;
        if (my0n == null || anchor == null) return null;
        try {
            final Context ctx = (Context) getFieldValue(my0n, "a");
            List<?> items = (List<?>) getFieldValue(my0n, "b");
            if (ctx == null || items == null || items.isEmpty()) return null;
            cacheContext(ctx);

            final Object onDismiss = getFieldValue(my0n, "d");
            Object presenter = getFieldValue(my0n, "e");
            final Object onItemClick = (presenter != null) ? getFieldValue(presenter, "b") : null;

            final float density = ctx.getResources().getDisplayMetrics().density;
            final DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
            int popupW = Math.min(Math.round(240f * density), dm.widthPixels - Math.round(24f * density));

            final LinearLayout card = createGlassCard(ctx, density, popupW);
            final PopupWindow popup = createGlassPopupWindow(ctx, card, popupW, density, new PopupWindow.OnDismissListener() {
                @Override
                public void onDismiss() {
                    if (onDismiss != null) {
                        try { onDismiss.getClass().getMethod("invoke").invoke(onDismiss); } catch (Throwable ignored) {}
                    }
                }
            });

            int added = 0;
            for (final Object my0b : items) {
                if (my0b == null) continue;
                Object strIdObj = getFieldValue(my0b, "a");
                if (!(strIdObj instanceof Integer)) continue;
                String label = null;
                try { label = ctx.getString((Integer) strIdObj); } catch (Throwable ignored) {}
                if (TextUtils.isEmpty(label)) continue;

                boolean enabled = !Boolean.FALSE.equals(getFieldValue(my0b, "c"));
                Integer iconRes = null;
                Object iconObj = getFieldValue(my0b, "b");
                if (iconObj instanceof Integer) iconRes = (Integer) iconObj;

                if (added > 0) {
                    card.addView(createDivider(ctx, density));
                }
                Drawable iconDr = resolveMenuItemDrawable(ctx, iconRes, label, density);
                View row = createMenuRowWithDrawable(ctx, density, iconDr, label, enabled, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        popup.dismiss();
                        if (onItemClick != null) {
                            try { onItemClick.getClass().getMethod("invoke", Object.class).invoke(onItemClick, my0b); } catch (Throwable ignored) {}
                        }
                    }
                });
                card.addView(row, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                ));
                added++;
            }

            if (added == 0) return null;
            showGlassCardAtAnchor(popup, card, anchor, popupW, density);

            // Return an unshown androidx.appcompat.widget.b1/a1 dummy so callers never NPE
            try {
                Class<?> popCls;
                try {
                    popCls = Class.forName("androidx.appcompat.widget.b1");
                } catch (Throwable ignored) {
                    popCls = Class.forName("androidx.appcompat.widget.a1");
                }
                Constructor<?> c = popCls.getConstructor(Context.class, View.class);
                return c.newInstance(ctx, anchor);
            } catch (Throwable ignored) {
                return null;
            }
        } catch (Throwable t) {
            android.util.Log.w("LiquidGlassCW", "maybeShowNativeActionMenu failed", t);
            return null;
        }
    }

    // Hooked from Lyo0/a;->show()V
    public static boolean maybeShowUiModelMenu(final Object yo0a) {
        if (!LiquidGlassFeatures.isCwGlassMenus()) return false;
        if (yo0a == null) return false;
        try {
            final Context ctx = (Context) getFieldValue(yo0a, "a");
            final View anchor = (View) getFieldValue(yo0a, "b");
            Object presenter = getFieldValue(yo0a, "f");
            if (ctx == null || anchor == null || presenter == null) return false;
            cacheContext(ctx);

            Object uiModel = getFieldValue(presenter, "a");
            final Object onItemClick = getFieldValue(presenter, "d");
            if (uiModel == null || onItemClick == null) return false;

            List<?> entries = (List<?>) getFieldValue(uiModel, "a");
            String headerTitle = (String) getFieldValue(uiModel, "b");
            if (entries == null || entries.isEmpty()) return false;

            final float density = ctx.getResources().getDisplayMetrics().density;
            final DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
            int popupW = Math.min(Math.round(256f * density), dm.widthPixels - Math.round(24f * density));

            final LinearLayout card = createGlassCard(ctx, density, popupW);
            final PopupWindow popup = createGlassPopupWindow(ctx, card, popupW, density, null);

            if (!TextUtils.isEmpty(headerTitle)) {
                TextView titleTv = new TextView(ctx);
                titleTv.setText(headerTitle);
                titleTv.setTextColor(Color.parseColor("#B3FFFFFF"));
                titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                titleTv.setMaxLines(2);
                titleTv.setEllipsize(TextUtils.TruncateAt.END);
                int hPad = Math.round(18f * density);
                int vPad = Math.round(10f * density);
                titleTv.setPadding(hPad, vPad, hPad, Math.round(8f * density));
                card.addView(titleTv, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                ));
                card.addView(createDivider(ctx, density));
            }

            int added = 0;
            for (final Object my0a : entries) {
                if (my0a == null) continue;
                Object my0b = getFieldValue(my0a, "a");
                if (my0b == null) continue;
                Object strIdObj = getFieldValue(my0b, "a");
                if (!(strIdObj instanceof Integer)) continue;
                String label = null;
                try { label = ctx.getString((Integer) strIdObj); } catch (Throwable ignored) {}
                if (TextUtils.isEmpty(label)) continue;

                boolean enabled = !Boolean.FALSE.equals(getFieldValue(my0b, "c"));
                Integer iconRes = null;
                Object iconObj = getFieldValue(my0b, "b");
                if (iconObj instanceof Integer) iconRes = (Integer) iconObj;

                if (added > 0) {
                    card.addView(createDivider(ctx, density));
                }
                Drawable iconDr = resolveMenuItemDrawable(ctx, iconRes, label, density);
                View row = createMenuRowWithDrawable(ctx, density, iconDr, label, enabled, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        popup.dismiss();
                        try { onItemClick.getClass().getMethod("invoke", Object.class).invoke(onItemClick, my0a); } catch (Throwable ignored) {}
                    }
                });
                card.addView(row, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                ));
                added++;
            }

            if (added == 0) return false;
            showGlassCardAtAnchor(popup, card, anchor, popupW, density);
            return true;
        } catch (Throwable t) {
            android.util.Log.w("LiquidGlassCW", "maybeShowUiModelMenu failed", t);
            return false;
        }
    }

    private static Drawable resolveMenuItemDrawable(Context ctx, Integer iconRes, String label, float density) {
        String lower = (label != null) ? label.toLowerCase() : "";
        if (lower.contains("watched")) {
            return new MinimalMenuIconDrawable(ICON_CHECK, density);
        }
        if (lower.contains("share")) {
            return new MinimalMenuIconDrawable(ICON_SHARE, density);
        }
        if (lower.contains("remove") || lower.contains("delete")) {
            return new MinimalMenuIconDrawable(ICON_REMOVE, density);
        }
        if (lower.contains("watchlist") || lower.contains("crunchylist")) {
            return new MinimalMenuIconDrawable(ICON_PLUS, density);
        }
        if (lower.contains("watch now") || lower.contains("play")) {
            return new MinimalMenuIconDrawable(ICON_PLAY, density);
        }
        if (lower.contains("series")) {
            return new MinimalMenuIconDrawable(ICON_SERIES, density);
        }
        if (lower.contains("preference") || lower.contains("setting")) {
            return new MinimalMenuIconDrawable(ICON_PREFS, density);
        }
        if (lower.contains("download")) {
            return new MinimalMenuIconDrawable(ICON_DOWNLOAD, density);
        }
        if (iconRes != null && iconRes != 0) {
            try {
                Drawable d = ctx.getDrawable(iconRes);
                if (d != null) {
                    d = d.mutate();
                    d.setTint(Color.WHITE);
                    return d;
                }
            } catch (Throwable ignored) {}
        }
        return new MinimalMenuIconDrawable(ICON_SERIES, density);
    }

    private static View createDivider(Context ctx, float density) {
        View div = new View(ctx);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, Math.round(0.75f * density))
        );
        lp.leftMargin = Math.round(14f * density);
        lp.rightMargin = Math.round(14f * density);
        div.setLayoutParams(lp);
        div.setBackgroundColor(COLOR_DIVIDER);
        return div;
    }

    private static View createMenuRow(Context ctx, float density, int iconType, String label, View.OnClickListener listener) {
        return createMenuRowWithDrawable(ctx, density, new MinimalMenuIconDrawable(iconType, density), label, true, listener);
    }

    private static View createMenuRowWithDrawable(
            Context ctx,
            float density,
            Drawable iconDrawable,
            String label,
            boolean enabled,
            View.OnClickListener listener
    ) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(Math.round(50f * density));
        int hPad = Math.round(18f * density);
        int vPad = Math.round(12f * density);
        row.setPadding(hPad, vPad, hPad, vPad);
        row.setClickable(enabled);
        row.setEnabled(enabled);
        row.setAlpha(enabled ? 1.0f : 0.45f);
        row.setFocusable(false);

        RippleDrawable ripple = new RippleDrawable(
                ColorStateList.valueOf(COLOR_RIPPLE),
                null,
                new ColorDrawable(Color.WHITE)
        );
        row.setBackground(ripple);

        ImageView icon = new ImageView(ctx);
        int iconSize = Math.round(22f * density);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(iconSize, iconSize);
        ilp.rightMargin = Math.round(14f * density);
        icon.setLayoutParams(ilp);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setImageDrawable(iconDrawable);
        row.addView(icon);

        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setIncludeFontPadding(false);
        row.addView(tv, new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1.0f
        ));

        if (enabled && listener != null) {
            row.setOnClickListener(listener);
        }
        return row;
    }

    private static class MinimalMenuIconDrawable extends Drawable {
        private final int type;
        private final Paint strokePaint;
        private final Paint fillPaint;

        MinimalMenuIconDrawable(int type, float density) {
            this.type = type;
            this.strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            this.strokePaint.setColor(Color.WHITE);
            this.strokePaint.setStyle(Paint.Style.STROKE);
            this.strokePaint.setStrokeCap(Paint.Cap.ROUND);
            this.strokePaint.setStrokeJoin(Paint.Join.ROUND);
            this.strokePaint.setStrokeWidth(Math.max(1.5f, 1.85f * density));

            this.fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            this.fillPaint.setColor(Color.WHITE);
            this.fillPaint.setStyle(Paint.Style.FILL);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float w = b.width();
            float h = b.height();
            if (w <= 0 || h <= 0) return;
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float s = Math.min(w, h);

            if (type == ICON_CHECK) {
                Path p = new Path();
                p.moveTo(cx - s * 0.30f, cy + s * 0.02f);
                p.lineTo(cx - s * 0.08f, cy + s * 0.24f);
                p.lineTo(cx + s * 0.32f, cy - s * 0.22f);
                canvas.drawPath(p, strokePaint);
            } else if (type == ICON_SHARE) {
                float rNode = s * 0.115f;
                float lx = cx - s * 0.25f;
                float rx = cx + s * 0.24f;
                float ty = cy - s * 0.26f;
                float by = cy + s * 0.26f;

                canvas.drawLine(lx + rNode * 0.65f, cy - rNode * 0.35f, rx - rNode * 0.65f, ty + rNode * 0.35f, strokePaint);
                canvas.drawLine(lx + rNode * 0.65f, cy + rNode * 0.35f, rx - rNode * 0.65f, by - rNode * 0.35f, strokePaint);

                canvas.drawCircle(lx, cy, rNode, strokePaint);
                canvas.drawCircle(rx, ty, rNode, strokePaint);
                canvas.drawCircle(rx, by, rNode, strokePaint);
            } else if (type == ICON_REMOVE) {
                float rad = s * 0.38f;
                canvas.drawCircle(cx, cy, rad, strokePaint);
                canvas.drawLine(cx - s * 0.18f, cy, cx + s * 0.18f, cy, strokePaint);
            } else if (type == ICON_PLUS) {
                canvas.drawLine(cx - s * 0.28f, cy, cx + s * 0.28f, cy, strokePaint);
                canvas.drawLine(cx, cy - s * 0.28f, cx, cy + s * 0.28f, strokePaint);
            } else if (type == ICON_PLAY) {
                Path p = new Path();
                p.moveTo(cx - s * 0.18f, cy - s * 0.28f);
                p.lineTo(cx + s * 0.28f, cy);
                p.lineTo(cx - s * 0.18f, cy + s * 0.28f);
                p.close();
                canvas.drawPath(p, strokePaint);
            } else if (type == ICON_SERIES) {
                float lx = cx - s * 0.26f;
                float rx = cx + s * 0.26f;
                canvas.drawLine(lx, cy - s * 0.22f, rx, cy - s * 0.22f, strokePaint);
                canvas.drawLine(lx, cy, rx, cy, strokePaint);
                canvas.drawLine(lx, cy + s * 0.22f, rx, cy + s * 0.22f, strokePaint);
            } else if (type == ICON_PREFS) {
                float rad = s * 0.17f;
                canvas.drawCircle(cx, cy, rad, strokePaint);
                float rIn = s * 0.24f;
                float rOut = s * 0.36f;
                for (int a = 0; a < 360; a += 60) {
                    double r = Math.toRadians(a);
                    canvas.drawLine(
                            cx + rIn * (float) Math.cos(r), cy + rIn * (float) Math.sin(r),
                            cx + rOut * (float) Math.cos(r), cy + rOut * (float) Math.sin(r),
                            strokePaint);
                }
            } else if (type == ICON_DOWNLOAD) {
                // Crisp minimal downward arrow + rounded bottom tray
                canvas.drawLine(cx, cy - s * 0.30f, cx, cy + s * 0.14f, strokePaint);
                Path arrow = new Path();
                arrow.moveTo(cx - s * 0.18f, cy - s * 0.02f);
                arrow.lineTo(cx, cy + s * 0.16f);
                arrow.lineTo(cx + s * 0.18f, cy - s * 0.02f);
                canvas.drawPath(arrow, strokePaint);

                Path tray = new Path();
                tray.moveTo(cx - s * 0.30f, cy + s * 0.16f);
                tray.lineTo(cx - s * 0.30f, cy + s * 0.26f);
                tray.quadTo(cx - s * 0.30f, cy + s * 0.31f, cx - s * 0.23f, cy + s * 0.31f);
                tray.lineTo(cx + s * 0.23f, cy + s * 0.31f);
                tray.quadTo(cx + s * 0.30f, cy + s * 0.31f, cx + s * 0.30f, cy + s * 0.26f);
                tray.lineTo(cx + s * 0.30f, cy + s * 0.16f);
                canvas.drawPath(tray, strokePaint);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            strokePaint.setAlpha(alpha);
            fillPaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            strokePaint.setColorFilter(colorFilter);
            fillPaint.setColorFilter(colorFilter);
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static void notifyComposeDismissed(Object dismissState) {
        if (dismissState == null) return;
        try {
            Method m = dismissState.getClass().getMethod("setValue", Object.class);
            m.invoke(dismissState, Boolean.FALSE);
            return;
        } catch (Throwable ignored) {}
        try {
            Method m = dismissState.getClass().getMethod("invoke", Object.class);
            m.invoke(dismissState, Boolean.FALSE);
        } catch (Throwable ignored) {}
    }

    private static Object getCardPanel(Object cardModel) {
        if (cardModel == null) return null;
        // Crunchyroll 3.132.2: Lzr/f;->g() returns Panel, while f() returns boolean!
        for (String name : new String[] { "g", "f" }) {
            Object candidate = invokeNoArg(cardModel, name);
            if (candidate != null && !(candidate instanceof Boolean)) {
                return candidate;
            }
        }
        return null;
    }

    private static void handleMarkAsWatched(Context ctx, View anchor, List<?> items, MenuBinding binding) {
        boolean invoked = false;
        if (items != null && !items.isEmpty()) {
            invoked = invokeMenuItemLambda(items.get(0), anchor);
        }

        if (!invoked) {
            try {
                if (binding != null && binding.yrProvider != null && binding.cardModel != null) {
                    Object yrK = getFieldValue(binding.yrProvider, "a");
                    Object uvI = getFieldValue(yrK, "e");
                    Object panel = getCardPanel(binding.cardModel);
                    if (uvI != null && panel != null) {
                        String panelId = (String) invokeNoArg(panel, "getId");
                        // 1. Crunchyroll 3.132.2: dn0.p0, uq0.a, dj0.a, jw.a, jw.h.u(jw.a)
                        try {
                            Class<?> epHelper = Class.forName("dn0.p0");
                            String epId = (String) epHelper.getMethod("a", panel.getClass()).invoke(null, panel);
                            Class<?> itemCls = Class.forName("uq0.a");
                            Constructor<?> itemCtor = itemCls.getConstructor(String.class, String.class);
                            Object itemObj = itemCtor.newInstance(panelId, epId);
                            List<?> batch = Collections.singletonList(itemObj);

                            Class<?> trackHelper = Class.forName("dj0.a");
                            Object tracking = trackHelper.getMethod("a", panel.getClass()).invoke(null, panel);

                            Class<?> reqCls = Class.forName("jw.a");
                            Constructor<?> reqCtor = reqCls.getConstructors()[0];
                            Object req = reqCtor.newInstance(batch, tracking);
                            Method uMethod = uvI.getClass().getMethod("u", reqCls);
                            uMethod.invoke(uvI, req);
                            invoked = true;
                        } catch (Throwable ignored0) {
                            try {
                                Class<?> hl0 = Class.forName("an0.q0");
                                String epId = (String) hl0.getMethod("a", panel.getClass()).invoke(null, panel);
                                Class<?> ro0aClass = Class.forName("rq0.a");
                                Constructor<?> ro0Ctor = ro0aClass.getConstructor(String.class, String.class);
                                Object ro0Obj = ro0Ctor.newInstance(panelId, epId);
                                List<?> batch = Collections.singletonList(ro0Obj);

                                Class<?> th0 = Class.forName("aj0.a");
                                Object tracking = th0.getMethod("a", panel.getClass()).invoke(null, panel);

                                Class<?> uvaClass = Class.forName("iw.a");
                                Constructor<?> uvaCtor = uvaClass.getConstructors()[0];
                                Object uvA = uvaCtor.newInstance(batch, tracking);
                                Method c2 = uvI.getClass().getMethod("c2", uvaClass);
                                c2.invoke(uvI, uvA);
                                invoked = true;
                            } catch (Throwable ignored) {
                                Class<?> hl0 = Class.forName("hl0.m0");
                                String epId = (String) hl0.getMethod("a", panel.getClass()).invoke(null, panel);
                                Class<?> ro0aClass = Class.forName("ro0.a");
                                Constructor<?> ro0Ctor = ro0aClass.getConstructor(String.class, String.class);
                                Object ro0Obj = ro0Ctor.newInstance(panelId, epId);
                                List<?> batch = Collections.singletonList(ro0Obj);

                                Class<?> th0 = Class.forName("th0.a");
                                Object tracking = th0.getMethod("a", panel.getClass()).invoke(null, panel);

                                Class<?> uvaClass = Class.forName("uv.a");
                                Constructor<?> uvaCtor = uvaClass.getConstructors()[0];
                                Object uvA = uvaCtor.newInstance(batch, tracking);
                                Method k2 = uvI.getClass().getMethod("k2", uvaClass);
                                k2.invoke(uvI, uvA);
                                invoked = true;
                            }
                        }
                    }
                }
            } catch (Throwable t) {
                android.util.Log.w("LiquidGlassCW", "Direct markAsWatched failed", t);
            }
        }

        // Optimistically set progress to 100% / fully watched in HomeFeedController immediately
        if (binding != null) {
            updateHomeFeedContinueWatching(binding.yrProvider, binding.cardModel, false);
        }
    }

    private static void handleShare(Context ctx, View anchor, List<?> items, MenuBinding binding) {
        boolean shared = false;
        try {
            if (binding != null && binding.yrProvider != null && binding.cardModel != null) {
                Object yrK = getFieldValue(binding.yrProvider, "a");
                Object panel = getCardPanel(binding.cardModel);
                if (yrK != null && panel != null) {
                    for (Method m : yrK.getClass().getMethods()) {
                        if (m.getName().equals("c") && m.getParameterTypes().length == 1
                                && m.getParameterTypes()[0].isAssignableFrom(panel.getClass())) {
                            m.invoke(yrK, panel);
                            shared = true;
                            break;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}

        if (!shared && items != null && items.size() >= 2) {
            shared = invokeMenuItemLambda(items.get(1), anchor);
        }

        if (!shared && binding != null && binding.cardModel != null) {
            try {
                Object panel = getCardPanel(binding.cardModel);
                String title = (panel != null) ? (String) invokeNoArg(panel, "getTitle") : null;
                if (TextUtils.isEmpty(title)) {
                    title = (String) invokeNoArg(binding.cardModel, "getTitle");
                }
                String id = (panel != null) ? (String) invokeNoArg(panel, "getId") : null;
                String slug = (panel != null) ? (String) invokeNoArg(panel, "getSlugTitle") : null;
                String url = (!TextUtils.isEmpty(id))
                        ? ("https://www.crunchyroll.com/watch/" + id + (!TextUtils.isEmpty(slug) ? "/" + slug : ""))
                        : "https://www.crunchyroll.com";
                String text = (!TextUtils.isEmpty(title) ? title + "\n" : "") + url;
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("text/plain");
                send.putExtra(Intent.EXTRA_SUBJECT, title != null ? title : "Crunchyroll");
                send.putExtra(Intent.EXTRA_TEXT, text);
                Intent chooser = Intent.createChooser(send, "Share");
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(chooser);
            } catch (Throwable ignored) {}
        }
    }

    private static void handleRemoveFromContinueWatching(Context ctx, View anchor, List<?> items, MenuBinding binding) {
        if (binding == null || binding.cardModel == null) return;
        try {
            Object panel = getCardPanel(binding.cardModel);
            Set<String> keysToDismiss = extractKeysFromCard(binding.cardModel, panel);
            if (!keysToDismiss.isEmpty()) {
                addDismissedKeys(ctx, keysToDismiss);
            }
            updateHomeFeedContinueWatching(binding.yrProvider, binding.cardModel, true);
        } catch (Throwable t) {
            android.util.Log.w("LiquidGlassCW", "Remove from CW failed", t);
        }
    }

    private static boolean invokeMenuItemLambda(Object item, View anchor) {
        if (item == null || anchor == null) return false;
        try {
            Object lambda = getFieldValue(item, "b");
            if (lambda != null) {
                Method inv = lambda.getClass().getMethod("invoke", Object.class);
                inv.invoke(lambda, anchor);
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static Object getHomeFeedController(Object yrProvider) {
        try {
            Object yrK = getFieldValue(yrProvider, "a");
            if (yrK != null) {
                return getFieldValue(yrK, "a");
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static void updateHomeFeedContinueWatching(Object yrProvider, Object cardModel, boolean removeItem) {
        if (yrProvider == null || cardModel == null) return;
        try {
            Object feedController = getHomeFeedController(yrProvider);
            if (feedController == null) {
                feedController = feedControllerByMenu.get(yrProvider);
            }
            if (feedController == null) return;

            Object stateFlow = getFieldValue(feedController, "r");
            if (stateFlow == null) return;
            Object b3 = stateFlow.getClass().getMethod("getValue").invoke(stateFlow);
            if (b3 == null) return;

            List<?> origFeedItems = (List<?>) getFieldValue(b3, "a");
            if (origFeedItems == null) return;

            Object targetPanel = getCardPanel(cardModel);
            Set<String> targetKeys = extractKeysFromCard(cardModel, targetPanel);
            if (targetKeys.isEmpty()) return;

            ArrayList<Object> newFeedItems = new ArrayList<Object>(origFeedItems.size());
            boolean changed = false;

            for (Object feedItem : origFeedItems) {
                if (feedItem != null && (feedItem.getClass().getName().equals("ir.a$e") || feedItem.getClass().getName().equals("xq.a$e"))) {
                    ArrayList<?> cwEntries = (ArrayList<?>) getFieldValue(feedItem, "d");
                    if (cwEntries != null) {
                        ArrayList<Object> updatedEntries = new ArrayList<Object>(cwEntries.size());
                        for (Object fmB : cwEntries) {
                            if (fmB == null) continue;
                            Object bmF = getFieldValue(fmB, "a");
                            if (matchesKeys(bmF, targetKeys)) {
                                changed = true;
                                if (removeItem) {
                                    // Skip item -> removed only from Continue Watching carousel
                                    continue;
                                } else {
                                    // Optimistic Mark as Watched -> progress = 100% (playhead = duration), fullyWatched = true
                                    long dur = getDurationSec(bmF);
                                    Object updatedFmB = cloneFmBWatched(fmB, bmF, dur);
                                    updatedEntries.add(updatedFmB != null ? updatedFmB : fmB);
                                    continue;
                                }
                            }
                            updatedEntries.add(fmB);
                        }
                        if (changed) {
                            if (removeItem && updatedEntries.isEmpty()) {
                                // Drop empty Continue Watching section so no blank header remains
                                continue;
                            }
                            String id = (String) getFieldValue(feedItem, "a");
                            String title = (String) getFieldValue(feedItem, "b");
                            String analyticsId = (String) getFieldValue(feedItem, "c");
                            Constructor<?> xqeCtor = feedItem.getClass().getConstructor(
                                    String.class, String.class, String.class, ArrayList.class);
                            newFeedItems.add(xqeCtor.newInstance(id, title, analyticsId, updatedEntries));
                            continue;
                        }
                    }
                }
                newFeedItems.add(feedItem);
            }

            if (!changed) return;

            Object newB3 = constructB3Copy(b3, newFeedItems);
            if (newB3 != null) {
                Method nMethod = null;
                for (Method m : stateFlow.getClass().getMethods()) {
                    if (m.getName().equals("n") && m.getParameterTypes().length == 2) {
                        nMethod = m;
                        break;
                    }
                }
                if (nMethod != null) {
                    nMethod.invoke(stateFlow, null, newB3);
                } else {
                    Method dMethod = stateFlow.getClass().getMethod("d", Object.class, Object.class);
                    dMethod.invoke(stateFlow, b3, newB3);
                }
            }
        } catch (Throwable t) {
            android.util.Log.w("LiquidGlassCW", "updateHomeFeedContinueWatching failed", t);
        }
    }

    // Hooked by Ler/b3;->reorderFeedBelowHero(Ljava/util/List;)Ljava/util/List;
    @SuppressWarnings("unchecked")
    public static List filterContinueWatchingList(List feedItems) {
        if (!LiquidGlassFeatures.isCwDismissFilter()) return feedItems;
        if (feedItems == null || feedItems.isEmpty()) return feedItems;
        try {
            Context ctx = resolveAppContext(null);
            if (ctx == null) return feedItems;
            Set<String> dismissed = getDismissedKeys(ctx);
            if (dismissed.isEmpty()) return feedItems;

            boolean modified = false;
            ArrayList<Object> out = new ArrayList<Object>(feedItems.size());
            for (Object item : feedItems) {
                if (item != null && (item.getClass().getName().equals("ir.a$e") || item.getClass().getName().equals("xq.a$e"))) {
                    ArrayList<?> cwEntries = (ArrayList<?>) getFieldValue(item, "d");
                    if (cwEntries != null && !cwEntries.isEmpty()) {
                        ArrayList<Object> filteredEntries = new ArrayList<Object>(cwEntries.size());
                        boolean shelfModified = false;
                        for (Object fmB : cwEntries) {
                            Object bmF = (fmB != null) ? getFieldValue(fmB, "a") : null;
                            if (matchesKeys(bmF, dismissed)) {
                                shelfModified = true;
                                modified = true;
                                continue;
                            }
                            filteredEntries.add(fmB);
                        }
                        if (shelfModified) {
                            if (filteredEntries.isEmpty()) {
                                // Never emit an empty Continue Watching section header with 0 cards
                                continue;
                            }
                            String id = (String) getFieldValue(item, "a");
                            String title = (String) getFieldValue(item, "b");
                            String analyticsId = (String) getFieldValue(item, "c");
                            Constructor<?> xqeCtor = item.getClass().getConstructor(
                                    String.class, String.class, String.class, ArrayList.class);
                            out.add(xqeCtor.newInstance(id, title, analyticsId, filteredEntries));
                            continue;
                        }
                    }
                }
                out.add(item);
            }
            return modified ? out : feedItems;
        } catch (Throwable t) {
            return feedItems;
        }
    }

    // Called from LiquidGlassHelper when a user explicitly starts playing an episode/series again
    public static void clearDismissedForPlayback(Context ctx, String... ids) {
        if (!LiquidGlassFeatures.isCwDismissFilter()) return;
        if (ctx == null || ids == null || ids.length == 0) return;
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREF_CW_DISMISSED, Context.MODE_PRIVATE);
            Set<String> current = new HashSet<String>(prefs.getStringSet(KEY_DISMISSED_IDS, Collections.<String>emptySet()));
            boolean removed = false;
            for (String id : ids) {
                if (TextUtils.isEmpty(id)) continue;
                String[] candidates = { id, "p:" + id, "st:" + id, "sn:" + id, "ss:" + id, "ps:" + id };
                for (String key : candidates) {
                    if (current.remove(key)) {
                        removed = true;
                    }
                }
            }
            if (removed) {
                prefs.edit().putStringSet(KEY_DISMISSED_IDS, current).apply();
            }
        } catch (Throwable ignored) {}
    }

    private static Set<String> getDismissedKeys(Context ctx) {
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREF_CW_DISMISSED, Context.MODE_PRIVATE);
            Set<String> set = prefs.getStringSet(KEY_DISMISSED_IDS, null);
            return (set != null) ? new HashSet<String>(set) : Collections.<String>emptySet();
        } catch (Throwable ignored) {
            return Collections.emptySet();
        }
    }

    private static void addDismissedKeys(Context ctx, Set<String> newKeys) {
        if (ctx == null || newKeys == null || newKeys.isEmpty()) return;
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREF_CW_DISMISSED, Context.MODE_PRIVATE);
            Set<String> merged = new HashSet<String>(prefs.getStringSet(KEY_DISMISSED_IDS, Collections.<String>emptySet()));
            merged.addAll(newKeys);
            prefs.edit().putStringSet(KEY_DISMISSED_IDS, merged).apply();
        } catch (Throwable ignored) {}
    }

    private static Set<String> extractKeysFromCard(Object cardModel, Object panel) {
        Set<String> keys = new HashSet<String>();
        try {
            if (panel != null) {
                String pid = (String) invokeNoArg(panel, "getId");
                if (!TextUtils.isEmpty(pid)) keys.add("p:" + pid);
                String pSlug = (String) invokeNoArg(panel, "getSlugTitle");
                if (!TextUtils.isEmpty(pSlug)) keys.add("ps:" + pSlug);
            }
        } catch (Throwable ignored) {}
        return keys;
    }

    private static boolean matchesKeys(Object bmF, Set<String> keys) {
        if (bmF == null || keys == null || keys.isEmpty()) return false;
        try {
            String contentId = (String) getFieldValue(bmF, "a");
            if (!TextUtils.isEmpty(contentId) && keys.contains("p:" + contentId)) return true;

            String cls = bmF.getClass().getName();
            if (cls.equals("mm.f$a")) {
                // Crunchyroll 3.132.2 EpisodeContentItem: c = parentId, d = parentTitle
                Object parentTitleObj = getFieldValue(bmF, "d");
                if (parentTitleObj instanceof String && !TextUtils.isEmpty((String) parentTitleObj) && keys.contains("st:" + parentTitleObj)) return true;
                Object parentIdObj = getFieldValue(bmF, "c");
                if (parentIdObj instanceof String && !TextUtils.isEmpty((String) parentIdObj) && keys.contains("sn:" + parentIdObj)) return true;
            } else if (cls.equals("mm.f$b")) {
                // Crunchyroll 3.132.2 MovieContentItem: b = title, d = parentTitle
                Object titleObj = getFieldValue(bmF, "b");
                if (titleObj instanceof String && !TextUtils.isEmpty((String) titleObj) && keys.contains("st:" + titleObj)) return true;
            } else if (cls.equals("lm.f$a") || cls.equals("bm.f$a")) {
                String seriesTitle = (String) getFieldValue(bmF, "i");
                if (!TextUtils.isEmpty(seriesTitle) && keys.contains("st:" + seriesTitle)) return true;
                String seasonId = (String) getFieldValue(bmF, "k");
                if (!TextUtils.isEmpty(seasonId) && keys.contains("sn:" + seasonId)) return true;
            } else if (cls.equals("lm.f$b") || cls.equals("bm.f$b")) {
                String movieTitle = (String) getFieldValue(bmF, "b");
                if (!TextUtils.isEmpty(movieTitle) && keys.contains("st:" + movieTitle)) return true;
            }

            Object panel = null;
            try {
                // Crunchyroll 3.132.2: vm.b.a(mm.c) -> Panel
                panel = Class.forName("vm.b").getMethod("a", Class.forName("mm.c")).invoke(null, bmF);
            } catch (Throwable ignored0) {
                try {
                    panel = Class.forName("vm.c").getMethod("a", Class.forName("lm.c")).invoke(null, bmF);
                } catch (Throwable ignored) {
                    try {
                        panel = Class.forName("lm.b").getMethod("a", Class.forName("bm.c")).invoke(null, bmF);
                    } catch (Throwable ignored2) {}
                }
            }
            if (panel != null) {
                String pid = (String) invokeNoArg(panel, "getId");
                if (!TextUtils.isEmpty(pid) && keys.contains("p:" + pid)) return true;
                String pSlug = (String) invokeNoArg(panel, "getSlugTitle");
                if (!TextUtils.isEmpty(pSlug) && keys.contains("ps:" + pSlug)) return true;
                Object epMeta = invokeNoArg(panel, "getEpisodeMetadata");
                if (epMeta != null) {
                    String seasonId = (String) invokeNoArg(epMeta, "getSeasonId");
                    if (!TextUtils.isEmpty(seasonId) && keys.contains("sn:" + seasonId)) return true;
                    String sSlug = (String) invokeNoArg(epMeta, "getSeriesSlugTitle");
                    if (!TextUtils.isEmpty(sSlug) && keys.contains("ss:" + sSlug)) return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static long getDurationSec(Object bmF) {
        try {
            Object val = getFieldValue(bmF, "f");
            if (val instanceof Long) return (Long) val;
        } catch (Throwable ignored) {}
        return 0L;
    }

    private static Object cloneFmBWatched(Object fmB, Object bmF, long durSec) {
        try {
            long playhead = (durSec > 0L) ? durSec : 1L;
            Class<?> fCls = null;
            for (String clsName : new String[] { "mm.f", "lm.f", "bm.f" }) {
                try {
                    fCls = Class.forName(clsName);
                    break;
                } catch (Throwable ignored) {}
            }
            if (fCls == null) return null;
            Constructor<?> ctor = fmB.getClass().getConstructor(
                    fCls, long.class, boolean.class, boolean.class);
            return ctor.newInstance(bmF, playhead, Boolean.TRUE, Boolean.FALSE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object constructB3Copy(Object b3, List<?> newList) {
        try {
            Object fB = getFieldValue(b3, "b");
            Object fC = getFieldValue(b3, "c");
            boolean fD = Boolean.TRUE.equals(getFieldValue(b3, "d"));
            boolean fE = Boolean.TRUE.equals(getFieldValue(b3, "e"));
            boolean fF = Boolean.TRUE.equals(getFieldValue(b3, "f"));
            Object fG = getFieldValue(b3, "g");
            Object fH = getFieldValue(b3, "h");
            Object fI = getFieldValue(b3, "i");
            Object fJ = getFieldValue(b3, "j");

            for (Constructor<?> c : b3.getClass().getConstructors()) {
                if (c.getParameterTypes().length == 10) {
                    return c.newInstance(newList, fB, fC, fD, fE, fF, fG, fH, fI, fJ);
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static int getStatusBarTop(View anchor, float density) {
        if (anchor == null) return Math.round(24f * density);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowInsets wi = anchor.getRootWindowInsets();
                if (wi != null) {
                    Insets insets = wi.getInsets(WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout());
                    return insets.top;
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                WindowInsets wi = anchor.getRootWindowInsets();
                if (wi != null) return wi.getSystemWindowInsetTop();
            }
        } catch (Throwable ignored) {}
        return Math.round(24f * density);
    }

    private static int getNavBarBottom(View anchor, float density) {
        if (anchor == null) return Math.round(24f * density);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowInsets wi = anchor.getRootWindowInsets();
                if (wi != null) {
                    Insets insets = wi.getInsets(WindowInsets.Type.navigationBars());
                    return insets.bottom;
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                WindowInsets wi = anchor.getRootWindowInsets();
                if (wi != null) return wi.getSystemWindowInsetBottom();
            }
        } catch (Throwable ignored) {}
        return 0;
    }

    private static Object getFieldValue(Object target, String name) {
        if (target == null || name == null) return null;
        Class<?> c = target.getClass();
        while (c != null) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException ignored) {
                c = c.getSuperclass();
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    private static Object invokeNoArg(Object target, String name) {
        if (target == null || name == null) return null;
        try {
            Method m = target.getClass().getMethod(name);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
