package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.*;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.function.Function;
import java.util.function.LongFunction;

/**
 * A recycled block of one day's media in two columns, like Reddit Search's Media tab. Each picture keeps its own
 * proportions. The name and message go together above or below the picture, or one on each side, as chosen in settings.
 */
final class ChatMediaGrid extends ViewGroup {
    private final Object session;
    private final ChatSearchRows.Callback callback;
    private final LongFunction<String> date;
    private final Function<ChatSearchIndex.Message, ChatMediaRows.Identity> identity;
    private final int gutter, rowGap, minWide, labels, place, quality;
    private final int[] heights = new int[ChatMediaRows.BATCH], tops = new int[ChatMediaRows.BATCH];
    private final boolean[] first = new boolean[ChatMediaRows.BATCH];
    private int count;
    private boolean wide;

    ChatMediaGrid(Context context, Object session, ChatSearchRows.Callback callback,
                  LongFunction<String> date, Function<ChatSearchIndex.Message, ChatMediaRows.Identity> identity) {
        super(context);
        this.session = session;
        this.callback = callback;
        this.date = date;
        this.identity = identity;
        gutter = dp(context, ChatMediaRows.GUTTER_DP);
        rowGap = dp(context, ChatMediaRows.ROW_GAP_DP);
        minWide = dp(context, ChatMediaRows.MIN_WIDE_DP);
        labels = ChatPreferences.media(context, ChatPreferences.MEDIA_LABELS);
        place = ChatPreferences.media(context, ChatPreferences.MEDIA_PLACE);
        quality = ChatPreferences.media(context, ChatPreferences.MEDIA_QUALITY);
        int side = dp(context, ChatMediaRows.SIDE_DP);
        setPaddingRelative(side, 0, side, 0);
    }

    void bind(ChatMediaRows.Row<ChatSearchIndex.Match> row) {
        count = row == null ? 0 : row.cells.size();
        wide = row != null && row.wide;
        int size = dp(getContext(), ChatMediaRows.previewDp(quality, wide));
        while (getChildCount() < count) addView(new Card(getContext()));
        for (int i = 0; i < getChildCount(); i++) {
            Card card = (Card) getChildAt(i);
            if (i < count) card.bind(row.cells.get(i), size);
            else card.clear();
        }
        requestLayout();
    }

    private static int exact(int px) { return MeasureSpec.makeMeasureSpec(px, MeasureSpec.EXACTLY); }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        int inner = Math.max(1, width - getPaddingLeft() - getPaddingRight());
        int w = wide ? inner : ChatMediaRows.size(inner, gutter);
        int open = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
        for (int i = 0; i < count; i++) {
            Card card = (Card) getChildAt(i);
            card.resolveMediaSize();
            int h = wide ? ChatMediaRows.wideHeight(w, minWide, card.mw, card.mh)
                    : ChatMediaRows.height(w, card.mw, card.mh);
            card.photo.getLayoutParams().height = h;
            card.image.place(card.sticker || ChatMediaRows.fitInside(w, h, card.mw, card.mh)
                    ? ImageView.ScaleType.FIT_CENTER
                    : ChatMediaRows.isTall(card.mw, card.mh) ? ImageView.ScaleType.MATRIX
                    : ImageView.ScaleType.CENTER_CROP);
            card.measure(exact(w), open);
            heights[i] = card.getMeasuredHeight();
        }
        int height = ChatMediaRows.arrange(heights, tops, first, count, rowGap);
        setMeasuredDimension(width, height);
    }

    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
        for (int i = 0; i < count; i++) {
            View card = getChildAt(i);
            int w = card.getMeasuredWidth();
            int x = first[i] != (getLayoutDirection() == LAYOUT_DIRECTION_RTL)
                    ? getPaddingLeft() : getWidth() - getPaddingRight() - w;
            card.layout(x, tops[i], x + w, tops[i] + heights[i]);
        }
    }

    private final class Card extends LinearLayout {
        final FrameLayout photo;
        final ChatSkeletons.MediaImageView image;
        final GradientDrawable surface, border = new GradientDrawable();
        final TextView badge;
        LinearLayout byline;
        ChatAvatarView avatar;
        TextView name, sender, message;
        ChatSearchIndex.Match match;
        String boundUrl, boundAvatar;
        int mw, mh;
        boolean sticker;

        Card(Context c) {
            super(c);
            setOrientation(VERTICAL);
            setForeground(c.getDrawable(attribute(c, android.R.attr.selectableItemBackground)));
            setOnClickListener(v -> { if (match != null) callback.onMediaClick(match); });
            if (Diagnostics.RECORDING) Diagnostics.watch(this, "results.media");

            boolean together = ChatMediaRows.nameAbove(place) == ChatMediaRows.messageAbove(place)
                    && ChatMediaRows.sender(labels) && ChatMediaRows.message(labels);
            if (ChatMediaRows.sender(labels)) {
                byline = new LinearLayout(c);
                byline.setGravity(Gravity.CENTER_VERTICAL);
                avatar = ChatPeople.createAvatarView(c);
                byline.addView(avatar, dp(c, ChatAvatarView.ROW_WIDTH_DP / 2), dp(c, ChatAvatarView.ROW_HEIGHT_DP / 2));
                name = text(c, "Body.Small");
                name.setTextColor(color(c, "rdt_body_text_color"));
                // Next to the message, the message leads, as a title does in Reddit's own search.
                if (!together) name.setTypeface(name.getTypeface(), Typeface.BOLD);
                name.setSingleLine();
                name.setEllipsize(TextUtils.TruncateAt.END);
                sender = text(c, "Meta");
                sender.setTextColor(color(c, "rdt_meta_text_color"));
                sender.setSingleLine();
                sender.setEllipsize(TextUtils.TruncateAt.END);
                sender.setCompoundDrawablePadding(dp(c, 4));
                LinearLayout names = new LinearLayout(c);
                names.setOrientation(VERTICAL);
                names.setPaddingRelative(dp(c, 6), 0, 0, 0);
                names.addView(name, new LayoutParams(-1, -2));
                names.addView(sender, new LayoutParams(-1, -2));
                byline.addView(names, new LayoutParams(0, -2, 1));
            }
            if (ChatMediaRows.message(labels)) {
                message = text(c, "Body");
                message.setTextColor(color(c, "rdt_body_text_color"));
                message.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                if (together) message.setTypeface(message.getTypeface(), Typeface.BOLD);
                message.setMaxLines(2);
                message.setEllipsize(TextUtils.TruncateAt.END);
            }
            if (ChatMediaRows.nameAbove(place)) add(byline, 0, 6);
            if (ChatMediaRows.messageAbove(place)) add(message, 0, 6);

            photo = new FrameLayout(c);
            surface = ChatPeople.createMediaSkeleton(c, 12);
            border.setCornerRadius(dp(c, 12));
            border.setStroke(Math.max(1, dp(c, 1) / 2), color(c, "rdt_line_color"));
            View shimmer = ChatSkeletons.shimmerSurface(c, 12);
            photo.addView(shimmer, -1, -1);
            image = new ChatSkeletons.MediaImageView(c);
            image.attachShimmer(shimmer);
            image.setOnDrawableLoaded(() -> {
                int w = mw, h = mh;
                resolveMediaSize();
                if (w != mw || h != mh) requestLayout();
            });
            photo.addView(image, -1, -1);
            badge = text(c, "Meta");
            badge.setTextColor(Color.WHITE);
            badge.setTypeface(badge.getTypeface(), Typeface.BOLD);
            GradientDrawable pill = new GradientDrawable();
            pill.setColor(Color.argb(184, 0, 0, 0));
            pill.setCornerRadius(dp(c, 4));
            badge.setBackground(pill);
            badge.setPadding(dp(c, 5), dp(c, 1), dp(c, 5), dp(c, 1));
            FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END);
            int inset = dp(c, 6);
            bp.setMargins(inset, inset, inset, inset);
            photo.addView(badge, bp);
            addView(photo, new LayoutParams(-1, 1));
            if (!ChatMediaRows.nameAbove(place)) add(byline, 6, 0);
            if (!ChatMediaRows.messageAbove(place)) add(message, 6, 0);
        }

        private void add(View label, int topDp, int bottomDp) {
            if (label == null) return;
            label.setPadding(0, dp(getContext(), topDp), 0, dp(getContext(), bottomDp));
            addView(label, new LayoutParams(-1, -2));
        }

        /** Second line of the name: who sent it in a group, and an arrow with "You" on what this account sent. */
        private void bindSender(Context c, ChatMediaRows.Identity who) {
            boolean shown = who.sent || !who.sender.isEmpty();
            sender.setVisibility(shown ? VISIBLE : GONE);
            if (!shown) return;
            sender.setText(who.sent ? c.getString(string(c, "you")) : ChatPreview.name(c, who.sender, who.senderGone));
            Drawable arrow = null;
            if (who.sent) {
                arrow = c.getDrawable(icon(c, "icon_send_fill")).mutate();
                arrow.setTint(sender.getCurrentTextColor());
                int size = dp(c, 12);
                arrow.setBounds(0, 0, size, size);
            }
            sender.setCompoundDrawablesRelative(arrow, null, null, null);
        }

        void resolveMediaSize() {
            if (match == null) return;
            mw = match.message.mediaWidth;
            mh = match.message.mediaHeight;
            Drawable d = image.getDrawable();
            if (d != null && ChatMediaRows.preferDecoded(mw, mh, d.getIntrinsicWidth(), d.getIntrinsicHeight())) {
                mw = d.getIntrinsicWidth();
                mh = d.getIntrinsicHeight();
            }
        }

        void bind(ChatSearchIndex.Match next, int size) {
            match = next;
            setVisibility(VISIBLE);
            ChatSearchIndex.Message m = next.message;
            Context c = getContext();
            ChatMediaRows.Identity who = identity.apply(m);
            CharSequence displayName = ChatPreview.name(c, who.name, who.gone);
            String caption = ChatMediaRows.message(m.body);
            if (name != null) {
                name.setText(displayName);
                bindSender(c, who);
                String avatarKey = (who.group ? "G:" : "U:") + who.avatar;
                if (!avatarKey.equals(boundAvatar)) {
                    boundAvatar = avatarKey;
                    ChatPeople.bindAvatar(avatar, session, who.avatar, who.group);
                }
            }
            if (message != null) {
                message.setText(caption);
                message.setVisibility(caption.isEmpty() ? GONE : VISIBLE);
            }
            String from = who.sent ? c.getString(string(c, "you")) : who.sender;
            setContentDescription(displayName + ", " + (from.isEmpty() ? "" : from + ", ") + date.apply(m.timestamp) + ", "
                    + c.getString(string(c, m.isGif() ? "gif" : "image"))
                    + (caption.isEmpty() ? "" : ", " + caption));
            sticker = "sticker".equals(m.media);
            photo.setBackground(sticker ? null : surface);
            photo.setForeground(sticker ? null : border);
            photo.setClipToOutline(!sticker);
            String url = m.mediaUrl == null ? "" : m.mediaUrl;
            badge.setVisibility(m.isGif() || url.isEmpty() ? VISIBLE : GONE);
            if (badge.getVisibility() == VISIBLE)
                badge.setText(string(c, m.isGif() ? "gif_badge" : sticker ? "sticker_badge" : "image_badge"));
            String key = size + (sticker ? "S:" : "M:") + url;
            if (!key.equals(boundUrl)) {
                boundUrl = key;
                image.prepare(sticker, !url.isEmpty());
                ChatPeople.bindMedia(image, session, url, size,
                        sticker ? ImageView.ScaleType.FIT_CENTER : ImageView.ScaleType.CENTER_CROP);
            }
        }

        void clear() {
            if (match == null) return;
            match = null;
            boundUrl = boundAvatar = null;
            setVisibility(GONE);
            setContentDescription(null);
            ChatPeople.cancelImage(image);
            image.setImageDrawable(null);
            if (avatar != null) ChatPeople.cancelImage(avatar);
        }
    }
}
