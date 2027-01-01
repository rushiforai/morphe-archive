/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.profile;

import android.net.Uri;
import android.os.SystemClock;
import android.view.View;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import app.mix.extension.reddit.ArcticShiftApi;
import app.mix.extension.reddit.Diagnostics;
import app.mix.extension.syncforreddit.profile.ProfileFeedMerger.NativePage;
import app.mix.extension.syncforreddit.profile.ProfileFeedMerger.Thing;
import app.mix.extension.syncforreddit.restore.RemovalIndicator;
import app.mix.extension.syncforreddit.restore.UndeleteSettings;
import app.mix.extension.syncforreddit.shared.RedditListings;

/**
 * What the archive has of a profile but Reddit leaves out, newest first. It has a section of its own on a
 * profile, and stands in for a section Reddit returns empty.
 */
@SuppressWarnings("unused")
public final class HiddenFeed {
    static final String SECTION = "Hidden & removed";
    private static final String LOG_TAG = "MixHiddenFeed";
    /** Tells these rows from the ones Reddit sent. */
    static final String MARK = "mix_archived";
    private static final String PARAMETER = "mix_hidden";
    private static final String CURSOR = "mix_hidden_";
    private static final int ARCHIVE_LIMIT = 100;
    private static final int PAGE_ROWS = 25;
    /** A page with fewer rows looks further back, unless that takes too many rounds. */
    private static final int FEW_ROWS = 10;
    private static final int MAX_ROUNDS = 4;
    /** Reddit lists only the newest 1,000 of a profile, so nothing older can be compared. */
    private static final int REDDIT_LISTED = 950;
    private static final int MAX_FEEDS = 20;
    private static final Map<String, HiddenFeed> FEEDS = new LinkedHashMap<>(16, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, HiddenFeed> eldest) {
            return size() > MAX_FEEDS;
        }
    };
    private static volatile String basicAuth;
    private static volatile String userAgent;

    private final String name;
    private final List<Source> sources = new ArrayList<>();
    private final List<Thing> ready = new ArrayList<>();
    /** How many pages were handed to Sync. */
    private int page;
    /** Read on the main thread, so it must not wait for a page that is loading. */
    private volatile boolean ended;
    private boolean hidden = true;

    private HiddenFeed(String name, String section, boolean redditEmpty) {
        this.name = name;
        if (!"comments".equals(section)) sources.add(new Source("t3", "submitted", redditEmpty));
        if (!"submitted".equals(section)) sources.add(new Source("t1", "comments", redditEmpty));
    }

    /** The section's name for the profile menu, or null when the feature is off. */
    public static String section() {
        return UndeleteSettings.unhideProfileFeed() ? SECTION : null;
    }

    /** Called when a profile's chips show a section. This one is always newest first, so it has nothing to sort. */
    public static void showChips(View chips, String feed) {
        View sort = chips.findViewById(chips.getResources().getIdentifier(
                "chip_sort", "id", chips.getContext().getPackageName()));
        String[] parts = feed == null ? new String[0] : feed.split("###");
        boolean own = parts.length > 1 && SECTION.equalsIgnoreCase(parts[1]);
        if (sort != null) sort.setVisibility(own ? View.GONE : View.VISIBLE);
    }

    /** The address that loads the next page of this feed, or null if the cursor isn't one of its own. */
    static String url(String name, String section, String after) {
        boolean own = SECTION.equalsIgnoreCase(section);
        boolean next = after != null && after.startsWith(CURSOR);
        if (!own && !next) return null;
        return ArcticShiftApi.searchUrl("t3", name, null, ARCHIVE_LIMIT) + '&' + PARAMETER + '='
                + Uri.encode(section.toLowerCase(Locale.ROOT)) + "&page=" + (next ? after : "first");
    }

    /** Whether every row was already handed to Sync, which can ask again past the end. */
    static boolean ended(String name, String section) {
        HiddenFeed feed;
        synchronized (FEEDS) {
            feed = FEEDS.get(key(name, section));
        }
        return feed != null && feed.ended;
    }

    static boolean isUrl(String url) {
        return ArcticShiftApi.isArchiveUrl(url) && Uri.parse(url).getQueryParameter(PARAMETER) != null;
    }

    static void authorize(String auth, String agent) {
        basicAuth = auth;
        userAgent = agent;
    }

    /** Loads the page of an address made by {@link #url}. */
    static String load(String url) throws IOException {
        Uri uri = Uri.parse(url);
        String name = uri.getQueryParameter("author");
        String section = uri.getQueryParameter(PARAMETER);
        String cursor = uri.getQueryParameter("page");
        String key = key(name, section);
        HiddenFeed feed;
        synchronized (FEEDS) {
            feed = FEEDS.get(key);
            if (feed == null || "first".equals(cursor)) {
                feed = new HiddenFeed(name, section, false);
                FEEDS.put(key, feed);
            }
        }
        // Sync can still hold the cursor of a feed that is gone, so its pages are gone through again.
        for (int shown = cursor.startsWith(CURSOR) ? Integer.parseInt(cursor.substring(CURSOR.length())) : 0;
             feed.page < shown && !feed.ended; ) feed.next();
        return feed.next().toString();
    }

    /** Asks the archive for what would stand in for a section, before knowing whether Reddit leaves it out. */
    static HiddenFeed prepare(String name, String section) {
        HiddenFeed feed = new HiddenFeed(name, section.toLowerCase(Locale.ROOT), true);
        for (Source source : feed.sources) source.first = source.request();
        return feed;
    }

    /**
     * The first page in place of Reddit's, or null without any rows. When Reddit only failed, the rows
     * aren't known to be hidden.
     */
    String instead(String section, boolean hidden) {
        this.hidden = hidden;
        try {
            JSONObject listing = next();
            if (listing.getJSONObject("data").getJSONArray("children").length() == 0) return null;
            synchronized (FEEDS) {
                FEEDS.put(key(name, section), this);
            }
            return listing.toString();
        } catch (IOException | JSONException unavailable) {
            return null;
        }
    }

    private static String key(String name, String section) {
        return (name + '|' + section).toLowerCase(Locale.ROOT);
    }

    private synchronized JSONObject next() throws IOException {
        long started = SystemClock.elapsedRealtime();
        int rounds = 0;
        List<Thing> rows = take();
        while (hasMore() && (rows.isEmpty() || rows.size() < FEW_ROWS && rounds < MAX_ROUNDS)) {
            rounds++;
            try {
                advance();
            } catch (IOException error) {
                Diagnostics.trace(LOG_TAG, "failed error=" + error.getClass().getSimpleName() + " status="
                        + (error instanceof Unavailable ? ((Unavailable) error).status : 0) + " rows=" + rows.size());
                // The rows found so far are shown, and the next page asks again.
                if (rows.isEmpty()) throw error;
                break;
            }
            rows.addAll(take());
        }
        List<Thing> comments = new ArrayList<>();
        JSONArray children = new JSONArray();
        try {
            for (Thing thing : rows) {
                if (hidden) RemovalIndicator.markArchive(thing.id());
                children.put(new JSONObject().put("kind", thing.kind).put("data", thing.data));
                if ("t1".equals(thing.kind)) comments.add(thing);
            }
            ProfileFeedMerger.enrichComments(comments, rows, null, userAgent);
            ProfileFeedMerger.scheduleMedia(rows, null, userAgent);
            boolean more = hasMore() || !ready.isEmpty();
            page++;
            ended = !more;
            if (Diagnostics.tracing()) Diagnostics.trace(LOG_TAG, "page=" + page + " rows=" + rows.size()
                    + " rounds=" + rounds + " more=" + more
                    + " ms=" + (SystemClock.elapsedRealtime() - started));
            return RedditListings.listing(children, more ? CURSOR + page : null).put(MARK, true);
        } catch (Exception error) {
            throw new IOException("Hidden rows not built", error);
        }
    }

    /** The next rows that nothing still to be loaded could come before. */
    private List<Thing> take() {
        long horizon = horizon();
        List<Thing> rows = new ArrayList<>();
        for (Iterator<Thing> it = ready.iterator(); it.hasNext() && rows.size() < PAGE_ROWS; ) {
            Thing thing = it.next();
            if (ProfileFeedMerger.createdUtc(thing.data) < horizon) break;
            rows.add(thing);
            it.remove();
        }
        return rows;
    }

    private long horizon() {
        long horizon = 0;
        for (Source source : sources) if (!source.archiveDone) horizon = Math.max(horizon, source.oldest);
        return horizon;
    }

    private boolean hasMore() {
        for (Source source : sources) if (!source.archiveDone) return true;
        return false;
    }

    private void advance() throws IOException {
        long horizon = horizon();
        List<Future<List<Thing>>> loads = new ArrayList<>();
        for (Source source : sources) {
            if (!source.archiveDone && source.oldest == horizon) {
                loads.add(ProfileFeedMerger.archiveExecutor.submit(source::load));
            }
        }
        IOException failure = null;
        for (Future<List<Thing>> load : loads) {
            try {
                ready.addAll(await(load));
            } catch (IOException error) {
                failure = error;
            }
        }
        // Rows of a kind that did load are kept, as it won't be asked for them again.
        Collections.sort(ready, (left, right) -> Long.compare(
                ProfileFeedMerger.createdUtc(right.data), ProfileFeedMerger.createdUtc(left.data)));
        if (failure != null) throw failure;
    }

    private static List<Thing> await(Future<List<Thing>> load) throws IOException {
        try {
            return load.get();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IOException("Hidden rows interrupted", interrupted);
        } catch (ExecutionException error) {
            throw error.getCause() instanceof IOException ? (IOException) error.getCause() : new IOException(error);
        }
    }

    /** Why the feed can't be shown, as an HTTP status Sync reports. */
    static final class Unavailable extends IOException {
        final int status;

        Unavailable(int status) {
            super("Hidden rows unavailable: " + status);
            this.status = status;
        }
    }

    /** The archive's and Reddit's copies of a profile's posts or comments. */
    private final class Source {
        private final String kind;
        private final String listing;
        /** When the oldest row fetched from the archive was posted. */
        private long oldest = Long.MAX_VALUE;
        private boolean archiveDone;
        private Future<List<Thing>> first;
        private final Set<String> listed = new HashSet<>();
        private long oldestListed = Long.MAX_VALUE;
        private String after;
        private boolean redditDone;

        Source(String kind, String listing, boolean redditEmpty) {
            this.kind = kind;
            this.listing = listing;
            redditDone = redditEmpty;
        }

        Future<List<Thing>> request() {
            return ProfileFeedMerger.shareArchive(ArcticShiftApi.searchUrl(
                    kind, name, oldest == Long.MAX_VALUE ? null : oldest, ARCHIVE_LIMIT), kind, userAgent);
        }

        /** The archive's next page without what Reddit still lists. */
        List<Thing> load() throws IOException {
            Future<List<Thing>> request = first != null ? first : request();
            first = null;
            // Both are needed for the first page, so they load together.
            if (!redditDone && listed.isEmpty()) loadListed();
            List<Thing> things = await(request);
            if (things == null) {
                ArcticShiftApi.notifySearchFailed();
                throw new Unavailable(503);
            }
            // The archive's answer is shared with whoever asked for the same page.
            things = new ArrayList<>(things);
            boolean last = things.size() < ARCHIVE_LIMIT;
            long bottom = oldest;
            for (Thing thing : things) {
                long created = ProfileFeedMerger.createdUtc(thing.data);
                if (created > 0) bottom = Math.min(bottom, created);
            }
            while (!redditDone && !things.isEmpty() && oldestListed > bottom) loadListed();
            List<Thing> missing = new ArrayList<>();
            boolean limited = redditDone && listed.size() >= REDDIT_LISTED;
            String feed = "user:" + name.toLowerCase(Locale.ROOT);
            ProfileFeedMerger.dropLossy(things);
            for (Thing thing : things) {
                if (thing.key() == null || listed.contains(thing.id())
                        || limited && ProfileFeedMerger.createdUtc(thing.data) < oldestListed
                        || !thing.allowed(feed)) continue;
                missing.add(thing);
            }
            archiveDone = last || bottom == oldest || limited && bottom < oldestListed;
            oldest = bottom;
            if (Diagnostics.tracing()) Diagnostics.trace(LOG_TAG, "loaded kind=" + kind + " archived=" + things.size()
                    + " listed=" + listed.size() + " missing=" + missing.size() + " done=" + archiveDone);
            return missing;
        }

        private void loadListed() throws IOException {
            AtomicInteger status = new AtomicInteger(ProfileFeedMerger.NATIVE_NOT_ASKED);
            String token = ProfileFeedMerger.accessToken(basicAuth, userAgent, status);
            NativePage page = token == null ? null : ProfileFeedMerger.requestListing(
                    token, userAgent, name, listing, ARCHIVE_LIMIT, after, status);
            if (page == null) {
                // Reddit has nothing of a deleted or suspended account.
                if (status.get() == 404 || status.get() == 403) {
                    redditDone = true;
                    return;
                }
                throw new Unavailable(status.get() > 0 ? status.get() : 503);
            }
            for (Thing thing : page.things) {
                listed.add(thing.id());
                oldestListed = Math.min(oldestListed, ProfileFeedMerger.createdUtc(thing.data));
            }
            after = page.cursors.get(listing);
            redditDone = after == null;
        }
    }
}
