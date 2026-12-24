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
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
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
    /** The day divider above a day's media, the same divider Messages shows. */
    static final int TYPE_DAY = 12;
    private static final int VIEW_TYPE_COUNT = 13;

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
            Item item = new Item(TYPE_MEDIA_ROW, null, null, null, null, null, null, row.cells.get(0), row.cells,
                    null, null, false, false, false);
            item.mediaRow = row;
            return item;
        }

        static Item day(ChatSearchIndex.Match first) {
            return new Item(TYPE_DAY, null, null, null, null, null, null, first, null, null, null, true, false, false);
        }

        /** Media in the same two columns as Reddit Search, under one divider per day like Messages. */
        static List<Item> media(List<ChatSearchIndex.Match> matches, int labels,
                                java.util.function.Function<ChatSearchIndex.Message, String> text) {
            List<Item> out = new ArrayList<>();
            java.util.function.ToIntFunction<ChatSearchIndex.Match> labelDp = match ->
                    (ChatMediaRows.sender(labels) ? 32 : 0)
                    + (ChatMediaRows.message(labels) && !text.apply(match.message).isEmpty() ? 46 : 0);
            Calendar calendar = Calendar.getInstance();
            int start = 0;
            long day = -1;
            for (int i = 0; i <= matches.size(); i++) {
                long next = -1;
                if (i < matches.size()) {
                    calendar.setTimeInMillis(matches.get(i).message.timestamp);
                    next = calendar.get(Calendar.YEAR) * 1000L + calendar.get(Calendar.DAY_OF_YEAR);
                }
                if (i > 0 && next == day) continue;
                if (i > start) {
                    List<ChatSearchIndex.Match> group = matches.subList(start, i);
                    out.add(day(group.get(0)));
                    for (ChatMediaRows.Row<ChatSearchIndex.Match> row : ChatMediaRows.masonry(group, labelDp))
                        out.add(mediaRow(row));
                }
                start = i;
                day = next;
            }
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

    final Context context;
    final Object session;
    final Callback callback;
    final int bodyColor, metaColor, primaryColor, highlightColor, fieldColor, lineColor;
    private final Calendar calendar = Calendar.getInstance();
    private final java.text.DateFormat clock;
    private final SimpleDateFormat weekday, date, fullDate;
    private long today, yesterday, week;
    private int year;
    String currentUserId;
    Map<String, ChatPeople.Member> roomById = Collections.emptyMap();
    ChatCache cache;
    private List<Item> items = Collections.emptyList();
    List<String> nameHighlightTerms = Collections.emptyList();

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

    java.util.Set<String> unread = Collections.emptySet();

    void setIdentityContext(String userId, Map<String, ChatPeople.Member> rooms, ChatCache cache,
                            java.util.Set<String> unread) {
        this.unread = unread;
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
        if (type == TYPE_SECTION || type == TYPE_RECENT_QUERY || type == TYPE_MEDIA_ROW || type == TYPE_DAY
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

    String formatClockTime(long stamp) {
        return stamp <= 0 ? "" : clock.format(stamp);
    }

    /** A list of chats needs the clock only for today. */
    String formatDay(long stamp) {
        return stamp <= 0 ? "" : stamp >= today ? clock.format(stamp) : formatDayHeading(stamp);
    }

    String formatCompactTime(long stamp) {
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
                ChatSearchRowViews.SectionRow row = recycled == null ? new ChatSearchRowViews.SectionRow(context, this) : (ChatSearchRowViews.SectionRow) recycled;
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
                ChatSearchRowViews.PersonRow row = recycled == null ? new ChatSearchRowViews.PersonRow(context, this) : (ChatSearchRowViews.PersonRow) recycled;
                row.bind(item);
                if (Diagnostics.RECORDING) Diagnostics.delegated(row, "results.person");
                return row;
            }
            case TYPE_FILTER_OPTION: {
                ChatSearchRowViews.FilterOptionRow row = recycled == null ? new ChatSearchRowViews.FilterOptionRow(context, this) : (ChatSearchRowViews.FilterOptionRow) recycled;
                row.bind(item);
                if (Diagnostics.RECORDING) Diagnostics.delegated(row, "results.filter_option");
                return row;
            }
            case TYPE_MESSAGE: {
                ChatMessageRow row = recycled == null ? new ChatMessageRow(context, this) : (ChatMessageRow) recycled;
                row.bind(item);
                if (Diagnostics.RECORDING) Diagnostics.delegated(row, "results.message");
                return row;
            }
            case TYPE_MEDIA_ROW: {
                ChatMediaGrid row = recycled == null
                        ? new ChatMediaGrid(context, session, callback, this::formatDay, this::mediaIdentity,
                                this::mediaText)
                        : (ChatMediaGrid) recycled;
                row.bind(item.mediaRow);
                return row;
            }
            case TYPE_DAY: {
                ChatSearchRowViews.DayRow row = recycled == null ? new ChatSearchRowViews.DayRow(context, this) : (ChatSearchRowViews.DayRow) recycled;
                row.heading.setText(formatDayHeading(item.match.message.timestamp));
                return row;
            }
            case TYPE_PIN: {
                ChatSearchRowViews.PinRow row = recycled == null ? new ChatSearchRowViews.PinRow(context, this) : (ChatSearchRowViews.PinRow) recycled;
                row.bind(item);
                if (Diagnostics.RECORDING && isEnabled(position)) Diagnostics.delegated(row, "results.pin");
                return row;
            }
            case TYPE_LINK: {
                ChatSearchRowViews.LinkRow row = recycled == null ? new ChatSearchRowViews.LinkRow(context, this) : (ChatSearchRowViews.LinkRow) recycled;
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

    ChatMediaRows.Identity mediaIdentity(ChatSearchIndex.Message message) {
        int mode = ChatPreferences.media(context, ChatPreferences.MEDIA_IDENTITY);
        ChatPeople.Member room = message.roomId == null ? null : roomById.get(message.roomId);
        return ChatMediaRows.resolveIdentity(message, room, currentUserId, mode,
                ChatPreview.author(context, message), senderAvatar(message));
    }

    private String mediaText(ChatSearchIndex.Message message) {
        return cache == null ? ChatMediaText.of(message, null) : cache.index.mediaText(message);
    }

    String senderAvatar(ChatSearchIndex.Message message) {
        ChatPeople.Member room = roomById.get(message.roomId);
        if (room != null && !room.group && !message.isSelf(currentUserId)
                && room.avatar != null && !room.avatar.isEmpty()) return room.avatar;
        return cache == null ? message.avatar : cache.resolveAvatar(message.senderId, message.avatar);
    }

    CharSequence byline(ChatSearchIndex.Message message) {
        return ChatPreview.name(context, ChatPreview.author(context, message), message.gone);
    }
}
