package dev.jason.gboardpatches.extension.toprowswipe;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;

public class GboardTopRowSwipeSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final GboardTopRowSwipeStrings entryStrings;
    private final GboardTopRowSwipeActionsFeature actionsFeature;
    private final GboardTopRowHostApiDocsFeature hostApiDocsFeature;
    private final GboardTopRowExamplesFeature examplesFeature;

    public GboardTopRowSwipeSettingsFeature() {
        this(null);
    }

    public GboardTopRowSwipeSettingsFeature(Context context) {
        entryStrings = GboardTopRowSwipeStrings.from(context);
        actionsFeature = new GboardTopRowSwipeActionsFeature(context);
        hostApiDocsFeature = new GboardTopRowHostApiDocsFeature(context);
        examplesFeature = new GboardTopRowExamplesFeature(context);
    }

    @Override
    public String getEntryTitle() {
        return entryStrings.entryTitle;
    }

    @Override
    public String getEntrySummary() {
        return entryStrings.entrySummary;
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context,
                GboardPatchesFeatureAvailability.FEATURE_TOP_ROW_SWIPE);
    }

    @Override
    public List<GboardPatchesSettingsContract.Feature> getNavigationChildren() {
        return Collections.unmodifiableList(
                Arrays.asList(actionsFeature, hostApiDocsFeature, examplesFeature));
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        return GboardTopRowSwipeScreenBuilder.buildScreen(
                host, actionsFeature, hostApiDocsFeature, examplesFeature);
    }

    public static String slotSummary(GboardTopRowSwipeSettings.SlotText slot) {
        return GboardTopRowSwipeSlotRows.slotSummary(slot);
    }

    static String globalJavaScriptSummary(String globalJavaScript) {
        return GboardTopRowSwipeSlotActions.globalJavaScriptSummary(globalJavaScript);
    }

    private interface ManagedAlertDialogFactory {
        AlertDialog create();
    }

    private static void showManagedAlertDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            Activity activity,
            String operationName,
            ManagedAlertDialogFactory factory) {
        GboardPatchesSettingsContract.showManagedDialog(host, onDismiss -> {
            if (activity == null || activity.isFinishing() || factory == null) {
                return false;
            }
            boolean[] shown = { false };
            try {
                AlertDialog dialog = factory.create();
                if (dialog == null) {
                    return false;
                }
                dialog.setOnDismissListener(ignored -> onDismiss.run());
                dialog.show();
                shown[0] = true;
            } catch (Throwable throwable) {
                onDismiss.run();
            }
            return shown[0];
        });
    }

    private static void showTopRowSwipeImportErrorDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            Activity activity) {
        showManagedAlertDialog(host, activity, "show Top Row Swipe import error dialog", () ->
                new AlertDialog.Builder(activity)
                        .setTitle("Import failed")
                        .setMessage("The imported data is invalid.")
                        .setPositiveButton("Close", null)
                        .create());
    }

    private static void showInfoDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            Activity activity) {
        showManagedAlertDialog(host, activity, "show info dialog", () ->
                new AlertDialog.Builder(activity)
                        .setTitle("Info")
                        .setMessage("Information")
                        .setPositiveButton("Close", null)
                        .create());
    }

    private static void showJavaScriptExamplesDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            Activity activity) {
        showManagedAlertDialog(host, activity, "show JavaScript examples dialog", () ->
                new AlertDialog.Builder(activity)
                        .setTitle("JavaScript examples")
                        .setMessage("Examples")
                        .setPositiveButton("Close", null)
                        .create());
    }

    private static void showGlobalJavaScriptDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            Activity activity) {
        showManagedAlertDialog(host, activity, "show global JavaScript dialog", () ->
                new AlertDialog.Builder(activity)
                        .setTitle("Global JavaScript")
                        .setMessage("Global JavaScript")
                        .setPositiveButton("Close", null)
                        .create());
    }

    private static void showJavaScriptRuntimeLimitsDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            Activity activity) {
        showManagedAlertDialog(host, activity, "show JavaScript runtime limits dialog", () ->
                new AlertDialog.Builder(activity)
                        .setTitle("Runtime limits")
                        .setMessage("Runtime limits")
                        .setPositiveButton("Close", null)
                        .create());
    }
}
