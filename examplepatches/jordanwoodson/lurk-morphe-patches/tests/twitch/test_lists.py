#!/usr/bin/env python3
"""Hide streams (TwitchLists) on answers shaped like Twitch's own, with the real StreamFilter (no APK).

Pins which lists lose an item and which keep it, that the next page still starts after the last item Twitch sent, and
that an answer with nothing to hide, or one it can't read, reaches the app byte for byte.
"""
import sys
from pathlib import Path
sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import run
from json_double import JSON_DOUBLE

PROBE = r'''
import io.github.jordanwoodson.extension.shared.settings.Settings;
import io.github.jordanwoodson.extension.shared.twitch.TwitchLists;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.json.*;

public class TwitchListsProbe {
    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }

    static void hide(String channels, String categories, String words) {
        Settings.values.clear();
        Settings.values.putAll(Map.of("stream_filter", "true", "stream_blocked_channels", channels,
                "stream_blocked_categories", categories, "stream_blocked_words", words));
    }

    static byte[] prune(byte[] body) throws Exception {
        Method prune = TwitchLists.class.getDeclaredMethod("prune", byte[].class);
        prune.setAccessible(true);
        return (byte[]) prune.invoke(null, (Object) body);
    }

    static byte[] bytes(String json) { return json.replace('\'', '"').getBytes(StandardCharsets.UTF_8); }

    /** The ids left in the answer, in order; the cursors and tracking ids too. */
    static String left(String json) throws Exception {
        String pruned = new String(prune(bytes(json)), StandardCharsets.UTF_8);
        List<String> ids = new ArrayList<>();
        java.util.regex.Matcher id = java.util.regex.Pattern.compile("\"(?:id|cursor|trackingID)\":\"([^\"]+)\"").matcher(pruned);
        while (id.find()) ids.add(id.group(1));
        return String.join(" ", ids);
    }

    static void untouched(String json, String what) throws Exception {
        byte[] body = bytes(json);
        check(prune(body) == body, what);
    }

    static String stream(String id, String login, String game, String title, String tag) {
        return "{'id':'" + id + "','broadcaster':{'login':'" + login + "','displayName':'" + login.toUpperCase()
            + "','broadcastSettings':{'title':'" + title + "'}},'game':{'name':'" + game + "','displayName':'" + game
            + "'},'freeformTags':[{'name':'" + tag + "'}]}";
    }

    /** As Twitch's native queries ask for a stream: the name and title are in fields of other names. */
    static String nativeStream(String id, String login, String title, String tag) {
        return "{'streamBroadcaster':{'login':'" + login + "','displayName':'" + login.toUpperCase() + "','stream':{'game':{'name':'Chess'}},"
            + "'broadcastSettings':{'title':'" + title + "'}},'id':'" + id + "','streamTitle':'" + title + "','streamTags':[],"
            + "'broadcaster':{'primaryColorHex':null,'channel':{'socialMedias':[]}},'game':{'name':'Chess'},"
            + "'freeformTags':[{'name':'" + tag + "'}]}";
    }

    static String edge(String cursor, String node) { return "{'cursor':'" + cursor + "','node':" + node + "}"; }

    static String list(String... edges) {
        return "{'edges':[" + String.join(",", edges) + "],'pageInfo':{'hasNextPage':true}}";
    }

    static String data(String name, String value) { return "[{'data':{'" + name + "':" + value + "}}]"; }

    public static void main(String[] args) throws Exception {
        String a = stream("a", "anna", "Chess", "Blitz all day", "English");
        String b = stream("b", "bert", "Slots", "Big wins", "Casino");
        String c = stream("c", "carl", "Chess", "Giveaway tonight", "Deutsch");
        String browse = data("streams", list(edge("1", a), edge("2", b), edge("3", c)));

        hide("", "", "");
        untouched(browse, "nothing to hide");
        hide("nobody", "Poker", "win");
        untouched(browse, "nothing that matches: a word is a whole word");
        hide("@Anna", "", "");
        check(left(browse).equals("2 b 3 c"), "by channel: " + left(browse));
        hide("", "slots", "");
        check(left(browse).equals("1 a 3 c"), "by category: " + left(browse));
        hide("", "", "deutsch, big wins");
        check(left(browse).equals("3 a"), "by title and tag, and the next page starts after the last of Twitch's: " + left(browse));
        hide("anna, bert, carl", "", "");
        String empty = new String(prune(bytes(browse)), StandardCharsets.UTF_8);
        check(empty.equals("[{\"data\":{\"streams\":{\"edges\":[],\"pageInfo\":{\"hasNextPage\":false}}}}]"),
            "a list without items has no next page: " + empty);

        String renamed = data("streams", list(edge("1", nativeStream("a", "anna", "Blitz", "English")),
            edge("2", nativeStream("b", "bert", "Openings", "Deutsch")), edge("3", nativeStream("c", "carl", "Endgames", "English"))));
        hide("bert", "", "blitz");
        check(left(renamed).equals("3 c"), "by the native queries' own field names: " + left(renamed));

        hide("bert", "Chess", "casino");
        String category = data("game", "{'id':'g','streams':" + list(edge("1", a), edge("2", b)) + "}");
        check(left(category).equals("g 2 a"), "a category's own page ignores hidden categories: " + left(category));

        String clips = data("game", "{'clips':" + list(edge("1", "{'slug':'s','title':'Big wins','video':{'id':'v'},'broadcaster':{'login':'anna'}}"),
            edge("2", "{'id':'c','title':'Other','video':null,'broadcaster':{'login':'anna'}}")) + "}");
        hide("", "", "big wins");
        check(left(clips).equals("2 c"), "a clip's own title, not that of the video it is from: " + left(clips));

        // Home: what the feed wraps an item in, an ad, a shelf, and a page the feed goes on from by itself.
        hide("bert", "", "");
        String clip = "{'id':'clip','title':'x','broadcaster':{'login':'bert'},'game':{'displayName':'Chess'}}";
        String video = "{'id':'vod','title':'x','owner':{'login':'bert'}}";
        String feed = "{'fallbackCursor':'f','isEndOfContent':false,'pageInfo':{'hasNextPage':true},'edges':["
            + edge("1", "{'content':" + b + "}") + "," + edge("2", "{'id':'ad','adSessionID':'s'}") + ","
            + edge("3", "{'content':" + clip + "}") + "," + edge("4", "{'video':" + video + "}") + ","
            + edge("5", "{'title':'Shelf','items':[{'content':" + b + "},{'content':" + a + "}]}") + ","
            + edge("6", "{'title':'Shelf','items':[{'content':" + b + "}]}") + "]}";
        check(left(data("feedItems", feed)).equals("2 ad 6 a"), "Home's feed: " + left(data("feedItems", feed)));
        String only = "{'fallbackCursor':'f','pageInfo':{'hasNextPage':true},'edges':[" + edge("1", "{'content':" + b + "}") + "]}";
        check(new String(prune(bytes(data("feedItems", only))), StandardCharsets.UTF_8).contains("\"hasNextPage\":true"),
            "the feed goes on after an empty page");
        hide("", "", "x");
        String titled = "{'pageInfo':{'hasNextPage':true},'edges':[" + edge("1", "{'content':" + clip + "}") + "," + edge("2", "{'video':" + video + "}") + "]}";
        check(left(data("feedItems", titled)).equals("2 vod"), "one item of a page stays when there are more pages: " + left(data("feedItems", titled)));
        hide("bert", "", "x");
        check(left(data("feedItems", titled)).isEmpty(), "but never a hidden channel's: " + left(data("feedItems", titled)));

        // Groups of channels: the name is beside the stream.
        String item = "{'user':{'login':'bert'},'content':{'id':'b','broadcaster':{'broadcastSettings':{'title':'Hi'}}}}";
        String groups = data("personalSections", "[{'type':'FOLLOWED_SECTION','items':[" + item + "]},{'type':'POPULAR_SECTION','items':[" + item + "]}]");
        check(left(groups).equals("b"), "followed channels stay: " + left(groups));

        // Search: a channel found by its name goes by its name only; the tracking list keeps pace with the results.
        String channel = "{'id':'u1','login':'anna','broadcastSettings':{'title':'Blitz'},'stream':{'game':{'name':'Slots'}}}";
        String other = "{'id':'u2','login':'bert','stream':null}";
        String results = "{'trackingEdges':[{'trackingID':'t1'},{'trackingID':'t2'}],'items':[" + channel + "," + other + "]}";
        hide("bert", "slots", "blitz");
        check(left(data("searchFor", "{'channels':" + results + "}")).equals("t1 u1"), "channels by name");
        check(left(data("searchFor", "{'relatedLiveChannels':" + results + "}")).equals(""), "live channels by everything");
        String found = "{'items':[{'id':'v1','vodTitle':'Blitz','owner':{'login':'carl'}},{'id':'v2','vodTitle':'Hi','owner':{'login':'carl'}}]}";
        check(left(data("searchFor", "{'videos':" + found + "}")).equals("v2"), "videos by their title");
        String suggestions = data("searchSuggestions", "{'edges':[" + "{'node':{'id':'s1','content':{'user':" + other + "}}},"
            + "{'node':{'id':'s2','content':{'user':" + channel + "}}},{'node':{'id':'s3','content':{'game':{'name':'Slots'}}}}]}");
        check(left(suggestions).equals("s2 u1 s3"), "suggestions: " + left(suggestions));

        // Everything else is not a list to look through, and the answers of one request keep their places.
        hide("anna, bert, carl", "Chess, Slots", "x");
        untouched("{'data':{'user':{'stream':" + a + ",'videos':" + list(edge("1", video)) + "}}}", "a channel's own page");
        untouched("{'data':{'currentUser':{'followedLiveUsers':" + list(edge("1", a)) + "}}}", "Following");
        untouched("{'data':{'games':" + list(edge("1", "{'id':'g','name':'Chess'}")) + "}}", "the categories");
        untouched("{'data':{'searchFor':null},'errors':[]}", "a refused search");
        untouched("not json", "an answer that isn't JSON");
        String batch = "[{'data':{'x':{'id':'first'}}}," + browse.substring(1, browse.length() - 1) + ",{'data':null}]";
        check(new JSONArray(new String(prune(bytes(batch)), StandardCharsets.UTF_8)).length() == 3, "one answer for each request");

        System.out.println("PASS: Hide streams leaves items out of Home, Browse and search answers by channel, category and "
            + "word, keeps Following, channel pages and hidden categories' own pages, and keeps paging and unknown answers intact");
    }
}
'''

if __name__ == '__main__':
    run('TwitchListsProbe', ['twitch/TwitchLists.java', 'StreamFilter.java', 'ChatFilter.java'], PROBE,
        extra=JSON_DOUBLE)
