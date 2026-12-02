package app.bin0culars.extension.reddit;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.List;

final class CustomFeedPickerDialog {

    private static final int MAX_VISIBLE_ROWS = 5;

    private CustomFeedPickerDialog() {}

    static void show(Context context, boolean pendingClear, Runnable onPicked) {
        int textColorPrimary = NavigationBarEditorDialog.resolveColor(context, android.R.attr.textColorPrimary);
        if (textColorPrimary == 0) {
            textColorPrimary = 0xFF000000;
        }
        int textColorSecondary = NavigationBarEditorDialog.resolveColor(context, android.R.attr.textColorSecondary);
        if (textColorSecondary == 0) {
            textColorSecondary = textColorPrimary;
        }
        int colorAccent = NavigationBarEditorDialog.resolveColor(context, android.R.attr.colorAccent);
        if (colorAccent == 0) {
            colorAccent = textColorPrimary;
        }

        int selectableBgRes = resolveSelectableRes(context, android.R.attr.selectableItemBackground);
        int borderlessBgRes = resolveSelectableRes(context, android.R.attr.selectableItemBackgroundBorderless);

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(
                NavigationBarEditorDialog.dp(context, 20),
                NavigationBarEditorDialog.dp(context, 12),
                NavigationBarEditorDialog.dp(context, 20),
                NavigationBarEditorDialog.dp(context, 4));

        List<CustomFeedShortcut.FeedEntry> feeds = CustomFeedShortcut.getKnownFeeds();
        String chosenPath = pendingClear ? null : CustomFeedShortcut.getChosenPath();

        TextView emptyView = new TextView(context);
        emptyView.setText(NavigationBarEditorDialog.getString(context, "bin0culars_nav_shortcut_custom_feed_empty"));
        emptyView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        emptyView.setTextColor(textColorSecondary);
        emptyView.setPadding(0, 0, 0, NavigationBarEditorDialog.dp(context, 12));
        emptyView.setVisibility(feeds.isEmpty() ? View.VISIBLE : View.GONE);
        container.addView(emptyView);

        LinearLayout listLayout = new LinearLayout(context);
        listLayout.setOrientation(LinearLayout.VERTICAL);

        ScrollView scrollView = new ScrollView(context);
        scrollView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scrollView.addView(listLayout);

        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                feeds.size() > MAX_VISIBLE_ROWS
                        ? NavigationBarEditorDialog.dp(context, 280)
                        : ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollParams.bottomMargin = NavigationBarEditorDialog.dp(context, 8);
        scrollView.setVisibility(feeds.isEmpty() ? View.GONE : View.VISIBLE);
        container.addView(scrollView, scrollParams);

        EditText input = new EditText(context);
        input.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        String hint = NavigationBarEditorDialog.getString(context, "bin0culars_nav_shortcut_custom_feed_hint");
        if (!hint.isEmpty()) {
            input.setHint(hint);
        }
        container.addView(input);

        AlertDialog[] dialogRef = new AlertDialog[1];
        String forgetDesc = NavigationBarEditorDialog.getString(context, "bin0culars_nav_shortcut_custom_feed_forget");

        for (CustomFeedShortcut.FeedEntry entry : feeds) {
            boolean isChosen = chosenPath != null && chosenPath.equalsIgnoreCase(entry.path);
            LinearLayout row = buildFeedRow(
                    context,
                    entry,
                    isChosen,
                    textColorPrimary,
                    textColorSecondary,
                    colorAccent,
                    selectableBgRes,
                    borderlessBgRes,
                    forgetDesc,
                    () -> {
                        CustomFeedShortcut.setChosen(entry.path, entry.displayName);
                        if (dialogRef[0] != null) {
                            dialogRef[0].dismiss();
                        }
                        if (onPicked != null) {
                            onPicked.run();
                        }
                    },
                    rowView -> {
                        CustomFeedShortcut.forgetFeed(entry.path);
                        listLayout.removeView(rowView);
                        int remaining = listLayout.getChildCount();
                        if (remaining == 0) {
                            scrollView.setVisibility(View.GONE);
                            emptyView.setVisibility(View.VISIBLE);
                        } else if (remaining <= MAX_VISIBLE_ROWS) {
                            scrollParams.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                            scrollView.setLayoutParams(scrollParams);
                        }
                    });
            listLayout.addView(row);
        }

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(NavigationBarEditorDialog.getString(context, "bin0culars_nav_shortcut_custom_feed_title"))
                .setView(container)
                .setPositiveButton(android.R.string.ok, (d, which) -> {
                    String raw = input.getText() != null ? input.getText().toString() : "";
                    String path = CustomFeedShortcut.normalisePath(raw);
                    if (path != null) {
                        CustomFeedShortcut.setChosen(path, CustomFeedShortcut.nameFromPath(path));
                        if (onPicked != null) {
                            onPicked.run();
                        }
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .create();
        dialogRef[0] = dialog;
        dialog.show();

        Button okButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (okButton != null) {
            okButton.setEnabled(false);
            input.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {}

                @Override
                public void afterTextChanged(Editable s) {
                    String value = s != null ? s.toString() : "";
                    okButton.setEnabled(CustomFeedShortcut.normalisePath(value) != null);
                }
            });
        }
    }

    private interface RowAction {
        void run(View rowView);
    }

    private static LinearLayout buildFeedRow(
            Context context,
            CustomFeedShortcut.FeedEntry entry,
            boolean isChosen,
            int textColorPrimary,
            int textColorSecondary,
            int colorAccent,
            int selectableBgRes,
            int borderlessBgRes,
            String forgetDesc,
            Runnable onSelect,
            RowAction onForget) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(NavigationBarEditorDialog.dp(context, 52));
        row.setPaddingRelative(
                NavigationBarEditorDialog.dp(context, 4),
                NavigationBarEditorDialog.dp(context, 6),
                0,
                NavigationBarEditorDialog.dp(context, 6));
        if (selectableBgRes != 0) {
            row.setBackgroundResource(selectableBgRes);
        }

        LinearLayout textColumn = new LinearLayout(context);
        textColumn.setOrientation(LinearLayout.VERTICAL);

        TextView nameView = new TextView(context);
        nameView.setText(entry.displayName);
        nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        nameView.setTextColor(textColorPrimary);
        nameView.setSingleLine(true);
        nameView.setEllipsize(TextUtils.TruncateAt.END);
        textColumn.addView(nameView);

        TextView pathView = new TextView(context);
        pathView.setText(CustomFeedShortcut.formatShortPath(entry.path));
        pathView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        pathView.setTextColor(textColorSecondary);
        pathView.setSingleLine(true);
        pathView.setEllipsize(TextUtils.TruncateAt.END);
        textColumn.addView(pathView);

        row.addView(textColumn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        if (isChosen) {
            TextView checkView = new TextView(context);
            checkView.setText("\u2713");
            checkView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            checkView.setTypeface(Typeface.DEFAULT_BOLD);
            checkView.setTextColor(colorAccent);
            checkView.setPaddingRelative(
                    NavigationBarEditorDialog.dp(context, 8),
                    0,
                    NavigationBarEditorDialog.dp(context, 4),
                    0);
            row.addView(checkView);
        }

        TextView forgetButton = new TextView(context);
        forgetButton.setText("\u00D7");
        forgetButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        forgetButton.setTextColor(textColorSecondary);
        forgetButton.setGravity(Gravity.CENTER);
        forgetButton.setContentDescription(forgetDesc);
        int btnSize = NavigationBarEditorDialog.dp(context, 40);
        forgetButton.setLayoutParams(new LinearLayout.LayoutParams(btnSize, btnSize));
        if (borderlessBgRes != 0) {
            forgetButton.setBackgroundResource(borderlessBgRes);
        }
        forgetButton.setOnClickListener(v -> onForget.run(row));
        row.addView(forgetButton);

        row.setOnClickListener(v -> onSelect.run());
        return row;
    }

    private static int resolveSelectableRes(Context context, int attr) {
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(attr, tv, true)) {
            return tv.resourceId;
        }
        return 0;
    }
}
