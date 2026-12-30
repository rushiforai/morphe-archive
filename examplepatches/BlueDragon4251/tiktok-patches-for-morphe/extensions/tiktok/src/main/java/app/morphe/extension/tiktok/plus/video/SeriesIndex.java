package app.morphe.extension.tiktok.plus.video;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Bounded, memory-only index. Never follows pagination or loads a creator's profile. */
final class SeriesIndex {
    static final int CAPACITY = 384;
    private static final Pattern MARKER = Pattern.compile(
            "(?<![\\p{L}\\p{N}])(?:part(?:ie|e)?|pt|teil|folge|ep(?:isode)?|kapitel|chapter)"
                    + "[\\s.:#_-]{0,8}0*([1-9][0-9]{0,3})(?![\\p{L}\\p{N}])(?:\\s*(?:/|von|of)\\s*\\d+)?");
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}]{3,}");
    private static final Pattern NUMBER = Pattern.compile("[1-9][0-9]{0,22}");
    private static final Pattern HANDLE = Pattern.compile("[a-zA-Z0-9_.]{1,48}");
    private static final Set<String> IGNORED = new HashSet<>();
    static {
        Collections.addAll(IGNORED, "fyp", "fypp", "fypシ", "viral", "foryou", "foryoupage",
                "trending", "furdich", "fuerdich", "tiktok", "xyzbca",
                "deutsch", "german", "english", "teil", "part", "series",
                "und", "die", "der", "das", "den", "ich", "wie", "mit", "ist", "von", "fur",
                "mein", "meine", "ein", "eine", "the", "and", "for", "you", "this", "from",
                "watch", "video", "follow", "subscribe", "comment", "like", "reply", "antwort");
    }

    private final LinkedHashMap<String, Post> posts = new LinkedHashMap<>();

    static final class Post {
        final String aid, uid, handle, title, playlist;
        final Set<String> words;
        final int number;

        private Post(String aid, String uid, String handle, String title, String playlist,
                     Set<String> words, int number) {
            this.aid = aid;
            this.uid = uid;
            this.handle = handle;
            this.title = title;
            this.playlist = playlist;
            this.words = words;
            this.number = number;
        }

        static Post from(Object aweme) {
            String description = Model.string(aweme, "desc", "description");
            if (description.length() > 1024) description = description.substring(0, 1024);
            String normalized = Normalizer.normalize(description.toLowerCase(Locale.ROOT),
                    Normalizer.Form.NFKD).replaceAll("\\p{M}+", "");
            Matcher marker = MARKER.matcher(normalized);
            int number = marker.find() ? Integer.parseInt(marker.group(1)) : 0;
            Object playlist = Model.read(aweme, "mixInfo", "mixStruct");
            String id = Model.string(playlist, "mixId", "id");
            if (!NUMBER.matcher(id).matches()) id = "";
            if (number == 0 && !id.isEmpty()) {
                long order = Model.number(Model.read(playlist, "statis", "stats"), "currentEpisode");
                if (order > 0 && order < 10000) number = (int) order;
            }
            if (number == 0) return null;
            String aid = Model.string(aweme, "aid");
            Object author = Model.read(aweme, "author");
            String uid = Model.string(author, "uid");
            String handle = Model.string(author, "uniqueId");
            if (!NUMBER.matcher(aid).matches() || !NUMBER.matcher(uid).matches()
                    || !HANDLE.matcher(handle).matches()) return null;

            Object status = Model.read(aweme, "status");
            if (Model.number(status, "privateStatus") != 0 || Model.yes(status, "private")
                    || Model.yes(status, "delete")
                    || Model.yes(status, "prohibited") || Model.yes(status, "selfSee")
                    || Model.yes(status, "inReviewing") || Model.yes(aweme, "ad")
                    || Model.yes(author, "privateAccount") || Model.yes(author, "secret")
                    || Model.yes(author, "forcePrivateAccount")) return null;

            Set<String> words = new HashSet<>();
            Matcher matcher = WORD.matcher(marker.replaceAll(" "));
            while (matcher.find() && words.size() < 40) {
                String word = matcher.group();
                if (!IGNORED.contains(word) && !Character.isDigit(word.charAt(0))) words.add(word);
            }
            String label = description.replace('\n', ' ').trim();
            if (label.length() > 110) label = label.substring(0, 109) + "…";
            return new Post(aid, uid, handle, label, id, words, number);
        }

        String link() {
            return "https://www.tiktok.com/@" + handle + "/video/" + aid;
        }

        private boolean related(Post other) {
            if (!uid.equals(other.uid) || aid.equals(other.aid) || number == other.number) return false;
            if (!playlist.isEmpty() && !other.playlist.isEmpty()) return playlist.equals(other.playlist);
            // Number and author alone are not evidence of a shared series.
            int common = 0;
            int longest = 0;
            for (String token : words) {
                if (other.words.contains(token)) {
                    common++;
                    longest = Math.max(longest, token.length());
                }
            }
            int shorter = Math.min(words.size(), other.words.size());
            return (common >= 2 && common * 2 >= shorter)
                    || (common == 1 && (longest >= 10
                    || (words.size() == 1 && other.words.size() == 1 && longest >= 5)));
        }
    }

    synchronized Post remember(Object aweme) {
        Post post = Post.from(aweme);
        if (post == null) {
            if (!posts.isEmpty()) posts.remove(Model.string(aweme, "aid"));
            return null;
        }
        posts.remove(post.aid);
        posts.put(post.aid, post);
        if (posts.size() > CAPACITY) posts.remove(posts.keySet().iterator().next());
        return post;
    }

    synchronized List<Post> find(Post current) {
        List<Post> result = new ArrayList<>();
        if (current != null) {
            for (Post post : posts.values()) {
                if (current.related(post)) result.add(post);
            }
            Collections.sort(result, new Comparator<Post>() {
                @Override public int compare(Post one, Post two) {
                    return Integer.compare(one.number, two.number);
                }
            });
        }
        return result;
    }

    synchronized void clear() { posts.clear(); }
}
