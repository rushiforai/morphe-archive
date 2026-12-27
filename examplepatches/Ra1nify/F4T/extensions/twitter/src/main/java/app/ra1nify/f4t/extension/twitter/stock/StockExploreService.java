package app.ra1nify.f4t.extension.twitter.stock;

import android.util.Log;

import app.ra1nify.f4t.extension.twitter.ListModel;
import app.ra1nify.f4t.extension.twitter.TweetModel;
import app.ra1nify.f4t.extension.twitter.UserModel;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.ExploreTypes;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Stock Explore backend using the existing Explore + TimelineById GraphQL operations.
 * Server-side segmented timelines become Explore tabs; each tab timeline is parsed into
 * tweets and trend entries.
 */
final class StockExploreService {

    private static final String TAG = "F4TStockP0";

    private StockExploreService() {
    }

    static void fetchTabs(final StockHarpyBackend.ActiveUserProvider env,
                          final BackendTypes.Callback<List<ExploreTypes.ExploreTab>> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "explore", new JSONObject());
                    if (res == null || !res.ok) {
                        StockHttpJsonEngine.postError(callback,
                                StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    List<ExploreTypes.ExploreTab> tabs = parseExploreTabs(res.json);
                    if (tabs.isEmpty() && hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback,
                                StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, tabs);
                } catch (Throwable t) {
                    Log.w(TAG, "explore tabs failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    static void fetchTimeline(final StockHarpyBackend.ActiveUserProvider env,
                              final String timelineId, final String cursor,
                              final BackendTypes.Callback<ExploreTypes.ExploreFeed> callback) {
        final long uid = env.getActiveUserId();
        final boolean hidePromoted = env.isHidePromotedEnabled();
        final String cleanId = timelineId != null ? timelineId.trim() : "";
        if (cleanId.isEmpty()) {
            StockHttpJsonEngine.postError(callback,
                    BackendTypes.Error.of(BackendTypes.ErrorKind.UNSUPPORTED,
                            "Missing explore timeline id"));
            return;
        }

        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("timelineId", cleanId);
                    vars.put("count", 25);
                    if (cursor != null && !cursor.isEmpty()) vars.put("cursor", cursor);
                    StockHttpJsonEngine.HttpJsonResult res = StockHttpJsonEngine
                            .executeGraphqlPostRead(uid, "timelineById", vars);
                    if (res == null || !res.ok) {
                        StockHttpJsonEngine.postError(callback,
                                StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    ExploreTypes.ExploreFeed feed = new ExploreTypes.ExploreFeed();
                    fillFeed(feed, res.json, hidePromoted);
                    if (feed.tweets.isEmpty() && feed.trends.isEmpty()
                            && feed.users.isEmpty() && feed.lists.isEmpty()
                            && hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback,
                                StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, feed);
                } catch (Throwable t) {
                    Log.w(TAG, "explore timeline failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    // GetAiTrendById($trendId) returns only post_timeline ids; load tweets via timelineById.
    static void fetchAiTrend(final StockHarpyBackend.ActiveUserProvider env,
                             final String trendId,
                             final BackendTypes.Callback<ExploreTypes.ExploreFeed> callback) {
        final long uid = env.getActiveUserId();
        final boolean hidePromoted = env.isHidePromotedEnabled();
        final String cleanId = trendId != null ? trendId.trim() : "";
        if (cleanId.isEmpty()) {
            StockHttpJsonEngine.postError(callback,
                    BackendTypes.Error.of(BackendTypes.ErrorKind.UNSUPPORTED,
                            "Missing AI trend id"));
            return;
        }
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("trendId", cleanId);
                    StockHttpJsonEngine.HttpJsonResult res = StockHttpJsonEngine
                            .executeGraphqlPostRead(uid, "aiTrendById", vars);
                    if (res == null || !res.ok) {
                        StockHttpJsonEngine.postError(callback,
                                StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    ExploreTypes.ExploreFeed feed = new ExploreTypes.ExploreFeed();
                    fillFeed(feed, res.json, hidePromoted);
                    List<String> timelineIds = extractTimelineIds(res.json);
                    if (!timelineIds.isEmpty() && feed.tweets.isEmpty()) {
                        fetchTimelineIntoFeed(uid, hidePromoted, timelineIds.get(0), feed);
                    }
                    if (feed.tweets.isEmpty() && feed.users.isEmpty() && feed.lists.isEmpty()
                            && hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback,
                                StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, feed);
                } catch (Throwable t) {
                    Log.w(TAG, "explore ai trend failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    // GetTopicPage($rest_id) returns a page body of timeline ids; load tweets via timelineById.
    static void fetchTopicPage(final StockHarpyBackend.ActiveUserProvider env,
                               final String timelineId,
                               final BackendTypes.Callback<ExploreTypes.ExploreFeed> callback) {
        final long uid = env.getActiveUserId();
        final boolean hidePromoted = env.isHidePromotedEnabled();
        final String cleanId = timelineId != null ? timelineId.trim() : "";
        if (cleanId.isEmpty()) {
            StockHttpJsonEngine.postError(callback,
                    BackendTypes.Error.of(BackendTypes.ErrorKind.UNSUPPORTED,
                            "Missing topic id"));
            return;
        }
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    JSONObject vars = new JSONObject();
                    vars.put("rest_id", cleanId);
                    StockHttpJsonEngine.HttpJsonResult res = StockHttpJsonEngine
                            .executeGraphqlPostRead(uid, "topicPage", vars);
                    if (res == null || !res.ok) {
                        StockHttpJsonEngine.postError(callback,
                                StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    ExploreTypes.ExploreFeed feed = new ExploreTypes.ExploreFeed();
                    fillFeed(feed, res.json, hidePromoted);
                    List<String> timelineIds = extractTimelineIds(res.json);
                    if (!timelineIds.isEmpty() && feed.tweets.isEmpty()) {
                        fetchTimelineIntoFeed(uid, hidePromoted, timelineIds.get(0), feed);
                    }
                    if (feed.tweets.isEmpty() && feed.users.isEmpty() && feed.lists.isEmpty()
                            && hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback,
                                StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, feed);
                } catch (Throwable t) {
                    Log.w(TAG, "explore topic page failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    private static void fillFeed(ExploreTypes.ExploreFeed feed, JSONObject json,
                                 boolean hidePromoted) {
        if (feed == null || json == null) return;
        BackendTypes.PageResult<TweetModel> page =
                TwitterJsonParser.parseTweetPage(json, hidePromoted);
        if (page != null && page.items != null) {
            feed.tweets.addAll(page.items);
            if (page.bottomCursor != null && !page.bottomCursor.isEmpty()) {
                feed.bottomCursor = page.bottomCursor;
            }
            if (page.topCursor != null && !page.topCursor.isEmpty()) {
                feed.topCursor = page.topCursor;
            }
        }
        BackendTypes.PageResult<UserModel> users = TwitterJsonParser.parseUserPage(json);
        if (users != null && users.items != null) {
            feed.users.addAll(users.items);
        }
        BackendTypes.PageResult<ListModel> lists = TwitterJsonParser.parseListPage(json);
        if (lists != null && lists.items != null) {
            feed.lists.addAll(lists.items);
        }
        List<BackendTypes.TrendItem> trends = TwitterJsonParser.parseTrends(json);
        if (trends != null) {
            feed.trends.addAll(trends);
        }
    }

    private static void fetchTimelineIntoFeed(long uid, boolean hidePromoted,
                                              String timelineId, ExploreTypes.ExploreFeed feed)
            throws Exception {
        JSONObject vars = new JSONObject();
        vars.put("timelineId", timelineId);
        vars.put("count", 25);
        StockHttpJsonEngine.HttpJsonResult res = StockHttpJsonEngine
                .executeGraphqlPostRead(uid, "timelineById", vars);
        if (res != null && res.ok) {
            fillFeed(feed, res.json, hidePromoted);
        }
    }

    // Landing timeline ids: AI trend page.post_timelines[].post_timeline{id};
    // topic page_body Timeline{id} / SegmentedTimelines.timelines[].timeline{id}.
    private static List<String> extractTimelineIds(JSONObject root) {
        List<String> out = new ArrayList<>();
        collectTimelineIds(root, out, 0);
        return out;
    }

    private static void collectTimelineIds(Object node, List<String> out, int depth) {
        if (node == null || depth > 24) return;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            JSONArray postTimelines = obj.optJSONArray("post_timelines");
            if (postTimelines != null) {
                for (int i = 0; i < postTimelines.length(); i++) {
                    JSONObject entry = postTimelines.optJSONObject(i);
                    JSONObject timeline = entry != null ? entry.optJSONObject("post_timeline") : null;
                    addTimelineId(out, timeline != null ? optString(timeline, "id") : "");
                }
            }
            if ("Timeline".equals(optString(obj, "__typename"))) {
                addTimelineId(out, optString(obj, "id"));
            }
            JSONArray timelines = obj.optJSONArray("timelines");
            if (timelines != null) {
                for (int i = 0; i < timelines.length(); i++) {
                    JSONObject seg = timelines.optJSONObject(i);
                    JSONObject timeline = seg != null ? seg.optJSONObject("timeline") : null;
                    addTimelineId(out, timeline != null ? optString(timeline, "id") : "");
                }
            }
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                collectTimelineIds(obj.opt(keys.next()), out, depth + 1);
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                collectTimelineIds(arr.opt(i), out, depth + 1);
            }
        }
    }

    private static void addTimelineId(List<String> out, String id) {
        if (id != null && !id.isEmpty() && !out.contains(id)) out.add(id);
    }

    static List<ExploreTypes.ExploreTab> parseExploreTabs(JSONObject root) {
        List<ExploreTypes.ExploreTab> out = new ArrayList<>();
        if (root == null) return out;
        JSONObject data = root.optJSONObject("data");
        if (data == null) data = root;
        JSONObject pageBody = null;
        JSONObject explorePage = data.optJSONObject("explore_page");
        if (explorePage == null) explorePage = findObjectByKey(data, "explore_page", 0);
        if (explorePage != null) pageBody = explorePage.optJSONObject("page_body");
        if (pageBody == null) pageBody = findObjectByKey(data, "page_body", 0);
        if (pageBody == null) return out;

        JSONArray timelines = pageBody.optJSONArray("timelines");
        if (timelines == null) {
            JSONObject segmented = pageBody.optJSONObject("SegmentedTimelines");
            if (segmented == null) segmented = pageBody.optJSONObject("segmented_timelines");
            if (segmented != null) timelines = segmented.optJSONArray("timelines");
        }
        if (timelines != null) {
            Set<String> seenIds = new HashSet<>();
            for (int i = 0; i < timelines.length(); i++) {
                JSONObject seg = timelines.optJSONObject(i);
                if (seg == null) continue;
                JSONObject timeline = seg.optJSONObject("timeline");
                String timelineId = timeline != null ? optString(timeline, "id") : "";
                if (timelineId.isEmpty()) timelineId = optString(seg, "timeline_id");
                if (timelineId.isEmpty()) timelineId = optString(seg, "timelineId");
                if (timelineId.isEmpty()) continue;
                String id = optString(seg, "id");
                if (id.isEmpty()) id = timelineId;
                if (!seenIds.add(id + "|" + timelineId)) continue;
                String title = optString(seg, "label_text");
                if (title.isEmpty()) title = optString(seg, "labelText");
                if (title.isEmpty()) title = optString(seg, "title");
                if (title.isEmpty()) title = optString(seg, "name");
                String icon = extractIcon(seg.opt("label_icon"));
                ExploreTypes.ExploreTab tab = new ExploreTypes.ExploreTab(id, title, icon, timelineId);
                JSONObject scribe = seg.optJSONObject("scribe_config");
                if (scribe != null) {
                    tab.section = optString(scribe, "section");
                }
                out.add(tab);
            }
        }
        if (out.isEmpty()) {
            String fallbackId = optString(pageBody, "id");
            if (!fallbackId.isEmpty()) {
                String typename = optString(pageBody, "__typename");
                if (typename.isEmpty() || "Timeline".equals(typename)) {
                    out.add(new ExploreTypes.ExploreTab("for_you", "", "", fallbackId));
                }
            }
        }
        return out;
    }

    private static String extractIcon(Object raw) {
        if (raw == null || raw == JSONObject.NULL) return "";
        if (raw instanceof String) return ((String) raw).trim();
        if (raw instanceof JSONObject) {
            JSONObject obj = (JSONObject) raw;
            String[] keys = new String[]{"icon_name", "iconName", "name", "type", "icon", "value"};
            for (int i = 0; i < keys.length; i++) {
                String value = optString(obj, keys[i]);
                if (!value.isEmpty()) return value;
            }
        }
        return "";
    }

    private static String optString(JSONObject obj, String key) {
        if (obj == null || key == null || !obj.has(key) || obj.isNull(key)) return "";
        Object value = obj.opt(key);
        if (value instanceof String) return ((String) value).trim();
        if (value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        return "";
    }

    private static boolean hasGraphqlErrors(JSONObject root) {
        if (root == null) return false;
        JSONArray errors = root.optJSONArray("errors");
        return errors != null && errors.length() > 0;
    }

    private static JSONObject findObjectByKey(Object node, String targetKey, int depth) {
        if (depth > 64) return null;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            JSONObject direct = obj.optJSONObject(targetKey);
            if (direct != null) return direct;
            Iterator<String> it = obj.keys();
            while (it.hasNext()) {
                JSONObject hit = findObjectByKey(obj.opt(it.next()), targetKey, depth + 1);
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
}
