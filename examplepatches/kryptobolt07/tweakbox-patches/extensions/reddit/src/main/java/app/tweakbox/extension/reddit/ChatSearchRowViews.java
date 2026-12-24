package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.attribute;
import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;
import static app.tweakbox.extension.reddit.ChatSearchUi.string;
import static app.tweakbox.extension.reddit.ChatSearchUi.text;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Build;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Row views for {@link ChatSearchRows}. The adapter owns the data and the clock, so each row keeps a
 * reference to it and reads the identity, cache, colours and time formats from there at bind time.
 * Rows own only their own child views and, for people, the avatar URL they last bound.
 */
final class ChatSearchRowViews {
    private ChatSearchRowViews() {}

    /** Centred day divider with hairline rules on both sides, as above a day's messages: ────  Nov 28  ──── */
    static final class DayRow extends LinearLayout {
        private final Context context;
        private final ChatSearchRows rows;
        final TextView heading;

        DayRow(Context context, ChatSearchRows rows) {
            super(context);
            this.context = context;
            this.rows = rows;
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            setPaddingRelative(dp(context, ChatMediaRows.SIDE_DP), dp(context, 10), dp(context, ChatMediaRows.SIDE_DP),
                    dp(context, 10));
            int ruleH = Math.max(1, dp(context, 1) / 2);
            View left = new View(context);
            left.setBackgroundColor(rows.lineColor);
            addView(left, new LayoutParams(0, ruleH, 1f));
            heading = text(context, "Body.Small");
            heading.setTypeface(heading.getTypeface(), Typeface.BOLD);
            heading.setTextColor(rows.metaColor);
            heading.setPadding(dp(context, 12), 0, dp(context, 12), 0);
            if (Build.VERSION.SDK_INT >= 28) heading.setAccessibilityHeading(true);
            addView(heading, new LayoutParams(-2, -2));
            View right = new View(context);
            right.setBackgroundColor(rows.lineColor);
            addView(right, new LayoutParams(0, ruleH, 1f));
        }
    }

    static final class SectionRow extends LinearLayout {
        private final Context context;
        private final ChatSearchRows rows;
        final TextView title;
        final TextView action;

        SectionRow(Context context, ChatSearchRows rows) {
            super(context);
            this.context = context;
            this.rows = rows;
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            setPaddingRelative(dp(context, 16), dp(context, 10), dp(context, 8), dp(context, 4));
            title = text(context, "Body.Small");
            title.setTypeface(title.getTypeface(), Typeface.BOLD);
            title.setTextColor(rows.metaColor);
            if (Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
            addView(title, new LayoutParams(0, -2, 1));

            action = text(context, "Body.Small");
            action.setTextColor(rows.primaryColor);
            action.setTypeface(action.getTypeface(), Typeface.BOLD);
            action.setGravity(Gravity.CENTER);
            action.setMinHeight(dp(context, 44));
            action.setPaddingRelative(dp(context, 12), 0, dp(context, 12), 0);
            action.setBackgroundResource(attribute(context, android.R.attr.selectableItemBackground));
            addView(action);
        }

        void bind(ChatSearchRows.Item item) {
            title.setText(item.text);
            if (item.actionLabel != null && !item.actionLabel.isEmpty()) {
                action.setVisibility(View.VISIBLE);
                action.setText(item.actionLabel);
                if (Diagnostics.RECORDING) Diagnostics.watch(action, "results.section");
                action.setOnClickListener(v -> {
                    if ("clear_recents".equals(item.actionId)) rows.callback.onClearRecents();
                    else if (item.actionId != null) rows.callback.onActionClick(item.actionId);
                });
            } else {
                action.setVisibility(View.GONE);
                action.setOnClickListener(null);
            }
        }
    }

    static final class PersonRow extends LinearLayout {
        private final Context context;
        private final ChatSearchRows rows;
        private static final String UNBOUND = "\0UNBOUND";
        final View stripe;
        final ChatAvatarView avatar;
        final TextView name;
        final TextView time;
        final TextView subtitle;
        final TextView kind;
        final TextView badge;
        final ImageView check;
        String boundAvatar = UNBOUND;

        /** The checkmark, for screen readers. */
        @Override public void onInitializeAccessibilityNodeInfo(android.view.accessibility.AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setSelected(check.getVisibility() == VISIBLE);
        }

        PersonRow(Context context, ChatSearchRows rows) {
            super(context);
            this.context = context;
            this.rows = rows;
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            setMinimumHeight(dp(context, 58));
            setPaddingRelative(0, 0, dp(context, 16), dp(context, 2));
            stripe = ChatUnread.stripe(context);
            LayoutParams marker = new LayoutParams(stripe.getLayoutParams());
            marker.setMarginEnd(dp(context, 12) - marker.width);
            addView(stripe, marker);

            avatar = ChatPeople.createAvatarView(context);
            LayoutParams ap = new LayoutParams(dp(context, ChatAvatarView.ROW_WIDTH_DP), dp(context, ChatAvatarView.ROW_HEIGHT_DP));
            ap.setMarginEnd(dp(context, 8));
            addView(avatar, ap);

            LinearLayout col = new LinearLayout(context);
            col.setOrientation(VERTICAL);
            col.setPadding(0, dp(context, 6), 0, 0);
            name = text(context, "Body");
            name.setTypeface(name.getTypeface(), Typeface.BOLD);
            name.setTextColor(rows.bodyColor);
            name.setSingleLine();
            name.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout top = new LinearLayout(context);
            top.setGravity(Gravity.CENTER_VERTICAL);
            top.addView(name, new LayoutParams(0, -2, 1));
            time = text(context, "Meta");
            time.setTextColor(rows.metaColor);
            time.setPaddingRelative(dp(context, 8), 0, 0, 0);
            top.addView(time);
            col.addView(top, -1, -2);

            subtitle = text(context, "Body.Small");
            subtitle.setTextColor(rows.metaColor);
            subtitle.setSingleLine();
            subtitle.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout bottom = new LinearLayout(context);
            bottom.setGravity(Gravity.CENTER_VERTICAL);
            bottom.addView(subtitle, new LayoutParams(0, -2, 1));
            kind = text(context, "Meta");
            kind.setTextColor(rows.metaColor);
            kind.setSingleLine();
            kind.setPaddingRelative(dp(context, 8), 0, 0, 0);
            bottom.addView(kind);
            col.addView(bottom, -1, -2);
            addView(col, new LayoutParams(0, -2, 1));

            badge = text(context, "Meta");
            badge.setTypeface(badge.getTypeface(), Typeface.BOLD);
            badge.setTextColor(rows.primaryColor);
            badge.setPaddingRelative(dp(context, 8), 0, 0, 0);
            addView(badge);

            check = new ImageView(context);
            check.setImageResource(icon(context, "icon_checkmark"));
            check.setImageTintList(ColorStateList.valueOf(rows.primaryColor));
            check.setVisibility(View.GONE);
            LayoutParams cp = new LayoutParams(dp(context, 20), dp(context, 20));
            cp.setMarginStart(dp(context, 8));
            addView(check, cp);
        }

        void bind(ChatSearchRows.Item item) {
            ChatPeople.Member person = item.person;
            stripe.setVisibility(person.room && rows.unread.contains(person.id) ? VISIBLE : INVISIBLE);
            String nextUrl = person.avatar == null ? "" : person.avatar;
            String bindKey = (person.group ? "G:" : "U:") + nextUrl;
            if (boundAvatar == UNBOUND || !boundAvatar.equals(bindKey)) {
                boundAvatar = bindKey;
                ChatPeople.bindAvatar(avatar, rows.session, nextUrl, person.group);
            }
            SpannableStringBuilder title = new SpannableStringBuilder(
                    ChatSearchHighlight.markAll(person.name, rows.nameHighlightTerms, rows.highlightColor));
            name.setText(person.gone ? title.append(ChatPreview.name(context, "", true)) : title);
            name.setCompoundDrawablesRelative(null, null, null, null);
            if (person.pinned) {
                android.graphics.drawable.Drawable pin = context.getDrawable(icon(context, "icon_pin_12_fill")).mutate();
                pin.setTint(color(context, "rdt_meta_text_color"));
                pin.setBounds(0, 0, dp(context, 14), dp(context, 14));
                name.setCompoundDrawablePadding(dp(context, 5));
                name.setCompoundDrawablesRelative(null, null, pin, null);
            }
            String sub;
            ChatSearchIndex.Message last = person.room && rows.cache != null ? rows.cache.latest(person.id) : null;
            if (item.subtitle != null) {
                sub = item.subtitle;
            } else if (last != null) {
                sub = ChatPreview.text(context, last, person.group, rows.currentUserId);
            } else if (person.room && rows.cache != null && rows.cache.silent.contains(person.id)) {
                sub = context.getString(string(context, "no_messages"));
            } else if (person.room && (person.unnamed || person.group)) {
                sub = "";
            } else {
                String handle = context.getString(string(context, "username"), person.username);
                sub = handle.equalsIgnoreCase(person.name) ? "" : handle;
            }
            subtitle.setText(sub);
            String label = person.room ? ChatRoomFilter.badge(context, person) : "";
            // Without a message the label takes the start of the line instead of floating at its end.
            if (sub.isEmpty()) subtitle.setText(label);
            kind.setText(sub.isEmpty() ? "" : label);
            kind.setVisibility(sub.isEmpty() || label.isEmpty() ? View.GONE : View.VISIBLE);
            subtitle.setVisibility(sub.isEmpty() && label.isEmpty() ? View.GONE : View.VISIBLE);
            time.setText(rows.formatDay(Math.max(person.active, last == null ? 0 : last.timestamp)));
            badge.setText(person.host ? context.getString(string(context, "host")) : "");
            badge.setVisibility(person.host ? View.VISIBLE : View.GONE);
            check.setVisibility(item.selected ? View.VISIBLE : View.GONE);
        }
    }

    /** Clean full-screen suggestion row for inline `has:` picking (Screenshot 2 pattern adapted to Reddit). */
    static final class FilterOptionRow extends LinearLayout {
        private final Context context;
        private final ChatSearchRows rows;
        final ImageView optionIcon;
        final TextView title;
        final TextView desc;
        final ImageView check;

        /** The checkmark, for screen readers. */
        @Override public void onInitializeAccessibilityNodeInfo(android.view.accessibility.AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setSelected(check.getVisibility() == VISIBLE);
        }

        FilterOptionRow(Context context, ChatSearchRows rows) {
            super(context);
            this.context = context;
            this.rows = rows;
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            setMinimumHeight(dp(context, 56));
            setPaddingRelative(dp(context, 20), dp(context, 10), dp(context, 20), dp(context, 10));

            optionIcon = new ImageView(context);
            optionIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LayoutParams ip = new LayoutParams(dp(context, 22), dp(context, 22));
            ip.setMarginEnd(dp(context, 18));
            addView(optionIcon, ip);

            LinearLayout col = new LinearLayout(context);
            col.setOrientation(VERTICAL);
            title = text(context, "Body");
            title.setTextColor(rows.bodyColor);
            title.setTypeface(title.getTypeface(), Typeface.BOLD);
            title.setSingleLine();
            col.addView(title);

            desc = text(context, "Meta");
            desc.setTextColor(rows.metaColor);
            desc.setSingleLine();
            desc.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(desc);
            addView(col, new LayoutParams(0, -2, 1));

            check = new ImageView(context);
            check.setImageResource(icon(context, "icon_checkmark"));
            check.setImageTintList(ColorStateList.valueOf(rows.primaryColor));
            check.setVisibility(View.GONE);
            addView(check, new LayoutParams(dp(context, 20), dp(context, 20)));
        }

        void bind(ChatSearchRows.Item item) {
            optionIcon.setImageResource(icon(context, item.iconName));
            optionIcon.setImageTintList(ColorStateList.valueOf(item.selected ? rows.primaryColor : rows.bodyColor));
            title.setText(item.text);
            title.setTextColor(item.selected ? rows.primaryColor : rows.bodyColor);
            desc.setText(item.subtitle == null ? "" : item.subtitle);
            desc.setVisibility(item.subtitle == null || item.subtitle.isEmpty() ? View.GONE : View.VISIBLE);
            check.setVisibility(item.selected ? View.VISIBLE : View.GONE);
        }
    }


    static final class PinRow extends LinearLayout {
        private final Context context;
        private final ChatSearchRows rows;
        final ImageView pinIcon;
        final TextView body;
        final TextView meta;

        PinRow(Context context, ChatSearchRows rows) {
            super(context);
            this.context = context;
            this.rows = rows;
            setOrientation(HORIZONTAL);
            setGravity(Gravity.TOP);
            setMinimumHeight(dp(context, 56));
            setPaddingRelative(dp(context, 16), dp(context, 10), dp(context, 16), dp(context, 10));

            pinIcon = new ImageView(context);
            pinIcon.setImageResource(icon(context, "icon_pin"));
            pinIcon.setImageTintList(ColorStateList.valueOf(rows.metaColor));
            LayoutParams ip = new LayoutParams(dp(context, 20), dp(context, 20));
            ip.topMargin = dp(context, 2);
            ip.setMarginEnd(dp(context, 12));
            addView(pinIcon, ip);

            LinearLayout col = new LinearLayout(context);
            col.setOrientation(VERTICAL);
            body = text(context, "Body");
            body.setMaxLines(3);
            body.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(body);

            meta = text(context, "Body.Small");
            meta.setTextColor(rows.metaColor);
            meta.setPadding(0, dp(context, 3), 0, 0);
            meta.setSingleLine();
            meta.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(meta);
            addView(col, new LayoutParams(0, -2, 1));
        }

        void bind(ChatSearchRows.Item item) {
            if (item.match == null) {
                body.setTextColor(rows.metaColor);
                body.setText(string(context, "pin_unavailable"));
                meta.setVisibility(View.GONE);
                return;
            }
            ChatSearchIndex.Message msg = item.match.message;
            body.setTextColor(rows.bodyColor);
            String snippet = item.match.excerpt();
            if (snippet.isEmpty() && msg.isMedia()) {
                snippet = msg.isGif() ? context.getString(string(context, "gif"))
                        : context.getString(string(context, "image"));
            }
            body.setText(ChatSearchHighlight.markAll(snippet, item.match.matchedTerms, rows.highlightColor));
            String stamp = rows.formatCompactTime(msg.timestamp);
            meta.setText(msg.sender.isEmpty() ? stamp : new SpannableStringBuilder(rows.byline(msg)).append(" · " + stamp));
            meta.setVisibility(View.VISIBLE);
        }
    }

    static final class LinkRow extends LinearLayout {
        private final Context context;
        private final ChatSearchRows rows;
        final TextView domain;
        final TextView url;
        final TextView meta;

        LinkRow(Context context, ChatSearchRows rows) {
            super(context);
            this.context = context;
            this.rows = rows;
            setOrientation(HORIZONTAL);
            setGravity(Gravity.TOP);
            setMinimumHeight(dp(context, 56));
            setPaddingRelative(dp(context, 16), dp(context, 10), dp(context, 16), dp(context, 10));

            ImageView linkIcon = new ImageView(context);
            linkIcon.setImageResource(icon(context, "icon_link"));
            linkIcon.setImageTintList(ColorStateList.valueOf(rows.metaColor));
            LayoutParams ip = new LayoutParams(dp(context, 20), dp(context, 20));
            ip.topMargin = dp(context, 2);
            ip.setMarginEnd(dp(context, 12));
            addView(linkIcon, ip);

            LinearLayout col = new LinearLayout(context);
            col.setOrientation(VERTICAL);
            domain = text(context, "Body.Small");
            domain.setTypeface(domain.getTypeface(), Typeface.BOLD);
            domain.setTextColor(rows.bodyColor);
            domain.setSingleLine();
            domain.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(domain);

            url = text(context, "Body");
            url.setTextColor(rows.primaryColor);
            url.setMaxLines(2);
            url.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(url);

            meta = text(context, "Meta");
            meta.setTextColor(rows.metaColor);
            meta.setPadding(0, dp(context, 2), 0, 0);
            meta.setSingleLine();
            meta.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(meta);
            addView(col, new LayoutParams(0, -2, 1));
        }

        void bind(ChatSearchRows.Item item) {
            ChatSearchIndex.Message msg = item.match.message;
            domain.setText(item.link.domain);
            url.setText(ChatSearchHighlight.markAll(item.link.display, item.match.matchedTerms, rows.highlightColor));
            String stamp = rows.formatCompactTime(msg.timestamp);
            SpannableStringBuilder line = new SpannableStringBuilder();
            if (!msg.roomName.isEmpty() && item.showRoomLabel) line.append(msg.roomName).append(" · ");
            if (!msg.sender.isEmpty()) line.append(rows.byline(msg)).append(" · ");
            meta.setText(line.append(stamp));
        }
    }
}
