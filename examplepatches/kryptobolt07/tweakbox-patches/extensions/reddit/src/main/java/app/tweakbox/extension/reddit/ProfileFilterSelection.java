package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ActivityFilters.*;

/** Applies one menu choice to the supplied feed state without triggering a reload. */
final class ProfileFilterSelection {
    private ProfileFilterSelection() {}

    static boolean select(int itemId, State state) {
        if (itemId > MENU_FLAIR && itemId <= MENU_FLAIR + 1 + state.flairIds.size()) {
            int index = itemId - MENU_FLAIR - 2;
            state.flair = index < 0 ? null : state.flairIds.get(index);
            return true;
        }
        if (itemId >= DATE_ANY && itemId <= DATE_YEAR) state.dates = null;
        FeedFilter more = state.more;
        if (itemId > MENU_NSFW && itemId <= MENU_NSFW + FeedFilter.Nsfw.values().length) {
            more.nsfw = FeedFilter.Nsfw.values()[itemId - MENU_NSFW - 1];
            return true;
        }
        if (itemId > MENU_VOTE && itemId <= MENU_VOTE + FeedFilter.Vote.values().length) {
            more.vote = FeedFilter.Vote.values()[itemId - MENU_VOTE - 1];
            return true;
        }
        if (itemId == MENU_SPOILER + 1 || itemId == MENU_SPOILER + 2) {
            more.hideSpoilers = itemId == MENU_SPOILER + 2;
            return true;
        }
        if (itemId > MENU_SCORE && itemId <= MENU_SCORE + FeedFilter.SCORES.length) {
            more.minScore = FeedFilter.SCORES[itemId - MENU_SCORE - 1];
            return true;
        }
        if (itemId > MENU_COUNT && itemId <= MENU_COUNT + FeedFilter.COUNTS.length) {
            more.minComments = FeedFilter.COUNTS[itemId - MENU_COUNT - 1];
            return true;
        }
        if (itemId == MENU_SHOW + 1 || itemId == MENU_SHOW + 2) {
            state.savedComments = itemId == MENU_SHOW + 2;
            if (state.savedComments) {
                state.postType = PostType.ALL;
                state.more.minComments = 0;
                state.more.sites.clear();
            }
            return true;
        }
        if (ProfileSort.selectSort(itemId, state)) return true;
        switch (itemId) {
            case ITEM_SORT_OLDEST:
                state.oldestFirst = !state.oldestFirst;
                return true;
            case ITEM_RESET:
                state.flair = null;
                state.dates = null;
                state.more.reset();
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
}
