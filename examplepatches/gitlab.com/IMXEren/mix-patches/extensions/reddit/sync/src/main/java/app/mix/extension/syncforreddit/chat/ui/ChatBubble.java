/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.ui;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Html;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.LineHeightSpan;
import android.text.style.URLSpan;

import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Map;

import app.mix.extension.reddit.Diagnostics;
import app.mix.extension.syncforreddit.chat.data.ChatImages;
import app.mix.extension.syncforreddit.chat.data.ChatReactions;
import app.mix.extension.syncforreddit.chat.data.ChatRepository;
import app.mix.extension.syncforreddit.settings.SettingsUiBridge;

/** A full-width transcript row grouped by sender, like Reddit's native conversation. */
final class ChatBubble {
    private static final String LOG_TAG = "MixChatFormat";
    private static final int AVATAR_DP = 32;
    private static final int GUTTER_DP = 12;
    private static final int SWIPE_REPLY_DP = 56;

    private static final int REACTION_DP = 18;
    private static final int MEDIA_DP = 240;
    private static final int STICKER_DP = 120;
    private static final float MAX_WIDTH_SHARE = 0.72f;
    private static final float BUBBLE_RADIUS_DP = 8;
    private static final float TAIL_RADIUS_DP = 2;
    private static final int SWIPE_START_DP = 16;
    private static final float SELECTED_TINT = 0.18f;
    private static final float OWN_TINT = 0.3f;
    private static final float QUOTE_TINT = 0.4f;
    private static final int QUOTE_STRIPE_DP = 4;
    private static final int QUOTE_GAP_DP = 8;
    private static final int QUOTE_VERTICAL_GAP_DP = 6;
    /** Sync's own image viewer, which shows the media with Glide like any linked image. */
    private static final String IMAGE_VIEWER = "com.laurencedawson.reddit_sync.ui.activities.media.SingleImageActivity";

    /** Adds or removes the user's reaction with [key]. */
    interface Reacting {
        void toggle(String key);
    }

    private ChatBubble() {}

    /**
     * A message bubble: the user's own on the right in an accent tint, others on the left with the
     * sender's avatar beside the first of a run. The sender's name opens their profile.
     */
    static View create(Context context, ChatRepository.Message message, String quoted, boolean firstInGroup,
                       Runnable reply, Runnable actions, Reacting reacting) {
        return create(context, message, quoted, firstInGroup, reply, actions, reacting, null, false, null);
    }

    /**
     * [tap], when set, makes a tap toggle the message's selection, shown by [selected]. [openQuoted], when
     * set, makes a tap on the quoted message go to it.
     */
    static View create(Context context, ChatRepository.Message message, String quoted, boolean firstInGroup,
                       Runnable reply, Runnable actions, Reacting reacting, Runnable tap, boolean selected,
                       Runnable openQuoted) {
        boolean mine = message.mine;
        LinearLayout row = new LinearLayout(context);
        row.setGravity(mine ? Gravity.END : Gravity.START);
        row.setPadding(Chat.dp(context, 12), Chat.dp(context, firstInGroup ? 8 : 2),
                Chat.dp(context, 12), Chat.dp(context, 2));
        if (!mine) {
            if (firstInGroup) {
                ChatAvatar avatar = new ChatAvatar(context, AVATAR_DP);
                avatar.bind(message.senderName, message.avatar, message.sender);
                if (tap == null) avatar.setOnClickListener(view -> Chat.openProfile(context, message.senderName));
                row.addView(avatar, new LinearLayout.LayoutParams(Chat.dp(context, AVATAR_DP),
                        Chat.dp(context, AVATAR_DP)));
            } else {
                row.addView(new View(context), new LinearLayout.LayoutParams(Chat.dp(context, AVATAR_DP), 1));
            }
        }
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(mine ? Gravity.END : Gravity.START);
        LinearLayout.LayoutParams columnParams = new LinearLayout.LayoutParams(-2, -2);
        if (!mine) columnParams.setMarginStart(Chat.dp(context, GUTTER_DP));
        row.addView(column, columnParams);

        int maxWidth = Math.round(context.getResources().getDisplayMetrics().widthPixels * MAX_WIDTH_SHARE);
        boolean sticker = message.media != null && message.media.sticker;
        android.text.Spannable text = messageText(message);
        boolean divider = message.media == null && text.getSpans(0, text.length(), ChatRichText.Divider.class).length != 0;
        LinearLayout bubble = divider ? new DividerBubble(context) : new LinearLayout(context);
        bubble.setOrientation(LinearLayout.VERTICAL);
        int inset = Chat.dp(context, message.media != null ? 4 : 10);
        bubble.setPadding(inset, Chat.dp(context, message.media != null ? 4 : 6), inset, Chat.dp(context, 4));
        if (!sticker) bubble.setBackground(shape(context, mine ? ownFill(context) : Chat.raised(context), mine,
                firstInGroup));
        column.addView(bubble, new LinearLayout.LayoutParams(-2, -2));

        if (firstInGroup && !mine) {
            TextView sender = Chat.line(context, 13, Typeface.BOLD);
            sender.setText(message.senderName);
            sender.setTextColor(Chat.accent(context));
            sender.setMaxWidth(maxWidth);
            if (tap == null) sender.setOnClickListener(view -> Chat.openProfile(context, message.senderName));
            sender.setPadding(message.media != null ? Chat.dp(context, 6) : 0, 0, 0, Chat.dp(context, 2));
            bubble.addView(sender, wrap());
        }
        View quote = null;
        if (message.replyId != null && !message.replyId.isEmpty()) {
            quote = quote(context, quoted, tap == null ? openQuoted : null);
            bubble.addView(quote, wrap());
        }

        TextView body = Chat.text(context, 15, Typeface.NORMAL);
        body.setLineSpacing(Chat.dp(context, 2), 1f);
        body.setLinkTextColor(Chat.accent(context));
        body.setMaxWidth(maxWidth);
        // A quote often arrives as one span per paragraph. Merged, the gap goes only around the whole block.
        android.text.style.QuoteSpan[] quotes = text.getSpans(0, text.length(), android.text.style.QuoteSpan.class);
        java.util.Arrays.sort(quotes, (a, b) -> Integer.compare(text.getSpanStart(a), text.getSpanStart(b)));
        int blockStart = -1;
        int blockEnd = -1;
        for (android.text.style.QuoteSpan span : quotes) {
            int start = text.getSpanStart(span);
            int end = text.getSpanEnd(span);
            text.removeSpan(span);
            if (blockStart >= 0 && (start <= blockEnd
                    || text.subSequence(blockEnd, start).toString().trim().isEmpty())) {
                blockEnd = Math.max(blockEnd, end);
                continue;
            }
            if (blockStart >= 0) quoteBlock(context, text, blockStart, blockEnd);
            blockStart = start;
            blockEnd = end;
        }
        if (blockStart >= 0) quoteBlock(context, text, blockStart, blockEnd);
        body.setText(linked(text));
        body.setMovementMethod(TapLinks.INSTANCE);
        View content = message.media != null ? media(context, message.media) : body;
        if (content == body) bubble.addView(body, wrap());
        else bubble.addView(content);
        if (divider) ((DividerBubble) bubble).body = body;

        TextView time = Chat.line(context, 11, Typeface.NORMAL);
        time.setTextColor(Chat.secondaryText(context));
        time.setText(Chat.clock(context, message.timestamp));
        LinearLayout.LayoutParams timeParams = new LinearLayout.LayoutParams(-2, -2);
        timeParams.gravity = Gravity.END;
        if (message.media != null) timeParams.setMarginEnd(Chat.dp(context, 6));
        bubble.addView(time, timeParams);

        // While selecting, a tap only selects, so it can't react by landing on a reaction.
        if (!message.reactions.isEmpty()) column.addView(reactions(context, message, tap == null ? reacting : null));

        if (tap != null) {
            // While selecting, a tap anywhere on the message toggles it instead of acting on it.
            View.OnClickListener select = view -> tap.run();
            row.setOnClickListener(select);
            bubble.setOnClickListener(select);
            content.setOnClickListener(select);
            if (content == body) body.setMovementMethod(null);
            if (quote != null) {
                quote.setOnClickListener(select);
                ((android.view.ViewGroup) quote).getChildAt(1).setOnClickListener(select);
            }
        } else if (actions != null) {
            View.OnLongClickListener press = view -> {
                actions.run();
                return true;
            };
            row.setOnLongClickListener(press);
            bubble.setOnLongClickListener(press);
            content.setOnLongClickListener(press);
            if (quote != null) {
                quote.setOnLongClickListener(press);
                ((android.view.ViewGroup) quote).getChildAt(1).setOnLongClickListener(press);
            }
        }
        if (selected) row.setBackgroundColor(Chat.blend(Chat.background(context), Chat.accent(context), SELECTED_TINT));
        return reply == null || tap != null ? row : new SwipeReply(context, row, reply);
    }

    /**
     * Bubble parts size to their content. A vertical LinearLayout's default is to fill its width,
     * which inside a bubble that wraps its content squeezes text into a narrow column.
     */
    private static LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(-2, -2);
    }

    /**
     * A softly rounded bubble. Like WhatsApp, the first of a run has a squarer top corner on the
     * sender's side, pointing at who sent it.
     */
    private static android.graphics.drawable.GradientDrawable shape(Context context, int color, boolean mine,
                                                                  boolean first) {
        float round = Chat.dp(context, BUBBLE_RADIUS_DP);
        float tail = first ? Chat.dp(context, TAIL_RADIUS_DP) : round;
        float topLeft = mine ? round : tail;
        float topRight = mine ? tail : round;
        android.graphics.drawable.GradientDrawable shape = new android.graphics.drawable.GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadii(new float[]{topLeft, topLeft, topRight, topRight, round, round, round, round});
        return shape;
    }

    /** The user's own bubbles: the window colour tinted toward the palette's accent. */
    private static int ownFill(Context context) {
        return Chat.blend(Chat.background(context), Chat.accent(context), OWN_TINT);
    }

    /**
     * Makes bare addresses clickable too. Linkify would drop the formatted body's own anchors, so
     * addresses are linked only where no anchor already covers them.
     */
    private static android.text.Spannable linked(android.text.Spannable text) {
        text = shortcutText(text);
        for (URLSpan span : text.getSpans(0, text.length(), URLSpan.class)) {
            if (span.getClass() != URLSpan.class) continue;
            var shortcut = SettingsUiBridge.shortcutSpan(span.getURL());
            if (shortcut == null) continue;
            text.setSpan(shortcut, text.getSpanStart(span), text.getSpanEnd(span), text.getSpanFlags(span));
            text.removeSpan(span);
        }
        java.util.regex.Matcher urls = android.util.Patterns.WEB_URL.matcher(text);
        while (urls.find()) {
            if (text.getSpans(urls.start(), urls.end(), URLSpan.class).length > 0) continue;
            String url = urls.group();
            if (!url.matches("(?i)[a-z]+://.*")) url = "https://" + url;
            text.setSpan(new URLSpan(url), urls.start(), urls.end(),
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return text;
    }

    private static void quoteBlock(Context context, android.text.Spannable text, int start, int end) {
        // Trailing line breaks would add an empty quoted line, so the stripe stops at the last text.
        while (end > start && Character.isWhitespace(text.charAt(end - 1))) end--;
        while (start < end && Character.isWhitespace(text.charAt(start))) start++;
        if (start >= end) return;
        text.setSpan(new QuoteStripe(Chat.blend(Chat.accent(context), Chat.primaryText(context), QUOTE_TINT),
                Chat.dp(context, QUOTE_STRIPE_DP), Chat.dp(context, QUOTE_GAP_DP),
                Chat.dp(context, QUOTE_VERTICAL_GAP_DP)), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    /** QuoteSpan's default two-pixel stripe and gap ignore display density. */
    private static final class QuoteStripe implements android.text.style.LeadingMarginSpan, LineHeightSpan {
        private final int color;
        private final int width;
        private final int gap;
        private final int verticalGap;
        private int top;
        private int ascent;
        private int descent;
        private int bottom;

        QuoteStripe(int color, int width, int gap, int verticalGap) {
            this.color = color;
            this.width = width;
            this.gap = gap;
            this.verticalGap = verticalGap;
        }

        @Override public int getLeadingMargin(boolean first) { return width + gap; }

        @Override public void chooseHeight(CharSequence text, int start, int end, int spanStartV, int v,
                Paint.FontMetricsInt metrics) {
            Spanned spanned = (Spanned) text;
            // Layout hands a paragraph's later lines the metrics this changed, so each line starts from
            // the font's own.
            if (start <= spanned.getSpanStart(this)) {
                top = metrics.top;
                ascent = metrics.ascent;
                descent = metrics.descent;
                bottom = metrics.bottom;
            } else {
                metrics.top = top;
                metrics.ascent = ascent;
                metrics.descent = descent;
                metrics.bottom = bottom;
            }
            if (start <= spanned.getSpanStart(this) && end > spanned.getSpanStart(this)) {
                metrics.top -= verticalGap;
                metrics.ascent -= verticalGap;
            }
            if (start < spanned.getSpanEnd(this) && end >= spanned.getSpanEnd(this)) {
                metrics.bottom += verticalGap;
                metrics.descent += verticalGap;
            }
        }

        @Override public void drawLeadingMargin(android.graphics.Canvas canvas, Paint paint,
                int x, int direction, int top, int baseline, int bottom, CharSequence text,
                int start, int end, boolean first, android.text.Layout layout) {
            Spanned spanned = (Spanned) text;
            // The quote's first and last lines carry the added gap and line spacing, so the stripe
            // spans only the text itself there.
            Paint.FontMetricsInt metrics = paint.getFontMetricsInt();
            if (start <= spanned.getSpanStart(this) && end > spanned.getSpanStart(this))
                top = baseline + metrics.ascent;
            if (start < spanned.getSpanEnd(this) && end >= spanned.getSpanEnd(this))
                bottom = baseline + metrics.descent;
            int previous = paint.getColor();
            paint.setColor(color);
            if (bottom > top) canvas.drawRect(Math.min(x, x + direction * width), top,
                    Math.max(x, x + direction * width), bottom, paint);
            paint.setColor(previous);
        }
    }

    /** Opens a link on a tap only, so long-pressing a link shows the message menu without opening it. */
    private static final class TapLinks extends LinkMovementMethod {
        static final TapLinks INSTANCE = new TapLinks();
        private long downAt;

        @Override
        public boolean onTouchEvent(TextView widget, android.text.Spannable buffer, MotionEvent event) {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) downAt = event.getEventTime();
            if (event.getActionMasked() == MotionEvent.ACTION_UP
                    && event.getEventTime() - downAt >= android.view.ViewConfiguration.getLongPressTimeout()) {
                android.text.Selection.removeSelection(buffer);
                return true;
            }
            return super.onTouchEvent(widget, buffer, event);
        }
    }

    /** The message replied to. [open], when set, goes to it on a tap outside the sender's name. */
    private static View quote(Context context, String quoted, Runnable open) {
        LinearLayout quote = new LinearLayout(context);
        quote.setPadding(0, Chat.dp(context, 4), 0, Chat.dp(context, 2));
        View bar = new View(context);
        bar.setBackground(Chat.rounded(context, Chat.accent(context), 2));
        quote.addView(bar, new LinearLayout.LayoutParams(Chat.dp(context, 3), -1));
        TextView text = Chat.text(context, 13, Typeface.NORMAL);
        text.setTextColor(Chat.secondaryText(context));
        int separator = quoted.indexOf(": ");
        String name = separator > 0 ? quoted.substring(0, separator) : null;
        if (name != null) {
            android.text.SpannableString label = new android.text.SpannableString(quoted);
            label.setSpan(new android.text.style.ForegroundColorSpan(Chat.accent(context)), 0, separator,
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            text.setText(label);
        } else text.setText(quoted);
        text.setMaxLines(2);
        text.setEllipsize(android.text.TextUtils.TruncateAt.END);
        text.setPadding(Chat.dp(context, 8), 0, 0, 0);
        quote.addView(text, wrap());
        // A tap on the sender's name opens their profile, anywhere else goes to the message.
        float[] touched = new float[2];
        text.setOnTouchListener((view, event) -> {
            touched[0] = event.getX();
            touched[1] = event.getY();
            return false;
        });
        View.OnClickListener tap = view -> {
            boolean onName = view == text && name != null
                    && text.getOffsetForPosition(touched[0], touched[1]) < separator;
            if (onName) Chat.openProfile(context, name);
            else if (open != null) open.run();
        };
        if (name != null || open != null) text.setOnClickListener(tap);
        if (open != null) quote.setOnClickListener(tap);
        return quote;
    }

    /** An image, GIF or sticker, sized from its stated dimensions so the row doesn't jump. */
    private static View media(Context context, ChatRepository.Media media) {
        ImageView image = new ImageView(context);
        image.setScaleType(ImageView.ScaleType.FIT_START);
        image.setAdjustViewBounds(true);
        int max = Chat.dp(context, media.sticker ? STICKER_DP : MEDIA_DP);
        int width = max;
        int height = max;
        if (media.width > 0 && media.height > 0) {
            if (media.width >= media.height) height = Math.round(max * media.height / (float) media.width);
            else width = Math.round(max * media.width / (float) media.height);
        }
        if (!media.sticker) {
            image.setBackground(Chat.rounded(context, Chat.raised(context), 8));
            image.setClipToOutline(true);
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, height);
        params.topMargin = Chat.dp(context, 4);
        image.setLayoutParams(params);
        ChatImages.load(ChatRepository.mediaUrl(media.url), max, drawable -> {
            if (drawable != null) image.setImageDrawable(drawable);
        });
        if (!media.sticker) image.setOnClickListener(view -> ChatRepository.viewableUrl(media.url, (url, error) -> {
            if (url == null) {
                android.widget.Toast.makeText(context, error, android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
            context.startActivity(new android.content.Intent().setClassName(context, IMAGE_VIEWER)
                    .putExtra("url_content", url).putExtra("dom_color", android.graphics.Color.BLACK));
        }));
        return image;
    }

    private static View reactions(Context context, ChatRepository.Message message, Reacting reacting) {
        LinearLayout strip = new LinearLayout(context);
        strip.setPadding(0, Chat.dp(context, 6), 0, Chat.dp(context, 2));
        for (Map.Entry<String, Integer> reaction : message.reactions.entrySet()) {
            boolean mine = message.myReactions.containsKey(reaction.getKey());
            LinearLayout chip = new LinearLayout(context);
            chip.setGravity(Gravity.CENTER_VERTICAL);
            chip.setPadding(Chat.dp(context, 8), Chat.dp(context, 3), Chat.dp(context, 10), Chat.dp(context, 3));
            GradientDrawable background = Chat.rounded(context, Chat.raised(context), 14);
            if (mine) background.setStroke(Chat.dp(context, 1), Chat.accent(context));
            chip.setBackground(background);
            chip.addView(ChatReactionView.create(context, reaction.getKey(), REACTION_DP));
            TextView count = Chat.line(context, 13, Typeface.NORMAL);
            count.setText(String.valueOf(reaction.getValue()));
            if (mine) count.setTextColor(Chat.accent(context));
            count.setPadding(Chat.dp(context, 4), 0, 0, 0);
            chip.addView(count);
            chip.setContentDescription(ChatReactions.name(reaction.getKey()) + ", " + reaction.getValue());
            if (reacting != null) chip.setOnClickListener(view -> reacting.toggle(reaction.getKey()));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
            params.setMarginEnd(Chat.dp(context, 6));
            strip.addView(chip, params);
        }
        return strip;
    }

    /**
     * Wraps a message so a rightward swipe anywhere on it, bubble included, starts a reply. It takes
     * over the touch only once the drag is clearly sideways, so taps, long-presses and links still work
     * and the list still scrolls.
     */
    private static final class SwipeReply extends android.widget.FrameLayout {
        private final View row;
        private final Runnable reply;
        private float downX;
        private float downY;
        private boolean swiping;
        private boolean armed;

        private final android.widget.ImageView icon;

        SwipeReply(Context context, View row, Runnable reply) {
            super(context);
            this.row = row;
            this.reply = reply;
            // A reply arrow behind the message, revealed as it slides.
            icon = new android.widget.ImageView(context);
            icon.setImageDrawable(Chat.drawable(context, "outline_reply", Chat.accent(context)));
            icon.setBackground(Chat.oval(Chat.raised(context)));
            int pad = Chat.dp(context, 6);
            icon.setPadding(pad, pad, pad, pad);
            icon.setAlpha(0f);
            LayoutParams iconParams = new LayoutParams(Chat.dp(context, 32), Chat.dp(context, 32),
                    Gravity.START | Gravity.CENTER_VERTICAL);
            iconParams.setMarginStart(Chat.dp(context, 12));
            addView(icon, iconParams);
            addView(row, new LayoutParams(-1, -2));
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent event) {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                downX = event.getX();
                downY = event.getY();
                swiping = false;
            } else if (event.getActionMasked() == MotionEvent.ACTION_MOVE) {
                float dx = event.getX() - downX;
                if (dx > Chat.dp(getContext(), SWIPE_START_DP) && dx > Math.abs(event.getY() - downY) * 2) {
                    swiping = true;
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
            }
            return swiping;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            float dx = Math.max(0, event.getX() - downX);
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_MOVE:
                    float limit = Chat.dp(getContext(), SWIPE_REPLY_DP);
                    row.setTranslationX(Math.min(dx, limit + Chat.dp(getContext(), 16)) / 2);
                    boolean past = dx > limit;
                    icon.setAlpha(Math.min(1f, dx / limit));
                    icon.setScaleX(past ? 1.15f : 1f);
                    icon.setScaleY(past ? 1.15f : 1f);
                    // A firm buzz when letting go would reply, a light tick when backing off again.
                    if (past != armed) Chat.haptic(this, past ? android.view.HapticFeedbackConstants.LONG_PRESS
                            : android.view.HapticFeedbackConstants.CLOCK_TICK);
                    armed = past;
                    return true;
                case MotionEvent.ACTION_UP:
                    row.animate().translationX(0).setDuration(150).start();
                    icon.animate().alpha(0f).scaleX(1f).scaleY(1f).setDuration(150).start();
                    if (swiping && dx > Chat.dp(getContext(), SWIPE_REPLY_DP)) reply.run();
                    swiping = false;
                    armed = false;
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    row.animate().translationX(0).setDuration(150).start();
                    icon.animate().alpha(0f).scaleX(1f).scaleY(1f).setDuration(150).start();
                    swiping = false;
                    armed = false;
                    return true;
                default:
                    return swiping;
            }
        }
    }

    private static final class DividerBubble extends LinearLayout {
        TextView body;

        DividerBubble(Context context) { super(context); }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            super.onMeasure(widthSpec, heightSpec);
            int width = getMeasuredWidth();
            int innerWidth = width - getPaddingLeft() - getPaddingRight();
            if (innerWidth <= body.getMeasuredWidth()) return;
            // Let the text set the bubble's natural width before filling it for the divider.
            android.view.ViewGroup.LayoutParams params = body.getLayoutParams();
            params.width = innerWidth;
            try {
                super.onMeasure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY), heightSpec);
            } finally {
                params.width = LayoutParams.WRAP_CONTENT;
            }
        }
    }

    private static android.text.Spannable messageText(ChatRepository.Message message) {
        if (message.richText != null) {
            android.text.Spannable styled = ChatRichText.render(message.richText);
            if (Diagnostics.tracing()) Diagnostics.trace(LOG_TAG, "reddit-rich-text render=" + (styled == null ? "plain" : "styled"));
            if (styled != null) return styled;
        }
        return message.html != null && !message.html.isEmpty()
                ? new android.text.SpannableString(html(message.html.replaceFirst("(?is)<mx-reply>.*?</mx-reply>", "")))
                : new android.text.SpannableString(message.body);
    }

    private static final java.util.regex.Pattern SHORTCUT_LINK = java.util.regex.Pattern.compile(
            "\\[([^\\]\\r\\n]+)]\\((" + SettingsUiBridge.SHORTCUT_PATTERN + ")\\)");

    private static android.text.Spannable shortcutText(android.text.Spannable body) {
        var links = SHORTCUT_LINK.matcher(body);
        android.text.SpannableStringBuilder text = null;
        int removed = 0;
        while (links.find()) {
            if (body.getSpans(links.start(), links.end(), URLSpan.class).length != 0) continue;
            if (text == null) text = new android.text.SpannableStringBuilder(body);
            int start = links.start() - removed;
            int end = links.end() - removed;
            text.delete(links.end(1) - removed, end);
            text.delete(start, links.start(1) - removed);
            int length = links.end(1) - links.start(1);
            text.setSpan(SettingsUiBridge.shortcutSpan(links.group(2)),
                    start, start + length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            removed += end - start - length;
        }
        return text == null ? body : text;
    }

    @SuppressWarnings("deprecation")
    private static Spanned html(String html) {
        return android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N
                ? Html.fromHtml(html, Html.FROM_HTML_MODE_COMPACT) : Html.fromHtml(html);
    }
}
