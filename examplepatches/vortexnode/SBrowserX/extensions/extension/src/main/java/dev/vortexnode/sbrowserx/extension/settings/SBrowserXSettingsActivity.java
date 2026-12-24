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
    private TextView extDlMinSizeSummaryView;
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
    private final java.util.Map<String, View> mSearchTargetViews = new java.util.HashMap<>();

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
        android.widget.ImageView searchBtn = new android.widget.ImageView(this);
        searchBtn.setScaleType(android.widget.ImageView.ScaleType.CENTER);
        searchBtn.setImageDrawable(dev.vortexnode.sbrowserx.extension.SBrowserXRestartManager.createMagnifierDrawable(
                getResources().getDisplayMetrics().density, textPrimary));
        TypedValue sRipple = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, sRipple, true);
        if (sRipple.resourceId != 0) searchBtn.setBackgroundResource(sRipple.resourceId);
        searchBtn.setContentDescription("Search settings");
        searchBtn.setOnClickListener(v -> {
            try {
                android.content.Intent si = new android.content.Intent();
                si.setClassName(getPackageName(), "com.sec.android.app.sbrowser.settings.SettingsActivity");
                si.putExtra("sbrowserx_open_search", true);
                si.addFlags(android.content.Intent.FLAG_ACTIVITY_NO_ANIMATION);
                startActivity(si);
                overridePendingTransition(0, 0);
            } catch (Throwable t) {
                dev.vortexnode.sbrowserx.extension.SBrowserXSettingsSearch.showHubSearchDialog(this);
            }
        });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(dp(38), dp(38));
        hubHeader.addView(searchBtn, slp);

        root.addView(hubHeader);

        int accentBlue = night ? 0xFF3E91FF : 0xFF0381FE;
        boolean isRuLang = "ru".equalsIgnoreCase(SBrowserXStrings.getAppLang(this));
        String appLangForHdr = SBrowserXStrings.getAppLang(this);

        // --- Debug & Logs ---
        root.addView(sectionHeader(isRuLang ? "Отладка и логи" : "Debug & Logs", textSecondary));
        LinearLayout debugCard = card(cardColor);
        debugLogsDot = createTealDot();
        addSwitchRow(debugCard,
                isRuLang ? "Запись подробных логов" : "Detailed patch logging",
                isRuLang ? "Собирает события патчей и помогает при диагностике" : "Collects patch events for diagnostics",
                SBrowserXPrefs.isDebugLoggingEnabled(this), night, textPrimary, accentBlue, debugLogsDot,
                (btn, checked) -> {
                    SBrowserXPrefs.setDebugLoggingEnabled(this, checked);
                    refreshDynamicViews();
                });
        debugCard.addView(divider(night));
        addActionRow(debugCard,
                isRuLang ? "Сохранить лог в Загрузки" : "Save log to Downloads",
                isRuLang ? "Выгрузит logcat процесса и логи патчей в Download/SBrowserX-logs" : "Exports process logcat and patch logs to Download/SBrowserX-logs",
                textPrimary, accentBlue, null,
                v -> SBrowserXLogManager.saveLiveLogAsync(this));
        debugCard.addView(divider(night));
        addActionRow(debugCard,
                isRuLang ? "Поделиться логом" : "Share log",
                isRuLang ? "Отправить файл лога в Telegram или другое приложение" : "Send log file via system share sheet",
                textPrimary, accentBlue, null,
                v -> SBrowserXLogManager.shareLiveLogAsync(this));
        debugCard.addView(divider(night));
        addActionRow(debugCard,
                isRuLang ? "Последний сбой" : "Last crash report",
                isRuLang ? "Просмотреть, сохранить или отправить отчёт о вылете" : "View, save or share the last crash report",
                textPrimary, accentBlue, null,
                v -> SBrowserXLogManager.showLastCrashDialog(this));
        debugCard.addView(divider(night));
        addActionRow(debugCard,
                isRuLang ? "Очистить логи" : "Clear logs",
                isRuLang ? "Сбросить буфер logcat и удалить прошлый отчёт о сбое" : "Clear logcat buffer and delete the last crash report",
                textPrimary, accentBlue, null,
                v -> SBrowserXLogManager.clearAllLogsAsync(this));
        if (dev.vortexnode.sbrowserx.extension.SBrowserXHooks.isTestBuild()) {
            debugCard.addView(divider(night));
            addActionRow(debugCard,
                    isRuLang ? "Предпросмотр окна обновления" : "Preview update dialog",
                    isRuLang ? "Показать окно уведомления о новых патчах" : "Show the new patches available dialog",
                    textPrimary, accentBlue, null,
                    v -> SBrowserXUpdateDialog.showPreview(this));
        }
        root.addView(debugCard);

        // --- New Features Highlight ---
        root.addView(sectionHeader(SBrowserXStrings.get(SBrowserXStrings.CAT_HIGHLIGHT), textSecondary));
        LinearLayout highlightCard = card(cardColor);
        addDaysSliderRow(highlightCard, textPrimary, textSecondary);
        highlightCard.addView(divider(night));
        tagLastChildForSearch(highlightCard, "sbx_srch_highlight_days");
        addActionRow(highlightCard, SBrowserXStrings.get(SBrowserXStrings.MARK_ALL_VIEWED),
                null, textPrimary, accentBlue, null, v -> {
                    SBrowserXPrefs.markAllViewed(this);
                    refreshDynamicViews();
                    Toast.makeText(this, SBrowserXStrings.get(SBrowserXStrings.MARK_ALL_VIEWED_DONE), Toast.LENGTH_SHORT).show();
                });
        root.addView(highlightCard);

        // --- Restart ---
        LinearLayout restartCard = card(cardColor);
        LinearLayout.LayoutParams rlp = (LinearLayout.LayoutParams) restartCard.getLayoutParams();
        rlp.topMargin = dp(16);
        tagLastChildForSearch(debugCard, "sbx_srch_logs");
        addActionRow(restartCard, SBrowserXStrings.get(SBrowserXStrings.RESTART_TITLE),
                SBrowserXStrings.get(SBrowserXStrings.RESTART_SUMMARY),
                textPrimary, accentBlue, null, v -> SBrowserXWebRtcManager.restartBrowser(this));
        tagLastChildForSearch(restartCard, "sbx_srch_restart");
        root.addView(restartCard);

        // --- Test language (test builds only; About SBrowserX moved to its own One UI screen) ---
        boolean isUkLinksAbout = "uk".equalsIgnoreCase(appLangForHdr);
        if (dev.vortexnode.sbrowserx.extension.SBrowserXHooks.isTestBuild()) {
            LinearLayout testLangCard = card(cardColor);
            LinearLayout.LayoutParams tllp = (LinearLayout.LayoutParams) testLangCard.getLayoutParams();
            tllp.topMargin = dp(16);
            String tlTitle = isRuLang ? "Тестовый язык"
                    : (isUkLinksAbout ? "Тестова мова" : "Test language");
            addActionRow(testLangCard,
                    tlTitle,
                    dev.vortexnode.sbrowserx.extension.SBrowserXHooks.getCurrentTestLanguageLabel(this),
                    textPrimary, accentBlue, null,
                    v -> dev.vortexnode.sbrowserx.extension.SBrowserXHooks.showTestLanguagePicker(this));
            root.addView(testLangCard);
        }

        scroll.addView(root);
        setContentView(scroll);
        dev.vortexnode.sbrowserx.extension.SBrowserXHooks.applySettingsSystemBars(this, bgColor, night);
        refreshDynamicViews();
        scroll.getViewTreeObserver().addOnScrollChangedListener(this::markVisibleHubFeaturesViewed);
        scroll.postDelayed(this::markVisibleHubFeaturesViewed, 350L);
        String scrollKey = getIntent() != null ? getIntent().getStringExtra(dev.vortexnode.sbrowserx.extension.SBrowserXSettingsSearch.EXTRA_SCROLL_TO_KEY) : null;
        if (scrollKey != null && !scrollKey.isEmpty()) {
            scroll.postDelayed(() -> scrollToAndHighlight(scrollKey), 220L);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        String scrollKey = intent != null ? intent.getStringExtra(dev.vortexnode.sbrowserx.extension.SBrowserXSettingsSearch.EXTRA_SCROLL_TO_KEY) : null;
        if (scrollKey != null && !scrollKey.isEmpty() && mainScrollView != null) {
            mainScrollView.postDelayed(() -> scrollToAndHighlight(scrollKey), 120L);
        }
    }

    private void tagLastChildForSearch(LinearLayout card, String key) {
        if (card != null && card.getChildCount() > 0 && key != null) {
            mSearchTargetViews.put(key, card.getChildAt(card.getChildCount() - 1));
        }
    }

    public void scrollToAndHighlight(final String key) {
        if (key == null || mainScrollView == null) return;
        final View target = mSearchTargetViews.get(key);
        if (target == null) return;
        mainScrollView.post(() -> {
            try {
                int y = 0;
                View cur = target;
                while (cur != null && cur != mainScrollView && cur.getParent() instanceof View) {
                    y += cur.getTop();
                    cur = (View) cur.getParent();
                }
                int offset = Math.max(0, y - Math.max(0, mainScrollView.getHeight() / 3));
                mainScrollView.smoothScrollTo(0, offset);

                final android.graphics.drawable.Drawable origBg = target.getBackground();
                android.animation.ValueAnimator anim = android.animation.ValueAnimator.ofFloat(1f, 0f);
                anim.setDuration(1500L);
                anim.setStartDelay(180L);
                anim.addUpdateListener(va -> {
                    float a = (Float) va.getAnimatedValue();
                    int alpha = Math.round(a * 0x45);
                    if (alpha <= 2) {
                        target.setBackground(origBg);
                    } else {
                        target.setBackgroundColor((alpha << 24) | 0x00387AFF);
                    }
                });
                anim.start();
            } catch (Throwable ignored) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDynamicViews();
        dev.vortexnode.sbrowserx.extension.SBrowserXRestartManager.syncRestartBannerOnly(this);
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

    public static void showRecommendedPackDialogStatic(Activity act, int theme, Runnable onDone) {
        SBrowserXPrefs.markFeatureViewed(act, SBrowserXPrefs.FEATURE_EXT_PACK);
        String[][] items = SBrowserXCrxInstaller.RECOMMENDED_EXTENSIONS;
        String[] labels = new String[items.length];
        boolean[] checked = new boolean[items.length];
        for (int i = 0; i < items.length; i++) {
            labels[i] = items[i][1];
            checked[i] = true;
        }
        new AlertDialog.Builder(act, theme)
                .setTitle(SBrowserXStrings.get(SBrowserXStrings.EXT_PACK_TITLE))
                .setMultiChoiceItems(labels, checked, (dialog, which, isChecked) -> checked[which] = isChecked)
                .setPositiveButton(SBrowserXStrings.get(SBrowserXStrings.BTN_INSTALL), (dialog, which) -> {
                    List<String> selectedIds = new ArrayList<>();
                    for (int i = 0; i < items.length; i++) {
                        if (checked[i]) selectedIds.add(items[i][0]);
                    }
                    if (selectedIds.isEmpty()) return;
                    Toast.makeText(act, SBrowserXStrings.get(SBrowserXStrings.EXT_INSTALLING), Toast.LENGTH_SHORT).show();
                    SBrowserXCrxInstaller.installFromChromeWebStore(act, selectedIds, (ok, msg) -> {
                        String toast = ok
                                ? SBrowserXStrings.get(SBrowserXStrings.EXT_INSTALL_OK) + " (" + msg + ")"
                                : SBrowserXStrings.get(SBrowserXStrings.EXT_INSTALL_FAIL) + msg;
                        Toast.makeText(act, toast, Toast.LENGTH_LONG).show();
                        if (ok && onDone != null) onDone.run();
                    });
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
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
        if (extDlMinSizeSummaryView != null) {
            boolean dlOn = SBrowserXPrefs.isExternalDownloaderEnabled(this);
            extDlMinSizeSummaryView.setText(SBrowserXHooks.getExternalDownloaderMinSizeSummary(this));
            if (extDlMinSizeSummaryView.getParent() instanceof View) {
                View row = (View) extDlMinSizeSummaryView.getParent();
                row.setEnabled(dlOn);
                row.setAlpha(dlOn ? 1.0f : 0.42f);
            }
        }
        if (compactBtnSummaryView != null) {
            boolean isC = SBrowserXHooks.isCompactLayoutActivePublic();
            compactBtnSummaryView.setText(isC
                    ? SBrowserXStrings.compactButtonLabel(SBrowserXPrefs.getCompactAiButton(this))
                    : SBrowserXStrings.get(SBrowserXStrings.LAYOUT_ONLY_COMPACT));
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
                    || SBrowserXPrefs.isFeatureNew(this, SBrowserXPrefs.FEATURE_ONLINE_WP_GALLERY)
                    || SBrowserXPrefs.isFeatureNew(this, SBrowserXPrefs.FEATURE_ONLINE_WP_SOURCE_165)
                    || SBrowserXPrefs.isFeatureNew(this, SBrowserXPrefs.FEATURE_ONLINE_WP_INTERVAL_165)
                    || SBrowserXPrefs.isFeatureNew(this, SBrowserXPrefs.FEATURE_ONLINE_WP_GALLERY_165);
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

    public static android.graphics.drawable.Drawable createOneUiBackChevron(float density, int color) {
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

        int myHdr = SBrowserXHooks.getMaterialYouAccentColor(act);
        int hdrColor = myHdr != 0 ? myHdr : textPrimary;

        android.widget.ImageView backBtn = new android.widget.ImageView(act);
        backBtn.setImageDrawable(createOneUiBackChevron(d, hdrColor));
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
        title.setTextColor(hdrColor);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);
        dev.vortexnode.sbrowserx.extension.SBrowserXRestartManager.attachToCustomHeader(act, header, night);
        return header;
    }


    public static void styleAnyOneUiSeekBarView(View sbView, boolean night) {
        if (sbView == null) return;
        if (sbView instanceof SeekBar) {
            styleOneUiSeekBar((SeekBar) sbView, night);
            return;
        }
        try {
            android.content.Context ctx = sbView.getContext();
            float d = sbView.getResources().getDisplayMetrics().density;
            int trackH = Math.max(8, Math.round(14f * d));
            int thumbSz = Math.round(20f * d);
            int strokeW = Math.max(2, Math.round(2.5f * d));
            int padH = Math.round(11f * d);
            int radius = Math.round(999 * d);

            int myControl = SBrowserXHooks.getMaterialYouControlColor(ctx);
            int myTrackBg = SBrowserXHooks.getMaterialYouTrackBgColor(ctx, night);
            int accent = myControl != 0 ? myControl : (night ? 0xFF3E91FF : ONEUI_BLUE);
            int inactiveBg = myTrackBg != 0 ? myTrackBg : (night ? 0xFF2E3340 : 0xFFDCE4F2);

            GradientDrawable trackBg = new GradientDrawable();
            trackBg.setShape(GradientDrawable.RECTANGLE);
            trackBg.setCornerRadius(radius);
            trackBg.setColor(inactiveBg);
            trackBg.setSize(-1, trackH);

            GradientDrawable progGrad = new GradientDrawable();
            progGrad.setShape(GradientDrawable.RECTANGLE);
            progGrad.setCornerRadius(radius);
            progGrad.setColor(accent);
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
            thumb.setStroke(strokeW, accent);

            Class<?> cls = sbView.getClass();
            try { cls.getMethod("setProgressTintList", android.content.res.ColorStateList.class).invoke(sbView, (Object) null); } catch (Throwable ignored) {}
            try { cls.getMethod("setThumbTintList", android.content.res.ColorStateList.class).invoke(sbView, (Object) null); } catch (Throwable ignored) {}
            try { cls.getMethod("setProgressDrawable", android.graphics.drawable.Drawable.class).invoke(sbView, layers); } catch (Throwable ignored) {}
            try { cls.getMethod("setThumb", android.graphics.drawable.Drawable.class).invoke(sbView, thumb); } catch (Throwable ignored) {}
            try { cls.getMethod("setSplitTrack", boolean.class).invoke(sbView, false); } catch (Throwable ignored) {}
            try { cls.getMethod("setThumbOffset", int.class).invoke(sbView, Math.round(thumbSz / 2f)); } catch (Throwable ignored) {}
            int minH = Math.round(28f * d);
            try { cls.getMethod("setMinimumHeight", int.class).invoke(sbView, minH); } catch (Throwable ignored) {}
            sbView.setPadding(padH, sbView.getPaddingTop(), padH, sbView.getPaddingBottom());
            int myAccent = SBrowserXHooks.getMaterialYouAccentColor(ctx);
            sbView.setTag(SBrowserXHooks.TAG_ONEUI_SEEKBAR_KEY, Integer.valueOf(myAccent ^ (night ? 0x00010101 : 0)));
            sbView.invalidate();
        } catch (Throwable ignored) {}
    }

    public static void applyOneUi8SwitchDrawables(CompoundButton cb, int onColor, int offColor, boolean night) {
        if (cb == null) return;
        try {
            float d = cb.getResources().getDisplayMetrics().density;
            // Exact One UI 8 (90736.jpg) proportions: elongated 2:1 track (38x19dp)
            // with 14dp white circle centered inside 19x19dp transparent box (2.5dp uniform border)
            int trackW = Math.round(38f * d);
            int trackH = Math.round(19f * d);
            int trackR = Math.round(9.5f * d);
            int thumbBox = Math.round(19f * d);
            int thumbDot = Math.round(14f * d);
            int inset = Math.round(2.5f * d);

            boolean checked = cb.isChecked();
            boolean enabled = cb.isEnabled();
            int baseColor = checked ? onColor : offColor;
            int trackColor = enabled ? baseColor : ((baseColor & 0x00FFFFFF) | 0x66000000);

            GradientDrawable track = new GradientDrawable();
            track.setShape(GradientDrawable.RECTANGLE);
            track.setSize(trackW, trackH);
            track.setCornerRadius(trackR);
            track.setColor(trackColor);

            GradientDrawable thumbBg = new GradientDrawable();
            thumbBg.setShape(GradientDrawable.RECTANGLE);
            thumbBg.setSize(thumbBox, thumbBox);
            thumbBg.setColor(0x00000000);

            GradientDrawable thumbCircle = new GradientDrawable();
            thumbCircle.setShape(GradientDrawable.OVAL);
            thumbCircle.setSize(thumbDot, thumbDot);
            thumbCircle.setColor(enabled ? 0xFFFFFFFF : (night ? 0xFFB0B0B6 : 0xFFF5F5F7));

            android.graphics.drawable.LayerDrawable thumbLayer =
                    new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[] { thumbBg, thumbCircle });
            thumbLayer.setLayerInset(1, inset, inset, inset, inset);

            if (cb instanceof Switch) {
                Switch sw = (Switch) cb;
                sw.setTrackTintList(null);
                sw.setThumbTintList(null);
                sw.setTrackDrawable(track);
                sw.setThumbDrawable(thumbLayer);
                sw.setShowText(false);
                sw.setTextOn("");
                sw.setTextOff("");
                sw.setSplitTrack(false);
                sw.setSwitchMinWidth(trackW);
            } else {
                Class<?> cls = cb.getClass();
                try { cls.getMethod("setTrackTintList", android.content.res.ColorStateList.class).invoke(cb, (Object) null); } catch (Throwable ignored) {}
                try { cls.getMethod("setThumbTintList", android.content.res.ColorStateList.class).invoke(cb, (Object) null); } catch (Throwable ignored) {}
                try { cls.getMethod("setTrackDrawable", android.graphics.drawable.Drawable.class).invoke(cb, track); } catch (Throwable ignored) {}
                try { cls.getMethod("setThumbDrawable", android.graphics.drawable.Drawable.class).invoke(cb, thumbLayer); } catch (Throwable ignored) {}
                try { cls.getMethod("setShowText", boolean.class).invoke(cb, false); } catch (Throwable ignored) {}
                try { cls.getMethod("setSplitTrack", boolean.class).invoke(cb, false); } catch (Throwable ignored) {}
                try { cls.getMethod("setSwitchMinWidth", int.class).invoke(cb, trackW); } catch (Throwable ignored) {}
            }
            cb.invalidate();
        } catch (Throwable ignored) {}
    }

    public static void styleOneUiSeekBar(SeekBar sb, boolean night) {
        android.content.Context ctx = sb.getContext();
        float d = sb.getResources().getDisplayMetrics().density;
        int trackH = Math.max(8, Math.round(14f * d));
        int thumbSz = Math.round(20f * d);
        int strokeW = Math.max(2, Math.round(2.5f * d));
        int padH = Math.round(11f * d);
        int radius = Math.round(999 * d);

        int myControl = SBrowserXHooks.getMaterialYouControlColor(ctx);
        int myTrackBg = SBrowserXHooks.getMaterialYouTrackBgColor(ctx, night);
        int accent = myControl != 0 ? myControl : (night ? 0xFF3E91FF : ONEUI_BLUE);
        int inactiveBg = myTrackBg != 0 ? myTrackBg : (night ? 0xFF2E3340 : 0xFFDCE4F2);

        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setShape(GradientDrawable.RECTANGLE);
        trackBg.setCornerRadius(radius);
        trackBg.setColor(inactiveBg);
        trackBg.setSize(-1, trackH);

        GradientDrawable progGrad = new GradientDrawable();
        progGrad.setShape(GradientDrawable.RECTANGLE);
        progGrad.setCornerRadius(radius);
        progGrad.setColor(accent);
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
        thumb.setStroke(strokeW, accent);

        sb.setProgressDrawable(layers);
        sb.setProgressTintList(null);
        sb.setThumbTintList(null);
        sb.setThumb(thumb);
        sb.setSplitTrack(false);
        sb.setThumbOffset(Math.round(thumbSz / 2f));
        int minH = Math.round(28f * d);
        sb.setMinimumHeight(minH);
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            sb.setMaxHeight(minH);
        }
        sb.setPadding(padH, sb.getPaddingTop(), padH, sb.getPaddingBottom());
        int myAccent = SBrowserXHooks.getMaterialYouAccentColor(ctx);
        sb.setTag(SBrowserXHooks.TAG_ONEUI_SEEKBAR_KEY, Integer.valueOf(myAccent ^ (night ? 0x00010101 : 0)));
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

    public static void styleOneUiBlueSwitch(Switch sw, boolean night) {
        android.content.Context ctx = sw.getContext();
        float d = sw.getResources().getDisplayMetrics().density;
        // Exact native One UI 8 SwitchCompat geometry from stock APK:
        // sesl_switch_width=32dp, height=20dp, cornerRadius=10dp, thumb=16dp centered inside 20dp box (2dp inset)
        int trackW = Math.round(38f * d);
        int trackH = Math.round(19f * d);
        int trackR = Math.round(9.5f * d);
        int thumbBox = Math.round(19f * d);
        int thumbDot = Math.round(14f * d);

        // Resolve Material You accent if enabled, else exact One UI theme primary color (fallback #FF387AFF)
        int onColor = 0xFF387AFF;
        try {
            int my = dev.vortexnode.sbrowserx.extension.SBrowserXHooks.getMaterialYouControlColor(ctx);
            if (my != 0) {
                onColor = my;
            } else {
                int resId = ctx.getResources().getIdentifier(
                        night ? "sesl_primary_color_dark" : "sesl_primary_color_light",
                        "color", ctx.getPackageName());
                if (resId != 0) {
                    onColor = ctx.getResources().getColor(resId, ctx.getTheme());
                }
            }
        } catch (Throwable ignored) {}

        int tagAccent = dev.vortexnode.sbrowserx.extension.SBrowserXHooks.getMaterialYouAccentColor(ctx);
        sw.setTag(dev.vortexnode.sbrowserx.extension.SBrowserXHooks.TAG_ONEUI_SWITCH_KEY,
                Integer.valueOf((tagAccent != 0 ? tagAccent : onColor) ^ (night ? 0x00010101 : 0)));
        int onDisabledColor = (onColor & 0x00FFFFFF) | 0x66000000;
        int offColor = night ? 0xFF5A5A63 : 0xFF8D8D94;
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
