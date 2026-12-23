package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Advanced tweet search query builder (Harpy TweetSearchFilter): general
 * fields, include/exclude chip lists and switches. Submit opens the host
 * search results for the built query; result capture does not exist yet.
 */
final class TweetSearchFilterPage implements HarpyPage {

    interface Host {
        void onSearchFilterClose();

        void onSearchFilterSubmit(String query, String suffix, FilterState state);
    }

    static final class FilterState {
        String tweetAuthor = "";
        String replyingTo = "";
        int resultType = RESULT_MIXED;
        final List<String> includesPhrases = new ArrayList<String>();
        final List<String> includesHashtags = new ArrayList<String>();
        final List<String> includesMentions = new ArrayList<String>();
        final List<String> includesUrls = new ArrayList<String>();
        final List<String> excludesPhrases = new ArrayList<String>();
        final List<String> excludesHashtags = new ArrayList<String>();
        final List<String> excludesMentions = new ArrayList<String>();
        boolean includesRetweets;
        boolean includesImages;
        boolean includesVideo;
        boolean excludesRetweets;
        boolean excludesImages;
        boolean excludesVideo;
        public String datePreset = ""; // "", "hour", "day", "week", "month", "year"
        public String language = ""; // "", "en", "zh", "ja", "ko", "es", "fr", "de"
        public int minLikes = 0;
        public int minRetweets = 0;
        public int minReplies = 0;
        public boolean verifiedOnly = false;
        public boolean followingOnly = false;
        public boolean hideBlockedMuted = false;

        FilterState copy() {
            FilterState out = new FilterState();
            out.tweetAuthor = tweetAuthor != null ? tweetAuthor : "";
            out.replyingTo = replyingTo != null ? replyingTo : "";
            out.resultType = resultType;
            out.includesPhrases.addAll(includesPhrases);
            out.includesHashtags.addAll(includesHashtags);
            out.includesMentions.addAll(includesMentions);
            out.includesUrls.addAll(includesUrls);
            out.excludesPhrases.addAll(excludesPhrases);
            out.excludesHashtags.addAll(excludesHashtags);
            out.excludesMentions.addAll(excludesMentions);
            out.includesRetweets = includesRetweets;
            out.includesImages = includesImages;
            out.includesVideo = includesVideo;
            out.excludesRetweets = excludesRetweets;
            out.excludesImages = excludesImages;
            out.excludesVideo = excludesVideo;
            out.datePreset = datePreset != null ? datePreset : "";
            out.language = language != null ? language : "";
            out.minLikes = Math.max(0, minLikes);
            out.minRetweets = Math.max(0, minRetweets);
            out.minReplies = Math.max(0, minReplies);
            out.verifiedOnly = verifiedOnly;
            out.followingOnly = followingOnly;
            out.hideBlockedMuted = hideBlockedMuted;
            return out;
        }

        boolean isEmpty() {
            return (tweetAuthor == null || tweetAuthor.trim().isEmpty())
                    && (replyingTo == null || replyingTo.trim().isEmpty())
                    && resultType == RESULT_MIXED
                    && includesPhrases.isEmpty()
                    && includesHashtags.isEmpty()
                    && includesMentions.isEmpty()
                    && includesUrls.isEmpty()
                    && excludesPhrases.isEmpty()
                    && excludesHashtags.isEmpty()
                    && excludesMentions.isEmpty()
                    && !includesRetweets && !includesImages && !includesVideo
                    && !excludesRetweets && !excludesImages && !excludesVideo
                    && (datePreset == null || datePreset.trim().isEmpty())
                    && (language == null || language.trim().isEmpty())
                    && minLikes <= 0
                    && minRetweets <= 0
                    && minReplies <= 0
                    && !verifiedOnly
                    && !followingOnly
                    && !hideBlockedMuted;
        }
    }

    private static final int KIND_KEYWORD = 0;
    private static final int KIND_HASHTAG = 1;
    private static final int KIND_MENTION = 2;
    private static final int KIND_URL = 3;

    private static final int FIELD_AUTHOR = 0;
    private static final int FIELD_REPLYING_TO = 1;

    // Switch kinds come in include/exclude pairs: opposite of a kind is kind ^ 1.
    private static final int SW_INCLUDE_RETWEETS = 0;
    private static final int SW_EXCLUDE_RETWEETS = 1;
    private static final int SW_INCLUDE_IMAGES = 2;
    private static final int SW_EXCLUDE_IMAGES = 3;
    private static final int SW_INCLUDE_VIDEO = 4;
    private static final int SW_EXCLUDE_VIDEO = 5;

    private static final int RESULT_MIXED = 0;
    private static final int RESULT_POPULAR = 1;
    private static final int RESULT_RECENT = 2;

    private static final String[] RESULT_ITEM_KEYS = {
            "filter.result_mixed", "filter.result_popular", "filter.result_recent"
    };
    private static final String[] RESULT_ITEMS = {
            "mixed (default)", "popular", "recent"
    };

    private static final String[] DATE_PRESET_VALUES = {
            "", "hour", "day", "week", "month", "year"
    };
    private static final String[] DATE_PRESET_KEYS = {
            "filter.date_all", "filter.date_hour", "filter.date_day",
            "filter.date_week", "filter.date_month", "filter.date_year"
    };
    private static final String[] DATE_PRESET_LABELS = {
            "All time", "1h", "24h", "7d", "30d", "1y"
    };

    private static final String[] LANGUAGE_VALUES = {
            "", "en", "zh", "ja", "ko", "es", "fr", "de"
    };
    private static final String[] LANGUAGE_LABELS = {
            "Any", "en", "zh", "ja", "ko", "es", "fr", "de"
    };

    private static final int ENGAGEMENT_LIKES = 0;
    private static final int ENGAGEMENT_RETWEETS = 1;
    private static final int ENGAGEMENT_REPLIES = 2;

    private static final int ACCOUNT_VERIFIED = 0;
    private static final int ACCOUNT_FOLLOWING = 1;
    private static final int ACCOUNT_HIDE_BLOCKED_MUTED = 2;

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;

    // Query state, kept across theme rebuilds exactly like FilterPage spec data.
    private String tweetAuthor = "";
    private String replyingTo = "";
    private int resultType = RESULT_MIXED;
    private final List<String> includesPhrases = new ArrayList<String>();
    private final List<String> includesHashtags = new ArrayList<String>();
    private final List<String> includesMentions = new ArrayList<String>();
    private final List<String> includesUrls = new ArrayList<String>();
    private final List<String> excludesPhrases = new ArrayList<String>();
    private final List<String> excludesHashtags = new ArrayList<String>();
    private final List<String> excludesMentions = new ArrayList<String>();
    private boolean includesRetweets;
    private boolean includesImages;
    private boolean includesVideo;
    private boolean excludesRetweets;
    private boolean excludesImages;
    private boolean excludesVideo;
    private String datePreset = "";
    private String language = "";
    private int minLikes;
    private int minRetweets;
    private int minReplies;
    private boolean verifiedOnly;
    private boolean followingOnly;
    private boolean hideBlockedMuted;

    private View rootView;
    private LinearLayout content;
    private ImageView searchButton;
    private LinearLayout bannerView;
    private final HarpySwitch[] switchToggles = new HarpySwitch[6];
    private final LinearLayout[] switchRows = new LinearLayout[6];

    TweetSearchFilterPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx) {
        this(activity, host, theme, topInsetPx, null);
    }

    TweetSearchFilterPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                          FilterState initial) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        if (initial != null) {
            FilterState copy = initial.copy();
            this.tweetAuthor = copy.tweetAuthor;
            this.replyingTo = copy.replyingTo;
            this.resultType = copy.resultType;
            this.includesPhrases.addAll(copy.includesPhrases);
            this.includesHashtags.addAll(copy.includesHashtags);
            this.includesMentions.addAll(copy.includesMentions);
            this.includesUrls.addAll(copy.includesUrls);
            this.excludesPhrases.addAll(copy.excludesPhrases);
            this.excludesHashtags.addAll(copy.excludesHashtags);
            this.excludesMentions.addAll(copy.excludesMentions);
            this.includesRetweets = copy.includesRetweets;
            this.includesImages = copy.includesImages;
            this.includesVideo = copy.includesVideo;
            this.excludesRetweets = copy.excludesRetweets;
            this.excludesImages = copy.excludesImages;
            this.excludesVideo = copy.excludesVideo;
            this.datePreset = copy.datePreset;
            this.language = copy.language;
            this.minLikes = copy.minLikes;
            this.minRetweets = copy.minRetweets;
            this.minReplies = copy.minReplies;
            this.verifiedOnly = copy.verifiedOnly;
            this.followingOnly = copy.followingOnly;
            this.hideBlockedMuted = copy.hideBlockedMuted;
        }
    }

    private FilterState captureState() {
        FilterState state = new FilterState();
        state.tweetAuthor = tweetAuthor != null ? tweetAuthor : "";
        state.replyingTo = replyingTo != null ? replyingTo : "";
        state.resultType = resultType;
        state.includesPhrases.addAll(includesPhrases);
        state.includesHashtags.addAll(includesHashtags);
        state.includesMentions.addAll(includesMentions);
        state.includesUrls.addAll(includesUrls);
        state.excludesPhrases.addAll(excludesPhrases);
        state.excludesHashtags.addAll(excludesHashtags);
        state.excludesMentions.addAll(excludesMentions);
        state.includesRetweets = includesRetweets;
        state.includesImages = includesImages;
        state.includesVideo = includesVideo;
        state.excludesRetweets = excludesRetweets;
        state.excludesImages = excludesImages;
        state.excludesVideo = excludesVideo;
        state.datePreset = datePreset != null ? datePreset : "";
        state.language = language != null ? language : "";
        state.minLikes = Math.max(0, minLikes);
        state.minRetweets = Math.max(0, minRetweets);
        state.minReplies = Math.max(0, minReplies);
        state.verifiedOnly = verifiedOnly;
        state.followingOnly = followingOnly;
        state.hideBlockedMuted = hideBlockedMuted;
        return state;
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        ScrollView scroll = new ScrollView(activity);
        content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), 0, dp(16), dp(24));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        buildContent();
        rootView = scroll;
        return rootView;
    }

    private void buildContent() {
        searchButton = null;
        bannerView = null;

        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        content.addView(topSpacer);

        content.addView(buildHeader());

        bannerView = buildBanner();
        content.addView(bannerView, topMarginParams(16));

        content.addView(buildExpansionCard(
                HarpyI18n.t("filter.general", "general"), buildGeneralCard()),
                topMarginParams(16));
        content.addView(buildExpansionCard(
                HarpyI18n.t("filter.includes", "includes"), buildIncludesCard()),
                topMarginParams(16));
        content.addView(buildExpansionCard(
                HarpyI18n.t("filter.excludes", "excludes"), buildExcludesCard()),
                topMarginParams(16));
        content.addView(buildExpansionCard(
                HarpyI18n.t("filter.more_filters", "more filters"), buildMoreFiltersCard()),
                topMarginParams(16));

        refreshSwitchStates();
        refreshValidation();
    }

    private View buildExpansionCard(String heading, final View body) {
        LinearLayout card = groupCard();

        LinearLayout headerRow = new LinearLayout(activity);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView label = new TextView(activity);
        label.setText(heading);
        label.setTextSize(16 + theme.fontDelta);
        label.setTypeface(Fonts.comfortaaLight(activity));
        label.setTextColor(theme.text);
        headerRow.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));

        final ImageView chevron = HarpyIcons.create(
                activity, HarpyIcons.Icon.CHEVRON_DOWN, dp(18), theme.text);
        chevron.setRotation(180f);
        headerRow.addView(chevron, new LinearLayout.LayoutParams(dp(18), dp(18)));
        card.addView(headerRow);

        final LinearLayout bodyWrap = new LinearLayout(activity);
        bodyWrap.setOrientation(LinearLayout.VERTICAL);
        bodyWrap.addView(body, topMarginParams(12));
        card.addView(bodyWrap, new LinearLayout.LayoutParams(-1, -2));

        headerRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean expanding = bodyWrap.getVisibility() != View.VISIBLE;
                bodyWrap.setVisibility(expanding ? View.VISIBLE : View.GONE);
                chevron.animate().rotation(expanding ? 180f : 0f).setDuration(200).start();
            }
        });
        return card;
    }

    private View buildHeader() {
        FrameLayout header = new FrameLayout(activity);

        ImageView close = HarpyIcons.create(
                activity, HarpyIcons.Icon.CLOSE, dp(20), theme.text);
        close.setPadding(dp(10), dp(10), dp(10), dp(10));
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideKeyboard();
                closeHost();
            }
        });
        header.addView(close, new FrameLayout.LayoutParams(dp(40), dp(40),
                Gravity.CENTER_VERTICAL | Gravity.START));

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("filter.advanced_query", "advanced query"));
        title.setTextSize(20 + theme.fontDelta);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        title.setSingleLine(true);
        header.addView(title, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));

        searchButton = HarpyIcons.create(activity, HarpyIcons.Icon.SEARCH, dp(20), theme.text);
        searchButton.setPadding(dp(10), dp(10), dp(10), dp(10));
        searchButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submit();
            }
        });
        header.addView(searchButton, new FrameLayout.LayoutParams(dp(40), dp(40),
                Gravity.CENTER_VERTICAL | Gravity.END));
        return header;
    }

    private LinearLayout buildBanner() {
        LinearLayout banner = new LinearLayout(activity);
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setGravity(Gravity.CENTER_VERTICAL);

        ImageView glyph = HarpyIcons.create(
                activity, HarpyIcons.Icon.INFO, dp(18), theme.primary);
        banner.addView(glyph, new LinearLayout.LayoutParams(dp(18), dp(18)));

        TextView text = new TextView(activity);
        text.setText(HarpyI18n.t("filter.query_required",
                "a general / included search query is required"));
        text.setTextSize(14 + theme.fontDelta);
        text.setTypeface(Fonts.comfortaaLight(activity));
        text.setTextColor(theme.subtext);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, -2, 1f);
        textParams.leftMargin = dp(16);
        banner.addView(text, textParams);

        banner.setVisibility(View.GONE);
        return banner;
    }

    private View buildGeneralCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);

        card.addView(fieldLabel(HarpyI18n.t("filter.tweet_author", "tweet author")));
        card.addView(buildGeneralField(HarpyI18n.t("filter.tweet_author", "tweet author"),
                tweetAuthor, FIELD_AUTHOR), topMarginParams(8));

        TextView replyLabel = fieldLabel(HarpyI18n.t("filter.replying_to", "replying to"));
        card.addView(replyLabel, topMarginParams(16));
        card.addView(buildGeneralField(HarpyI18n.t("filter.replying_to", "replying to"),
                replyingTo, FIELD_REPLYING_TO), topMarginParams(8));

        card.addView(buildResultsRow(), topMarginParams(16));
        return card;
    }

    private View buildIncludesCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);

        card.addView(buildChipEditor(HarpyI18n.t("filter.keyword_phrase", "keyword / phrase"),
                true, KIND_KEYWORD));
        card.addView(buildChipEditor(HarpyI18n.t("filter.hashtag", "hashtag"),
                true, KIND_HASHTAG), topMarginParams(16));
        card.addView(buildChipEditor(HarpyI18n.t("filter.user_mention", "user mention"),
                true, KIND_MENTION), topMarginParams(16));
        card.addView(buildChipEditor(HarpyI18n.t("filter.url", "url"),
                true, KIND_URL), topMarginParams(16));

        card.addView(buildSwitchRow(HarpyI18n.t("filter.retweets", "retweets"),
                SW_INCLUDE_RETWEETS), topMarginParams(16));
        card.addView(buildSwitchRow(HarpyI18n.t("filter.images_short", "images"),
                SW_INCLUDE_IMAGES), topMarginParams(8));
        card.addView(buildSwitchRow(HarpyI18n.t("filter.video", "video"),
                SW_INCLUDE_VIDEO), topMarginParams(8));
        return card;
    }

    private View buildExcludesCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);

        card.addView(buildChipEditor(HarpyI18n.t("filter.keyword_phrase", "keyword / phrase"),
                false, KIND_KEYWORD));
        card.addView(buildChipEditor(HarpyI18n.t("filter.hashtag", "hashtag"),
                false, KIND_HASHTAG), topMarginParams(16));
        card.addView(buildChipEditor(HarpyI18n.t("filter.user_mention", "user mention"),
                false, KIND_MENTION), topMarginParams(16));

        card.addView(buildSwitchRow(HarpyI18n.t("filter.retweets", "retweets"),
                SW_EXCLUDE_RETWEETS), topMarginParams(16));
        card.addView(buildSwitchRow(HarpyI18n.t("filter.images_short", "images"),
                SW_EXCLUDE_IMAGES), topMarginParams(8));
        card.addView(buildSwitchRow(HarpyI18n.t("filter.video", "video"),
                SW_EXCLUDE_VIDEO), topMarginParams(8));
        return card;
    }

    private View buildMoreFiltersCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);

        card.addView(fieldLabel(HarpyI18n.t("filter.date_posted", "date posted")));
        card.addView(buildDatePresetChips(), topMarginParams(8));

        card.addView(fieldLabel(HarpyI18n.t("filter.language", "language")),
                topMarginParams(16));
        card.addView(buildLanguageChips(), topMarginParams(8));

        card.addView(fieldLabel(HarpyI18n.t("filter.min_engagement", "minimum engagement")),
                topMarginParams(16));
        card.addView(buildEngagementField(
                HarpyI18n.t("filter.min_likes", "min likes"),
                minLikes, ENGAGEMENT_LIKES), topMarginParams(8));
        card.addView(buildEngagementField(
                HarpyI18n.t("filter.min_retweets", "min retweets"),
                minRetweets, ENGAGEMENT_RETWEETS), topMarginParams(8));
        card.addView(buildEngagementField(
                HarpyI18n.t("filter.min_replies", "min replies"),
                minReplies, ENGAGEMENT_REPLIES), topMarginParams(8));

        card.addView(buildAccountSwitchRow(
                HarpyI18n.t("filter.verified_only", "verified accounts only"),
                ACCOUNT_VERIFIED), topMarginParams(16));
        card.addView(buildAccountSwitchRow(
                HarpyI18n.t("filter.following_only", "people you follow only"),
                ACCOUNT_FOLLOWING), topMarginParams(8));
        card.addView(buildAccountSwitchRow(
                HarpyI18n.t("filter.hide_blocked_muted", "hide blocked/muted accounts"),
                ACCOUNT_HIDE_BLOCKED_MUTED), topMarginParams(8));
        return card;
    }

    private View buildDatePresetChips() {
        final ChipFlowLayout flow = new ChipFlowLayout(activity, dp(8), dp(8));
        final List<TextView> chips = new ArrayList<TextView>();
        for (int i = 0; i < DATE_PRESET_VALUES.length; i++) {
            final String value = DATE_PRESET_VALUES[i];
            String label = HarpyI18n.t(DATE_PRESET_KEYS[i], DATE_PRESET_LABELS[i]);
            final TextView chip = buildSelectableChip(label, value.equals(datePreset));
            chips.add(chip);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    datePreset = value;
                    for (int j = 0; j < chips.size(); j++) {
                        styleSelectableChip(chips.get(j), DATE_PRESET_VALUES[j].equals(datePreset));
                    }
                    refreshValidation();
                }
            });
            flow.addView(chip, new ViewGroup.LayoutParams(-2, -2));
        }
        return flow;
    }

    private View buildLanguageChips() {
        final ChipFlowLayout flow = new ChipFlowLayout(activity, dp(8), dp(8));
        final List<TextView> chips = new ArrayList<TextView>();
        for (int i = 0; i < LANGUAGE_VALUES.length; i++) {
            final String value = LANGUAGE_VALUES[i];
            String label = i == 0
                    ? HarpyI18n.t("filter.lang_any", LANGUAGE_LABELS[i])
                    : LANGUAGE_LABELS[i];
            final TextView chip = buildSelectableChip(label, value.equals(language));
            chips.add(chip);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    language = value;
                    for (int j = 0; j < chips.size(); j++) {
                        styleSelectableChip(chips.get(j), LANGUAGE_VALUES[j].equals(language));
                    }
                    refreshValidation();
                }
            });
            flow.addView(chip, new ViewGroup.LayoutParams(-2, -2));
        }
        return flow;
    }

    private TextView buildSelectableChip(String label, boolean selected) {
        TextView chip = new TextView(activity);
        chip.setText(label);
        chip.setTextSize(13 + theme.fontDelta);
        chip.setTypeface(Fonts.openSans(activity, false));
        chip.setPadding(dp(12), dp(7), dp(12), dp(7));
        styleSelectableChip(chip, selected);
        return chip;
    }

    private void styleSelectableChip(TextView chip, boolean selected) {
        if (chip == null) return;
        if (selected) {
            chip.setBackground(rounded(theme.secondary, 18));
            chip.setTextColor(theme.onSecondary);
        } else {
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0x00000000);
            bg.setCornerRadius(dp(18));
            bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.text, 0x44));
            chip.setBackground(bg);
            chip.setTextColor(theme.text);
        }
    }

    private View buildEngagementField(String hint, int initial, final int kind) {
        EditText field = new EditText(activity);
        field.setSingleLine(true);
        field.setInputType(InputType.TYPE_CLASS_NUMBER);
        field.setTextSize(14 + theme.fontDelta);
        field.setTypeface(Fonts.comfortaaLight(activity));
        field.setHint(hint);
        field.setText(initial > 0 ? String.valueOf(initial) : "");
        if (field.getText() != null) {
            field.setSelection(field.getText().length());
        }
        HarpyInputs.styleField(activity, field, theme, 12, true);
        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                int parsed = parseNonNegativeInt(s != null ? s.toString() : "");
                if (kind == ENGAGEMENT_LIKES) {
                    minLikes = parsed;
                } else if (kind == ENGAGEMENT_RETWEETS) {
                    minRetweets = parsed;
                } else {
                    minReplies = parsed;
                }
                refreshValidation();
            }
        });
        return field;
    }

    private View buildAccountSwitchRow(String label, final int kind) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(10), 0, dp(10));

        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(14 + theme.fontDelta);
        labelView.setTypeface(Fonts.comfortaaLight(activity));
        labelView.setTextColor(theme.text);
        row.addView(labelView, new LinearLayout.LayoutParams(0, -2, 1f));

        final HarpySwitch toggle = new HarpySwitch(activity, theme);
        toggle.setChecked(getAccountSwitchState(kind));
        LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(-2, -2);
        switchParams.leftMargin = dp(12);
        toggle.setLayoutParams(switchParams);
        toggle.setOnCheckedChangeListener(new HarpySwitch.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(HarpySwitch view, boolean isChecked) {
                setAccountSwitchState(kind, isChecked);
            }
        });
        row.addView(toggle);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (toggle.isEnabled()) toggle.toggle();
            }
        });
        return row;
    }

    private boolean getAccountSwitchState(int kind) {
        if (kind == ACCOUNT_VERIFIED) return verifiedOnly;
        if (kind == ACCOUNT_FOLLOWING) return followingOnly;
        if (kind == ACCOUNT_HIDE_BLOCKED_MUTED) return hideBlockedMuted;
        return false;
    }

    private void setAccountSwitchState(int kind, boolean checked) {
        if (kind == ACCOUNT_VERIFIED) {
            verifiedOnly = checked;
        } else if (kind == ACCOUNT_FOLLOWING) {
            followingOnly = checked;
        } else if (kind == ACCOUNT_HIDE_BLOCKED_MUTED) {
            hideBlockedMuted = checked;
        }
        refreshValidation();
    }

    private static int parseNonNegativeInt(String raw) {
        if (raw == null) return 0;
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return 0;
        try {
            int val = Integer.parseInt(trimmed);
            return val > 0 ? val : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private LinearLayout groupCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackground(rounded(theme.card, 12));
        return card;
    }

    private View buildGeneralField(String label, String initial, final int fieldKind) {
        final EditText field = new EditText(activity);
        styleDenseInput(field, label);
        field.setSingleLine(true);
        field.setInputType(InputType.TYPE_CLASS_TEXT);
        field.setText(initial != null ? initial : "");
        if (field.getText() != null) {
            field.setSelection(field.getText().length());
        }
        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (fieldKind == FIELD_AUTHOR) {
                    tweetAuthor = s.toString();
                } else {
                    replyingTo = s.toString();
                }
                refreshValidation();
            }
        });
        return field;
    }

    private View buildResultsRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView label = new TextView(activity);
        label.setText(HarpyI18n.t("filter.results", "results"));
        label.setTextSize(14);
        label.setTypeface(Fonts.openSans(activity, false));
        label.setTextColor(theme.text);
        row.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));

        String[] resultLabels = new String[RESULT_ITEM_KEYS.length];
        for (int i = 0; i < RESULT_ITEM_KEYS.length; i++) {
            resultLabels[i] = HarpyI18n.t(RESULT_ITEM_KEYS[i], RESULT_ITEMS[i]);
        }
        final LinearLayout selectorBtn = new LinearLayout(activity);
        selectorBtn.setOrientation(LinearLayout.HORIZONTAL);
        selectorBtn.setGravity(Gravity.CENTER_VERTICAL);
        selectorBtn.setBackground(HarpyButtons.rippleSurface(activity, theme, 0x00000000,
                theme.divider, Math.max(1, dp(1)), 12,
                HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        selectorBtn.setPadding(dp(12), dp(8), dp(10), dp(8));

        final TextView valueLabel = new TextView(activity);
        int initIdx = resultType >= 0 && resultType < RESULT_ITEM_KEYS.length
                ? resultType : RESULT_MIXED;
        valueLabel.setText(HarpyI18n.t(RESULT_ITEM_KEYS[initIdx], RESULT_ITEMS[initIdx]));
        valueLabel.setTextSize(14);
        valueLabel.setTypeface(Fonts.openSans(activity, false));
        valueLabel.setTextColor(theme.text);
        selectorBtn.addView(valueLabel, new LinearLayout.LayoutParams(-2, -2));

        ImageView chev = HarpyIcons.create(
                activity, HarpyIcons.Icon.CHEVRON_DOWN, dp(16), theme.text);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(dp(16), dp(16));
        clp.leftMargin = dp(8);
        selectorBtn.addView(chev, clp);

        selectorBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                java.util.List<HarpyMenu.Item> menuItems = new java.util.ArrayList<>();
                for (int i = 0; i < RESULT_ITEM_KEYS.length; i++) {
                    final int idx = i;
                    String text = HarpyI18n.t(RESULT_ITEM_KEYS[i], RESULT_ITEMS[i]);
                    menuItems.add(new HarpyMenu.Item(
                            null, text, resultType == idx, false,
                            new Runnable() {
                                @Override
                                public void run() {
                                    resultType = idx;
                                    valueLabel.setText(HarpyI18n.t(
                                            RESULT_ITEM_KEYS[idx], RESULT_ITEMS[idx]));
                                    refreshValidation();
                                }
                            }));
                }
                HarpyMenu.show(selectorBtn, theme, menuItems);
            }
        });
        row.addView(selectorBtn, new LinearLayout.LayoutParams(-2, -2));
        return row;
    }

    private View buildSwitchRow(String label, final int switchKind) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(10), 0, dp(10));

        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(14 + theme.fontDelta);
        labelView.setTypeface(Fonts.comfortaaLight(activity));
        labelView.setTextColor(theme.text);
        row.addView(labelView, new LinearLayout.LayoutParams(0, -2, 1f));

        final HarpySwitch toggle = new HarpySwitch(activity, theme);
        toggle.setChecked(getSwitchState(switchKind));
        LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(-2, -2);
        switchParams.leftMargin = dp(12);
        toggle.setLayoutParams(switchParams);
        switchToggles[switchKind] = toggle;
        switchRows[switchKind] = row;
        toggle.setOnCheckedChangeListener(new HarpySwitch.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(HarpySwitch view, boolean isChecked) {
                setSwitchState(switchKind, isChecked);
            }
        });
        row.addView(toggle);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (toggle.isEnabled()) toggle.toggle();
            }
        });
        return row;
    }

    private boolean getSwitchState(int switchKind) {
        switch (switchKind) {
            case SW_INCLUDE_RETWEETS:
                return includesRetweets;
            case SW_EXCLUDE_RETWEETS:
                return excludesRetweets;
            case SW_INCLUDE_IMAGES:
                return includesImages;
            case SW_EXCLUDE_IMAGES:
                return excludesImages;
            case SW_INCLUDE_VIDEO:
                return includesVideo;
            case SW_EXCLUDE_VIDEO:
                return excludesVideo;
            default:
                return false;
        }
    }

    private void setSwitchState(int switchKind, boolean checked) {
        switch (switchKind) {
            case SW_INCLUDE_RETWEETS:
                includesRetweets = checked;
                break;
            case SW_EXCLUDE_RETWEETS:
                excludesRetweets = checked;
                break;
            case SW_INCLUDE_IMAGES:
                includesImages = checked;
                break;
            case SW_EXCLUDE_IMAGES:
                excludesImages = checked;
                break;
            case SW_INCLUDE_VIDEO:
                includesVideo = checked;
                break;
            case SW_EXCLUDE_VIDEO:
                excludesVideo = checked;
                break;
            default:
                break;
        }
        refreshSwitchStates();
        refreshValidation();
    }

    // Same-name switch in the opposite group is disabled while this one is on.
    private void refreshSwitchStates() {
        for (int base = SW_INCLUDE_RETWEETS; base <= SW_INCLUDE_VIDEO; base += 2) {
            applySwitchEnabled(base, !getSwitchState(base + 1));
            applySwitchEnabled(base + 1, !getSwitchState(base));
        }
    }

    private void applySwitchEnabled(int switchKind, boolean enabled) {
        HarpySwitch toggle = switchToggles[switchKind];
        if (toggle != null) toggle.setEnabled(enabled);
        LinearLayout row = switchRows[switchKind];
        if (row != null) {
            row.setEnabled(enabled);
            row.setAlpha(enabled ? 1f : 0.38f);
        }
    }

    private View buildChipEditor(final String label, final boolean includeGroup,
                                 final int kind) {
        LinearLayout editor = new LinearLayout(activity);
        editor.setOrientation(LinearLayout.VERTICAL);

        LinearLayout inputRow = new LinearLayout(activity);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(0x00000000);
        inputBg.setCornerRadius(dp(12));
        inputBg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.text, 0x55));
        inputRow.setBackground(inputBg);
        LinearLayout.LayoutParams inputRowParams =
                new LinearLayout.LayoutParams(-1, -2);
        editor.addView(inputRow, inputRowParams);

        final EditText input = new EditText(activity);
        input.setBackground(null);
        input.setPadding(dp(12), dp(10), dp(8), dp(10));
        input.setTextSize(14 + theme.fontDelta);
        input.setTypeface(Fonts.comfortaaLight(activity));
        input.setTextColor(theme.text);
        input.setHint(label);
        input.setHintTextColor(theme.subtext);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        inputRow.addView(input, new LinearLayout.LayoutParams(0, -2, 1f));

        final ChipFlowLayout chipsView = new ChipFlowLayout(activity, dp(8), dp(8));

        input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE
                        || actionId == EditorInfo.IME_ACTION_GO
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_DOWN)) {
                    addChip(input, chipsView, includeGroup, kind);
                    return true;
                }
                return false;
            }
        });

        final ImageView add = HarpyIcons.create(
                activity, HarpyIcons.Icon.PLUS, dp(18), theme.text);
        add.setPadding(dp(10), dp(8), dp(12), dp(8));
        add.setVisibility(View.GONE);
        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addChip(input, chipsView, includeGroup, kind);
            }
        });
        inputRow.addView(add, new LinearLayout.LayoutParams(dp(40), dp(36)));
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                boolean hasText = s != null && s.toString().trim().length() > 0;
                add.setVisibility(hasText ? View.VISIBLE : View.GONE);
            }
        });

        LinearLayout.LayoutParams chipsParams =
                new LinearLayout.LayoutParams(-1, -2);
        chipsParams.topMargin = dp(8);
        editor.addView(chipsView, chipsParams);
        rebuildChips(chipsView, includeGroup, kind);
        return editor;
    }

    private void styleDenseInput(EditText field, String hint) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x00000000);
        bg.setCornerRadius(dp(12));
        bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.text, 0x55));
        field.setBackground(bg);
        field.setPadding(dp(12), dp(10), dp(12), dp(10));
        field.setTextSize(14 + theme.fontDelta);
        field.setTypeface(Fonts.comfortaaLight(activity));
        field.setTextColor(theme.text);
        field.setHint(hint);
        field.setHintTextColor(theme.subtext);
    }

    private void addChip(EditText input, ViewGroup chipsView,
                         boolean includeGroup, int kind) {
        String raw = input.getText() != null ? input.getText().toString() : "";
        String value = normalizeChipInput(raw, kind);
        if (value.isEmpty()) return;
        // Duplicates are allowed per source; only blank input is rejected.
        listFor(includeGroup, kind).add(value);
        input.setText("");
        rebuildChips(chipsView, includeGroup, kind);
        refreshValidation();
    }

    private void rebuildChips(ViewGroup container, boolean includeGroup, int kind) {
        container.removeAllViews();
        List<String> list = listFor(includeGroup, kind);
        container.setVisibility(list.isEmpty() ? View.GONE : View.VISIBLE);
        for (int i = 0; i < list.size(); i++) {
            final int index = i;
            final boolean include = includeGroup;
            final int chipKind = kind;
            final ViewGroup target = container;

            LinearLayout pill = new LinearLayout(activity);
            pill.setOrientation(LinearLayout.HORIZONTAL);
            pill.setGravity(Gravity.CENTER_VERTICAL);
            pill.setPadding(dp(10), dp(6), dp(8), dp(6));
            pill.setBackground(rounded(theme.secondary, 18));

            TextView valueView = new TextView(activity);
            String value = list.get(i) != null ? list.get(i) : "";
            valueView.setText(chipDisplayText(value, chipKind));
            valueView.setTextSize(14 + theme.fontDelta);
            valueView.setTypeface(Fonts.openSans(activity, false));
            valueView.setTextColor(theme.onSecondary);
            pill.addView(valueView);

            ImageView remove = HarpyIcons.create(
                    activity, HarpyIcons.Icon.CLOSE, dp(14), theme.onSecondary);
            LinearLayout.LayoutParams remLp = new LinearLayout.LayoutParams(dp(20), dp(20));
            remLp.leftMargin = dp(6);
            remove.setPadding(dp(3), dp(3), dp(3), dp(3));
            remove.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    List<String> current = listFor(include, chipKind);
                    if (index >= 0 && index < current.size()) {
                        current.remove(index);
                    }
                    rebuildChips(target, include, chipKind);
                    refreshValidation();
                }
            });
            pill.addView(remove, remLp);
            container.addView(pill, new ViewGroup.LayoutParams(-2, -2));
        }
    }

    private List<String> listFor(boolean includeGroup, int kind) {
        if (includeGroup) {
            if (kind == KIND_HASHTAG) return includesHashtags;
            if (kind == KIND_MENTION) return includesMentions;
            if (kind == KIND_URL) return includesUrls;
            return includesPhrases;
        }
        if (kind == KIND_HASHTAG) return excludesHashtags;
        if (kind == KIND_MENTION) return excludesMentions;
        return excludesPhrases;
    }

    // Stored raw (trimmed); hashtag/mention values are kept as a bare first token.
    private static String normalizeChipInput(String raw, int kind) {
        if (raw == null) return "";
        String value = raw.trim();
        if (kind == KIND_HASHTAG) {
            return stripPrefix(firstToken(value), '#');
        }
        if (kind == KIND_MENTION) {
            return stripPrefix(firstToken(value), '@');
        }
        if (kind == KIND_URL) {
            return firstToken(value);
        }
        return value;
    }

    private static String chipDisplayText(String value, int kind) {
        String trimmed = value != null ? value.trim() : "";
        if (kind == KIND_HASHTAG) {
            String bare = stripPrefix(firstToken(trimmed), '#');
            return bare.isEmpty() ? trimmed : "#" + bare;
        }
        if (kind == KIND_MENTION) {
            String bare = stripPrefix(firstToken(trimmed), '@');
            return bare.isEmpty() ? trimmed : "@" + bare;
        }
        return trimmed;
    }

    // ---- validation and query building ----

    boolean isValid() {
        return !normalizeHandle(tweetAuthor).isEmpty()
                || !normalizeHandle(replyingTo).isEmpty()
                || hasNonBlank(includesPhrases)
                || hasNonBlank(includesHashtags)
                || hasNonBlank(includesMentions)
                || hasNonBlank(includesUrls)
                || !isBlank(language)
                || minLikes > 0
                || minRetweets > 0
                || minReplies > 0
                || verifiedOnly
                || followingOnly
                || (!isBlank(datePreset) && !"hour".equals(datePreset));
    }

    boolean isEmpty() {
        return isBlank(tweetAuthor) && isBlank(replyingTo)
                && resultType == RESULT_MIXED
                && !includesRetweets && !includesImages && !includesVideo
                && !excludesRetweets && !excludesImages && !excludesVideo
                && !hasNonBlank(includesPhrases)
                && !hasNonBlank(includesHashtags)
                && !hasNonBlank(includesMentions)
                && !hasNonBlank(includesUrls)
                && !hasNonBlank(excludesPhrases)
                && !hasNonBlank(excludesHashtags)
                && !hasNonBlank(excludesMentions)
                && isBlank(datePreset)
                && isBlank(language)
                && minLikes <= 0
                && minRetweets <= 0
                && minReplies <= 0
                && !verifiedOnly
                && !followingOnly
                && !hideBlockedMuted;
    }

    String buildQuery() {
        return buildQueryFromState(captureState());
    }

    static String buildQueryFromState(FilterState state) {
        if (state == null) return "";
        List<String> tokens = new ArrayList<String>();

        String author = normalizeHandle(state.tweetAuthor);
        if (!author.isEmpty()) tokens.add("from:" + author);
        String reply = normalizeHandle(state.replyingTo);
        if (!reply.isEmpty()) tokens.add("to:" + reply);

        addKeywordTokens(tokens, state.includesPhrases, false);
        addPrefixedTokens(tokens, state.includesHashtags, '#', false);
        addPrefixedTokens(tokens, state.includesMentions, '@', false);
        addUrlTokens(tokens, state.includesUrls);
        if (state.includesRetweets) tokens.add("filter:retweets");
        addMediaToken(tokens, state.includesImages, state.includesVideo, false);

        addKeywordTokens(tokens, state.excludesPhrases, true);
        addPrefixedTokens(tokens, state.excludesHashtags, '#', true);
        addPrefixedTokens(tokens, state.excludesMentions, '@', true);
        if (state.excludesRetweets) tokens.add("-filter:retweets");
        addMediaToken(tokens, state.excludesImages, state.excludesVideo, true);

        // X standard search `since:` only supports YYYY-MM-DD day granularity.
        // Do not emit a fake operator for "hour"; keep it in state for UI pills only.
        String sinceDate = computeSinceDate(state.datePreset);
        if (!sinceDate.isEmpty()) tokens.add("since:" + sinceDate);

        if (state.language != null && !state.language.trim().isEmpty()) {
            tokens.add("lang:" + state.language.trim());
        }
        if (state.minLikes > 0) tokens.add("min_faves:" + state.minLikes);
        if (state.minRetweets > 0) tokens.add("min_retweets:" + state.minRetweets);
        if (state.minReplies > 0) tokens.add("min_replies:" + state.minReplies);
        if (state.verifiedOnly) tokens.add("filter:blue_verified");
        if (state.followingOnly) tokens.add("filter:follows");
        // hideBlockedMuted is a client-side flag; never emit a fake search operator.

        return joinTokens(tokens);
    }

    static String buildSuffixFromState(FilterState state) {
        if (state == null) return "";
        if (state.resultType == RESULT_RECENT) return "&f=live";
        if (state.resultType == RESULT_POPULAR) return "&f=top";
        return "";
    }

    private static String computeSinceDate(String preset) {
        if (preset == null) return "";
        int days = 0;
        if ("day".equals(preset)) {
            days = 1;
        } else if ("week".equals(preset)) {
            days = 7;
        } else if ("month".equals(preset)) {
            days = 30;
        } else if ("year".equals(preset)) {
            days = 365;
        } else {
            return "";
        }
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -days);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.getTime());
    }

    private static void addKeywordTokens(List<String> tokens, List<String> entries,
                                         boolean exclude) {
        if (entries == null) return;
        for (int i = 0; i < entries.size(); i++) {
            String entry = entries.get(i);
            String value = entry != null ? entry.trim() : "";
            if (value.isEmpty()) continue;
            String token = quotePhrase(value);
            tokens.add(exclude ? "-" + token : token);
        }
    }

    private static void addPrefixedTokens(List<String> tokens, List<String> entries,
                                          char prefix, boolean exclude) {
        if (entries == null) return;
        for (int i = 0; i < entries.size(); i++) {
            String entry = entries.get(i);
            String trimmed = entry != null ? entry.trim() : "";
            String bare = stripPrefix(firstToken(trimmed), prefix);
            if (bare.isEmpty()) continue;
            String token = prefix + bare;
            tokens.add(exclude ? "-" + token : token);
        }
    }

    private static void addUrlTokens(List<String> tokens, List<String> entries) {
        if (entries == null) return;
        for (int i = 0; i < entries.size(); i++) {
            String entry = entries.get(i);
            String value = firstToken(entry != null ? entry.trim() : "");
            if (value.isEmpty()) continue;
            tokens.add("url:" + value);
        }
    }

    private static void addMediaToken(List<String> tokens, boolean images,
                                      boolean video, boolean exclude) {
        String token = null;
        if (images && video) {
            token = "filter:media";
        } else if (images) {
            token = "filter:images";
        } else if (video) {
            token = "filter:native_video";
        }
        if (token != null) tokens.add(exclude ? "-" + token : token);
    }

    // Phrases containing spaces are quoted, per the original buildQuery rules.
    private static String quotePhrase(String value) {
        String cleaned = value.replace("\"", "").trim();
        if (cleaned.isEmpty()) return "";
        if (!containsWhitespace(cleaned)) return cleaned;
        return "\"" + cleaned + "\"";
    }

    private static boolean containsWhitespace(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (Character.isWhitespace(value.charAt(i))) return true;
        }
        return false;
    }

    private static String normalizeHandle(String raw) {
        if (raw == null) return "";
        return firstToken(stripPrefix(firstToken(raw.trim()), '@'));
    }

    private static String stripPrefix(String value, char prefix) {
        String result = value != null ? value : "";
        while (result.length() > 0 && result.charAt(0) == prefix) {
            result = result.substring(1);
        }
        return result.trim();
    }

    private static String firstToken(String value) {
        if (value == null) return "";
        String trimmed = value.trim();
        for (int i = 0; i < trimmed.length(); i++) {
            if (Character.isWhitespace(trimmed.charAt(i))) {
                return trimmed.substring(0, i);
            }
        }
        return trimmed;
    }

    private static String joinTokens(List<String> tokens) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < tokens.size(); i++) {
            if (i > 0) builder.append(' ');
            builder.append(tokens.get(i));
        }
        return builder.toString();
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static boolean hasNonBlank(List<String> list) {
        if (list == null) return false;
        for (int i = 0; i < list.size(); i++) {
            String entry = list.get(i);
            if (entry != null && !entry.trim().isEmpty()) return true;
        }
        return false;
    }

    // ---- actions ----

    private void refreshValidation() {
        boolean valid = isValid();
        if (searchButton != null) {
            searchButton.setEnabled(valid);
            searchButton.setAlpha(valid ? 1f : 0.38f);
        }
        if (bannerView != null) {
            boolean show = !isEmpty() && !valid;
            bannerView.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    private void submit() {
        if (!isValid()) {
            refreshValidation();
            return;
        }
        FilterState state = captureState();
        String suffix = buildSuffixFromState(state);
        hideKeyboard();
        if (host != null) {
            host.onSearchFilterSubmit(buildQueryFromState(state), suffix, state);
        } else {
            NavIntents.openUrl(activity,
                    "https://twitter.com/search?q=" + Uri.encode(buildQueryFromState(state)) + suffix);
            closeHost();
        }
    }

    private void closeHost() {
        if (host != null) host.onSearchFilterClose();
    }

    private void hideKeyboard() {
        try {
            View focus = activity.getCurrentFocus();
            Object token = null;
            if (focus != null) token = focus.getWindowToken();
            if (token == null && content != null) token = content.getWindowToken();
            if (token == null) return;
            InputMethodManager manager = (InputMethodManager) activity
                    .getSystemService(Context.INPUT_METHOD_SERVICE);
            if (manager != null) manager.hideSoftInputFromWindow((android.os.IBinder) token, 0);
            if (focus != null) focus.clearFocus();
        } catch (Throwable ignored) {
        }
    }

    @Override
    public boolean onBackPressed() {
        hideKeyboard();
        closeHost();
        return true;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (content == null) return;
        content.removeAllViews();
        buildContent();
    }

    // ---- helpers ----

    private GradientDrawable rounded(int color, float radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    private TextView sectionLabel(String value) {
        TextView label = new TextView(activity);
        label.setText(value);
        label.setTextSize(13);
        label.setTypeface(Fonts.openSans(activity, false));
        label.setTextColor(theme.subtext);
        return label;
    }

    private TextView fieldLabel(String value) {
        TextView label = new TextView(activity);
        label.setText(value);
        label.setTextSize(13);
        label.setTypeface(Fonts.openSans(activity, false));
        label.setTextColor(theme.subtext);
        return label;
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

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }

    /** Horizontal flow container that wraps filter chips across multiple lines. */
    private static final class ChipFlowLayout extends ViewGroup {
        private final int hGap;
        private final int vGap;

        ChipFlowLayout(Context context, int hGap, int vGap) {
            super(context);
            this.hGap = hGap;
            this.vGap = vGap;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int maxW = MeasureSpec.getSize(widthMeasureSpec);
            int widthMode = MeasureSpec.getMode(widthMeasureSpec);
            int count = getChildCount();
            int x = 0;
            int y = 0;
            int rowH = 0;
            int childWSpec = MeasureSpec.makeMeasureSpec(maxW, MeasureSpec.AT_MOST);
            int childHSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
            for (int i = 0; i < count; i++) {
                View c = getChildAt(i);
                if (c.getVisibility() == GONE) continue;
                c.measure(childWSpec, childHSpec);
                int cw = c.getMeasuredWidth();
                int ch = c.getMeasuredHeight();
                if (x > 0 && x + cw > maxW && widthMode != MeasureSpec.UNSPECIFIED) {
                    y += rowH + vGap;
                    x = 0;
                    rowH = 0;
                }
                x += cw + hGap;
                if (ch > rowH) rowH = ch;
            }
            int totalH = count > 0 ? y + rowH : 0;
            setMeasuredDimension(resolveSize(maxW, widthMeasureSpec),
                    resolveSize(totalH, heightMeasureSpec));
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int maxW = r - l;
            int x = 0;
            int y = 0;
            int rowH = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View c = getChildAt(i);
                if (c.getVisibility() == GONE) continue;
                int cw = c.getMeasuredWidth();
                int ch = c.getMeasuredHeight();
                if (x > 0 && x + cw > maxW) {
                    y += rowH + vGap;
                    x = 0;
                    rowH = 0;
                }
                c.layout(x, y, x + cw, y + ch);
                x += cw + hGap;
                if (ch > rowH) rowH = ch;
            }
        }
    }
}
