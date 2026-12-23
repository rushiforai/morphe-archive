/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.content.Context;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Pinterest's floating bottom bar for the Messages tab's tests: tabs with an icon and a name in a row
 * of their own inside the bar, the hook at the top of its onMeasure, and a touch dispatch that knows
 * only its own tabs, as Pinterest's does. It also stands in for the Pinterest code the patch fills in.
 */
public final class MessagesBar extends LinearLayout implements MessagesTab.Host {
    enum Tab { HOME, SEARCH, CREATE, NOTIFICATIONS, PROFILE }

    /** Pinterest's lilypad_tab_item_root_with_labels_size and lilypad_tab_item_root_size, a pixel per dp here. */
    static final int NAMED_BOX = 60, PLAIN_BOX = 52;

    static final class TabView extends FrameLayout {
        final FrameLayout box;
        final TextView name;

        TabView(Context context, String text) {
            super(context);
            box = new FrameLayout(context);
            box.setId(id(context, "tab_item_root"));
            FrameLayout icon = new FrameLayout(context);
            icon.setId(id(context, "tab_item_container"));
            box.addView(icon, new FrameLayout.LayoutParams(24, 24));
            name = new TextView(context);
            name.setId(id(context, "tab_label"));
            name.setText(text);
            name.setTextSize(TypedValue.COMPLEX_UNIT_PX, 12);
            name.setVisibility(GONE);
            box.addView(name);
            addView(box, new FrameLayout.LayoutParams(PLAIN_BOX, PLAIN_BOX));
        }

        void showName(boolean show) {
            name.setVisibility(show ? VISIBLE : GONE);
            box.getLayoutParams().width = box.getLayoutParams().height = show ? NAMED_BOX : PLAIN_BOX;
        }
    }

    final LinearLayout row;
    int unread, built, opened, passedOn;
    boolean refuses;

    MessagesBar(Context context) {
        super(context);
        row = new LinearLayout(context);
        addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TabLabels.boxId = -1;
        TabLabels.nameId = -1;
        MessagesTab.forgetForTests();
        MessagesTab.hostForTests = this;
    }

    /** A bar showing [tabs] by name, with Pinterest's own words in its resources. */
    static MessagesBar of(boolean names, Tab... tabs) {
        Map<String, String[]> texts = new HashMap<>();
        for (String id : new String[] {"tab_item_root", "tab_item_container", "tab_label"}) texts.put(id, new String[] {id});
        texts.put("messages", new String[] {"Messages"});
        texts.put("messages_tooltip_count", new String[] {"%1$,d message", "%1$,d messages"});
        MessagesBar bar = new MessagesBar(SaveStrings.context(Locale.US, texts));
        for (Tab tab : tabs) {
            TabView view = new TabView(bar.getContext(), tab.name());
            view.showName(names);
            bar.row.addView(view, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            InterfaceControls.bindNavigation(view, tab);
        }
        return bar;
    }

    static void forget() {
        MessagesTab.forgetForTests();
        TabLabels.boxId = -1;
        TabLabels.nameId = -1;
    }

    /** Whether the bar has a Messages tab after a layout, for the switch's pause test. */
    public static boolean addsMessages() {
        try {
            MessagesBar bar = of(true, Tab.HOME, Tab.PROFILE);
            bar.frame();
            return bar.messages() != null;
        } finally {
            forget();
        }
    }

    private static int id(Context context, String name) {
        return context.getResources().getIdentifier(name, "id", context.getPackageName());
    }

    void frame() {
        for (int pass = 0; pass < 2; pass++) {
            requestLayout();
            int width = getResources().getDisplayMetrics().widthPixels;
            measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            layout(0, 0, getMeasuredWidth(), getMeasuredHeight());
        }
    }

    TabView tab(int index) {
        return (TabView) row.getChildAt(index);
    }

    /** The tab past Pinterest's own, by its name, or null. */
    TabView messages() {
        for (int index = 0; index < row.getChildCount(); index++) {
            if ("Messages".contentEquals(tab(index).name.getText())) return tab(index);
        }
        return null;
    }

    boolean touch(int action, View on) {
        int[] at = {on.getWidth() / 2, on.getHeight() / 2};
        for (View view = on; view != this; view = (View) view.getParent()) {
            at[0] += view.getLeft();
            at[1] += view.getTop();
        }
        MotionEvent event = MotionEvent.obtain(0, 0, action, at[0], at[1], 0);
        try {
            return dispatchTouchEvent(event);
        } finally {
            event.recycle();
        }
    }

    @Override protected void onMeasure(int width, int height) {
        InterfaceControls.refreshNavigation(this);
        super.onMeasure(width, height);
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        if (MessagesTab.takesTouch(this, event)) return super.dispatchTouchEvent(event);
        passedOn++;
        return false;
    }

    @Override public View newTab(View bar, int title) {
        built++;
        return refuses ? null : new TabView(bar.getContext(), bar.getResources().getString(title));
    }

    @Override public void showName(View tab) { ((TabView) tab).showName(true); }

    @Override public void open(View bar) { opened++; }

    @Override public int unread(View bar) { return unread; }
}
