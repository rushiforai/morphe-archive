package app.template.extension.zalo.navigation;

import android.app.Dialog;
import android.content.Context;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

import app.template.extension.zalo.ui.ReorderList;
import app.template.extension.zalo.settings.SearchIndex;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * The "Navigation tabs" row in Nezumi's Settings and the page it opens: one row per tab in the
 * configured order, dragged by its handle to reorder, with a switch for the tabs that can be hidden.
 * Changes are saved at once; the bar is rebuilt when Nezumi's Settings closes.
 */
public final class NavigationTabsPage {
    private NavigationTabsPage() { }

    /** Settings row showing the visible tabs in order; {@code onChanged} runs when the page changed something. */
    public static View settingsRow(Context context, boolean darkMode, boolean vietnamese, Runnable onChanged) {
        SearchIndex.Entry entry = SearchIndex.of("navigation_tabs");
        String title = entry.title(vietnamese);
        View row = SearchIndex.row(context, entry, ZaloUi.icon(context, "nav_tabs", darkMode), true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);
        Runnable update = () -> ZaloUi.setRowNote(label, title, summary(context, vietnamese), darkMode);
        update.run();
        row.setOnClickListener(view -> show(context, darkMode, vietnamese, changed -> {
            update.run();
            if (changed) onChanged.run();
        }));
        return row;
    }

    private interface OnClosed {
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

    private static void show(Context context, boolean darkMode, boolean vietnamese, OnClosed onClosed) {
        String before = NavigationTabs.snapshot(context);
        Dialog page = ZaloUi.page(context, vietnamese ? "Thanh điều hướng" : "Navigation tabs", darkMode);
        page.setOnDismissListener(dialog -> onClosed.run(!before.equals(NavigationTabs.snapshot(context))));
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("nezumi-list");

        ZaloUi.addGroup(list, context, vietnamese ? "Các tab" : "Tabs", darkMode);
        TextView note = ZaloUi.text(context, vietnamese
            ? "Tab đầu tiên sẽ là tab mặc định khi mở Zalo. Kéo biểu tượng ≡ để đổi thứ tự."
            : "The first tab is opened when you launch Zalo. Drag the ≡ handle to reorder.", darkMode);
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
        ReorderList reorder = new ReorderList(context, tabs, new ReorderList.Rows() {
            @Override
            public List<String> load() {
                return NavigationTabs.order(context);
            }

            @Override
            public View row(String tab) {
                return NavigationTabsPage.row(context, tab, darkMode, vietnamese);
            }

            @Override
            public void save(List<String> order) {
                NavigationTabs.setOrder(context, order);
            }
        }, darkMode, vietnamese);
        reorder.build();

        View spacer = new View(context);
        spacer.setBackgroundColor(ZaloUi.section(context, darkMode));
        list.addView(spacer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(context, 8)));
        View reset = ZaloUi.row(context, vietnamese ? "Khôi phục mặc định" : "Reset to default",
            ZaloUi.icon(context, "auto_counter_clockwise", darkMode), false, darkMode, null);
        reset.setOnClickListener(view -> {
            NavigationTabs.reset(context);
            reorder.build();
        });
        list.addView(reset);

        ZaloUi.trimGroupDividers(list);
        page.show();
        page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    /** A tab row without its handle (ReorderList adds that): a switch for the tabs that can be hidden. */
    private static View row(Context context, String tab, boolean darkMode, boolean vietnamese) {
        String title = label(tab, vietnamese);
        View row = ZaloUi.row(context, title, ZaloUi.icon(context, icon(tab), darkMode), false, darkMode, null);
        LinearLayout content = (LinearLayout) ((ViewGroup) row).getChildAt(0);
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
}
