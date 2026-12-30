package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * One Harpy-style tweet card: header, text, media grid, quoted post, action row.
 *
 * The theme reference is mutable on purpose: adapters recycle card views, so a theme
 * switch must rebind live cards (see {@link #refreshTheme}) instead of waiting for new
 * views to be created.
 */
final class TweetCardView extends LinearLayout {

    interface Listener {
        void onOpenTweet(TweetModel model);

        void onOpenAuthor(TweetModel model);

        void onMediaClick(TweetModel model, int index);

        void onMediaLongClick(TweetModel model, int index);

        void onLike(TweetModel model);

        void onReply(TweetModel model);

        void onMore(TweetModel model);

        void onRetweetMenu(TweetModel model, View anchor);

        default void onTranslate(TweetModel model) {
        }
    }

    private HarpyTheme theme;
    private final Listener listener;
    private TweetModel model;
    private boolean detailMode;
    private boolean detailSelected;
    private int nestedDepth;
    private final int touchSlop;
    private float swipeDownX;
    private float swipeDownY;
    private boolean swipeTracking;
    private boolean swipeIntercepted;
    private static volatile boolean swipeActive;
    private static volatile long lastSwipeHandledAtMs;

    private static final java.util.regex.Pattern ENTITY_PATTERN =
            java.util.regex.Pattern.compile("[#＃@][\\p{L}\\p{N}_]+");
    private static final java.util.regex.Pattern URL_PATTERN =
            java.util.regex.Pattern.compile("https?://\\S+");
    private static final java.util.regex.Pattern CASHTAG_PATTERN =
            java.util.regex.Pattern.compile("\\$[A-Za-z][A-Za-z0-9_]{0,14}");

    // Display prefs cached per bind; refreshed in bind() and refreshTheme().
    private boolean prefHighContrast;
    private boolean prefUnderlineLinks;
    private boolean prefAlwaysShowAltText = true;

    static boolean isSwipeActiveOrRecent() {
        return swipeActive
                || (android.os.SystemClock.uptimeMillis() - lastSwipeHandledAtMs) < 300L;
    }

    TweetCardView(Context context, HarpyTheme theme, Listener listener) {
        super(context);
        this.theme = theme;
        this.listener = listener;
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        setOrientation(VERTICAL);
        setPadding(dp(16), dp(12), dp(16), dp(12));
    }

    /** Assigns the theme without rebinding; call before {@link #bind} when recycling. */
    void setTheme(HarpyTheme newTheme) {
        theme = newTheme;
    }

    /** Assigns the theme and rebinds the current model so visible cards update live. */
    void refreshTheme(HarpyTheme newTheme) {
        theme = newTheme;
        refreshDisplayPrefs();
        if (model != null) bind(model);
    }

    void setDetailMode(boolean detail) {
        detailMode = detail;
        if (model != null) bind(model);
    }

    void setNestedDepth(int depth) {
        nestedDepth = Math.max(0, depth);
        if (model != null) bind(model);
    }

    void setDetailSelected(boolean selected) {
        if (detailSelected == selected) return;
        detailSelected = selected;
        if (model != null) bind(model);
    }

    void bind(TweetModel newModel) {
        resetSwipe();
        refreshDisplayPrefs();
        model = newModel;
        removeAllViews();
        int cardColor = theme.card;
        if (nestedDepth == 1) cardColor = theme.solidCard1;
        else if (nestedDepth >= 2) {
            cardColor = nestedDepth % 2 == 0 ? theme.solidCard1 : theme.solidCard2;
        }
        GradientDrawable cardBg = rounded(cardColor, 12f);
        if (detailSelected) {
            cardBg.setStroke(Math.max(1, dp(2)), theme.primary);
        } else if (isHighContrastEnabled()) {
            cardBg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.text, 0x55));
        }
        setBackground(cardBg);
        if (model.promoted) {
            addView(smallText(HarpyI18n.t("tweet.ad", "Ad"), theme.accent, 11));
        }
        if (model.pinned) {
            addView(buildContextRow(true), marginParams(0, 0, 0, 6));
        }
        FilterState format = FilterState.current;
        if (format.showRetweets
                && (!model.retweeterName.isEmpty() || !model.retweeterHandle.isEmpty())) {
            addView(buildContextRow(false), marginParams(0, 0, 0, 6));
        }
        addView(buildHeader());
        if (!model.text.isEmpty()) {
            TextView body = text(model.text, theme.text, 16 + theme.fontDelta);
            body.setLineSpacing(0f, 1.22f);
            applyEntityColors(body);
            addView(body, marginParams(0, 6, 0, 0));
        }
        if (!model.translatedText.isEmpty()) {
            addView(buildTranslationBlock(), marginParams(0, 6, 0, 0));
        }
        java.util.List<Integer> visibleMedia = visibleMediaIndices(format);
        if (!visibleMedia.isEmpty()) {
            addView(buildMediaGrid(visibleMedia), marginParams(0, 8, 0, 0));
        }
        if (format.showPolls && model.poll != null && model.poll.choices.size() >= 2) {
            addView(buildPoll(model.poll), marginParams(0, 8, 0, 0));
        }
        if (format.showQuotes && model.quoted != null) {
            addView(buildQuoted(model.quoted), marginParams(0, 8, 0, 0));
        }
        if (format.showLinkCards && model.mediaUrls.isEmpty() && !model.previewUrl.isEmpty()) {
            LayoutParams previewParams = marginParams(0, 8, 0, 0);
            previewParams.height = dp(100);
            addView(buildPreviewCard(), previewParams);
        }
        if (!model.communityNoteSubtitle.isEmpty() || !model.communityNoteTitle.isEmpty()) {
            addView(buildCommunityNoteCard(), marginParams(0, 8, 0, 0));
        }
        if (detailMode && model.createdAtMs > 0) {
            String when = formatAbsoluteDate(model.createdAtMs);
            addView(text(when, theme.text, 16 + theme.fontDelta), marginParams(0, 8, 0, 0));
        }
        addView(buildActions(), marginParams(0, 10, 0, 0));
        if (!detailMode) {
            setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) listener.onOpenTweet(model);
                }
            });
        } else {
            setOnClickListener(null);
            setClickable(false);
        }
    }

    private View buildContextRow(boolean pinnedRow) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout iconSlot = new FrameLayout(getContext());
        iconSlot.setLayoutParams(new LayoutParams(dp(40), dp(20)));
        HarpyIcons.Icon icon = pinnedRow ? HarpyIcons.Icon.PIN : HarpyIcons.Icon.REPEAT;
        ImageView iconView = HarpyIcons.create(getContext(), icon, dp(16),
                HarpyTheme.withAlpha(theme.text, 0xCC));
        FrameLayout.LayoutParams iconParams =
                new FrameLayout.LayoutParams(dp(16), dp(16), Gravity.CENTER);
        iconSlot.addView(iconView, iconParams);
        row.addView(iconSlot);
        String label;
        if (pinnedRow) {
            label = HarpyI18n.t("tweet.pinned", "pinned");
        } else {
            String who = !model.retweeterName.isEmpty() ? model.retweeterName
                    : model.retweeterHandle;
            label = (who != null && !who.isEmpty())
                    ? HarpyI18n.tf("tweet.retweeted_by", "%s retweeted", who)
                    : HarpyI18n.t("tweet.retweeted", "retweeted");
        }
        TextView textView = text(label, HarpyTheme.withAlpha(theme.text, 0xCC), 16 + theme.fontDelta);
        textView.setSingleLine(true);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        LayoutParams lp = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = dp(16);
        row.addView(textView, lp);
        return row;
    }

    private View buildTranslationBlock() {
        return buildTranslationBlock(model.translatedText, model.translatedFromLang, 14, 16);
    }

    private View buildTranslationBlock(String translatedText, String fromLang,
                                       int headerSp, int bodySp) {
        LinearLayout box = new LinearLayout(getContext());
        box.setOrientation(VERTICAL);
        TextView header = new TextView(getContext());
        String lang = fromLang != null && !fromLang.isEmpty()
                ? fromLang
                : HarpyI18n.t("tweet.unknown_language", "unknown");
        String prefix = HarpyI18n.t("tweet.translated_from", "translated from %s");
        int marker = prefix.indexOf("%s");
        String full = marker >= 0 ? prefix.replace("%s", lang) : prefix + " " + lang;
        int start = marker >= 0 ? marker : Math.max(0, full.length() - lang.length());
        android.text.SpannableStringBuilder head =
                new android.text.SpannableStringBuilder(full);
        if (start >= 0 && start + lang.length() <= head.length()) {
            head.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                    start, start + lang.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            head.setSpan(new android.text.style.ForegroundColorSpan(theme.text),
                    start, start + lang.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        header.setText(head);
        header.setTextSize(headerSp + theme.fontDelta);
        header.setTypeface(Fonts.openSans(getContext(), false));
        header.setTextColor(theme.subtext);
        box.addView(header);
        TextView translated = text(translatedText, theme.text, bodySp + theme.fontDelta);
        translated.setLineSpacing(0f, 1.22f);
        applyEntityColors(translated);
        box.addView(translated, marginParams(0, 3, 0, 0));
        return box;
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(getContext());
        header.setOrientation(HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        ImageView avatar = new ImageView(getContext());
        int avatarSize = dp(40);
        avatar.setLayoutParams(new LayoutParams(avatarSize, avatarSize));
        avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
        makeCircular(avatar);
        if (!model.avatarUrl.isEmpty()) ImageLoader.load(model.avatarUrl, avatar, theme);
        header.addView(avatar);

        LinearLayout names = new LinearLayout(getContext());
        names.setOrientation(VERTICAL);
        LinearLayout nameRow = new LinearLayout(getContext());
        nameRow.setOrientation(HORIZONTAL);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = new TextView(getContext());
        name.setText(!model.authorName.isEmpty() ? model.authorName : model.authorHandle);
        name.setTextColor(theme.text);
        name.setTextSize(16 + theme.fontDelta);
        name.setTypeface(Fonts.openSans(getContext(), false));
        name.setSingleLine(true);
        name.setMaxWidth(dp(220));
        name.setEllipsize(TextUtils.TruncateAt.END);
        nameRow.addView(name);
        if (model.authorVerified) {
            ImageView badge = HarpyIcons.create(getContext(), HarpyIcons.Icon.VERIFIED,
                    dp(16 + theme.fontDelta), theme.accent);
            LayoutParams badgeParams = new LayoutParams(dp(16 + theme.fontDelta),
                    dp(16 + theme.fontDelta));
            badgeParams.leftMargin = dp(2);
            nameRow.addView(badge, badgeParams);
        }
        names.addView(nameRow);
        StringBuilder sub = new StringBuilder();
        if (!model.authorHandle.isEmpty()) sub.append('@').append(model.authorHandle);
        if (model.authorProtected) sub.append(" \uD83D\uDD12");
        String time = formatTime(model.createdAtMs);
        if (!time.isEmpty()) {
            if (sub.length() > 0) sub.append(" · ");
            sub.append(time);
        }
        TextView handle = text(sub.toString(), theme.text, 14 + theme.fontDelta);
        handle.setTextDirection(View.TEXT_DIRECTION_LTR);
        LayoutParams handleParams = new LayoutParams(LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT);
        handleParams.topMargin = dp(4);
        names.addView(handle, handleParams);
        LayoutParams nameParams = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        nameParams.leftMargin = dp(16);
        names.setLayoutParams(nameParams);
        header.addView(names);

        FrameLayout more = new FrameLayout(getContext());
        more.setPadding(dp(12), dp(12), dp(12), dp(12));
        ImageView moreIcon = HarpyIcons.create(
                getContext(), HarpyIcons.Icon.ELLIPSIS_VERTICAL, dp(20), theme.text);
        FrameLayout.LayoutParams moreIconParams =
                new FrameLayout.LayoutParams(dp(20), dp(20));
        moreIconParams.gravity = Gravity.CENTER;
        moreIcon.setLayoutParams(moreIconParams);
        more.addView(moreIcon, moreIconParams);
        more.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) listener.onMore(model);
            }
        });
        HarpyA11y.decorative(moreIcon);
        HarpyA11y.button(more, HarpyI18n.t("action.more", "more actions"));
        header.addView(more);

        View.OnClickListener openAuthor = new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) listener.onOpenAuthor(model);
            }
        };
        avatar.setOnClickListener(openAuthor);
        HarpyA11y.button(avatar, model.authorName != null && !model.authorName.isEmpty()
                ? model.authorName : model.authorHandle);
        names.setOnClickListener(openAuthor);
        return header;
    }

    private java.util.List<Integer> visibleMediaIndices(FilterState format) {
        java.util.List<Integer> out = new java.util.ArrayList<>();
        for (int i = 0; i < model.mediaUrls.size() && out.size() < 4; i++) {
            if (format.kindEnabled(model.mediaKind(i))) {
                out.add(Integer.valueOf(i));
            }
        }
        return out;
    }

    private View buildMediaGrid(java.util.List<Integer> visible) {
        int count = visible.size();
        if (count == 1 && !theme.cropTweetImage) {
            FrameLayout clip = new FrameLayout(getContext());
            makeRounded(clip, 12f);
            View tile = mediaTile(visible.get(0).intValue(), true);
            clip.addView(tile, new FrameLayout.LayoutParams(-1, -2));
            clip.setLayoutParams(new LayoutParams(-1, -2));
            return clip;
        }
        int height = Math.max(dp(90), mediaContentWidth() * 9 / 16);
        FrameLayout clip = new FrameLayout(getContext());
        makeRounded(clip, 12f);
        LinearLayout grid = new LinearLayout(getContext());
        grid.setOrientation(VERTICAL);
        clip.addView(grid, new FrameLayout.LayoutParams(-1, -1));

        if (count == 1) {
            grid.addView(mediaTile(visible.get(0).intValue(), false), new LayoutParams(-1, height));
        } else if (count == 2) {
            LinearLayout row = new LinearLayout(getContext());
            row.setOrientation(HORIZONTAL);
            row.addView(mediaTile(visible.get(0).intValue(), false), new LayoutParams(0, height, 1f));
            LayoutParams second = new LayoutParams(0, height, 1f);
            second.leftMargin = dp(2);
            row.addView(mediaTile(visible.get(1).intValue(), false), second);
            grid.addView(row, new LayoutParams(-1, height));
        } else if (count == 3) {
            LinearLayout row = new LinearLayout(getContext());
            row.setOrientation(HORIZONTAL);
            row.addView(mediaTile(visible.get(0).intValue(), false), new LayoutParams(0, height, 1f));
            LinearLayout right = new LinearLayout(getContext());
            right.setOrientation(VERTICAL);
            right.addView(mediaTile(visible.get(1).intValue(), false), new LayoutParams(-1, 0, 1f));
            LayoutParams second = new LayoutParams(-1, 0, 1f);
            second.topMargin = dp(2);
            right.addView(mediaTile(visible.get(2).intValue(), false), second);
            LayoutParams rightParams = new LayoutParams(0, height, 1f);
            rightParams.leftMargin = dp(2);
            row.addView(right, rightParams);
            grid.addView(row, new LayoutParams(-1, height));
        } else {
            LinearLayout.LayoutParams firstRow =
                    new LayoutParams(-1, 0, 1f);
            grid.addView(mediaRow(visible, 0, Math.min(2, count)), firstRow);
            LayoutParams secondRow = new LayoutParams(-1, 0, 1f);
            secondRow.topMargin = dp(2);
            grid.addView(mediaRow(visible, 2, count), secondRow);
        }
        LayoutParams clipParams = new LayoutParams(-1, height);
        clip.setLayoutParams(clipParams);
        return clip;
    }

    private View mediaRow(java.util.List<Integer> visible, int start, int end) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(HORIZONTAL);
        for (int i = start; i < end; i++) {
            LayoutParams params = new LayoutParams(0, -1, 1f);
            if (i > start) params.leftMargin = dp(2);
            row.addView(mediaTile(visible.get(i).intValue(), false), params);
        }
        return row;
    }

    private View mediaTile(final int index, boolean flexible) {
        FrameLayout tile = new FrameLayout(getContext());
        ImageView image = new ImageView(getContext());
        boolean singleUncropped = flexible || (model.mediaUrls.size() == 1
                && !theme.cropTweetImage);
        if (singleUncropped) {
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setAdjustViewBounds(true);
            int maxH = (int) (getResources().getDisplayMetrics().heightPixels * 0.8f);
            image.setMaxHeight(Math.max(dp(120), maxH));
            tile.addView(image, new FrameLayout.LayoutParams(-1, -2));
            tile.setBackground(rounded(theme.alternateCard, 12f));
        } else {
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            tile.addView(image, new FrameLayout.LayoutParams(-1, -1));
        }
        String displayUrl = model.mediaUrls.get(index);
        String kind = model.mediaKind(index);
        if ("gif".equals(kind) && MediaResolver.isAnimatedImageUrl(displayUrl)) {
            MediaResolver.loadAnimatedGif(displayUrl, image);
        } else {
            ImageLoader.load(displayUrl, image, theme);
        }
        // Attach inline autoplay for single GIF/Video tiles (respects wifi/dataSaver prefs).
        if (model.mediaUrls.size() == 1 && ("gif".equals(kind) || "video".equals(kind))) {
            final String playUrl = model.mediaOpenUrl(index);
            final boolean isGifMedia = "gif".equals(kind);
            if (playUrl != null && !playUrl.isEmpty()
                    && InlineMediaPlayer.shouldAutoplay(getContext(), isGifMedia)) {
                final FrameLayout autoplayTile = tile;
                final ImageView autoplayThumb = image;
                autoplayTile.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override
                    public void onViewAttachedToWindow(View v) {
                        autoplayTile.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                if (autoplayTile.isAttachedToWindow()) {
                                    InlineMediaPlayer.attachIfEligible(
                                            autoplayTile, autoplayThumb, playUrl, isGifMedia);
                                }
                            }
                        }, 180L);
                    }

                    @Override
                    public void onViewDetachedFromWindow(View v) {
                        InlineMediaPlayer.detachFromTile(autoplayTile);
                    }
                });
            }
        }
        String badge = "gif".equals(kind) ? "GIF" : ("video".equals(kind) ? "▶" : "");
        if (!badge.isEmpty()) {
            FrameLayout badgeBox = new FrameLayout(getContext());
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0x73000000);
            bg.setShape(GradientDrawable.OVAL);
            int pad = HarpySpacing.compact ? dp(8) : dp(12);
            int iconSize = HarpySpacing.compact ? dp(32) : dp(42);
            badgeBox.setBackground(bg);
            badgeBox.setPadding(pad, pad, pad, pad);
            HarpyIcons.Icon badgeIcon = badge.equals("GIF")
                    ? HarpyIcons.Icon.GIF : HarpyIcons.Icon.PLAY;
            ImageView badgeImage = HarpyIcons.create(
                    getContext(), badgeIcon, iconSize, Color.WHITE);
            badgeImage.setLayoutParams(new LayoutParams(iconSize, iconSize));
            badgeBox.addView(badgeImage);
            FrameLayout.LayoutParams badgeParams =
                    new FrameLayout.LayoutParams(-2, -2);
            badgeParams.gravity = Gravity.CENTER;
            tile.addView(badgeBox, badgeParams);
        }
        long durationMs = model.mediaDurationMs(index);
        if (durationMs > 0 && "video".equals(kind)) {
            TextView durationView = text(formatDuration(durationMs), 0xCCFFFFFF,
                    14 + theme.fontDelta);
            durationView.setBackground(rounded(0x73000000, 12f));
            durationView.setPadding(dp(6), dp(2), dp(6), dp(2));
            FrameLayout.LayoutParams durationParams =
                    new FrameLayout.LayoutParams(-2, -2);
            durationParams.gravity = Gravity.BOTTOM | Gravity.START;
            durationParams.leftMargin = dp(8);
            durationParams.bottomMargin = dp(8);
            tile.addView(durationView, durationParams);
        }
        if (("image".equals(kind) || "gif".equals(kind)) && isAlwaysShowAltTextEnabled()) {
            final String altText = model.mediaAltText(index).trim();
            if (!altText.isEmpty()) {
                TextView altBadge = text("ALT", Color.WHITE, 11 + theme.fontDelta);
                altBadge.setTypeface(Fonts.openSans(getContext(), true));
                altBadge.setBackground(rounded(0xB3000000, 6f));
                altBadge.setPadding(dp(6), dp(2), dp(6), dp(2));
                altBadge.setClickable(true);
                HarpyA11y.button(altBadge, HarpyI18n.t("compose.alt_text", "alt text"));
                altBadge.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showAltTextDialog(altText);
                    }
                });
                FrameLayout.LayoutParams altParams =
                        new FrameLayout.LayoutParams(-2, -2);
                altParams.gravity = Gravity.BOTTOM | Gravity.START;
                altParams.leftMargin = dp(8);
                altParams.bottomMargin = dp(8);
                tile.addView(altBadge, altParams);
            }
        }
        if (model.sensitive && theme.hidePossiblySensitive && !model.sensitiveRevealed) {
            final FrameLayout cover = new FrameLayout(getContext());
            cover.setBackgroundColor(theme.primary);
            ImageView eye = HarpyIcons.create(getContext(),
                    HarpyIcons.Icon.EYE_SLASH, dp(48), theme.onPrimary);
            FrameLayout.LayoutParams eyeParams =
                    new FrameLayout.LayoutParams(dp(48), dp(48), Gravity.CENTER);
            eye.setLayoutParams(eyeParams);
            cover.addView(eye);
            cover.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    model.sensitiveRevealed = true;
                    cover.setVisibility(View.GONE);
                }
            });
            tile.addView(cover, new FrameLayout.LayoutParams(-1, -1));
        }
        tile.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) listener.onMediaClick(model, index);
            }
        });
        tile.setOnLongClickListener(new OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (listener != null) listener.onMediaLongClick(model, index);
                return true;
            }
        });
        HarpyA11y.button(tile, mediaContentDescription(model, index));
        return tile;
    }

    private String mediaContentDescription(TweetModel source, int index) {
        if (source == null) return "";
        String kind = source.mediaKind(index);
        String kindLabel;
        if ("video".equals(kind)) {
            kindLabel = HarpyI18n.t("media.kind_video", "video");
        } else if ("gif".equals(kind)) {
            kindLabel = HarpyI18n.t("media.kind_gif", "GIF");
        } else {
            kindLabel = HarpyI18n.t("media.kind_image", "photo");
        }
        String who = source.authorName != null && !source.authorName.isEmpty()
                ? source.authorName
                : (source.authorHandle != null ? source.authorHandle : "");
        String description = !who.isEmpty()
                ? HarpyI18n.tf("tweet.media_by", "%s's %s", who, kindLabel)
                : kindLabel;
        String altText = source.mediaAltText(index);
        if (altText != null && !altText.trim().isEmpty()) {
            description = description + ". "
                    + HarpyI18n.tf("tweet.media_alt_text", "alt text: %s", altText.trim());
        }
        return description;
    }

    private static String formatDuration(long ms) {
        long totalSec = Math.max(0L, ms / 1000L);
        long hours = totalSec / 3600L;
        long minutes = (totalSec % 3600L) / 60L;
        long seconds = totalSec % 60L;
        if (hours > 0L) {
            return String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format(Locale.US, "%d:%02d", minutes, seconds);
    }

    private int mediaContentWidth() {
        int screen = HarpyLayout.pageContentWidthPx(getContext());
        int width = screen - dp(64);
        return width > 0 ? width : dp(320);
    }

    private View buildPreviewCard() {
        LinearLayout card = new LinearLayout(getContext());
        card.setOrientation(HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(roundedStroke(theme.divider, 12f));
        String url = model.previewUrl;
        String host = url;
        int scheme = host.indexOf("://");
        if (scheme >= 0) host = host.substring(scheme + 3);
        int slash = host.indexOf('/');
        String path = "";
        if (slash >= 0) {
            path = host.substring(slash);
            host = host.substring(0, slash);
        }
        boolean hasImage = model.previewImageUrl != null && !model.previewImageUrl.isEmpty();
        if (hasImage) {
            ImageView thumb = new ImageView(getContext());
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            makeRounded(thumb, 12f);
            card.addView(thumb, new LayoutParams(dp(100), dp(100)));
            ImageLoader.load(model.previewImageUrl, thumb, theme);
        }
        LinearLayout texts = new LinearLayout(getContext());
        texts.setOrientation(VERTICAL);
        if (hasImage) {
            texts.setPadding(dp(8), dp(8), dp(8), dp(8));
        } else {
            texts.setPadding(dp(12), dp(10), dp(12), dp(10));
        }
        String titleText = model.previewTitle != null && !model.previewTitle.isEmpty()
                ? model.previewTitle : host;
        TextView title = text(titleText, theme.text, 16 + theme.fontDelta);
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(title);
        String descText = model.previewDescription != null && !model.previewDescription.isEmpty()
                ? model.previewDescription
                : (!path.isEmpty() && path.length() > 1 ? path.substring(1) : "");
        if (!descText.isEmpty()) {
            TextView desc = text(descText, theme.text, 12 + theme.fontDelta);
            desc.setTextColor(HarpyTheme.withAlpha(theme.text, 0xE6));
            desc.setLineSpacing(0f, 1.15f);
            desc.setMaxLines(2);
            desc.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(desc, marginParams(0, 2, 0, 0));
        }
        TextView urlView = text(url, theme.subtext, 8 + theme.fontDelta);
        urlView.setSingleLine(true);
        urlView.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(urlView, marginParams(0, 4, 0, 0));
        card.addView(texts, new LayoutParams(0, -1, 1f));
        card.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                NavIntents.openLink(getContext(), model.previewUrl);
            }
        });
        return card;
    }

    private View buildCommunityNoteCard() {
        LinearLayout card = new LinearLayout(getContext());
        card.setOrientation(VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(HarpyTheme.withAlpha(theme.primary, 0x16));
        bg.setCornerRadius(dp(10));
        bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.primary, 0x55));
        card.setBackground(bg);

        LinearLayout head = new LinearLayout(getContext());
        head.setOrientation(HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        ImageView icon = HarpyIcons.create(getContext(), HarpyIcons.Icon.INFO,
                dp(15), theme.primary);
        head.addView(icon, new LayoutParams(dp(15), dp(15)));

        String titleText = !model.communityNoteTitle.isEmpty()
                ? model.communityNoteTitle
                : (!model.communityNoteShortTitle.isEmpty()
                ? model.communityNoteShortTitle
                : HarpyI18n.t("tweet.community_note", "readers added context"));
        TextView title = text(titleText, theme.text, 13 + theme.fontDelta);
        title.setTypeface(Fonts.openSans(getContext(), true));
        LayoutParams tlp = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = dp(6);
        head.addView(title, tlp);
        card.addView(head);

        if (!model.communityNoteSubtitle.isEmpty()) {
            final String noteBody = model.communityNoteSubtitle;
            final TweetModel boundModel = model;
            TextView sub = text(noteBody, theme.text, 13 + theme.fontDelta);
            sub.setLineSpacing(0f, 1.25f);
            card.addView(sub, marginParams(0, 6, 0, 0));

            final LinearLayout translatedContainer = new LinearLayout(getContext());
            translatedContainer.setOrientation(VERTICAL);
            if (boundModel.translatedCommunityNote != null
                    && !boundModel.translatedCommunityNote.isEmpty()) {
                translatedContainer.addView(buildTranslationBlock(
                        boundModel.translatedCommunityNote,
                        boundModel.translatedCommunityNoteLang, 12, 13));
                translatedContainer.setVisibility(View.VISIBLE);
            } else {
                translatedContainer.setVisibility(View.GONE);
            }
            card.addView(translatedContainer, marginParams(0, 6, 0, 0));

            final LinearLayout translateRow = new LinearLayout(getContext());
            translateRow.setOrientation(HORIZONTAL);
            translateRow.setGravity(Gravity.CENTER_VERTICAL);
            translateRow.setPadding(0, dp(4), dp(8), dp(2));
            translateRow.setClickable(true);
            ImageView trIcon = HarpyIcons.create(getContext(), HarpyIcons.Icon.TRANSLATE,
                    dp(13 + theme.fontDelta), theme.primary);
            translateRow.addView(trIcon, new LayoutParams(
                    dp(13 + theme.fontDelta), dp(13 + theme.fontDelta)));
            String translateLabel = HarpyI18n.t("tweet.translate_note", "translate note");
            TextView translateText = text(translateLabel, theme.primary, 12 + theme.fontDelta);
            LayoutParams trLabelLp = new LayoutParams(LayoutParams.WRAP_CONTENT,
                    LayoutParams.WRAP_CONTENT);
            trLabelLp.leftMargin = dp(4);
            translateRow.addView(translateText, trLabelLp);
            HarpyA11y.button(translateRow, translateLabel);

            final boolean[] loading = new boolean[]{false};
            translateRow.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (loading[0]) return;
                    if (translatedContainer.getVisibility() == View.VISIBLE) {
                        boundModel.translatedCommunityNote = "";
                        boundModel.translatedCommunityNoteLang = "";
                        translatedContainer.removeAllViews();
                        translatedContainer.setVisibility(View.GONE);
                        return;
                    }
                    loading[0] = true;
                    translateRow.setAlpha(0.55f);
                    translateRow.setEnabled(false);
                    Translator.fetch(0L, noteBody,
                            new BackendTypes.Callback<BackendTypes.TranslationResult>() {
                                @Override
                                public void onSuccess(final BackendTypes.TranslationResult result) {
                                    postToUi(new Runnable() {
                                        @Override
                                        public void run() {
                                            loading[0] = false;
                                            translateRow.setAlpha(1f);
                                            translateRow.setEnabled(true);
                                            if (result != null && !result.text.isEmpty()) {
                                                boundModel.translatedCommunityNote = result.text;
                                                boundModel.translatedCommunityNoteLang =
                                                        result.sourceLanguage != null
                                                                ? result.sourceLanguage : "";
                                                if (model != boundModel || !isAttachedToWindow()) {
                                                    return;
                                                }
                                                translatedContainer.removeAllViews();
                                                translatedContainer.addView(buildTranslationBlock(
                                                        boundModel.translatedCommunityNote,
                                                        boundModel.translatedCommunityNoteLang,
                                                        12, 13));
                                                translatedContainer.setVisibility(View.VISIBLE);
                                            } else {
                                                if (model != boundModel || !isAttachedToWindow()) {
                                                    return;
                                                }
                                                showTranslateFailedToast();
                                            }
                                        }
                                    });
                                }

                                @Override
                                public void onError(BackendTypes.Error err) {
                                    postToUi(new Runnable() {
                                        @Override
                                        public void run() {
                                            loading[0] = false;
                                            translateRow.setAlpha(1f);
                                            translateRow.setEnabled(true);
                                            if (model != boundModel || !isAttachedToWindow()) {
                                                return;
                                            }
                                            showTranslateFailedToast();
                                        }
                                    });
                                }
                            });
                }
            });
            card.addView(translateRow, marginParams(0, 4, 0, 0));
        }

        final String noteUrl = !model.communityNoteUrl.isEmpty()
                ? model.communityNoteUrl
                : (!model.communityNoteId.isEmpty()
                ? "https://x.com/i/birdwatch/n/" + model.communityNoteId : "");
        if (!noteUrl.isEmpty()) {
            card.setClickable(true);
            card.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    NavIntents.openLink(getContext(), noteUrl);
                }
            });
        }
        return card;
    }

    private View buildQuoted(final TweetModel quoted) {
        LinearLayout box = new LinearLayout(getContext());
        box.setOrientation(VERTICAL);
        box.setPadding(dp(10), dp(10), dp(10), dp(10));
        box.setBackground(roundedStroke(theme.divider, 12f));
        box.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null && quoted != null) {
                    listener.onOpenTweet(quoted);
                }
            }
        });

        LinearLayout head = new LinearLayout(getContext());
        head.setOrientation(HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null && quoted != null) {
                    listener.onOpenAuthor(quoted);
                }
            }
        });
        ImageView avatar = new ImageView(getContext());
        int avatarSize = dp(36);
        avatar.setLayoutParams(new LayoutParams(avatarSize, avatarSize));
        avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
        makeCircular(avatar);
        if (!quoted.avatarUrl.isEmpty()) ImageLoader.load(quoted.avatarUrl, avatar, theme);
        head.addView(avatar);
        LinearLayout names = new LinearLayout(getContext());
        names.setOrientation(VERTICAL);
        String author = !quoted.authorName.isEmpty() ? quoted.authorName : quoted.authorHandle;
        LinearLayout nameRow = new LinearLayout(getContext());
        nameRow.setOrientation(HORIZONTAL);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = new TextView(getContext());
        name.setText(author);
        name.setTextColor(theme.text);
        name.setTextSize(14 + theme.fontDelta);
        name.setTypeface(Fonts.openSans(getContext(), true));
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        nameRow.addView(name);
        if (quoted.authorVerified) {
            ImageView badge = HarpyIcons.create(getContext(), HarpyIcons.Icon.VERIFIED,
                    dp(14 + theme.fontDelta), theme.accent);
            LayoutParams badgeParams = new LayoutParams(dp(14 + theme.fontDelta),
                    dp(14 + theme.fontDelta));
            badgeParams.leftMargin = dp(2);
            nameRow.addView(badge, badgeParams);
        }
        names.addView(nameRow);
        StringBuilder sub = new StringBuilder();
        if (!quoted.authorHandle.isEmpty()) sub.append('@').append(quoted.authorHandle);
        String quotedTime = formatTime(quoted.createdAtMs);
        if (!quotedTime.isEmpty()) {
            if (sub.length() > 0) sub.append(" \u00B7 ");
            sub.append(quotedTime);
        }
        if (sub.length() > 0) {
            TextView handle = text(sub.toString(), theme.subtext, 12 + theme.fontDelta);
            handle.setTextDirection(View.TEXT_DIRECTION_LTR);
            names.addView(handle);
        }
        LayoutParams nameParams = new LayoutParams(0, -2, 1f);
        nameParams.leftMargin = dp(8);
        names.setLayoutParams(nameParams);
        head.addView(names);
        box.addView(head);

        if (!quoted.text.isEmpty()) {
            TextView body = text(quoted.text, theme.text, 14 + theme.fontDelta);
            body.setLineSpacing(0f, 1.2f);
            applyEntityColors(body);
            box.addView(body, marginParams(0, 6, 0, 0));
        }
        if (!quoted.translatedText.isEmpty()) {
            TextView translated = text(quoted.translatedText, theme.text, 14 + theme.fontDelta);
            translated.setLineSpacing(0f, 1.2f);
            applyEntityColors(translated);
            box.addView(translated, marginParams(0, 4, 0, 0));
        }
        if (!quoted.mediaUrls.isEmpty()) {
            box.addView(buildQuotedMedia(quoted), marginParams(0, 8, 0, 0));
        }
        return box;
    }

    private View buildQuotedMedia(final TweetModel quoted) {
        int count = Math.min(4, quoted.mediaUrls.size());
        LinearLayout container = new LinearLayout(getContext());
        container.setOrientation(VERTICAL);
        if (count == 1) {
            container.addView(quotedMediaTile(quoted, 0), new LayoutParams(-1, dp(160)));
            return container;
        }
        int rows = count <= 2 ? 1 : 2;
        int perRow = count <= 2 ? count : 2;
        int tileHeight = count <= 2 ? dp(120) : dp(96);
        for (int rowIndex = 0; rowIndex < rows; rowIndex++) {
            LinearLayout row = new LinearLayout(getContext());
            row.setOrientation(HORIZONTAL);
            for (int col = 0; col < perRow; col++) {
                int index = rowIndex * perRow + col;
                if (index >= count) break;
                LayoutParams tileParams = new LayoutParams(0, -1, 1f);
                if (col > 0) tileParams.leftMargin = dp(3);
                row.addView(quotedMediaTile(quoted, index), tileParams);
            }
            LayoutParams rowParams = new LayoutParams(-1, tileHeight);
            if (rowIndex > 0) rowParams.topMargin = dp(3);
            container.addView(row, rowParams);
        }
        return container;
    }

    private View quotedMediaTile(final TweetModel quoted, final int index) {
        ImageView image = new ImageView(getContext());
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        makeRounded(image, 8f);
        ImageLoader.load(quoted.mediaUrls.get(index), image, theme);
        image.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) listener.onMediaClick(quoted, index);
            }
        });
        HarpyA11y.button(image, mediaContentDescription(quoted, index));
        return image;
    }

    private View buildActions() {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        final View retweetItem = actionItem(HarpyIcons.Icon.REPEAT, model.retweetCount,
                model.retweeted ? theme.retweet : theme.text, null);
        HarpyA11y.button(retweetItem, model.retweeted
                ? HarpyI18n.t("action.unretweet", "unretweet")
                : HarpyI18n.t("action.retweet", "retweet"));
        retweetItem.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) listener.onRetweetMenu(model, retweetItem);
            }
        });
        row.addView(retweetItem);
        View likeItem = actionItem(model.liked ? HarpyIcons.Icon.HEART_SOLID
                        : HarpyIcons.Icon.HEART, model.likeCount,
                model.liked ? theme.favorite : theme.text, new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (listener != null) listener.onLike(model);
                    }
                });
        HarpyA11y.button(likeItem, model.liked
                ? HarpyI18n.t("action.unlike", "unlike")
                : HarpyI18n.t("action.like", "like"));
        row.addView(likeItem);
        View replyItem = actionItem(HarpyIcons.Icon.BUBBLE_LEFT, model.replyCount, theme.text,
                new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (listener == null) return;
                        if (detailMode) listener.onReply(model);
                        else listener.onOpenTweet(model);
                    }
                });
        HarpyA11y.button(replyItem, HarpyI18n.t("action.reply", "reply"));
        row.addView(replyItem);
        View spacer = new View(getContext());
        row.addView(spacer, new LayoutParams(0, 1, 1f));
        boolean activeTranslate = !model.translatedText.isEmpty();
        ImageView translate = HarpyIcons.create(getContext(), HarpyIcons.Icon.TRANSLATE,
                dp(20 + theme.fontDelta), activeTranslate ? theme.translate : theme.text);
        translate.setPadding(dp(12), dp(12), dp(12), dp(12));
        HarpyA11y.button(translate, HarpyI18n.t("action.translate", "translate"));
        translate.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) listener.onTranslate(model);
            }
        });
        row.addView(translate, new LayoutParams(LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT));
        return row;
    }

    private View actionItem(HarpyIcons.Icon icon, long count, int color,
                            OnClickListener click) {
        LinearLayout item = new LinearLayout(getContext());
        item.setOrientation(HORIZONTAL);
        item.setGravity(Gravity.CENTER);
        item.setPadding(dp(4), dp(12), dp(10), dp(12));
        ImageView image = HarpyIcons.create(getContext(),
                icon, dp(20 + theme.fontDelta), color);
        image.setLayoutParams(new LayoutParams(dp(20 + theme.fontDelta),
                dp(20 + theme.fontDelta)));
        item.addView(image);
        if (count > 0) {
            TextView label = text(compact(count), color, 16 + theme.fontDelta);
            LayoutParams labelParams = new LayoutParams(-2, -2);
            labelParams.leftMargin = dp(4);
            label.setLayoutParams(labelParams);
            item.addView(label);
        }
        item.setLayoutParams(new LayoutParams(LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT));
        item.setOnClickListener(click);
        return item;
    }

    /** Colors #hashtags, @mentions, clickable $cashtags, and clickable/long-pressable URLs. */
    private void applyEntityColors(final TextView view) {
        String value = view.getText().toString();
        android.text.SpannableStringBuilder builder =
                new android.text.SpannableStringBuilder(value);
        java.util.regex.Matcher matcher = ENTITY_PATTERN.matcher(value);
        while (matcher.find()) {
            builder.setSpan(new android.text.style.ForegroundColorSpan(theme.secondary),
                    matcher.start(), matcher.end(),
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                    matcher.start(), matcher.end(),
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        boolean hasInteractive = false;
        java.util.regex.Matcher urlMatcher = URL_PATTERN.matcher(value);
        while (urlMatcher.find()) {
            int start = urlMatcher.start();
            int end = urlMatcher.end();
            while (end > start && ".,)!?;:\"'".indexOf(value.charAt(end - 1)) >= 0) {
                end--;
            }
            if (end <= start) continue;
            String foundUrl = value.substring(start, end);
            builder.setSpan(new android.text.style.ForegroundColorSpan(theme.secondary),
                    start, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (isUnderlineLinksEnabled()) {
                builder.setSpan(new android.text.style.UnderlineSpan(),
                        start, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            builder.setSpan(new UrlSpan(foundUrl),
                    start, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            hasInteractive = true;
        }
        java.util.regex.Matcher cashtagMatcher = CASHTAG_PATTERN.matcher(value);
        while (cashtagMatcher.find()) {
            int start = cashtagMatcher.start();
            int end = cashtagMatcher.end();
            if (start > 0) {
                char prev = value.charAt(start - 1);
                if (!Character.isWhitespace(prev)
                        && (Character.isLetterOrDigit(prev) || prev == '_' || prev == '$')) {
                    continue;
                }
            }
            if (end < value.length()) {
                char next = value.charAt(end);
                if (Character.isLetterOrDigit(next) || next == '_') {
                    continue;
                }
            }
            UrlSpan[] overlappingUrls = builder.getSpans(start, end, UrlSpan.class);
            if (overlappingUrls != null && overlappingUrls.length > 0) continue;
            String cashtag = value.substring(start, end);
            builder.setSpan(new android.text.style.ForegroundColorSpan(theme.secondary),
                    start, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                    start, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (isUnderlineLinksEnabled()) {
                builder.setSpan(new android.text.style.UnderlineSpan(),
                        start, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            builder.setSpan(new SearchSpan(cashtag),
                    start, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            hasInteractive = true;
        }
        view.setText(builder);
        if (hasInteractive) {
            view.setOnTouchListener(new UrlTouchListener(view));
        } else {
            view.setOnTouchListener(null);
        }
    }

    // One prefs lookup per bind instead of one per getter call; values carry
    // the same defaults as the old per-call reads when prefs are unavailable.
    private void refreshDisplayPrefs() {
        try {
            android.content.SharedPreferences prefs = getContext()
                    .getSharedPreferences("f4t_harpy", android.content.Context.MODE_PRIVATE);
            prefHighContrast = prefs.getBoolean("highContrastMode", false);
            prefUnderlineLinks = prefs.getBoolean("underlineLinks", false);
            prefAlwaysShowAltText = prefs.getBoolean("alwaysShowAltText", true);
        } catch (Throwable ignored) {
            prefHighContrast = false;
            prefUnderlineLinks = false;
            prefAlwaysShowAltText = true;
        }
    }

    private boolean isHighContrastEnabled() {
        return prefHighContrast;
    }

    private boolean isUnderlineLinksEnabled() {
        return prefUnderlineLinks;
    }

    private boolean isAlwaysShowAltTextEnabled() {
        return prefAlwaysShowAltText;
    }

    private android.app.Activity findActivity() {
        Context ctx = getContext();
        while (ctx instanceof android.content.ContextWrapper) {
            if (ctx instanceof android.app.Activity) {
                return (android.app.Activity) ctx;
            }
            ctx = ((android.content.ContextWrapper) ctx).getBaseContext();
        }
        return null;
    }

    private void showAltTextDialog(String altText) {
        android.app.Activity activity = findActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("compose.alt_text", "alt text"))
                .message(altText)
                .negativeButton(HarpyI18n.t("common.close", "close"), null)
                .tag("f4t_alt_text")
                .show();
    }

    private void showTranslateFailedToast() {
        android.app.Activity activity = findActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        HarpyToast.show(activity, theme,
                HarpyI18n.t("tweet.translate_failed", "translation unavailable"),
                false);
    }

    private void showPollVoteFailedToast() {
        android.app.Activity activity = findActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        HarpyToast.show(activity, theme,
                HarpyI18n.t("tweet.poll_vote_failed", "couldn't submit vote"),
                false);
    }

    private void postToUi(Runnable task) {
        android.app.Activity activity = findActivity();
        if (activity != null) {
            activity.runOnUiThread(task);
        } else {
            post(task);
        }
    }

    private boolean canSwipe() {
        if (detailMode || nestedDepth != 0 || listener == null || model == null) return false;
        return !SWIPE_ACTION_NONE.equals(swipeAction(true))
                || !SWIPE_ACTION_NONE.equals(swipeAction(false));
    }

    private static final String SWIPE_ACTION_NONE = "none";
    private static final String SWIPE_ACTION_LIKE = "like";
    private static final String SWIPE_ACTION_REPLY = "reply";
    private static final String SWIPE_ACTION_RETWEET = "retweet";
    private static final String SWIPE_ACTION_MORE = "more";
    private static final String SWIPE_ACTION_OPEN = "open";
    private static final String PREF_SWIPE_RIGHT = "timelineSwipeRightAction";
    private static final String PREF_SWIPE_LEFT = "timelineSwipeLeftAction";

    private String swipeAction(boolean rightward) {
        String fallback = rightward ? SWIPE_ACTION_LIKE : SWIPE_ACTION_REPLY;
        try {
            String value = getContext().getSharedPreferences("f4t_harpy",
                    android.content.Context.MODE_PRIVATE)
                    .getString(rightward ? PREF_SWIPE_RIGHT : PREF_SWIPE_LEFT, fallback);
            if (SWIPE_ACTION_NONE.equals(value) || SWIPE_ACTION_LIKE.equals(value)
                    || SWIPE_ACTION_REPLY.equals(value) || SWIPE_ACTION_RETWEET.equals(value)
                    || SWIPE_ACTION_MORE.equals(value) || SWIPE_ACTION_OPEN.equals(value)) {
                return value;
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private void performSwipeAction(String action) {
        if (listener == null || model == null || action == null) return;
        if (SWIPE_ACTION_LIKE.equals(action)) {
            listener.onLike(model);
        } else if (SWIPE_ACTION_REPLY.equals(action)) {
            listener.onReply(model);
        } else if (SWIPE_ACTION_RETWEET.equals(action)) {
            listener.onRetweetMenu(model, this);
        } else if (SWIPE_ACTION_MORE.equals(action)) {
            listener.onMore(model);
        } else if (SWIPE_ACTION_OPEN.equals(action)) {
            listener.onOpenTweet(model);
        }
    }

    private void resetSwipe() {
        if (swipeIntercepted) {
            swipeActive = false;
            ViewParent parent = getParent();
            if (parent != null) parent.requestDisallowInterceptTouchEvent(false);
        }
        swipeTracking = false;
        swipeIntercepted = false;
    }

    private boolean checkSwipeMove(MotionEvent ev) {
        float dx = ev.getRawX() - swipeDownX;
        float dy = ev.getRawY() - swipeDownY;
        float absX = Math.abs(dx);
        float absY = Math.abs(dy);
        if (absY > touchSlop && absY > absX) {
            resetSwipe();
            return false;
        }
        if (absX > Math.max(touchSlop, dp(24)) && absX > absY * 2.6f) {
            // Only intercept when the swiped direction has an action assigned;
            // otherwise leave the gesture to the parent (tab swipe / scrolling).
            if (SWIPE_ACTION_NONE.equals(swipeAction(dx > 0f))) return false;
            if (!swipeIntercepted) {
                swipeIntercepted = true;
                swipeActive = true;
                ViewParent parent = getParent();
                if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (ev == null || !canSwipe()) {
            resetSwipe();
            return super.onInterceptTouchEvent(ev);
        }
        int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            resetSwipe();
            swipeDownX = ev.getRawX();
            swipeDownY = ev.getRawY();
            swipeTracking = true;
            return false;
        }
        if (action == MotionEvent.ACTION_POINTER_DOWN) {
            resetSwipe();
            return false;
        }
        if (action == MotionEvent.ACTION_MOVE && swipeTracking) {
            if (checkSwipeMove(ev)) {
                return true;
            }
            return false;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            resetSwipe();
            return false;
        }
        return super.onInterceptTouchEvent(ev);
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        if (ev == null || !canSwipe()) {
            resetSwipe();
            return super.onTouchEvent(ev);
        }
        int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            resetSwipe();
            swipeDownX = ev.getRawX();
            swipeDownY = ev.getRawY();
            swipeTracking = true;
            return super.onTouchEvent(ev);
        }
        if (action == MotionEvent.ACTION_POINTER_DOWN) {
            resetSwipe();
            return super.onTouchEvent(ev);
        }
        if (action == MotionEvent.ACTION_MOVE && swipeTracking) {
            checkSwipeMove(ev);
            if (swipeIntercepted) return true;
            return super.onTouchEvent(ev);
        }
        if (action == MotionEvent.ACTION_UP && swipeTracking) {
            float dx = ev.getRawX() - swipeDownX;
            float dy = ev.getRawY() - swipeDownY;
            boolean wasIntercepted = swipeIntercepted;
            resetSwipe();
            if (Math.abs(dx) > dp(72) && Math.abs(dx) > Math.abs(dy) * 2.6f) {
                String swipeCode = swipeAction(dx > 0f);
                if (!SWIPE_ACTION_NONE.equals(swipeCode)) {
                    lastSwipeHandledAtMs = android.os.SystemClock.uptimeMillis();
                    performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    performSwipeAction(swipeCode);
                    return true;
                }
            }
            if (wasIntercepted) return true;
            return super.onTouchEvent(ev);
        }
        if (action == MotionEvent.ACTION_CANCEL) {
            resetSwipe();
            return super.onTouchEvent(ev);
        }
        return super.onTouchEvent(ev);
    }

    private static final class UrlSpan {
        final String url;

        UrlSpan(String url) {
            this.url = url;
        }
    }

    private static final class SearchSpan {
        final String query;

        SearchSpan(String query) {
            this.query = query;
        }
    }

    private void openSearchQuery(Context ctx, String query) {
        if (query == null || query.isEmpty()) return;
        android.app.Activity activity = findActivity();
        if (activity instanceof HarpyActivity) {
            ((HarpyActivity) activity).onOpenTweetSearch(query);
            return;
        }
        if (ctx instanceof HarpyActivity) {
            ((HarpyActivity) ctx).onOpenTweetSearch(query);
            return;
        }
        NavIntents.openUrl(ctx, "https://x.com/search?q=" + android.net.Uri.encode(query));
    }

    /**
     * Handles single-tap (open link or search cashtag) and 500ms long-press (UrlActionsSheet
     * for URLs, fires before finger lift) while passing non-entity touches through to the card.
     */
    private final class UrlTouchListener implements View.OnTouchListener {
        private static final long LONG_PRESS_MS = 500L;
        private final TextView textView;
        private final int touchSlop;
        private String activeUrl;
        private String activeSearch;
        private float downX;
        private float downY;
        private boolean longPressed;

        private final Runnable longPressTask = new Runnable() {
            @Override
            public void run() {
                if (activeUrl == null || !textView.isAttachedToWindow()) return;
                longPressed = true;
                Context ctx = textView.getContext();
                if (ctx instanceof android.app.Activity) {
                    UrlActionsSheet.show((android.app.Activity) ctx, theme, activeUrl);
                }
            }
        };

        UrlTouchListener(TextView textView) {
            this.textView = textView;
            this.touchSlop = android.view.ViewConfiguration.get(textView.getContext())
                    .getScaledTouchSlop();
        }

        @Override
        public boolean onTouch(View v, android.view.MotionEvent event) {
            int action = event.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_DOWN) {
                String hitUrl = findUrlAt(event.getX(), event.getY());
                String hitSearch = hitUrl == null ? findSearchAt(event.getX(), event.getY()) : null;
                if (hitUrl == null && hitSearch == null) return false;
                activeUrl = hitUrl;
                activeSearch = hitSearch;
                downX = event.getX();
                downY = event.getY();
                longPressed = false;
                if (activeUrl != null) {
                    textView.postDelayed(longPressTask, LONG_PRESS_MS);
                }
                return true;
            }
            if (activeUrl == null && activeSearch == null) return false;
            if (action == android.view.MotionEvent.ACTION_MOVE) {
                float dx = Math.abs(event.getX() - downX);
                float dy = Math.abs(event.getY() - downY);
                if (dx > touchSlop || dy > touchSlop) {
                    cancelPending();
                    return false;
                }
                return true;
            }
            if (action == android.view.MotionEvent.ACTION_UP) {
                String urlToOpen = activeUrl;
                String searchToOpen = activeSearch;
                boolean wasLong = longPressed;
                cancelPending();
                if (!wasLong) {
                    if (urlToOpen != null) {
                        NavIntents.openLink(textView.getContext(), urlToOpen);
                    } else if (searchToOpen != null) {
                        openSearchQuery(textView.getContext(), searchToOpen);
                    }
                }
                return true;
            }
            if (action == android.view.MotionEvent.ACTION_CANCEL) {
                cancelPending();
                return false;
            }
            return true;
        }

        private void cancelPending() {
            textView.removeCallbacks(longPressTask);
            activeUrl = null;
            activeSearch = null;
            longPressed = false;
        }

        private String findUrlAt(float rawX, float rawY) {
            CharSequence text = textView.getText();
            if (!(text instanceof android.text.Spanned)) return null;
            android.text.Layout layout = textView.getLayout();
            if (layout == null) return null;
            int x = (int) rawX - textView.getTotalPaddingLeft() + textView.getScrollX();
            int y = (int) rawY - textView.getTotalPaddingTop() + textView.getScrollY();
            if (y < 0 || y >= layout.getHeight()) return null;
            int line = layout.getLineForVertical(y);
            if (x < layout.getLineLeft(line) || x > layout.getLineRight(line)) return null;
            int offset = layout.getOffsetForHorizontal(line, x);
            UrlSpan[] spans = ((android.text.Spanned) text)
                    .getSpans(offset, offset, UrlSpan.class);
            return spans != null && spans.length > 0 ? spans[0].url : null;
        }

        private String findSearchAt(float rawX, float rawY) {
            CharSequence text = textView.getText();
            if (!(text instanceof android.text.Spanned)) return null;
            android.text.Layout layout = textView.getLayout();
            if (layout == null) return null;
            int x = (int) rawX - textView.getTotalPaddingLeft() + textView.getScrollX();
            int y = (int) rawY - textView.getTotalPaddingTop() + textView.getScrollY();
            if (y < 0 || y >= layout.getHeight()) return null;
            int line = layout.getLineForVertical(y);
            if (x < layout.getLineLeft(line) || x > layout.getLineRight(line)) return null;
            int offset = layout.getOffsetForHorizontal(line, x);
            SearchSpan[] spans = ((android.text.Spanned) text)
                    .getSpans(offset, offset, SearchSpan.class);
            return spans != null && spans.length > 0 ? spans[0].query : null;
        }
    }

    private View buildPoll(final TweetModel.Poll poll) {
        LinearLayout container = new LinearLayout(getContext());
        container.setOrientation(VERTICAL);
        populatePoll(container, poll);
        return container;
    }

    private void populatePoll(final LinearLayout container, final TweetModel.Poll poll) {
        container.removeAllViews();
        final TweetModel boundModel = model;
        final long boundTweetId = boundModel != null ? boundModel.tweetId : 0L;
        boolean showResults = poll.showResults();
        long total = poll.totalVotes();
        long maxVotes = poll.maxVotes();

        for (int i = 0; i < poll.choices.size(); i++) {
            final int choiceIndex = i;
            final TweetModel.PollChoice choice = poll.choices.get(i);
            int percent = total > 0 ? (int) Math.round(choice.votes * 100.0 / total) : 0;
            boolean isWinner = showResults && maxVotes > 0 && choice.votes == maxVotes;
            boolean isSelected = i == poll.selectedIndex;

            FrameLayout row = new FrameLayout(getContext());
            if (showResults) {
                GradientDrawable trackBg = new GradientDrawable();
                trackBg.setColor(HarpyTheme.withAlpha(theme.text, 0x0D));
                if (isSelected) {
                    trackBg.setStroke(Math.max(1, dp(1)),
                            HarpyTheme.withAlpha(theme.primary, 0x80));
                }
                trackBg.setCornerRadius(dp(8));
                row.setBackground(trackBg);

                // Horizontal glass fill proportional to vote share.
                LinearLayout barSplit = new LinearLayout(getContext());
                barSplit.setOrientation(HORIZONTAL);
                float weight = Math.max(0.02f, percent / 100f);
                View fill = new View(getContext());
                GradientDrawable fillBg = new GradientDrawable();
                fillBg.setColor(isWinner || isSelected
                        ? HarpyTheme.withAlpha(theme.primary, 0x38)
                        : HarpyTheme.withAlpha(theme.text, 0x1A));
                fillBg.setCornerRadius(dp(8));
                fill.setBackground(fillBg);
                barSplit.addView(fill, new LayoutParams(0, LayoutParams.MATCH_PARENT, weight));
                barSplit.addView(new View(getContext()),
                        new LayoutParams(0, LayoutParams.MATCH_PARENT, Math.max(0f, 1f - weight)));
                row.addView(barSplit, new FrameLayout.LayoutParams(-1, -1));

                LinearLayout fg = new LinearLayout(getContext());
                fg.setOrientation(HORIZONTAL);
                fg.setGravity(Gravity.CENTER_VERTICAL);
                fg.setPadding(dp(12), 0, dp(12), 0);

                TextView label = new TextView(getContext());
                label.setText(isSelected ? choice.label + " \u2713" : choice.label);
                label.setTextSize(14 + theme.fontDelta);
                label.setTypeface(Fonts.openSans(getContext(), isWinner || isSelected));
                label.setTextColor(theme.text);
                label.setSingleLine(true);
                label.setEllipsize(TextUtils.TruncateAt.END);
                fg.addView(label, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

                TextView pctView = new TextView(getContext());
                pctView.setText(percent + "%");
                pctView.setTextSize(13 + theme.fontDelta);
                pctView.setTypeface(Fonts.comfortaa(getContext(), isWinner));
                pctView.setTextColor(isWinner ? theme.primary : theme.subtext);
                LayoutParams pp = new LayoutParams(-2, -2);
                pp.leftMargin = dp(8);
                fg.addView(pctView, pp);

                row.addView(fg, new FrameLayout.LayoutParams(-1, -1));
            } else {
                // Votable unvoted option: Harpy outlined capsule button.
                GradientDrawable outline = new GradientDrawable();
                outline.setColor(Color.TRANSPARENT);
                outline.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.primary, 0x66));
                outline.setCornerRadius(dp(8));
                row.setBackground(outline);

                TextView label = new TextView(getContext());
                label.setText(choice.label);
                label.setTextSize(14 + theme.fontDelta);
                label.setTypeface(Fonts.comfortaa(getContext(), false));
                label.setTextColor(theme.text);
                label.setGravity(Gravity.CENTER);
                label.setSingleLine(true);
                label.setEllipsize(TextUtils.TruncateAt.END);
                label.setPadding(dp(12), 0, dp(12), 0);
                row.addView(label, new FrameLayout.LayoutParams(-1, -1));
                HarpyA11y.button(row, choice.label);

                row.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (poll.selectedIndex >= 0 || poll.ended) return;
                        boolean canVote = poll.cardUri != null && !poll.cardUri.isEmpty()
                                && boundTweetId > 0L
                                && HarpyBackend.isReady()
                                && HarpyBackend.get().tweets() != null;
                        if (!canVote) {
                            NavIntents.openTweet(getContext(), boundModel);
                            return;
                        }
                        submitPollVote(container, boundModel, boundTweetId, poll, choiceIndex);
                    }
                });
            }

            LayoutParams rp = new LayoutParams(LayoutParams.MATCH_PARENT, dp(40));
            if (i > 0) rp.topMargin = dp(6);
            container.addView(row, rp);
        }

        // Footer metadata: "1,234 votes · final results" / "12h left"
        StringBuilder meta = new StringBuilder();
        meta.append(HarpyI18n.tf(
                total == 1 ? "tweet.poll_vote_singular" : "tweet.poll_votes",
                total == 1 ? "%s vote" : "%s votes",
                compact(total)));
        if (poll.ended) {
            meta.append(" \u00B7 ").append(HarpyI18n.t("tweet.poll_final", "final results"));
        } else if (poll.endTimeMs > 0) {
            long rem = poll.endTimeMs - System.currentTimeMillis();
            if (rem <= 0) {
                meta.append(" \u00B7 ").append(HarpyI18n.t("tweet.poll_final", "final results"));
            } else if (rem < 3_600_000L) {
                meta.append(" \u00B7 ").append(Math.max(1, rem / 60_000L)).append("m left");
            } else if (rem < 86_400_000L) {
                meta.append(" \u00B7 ").append(rem / 3_600_000L).append("h left");
            } else {
                meta.append(" \u00B7 ").append(rem / 86_400_000L).append("d left");
            }
        }
        TextView footer = smallText(meta.toString(), theme.subtext, 12);
        container.addView(footer, marginParams(2, 8, 0, 0));
    }

    private void submitPollVote(final LinearLayout container,
                                final TweetModel boundModel,
                                final long tweetId,
                                final TweetModel.Poll poll,
                                final int choiceIndex) {
        if (choiceIndex < 0 || choiceIndex >= poll.choices.size()) return;
        final int prevSelected = poll.selectedIndex;
        final TweetModel.PollChoice oldChoice = poll.choices.get(choiceIndex);
        poll.selectedIndex = choiceIndex;
        poll.choices.set(choiceIndex,
                new TweetModel.PollChoice(oldChoice.label, oldChoice.votes + 1L));
        populatePoll(container, poll);

        final String cardUri = poll.cardUri;
        final String cardName = poll.cardName != null ? poll.cardName : "";
        HarpyBackend.get().tweets().votePoll(tweetId, cardUri, cardName, choiceIndex,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                        if (Boolean.TRUE.equals(ok)) return;
                        rollbackPollVote(container, boundModel, poll,
                                choiceIndex, prevSelected, oldChoice);
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        rollbackPollVote(container, boundModel, poll,
                                choiceIndex, prevSelected, oldChoice);
                    }
                });
    }

    private void rollbackPollVote(final LinearLayout container,
                                  final TweetModel boundModel,
                                  final TweetModel.Poll poll,
                                  final int choiceIndex,
                                  final int prevSelected,
                                  final TweetModel.PollChoice oldChoice) {
        postToUi(new Runnable() {
            @Override
            public void run() {
                if (choiceIndex >= 0 && choiceIndex < poll.choices.size()) {
                    poll.choices.set(choiceIndex, oldChoice);
                }
                poll.selectedIndex = prevSelected;
                if (model == boundModel && boundModel.poll == poll
                        && container.isAttachedToWindow()) {
                    populatePoll(container, poll);
                }
                showPollVoteFailedToast();
            }
        });
    }

    private TextView text(String value, int color, int sp) {
        TextView view = new TextView(getContext());
        view.setText(value);
        view.setTextColor(color);
        view.setTextSize(sp);
        view.setTypeface(Fonts.openSans(getContext(), false));
        return view;
    }

    private TextView smallText(String value, int color, int sp) {
        return text(value, color, sp + theme.fontDelta);
    }

    private GradientDrawable rounded(int color, float radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    private GradientDrawable roundedStroke(int color, float radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.TRANSPARENT);
        drawable.setStroke(dp(1), color);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    private void makeCircular(ImageView view) {
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View target, android.graphics.Outline outline) {
                outline.setOval(0, 0, target.getWidth(), target.getHeight());
            }
        });
        view.setClipToOutline(true);
    }

    private void makeRounded(final View view, float radiusDp) {
        final int radius = dp(radiusDp);
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View target, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, target.getWidth(), target.getHeight(), radius);
            }
        });
        view.setClipToOutline(true);
    }

    private LayoutParams marginParams(int left, int top, int right, int bottom) {
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT);
        params.leftMargin = dp(left);
        params.topMargin = dp(top);
        params.rightMargin = dp(right);
        params.bottomMargin = dp(bottom);
        return params;
    }

    private int dp(float value) {
        return HarpySpacing.dp(getContext(), value);
    }

    private static String compact(long count) {
        if (count < 1000) return Long.toString(count);
        if (count < 1000000) {
            if (count < 10000) {
                return String.format(Locale.US, "%.1fK", count / 1000.0);
            }
            return Math.round(count / 1000.0) + "K";
        }
        if (count < 1000000000L) {
            if (count < 10000000L) {
                return String.format(Locale.US, "%.1fM", count / 1000000.0);
            }
            return Math.round(count / 1000000.0) + "M";
        }
        return String.format(Locale.US, "%.1fB", count / 1000000000.0);
    }

    private String formatAbsoluteDate(long millis) {
        String pattern = theme.use24Hour
                ? HarpyI18n.t("time.date_full_24h", "MMM d, yyyy \u00B7 HH:mm")
                : HarpyI18n.t("time.date_full_12h", "MMM d, yyyy \u00B7 h:mm a");
        return new SimpleDateFormat(pattern, Locale.US).format(new Date(millis));
    }

    private String formatTime(long millis) {
        if (millis <= 0) return "";
        if (theme.showAbsoluteTime) {
            return formatAbsoluteDate(millis);
        }
        long diff = System.currentTimeMillis() - millis;
        if (diff < 60_000) return HarpyI18n.t("time.now", "now");
        if (diff < 3_600_000) {
            return HarpyI18n.tf("time.minutes_short", "%dm",
                    Long.valueOf(diff / 60_000));
        }
        if (diff < 86_400_000) {
            return HarpyI18n.tf("time.hours_short", "%dh",
                    Long.valueOf(diff / 3_600_000));
        }
        if (diff < 7 * 86_400_000L) {
            return HarpyI18n.tf("time.days_short", "%dd",
                    Long.valueOf(diff / 86_400_000L));
        }
        return new SimpleDateFormat(
                HarpyI18n.t("time.date_short", "MMM d"), Locale.US)
                .format(new Date(millis));
    }
}
