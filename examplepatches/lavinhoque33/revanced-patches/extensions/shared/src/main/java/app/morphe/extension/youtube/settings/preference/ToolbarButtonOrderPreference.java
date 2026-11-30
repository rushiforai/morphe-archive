/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-29.
 */

package app.morphe.extension.youtube.settings.preference;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.Context;
import android.preference.Preference;
import android.util.AttributeSet;
import android.util.Pair;
import android.util.TypedValue;
import android.view.DragEvent;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.general.ToolbarButton;
import app.morphe.extension.youtube.patches.general.ToolbarButtonOrder;
import app.morphe.extension.youtube.patches.general.ToolbarButtonOrderPatch;
import app.morphe.extension.youtube.patches.ghostplay.GhostPlayPatch;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Lets the user arrange the buttons of the top toolbar, including the buttons RVX adds, by dragging them.
 * <p>
 * The order is saved when the dialog's OK button is pressed, and the toolbars are laid out again at once.
 * A button that is hidden by its own setting is listed too, dimmed, so the order stays complete
 * when the button is shown again.
 */
@SuppressWarnings({"unused", "deprecation"})
public class ToolbarButtonOrderPreference extends Preference {

    /** The height of one row of the list. */
    private static final int ROW_HEIGHT_DIP = 48;

    public ToolbarButtonOrderPreference(Context context, AttributeSet attrs,
                                        int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init();
    }

    public ToolbarButtonOrderPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public ToolbarButtonOrderPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ToolbarButtonOrderPreference(Context context) {
        super(context);
        init();
    }

    private void init() {
        setSelectable(true);
        setPersistent(false);
        updateSummary();
    }

    /** Updates the summary after an import or a change made by another preference instance. */
    public void updateSummary() {
        StringBuilder summary = new StringBuilder();
        for (ToolbarButton button : ToolbarButtonOrder.editorOrder(Settings.TOOLBAR_BUTTON_ORDER.get())) {
            if (isHidden(button)) continue;

            if (summary.length() > 0) summary.append(" → ");
            summary.append(getLabel(button));
        }
        setSummary(summary.toString());
    }

    @Override
    protected void onClick() {
        showOrderDialog();
    }

    private void showOrderDialog() {
        Context context = getContext();
        PendingOrder pendingOrder = new PendingOrder();
        ToolbarButtonAdapter adapter = new ToolbarButtonAdapter(context, pendingOrder.buttons);

        ListView listView = getListView(context, adapter);

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        TextView instructions = new TextView(context);
        instructions.setText(str("revanced_toolbar_button_order_instructions"));
        instructions.setTextColor(BaseThemeUtils.getAppForegroundColor());
        instructions.setPadding(Utils.dipToPixels(8), 0, Utils.dipToPixels(8), Utils.dipToPixels(12));
        content.addView(instructions);
        content.addView(listView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                Utils.dipToPixels(ROW_HEIGHT_DIP * pendingOrder.buttons.size())));

        Pair<Dialog, LinearLayout> dialogPair = CustomDialog.create(
                context,
                getTitle() != null ? getTitle().toString() : "",
                null,
                null,
                null,
                () -> {
                    if (pendingOrder.save()) ToolbarButtonOrderPatch.refreshToolbars();
                    updateSummary();
                },
                null,
                str("revanced_settings_reset"),
                () -> {
                    pendingOrder.reset();
                    adapter.notifyDataSetChanged();
                },
                false
        );

        LinearLayout mainLayout = dialogPair.second;
        mainLayout.addView(content, mainLayout.getChildCount() - 1,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
        dialogPair.first.show();
    }

    @NonNull
    private static ListView getListView(Context context, ToolbarButtonAdapter adapter) {
        ListView listView = new ListView(context);
        listView.setAdapter(adapter);
        listView.setOnDragListener((view, event) -> {
            switch (event.getAction()) {
                case DragEvent.ACTION_DRAG_STARTED:
                    return event.getClipDescription() != null
                            && event.getClipDescription().hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN);
                case DragEvent.ACTION_DRAG_LOCATION:
                    Object state = event.getLocalState();
                    int targetPosition = listView.pointToPosition(0, (int) event.getY());
                    if (state instanceof ToolbarButton button
                            && targetPosition != AdapterView.INVALID_POSITION) {
                        adapter.moveButton(button, targetPosition, listView);
                    }
                    return true;
                default:
                    return true;
            }
        });
        return listView;
    }

    /** Stages edits until OK. Saving the default order removes the setting, so the toolbar is stock again. */
    static final class PendingOrder {
        final List<ToolbarButton> buttons = new ArrayList<>(
                ToolbarButtonOrder.editorOrder(Settings.TOOLBAR_BUTTON_ORDER.get()));

        void reset() {
            buttons.clear();
            buttons.addAll(ToolbarButton.defaultOrder());
        }

        /** @return If the saved order changed. */
        boolean save() {
            String serialized = buttons.equals(ToolbarButton.defaultOrder())
                    ? "" : ToolbarButtonOrder.serialize(buttons);
            boolean changed = !serialized.equals(Settings.TOOLBAR_BUTTON_ORDER.get());
            Settings.TOOLBAR_BUTTON_ORDER.save(serialized);
            return changed;
        }
    }

    /**
     * @return If the setting of the button stops it from being shown. The Settings shortcut is never hidden
     * here, because YouTube's own gear on the You tab is a toolbar button that this order also moves.
     */
    static boolean isHidden(ToolbarButton button) {
        return switch (button) {
            case CAST -> Settings.HIDE_TOOLBAR_CAST_BUTTON.get();
            case MESSAGES -> Settings.HIDE_TOOLBAR_MESSAGES_BUTTON.get();
            case CREATE -> Settings.HIDE_TOOLBAR_CREATE_BUTTON.get();
            case NOTIFICATIONS -> Settings.HIDE_TOOLBAR_NOTIFICATION_BUTTON.get();
            case GHOST -> !(GhostPlayPatch.isEnabled() && Settings.GHOST_PLAY_TOOLBAR_BUTTON.get());
            case SEARCH -> Settings.HIDE_TOOLBAR_SEARCH_BUTTON.get();
            case SETTINGS -> false;
            case DOWNLOADS -> !(Settings.IN_APP_DOWNLOADER.get() && Settings.SHOW_OFFLINE_LIBRARY_BUTTON.get());
        };
    }

    static String getLabel(ToolbarButton button) {
        return str(button.getLabelKey());
    }

    private static final class ToolbarButtonAdapter extends BaseAdapter {
        private final Context context;
        private final List<ToolbarButton> buttons;
        private final int foregroundColor;

        private ToolbarButtonAdapter(Context context, List<ToolbarButton> buttons) {
            this.context = context;
            this.buttons = buttons;
            this.foregroundColor = BaseThemeUtils.getAppForegroundColor();
        }

        @Override
        public int getCount() {
            return buttons.size();
        }

        @Override
        public ToolbarButton getItem(int position) {
            return buttons.get(position);
        }

        @Override
        public long getItemId(int position) {
            return getItem(position).ordinal();
        }

        @SuppressLint({"ClickableViewAccessibility", "SetTextI18n"})
        @NonNull
        @Override
        public View getView(int position, View convertView, @NonNull ViewGroup parent) {
            ToolbarButton button = getItem(position);
            boolean hidden = isHidden(button);
            LinearLayout row = new LinearLayout(context);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(Utils.dipToPixels(ROW_HEIGHT_DIP));
            row.setPadding(Utils.dipToPixels(8), 0, Utils.dipToPixels(8), 0);

            TextView label = new TextView(context);
            label.setText(hidden ? str("revanced_toolbar_button_order_hidden", getLabel(button)) : getLabel(button));
            label.setAlpha(hidden ? 0.45f : 1.0f);
            label.setTextColor(foregroundColor);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            row.addView(label, new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

            TextView handle = new TextView(context);
            handle.setText("═");
            handle.setTextColor(foregroundColor);
            handle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
            handle.setGravity(Gravity.CENTER);
            handle.setMinWidth(Utils.dipToPixels(ROW_HEIGHT_DIP));
            handle.setContentDescription(str("revanced_toolbar_button_order_drag_handle", getLabel(button)));
            handle.setOnTouchListener((view, event) -> {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    ClipData clipData = ClipData.newPlainText("toolbar_button", button.getId());
                    View.DragShadowBuilder shadowBuilder = new View.DragShadowBuilder(view);
                    view.startDragAndDrop(clipData, shadowBuilder, button, 0);
                }
                return true;
            });
            row.addView(handle, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.MATCH_PARENT));
            return row;
        }

        private void moveButton(ToolbarButton button, int targetPosition, ListView listView) {
            int currentPosition = buttons.indexOf(button);
            if (currentPosition < 0 || currentPosition == targetPosition
                    || targetPosition < 0 || targetPosition >= buttons.size()) {
                return;
            }

            buttons.remove(currentPosition);
            buttons.add(targetPosition, button);
            notifyDataSetChanged();
            listView.setSelection(targetPosition);
        }
    }
}
