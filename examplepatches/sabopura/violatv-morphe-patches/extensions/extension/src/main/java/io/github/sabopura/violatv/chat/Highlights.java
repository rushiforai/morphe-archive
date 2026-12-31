package io.github.sabopura.violatv.chat;

import android.app.Activity;
import android.app.Application;
import android.view.View;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.OnWindow;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.layout.NamedViews;
import io.github.sabopura.violatv.layout.ScreenWatch;

/**
 * Feature E9. Above the chat, Twitch adds community highlights (hype trains, gift subs, promotions,
 * spender rewards), shows the channel's leaderboards (or, while one is empty, an offer to gift or cheer to be #1),
 * and the extensions' icons. While the switch is on, those highlights are not added, and the leaderboards and the
 * icons stay hidden after each layout, found by resource name or React Native testID. They return on the
 * open stream once the switch is off (see NamedViews). The leaderboards came once with every board off, which Twitch reads once a
 * stream, so they stayed hidden until the next stream (Q16, 2026-12-03), and the icons were made gone where they are
 * drawn, which Twitch doesn't make visible again (Q6-R2-39).
 * Each ticked check hides one more kind of highlight: a pinned message or a shared chat's notice. Polls,
 * predictions, goals, raids and Drops still show.
 */
public final class Highlights {
    private static final int FEATURE = Features.CHAT_HIDE_HIGHLIGHTS;
    /** The kinds of highlight that are hidden, by Twitch's ID. */
    static final Set<String> HIDDEN = new HashSet<>(Arrays.asList("hype_train", "hype_train_level_up", "hype_train_approaching",
            "hype_train_all_time_high", "hype_train_approaching_all_time_high", "gift_sub", "gift_promotion", "spender_rewards", "subtember"));

    /** The kinds of highlight each check hides, by Twitch's ID. */
    static final String PINNED = "creator_pinned_message";
    static final String SHARED_CHAT = "shared_chat_started";

    /**
     * The chat header's parts: the extensions' icons and the leaderboards (with the offers to be #1) in the strip
     * above the chat; and, where that strip is not drawn (landscape, or a channel without leaderboards), the
     * extensions' icons in the header's own container and the button that opens the leaderboards.
     * In the React Native carousel, match each leaderboard page, including the offer on an empty board.
     */
    static final NamedViews HEADER = new NamedViews("leaderboards_extensions_container", "leaderboards_container",
            "extension_button_container", "leaderboards_icon").testIds("channel-leaderboard-strip-pressable");

    private static final Map<View, OnWindow> WATCHING = new WeakHashMap<>();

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
            return kind != null && hidden(idOf(kind));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    /** Whether the highlight of kind [id] is hidden: always for the hidden kinds, and for the others while ticked. */
    static boolean hidden(String id) {
        return HIDDEN.contains(id) || (PINNED.equals(id) && Settings.checked(Features.CHECK_CHAT_HIDE_HIGHLIGHTS_PINNED))
                || (SHARED_CHAT.equals(id) && Settings.checked(Features.CHECK_CHAT_HIDE_HIGHLIGHTS_SHARED_CHAT));
    }

    /** From the app's start (see AppStart): looks at every screen after its layouts. */
    public static void start(Application app) {
        ScreenWatch.add(app, Highlights::hide);
    }

    static void hide(Activity activity, View decor) {
        try {
            boolean enabled = on();
            HEADER.look(activity, decor, enabled);
            OnWindow previous = WATCHING.get(decor);
            if (enabled && previous == null) {
                WATCHING.put(decor, OnWindow.preDraw(decor, new Carousel(activity, decor), Highlights::failed));
            } else if (!enabled && previous != null) {
                WATCHING.remove(decor);
                previous.stop();
            }
        } catch (Throwable error) {
            failed(error);
        }
    }

    private static void failed(Throwable error) {
        Guard.failed(FEATURE, error);
        HEADER.putBack();
    }

    /** React can mount or show a page without any layout of the window. Check only the carousel on a
     * draw. Until it mounts, look for its tag at most twice a second, without requesting any frames. */
    private static final class Carousel implements ViewTreeObserver.OnPreDrawListener {
        private static final String TAG = "chat-top-banner-carousel-scroller";
        private final WeakReference<Activity> screen;
        private final WeakReference<View> root;
        private WeakReference<View> carousel = new WeakReference<>(null);
        private long nextSearch;

        Carousel(Activity activity, View decor) {
            screen = new WeakReference<>(activity);
            root = new WeakReference<>(decor);
        }

        @Override
        public boolean onPreDraw() {
            try {
                Activity activity = screen.get();
                View decor = root.get();
                if (activity == null || decor == null || !on()) return true;
                View strip = carousel.get();
                if (strip == null || !strip.isAttachedToWindow() || !TAG.equals(strip.getTag())) {
                    long now = decor.getDrawingTime();
                    if (now < nextSearch) return true;
                    nextSearch = now + 500;
                    strip = decor.findViewWithTag(TAG);
                    if (strip == null) return true;
                    carousel = new WeakReference<>(strip);
                }
                HEADER.look(activity, strip, true);
            } catch (Throwable error) {
                failed(error);
            }
            return true;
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
}
