package app.morphe.extension.syncforreddit.http.instagram;

import androidx.annotation.Nullable;

import app.morphe.extension.syncforreddit.mirror.MirrorAddress;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Turns what a Kittygram instance answers into what Sync expects Reddit to have answered.
 *
 * <p>Nothing is drawn by this bundle and no view is injected: Sync renders whatever
 * Reddit-shaped JSON reaches it, so a post becomes a thread by being written in Reddit's own
 * shape. The same trick already serves a profile Reddit will not list.
 *
 * <p><b>Every field Sync reads is written, even where it is empty.</b> Its parser takes a
 * listing apart key by key and a row missing one of them is a row it will not draw — the same
 * lesson the archived profile's comments taught, where the parent's title, author, url and
 * permalink all had to be set whether or not there was anything to put in them.
 */
final class InstagramThreads {
    /** What a mirrored post says it came from. The reader's own instance is nobody's business. */
    private static final String DOMAIN = "instagram.com";

    /** Where Instagram's own clock starts, in the high bits of every media id. */
    private static final long INSTAGRAM_EPOCH_MS = 1314220021721L;

    /** Instagram shows a flat list, so every comment hangs off the post itself. */
    private static final int ONE_DEEP = 0;

    private InstagramThreads() {}

    /**
     * A thread that says why a post could not be shown.
     *
     * <p>Rather than letting the request fall through to Reddit, which has never heard of the
     * post and answers 404 — drawn by Sync as <i>Error loading page: 404</i>, which tells a
     * reader nothing at all. A frontend explains itself: it answers a post it cannot fetch with
     * a page saying whether it was not found, rate-limited, blocked, or restricted, and that
     * sentence is the only thing that says what happened. So it is put where the post would
     * have been and read as the body.
     */
    static String couldNotBeShown(String shortcode, String reason) throws JSONException {
        JSONObject data = new JSONObject();
        data.put("id", Instagram.idFor(shortcode));
        data.put("name", "t3_" + Instagram.idFor(shortcode));
        data.put("subreddit", Instagram.feedFor("instagram"));
        data.put("subreddit_id", "t5_" + Instagram.idFor("instagram"));
        data.put("author", "instagram");
        data.put("author_fullname", "t2_" + Instagram.idFor("instagram"));
        data.put("title", "This post could not be shown");
        String at = "https://www.instagram.com/p/" + shortcode + "/";
        data.put("selftext", InstagramCaptions.escaped(reason) + "\n\n[The post itself is on Instagram]("
                + at + (at.indexOf('?') < 0 ? "?" : "&") + MirrorAddress.LEAVES_THE_APP + ")");
        data.put("created_utc", System.currentTimeMillis() / 1000L);
        data.put("score", 0);
        data.put("ups", 0);
        data.put("num_comments", 0);
        data.put("upvote_ratio", 0);
        data.put("permalink", "/r/" + Instagram.feedFor("instagram") + "/comments/"
                + Instagram.idFor(shortcode) + "/_/");
        data.put("domain", DOMAIN);
        data.put("is_self", true);
        // The permalink and no thumbnail: an address pointing elsewhere is read as a link post,
        // which draws Sync's grey card in the corner -- on a card that is already explaining
        // itself, one more thing saying nothing.
        data.put("url", "https://www.reddit.com/r/" + Instagram.feedFor("instagram")
                + "/comments/" + Instagram.idFor(shortcode) + "/_/");
        data.put("thumbnail", "");
        data.put("profile_img", "");
        data.put("over_18", false);
        data.put("spoiler", false);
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

        JSONArray thread = new JSONArray();
        thread.put(listingOf(oneChild("t3", data), null));
        thread.put(listingOf(new JSONArray(), null));
        return thread.toString();
    }

    /**
     * @param answered What the instance gave for `/p/<shortcode>?json=true`, which is the post
     *                 and a page of its comments.
     * @return The two listings Sync reads a thread out of: the post, then its comments.
     */
    static String thread(String instance, String shortcode, JSONArray answered)
            throws JSONException {
        return thread(instance, shortcode, answered, false);
    }

    /**
     * @param asOne Whether to answer with one listing rather than the two a thread is read
     *              from. `/api/info` uses the single shape, and Sync asks it about a post by id
     *              when it opens a gallery.
     */
    static String thread(String instance, String shortcode, JSONArray answered, boolean asOne)
            throws JSONException {
        JSONObject post = answered.optJSONObject(0);
        JSONObject comments = answered.optJSONObject(1);
        if (post == null) {
            throw new JSONException("The instance answered with no post");
        }

        String handle = handleOf(post);

        JSONArray children = oneChild("t3", postData(instance, shortcode, post, handle));
        if (asOne) {
            return listingOf(children, null).toString();
        }

        JSONArray thread = new JSONArray();
        thread.put(listingOf(children, null));
        thread.put(commentsListing(instance, shortcode, post, comments, handle));
        return thread.toString();
    }

    /**
     * @param answered What the instance gave for `/<handle>?json=true`, which is the author and
     *                 a page of their posts.
     * @return A listing of posts, as Reddit would answer a subreddit's feed. This is what a tap
     *         on the name under a mirrored post reaches.
     */
    static String timeline(String instance, String handle, JSONObject answered)
            throws JSONException {
        JSONObject info = answered.optJSONObject("info");
        JSONObject grid = answered.optJSONObject("grid");
        JSONArray items = grid == null ? null : grid.optJSONArray("items");
        if (items == null) {
            throw new JSONException("The instance answered with no posts by " + handle);
        }

        String avatar = info == null ? "" : info.optString("profile_picture", "");
        // **A grid item carries no picture of its own**, so a row under a mirrored timeline
        // drew the app's placeholder for a subreddit it has never heard of while the heading
        // above it drew the account's own. The account's is noted against the feed, which is
        // what a row's circle is filled from.
        if (!avatar.isEmpty()) {
            app.morphe.extension.syncforreddit.mirrored.MirroredCounts
                    .notePicture(Instagram.feedFor(handle), Instagram.mediaAt(instance, avatar));
        }

        JSONArray children = new JSONArray();
        for (int each = 0; each < items.length(); each++) {
            JSONObject item = items.optJSONObject(each);
            if (item == null) {
                continue;
            }
            String shortcode = item.optString("shortcode", "");
            if (shortcode.isEmpty()) {
                continue;
            }
            // A grid item is a thinner thing than a post: it carries no counts and no date, so
            // what is not there is written as nothing rather than guessed at.
            JSONObject data = postData(instance, shortcode, item, handle);
            data.put("profile_img", Instagram.mediaAt(instance, avatar));
            children.put(child("t3", data));
        }

        String cursor = grid.optString("cursor", "");
        return listingOf(children, cursor.isEmpty() ? null : cursor).toString();
    }

    /**
     * The next page of comments, in the shape the old `/api/morechildren` answered: a flat list
     * of things, each naming its parent, which is what Sync rebuilds the tree from.
     *
     * <p>The page ends with another `more` where the instance gave a cursor, so the reader can
     * keep going until there is nothing left.
     */
    static String moreComments(String instance, String shortcode, JSONArray answered)
            throws JSONException {
        JSONObject post = answered.optJSONObject(0);
        JSONObject comments = answered.optJSONObject(1);
        if (post == null) {
            return noMore();
        }

        String handle = handleOf(post);
        String title = titleOf(post.optString("caption", ""), post);
        JSONArray items = comments == null ? null : comments.optJSONArray("items");

        JSONArray things = new JSONArray();
        if (items != null) {
            for (int each = 0; each < items.length(); each++) {
                JSONObject comment = items.optJSONObject(each);
                if (comment == null) {
                    continue;
                }
                things.put(child("t1", commentData(instance, shortcode, comment,
                        numberOf(comment, each), handle, title)));
            }
        }

        String cursor = comments == null ? "" : comments.optString("end_cursor", "");
        if (!cursor.isEmpty() && things.length() > 0) {
            things.put(more(shortcode, cursor));
        }

        JSONObject data = new JSONObject();
        data.put("things", things);

        JSONObject json = new JSONObject();
        json.put("errors", new JSONArray());
        json.put("data", data);

        JSONObject root = new JSONObject();
        root.put("json", json);
        return root.toString();
    }

    /** Nothing more to load, said in the shape that endpoint answers in. */
    static String noMore() throws JSONException {
        JSONObject data = new JSONObject();
        data.put("things", new JSONArray());

        JSONObject json = new JSONObject();
        json.put("errors", new JSONArray());
        json.put("data", data);

        JSONObject root = new JSONObject();
        root.put("json", json);
        return root.toString();
    }

    /**
     * An Instagram account written as Reddit writes a user, for the profile screen's own header
     * and its About.
     *
     * <p>Followers stand in for karma. They are not the same thing and nothing pretends they
     * are, but the header draws a number and an account's following is the only one Instagram
     * has that means anything like it — the alternative is a profile reading nought.
     */
    static String about(String instance, String handle, JSONObject answered)
            throws JSONException {
        JSONObject info = answered.optJSONObject("info");
        if (info == null) {
            throw new JSONException("The instance said nothing about " + handle);
        }

        long followers = count(info.optString("followers", ""));
        String avatar = Instagram.mediaAt(instance, info.optString("profile_picture", ""));

        JSONObject data = new JSONObject();
        data.put("id", Instagram.idFor(handle));
        data.put("name", Instagram.feedFor(handle));
        data.put("icon_img", avatar);
        data.put("link_karma", followers);
        data.put("comment_karma", 0);
        data.put("total_karma", followers);
        data.put("created_utc", 0);
        data.put("created", 0);
        data.put("is_employee", false);
        data.put("is_friend", false);
        data.put("is_mod", false);
        data.put("is_gold", false);
        data.put("verified", info.optBoolean("is_verified", false));
        data.put("has_verified_email", false);
        data.put("accept_followers", false);
        data.put("hide_from_robots", true);
        data.put("pref_show_snoovatar", false);
        data.put("snoovatar_img", "");
        data.put("awardee_karma", 0);
        data.put("awarder_karma", 0);

        // The screen draws the words out of the profile's own subreddit, which is where Reddit
        // keeps a description. Instagram's biography is the same thing by another name.
        JSONObject theirs = new JSONObject();
        theirs.put("display_name", "u_" + handle);
        theirs.put("title", info.optString("display_name", handle));
        theirs.put("public_description", info.optString("biography", ""));
        theirs.put("description", info.optString("biography", ""));
        theirs.put("icon_img", avatar);
        theirs.put("banner_img", "");
        theirs.put("subscribers", followers);
        theirs.put("over_18", false);
        theirs.put("user_is_subscriber", false);
        data.put("subreddit", theirs);

        JSONObject about = new JSONObject();
        about.put("kind", "t2");
        about.put("data", data);
        return about.toString();
    }

    /** An empty feed, for a timeline the instance would not give. */
    static String nothingToShow() throws JSONException {
        return listingOf(new JSONArray(), null).toString();
    }

    // region The post

    private static JSONObject postData(String instance, String shortcode, JSONObject post,
                                       String handle) throws JSONException {
        JSONObject user = post.optJSONObject("user");
        String caption = post.optString("caption", "");
        String picture = firstNonEmpty(post.optString("image_url", ""),
                post.optString("thumbnail", ""));
        String video = post.optString("video_url", "");
        boolean isVideo = !video.isEmpty();

        JSONObject data = new JSONObject();
        data.put("id", Instagram.idFor(shortcode));
        data.put("name", "t3_" + Instagram.idFor(shortcode));
        data.put("subreddit", Instagram.feedFor(handle));
        data.put("subreddit_id", "t5_" + Instagram.idFor(handle));
        data.put("author", Instagram.feedFor(handle));
        data.put("author_fullname", "t2_" + Instagram.idFor(handle));

        // Instagram has no titles. The caption is the whole of what was written, so it is the
        // title, cut at a length that reads as one, and left in the body as well.
        String title = titleOf(caption, post);
        data.put("title", title);
        data.put("selftext", InstagramCaptions.readable(bodyOf(caption, title)));
        data.put("selftext_raw", caption);

        data.put("created_utc", writtenAt(post));
        data.put("score", count(post.optString("likes", "")));
        data.put("ups", count(post.optString("likes", "")));
        data.put("num_comments", count(post.optString("comment_count", "")));
        // Nothing, rather than 1.0: Sync draws a ratio as "100% upvoted", and there is no such
        // thing as a downvote on Instagram, so any figure here is an invention.
        data.put("upvote_ratio", 0);

        data.put("permalink", "/r/" + Instagram.feedFor(handle) + "/comments/"
                + Instagram.idFor(shortcode) + "/_/");
        data.put("domain", DOMAIN);

        JSONArray pictures = post.optJSONArray("images");
        if (pictures != null && pictures.length() > 1) {
            gallery(instance, shortcode, post, pictures, data);
        } else if (isVideo) {
            // Reddit's own shape for a video, because an address ending in `.mp4` is not on its
            // own enough: a post given only that is classed as a link that happens to carry a
            // picture, and is drawn with the whole address printed underneath.
            String still = firstNonEmpty(post.optString("video_thumbnail", ""),
                    post.optString("thumbnail", ""));
            data.put("is_self", false);
            data.put("is_video", true);
            data.put("url", Instagram.mediaAt(instance, video, shortcode, true));
            data.put("thumbnail", Instagram.mediaAt(instance, still, shortcode));
            data.put("preview", preview(instance, still, shortcode));

            JSONObject reddit = new JSONObject();
            // **`hls_url` is what Sync's media parser actually reads** — `Lc8/b;->a` asks
            // `media.reddit_video` for it by name — so it is given the file itself rather than
            // left out. The instance serves that as `video/mp4` and answers range requests on
            // it, measured including a 206, and the address ends in `.mp4` so a player can tell
            // what it is. An empty one is worse than none: it is preferred and then unplayable.
            reddit.put("hls_url", Instagram.mediaAt(instance, video, shortcode, true));
            reddit.put("fallback_url", Instagram.mediaAt(instance, video, shortcode, true));
            reddit.put("scrubber_media_url", Instagram.mediaAt(instance, video, shortcode, true));
            reddit.put("is_gif", false);
            reddit.put("width", 1080);
            reddit.put("height", 1920);
            reddit.put("transcoding_status", "completed");

            JSONObject media = new JSONObject();
            media.put("reddit_video", reddit);
            data.put("media", media);
            data.put("secure_media", media);
        } else if (picture.isEmpty()) {
            // Nothing to draw, so it reads as a self post rather than a link to nowhere.
            data.put("is_self", true);
            data.put("url", "https://" + DOMAIN + "/p/" + shortcode + "/");
            data.put("thumbnail", "self");
        } else {
            data.put("is_self", false);
            data.put("url", Instagram.mediaAt(instance, picture, shortcode));
            data.put("thumbnail", Instagram.mediaAt(instance,
                    firstNonEmpty(post.optString("thumbnail", ""), picture), shortcode));
            data.put("preview", preview(instance, picture, shortcode));
        }

        String face = user == null ? ""
                : Instagram.mediaAt(instance, user.optString("profile_picture", ""));
        data.put("profile_img", face);
        // Kept beside the post as well, because the comments screen's toolbar is settled from
        // the view rather than from the post and has nothing to read this off.
        app.morphe.extension.syncforreddit.mirrored.MirroredCounts
                .notePicture(Instagram.idFor(shortcode), face);
        // And against the feed, because a row under one draws the picture of what Sync believes
        // is a subreddit rather than of whoever wrote the post — which on a mirror left every
        // row with the app's placeholder for a subreddit it has never heard of.
        app.morphe.extension.syncforreddit.mirrored.MirroredCounts
                .notePicture(Instagram.feedFor(handle), face);

        // Everything Sync's parser goes on to read. Absent is not the same as empty to it.
        data.put("over_18", false);
        data.put("spoiler", false);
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
        return data;
    }

    /**
     * Instagram's several-pictures-in-one post, written as Reddit's gallery.
     *
     * <p>**Every field is required.** Sync walks this with the throwing getters — `getJSONObject`
     * and `getString`, not the `opt` ones — so a gallery missing one of them takes the row down
     * rather than drawing without it. It reads `gallery_data.items[].media_id` as a key into
     * `media_metadata`, and within each of those the **last** entry of `p`.
     */
    private static void gallery(String instance, String shortcode, JSONObject post,
                                JSONArray pictures, JSONObject data) throws JSONException {
        JSONArray items = new JSONArray();
        JSONObject metadata = new JSONObject();

        for (int each = 0; each < pictures.length(); each++) {
            JSONObject picture = pictures.optJSONObject(each);
            String address = picture == null ? "" : picture.optString("image_url", "");
            if (address.isEmpty()) {
                continue;
            }
            String named = Instagram.idFor(shortcode) + "p" + each;
            String proxied = Instagram.mediaAt(instance, address, shortcode);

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

        String still = firstNonEmpty(post.optString("thumbnail", ""),
                pictures.optJSONObject(0) == null
                        ? "" : pictures.optJSONObject(0).optString("image_url", ""));

        data.put("is_self", false);
        data.put("is_gallery", true);
        // Reddit's own address for one, which is what Sync recognises a gallery by.
        data.put("url", "https://www.reddit.com/gallery/" + Instagram.idFor(shortcode));
        data.put("thumbnail", Instagram.mediaAt(instance, still, shortcode));
        data.put("preview", preview(instance, still, shortcode));
        data.put("gallery_data", new JSONObject().put("items", items));
        data.put("media_metadata", metadata);
    }

    /**
     * @return The reply Sync shows at the top of the row. Instagram has no titles, so the
     *         caption stands in, cut at a word rather than mid-word, and the picture's own
     *         description is the fallback where there is no caption at all.
     */
    private static String titleOf(String caption, JSONObject post) {
        String written = caption.trim();
        if (written.isEmpty()) {
            written = post.optString("alt_text", "").trim();
        }
        if (written.isEmpty()) {
            return "A post on Instagram";
        }

        int newline = written.indexOf('\n');
        if (newline > 0) {
            written = written.substring(0, newline).trim();
        }
        // **Cut at a sentence rather than at a count.** A caption cut at a hundred and sixty
        // characters and ended with an ellipsis reads as the post written twice, since the
        // whole of it follows directly underneath — measured on a real post. One sentence reads
        // as a heading, which is what a title over a self post is, and `bodyOf` then drops it
        // from the words below so nothing is said twice at all.
        return app.morphe.extension.syncforreddit.mirrored.Mirrored.headingOf(written);
    }

    /**
     * @return What the body should say, given that the title is already saying the first line
     *         of it.
     *
     *         <p>Instagram has no titles, so the caption stands in for one — and then the whole
     *         caption went into the body underneath, which drew the same sentence twice, once
     *         as the title and again as the first line of what follows. A Reddit post whose
     *         body opens by repeating its own title is not something Sync ever draws.
     *
     *         <p>So the line the title took is dropped, and only where the title really is that
     *         line: a caption long enough to have been cut keeps every word, since the rest of
     *         the sentence is only in the body.
     */
    private static String bodyOf(String caption, String title) {
        String written = caption.trim();
        if (!written.startsWith(title)) {
            return written;
        }
        return written.substring(title.length()).trim();
    }

    private static JSONObject preview(String instance, String picture, String shortcode)
            throws JSONException {
        JSONObject source = new JSONObject();
        source.put("url", Instagram.mediaAt(instance, picture, shortcode));
        source.put("width", 1080);
        source.put("height", 1080);

        JSONObject image = new JSONObject();
        image.put("source", source);
        image.put("resolutions", new JSONArray().put(source));
        image.put("id", "ig");

        JSONObject preview = new JSONObject();
        preview.put("images", new JSONArray().put(image));
        preview.put("enabled", true);
        return preview;
    }

    // endregion

    // region The comments

    private static JSONObject commentsListing(String instance, String shortcode, JSONObject post,
                                              @Nullable JSONObject comments, String handle)
            throws JSONException {
        JSONArray items = comments == null ? null : comments.optJSONArray("items");
        JSONArray children = new JSONArray();
        String title = titleOf(post.optString("caption", ""), post);

        if (items != null) {
            for (int each = 0; each < items.length(); each++) {
                JSONObject comment = items.optJSONObject(each);
                if (comment == null) {
                    continue;
                }
                children.put(child("t1", commentData(instance, shortcode, comment,
                        numberOf(comment, each), handle, title)));
            }
        }

        // **Sync's own way of loading the rest.** A thread is not paged by a cursor on the
        // listing — that is how a feed works — but by a `more` at the end of the comments,
        // which the reader scrolling to the bottom turns into a request for those children.
        // Answering that is what fills in the rest, and it is what draws Sync's own "Loading…".
        String cursor = comments == null ? "" : comments.optString("end_cursor", "");
        if (!cursor.isEmpty() && children.length() > 0) {
            children.put(more(shortcode, cursor));
        }
        return listingOf(children, null);
    }

    private static JSONObject commentData(String instance, String shortcode, JSONObject comment,
                                          int nth, String handle, String title)
            throws JSONException {
        JSONObject user = comment.optJSONObject("user");
        String author = user == null ? "" : user.optString("username", "");
        String id = Instagram.commentIdFor(shortcode, nth);

        JSONObject data = new JSONObject();
        data.put("id", id);
        data.put("name", "t1_" + id);
        data.put("author", author.isEmpty()
                ? "[unknown]" : Instagram.feedFor(author));
        data.put("author_fullname", "t2_" + Instagram.idFor(author));
        data.put("body", InstagramCaptions.readable(comment.optString("text", "")));
        data.put("body_raw", comment.optString("text", ""));
        data.put("created_utc", seconds(comment.optString("timestamp", "")));
        // Whatever the instance gave. An instance with no session reads zero for every comment,
        // because Instagram leaves `comment_like_count` out of what it gives anybody who is not
        // signed in — but one configured with `web_session` gets the real figure, and this must
        // show that rather than deciding for it. What is corrected instead is the *word*: Sync
        // writes a comment's score as "points", which these are not.
        //
        // Not `score_hidden`, which was tried: Sync draws that as a literal `[score hidden]`.
        long likes = count(comment.optString("likes", ""));
        data.put("score", likes);
        data.put("ups", likes);

        // Flat, because Instagram answers flat: a reply to a comment is not in what the
        // instance gives, so nothing is invented to hang one off.
        data.put("parent_id", "t3_" + Instagram.idFor(shortcode));
        data.put("link_id", "t3_" + Instagram.idFor(shortcode));
        data.put("depth", ONE_DEEP);
        data.put("replies", "");

        data.put("subreddit", Instagram.feedFor(handle));
        data.put("subreddit_id", "t5_" + Instagram.idFor(handle));
        data.put("link_title", title);
        data.put("permalink", "/r/" + Instagram.feedFor(handle) + "/comments/"
                + Instagram.idFor(shortcode) + "/_/" + id + "/");

        data.put("post_author_profile_pic", user == null ? ""
                : Instagram.mediaAt(instance, user.optString("profile_picture", "")));
        data.put("profile_img", user == null ? ""
                : Instagram.mediaAt(instance, user.optString("profile_picture", "")));

        data.put("collapsed", false);
        // **Nought means unknown here, not nought.** Instagram leaves `comment_like_count` out
        // of what it gives anybody who is not signed in, so an instance with no session reads
        // zero for every comment — and drawing that asserts that nobody liked anything. Where
        // the figure is real, which it is on an instance configured with `web_session`, it is
        // shown. Where it is not, Reddit's own flag takes it away, and what that flag makes
        // Sync write is answered as nothing for a mirrored comment.
        data.put("score_hidden", likes <= 0);
        data.put("controversiality", 0);
        data.put("gilded", 0);
        data.put("total_awards_received", 0);
        data.put("saved", false);
        data.put("edited", false);
        data.put("archived", true);
        data.put("stickied", false);
        data.put("distinguished", JSONObject.NULL);
        data.put("author_flair_text", JSONObject.NULL);
        data.put("likes", JSONObject.NULL);
        data.put("num_reports", 0);
        data.put("banned_by", JSONObject.NULL);
        data.put("approved_by", JSONObject.NULL);
        return data;
    }

    /**
     * The thing at the end of the comments that Sync turns into a request for the rest.
     *
     * @param cursor Where the instance left off, carried in the name so that nothing has to be
     *               remembered between the two requests.
     */
    private static JSONObject more(String shortcode, String cursor) throws JSONException {
        String page = Instagram.pageFor(cursor);

        JSONObject data = new JSONObject();
        data.put("id", page);
        data.put("name", "t1_" + page);
        data.put("parent_id", "t3_" + Instagram.idFor(shortcode));
        data.put("depth", ONE_DEEP);
        // What Sync draws beside "Loading…". Instagram never says how many are left, and a
        // figure invented here would be a figure the reader counts down from wrongly.
        data.put("count", 0);
        data.put("children", new JSONArray().put(page));
        return child("more", data);
    }

    // endregion

    // region Shapes

    private static JSONObject listingOf(JSONArray children, @Nullable String after)
            throws JSONException {
        JSONObject data = new JSONObject();
        data.put("children", children);
        data.put("after", after == null ? JSONObject.NULL : after);
        data.put("before", JSONObject.NULL);
        data.put("dist", children.length());
        data.put("modhash", "");

        JSONObject listing = new JSONObject();
        listing.put("kind", "Listing");
        listing.put("data", data);
        return listing;
    }

    private static JSONArray oneChild(String kind, JSONObject data) throws JSONException {
        return new JSONArray().put(child(kind, data));
    }

    private static JSONObject child(String kind, JSONObject data) throws JSONException {
        JSONObject child = new JSONObject();
        child.put("kind", kind);
        child.put("data", data);
        return child;
    }

    // endregion

    // region Reading what the instance wrote

    /**
     * @return A number for this comment that is the same every time it is read and different
     *         from every other on the post.
     *
     *         <p>Instagram gives a comment no id of its own, and Sync needs one — so it is
     *         taken from what the comment is: who wrote it and when. Counting within the page
     *         instead would give the same name to a comment on page one and another on page
     *         two, and Sync would draw one of them twice.
     */
    private static int numberOf(JSONObject comment, int fallback) {
        JSONObject user = comment.optJSONObject("user");
        String author = user == null ? "" : user.optString("username", "");
        String written = comment.optString("timestamp", "");
        if (author.isEmpty() && written.isEmpty()) {
            return fallback;
        }
        return Math.abs((author + "/" + written).hashCode());
    }

    private static String handleOf(JSONObject post) {
        JSONObject user = post.optJSONObject("user");
        String handle = user == null ? "" : user.optString("username", "");
        return handle.isEmpty() ? "instagram" : handle;
    }

    /** The instance writes its numbers as text, and a missing one as nothing at all. */
    private static long count(String written) {
        try {
            return written.isEmpty() ? 0 : Long.parseLong(written.trim());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    /**
     * @return When a post was written.
     *
     *         <p>A grid item carries no timestamp at all — only a post asked for by itself
     *         does — and a feed row with none is drawn by Sync as the word <i>null</i> where
     *         the age belongs. Instagram writes the moment into the media id, so it is taken
     *         from there instead: close to half an hour out, which is nothing against a row
     *         that says days or weeks, and far better than nothing at all.
     */
    private static long writtenAt(JSONObject post) {
        long written = seconds(post.optString("timestamp", ""));
        if (written > 0) {
            return written;
        }
        long id = count(post.optString("id", ""));
        return id <= 0 ? 0 : ((id >> 23) + INSTAGRAM_EPOCH_MS) / 1000L;
    }

    private static long seconds(String written) {
        long at = count(written);
        // Written in milliseconds by some builds and in seconds by others. Anything past the
        // year 5138 in seconds is plainly the former.
        return at > 100000000000L ? at / 1000 : at;
    }




    private static String firstNonEmpty(String first, String second) {
        return first == null || first.isEmpty() ? (second == null ? "" : second) : first;
    }

    // endregion
}
