package app.ra1nify.f4t.extension.twitter.stock;

import android.util.Log;

import app.ra1nify.f4t.extension.twitter.TweetModel;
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
                    BackendTypes.PageResult<TweetModel> page =
                            TwitterJsonParser.parseTweetPage(res.json, hidePromoted);
                    if (page != null) {
                        feed.tweets.addAll(page.items);
                        feed.bottomCursor = page.bottomCursor != null ? page.bottomCursor : "";
                        feed.topCursor = page.topCursor != null ? page.topCursor : "";
                    }
                    List<BackendTypes.TrendItem> trends = TwitterJsonParser.parseTrends(res.json);
                    if (trends != null) {
                        feed.trends.addAll(trends);
                    }
                    if (feed.tweets.isEmpty() && feed.trends.isEmpty() && hasGraphqlErrors(res.json)) {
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
