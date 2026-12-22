package app.tweakbox.extension.reddit;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import static app.tweakbox.extension.reddit.PersonalLists.DOWNVOTED;
import static app.tweakbox.extension.reddit.PersonalLists.HIDDEN;
import static app.tweakbox.extension.reddit.PersonalLists.HISTORY;
import static app.tweakbox.extension.reddit.PersonalLists.SAVED;
import static app.tweakbox.extension.reddit.PersonalLists.UPVOTED;

/** A separate, account-bound tab order and visibility editor for each profile audience. */
final class ProfileOrderEditor {
    private static final int ICON_DP = 20;
    private static final int HANDLE_W_DP = 44;
    private static final int HANDLE_H_DP = 48;
    private static final int HANDLE_START_DP = 16;
    private static final int HANDLE_END_DP = 4;
    private static final int PAD_DP = 12;
    private static final int INSET_DP = 16;
    private static final int MIN_ROW_DP = 48;

    private final SettingsPage page;
    private final Activity activity;
    private final String owner;
    private final boolean own;
    private final LinearLayout rows;

    ProfileOrderEditor(SettingsPage page, LinearLayout column, Activity activity, String owner, boolean own) {
        this.page = page;
        this.activity = activity;
        this.owner = owner;
        this.own = own;
        final String option = own ? "order_self" : "order_others";
        final LinearLayout editor = new LinearLayout(activity);
        editor.setOrientation(LinearLayout.VERTICAL);
        rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        column.addView(SettingsToggle.create(activity,
                c -> SettingsToggle.label(c, text(option), text(option + "_summary")),
                c -> PersonalListOptions.custom(owner, own),
                (c, value) -> {
                    PersonalListOptions.customize(owner, own, value);
                    show(editor);
                }));
        editor.addView(rows);
        editor.addView(resetTabs());
        column.addView(editor);
        show(editor);
    }

    private void show(LinearLayout editor) {
        final boolean enabled = PersonalListOptions.custom(owner, own);
        if (enabled) rebuildRows();
        editor.setVisibility(enabled ? View.VISIBLE : View.GONE);
    }

    private String text(String name) {
        return activity.getString(SettingsPage.string(activity, name));
    }

    private static String iconName(String key) {
        switch (key) {
            case SAVED: return "icon_save";
            case HISTORY: return "icon_clock";
            case HIDDEN: return "icon_hide";
            case UPVOTED: return "icon_upvote";
            case DOWNVOTED: return "icon_downvote";
            case "comments": return "icon_comment";
            case "media": return "icon_image";
            case "about": return "icon_info";
            default: return "icon_text_post";
        }
    }

    private String shortLabel(String key) {
        switch (key) {
            case SAVED: return text("search_saved");
            case HISTORY: return text("search_visits");
            case HIDDEN: return text("search_hidden");
            case UPVOTED: return text("search_upvoted");
            case DOWNVOTED: return text("search_downvoted");
            default: return text("order_" + key);
        }
    }

    private boolean isTabChecked(String key) {
        if (!owner.equals(PersonalLists.owner())) return false;
        // Shown only when its list is on, so the switch never claims a tab that is not there.
        if (own && PersonalListOptions.tabNeedsList(owner, key)) return false;
        return !PersonalListOptions.isTabHidden(owner, own, key);
    }

    private void rebuildRows() {
        rows.removeAllViews();
        for (String key : PersonalListOptions.tabs(owner, own)) {
            rows.addView(listRow(key));
        }
    }

    private View listRow(String key) {
        final LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setTag(key);
        row.setBackgroundColor(ChatSearchUi.color(activity, "rdt_ds_color_rpl_neutral_background"));

        final ImageView handle = icon(activity, "icon_drag", ChatSearchUi.color(activity, "rdt_ds_color_tone2"));
        handle.setContentDescription(text("list_move") + " " + shortLabel(key));
        final int pad = ChatSearchUi.dp(activity, PAD_DP);
        handle.setPaddingRelative(ChatSearchUi.dp(activity, HANDLE_START_DP), pad,
                ChatSearchUi.dp(activity, HANDLE_END_DP), pad);
        if (Diagnostics.RECORDING) Diagnostics.delegated(handle, "lists.drag");
        handle.setOnTouchListener(new RowDrag(rows, row, this::saveOrder));
        row.addView(handle, new LinearLayout.LayoutParams(
                ChatSearchUi.dp(activity, HANDLE_W_DP), ChatSearchUi.dp(activity, HANDLE_H_DP)));

        final View[] toggleRef = new View[1];
        toggleRef[0] = SettingsToggle.create(activity,
                c -> rowLabel(c, key),
                c -> isTabChecked(key),
                (c, value) -> onToggle(toggleRef[0], key, value));
        row.addView(toggleRef[0], new LinearLayout.LayoutParams(0, -2, 1f));
        return row;
    }

    private void onToggle(View toggle, String key, boolean value) {
        if (!owner.equals(PersonalLists.owner())) return;
        if (value) {
            if (own && PersonalListOptions.tabNeedsList(owner, key)) {
                confirmEnableFeedList(toggle, key);
                return;
            }
            PersonalListOptions.setTabHidden(owner, own, key, false);
        } else if (!PersonalListOptions.setTabHidden(owner, own, key, true)) {
            Toast.makeText(activity, SettingsPage.string(activity, "tabs_keep_one"), Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmEnableFeedList(View toggle, String key) {
        final String name = shortLabel(key);
        page.confirm(activity.getString(SettingsPage.string(activity, "tabs_enable_title"), name),
                activity.getString(SettingsPage.string(activity, "tabs_enable_message"), name), () -> {
                    if (!owner.equals(PersonalLists.owner())) return;
                    PersonalListOptions.setMode(owner, key, PersonalListOptions.Mode.LIVE);
                    PersonalListOptions.setTabHidden(owner, own, key, false);
                    SettingsToggle.refresh(toggle);
                });
    }

    private LinearLayout rowLabel(Context context, String key) {
        final LinearLayout line = new LinearLayout(context);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        final ImageView icon = icon(context, iconName(key), ChatSearchUi.color(context, "rdt_ds_color_tone1"));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        final int size = ChatSearchUi.dp(context, ICON_DP);
        line.addView(icon, new LinearLayout.LayoutParams(size, size));
        final TextView labels = ChatSearchUi.text(context, "Body");
        labels.setText(shortLabel(key));
        labels.setTextColor(ChatSearchUi.color(context, "rdt_ds_color_tone1"));
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1f);
        params.setMarginStart(ChatSearchUi.dp(context, INSET_DP));
        line.addView(labels, params);
        return line;
    }

    private static ImageView icon(Context context, String drawable, int tint) {
        final ImageView icon = new ImageView(context);
        icon.setImageResource(ChatSearchUi.icon(context, drawable));
        icon.setColorFilter(tint);
        return icon;
    }

    private TextView resetTabs() {
        final TextView reset = ChatSearchUi.text(activity, "Body");
        reset.setText(SettingsPage.string(activity, "tabs_reset"));
        reset.setTextColor(ChatSearchUi.accent(activity));
        reset.setTypeface(reset.getTypeface(), Typeface.BOLD);
        reset.setGravity(Gravity.CENTER_VERTICAL);
        reset.setMinHeight(ChatSearchUi.dp(activity, MIN_ROW_DP));
        reset.setPaddingRelative(ChatSearchUi.dp(activity, INSET_DP), 0, ChatSearchUi.dp(activity, INSET_DP), 0);
        reset.setForeground(activity.getDrawable(ChatSearchUi.attribute(activity, android.R.attr.selectableItemBackground)));
        if (Diagnostics.RECORDING) Diagnostics.watch(reset, "lists.reset_order");
        reset.setOnClickListener(view -> {
            if (!owner.equals(PersonalLists.owner())) return;
            PersonalListOptions.resetTabs(owner, own);
            rebuildRows();
        });
        return reset;
    }

    private void saveOrder() {
        final List<String> ordered = new ArrayList<>(rows.getChildCount());
        for (int i = 0; i < rows.getChildCount(); i++) {
            final Object tag = rows.getChildAt(i).getTag();
            if (tag instanceof String) ordered.add((String) tag);
        }
        PersonalListOptions.setOrder(owner, own, ordered);
    }
}
