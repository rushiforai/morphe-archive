package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.accent;
import static app.tweakbox.extension.reddit.ChatSearchUi.attribute;
import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;
import static app.tweakbox.extension.reddit.ChatSearchUi.string;
import static app.tweakbox.extension.reddit.ChatSearchUi.text;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Multi-category adapter for Chats home and room search (R03, R04).
 * Uses strictly single-slot ImageViews with ViewHolder-tracked URLs so recycled rows
 * cancel pending loads and never paint stale or double avatars.
 */
final class ChatSearchRows extends BaseAdapter {
    static final int TYPE_SECTION = 0;
    static final int TYPE_RECENT_QUERY = 1;
    static final int TYPE_PERSON = 2;
    static final int TYPE_MESSAGE = 3;
    static final int TYPE_MEDIA_ROW = 4;
    static final int TYPE_PIN = 5;
    static final int TYPE_LINK = 6;
    static final int TYPE_ACTION = 7;
    static final int TYPE_FILTER_OPTION = 8;
    static final int TYPE_SKELETON_CHAT = 9;
    static final int TYPE_SKELETON_MESSAGE = 10;
    static final int TYPE_SKELETON_MEDIA = 11;
    private static final int VIEW_TYPE_COUNT = 12;

    interface Callback {
        void onClearRecents();
        void onRecentClick(String query);
        void onMediaClick(ChatSearchIndex.Match match);
        void onActionClick(String actionId);
    }

    static final class Item {
        final int type;
        final String text;
        final String subtitle;
        final String iconName;
        final String actionLabel;
        final String actionId;
        final ChatPeople.Member person;
        final ChatSearchIndex.Match match;
        final List<ChatSearchIndex.Match> mediaCells;
        ChatMediaRows.Row<ChatSearchIndex.Match> mediaRow;
        final List<String> recentQueries;
        final ChatQuery.LinkHit link;
        final boolean showDayHeading;
        final boolean showRoomLabel;
        final boolean selected;

        private Item(int type, String text, String subtitle, String iconName,
                     String actionLabel, String actionId,
                     ChatPeople.Member person, ChatSearchIndex.Match match,
                     List<ChatSearchIndex.Match> mediaCells, List<String> recentQueries,
                     ChatQuery.LinkHit link,
                     boolean showDayHeading, boolean showRoomLabel, boolean selected) {
            this.type = type;
            this.text = text;
            this.subtitle = subtitle;
            this.iconName = iconName;
            this.actionLabel = actionLabel;
            this.actionId = actionId;
            this.person = person;
            this.match = match;
            this.mediaCells = mediaCells;
            this.recentQueries = recentQueries;
            this.link = link;
            this.showDayHeading = showDayHeading;
            this.showRoomLabel = showRoomLabel;
            this.selected = selected;
        }

        static Item section(String title, String actionLabel, String actionId) {
            return new Item(TYPE_SECTION, title, null, null, actionLabel, actionId, null, null, null, null, null, false, false, false);
        }

        static Item recentStrip(List<String> queries) {
            return new Item(TYPE_RECENT_QUERY, null, null, null, null, null, null, null, null, queries, null, false, false, false);
        }

        static Item person(ChatPeople.Member member) {
            return new Item(TYPE_PERSON, null, null, null, null, null, member, null, null, null, null, false, false, false);
        }

        static Item person(ChatPeople.Member member, String subtitleOverride, boolean selected) {
            return new Item(TYPE_PERSON, null, subtitleOverride, null, null, null, member, null, null, null, null, false, false, selected);
        }

        static Item filterOption(String id, String label, String description, String iconName, boolean selected) {
            return new Item(TYPE_FILTER_OPTION, label, description, iconName, null, id, null, null, null, null, null, false, false, selected);
        }

        static Item message(ChatSearchIndex.Match match, boolean showDayHeading, boolean showRoomLabel,
                            boolean dayGrouped) {
            return new Item(TYPE_MESSAGE, null, null, null, null, null, null, match, null, null, null,
                    showDayHeading, showRoomLabel, dayGrouped);
        }

        static Item mediaRow(ChatMediaRows.Row<ChatSearchIndex.Match> row) {
            Item item = new Item(TYPE_MEDIA_ROW, null, null, null, null, null, null, null, row.cells, null, null,
                    false, false, false);
            item.mediaRow = row;
            return item;
        }

        /** Media in the same two columns as Reddit Search. */
        static List<Item> media(List<ChatSearchIndex.Match> matches) {
            List<Item> out = new ArrayList<>();
            for (ChatMediaRows.Row<ChatSearchIndex.Match> row : ChatMediaRows.masonry(matches)) out.add(mediaRow(row));
            return out;
        }

        static Item pin(ChatSearchIndex.Match match) {
            return new Item(TYPE_PIN, null, null, null, null, null, null, match, null, null, null, false, false, false);
        }

        static Item unresolvedPin(String eventId) {
            return new Item(TYPE_PIN, eventId, null, null, null, null, null, null, null, null, null, false, false, false);
        }

        static Item link(ChatSearchIndex.Match match, ChatQuery.LinkHit link, boolean showRoomLabel) {
            return new Item(TYPE_LINK, null, null, null, null, null, null, match, null, null, link, false, showRoomLabel, false);
        }

        static Item action(String label, String actionId) {
            return new Item(TYPE_ACTION, label, null, null, null, actionId, null, null, null, null, null, false, false, false);
        }

        static Item skeletonChat() {
            return new Item(TYPE_SKELETON_CHAT, null, null, null, null, null, null, null, null, null, null, false, false, false);
        }

        static Item skeletonMessage() {
            return new Item(TYPE_SKELETON_MESSAGE, null, null, null, null, null, null, null, null, null, null, false, false, false);
        }

        static Item skeletonMedia() {
            return new Item(TYPE_SKELETON_MEDIA, null, null, null, null, null, null, null, null, null, null, false, false, false);
        }
    }

    private final Context context;
    private final Object session;
    private final Callback callback;
    private final int bodyColor, metaColor, primaryColor, highlightColor, fieldColor, lineColor;
    private final Calendar calendar = Calendar.getInstance();
    private final java.text.DateFormat clock;
    private final SimpleDateFormat weekday, date, fullDate;
    private long today, yesterday, week;
    private int year;
    private String currentUserId;
    private Map<String, ChatPeople.Member> roomById = Collections.emptyMap();
    private ChatCache cache;
    private List<Item> items = Collections.emptyList();
    private List<String> nameHighlightTerms = Collections.emptyList();

    ChatSearchRows(Context context, Object session, Callback callback) {
        this.context = context;
        this.session = session;
        this.callback = callback;
        bodyColor = color(context, "rdt_body_text_color");
        metaColor = color(context, "rdt_meta_text_color");
        primaryColor = accent(context);
        fieldColor = color(context, "rdt_field_color");
        lineColor = color(context, "rdt_line_color");
        highlightColor = ChatSearchHighlight.color(context, false);
        Locale locale = context.getResources().getConfiguration().getLocales().get(0);
        clock = DateFormat.getTimeFormat(context);
        weekday = new SimpleDateFormat("EEEE", locale);
        date = new SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, "MMMd"), locale);
        fullDate = new SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, "yMMMd"), locale);
    }

    void setIdentityContext(String userId, Map<String, ChatPeople.Member> rooms, ChatCache cache) {
        this.cache = cache;
        this.currentUserId = userId;
        this.roomById = rooms == null ? Collections.emptyMap() : rooms;
    }

    void update(List<Item> nextItems, List<String> nameTerms) {
        this.items = nextItems == null ? Collections.emptyList() : nextItems;
        this.nameHighlightTerms = nameTerms == null ? Collections.emptyList() : nameTerms;
        calendar.setTimeInMillis(System.currentTimeMillis());
        year = calendar.get(Calendar.YEAR);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        today = calendar.getTimeInMillis();
        calendar.add(Calendar.DATE, -1);
        yesterday = calendar.getTimeInMillis();
        calendar.add(Calendar.DATE, -5);
        week = calendar.getTimeInMillis();
        notifyDataSetChanged();
    }

    @Override public int getCount() { return items.size(); }
    @Override public Item getItem(int position) { return items.get(position); }
    @Override public long getItemId(int position) { return position; }
    @Override public int getViewTypeCount() { return VIEW_TYPE_COUNT; }
    @Override public int getItemViewType(int position) { return items.get(position).type; }

    @Override
    public boolean isEnabled(int position) {
        int type = items.get(position).type;
        if (type == TYPE_SECTION || type == TYPE_RECENT_QUERY || type == TYPE_MEDIA_ROW
                || type == TYPE_SKELETON_CHAT || type == TYPE_SKELETON_MESSAGE || type == TYPE_SKELETON_MEDIA) {
            return false;
        }
        if (type == TYPE_PIN && items.get(position).match == null) return false;
        return true;
    }

    String formatDayHeading(long stamp) {
        if (stamp >= today) return context.getString(string(context, "today"));
        if (stamp >= yesterday) return context.getString(string(context, "yesterday"));
        if (stamp >= week) return weekday.format(stamp);
        calendar.setTimeInMillis(stamp);
        return calendar.get(Calendar.YEAR) == year ? date.format(stamp) : fullDate.format(stamp);
    }

    private String formatClockTime(long stamp) {
        return stamp <= 0 ? "" : clock.format(stamp);
    }

    /** A list of chats needs the clock only for today. */
    private String formatDay(long stamp) {
        return stamp <= 0 ? "" : stamp >= today ? clock.format(stamp) : formatDayHeading(stamp);
    }

    private String formatCompactTime(long stamp) {
        if (stamp <= 0) return "";
        if (stamp >= today) return clock.format(stamp);
        if (stamp >= week) return weekday.format(stamp) + " " + clock.format(stamp);
        calendar.setTimeInMillis(stamp);
        return calendar.get(Calendar.YEAR) == year ? date.format(stamp) : fullDate.format(stamp);
    }

    @Override
    public View getView(int position, View recycled, ViewGroup parent) {
        Item item = items.get(position);
        switch (item.type) {
            case TYPE_SECTION: {
                SectionRow row = recycled == null ? new SectionRow(context) : (SectionRow) recycled;
                row.bind(item);
                return row;
            }
            case TYPE_RECENT_QUERY: {
                HorizontalScrollView scroller = (HorizontalScrollView) recycled;
                LinearLayout strip;
                if (scroller == null) {
                    scroller = new HorizontalScrollView(context);
                    scroller.setHorizontalScrollBarEnabled(false);
                    scroller.setOverScrollMode(View.OVER_SCROLL_NEVER);
                    strip = new LinearLayout(context);
                    strip.setOrientation(LinearLayout.HORIZONTAL);
                    strip.setPaddingRelative(dp(context, 16), dp(context, 2), dp(context, 16), dp(context, 8));
                    scroller.addView(strip, new ViewGroup.LayoutParams(-2, -2));
                } else {
                    strip = (LinearLayout) scroller.getChildAt(0);
                    strip.removeAllViews();
                }
                List<String> queries = item.recentQueries;
                if (queries != null) {
                    int clockIcon = icon(context, "icon_clock");
                    for (int i = 0; i < queries.size(); i++) {
                        final String q = queries.get(i);
                        LinearLayout chip = new LinearLayout(context);
                        chip.setOrientation(LinearLayout.HORIZONTAL);
                        chip.setGravity(Gravity.CENTER_VERTICAL);
                        chip.setMinimumHeight(dp(context, 34));
                        chip.setPaddingRelative(dp(context, 10), dp(context, 6), dp(context, 12), dp(context, 6));
                        GradientDrawable bg = new GradientDrawable();
                        bg.setColor(fieldColor);
                        bg.setCornerRadius(dp(context, 17));
                        chip.setBackground(bg);
                        chip.setForeground(context.getDrawable(attribute(context, android.R.attr.selectableItemBackground)));

                        ImageView clockView = new ImageView(context);
                        clockView.setImageResource(clockIcon);
                        clockView.setImageTintList(ColorStateList.valueOf(metaColor));
                        clockView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(context, 14), dp(context, 14));
                        ip.setMarginEnd(dp(context, 6));
                        chip.addView(clockView, ip);

                        TextView label = text(context, "Body.Small");
                        label.setText(q);
                        label.setTextColor(bodyColor);
                        label.setSingleLine(true);
                        label.setMaxWidth(dp(context, 180));
                        label.setEllipsize(TextUtils.TruncateAt.END);
                        chip.addView(label);

                        if (Diagnostics.RECORDING) Diagnostics.watch(chip, "recent.query");
                        chip.setOnClickListener(v -> callback.onRecentClick(q));
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(context, 34));
                        if (i > 0) lp.setMarginStart(dp(context, 8));
                        strip.addView(chip, lp);
                    }
                }
                return scroller;
            }
            case TYPE_PERSON: {
                PersonRow row = recycled == null ? new PersonRow(context) : (PersonRow) recycled;
                row.bind(item);
                if (Diagnostics.RECORDING) Diagnostics.delegated(row, "results.person");
                return row;
            }
            case TYPE_FILTER_OPTION: {
                FilterOptionRow row = recycled == null ? new FilterOptionRow(context) : (FilterOptionRow) recycled;
                row.bind(item);
                if (Diagnostics.RECORDING) Diagnostics.delegated(row, "results.filter_option");
                return row;
            }
            case TYPE_MESSAGE: {
                MessageRow row = recycled == null ? new MessageRow(context) : (MessageRow) recycled;
                row.bind(item);
                if (Diagnostics.RECORDING) Diagnostics.delegated(row, "results.message");
                return row;
            }
            case TYPE_MEDIA_ROW: {
                MediaGridRow row = recycled == null ? new MediaGridRow(context) : (MediaGridRow) recycled;
                row.bind(item.mediaRow);
                return row;
            }
            case TYPE_PIN: {
                PinRow row = recycled == null ? new PinRow(context) : (PinRow) recycled;
                row.bind(item);
                if (Diagnostics.RECORDING && isEnabled(position)) Diagnostics.delegated(row, "results.pin");
                return row;
            }
            case TYPE_LINK: {
                LinkRow row = recycled == null ? new LinkRow(context) : (LinkRow) recycled;
                row.bind(item);
                if (Diagnostics.RECORDING) Diagnostics.delegated(row, "results.link");
                return row;
            }
            case TYPE_SKELETON_CHAT:
                return recycled != null ? recycled : ChatSkeletons.chatRow(context);
            case TYPE_SKELETON_MESSAGE:
                return recycled != null ? recycled : ChatSkeletons.messageRow(context);
            case TYPE_SKELETON_MEDIA:
                return recycled != null ? recycled : ChatSkeletons.mediaRow(context);
            case TYPE_ACTION:
            default: {
                TextView action = (TextView) recycled;
                if (action == null) {
                    action = text(context, "Body.Small");
                    action.setTextColor(primaryColor);
                    action.setTypeface(action.getTypeface(), Typeface.BOLD);
                    action.setGravity(Gravity.CENTER_VERTICAL);
                    action.setMinHeight(dp(context, 48));
                    action.setPaddingRelative(dp(context, 16), dp(context, 8), dp(context, 16), dp(context, 8));
                }
                action.setText(item.text);
                if (Diagnostics.RECORDING) Diagnostics.delegated(action, "results.action");
                return action;
            }
        }
    }

    // ---- Row ViewHolders ----------------------------------------------------------------------

    private final class SectionRow extends LinearLayout {
        final TextView title;
        final TextView action;

        SectionRow(Context context) {
            super(context);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            setPaddingRelative(dp(context, 16), dp(context, 10), dp(context, 8), dp(context, 4));
            title = text(context, "Body.Small");
            title.setTypeface(title.getTypeface(), Typeface.BOLD);
            title.setTextColor(metaColor);
            if (Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
            addView(title, new LayoutParams(0, -2, 1));

            action = text(context, "Body.Small");
            action.setTextColor(primaryColor);
            action.setTypeface(action.getTypeface(), Typeface.BOLD);
            action.setGravity(Gravity.CENTER);
            action.setMinHeight(dp(context, 44));
            action.setPaddingRelative(dp(context, 12), 0, dp(context, 12), 0);
            action.setBackgroundResource(attribute(context, android.R.attr.selectableItemBackground));
            addView(action);
        }

        void bind(Item item) {
            title.setText(item.text);
            if (item.actionLabel != null && !item.actionLabel.isEmpty()) {
                action.setVisibility(View.VISIBLE);
                action.setText(item.actionLabel);
                if (Diagnostics.RECORDING) Diagnostics.watch(action, "results.section");
                action.setOnClickListener(v -> {
                    if ("clear_recents".equals(item.actionId)) callback.onClearRecents();
                    else if (item.actionId != null) callback.onActionClick(item.actionId);
                });
            } else {
                action.setVisibility(View.GONE);
                action.setOnClickListener(null);
            }
        }
    }

    private final class PersonRow extends LinearLayout {
        private static final String UNBOUND = "\0UNBOUND";
        final ChatAvatarView avatar;
        final TextView name;
        final TextView time;
        final TextView subtitle;
        final TextView kind;
        final TextView badge;
        final ImageView check;
        String boundAvatar = UNBOUND;

        PersonRow(Context context) {
            super(context);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            setMinimumHeight(dp(context, 58));
            setPaddingRelative(dp(context, 12), 0, dp(context, 16), dp(context, 2));

            avatar = ChatPeople.createAvatarView(context);
            LayoutParams ap = new LayoutParams(dp(context, ChatAvatarView.ROW_WIDTH_DP), dp(context, ChatAvatarView.ROW_HEIGHT_DP));
            ap.setMarginEnd(dp(context, 8));
            addView(avatar, ap);

            LinearLayout col = new LinearLayout(context);
            col.setOrientation(VERTICAL);
            col.setPadding(0, dp(context, 6), 0, 0);
            name = text(context, "Body");
            name.setTypeface(name.getTypeface(), Typeface.BOLD);
            name.setTextColor(bodyColor);
            name.setSingleLine();
            name.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout top = new LinearLayout(context);
            top.setGravity(Gravity.CENTER_VERTICAL);
            top.addView(name, new LayoutParams(0, -2, 1));
            time = text(context, "Meta");
            time.setTextColor(metaColor);
            time.setPaddingRelative(dp(context, 8), 0, 0, 0);
            top.addView(time);
            col.addView(top, -1, -2);

            subtitle = text(context, "Body.Small");
            subtitle.setTextColor(metaColor);
            subtitle.setSingleLine();
            subtitle.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout bottom = new LinearLayout(context);
            bottom.setGravity(Gravity.CENTER_VERTICAL);
            bottom.addView(subtitle, new LayoutParams(0, -2, 1));
            kind = text(context, "Meta");
            kind.setTextColor(metaColor);
            kind.setSingleLine();
            kind.setPaddingRelative(dp(context, 8), 0, 0, 0);
            bottom.addView(kind);
            col.addView(bottom, -1, -2);
            addView(col, new LayoutParams(0, -2, 1));

            badge = text(context, "Meta");
            badge.setTypeface(badge.getTypeface(), Typeface.BOLD);
            badge.setTextColor(primaryColor);
            badge.setPaddingRelative(dp(context, 8), 0, 0, 0);
            addView(badge);

            check = new ImageView(context);
            check.setImageResource(icon(context, "icon_checkmark"));
            check.setImageTintList(ColorStateList.valueOf(primaryColor));
            check.setVisibility(View.GONE);
            LayoutParams cp = new LayoutParams(dp(context, 20), dp(context, 20));
            cp.setMarginStart(dp(context, 8));
            addView(check, cp);
        }

        void bind(Item item) {
            ChatPeople.Member person = item.person;
            String nextUrl = person.avatar == null ? "" : person.avatar;
            String bindKey = (person.group ? "G:" : "U:") + nextUrl;
            if (boundAvatar == UNBOUND || !boundAvatar.equals(bindKey)) {
                boundAvatar = bindKey;
                ChatPeople.bindAvatar(avatar, session, nextUrl, person.group);
            }
            SpannableStringBuilder title = new SpannableStringBuilder(
                    ChatSearchHighlight.markAll(person.name, nameHighlightTerms, highlightColor));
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
            ChatSearchIndex.Message last = person.room && cache != null ? cache.latest(person.id) : null;
            if (item.subtitle != null) {
                sub = item.subtitle;
            } else if (last != null) {
                sub = ChatPreview.text(context, last, person.group, currentUserId);
            } else if (person.room && cache != null && cache.silent.contains(person.id)) {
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
            time.setText(formatDay(Math.max(person.active, last == null ? 0 : last.timestamp)));
            badge.setText(person.host ? context.getString(string(context, "host")) : "");
            badge.setVisibility(person.host ? View.VISIBLE : View.GONE);
            check.setVisibility(item.selected ? View.VISIBLE : View.GONE);
        }
    }

    /** Clean full-screen suggestion row for inline `has:` picking (Screenshot 2 pattern adapted to Reddit). */
    private final class FilterOptionRow extends LinearLayout {
        final ImageView optionIcon;
        final TextView title;
        final TextView desc;
        final ImageView check;

        FilterOptionRow(Context context) {
            super(context);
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
            title.setTextColor(bodyColor);
            title.setTypeface(title.getTypeface(), Typeface.BOLD);
            title.setSingleLine();
            col.addView(title);

            desc = text(context, "Meta");
            desc.setTextColor(metaColor);
            desc.setSingleLine();
            desc.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(desc);
            addView(col, new LayoutParams(0, -2, 1));

            check = new ImageView(context);
            check.setImageResource(icon(context, "icon_checkmark"));
            check.setImageTintList(ColorStateList.valueOf(primaryColor));
            check.setVisibility(View.GONE);
            addView(check, new LayoutParams(dp(context, 20), dp(context, 20)));
        }

        void bind(Item item) {
            optionIcon.setImageResource(icon(context, item.iconName));
            optionIcon.setImageTintList(ColorStateList.valueOf(item.selected ? primaryColor : bodyColor));
            title.setText(item.text);
            title.setTextColor(item.selected ? primaryColor : bodyColor);
            desc.setText(item.subtitle == null ? "" : item.subtitle);
            desc.setVisibility(item.subtitle == null || item.subtitle.isEmpty() ? View.GONE : View.VISIBLE);
            check.setVisibility(item.selected ? View.VISIBLE : View.GONE);
        }
    }

    private static boolean sameIdentity(String a, String b) {
        if (a == null || b == null) return false;
        String na = stripHandle(a);
        String nb = stripHandle(b);
        return !na.isEmpty() && na.equalsIgnoreCase(nb);
    }

    private CharSequence byline(ChatSearchIndex.Message message) {
        return ChatPreview.name(context, ChatPreview.author(context, message), message.gone);
    }

    private static String stripHandle(String value) {
        String s = value.trim();
        if (s.regionMatches(true, 0, "u/", 0, 2)) s = s.substring(2);
        return s;
    }

    private final class MessageRow extends LinearLayout {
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

        MessageRow(Context context) {
            super(context);
            setOrientation(VERTICAL);
            setPaddingRelative(dp(context, 12), dp(context, 4), dp(context, 16), dp(context, 8));

            // Centered date divider with hairline rules on both sides: ────  Nov 28  ────
            dividerRow = new LinearLayout(context);
            dividerRow.setOrientation(HORIZONTAL);
            dividerRow.setGravity(Gravity.CENTER_VERTICAL);
            dividerRow.setPadding(dp(context, 2), dp(context, 6), 0, dp(context, 8));
            int ruleH = Math.max(1, dp(context, 1) / 2);
            View leftRule = new View(context);
            leftRule.setBackgroundColor(lineColor);
            dividerRow.addView(leftRule, new LayoutParams(0, ruleH, 1f));

            heading = text(context, "Body.Small");
            heading.setTypeface(heading.getTypeface(), Typeface.BOLD);
            heading.setTextColor(metaColor);
            heading.setPadding(dp(context, 12), 0, dp(context, 12), 0);
            if (Build.VERSION.SDK_INT >= 28) heading.setAccessibilityHeading(true);
            dividerRow.addView(heading, new LayoutParams(-2, -2));

            View rightRule = new View(context);
            rightRule.setBackgroundColor(lineColor);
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
            sender.setTextColor(bodyColor);
            sender.setSingleLine();
            sender.setEllipsize(TextUtils.TruncateAt.END);
            byline.addView(sender, new LayoutParams(0, -2, 1));

            time = text(context, "Meta");
            time.setTextColor(metaColor);
            time.setPaddingRelative(dp(context, 8), 0, 0, 0);
            byline.addView(time);

            excerpt = text(context, "Body");
            excerpt.setTextColor(bodyColor);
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

        void bind(Item item) {
            ChatSearchIndex.Match match = item.match;
            ChatSearchIndex.Message msg = match.message;
            dividerRow.setVisibility(item.showDayHeading ? View.VISIBLE : View.GONE);
            if (item.showDayHeading) heading.setText(formatDayHeading(msg.timestamp));

            boolean isSelf = msg.isSelf(currentUserId);
            ChatPeople.Member roomMeta = msg.roomId == null ? null : roomById.get(msg.roomId);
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
                avatarUrl = msg.avatar == null ? "" : msg.avatar;
            }
            if (avatarUrl == null) avatarUrl = "";
            String avatarKey = (isGroupAvatar ? "G:" : "U:") + avatarUrl;
            if (boundAvatar == UNBOUND || !boundAvatar.equals(avatarKey)) {
                boundAvatar = avatarKey;
                ChatPeople.bindAvatar(avatar, session, avatarUrl, isGroupAvatar);
            }

            boolean showYouPrefix = false;
            if (globalDirect) {
                // A chat nobody could name yet still has a named person in its messages.
                sender.setText(ChatPreview.name(context, roomMeta.placeholder && !isSelf
                        && !ChatNames.weak(msg.sender) ? msg.sender : roomMeta.name, roomMeta.gone));
                showYouPrefix = isSelf;
            } else if (globalGroup) {
                CharSequence primaryName = isSelf ? roomMeta.name : byline(msg);
                showYouPrefix = isSelf;
                if (!isSelf && !msg.roomName.isEmpty() && !sameIdentity(msg.roomName, msg.sender)) {
                    SpannableStringBuilder sb = new SpannableStringBuilder(primaryName);
                    int sepStart = sb.length();
                    sb.append(" · ").append(msg.roomName);
                    sb.setSpan(new ForegroundColorSpan(metaColor), sepStart, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    sb.setSpan(new StyleSpan(Typeface.NORMAL), sepStart, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    sender.setText(sb);
                } else {
                    sender.setText(primaryName);
                }
            } else {
                boolean appendRoom = item.showRoomLabel && !msg.roomName.isEmpty()
                        && !sameIdentity(msg.roomName, msg.sender);
                if (appendRoom) {
                    SpannableStringBuilder sb = new SpannableStringBuilder(byline(msg));
                    int sepStart = sb.length();
                    sb.append(" · ").append(msg.roomName);
                    sb.setSpan(new ForegroundColorSpan(metaColor), sepStart, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    sb.setSpan(new StyleSpan(Typeface.NORMAL), sepStart, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    sender.setText(sb);
                } else {
                    sender.setText(isSelf ? context.getString(string(context, "you")) : byline(msg));
                }
            }

            time.setText(item.selected ? formatClockTime(msg.timestamp) : formatCompactTime(msg.timestamp));

            if (msg.isMedia()) {
                if (showYouPrefix) {
                    excerpt.setVisibility(View.VISIBLE);
                    excerpt.setTextColor(metaColor);
                    excerpt.setText(context.getString(string(context, "you_label")));
                } else if (!match.matchedTerms.isEmpty() && !msg.body.isEmpty()) {
                    excerpt.setVisibility(View.VISIBLE);
                    excerpt.setTextColor(bodyColor);
                    excerpt.setText(ChatSearchHighlight.markAll(match.excerpt(), match.matchedTerms, highlightColor));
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
                    ChatPeople.bindMedia(mediaThumb, session, url, Math.max(dims[0], dims[1]),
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
                excerpt.setTextColor(bodyColor);
                String snippet = match.excerpt();
                CharSequence highlighted = ChatSearchHighlight.markAll(snippet, match.matchedTerms, highlightColor);
                if (showYouPrefix) {
                    String prefix = context.getString(string(context, "you_prefix"));
                    SpannableStringBuilder sb = new SpannableStringBuilder(prefix);
                    sb.setSpan(new ForegroundColorSpan(metaColor), 0, prefix.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    sb.append(highlighted);
                    excerpt.setText(sb);
                } else {
                    excerpt.setText(highlighted);
                }
            }
        }
    }

    /** Bounded two-column masonry blocks keep ListView recycling and reading order. */
    private final class MediaGridRow extends android.view.ViewGroup {
        private static final String UNBOUND = "\0UNBOUND";
        final FrameLayout[] tiles = new FrameLayout[ChatMediaRows.BATCH];
        final GradientDrawable[] tileBgs = new GradientDrawable[ChatMediaRows.BATCH];
        final ChatSkeletons.MediaImageView[] images = new ChatSkeletons.MediaImageView[ChatMediaRows.BATCH];
        final TextView[] badges = new TextView[ChatMediaRows.BATCH];
        final String[] boundUrls = new String[ChatMediaRows.BATCH];
        final TextView[] labels = new TextView[ChatMediaRows.BATCH];
        final int[] lefts = new int[ChatMediaRows.BATCH], tops = new int[ChatMediaRows.BATCH];
        private final int gap, pad;
        private ChatMediaRows.Row<ChatSearchIndex.Match> row;

        MediaGridRow(Context context) {
            super(context);
            pad = dp(context, 16);
            gap = dp(context, 12);
            setPaddingRelative(pad, 0, pad, 0);
            java.util.Arrays.fill(boundUrls, UNBOUND);
            for (int i = 0; i < ChatMediaRows.BATCH; i++) {
                FrameLayout tile = new FrameLayout(context);
                GradientDrawable bg = ChatPeople.createMediaSkeleton(context, 12);
                tile.setBackground(bg);
                tile.setClipToOutline(true);
                tile.setForeground(context.getDrawable(attribute(context, android.R.attr.selectableItemBackground)));

                View shimmer = ChatSkeletons.shimmerSurface(context, 12);
                tile.addView(shimmer, new FrameLayout.LayoutParams(-1, -1));

                ChatSkeletons.MediaImageView img = new ChatSkeletons.MediaImageView(context);
                img.attachShimmer(shimmer);
                img.setScaleType(ImageView.ScaleType.FIT_CENTER);
                tile.addView(img, new FrameLayout.LayoutParams(-1, -1));

                TextView gif = text(context, "Meta");
                gif.setText(string(context, "gif_badge"));
                gif.setTextColor(Color.WHITE);
                gif.setTypeface(gif.getTypeface(), Typeface.BOLD);
                GradientDrawable pill = new GradientDrawable();
                pill.setColor(Color.argb(0xB8, 0, 0, 0));
                pill.setCornerRadius(dp(context, 4));
                gif.setBackground(pill);
                gif.setPadding(dp(context, 5), dp(context, 1), dp(context, 5), dp(context, 1));
                FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END);
                bp.setMargins(dp(context, 6), dp(context, 6), dp(context, 6), dp(context, 6));
                tile.addView(gif, bp);

                addView(tile);
                TextView label = text(context, "Body");
                label.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14);
                label.setIncludeFontPadding(false);
                label.setMaxLines(2);
                label.setEllipsize(TextUtils.TruncateAt.END);
                label.setTextColor(color(context, "rdt_ds_color_tone1"));
                label.setTypeface(label.getTypeface(), Typeface.BOLD);
                label.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
                label.setPadding(0, dp(context, 5), 0, 0);
                addView(label);
                label.setOnClickListener(v -> tile.performClick());
                labels[i] = label;
                tiles[i] = tile;
                tileBgs[i] = bg;
                images[i] = img;
                badges[i] = gif;
            }
        }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            int width = MeasureSpec.getSize(widthSpec);
            int inner = width - getPaddingLeft() - getPaddingRight();
            int count = row == null ? 0 : row.cells.size();
            if (count == 0) {
                setMeasuredDimension(width, getPaddingTop() + getPaddingBottom());
                return;
            }
            int w = ChatMediaRows.size(inner, gap);
            int exact = MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY);
            int start = getPaddingTop(), end = start;
            for (int i = 0; i < count; i++) {
                ChatSearchIndex.Message m = row.cells.get(i).message;
                int mw = m.mediaWidth, mh = m.mediaHeight;
                android.graphics.drawable.Drawable preview = images[i].getDrawable();
                if ((mw <= 0 || mh <= 0) && preview != null) {
                    mw = preview.getIntrinsicWidth();
                    mh = preview.getIntrinsicHeight();
                }
                int h = ChatMediaRows.height(w, mw, mh);
                boolean first = start <= end;
                lefts[i] = first != (getLayoutDirection() == LAYOUT_DIRECTION_RTL) ? pad : width - pad - w;
                tops[i] = first ? start : end;
                tiles[i].measure(exact, MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
                labels[i].measure(exact, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                int bottom = tops[i] + h + (labels[i].getVisibility() == GONE ? 0 : labels[i].getMeasuredHeight()) + gap;
                if (first) start = bottom;
                else end = bottom;
            }
            setMeasuredDimension(width, Math.max(start, end) + getPaddingBottom());
        }

        @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
            for (int i = 0; row != null && i < row.cells.size(); i++) {
                int x = lefts[i], y = tops[i], right = x + tiles[i].getMeasuredWidth();
                int bottom = y + tiles[i].getMeasuredHeight();
                tiles[i].layout(x, y, right, bottom);
                labels[i].layout(x, bottom, right, bottom + labels[i].getMeasuredHeight());
            }
        }

        void bind(ChatMediaRows.Row<ChatSearchIndex.Match> next) {
            row = next;
            List<ChatSearchIndex.Match> cells = next == null ? null : next.cells;
            int sizePx = dp(context, 200);
            for (int i = 0; i < ChatMediaRows.BATCH; i++) {
                if (cells != null && i < cells.size()) {
                    ChatSearchIndex.Match match = cells.get(i);
                    ChatSearchIndex.Message msg = match.message;
                    boolean sticker = "sticker".equals(msg.media);
                    tiles[i].setVisibility(View.VISIBLE);
                    tiles[i].setBackground(sticker ? null : tileBgs[i]);
                    tiles[i].setClipToOutline(!sticker);
                    if (Diagnostics.RECORDING) Diagnostics.watch(tiles[i], "results.media");
                    tiles[i].setOnClickListener(v -> callback.onMediaClick(match));
                    String caption = ChatMediaRows.caption(msg.body, "");
                    labels[i].setText(caption);
                    labels[i].setVisibility(caption.isEmpty() ? GONE : VISIBLE);
                    tiles[i].setContentDescription((caption.isEmpty() ? "" : caption + ", ") +
                            (msg.isGif() ? context.getString(string(context, "gif"))
                                    : context.getString(string(context, "image")))
                                    + (msg.sender.isEmpty() ? "" : ", " + msg.sender));
                    String url = msg.mediaUrl == null ? "" : msg.mediaUrl;
                    if (msg.isGif()) {
                        badges[i].setText(string(context, "gif_badge"));
                        badges[i].setVisibility(View.VISIBLE);
                    } else if (sticker && url.isEmpty()) {
                        badges[i].setText(string(context, "sticker_badge"));
                        badges[i].setVisibility(View.VISIBLE);
                    } else if (url.isEmpty()) {
                        badges[i].setText(string(context, "image_badge"));
                        badges[i].setVisibility(View.VISIBLE);
                    } else {
                        badges[i].setVisibility(View.GONE);
                    }
                    String bindKey = (sticker ? "S:" : "M:") + url;
                    if (boundUrls[i] == UNBOUND || !boundUrls[i].equals(bindKey)) {
                        boundUrls[i] = bindKey;
                        images[i].prepare(sticker, !url.isEmpty());
                        ChatPeople.bindMedia(images[i], session, url, sizePx,
                                ImageView.ScaleType.FIT_CENTER);
                    }
                } else {
                    labels[i].setVisibility(GONE);
                    labels[i].setText(null);
                    tiles[i].setContentDescription(null);
                    tiles[i].setVisibility(View.GONE);
                    tiles[i].setOnClickListener(null);
                    if (boundUrls[i] != UNBOUND && !boundUrls[i].isEmpty()) {
                        boundUrls[i] = "";
                        ChatPeople.cancelImage(images[i]);
                        images[i].setImageDrawable(null);
                    }
                }
            }
            requestLayout();
        }
    }

    private final class PinRow extends LinearLayout {
        final ImageView pinIcon;
        final TextView body;
        final TextView meta;

        PinRow(Context context) {
            super(context);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.TOP);
            setMinimumHeight(dp(context, 56));
            setPaddingRelative(dp(context, 16), dp(context, 10), dp(context, 16), dp(context, 10));

            pinIcon = new ImageView(context);
            pinIcon.setImageResource(icon(context, "icon_pin"));
            pinIcon.setImageTintList(ColorStateList.valueOf(metaColor));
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
            meta.setTextColor(metaColor);
            meta.setPadding(0, dp(context, 3), 0, 0);
            meta.setSingleLine();
            meta.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(meta);
            addView(col, new LayoutParams(0, -2, 1));
        }

        void bind(Item item) {
            if (item.match == null) {
                body.setTextColor(metaColor);
                body.setText(string(context, "pin_unavailable"));
                meta.setVisibility(View.GONE);
                return;
            }
            ChatSearchIndex.Message msg = item.match.message;
            body.setTextColor(bodyColor);
            String snippet = item.match.excerpt();
            if (snippet.isEmpty() && msg.isMedia()) {
                snippet = msg.isGif() ? context.getString(string(context, "gif"))
                        : context.getString(string(context, "image"));
            }
            body.setText(ChatSearchHighlight.markAll(snippet, item.match.matchedTerms, highlightColor));
            String stamp = formatCompactTime(msg.timestamp);
            meta.setText(msg.sender.isEmpty() ? stamp : new SpannableStringBuilder(byline(msg)).append(" · " + stamp));
            meta.setVisibility(View.VISIBLE);
        }
    }

    private final class LinkRow extends LinearLayout {
        final TextView domain;
        final TextView url;
        final TextView meta;

        LinkRow(Context context) {
            super(context);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.TOP);
            setMinimumHeight(dp(context, 56));
            setPaddingRelative(dp(context, 16), dp(context, 10), dp(context, 16), dp(context, 10));

            ImageView linkIcon = new ImageView(context);
            linkIcon.setImageResource(icon(context, "icon_link"));
            linkIcon.setImageTintList(ColorStateList.valueOf(metaColor));
            LayoutParams ip = new LayoutParams(dp(context, 20), dp(context, 20));
            ip.topMargin = dp(context, 2);
            ip.setMarginEnd(dp(context, 12));
            addView(linkIcon, ip);

            LinearLayout col = new LinearLayout(context);
            col.setOrientation(VERTICAL);
            domain = text(context, "Body.Small");
            domain.setTypeface(domain.getTypeface(), Typeface.BOLD);
            domain.setTextColor(bodyColor);
            domain.setSingleLine();
            domain.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(domain);

            url = text(context, "Body");
            url.setTextColor(primaryColor);
            url.setMaxLines(2);
            url.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(url);

            meta = text(context, "Meta");
            meta.setTextColor(metaColor);
            meta.setPadding(0, dp(context, 2), 0, 0);
            meta.setSingleLine();
            meta.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(meta);
            addView(col, new LayoutParams(0, -2, 1));
        }

        void bind(Item item) {
            ChatSearchIndex.Message msg = item.match.message;
            domain.setText(item.link.domain);
            url.setText(ChatSearchHighlight.markAll(item.link.display, item.match.matchedTerms, highlightColor));
            String stamp = formatCompactTime(msg.timestamp);
            SpannableStringBuilder line = new SpannableStringBuilder();
            if (!msg.roomName.isEmpty() && item.showRoomLabel) line.append(msg.roomName).append(" · ");
            if (!msg.sender.isEmpty()) line.append(byline(msg)).append(" · ");
            meta.setText(line.append(stamp));
        }
    }
}
