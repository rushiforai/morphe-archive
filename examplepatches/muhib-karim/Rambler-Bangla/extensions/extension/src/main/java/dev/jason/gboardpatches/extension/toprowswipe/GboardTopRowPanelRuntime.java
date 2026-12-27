package dev.jason.gboardpatches.extension.toprowswipe;

import android.content.Context;
import android.content.Intent;
import android.inputmethodservice.InputMethodService;
import android.util.Log;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.clipboard.GboardClipboardInlineSearch;
import dev.jason.gboardpatches.extension.keyboard.GboardKeyboardToolsSettingsGroupFeature;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsActivity;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** In-process lifecycle and host adapter for the Snippets & Scripts floating toolbar panel. */
public final class GboardTopRowPanelRuntime {
    private static final String TAG = "GboardPatches";

    private static final GboardTopRowFloatingPanelRuntime.PanelHost PANEL_HOST =
            new GboardTopRowFloatingPanelRuntime.PanelHost() {
                @Override
                public GboardTopRowFloatingPanelRuntime.PanelState loadPanelState(Context context) {
                    try {
                        GboardTopRowSwipeSettings.RuntimeSettings snapshot = readActiveRuntimeSettings(context);
                        if (snapshot == null || !snapshot.toolbarPanelEnabled) return disabledState();
                        String defaultGroupLabel = GboardSettingsText.packagedOrDefault(
                                context, R.string.gboard_patches_top_row_default_group_name, "Default");
                        String emptyGroupMessage = GboardSettingsText.packagedOrDefault(
                                context, R.string.gboard_patches_top_row_group_empty, "No actions in this group");
                        List<GboardTopRowFloatingPanelRuntime.GroupEntry> groupEntries = new ArrayList<>();
                        if (snapshot.groups != null) {
                            for (GboardTopRowSwipeSettings.ActionGroup g : snapshot.groups) {
                                if (g == null) continue;
                                String label = g.name != null && !g.name.trim().isEmpty() ? g.name.trim()
                                        : (GboardTopRowSwipeSettings.DEFAULT_GROUP_ID.equals(g.id) ? defaultGroupLabel : g.id);
                                groupEntries.add(new GboardTopRowFloatingPanelRuntime.GroupEntry(g.id, label));
                            }
                        }
                        List<GboardTopRowFloatingPanelRuntime.SlotEntry> entries = new ArrayList<>();
                        if (snapshot.actions != null) {
                            for (int i = 0; i < snapshot.actions.size(); i++) {
                                GboardTopRowSwipeSettings.SlotText a = snapshot.actions.get(i);
                                if (a != null) {
                                    entries.add(new GboardTopRowFloatingPanelRuntime.SlotEntry(
                                            i, a.groupId, a.displayText, a.commitText, a.isJavaScript,
                                            a.scriptText, a.timeoutMs, a.autoUseAllInput));
                                }
                            }
                        }
                        return entries.isEmpty() ? disabledState() : new GboardTopRowFloatingPanelRuntime.PanelState(
                                true, snapshot.panelAutoClose, snapshot.panelColumns, groupEntries, entries, emptyGroupMessage);
                    } catch (Throwable t) {
                        logWarningSafely("Failed to load Snippets & Scripts panel state", t);
                        return disabledState();
                    }
                }

                @Override
                public void executeJavaScriptSlot(InputMethodService service, Context context, int slotIndex,
                        GboardTopRowFloatingPanelRuntime.SlotEntry slot) {
                    try {
                        if (slot == null || !slot.isJavaScript) return;
                        GboardQuickJsFeature.consumePanelScript(context != null ? context : service, service,
                                new GboardQuickJsFeature.QuickJsSlotConfig(slotIndex, slot.scriptText, slot.timeoutMs, slot.autoUseAllInput));
                    } catch (Throwable t) {
                        logWarningSafely("Failed to execute Snippets & Scripts JS slot", t);
                    }
                }

                @Override
                public void setPanelAutoClose(Context context, boolean autoClose) {
                    try { if (context != null) GboardTopRowSwipeSettings.writePanelAutoClose(context, autoClose); }
                    catch (Throwable t) { logWarningSafely("Failed to persist panel auto-close setting", t); }
                }

                @Override
                public void openSettings(Context context) {
                    if (context == null) return;
                    try {
                        Intent intent = new Intent().setClassName(context.getPackageName(), GboardPatchesSettingsActivity.class.getName());
                        intent.putStringArrayListExtra(GboardPatchesSettingsActivity.EXTRA_NAVIGATION_PATH, new ArrayList<>(Arrays.asList(
                                GboardKeyboardToolsSettingsGroupFeature.class.getName(), GboardTopRowSwipeSettingsFeature.class.getName())));
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        context.startActivity(intent);
                    } catch (Throwable t) {
                        logWarningSafely("Failed to open Snippets & Scripts settings", t);
                    }
                }
            };

    private GboardTopRowPanelRuntime() {}

    private static GboardTopRowFloatingPanelRuntime.PanelState disabledState() {
        return new GboardTopRowFloatingPanelRuntime.PanelState(false, true, Collections.emptyList());
    }

    public static void ensurePanelHostInstalled() {
        try {
            GboardTopRowFloatingPanelRuntime.setPanelHost(PANEL_HOST);
            GboardScriptUndoStack.setStateChangedListener(GboardTopRowFloatingPanelRuntime::refreshUndoButton);
        } catch (Throwable t) {
            logWarningSafely("Failed to register Snippets & Scripts panel host", t);
        }
    }

    static GboardTopRowSwipeSettings.RuntimeSettings readActiveRuntimeSettings(Context context) {
        try {
            if (context == null || !GboardPatchesFeatureAvailability.hasFeature(
                    context, GboardPatchesFeatureAvailability.FEATURE_TOP_ROW_SWIPE)) return null;
            GboardTopRowSwipeSettings.RuntimeSettings snap = GboardTopRowSwipeSettings.readStrictRuntimeSettings(context);
            return snap != null && snap.available && snap.enabled ? snap : null;
        } catch (Throwable t) {
            logWarningSafely("Failed to read Snippets & Scripts runtime settings", t);
            return null;
        }
    }

    public static boolean isToolbarPanelEnabled(Context context) {
        GboardTopRowSwipeSettings.RuntimeSettings snap = readActiveRuntimeSettings(context);
        return snap != null && snap.toolbarPanelEnabled;
    }

    public static void start(Object service) {
        try {
            GboardClipboardInlineSearch.dismissActive();
            ensurePanelHostInstalled();
            GboardTopRowFloatingPanelRuntime.onInputViewStarted(service);
        }
        catch (Throwable t) { logWarningSafely("Snippets & Scripts start hook failed", t); }
    }

    public static void end() {
        try {
            GboardClipboardInlineSearch.dismissActive();
            GboardTopRowFloatingPanelRuntime.onSessionEnded();
        }
        catch (Throwable t) { logWarningSafely("Snippets & Scripts end hook failed", t); }
    }

    private static void logWarningSafely(String message, Throwable failure) {
        try { Log.w(TAG, message, failure); } catch (Throwable ignored) {}
    }
}
