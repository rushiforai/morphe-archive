package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.string;
import static app.tweakbox.extension.reddit.ChatSearchUi.text;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

final class ChatMessageRow extends LinearLayout {
    private final ChatSearchRows rows;

    private static boolean sameIdentity(String a, String b) {
        if (a == null || b == null) return false;
        String na = stripHandle(a);
        String nb = stripHandle(b);
        return !na.isEmpty() && na.equalsIgnoreCase(nb);
    }

    private static String stripHandle(String value) {
        String s = value.trim();
        if (s.regionMatches(true, 0, "u/", 0, 2)) s = s.substring(2);
        return s;
    }

    private static final String UNBOUND = "\0UNBOUND";
    final LinearLayout dividerRow;
    final TextView heading;
    final ChatAvatarView avatar;
    final TextView sender;
    final TextView time;
    final TextView excerpt;
    final FrameLayout mediaFrame;
    final View mediaShimmer;
    final ChatSkeletons.MediaImageView mediaThumb;
    final TextView mediaBadge;
    final GradientDrawable mediaBg;
    String boundAvatar = UNBOUND;
    String boundMediaUrl = UNBOUND;

    ChatMessageRow(Context context, ChatSearchRows rows) {
        super(context);
        this.rows = rows;
        setOrientation(VERTICAL);
        setPaddingRelative(dp(context, 12), dp(context, 4), dp(context, 16), dp(context, 8));

        // Centered date divider with hairline rules on both sides: ────  Nov 28  ────
        dividerRow = new LinearLayout(context);
        dividerRow.setOrientation(HORIZONTAL);
        dividerRow.setGravity(Gravity.CENTER_VERTICAL);
        dividerRow.setPadding(dp(context, 2), dp(context, 6), 0, dp(context, 8));
        int ruleH = Math.max(1, dp(context, 1) / 2);
        View leftRule = new View(context);
        leftRule.setBackgroundColor(rows.lineColor);
        dividerRow.addView(leftRule, new LayoutParams(0, ruleH, 1f));

        heading = text(context, "Body.Small");
        heading.setTypeface(heading.getTypeface(), Typeface.BOLD);
        heading.setTextColor(rows.metaColor);
        heading.setPadding(dp(context, 12), 0, dp(context, 12), 0);
        if (Build.VERSION.SDK_INT >= 28) heading.setAccessibilityHeading(true);
        dividerRow.addView(heading, new LayoutParams(-2, -2));

        View rightRule = new View(context);
        rightRule.setBackgroundColor(rows.lineColor);
        dividerRow.addView(rightRule, new LayoutParams(0, ruleH, 1f));
        addView(dividerRow, new LayoutParams(-1, -2));

        LinearLayout line = new LinearLayout(context);
        line.setOrientation(HORIZONTAL);
        addView(line, -1, -2);

        avatar = ChatPeople.createAvatarView(context);
        line.addView(avatar, new LayoutParams(dp(context, ChatAvatarView.ROW_WIDTH_DP), dp(context, ChatAvatarView.ROW_HEIGHT_DP)));

        LinearLayout column = new LinearLayout(context);
        column.setOrientation(VERTICAL);
        column.setPaddingRelative(dp(context, 8), dp(context, 6), 0, 0);
        line.addView(column, new LayoutParams(0, -2, 1));

        LinearLayout byline = new LinearLayout(context);
        byline.setGravity(Gravity.CENTER_VERTICAL);
        column.addView(byline, -1, -2);

        sender = text(context, "Body");
        sender.setTypeface(sender.getTypeface(), Typeface.BOLD);
        sender.setTextColor(rows.bodyColor);
        sender.setSingleLine();
        sender.setEllipsize(TextUtils.TruncateAt.END);
        byline.addView(sender, new LayoutParams(0, -2, 1));

        time = text(context, "Meta");
        time.setTextColor(rows.metaColor);
        time.setPaddingRelative(dp(context, 8), 0, 0, 0);
        byline.addView(time);

        excerpt = text(context, "Body");
        excerpt.setTextColor(rows.bodyColor);
        excerpt.setMaxLines(3);
        excerpt.setEllipsize(TextUtils.TruncateAt.END);
        excerpt.setPadding(0, dp(context, 2), 0, 0);
        column.addView(excerpt);

        // Inline media preview container (rounded shimmer for images/GIFs, transparent for stickers)
        mediaFrame = new FrameLayout(context);
        mediaBg = ChatPeople.createMediaSkeleton(context, 12);
        mediaFrame.setBackground(mediaBg);
        mediaFrame.setClipToOutline(true);
        mediaFrame.setVisibility(View.GONE);
        mediaShimmer = ChatSkeletons.shimmerSurface(context, 12);
        mediaFrame.addView(mediaShimmer, new FrameLayout.LayoutParams(-1, -1));
        mediaThumb = new ChatSkeletons.MediaImageView(context);
        mediaThumb.attachShimmer(mediaShimmer);
        mediaThumb.setScaleType(ImageView.ScaleType.FIT_CENTER);
        mediaFrame.addView(mediaThumb, new FrameLayout.LayoutParams(-1, -1));

        mediaBadge = text(context, "Meta");
        mediaBadge.setTextColor(Color.WHITE);
        mediaBadge.setTypeface(mediaBadge.getTypeface(), Typeface.BOLD);
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(Color.argb(0xB8, 0, 0, 0));
        pill.setCornerRadius(dp(context, 4));
        mediaBadge.setBackground(pill);
        mediaBadge.setPadding(dp(context, 5), dp(context, 1), dp(context, 5), dp(context, 1));
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END);
        bp.setMargins(dp(context, 5), dp(context, 5), dp(context, 5), dp(context, 5));
        mediaFrame.addView(mediaBadge, bp);

        LayoutParams mp = new LayoutParams(dp(context, 96), dp(context, 64));
        mp.topMargin = dp(context, 5);
        column.addView(mediaFrame, mp);
    }

    void bind(ChatSearchRows.Item item) {
        Context context = getContext();
        ChatSearchIndex.Match match = item.match;
        ChatSearchIndex.Message msg = match.message;
        dividerRow.setVisibility(item.showDayHeading ? View.VISIBLE : View.GONE);
        if (item.showDayHeading) heading.setText(rows.formatDayHeading(msg.timestamp));

        boolean isSelf = msg.isSelf(rows.currentUserId);
        ChatPeople.Member roomMeta = msg.roomId == null ? null : rows.roomById.get(msg.roomId);
        boolean globalDirect = item.showRoomLabel && roomMeta != null && !roomMeta.group;
        boolean globalGroup = item.showRoomLabel && roomMeta != null && roomMeta.group;

        // In Global DMs sent by You, show the DM partner's avatar & name with muted "You: " prefix.
        String avatarUrl;
        boolean isGroupAvatar = false;
        if (globalDirect) {
            avatarUrl = roomMeta.avatar != null && !roomMeta.avatar.isEmpty() ? roomMeta.avatar : msg.avatar;
        } else if (globalGroup && isSelf) {
            avatarUrl = roomMeta.avatar != null ? roomMeta.avatar : "";
            isGroupAvatar = true;
        } else {
            avatarUrl = rows.senderAvatar(msg);
        }
        if (avatarUrl == null) avatarUrl = "";
        String avatarKey = (isGroupAvatar ? "G:" : "U:") + avatarUrl;
        if (boundAvatar == UNBOUND || !boundAvatar.equals(avatarKey)) {
            boundAvatar = avatarKey;
            ChatPeople.bindAvatar(avatar, rows.session, avatarUrl, isGroupAvatar);
        }

        boolean showYouPrefix = false;
        if (globalDirect) {
            // A chat nobody could name yet still has a named person in its messages.
            sender.setText(ChatPreview.name(context, roomMeta.placeholder && !isSelf
                    && !ChatNames.weak(msg.sender) ? msg.sender : roomMeta.name, roomMeta.gone));
            showYouPrefix = isSelf;
        } else if (globalGroup) {
            CharSequence primaryName = isSelf ? roomMeta.name : rows.byline(msg);
            showYouPrefix = isSelf;
            if (!isSelf && !msg.roomName.isEmpty() && !sameIdentity(msg.roomName, msg.sender)) {
                SpannableStringBuilder sb = new SpannableStringBuilder(primaryName);
                int sepStart = sb.length();
                sb.append(" · ").append(msg.roomName);
                sb.setSpan(new ForegroundColorSpan(rows.metaColor), sepStart, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                sb.setSpan(new StyleSpan(Typeface.NORMAL), sepStart, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                sender.setText(sb);
            } else {
                sender.setText(primaryName);
            }
        } else {
            boolean appendRoom = item.showRoomLabel && !msg.roomName.isEmpty()
                    && !sameIdentity(msg.roomName, msg.sender);
            if (appendRoom) {
                SpannableStringBuilder sb = new SpannableStringBuilder(rows.byline(msg));
                int sepStart = sb.length();
                sb.append(" · ").append(msg.roomName);
                sb.setSpan(new ForegroundColorSpan(rows.metaColor), sepStart, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                sb.setSpan(new StyleSpan(Typeface.NORMAL), sepStart, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                sender.setText(sb);
            } else {
                sender.setText(isSelf ? context.getString(string(context, "you")) : rows.byline(msg));
            }
        }

        time.setText(item.selected ? rows.formatClockTime(msg.timestamp) : rows.formatCompactTime(msg.timestamp));

        if (msg.isMedia()) {
            if (showYouPrefix) {
                excerpt.setVisibility(View.VISIBLE);
                excerpt.setTextColor(rows.metaColor);
                excerpt.setText(context.getString(string(context, "you_label")));
            } else if (!match.matchedTerms.isEmpty() && !msg.body.isEmpty()) {
                excerpt.setVisibility(View.VISIBLE);
                excerpt.setTextColor(rows.bodyColor);
                excerpt.setText(ChatSearchHighlight.markAll(match.excerpt(), match.matchedTerms, rows.highlightColor));
            } else {
                excerpt.setVisibility(View.GONE);
            }

            int[] dims = ChatPeople.fitMediaSize(context, msg.mediaWidth, msg.mediaHeight, 140, 128);
            LayoutParams mp = (LayoutParams) mediaFrame.getLayoutParams();
            if (mp.width != dims[0] || mp.height != dims[1]) {
                mp.width = dims[0];
                mp.height = dims[1];
                mediaFrame.setLayoutParams(mp);
            }
            mediaFrame.setVisibility(View.VISIBLE);

            String url = msg.mediaUrl == null ? "" : msg.mediaUrl;
            boolean sticker = "sticker".equals(msg.media);
            if (sticker) {
                mediaFrame.setBackground(null);
                mediaFrame.setClipToOutline(false);
            } else {
                mediaFrame.setBackground(mediaBg);
                mediaFrame.setClipToOutline(true);
            }
            if (msg.isGif()) {
                mediaBadge.setText(string(context, "gif_badge"));
                mediaBadge.setVisibility(View.VISIBLE);
            } else if (sticker && url.isEmpty()) {
                mediaBadge.setText(string(context, "sticker_badge"));
                mediaBadge.setVisibility(View.VISIBLE);
            } else if (url.isEmpty()) {
                mediaBadge.setText(string(context, "image_badge"));
                mediaBadge.setVisibility(View.VISIBLE);
            } else {
                mediaBadge.setVisibility(View.GONE);
            }

            String mediaKey = (sticker ? "S:" : "M:") + url;
            if (boundMediaUrl == UNBOUND || !boundMediaUrl.equals(mediaKey)) {
                boundMediaUrl = mediaKey;
                mediaThumb.prepare(sticker, !url.isEmpty());
                ChatPeople.bindMedia(mediaThumb, rows.session, url, Math.max(dims[0], dims[1]),
                        ImageView.ScaleType.FIT_CENTER);
            }
        } else {
            mediaFrame.setVisibility(View.GONE);
            if (boundMediaUrl != UNBOUND && !boundMediaUrl.isEmpty()) {
                boundMediaUrl = "";
                ChatPeople.cancelImage(mediaThumb);
                mediaThumb.setImageDrawable(null);
            }
            excerpt.setVisibility(View.VISIBLE);
            excerpt.setTextColor(rows.bodyColor);
            String snippet = match.excerpt();
            CharSequence highlighted = ChatSearchHighlight.markAll(snippet, match.matchedTerms, rows.highlightColor);
            if (showYouPrefix) {
                String prefix = context.getString(string(context, "you_prefix"));
                SpannableStringBuilder sb = new SpannableStringBuilder(prefix);
                sb.setSpan(new ForegroundColorSpan(rows.metaColor), 0, prefix.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                sb.append(highlighted);
                excerpt.setText(sb);
            } else {
                excerpt.setText(highlighted);
            }
        }
    }
}
