package dev.jason.gboardpatches.extension.settings;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.*;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardPatchesSettingsActivitySourceTest {
    @Test public void activityRendersSectionsStatusBlocksAndExplicitPreviewAffordances() throws Exception {
        String source = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java");
        assertContainsAll(source, "screen.getSections()", "screen.getStatusBlocks()", "showConfirmDialog(");
        assertContainsNone(source, "PREVIEW_HINT_PREFIX", "bindPreviewLongPress("); assertTrue(source.contains("Palette.forConfiguration("));
        assertFalse(source.contains("R.color.gboard_patches_window_background"));
    }
    @Test public void contractAndActivitySupportVideoPreviewMedia() throws Exception {
        String contractSource = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsContract.java");
        String activitySource = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java");
        assertContainsAll(contractSource, "class PreviewVideo", "class Section", "class StatusBlock");
        assertContainsAll(activitySource, "VideoView", "showPreviewDialog(", "buildPreviewMediaCard(");
        assertContainsAll(activitySource, "instanceof GboardPatchesSettingsContract.PreviewVideo", "getAssetPath()");
        assertContainsNone(contractSource, "rawResourceId", "rawResourceName");
        assertContainsNone(activitySource, "android.resource://", "getIdentifier(rawResourceName, \"raw\", getPackageName())");
    }
    @Test public void selectorRowsShowValueInTrailingRailAndPreviewBelowSummary() throws Exception {
        String source = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java");
        String selector = extractMethod(source, "private View createSelectorRow(");
        assertContainsAll(selector, "buildTrailingValue(rowModel.getCurrentValue())", "addPreviewBelowSummary(textColumn, rowModel)");
        assertContainsAll(source, "R.string.gboard_patches_preview_label", "R.string.gboard_patches_confirm_action");
    }
    @Test public void shellUsesCodeDrawnIconsAndRestartBadge() throws Exception {
        String source = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java");
        assertFalse(source.contains("R.drawable.")); assertContainsAll(source, "GboardPatchesIcons.create(", "GboardRestartPendingChanges.addListener(");
        assertContainsAll(source, "GboardRestartPendingChanges.removeListener(", "R.plurals.gboard_patches_restart_action_pending");
        assertContainsAll(source, "WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS", "row.isMasterToggleExplicit()");
        assertFalse("buildMasterSwitchCard must not leak Chinese prefix on arbitrary <=2-char labels", source.contains("title.length() <= 2"));
        assertContainsAll(source, "buildTrailingBadge(", "buildRootVersionFooter()");
    }
    @Test public void latinGlobeFeatureUsesStableSettingsTextHelper() throws Exception {
        String source = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/keyboard/" + "GboardLatinGlobeKeyIgnoreIntervalSettingsFeature.java");
        assertTrue(source.contains("GboardSettingsText.get("));
    }
    @Test public void dialogsOnlyMarkManagedShownAfterSuccessfulShow() throws Exception {
        String source = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java");
        assertOccursInOrder(extractMethod(source, "public void showChoiceDialog("), "dialog.show();", "onManagedDialogShown();");
        assertOccursInOrder(extractMethod(source, "public void showPositiveIntegerDialog("), "dialog.show();", "onManagedDialogShown();");
        assertOccursInOrder(extractMethod(source, "public void showTextInputDialog("), "dialog.show();", "onManagedDialogShown();");
        assertOccursInOrder(extractMethod(source, "private void showPreviewSheet("), "dialog.show();", "onManagedDialogShown();");
        assertOccursInOrder(extractMethod(source, "private void showFullScreenViewer("), "viewer.show();", "onManagedDialogShown();");
        assertOccursInOrder(extractMethod(source, "private void showConfirmDialog("), "dialog.show();", "onManagedDialogShown();");
    }
    @Test public void choiceDialogIsBottomSheetCancelledByOutsideTapOrBack() throws Exception {
        String source = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java");
        String method = extractMethod(source, "public void showChoiceDialog(");
        String sheet = extractMethod(source, "private Dialog buildBottomSheetDialog("); assertTrue(method.contains("buildBottomSheetDialog()"));
        assertContainsAll(sheet, "dialog.setCanceledOnTouchOutside(true);", "window.setGravity(Gravity.BOTTOM);");
        assertFalse(method.contains("android.R.string.cancel"));
    }
    @Test public void choiceDialogAllowsSelectionsWithoutACustomAction() throws Exception {
        String source = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java");
        String method = extractMethod(source, "public void showChoiceDialog(");
        assertContainsAll(method, "customValue != null", "customAction != null", "customValue.equals(selectedValue)");
        assertFalse(method.contains("if (customValue.equals(selectedValue))"));
    }
    @Test public void positiveIntegerDialogShowsFeatureRangeErrorsInline() throws Exception {
        String source = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java");
        String method = extractMethod(source, "public void showPositiveIntegerDialog(");
        assertContainsAll(method, "catch (IllegalArgumentException exception)", "input.setError(exception.getMessage());");
    }
    @Test public void previewVideoErrorsAreHandledInsideSettingsHost() throws Exception {
        String source = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java");
        String method = extractMethod(source, "private View buildPreviewVideoView(");
        assertContainsAll(method, "previewVideo.getAssetPath()", "return true;");
    }
    @Test public void mainThreadApplyScreenFallsBackToFeatureErrorScreen() throws Exception {
        String source = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java");
        String method = extractMethod(source, "private void buildAndApplyCurrentScreen(");
        assertContainsAll(method, "applyScreen(finalScreen);", "Log.w(TAG, \"Failed to apply settings screen\", throwable);");
        assertContainsAll(method, "buildFeatureErrorScreen(", "showFatalFallbackScreen(\"Failed to apply settings screen\"");
    }
    @Test public void featureNavigationRestoresParentScrollPositions() throws Exception {
        String source = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java");
        String openFeature = extractMethod(source, "public void openFeature(");
        String navigateBack = extractMethod(source, "private boolean navigateBack(");
        String applyScreen = extractMethod(source, "private void applyScreen(");
        String finishScreenApply = extractMethod(source, "private void finishScreenApply(");
        assertTrue(openFeature.contains("scrollState.enterFeature(state.getCurrent() == null, currentScrollY())"));
        assertTrue(navigateBack.contains("scrollState.leaveFeature(returningToRoot)")); assertTrue(applyScreen.contains("finishScreenApply();"));
        assertContainsAll(finishScreenApply, "consumeRequestedScrollPositionOnNextScreenApply()");
        assertContainsAll(finishScreenApply, "scrollContentToPositionAfterLayout(requestedScrollY)");
        assertTrue(applyScreen.contains("scrollYBeforeScreenApply = currentScrollY()"));
        assertTrue(finishScreenApply.contains("else if (scrollYBeforeScreenApply > 0) scrollContentToPositionAfterLayout(scrollYBeforeScreenApply)"));
        String scrollRestore = extractMethod(source, "private void scrollContentToPositionAfterLayout(");
        assertContainsAll(scrollRestore, "addOnGlobalLayoutListener(listener)", "pendingScrollRestoreY");
        assertTrue(source.contains("removeOnGlobalLayoutListener(listener)"));
    }
    @Test public void userTouchCancelsStaleScrollRestore() throws Exception {
        String source = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java");
        String buildContentView = extractMethod(source, "private View buildContentView(");
        assertContainsAll(buildContentView, "cancelPendingScrollRestore()", "MotionEvent.ACTION_DOWN");
        assertTrue(source.contains("cancelPendingScrollRestore();"));
    }
    @Test public void screenPrimaryActionRendersBelowScrollableContent() throws Exception {
        String contractSource = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsContract.java");
        String activitySource = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java");
        String buildContent = extractMethod(activitySource, "private View buildContentView(");
        String applyScreen = extractMethod(activitySource, "private void applyScreen(");
        assertTrue(contractSource.contains("CommandRow getPrimaryAction()"));
        assertOccursInOrder(buildContent, "shell.addView(contentScrollView);", "shell.addView(screenActionContainer");
        assertContainsAll(applyScreen, "screen.getPrimaryAction()", "screenActionContainer.setVisibility(View.VISIBLE)");
    }
    @Test public void directFeaturePathsResetSyntheticParentScrollPositions() throws Exception {
        String source = readModuleFile("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java");
        String openFeaturePath = extractMethod(source, "private void openFeaturePath(");
        String restoreNavigationPath = extractMethod(source, "private boolean restoreNavigationPathFromIntent(");
        assertTrue(openFeaturePath.contains("scrollState.resetForDirectPath(sanitizedPath.size() - 1)"));
        assertTrue(restoreNavigationPath.contains("scrollState.resetForDirectPath(resolvedPath.size() - 1)"));
    }
}
