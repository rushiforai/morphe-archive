package app.tweakbox.extension.reddit;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import static app.tweakbox.extension.reddit.PersonalLists.DOWNVOTED;
import static app.tweakbox.extension.reddit.PersonalLists.HIDDEN;
import static app.tweakbox.extension.reddit.PersonalLists.HISTORY;
import static app.tweakbox.extension.reddit.PersonalLists.SAVED;
import static app.tweakbox.extension.reddit.PersonalLists.UPVOTED;

/** A separate, account-bound editor for each profile audience. */
final class ProfileOrderEditor {
    private static final int ICON_DP = 20;
    private static final int HANDLE_W_DP = 44;
    private static final int HANDLE_H_DP = 48;
    private static final int HANDLE_START_DP = 16;
    private static final int HANDLE_END_DP = 4;
    private static final int PAD_DP = 12;
    private static final int INSET_DP = 16;
    private static final int MIN_ROW_DP = 48;

    private final Activity activity;
    private final String owner;
    private final boolean own;
    private final LinearLayout rows;
    private final Runnable changed;

    ProfileOrderEditor(LinearLayout column, Activity activity, String owner, boolean own, Runnable changed) {
        this.activity = activity;
        this.owner = owner;
        this.own = own;
        this.changed = changed;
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
                    changed.run();
                }));
        editor.addView(rows);
        editor.addView(resetOrder());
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

        final View body = rowLabel(activity, key);
        row.addView(body, new LinearLayout.LayoutParams(0, -2, 1));
        return row;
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
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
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

    private TextView resetOrder() {
        final TextView reset = ChatSearchUi.text(activity, "Body");
        reset.setText(SettingsPage.string(activity, "list_order_reset"));
        reset.setTextColor(ChatSearchUi.accent(activity));
        reset.setTypeface(reset.getTypeface(), Typeface.BOLD);
        reset.setGravity(Gravity.CENTER_VERTICAL);
        reset.setMinHeight(ChatSearchUi.dp(activity, MIN_ROW_DP));
        reset.setPaddingRelative(ChatSearchUi.dp(activity, INSET_DP), 0, ChatSearchUi.dp(activity, INSET_DP), 0);
        reset.setForeground(activity.getDrawable(ChatSearchUi.attribute(activity, android.R.attr.selectableItemBackground)));
        if (Diagnostics.RECORDING) Diagnostics.watch(reset, "lists.reset_order");
        reset.setOnClickListener(view -> {
            if (!owner.equals(PersonalLists.owner())) return;
            PersonalListOptions.setOrder(owner, own, null);
            rebuildRows();
            changed.run();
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
        changed.run();
    }

}
