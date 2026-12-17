package app.bin0culars.extension.reddit;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@SuppressWarnings("unused")
public final class NavigationBarEditorDialog implements BinocularsMods.CustomRow {

    private static final float DISABLED_ALPHA = 0.38f;

    public NavigationBarEditorDialog() {}

    @Override
    public String getSummary(Context context) {
        Map<String, Integer> offeredTabs = NavigationBarEditorPatch.getOfferedTabs();
        List<String> visible = new ArrayList<>();
        List<String> removed = new ArrayList<>();
        NavigationBarEditorPatch.computeTabLists(visible, removed);

        List<String> labels = new ArrayList<>(visible.size());
        for (String name : visible) {
            Integer resId = offeredTabs.get(name);
            labels.add(getTabLabel(context, name, resId != null ? resId : 0));
        }
        return TextUtils.join(" · ", labels);
    }

    @Override
    public void open(Context context, Runnable onChanged) {
        List<String> visibleTabs = new ArrayList<>();
        List<String> removedTabs = new ArrayList<>();
        NavigationBarEditorPatch.computeTabLists(visibleTabs, removedTabs);

        List<String> initialVisible = new ArrayList<>(visibleTabs);
        List<String> initialRemoved = new ArrayList<>(removedTabs);
        int textColorPrimary = resolveColor(context, android.R.attr.textColorPrimary);
        if (textColorPrimary == 0) {
            textColorPrimary = 0xFF000000;
        }
        int textColorSecondary = resolveColor(context, android.R.attr.textColorSecondary);
        if (textColorSecondary == 0) {
            textColorSecondary = textColorPrimary;
        }

        NavigationBarPreview preview =
                context.getResources().getConfiguration().screenHeightDp >= 600
                        ? new NavigationBarPreview(context)
                        : null;
        Editor editor = new Editor(context, textColorPrimary, textColorSecondary, preview);
        for (String name : visibleTabs) {
            editor.addVisibleRow(name);
        }
        for (String name : removedTabs) {
            editor.addRemovedRow(name);
        }
        editor.updateEditorState();

        LinearLayout dialogRoot = new LinearLayout(context);
        dialogRoot.setOrientation(LinearLayout.VERTICAL);
        dialogRoot.setPadding(dp(context, 20), dp(context, 12), dp(context, 20), dp(context, 4));

        TextView messageView = new TextView(context);
        messageView.setText(getString(context, NavigationProfileButtonPatch.isPatchIncluded()
                ? "bin0culars_nav_bar_tabs_dialog_summary_profile"
                : "bin0culars_nav_bar_tabs_dialog_summary"));
        messageView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        messageView.setTextColor(textColorSecondary);
        LinearLayout.LayoutParams messageParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        messageParams.bottomMargin = dp(context, 12);
        dialogRoot.addView(messageView, messageParams);

        if (preview != null) {
            LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            previewParams.bottomMargin = dp(context, 12);
            dialogRoot.addView(preview, previewParams);
        }

        ScrollView scrollView = new ScrollView(context);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scrollView.addView(editor.content);
        dialogRoot.addView(
                scrollView,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1.0f));

        new AlertDialog.Builder(context)
                .setTitle(getString(context, "bin0culars_nav_bar_tabs_title"))
                .setView(dialogRoot)
                .setPositiveButton(getString(context, "bin0culars_nav_bar_tabs_save"), (d, w) -> {
                    List<String> newVisible = collectTags(editor.visibleContainer);
                    List<String> newRemoved = collectTags(editor.removedContainer);
                    boolean changed = !newVisible.equals(initialVisible)
                            || !newRemoved.equals(initialRemoved);
                    boolean clearedFavourite = false;
                    if (newRemoved.contains(NavigationShortcuts.FAVOURITE_ID)) {
                        clearedFavourite = NavigationShortcuts.getFavouriteSubreddit() != null;
                        NavigationShortcuts.clearFavouriteSubreddit();
                    }
                    boolean clearedCustomFeed = false;
                    if (newRemoved.contains(NavigationShortcuts.CUSTOM_FEED_ID)) {
                        clearedCustomFeed = CustomFeedShortcut.getChosenPath() != null;
                        CustomFeedShortcut.clearChosen();
                    }
                    if (changed) {
                        NavigationBarEditorPatch.saveTabLists(newVisible, newRemoved);
                    }
                    if ((changed || editor.favouriteChanged || editor.customFeedChanged
                            || clearedFavourite || clearedCustomFeed) && onChanged != null) {
                        onChanged.run();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .setNeutralButton(getString(context, "bin0culars_nav_bar_tabs_reset"), (d, w) -> {
                    if (!NavigationBarEditorPatch.isDefaultState()) {
                        NavigationBarEditorPatch.resetTabSettings();
                        if (onChanged != null) {
                            onChanged.run();
                        }
                    }
                })
                .show();
    }

    private static final class Editor {
        final Context context;
        final Map<String, Integer> offeredTabs = NavigationBarEditorPatch.getOfferedTabs();
        final boolean reorderSupported = NavigationBarEditorPatch.isReorderSupported();
        final int dragIconId;
        final int minusIconId;
        final int addIconId;
        final int textColor;
        final LinearLayout content;
        final LinearLayout visibleContainer;
        final TextView fullNote;
        final TextView removedHeading;
        final LinearLayout removedContainer;
        final List<View> plusButtons = new ArrayList<>();
        final NavigationBarPreview preview;

        View draggingRow;
        float dragStartY;
        float pendingRawY;
        boolean favouriteChanged;
        boolean favouritePendingClear;
        boolean customFeedChanged;
        boolean customFeedPendingClear;

        Editor(
                Context context,
                int textColor,
                int textColorSecondary,
                NavigationBarPreview preview) {
            this.context = context;
            this.preview = preview;
            this.dragIconId = appDrawable(context, "icon_drag");
            this.minusIconId = appDrawable(context, "icon_minus");
            this.addIconId = appDrawable(context, "icon_add");
            this.textColor = textColor;

            content = new LinearLayout(context);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setClipChildren(false);
            content.setClipToPadding(false);

            visibleContainer = new LinearLayout(context);
            visibleContainer.setOrientation(LinearLayout.VERTICAL);
            visibleContainer.setClipChildren(false);
            visibleContainer.setClipToPadding(false);

            fullNote = new TextView(context);
            fullNote.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            fullNote.setTextColor(textColorSecondary);
            fullNote.setPadding(dp(context, 4), dp(context, 8), dp(context, 4), dp(context, 4));
            fullNote.setVisibility(View.GONE);

            removedHeading = new TextView(context);
            removedHeading.setText(getString(context, "bin0culars_nav_bar_tabs_removed"));
            removedHeading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            removedHeading.setTypeface(Typeface.DEFAULT_BOLD);
            removedHeading.setTextColor(textColor);
            removedHeading.setAlpha(0.7f);
            removedHeading.setPadding(dp(context, 4), dp(context, 16), dp(context, 4), dp(context, 4));

            removedContainer = new LinearLayout(context);
            removedContainer.setOrientation(LinearLayout.VERTICAL);

            content.addView(visibleContainer);
            content.addView(fullNote);
            content.addView(removedHeading);
            content.addView(removedContainer);
        }

        private int currentMaxVisibleTabs() {
            boolean searchInBar = false;
            for (int i = 0, count = visibleContainer.getChildCount(); i < count; i++) {
                if ("Search".equals(visibleContainer.getChildAt(i).getTag())) {
                    searchInBar = true;
                    break;
                }
            }
            return NavigationBarEditorPatch.getMaxVisibleTabs(searchInBar);
        }

        private int countVisibleForLimit() {
            int count = 0;
            for (int i = 0, n = visibleContainer.getChildCount(); i < n; i++) {
                if (!NavigationShortcuts.AUTO_SCROLL_ID.equals(visibleContainer.getChildAt(i).getTag())) {
                    count++;
                }
            }
            return count;
        }

        void updateEditorState() {
            if (preview != null) {
                preview.setTabs(collectTags(visibleContainer));
            }
            removedHeading.setVisibility(
                    removedContainer.getChildCount() == 0 ? View.GONE : View.VISIBLE);

            int max = currentMaxVisibleTabs();
            boolean full = countVisibleForLimit() >= max;
            for (View plusButton : plusButtons) {
                plusButton.setEnabled(!full);
                plusButton.setClickable(!full);
                plusButton.setAlpha(full ? DISABLED_ALPHA : 1.0f);
            }
            if (full) {
                String template = getString(context, "bin0culars_nav_bar_tabs_full");
                if (!template.isEmpty()) {
                    fullNote.setText(String.format(Locale.getDefault(), template, max));
                    fullNote.setVisibility(View.VISIBLE);
                    return;
                }
            }
            fullNote.setVisibility(View.GONE);
        }

        @SuppressLint("ClickableViewAccessibility")
        private void attachDragListeners(View target, LinearLayout row) {
            target.setOnTouchListener((v, event) -> {
                if (draggingRow == row) {
                    return handleDragTouch(row, event);
                }
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                    pendingRawY = event.getRawY();
                }
                return false;
            });
            target.setOnLongClickListener(v -> {
                if (visibleContainer.getChildCount() <= 1 || draggingRow != null) {
                    return false;
                }
                startDrag(row, pendingRawY);
                v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                return true;
            });
        }

        @SuppressLint("ClickableViewAccessibility")
        void addVisibleRow(String tabName) {
            LinearLayout row = createRowContainer(context, tabName);
            boolean showHandle = reorderSupported && dragIconId != 0;

            if (showHandle) {
                ImageView handle = createIconView(context, dragIconId, textColor, null);
                handle.setOnTouchListener((v, event) -> {
                    if (visibleContainer.getChildCount() <= 1) {
                        return false;
                    }
                    if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                        if (draggingRow != null) {
                            return false;
                        }
                        startDrag(row, event.getRawY());
                        return true;
                    }
                    return draggingRow == row && handleDragTouch(row, event);
                });
                row.addView(handle);
            }

            Integer resId = offeredTabs.get(tabName);
            TextView label = createRowLabel(
                    context,
                    getTabLabel(context, tabName, resId != null ? resId : 0),
                    textColor,
                    showHandle ? 0 : dp(context, 8));
            if (isConfigurable(tabName)) {
                label.setOnClickListener(v -> openShortcutConfig(tabName, () -> {
                    label.setText(getTabLabel(context, tabName, 0));
                    if (preview != null) {
                        preview.refresh();
                    }
                }));
            }
            row.addView(label, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

            if (!NavigationBarEditorPatch.isUnremovable(tabName)) {
                View minusButton = createActionButton(
                        context,
                        minusIconId,
                        "\u2212",
                        textColor,
                        getString(context, "bin0culars_nav_bar_tabs_remove"));
                minusButton.setOnClickListener(v -> {
                    if (NavigationShortcuts.FAVOURITE_ID.equals(tabName)) {
                        favouritePendingClear = true;
                    } else if (NavigationShortcuts.CUSTOM_FEED_ID.equals(tabName)) {
                        customFeedPendingClear = true;
                    }
                    visibleContainer.removeView(row);
                    addRemovedRow(tabName);
                    updateEditorState();
                });
                row.addView(minusButton);
            }

            if (reorderSupported) {
                attachDragListeners(row, row);
                if (isConfigurable(tabName)) {
                    attachDragListeners(label, row);
                }
            }

            visibleContainer.addView(row);
        }

        void addRemovedRow(String tabName) {
            LinearLayout row = createRowContainer(context, tabName);

            Integer resId = offeredTabs.get(tabName);
            boolean pendingClear = (NavigationShortcuts.FAVOURITE_ID.equals(tabName) && favouritePendingClear)
                    || (NavigationShortcuts.CUSTOM_FEED_ID.equals(tabName) && customFeedPendingClear);
            String labelText = pendingClear
                    ? NavigationShortcuts.getDefaultEditorLabel(context, tabName)
                    : getTabLabel(context, tabName, resId != null ? resId : 0);
            TextView label = createRowLabel(
                    context,
                    labelText,
                    textColor,
                    dp(context, 8));
            label.setAlpha(DISABLED_ALPHA);
            row.addView(label, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

            View plusButton = createActionButton(
                    context,
                    addIconId,
                    "+",
                    textColor,
                    getString(context, "bin0culars_nav_bar_tabs_add"));
            plusButtons.add(plusButton);
            plusButton.setOnClickListener(v -> {
                if (countVisibleForLimit() >= currentMaxVisibleTabs()) {
                    return;
                }
                if (isConfigurable(tabName)) {
                    openShortcutConfig(tabName, () -> {
                        if (row.getParent() != removedContainer
                                || countVisibleForLimit() >= currentMaxVisibleTabs()) {
                            return;
                        }
                        plusButtons.remove(plusButton);
                        removedContainer.removeView(row);
                        addVisibleRow(tabName);
                        updateEditorState();
                    });
                    return;
                }
                plusButtons.remove(plusButton);
                removedContainer.removeView(row);
                addVisibleRow(tabName);
                updateEditorState();
            });
            row.addView(plusButton);

            removedContainer.addView(row);
        }

        private void openShortcutConfig(String tabName, Runnable onPicked) {
            if (NavigationShortcuts.FAVOURITE_ID.equals(tabName)) {
                showFavouriteDialog(() -> {
                    favouriteChanged = true;
                    onPicked.run();
                });
            } else if (NavigationShortcuts.CUSTOM_FEED_ID.equals(tabName)) {
                CustomFeedPickerDialog.show(context, customFeedPendingClear, () -> {
                    customFeedPendingClear = false;
                    customFeedChanged = true;
                    onPicked.run();
                });
            }
        }

        private void showFavouriteDialog(Runnable onSaved) {
            EditText input = new EditText(context);
            input.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            input.setSingleLine(true);
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
            String hint = getString(context, "bin0culars_nav_shortcut_favourite_hint");
            if (!hint.isEmpty()) {
                input.setHint(hint);
            }
            String saved = favouritePendingClear ? null : NavigationShortcuts.getFavouriteSubreddit();
            if (saved != null) {
                input.setText(saved);
                input.setSelection(saved.length());
            }

            LinearLayout container = new LinearLayout(context);
            container.setOrientation(LinearLayout.VERTICAL);
            container.setPadding(dp(context, 20), dp(context, 12), dp(context, 20), dp(context, 4));
            container.addView(input);

            AlertDialog dialog = new AlertDialog.Builder(context)
                    .setTitle(getString(context, "bin0culars_nav_shortcut_favourite_title"))
                    .setView(container)
                    .setPositiveButton(android.R.string.ok, (d, which) -> {
                        String raw = input.getText() != null ? input.getText().toString() : "";
                        String normalised = NavigationShortcuts.normaliseSubreddit(raw);
                        if (normalised != null) {
                            NavigationShortcuts.setFavouriteSubreddit(normalised);
                            favouritePendingClear = false;
                            onSaved.run();
                        }
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .create();
            dialog.show();

            Button okButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if (okButton != null) {
                String initial = input.getText() != null ? input.getText().toString() : "";
                okButton.setEnabled(NavigationShortcuts.normaliseSubreddit(initial) != null);
                input.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {}

                    @Override
                    public void afterTextChanged(Editable s) {
                        String value = s != null ? s.toString() : "";
                        okButton.setEnabled(NavigationShortcuts.normaliseSubreddit(value) != null);
                    }
                });
            }
        }

        private void startDrag(View row, float rawY) {
            row.animate().cancel();
            row.setTranslationY(0);
            visibleContainer.requestDisallowInterceptTouchEvent(true);
            draggingRow = row;
            dragStartY = rawY;
            row.setAlpha(0.7f);
            row.setElevation(dp(context, 6));
        }

        private boolean handleDragTouch(View row, MotionEvent event) {
            LinearLayout container = visibleContainer;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_MOVE: {
                    float offset = event.getRawY() - dragStartY;
                    int index = container.indexOfChild(row);
                    // Move the neighbour instead of the dragged row so the active touch stream stays intact.
                    if (offset > 0 && index < container.getChildCount() - 1) {
                        View next = container.getChildAt(index + 1);
                        if (offset > next.getHeight() / 2f) {
                            container.removeView(next);
                            container.addView(next, index);
                            dragStartY += next.getHeight();
                            offset -= next.getHeight();
                            if (preview != null) {
                                preview.setTabs(collectTags(container));
                            }
                        }
                    } else if (offset < 0 && index > 0) {
                        View previous = container.getChildAt(index - 1);
                        if (-offset > previous.getHeight() / 2f) {
                            container.removeView(previous);
                            container.addView(previous, index);
                            dragStartY -= previous.getHeight();
                            offset += previous.getHeight();
                            if (preview != null) {
                                preview.setTabs(collectTags(container));
                            }
                        }
                    }
                    row.setTranslationY(offset);
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    container.requestDisallowInterceptTouchEvent(false);
                    row.animate().translationY(0).setDuration(150).start();
                    row.setAlpha(1f);
                    row.setElevation(0f);
                    draggingRow = null;
                    updateEditorState();
                    return true;
                default:
                    return false;
            }
        }
    }

    private static LinearLayout createRowContainer(Context context, String tabName) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(context, 48));
        row.setTag(tabName);
        return row;
    }

    private static TextView createRowLabel(Context context, String text, int textColor, int startPadding) {
        TextView label = new TextView(context);
        label.setText(text);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        label.setTextColor(textColor);
        label.setPaddingRelative(startPadding, 0, dp(context, 8), 0);
        return label;
    }

    private static ImageView createIconView(
            Context context,
            int iconId,
            int tintColor,
            String contentDescription) {
        ImageView icon = new ImageView(context);
        icon.setImageResource(iconId);
        icon.setImageTintList(ColorStateList.valueOf(tintColor));
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int pad = dp(context, 12);
        icon.setPadding(pad, pad, pad, pad);
        icon.setContentDescription(contentDescription);
        int size = dp(context, 48);
        icon.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        return icon;
    }

    private static View createActionButton(
            Context context,
            int iconId,
            String fallbackText,
            int tintColor,
            String contentDescription) {
        View button;
        if (iconId != 0) {
            button = createIconView(context, iconId, tintColor, contentDescription);
        } else {
            TextView textButton = new TextView(context);
            textButton.setText(fallbackText);
            textButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            textButton.setTextColor(tintColor);
            textButton.setGravity(Gravity.CENTER);
            textButton.setContentDescription(contentDescription);
            int size = dp(context, 48);
            textButton.setLayoutParams(new LinearLayout.LayoutParams(size, size));
            button = textButton;
        }
        TypedValue rippleValue = new TypedValue();
        if (context.getTheme().resolveAttribute(
                android.R.attr.selectableItemBackgroundBorderless, rippleValue, true)
                && rippleValue.resourceId != 0) {
            button.setBackgroundResource(rippleValue.resourceId);
        }
        return button;
    }

    private static List<String> collectTags(LinearLayout container) {
        List<String> tags = new ArrayList<>(container.getChildCount());
        for (int i = 0, count = container.getChildCount(); i < count; i++) {
            tags.add((String) container.getChildAt(i).getTag());
        }
        return tags;
    }

    static String getTabLabel(Context context, String tabName, int labelResId) {
        String shortcutLabel = NavigationShortcuts.getEditorLabel(context, tabName);
        if (shortcutLabel != null && !shortcutLabel.isEmpty()) {
            return shortcutLabel;
        }
        if (labelResId != 0) {
            try {
                String label = context.getString(labelResId);
                if (!label.isEmpty()) {
                    return label;
                }
            } catch (Resources.NotFoundException ignored) {
            }
        }
        switch (tabName) {
            case "Home":
                return getString(context, "bin0culars_nav_bar_tab_home");
            case "Communities":
            case "MyCommunities":
                return getString(context, "bin0culars_nav_bar_tab_communities");
            case "Answers":
                return getString(context, "bin0culars_nav_bar_tab_answers");
            case "Post":
                return getString(context, "bin0culars_nav_bar_tab_create");
            case "Chat":
                return getString(context, "bin0culars_nav_bar_tab_chat");
            case "Inbox":
            case "UnifiedInbox":
                return getString(context, "bin0culars_nav_bar_tab_inbox");
            case "Games":
                return getString(context, "bin0culars_nav_bar_tab_games");
            case "Profile":
                return getString(context, "bin0culars_nav_bar_tab_profile");
            case "Search":
                return getString(context, "bin0culars_nav_bar_tab_search");
            default:
                return tabName;
        }
    }

    static int appDrawable(Context context, String name) {
        return context.getResources().getIdentifier(name, "drawable", context.getPackageName());
    }

    static String getString(Context context, String name) {
        try {
            int id = context.getResources().getIdentifier(name, "string", context.getPackageName());
            if (id != 0) {
                return context.getString(id);
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private static boolean isConfigurable(String tabName) {
        return NavigationShortcuts.FAVOURITE_ID.equals(tabName)
                || NavigationShortcuts.CUSTOM_FEED_ID.equals(tabName);
    }

    static int dp(Context context, float dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                context.getResources().getDisplayMetrics());
    }

    static int resolveColor(Context context, int attr) {
        TypedValue typedValue = new TypedValue();
        if (context.getTheme().resolveAttribute(attr, typedValue, true)) {
            if (typedValue.type >= TypedValue.TYPE_FIRST_COLOR_INT
                    && typedValue.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return typedValue.data;
            }
            if (typedValue.resourceId != 0) {
                try {
                    return context.getColor(typedValue.resourceId);
                } catch (Throwable ignored) {
                }
            }
        }
        return 0;
    }
}
