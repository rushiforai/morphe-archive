package app.morphe.extension.syncforreddit.http.x;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Offline checks for reading a post out of Shitter's own markup.
 *
 * <p>The page is a real one: a Shitter was run locally with a mocked X behind it, so the
 * markup is the front end's rather than anything written by hand to match a guess. Reading
 * markup is the brittle part of this feature, and it is the part that costs nothing to check.
 */
public final class XStatusTest {
    private static int checks;

    public static void main(String[] args) throws Exception {
        String page = new String(Files.readAllBytes(
                Paths.get("test/fixtures/shitter/status_with_media.html")),
                StandardCharsets.UTF_8);

        XStatus.Thread thread = XStatus.read(page);

        // The post itself.
        check("20".equals(thread.post.id), "Lost the post's id, got " + thread.post.id);
        check("jack".equals(thread.post.author), "Lost the author, got " + thread.post.author);
        check("jack".equals(thread.post.fullname), "Lost the name");
        check(thread.post.avatar.startsWith("/pic/"),
                "Lost the author's picture, got " + thread.post.avatar);
        check(thread.post.avatar.contains("jack"),
                "Took somebody else's picture for the author's: " + thread.post.avatar);
        check(thread.post.html.contains("just setting up my twttr"), "Lost the words");
        check(thread.post.replies == 2, "Lost the reply count: " + thread.post.replies);
        check(thread.post.reposts == 190000, "Lost the reposts: " + thread.post.reposts);
        check(thread.post.likes == 180000, "Lost the likes: " + thread.post.likes);

        // Apr 1, 2006 · 3:34 AM UTC
        check(thread.post.whenSeconds == 1143862440L,
                "Read the time wrongly: " + thread.post.whenSeconds);

        // Media, which the instance has already proxied so nothing reaches Twitter.
        check(thread.post.photos.size() == 1, "Lost the photo: " + thread.post.photos);
        check(thread.post.photos.get(0).startsWith("/pic/"),
                "The photo was not the instance's own: " + thread.post.photos.get(0));
        check(thread.post.video != null && thread.post.video.startsWith("/video/"),
                "Lost the video, or it was not proxied: " + thread.post.video);
        // The playlist beside it is what the page gives the player, and Sync cannot play one.
        check(thread.post.video.endsWith(".mp4"),
                "Took the playlist rather than the file: " + thread.post.video);
        check(thread.post.videoPoster != null && thread.post.videoPoster.startsWith("/pic/"),
                "Lost the video's poster");
        check(!thread.post.photos.get(0).contains("&amp;"),
                "Left an address escaped, which is not the address");

        // What was said under it.
        check(thread.replies.isEmpty() || thread.replies.get(0).avatar.startsWith("/pic/"),
                "Lost a reply's picture");
        check(thread.replies.size() == 2, "Lost a reply: " + thread.replies.size());
        check("ev".equals(thread.replies.get(0).author), "Lost a reply's author");
        check("21".equals(thread.replies.get(0).id), "Lost a reply's id");
        check(thread.replies.get(0).html.contains("welcome aboard"), "Lost a reply's words");
        check(thread.replies.get(1).html.contains("it begins"), "Lost the second reply");
        check(thread.replies.get(0).whenSeconds > thread.post.whenSeconds,
                "A reply did not come after the post it answers");

        // Nothing whatever is read out of a page that is not one.
        check(XStatus.read("").post.isEmpty(), "Read a post out of nothing");
        check(XStatus.read("<html><body>no</body></html>").post.isEmpty(),
                "Read a post out of a page that holds none");
        check(XStatus.read(null).replies.isEmpty(), "Read replies out of nothing");

        // A tooltip that cannot be read is nought rather than a wrong time.
        check(XStatus.secondsIn("not a date") == 0, "Invented a time");
        check(XStatus.secondsIn("") == 0, "Invented a time from nothing");

        realPages();

        System.out.println("Passed " + checks + " Shitter page checks.");
    }

    /**
     * The same reading, against pages a real instance answered with.
     *
     * <p><b>This is the check that earns its keep.</b> The pages above came from a Shitter with
     * a mocked X behind it, so the markup was the front end's but the content was invented —
     * and the first real page broke the feature, because the app asks for a post by id alone
     * and nothing here had ever answered `/i/status/<id>`. These two were scraped once from a
     * live instance, with the host taken out of them, and they are the shape the feature has to
     * go on reading.
     */
    private static void realPages() throws Exception {
        XStatus.Thread thread = XStatus.read(fixture("real_status.html"));
        check("20".equals(thread.post.id), "Lost the real post's id: " + thread.post.id);
        check("jack".equals(thread.post.author), "Lost the real author");
        check(thread.post.html.contains("twttr"), "Lost the real words");
        check(thread.post.likes > 100000, "Lost the real likes: " + thread.post.likes);
        check(thread.post.reposts > 10000, "Lost the real reposts: " + thread.post.reposts);
        check(thread.replies.size() > 20, "Lost the real replies: " + thread.replies.size());
        for (XStatus.Post reply : thread.replies) {
            check(!reply.author.isEmpty(), "A real reply with no author");
            check(!reply.id.isEmpty(), "A real reply with no id");
        }

        XStatus.Timeline timeline = XStatus.readTimeline(fixture("real_profile.html"));
        check("jack".equals(timeline.who.handle), "Lost the handle: " + timeline.who.handle);
        check("jack".equals(timeline.who.fullname), "Lost the name");
        check(timeline.who.followers > 1000000,
                "Lost the followers: " + timeline.who.followers);
        check(timeline.who.posts > 1000, "Lost the post count: " + timeline.who.posts);
        check(timeline.who.bio.length() > 0, "Lost the biography");
        check(timeline.who.avatar.contains("pbs.twimg.com"),
                "The picture was not where the page puts it: " + timeline.who.avatar);
        check(timeline.posts.size() > 10, "Lost the posts: " + timeline.posts.size());
        check(timeline.cursor != null && timeline.cursor.length() > 10,
                "Lost the cursor, so nothing could page");
        for (XStatus.Post post : timeline.posts) {
            check(!post.id.isEmpty(), "A post on a profile with no id");
            check(post.whenSeconds > 0, "A post on a profile with no time");
        }

        // **A post the account has pinned to the top of its own page**, which the instance
        // marks and which Sync already badges for a stickied Reddit post. Exactly one: the mark
        // belongs to the row rather than to the page, so reading it off the page would make
        // every post on the profile pinned.
        int pinned = 0;
        for (XStatus.Post post : timeline.posts) {
            if (post.isPinned) {
                pinned++;
            }
        }
        check(pinned == 1, "Read " + pinned + " pinned posts where the page has one");
        check(timeline.posts.get(0).isPinned, "The pinned post was not the one at the top");
        // A post asked for on its own carries no such mark, and must not be given one.
        check(!XStatus.read(fixture("real_status.html")).post.isPinned,
                "Called a post pinned on a page that cannot say so");

        // **A reply can be nothing but a gif**, and reading only the words drew an author
        // line with a blank underneath it. This page is a real thread where four running are
        // exactly that.
        XStatus.Thread gifs = XStatus.read(fixture("real_gif_replies.html"));
        check(gifs.replies.size() >= 4, "Lost the gif thread's replies");
        int wordless = 0;
        for (XStatus.Post reply : gifs.replies) {
            check(!reply.author.isEmpty(), "A gif reply with no author");
            if (reply.html.trim().isEmpty()) {
                wordless++;
                check(reply.video != null && !reply.video.isEmpty(),
                        "A reply with neither words nor media: @" + reply.author);
                check(reply.isAGif, "A gif was not read as one: @" + reply.author);
                check(reply.video.endsWith(".mp4") || reply.video.contains(".mp4"),
                        "A gif that is not a file anything can play: " + reply.video);
            }
        }
        check(wordless >= 3, "Expected the wordless replies, found " + wordless);

        // **A post ends where the next one begins.** X lets somebody post a thread of their
        // own, and the instance writes each continuation as another item -- read as one block,
        // the post inherited the pictures and the video of the whole thread.
        XStatus.Thread real = XStatus.read(fixture("real_thread.html"));
        check(real.post.photos.size() <= 1,
                "The post took the thread's pictures: " + real.post.photos.size());
        check(real.post.author.equals("KomodoSSBM"), "Lost the real author");
        check(real.replies.size() > 10, "Lost the real thread's replies");

        // The author's own continuations are read, as answers at the top level.
        int byTheAuthor = 0;
        for (XStatus.Post reply : real.replies) {
            if (reply.author.equals(real.post.author) && reply.depth == 0) {
                byTheAuthor++;
            }
        }
        check(byTheAuthor >= 1, "Lost the author's own continuation of the thread");

        // And the conversations under it nest.
        int nested = 0;
        for (XStatus.Post reply : real.replies) {
            if (reply.depth > 0) {
                nested++;
            }
        }
        check(nested >= 1, "Read every reply as an answer to the post");
        for (XStatus.Post reply : real.replies) {
            check(reply.depth < 8, "A reply deeper than anything measured: " + reply.depth);
        }

        // **A quote is a post inside a post**, and without it a reader sees an answer to
        // something that is not there. This thread holds one of each: a quote that is there
        // and one X would not give.
        int quoting = 0;
        int gone = 0;
        for (XStatus.Post each : real.replies) {
            if (!each.quoteAuthor.isEmpty() || !each.quoteWords.isEmpty()) {
                quoting++;
            }
            if (each.quoteIsGone) {
                gone++;
            }
        }
        boolean postQuotes = !real.post.quoteAuthor.isEmpty() || !real.post.quoteWords.isEmpty()
                || real.post.quoteIsGone;
        check(quoting + gone > 0 || postQuotes, "Read no quote at all from a thread with two");

        // **X refuses a post for reasons worth passing on.** This page is a real one whose
        // author had been suspended: the instance says so in as many words, and saying instead
        // that there was no post on the page tells a reader nothing.
        XStatus.Thread refused = XStatus.read(fixture("real_suspended.html"));
        check(refused.post.isEmpty(), "Read a post out of a page that holds none");
        check(refused.refusal.toLowerCase().contains("suspended"),
                "Lost what the instance said: " + refused.refusal);
        check(XStatus.read("<html></html>").refusal.isEmpty(),
                "Invented a reason where the page gave none");

        // **A poll, which the instance draws as one bar per option.** Both pages are real
        // ones, rendered by a Shitter with a poll card put in front of it, so the markup is
        // the front end's own.
        XStatus.Thread running = XStatus.read(fixture("poll_running.html"));
        XStatus.Poll poll = running.post.poll;
        check(poll != null, "Lost the poll");
        check(poll.options.size() == 4, "Lost an option: " + poll.options);
        check("Rice".equals(poll.options.get(0)), "Lost the first option: " + poll.options);
        check(poll.shares.get(0) == 25 && poll.shares.get(1) == 62
                        && poll.shares.get(2) == 12 && poll.shares.get(3) == 1,
                "Read the shares wrongly: " + poll.shares);
        check(poll.votes == 482, "Read the total wrongly: " + poll.votes);
        check(!poll.isClosed(), "Called a running poll closed: " + poll.status);
        check("2 days".equals(poll.status), "Lost how long is left: " + poll.status);
        // **Left escaped as the instance wrote it**, which is what everything reading one of
        // these expects: an option saying `(>80%)` arrives as `(&gt;80%)` exactly as Reddit's
        // own would, and is unescaped once rather than twice.
        check(poll.options.get(3).contains("&gt;80%"),
                "Unescaped the option early: " + poll.options.get(3));

        XStatus.Poll closed = XStatus.read(fixture("poll_closed.html")).post.poll;
        check(closed != null && closed.isClosed(), "Called a closed poll open");
        check(closed.votes == 482, "Lost the total on a closed poll: " + closed.votes);

        // A post with no poll carries none, rather than an empty one nothing can draw.
        check(XStatus.read(fixture("real_status.html")).post.poll == null,
                "Invented a poll on a post that has none");

        // A page that is not a profile yields an account nobody could be drawn from.
        check(XStatus.readTimeline("<html></html>").who.handle.isEmpty(),
                "Read an account out of a page that holds none");
        check(XStatus.readTimeline(null).posts.isEmpty(), "Read posts out of nothing");
    }

    private static String fixture(String named) throws Exception {
        return new String(Files.readAllBytes(
                Paths.get("test/fixtures/shitter/" + named)), StandardCharsets.UTF_8);
    }

    private static void check(boolean passed, String failure) {
        if (!passed) {
            throw new AssertionError(failure);
        }
        checks++;
    }
}
