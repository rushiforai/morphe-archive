package dev.vortexnode.sbrowserx.extension.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import dev.vortexnode.sbrowserx.extension.SBrowserXCrxInstaller;
import dev.vortexnode.sbrowserx.extension.SBrowserXGoogleTranslator;
import dev.vortexnode.sbrowserx.extension.SBrowserXHooks;
import dev.vortexnode.sbrowserx.extension.SBrowserXLogManager;
import dev.vortexnode.sbrowserx.extension.SBrowserXRestartManager;
import dev.vortexnode.sbrowserx.extension.SBrowserXPrefs;
import dev.vortexnode.sbrowserx.extension.SBrowserXSearchEngineManager;
import dev.vortexnode.sbrowserx.extension.SBrowserXStrings;
import dev.vortexnode.sbrowserx.extension.SBrowserXUpdateDialog;
import dev.vortexnode.sbrowserx.extension.SBrowserXWebRtcManager;

public final class SBrowserXSettingsActivity extends Activity {
    private static final int TEAL_DOT_COLOR = 0xFF00BFA5;
    private static final int ONEUI_BLUE = 0xFF387AFF;
    private static final int REQ_PICK_EXTENSION = 4101;

    private TextView webrtcSummaryView;
    private TextView gtransSummaryView;
    private TextView extDlSummaryView;
    private CompoundButton extDlImagesSwitch;
    private CompoundButton darkBrightSwitch;
    private CompoundButton forceDarkSwitch;
    private TextView compactBtnSummaryView;
    private TextView daysValueView;
    private TextView blurLevelValueView;
    private LinearLayout blurLevelRow;
    private TextView urlBlurLevelValueView;
    private LinearLayout urlBlurLevelRow;
    private TextView compactBlurLevelValueView;
    private LinearLayout compactBlurLevelRow;
    private TextView moreMenuBlurLevelValueView;
    private LinearLayout moreMenuBlurLevelRow;
    private TextView extPopupBlurLevelValueView;
    private LinearLayout extPopupBlurLevelRow;
    private View extInstallDot, extPackDot, webrtcDot, fingerprintDot, hideAdsDot, gtransDot, extDlDot, startPageDot, amoledDot, forceDarkDot, blurDot, moreMenuBlurDot, extPopupBlurDot, forceReaderDot, closeLastTabDot, perSiteZoomDot, tabsLongPressDot, debugLogsDot;
    private ScrollView mainScrollView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SBrowserXPrefs.init(this);

        boolean night = SBrowserXHooks.isBrowserNightMode(this);
        boolean amoled = night && SBrowserXPrefs.isAmoledBlackEnabled(this);

        int bgColor = amoled ? 0xFF000000 : (night ? 0xFF0D0D10 : 0xFFF2F2F7);
        int cardColor = amoled ? 0xFF121216 : (night ? 0xFF1C1C22 : 0xFFFFFFFF);
        int textPrimary = night ? 0xFFF5F5F7 : 0xFF111111;
        int textSecondary = night ? 0xFFA2A2AD : 0xFF63636B;
        int accent = ONEUI_BLUE;
        int dialogTheme = night
                ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;

        if (getWindow() != null) {
            getWindow().setStatusBarColor(bgColor);
            getWindow().setNavigationBarColor(bgColor);
        }

        ScrollView scroll = new ScrollView(this);
        this.mainScrollView = scroll;
        scroll.setBackgroundColor(bgColor);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        applyOneUiEdgeToEdgePadding(root, dp(16), dp(14), dp(16), dp(36));

        // One UI 8 Top Bar with circular '<' back button
        LinearLayout hubHeader = buildOneUiHeader(this, SBrowserXStrings.get(SBrowserXStrings.TITLE_HUB), night, textPrimary, v -> finish());
        TextView heartBtn = new TextView(this);
        heartBtn.setText("\u2665");
        heartBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
        heartBtn.setTextColor(night ? 0xFFFF6B6B : 0xFFE11D48);
        heartBtn.setGravity(Gravity.CENTER);
        TypedValue hRipple = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, hRipple, true);
        if (hRipple.resourceId != 0) heartBtn.setBackgroundResource(hRipple.resourceId);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(dp(38), dp(38));
        hlp.rightMargin = dp(4);
        heartBtn.setOnClickListener(v -> dev.vortexnode.sbrowserx.extension.SBrowserXSupportDialog.show(this, this::refreshDynamicViews));
        int insertIdx = Math.max(0, hubHeader.getChildCount() - 1);
        hubHeader.addView(heartBtn, insertIdx, hlp);
        root.addView(hubHeader);

        // --- Extensions (user-requested order: 1. Pack, 2. Manage, 3. CWS, 4. Install from file) ---
        root.addView(sectionHeader(SBrowserXStrings.get(SBrowserXStrings.CAT_EXTENSIONS), textSecondary));
        LinearLayout extCard = card(cardColor);
        extPackDot = createTealDot();
        addActionRow(extCard, SBrowserXStrings.get(SBrowserXStrings.EXT_PACK_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.EXT_PACK_SUMMARY),
                textPrimary, textSecondary, extPackDot, v -> showRecommendedPackDialog(dialogTheme));
        extCard.addView(divider(night));
        addActionRow(extCard, SBrowserXStrings.get(SBrowserXStrings.EXT_MANAGE_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.EXT_MANAGE_SUMMARY),
                textPrimary, textSecondary, null, v -> SBrowserXHooks.openNativeExtensionsActivity(this));
        extCard.addView(divider(night));
        addActionRow(extCard, SBrowserXStrings.get(SBrowserXStrings.EXT_OPEN_CWS),
                SBrowserXStrings.get(SBrowserXStrings.EXT_OPEN_CWS_SUMMARY),
                textPrimary, textSecondary, null, v -> openWebUrlInSelf("https://chromewebstore.google.com/category/extensions"));
        extCard.addView(divider(night));
        extInstallDot = createTealDot();
        addActionRow(extCard, SBrowserXStrings.get(SBrowserXStrings.EXT_INSTALL_FILE),
                SBrowserXStrings.get(SBrowserXStrings.EXT_INSTALL_FILE_SUMMARY),
                textPrimary, textSecondary, extInstallDot, v -> launchFilePicker());
        root.addView(extCard);

        // --- Privacy & Security ---
        root.addView(sectionHeader(SBrowserXStrings.get(SBrowserXStrings.CAT_PRIVACY), textSecondary));
        LinearLayout privacyCard = card(cardColor);
        webrtcDot = createTealDot();
        webrtcSummaryView = addActionRow(privacyCard, SBrowserXStrings.get(SBrowserXStrings.WEBRTC_TITLE),
                SBrowserXStrings.webrtcLabel(SBrowserXPrefs.getWebRtcPolicy(this)),
                textPrimary, textSecondary, webrtcDot,
                v -> startActivity(new Intent(this, SBrowserXWebRtcDialogActivity.class)));
        privacyCard.addView(divider(night));
        fingerprintDot = createTealDot();
        addSwitchRow(privacyCard, SBrowserXStrings.get(SBrowserXStrings.FINGERPRINT_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.FINGERPRINT_SUMMARY),
                SBrowserXPrefs.isFingerprintProtectionEnabled(this), night, textPrimary, textSecondary, fingerprintDot,
                (btn, checked) -> {
                    SBrowserXPrefs.setFingerprintProtectionEnabled(this, checked);
                    SBrowserXWebRtcManager.applyToProfile(this);
                    refreshDynamicViews();
                });

        root.addView(privacyCard);

        // --- Card A: Assistant & Translate ---
        root.addView(sectionHeader(SBrowserXStrings.get(SBrowserXStrings.CAT_ASSIST_TRANSLATE), textSecondary));
        LinearLayout assistCard = card(cardColor);
        addActionRow(assistCard, SBrowserXStrings.get(SBrowserXStrings.ASSIST_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.ASSIST_SUMMARY),
                textPrimary, textSecondary, null,
                v -> startActivity(new Intent(this, SBrowserXBrowsingAssistActivity.class)));
        assistCard.addView(divider(night));
        gtransDot = createTealDot();
        gtransSummaryView = addActionRow(assistCard, SBrowserXStrings.get(SBrowserXStrings.GTRANS_SETTINGS_TITLE),
                buildTranslateSummary(),
                textPrimary, textSecondary, gtransDot,
                v -> startActivity(new Intent(this, SBrowserXTranslateSettingsActivity.class)));
        root.addView(assistCard);

        // --- Card B: Downloads & Tabs ---
        root.addView(sectionHeader(SBrowserXStrings.get(SBrowserXStrings.CAT_DOWNLOADS_TABS), textSecondary));
        LinearLayout dlTabsCard = card(cardColor);
        extDlDot = createTealDot();
        extDlSummaryView = addActionRow(dlTabsCard, SBrowserXStrings.get(SBrowserXStrings.EXT_DL_TITLE),
                SBrowserXHooks.getExternalDownloaderSummary(this),
                textPrimary, textSecondary, extDlDot,
                v -> startActivity(new Intent(this, SBrowserXExternalDownloaderDialogActivity.class)));
        dlTabsCard.addView(divider(night));
        extDlImagesSwitch = addSwitchRow(dlTabsCard, SBrowserXStrings.get(SBrowserXStrings.EXT_DL_IMAGES_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.EXT_DL_IMAGES_SUMMARY),
                SBrowserXPrefs.isExternalDownloaderImagesEnabled(this), night, textPrimary, textSecondary, null,
                (btn, checked) -> {
                    SBrowserXPrefs.setExternalDownloaderImagesEnabled(this, checked);
                    refreshDynamicViews();
                });
        dlTabsCard.addView(divider(night));
        addSwitchRow(dlTabsCard, SBrowserXStrings.get(SBrowserXStrings.UNLIMITED_TABS_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.UNLIMITED_TABS_SUMMARY),
                SBrowserXPrefs.isUnlimitedTabsEnabled(this), night, textPrimary, textSecondary, null,
                (btn, checked) -> SBrowserXPrefs.setUnlimitedTabsEnabled(this, checked));
        dlTabsCard.addView(divider(night));
        addSwitchRow(dlTabsCard, SBrowserXStrings.get(SBrowserXStrings.TEXT_REFLOW_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.TEXT_REFLOW_SUMMARY),
                SBrowserXPrefs.isTextReflowOnZoomEnabled(this), night, textPrimary, textSecondary, null,
                (btn, checked) -> SBrowserXPrefs.setTextReflowOnZoomEnabled(this, checked));
        dlTabsCard.addView(divider(night));
        forceReaderDot = createTealDot();
        addSwitchRow(dlTabsCard, SBrowserXStrings.get(SBrowserXStrings.FORCE_READER_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.FORCE_READER_SUMMARY),
                SBrowserXPrefs.isForceReaderModeEnabled(this), night, textPrimary, textSecondary, forceReaderDot,
                (btn, checked) -> {
                    SBrowserXPrefs.setForceReaderModeEnabled(this, checked);
                    refreshDynamicViews();
                });
        dlTabsCard.addView(divider(night));
        closeLastTabDot = createTealDot();
        addSwitchRow(dlTabsCard, SBrowserXStrings.get(SBrowserXStrings.CLOSE_LAST_TAB_SP_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.CLOSE_LAST_TAB_SP_SUMMARY),
                SBrowserXPrefs.isCloseLastTabStartPageEnabled(this), night, textPrimary, textSecondary, closeLastTabDot,
                (btn, checked) -> {
                    SBrowserXPrefs.setCloseLastTabStartPageEnabled(this, checked);
                    refreshDynamicViews();
                });
        dlTabsCard.addView(divider(night));
        perSiteZoomDot = createTealDot();
        addSwitchRow(dlTabsCard, SBrowserXStrings.get(SBrowserXStrings.PER_SITE_ZOOM_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.PER_SITE_ZOOM_SUMMARY),
                SBrowserXPrefs.isPerSiteZoomEnabled(this), night, textPrimary, textSecondary, perSiteZoomDot,
                (btn, checked) -> {
                    SBrowserXPrefs.setPerSiteZoomEnabled(this, checked);
                    refreshDynamicViews();
                });
        dlTabsCard.addView(divider(night));
        boolean isRuLang = "ru".equalsIgnoreCase(SBrowserXStrings.getAppLang(this));
        addActionRow(dlTabsCard,
                isRuLang ? "Поисковые системы" : "Search engines",
                isRuLang ? "Brave, Ecosia, Kagi, Perplexity, Mojeek, MetaGer + добавить свой (%s)"
                        : "Brave, Ecosia, Kagi, Perplexity, Mojeek, MetaGer + add custom (%s)",
                textPrimary, textSecondary, null,
                v -> showCustomSearchEnginesDialog());
        root.addView(dlTabsCard);

        // --- Card C: Backup & Sync ---
        root.addView(sectionHeader(SBrowserXStrings.get(SBrowserXStrings.CAT_BACKUP_SECTION), textSecondary));
        LinearLayout backupCard = card(cardColor);
        addActionRow(backupCard, SBrowserXStrings.get(SBrowserXStrings.SYNC_BACKUP_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.SYNC_BACKUP_SUMMARY),
                textPrimary, textSecondary, null,
                v -> startActivity(new Intent(this, SBrowserXBackupActivity.class)));
        root.addView(backupCard);

        // --- Appearance & UI ---
        root.addView(sectionHeader(SBrowserXStrings.get(SBrowserXStrings.CAT_APPEARANCE), textSecondary));
        LinearLayout appearanceCard = card(cardColor);
        startPageDot = createTealDot();
        addActionRow(appearanceCard, SBrowserXStrings.get(SBrowserXStrings.SP_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.SP_SUMMARY),
                textPrimary, textSecondary, startPageDot,
                v -> startActivity(new Intent(this, SBrowserXStartPageSettingsActivity.class)));
        appearanceCard.addView(divider(night));
        amoledDot = createTealDot();
        addSwitchRow(appearanceCard, SBrowserXHooks.formatExperimentalTitle(SBrowserXStrings.get(SBrowserXStrings.AMOLED_TITLE)),
                SBrowserXStrings.get(SBrowserXStrings.AMOLED_SUMMARY),
                SBrowserXPrefs.isAmoledBlackEnabled(this), night, textPrimary, textSecondary, amoledDot,
                (btn, checked) -> {
                    SBrowserXPrefs.setAmoledBlackEnabled(this, checked);
                    refreshDynamicViews();
                });

        appearanceCard.addView(divider(night));
        boolean isCompactLayout = SBrowserXHooks.isCompactLayoutActivePublic();
        blurDot = createTealDot();
        CompoundButton swBottomBlur = addSwitchRow(appearanceCard, SBrowserXStrings.get(SBrowserXStrings.BOTTOM_BLUR_TITLE),
                isCompactLayout ? SBrowserXStrings.get(SBrowserXStrings.LAYOUT_ONLY_STANDARD)
                        : SBrowserXStrings.get(SBrowserXStrings.BOTTOM_BLUR_SUMMARY),
                SBrowserXPrefs.isBottomBarBlurEnabled(this), night, textPrimary, textSecondary, blurDot,
                (btn, checked) -> {
                    SBrowserXPrefs.setBottomBarBlurEnabled(this, checked);
                    refreshDynamicViews();
                });
        if (isCompactLayout) {
            swBottomBlur.setEnabled(false);
            ((View) swBottomBlur.getParent()).setAlpha(0.42f);
            ((View) swBottomBlur.getParent()).setClickable(false);
        }
        appearanceCard.addView(divider(night));
        addBlurTransparencySliderRow(appearanceCard, textPrimary);
        if (isCompactLayout && blurLevelRow != null) {
            blurLevelRow.setEnabled(false);
            blurLevelRow.setAlpha(0.42f);
        }
        appearanceCard.addView(divider(night));
        CompoundButton swUrlBlur = addSwitchRow(appearanceCard, SBrowserXStrings.get(SBrowserXStrings.URL_BAR_BLUR_TITLE),
                isCompactLayout ? SBrowserXStrings.get(SBrowserXStrings.LAYOUT_ONLY_STANDARD)
                        : SBrowserXStrings.get(SBrowserXStrings.URL_BAR_BLUR_SUMMARY),
                SBrowserXPrefs.isUrlBarBlurEnabled(this), night, textPrimary, textSecondary, null,
                (btn, checked) -> {
                    SBrowserXPrefs.setUrlBarBlurEnabled(this, checked);
                    refreshDynamicViews();
                });
        if (isCompactLayout) {
            swUrlBlur.setEnabled(false);
            ((View) swUrlBlur.getParent()).setAlpha(0.42f);
            ((View) swUrlBlur.getParent()).setClickable(false);
        }
        appearanceCard.addView(divider(night));
        addUrlBarTransparencySliderRow(appearanceCard, textPrimary);
        if (isCompactLayout && urlBlurLevelRow != null) {
            urlBlurLevelRow.setEnabled(false);
            urlBlurLevelRow.setAlpha(0.42f);
        }
        appearanceCard.addView(divider(night));
        CompoundButton swCompactBlur = addSwitchRow(appearanceCard, SBrowserXStrings.get(SBrowserXStrings.COMPACT_BAR_BLUR_TITLE),
                !isCompactLayout ? SBrowserXStrings.get(SBrowserXStrings.LAYOUT_ONLY_COMPACT)
                        : SBrowserXStrings.get(SBrowserXStrings.COMPACT_BAR_BLUR_SUMMARY),
                SBrowserXPrefs.isCompactBarBlurEnabled(this), night, textPrimary, textSecondary, null,
                (btn, checked) -> {
                    SBrowserXPrefs.setCompactBarBlurEnabled(this, checked);
                    refreshDynamicViews();
                });
        if (!isCompactLayout) {
            swCompactBlur.setEnabled(false);
            ((View) swCompactBlur.getParent()).setAlpha(0.42f);
            ((View) swCompactBlur.getParent()).setClickable(false);
        }
        appearanceCard.addView(divider(night));
        addCompactBarTransparencySliderRow(appearanceCard, textPrimary);
        if (!isCompactLayout && compactBlurLevelRow != null) {
            compactBlurLevelRow.setEnabled(false);
            compactBlurLevelRow.setAlpha(0.42f);
        }
        appearanceCard.addView(divider(night));
        moreMenuBlurDot = createTealDot();
        addSwitchRow(appearanceCard, SBrowserXStrings.get(SBrowserXStrings.MORE_MENU_BLUR_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.MORE_MENU_BLUR_SUMMARY),
                SBrowserXPrefs.isMoreMenuBlurEnabled(this), night, textPrimary, textSecondary, moreMenuBlurDot,
                (btn, checked) -> {
                    SBrowserXPrefs.setMoreMenuBlurEnabled(this, checked);
                    refreshDynamicViews();
                });

        appearanceCard.addView(divider(night));
        extPopupBlurDot = createTealDot();
        addSwitchRow(appearanceCard, SBrowserXStrings.get(SBrowserXStrings.EXT_POPUP_BLUR_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.EXT_POPUP_BLUR_SUMMARY),
                SBrowserXPrefs.isExtensionsPopupBlurEnabled(this), night, textPrimary, textSecondary, extPopupBlurDot,
                (btn, checked) -> {
                    SBrowserXPrefs.setExtensionsPopupBlurEnabled(this, checked);
                    refreshDynamicViews();
                });
        appearanceCard.addView(divider(night));
        addExtensionsPopupTransparencySliderRow(appearanceCard, textPrimary);
        appearanceCard.addView(divider(night));
        compactBtnSummaryView = addActionRow(appearanceCard, SBrowserXStrings.get(SBrowserXStrings.COMPACT_AI_BTN_TITLE),
                isCompactLayout
                        ? SBrowserXStrings.compactButtonLabel(SBrowserXPrefs.getCompactAiButton(this))
                        : SBrowserXStrings.get(SBrowserXStrings.LAYOUT_ONLY_COMPACT),
                textPrimary, textSecondary, null,
                isCompactLayout ? v -> startActivity(new Intent(this, SBrowserXCompactButtonDialogActivity.class)) : null);
        if (!isCompactLayout && compactBtnSummaryView != null && compactBtnSummaryView.getParent() instanceof View) {
            ((View) compactBtnSummaryView.getParent()).setAlpha(0.42f);
        }
        appearanceCard.addView(divider(night));
        addSwitchRow(appearanceCard, SBrowserXStrings.get(SBrowserXStrings.HOME_LONG_PRESS_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.HOME_LONG_PRESS_SUMMARY),
                SBrowserXPrefs.isHomeLongPressCloseBgEnabled(this), night, textPrimary, textSecondary, null,
                (btn, checked) -> SBrowserXPrefs.setHomeLongPressCloseBgEnabled(this, checked));
        appearanceCard.addView(divider(night));
        tabsLongPressDot = createTealDot();
        addSwitchRow(appearanceCard, SBrowserXStrings.get(SBrowserXStrings.TABS_LONG_PRESS_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.TABS_LONG_PRESS_SUMMARY),
                SBrowserXPrefs.isTabsLongPressCloseBgEnabled(this), night, textPrimary, textSecondary, tabsLongPressDot,
                (btn, checked) -> {
                    SBrowserXPrefs.setTabsLongPressCloseBgEnabled(this, checked);
                    refreshDynamicViews();
                });
        root.addView(appearanceCard);

        // --- New Features Highlight ---
        root.addView(sectionHeader(SBrowserXStrings.get(SBrowserXStrings.CAT_HIGHLIGHT), textSecondary));
        LinearLayout highlightCard = card(cardColor);
        addDaysSliderRow(highlightCard, textPrimary, textSecondary);
        highlightCard.addView(divider(night));
        addActionRow(highlightCard, SBrowserXStrings.get(SBrowserXStrings.MARK_ALL_VIEWED),
                null, textPrimary, textSecondary, null, v -> {
                    SBrowserXPrefs.markAllViewed(this);
                    refreshDynamicViews();
                    Toast.makeText(this, SBrowserXStrings.get(SBrowserXStrings.MARK_ALL_VIEWED_DONE), Toast.LENGTH_SHORT).show();
                });
        root.addView(highlightCard);

        // --- Debug & Logs ---
        root.addView(sectionHeader(isRuLang ? "Отладка и логи" : "Debug & Logs", textSecondary));
        LinearLayout debugCard = card(cardColor);
        debugLogsDot = createTealDot();
        addSwitchRow(debugCard,
                isRuLang ? "Запись подробных логов" : "Detailed patch logging",
                isRuLang ? "Собирает события патчей и помогает при диагностике" : "Collects patch events for diagnostics",
                SBrowserXPrefs.isDebugLoggingEnabled(this), night, textPrimary, textSecondary, debugLogsDot,
                (btn, checked) -> {
                    SBrowserXPrefs.setDebugLoggingEnabled(this, checked);
                    refreshDynamicViews();
                });
        debugCard.addView(divider(night));
        addActionRow(debugCard,
                isRuLang ? "Сохранить лог в Загрузки" : "Save log to Downloads",
                isRuLang ? "Выгрузит logcat процесса и логи патчей в Download/SBrowserX-logs" : "Exports process logcat and patch logs to Download/SBrowserX-logs",
                textPrimary, textSecondary, null,
                v -> SBrowserXLogManager.saveLiveLogAsync(this));
        debugCard.addView(divider(night));
        addActionRow(debugCard,
                isRuLang ? "Поделиться логом" : "Share log",
                isRuLang ? "Отправить файл лога в Telegram или другое приложение" : "Send log file via system share sheet",
                textPrimary, textSecondary, null,
                v -> SBrowserXLogManager.shareLiveLogAsync(this));
        debugCard.addView(divider(night));
        addActionRow(debugCard,
                isRuLang ? "Последний сбой" : "Last crash report",
                isRuLang ? "Просмотреть, сохранить или отправить отчёт о вылете" : "View, save or share the last crash report",
                textPrimary, textSecondary, null,
                v -> SBrowserXLogManager.showLastCrashDialog(this));
        if (dev.vortexnode.sbrowserx.extension.SBrowserXHooks.isTestBuild()) {
            debugCard.addView(divider(night));
            addActionRow(debugCard,
                    isRuLang ? "Предпросмотр окна обновления" : "Preview update dialog",
                    isRuLang ? "Показать окно уведомления о новых патчах" : "Show the new patches available dialog",
                    textPrimary, textSecondary, null,
                    v -> SBrowserXUpdateDialog.showPreview(this));
        }
        root.addView(debugCard);

        // --- Restart ---
        LinearLayout restartCard = card(cardColor);
        LinearLayout.LayoutParams rlp = (LinearLayout.LayoutParams) restartCard.getLayoutParams();
        rlp.topMargin = dp(16);
        addActionRow(restartCard, SBrowserXStrings.get(SBrowserXStrings.RESTART_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.RESTART_SUMMARY),
                textPrimary, textSecondary, null, v -> SBrowserXWebRtcManager.restartBrowser(this));
        root.addView(restartCard);

        scroll.addView(root);
        setContentView(scroll);
        dev.vortexnode.sbrowserx.extension.SBrowserXHooks.applySettingsSystemBars(this, bgColor, night);
        refreshDynamicViews();
        scroll.getViewTreeObserver().addOnScrollChangedListener(this::markVisibleHubFeaturesViewed);
        scroll.postDelayed(this::markVisibleHubFeaturesViewed, 350L);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDynamicViews();
        if (mainScrollView != null) {
            mainScrollView.postDelayed(this::markVisibleHubFeaturesViewed, 250L);
        }
    }

    @Override
    protected void onPause() {
        markVisibleHubFeaturesViewed();
        super.onPause();
    }

    private String buildTranslateSummary() {
        boolean on = SBrowserXPrefs.isGoogleTranslateEnabled(this);
        String lang = SBrowserXGoogleTranslator.getLanguageDisplayName(SBrowserXPrefs.getTranslateTargetLang(this));
        String state = on ? SBrowserXStrings.get(SBrowserXStrings.BTN_ENABLE) : SBrowserXStrings.get(SBrowserXStrings.BTN_DISABLE);
        return state + " • " + lang;
    }

    private void launchFilePicker() {
        SBrowserXPrefs.markFeatureViewed(this, SBrowserXPrefs.FEATURE_EXT_INSTALLER);
        refreshDynamicViews();
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            startActivityForResult(intent, REQ_PICK_EXTENSION);
        } catch (Throwable t) {
            Toast.makeText(this, SBrowserXStrings.get(SBrowserXStrings.EXT_INSTALL_FAIL) + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_EXTENSION && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Toast.makeText(this, SBrowserXStrings.get(SBrowserXStrings.EXT_INSTALLING), Toast.LENGTH_SHORT).show();
            SBrowserXCrxInstaller.installFromUri(this, data.getData(), (ok, msg) -> {
                if (!ok && "MV2_UNSUPPORTED".equals(msg)) {
                    boolean night = SBrowserXHooks.isBrowserNightMode(this);
                    int dlgTheme = night ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
                    new AlertDialog.Builder(this, dlgTheme)
                            .setTitle(SBrowserXStrings.get(SBrowserXStrings.EXT_MV2_BLOCKED_TITLE))
                            .setMessage(SBrowserXStrings.get(SBrowserXStrings.EXT_MV2_BLOCKED_MSG))
                            .setPositiveButton(android.R.string.ok, null)
                            .show();
                    return;
                }
                String toast = ok
                        ? SBrowserXStrings.get(SBrowserXStrings.EXT_INSTALL_OK) + " (" + msg + ")"
                        : SBrowserXStrings.get(SBrowserXStrings.EXT_INSTALL_FAIL) + msg;
                Toast.makeText(this, toast, Toast.LENGTH_LONG).show();
            });
        }
    }

    private void showRecommendedPackDialog(int theme) {
        SBrowserXPrefs.markFeatureViewed(this, SBrowserXPrefs.FEATURE_EXT_PACK);
        refreshDynamicViews();
        String[][] items = SBrowserXCrxInstaller.RECOMMENDED_EXTENSIONS;
        String[] labels = new String[items.length];
        boolean[] checked = new boolean[items.length];
        for (int i = 0; i < items.length; i++) {
            labels[i] = items[i][1];
            checked[i] = true;
        }

        new AlertDialog.Builder(this, theme)
                .setTitle(SBrowserXStrings.get(SBrowserXStrings.EXT_PACK_TITLE))
                .setMultiChoiceItems(labels, checked, (dialog, which, isChecked) -> checked[which] = isChecked)
                .setPositiveButton(SBrowserXStrings.get(SBrowserXStrings.BTN_INSTALL), (dialog, which) -> {
                    List<String> selectedIds = new ArrayList<>();
                    for (int i = 0; i < items.length; i++) {
                        if (checked[i]) selectedIds.add(items[i][0]);
                    }
                    if (selectedIds.isEmpty()) return;
                    Toast.makeText(this, SBrowserXStrings.get(SBrowserXStrings.EXT_INSTALLING), Toast.LENGTH_SHORT).show();
                    SBrowserXCrxInstaller.installFromChromeWebStore(this, selectedIds, (ok, msg) -> {
                        String toast = ok
                                ? SBrowserXStrings.get(SBrowserXStrings.EXT_INSTALL_OK) + " (" + msg + ")"
                                : SBrowserXStrings.get(SBrowserXStrings.EXT_INSTALL_FAIL) + msg;
                        Toast.makeText(this, toast, Toast.LENGTH_LONG).show();
                    });
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void openWebUrlInSelf(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.setPackage(getPackageName());
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        } catch (Throwable t) {
            Toast.makeText(this, t.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshDynamicViews() {
        if (webrtcSummaryView != null) {
            webrtcSummaryView.setText(SBrowserXStrings.webrtcLabel(SBrowserXPrefs.getWebRtcPolicy(this)));
        }
        if (gtransSummaryView != null) {
            gtransSummaryView.setText(buildTranslateSummary());
        }
        if (extDlSummaryView != null) {
            extDlSummaryView.setText(SBrowserXHooks.getExternalDownloaderSummary(this));
        }
        if (extDlImagesSwitch != null) {
            boolean dlOn = SBrowserXPrefs.isExternalDownloaderEnabled(this);
            extDlImagesSwitch.setEnabled(dlOn);
            if (extDlImagesSwitch.getParent() instanceof View) {
                ((View) extDlImagesSwitch.getParent()).setAlpha(dlOn ? 1.0f : 0.42f);
            }
        }
        if (compactBtnSummaryView != null) {
            boolean isC = SBrowserXHooks.isCompactLayoutActivePublic();
            compactBtnSummaryView.setText(isC
                    ? SBrowserXStrings.compactButtonLabel(SBrowserXPrefs.getCompactAiButton(this))
                    : SBrowserXStrings.get(SBrowserXStrings.LAYOUT_ONLY_COMPACT));
        }
        if (extDlImagesSwitch != null && extDlImagesSwitch.getParent() instanceof View) {
            boolean extOn = SBrowserXPrefs.isExternalDownloaderEnabled(this);
            ((View) extDlImagesSwitch.getParent()).setAlpha(extOn ? 1.0f : 0.45f);
        }
        setDot(extInstallDot, SBrowserXPrefs.FEATURE_EXT_INSTALLER);
        setDot(extPackDot, SBrowserXPrefs.FEATURE_EXT_PACK);
        setDot(webrtcDot, SBrowserXPrefs.FEATURE_WEBRTC);
        setDot(fingerprintDot, SBrowserXPrefs.FEATURE_FINGERPRINT);
        setDot(hideAdsDot, SBrowserXPrefs.FEATURE_HIDE_ADBLOCKERS);
        setDot(gtransDot, SBrowserXPrefs.FEATURE_GOOGLE_TRANSLATE);
        setDot(extDlDot, SBrowserXPrefs.FEATURE_EXT_DOWNLOADER);
        if (startPageDot != null) {
            boolean spNew = SBrowserXPrefs.isFeatureNew(this, SBrowserXPrefs.FEATURE_ADDR_BAR_SHORTCUTS)
                    || SBrowserXPrefs.isFeatureNew(this, SBrowserXPrefs.FEATURE_WEATHER_DYNAMIC_BG)
                    || SBrowserXPrefs.isFeatureNew(this, SBrowserXPrefs.FEATURE_ONLINE_WP_GALLERY);
            startPageDot.setVisibility(spNew ? View.VISIBLE : View.GONE);
        }
        setDot(amoledDot, SBrowserXPrefs.FEATURE_AMOLED);
        setDot(blurDot, SBrowserXPrefs.FEATURE_BOTTOM_BLUR);
        setDot(moreMenuBlurDot, SBrowserXPrefs.FEATURE_MORE_MENU_BLUR);
        setDot(extPopupBlurDot, SBrowserXPrefs.FEATURE_EXT_POPUP_BLUR);
        setDot(forceReaderDot, SBrowserXPrefs.FEATURE_FORCE_READER_MODE);
        setDot(closeLastTabDot, SBrowserXPrefs.FEATURE_CLOSE_LAST_TAB_SP);
        setDot(perSiteZoomDot, SBrowserXPrefs.FEATURE_PER_SITE_ZOOM);
        setDot(tabsLongPressDot, SBrowserXPrefs.FEATURE_TABS_LONG_PRESS);
        setDot(debugLogsDot, SBrowserXPrefs.FEATURE_DEBUG_LOGS);
        if (blurLevelValueView != null) {
            boolean blurOn = SBrowserXPrefs.isBottomBarBlurEnabled(this);
            int pct = SBrowserXPrefs.getBottomBarTransparency(this);
            blurLevelValueView.setText(pct + "%");
            if (blurLevelRow != null) {
                blurLevelRow.setAlpha(blurOn ? 1.0f : 0.45f);
            }
        }
        if (urlBlurLevelValueView != null) {
            boolean urlBlurOn = SBrowserXPrefs.isUrlBarBlurEnabled(this);
            int pct = SBrowserXPrefs.getUrlBarTransparency(this);
            urlBlurLevelValueView.setText(pct + "%");
            if (urlBlurLevelRow != null) {
                urlBlurLevelRow.setAlpha(urlBlurOn ? 1.0f : 0.45f);
            }
        }
        if (compactBlurLevelValueView != null) {
            boolean compactOn = SBrowserXPrefs.isCompactBarBlurEnabled(this);
            int pct = SBrowserXPrefs.getCompactBarTransparency(this);
            compactBlurLevelValueView.setText(pct + "%");
            if (compactBlurLevelRow != null) {
                compactBlurLevelRow.setAlpha(compactOn ? 1.0f : 0.45f);
            }
        }
        if (extPopupBlurLevelValueView != null) {
            boolean epOn = SBrowserXPrefs.isExtensionsPopupBlurEnabled(this);
            int pct = SBrowserXPrefs.getExtensionsPopupTransparency(this);
            extPopupBlurLevelValueView.setText(pct + "%");
            if (extPopupBlurLevelRow != null) {
                extPopupBlurLevelRow.setAlpha(epOn ? 1.0f : 0.45f);
            }
        }
        if (daysValueView != null) {
            int days = SBrowserXPrefs.getHighlightDays(this);
            daysValueView.setText(days == 0
                    ? SBrowserXStrings.get(SBrowserXStrings.HIGHLIGHT_DAYS_OFF)
                    : String.format(SBrowserXStrings.get(SBrowserXStrings.HIGHLIGHT_DAYS_FMT), days));
        }
    }

    private void markVisibleHubFeaturesViewed() {
        // Intentionally disabled: teal "New" dots clear only when the user toggles the setting or after highlight_days expires.
    }

    private void markIfVisible(android.graphics.Rect scrollRect, View dot, String feat) {
        if (dot == null || !SBrowserXPrefs.isFeatureNew(this, feat)) return;
        View target = (dot.getParent() instanceof View) ? (View) dot.getParent() : dot;
        android.graphics.Rect r = new android.graphics.Rect();
        if (target.getGlobalVisibleRect(r)) {
            if (r.bottom > scrollRect.top + 8 && r.top < scrollRect.bottom - 8) {
                SBrowserXPrefs.markFeatureViewed(this, feat);
            }
        }
    }

    private void setDot(View dot, String feat) {
        if (dot != null) {
            dot.setVisibility(SBrowserXPrefs.isFeatureNew(this, feat) ? View.VISIBLE : View.GONE);
        }
    }

    private View createCoralDot() {
        View dot = new View(this);
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(0xFFFF5252);
        dot.setBackground(gd);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(8), dp(8));
        lp.leftMargin = dp(8);
        lp.gravity = Gravity.CENTER_VERTICAL;
        dot.setLayoutParams(lp);
        return dot;
    }

    private View createTealDot() {
        View dot = new View(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(8), dp(8));
        lp.leftMargin = dp(8);
        dot.setLayoutParams(lp);
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(TEAL_DOT_COLOR);
        dot.setBackground(gd);
        return dot;
    }

    private TextView sectionHeader(String text, int color) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(color);
        tv.setPadding(dp(14), dp(14), dp(14), dp(6));
        return tv;
    }

    private LinearLayout card(int bgColor) {
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bgColor);
        gd.setCornerRadius(dp(22));
        ll.setBackground(gd);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        ll.setLayoutParams(lp);
        return ll;
    }

    private View divider(boolean night) {
        View v = new View(this);
        v.setBackgroundColor(night ? 0xFF2A2A32 : 0xFFE5E5EA);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1);
        lp.leftMargin = dp(18);
        lp.rightMargin = dp(18);
        v.setLayoutParams(lp);
        return v;
    }

    private TextView addActionRow(
            LinearLayout parent, String title, String summary, int titleColor, int summaryColor,
            View badgeDot, View.OnClickListener onClick
    ) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(18), dp(15), dp(18), dp(15));
        row.setOnClickListener(onClick);

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tvTitle.setTextColor(titleColor);
        titleRow.addView(tvTitle);
        if (badgeDot != null) titleRow.addView(badgeDot);
        row.addView(titleRow);

        TextView tvSummary = null;
        if (summary != null) {
            tvSummary = new TextView(this);
            tvSummary.setText(summary);
            tvSummary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            tvSummary.setTextColor(summaryColor);
            tvSummary.setPadding(0, dp(3), 0, 0);
            row.addView(tvSummary);
        }

        parent.addView(row);
        return tvSummary;
    }

    private CompoundButton addSwitchRow(
            LinearLayout parent, CharSequence title, String summary, boolean initialValue, boolean night,
            int titleColor, int summaryColor, View badgeDot,
            android.widget.CompoundButton.OnCheckedChangeListener listener
    ) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(18), dp(14), dp(14), dp(14));

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        colLp.rightMargin = dp(12);
        textCol.setLayoutParams(colLp);

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tvTitle.setTextColor(titleColor);
        titleRow.addView(tvTitle);
        if (badgeDot != null) titleRow.addView(badgeDot);
        textCol.addView(titleRow);

        TextView tvSummary = new TextView(this);
        tvSummary.setText(summary);
        tvSummary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tvSummary.setTextColor(summaryColor);
        tvSummary.setPadding(0, dp(3), 0, 0);
        textCol.addView(tvSummary);

        CompoundButton sw = createOneUiSwitch(this, night);
        sw.setChecked(initialValue);
        sw.setOnCheckedChangeListener(listener);

        row.addView(textCol);
        row.addView(sw);
        row.setOnClickListener(v -> sw.toggle());
        parent.addView(row);
        return sw;
    }

    static void applyOneUiEdgeToEdgePadding(View target, int leftPx, int extraTopPx, int rightPx, int extraBottomPx) {
        target.setPadding(leftPx, extraTopPx, rightPx, extraBottomPx);
        target.setOnApplyWindowInsetsListener((v, insets) -> {
            int topInset = 0;
            int bottomInset = 0;
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets sys = insets.getInsets(
                        android.view.WindowInsets.Type.statusBars() | android.view.WindowInsets.Type.displayCutout());
                android.graphics.Insets nav = insets.getInsets(android.view.WindowInsets.Type.navigationBars());
                topInset = sys.top;
                bottomInset = nav.bottom;
            } else {
                topInset = insets.getSystemWindowInsetTop();
                bottomInset = insets.getSystemWindowInsetBottom();
            }
            v.setPadding(leftPx, topInset + extraTopPx, rightPx, bottomInset + extraBottomPx);
            return insets;
        });
        target.requestApplyInsets();
    }

    static android.graphics.drawable.Drawable createOneUiBackChevron(float density, int color) {
        return new android.graphics.drawable.Drawable() {
            private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            private final android.graphics.Path path = new android.graphics.Path();
            {
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                paint.setStrokeWidth(1.9f * density);
                paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);
                paint.setColor(color);
            }
            @Override
            public void draw(android.graphics.Canvas canvas) {
                android.graphics.Rect b = getBounds();
                float cx = b.exactCenterX();
                float cy = b.exactCenterY();
                float halfH = 7.2f * density;
                float halfW = 3.6f * density;
                path.reset();
                path.moveTo(cx + halfW, cy - halfH);
                path.lineTo(cx - halfW, cy);
                path.lineTo(cx + halfW, cy + halfH);
                canvas.drawPath(path, paint);
            }
            @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
            @Override public void setColorFilter(android.graphics.ColorFilter cf) { paint.setColorFilter(cf); }
            @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
        };
    }

    static LinearLayout buildOneUiHeader(
            Activity act, String titleText, boolean night, int textPrimary, View.OnClickListener onBack
    ) {
        float d = act.getResources().getDisplayMetrics().density;
        LinearLayout header = new LinearLayout(act);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, Math.round(6 * d), Math.round(4 * d), Math.round(18 * d));

        android.widget.ImageView backBtn = new android.widget.ImageView(act);
        backBtn.setImageDrawable(createOneUiBackChevron(d, textPrimary));
        backBtn.setScaleType(android.widget.ImageView.ScaleType.FIT_XY);
        TypedValue ripple = new TypedValue();
        act.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true);
        if (ripple.resourceId != 0) backBtn.setBackgroundResource(ripple.resourceId);
        int sz = Math.round(36 * d);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(sz, sz);
        blp.rightMargin = Math.round(8 * d);
        backBtn.setLayoutParams(blp);
        backBtn.setOnClickListener(onBack);
        header.addView(backBtn);

        TextView title = new TextView(act);
        title.setText(titleText);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setTextColor(textPrimary);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);
        dev.vortexnode.sbrowserx.extension.SBrowserXRestartManager.attachToCustomHeader(act, header, night);
        return header;
    }

    static void styleOneUiSeekBar(SeekBar sb, boolean night) {
        float d = sb.getResources().getDisplayMetrics().density;
        int trackH = Math.max(3, Math.round(4.5f * d));
        int thumbSz = Math.round(18 * d);
        int padH = Math.round(10 * d);
        int radius = Math.round(999 * d);

        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setShape(GradientDrawable.RECTANGLE);
        trackBg.setCornerRadius(radius);
        trackBg.setColor(night ? 0xFF3A3B42 : 0xFFD8DCE6);
        trackBg.setSize(-1, trackH);

        GradientDrawable progGrad = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[] { 0xFF2962FF, 0xFF387AFF, 0xFF63A4FF });
        progGrad.setShape(GradientDrawable.RECTANGLE);
        progGrad.setCornerRadius(radius);
        progGrad.setSize(-1, trackH);

        android.graphics.drawable.ClipDrawable progClip =
                new android.graphics.drawable.ClipDrawable(progGrad, Gravity.START, android.graphics.drawable.ClipDrawable.HORIZONTAL);

        android.graphics.drawable.LayerDrawable layers =
                new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[] { trackBg, progClip });
        layers.setId(0, android.R.id.background);
        layers.setId(1, android.R.id.progress);
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            layers.setLayerHeight(0, trackH);
            layers.setLayerHeight(1, trackH);
            layers.setLayerGravity(0, Gravity.CENTER_VERTICAL);
            layers.setLayerGravity(1, Gravity.CENTER_VERTICAL);
        }

        GradientDrawable thumb = new GradientDrawable();
        thumb.setShape(GradientDrawable.OVAL);
        thumb.setSize(thumbSz, thumbSz);
        thumb.setColor(0xFFFFFFFF);
        thumb.setStroke(Math.max(2, Math.round(2f * d)), ONEUI_BLUE);

        sb.setProgressDrawable(layers);
        sb.setThumb(thumb);
        sb.setSplitTrack(false);
        sb.setThumbOffset(Math.round(thumbSz / 2f));
        sb.setPadding(padH, sb.getPaddingTop(), padH, sb.getPaddingBottom());
    }

    private static volatile int sStockSettingsThemeId = -1;

    private static int resolveStockSettingsThemeId(android.content.Context ctx, boolean night) {
        if (sStockSettingsThemeId > 0) return sStockSettingsThemeId;
        try {
            android.content.pm.ActivityInfo ai = ctx.getPackageManager().getActivityInfo(
                    new android.content.ComponentName(ctx.getPackageName(),
                            "com.sec.android.app.sbrowser.settings.SettingsActivity"), 0);
            if (ai != null && ai.theme != 0) {
                sStockSettingsThemeId = ai.theme;
                return ai.theme;
            }
        } catch (Throwable ignored) {}
        String[] fallbackNames = night
                ? new String[] { "Theme.AppCompat.DayNight.NoActionBar", "Theme.AppCompat.DayNight", "Theme.AppCompat.NoActionBar", "Theme.AppCompat" }
                : new String[] { "Theme.AppCompat.DayNight.NoActionBar", "Theme.AppCompat.DayNight", "Theme.AppCompat.Light.NoActionBar", "Theme.AppCompat.Light" };
        for (String name : fallbackNames) {
            int id = ctx.getResources().getIdentifier(name, "style", ctx.getPackageName());
            if (id != 0) return id;
        }
        return 0;
    }

    static CompoundButton createOneUiSwitch(android.content.Context ctx, boolean night) {
        try {
            int themeId = resolveStockSettingsThemeId(ctx, night);
            if (themeId != 0) {
                android.content.res.Configuration cfg = new android.content.res.Configuration(ctx.getResources().getConfiguration());
                cfg.uiMode = (cfg.uiMode & ~android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                        | (night ? android.content.res.Configuration.UI_MODE_NIGHT_YES : android.content.res.Configuration.UI_MODE_NIGHT_NO);
                android.content.Context cfgCtx = ctx.createConfigurationContext(cfg);
                android.view.ContextThemeWrapper themedCtx = new android.view.ContextThemeWrapper(cfgCtx, themeId);
                Class<?> scCls = Class.forName("androidx.appcompat.widget.SwitchCompat");
                Object inst = scCls.getConstructor(android.content.Context.class).newInstance(themedCtx);
                if (inst instanceof CompoundButton) {
                    Object track = scCls.getMethod("getTrackDrawable").invoke(inst);
                    Object thumb = scCls.getMethod("getThumbDrawable").invoke(inst);
                    if (track != null && thumb != null) {
                        CompoundButton cb = (CompoundButton) inst;
                        cb.setId(View.NO_ID);
                        cb.setFocusable(false);
                        cb.setClickable(true);
                        try {
                            scCls.getMethod("setShowText", boolean.class).invoke(inst, false);
                        } catch (Throwable ignored) {}
                        return cb;
                    }
                }
            }
        } catch (Throwable ignored) {}

        Switch sw = new Switch(ctx);
        sw.setId(View.NO_ID);
        sw.setFocusable(false);
        sw.setClickable(true);
        styleOneUiBlueSwitch(sw, night);
        return sw;
    }

    static void styleOneUiBlueSwitch(Switch sw, boolean night) {
        android.content.Context ctx = sw.getContext();
        float d = sw.getResources().getDisplayMetrics().density;
        // Exact native One UI 8 SwitchCompat geometry from stock APK:
        // sesl_switch_width=32dp, height=20dp, cornerRadius=10dp, thumb=16dp centered inside 20dp box (2dp inset)
        int trackW = Math.round(32 * d);
        int trackH = Math.round(20 * d);
        int trackR = Math.round(10 * d);
        int thumbBox = Math.round(20 * d);
        int thumbDot = Math.round(16 * d);

        // Resolve exact One UI theme primary color from stock APK resources (fallback #FF387AFF)
        int onColor = 0xFF387AFF;
        try {
            int resId = ctx.getResources().getIdentifier(
                    night ? "sesl_primary_color_dark" : "sesl_primary_color_light",
                    "color", ctx.getPackageName());
            if (resId != 0) {
                onColor = ctx.getResources().getColor(resId, ctx.getTheme());
            }
        } catch (Throwable ignored) {}

        int onDisabledColor = (onColor & 0x00FFFFFF) | 0x66000000;
        int offColor = night ? 0xFF636368 : 0xFFA3A3A7;
        int offDisabledColor = night ? 0x66636368 : 0x6699999E;
        int thumbEnabledColor = 0xFFFCFCFF;
        int thumbDisabledColor = night ? 0xFF858585 : 0xFFFCFCFF;

        GradientDrawable trackOn = new GradientDrawable();
        trackOn.setShape(GradientDrawable.RECTANGLE);
        trackOn.setSize(trackW, trackH);
        trackOn.setCornerRadius(trackR);
        trackOn.setColor(onColor);

        GradientDrawable trackOnDis = new GradientDrawable();
        trackOnDis.setShape(GradientDrawable.RECTANGLE);
        trackOnDis.setSize(trackW, trackH);
        trackOnDis.setCornerRadius(trackR);
        trackOnDis.setColor(onDisabledColor);

        GradientDrawable trackOff = new GradientDrawable();
        trackOff.setShape(GradientDrawable.RECTANGLE);
        trackOff.setSize(trackW, trackH);
        trackOff.setCornerRadius(trackR);
        trackOff.setColor(offColor);

        GradientDrawable trackOffDis = new GradientDrawable();
        trackOffDis.setShape(GradientDrawable.RECTANGLE);
        trackOffDis.setSize(trackW, trackH);
        trackOffDis.setCornerRadius(trackR);
        trackOffDis.setColor(offDisabledColor);

        StateListDrawable trackStates = new StateListDrawable();
        trackStates.addState(new int[] { -android.R.attr.state_enabled, android.R.attr.state_checked }, trackOnDis);
        trackStates.addState(new int[] { -android.R.attr.state_enabled }, trackOffDis);
        trackStates.addState(new int[] { android.R.attr.state_checked }, trackOn);
        trackStates.addState(new int[] {}, trackOff);

        // Build 16dp circle centered inside transparent 20dp box (eliminates edge bleed / ring artifact)
        android.graphics.drawable.Drawable thumbEnabled = buildOneUiSwitchThumb(thumbBox, thumbDot, thumbEnabledColor);
        android.graphics.drawable.Drawable thumbDisabled = buildOneUiSwitchThumb(thumbBox, thumbDot, thumbDisabledColor);
        StateListDrawable thumbStates = new StateListDrawable();
        thumbStates.addState(new int[] { -android.R.attr.state_enabled }, thumbDisabled);
        thumbStates.addState(new int[] {}, thumbEnabled);

        sw.setShowText(false);
        sw.setTextOn("");
        sw.setTextOff("");
        sw.setSwitchMinWidth(trackW);
        sw.setMinWidth(0);
        sw.setMinimumWidth(0);
        sw.setMinHeight(0);
        sw.setMinimumHeight(0);
        sw.setThumbTextPadding(0);
        sw.setPadding(0, 0, 0, 0);
        sw.setTrackTintList(null);
        sw.setThumbTintList(null);
        sw.setTrackDrawable(trackStates);
        sw.setThumbDrawable(thumbStates);
    }

    private static android.graphics.drawable.Drawable buildOneUiSwitchThumb(int boxPx, int dotPx, int color) {
        GradientDrawable bounds = new GradientDrawable();
        bounds.setShape(GradientDrawable.OVAL);
        bounds.setSize(boxPx, boxPx);
        bounds.setColor(0x00000000);

        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setSize(dotPx, dotPx);
        dot.setColor(color);

        android.graphics.drawable.LayerDrawable layer = new android.graphics.drawable.LayerDrawable(
                new android.graphics.drawable.Drawable[] { bounds, dot });
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            layer.setLayerSize(0, boxPx, boxPx);
            layer.setLayerSize(1, dotPx, dotPx);
            layer.setLayerGravity(0, Gravity.CENTER);
            layer.setLayerGravity(1, Gravity.CENTER);
        } else {
            int inset = Math.max(0, (boxPx - dotPx) / 2);
            layer.setLayerInset(1, inset, inset, inset, inset);
        }
        return layer;
    }

    private void addBlurTransparencySliderRow(LinearLayout parent, int titleColor) {
        blurLevelRow = new LinearLayout(this);
        blurLevelRow.setOrientation(LinearLayout.VERTICAL);
        blurLevelRow.setPadding(dp(18), dp(14), dp(18), dp(14));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(SBrowserXStrings.get(SBrowserXStrings.BOTTOM_BLUR_LEVEL_TITLE));
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tvTitle.setTextColor(titleColor);
        tvTitle.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(tvTitle);

        blurLevelValueView = new TextView(this);
        blurLevelValueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        blurLevelValueView.setTextColor(ONEUI_BLUE);
        top.addView(blurLevelValueView);
        blurLevelRow.addView(top);

        SeekBar sb = new SeekBar(this);
        styleOneUiSeekBar(sb, SBrowserXHooks.isBrowserNightMode(this));
        sb.setMax(70); // 15% .. 85%
        sb.setProgress(Math.max(0, Math.min(70, SBrowserXPrefs.getBottomBarTransparency(this) - 15)));
        sb.setPadding(dp(10), dp(10), dp(10), dp(4));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    SBrowserXPrefs.setBottomBarTransparency(SBrowserXSettingsActivity.this, progress + 15);
                    refreshDynamicViews();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        blurLevelRow.addView(sb);
        parent.addView(blurLevelRow);
    }

    private void addUrlBarTransparencySliderRow(LinearLayout parent, int titleColor) {
        urlBlurLevelRow = new LinearLayout(this);
        urlBlurLevelRow.setOrientation(LinearLayout.VERTICAL);
        urlBlurLevelRow.setPadding(dp(18), dp(14), dp(18), dp(14));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(SBrowserXStrings.get(SBrowserXStrings.URL_BAR_BLUR_LEVEL_TITLE));
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tvTitle.setTextColor(titleColor);
        tvTitle.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(tvTitle);

        urlBlurLevelValueView = new TextView(this);
        urlBlurLevelValueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        urlBlurLevelValueView.setTextColor(ONEUI_BLUE);
        top.addView(urlBlurLevelValueView);
        urlBlurLevelRow.addView(top);

        SeekBar sb = new SeekBar(this);
        styleOneUiSeekBar(sb, SBrowserXHooks.isBrowserNightMode(this));
        sb.setMax(70); // 15% .. 85%
        sb.setProgress(Math.max(0, Math.min(70, SBrowserXPrefs.getUrlBarTransparency(this) - 15)));
        sb.setPadding(dp(10), dp(10), dp(10), dp(4));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    SBrowserXPrefs.setUrlBarTransparency(SBrowserXSettingsActivity.this, progress + 15);
                    refreshDynamicViews();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        urlBlurLevelRow.addView(sb);
        parent.addView(urlBlurLevelRow);
    }

    private void addCompactBarTransparencySliderRow(LinearLayout parent, int titleColor) {
        compactBlurLevelRow = new LinearLayout(this);
        compactBlurLevelRow.setOrientation(LinearLayout.VERTICAL);
        compactBlurLevelRow.setPadding(dp(18), dp(14), dp(18), dp(14));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(SBrowserXStrings.get(SBrowserXStrings.COMPACT_BAR_BLUR_LEVEL_TITLE));
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tvTitle.setTextColor(titleColor);
        tvTitle.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(tvTitle);

        compactBlurLevelValueView = new TextView(this);
        compactBlurLevelValueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        compactBlurLevelValueView.setTextColor(ONEUI_BLUE);
        top.addView(compactBlurLevelValueView);
        compactBlurLevelRow.addView(top);

        SeekBar sb = new SeekBar(this);
        styleOneUiSeekBar(sb, SBrowserXHooks.isBrowserNightMode(this));
        sb.setMax(70); // 15% .. 85%
        sb.setProgress(Math.max(0, Math.min(70, SBrowserXPrefs.getCompactBarTransparency(this) - 15)));
        sb.setPadding(dp(10), dp(10), dp(10), dp(4));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    SBrowserXPrefs.setCompactBarTransparency(SBrowserXSettingsActivity.this, progress + 15);
                    refreshDynamicViews();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        compactBlurLevelRow.addView(sb);
        parent.addView(compactBlurLevelRow);
    }

    private void addMoreMenuTransparencySliderRow(LinearLayout parent, int titleColor) {
        moreMenuBlurLevelRow = new LinearLayout(this);
        moreMenuBlurLevelRow.setOrientation(LinearLayout.VERTICAL);
        moreMenuBlurLevelRow.setPadding(dp(18), dp(14), dp(18), dp(14));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(SBrowserXStrings.get(SBrowserXStrings.MORE_MENU_BLUR_LEVEL_TITLE));
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tvTitle.setTextColor(titleColor);
        tvTitle.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(tvTitle);

        moreMenuBlurLevelValueView = new TextView(this);
        moreMenuBlurLevelValueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        moreMenuBlurLevelValueView.setTextColor(ONEUI_BLUE);
        top.addView(moreMenuBlurLevelValueView);
        moreMenuBlurLevelRow.addView(top);

        SeekBar sb = new SeekBar(this);
        styleOneUiSeekBar(sb, SBrowserXHooks.isBrowserNightMode(this));
        sb.setMax(80); // 15% .. 95%
        sb.setProgress(Math.max(0, Math.min(80, SBrowserXPrefs.getMoreMenuTransparency(this) - 15)));
        sb.setPadding(dp(10), dp(10), dp(10), dp(4));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    SBrowserXPrefs.setMoreMenuTransparency(SBrowserXSettingsActivity.this, progress + 15);
                    refreshDynamicViews();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        moreMenuBlurLevelRow.addView(sb);
        parent.addView(moreMenuBlurLevelRow);
    }

    private void addExtensionsPopupTransparencySliderRow(LinearLayout parent, int titleColor) {
        extPopupBlurLevelRow = new LinearLayout(this);
        extPopupBlurLevelRow.setOrientation(LinearLayout.VERTICAL);
        extPopupBlurLevelRow.setPadding(dp(18), dp(14), dp(18), dp(14));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(SBrowserXStrings.get(SBrowserXStrings.EXT_POPUP_BLUR_LEVEL_TITLE));
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tvTitle.setTextColor(titleColor);
        tvTitle.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(tvTitle);

        extPopupBlurLevelValueView = new TextView(this);
        extPopupBlurLevelValueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        extPopupBlurLevelValueView.setTextColor(ONEUI_BLUE);
        top.addView(extPopupBlurLevelValueView);
        extPopupBlurLevelRow.addView(top);

        SeekBar sb = new SeekBar(this);
        styleOneUiSeekBar(sb, SBrowserXHooks.isBrowserNightMode(this));
        sb.setMax(80); // 15% .. 95%
        sb.setProgress(Math.max(0, Math.min(80, SBrowserXPrefs.getExtensionsPopupTransparency(this) - 15)));
        sb.setPadding(dp(10), dp(10), dp(10), dp(4));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    SBrowserXPrefs.setExtensionsPopupTransparency(SBrowserXSettingsActivity.this, progress + 15);
                    refreshDynamicViews();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        extPopupBlurLevelRow.addView(sb);
        parent.addView(extPopupBlurLevelRow);
    }

    private void addDaysSliderRow(LinearLayout parent, int titleColor, int summaryColor) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(14), dp(18), dp(14));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(SBrowserXStrings.get(SBrowserXStrings.HIGHLIGHT_DAYS_TITLE));
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tvTitle.setTextColor(titleColor);
        tvTitle.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(tvTitle);

        daysValueView = new TextView(this);
        daysValueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        daysValueView.setTextColor(ONEUI_BLUE);
        top.addView(daysValueView);
        box.addView(top);

        SeekBar sb = new SeekBar(this);
        styleOneUiSeekBar(sb, SBrowserXHooks.isBrowserNightMode(this));
        sb.setMax(10);
        sb.setProgress(SBrowserXPrefs.getHighlightDays(this));
        sb.setPadding(dp(10), dp(10), dp(10), dp(4));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    SBrowserXPrefs.setHighlightDays(SBrowserXSettingsActivity.this, progress);
                    refreshDynamicViews();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        box.addView(sb);
        parent.addView(box);
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }

    private void showCustomSearchEnginesDialog() {
        boolean isRu = "ru".equalsIgnoreCase(SBrowserXStrings.getAppLang(this));
        java.util.List<SBrowserXSearchEngineManager.CustomEngine> list = SBrowserXSearchEngineManager.getCustomEngines(this);
        String[] items = new String[list.size() + 1];
        items[0] = isRu ? "+ Добавить свою поисковую систему" : "+ Add custom search engine";
        for (int i = 0; i < list.size(); i++) {
            SBrowserXSearchEngineManager.CustomEngine ce = list.get(i);
            items[i + 1] = ce.label + "  (" + ce.searchUrl.replace("{searchTerms}", "%s") + ")";
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle(isRu ? "Поисковые системы" : "Custom search engines")
                .setItems(items, (d, which) -> {
                    if (which == 0) {
                        showAddCustomSearchEngineDialog();
                    } else {
                        final SBrowserXSearchEngineManager.CustomEngine target = list.get(which - 1);
                        new android.app.AlertDialog.Builder(this)
                                .setTitle(target.label)
                                .setMessage(isRu ? "Удалить эту поисковую систему?" : "Remove this custom search engine?")
                                .setPositiveButton(isRu ? "Удалить" : "Remove", (d2, w2) -> {
                                    SBrowserXSearchEngineManager.removeCustomEngine(this, target.id);
                                    android.widget.Toast.makeText(this,
                                            isRu ? "Удалено. Обновите список в настройках поисковика." : "Removed. Check Settings -> Search engine.",
                                            android.widget.Toast.LENGTH_SHORT).show();
                                })
                                .setNegativeButton(android.R.string.cancel, null)
                                .show();
                    }
                })
                .setNegativeButton(android.R.string.ok, null)
                .show();
    }

    private void showAddCustomSearchEngineDialog() {
        boolean isRu = "ru".equalsIgnoreCase(SBrowserXStrings.getAppLang(this));
        float d = getResources().getDisplayMetrics().density;
        int pad = Math.round(18 * d);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(pad, Math.round(10 * d), pad, Math.round(4 * d));

        android.widget.EditText etName = new android.widget.EditText(this);
        etName.setHint(isRu ? "Название (например, Startpage или SearXNG)" : "Name (e.g. SearXNG)");
        etName.setSingleLine(true);
        box.addView(etName);

        android.widget.EditText etUrl = new android.widget.EditText(this);
        etUrl.setHint("https://example.com/search?q=%s");
        etUrl.setSingleLine(true);
        etUrl.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_URI);
        box.addView(etUrl);

        new android.app.AlertDialog.Builder(this)
                .setTitle(isRu ? "Добавить поисковую систему" : "Add custom search engine")
                .setMessage(isRu
                        ? "Укажите URL поиска с %s на месте запроса. После добавления выберите его в Настройки -> Поисковая система."
                        : "Enter a search URL with %s for the query. Then select it in Settings -> Search engine.")
                .setView(box)
                .setPositiveButton(isRu ? "Добавить" : "Add", (dlg, w) -> {
                    String err = SBrowserXSearchEngineManager.addCustomEngine(
                            this, etName.getText().toString(), etUrl.getText().toString());
                    if (err == null) {
                        android.widget.Toast.makeText(this,
                                isRu ? "Добавлено! Выберите в Настройки -> Поисковая система" : "Added! Pick it in Settings -> Search engine",
                                android.widget.Toast.LENGTH_LONG).show();
                    } else if ("BLOCKED_RU".equals(err)) {
                        android.widget.Toast.makeText(this,
                                isRu ? "Российские поисковые системы заблокированы в SBrowserX" : "Removed Russian search engines are not allowed",
                                android.widget.Toast.LENGTH_LONG).show();
                    } else {
                        android.widget.Toast.makeText(this, err, android.widget.Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
