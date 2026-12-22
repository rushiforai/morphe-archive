package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Converts archive records (Reddit's own public JSON shape, as Arctic Shift keeps it) into the GraphQL objects
 * Reddit's app reads, field for field as Reddit's servers send them (ADR 0019). Every recovered surface goes through
 * here, so a recovered feed card, post page or comment is drawn by Reddit's own components exactly like a live one.
 *
 * <p>Pure: no network and no Android types, so every shape is checked in JVM tests.
 */
final class ArchiveModel {
    private ArchiveModel() {}

    private static final DateTimeFormatter ISO = DateTimeFormatter
            .ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSxx", Locale.ROOT).withZone(ZoneOffset.UTC);
    private static final String DEFAULT_AVATAR = "https://www.redditstatic.com/avatars/defaults/v2/avatar_default_%d.png";
    /** Reddit's still-image sizes, by the widths its preview service produces. */

    /** The community a record is shown in, as the archive or Reddit describes it. */
    static final class Where {
        final String id, name, icon, color;
        final boolean nsfw;

        Where(String id, String name, String icon, String color, boolean nsfw) {
            this.id = id;
            this.name = name;
            this.icon = icon;
            this.color = color;
            this.nsfw = nsfw;
        }

        static Where of(JSONObject record, String icon, String color) {
            String id = record.optString("subreddit_id", "");
            return new Where(id.startsWith("t5_") ? id : null, record.optString("subreddit", ""), icon, color,
                    record.optBoolean("over_18"));
        }
    }

    /** Avatar urls by lower-case username, for authors whose own icon is known. */
    interface Icons {
        String of(String name);
    }

    static final Icons NO_ICONS = name -> null;

    // ---- Shared pieces ----------------------------------------------------------------------------------------------

    static String iso(long epochSeconds) {
        return ISO.format(Instant.ofEpochSecond(epochSeconds));
    }

    /** Reddit's SDUI ids: base64 of {@code Type-t3_id}. */
    static String cellId(String type, String fullname) {
        return Base64.getEncoder().encodeToString((type + "-" + fullname).getBytes(StandardCharsets.UTF_8));
    }

    static String groupId(String fullname) {
        return Base64.getEncoder().encodeToString(fullname.getBytes(StandardCharsets.UTF_8));
    }

    static boolean deletedName(String name) {
        return name == null || name.isEmpty() || "[deleted]".equals(name) || "[removed]".equals(name);
    }

    /** The author's own avatar, else the default avatar Reddit gives accounts without one. */
    static String avatar(String name, Icons icons) {
        String known = deletedName(name) ? null : icons.of(name.toLowerCase(Locale.ROOT));
        if (known != null && !known.isEmpty()) return known;
        int index = deletedName(name) ? 0 : Math.floorMod(name.toLowerCase(Locale.ROOT).hashCode(), 8);
        return String.format(Locale.ROOT, DEFAULT_AVATAR, index);
    }

    static String url(String raw) {
        if (raw == null) return null;
        String value = raw.trim().replace("&amp;", "&");
        return value.startsWith("https://") || value.startsWith("http://") ? value : null;
    }

    private static Object orNull(Object value) {
        return value == null ? JSONObject.NULL : value;
    }

    private static String rgba(String hex) {
        String value = ActivityCards.validHex(hex);
        if (value == null) return null;
        return value.length() == 7 ? value.toUpperCase(Locale.ROOT) + "FF" : value.toUpperCase(Locale.ROOT);
    }

    static String fullname(JSONObject post) {
        String id = Archive.bare(post.optString("id", null), "t3_");
        return id == null ? null : "t3_" + id;
    }

    static String permalink(JSONObject post) {
        String link = post.optString("permalink", "");
        if (link.startsWith("/r/")) return link;
        String id = Archive.bare(post.optString("id", null), "t3_");
        return "/r/" + post.optString("subreddit", "") + "/comments/" + id + "/";
    }

    private static boolean removed(JSONObject record) {
        return !record.isNull("removed_by_category") && !record.optString("removed_by_category", "").isEmpty();
    }

    private static String text(JSONObject record, String key) {
        if (record == null || record.isNull(key)) return null;
        String value = record.optString(key, "").trim();
        return value.isEmpty() || "null".equals(value) ? null : value;
    }

    // ---- Authors ----------------------------------------------------------------------------------------------------

    /** The author block of full posts and comments; {@code null} for a deleted account, as Reddit sends it. */
    static Object redditor(String name, String fullname, Icons icons) throws JSONException {
        if (deletedName(name)) return JSONObject.NULL;
        String id = fullname != null && fullname.matches("t2_[a-z0-9]{1,13}") ? fullname : "t2_0";
        return new JSONObject()
                .put("__typename", "Redditor")
                .put("accountType", "USER")
                .put("attributes", new JSONObject()
                        .put("redditHandleInfo", new JSONObject()
                                .put("displayName", name)
                                .put("prefixedUsername", "u/" + name)
                                .put("username", name))
                        .put("verificationStatus", "NONE"))
                .put("iconSmall", new JSONObject().put("url", avatar(name, icons)))
                .put("id", id)
                .put("isBlocked", false)
                .put("isCakeDayNow", false)
                .put("name", name)
                .put("profile", new JSONObject().put("isNsfw", false))
                .put("profileExemptedExperiments", new JSONArray())
                .put("snoovatarIcon", JSONObject.NULL);
    }

    static Object flair(JSONObject record, String prefix, boolean author) throws JSONException {
        String text = text(record, prefix + "_text");
        if (text == null) return JSONObject.NULL;
        String background = ActivityCards.validHex(record.optString(prefix + "_background_color", ""));
        String textColor = "light".equalsIgnoreCase(record.optString(prefix + "_text_color")) ? "LIGHT" : "DARK";
        JSONArray rich = new JSONArray().put(new JSONObject().put("e", "text").put("t", text));
        JSONObject template = new JSONObject()
                .put("backgroundColor", orNull(background))
                .put("id", orNull(text(record, prefix + "_template_id")));
        if (!author) template.put("textColor", textColor);
        JSONObject flair = new JSONObject();
        // Reddit's post query reads post flair through a fragment, which needs the type name, and requires the flair's
        // kind; without either the post page shows its error screen.
        flair.put("__typename", author ? "AuthorFlair" : "PostFlair");
        if (!author) flair.put("type", "richtext".equals(record.optString(prefix + "_type")) ? "richtext" : "text");
        return flair.put("richtext", rich.toString()).put("template", template).put("text", text)
                .put("textColor", textColor);
    }

    // ---- Feed cards -------------------------------------------------------------------------------------------------

    /**
     * A feed card exactly as Reddit's subreddit, profile and home feeds send one: a {@code CellGroup} of a metadata
     * header, title, flair, NSFW/spoiler indicators, the media or preview text, the vote bar and the bottom margin.
     *
     * @param inCommunity the header names the author (a community feed) instead of the community (a profile feed)
     */
    static JSONObject card(JSONObject post, Where where, boolean inCommunity, Icons icons) throws JSONException {
        return card(post, where, inCommunity, icons, true);
    }

    private static JSONObject card(JSONObject post, Where where, boolean inCommunity, Icons icons, boolean outer)
            throws JSONException {
        String fullname = fullname(post);
        String title = text(post, "title");
        long created = post.optLong("created_utc");
        if (fullname == null || title == null || created <= 0) return null;
        boolean nsfw = post.optBoolean("over_18");
        boolean spoiler = post.optBoolean("spoiler");
        boolean obfuscated = NsfwPolicy.obfuscate(nsfw, spoiler);
        JSONArray cells = new JSONArray();
        cells.put(metadataCell(post, fullname, created, where, inCommunity, icons));
        cells.put(new JSONObject()
                .put("__typename", "TitleCell")
                .put("id", cellId("TitleCell", fullname))
                .put("isVisited", false)
                .put("title", title));
        Object flair = flair(post, "link_flair", false);
        if (flair != JSONObject.NULL) {
            JSONObject value = (JSONObject) flair;
            value.remove("__typename");
            value.getJSONObject("template").put("isEditable", false).put("type", value.getString("type"));
            cells.put(new JSONObject()
                    .put("__typename", "FlairCell")
                    .put("flair", value)
                    .put("id", cellId("FlairCell", fullname)));
        }
        if (nsfw || spoiler) {
            JSONArray indicators = new JSONArray();
            if (nsfw) indicators.put("NSFW");
            if (spoiler) indicators.put("SPOILER");
            cells.put(new JSONObject()
                    .put("__typename", "IndicatorsCell")
                    .put("id", cellId("IndicatorsCell", fullname))
                    .put("indicators", indicators)
                    .put("isShowDevPlatformPrivacyLink", false));
        }
        JSONObject original = outer && !obfuscated ? Crossposts.parent(post) : null;
        JSONObject inner = original == null ? null : card(original, Where.of(original, null, null), false, icons, false);
        boolean repost = !post.isNull("crosspost_parent_list") || Crossposts.reference(post) != null;
        JSONObject media = inner != null ? new JSONObject().put("__typename", "CrossPostCell")
                .put("id", cellId("CrossPostCell", fullname)) : repost && !hostsOwnMedia(post) ? null
                : ArchiveMedia.cell(post, fullname, obfuscated, where != null ? where.id : null);
        if (media != null) {
            cells.put(media);
        } else {
            String body = previewText(post);
            if (body != null) {
                cells.put(new JSONObject()
                        .put("__typename", "PreviewTextCell")
                        .put("id", cellId("PreviewTextCell", fullname))
                        .put("isRead", false)
                        .put("text", body));
            }
        }
        cells.put(actionCell(post, fullname));
        cells.put(new JSONObject().put("__typename", "MarginCell"));
        JSONArray crosspostCells = new JSONArray();
        for (int i = 0; i < cells.length(); i++) {
            JSONObject cell = cells.getJSONObject(i);
            String type = cell.getString("__typename");
            JSONObject projection = new JSONObject().put("__typename", type);
            if ("CrossPostCell".equals(type)) {
                projection.put("id", cell.get("id")).put("innerPost", inner)
                        .put("innerPostType", ActivityMatching.classifyRecord(original).name());
            }
            crosspostCells.put(projection);
        }
        return new JSONObject()
                .put("__typename", "CellGroup")
                .put("adPayload", JSONObject.NULL)
                .put("aiDisclosure", JSONObject.NULL)
                .put("cells", cells)
                .put("crosspostCells", crosspostCells)
                .put("groupId", fullname)
                .put("groupRecommendationContext", JSONObject.NULL)
                .put("id", groupId(fullname))
                .put("payload", JSONObject.NULL);
    }

    /** A repost whose original is gone still carries its own copy when Reddit hosted the image, video or gallery. */
    private static boolean hostsOwnMedia(JSONObject post) {
        return post.optBoolean("is_reddit_media_domain") || post.optBoolean("is_gallery") || post.optBoolean("is_video");
    }

    private static JSONObject metadataCell(JSONObject post, String fullname, long created, Where where,
                                           boolean inCommunity, Icons icons) throws JSONException {
        String author = post.optString("author", "");
        String community = where != null && where.name != null && !where.name.isEmpty() ? where.name
                : post.optString("subreddit", "");
        String color = rgba(where != null ? where.color : null);
        JSONObject cell = new JSONObject()
                .put("__typename", "MetadataCell")
                .put("authorName", deletedName(author) ? "u/[deleted]" : "u/" + author)
                .put("color", color == null ? new JSONObject().put("__typename", "NativeCellColor")
                        : new JSONObject().put("__typename", "CustomCellColor").put("rgbaColor", color))
                .put("createdAt", iso(created))
                .put("iconShape", "ROUND")
                .put("id", cellId("MetadataCell", fullname))
                .put("isBrandAffiliate", false)
                .put("isJoinButtonShown", false)
                .put("isOverflowButtonHidden", false)
                .put("isRecommended", false)
                .put("joinSubredditId", JSONObject.NULL)
                .put("mediaDomain", JSONObject.NULL)
                .put("mediaPath", JSONObject.NULL)
                .put("modUserNoteLabel", JSONObject.NULL)
                .put("statusIndicators", statusIndicators(post))
                .put("trend", JSONObject.NULL)
                .put("viewCount", JSONObject.NULL);
        if (inCommunity) {
            cell.put("detailsLink", deletedName(author) ? JSONObject.NULL : author)
                    .put("detailsString", deletedName(author) ? "[deleted]" : "u/" + author)
                    .put("iconPath", avatar(author, icons));
        } else {
            String icon = where != null ? where.icon : null;
            if ((icon == null || icon.isEmpty()) && community.equalsIgnoreCase("u_" + author)) icon = avatar(author, icons);
            // Reddit links a profile header by bare username and a community header by bare name.
            String owner = profileOwner(community);
            cell.put("detailsLink", owner != null ? owner : community)
                    .put("detailsString", prefixed(community))
                    .put("iconPath", icon == null ? "" : icon);
        }
        return cell;
    }

    /** Reddit's own pinned and locked markers beside the timestamp. */
    private static JSONArray statusIndicators(JSONObject post) {
        JSONArray indicators = new JSONArray();
        if (post.optBoolean("stickied") || post.optBoolean("pinned")) indicators.put("PINNED");
        if (post.optBoolean("locked")) indicators.put("LOCKED");
        if (removed(post)) indicators.put("REMOVED");
        return indicators;
    }

    private static JSONObject actionCell(JSONObject post, String fullname) throws JSONException {
        return new JSONObject()
                .put("__typename", "ActionCell")
                .put("commentCount", Math.max(0, post.optInt("num_comments")))
                .put("crosspostCount", JSONObject.NULL)
                .put("goldenUpvoteInfo", JSONObject.NULL)
                .put("id", cellId("ActionCell", fullname))
                .put("isCrosspostable", false)
                .put("isModeratable", false)
                .put("isScoreHidden", false)
                .put("isShareButtonHidden", false)
                .put("isTranslatable", false)
                .put("isTranslated", false)
                .put("score", post.optInt("score", 1))
                .put("shareCount", JSONObject.NULL)
                .put("viewCount", JSONObject.NULL)
                .put("voteState", "NONE");
    }

    /** Body text as Reddit's previews show it: markdown removed, one line, at most 300 characters. */
    static String previewText(JSONObject record) {
        String body = text(record, "selftext");
        if (body == null) body = text(record, "body");
        if (body == null || !ThreadRecovery.usable(body)) return null;
        String plain = plain(body).replaceAll("\\s+", " ").trim();
        if (plain.isEmpty()) return null;
        return plain.length() > 300 ? plain.substring(0, 300) : plain;
    }

    /** Markdown as plain text, one line per block, as Reddit sends a post's {@code html}. */
    static String plain(String markdown) {
        return markdown
                .replaceAll("!?\\[([^\\]]*)]\\([^)]*\\)", "$1")
                .replaceAll("(?m)^\\s{0,3}([-*_]\\s*){3,}$", "")
                .replaceAll("(?m)^\\s{0,3}(&gt;|>)+\\s*", "")
                .replaceAll("(?m)^\\s{0,3}#{1,6}\\s*", "")
                .replaceAll("(?m)^\\s{0,3}([-*+]|\\d+\\.)\\s+", "")
                .replaceAll("(?m)^\\s*\\|?\\s*:?-{3,}.*$", "")
                .replace("|", " ")
                .replaceAll("[*_~`]{1,3}", "")
                .replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">").replace("&#x200B;", "")
                .replaceAll("[ \\t]+", " ")
                .replaceAll("(?m)^ +| +$", "")
                .replaceAll("\\n{2,}", "\n")
                .trim();
    }

    private static String host(String link) {
        if (link == null) return "";
        int start = link.indexOf("://");
        String rest = start < 0 ? link : link.substring(start + 3);
        int end = rest.indexOf('/');
        String host = end < 0 ? rest : rest.substring(0, end);
        return host.startsWith("www.") ? host.substring(4) : host;
    }

    // ---- Post page --------------------------------------------------------------------------------------------------

    /** Markdown, Reddit's richtext document and plain preview of a body, as Reddit's {@code Content}. */
    static JSONObject content(String markdown, boolean comment) throws JSONException {
        return content(markdown, comment, null);
    }

    /** As {@link #content(String, boolean)}, with the record's {@code media_metadata} for images and gifs it shows. */
    static JSONObject content(String markdown, boolean comment, JSONObject mediaMetadata) throws JSONException {
        JSONObject content = new JSONObject();
        if (comment) content.put("__typename", "Content");
        String preview = previewText(new JSONObject().put("selftext", markdown));
        String document = RichText.document(markdown, mediaMetadata);
        String plain = plain(markdown);
        content.put("html", plain.isEmpty() ? JSONObject.NULL : plain)
                .put("markdown", markdown)
                .put("preview", orNull(preview))
                .put("richtext", document)
                .put("richtextMedia", ArchiveGallery.richtextMedia(mediaMetadata, ArchiveGallery.usedIds(document)));
        if (comment) {
            content.remove("html");
            content.put("translationInfo", new JSONObject().put("isTranslated", false)
                    .put("translatedLanguage", JSONObject.NULL)).put("typeHint", "RTJSON");
        }
        return content;
    }

    /**
     * A post as {@code PostsByIds} sends it, for Reddit's post page and its feed prefetch. Archived and read-only, as
     * Reddit marks its own posts older than six months.
     */
    /** The media a self post's body embeds; a gallery's metadata belongs to its pages, not its text. */
    private static JSONObject bodyMedia(JSONObject post) {
        return post.has("gallery_data") ? null : post.optJSONObject("media_metadata");
    }

    static JSONObject post(JSONObject post, Where where, Icons icons) throws JSONException {
        String fullname = fullname(post);
        String title = text(post, "title");
        long created = post.optLong("created_utc");
        if (fullname == null || title == null || created <= 0) return null;
        boolean self = ArchiveMedia.kind(post) == ArchiveMedia.Kind.TEXT;
        String body = text(post, "selftext");
        boolean usableBody = body != null && ThreadRecovery.usable(body);
        String link = self ? "https://www.reddit.com" + permalink(post) : url(post.optString("url"));
        String domain = text(post, "domain");
        Object edited = post.opt("edited");
        long editedAt = edited instanceof Number ? ((Number) edited).longValue() : 0;
        JSONObject result = new JSONObject()
                .put("__typename", "SubredditPost")
                .put("aiDisclosure", JSONObject.NULL)
                .put("authorCommunityBadge", JSONObject.NULL)
                .put("authorFlair", flair(post, "author_flair", true))
                .put("authorInfo", redditor(post.optString("author"), text(post, "author_fullname"), icons))
                .put("automatedFeedback", JSONObject.NULL)
                .put("awardings", new JSONArray())
                .put("commentCount", Math.max(0, post.optInt("num_comments")))
                .put("content", usableBody ? content(body, false, bodyMedia(post)) : JSONObject.NULL)
                .put("createdAt", iso(created))
                .put("crosspostCount", JSONObject.NULL)
                .put("crosspostRoot", JSONObject.NULL)
                .put("crowdControlLevel", "OFF")
                .put("devvit", JSONObject.NULL)
                .put("distinguishedAs", "moderator".equals(post.optString("distinguished")) ? "MODERATOR"
                        : JSONObject.NULL)
                .put("domain", domain != null ? domain : "self." + post.optString("subreddit"))
                .put("editedAt", editedAt > 0 ? iso(editedAt) : JSONObject.NULL)
                .put("flair", flair(post, "link_flair", false))
                .put("followedForNotificationsStatus", "NOT_FOLLOWING")
                .put("gallery", ArchiveGallery.gallery(post))
                .put("id", fullname)
                .put("isArchived", true)
                .put("isAuthorBlocked", false)
                .put("isCommercialCommunication", false)
                .put("isContestMode", false)
                .put("isCrosspostable", false)
                .put("isCrowdControlFilterEnabled", false)
                .put("isFollowed", false)
                .put("isGildable", false)
                .put("isHidden", false)
                .put("isLocked", true)
                .put("isNsfw", post.optBoolean("over_18"))
                .put("isPollIncluded", false)
                .put("isSaved", false)
                .put("isScoreHidden", false)
                .put("isSelfPost", self)
                .put("isSpoiler", post.optBoolean("spoiler"))
                .put("isStickied", post.optBoolean("stickied"))
                .put("isTranslatable", false)
                .put("isTranslated", false)
                .put("languageCode", JSONObject.NULL)
                .put("media", ArchiveMedia.media(post))
                .put("mediaSynthesis", JSONObject.NULL)
                .put("moderationInfo", JSONObject.NULL)
                .put("outboundLink", link == null ? JSONObject.NULL
                        : new JSONObject().put("expiresAt", JSONObject.NULL).put("url", link))
                .put("permalink", permalink(post))
                .put("poll", JSONObject.NULL)
                .put("postEventInfo", JSONObject.NULL)
                .put("postStats", new JSONObject().put("shareAllTotal", 0).put("viewCountTotal", JSONObject.NULL)
                        .put("viewCountUnique7Day", JSONObject.NULL))
                .put("postStatsPrivate", new JSONObject().put("viewCountTotals", JSONObject.NULL))
                .put("postTitle", title)
                .put("removedByCategory", JSONObject.NULL)
                .put("score", post.optInt("score", 1))
                .put("subreddit", subreddit(post, where, icons))
                .put("suggestedCommentSort", JSONObject.NULL)
                .put("thumbnail", ArchiveMedia.thumbnail(post))
                .put("translatedLanguage", JSONObject.NULL)
                .put("trend", JSONObject.NULL)
                .put("upvoteRatio", post.optDouble("upvote_ratio", 1.0))
                .put("url", link != null ? link : "https://www.reddit.com" + permalink(post))
                .put("voteState", "NONE");
        return result;
    }

    /** A profile's own posts live in its {@code u_} community, which Reddit names as the profile. */
    static String prefixed(String community) {
        String owner = profileOwner(community);
        return owner != null ? "u/" + owner : "r/" + community;
    }

    /** The username whose profile a {@code u_} community is, or null for a real community. Taps on it open the profile. */
    static String profileOwner(String community) {
        return community != null && community.length() > 2 && community.regionMatches(true, 0, "u_", 0, 2)
                ? community.substring(2) : null;
    }

    private static JSONObject subreddit(JSONObject post, Where where, Icons icons) throws JSONException {
        String name = where != null && where.name != null && !where.name.isEmpty() ? where.name
                : post.optString("subreddit");
        String id = where != null && where.id != null ? where.id : post.optString("subreddit_id", "t5_0");
        String icon = where != null ? where.icon : null;
        // A profile's own community carries the profile's avatar, as Reddit shows it.
        String author = post.optString("author", "");
        if ((icon == null || icon.isEmpty()) && !author.isEmpty() && name.equalsIgnoreCase("u_" + author)) {
            icon = avatar(author, icons);
        }
        String color = where != null ? ActivityCards.validHex(where.color) : null;
        return new JSONObject()
                .put("__typename", "Subreddit")
                .put("communityPermissions", new JSONObject().put("isModRemovedContentReadAllowed", false))
                .put("communityStatus", JSONObject.NULL)
                .put("id", id)
                .put("isNsfw", where != null && where.nsfw)
                .put("isQuarantined", false)
                .put("isSubscribed", false)
                .put("isThumbnailsEnabled", false)
                .put("isTitleSafe", true)
                .put("isUserBanned", false)
                .put("modPermissions", JSONObject.NULL)
                .put("name", name)
                .put("prefixedName", prefixed(name))
                .put("styles", new JSONObject()
                        .put("backgroundColor", JSONObject.NULL)
                        .put("bannerBackgroundImage", JSONObject.NULL)
                        .put("icon", orNull(icon))
                        .put("legacyIcon", JSONObject.NULL)
                        .put("legacyPrimaryColor", JSONObject.NULL)
                        .put("primaryColor", orNull(color)))
                .put("subscribersCount", post.optDouble("subreddit_subscribers", 0))
                .put("tippingStatus", JSONObject.NULL)
                .put("title", name)
                .put("type", profileOwner(name) != null ? "USER" : "ARCHIVED")
                .put("whitelistStatus", JSONObject.NULL);
    }

    /** {@code AdaptivePDP}'s small post header: Reddit draws the page from {@code PostsByIds} and comments. */
    static JSONObject pagePost(JSONObject post, Where where) throws JSONException {
        String fullname = fullname(post);
        if (fullname == null) return null;
        String name = where != null && where.name != null && !where.name.isEmpty() ? where.name
                : post.optString("subreddit");
        String id = where != null && where.id != null ? where.id : post.optString("subreddit_id", "t5_0");
        return new JSONObject()
                .put("__typename", "SubredditPost")
                .put("detailComponents", new JSONObject()
                        .put("__typename", "DetailComponents")
                        .put("components", new JSONObject().put("edges", new JSONArray().put(new JSONObject()
                                .put("node", new JSONObject()
                                        .put("__typename", "CommentForestPlaceholderFeedElement")
                                        .put("id", fullname + "_comment_forest"))))))
                .put("id", fullname)
                .put("subreddit", new JSONObject().put("id", id).put("name", name))
                .put("title", post.optString("title"));
    }

    // ---- Comments ---------------------------------------------------------------------------------------------------

    /** One comment as {@code PostComments} sends it. */
    static JSONObject comment(JSONObject record, JSONObject post, Icons icons) throws JSONException {
        String id = Archive.bare(record.optString("id", null), "t1_");
        String body = text(record, "body");
        long created = record.optLong("created_utc");
        if (id == null || body == null || created <= 0) return null;
        String author = record.optString("author", "");
        boolean deleted = deletedName(author);
        // A comment the archive also only has as a placeholder gets Reddit's own "deleted by user" or "removed by
        // moderator" line, which Reddit shows for comments without an author.
        String removal = !deleted ? null : "[deleted]".equals(body.trim()) ? "DELETED"
                : "[removed]".equals(body.trim()) ? "MODERATOR" : null;
        String postAuthor = post == null ? null : post.optString("author", null);
        Object edited = record.opt("edited");
        long editedAt = edited instanceof Number ? ((Number) edited).longValue() : 0;
        String base = post != null ? permalink(post) : "/comments/" + Archive.bare(record.optString("link_id"), "t3_")
                + "/";
        if (!base.endsWith("/")) base += "/";
        return new JSONObject()
                .put("__typename", "Comment")
                .put("aiDisclosure", JSONObject.NULL)
                .put("authorCommunityBadge", JSONObject.NULL)
                .put("authorFlair", flair(record, "author_flair", true))
                .put("authorInfo", redditor(author, text(record, "author_fullname"), icons))
                .put("commentStats", JSONObject.NULL)
                .put("content", content(body, true, record.optJSONObject("media_metadata")))
                .put("createdAt", iso(created))
                .put("distinguishedAs", "moderator".equals(record.optString("distinguished")) ? "MODERATOR"
                        : JSONObject.NULL)
                .put("editedAt", editedAt > 0 ? iso(editedAt) : JSONObject.NULL)
                .put("id", "t1_" + id)
                .put("initiallyCollapsedReason", JSONObject.NULL)
                .put("isAdminTakedown", false)
                .put("isArchived", true)
                .put("isCommercialCommunication", false)
                .put("isGildable", false)
                .put("isInitiallyCollapsed", false)
                .put("isLocked", true)
                .put("isOP", !deleted && author.equalsIgnoreCase(postAuthor))
                .put("isRemoved", "MODERATOR".equals(removal))
                .put("isSaved", false)
                .put("isScoreHidden", false)
                .put("isStickied", record.optBoolean("stickied"))
                .put("isTranslatable", false)
                .put("languageCode", JSONObject.NULL)
                .put("permalink", base + id + "/")
                .put("removedByCategory", removal == null ? JSONObject.NULL : removal)
                .put("score", record.optInt("score", 1))
                .put("tombstone", JSONObject.NULL)
                .put("voteState", "NONE");
    }

    /**
     * Reddit's {@code commentForest} for a thread: the archive's comments threaded by parent, best first at each
     * level like Reddit's default sort, depth-first as Reddit lists them, at most {@code maxDepth} deep. Replies
     * below that get a "continue this thread" row instead of vanishing.
     */
    static JSONObject forest(JSONObject post, List<JSONObject> records, int maxDepth, Icons icons)
            throws JSONException {
        String postFullname = fullname(post);
        Map<String, List<JSONObject>> children = childrenOf(postFullname, records);
        JSONArray trees = new JSONArray();
        addTrees(trees, children, postFullname, null, 0, maxDepth, post, icons);
        return forestOf(trees, trees.length(), false);
    }

    /** The records grouped by parent fullname; a comment whose parent is not among them hangs from {@code rootKey}. */
    static Map<String, List<JSONObject>> childrenOf(String rootKey, List<JSONObject> records) {
        Map<String, List<JSONObject>> children = new HashMap<>();
        Map<String, JSONObject> byId = new LinkedHashMap<>();
        for (JSONObject record : records) {
            String id = Archive.bare(record.optString("id", null), "t1_");
            if (id == null || byId.containsKey("t1_" + id)) continue;
            byId.put("t1_" + id, record);
        }
        for (JSONObject record : byId.values()) {
            String parent = record.optString("parent_id", "");
            if (!parent.startsWith("t1_") || !byId.containsKey(parent)) parent = rootKey;
            children.computeIfAbsent(parent, ignored -> new ArrayList<>()).add(record);
        }
        for (List<JSONObject> list : children.values()) {
            list.sort((a, b) -> {
                int byScore = Integer.compare(b.optInt("score"), a.optInt("score"));
                return byScore != 0 ? byScore : Long.compare(a.optLong("created_utc"), b.optLong("created_utc"));
            });
        }
        return children;
    }

    /** A {@code CommentForest} around finished trees. */
    static JSONObject forestOf(JSONArray trees, int commentCount, boolean hasNextPage) throws JSONException {
        return new JSONObject()
                .put("__typename", "CommentForest")
                .put("adEligibility", new JSONObject().put("adEligibility", "INELIGIBLE")
                        .put("expiresAt", JSONObject.NULL))
                .put("appliedSort", "CONFIDENCE")
                .put("pageInfo", new JSONObject().put("commentCount", commentCount)
                        .put("consistencyToken", JSONObject.NULL).put("hasNextPage", hasNextPage))
                .put("trees", trees);
    }

    /** Reddit's "more" row: a tap loads {@code cursor}, or opens the parent's own page when {@code tooDeep}. */
    static JSONObject moreTree(int count, int depth, String cursor, String parentId, boolean tooDeep)
            throws JSONException {
        return new JSONObject()
                .put("childCount", count)
                .put("depth", depth)
                .put("more", new JSONObject().put("count", count).put("cursor", cursor)
                        .put("isTooDeepForCount", tooDeep))
                .put("node", JSONObject.NULL)
                .put("parentId", orNull(parentId));
    }

    static void addTrees(JSONArray trees, Map<String, List<JSONObject>> children, String parentKey,
                         String parentId, int depth, int maxDepth, JSONObject post, Icons icons)
            throws JSONException {
        List<JSONObject> list = children.get(parentKey);
        if (list == null) return;
        if (depth > maxDepth) {
            trees.put(moreTree(list.size(), depth, "tbx_deep:" + parentKey, parentId, true));
            return;
        }
        for (JSONObject record : list) addTree(trees, children, record, parentId, depth, maxDepth, post, icons);
    }

    /** One comment and, depth-first, its replies. */
    static void addTree(JSONArray trees, Map<String, List<JSONObject>> children, JSONObject record, String parentId,
                        int depth, int maxDepth, JSONObject post, Icons icons) throws JSONException {
        JSONObject node = comment(record, post, icons);
        if (node == null) return;
        String id = node.getString("id");
        List<JSONObject> below = children.get(id);
        trees.put(new JSONObject()
                .put("childCount", below == null ? 0 : below.size())
                .put("depth", depth)
                .put("more", JSONObject.NULL)
                .put("node", node)
                .put("parentId", orNull(parentId)));
        addTrees(trees, children, id, id, depth + 1, maxDepth, post, icons);
    }

    /** {@code PostComments}' post wrapper around a forest. */
    static JSONObject commentsPage(JSONObject post, Where where, JSONObject forest) throws JSONException {
        String name = where != null && where.name != null && !where.name.isEmpty() ? where.name
                : post.optString("subreddit");
        String id = where != null && where.id != null ? where.id : post.optString("subreddit_id", "t5_0");
        return new JSONObject()
                .put("__typename", "SubredditPost")
                .put("commentCount", Math.max(post.optInt("num_comments"), forest.getJSONArray("trees").length()))
                .put("commentForest", forest)
                .put("id", fullname(post))
                .put("isLocked", true)
                .put("isNsfw", post.optBoolean("over_18"))
                .put("subreddit", new JSONObject()
                        .put("id", id)
                        .put("isQuarantined", false)
                        .put("moderation", new JSONObject().put("isShowCommentRemovalReasonPrompt", false))
                        .put("name", name)
                        .put("prefixedName", prefixed(name))
                        .put("tippingStatus", JSONObject.NULL))
                .put("title", post.optString("title"));
    }
}
