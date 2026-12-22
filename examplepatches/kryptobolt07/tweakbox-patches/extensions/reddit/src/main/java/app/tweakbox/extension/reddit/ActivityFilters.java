package app.tweakbox.extension.reddit;

import android.content.Context;
import android.content.res.Resources;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Per-scope filter state and native Reddit {@code Feed Options} bottom sheet menu augmentation for profiles and
 * communities (Activity visibility, Date range, Post type, and Oldest-first archive sort).
 */
public final class ActivityFilters {
    enum ActivityMode { ALL, HIDDEN, ARCHIVE }
    enum DateRange { ANY, DAY, WEEK, MONTH, YEAR }
    enum PostType { ALL, TEXT, IMAGE, VIDEO, GALLERY, LINK, CROSSPOST }

    static final int ITEM_RANGE_START = 0x7f900000;
    static final int ITEM_RANGE_END = 0x7f90ffff;

    static final int GROUP_FILTERS = 0x7f9000f0;
    static final int GROUP_SUBMENU_BASE = 0x7f9000f1;

    private static final int COMMENTS = 0x1000;
    static final int ITEM_FLAIR = 0x7f900007;
    static final int MENU_FLAIR = 0x7f900400;
    static final int MENU_ACTIVITY = 0x7f900100;
    static final int MENU_DATE = 0x7f900200;
    static final int MENU_POST_TYPE = 0x7f900300;

    static final int ITEM_ACTIVITY = 0x7f900001;
    static final int ITEM_DATE = 0x7f900002;
    static final int ITEM_POST_TYPE = 0x7f900003;
    static final int ITEM_RESET = 0x7f900004;
    static final int ITEM_SORT_OLDEST = 0x7f900005;

    static final int ACT_ALL = 0x7f900101;
    static final int ACT_HIDDEN = 0x7f900102;
    static final int ACT_ARCHIVE = 0x7f900103;

    static final int DATE_ANY = 0x7f900201;
    static final int DATE_DAY = 0x7f900202;
    static final int DATE_WEEK = 0x7f900203;
    static final int DATE_MONTH = 0x7f900204;
    static final int DATE_YEAR = 0x7f900205;

    static final int TYPE_ALL = 0x7f900301;
    static final int TYPE_TEXT = 0x7f900302;
    static final int TYPE_IMAGE = 0x7f900303;
    static final int TYPE_VIDEO = 0x7f900304;
    static final int TYPE_GALLERY = 0x7f900305;
    static final int TYPE_LINK = 0x7f900306;

    static final int TYPE_CROSSPOST = 0x7f900307;

    static final int DATE_CUSTOM = 0x7f900206;
    static final int ITEM_SUB = 0x7f900006;

    // More filters: a submenu of rows that each open a submenu or a picker.
    static final int ITEM_MORE = 0x7f900008;
    static final int ITEM_AUTHOR = 0x7f900009;
    static final int ITEM_NSFW = 0x7f90000a;
    static final int ITEM_SPOILER = 0x7f90000b;
    static final int ITEM_SCORE = 0x7f90000c;
    static final int ITEM_COUNT = 0x7f90000d;
    static final int ITEM_SITE = 0x7f90000e;
    static final int ITEM_SHOW = 0x7f90000f;
    static final int ITEM_SORT_RECENT = 0x7f900010;
    static final int ITEM_SORT_UPVOTED = 0x7f900011;
    static final int ITEM_SORT_DOWNVOTED = 0x7f900012;
    static final int ITEM_SORT_HIDDEN = 0x7f900013;
    static final int MENU_MORE = 0x7f900500;
    static final int MENU_NSFW = 0x7f900600;
    static final int MENU_SPOILER = 0x7f900700;
    static final int MENU_SCORE = 0x7f900800;
    static final int MENU_COUNT = 0x7f900900;
    static final int MENU_SHOW = 0x7f900a00;
    static final int ITEM_VOTE = 0x7f900014;
    static final int ITEM_VIEW = 0x7f900015;
    static final int MENU_VOTE = 0x7f900b00;
    static final int MENU_SORT = 0x7f900d00;
    /** Top's time ranges, then Controversial's 0x100 later. */
    static final int MENU_SORT_RANGES = 0x7f900e00;

    static final class State {
        volatile boolean allTime;
        volatile DateSheet.Choice dates;
        volatile String flair;
        /** Communities, authors, sites, NSFW, spoilers and scores. */
        final FeedFilter more = new FeedFilter();
        /** Saved only: the page Reddit shows, posts or comments. */
        volatile boolean savedComments;
        List<String> flairIds = Collections.emptyList();
        volatile List<String> choices = Collections.emptyList();
        ActivityMode activity = ActivityMode.ALL;
        DateRange date = DateRange.ANY;
        PostType postType = PostType.ALL;
        boolean oldestFirst;
        /** Profile feeds only: Reddit's own sort and time range, or null while its default is in use. */
        volatile String sort, range;
        /** Posts: our last reload sent no time range, so requests need {@link #range} put back. */
        volatile boolean resent;

        /** Top and Controversial are the sorts with a time range. */
        boolean ranged() { return "TOP".equals(sort) || "CONTROVERSIAL".equals(sort); }

        boolean isDefault() {
            return isDefault(true);
        }

        boolean isDefault(boolean posts) {
            return flair == null && dates == null && more.isDefault(posts) && activity == ActivityMode.ALL
                    && date == DateRange.ANY && (!posts || postType == PostType.ALL) && !oldestFirst;
        }

        boolean filtersItems() {
            return filtersItems(true);
        }

        boolean filtersItems(boolean posts) {
            return dates != null || !more.isDefault(posts) || activity != ActivityMode.ALL
                    || date != DateRange.ANY || (posts && postType != PostType.ALL);
        }

        /** The same for two states exactly when they show the same rows. */
        String signature() {
            DateSheet.Choice picked = dates;
            return java.util.Arrays.asList(flair, picked == null ? null : picked.mode + " " + picked.days + " " + picked.end,
                    activity, date, postType, oldestFirst, sort, range, more.signature()).toString();
        }

        long minTimestamp(long nowSec) {
            DateSheet.Choice selected = dates;
            if (selected != null) {
                if (selected.mode == DateSheet.Mode.BEFORE) return 0;
                return selected.first().plusDays(selected.mode == DateSheet.Mode.AFTER ? 1 : 0)
                        .atStartOfDay(java.time.ZoneId.systemDefault()).toEpochSecond();
            }
            switch (date) {
                case DAY: return nowSec - 86_400L;
                case WEEK: return nowSec - 7L * 86_400L;
                case MONTH: return nowSec - 30L * 86_400L;
                case YEAR: return nowSec - 365L * 86_400L;
                default: return 0L;
            }
        }
    }

    private static final Map<String, State> STATES = Collections.synchronizedMap(
            new LinkedHashMap<String, State>(16, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, State> eldest) {
                    return size() > 24;
                }
            });
    private static volatile String lastProfile;
    private static volatile String lastCommunity;

    private ActivityFilters() {}

    static void clear() {
        STATES.clear();
        lastProfile = null;
        lastCommunity = null;
    }

    static void disable(String option) {
        boolean comments = ExtraFeatures.COMMENT_FILTERS.equals(option);
        synchronized (STATES) { STATES.keySet().removeIf(k -> k.startsWith("c/") == comments); }
    }

    static State forFeed(String name, boolean community, boolean comments) {
        if (!ExtraFeatures.read(comments ? ExtraFeatures.COMMENT_FILTERS : ExtraFeatures.FEED_FILTERS)) return null;
        String key = scopeKey(name, community);
        return STATES.get(comments ? "c/" + key : key);
    }

    /** The profile whose feed was read last, as "u/name", or null. */
    static String profileScope() { return lastProfile; }

    static void recordScope(String name, boolean community) {
        if (name == null || name.isEmpty()) return;
        String key = scopeKey(name, community);
        if (community) lastCommunity = key;
        else lastProfile = key;
    }

    static String scopeKey(String name, boolean community) {
        return (community ? "r/" : "u/") + name.toLowerCase(Locale.ROOT);
    }

    static State peek(String name, boolean community) {
        if (name == null) return null;
        return STATES.get(scopeKey(name, community));
    }

    static State getOrCreate(String key) {
        if (key == null) return new State();
        synchronized (STATES) {
            State state = STATES.get(key);
            if (state == null) {
                state = new State();
                STATES.put(key, state);
            }
            return state;
        }
    }

    /** Called from SubredditFeedOptionsBottomSheetViewModel.<init> to augment the native menu list. */
    @SuppressWarnings("unchecked")
    public static List<Object> augmentMenus(Object subreddit, List<Object> menus) {
        if (menus == null || menus.isEmpty()) {
            tabSheet = null;
            return menus;
        }
        try {
            Object root = menus.get(0);
            List<Object> origGroups = menuGroups(root);
            if (subreddit == null && tabSheet != null && isTabMenu(origGroups)) {
                return menus;
            }
            tabSheet = null;
            if (!ExtraFeatures.read(ExtraFeatures.FEED_FILTERS)) return menus;
            int rootId = menuId(root);
            int rootTitleRes = menuTitleRes(root);
            if (origGroups == null || origGroups.isEmpty()) return menus;

            String scope = resolveScope(subreddit);
            if (scope == null) return menus;
            boolean isProfile = scope.startsWith("u/");
            if (!isProfile && (!CommunityPages.enabled()
                    || !Archive.session().activity.isArchivedCommunity(scope.substring(2)))) {
                return menus;
            }
            boolean posts = ExtraFeatures.read(ExtraFeatures.FEED_FILTERS);
            // A profile's Posts tab has its own Subreddit and Filters buttons beside Reddit's pill.
            boolean buttons = isProfile && FilterPills.postsOn() && !singleMenu();
            // Comment filters live on the Comments tab's own Feed Options sheet.
            if (!posts) return menus;
            State state = posts ? getOrCreate(scope) : new State();

            List<Object> groups = new ArrayList<>(origGroups);
            Object listStyle = groupStyle(groups.get(0));
            if (posts && isProfile) correctSort(groups, state, listStyle);
            // If archive is enabled, append "Oldest (Archive)" to the first Sort group when present.
            if (posts && (isProfile ? ProfileSort.oldestOffered() : ExtraFeatures.archive()) && !groups.isEmpty()) {
                Object firstGroup = groups.get(0);
                ArrayList<Object> sortItems = groupItems(firstGroup);
                if (sortItems != null && isSortGroup(sortItems)) {
                    ArrayList<Object> newSortItems = new ArrayList<>(sortItems);
                    if (state.oldestFirst) {
                        for (int i = 0; i < newSortItems.size(); i++) {
                            Object it = newSortItems.get(i);
                            if (itemSelected(it) || itemCheckMarked(it)) newSortItems.set(i, withSelected(it, false));
                        }
                    }
                    newSortItems.add(row(ITEM_SORT_OLDEST, str("filter_oldest", "Oldest"), "icon_archive", null,
                            state.oldestFirst, str("filter_archive_tag", "Archive")));
                    groups.set(0, newGroup(groupId(firstGroup), groupTitle(firstGroup), listStyle, newSortItems));
                }
            }

            // Reddit's flair chips sit under a "Filter" title. With no flairs the row is a lone "All" chip that
            // filters nothing, so drop it; otherwise continue that section instead of repeating its title.
            for (int i = groups.size() - 1; i > 0; i--) {
                ArrayList<Object> items = groupItems(groups.get(i));
                if (items != null && items.size() <= 1 && groupStyle(groups.get(i)) != listStyle) groups.remove(i);
            }
            if (isProfile && !buttons && groupTitle(groups.get(0)) == null) {
                // Every tab's single menu names its first section.
                groups.set(0, newGroup(groupId(groups.get(0)), str("filter_sort", "Sort by"), listStyle,
                        groupItems(groups.get(0))));
            }
            if (buttons) {
                if (groups.size() == 1) rootTitleRes = stringId("filter_sort", rootTitleRes);
                List<Object> result = new ArrayList<>(menus);
                result.set(0, newMenu(rootId, rootTitleRes, null, groups));
                result.hashCode();
                return result;
            }

            // Build native Filter group rows.
            Offer offer = new Offer(true, false, isProfile, !isProfile, false);
            if (isProfile) offerIndexed(state, scope);
            ArrayList<Object> filterItems = ProfileFilterRows.filterRows(state, offer, 0);
            String filterTitle = str("filter_group_title", "Filter");
            boolean titled = false;
            for (Object group : groups) {
                String title = groupTitle(group);
                if (title != null && title.trim().equalsIgnoreCase(filterTitle)) titled = true;
            }
            Object flairs = null;
            if (!isProfile && posts) {
                ActivityRecovery.Scope room = Archive.session().activity.archivedCommunity(scope.substring(2));
                if (room != null && !room.flairs.isEmpty())
                    flairs = ProfileFilterRows.flairMenu(room, rootId, listStyle, state, filterItems);
            }
            if (posts) groups.add(newGroup(GROUP_FILTERS, titled ? null : filterTitle, listStyle, filterItems));
            List<Object> result = new ArrayList<>(menus);
            result.set(0, newMenu(rootId, rootTitleRes, null, groups));

            if (posts) {
                result.addAll(ProfileFilterRows.filterMenus(rootId, listStyle, state, offer, 0));
                if (flairs != null) result.add(flairs);
            }
            // Compose hashes every menu when it animates to a submenu. Validate the complete model here.
            result.hashCode();
            if (Diagnostics.RECORDING) Diagnostics.event("feed menu delegated groups=" + groups.size());
            return result;
        } catch (RuntimeException | LinkageError ignored) {
            android.util.Log.w("TweakboxRecover", "Feed menu unavailable", ignored);
            return menus;
        }
    }

    /** Offers the pickers every community the profile's index has seen. */
    static void offerIndexed(State state, String scope) {
        ActivityIndex index = Archive.session().activity.existing(scope.substring(2), false);
        if (index == null) return;
        java.util.Set<String> names = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        names.addAll(state.choices);
        names.addAll(index.communities());
        state.choices = new ArrayList<>(names);
    }

    /** What a tab header's first button changes. Its Filters sheet leaves that row out. */
    enum Main { SAVED, HISTORY, SORT, TYPE }

    /** What one sheet offers: post rows, comment rows, Reddit's Show choices, authors, Saved's posts or comments. */
    static final class Offer {
        final boolean posts, comments, activity, authors, saved;
        /** What the tab's own choices are, or null for a sheet that has none. */
        final Main main;
        /** One button opens the tab's choices and filters together, as Reddit's Feed options does on Posts. */
        final boolean single;

        Offer(boolean posts, boolean comments, boolean activity, boolean authors, boolean saved) {
            this(posts, comments, activity, authors, saved, null, false);
        }

        private Offer(boolean posts, boolean comments, boolean activity, boolean authors, boolean saved, Main main,
                      boolean single) {
            this.posts = posts;
            this.comments = comments;
            this.activity = activity;
            this.authors = authors;
            this.saved = saved;
            this.main = main;
            this.single = single;
        }

        Offer buttons(Main main) { return header(main, singleMenu()); }

        Offer header(Main main, boolean single) {
            return new Offer(posts, comments, activity, authors, saved, main, single);
        }

        /** Saved shows one page at a time; post rows only apply to its posts page. */
        Offer forPage(boolean commentsPage) {
            return saved ? new Offer(!commentsPage, commentsPage, false, true, true, main, single) : this;
        }

        /** The tab has separate buttons, so the Subreddit row and More filters are not in its Filters sheet. */
        boolean flat() { return main != null && !single; }
        boolean typeRow() { return posts && (main != Main.TYPE || single); }
        /** Hidden only and Archived only pick out recovered rows, so they need profile recovery. */
        boolean activityRow() { return activity && ExtraFeatures.read(ExtraFeatures.RECOVER_PROFILES); }
    }

    static boolean singleMenu() { return ExtraFeatures.read(ExtraFeatures.SINGLE_FILTER_MENU); }

    private static boolean isTabMenu(List<Object> groups) {
        if (groups == null || groups.isEmpty()) return false;
        return groupId(groups.get(0)) == GROUP_FILTERS;
    }

    // ---- Sheets of profile tabs without one of Reddit's own (FilterPills) -----------------------

    /** Native sort option metadata for tabs whose sheet keeps Reddit's own Sort by group (History). */
    static final class SortOption {
        final int id;
        final String name;
        final String labelKey;
        final String fallback;
        final String icon;

        SortOption(int id, String name, String labelKey, String fallback, String icon) {
            this.id = id;
            this.name = name;
            this.labelKey = labelKey;
            this.fallback = fallback;
            this.icon = icon;
        }
    }

    static final SortOption[] HISTORY_SORTS = {
            new SortOption(ITEM_SORT_RECENT, "RECENT", "label_sort_recent_corestack", "Recent", "icon_clock"),
            new SortOption(ITEM_SORT_UPVOTED, "UPVOTED", "label_sort_upvoted_corestack", "Upvoted", "icon_upvote"),
            new SortOption(ITEM_SORT_DOWNVOTED, "DOWNVOTED", "label_sort_downvoted_corestack", "Downvoted", "icon_downvote"),
            new SortOption(ITEM_SORT_HIDDEN, "HIDDEN", "label_sort_hidden_corestack", "Hidden", "icon_hide"),
    };

    static String historySortForItem(int itemId) {
        for (SortOption option : HISTORY_SORTS) {
            if (option.id == itemId) return option.name;
        }
        return null;
    }

    static boolean dispatchTabSort(int itemId, TabSheet sheet) {
        if (sheet == null || sheet.onSort == null) return false;
        String sort = historySortForItem(itemId);
        if (sort == null) return false;
        sheet.onSort.accept(sort);
        return true;
    }

    /** The open tab sheet: its filters, what it offers and how its list reloads. Sheets open one at a time. */
    static final class TabSheet {
        final String key;
        final Offer offer;
        final Runnable reload;
        final String currentSort;
        final java.util.function.Consumer<String> onSort;
        final FilterPills.ViewMode viewMode;

        TabSheet(String key, Offer offer, Runnable reload) {
            this(key, offer, reload, null, null, null);
        }

        TabSheet(String key, Offer offer, Runnable reload, String currentSort,
                 java.util.function.Consumer<String> onSort) {
            this(key, offer, reload, currentSort, onSort, null);
        }

        TabSheet(String key, Offer offer, Runnable reload, String currentSort,
                 java.util.function.Consumer<String> onSort, FilterPills.ViewMode viewMode) {
            this.key = key;
            this.offer = offer;
            this.reload = reload;
            this.currentSort = currentSort;
            this.onSort = onSort;
            this.viewMode = viewMode;
        }
    }

    private static volatile TabSheet tabSheet;

    /** Builds the whole menu model for one header button's sheet: the tab's own choices, or its filters. */
    static List<Object> tabMenus(TabSheet sheet, int rootId, int titleRes, Object style, boolean filters) {
        tabSheet = sheet;
        return ProfileTabMenus.tabMenus(sheet, rootId, titleRes, style, filters);
    }

    static ArrayList<Object> firstGroupItems(Object menu) {
        return groupItems(menuGroups(menu).get(0));
    }

    static State tabState(String key) { return getOrCreate(key); }

    static State peekTab(String key) { return STATES.get(key); }

    /** Named by rows that open a picker of ours, so Reddit draws the same arrow as on rows with a menu. */
    static final Integer MENU_PICKER = 0x7f900c00;

    /** The menu a tapped row opens, or null when it has none of its own and {@link #handleTap} takes the tap. */
    public static Integer realMenu(Integer menu) { return MENU_PICKER.equals(menu) ? null : menu; }

    /** Returns true if {@code itemId} is a Tweakbox custom filter item and updates the scope's state. */
    public static boolean handleTap(int itemId, Object subreddit, Object vm) {
        if (itemId < ITEM_RANGE_START || itemId > ITEM_RANGE_END) return false;
        if (Diagnostics.RECORDING) Diagnostics.event("feed menu action received");
        try {
            TabSheet sheet = subreddit == null ? tabSheet : null;
            String base = sheet != null ? sheet.key : resolveScope(subreddit);
            if (base == null) return false;
            boolean comments = (itemId & COMMENTS) != 0;
            if (comments) itemId -= COMMENTS;
            if (itemId == ITEM_VIEW && sheet != null && sheet.viewMode != null) {
                refresh(vm, true);
                FilterPills.openViewMode(sheet.viewMode);
                return true;
            }
            if (dispatchTabSort(itemId, sheet)) {
                refresh(vm, true);
                return true;
            }
            String key = comments ? "c/" + base : base;
            State state = STATES.get(key);
            if (state == null) return false;
            Runnable apply = () -> {
                if (STATES.get(key) == state) reload(vm, state, sheet);
            };
            if (itemId == ITEM_SUB || itemId == ITEM_AUTHOR || itemId == ITEM_SITE) {
                SubredditPicker.Kind kind = itemId == ITEM_SUB ? SubredditPicker.Kind.COMMUNITY
                        : itemId == ITEM_AUTHOR ? SubredditPicker.Kind.AUTHOR : SubredditPicker.Kind.SITE;
                java.util.Set<String> chosen = itemId == ITEM_SUB ? state.more.communities
                        : itemId == ITEM_AUTHOR ? state.more.authors : state.more.sites;
                List<String> names = itemId == ITEM_SUB ? state.choices : FeedFilter.sorted(itemId == ITEM_AUTHOR
                        ? state.more.seenAuthors : state.more.seenSites);
                SubredditPicker.showMany(kind, names, chosen, picked -> {
                    synchronized (chosen) {
                        chosen.clear();
                        chosen.addAll(picked);
                    }
                    apply.run();
                });
                return true;
            }
            if (itemId == DATE_CUSTOM) {
                FeedCalendar.show(str("filter_date", "Date"), state.dates, choice -> {
                    state.dates = choice;
                    state.date = DateRange.ANY;
                    apply.run();
                });
                return true;
            }
            if (!select(itemId, state)) return false;
            reload(vm, state, sheet);
        } catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "Filter action unavailable", failed);
        }
        return true;
    }

    static void reload(Object vm, State state, TabSheet sheet) {
        FilterPills.changed();
        if (sheet == null) {
            reload(vm, state);
            return;
        }
        try {
            refresh(vm, true);
            sheet.reload.run();
        } catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "List refresh unavailable", failed);
        }
    }

    static void reload(Object vm, State state) {
        boolean previous = resend(state);
        try { refresh(vm, previous); }
        catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "Feed refresh unavailable", failed);
        }
    }

    private static void refresh(Object vm, boolean allTime) {}

    /** Asks a Feed options listener for a reload, as {@link #refresh} does for an open sheet. */
    private static void resort(Object listener, boolean allTime) {}

    /** Reloads the feed behind {@code listener} after a change made outside Reddit's sheet. */
    static void reload(State state, Object listener) {
        resort(listener, resend(state));
    }

    /** The feed being reloaded with the sort it has. Reddit skips a choice equal to the last, so its time varies. */
    private static volatile State resending;

    private static boolean resend(State state) {
        resending = state;
        if (state.ranged()) {
            state.resent = !state.resent;
            return false;
        }
        boolean previous = state.allTime;
        state.allTime = !previous;
        return previous;
    }

    /** The sort a reload of ours asks for: the one that is on, where Reddit's bridge starts from New. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Object refreshSort(Object newest) {
        State state = resending;
        if (state == null || state.sort == null) return newest;
        try {
            return Enum.valueOf(((Enum) newest).getDeclaringClass(), state.sort);
        } catch (IllegalArgumentException unknown) {
            return newest;
        }
    }

    static boolean select(int itemId, State state) {
        return ProfileFilterSelection.select(itemId, state);
    }

    // The app persists the previous sort across restarts. Alternate from the observed request, per scope.
    public static Object refreshTimeFrame(boolean alreadyAllTime) {
        State state = resending;
        boolean ranged = state != null && state.ranged();
        if (ranged ? state.resent || state.range == null : alreadyAllTime) return null;
        try {
            Class<?> type = Class.forName("com.reddit.listing.model.sort.SortTimeFrame", false,
                    ActivityFilters.class.getClassLoader());
            return type.getField(ranged ? state.range : "ALL").get(null);
        } catch (ReflectiveOperationException | LinkageError e) {
            return null;
        }
    }

    /** Clears {@code oldestFirst} when the user picks a native Reddit sort option. */
    public static void onNativeSortTap(Object subreddit) {
        String scope = resolveScope(subreddit);
        if (scope == null) return;
        State state = STATES.get(scope);
        if (state == null) return;
        state.oldestFirst = false;
        state.resent = false;
    }

    static Object choice(int id, int parentId, String title, boolean selected) {
        return choice(id, parentId, title, selected, choiceIcon(id, parentId));
    }

    /** A row on a submenu. As on Reddit's own sheets, the one that is on has a grey band and a filled icon. */
    static Object choice(int id, int parentId, String title, boolean on, String icon) {
        return newItem(id, Integer.valueOf(parentId), title, iconLambda(rowIcon(icon, on)), null, on, false, null);
    }

    /** A row on a sheet's first page. As on Reddit's own sheets, one that is on has a tick and a filled icon. */
    static Object row(int id, String title, String icon, Integer submenuId, boolean on, String subtitle) {
        return newItem(id, null, title, iconLambda(rowIcon(icon, on)), submenuId, false, on, subtitle);
    }

    static String rowIcon(String icon, boolean on) { return on ? icon + "_fill" : icon; }

    static String choiceIcon(int id, int parent) {
        if (parent == ITEM_FLAIR) return "icon_tag";
        switch (id) {
            case TYPE_TEXT: return "icon_text_post";
            case TYPE_IMAGE: return "icon_image";
            case TYPE_VIDEO: return "icon_video";
            case TYPE_GALLERY: return "icon_gallery";
            case TYPE_LINK: return "icon_link";
            case TYPE_CROSSPOST: return "icon_crosspost";
            case ACT_HIDDEN: return "icon_hide";
            case ACT_ARCHIVE: return "icon_archive";
            case DATE_CUSTOM: return "icon_calendar";
            case ACT_ALL: case TYPE_ALL: return "icon_all";
            default: return "icon_radio_button";
        }
    }

    /**
     * Corrects the row of Reddit's own sort. A reload of ours makes the sheet forget the time range that is still in
     * use and call it "now", and the row must not look chosen while Oldest is.
     */
    private static void correctSort(List<Object> groups, State state, Object style) {
        boolean ranged = state.ranged(), oldest = ProfileSort.oldest(state);
        boolean forgotten = state.resent && ranged && state.range != null;
        if (state.sort == null || !(oldest || forgotten) || groups.isEmpty()) return;
        String sort = state.sort.toLowerCase(Locale.ROOT);
        String name = "subreddit_feed_options_bottom_sheet_sort_" + sort;
        ArrayList<Object> items = groupItems(groups.get(0));
        int id = redditId(name), menu = redditId(name + "_menu");
        if (items == null || id == 0 || ranged && menu == 0) return;
        ArrayList<Object> corrected = new ArrayList<>(items);
        for (int i = 0; i < corrected.size(); i++) {
            if (itemId(corrected.get(i)) != id) continue;
            corrected.set(i, row(id, ProfileSort.sortName(state.sort), "icon_" + sort, ranged ? Integer.valueOf(menu) : null,
                    !oldest, ranged && !oldest ? ProfileSort.rangeName(state.range) : null));
            groups.set(0, newGroup(groupId(groups.get(0)), groupTitle(groups.get(0)), style, corrected));
            return;
        }
    }

    private static int redditId(String name) {
        Context context = AppContext.get();
        return context == null ? 0 : context.getResources().getIdentifier(name, "id", context.getPackageName());
    }

    /** Reddit's own sort rows, found by name since the numbers change with every Reddit version. */
    private static boolean isSortGroup(ArrayList<Object> items) {
        int newest = redditId("subreddit_feed_options_bottom_sheet_sort_new");
        for (Object item : items) if (newest != 0 && itemId(item) == newest) return true;
        return false;
    }

    private static String resolveScope(Object subreddit) {
        if (subreddit != null) {
            String name = subredditName(subreddit);
            if (name != null && !name.isEmpty()) {
                if (name.regionMatches(true, 0, "u_", 0, 2) || name.regionMatches(true, 0, "u/", 0, 2)) {
                    return scopeKey(name.substring(2), false);
                }
                String key = scopeKey(name.replaceFirst("(?i)^r/", ""), true);
                if (lastProfile != null && lastProfile.equals("u/" + key.substring(2))) return lastProfile;
                return key;
            }
            return lastCommunity;
        }
        return lastProfile;
    }

    private static Object iconLambda(String drawableName) {
        try {
            final Object spec = ActivityBadges.iconSpec(20, drawableName);
            if (spec == null) throw new IllegalStateException("Missing feed menu icon");
            Class<?> fn2 = Class.forName("kotlin.jvm.functions.Function2");
            return Proxy.newProxyInstance(fn2.getClassLoader(), new Class<?>[]{fn2}, (proxy, method, args) -> {
                String name = method.getName();
                if ("invoke".equals(name)) return spec;
                if ("equals".equals(name)) return proxy == args[0];
                if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                if ("toString".equals(name)) return "TweakboxIcon(" + drawableName + ")";
                return null;
            });
        } catch (Exception ignored) {
            throw new IllegalStateException("Cannot create menu icon", ignored);
        }
    }

    static String activityLabel(ActivityMode mode) {
        switch (mode) {
            case HIDDEN: return str("filter_activity_hidden", "Hidden only");
            case ARCHIVE: return str("filter_activity_archive", "Archived only");
            default: return str("filter_activity_all", "All posts");
        }
    }

    static String dateLabel(DateRange range) {
        switch (range) {
            case DAY: return str("filter_date_day", "Past 24 hours");
            case WEEK: return str("filter_date_week", "Past week");
            case MONTH: return str("filter_date_month", "Past month");
            case YEAR: return str("filter_date_year", "Past year");
            default: return str("filter_date_any", "Any time");
        }
    }

    static String postTypeLabel(PostType type) {
        switch (type) {
            case TEXT: return str("filter_type_text", "Text");
            case IMAGE: return str("filter_type_image", "Image");
            case VIDEO: return str("filter_type_video", "Video");
            case GALLERY: return str("filter_type_gallery", "Gallery");
            case CROSSPOST: return str("filter_type_crosspost", "Crosspost");
            case LINK: return str("filter_type_link", "Link");
            default: return str("filter_type_all", "All types");
        }
    }

    static int stringId(String key, int fallback) {
        Context context = SignedOutSession.appContext();
        if (context == null) return fallback;
        int id = context.getResources().getIdentifier("tweakbox_reddit_" + key, "string", context.getPackageName());
        return id != 0 ? id : fallback;
    }

    static int redditStringId(String name, int fallback) {
        Context context = AppContext.get();
        int id = context == null ? 0 : context.getResources().getIdentifier(name, "string", context.getPackageName());
        return id != 0 ? id : fallback;
    }

    static String redditStr(String name, String fallback) {
        Context context = AppContext.get();
        if (context == null) return fallback;
        Resources res = context.getResources();
        int id = res.getIdentifier(name, "string", context.getPackageName());
        return id != 0 ? res.getString(id) : fallback;
    }

    static String str(String key, String fallback) {
        Context context = AppContext.get();
        if (context == null) return fallback;
        Resources res = context.getResources();
        int id = res.getIdentifier("tweakbox_reddit_" + key, "string", context.getPackageName());
        return id != 0 ? res.getString(id) : fallback;
    }

    // ---- Patch-replaced bridges (FeedOptionsPatch.kt) ------------------------------------------

    private static String subredditName(Object subreddit) { return null; }
    /** System Back on a Feed Options screen: shows the parent menu and returns true when a submenu is open. */
    public static boolean submenuBack(Object screen) { return false; }
    private static int menuId(Object menu) { return 0; }
    private static int menuTitleRes(Object menu) { return 0; }
    private static List<Object> menuGroups(Object menu) { return null; }
    static Object newMenu(int id, int titleRes, Integer prevMenuId, List<Object> groups) { return null; }
    private static int groupId(Object group) { return 0; }
    private static String groupTitle(Object group) { return null; }
    private static Object groupStyle(Object group) { return null; }
    private static ArrayList<Object> groupItems(Object group) { return null; }
    static Object newGroup(int id, String title, Object style, ArrayList<Object> items) { return null; }
    static int itemId(Object item) { return 0; }
    private static boolean itemSelected(Object item) { return false; }
    private static boolean itemCheckMarked(Object item) { return false; }
    private static Object withSelected(Object item, boolean selected) { return item; }
    private static Object newItem(int id, Integer parentId, String title, Object iconFn2, Integer submenuId,
                                  boolean selected, boolean checkMarked, String subtitle) { return null; }
}
