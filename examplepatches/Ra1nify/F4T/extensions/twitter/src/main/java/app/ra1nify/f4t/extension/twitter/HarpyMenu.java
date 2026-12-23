package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.List;

/**
 * Self-drawn Harpy popup menu aligned with rby_popup_menu tokens:
 * 12dp corners, zero elevation, solidCard1 surface, 48dp row height, ripple rows.
 */
final class HarpyMenu {

    static final class Item {
        final HarpyIcons.Icon icon;
        final CharSequence label;
        final boolean selected;
        final boolean destructive;
        final Runnable action;

        Item(HarpyIcons.Icon icon, CharSequence label, boolean selected,
             boolean destructive, Runnable action) {
            this.icon = icon;
            this.label = label;
            this.selected = selected;
            this.destructive = destructive;
            this.action = action;
        }
    }

    private static WeakReference<PopupWindow> activeMenu;

    private HarpyMenu() {
    }

    static boolean dismissActive() {
        WeakReference<PopupWindow> ref = activeMenu;
        activeMenu = null;
        if (ref == null) return false;
        PopupWindow popup = ref.get();
        if (popup != null && popup.isShowing()) {
            try {
                popup.dismiss();
            } catch (Throwable ignored) {
            }
            return true;
        }
        return false;
    }

    static void show(View anchor, HarpyTheme theme, List<Item> items) {
        if (anchor == null || theme == null || items == null || items.isEmpty()) return;
        dismissActive();
        Context ctx = anchor.getContext();
        int dp12 = HarpySpacing.dp(ctx, 12);
        int dp48 = HarpySpacing.dp(ctx, 48);
        int minW = Math.max(anchor.getWidth(), HarpySpacing.dp(ctx, 140));
        int maxW = HarpySpacing.dp(ctx, 280);

        LinearLayout panel = new LinearLayout(ctx);
        panel.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.solidCard1);
        bg.setCornerRadius(dp12);
        bg.setStroke(Math.max(1, HarpySpacing.dp(ctx, 1)),
                HarpyTheme.withAlpha(theme.divider, 0x28));
        panel.setBackground(bg);
        panel.setClipToOutline(true);

        final PopupWindow[] popupRef = new PopupWindow[1];

        for (int i = 0; i < items.size(); i++) {
            final Item item = items.get(i);
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumWidth(minW);
            row.setMinimumHeight(dp48);
            row.setPadding(HarpySpacing.dp(ctx, 16), HarpySpacing.dp(ctx, 10),
                    HarpySpacing.dp(ctx, 16), HarpySpacing.dp(ctx, 10));
            row.setBackground(HarpyButtons.transparentRipple(ctx, theme, 0));

            int fg = item.destructive
                    ? theme.error
                    : (item.selected ? theme.primary : theme.text);
            if (item.icon != null) {
                ImageView iv = HarpyIcons.create(ctx, item.icon,
                        HarpySpacing.dp(ctx, 18), fg);
                LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                        HarpySpacing.dp(ctx, 18), HarpySpacing.dp(ctx, 18));
                ilp.rightMargin = HarpySpacing.dp(ctx, 12);
                row.addView(iv, ilp);
            }

            TextView tv = new TextView(ctx);
            tv.setText(item.label);
            tv.setTextSize(14);
            tv.setTypeface(Fonts.comfortaa(ctx, item.selected || item.destructive));
            tv.setTextColor(fg);
            tv.setMaxWidth(maxW - HarpySpacing.dp(ctx, 56));
            tv.setSingleLine(true);
            row.addView(tv, new LinearLayout.LayoutParams(0, -2, 1f));

            if (item.selected) {
                ImageView check = HarpyIcons.create(ctx, HarpyIcons.Icon.CHECK,
                        HarpySpacing.dp(ctx, 16), theme.primary);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                        HarpySpacing.dp(ctx, 16), HarpySpacing.dp(ctx, 16));
                clp.leftMargin = HarpySpacing.dp(ctx, 12);
                row.addView(check, clp);
            }

            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    PopupWindow popup = popupRef[0];
                    if (popup != null) popup.dismiss();
                    if (item.action != null) item.action.run();
                }
            });
            panel.addView(row, new LinearLayout.LayoutParams(-1, -2));
        }

        // Measure content explicitly, then create the window at that size.
        // Anchors near the screen bottom (e.g. the floating action button) must
        // open upward: showAsDropDown would clamp the height to the space left
        // below the anchor and render a nearly invisible strip.
        int winWidthPx = HarpyLayout.windowWidthPx(ctx);
        int winHeightPx = HarpyLayout.windowHeightPx(ctx);
        int widthSpec = View.MeasureSpec.makeMeasureSpec(winWidthPx,
                View.MeasureSpec.AT_MOST);
        int heightSpec = View.MeasureSpec.makeMeasureSpec(winHeightPx,
                View.MeasureSpec.AT_MOST);
        panel.measure(widthSpec, heightSpec);
        int popupWidth = Math.min(Math.max(panel.getMeasuredWidth(), minW), winWidthPx);
        int popupHeight = Math.min(panel.getMeasuredHeight(), winHeightPx);
        final PopupWindow popup = new PopupWindow(panel, popupWidth, popupHeight, true);
        popupRef[0] = popup;
        popup.setBackgroundDrawable(new ColorDrawable(0x00000000));
        popup.setOutsideTouchable(true);
        popup.setElevation(0f);
        activeMenu = new WeakReference<>(popup);
        popup.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                WeakReference<PopupWindow> cur = activeMenu;
                if (cur != null && cur.get() == popup) activeMenu = null;
            }
        });
        int[] anchorLoc = new int[2];
        anchor.getLocationOnScreen(anchorLoc);
        int gap = HarpySpacing.dp(ctx, 4);
        if (anchorLoc[1] + anchor.getHeight() + popupHeight + gap > winHeightPx) {
            int x = Math.max(0, anchorLoc[0] + anchor.getWidth() - popupWidth);
            int y = Math.max(0, anchorLoc[1] - popupHeight - gap);
            popup.showAtLocation(anchor, Gravity.NO_GRAVITY, x, y);
        } else {
            popup.showAsDropDown(anchor, 0, gap);
        }
        if (!theme.performanceMode) {
            panel.setAlpha(0f);
            panel.setScaleY(0.92f);
            panel.setPivotY(0f);
            panel.animate().alpha(1f).scaleY(1f).setDuration(180L)
                    .setInterpolator(new DecelerateInterpolator()).start();
        }
    }
}
