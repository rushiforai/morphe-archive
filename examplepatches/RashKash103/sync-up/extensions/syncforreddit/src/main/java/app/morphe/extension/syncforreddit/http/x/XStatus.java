package app.morphe.extension.syncforreddit.http.x;

import androidx.annotation.Nullable;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reading a post out of the page Shitter draws it on.
 *
 * <p><b>Shitter serves HTML and nothing else.</b> Every route was checked: a post is
 * `/@name/status/@id` rendered from `src/views/tweet.nim`, RSS covers only timelines and
 * searches, and `/api/oembed` answers a title and an embed blob rather than a thread. So unlike
 * Kittygram, which answers JSON, this has to read markup.
 *
 * <p>That is more brittle, and it is written accordingly. Each field is looked for on its own
 * and a field that is not found is left empty rather than failing the parse, so a template
 * change costs a missing line rather than a post that will not open. The class names it looks
 * for are the ones the project's own end-to-end tests assert on — `main-tweet`, `tweet-content`,
 * `fullname`, `username`, `tweet-date`, `attachments`, `replies` — which is as close to a
 * contract as a front end has.
 *
 * <p>Written against a real page rather than against the templates: a Shitter was run locally
 * with a mocked X behind it, which is what `test/fixtures/shitter/` holds.
 */
public final class XStatus {
    private XStatus() {}

    /** One post, as much of it as the page gave. */
    public static final class Post {
        public String id = "";
        public String author = "";
        public String fullname = "";
        /** The author's own picture, already proxied by the instance. */
        public String avatar = "";
        /** The words, as HTML: Shitter has already made the links in them. */
        public String html = "";
        public long whenSeconds;
        public int replies;
        public int reposts;
        public int likes;
        /** Where the pictures are, already proxied by the instance. */
        public final List<String> photos = new ArrayList<>();
        @Nullable
        public String video;
        @Nullable
        public String videoPoster;
        /** Whether what is here is a looping gif rather than a video with sound. */
        public boolean isAGif;
        /** The handle of whoever wrote the post this one quotes, where it quotes one. */
        public String quoteAuthor = "";
        /** The words of the quoted post, as HTML. */
        public String quoteWords = "";
        /** The quoted post's own id, so it can be linked where it really lives. */
        public String quoteId = "";
        /** Whether the quoted post is one X would not give: deleted, or from a locked account. */
        public boolean quoteIsGone;

        /** The poll the post puts to its readers, or null where it puts none. */
        @Nullable
        public Poll poll;

        /**
         * Whether the account has pinned this post to the top of its own page.
         *
         * <p>Only a timeline says so: the instance writes the mark into the row, and a post
         * asked for on its own carries no such thing.
         */
        public boolean isPinned;

        /**
         * How deep in its own conversation this reply sits: nought for an answer to the post,
         * one for an answer to that, and so on.
         */
        public int depth;

        public boolean isEmpty() {
            return id.isEmpty() && html.isEmpty() && author.isEmpty();
        }
    }

    /**
     * A poll, as the instance draws one.
     *
     * <p><b>Shares rather than counts, because that is what the page holds.</b> X sends the
     * number each option has been given and the instance works out a whole percent from it,
     * writing only that and the running total. So the counts are worked back out of the two,
     * which rounds: four options answered 120, 301, 58 and 3 come back as 121, 299, 58 and 5 of
     * 482. The shares are what a reader is shown and they are exact; the counts beside them are
     * within a vote or two, which is why the total is carried separately rather than summed.
     */
    public static final class Poll {
        /** What each option says, in the order the page writes them. */
        public final List<String> options = new ArrayList<>();

        /** Each option's share as a whole percent, in that same order. */
        public final List<Integer> shares = new ArrayList<>();

        /** How many have answered it altogether. */
        public int votes;

        /**
         * What the instance says about where the poll stands: `Final results` once it has
         * closed, and otherwise how long is left, written as coarsely as the page writes it —
         * `58 seconds`, `1 hour`, `4 weeks`.
         */
        public String status = "";

        public boolean isClosed() {
            return FINISHED.equalsIgnoreCase(status.trim());
        }
    }

    /** What the instance says in place of a duration once a poll has closed. */
    private static final String FINISHED = "Final results";

    /** An account, as its own page gives it. */
    public static final class Account {
        public String handle = "";
        public String fullname = "";
        /** Where the picture is, <b>as the page writes it</b>: an address on X's own host. */
        public String avatar = "";
        public String bio = "";
        /** The words the page writes, such as `Joined March 2006`. */
        public String joined = "";
        public int posts;
        public int following;
        public int followers;
        public int likes;
    }

    /** An account's own page: who it is, what it has posted, and where the next page is. */
    public static final class Timeline {
        public final Account who = new Account();
        public final List<Post> posts = new ArrayList<>();
        /** What to ask for to go on, or null where this is the end of it. */
        @Nullable
        public String cursor;
    }

    /** A post and what was said under it. */
    public static final class Thread {
        public final Post post = new Post();
        public final List<Post> replies = new ArrayList<>();
        /**
         * What the instance said instead of a post, where it had one to say.
         *
         * <p>X refuses a post for reasons worth passing on -- a suspended account, a deleted
         * post, an account that has blocked the one the instance reads as -- and the page says
         * which in as many words. Without this a reader was told the instance *answered but
         * there was no post on the page*, which is true and says nothing: measured on a real
         * link whose author had been suspended.
         */
        public String refusal = "";
    }

    private static final Pattern A_USERNAME =
            Pattern.compile("data-username=\"([^\"]*)\"");

    private static final Pattern A_FULLNAME =
            Pattern.compile("class=\"fullname\"[^>]*title=\"([^\"]*)\"");

    /**
     * The author's picture, which the instance serves from its own `/pic/` path.
     *
     * <p>Taken from the `avatar` class rather than from the link around it: a block holds one
     * picture for its author and the link is written differently on a reply than on the post.
     */
    private static final Pattern AN_AVATAR =
            Pattern.compile("class=\"avatar[^\"]*\"\\s+src=\"([^\"]*)\"");

    /** The date carries the permalink, which is where the post's own id comes from. */
    private static final Pattern A_DATE = Pattern.compile(
            "class=\"tweet-date\"><a href=\"([^\"]*)\"[^>]*title=\"([^\"]*)\"");

    private static final Pattern THE_WORDS = Pattern.compile(
            "class=\"tweet-content[^\"]*\"[^>]*>(.*?)</div>", Pattern.DOTALL);

    private static final Pattern A_STAT = Pattern.compile(
            "class=\"icon-(comment|retweet|heart)\"[^>]*></span>\\s*([0-9,]+)");

    private static final Pattern A_PHOTO =
            Pattern.compile("class=\"still-image\" href=\"([^\"]*)\"");

    private static final Pattern A_VIDEO = Pattern.compile(
            "<video[^>]*poster=\"([^\"]*)\"[^>]*data-url=\"([^\"]*)\"");

    /**
     * A gif, which X serves as a silent looping mp4.
     *
     * <p><b>This is why a reply could be drawn as nothing at all.</b> A reply whose whole
     * content is a gif carries `<div class="tweet-content media-body"></div>` — genuinely
     * empty — and its picture lives in a `<source>` inside a `<video class="gif">`, which
     * nothing here read. So the comment arrived with no words and no media and Sync drew an
     * author line with a blank underneath it. Measured on a real thread, where four replies
     * in a row were exactly this.
     */
    private static final Pattern A_GIF = Pattern.compile(
            "class=\"attachments media-gif\">.*?<source src=\"([^\"]*)\"", Pattern.DOTALL);

    /**
     * The same video as a file rather than as a playlist.
     *
     * <p><b>What the player is given is an HLS playlist</b> — with media proxying on, which is
     * what this always asks for, Shitter points `data-url` at the `.m3u8`. Sync draws a video
     * from a single address and makes nothing of a playlist, so what is wanted is the download
     * link beside it, which is the mp4.
     */
    /** The still a gif is drawn as until it is played. */
    private static final Pattern A_GIF_POSTER =
            Pattern.compile("<video class=\"gif\" poster=\"([^\"]*)\"");

    private static final Pattern A_VIDEO_FILE =
            Pattern.compile("class=\"video-download\" href=\"([^\"]*)\"");

    /** A quoted post, which X calls a quote and Shitter writes as a card inside the post. */
    /**
     * A poll on the post, which the instance draws as one bar per option.
     *
     * <p>Matched up to the line that says how many have answered, since that line closes the
     * block and nothing inside it can hold another.
     */
    private static final Pattern A_POLL = Pattern.compile(
            "<div class=\"poll\">(.*?)<span class=\"poll-info\">([^<]*)</span>",
            Pattern.DOTALL);

    /**
     * One option: its share and its words, in the order the instance writes them.
     *
     * <p>The share is written with leading spaces where it is below ten — `<span
     * class="poll-choice-value"> 1%</span>` — so they are allowed for rather than trimmed
     * afterwards.
     */
    private static final Pattern A_POLL_CHOICE = Pattern.compile(
            "<span class=\"poll-choice-value\">\\s*(\\d+)%</span>\\s*"
                    + "<span class=\"poll-choice-option\">(.*?)</span>",
            Pattern.DOTALL);

    /**
     * The mark the instance writes over a post the account has pinned to its own page.
     *
     * <p>Matched on the element rather than on the words beside it, which are X's and may be
     * translated; the class is the front end's own and is not.
     */
    private static final Pattern IS_PINNED = Pattern.compile("<div class=\"pinned\"");

    /** How many have answered, and what the instance says about how long is left. */
    private static final Pattern A_POLL_INFO = Pattern.compile(
            "([\\d,]+)\\s+votes?(?:\\s*\u2022\\s*(.*))?");

    private static final Pattern A_QUOTE =
            Pattern.compile("class=\"quote[^\"]*\">(.*?)</div>\\s*</div>", Pattern.DOTALL);

    private static final Pattern A_QUOTE_LINK =
            Pattern.compile("class=\"quote-link\" href=\"([^\"]*)\"");

    private static final Pattern A_QUOTE_NAME =
            Pattern.compile("class=\"username\" href=\"[^\"]*\" title=\"@?([^\"]*)\"");

    private static final Pattern A_QUOTE_WORDS =
            Pattern.compile("class=\"quote-text\"[^>]*>(.*?)</div>", Pattern.DOTALL);

    // region An account's own page

    private static final Pattern A_CARD_AVATAR =
            Pattern.compile("class=\"profile-card-avatar\" href=\"([^\"]*)\"");

    private static final Pattern A_CARD_FULLNAME =
            Pattern.compile("class=\"profile-card-fullname\"[^>]*>([^<]*)<");

    private static final Pattern A_CARD_USERNAME =
            Pattern.compile("class=\"profile-card-username\"[^>]*>@?([^<]*)<");

    private static final Pattern A_BIO =
            Pattern.compile("class=\"profile-bio\">\\s*<p[^>]*>(.*?)</p>", Pattern.DOTALL);

    private static final Pattern JOINED = Pattern.compile("(Joined [A-Za-z]+ [0-9]{4})");

    /** The four figures under the card, which the page writes in this order. */
    private static final Pattern A_STAT_NUMBER =
            Pattern.compile("class=\"profile-stat-num\">([0-9,]+)<");

    /** Where the next page is, which the page writes as a parameter rather than a path. */
    private static final Pattern MORE =
            Pattern.compile("class=\"show-more\"><a href=\"\\?cursor=([^\"]*)\"");

    /**
     * @param html What the instance answered for `/<handle>`.
     * @return The account and what it has posted, with whatever could be read of each.
     *
     *         <p>An item on a profile carries the same markup as a reply under a post — the
     *         same handle, date, words and counts — so the same reader does both and there is
     *         one place to keep right. What a profile adds is the card above them and the
     *         cursor below.
     */
    public static Timeline readTimeline(String html) {
        Timeline timeline = new Timeline();
        if (html == null || html.isEmpty()) {
            return timeline;
        }

        Account who = timeline.who;
        who.avatar = unescaped(first(A_CARD_AVATAR, html, 1));
        who.fullname = unescaped(first(A_CARD_FULLNAME, html, 1)).trim();
        who.handle = unescaped(first(A_CARD_USERNAME, html, 1)).trim();
        who.bio = first(A_BIO, html, 1).trim();
        who.joined = first(JOINED, html, 1);

        Matcher stat = A_STAT_NUMBER.matcher(html);
        int[] figures = new int[4];
        int nth = 0;
        while (stat.find() && nth < figures.length) {
            figures[nth++] = countIn(stat.group(1));
        }
        who.posts = figures[0];
        who.following = figures[1];
        who.followers = figures[2];
        who.likes = figures[3];

        for (String block : blocksOf(html, "class=\"timeline-item ")) {
            Post post = new Post();
            readInto(post, block);
            if (!post.isEmpty()) {
                timeline.posts.add(post);
            }
        }

        String cursor = first(MORE, html, 1);
        timeline.cursor = cursor.isEmpty() ? null : unescaped(cursor);
        return timeline;
    }

    // endregion

    /** The id at the end of a permalink, which is what Sync is given to ask about. */
    private static final Pattern AN_ID = Pattern.compile("/status/(\\d+)");

    /**
     * How Shitter writes the exact time, in the date's own tooltip. The separator is a middle
     * dot with a space either side, and the zone is always UTC.
     */
    private static final String WHEN = "MMM d, yyyy · h:mm a";

    /**
     * @param html What the instance answered for `/<name>/status/<id>`.
     * @return The post and its replies, with whatever could be read of each.
     */
    public static Thread read(String html) {
        Thread thread = new Thread();
        if (html == null || html.isEmpty()) {
            return thread;
        }

        int main = html.indexOf("class=\"main-tweet\"");
        if (main < 0) {
            return thread;
        }
        int repliesAt = html.indexOf("class=\"replies\"", main);
        int after = repliesAt < 0 ? html.length() : repliesAt;

        // **The post ends where the next one begins, not where the replies do.** Everything
        // between the two is the author carrying on -- X lets somebody post a thread of their
        // own, and the instance writes each continuation as another item under `after-tweet`.
        // Read as one block, a post inherited every picture and video of the whole thread:
        // measured on a real one as 30 pictures attributed to a post that has four, and a
        // video played from it that belonged to a tweet much further down.
        // What the instance says where it has no post to give. Read before anything else,
        // since the page then holds no item at all and every other pattern finds nothing.
        Matcher refused = REFUSED.matcher(html.substring(main, after));
        if (refused.find()) {
            thread.refusal = unescaped(refused.group(1)).trim();
        }

        int ownItem = html.indexOf(AN_ITEM, main);
        int nextItem = ownItem < 0 ? -1 : html.indexOf(AN_ITEM, ownItem + AN_ITEM.length());
        int mainEnd = nextItem > 0 && nextItem < after ? nextItem : after;
        readInto(thread.post, html.substring(main, mainEnd));

        // The author's own continuations, which are their answers to themselves. Drawn as
        // replies at the top level, which is how X draws them and how Reddit would.
        if (mainEnd < after) {
            for (String block : blocksOf(html.substring(mainEnd, after), AN_ITEM)) {
                Post carried = new Post();
                readInto(carried, block);
                if (!carried.isEmpty()) {
                    carried.depth = 0;
                    thread.replies.add(carried);
                }
            }
        }

        if (repliesAt < 0) {
            return thread;
        }
        // **Replies nest, and reading them as a flat run lost the shape of the conversation.**
        // The instance groups them: each `<div class="reply thread…">` is one conversation, and
        // the items inside it answer one another in order. Measured on a real post — 16
        // conversations, the longest of them three deep — and only the first item of each
        // carries `Replying to`, which is what says the rest answer the item above.
        for (String chain : blocksOf(html.substring(repliesAt), A_CONVERSATION)) {
            int deep = 0;
            for (String block : blocksOf(chain, AN_ITEM)) {
                Post reply = new Post();
                readInto(reply, block);
                if (!reply.isEmpty()) {
                    reply.depth = deep++;
                    thread.replies.add(reply);
                }
            }
        }
        return thread;
    }

    /**
     * Where one conversation under a post begins.
     *
     * <p>Matched on `reply thread` rather than on `reply`, because `replying-to` begins with
     * the same letters and splitting on that found 58 conversations where there were 29.
     */
    private static final String A_CONVERSATION = "<div class=\"reply thread";

    /** What the instance says in place of a post it could not give. */
    private static final Pattern REFUSED =
            Pattern.compile("class=\"unavailable-box\"[^>]*>([^<]*)<");

    /** Where one post on the page begins, whichever part of the page it belongs to. */
    private static final String AN_ITEM = "class=\"timeline-item ";

    /** @return Each run of the page that begins with this marker, up to the next one. */
    private static List<String> blocksOf(String html, String marker) {
        List<String> blocks = new ArrayList<>();
        int at = html.indexOf(marker);
        while (at >= 0) {
            int next = html.indexOf(marker, at + marker.length());
            blocks.add(html.substring(at, next < 0 ? html.length() : next));
            at = next;
        }
        return blocks;
    }

    private static void readInto(Post post, String block) {
        post.author = first(A_USERNAME, block, 1);
        post.fullname = first(A_FULLNAME, block, 1);
        post.avatar = unescaped(first(AN_AVATAR, block, 1));

        Matcher date = A_DATE.matcher(block);
        if (date.find()) {
            Matcher id = AN_ID.matcher(date.group(1));
            if (id.find()) {
                post.id = id.group(1);
            }
            post.whenSeconds = secondsIn(date.group(2));
        }

        Matcher words = THE_WORDS.matcher(block);
        if (words.find()) {
            post.html = words.group(1).trim();
        }

        Matcher stat = A_STAT.matcher(block);
        while (stat.find()) {
            int count = countIn(stat.group(2));
            switch (stat.group(1)) {
                case "comment": post.replies = count; break;
                case "retweet": post.reposts = count; break;
                default: post.likes = count; break;
            }
        }

        Matcher photo = A_PHOTO.matcher(block);
        while (photo.find()) {
            post.photos.add(unescaped(photo.group(1)));
        }

        Matcher video = A_VIDEO.matcher(block);
        if (video.find()) {
            post.videoPoster = unescaped(video.group(1));
            post.video = unescaped(video.group(2));
        }
        readQuoteInto(post, block);
        readPollInto(post, block);
        post.isPinned = IS_PINNED.matcher(block).find();

        Matcher file = A_VIDEO_FILE.matcher(block);
        if (file.find()) {
            // Preferred over the playlist, which Sync cannot play.
            post.video = unescaped(file.group(1));
        }

        // A gif last, and only where nothing else was found: the instance writes one as a
        // `<source>` rather than as a `data-url`, and it is already the mp4.
        if (post.video == null || post.video.isEmpty()) {
            Matcher gif = A_GIF.matcher(block);
            if (gif.find()) {
                post.video = unescaped(gif.group(1));
                post.isAGif = true;
                if (post.videoPoster == null || post.videoPoster.isEmpty()) {
                    Matcher poster = A_GIF_POSTER.matcher(block);
                    if (poster.find()) {
                        post.videoPoster = unescaped(poster.group(1));
                    }
                }
            }
        }
    }

    /**
     * Reads whatever post this one quotes.
     *
     * <p>A quote is a post inside a post, and X treats it as part of what was said: without it
     * a reader is shown an answer to something that is not there. Where X would not give the
     * quoted post at all -- it was deleted, or the account is locked -- the card says
     * `unavailable` and that is worth saying rather than leaving a gap.
     */
    private static void readQuoteInto(Post post, String block) {
        Matcher quote = A_QUOTE.matcher(block);
        if (!quote.find()) {
            return;
        }
        String card = quote.group(1);
        post.quoteIsGone = block.contains("class=\"quote unavailable\"");
        post.quoteAuthor = unescaped(first(A_QUOTE_NAME, card, 1)).trim();
        post.quoteWords = first(A_QUOTE_WORDS, card, 1).trim();

        Matcher where = A_QUOTE_LINK.matcher(card);
        if (where.find()) {
            Matcher id = AN_ID.matcher(where.group(1));
            if (id.find()) {
                post.quoteId = id.group(1);
            }
        }
    }

    /** Reads the poll the post puts to its readers, where it puts one. */
    private static void readPollInto(Post post, String block) {
        Matcher poll = A_POLL.matcher(block);
        if (!poll.find()) {
            return;
        }
        Poll read = new Poll();
        Matcher choice = A_POLL_CHOICE.matcher(poll.group(1));
        while (choice.find()) {
            // Left as the instance wrote it, escaping and all: everything that reads one of
            // these takes the escaping off for itself, and an option saying `(>80%)` arrives
            // as `(&gt;80%)` exactly as Reddit's own would.
            read.options.add(choice.group(2).trim());
            read.shares.add(countIn(choice.group(1)));
        }
        if (read.options.isEmpty()) {
            return;
        }
        Matcher info = A_POLL_INFO.matcher(poll.group(2).trim());
        if (info.find()) {
            read.votes = countIn(info.group(1));
            read.status = info.group(2) == null ? "" : info.group(2).trim();
        }
        post.poll = read;
    }

    private static String first(Pattern pattern, String block, int group) {
        Matcher found = pattern.matcher(block);
        return found.find() ? found.group(group) : "";
    }

    /** @return The number a stat is written with, which carries thousands separators. */
    private static int countIn(String written) {
        try {
            return Integer.parseInt(written.replace(",", ""));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    /**
     * @return When the post was written, in seconds, or nought where the tooltip could not be
     *         read. Nought is drawn by Sync as the word `null`, so anything calling this has to
     *         have something to fall back on.
     */
    static long secondsIn(String tooltip) {
        if (tooltip == null || tooltip.isEmpty()) {
            return 0;
        }
        String when = tooltip.replace(" UTC", "").trim();
        try {
            SimpleDateFormat reading = new SimpleDateFormat(WHEN, Locale.US);
            reading.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date read = reading.parse(when);
            return read == null ? 0 : read.getTime() / 1000L;
        } catch (ParseException | IllegalArgumentException ex) {
            return 0;
        }
    }

    /** Shitter writes its own attributes escaped, and an address has to be used unescaped. */
    static String unescaped(String attribute) {
        return attribute
                .replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">");
    }
}
