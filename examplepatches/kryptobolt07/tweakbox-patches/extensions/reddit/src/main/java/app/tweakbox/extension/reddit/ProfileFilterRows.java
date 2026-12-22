package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ActivityFilters.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

final class ProfileFilterRows {
    private ProfileFilterRows() {}

    /** How many filters behind a button are on. Subreddit counts unless it has a button of its own. */
    static int filterCount(State state, Offer offer) {
        int count = state.more.moreCount(offer.posts);
        if (!offer.flat() && !state.more.communities.isEmpty()) count++;
        if (state.dates != null || state.date != DateRange.ANY) count++;
        if (offer.typeRow() && state.postType != PostType.ALL) count++;
        if (offer.activityRow() && state.activity != ActivityMode.ALL) count++;
        return count;
    }

    /** The rows under the sheet's Filter title: Show, Date, Post type, Subreddit, More filters, Reset. */
    static ArrayList<Object> filterRows(State state, Offer offer, int offset) {
        return filterRows(state, offer, offset, null);
    }

    static ArrayList<Object> filterRows(State state, Offer offer, int offset, FilterPills.ViewMode viewMode) {
        ArrayList<Object> rows = new ArrayList<>();
        if (offer.saved && offer.main == null) {
            rows.add(row(ITEM_SHOW + offset, str("filter_activity", "Show"), "icon_save", MENU_SHOW + offset, false,
                    state.savedComments ? str("filter_show_comments", "Comments")
                            : str("filter_show_posts", "Posts")));
        }
        if (viewMode != null) {
            rows.add(row(ITEM_VIEW + offset, redditStr("view_mode_options_title", "Post view"),
                    viewMode.card ? "icon_card" : "icon_classic", MENU_PICKER, false,
                    redditStr(viewMode.card ? "option_card" : "option_compact", viewMode.card ? "Card" : "Compact")));
        }
        rows.add(row(ITEM_DATE + offset, str("filter_date", "Date"), "icon_clock", MENU_DATE + offset,
                state.dates != null || state.date != DateRange.ANY,
                state.dates == null ? dateLabel(state.date) : FeedCalendar.label(state.dates)));
        if (offer.typeRow()) {
            rows.add(row(ITEM_POST_TYPE + offset, str("filter_post_type", "Post type"), "icon_text_post",
                    MENU_POST_TYPE + offset, state.postType != PostType.ALL, postTypeLabel(state.postType)));
        }
        if (offer.activityRow()) {
            rows.add(row(ITEM_ACTIVITY + offset, str("filter_activity", "Show"), "icon_hide", MENU_ACTIVITY + offset,
                    state.activity != ActivityMode.ALL,
                    state.activity == ActivityMode.ALL && offer.comments ? str("filter_comments_all", "All comments")
                            : activityLabel(state.activity)));
        }
        List<String> names = communities(state);
        SubredditPicker.prepare(names);
        if (offer.flat()) {
            rows.addAll(moreRows(state, offer, offset));
        } else if (!names.isEmpty() && FeedCalendar.available()) {
            rows.add(row(ITEM_SUB + offset, str("filter_community", "Subreddit"), "icon_community", MENU_PICKER,
                    !state.more.communities.isEmpty(), many(state.more.communities,
                            str("filter_everywhere", "All subreddits"), "filter_n_communities", "%d subreddits",
                            SubredditPicker.Kind.COMMUNITY)));
        }
        int more = state.more.moreCount(offer.posts);
        if (!offer.flat()) {
            rows.add(row(ITEM_MORE + offset, str("filter_more", "More filters"), "icon_filter", MENU_MORE + offset,
                    more > 0, more == 0 ? str("filter_more_none", "None")
                            : String.format(java.util.Locale.getDefault(), str("filter_more_on", "%d on"), more)));
        }
        if (!state.isDefault(offer.posts)) {
            rows.add(row(ITEM_RESET + offset, str("filter_reset", "Reset filters"), "icon_undo", null, false, null));
        }
        return rows;
    }

    /** Every community this tab can offer, sorted. */
    static List<String> communities(State state) {
        java.util.Set<String> names = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        names.addAll(state.choices);
        names.addAll(FeedFilter.sorted(state.more.seenCommunities));
        for (String name : FeedFilter.sorted(state.more.communities)) if (!NamePart.is(name)) names.add(name);
        state.choices = new ArrayList<>(names);
        return state.choices;
    }

    /** Author, vote, NSFW, spoilers, minimums and link site: inside More filters, or in a flat Filters sheet. */
    private static ArrayList<Object> moreRows(State state, Offer offer, int offset) {
        FeedFilter more = state.more;
        boolean calendar = FeedCalendar.available();
        ArrayList<Object> rows = new ArrayList<>();
        if (offer.authors && hasPickerChoices(more.seenAuthors, more.authors, calendar)) {
            rows.add(row(ITEM_AUTHOR + offset, str("filter_author", "Author"), "icon_user", MENU_PICKER,
                    !more.authors.isEmpty(), many(more.authors, str("filter_any_author", "Anyone"),
                            "filter_n_authors", "%d authors", SubredditPicker.Kind.AUTHOR)));
        }
        if (offer.saved) {
            rows.add(row(ITEM_VOTE + offset, str("filter_vote", "Your vote"), "icon_upvote", MENU_VOTE + offset,
                    more.vote != FeedFilter.Vote.ANY, voteLabel(more.vote)));
        }
        rows.add(row(ITEM_NSFW + offset, str("filter_nsfw", "NSFW"), "icon_nsfw", MENU_NSFW + offset,
                more.nsfw != FeedFilter.Nsfw.SHOW, nsfwLabel(more.nsfw)));
        rows.add(row(ITEM_SPOILER + offset, str("filter_spoilers", "Spoilers"), "icon_caution",
                MENU_SPOILER + offset, more.hideSpoilers, more.hideSpoilers ? str("filter_hide", "Hide")
                        : str("filter_show", "Show")));
        rows.add(row(ITEM_SCORE + offset, str("filter_upvotes", "Upvotes"), "icon_top", MENU_SCORE + offset,
                more.minScore > 0, atLeast(more.minScore)));
        if (offer.posts) {
            rows.add(row(ITEM_COUNT + offset, str("filter_comment_count", "Comments"), "icon_comment",
                    MENU_COUNT + offset, more.minComments > 0, atLeast(more.minComments)));
            if (hasPickerChoices(more.seenSites, more.sites, calendar)) {
                rows.add(row(ITEM_SITE + offset, str("filter_site", "Link site"), "icon_link", MENU_PICKER,
                        !more.sites.isEmpty(), many(more.sites, str("filter_any_site", "Any site"),
                                "filter_n_sites", "%d sites", SubredditPicker.Kind.SITE)));
            }
        }
        return rows;
    }

    /** Every submenu the rows open: Show, Date, Post type, More filters and the rows inside More filters. */
    static List<Object> filterMenus(int rootId, Object style, State state, Offer offer, int offset) {
        List<Object> menus = new ArrayList<>();
        if (offer.saved && offer.main == null) {
            ArrayList<Object> items = new ArrayList<>();
            items.add(choice(MENU_SHOW + offset + 1, ITEM_SHOW + offset, str("filter_show_posts", "Posts"),
                    !state.savedComments, "icon_text_post"));
            items.add(choice(MENU_SHOW + offset + 2, ITEM_SHOW + offset, str("filter_show_comments", "Comments"),
                    state.savedComments, "icon_comment"));
            menus.add(submenu(MENU_SHOW + offset, "filter_activity", rootId, style, items, 4 + offset));
        }
        if (offer.activityRow()) menus.add(buildActivitySubmenu(rootId, style, state, offset, offer.comments && !offer.posts));
        menus.add(buildDateSubmenu(rootId, style, state, offset));
        if (offer.typeRow()) menus.add(buildPostTypeSubmenu(rootId, style, state, offset));

        FeedFilter more = state.more;
        int parent = offer.flat() ? rootId : MENU_MORE + offset;
        if (!offer.flat()) {
            menus.add(submenu(MENU_MORE + offset, "filter_more", rootId, style, moreRows(state, offer, offset), 5 + offset));
        }
        if (offer.saved) {
            String[] icons = {"icon_all", "icon_upvote", "icon_downvote", "icon_hide"};
            ArrayList<Object> votes = new ArrayList<>();
            for (FeedFilter.Vote choice : FeedFilter.Vote.values()) {
                votes.add(choice(MENU_VOTE + offset + 1 + choice.ordinal(), ITEM_VOTE + offset, voteLabel(choice),
                        more.vote == choice, icons[choice.ordinal()]));
            }
            menus.add(submenu(MENU_VOTE + offset, "filter_vote", parent, style, votes, 10 + offset));
        }

        ArrayList<Object> nsfw = new ArrayList<>();
        for (FeedFilter.Nsfw choice : FeedFilter.Nsfw.values()) {
            nsfw.add(choice(MENU_NSFW + offset + 1 + choice.ordinal(), ITEM_NSFW + offset, nsfwLabel(choice),
                    more.nsfw == choice, choice == FeedFilter.Nsfw.HIDE ? "icon_hide" : choice == FeedFilter.Nsfw.ONLY
                    ? "icon_nsfw" : "icon_all"));
        }
        menus.add(submenu(MENU_NSFW + offset, "filter_nsfw", parent, style, nsfw, 6 + offset));

        ArrayList<Object> spoilers = new ArrayList<>();
        spoilers.add(choice(MENU_SPOILER + offset + 1, ITEM_SPOILER + offset, str("filter_show", "Show"),
                !more.hideSpoilers, "icon_show"));
        spoilers.add(choice(MENU_SPOILER + offset + 2, ITEM_SPOILER + offset, str("filter_hide", "Hide"),
                more.hideSpoilers, "icon_hide"));
        menus.add(submenu(MENU_SPOILER + offset, "filter_spoilers", parent, style, spoilers, 7 + offset));

        ArrayList<Object> scores = new ArrayList<>();
        for (int i = 0; i < FeedFilter.SCORES.length; i++) {
            scores.add(choice(MENU_SCORE + offset + 1 + i, ITEM_SCORE + offset, atLeast(FeedFilter.SCORES[i]),
                    more.minScore == FeedFilter.SCORES[i], "icon_radio_button"));
        }
        menus.add(submenu(MENU_SCORE + offset, "filter_upvotes", parent, style, scores, 8 + offset));
        if (offer.posts) {
            ArrayList<Object> counts = new ArrayList<>();
            for (int i = 0; i < FeedFilter.COUNTS.length; i++) {
                counts.add(choice(MENU_COUNT + offset + 1 + i, ITEM_COUNT + offset, atLeast(FeedFilter.COUNTS[i]),
                        more.minComments == FeedFilter.COUNTS[i], "icon_radio_button"));
            }
            menus.add(submenu(MENU_COUNT + offset, "filter_comment_count", parent, style, counts, 9 + offset));
        }
        return menus;
    }

    static boolean hasPickerChoices(java.util.Set<String> seen, java.util.Set<String> chosen, boolean available) {
        return available && (!seen.isEmpty() || !chosen.isEmpty());
    }

    private static Object submenu(int id, String title, int parent, Object style, ArrayList<Object> items, int group) {
        return newMenu(id, stringId(title, 0), Integer.valueOf(parent), Collections.singletonList(
                newGroup(GROUP_SUBMENU_BASE + group, null, style, items)));
    }

    private static String many(java.util.Set<String> names, String none, String countKey, String countFallback,
                               SubredditPicker.Kind kind) {
        List<String> list = FeedFilter.sorted(names);
        if (list.isEmpty()) return none;
        if (list.size() == 1) return kind.label(list.get(0));
        return NamePart.count(list, countKey, countFallback);
    }

    static String atLeast(int value) {
        if (value <= 0) return str("filter_any", "Any");
        return java.text.NumberFormat.getIntegerInstance().format(value) + "+";
    }

    private static String voteLabel(FeedFilter.Vote choice) {
        switch (choice) {
            case UP: return redditStr("label_sort_upvoted_corestack", "Upvoted");
            case DOWN: return redditStr("label_sort_downvoted_corestack", "Downvoted");
            case NONE: return str("filter_not_voted", "Not voted");
            default: return str("filter_any", "Any");
        }
    }

    private static String nsfwLabel(FeedFilter.Nsfw choice) {
        switch (choice) {
            case HIDE: return str("filter_hide", "Hide");
            case ONLY: return str("filter_nsfw_only", "Only NSFW");
            default: return str("filter_show", "Show");
        }
    }

    static Object flairMenu(ActivityRecovery.Scope scope, int root, Object style, State state,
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
        filters.add(row(ITEM_FLAIR, str("filter_flair", "Post flair"), "icon_tag", MENU_FLAIR, state.flair != null,
                label));
        return newMenu(MENU_FLAIR, stringId("filter_flair", 0), root, Collections.singletonList(
                newGroup(GROUP_SUBMENU_BASE + 3, null, style, items)));
    }

    private static Object buildActivitySubmenu(int rootId, Object listStyle, State state, int offset, boolean comments) {
        ArrayList<Object> items = new ArrayList<>();
        items.add(choice(ACT_ALL + offset, ITEM_ACTIVITY + offset, comments ? str("filter_comments_all", "All comments")
                        : str("filter_activity_all", "All posts"),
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

    private static Object buildPostTypeSubmenu(int rootId, Object listStyle, State state, int offset) {
        ArrayList<Object> items = new ArrayList<>();
        int parent = ITEM_POST_TYPE + offset;
        items.add(choice(TYPE_ALL + offset, parent, str("filter_type_all", "All types"), state.postType == PostType.ALL));
        items.add(choice(TYPE_TEXT + offset, parent, str("filter_type_text", "Text"), state.postType == PostType.TEXT));
        items.add(choice(TYPE_IMAGE + offset, parent, str("filter_type_image", "Image"), state.postType == PostType.IMAGE));
        items.add(choice(TYPE_VIDEO + offset, parent, str("filter_type_video", "Video"), state.postType == PostType.VIDEO));
        items.add(choice(TYPE_GALLERY + offset, parent, str("filter_type_gallery", "Gallery"), state.postType == PostType.GALLERY));
        items.add(choice(TYPE_CROSSPOST + offset, parent, postTypeLabel(PostType.CROSSPOST), state.postType == PostType.CROSSPOST));
        items.add(choice(TYPE_LINK + offset, parent, str("filter_type_link", "Link"), state.postType == PostType.LINK));
        List<Object> groups = Collections.singletonList(newGroup(GROUP_SUBMENU_BASE + 2 + offset, null, listStyle, items));
        return newMenu(MENU_POST_TYPE + offset, stringId("filter_post_type", 0), Integer.valueOf(rootId), groups);
    }
}
