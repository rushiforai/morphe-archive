package dev.jason.gboardpatches.extension.toprowswipe;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.util.Log;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSlotActions.ResetSlotsAction;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSlotActions.ShowAddActionDialogAction;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSlotActions.ShowManageGroupsAction;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSlotActions.ShowReorderActionsDialogAction;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSlotActions.ShowSlotEditorAction;

public final class GboardTopRowSwipeActionsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";
    private final GboardTopRowSwipeStrings entryStrings;
    private String selectedGroupId = GboardTopRowSwipeSettings.DEFAULT_GROUP_ID;

    public GboardTopRowSwipeActionsFeature() { this(null); }
    public GboardTopRowSwipeActionsFeature(Context context) { this.entryStrings = GboardTopRowSwipeStrings.from(context); }

    @Override public String getEntryTitle() { return entryStrings.manageActionsTitle; }
    @Override public String getEntrySummary() { return entryStrings.actionsHeaderSummary; }
    @Override public boolean isAvailable(Context c) {
        return GboardPatchesFeatureAvailability.hasFeature(c, GboardPatchesFeatureAvailability.FEATURE_TOP_ROW_SWIPE);
    }
    public String getSelectedGroupId() { return selectedGroupId; }
    public void setSelectedGroupId(String groupId) {
        if (groupId != null && !groupId.trim().isEmpty()) this.selectedGroupId = groupId.trim();
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context context = host != null ? host.getContext() : null;
        GboardTopRowSwipeStrings strings = GboardTopRowSwipeStrings.from(context);
        try {
            if (context == null) return GboardTopRowSwipeScreenBuilder.buildErrorScreen(strings);
            GboardTopRowSwipeSettings.ensureDefaults(context);
            SharedPreferences prefs = GboardTopRowSwipeSettings.preferences(context);
            List<GboardTopRowSwipeSettings.ActionGroup> groups = GboardTopRowSwipeSettings.readGroups(prefs);
            List<GboardTopRowSwipeSettings.SlotText> allActions = GboardTopRowSwipeSettings.readActions(prefs);
            boolean swipeGestureEnabled = GboardTopRowSwipeSettings.readSwipeGestureEnabled(prefs);
            String swipeGroupId = GboardTopRowSwipeSettings.readSwipeGroupId(prefs);

            GboardTopRowSwipeSettings.ActionGroup activeGroup = resolveActiveGroup(groups);
            selectedGroupId = activeGroup.id;
            boolean allGroupsSwipe = GboardTopRowSwipeSettings.SWIPE_GROUP_ID_ALL.equals(swipeGroupId);
            boolean activeIsSwipe = swipeGestureEnabled && (allGroupsSwipe || activeGroup.id.equals(swipeGroupId));

            List<Integer> groupIndices = new ArrayList<>();
            for (int i = 0; i < allActions.size(); i++) {
                GboardTopRowSwipeSettings.SlotText a = allActions.get(i);
                if (a != null && activeGroup.id.equals(a.groupId)) groupIndices.add(i);
            }

            List<GboardPatchesSettingsContract.Row> chipBarRows = Collections.singletonList(
                    new GboardPatchesSettingsContract.CustomViewRow(vh -> buildGroupChipBar(vh, context, strings, groups, allActions, activeGroup.id)));

            List<GboardPatchesSettingsContract.Row> manageRows = Arrays.asList(
                    new GboardPatchesSettingsContract.CommandRow(strings.addActionTitle, strings.addActionSummary,
                            allActions.size() < GboardTopRowSwipeSettings.MAX_ACTION_COUNT, new ShowAddActionDialogAction(host, strings, activeGroup.id)),
                    new GboardPatchesSettingsContract.CommandRow(strings.reorderActionsTitle, strings.reorderActionsSummary,
                            groupIndices.size() > 1 || hasAnyReorderableGroup(groups, allActions), new ShowReorderActionsDialogAction(host, strings, activeGroup.id)),
                    new GboardPatchesSettingsContract.CommandRow(strings.manageGroupsTitle, strings.manageGroupsSummary,
                            true, new ShowManageGroupsAction(host, strings)),
                    new GboardPatchesSettingsContract.CommandRow(strings.resetTitle, strings.resetSummary,
                            true, new ResetSlotsAction(host, strings)));

            List<GboardPatchesSettingsContract.Row> actionRows = new ArrayList<>();
            if (groupIndices.isEmpty()) {
                actionRows.add(new GboardPatchesSettingsContract.DetailRow(strings.groupEmptyMessage, strings.groupEmptyHint, false));
            } else {
                for (int local = 0; local < groupIndices.size(); local++) {
                    int global = groupIndices.get(local);
                    GboardTopRowSwipeSettings.SlotText slot = allActions.get(global);
                    actionRows.add(new GboardPatchesSettingsContract.CommandRow(
                            strings.actionRowTitle(local, slot.displayText, allGroupsSwipe ? global : local, activeIsSwipe),
                            strings.slotSummary(slot), true, new ShowSlotEditorAction(host, global, slot)));
                }
            }
            return new GboardPatchesSettingsContract.Screen(strings.manageActionsTitle, strings.headerBadge, strings.manageActionsTitle,
                    strings.actionsHeaderSummary, Collections.emptyList(), Arrays.asList(
                            new GboardPatchesSettingsContract.Section(null, null, GboardPatchesSettingsContract.SectionStyle.FULL_BLEED, chipBarRows),
                            new GboardPatchesSettingsContract.Section(strings.sectionManage, manageRows),
                            new GboardPatchesSettingsContract.Section(strings.groupDisplayName(activeGroup) + " (" + groupIndices.size() + ")", actionRows)),
                    GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to render Top Row Swipe actions screen", t);
            return GboardTopRowSwipeScreenBuilder.buildErrorScreen(strings);
        }
    }

    private GboardTopRowSwipeSettings.ActionGroup resolveActiveGroup(List<GboardTopRowSwipeSettings.ActionGroup> groups) {
        if (groups == null || groups.isEmpty()) return new GboardTopRowSwipeSettings.ActionGroup(GboardTopRowSwipeSettings.DEFAULT_GROUP_ID, "");
        for (GboardTopRowSwipeSettings.ActionGroup g : groups) if (g != null && g.id.equals(selectedGroupId)) return g;
        return groups.get(0);
    }

    private static boolean hasAnyReorderableGroup(List<GboardTopRowSwipeSettings.ActionGroup> groups, List<GboardTopRowSwipeSettings.SlotText> actions) {
        if (groups != null && actions != null) {
            for (GboardTopRowSwipeSettings.ActionGroup g : groups) if (g != null && countActionsInGroup(actions, g.id) > 1) return true;
        }
        return false;
    }

    private View buildGroupChipBar(GboardPatchesSettingsContract.FeatureHost host, Context fallback,
            GboardTopRowSwipeStrings strings, List<GboardTopRowSwipeSettings.ActionGroup> groups,
            List<GboardTopRowSwipeSettings.SlotText> allActions, String activeGroupId) {
        Context context = (host != null && host.getContext() != null) ? host.getContext() : fallback;
        if (context == null) return null;
        boolean night = GboardTopRowUi.isNight(context);
        HorizontalScrollView scroll = GboardTopRowUi.createChipBarScroll(context, 4, 4);
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        for (int i = 0; i < groups.size(); i++) {
            GboardTopRowSwipeSettings.ActionGroup g = groups.get(i);
            TextView chip = GboardTopRowUi.buildFilterChip(context,
                    strings.groupDisplayName(g) + " (" + countActionsInGroup(allActions, g.id) + ")",
                    g.id.equals(activeGroupId), 16, 9, 13.5f);
            chip.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeActionsFeature setOnClickListener", v -> {
                if (!g.id.equals(selectedGroupId)) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    selectedGroupId = g.id;
                    GboardPatchesSettingsContract.refresh(host);
                }
            }));
            LinearLayout.LayoutParams lp = GboardTopRowUi.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) lp.setMarginStart(GboardTopRowUi.dp(context, 8));
            row.addView(chip, lp);
        }

        if (groups.size() < GboardTopRowSwipeSettings.MAX_GROUP_COUNT) {
            TextView add = GboardTopRowUi.textView(context, "+ " + strings.groupAddButton, 13.5f,
                    night ? 0xFFA8C7FA : 0xFF0B57D0, Typeface.create("sans-serif-medium", Typeface.NORMAL), 0f);
            add.setSingleLine(true); add.setGravity(Gravity.CENTER);
            add.setPadding(GboardTopRowUi.dp(context, 14), GboardTopRowUi.dp(context, 9),
                    GboardTopRowUi.dp(context, 14), GboardTopRowUi.dp(context, 9));
            add.setBackground(GboardTopRowUi.ripplePill(night ? 0xFF2A2E34 : 0xFFE3E7EE, Color.TRANSPARENT, 0,
                    GboardTopRowUi.dp(context, 999), night ? 0x26A8C7FA : 0x170B57D0));
            add.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeActionsFeature setOnClickListener", v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                if (context instanceof Activity act && !act.isFinishing()) {
                    GboardTopRowSwipeSlotActions.showAddGroupDialogWithCallback(act, context, host, strings, id -> {
                        if (id != null && !id.isEmpty()) selectedGroupId = id;
                    });
                }
            }));
            LinearLayout.LayoutParams addLp = GboardTopRowUi.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (row.getChildCount() > 0) addLp.setMarginStart(GboardTopRowUi.dp(context, 8));
            row.addView(add, addLp);
        }

        scroll.addView(row, new HorizontalScrollView.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private static int countActionsInGroup(List<GboardTopRowSwipeSettings.SlotText> actions, String groupId) {
        int count = 0;
        if (actions != null && groupId != null) for (GboardTopRowSwipeSettings.SlotText a : actions) if (a != null && groupId.equals(a.groupId)) count++;
        return count;
    }
}
