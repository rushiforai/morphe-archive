package app.tweakbox.extension.reddit;

import android.content.Context;
import android.content.res.Resources;
import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Proxy;
import java.time.Instant;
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

    private static final int GROUP_FILTERS = 0x7f9000f0;
    private static final int GROUP_SUBMENU_BASE = 0x7f9000f1;

    private static final int COMMENTS = 0x1000;
    private static final int ITEM_FLAIR = 0x7f900007;
    private static final int MENU_FLAIR = 0x7f900400;
    private static final int MENU_ACTIVITY = 0x7f900100;
    private static final int MENU_DATE = 0x7f900200;
    private static final int MENU_POST_TYPE = 0x7f900300;

    private static final int ITEM_ACTIVITY = 0x7f900001;
    private static final int ITEM_DATE = 0x7f900002;
    private static final int ITEM_POST_TYPE = 0x7f900003;
    private static final int ITEM_RESET = 0x7f900004;
    static final int ITEM_SORT_OLDEST = 0x7f900005;

    private static final int ACT_ALL = 0x7f900101;
    private static final int ACT_HIDDEN = 0x7f900102;
    private static final int ACT_ARCHIVE = 0x7f900103;

    private static final int DATE_ANY = 0x7f900201;
    private static final int DATE_DAY = 0x7f900202;
    private static final int DATE_WEEK = 0x7f900203;
    private static final int DATE_MONTH = 0x7f900204;
    private static final int DATE_YEAR = 0x7f900205;

    private static final int TYPE_ALL = 0x7f900301;
    private static final int TYPE_TEXT = 0x7f900302;
    private static final int TYPE_IMAGE = 0x7f900303;
    private static final int TYPE_VIDEO = 0x7f900304;
    private static final int TYPE_GALLERY = 0x7f900305;
    private static final int TYPE_LINK = 0x7f900306;

    private static final int TYPE_CROSSPOST = 0x7f900307;

    private static final int DATE_CUSTOM = 0x7f900206;
    private static final int ITEM_SUB = 0x7f900006;

    static final class State {
        volatile boolean allTime;
        volatile DateSheet.Choice dates;
        volatile String subreddit;
        volatile String flair;
        List<String> flairIds = Collections.emptyList();
        volatile List<String> choices = Collections.emptyList();
        ActivityMode activity = ActivityMode.ALL;
        DateRange date = DateRange.ANY;
        PostType postType = PostType.ALL;
        boolean oldestFirst;

        boolean isDefault() {
            return flair == null && dates == null && subreddit == null && activity == ActivityMode.ALL && date == DateRange.ANY
                    && postType == PostType.ALL && !oldestFirst;
        }

        boolean filtersItems() {
            return dates != null || subreddit != null || activity != ActivityMode.ALL || date != DateRange.ANY || postType != PostType.ALL;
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

    // ---- Edge & record filtering ---------------------------------------------------------------

    static boolean matchesNode(State state, JSONObject node, boolean comments, boolean isNative,
                               ActivityBadges.Kind badge) {
        if (state == null || !state.filtersItems() || node == null) return true;
        if (!matchesActivity(state, isNative, badge)) return false;
        if (state.subreddit != null && !state.subreddit.equalsIgnoreCase(community(node))) return false;
        if (!FeedCalendar.matches(state.dates, ActivityRows.edgeTime(node, comments))) return false;
        long cutoff = state.minTimestamp(Instant.now().getEpochSecond());
        if (cutoff > 0) {
            long time = ActivityRows.edgeTime(node, comments);
            if (time > 0 && time < cutoff) return false;
        }
        if (!comments && state.postType != PostType.ALL) {
            return classifyNode(node) == state.postType;
        }
        return true;
    }

    static boolean matchesRecord(State state, JSONObject row, boolean comments, ActivityBadges.Kind badge) {
        if (state == null || !state.filtersItems() || row == null) return true;
        if (!matchesActivity(state, false, badge)) return false;
        if (state.subreddit != null && !state.subreddit.equalsIgnoreCase(row.optString("subreddit"))) return false;
        if (!FeedCalendar.matches(state.dates, row.optLong("created_utc"))) return false;
        long cutoff = state.minTimestamp(Instant.now().getEpochSecond());
        if (cutoff > 0) {
            long time = row.optLong("created_utc", 0);
            if (time > 0 && time < cutoff) return false;
        }
        if (!comments && state.postType != PostType.ALL) {
            return classifyRecord(row) == state.postType;
        }
        return true;
    }

    static String community(JSONObject node) {
        JSONObject post = node.optJSONObject("postInfo");
        if (post == null) post = node.optJSONObject("post");
        JSONObject sub = (post == null ? node : post).optJSONObject("subreddit");
        if (sub != null) return sub.optString("prefixedName", sub.optString("name")).replaceFirst("(?i)^r/", "");
        JSONArray cells = node.optJSONArray("cells");
        for (int i = 0; cells != null && i < cells.length(); i++) {
            JSONObject cell = cells.optJSONObject(i);
            if (cell == null) continue;
            if (cell.optJSONObject("metadataCell") != null) cell = cell.optJSONObject("metadataCell");
            String label = cell.optString("detailsString", cell.optString("subredditName"));
            if (label.startsWith("r/")) return label.substring(2);
        }
        return "";
    }

    private static boolean matchesActivity(State state, boolean isNative, ActivityBadges.Kind badge) {
        switch (state.activity) {
            case HIDDEN:
                return !isNative && badge == ActivityBadges.Kind.HIDDEN;
            case ARCHIVE:
                return !isNative && (badge == ActivityBadges.Kind.ARCHIVE
                        || badge == ActivityBadges.Kind.REMOVED || badge == ActivityBadges.Kind.DELETED);
            default:
                return true;
        }
    }

    static PostType classifyNode(JSONObject node) {
        JSONArray cells = node.optJSONArray("cells");
        if (cells == null) return PostType.TEXT;

        for (int i = 0; i < cells.length(); i++) {
            JSONObject cell = cells.optJSONObject(i);
            if (cell == null) continue;
            String type = cell.optString("__typename", "");
            if ("GalleryCell".equals(type)) return PostType.GALLERY;
            if (type.contains("Video") || type.contains("Gif")) return PostType.VIDEO;
            if ("ImageCell".equals(type) || "MediaCell".equals(type)) return PostType.IMAGE;
            if ("LinkCell".equals(type) || "OutboundLinkCell".equals(type)) return PostType.LINK;
            if ("CrossPostCell".equals(type)) return PostType.CROSSPOST;
        }
        return PostType.TEXT;
    }

    static PostType classifyRecord(JSONObject row) {
        if (!row.isNull("crosspost_parent_list") || Crossposts.reference(row) != null) return PostType.CROSSPOST;
        JSONArray gallery = row.optJSONArray("gallery");
        if ((gallery != null && gallery.length() > 1) || row.optBoolean("is_gallery")
                || row.optJSONObject("gallery_data") != null) {
            return PostType.GALLERY;
        }
        if (row.optBoolean("is_video") || "hosted:video".equals(row.optString("post_hint"))
                || "rich:video".equals(row.optString("post_hint"))) {
            return PostType.VIDEO;
        }
        String url = row.optString("url", "");

        if ("image".equals(row.optString("post_hint"))
                || url.matches("(?i)^https?://.+\\.(?:jpg|jpeg|png|webp|gif)(?:\\?.*)?$")) {
            return PostType.IMAGE;
        }
        if (!row.optBoolean("is_self", true) && !url.isEmpty()) {
            return PostType.LINK;
        }
        return PostType.TEXT;
    }

    // ---- Native Feed Options bottom sheet integration (FeedOptionsPatch.kt) --------------------

    /** Called from SubredditFeedOptionsBottomSheetViewModel.<init> to augment the native menu list. */
    @SuppressWarnings("unchecked")
    public static List<Object> augmentMenus(Object subreddit, List<Object> menus) {
        if (menus == null || menus.isEmpty()) return menus;
        if (!ExtraFeatures.read(ExtraFeatures.RECOVER_PROFILES) && !ExtraFeatures.archive()) return menus;
        try {
            Object root = menus.get(0);
            int rootId = menuId(root);
            int rootTitleRes = menuTitleRes(root);
            List<Object> origGroups = menuGroups(root);
            if (origGroups == null || origGroups.isEmpty()) return menus;

            String scope = resolveScope(subreddit);
            if (scope == null) return menus;
            boolean isProfile = scope.startsWith("u/");
            if (isProfile ? !ExtraFeatures.read(ExtraFeatures.RECOVER_PROFILES)
                    : !CommunityPages.enabled() || !Archive.session().activity.isArchivedCommunity(scope.substring(2))) {
                return menus;
            }
            boolean posts = ExtraFeatures.read(ExtraFeatures.FEED_FILTERS);
            boolean comments = isProfile && ExtraFeatures.read(ExtraFeatures.COMMENT_FILTERS);
            if (!posts && !comments) return menus;
            State state = posts ? getOrCreate(scope) : new State();

            List<Object> groups = new ArrayList<>(origGroups);
            Object listStyle = groupStyle(groups.get(0));
            // If archive is enabled, append "Oldest (Archive)" to the first Sort group when present.
            if (posts && ExtraFeatures.archive() && !groups.isEmpty()) {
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
                    newSortItems.add(newItem(
                            ITEM_SORT_OLDEST, null, str("filter_oldest", "Oldest"),
                            iconLambda("icon_archive"), null, state.oldestFirst, state.oldestFirst,
                            str("filter_archive_tag", "Archive")));
                    groups.set(0, newGroup(groupId(firstGroup), groupTitle(firstGroup), listStyle, newSortItems));
                }
            }

            // Build native Filter group rows.
            ArrayList<Object> filterItems = new ArrayList<>();
            filterItems.add(newItem(
                    ITEM_DATE, null, str("filter_date", "Date"),
                    iconLambda("icon_clock"), Integer.valueOf(MENU_DATE),
                    state.dates != null || state.date != DateRange.ANY, false, state.dates == null ? dateLabel(state.date) : FeedCalendar.label(state.dates)));
            filterItems.add(newItem(
                    ITEM_POST_TYPE, null, str("filter_post_type", "Post type"),
                    iconLambda("icon_text_post"), Integer.valueOf(MENU_POST_TYPE),
                    state.postType != PostType.ALL, false, postTypeLabel(state.postType)));
            if (isProfile) {
                filterItems.add(newItem(
                        ITEM_ACTIVITY, null, str("filter_activity", "Show"),
                        iconLambda("icon_hide"), Integer.valueOf(MENU_ACTIVITY),
                        state.activity != ActivityMode.ALL, false, activityLabel(state.activity)));
            }
            if (isProfile) {
                ActivityIndex index = Archive.session().activity.existing(scope.substring(2), false);
                java.util.Set<String> names = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
                if (index != null) names.addAll(index.communities());
                if (state.subreddit != null) names.add(state.subreddit);
                state.choices = new ArrayList<>(names);
                if (!names.isEmpty() && FeedCalendar.available()) filterItems.add(newItem(ITEM_SUB, null, str("filter_community", "Subreddit"),
                        iconLambda("icon_community"), null, state.subreddit != null, false,
                        state.subreddit == null ? str("filter_everywhere", "All subreddits") : ArchiveModel.prefixed(state.subreddit)));
            }
            if (!state.isDefault()) {
                filterItems.add(newItem(
                        ITEM_RESET, null, str("filter_reset", "Reset filters"),
                        iconLambda("icon_undo"), null, false, false, null));
            }
            // Reddit's flair chips sit under a "Filter" title. With no flairs the row is a lone "All" chip that
            // filters nothing, so drop it; otherwise continue that section instead of repeating its title.
            for (int i = groups.size() - 1; i > 0; i--) {
                ArrayList<Object> items = groupItems(groups.get(i));
                if (items != null && items.size() <= 1 && groupStyle(groups.get(i)) != listStyle) groups.remove(i);
            }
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
                    flairs = flairMenu(room, rootId, listStyle, state, filterItems);
            }
            if (posts) groups.add(newGroup(GROUP_FILTERS, titled ? null : filterTitle, listStyle, filterItems));
            State replies = comments ? getOrCreate("c/" + scope) : null;
            if (comments) {
                replies.choices = state.choices;
                ArrayList<Object> items = new ArrayList<>();
                items.add(newItem(ITEM_DATE + COMMENTS, null, str("filter_date", "Date"),
                        iconLambda("icon_clock"), MENU_DATE + COMMENTS, replies.dates != null || replies.date != DateRange.ANY,
                        false, replies.dates == null ? dateLabel(replies.date) : FeedCalendar.label(replies.dates)));
                items.add(newItem(ITEM_ACTIVITY + COMMENTS, null, str("filter_activity", "Show"),
                        iconLambda("icon_hide"), MENU_ACTIVITY + COMMENTS, replies.activity != ActivityMode.ALL,
                        false, replies.activity == ActivityMode.ALL ? str("filter_comments_all", "All comments")
                                : activityLabel(replies.activity)));
                if (!replies.choices.isEmpty() && FeedCalendar.available()) items.add(newItem(ITEM_SUB + COMMENTS,
                        null, str("filter_community", "Subreddit"), iconLambda("icon_community"), null,
                        replies.subreddit != null, false, replies.subreddit == null ? str("filter_everywhere", "All subreddits")
                                : ArchiveModel.prefixed(replies.subreddit)));
                if (!replies.isDefault()) items.add(newItem(ITEM_RESET + COMMENTS, null, str("filter_reset", "Reset filters"),
                        iconLambda("icon_undo"), null, false, false, null));
                groups.add(newGroup(GROUP_FILTERS + COMMENTS, str("filter_comments", "Comments"), listStyle, items));
            }

            List<Object> result = new ArrayList<>(menus);
            result.set(0, newMenu(rootId, rootTitleRes, null, groups));

            if (posts) {
                if (isProfile) result.add(buildActivitySubmenu(rootId, listStyle, state, 0));
                result.add(buildDateSubmenu(rootId, listStyle, state, 0));
                result.add(buildPostTypeSubmenu(rootId, listStyle, state));
                if (flairs != null) result.add(flairs);
            }
            if (comments) {
                result.add(buildActivitySubmenu(rootId, listStyle, replies, COMMENTS));
                result.add(buildDateSubmenu(rootId, listStyle, replies, COMMENTS));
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

    /** Returns true if {@code itemId} is a Tweakbox custom filter item and updates the scope's state. */
    public static boolean handleTap(int itemId, Object subreddit, Object vm) {
        if (itemId < ITEM_RANGE_START || itemId > ITEM_RANGE_END) return false;
        if (Diagnostics.RECORDING) Diagnostics.event("feed menu action received");
        try {
            String base = resolveScope(subreddit);
            if (base == null) return false;
            boolean comments = (itemId & COMMENTS) != 0;
            if (comments) itemId -= COMMENTS;
            String key = comments ? "c/" + base : base;
            State state = STATES.get(key);
            if (state == null) return false;
            if (itemId == ITEM_SUB) {
                SubredditPicker.show(state.choices, state.subreddit, selected -> {
                    if (STATES.get(key) != state) return;
                    state.subreddit = selected;
                    reload(vm, state);
                });
                return true;
            }
            if (itemId == DATE_CUSTOM) {
                FeedCalendar.show(str("filter_date", "Date"), state.dates, choice -> {
                    if (STATES.get(key) != state) return;
                    state.dates = choice;
                    state.date = DateRange.ANY;
                    reload(vm, state);
                });
                return true;
            }
            if (!select(itemId, state)) return false;
            reload(vm, state);
        } catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "Filter action unavailable", failed);
        }
        return true;
    }

    private static void reload(Object vm, State state) {
        boolean previous = state.allTime;
        state.allTime = !previous;
        try { refresh(vm, previous); }
        catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "Feed refresh unavailable", failed);
        }
    }

    private static void refresh(Object vm, boolean allTime) {}

    static boolean select(int itemId, State state) {
        if (itemId > MENU_FLAIR && itemId <= MENU_FLAIR + 1 + state.flairIds.size()) {
            int index = itemId - MENU_FLAIR - 2;
            state.flair = index < 0 ? null : state.flairIds.get(index);
            return true;
        }
        if (itemId >= DATE_ANY && itemId <= DATE_YEAR) state.dates = null;
        switch (itemId) {
            case ITEM_SORT_OLDEST:
                state.oldestFirst = !state.oldestFirst;
                return true;
            case ITEM_RESET:
                state.flair = null;
                state.dates = null;
                state.subreddit = null;
                state.activity = ActivityMode.ALL;
                state.date = DateRange.ANY;
                state.postType = PostType.ALL;
                state.oldestFirst = false;
                return true;
            case ACT_ALL: state.activity = ActivityMode.ALL; return true;
            case ACT_HIDDEN: state.activity = ActivityMode.HIDDEN; return true;
            case ACT_ARCHIVE: state.activity = ActivityMode.ARCHIVE; return true;
            case DATE_ANY: state.date = DateRange.ANY; return true;
            case DATE_DAY: state.date = DateRange.DAY; return true;
            case DATE_WEEK: state.date = DateRange.WEEK; return true;
            case DATE_MONTH: state.date = DateRange.MONTH; return true;
            case DATE_YEAR: state.date = DateRange.YEAR; return true;
            case TYPE_ALL: state.postType = PostType.ALL; return true;
            case TYPE_TEXT: state.postType = PostType.TEXT; return true;
            case TYPE_IMAGE: state.postType = PostType.IMAGE; return true;
            case TYPE_VIDEO: state.postType = PostType.VIDEO; return true;
            case TYPE_GALLERY: state.postType = PostType.GALLERY; return true;
            case TYPE_CROSSPOST: state.postType = PostType.CROSSPOST; return true;
            case TYPE_LINK: state.postType = PostType.LINK; return true;
            default:
                return false;
        }
    }

    // The app persists the previous sort across restarts. Alternate from the observed request, per scope.
    public static Object refreshTimeFrame(boolean alreadyAllTime) {
        if (alreadyAllTime) return null;
        try {
            Class<?> type = Class.forName("com.reddit.listing.model.sort.SortTimeFrame", false,
                    ActivityFilters.class.getClassLoader());
            return type.getField("ALL").get(null);
        } catch (ReflectiveOperationException | LinkageError e) {
            return null;
        }
    }

    /** Clears {@code oldestFirst} when the user picks a native Reddit sort option. */
    public static void onNativeSortTap(Object subreddit) {
        String scope = resolveScope(subreddit);
        if (scope == null) return;
        State state = STATES.get(scope);
        if (state != null) state.oldestFirst = false;
    }

    private static Object flairMenu(ActivityRecovery.Scope scope, int root, Object style, State state,
                                    ArrayList<Object> filters) {
        List<String> ids = new ArrayList<>(scope.flairs.keySet());
        ids.sort(java.util.Comparator.comparing(id -> scope.flairs.get(id).optString("link_flair_text"),
                String.CASE_INSENSITIVE_ORDER));
        state.flairIds = ids;
        ArrayList<Object> items = new ArrayList<>();
        String label = str("filter_all_flairs", "All flairs");
        items.add(choice(MENU_FLAIR + 1, ITEM_FLAIR, label, state.flair == null));
        for (int i = 0; i < ids.size(); i++) {
            String text = scope.flairs.get(ids.get(i)).optString("link_flair_text");
            boolean selected = ids.get(i).equals(state.flair);
            if (selected) label = text;
            items.add(choice(MENU_FLAIR + 2 + i, ITEM_FLAIR, text, selected));
        }
        filters.add(newItem(ITEM_FLAIR, null, str("filter_flair", "Post flair"), iconLambda("icon_tag"),
                MENU_FLAIR, state.flair != null, false, label));
        return newMenu(MENU_FLAIR, stringId("filter_flair", 0), root, Collections.singletonList(
                newGroup(GROUP_SUBMENU_BASE + 3, null, style, items)));
    }

    private static Object buildActivitySubmenu(int rootId, Object listStyle, State state, int offset) {
        ArrayList<Object> items = new ArrayList<>();
        items.add(choice(ACT_ALL + offset, ITEM_ACTIVITY + offset, offset == 0 ? str("filter_activity_all", "All posts") : str("filter_comments_all", "All comments"),
                state.activity == ActivityMode.ALL));
        items.add(choice(ACT_HIDDEN + offset, ITEM_ACTIVITY + offset, str("filter_activity_hidden", "Hidden only"),
                state.activity == ActivityMode.HIDDEN));
        if (ExtraFeatures.archive()) {
            items.add(choice(ACT_ARCHIVE + offset, ITEM_ACTIVITY + offset, str("filter_activity_archive", "Archived only"),
                    state.activity == ActivityMode.ARCHIVE));
        }
        List<Object> groups = Collections.singletonList(newGroup(GROUP_SUBMENU_BASE + offset, null, listStyle, items));
        return newMenu(MENU_ACTIVITY + offset, stringId("filter_activity", 0), Integer.valueOf(rootId), groups);
    }

    private static Object buildDateSubmenu(int rootId, Object listStyle, State state, int offset) {
        ArrayList<Object> items = new ArrayList<>();
        items.add(choice(DATE_ANY + offset, ITEM_DATE + offset, str("filter_date_any", "Any time"), state.dates == null && state.date == DateRange.ANY));
        if (FeedCalendar.available()) items.add(choice(DATE_CUSTOM + offset, ITEM_DATE + offset,
                str("filter_custom_dates", "Custom dates"), state.dates != null));
        items.add(choice(DATE_DAY + offset, ITEM_DATE + offset, str("filter_date_day", "Past 24 hours"), state.date == DateRange.DAY));
        items.add(choice(DATE_WEEK + offset, ITEM_DATE + offset, str("filter_date_week", "Past week"), state.date == DateRange.WEEK));
        items.add(choice(DATE_MONTH + offset, ITEM_DATE + offset, str("filter_date_month", "Past month"), state.date == DateRange.MONTH));
        items.add(choice(DATE_YEAR + offset, ITEM_DATE + offset, str("filter_date_year", "Past year"), state.date == DateRange.YEAR));
        List<Object> groups = Collections.singletonList(newGroup(GROUP_SUBMENU_BASE + offset + 1, null, listStyle, items));
        return newMenu(MENU_DATE + offset, stringId("filter_date", 0), Integer.valueOf(rootId), groups);
    }

    private static Object buildPostTypeSubmenu(int rootId, Object listStyle, State state) {
        ArrayList<Object> items = new ArrayList<>();
        items.add(choice(TYPE_ALL, ITEM_POST_TYPE, str("filter_type_all", "All types"), state.postType == PostType.ALL));
        items.add(choice(TYPE_TEXT, ITEM_POST_TYPE, str("filter_type_text", "Text"), state.postType == PostType.TEXT));
        items.add(choice(TYPE_IMAGE, ITEM_POST_TYPE, str("filter_type_image", "Image"), state.postType == PostType.IMAGE));
        items.add(choice(TYPE_VIDEO, ITEM_POST_TYPE, str("filter_type_video", "Video"), state.postType == PostType.VIDEO));
        items.add(choice(TYPE_GALLERY, ITEM_POST_TYPE, str("filter_type_gallery", "Gallery"), state.postType == PostType.GALLERY));
        items.add(choice(TYPE_CROSSPOST, ITEM_POST_TYPE, postTypeLabel(PostType.CROSSPOST), state.postType == PostType.CROSSPOST));
        items.add(choice(TYPE_LINK, ITEM_POST_TYPE, str("filter_type_link", "Link"), state.postType == PostType.LINK));
        List<Object> groups = Collections.singletonList(newGroup(GROUP_SUBMENU_BASE + 2, null, listStyle, items));
        return newMenu(MENU_POST_TYPE, stringId("filter_post_type", 0), Integer.valueOf(rootId), groups);
    }

    private static Object choice(int id, int parentId, String title, boolean selected) {
        return newItem(id, Integer.valueOf(parentId), title, iconLambda(choiceIcon(id, parentId)), null, selected, selected, null);
    }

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
            case ACT_ALL: case TYPE_ALL: case DATE_ANY: return "icon_all";
            default: return parent == ITEM_SUB ? "icon_community" : "icon_clock";
        }
    }

    private static boolean isSortGroup(ArrayList<Object> items) {
        for (Object item : items) {
            int id = itemId(item);
            if (id == 0x7f0b0454 || id == 0x7f0b0457 || id == 0x7f0b0458 || id == 0x7f0b045a) return true;
        }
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

    private static String activityLabel(ActivityMode mode) {
        switch (mode) {
            case HIDDEN: return str("filter_activity_hidden", "Hidden only");
            case ARCHIVE: return str("filter_activity_archive", "Archived only");
            default: return str("filter_activity_all", "All posts");
        }
    }

    private static String dateLabel(DateRange range) {
        switch (range) {
            case DAY: return str("filter_date_day", "Past 24 hours");
            case WEEK: return str("filter_date_week", "Past week");
            case MONTH: return str("filter_date_month", "Past month");
            case YEAR: return str("filter_date_year", "Past year");
            default: return str("filter_date_any", "Any time");
        }
    }

    private static String postTypeLabel(PostType type) {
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

    private static int stringId(String key, int fallback) {
        Context context = SignedOutSession.appContext();
        if (context == null) return fallback;
        int id = context.getResources().getIdentifier("tweakbox_reddit_" + key, "string", context.getPackageName());
        return id != 0 ? id : fallback;
    }

    static String str(String key, String fallback) {
        Context context = SignedOutSession.appContext();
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
    private static Object newMenu(int id, int titleRes, Integer prevMenuId, List<Object> groups) { return null; }
    private static int groupId(Object group) { return 0; }
    private static String groupTitle(Object group) { return null; }
    private static Object groupStyle(Object group) { return null; }
    private static ArrayList<Object> groupItems(Object group) { return null; }
    private static Object newGroup(int id, String title, Object style, ArrayList<Object> items) { return null; }
    private static int itemId(Object item) { return 0; }
    private static boolean itemSelected(Object item) { return false; }
    private static boolean itemCheckMarked(Object item) { return false; }
    private static Object withSelected(Object item, boolean selected) { return item; }
    private static Object newItem(int id, Integer parentId, String title, Object iconFn2, Integer submenuId,
                                  boolean selected, boolean checkMarked, String subtitle) { return null; }
}
