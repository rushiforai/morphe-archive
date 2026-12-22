package app.tweakbox.extension.reddit;

import android.app.Activity;
import android.content.Context;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;

/**
 * The filter buttons in every profile tab's header, drawn with Reddit's own Feed Options pill: the tab's sort or what
 * it shows, Subreddit, and Filters. Each opens Reddit's own Feed options sheet or the shared name picker, and says
 * what is on. They share one strip that scrolls sideways when they do not fit.
 */
public final class FilterPills {
    private static volatile WeakReference<Object> savedModel = new WeakReference<>(null);
    /** Our sort header element on the Comments tab; Reddit draws it with its sort header, we draw the pill. */
    static final String COMMENT_HEADER = "tweakbox_comment_filters";

    private FilterPills() {}

    public static boolean enabled() { return ExtraFeatures.read(ExtraFeatures.FEED_FILTERS); }

    static String key(String owner, String list) { return "l/" + owner.toLowerCase(java.util.Locale.ROOT) + "/" + list; }

    /** Reddit's sort header on History. The tabs pinned to one of its lists get that list's name after it. */
    private static final String HISTORY_HEADER = "history_sort_header";

    /** The header id for a feed that Reddit builds as History, so each pinned tab keeps its own buttons. */
    public static String headerId(Object dataSource) {
        String list = ListFilters.listForSort(OwnProfileLists.pinnedSortOfDataSource(dataSource));
        return list == null ? HISTORY_HEADER : HISTORY_HEADER + ":" + list;
    }

    /** Hidden, Upvoted or Downvoted for the signed-in owner whose tab this header belongs to, or null. */
    static String pinnedList(String element) {
        String owner = PersonalLists.owner();
        if (element == null || owner == null || !element.startsWith(HISTORY_HEADER + ":")) return null;
        String list = element.substring(HISTORY_HEADER.length() + 1);
        return enabled() && PersonalListOptions.active(owner, list) ? list : null;
    }

    /** Element id for our Comments tab sort header, scoped to one profile username when known. */
    static String commentHeaderId(String username) {
        if (username == null || username.isEmpty()) return COMMENT_HEADER;
        return COMMENT_HEADER + ":" + username.toLowerCase(Locale.ROOT);
    }

    static boolean isCommentHeader(String elementId) {
        return COMMENT_HEADER.equals(elementId)
                || (elementId != null && elementId.startsWith(COMMENT_HEADER + ":"));
    }

    static String commentScopeFromElement(String element) {
        String prefix = COMMENT_HEADER + ":";
        if (element != null && element.startsWith(prefix)) {
            String username = element.substring(prefix.length());
            if (!username.isEmpty()) return "u/" + username.toLowerCase(Locale.ROOT);
        }
        return ActivityFilters.profileScope();
    }

    /** True on the native History tab's sort header (Recent, or switched to Upvoted/Downvoted/Hidden). */
    static boolean isHistoryHeader(String element, String sortName) {
        return enabled()
                && PersonalLists.owner() != null
                && HISTORY_HEADER.equals(element)
                && ("RECENT".equals(sortName)
                        || "UPVOTED".equals(sortName)
                        || "DOWNVOTED".equals(sortName)
                        || "HIDDEN".equals(sortName));
    }

    /** True when the sort bar for this row draws our Feed Options pill instead of Reddit's dropdown. */
    public static boolean usesSortPill(Object sortState, Object onClick) {
        try {
            // Any sort name will do: History keeps its buttons whichever of its lists it shows.
            return headerSheet(elementId(onClick), "RECENT", null) != null;
        } catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "Sort bar pill check unavailable", failed);
            return false;
        }
    }

    /** Captured native Card/Compact view state and callback for a sort bar whose standalone icon moved into our menu. */
    static final class ViewMode {
        final boolean card;
        final Object onClick;

        ViewMode(boolean card, Object onClick) {
            this.card = card;
            this.onClick = onClick;
        }
    }

    private static final java.util.Map<String, ViewMode> VIEW_MODES =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile Object pendingViewButton, pendingViewClick;

    /** Records the sort bar's native ListingViewModeButton and tap callback right before deciding whether to hide it. */
    public static void setViewMode(Object button, Object onClick) {
        pendingViewButton = button;
        pendingViewClick = onClick;
    }

    /** True when the standalone Card/Classic button should be hidden: on Comments, or where our menu has it. */
    public static boolean hidesViewMode(Object sortClick) {
        Object button = pendingViewButton, click = pendingViewClick;
        pendingViewButton = pendingViewClick = null;
        try {
            String id = elementId(sortClick);
            if (isCommentHeader(id)) return commentsOn();
            if (id == null || headerSheet(id, "RECENT", null) == null) return false;
            if (button instanceof Enum && click != null) {
                VIEW_MODES.put(id, new ViewMode("CARD".equals(((Enum<?>) button).name()), click));
            }
            return true;
        } catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "Sort view mode check unavailable", failed);
            return false;
        }
    }

    static ViewMode viewModeFor(String elementId) {
        return elementId == null ? null : VIEW_MODES.get(elementId);
    }

    @SuppressWarnings("unchecked")
    static void openViewMode(ViewMode mode) {
        if (mode == null || mode.onClick == null) return;
        onMain(() -> ((Function0<Object>) mode.onClick).invoke());
    }

    /** True when the sort bar belongs to our Comments tab header, so the Card/Classic toggle is hidden. */
    public static boolean isCommentHeaderTap(Object onClick) {
        try {
            return commentsOn() && isCommentHeader(elementId(onClick));
        } catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "Comments sort bar check unavailable", failed);
            return false;
        }
    }

    enum Button { MAIN, COMMUNITY, FILTERS }

    /** One header button: the tap Reddit's pill calls, plus the icon and text its pill draws. */
    static final class Pill implements Function0<Object> {
        final Button button;
        final String icon, description;
        /** Shortened, if at all, before the button is drawn. */
        String text;
        private final Object source;
        final Runnable tap;
        /** Space on each side of the icon and label, in dp. Set once, before the button is drawn. */
        float padding = PLAIN_PADDING;

        /** {@code source} is what the tap belongs to; equal pills let Compose keep the one it drew. */
        Pill(Button button, String icon, String text, String description, Object source, Runnable tap) {
            this.button = button;
            this.icon = icon;
            this.text = text;
            this.description = description;
            this.source = source;
            this.tap = tap;
        }

        @Override public Object invoke() {
            try {
                tap.run();
            } catch (RuntimeException | LinkageError failed) {
                android.util.Log.w("TweakboxRecover", "Filter button unavailable", failed);
            }
            return RedditCompose.unit();
        }

        @Override public boolean equals(Object other) {
            if (!(other instanceof Pill)) return false;
            Pill pill = (Pill) other;
            return button == pill.button && icon.equals(pill.icon) && Objects.equals(text, pill.text)
                    && description.equals(pill.description) && source.equals(pill.source) && padding == pill.padding;
        }

        @Override public int hashCode() { return Objects.hash(button, icon, text, description, source); }
    }

    /** Longest community name a button shows whole, so one name does not push Filters out of sight. */
    static final int NAME_LENGTH = 14;

    /** Pure: the buttons of one tab, in order. A tab without choices of its own has no first button. */
    static List<Pill> pills(ActivityFilters.TabSheet sheet, ActivityFilters.State state, Object source,
                            java.util.function.Consumer<Button> tapped) {
        List<Pill> out = new ArrayList<>();
        ActivityFilters.Offer offer = sheet.offer.forPage(state.savedComments);
        if (offer.single) {
            int on = ProfileFilterRows.filterCount(state, offer);
            String title = ActivityFilters.redditStr("submitted_posts_bottomsheet_feed_options_title", "Feed options");
            out.add(new Pill(Button.MAIN, "icon_filter", counted(title, on), countedAloud(title, on), source,
                    () -> tapped.accept(Button.MAIN)));
            return out;
        }
        if (offer.main == ActivityFilters.Main.SORT) {
            out.add(sortPill(state, source, () -> tapped.accept(Button.MAIN)));
        } else {
            ProfileTabMenus.MainChoice now = ProfileTabMenus.mainChoices(offer)
                    .get(ProfileTabMenus.mainIndex(sheet, state));
            out.add(new Pill(Button.MAIN, now.icon, now.label, now.label, source, () -> tapped.accept(Button.MAIN)));
        }
        List<String> chosen = FeedFilter.sorted(state.more.communities);
        String title = ActivityFilters.str("filter_community", "Subreddit");
        out.add(new Pill(Button.COMMUNITY, "icon_community", communityText(chosen),
                chosen.isEmpty() ? title : title + ", " + chosen.stream().map(SubredditPicker.Kind.COMMUNITY::label)
                        .collect(java.util.stream.Collectors.joining(", ")), source,
                () -> tapped.accept(Button.COMMUNITY)));
        int on = ProfileFilterRows.filterCount(state, offer);
        String filters = ActivityFilters.str("filter_button", "Filters");
        out.add(new Pill(Button.FILTERS, "icon_filter", counted(filters, on), countedAloud(filters, on), source,
                () -> tapped.accept(Button.FILTERS)));
        return out;
    }

    private static String counted(String label, int on) { return on == 0 ? label : label + " \u00b7 " + on; }

    private static String countedAloud(String label, int on) {
        return on == 0 ? label : label + ", " + String.format(Locale.getDefault(),
                ActivityFilters.str("filter_more_on", "%d on"), on);
    }

    private static Pill sortPill(ActivityFilters.State state, Object source, Runnable tap) {
        String label = ProfileSort.sortLabel(state);
        return new Pill(Button.MAIN, ProfileSort.sortIcon(state), label,
                ActivityFilters.str("filter_sort", "Sort by") + ", " + label, source, tap);
    }

    static String communityText(List<String> chosen) {
        if (chosen.isEmpty()) return ActivityFilters.str("filter_community", "Subreddit");
        if (chosen.size() > 1) return NamePart.count(chosen, "filter_n_communities", "%d subreddits");
        String name = chosen.get(0);
        if (NamePart.is(name)) return shortened(NamePart.quoted(name));
        return "r/" + shortened(name);
    }

    private static String shortened(String name) {
        return name.length() <= NAME_LENGTH ? name : name.substring(0, NAME_LENGTH - 1) + "\u2026";
    }

    // ---- Drawing: called while Reddit composes ----------------------------------------------------

    private static volatile Object changes;
    private static int changeCount;

    /** Makes the header being drawn follow {@link #changed}. */
    private static void follow() {
        Object cell = changes;
        if (cell == null) changes = cell = createMutableState(Integer.valueOf(0));
        readMutableState(cell);
    }

    /** A filter changed: the visible header redraws its buttons. */
    static void changed() {
        Object cell = changes;
        if (cell == null) return;
        onMain(() -> writeMutableState(cell, Integer.valueOf(++changeCount)));
    }

    private static void onMain(Runnable work) {
        Runnable safe = () -> {
            try {
                work.run();
            } catch (RuntimeException | LinkageError failed) {
                android.util.Log.w("TweakboxRecover", "Filter buttons unavailable", failed);
            }
        };
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) safe.run();
        else new android.os.Handler(android.os.Looper.getMainLooper()).post(safe);
    }

    // One look for every tab's buttons, in dp. Reddit's own pill has 16 at the sides and a 20 icon.
    private static final float ICON = 16, EDGE = 16, GAP = 8, BORDER = 2;
    /** Reddit's bundled Compose font is slightly wider than Android sans-serif-medium; pad estimates safely. */
    private static final float TEXT_SCALE = 1.08f;
    static final float MIN_PADDING = 6, MAX_PADDING = 28;
    /** A lone button keeps the padding of Reddit's Feed Options pill, and a button its padding before it is sized. */
    private static final float PLAIN_PADDING = 16;
    /** Minimum height of every tab's strip, above its separator line. */
    private static final float STRIP = 52;

    /** Pure: the side padding with which buttons of these label widths fill {@code width}, within our limits. */
    static float padding(float width, float... labels) {
        float used = 2 * EDGE + (labels.length - 1) * GAP;
        for (float label : labels) used += ICON + GAP + BORDER + label;
        return Math.max(MIN_PADDING, Math.min(MAX_PADDING, (width - used) / (2 * labels.length)));
    }

    /** Pure: the room label {@code index} may use so that every button fits {@code width} at its narrowest. */
    static float labelRoom(float width, int index, float... labels) {
        float room = width - 2 * EDGE - (labels.length - 1) * GAP - labels.length * (ICON + GAP + BORDER + 2 * MIN_PADDING);
        for (int i = 0; i < labels.length; i++) if (i != index) room -= labels[i];
        return room;
    }

    /** Pure: a chosen name one letter shorter, or null when it is as short as it stays readable. */
    static String shorter(String name) {
        int letters = name.endsWith("\u2026") ? name.length() - 1 : name.length();
        return letters <= SHORTEST_NAME ? null : name.substring(0, letters - 1) + "\u2026";
    }

    /** Letters of a shortened name, with its r/. */
    private static final int SHORTEST_NAME = 6;

    /** The width of one of Reddit's icon buttons at the end of a sort bar, in dp. */
    private static final float TRAILING = 40;
    /** What Reddit draws after the buttons of each sort bar, in dp. */
    private static final java.util.Map<String, Float> TAKEN = new java.util.concurrent.ConcurrentHashMap<>();

    /** A sort bar is composing; its \u22ee menu and moderator button take room our buttons must leave. */
    public static void barButtons(Object onClick, boolean moderator, boolean menu) {
        try {
            String id = elementId(onClick);
            if (id != null) TAKEN.put(id, (moderator ? TRAILING : 0) + (menu ? TRAILING : 0));
        } catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "Sort bar width unavailable", failed);
        }
    }

    private static float taken(String id) {
        Float taken = id == null ? null : TAKEN.get(id);
        return taken == null ? 0 : taken;
    }

    /** Widens the buttons evenly so they fill their strip; {@code taken} is what else the strip holds. */
    private static List<Pill> fit(List<Pill> pills, float taken) {
        Activity activity = FeedCalendar.activity();
        if (activity == null || pills.size() < 2) return pills;
        android.util.DisplayMetrics screen = activity.getResources().getDisplayMetrics();
        android.graphics.Paint paint = new android.graphics.Paint();
        paint.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        paint.setTextSize(14 * screen.scaledDensity);
        float[] labels = new float[pills.size()];
        for (int i = 0; i < labels.length; i++) {
            labels[i] = paint.measureText(pills.get(i).text) * TEXT_SCALE / screen.density;
        }
        float width = screen.widthPixels / screen.density - taken;
        for (int i = 0; i < labels.length; i++) {
            Pill pill = pills.get(i);
            if (pill.button != Button.COMMUNITY || !pill.text.startsWith("r/")) continue;
            float room = labelRoom(width, i, labels);
            for (String name; labels[i] > room && (name = shorter(pill.text)) != null; ) {
                pill.text = name;
                labels[i] = paint.measureText(name) * TEXT_SCALE / screen.density;
            }
        }
        float padding = padding(width, labels);
        for (Pill pill : pills) pill.padding = padding;
        return pills;
    }

    /** Actual strip height for dividers and pull-to-refresh offset, scaling cleanly with fontScale > 1. */
    static float barHeight() {
        Activity activity = FeedCalendar.activity();
        float scale = activity == null ? 1f : activity.getResources().getConfiguration().fontScale;
        return barHeightForScale(scale);
    }

    static float barHeightForScale(float fontScale) {
        return fontScale <= 1f ? STRIP : Math.round(STRIP + (fontScale - 1f) * 24f);
    }

    /** The side padding Reddit's pill uses: ours on our buttons. */
    public static float pillPadding(float reddit, Object onClick) {
        return onClick instanceof Pill ? ((Pill) onClick).padding : reddit;
    }

    /** The icon size Reddit's pill uses: ours on our buttons. */
    public static float pillIconSize(float reddit, Object onClick) {
        return onClick instanceof Pill ? ICON : reddit;
    }

    /** One tab's buttons in a row that scrolls sideways. Compose keeps the row and redraws it when they change. */
    private static final class Row implements Function2<Object, Object, Object> {
        private final List<Pill> pills;
        private final float top;

        Row(List<Pill> pills, float top) {
            this.pills = pills;
            this.top = top;
        }

        @Override public Object invoke(Object composer, Object flags) {
            int last = pills.size() - 1;
            for (int i = 0; i <= last; i++) {
                float start = i == 0 ? EDGE : 0;
                float end = i == last ? EDGE : GAP;
                drawPill(composer, start, top, end, top, pills.get(i));
            }
            return RedditCompose.unit();
        }

        @Override public boolean equals(Object other) {
            return other instanceof Row && top == ((Row) other).top && pills.equals(((Row) other).pills);
        }

        @Override public int hashCode() { return pills.hashCode(); }
    }

    /** The label Reddit's pill draws: ours on our buttons. */
    public static String labelText(String reddit, Object onClick) {
        return onClick instanceof Pill ? ((Pill) onClick).text : reddit;
    }

    /** Reddit's sort button for a header, or any of them on the Comments tab, whose rows have no sort. */
    public static Object orButton(Object reddit, Object onClick) {
        return reddit == null && isCommentHeaderTap(onClick) ? anySortButton() : reddit;
    }

    /** What a screen reader says for the pill: ours names what is on, since the label may be shortened. */
    public static String describe(String reddit, Object onClick) {
        return onClick instanceof Pill ? ((Pill) onClick).description : reddit;
    }

    /** The icon Reddit's pill draws: ours on our buttons. */
    public static Object pillIcon(Object reddit, Object onClick) {
        if (!(onClick instanceof Pill)) return reddit;
        Object icon = ActivityBadges.iconSpec(20, ((Pill) onClick).icon);
        return icon == null ? reddit : icon;
    }

    /** Reddit's sort dropdown button is composing. Draws our buttons instead on pinned, History or Comments rows. */
    @SuppressWarnings("unchecked")
    public static boolean sortButton(Object button, Object onClick, Object composer) {
        try {
            String id = elementId(onClick);
            String name = button instanceof Enum ? ((Enum<?>) button).name() : null;
            ActivityFilters.TabSheet sheet = headerSheet(id, name, null);
            if (sheet == null) return false;
            follow();
            // Reddit's own tap carries the feed to reload, so it runs first and we answer the event it sends.
            // The standalone view-mode toggle moves into our menu; only the "more" menu takes room.
            scrollRow(composer, new Row(fit(pills(sheet, ActivityFilters.tabState(sheet.key), onClick, tapped -> {
                pending = tapped;
                ((Function0<Object>) onClick).invoke();
            }), taken(id)), 8));
            return true;
        } catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "Filter buttons unavailable", failed);
            return false;
        }
    }

    /** The button whose tap Reddit's own event is carrying. */
    private static volatile Button pending;

    private static Button takePending() {
        Button button = pending;
        pending = null;
        return button == null ? Button.MAIN : button;
    }

    /** What a sort header row filters, or null when Reddit's own dropdown stays. */
    private static ActivityFilters.TabSheet headerSheet(String id, String sortName, Runnable reload) {
        if (isCommentHeader(id)) {
            String scope = commentScopeFromElement(id);
            return scope == null || !commentsOn() ? null : new ActivityFilters.TabSheet("c/" + scope,
                    new ActivityFilters.Offer(false, true, true, false, false).buttons(ActivityFilters.Main.SORT),
                    reload);
        }
        String owner = PersonalLists.owner();
        String list = pinnedList(id);
        if (list != null) {
            return new ActivityFilters.TabSheet(key(owner, list), POSTS.buttons(ActivityFilters.Main.TYPE), reload,
                    null, null, viewModeFor(id));
        }
        return isHistoryHeader(id, sortName) ? historySheet(owner, sortName, reload, null) : null;
    }

    private static final ActivityFilters.Offer POSTS = new ActivityFilters.Offer(true, false, false, true, false);

    static ActivityFilters.TabSheet historySheet(String owner, String sort, Runnable reload,
                                                 java.util.function.Consumer<String> onSort) {
        return new ActivityFilters.TabSheet(key(owner, PersonalLists.HISTORY),
                POSTS.buttons(ActivityFilters.Main.HISTORY), reload, sort, onSort, viewModeFor(HISTORY_HEADER));
    }

    // ---- Taps -------------------------------------------------------------------------------------

    /** Answers the tap Reddit's event carried here with that button's sheet or picker. */
    static void answer(ActivityFilters.TabSheet sheet) { answer(takePending(), sheet); }

    private static void answer(Button button, ActivityFilters.TabSheet sheet) {
        if (button != Button.COMMUNITY) {
            open(sheet, button == Button.FILTERS);
            return;
        }
        ActivityFilters.State state = ActivityFilters.tabState(sheet.key);
        java.util.Set<String> chosen = state.more.communities;
        SubredditPicker.showMany(SubredditPicker.Kind.COMMUNITY, ProfileFilterRows.communities(state), chosen, picked -> {
            synchronized (chosen) {
                chosen.clear();
                chosen.addAll(picked);
            }
            changed();
            sheet.reload.run();
        });
    }

    /** Reddit's sort header was tapped. Opens that button's sheet; true when it took the tap. */
    public static boolean sortClicked(Object sink, String element, String sortName) {
        try {
            // History's own handler carries its sort choices, so it answers there.
            if (isHistoryHeader(element, sortName)) return false;
            boolean comments = isCommentHeader(element);
            ActivityFilters.TabSheet sheet = headerSheet(element, sortName, () -> refreshFeed(sink));
            if (sheet == null || !FeedCalendar.available()) return comments;
            if (comments) ActivityFilters.offerIndexed(ActivityFilters.tabState(sheet.key), sheet.key.substring(2));
            answer(sheet);
            return true;
        } catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "List filters unavailable", failed);
            return false;
        }
    }

    // ---- Posts: Reddit's own pill as Sort, then Subreddit and Filters -----------------------------

    static boolean postsOn() {
        return enabled() && FeedCalendar.available();
    }

    private static volatile Button postsTap;

    private static ActivityFilters.TabSheet postsSheet(Runnable reload) {
        String scope = ActivityFilters.profileScope();
        return scope == null || !postsOn() ? null : new ActivityFilters.TabSheet(scope,
                new ActivityFilters.Offer(true, false, true, false, false).buttons(ActivityFilters.Main.SORT), reload);
    }

    /** The flair taps of the profile bars on screen. Communities draw the same bar with taps of their own. */
    private static final java.util.Set<Object> PROFILE_BARS = java.util.Collections.newSetFromMap(
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>()));

    private static boolean profileBar;

    /** Reddit's bar of Feed Options and flairs is composing. Only a community's has {@code channelTap}. */
    public static void feedBar(Object channelTap, Object unused, Object flairTap) {
        profileBar = channelTap == null && flairTap != null;
        if (profileBar) PROFILE_BARS.add(flairTap);
    }

    /** Disables ScrollableTabRow selected-index auto-scroll on profile Posts so pill 0 never clips on the left. */
    public static int postsTabIndex(int reddit) { return profileBar && postsOn() ? -1 : reddit; }

    /** The same bar was just drawn. The Posts tab's gets the line the other tabs have. */
    public static void feedBarLine(Object composer) {
        if (profileBar && postsOn()) line(composer, barHeight());
        profileBar = false;
    }

    /** Every button of the Posts tab, Sort first. */
    @SuppressWarnings("unchecked")
    private static List<Pill> postsPills(Object onClick) {
        ActivityFilters.TabSheet sheet = postsSheet(null);
        if (sheet == null) return java.util.Collections.emptyList();
        return fit(pills(sheet, ActivityFilters.tabState(sheet.key), onClick, tapped -> {
            // Sort is Reddit's own sheet, so its tap goes through untouched.
            postsTap = tapped == Button.MAIN ? null : tapped;
            ((Function0<Object>) onClick).invoke();
        }), 0);
    }

    /** Reddit's Feed Options pill is about to be drawn. On a profile it becomes the Sort button. */
    public static Object postsSort(Object onClick, Object flairTap) {
        try {
            if (flairTap == null || !PROFILE_BARS.contains(flairTap)) return onClick;
            follow();
            List<Pill> pills = postsPills(onClick);
            return pills.isEmpty() ? onClick : pills.get(0);
        } catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "Posts sort button unavailable", failed);
            return onClick;
        }
    }

    /** The Posts tab's Sort button was just drawn; the other two follow it in Reddit's scrolling row. */
    public static void postsButtons(Object sort, Object composer) {
        if (!(sort instanceof Pill)) return;
        try {
            List<Pill> pills = postsPills(((Pill) sort).source);
            for (int i = 1; i < pills.size(); i++) drawPill(composer, 0, 0, GAP, 0, pills.get(i));
        } catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "Posts filter buttons unavailable", failed);
        }
    }

    // ---- The strip on scroll up: Comments, History and the pinned lists -----------------------------

    /** The sort header last built for each feed, so the strip can draw it again while its row is scrolled away. */
    private static final java.util.Map<Object, Object> HEADERS =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final java.util.Map<Object, Strip> STRIPS =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static final String HEADER_SECTION = "sort_bar_section_";

    /** A sort header is composing in a feed. */
    public static void header(Object section, Object feed, String id) {
        if (id == null || !id.startsWith(HEADER_SECTION)) return;
        String element = id.substring(HEADER_SECTION.length());
        if (isCommentHeader(element) || element.startsWith(HISTORY_HEADER)) HEADERS.put(feedKey(feed), section);
    }

    private static Object stripList, stripFeed;

    /** The list of the feed whose strip is drawn next. Composition runs on one thread. */
    public static void stripList(Object list) { stripList = list; }

    /** The context of the feed whose strip is drawn next. */
    public static void stripFeed(Object feed) { stripFeed = feed; }

    /** Reddit just drew a Comments, History or pinned list feed. Draws its strip over it, hidden or shown. */
    public static void strip(Object composer) {
        Object list = stripList, feed = stripFeed;
        stripList = stripFeed = null;
        Strip strip = STRIPS.get(list);
        if (strip == null) STRIPS.put(list, strip = new Strip(list));
        strip.feed = feed;
        compose(composer, strip);
    }

    /** Pure state of one strip: shown by scrolling up, as on Posts, and hidden by scrolling down. */
    static final class Direction {
        /** Whether it stays at the top of the list: only where the list has no row of buttons of its own. */
        private final boolean top;
        private int index, offset;
        boolean shown;

        Direction(boolean top) { shown = this.top = top; }

        boolean at(int nextIndex, int nextOffset) {
            if (nextIndex == 0 && nextOffset == 0) shown = top;
            else if (nextIndex < index || nextIndex == index && nextOffset < offset) shown = true;
            else if (nextIndex > index || nextOffset > offset) shown = false;
            index = nextIndex;
            offset = nextOffset;
            return shown;
        }
    }

    private static final class Strip implements Function2<Object, Object, Object> {
        private final WeakReference<Object> list;
        private final Direction direction = new Direction(false);
        private final Object content;
        Object feed;

        Strip(Object list) {
            this.list = new WeakReference<>(list);
            content = slot(composer -> {
                Object section = HEADERS.get(feedKey(feed));
                if (section == null || !enabled()) return;
                drawHeader(section, feed, composer);
                line(composer, barHeight());
            });
        }

        @Override public Object invoke(Object composer, Object flags) {
            Object rows = list.get();
            boolean shown = rows != null && direction.at(firstRow(rows), firstRowOffset(rows))
                    && enabled() && HEADERS.get(feedKey(feed)) != null;
            slide(composer, shown, SLIDE, content);
            return RedditCompose.unit();
        }
    }

    /** Content for Reddit's animated slot, which passes its scope, the composer and flags. */
    private static Object slot(java.util.function.Consumer<Object> draw) {
        Class<?> type = slotType();
        return java.lang.reflect.Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "equals": return proxy == args[0];
                        case "hashCode": return System.identityHashCode(proxy);
                        case "toString": return "TweakboxStrip";
                        default:
                    }
                    draw.accept(args[1]);
                    return RedditCompose.unit();
                });
    }

    /** Slides in from, and out to, one full height above. */
    private static final kotlin.jvm.functions.Function1<Object, Object> SLIDE = height -> -(Integer) height;

    /** Reddit is about to open the Posts tab's own sheet. True when one of our buttons was tapped instead. */
    public static boolean postsTapped(Object listener) {
        Button button = postsTap;
        postsTap = null;
        if (button == null) return false;
        try {
            String scope = ActivityFilters.profileScope();
            ActivityFilters.State state = scope == null ? null : ActivityFilters.tabState(scope);
            ActivityFilters.TabSheet sheet = postsSheet(() -> onMain(() -> ActivityFilters.reload(state, listener)));
            if (sheet == null) return false;
            ActivityFilters.offerIndexed(state, scope);
            onMain(() -> answer(button, sheet));
            return true;
        } catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "Posts filters unavailable", failed);
            return false;
        }
    }

    /** The Comments tab gets filters when Comment filters is on. */
    static boolean commentsOn() {
        return ExtraFeatures.read(ExtraFeatures.COMMENT_FILTERS);
    }

    /** The space Reddit leaves above the Comments tab's rows: none above our buttons. */
    public static float commentsTop(float reddit) { return commentsOn() ? 0 : reddit; }

    private static volatile Object stripRefreshOffset;
    private static volatile float stripRefreshHeight;

    /** Pull-to-refresh indicator top offset on Comments: clears our filter strip when on. */
    public static Object commentsRefreshOffset() { return refreshOffset(commentsOn()); }

    /** Pull-to-refresh indicator top offset on History and pinned lists: clears our filter strip when on. */
    public static Object historyRefreshOffset() { return refreshOffset(enabled()); }

    private static Object refreshOffset(boolean active) {
        if (!active) return null;
        float height = barHeight();
        Object offset = stripRefreshOffset;
        if (offset == null || stripRefreshHeight != height) {
            try {
                offset = newDp(height);
                stripRefreshOffset = offset;
                stripRefreshHeight = height;
            } catch (RuntimeException | LinkageError failed) {
                android.util.Log.w("TweakboxRecover", "Refresh offset unavailable", failed);
                return null;
            }
        }
        return offset;
    }

    /** Called with each page of the Comments tab's rows. Puts our header first, where the Posts tab has its pill. */
    public static List<Object> commentsHeader(String username, List<Object> elements) {
        try {
            if (elements == null || !commentsOn()) return elements;
            ArrayList<Object> copy = new ArrayList<>(elements.size() + 1);
            copy.add(newHeader(commentHeaderId(username)));
            copy.addAll(elements);
            return copy;
        } catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "Comments Feed Options pill unavailable", failed);
            return elements;
        }
    }

    // ---- Saved: Reddit's bar stands above the page, so ours replaces it with a strip over the list ----

    /** Whether Saved shows our buttons. Its bar, its list and the strip must all agree. */
    private static boolean savedOurs() {
        return enabled() && PersonalLists.owner() != null && savedModel.get() != null && FeedCalendar.available();
    }

    /** The height of Reddit's bar above Saved: none when our strip takes its place. */
    public static float savedBarHeight(float reddit) { return savedOurs() ? 0 : reddit; }

    /** The room Saved's list leaves for our strip above its first row. */
    public static float savedTop() { return savedOurs() ? barHeight() : 0; }

    /** Pull-to-refresh indicator top offset on Saved. */
    public static Object savedRefreshOffset() { return refreshOffset(savedOurs()); }

    /** Reddit's Saved Posts ▾ / Comments ▾ button is composing. True when our strip draws the buttons instead. */
    public static boolean savedButton(Object button, Object composer) {
        if (!(button instanceof Enum) || !savedOurs()) return false;
        ActivityFilters.tabState(key(PersonalLists.owner(), PersonalLists.SAVED)).savedComments = isComments(button);
        return true;
    }

    private static boolean isComments(Object tab) {
        return tab instanceof Enum && "COMMENTS".equals(((Enum<?>) tab).name());
    }

    private static final SavedStrip[] SAVED_STRIPS = new SavedStrip[2];
    private static Object savedTab, savedList;

    /** The page of Saved drawn next. Composition runs on one thread. */
    public static void savedTab(Object tab) { savedTab = tab; }

    /** The list of the Saved page whose feed is reported next. */
    public static void savedList(Object list) { savedList = list; }

    /** Reddit just drew a page of Saved. Draws our buttons over it, there at the top and on scroll up. */
    public static void savedStrip(Object composer) {
        Object tab = savedTab;
        savedTab = null;
        if (tab != null && savedOurs()) compose(composer, savedStrip(isComments(tab)));
    }

    private static SavedStrip savedStrip(boolean comments) {
        int page = comments ? 1 : 0;
        SavedStrip strip = SAVED_STRIPS[page];
        return strip != null ? strip : (SAVED_STRIPS[page] = new SavedStrip(comments));
    }

    private static final class SavedStrip implements Function2<Object, Object, Object> {
        /** Holds a weak reference to the page's list, which Reddit may only make after the strip is first drawn. */
        private final Object cell = createMutableState(new WeakReference<>(null));
        private WeakReference<Object> list = new WeakReference<>(null);
        private final Object content;
        private Direction direction = new Direction(true);

        SavedStrip(boolean comments) {
            content = slot(composer -> {
                panel(composer, barHeight(), (inner, flags) -> {
                    savedRow(comments, inner);
                    return RedditCompose.unit();
                });
                line(composer, barHeight());
            });
        }

        void follow(Object rows) {
            if (rows == null || list.get() == rows) return;
            list = new WeakReference<>(rows);
            direction = new Direction(true);
            onMain(() -> writeMutableState(cell, list));
        }

        @Override public Object invoke(Object composer, Object flags) {
            Object rows = ((WeakReference<?>) readMutableState(cell)).get();
            slide(composer, rows == null || direction.at(firstRow(rows), firstRowOffset(rows)), SLIDE, content);
            return RedditCompose.unit();
        }
    }

    private static void savedRow(boolean comments, Object composer) {
        try {
            String owner = PersonalLists.owner();
            Object model = savedModel.get();
            if (owner == null || model == null) return;
            follow();
            String key = key(owner, PersonalLists.SAVED);
            ActivityFilters.State state = ActivityFilters.tabState(key);
            ActivityFilters.TabSheet sheet = new ActivityFilters.TabSheet(key,
                    new ActivityFilters.Offer(true, false, false, true, true).buttons(ActivityFilters.Main.SAVED),
                    () -> onMain(() -> savedPage(model, comments, state.savedComments)));
            scrollRow(composer, new Row(fit(pills(sheet, state, key, tapped -> answer(tapped, sheet)), 0), 8));
        } catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "Saved filter buttons unavailable", failed);
        }
    }

    /** Called from Reddit's Saved view model as it starts, so the first button can switch its page. */
    public static void savedModel(Object model) { savedModel = new WeakReference<>(model); }

    /** The feeds of Saved's posts and comments pages, and whether a filter changed since that page last loaded. */
    private static final Object[] SAVED_FEEDS = new Object[2];
    private static final boolean[] SAVED_STALE = new boolean[2];

    public static void savedPosts(Object feed) { savedFeed(0, feed); }

    public static void savedComments(Object feed) { savedFeed(1, feed); }

    /** A Saved page is composing. One that Reddit kept from before a filter changed loads again. */
    private static void savedFeed(int page, Object feed) {
        savedStrip(page == 1).follow(savedList);
        savedList = null;
        Object known = SAVED_FEEDS[page];
        SAVED_FEEDS[page] = feed;
        if (!SAVED_STALE[page]) return;
        SAVED_STALE[page] = false;
        if (known != null && feedKey(known) == feedKey(feed)) refreshLater(feed);
    }

    private static void refreshLater(Object feed) {
        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> onMain(() -> refreshFeed(feedSink(feed))));
    }

    /** Shows the other page of Saved, or loads the page on screen again when only its filters changed. */
    private static void savedPage(Object model, boolean shown, boolean comments) {
        if (shown != comments) {
            showSaved(model, comments);
            return;
        }
        SAVED_STALE[comments ? 0 : 1] = true;
        Object feed = SAVED_FEEDS[comments ? 1 : 0];
        if (feed != null) refreshLater(feed);
    }

    static boolean filters(String owner, String list) {
        if (owner == null || !enabled()) return false;
        ActivityFilters.State state = ActivityFilters.peekTab(key(owner, list));
        if (state == null) return false;
        boolean posts = !PersonalLists.SAVED.equals(list) || !state.savedComments;
        return state.filtersItems(posts);
    }

    static void open(ActivityFilters.TabSheet sheet, boolean filters) {
        Activity activity = FeedCalendar.activity();
        if (activity == null) return;
        int root = activity.getResources().getIdentifier("subreddit_feed_options_bottom_sheet_root_menu", "id",
                activity.getPackageName());
        int title = activity.getResources().getIdentifier("submitted_posts_bottomsheet_feed_options_title",
                "string", activity.getPackageName());
        if (root == 0 || title == 0) return;
        List<Object> menus = ActivityFilters.tabMenus(sheet, root, title, listStyle(), filters);
        openSheet(activity, menus);
    }

    // ---- Replaced at patch time ------------------------------------------------------------------

    /** Reddit's Feed Options pill with explicit start, top, end and bottom padding. */
    private static void drawPill(Object composer, float start, float top, float end, float bottom, Object onClick) {
        throw new IllegalStateException();
    }
    /**
     * Compose's heightIn(minDp, {@link #barHeight}). The most matters over a page: Reddit's buttons fill the height they
     * are given, which there is the whole screen.
     */
    public static Object barHeightIn(Object modifier, float minDp) {
        throw new IllegalStateException();
    }
    /** The scrolling row Reddit puts Feed Options and flairs in, taking the width its neighbours leave. */
    private static void scrollRow(Object composer, Function2<Object, Object, Object> content) {
        throw new IllegalStateException();
    }

    private static Object anySortButton() { throw new IllegalStateException(); }

    private static Object createMutableState(Object initial) { throw new IllegalStateException(); }
    private static Object readMutableState(Object state) { throw new IllegalStateException(); }
    private static void writeMutableState(Object state, Object value) { throw new IllegalStateException(); }
    /** Reddit's list style for menu groups. */
    private static Object listStyle() { throw new IllegalStateException(); }
    /** Pushes Reddit's Feed options sheet with these menus and no community or sort callback. */
    private static void openSheet(Context context, List<Object> menus) { throw new IllegalStateException(); }
    /** Sends Reddit's pull-to-refresh event to the feed that was tapped. */
    static void refreshFeed(Object sink) { throw new IllegalStateException(); }
    /** The id of the feed element a sort header tap belongs to, or null for any other tap. */
    private static String elementId(Object onClick) { throw new IllegalStateException(); }
    /** Reddit's sort header feed element with this id and no extra buttons. */
    private static Object newHeader(String id) { throw new IllegalStateException(); }
    /** What stays the same in every copy of a feed's context. */
    private static Object feedKey(Object feed) { throw new IllegalStateException(); }
    /** Reddit's sort header drawing itself in a feed. */
    private static void drawHeader(Object section, Object feed, Object composer) { throw new IllegalStateException(); }
    private static int firstRow(Object list) { throw new IllegalStateException(); }
    private static int firstRowOffset(Object list) { throw new IllegalStateException(); }
    /** The function type of a slot that takes a scope. */
    private static Class<?> slotType() { throw new IllegalStateException(); }
    /** Composes {@code content} in a scope of its own, so its reads redraw only it. */
    private static void compose(Object composer, Function2<Object, Object, Object> content) {
        throw new IllegalStateException();
    }
    /** Reddit's animated slot at the top of the screen, sliding as the Feed Options bar does on Posts. */
    private static void slide(Object composer, boolean shown, Object height, Object content) {
        throw new IllegalStateException();
    }
    /** The page's background as Compose packs a colour. */
    public static long pageColour() {
        Activity activity = FeedCalendar.activity();
        return activity == null ? 0 : (long) ChatSearchUi.color(activity, "rdt_body_color") << 32;
    }
    /** Reddit's Compose Dp value wrapping {@code value} dp. */
    private static Object newDp(float value) { throw new IllegalStateException(); }
    /** Reddit's own list divider across the screen, {@code top} dp down from where it is drawn. */
    private static void line(Object composer, float top) { throw new IllegalStateException(); }
    /** A full-width surface in the page's colour, at least {@code height} dp high. */
    private static void panel(Object composer, float height, Function2<Object, Object, Object> content) {
        throw new IllegalStateException();
    }
    /** Takes the events a feed's rows send. */
    private static Object feedSink(Object feed) { throw new IllegalStateException(); }
    /** Gives Saved's view model its posts or comments page. */
    private static void showSaved(Object model, boolean comments) { throw new IllegalStateException(); }
}
