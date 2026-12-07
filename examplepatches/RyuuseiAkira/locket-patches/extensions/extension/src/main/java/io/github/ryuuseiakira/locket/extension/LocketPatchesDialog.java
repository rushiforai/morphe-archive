// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchesDialog.java
// Java / Android API 26+ / Data-driven Locket-native bottom-sheet Settings GUI

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Process;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Bottom-sheet modal styled after Locket's {@code AccountManagementSheet}, rendering toggle
 * sections directly from {@link LocketPatchFeature} via {@link LocketTheme} and
 * {@link LocketSheetComponents}.
 */
final class LocketPatchesDialog extends Dialog {

    static final String GITHUB_REPO_URL = "https://github.com/RyuuseiAkira/locket-patches";
    static final String GITHUB_REPO_LABEL = "RyuuseiAkira/locket-patches";
    static final String DISCORD_USERNAME = "_4k1ra1310";
    static final String DISCORD_APP_URI = "discord://-/channels/@me";
    static final String KAZEXOR_REPO_URL = "https://github.com/k4z3x0r/kazexor-patches";
    static final String KAZEXOR_REPO_LABEL = "k4z3x0r/kazexor-patches";
    static final String TOIDICAKHIA_REPO_URL = "https://github.com/toidicakhia/morphe-app-patches";
    static final String TOIDICAKHIA_REPO_LABEL = "toidicakhia/morphe-app-patches";

    private interface RowGate {
        boolean isAllowed();
    }

    private static final class SearchEntry {
        final View rowView;
        final LocketSheetComponents.OptionGroupViews optionGroup;
        final String primaryText;
        final String subOptionsText;
        final RowGate gate;

        SearchEntry(
                View rowView,
                LocketSheetComponents.OptionGroupViews optionGroup,
                String primaryText,
                String subOptionsText,
                RowGate gate
        ) {
            this.rowView = rowView;
            this.optionGroup = optionGroup;
            this.primaryText = primaryText;
            this.subOptionsText = subOptionsText;
            this.gate = gate;
        }
    }

    private static final class SearchSection {
        final TextView headerView;
        final LinearLayout card;

        SearchSection(TextView headerView, LinearLayout card) {
            this.headerView = headerView;
            this.card = card;
        }
    }

    private static final class SubGroup {
        final View headerView;
        final List<View> rows;

        SubGroup(View headerView, List<View> rows) {
            this.headerView = headerView;
            this.rows = rows;
        }
    }

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final List<View> pauseAffectedRows = new ArrayList<>();
    private final Map<LocketPatchFeature, LocketSheetComponents.OptionGroupViews> featureOptionGroups =
            new EnumMap<>(LocketPatchFeature.class);
    private final Map<LocketPatchFeature, LocketToggleView> featureToggleViews =
            new EnumMap<>(LocketPatchFeature.class);
    private final Map<LocketPatchOption, LocketToggleView> optionToggleViews =
            new EnumMap<>(LocketPatchOption.class);
    private final Map<LocketPatchOption, TextView> optionValueChips =
            new EnumMap<>(LocketPatchOption.class);
    private final List<SearchEntry> searchEntries = new ArrayList<>();
    private final List<SearchSection> searchSections = new ArrayList<>();
    private final List<SubGroup> subGroups = new ArrayList<>();

    private LocketSheetComponents.OptionGroupViews viewfinderIconsOptionGroup;

    private View backdropView;
    private View sheetContainer;
    private View restartBanner;
    private ScrollView contentScrollView;
    private EditText searchInput;
    private View searchClearBtn;
    private View emptySearchView;
    private TextView legendView;
    private TextView headerPausedPill;
    private TextView logModeChip;
    private TextView rcExplorerSubtitle;
    private TextView clearUnsentSubtitle;
    private TextView friendMuteSubtitle;
    private TextView bulkSaveSubtitle;
    private TextView chatExportSubtitle;
    private TextView vipAutoSaveSubtitle;
    private TextView spooferStudioSubtitle;
    private TextView customCaptionsSubtitle;
    private TextView exportLogSubtitle;
    private View exportLogRow;
    private TextView clearLogsSubtitle;
    private float dragStartRawY;
    private boolean isDraggingSheet;

    LocketPatchesDialog(Activity activity) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = new LocketTheme(activity);
        this.ui = new LocketSheetComponents(theme);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
    }

    @Override
    public void show() {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        super.show();
        LocketLifecycle.registerDialog(this);
    }

    @Override
    public void dismiss() {
        LocketLifecycle.unregisterDialog(this);
        try {
            if (isShowing()) {
                super.dismiss();
            }
        } catch (RuntimeException ignored) {
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.applyEdgeToEdgeDialogWindow(getWindow(), true);
        LocketSheetComponents.applyBottomSheetWindowInsets(
                backdropView, sheetContainer, theme.dp(28), 0, true);
        if (sheetContainer != null) {
            sheetContainer.setTranslationY(theme.dp(64));
            sheetContainer.setAlpha(0f);
            sheetContainer.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(220L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            if (friendMuteSubtitle != null) {
                friendMuteSubtitle.setText(buildFriendMuteSubtitle());
            }
            if (bulkSaveSubtitle != null) {
                bulkSaveSubtitle.setText(buildBulkSaveSubtitle());
            }
            if (vipAutoSaveSubtitle != null) {
                vipAutoSaveSubtitle.setText(buildVipAutoSaveSubtitle());
            }
            syncFeatureOptionsUi(LocketPatchFeature.BULK_SAVE_MOMENTS);
            if (spooferStudioSubtitle != null) {
                spooferStudioSubtitle.setText(buildSpooferStudioSubtitle());
            }
            syncFeatureOptionsUi(LocketPatchFeature.WEATHER_LOCATION_SPOOFER);
            syncFeatureOptionsUi(LocketPatchFeature.CHAT_EXPORT);
            if (customCaptionsSubtitle != null) {
                customCaptionsSubtitle.setText(buildCustomCaptionsSubtitle());
            }
            if (clearUnsentSubtitle != null) {
                clearUnsentSubtitle.setText(buildClearUnsentSubtitle());
            }
            if (rcExplorerSubtitle != null) {
                rcExplorerSubtitle.setText(buildRcExplorerSubtitle());
            }
            if (viewfinderIconsOptionGroup != null) {
                syncViewfinderIconTogglesUi();
            }
            if (restartBanner != null && LocketPatchesSettings.isPendingRestart()) {
                restartBanner.setVisibility(View.VISIBLE);
            }
        }
    }

    private void syncFeatureOptionsUi(LocketPatchFeature feature) {
        if (feature == null) {
            return;
        }
        LocketToggleView featureToggle = featureToggleViews.get(feature);
        if (featureToggle != null) {
            featureToggle.setChecked(LocketPatchesSettings.isEnabled(feature), false);
        }
        List<LocketPatchOption> options = LocketPatchOption.forFeature(feature);
        for (LocketPatchOption opt : options) {
            if (opt.type == LocketPatchOption.Type.BOOL) {
                LocketToggleView toggle = optionToggleViews.get(opt);
                if (toggle != null) {
                    toggle.setChecked(LocketPatchesSettings.getOptionBoolean(opt), false);
                }
            } else {
                TextView chip = optionValueChips.get(opt);
                if (chip != null) {
                    chip.setText(LocketPatchesSettings.formatOptionValue(opt));
                }
            }
        }
        LocketSheetComponents.OptionGroupViews group = featureOptionGroups.get(feature);
        if (group != null) {
            group.refreshSummary(LocketPatchesSettings.formatFeatureOptionsSummary(feature));
        }
        updateFeatureOptionRowStates(feature);
    }

    private void buildUi() {
        pauseAffectedRows.clear();
        featureOptionGroups.clear();
        featureToggleViews.clear();
        optionToggleViews.clear();
        optionValueChips.clear();
        searchEntries.clear();
        searchSections.clear();
        subGroups.clear();
        viewfinderIconsOptionGroup = null;
        rcExplorerSubtitle = null;
        clearUnsentSubtitle = null;
        friendMuteSubtitle = null;
        bulkSaveSubtitle = null;
        chatExportSubtitle = null;
        vipAutoSaveSubtitle = null;
        spooferStudioSubtitle = null;
        customCaptionsSubtitle = null;
        exportLogSubtitle = null;
        exportLogRow = null;
        clearLogsSubtitle = null;

        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());
        this.backdropView = backdrop;

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setFocusable(true);
        sheet.setFocusableInTouchMode(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        sheetLp.topMargin = theme.dp(48);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        LinearLayout dragHandle = new LinearLayout(hostActivity);
        dragHandle.setOrientation(LinearLayout.VERTICAL);
        dragHandle.addView(ui.buildGrabber());
        dragHandle.addView(buildHeader());
        attachSwipeToDismiss(dragHandle);
        sheet.addView(dragHandle);

        sheet.addView(buildSearchBar());

        restartBanner = buildRestartBanner();
        restartBanner.setVisibility(LocketPatchesSettings.isPendingRestart() ? View.VISIBLE : View.GONE);
        sheet.addView(restartBanner);

        ScrollView scrollView = new ScrollView(hostActivity);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);
        this.contentScrollView = scrollView;

        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(28));

        // 1. Tools — positioned FIRST at the top, organized into 4 distinct sub-groups
        LinearLayout toolsCard = ui.buildCard();

        // 1a. Captions & Overlays
        boolean hasUnlockOverlays = LocketPatchesSettings.isApplied(LocketPatchFeature.UNLOCK_OVERLAYS);
        boolean hasWeatherSpoofer = LocketPatchesSettings.isApplied(LocketPatchFeature.WEATHER_LOCATION_SPOOFER);
        if (hasUnlockOverlays || hasWeatherSpoofer) {
            View subHeader = ui.addSubGroupHeader(toolsCard, "CAPTIONS & OVERLAYS");
            List<View> groupRows = new ArrayList<>();
            if (hasUnlockOverlays) {
                customCaptionsSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_text",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Custom caption presets",
                        buildCustomCaptionsSubtitle(),
                        LocketTheme.COLOR_WHITE,
                        () -> LocketCustomCaptionsDialog.show(hostActivity, () -> {
                            if (customCaptionsSubtitle != null) {
                                customCaptionsSubtitle.setText(buildCustomCaptionsSubtitle());
                            }
                            showRestartBanner();
                        })
                );
                View customCapRow = (View) customCaptionsSubtitle.getParent().getParent();
                groupRows.add(customCapRow);
                registerSearchEntry(
                        customCapRow,
                        null,
                        "tools captions overlays custom caption presets studio gradient emoji cards picker",
                        "",
                        this::isCustomCaptionsLauncherActive
                );
            }
            if (hasWeatherSpoofer) {
                spooferStudioSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_search",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Weather & Location spoofer",
                        buildSpooferStudioSubtitle(),
                        LocketTheme.COLOR_WHITE,
                        () -> LocketOverlaySpooferDialog.show(hostActivity, () -> {
                            if (spooferStudioSubtitle != null) {
                                spooferStudioSubtitle.setText(buildSpooferStudioSubtitle());
                            }
                            syncFeatureOptionsUi(LocketPatchFeature.WEATHER_LOCATION_SPOOFER);
                        })
                );
                View spoofRow = (View) spooferStudioSubtitle.getParent().getParent();
                groupRows.add(spoofRow);
                registerSearchEntry(
                        spoofRow,
                        null,
                        "tools captions overlays weather location spoofer custom city place tokyo paris temperature",
                        "",
                        this::isWeatherSpooferLauncherActive
                );
            }
            subGroups.add(new SubGroup(subHeader, groupRows));
        }

        // 1b. Moments & Media
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.BULK_SAVE_MOMENTS)) {
            View subHeader = ui.addSubGroupHeader(toolsCard, "MOMENTS & MEDIA");
            List<View> groupRows = new ArrayList<>();
            bulkSaveSubtitle = ui.addActionRow(
                    toolsCard,
                    "ic_save",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Bulk save moments",
                    buildBulkSaveSubtitle(),
                    LocketTheme.COLOR_WHITE,
                    () -> LocketBulkSaveDialog.show(hostActivity)
            );
            View bulkSaveRow = (View) bulkSaveSubtitle.getParent().getParent();
            groupRows.add(bulkSaveRow);
            registerSearchEntry(
                    bulkSaveRow,
                    null,
                    "tools moments media bulk save moments open bulk moment downloader batch save photos videos dcim gallery",
                    "",
                    this::isBulkSaveLauncherActive
            );

            LocketVipStore.init(hostActivity);
            vipAutoSaveSubtitle = ui.addActionRow(
                    toolsCard,
                    "ic_sparkle",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Manage VIP auto-save friends",
                    buildVipAutoSaveSubtitle(),
                    LocketTheme.COLOR_WHITE,
                    () -> LocketVipDialog.show(hostActivity)
            );
            View vipRow = (View) vipAutoSaveSubtitle.getParent().getParent();
            groupRows.add(vipRow);
            registerSearchEntry(
                    vipRow,
                    null,
                    "tools moments media manage vip auto-save friends star archive incoming moments dcim subfolder",
                    "",
                    this::isVipAutoSaveLauncherActive
            );
            subGroups.add(new SubGroup(subHeader, groupRows));
        }

        // 1c. Friends & Chats
        boolean hasChatExport = LocketPatchesSettings.isApplied(LocketPatchFeature.CHAT_EXPORT);
        boolean hasFriendMute = LocketPatchesSettings.isApplied(LocketPatchFeature.LOCAL_FRIEND_MUTE)
                || LocketPatchesSettings.isApplied(LocketPatchFeature.FRIEND_NOTIF_MUTE);
        boolean hasAntiUnsend = LocketPatchesSettings.isApplied(LocketPatchFeature.ANTI_UNSEND);
        if (hasChatExport || hasFriendMute || hasAntiUnsend) {
            View subHeader = ui.addSubGroupHeader(toolsCard, "FRIENDS & CHATS");
            List<View> groupRows = new ArrayList<>();
            if (hasChatExport) {
                chatExportSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_nav_share",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Export chat conversations",
                        "Select 1-on-1 DM and Group Chat threads to export as .txt or .json",
                        LocketTheme.COLOR_WHITE,
                        () -> LocketAppLock.authenticateAction(
                                hostActivity,
                                "Export chat conversations",
                                () -> LocketChatExportDialog.show(hostActivity)
                        )
                );
                View chatExportRow = (View) chatExportSubtitle.getParent().getParent();
                groupRows.add(chatExportRow);
                registerSearchEntry(
                        chatExportRow,
                        null,
                        "tools friends chats export chat conversations dm direct messages group chats txt json unsent",
                        "",
                        this::isChatExportLauncherActive
                );
            }
            if (hasFriendMute) {
                LocketFriendMuteStore.init(hostActivity);
                friendMuteSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_eye_slash",
                        LocketTheme.COLOR_GOLD,
                        LocketTheme.COLOR_GOLD_TINT,
                        "Manage muted friends",
                        buildFriendMuteSubtitle(),
                        LocketTheme.COLOR_WHITE,
                        this::openFriendMuteDialog
                );
                View friendMuteRow = (View) friendMuteSubtitle.getParent().getParent();
                groupRows.add(friendMuteRow);
                registerSearchEntry(
                        friendMuteRow,
                        null,
                        "tools friends chats local friend feed mute per-friend notification mute manage muted friends hide silence uid",
                        "",
                        this::isFriendMuteLauncherActive
                );
            }
            if (hasAntiUnsend) {
                LocketDeletedMomentsStore.init(hostActivity);
                clearUnsentSubtitle = ui.addActionRow(
                        toolsCard,
                        "ic_delete",
                        LocketTheme.COLOR_WHITE,
                        LocketTheme.COLOR_WHITE_08,
                        "Clear saved unsent messages",
                        buildClearUnsentSubtitle(),
                        LocketTheme.COLOR_WHITE,
                        this::confirmClearSavedUnsent
                );
                View clearUnsentRow = (View) clearUnsentSubtitle.getParent().getParent();
                groupRows.add(clearUnsentRow);
                registerSearchEntry(
                        clearUnsentRow,
                        null,
                        "tools friends chats anti-unsend clear saved unsent messages deleted lockets markers erase disk vault",
                        "",
                        this::isClearUnsentLauncherActive
                );
            }
            subGroups.add(new SubGroup(subHeader, groupRows));
        }

        // 1d. Storage & Backup
        {
            View subHeader = ui.addSubGroupHeader(toolsCard, "STORAGE & BACKUP");
            List<View> groupRows = new ArrayList<>();
            TextView backupSubtitle = ui.addActionRow(
                    toolsCard,
                    "ic_save",
                    LocketTheme.COLOR_WHITE,
                    LocketTheme.COLOR_WHITE_08,
                    "Backup & restore settings",
                    "Export or import toggles, options, VIP & muted friends, and Remote Config overrides as JSON",
                    LocketTheme.COLOR_WHITE,
                    () -> {
                        try {
                            new LocketBackupDialog(hostActivity, theme, () -> {
                                dismiss();
                                LocketPatchesEntry.show(hostActivity);
                            }).show();
                        } catch (RuntimeException ex) {
                            LocketPatchesLogger.error("Backup", "Failed to open Backup & restore dialog", ex);
                            Toast.makeText(
                                    hostActivity,
                                    "Unable to open Backup & restore settings",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
            );
            View backupRow = (View) backupSubtitle.getParent().getParent();
            groupRows.add(backupRow);
            registerSearchEntry(
                    backupRow,
                    null,
                    "tools storage backup restore export import settings json file clipboard share unsent vault friend mutes vip",
                    ""
            );
            TextView cacheManagerSubtitle = ui.addActionRow(
                    toolsCard,
                    "ic_delete",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Manage cache & storage",
                    "Inspect Glide image cache, video cache, and camera temp files with 1-tap safe cleanup",
                    LocketTheme.COLOR_WHITE,
                    () -> LocketCacheDialog.show(hostActivity)
            );
            View cacheRow = (View) cacheManagerSubtitle.getParent().getParent();
            groupRows.add(cacheRow);
            registerSearchEntry(
                    cacheRow,
                    null,
                    "tools storage backup manage cache storage clear clean disk glide temp image video",
                    ""
            );
            subGroups.add(new SubGroup(subHeader, groupRows));
        }
        registerSearchSection(ui.addSection(content, "TOOLS", toolsCard), toolsCard);

        // 2. Master control
        LinearLayout masterCard = ui.buildCard();
        final View[] pauseRowRef = new View[1];
        View pauseRow = ui.addToggleRow(
                masterCard,
                "ic_settings",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Pause all patches",
                "Temporarily restore stock Locket behavior across toggleable patches",
                LocketPatchFeature.ToggleMode.RESTART,
                LocketPatchesSettings.isPaused(),
                checked -> {
                    if (checked && LocketAppLock.isActionAuthRequired(hostActivity)) {
                        LocketToggleView toggle = findToggleView(pauseRowRef[0]);
                        if (toggle != null) {
                            toggle.setChecked(false, false);
                        }
                        LocketAppLock.authenticateAction(
                                hostActivity,
                                "Pause all patches",
                                () -> {
                                    if (toggle != null) {
                                        toggle.setChecked(true, true);
                                    }
                                    LocketPatchesSettings.setPaused(hostActivity, true);
                                    applyPausedVisualState(true);
                                    showRestartBanner();
                                }
                        );
                        return;
                    }
                    LocketPatchesSettings.setPaused(hostActivity, checked);
                    applyPausedVisualState(checked);
                    showRestartBanner();
                },
                null
        );
        pauseRowRef[0] = pauseRow;
        registerSearchEntry(
                pauseRow,
                null,
                "master pause all patches stock restore restart",
                ""
        );
        if (LocketPatchesSettings.hasAnyViewfinderIconFeatureApplied()) {
            View vfRow = ui.addToggleRow(
                    masterCard,
                    "ic_photo_camera",
                    LocketTheme.COLOR_WHITE,
                    LocketTheme.COLOR_WHITE_08,
                    "Viewfinder icons",
                    "Show overlay buttons on the camera viewfinder (grid, timer, mic, EV)",
                    LocketPatchFeature.ToggleMode.LIVE,
                    LocketPatchesSettings.isViewfinderIconsVisible(),
                    checked -> {
                        LocketPatchesSettings.setViewfinderIconsVisible(hostActivity, checked);
                        updateViewfinderIconsGroupState();
                    },
                    null
            );
            pauseAffectedRows.add(vfRow);
            vfRow.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(8));

            final LocketSheetComponents.OptionGroupViews vfGroup = ui.addCollapsibleOptionGroup(
                    masterCard,
                    buildViewfinderIconsSummary()
            );
            viewfinderIconsOptionGroup = vfGroup;
            StringBuilder vfSubKeywords = new StringBuilder();
            if (LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_GRID_OVERLAY)) {
                addViewfinderIconToggleRow(
                        vfGroup,
                        LocketPatchOption.GRID_QUICK_TOGGLE,
                        "Grid button",
                        vfSubKeywords
                );
            }
            if (LocketPatchesSettings.isApplied(LocketPatchFeature.VOLUME_ZOOM_AND_TIMER)) {
                addViewfinderIconToggleRow(
                        vfGroup,
                        LocketPatchOption.TIMER_QUICK_TOGGLE,
                        "Self-timer button",
                        vfSubKeywords
                );
            }
            if (LocketPatchesSettings.isApplied(LocketPatchFeature.MICROPHONE_AUDIO)) {
                addViewfinderIconToggleRow(
                        vfGroup,
                        LocketPatchOption.MIC_QUICK_TOGGLE,
                        "Microphone button",
                        vfSubKeywords
                );
            }
            if (LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_EXPOSURE_FOCUS)) {
                addViewfinderIconToggleRow(
                        vfGroup,
                        LocketPatchOption.EXPOSURE_QUICK_TOGGLE,
                        "Exposure (EV) button",
                        vfSubKeywords
                );
            }
            updateViewfinderIconsGroupState();
            registerSearchEntry(
                    vfRow,
                    vfGroup,
                    "master viewfinder icons overlay buttons camera grid timer mic microphone ev exposure live",
                    vfSubKeywords.toString()
            );
        }
        registerSearchSection(ui.addSection(content, "MASTER", masterCard), masterCard);

        // 3. Data-driven feature sections from LocketPatchFeature registry
        for (LocketPatchFeature.Section section : LocketPatchFeature.Section.values()) {
            LinearLayout card = ui.buildCard();
            for (LocketPatchFeature feature : LocketPatchFeature.values()) {
                if (feature.section != section || !LocketPatchesSettings.isApplied(feature)) {
                    continue;
                }
                int iconTint;
                int iconBg;
                if (!feature.isToggleable()) {
                    iconTint = LocketTheme.COLOR_WHITE_60;
                    iconBg = LocketTheme.COLOR_WHITE_08;
                } else if (feature.goldAccent) {
                    iconTint = LocketTheme.COLOR_GOLD;
                    iconBg = LocketTheme.COLOR_GOLD_TINT;
                } else {
                    iconTint = LocketTheme.COLOR_WHITE;
                    iconBg = LocketTheme.COLOR_WHITE_08;
                }

                final LocketPatchFeature currentFeature = feature;
                final View[] featureRowRef = new View[1];
                LocketSheetComponents.ToggleListener listener = feature.isToggleable()
                        ? checked -> {
                            if (currentFeature == LocketPatchFeature.APP_CHAT_LOCK
                                    && !checked
                                    && LocketAppLock.isActionAuthRequired(hostActivity)) {
                                LocketToggleView toggle = findToggleView(featureRowRef[0]);
                                if (toggle != null) {
                                    toggle.setChecked(true, false);
                                }
                                LocketAppLock.authenticateAction(
                                        hostActivity,
                                        "Disable App & chat lock",
                                        () -> {
                                            if (toggle != null) {
                                                toggle.setChecked(false, true);
                                            }
                                            LocketPatchesSettings.setEnabled(hostActivity, currentFeature, false);
                                            updateFeatureOptionRowStates(currentFeature);
                                        }
                                );
                                return;
                            }
                            LocketPatchesSettings.setEnabled(hostActivity, currentFeature, checked);
                            updateFeatureOptionRowStates(currentFeature);
                            if (currentFeature == LocketPatchFeature.MICROPHONE_AUDIO && checked) {
                                LocketMicrophone.requestIfNeeded(hostActivity);
                            }
                            if (currentFeature == LocketPatchFeature.LOCAL_FRIEND_MUTE
                                    || currentFeature == LocketPatchFeature.FRIEND_NOTIF_MUTE
                                    || currentFeature == LocketPatchFeature.BULK_SAVE_MOMENTS
                                    || currentFeature == LocketPatchFeature.CHAT_EXPORT
                                    || currentFeature == LocketPatchFeature.WEATHER_LOCATION_SPOOFER
                                    || currentFeature == LocketPatchFeature.UNLOCK_OVERLAYS
                                    || currentFeature == LocketPatchFeature.ANTI_UNSEND
                                    || currentFeature == LocketPatchFeature.REMOTE_CONFIG_EXPLORER) {
                                if (currentFeature == LocketPatchFeature.WEATHER_LOCATION_SPOOFER
                                        && spooferStudioSubtitle != null) {
                                    spooferStudioSubtitle.setText(buildSpooferStudioSubtitle());
                                }
                                refreshConditionalActionRows();
                            }
                            if (currentFeature == LocketPatchFeature.APP_CHAT_LOCK
                                    && checked
                                    && !LocketAppLock.isDeviceSecure(hostActivity)) {
                                Toast.makeText(
                                        hostActivity,
                                        "No device screen lock set — App & chat lock stays bypassed until you add a PIN or biometric",
                                        Toast.LENGTH_LONG
                                ).show();
                            } else if (currentFeature == LocketPatchFeature.SELFIE_SCREEN_FLASH
                                    && LocketPatchesSettings.isPendingRestart()) {
                                showRestartBanner();
                            }
                        }
                        : null;

                View row = ui.addToggleRow(
                        card,
                        feature.iconDrawable,
                        iconTint,
                        iconBg,
                        feature.title,
                        feature.subtitle,
                        feature.mode,
                        LocketPatchesSettings.isEnabled(feature),
                        listener,
                        this::showRestartBanner
                );
                featureRowRef[0] = row;
                if (feature.isToggleable()) {
                    pauseAffectedRows.add(row);
                    LocketToggleView featureToggle = findToggleView(row);
                    if (featureToggle != null) {
                        featureToggleViews.put(feature, featureToggle);
                    }
                }

                LocketSheetComponents.OptionGroupViews group = null;
                StringBuilder optionKeywords = new StringBuilder();
                List<LocketPatchOption> allOptions = LocketPatchOption.forFeature(feature);
                List<LocketPatchOption> options = new ArrayList<>(allOptions.size());
                for (LocketPatchOption opt : allOptions) {
                    if (!LocketPatchOption.isViewfinderIconQuickToggle(opt)) {
                        options.add(opt);
                    }
                }
                if (!options.isEmpty()) {
                    // Tighten parent bottom padding so the nested summary strip groups cleanly with its owner.
                    row.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(8));

                    final LocketSheetComponents.OptionGroupViews createdGroup = ui.addCollapsibleOptionGroup(
                            card,
                            LocketPatchesSettings.formatFeatureOptionsSummary(currentFeature)
                    );
                    group = createdGroup;
                    for (final LocketPatchOption option : options) {
                        optionKeywords.append(' ').append(option.title)
                                .append(' ').append(option.subtitle);
                        for (LocketPatchOption.Preset p : option.presets) {
                            optionKeywords.append(' ').append(p.label).append(' ').append(p.value);
                        }
                        Runnable restartHook = option.isLive() ? null : this::showRestartBanner;
                        if (option.type == LocketPatchOption.Type.BOOL) {
                            final View[] optRowRef = new View[1];
                            View optRow = ui.addOptionToggleRow(
                                    createdGroup.trayContainer,
                                    option.title,
                                    option.subtitle,
                                    LocketPatchesSettings.getOptionBoolean(option),
                                    checked -> {
                                        if (currentFeature == LocketPatchFeature.APP_CHAT_LOCK
                                                && LocketAppLock.isActionAuthRequired(hostActivity)) {
                                            LocketToggleView toggle = findToggleView(optRowRef[0]);
                                            if (toggle != null) {
                                                toggle.setChecked(!checked, false);
                                            }
                                            LocketAppLock.authenticateAction(
                                                    hostActivity,
                                                    "Modify App & chat lock",
                                                    () -> {
                                                        if (toggle != null) {
                                                            toggle.setChecked(checked, true);
                                                        }
                                                        LocketPatchesSettings.setOptionBoolean(hostActivity, option, checked);
                                                        createdGroup.refreshSummary(LocketPatchesSettings.formatFeatureOptionsSummary(currentFeature));
                                                    }
                                            );
                                            return;
                                        }
                                        LocketPatchesSettings.setOptionBoolean(hostActivity, option, checked);
                                        createdGroup.refreshSummary(LocketPatchesSettings.formatFeatureOptionsSummary(currentFeature));
                                    },
                                    restartHook
                            );
                            optRowRef[0] = optRow;
                            LocketToggleView optToggle = findToggleView(optRow);
                            if (optToggle != null) {
                                optionToggleViews.put(option, optToggle);
                            }
                        } else {
                            final TextView[] chipRef = new TextView[1];
                            boolean isEmoji = option.type == LocketPatchOption.Type.EMOJI_TEXT;
                            Runnable openPicker = () -> new LocketOptionPickerDialog(
                                    hostActivity,
                                    theme,
                                    option,
                                    () -> {
                                        if (chipRef[0] != null) {
                                            chipRef[0].setText(LocketPatchesSettings.formatOptionValue(option));
                                        }
                                        createdGroup.refreshSummary(LocketPatchesSettings.formatFeatureOptionsSummary(currentFeature));
                                        if (currentFeature == LocketPatchFeature.ANTI_UNSEND && clearUnsentSubtitle != null) {
                                            clearUnsentSubtitle.setText(buildClearUnsentSubtitle());
                                        }
                                        if (restartHook != null) {
                                            restartHook.run();
                                        }
                                    }
                            ).show();
                            TextView chip = ui.addOptionValueRow(
                                    createdGroup.trayContainer,
                                    option.title,
                                    LocketPatchesSettings.formatOptionValue(option),
                                    isEmoji,
                                    () -> {
                                        if (currentFeature == LocketPatchFeature.APP_CHAT_LOCK
                                                && LocketAppLock.isActionAuthRequired(hostActivity)) {
                                            LocketAppLock.authenticateAction(
                                                    hostActivity,
                                                    "Modify App & chat lock",
                                                    openPicker
                                            );
                                            return;
                                        }
                                        openPicker.run();
                                    }
                            );
                            chipRef[0] = chip;
                            if (chip != null) {
                                optionValueChips.put(option, chip);
                            }
                        }
                    }
                    featureOptionGroups.put(currentFeature, createdGroup);
                }

                registerSearchEntry(
                        row,
                        group,
                        section.header + " " + feature.title + " " + feature.subtitle + " " + feature.mode.label,
                        optionKeywords.toString()
                );
            }
            if (card.getChildCount() > 0) {
                registerSearchSection(ui.addSection(content, section.header, card), card);
            }
        }

        // 4. Diagnostics
        LinearLayout diagCard = ui.buildCard();
        logModeChip = ui.addModeChoiceRow(
                diagCard,
                "ic_text",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Diagnostic logging",
                "Turn off bug logs completely or enable detailed runtime traces",
                LocketPatchFeature.ToggleMode.LIVE,
                LocketPatchesSettings.getLogMode().label,
                () -> LocketOptionPickerDialog.forLogMode(
                        hostActivity,
                        theme,
                        this::refreshLoggingUi
                ).show()
        );
        registerSearchEntry(
                (View) logModeChip.getParent(),
                null,
                "diagnostics diagnostic logging bug logs detailed runtime traces live",
                ""
        );
        exportLogSubtitle = ui.addActionRow(
                diagCard,
                "ic_nav_share",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "Export log",
                buildExportLogSubtitle(),
                LocketTheme.COLOR_WHITE,
                () -> LocketPatchesLogger.exportLog(hostActivity)
        );
        exportLogRow = (View) exportLogSubtitle.getParent().getParent();
        registerSearchEntry(exportLogRow, null, "diagnostics export log share crash history logcat", "");
        clearLogsSubtitle = ui.addActionRow(
                diagCard,
                "ic_delete",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "Clear saved logs",
                buildClearLogsSubtitle(),
                LocketTheme.COLOR_WHITE,
                this::clearSavedLogs
        );
        registerSearchEntry(
                (View) clearLogsSubtitle.getParent().getParent(),
                null,
                "diagnostics clear saved logs erase diagnostic history",
                ""
        );
        TextView copyDebugSubtitle = ui.addActionRow(
                diagCard,
                "ic_copy",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "Copy debug info",
                "Copy Locket version, patch version, and toggle states for issue reports",
                LocketTheme.COLOR_WHITE,
                this::copyDebugInfo
        );
        registerSearchEntry(
                (View) copyDebugSubtitle.getParent().getParent(),
                null,
                "diagnostics copy debug info version toggle states issue reports",
                ""
        );
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.REMOTE_CONFIG_EXPLORER)) {
            rcExplorerSubtitle = ui.addActionRow(
                    diagCard,
                    "ic_admin_panel_settings",
                    LocketTheme.COLOR_GOLD,
                    LocketTheme.COLOR_GOLD_TINT,
                    "Remote Config explorer",
                    buildRcExplorerSubtitle(),
                    LocketTheme.COLOR_WHITE,
                    () -> new LocketRemoteConfigDialog(
                            hostActivity,
                            theme,
                            () -> {
                                if (rcExplorerSubtitle != null) {
                                    rcExplorerSubtitle.setText(buildRcExplorerSubtitle());
                                }
                                showRestartBanner();
                            }
                    ).show()
            );
            View rcRow = (View) rcExplorerSubtitle.getParent().getParent();
            registerSearchEntry(
                    rcRow,
                    null,
                    "diagnostics remote config explorer firebase override keys",
                    "",
                    this::isRcExplorerLauncherActive
            );
        }
        registerSearchSection(ui.addSection(content, "DIAGNOSTICS", diagCard), diagCard);
        refreshLoggingUi();

        // 5. Actions
        LinearLayout actionsCard = ui.buildCard();
        TextView restartSubtitle = ui.addActionRow(
                actionsCard,
                "ic_refresh",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Restart Locket",
                "Apply pending JS toggle changes immediately",
                LocketTheme.COLOR_GOLD,
                this::restartApp
        );
        registerSearchEntry(
                (View) restartSubtitle.getParent().getParent(),
                null,
                "actions restart locket apply pending toggle changes",
                ""
        );
        TextView resetSubtitle = ui.addActionRow(
                actionsCard,
                "ic_close_v2",
                LocketTheme.COLOR_DANGER,
                LocketTheme.COLOR_DANGER_TINT,
                "Reset to defaults",
                "Restore all switches and options back to their default state",
                LocketTheme.COLOR_DANGER,
                () -> LocketAppLock.authenticateAction(
                        hostActivity,
                        "Reset to defaults",
                        () -> {
                            LocketPatchesSettings.resetToDefaults(hostActivity);
                            dismiss();
                            LocketPatchesEntry.show(hostActivity);
                        }
                )
        );
        registerSearchEntry(
                (View) resetSubtitle.getParent().getParent(),
                null,
                "actions reset to defaults restore switches options default",
                ""
        );
        registerSearchSection(ui.addSection(content, "ACTIONS", actionsCard), actionsCard);

        // 6. Credits
        LinearLayout creditsCard = ui.buildCard();
        View githubRow = ui.addCreditRow(
                creditsCard,
                LocketBrandIcons.buildGitHubDrawable(LocketTheme.COLOR_GOLD),
                LocketTheme.COLOR_GOLD_TINT,
                "GitHub",
                GITHUB_REPO_LABEL + " — source code, releases & issues",
                "ic_chevron_right",
                () -> openExternalUrl(GITHUB_REPO_URL, "GitHub URL"),
                () -> copyTextWithToast("Akira Patches GitHub", GITHUB_REPO_URL, "Copied GitHub URL")
        );
        registerSearchEntry(
                githubRow,
                null,
                "credits about author github repo repository source code releases issues ryuuseiakira locket-patches",
                ""
        );
        View discordRow = ui.addCreditRow(
                creditsCard,
                LocketBrandIcons.buildDiscordDrawable(LocketTheme.COLOR_WHITE),
                LocketTheme.COLOR_WHITE_08,
                "Discord",
                "@" + DISCORD_USERNAME + " — tap to copy username",
                "ic_copy",
                this::copyAndOpenDiscord,
                () -> copyTextWithToast(
                        "Discord username",
                        DISCORD_USERNAME,
                        "Copied Discord username: " + DISCORD_USERNAME
                )
        );
        registerSearchEntry(
                discordRow,
                null,
                "credits about author contact discord username " + DISCORD_USERNAME + " 4k1ra1310 akira",
                ""
        );
        View kazexorRow = ui.addCreditRow(
                creditsCard,
                LocketBrandIcons.buildGitHubDrawable(LocketTheme.COLOR_WHITE),
                LocketTheme.COLOR_WHITE_08,
                KAZEXOR_REPO_LABEL,
                "Community Locket patches, hardening & research (GPL-3.0)",
                "ic_chevron_right",
                () -> openExternalUrl(KAZEXOR_REPO_URL, KAZEXOR_REPO_LABEL),
                () -> copyTextWithToast(KAZEXOR_REPO_LABEL, KAZEXOR_REPO_URL, "Copied " + KAZEXOR_REPO_LABEL + " URL")
        );
        registerSearchEntry(
                kazexorRow,
                null,
                "credits kazexor k4z3x0r toidicakhia morphe-app-patches github gpl hardening",
                ""
        );
        View toidicakhiaRow = ui.addCreditRow(
                creditsCard,
                LocketBrandIcons.buildGitHubDrawable(LocketTheme.COLOR_WHITE),
                LocketTheme.COLOR_WHITE_08,
                TOIDICAKHIA_REPO_LABEL,
                "Keep Deleted Lockets, Music & Holiday Captions, Gold Colour, Custom Font, Mic, 10 MiB video & @username research (GPL-3.0)",
                "ic_chevron_right",
                () -> openExternalUrl(TOIDICAKHIA_REPO_URL, TOIDICAKHIA_REPO_LABEL),
                () -> copyTextWithToast(
                        TOIDICAKHIA_REPO_LABEL,
                        TOIDICAKHIA_REPO_URL,
                        "Copied " + TOIDICAKHIA_REPO_LABEL + " URL"
                )
        );
        registerSearchEntry(
                toidicakhiaRow,
                null,
                "credits kazexor k4z3x0r toidicakhia morphe-app-patches github gpl mic video 10mib username fhd zsl deleted lockets holiday music caption gold color custom font",
                ""
        );
        registerSearchSection(ui.addSection(content, "CREDITS", creditsCard), creditsCard);

        applyPausedVisualState(LocketPatchesSettings.isPaused());

        emptySearchView = buildEmptySearchState();
        emptySearchView.setVisibility(View.GONE);
        content.addView(emptySearchView);

        TextView legend = new TextView(hostActivity);
        legend.setText("LIVE = instant  •  RESTART = tap Restart  •  PATCH-TIME = baked into APK");
        legend.setTextColor(LocketTheme.COLOR_WHITE_50);
        legend.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        legend.setTypeface(theme.fontMedium);
        legend.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams legendLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        legendLp.topMargin = theme.dp(18);
        legend.setLayoutParams(legendLp);
        this.legendView = legend;
        content.addView(legend);

        TextView footer = new TextView(hostActivity);
        footer.setText(
                "Akira Patches v" + BuildConfig.BUNDLE_VERSION
                        + "  •  Locket " + LocketPatchesSettings.getLocketVersion(hostActivity)
                        + "  •  " + LocketPatchesSettings.getAppliedPatchCount()
                        + " patches"
        );
        footer.setTextColor(LocketTheme.COLOR_WHITE_50);
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        footer.setTypeface(theme.fontSemibold);
        footer.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footerLp.topMargin = theme.dp(6);
        footer.setLayoutParams(footerLp);
        content.addView(footer);

        scrollView.addView(content);
        sheet.addView(scrollView);
        backdrop.addView(sheet);
        setContentView(backdrop);
        backdrop.requestApplyInsets();
    }

    private View buildSearchBar() {
        LinearLayout bar = new LinearLayout(hostActivity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(theme.dp(12), theme.dp(2), theme.dp(8), theme.dp(2));
        final GradientDrawable barBg = new GradientDrawable();
        barBg.setColor(LocketTheme.COLOR_CARD_BG);
        barBg.setCornerRadius(theme.dp(14));
        barBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        bar.setBackground(barBg);

        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.leftMargin = theme.dp(16);
        barLp.rightMargin = theme.dp(16);
        barLp.bottomMargin = theme.dp(10);
        bar.setLayoutParams(barLp);

        final ImageView searchIcon = ui.buildTintedIcon("ic_search", LocketTheme.COLOR_WHITE_50, theme.dp(16));
        if (searchIcon != null) {
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(theme.dp(16), theme.dp(16));
            iconLp.rightMargin = theme.dp(10);
            searchIcon.setLayoutParams(iconLp);
            bar.addView(searchIcon);
        }

        final EditText input = new EditText(hostActivity);
        input.setHint("Search patches, options, or actions...");
        input.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        input.setTextColor(LocketTheme.COLOR_WHITE);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        input.setTypeface(theme.fontMedium);
        input.setSingleLine(true);
        input.setBackground(null);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setPadding(0, theme.dp(9), theme.dp(6), theme.dp(9));
        input.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        input.setOnFocusChangeListener((v, hasFocus) -> {
            barBg.setStroke(theme.dp(1), hasFocus ? LocketTheme.COLOR_GOLD_STROKE : LocketTheme.COLOR_WHITE_08);
            if (searchIcon != null) {
                Drawable d = searchIcon.getDrawable();
                if (d != null) {
                    d.mutate().setColorFilter(
                            hasFocus ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE_50,
                            PorterDuff.Mode.SRC_IN
                    );
                }
            }
        });
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                hideSoftKeyboard(v);
                return true;
            }
            return false;
        });
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                applySearchFilter(s == null ? "" : s.toString());
            }
        });
        this.searchInput = input;
        bar.addView(input);

        View clearBtn = ui.buildIconBadge(
                "ic_close_v2", LocketTheme.COLOR_WHITE_60, LocketTheme.COLOR_WHITE_08, theme.dp(24), theme.dp(11));
        clearBtn.setVisibility(View.GONE);
        clearBtn.setOnClickListener(v -> clearSearch(true));
        this.searchClearBtn = clearBtn;
        bar.addView(clearBtn);

        return bar;
    }

    private View buildEmptySearchState() {
        LinearLayout card = ui.buildCard();
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(theme.dp(20), theme.dp(26), theme.dp(20), theme.dp(24));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = theme.dp(14);
        card.setLayoutParams(lp);

        View badge = ui.buildIconBadge(
                "ic_search", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT, theme.dp(42), theme.dp(20));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(theme.dp(42), theme.dp(42));
        badgeLp.bottomMargin = theme.dp(12);
        badge.setLayoutParams(badgeLp);
        card.addView(badge);

        TextView title = new TextView(hostActivity);
        title.setText("No matching settings");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        title.setTypeface(theme.fontBold);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        card.addView(title);

        TextView subtitle = new TextView(hostActivity);
        subtitle.setText("Try searching for another feature, option, or keyword");
        subtitle.setTextColor(LocketTheme.COLOR_WHITE_60);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        subtitle.setTypeface(theme.fontMedium);
        subtitle.setGravity(Gravity.CENTER_HORIZONTAL);
        subtitle.setPadding(0, theme.dp(4), 0, theme.dp(14));
        card.addView(subtitle);

        TextView clearBtn = new TextView(hostActivity);
        clearBtn.setText("Clear search");
        clearBtn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        clearBtn.setTypeface(theme.fontBold);
        clearBtn.setPadding(theme.dp(18), theme.dp(8), theme.dp(18), theme.dp(8));
        GradientDrawable btnBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{LocketTheme.COLOR_GOLD_LIGHT, LocketTheme.COLOR_GOLD}
        );
        btnBg.setCornerRadius(theme.dp(18));
        clearBtn.setBackground(btnBg);
        clearBtn.setOnClickListener(v -> clearSearch(true));
        card.addView(clearBtn);

        return card;
    }

    private void registerSearchEntry(
            View rowView,
            LocketSheetComponents.OptionGroupViews optionGroup,
            String primaryText,
            String subOptionsText
    ) {
        registerSearchEntry(rowView, optionGroup, primaryText, subOptionsText, null);
    }

    private void registerSearchEntry(
            View rowView,
            LocketSheetComponents.OptionGroupViews optionGroup,
            String primaryText,
            String subOptionsText,
            RowGate gate
    ) {
        if (rowView == null) {
            return;
        }
        String normPrimary = normalizeForSearch(primaryText);
        String normSub = normalizeForSearch(subOptionsText);
        searchEntries.add(new SearchEntry(rowView, optionGroup, normPrimary, normSub, gate));
    }

    private void registerSearchSection(TextView headerView, LinearLayout card) {
        if (headerView != null && card != null) {
            searchSections.add(new SearchSection(headerView, card));
        }
    }

    private void clearSearch(boolean dismissKeyboard) {
        if (searchInput != null) {
            searchInput.setText("");
            searchInput.clearFocus();
            if (dismissKeyboard) {
                hideSoftKeyboard(searchInput);
            }
        }
        if (sheetContainer != null) {
            sheetContainer.requestFocus();
        }
    }

    private void hideSoftKeyboard(View view) {
        try {
            InputMethodManager imm = (InputMethodManager) hostActivity
                    .getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null && view != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        } catch (RuntimeException ignored) {
            // Soft keyboard unavailable.
        }
    }

    private void refreshConditionalActionRows() {
        String currentQuery = (searchInput != null && searchInput.getText() != null)
                ? searchInput.getText().toString()
                : "";
        applySearchFilter(currentQuery, false);
    }

    private void applySearchFilter(String rawQuery) {
        applySearchFilter(rawQuery, true);
    }

    private void applySearchFilter(String rawQuery, boolean resetScroll) {
        String trimmed = normalizeForSearch(rawQuery);
        boolean filtering = !trimmed.isEmpty();
        if (searchClearBtn != null) {
            searchClearBtn.setVisibility(filtering ? View.VISIBLE : View.GONE);
        }

        String[] tokens = tokenizeQuery(trimmed);
        int visibleCount = 0;

        for (SearchEntry entry : searchEntries) {
            if (entry.gate != null && !entry.gate.isAllowed()) {
                entry.rowView.setVisibility(View.GONE);
                if (entry.optionGroup != null) {
                    entry.optionGroup.setSearchExpanded(false);
                    entry.optionGroup.setGroupVisible(false);
                }
                continue;
            }
            if (!filtering) {
                entry.rowView.setVisibility(View.VISIBLE);
                if (entry.optionGroup != null) {
                    entry.optionGroup.setSearchExpanded(false);
                    entry.optionGroup.setGroupVisible(true);
                }
                visibleCount++;
                continue;
            }
            boolean matchesCombined = matchesAllTokens(entry.primaryText, entry.subOptionsText, tokens);
            if (matchesCombined) {
                entry.rowView.setVisibility(View.VISIBLE);
                if (entry.optionGroup != null) {
                    boolean expandForSubOption = !entry.subOptionsText.isEmpty()
                            && matchesAnyToken(entry.subOptionsText, tokens);
                    entry.optionGroup.setGroupVisible(true);
                    entry.optionGroup.setSearchExpanded(expandForSubOption);
                }
                visibleCount++;
            } else {
                entry.rowView.setVisibility(View.GONE);
                if (entry.optionGroup != null) {
                    entry.optionGroup.setSearchExpanded(false);
                    entry.optionGroup.setGroupVisible(false);
                }
            }
        }

        for (SubGroup sg : subGroups) {
            boolean anyRowVisible = false;
            for (View row : sg.rows) {
                if (row != null && row.getVisibility() == View.VISIBLE) {
                    anyRowVisible = true;
                    break;
                }
            }
            sg.headerView.setVisibility(anyRowVisible ? View.VISIBLE : View.GONE);
        }

        for (SearchSection section : searchSections) {
            boolean hasVisible = ui.syncCardDividers(section.card);
            int vis = hasVisible ? View.VISIBLE : View.GONE;
            section.headerView.setVisibility(vis);
            section.card.setVisibility(vis);
        }

        if (emptySearchView != null) {
            emptySearchView.setVisibility(filtering && visibleCount == 0 ? View.VISIBLE : View.GONE);
        }
        if (legendView != null) {
            legendView.setVisibility(filtering ? View.GONE : View.VISIBLE);
        }
        if (resetScroll && contentScrollView != null) {
            contentScrollView.scrollTo(0, 0);
        }
    }

    /**
     * Normalizes text to lowercase ASCII with diacritics stripped (NFD decomposition + {@code đ}/{@code Đ}
     * mapped to {@code d}, {@code ×} to {@code x}, en/em dashes to {@code -}, collapsed whitespace runs,
     * and trimmed) for forgiving search matching.
     */
    static String normalizeForSearch(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        String lower = input.toLowerCase(Locale.US)
                .replace('\u0111', 'd')
                .replace('\u00D7', 'x')
                .replace('\u2013', '-')
                .replace('\u2014', '-');
        String nfd = Normalizer.normalize(lower, Normalizer.Form.NFD);
        StringBuilder out = new StringBuilder(nfd.length());
        boolean prevSpace = true;
        for (int i = 0; i < nfd.length(); i++) {
            char c = nfd.charAt(i);
            if (Character.getType(c) == Character.NON_SPACING_MARK) {
                continue;
            }
            if (Character.isWhitespace(c) || Character.isSpaceChar(c)) {
                if (!prevSpace) {
                    out.append(' ');
                    prevSpace = true;
                }
            } else {
                out.append(c);
                prevSpace = false;
            }
        }
        int len = out.length();
        if (len > 0 && out.charAt(len - 1) == ' ') {
            out.setLength(len - 1);
        }
        return out.toString();
    }

    /** Pure multi-token search matcher shared with deterministic JVM unit tests. */
    static String[] tokenizeQuery(String normalizedQuery) {
        if (normalizedQuery == null) {
            return new String[0];
        }
        String trimmed = normalizedQuery.trim();
        if (trimmed.isEmpty()) {
            return new String[0];
        }
        return trimmed.split("\\s+");
    }

    static boolean matchesAllTokens(String primaryText, String subOptionsText, String[] tokens) {
        if (tokens == null || tokens.length == 0) {
            return true;
        }
        String p = primaryText == null ? "" : primaryText;
        String s = subOptionsText == null ? "" : subOptionsText;
        for (String token : tokens) {
            if (!token.isEmpty() && !p.contains(token) && !s.contains(token)) {
                return false;
            }
        }
        return true;
    }

    static boolean matchesAnyToken(String text, String[] tokens) {
        if (text == null || text.isEmpty() || tokens == null || tokens.length == 0) {
            return false;
        }
        for (String token : tokens) {
            if (!token.isEmpty() && text.contains(token)) {
                return true;
            }
        }
        return false;
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(10), theme.dp(16), theme.dp(14));

        View logoBadge = ui.buildIconBadge(
                "ic_locket_logomark", LocketTheme.COLOR_GOLD, LocketTheme.COLOR_GOLD_TINT, theme.dp(34), theme.dp(19));
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(theme.dp(34), theme.dp(34));
        logoLp.rightMargin = theme.dp(12);
        logoBadge.setLayoutParams(logoLp);
        header.addView(logoBadge);

        TextView title = new TextView(hostActivity);
        title.setText("Akira Patches");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        title.setTypeface(theme.fontBold);
        title.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);

        headerPausedPill = ui.buildPill(
                "PAUSED",
                LocketTheme.COLOR_GOLD_TINT,
                LocketTheme.COLOR_GOLD
        );
        LinearLayout.LayoutParams pausedLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pausedLp.rightMargin = theme.dp(8);
        headerPausedPill.setLayoutParams(pausedLp);
        headerPausedPill.setVisibility(LocketPatchesSettings.isPaused() ? View.VISIBLE : View.GONE);
        header.addView(headerPausedPill);

        View closeBtn = ui.buildIconBadge(
                "ic_close_v2", LocketTheme.COLOR_WHITE, LocketTheme.COLOR_WHITE_08, theme.dp(34), theme.dp(16));
        closeBtn.setOnClickListener(v -> dismiss());
        header.addView(closeBtn);

        return header;
    }

    private View buildRestartBanner() {
        LinearLayout banner = new LinearLayout(hostActivity);
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(LocketTheme.COLOR_GOLD_BANNER);
        bg.setCornerRadius(theme.dp(16));
        bg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD_STROKE);
        banner.setBackground(bg);
        banner.setPadding(theme.dp(14), theme.dp(10), theme.dp(10), theme.dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = theme.dp(16);
        lp.rightMargin = theme.dp(16);
        lp.bottomMargin = theme.dp(8);
        banner.setLayoutParams(lp);

        TextView label = new TextView(hostActivity);
        label.setText("Restart Locket to apply changes");
        label.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        label.setTypeface(theme.fontSemibold);
        label.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        banner.addView(label);

        TextView btn = new TextView(hostActivity);
        btn.setText("Restart");
        btn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        btn.setTypeface(theme.fontBold);
        btn.setPadding(theme.dp(16), theme.dp(7), theme.dp(16), theme.dp(7));
        GradientDrawable btnBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{LocketTheme.COLOR_GOLD_LIGHT, LocketTheme.COLOR_GOLD}
        );
        btnBg.setCornerRadius(theme.dp(18));
        btn.setBackground(btnBg);
        btn.setOnClickListener(v -> restartApp());
        banner.addView(btn);

        return banner;
    }

    private static LocketToggleView findToggleView(View row) {
        if (row instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) row;
            for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                View child = vg.getChildAt(i);
                if (child instanceof LocketToggleView) {
                    return (LocketToggleView) child;
                }
            }
        }
        return null;
    }

    private void showRestartBanner() {
        LocketPatchesSettings.markPendingRestart();
        if (restartBanner != null) {
            restartBanner.setVisibility(View.VISIBLE);
        }
    }

    private void applyPausedVisualState(boolean paused) {
        if (headerPausedPill != null) {
            headerPausedPill.setVisibility(paused ? View.VISIBLE : View.GONE);
        }
        float targetAlpha = paused ? 0.45f : 1.0f;
        for (View row : pauseAffectedRows) {
            row.setAlpha(targetAlpha);
        }
        for (LocketPatchFeature feature : featureOptionGroups.keySet()) {
            updateFeatureOptionRowStates(feature);
        }
        updateViewfinderIconsGroupState();
        refreshConditionalActionRows();
    }

    private void addViewfinderIconToggleRow(
            final LocketSheetComponents.OptionGroupViews group,
            final LocketPatchOption option,
            String label,
            StringBuilder keywords
    ) {
        keywords.append(' ').append(label)
                .append(' ').append(option.title)
                .append(' ').append(option.subtitle);
        View optRow = ui.addOptionToggleRow(
                group.trayContainer,
                label,
                option.subtitle,
                LocketPatchesSettings.getOptionBoolean(option),
                checked -> {
                    LocketPatchesSettings.setOptionBoolean(hostActivity, option, checked);
                    group.refreshSummary(buildViewfinderIconsSummary());
                },
                null
        );
        LocketToggleView optToggle = findToggleView(optRow);
        if (optToggle != null) {
            optionToggleViews.put(option, optToggle);
        }
    }

    private void syncViewfinderIconTogglesUi() {
        LocketPatchOption[] iconOpts = {
                LocketPatchOption.GRID_QUICK_TOGGLE,
                LocketPatchOption.TIMER_QUICK_TOGGLE,
                LocketPatchOption.MIC_QUICK_TOGGLE,
                LocketPatchOption.EXPOSURE_QUICK_TOGGLE,
        };
        for (LocketPatchOption opt : iconOpts) {
            LocketToggleView toggle = optionToggleViews.get(opt);
            if (toggle != null) {
                toggle.setChecked(LocketPatchesSettings.getOptionBoolean(opt), false);
            }
        }
        if (viewfinderIconsOptionGroup != null) {
            viewfinderIconsOptionGroup.refreshSummary(buildViewfinderIconsSummary());
        }
    }

    private void updateViewfinderIconsGroupState() {
        if (viewfinderIconsOptionGroup == null) {
            return;
        }
        boolean active = !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isViewfinderIconsVisible();
        viewfinderIconsOptionGroup.setActive(active);
    }

    private String buildViewfinderIconsSummary() {
        StringBuilder sb = new StringBuilder(48);
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_GRID_OVERLAY)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.GRID_QUICK_TOGGLE)) {
            sb.append("Grid");
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.VOLUME_ZOOM_AND_TIMER)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.TIMER_QUICK_TOGGLE)) {
            if (sb.length() > 0) {
                sb.append(" \u00B7 ");
            }
            sb.append("Timer");
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.MICROPHONE_AUDIO)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.MIC_QUICK_TOGGLE)) {
            if (sb.length() > 0) {
                sb.append(" \u00B7 ");
            }
            sb.append("Mic");
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_EXPOSURE_FOCUS)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.EXPOSURE_QUICK_TOGGLE)) {
            if (sb.length() > 0) {
                sb.append(" \u00B7 ");
            }
            sb.append("EV");
        }
        return sb.length() > 0 ? sb.toString() : "All buttons hidden";
    }

    private boolean isFriendMuteLauncherActive() {
        return (LocketPatchesSettings.isApplied(LocketPatchFeature.LOCAL_FRIEND_MUTE)
                && LocketPatchesSettings.isActive(LocketPatchFeature.LOCAL_FRIEND_MUTE))
                || (LocketPatchesSettings.isApplied(LocketPatchFeature.FRIEND_NOTIF_MUTE)
                && LocketPatchesSettings.isActive(LocketPatchFeature.FRIEND_NOTIF_MUTE));
    }

    private boolean isBulkSaveLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.BULK_SAVE_MOMENTS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.BULK_SAVE_MOMENTS);
    }

    private boolean isChatExportLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.CHAT_EXPORT)
                && LocketPatchesSettings.isActive(LocketPatchFeature.CHAT_EXPORT);
    }

    private boolean isWeatherSpooferLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.WEATHER_LOCATION_SPOOFER)
                && !LocketPatchesSettings.isPaused();
    }

    private boolean isVipAutoSaveLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.BULK_SAVE_MOMENTS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.BULK_SAVE_MOMENTS);
    }

    private boolean isCustomCaptionsLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.UNLOCK_OVERLAYS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.UNLOCK_OVERLAYS);
    }

    private boolean isClearUnsentLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.ANTI_UNSEND)
                && LocketPatchesSettings.isActive(LocketPatchFeature.ANTI_UNSEND);
    }

    private boolean isRcExplorerLauncherActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.REMOTE_CONFIG_EXPLORER)
                && LocketPatchesSettings.isActive(LocketPatchFeature.REMOTE_CONFIG_EXPLORER);
    }

    private String buildCustomCaptionsSubtitle() {
        int userCount = LocketCaptionPresets.parseCustomCards(
                LocketPatchesSettings.getCustomCaptionsSpec()).size();
        int patchCount = LocketCaptionPresets.parseCustomCards(
                LocketCaptionPresets.getPatchCustomPresets()).size();
        if (userCount <= 0 && patchCount <= 0) {
            return "Create or edit your own emoji & gradient caption cards (up to 16)";
        }
        if (patchCount <= 0) {
            return userCount + (userCount == 1 ? " custom card saved — tap to edit" : " custom cards saved — tap to edit");
        }
        if (userCount <= 0) {
            return patchCount + (patchCount == 1 ? " patch-time card active — tap to add yours" : " patch-time cards active — tap to add yours");
        }
        return userCount + (userCount == 1 ? " custom card" : " custom cards")
                + " + " + patchCount + " patch-time — tap to edit";
    }

    private String buildSpooferStudioSubtitle() {
        String loc = LocketPatchesSettings.getExtraString(LocketOverlaySpooferDialog.PREF_SPOOF_LOC_NAME, "Tokyo");
        if (loc == null || loc.trim().isEmpty()) {
            loc = "Tokyo";
        }
        boolean enabled = LocketPatchesSettings.isEnabled(LocketPatchFeature.WEATHER_LOCATION_SPOOFER);
        return (enabled ? "ON" : "OFF") + " \u00B7 " + loc
                + (enabled ? " — tap to toggle or edit" : " — tap to enable or edit");
    }

    private String buildVipAutoSaveSubtitle() {
        int vips = LocketVipStore.getVipCount();
        int saved = LocketVipStore.getSavedVipCount();
        return vips + (vips == 1 ? " VIP friend" : " VIP friends")
                + " · " + saved + (saved == 1 ? " moment archived" : " moments archived");
    }

    private String buildFriendMuteSubtitle() {
        int feedCount = LocketFriendMuteStore.getFeedMutedCount(hostActivity);
        int notifCount = LocketFriendMuteStore.getNotifMutedCount(hostActivity);
        if (feedCount == 0 && notifCount == 0) {
            return "No friends muted — tap to mute feed moments or notifications";
        }
        return feedCount + " feed muted · " + notifCount + " notif muted — tap to manage";
    }

    private void openFriendMuteDialog() {
        final int prevFeedCount = LocketFriendMuteStore.getFeedMutedCount(hostActivity);
        final String prevFeedSnapshot = LocketFriendMuteStore.buildFeedMutedUidsStartupJson();
        LocketFriendMuteDialog.show(hostActivity, () -> {
            if (friendMuteSubtitle != null) {
                friendMuteSubtitle.setText(buildFriendMuteSubtitle());
            }
            int newFeedCount = LocketFriendMuteStore.getFeedMutedCount(hostActivity);
            String newFeedSnapshot = LocketFriendMuteStore.buildFeedMutedUidsStartupJson();
            boolean feedChanged = newFeedCount != prevFeedCount
                    || !String.valueOf(prevFeedSnapshot).equals(String.valueOf(newFeedSnapshot));
            if (LocketPatchesSettings.isPendingRestart()
                    || (feedChanged
                    && LocketPatchesSettings.isApplied(LocketPatchFeature.LOCAL_FRIEND_MUTE)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.LOCAL_FRIEND_MUTE))) {
                showRestartBanner();
            }
        });
    }

    private String buildBulkSaveSubtitle() {
        int saved = LocketBulkSaveManager.getSavedCount(hostActivity);
        if (saved <= 0) {
            return "No moments saved yet — tap to batch-download to DCIM/Locket";
        }
        return saved + (saved == 1 ? " saved moment" : " saved moments")
                + " in ledger — tap to batch-download";
    }

    private void updateFeatureOptionRowStates(LocketPatchFeature feature) {
        LocketSheetComponents.OptionGroupViews group = featureOptionGroups.get(feature);
        if (group == null) {
            return;
        }
        // Default-OFF features with sub-options stay interactive while unpaused so users can
        // configure details before arming the parent toggle.
        boolean active = !feature.isToggleable()
                || (!LocketPatchesSettings.isPaused()
                && (!feature.defaultEnabled || LocketPatchesSettings.isEnabled(feature)));
        group.setActive(active);
    }

    private String buildClearUnsentSubtitle() {
        LocketUnsentStore.Stats stats = LocketUnsentStore.getStats();
        int deletedLockets = LocketDeletedMomentsStore.getCount();
        if (stats.unsentCount == 0 && stats.cachedCount == 0 && deletedLockets == 0) {
            return "No saved unsent messages or deleted Locket markers on disk";
        }
        StringBuilder sb = new StringBuilder();
        if (stats.unsentCount > 0 || stats.cachedCount > 0) {
            String sizeStr;
            if (stats.fileBytes < 1024L) {
                sizeStr = stats.fileBytes + " B";
            } else {
                sizeStr = String.format(Locale.US, "%.1f KB", stats.fileBytes / 1024.0);
            }
            sb.append(stats.unsentCount).append(" unsent");
            if (stats.convCount > 0) {
                sb.append(" across ").append(stats.convCount)
                        .append(stats.convCount == 1 ? " chat" : " chats");
            }
            if (stats.cachedCount > 0) {
                sb.append(" \u00B7 ").append(stats.cachedCount).append(" cached");
            }
            sb.append(" (").append(sizeStr).append(')');
        }
        if (deletedLockets > 0) {
            if (sb.length() > 0) {
                sb.append(" \u00B7 ");
            }
            sb.append(deletedLockets)
                    .append(deletedLockets == 1 ? " deleted Locket" : " deleted Lockets");
        }
        sb.append(" \u2014 tap to erase");
        return sb.toString();
    }

    private void confirmClearSavedUnsent() {
        LocketUnsentStore.Stats stats = LocketUnsentStore.getStats();
        int deletedLockets = LocketDeletedMomentsStore.getCount();
        if (stats.unsentCount == 0 && stats.cachedCount == 0 && deletedLockets == 0) {
            Toast.makeText(
                    hostActivity,
                    "No saved unsent messages or deleted Locket markers to clear",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }
        ui.showConfirmSheet(
                hostActivity,
                "Clear saved unsent messages?",
                "This erases all locally saved 1-on-1 DM unsent messages, vault cache, and deleted Locket badge markers from disk. Group chat history is unaffected.",
                "Clear",
                true,
                "Cancel",
                () -> {
                    LocketUnsentStore.clearAll();
                    LocketDeletedMomentsStore.clearAll();
                    if (clearUnsentSubtitle != null) {
                        clearUnsentSubtitle.setText(buildClearUnsentSubtitle());
                    }
                    showRestartBanner();
                    Toast.makeText(
                            hostActivity,
                            "Cleared saved unsent messages & deleted Locket markers",
                            Toast.LENGTH_SHORT
                    ).show();
                }
        );
    }

    private String buildRcExplorerSubtitle() {
        int count = LocketRemoteConfigStore.getOverrideCount();
        if (count == 0) {
            return "Browse & override live Firebase Remote Config keys";
        }
        return count + (count == 1 ? " active override" : " active overrides")
                + " — tap to browse or edit";
    }

    private String buildExportLogSubtitle() {
        LocketPatchesLogger.LogMode mode = LocketPatchesSettings.getLogMode();
        if (mode == LocketPatchesLogger.LogMode.OFF) {
            return "Enable diagnostic logging above to record & export logs";
        }
        if (mode == LocketPatchesLogger.LogMode.DETAILED) {
            return "Save & share verbose hook, bridge, video & crash traces";
        }
        return "Save & share diagnostic log, toggle states, crash history, and recent logcat";
    }

    private String buildClearLogsSubtitle() {
        if (LocketPatchesSettings.getLogMode() == LocketPatchesLogger.LogMode.OFF) {
            return "Logging disabled — no bug logs stored";
        }
        return LocketPatchesLogger.formatSavedLogSize() + " — erase local diagnostic history";
    }

    private void refreshLoggingUi() {
        LocketPatchesLogger.LogMode mode = LocketPatchesSettings.getLogMode();
        if (logModeChip != null) {
            logModeChip.setText(mode.label);
        }
        if (exportLogSubtitle != null) {
            exportLogSubtitle.setText(buildExportLogSubtitle());
        }
        if (exportLogRow != null) {
            exportLogRow.setAlpha(mode == LocketPatchesLogger.LogMode.OFF ? 0.45f : 1.0f);
        }
        if (clearLogsSubtitle != null) {
            clearLogsSubtitle.setText(buildClearLogsSubtitle());
        }
    }

    private void clearSavedLogs() {
        LocketPatchesLogger.clearLogs(() -> hostActivity.runOnUiThread(() -> {
            if (hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                return;
            }
            if (clearLogsSubtitle != null) {
                clearLogsSubtitle.setText(buildClearLogsSubtitle());
            }
            Toast.makeText(hostActivity, "Cleared saved logs", Toast.LENGTH_SHORT).show();
        }));
    }

    private void copyDebugInfo() {
        copyTextWithToast(
                "Akira Patches Debug Info",
                LocketPatchesSettings.buildDebugSummary(hostActivity),
                "Copied debug info"
        );
    }

    private void copyTextWithToast(String clipLabel, String text, String toastMessage) {
        try {
            ClipboardManager clipboard = (ClipboardManager) hostActivity
                    .getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText(clipLabel, text));
                if (toastMessage != null && !toastMessage.isEmpty()) {
                    Toast.makeText(hostActivity, toastMessage, Toast.LENGTH_SHORT).show();
                }
            }
        } catch (RuntimeException ignored) {
            // Clipboard unavailable in restricted context.
        }
    }

    private void openExternalUrl(String url, String fallbackLabel) {
        try {
            Intent viewIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            hostActivity.startActivity(viewIntent);
        } catch (RuntimeException ex) {
            LocketPatchesLogger.warn("Dialog", "Unable to open external URL (" + url + "): " + ex.getMessage());
            copyTextWithToast(fallbackLabel, url, "No browser found — copied " + fallbackLabel);
        }
    }

    private void copyAndOpenDiscord() {
        copyTextWithToast(
                "Discord username",
                DISCORD_USERNAME,
                "Copied Discord username: " + DISCORD_USERNAME
        );
        try {
            Intent discordIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(DISCORD_APP_URI));
            hostActivity.startActivity(discordIntent);
        } catch (RuntimeException ignored) {
            // Discord app not installed; username is already on the clipboard with a toast confirmation.
        }
    }

    private void restartApp() {
        LocketPatchesLogger.info("Dialog", "User triggered Restart Locket");
        LocketPatchesSettings.clearPendingRestart();
        dismiss();
        Intent launch = hostActivity.getPackageManager()
                .getLaunchIntentForPackage(hostActivity.getPackageName());
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            hostActivity.startActivity(launch);
        }
        hostActivity.finishAffinity();
        Process.killProcess(Process.myPid());
    }

    private void attachSwipeToDismiss(View handle) {
        final int dismissThreshold = theme.dp(110);
        handle.setOnTouchListener((v, event) -> {
            if (sheetContainer == null) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    dragStartRawY = event.getRawY();
                    isDraggingSheet = false;
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    float dy = event.getRawY() - dragStartRawY;
                    if (dy > theme.dp(6)) {
                        isDraggingSheet = true;
                    }
                    if (isDraggingSheet) {
                        sheetContainer.setTranslationY(Math.max(0f, dy));
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    if (!isDraggingSheet) {
                        return false;
                    }
                    float dy = Math.max(0f, event.getRawY() - dragStartRawY);
                    isDraggingSheet = false;
                    if (dy >= dismissThreshold) {
                        sheetContainer.animate()
                                .translationY(sheetContainer.getHeight())
                                .alpha(0f)
                                .setDuration(180L)
                                .setInterpolator(new DecelerateInterpolator())
                                .withEndAction(this::dismiss)
                                .start();
                    } else {
                        sheetContainer.animate()
                                .translationY(0f)
                                .setDuration(180L)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                    }
                    return true;
                }
                default:
                    return false;
            }
        });
    }
}
