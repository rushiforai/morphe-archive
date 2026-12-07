package io.github.sabopura.violatv.watch;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import io.github.sabopura.violatv.ads.StitchedAds;

/**
 * One listed channel as Twitch's public GQL tells it, without the account (the app's public Client-ID): its name and,
 * while it is live, its stream's id, title and game. The answer is held to [MOST_BYTES]; a channel that is gone or
 * whose part of the answer is broken is skipped, and the texts are cut to a length a notification can show.
 */
final class Live {
    static final String QUERY = "query($logins:[String!]){users(logins:$logins){login displayName "
            + "stream{id title game{name displayName}}}}";
    /** About 400 bytes a channel; anything near this is not Twitch's answer to this question. */
    static final int MOST_BYTES = 256 * 1024;
    static final int LONGEST = 200;

    final String login;
    final String name;
    /** The live stream's id, or null while the channel is offline. */
    final String stream;
    final String title;
    /** The game's name and its name in the viewer's language (either may be ""). */
    final String game;
    final String gameShown;

    Live(String login, String name, String stream, String title, String game, String gameShown) {
        this.login = login;
        this.name = name;
        this.stream = stream;
        this.title = title;
        this.game = game;
        this.gameShown = gameShown;
    }

    /** The channels [logins] as they are now, or null when the network or the answer fails (the next run tries again). */
    static List<Live> ask(String[] logins) {
        try {
            JSONObject body = new JSONObject().put("query", QUERY).put("variables", new JSONObject().put("logins", new JSONArray(logins)));
            return read(new JSONObject(StitchedAds.fetchText(StitchedAds.GQL, body.toString(), MOST_BYTES)).getJSONObject("data"));
        } catch (Exception unanswered) {
            // A slow or refused network is no failure of the feature: the job runs again.
            return null;
        }
    }

    /** The channels in GQL's "data", up to Watch.MOST; a missing user (null) or a broken one is skipped. */
    static List<Live> read(JSONObject data) {
        List<Live> channels = new ArrayList<>();
        JSONArray users = data.optJSONArray("users");
        for (int i = 0; users != null && i < users.length() && channels.size() < Watch.MOST; i++) {
            JSONObject user = users.optJSONObject(i);
            String login = user == null ? "" : cut(user.optString("login"));
            if (login.isEmpty()) continue;
            String name = cut(user.optString("displayName"));
            JSONObject stream = user.optJSONObject("stream");
            String id = stream == null ? "" : cut(stream.optString("id"));
            JSONObject game = stream == null ? null : stream.optJSONObject("game");
            channels.add(new Live(login, name.isEmpty() ? login : name, id.isEmpty() ? null : id, stream == null ? "" : cut(stream.optString("title")),
                    game == null ? "" : cut(game.optString("name")), game == null ? "" : cut(game.optString("displayName"))));
        }
        return channels;
    }

    /** [text] without a JSON null and cut to LONGEST characters. */
    static String cut(String text) {
        if (text == null || "null".equals(text)) return "";
        return text.length() > LONGEST ? text.substring(0, LONGEST) : text;
    }

    /** The game's name as the viewer reads it: Twitch's name in the viewer's language when it has one. */
    String gameName() {
        return gameShown.isEmpty() ? game : gameShown;
    }
}
