package io.github.sabopura.violatv.emotes;

import android.content.Context;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import io.github.sabopura.violatv.core.App;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;

/**
 * Feature E1 in Twitch's emote picker and in the chat input's suggestions, made of Twitch's own models so
 * they look and behave as Twitch's emotes do.
 *
 * The picker is a list of sets, each a header and its emotes. ViolaTV's sets go right after Twitch's sets
 * with a channel's name for a header (the channel's own, the ones you subscribe to): your favorites, then
 * each service's emotes of the channel, then each service's for everyone. They carry such a header too,
 * because Twitch's "all emotes" tab counts the named sets to find where its emotes for everyone start.
 *
 * A ViolaTV emote's id holds its name and image address, so the cell and the suggestion row show the image
 * without a lookup. A tap puts the name in the message the way Twitch's own emotes do; a long press, which
 * Twitch gives only to emotes with variants, adds the emote to the favorites or takes it out.
 */
public final class Picker {
    private static final int FEATURE = Features.EMOTES_THIRD_PARTY;
    /** How a ViolaTV emote's id starts: then its name, a space, and its image's address. */
    static final String ID = "violatv:";
    /** The most suggestions Twitch shows. */
    private static final int SHOWN = 10;

    /** The picker's adapter and Twitch's own sets it last showed, to show them again when the favorites change. */
    private static WeakReference<Object> adapter = new WeakReference<>(null);
    private static List<Object> twitchSets;
    /** ViolaTV's sets, and what they were made from (the lists by identity: each is replaced, never changed). */
    private static List<Object> built;
    private static Object[] builtFrom;
    private static int builtWidth;
    private static Integer builtPadding;
    /**
     * The name of the ViolaTV emote whose cell is being bound, between its image (which Twitch asks for
     * first) and its long press. Both happen in one bind on the main thread.
     */
    private static String bound;
    /** The class of Twitch's "emote tapped" event, known once ViolaTV made one. */
    private static Class<?> tapType;

    private Picker() {
    }

    /** Hook (ReplaceCalls of the picker adapter's show(sets) where the picker's presenter shows them): adds ViolaTV's sets. */
    public static void sections(Object shown, List<Object> sets) {
        boolean done = false;
        try {
            if (Emotes.on()) {
                adapter = new WeakReference<>(shown);
                twitchSets = sets;
                show(shown, withOurs(sets));
                done = true;
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        // Twitch's show() empties the adapter first, so showing Twitch's sets after a failure starts clean.
        if (!done) show(shown, sets);
    }

    /** [sets] with ViolaTV's after the last one with a channel's name for a header (after the first when none has). */
    static List<Object> withOurs(List<Object> sets) {
        Object template = firstCell(sets);
        if (template == null) return sets;
        List<Object> ours = ourSets(widthOf(template), paddingOf(template));
        if (ours.isEmpty()) return sets;
        Class<?> named = headerOf(ours.get(0)).getClass();
        int at = Math.min(1, sets.size());
        for (int i = 0; i < sets.size(); i++) if (headerOf(sets.get(i)).getClass() == named) at = i + 1;
        List<Object> all = new ArrayList<>(sets.size() + ours.size());
        all.addAll(sets.subList(0, at));
        all.addAll(ours);
        all.addAll(sets.subList(at, sets.size()));
        return all;
    }

    /** One of Twitch's cells, whose size ViolaTV's take. */
    private static Object firstCell(List<Object> sets) {
        for (Object set : sets) {
            List<?> cells = cellsOf(set);
            if (!cells.isEmpty()) return cells.get(0);
        }
        return null;
    }

    /** ViolaTV's sets in cells [width] by [padding] (dimension resources): the favorites, the channel's, the ones for everyone. */
    static synchronized List<Object> ourSets(int width, Integer padding) {
        List<String> favorites = Favorites.names(App.context());
        Object[] from = {Emotes.channelSets, Emotes.globalSets, favorites};
        if (built != null && same(from, builtFrom) && width == builtWidth && Objects.equals(padding, builtPadding)) return built;
        List<Object> sets = new ArrayList<>();
        Map<String, String> kept = new LinkedHashMap<>();
        for (String name : favorites) {
            String url = Emotes.address(name);
            if (url != null) kept.put(name, url);
        }
        add(sets, text("Favorites", "お気に入り"), kept, width, padding);
        for (int i = 0; i < Emotes.SERVICES.length; i++) {
            String service = Emotes.SERVICES[i];
            add(sets, text(service + " · this channel", service + "（このチャンネル）"), Emotes.channelSets.get(i), width, padding);
        }
        for (int i = 0; i < Emotes.SERVICES.length; i++) {
            String service = Emotes.SERVICES[i];
            add(sets, text(service + " · every channel", service + "（全チャンネル共通）"), Emotes.globalSets.get(i), width, padding);
        }
        built = sets;
        builtFrom = from;
        builtWidth = width;
        builtPadding = padding;
        return sets;
    }

    private static boolean same(Object[] a, Object[] b) {
        for (int i = 0; i < a.length; i++) if (a[i] != b[i]) return false;
        return true;
    }

    /** A set titled [title] of [emotes] (names to image addresses), unless there are none. */
    private static void add(List<Object> sets, String title, Map<String, String> emotes, int width, Integer padding) {
        if (emotes.isEmpty()) return;
        List<Object> cells = new ArrayList<>(emotes.size());
        Object asset = staticAsset();
        Object plain = noDescriptor();
        for (Map.Entry<String, String> emote : emotes.entrySet()) {
            String id = idOf(emote.getKey(), emote.getValue());
            Object model = newEmote(id, emote.getKey(), null, asset);
            Object tapped = newUnlocked(model, newInput(emote.getKey(), id, false), null, Collections.emptyList());
            cells.add(newCell(id, tapped, asset, plain, width, padding));
        }
        // No login: Twitch writes a named header as "name (login)" when the name has letters beyond ASCII.
        sets.add(newSet(newHeader("", title, null, false), cells));
    }

    static String idOf(String name, String url) {
        return ID + name + " " + url;
    }

    /** The name in a ViolaTV emote's [id], or null for Twitch's. */
    static String nameIn(String id) {
        if (id == null || !id.startsWith(ID)) return null;
        int space = id.indexOf(' ', ID.length());
        return space < 0 ? null : id.substring(ID.length(), space);
    }

    /** The image address in a ViolaTV emote's [id], or null for Twitch's. */
    static String addressIn(String id) {
        if (nameIn(id) == null) return null;
        return id.substring(id.indexOf(' ', ID.length()) + 1);
    }

    /**
     * Hook (ReplaceCalls of Twitch's emote image address in the picker's cell and in the suggestions' row):
     * a ViolaTV emote's own image. Not behind the switch: a cell already made still needs its image.
     */
    public static String image(Object images, Context context, String id, Float scale) {
        String url = null;
        try {
            url = addressIn(id);
            bound = nameIn(id);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return url != null ? url : twitchImage(images, context, id, scale);
    }

    /** Hook (ReplaceCalls of setOnLongClickListener in the picker's cell): a long press on a ViolaTV emote changes the favorites. */
    public static void longPress(View view, View.OnLongClickListener twitch) {
        View.OnLongClickListener listener = twitch;
        try {
            listener = forCell(twitch);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        view.setOnLongClickListener(listener);
    }

    /** The long press of the cell being bound: Twitch's [twitch], or a change of the favorites for a ViolaTV emote. */
    static View.OnLongClickListener forCell(View.OnLongClickListener twitch) {
        String name = bound;
        bound = null;
        return name == null ? twitch : pressed -> favorite(pressed, name);
    }

    /** Adds [name] to the favorites or takes it out, says which, and shows the picker again with the change. */
    static boolean favorite(View view, String name) {
        try {
            Context context = view.getContext();
            boolean added = Favorites.toggle(context, name);
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            Toast.makeText(context, added ? text("Added " + name + " to favorites", "「" + name + "」をお気に入りに入れました")
                    : text("Removed " + name + " from favorites", "「" + name + "」をお気に入りから外しました"), Toast.LENGTH_SHORT).show();
            Object shown = adapter.get();
            List<Object> sets = twitchSets;
            if (shown != null && sets != null) show(shown, withOurs(sets));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return true;
    }

    /**
     * Hook (ReplaceCalls of the event subject's send in the picker's tap handler). Twitch keeps the emotes
     * you tap in its own database for its "Frequently Used" set; ViolaTV's taps are not passed on, so that
     * set and its database hold Twitch's emotes only. The name still goes into the message.
     */
    public static void send(Object subject, Object event) {
        boolean ours = false;
        try {
            ours = ourTap(event);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        if (!ours) publish(subject, event);
    }

    static boolean ourTap(Object event) {
        if (tapType == null) tapType = tapOf(newEmote(ID, "", null, staticAsset())).getClass();
        if (event == null || event.getClass() != tapType) return false;
        String id = idOfEmote(tappedEmote(event));
        return id != null && id.startsWith(ID);
    }

    /**
     * Hook (at the return of the chat input's emote suggestions for the word being typed): Twitch's, with
     * ViolaTV's emotes that match the word mixed in the way Twitch matches its own (a leading colon dropped,
     * capitals not counting): the names that start with it, then the names that hold it, Twitch's first in each.
     */
    public static ArrayList<Object> suggestions(CharSequence typed, ArrayList<Object> found) {
        try {
            if (Emotes.on() && typed != null) return suggest(typed.toString(), found);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return found;
    }

    static ArrayList<Object> suggest(String typed, ArrayList<Object> found) {
        String word = (typed.startsWith(":") ? typed.substring(1) : typed).toLowerCase(Locale.ROOT);
        if (word.isEmpty()) return found;
        List<Object> twitchStart = new ArrayList<>(), twitchHold = new ArrayList<>();
        Set<String> twitchNames = new HashSet<>();
        for (Object emote : found) {
            String token = tokenOf(emote);
            twitchNames.add(token);
            (token.toLowerCase(Locale.ROOT).startsWith(word) ? twitchStart : twitchHold).add(emote);
        }
        List<String> start = new ArrayList<>(), hold = new ArrayList<>();
        Set<String> names = new HashSet<>(Emotes.channel.keySet());
        names.addAll(Emotes.global.keySet());
        for (String name : names) {
            if (twitchNames.contains(name)) continue;
            String lower = name.toLowerCase(Locale.ROOT);
            if (lower.startsWith(word)) start.add(name);
            else if (lower.contains(word)) hold.add(name);
        }
        Comparator<String> shortFirst = Comparator.comparingInt(String::length).thenComparing(String.CASE_INSENSITIVE_ORDER);
        start.sort(shortFirst);
        hold.sort(shortFirst);
        ArrayList<Object> out = new ArrayList<>(twitchStart);
        addSuggestions(out, start);
        out.addAll(twitchHold);
        addSuggestions(out, hold);
        return out;
    }

    private static void addSuggestions(List<Object> out, List<String> names) {
        Object asset = staticAsset();
        for (String name : names) {
            if (out.size() >= SHOWN) return;
            out.add(newEmote(idOf(name, Emotes.address(name)), name, null, asset));
        }
    }

    private static String text(String english, String japanese) {
        return "ja".equals(Locale.getDefault().getLanguage()) ? japanese : english;
    }

    /** A bridge: the patch fills this with the picker adapter's show(sets). */
    static void show(Object adapter, List<Object> sets) {
    }

    /** A bridge: the patch fills this with Twitch's emote image address (images, context, id, scale). */
    static String twitchImage(Object images, Context context, String id, Float scale) {
        return null;
    }

    /** A bridge: the patch fills this with the send of an event subject (an Rx PublishSubject's onNext). */
    static void publish(Object subject, Object event) {
    }

    /** A bridge: the patch fills this with a new emote model (id, token, owner, asset type). */
    static Object newEmote(String id, String token, Object owner, Object assetType) {
        return null;
    }

    /** A bridge: the patch fills this with a new "emote put in the message" (code, id, from recently used). */
    static Object newInput(String code, String id, boolean recent) {
        return null;
    }

    /** A bridge: the patch fills this with a new unlocked emote of the picker (emote, input, tracking, variants). */
    static Object newUnlocked(Object emote, Object input, Object tracking, List<Object> variants) {
        return null;
    }

    /** A bridge: the patch fills this with a new picker cell (id, the tapped emote, asset type, descriptor, width, padding). */
    static Object newCell(String id, Object tapped, Object assetType, Object descriptor, int width, Integer padding) {
        return null;
    }

    /** A bridge: the patch fills this with a new picker header with a channel's name (login, display name, image, notice). */
    static Object newHeader(String login, String display, String image, boolean notice) {
        return null;
    }

    /** A bridge: the patch fills this with a new picker set (header, cells). */
    static Object newSet(Object header, List<Object> cells) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a picker set's header. */
    static Object headerOf(Object set) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a picker set's cells. */
    static List<?> cellsOf(Object set) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a cell's width (a dimension resource). */
    static int widthOf(Object cell) {
        return 0;
    }

    /** A bridge: the patch fills this with a read of a cell's padding (a dimension resource, or null). */
    static Integer paddingOf(Object cell) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the static asset type. */
    static Object staticAsset() {
        return null;
    }

    /** A bridge: the patch fills this with a read of the "no descriptor" icon type of a cell. */
    static Object noDescriptor() {
        return null;
    }

    /** A bridge: the patch fills this with a new "emote tapped" event. */
    static Object tapOf(Object emote) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a tapped event's emote. */
    static Object tappedEmote(Object event) {
        return null;
    }

    /** A bridge: the patch fills this with an emote's id. */
    static String idOfEmote(Object emote) {
        return null;
    }

    /** A bridge: the patch fills this with an emote's token, the name typed for it. */
    static String tokenOf(Object emote) {
        return null;
    }
}
