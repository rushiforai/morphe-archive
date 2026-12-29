// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.api;

import app.edbfi.behaviour.net.http.Http;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Picks a random subreddit from Reddit's list of popular ones, in place of {@code /r/random}, which Reddit retired. It
 * keeps the names in memory, for one token at a time. Each pick reads one more page, behind a random one of
 * {@link #STARTS}, until it has read them all, so that the first pick is quick and yet comes from anywhere in the list.
 * It starts over with a new token, the same account's too.
 */
public final class PopularSubreddits {
    private static final int TIMEOUT_MS = 10_000;
    /** For a page that only adds to the names it has. */
    private static final int MORE_TIMEOUT_MS = 3_000;
    private static final int MAX_BYTES = 8 * 1024 * 1024;
    /**
     * Where to start reading: at the top, then behind each of these subreddits (IDs without {@code t5_}), every 98th of
     * the 4,411 the list had in December 2026, so that these 45 pages of 100 cover it, sharing two or three names with
     * the next. The list seems to change little: a sample of a third of it had none founded after February 2024. Where it
     * does change, some subreddits come more often or not at all.
     */
    static final List<String> STARTS = Collections.unmodifiableList(Arrays.asList(("" // The top.
            + " 2ql0i 3onkg 3ndbi 2zdqr 2rk3b 1136aw 2xbci 2qtr8 2s8e9 2qhv6 2qx4j 3mrre 2qkt4 481xkf 38vt9 2t9mw 3276u "
            + "2rzr5 2wlgc 2xr5s 2rpgi 2tf29 4sb4no 2qln3 3g0q1 2qi76 2xezv 2spif 2qpo5 2tsiy 2scmr 2qpsr 8l5wbz 2wizt3 "
            + "2qhvy 2qh2l 2r3ex 4s7i7j 3ejub 2ymn6 34em3 wsr3a 3clbk 2qhu4").split(" ")));
    /** The three at the top of the list, by which to tell its first page. */
    static final List<String> TOP = Collections.unmodifiableList(Arrays.asList("2qs0k", "2qh1i", "2w844"));
    /** The pages a pick reads at most, should the first ones give it no new name. */
    static final int MAX_PAGES = 3;
    /** The picks after a failed page that don't ask for another: Sync may ask many times in a row. */
    static final int PICKS_WITHOUT_PAGE = 10;
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_]+");

    private final Random random;
    /** The account's token, as a hash: tells accounts apart without keeping their tokens. */
    private int account;
    private final Set<String> names = new LinkedHashSet<>();
    /** The names not picked yet. */
    private final List<String> left = new ArrayList<>();
    private String last;
    /** The {@link #STARTS} not read from yet. */
    private final List<String> starts = new ArrayList<>(STARTS);
    private int withoutPage;

    public PopularSubreddits(Random random) {
        this.random = random;
    }

    /**
     * A public subreddit not marked as over 18, requested from {@code origin}, the one the app sends its token to, with
     * {@code headers}, the token and Reddit's User-Agent among them. No name comes twice until each has come once, or
     * until {@link #MAX_PAGES} pages in a row bring no new one. Then it returns null, once, and starts over: Sync asks
     * again for as long as it gets a subreddit the user filters out, and this ends that. Throws when Reddit gave no
     * names to pick from.
     */
    public synchronized String pick(Http.Transport transport, String origin, Map<String, String> headers) throws IOException {
        int asking = Objects.hashCode(headers.get("Authorization"));
        if (asking != account) {
            forget();
            account = asking;
        }
        if (withoutPage > 0) withoutPage--;
        for (int more = MAX_PAGES - 1; more >= 0 && !starts.isEmpty() && (withoutPage == 0 || left.isEmpty()); more--) {
            try {
                // Should most starting points be gone one day, the top of the list is better than nothing.
                readPage(transport, origin, headers, more > 0);
                withoutPage = 0;
            } catch (IOException error) {
                if (names.isEmpty()) throw error;
                withoutPage = PICKS_WITHOUT_PAGE + 1;
                break;
            }
            if (!left.isEmpty()) break;
        }
        if (names.isEmpty()) {
            forget();
            throw new IOException("Reddit listed no popular subreddits");
        }
        if (left.isEmpty()) {
            left.addAll(names);
            return null;
        }
        int next = random.nextInt(left.size());
        // Only the first pick after starting over can be the last one again.
        if (left.size() > 1 && left.get(next).equals(last)) next = (next + 1) % left.size();
        last = left.remove(next);
        return last;
    }

    private void forget() {
        names.clear();
        left.clear();
        last = null;
        starts.clear();
        starts.addAll(STARTS);
        withoutPage = 0;
    }

    /**
     * Adds the names of the page behind a random starting point. For one that left the list, Reddit answers with the
     * first page: with {@code skipGone} this then adds nothing, or the top would come more often.
     */
    private void readPage(Http.Transport transport, String origin, Map<String, String> headers, boolean skipGone)
            throws IOException {
        int index = random.nextInt(starts.size());
        String start = starts.get(index);
        String url = origin + "/subreddits/popular.json?limit=100&raw_json=1" + (start.isEmpty() ? "" : "&after=t5_" + start);
        Http.Reply reply = transport.send("GET", url, headers, null, left.isEmpty() ? TIMEOUT_MS : MORE_TIMEOUT_MS, MAX_BYTES);
        if (reply.status != 200) throw new IOException("Reddit returned " + reply.status + " for " + url);
        List<String> page = new ArrayList<>();
        boolean first = false;
        try {
            JSONObject data = new JSONObject(new String(reply.body, StandardCharsets.UTF_8)).getJSONObject("data");
            JSONArray children = data.getJSONArray("children");
            for (int i = 0; i < children.length(); i++) {
                JSONObject subreddit = children.getJSONObject(i).getJSONObject("data");
                first |= TOP.contains(subreddit.optString("id"));
                String name = name(subreddit);
                if (name != null) page.add(name);
            }
        } catch (JSONException error) {
            throw new IOException("Unexpected answer for " + url, error);
        }
        starts.remove(index);
        if (first && !start.isEmpty() && skipGone) return;
        for (String name : page) if (names.add(name)) left.add(name);
    }

    /** The subreddit's name if anyone can read it and it isn't marked as over 18, else null. */
    private static String name(JSONObject subreddit) {
        String name = subreddit.optString("display_name");
        boolean open = "public".equals(subreddit.optString("subreddit_type")) && !subreddit.optBoolean("over18", true);
        return open && NAME.matcher(name).matches() ? name : null;
    }
}
