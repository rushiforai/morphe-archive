package app.tweakbox.extension.reddit;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Extra features › Navigation bar: the customize switch, then one row per tab with Reddit's drag handle, the tab's
 * icon and name, and Reddit's switch. Rows reorder by dragging the handle.
 */
final class DockPage {
    private static final List<String> LABELS = Arrays.asList("label_home", "communities_label", "answers_label",
            "label_games", "label_post", "tweakbox_reddit_dock_chat_label", "label_inbox", "label_you");
    private static final List<String> ICONS = Arrays.asList("icon_home", "icon_communities", "icon_answers",
            "icon_game_controller", "icon_add", "icon_chat", "icon_notifications", "icon_user");

    private final SettingsPage page;
    private final Context context;
    private final LinearLayout rows;
    private final List<DockSettings.Tab> tabs;

    private DockPage(SettingsPage page, LinearLayout list) {
        this.page = page;
        this.context = page.activity;
        tabs = DockSettings.layout(context);
        LinearLayout tabsGroup = new LinearLayout(context);
        tabsGroup.setOrientation(LinearLayout.VERTICAL);
        rows = new LinearLayout(context);
        rows.setOrientation(LinearLayout.VERTICAL);
        list.addView(SettingsToggle.create(context,
                c -> SettingsToggle.label(c, string("dock"), string("dock_summary")),
                c -> ExtraFeatures.enabled(c, ExtraFeatures.DOCK),
                (c, value) -> {
                    ExtraFeatures.set(c, ExtraFeatures.DOCK, value);
                    tabsGroup.setVisibility(value ? View.VISIBLE : View.GONE);
                }));
        page.section(tabsGroup, SettingsPage.string(context, "dock_tabs"));
        tabsGroup.addView(rows);
        for (DockSettings.Tab tab : tabs) rows.addView(row(tab));
        tabsGroup.addView(note());
        tabsGroup.addView(reset());
        tabsGroup.setVisibility(ExtraFeatures.enabled(context, ExtraFeatures.DOCK) ? View.VISIBLE : View.GONE);
        list.addView(tabsGroup);
    }

    static void fill(SettingsPage page, LinearLayout list) {
        new DockPage(page, list);
    }

    private View row(DockSettings.Tab tab) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setTag(tab.name);
        row.setBackgroundColor(ChatSearchUi.color(context, "rdt_ds_color_rpl_neutral_background"));
        ImageView handle = icon("icon_drag", ChatSearchUi.color(context, "rdt_ds_color_tone2"));
        handle.setContentDescription(context.getString(SettingsPage.string(context, "dock_move")) + " " + label(tab.name));
        int pad = ChatSearchUi.dp(context, 12);
        handle.setPaddingRelative(ChatSearchUi.dp(context, 16), pad, ChatSearchUi.dp(context, 4), pad);
        if (Diagnostics.RECORDING) Diagnostics.delegated(handle, "dock.drag");
        handle.setOnTouchListener(new Drag(row));
        row.addView(handle, new LinearLayout.LayoutParams(ChatSearchUi.dp(context, 44), ChatSearchUi.dp(context, 48)));
        View body;
        if (DockSettings.HOME.equals(tab.name)) {
            body = title(context, tab.name);
            // Reddit's toggle rows inset their title by 16dp and are 48dp tall; match them without a switch.
            body.setPaddingRelative(ChatSearchUi.dp(context, 16), pad, ChatSearchUi.dp(context, 16), pad);
            body.setMinimumHeight(ChatSearchUi.dp(context, 48));
        } else {
            body = SettingsToggle.create(context, c -> title(c, tab.name), c -> tab.on, (c, value) -> {
                if (value && shown() >= DockSettings.MAX_SHOWN) {
                    android.widget.Toast.makeText(c, string("dock_full"), android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }
                tab.on = value;
                save();
            });
        }
        row.addView(body, new LinearLayout.LayoutParams(0, -2, 1));
        return row;
    }

    /** The tab's Reddit icon and one-line name, as in Reddit's settings rows. */
    private LinearLayout title(Context owner, String name) {
        LinearLayout line = new LinearLayout(owner);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        ImageView icon = icon(ICONS.get(DockSettings.TABS.indexOf(name)), ChatSearchUi.color(owner, "rdt_ds_color_tone1"));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int size = ChatSearchUi.dp(owner, 20);
        line.addView(icon, new LinearLayout.LayoutParams(size, size));
        TextView text = ChatSearchUi.text(owner, "Body");
        text.setText(label(name));
        text.setSingleLine(true);
        text.setTextColor(ChatSearchUi.color(owner, "rdt_ds_color_tone1"));
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
        params.setMarginStart(ChatSearchUi.dp(owner, 16));
        line.addView(text, params);
        return line;
    }

    private ImageView icon(String drawable, int tint) {
        ImageView icon = new ImageView(context);
        icon.setImageResource(ChatSearchUi.icon(context, drawable));
        icon.setColorFilter(tint);
        return icon;
    }

    private String label(String name) {
        return context.getString(ChatSearchUi.resource(context, "string", LABELS.get(DockSettings.TABS.indexOf(name))));
    }

    private TextView note() {
        TextView note = ChatSearchUi.text(context, "Body.Small");
        note.setText(SettingsPage.string(context, "dock_note"));
        note.setTextColor(ChatSearchUi.color(context, "rdt_ds_color_tone2"));
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        note.setPaddingRelative(ChatSearchUi.dp(context, 16), ChatSearchUi.dp(context, 8),
                ChatSearchUi.dp(context, 16), ChatSearchUi.dp(context, 4));
        return note;
    }

    private TextView reset() {
        TextView reset = ChatSearchUi.text(context, "Body");
        reset.setText(SettingsPage.string(context, "dock_reset"));
        reset.setTextColor(ChatSearchUi.accent(context));
        reset.setTypeface(reset.getTypeface(), Typeface.BOLD);
        reset.setGravity(Gravity.CENTER_VERTICAL);
        reset.setMinHeight(ChatSearchUi.dp(context, 48));
        reset.setPaddingRelative(ChatSearchUi.dp(context, 16), 0, ChatSearchUi.dp(context, 16), 0);
        reset.setForeground(context.getDrawable(ChatSearchUi.attribute(context, android.R.attr.selectableItemBackground)));
        if (Diagnostics.RECORDING) Diagnostics.watch(reset, "dock.reset");
        reset.setOnClickListener(view -> {
            DockSettings.reset(context);
            tabs.clear();
            tabs.addAll(DockSettings.layout(context));
            rows.removeAllViews();
            for (DockSettings.Tab tab : tabs) rows.addView(row(tab));
        });
        return reset;
    }

    private int shown() {
        int count = 0;
        for (DockSettings.Tab tab : tabs) if (tab.on || DockSettings.HOME.equals(tab.name)) count++;
        return count;
    }

    private String string(String name) {
        return context.getString(SettingsPage.string(context, name));
    }

    /** Saves the rows' order and switches. */
    private void save() {
        List<DockSettings.Tab> ordered = new ArrayList<>();
        for (int i = 0; i < rows.getChildCount(); i++) {
            DockSettings.Tab tab = DockSettings.find(tabs, (String) rows.getChildAt(i).getTag());
            if (tab != null) ordered.add(tab);
        }
        DockSettings.save(context, ordered);
    }

    /**
     * Drags a row by its handle. The row follows the finger above the others; a neighbour it passes moves into the
     * gap with a short slide. Only neighbours are re-added, so the dragged row keeps its touch stream.
     */
    private final class Drag implements View.OnTouchListener {
        private final View row;
        private float lastY;

        Drag(View row) {
            this.row = row;
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouch(View handle, MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    lastY = event.getRawY();
                    handle.getParent().requestDisallowInterceptTouchEvent(true);
                    row.animate().cancel();
                    row.setTranslationZ(ChatSearchUi.dp(context, 4));
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float y = event.getRawY();
                    row.setTranslationY(row.getTranslationY() + y - lastY);
                    lastY = y;
                    swapPassed();
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    row.animate().translationY(0).translationZ(0).setDuration(150).start();
                    save();
                    return true;
                default:
                    return false;
            }
        }

        private void swapPassed() {
            int index = rows.indexOfChild(row);
            float center = row.getTop() + row.getTranslationY() + row.getHeight() / 2f;
            if (index + 1 < rows.getChildCount()) {
                View below = rows.getChildAt(index + 1);
                if (center > below.getTop() + below.getHeight() / 2f) {
                    move(below, index, below.getHeight(), row.getHeight());
                    return;
                }
            }
            if (index > 0) {
                View above = rows.getChildAt(index - 1);
                if (center < above.getTop() + above.getHeight() / 2f) {
                    move(above, index, -above.getHeight(), -row.getHeight());
                }
            }
        }

        /** Puts {@code neighbour} at {@code index}, keeping both rows where they are on screen, then slides it. */
        private void move(View neighbour, int index, int neighbourHeight, int rowHeight) {
            rows.removeView(neighbour);
            rows.addView(neighbour, index);
            row.setTranslationY(row.getTranslationY() - neighbourHeight);
            neighbour.setTranslationY(rowHeight);
            neighbour.animate().translationY(0).setDuration(150).start();
        }
    }
}
