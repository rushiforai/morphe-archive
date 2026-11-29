package io.github.sabopura.violatv.chat;

import android.view.View;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature E9. Above the chat, Twitch adds community highlights (hype trains, gift subs, promotions,
 * spender rewards), shows the channel's leaderboards, and the extensions' icons. While the switch is on,
 * those highlights are not added, the leaderboards come with every board off, and the icons stay hidden.
 * Polls, predictions, goals, raids and Drops still show.
 */
public final class Highlights {
    private static final int FEATURE = Features.CHAT_HIDE_HIGHLIGHTS;
    /** The kinds of highlight that are hidden, by Twitch's ID. */
    static final Set<String> HIDDEN = new HashSet<>(Arrays.asList("hype_train", "hype_train_level_up", "hype_train_approaching",
            "hype_train_all_time_high", "hype_train_approaching_all_time_high", "gift_sub", "gift_promotion", "spender_rewards"));

    /** Classes the leaderboard lambda makes that are not the leaderboard settings. */
    private static final Set<Class<?>> OTHERS = java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<>());

    private Highlights() {
    }

    /** Hook (SkipIf at the entry of the highlights' event handler): an added highlight of a hidden kind is dropped. */
    public static boolean add(Object event) {
        try {
            if (!on()) return false;
            Object model;
            try {
                model = modelOf(event);
            } catch (ClassCastException notAnAdd) {
                return false;
            }
            Object kind = model == null ? null : kindOf(model);
            return kind != null && HIDDEN.contains(idOf(kind));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    /** Hook (ReplaceReturn of the lambda that makes the leaderboard settings, among others R8 merged): every board off. */
    public static Object leaderboard(Object made) {
        try {
            if (!on() || made == null || OTHERS.contains(made.getClass())) return made;
            Object board;
            try {
                board = boardOf(made);
            } catch (ClassCastException notTheSettings) {
                // The lambda makes other things too: their class is remembered, so the cast is tried once each.
                OTHERS.add(made.getClass());
                return made;
            }
            return settings(board, false, false, false, periodOf(made));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return made;
        }
    }

    /** Hook (SkipIf at the entry of the extensions' icons' render): hides them. */
    public static boolean extensions(Object icons) {
        try {
            if (!on()) return false;
            View root = rootOf(icons);
            if (root != null) root.setVisibility(View.GONE);
            return true;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of an added highlight's model (a cast that fails for other events). */
    static Object modelOf(Object event) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a highlight's kind. */
    static Object kindOf(Object model) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a kind's ID. */
    static String idOf(Object kind) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the leaderboard settings' default board (a cast that fails for anything else). */
    static Object boardOf(Object settings) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the leaderboard settings' period. */
    static Object periodOf(Object settings) {
        return null;
    }

    /** A bridge: the patch fills this with Twitch's leaderboard settings' constructor (board, cheers, gift subs, clips, period). */
    static Object settings(Object board, boolean cheers, boolean gifts, boolean clips, Object period) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a view's root. */
    static View rootOf(Object view) {
        return null;
    }
}
