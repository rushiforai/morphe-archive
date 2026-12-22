package app.tweakbox.extension.reddit;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * Per-account History tab filtering directly on {@code HistoryFeedPagingDataSource} {@code Link} items
 * (without modifying global {@code PostsByIds}), plus the sheets behind History's header buttons.
 */
public final class HistoryFilters {
    private static final long MILLIS_THRESHOLD = 10_000_000_000L;

    private HistoryFilters() {}

    /** Normalized facts read from a single Reddit {@code Link} domain model object. */
    static final class LinkFacts {
        final String community;
        final String author;
        final String domain;
        final boolean self;
        final Boolean nsfw;
        final Boolean spoiler;
        final long score;
        final long comments;
        final long createdUtc;
        final boolean video;
        final boolean gallery;
        final boolean crosspost;
        final String postHint;

        LinkFacts(
                String community,
                String author,
                String domain,
                boolean self,
                Boolean nsfw,
                Boolean spoiler,
                long score,
                long comments,
                long createdUtc,
                boolean video,
                boolean gallery,
                boolean crosspost,
                String postHint
        ) {
            this.community = community == null ? "" : community;
            this.author = author == null ? "" : author;
            this.domain = domain == null ? "" : domain;
            this.self = self || isSelfDomain(domain);
            this.nsfw = nsfw;
            this.spoiler = spoiler;
            this.score = score;
            this.comments = comments;
            this.createdUtc = createdUtc;
            this.video = video;
            this.gallery = gallery;
            this.crosspost = crosspost;
            this.postHint = postHint == null ? "" : postHint;
        }

        static LinkFacts fromArray(Object[] raw) {
            if (raw == null || raw.length < 13) return null;
            if (raw.length > 13) AuthorIcons.wantCommunity(str(raw[13]), str(raw[0]));
            return new LinkFacts(
                    str(raw[0]),
                    str(raw[1]),
                    str(raw[2]),
                    bool(raw[3]),
                    nullableBool(raw[4]),
                    nullableBool(raw[5]),
                    raw[6] instanceof Number ? ((Number) raw[6]).longValue() : -1L,
                    raw[7] instanceof Number ? ((Number) raw[7]).longValue() : -1L,
                    raw[8] instanceof Number ? ((Number) raw[8]).longValue() : 0L,
                    bool(raw[9]),
                    bool(raw[10]),
                    bool(raw[11]),
                    str(raw[12])
            );
        }

        FeedFilter.Row toRow() {
            String site = self ? "" : domain;
            return new FeedFilter.Row(community, author, site, nsfw, spoiler, score, comments, self);
        }

        ActivityFilters.PostType postType() {
            if (crosspost) return ActivityFilters.PostType.CROSSPOST;
            if (gallery) return ActivityFilters.PostType.GALLERY;
            String hint = postHint.trim().toLowerCase(Locale.ROOT);
            if (video || "hosted:video".equals(hint) || "rich:video".equals(hint)) {
                return ActivityFilters.PostType.VIDEO;
            }
            String site = FeedFilter.site(domain);
            if ("image".equals(hint) || isImageHost(site)) {
                return ActivityFilters.PostType.IMAGE;
            }
            if (self) return ActivityFilters.PostType.TEXT;
            if (!site.isEmpty()) return ActivityFilters.PostType.LINK;
            return ActivityFilters.PostType.TEXT;
        }

        private static boolean isSelfDomain(String domain) {
            return domain != null && domain.trim().toLowerCase(Locale.ROOT).startsWith("self.");
        }

        private static boolean isImageHost(String site) {
            return "i.redd.it".equals(site) || "i.imgur.com".equals(site) || "preview.redd.it".equals(site);
        }

        private static String str(Object value) {
            return value instanceof String ? (String) value : "";
        }

        private static boolean bool(Object value) {
            return value instanceof Boolean && (Boolean) value;
        }

        private static Boolean nullableBool(Object value) {
            return value instanceof Boolean ? (Boolean) value : null;
        }
    }

    static long epochSeconds(long raw) {
        if (raw <= 0L) return 0L;
        return raw > MILLIS_THRESHOLD ? raw / 1000L : raw;
    }

    /** Records picker choices from {@code facts} and reports whether the item passes {@code state}. */
    static boolean matches(ActivityFilters.State state, LinkFacts facts) {
        if (state == null || facts == null) return true;
        FeedFilter.Row row = facts.toRow();
        state.more.see(row);
        if (!state.filtersItems(true)) return true;
        if (!state.more.matches(row, false)) return false;
        long time = epochSeconds(facts.createdUtc);
        if (!FeedCalendar.matches(state.dates, time)) return false;
        long cutoff = state.minTimestamp(Instant.now().getEpochSecond());
        if (cutoff > 0L && time > 0L && time < cutoff) return false;
        return state.postType == ActivityFilters.PostType.ALL || facts.postType() == state.postType;
    }

    /** Called from {@code HistoryFeedPagingDataSource} right after {@code Listing.getChildren()}. */
    public static List<Object> filterLinks(Object dataSource, List<Object> links) {
        try {
            return filterLinks(
                    dataSource,
                    links,
                    FilterPills.enabled(),
                    PersonalLists.owner(),
                    link -> LinkFacts.fromArray(readLink(link))
            );
        } catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "History link filtering unavailable", failed);
            return links;
        }
    }

    static List<Object> filterLinks(
            Object dataSource,
            List<Object> links,
            boolean enabled,
            String owner,
            Function<Object, LinkFacts> reader
    ) {
        if (links == null || links.isEmpty() || !enabled || owner == null
                || OwnProfileLists.isPinnedDataSource(dataSource)) {
            return links;
        }
        ActivityFilters.State state = ActivityFilters.tabState(FilterPills.key(owner, PersonalLists.HISTORY));
        ArrayList<Object> kept = new ArrayList<>(links.size());
        for (Object link : links) {
            if (link == null) continue;
            if (matches(state, reader.apply(link))) kept.add(link);
        }
        return state.filtersItems(true) ? kept : links;
    }

    /**
     * Answers a tap on one of History's buttons: Reddit's own Recent, Upvoted, Downvoted and Hidden choices, the
     * community picker, or the filters. Returns {@code false} to leave the tap to Reddit's sort dialog.
     */
    public static boolean openSheet(Object sortFlow, String currentSortName, Object eventSink) {
        try {
            String owner = PersonalLists.owner();
            if (!FilterPills.enabled() || !FeedCalendar.available() || owner == null) return false;
            String sort = currentSortName == null ? "RECENT" : currentSortName.toUpperCase(Locale.ROOT);
            FilterPills.answer(FilterPills.historySheet(owner, sort, () -> FilterPills.refreshFeed(eventSink),
                    picked -> emitSort(sortFlow, picked)));
            return true;
        } catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "History filters unavailable", failed);
            return false;
        }
    }

    private static void emitSort(Object sortFlow, String sortName) {
        if (sortFlow == null || sortName == null) return;
        try {
            emitHistorySort(sortFlow, sortName);
        } catch (RuntimeException | LinkageError failed) {
            android.util.Log.w("TweakboxRecover", "History sort emit unavailable", failed);
        }
    }

    // ---- Replaced at patch time (HistoryFilters.kt) ---------------------------------------------

    /** Extracts 14 public named fields from a {@code com.reddit.domain.model.Link} without reflection. */
    private static Object[] readLink(Object link) { return null; }

    /** Emits Reddit's native sort selection object for {@code sortName} into the History sort flow. */
    private static void emitHistorySort(Object sortFlow, String sortName) {}
}
