/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.settings;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RotateDrawable;
import android.os.Bundle;
import android.os.SystemClock;
import android.preference.Preference;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.settings.Setting;
import app.hushtumblr.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.hushtumblr.extension.tumblr.ui.BottomBarTabs;

/**
 * Owns the Tab order row, reorder list dialog, pending-save wait loop and draft/focus state for
 * {@link HushTumblrPreferenceFragment}.
 */
@SuppressWarnings("deprecation")
final class TabOrderEditor {
    private static final String TAB_DRAFT_STATE = "hushtumblr_tab_draft";
    static final long WAIT_STEP = 250;
    static final long WAIT_LIMIT = 10_000;

    private final HushTumblrPreferenceFragment page;
    @Nullable private String draft;
    /** The saved order when {@link #draft} was tried, to tell a newer save apart. */
    @Nullable private String draftBase;
    @Nullable private String focused;
    @Nullable private AlertDialog dialog;
    private boolean restoreOnResume;
    /** When a Tab order tap started waiting for a save, or 0. */
    private long waitStarted;

    TabOrderEditor(HushTumblrPreferenceFragment page) {
        this.page = page;
    }

    void restoreState(@Nullable Bundle savedInstanceState) {
        if (savedInstanceState == null) return;
        draft = savedInstanceState.getString(TAB_DRAFT_STATE);
        draftBase = savedInstanceState.getString(TAB_DRAFT_STATE + "_base");
        focused = savedInstanceState.getString(TAB_DRAFT_STATE + "_focus");
        restoreOnResume = savedInstanceState.getBoolean(TAB_DRAFT_STATE + "_open");
    }

    void saveState(Bundle outState) {
        if (draft != null) {
            outState.putString(TAB_DRAFT_STATE, draft);
            outState.putString(TAB_DRAFT_STATE + "_base", draftBase);
        }
        outState.putString(TAB_DRAFT_STATE + "_focus", focused);
        outState.putBoolean(TAB_DRAFT_STATE + "_open", dialog != null && dialog.isShowing());
    }

    void resumeIfPending() {
        if (!restoreOnResume || page.getContext() == null) return;
        // Once per rebuilt screen: a list that can't open now isn't reopened on every resume.
        restoreOnResume = false;
        Preference row = page.findPreference(HushTumblrPreferenceFragment.TAB_ORDER_ROW);
        if (row != null) show(HushTumblrPreferenceFragment.themed(page.getContext()), row);
    }

    void close() {
        dialog = null;
        waitStarted = 0;
    }

    /** The row that opens the tab order list. Its summary names the order chosen. */
    Preference row(Context context) {
        HushTumblrPreferenceFragment.Row row = new HushTumblrPreferenceFragment.Row(context);
        row.setKey(HushTumblrPreferenceFragment.TAB_ORDER_ROW);
        row.setTitle(L10n.t("Tab order"));
        row.setPersistent(false);
        row.setSummary(summary(TextSettings.TAB_ORDER.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            show(context, p);
            return true;
        });
        return row;
    }

    private void openAfterSave(Context context, Preference row) {
        boolean sameRow = page.isAdded() && page.findPreference(HushTumblrPreferenceFragment.TAB_ORDER_ROW) == row;
        if (sameRow && HushTumblrPreferenceFragment.hasPendingEdits()
                && SystemClock.uptimeMillis() - waitStarted < WAIT_LIMIT) {
            Utils.runOnMainThreadDelayed(() -> openAfterSave(context, row), WAIT_STEP);
            return;
        }
        waitStarted = 0;
        row.setSummary(summary(TextSettings.TAB_ORDER.savedValue()));
        if (!sameRow) return;
        if (HushTumblrPreferenceFragment.hasPendingEdits()) {
            // The reader may have opened another page during the wait.
            page.rowResult(HushTumblrPreferenceFragment.TAB_ORDER_ROW,
                    L10n.t("Couldn't start that. Try again in a moment."));
        } else if (page.isResumed() && dialog == null) {
            show(context, row);
        }
    }

    /**
     * The tabs on the bar in the order chosen. A tap on one moves it a place up and saves the order
     * at once, keeping the list open, so a tab can be walked to the top. Tumblr's order clears the
     * choice. The bar is built as Tumblr starts, so it shows after a restart.
     */
    private void show(Context context, Preference row) {
        if (dialog != null && dialog.isShowing()) return;
        if (HushTumblrPreferenceFragment.hasPendingEdits()) {
            // The list reads the saved order, so it waits for the save in flight and then opens.
            if (waitStarted == 0) {
                waitStarted = SystemClock.uptimeMillis();
                row.setSummary(L10n.t("Saving changes"));
                Utils.runOnMainThreadDelayed(() -> openAfterSave(context, row), WAIT_STEP);
            }
            return;
        }
        String savedOrder = TextSettings.TAB_ORDER.savedValue();
        // A draft is done with once it's saved, or once another order was saved since it failed,
        // such as by an import or Tumblr's order: Retry would put the older choice back over it.
        if (draft != null && (draft.equals(savedOrder) || (draftBase != null && !draftBase.equals(savedOrder)))) {
            draft = null;
            draftBase = null;
        }
        List<String> order = new ArrayList<>(BottomBarTabs.choices(TextSettings.TAB_ORDER.savedValue()));
        String[] focusedTab = {focused != null && order.contains(focused) ? focused : order.get(0)};
        SettingsFeedback feedback = new SettingsFeedback();
        LinearLayout feedbackRegion = new LinearLayout(context);
        feedbackRegion.setOrientation(LinearLayout.VERTICAL);
        int inset = Math.round(24 * context.getResources().getDisplayMetrics().density);
        feedbackRegion.setPaddingRelative(inset, 0, inset, inset / 2);
        // Room for two lines from the start, so a result coming and going under the list doesn't
        // resize the dialog and slide the tabs out from under a finger. A longer one still fits.
        FrameLayout feedbackRoom = new FrameLayout(context);
        TextView lineProbe = new TextView(context);
        lineProbe.setTextSize(14);
        lineProbe.setText("A\nA");
        lineProbe.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        feedbackRoom.setMinimumHeight(Math.round(8 * context.getResources().getDisplayMetrics().density)
                + lineProbe.getMeasuredHeight() + inset / 2);
        feedbackRoom.addView(feedbackRegion, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        ArrayAdapter<String> labels = new ArrayAdapter<String>(context,
                android.R.layout.simple_list_item_1, tabLabels(order)) {
            @Override public View getView(int position, View recycled, ViewGroup parent) {
                TextView label = (TextView) super.getView(position, recycled, parent);
                float density = label.getResources().getDisplayMetrics().density;
                Drawable glyph = SettingsIcons.icon(context, SettingsIcons.BACK,
                        position == 0 ? ScreenColors.DEFAULT.summary : ScreenColors.DEFAULT.accent);
                // Up has the same direction in every language, unlike the source Back arrow.
                glyph.setAutoMirrored(false);
                RotateDrawable up = new RotateDrawable();
                up.setDrawable(glyph);
                up.setFromDegrees(90);
                up.setToDegrees(90);
                up.setLevel(10000);
                int size = Math.round(24 * density);
                up.setBounds(0, 0, size, size);
                label.setCompoundDrawablesRelative(null, null, up, null);
                label.setCompoundDrawablePadding(Math.round(16 * density));
                return label;
            }
        };
        AlertDialog shown = page.show(new AlertDialog.Builder(context)
                .setTitle(L10n.t("Tap a tab to move it up"))
                .setAdapter(labels, null)
                .setNeutralButton(L10n.t("Tumblr's order"), null)
                .setNegativeButton(L10n.t("Retry"), null)
                .setPositiveButton(L10n.t("Done"), null));
        if (shown == null) return;
        // A "try again" from a tap that waited too long is done with once the list is open.
        if (row instanceof HushTumblrPreferenceFragment.Row
                && ((HushTumblrPreferenceFragment.Row) row).feedback.message() != null) {
            ((HushTumblrPreferenceFragment.Row) row).feedback.clear();
        }
        placeUnderList(shown, feedbackRoom);
        dialog = shown;
        restoreOnResume = false;
        shown.setOnDismissListener(closed -> {
            page.shownDialogs.remove(shown);
            if (dialog == shown) dialog = null;
        });
        feedback.bind(feedbackRegion, () -> shown.isShowing() && page.isAdded() && page.shownDialogs.contains(shown));
        Button retry = shown.getButton(AlertDialog.BUTTON_NEGATIVE);
        retry.setVisibility(draft == null ? View.GONE : View.VISIBLE);
        if (draft != null) feedback.show(L10n.t("Couldn't save the tab order. Your earlier order is unchanged. Try again."));
        boolean[] saving = {false};
        // Only a save that moved a tab says where it went. Putting Tumblr's order back moves nothing.
        boolean[] moving = {false};
        Consumer<Boolean> refreshed = saved -> {
            saving[0] = false;
            order.clear();
            order.addAll(BottomBarTabs.choices(TextSettings.TAB_ORDER.savedValue()));
            // One change, never an empty list in between: an empty list can't hold focus, and the
            // keyboard's focus would go to the buttons.
            labels.setNotifyOnChange(false);
            labels.clear();
            labels.addAll(tabLabels(order));
            labels.notifyDataSetChanged();
            row.setSummary(summary(TextSettings.TAB_ORDER.savedValue()));
            retry.setVisibility(draft == null ? View.GONE : View.VISIBLE);
            // A failure already said so under the list. A save says where the tab went and what a
            // restart still owes, there too, and the list reads it once.
            if (saved) {
                String moved = moving[0] && order.contains(focusedTab[0])
                        ? L10n.f("%1$s moved to position %2$d of %3$d.", tabLabel(focusedTab[0]),
                        order.indexOf(focusedTab[0]) + 1, order.size()) : null;
                boolean restart = AbstractPreferenceFragment.restartPending.contains(TextSettings.TAB_ORDER.key);
                if (moved != null) feedback.show(restart ? HushTumblrPreferenceFragment.afterResult(moved) : moved);
                else if (restart) feedback.show(HushTumblrPreferenceFragment.restartMessageText(context));
                else feedback.clear();
            }
            focusTab(shown, order, focusedTab[0]);
        };
        retry.setOnClickListener(ignored -> {
            if (saving[0] || draft == null || !shown.isShowing() || !page.isAdded()) return;
            saving[0] = true;
            moving[0] = !draft.isEmpty();
            save(draft, shown, feedback, refreshed);
        });
        shown.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(ignored -> {
            if (saving[0] || !shown.isShowing() || !page.isAdded()) return;
            saving[0] = true;
            moving[0] = false;
            save("", shown, feedback, refreshed);
        });
        // A click listener of its own, so a tap moves the tab without closing the list.
        shown.getListView().setOnItemClickListener((parent, view, position, id) -> {
            if (saving[0] || !shown.isShowing() || !page.isAdded()) return;
            String movedTab = order.get(position);
            if (position == 0) {
                // Under the list, where a long translation at large text isn't cut off as a toast's
                // would be. A failed save still waiting on Retry keeps its next step under it.
                String first = L10n.f("%1$s is already first.", tabLabel(movedTab));
                feedback.show(draft == null ? first : first + "\n"
                        + L10n.t("Couldn't save the tab order. Your earlier order is unchanged. Try again."));
                return;
            }
            focusedTab[0] = movedTab;
            focused = movedTab;
            List<String> moved = BottomBarTabs.movedUp(order, position);
            saving[0] = true;
            moving[0] = true;
            save(BottomBarTabs.join(moved), shown, feedback, refreshed);
        });
    }

    /**
     * Puts [region] under a list dialog's list, in the list's own panel. A custom view beside a list
     * stops Android's dialog layout from shrinking the list, which pushes the buttons off a small
     * screen at large text. Here the list gives up the height the region needs instead.
     */
    static void placeUnderList(AlertDialog dialog, View region) {
        ListView list = dialog.getListView();
        if (list == null || !(list.getParent() instanceof ViewGroup)) return;
        ViewGroup panel = (ViewGroup) list.getParent();
        int index = panel.indexOfChild(list);
        ViewGroup.LayoutParams params = list.getLayoutParams();
        panel.removeViewAt(index);
        LinearLayout column = new LinearLayout(list.getContext());
        column.setOrientation(LinearLayout.VERTICAL);
        column.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        column.addView(region, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        panel.addView(column, index, params);
    }

    /** Keeps focus on [tab] in its new place, where a screen reader gives its position in the list. */
    private void focusTab(AlertDialog shown, List<String> order, String tab) {
        ListView list = shown.getListView();
        list.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override public void onGlobalLayout() {
                list.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                if (!shown.isShowing() || !page.isAdded()) return;
                View target = list.getChildAt(order.indexOf(tab) - list.getFirstVisiblePosition());
                if (target != null) {
                    target.requestFocus();
                    target.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null);
                }
            }
        });
        list.setSelection(order.indexOf(tab));
        list.requestLayout();
    }

    private void save(String value, AlertDialog shown, SettingsFeedback feedback, Consumer<Boolean> done) {
        draft = value;
        draftBase = TextSettings.TAB_ORDER.savedValue();
        HushTumblrPreferenceFragment.setEditorBusy(shown, true);
        // The list stays on, as a list switched off lets go of keyboard focus and Android hands it
        // to the buttons. The tab taps check `saving` instead.
        // Under the list until the save answers. A save done within the frame replaces it unread.
        feedback.show(L10n.t("Saving changes"));
        boolean[] outcome = {false};
        if (!HushTumblrPreferenceFragment.submitEdit(() -> {
            boolean saved = false;
            try {
                synchronized (Setting.class) {
                    String before = TextSettings.TAB_ORDER.persistedValue();
                    saved = SettingsBackup.saveText(TextSettings.TAB_ORDER, value);
                    if (saved) {
                        HushTumblrPreferenceFragment.noteRestartPending(
                                Collections.singletonMap(TextSettings.TAB_ORDER, before));
                    }
                }
            } catch (SettingsBackup.Rejected | RuntimeException refused) {
                // No draft or tab names belong in the log.
            }
            outcome[0] = saved;
        }, () -> {
            if (outcome[0] && value.equals(draft)) {
                draft = null;
                draftBase = null;
            }
            if (!shown.isShowing() || !page.isAdded() || !page.shownDialogs.contains(shown)) return;
            HushTumblrPreferenceFragment.setEditorBusy(shown, false);
            if (!outcome[0]) feedback.show(L10n.t("Couldn't save the tab order. Your earlier order is unchanged. Try again."));
            else page.onRestartPendingChanged();
            done.accept(outcome[0]);
        })) {
            HushTumblrPreferenceFragment.setEditorBusy(shown, false);
            feedback.show(L10n.t("Couldn't start that. Try again in a moment."));
            done.accept(false);
        }
    }

    /** What the tab order [saved] does, for its row's summary. */
    static String summary(String saved) {
        if (BottomBarTabs.parse(saved).isEmpty()) return L10n.t("The bottom bar keeps Tumblr's order.");
        return L10n.f("Tabs go in this order: %1$s.", tabsShown(saved));
    }

    /**
     * The tabs of the order [saved] by their labels, joined the way the text's language writes a
     * list. The row's summary and the settings file preview both say the order this way.
     */
    static String tabsShown(String saved) {
        List<String> labels = new ArrayList<>();
        for (String name : BottomBarTabs.choices(saved)) labels.add(L10n.isolate(tabLabel(name)));
        return L10n.join(labels);
    }

    /** What the tab order list calls the tab named [name] in Tumblr's tab enum. */
    static String tabLabel(String name) {
        switch (name) {
            case "Search":
                return L10n.t("Explore");
            case "TumblrTV":
                return L10n.t("Tumblr TV");
            case "Communities":
                return L10n.t("Communities");
            case "Notifications":
                return L10n.t("Notifications");
            case "Account":
                return L10n.t("Account");
            default:
                return L10n.t("Dashboard");
        }
    }

    private static List<String> tabLabels(List<String> names) {
        List<String> labels = new ArrayList<>(names.size());
        for (String name : names) labels.add(tabLabel(name));
        return labels;
    }
}
