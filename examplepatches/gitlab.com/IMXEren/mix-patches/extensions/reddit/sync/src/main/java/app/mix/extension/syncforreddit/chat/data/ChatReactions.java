/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.data;

import java.util.regex.Pattern;

/**
 * Reddit's chat reactions: animated Snoo emoji whose reaction key is the image's file name on
 * i.redd.it. The first {@link #QUICK} are the ones Reddit offers in the message menu.
 */
public final class ChatReactions {
    public static final int QUICK = 5;
    private static final String HOST = "https://i.redd.it/";
    private static final Pattern IMAGE_KEY = Pattern.compile("[a-z0-9]+\\.(gif|png)");

    /** Reaction key and the name Reddit uses as its alternative text, in Reddit's order. */
    public static final String[][] ALL = {
            {"foyijyyga7081.gif", "upvote"},
            {"jvuspmbga7081.gif", "joy"},
            {"8r21ukpfa7081.gif", "care"},
            {"2o3aooqfa7081.gif", "wave"},
            {"ytv3x0sfa7081.png", "doge"},
            {"mag7v6tfa7081.gif", "cry"},
            {"iuqmp7ufa7081.gif", "disapproval"},
            {"zn7iubvfa7081.gif", "dizzy_face"},
            {"qzl5vyxfa7081.gif", "facepalm"},
            {"mi2jolzfa7081.gif", "feels_bad_man"},
            {"k7ry7t1ga7081.gif", "feels_good_man"},
            {"tspuf53ga7081.gif", "flip_out"},
            {"evwks24ga7081.gif", "flushed"},
            {"dfxygs4ga7081.gif", "give_upvote"},
            {"ax7wu47ga7081.gif", "grimacing"},
            {"uy83aa8ga7081.gif", "grin"},
            {"t2r5xc9ga7081.gif", "heart_eyes"},
            {"sjs1a2fyt7081.gif", "heart_eyes_rainbow"},
            {"ksz4fmaga7081.gif", "hug"},
            {"mp9zclcga7081.gif", "kissing_heart"},
            {"9ut7iedga7081.gif", "laughing"},
            {"ul2w17ega7081.gif", "money_face"},
            {"0ku6twega7081.gif", "neutral_face"},
            {"cdnhvqfga7081.gif", "no_mouth"},
            {"b5s6cohga7081.gif", "put_back"},
            {"av9z8iiga7081.gif", "rage"},
            {"00brcfjga7081.gif", "scream"},
            {"pleyoikga7081.gif", "shrug"},
            {"m7uy86lga7081.gif", "sleep"},
            {"8kw138jyt7081.gif", "slightly_smiling"},
            {"wbrgz1nga7081.gif", "smile"},
            {"fsg2a1oga7081.gif", "snoo"},
            {"8zx5ixoga7081.gif", "sob"},
            {"t5bqwxdyt7081.gif", "stuck_out_tongue"},
            {"xjls1pqga7081.gif", "sunglasses"},
            {"7rc03trga7081.gif", "surprise"},
            {"d45pfmsga7081.gif", "sweat"},
            {"g6akcitga7081.gif", "sweat_smile"},
            {"t1djdguga7081.gif", "table"},
            {"19b5q4vga7081.gif", "table_flip"},
            {"4zhlw4iyt7081.gif", "thinking_face_hmm"},
            {"3s0glewga7081.gif", "thumbs_down"},
            {"7url39xga7081.gif", "thumbs_up"},
            {"d2kn6yxga7081.gif", "trollface"},
            {"3i2arwzga7081.gif", "wink"},
            {"79opsq0ha7081.gif", "yummy"},
    };

    private ChatReactions() {}

    /** The image for a Reddit reaction key, or null for a plain emoji key from another client. */
    public static String imageUrl(String key) {
        return key != null && IMAGE_KEY.matcher(key).matches() ? HOST + key : null;
    }

    public static String name(String key) {
        for (String[] reaction : ALL) if (reaction[0].equals(key)) return reaction[1].replace('_', ' ');
        return key;
    }
}
