package app.ra1nify.f4t.extension.twitter.stock;

import android.util.Log;

import app.ra1nify.f4t.extension.twitter.TweetModel;
import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Compose backend for posting, media, polls, drafts, and schedules. */
final class StockComposeService implements BackendServices.ComposeService {

    private static final String POLL_CARD_CREATE_URL =
            "https://caps.twitter.com/v2/cards/create.json";

    private final StockHarpyBackend.ActiveUserProvider env;

    StockComposeService(StockHarpyBackend.ActiveUserProvider env) {
        this.env = env;
    }

    @Override
    public void uploadMedia(final File file, final String mimeType, final String mediaCategory,
                            final String altText, final BackendTypes.UploadProgressListener progress,
                            final BackendTypes.Callback<BackendTypes.MediaUploadResult> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackgroundMedia(new Runnable() {
            @Override
            public void run() {
                try {
                try {
                    BackendTypes.MediaUploadResult res = StockMediaUploader.uploadSync(
                            uid, file, mimeType, mediaCategory, altText, progress);
                    StockHttpJsonEngine.postSuccess(callback, res);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "uploadMedia failed: " + t.getMessage(), t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.NETWORK, t.getMessage()));
                }
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                    t.getMessage()));
                }
            }
        });
    }

    @Override
    public void createPost(final String text, final long replyToTweetId,
                           final String quoteUrl, final List<String> mediaIds,
                           final String cardUri,
                           final BackendTypes.Callback<Long> callback) {
        createPostInCommunity(text, replyToTweetId, quoteUrl, mediaIds, cardUri,
                null, false, callback);
    }

    @Override
    public void createPostInCommunity(final String text, final long replyToTweetId,
                                      final String quoteUrl, final List<String> mediaIds,
                                      final String cardUri, final String communityId,
                                      final boolean broadcastToFollowers,
                                      final BackendTypes.Callback<Long> callback) {
        BackendTypes.ComposeRequest req = new BackendTypes.ComposeRequest();
        req.text = text != null ? text : "";
        req.replyToTweetId = replyToTweetId;
        req.quoteUrl = quoteUrl != null ? quoteUrl : "";
        req.cardUri = cardUri != null ? cardUri : "";
        req.communityId = communityId != null ? communityId : "";
        req.broadcastToFollowers = broadcastToFollowers;
        if (mediaIds != null) req.mediaIds.addAll(mediaIds);
        createPostEx(req, callback);
    }

    private JSONObject buildCreatePostVars(BackendTypes.ComposeRequest req) throws Exception {
        JSONObject vars = new JSONObject();
        vars.put("post_text", req.text != null ? req.text : "");
        if (req.replyToTweetId > 0L) {
            JSONObject replyObj = new JSONObject();
            replyObj.put("in_reply_to_tweet_id", String.valueOf(req.replyToTweetId));
            replyObj.put("exclude_reply_user_ids", new JSONArray());
            vars.put("reply", replyObj);
        }
        if (req.quoteUrl != null && !req.quoteUrl.trim().isEmpty()) {
            vars.put("attachment_url", req.quoteUrl.trim());
        }
        if (req.cardUri != null && !req.cardUri.trim().isEmpty()) {
            vars.put("card_uri", req.cardUri.trim());
        }
        if (req.communityId != null && !req.communityId.trim().isEmpty()) {
            JSONArray annotations = new JSONArray();
            JSONObject ann = new JSONObject();
            ann.put("domain_id", "31");
            ann.put("entity_id", req.communityId.trim());
            ann.put("group_id", "8");
            annotations.put(ann);
            vars.put("semantic_core_ids", annotations);
            if (req.broadcastToFollowers) {
                vars.put("broadcast_to_followers", true);
            }
        }
        if (req.conversationControl != null && !req.conversationControl.trim().isEmpty()) {
            String mode = req.conversationControl.trim();
            if ("Followers".equals(mode)) mode = "Community";
            JSONObject cc = new JSONObject();
            cc.put("mode", mode);
            vars.put("conversation_control", cc);
        }
        if (req.paidPartnership || req.madeWithAi) {
            JSONObject disclosure = new JSONObject();
            if (req.paidPartnership) {
                JSONObject advertising = new JSONObject();
                advertising.put("is_paid_promotion", true);
                disclosure.put("advertising_disclosure", advertising);
            }
            if (req.madeWithAi) {
                JSONObject ai = new JSONObject();
                ai.put("has_ai_generated_media", true);
                ai.put("ai_generated_detection_source", "UserDeclared");
                disclosure.put("ai_generated_disclosure", ai);
            }
            vars.put("content_disclosure_options", disclosure);
        }
        if (req.editPreviousTweetId != null && !req.editPreviousTweetId.trim().isEmpty()) {
            JSONObject editOpt = new JSONObject();
            editOpt.put("previous_tweet_id", req.editPreviousTweetId.trim());
            vars.put("edit_options", editOpt);
        }
        if (req.placeId != null && !req.placeId.trim().isEmpty()) {
            JSONObject geo = new JSONObject();
            geo.put("place_id", req.placeId.trim());
            vars.put("geo", geo);
        }
        JSONObject mediaObj = new JSONObject();
        JSONArray entities = new JSONArray();
        if (req.mediaEntities != null && !req.mediaEntities.isEmpty()) {
            for (BackendTypes.MediaEntitySpec spec : req.mediaEntities) {
                if (spec == null || spec.mediaId == null || spec.mediaId.isEmpty()) continue;
                JSONObject ent = new JSONObject();
                ent.put("media_id", spec.mediaId);
                JSONArray tags = new JSONArray();
                if (spec.taggedUserIds != null) {
                    for (String tid : spec.taggedUserIds) {
                        if (tid != null && !tid.trim().isEmpty()) tags.put(tid.trim());
                    }
                }
                ent.put("tagged_users", tags);
                entities.put(ent);
            }
        } else if (req.mediaIds != null) {
            for (String mid : req.mediaIds) {
                if (mid == null || mid.isEmpty()) continue;
                JSONObject ent = new JSONObject();
                ent.put("media_id", mid);
                ent.put("tagged_users", new JSONArray());
                entities.put(ent);
            }
        }
        mediaObj.put("media_entities", entities);
        mediaObj.put("possibly_sensitive", req.possiblySensitive);
        vars.put("media", mediaObj);
        return vars;
    }

    private long executeCreatePostSync(long uid, BackendTypes.ComposeRequest req,
                                       BackendTypes.Error[] errOut) {
        try {
            if (req.mediaEntities != null) {
                for (BackendTypes.MediaEntitySpec spec : req.mediaEntities) {
                    if (spec == null || spec.mediaId == null || spec.mediaId.isEmpty()) continue;
                    if ((spec.altText != null && !spec.altText.trim().isEmpty())
                            || (spec.sensitiveWarnings != null && !spec.sensitiveWarnings.isEmpty())) {
                        StockMediaUploader.attachMetadataSync(uid, spec.mediaId,
                                spec.altText, spec.sensitiveWarnings);
                    }
                }
            }
            JSONObject vars = buildCreatePostVars(req);
            String opKey = req.isNoteTweet ? "createNotePost" : "createPost";
            StockHttpJsonEngine.HttpJsonResult res =
                    StockHttpJsonEngine.executeGraphqlPost(uid, opKey, vars);
            if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                if (errOut != null && errOut.length > 0) {
                    errOut[0] = StockHttpJsonEngine.toBackendError(res);
                }
                return 0L;
            }
            String restId = StockHarpyBackend.findFirstStringByKey(res.json, "rest_id", 0);
            long parsedId = 0L;
            try {
                if (restId != null && !restId.isEmpty()) parsedId = Long.parseLong(restId);
            } catch (Throwable ignored) {
            }
            if (parsedId <= 0L && errOut != null && errOut.length > 0) {
                errOut[0] = BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                        opKey + " returned no rest_id");
            }
            return parsedId;
        } catch (Throwable t) {
            if (errOut != null && errOut.length > 0) {
                errOut[0] = BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                        t.getMessage());
            }
            return 0L;
        }
    }

    @Override
    public void createPostEx(final BackendTypes.ComposeRequest request,
                             final BackendTypes.Callback<Long> callback) {
        if (request == null) {
            StockHttpJsonEngine.postError(callback,
                    BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, "empty request"));
            return;
        }
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                BackendTypes.Error[] err = new BackendTypes.Error[1];
                long id = executeCreatePostSync(uid, request, err);
                if (id > 0L) {
                    StockHttpJsonEngine.postSuccess(callback, Long.valueOf(id));
                } else {
                    StockHttpJsonEngine.postError(callback,
                            err[0] != null ? err[0]
                                    : BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                    "createPost failed"));
                }
            }
        });
    }

    @Override
    public void createThread(final List<BackendTypes.ComposeRequest> posts,
                             final BackendTypes.Callback<List<Long>> callback) {
        if (posts == null || posts.isEmpty()) {
            StockHttpJsonEngine.postError(callback,
                    BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, "empty thread"));
            return;
        }
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                List<Long> postedIds = new ArrayList<>();
                long prevId = 0L;
                for (int i = 0; i < posts.size(); i++) {
                    BackendTypes.ComposeRequest item = posts.get(i);
                    if (item == null) continue;
                    if (i > 0 && prevId > 0L) {
                        item.replyToTweetId = prevId;
                    }
                    BackendTypes.Error[] err = new BackendTypes.Error[1];
                    long id = executeCreatePostSync(uid, item, err);
                    if (id <= 0L) {
                        String msg = err[0] != null && err[0].message != null
                                ? err[0].message : ("thread step " + (i + 1) + " failed");
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(
                                        err[0] != null ? err[0].kind : BackendTypes.ErrorKind.SERVER,
                                        msg + " (" + postedIds.size() + "/" + posts.size() + " posted)"));
                        return;
                    }
                    postedIds.add(Long.valueOf(id));
                    prevId = id;
                }
                StockHttpJsonEngine.postSuccess(callback, postedIds);
            }
        });
    }

    @Override
    public void fetchEditHistory(final long tweetId,
                                 final BackendTypes.Callback<List<TweetModel>> callback) {
        if (tweetId <= 0L) {
            StockHttpJsonEngine.postSuccess(callback, new ArrayList<TweetModel>());
            return;
        }
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("rest_id", String.valueOf(tweetId));
                    vars.put("count", 30);
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "editHistory", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    BackendTypes.PageResult<TweetModel> page =
                            TwitterJsonParser.parseTweetPage(res.json, false);
                    List<TweetModel> items = page != null && page.items != null
                            ? page.items : new ArrayList<TweetModel>();
                    if (items.isEmpty() && StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, items);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "fetchEditHistory failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void fetchTrendingGifs(
            final BackendTypes.Callback<List<BackendTypes.GifItem>> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("category", "trending");
                    vars.put("image_format", "Mp4");
                    vars.put("product", "X");
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "gifTrending", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    List<BackendTypes.GifItem> items = TwitterJsonParser.parseGifItems(res.json);
                    StockHttpJsonEngine.postSuccess(callback, items);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "fetchTrendingGifs failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void searchGifs(final String query,
                           final BackendTypes.Callback<List<BackendTypes.GifItem>> callback) {
        final String q = query != null ? query.trim() : "";
        if (q.isEmpty()) {
            fetchTrendingGifs(callback);
            return;
        }
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("query", q);
                    vars.put("image_format", "Mp4");
                    vars.put("product", "X");
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "gifSearch", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    List<BackendTypes.GifItem> items = TwitterJsonParser.parseGifItems(res.json);
                    StockHttpJsonEngine.postSuccess(callback, items);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "searchGifs failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void searchPlaces(final String query,
                             final BackendTypes.Callback<List<BackendTypes.PlaceItem>> callback) {
        final String q = query != null ? query.trim() : "";
        if (q.isEmpty()) {
            StockHttpJsonEngine.postSuccess(callback, new ArrayList<BackendTypes.PlaceItem>());
            return;
        }
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("place_name", q);
                    vars.put("latitude", JSONObject.NULL);
                    vars.put("longitude", JSONObject.NULL);
                    vars.put("max_places", 20);
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(
                                    uid, "searchPlaceName", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback,
                                StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback,
                            TwitterJsonParser.parsePlaceItems(res.json));
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "searchPlaces failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                    t.getMessage()));
                }
            }
        });
    }

    @Override
    public void attachMediaMetadata(final String mediaId, final String altText,
                                    final List<String> sensitiveWarnings,
                                    final BackendTypes.Callback<Boolean> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                boolean ok = StockMediaUploader.attachMetadataSync(
                        uid, mediaId, altText, sensitiveWarnings);
                if (ok) {
                    StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                } else {
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                    "metadata update failed"));
                }
            }
        });
    }

    @Override
    public void createPollCard(final List<String> choices,
                               final List<String> choiceImageMediaIds,
                               final int durationMinutes,
                               final BackendTypes.Callback<String> callback) {
        final String[] cleaned = StockHarpyBackend.validatePollChoices(choices);
        if (cleaned == null) {
            StockHttpJsonEngine.postError(callback,
                    BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                            "Poll requires 2-4 non-empty choices"));
            return;
        }
        boolean hasImages = false;
        final String[] imageIds = new String[cleaned.length];
        if (choiceImageMediaIds != null) {
            for (int i = 0; i < cleaned.length && i < choiceImageMediaIds.size(); i++) {
                String id = choiceImageMediaIds.get(i);
                if (id != null && !id.trim().isEmpty()) {
                    imageIds[i] = id.trim();
                    hasImages = true;
                }
            }
        }
        final boolean useImageCard = hasImages;
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    String cardType;
                    if (useImageCard) {
                        cardType = "1906814671912599552:poll_choice_images";
                    } else if (cleaned.length == 2) {
                        cardType = "poll2choice_text_only";
                    } else if (cleaned.length == 3) {
                        cardType = "poll3choice_text_only";
                    } else {
                        cardType = "poll4choice_text_only";
                    }
                    JSONObject cardData = new JSONObject();
                    cardData.put("twitter:card", cardType);
                    cardData.put("twitter:api:api:endpoint", "1");
                    for (int i = 0; i < cleaned.length; i++) {
                        cardData.put("twitter:string:choice" + (i + 1) + "_label", cleaned[i]);
                        if (useImageCard && imageIds[i] != null) {
                            String id = imageIds[i].startsWith("mis://")
                                    ? imageIds[i] : "mis://" + imageIds[i];
                            cardData.put("twitter:image:choice" + (i + 1)
                                    + "_image:src:id", id);
                            cardData.put("twitter:image:choice" + (i + 1)
                                    + "_image:src:category", "card_image");
                        }
                    }
                    cardData.put("twitter:long:duration_minutes", durationMinutes);
                    Map<String, String> params = new HashMap<>();
                    params.put("card_data", cardData.toString());
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeRestPostFormSigned(
                                    uid, POLL_CARD_CREATE_URL, params);
                    if (!StockHarpyBackend.isRestSuccess(res)) {
                        StockHttpJsonEngine.postError(callback, StockHarpyBackend.toRestBackendError(res));
                        return;
                    }
                    String cardUri = "";
                    if (res.json != null) {
                        cardUri = StockHarpyBackend.findFirstStringByKey(res.json, "card_uri", 0);
                    } else if (res.rawBody != null) {
                        String raw = res.rawBody.trim();
                        try {
                            Object root = raw.startsWith("[")
                                    ? new JSONArray(raw) : new JSONObject(raw);
                            cardUri = StockHarpyBackend.findFirstStringByKey(root, "card_uri", 0);
                        } catch (Throwable ignored) {
                        }
                    }
                    if (cardUri == null || cardUri.trim().isEmpty()) {
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                        "cards/create returned no card_uri"));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, cardUri.trim());
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void fetchDraftPosts(final BackendTypes.Callback<List<BackendTypes.DraftPostItem>> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "draftList", new JSONObject());
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    List<BackendTypes.DraftPostItem> items =
                            TwitterJsonParser.parseDraftPosts(res.json);
                    if (items.isEmpty() && StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, items);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void fetchUnsyncedDrafts(final BackendTypes.Callback<List<BackendTypes.DraftPostItem>> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "unsyncedDrafts", new JSONObject());
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    List<BackendTypes.DraftPostItem> items =
                            TwitterJsonParser.parseDraftPosts(res.json);
                    if (items.isEmpty() && StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, items);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void createDraftPost(final String text, final long replyToTweetId,
                                final String quoteUrl, final List<String> mediaIds,
                                final BackendTypes.Callback<String> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("post", StockHarpyBackend.buildPostTweetRequestInput(
                            text, replyToTweetId, quoteUrl, mediaIds));
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, "draftCreate", vars);
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    JSONObject data = res.json != null ? res.json.optJSONObject("data") : null;
                    JSONObject postObj = data != null ? data.optJSONObject("post") : null;
                    String id = "";
                    if (postObj != null) {
                        id = StockHarpyBackend.firstNonEmpty(
                                StockHarpyBackend.jsonString(postObj, "id"),
                                StockHarpyBackend.jsonString(postObj, "rest_id"));
                    }
                    if (id.isEmpty() && data != null) {
                        String hit = StockHarpyBackend.findFirstStringByKey(data, "id", 0);
                        if (hit != null) id = hit;
                        if (id.isEmpty()) {
                            hit = StockHarpyBackend.findFirstStringByKey(data, "rest_id", 0);
                            if (hit != null) id = hit;
                        }
                    }
                    if (id.isEmpty()) {
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                        "draftCreate returned no id"));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, id);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void editDraftPost(final String draftId, final String text, final long replyToTweetId,
                              final String quoteUrl, final List<String> mediaIds,
                              final BackendTypes.Callback<Boolean> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    StockHarpyBackend.putVar(vars, "post_id", draftId != null ? draftId : "");
                    vars.put("data", StockHarpyBackend.buildPostTweetRequestInput(
                            text, replyToTweetId, quoteUrl, mediaIds));
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, "draftEdit", vars);
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback,
                            Boolean.valueOf(!StockHarpyBackend.isExplicitFalse(res.json, "result")));
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void deleteDraftPosts(final List<String> ids, final BackendTypes.Callback<Boolean> callback) {
        if (ids == null || ids.isEmpty()) {
            StockHttpJsonEngine.postSuccess(callback, Boolean.FALSE);
            return;
        }
        JSONArray postIds = new JSONArray();
        for (int i = 0; i < ids.size(); i++) {
            String id = ids.get(i);
            if (id != null && !id.trim().isEmpty()) postIds.put(id.trim());
        }
        if (postIds.length() == 0) {
            StockHttpJsonEngine.postSuccess(callback, Boolean.FALSE);
            return;
        }
        final long uid = env.getActiveUserId();
        final JSONObject vars = new JSONObject();
        StockHarpyBackend.putVar(vars, "post_ids", postIds);
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, "draftDelete", vars);
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback,
                            Boolean.valueOf(!StockHarpyBackend.isExplicitFalse(res.json, "result")));
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void fetchScheduledPosts(
            final BackendTypes.Callback<List<BackendTypes.ScheduledPostItem>> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    StockHarpyBackend.putVar(vars, "states", new JSONArray());
                    // ScheduledPostList $limit is a GraphQL Short; 100 fits.
                    StockHarpyBackend.putVar(vars, "limit", 100);
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "scheduledList", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    List<BackendTypes.ScheduledPostItem> items =
                            TwitterJsonParser.parseScheduledPosts(res.json);
                    if (items.isEmpty() && StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, items);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void createScheduledPost(final String text, final long replyToTweetId,
                                    final String quoteUrl, final List<String> mediaIds,
                                    final long executeAtMs,
                                    final BackendTypes.Callback<String> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("post", StockHarpyBackend.buildPostTweetRequestInput(
                            text, replyToTweetId, quoteUrl, mediaIds));
                    // execute_at is epoch seconds (Int53).
                    vars.put("execute_at", Long.valueOf(executeAtMs / 1000L));
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, "scheduledCreate", vars);
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    JSONObject data = res.json != null ? res.json.optJSONObject("data") : null;
                    JSONObject created = data != null ? data.optJSONObject("created") : null;
                    String id = created != null
                            ? StockHarpyBackend.firstNonEmpty(StockHarpyBackend.jsonString(created, "rest_id"),
                                    StockHarpyBackend.jsonString(created, "id")) : "";
                    if (id.isEmpty() && data != null) {
                        String hit = StockHarpyBackend.findFirstStringByKey(data, "rest_id", 0);
                        if (hit != null) id = hit;
                    }
                    if (id.isEmpty()) {
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                        "scheduledCreate returned no rest_id"));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, id);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void editScheduledPost(final String scheduledId, final String text,
                                  final long replyToTweetId, final String quoteUrl,
                                  final List<String> mediaIds, final long executeAtMs,
                                  final BackendTypes.Callback<Boolean> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    StockHarpyBackend.putVar(vars, "scheduled_tweet_id",
                            scheduledId != null ? scheduledId : "");
                    vars.put("post", StockHarpyBackend.buildPostTweetRequestInput(
                            text, replyToTweetId, quoteUrl, mediaIds));
                    vars.put("execute_at", Long.valueOf(executeAtMs / 1000L));
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, "scheduledEdit", vars);
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback,
                            Boolean.valueOf(!StockHarpyBackend.isExplicitFalse(res.json, "status")));
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void deleteScheduledPost(final String scheduledId,
                                    final BackendTypes.Callback<Boolean> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    StockHarpyBackend.putVar(vars, "scheduled_tweet_id",
                            scheduledId != null ? scheduledId : "");
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, "scheduledDelete", vars);
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback,
                            Boolean.valueOf(!StockHarpyBackend.isExplicitFalse(res.json, "status")));
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }
}
