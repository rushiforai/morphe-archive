package app.ra1nify.f4t.extension.twitter.stock;

import android.util.Log;

import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

/** Article backend using GraphQL article operations. */
final class StockArticleService implements BackendServices.ArticleService {

    private final StockHarpyBackend.ActiveUserProvider env;

    StockArticleService(StockHarpyBackend.ActiveUserProvider env) {
        this.env = env;
    }

    @Override
    public void fetchArticles(final String lifecycle, final String cursor, final int count,
                              final BackendTypes.Callback<BackendTypes.PageResult<BackendTypes.ArticleEntityItem>> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("lifecycle", lifecycle != null && !lifecycle.isEmpty() ? lifecycle : "Draft");
                    if (cursor != null && !cursor.isEmpty()) vars.put("cursor", cursor);
                    vars.put("count", count > 0 ? count : 20);
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "articleEntitiesSlice", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback,
                            TwitterJsonParser.parseArticleSlice(res.json));
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "fetchArticles failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void fetchArticleById(final String articleId,
                                 final BackendTypes.Callback<BackendTypes.ArticleEntityItem> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("article_id", articleId != null ? articleId : "");
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "articleById", vars);
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    BackendTypes.ArticleEntityItem item = TwitterJsonParser.parseSingleArticle(res.json);
                    if (item == null) {
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.NOT_FOUND, "article not found"));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, item);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "fetchArticleById failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    private JSONObject buildDraftJsContentState(List<String> blockTypes,
                                                List<String> blockTexts) throws Exception {
        JSONObject state = new JSONObject();
        JSONArray blocks = new JSONArray();
        int count = blockTexts != null ? blockTexts.size() : 0;
        for (int i = 0; i < count; i++) {
            String text = blockTexts.get(i);
            if (text == null) text = "";
            String type = (blockTypes != null && i < blockTypes.size() && blockTypes.get(i) != null)
                    ? blockTypes.get(i) : "unstyled";
            JSONObject block = new JSONObject();
            block.put("key", "b" + (i + 1));
            block.put("type", type);
            block.put("text", text);
            block.put("entity_ranges", new JSONArray());
            block.put("inline_style_ranges", new JSONArray());
            blocks.put(block);
        }
        if (blocks.length() == 0) {
            JSONObject empty = new JSONObject();
            empty.put("key", "b1");
            empty.put("type", "unstyled");
            empty.put("text", "");
            empty.put("entity_ranges", new JSONArray());
            empty.put("inline_style_ranges", new JSONArray());
            blocks.put(empty);
        }
        state.put("blocks", blocks);
        state.put("entity_map", new JSONArray());
        return state;
    }

    private JSONObject buildRichDraftJsContentState(List<BackendTypes.ArticleBlock> blocks)
            throws Exception {
        JSONObject state = new JSONObject();
        JSONArray outBlocks = new JSONArray();
        JSONArray entityMap = new JSONArray();
        int count = blocks != null ? blocks.size() : 0;
        for (int i = 0; i < count; i++) {
            BackendTypes.ArticleBlock src = blocks.get(i);
            String key = (src != null && src.key != null && !src.key.isEmpty())
                    ? src.key : ("b" + (i + 1));
            String type = (src != null && src.type != null && !src.type.isEmpty())
                    ? src.type : "unstyled";
            String text = (src != null && src.text != null) ? src.text : "";

            JSONArray inlineStyleRanges = new JSONArray();
            if (src != null && src.inlineStyles != null) {
                for (int j = 0; j < src.inlineStyles.size(); j++) {
                    BackendTypes.ArticleInlineStyleRange r = src.inlineStyles.get(j);
                    if (r == null || r.length <= 0 || r.style == null || r.style.isEmpty()) {
                        continue;
                    }
                    JSONObject styleObj = new JSONObject();
                    styleObj.put("offset", r.offset);
                    styleObj.put("length", r.length);
                    styleObj.put("style", r.style);
                    inlineStyleRanges.put(styleObj);
                }
            }

            JSONArray entityRanges = new JSONArray();
            if (src != null && src.links != null) {
                for (int j = 0; j < src.links.size(); j++) {
                    BackendTypes.ArticleLinkRange link = src.links.get(j);
                    if (link == null || link.length <= 0
                            || link.url == null || link.url.trim().isEmpty()) {
                        continue;
                    }
                    int entityKey = entityMap.length();
                    JSONObject rangeObj = new JSONObject();
                    rangeObj.put("key", entityKey);
                    rangeObj.put("offset", link.offset);
                    rangeObj.put("length", link.length);
                    entityRanges.put(rangeObj);

                    JSONObject dataObj = new JSONObject();
                    dataObj.put("url", link.url.trim());
                    JSONObject valueObj = new JSONObject();
                    valueObj.put("type", "LINK");
                    valueObj.put("mutability", "Mutable");
                    valueObj.put("data", dataObj);
                    JSONObject entryObj = new JSONObject();
                    // DraftJsEntityMapInput.key is String; entity_ranges.key is Int.
                    entryObj.put("key", String.valueOf(entityKey));
                    entryObj.put("value", valueObj);
                    entityMap.put(entryObj);
                }
            }

            // DraftJsBlockInput has no data field.
            JSONObject block = new JSONObject();
            block.put("key", key);
            block.put("type", type);
            block.put("text", text);
            block.put("inline_style_ranges", inlineStyleRanges);
            block.put("entity_ranges", entityRanges);
            outBlocks.put(block);
        }
        if (outBlocks.length() == 0) {
            JSONObject empty = new JSONObject();
            empty.put("key", "b1");
            empty.put("type", "unstyled");
            empty.put("text", "");
            empty.put("inline_style_ranges", new JSONArray());
            empty.put("entity_ranges", new JSONArray());
            outBlocks.put(empty);
        }
        state.put("blocks", outBlocks);
        state.put("entity_map", entityMap);
        return state;
    }

    @Override
    public void createDraft(final String title, final List<String> blockTypes,
                            final List<String> blockTexts, final String coverMediaId,
                            final BackendTypes.Callback<BackendTypes.ArticleEntityItem> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("title", title != null ? title : "");
                    vars.put("content_state", buildDraftJsContentState(blockTypes, blockTexts));
                    if (coverMediaId != null && !coverMediaId.trim().isEmpty()) {
                        JSONObject cover = new JSONObject();
                        cover.put("media_category", "TweetImage");
                        cover.put("media_id", coverMediaId.trim());
                        vars.put("cover_media", cover);
                    } else {
                        vars.put("cover_media", JSONObject.NULL);
                    }
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, "articleCreateDraft", vars);
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    BackendTypes.ArticleEntityItem item = TwitterJsonParser.parseSingleArticle(res.json);
                    if (item == null) {
                        item = new BackendTypes.ArticleEntityItem();
                        String rid = StockHarpyBackend.findFirstStringByKey(res.json, "rest_id", 0);
                        item.restId = rid != null ? rid : "";
                        item.title = title != null ? title : "";
                    }
                    StockHttpJsonEngine.postSuccess(callback, item);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "createDraft article failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void updateTitle(final String articleId, final String title,
                            final BackendTypes.Callback<Boolean> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("article_entity", articleId != null ? articleId : "");
                    vars.put("title", title != null ? title : "");
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, "articleUpdateTitle", vars);
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                } catch (Throwable t) {
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void updateContent(final String articleId, final List<String> blockTypes,
                              final List<String> blockTexts,
                              final BackendTypes.Callback<Boolean> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("article_entity", articleId != null ? articleId : "");
                    vars.put("content_state", buildDraftJsContentState(blockTypes, blockTexts));
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, "articleUpdateContent", vars);
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                } catch (Throwable t) {
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void updateCoverMedia(final String articleId, final String coverMediaId,
                                 final BackendTypes.Callback<Boolean> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("article_entity", articleId != null ? articleId : "");
                    if (coverMediaId != null && !coverMediaId.trim().isEmpty()) {
                        JSONObject cover = new JSONObject();
                        cover.put("media_category", "TweetImage");
                        cover.put("media_id", coverMediaId.trim());
                        vars.put("cover_media", cover);
                    } else {
                        vars.put("cover_media", JSONObject.NULL);
                    }
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, "articleUpdateCover", vars);
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                } catch (Throwable t) {
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void publish(final String articleId, final String conversationControl,
                        final String tweetText,
                        final BackendTypes.Callback<String> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("article_entity", articleId != null ? articleId : "");
                    if (conversationControl != null && !conversationControl.trim().isEmpty()) {
                        String mode = conversationControl.trim();
                        if ("Followers".equals(mode)) mode = "Community";
                        JSONObject cc = new JSONObject();
                        cc.put("mode", mode);
                        vars.put("conversation_control", cc);
                    }
                    if (tweetText != null && !tweetText.trim().isEmpty()) {
                        vars.put("tweet_text", tweetText.trim());
                    }
                    vars.put("visibility_setting", "Public");
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, "articlePublish", vars);
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    String tid = "";
                    if (res.json != null) {
                        JSONObject data = res.json.optJSONObject("data");
                        JSONObject pub = data != null ? data.optJSONObject("articleentity_publish") : null;
                        JSONObject tweetResults = pub != null ? pub.optJSONObject("tweet_results") : null;
                        if (tweetResults != null) {
                            tid = tweetResults.optString("rest_id", "");
                        }
                    }
                    if (tid == null || tid.isEmpty()) {
                        tid = StockHarpyBackend.findFirstStringByKey(res.json, "rest_id", 0);
                    }
                    StockHttpJsonEngine.postSuccess(callback, tid != null ? tid : "");
                } catch (Throwable t) {
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void unpublish(final String articleId,
                          final BackendTypes.Callback<Boolean> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("article_entity", articleId != null ? articleId : "");
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, "articleUnpublish", vars);
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                } catch (Throwable t) {
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void deleteArticle(final String articleId,
                              final BackendTypes.Callback<Boolean> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("article_entity", articleId != null ? articleId : "");
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, "articleDelete", vars);
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                } catch (Throwable t) {
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void createDraftRich(
            final String title, final List<BackendTypes.ArticleBlock> blocks,
            final String coverMediaId,
            final BackendTypes.Callback<BackendTypes.ArticleEntityItem> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("title", title != null ? title : "");
                    vars.put("content_state", buildRichDraftJsContentState(blocks));
                    if (coverMediaId != null && !coverMediaId.trim().isEmpty()) {
                        JSONObject cover = new JSONObject();
                        cover.put("media_category", "TweetImage");
                        cover.put("media_id", coverMediaId.trim());
                        vars.put("cover_media", cover);
                    } else {
                        vars.put("cover_media", JSONObject.NULL);
                    }
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, "articleCreateDraft", vars);
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    BackendTypes.ArticleEntityItem item = TwitterJsonParser.parseSingleArticle(res.json);
                    if (item == null) {
                        item = new BackendTypes.ArticleEntityItem();
                        String rid = StockHarpyBackend.findFirstStringByKey(res.json, "rest_id", 0);
                        item.restId = rid != null ? rid : "";
                        item.title = title != null ? title : "";
                    }
                    StockHttpJsonEngine.postSuccess(callback, item);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "createDraftRich article failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    @Override
    public void updateContentRich(final String articleId,
                                  final List<BackendTypes.ArticleBlock> blocks,
                                  final BackendTypes.Callback<Boolean> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("article_entity", articleId != null ? articleId : "");
                    vars.put("content_state", buildRichDraftJsContentState(blocks));
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, "articleUpdateContent", vars);
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "updateContentRich article failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }
}
