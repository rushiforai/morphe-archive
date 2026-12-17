package io.github.sabopura.violatv.layout;

import android.os.BaseBundle;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature G3, Hide parts of Home. A check for each part says whether it goes, each on its own:
 *  1. Continue Watching and offline channels (both homes);
 *  2. the Stories row and stream recaps (the Android home, its feed and a channel's page);
 *  3. the recommended live channels and the Live tab (the Android home).
 *
 * The Android home is drawn from Twitch's models, so a section answers "empty" and Home leaves it out as it
 * does for an account with nothing in it. The React Native home that signed-in phones get is drawn by
 * JavaScript from its GraphQL answers, so there the answers lose the hidden parts on the way (HomeResponses).
 */
public final class HomeSections {
    private static final int FEATURE = Features.INTERFACE_HIDE_HOME_SECTIONS;
    static final String STORIES_FLAG = "ShowStoriesShelf";
    static final String RECAPS_SHELF_ITEM = "tv.twitch.android.shared.viewer.pub.FeedItem$StreamRecapsShelfItem";
    static final String RECAPS_SHELF_KEY = "streamRecapsShelfKey";

    private HomeSections() {
    }

    /** Hook (ReplaceCalls of Bundle.getBoolean in Home's injection): no Stories row while it is hidden. */
    public static boolean flag(BaseBundle arguments, String key) {
        try {
            if (STORIES_FLAG.equals(key) && hides(2)) return false;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return arguments.getBoolean(key);
    }

    /** Hook (ReplaceParam on Continue Watching's constructor): empty list while hidden, hiding header and items (QA 1.1.0, Q21-6). */
    public static List<?> resumeWatching(List<?> vods) {
        try {
            if (hides(1)) return Collections.emptyList();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return vods;
    }

    /** Hook (ReplaceParam on offline channels' constructor): empty list while hidden, hiding header and rows (QA 1.1.0, Q21-6). */
    public static List<?> offline(List<?> channels) {
        try {
            if (hides(1)) return Collections.emptyList();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return channels;
    }

    /** Hook (ReplaceParam on recommended live channels' constructor): empty list while hidden (QA 1.1.0, Q21-6). */
    public static List<?> recommended(List<?> channels) {
        try {
            if (hides(3)) return Collections.emptyList();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return channels;
    }

    /** Hook (ReplaceReturn of the maker of a feed item's stream recap): no recap, so the feed makes no recap card. */
    public static Object recap(Object recap) {
        try {
            if (hides(2)) return null;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return recap;
    }

    /** Hook (ReplaceCalls of the join that puts the recaps shelf in front of the Live feed's items): the items alone. */
    public static ArrayList<?> feedItems(Collection<?> front, Iterable<?> items) {
        try {
            if (hides(2) && holdsRecapsShelf(front) && recap(front) == null) {
                ArrayList<Object> rest = new ArrayList<>();
                for (Object item : items) rest.add(item);
                return rest;
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return join(front, items);
    }

    /** Hook (ReplaceCalls of the drawing of a channel page's shelf): the recaps shelf is drawn with nothing in it. */
    public static void channelShelf(Object shelves, String key, List<?> items, Object a, Object b, int flags) {
        List<?> drawn = items;
        try {
            if (RECAPS_SHELF_KEY.equals(key) && hides(2)) drawn = new ArrayList<>();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        shelf(shelves, key, drawn, a, b, flags);
    }

    /** From React Native's shared hooks (ReactAnswers): an answer's body without the hidden parts. */
    static byte[] response(byte[] body) {
        try {
            if (!hides(1)) return body;
            return HomeResponses.without(body);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return body;
        }
    }

    /** For Home's shared hooks: whether the Live tab goes. */
    static boolean hidesLiveTab() {
        return hides(3);
    }

    /** The check of each part, by its number (1 to 3). */
    private static final int[] PARTS = {
            Features.CHECK_INTERFACE_HIDE_HOME_SECTIONS_WATCHED,
            Features.CHECK_INTERFACE_HIDE_HOME_SECTIONS_EXTRAS,
            Features.CHECK_INTERFACE_HIDE_HOME_SECTIONS_RECOMMENDED,
    };

    /** Whether the switch is on and part [part] (1 to 3) is ticked. */
    static boolean hides(int part) {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE) && Settings.checked(PARTS[part - 1]);
    }

    private static boolean holdsRecapsShelf(Collection<?> items) {
        for (Object item : items) if (item != null && RECAPS_SHELF_ITEM.equals(item.getClass().getName())) return true;
        return false;
    }

    /** Bridge: Twitch's join of a list and the items after it (Kotlin's Collection.plus). */
    static ArrayList<?> join(Collection<?> front, Iterable<?> items) {
        return null;
    }

    /** Bridge: the drawing of a channel page's shelf. */
    static void shelf(Object shelves, String key, List<?> items, Object a, Object b, int flags) {
    }
}
