package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ActivityFilters.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Builds the tab sheets and the corresponding selected header choices. */
final class ProfileTabMenus {
    private static final int GROUP_SINGLE = 0x7f9000ef;

    private ProfileTabMenus() {}

    /** Builds the whole menu model for one header button's sheet: the tab's own choices, or its filters. */
    static List<Object> tabMenus(TabSheet sheet, int rootId, int titleRes, Object style, boolean filters) {
        State state = getOrCreate(sheet.key);
        Offer offer = sheet.offer.forPage(state.savedComments);
        List<Object> menus = new ArrayList<>();
        if (filters) {
            menus.add(newMenu(rootId, stringId("filter_button", titleRes), null, Collections.singletonList(
                    newGroup(GROUP_FILTERS, null, style,
                            ProfileFilterRows.filterRows(state, offer, 0, sheet.viewMode)))));
            menus.addAll(ProfileFilterRows.filterMenus(rootId, style, state, offer, 0));
            return menus;
        }
        if (offer.single) return singleMenus(sheet, state, offer, rootId, titleRes, style);
        if (offer.main == Main.SORT) return ProfileSort.sortMenus(state, rootId, titleRes, style);
        menus.add(newMenu(rootId, stringId(offer.main == Main.TYPE ? "filter_post_type" : "filter_activity", titleRes),
                null, Collections.singletonList(newGroup(GROUP_FILTERS, null, style, choiceRows(sheet, state, offer)))));
        return menus;
    }

    /** Everything of one tab in one sheet, grouped as Reddit's own on Posts: what it shows, then its filters. */
    private static List<Object> singleMenus(TabSheet sheet, State state, Offer offer, int rootId, int titleRes,
                                            Object style) {
        List<Object> groups = new ArrayList<>(), menus = new ArrayList<>();
        boolean sort = offer.main == Main.SORT;
        if (sort) menus.addAll(ProfileSort.sortMenus(state, rootId, titleRes, style));
        // Hidden, Upvoted and Downvoted have only a post type, which is one of the filter rows here.
        if (offer.main != Main.TYPE) {
            groups.add(newGroup(GROUP_FILTERS, sort ? str("filter_sort", "Sort by") : str("filter_activity", "Show"),
                    style, sort ? firstGroupItems(menus.remove(0)) : choiceRows(sheet, state, offer)));
        }
        groups.add(newGroup(groups.isEmpty() ? GROUP_FILTERS : GROUP_SINGLE, str("filter_group_title", "Filter"), style,
                ProfileFilterRows.filterRows(state, offer, 0, sheet.viewMode)));
        menus.add(0, newMenu(rootId, titleRes, null, groups));
        menus.addAll(ProfileFilterRows.filterMenus(rootId, style, state, offer, 0));
        return menus;
    }

    /** The tab's own choices, with the one on now marked. */
    private static ArrayList<Object> choiceRows(TabSheet sheet, State state, Offer offer) {
        ArrayList<Object> items = new ArrayList<>();
        int current = mainIndex(sheet, state);
        List<MainChoice> choices = mainChoices(offer);
        for (int i = 0; i < choices.size(); i++) {
            MainChoice choice = choices.get(i);
            items.add(row(choice.id, choice.label, choice.icon, null, i == current, null));
        }
        return items;
    }

    /** One choice of a header's first button. */
    static final class MainChoice {
        final int id;
        final String label, icon;

        MainChoice(int id, String label, String icon) {
            this.id = id;
            this.label = label;
            this.icon = icon;
        }
    }

    static List<MainChoice> mainChoices(Offer offer) {
        List<MainChoice> out = new ArrayList<>();
        switch (offer.main) {
            case SAVED:
                out.add(new MainChoice(MENU_SHOW + 1, str("filter_show_posts", "Posts"), "icon_text_post"));
                out.add(new MainChoice(MENU_SHOW + 2, str("filter_show_comments", "Comments"), "icon_comment"));
                break;
            case HISTORY:
                for (SortOption option : HISTORY_SORTS) {
                    out.add(new MainChoice(option.id, redditStr(option.labelKey, option.fallback), option.icon));
                }
                break;
            case TYPE:
                for (PostType type : TYPE_ORDER) {
                    int id = typeId(type);
                    out.add(new MainChoice(id, postTypeLabel(type), choiceIcon(id, ITEM_POST_TYPE)));
                }
                break;
            default:
        }
        return out;
    }

    /** The position of the choice that is on now. */
    static int mainIndex(TabSheet sheet, State state) {
        switch (sheet.offer.main) {
            case SAVED: return state.savedComments ? 1 : 0;
            case HISTORY:
                for (int i = 0; i < HISTORY_SORTS.length; i++) {
                    if (HISTORY_SORTS[i].name.equalsIgnoreCase(sheet.currentSort)) return i;
                }
                return 0;
            case TYPE: return java.util.Arrays.asList(TYPE_ORDER).indexOf(state.postType);
            default: return 0;
        }
    }

    private static final PostType[] TYPE_ORDER = {PostType.ALL, PostType.TEXT, PostType.IMAGE, PostType.VIDEO,
            PostType.GALLERY, PostType.CROSSPOST, PostType.LINK};

    private static int typeId(PostType type) {
        switch (type) {
            case TEXT: return TYPE_TEXT;
            case IMAGE: return TYPE_IMAGE;
            case VIDEO: return TYPE_VIDEO;
            case GALLERY: return TYPE_GALLERY;
            case LINK: return TYPE_LINK;
            case CROSSPOST: return TYPE_CROSSPOST;
            default: return TYPE_ALL;
        }
    }
}
