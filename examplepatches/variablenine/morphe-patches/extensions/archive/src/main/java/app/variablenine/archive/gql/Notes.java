package app.variablenine.archive.gql;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** What is known about the things of a page that come from the archive, beyond what the archive stored. */
public final class Notes {

    /** Ids of the things Reddit was asked about by id, and gave an answer about. */
    public final Set<String> asked = new HashSet<>();
    /** What Reddit returned for a thing, by id. Asked and not in here: Reddit returns nothing for it. */
    public final Map<String, JSONObject> now = new HashMap<>();
    /** Titles of posts that the archive stored separately from a comment, by post id. */
    public final Map<String, String> titles = new HashMap<>();
    /** Whether the archive has a post marked as mature, by post id, for posts that comments are under. */
    public final Map<String, Boolean> mature = new HashMap<>();
    /** Ids of the posts that comments are under which Reddit was asked about by id, and gave an answer about. */
    public final Set<String> postsAsked = new HashSet<>();
    /** What Reddit returned for such a post, by post id. Asked and not in here: Reddit returns nothing for it. */
    public final Map<String, JSONObject> posts = new HashMap<>();
}
