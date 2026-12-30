package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.Editable;
import android.text.InputType;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;
import android.text.style.URLSpan;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/**
 * Harpy block-based Article editor supporting title editing, cover image upload/removal,
 * DraftJS block authoring, draft persistence, and publishing with promo post options.
 */
final class ArticleComposerPage implements HarpyPage {

    interface Host {
        void onArticleComposerClose(boolean changed);
    }

    static final int REQUEST_PICK_COVER = 4150;

    private static final String TYPE_PARAGRAPH = "unstyled";
    private static final String TYPE_H1 = "header-one";
    private static final String TYPE_H2 = "header-two";
    private static final String TYPE_QUOTE = "blockquote";
    private static final String TYPE_BULLET = "unordered-list-item";

    private static final String STYLE_BOLD = "Bold";
    private static final String STYLE_ITALIC = "Italic";
    private static final String STYLE_STRIKETHROUGH = "Strikethrough";

    private static final String[] BLOCK_TYPES = {
            TYPE_PARAGRAPH,
            TYPE_H1,
            TYPE_H2,
            TYPE_QUOTE,
            TYPE_BULLET
    };

    private static final String[] CONVERSATION_MODES = {
            "",
            "Verified",
            "Subscribers",
            "ByInvitation"
    };

    private static final ExecutorService IO_POOL = Executors.newSingleThreadExecutor();

    private static final class EditorBlock {
        String key;
        String type;
        String text;
        final List<BackendTypes.ArticleInlineStyleRange> inlineStyles =
                new ArrayList<BackendTypes.ArticleInlineStyleRange>();
        final List<BackendTypes.ArticleLinkRange> links =
                new ArrayList<BackendTypes.ArticleLinkRange>();

        EditorBlock(String type, String text) {
            this("", type, text, null, null);
        }

        EditorBlock(String key, String type, String text,
                    List<BackendTypes.ArticleInlineStyleRange> styles,
                    List<BackendTypes.ArticleLinkRange> linkRanges) {
            this.key = key != null ? key : "";
            this.type = normalizeBlockType(type);
            this.text = text != null ? text : "";
            if (styles != null) {
                for (int i = 0; i < styles.size(); i++) {
                    BackendTypes.ArticleInlineStyleRange r = styles.get(i);
                    if (r != null && r.length > 0 && !safe(r.style).isEmpty()) {
                        this.inlineStyles.add(new BackendTypes.ArticleInlineStyleRange(
                                r.offset, r.length, r.style));
                    }
                }
            }
            if (linkRanges != null) {
                for (int i = 0; i < linkRanges.size(); i++) {
                    BackendTypes.ArticleLinkRange l = linkRanges.get(i);
                    if (l != null && l.length > 0 && !safe(l.url).isEmpty()) {
                        this.links.add(new BackendTypes.ArticleLinkRange(
                                l.offset, l.length, l.url));
                    }
                }
            }
        }
    }

    private interface SelectionChangeListener {
        void onSelectionChanged(int selStart, int selEnd);
    }

    private static final class FormattingEditText extends EditText {
        private SelectionChangeListener selectionListener;

        FormattingEditText(Context context) {
            super(context);
        }

        void setSelectionChangeListener(SelectionChangeListener listener) {
            this.selectionListener = listener;
        }

        @Override
        protected void onSelectionChanged(int selStart, int selEnd) {
            super.onSelectionChanged(selStart, selEnd);
            if (selectionListener != null) {
                selectionListener.onSelectionChanged(selStart, selEnd);
            }
        }
    }

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;
    private final BackendTypes.ArticleEntityItem seed;

    private LinearLayout rootView;
    private ImageView closeView;
    private TextView headerTitleView;
    private TextView saveDraftBtn;
    private TextView publishBtn;
    private LinearLayout statusRow;
    private HarpySpinner statusSpinner;
    private TextView statusTextView;
    private ScrollView scrollView;
    private FrameLayout coverContainer;
    private TextView titleLabelView;
    private EditText titleEdit;
    private TextView contentLabelView;
    private TextView blockCountView;
    private LinearLayout blocksContainer;
    private LinearLayout addBlockBtn;
    private ImageView addBlockIcon;
    private TextView addBlockText;
    private LinearLayout quickAddRow;

    private String articleId = "";
    private String titleText = "";
    private String coverMediaId = "";
    private String coverMediaUrl = "";
    private File tempCoverFile;
    private final List<EditorBlock> blocks = new ArrayList<EditorBlock>();
    private boolean dirty;
    private boolean anyChanged;
    private boolean busy;
    private boolean uploadingCover;
    private boolean suppressTextWatch;
    private boolean destroyed;

    ArticleComposerPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                        BackendTypes.ArticleEntityItem seed) {
        this.activity = activity;
        this.host = host;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.topInsetPx = Math.max(0, topInsetPx);
        this.seed = seed;
        initFromSeed();
    }

    private void initFromSeed() {
        blocks.clear();
        if (seed != null) {
            articleId = safe(seed.restId);
            titleText = seed.title != null ? seed.title : "";
            coverMediaId = safe(seed.coverMediaId);
            coverMediaUrl = safe(seed.coverMediaUrl);
            populateBlocksFromEntity(seed);
        }
        if (blocks.isEmpty()) {
            blocks.add(new EditorBlock(TYPE_PARAGRAPH, ""));
        }
    }

    private void populateBlocksFromEntity(BackendTypes.ArticleEntityItem item) {
        blocks.clear();
        if (item == null) return;
        if (item.blocks != null && !item.blocks.isEmpty()) {
            for (int i = 0; i < item.blocks.size(); i++) {
                BackendTypes.ArticleBlock b = item.blocks.get(i);
                if (b == null) continue;
                blocks.add(new EditorBlock(b.key, b.type, b.text, b.inlineStyles, b.links));
            }
        } else if (item.blockTexts != null && !item.blockTexts.isEmpty()) {
            for (int i = 0; i < item.blockTexts.size(); i++) {
                String type = (item.blockTypes != null && i < item.blockTypes.size())
                        ? item.blockTypes.get(i) : TYPE_PARAGRAPH;
                String text = item.blockTexts.get(i);
                blocks.add(new EditorBlock(type, text));
            }
        } else if (item.bodyText != null && !item.bodyText.trim().isEmpty()) {
            String[] parts = item.bodyText.split("\\n\\s*\\n");
            for (int i = 0; i < parts.length; i++) {
                String part = parts[i];
                if (part != null && !part.trim().isEmpty()) {
                    blocks.add(new EditorBlock(TYPE_PARAGRAPH, part));
                }
            }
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
        root.addView(buildHeader(), new LinearLayout.LayoutParams(-1, dp(52)));
        root.addView(buildStatusRow(), new LinearLayout.LayoutParams(-1, -2));

        scrollView = new ScrollView(activity);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setClipToPadding(false);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(8), dp(16), dp(48));

        coverContainer = new FrameLayout(activity);
        LinearLayout.LayoutParams coverLp = new LinearLayout.LayoutParams(-1, -2);
        coverLp.bottomMargin = dp(16);
        content.addView(coverContainer, coverLp);
        renderCoverCard();

        titleLabelView = sectionLabel(HarpyI18n.t("articles.field_title", "title"));
        content.addView(titleLabelView, new LinearLayout.LayoutParams(-1, -2));

        titleEdit = new EditText(activity);
        titleEdit.setHint(HarpyI18n.t("articles.title_hint", "article title"));
        titleEdit.setTypeface(Fonts.comfortaa(activity, true));
        titleEdit.setTextSize(20 + theme.fontDelta);
        titleEdit.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        titleEdit.setMaxLines(3);
        titleEdit.setGravity(Gravity.TOP | Gravity.START);
        HarpyInputs.styleField(activity, titleEdit, theme, 12, false);
        suppressTextWatch = true;
        titleEdit.setText(titleText);
        suppressTextWatch = false;
        titleEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (suppressTextWatch) return;
                titleText = s != null ? s.toString() : "";
                dirty = true;
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(-1, -2);
        titleLp.topMargin = dp(6);
        titleLp.bottomMargin = dp(18);
        content.addView(titleEdit, titleLp);

        LinearLayout contentHeader = new LinearLayout(activity);
        contentHeader.setOrientation(LinearLayout.HORIZONTAL);
        contentHeader.setGravity(Gravity.CENTER_VERTICAL);
        contentLabelView = sectionLabel(HarpyI18n.t("articles.field_content", "content"));
        contentHeader.addView(contentLabelView, new LinearLayout.LayoutParams(0, -2, 1f));

        blockCountView = new TextView(activity);
        blockCountView.setTextSize(11 + theme.fontDelta);
        blockCountView.setTypeface(Fonts.openSans(activity, false));
        blockCountView.setTextColor(theme.subtext);
        contentHeader.addView(blockCountView, new LinearLayout.LayoutParams(-2, -2));

        LinearLayout.LayoutParams chLp = new LinearLayout.LayoutParams(-1, -2);
        chLp.bottomMargin = dp(8);
        content.addView(contentHeader, chLp);

        blocksContainer = new LinearLayout(activity);
        blocksContainer.setOrientation(LinearLayout.VERTICAL);
        content.addView(blocksContainer, new LinearLayout.LayoutParams(-1, -2));

        addBlockBtn = new LinearLayout(activity);
        addBlockBtn.setOrientation(LinearLayout.HORIZONTAL);
        addBlockBtn.setGravity(Gravity.CENTER);
        addBlockBtn.setPadding(dp(16), dp(12), dp(16), dp(12));
        addBlockIcon = HarpyIcons.create(activity, HarpyIcons.Icon.PLUS, dp(16), theme.primary);
        LinearLayout.LayoutParams abIconLp = new LinearLayout.LayoutParams(dp(16), dp(16));
        abIconLp.rightMargin = dp(8);
        HarpyA11y.decorative(addBlockIcon);
        addBlockBtn.addView(addBlockIcon, abIconLp);
        addBlockText = new TextView(activity);
        addBlockText.setText(HarpyI18n.t("articles.add_block", "add block"));
        addBlockText.setTextSize(14 + theme.fontDelta);
        addBlockText.setTypeface(Fonts.comfortaa(activity, true));
        addBlockText.setTextColor(theme.primary);
        addBlockBtn.addView(addBlockText, new LinearLayout.LayoutParams(-2, -2));
        addBlockBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addBlock(TYPE_PARAGRAPH);
            }
        });
        styleAddBlockButton();
        LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(-1, -2);
        addLp.topMargin = dp(6);
        content.addView(addBlockBtn, addLp);

        quickAddRow = new LinearLayout(activity);
        quickAddRow.setOrientation(LinearLayout.HORIZONTAL);
        quickAddRow.setGravity(Gravity.CENTER_VERTICAL);
        HorizontalScrollView quickScroll = new HorizontalScrollView(activity);
        quickScroll.setHorizontalScrollBarEnabled(false);
        quickScroll.addView(quickAddRow, new HorizontalScrollView.LayoutParams(-2, -2));
        LinearLayout.LayoutParams qLp = new LinearLayout.LayoutParams(-1, -2);
        qLp.topMargin = dp(8);
        content.addView(quickScroll, qLp);
        rebuildQuickAddRow();

        scrollView.addView(content, new ScrollView.LayoutParams(-1, -2));
        root.addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1f));

        rootView = root;
        renderBlocks(-1);

        if (shouldHydrateFromServer()) {
            hydrateArticleById(articleId);
        }
        return rootView;
    }

    private boolean shouldHydrateFromServer() {
        if (seed == null || articleId.isEmpty()) return false;
        boolean noRichBlocks = seed.blocks == null || seed.blocks.isEmpty();
        boolean noBlocks = seed.blockTexts == null || seed.blockTexts.isEmpty();
        boolean noBody = safe(seed.bodyText).isEmpty();
        return noRichBlocks && noBlocks && noBody;
    }

    private void hydrateArticleById(final String id) {
        if (!HarpyBackend.isReady() || HarpyBackend.get().articles() == null) return;
        setStatus(HarpyI18n.t("articles.loading", "loading article..."), true);
        HarpyBackend.get().articles().fetchArticleById(id,
                new BackendTypes.Callback<BackendTypes.ArticleEntityItem>() {
                    @Override
                    public void onSuccess(final BackendTypes.ArticleEntityItem item) {
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                clearStatus();
                                if (item == null || dirty) return;
                                if (!safe(item.title).isEmpty()) {
                                    titleText = item.title;
                                    suppressTextWatch = true;
                                    if (titleEdit != null) titleEdit.setText(titleText);
                                    suppressTextWatch = false;
                                }
                                if (coverMediaId.isEmpty() && !safe(item.coverMediaId).isEmpty()) {
                                    coverMediaId = safe(item.coverMediaId);
                                }
                                if (coverMediaUrl.isEmpty() && !safe(item.coverMediaUrl).isEmpty()) {
                                    coverMediaUrl = safe(item.coverMediaUrl);
                                    renderCoverCard();
                                }
                                boolean hasRich = item.blocks != null && !item.blocks.isEmpty();
                                boolean hasPlain = item.blockTexts != null
                                        && !item.blockTexts.isEmpty();
                                if (hasRich || hasPlain) {
                                    populateBlocksFromEntity(item);
                                    if (blocks.isEmpty()) {
                                        blocks.add(new EditorBlock(TYPE_PARAGRAPH, ""));
                                    }
                                    renderBlocks(-1);
                                }
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error error) {
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (!destroyed) clearStatus();
                            }
                        });
                    }
                });
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), 0, dp(12), 0);

        closeView = HarpyIcons.create(activity, HarpyIcons.Icon.CLOSE, dp(20), theme.text);
        closeView.setPadding(dp(10), dp(10), dp(10), dp(10));
        closeView.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        HarpyA11y.button(closeView, HarpyI18n.t("common.close", "close"));
        closeView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptClose();
            }
        });
        header.addView(closeView, new LinearLayout.LayoutParams(dp(40), dp(40)));

        headerTitleView = new TextView(activity);
        updateHeaderTitle();
        headerTitleView.setTextSize(18 + theme.fontDelta);
        headerTitleView.setTypeface(Fonts.comfortaaLight(activity));
        headerTitleView.setTextColor(theme.text);
        headerTitleView.setGravity(Gravity.CENTER_VERTICAL);
        headerTitleView.setSingleLine(true);
        headerTitleView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
        tp.leftMargin = dp(4);
        tp.rightMargin = dp(6);
        header.addView(headerTitleView, tp);

        saveDraftBtn = HarpyButtons.outlined(activity, theme,
                HarpyI18n.t("articles.save_draft", "save"),
                theme.text, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        saveDraft(null);
                    }
                });
        saveDraftBtn.setTextSize(13 + theme.fontDelta);
        saveDraftBtn.setPadding(dp(12), dp(7), dp(12), dp(7));
        header.addView(saveDraftBtn, new LinearLayout.LayoutParams(-2, -2));

        publishBtn = HarpyButtons.elevated(activity, theme,
                HarpyI18n.t("articles.publish", "publish"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startPublishFlow();
                    }
                });
        publishBtn.setTextSize(13 + theme.fontDelta);
        publishBtn.setPadding(dp(14), dp(7), dp(14), dp(7));
        LinearLayout.LayoutParams pubLp = new LinearLayout.LayoutParams(-2, -2);
        pubLp.leftMargin = dp(8);
        header.addView(publishBtn, pubLp);

        return header;
    }

    private void updateHeaderTitle() {
        if (headerTitleView == null) return;
        headerTitleView.setText(articleId.isEmpty()
                ? HarpyI18n.t("articles.new_article", "new article")
                : HarpyI18n.t("articles.edit_article", "edit article"));
    }

    private View buildStatusRow() {
        statusRow = new LinearLayout(activity);
        statusRow.setOrientation(LinearLayout.HORIZONTAL);
        statusRow.setGravity(Gravity.CENTER_VERTICAL);
        statusRow.setPadding(dp(16), dp(4), dp(16), dp(6));

        statusSpinner = new HarpySpinner(activity, theme);
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(dp(14), dp(14));
        spLp.rightMargin = dp(8);
        statusRow.addView(statusSpinner, spLp);

        statusTextView = new TextView(activity);
        statusTextView.setTextSize(12 + theme.fontDelta);
        statusTextView.setTypeface(Fonts.openSans(activity, false));
        statusTextView.setTextColor(theme.subtext);
        statusRow.addView(statusTextView, new LinearLayout.LayoutParams(0, -2, 1f));

        statusRow.setVisibility(View.GONE);
        return statusRow;
    }

    private void setStatus(String message, boolean showSpinner) {
        if (statusRow == null) return;
        if (statusTextView != null) statusTextView.setText(message != null ? message : "");
        if (statusSpinner != null) {
            statusSpinner.setVisibility(showSpinner ? View.VISIBLE : View.GONE);
        }
        statusRow.setVisibility(View.VISIBLE);
    }

    private void clearStatus() {
        if (statusRow != null) statusRow.setVisibility(View.GONE);
    }

    private TextView sectionLabel(String text) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextSize(12 + theme.fontDelta);
        tv.setTypeface(Fonts.comfortaa(activity, true));
        tv.setTextColor(theme.subtext);
        tv.setAllCaps(false);
        return tv;
    }

    private void styleAddBlockButton() {
        if (addBlockBtn == null) return;
        addBlockBtn.setBackground(HarpyButtons.rippleSurface(activity, theme, Color.TRANSPARENT,
                HarpyTheme.withAlpha(theme.primary, 0x99), Math.max(1, dp(1)), 12,
                HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        if (addBlockIcon != null) HarpyIcons.setColor(addBlockIcon, theme.primary);
        if (addBlockText != null) {
            addBlockText.setTextColor(theme.primary);
            addBlockText.setTextSize(14 + theme.fontDelta);
        }
    }

    private void rebuildQuickAddRow() {
        if (quickAddRow == null) return;
        quickAddRow.removeAllViews();
        for (int i = 1; i < BLOCK_TYPES.length; i++) {
            final String type = BLOCK_TYPES[i];
            TextView pill = new TextView(activity);
            pill.setText("+ " + blockTypeLabel(type));
            pill.setTextSize(12 + theme.fontDelta);
            pill.setTypeface(Fonts.comfortaa(activity, false));
            pill.setTextColor(theme.subtext);
            pill.setPadding(dp(12), dp(6), dp(12), dp(6));
            pill.setBackground(HarpyButtons.rippleSurface(activity, theme, theme.card,
                    HarpyTheme.withAlpha(theme.divider, 0x44), Math.max(1, dp(1)), 14,
                    HarpyTheme.withAlpha(theme.secondary, 0x1A)));
            pill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    addBlock(type);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            if (i > 1) lp.leftMargin = dp(8);
            quickAddRow.addView(pill, lp);
        }
    }

    private void renderCoverCard() {
        if (coverContainer == null) return;
        coverContainer.removeAllViews();

        if (coverMediaUrl.isEmpty()) {
            LinearLayout empty = new LinearLayout(activity);
            empty.setOrientation(LinearLayout.HORIZONTAL);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(16), dp(28), dp(16), dp(28));
            empty.setBackground(HarpyButtons.rippleSurface(activity, theme, theme.card,
                    HarpyTheme.withAlpha(theme.divider, 0x77), Math.max(1, dp(1)), 12,
                    HarpyTheme.withAlpha(theme.secondary, 0x1A)));
            empty.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    pickCoverImage();
                }
            });

            ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.PHOTO, dp(22), theme.subtext);
            LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(dp(22), dp(22));
            iLp.rightMargin = dp(10);
            HarpyA11y.decorative(icon);
            empty.addView(icon, iLp);

            TextView label = new TextView(activity);
            label.setText(HarpyI18n.t("articles.add_cover", "add cover image"));
            label.setTextSize(14 + theme.fontDelta);
            label.setTypeface(Fonts.comfortaa(activity, false));
            label.setTextColor(theme.subtext);
            empty.addView(label, new LinearLayout.LayoutParams(-2, -2));

            coverContainer.addView(empty, new FrameLayout.LayoutParams(-1, -2));
            return;
        }

        FrameLayout frame = new FrameLayout(activity);
        GradientDrawable frameBg = new GradientDrawable();
        frameBg.setColor(theme.card);
        frameBg.setCornerRadius(dp(12));
        frameBg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x44));
        frame.setBackground(frameBg);
        frame.setClipToOutline(true);

        ImageView preview = new ImageView(activity);
        preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
        ImageLoader.load(coverMediaUrl, preview, theme);
        preview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!uploadingCover) pickCoverImage();
            }
        });
        frame.addView(preview, new FrameLayout.LayoutParams(-1, dp(180)));

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        actions.setPadding(dp(8), dp(8), dp(8), dp(8));

        LinearLayout changeBtn = buildOverlayPill(HarpyIcons.Icon.PHOTO,
                HarpyI18n.t("articles.change_cover", "change"), theme.text,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (!uploadingCover) pickCoverImage();
                    }
                });
        actions.addView(changeBtn, new LinearLayout.LayoutParams(-2, -2));

        LinearLayout removeBtn = buildOverlayPill(HarpyIcons.Icon.DELETE,
                HarpyI18n.t("articles.remove_cover", "remove"), theme.error,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (!uploadingCover) removeCoverImage();
                    }
                });
        LinearLayout.LayoutParams rmLp = new LinearLayout.LayoutParams(-2, -2);
        rmLp.leftMargin = dp(8);
        actions.addView(removeBtn, rmLp);

        FrameLayout.LayoutParams actionsLp = new FrameLayout.LayoutParams(-2, -2,
                Gravity.BOTTOM | Gravity.END);
        frame.addView(actions, actionsLp);

        if (uploadingCover) {
            LinearLayout overlay = new LinearLayout(activity);
            overlay.setOrientation(LinearLayout.HORIZONTAL);
            overlay.setGravity(Gravity.CENTER);
            overlay.setBackgroundColor(0x99000000);
            HarpySpinner spinner = new HarpySpinner(activity, theme.primary);
            LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(dp(20), dp(20));
            spLp.rightMargin = dp(8);
            overlay.addView(spinner, spLp);
            TextView tv = new TextView(activity);
            tv.setText(HarpyI18n.t("articles.uploading_cover", "uploading cover..."));
            tv.setTextSize(13 + theme.fontDelta);
            tv.setTypeface(Fonts.comfortaa(activity, false));
            tv.setTextColor(Color.WHITE);
            overlay.addView(tv, new LinearLayout.LayoutParams(-2, -2));
            frame.addView(overlay, new FrameLayout.LayoutParams(-1, dp(180)));
        }

        coverContainer.addView(frame, new FrameLayout.LayoutParams(-1, -2));
    }

    private LinearLayout buildOverlayPill(HarpyIcons.Icon icon, String label, int color,
                                          View.OnClickListener onClick) {
        LinearLayout pill = new LinearLayout(activity);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(dp(10), dp(6), dp(10), dp(6));
        pill.setBackground(HarpyButtons.rippleSurface(activity, theme,
                HarpyTheme.withAlpha(theme.solidCard1, 0xE6),
                HarpyTheme.withAlpha(theme.divider, 0x55), Math.max(1, dp(1)), 16,
                HarpyTheme.withAlpha(theme.secondary, 0x22)));
        ImageView iv = HarpyIcons.create(activity, icon, dp(14), color);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(14), dp(14));
        ilp.rightMargin = dp(5);
        HarpyA11y.decorative(iv);
        pill.addView(iv, ilp);
        TextView tv = new TextView(activity);
        tv.setText(label);
        tv.setTextSize(12 + theme.fontDelta);
        tv.setTypeface(Fonts.comfortaa(activity, false));
        tv.setTextColor(color);
        pill.addView(tv, new LinearLayout.LayoutParams(-2, -2));
        pill.setOnClickListener(onClick);
        return pill;
    }

    private void pickCoverImage() {
        if (busy || uploadingCover || destroyed) return;
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivityForResult(intent, REQUEST_PICK_COVER);
        } catch (Throwable ignored) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("articles.no_picker", "no image picker available"), false);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        handleActivityResult(requestCode, resultCode, data);
    }

    /** Handles REQUEST_PICK_COVER results and returns true if this page consumed the request. */
    boolean handleActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST_PICK_COVER) return false;
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
            return true;
        }
        final Uri uri = data.getData();
        uploadCoverFromUri(uri);
        return true;
    }

    private void uploadCoverFromUri(final Uri uri) {
        if (destroyed || uploadingCover) return;
        uploadingCover = true;
        updateActionButtons();
        setStatus(HarpyI18n.t("articles.uploading_cover", "uploading cover..."), true);

        IO_POOL.execute(new Runnable() {
            @Override
            public void run() {
                final String mime = resolveMimeType(uri);
                final File file = copyUriToTempFile(uri, mime);
                runOnUi(new Runnable() {
                    @Override
                    public void run() {
                        if (destroyed) return;
                        if (file == null) {
                            uploadingCover = false;
                            clearStatus();
                            updateActionButtons();
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t("articles.cover_read_failed",
                                            "failed to read cover image"), true);
                            return;
                        }
                        if (tempCoverFile != null && tempCoverFile != file) {
                            try {
                                tempCoverFile.delete();
                            } catch (Throwable ignored) {
                            }
                        }
                        tempCoverFile = file;
                        coverMediaUrl = "file://" + file.getAbsolutePath();
                        renderCoverCard();
                        performCoverUpload(file, mime);
                    }
                });
            }
        });
    }

    private void performCoverUpload(final File file, final String mime) {
        if (!HarpyBackend.isReady() || HarpyBackend.get().compose() == null) {
            uploadingCover = false;
            clearStatus();
            updateActionButtons();
            renderCoverCard();
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("common.load_failed", "something went wrong"), true);
            return;
        }

        HarpyBackend.get().compose().uploadMedia(file, mime, null, null, null,
                new BackendTypes.Callback<BackendTypes.MediaUploadResult>() {
                    @Override
                    public void onSuccess(final BackendTypes.MediaUploadResult result) {
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                String mediaId = result != null ? safe(result.mediaId) : "";
                                if (mediaId.isEmpty()) {
                                    uploadingCover = false;
                                    clearStatus();
                                    updateActionButtons();
                                    renderCoverCard();
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("articles.cover_upload_failed",
                                                    "cover upload failed"), true);
                                    return;
                                }
                                coverMediaId = mediaId;
                                dirty = true;
                                if (!articleId.isEmpty()) {
                                    syncCoverMediaToServer(mediaId, true);
                                } else {
                                    uploadingCover = false;
                                    clearStatus();
                                    updateActionButtons();
                                    renderCoverCard();
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("articles.cover_uploaded",
                                                    "cover image ready"), false);
                                }
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error error) {
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                uploadingCover = false;
                                clearStatus();
                                updateActionButtons();
                                renderCoverCard();
                                String msg = error != null && !safe(error.message).isEmpty()
                                        ? error.message
                                        : HarpyI18n.t("articles.cover_upload_failed",
                                                "cover upload failed");
                                HarpyToast.show(activity, theme, msg, true);
                            }
                        });
                    }
                });
    }

    private void syncCoverMediaToServer(final String mediaId, final boolean uploaded) {
        if (!HarpyBackend.isReady() || HarpyBackend.get().articles() == null
                || articleId.isEmpty()) {
            uploadingCover = false;
            clearStatus();
            updateActionButtons();
            renderCoverCard();
            return;
        }
        HarpyBackend.get().articles().updateCoverMedia(articleId, mediaId,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean result) {
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                uploadingCover = false;
                                clearStatus();
                                updateActionButtons();
                                if (destroyed) return;
                                anyChanged = true;
                                renderCoverCard();
                                HarpyToast.show(activity, theme,
                                        uploaded
                                                ? HarpyI18n.t("articles.cover_updated",
                                                        "cover image updated")
                                                : HarpyI18n.t("articles.cover_removed",
                                                        "cover image removed"),
                                        false);
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error error) {
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                uploadingCover = false;
                                clearStatus();
                                updateActionButtons();
                                if (destroyed) return;
                                renderCoverCard();
                                String msg = error != null && !safe(error.message).isEmpty()
                                        ? error.message
                                        : HarpyI18n.t("articles.cover_update_failed",
                                                "failed to update cover image");
                                HarpyToast.show(activity, theme, msg, true);
                            }
                        });
                    }
                });
    }

    private void removeCoverImage() {
        coverMediaId = "";
        coverMediaUrl = "";
        dirty = true;
        renderCoverCard();
        if (!articleId.isEmpty()) {
            uploadingCover = true;
            updateActionButtons();
            setStatus(HarpyI18n.t("articles.removing_cover", "removing cover..."), true);
            syncCoverMediaToServer("", false);
        }
    }

    private String resolveMimeType(Uri uri) {
        try {
            String mime = activity.getContentResolver().getType(uri);
            if (mime != null && mime.startsWith("image/")) return mime;
        } catch (Throwable ignored) {
        }
        return "image/jpeg";
    }

    private File copyUriToTempFile(Uri uri, String mime) {
        InputStream in = null;
        FileOutputStream out = null;
        try {
            in = activity.getContentResolver().openInputStream(uri);
            if (in == null) return null;
            String ext = ".jpg";
            if ("image/png".equalsIgnoreCase(mime)) ext = ".png";
            else if ("image/webp".equalsIgnoreCase(mime)) ext = ".webp";
            else if ("image/gif".equalsIgnoreCase(mime)) ext = ".gif";
            File file = File.createTempFile("harpy_article_cover_", ext, activity.getCacheDir());
            out = new FileOutputStream(file);
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            out.flush();
            return file;
        } catch (Throwable ignored) {
            return null;
        } finally {
            try {
                if (in != null) in.close();
            } catch (Throwable ignored) {
            }
            try {
                if (out != null) out.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private void renderBlocks(final int focusIndex) {
        if (blocksContainer == null) return;
        suppressTextWatch = true;
        blocksContainer.removeAllViews();

        if (blockCountView != null) {
            int n = blocks.size();
            blockCountView.setText(n == 1
                    ? HarpyI18n.t("articles.single_block", "1 block")
                    : HarpyI18n.tf("articles.block_count", "%d blocks", n));
        }

        EditText toFocus = null;
        for (int i = 0; i < blocks.size(); i++) {
            final int index = i;
            final EditorBlock block = blocks.get(i);
            View[] holder = new View[1];
            View card = buildBlockCard(index, block, holder);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.bottomMargin = dp(10);
            blocksContainer.addView(card, lp);
            if (index == focusIndex && holder[0] instanceof EditText) {
                toFocus = (EditText) holder[0];
            }
        }
        suppressTextWatch = false;

        if (toFocus != null) {
            final EditText target = toFocus;
            target.post(new Runnable() {
                @Override
                public void run() {
                    target.requestFocus();
                    target.setSelection(target.getText().length());
                }
            });
        }
    }

    private View buildBlockCard(final int index, final EditorBlock block, View[] editorOut) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x3A));
        card.setBackground(bg);
        card.setPadding(dp(10), dp(8), dp(8), dp(10));

        // Toolbar: block type selector pills + reorder/delete actions.
        LinearLayout toolbar = new LinearLayout(activity);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);

        HorizontalScrollView pillScroll = new HorizontalScrollView(activity);
        pillScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout pills = new LinearLayout(activity);
        pills.setOrientation(LinearLayout.HORIZONTAL);
        pills.setGravity(Gravity.CENTER_VERTICAL);
        for (int t = 0; t < BLOCK_TYPES.length; t++) {
            final String type = BLOCK_TYPES[t];
            boolean selected = type.equals(block.type);
            TextView pill = new TextView(activity);
            pill.setText(blockTypeLabel(type));
            pill.setTextSize(11 + theme.fontDelta);
            pill.setTypeface(Fonts.comfortaa(activity, selected));
            pill.setTextColor(selected ? theme.primary : theme.subtext);
            pill.setPadding(dp(9), dp(4), dp(9), dp(4));
            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setCornerRadius(dp(10));
            if (selected) {
                pillBg.setColor(HarpyTheme.withAlpha(theme.primary, 0x24));
                pillBg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.primary, 0x66));
            } else {
                pillBg.setColor(Color.TRANSPARENT);
                pillBg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x33));
            }
            pill.setBackground(pillBg);
            pill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!type.equals(block.type)) {
                        block.type = type;
                        dirty = true;
                        renderBlocks(index);
                    }
                }
            });
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(-2, -2);
            if (t > 0) pLp.leftMargin = dp(5);
            pills.addView(pill, pLp);
        }
        pillScroll.addView(pills, new HorizontalScrollView.LayoutParams(-2, -2));
        toolbar.addView(pillScroll, new LinearLayout.LayoutParams(0, -2, 1f));

        boolean canMoveUp = index > 0;
        ImageView upBtn = HarpyIcons.create(activity, HarpyIcons.Icon.ARROW_UP, dp(15),
                canMoveUp ? theme.subtext : HarpyTheme.withAlpha(theme.subtext, 0x44));
        upBtn.setPadding(dp(7), dp(7), dp(7), dp(7));
        upBtn.setBackground(HarpyButtons.transparentRipple(activity, theme, 15));
        upBtn.setEnabled(canMoveUp);
        HarpyA11y.button(upBtn, HarpyI18n.t("articles.move_up", "move block up"));
        upBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                moveBlock(index, -1);
            }
        });
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(dp(30), dp(30));
        actLp.leftMargin = dp(4);
        toolbar.addView(upBtn, actLp);

        boolean canMoveDown = index < blocks.size() - 1;
        ImageView downBtn = HarpyIcons.create(activity, HarpyIcons.Icon.CHEVRON_DOWN, dp(15),
                canMoveDown ? theme.subtext : HarpyTheme.withAlpha(theme.subtext, 0x44));
        downBtn.setPadding(dp(7), dp(7), dp(7), dp(7));
        downBtn.setBackground(HarpyButtons.transparentRipple(activity, theme, 15));
        downBtn.setEnabled(canMoveDown);
        HarpyA11y.button(downBtn, HarpyI18n.t("articles.move_down", "move block down"));
        downBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                moveBlock(index, 1);
            }
        });
        toolbar.addView(downBtn, new LinearLayout.LayoutParams(dp(30), dp(30)));

        ImageView delBtn = HarpyIcons.create(activity, HarpyIcons.Icon.DELETE, dp(15),
                HarpyTheme.withAlpha(theme.error, 0xCC));
        delBtn.setPadding(dp(7), dp(7), dp(7), dp(7));
        delBtn.setBackground(HarpyButtons.transparentRipple(activity, theme, 15));
        HarpyA11y.button(delBtn, HarpyI18n.t("articles.delete_block", "delete block"));
        delBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteBlock(index);
            }
        });
        toolbar.addView(delBtn, new LinearLayout.LayoutParams(dp(30), dp(30)));

        card.addView(toolbar, new LinearLayout.LayoutParams(-1, -2));

        // Block body editor styled according to type.
        final FormattingEditText edit = new FormattingEditText(activity);
        final List<Object> appliedSpans = new ArrayList<Object>();

        // Inline formatting toolbar chips: B, I, S, Link.
        LinearLayout formatRow = new LinearLayout(activity);
        formatRow.setOrientation(LinearLayout.HORIZONTAL);
        formatRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams frLp = new LinearLayout.LayoutParams(-1, -2);
        frLp.topMargin = dp(6);

        final TextView boldChip = buildFormatChip("B", Typeface.BOLD, false);
        final TextView italicChip = buildFormatChip("I", Typeface.ITALIC, false);
        final TextView strikeChip = buildFormatChip("S", Typeface.NORMAL, true);
        final TextView linkChip = buildFormatChip(
                HarpyI18n.t("articles.format_link", "Link"), Typeface.NORMAL, false);

        final Runnable refreshChips = new Runnable() {
            @Override
            public void run() {
                int s = Math.max(0, edit.getSelectionStart());
                int e = Math.max(0, edit.getSelectionEnd());
                int start = Math.min(s, e);
                int end = Math.max(s, e);
                boolean hasSel = end > start;
                styleFormatChip(boldChip,
                        hasSel && isStyleCovered(block.inlineStyles, start, end, STYLE_BOLD));
                styleFormatChip(italicChip,
                        hasSel && isStyleCovered(block.inlineStyles, start, end, STYLE_ITALIC));
                styleFormatChip(strikeChip,
                        hasSel && isStyleCovered(
                                block.inlineStyles, start, end, STYLE_STRIKETHROUGH));
                styleFormatChip(linkChip,
                        hasSel && findOverlappingLink(block.links, start, end) != null);
            }
        };

        boldChip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onToggleInlineStyle(edit, block, appliedSpans, STYLE_BOLD, refreshChips);
            }
        });
        italicChip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onToggleInlineStyle(edit, block, appliedSpans, STYLE_ITALIC, refreshChips);
            }
        });
        strikeChip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onToggleInlineStyle(edit, block, appliedSpans, STYLE_STRIKETHROUGH, refreshChips);
            }
        });
        linkChip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onPromptLink(edit, block, appliedSpans, refreshChips);
            }
        });

        HarpyA11y.button(boldChip, HarpyI18n.t("articles.format_bold", "bold"));
        HarpyA11y.button(italicChip, HarpyI18n.t("articles.format_italic", "italic"));
        HarpyA11y.button(strikeChip, HarpyI18n.t("articles.format_strike", "strikethrough"));
        HarpyA11y.button(linkChip, HarpyI18n.t("articles.format_link", "Link"));

        formatRow.addView(boldChip, new LinearLayout.LayoutParams(-2, -2));
        LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(-2, -2);
        fLp.leftMargin = dp(5);
        formatRow.addView(italicChip, fLp);
        LinearLayout.LayoutParams fLp2 = new LinearLayout.LayoutParams(-2, -2);
        fLp2.leftMargin = dp(5);
        formatRow.addView(strikeChip, fLp2);
        LinearLayout.LayoutParams fLp3 = new LinearLayout.LayoutParams(-2, -2);
        fLp3.leftMargin = dp(5);
        formatRow.addView(linkChip, fLp3);
        card.addView(formatRow, frLp);

        LinearLayout editorRow = new LinearLayout(activity);
        editorRow.setOrientation(LinearLayout.HORIZONTAL);
        editorRow.setGravity(Gravity.TOP);
        LinearLayout.LayoutParams erLp = new LinearLayout.LayoutParams(-1, -2);
        erLp.topMargin = dp(6);

        if (TYPE_QUOTE.equals(block.type)) {
            View bar = new View(activity);
            GradientDrawable barBg = new GradientDrawable();
            barBg.setColor(theme.primary);
            barBg.setCornerRadius(dp(2));
            bar.setBackground(barBg);
            LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(3), -1);
            bLp.leftMargin = dp(4);
            bLp.rightMargin = dp(10);
            bLp.topMargin = dp(4);
            bLp.bottomMargin = dp(4);
            editorRow.addView(bar, bLp);
        } else if (TYPE_BULLET.equals(block.type)) {
            TextView bullet = new TextView(activity);
            bullet.setText("\u2022");
            bullet.setTextSize(18 + theme.fontDelta);
            bullet.setTypeface(Fonts.openSans(activity, true));
            bullet.setTextColor(theme.primary);
            LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(-2, -2);
            bLp.leftMargin = dp(4);
            bLp.rightMargin = dp(8);
            bLp.topMargin = dp(1);
            editorRow.addView(bullet, bLp);
        }

        edit.setBackground(null);
        edit.setPadding(dp(2), dp(4), dp(4), dp(4));
        edit.setTextColor(theme.text);
        edit.setLinkTextColor(theme.primary);
        edit.setHintTextColor(HarpyTheme.withAlpha(theme.subtext, 0x99));
        edit.setHighlightColor(HarpyTheme.withAlpha(theme.primary, 0x44));
        edit.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        edit.setGravity(Gravity.TOP | Gravity.START);
        edit.setMinLines(TYPE_H1.equals(block.type) || TYPE_H2.equals(block.type) ? 1 : 2);
        edit.setLineSpacing(0f, 1.24f);

        if (TYPE_H1.equals(block.type)) {
            edit.setTypeface(Fonts.comfortaa(activity, true));
            edit.setTextSize(19 + theme.fontDelta);
            edit.setHint(HarpyI18n.t("articles.hint_h1", "heading 1..."));
        } else if (TYPE_H2.equals(block.type)) {
            edit.setTypeface(Fonts.comfortaa(activity, true));
            edit.setTextSize(16 + theme.fontDelta);
            edit.setHint(HarpyI18n.t("articles.hint_h2", "heading 2..."));
        } else if (TYPE_QUOTE.equals(block.type)) {
            Typeface base = Fonts.openSans(activity, false);
            edit.setTypeface(Typeface.create(base, Typeface.ITALIC));
            edit.setTextSize(15 + theme.fontDelta);
            edit.setTextColor(HarpyTheme.withAlpha(theme.text, 0xE6));
            edit.setHint(HarpyI18n.t("articles.hint_quote", "quoted text..."));
        } else if (TYPE_BULLET.equals(block.type)) {
            edit.setTypeface(Fonts.openSans(activity, false));
            edit.setTextSize(15 + theme.fontDelta);
            edit.setHint(HarpyI18n.t("articles.hint_bullet", "list item..."));
        } else {
            edit.setTypeface(Fonts.openSans(activity, false));
            edit.setTextSize(15 + theme.fontDelta);
            edit.setHint(HarpyI18n.t("articles.hint_paragraph", "write paragraph..."));
        }

        SpannableStringBuilder initial = new SpannableStringBuilder(block.text);
        applyBlockSpans(initial, block, appliedSpans);
        edit.setText(initial);
        styleFormatChip(boldChip, false);
        styleFormatChip(italicChip, false);
        styleFormatChip(strikeChip, false);
        styleFormatChip(linkChip, false);
        edit.setSelectionChangeListener(new SelectionChangeListener() {
            @Override
            public void onSelectionChanged(int selStart, int selEnd) {
                refreshChips.run();
            }
        });
        edit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (suppressTextWatch) return;
                block.text = s != null ? s.toString() : "";
                adjustBlockFormattingForEdit(block, start, before, count, block.text.length());
                dirty = true;
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        editorOut[0] = edit;
        editorRow.addView(edit, new LinearLayout.LayoutParams(0, -2, 1f));
        card.addView(editorRow, erLp);
        return card;
    }

    private TextView buildFormatChip(String label, int typefaceStyle, boolean strikethrough) {
        TextView chip = new TextView(activity);
        chip.setText(label);
        chip.setTextSize(11 + theme.fontDelta);
        Typeface base = Fonts.openSans(activity, (typefaceStyle & Typeface.BOLD) != 0);
        chip.setTypeface(typefaceStyle != Typeface.NORMAL
                ? Typeface.create(base, typefaceStyle) : base);
        if (strikethrough) {
            chip.setPaintFlags(chip.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
        }
        chip.setGravity(Gravity.CENTER);
        chip.setMinWidth(dp(28));
        chip.setPadding(dp(8), dp(3), dp(8), dp(3));
        styleFormatChip(chip, false);
        return chip;
    }

    private void styleFormatChip(TextView chip, boolean active) {
        if (chip == null) return;
        chip.setTextColor(active ? theme.primary : theme.subtext);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(8));
        if (active) {
            bg.setColor(HarpyTheme.withAlpha(theme.primary, 0x24));
            bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.primary, 0x77));
        } else {
            bg.setColor(Color.TRANSPARENT);
            bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x3A));
        }
        chip.setBackground(bg);
    }

    private void onToggleInlineStyle(EditText edit, EditorBlock block, List<Object> appliedSpans,
                                     String style, Runnable refreshChips) {
        int rawStart = edit.getSelectionStart();
        int rawEnd = edit.getSelectionEnd();
        if (rawStart < 0 || rawEnd < 0 || rawStart == rawEnd) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("articles.format_select_text", "select text to format"), false);
            return;
        }
        int len = edit.getText() != null ? edit.getText().length() : 0;
        int start = Math.max(0, Math.min(Math.min(rawStart, rawEnd), len));
        int end = Math.max(0, Math.min(Math.max(rawStart, rawEnd), len));
        if (end <= start) return;

        toggleInlineStyle(block, start, end, style);
        if (edit.getText() instanceof Spannable) {
            applyBlockSpans((Spannable) edit.getText(), block, appliedSpans);
        }
        edit.setSelection(start, end);
        dirty = true;
        refreshChips.run();
    }

    private void onPromptLink(final EditText edit, final EditorBlock block,
                              final List<Object> appliedSpans, final Runnable refreshChips) {
        int rawStart = edit.getSelectionStart();
        int rawEnd = edit.getSelectionEnd();
        if (rawStart < 0 || rawEnd < 0 || rawStart == rawEnd) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("articles.format_select_text", "select text to format"), false);
            return;
        }
        int len = edit.getText() != null ? edit.getText().length() : 0;
        final int start = Math.max(0, Math.min(Math.min(rawStart, rawEnd), len));
        final int end = Math.max(0, Math.min(Math.max(rawStart, rawEnd), len));
        if (end <= start) return;

        final BackendTypes.ArticleLinkRange existing =
                findOverlappingLink(block.links, start, end);

        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);

        final EditText urlInput = new EditText(activity);
        urlInput.setSingleLine(true);
        urlInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        urlInput.setHint(HarpyI18n.t("articles.link_hint", "https://example.com"));
        urlInput.setTextSize(14 + theme.fontDelta);
        urlInput.setTypeface(Fonts.openSans(activity, false));
        HarpyInputs.styleField(activity, urlInput, theme, 12, false);
        if (existing != null && !safe(existing.url).isEmpty()) {
            urlInput.setText(existing.url);
            urlInput.setSelection(existing.url.length());
        }
        form.addView(urlInput, new LinearLayout.LayoutParams(-1, -2));

        final HarpyDialog[] dialogHolder = new HarpyDialog[1];
        if (existing != null) {
            TextView removeBtn = HarpyButtons.outlined(activity, theme,
                    HarpyI18n.t("articles.link_remove", "remove link"),
                    theme.error, new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            removeLinkRange(block.links, start, end);
                            if (edit.getText() instanceof Spannable) {
                                applyBlockSpans((Spannable) edit.getText(), block, appliedSpans);
                            }
                            dirty = true;
                            refreshChips.run();
                            if (dialogHolder[0] != null) dialogHolder[0].dismiss();
                        }
                    });
            removeBtn.setTextSize(13 + theme.fontDelta);
            removeBtn.setPadding(dp(12), dp(6), dp(12), dp(6));
            LinearLayout.LayoutParams rmLp = new LinearLayout.LayoutParams(-2, -2);
            rmLp.topMargin = dp(10);
            form.addView(removeBtn, rmLp);
        }

        dialogHolder[0] = new HarpyDialog.Builder(activity, theme)
                .title(existing != null
                        ? HarpyI18n.t("articles.link_edit_title", "edit link")
                        : HarpyI18n.t("articles.link_dialog_title", "add link"))
                .view(form)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.save", "save"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                String rawUrl = urlInput.getText() != null
                                        ? urlInput.getText().toString().trim() : "";
                                if (rawUrl.isEmpty()) {
                                    removeLinkRange(block.links, start, end);
                                } else {
                                    String finalUrl = rawUrl;
                                    if (!finalUrl.startsWith("http://")
                                            && !finalUrl.startsWith("https://")) {
                                        finalUrl = "https://" + finalUrl;
                                    }
                                    removeLinkRange(block.links, start, end);
                                    block.links.add(new BackendTypes.ArticleLinkRange(
                                            start, end - start, finalUrl));
                                    sortLinkRanges(block.links);
                                }
                                if (edit.getText() instanceof Spannable) {
                                    applyBlockSpans(
                                            (Spannable) edit.getText(), block, appliedSpans);
                                }
                                dirty = true;
                                refreshChips.run();
                            }
                        })
                .tag("f4t_article_link_dialog")
                .show();
    }

    private void applyBlockSpans(Spannable spannable, EditorBlock block,
                                 List<Object> appliedSpans) {
        if (spannable == null || block == null) return;
        for (int i = 0; i < appliedSpans.size(); i++) {
            spannable.removeSpan(appliedSpans.get(i));
        }
        appliedSpans.clear();
        int textLen = spannable.length();
        for (int i = 0; i < block.inlineStyles.size(); i++) {
            BackendTypes.ArticleInlineStyleRange r = block.inlineStyles.get(i);
            if (r == null || r.length <= 0 || r.offset >= textLen) continue;
            int start = Math.max(0, r.offset);
            int end = Math.min(textLen, r.offset + r.length);
            if (end <= start) continue;
            Object span = null;
            if (STYLE_BOLD.equals(r.style)) {
                span = new StyleSpan(Typeface.BOLD);
            } else if (STYLE_ITALIC.equals(r.style)) {
                span = new StyleSpan(Typeface.ITALIC);
            } else if (STYLE_STRIKETHROUGH.equals(r.style)) {
                span = new StrikethroughSpan();
            }
            if (span != null) {
                spannable.setSpan(span, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                appliedSpans.add(span);
            }
        }
        for (int i = 0; i < block.links.size(); i++) {
            BackendTypes.ArticleLinkRange l = block.links.get(i);
            if (l == null || l.length <= 0 || l.offset >= textLen || safe(l.url).isEmpty()) {
                continue;
            }
            int start = Math.max(0, l.offset);
            int end = Math.min(textLen, l.offset + l.length);
            if (end <= start) continue;
            URLSpan urlSpan = new URLSpan(l.url);
            spannable.setSpan(urlSpan, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            appliedSpans.add(urlSpan);
        }
    }

    private static boolean isStyleCovered(List<BackendTypes.ArticleInlineStyleRange> ranges,
                                          int start, int end, String style) {
        if (end <= start) return false;
        List<int[]> matching = new ArrayList<int[]>();
        for (int i = 0; i < ranges.size(); i++) {
            BackendTypes.ArticleInlineStyleRange r = ranges.get(i);
            if (r != null && style.equals(r.style) && r.length > 0) {
                matching.add(new int[]{r.offset, r.offset + r.length});
            }
        }
        Collections.sort(matching, new Comparator<int[]>() {
            @Override
            public int compare(int[] a, int[] b) {
                return a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(a[1], b[1]);
            }
        });
        int cursor = start;
        for (int i = 0; i < matching.size(); i++) {
            int[] seg = matching.get(i);
            if (seg[1] <= cursor) continue;
            if (seg[0] > cursor) return false;
            cursor = seg[1];
            if (cursor >= end) return true;
        }
        return false;
    }

    private static void toggleInlineStyle(EditorBlock block, int start, int end, String style) {
        boolean remove = isStyleCovered(block.inlineStyles, start, end, style);
        List<BackendTypes.ArticleInlineStyleRange> next =
                new ArrayList<BackendTypes.ArticleInlineStyleRange>();
        List<int[]> sameStyle = new ArrayList<int[]>();
        for (int i = 0; i < block.inlineStyles.size(); i++) {
            BackendTypes.ArticleInlineStyleRange r = block.inlineStyles.get(i);
            if (r == null || r.length <= 0 || r.style.isEmpty()) continue;
            if (!style.equals(r.style)) {
                next.add(r);
                continue;
            }
            int rStart = r.offset;
            int rEnd = r.offset + r.length;
            if (remove) {
                if (rEnd <= start || rStart >= end) {
                    sameStyle.add(new int[]{rStart, rEnd});
                } else {
                    if (rStart < start) sameStyle.add(new int[]{rStart, start});
                    if (rEnd > end) sameStyle.add(new int[]{end, rEnd});
                }
            } else {
                sameStyle.add(new int[]{rStart, rEnd});
            }
        }
        if (!remove) {
            sameStyle.add(new int[]{start, end});
        }
        Collections.sort(sameStyle, new Comparator<int[]>() {
            @Override
            public int compare(int[] a, int[] b) {
                return a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(a[1], b[1]);
            }
        });
        List<int[]> merged = new ArrayList<int[]>();
        for (int i = 0; i < sameStyle.size(); i++) {
            int[] seg = sameStyle.get(i);
            if (seg[1] <= seg[0]) continue;
            if (merged.isEmpty()) {
                merged.add(new int[]{seg[0], seg[1]});
            } else {
                int[] last = merged.get(merged.size() - 1);
                if (seg[0] <= last[1]) {
                    last[1] = Math.max(last[1], seg[1]);
                } else {
                    merged.add(new int[]{seg[0], seg[1]});
                }
            }
        }
        for (int i = 0; i < merged.size(); i++) {
            int[] seg = merged.get(i);
            next.add(new BackendTypes.ArticleInlineStyleRange(seg[0], seg[1] - seg[0], style));
        }
        block.inlineStyles.clear();
        block.inlineStyles.addAll(next);
    }

    private static BackendTypes.ArticleLinkRange findOverlappingLink(
            List<BackendTypes.ArticleLinkRange> links, int start, int end) {
        for (int i = 0; i < links.size(); i++) {
            BackendTypes.ArticleLinkRange l = links.get(i);
            if (l == null || l.length <= 0) continue;
            int lStart = l.offset;
            int lEnd = l.offset + l.length;
            if (lStart < end && lEnd > start) {
                return l;
            }
        }
        return null;
    }

    private static void removeLinkRange(List<BackendTypes.ArticleLinkRange> links,
                                        int start, int end) {
        List<BackendTypes.ArticleLinkRange> next = new ArrayList<BackendTypes.ArticleLinkRange>();
        for (int i = 0; i < links.size(); i++) {
            BackendTypes.ArticleLinkRange l = links.get(i);
            if (l == null || l.length <= 0) continue;
            int lStart = l.offset;
            int lEnd = l.offset + l.length;
            if (lEnd <= start || lStart >= end) {
                next.add(l);
            } else {
                if (lStart < start) {
                    next.add(new BackendTypes.ArticleLinkRange(lStart, start - lStart, l.url));
                }
                if (lEnd > end) {
                    next.add(new BackendTypes.ArticleLinkRange(end, lEnd - end, l.url));
                }
            }
        }
        links.clear();
        links.addAll(next);
        sortLinkRanges(links);
    }

    private static void sortLinkRanges(List<BackendTypes.ArticleLinkRange> links) {
        Collections.sort(links, new Comparator<BackendTypes.ArticleLinkRange>() {
            @Override
            public int compare(BackendTypes.ArticleLinkRange a, BackendTypes.ArticleLinkRange b) {
                return Integer.compare(a.offset, b.offset);
            }
        });
    }

    private static int[] adjustRange(int rStart, int rEnd, int editStart,
                                     int before, int count, int maxLen) {
        int editEnd = editStart + before;
        int delta = count - before;
        int newStart;
        int newLen;
        if (rEnd <= editStart) {
            newStart = rStart;
            newLen = rEnd - rStart;
        } else if (rStart >= editEnd) {
            newStart = rStart + delta;
            newLen = rEnd - rStart;
        } else if (editStart <= rStart && editEnd >= rEnd) {
            return null;
        } else if (rStart < editStart && rEnd > editEnd) {
            newStart = rStart;
            newLen = (rEnd - rStart) + delta;
        } else if (rStart < editStart) {
            newStart = rStart;
            newLen = editStart - rStart;
        } else {
            newStart = editStart + count;
            newLen = rEnd - editEnd;
        }
        newStart = Math.max(0, Math.min(newStart, maxLen));
        newLen = Math.min(newLen, maxLen - newStart);
        if (newLen <= 0) return null;
        return new int[]{newStart, newLen};
    }

    private static void adjustBlockFormattingForEdit(EditorBlock block, int editStart,
                                                     int before, int count, int maxLen) {
        if (!block.inlineStyles.isEmpty()) {
            List<BackendTypes.ArticleInlineStyleRange> nextStyles =
                    new ArrayList<BackendTypes.ArticleInlineStyleRange>(block.inlineStyles.size());
            for (int i = 0; i < block.inlineStyles.size(); i++) {
                BackendTypes.ArticleInlineStyleRange r = block.inlineStyles.get(i);
                if (r == null || r.length <= 0) continue;
                int[] adj = adjustRange(r.offset, r.offset + r.length,
                        editStart, before, count, maxLen);
                if (adj != null) {
                    nextStyles.add(new BackendTypes.ArticleInlineStyleRange(
                            adj[0], adj[1], r.style));
                }
            }
            block.inlineStyles.clear();
            block.inlineStyles.addAll(nextStyles);
        }
        if (!block.links.isEmpty()) {
            List<BackendTypes.ArticleLinkRange> nextLinks =
                    new ArrayList<BackendTypes.ArticleLinkRange>(block.links.size());
            for (int i = 0; i < block.links.size(); i++) {
                BackendTypes.ArticleLinkRange l = block.links.get(i);
                if (l == null || l.length <= 0) continue;
                int[] adj = adjustRange(l.offset, l.offset + l.length,
                        editStart, before, count, maxLen);
                if (adj != null) {
                    nextLinks.add(new BackendTypes.ArticleLinkRange(adj[0], adj[1], l.url));
                }
            }
            block.links.clear();
            block.links.addAll(nextLinks);
        }
    }

    private void addBlock(String type) {
        blocks.add(new EditorBlock(type, ""));
        dirty = true;
        final int newIdx = blocks.size() - 1;
        renderBlocks(newIdx);
        if (scrollView != null) {
            scrollView.post(new Runnable() {
                @Override
                public void run() {
                    scrollView.fullScroll(View.FOCUS_DOWN);
                }
            });
        }
    }

    private void moveBlock(int index, int delta) {
        int target = index + delta;
        if (index < 0 || index >= blocks.size() || target < 0 || target >= blocks.size()) return;
        EditorBlock moving = blocks.remove(index);
        blocks.add(target, moving);
        dirty = true;
        renderBlocks(target);
    }

    private void deleteBlock(int index) {
        if (index < 0 || index >= blocks.size()) return;
        if (blocks.size() == 1) {
            EditorBlock first = blocks.get(0);
            first.key = "";
            first.text = "";
            first.type = TYPE_PARAGRAPH;
            first.inlineStyles.clear();
            first.links.clear();
        } else {
            blocks.remove(index);
        }
        dirty = true;
        renderBlocks(Math.min(index, blocks.size() - 1));
    }

    private boolean hasAnyBodyText() {
        for (int i = 0; i < blocks.size(); i++) {
            if (!safe(blocks.get(i).text).isEmpty()) return true;
        }
        return false;
    }

    private List<String> collectBlockTypes() {
        List<String> out = new ArrayList<String>(blocks.size());
        for (int i = 0; i < blocks.size(); i++) {
            out.add(normalizeBlockType(blocks.get(i).type));
        }
        return out;
    }

    private List<String> collectBlockTexts() {
        List<String> out = new ArrayList<String>(blocks.size());
        for (int i = 0; i < blocks.size(); i++) {
            out.add(blocks.get(i).text != null ? blocks.get(i).text : "");
        }
        return out;
    }

    private boolean hasAnyRichFormatting() {
        for (int i = 0; i < blocks.size(); i++) {
            EditorBlock b = blocks.get(i);
            if (!b.inlineStyles.isEmpty() || !b.links.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private List<BackendTypes.ArticleBlock> collectRichBlocks() {
        List<BackendTypes.ArticleBlock> out =
                new ArrayList<BackendTypes.ArticleBlock>(blocks.size());
        for (int i = 0; i < blocks.size(); i++) {
            EditorBlock src = blocks.get(i);
            BackendTypes.ArticleBlock dst = new BackendTypes.ArticleBlock(
                    normalizeBlockType(src.type), src.text != null ? src.text : "");
            dst.key = src.key != null ? src.key : "";
            int textLen = dst.text.length();
            for (int j = 0; j < src.inlineStyles.size(); j++) {
                BackendTypes.ArticleInlineStyleRange r = src.inlineStyles.get(j);
                if (r == null || r.length <= 0 || r.offset >= textLen) continue;
                int len = Math.min(r.length, textLen - r.offset);
                if (len > 0) {
                    dst.inlineStyles.add(new BackendTypes.ArticleInlineStyleRange(
                            r.offset, len, r.style));
                }
            }
            for (int j = 0; j < src.links.size(); j++) {
                BackendTypes.ArticleLinkRange l = src.links.get(j);
                if (l == null || l.length <= 0 || l.offset >= textLen
                        || safe(l.url).isEmpty()) {
                    continue;
                }
                int len = Math.min(l.length, textLen - l.offset);
                if (len > 0) {
                    dst.links.add(new BackendTypes.ArticleLinkRange(l.offset, len, l.url));
                }
            }
            out.add(dst);
        }
        return out;
    }

    private void saveDraft(final Runnable onSaved) {
        if (destroyed || busy || uploadingCover) return;
        hideKeyboard();
        final String trimmedTitle = safe(titleText);
        if (trimmedTitle.isEmpty() && !hasAnyBodyText()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("articles.empty_draft_warning",
                            "add a title or content before saving"), false);
            return;
        }
        if (!HarpyBackend.isReady() || HarpyBackend.get().articles() == null) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("common.load_failed", "something went wrong"), true);
            return;
        }

        final boolean useRich = hasAnyRichFormatting();
        final List<String> blockTypes = collectBlockTypes();
        final List<String> blockTexts = collectBlockTexts();
        final List<BackendTypes.ArticleBlock> richBlocks = useRich ? collectRichBlocks() : null;
        busy = true;
        updateActionButtons();
        setStatus(HarpyI18n.t("articles.saving", "saving draft..."), true);

        if (articleId.isEmpty()) {
            BackendTypes.Callback<BackendTypes.ArticleEntityItem> createCb =
                    new BackendTypes.Callback<BackendTypes.ArticleEntityItem>() {
                        @Override
                        public void onSuccess(final BackendTypes.ArticleEntityItem item) {
                            runOnUi(new Runnable() {
                                @Override
                                public void run() {
                                    busy = false;
                                    clearStatus();
                                    updateActionButtons();
                                    if (destroyed) return;
                                    if (item != null && !safe(item.restId).isEmpty()) {
                                        articleId = safe(item.restId);
                                        updateHeaderTitle();
                                    }
                                    dirty = false;
                                    anyChanged = true;
                                    if (onSaved != null) {
                                        onSaved.run();
                                    } else {
                                        HarpyToast.show(activity, theme,
                                                HarpyI18n.t("articles.draft_saved",
                                                        "draft saved"), false);
                                    }
                                }
                            });
                        }

                        @Override
                        public void onError(final BackendTypes.Error error) {
                            runOnUi(new Runnable() {
                                @Override
                                public void run() {
                                    busy = false;
                                    clearStatus();
                                    updateActionButtons();
                                    if (destroyed) return;
                                    String msg = error != null && !safe(error.message).isEmpty()
                                            ? error.message
                                            : HarpyI18n.t("articles.save_failed",
                                                    "failed to save draft");
                                    HarpyToast.show(activity, theme, msg, true);
                                }
                            });
                        }
                    };
            if (useRich) {
                HarpyBackend.get().articles().createDraftRich(
                        trimmedTitle, richBlocks, coverMediaId, createCb);
            } else {
                HarpyBackend.get().articles().createDraft(
                        trimmedTitle, blockTypes, blockTexts, coverMediaId, createCb);
            }
        } else {
            HarpyBackend.get().articles().updateTitle(articleId, trimmedTitle,
                    new BackendTypes.Callback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean result) {
                            if (destroyed) return;
                            BackendTypes.Callback<Boolean> contentCb =
                                    new BackendTypes.Callback<Boolean>() {
                                        @Override
                                        public void onSuccess(Boolean ok) {
                                            runOnUi(new Runnable() {
                                                @Override
                                                public void run() {
                                                    busy = false;
                                                    clearStatus();
                                                    updateActionButtons();
                                                    if (destroyed) return;
                                                    dirty = false;
                                                    anyChanged = true;
                                                    if (onSaved != null) {
                                                        onSaved.run();
                                                    } else {
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("articles.draft_saved",
                                                                        "draft saved"), false);
                                                    }
                                                }
                                            });
                                        }

                                        @Override
                                        public void onError(final BackendTypes.Error error) {
                                            runOnUi(new Runnable() {
                                                @Override
                                                public void run() {
                                                    busy = false;
                                                    clearStatus();
                                                    updateActionButtons();
                                                    if (destroyed) return;
                                                    String msg = error != null
                                                            && !safe(error.message).isEmpty()
                                                            ? error.message
                                                            : HarpyI18n.t("articles.save_failed",
                                                                    "failed to save draft");
                                                    HarpyToast.show(activity, theme, msg, true);
                                                }
                                            });
                                        }
                                    };
                            if (useRich) {
                                HarpyBackend.get().articles().updateContentRich(
                                        articleId, richBlocks, contentCb);
                            } else {
                                HarpyBackend.get().articles().updateContent(
                                        articleId, blockTypes, blockTexts, contentCb);
                            }
                        }

                        @Override
                        public void onError(final BackendTypes.Error error) {
                            runOnUi(new Runnable() {
                                @Override
                                public void run() {
                                    busy = false;
                                    clearStatus();
                                    updateActionButtons();
                                    if (destroyed) return;
                                    String msg = error != null && !safe(error.message).isEmpty()
                                            ? error.message
                                            : HarpyI18n.t("articles.save_failed",
                                                    "failed to save draft");
                                    HarpyToast.show(activity, theme, msg, true);
                                }
                            });
                        }
                    });
        }
    }

    private void startPublishFlow() {
        if (destroyed || busy || uploadingCover) return;
        hideKeyboard();
        if (safe(titleText).isEmpty()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("articles.title_required", "please add a title first"), false);
            return;
        }
        if (!hasAnyBodyText()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("articles.content_required", "please add article content first"),
                    false);
            return;
        }
        if (articleId.isEmpty() || dirty) {
            saveDraft(new Runnable() {
                @Override
                public void run() {
                    if (!articleId.isEmpty()) {
                        showPublishDialog();
                    } else {
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("articles.publish_missing_id",
                                        "could not resolve draft id"), true);
                    }
                }
            });
        } else {
            showPublishDialog();
        }
    }

    private void showPublishDialog() {
        if (destroyed || articleId.isEmpty()) return;

        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);

        TextView promoLabel = sectionLabel(
                HarpyI18n.t("articles.promo_tweet_label", "promo post text (optional)"));
        form.addView(promoLabel, new LinearLayout.LayoutParams(-1, -2));

        final EditText promoEdit = new EditText(activity);
        promoEdit.setHint(HarpyI18n.t("articles.promo_tweet_hint",
                "introduce your article to followers..."));
        promoEdit.setTypeface(Fonts.openSans(activity, false));
        promoEdit.setTextSize(14 + theme.fontDelta);
        promoEdit.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        promoEdit.setMinLines(2);
        promoEdit.setMaxLines(5);
        promoEdit.setGravity(Gravity.TOP | Gravity.START);
        HarpyInputs.styleField(activity, promoEdit, theme, 12, true);
        LinearLayout.LayoutParams peLp = new LinearLayout.LayoutParams(-1, -2);
        peLp.topMargin = dp(6);
        peLp.bottomMargin = dp(14);
        form.addView(promoEdit, peLp);

        TextView ccLabel = sectionLabel(
                HarpyI18n.t("articles.who_can_reply", "who can reply"));
        form.addView(ccLabel, new LinearLayout.LayoutParams(-1, -2));

        final int[] selectedIndex = {0};
        final TextView[] modeViews = new TextView[CONVERSATION_MODES.length];
        HorizontalScrollView scroll = new HorizontalScrollView(activity);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout modeRow = new LinearLayout(activity);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < CONVERSATION_MODES.length; i++) {
            final int idx = i;
            TextView pill = new TextView(activity);
            pill.setText(conversationLabel(CONVERSATION_MODES[i]));
            pill.setTextSize(12 + theme.fontDelta);
            pill.setPadding(dp(12), dp(7), dp(12), dp(7));
            modeViews[i] = pill;
            pill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectedIndex[0] = idx;
                    styleModePills(modeViews, idx);
                }
            });
            LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(-2, -2);
            if (i > 0) mLp.leftMargin = dp(8);
            modeRow.addView(pill, mLp);
        }
        styleModePills(modeViews, 0);
        scroll.addView(modeRow, new HorizontalScrollView.LayoutParams(-2, -2));
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(-1, -2);
        scLp.topMargin = dp(8);
        form.addView(scroll, scLp);

        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("articles.publish_dialog_title", "publish article"))
                .view(form)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("articles.publish", "publish"),
                        false, new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                String mode = CONVERSATION_MODES[selectedIndex[0]];
                                String promo = promoEdit.getText() != null
                                        ? promoEdit.getText().toString().trim() : "";
                                performPublish(mode, promo);
                            }
                        })
                .show();
    }

    private void styleModePills(TextView[] pills, int selectedIdx) {
        for (int i = 0; i < pills.length; i++) {
            boolean selected = i == selectedIdx;
            TextView pill = pills[i];
            pill.setTypeface(Fonts.comfortaa(activity, selected));
            pill.setTextColor(selected ? theme.primary : theme.subtext);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(14));
            if (selected) {
                bg.setColor(HarpyTheme.withAlpha(theme.primary, 0x24));
                bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.primary, 0x66));
            } else {
                bg.setColor(theme.card);
                bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x44));
            }
            pill.setBackground(bg);
        }
    }

    private void performPublish(String conversationControl, String tweetText) {
        if (destroyed || busy || articleId.isEmpty()) return;
        if (!HarpyBackend.isReady() || HarpyBackend.get().articles() == null) return;
        busy = true;
        updateActionButtons();
        setStatus(HarpyI18n.t("articles.publishing", "publishing article..."), true);

        HarpyBackend.get().articles().publish(articleId, conversationControl, tweetText,
                new BackendTypes.Callback<String>() {
                    @Override
                    public void onSuccess(String publishedTweetId) {
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                busy = false;
                                clearStatus();
                                updateActionButtons();
                                if (destroyed) return;
                                dirty = false;
                                anyChanged = true;
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("articles.published", "article published"),
                                        false);
                                if (host != null) host.onArticleComposerClose(true);
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error error) {
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                busy = false;
                                clearStatus();
                                updateActionButtons();
                                if (destroyed) return;
                                String msg = error != null && !safe(error.message).isEmpty()
                                        ? error.message
                                        : HarpyI18n.t("articles.publish_failed",
                                                "failed to publish article");
                                HarpyToast.show(activity, theme, msg, true);
                            }
                        });
                    }
                });
    }

    private void updateActionButtons() {
        boolean enabled = !busy && !uploadingCover;
        HarpyButtons.setEnabled(saveDraftBtn, enabled);
        HarpyButtons.setEnabled(publishBtn, enabled);
    }

    private void attemptClose() {
        hideKeyboard();
        if (!dirty) {
            if (host != null) host.onArticleComposerClose(anyChanged);
            return;
        }
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("articles.discard_title", "discard changes?"))
                .message(HarpyI18n.t("articles.discard_message",
                        "you have unsaved edits in this article."))
                .negativeButton(HarpyI18n.t("articles.keep_editing", "keep editing"), null)
                .positiveButton(HarpyI18n.t("articles.discard", "discard"),
                        true, new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (host != null) host.onArticleComposerClose(anyChanged);
                            }
                        })
                .show();
    }

    private void hideKeyboard() {
        try {
            InputMethodManager imm = (InputMethodManager) activity
                    .getSystemService(Context.INPUT_METHOD_SERVICE);
            View focus = activity.getCurrentFocus();
            if (imm != null && focus != null && focus.getWindowToken() != null) {
                imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
            }
        } catch (Throwable ignored) {
        }
    }

    private static String normalizeBlockType(String raw) {
        if (TYPE_H1.equals(raw) || TYPE_H2.equals(raw)
                || TYPE_QUOTE.equals(raw) || TYPE_BULLET.equals(raw)) {
            return raw;
        }
        return TYPE_PARAGRAPH;
    }

    private String blockTypeLabel(String type) {
        if (TYPE_H1.equals(type)) return HarpyI18n.t("articles.block_h1", "H1");
        if (TYPE_H2.equals(type)) return HarpyI18n.t("articles.block_h2", "H2");
        if (TYPE_QUOTE.equals(type)) return HarpyI18n.t("articles.block_quote", "quote");
        if (TYPE_BULLET.equals(type)) return HarpyI18n.t("articles.block_bullet", "bullet");
        return HarpyI18n.t("articles.block_paragraph", "text");
    }

    private String conversationLabel(String mode) {
        if ("Verified".equals(mode)) return HarpyI18n.t("compose.reply_verified", "verified");
        if ("Subscribers".equals(mode)) {
            return HarpyI18n.t("compose.reply_subscribers", "subscribers");
        }
        if ("ByInvitation".equals(mode)) return HarpyI18n.t("compose.reply_mentioned", "invited");
        return HarpyI18n.t("compose.reply_everyone", "everyone");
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
        attemptClose();
        return true;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null) return;
        this.theme = newTheme;
        if (closeView != null) {
            HarpyIcons.setColor(closeView, theme.text);
            closeView.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        }
        if (headerTitleView != null) {
            headerTitleView.setTextColor(theme.text);
            headerTitleView.setTextSize(18 + theme.fontDelta);
        }
        if (saveDraftBtn != null) {
            saveDraftBtn.setTextColor(theme.text);
            saveDraftBtn.setBackground(HarpyButtons.rippleSurface(activity, theme,
                    Color.TRANSPARENT, HarpyTheme.withAlpha(theme.text, 0xCC),
                    Math.max(1, dp(1)), 12, HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        }
        if (publishBtn != null) {
            publishBtn.setTextColor(theme.onPrimary);
            publishBtn.setBackground(HarpyButtons.rippleSurface(activity, theme, theme.primary,
                    0, 0, 12, HarpyTheme.withAlpha(theme.onPrimary, 0x3D)));
        }
        if (statusSpinner != null) statusSpinner.setTheme(theme);
        if (statusTextView != null) statusTextView.setTextColor(theme.subtext);
        if (titleLabelView != null) titleLabelView.setTextColor(theme.subtext);
        if (contentLabelView != null) contentLabelView.setTextColor(theme.subtext);
        if (blockCountView != null) blockCountView.setTextColor(theme.subtext);
        if (titleEdit != null) {
            HarpyInputs.styleField(activity, titleEdit, theme, 12, false);
            titleEdit.setTextSize(20 + theme.fontDelta);
        }
        styleAddBlockButton();
        rebuildQuickAddRow();
        renderCoverCard();
        renderBlocks(-1);
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        if (tempCoverFile != null) {
            try {
                tempCoverFile.delete();
            } catch (Throwable ignored) {
            }
            tempCoverFile = null;
        }
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
