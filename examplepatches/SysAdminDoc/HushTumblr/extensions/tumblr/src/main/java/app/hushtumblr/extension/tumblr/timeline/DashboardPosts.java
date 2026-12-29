/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import android.os.Bundle;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.rootmute.HushFeedTimeline;
import app.hushtumblr.extension.tumblr.rootmute.RootPostMenu;
import app.hushtumblr.extension.tumblr.rootmute.RootPostMutes;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Hide liked posts, Hide your own reblogs, Hide reblogs of your posts and Hide followed blogs in
 * For you, which take posts out of the dashboard and nowhere else. Tumblr reads a dashboard page,
 * a post you open, a review queue and a Blaze list from the same response, so parsing can't tell
 * them apart. Instead the wrapper
 * each card keeps its post in takes a {@link PostNote} of the post as it's built, and the dashboard
 * page hook asks {@link #page} once it knows the screen is the dashboard.
 *
 * <p>A liked post is one Tumblr sent already liked by the signed-in account ({@link HushLikedPost}).
 * The flag is read as the card is built, so a post liked while it's on screen stays until a later
 * page brings it again. A reblog of yours is one Tumblr says you can edit ({@link HushPaidPost}).
 *
 * <p>A reblog of your post is someone else's post ({@link PostRules#isOwn} false) whose reblogged
 * from or root blog ({@link HushReblogSource}) is one of the signed-in account's blogs
 * ({@link HushAccountBlogs}). The note holds both names, since the wrapper has no way back to the
 * post. They're compared when the page comes, since the account's blogs are
 * only known once Tumblr has a fresh user/info response, and a page that comes before keeps
 * every post.
 *
 * <p>A followed blog's post is one Tumblr sent with {@code followed} set ({@link HushPaidPost}),
 * the flag its Follow button starts from. Hide followed blogs in For you takes those out of the
 * For you tab alone, which {@link #onForYou} tells from the tab's own arguments. Following, Your
 * tags and every other tab keep them. A blog followed while its post is on screen stays until a
 * later page brings it again.
 *
 * <p>Hide community posts and Hide posts from communities you haven't joined (in Hide suggested
 * communities' family), and Text posts only from blogs you follow and Hide text posts in
 * communities (in Hide text posts' family), act here too. A community's own page and the
 * Communities tab load the same responses as the dashboard, and someone who opens a community
 * wants its posts. The two community post switches also reach the feeds a community post only
 * passes through, Explore, a tag's page and a search's results ({@link #onFeed}), where every
 * other switch here leaves the page alone. A community post is one Tumblr sent with a community ({@link HushCommunityPost}),
 * joined when that community says the account is a member ({@link HushCommunityInfo}), the flag
 * Tumblr's own header reads to offer Join. A text post is what Hide text posts calls one
 * ({@link PostRules#kindOf}).
 *
 * <p>Hide asks takes answered asks off the dashboard too, a reblog of one included: a post whose own
 * layout, or a trail entry's, has Tumblr's ask part ({@link HushLayout}). A blog's page, a tag's
 * page, search and an inbox keep them.
 */
public final class DashboardPosts {
    private DashboardPosts() {}

    /** Tumblr sent the post already liked. */
    static final int LIKED = 1;
    /** The post is a reblog you made. */
    static final int OWN_REBLOG = 2;
    /** Tumblr sent the post as one from a blog the signed-in account follows. */
    static final int FOLLOWED = 4;
    /** The post was shared to a community. */
    static final int COMMUNITY = 8;
    /** The post was shared to a community the signed-in account is a member of. */
    static final int JOINED = 16;
    /** The post has neither pictures nor video, its reblog trail included. */
    static final int TEXT = 32;
    /** The post was made on a blog of yours, a reblog or not. */
    static final int OWN = 64;
    /** The post is a reblog whose blogger added something of their own besides tags. */
    static final int ADDED = 128;
    /** The post, or an entry of its reblog trail, is an answered ask. */
    static final int ASK = 256;

    /** The class of an ask's layout part, a name Tumblr keeps for Moshi. */
    static final String ASK_LAYOUT = "com.tumblr.rumblr.model.post.blocks.BlockAskLayout";

    /**
     * The arguments Tumblr's dashboard host gives each tab it builds from the server's tab list:
     * the tab's logging id and the address its pages load from. For you is {@code stuff_for_you},
     * loading {@code /v2/tabs/for_you}, in the list Tumblr 47.3.0.110 gets from {@code /v2/tabs}.
     */
    static final String TAB_ID = "tab_logging_id";
    static final String TAB_URI = "tab_timeline_uri";
    static final String FOR_YOU_ID = "stuff_for_you";
    static final String FOR_YOU_URI = "/tabs/for_you";

    /**
     * Injected into the card wrapper's constructor: the note the wrapper keeps of [post], taken
     * whatever the switches say so one turned on later applies to the next page. Never throws, and
     * never null.
     */
    public static PostNote note(@Nullable Object post) {
        int facts = facts(post);
        String id = null, root = null, fromBlog = null, rootBlog = null, parent = null;
        try {
            if (post instanceof HushPostIds) {
                HushPostIds ids = (HushPostIds) post;
                id = known(ids.hushPostId());
                root = known(ids.hushReblogRootId());
                parent = known(ids.hushReblogParentId());
                // Only a post that names no parent either is an original. A reblog Tumblr sent without its root goes back to nobody knows what.
                if (root == null && parent == null) root = id;
            }
            if (post instanceof HushReblogSource) {
                HushReblogSource source = (HushReblogSource) post;
                fromBlog = source.hushRebloggedFromName();
                rootBlog = source.hushRebloggedRootName();
            }
        } catch (Throwable unreadable) {
            id = root = fromBlog = rootBlog = parent = null;
        }
        return facts == 0 && id == null && fromBlog == null && rootBlog == null ? PostNote.NONE
                : new PostNote(facts, id, root, fromBlog, rootBlog, parent);
    }

    @Nullable
    private static String known(@Nullable String id) {
        return id == null || id.isEmpty() ? null : id;
    }

    /**
     * What [post] is, as {@link #LIKED}, {@link #OWN_REBLOG}, {@link #FOLLOWED}, {@link #COMMUNITY},
     * {@link #JOINED}, {@link #TEXT}, {@link #OWN}, {@link #ADDED} and {@link #ASK} bits. Anything that isn't a post,
     * or can't be read, is none of them. Never throws.
     */
    static int facts(@Nullable Object post) {
        try {
            int facts = PostRules.isLiked(post) ? LIKED : 0;
            HushPost value = PostRules.postOf(post);
            List<?> trail = value == null ? null : value.hushTrail();
            boolean own = PostRules.isOwn(post);
            if (own) facts |= OWN;
            if (value != null && PostRules.isReblog(value, trail)) {
                if (own) facts |= OWN_REBLOG;
                List<?> added = value.hushContent();
                if (added != null && !added.isEmpty()) facts |= ADDED;
            }
            if (post instanceof HushPaidPost && ((HushPaidPost) post).hushFollowed()) facts |= FOLLOWED;
            if (PostRules.isCommunityPost(post)) facts |= COMMUNITY;
            if (PostRules.isJoinedCommunityPost(post)) facts |= JOINED;
            if (value != null && PostRules.kindOf(value, trail) == PostRules.Kind.TEXT) facts |= TEXT;
            if (isAsk(value, trail)) facts |= ASK;
            return facts;
        } catch (Throwable unreadable) {
            return 0;
        }
    }

    /**
     * Whether [post] or an entry of its [trail] is laid out as an answered ask. Tumblr marks one with
     * an ask layout part naming the blocks the question takes, on the post itself or, once reblogged,
     * on the trail entry that holds the ask.
     */
    static boolean isAsk(@Nullable Object post, @Nullable List<?> trail) {
        if (laidOutAsAsk(post)) return true;
        if (trail != null) for (Object entry : trail) if (laidOutAsAsk(entry)) return true;
        return false;
    }

    private static boolean laidOutAsAsk(@Nullable Object model) {
        if (!(model instanceof HushLayout)) return false;
        List<?> layout = ((HushLayout) model).hushLayout();
        if (layout == null) return false;
        for (Object part : layout) if (part != null && ASK_LAYOUT.equals(part.getClass().getName())) return true;
        return false;
    }

    /**
     * [items], a page for [fragment], without the posts these nine switches take out when the
     * screen is the dashboard, or the community posts the two community switches take out when it's
     * one of the feeds {@link #onFeed} names. Any other screen, or a page they leave whole, gets
     * [items] itself back. Never throws.
     */
    public static List<?> page(@Nullable Object fragment, @Nullable List<?> items) {
        // Tumblr can hand a page over while it starts, before HushTumblr may read a switch.
        if (!Utils.settingsReady()) return items;
        String family = FamilyNames.HIDE_LIKED_POSTS;
        try {
            boolean liked = PostRules.on(PatchFamily.Capability.LIKED_POSTS, FamilyNames.HIDE_LIKED_POSTS,
                    Settings.HIDE_LIKED_POSTS);
            boolean own = PostRules.on(PatchFamily.Capability.OWN_REBLOG_POSTS, FamilyNames.HIDE_OWN_REBLOGS,
                    Settings.HIDE_OWN_REBLOGS);
            boolean ownPosts = PostRules.on(PatchFamily.Capability.OWN_REBLOG_POSTS, FamilyNames.HIDE_OWN_REBLOGS,
                    Settings.HIDE_OWN_POSTS);
            boolean yours = PostRules.on(PatchFamily.Capability.REBLOGS_OF_YOURS, FamilyNames.HIDE_REBLOGS_OF_YOURS,
                    Settings.HIDE_REBLOGS_OF_YOURS);
            boolean followed = PostRules.on(PatchFamily.Capability.FOLLOWED_IN_FOR_YOU, FamilyNames.HIDE_FOLLOWED_IN_FOR_YOU,
                    Settings.HIDE_FOLLOWED_IN_FOR_YOU);
            boolean communities = PostRules.on(PatchFamily.Capability.SUGGESTED_COMMUNITY_CARDS,
                    FamilyNames.HIDE_SUGGESTED_COMMUNITIES, Settings.HIDE_COMMUNITY_POSTS);
            boolean unjoined = PostRules.on(PatchFamily.Capability.SUGGESTED_COMMUNITY_CARDS,
                    FamilyNames.HIDE_SUGGESTED_COMMUNITIES, Settings.HIDE_UNJOINED_COMMUNITY_POSTS);
            boolean onlyFollowed = PostRules.on(PatchFamily.Capability.TEXT_POSTS, FamilyNames.HIDE_TEXT_POSTS,
                    Settings.TEXT_POSTS_ONLY_FOLLOWED);
            boolean communityText = PostRules.on(PatchFamily.Capability.TEXT_POSTS, FamilyNames.HIDE_TEXT_POSTS,
                    Settings.HIDE_COMMUNITY_TEXT_POSTS);
            boolean asks = PostRules.on(PatchFamily.Capability.ASK_POSTS, FamilyNames.HIDE_ASKS, Settings.HIDE_ASKS);
            boolean community = communities || unjoined, text = onlyFollowed || communityText;
            if (!liked) family = (own || ownPosts) ? FamilyNames.HIDE_OWN_REBLOGS : yours ? FamilyNames.HIDE_REBLOGS_OF_YOURS
                    : followed ? FamilyNames.HIDE_FOLLOWED_IN_FOR_YOU : community ? FamilyNames.HIDE_SUGGESTED_COMMUNITIES
                    : text ? FamilyNames.HIDE_TEXT_POSTS : FamilyNames.HIDE_ASKS;
            if (!liked && !own && !ownPosts && !yours && !followed && !community && !text && !asks
                    || items == null || items.isEmpty()) return items;
            if (!RootPostMutes.onDashboard(fragment)) {
                // Explore, a tag's page and a search's results lose community posts, and keep everything else.
                if (!community || !onFeed(fragment)) return items;
                liked = own = ownPosts = yours = followed = text = asks = false;
                family = FamilyNames.HIDE_SUGGESTED_COMMUNITIES;
            }
            // Asked once the screen is known to be the dashboard, and only of the switch that needs it.
            followed = followed && onForYou(fragment);
            Set<String> blogs = yours ? accountBlogs() : Collections.emptySet();
            if (!liked && !own && !ownPosts && !followed && blogs.isEmpty() && !community && !text && !asks) return items;
            List<Object> kept = new ArrayList<>(items.size());
            int likedOut = 0, ownOut = 0, yoursOut = 0, followedOut = 0, communityOut = 0, textOut = 0, asksOut = 0;
            for (Object item : items) {
                PostNote note = noteOf(item);
                int facts = note.facts;
                if (liked && (facts & LIKED) != 0) likedOut++;
                else if (ownPosts && (facts & OWN) != 0 || own && (facts & OWN_REBLOG) != 0) ownOut++;
                else if (!blogs.isEmpty() && reblogOfYours(note, blogs)) yoursOut++;
                else if (followed && (facts & FOLLOWED) != 0) followedOut++;
                else if (community && dropsCommunityPost(facts, communities)) communityOut++;
                else if (text && dropsTextPost(facts, onlyFollowed, communityText)) textOut++;
                else if (asks && (facts & ASK) != 0) asksOut++;
                else kept.add(item);
            }
            if (kept.size() == items.size()) return items;
            for (int i = 0; i < likedOut; i++) HookStatus.counted(FamilyNames.HIDE_LIKED_POSTS, "post removed");
            for (int i = 0; i < ownOut; i++) HookStatus.counted(FamilyNames.HIDE_OWN_REBLOGS, "post removed");
            for (int i = 0; i < yoursOut; i++) HookStatus.counted(FamilyNames.HIDE_REBLOGS_OF_YOURS, "post removed");
            for (int i = 0; i < followedOut; i++) HookStatus.counted(FamilyNames.HIDE_FOLLOWED_IN_FOR_YOU, "post removed");
            for (int i = 0; i < communityOut; i++) HookStatus.counted(FamilyNames.HIDE_SUGGESTED_COMMUNITIES, "community post removed");
            for (int i = 0; i < textOut; i++) HookStatus.counted(FamilyNames.HIDE_TEXT_POSTS, "dashboard text post removed");
            for (int i = 0; i < asksOut; i++) HookStatus.counted(FamilyNames.HIDE_ASKS, "ask removed");
            // Tumblr takes an empty page for the end of the feed, so the fragment is told to go on.
            if (kept.isEmpty()) TimelinePaging.emptied(likedOut > 0 ? FamilyNames.HIDE_LIKED_POSTS
                    : ownOut > 0 ? FamilyNames.HIDE_OWN_REBLOGS : yoursOut > 0 ? FamilyNames.HIDE_REBLOGS_OF_YOURS
                    : followedOut > 0 ? FamilyNames.HIDE_FOLLOWED_IN_FOR_YOU
                    : communityOut > 0 ? FamilyNames.HIDE_SUGGESTED_COMMUNITIES
                    : textOut > 0 ? FamilyNames.HIDE_TEXT_POSTS : FamilyNames.HIDE_ASKS);
            return kept;
        } catch (Throwable failure) {
            HookStatus.threw(family, "dashboard page", failure);
            return items;
        }
    }

    /**
     * Whether a post with [facts] leaves the dashboard for a community switch: any community post
     * while Hide community posts ([all]) is on, otherwise one from a community the account hasn't
     * joined, Hide posts from communities you haven't joined being the other switch.
     */
    static boolean dropsCommunityPost(int facts, boolean all) {
        return (facts & COMMUNITY) != 0 && (all || (facts & JOINED) == 0);
    }

    /**
     * Whether a text post with [facts] leaves the dashboard: Hide text posts in communities
     * ([inCommunities]) takes those shared to a community, and Text posts only from blogs you
     * follow ([onlyFollowed]) those that aren't from a blog the account follows, a blog of its own
     * or a community it joined. Posts with pictures or video always stay.
     */
    static boolean dropsTextPost(int facts, boolean onlyFollowed, boolean inCommunities) {
        if ((facts & TEXT) == 0) return false;
        boolean community = (facts & COMMUNITY) != 0;
        if (inCommunities && community) return true;
        return onlyFollowed && (facts & (FOLLOWED | OWN)) == 0 && !(community && (facts & JOINED) != 0);
    }

    /**
     * Whether [fragment] is a feed a community post only passes through, asked each time like the
     * dashboard: Explore's tabs, Explore's own timeline, a tag's page or a search's results
     * ({@link HushFeedTimeline}).
     */
    static boolean onFeed(@Nullable Object fragment) {
        return fragment instanceof HushFeedTimeline && ((HushFeedTimeline) fragment).hushFeed();
    }

    /**
     * Whether [fragment], a dashboard tab, is For you: its arguments name the tab by
     * {@link #FOR_YOU_ID} or load it from {@link #FOR_YOU_URI}. Tumblr's fragments are AndroidX
     * ones, which this code can't name, so the arguments are asked for by the method's kept name.
     * The Following tab is another class with no such arguments, and a tab that can't be read
     * isn't For you.
     */
    static boolean onForYou(@Nullable Object fragment) {
        if (fragment == null) return false;
        try {
            Object arguments = fragment.getClass().getMethod("getArguments").invoke(fragment);
            if (!(arguments instanceof Bundle)) return false;
            Bundle tab = (Bundle) arguments;
            String uri = tab.getString(TAB_URI);
            return FOR_YOU_ID.equals(tab.getString(TAB_ID)) || uri != null && uri.contains(FOR_YOU_URI);
        } catch (ReflectiveOperationException | RuntimeException unreadable) {
            return false;
        }
    }

    /**
     * The names of the signed-in account's blogs, lowercased, from the account Tumblr built out of
     * its last fresh user/info response. Empty while there's none, so every post is kept.
     */
    static Set<String> accountBlogs() {
        RootPostMutes.AccountSnapshot account = RootPostMutes.accountSnapshot();
        if (account == null || !(account.nativeAccount instanceof HushAccountBlogs)) return Collections.emptySet();
        List<?> blogs = ((HushAccountBlogs) account.nativeAccount).hushAccountBlogs();
        if (blogs == null || blogs.isEmpty()) return Collections.emptySet();
        Set<String> names = new HashSet<>();
        for (Object blog : blogs) {
            String name = blog instanceof HushAccountBlog ? ((HushAccountBlog) blog).hushAccountBlogName() : null;
            if (name != null && !name.isEmpty()) names.add(name.toLowerCase(Locale.ROOT));
        }
        return names;
    }

    /**
     * Whether the post [note] was taken from is someone else's reblog of a post from one of
     * [blogs]: reblogged straight from one of them, or first made by one. A post of yours never is.
     */
    private static boolean reblogOfYours(PostNote note, Set<String> blogs) {
        return !note.is(OWN) && (named(note.fromBlog, blogs) || named(note.rootBlog, blogs));
    }

    private static boolean named(@Nullable String blog, Set<String> blogs) {
        return blog != null && blogs.contains(blog.toLowerCase(Locale.ROOT));
    }

    /** What [item] noted of its post: a card's wrapper says, and a model is read as it is. */
    static PostNote noteOf(@Nullable Object item) {
        Object payload = item instanceof HushPostFacts || item instanceof HushLikedPost || item instanceof HushPaidPost
                || item instanceof HushReblogSource ? item : RootPostMenu.cardPayload(item);
        if (!(payload instanceof HushPostFacts)) return note(payload);
        PostNote note = ((HushPostFacts) payload).hushPostFacts();
        return note == null ? PostNote.NONE : note;
    }
}
