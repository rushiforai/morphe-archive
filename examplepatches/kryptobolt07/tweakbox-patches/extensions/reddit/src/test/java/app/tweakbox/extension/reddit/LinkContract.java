package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Every tappable name we build must open what it names, the way Reddit's own replies link it. Reddit's shapes, read
 * from live replies: a feed card header links a community or a profile by its bare name ({@code r/news} → {@code news},
 * {@code u/alex} → {@code alex}); a profile's {@code u_} community is named {@code u/name} with type USER; a search tile
 * opens a community by bare name, and a {@code u_} name is sent to the profile by {@link ProfileLinks}.
 * One walker checks any node a builder returns, so a new builder is covered by adding it to the test's list.
 */
final class LinkContract {
    private LinkContract() {}

    static List<String> violations(Object node) {
        List<String> out = new ArrayList<>();
        walk(node, "$", out);
        return out;
    }

    private static void walk(Object node, String path, List<String> out) {
        if (node instanceof JSONArray) {
            JSONArray array = (JSONArray) node;
            for (int i = 0; i < array.length(); i++) walk(array.opt(i), path + "[" + i + "]", out);
            return;
        }
        if (!(node instanceof JSONObject)) return;
        JSONObject object = (JSONObject) node;
        check(object, path, out);
        Iterator<String> keys = object.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            walk(object.opt(key), path + "." + key, out);
        }
    }

    private static void check(JSONObject node, String path, List<String> out) {
        String type = node.optString("__typename");
        for (String key : new String[]{"detailsString", "prefixedName", "communityName", "authorName"}) {
            if (node.optString(key).regionMatches(true, 0, "r/u_", 0, 4)) {
                out.add(path + "." + key + " names a profile as a community");
            }
        }
        if ("MetadataCell".equals(type) && !node.isNull("detailsLink") && node.has("detailsLink")) {
            String label = node.optString("detailsString");
            String link = node.optString("detailsLink");
            if (!label.equals("r/" + link) && !label.equals("u/" + link)) {
                out.add(path + " header '" + label + "' links '" + link + "', not its bare name");
            }
        }
        if ("Subreddit".equals(type) && node.has("name") && node.has("prefixedName")) {
            String name = node.optString("name");
            if (!ArchiveModel.prefixed(name).equals(node.optString("prefixedName"))) {
                out.add(path + " community is labelled '" + node.optString("prefixedName") + "'");
            }
            boolean profile = ArchiveModel.profileOwner(name) != null;
            if (node.has("type") && profile != "USER".equals(node.optString("type"))) {
                out.add(path + " community type " + node.optString("type") + " for " + name);
            }
        }
        if ("SearchCommunityNavigationBehavior".equals(type)) {
            String name = node.optString("name");
            if (name.isEmpty() || name.contains("/")) out.add(path + " opens community '" + name + "'");
            if (ArchiveModel.profileOwner(name) != null && ProfileLinks.owner(name) == null) {
                out.add(path + " opens profile community '" + name + "' as a community");
            }
        }
        if ("SearchMediaPost".equals(type)) {
            JSONObject presentation = node.optJSONObject("presentation");
            JSONObject behaviors = node.optJSONObject("behaviors");
            JSONObject community = behaviors == null ? null : behaviors.optJSONObject("community");
            if (presentation != null && community != null && !ArchiveModel.prefixed(community.optString("name"))
                    .equals(presentation.optString("communityName"))) {
                out.add(path + " tile label and tap target differ");
            }
        }
    }
}
