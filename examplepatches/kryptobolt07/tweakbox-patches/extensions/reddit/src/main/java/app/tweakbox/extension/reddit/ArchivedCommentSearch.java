package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** The in-post search uses SearchComments and a single post_ids filter, unlike the global search panes. */
final class ArchivedCommentSearch {
    private static final String PREFIX = "tbx_comments:";
    private ArchivedCommentSearch() {}

    static String scope(JSONObject vars) {
        JSONArray filters = vars == null ? null : vars.optJSONArray("filters");
        if (filters == null || vars.optString("query", "").trim().isEmpty()) return null;
        String post = null;
        for (int i = 0; i < filters.length(); i++) {
            JSONObject item = filters.optJSONObject(i);
            if (item == null || !"post_ids".equals(item.optString("key"))) continue;
            if (post != null) return null;
            String id = Archive.bare(item.optString("value", null), "t3_");
            if (id == null) return null;
            post = "t3_" + id;
        }
        return post;
    }

    /** Whether this asks for a later page of ours, which Reddit must never see. */
    static boolean continues(JSONObject vars) {
        return vars != null && vars.optString("afterCursor", "").startsWith(PREFIX);
    }

    static JSONObject reply(ArchiveComments.Held held, JSONObject vars, ArchiveComments.Source source)
            throws JSONException {
        return reply(held, vars, source, ArchiveModel.NO_ICONS);
    }

    static JSONObject reply(ArchiveComments.Held held, JSONObject vars, ArchiveComments.Source source,
                            ArchiveModel.Icons icons) throws JSONException {
        if (held == null || !held.key.equals(scope(vars)) || !NsfwPolicy.visible(held.post)) return null;
        String query = vars.getString("query").trim().toLowerCase(Locale.ROOT);
        String cursor = vars.optString("afterCursor", "");
        int offset = 0;
        if (!cursor.isEmpty()) {
            if (!cursor.startsWith(PREFIX)) return null;
            try { offset = Integer.parseInt(cursor.substring(PREFIX.length())); }
            catch (NumberFormatException invalid) { return null; }
            if (offset < 0) return null;
        }
        int limit = Math.max(1, Math.min(50, vars.optInt("pageSize", 25)));
        JSONObject post = ArchiveModel.post(held.post, held.where, icons);
        if (post == null) return null;
        post.put("title", post.getString("postTitle"));
        JSONArray edges = new JSONArray();
        List<JSONObject> matches = new ArrayList<>();
        int reads = 0;
        boolean more;
        // Share the exact chunks used by the reader. Neither the query nor an account goes to the archive.
        synchronized (held) {
            if (offset > held.size()) return null;
            while (matches.size() < limit) {
                if (offset == held.size()) {
                    if (held.complete() || reads++ >= 2) break;
                    if (!held.load(source)) {
                        // Show what was found; the next page asks again.
                        if (matches.isEmpty()) return null;
                        break;
                    }
                    continue;
                }
                JSONObject row = held.at(offset++);
                String text = row.optString("body", "");
                if (!ThreadRecovery.usable(text) || !text.toLowerCase(Locale.ROOT).contains(query)) continue;
                matches.add(row);
            }
            Set<String> authors = new LinkedHashSet<>();
            addAuthor(authors, held.post);
            for (JSONObject row : matches) addAuthor(authors, row);
            if (!authors.isEmpty()) AuthorIcons.prefetchCurrent(authors);
            for (JSONObject row : matches) {
                JSONObject comment = ArchiveModel.comment(row, held.post, icons);
                if (comment == null) continue;
                comment.put("postInfo", post).put("authorInfo", SearchRows.searchPerson(row, icons))
                        .put("parent", new JSONObject().put("id", row.optString("parent_id", held.key)));
                edges.put(new JSONObject().put("node", comment));
            }
            more = offset < held.size() || !held.complete();
        }
        JSONObject info = new JSONObject().put("__typename", "PageInfo").put("hasNextPage", more)
                .put("endCursor", more ? PREFIX + offset : JSONObject.NULL);
        JSONObject comments = new JSONObject().put("edges", edges).put("pageInfo", info)
                .put("feedMetadata", JSONObject.NULL);
        JSONObject search = new JSONObject().put("dynamic", new JSONObject().put("modifiers", JSONObject.NULL))
                .put("general", new JSONObject().put("comments", comments));
        return new JSONObject().put("data", new JSONObject().put("search", search));
    }

    private static void addAuthor(Set<String> authors, JSONObject record) {
        String author = record == null ? "" : record.optString("author", "");
        if (!ArchiveModel.deletedName(author)) authors.add(author);
    }
}
