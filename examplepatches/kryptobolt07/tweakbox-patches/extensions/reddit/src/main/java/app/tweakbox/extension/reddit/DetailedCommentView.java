package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.attribute;
import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;
import static app.tweakbox.extension.reddit.ChatSearchUi.resource;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.MetricAffectingSpan;
import android.text.style.QuoteSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.URLSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Post-card-matched header, reply context, formatted markdown body, and optional media preview for a profile comment
 * card (I12–I13). Uses Reddit's bundled feed Roboto font family and Post header layout (24 dp community icon,
 * r/Subreddit, trailing ⋮ overflow top-right, post title below); the collapsed Post-style action bar below is rendered
 * with Reddit's native Compose VoteButtonGroup and ContentActionButton components, followed by Reddit's native
 * own-comment insights row.
 */
final class DetailedCommentView extends LinearLayout {
    /** The text and media start where the title does, past the community icon and its gap. */
    static final int ICON = 24, ICON_GAP = 8, INDENT = ICON + ICON_GAP;
    /** The body stands further from the reply line than that line does from the title. */
    static final int TITLE_TO_REPLY = 3, REPLY_TO_BODY = 14;

    private static volatile Typeface fontRegular;
    private static volatile Typeface fontSemiBold;
    private static volatile Typeface fontBold;
    private static volatile Typeface fontItalic;
    private static volatile Typeface fontBoldItalic;
    private static volatile Typeface fontMono;
    private static volatile boolean fontsLoaded;

    private final NameIcon communityIcon;
    private final android.graphics.drawable.Drawable communityDefault, profileDefault;
    private final TextView headerLineView;
    private final ImageView badgeView;
    private final TextView replyContextView;
    private final TextView bodyView;
    private final FrameLayout mediaFrame;
    private final ImageView mediaView;
    private final TextView mediaBadgeView;

    private final Typeface regularFace;
    private final Typeface semiBoldFace;
    private final Typeface boldFace;
    private final Typeface italicFace;
    private final Typeface boldItalicFace;
    private final Typeface monoFace;
    private final int tone1;
    private final int tone2;
    private final int lineColor;
    private final int fieldColor;
    private final int opColor;
    private final int linkColor;
    private final String opLabel;

    private String boundKey;
    private String boundMediaUrl;
    private int subredditSpanEnd;
    private Runnable openThread;
    private Runnable openCommunity;
    private Runnable openMore;
    private float headerDownX;
    private float headerDownY;
    private float downX;
    private float downY;

    DetailedCommentView(Context context) {
        super(context);
        setOrientation(VERTICAL);
        setPaddingRelative(dp(context, 12), dp(context, 10), 0, 0);

        loadFonts(context);
        regularFace = fontRegular;
        semiBoldFace = fontSemiBold;
        boldFace = fontBold;
        italicFace = fontItalic;
        boldItalicFace = fontBoldItalic;
        monoFace = fontMono;

        tone1 = color(context, "rdt_ds_color_tone1");
        tone2 = color(context, "rdt_ds_color_tone2");
        lineColor = color(context, "rdt_line_color");
        fieldColor = color(context, "rdt_field_color");
        opColor = optionalColor(context, "rdt_ds_color_primary", Color.parseColor("#0045AC"));
        linkColor = optionalColor(context, "rdt_link_text_color", opColor);
        communityDefault = NameIcon.community(context);
        profileDefault = NameIcon.plain(context, "icon_user_fill");
        opLabel = optionalString(context, "tag_label_op", "OP");

        // 1. Header row: community icon, then "r/Subreddit • post title" over the reply line, then the badge and ⋮.
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(HORIZONTAL);
        header.setGravity(Gravity.TOP);

        communityIcon = new NameIcon(context);
        communityIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        communityIcon.setOnClickListener(v -> {
            if (openCommunity != null) openCommunity.run();
        });
        header.addView(communityIcon, new LayoutParams(dp(context, ICON), dp(context, ICON)));

        LinearLayout lines = new LinearLayout(context);
        lines.setOrientation(VERTICAL);
        LayoutParams linesParams = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        linesParams.setMarginStart(dp(context, ICON_GAP));
        header.addView(lines, linesParams);

        headerLineView = makeTextView(context, regularFace, 13f, tone1);
        headerLineView.setLineSpacing(dp(context, 2), 1f);
        headerLineView.setMaxLines(2);
        headerLineView.setEllipsize(TextUtils.TruncateAt.END);
        headerLineView.setMinHeight(dp(context, ICON));
        headerLineView.setGravity(Gravity.CENTER_VERTICAL);
        headerLineView.setOnTouchListener(this::handleHeaderTouch);
        headerLineView.setOnClickListener(this::handleHeaderClick);
        lines.addView(headerLineView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        // 2. Reply line: "author [OP] replied to parent · 7d" or "author commented · 7d"
        replyContextView = makeTextView(context, regularFace, 12f, tone2);
        replyContextView.setLineSpacing(dp(context, 2), 1f);
        replyContextView.setMaxLines(2);
        replyContextView.setEllipsize(TextUtils.TruncateAt.END);
        replyContextView.setOnClickListener(v -> {
            if (openThread != null) openThread.run();
        });
        LayoutParams replyParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        replyParams.topMargin = dp(context, TITLE_TO_REPLY);
        lines.addView(replyContextView, replyParams);

        badgeView = new ImageView(context);
        badgeView.setColorFilter(tone2);
        badgeView.setVisibility(GONE);
        LayoutParams badgeParams = new LayoutParams(dp(context, 14), dp(context, 14));
        badgeParams.topMargin = dp(context, 5);
        badgeParams.setMarginStart(dp(context, 6));
        header.addView(badgeView, badgeParams);

        // The ⋮ stays level with the icon while its touch area reaches down beside the reply line.
        ImageView moreButton = new ImageView(context);
        moreButton.setImageResource(icon(context, "icon_overflow_vertical"));
        moreButton.setColorFilter(tone1);
        moreButton.setScaleType(ImageView.ScaleType.CENTER);
        moreButton.setPadding(0, 0, 0, dp(context, 40 - ICON));
        moreButton.setBackgroundResource(attribute(context, android.R.attr.selectableItemBackgroundBorderless));
        moreButton.setContentDescription(RecoveryInterceptor.label("comment_more"));
        moreButton.setOnClickListener(v -> {
            if (openMore != null) openMore.run();
        });
        header.addView(moreButton, new LayoutParams(dp(context, 40), dp(context, 40)));

        addView(header, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        int textEndMargin = dp(context, 12), indent = dp(context, INDENT);

        // 3. Full untruncated comment body (exact Post body size 14 sp / 20 sp line height)
        bodyView = makeTextView(context, regularFace, 14f, tone1);
        bodyView.setLineSpacing(dp(context, 4), 1f);
        bodyView.setOnTouchListener(this::handleBodyTouch);
        bodyView.setOnClickListener(this::handleBodyClick);
        LayoutParams bodyParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        bodyParams.topMargin = dp(context, REPLY_TO_BODY);
        bodyParams.setMarginStart(indent);
        bodyParams.setMarginEnd(textEndMargin);
        addView(bodyView, bodyParams);

        // 4. Optional inline image / GIF / video thumbnail preview with aspect ratio and type badge
        mediaFrame = new FrameLayout(context);
        mediaFrame.setBackgroundColor(fieldColor);
        final float radius = dp(context, 12);
        mediaFrame.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
        mediaFrame.setClipToOutline(true);
        mediaFrame.setVisibility(GONE);
        mediaFrame.setOnClickListener(v -> {
            if (openThread != null) openThread.run();
        });

        mediaView = new ImageView(context);
        mediaView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        mediaFrame.addView(mediaView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        mediaBadgeView = makeTextView(context, semiBoldFace, 11f, Color.WHITE);
        mediaBadgeView.setPaddingRelative(dp(context, 8), dp(context, 3), dp(context, 8), dp(context, 3));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(dp(context, 10));
        badgeBg.setColor(Color.argb(0xB3, 0, 0, 0));
        mediaBadgeView.setBackground(badgeBg);
        mediaBadgeView.setVisibility(GONE);
        FrameLayout.LayoutParams mediaBadgeParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.START);
        mediaBadgeParams.setMargins(dp(context, 8), 0, 0, dp(context, 8));
        mediaFrame.addView(mediaBadgeView, mediaBadgeParams);

        LayoutParams mediaParams = new LayoutParams(LayoutParams.MATCH_PARENT, dp(context, 180));
        mediaParams.topMargin = dp(context, 8);
        mediaParams.setMarginStart(indent);
        mediaParams.setMarginEnd(textEndMargin);
        addView(mediaFrame, mediaParams);

        setOnClickListener(v -> {
            if (openThread != null) openThread.run();
        });
    }

    void bind(CommentCardModel next, Runnable onOpenThread, Runnable onOpenCommunity, Runnable onOpenMore) {
        this.openThread = onOpenThread;
        this.openCommunity = onOpenCommunity;
        this.openMore = onOpenMore;

        String mediaUrl = next.mediaUrl == null ? "" : next.mediaUrl;
        boolean hasMedia = !mediaUrl.isEmpty();

        String key = next.commentId + "|" + next.postId + "|" + next.isOP + "|" + next.topLevel + "|"
                + (next.author == null ? "" : next.author) + "|"
                + (next.parentAuthor == null ? "" : next.parentAuthor) + "|"
                + (next.bodyMarkdown == null ? "" : next.bodyMarkdown.length()) + "|"
                + next.subreddit + "|" + (next.subredditIcon == null ? "" : next.subredditIcon) + "|"
                + mediaUrl + "|" + next.mediaKind + "|" + next.mediaCount;
        if (key.equals(boundKey)) return;
        boundKey = key;

        // A post in a profile is headed by its account, as in Reddit's own feeds.
        boolean profile = ArchiveModel.profileOwner(next.subreddit) != null;
        String subLabel = next.subreddit.isEmpty() ? "" : ArchiveModel.prefixed(next.subreddit);
        String title = next.postTitle == null ? "" : next.postTitle.trim();
        subredditSpanEnd = subLabel.length();
        SpannableStringBuilder headerLine = new SpannableStringBuilder();
        if (!subLabel.isEmpty()) {
            headerLine.append(subLabel);
            headerLine.setSpan(new FontSpan(semiBoldFace), 0, subLabel.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            headerLine.setSpan(new ForegroundColorSpan(tone1), 0, subLabel.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if (!title.isEmpty()) {
            if (headerLine.length() > 0) {
                int dotStart = headerLine.length();
                headerLine.append(" \u2022 ");
                headerLine.setSpan(new ForegroundColorSpan(tone2), dotStart, headerLine.length(),
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            headerLine.append(title);
        }
        headerLineView.setText(headerLine);
        headerLineView.setVisibility(headerLine.length() == 0 ? GONE : VISIBLE);

        communityIcon.bind(next.subredditIcon, profile ? profileDefault : communityDefault);

        ActivityBadges.Kind kind = ActivityBadges.of(next.commentId);
        if (kind == null) {
            badgeView.setVisibility(GONE);
        } else {
            badgeView.setImageResource(icon(getContext(), badgeDrawable(kind)));
            badgeView.setContentDescription(RecoveryInterceptor.label(badgeLabel(kind)));
            badgeView.setVisibility(VISIBLE);
        }

        CommentMarkdown.ReplyParts parts = CommentMarkdown.replyParts(
                next.author, next.isOP, next.parentAuthor, next.topLevel, next.timePosted,
                RecoveryInterceptor.label("comment_replied_to"),
                RecoveryInterceptor.label("comment_commented"), opLabel);
        if (parts.text.isEmpty()) {
            replyContextView.setVisibility(GONE);
        } else {
            replyContextView.setText(renderReplyContext(parts));
            replyContextView.setVisibility(VISIBLE);
        }

        CharSequence renderedBody = renderMarkdown(next.bodyMarkdown, hasMedia);
        if (renderedBody.length() == 0) {
            bodyView.setText("");
            bodyView.setVisibility(GONE);
        } else {
            bodyView.setText(renderedBody);
            bodyView.setVisibility(VISIBLE);
        }

        if (!hasMedia) {
            mediaFrame.setVisibility(GONE);
            mediaBadgeView.setVisibility(GONE);
            if (boundMediaUrl != null && !boundMediaUrl.isEmpty()) {
                boundMediaUrl = "";
                ChatPeople.cancelImage(mediaView);
            }
        } else {
            Context ctx = getContext();
            int screenWidth = Math.max(dp(ctx, 200), ctx.getResources().getDisplayMetrics().widthPixels - dp(ctx, 24 + INDENT));
            int targetHeight = CommentProjection.computeMediaHeight(
                    next.mediaWidth, next.mediaHeight, screenWidth, dp(ctx, 120), dp(ctx, 260), dp(ctx, 180));
            LayoutParams params = (LayoutParams) mediaFrame.getLayoutParams();
            if (params.height != targetHeight) {
                params.height = targetHeight;
                mediaFrame.setLayoutParams(params);
            }
            String badge = CommentProjection.mediaBadgeLabel(next.mediaKind, next.mediaCount);
            if (badge == null) {
                mediaBadgeView.setVisibility(GONE);
            } else {
                mediaBadgeView.setText(badge);
                mediaBadgeView.setVisibility(VISIBLE);
            }
            mediaFrame.setVisibility(VISIBLE);
            if (!mediaUrl.equals(boundMediaUrl)) {
                boundMediaUrl = mediaUrl;
                ImageView.ScaleType scale = CommentProjection.shouldFitCenter(next.mediaWidth, next.mediaHeight)
                        ? ImageView.ScaleType.FIT_CENTER : ImageView.ScaleType.CENTER_CROP;
                ChatPeople.bindMedia(mediaView, null, mediaUrl, dp(ctx, 480), scale);
            }
        }
    }

    private CharSequence renderReplyContext(CommentMarkdown.ReplyParts parts) {
        SpannableStringBuilder ssb = new SpannableStringBuilder(parts.text);
        if (parts.authorStart >= 0 && parts.authorEnd <= ssb.length()) {
            ssb.setSpan(new FontSpan(semiBoldFace), parts.authorStart, parts.authorEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ssb.setSpan(new ForegroundColorSpan(tone1), parts.authorStart, parts.authorEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if (parts.opStart >= 0 && parts.opEnd <= ssb.length()) {
            ssb.setSpan(new FontSpan(boldFace), parts.opStart, parts.opEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ssb.setSpan(new ForegroundColorSpan(opColor), parts.opStart, parts.opEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if (parts.parentStart >= 0 && parts.parentEnd <= ssb.length()) {
            ssb.setSpan(new FontSpan(semiBoldFace), parts.parentStart, parts.parentEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ssb.setSpan(new ForegroundColorSpan(parts.parentDeleted ? tone2 : tone1),
                    parts.parentStart, parts.parentEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return ssb;
    }

    private boolean handleHeaderTouch(View view, MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            headerDownX = event.getX();
            headerDownY = event.getY();
        }
        return false;
    }

    private void handleHeaderClick(View view) {
        if (subredditSpanEnd > 0) {
            Layout layout = headerLineView.getLayout();
            if (layout != null) {
                int x = Math.round(headerDownX) - headerLineView.getTotalPaddingLeft() + headerLineView.getScrollX();
                int y = Math.round(headerDownY) - headerLineView.getTotalPaddingTop() + headerLineView.getScrollY();
                if (y >= 0 && y <= layout.getHeight()) {
                    int line = layout.getLineForVertical(y);
                    int offset = layout.getOffsetForHorizontal(line, x);
                    if (offset < subredditSpanEnd) {
                        if (openCommunity != null) openCommunity.run();
                        return;
                    }
                }
            }
        }
        if (openThread != null) openThread.run();
    }

    private boolean handleBodyTouch(View view, MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            downX = event.getX();
            downY = event.getY();
        }
        return false;
    }

    private void handleBodyClick(View view) {
        CharSequence text = bodyView.getText();
        if (text instanceof Spanned) {
            Layout layout = bodyView.getLayout();
            if (layout != null) {
                int x = Math.round(downX) - bodyView.getTotalPaddingLeft() + bodyView.getScrollX();
                int y = Math.round(downY) - bodyView.getTotalPaddingTop() + bodyView.getScrollY();
                if (y >= 0 && y <= layout.getHeight()) {
                    int line = layout.getLineForVertical(y);
                    int offset = layout.getOffsetForHorizontal(line, x);
                    URLSpan[] links = ((Spanned) text).getSpans(offset, offset, URLSpan.class);
                    if (links.length > 0) {
                        links[0].onClick(bodyView);
                        return;
                    }
                }
            }
        }
        if (openThread != null) openThread.run();
    }

    private CharSequence renderMarkdown(String raw, boolean stripMediaTokens) {
        CommentMarkdown.Parsed parsed = CommentMarkdown.parse(raw, stripMediaTokens);
        if (parsed.spans.isEmpty()) return parsed.text;
        SpannableStringBuilder ssb = new SpannableStringBuilder(parsed.text);
        for (CommentMarkdown.Span span : parsed.spans) {
            int start = span.start;
            int end = span.end;
            if (start < 0 || end > ssb.length() || end <= start) continue;
            switch (span.kind) {
                case BOLD:
                    ssb.setSpan(new FontSpan(boldFace), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    break;
                case ITALIC:
                    ssb.setSpan(new FontSpan(italicFace), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    break;
                case BOLD_ITALIC:
                    ssb.setSpan(new FontSpan(boldItalicFace), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    break;
                case STRIKE:
                    ssb.setSpan(new android.text.style.StrikethroughSpan(), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    break;
                case SPOILER:
                    // Covered. Opening the comment shows Reddit's own spoiler, which a tap reveals.
                    ssb.setSpan(new ForegroundColorSpan(tone2), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    ssb.setSpan(new BackgroundColorSpan(tone2), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    break;
                case CODE:
                case CODE_BLOCK:
                    ssb.setSpan(new FontSpan(monoFace), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    ssb.setSpan(new BackgroundColorSpan(fieldColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    break;
                case QUOTE:
                    ssb.setSpan(new QuoteSpan(lineColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    ssb.setSpan(new ForegroundColorSpan(tone2), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    break;
                case HEADING:
                    ssb.setSpan(new FontSpan(boldFace), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    ssb.setSpan(new RelativeSizeSpan(1.08f), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    break;
                case LINK:
                    if (span.url != null) {
                        ssb.setSpan(new URLSpan(span.url), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        ssb.setSpan(new ForegroundColorSpan(linkColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    }
                    break;
                default:
                    break;
            }
        }
        return ssb;
    }

    private static TextView makeTextView(Context context, Typeface face, float sp, int textColor) {
        TextView view = new TextView(context);
        view.setTypeface(face);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(textColor);
        view.setIncludeFontPadding(false);
        return view;
    }

    private static void loadFonts(Context context) {
        if (fontsLoaded) return;
        // Reddit's Compose feed typography uses its bundled Roboto font family (not Reddit Sans display fonts).
        Typeface reg = loadFont(context, "roboto_regular", Typeface.SANS_SERIF);
        Typeface semi = loadFont(context, "roboto_semi_bold", Typeface.create(reg, Typeface.BOLD));
        Typeface bold = loadFont(context, "roboto_bold", semi);
        Typeface ital = loadFont(context, "roboto_italic", Typeface.create(reg, Typeface.ITALIC));
        Typeface boldItal = loadFont(context, "roboto_bold_italic", Typeface.create(bold, Typeface.ITALIC));
        Typeface mono = loadFont(context, "roboto_mono_regular", Typeface.MONOSPACE);
        fontRegular = reg;
        fontSemiBold = semi;
        fontBold = bold;
        fontItalic = ital;
        fontBoldItalic = boldItal;
        fontMono = mono;
        fontsLoaded = true;
    }

    static Typeface loadFont(Context context, String name, Typeface fallback) {
        try {
            int id = context.getResources().getIdentifier(name, "font", context.getPackageName());
            if (id != 0) {
                Typeface loaded = context.getResources().getFont(id);
                if (loaded != null) return loaded;
            }
        } catch (RuntimeException ignored) {
            // Fall back cleanly if the resource is missing.
        }
        return fallback;
    }

    private static int optionalColor(Context context, String attrName, int fallback) {
        try {
            return color(context, attrName);
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private static String optionalString(Context context, String name, String fallback) {
        try {
            int id = resource(context, "string", name);
            String value = context.getString(id);
            return value.isEmpty() ? fallback : value;
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private static final class FontSpan extends MetricAffectingSpan {
        private final Typeface face;

        FontSpan(Typeface face) {
            this.face = face;
        }

        @Override
        public void updateDrawState(TextPaint ds) {
            ds.setTypeface(face);
        }

        @Override
        public void updateMeasureState(TextPaint paint) {
            paint.setTypeface(face);
        }
    }

    private static String badgeDrawable(ActivityBadges.Kind kind) {
        switch (kind) {
            case HIDDEN: return "icon_hide";
            case REMOVED: return "icon_remove";
            case DELETED: return "icon_delete";
            default: return "icon_archive";
        }
    }

    private static String badgeLabel(ActivityBadges.Kind kind) {
        switch (kind) {
            case HIDDEN: return "hidden";
            case REMOVED:
            case DELETED: return "removed";
            default: return "recovered_marker";
        }
    }
}
