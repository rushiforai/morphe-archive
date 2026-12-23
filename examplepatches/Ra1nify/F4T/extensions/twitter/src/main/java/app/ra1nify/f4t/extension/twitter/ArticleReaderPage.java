package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/**
 * Full-screen reader for long-form X Articles with DraftJS block rendering,
 * adjustable reading font size, Harpy/Sepia/Dark reading themes, and web fallback.
 */
final class ArticleReaderPage implements HarpyPage {

    interface Host {
        void onArticleReaderBack();

        void openArticleWebFallback(String url);
    }

    private static final String PREFS_NAME = "f4t_harpy";
    private static final String PREF_FONT_SP = "articleReaderFontSp";
    private static final String PREF_THEME = "articleReaderTheme";

    private static final int DEFAULT_FONT_SP = 16;
    private static final int MIN_FONT_SP = 13;
    private static final int MAX_FONT_SP = 24;

    private static final int THEME_HARPY = 0;
    private static final int THEME_SEPIA = 1;
    private static final int THEME_DARK = 2;

    private static final int SEPIA_BG = 0xFFF4ECD8;
    private static final int SEPIA_TEXT = 0xFF3B2F23;
    private static final int SEPIA_ACCENT = 0xFF8B5A2B;
    private static final int SEPIA_ON_ACCENT = 0xFFFFFFFF;

    private static final int DARK_BG = 0xFF0D0D0F;
    private static final int DARK_TEXT = 0xFFE6E6EA;

    private static final String TYPE_H1 = "header-one";
    private static final String TYPE_H2 = "header-two";
    private static final String TYPE_QUOTE = "blockquote";
    private static final String TYPE_BULLET = "unordered-list-item";
    private static final String TYPE_UNSTYLED = "unstyled";

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;
    private final String articleRestId;

    private int fontSp;
    private int readerTheme;

    private String seedTitle = "";
    private String seedPreviewText = "";
    private String seedCoverUrl = "";

    private BackendTypes.ArticleEntityItem loadedItem;
    private String displayedCoverUrl = "";
    private boolean loading;
    private boolean loadError;
    private String lastErrorMessage = "";
    private int generation;
    private boolean destroyed;

    private LinearLayout rootView;
    private LinearLayout topBar;
    private View topBarDivider;
    private ImageView backView;
    private TextView headerTitleView;
    private TextView fontMinusBtn;
    private TextView fontPlusBtn;
    private TextView themePill;
    private ImageView openExternalBtn;

    private FrameLayout bodyFrame;
    private ScrollView scrollView;
    private LinearLayout contentContainer;
    private ImageView coverView;
    private GradientDrawable coverBg;
    private TextView articleTitleView;
    private TextView readTimeView;
    private View metaDivider;
    private LinearLayout blocksContainer;
    private LinearLayout inlineLoadingRow;
    private HarpySpinner inlineSpinner;
    private TextView inlineLoadingText;
    private LinearLayout inlineErrorBox;
    private ErrorRetryView inlineErrorView;
    private TextView inlineFallbackBtn;

    private LinearLayout loadingContainer;
    private HarpySpinner loadingSpinner;
    private TextView loadingText;

    private LinearLayout errorContainer;
    private ErrorRetryView errorView;
    private TextView errorFallbackBtn;

    ArticleReaderPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                      String articleRestId) {
        this.activity = activity;
        this.host = host;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.topInsetPx = Math.max(0, topInsetPx);
        this.articleRestId = articleRestId != null ? articleRestId.trim() : "";
        this.fontSp = clampFontSp(readIntPref(PREF_FONT_SP, DEFAULT_FONT_SP));
        this.readerTheme = normalizeReaderTheme(readIntPref(PREF_THEME, THEME_HARPY));
    }

    /** Seeds header/cover/preview so content displays immediately while full blocks load. */
    void setSeed(String title, String previewText, String coverUrl) {
        this.seedTitle = safe(title);
        this.seedPreviewText = safe(previewText);
        this.seedCoverUrl = safe(coverUrl);
        if (rootView != null && !destroyed) {
            renderContent();
            updateStateVisibility();
        }
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        destroyed = false;

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);

        View topSpacer = new View(activity);
        root.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));
        root.addView(buildTopBar(), new LinearLayout.LayoutParams(-1, dp(52)));

        topBarDivider = new View(activity);
        root.addView(topBarDivider, new LinearLayout.LayoutParams(-1, Math.max(1, dp(1))));

        bodyFrame = new FrameLayout(activity);
        bodyFrame.addView(buildScrollContent(), new FrameLayout.LayoutParams(-1, -1));
        bodyFrame.addView(buildCenteredLoading(), new FrameLayout.LayoutParams(-1, -1));
        bodyFrame.addView(buildCenteredError(), new FrameLayout.LayoutParams(-1, -1));
        root.addView(bodyFrame, new LinearLayout.LayoutParams(-1, 0, 1f));

        rootView = root;
        applyReaderTheme();
        renderContent();
        fetchArticle();
        return rootView;
    }

    private View buildTopBar() {
        topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(4), 0, dp(4), 0);

        backView = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON, dp(20), readerText());
        backView.setPadding(dp(10), dp(10), dp(10), dp(10));
        HarpyA11y.button(backView, HarpyI18n.t("common.back", "back"));
        backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (host != null) host.onArticleReaderBack();
            }
        });
        topBar.addView(backView, new LinearLayout.LayoutParams(dp(40), dp(40)));

        headerTitleView = new TextView(activity);
        headerTitleView.setText(HarpyI18n.t("articles.reader_title", "article"));
        headerTitleView.setTextSize(17 + theme.fontDelta);
        headerTitleView.setTypeface(Fonts.comfortaaLight(activity));
        headerTitleView.setSingleLine(true);
        headerTitleView.setEllipsize(TextUtils.TruncateAt.END);
        headerTitleView.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, -2, 1f);
        titleLp.leftMargin = dp(2);
        titleLp.rightMargin = dp(6);
        topBar.addView(headerTitleView, titleLp);

        fontMinusBtn = buildControlPill("A-");
        fontMinusBtn.setMinimumWidth(dp(34));
        HarpyA11y.button(fontMinusBtn, HarpyI18n.t("articles.font_decrease", "decrease font size"));
        fontMinusBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                adjustFontSize(-1);
            }
        });
        topBar.addView(fontMinusBtn, new LinearLayout.LayoutParams(-2, dp(30)));

        fontPlusBtn = buildControlPill("A+");
        fontPlusBtn.setMinimumWidth(dp(34));
        HarpyA11y.button(fontPlusBtn, HarpyI18n.t("articles.font_increase", "increase font size"));
        fontPlusBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                adjustFontSize(1);
            }
        });
        LinearLayout.LayoutParams plusLp = new LinearLayout.LayoutParams(-2, dp(30));
        plusLp.leftMargin = dp(4);
        topBar.addView(fontPlusBtn, plusLp);

        themePill = buildControlPill(readerThemeLabel());
        HarpyA11y.button(themePill, HarpyI18n.t("articles.cycle_theme", "change reading theme"));
        themePill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cycleReaderTheme();
            }
        });
        LinearLayout.LayoutParams themeLp = new LinearLayout.LayoutParams(-2, dp(30));
        themeLp.leftMargin = dp(6);
        topBar.addView(themePill, themeLp);

        openExternalBtn = HarpyIcons.create(activity, HarpyIcons.Icon.OPEN_EXTERNAL,
                dp(19), readerText());
        openExternalBtn.setPadding(dp(10), dp(10), dp(10), dp(10));
        HarpyA11y.button(openExternalBtn, HarpyI18n.t("articles.action_open_x", "open in X"));
        boolean hasId = !articleRestId.isEmpty();
        openExternalBtn.setEnabled(hasId);
        openExternalBtn.setAlpha(hasId ? 1f : 0.4f);
        openExternalBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openWebFallback();
            }
        });
        LinearLayout.LayoutParams extLp = new LinearLayout.LayoutParams(dp(40), dp(40));
        extLp.leftMargin = dp(2);
        topBar.addView(openExternalBtn, extLp);

        return topBar;
    }

    private TextView buildControlPill(String label) {
        TextView view = new TextView(activity);
        view.setText(label);
        view.setTextSize(12);
        view.setTypeface(Fonts.comfortaa(activity, true));
        view.setGravity(Gravity.CENTER);
        view.setSingleLine(true);
        view.setPadding(dp(8), 0, dp(8), 0);
        return view;
    }

    private View buildScrollContent() {
        scrollView = new ScrollView(activity);
        scrollView.setVerticalScrollBarEnabled(true);
        scrollView.setClipToPadding(false);

        contentContainer = new LinearLayout(activity);
        contentContainer.setOrientation(LinearLayout.VERTICAL);
        contentContainer.setPadding(dp(20), dp(16), dp(20), dp(48));

        coverView = new ImageView(activity);
        coverView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        coverBg = new GradientDrawable();
        coverBg.setCornerRadius(dp(12));
        coverView.setBackground(coverBg);
        coverView.setClipToOutline(true);
        LinearLayout.LayoutParams coverLp = new LinearLayout.LayoutParams(-1, dp(200));
        coverLp.bottomMargin = dp(18);
        coverView.setVisibility(View.GONE);
        contentContainer.addView(coverView, coverLp);

        articleTitleView = new TextView(activity);
        articleTitleView.setTypeface(Fonts.comfortaa(activity, true));
        articleTitleView.setLineSpacing(0f, 1.25f);
        articleTitleView.setTextIsSelectable(true);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(-1, -2);
        titleLp.bottomMargin = dp(8);
        contentContainer.addView(articleTitleView, titleLp);

        readTimeView = new TextView(activity);
        readTimeView.setTypeface(Fonts.openSans(activity, false));
        readTimeView.setTextSize(13);
        LinearLayout.LayoutParams metaLp = new LinearLayout.LayoutParams(-1, -2);
        metaLp.bottomMargin = dp(16);
        contentContainer.addView(readTimeView, metaLp);

        metaDivider = new View(activity);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(-1, Math.max(1, dp(1)));
        divLp.bottomMargin = dp(20);
        contentContainer.addView(metaDivider, divLp);

        blocksContainer = new LinearLayout(activity);
        blocksContainer.setOrientation(LinearLayout.VERTICAL);
        contentContainer.addView(blocksContainer, new LinearLayout.LayoutParams(-1, -2));

        inlineLoadingRow = new LinearLayout(activity);
        inlineLoadingRow.setOrientation(LinearLayout.HORIZONTAL);
        inlineLoadingRow.setGravity(Gravity.CENTER_VERTICAL);
        inlineLoadingRow.setPadding(0, dp(20), 0, dp(8));
        inlineSpinner = new HarpySpinner(activity, readerAccent());
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        spLp.rightMargin = dp(10);
        inlineLoadingRow.addView(inlineSpinner, spLp);
        inlineLoadingText = new TextView(activity);
        inlineLoadingText.setText(HarpyI18n.t("articles.loading", "loading article..."));
        inlineLoadingText.setTextSize(13);
        inlineLoadingText.setTypeface(Fonts.openSans(activity, false));
        inlineLoadingRow.addView(inlineLoadingText, new LinearLayout.LayoutParams(-2, -2));
        inlineLoadingRow.setVisibility(View.GONE);
        contentContainer.addView(inlineLoadingRow, new LinearLayout.LayoutParams(-1, -2));

        inlineErrorBox = new LinearLayout(activity);
        inlineErrorBox.setOrientation(LinearLayout.VERTICAL);
        inlineErrorBox.setGravity(Gravity.CENTER_HORIZONTAL);
        inlineErrorBox.setPadding(0, dp(16), 0, dp(16));
        inlineErrorView = new ErrorRetryView(activity, theme, "", new Runnable() {
            @Override
            public void run() {
                fetchArticle();
            }
        });
        inlineErrorBox.addView(inlineErrorView, new LinearLayout.LayoutParams(-1, -2));
        inlineFallbackBtn = buildOpenInXButton();
        LinearLayout.LayoutParams fbLp = new LinearLayout.LayoutParams(-2, -2);
        fbLp.topMargin = dp(4);
        inlineErrorBox.addView(inlineFallbackBtn, fbLp);
        inlineErrorBox.setVisibility(View.GONE);
        contentContainer.addView(inlineErrorBox, new LinearLayout.LayoutParams(-1, -2));

        scrollView.addView(contentContainer, new ScrollView.LayoutParams(-1, -2));
        return scrollView;
    }

    private View buildCenteredLoading() {
        loadingContainer = new LinearLayout(activity);
        loadingContainer.setOrientation(LinearLayout.VERTICAL);
        loadingContainer.setGravity(Gravity.CENTER);
        loadingContainer.setPadding(dp(24), dp(24), dp(24), dp(24));

        loadingSpinner = new HarpySpinner(activity, readerAccent());
        loadingContainer.addView(loadingSpinner, new LinearLayout.LayoutParams(dp(36), dp(36)));

        loadingText = new TextView(activity);
        loadingText.setText(HarpyI18n.t("articles.loading", "loading article..."));
        loadingText.setTextSize(14);
        loadingText.setTypeface(Fonts.comfortaaLight(activity));
        loadingText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.topMargin = dp(12);
        loadingContainer.addView(loadingText, lp);

        loadingContainer.setVisibility(View.GONE);
        return loadingContainer;
    }

    private View buildCenteredError() {
        errorContainer = new LinearLayout(activity);
        errorContainer.setOrientation(LinearLayout.VERTICAL);
        errorContainer.setGravity(Gravity.CENTER);
        errorContainer.setPadding(dp(24), dp(24), dp(24), dp(24));

        errorView = new ErrorRetryView(activity, theme, "", new Runnable() {
            @Override
            public void run() {
                fetchArticle();
            }
        });
        errorContainer.addView(errorView, new LinearLayout.LayoutParams(-1, -2));

        errorFallbackBtn = buildOpenInXButton();
        LinearLayout.LayoutParams fbLp = new LinearLayout.LayoutParams(-2, -2);
        fbLp.topMargin = dp(6);
        errorContainer.addView(errorFallbackBtn, fbLp);

        errorContainer.setVisibility(View.GONE);
        return errorContainer;
    }

    private TextView buildOpenInXButton() {
        TextView btn = new TextView(activity);
        btn.setText(HarpyI18n.t("articles.open_in_x", "Open in X"));
        btn.setTextSize(14);
        btn.setTypeface(Fonts.comfortaa(activity, true));
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(22), dp(11), dp(22), dp(11));
        btn.setClickable(true);
        btn.setFocusable(true);
        HarpyA11y.button(btn, HarpyI18n.t("articles.open_in_x", "Open in X"));
        boolean hasId = !articleRestId.isEmpty();
        btn.setEnabled(hasId);
        btn.setAlpha(hasId ? 1f : 0.45f);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openWebFallback();
            }
        });
        return btn;
    }

    private void fetchArticle() {
        if (destroyed) return;
        generation++;
        final int token = generation;

        if (articleRestId.isEmpty()) {
            loading = false;
            loadError = true;
            lastErrorMessage = HarpyI18n.t("common.load_failed", "something went wrong");
            updateStateVisibility();
            return;
        }

        if (!HarpyBackend.isReady() || HarpyBackend.get() == null
                || HarpyBackend.get().articles() == null) {
            loading = false;
            loadError = true;
            lastErrorMessage = HarpyI18n.t("common.load_failed", "something went wrong");
            updateStateVisibility();
            return;
        }

        loading = true;
        loadError = false;
        updateStateVisibility();

        HarpyBackend.get().articles().fetchArticleById(articleRestId,
                new BackendTypes.Callback<BackendTypes.ArticleEntityItem>() {
                    @Override
                    public void onSuccess(final BackendTypes.ArticleEntityItem item) {
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || token != generation) return;
                                loading = false;
                                if (item == null) {
                                    loadError = true;
                                    lastErrorMessage = HarpyI18n.t(
                                            "common.load_failed", "something went wrong");
                                } else {
                                    loadedItem = item;
                                    loadError = false;
                                    renderContent();
                                }
                                updateStateVisibility();
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error error) {
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || token != generation) return;
                                loading = false;
                                loadError = true;
                                lastErrorMessage = (error != null
                                        && !safe(error.message).isEmpty())
                                        ? safe(error.message)
                                        : HarpyI18n.t(
                                                "common.load_failed", "something went wrong");
                                updateStateVisibility();
                            }
                        });
                    }
                });
    }

    private void renderContent() {
        if (contentContainer == null) return;

        String coverUrl = resolveCoverUrl();
        if (!coverUrl.isEmpty()) {
            coverView.setVisibility(View.VISIBLE);
            if (!coverUrl.equals(displayedCoverUrl)) {
                displayedCoverUrl = coverUrl;
                ImageLoader.load(coverUrl, coverView, theme);
            }
        } else {
            displayedCoverUrl = "";
            coverView.setVisibility(View.GONE);
        }

        String title = resolveTitle();
        if (!title.isEmpty()) {
            articleTitleView.setText(title);
            articleTitleView.setVisibility(View.VISIBLE);
        } else if (loadedItem != null) {
            articleTitleView.setText(HarpyI18n.t("articles.untitled", "(untitled article)"));
            articleTitleView.setVisibility(View.VISIBLE);
        } else {
            articleTitleView.setVisibility(View.GONE);
        }
        articleTitleView.setTextSize(fontSp + 8);
        articleTitleView.setTextColor(readerText());

        List<String> blockTypes = new ArrayList<String>();
        List<String> blockTexts = new ArrayList<String>();
        collectBlocks(blockTypes, blockTexts);

        int minutes = estimateReadMinutes(title, blockTexts);
        if (minutes > 0) {
            readTimeView.setText(HarpyI18n.tf("articles.read_time", "~%d min read", minutes));
            readTimeView.setVisibility(View.VISIBLE);
        } else {
            readTimeView.setVisibility(View.GONE);
        }
        readTimeView.setTextColor(readerSubtext());

        metaDivider.setVisibility((!title.isEmpty() || !blockTexts.isEmpty())
                ? View.VISIBLE : View.GONE);
        metaDivider.setBackgroundColor(readerDivider());

        renderBlocks(blockTypes, blockTexts);
        updateStateVisibility();
    }

    private void collectBlocks(List<String> outTypes, List<String> outTexts) {
        if (loadedItem != null && loadedItem.blockTexts != null
                && !loadedItem.blockTexts.isEmpty()) {
            for (int i = 0; i < loadedItem.blockTexts.size(); i++) {
                String text = loadedItem.blockTexts.get(i);
                if (text == null || text.trim().isEmpty()) continue;
                String type = (loadedItem.blockTypes != null && i < loadedItem.blockTypes.size())
                        ? safe(loadedItem.blockTypes.get(i)) : TYPE_UNSTYLED;
                outTypes.add(type.isEmpty() ? TYPE_UNSTYLED : type);
                outTexts.add(text);
            }
            if (!outTexts.isEmpty()) return;
        }

        String fallback = "";
        if (loadedItem != null && !safe(loadedItem.bodyText).isEmpty()) {
            fallback = loadedItem.bodyText;
        } else if (loadedItem != null && !safe(loadedItem.previewText).isEmpty()) {
            fallback = loadedItem.previewText;
        } else if (!seedPreviewText.isEmpty()) {
            fallback = seedPreviewText;
        }

        if (!fallback.isEmpty()) {
            String[] lines = fallback.split("\\r?\\n");
            for (int i = 0; i < lines.length; i++) {
                String line = lines[i];
                if (line != null && !line.trim().isEmpty()) {
                    outTypes.add(TYPE_UNSTYLED);
                    outTexts.add(line.trim());
                }
            }
        }
    }

    private void renderBlocks(List<String> types, List<String> texts) {
        if (blocksContainer == null) return;
        blocksContainer.removeAllViews();

        int textColor = readerText();
        int subColor = readerSubtext();
        int accentColor = readerAccent();

        for (int i = 0; i < texts.size(); i++) {
            String type = i < types.size() ? types.get(i) : TYPE_UNSTYLED;
            String text = texts.get(i);
            View blockView;
            int topMarginDp;
            int bottomMarginDp;

            if (TYPE_H1.equals(type)) {
                TextView tv = new TextView(activity);
                tv.setText(text);
                tv.setTextSize(fontSp + 6);
                tv.setTypeface(Fonts.comfortaa(activity, true));
                tv.setTextColor(textColor);
                tv.setLineSpacing(0f, 1.25f);
                tv.setTextIsSelectable(true);
                blockView = tv;
                topMarginDp = i == 0 ? 0 : 18;
                bottomMarginDp = 10;
            } else if (TYPE_H2.equals(type)) {
                TextView tv = new TextView(activity);
                tv.setText(text);
                tv.setTextSize(fontSp + 3);
                tv.setTypeface(Fonts.comfortaa(activity, true));
                tv.setTextColor(textColor);
                tv.setLineSpacing(0f, 1.3f);
                tv.setTextIsSelectable(true);
                blockView = tv;
                topMarginDp = i == 0 ? 0 : 14;
                bottomMarginDp = 8;
            } else if (TYPE_QUOTE.equals(type)) {
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(dp(4), dp(2), 0, dp(2));

                View bar = new View(activity);
                GradientDrawable barBg = new GradientDrawable();
                barBg.setColor(accentColor);
                barBg.setCornerRadius(dp(2));
                bar.setBackground(barBg);
                LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(dp(3), -1);
                barLp.rightMargin = dp(12);
                row.addView(bar, barLp);

                TextView tv = new TextView(activity);
                tv.setText(text);
                tv.setTextSize(fontSp);
                tv.setTypeface(Typeface.create(Fonts.openSans(activity, false), Typeface.ITALIC));
                tv.setTextColor(subColor);
                tv.setLineSpacing(0f, 1.45f);
                tv.setTextIsSelectable(true);
                row.addView(tv, new LinearLayout.LayoutParams(0, -2, 1f));

                blockView = row;
                topMarginDp = i == 0 ? 0 : 6;
                bottomMarginDp = 12;
            } else if (TYPE_BULLET.equals(type)) {
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(dp(8), 0, 0, 0);

                TextView bullet = new TextView(activity);
                bullet.setText("\u2022 ");
                bullet.setTextSize(fontSp);
                bullet.setTypeface(Fonts.openSans(activity, true));
                bullet.setTextColor(accentColor);
                bullet.setLineSpacing(0f, 1.45f);
                row.addView(bullet, new LinearLayout.LayoutParams(-2, -2));

                TextView tv = new TextView(activity);
                tv.setText(text);
                tv.setTextSize(fontSp);
                tv.setTypeface(Fonts.openSans(activity, false));
                tv.setTextColor(textColor);
                tv.setLineSpacing(0f, 1.45f);
                tv.setTextIsSelectable(true);
                row.addView(tv, new LinearLayout.LayoutParams(0, -2, 1f));

                blockView = row;
                topMarginDp = 0;
                bottomMarginDp = 8;
            } else {
                TextView tv = new TextView(activity);
                tv.setText(text);
                tv.setTextSize(fontSp);
                tv.setTypeface(Fonts.openSans(activity, false));
                tv.setTextColor(textColor);
                tv.setLineSpacing(0f, 1.45f);
                tv.setTextIsSelectable(true);
                blockView = tv;
                topMarginDp = 0;
                bottomMarginDp = 12;
            }

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = dp(topMarginDp);
            lp.bottomMargin = dp(bottomMarginDp);
            blocksContainer.addView(blockView, lp);
        }
    }

    private void updateStateVisibility() {
        boolean hasSeed = !seedTitle.isEmpty() || !seedPreviewText.isEmpty()
                || !seedCoverUrl.isEmpty();
        boolean hasLoaded = loadedItem != null;
        boolean showContent = hasLoaded || hasSeed;

        if (scrollView != null) {
            scrollView.setVisibility(showContent ? View.VISIBLE : View.GONE);
        }
        if (loadingContainer != null) {
            loadingContainer.setVisibility((loading && !showContent) ? View.VISIBLE : View.GONE);
        }
        if (errorContainer != null) {
            boolean showCenteredError = !loading && loadError && !showContent;
            if (showCenteredError && errorView != null) {
                errorView.setMessage(lastErrorMessage);
            }
            errorContainer.setVisibility(showCenteredError ? View.VISIBLE : View.GONE);
        }
        if (inlineLoadingRow != null) {
            inlineLoadingRow.setVisibility((loading && showContent && !hasLoaded)
                    ? View.VISIBLE : View.GONE);
        }
        if (inlineErrorBox != null) {
            boolean showInlineError = !loading && loadError && showContent && !hasLoaded;
            if (showInlineError && inlineErrorView != null) {
                inlineErrorView.setMessage(lastErrorMessage);
            }
            inlineErrorBox.setVisibility(showInlineError ? View.VISIBLE : View.GONE);
        }
    }

    private void adjustFontSize(int delta) {
        int next = clampFontSp(fontSp + delta);
        if (next == fontSp) return;
        fontSp = next;
        writeIntPref(PREF_FONT_SP, fontSp);
        updateFontButtons();
        renderContent();
    }

    private void updateFontButtons() {
        if (fontMinusBtn != null) {
            boolean canDecrease = fontSp > MIN_FONT_SP;
            fontMinusBtn.setEnabled(canDecrease);
            fontMinusBtn.setAlpha(canDecrease ? 1f : 0.4f);
        }
        if (fontPlusBtn != null) {
            boolean canIncrease = fontSp < MAX_FONT_SP;
            fontPlusBtn.setEnabled(canIncrease);
            fontPlusBtn.setAlpha(canIncrease ? 1f : 0.4f);
        }
    }

    private void cycleReaderTheme() {
        readerTheme = (readerTheme + 1) % 3;
        writeIntPref(PREF_THEME, readerTheme);
        applyReaderTheme();
        renderContent();
    }

    private void applyReaderTheme() {
        int bg = readerBg();
        int text = readerText();
        int sub = readerSubtext();
        int div = readerDivider();
        int accent = readerAccent();
        int card = readerCard();
        int onAccent = readerOnAccent();
        int ripple = HarpyTheme.withAlpha(accent, 0x22);

        if (rootView != null) {
            rootView.setBackgroundColor(bg);
        }
        if (topBar != null) {
            topBar.setBackgroundColor(bg);
        }
        if (topBarDivider != null) {
            topBarDivider.setBackgroundColor(div);
        }
        if (backView != null) {
            HarpyIcons.setColor(backView, text);
            backView.setBackground(rippleSurface(Color.TRANSPARENT, 0, 0, 20, ripple));
        }
        if (headerTitleView != null) {
            headerTitleView.setTextColor(text);
            headerTitleView.setTextSize(17 + theme.fontDelta);
        }
        if (fontMinusBtn != null) {
            fontMinusBtn.setTextColor(text);
            fontMinusBtn.setBackground(rippleSurface(card, div, Math.max(1, dp(1)), 15, ripple));
        }
        if (fontPlusBtn != null) {
            fontPlusBtn.setTextColor(text);
            fontPlusBtn.setBackground(rippleSurface(card, div, Math.max(1, dp(1)), 15, ripple));
        }
        updateFontButtons();
        if (themePill != null) {
            themePill.setText(readerThemeLabel());
            themePill.setTextColor(accent);
            themePill.setBackground(rippleSurface(
                    HarpyTheme.withAlpha(accent, 0x1F),
                    HarpyTheme.withAlpha(accent, 0x55),
                    Math.max(1, dp(1)), 15, ripple));
        }
        if (openExternalBtn != null) {
            HarpyIcons.setColor(openExternalBtn, text);
            openExternalBtn.setBackground(rippleSurface(Color.TRANSPARENT, 0, 0, 20, ripple));
        }
        if (coverBg != null) {
            coverBg.setColor(card);
        }
        if (articleTitleView != null) {
            articleTitleView.setTextColor(text);
        }
        if (readTimeView != null) {
            readTimeView.setTextColor(sub);
        }
        if (metaDivider != null) {
            metaDivider.setBackgroundColor(div);
        }
        if (inlineSpinner != null) {
            inlineSpinner.setColor(accent);
        }
        if (inlineLoadingText != null) {
            inlineLoadingText.setTextColor(sub);
        }
        if (loadingSpinner != null) {
            loadingSpinner.setColor(accent);
        }
        if (loadingText != null) {
            loadingText.setTextColor(sub);
        }

        HarpyTheme surfaceTheme = readerHarpyTheme();
        if (errorView != null) {
            errorView.applyTheme(surfaceTheme);
        }
        if (inlineErrorView != null) {
            inlineErrorView.applyTheme(surfaceTheme);
        }
        int onAccentRipple = HarpyTheme.withAlpha(onAccent, 0x3D);
        if (errorFallbackBtn != null) {
            errorFallbackBtn.setTextColor(onAccent);
            errorFallbackBtn.setBackground(rippleSurface(accent, 0, 0, 18, onAccentRipple));
        }
        if (inlineFallbackBtn != null) {
            inlineFallbackBtn.setTextColor(onAccent);
            inlineFallbackBtn.setBackground(rippleSurface(accent, 0, 0, 18, onAccentRipple));
        }
    }

    private HarpyTheme readerHarpyTheme() {
        if (readerTheme == THEME_SEPIA) {
            return HarpyTheme.custom(THEME_SEPIA, "sepia",
                    new int[]{SEPIA_BG}, SEPIA_ACCENT, SEPIA_ACCENT,
                    HarpyTheme.withAlpha(SEPIA_TEXT, 0x18));
        }
        if (readerTheme == THEME_DARK) {
            return HarpyTheme.custom(THEME_DARK, "dark",
                    new int[]{DARK_BG}, theme.accent, theme.secondary,
                    HarpyTheme.withAlpha(DARK_TEXT, 0x1A));
        }
        return theme;
    }

    private int readerBg() {
        if (readerTheme == THEME_SEPIA) return SEPIA_BG;
        if (readerTheme == THEME_DARK) return DARK_BG;
        return theme.background;
    }

    private int readerText() {
        if (readerTheme == THEME_SEPIA) return SEPIA_TEXT;
        if (readerTheme == THEME_DARK) return DARK_TEXT;
        return theme.text;
    }

    private int readerSubtext() {
        if (readerTheme == THEME_SEPIA) return HarpyTheme.withAlpha(SEPIA_TEXT, 0xAA);
        if (readerTheme == THEME_DARK) return HarpyTheme.withAlpha(DARK_TEXT, 0xAA);
        return theme.subtext;
    }

    private int readerDivider() {
        if (readerTheme == THEME_SEPIA) return HarpyTheme.withAlpha(SEPIA_TEXT, 0x33);
        if (readerTheme == THEME_DARK) return HarpyTheme.withAlpha(DARK_TEXT, 0x33);
        return theme.divider;
    }

    private int readerAccent() {
        if (readerTheme == THEME_SEPIA) return SEPIA_ACCENT;
        return theme.accent;
    }

    private int readerCard() {
        if (readerTheme == THEME_SEPIA) return HarpyTheme.withAlpha(SEPIA_TEXT, 0x14);
        if (readerTheme == THEME_DARK) return HarpyTheme.withAlpha(DARK_TEXT, 0x18);
        return theme.card;
    }

    private int readerOnAccent() {
        if (readerTheme == THEME_SEPIA) return SEPIA_ON_ACCENT;
        return theme.onPrimary;
    }

    private String readerThemeLabel() {
        if (readerTheme == THEME_SEPIA) {
            return HarpyI18n.t("articles.theme_sepia", "Sepia");
        }
        if (readerTheme == THEME_DARK) {
            return HarpyI18n.t("articles.theme_dark", "Dark");
        }
        return HarpyI18n.t("articles.theme_harpy", "Harpy");
    }

    private String resolveTitle() {
        if (loadedItem != null && !safe(loadedItem.title).isEmpty()) {
            return safe(loadedItem.title);
        }
        return seedTitle;
    }

    private String resolveCoverUrl() {
        if (loadedItem != null && !safe(loadedItem.coverMediaUrl).isEmpty()) {
            return safe(loadedItem.coverMediaUrl);
        }
        return seedCoverUrl;
    }

    private void openWebFallback() {
        if (host != null && !articleRestId.isEmpty()) {
            host.openArticleWebFallback("https://x.com/i/article/" + articleRestId);
        }
    }

    private static int estimateReadMinutes(String title, List<String> blocks) {
        int latinWords = 0;
        int cjkChars = 0;
        if (title != null && !title.isEmpty()) {
            int[] counts = countReadingUnits(title);
            latinWords += counts[0];
            cjkChars += counts[1];
        }
        if (blocks != null) {
            for (int i = 0; i < blocks.size(); i++) {
                String b = blocks.get(i);
                if (b == null || b.isEmpty()) continue;
                int[] counts = countReadingUnits(b);
                latinWords += counts[0];
                cjkChars += counts[1];
            }
        }
        if (latinWords == 0 && cjkChars == 0) return 0;
        double minutes = (latinWords / 200.0) + (cjkChars / 350.0);
        return Math.max(1, (int) Math.ceil(minutes));
    }

    private static int[] countReadingUnits(String text) {
        int latinWords = 0;
        int cjkChars = 0;
        boolean inWord = false;
        int len = text.length();
        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            if (isCjk(c)) {
                cjkChars++;
                inWord = false;
            } else if (Character.isWhitespace(c)) {
                inWord = false;
            } else if (!inWord) {
                latinWords++;
                inWord = true;
            }
        }
        return new int[]{latinWords, cjkChars};
    }

    private static boolean isCjk(char c) {
        Character.UnicodeBlock block = Character.UnicodeBlock.of(c);
        return block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
                || block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A
                || block == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS
                || block == Character.UnicodeBlock.HIRAGANA
                || block == Character.UnicodeBlock.KATAKANA
                || block == Character.UnicodeBlock.HANGUL_SYLLABLES;
    }

    private Drawable rippleSurface(int bgColor, int strokeColor, int strokePx,
                                   int radiusDp, int rippleColor) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(bgColor);
        shape.setCornerRadius(dp(radiusDp));
        if (strokePx > 0) {
            shape.setStroke(strokePx, strokeColor);
        }
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(radiusDp));
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), shape, mask);
    }

    private int readIntPref(String key, int defValue) {
        try {
            SharedPreferences prefs = activity.getSharedPreferences(
                    PREFS_NAME, Context.MODE_PRIVATE);
            return prefs.getInt(key, defValue);
        } catch (Throwable ignored) {
            return defValue;
        }
    }

    private void writeIntPref(String key, int value) {
        try {
            SharedPreferences prefs = activity.getSharedPreferences(
                    PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().putInt(key, value).apply();
        } catch (Throwable ignored) {
        }
    }

    private static int clampFontSp(int sp) {
        if (sp < MIN_FONT_SP) return MIN_FONT_SP;
        if (sp > MAX_FONT_SP) return MAX_FONT_SP;
        return sp;
    }

    private static int normalizeReaderTheme(int value) {
        if (value == THEME_SEPIA || value == THEME_DARK) return value;
        return THEME_HARPY;
    }

    private static String safe(String s) {
        return s != null ? s.trim() : "";
    }

    private void runOnUi(Runnable task) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        activity.runOnUiThread(task);
    }

    @Override
    public boolean onBackPressed() {
        if (host != null) {
            host.onArticleReaderBack();
            return true;
        }
        return false;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null) return;
        this.theme = newTheme;
        if (rootView == null || destroyed) return;
        applyReaderTheme();
        renderContent();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        generation++;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
