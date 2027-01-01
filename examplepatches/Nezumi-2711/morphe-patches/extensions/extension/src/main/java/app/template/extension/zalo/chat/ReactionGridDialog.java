package app.template.extension.zalo.chat;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.List;

import app.template.extension.zalo.ui.ZaloForm;
import app.template.extension.zalo.ui.ZaloUi;

/** Picks the default reaction, for all chats or for one, from all of Zalo's or a short text: a text box over a scrolling grid with a heading per group. Picking one closes it. */
public final class ReactionGridDialog {
    private ReactionGridDialog() { }

    private static final int COLUMNS = 6;

    /** For all chats; {@code onChosen} runs after a pick. */
    public static void showGlobal(Context context, boolean dark, boolean vietnamese, String title, Runnable onChosen) {
        show(context, dark, vietnamese, title, DefaultReaction.global(context), emoji -> {
            DefaultReaction.chooseGlobal(context, emoji);
            onChosen.run();
        });
    }

    /** For one chat. */
    static void showForChat(Context context, boolean dark, boolean vietnamese, String title, String chatId) {
        show(context, dark, vietnamese, title, DefaultReaction.chosen(context, chatId),
            emoji -> DefaultReaction.chooseOwn(context, chatId, emoji));
    }

    private static void show(Context context, boolean dark, boolean vietnamese, String title, String chosen,
            OnPick onPick) {
        List<Object> rows = DefaultReaction.rows(vietnamese, COLUMNS);
        String selected = chosen.isEmpty() ? DefaultReaction.HEART : chosen;

        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, ZaloUi.px(context, 20), 0, ZaloUi.px(context, 12));
        GradientDrawable background = new GradientDrawable();
        background.setColor(ZaloUi.dialogColor(context, dark));
        background.setCornerRadius(ZaloUi.px(context, 12));
        box.setBackground(background);

        TextView heading = ZaloUi.text(context, title, dark);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        heading.setTypeface(Typeface.create(heading.getTypeface(), Typeface.BOLD));
        heading.setPadding(ZaloUi.px(context, 20), 0, ZaloUi.px(context, 20), ZaloUi.px(context, 4));
        box.addView(heading);

        addTextInput(box, context, dark, vietnamese, isListed(rows, selected) ? "" : selected, text -> {
            dialog.dismiss();
            onPick.picked(text);
        });

        ListView list = new ListView(context);
        list.setDivider(null);
        list.setSelector(new ColorDrawable(0));
        list.setAdapter(new Rows(context, dark, rows, selected, emoji -> {
            dialog.dismiss();
            onPick.picked(emoji);
        }));
        box.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        dialog.setContentView(box);
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0));
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
            | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.show();
        DisplayMetrics screen = context.getResources().getDisplayMetrics();
        window.setLayout(Math.min(screen.widthPixels - ZaloUi.px(context, 32), ZaloUi.px(context, 380)),
            Math.round(screen.heightPixels * 0.7f));
    }

    /** A text instead of an emoji: {@code chosen} when that is the default now, else empty. */
    private static void addTextInput(LinearLayout box, Context context, boolean dark, boolean vi, String chosen,
            OnPick onPick) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(ZaloUi.px(context, 20), ZaloUi.px(context, 8), ZaloUi.px(context, 20), 0);
        LinearLayout holder = new LinearLayout(context);
        row.addView(holder, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        EditText input = ZaloForm.field(context, dark, holder, InputType.TYPE_CLASS_TEXT, chosen,
            vi ? "Hoặc nhập chữ" : "Or type a text", true, vi);
        TextView save = ZaloUi.button(context, vi ? "Lưu" : "Save", true, dark);
        LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveParams.leftMargin = ZaloUi.px(context, 8);
        row.addView(save, saveParams);
        save.setOnClickListener(view -> {
            String text = TextReactions.clean(input.getText());
            if (text.isEmpty()) return;
            if (TextReactions.tooLong(text)) input.setError(TextReactionSender.tooLong(vi));
            else onPick.picked(text);
        });
        box.addView(row);
    }

    /** Whether the grid of {@code rows} offers {@code emoji}. */
    static boolean isListed(List<Object> rows, String emoji) {
        for (Object row : rows) if (row instanceof List && ((List<?>) row).contains(emoji)) return true;
        return false;
    }

    private interface OnPick {
        void picked(String emoji);
    }

    private static final class Rows extends BaseAdapter {
        private final Context context;
        private final boolean dark;
        private final List<Object> rows;
        private final String selected;
        private final OnPick onPick;

        Rows(Context context, boolean dark, List<Object> rows, String selected, OnPick onPick) {
            this.context = context;
            this.dark = dark;
            this.rows = rows;
            this.selected = selected;
            this.onPick = onPick;
        }

        @Override public int getCount() { return rows.size(); }
        @Override public Object getItem(int position) { return rows.get(position); }
        @Override public long getItemId(int position) { return position; }
        @Override public int getViewTypeCount() { return 2; }
        @Override public int getItemViewType(int position) { return rows.get(position) instanceof String ? 0 : 1; }
        @Override public boolean areAllItemsEnabled() { return false; }
        @Override public boolean isEnabled(int position) { return false; }

        @Override
        public View getView(int position, View reused, ViewGroup parent) {
            Object row = rows.get(position);
            if (row instanceof String) {
                TextView header = reused != null ? (TextView) reused : header();
                header.setText((String) row);
                return header;
            }
            LinearLayout cells = reused != null ? (LinearLayout) reused : cells();
            List<?> emojis = (List<?>) row;
            for (int index = 0; index < COLUMNS; index++) {
                bind((TextView) cells.getChildAt(index), index < emojis.size() ? (String) emojis.get(index) : null);
            }
            return cells;
        }

        private TextView header() {
            TextView header = ZaloUi.text(context, "", dark);
            header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            header.setTextColor(ZaloUi.secondaryText(dark));
            header.setPadding(ZaloUi.px(context, 20), ZaloUi.px(context, 12), ZaloUi.px(context, 20), ZaloUi.px(context, 4));
            return header;
        }

        private LinearLayout cells() {
            LinearLayout cells = new LinearLayout(context);
            cells.setPadding(ZaloUi.px(context, 12), 0, ZaloUi.px(context, 12), 0);
            for (int index = 0; index < COLUMNS; index++) {
                TextView cell = ZaloUi.text(context, "", dark);
                cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
                cell.setGravity(Gravity.CENTER);
                cell.setSingleLine(true);
                cells.addView(cell, new LinearLayout.LayoutParams(0, ZaloUi.px(context, 52), 1));
            }
            return cells;
        }

        private void bind(TextView cell, String emoji) {
            cell.setVisibility(emoji == null ? View.INVISIBLE : View.VISIBLE);
            if (emoji == null) return;
            cell.setText(DefaultReaction.picture(emoji, cell.getTextSize()));
            cell.setContentDescription(emoji);
            boolean on = emoji.equals(selected);
            cell.setSelected(on);
            GradientDrawable mark = null;
            if (on) {
                mark = new GradientDrawable();
                mark.setCornerRadius(ZaloUi.px(context, 12));
                mark.setColor(ZaloUi.accentColor(dark) & 0x00FFFFFF | 0x33000000);
            }
            cell.setBackground(mark);
            cell.setOnClickListener(view -> onPick.picked(emoji));
        }
    }
}
