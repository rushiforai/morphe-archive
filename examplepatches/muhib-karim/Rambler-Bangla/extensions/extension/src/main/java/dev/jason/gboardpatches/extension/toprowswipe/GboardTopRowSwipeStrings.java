package dev.jason.gboardpatches.extension.toprowswipe;

import android.content.Context;

import java.util.List;
import java.util.Locale;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

public final class GboardTopRowSwipeStrings {
    private static final int SCRIPT_PREVIEW_MAX_LENGTH = 80;

    final String headerBadge, entryTitle, entrySummary, headerSummary, errorTitle, errorSummary;
    final String sectionGeneral, sectionFloatingPanel, sectionBehavior, sectionLayouts, sectionJavaScript;
    final String sectionSlots, sectionTransfer, sectionAdvanced, sectionJavaScriptGuide;
    final String enabledTitle, enabledSummary, toolbarPanelTitle, toolbarPanelSummary;
    final String panelAutoCloseTitle, panelAutoCloseSummary, panelColumnsTitle, panelColumnsSummary;
    final String panelColumnsOptionFormat, panelColumnsCustom, panelColumnsCustomHint, panelColumnsCustomError;
    final String defaultGroupName, groupEmptyMessage, groupEmptyHint, manageActionsTitle;
    final String manageActionsSummaryFormat, actionsHeaderSummary, sectionManage, actionTopRowBadgeFormat;
    final String manageGroupsTitle, manageGroupsSummary, groupAddButton, groupRenameTitle, groupNameHint;
    final String groupDeleteButton, groupReorderButton, groupReorderMessage, addActionTitle, addActionSummary;
    final String reorderActionsTitle, reorderActionsSummary, reorderActionsMessage, editorGroupLabel, editorDeleteButton;
    final String javaScriptRuntimeStorageLimitLabel, javaScriptRuntimeStorageLimitHint;
    final String javaScriptStorageTitle, javaScriptStorageSummaryFormat, javaScriptStorageEmpty;
    final String javaScriptStorageClearAll, javaScriptStorageCleared, javaScriptStorageEditTitle;
    final String javaScriptStorageKeyLabel, javaScriptStorageValueLabel, javaScriptStorageDeleteEntry;
    final String javaScriptStorageKeyError, javaScriptStorageKeyExists, javaScriptStorageLimitError;
    final String swipeGestureTitle, swipeGestureSummary, swipeGroupTitle, swipeGroupSummary, swipeGroupAllOption;
    final String zhuyinLayoutTitle, zhuyinLayoutSummary, englishQwertyLayoutTitle, englishQwertyLayoutSummary;
    final String globalJavaScriptTitle, globalJavaScriptSummary, globalJavaScriptEmptySummary;
    final String globalJavaScriptConfiguredSummary, globalJavaScriptHint;
    final String javaScriptRuntimeLimitsTitle, javaScriptRuntimeLimitsSummary, javaScriptRuntimeLimitsValueFormat;
    final String javaScriptRuntimeLimitsDialogTitle, javaScriptRuntimeResponseBodyLimitLabel;
    final String javaScriptRuntimeResponseBodyLimitHint, javaScriptRuntimeTimeoutMaxLabel;
    final String javaScriptRuntimeTimeoutMaxHint, javaScriptRuntimeMemoryLimitLabel;
    final String javaScriptRuntimeMemoryLimitHint, javaScriptRuntimeMaxStackLabel;
    final String javaScriptRuntimeMaxStackHint, javaScriptRuntimeDialogError;
    final String exportTitle, exportSummary, importTitle, importSummary, exportDoneMessage;
    final String importDoneMessage, importFailedTitle, importFailedSummary, importInvalidSummary;
    final String resetTitle, resetSummary, resetPickGroupTitle, resetConfirmTitleFormat;
    final String resetConfirmDefaultMessageFormat, resetConfirmCustomMessageFormat, resetDoneFormat;
    final String slotTitleFormat, slotSummaryPlainFormat, slotSummaryJavaScriptFormat;
    final String editorDisplayLabel, editorDisplayHint, editorCommitLabel, editorCommitHint;
    final String editorUseJavaScriptLabel, editorAutoUseAllInputLabel, editorAutoUseAllInputSummary;
    final String toolbarBadge, editorShowInToolbarLabel, editorShowInToolbarSummary;
    final String editorToolbarIconLabel, editorToolbarLabelLabel, editorToolbarLabelHint;
    final String editorScriptLabel, editorScriptHint, editorTimeoutLabel, editorTimeoutHint;
    final String editorTestInputHint, editorTestButton, editorTestRunning, editorDisplayBlankError;
    final String editorLockedState, editorUnlockedState;
    final String saveButton, cancelButton, closeButton, clearButton, resetButton;
    final String testResultTimedOut, testResultFailedFormat, testResultFailedGeneric;
    final String testResultOutputFormat, testResultFinishedNoOutput;
    final String javaScriptGuideExecutionTitle, javaScriptGuideExecutionSummary, javaScriptGuideExecutionDialogMessage;
    final String javaScriptGuideReturnTitle, javaScriptGuideReturnSummary, javaScriptGuideReturnDialogMessage;
    final String javaScriptGuideHttpTitle, javaScriptGuideHttpSummary, javaScriptGuideHttpDialogMessage;
    final String javaScriptGuideLimitsTitle, javaScriptGuideLimitsSummary, javaScriptGuideLimitsDialogMessage;
    final String javaScriptGuideExamplesTitle, javaScriptGuideExamplesSummary;
    final String javaScriptGuideDocsTitle, javaScriptGuideDocsSummary, javaScriptGuideExamplesDialogTitle;
    final String javaScriptGuideExamplesCopyButton, javaScriptGuideExamplesApplyButton;
    final String javaScriptGuideExamplesApplyDialogTitle, javaScriptGuideExamplesApplyConfirmTitle;
    final String javaScriptGuideExamplesApplyConfirmMessageFormat, javaScriptGuideExamplesAppliedFormat;
    final String javaScriptGuideExamplesAddNewTitle, javaScriptGuideExamplesAddNewSummaryFormat;
    final String javaScriptGuideExamplesAddedFormat, javaScriptGuideExamplesExpandButton;
    final String javaScriptGuideExamplesCollapseButton, javaScriptGuideExamplesCopiedFormat;
    final String javaScriptGuideExamplesClipboardUnavailable;
    final String examplesSearchHint, examplesCountFormat, examplesNoMatches;
    final String examplesCatBasics, examplesCatHostApis, examplesCatNetwork, examplesCatUtils;
    final String hostApiDocsHeaderSummary, hostApiSearchHint, hostApiCountFormat, hostApiNoMatches, hostApiCopySnippet;
    final String hostApiCatAll, hostApiCatIo, hostApiCatHttp, hostApiCatClipboard, hostApiCatCursor, hostApiCatStorage;
    final String hostApiDescInput, hostApiNoteInput, hostApiDescCommitText, hostApiNoteCommitText;
    final String hostApiDescHttpGet, hostApiDescHttpPost, hostApiDescHttpRequest;
    final String hostApiNoteHttpCommon, hostApiNoteHttpRequest;
    final String hostApiDescGetClipboard, hostApiDescSetClipboard, hostApiNoteClipboard;
    final String hostApiDescTextBefore, hostApiDescTextAfter, hostApiDescDeleteBefore, hostApiDescDeleteAfter;
    final String hostApiNoteCursorRange, hostApiDescMoveCursor, hostApiNoteMoveCursor;
    final String hostApiDescStorageGet, hostApiDescStorageSet, hostApiDescStorageRemove;
    final String hostApiDescStorageClear, hostApiDescStorageKeys, hostApiDescStorageInfo, hostApiNoteStorage;
    final String hostApiDescShowToast, hostApiNoteShowToast, hostApiDescGetEditorInfo, hostApiNoteGetEditorInfo;
    final String hostApiDescPerformEditorAction, hostApiNotePerformEditorAction;
    final String hostApiDescOpenUrl, hostApiNoteOpenUrl, hostApiDescHttpFetch, hostApiNoteHttpFetch;
    final String hostApiDescGetAllText, hostApiDescReplaceAllText, hostApiNoteAllText, hostApiDescSelectAll;
    final String hostApiDescFormatDate, hostApiNoteFormatDate;
    final String hostApiDescBase64Encode, hostApiDescBase64Decode, hostApiNoteEncoding;
    final String hostApiDescSha256, hostApiDescMd5, hostApiNoteHash, hostApiDescUuid;
    final String javaScriptExampleHelloWorldTitle, javaScriptExampleHelloWorldSummary;
    final String javaScriptExampleReturnInputTitle, javaScriptExampleReturnInputSummary;
    final String javaScriptExampleIpTitle, javaScriptExampleIpSummary;
    final String javaScriptExampleOpenAiTitle, javaScriptExampleOpenAiSummary;
    final String javaScriptExampleTimestampTitle, javaScriptExampleTimestampSummary;
    final String javaScriptExampleUkTimeTitle, javaScriptExampleUkTimeSummary;
    final String javaScriptExampleUnitConvertTitle, javaScriptExampleUnitConvertSummary;
    final String javaScriptExampleCleanClipboardTitle, javaScriptExampleCleanClipboardSummary;
    final String javaScriptExampleCopyUpperTitle, javaScriptExampleCopyUpperSummary;
    final String javaScriptExampleSmartBracketsTitle, javaScriptExampleSmartBracketsSummary;
    final String javaScriptExampleTextExpanderTitle, javaScriptExampleTextExpanderSummary;
    final String javaScriptExampleCounterTitle, javaScriptExampleCounterSummary;
    final String javaScriptExampleScratchpadTitle, javaScriptExampleScratchpadSummary;
    final String javaScriptExampleWebhookPostTitle, javaScriptExampleWebhookPostSummary;

    private static String get(Context c, int resId) { return GboardSettingsText.get(c, resId); }

    private GboardTopRowSwipeStrings(Context c) {
        headerBadge = get(c, R.string.gboard_patches_header_badge); entryTitle = get(c, R.string.gboard_patches_top_row_title); entrySummary = get(c, R.string.gboard_patches_top_row_summary);
        headerSummary = get(c, R.string.gboard_patches_top_row_header_summary); errorTitle = get(c, R.string.gboard_patches_top_row_error_title); errorSummary = get(c, R.string.gboard_patches_top_row_error_summary);
        sectionGeneral = get(c, R.string.gboard_patches_top_row_section_general); sectionFloatingPanel = get(c, R.string.gboard_patches_top_row_section_floating_panel); sectionBehavior = get(c, R.string.gboard_patches_top_row_section_behavior);
        sectionLayouts = get(c, R.string.gboard_patches_top_row_section_layouts); sectionJavaScript = get(c, R.string.gboard_patches_top_row_section_javascript); sectionSlots = get(c, R.string.gboard_patches_top_row_section_slots);
        sectionTransfer = get(c, R.string.gboard_patches_top_row_section_transfer); sectionAdvanced = get(c, R.string.gboard_patches_top_row_section_advanced); sectionJavaScriptGuide = get(c, R.string.gboard_patches_top_row_section_javascript_guide);
        enabledTitle = get(c, R.string.gboard_patches_top_row_enabled_title); enabledSummary = get(c, R.string.gboard_patches_top_row_enabled_summary); toolbarPanelTitle = get(c, R.string.gboard_patches_top_row_toolbar_panel_title);
        toolbarPanelSummary = get(c, R.string.gboard_patches_top_row_toolbar_panel_summary); panelAutoCloseTitle = get(c, R.string.gboard_patches_top_row_panel_auto_close_title); panelAutoCloseSummary = get(c, R.string.gboard_patches_top_row_panel_auto_close_summary);
        panelColumnsTitle = get(c, R.string.gboard_patches_top_row_panel_columns_title); panelColumnsSummary = get(c, R.string.gboard_patches_top_row_panel_columns_summary); panelColumnsOptionFormat = get(c, R.string.gboard_patches_top_row_panel_columns_option);
        panelColumnsCustom = get(c, R.string.gboard_patches_top_row_panel_columns_custom); panelColumnsCustomHint = get(c, R.string.gboard_patches_top_row_panel_columns_custom_hint); panelColumnsCustomError = get(c, R.string.gboard_patches_top_row_panel_columns_custom_error);
        defaultGroupName = get(c, R.string.gboard_patches_top_row_default_group_name); groupEmptyMessage = get(c, R.string.gboard_patches_top_row_group_empty); groupEmptyHint = get(c, R.string.gboard_patches_top_row_group_empty_hint);
        manageActionsTitle = get(c, R.string.gboard_patches_top_row_manage_actions_title); manageActionsSummaryFormat = get(c, R.string.gboard_patches_top_row_manage_actions_summary); actionsHeaderSummary = get(c, R.string.gboard_patches_top_row_actions_header_summary);
        sectionManage = get(c, R.string.gboard_patches_top_row_section_manage); actionTopRowBadgeFormat = get(c, R.string.gboard_patches_top_row_action_top_row_badge); manageGroupsTitle = get(c, R.string.gboard_patches_top_row_manage_groups_title);
        manageGroupsSummary = get(c, R.string.gboard_patches_top_row_manage_groups_summary); groupAddButton = get(c, R.string.gboard_patches_top_row_group_add_button); groupRenameTitle = get(c, R.string.gboard_patches_top_row_group_rename_title);
        groupNameHint = get(c, R.string.gboard_patches_top_row_group_name_hint); groupDeleteButton = get(c, R.string.gboard_patches_top_row_group_delete_button); groupReorderButton = get(c, R.string.gboard_patches_top_row_group_reorder_button);
        groupReorderMessage = get(c, R.string.gboard_patches_top_row_group_reorder_message); addActionTitle = get(c, R.string.gboard_patches_top_row_add_action_title); addActionSummary = get(c, R.string.gboard_patches_top_row_add_action_summary);
        reorderActionsTitle = get(c, R.string.gboard_patches_top_row_reorder_actions_title); reorderActionsSummary = get(c, R.string.gboard_patches_top_row_reorder_actions_summary); reorderActionsMessage = get(c, R.string.gboard_patches_top_row_reorder_actions_message);
        editorGroupLabel = get(c, R.string.gboard_patches_top_row_editor_group_label); editorDeleteButton = get(c, R.string.gboard_patches_top_row_editor_delete_button); javaScriptRuntimeStorageLimitLabel = get(c, R.string.gboard_patches_top_row_js_runtime_storage_limit_label);
        javaScriptRuntimeStorageLimitHint = get(c, R.string.gboard_patches_top_row_js_runtime_storage_limit_hint); javaScriptStorageTitle = get(c, R.string.gboard_patches_top_row_js_storage_title); javaScriptStorageSummaryFormat = get(c, R.string.gboard_patches_top_row_js_storage_summary_format);
        javaScriptStorageEmpty = get(c, R.string.gboard_patches_top_row_js_storage_empty); javaScriptStorageClearAll = get(c, R.string.gboard_patches_top_row_js_storage_clear_all); javaScriptStorageCleared = get(c, R.string.gboard_patches_top_row_js_storage_cleared);
        javaScriptStorageEditTitle = get(c, R.string.gboard_patches_top_row_js_storage_edit_title); javaScriptStorageKeyLabel = get(c, R.string.gboard_patches_top_row_js_storage_key_label); javaScriptStorageValueLabel = get(c, R.string.gboard_patches_top_row_js_storage_value_label);
        javaScriptStorageDeleteEntry = get(c, R.string.gboard_patches_top_row_js_storage_delete_entry); javaScriptStorageKeyError = get(c, R.string.gboard_patches_top_row_js_storage_key_error); javaScriptStorageKeyExists = get(c, R.string.gboard_patches_top_row_js_storage_key_exists);
        javaScriptStorageLimitError = get(c, R.string.gboard_patches_top_row_js_storage_limit_error); swipeGestureTitle = get(c, R.string.gboard_patches_top_row_swipe_gesture_title); swipeGestureSummary = get(c, R.string.gboard_patches_top_row_swipe_gesture_summary);
        swipeGroupTitle = get(c, R.string.gboard_patches_top_row_swipe_group_title); swipeGroupSummary = get(c, R.string.gboard_patches_top_row_swipe_group_summary); swipeGroupAllOption = get(c, R.string.gboard_patches_top_row_swipe_group_all);
        zhuyinLayoutTitle = get(c, R.string.gboard_patches_top_row_layout_zhuyin_title); zhuyinLayoutSummary = get(c, R.string.gboard_patches_top_row_layout_zhuyin_summary); englishQwertyLayoutTitle = get(c, R.string.gboard_patches_top_row_layout_english_qwerty_title);
        englishQwertyLayoutSummary = get(c, R.string.gboard_patches_top_row_layout_english_qwerty_summary); globalJavaScriptTitle = get(c, R.string.gboard_patches_top_row_global_javascript_title); globalJavaScriptSummary = get(c, R.string.gboard_patches_top_row_global_javascript_summary);
        globalJavaScriptEmptySummary = get(c, R.string.gboard_patches_top_row_global_javascript_empty_summary); globalJavaScriptConfiguredSummary = get(c, R.string.gboard_patches_top_row_global_javascript_configured_summary); globalJavaScriptHint = get(c, R.string.gboard_patches_top_row_global_javascript_hint);
        javaScriptRuntimeLimitsTitle = get(c, R.string.gboard_patches_top_row_runtime_limits_title); javaScriptRuntimeLimitsSummary = get(c, R.string.gboard_patches_top_row_runtime_limits_summary); javaScriptRuntimeLimitsValueFormat = get(c, R.string.gboard_patches_top_row_runtime_limits_value);
        javaScriptRuntimeLimitsDialogTitle = get(c, R.string.gboard_patches_top_row_runtime_limits_dialog_title); javaScriptRuntimeResponseBodyLimitLabel = get(c, R.string.gboard_patches_top_row_runtime_limits_response_body_label); javaScriptRuntimeResponseBodyLimitHint = get(c, R.string.gboard_patches_top_row_runtime_limits_response_body_hint);
        javaScriptRuntimeTimeoutMaxLabel = get(c, R.string.gboard_patches_top_row_runtime_limits_timeout_max_label); javaScriptRuntimeTimeoutMaxHint = get(c, R.string.gboard_patches_top_row_runtime_limits_timeout_max_hint); javaScriptRuntimeMemoryLimitLabel = get(c, R.string.gboard_patches_top_row_runtime_limits_memory_label);
        javaScriptRuntimeMemoryLimitHint = get(c, R.string.gboard_patches_top_row_runtime_limits_memory_hint); javaScriptRuntimeMaxStackLabel = get(c, R.string.gboard_patches_top_row_runtime_limits_stack_label); javaScriptRuntimeMaxStackHint = get(c, R.string.gboard_patches_top_row_runtime_limits_stack_hint);
        javaScriptRuntimeDialogError = get(c, R.string.gboard_patches_top_row_runtime_limits_dialog_error); exportTitle = get(c, R.string.gboard_patches_top_row_export_title); exportSummary = get(c, R.string.gboard_patches_top_row_export_summary);
        importTitle = get(c, R.string.gboard_patches_top_row_import_title); importSummary = get(c, R.string.gboard_patches_top_row_import_summary); exportDoneMessage = get(c, R.string.gboard_patches_top_row_export_done);
        importDoneMessage = get(c, R.string.gboard_patches_top_row_import_done); importFailedTitle = get(c, R.string.gboard_patches_top_row_import_failed_title); importFailedSummary = get(c, R.string.gboard_patches_top_row_import_failed_summary);
        importInvalidSummary = get(c, R.string.gboard_patches_top_row_import_invalid_summary); resetTitle = get(c, R.string.gboard_patches_top_row_reset_title); resetSummary = get(c, R.string.gboard_patches_top_row_reset_summary);
        resetPickGroupTitle = get(c, R.string.gboard_patches_top_row_reset_pick_group_title); resetConfirmTitleFormat = get(c, R.string.gboard_patches_top_row_reset_confirm_title); resetConfirmDefaultMessageFormat = get(c, R.string.gboard_patches_top_row_reset_confirm_message);
        resetConfirmCustomMessageFormat = get(c, R.string.gboard_patches_top_row_reset_confirm_custom_message); resetDoneFormat = get(c, R.string.gboard_patches_top_row_reset_done_format); slotTitleFormat = get(c, R.string.gboard_patches_top_row_slot_title);
        slotSummaryPlainFormat = get(c, R.string.gboard_patches_top_row_slot_summary_plain); slotSummaryJavaScriptFormat = get(c, R.string.gboard_patches_top_row_slot_summary_javascript); editorDisplayLabel = get(c, R.string.gboard_patches_top_row_editor_display_label);
        editorDisplayHint = get(c, R.string.gboard_patches_top_row_editor_display_hint); editorCommitLabel = get(c, R.string.gboard_patches_top_row_editor_commit_label); editorCommitHint = get(c, R.string.gboard_patches_top_row_editor_commit_hint);
        editorUseJavaScriptLabel = get(c, R.string.gboard_patches_top_row_editor_use_javascript); editorAutoUseAllInputLabel = get(c, R.string.gboard_patches_top_row_editor_auto_use_all_input); editorAutoUseAllInputSummary = get(c, R.string.gboard_patches_top_row_editor_auto_use_all_input_summary);
        toolbarBadge = get(c, R.string.gboard_patches_top_row_toolbar_badge); editorShowInToolbarLabel = get(c, R.string.gboard_patches_top_row_editor_show_in_toolbar_label); editorShowInToolbarSummary = get(c, R.string.gboard_patches_top_row_editor_show_in_toolbar_summary);
        editorToolbarIconLabel = get(c, R.string.gboard_patches_top_row_editor_toolbar_icon_label); editorToolbarLabelLabel = get(c, R.string.gboard_patches_top_row_editor_toolbar_label_label); editorToolbarLabelHint = GboardSettingsText.format(c, R.string.gboard_patches_top_row_editor_toolbar_label_hint, "\\n");
        editorScriptLabel = get(c, R.string.gboard_patches_top_row_editor_script_label); editorScriptHint = get(c, R.string.gboard_patches_top_row_editor_script_hint); editorTimeoutLabel = get(c, R.string.gboard_patches_top_row_editor_timeout_label);
        editorTimeoutHint = get(c, R.string.gboard_patches_top_row_editor_timeout_hint); editorTestInputHint = get(c, R.string.gboard_patches_top_row_editor_test_input_hint); editorTestButton = get(c, R.string.gboard_patches_top_row_editor_test_button);
        editorTestRunning = get(c, R.string.gboard_patches_top_row_editor_test_running); editorDisplayBlankError = get(c, R.string.gboard_patches_top_row_editor_display_blank_error); editorLockedState = get(c, R.string.gboard_patches_top_row_editor_locked_state);
        editorUnlockedState = get(c, R.string.gboard_patches_top_row_editor_unlocked_state); saveButton = get(c, R.string.gboard_patches_dialog_save); cancelButton = get(c, R.string.gboard_patches_dialog_cancel);
        closeButton = get(c, R.string.gboard_patches_dialog_close); clearButton = get(c, R.string.gboard_patches_top_row_clear_button); resetButton = get(c, R.string.gboard_patches_top_row_reset_button);
        testResultTimedOut = get(c, R.string.gboard_patches_top_row_test_result_timed_out); testResultFailedFormat = get(c, R.string.gboard_patches_top_row_test_result_failed); testResultFailedGeneric = get(c, R.string.gboard_patches_top_row_test_result_failed_generic);
        testResultOutputFormat = get(c, R.string.gboard_patches_top_row_test_result_output); testResultFinishedNoOutput = get(c, R.string.gboard_patches_top_row_test_result_finished_no_output);
        javaScriptGuideExecutionTitle = get(c, R.string.gboard_patches_top_row_js_guide_execution_title); javaScriptGuideExecutionSummary = get(c, R.string.gboard_patches_top_row_js_guide_execution_summary); javaScriptGuideExecutionDialogMessage = get(c, R.string.gboard_patches_top_row_js_guide_execution_dialog_message);
        javaScriptGuideReturnTitle = get(c, R.string.gboard_patches_top_row_js_guide_return_title); javaScriptGuideReturnSummary = get(c, R.string.gboard_patches_top_row_js_guide_return_summary); javaScriptGuideReturnDialogMessage = get(c, R.string.gboard_patches_top_row_js_guide_return_dialog_message);
        javaScriptGuideHttpTitle = get(c, R.string.gboard_patches_top_row_js_guide_http_title); javaScriptGuideHttpSummary = get(c, R.string.gboard_patches_top_row_js_guide_http_summary); javaScriptGuideHttpDialogMessage = get(c, R.string.gboard_patches_top_row_js_guide_http_dialog_message);
        javaScriptGuideLimitsTitle = get(c, R.string.gboard_patches_top_row_js_guide_limits_title); javaScriptGuideLimitsSummary = get(c, R.string.gboard_patches_top_row_js_guide_limits_summary); javaScriptGuideLimitsDialogMessage = get(c, R.string.gboard_patches_top_row_js_guide_limits_dialog_message);
        javaScriptGuideExamplesTitle = get(c, R.string.gboard_patches_top_row_js_guide_examples_title); javaScriptGuideExamplesSummary = get(c, R.string.gboard_patches_top_row_js_guide_examples_summary); javaScriptGuideDocsTitle = get(c, R.string.gboard_patches_top_row_js_guide_docs_title);
        javaScriptGuideDocsSummary = get(c, R.string.gboard_patches_top_row_js_guide_docs_summary); javaScriptGuideExamplesDialogTitle = get(c, R.string.gboard_patches_top_row_js_guide_examples_dialog_title); javaScriptGuideExamplesCopyButton = get(c, R.string.gboard_patches_top_row_js_guide_examples_copy_button);
        javaScriptGuideExamplesApplyButton = get(c, R.string.gboard_patches_top_row_js_guide_examples_apply_button); javaScriptGuideExamplesApplyDialogTitle = get(c, R.string.gboard_patches_top_row_js_guide_examples_apply_dialog_title); javaScriptGuideExamplesApplyConfirmTitle = get(c, R.string.gboard_patches_top_row_js_guide_examples_apply_confirm_title);
        javaScriptGuideExamplesApplyConfirmMessageFormat = get(c, R.string.gboard_patches_top_row_js_guide_examples_apply_confirm_message); javaScriptGuideExamplesAppliedFormat = get(c, R.string.gboard_patches_top_row_js_guide_examples_applied_format); javaScriptGuideExamplesAddNewTitle = get(c, R.string.gboard_patches_top_row_js_guide_examples_add_new_title);
        javaScriptGuideExamplesAddNewSummaryFormat = get(c, R.string.gboard_patches_top_row_js_guide_examples_add_new_summary); javaScriptGuideExamplesAddedFormat = get(c, R.string.gboard_patches_top_row_js_guide_examples_added_format); javaScriptGuideExamplesExpandButton = get(c, R.string.gboard_patches_top_row_js_guide_examples_expand_button);
        javaScriptGuideExamplesCollapseButton = get(c, R.string.gboard_patches_top_row_js_guide_examples_collapse_button); javaScriptGuideExamplesCopiedFormat = get(c, R.string.gboard_patches_top_row_js_guide_examples_copied_format); javaScriptGuideExamplesClipboardUnavailable = get(c, R.string.gboard_patches_top_row_js_guide_examples_clipboard_unavailable);
        examplesSearchHint = get(c, R.string.gboard_patches_top_row_examples_search_hint); examplesCountFormat = get(c, R.string.gboard_patches_top_row_examples_count); examplesNoMatches = get(c, R.string.gboard_patches_top_row_examples_no_matches);
        examplesCatBasics = get(c, R.string.gboard_patches_top_row_examples_cat_basics); examplesCatHostApis = get(c, R.string.gboard_patches_top_row_js_guide_http_title); examplesCatNetwork = get(c, R.string.gboard_patches_top_row_examples_cat_network);
        examplesCatUtils = get(c, R.string.gboard_patches_top_row_examples_cat_utils); hostApiDocsHeaderSummary = get(c, R.string.gboard_patches_top_row_host_api_docs_header_summary); hostApiSearchHint = get(c, R.string.gboard_patches_top_row_host_api_search_hint);
        hostApiCountFormat = get(c, R.string.gboard_patches_top_row_host_api_count_format); hostApiNoMatches = get(c, R.string.gboard_patches_top_row_host_api_no_matches); hostApiCopySnippet = get(c, R.string.gboard_patches_top_row_host_api_copy_snippet);
        hostApiCatAll = get(c, R.string.gboard_patches_top_row_host_api_cat_all); hostApiCatIo = get(c, R.string.gboard_patches_top_row_host_api_cat_io); hostApiCatHttp = get(c, R.string.gboard_patches_top_row_host_api_cat_http);
        hostApiCatClipboard = get(c, R.string.gboard_patches_top_row_host_api_cat_clipboard); hostApiCatCursor = get(c, R.string.gboard_patches_top_row_host_api_cat_cursor); hostApiCatStorage = get(c, R.string.gboard_patches_top_row_host_api_cat_storage);
        hostApiDescInput = get(c, R.string.gboard_patches_top_row_host_api_desc_input); hostApiNoteInput = get(c, R.string.gboard_patches_top_row_host_api_note_input); hostApiDescCommitText = get(c, R.string.gboard_patches_top_row_host_api_desc_commit_text);
        hostApiNoteCommitText = get(c, R.string.gboard_patches_top_row_host_api_note_commit_text); hostApiDescHttpGet = get(c, R.string.gboard_patches_top_row_host_api_desc_http_get); hostApiDescHttpPost = get(c, R.string.gboard_patches_top_row_host_api_desc_http_post);
        hostApiDescHttpRequest = get(c, R.string.gboard_patches_top_row_host_api_desc_http_request); hostApiNoteHttpCommon = get(c, R.string.gboard_patches_top_row_host_api_note_http_common); hostApiNoteHttpRequest = get(c, R.string.gboard_patches_top_row_host_api_note_http_request);
        hostApiDescGetClipboard = get(c, R.string.gboard_patches_top_row_host_api_desc_get_clipboard); hostApiDescSetClipboard = get(c, R.string.gboard_patches_top_row_host_api_desc_set_clipboard); hostApiNoteClipboard = get(c, R.string.gboard_patches_top_row_host_api_note_clipboard);
        hostApiDescTextBefore = get(c, R.string.gboard_patches_top_row_host_api_desc_text_before); hostApiDescTextAfter = get(c, R.string.gboard_patches_top_row_host_api_desc_text_after); hostApiDescDeleteBefore = get(c, R.string.gboard_patches_top_row_host_api_desc_delete_before);
        hostApiDescDeleteAfter = get(c, R.string.gboard_patches_top_row_host_api_desc_delete_after); hostApiNoteCursorRange = get(c, R.string.gboard_patches_top_row_host_api_note_cursor_range); hostApiDescMoveCursor = get(c, R.string.gboard_patches_top_row_host_api_desc_move_cursor);
        hostApiNoteMoveCursor = get(c, R.string.gboard_patches_top_row_host_api_note_move_cursor); hostApiDescStorageGet = get(c, R.string.gboard_patches_top_row_host_api_desc_storage_get); hostApiDescStorageSet = get(c, R.string.gboard_patches_top_row_host_api_desc_storage_set);
        hostApiDescStorageRemove = get(c, R.string.gboard_patches_top_row_host_api_desc_storage_remove); hostApiDescStorageClear = get(c, R.string.gboard_patches_top_row_host_api_desc_storage_clear); hostApiDescStorageKeys = get(c, R.string.gboard_patches_top_row_host_api_desc_storage_keys);
        hostApiDescStorageInfo = get(c, R.string.gboard_patches_top_row_host_api_desc_storage_info); hostApiNoteStorage = get(c, R.string.gboard_patches_top_row_host_api_note_storage); hostApiDescShowToast = get(c, R.string.gboard_patches_top_row_host_api_desc_show_toast);
        hostApiNoteShowToast = get(c, R.string.gboard_patches_top_row_host_api_note_show_toast); hostApiDescGetEditorInfo = get(c, R.string.gboard_patches_top_row_host_api_desc_get_editor_info); hostApiNoteGetEditorInfo = get(c, R.string.gboard_patches_top_row_host_api_note_get_editor_info);
        hostApiDescPerformEditorAction = get(c, R.string.gboard_patches_top_row_host_api_desc_perform_editor_action); hostApiNotePerformEditorAction = get(c, R.string.gboard_patches_top_row_host_api_note_perform_editor_action); hostApiDescOpenUrl = get(c, R.string.gboard_patches_top_row_host_api_desc_open_url);
        hostApiNoteOpenUrl = get(c, R.string.gboard_patches_top_row_host_api_note_open_url); hostApiDescHttpFetch = get(c, R.string.gboard_patches_top_row_host_api_desc_http_fetch); hostApiNoteHttpFetch = get(c, R.string.gboard_patches_top_row_host_api_note_http_fetch);
        hostApiDescGetAllText = get(c, R.string.gboard_patches_top_row_host_api_desc_get_all_text); hostApiDescReplaceAllText = get(c, R.string.gboard_patches_top_row_host_api_desc_replace_all_text); hostApiNoteAllText = get(c, R.string.gboard_patches_top_row_host_api_note_all_text);
        hostApiDescSelectAll = get(c, R.string.gboard_patches_top_row_host_api_desc_select_all); hostApiDescFormatDate = get(c, R.string.gboard_patches_top_row_host_api_desc_format_date); hostApiNoteFormatDate = get(c, R.string.gboard_patches_top_row_host_api_note_format_date);
        hostApiDescBase64Encode = get(c, R.string.gboard_patches_top_row_host_api_desc_base64_encode); hostApiDescBase64Decode = get(c, R.string.gboard_patches_top_row_host_api_desc_base64_decode); hostApiNoteEncoding = get(c, R.string.gboard_patches_top_row_host_api_note_encoding);
        hostApiDescSha256 = get(c, R.string.gboard_patches_top_row_host_api_desc_sha256); hostApiDescMd5 = get(c, R.string.gboard_patches_top_row_host_api_desc_md5); hostApiNoteHash = get(c, R.string.gboard_patches_top_row_host_api_note_hash);
        hostApiDescUuid = get(c, R.string.gboard_patches_top_row_host_api_desc_uuid);
        javaScriptExampleHelloWorldTitle = get(c, R.string.gboard_patches_top_row_js_example_hello_world_title); javaScriptExampleHelloWorldSummary = get(c, R.string.gboard_patches_top_row_js_example_hello_world_summary);
        javaScriptExampleReturnInputTitle = get(c, R.string.gboard_patches_top_row_js_example_return_input_title); javaScriptExampleReturnInputSummary = get(c, R.string.gboard_patches_top_row_js_example_return_input_summary);
        javaScriptExampleIpTitle = get(c, R.string.gboard_patches_top_row_js_example_ip_title); javaScriptExampleIpSummary = get(c, R.string.gboard_patches_top_row_js_example_ip_summary);
        javaScriptExampleOpenAiTitle = get(c, R.string.gboard_patches_top_row_js_example_openai_title); javaScriptExampleOpenAiSummary = get(c, R.string.gboard_patches_top_row_js_example_openai_summary);
        javaScriptExampleTimestampTitle = get(c, R.string.gboard_patches_top_row_js_example_timestamp_title); javaScriptExampleTimestampSummary = get(c, R.string.gboard_patches_top_row_js_example_timestamp_summary);
        javaScriptExampleUkTimeTitle = get(c, R.string.gboard_patches_top_row_js_example_uk_time_title); javaScriptExampleUkTimeSummary = get(c, R.string.gboard_patches_top_row_js_example_uk_time_summary);
        javaScriptExampleUnitConvertTitle = get(c, R.string.gboard_patches_top_row_js_example_unit_convert_title); javaScriptExampleUnitConvertSummary = get(c, R.string.gboard_patches_top_row_js_example_unit_convert_summary);
        javaScriptExampleCleanClipboardTitle = get(c, R.string.gboard_patches_top_row_js_example_clean_clipboard_title); javaScriptExampleCleanClipboardSummary = get(c, R.string.gboard_patches_top_row_js_example_clean_clipboard_summary);
        javaScriptExampleCopyUpperTitle = get(c, R.string.gboard_patches_top_row_js_example_copy_upper_title); javaScriptExampleCopyUpperSummary = get(c, R.string.gboard_patches_top_row_js_example_copy_upper_summary);
        javaScriptExampleSmartBracketsTitle = get(c, R.string.gboard_patches_top_row_js_example_smart_brackets_title); javaScriptExampleSmartBracketsSummary = get(c, R.string.gboard_patches_top_row_js_example_smart_brackets_summary);
        javaScriptExampleTextExpanderTitle = get(c, R.string.gboard_patches_top_row_js_example_text_expander_title); javaScriptExampleTextExpanderSummary = get(c, R.string.gboard_patches_top_row_js_example_text_expander_summary);
        javaScriptExampleCounterTitle = get(c, R.string.gboard_patches_top_row_js_example_counter_title); javaScriptExampleCounterSummary = get(c, R.string.gboard_patches_top_row_js_example_counter_summary);
        javaScriptExampleScratchpadTitle = get(c, R.string.gboard_patches_top_row_js_example_scratchpad_title); javaScriptExampleScratchpadSummary = get(c, R.string.gboard_patches_top_row_js_example_scratchpad_summary);
        javaScriptExampleWebhookPostTitle = get(c, R.string.gboard_patches_top_row_js_example_webhook_post_title); javaScriptExampleWebhookPostSummary = get(c, R.string.gboard_patches_top_row_js_example_webhook_post_summary);
    }

    public static GboardTopRowSwipeStrings from(Context context) { return new GboardTopRowSwipeStrings(context); }
    String slotTitle(int index) { return String.format(slotTitleFormat, index + 1); }
    String resetConfirmTitle(String groupName) { return String.format(resetConfirmTitleFormat, groupName); }
    String resetConfirmDefaultMessage(String groupName) { return String.format(resetConfirmDefaultMessageFormat, groupName); }
    String resetConfirmCustomMessage(String groupName) { return String.format(resetConfirmCustomMessageFormat, groupName); }
    String resetDoneMessage(String groupName) { return String.format(resetDoneFormat, groupName); }
    String manageActionsSummary(int actionCount, int groupCount) { return String.format(manageActionsSummaryFormat, actionCount, groupCount); }
    String panelColumnsOption(int columns) { return String.format(panelColumnsOptionFormat, columns); }
    String hostApiCountLabel(int count) { return String.format(hostApiCountFormat, count); }
    String examplesCountLabel(int count) { return String.format(examplesCountFormat, count); }
    String actionRowTitle(int localIndex, String displayText, int globalIndex) { return actionRowTitle(localIndex, displayText, globalIndex, false); }

    String actionRowTitle(int localIndex, String displayText, int globalIndex, boolean showTopRowBadge) {
        String base = "#" + (localIndex + 1);
        return (showTopRowBadge && globalIndex >= 0 && globalIndex < GboardTopRowSwipeSettings.SLOT_COUNT
                && actionTopRowBadgeFormat != null && !actionTopRowBadgeFormat.isEmpty())
                ? base + " · " + String.format(actionTopRowBadgeFormat, globalIndex + 1) : base;
    }

    String groupDisplayName(GboardTopRowSwipeSettings.ActionGroup g) {
        if (g == null) return defaultGroupName;
        if (g.name != null && !g.name.trim().isEmpty()) return g.name.trim();
        return GboardTopRowSwipeSettings.DEFAULT_GROUP_ID.equals(g.id) ? defaultGroupName : g.id;
    }

    String groupDisplayNameById(List<GboardTopRowSwipeSettings.ActionGroup> groups, String groupId) {
        if (groups != null && groupId != null) for (GboardTopRowSwipeSettings.ActionGroup g : groups) if (g != null && groupId.equals(g.id)) return groupDisplayName(g);
        return defaultGroupName;
    }

    String swipeGroupDisplayName(List<GboardTopRowSwipeSettings.ActionGroup> groups, String swipeGroupId) {
        return GboardTopRowSwipeSettings.SWIPE_GROUP_ID_ALL.equals(swipeGroupId) ? swipeGroupAllOption : groupDisplayNameById(groups, swipeGroupId);
    }

    String groupsOverviewSummary(List<GboardTopRowSwipeSettings.ActionGroup> groups) {
        if (groups == null || groups.isEmpty()) return manageGroupsSummary;
        StringBuilder names = new StringBuilder();
        for (int i = 0; i < groups.size(); i++) {
            if (i > 0) names.append(" · ");
            names.append(groupDisplayName(groups.get(i)));
        }
        return manageGroupsSummary + "\n" + names;
    }

    String javaScriptStorageSummary(int keyCount, int usedBytes, int limitBytes) {
        return String.format(javaScriptStorageSummaryFormat, keyCount, formatStorageBytes(usedBytes), formatKiB(limitBytes));
    }

    String javaScriptRuntimeLimitsCurrentValue(GboardTopRowSwipeSettings.JavaScriptRuntimeLimits raw) {
        GboardTopRowSwipeSettings.JavaScriptRuntimeLimits l = raw != null ? raw : GboardTopRowSwipeSettings.defaultJavaScriptRuntimeLimits();
        return String.format(javaScriptRuntimeLimitsValueFormat, formatKiB(l.responseBodyLimitBytes),
                l.timeoutMaxMs + " ms", (l.memoryLimitBytes / (1024 * 1024)) + " MiB", formatKiB(l.maxStackBytes)) + " · " + formatKiB(l.storageLimitBytes);
    }

    static String formatStorageBytes(int bytes) { return bytes < 1024 ? bytes + " B" : String.format(Locale.US, "%.1f KiB", bytes / 1024.0); }

    String slotSummary(GboardTopRowSwipeSettings.SlotText slot) {
        if (slot == null) return "";
        String base = slot.isJavaScript
                ? String.format(slotSummaryJavaScriptFormat, slot.displayText, slot.timeoutMs, scriptPreview(slot.scriptText))
                : String.format(slotSummaryPlainFormat, slot.displayText, slot.commitText);
        return (slot.showInToolbar && toolbarBadge != null && !toolbarBadge.trim().isEmpty()) ? base + " \u2022 " + toolbarBadge : base;
    }

    String globalJavaScriptSummary(String globalJavaScript) {
        String preview = scriptPreview(globalJavaScript);
        return preview.isEmpty() ? globalJavaScriptSummary + "\n" + globalJavaScriptEmptySummary
                : globalJavaScriptSummary + "\n" + String.format(globalJavaScriptConfiguredSummary, preview);
    }

    String testResultMessage(boolean success, boolean timedOut, boolean shouldCommit, String committedText, String errorMessage) {
        if (timedOut) return testResultTimedOut;
        if (!success || errorMessage != null) {
            String msg = (errorMessage != null && !errorMessage.trim().isEmpty()) ? errorMessage : testResultFailedGeneric;
            return String.format(testResultFailedFormat, msg);
        }
        return (shouldCommit && committedText != null) ? String.format(testResultOutputFormat, committedText) : testResultFinishedNoOutput;
    }

    private static String scriptPreview(String script) {
        String preview = (script != null ? script.trim() : "").replace('\r', ' ').replace('\n', ' ');
        while (preview.contains("  ")) preview = preview.replace("  ", " ");
        return preview.length() <= SCRIPT_PREVIEW_MAX_LENGTH ? preview : preview.substring(0, SCRIPT_PREVIEW_MAX_LENGTH - 3) + "...";
    }

    private static String formatKiB(int bytes) { return (bytes / 1024) + " KiB"; }
}
