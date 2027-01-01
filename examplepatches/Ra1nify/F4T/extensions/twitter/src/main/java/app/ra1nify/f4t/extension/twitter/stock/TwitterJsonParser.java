package app.ra1nify.f4t.extension.twitter.stock;

import app.ra1nify.f4t.extension.twitter.CommunityModel;
import app.ra1nify.f4t.extension.twitter.ListModel;
import app.ra1nify.f4t.extension.twitter.TweetModel;
import app.ra1nify.f4t.extension.twitter.UserModel;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLDecoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

/** Parses GraphQL and REST JSON responses into Harpy DTOs. */
public final class TwitterJsonParser {

    private TwitterJsonParser() {
    }

    // ---- Users ----

    /** Parses a User or UserResults JSONObject into UserModel. */
    public static UserModel parseUser(JSONObject obj) {
        if (obj == null) return null;
        JSONObject u = unwrapUser(obj);
        if (u == null) return null;

        JSONObject core = u.optJSONObject("core");
        JSONObject legacy = u.optJSONObject("legacy");
        String screenName = firstNonEmpty(
                optStringSafe(core, "screen_name"),
                optStringSafe(legacy, "screen_name"),
                optStringSafe(u, "screen_name"));
        String name = firstNonEmpty(
                optStringSafe(core, "name"),
                optStringSafe(legacy, "name"),
                optStringSafe(u, "name"));
        if (screenName.isEmpty() && name.isEmpty()) return null;

        UserModel m = new UserModel();
        m.id = firstNonEmpty(
                optStringSafe(u, "rest_id"),
                optStringSafe(u, "id_str"),
                optStringSafe(u, "id"));
        m.screenName = screenName;
        m.name = name.isEmpty() ? screenName : name;

        JSONObject avatar = u.optJSONObject("avatar");
        m.avatarUrl = firstNonEmpty(
                optStringSafe(avatar, "image_url"),
                optStringSafe(legacy, "profile_image_url_https"));

        JSONObject banner = u.optJSONObject("banner");
        m.bannerUrl = firstNonEmpty(
                optStringSafe(banner, "image_url"),
                optStringSafe(legacy, "profile_banner_url"));

        JSONObject profileBio = u.optJSONObject("profile_bio");
        String rawBio = firstNonEmpty(
                optStringSafe(profileBio, "description"),
                optStringSafe(legacy, "description"));
        JSONObject bioEntities = profileBio != null ? profileBio.optJSONObject("entities") : null;
        JSONObject descEntities = bioEntities != null ? bioEntities.optJSONObject("description") : null;
        m.bio = expandTcoText(rawBio, descEntities != null ? descEntities.optJSONArray("urls") : null, null);

        long createdMs = core != null ? core.optLong("created_at_ms", 0L) : 0L;
        String legacyCreated = optStringSafe(legacy, "created_at");
        if (createdMs > 0L) {
            m.joinedText = formatJoined(createdMs);
        } else if (!legacyCreated.isEmpty()) {
            m.joinedText = trf1("parser.joined_fallback", "joined %s", legacyCreated);
        }

        JSONObject website = u.optJSONObject("website");
        String websiteUrl = optStringSafe(website, "url");
        if (bioEntities != null) {
            JSONObject urlEntitySet = bioEntities.optJSONObject("url");
            JSONArray urlArr = urlEntitySet != null ? urlEntitySet.optJSONArray("urls") : null;
            if (urlArr != null && urlArr.length() > 0) {
                JSONObject firstUrl = urlArr.optJSONObject(0);
                if (firstUrl != null) {
                    String expanded = optStringSafe(firstUrl, "expanded_url");
                    if (!expanded.isEmpty()) websiteUrl = expanded;
                }
            }
        }
        m.websiteUrl = websiteUrl;

        JSONObject counts = u.optJSONObject("relationship_counts");
        if (counts != null) {
            m.followersCount = counts.optLong("followers", -1L);
            m.followingCount = counts.optLong("following", -1L);
        } else if (legacy != null) {
            m.followersCount = legacy.optLong("followers_count", -1L);
            m.followingCount = legacy.optLong("friends_count", -1L);
        }

        JSONObject ver = u.optJSONObject("verification");
        if (ver != null) {
            m.verified = ver.optBoolean("is_blue_verified", false)
                    || ver.optBoolean("verified", false)
                    || ver.optBoolean("is_verified_organization", false);
        } else {
            m.verified = u.optBoolean("is_blue_verified", false);
        }

        JSONObject privacy = u.optJSONObject("privacy");
        m.isProtected = (privacy != null && privacy.optBoolean("protected", false))
                || (legacy != null && legacy.optBoolean("protected", false));

        JSONObject persp = u.optJSONObject("relationship_perspectives");
        if (persp != null) {
            m.following = persp.optBoolean("following", false);
            m.followedBy = persp.optBoolean("followed_by", false);
            m.muting = persp.optBoolean("muting", false);
            m.blocking = persp.optBoolean("blocking", false);
            m.blockedBy = persp.optBoolean("blocked_by", false);
        }
        // Reads legacy.want_retweets.
        if (legacy != null && legacy.has("want_retweets")) {
            m.wantRetweets = legacy.optBoolean("want_retweets", true);
        }
        m.followingRequested = u.optBoolean("follow_request_sent", false);
        return m;
    }

    private static JSONObject unwrapUser(JSONObject obj) {
        if (obj == null) return null;
        if (obj.has("user_result")) return unwrapUser(obj.optJSONObject("user_result"));
        if (obj.has("user_results")) return unwrapUser(obj.optJSONObject("user_results"));
        if (obj.has("result")) return unwrapUser(obj.optJSONObject("result"));
        String type = optStringSafe(obj, "__typename");
        if ("UserUnavailable".equals(type)) return null;
        return obj;
    }

    // ---- Tweets ----

    /** Parses a Tweet or TweetWithVisibilityResults JSONObject into TweetModel. */
    public static TweetModel parseTweet(JSONObject rawObj, String entryId, boolean promoted, boolean pinned) {
        JSONObject t = unwrapTweet(rawObj);
        if (t == null) return null;

        // Handle retweet wrapper.
        String retweeterName = "";
        String retweeterHandle = "";
        JSONObject legacy = t.optJSONObject("legacy");
        JSONObject reposted = legacy != null ? legacy.optJSONObject("repostedStatusResults") : null;
        if (reposted == null && legacy != null) {
            reposted = legacy.optJSONObject("retweeted_status_results");
        }
        if (reposted == null) reposted = t.optJSONObject("retweeted_status_results");
        if (reposted == null) reposted = t.optJSONObject("retweeted_post_results");
        if (reposted != null) {
            JSONObject innerTweet = unwrapTweet(reposted);
            if (innerTweet != null) {
                UserModel rtAuthor = parseUser(t.optJSONObject("core"));
                if (rtAuthor != null) {
                    retweeterName = rtAuthor.name;
                    retweeterHandle = rtAuthor.screenName;
                }
                t = innerTweet;
                legacy = t.optJSONObject("legacy");
            }
        }

        long tweetId = parseLongSafe(firstNonEmpty(
                optStringSafe(t, "rest_id"),
                optStringSafe(t, "id_str")));
        if (tweetId <= 0L) return null;

        TweetModel model = new TweetModel();
        model.tweetId = tweetId;
        model.entryId = entryId != null && !entryId.isEmpty() ? entryId : ("tweet-" + tweetId);
        model.promoted = promoted;
        model.pinned = pinned;
        model.retweeterName = retweeterName;
        model.retweeterHandle = retweeterHandle;

        // Author
        JSONObject coreObj = t.optJSONObject("core");
        UserModel author = parseUser(coreObj != null ? coreObj.optJSONObject("user_results") : null);
        if (author != null) {
            model.authorId = author.id;
            model.authorName = author.name;
            model.authorHandle = author.screenName;
            model.avatarUrl = author.avatarUrl;
            model.authorBannerUrl = author.bannerUrl;
            model.authorDescription = author.bio;
            model.authorJoined = author.joinedText;
            model.authorWebsite = author.websiteUrl;
            model.followingCount = author.followingCount;
            model.followersCount = author.followersCount;
            model.authorVerified = author.verified;
            model.authorProtected = author.isProtected;
        }

        // Text and detail entities.
        JSONObject details = t.optJSONObject("details");
        String fullText = "";
        JSONArray noteUrlEntities = null;
        JSONObject noteTweet = t.optJSONObject("note_tweet");
        if (noteTweet != null) {
            JSONObject ntr = noteTweet.optJSONObject("note_tweet_results");
            JSONObject ntrRes = ntr != null ? ntr.optJSONObject("result") : noteTweet.optJSONObject("result");
            if (ntrRes != null) {
                fullText = optStringSafe(ntrRes, "text");
                JSONObject noteEntities = ntrRes.optJSONObject("entity_set");
                if (noteEntities != null) {
                    noteUrlEntities = noteEntities.optJSONArray("urls");
                }
            }
        }
        if (fullText.isEmpty() && details != null) {
            fullText = optStringSafe(details, "full_text");
        }
        if (fullText.isEmpty() && legacy != null) {
            fullText = optStringSafe(legacy, "full_text");
        }

        if (details != null) {
            model.createdAtMs = details.optLong("created_at_ms", 0L);
        }

        // Parent reply id
        JSONObject replyTo = t.optJSONObject("reply_to_results");
        if (replyTo != null) {
            model.parentTweetId = parseLongSafe(optStringSafe(replyTo, "rest_id"));
        }

        // Counts
        JSONObject counts = t.optJSONObject("counts");
        if (counts != null) {
            model.replyCount = counts.optLong("reply_count", -1L);
            model.retweetCount = counts.optLong("retweet_count", -1L);
            model.likeCount = counts.optLong("favorite_count", -1L);
        } else if (legacy != null) {
            model.replyCount = legacy.optLong("reply_count", -1L);
            model.retweetCount = legacy.optLong("retweet_count", -1L);
            model.likeCount = legacy.optLong("favorite_count", -1L);
        }
        JSONObject views = t.optJSONObject("views");
        if (views != null) {
            model.viewCount = parseLongOrDefault(optStringSafe(views, "count"), -1L);
        }

        // Article attachment.
        JSONObject article = t.optJSONObject("article");
        JSONObject articleResult = article != null
                ? article.optJSONObject("article_results") : null;
        JSONObject articleEntity = articleResult != null
                ? articleResult.optJSONObject("result") : null;
        if (articleEntity != null) {
            model.articleRestId = optStringSafe(articleEntity, "rest_id");
            model.articleTitle = optStringSafe(articleEntity, "title");
            model.articlePreviewText = optStringSafe(articleEntity, "preview_text");
            model.articleCoverUrl = findFirstStringByKey(articleEntity, "original_img_url", 0);
            if (model.articleCoverUrl == null) model.articleCoverUrl = "";
        }

        // Community note.
        JSONObject bw = t.optJSONObject("birdwatch_pivot");
        if (bw == null && rawObj != null) bw = rawObj.optJSONObject("birdwatch_pivot");
        if (bw != null) {
            model.communityNoteTitle = optStringSafe(bw, "title");
            model.communityNoteShortTitle = optStringSafe(bw, "shorttitle");
            model.communityNoteStyle = optStringSafe(bw, "visual_style");
            JSONObject bwSub = bw.optJSONObject("subtitle");
            if (bwSub != null) {
                model.communityNoteSubtitle = optStringSafe(bwSub, "text");
            }
            String destUrl = optStringSafe(bw, "destination_url");
            if (destUrl.isEmpty()) {
                JSONObject cta = bw.optJSONObject("call_to_action");
                if (cta != null) destUrl = optStringSafe(cta, "destination_url");
            }
            model.communityNoteUrl = destUrl;
            JSONObject bwNote = bw.optJSONObject("note");
            if (bwNote != null) {
                model.communityNoteId = optStringSafe(bwNote, "rest_id");
            }
        }

        // Parse perspective flags.
        JSONObject persp = t.optJSONObject("perspective");
        if (persp != null) {
            model.liked = persp.optBoolean("favorited", false);
            model.retweeted = persp.optBoolean("retweeted", false);
            model.bookmarked = persp.optBoolean("bookmarked", false);
        } else if (legacy != null) {
            model.liked = legacy.optBoolean("favorited", false);
            model.retweeted = legacy.optBoolean("retweeted", false);
            model.bookmarked = legacy.optBoolean("bookmarked", false);
        }
        JSONObject downvotePersp = t.optJSONObject("downvote_perspective");
        if (downvotePersp != null) {
            model.downvoted = downvotePersp.optBoolean("is_downvoted", false);
        }
        model.sensitive = legacy != null && legacy.optBoolean("possibly_sensitive", false);

        // Media entities (ApiImage / ApiVideo / ApiGif)
        Set<String> stripTcoUrls = new HashSet<>();
        JSONArray mediaArr = t.optJSONArray("media_entities");
        if (mediaArr == null) mediaArr = t.optJSONArray("media_entities2");
        if (mediaArr == null && legacy != null) {
            JSONObject ext = legacy.optJSONObject("extended_entities");
            if (ext != null) mediaArr = ext.optJSONArray("media");
            if (mediaArr == null) {
                JSONObject ent = legacy.optJSONObject("entities");
                if (ent != null) mediaArr = ent.optJSONArray("media");
            }
        }
        if (mediaArr != null) {
            for (int i = 0; i < mediaArr.length(); i++) {
                JSONObject me = mediaArr.optJSONObject(i);
                if (me == null) continue;
                String tco = optStringSafe(me, "url");
                if (!tco.isEmpty()) stripTcoUrls.add(tco);
                TweetModel.MediaItem item = parseMediaEntity(me);
                if (item != null) {
                    model.mediaItems.add(item);
                    if (!item.previewUrl.isEmpty() && !model.mediaUrls.contains(item.previewUrl)) {
                        model.mediaUrls.add(item.previewUrl);
                    }
                }
            }
        }

        // Quoted tweet
        String quotedExpanded = "";
        long quotedId = 0L;
        JSONObject quotedRes = t.optJSONObject("quotedPostResults");
        if (quotedRes == null) quotedRes = t.optJSONObject("quoted_tweet_results");
        if (quotedRes != null) {
            TweetModel q = parseTweet(quotedRes, null, false, false);
            if (q != null && q.tweetId != model.tweetId) {
                model.quoted = q;
                quotedId = q.tweetId;
            }
            JSONObject qpl = legacy != null ? legacy.optJSONObject("quoted_status_permalink") : null;
            if (qpl == null) qpl = t.optJSONObject("quoted_status_permalink");
            if (qpl != null) {
                String qUrl = optStringSafe(qpl, "url");
                quotedExpanded = optStringSafe(qpl, "expanded");
                if (!qUrl.isEmpty()) {
                    stripTcoUrls.add(qUrl);
                } else if (!quotedExpanded.isEmpty()) {
                    stripTcoUrls.add(quotedExpanded);
                }
            }
        }

        // Expand t.co URLs & strip redundant media/quote t.co suffixes
        JSONArray topUrlEntities = t.optJSONArray("url_entities");
        JSONArray detailsUrlEntities = details != null ? details.optJSONArray("url_entities") : null;
        JSONArray legacyUrlEntities = null;
        if (legacy != null) {
            JSONObject ent = legacy.optJSONObject("entities");
            if (ent != null) legacyUrlEntities = ent.optJSONArray("urls");
        }
        JSONArray urlEntities = mergeJsonArrays(
                noteUrlEntities, topUrlEntities, detailsUrlEntities, legacyUrlEntities);
        if (urlEntities != null && (!quotedExpanded.isEmpty() || quotedId > 0L)) {
            String quotedSuffix = quotedId > 0L ? ("/status/" + quotedId) : "";
            String normQuotedExpanded = stripTrailingSlash(quotedExpanded);
            for (int i = 0; i < urlEntities.length(); i++) {
                JSONObject u = urlEntities.optJSONObject(i);
                if (u == null) continue;
                String shortUrl = optStringSafe(u, "url");
                String expanded = optStringSafe(u, "expanded_url");
                if (shortUrl.isEmpty() || expanded.isEmpty()) continue;
                String normExpanded = stripTrailingSlash(expanded);
                boolean matchesExpanded = !normQuotedExpanded.isEmpty()
                        && normExpanded.equalsIgnoreCase(normQuotedExpanded);
                boolean matchesId = !quotedSuffix.isEmpty()
                        && (normExpanded.endsWith(quotedSuffix)
                        || expanded.contains(quotedSuffix + "?"));
                if (matchesExpanded || matchesId) {
                    stripTcoUrls.add(shortUrl);
                }
            }
        }
        model.text = expandTcoText(fullText, urlEntities, stripTcoUrls);

        // Card (Poll or Link Preview)
        JSONObject card = t.optJSONObject("card");
        if (card != null) {
            parseCardInto(model, card, card.optJSONObject("legacy"));
        }

        return model;
    }

    private static JSONObject unwrapTweet(JSONObject obj) {
        if (obj == null) return null;
        if (obj.has("tweet_results")) return unwrapTweet(obj.optJSONObject("tweet_results"));
        if (obj.has("result")) return unwrapTweet(obj.optJSONObject("result"));
        String type = optStringSafe(obj, "__typename");
        if (("TweetWithVisibilityResults".equals(type) || "TweetPreviewDisplay".equals(type))
                && obj.has("tweet")) {
            return unwrapTweet(obj.optJSONObject("tweet"));
        }
        if ("TweetTombstone".equals(type) || "TweetUnavailable".equals(type)) return null;
        return obj;
    }

    private static TweetModel.MediaItem parseMediaEntity(JSONObject me) {
        if (me == null) return null;
        // GraphQL PostMediaFragment nests media_info inside media_results.result.media_info.
        JSONObject info = null;
        JSONObject mediaResults = me.optJSONObject("media_results");
        if (mediaResults != null) {
            JSONObject res = mediaResults.optJSONObject("result");
            if (res != null) {
                info = res.optJSONObject("media_info");
            }
        }
        if (info == null) info = me.optJSONObject("media_info");
        String altText = firstNonEmpty(
                optStringSafe(info, "alt_text"),
                optStringSafe(me, "ext_alt_text"));

        if (info != null) {
            String type = optStringSafe(info, "__typename");
            if ("ApiImage".equals(type)) {
                String url = firstNonEmpty(
                        optStringSafe(info, "original_img_url"),
                        optStringSafe(me, "media_url_https"));
                if (url.isEmpty()) return null;
                int w = info.optInt("original_img_width", 0);
                int h = info.optInt("original_img_height", 0);
                float ar = (w > 0 && h > 0) ? ((float) w / (float) h) : 0f;
                TweetModel.MediaItem item = new TweetModel.MediaItem(url, "image", url, 0L, ar);
                item.altText = altText;
                return item;
            }
            if ("ApiGif".equals(type) || "ApiVideo".equals(type)) {
                boolean isGif = "ApiGif".equals(type);
                JSONObject preview = info.optJSONObject("preview_image");
                String previewUrl = firstNonEmpty(
                        optStringSafe(preview, "original_img_url"),
                        optStringSafe(me, "media_url_https"));
                long durationMs = info.optLong("duration_millis", 0L);
                float ar = parseAspectRatio(info.optJSONObject("aspect_ratio"));
                Map<String, String> variants = new LinkedHashMap<>();
                String bestUrl = pickBestVariant(info.optJSONArray("variants"), variants, isGif);
                if (bestUrl.isEmpty() && previewUrl.isEmpty()) return null;
                if (previewUrl.isEmpty()) previewUrl = bestUrl;
                TweetModel.MediaItem item = new TweetModel.MediaItem(previewUrl,
                        isGif ? "gif" : "video", bestUrl, durationMs, ar, variants);
                item.altText = altText;
                return item;
            }
        }

        // Parse media entities.
        String legacyUrl = optStringSafe(me, "media_url_https");
        String legacyType = optStringSafe(me, "type");
        if (legacyUrl.isEmpty() && legacyType.isEmpty()) return null;
        if ("animated_gif".equals(legacyType) || "video".equals(legacyType)) {
            boolean isGif = "animated_gif".equals(legacyType);
            JSONObject vi = me.optJSONObject("video_info");
            long durationMs = vi != null ? vi.optLong("duration_millis", 0L) : 0L;
            float ar = parseLegacyAspectRatio(vi != null ? vi.optJSONArray("aspect_ratio") : null);
            Map<String, String> variants = new LinkedHashMap<>();
            String bestUrl = vi != null ? pickBestVariant(vi.optJSONArray("variants"), variants, isGif) : "";
            String previewUrl = !legacyUrl.isEmpty() ? legacyUrl : bestUrl;
            if (previewUrl.isEmpty()) return null;
            TweetModel.MediaItem item = new TweetModel.MediaItem(previewUrl,
                    isGif ? "gif" : "video", bestUrl, durationMs, ar, variants);
            item.altText = altText;
            return item;
        }
        if (!legacyUrl.isEmpty()) {
            JSONObject orig = me.optJSONObject("original_info");
            int w = orig != null ? orig.optInt("width", 0) : 0;
            int h = orig != null ? orig.optInt("height", 0) : 0;
            float ar = (w > 0 && h > 0) ? ((float) w / (float) h) : 0f;
            TweetModel.MediaItem item = new TweetModel.MediaItem(legacyUrl, "image", legacyUrl, 0L, ar);
            item.altText = altText;
            return item;
        }
        return null;
    }

    private static float parseLegacyAspectRatio(JSONArray arr) {
        if (arr == null || arr.length() < 2) return 0f;
        int w = arr.optInt(0, 0);
        int h = arr.optInt(1, 0);
        return (w > 0 && h > 0) ? ((float) w / (float) h) : 0f;
    }

    private static float parseAspectRatio(JSONObject ar) {
        if (ar == null) return 0f;
        int num = ar.optInt("numerator", 0);
        int den = ar.optInt("denominator", 0);
        return (num > 0 && den > 0) ? ((float) num / (float) den) : 0f;
    }

    private static String pickBestVariant(JSONArray arr, Map<String, String> outVariants,
                                          boolean preferLowest) {
        if (arr == null || arr.length() == 0) return "";
        List<JSONObject> mp4s = new ArrayList<>();
        String fallbackUrl = "";
        for (int i = 0; i < arr.length(); i++) {
            JSONObject v = arr.optJSONObject(i);
            if (v == null) continue;
            String url = optStringSafe(v, "url");
            if (url.isEmpty()) continue;
            if (fallbackUrl.isEmpty()) fallbackUrl = url;
            String ct = optStringSafe(v, "content_type");
            if (ct.contains("mp4") || url.contains(".mp4")) {
                mp4s.add(v);
            }
        }
        Collections.sort(mp4s, new Comparator<JSONObject>() {
            @Override
            public int compare(JSONObject a, JSONObject b) {
                return Integer.compare(b.optInt("bit_rate", 0), a.optInt("bit_rate", 0));
            }
        });
        for (int i = 0; i < mp4s.size(); i++) {
            JSONObject v = mp4s.get(i);
            int br = v.optInt("bit_rate", 0);
            String label = br > 0 ? ((br / 1000) + " kbps") : ("mp4 #" + (i + 1));
            outVariants.put(label, optStringSafe(v, "url"));
        }
        if (mp4s.isEmpty()) return fallbackUrl;
        if (preferLowest) {
            // Use smallest mp4 variant for autoplay GIFs.
            JSONObject lightest = null;
            int lightestBr = Integer.MAX_VALUE;
            for (JSONObject v : mp4s) {
                int br = v.optInt("bit_rate", 0);
                if (br > 0 && br < lightestBr) {
                    lightestBr = br;
                    lightest = v;
                }
            }
            if (lightest != null) return optStringSafe(lightest, "url");
        }
        return optStringSafe(mp4s.get(0), "url");
    }

    private static void parseCardInto(TweetModel model, JSONObject card, JSONObject legacyCard) {
        if (legacyCard == null) return;
        String cardName = firstNonEmpty(
                optStringSafe(card, "name"),
                optStringSafe(legacyCard, "name"));
        String cardUri = firstNonEmpty(
                optStringSafe(card, "url"),
                optStringSafe(card, "uri"),
                optStringSafe(legacyCard, "url"));
        JSONArray bindings = legacyCard.optJSONArray("binding_values");
        if (bindings == null || bindings.length() == 0) return;

        Map<String, String> vals = new LinkedHashMap<>();
        String thumbUrl = "";
        for (int i = 0; i < bindings.length(); i++) {
            JSONObject entry = bindings.optJSONObject(i);
            if (entry == null) continue;
            String key = optStringSafe(entry, "key");
            JSONObject val = entry.optJSONObject("value");
            if (key.isEmpty() || val == null) continue;
            if (!val.isNull("string_value")) {
                vals.put(key, optStringSafe(val, "string_value"));
            } else if (!val.isNull("boolean_value")) {
                vals.put(key, String.valueOf(val.optBoolean("boolean_value", false)));
            } else if (!val.isNull("integer_value")) {
                vals.put(key, String.valueOf(val.optLong("integer_value", 0L)));
            } else if (!val.isNull("double_value")) {
                vals.put(key, String.valueOf(val.optDouble("double_value", 0.0)));
            } else if (!val.isNull("image_value")) {
                JSONObject img = val.optJSONObject("image_value");
                if (img != null && thumbUrl.isEmpty()) {
                    thumbUrl = optStringSafe(img, "url");
                }
            }
        }

        if (cardName.contains("poll")) {
            TweetModel.Poll poll = new TweetModel.Poll();
            for (int c = 1; c <= 4; c++) {
                String label = vals.get("choice" + c + "_label");
                if (label == null || label.isEmpty()) continue;
                long votes = parseLongSafe(vals.get("choice" + c + "_count"));
                poll.choices.add(new TweetModel.PollChoice(label, votes));
            }
            if (!poll.choices.isEmpty()) {
                poll.cardUri = cardUri;
                poll.cardName = cardName;
                poll.ended = "true".equalsIgnoreCase(vals.get("counts_are_final"));
                String selected = vals.get("selected_choice");
                if (selected != null && !selected.isEmpty()) {
                    poll.selectedIndex = (int) parseLongSafe(selected) - 1;
                }
                if (poll.endTimeMs <= 0L) {
                    poll.endTimeMs = parseIsoUtcMs(vals.get("end_datetime_utc"));
                }
                if (poll.endTimeMs > 0L && poll.endTimeMs <= System.currentTimeMillis()) {
                    poll.ended = true;
                }
                model.poll = poll;
            }
            return;
        }

        String title = firstNonEmpty(vals.get("title"), "");
        String desc = firstNonEmpty(vals.get("description"), "");
        String cardUrl = firstNonEmpty(vals.get("card_url"), optStringSafe(legacyCard, "url"));
        if (!title.isEmpty() || !desc.isEmpty()) {
            model.previewTitle = title;
            model.previewDescription = desc;
            model.previewUrl = cardUrl;
            model.previewImageUrl = thumbUrl;
        }
    }

    // ---- Timeline Pages (Tweets / Users / Lists / Trends) ----

    public static BackendTypes.PageResult<TweetModel> parseTweetPage(JSONObject root, boolean hidePromoted) {
        List<TweetModel> out = new ArrayList<>();
        Set<Long> seenIds = new HashSet<>();
        Set<String> seenNotifIds = new HashSet<>();
        String[] cursors = new String[]{"", ""}; // [0]=bottom, [1]=top
        Map<String, JSONObject> feedbackMap = new LinkedHashMap<>();
        collectResponseFeedbackActions(root, feedbackMap, 0);
        List<JSONArray> instructionArrays = new ArrayList<>();
        collectInstructionArrays(root, instructionArrays, 0);

        for (JSONArray instructions : instructionArrays) {
            for (int i = 0; i < instructions.length(); i++) {
                JSONObject ins = instructions.optJSONObject(i);
                if (ins == null) continue;
                String type = firstNonEmpty(
                        optStringSafe(ins, "__typename"),
                        optStringSafe(ins, "type"));
                if ("TimelinePinEntry".equals(type)) {
                    extractTweetEntry(ins.optJSONObject("entry"), true, hidePromoted, out, seenIds, seenNotifIds, cursors, feedbackMap);
                } else if ("TimelineReplaceEntry".equals(type)) {
                    extractTweetEntry(ins.optJSONObject("entry"), false, hidePromoted, out, seenIds, seenNotifIds, cursors, feedbackMap);
                } else if ("TimelineAddEntries".equals(type)) {
                    JSONArray entries = ins.optJSONArray("entries");
                    if (entries != null) {
                        for (int j = 0; j < entries.length(); j++) {
                            extractTweetEntry(entries.optJSONObject(j), false, hidePromoted, out, seenIds, seenNotifIds, cursors, feedbackMap);
                        }
                    }
                } else if ("TimelineAddToModule".equals(type)) {
                    JSONArray items = ins.optJSONArray("moduleItems");
                    if (items == null) items = ins.optJSONArray("module_items");
                    if (items != null) {
                        for (int j = 0; j < items.length(); j++) {
                            extractTweetEntry(items.optJSONObject(j), false, hidePromoted, out, seenIds, seenNotifIds, cursors, feedbackMap);
                        }
                    }
                }
            }
        }
        return new BackendTypes.PageResult<>(out, cursors[0], cursors[1]);
    }

    private static void extractTweetEntry(JSONObject entry, boolean pinned, boolean hidePromoted,
                                          List<TweetModel> out, Set<Long> seenIds,
                                          Set<String> seenNotifIds, String[] cursors,
                                          Map<String, JSONObject> feedbackMap) {
        if (entry == null) return;
        String entryId = firstNonEmpty(
                optStringSafe(entry, "entryId"),
                optStringSafe(entry, "entry_id"));
        JSONObject content = entry.optJSONObject("content");
        if (content == null) content = entry.optJSONObject("item");
        if (content == null) return;

        String cType = optStringSafe(content, "__typename");
        if ("TimelineTimelineCursor".equals(cType) || content.has("cursor_type") || content.has("cursorType")) {
            recordCursor(content, cursors);
            return;
        }
        if ("TimelineTimelineModule".equals(cType) || content.has("items")) {
            JSONArray items = content.optJSONArray("items");
            if (items != null) {
                for (int i = 0; i < items.length(); i++) {
                    extractTweetEntry(items.optJSONObject(i), false, hidePromoted, out, seenIds, seenNotifIds, cursors, feedbackMap);
                }
            }
            return;
        }
        JSONObject itemContent = content.optJSONObject("itemContent");
        if (itemContent == null) itemContent = content.optJSONObject("item_content");
        if (itemContent == null) itemContent = content.optJSONObject("content");
        if (itemContent == null) itemContent = content;

        String icType = optStringSafe(itemContent, "__typename");
        if ("TimelineTimelineCursor".equals(icType) || itemContent.has("cursor_type")
                || itemContent.has("cursorType")) {
            recordCursor(itemContent, cursors);
            return;
        }
        boolean promoted = itemContent.optJSONObject("promoted_metadata") != null
                || itemContent.optJSONObject("promotedMetadata") != null
                || entryId.startsWith("promoted-");
        if (promoted && hidePromoted) return;

        if ("TimelineNotificationFragment".equals(icType)
                || itemContent.has("rich_message")
                || (itemContent.has("icon") && itemContent.has("template"))) {
            parseNotificationEntry(itemContent, entryId, pinned, out, seenIds, seenNotifIds);
            return;
        }

        JSONObject tweetResults = itemContent.optJSONObject("tweet_results");
        if (tweetResults == null) tweetResults = itemContent.optJSONObject("post_results");
        if (tweetResults != null) {
            TweetModel parsed = parseTweet(tweetResults, entryId, promoted, pinned);
            if (parsed != null && seenIds.add(parsed.tweetId)) {
                applyNegativeFeedback(parsed, entry, content, itemContent, feedbackMap);
                out.add(parsed);
            }
            return;
        }
        JSONArray targetTweets = itemContent.optJSONArray("target_tweets_results");
        if (targetTweets != null) {
            for (int i = 0; i < targetTweets.length(); i++) {
                TweetModel parsed = parseTweet(
                        targetTweets.optJSONObject(i), entryId, promoted, pinned);
                if (parsed != null && seenIds.add(parsed.tweetId)) {
                    applyNegativeFeedback(parsed, entry, content, itemContent, feedbackMap);
                    out.add(parsed);
                }
            }
        }
    }

    private static void collectResponseFeedbackActions(Object node, Map<String, JSONObject> out, int depth) {
        if (node == null || depth > 32) return;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            JSONObject respObjs = obj.optJSONObject("responseObjects");
            if (respObjs == null) respObjs = obj.optJSONObject("response_objects");
            if (respObjs != null) {
                Object actions = respObjs.opt("feedbackActions");
                if (actions == null) actions = respObjs.opt("feedback_actions");
                putFeedbackActionsIntoMap(actions, out);
            }
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if ("instructions".equals(k) || "responseObjects".equals(k) || "response_objects".equals(k)) {
                    continue;
                }
                Object child = obj.opt(k);
                if (child instanceof JSONObject || child instanceof JSONArray) {
                    collectResponseFeedbackActions(child, out, depth + 1);
                }
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                collectResponseFeedbackActions(arr.opt(i), out, depth + 1);
            }
        }
    }

    private static void putFeedbackActionsIntoMap(Object actions, Map<String, JSONObject> out) {
        if (actions instanceof JSONArray) {
            JSONArray arr = (JSONArray) actions;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject item = arr.optJSONObject(i);
                if (item == null) continue;
                String key = optStringSafe(item, "key");
                if (key.isEmpty()) continue;
                JSONObject value = item.optJSONObject("value");
                out.put(key, value != null ? value : item);
            }
        } else if (actions instanceof JSONObject) {
            JSONObject mapObj = (JSONObject) actions;
            Iterator<String> keys = mapObj.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                JSONObject item = mapObj.optJSONObject(key);
                if (item == null) continue;
                JSONObject value = item.optJSONObject("value");
                out.put(key, value != null ? value : item);
            }
        }
    }

    private static void applyNegativeFeedback(TweetModel tweet, JSONObject entry, JSONObject content,
                                              JSONObject itemContent, Map<String, JSONObject> feedbackMap) {
        if (tweet == null) return;
        JSONObject[] sources = new JSONObject[]{itemContent, content, entry};
        for (int i = 0; i < sources.length; i++) {
            JSONObject src = sources[i];
            if (src == null) continue;
            JSONObject info = src.optJSONObject("feedbackInfo");
            if (info == null) info = src.optJSONObject("feedback_info");
            if (info != null) {
                String fallbackMeta = firstNonEmpty(
                        optStringSafe(info, "feedbackMetadata"),
                        optStringSafe(info, "feedback_metadata"));
                JSONArray keysArr = info.optJSONArray("feedbackKeys");
                if (keysArr == null) keysArr = info.optJSONArray("feedback_keys");
                if (keysArr != null) {
                    scanFeedbackEntries(tweet, keysArr, fallbackMeta, feedbackMap, new HashSet<String>(), 0);
                }
                JSONArray infoActions = info.optJSONArray("feedbackActions");
                if (infoActions == null) infoActions = info.optJSONArray("feedback_actions");
                if (infoActions != null) {
                    scanFeedbackEntries(tweet, infoActions, fallbackMeta, feedbackMap, new HashSet<String>(), 0);
                }
            }
            JSONArray directActions = src.optJSONArray("feedbackActions");
            if (directActions == null) directActions = src.optJSONArray("feedback_actions");
            if (directActions != null) {
                scanFeedbackEntries(tweet, directActions, "", feedbackMap, new HashSet<String>(), 0);
            }
            if (hasAllFeedbackFields(tweet)) return;
        }
    }

    private static void scanFeedbackEntries(TweetModel tweet, JSONArray arr, String fallbackMeta,
                                            Map<String, JSONObject> feedbackMap,
                                            Set<String> visitedKeys, int depth) {
        if (arr == null || depth > 2) return;
        for (int i = 0; i < arr.length(); i++) {
            Object raw = arr.opt(i);
            if (raw instanceof String) {
                String key = (String) raw;
                if (key.isEmpty() || !visitedKeys.add(key)) continue;
                JSONObject resolved = feedbackMap != null ? feedbackMap.get(key) : null;
                if (resolved != null) {
                    inspectFeedbackObject(tweet, key, resolved, fallbackMeta, feedbackMap, visitedKeys, depth);
                }
            } else if (raw instanceof JSONObject) {
                JSONObject obj = (JSONObject) raw;
                String key = optStringSafe(obj, "key");
                JSONObject value = obj.optJSONObject("value");
                JSONObject candidate = value != null ? value : obj;
                if (!key.isEmpty() && !hasFeedbackPayload(candidate) && feedbackMap != null) {
                    JSONObject resolved = feedbackMap.get(key);
                    if (resolved != null) candidate = resolved;
                }
                if (!key.isEmpty() && !visitedKeys.add(key)) continue;
                inspectFeedbackObject(tweet, key, candidate, fallbackMeta, feedbackMap, visitedKeys, depth);
            }
            if (hasAllFeedbackFields(tweet)) return;
        }
    }

    private static void inspectFeedbackObject(TweetModel tweet, String lookupKey, JSONObject action,
                                              String fallbackMeta, Map<String, JSONObject> feedbackMap,
                                              Set<String> visitedKeys, int depth) {
        if (action == null) return;
        String type = firstNonEmpty(
                optStringSafe(action, "feedbackType"),
                optStringSafe(action, "feedback_type"));
        String actionKey = firstNonEmpty(
                optStringSafe(action, "key"),
                optStringSafe(action, "actionKey"),
                optStringSafe(action, "action_key"),
                optStringSafe(action, "name"),
                optStringSafe(action, "__typename"),
                lookupKey);
        if (isNegativeFeedbackMatch(type) || isNegativeFeedbackMatch(actionKey)
                || isNegativeFeedbackMatch(lookupKey)) {
            String encoded = firstNonEmpty(
                    optStringSafe(action, "encodedFeedbackRequest"),
                    optStringSafe(action, "encoded_feedback_request"));
            String url = firstNonEmpty(
                    optStringSafe(action, "feedbackUrl"),
                    optStringSafe(action, "feedback_url"));
            String meta = firstNonEmpty(
                    optStringSafe(action, "feedbackMetadata"),
                    optStringSafe(action, "feedback_metadata"),
                    fallbackMeta);
            if (tweet.notInterestedFeedbackEncoded.isEmpty() && !encoded.isEmpty()) {
                tweet.notInterestedFeedbackEncoded = encoded;
            }
            if (tweet.notInterestedFeedbackUrl.isEmpty() && !url.isEmpty()) {
                tweet.notInterestedFeedbackUrl = url;
            }
            if (tweet.notInterestedFeedbackMetadata.isEmpty() && !meta.isEmpty()) {
                tweet.notInterestedFeedbackMetadata = meta;
            }
        }
        JSONArray childKeys = action.optJSONArray("childKeys");
        if (childKeys == null) childKeys = action.optJSONArray("child_keys");
        if (childKeys != null && !hasAllFeedbackFields(tweet)) {
            String nestedMeta = firstNonEmpty(
                    optStringSafe(action, "feedbackMetadata"),
                    optStringSafe(action, "feedback_metadata"),
                    fallbackMeta);
            scanFeedbackEntries(tweet, childKeys, nestedMeta, feedbackMap, visitedKeys, depth + 1);
        }
    }

    private static boolean hasFeedbackPayload(JSONObject obj) {
        if (obj == null) return false;
        return obj.has("feedbackType") || obj.has("feedback_type")
                || obj.has("encodedFeedbackRequest") || obj.has("encoded_feedback_request")
                || obj.has("feedbackUrl") || obj.has("feedback_url")
                || obj.has("feedbackMetadata") || obj.has("feedback_metadata")
                || obj.has("childKeys") || obj.has("child_keys");
    }

    private static boolean hasAllFeedbackFields(TweetModel tweet) {
        return !tweet.notInterestedFeedbackEncoded.isEmpty()
                && !tweet.notInterestedFeedbackUrl.isEmpty()
                && !tweet.notInterestedFeedbackMetadata.isEmpty();
    }

    private static boolean isNegativeFeedbackMatch(String candidate) {
        if (candidate == null || candidate.isEmpty()) return false;
        String norm = candidate.toLowerCase(Locale.ROOT).replace("_", "").replace("-", "");
        return norm.contains("dontlike")
                || norm.contains("notinterested")
                || norm.contains("showless")
                || norm.contains("seefewer");
    }

    private static void parseNotificationEntry(JSONObject itemContent, String entryId,
                                               boolean pinned, List<TweetModel> out,
                                               Set<Long> seenIds, Set<String> seenNotifIds) {
        if (itemContent == null) return;
        String notifId = firstNonEmpty(optStringSafe(itemContent, "id"), entryId);
        String message = "";
        Object rich = itemContent.opt("rich_message");
        if (rich instanceof JSONObject) {
            message = optStringSafe((JSONObject) rich, "text");
        } else if (rich instanceof String) {
            message = (String) rich;
        }
        String context = "";
        JSONObject social = itemContent.optJSONObject("social_context");
        if (social != null) context = optStringSafe(social, "text");
        String icon = optStringSafe(itemContent, "icon");
        if (icon.isEmpty()) {
            JSONObject iconObj = itemContent.optJSONObject("icon");
            if (iconObj != null) {
                icon = firstNonEmpty(optStringSafe(iconObj, "icon_type"),
                        optStringSafe(iconObj, "__typename"));
            }
        }
        String url = "";
        Object urlObj = itemContent.opt("url");
        if (urlObj instanceof JSONObject) {
            JSONObject u = (JSONObject) urlObj;
            url = firstNonEmpty(optStringSafe(u, "url"), optStringSafe(u, "expanded_url"));
            if (url.isEmpty()) {
                JSONObject opts = u.optJSONObject("urt_endpoint_options");
                if (opts != null) url = optStringSafe(opts, "url");
            }
        } else if (urlObj instanceof String) {
            url = (String) urlObj;
        }
        long ts = parseLongSafe(optStringSafe(itemContent, "timestamp_ms"));
        if (ts <= 0L) {
            Object rawTs = itemContent.opt("timestamp_ms");
            if (rawTs instanceof Number) ts = ((Number) rawTs).longValue();
        }
        ts = normalizeEpochMs(ts);

        // Dedup notifications by notification id.
        String notifKey = !notifId.isEmpty() ? notifId
                : (!entryId.isEmpty() ? ("entry:" + entryId) : "");
        if (!notifKey.isEmpty() && !seenNotifIds.add(notifKey)) return;

        TweetModel target = null;
        JSONArray targetTweets = itemContent.optJSONArray("target_tweets_results");
        if (targetTweets != null) {
            for (int i = 0; i < targetTweets.length(); i++) {
                TweetModel parsed = parseTweet(
                        targetTweets.optJSONObject(i), entryId, false, pinned);
                if (parsed != null) {
                    target = parsed;
                    break;
                }
            }
        }
        // Drop fully empty rows.
        if (target == null && message.isEmpty() && context.isEmpty()
                && icon.isEmpty() && url.isEmpty()) {
            return;
        }
        if (target == null) {
            target = new TweetModel();
            target.entryId = !entryId.isEmpty() ? entryId : ("notif-" + notifId);
        } else {
            // Record copied tweet ids.
            seenIds.add(target.tweetId);
        }
        if (message.isEmpty() && context.isEmpty()) {
            message = tr1("notif.new_activity", "new activity");
        }
        target.isNotification = true;
        target.notificationId = notifId;
        target.notificationMessage = message;
        target.notificationContext = context;
        target.notificationIcon = icon;
        target.notificationUrl = url;
        target.notificationTimestampMs = ts > 0L ? ts : target.createdAtMs;
        if (target.createdAtMs <= 0L && target.notificationTimestampMs > 0L) {
            target.createdAtMs = target.notificationTimestampMs;
        }
        out.add(target);
    }

    public static BackendTypes.PageResult<UserModel> parseUserPage(JSONObject root) {
        List<UserModel> out = new ArrayList<>();
        Set<String> seenIds = new HashSet<>();
        String[] cursors = new String[]{"", ""};
        List<JSONArray> instructionArrays = new ArrayList<>();
        collectInstructionArrays(root, instructionArrays, 0);

        for (JSONArray instructions : instructionArrays) {
            for (int i = 0; i < instructions.length(); i++) {
                JSONObject ins = instructions.optJSONObject(i);
                if (ins == null) continue;
                String type = firstNonEmpty(
                        optStringSafe(ins, "__typename"),
                        optStringSafe(ins, "type"));
                if ("TimelineReplaceEntry".equals(type) || "TimelinePinEntry".equals(type)) {
                    extractUserEntry(ins.optJSONObject("entry"), out, seenIds, cursors);
                    continue;
                }
                JSONArray entries = ins.optJSONArray("entries");
                if (entries == null) entries = ins.optJSONArray("moduleItems");
                if (entries == null) entries = ins.optJSONArray("module_items");
                if (entries == null) continue;
                for (int j = 0; j < entries.length(); j++) {
                    extractUserEntry(entries.optJSONObject(j), out, seenIds, cursors);
                }
            }
        }
        return new BackendTypes.PageResult<>(out, cursors[0], cursors[1]);
    }

    private static void extractUserEntry(JSONObject entry, List<UserModel> out,
                                         Set<String> seenIds, String[] cursors) {
        if (entry == null) return;
        JSONObject content = entry.optJSONObject("content");
        if (content == null) content = entry.optJSONObject("item");
        if (content == null) return;
        String cType = optStringSafe(content, "__typename");
        if ("TimelineTimelineCursor".equals(cType) || content.has("cursor_type") || content.has("cursorType")) {
            recordCursor(content, cursors);
            return;
        }
        if ("TimelineTimelineModule".equals(cType) || content.has("items") || content.has("module_items")) {
            JSONArray items = content.optJSONArray("items");
            if (items == null) items = content.optJSONArray("module_items");
            if (items != null) {
                for (int i = 0; i < items.length(); i++) {
                    extractUserEntry(items.optJSONObject(i), out, seenIds, cursors);
                }
            }
            return;
        }
        JSONObject ic = content.optJSONObject("itemContent");
        if (ic == null) ic = content.optJSONObject("item_content");
        if (ic == null) ic = content.optJSONObject("content");
        if (ic == null) ic = content;
        String icType = optStringSafe(ic, "__typename");
        if ("TimelineTimelineCursor".equals(icType) || ic.has("cursor_type") || ic.has("cursorType")) {
            recordCursor(ic, cursors);
            return;
        }
        JSONObject userResults = ic.optJSONObject("user_results");
        if (userResults == null) return;
        UserModel u = parseUser(userResults);
        if (u != null) {
            String key = !u.id.isEmpty() ? u.id : u.screenName.toLowerCase(Locale.ROOT);
            if (seenIds.add(key)) out.add(u);
        }
    }

    /** Parses GetUserProfilesByIds (data.user_results_by_rest_ids array of UserResults). */
    public static List<UserModel> parseUsersByRestIds(JSONObject root) {
        List<UserModel> out = new ArrayList<>();
        if (root == null) return out;
        JSONObject data = root.optJSONObject("data");
        JSONArray arr = data != null ? data.optJSONArray("user_results_by_rest_ids") : null;
        if (arr == null) return out;
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < arr.length(); i++) {
            UserModel u = parseUser(arr.optJSONObject(i));
            if (u == null) continue;
            String key = !u.id.isEmpty() ? u.id : u.screenName.toLowerCase(Locale.ROOT);
            if (seen.add(key)) out.add(u);
        }
        return out;
    }

    /** Parses a bare XListFragment object (GetXListById data.list). */
    public static ListModel parseListObject(JSONObject obj) {
        if (obj == null) return null;
        String id = firstNonEmpty(
                optStringSafe(obj, "rest_id"),
                optStringSafe(obj, "id_str"),
                optStringSafe(obj, "id"));
        if (id.isEmpty()) return null;
        ListModel m = new ListModel();
        m.id = id;
        String name = optStringSafe(obj, "name");
        m.name = name.isEmpty() ? tr1("parser.list_fallback", "list") : name;
        // Parse list banner media.
        m.bannerUrl = firstNonEmpty(
                extractCommunityBannerUrl(obj.optJSONObject("banner_media_results")),
                extractCommunityBannerUrl(obj.optJSONObject("custom_banner_media_results")),
                extractCommunityBannerUrl(obj.optJSONObject("default_banner_media_results")));
        m.description = optStringSafe(obj, "description");
        m.memberCount = obj.optInt("member_count", -1);
        m.subscriberCount = obj.optInt("subscriber_count", -1);
        String accessibility = firstNonEmpty(
                optStringSafe(obj, "accessibility"),
                optStringSafe(obj, "mode"));
        m.isPrivate = "Private".equalsIgnoreCase(accessibility);
        m.isOwned = obj.optBoolean("is_owner", false) || obj.optBoolean("is_owned", false);
        m.following = obj.optBoolean("following", false);
        m.muted = obj.optBoolean("muting", false);
        JSONObject ownerObj = obj.optJSONObject("owner_results");
        if (ownerObj == null) ownerObj = obj.optJSONObject("user_results");
        UserModel owner = parseUser(ownerObj);
        if (owner != null) m.ownerHandle = owner.screenName;
        return m;
    }

    public static BackendTypes.PageResult<ListModel> parseListPage(JSONObject root) {
        List<ListModel> out = new ArrayList<>();
        Set<String> seenIds = new HashSet<>();
        String[] cursors = new String[]{"", ""};
        List<JSONArray> instructionArrays = new ArrayList<>();
        collectInstructionArrays(root, instructionArrays, 0);

        for (JSONArray instructions : instructionArrays) {
            for (int i = 0; i < instructions.length(); i++) {
                JSONObject ins = instructions.optJSONObject(i);
                if (ins == null) continue;
                String type = firstNonEmpty(
                        optStringSafe(ins, "__typename"),
                        optStringSafe(ins, "type"));
                if ("TimelineReplaceEntry".equals(type) || "TimelinePinEntry".equals(type)) {
                    extractListEntry(ins.optJSONObject("entry"), out, seenIds, cursors);
                    continue;
                }
                JSONArray entries = ins.optJSONArray("entries");
                if (entries == null) entries = ins.optJSONArray("moduleItems");
                if (entries == null) entries = ins.optJSONArray("module_items");
                if (entries == null) continue;
                for (int j = 0; j < entries.length(); j++) {
                    extractListEntry(entries.optJSONObject(j), out, seenIds, cursors);
                }
            }
        }
        return new BackendTypes.PageResult<>(out, cursors[0], cursors[1]);
    }

    private static void extractListEntry(JSONObject entry, List<ListModel> out,
                                         Set<String> seenIds, String[] cursors) {
        if (entry == null) return;
        JSONObject content = entry.optJSONObject("content");
        if (content == null) content = entry.optJSONObject("item");
        if (content == null) return;
        String cType = optStringSafe(content, "__typename");
        if ("TimelineTimelineCursor".equals(cType) || content.has("cursor_type") || content.has("cursorType")) {
            recordCursor(content, cursors);
            return;
        }
        if ("TimelineTimelineModule".equals(cType) || content.has("items")
                || content.has("module_items") || content.has("moduleItems")) {
            JSONArray items = content.optJSONArray("items");
            if (items == null) items = content.optJSONArray("module_items");
            if (items == null) items = content.optJSONArray("moduleItems");
            if (items != null) {
                for (int i = 0; i < items.length(); i++) {
                    extractListEntry(items.optJSONObject(i), out, seenIds, cursors);
                }
            }
            return;
        }
        JSONObject ic = content.optJSONObject("itemContent");
        if (ic == null) ic = content.optJSONObject("item_content");
        if (ic == null) ic = content.optJSONObject("content");
        if (ic == null) ic = content;
        String icType = optStringSafe(ic, "__typename");
        if ("TimelineTimelineCursor".equals(icType) || ic.has("cursor_type") || ic.has("cursorType")) {
            recordCursor(ic, cursors);
            return;
        }
        JSONObject listObj = ic.optJSONObject("list");
        if (listObj == null) return;
        ListModel m = parseListObject(listObj);
        if (m == null || !seenIds.add(m.id)) return;
        out.add(m);
    }

    public static List<BackendTypes.TrendItem> parseTrends(JSONObject root) {
        List<BackendTypes.TrendItem> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        collectTrendsRecursive(root, out, seen, 0);
        return out;
    }

    /** Parses /1.1/trends/place.json (top-level array, first element holds trends). */
    public static List<BackendTypes.TrendItem> parsePlaceTrends(String rawBody) {
        List<BackendTypes.TrendItem> out = new ArrayList<>();
        if (rawBody == null) return out;
        try {
            JSONArray root = new JSONArray(rawBody);
            if (root.length() == 0) return out;
            JSONArray trends = root.optJSONObject(0) != null
                    ? root.optJSONObject(0).optJSONArray("trends") : null;
            if (trends == null) return out;
            Set<String> seen = new HashSet<>();
            for (int i = 0; i < trends.length(); i++) {
                JSONObject trend = trends.optJSONObject(i);
                if (trend == null) continue;
                String name = optStringSafe(trend, "name").trim();
                if (name.isEmpty() || !seen.add(name.toLowerCase(Locale.ROOT))) continue;
                String rawQuery = optStringSafe(trend, "query").trim();
                String query = rawQuery.isEmpty() ? name : decodeQueryComponent(rawQuery);
                out.add(new BackendTypes.TrendItem(name, query.isEmpty() ? name : query, "", ""));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void collectTrendsRecursive(Object node, List<BackendTypes.TrendItem> out, Set<String> seen, int depth) {
        if (depth > 64) return;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            String type = optStringSafe(obj, "__typename");
            if ("TimelineTrend".equals(type) || obj.has("is_ai_trend")
                    || (obj.has("name") && obj.has("trend_url"))
                    || (obj.has("name") && obj.has("rank") && obj.has("url"))) {
                String name = optStringSafe(obj, "name").trim();
                if (!name.isEmpty() && seen.add(name.toLowerCase(Locale.ROOT))) {
                    JSONObject meta = obj.optJSONObject("trend_metadata");
                    String domain = firstNonEmpty(
                            optStringSafe(meta, "domain_context"),
                            optStringSafe(obj, "domain_context"));
                    String metaDesc = firstNonEmpty(
                            optStringSafe(meta, "meta_description"),
                            optStringSafe(obj, "description"));
                    BackendTypes.TrendItem item =
                            new BackendTypes.TrendItem(name, name, domain, metaDesc);
                    fillTrendIds(item, obj);
                    out.add(item);
                }
            }
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                collectTrendsRecursive(obj.opt(keys.next()), out, seen, depth + 1);
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                collectTrendsRecursive(arr.opt(i), out, seen, depth + 1);
            }
        }
    }

    // Parse trend timeline reference.
    private static void fillTrendIds(BackendTypes.TrendItem item, JSONObject obj) {
        if (item == null || obj == null) return;
        item.aiTrend = obj.optBoolean("is_ai_trend", false)
                || obj.optBoolean("isAiTrend", false);

        JSONObject apiUrl = trendApiUrl(obj);
        JSONObject urt = apiUrl != null ? apiUrl.optJSONObject("urt_endpoint_options") : null;
        if (urt == null) urt = obj.optJSONObject("urt_endpoint_options");

        String landingId = "";
        String trendId = "";
        if (urt != null) {
            JSONObject timeline = urt.optJSONObject("timeline");
            if (timeline != null) landingId = optStringSafe(timeline, "id");
            if (landingId.isEmpty()) {
                landingId = trendRequestParam(urt, "timeline_id", "timelineId");
            }
            trendId = trendRequestParam(urt,
                    "trend_id", "trendId", "rest_id", "topic_id");
        }
        if (landingId.isEmpty()) {
            landingId = firstNonEmpty(
                    optStringSafe(obj, "landing_timeline_id"),
                    optStringSafe(obj, "landingTimelineId"));
        }
        String trendUrl = trendUrlString(apiUrl, obj);
        if (trendId.isEmpty()) {
            trendId = trendUrlParam(trendUrl,
                    "trend_id", "trendId", "rest_id", "topic_id");
        }
        if (trendId.isEmpty()) {
            trendId = firstNonEmpty(
                    optStringSafe(obj, "trend_id"),
                    optStringSafe(obj, "trendId"),
                    optStringSafe(obj, "rest_id"));
        }
        item.landingTimelineId = landingId;
        item.trendId = trendId;
    }

    private static JSONObject trendApiUrl(JSONObject obj) {
        Object urlObj = obj.opt("url");
        if (!(urlObj instanceof JSONObject)) return null;
        JSONObject url = (JSONObject) urlObj;
        JSONObject nested = url.optJSONObject("api_timeline_url");
        if (nested == null) nested = url.optJSONObject("apiTimelineUrl");
        return nested != null ? nested : url;
    }

    private static String trendUrlString(JSONObject apiUrl, JSONObject obj) {
        String value = firstNonEmpty(
                optStringSafe(apiUrl, "expanded_url"),
                optStringSafe(apiUrl, "url"),
                optStringSafe(obj, "trend_url"));
        if (!value.isEmpty()) return value;
        Object urlObj = obj.opt("url");
        return urlObj instanceof String ? (String) urlObj : "";
    }

    private static String trendRequestParam(JSONObject urt, String... keys) {
        JSONArray params = urt.optJSONArray("request_params");
        if (params == null) return "";
        for (int i = 0; i < params.length(); i++) {
            JSONObject param = params.optJSONObject(i);
            if (param == null) continue;
            String key = optStringSafe(param, "key");
            for (int j = 0; j < keys.length; j++) {
                if (keys[j].equals(key)) {
                    String value = optStringSafe(param, "value");
                    if (!value.isEmpty()) return value;
                }
            }
        }
        return "";
    }

    private static String trendUrlParam(String url, String... keys) {
        if (url == null || url.isEmpty()) return "";
        for (int j = 0; j < keys.length; j++) {
            String marker = keys[j] + "=";
            int at = url.indexOf(marker);
            if (at < 0) continue;
            int start = at + marker.length();
            int end = url.length();
            for (int i = start; i < url.length(); i++) {
                char c = url.charAt(i);
                if (c == '&' || c == '#' || c == ' ' || c == '"') {
                    end = i;
                    break;
                }
            }
            String value = url.substring(start, end).trim();
            if (!value.isEmpty()) return decodeQueryComponent(value);
        }
        return "";
    }

    // ---- Account Settings & Translation ----

    public static BackendTypes.AccountSettings parseAccountSettings(JSONObject json) {
        BackendTypes.AccountSettings s = new BackendTypes.AccountSettings();
        if (json == null) return s;
        s.screenName = optStringSafe(json, "screen_name");
        s.language = optStringSafe(json, "language");
        s.countryCode = optStringSafe(json, "country_code");
        s.isProtected = json.optBoolean("protected", false);
        s.displaySensitiveMedia = json.optBoolean("display_sensitive_media", false);
        s.discoverableByEmail = json.optBoolean("discoverable_by_email", false);
        s.discoverableByPhone = json.optBoolean("discoverable_by_mobile_phone", false);
        s.allowAdsPersonalization = json.optBoolean("allow_ads_personalization", false);
        s.allowLocationHistory = json.optBoolean("allow_location_history_personalization", false);
        s.allowDmsFrom = optStringSafe(json, "allow_dms_from");
        s.dmReceiptSetting = optStringSafe(json, "dm_receipt_setting");
        s.allowMediaTagging = optStringSafe(json, "allow_media_tagging");
        s.universalQualityFiltering = "enabled".equalsIgnoreCase(
                optStringSafe(json, "universal_quality_filtering_enabled"));
        s.nsfwUser = json.optBoolean("nsfw_user", false);
        s.allowSharingDataForThirdParty =
                json.optBoolean("allow_sharing_data_for_third_party_personalization", false);
        s.allowLoggedOutDevicePersonalization =
                json.optBoolean("allow_logged_out_device_personalization", false);
        s.altTextComposeEnabled = json.optBoolean("alt_text_compose_enabled", false);
        s.protectPasswordReset = json.optBoolean("protect_password_reset", false);
        JSONArray ssoArr = json.optJSONArray("ext_sso_connections");
        if (ssoArr != null) {
            for (int i = 0; i < ssoArr.length(); i++) {
                JSONObject item = ssoArr.optJSONObject(i);
                if (item == null) continue;
                String provider = optStringSafe(item, "sso_provider");
                if (provider.isEmpty()) continue;
                String idHash = optStringSafe(item, "sso_id_hash");
                s.ssoConnections.add(new BackendTypes.SsoConnectionItem(provider, idHash));
            }
        }
        return s;
    }

    public static BackendTypes.AccountEmailPhoneInfo parseEmailPhoneInfo(JSONObject json) {
        BackendTypes.AccountEmailPhoneInfo info = new BackendTypes.AccountEmailPhoneInfo();
        if (json == null) return info;
        JSONArray emails = json.optJSONArray("emails");
        if (emails != null) {
            String firstEmail = "";
            boolean firstVerified = false;
            for (int i = 0; i < emails.length(); i++) {
                JSONObject e = emails.optJSONObject(i);
                if (e == null) continue;
                String addr = optStringSafe(e, "email").trim();
                if (addr.isEmpty()) continue;
                boolean verified = e.optBoolean("email_verified", false);
                if (firstEmail.isEmpty()) {
                    firstEmail = addr;
                    firstVerified = verified;
                }
                if (verified) {
                    info.email = addr;
                    info.emailVerified = true;
                    break;
                }
            }
            if (info.email.isEmpty()) {
                info.email = firstEmail;
                info.emailVerified = firstVerified;
            }
        }
        JSONArray phones = json.optJSONArray("phone_numbers");
        if (phones != null) {
            String firstPhone = "";
            boolean firstVerified = false;
            for (int i = 0; i < phones.length(); i++) {
                JSONObject p = phones.optJSONObject(i);
                if (p == null) continue;
                String num = optStringSafe(p, "phone_number").trim();
                if (num.isEmpty()) continue;
                boolean verified = p.optBoolean("phone_number_verified", false);
                if (firstPhone.isEmpty()) {
                    firstPhone = num;
                    firstVerified = verified;
                }
                if (verified) {
                    info.phoneNumber = num;
                    info.phoneVerified = true;
                    break;
                }
            }
            if (info.phoneNumber.isEmpty()) {
                info.phoneNumber = firstPhone;
                info.phoneVerified = firstVerified;
            }
        }
        return info;
    }

    public static BackendTypes.TwoFactorAuthStatus parseTwoFactorAuthStatus(JSONObject root) {
        BackendTypes.TwoFactorAuthStatus status = new BackendTypes.TwoFactorAuthStatus();
        if (root == null) return status;
        JSONObject obj = findObjectByKey(root, "two_factor_auth_settings_v2", 0);
        if (obj == null) obj = root;
        status.enabled = obj.optBoolean("two_factor_auth_enabled", false);
        JSONArray methods = obj.optJSONArray("enabled_methods");
        if (methods != null) {
            for (int i = 0; i < methods.length(); i++) {
                String m = methods.optString(i, "").trim();
                if (!m.isEmpty() && !"null".equalsIgnoreCase(m)) {
                    status.enabledMethods.add(m);
                }
            }
        }
        return status;
    }

    public static String parseBackupCode(JSONObject json) {
        if (json == null) return "";
        JSONArray codes = json.optJSONArray("codes");
        if (codes == null) return "";
        for (int i = 0; i < codes.length(); i++) {
            String code = codes.optString(i, "").trim();
            if (!code.isEmpty() && !"null".equalsIgnoreCase(code)) {
                return code;
            }
        }
        return "";
    }

    public static List<BackendTypes.PasskeyItem> parsePasskeys(JSONObject root) {
        List<BackendTypes.PasskeyItem> out = new ArrayList<BackendTypes.PasskeyItem>();
        if (root == null) return out;
        JSONArray arr = null;
        JSONObject data = root.optJSONObject("data");
        if (data != null) {
            JSONObject userResult = data.optJSONObject("user_result");
            JSONObject result = userResult != null ? userResult.optJSONObject("result") : null;
            if (result != null) {
                arr = result.optJSONArray("passkey_result");
                if (arr == null) arr = result.optJSONArray("passkey_auth_settings_with_view");
            }
        }
        if (arr == null) {
            arr = findArrayUnderKeys(root,
                    new String[]{"passkey_result", "passkey_auth_settings_with_view"}, 0);
        }
        if (arr == null) return out;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) continue;
            BackendTypes.PasskeyItem item = new BackendTypes.PasskeyItem();
            item.id = optStringSafe(obj, "id");
            item.clientType = optStringSafe(obj, "client_type");
            item.createdAtMs = normalizeEpochMs(optLongAny(obj, "created_at_ms"));
            out.add(item);
        }
        return out;
    }

    public static BackendTypes.TranslationResult parseTranslation(JSONObject root) {
        if (root == null) return null;
        JSONObject found = findObjectWithKey(root, "translation", 0);
        if (found == null) return null;
        String text = optStringSafe(found, "translation").trim();
        if (text.isEmpty()) return null;
        String src = firstNonEmpty(
                optStringSafe(found, "source_language"),
                optStringSafe(found, "localized_source_language"));
        return new BackendTypes.TranslationResult(text, src);
    }

    // ---- Connections / About profile / Typeahead ----

    public static List<BackendTypes.ConnectionTab> parseConnectionTabs(JSONObject root) {
        List<BackendTypes.ConnectionTab> out = new ArrayList<>();
        if (root == null) return out;
        JSONObject data = root.optJSONObject("data");
        if (data == null) data = root;
        JSONObject pageBody = null;
        JSONObject userResult = data.optJSONObject("user_result");
        if (userResult == null) userResult = data.optJSONObject("user_result_by_screen_name");
        if (userResult == null) userResult = findObjectByKey(data, "user_result", 0);
        JSONObject result = userResult != null ? userResult.optJSONObject("result") : null;
        JSONObject page = result != null ? result.optJSONObject("profile_connection_page") : null;
        if (page == null) page = findObjectByKey(data, "profile_connection_page", 0);
        if (page != null) pageBody = page.optJSONObject("page_body");
        if (pageBody == null) pageBody = findObjectByKey(data, "page_body", 0);
        if (pageBody == null) return out;

        JSONArray timelines = pageBody.optJSONArray("timelines");
        if (timelines == null) {
            JSONObject segmented = pageBody.optJSONObject("SegmentedTimelines");
            if (segmented != null) timelines = segmented.optJSONArray("timelines");
        }
        if (timelines != null) {
            for (int i = 0; i < timelines.length(); i++) {
                JSONObject seg = timelines.optJSONObject(i);
                if (seg == null) continue;
                JSONObject tl = seg.optJSONObject("timeline");
                String timelineId = tl != null ? optStringSafe(tl, "id") : "";
                if (timelineId.isEmpty()) timelineId = optStringSafe(seg, "timeline_id");
                if (timelineId.isEmpty()) continue;
                String title = optStringSafe(seg, "label_text");
                if (title.isEmpty()) title = optStringSafe(seg, "title");
                String segId = optStringSafe(seg, "id");
                JSONObject scribe = seg.optJSONObject("scribe_config");
                String section = scribe != null ? optStringSafe(scribe, "section") : "";
                String pageName = scribe != null ? optStringSafe(scribe, "page") : "";
                String kind = resolveConnectionKind(segId, section, pageName, title);
                if (kind.isEmpty()) continue;
                if (title.isEmpty()) title = connectionTitleForKind(kind);
                out.add(new BackendTypes.ConnectionTab(kind, title, timelineId));
            }
        }
        if (out.isEmpty()) {
            String fallbackId = optStringSafe(pageBody, "id");
            if (!fallbackId.isEmpty()) {
                String typename = optStringSafe(pageBody, "__typename");
                if (typename.isEmpty() || "Timeline".equals(typename)) {
                    out.add(new BackendTypes.ConnectionTab("following", "Following", fallbackId));
                }
            }
        }
        return out;
    }

    private static String resolveConnectionKind(String id, String section, String page, String title) {
        String[] candidates = new String[]{id, section, title, page};
        for (int i = 0; i < candidates.length; i++) {
            String kind = connectionKindFromRaw(candidates[i]);
            if (!kind.isEmpty()) return kind;
        }
        return "";
    }

    private static String connectionKindFromRaw(String raw) {
        if (raw == null) return "";
        String n = raw.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
        if (n.isEmpty()) return "";
        if (n.contains("verifiedfollower") || (n.contains("verified") && n.contains("follower"))) {
            return "verified_followers";
        }
        if (n.contains("followersyoufollow") || n.contains("youfollow")
                || (n.contains("follower") && n.contains("you"))) {
            return "followers_you_follow";
        }
        if (n.contains("subscriber")) return "subscribers";
        if (n.contains("subscription")) return "subscriptions";
        if (n.contains("follower")) return "followers";
        if (n.contains("following")) return "following";
        return "";
    }

    private static String connectionTitleForKind(String kind) {
        if ("followers".equals(kind)) return "Followers";
        if ("followers_you_follow".equals(kind)) return "Followers you follow";
        if ("verified_followers".equals(kind)) return "Verified followers";
        if ("subscribers".equals(kind)) return "Subscribers";
        if ("subscriptions".equals(kind)) return "Subscriptions";
        return "Following";
    }

    public static BackendTypes.AboutProfile parseAboutProfile(JSONObject root) {
        if (root == null) return null;
        JSONObject data = root.optJSONObject("data");
        if (data == null) data = root;
        JSONObject userResult = data.optJSONObject("user_result");
        if (userResult == null) userResult = data.optJSONObject("user_result_by_screen_name");
        if (userResult == null) userResult = findObjectByKey(data, "user_result", 0);
        if (userResult == null) return null;
        JSONObject result = userResult.optJSONObject("result");
        if (result == null) {
            if (userResult.has("about_profile") || userResult.has("privacy")
                    || userResult.has("verification")) {
                result = userResult;
            } else {
                return null;
            }
        }
        if ("UserUnavailable".equals(optStringSafe(result, "__typename"))) return null;

        BackendTypes.AboutProfile p = new BackendTypes.AboutProfile();
        JSONObject about = result.optJSONObject("about_profile");
        if (about == null) about = findObjectByKey(result, "about_profile", 0);
        if (about != null) {
            p.accountBasedIn = optStringSafe(about, "account_based_in");
            p.createdCountry = optStringSafe(about, "created_country");
            p.createdCountryAccurate = about.optBoolean("created_country_accurate", false);
            p.source = optStringSafe(about, "source");
            p.verifiedSinceMsec = normalizeEpochMs(optLongAny(about, "verified_since_msec"));
            JSONObject usernameChanges = about.optJSONObject("username_changes");
            if (usernameChanges != null) {
                p.usernameChangesCount = (int) optLongAny(usernameChanges, "count");
                p.usernameLastChangedMsec = normalizeEpochMs(
                        optLongAny(usernameChanges, "last_changed_at_msec"));
            }
            p.affiliateUrl = optStringSafe(about, "affiliate_url");
            p.affiliateUsername = optStringSafe(about, "affiliate_username");
            p.learnMoreUrl = optStringSafe(about, "learn_more_url");
            p.reportProblemUrl = optStringSafe(about, "report_problem_url");
            p.locationAccurate = about.optBoolean("location_accurate", false);
        }
        JSONObject privacy = result.optJSONObject("privacy");
        if (privacy != null) {
            p.protectedAccount = privacy.optBoolean("protected", false);
            p.suspended = privacy.optBoolean("suspended", false);
        }
        JSONObject verification = result.optJSONObject("verification");
        if (verification != null) {
            p.blueVerified = verification.optBoolean("is_blue_verified", false);
        }
        if (result.optBoolean("is_blue_verified", false)) p.blueVerified = true;
        p.verificationInfo = buildVerificationInfo(result, verification);
        return p;
    }

    private static String buildVerificationInfo(JSONObject user, JSONObject verification) {
        List<String> parts = new ArrayList<>();
        if (verification != null) {
            if (verification.optBoolean("is_blue_verified", false)) parts.add("Blue verified");
            if (verification.optBoolean("verified", false)) parts.add("Verified");
            if (verification.optBoolean("is_verified_organization", false)) {
                parts.add("Verified organization");
            }
            if (verification.optBoolean("is_verified_organization_affiliate", false)) {
                parts.add("Verified organization affiliate");
            }
            String verifiedType = optStringSafe(verification, "verified_type");
            if (!verifiedType.isEmpty() && !"None".equalsIgnoreCase(verifiedType)) {
                parts.add("Verification type: " + verifiedType);
            }
        }
        JSONObject info = user != null ? user.optJSONObject("verification_info") : null;
        if (info != null) {
            if (info.optBoolean("is_identity_verified", false)) parts.add("Identity verified");
            JSONObject reason = info.optJSONObject("reason");
            if (reason != null) {
                long year = optLongAny(reason, "override_verified_year");
                if (year > 0L) parts.add("Verified since " + year);
            }
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(parts.get(i));
        }
        return sb.toString();
    }

    public static List<BackendTypes.SearchSuggestion> parseSearchSuggestions(JSONObject root) {
        List<BackendTypes.SearchSuggestion> out = new ArrayList<>();
        if (root == null) return out;
        JSONObject data = root.optJSONObject("data");
        if (data == null) data = root;
        JSONObject raw = data.optJSONObject("search_by_raw_query");
        if (raw == null) raw = findObjectByKey(data, "search_by_raw_query", 0);
        JSONObject typeahead = raw != null ? raw.optJSONObject("global_search_typeahead") : null;
        if (typeahead == null) typeahead = findObjectByKey(data, "global_search_typeahead", 0);
        JSONArray items = null;
        if (typeahead != null) {
            items = typeahead.optJSONArray("items");
            if (items == null) {
                JSONObject slice = typeahead.optJSONObject("TypeaheadSlice");
                if (slice != null) items = slice.optJSONArray("items");
            }
            if (items == null) items = findArrayUnderKeys(typeahead, new String[]{"items"}, 0);
        }
        if (items == null) return out;
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            JSONObject userResults = item.optJSONObject("user_results");
            if (userResults == null) userResults = item.optJSONObject("userResults");
            if (userResults == null) userResults = findObjectByKey(item, "user_results", 0);
            UserModel user = parseUser(userResults);
            if (user != null) {
                String handle = user.screenName != null ? user.screenName : "";
                String name = user.name != null ? user.name : "";
                String text = !handle.isEmpty() ? ("@" + handle) : name;
                if (text.isEmpty()) continue;
                String subtitle = !name.isEmpty() ? name : (!handle.isEmpty() ? ("@" + handle) : "");
                String key = "user:" + (!user.id.isEmpty() ? user.id
                        : (!handle.isEmpty() ? handle.toLowerCase(Locale.ROOT) : text));
                if (seen.add(key)) {
                    out.add(new BackendTypes.SearchSuggestion(
                            BackendTypes.SearchSuggestion.TYPE_USER, text, subtitle, user));
                }
                continue;
            }
            String query = optStringSafe(item, "query");
            if (query.isEmpty()) continue;
            JSONObject metadata = item.optJSONObject("metadata");
            String display = "";
            if (metadata != null) {
                JSONObject resultContext = metadata.optJSONObject("result_context");
                if (resultContext != null) display = optStringSafe(resultContext, "display_string");
            }
            if (display.isEmpty()) display = findFirstStringByKey(item, "display_string", 0);
            if (display == null) display = "";
            if (seen.add("query:" + query)) {
                out.add(new BackendTypes.SearchSuggestion(
                        BackendTypes.SearchSuggestion.TYPE_QUERY, query, display, null));
            }
        }
        return out;
    }

    // ---- Muted keywords (REST /1.1/mutes/keywords) ----

    public static List<BackendTypes.MutedKeyword> parseMutedKeywords(String rawBody) {
        List<BackendTypes.MutedKeyword> out = new ArrayList<>();
        if (rawBody == null) return out;
        String t = rawBody.trim();
        if (t.isEmpty()) return out;
        try {
            Object root;
            if (t.startsWith("[")) {
                root = new JSONArray(t);
            } else {
                root = new JSONObject(t);
            }
            JSONArray items = findMutedKeywordsArray(root, 0);
            if (items != null) {
                appendMutedKeywords(items, out);
                return out;
            }
            if (root instanceof JSONObject) {
                JSONObject obj = (JSONObject) root;
                if (!optStringSafe(obj, "keyword").isEmpty()) {
                    appendMutedKeywordObject(obj, out);
                    return out;
                }
                List<JSONObject> collected = new ArrayList<>();
                collectMutedKeywordObjects(root, collected, 0);
                for (int i = 0; i < collected.size(); i++) appendMutedKeywordObject(collected.get(i), out);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static List<BackendTypes.MutedKeyword> parseMutedKeywords(JSONObject root) {
        if (root == null) return new ArrayList<>();
        return parseMutedKeywords(root.toString());
    }

    private static JSONArray findMutedKeywordsArray(Object node, int depth) {
        if (node == null || depth > 32) return null;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            String[] keys = new String[]{"muted_keywords", "mutedKeywords"};
            for (int i = 0; i < keys.length; i++) {
                Object v = obj.opt(keys[i]);
                if (v instanceof JSONArray) return (JSONArray) v;
                if (v instanceof JSONObject) {
                    JSONArray nested = findMutedKeywordsArray(v, depth + 1);
                    if (nested != null) return nested;
                }
            }
            Iterator<String> it = obj.keys();
            while (it.hasNext()) {
                String k = it.next();
                Object v = obj.opt(k);
                if (v instanceof JSONObject || v instanceof JSONArray) {
                    JSONArray found = findMutedKeywordsArray(v, depth + 1);
                    if (found != null) return found;
                }
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            JSONObject first = arr.length() > 0 ? arr.optJSONObject(0) : null;
            if (first != null && (first.has("keyword") || first.has("mute_surfaces")
                    || first.has("muted_keyword"))) {
                return arr;
            }
            for (int i = 0; i < arr.length(); i++) {
                JSONArray found = findMutedKeywordsArray(arr.opt(i), depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void collectMutedKeywordObjects(Object node, List<JSONObject> out, int depth) {
        if (node == null || depth > 32) return;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            if (!optStringSafe(obj, "keyword").isEmpty()) {
                out.add(obj);
            }
            Iterator<String> it = obj.keys();
            while (it.hasNext()) {
                Object v = obj.opt(it.next());
                if (v instanceof JSONObject || v instanceof JSONArray) {
                    collectMutedKeywordObjects(v, out, depth + 1);
                }
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                collectMutedKeywordObjects(arr.opt(i), out, depth + 1);
            }
        }
    }

    private static void appendMutedKeywords(JSONArray items, List<BackendTypes.MutedKeyword> out) {
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            appendMutedKeywordObject(item, out);
        }
    }

    private static void appendMutedKeywordObject(JSONObject item, List<BackendTypes.MutedKeyword> out) {
        if (item == null) return;
        JSONObject obj = item.optJSONObject("muted_keyword");
        if (obj == null) obj = item;
        BackendTypes.MutedKeyword m = new BackendTypes.MutedKeyword();
        m.id = firstNonEmpty(
                optStringSafe(obj, "id"),
                optStringSafe(obj, "id_str"),
                optStringSafe(obj, "rest_id"),
                optStringSafe(obj, "muted_keyword_id"));
        m.keyword = firstNonEmpty(
                optStringSafe(obj, "keyword"),
                optStringSafe(obj, "value"),
                optStringSafe(obj, "text"));
        m.muteSurfaces = firstNonEmpty(
                valueToString(obj.opt("mute_surfaces")),
                valueToString(obj.opt("muteSurfaces")));
        m.muteOptions = firstNonEmpty(
                valueToString(obj.opt("mute_options")),
                valueToString(obj.opt("muteOptions")));
        m.duration = firstNonEmpty(
                valueToString(obj.opt("duration")),
                valueToString(obj.opt("mute_duration")));
        m.validFrom = firstNonEmpty(
                valueToString(obj.opt("valid_from")),
                valueToString(obj.opt("validFrom")));
        String descTimeLeft = firstNonEmpty(
                valueToString(obj.opt("time_left_description")),
                valueToString(obj.opt("time_left_text")),
                valueToString(obj.opt("time_left")),
                valueToString(obj.opt("remaining_time_description")),
                valueToString(obj.opt("remaining_time")));
        if (!descTimeLeft.isEmpty()) {
            m.timeLeftDescription = descTimeLeft;
        } else {
            String rawExpiry = firstNonEmpty(
                    valueToString(obj.opt("expires_at")),
                    valueToString(obj.opt("expires_at_ms")),
                    valueToString(obj.opt("expiry")),
                    valueToString(obj.opt("expires")),
                    valueToString(obj.opt("valid_until")),
                    valueToString(obj.opt("end_time")));
            m.timeLeftDescription = formatMutedTimeLeft(rawExpiry);
        }
        m.rawJson = item.toString();
        if (m.keyword.isEmpty() && m.id.isEmpty()) return;
        out.add(m);
    }

    private static String valueToString(Object value) {
        if (value == null || value == JSONObject.NULL) return "";
        if (value instanceof String) {
            String s = (String) value;
            return "null".equals(s) ? "" : s;
        }
        if (value instanceof JSONArray) {
            JSONArray arr = (JSONArray) value;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < arr.length(); i++) {
                String item = valueToString(arr.opt(i));
                if (item.isEmpty()) continue;
                if (sb.length() > 0) sb.append(',');
                sb.append(item);
            }
            return sb.toString();
        }
        if (value instanceof JSONObject) {
            JSONObject obj = (JSONObject) value;
            String s = firstNonEmpty(
                    optStringSafe(obj, "description"),
                    optStringSafe(obj, "label"),
                    optStringSafe(obj, "display"),
                    optStringSafe(obj, "text"),
                    optStringSafe(obj, "value"),
                    optStringSafe(obj, "display_string"));
            if (!s.isEmpty()) return s;
            return obj.toString();
        }
        return String.valueOf(value);
    }

    // ---- Drafts / Scheduled posts ----

    public static List<BackendTypes.DraftPostItem> parseDraftPosts(JSONObject root) {
        List<BackendTypes.DraftPostItem> out = new ArrayList<>();
        if (root == null) return out;
        JSONObject data = root.optJSONObject("data");
        JSONObject scope = data != null ? data : root;
        JSONArray arr = findArrayUnderKeys(scope, new String[]{"draft_list", "draftList"}, 0);
        if (arr == null) return out;
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject entry = arr.optJSONObject(i);
            if (entry == null) continue;
            String id = firstNonEmpty(
                    optStringSafe(entry, "id"),
                    optStringSafe(entry, "draft_tweet_id"),
                    optStringSafe(entry, "draft_id"),
                    optStringSafe(entry, "rest_id"));
            String restId = firstNonEmpty(
                    optStringSafe(entry, "rest_id"),
                    optStringSafe(entry, "restId"),
                    optStringSafe(entry, "id_str"),
                    id);
            if (id.isEmpty()) id = restId;

            JSONObject tcr = entry.optJSONObject("tweet_create_request");
            if (tcr == null) tcr = entry.optJSONObject("tweetCreateRequest");
            if (tcr == null) tcr = entry.optJSONObject("post_tweet_request");
            if (tcr == null) tcr = findObjectByKey(entry, "tweet_create_request", 0);
            String text = "";
            if (tcr != null) {
                text = firstNonEmpty(
                        optStringSafe(tcr, "status"),
                        optStringSafe(tcr, "full_text"),
                        optStringSafe(tcr, "text"));
            }
            if (text.isEmpty()) {
                text = firstNonEmpty(
                        optStringSafe(entry, "status"),
                        optStringSafe(entry, "full_text"),
                        optStringSafe(entry, "text"));
            }

            BackendTypes.DraftPostItem item = new BackendTypes.DraftPostItem();
            item.id = id;
            item.restId = restId;
            item.text = text;
            JSONObject draftInfo = entry.optJSONObject("draft_info");
            if (draftInfo == null) draftInfo = entry.optJSONObject("draftInfo");
            long updated = draftInfo != null ? optLongAny(draftInfo, "updated_at") : 0L;
            if (updated == 0L) updated = optLongAny(entry, "updated_at");
            if (updated == 0L) updated = optLongAny(entry, "created_at_ms");
            item.createdAtMs = normalizeEpochMs(updated);

            List<String> urls = new ArrayList<>();
            Object mediaNode = entry.opt("media_entities_results");
            if (mediaNode == null) mediaNode = entry.opt("media_entities");
            if (mediaNode == null && tcr != null) mediaNode = tcr.opt("media_entities_results");
            if (mediaNode == null && tcr != null) mediaNode = tcr.opt("media_entities");
            collectMediaUrls(mediaNode, urls, 0);
            item.mediaUrls = urls;

            JSONObject reqBody = tcr != null ? createRequestBody(tcr) : null;
            List<String> mediaIds = new ArrayList<>();
            collectMediaIds(mediaNode, mediaIds, 0);
            addMediaIdsFromArray(reqBody, mediaIds);
            item.mediaIds = mediaIds;
            item.cardUri = optCardUriValue(reqBody, entry);
            item.placeId = optPlaceIdValue(reqBody, entry);
            item.conversationControl = optConversationControlValue(reqBody, entry);
            item.possiblySensitive = optPossiblySensitiveValue(reqBody, entry);
            item.replyToTweetId = optReplyToTweetId(reqBody, entry);
            item.quoteUrl = optQuoteUrlValue(reqBody, entry);

            item.rawJson = entry.toString();

            if (id.isEmpty() && restId.isEmpty() && text.isEmpty()) continue;
            String key = !restId.isEmpty() ? restId : (!id.isEmpty() ? id : ("text:" + text));
            if (seen.add(key)) out.add(item);
        }
        return out;
    }

    public static List<BackendTypes.ScheduledPostItem> parseScheduledPosts(JSONObject root) {
        List<BackendTypes.ScheduledPostItem> out = new ArrayList<>();
        if (root == null) return out;
        JSONObject data = root.optJSONObject("data");
        JSONObject scope = data != null ? data : root;
        JSONArray arr = findArrayUnderKeys(scope,
                new String[]{"scheduled_tweet_list", "scheduledTweetList"}, 0);
        if (arr == null) return out;
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject entry = arr.optJSONObject(i);
            if (entry == null) continue;
            String restId = firstNonEmpty(
                    optStringSafe(entry, "rest_id"),
                    optStringSafe(entry, "restId"),
                    optStringSafe(entry, "id_str"),
                    optStringSafe(entry, "id"));
            String id = firstNonEmpty(optStringSafe(entry, "id"), restId);
            if (restId.isEmpty()) restId = id;

            JSONObject scheduling = entry.optJSONObject("scheduling_info");
            if (scheduling == null) scheduling = entry.optJSONObject("schedulingInfo");
            if (scheduling == null) scheduling = findObjectByKey(entry, "scheduling_info", 0);
            long executeAt = 0L;
            String state = "";
            if (scheduling != null) {
                executeAt = optLongAny(scheduling, "execute_at");
                state = optStringSafe(scheduling, "state");
            }
            if (executeAt == 0L) executeAt = optLongAny(entry, "execute_at");
            if (state.isEmpty()) state = optStringSafe(entry, "state");

            JSONObject tcr = entry.optJSONObject("tweet_create_request");
            if (tcr == null) tcr = entry.optJSONObject("tweetCreateRequest");
            if (tcr == null) tcr = entry.optJSONObject("post_tweet_request");
            if (tcr == null) tcr = findObjectByKey(entry, "tweet_create_request", 0);
            String text = "";
            if (tcr != null) {
                text = firstNonEmpty(
                        optStringSafe(tcr, "status"),
                        optStringSafe(tcr, "full_text"),
                        optStringSafe(tcr, "text"));
            }
            if (text.isEmpty()) {
                text = firstNonEmpty(
                        optStringSafe(entry, "status"),
                        optStringSafe(entry, "full_text"),
                        optStringSafe(entry, "text"));
            }

            BackendTypes.ScheduledPostItem item = new BackendTypes.ScheduledPostItem();
            item.id = id;
            item.restId = restId;
            item.text = text;
            item.state = state;
            item.executeAtMs = normalizeEpochMs(executeAt);
            List<String> urls = new ArrayList<>();
            Object mediaNode = entry.opt("media_entities_results");
            if (mediaNode == null) mediaNode = entry.opt("media_entities");
            if (mediaNode == null && tcr != null) mediaNode = tcr.opt("media_entities_results");
            if (mediaNode == null && tcr != null) mediaNode = tcr.opt("media_entities");
            collectMediaUrls(mediaNode, urls, 0);
            item.mediaUrls = urls;
            List<String> mediaIds = new ArrayList<>();
            collectMediaIds(mediaNode, mediaIds, 0);
            if (tcr != null) {
                JSONArray explicitIds = tcr.optJSONArray("media_ids");
                if (explicitIds != null) {
                    for (int j = 0; j < explicitIds.length(); j++) {
                        if (explicitIds.isNull(j)) continue;
                        String mid = explicitIds.optString(j, "").trim();
                        if (!mid.isEmpty() && !"null".equals(mid) && !mediaIds.contains(mid)) mediaIds.add(mid);
                    }
                }
            }
            item.mediaIds = mediaIds;
            long replyToTweetId = 0L;
            JSONObject replySource = tcr != null ? tcr : entry;
            String[] replyKeys = new String[]{
                    "in_reply_to_status_id", "in_reply_to_status_id_str",
                    "in_reply_to_tweet_id", "reply_to_tweet_id", "reply_to_status_id"};
            for (int j = 0; j < replyKeys.length && replyToTweetId <= 0L; j++) {
                replyToTweetId = optLongAny(replySource, replyKeys[j]);
                if (replyToTweetId <= 0L) {
                    replyToTweetId = parseLongSafe(optStringSafe(replySource, replyKeys[j]));
                }
            }
            if (replyToTweetId <= 0L && replySource != entry) {
                for (int j = 0; j < replyKeys.length && replyToTweetId <= 0L; j++) {
                    replyToTweetId = optLongAny(entry, replyKeys[j]);
                    if (replyToTweetId <= 0L) {
                        replyToTweetId = parseLongSafe(optStringSafe(entry, replyKeys[j]));
                    }
                }
            }
            item.replyToTweetId = replyToTweetId;

            String quoteUrl = "";
            String[] quoteKeys = new String[]{"attachment_url", "quote_url", "quoted_tweet_url"};
            for (int j = 0; j < quoteKeys.length && quoteUrl.isEmpty(); j++) {
                quoteUrl = optStringSafe(replySource, quoteKeys[j]).trim();
            }
            if (quoteUrl.isEmpty() && replySource != entry) {
                for (int j = 0; j < quoteKeys.length && quoteUrl.isEmpty(); j++) {
                    quoteUrl = optStringSafe(entry, quoteKeys[j]).trim();
                }
            }
            if (quoteUrl.isEmpty()) {
                String[] quoteIdKeys = new String[]{
                        "quote_tweet_id", "quoted_tweet_id", "quote_status_id"};
                long quoteId = 0L;
                for (int j = 0; j < quoteIdKeys.length && quoteId <= 0L; j++) {
                    quoteId = parseLongSafe(optStringSafe(replySource, quoteIdKeys[j]));
                    if (quoteId <= 0L && replySource != entry) {
                        quoteId = parseLongSafe(optStringSafe(entry, quoteIdKeys[j]));
                    }
                }
                if (quoteId > 0L) quoteUrl = "https://x.com/i/status/" + quoteId;
            }
            item.quoteUrl = quoteUrl;

            JSONObject reqBody = tcr != null ? createRequestBody(tcr) : null;
            item.cardUri = optCardUriValue(reqBody, entry);
            item.placeId = optPlaceIdValue(reqBody, entry);
            item.conversationControl = optConversationControlValue(reqBody, entry);
            item.possiblySensitive = optPossiblySensitiveValue(reqBody, entry);

            item.rawJson = entry.toString();

            if (id.isEmpty() && restId.isEmpty() && text.isEmpty()) continue;
            String key = !restId.isEmpty() ? restId : (!id.isEmpty() ? id : ("text:" + text));
            if (seen.add(key)) out.add(item);
        }
        return out;
    }

    // Flatten PostTweetRequest and optional wrapper.
    private static JSONObject createRequestBody(JSONObject tcr) {
        if (tcr == null) return null;
        JSONObject nested = tcr.optJSONObject("on_post_tweet_request");
        if (nested == null) nested = tcr.optJSONObject("onPostTweetRequest");
        return nested != null ? nested : tcr;
    }

    private static void addMediaIdsFromArray(JSONObject reqBody, List<String> out) {
        if (reqBody == null) return;
        String[] keys = new String[]{"media_ids", "mediaIds"};
        for (int i = 0; i < keys.length; i++) {
            JSONArray arr = reqBody.optJSONArray(keys[i]);
            if (arr == null) continue;
            for (int j = 0; j < arr.length(); j++) {
                if (arr.isNull(j)) continue;
                String mid = arr.optString(j, "").trim();
                if (!mid.isEmpty() && !"null".equals(mid) && !out.contains(mid)) out.add(mid);
            }
        }
    }

    private static String optCardUriValue(JSONObject reqBody, JSONObject entry) {
        return firstNonEmpty(
                optStringSafe(reqBody, "card_uri"),
                optStringSafe(reqBody, "cardUri"),
                optStringSafe(entry, "card_uri"),
                optStringSafe(entry, "cardUri"));
    }

    private static String optPlaceIdValue(JSONObject reqBody, JSONObject entry) {
        String value = firstNonEmpty(
                optStringSafe(reqBody, "place_id"),
                optStringSafe(reqBody, "placeId"),
                optStringSafe(entry, "place_id"),
                optStringSafe(entry, "placeId"));
        if (!value.isEmpty()) return value;
        JSONObject place = reqBody != null ? reqBody.optJSONObject("place") : null;
        if (place == null) place = entry != null ? entry.optJSONObject("place") : null;
        if (place == null) return "";
        return firstNonEmpty(
                optStringSafe(place, "rest_id"),
                optStringSafe(place, "id_str"),
                optStringSafe(place, "id"));
    }

    // Parse conversation control wire shapes.
    private static String optConversationControlValue(JSONObject reqBody, JSONObject entry) {
        JSONObject[] sources = new JSONObject[]{reqBody, entry};
        for (int i = 0; i < sources.length; i++) {
            JSONObject src = sources[i];
            if (src == null) continue;
            String direct = optStringSafe(src, "conversationControl");
            if (!direct.isEmpty()) return direct;
            direct = optStringSafe(src, "conversation_control");
            if (!direct.isEmpty()) return direct;
            JSONObject control = src.optJSONObject("conversation_control");
            String value = control != null ? firstNonEmpty(
                    optStringSafe(control, "policy"),
                    optStringSafe(control, "mode")) : "";
            if (!value.isEmpty()) return value;
            JSONObject details = src.optJSONObject("conversation_control_details");
            value = details != null ? optStringSafe(details, "mode") : "";
            if (!value.isEmpty()) return value;
        }
        return "";
    }

    // Read possibly_sensitive flag.
    private static boolean optPossiblySensitiveValue(JSONObject reqBody, JSONObject entry) {
        JSONObject[] sources = new JSONObject[]{reqBody, entry};
        for (int i = 0; i < sources.length; i++) {
            JSONObject src = sources[i];
            if (src == null) continue;
            if (src.has("possibly_sensitive")) {
                return src.optBoolean("possibly_sensitive", false);
            }
            if (src.has("possiblySensitive")) {
                return src.optBoolean("possiblySensitive", false);
            }
            JSONObject disclosure = src.optJSONObject("content_disclosure_options");
            if (disclosure != null && disclosure.has("possibly_sensitive")) {
                return disclosure.optBoolean("possibly_sensitive", false);
            }
        }
        return false;
    }

    private static long optReplyToTweetId(JSONObject reqBody, JSONObject entry) {
        String[] keys = new String[]{
                "in_reply_to_status_id", "in_reply_to_status_id_str",
                "in_reply_to_tweet_id", "reply_to_tweet_id", "reply_to_status_id"};
        JSONObject[] sources = new JSONObject[]{reqBody, entry};
        for (int i = 0; i < sources.length; i++) {
            JSONObject src = sources[i];
            if (src == null) continue;
            for (int j = 0; j < keys.length; j++) {
                long value = optLongAny(src, keys[j]);
                if (value <= 0L) value = parseLongSafe(optStringSafe(src, keys[j]));
                if (value > 0L) return value;
            }
        }
        return 0L;
    }

    private static String optQuoteUrlValue(JSONObject reqBody, JSONObject entry) {
        String[] keys = new String[]{"attachment_url", "quote_url", "quoted_tweet_url"};
        JSONObject[] sources = new JSONObject[]{reqBody, entry};
        for (int i = 0; i < sources.length; i++) {
            JSONObject src = sources[i];
            if (src == null) continue;
            for (int j = 0; j < keys.length; j++) {
                String value = optStringSafe(src, keys[j]).trim();
                if (!value.isEmpty()) return value;
            }
        }
        String[] idKeys = new String[]{
                "quote_tweet_id", "quoted_tweet_id", "quote_status_id"};
        for (int i = 0; i < sources.length; i++) {
            JSONObject src = sources[i];
            if (src == null) continue;
            for (int j = 0; j < idKeys.length; j++) {
                long quoteId = parseLongSafe(optStringSafe(src, idKeys[j]));
                if (quoteId > 0L) return "https://x.com/i/status/" + quoteId;
            }
        }
        return "";
    }

    private static JSONArray findArrayUnderKeys(Object node, String[] keys, int depth) {
        if (node == null || depth > 32) return null;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            for (int i = 0; i < keys.length; i++) {
                if (!obj.has(keys[i])) continue;
                Object v = obj.opt(keys[i]);
                JSONArray arr = arrayFromMatchedListValue(v);
                if (arr != null) return arr;
            }
            Iterator<String> it = obj.keys();
            while (it.hasNext()) {
                Object v = obj.opt(it.next());
                if (v instanceof JSONObject || v instanceof JSONArray) {
                    JSONArray found = findArrayUnderKeys(v, keys, depth + 1);
                    if (found != null) return found;
                }
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                JSONArray found = findArrayUnderKeys(arr.opt(i), keys, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static JSONArray arrayFromMatchedListValue(Object value) {
        if (value instanceof JSONArray) return (JSONArray) value;
        if (value instanceof JSONObject) {
            JSONObject obj = (JSONObject) value;
            String[] inner = new String[]{"response_data", "responseData", "items",
                    "entries", "drafts", "results", "data"};
            for (int i = 0; i < inner.length; i++) {
                JSONArray arr = obj.optJSONArray(inner[i]);
                if (arr != null) return arr;
            }
            Iterator<String> it = obj.keys();
            while (it.hasNext()) {
                Object v = obj.opt(it.next());
                if (v instanceof JSONArray) return (JSONArray) v;
            }
            JSONArray single = new JSONArray();
            single.put(obj);
            return single;
        }
        return null;
    }

    private static void collectMediaIds(Object node, List<String> out, int depth) {
        if (node == null || depth > 20) return;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            String id = firstNonEmpty(
                    optStringSafe(obj, "media_id"),
                    optStringSafe(obj, "media_id_str"),
                    optStringSafe(obj, "id_str"));
            if (id.isEmpty()) {
                String rawId = optStringSafe(obj, "id");
                if (!rawId.isEmpty() && !rawId.equals(optStringSafe(obj, "rest_id"))) {
                    // Filter numeric media ids.
                    boolean digits = true;
                    for (int i = 0; i < rawId.length(); i++) {
                        if (!Character.isDigit(rawId.charAt(i))) {
                            digits = false;
                            break;
                        }
                    }
                    if (digits) id = rawId;
                }
            }
            if (!id.isEmpty() && !"null".equals(id) && !out.contains(id)) out.add(id);
            Iterator<String> it = obj.keys();
            while (it.hasNext()) {
                String k = it.next();
                if ("preview_image".equals(k) || "original_img_url".equals(k)
                        || "media_url_https".equals(k)) continue;
                Object v = obj.opt(k);
                if (v instanceof JSONObject || v instanceof JSONArray) {
                    collectMediaIds(v, out, depth + 1);
                }
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                collectMediaIds(arr.opt(i), out, depth + 1);
            }
        }
    }

    private static void collectMediaUrls(Object node, List<String> out, int depth) {
        if (node == null || depth > 20) return;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            addMediaUrl(out, optStringSafe(obj, "original_img_url"));
            addMediaUrl(out, optStringSafe(obj, "media_url_https"));
            JSONObject preview = obj.optJSONObject("preview_image");
            if (preview != null) addMediaUrl(out, optStringSafe(preview, "original_img_url"));
            Iterator<String> it = obj.keys();
            while (it.hasNext()) {
                String k = it.next();
                if ("preview_image".equals(k) || "variants".equals(k)) continue;
                Object v = obj.opt(k);
                if (v instanceof JSONObject || v instanceof JSONArray) {
                    collectMediaUrls(v, out, depth + 1);
                }
            }
            if (out.isEmpty() || !hasMediaUrlAtThisLevel(obj)) {
                JSONArray variants = obj.optJSONArray("variants");
                if (variants != null) {
                    for (int i = 0; i < variants.length(); i++) {
                        JSONObject v = variants.optJSONObject(i);
                        if (v == null) continue;
                        String url = optStringSafe(v, "url");
                        if (!url.isEmpty()) {
                            addMediaUrl(out, url);
                            break;
                        }
                    }
                }
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                collectMediaUrls(arr.opt(i), out, depth + 1);
            }
        }
    }

    private static boolean hasMediaUrlAtThisLevel(JSONObject obj) {
        if (!optStringSafe(obj, "original_img_url").isEmpty()) return true;
        if (!optStringSafe(obj, "media_url_https").isEmpty()) return true;
        JSONObject preview = obj.optJSONObject("preview_image");
        return preview != null && !optStringSafe(preview, "original_img_url").isEmpty();
    }

    private static void addMediaUrl(List<String> out, String url) {
        if (url == null) return;
        String clean = url.trim();
        if (clean.isEmpty() || "null".equals(clean)) return;
        if (!out.contains(clean)) out.add(clean);
    }

    private static long optLongAny(JSONObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.isNull(key)) return 0L;
        Object v = obj.opt(key);
        if (v instanceof Number) return ((Number) v).longValue();
        if (v instanceof String) return parseLongSafe((String) v);
        return 0L;
    }

    private static long normalizeEpochMs(long value) {
        if (value <= 0L) return 0L;
        if (value < 100000000000L) return value * 1000L;
        return value;
    }

    private static String optStringSafe(JSONObject obj, String key) {
        if (obj == null || key == null || !obj.has(key) || obj.isNull(key)) return "";
        String s = obj.optString(key, "");
        return "null".equals(s) ? "" : s;
    }

    // ---- Helpers ----

    private static void collectInstructionArrays(Object node, List<JSONArray> out, int depth) {
        if (depth > 64) return;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            JSONArray ins = obj.optJSONArray("instructions");
            if (ins != null) out.add(ins);
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if (!"instructions".equals(k)) {
                    collectInstructionArrays(obj.opt(k), out, depth + 1);
                }
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                collectInstructionArrays(arr.opt(i), out, depth + 1);
            }
        }
    }

    private static void recordCursor(JSONObject cursorObj, String[] cursors) {
        String cType = firstNonEmpty(
                optStringSafe(cursorObj, "cursor_type"),
                optStringSafe(cursorObj, "cursorType"));
        String val = optStringSafe(cursorObj, "value");
        if (val.isEmpty()) return;
        if ("Bottom".equalsIgnoreCase(cType)) {
            cursors[0] = val;
        } else if ("ShowMore".equalsIgnoreCase(cType) || "ShowMoreThreads".equalsIgnoreCase(cType)) {
            if (cursors[0] == null || cursors[0].isEmpty()) {
                cursors[0] = val;
            }
        } else if ("Top".equalsIgnoreCase(cType)) {
            cursors[1] = val;
        }
    }

    private static JSONObject findObjectByKey(Object node, String targetKey, int depth) {
        if (depth > 64) return null;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            JSONObject direct = obj.optJSONObject(targetKey);
            if (direct != null) return direct;
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                JSONObject hit = findObjectByKey(obj.opt(keys.next()), targetKey, depth + 1);
                if (hit != null) return hit;
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject hit = findObjectByKey(arr.opt(i), targetKey, depth + 1);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static JSONObject findObjectWithKey(Object node, String targetKey, int depth) {
        if (depth > 64) return null;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            if (obj.has(targetKey)) return obj;
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                JSONObject hit = findObjectWithKey(obj.opt(keys.next()), targetKey, depth + 1);
                if (hit != null) return hit;
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject hit = findObjectWithKey(arr.opt(i), targetKey, depth + 1);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static String findFirstStringByKey(Object node, String targetKey, int depth) {
        if (depth > 64) return null;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            String direct = optStringSafe(obj, targetKey);
            if (!direct.isEmpty()) return direct;
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String hit = findFirstStringByKey(obj.opt(keys.next()), targetKey, depth + 1);
                if (hit != null && !hit.isEmpty()) return hit;
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                String hit = findFirstStringByKey(arr.opt(i), targetKey, depth + 1);
                if (hit != null && !hit.isEmpty()) return hit;
            }
        }
        return null;
    }

    private static String expandTcoText(String raw, JSONArray urlEntities, Set<String> stripUrls) {
        if (raw == null || raw.isEmpty()) return "";
        String text = raw;
        if (urlEntities != null) {
            for (int i = 0; i < urlEntities.length(); i++) {
                JSONObject u = urlEntities.optJSONObject(i);
                if (u == null) continue;
                String shortUrl = optStringSafe(u, "url");
                String expanded = optStringSafe(u, "expanded_url");
                if (!shortUrl.isEmpty() && !expanded.isEmpty()) {
                    if (stripUrls != null && stripUrls.contains(shortUrl)) {
                        text = text.replace(shortUrl, "");
                    } else {
                        text = text.replace(shortUrl, expanded);
                    }
                }
            }
        }
        if (stripUrls != null) {
            for (String s : stripUrls) {
                if (s != null && !s.isEmpty()) {
                    text = text.replace(s, "");
                }
            }
        }
        return text.trim();
    }

    private static String formatJoined(long ms) {
        if (ms <= 0L) return "";
        if (ms < 1000000000000L) ms *= 1000L;
        String date = new SimpleDateFormat("MMMM yyyy", Locale.US).format(new Date(ms));
        return trf1("parser.joined_fallback", "joined %s", date);
    }

    // Call package-private HarpyI18n reflectively.
    private static final java.lang.reflect.Method I18N_T = findI18nMethod("t",
            new Class<?>[]{String.class, String.class});
    private static final java.lang.reflect.Method I18N_TF = findI18nMethod("tf",
            new Class<?>[]{String.class, String.class, Object[].class});

    private static java.lang.reflect.Method findI18nMethod(String name, Class<?>[] signature) {
        try {
            Class<?> clazz = Class.forName(
                    "app.ra1nify.f4t.extension.twitter.HarpyI18n");
            java.lang.reflect.Method method = clazz.getDeclaredMethod(name, signature);
            method.setAccessible(true);
            return method;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String tr1(String key, String fallback) {
        if (I18N_T != null) {
            try {
                Object value = I18N_T.invoke(null, key, fallback);
                if (value instanceof String && !((String) value).isEmpty()) {
                    return (String) value;
                }
            } catch (Throwable ignored) {
            }
        }
        return fallback != null ? fallback : "";
    }

    private static String trf1(String key, String fallback, Object... args) {
        if (I18N_TF != null) {
            try {
                Object value = I18N_TF.invoke(null, key, fallback, args);
                if (value instanceof String && !((String) value).isEmpty()) {
                    return (String) value;
                }
            } catch (Throwable ignored) {
            }
        }
        if (fallback == null) return "";
        try {
            return String.format(Locale.US, fallback, args);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static String firstNonEmpty(String... values) {
        if (values == null) return "";
        for (String v : values) {
            if (v != null && !v.isEmpty() && !"null".equals(v)) return v;
        }
        return "";
    }

    private static long parseLongSafe(String raw) {
        return parseLongOrDefault(raw, 0L);
    }

    private static long parseLongOrDefault(String raw, long defaultValue) {
        if (raw == null || raw.isEmpty() || "null".equals(raw)) return defaultValue;
        try {
            return Long.parseLong(raw.trim());
        } catch (Throwable ignored) {
            return defaultValue;
        }
    }

    private static long parseIsoUtcMs(String raw) {
        if (raw == null) return 0L;
        String s = raw.trim();
        if (s.isEmpty() || "null".equals(s)) return 0L;
        if (isAllAsciiDigits(s)) {
            return normalizeEpochMs(parseLongSafe(s));
        }
        String[] patterns = new String[]{
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss'Z'"
        };
        String normalized = s;
        if (s.endsWith("Z")) {
            int dot = s.indexOf('.');
            if (dot > 0) {
                String frac = s.substring(dot + 1, s.length() - 1);
                if (frac.length() > 3) {
                    normalized = s.substring(0, dot + 1) + frac.substring(0, 3) + "Z";
                } else if (frac.length() == 1) {
                    normalized = s.substring(0, dot + 1) + frac + "00Z";
                } else if (frac.length() == 2) {
                    normalized = s.substring(0, dot + 1) + frac + "0Z";
                }
            }
        }
        for (int i = 0; i < patterns.length; i++) {
            try {
                SimpleDateFormat fmt = new SimpleDateFormat(patterns[i], Locale.US);
                fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
                Date d = fmt.parse(normalized);
                if (d != null) return d.getTime();
            } catch (Throwable ignored) {
            }
        }
        return 0L;
    }

    private static boolean isAllAsciiDigits(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch < '0' || ch > '9') return false;
        }
        return true;
    }

    private static String formatMutedTimeLeft(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (s.isEmpty() || "null".equals(s)) return "";
        if (!isAllAsciiDigits(s)) return s;
        long value = parseLongSafe(s);
        if (value <= 0L) return "";
        long endMs = normalizeEpochMs(value);
        long diffMs = endMs - System.currentTimeMillis();
        if (diffMs <= 0L) return "expired";
        long mins = diffMs / 60000L;
        if (mins >= 1440L) return (mins / 1440L) + "d left";
        if (mins >= 60L) return (mins / 60L) + "h left";
        return Math.max(1L, mins) + "m left";
    }

    private static String decodeQueryComponent(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        try {
            return URLDecoder.decode(raw, "UTF-8");
        } catch (Throwable ignored) {
            return raw;
        }
    }

    private static String stripTrailingSlash(String url) {
        if (url == null) return "";
        String s = url.trim();
        while (s.endsWith("/")) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    private static JSONArray mergeJsonArrays(JSONArray... arrays) {
        JSONArray single = null;
        int nonNullCount = 0;
        for (int i = 0; i < arrays.length; i++) {
            JSONArray a = arrays[i];
            if (a != null && a.length() > 0) {
                single = a;
                nonNullCount++;
            }
        }
        if (nonNullCount == 0) return null;
        if (nonNullCount == 1) return single;
        JSONArray merged = new JSONArray();
        for (int i = 0; i < arrays.length; i++) {
            JSONArray a = arrays[i];
            if (a == null) continue;
            for (int j = 0; j < a.length(); j++) {
                merged.put(a.opt(j));
            }
        }
        return merged;
    }

    /** Parses a single Community object (CommunityFragment or wrapped result). */
    public static CommunityModel parseCommunity(JSONObject node) {
        if (node == null) return null;
        JSONObject c = unwrapCommunityObject(node);
        if (c == null) return null;
        String id = firstNonEmpty(optStringSafe(c, "rest_id"), optStringSafe(c, "id"));
        String name = optStringSafe(c, "name");
        if (id.isEmpty() && name.isEmpty()) return null;

        CommunityModel m = new CommunityModel();
        m.id = id;
        m.name = name;
        m.description = optStringSafe(c, "description");
        m.role = optStringSafe(c, "role");
        m.memberCount = optLongAny(c, "member_count");
        m.moderatorCount = optLongAny(c, "moderator_count");
        m.createdAtMs = optLongAny(c, "created_at");
        m.isPinned = c.optBoolean("is_pinned", false);

        String customBanner = extractCommunityBannerUrl(c.optJSONObject("custom_banner_media_results"));
        String defaultBanner = extractCommunityBannerUrl(c.optJSONObject("default_banner_media_results"));
        m.bannerUrl = !customBanner.isEmpty() ? customBanner : defaultBanner;

        JSONObject creatorResults = c.optJSONObject("creator_results");
        if (creatorResults != null) {
            JSONObject creator = creatorResults.optJSONObject("result");
            if (creator != null) {
                m.creatorId = optStringSafe(creator, "rest_id");
                JSONObject core = creator.optJSONObject("core");
                JSONObject legacy = creator.optJSONObject("legacy");
                m.creatorName = firstNonEmpty(
                        optStringSafe(core, "name"),
                        optStringSafe(legacy, "name"));
                m.creatorHandle = firstNonEmpty(
                        optStringSafe(core, "screen_name"),
                        optStringSafe(legacy, "screen_name"));
            }
        }

        JSONObject actions = c.optJSONObject("actions");
        if (actions != null) {
            JSONObject joinRes = actions.optJSONObject("join_action_result");
            if (joinRes != null) {
                String type = optStringSafe(joinRes, "__typename");
                m.canJoin = "CommunityJoinAction".equals(type);
                if (!m.canJoin) {
                    m.joinUnavailableReason = optStringSafe(joinRes, "reason");
                    m.joinUnavailableMessage = optStringSafe(joinRes, "message");
                }
            }
            JSONObject leaveRes = actions.optJSONObject("leave_action_result");
            if (leaveRes != null) {
                String type = optStringSafe(leaveRes, "__typename");
                m.canLeave = "CommunityLeaveAction".equals(type);
                if (!m.canLeave) {
                    m.leaveUnavailableReason = optStringSafe(leaveRes, "reason");
                    m.leaveUnavailableMessage = optStringSafe(leaveRes, "message");
                }
            }
        }

        JSONArray rulesArr = c.optJSONArray("rules");
        if (rulesArr != null) {
            for (int i = 0; i < rulesArr.length(); i++) {
                JSONObject r = rulesArr.optJSONObject(i);
                if (r == null) continue;
                String rName = optStringSafe(r, "name");
                String rDesc = optStringSafe(r, "description");
                if (!rName.isEmpty() || !rDesc.isEmpty()) {
                    m.rules.add(new CommunityModel.Rule(optStringSafe(r, "rest_id"), rName, rDesc));
                }
            }
        }
        return m;
    }

    /** Parses a communities slice response. */
    public static BackendTypes.PageResult<CommunityModel> parseCommunityPage(JSONObject root) {
        List<CommunityModel> items = new ArrayList<>();
        String nextCursor = "";
        if (root != null) {
            JSONObject slice = findFirstObjectWithArray(root, "items_results", 0);
            if (slice != null) {
                JSONArray arr = slice.optJSONArray("items_results");
                if (arr != null) {
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject item = arr.optJSONObject(i);
                        CommunityModel parsed = parseCommunity(item);
                        if (parsed != null) items.add(parsed);
                    }
                }
                JSONObject info = slice.optJSONObject("slice_info");
                if (info != null) {
                    nextCursor = optStringSafe(info, "next_cursor");
                }
            }
        }
        return new BackendTypes.PageResult<>(items, nextCursor, "");
    }

    /** Parses FetchUserCommunityTopicsQuery response. */
    public static List<CommunityModel.Topic> parseCommunityTopics(JSONObject root) {
        List<CommunityModel.Topic> out = new ArrayList<>();
        if (root == null) return out;
        JSONObject holder = findFirstObjectWithArray(root, "community_topics", 0);
        if (holder == null) return out;
        JSONArray arr = holder.optJSONArray("community_topics");
        if (arr == null) return out;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) continue;
            String id = optStringSafe(obj, "topic_id");
            String name = optStringSafe(obj, "topic_name");
            if (id.isEmpty() || name.isEmpty()) continue;
            CommunityModel.Topic topic = new CommunityModel.Topic(id, name);
            JSONArray subs = obj.optJSONArray("subtopics");
            if (subs != null) {
                for (int j = 0; j < subs.length(); j++) {
                    JSONObject sub = subs.optJSONObject(j);
                    if (sub == null) continue;
                    String sid = optStringSafe(sub, "topic_id");
                    String sname = optStringSafe(sub, "topic_name");
                    if (!sid.isEmpty() && !sname.isEmpty()) {
                        topic.subtopics.add(new CommunityModel.Topic(sid, sname));
                    }
                }
            }
            out.add(topic);
        }
        return out;
    }

    private static JSONObject unwrapCommunityObject(JSONObject node) {
        JSONObject cur = node;
        for (int i = 0; i < 4 && cur != null; i++) {
            if (cur.has("member_count") || cur.has("rules") || cur.has("actions")
                    || ("Community".equals(optStringSafe(cur, "__typename")) && cur.has("name"))) {
                return cur;
            }
            JSONObject next = cur.optJSONObject("result");
            if (next == null) next = cur.optJSONObject("community_results_by_rest_id");
            if (next == null) next = cur.optJSONObject("community_join");
            if (next == null) next = cur.optJSONObject("community_leave");
            if (next == null) next = cur.optJSONObject("data");
            cur = next;
        }
        return null;
    }

    private static String extractCommunityBannerUrl(JSONObject wrapper) {
        if (wrapper == null) return "";
        JSONObject res = wrapper.optJSONObject("result");
        if (res == null) return "";
        JSONObject info = res.optJSONObject("media_info");
        if (info == null) return "";
        return optStringSafe(info, "original_img_url");
    }

    /** Parses GifEnumerateCategoryQuery and GifSearchQuery responses. */
    public static List<BackendTypes.GifItem> parseGifItems(JSONObject root) {
        List<BackendTypes.GifItem> out = new ArrayList<>();
        if (root == null) return out;
        JSONObject holder = findFirstObjectWithArray(root, "items", 0);
        if (holder == null) holder = findFirstObjectWithArray(root, "gif_items", 0);
        if (holder == null) return out;
        JSONArray arr = holder.optJSONArray("items");
        if (arr == null) arr = holder.optJSONArray("gif_items");
        if (arr == null) return out;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) continue;
            JSONObject full = obj.optJSONObject("full_image");
            JSONObject preview = obj.optJSONObject("preview_image");
            JSONArray thumbs = obj.optJSONArray("thumbnail_images");
            JSONObject firstThumb = (thumbs != null && thumbs.length() > 0) ? thumbs.optJSONObject(0) : null;
            String mediaUrl = optStringSafe(full, "url");
            String previewUrl = optStringSafe(preview, "url");
            if (previewUrl.isEmpty() && firstThumb != null) {
                previewUrl = optStringSafe(firstThumb, "url");
            }
            if (previewUrl.isEmpty()) previewUrl = mediaUrl;
            if (mediaUrl.isEmpty()) mediaUrl = previewUrl;
            if (mediaUrl.isEmpty() && previewUrl.isEmpty()) continue;

            BackendTypes.GifItem item = new BackendTypes.GifItem();
            item.id = optStringSafe(obj, "id");
            item.title = firstNonEmpty(optStringSafe(obj, "title"), optStringSafe(obj, "alt_text"));
            item.altText = firstNonEmpty(optStringSafe(obj, "alt_text"), item.title);
            item.mediaUrl = mediaUrl;
            item.previewUrl = previewUrl;
            JSONObject dim = full != null ? full : (preview != null ? preview : firstThumb);
            if (dim != null) {
                item.width = dim.optInt("width", 0);
                item.height = dim.optInt("height", 0);
            }
            item.source = firstNonEmpty(optStringSafe(obj, "provider"), optStringSafe(obj, "source"));
            out.add(item);
        }
        return out;
    }

    /** Parses SearchPlaceName and geo search responses. */
    public static List<BackendTypes.PlaceItem> parsePlaceItems(JSONObject root) {
        List<BackendTypes.PlaceItem> out = new ArrayList<>();
        if (root == null) return out;
        JSONObject data = root.optJSONObject("data");
        JSONObject gqlSearch = data != null ? data.optJSONObject("place_name_search")
                : root.optJSONObject("place_name_search");
        if (gqlSearch != null) {
            JSONArray items = gqlSearch.optJSONArray("items");
            if (items != null) {
                for (int i = 0; i < items.length(); i++) {
                    JSONObject obj = items.optJSONObject(i);
                    if (obj == null) continue;
                    String id = firstNonEmpty(optStringSafe(obj, "place_id"),
                            optStringSafe(obj, "id"));
                    if (id.isEmpty()) continue;
                    BackendTypes.PlaceItem item = new BackendTypes.PlaceItem();
                    item.id = id;
                    String full = firstNonEmpty(optStringSafe(obj, "preferred_full_name"),
                            optStringSafe(obj, "full_name"), optStringSafe(obj, "name"));
                    item.name = full;
                    item.fullName = full;
                    item.country = optStringSafe(obj, "country");
                    item.placeType = optStringSafe(obj, "place_type");
                    out.add(item);
                }
                return out;
            }
        }
        JSONObject result = root.optJSONObject("result");
        JSONArray places = result != null ? result.optJSONArray("places") : root.optJSONArray("places");
        if (places == null) return out;
        for (int i = 0; i < places.length(); i++) {
            JSONObject obj = places.optJSONObject(i);
            if (obj == null) continue;
            String id = optStringSafe(obj, "id");
            if (id.isEmpty()) continue;
            BackendTypes.PlaceItem item = new BackendTypes.PlaceItem();
            item.id = id;
            item.name = optStringSafe(obj, "name");
            item.fullName = firstNonEmpty(optStringSafe(obj, "full_name"), item.name);
            item.country = optStringSafe(obj, "country");
            item.placeType = optStringSafe(obj, "place_type");
            out.add(item);
        }
        return out;
    }

    /** Parses ArticleEntitiesSlice response. */
    public static BackendTypes.PageResult<BackendTypes.ArticleEntityItem> parseArticleSlice(JSONObject root) {
        List<BackendTypes.ArticleEntityItem> items = new ArrayList<>();
        String nextCursor = "";
        if (root == null) return new BackendTypes.PageResult<>(items, nextCursor, "");
        JSONObject slice = findFirstObjectWithArray(root, "items", 0);
        if (slice != null) {
            JSONArray arr = slice.optJSONArray("items");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject entry = arr.optJSONObject(i);
                    if (entry == null) continue;
                    JSONObject wrapper = entry.optJSONObject("articleentity_results");
                    if (wrapper == null) wrapper = entry.optJSONObject("article_entity_results");
                    BackendTypes.ArticleEntityItem parsed = parseArticleObject(wrapper != null ? wrapper : entry);
                    if (parsed != null) items.add(parsed);
                }
            }
            JSONObject info = slice.optJSONObject("slice_info");
            if (info != null) {
                nextCursor = optStringSafe(info, "next_cursor");
            }
        }
        return new BackendTypes.PageResult<>(items, nextCursor, "");
    }

    /** Parses ArticleEntityResultByRestId or mutation response returning an ArticleEntity. */
    public static BackendTypes.ArticleEntityItem parseSingleArticle(JSONObject root) {
        if (root == null) return null;
        return parseArticleObject(root);
    }

    private static BackendTypes.ArticleEntityItem parseArticleObject(JSONObject node) {
        if (node == null) return null;
        JSONObject entity = unwrapArticleObject(node, 0);
        if (entity == null) return null;
        BackendTypes.ArticleEntityItem item = new BackendTypes.ArticleEntityItem();
        item.restId = optStringSafe(entity, "rest_id");
        item.title = optStringSafe(entity, "title");
        item.previewText = optStringSafe(entity, "preview_text");

        JSONObject lifecycle = entity.optJSONObject("lifecycle_state");
        if (lifecycle != null) {
            String state = optStringSafe(lifecycle, "lifecycle");
            if (!state.isEmpty()) {
                item.lifecycleState = state;
            }
            long modSecs = lifecycle.optLong("modified_at_secs", 0L);
            if (modSecs > 0L) item.updatedAtMs = modSecs * 1000L;
        }
        JSONObject meta = entity.optJSONObject("metadata");
        if (meta != null) {
            if (item.updatedAtMs <= 0L) {
                long modSecs = meta.optLong("modified_at_secs", meta.optLong("created_at_secs", 0L));
                if (modSecs > 0L) item.updatedAtMs = modSecs * 1000L;
            }
            JSONObject tweetRes = meta.optJSONObject("tweet_results");
            if (tweetRes != null) {
                String tid = optStringSafe(tweetRes, "rest_id");
                if (!tid.isEmpty()) item.publishedTweetId = tid;
            }
        }
        JSONObject coverWrapper = entity.optJSONObject("cover_media_results");
        if (coverWrapper != null) {
            JSONObject coverRes = coverWrapper.optJSONObject("result");
            if (coverRes != null) {
                String mediaId = optStringSafe(coverRes, "media_id");
                if (!mediaId.isEmpty()) item.coverMediaId = mediaId;
                JSONObject info = coverRes.optJSONObject("media_info");
                if (info != null) {
                    String url = optStringSafe(info, "original_img_url");
                    if (!url.isEmpty()) item.coverMediaUrl = url;
                }
            }
        }
        JSONObject contentState = entity.optJSONObject("content_state");
        if (contentState != null) {
            Map<String, String> linkByKey = buildArticleLinkEntityMap(contentState);
            JSONArray blocks = contentState.optJSONArray("blocks");
            if (blocks != null) {
                StringBuilder body = new StringBuilder();
                for (int i = 0; i < blocks.length(); i++) {
                    JSONObject b = blocks.optJSONObject(i);
                    if (b == null) continue;
                    String bKey = optStringSafe(b, "key");
                    String bType = firstNonEmpty(optStringSafe(b, "type"), "unstyled");
                    String bText = optStringSafe(b, "text");
                    item.blockTypes.add(bType);
                    item.blockTexts.add(bText);

                    BackendTypes.ArticleBlock richBlock = new BackendTypes.ArticleBlock(bType, bText);
                    richBlock.key = bKey;

                    JSONArray styleRanges = b.optJSONArray("inline_style_ranges");
                    if (styleRanges == null) styleRanges = b.optJSONArray("inlineStyleRanges");
                    if (styleRanges != null) {
                        for (int s = 0; s < styleRanges.length(); s++) {
                            JSONObject sr = styleRanges.optJSONObject(s);
                            if (sr == null) continue;
                            int offset = sr.optInt("offset", 0);
                            int length = sr.optInt("length", 0);
                            String style = optStringSafe(sr, "style");
                            if (length > 0 && !style.isEmpty()) {
                                richBlock.inlineStyles.add(
                                        new BackendTypes.ArticleInlineStyleRange(offset, length, style));
                            }
                        }
                    }

                    JSONArray entityRanges = b.optJSONArray("entity_ranges");
                    if (entityRanges == null) entityRanges = b.optJSONArray("entityRanges");
                    if (entityRanges != null && !linkByKey.isEmpty()) {
                        for (int e = 0; e < entityRanges.length(); e++) {
                            JSONObject er = entityRanges.optJSONObject(e);
                            if (er == null) continue;
                            int offset = er.optInt("offset", 0);
                            int length = er.optInt("length", 0);
                            String key = optStringSafe(er, "key");
                            String url = !key.isEmpty() ? linkByKey.get(key) : null;
                            if (length > 0 && url != null && !url.isEmpty()) {
                                richBlock.links.add(
                                        new BackendTypes.ArticleLinkRange(offset, length, url));
                            }
                        }
                    }

                    item.blocks.add(richBlock);
                    if (i > 0) body.append('\n');
                    body.append(bText);
                }
                item.bodyText = body.toString();
            }
        }
        return item;
    }

    private static Map<String, String> buildArticleLinkEntityMap(JSONObject contentState) {
        Map<String, String> linkByKey = new LinkedHashMap<>();
        Object rawMap = contentState.opt("entity_map");
        if (rawMap == null) rawMap = contentState.opt("entityMap");
        if (rawMap instanceof JSONArray) {
            JSONArray arr = (JSONArray) rawMap;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject entry = arr.optJSONObject(i);
                if (entry == null) continue;
                String key = optStringSafe(entry, "key");
                JSONObject value = entry.optJSONObject("value");
                String url = extractArticleLinkUrl(value != null ? value : entry);
                if (!key.isEmpty() && !url.isEmpty()) {
                    linkByKey.put(key, url);
                }
            }
        } else if (rawMap instanceof JSONObject) {
            JSONObject obj = (JSONObject) rawMap;
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                JSONObject entry = obj.optJSONObject(key);
                if (entry == null) continue;
                JSONObject value = entry.optJSONObject("value");
                String url = extractArticleLinkUrl(value != null ? value : entry);
                if (!url.isEmpty()) {
                    linkByKey.put(key, url);
                }
            }
        }
        return linkByKey;
    }

    private static String extractArticleLinkUrl(JSONObject entityVal) {
        if (entityVal == null) return "";
        String type = optStringSafe(entityVal, "type");
        if (!"LINK".equalsIgnoreCase(type)) return "";
        JSONObject data = entityVal.optJSONObject("data");
        return firstNonEmpty(optStringSafe(data, "url"), optStringSafe(entityVal, "url"));
    }

    private static JSONObject unwrapArticleObject(JSONObject node, int depth) {
        if (node == null || depth > 8) return null;
        if ("ArticleEntity".equals(optStringSafe(node, "__typename"))
                || (node.has("rest_id") && (node.has("title") || node.has("lifecycle_state") || node.has("content_state")))) {
            return node;
        }
        String[] keys = new String[] {
                "articleentity_create_draft", "articleentity_update_title",
                "articleentity_update_content_state", "articleentity_update_cover_media",
                "articleentity_publish", "articleentity_unpublish", "articleentity_delete",
                "article_result_by_rest_id", "article_entity_results", "article_entity",
                "article_entity_create_draft", "article_entity_update_title",
                "article_entity_update_content_state", "article_entity_update_cover_media",
                "article_entity_publish", "article_entity_unpublish", "article_entity_delete",
                "result", "data"
        };
        for (int i = 0; i < keys.length; i++) {
            JSONObject child = node.optJSONObject(keys[i]);
            if (child != null) {
                JSONObject hit = unwrapArticleObject(child, depth + 1);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static JSONObject findFirstObjectWithArray(Object node, String arrayKey, int depth) {
        if (depth > 16 || node == null) return null;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            if (obj.optJSONArray(arrayKey) != null) return obj;
            java.util.Iterator<String> it = obj.keys();
            while (it.hasNext()) {
                JSONObject hit = findFirstObjectWithArray(obj.opt(it.next()), arrayKey, depth + 1);
                if (hit != null) return hit;
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject hit = findFirstObjectWithArray(arr.opt(i), arrayKey, depth + 1);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    /** Parses GraphQL GetMessageReadTimestampsQuery response. */
    public static List<BackendTypes.DmReadReceipt> parseDmReadReceipts(JSONObject root) {
        return XChatJsonParser.parseDmReadReceipts(root);
    }

    /** Parses GraphQL GetChatThemesQuery response. */
    public static List<BackendTypes.ChatThemeItem> parseChatThemes(JSONObject root) {
        return XChatJsonParser.parseChatThemes(root);
    }

    /** Returns whether the mutation response has no error_code. */
    public static boolean isXChatMutationOk(JSONObject root, String fieldName) {
        return XChatJsonParser.isXChatMutationOk(root, fieldName);
    }

    /** Parses CreateXChatInviteLinkMutation url field. */
    public static String parseXChatInviteUrl(JSONObject root) {
        return XChatJsonParser.parseXChatInviteUrl(root);
    }

    /** Parses Get/Update/Rotate XChat Number GraphQL response object. */
    public static BackendTypes.XChatNumberInfo parseXChatNumber(JSONObject root, String fieldName) {
        return XChatJsonParser.parseXChatNumber(root, fieldName);
    }

    /** Parses EmailNotificationSettingsQuery viewer_v2 email notification flags. */
    public static BackendTypes.EmailNotificationSettings parseEmailNotificationSettings(
            JSONObject root) {
        if (root == null) return null;
        JSONObject data = root.optJSONObject("data");
        JSONObject viewer = data != null ? data.optJSONObject("viewer_v2")
                : root.optJSONObject("viewer_v2");
        if (viewer == null) return null;
        JSONObject userResults = viewer.optJSONObject("user_results");
        JSONObject result = userResults != null ? userResults.optJSONObject("result") : null;
        JSONObject email = result != null
                ? result.optJSONObject("notifications_email_notifications") : null;
        if (email == null) return null;
        BackendTypes.EmailNotificationSettings s = new BackendTypes.EmailNotificationSettings();
        s.sendTwitterEmails = email.optBoolean("send_twitter_emails", false);
        s.sendNewDirectTextEmail = email.optBoolean("send_new_direct_text_email", false);
        s.sendNetworkActivityEmail = email.optBoolean("send_network_activity_email", false);
        s.sendSharedTweetEmail = email.optBoolean("send_shared_tweet_email", false);
        s.sendLoginNotificationEmail = email.optBoolean("send_login_notification_email", false);
        s.sendAccountUpdatesEmail = email.optBoolean("send_account_updates_email", false);
        s.sendFollowRecsEmail = email.optBoolean("send_follow_recs_email", false);
        s.sendEmailNewsletter = email.optBoolean("send_email_newsletter", false);
        s.sendPartnerEmail = email.optBoolean("send_partner_email", false);
        return s;
    }

    // ---- Bookmark Collections & Profile Analytics ----

    /** Parses GetBookmarkCollectionsQuery response into a paginated collection list. */
    public static BackendTypes.PageResult<BackendTypes.BookmarkCollection> parseBookmarkCollections(JSONObject root) {
        List<BackendTypes.BookmarkCollection> items = new ArrayList<>();
        String nextCursor = "";
        String prevCursor = "";
        if (root == null) {
            return new BackendTypes.PageResult<>(items, nextCursor, prevCursor);
        }
        JSONObject data = root.optJSONObject("data");
        JSONObject scope = data != null ? data : root;
        JSONObject viewer = scope.optJSONObject("viewer");
        JSONObject user = viewer != null ? viewer.optJSONObject("user") : null;
        JSONObject slice = user != null ? user.optJSONObject("bookmark_collections_slice") : null;
        if (slice == null) {
            slice = findObjectByKey(scope, "bookmark_collections_slice", 0);
        }
        if (slice != null) {
            JSONArray arr = slice.optJSONArray("items");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    BackendTypes.BookmarkCollection col = parseBookmarkCollectionObject(arr.optJSONObject(i));
                    if (col != null) items.add(col);
                }
            }
            JSONObject info = slice.optJSONObject("slice_info");
            if (info != null) {
                nextCursor = optStringSafe(info, "next_cursor");
                prevCursor = optStringSafe(info, "previous_cursor");
            }
        }
        return new BackendTypes.PageResult<>(items, nextCursor, prevCursor);
    }

    /** Parses CreateBookmarkCollection / UpdateBookmarkCollectionMutation response. */
    public static BackendTypes.BookmarkCollection parseBookmarkCollectionResult(JSONObject root, String fieldName) {
        if (root == null) return null;
        JSONObject data = root.optJSONObject("data");
        JSONObject scope = data != null ? data : root;
        JSONObject target;
        if (fieldName != null && !fieldName.isEmpty()) {
            target = scope.optJSONObject(fieldName);
            if (target == null) return null;
        } else {
            target = scope;
        }
        JSONObject nested = target.optJSONObject("bookmark_collection");
        if (nested == null) nested = target.optJSONObject("result");
        if (nested != null) target = nested;
        return parseBookmarkCollectionObject(target);
    }

    private static BackendTypes.BookmarkCollection parseBookmarkCollectionObject(JSONObject obj) {
        if (obj == null) return null;
        String id = firstNonEmpty(optStringSafe(obj, "id"), optStringSafe(obj, "rest_id"));
        String name = optStringSafe(obj, "name");
        if (id.isEmpty() && name.isEmpty()) return null;
        BackendTypes.BookmarkCollection col = new BackendTypes.BookmarkCollection();
        col.id = id;
        col.name = name;
        col.containsTweet = obj.optBoolean("contains_requested_tweet",
                obj.optBoolean("containsTweet", false));
        col.coverUrl = firstNonEmpty(
                extractCommunityBannerUrl(obj.optJSONObject("media_results")),
                optStringSafe(obj, "cover_url"));
        return col;
    }

    /** Parses ProfileAnalyticsQuery response into free metrics rollup entries. */
    public static BackendTypes.ProfileAnalyticsResult parseProfileAnalytics(JSONObject root, String userId, int windowDays) {
        BackendTypes.ProfileAnalyticsResult out = new BackendTypes.ProfileAnalyticsResult();
        out.userId = userId != null ? userId : "";
        out.windowDays = windowDays;
        if (root == null) return out;
        JSONObject data = root.optJSONObject("data");
        JSONObject scope = data != null ? data : root;
        JSONObject userRes = scope.optJSONObject("user_result_by_rest_id");
        if (userRes == null) userRes = scope.optJSONObject("user_result");
        if (userRes == null) userRes = findObjectByKey(scope, "user_result_by_rest_id", 0);
        JSONObject result = userRes != null ? userRes.optJSONObject("result") : null;
        if (result == null && userRes != null && userRes.has("free_metrics_rollup")) {
            result = userRes;
        }
        if (result == null) return out;
        if (out.userId.isEmpty()) {
            out.userId = optStringSafe(result, "rest_id");
        }
        JSONArray rollup = result.optJSONArray("free_metrics_rollup");
        if (rollup == null) return out;
        for (int i = 0; i < rollup.length(); i++) {
            JSONObject entry = rollup.optJSONObject(i);
            if (entry == null) continue;
            String metricType = optStringSafe(entry, "metric_type");
            if (metricType.isEmpty()) continue;
            long value = optLongAny(entry, "metric_value");
            out.metrics.add(new BackendTypes.AnalyticsMetric(metricType, value));
        }
        return out;
    }

    /** Parses /1.1/mutes/advanced_filters.json response. */
    public static BackendTypes.MutedNotificationFilters parseMutedNotificationFilters(JSONObject json) {
        BackendTypes.MutedNotificationFilters out = new BackendTypes.MutedNotificationFilters();
        if (json == null) return out;
        out.filterNotFollowing = json.optBoolean("filter_not_following", false);
        out.filterNotFollowedBy = json.optBoolean("filter_not_followed_by", false);
        out.filterNewUsers = json.optBoolean("filter_new_users", false);
        out.filterDefaultProfileImage = json.optBoolean("filter_default_profile_image", false);
        out.filterNoConfirmedEmail = json.optBoolean("filter_no_confirmed_email", false);
        out.filterNoConfirmedPhone = json.optBoolean("filter_no_confirmed_phone", false);
        return out;
    }

    /** Parses CheckinResponse JSON for either push or SMS notification settings. */
    public static BackendTypes.NotificationChannelSettings parseNotificationChannelSettings(
            JSONObject root, boolean isSms) {
        BackendTypes.NotificationChannelSettings out =
                new BackendTypes.NotificationChannelSettings();
        out.isSms = isSms;
        if (root == null) {
            out.available = false;
            out.unavailableReason = isSms ? "sms_unavailable" : "push_unavailable";
            return out;
        }
        if (isSms) {
            if (!root.optBoolean("sms_device_available", false)) {
                out.available = false;
                out.unavailableReason = "sms_unavailable";
                return out;
            }
        }
        JSONObject wrapper = root.optJSONObject(
                isSms ? "sms_settings_template" : "push_settings_template");
        JSONObject template = wrapper != null ? wrapper.optJSONObject("template") : null;
        if (wrapper != null) {
            out.checksum = optStringSafe(wrapper, "checksum");
        }
        parseNotificationTemplateInto(out, template);
        JSONObject valuesObj = root.optJSONObject(isSms ? "sms_settings" : "push_settings");
        parseNotificationValuesInto(out, valuesObj);
        return out;
    }

    /** Parses a cached SettingsTemplate JSON object and values map JSON object. */
    public static BackendTypes.NotificationChannelSettings parseCachedNotificationChannelSettings(
            JSONObject template, JSONObject valuesObj, String checksum, boolean isSms) {
        BackendTypes.NotificationChannelSettings out =
                new BackendTypes.NotificationChannelSettings();
        out.isSms = isSms;
        out.available = template != null;
        out.checksum = checksum != null ? checksum : "";
        parseNotificationTemplateInto(out, template);
        parseNotificationValuesInto(out, valuesObj);
        return out;
    }

    private static void parseNotificationTemplateInto(
            BackendTypes.NotificationChannelSettings out, JSONObject template) {
        if (template == null) return;
        JSONArray sections = template.optJSONArray("settings");
        if (sections == null) return;
        for (int i = 0; i < sections.length(); i++) {
            JSONObject secObj = sections.optJSONObject(i);
            if (secObj == null) continue;
            BackendTypes.NotificationSettingSection sec =
                    new BackendTypes.NotificationSettingSection();
            sec.header = optStringSafe(secObj, "section_header");
            sec.type = optStringSafe(secObj, "section_type");
            JSONArray entries = secObj.optJSONArray("section_entries");
            if (entries != null) {
                for (int j = 0; j < entries.length(); j++) {
                    JSONObject eObj = entries.optJSONObject(j);
                    if (eObj == null) continue;
                    String id = optStringSafe(eObj, "id");
                    String name = optStringSafe(eObj, "name");
                    if (id.isEmpty() || name.isEmpty()) continue;
                    BackendTypes.NotificationSettingEntry entry =
                            new BackendTypes.NotificationSettingEntry();
                    entry.id = id;
                    entry.name = name;
                    entry.description = optStringSafe(eObj, "description");
                    entry.offDescription = optStringSafe(eObj, "off_description");
                    entry.disabledDescription = optStringSafe(eObj, "disabled_description");
                    entry.controlType = optStringSafe(eObj, "control_type");
                    entry.allowMultipleSelections =
                            eObj.optBoolean("allow_multiple_selections", false);
                    JSONArray selections = eObj.optJSONArray("selections");
                    if (selections != null) {
                        for (int k = 0; k < selections.length(); k++) {
                            JSONObject sel = selections.optJSONObject(k);
                            if (sel == null) continue;
                            java.util.Iterator<String> it = sel.keys();
                            if (it.hasNext()) {
                                String key = it.next();
                                String label = sel.optString(key, key);
                                entry.selectionKeys.add(key);
                                entry.selectionLabels.add(label);
                            }
                        }
                    }
                    JSONArray defaults = eObj.optJSONArray("default_selections");
                    if (defaults != null) {
                        for (int k = 0; k < defaults.length(); k++) {
                            String def = defaults.optString(k, "");
                            if (!def.isEmpty()) {
                                entry.defaultSelections.add(def);
                            }
                        }
                    }
                    sec.entries.add(entry);
                }
            }
            if (!sec.entries.isEmpty()) {
                out.sections.add(sec);
            }
        }
    }

    private static void parseNotificationValuesInto(
            BackendTypes.NotificationChannelSettings out, JSONObject valuesObj) {
        if (valuesObj == null) return;
        java.util.Iterator<String> it = valuesObj.keys();
        while (it.hasNext()) {
            String key = it.next();
            if (key == null || key.isEmpty()) continue;
            out.values.put(key, valuesObj.optString(key, ""));
        }
    }
}
