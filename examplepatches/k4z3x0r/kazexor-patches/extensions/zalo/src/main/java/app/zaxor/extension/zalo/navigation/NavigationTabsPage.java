/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.navigation;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * The "Navigation tabs" row in Zaxor Settings and the page it opens: one row per tab in the
 * configured order, dragged by its handle to reorder, with a switch for the tabs that can be hidden.
 * Changes are saved at once; the bar is rebuilt when Zaxor Settings closes.
 */
public final class NavigationTabsPage {
    private NavigationTabsPage() { }

    /** Settings row showing the visible tabs in order; {@code onChanged} runs when the page changed something. */
    public static View settingsRow(Context context, boolean darkMode, boolean vietnamese, Runnable onChanged) {
        String title = vietnamese ? "Thanh điều hướng" : "Navigation tabs";
        View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, "grid_view", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        Runnable update = () -> ZaloUi.setRowNote(label, title, summary(context, vietnamese), darkMode);
        update.run();
        row.setOnClickListener(view -> show(context, darkMode, vietnamese, changed -> {
            update.run();
            if (changed) onChanged.run();
        }));
        return row;
    }

    public interface OnClosed {
        void run(boolean changed);
    }

    /** The visible tabs in order, e.g. "Messages · Contacts · Timeline · Me". */
    private static String summary(Context context, boolean vietnamese) {
        StringBuilder value = new StringBuilder();
        for (String tab : NavigationTabs.order(context)) {
            if (NavigationTabs.isHidden(context, tab)) continue;
            if (value.length() > 0) value.append(" · ");
            value.append(label(tab, vietnamese));
        }
        return value.toString();
    }

    static String label(String tab, boolean vietnamese) {
        switch (tab) {
            case NavigationTabs.MESSAGE: return vietnamese ? "Tin nhắn" : "Messages";
            case NavigationTabs.PHONEBOOK: return vietnamese ? "Danh bạ" : "Contacts";
            case NavigationTabs.DISCOVERY: return vietnamese ? "Khám phá" : "Discovery";
            case NavigationTabs.TIMELINE: return vietnamese ? "Nhật ký" : "Timeline";
            case NavigationTabs.ME: return vietnamese ? "Cá nhân" : "Me";
            default: return tab;
        }
    }

    private static String icon(String tab) {
        switch (tab) {
            case NavigationTabs.MESSAGE: return "chat";
            case NavigationTabs.PHONEBOOK: return "contact_list";
            case NavigationTabs.DISCOVERY: return "grid_view";
            case NavigationTabs.TIMELINE: return "new_feed";
            case NavigationTabs.ME: return "user_circle";
            default: return "more_grid";
        }
    }

    public static void show(Context context, boolean darkMode, boolean vietnamese, OnClosed onClosed) {
        String before = NavigationTabs.snapshot(context);
        Dialog page = ZaloUi.page(context, vietnamese ? "Thanh điều hướng" : "Navigation tabs", darkMode);
        page.setOnDismissListener(dialog -> {
            if (onClosed != null) onClosed.run(!before.equals(NavigationTabs.snapshot(context)));
        });
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");

        ZaloUi.addGroup(list, context, vietnamese ? "Các mục điều hướng" : "Tabs", darkMode);
        TextView note = ZaloUi.text(context, vietnamese
            ? "Kéo biểu tượng ≡ để sắp xếp thứ tự hoặc chọn mục mở mặc định bên dưới."
            : "Drag the ≡ handle to reorder tabs, or pick a default launch tab below.", darkMode);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        note.setTextColor(ZaloUi.secondaryText(darkMode));
        note.setBackgroundColor(ZaloUi.surface(context, darkMode));
        note.setPadding(ZaloUi.px(context, 16), 0, ZaloUi.px(context, 16), ZaloUi.px(context, 10));
        list.addView(note, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout tabs = new LinearLayout(context);
        tabs.setOrientation(LinearLayout.VERTICAL);
        tabs.setBackgroundColor(ZaloUi.surface(context, darkMode));
        // Let the dragged row draw over its neighbours.
        tabs.setClipChildren(false);
        list.setClipChildren(false);
        list.addView(tabs, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        Reorder reorder = new Reorder(context, tabs);
        reorder.build(darkMode, vietnamese);

        View spacer = new View(context);
        spacer.setBackgroundColor(ZaloUi.section(context, darkMode));
        list.addView(spacer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(context, 8)));

        String startTitle = vietnamese ? "Mục mặc định khi mở Zalo" : "Default start tab";
        View startRow = ZaloUi.row(context, startTitle, ZaloUi.zdsIcon(context, "flag", darkMode), true, darkMode, null);
        TextView startLabel = ZaloUi.rowTitle(startRow);
        Runnable updateStartNote = () -> {
            String chosen = NavigationTabs.startTab(context);
            String desc = chosen.isEmpty() || NavigationTabs.isHidden(context, chosen)
                ? (vietnamese ? "Theo mục đầu tiên" : "Follow first tab")
                : label(chosen, vietnamese);
            ZaloUi.setRowNote(startLabel, startTitle, desc, ZaloUi.secondaryText(darkMode));
        };
        updateStartNote.run();
        startRow.setOnClickListener(view -> {
            List<String> keys = new ArrayList<>();
            List<String> labels = new ArrayList<>();
            keys.add("");
            labels.add(vietnamese ? "Theo mục đầu tiên" : "Follow first tab");
            for (String tab : NavigationTabs.order(context)) {
                if (NavigationTabs.isHidden(context, tab)) continue;
                keys.add(tab);
                labels.add(label(tab, vietnamese));
            }
            String current = NavigationTabs.startTab(context);
            int checked = Math.max(0, keys.indexOf(current));
            new android.app.AlertDialog.Builder(context, ZaloUi.dialogTheme(ZaloUi.auroraPalette(context, darkMode).dark))
                .setTitle(startTitle)
                .setSingleChoiceItems(labels.toArray(new String[0]), checked, (dialog, which) -> {
                    NavigationTabs.setStartTab(context, keys.get(which));
                    updateStartNote.run();
                    dialog.dismiss();
                })
                .setNegativeButton(vietnamese ? "Đóng" : "Close", null)
                .show();
        });
        list.addView(startRow);

        String groupTitle = vietnamese ? "Khôi phục tab Nhóm" : "Restore Groups tab";
        View groupRow = ZaloUi.toggleRow(list, context, groupTitle, "group",
            NavigationTabs.isGroupTabRestored(context), darkMode,
            (btn, checked) -> NavigationTabs.setGroupTabRestored(context, checked));
        ZaloUi.setRowNote(ZaloUi.rowTitle(groupRow), groupTitle,
            vietnamese ? "Hiện lại tab Nhóm riêng trên thanh điều hướng dưới"
                : "Show the dedicated Groups tab on the bottom navigation bar",
            ZaloUi.secondaryText(darkMode));

        View reset = ZaloUi.row(context, vietnamese ? "Khôi phục mặc định" : "Reset to default",
            ZaloUi.zdsIcon(context, "auto_counter_clockwise", darkMode), false, darkMode, null);
        reset.setOnClickListener(view -> {
            NavigationTabs.reset(context);
            reorder.build(darkMode, vietnamese);
            updateStartNote.run();
            CompoundButton sw = findSwitchInView(groupRow);
            if (sw != null) sw.setChecked(false);
        });
        list.addView(reset);

        ZaloUi.trimGroupDividers(list);
        page.show();
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private static CompoundButton findSwitchInView(View view) {
        if (view instanceof CompoundButton) return (CompoundButton) view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup vg = (ViewGroup) view;
        for (int i = 0; i < vg.getChildCount(); i++) {
            CompoundButton found = findSwitchInView(vg.getChildAt(i));
            if (found != null) return found;
        }
        return null;
    }

    /**
     * The tab rows and their drag-to-reorder. While a handle is held, the row follows the finger and
     * the rows it passes slide out of its way; on release the row is moved in the layout and the
     * order is saved.
     */
    private static final class Reorder {
        private final Context context;
        private final LinearLayout container;
        private final List<String> order = new ArrayList<>();
        private final List<View> rows = new ArrayList<>();
        private final Map<View, Float> shifts = new HashMap<>();
        private View dragging;
        private int from;
        private int target;
        private float startY;

        Reorder(Context context, LinearLayout container) {
            this.context = context;
            this.container = container;
        }

        void build(boolean darkMode, boolean vietnamese) {
            dragging = null;
            container.removeAllViews();
            order.clear();
            rows.clear();
            shifts.clear();
            order.addAll(NavigationTabs.order(context));
            for (String tab : order) {
                View row = row(tab, darkMode, vietnamese);
                rows.add(row);
                container.addView(row);
            }
            updateDividers();
        }

        @SuppressLint("ClickableViewAccessibility")
        private View row(String tab, boolean darkMode, boolean vietnamese) {
            String title = label(tab, vietnamese);
            View row = ZaloUi.row(context, title, ZaloUi.zdsIcon(context, icon(tab), darkMode), false, darkMode, null);
            LinearLayout content = (LinearLayout) ((ViewGroup) row).getChildAt(0);
            ImageView handle = new ImageView(context);
            handle.setImageDrawable(new HandleDrawable(ZaloUi.secondaryText(darkMode)));
            handle.setScaleType(ImageView.ScaleType.CENTER);
            handle.setContentDescription(vietnamese ? "Kéo để đổi thứ tự" : "Drag to reorder");
            LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(
                ZaloUi.px(context, 32), ZaloUi.px(context, 40));
            handleParams.leftMargin = -ZaloUi.px(context, 6);
            handleParams.rightMargin = ZaloUi.px(context, 8);
            content.addView(handle, 0, handleParams);
            handle.setOnTouchListener((view, event) -> onTouch(row, event));
            if (NavigationTabs.isHideable(tab)) {
                CompoundButton toggle = ZaloUi.switchButton(context, darkMode);
                toggle.setContentDescription(title);
                toggle.setChecked(!NavigationTabs.isHidden(context, tab));
                toggle.setOnCheckedChangeListener((button, checked) -> NavigationTabs.setHidden(context, tab, !checked));
                LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                toggleParams.leftMargin = ZaloUi.px(context, 12);
                content.addView(toggle, toggleParams);
                row.setOnClickListener(view -> toggle.setChecked(!toggle.isChecked()));
            } else {
                ZaloUi.setRowNote(ZaloUi.rowTitle(row), title, vietnamese ? "Luôn hiển thị" : "Always shown", darkMode);
            }
            return row;
        }

        private boolean onTouch(View row, MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (dragging != null) return false;
                    dragging = row;
                    from = rows.indexOf(row);
                    if (from < 0) {
                        dragging = null;
                        return false;
                    }
                    target = from;
                    startY = event.getRawY();
                    shifts.clear();
                    row.setTranslationZ(ZaloUi.px(context, 6));
                    row.setAlpha(0.94f);
                    disallowIntercept(true);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (dragging != row) return false;
                    View first = rows.get(0);
                    View last = rows.get(rows.size() - 1);
                    float offset = event.getRawY() - startY;
                    offset = Math.max(first.getTop() - row.getTop(), Math.min(last.getBottom() - row.getBottom(), offset));
                    row.setTranslationY(offset);
                    moveTarget(row.getTop() + offset, row.getBottom() + offset);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (dragging != row) return false;
                    drop();
                    return true;
                default:
                    return dragging == row;
            }
        }

        /**
         * Slides the rows the dragged row has passed out of its way and records its new index. A row
         * counts as passed once the dragged row's leading edge crosses its centre; comparing centres
         * fails when rows differ in height (Messages and Me carry a note line and are taller, so their
         * centre could never get above a shorter neighbour's while clamped to the list's top).
         */
        private void moveTarget(float top, float bottom) {
            int height = dragging.getHeight();
            int above = 0;
            int below = 0;
            for (int index = 0; index < rows.size(); index++) {
                if (index == from) continue;
                View other = rows.get(index);
                float otherCenter = other.getTop() + other.getHeight() / 2f;
                float shift = 0f;
                if (index < from && top < otherCenter) {
                    shift = height;
                    above++;
                } else if (index > from && bottom > otherCenter) {
                    shift = -height;
                    below++;
                }
                Float current = shifts.get(other);
                if (current == null || current != shift) {
                    shifts.put(other, shift);
                    other.animate().translationY(shift).setDuration(150).start();
                }
            }
            target = from - above + below;
        }

        private void drop() {
            View row = dragging;
            dragging = null;
            disallowIntercept(false);
            for (View other : rows) {
                other.animate().cancel();
                other.setTranslationY(0f);
            }
            shifts.clear();
            row.setTranslationZ(0f);
            row.setAlpha(1f);
            if (target == from) return;
            String tab = order.remove(from);
            order.add(target, tab);
            rows.remove(from);
            rows.add(target, row);
            container.removeView(row);
            container.addView(row, target);
            NavigationTabs.setOrder(context, order);
            updateDividers();
        }

        private void disallowIntercept(boolean disallow) {
            ViewParent parent = container.getParent();
            if (parent != null) parent.requestDisallowInterceptTouchEvent(disallow);
        }

        /** Separators between the tab rows only, not under the last one. */
        private void updateDividers() {
            for (int index = 0; index < rows.size(); index++) {
                View row = rows.get(index);
                if (!(row instanceof ViewGroup) || ((ViewGroup) row).getChildCount() < 2) continue;
                ((ViewGroup) row).getChildAt(1).setVisibility(index == rows.size() - 1 ? View.GONE : View.VISIBLE);
            }
        }
    }

    /** Drag handle: three short horizontal lines. */
    private static final class HandleDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int size;

        HandleDrawable(int color) {
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            size = 24;
        }

        @Override public int getIntrinsicWidth() {
            return Math.round(size * android.content.res.Resources.getSystem().getDisplayMetrics().density);
        }

        @Override public int getIntrinsicHeight() {
            return getIntrinsicWidth();
        }

        @Override public void draw(Canvas canvas) {
            float cx = getBounds().exactCenterX();
            float cy = getBounds().exactCenterY();
            float scale = Math.min(getBounds().width(), getBounds().height()) / 24f;
            paint.setStrokeWidth(1.8f * scale);
            for (int line = -1; line <= 1; line++) {
                float y = cy + line * 5 * scale;
                canvas.drawLine(cx - 7 * scale, y, cx + 7 * scale, y, paint);
            }
        }

        @Override public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
