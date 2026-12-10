package io.github.sabopura.violatv.playback;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.lang.ref.WeakReference;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.OnWindow;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature P11. A video's length gives its end away: a best-of-five final that lasts an hour and a half was a sweep,
 * and the seek bar shows how far through the story or the match the video is. While the switch is on, the video
 * player on screen hides, as ticked, its total length (the time at the seek bar's right) and its seek bar, with the
 * red marks Twitch draws on it for muted parts (they sit where the bar's length puts them). The time played so far
 * and the jump buttons stay.
 *
 * Twitch sets the length's text and visibility at every update of the bar, so the length is made see-through (Twitch
 * never sets its alpha) and left out of what a screen reader reads; the bar and its marks are made invisible, which
 * also keeps touches and the screen reader off them. Each view is remembered with what ViolaTV changed, and put back
 * once its check or the switch is off, the player on screen is not a video's, or the feature fails, while ViolaTV's
 * value still holds (a view Twitch hid meanwhile stays as Twitch has it).
 *
 * The video's controls show as it opens, before the player's first tick, so the stream screen's video container is
 * also followed after each of its layouts (before the frame is drawn) while the switch is on and a video is on screen
 * in it; a live stream's container is not followed.
 */
final class HideLength {
    private static final int FEATURE = Features.PLAYBACK_HIDE_LENGTH;
    static final String LENGTH = "duration_text";
    static final String BAR = "seekbar";
    /** The views ViolaTV made see-through (the length, with how a screen reader took it before) or invisible (the bar, its marks). */
    private static final Map<View, Integer> CLEARED = new WeakHashMap<>();
    private static final Map<View, Boolean> HIDDEN = new WeakHashMap<>();
    /** The last presenter found not to be a video's (a live stream's, a clip's): it never becomes one. */
    private static WeakReference<Object> notVideo = new WeakReference<>(null);
    /**
     * The video containers followed after their layouts, each with the video's player last on screen in it, its view,
     * and the follow, stopped as the container is let go (QA 1.1.0, Q13c).
     */
    private static final Map<View, Object[]> WATCHED = new WeakHashMap<>();

    private HideLength() {
    }

    /** Each tick of the player on screen (and as it takes its view): hides or gives back the length and the bar. */
    static void tick(Object player, View shown) {
        try {
            ViewGroup theatre = OnScreen.theatre(shown);
            // A video's presenter (a live stream's or a clip's is not) is followed while its VodModel is yet to come.
            boolean videos = theatre != null && on() && videos(player);
            if (videos) watch(theatre, player, shown);
            else if (theatre != null) unwatch(theatre);
            look(theatre, videos && video(player) != null, shown);
        } catch (Throwable error) {
            failed(error);
        }
    }

    /** Follows [theatre]'s layouts, with the video's [player] and its view [shown] as the ones on screen in it now. */
    private static void watch(ViewGroup theatre, Object player, View shown) {
        Object[] followed = WATCHED.get(theatre);
        if (followed != null) {
            followed[0] = new WeakReference<>(player);
            followed[1] = new WeakReference<>(shown);
            return;
        }
        // Taken off the very window it was put on (QA 1.1.0, Q13b), and off while the theatre is off the screen. The
        // follow holds the theatre weakly and is handed it, so the table's value never keeps its key (Q13d); put in the
        // table once it follows.
        OnWindow following = OnWindow.layout(theatre, HideLength::laidOut, HideLength::failed);
        WATCHED.put(theatre, new Object[] {new WeakReference<>(player), new WeakReference<>(shown), following});
    }

    /** After a layout of the followed [theatre]: hides or gives back, and stops following once off or gone. */
    private static void laidOut(View theatre) {
        Object[] now = WATCHED.get(theatre);
        Object video = now == null ? null : ((WeakReference<?>) now[0]).get();
        View view = now == null ? null : (View) ((WeakReference<?>) now[1]).get();
        // Off, another kind of player in it, or gone: what is left is given back.
        if (!on() || video == null || view == null) unwatch(theatre);
        look((ViewGroup) theatre, video != null && view != null && on() && video(video) != null, view);
    }

    /** [theatre] is followed no more: its follow stops at once, not at a layout that may not come (QA 1.1.0, Q13c). */
    private static void unwatch(View theatre) {
        Object[] followed = WATCHED.remove(theatre);
        if (followed != null) ((OnWindow) followed[2]).stop();
    }

    private static void look(ViewGroup theatre, boolean video, View shown) {
        View length = video ? theatre.findViewById(PlayerEvents.id(shown, LENGTH)) : null;
        View bar = video ? theatre.findViewById(PlayerEvents.id(shown, BAR)) : null;
        if (length != null && Settings.checked(Features.CHECK_PLAYBACK_HIDE_LENGTH_TOTAL)) {
            clear(length);
        } else {
            uncover();
        }
        if (bar != null && Settings.checked(Features.CHECK_PLAYBACK_HIDE_LENGTH_SEEK_BAR)) {
            for (View view : barAndMarks(bar)) hide(view);
        } else {
            show();
        }
    }

    private static void failed(Throwable error) {
        Guard.failed(FEATURE, error);
        try {
            uncover();
            show();
        } catch (Throwable notBack) {
            // Twitch's views stay as they are; the feature is off already.
            Guard.failed(FEATURE, notBack);
        }
    }

    private static void clear(View view) {
        if (view.getAlpha() == 0f) return;
        CLEARED.put(view, view.getImportantForAccessibility());
        view.setAlpha(0f);
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
    }

    private static void hide(View view) {
        if (view.getVisibility() != View.VISIBLE) return;
        view.setVisibility(View.INVISIBLE);
        HIDDEN.put(view, true);
    }

    /** Puts back each length still see-through, as a screen reader took it before. */
    static void uncover() {
        if (CLEARED.isEmpty()) return;
        for (View view : new ArrayList<>(CLEARED.keySet())) {
            Integer before = CLEARED.get(view);
            if (view.getAlpha() != 0f) continue;
            view.setAlpha(1f);
            if (before != null && view.getImportantForAccessibility() == View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS) {
                view.setImportantForAccessibility(before);
            }
        }
        CLEARED.clear();
    }

    /** Shows each bar and mark still invisible. */
    static void show() {
        if (HIDDEN.isEmpty()) return;
        for (View view : new ArrayList<>(HIDDEN.keySet())) {
            if (view.getVisibility() == View.INVISIBLE) view.setVisibility(View.VISIBLE);
        }
        HIDDEN.clear();
    }

    /** The bar, and the marks Twitch adds beside it in its parent for muted parts (plain views without an id). */
    static List<View> barAndMarks(View bar) {
        List<View> views = new ArrayList<>();
        views.add(bar);
        ViewParent parent = bar.getParent();
        if (!(parent instanceof ViewGroup)) return views;
        ViewGroup row = (ViewGroup) parent;
        for (int i = 0; i < row.getChildCount(); i++) {
            View child = row.getChildAt(i);
            if (child != null && child.getClass() == View.class && child.getId() == View.NO_ID) views.add(child);
        }
        return views;
    }

    /** The VodModel [presenter] holds, or null: a live stream's or a clip's presenter, or none yet. */
    static Object video(Object presenter) {
        if (presenter == notVideo.get()) return null;
        try {
            return videoOf(presenter);
        } catch (ClassCastException notAVideo) {
            notVideo = new WeakReference<>(presenter);
            return null;
        }
    }

    /** Whether [presenter] is a video's, though it may not hold its VodModel yet. */
    static boolean videos(Object presenter) {
        video(presenter);
        return presenter != notVideo.get();
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of a video presenter's video (a cast that fails for another presenter). */
    static Object videoOf(Object presenter) {
        return null;
    }
}
