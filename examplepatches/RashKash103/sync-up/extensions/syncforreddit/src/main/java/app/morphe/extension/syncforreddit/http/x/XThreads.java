package app.morphe.extension.syncforreddit.http.x;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.mirrored.Mirrored;
import app.morphe.extension.syncforreddit.mirrored.MirroredMedia;
import app.morphe.extension.syncforreddit.mirror.MirrorAddress;
import app.morphe.extension.syncforreddit.mirrored.MirroredLinks;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Turns what Shitter drew into what Sync expects Reddit to have answered.
 *
 * <p>Nothing is drawn by this bundle and no view is injected: Sync renders whatever
 * Reddit-shaped JSON reaches it, so a post becomes a thread by being written in Reddit's own
 * shape. The same trick already serves the Instagram mirror.
 *
 * <p><b>Every field Sync reads is written, even where it is empty.</b> Its parser takes a
 * listing apart key by key and a row missing one of them is a row it will not draw.
 */
final class XThreads {
    private XThreads() {}

    /** Instagram's lesson: a flat list, so everything said hangs off the post itself. */
    private static final int ONE_DEEP = 0;

    /** How much of a post's words will stand as its title before they are cut. */
    private static final int A_TITLE = 300;

    /** @return The words, shortened where they are too long to be a title. */
    private static String titleOf(String words) {
        if (words.length() <= A_TITLE) {
            return words;
        }
        int cut = words.lastIndexOf(' ', A_TITLE);
        return words.substring(0, cut < A_TITLE / 2 ? A_TITLE : cut) + "\u2026";
    }

    /**
     * @return The first paragraph, which is what stands in for a title.
     *
     *         <p>Where that paragraph is itself longer than a title can be, the whole of the
     *         words are left to the body and only a lead is drawn above them — one sentence
     *         repeated as a lead-in reads as a summary, where a sentence cut off mid-word with
     *         nothing under it reads as something lost.
     */
    private static String leadOf(String words) {
        int para = words.indexOf("\n\n");
        if (para > 0) {
            return words.substring(0, para).trim();
        }
        int line = words.indexOf('\n');
        return (line > 0 ? words.substring(0, line) : words).trim();
    }

    /**
     * @return What belongs under the title: nothing at all where the title already said the
     *         whole of it, and otherwise the words entire, with their links.
     */
    private static String bodyFor(String words, String rich) {
        // **What goes under the title is what the title did not say.** Returning the whole of
        // the words showed the first line twice -- measured on a real post, where the sentence
        // stood as the title and again at the top of the body with the hashtags after it.
        String lead = leadOf(words);
        if (lead.length() > A_TITLE) {
            // **The heading is one sentence of the paragraph, so the rest of it belongs below.**
            // Returning the words entire read as the post written twice: the sentence stood as
            // the heading and again as the first words underneath it.
            //
            // Dropped only where the words really do begin with it, since the body is the rich
            // form and a link inside that first sentence is written differently there — the
            // same test the Instagram mirror makes, and where it fails nothing is cut.
            String heading = app.morphe.extension.syncforreddit.mirrored.Mirrored.headingOf(lead);
            String written = rich.trim();
            if (!heading.endsWith("\u2026") && written.startsWith(heading)) {
                return written.substring(heading.length()).trim();
            }
            return rich;
        }
        return tailOf(rich);
    }

    /**
     * @return Everything after the first paragraph, which is the part the title did not carry.
     *         Split on the rich form rather than the plain one so that the two agree: they
     *         differ only by the markup around a link.
     */
    /**
     * @return The quoted post as a blockquote, or nothing where this post quotes none.
     *
     *         <p>**A quote is a post inside a post**, and X treats it as part of what was said:
     *         without it a reader is shown an answer to something that is not there. Written as
     *         a blockquote, which is how Reddit says the same thing, with the handle above the
     *         words so it is clear whose they are.
     */
    private static String quotedIn(XStatus.Post post) {
        if (post.quoteIsGone) {
            return "> *The post this quotes is not on X any more.*";
        }
        String words = plainOf(post.quoteWords);
        String who = post.quoteAuthor;
        if (words.isEmpty() && who.isEmpty()) {
            return "";
        }
        StringBuilder said = new StringBuilder();
        if (!who.isEmpty()) {
            said.append("> **@").append(who).append("**");
            if (!words.isEmpty()) {
                said.append("  \n");
            }
        }
        if (!words.isEmpty()) {
            // Every line of a quote carries its own mark, or only the first is drawn as one.
            said.append("> ").append(words.replace("\n", "\n> "));
        }
        return said.toString();
    }

    /** @return The body with the quoted post under it, where there is one. */
    private static String withQuote(String body, String quoted) {
        if (quoted.isEmpty()) {
            return body;
        }
        return body.isEmpty() ? quoted : body + "\n\n" + quoted;
    }

    private static String tailOf(String rich) {
        int para = rich.indexOf("\n\n");
        if (para > 0) {
            return rich.substring(para + 2).trim();
        }
        int line = rich.indexOf('\n');
        return line > 0 ? rich.substring(line + 1).trim() : "";
    }

    static String thread(String instance, String id, XStatus.Thread read) throws JSONException {
        JSONObject post = postData(instance, id, read);

        // **Built as a tree, because that is what Reddit sends and what Sync reads.** A
        // conversation under a post is a chain on X -- somebody answers the post, somebody
        // answers them -- and handing every one of them over as an answer to the post drew a
        // single flat run where a reader expects a thread.
        JSONArray comments = new JSONArray();
        JSONObject[] parents = new JSONObject[AS_DEEP_AS_READ];
        int nth = 0;
        for (XStatus.Post reply : read.replies) {
            int deep = Math.max(0, Math.min(reply.depth, AS_DEEP_AS_READ - 1));
            JSONObject above = deep == 0 ? null : parents[deep - 1];
            String parent = above == null
                    ? "t3_" + X.idFor(id)
                    : above.getString("name");

            JSONObject data = commentData(instance, id, reply, nth++, deep, parent);
            if (above == null) {
                comments.put(childOf("t1", data));
            } else {
                answersTo(above).put(childOf("t1", data));
            }
            parents[deep] = data;
            // Anything that was deeper belonged to the reply this one has replaced.
            for (int below = deep + 1; below < AS_DEEP_AS_READ; below++) {
                parents[below] = null;
            }
        }

        JSONArray thread = new JSONArray();
        thread.put(listingOf(oneChild("t3", post)));
        thread.put(listingOf(comments));
        return thread.toString();
    }

    /** A thread that says why a post could not be shown, rather than falling through to Reddit. */
    static String couldNotBeShown(String id, String reason) throws JSONException {
        JSONObject data = skeleton(X.idFor(id), "x", "x");
        data.put("title", "This post could not be shown");
        // `LEAVES_THE_APP` so that the one link offered as a way out is not caught by our own
        // rewriting and opened right back in Sync, which is what it did.
        data.put("selftext", escaped(reason) + "\n\n[The post itself is on X](https://x.com/i/status/"
                + id + "?" + MirrorAddress.LEAVES_THE_APP + ")");
        data.put("is_self", true);
        // The permalink and no thumbnail, for the same reason a post that *was* shown carries
        // them: an address pointing elsewhere is read as a link post and draws Sync's grey
        // card in the corner, which on a card that is already explaining itself is one more
        // thing saying nothing.
        data.put("url", "https://www.reddit.com/r/x/comments/" + X.idFor(id) + "/_/");
        data.put("thumbnail", "");

        JSONArray thread = new JSONArray();
        thread.put(listingOf(oneChild("t3", data)));
        thread.put(listingOf(new JSONArray()));
        return thread.toString();
    }

    private static JSONObject postData(String instance, String id, XStatus.Thread read)
            throws JSONException {
        XStatus.Post post = read.post;
        String handle = post.author.isEmpty() ? "x" : post.author;
        JSONObject data = skeleton(X.idFor(id), handle, handle);

        // X has no titles. The words are the whole of what was written, so they are the
        // title — and the body only where they did not fit in one, or the reader is shown the
        // same sentence twice running.
        // **A post on X has no title, only words, and Sync draws both.** Writing the whole
        // thing as the title and again as the body showed every reader the same sentence
        // twice, and shortening the title cut a tweet off mid-word with nothing under it. So
        // the first paragraph is the title and everything after it is the body: a tweet of one
        // paragraph is drawn once, a longer one reads as a lead and the rest, and nothing is
        // ever said twice.
        String words = plainOf(post.html);
        String rich = richOf(post.html);
        String quoted = quotedIn(post);
        // A post whose whole content is a quote has nothing of its own to stand as a title, so
        // the quoted words stand in rather than leaving the row blank.
        String lead = leadOf(words);
        if (lead.isEmpty()) {
            lead = leadOf(plainOf(post.quoteWords));
        }
        // A lead longer than a title is drawn as a heading over the words rather than as most
        // of them with an ellipsis, since the whole of them follows underneath either way.
        data.put("title", lead.length() > A_TITLE
                ? app.morphe.extension.syncforreddit.mirrored.Mirrored.headingOf(lead)
                : titleOf(lead));
        data.put("selftext", escaped(withQuote(bodyFor(words, rich), quoted)));
        pollInto(data, post);
        // **Pinned is Reddit's own `stickied`, so it is handed over rather than drawn.** Sync
        // badges a stickied post in the line it draws the title from, which every shape of row
        // and the post screen both use -- so a post the account has pinned to the top of its
        // page reads on a mirrored feed exactly as a subreddit's pinned post reads on Reddit's.
        // Only a timeline says so: a post asked for on its own carries no such mark.
        data.put("stickied", post.isPinned);
        data.put("created_utc", post.whenSeconds);
        // The author's own picture, which is what the comments screen draws beside the handle
        // instead of Sync's placeholder for a subreddit it has never heard of.
        String avatar = X.mediaAt(instance, post.avatar);
        app.morphe.extension.syncforreddit.mirrored.MirroredCounts
                .notePicture(X.idFor(id), avatar);
        // Noted against the feed as well as the post, because a row under a feed draws the
        // picture of what it believes is a subreddit rather than of whoever wrote the post.
        app.morphe.extension.syncforreddit.mirrored.MirroredCounts
                .notePicture(X.feedFor(handle), avatar);
        data.put("profile_img", avatar);
        data.put("post_author_profile_pic", avatar);
        data.put("icon_img", avatar);
        data.put("score", post.likes);
        data.put("ups", post.likes);
        data.put("num_comments", post.replies);
        // X has reposts and Reddit has no field for one, so it is kept beside the post and
        // drawn as a chip of its own.
        app.morphe.extension.syncforreddit.mirrored.MirroredCounts
                .noteReposts(X.idFor(id), post.reposts);

        if (post.video != null && !post.video.isEmpty()) {
            data.put("is_self", false);
            // **Sync classifies media by host and never by what the file is**, so a video has
            // to carry `v.redd.it` somewhere in its address or it is drawn as a link to a
            // website. The instance ignores a parameter it does not know — but the proxied
            // address has no query of its own, so this has to open one rather than append to
            // one that is not there.
            data.put("url", X.mediaAt(instance, post.video, id, true));
            data.put("thumbnail", X.mediaAt(instance, post.videoPoster, id));
            // **What makes Sync draw the media in the post rather than as a corner thumbnail.**
            // Without it a post with a picture or a video reads as a link to a website that
            // happens to carry one, which is how it looked beside the Instagram mirror's own
            // posts -- those carry this and draw properly.
            data.put("preview", previewOf(X.mediaAt(instance, post.videoPoster, id)));
        } else if (post.photos.size() > 1) {
            // **X lets a post carry up to four pictures, and only the first was shown.** Reddit
            // has a shape for exactly this and Sync reads it, which is how the Instagram
            // mirror's carousels work -- the same shape serves here.
            galleryOf(data, instance, id, post);
        } else if (!post.photos.isEmpty()) {
            data.put("is_self", false);
            data.put("url", X.mediaAt(instance, post.photos.get(0), id));
            data.put("thumbnail", X.mediaAt(instance, post.photos.get(0), id));
            data.put("preview", previewOf(X.mediaAt(instance, post.photos.get(0), id)));
        } else {
            data.put("is_self", true);
            // **The permalink, not the address on X.** A self post whose `url` points somewhere
            // else is read as a link post, and Sync draws the grey card it keeps for one in the
            // corner -- a box that says nothing and, tapped, merely opens the post again. The
            // way to X is the mark on the bar and the menu, neither of which needs this.
            data.put("url", "https://www.reddit.com/r/" + X.feedFor(handle)
                    + "/comments/" + X.idFor(id) + "/_/");
            // **No thumbnail at all, rather than Sync's own placeholder.** `self` draws the
            // grey card in the corner that Reddit uses for a text post, and on a mirror it is
            // a box that says nothing and, tapped, merely opens the post again -- reported as
            // exactly that.
            data.put("thumbnail", "");
        }
        return data;
    }

    /**
     * Writes the post's poll in the shape Reddit writes one, where it has a poll.
     *
     * <p><b>Nothing here draws it.</b> This bundle already reads a poll off a Reddit post and
     * draws its options, its bars and its heading into the body — so a mirrored poll handed
     * over in the same shape is drawn by that, in the same way, with no rendering of its own
     * and nothing to drift apart. The whole of the work is translating what the instance writes
     * into what Reddit sends.
     *
     * <p>Two things do not translate, and both are carried beside the rest rather than faked.
     * <b>Reddit gives a closing moment and the instance gives words</b> — `Final results`, or
     * how long is left written as coarsely as `1 hour` — so a timestamp built back out of those
     * would be a guess drawn as a fact. <b>And X has no equivalent of Reddit's own poll
     * address</b>, so the way to vote is the post on X. Both are read by the drawer, which
     * leaves a Reddit poll exactly as it was.
     *
     * <p>Where <i>Show polls</i> is not in the build, or a reader has turned it off, nothing
     * reads any of this and the post is drawn without its poll — which is what a Reddit poll
     * does in the same build, and is the reader's own choice either way.
     */
    private static void pollInto(JSONObject data, XStatus.Post post) throws JSONException {
        XStatus.Poll poll = post.poll;
        if (poll == null || poll.options.isEmpty()) {
            return;
        }
        int[] counts = countsFrom(poll);
        JSONArray options = new JSONArray();
        for (int each = 0; each < poll.options.size(); each++) {
            JSONObject option = new JSONObject();
            option.put("id", Integer.toString(each));
            option.put("text", poll.options.get(each));
            option.put("vote_count", counts[each]);
            options.put(option);
        }
        JSONObject written = new JSONObject();
        written.put("options", options);
        written.put("total_vote_count", poll.votes);
        written.put(POLL_SAYS, poll.isClosed()
                ? "closed"
                : poll.status.isEmpty() ? "" : "closes in " + poll.status);
        written.put(POLL_IS_CLOSED, poll.isClosed());
        written.put(POLL_ELSEWHERE, Mirrored.Source.X.named);
        data.put("poll_data", written);
    }

    /**
     * @return How many answered each option, worked back out of the shares and the total.
     *
     *         <p><b>They have to add up.</b> The page holds whole percents and one total, so
     *         rounding each share on its own gives a set that does not come to the total —
     *         121, 299, 58 and 5 of a stated 482, which the drawer then reports as 483 votes
     *         because it takes whichever figure is larger. The remainder is handed out to the
     *         options that lost the most to rounding instead, so the parts come to the whole
     *         exactly and each is as close as a whole percent allows.
     */
    private static int[] countsFrom(XStatus.Poll poll) {
        int many = poll.options.size();
        int[] counts = new int[many];
        double[] lost = new double[many];
        int given = 0;
        for (int each = 0; each < many; each++) {
            int share = each < poll.shares.size() ? poll.shares.get(each) : 0;
            double exact = poll.votes * (share / 100.0);
            counts[each] = (int) Math.floor(exact);
            lost[each] = exact - counts[each];
            given += counts[each];
        }
        for (int left = poll.votes - given; left > 0; left--) {
            int most = -1;
            for (int each = 0; each < many; each++) {
                if (most < 0 || lost[each] > lost[most]) {
                    most = each;
                }
            }
            if (most < 0) {
                break;
            }
            counts[most]++;
            lost[most] = -1.0;
        }
        return counts;
    }

    /** What the instance says about where the poll stands, in place of a closing moment. */
    private static final String POLL_SAYS = "sync_up_poll_says";

    private static final String POLL_IS_CLOSED = "sync_up_poll_closed";

    /** Which service the poll is really on, which is where a reader has to go to answer it. */
    private static final String POLL_ELSEWHERE = "sync_up_poll_on";

    /**
     * How deep a conversation is followed. The instance gives three on the longest real thread
     * measured, and anything beyond this is flattened onto the last answer rather than lost.
     */
    private static final int AS_DEEP_AS_READ = 8;

    /**
     * @return The listing a comment keeps its own answers in, made the first time one is added.
     *         Reddit writes `""` where a comment has none and a listing where it has some, and
     *         Sync reads exactly that.
     */
    private static JSONArray answersTo(JSONObject comment) throws JSONException {
        Object held = comment.opt("replies");
        if (held instanceof JSONObject) {
            return ((JSONObject) held).getJSONObject("data").getJSONArray("children");
        }
        JSONArray children = new JSONArray();
        comment.put("replies", listingOf(children));
        return children;
    }

    private static JSONObject commentData(String instance, String id,
            XStatus.Post reply, int nth, int deep, String parent)
            throws JSONException {
        String handle = reply.author.isEmpty() ? "x" : reply.author;
        JSONObject data = new JSONObject();
        data.put("id", X.commentIdFor(id, nth));
        data.put("name", "t1_" + X.commentIdFor(id, nth));
        data.put("parent_id", parent);
        data.put("link_id", "t3_" + X.idFor(id));
        data.put("subreddit", X.feedFor(handle));
        data.put("author", X.feedFor(handle));
        data.put("body", bodyOf(instance, reply));
        data.put("created_utc", reply.whenSeconds);
        data.put("score", reply.likes);
        data.put("ups", reply.likes);
        data.put("depth", deep);
        data.put("score_hidden", false);
        data.put("edited", false);
        data.put("distinguished", JSONObject.NULL);
        data.put("author_flair_text", JSONObject.NULL);
        data.put("stickied", false);
        data.put("saved", false);
        data.put("likes", JSONObject.NULL);
        data.put("gilded", 0);
        data.put("total_awards_received", 0);
        data.put("controversiality", 0);
        data.put("replies", "");
        // **Sync stores an author's picture from the answer and never goes back for it.** A
        // comment handed none is drawn with nothing beside the name, for good.
        data.put("profile_img", X.mediaAt(instance, reply.avatar));
        return data;
    }

    /** Every field Sync's parser reads off a post, with whatever is not known left empty. */
    private static JSONObject skeleton(String id, String subreddit, String author)
            throws JSONException {
        JSONObject data = new JSONObject();
        data.put("id", id);
        data.put("name", "t3_" + id);
        data.put("subreddit", X.feedFor(subreddit));
        data.put("subreddit_id", "t5_" + X.idFor(subreddit));
        data.put("author", X.feedFor(author));
        data.put("author_fullname", "t2_" + X.idFor(author));
        data.put("permalink", "/r/" + X.feedFor(subreddit) + "/comments/" + id + "/_/");
        data.put("domain", X.DOMAIN);
        data.put("created_utc", System.currentTimeMillis() / 1000L);
        data.put("score", 0);
        data.put("ups", 0);
        data.put("num_comments", 0);
        data.put("upvote_ratio", 0);
        data.put("over_18", false);
        data.put("spoiler", false);
        // Sync then draws "This is an archived post. You will not be able to vote or comment"
        // and withholds the affordances itself, which is most of the write suppression for
        // nothing. The rest is refused at the wire.
        data.put("locked", true);
        data.put("archived", true);
        data.put("stickied", false);
        data.put("saved", false);
        data.put("hidden", false);
        data.put("visited", false);
        data.put("is_original_content", false);
        data.put("contest_mode", false);
        data.put("send_replies", false);
        data.put("score_hidden", false);
        data.put("edited", false);
        data.put("gilded", 0);
        data.put("total_awards_received", 0);
        data.put("view_count", JSONObject.NULL);
        data.put("num_reports", 0);
        data.put("banned_by", JSONObject.NULL);
        data.put("approved_by", JSONObject.NULL);
        data.put("distinguished", JSONObject.NULL);
        data.put("link_flair_text", JSONObject.NULL);
        data.put("author_flair_text", JSONObject.NULL);
        data.put("suggested_sort", JSONObject.NULL);
        data.put("likes", JSONObject.NULL);
        data.put("profile_img", "");
        data.put("selftext", "");
        data.put("is_self", true);
        data.put("url", "");
        data.put("thumbnail", "self");
        data.put("title", "");
        return data;
    }

    /**
     * @return The words of a post as Sync should be handed them.
     *
     *         <p>Shitter has already made the links in them, and Sync reads markdown rather than
     *         HTML — so the tags are taken out and what they wrapped is kept. Reddit escapes
     *         what it sends, so the result is escaped to match: Sync unescapes on the way in,
     *         and words handed over raw would have any `<` in them swallowed by the parse.
     */
    private static String bodyOf(String instance, XStatus.Post post) {
        String words = escaped(withQuote(richOf(post.html), quotedIn(post)));
        String media = mediaIn(instance, post);
        if (media.isEmpty()) {
            return words;
        }
        // **A reply can be nothing but a picture, and one was drawn as nothing at all.** X lets
        // somebody answer with a gif and no words, and the instance writes exactly that: an
        // empty content block and a `<video class="gif">` beside it. Measured on a real thread,
        // where four replies running were an author line with a blank underneath. So where a
        // reply has media, a link to it goes in the words -- which Sync draws as a link and,
        // with *Media in comments* on, as the picture itself.
        return words.isEmpty() ? media : words + "\n\n" + media;
    }

    /**
     * @return A link to whatever a reply carries besides its words, or nothing.
     *
     *         <p><b>The link is the instance's either way.</b> Where the media will be drawn
     *         where it sits, the picture covers the address and nothing of the reader's server
     *         is on the screen. Where it will not — that patch absent, or the reader has left
     *         it off — Sync makes a card of the link and writes the address as its text, so the
     *         instance is named; the trade is deliberate, because the alternative is a reader
     *         who cannot open the media at all without leaving for X. See {@link MirroredMedia}.
     */
    private static String mediaIn(String instance, XStatus.Post post) {
        try {
            boolean drawn = MirroredMedia.drawnWhereItSits();
            if (post.video != null && !post.video.isEmpty()) {
                String said = post.isAGif ? "GIF" : "Video";
                String where = X.mediaAt(instance, post.video, true);
                if (!drawn) {
                    return "[" + said + "](" + where + ")";
                }
                // **The still has to be handed over, or the gif cannot be drawn.** Whatever
                // draws media where it sits asks for a video's opening frame, and the only way
                // it knows to get one is to open the video itself -- which it cannot do with a
                // server it has never heard of. The instance names the poster in the page, so
                // it is given rather than taken, and measured now rather than when the comment
                // is already on the screen.
                MirroredMedia.willBeDrawn(where, post.videoPoster == null
                        || post.videoPoster.isEmpty()
                        ? null
                        : X.mediaAt(instance, post.videoPoster));
                return "[" + said + "](" + where + ")";
            }
            if (!post.photos.isEmpty()) {
                StringBuilder said = new StringBuilder();
                for (int each = 0; each < post.photos.size(); each++) {
                    if (said.length() > 0) {
                        said.append(' ');
                    }
                    String where = X.mediaAt(instance, post.photos.get(each));
                    if (drawn) {
                        MirroredMedia.willBeDrawn(where, null);
                    }
                    // **A plain link, not a markdown picture.** `![…](…)` is drawn by Sync's
                    // own renderer as an inline picture, which is the size of a line of text --
                    // measured on a device as a thumbnail about a tenth of the column. What
                    // draws media the width of the comment is *Show media in a comment where it
                    // sits*, and that works on a link.
                    said.append('[')
                            .append(post.photos.size() > 1 ? "Picture " + (each + 1) : "Picture")
                            .append("](")
                            .append(where)
                            .append(')');
                }
                return said.toString();
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "x: could not word a reply's media: " + ex);
        }
        return "";
    }


    /**
     * @return The words with their links kept, written the way Sync reads a link.
     *
     *         <p>Shitter has already found every mention, hashtag and address in a post and
     *         written each as an `<a>`, and taking the markup out took all of them with it — so
     *         a reader was shown a hashtag they could not tap and an address they could not
     *         follow. Each becomes a markdown link instead, which is what Sync draws its own
     *         links from.
     *
     *         <p><b>Pointed at X rather than at the instance.</b> The instance writes them
     *         relative to itself, and handing one of those out would say where the reader's own
     *         server is — the same reason everything else of theirs is kept out of what is
     *         shared. A mention goes to the account on X and a hashtag to X's own search for
     *         it, both of which work for anybody the link is passed to.
     */
    static String richOf(@Nullable String html) {
        if (html == null || html.isEmpty()) {
            return "";
        }
        StringBuffer out = new StringBuffer();
        Matcher link = A_LINK.matcher(html);
        while (link.find()) {
            String where = outwardsFor(XStatus.unescaped(link.group(1)));
            String said = plainOf(link.group(2));
            link.appendReplacement(out, Matcher.quoteReplacement(
                    where.isEmpty() || said.isEmpty() ? said : "[" + said + "](" + where + ")"));
        }
        link.appendTail(out);
        return plainOf(out.toString());
    }

    /** Every link the instance wrote into the words. */
    private static final Pattern A_LINK =
            Pattern.compile("<a\\s+href=\"([^\"]*)\"[^>]*>(.*?)</a>", Pattern.DOTALL);

    /** The hashtag inside the instance's own search address. */
    private static final Pattern A_HASHTAG = Pattern.compile("[?&]q=%23([^&\"]+)");

    /** @return Where that link really goes, as an address anybody could follow. */
    private static String outwardsFor(String href) {
        if (href.isEmpty()) {
            return "";
        }
        if (href.startsWith("http://") || href.startsWith("https://")) {
            return href;
        }
        Matcher tag = A_HASHTAG.matcher(href);
        if (tag.find()) {
            return "https://x.com/hashtag/" + tag.group(1);
        }
        if (href.startsWith("/")) {
            // `/Name` for a mention, which is an account on X.
            String name = href.substring(1);
            return name.indexOf('/') < 0 && !name.isEmpty() && name.indexOf('?') < 0
                    ? "https://x.com/" + name
                    : "";
        }
        return "";
    }

    /** @return The words with Shitter's own markup taken out, and nothing else changed. */
    static String plainOf(@Nullable String html) {
        if (html == null || html.isEmpty()) {
            return "";
        }
        String words = html
                .replaceAll("(?i)<br\\s*/?>", "\n")
                .replaceAll("(?is)<[^>]+>", "");
        return XStatus.unescaped(words).trim();
    }

    /**
     * @return The text as Reddit would have sent it. The ampersand goes first, or what the
     *         others put back is escaped twice.
     */
    private static String escaped(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /**
     * Writes a post's several pictures as Reddit writes a gallery, which Sync reads exactly.
     *
     * <p>The contract is strict and throwing: `gallery_data.items[].media_id` keys into
     * `media_metadata`, and within each of those the <b>last</b> entry of `p` is read with the
     * getters that throw, so a field left out takes the row down rather than drawing without
     * it. The post's `url` must be `reddit.com/gallery/<id>`, which is what a gallery is
     * recognised by.
     */
    private static void galleryOf(JSONObject data, String instance, String id, XStatus.Post post)
            throws JSONException {
        JSONArray items = new JSONArray();
        JSONObject metadata = new JSONObject();

        for (int each = 0; each < post.photos.size(); each++) {
            String proxied = X.mediaAt(instance, post.photos.get(each), id);
            if (proxied.isEmpty()) {
                continue;
            }
            String named = X.idFor(id) + "p" + each;

            JSONObject size = new JSONObject();
            size.put("u", proxied);
            size.put("x", 1080);
            size.put("y", 1080);

            JSONObject about = new JSONObject();
            about.put("status", "valid");
            about.put("e", "Image");
            about.put("m", "image/jpg");
            about.put("id", named);
            about.put("s", size);
            about.put("p", new JSONArray().put(size));
            metadata.put(named, about);

            JSONObject item = new JSONObject();
            item.put("media_id", named);
            item.put("id", each);
            items.put(item);
        }

        String still = X.mediaAt(instance, post.photos.get(0), id);
        data.put("is_self", false);
        data.put("is_gallery", true);
        data.put("url", "https://www.reddit.com/gallery/" + X.idFor(id));
        data.put("thumbnail", still);
        data.put("preview", previewOf(still));
        data.put("gallery_data", new JSONObject().put("items", items));
        data.put("media_metadata", metadata);
    }

    /**
     * @return The block Sync reads a post's own picture out of, which is what puts the media
     *         inside the post instead of in the corner beside its title.
     */
    private static JSONObject previewOf(String address) throws JSONException {
        JSONObject source = new JSONObject();
        source.put("url", address);
        source.put("width", 1080);
        source.put("height", 1080);

        JSONObject image = new JSONObject();
        image.put("source", source);
        image.put("resolutions", new JSONArray().put(source));
        image.put("id", "x");

        JSONObject preview = new JSONObject();
        preview.put("images", new JSONArray().put(image));
        preview.put("enabled", true);
        return preview;
    }

    /** @return One thing in a listing, as Sync reads each comment. */
    private static JSONObject childOf(String kind, JSONObject data) throws JSONException {
        JSONObject child = new JSONObject();
        child.put("kind", kind);
        child.put("data", data);
        return child;
    }

    /** @return A listing holding this one thing, which is the shape Sync reads a post from. */
    private static JSONArray oneChild(String kind, JSONObject data) throws JSONException {
        JSONObject child = new JSONObject();
        child.put("kind", kind);
        child.put("data", data);
        JSONArray children = new JSONArray();
        children.put(child);
        return children;
    }

    /**
     * An account's own posts, as the listing Sync reads a feed out of.
     *
     * <p>A post on a profile is the same markup as a reply under one, so it carries its words,
     * its counts and its age — unlike Instagram's grid, where an item has none of those and the
     * age has to be recovered from the id. What it does not carry is the thread, which is
     * fetched when the post is opened exactly as a link to it would be.
     */
    static String timeline(String instance, String handle, XStatus.Timeline read)
            throws JSONException {
        JSONArray children = new JSONArray();
        for (XStatus.Post post : read.posts) {
            if (post.id.isEmpty()) {
                continue;
            }
            XStatus.Thread one = new XStatus.Thread();
            copyInto(one.post, post);
            // **A profile page names the account's picture once, at the top, and gives its
            // posts none.** A row is drawn with whatever the post carries, so every row on a
            // mirrored timeline came up with Sync's placeholder for a subreddit it has never
            // heard of — a grey circle with an `r` in it, measured on a device beside the
            // account's own picture in the heading a few pixels above.
            if (one.post.avatar == null || one.post.avatar.isEmpty()) {
                one.post.avatar = read.who.avatar;
            }
            // The handle the page is about rather than the post's own: a repost on a profile
            // carries whoever wrote it, and a feed drawn under two different names reads as
            // the wrong account's posts.
            JSONObject data = postData(instance, post.id, one);
            children.put(childOf("t3", data));
        }
        String after = read.cursor;
        JSONObject listing = listingOf(children);
        listing.getJSONObject("data").put("after", after == null ? JSONObject.NULL : after);
        listing.getJSONObject("data").put("dist", children.length());
        Logger.printDebug(() -> "x: " + children.length() + " of " + handle + "\u2019s posts");
        return listing.toString();
    }

    /**
     * @return One post on its own, which is the shape `/api/info` answers in: a single listing
     *         rather than the pair a thread is read from.
     */
    static String onePost(String instance, String id, XStatus.Thread read) throws JSONException {
        return listingOf(oneChild("t3", postData(instance, id, read))).toString();
    }

    /** @return An empty feed, for a timeline the instance would not give. */
    static String nothingToShow() throws JSONException {
        return listingOf(new JSONArray()).toString();
    }

    /**
     * @return The little that is known about an account the instance would not answer for: its
     *         handle, and nothing else.
     *
     *         <p><b>A screen that cannot build asks for nothing else.</b> Answering the
     *         heading's request with an empty listing left Sync with a profile it could not
     *         read, and it never went on to ask for the posts — so the explanation prepared for
     *         the feed was never reached, and the reader was shown a blank screen. Measured on
     *         a device with the instance pointed at a dead port.
     */
    static String nothingKnownAbout(String handle) throws JSONException {
        JSONObject data = new JSONObject();
        data.put("id", X.idFor(handle));
        data.put("name", X.feedFor(handle));
        data.put("icon_img", "");
        data.put("link_karma", 0);
        data.put("comment_karma", 0);
        data.put("total_karma", 0);
        data.put("created_utc", 0);
        data.put("created", 0);
        data.put("is_employee", false);
        data.put("is_friend", false);
        data.put("is_mod", false);
        data.put("is_gold", false);
        data.put("verified", false);
        data.put("has_verified_email", false);
        data.put("accept_followers", false);
        data.put("hide_from_robots", true);
        data.put("pref_show_snoovatar", false);
        data.put("snoovatar_img", "");
        data.put("awardee_karma", 0);
        data.put("awarder_karma", 0);

        JSONObject theirs = new JSONObject();
        theirs.put("display_name", "u_" + handle);
        theirs.put("title", handle);
        theirs.put("public_description", "");
        theirs.put("description", "");
        theirs.put("icon_img", "");
        theirs.put("banner_img", "");
        theirs.put("subscribers", 0);
        theirs.put("over_18", false);
        theirs.put("user_is_subscriber", false);
        data.put("subreddit", theirs);

        JSONObject about = new JSONObject();
        about.put("kind", "t2");
        about.put("data", data);
        return about.toString();
    }

    /**
     * @return A feed holding one post that says why the account's own could not be shown.
     *
     *         <p><b>An empty feed is what Sync draws when an account has nothing, and it is
     *         what it drew when the instance could not be reached at all.</b> Measured on a
     *         device whose network dropped mid-request: the screen read <i>There doesn't seem
     *         to be anything here</i>, which is indistinguishable from the account being empty
     *         and from the mirror being broken — a reader has no way to tell that their own
     *         server is what did not answer. A thread already says why; a timeline said
     *         nothing.
     */
    static String noPostsToShow(String handle, String reason) throws JSONException {
        JSONObject data = skeleton(X.idFor("timeline-" + handle), handle, handle);
        data.put("title", "These posts could not be shown");
        // `LEAVES_THE_APP` so the one way out offered is not caught by our own rewriting and
        // opened right back in Sync.
        data.put("selftext", escaped(reason)
                + "\n\n[The account itself is on X](https://x.com/" + handle
                + "?" + MirrorAddress.LEAVES_THE_APP + ")");
        data.put("is_self", true);
        // **Its own permalink, not the feed's.** An address pointing anywhere else is read as a
        // link post, so the row drew Sync's grey card and a link glyph beside a notice that is
        // nothing but words — measured on a device.
        data.put("url", "https://www.reddit.com/r/" + X.feedFor(handle) + "/comments/"
                + X.idFor("timeline-" + handle) + "/_/");
        data.put("thumbnail", "self");
        data.put("created_utc", System.currentTimeMillis() / 1000L);
        return listingOf(oneChild("t3", data)).toString();
    }

    /**
     * Who an account is, in the shape Sync reads a profile's own screen out of.
     *
     * <p>The followers stand in for karma, since that is the one figure the screen draws large,
     * and the biography goes where Reddit keeps a profile's description — which is inside the
     * account's own subreddit rather than beside it.
     */
    static String about(String instance, String handle, XStatus.Timeline read)
            throws JSONException {
        XStatus.Account who = read.who;
        String avatar = X.mediaAt(instance, who.avatar);

        JSONObject data = new JSONObject();
        data.put("id", X.idFor(handle));
        data.put("name", X.feedFor(handle));
        data.put("icon_img", avatar);
        data.put("link_karma", who.followers);
        data.put("comment_karma", 0);
        data.put("total_karma", who.followers);
        data.put("created_utc", 0);
        data.put("created", 0);
        data.put("is_employee", false);
        data.put("is_friend", false);
        data.put("is_mod", false);
        data.put("is_gold", false);
        data.put("verified", false);
        data.put("has_verified_email", false);
        data.put("accept_followers", false);
        data.put("hide_from_robots", true);
        data.put("pref_show_snoovatar", false);
        data.put("snoovatar_img", "");
        data.put("awardee_karma", 0);
        data.put("awarder_karma", 0);

        JSONObject theirs = new JSONObject();
        theirs.put("display_name", "u_" + handle);
        theirs.put("title", who.fullname.isEmpty() ? handle : who.fullname);
        theirs.put("public_description", plainOf(who.bio));
        theirs.put("description", plainOf(who.bio));
        theirs.put("icon_img", avatar);
        theirs.put("banner_img", "");
        theirs.put("subscribers", who.followers);
        theirs.put("over_18", false);
        theirs.put("user_is_subscriber", false);
        data.put("subreddit", theirs);

        JSONObject about = new JSONObject();
        about.put("kind", "t2");
        about.put("data", data);
        return about.toString();
    }

    /**
     * @return The account as a <b>subreddit</b>, which is what a mirrored feed stands in for.
     *
     *         <p><b>A feed row's circle is the subreddit's picture, not the author's.</b> Every
     *         row on a mirrored timeline drew Sync's placeholder — a grey circle with an `r` in
     *         it — while the heading a few pixels above drew the account's own picture, because
     *         the two come from different requests and only the heading's was answered.
     *
     *         <p>Answered because it was being answered wrongly: `/r/@handle/about` carries no
     *         `comments`, so it was read as a request for the feed itself and handed a listing
     *         where Sync reads one subreddit.
     */
    static String aboutFeed(String instance, String handle, XStatus.Timeline read)
            throws JSONException {
        XStatus.Account who = read.who;
        String avatar = X.mediaAt(instance, who.avatar);

        JSONObject data = new JSONObject();
        data.put("id", X.idFor(handle));
        data.put("name", "t5_" + X.idFor(handle));
        data.put("display_name", X.feedFor(handle));
        data.put("display_name_prefixed", "r/" + X.feedFor(handle));
        data.put("url", "/r/" + X.feedFor(handle) + "/");
        data.put("title", who.fullname.isEmpty() ? handle : who.fullname);
        data.put("public_description", plainOf(who.bio));
        data.put("description", plainOf(who.bio));
        data.put("icon_img", avatar);
        data.put("community_icon", avatar);
        data.put("header_img", JSONObject.NULL);
        data.put("banner_img", "");
        data.put("banner_background_image", "");
        data.put("subscribers", who.followers);
        data.put("active_user_count", 0);
        data.put("created_utc", 0);
        data.put("created", 0);
        data.put("over18", false);
        data.put("over_18", false);
        data.put("quarantine", false);
        data.put("subreddit_type", "public");
        // Nothing of the reader's is written about an account they are merely reading.
        data.put("user_is_subscriber", false);
        data.put("user_is_moderator", false);
        data.put("user_is_banned", false);
        data.put("user_is_contributor", false);
        data.put("submission_type", "any");
        data.put("allow_images", false);
        data.put("allow_videos", false);

        JSONObject about = new JSONObject();
        about.put("kind", "t5");
        about.put("data", data);
        return about.toString();
    }

    /** Copies what a timeline item gave into the post a thread is built from. */
    private static void copyInto(XStatus.Post into, XStatus.Post from) {
        into.id = from.id;
        into.author = from.author;
        into.fullname = from.fullname;
        into.avatar = from.avatar;
        into.html = from.html;
        into.whenSeconds = from.whenSeconds;
        into.replies = from.replies;
        into.reposts = from.reposts;
        into.likes = from.likes;
        into.photos.addAll(from.photos);
        into.video = from.video;
        into.videoPoster = from.videoPoster;
        // **Everything, not the half a row was thought to need.** This is how a timeline's
        // rows are made, and anything left out here is simply absent from every row on a
        // profile while being present on the same post opened as a thread -- which reads as
        // the profile being a thinner thing than it is rather than as a copy that forgot. It
        // had already lost whether a video was a looping gif, and the quoted post with it.
        into.isAGif = from.isAGif;
        into.quoteAuthor = from.quoteAuthor;
        into.quoteWords = from.quoteWords;
        into.quoteId = from.quoteId;
        into.quoteIsGone = from.quoteIsGone;
        into.depth = from.depth;
        into.poll = from.poll;
        into.isPinned = from.isPinned;
    }

    private static JSONObject listingOf(JSONArray children) throws JSONException {
        JSONObject data = new JSONObject();
        data.put("children", children);
        data.put("after", JSONObject.NULL);
        data.put("before", JSONObject.NULL);
        data.put("modhash", "");

        JSONObject listing = new JSONObject();
        listing.put("kind", "Listing");
        listing.put("data", data);
        return listing;
    }
}
