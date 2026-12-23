/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.ads;

import app.morphe.extension.hushthreads.settings.SettingsStatus;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

/**
 * Stands in for the calls the patch writes into {@link FeedAds}. Unpatched they answer nothing, so
 * no item is ever an ad and a filter that runs can't be told from one that doesn't. Here an item is
 * its own post, {@link #AD} is the one post Threads' check calls an ad, an enum constant is its
 * own unit type, a {@link Repost} is the one kind of post that reposts another, an {@link AiPost} is
 * the one kind Threads marks as made with AI, and what a post says is the text it prints as.
 *
 * <p>A test that uses it names this class in its Config's shadows and FeedAds' package in its
 * instrumentedPackages, so Robolectric routes the two calls here.
 */
@Implements(FeedAds.class)
public class ShadowFeedAds {
    public static final Object SUGGESTED = new Object();
    public static final Object KICKSTART = new Object();
    public static final Object BROKEN_SUGGESTED = new Object();
    /** A trending topic card: an item whose unit type has the name Threads gives that kind. */
    public static final Object TRENDING = TrendUnit.TRENDING_TOPICS;

    private enum TrendUnit { TRENDING_TOPICS }

    /** Models independently selected named patches, rather than enabling every rule. */
    @Implements(SettingsStatus.class)
    public static class Status {
        public static boolean ads = true;
        public static boolean suggestions;
        public static boolean liveChats;
        public static boolean reposts;
        public static boolean aiLabeled;
        public static boolean words;
        public static boolean trends;

        @Implementation protected static boolean hideAds() { return ads; }
        @Implementation protected static boolean hideSuggestedUsers() { return suggestions; }
        @Implementation protected static boolean hideLiveChats() { return liveChats; }
        @Implementation protected static boolean hideReposts() { return reposts; }
        @Implementation protected static boolean hideAiLabeledPosts() { return aiLabeled; }
        @Implementation protected static boolean filterFeedPosts() { return words; }
        @Implementation protected static boolean hideTrends() { return trends; }
    }

    /** A post whose text read throws. */
    public static final Object BROKEN_TEXT = new Object() {
        @Override
        public String toString() {
            return "post the text read throws on";
        }
    };

    /**
     * A repost: the post of the account [by] that carries the post it reposts. A null [by] is an
     * author whose username can't be read.
     */
    public static final class Repost {
        private final String by;
        private final Object original;

        public Repost(String by) {
            this(by, "the reposted post");
        }

        public Repost(String by, Object original) {
            this.by = by;
            this.original = original;
        }

        @Override
        public String toString() {
            return "repost by " + by;
        }
    }

    /**
     * A post with an AI label of [label], null when the server sent none or says not to show it, and
     * found to be made with AI by [method], null when it wasn't.
     */
    public static final class AiPost {
        private final String label;
        private final String method;

        public AiPost(String label, String method) {
            this.label = label;
            this.method = method;
        }

        @Override
        public String toString() {
            return "AI post " + label + " by " + method;
        }
    }

    /** A post whose AI label read throws. */
    public static final Object BROKEN_LABEL = new Object() {
        @Override
        public String toString() {
            return "post the label read throws on";
        }
    };

    /** A post that quotes another. It holds a quoted post, not a reposted one, so the read finds none. */
    public static final Object QUOTE = new Object() {
        @Override
        public String toString() {
            return "quote";
        }
    };

    /** A post whose repost read throws. */
    public static final Object BROKEN_REPOST = new Object() {
        @Override
        public String toString() {
            return "post the repost read throws on";
        }
    };
    /** A sponsored post. */
    public static final Object AD = new Object() {
        @Override
        public String toString() {
            return "sponsored post";
        }
    };

    /** A post Threads' own check throws on. */
    public static final Object BROKEN = new Object() {
        @Override
        public String toString() {
            return "post the check throws on";
        }
    };

    @Implementation
    protected static Object itemMedia(Object item) {
        return item;
    }

    @Implementation
    protected static Object itemUnitType(Object item) {
        return item instanceof Enum ? item : null;
    }

    @Implementation
    protected static boolean isAd(Object media) {
        if (media == BROKEN) throw new IllegalStateException("the check broke on this post");
        return media == AD;
    }

    @Implementation
    protected static boolean isSuggestedUserItem(Object item) {
        if (item == BROKEN_SUGGESTED) throw new IllegalStateException("the card check broke");
        return item == SUGGESTED || item == KICKSTART;
    }

    @Implementation
    protected static Object repostedPost(Object media) {
        if (media == BROKEN_REPOST) throw new IllegalStateException("the repost read broke");
        return media instanceof Repost ? ((Repost) media).original : null;
    }

    @Implementation
    protected static String aiLabelText(Object media) {
        if (media == BROKEN_LABEL) throw new IllegalStateException("the label read broke");
        return media instanceof AiPost ? ((AiPost) media).label : null;
    }

    @Implementation
    protected static String aiDetectionMethod(Object media) {
        return media instanceof AiPost ? ((AiPost) media).method : null;
    }

    @Implementation
    protected static String postAuthor(Object media) {
        return media instanceof Repost ? ((Repost) media).by : null;
    }

    /** What a post says is the name it prints as: a String's own text, "sponsored post" for {@link #AD}. */
    @Implementation
    protected static String postText(Object media) {
        if (media == BROKEN_TEXT) throw new IllegalStateException("the text read broke");
        return String.valueOf(media);
    }
}
