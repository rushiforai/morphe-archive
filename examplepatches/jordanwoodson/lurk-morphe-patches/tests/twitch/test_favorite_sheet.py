#!/usr/bin/env python3
"""Favorites from Emote and badge info's sheet (TwitchEmoteFavorites, issue 112) on the JVM (no APK).

The sheet only knows a chat image's URL and the emote's code. Pins that the URL of a third-party emote a loaded
list holds gives the ID the emote picker's copy has (animated or not as the list says, also from a still image's
URL and from BetterTTV's copy of FrankerFaceZ's images), that other URLs and unknown emotes give none, and that
the sheet's toggle stores exactly the line a long press in the picker stores (ID, code, asset, type), removes it
again, stops at the list's limit and does nothing while Favorite emotes is off.
"""
import sys
from pathlib import Path
sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
sys.path.insert(0, str(Path(__file__).resolve().parent))
from host_java import run
from json_double import JSON_DOUBLE
from test_providers import PLATFORM

PROBE = r'''
import android.content.SharedPreferences;
import io.github.jordanwoodson.extension.shared.settings.Settings;
import java.lang.reflect.*;
import java.util.*;

public class TwitchFavoriteSheetProbe {
    static final String ROOT = "io.github.jordanwoodson.extension.shared.twitch.";
    static final Map<String, String> stored = new HashMap<>();
    static int writes;

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }

    static Method method(String type, String name, Class<?>... parameters) throws Exception {
        Method method = Class.forName(ROOT + type).getDeclaredMethod(name, parameters);
        method.setAccessible(true);
        return method;
    }

    /** Puts a service's list into Lurk's cache, as a finished request would: [code, id] pairs. */
    static void list(String key, String... pairs) throws Exception {
        Class<?> emote = Class.forName(ROOT + "TwitchEmotes$Emote");
        Constructor<?> make = emote.getDeclaredConstructor(String.class, String.class, String.class);
        make.setAccessible(true);
        Object emotes = Array.newInstance(emote, pairs.length / 2);
        for (int i = 0; i < pairs.length; i += 2) Array.set(emotes, i / 2, make.newInstance(pairs[i], pairs[i + 1], null));
        method("TwitchEmotes", "put", String.class, emotes.getClass(), long.class).invoke(null, key, emotes, 3600000L);
    }

    public static void main(String[] args) throws Exception {
        SharedPreferences preferences = new SharedPreferences() {
            public String getString(String key, String fallback) { return stored.getOrDefault(key, fallback); }
            public Editor edit() {
                return new Editor() {
                    public Editor putString(String key, String value) { stored.put(key, value); writes++; return this; }
                    public void apply() { }
                };
            }
        };
        Field store = Class.forName(ROOT + "TwitchEmoteFavorites").getDeclaredField("preferences");
        store.setAccessible(true);
        store.set(null, preferences);
        list("7:123", "peepoClap", "lurk7a_abc", "LO", "lurk7s_01JN9NY7");
        list("b:global", "monkaS", "lurkbs_x1");
        list("f:123", "OMEGALUL", "lurkzs_77", "KEKW", "lurkfa_88");

        Method idOf = method("TwitchEmotes", "idOf", String.class);
        check("lurk7a_abc".equals(idOf.invoke(null, "https://cdn.7tv.app/emote/abc/2x.gif")), "7TV animated");
        check("lurk7a_abc".equals(idOf.invoke(null, "https://cdn.7tv.app/emote/abc/2x_static.png")),
                "a still image of an animated emote is the animated emote");
        check("lurk7s_01JN9NY7".equals(idOf.invoke(null, "https://cdn.7tv.app/emote/01JN9NY7/2x.png")), "7TV static");
        check("lurkbs_x1".equals(idOf.invoke(null, "https://cdn.betterttv.net/emote/x1/2x.png")), "BetterTTV global");
        check("lurkzs_77".equals(idOf.invoke(null, "https://cdn.betterttv.net/frankerfacez_emote/77/2")), "FrankerFaceZ from BetterTTV's copy");
        check("lurkfa_88".equals(idOf.invoke(null, "https://cdn.frankerfacez.com/emote/88/animated/2.gif")), "FrankerFaceZ");
        check(idOf.invoke(null, "https://cdn.7tv.app/emote/bc/2x.png") == null, "an ID's tail is not the ID");
        check(idOf.invoke(null, "https://cdn.7tv.app/emote/zzz/2x.png") == null, "an emote no list holds");
        check(idOf.invoke(null, "https://cdn.betterttv.net/emote/abc/2x.png") == null, "another service's ID");
        check(idOf.invoke(null, "https://static-cdn.jtvnw.net/emoticons/v2/25/default/dark/2.0") == null, "a Twitch emote");
        check(idOf.invoke(null, "https://cdn.7tv.app/emote/abc") == null && idOf.invoke(null, (Object) null) == null, "not an image URL");

        Method offered = method("TwitchEmoteFavorites", "offered", String.class);
        Method isFavorite = method("TwitchEmoteFavorites", "isFavorite", String.class);
        Method toggle = method("TwitchEmoteFavorites", "toggleUrl", android.content.Context.class, String.class, String.class);
        String animated = "https://cdn.7tv.app/emote/abc/2x_static.png";
        String still = "https://cdn.7tv.app/emote/01JN9NY7/2x.png";

        // Favorite emotes off, or its patch left out: nothing offered, nothing stored.
        check(!(boolean) offered.invoke(null, animated) && !(boolean) toggle.invoke(null, null, "peepoClap", animated), "unregistered");
        Settings.values.put("emotes_favorites", "false");
        check(!(boolean) offered.invoke(null, animated) && !(boolean) toggle.invoke(null, null, "peepoClap", animated), "off");
        check(writes == 0 && stored.isEmpty(), "off: the list isn't written");

        Settings.values.put("emotes_favorites", "true");
        check((boolean) offered.invoke(null, animated) && (boolean) offered.invoke(null, still), "offered for the services' emotes");
        check(!(boolean) offered.invoke(null, "https://static-cdn.jtvnw.net/emoticons/v2/25/default/dark/2.0"), "not for Twitch's");
        check(!(boolean) offered.invoke(null, "https://cdn.7tv.app/emote/zzz/2x.png"), "not for an emote no list holds");
        check(!(boolean) isFavorite.invoke(null, animated), "not a favorite yet");
        check((boolean) toggle.invoke(null, null, "peepoClap", animated) && (boolean) isFavorite.invoke(null, animated), "added");
        check((boolean) toggle.invoke(null, null, "LO", still), "second one added");
        // What a long press on the picker's copies stores: the ID, the code, and the asset and type they are made with.
        check("lurk7a_abc\tpeepoClap\tANIMATED\tOTHER\nlurk7s_01JN9NY7\tLO\tSTATIC\tOTHER".equals(stored.get("favorites")),
                "stored as the picker stores them: " + stored.get("favorites"));
        check(!(boolean) toggle.invoke(null, null, "", still) && !(boolean) toggle.invoke(null, null, null, still), "no code, no change");
        check((boolean) toggle.invoke(null, null, "peepoClap", "https://cdn.7tv.app/emote/abc/2x.gif")
                && !(boolean) isFavorite.invoke(null, animated), "removed through the animated image's URL");
        check("lurk7s_01JN9NY7\tLO\tSTATIC\tOTHER".equals(stored.get("favorites")), "the other one stays");

        // A FrankerFaceZ emote is one favorite, whichever of its two lists it was added from.
        String copy = "https://cdn.betterttv.net/frankerfacez_emote/77/2", own = "https://cdn.frankerfacez.com/emote/77/2";
        check((boolean) toggle.invoke(null, null, "OMEGALUL", copy), "added from BetterTTV's copy");
        list("f:123", "OMEGALUL", "lurkfs_77", "KEKW", "lurkfa_88");
        check((boolean) isFavorite.invoke(null, own), "still a favorite once FrankerFaceZ answers");
        check((boolean) toggle.invoke(null, null, "OMEGALUL", own) && !(boolean) isFavorite.invoke(null, own), "and removed, not added twice");
        check("lurk7s_01JN9NY7\tLO\tSTATIC\tOTHER".equals(stored.get("favorites")), "one entry gone: " + stored.get("favorites"));
        stored.put("favorites", "lurkzs_77\tOMEGALUL\tSTATIC\tOTHER\nlurkfs_77\tOMEGALUL\tSTATIC\tOTHER");
        method("TwitchEmoteFavorites", "forget").invoke(null);
        check(((List<?>) method("TwitchEmoteFavorites", "favorites").invoke(null)).size() == 1, "one stored twice before shows once");

        // A full list takes no more, and still lets one go.
        StringBuilder full = new StringBuilder();
        for (int i = 0; i < 100; i++) full.append(i == 0 ? "" : "\n").append("9").append(i).append("\tE").append(i).append("\tSTATIC\tOTHER");
        stored.put("favorites", full.toString());
        method("TwitchEmoteFavorites", "forget").invoke(null);
        check(!(boolean) toggle.invoke(null, null, "peepoClap", animated) && !(boolean) isFavorite.invoke(null, animated), "full: not added");
        check(full.toString().equals(stored.get("favorites")), "full: the list is unchanged");
        System.out.println("PASS: a chat image's URL gives the picker's emote ID for the services' emotes only; the sheet's "
                + "toggle stores and removes the picker's line, respects the limit and does nothing while the switch is off");
    }
}
'''

if __name__ == '__main__':
    run('TwitchFavoriteSheetProbe', ['twitch/TwitchEmotes.java', 'LurkHttp.java', 'twitch/TwitchThirdParty.java', 'twitch/TwitchImageCache.java',
        'twitch/TwitchContext.java', 'twitch/TwitchEmoteFavorites.java', 'twitch/TwitchBadges.java', 'twitch/TwitchPronouns.java',
        'twitch/TwitchSevenTvBadges.java'], PROBE, extra=PLATFORM | JSON_DOUBLE)
