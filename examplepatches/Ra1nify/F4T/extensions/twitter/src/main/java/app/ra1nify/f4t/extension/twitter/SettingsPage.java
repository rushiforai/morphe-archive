package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Self-drawn settings hub with in-page theme, display, media and general subpages.
 * Structure follows harpy_ref vol 01/11/18: hub ExpansionCards (tweet /
 * appearance / other), ThemeCard gradient rows, display preview card + font
 * slider, tri-state media radios, home-app-bar expansion card. F4T extension
 * rows (hide promoted, account & security, setup guide, about, customize
 * tabs, open original X) are kept at the end of their host sections.
 */
final class SettingsPage implements HarpyPage {

    interface Host {
        void onThemeSelected(int index);

        void onDeleteCustomTheme(int index);

        void onSystemThemeAssigned(boolean light, int index);

        void onHidePromotedChanged(boolean hide);

        void onHideAppBarChanged(boolean hide);

        void onCompactChanged(boolean compact);

        void onLayoutModeChanged(String mode);

        void onSideColumnEnabledChanged(boolean enabled);

        void onFontDeltaChanged(int delta);

        void onAbsoluteTimeChanged(boolean absolute);

        void onCreateCustomTheme();

        void onEditCustomTheme(int index);

        void onMediaQualityModeChanged(int mode);

        void onStartMutedChanged(boolean muted);

        void onAutoplayGifsModeChanged(int mode);

        void onAutoplayVideosModeChanged(int mode);

        void onCropImageChanged(boolean crop);

        void onHideSensitiveChanged(boolean hide);

        void onPerformanceChanged(boolean enabled);

        void onUse24HourChanged(boolean use24Hour);

        void onFunctionButtonPositionChanged(boolean floating);

        void onBottomAppBarChanged(boolean bottom);

        void onOpenTabCustomization();

        void onOpenFontSelection(String mode);

        void onOpenLanguagePicker();

        void onAppLanguageChanged(String code);

        void onOpenLinksExternallyChanged(boolean external);

        void onShowDownloadDialogChanged(boolean show);

        void onDownloadLocationChanged(String kind, String baseDir, String subDir);

        void onOpenSetup();

        void onResetDisplaySettings();

        void onResetMediaSettings();

        void onResetGeneralSettings();

        void onClearCache();

        void onDataSaverChanged(boolean enabled);

        default void onOpenNotificationsSettings() {
        }

        default void onOpenAccessibilitySettings() {
        }

        default void onOpenPrivacyCenter() {
        }

        default void onOpenMuteBlock() {
        }

        default void onOpenFollowRequests() {
        }

        default void onOpenOfflineCenter() {
        }

        default void onOpenAbout() {
        }

        void onSettingsBack();
    }

    enum Section {
        HUB, THEME, DISPLAY, MEDIA, GENERAL, LANGUAGE, ACCOUNT
    }

    private static final int[] FONT_DELTAS = {-4, -2, 0, 2, 4};

    private static String[] fontTiers() {
        return new String[]{
                HarpyI18n.t("settings.font_smallest", "smallest"),
                HarpyI18n.t("settings.font_small", "small"),
                HarpyI18n.t("settings.font_normal", "normal"),
                HarpyI18n.t("settings.font_big", "big"),
                HarpyI18n.t("settings.font_biggest", "biggest")
        };
    }
    private String[] qualityModes() {
        return new String[]{
                HarpyI18n.t("settings.quality_best", "always use best quality"),
                HarpyI18n.t("settings.quality_wifi", "only use best quality on wifi"),
                HarpyI18n.t("settings.quality_never", "never use best quality")};
    }

    private String[] autoplayModes() {
        return new String[]{
                HarpyI18n.t("settings.autoplay_always", "always autoplay"),
                HarpyI18n.t("settings.autoplay_wifi", "only on wifi"),
                HarpyI18n.t("settings.autoplay_never", "never autoplay")};
    }

    private static final int CHOICE_NONE = -1;

    private final Activity activity;
    private final Host host;
    private final int topInsetPx;
    private HarpyTheme theme;
    private boolean hidePromoted;
    private boolean hideAppBar;
    private boolean compact;
    private int fontDelta;
    private int mediaQualityMode = 2;
    private boolean startMuted;
    private int autoplayGifsMode = 1;
    private int autoplayVideosMode = 2;
    private boolean cropImage;
    private boolean hideSensitive;
    private boolean showAbsoluteTime;
    private boolean showDownloadDialog = true;
    private boolean performanceMode;
    private boolean use24Hour;
    private boolean floatingCompose;
    private boolean bottomAppBar;
    private boolean openLinksExternally;
    private String translateLanguage = LanguagePickerPage.CODE_SYSTEM;
    private String appLanguage = HarpyI18n.LANG_SYSTEM;
    private String bodyFontFamily = Fonts.FAMILY_OPEN_SANS;
    private String displayFontFamily = Fonts.FAMILY_COMFORTAA;
    private int systemLightIndex = 1;
    private int systemDarkIndex = 0;
    private String layoutMode = HarpyLayout.MODE_AUTO;
    private boolean layoutIsTablet;
    private int layoutWidthDp;
    private int layoutHeightDp;
    private boolean layoutTwoPane;
    private int navWidthDp = 248;
    private boolean sideColumnEnabled = HarpyLayout.SIDE_COLUMN_DEFAULT;
    private LinearLayout rootContainer;
    private ScrollView navScroll;
    private LinearLayout navColumn;
    private final java.util.List<Section> navSections = new java.util.ArrayList<>();
    private final java.util.List<LinearLayout> navRows = new java.util.ArrayList<>();
    private final java.util.List<TextView> navLabels = new java.util.ArrayList<>();
    private final java.util.List<ImageView> navIcons = new java.util.ArrayList<>();
    private final java.util.List<HarpyTheme> customThemes = new java.util.ArrayList<>();
    private final java.util.Map<String, View> sectionAnchors = new java.util.HashMap<>();
    private String pendingAnchor;
    private Section section = Section.HUB;

    private boolean expMedia = true;
    private boolean expAppearance = true;
    private boolean expBehavior = true;
    private boolean expLanguage = true;
    private boolean expAccount = true;
    private boolean expData = true;
    private boolean expFont = true;
    private boolean expAutoplay = true;
    private boolean expDownload = true;
    private boolean expHomeAppBar = true;
    private boolean dataSaver;
    private LinearLayout hubBody;
    private android.widget.EditText settingsSearchInput;
    private String settingsSearchQuery = "";

    private ScrollView rootView;
    private LinearLayout content;
    private TextView fontDeltaView;
    private TextView previewNameView;
    private TextView previewHandleView;
    private TextView previewBodyView;
    private TextView qualityValueView;
    private TextView autoplayGifsValueView;
    private TextView autoplayVideosValueView;
    private TextView swipeRightValueView;
    private TextView swipeLeftValueView;
    private String swipeRightAction = "like";
    private String swipeLeftAction = "reply";

    SettingsPage(Activity activity, Host host, HarpyTheme theme,
                 boolean hidePromoted, boolean hideAppBar, boolean compact,
                 int fontDelta, int mediaQualityMode, boolean startMuted,
                 boolean performanceMode, boolean use24Hour,
                 boolean floatingCompose, boolean bottomAppBar, int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.hidePromoted = hidePromoted;
        this.hideAppBar = hideAppBar;
        this.compact = compact;
        this.fontDelta = fontDelta;
        this.mediaQualityMode = Math.max(0, Math.min(2, mediaQualityMode));
        this.startMuted = startMuted;
        this.performanceMode = performanceMode;
        this.use24Hour = use24Hour;
        this.floatingCompose = floatingCompose;
        this.bottomAppBar = bottomAppBar;
        this.topInsetPx = topInsetPx;
        try {
            this.dataSaver = activity.getSharedPreferences("f4t_harpy",
                    android.content.Context.MODE_PRIVATE).getBoolean("dataSaver", false);
            android.content.SharedPreferences swipePrefs = activity.getSharedPreferences(
                    "f4t_harpy", android.content.Context.MODE_PRIVATE);
            this.swipeRightAction = normalizeSwipeAction(
                    swipePrefs.getString("timelineSwipeRightAction", "like"), "like");
            this.swipeLeftAction = normalizeSwipeAction(
                    swipePrefs.getString("timelineSwipeLeftAction", "reply"), "reply");
        } catch (Throwable ignored) {
        }
    }

    void setCustomThemes(java.util.List<HarpyTheme> themes) {
        customThemes.clear();
        if (themes != null) customThemes.addAll(themes);
    }

    void setExtraSettings(boolean openLinksExternally, String translateLanguage,
                          String bodyFontFamily, String displayFontFamily) {
        this.openLinksExternally = openLinksExternally;
        this.translateLanguage = translateLanguage != null
                ? translateLanguage : LanguagePickerPage.CODE_SYSTEM;
        this.bodyFontFamily = bodyFontFamily != null
                ? bodyFontFamily : Fonts.FAMILY_OPEN_SANS;
        this.displayFontFamily = displayFontFamily != null
                ? displayFontFamily : Fonts.FAMILY_COMFORTAA;
        if (content != null && (section == Section.LANGUAGE || section == Section.DISPLAY
                || section == Section.GENERAL || section == Section.MEDIA)) {
            rebuildInPlace();
        }
    }

    void setAppLanguage(String code) {
        this.appLanguage = (code != null && !code.isEmpty())
                ? code : HarpyI18n.LANG_SYSTEM;
        if (content != null && section == Section.LANGUAGE) rebuildInPlace();
    }

    void setAutoplaySettings(int gifsMode, int videosMode) {
        this.autoplayGifsMode = Math.max(0, Math.min(2, gifsMode));
        this.autoplayVideosMode = Math.max(0, Math.min(2, videosMode));
        if (content != null && section == Section.MEDIA) rebuildInPlace();
    }

    void setMediaExtras(boolean crop, boolean hideSensitive, boolean absolute,
                        boolean showDownload) {
        this.cropImage = crop;
        this.hideSensitive = hideSensitive;
        this.showAbsoluteTime = absolute;
        this.showDownloadDialog = showDownload;
        if (content != null && (section == Section.MEDIA || section == Section.DISPLAY)) {
            rebuildInPlace();
        }
    }

    void setSystemThemeAssignments(int lightIndex, int darkIndex) {
        this.systemLightIndex = lightIndex;
        this.systemDarkIndex = darkIndex;
        if (content != null && section == Section.THEME) rebuildInPlace();
    }

    void setSideColumnEnabled(boolean enabled) {
        boolean changed = sideColumnEnabled != enabled;
        sideColumnEnabled = enabled;
        if (changed && content != null && section == Section.DISPLAY) rebuildInPlace();
    }

    void setLayoutMode(String mode, boolean isTablet, int widthDp, int heightDp) {
        this.layoutMode = HarpyLayout.normalizeMode(mode);
        this.layoutIsTablet = isTablet;
        this.layoutWidthDp = Math.max(0, widthDp);
        this.layoutHeightDp = Math.max(0, heightDp);
        boolean twoPane = isTablet
                && layoutWidthDp >= HarpyLayout.EXPANDED_MIN_WIDTH_DP
                && layoutHeightDp >= HarpyLayout.TABLET_MIN_HEIGHT_DP;
        int nextNavWidth = isTablet && layoutWidthDp > 0
                && layoutHeightDp >= layoutWidthDp * 0.9f
                && layoutWidthDp <= 1100 ? 220 : 248;
        boolean navWidthChanged = navWidthDp != nextNavWidth;
        navWidthDp = nextNavWidth;
        boolean twoPaneChanged = layoutTwoPane != twoPane;
        layoutTwoPane = twoPane;
        if (rootContainer != null) {
            if (twoPaneChanged || (layoutTwoPane && navWidthChanged)) {
                configureRootLayout();
                rebuildInPlace();
                return;
            }
            if (layoutTwoPane) {
                rebuildNavContent();
                applyNavStyles();
            }
        }
        if (content != null && (section == Section.DISPLAY || section == Section.GENERAL)) {
            rebuildInPlace();
        }
    }

    String getSectionName() {
        return section != null ? section.name() : Section.HUB.name();
    }

    private Section parseSection(String name) {
        if (name == null || name.isEmpty()) return Section.HUB;
        try {
            return Section.valueOf(name);
        } catch (Throwable ignored) {
            return Section.HUB;
        }
    }

    void setInitialSection(String name) {
        if (name == null || name.isEmpty()) return;
        this.section = parseSection(name);
    }

    void openSection(String name) {
        openSection(name, null);
    }

    void openSection(String name, String anchor) {
        Section next = parseSection(name);
        if (content == null) {
            section = next;
            pendingAnchor = anchor;
            return;
        }
        showSection(next, anchor);
    }

    @Override
    public View onCreateView() {
        if (rootContainer != null) return rootContainer;
        rootContainer = new LinearLayout(activity);
        rootContainer.setOrientation(LinearLayout.HORIZONTAL);
        rootView = new ScrollView(activity);
        content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), 0, dp(16), dp(24));
        rootView.addView(content, new ScrollView.LayoutParams(-1, -2));
        configureRootLayout();
        buildContent();
        if (pendingAnchor != null && !pendingAnchor.isEmpty()) {
            String anchor = pendingAnchor;
            pendingAnchor = null;
            scrollToAnchor(anchor);
        }
        return rootContainer;
    }

    private void configureRootLayout() {
        if (rootContainer == null || rootView == null) return;
        if (rootView.getParent() instanceof ViewGroup) {
            ((ViewGroup) rootView.getParent()).removeView(rootView);
        }
        if (navScroll != null && navScroll.getParent() instanceof ViewGroup) {
            ((ViewGroup) navScroll.getParent()).removeView(navScroll);
        }
        rootContainer.removeAllViews();
        if (layoutTwoPane) {
            if (navScroll == null) {
                navScroll = new ScrollView(activity);
                navScroll.setFillViewport(false);
                navColumn = new LinearLayout(activity);
                navColumn.setOrientation(LinearLayout.VERTICAL);
                navScroll.addView(navColumn, new ScrollView.LayoutParams(-1, -2));
            }
            navScroll.setBackgroundColor(theme.solidCard1);
            rootContainer.addView(navScroll,
                    new LinearLayout.LayoutParams(dp(navWidthDp),
                            LinearLayout.LayoutParams.MATCH_PARENT));
            View divider = new View(activity);
            divider.setBackgroundColor(theme.divider);
            rootContainer.addView(divider,
                    new LinearLayout.LayoutParams(Math.max(1, dp(1)),
                            LinearLayout.LayoutParams.MATCH_PARENT));
            rebuildNavContent();
        }
        rootContainer.addView(rootView,
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));
    }

    private void rebuildNavContent() {
        if (navColumn == null) return;
        navColumn.removeAllViews();
        navSections.clear();
        navRows.clear();
        navLabels.clear();
        navIcons.clear();
        navColumn.setPadding(dp(10), 0, dp(10), dp(24));
        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        navColumn.addView(topSpacer);
        navColumn.addView(buildHeader(HarpyI18n.t("settings.title", "settings"), true),
                topMarginParams(8));

        final Section[] sections = {
                Section.HUB, Section.THEME, Section.DISPLAY, Section.MEDIA,
                Section.GENERAL, Section.LANGUAGE, Section.ACCOUNT
        };
        final HarpyIcons.Icon[] icons = {
                HarpyIcons.Icon.SLIDERS, HarpyIcons.Icon.PALETTE, HarpyIcons.Icon.LAYOUT,
                HarpyIcons.Icon.PHOTO, HarpyIcons.Icon.SLIDERS,
                HarpyIcons.Icon.TRANSLATE, HarpyIcons.Icon.SHIELD
        };
        final String[] labels = {
                HarpyI18n.t("settings.overview", "overview"),
                HarpyI18n.t("settings.theme", "theme"),
                HarpyI18n.t("settings.display", "display"),
                HarpyI18n.t("settings.media", "media"),
                HarpyI18n.t("settings.general", "general"),
                HarpyI18n.t("settings.language", "language"),
                HarpyI18n.t("settings.account", "account & security")
        };
        for (int i = 0; i < sections.length; i++) {
            final Section target = sections[i];
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(12), dp(12), dp(12));
            row.setClickable(true);
            ImageView icon = HarpyIcons.create(activity, icons[i], dp(20), theme.text);
            icon.setPadding(dp(4), dp(4), dp(4), dp(4));
            icon.setLayoutParams(new LinearLayout.LayoutParams(dp(30), dp(30)));
            row.addView(icon);
            TextView label = new TextView(activity);
            label.setText(labels[i]);
            label.setTextSize(15);
            label.setTypeface(Fonts.comfortaa(activity, false));
            label.setTextColor(theme.text);
            label.setSingleLine(true);
            label.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
            lp.leftMargin = dp(10);
            row.addView(label, lp);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showSection(target);
                }
            });
            HarpyA11y.button(row, labels[i]);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, -2);
            rowParams.topMargin = dp(4);
            navColumn.addView(row, rowParams);
            navSections.add(target);
            navRows.add(row);
            navLabels.add(label);
            navIcons.add(icon);
        }
        applyNavStyles();
    }

    private void applyNavStyles() {
        for (int i = 0; i < navRows.size(); i++) {
            LinearLayout row = navRows.get(i);
            TextView label = navLabels.get(i);
            ImageView icon = navIcons.get(i);
            if (row == null || label == null || icon == null) continue;
            boolean selected = navSections.get(i) == section;
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(12));
            if (selected) {
                bg.setColor(theme.alternateCard);
                bg.setStroke(Math.max(1, dp(1)), theme.primary);
            } else {
                bg.setColor(0x00000000);
            }
            row.setBackground(bg);
            int fg = selected ? theme.accent : theme.text;
            label.setTextColor(fg);
            HarpyIcons.setColor(icon, fg);
        }
    }

    private void buildContent() {
        sectionAnchors.clear();
        fontDeltaView = null;
        previewNameView = null;
        previewHandleView = null;
        previewBodyView = null;
        qualityValueView = null;
        autoplayGifsValueView = null;
        autoplayVideosValueView = null;
        swipeRightValueView = null;
        swipeLeftValueView = null;
        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        content.addView(topSpacer);

        switch (section) {
            case THEME:
                buildThemeContent();
                break;
            case DISPLAY:
                buildDisplayContent();
                break;
            case MEDIA:
                buildMediaContent();
                break;
            case GENERAL:
                buildGeneralContent();
                break;
            case LANGUAGE:
                buildLanguageContent();
                break;
            case ACCOUNT:
                buildAccountContent();
                break;
            case HUB:
            default:
                buildHubContent();
                break;
        }
    }

    private void rebuildInPlace() {
        if (content == null) return;
        int y = rootView != null ? rootView.getScrollY() : 0;
        content.removeAllViews();
        buildContent();
        if (rootView != null) rootView.scrollTo(0, y);
    }

    private void showSection(Section next) {
        showSection(next, null);
    }

    private void showSection(Section next, String anchor) {
        section = next;
        if (content == null) return;
        content.removeAllViews();
        buildContent();
        if (rootView != null) rootView.scrollTo(0, 0);
        applyNavStyles();
        if (anchor != null && !anchor.isEmpty()) scrollToAnchor(anchor);
    }

    private void registerAnchor(String anchor, View view) {
        if (anchor == null || anchor.isEmpty() || view == null) return;
        sectionAnchors.put(anchor, view);
    }

    private View anchored(String anchor, View view) {
        registerAnchor(anchor, view);
        return view;
    }

    private void scrollToAnchor(final String anchor) {
        if (rootView == null || anchor == null) return;
        rootView.post(new Runnable() {
            @Override
            public void run() {
                View target = sectionAnchors.get(anchor);
                if (target == null || content == null) return;
                int y = 0;
                View current = target;
                while (current != null && current != content) {
                    y += current.getTop();
                    android.view.ViewParent parent = current.getParent();
                    current = parent instanceof View ? (View) parent : null;
                }
                rootView.scrollTo(0, Math.max(0, y - dp(12)));
            }
        });
    }

    // ---- Hub ----

    private void buildHubContent() {
        content.addView(buildHeader(HarpyI18n.t("settings.title", "settings"), true),
                topMarginParams(16));
        content.addView(buildSettingsSearchField(), topMarginParams(12));
        hubBody = new LinearLayout(activity);
        hubBody.setOrientation(LinearLayout.VERTICAL);
        content.addView(hubBody);
        renderHubBody();
    }

    private View buildSettingsSearchField() {
        FrameLayout wrap = new FrameLayout(activity);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        bg.setStroke(Math.max(1, dp(1)), theme.divider);
        wrap.setBackground(bg);
        settingsSearchInput = new android.widget.EditText(activity);
        settingsSearchInput.setBackground(null);
        settingsSearchInput.setHint(HarpyI18n.t("settings.search_hint", "search settings"));
        settingsSearchInput.setHintTextColor(theme.subtext);
        settingsSearchInput.setTextColor(theme.text);
        settingsSearchInput.setTextSize(15);
        settingsSearchInput.setTypeface(Fonts.openSans(activity, false));
        settingsSearchInput.setSingleLine(true);
        settingsSearchInput.setPadding(dp(14), dp(10), dp(14), dp(10));
        settingsSearchInput.setText(settingsSearchQuery);
        if (!settingsSearchQuery.isEmpty()) {
            settingsSearchInput.setSelection(settingsSearchQuery.length());
        }
        settingsSearchInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                settingsSearchQuery = s != null ? s.toString().trim() : "";
                renderHubBody();
            }
        });
        wrap.addView(settingsSearchInput, new FrameLayout.LayoutParams(-1, dp(46)));
        return wrap;
    }

    private void performEntry(final SettingsRegistry.Entry entry) {
        if (entry == null) return;
        settingsSearchQuery = "";
        if (settingsSearchInput != null) settingsSearchInput.setText("");
        switch (entry.action) {
            case CLEAR_CACHE:
                host.onClearCache();
                break;
            case NOTIFICATIONS:
                host.onOpenNotificationsSettings();
                break;
            case ACCESSIBILITY:
                host.onOpenAccessibilitySettings();
                break;
            case SHARE_SCREENSHOT:
                ScreenshotShare.captureAndShare(activity, theme);
                break;
            case TAB_CUSTOMIZATION:
                host.onOpenTabCustomization();
                break;
            case SETUP_GUIDE:
                host.onOpenSetup();
                break;
            case PRIVACY_CENTER:
                host.onOpenPrivacyCenter();
                break;
            case MUTE_BLOCK:
                host.onOpenMuteBlock();
                break;
            case FOLLOW_REQUESTS:
                host.onOpenFollowRequests();
                break;
            case OFFLINE_CENTER:
                host.onOpenOfflineCenter();
                break;
            case ABOUT:
                host.onOpenAbout();
                break;
            case SECTION:
            default:
                showSection(entry.section, entry.anchor);
                break;
        }
    }

    private void renderHubBody() {
        if (hubBody == null) return;
        hubBody.removeAllViews();
        final String q = settingsSearchQuery.toLowerCase(java.util.Locale.ROOT);
        if (!q.isEmpty()) {
            int matches = 0;
            for (final SettingsRegistry.Entry entry : SettingsRegistry.all()) {
                String hay = (entry.label + " " + entry.subtitle + " " + entry.keywords)
                        .toLowerCase(java.util.Locale.ROOT);
                if (!hay.contains(q)) continue;
                matches++;
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(16), dp(12), dp(16), dp(12));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(theme.card);
                bg.setCornerRadius(dp(12));
                row.setBackground(bg);
                ImageView icon = HarpyIcons.create(activity, entry.icon, dp(20), theme.text);
                icon.setPadding(dp(6), dp(6), dp(6), dp(6));
                icon.setLayoutParams(new LinearLayout.LayoutParams(dp(32), dp(32)));
                row.addView(icon);
                LinearLayout texts = new LinearLayout(activity);
                texts.setOrientation(LinearLayout.VERTICAL);
                TextView label = new TextView(activity);
                label.setText(entry.label);
                label.setTextSize(16);
                label.setTypeface(Fonts.comfortaa(activity, false));
                label.setTextColor(theme.text);
                texts.addView(label);
                if (!entry.subtitle.isEmpty()) {
                    TextView sub = new TextView(activity);
                    sub.setText(entry.subtitle);
                    sub.setTextSize(13);
                    sub.setTypeface(Fonts.openSans(activity, false));
                    sub.setTextColor(theme.subtext);
                    texts.addView(sub, topMarginParams(2));
                }
                LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
                tp.leftMargin = dp(12);
                row.addView(texts, tp);
                row.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        performEntry(entry);
                    }
                });
                LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
                rp.bottomMargin = dp(10);
                hubBody.addView(row, rp);
            }
            if (matches == 0) {
                TextView none = new TextView(activity);
                none.setText(HarpyI18n.t("settings.search_no_results", "no settings found"));
                none.setTextSize(15);
                none.setTextColor(theme.subtext);
                none.setGravity(Gravity.CENTER);
                none.setPadding(dp(16), dp(28), dp(16), dp(28));
                hubBody.addView(none, new LinearLayout.LayoutParams(-1, -2));
            }
            return;
        }

        addHubGroup(SettingsRegistry.Group.APPEARANCE,
                HarpyI18n.t("settings.appearance", "appearance"), expAppearance,
                new Runnable() {
                    @Override
                    public void run() {
                        expAppearance = !expAppearance;
                        rebuildInPlace();
                    }
                });
        addHubGroup(SettingsRegistry.Group.MEDIA,
                HarpyI18n.t("settings.group_media", "media & downloads"), expMedia,
                new Runnable() {
                    @Override
                    public void run() {
                        expMedia = !expMedia;
                        rebuildInPlace();
                    }
                });
        addHubGroup(SettingsRegistry.Group.BEHAVIOR,
                HarpyI18n.t("settings.group_behavior", "behavior & timeline"),
                expBehavior, new Runnable() {
                    @Override
                    public void run() {
                        expBehavior = !expBehavior;
                        rebuildInPlace();
                    }
                });
        addHubGroup(SettingsRegistry.Group.LANGUAGE,
                HarpyI18n.t("settings.group_language", "language & translation"),
                expLanguage, new Runnable() {
                    @Override
                    public void run() {
                        expLanguage = !expLanguage;
                        rebuildInPlace();
                    }
                });
        addHubGroup(SettingsRegistry.Group.ACCOUNT,
                HarpyI18n.t("settings.group_account", "account & safety"), expAccount,
                new Runnable() {
                    @Override
                    public void run() {
                        expAccount = !expAccount;
                        rebuildInPlace();
                    }
                });
        addHubGroup(SettingsRegistry.Group.DATA,
                HarpyI18n.t("settings.group_data", "data & storage"), expData,
                new Runnable() {
                    @Override
                    public void run() {
                        expData = !expData;
                        rebuildInPlace();
                    }
                });
    }

    private void addHubGroup(SettingsRegistry.Group group, String title, boolean expanded,
                             Runnable toggle) {
        LinearLayout card = expansionCard(title, expanded, toggle);
        for (final SettingsRegistry.Entry entry : SettingsRegistry.inGroup(group)) {
            if (entry.action == SettingsRegistry.Action.SECTION) {
                addHubRow(card, entry.icon, entry.label, entry.subtitle, entry.section);
            } else {
                addHubActionRow(card, entry.icon, entry.label, entry.subtitle,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                performEntry(entry);
                            }
                        });
            }
        }
        hubBody.addView(card, topMarginParams(16));
    }

    private void addHubActionRow(LinearLayout card, HarpyIcons.Icon iconKind, String label,
                                 String subtitle, final View.OnClickListener click) {
        LinearLayout body = (LinearLayout) card.findViewWithTag("expansion_body");
        if (body == null) return;
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));
        row.setOnClickListener(click);
        ImageView icon = HarpyIcons.create(activity, iconKind, dp(20), theme.text);
        icon.setPadding(dp(10), dp(10), dp(10), dp(10));
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        row.addView(icon);
        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(16);
        labelView.setTypeface(Fonts.comfortaa(activity, false));
        labelView.setTextColor(theme.text);
        texts.addView(labelView);
        if (subtitle != null) {
            TextView sub = new TextView(activity);
            sub.setText(subtitle);
            sub.setTextSize(13);
            sub.setTypeface(Fonts.openSans(activity, false));
            sub.setTextColor(theme.subtext);
            texts.addView(sub, topMarginParams(2));
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        lp.leftMargin = dp(12);
        row.addView(texts, lp);
        body.addView(row);
    }

    private LinearLayout expansionCard(String title, boolean expanded,
                                       final Runnable onToggle) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(14), dp(16), dp(14));
        TextView titleView = new TextView(activity);
        titleView.setText(title);
        titleView.setTextSize(16);
        titleView.setTypeface(Fonts.comfortaa(activity, false));
        titleView.setTextColor(theme.text);
        header.addView(titleView, new LinearLayout.LayoutParams(0, -2, 1f));
        ImageView chevron = HarpyIcons.create(activity,
                HarpyIcons.Icon.CHEVRON_DOWN, dp(18), theme.subtext);
        chevron.setPadding(dp(4), dp(4), dp(4), dp(4));
        chevron.setRotation(expanded ? 180f : 0f);
        header.addView(chevron, new LinearLayout.LayoutParams(dp(28), dp(28)));
        header.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onToggle.run();
            }
        });
        card.addView(header);

        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), 0, dp(16), dp(16));
        body.setVisibility(expanded ? View.VISIBLE : View.GONE);
        body.setTag("expansion_body");
        card.addView(body);
        card.setTag("expansion_card");
        return card;
    }

    private void addHubRow(LinearLayout card, HarpyIcons.Icon iconKind, String label,
                           String subtitle, final Section destination) {
        LinearLayout body = (LinearLayout) card.findViewWithTag("expansion_body");
        if (body == null) return;
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSection(destination);
            }
        });

        ImageView icon = HarpyIcons.create(activity, iconKind, dp(20), theme.text);
        icon.setPadding(dp(10), dp(10), dp(10), dp(10));
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        row.addView(icon);

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(16);
        labelView.setTypeface(Fonts.comfortaa(activity, false));
        labelView.setTextColor(theme.text);
        texts.addView(labelView);
        if (subtitle != null) {
            TextView sub = new TextView(activity);
            sub.setText(subtitle);
            sub.setTextSize(13);
            sub.setTypeface(Fonts.openSans(activity, false));
            sub.setTextColor(theme.subtext);
            texts.addView(sub, topMarginParams(2));
        }
        LinearLayout.LayoutParams labelParams =
                new LinearLayout.LayoutParams(0, -2, 1f);
        labelParams.leftMargin = dp(12);
        row.addView(texts, labelParams);
        body.addView(row);
    }

    // ---- Theme ----

    private void buildThemeContent() {
        content.addView(buildHeader(HarpyI18n.t("settings.theme", "theme"), true),
                topMarginParams(8));
        java.util.List<HarpyTheme> presets = HarpyTheme.pickerThemes(activity);
        for (int i = 0; i < presets.size(); i++) {
            content.addView(buildThemeRow(presets.get(i), false),
                    i == 0 ? topMarginParams(8) : topMarginParams(10));
        }
        if (!customThemes.isEmpty()) {
            View divider = new View(activity);
            divider.setBackgroundColor(theme.divider);
            LinearLayout.LayoutParams divParams =
                    new LinearLayout.LayoutParams(-1, Math.max(1, dp(1)));
            divParams.topMargin = dp(12);
            content.addView(divider, divParams);
            for (HarpyTheme custom : customThemes) {
                content.addView(buildThemeRow(custom, true), topMarginParams(12));
            }
        }
        content.addView(buildCreateCustomRow(), topMarginParams(10));
    }

    private View buildCreateCustomRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(android.graphics.Color.TRANSPARENT);
        bg.setStroke(dp(1), theme.divider);
        bg.setCornerRadius(dp(12));
        row.setBackground(bg);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onCreateCustomTheme();
            }
        });
        ImageView plus = HarpyIcons.create(activity, HarpyIcons.Icon.PLUS, dp(20), theme.text);
        plus.setPadding(dp(4), dp(4), dp(4), dp(4));
        plus.setLayoutParams(new LinearLayout.LayoutParams(dp(28), dp(28)));
        row.addView(plus);
        TextView label = new TextView(activity);
        label.setText(HarpyI18n.t("settings.create_custom_theme",
                "create custom theme"));
        label.setTextSize(16);
        label.setTypeface(Fonts.comfortaaLight(activity));
        label.setTextColor(theme.text);
        LinearLayout.LayoutParams labelParams =
                new LinearLayout.LayoutParams(-2, -2);
        labelParams.leftMargin = dp(12);
        label.setLayoutParams(labelParams);
        row.addView(label);
        return row;
    }

    private View buildThemeRow(final HarpyTheme preset, final boolean custom) {
        final int index = preset.index;
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(10), dp(8), dp(10));
        GradientDrawable rowBg = new GradientDrawable();
        rowBg.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);
        int[] bgSrc = preset.backgroundColors;
        if (bgSrc == null || bgSrc.length == 0) {
            rowBg.setColors(new int[]{preset.background, preset.background});
        } else if (bgSrc.length == 1) {
            rowBg.setColors(new int[]{bgSrc[0], bgSrc[0]});
        } else {
            rowBg.setColors(bgSrc.clone());
        }
        rowBg.setCornerRadius(dp(12));
        boolean selected = index == theme.index;
        boolean isLightAssigned = index == systemLightIndex;
        boolean isDarkAssigned = index == systemDarkIndex;
        boolean systemAssigned = isLightAssigned || isDarkAssigned;
        if (selected) {
            rowBg.setStroke(Math.max(1, dp(1)), theme.primary);
        } else if (systemAssigned) {
            rowBg.setStroke(Math.max(1, dp(1)), theme.divider);
        }
        row.setBackground(rowBg);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (custom && index == theme.index) {
                    host.onEditCustomTheme(index);
                } else {
                    host.onThemeSelected(index);
                }
            }
        });

        TextView name = new TextView(activity);
        name.setText(preset.name);
        name.setTextSize(16);
        name.setTypeface(Fonts.comfortaaLight(activity));
        name.setTextColor(preset.text);
        row.addView(name, new LinearLayout.LayoutParams(0, -2, 1f));

        boolean nightNow = isNight(activity);
        if (isLightAssigned) {
            int tint = (selected && !nightNow) ? preset.secondary : preset.subtext;
            ImageView marker = HarpyIcons.create(activity, HarpyIcons.Icon.SUN,
                    dp(20), tint);
            marker.setPadding(dp(4), dp(4), dp(4), dp(4));
            marker.setLayoutParams(new LinearLayout.LayoutParams(dp(30), dp(30)));
            row.addView(marker);
        }
        if (isDarkAssigned) {
            int tint = (selected && nightNow) ? preset.secondary : preset.subtext;
            ImageView marker = HarpyIcons.create(activity, HarpyIcons.Icon.MOON,
                    dp(20), tint);
            marker.setPadding(dp(4), dp(4), dp(4), dp(4));
            LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(dp(30), dp(30));
            if (isLightAssigned) mp.leftMargin = dp(4);
            marker.setLayoutParams(mp);
            row.addView(marker);
        }

        ImageView more = HarpyIcons.create(activity,
                HarpyIcons.Icon.ELLIPSIS_VERTICAL, dp(20), preset.text);
        more.setPadding(dp(8), dp(8), dp(8), dp(8));
        more.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(36)));
        more.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showThemeSheet(preset, custom);
            }
        });
        row.addView(more);
        return row;
    }

    private void showThemeSheet(final HarpyTheme preset, final boolean custom) {
        final FrameLayout overlay = sheetOverlay();
        if (overlay == null) return;
        LinearLayout panel = sheetPanel(overlay);
        addSheetHandle(panel);
        TextView title = new TextView(activity);
        title.setText(preset.name);
        title.setTextSize(16);
        title.setTypeface(Fonts.comfortaa(activity, true));
        title.setTextColor(theme.accent);
        title.setGravity(Gravity.CENTER);
        title.setPadding(dp(16), dp(8), dp(16), dp(12));
        panel.addView(title);

        if (custom) {
            panel.addView(sheetRow(overlay, HarpyIcons.Icon.DELETE,
                    HarpyI18n.t("common.delete", "delete"),
                    theme.error, true, new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            dismissOverlay(overlay);
                            host.onDeleteCustomTheme(preset.index);
                        }
                    }));
            panel.addView(sheetRow(overlay, HarpyIcons.Icon.EDIT,
                    HarpyI18n.t("common.edit", "edit"),
                    theme.text, false, new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            dismissOverlay(overlay);
                            host.onEditCustomTheme(preset.index);
                        }
                    }));
        }
        final boolean isLightAssigned = preset.index == systemLightIndex;
        final boolean isDarkAssigned = preset.index == systemDarkIndex;
        panel.addView(sheetRow(overlay, HarpyIcons.Icon.SUN,
                isLightAssigned
                        ? HarpyI18n.t("settings.used_light_theme",
                                "used as system light theme")
                        : HarpyI18n.t("settings.use_light_theme",
                                "use as system light theme"),
                isLightAssigned ? theme.accent : theme.text, isLightAssigned,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dismissOverlay(overlay);
                        host.onSystemThemeAssigned(true, preset.index);
                    }
                }));
        panel.addView(sheetRow(overlay, HarpyIcons.Icon.MOON,
                isDarkAssigned
                        ? HarpyI18n.t("settings.used_dark_theme",
                                "used as system dark theme")
                        : HarpyI18n.t("settings.use_dark_theme",
                                "use as system dark theme"),
                isDarkAssigned ? theme.accent : theme.text, isDarkAssigned,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dismissOverlay(overlay);
                        host.onSystemThemeAssigned(false, preset.index);
                    }
                }));
        attachSheet(overlay, panel);
    }

    // ---- Display ----

    private void buildDisplayContent() {
        content.addView(buildHeader(HarpyI18n.t("settings.display", "display"), true),
                topMarginParams(16));
        content.addView(buildPreviewCard(), topMarginParams(16));
        content.addView(anchored("display_layout_mode", buildValueNavRow(HarpyIcons.Icon.LAYOUT,
                HarpyI18n.t("settings.layout_mode", "layout mode"),
                layoutModeSummary(), new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showLayoutModeDialog();
                    }
                })), topMarginParams(16));
        content.addView(anchored("display_side_column", buildSwitchRow(HarpyIcons.Icon.RECT_DOCK,
                HarpyI18n.t("settings.side_column", "right side column"),
                HarpyI18n.t("settings.side_column_desc",
                        "show trends, who to follow and shortcuts on wide tablet windows (>=1200dp)"),
                sideColumnEnabled, CHOICE_SIDE_COLUMN)), topMarginParams(12));

        LinearLayout fontCard = expansionCard(
                HarpyI18n.t("settings.font", "font"), expFont, new Runnable() {
            @Override
            public void run() {
                expFont = !expFont;
                rebuildInPlace();
            }
        });
        LinearLayout fontBody = (LinearLayout) fontCard.findViewWithTag("expansion_body");
        fontBody.addView(buildFontSizeSliderRow());
        fontBody.addView(buildValueNavRow(HarpyIcons.Icon.TEXTFORMAT,
                HarpyI18n.t("settings.body_font", "body font"),
                bodyFontFamily, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        host.onOpenFontSelection(FontSelectionPage.MODE_BODY);
                    }
                }), topMarginParams(8));
        fontBody.addView(buildValueNavRow(HarpyIcons.Icon.TEXTFORMAT,
                HarpyI18n.t("settings.display_font", "display font"),
                displayFontFamily, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        host.onOpenFontSelection(FontSelectionPage.MODE_DISPLAY);
                    }
                }), topMarginParams(8));
        content.addView(anchored("display_font", fontCard), topMarginParams(16));

        content.addView(anchored("display_compact", buildSwitchRow(HarpyIcons.Icon.COMPACT,
                HarpyI18n.t("settings.compact_layout", "compact layout"),
                HarpyI18n.t("settings.compact_layout_desc",
                        "use a visually dense layout"), compact, CHOICE_COMPACT)),
                topMarginParams(16));
        content.addView(anchored("display_absolute_time", buildSwitchRow(HarpyIcons.Icon.CALENDAR,
                HarpyI18n.t("settings.show_absolute_time",
                        "show absolute tweet time"),
                null, showAbsoluteTime, CHOICE_ABSOLUTE)),
                topMarginParams(16));

        View swipeRightRow = buildSubtitleNavRow(HarpyIcons.Icon.SEEK_FWD,
                HarpyI18n.t("settings.swipe_right", "swipe right on a tweet"),
                swipeActionLabel(swipeRightAction), true,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showSwipeActionDialog(true);
                    }
                });
        swipeRightValueView = (TextView) swipeRightRow.findViewWithTag("row_subtitle");
        content.addView(anchored("display_swipe_right", swipeRightRow), topMarginParams(12));

        View swipeLeftRow = buildSubtitleNavRow(HarpyIcons.Icon.SEEK_BACK,
                HarpyI18n.t("settings.swipe_left", "swipe left on a tweet"),
                swipeActionLabel(swipeLeftAction), true,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showSwipeActionDialog(false);
                    }
                });
        swipeLeftValueView = (TextView) swipeLeftRow.findViewWithTag("row_subtitle");
        content.addView(anchored("display_swipe_left", swipeLeftRow), topMarginParams(12));
    }

    private String layoutModeLabel(String mode) {
        String normalized = HarpyLayout.normalizeMode(mode);
        if (HarpyLayout.MODE_TABLET.equals(normalized)) {
            return HarpyI18n.t("layout_mode.tablet", "tablet");
        }
        if (HarpyLayout.MODE_MOBILE.equals(normalized)) {
            return HarpyI18n.t("layout_mode.mobile", "mobile");
        }
        return HarpyI18n.t("layout_mode.auto", "auto");
    }

    private String layoutModeSummary() {
        String mode = HarpyLayout.normalizeMode(layoutMode);
        if (HarpyLayout.MODE_AUTO.equals(mode)) {
            String effective = layoutIsTablet
                    ? HarpyI18n.t("layout_mode.tablet", "tablet")
                    : HarpyI18n.t("layout_mode.mobile", "mobile");
            return HarpyI18n.tf("settings.layout_mode_auto_value",
                    "auto · %1$s (%2$d×%3$d dp)",
                    effective, Integer.valueOf(layoutWidthDp),
                    Integer.valueOf(layoutHeightDp));
        }
        if (HarpyLayout.MODE_TABLET.equals(mode) && !layoutIsTablet) {
            return HarpyI18n.t("settings.layout_mode_tablet_fallback",
                    "tablet (window too narrow; using mobile)");
        }
        return layoutModeLabel(mode);
    }

    private void showLayoutModeDialog() {
        final String[] codes = {
                HarpyLayout.MODE_AUTO,
                HarpyLayout.MODE_MOBILE,
                HarpyLayout.MODE_TABLET,
        };
        String[] labels = {
                HarpyI18n.t("settings.layout_mode_auto", "auto (detect window size)"),
                HarpyI18n.t("settings.layout_mode_mobile", "mobile (capsule navigation)"),
                HarpyI18n.t("settings.layout_mode_tablet", "tablet (left sidebar)"),
        };
        int selected = 0;
        for (int i = 0; i < codes.length; i++) {
            if (codes[i].equals(HarpyLayout.normalizeMode(layoutMode))) {
                selected = i;
                break;
            }
        }
        showRadioDialog(HarpyI18n.t("settings.layout_mode", "layout mode"),
                labels, selected, new RadioListener() {
                    @Override
                    public void onSelected(int index) {
                        if (index < 0 || index >= codes.length) return;
                        layoutMode = codes[index];
                        host.onLayoutModeChanged(codes[index]);
                    }
                });
    }

    private static final String[] SWIPE_ACTION_CODES = {
            "none", "like", "reply", "retweet", "more", "open"};

    private static String normalizeSwipeAction(String value, String fallback) {
        if (value != null) {
            for (String code : SWIPE_ACTION_CODES) {
                if (code.equals(value)) return value;
            }
        }
        return fallback;
    }

    private String swipeActionLabel(String code) {
        if ("like".equals(code)) {
            return HarpyI18n.t("settings.swipe_action_like", "like");
        }
        if ("reply".equals(code)) {
            return HarpyI18n.t("settings.swipe_action_reply", "reply");
        }
        if ("retweet".equals(code)) {
            return HarpyI18n.t("settings.swipe_action_retweet", "retweet");
        }
        if ("more".equals(code)) {
            return HarpyI18n.t("settings.swipe_action_more", "more menu");
        }
        if ("open".equals(code)) {
            return HarpyI18n.t("settings.swipe_action_open", "open tweet");
        }
        return HarpyI18n.t("settings.swipe_action_none", "none");
    }

    private void showSwipeActionDialog(final boolean rightward) {
        String[] labels = new String[SWIPE_ACTION_CODES.length];
        for (int i = 0; i < SWIPE_ACTION_CODES.length; i++) {
            labels[i] = swipeActionLabel(SWIPE_ACTION_CODES[i]);
        }
        String current = rightward ? swipeRightAction : swipeLeftAction;
        int selected = 0;
        for (int i = 0; i < SWIPE_ACTION_CODES.length; i++) {
            if (SWIPE_ACTION_CODES[i].equals(current)) {
                selected = i;
                break;
            }
        }
        showRadioDialog(HarpyI18n.t(rightward ? "settings.swipe_right" : "settings.swipe_left",
                        rightward ? "swipe right on a tweet" : "swipe left on a tweet"),
                labels, selected, new RadioListener() {
                    @Override
                    public void onSelected(int index) {
                        if (index < 0 || index >= SWIPE_ACTION_CODES.length) return;
                        String code = SWIPE_ACTION_CODES[index];
                        if (rightward) {
                            swipeRightAction = code;
                            if (swipeRightValueView != null) {
                                swipeRightValueView.setText(swipeActionLabel(code));
                            }
                        } else {
                            swipeLeftAction = code;
                            if (swipeLeftValueView != null) {
                                swipeLeftValueView.setText(swipeActionLabel(code));
                            }
                        }
                        try {
                            activity.getSharedPreferences("f4t_harpy",
                                    android.content.Context.MODE_PRIVATE)
                                    .edit()
                                    .putString(rightward
                                            ? "timelineSwipeRightAction"
                                            : "timelineSwipeLeftAction", code)
                                    .apply();
                        } catch (Throwable ignored) {
                        }
                    }
                });
    }

    private View buildPreviewCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);

        LinearLayout topRow = new LinearLayout(activity);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout avatarSlot = new FrameLayout(activity);
        GradientDrawable avatarBg = new GradientDrawable();
        avatarBg.setShape(GradientDrawable.OVAL);
        avatarBg.setColor(HarpyTheme.withAlpha(theme.accent, 0x33));
        avatarSlot.setBackground(avatarBg);
        Bitmap avatarArt = HarpyLogo.avatarBitmap(activity);
        if (avatarArt == null) avatarArt = HarpyLogo.bitmap(activity);
        if (avatarArt != null) {
            ImageView avatar = new ImageView(activity);
            avatar.setImageBitmap(avatarArt);
            avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
            avatar.setColorFilter(HarpyTheme.withAlpha(theme.text, 0xCC),
                    android.graphics.PorterDuff.Mode.SRC_ATOP);
            avatar.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setOval(0, 0, view.getWidth(), view.getHeight());
                }
            });
            avatar.setClipToOutline(true);
            avatarSlot.addView(avatar, new FrameLayout.LayoutParams(dp(40), dp(40)));
        }
        topRow.addView(avatarSlot, new LinearLayout.LayoutParams(dp(40), dp(40)));

        LinearLayout names = new LinearLayout(activity);
        names.setOrientation(LinearLayout.VERTICAL);
        previewNameView = new TextView(activity);
        previewNameView.setText("鈴仙・Ｕ・イナバ");
        previewNameView.setTextSize(16 + fontDelta);
        previewNameView.setTypeface(Fonts.openSans(activity, true));
        previewNameView.setTextColor(theme.text);
        names.addView(previewNameView);

        previewHandleView = new TextView(activity);
        previewHandleView.setText("@reisen \u00B7 " + previewTimeText());
        previewHandleView.setTextSize(14 + fontDelta);
        previewHandleView.setTypeface(Fonts.openSans(activity, false));
        previewHandleView.setTextColor(theme.subtext);
        LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(-2, -2);
        handleParams.topMargin = dp(2);
        names.addView(previewHandleView, handleParams);

        LinearLayout.LayoutParams namesParams =
                new LinearLayout.LayoutParams(0, -2, 1f);
        namesParams.leftMargin = dp(12);
        topRow.addView(names, namesParams);
        card.addView(topRow);

        previewBodyView = new TextView(activity);
        previewBodyView.setText(previewBodyText());
        previewBodyView.setTextSize(16 + fontDelta);
        previewBodyView.setTypeface(Fonts.openSans(activity, false));
        previewBodyView.setTextColor(theme.text);
        previewBodyView.setLineSpacing(0f, 1.2f);
        card.addView(previewBodyView, topMarginParams(10));

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        int[] actionIcons = {0, 0, 0};
        HarpyIcons.Icon[] icons = {
                HarpyIcons.Icon.REPEAT, HarpyIcons.Icon.HEART, HarpyIcons.Icon.BUBBLE_LEFT};
        for (int i = 0; i < icons.length; i++) {
            ImageView icon = HarpyIcons.create(activity, icons[i], dp(20), theme.subtext);
            icon.setPadding(dp(10), dp(10), dp(10), dp(10));
            LinearLayout.LayoutParams ip =
                    new LinearLayout.LayoutParams(dp(40), dp(40));
            if (i > 0) ip.leftMargin = dp(16);
            actions.addView(icon, ip);
            actionIcons[i] = i;
        }
        card.addView(actions, topMarginParams(6));
        return card;
    }

    private String previewTimeText() {
        if (theme.showAbsoluteTime) {
            return new SimpleDateFormat(theme.use24Hour
                    ? "MMM d, yyyy \u00B7 HH:mm" : "MMM d, yyyy \u00B7 h:mm a",
                    Locale.US).format(new Date());
        }
        return HarpyI18n.t("settings.moment_ago_short", "a moment ago");
    }

    private CharSequence previewBodyText() {
        return "(\u3000ﾟ∀ﾟ)o彡゜えーりん！えーりん！";
    }

    private View buildFontSizeSliderRow() {
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(0, dp(4), 0, dp(4));

        LinearLayout labelRow = new LinearLayout(activity);
        labelRow.setOrientation(LinearLayout.HORIZONTAL);
        labelRow.setGravity(Gravity.CENTER_VERTICAL);
        ImageView icon = HarpyIcons.create(activity,
                HarpyIcons.Icon.TEXTFORMAT_SIZE, dp(20), theme.text);
        icon.setPadding(dp(6), dp(6), dp(6), dp(6));
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(32), dp(32)));
        labelRow.addView(icon);
        TextView label = new TextView(activity);
        label.setText(HarpyI18n.t("settings.font_size", "font size"));
        label.setTextSize(16);
        label.setTypeface(Fonts.comfortaa(activity, false));
        label.setTextColor(theme.text);
        labelRow.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));
        final String[] tiers = fontTiers();
        fontDeltaView = new TextView(activity);
        fontDeltaView.setText(tiers[nearestDeltaIndex(fontDelta)]);
        fontDeltaView.setTextSize(14);
        fontDeltaView.setTypeface(Fonts.openSans(activity, false));
        fontDeltaView.setTextColor(theme.subtext);
        labelRow.addView(fontDeltaView);
        column.addView(labelRow);

        HarpySlider slider = new HarpySlider(activity, theme);
        slider.setMax(FONT_DELTAS.length - 1);
        slider.setProgress(nearestDeltaIndex(fontDelta));
        slider.setShowStepTicks(true);
        slider.setPadding(dp(4), dp(4), dp(4), dp(4));
        slider.setOnChangeListener(new HarpySlider.OnChangeListener() {
            @Override
            public void onProgressChanged(HarpySlider bar, int progress, boolean fromUser) {
                int clamped = Math.max(0, Math.min(FONT_DELTAS.length - 1, progress));
                int delta = FONT_DELTAS[clamped];
                if (fontDeltaView != null) {
                    fontDeltaView.setText(tiers[clamped]);
                }
                applyPreviewFontDelta(delta);
            }

            @Override
            public void onStartTrackingTouch(HarpySlider bar) {
            }

            @Override
            public void onStopTrackingTouch(HarpySlider bar) {
                host.onFontDeltaChanged(FONT_DELTAS[
                        Math.max(0, Math.min(FONT_DELTAS.length - 1, bar.getProgress()))]);
            }
        });
        column.addView(slider, topMarginParams(4));
        return column;
    }

    private void applyPreviewFontDelta(int delta) {
        if (previewNameView != null) previewNameView.setTextSize(16 + delta);
        if (previewHandleView != null) previewHandleView.setTextSize(14 + delta);
        if (previewBodyView != null) previewBodyView.setTextSize(16 + delta);
    }

    // ---- Media ----

    private void buildMediaContent() {
        content.addView(buildHeader(HarpyI18n.t("settings.media", "media"), true),
                topMarginParams(16));
        content.addView(spacer(16));

        String[] quality = qualityModes();
        View qualityRow = buildSubtitleNavRow(HarpyIcons.Icon.PHOTO,
                HarpyI18n.t("settings.tweet_image_quality", "tweet image quality"),
                quality[mediaQualityMode], true,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showRadioDialog(HarpyI18n.t("settings.quality_dialog",
                                        "change when tweet images use the best quality"),
                                qualityModes(), mediaQualityMode,
                                new RadioListener() {
                                    @Override
                                    public void onSelected(int mode) {
                                        mediaQualityMode = mode;
                                        if (qualityValueView != null) {
                                            qualityValueView.setText(qualityModes()[mode]);
                                        }
                                        host.onMediaQualityModeChanged(mode);
                                    }
                                });
                    }
                });
        qualityValueView = (TextView) qualityRow.findViewWithTag("row_subtitle");
        content.addView(anchored("media_quality", qualityRow), topMarginParams(8));

        LinearLayout note = new LinearLayout(activity);
        note.setOrientation(LinearLayout.HORIZONTAL);
        note.setGravity(Gravity.TOP);
        note.setPadding(dp(8), dp(8), dp(8), dp(2));
        ImageView infoIcon = HarpyIcons.create(activity,
                HarpyIcons.Icon.INFO, dp(20), theme.accent);
        infoIcon.setLayoutParams(new LinearLayout.LayoutParams(dp(20), dp(20)));
        note.addView(infoIcon);
        TextView noteText = new TextView(activity);
        noteText.setText(HarpyI18n.t("settings.media_quality_note",
                "higher image quality uses more data"));
        noteText.setTextSize(14);
        noteText.setTypeface(Fonts.openSans(activity, false));
        noteText.setTextColor(theme.subtext);
        LinearLayout.LayoutParams noteParams =
                new LinearLayout.LayoutParams(0, -2, 1f);
        noteParams.leftMargin = dp(32);
        note.addView(noteText, noteParams);
        content.addView(note, topMarginParams(8));

        content.addView(anchored("media_crop", buildSwitchRow(HarpyIcons.Icon.CROP,
                HarpyI18n.t("settings.crop_image", "crop tweet image"),
                HarpyI18n.t("settings.crop_image_desc", "reduces height"),
                cropImage, CHOICE_CROP)), topMarginParams(16));
        content.addView(anchored("media_data_saver", buildSwitchRow(HarpyIcons.Icon.GAUGE,
                HarpyI18n.t("settings.data_saver", "data saver"),
                HarpyI18n.t("settings.data_saver_desc",
                        "reduces image quality and stops autoplay"),
                dataSaver, CHOICE_DATA_SAVER)), topMarginParams(12));
        content.addView(anchored("media_hide_sensitive", buildSwitchRow(HarpyIcons.Icon.EYE_SLASH,
                HarpyI18n.t("settings.hide_sensitive", "hide possibly sensitive media"),
                null, hideSensitive, CHOICE_HIDE_SENSITIVE)),
                topMarginParams(12));
        content.addView(anchored("media_open_links", buildSwitchRow(HarpyIcons.Icon.LINK,
                HarpyI18n.t("settings.open_links_externally", "open links externally"),
                null, openLinksExternally, CHOICE_OPEN_LINKS)), topMarginParams(12));
        content.addView(anchored("media_default_links", buildSubtitleNavRow(HarpyIcons.Icon.LINK,
                HarpyI18n.t("settings.default_links", "open X links in Harpy"),
                HarpyI18n.t("settings.default_links_desc",
                        "enable x.com, twitter.com & t.co in system default link settings"),
                true,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        openSystemAppLinkSettings();
                    }
                })), topMarginParams(12));

        LinearLayout autoplayCard = expansionCard(
                HarpyI18n.t("settings.autoplay", "autoplay"), expAutoplay,
                new Runnable() {
                    @Override
                    public void run() {
                        expAutoplay = !expAutoplay;
                        rebuildInPlace();
                    }
                });
        LinearLayout autoplayBody =
                (LinearLayout) autoplayCard.findViewWithTag("expansion_body");
        String[] autoplay = autoplayModes();
        View gifsRow = buildSubtitleNavRow(HarpyIcons.Icon.PLAY_CIRCLE,
                HarpyI18n.t("settings.autoplay_gifs", "autoplay gifs"),
                autoplay[autoplayGifsMode], true,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showRadioDialog(HarpyI18n.t("settings.autoplay_gifs_dialog",
                                        "change when gifs should automatically play"),
                                autoplayModes(), autoplayGifsMode,
                                new RadioListener() {
                                    @Override
                                    public void onSelected(int mode) {
                                        autoplayGifsMode = mode;
                                        if (autoplayGifsValueView != null) {
                                            autoplayGifsValueView.setText(
                                                    autoplayModes()[mode]);
                                        }
                                        host.onAutoplayGifsModeChanged(mode);
                                    }
                                });
                    }
                });
        autoplayGifsValueView = (TextView) gifsRow.findViewWithTag("row_subtitle");
        autoplayBody.addView(gifsRow);
        View videosRow = buildSubtitleNavRow(HarpyIcons.Icon.PLAY_CIRCLE,
                HarpyI18n.t("settings.autoplay_videos", "autoplay videos"),
                autoplay[autoplayVideosMode], true,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showRadioDialog(HarpyI18n.t("settings.autoplay_videos_dialog",
                                        "change when videos should automatically play"),
                                autoplayModes(), autoplayVideosMode,
                                new RadioListener() {
                                    @Override
                                    public void onSelected(int mode) {
                                        autoplayVideosMode = mode;
                                        if (autoplayVideosValueView != null) {
                                            autoplayVideosValueView.setText(
                                                    autoplayModes()[mode]);
                                        }
                                        host.onAutoplayVideosModeChanged(mode);
                                    }
                                });
                    }
                });
        autoplayVideosValueView = (TextView) videosRow.findViewWithTag("row_subtitle");
        autoplayBody.addView(videosRow, topMarginParams(8));
        autoplayBody.addView(buildSwitchRow(HarpyIcons.Icon.VOLUME_OFF,
                HarpyI18n.t("settings.start_muted", "start video playback muted"),
                null, startMuted, CHOICE_MUTED),
                topMarginParams(8));
        content.addView(anchored("media_autoplay", autoplayCard), topMarginParams(16));

        LinearLayout downloadCard = expansionCard(
                HarpyI18n.t("settings.download", "download"), expDownload,
                new Runnable() {
                    @Override
                    public void run() {
                        expDownload = !expDownload;
                        rebuildInPlace();
                    }
                });
        LinearLayout downloadBody =
                (LinearLayout) downloadCard.findViewWithTag("expansion_body");
        downloadBody.addView(buildSwitchRow(HarpyIcons.Icon.DOWNLOAD,
                HarpyI18n.t("settings.show_download_dialog", "show download dialog"),
                null, showDownloadDialog, CHOICE_SHOW_DOWNLOAD));
        String[] kinds = {DownloadPathDialog.KIND_IMAGE, DownloadPathDialog.KIND_GIF,
                DownloadPathDialog.KIND_VIDEO};
        String[] kindLabels = {
                HarpyI18n.t("settings.kind_image", "image"),
                HarpyI18n.t("settings.kind_gif", "gif"),
                HarpyI18n.t("settings.kind_video", "video")};
        for (int i = 0; i < kinds.length; i++) {
            String title = HarpyI18n.tf("media.kind_download_location",
                    "%s download location", kindLabels[i]);
            downloadBody.addView(buildLocationRow(kinds[i], title),
                    topMarginParams(8));
        }
        content.addView(anchored("media_download", downloadCard), topMarginParams(16));
    }

    private View buildLocationRow(final String kind, String title) {
        String[] loc = DownloadPathDialog.locationFor(activity, kind);
        final TextView value = new TextView(activity);
        value.setText("/storage/emulated/0/" + loc[2]);
        value.setTag("loc_value_" + kind);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        row.setBackground(bg);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String[] cur = DownloadPathDialog.locationFor(activity, kind);
                DownloadPathDialog.show(activity, theme, title,
                        cur[0], cur[1], new DownloadPathDialog.Listener() {
                            @Override
                            public void onPathSelected(String baseDir, String subDir) {
                                host.onDownloadLocationChanged(kind, baseDir, subDir);
                                String rel = baseDir
                                        + (!subDir.isEmpty() ? "/" + subDir : "");
                                value.setText("/storage/emulated/0/" + rel);
                            }

                            @Override
                            public void onCanceled() {
                            }
                        });
            }
        });
        ImageView icon = HarpyIcons.create(activity,
                HarpyIcons.Icon.FOLDER, dp(20), theme.text);
        icon.setPadding(dp(6), dp(6), dp(6), dp(6));
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(32), dp(32)));
        row.addView(icon);
        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(activity);
        titleView.setText(title);
        titleView.setTextSize(16);
        titleView.setTypeface(Fonts.comfortaa(activity, false));
        titleView.setTextColor(theme.text);
        texts.addView(titleView);
        value.setTextSize(13);
        value.setTypeface(Fonts.openSans(activity, false));
        value.setTextColor(theme.subtext);
        value.setSingleLine(true);
        value.setEllipsize(TextUtilsTruncate());
        texts.addView(value, topMarginParams(2));
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
        tp.leftMargin = dp(12);
        row.addView(texts, tp);
        return row;
    }

    private TextUtils.TruncateAt TextUtilsTruncate() {
        return android.text.TextUtils.TruncateAt.END;
    }

    // ---- General ----

    private void buildGeneralContent() {
        content.addView(buildHeader(HarpyI18n.t("settings.general", "general"), true),
                topMarginParams(16));
        content.addView(spacer(16));
        content.addView(anchored("general_performance", buildSwitchRow(HarpyIcons.Icon.GAUGE,
                HarpyI18n.t("settings.performance_mode", "performance mode"),
                HarpyI18n.t("settings.performance_desc", "reduces animations and effects"),
                performanceMode, CHOICE_PERFORMANCE)),
                topMarginParams(12));
        content.addView(anchored("general_24h", buildSwitchRow(HarpyIcons.Icon.CLOCK,
                HarpyI18n.t("settings.use_24h", "always use 24-hour time format"),
                null, use24Hour, CHOICE_24H)),
                topMarginParams(12));
        final String[] fabOptions = {
                HarpyI18n.t("settings.function_button_topbar", "top bar"),
                HarpyI18n.t("settings.function_button_floating", "floating button"),
        };
        content.addView(anchored("general_function_button", buildSubtitleNavRow(HarpyIcons.Icon.SLIDERS,
                HarpyI18n.t("settings.function_button_position", "function button position"),
                fabOptions[floatingCompose ? 1 : 0],
                true,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showRadioDialog(HarpyI18n.t("settings.function_button_position",
                                        "function button position"),
                                fabOptions, floatingCompose ? 1 : 0,
                                new RadioListener() {
                                    @Override
                                    public void onSelected(int index) {
                                        floatingCompose = index == 1;
                                        host.onFunctionButtonPositionChanged(floatingCompose);
                                        rebuildInPlace();
                                    }
                                });
                    }
                })), topMarginParams(12));

        LinearLayout appBarCard = expansionCard(
                HarpyI18n.t("settings.home_app_bar", "home app bar"), expHomeAppBar,
                new Runnable() {
                    @Override
                    public void run() {
                        expHomeAppBar = !expHomeAppBar;
                        rebuildInPlace();
                    }
                });
        LinearLayout appBarBody =
                (LinearLayout) appBarCard.findViewWithTag("expansion_body");
        if (layoutIsTablet) {
            TextView hint = new TextView(activity);
            hint.setText(HarpyI18n.t("settings.layout_mobile_only_hint",
                    "Top/bottom bar settings apply to Mobile layout only; Tablet uses the left sidebar."));
            hint.setTextSize(12);
            hint.setTypeface(Fonts.openSans(activity, false));
            hint.setTextColor(theme.subtext);
            hint.setPadding(0, dp(4), 0, dp(8));
            appBarBody.addView(hint, new LinearLayout.LayoutParams(-1, -2));
        }
        appBarBody.addView(buildSwitchRow(HarpyIcons.Icon.RECT,
                HarpyI18n.t("settings.auto_hide_bar", "automatically hide app bar"),
                HarpyI18n.t("settings.auto_hide_bar_desc", "when scrolling down"),
                hideAppBar, CHOICE_APP_BAR));
        appBarBody.addView(buildSwitchRow(HarpyIcons.Icon.RECT_DOCK,
                HarpyI18n.t("settings.bottom_bar", "bottom app bar"),
                HarpyI18n.t("settings.bottom_bar_desc", "position the app bar at the bottom"),
                bottomAppBar, CHOICE_BOTTOM_BAR), topMarginParams(8));
        content.addView(anchored("general_home_app_bar", appBarCard), topMarginParams(16));

        content.addView(anchored("general_hide_promoted", buildSwitchRow(HarpyIcons.Icon.EYE,
                HarpyI18n.t("settings.hide_promoted", "hide promoted posts"),
                null, hidePromoted, CHOICE_PROMOTED)), topMarginParams(16));
    }

    // ---- Language ----

    private void buildLanguageContent() {
        content.addView(buildHeader(HarpyI18n.t("settings.language", "language"), true),
                topMarginParams(16));
        content.addView(spacer(16));

        content.addView(anchored("language_translate", buildSubtitleNavRow(HarpyIcons.Icon.TRANSLATE,
                HarpyI18n.t("settings.translate_language", "translate language"),
                LanguagePickerPage.displayName(translateLanguage),
                true, false,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        host.onOpenLanguagePicker();
                    }
                })), topMarginParams(8));

        final String currentProvider = Translator.getProvider();
        String providerSubtitle = Translator.PROVIDER_TWITTER.equals(currentProvider)
                ? HarpyI18n.t("settings.translate_provider_twitter", "X (Twitter)")
                : HarpyI18n.t("settings.translate_provider_google", "Google Translate");
        content.addView(anchored("language_provider", buildSubtitleNavRow(HarpyIcons.Icon.TRANSLATE,
                HarpyI18n.t("settings.translate_provider", "translation backend"),
                providerSubtitle,
                true, false,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        final String[] codes = {
                                Translator.PROVIDER_GOOGLE,
                                Translator.PROVIDER_TWITTER,
                        };
                        String[] labels = {
                                HarpyI18n.t("settings.translate_provider_google",
                                        "Google Translate"),
                                HarpyI18n.t("settings.translate_provider_twitter",
                                        "X (Twitter)"),
                        };
                        int selected = Translator.PROVIDER_TWITTER
                                .equals(Translator.getProvider()) ? 1 : 0;
                        showRadioDialog(
                                HarpyI18n.t("settings.translate_provider", "translation backend"),
                                labels, selected, new RadioListener() {
                                    @Override
                                    public void onSelected(int index) {
                                        if (index < 0 || index >= codes.length) return;
                                        try {
                                            activity.getSharedPreferences("f4t_harpy",
                                                            android.content.Context.MODE_PRIVATE)
                                                    .edit()
                                                    .putString(Translator.PREF_PROVIDER,
                                                            codes[index])
                                                    .apply();
                                        } catch (Throwable ignored) {
                                        }
                                        rebuildInPlace();
                                    }
                                });
                    }
                })), topMarginParams(12));

        content.addView(anchored("language_app", buildSubtitleNavRow(HarpyIcons.Icon.TRANSLATE,
                HarpyI18n.t("settings.app_language", "app language"),
                HarpyI18n.displayName(appLanguage),
                true, false,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        final String[] codes = {
                                HarpyI18n.LANG_SYSTEM,
                                HarpyI18n.LANG_EN_US,
                                HarpyI18n.LANG_ZH_CN,
                        };
                        String[] labels = {
                                HarpyI18n.displayName(HarpyI18n.LANG_SYSTEM),
                                HarpyI18n.displayName(HarpyI18n.LANG_EN_US),
                                HarpyI18n.displayName(HarpyI18n.LANG_ZH_CN),
                        };
                        int selected = 0;
                        for (int i = 0; i < codes.length; i++) {
                            if (codes[i].equals(appLanguage)) {
                                selected = i;
                                break;
                            }
                        }
                        showRadioDialog(
                                HarpyI18n.t("settings.app_language", "app language"),
                                labels, selected, new RadioListener() {
                                    @Override
                                    public void onSelected(int index) {
                                        if (index < 0 || index >= codes.length) return;
                                        appLanguage = codes[index];
                                        host.onAppLanguageChanged(appLanguage);
                                    }
                                });
                    }
                })), topMarginParams(12));
    }

    // ---- Account (F4T extension, host-managed) ----

    private void buildAccountContent() {
        content.addView(buildHeader(HarpyI18n.t("settings.account", "account & security"), true),
                topMarginParams(16));

        UserModel me = HarpyAccount.getCurrentUser();
        if (me != null && ((me.screenName != null && !me.screenName.isEmpty())
                || (me.name != null && !me.name.isEmpty()))) {
            content.addView(buildAccountSummaryCard(me), topMarginParams(12));
        }

        if (app.ra1nify.f4t.extension.twitter.backend.HarpyBackend.isInstalled()) {
            content.addView(anchored("account_live", buildLiveAccountSettingsCard()),
                    topMarginParams(12));
        }

        // X-hosted sensitive operations; keep the safety note right above them.
        TextView note = new TextView(activity);
        note.setText(HarpyI18n.t("settings.account_note",
                "managed directly by X for account safety."));
        note.setTextSize(12);
        note.setTypeface(Fonts.openSans(activity, false));
        note.setTextColor(theme.subtext);
        content.addView(note, topMarginParams(14));

        content.addView(buildExternalSettingRow(
                HarpyI18n.t("settings.account_info", "account information"),
                HarpyI18n.t("settings.account_info_desc", "username, phone, email & country"),
                theme.text,
                "https://x.com/settings/account/information"), topMarginParams(12));
        content.addView(buildExternalSettingRow(
                HarpyI18n.t("settings.change_password", "change password"),
                HarpyI18n.t("settings.change_password_desc", "update your X password"),
                theme.text,
                "https://x.com/settings/password"), topMarginParams(12));
        content.addView(buildExternalSettingRow(
                HarpyI18n.t("settings.two_factor", "two-factor authentication"),
                HarpyI18n.t("settings.two_factor_desc",
                        "authenticator app, SMS & security keys"),
                theme.text,
                "https://x.com/settings/login_verification"), topMarginParams(12));
        content.addView(buildExternalSettingRow(
                HarpyI18n.t("settings.passkeys", "passkeys"),
                HarpyI18n.t("settings.passkeys_desc", "sign in faster with device passkeys"),
                theme.text,
                "https://x.com/settings/passkeys"), topMarginParams(12));
        content.addView(buildExternalSettingRow(
                HarpyI18n.t("settings.security_keys", "security keys"),
                HarpyI18n.t("settings.security_keys_desc",
                        "physical keys and two-factor hardware"),
                theme.text,
                "https://x.com/settings/account/login_verification/security_keys"),
                topMarginParams(12));
        content.addView(buildExternalSettingRow(
                HarpyI18n.t("settings.connected_accounts", "connected accounts"),
                HarpyI18n.t("settings.connected_accounts_desc",
                        "Google and Apple sign-in connections"),
                theme.text,
                "https://x.com/settings/connected_accounts"), topMarginParams(12));
        content.addView(buildExternalSettingRow(
                HarpyI18n.t("settings.identity_verification", "identity verification"),
                HarpyI18n.t("settings.identity_verification_desc",
                        "verify your identity with X"),
                theme.text,
                "https://x.com/settings/account/id_verification"), topMarginParams(12));
        content.addView(buildExternalSettingRow(
                HarpyI18n.t("settings.sessions", "connected sessions & apps"),
                HarpyI18n.t("settings.sessions_desc", "active logins and OAuth permissions"),
                theme.text,
                "https://x.com/settings/apps_and_sessions"), topMarginParams(12));
        content.addView(buildExternalSettingRow(
                HarpyI18n.t("settings.deactivate", "deactivate account"),
                HarpyI18n.t("settings.deactivate_desc", "review deactivation steps in X"),
                theme.error,
                "https://x.com/settings/deactivate"), topMarginParams(16));
    }

    private View buildLiveAccountSettingsCard() {
        final LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);

        final TextView status = new TextView(activity);
        status.setTextSize(13);
        status.setTypeface(Fonts.openSans(activity, false));
        status.setTextColor(theme.subtext);
        card.addView(status);

        final app.ra1nify.f4t.extension.twitter.backend.BackendServices.AccountSettingsService svc =
                app.ra1nify.f4t.extension.twitter.backend.HarpyBackend.get().accountSettings();
        loadLiveAccountSettings(card, status, svc);
        return card;
    }

    private void loadLiveAccountSettings(
            final LinearLayout card,
            final TextView status,
            final app.ra1nify.f4t.extension.twitter.backend.BackendServices.AccountSettingsService svc) {
        card.setOnClickListener(null);
        card.setClickable(false);
        status.setText(HarpyI18n.t("settings.account_loading",
                "loading live account settings..."));
        svc.fetchSettings(
                new app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<
                        app.ra1nify.f4t.extension.twitter.backend.BackendTypes.AccountSettings>() {
                    @Override
                    public void onSuccess(
                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.AccountSettings s) {
                        card.removeAllViews();
                        card.setPadding(dp(16), dp(14), dp(16), dp(14));
                        if (s == null) {
                            status.setText(HarpyI18n.t("settings.account_load_failed",
                                    "could not load live settings: "));
                            card.addView(status);
                            return;
                        }
                        addLiveAccountToggle(card, svc, "protected",
                                HarpyI18n.t("settings.protect_posts", "protect your posts"),
                                s.isProtected);
                        addLiveAccountToggle(card, svc, "display_sensitive_media",
                                HarpyI18n.t("settings.sensitive_media", "display sensitive media"),
                                s.displaySensitiveMedia);
                        addLiveAccountToggle(card, svc, "discoverable_by_email",
                                HarpyI18n.t("settings.discover_email", "discoverable by email"),
                                s.discoverableByEmail);
                        addLiveAccountToggle(card, svc, "discoverable_by_mobile_phone",
                                HarpyI18n.t("settings.discover_phone", "discoverable by phone"),
                                s.discoverableByPhone);
                        addLiveAccountToggle(card, svc, "allow_ads_personalization",
                                HarpyI18n.t("settings.ads_personalization", "personalized ads"),
                                s.allowAdsPersonalization);
                        addLiveAccountToggle(card, svc,
                                "allow_location_history_personalization",
                                HarpyI18n.t("settings.account_location_history",
                                        "location history personalization"),
                                s.allowLocationHistory);
                        addLiveAccountInfoRow(card,
                                HarpyI18n.t("settings.account_language", "account language"),
                                s.language,
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        NavIntents.openHostRoute(activity,
                                                "https://x.com/settings/languages");
                                    }
                                });
                        addLiveAccountChoiceRow(card, svc, "allow_dms_from",
                                HarpyI18n.t("settings.account_dms_from",
                                        "direct messages from"),
                                s.allowDmsFrom,
                                new String[]{"all", "following", "none"},
                                new String[]{
                                        HarpyI18n.t("settings.dm_from_all", "anyone"),
                                        HarpyI18n.t("settings.dm_from_following",
                                                "people you follow"),
                                        HarpyI18n.t("settings.dm_from_none", "no one")
                                });
                        addLiveAccountChoiceRow(card, svc, "dm_receipt_setting",
                                HarpyI18n.t("settings.account_dm_receipt", "read receipts"),
                                s.dmReceiptSetting,
                                new String[]{"all_enabled", "followings_enabled",
                                        "no_one_enabled"},
                                new String[]{
                                        HarpyI18n.t("settings.dm_receipt_all", "anyone"),
                                        HarpyI18n.t("settings.dm_receipt_following",
                                                "people you follow"),
                                        HarpyI18n.t("settings.dm_receipt_none", "no one")
                                });
                        addLiveAccountChoiceRow(card, svc, "allow_media_tagging",
                                HarpyI18n.t("settings.account_media_tagging",
                                        "who can tag you"),
                                s.allowMediaTagging,
                                new String[]{"all", "following", "none"},
                                new String[]{
                                        HarpyI18n.t("settings.media_tag_all", "anyone"),
                                        HarpyI18n.t("settings.media_tag_following",
                                                "people you follow"),
                                        HarpyI18n.t("settings.media_tag_none", "no one")
                                });
                    }

                    @Override
                    public void onError(
                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error err) {
                        status.setText(HarpyI18n.t("settings.account_load_failed",
                                "could not load live settings: ")
                                + (err != null ? err.message : "")
                                + " · " + HarpyI18n.t("settings.tap_retry", "tap to retry"));
                        card.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                loadLiveAccountSettings(card, status, svc);
                            }
                        });
                        card.setClickable(true);
                    }
                });
    }

    private void addLiveAccountToggle(
            LinearLayout parent,
            final app.ra1nify.f4t.extension.twitter.backend.BackendServices.AccountSettingsService svc,
            final String apiKey,
            String label,
            boolean initialValue) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(6), 0, dp(6));

        TextView tv = new TextView(activity);
        tv.setText(label);
        tv.setTextSize(15);
        tv.setTypeface(Fonts.openSans(activity, false));
        tv.setTextColor(theme.text);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(tv, lp);

        final HarpySwitch sw = new HarpySwitch(activity, theme);
        sw.setChecked(initialValue);
        sw.setOnCheckedChangeListener(new HarpySwitch.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(HarpySwitch view, final boolean isChecked) {
                if (!sw.isEnabled()) return;
                sw.setEnabled(false);
                svc.updateBooleanSetting(apiKey, isChecked,
                        new app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<
                                app.ra1nify.f4t.extension.twitter.backend.BackendTypes.AccountSettings>() {
                            @Override
                            public void onSuccess(
                                    app.ra1nify.f4t.extension.twitter.backend.BackendTypes.AccountSettings s) {
                                sw.setEnabled(true);
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("settings.saved", "saved"), false);
                            }

                            @Override
                            public void onError(
                                    app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error err) {
                                sw.setEnabled(true);
                                sw.setChecked(!isChecked);
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("settings.account_update_failed",
                                                "update failed: ")
                                                + (err != null ? err.message : ""), false);
                            }
                        });
            }
        });
        row.addView(sw);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (sw.isEnabled()) sw.toggle();
            }
        });
        HarpyA11y.button(row, label);
        parent.addView(row);
    }

    private void addLiveAccountChoiceRow(
            LinearLayout parent,
            final app.ra1nify.f4t.extension.twitter.backend.BackendServices.AccountSettingsService svc,
            final String apiKey,
            final String label,
            String currentValue,
            final String[] values,
            final String[] valueLabels) {
        final String clean = currentValue != null ? currentValue.trim() : "";
        if (clean.isEmpty() || "null".equalsIgnoreCase(clean)) return;
        final String[] allValues;
        final String[] allLabels;
        int selected = -1;
        for (int i = 0; i < values.length; i++) {
            if (values[i].equalsIgnoreCase(clean)) {
                selected = i;
                break;
            }
        }
        if (selected < 0) {
            allValues = new String[values.length + 1];
            allLabels = new String[valueLabels.length + 1];
            allValues[0] = clean;
            allLabels[0] = clean;
            System.arraycopy(values, 0, allValues, 1, values.length);
            System.arraycopy(valueLabels, 0, allLabels, 1, valueLabels.length);
            selected = 0;
        } else {
            allValues = values;
            allLabels = valueLabels;
        }
        final int[] currentSelected = {selected};

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));
        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(15);
        labelView.setTypeface(Fonts.openSans(activity, false));
        labelView.setTextColor(theme.text);
        row.addView(labelView, new LinearLayout.LayoutParams(0, -2, 1f));

        final TextView valueView = new TextView(activity);
        valueView.setText(allLabels[currentSelected[0]]);
        valueView.setTextSize(13);
        valueView.setTypeface(Fonts.openSans(activity, false));
        valueView.setTextColor(theme.subtext);
        valueView.setSingleLine(true);
        valueView.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(valueView, new LinearLayout.LayoutParams(-2, -2));

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showRadioDialog(label, allLabels, currentSelected[0], new RadioListener() {
                    @Override
                    public void onSelected(final int index) {
                        if (index < 0 || index >= allValues.length) return;
                        final int previous = currentSelected[0];
                        final String next = allValues[index];
                        currentSelected[0] = index;
                        valueView.setText(allLabels[index]);
                        svc.updateStringSetting(apiKey, next,
                                new app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<
                                        app.ra1nify.f4t.extension.twitter.backend.BackendTypes.AccountSettings>() {
                                    @Override
                                    public void onSuccess(
                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.AccountSettings s) {
                                        HarpyToast.show(activity, theme,
                                                HarpyI18n.t("settings.saved", "saved"), false);
                                    }

                                    @Override
                                    public void onError(
                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error err) {
                                        currentSelected[0] = previous;
                                        valueView.setText(allLabels[previous]);
                                        HarpyToast.show(activity, theme,
                                                HarpyI18n.t("settings.account_update_failed",
                                                        "update failed")
                                                        + (err != null ? ": " + err.message : ""),
                                                false);
                                    }
                                });
                    }
                });
            }
        });
        HarpyA11y.button(row, label + ": " + allLabels[currentSelected[0]]);
        parent.addView(row);
    }

    private void addLiveAccountInfoRow(LinearLayout parent, String label, String value) {
        addLiveAccountInfoRow(parent, label, value, null);
    }

    private void addLiveAccountInfoRow(LinearLayout parent, String label, String value,
                                       final Runnable onClick) {
        String clean = value != null ? value.trim() : "";
        if (clean.isEmpty() || "null".equalsIgnoreCase(clean)) return;
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(6), 0, dp(6));
        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(15);
        labelView.setTypeface(Fonts.openSans(activity, false));
        labelView.setTextColor(theme.text);
        row.addView(labelView, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView valueView = new TextView(activity);
        valueView.setText(clean);
        valueView.setTextSize(13);
        valueView.setTypeface(Fonts.openSans(activity, false));
        valueView.setTextColor(theme.subtext);
        valueView.setSingleLine(true);
        valueView.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(valueView, new LinearLayout.LayoutParams(-2, -2));
        if (onClick != null) {
            row.setBackground(HarpyButtons.transparentRipple(activity, theme, 8));
            ImageView chevron = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON,
                    dp(14), theme.subtext);
            chevron.setRotation(180f);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(dp(14), dp(14));
            cp.leftMargin = dp(4);
            row.addView(chevron, cp);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onClick.run();
                }
            });
        }
        HarpyA11y.button(row, label + ": " + clean);
        parent.addView(row);
    }

    private View buildAccountSummaryCard(UserModel me) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);

        FrameLayout avatarWrap = new FrameLayout(activity);
        String display = me.name != null && !me.name.isEmpty() ? me.name : me.screenName;
        String initial = display != null && !display.isEmpty()
                ? display.substring(0, 1).toUpperCase(java.util.Locale.US) : "@";
        TextView letter = new TextView(activity);
        letter.setText(initial);
        letter.setTextSize(18);
        letter.setTypeface(Fonts.comfortaa(activity, false));
        letter.setTextColor(theme.onPrimary);
        letter.setGravity(Gravity.CENTER);
        GradientDrawable lbg = new GradientDrawable();
        lbg.setShape(GradientDrawable.OVAL);
        lbg.setColor(theme.accent);
        letter.setBackground(lbg);
        avatarWrap.addView(letter, new FrameLayout.LayoutParams(-1, -1));
        if (me.avatarUrl != null && !me.avatarUrl.isEmpty()) {
            ImageView img = new ImageView(activity);
            img.setScaleType(ImageView.ScaleType.CENTER_CROP);
            if (android.os.Build.VERSION.SDK_INT >= 21) {
                img.setOutlineProvider(new android.view.ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, android.graphics.Outline outline) {
                        outline.setOval(0, 0, view.getWidth(), view.getHeight());
                    }
                });
                img.setClipToOutline(true);
            }
            letter.setVisibility(View.GONE);
            avatarWrap.addView(img, new FrameLayout.LayoutParams(-1, -1));
            ImageLoader.load(me.avatarUrl, img);
        }
        card.addView(avatarWrap, new LinearLayout.LayoutParams(dp(44), dp(44)));

        LinearLayout info = new LinearLayout(activity);
        info.setOrientation(LinearLayout.VERTICAL);
        TextView name = new TextView(activity);
        name.setText(display != null ? display : "");
        name.setTextSize(16 + theme.fontDelta);
        name.setTypeface(Fonts.comfortaa(activity, false));
        name.setTextColor(theme.text);
        name.setSingleLine(true);
        info.addView(name);
        if (me.screenName != null && !me.screenName.isEmpty()) {
            TextView handle = new TextView(activity);
            handle.setText("@" + me.screenName);
            handle.setTextSize(13 + theme.fontDelta);
            handle.setTypeface(Fonts.openSans(activity, false));
            handle.setTextColor(theme.subtext);
            handle.setSingleLine(true);
            info.addView(handle);
        }
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, -2, 1f);
        infoLp.leftMargin = dp(12);
        card.addView(info, infoLp);
        return card;
    }

    private View buildExternalSettingRow(String titleText, String subtitleText,
                                         int titleColor, final String targetUrl) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        row.setBackground(bg);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NavIntents.openHostRoute(activity, targetUrl);
            }
        });
        HarpyA11y.button(row, titleText);

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextSize(16);
        title.setTypeface(Fonts.comfortaa(activity, false));
        title.setTextColor(titleColor);
        texts.addView(title);

        TextView sub = new TextView(activity);
        sub.setText(subtitleText);
        sub.setTextSize(13);
        sub.setTypeface(Fonts.openSans(activity, false));
        sub.setTextColor(theme.subtext);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(2);
        texts.addView(sub, sp);

        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));

        ImageView ext = HarpyIcons.create(activity, HarpyIcons.Icon.OPEN_EXTERNAL,
                dp(18), titleColor == theme.error ? theme.error : theme.subtext);
        ext.setPadding(dp(6), dp(6), dp(6), dp(6));
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(dp(30), dp(30));
        ep.leftMargin = dp(8);
        row.addView(ext, ep);
        return row;
    }

    // ---- Shared row builders ----

    private static final int CHOICE_APP_BAR = 0;
    private static final int CHOICE_PROMOTED = 1;
    private static final int CHOICE_COMPACT = 2;
    private static final int CHOICE_MUTED = 4;
    private static final int CHOICE_PERFORMANCE = 5;
    private static final int CHOICE_24H = 6;
    private static final int CHOICE_BOTTOM_BAR = 8;
    private static final int CHOICE_OPEN_LINKS = 9;
    private static final int CHOICE_CROP = 12;
    private static final int CHOICE_HIDE_SENSITIVE = 13;
    private static final int CHOICE_ABSOLUTE = 14;
    private static final int CHOICE_SHOW_DOWNLOAD = 15;
    private static final int CHOICE_DATA_SAVER = 19;
    private static final int CHOICE_SIDE_COLUMN = 20;

    private View buildSwitchRow(HarpyIcons.Icon iconKind, String label,
                                String subtitle, boolean checked, final int kind) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        row.setBackground(bg);

        if (iconKind != null) {
            ImageView icon = HarpyIcons.create(activity, iconKind, dp(20), theme.text);
            icon.setPadding(dp(6), dp(6), dp(6), dp(6));
            icon.setLayoutParams(new LinearLayout.LayoutParams(dp(32), dp(32)));
            row.addView(icon);
        }

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(16);
        labelView.setTypeface(Fonts.comfortaa(activity, false));
        labelView.setTextColor(theme.text);
        texts.addView(labelView);
        if (subtitle != null) {
            TextView sub = new TextView(activity);
            sub.setText(subtitle);
            sub.setTextSize(13);
            sub.setTypeface(Fonts.openSans(activity, false));
            sub.setTextColor(theme.subtext);
            texts.addView(sub, topMarginParams(2));
        }
        LinearLayout.LayoutParams textParams =
                new LinearLayout.LayoutParams(0, -2, 1f);
        if (iconKind != null) textParams.leftMargin = dp(12);
        row.addView(texts, textParams);

        final HarpySwitch toggle = new HarpySwitch(activity, theme);
        toggle.setChecked(checked);
        LinearLayout.LayoutParams switchParams =
                new LinearLayout.LayoutParams(-2, -2);
        switchParams.leftMargin = dp(12);
        toggle.setLayoutParams(switchParams);
        toggle.setOnCheckedChangeListener(new HarpySwitch.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(HarpySwitch view, boolean isChecked) {
                applySwitch(kind, isChecked);
            }
        });
        row.addView(toggle);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggle.toggle();
            }
        });
        return row;
    }

    private void applySwitch(int kind, boolean isChecked) {
        if (kind == CHOICE_APP_BAR) {
            hideAppBar = isChecked;
            host.onHideAppBarChanged(isChecked);
        } else if (kind == CHOICE_PROMOTED) {
            hidePromoted = isChecked;
            host.onHidePromotedChanged(isChecked);
        } else if (kind == CHOICE_COMPACT) {
            compact = isChecked;
            host.onCompactChanged(isChecked);
        } else if (kind == CHOICE_MUTED) {
            startMuted = isChecked;
            host.onStartMutedChanged(isChecked);
        } else if (kind == CHOICE_PERFORMANCE) {
            performanceMode = isChecked;
            host.onPerformanceChanged(isChecked);
        } else if (kind == CHOICE_24H) {
            use24Hour = isChecked;
            host.onUse24HourChanged(isChecked);
        } else if (kind == CHOICE_BOTTOM_BAR) {
            bottomAppBar = isChecked;
            host.onBottomAppBarChanged(isChecked);
        } else if (kind == CHOICE_OPEN_LINKS) {
            openLinksExternally = isChecked;
            host.onOpenLinksExternallyChanged(isChecked);
        } else if (kind == CHOICE_CROP) {
            cropImage = isChecked;
            host.onCropImageChanged(isChecked);
        } else if (kind == CHOICE_HIDE_SENSITIVE) {
            hideSensitive = isChecked;
            host.onHideSensitiveChanged(isChecked);
        } else if (kind == CHOICE_ABSOLUTE) {
            showAbsoluteTime = isChecked;
            host.onAbsoluteTimeChanged(isChecked);
        } else if (kind == CHOICE_SHOW_DOWNLOAD) {
            showDownloadDialog = isChecked;
            host.onShowDownloadDialogChanged(isChecked);
        } else if (kind == CHOICE_DATA_SAVER) {
            dataSaver = isChecked;
            host.onDataSaverChanged(isChecked);
        } else if (kind == CHOICE_SIDE_COLUMN) {
            sideColumnEnabled = isChecked;
            host.onSideColumnEnabledChanged(isChecked);
        }
    }

    private View buildValueNavRow(HarpyIcons.Icon iconKind, String labelText,
                                  String valueText, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        row.setBackground(bg);
        row.setOnClickListener(onClick);

        if (iconKind != null) {
            ImageView icon = HarpyIcons.create(activity, iconKind, dp(20), theme.text);
            icon.setPadding(dp(6), dp(6), dp(6), dp(6));
            icon.setLayoutParams(new LinearLayout.LayoutParams(dp(32), dp(32)));
            row.addView(icon);
        }

        TextView label = new TextView(activity);
        label.setText(labelText);
        label.setTextSize(16);
        label.setTypeface(Fonts.comfortaa(activity, false));
        label.setTextColor(theme.text);
        LinearLayout.LayoutParams labelParams =
                new LinearLayout.LayoutParams(0, -2, 1f);
        if (iconKind != null) labelParams.leftMargin = dp(12);
        row.addView(label, labelParams);

        TextView value = new TextView(activity);
        value.setText(valueText);
        value.setTextSize(14);
        value.setTypeface(Fonts.openSans(activity, false));
        value.setTextColor(theme.subtext);
        LinearLayout.LayoutParams valParams = new LinearLayout.LayoutParams(-2, -2);
        valParams.leftMargin = dp(8);
        row.addView(value, valParams);

        ImageView chevron = HarpyIcons.create(activity,
                HarpyIcons.Icon.BACK_CHEVRON, dp(18), theme.subtext);
        chevron.setScaleX(-1f);
        chevron.setPadding(dp(6), dp(6), dp(6), dp(6));
        chevron.setLayoutParams(new LinearLayout.LayoutParams(dp(30), dp(30)));
        row.addView(chevron);
        return row;
    }

    private View buildSubtitleNavRow(String titleText, String subtitleText,
                                     boolean enabled, View.OnClickListener onClick) {
        return buildSubtitleNavRow(null, titleText, subtitleText, enabled, onClick);
    }

    private View buildSubtitleNavRow(HarpyIcons.Icon iconKind, String titleText,
                                     String subtitleText, boolean enabled,
                                     View.OnClickListener onClick) {
        return buildSubtitleNavRow(iconKind, titleText, subtitleText, enabled, true, onClick);
    }

    private View buildSubtitleNavRow(HarpyIcons.Icon iconKind, String titleText,
                                     String subtitleText, boolean enabled,
                                     boolean showChevron, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        row.setBackground(bg);
        row.setAlpha(enabled ? 1f : 0.5f);
        row.setEnabled(enabled);
        if (enabled && onClick != null) {
            row.setOnClickListener(onClick);
        }

        if (iconKind != null) {
            ImageView icon = HarpyIcons.create(activity, iconKind, dp(20), theme.text);
            icon.setPadding(dp(6), dp(6), dp(6), dp(6));
            icon.setLayoutParams(new LinearLayout.LayoutParams(dp(32), dp(32)));
            row.addView(icon);
        }

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextSize(16);
        title.setTypeface(Fonts.comfortaa(activity, false));
        title.setTextColor(theme.text);
        texts.addView(title);

        TextView sub = new TextView(activity);
        sub.setText(subtitleText);
        sub.setTextSize(13);
        sub.setTypeface(Fonts.openSans(activity, false));
        sub.setTextColor(theme.subtext);
        sub.setTag("row_subtitle");
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.topMargin = dp(2);
        texts.addView(sub, subParams);

        LinearLayout.LayoutParams textParams =
                new LinearLayout.LayoutParams(0, -2, 1f);
        if (iconKind != null) textParams.leftMargin = dp(12);
        row.addView(texts, textParams);

        if (enabled && showChevron) {
            ImageView chevron = HarpyIcons.create(activity,
                    HarpyIcons.Icon.BACK_CHEVRON, dp(18), theme.subtext);
            chevron.setScaleX(-1f);
            chevron.setPadding(dp(6), dp(6), dp(6), dp(6));
            chevron.setLayoutParams(new LinearLayout.LayoutParams(dp(30), dp(30)));
            row.addView(chevron);
        }
        return row;
    }

    // ---- Radio dialog & sheet helpers ----

    private interface RadioListener {
        void onSelected(int index);
    }

    private void showRadioDialog(String title, String[] options, int selected,
                                 final RadioListener listener) {
        final FrameLayout overlay = sheetOverlay();
        if (overlay == null) return;
        LinearLayout panel = sheetPanel(overlay);
        addSheetHandle(panel);
        TextView titleView = new TextView(activity);
        titleView.setText(title);
        titleView.setTextSize(16);
        titleView.setTypeface(Fonts.comfortaaLight(activity));
        titleView.setTextColor(theme.accent);
        titleView.setGravity(Gravity.CENTER);
        titleView.setPadding(dp(16), dp(8), dp(16), dp(12));
        panel.addView(titleView);
        for (int i = 0; i < options.length; i++) {
            final int optionIndex = i;
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(20), 0, dp(20), 0);
            row.setMinimumHeight(dp(52));
            row.addView(buildRadio(i == selected));
            TextView label = new TextView(activity);
            label.setText(options[i]);
            label.setTextSize(16);
            label.setTypeface(Fonts.openSans(activity, false));
            label.setTextColor(theme.text);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
            lp.leftMargin = dp(12);
            row.addView(label, lp);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismissOverlay(overlay);
                    if (listener != null) listener.onSelected(optionIndex);
                }
            });
            panel.addView(row);
        }
        attachSheet(overlay, panel);
    }

    private View buildRadio(boolean selected) {
        FrameLayout radio = new FrameLayout(activity);
        GradientDrawable outer = new GradientDrawable();
        outer.setShape(GradientDrawable.OVAL);
        outer.setColor(Color.TRANSPARENT);
        outer.setStroke(Math.max(1, dp(2)), selected ? theme.accent : theme.subtext);
        radio.setBackground(outer);
        radio.setLayoutParams(new LinearLayout.LayoutParams(dp(20), dp(20)));
        if (selected) {
            View dot = new View(activity);
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(theme.accent);
            dot.setBackground(dotBg);
            radio.addView(dot, new FrameLayout.LayoutParams(
                    dp(10), dp(10), Gravity.CENTER));
        }
        return radio;
    }

    private View sheetRow(final View overlay, HarpyIcons.Icon iconKind, String label,
                          int textColor, boolean bold, final View.OnClickListener action) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), 0, dp(16), 0);
        row.setMinimumHeight(dp(52));
        ImageView icon = HarpyIcons.create(activity, iconKind, dp(20), textColor);
        icon.setPadding(dp(10), dp(10), dp(10), dp(10));
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        row.addView(icon);
        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(16);
        labelView.setTypeface(Fonts.openSans(activity, bold));
        labelView.setTextColor(textColor);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        lp.leftMargin = dp(12);
        row.addView(labelView, lp);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                action.onClick(v);
            }
        });
        return row;
    }

    private FrameLayout sheetOverlay() {
        if (activity.getWindow() == null) return null;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return null;
        ViewGroup decor = (ViewGroup) decorView;
        String tag = "f4t_settings_sheet";
        if (decor.findViewWithTag(tag) != null) return null;
        final FrameLayout overlay = new FrameLayout(activity);
        overlay.setTag(tag);
        overlay.setFocusable(true);
        overlay.setFocusableInTouchMode(true);
        overlay.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK
                        && event.getAction() == KeyEvent.ACTION_UP) {
                    dismissOverlay(overlay);
                    return true;
                }
                return false;
            }
        });
        overlay.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        View scrim = new View(activity);
        scrim.setBackgroundColor(0x99000000);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismissOverlay(overlay);
            }
        });
        overlay.addView(scrim, new FrameLayout.LayoutParams(-1, -1));
        decor.addView(overlay);
        overlay.requestFocus();
        return overlay;
    }

    private LinearLayout sheetPanel(FrameLayout overlay) {
        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(0, dp(8), 0, resourceDimen("navigation_bar_height") + dp(16));
        panel.setClickable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.solidCard1);
        float r = dp(12);
        bg.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        panel.setBackground(bg);
        int panelWidth = HarpyLayout.sheetPanelMaxWidthPx(activity);
        overlay.addView(panel, new FrameLayout.LayoutParams(
                panelWidth > 0 ? panelWidth : ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
        return panel;
    }

    private void addSheetHandle(LinearLayout panel) {
        View handle = new View(activity);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(HarpyTheme.withAlpha(theme.text, 0x33));
        bg.setCornerRadius(dp(2));
        handle.setBackground(bg);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(50), dp(4));
        params.gravity = Gravity.CENTER_HORIZONTAL;
        params.topMargin = dp(8);
        params.bottomMargin = dp(8);
        panel.addView(handle, params);
    }

    private void attachSheet(FrameLayout overlay, final LinearLayout panel) {
        int fallback = activity.getResources().getDisplayMetrics().heightPixels;
        panel.setTranslationY(fallback);
        panel.post(new Runnable() {
            @Override
            public void run() {
                int h = panel.getHeight();
                panel.setTranslationY(h > 0 ? h : panel.getTranslationY());
                panel.animate().translationY(0f).setDuration(250).start();
            }
        });
    }

    private static void dismissOverlay(View overlay) {
        if (overlay != null && overlay.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }
    }

    // ---- Header / misc ----

    private View buildHeader(String titleText, boolean showBack) {
        FrameLayout header = new FrameLayout(activity);
        header.setMinimumHeight(dp(56));
        if (showBack) {
            ImageView back = HarpyIcons.create(activity,
                    HarpyIcons.Icon.BACK_CHEVRON, dp(20), theme.text);
            back.setScaleType(ImageView.ScaleType.CENTER);
            back.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (section == Section.HUB) {
                        host.onSettingsBack();
                    } else {
                        showSection(Section.HUB);
                    }
                }
            });
            header.addView(back, new FrameLayout.LayoutParams(
                    dp(44), dp(44), Gravity.START | Gravity.CENTER_VERTICAL));
        }
        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextSize(20);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setPadding(dp(48), 0, dp(48), 0);
        header.addView(title, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER));

        if (showBack && (section == Section.DISPLAY || section == Section.MEDIA
                || section == Section.GENERAL)) {
            ImageView more = HarpyIcons.create(activity,
                    HarpyIcons.Icon.ELLIPSIS_VERTICAL, dp(20), theme.text);
            more.setScaleType(ImageView.ScaleType.CENTER);
            more.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showResetSheet();
                }
            });
            header.addView(more, new FrameLayout.LayoutParams(
                    dp(44), dp(44), Gravity.END | Gravity.CENTER_VERTICAL));
        }
        return header;
    }

    private int resourceDimen(String name) {
        int id = activity.getResources().getIdentifier(name, "dimen", "android");
        return id != 0 ? activity.getResources().getDimensionPixelSize(id) : 0;
    }

    private void showResetSheet() {
        final FrameLayout overlay = sheetOverlay();
        if (overlay == null) return;
        LinearLayout panel = sheetPanel(overlay);
        addSheetHandle(panel);
        panel.addView(sheetRow(overlay, HarpyIcons.Icon.REFRESH,
                HarpyI18n.t("settings.reset_default", "reset to default"),
                theme.text, false, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dismissOverlay(overlay);
                        if (section == Section.DISPLAY) {
                            host.onResetDisplaySettings();
                        } else if (section == Section.MEDIA) {
                            host.onResetMediaSettings();
                        } else if (section == Section.GENERAL) {
                            host.onResetGeneralSettings();
                        }
                    }
                }));
        attachSheet(overlay, panel);
    }

    @Override
    public boolean onBackPressed() {
        if (activity.getWindow() != null) {
            View decor = activity.getWindow().getDecorView();
            if (decor instanceof ViewGroup) {
                View sheet = ((ViewGroup) decor).findViewWithTag("f4t_settings_sheet");
                if (sheet != null) {
                    dismissOverlay(sheet);
                    return true;
                }
            }
        }
        if (section != Section.HUB) {
            showSection(Section.HUB);
            return true;
        }
        host.onSettingsBack();
        return true;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (content == null) return;
        rebuildInPlace();
        if (layoutTwoPane && navScroll != null) {
            navScroll.setBackgroundColor(theme.solidCard1);
            rebuildNavContent();
        }
    }

    private int nearestDeltaIndex(int delta) {
        int best = 0;
        int bestDistance = Math.abs(delta - FONT_DELTAS[0]);
        for (int i = 1; i < FONT_DELTAS.length; i++) {
            int distance = Math.abs(delta - FONT_DELTAS[i]);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = i;
            }
        }
        return best;
    }

    static boolean isNight(Context context) {
        int mode = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private View spacer(int dpValue) {
        View view = new View(activity);
        view.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(dpValue)));
        return view;
    }

    private LinearLayout.LayoutParams topMarginParams(int dpValue) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(dpValue);
        return params;
    }

    private void openSystemAppLinkSettings() {
        android.net.Uri pkgUri = android.net.Uri.parse("package:" + activity.getPackageName());
        try {
            Intent intent = new Intent("android.settings.APP_OPEN_BY_DEFAULT_SETTINGS", pkgUri);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
            return;
        } catch (Throwable ignored) {
        }
        try {
            Intent fallback = new Intent(
                    android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri);
            fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(fallback);
        } catch (Throwable ignored) {
        }
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
