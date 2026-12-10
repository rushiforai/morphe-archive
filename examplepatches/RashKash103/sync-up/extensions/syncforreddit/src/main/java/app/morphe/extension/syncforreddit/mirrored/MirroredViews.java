package app.morphe.extension.syncforreddit.mirrored;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.http.instagram.InstagramLinks;

/**
 * The controls a mirrored thread draws of its own accord, outside any menu.
 *
 * <p>{@link MirroredMenus} covers what a reader reaches by opening something. This covers what is
 * already on the screen: the button that floats over the comments asking for a reply. It is the
 * most inviting control in the thread and the reply has nowhere to go.
 *
 * <p>Taken away where it can be reached, and refused where it cannot. The button is reached by
 * name — Sync binds it to a field the minifier left alone — and the event it raises is answered
 * as well, since a reader can also reach the same action from the navigation bar along the
 * bottom, which is a different view built somewhere else entirely.
 *
 * @noinspection unused
 */
public final class MirroredViews {
    /**
     * The buttons under a comment that a mirror cannot carry, by the names Sync binds them
     * under — which the minifier left alone, unlike everything around them.
     */
    private static final String[] CANNOT_WORK = {
            "mButtonUpvote", "mButtonDownvote", "mButtonSave", "mButtonReply",
    };

    /** What the toolbar calls the name of the feed, and the line under it saying its order. */
    private static final String A_TITLE = "toolbar_title_small";

    private static final String AN_ORDER = "toolbar_sort_small";

    /** Sync's own badge for a video it cannot name, which is exactly what a mirror is. */
    private static final String A_PLAIN_VIDEO = "play_video";

    /** What Sync reads an address as a Reddit video by, which is a host and not a path. */
    private static final String A_REDDIT_VIDEO = "v.redd.it";

    private MirroredViews() {}

    /**
     * Called as the floating reply button is bound to the comments.
     *
     * @param comments The fragment, which holds the thread the button would reply to.
     * @param fab      The button itself.
     */
    public static void settleReplyFab(Object comments, Object fab) {
        try {
            if (comments == null || !(fab instanceof View)) {
                return;
            }
            View button = (View) fab;

            // **The post is not here yet.** The views are bound while the thread is still being
            // fetched, so at this moment the fragment holds a thread that knows nothing — and
            // whether the button should be drawn at all depends on where that post came from.
            //
            // So the question is asked again before each frame, until there is an answer. The
            // check is a field read and costs nothing, and the listener takes itself off the
            // moment the post arrives, whichever way it turns out.
            ViewTreeObserver watching = button.getViewTreeObserver();
            watching.addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    try {
                        xa.d post = postOf(threadIn(comments));
                        if (post == null) {
                            return true;
                        }
                        stopWatching(button, this);
                        if (Mirrored.is(post.U())) {
                            takeAway(button);
                        }
                    } catch (Throwable ex) {
                        stopWatching(button, this);
                        Logger.printInfo(() -> "mirrored: could not read the thread: " + ex);
                    }
                    return true;
                }
            });
        } catch (Throwable ex) {
            // The tap is refused in any case, so a button left drawn is a cosmetic failure.
            Logger.printInfo(() -> "mirrored: could not watch the reply: " + ex);
        }
    }

    private static void stopWatching(View button, ViewTreeObserver.OnPreDrawListener listener) {
        ViewTreeObserver watching = button.getViewTreeObserver();
        if (watching.isAlive()) {
            watching.removeOnPreDrawListener(listener);
        }
    }

    /**
     * Takes the button out of the layout rather than merely hiding it, since Sync shows and
     * hides this button as the comments are scrolled and a hidden one comes back the moment the
     * reader scrolls up. Nothing shows a view that is no longer in the tree, and Sync's later
     * calls to show it land harmlessly on a view with no parent.
     */
    private static void takeAway(View button) {
        if (button.getParent() instanceof ViewGroup) {
            ((ViewGroup) button.getParent()).removeView(button);
        } else {
            button.setVisibility(View.GONE);
        }
    }

    /** @return The post a thread is about, or null while it is still being fetched. */
    @Nullable
    private static xa.d postOf(@Nullable ya.c thread) {
        try {
            return thread == null ? null : thread.e0();
        } catch (Throwable ex) {
            return null;
        }
    }

    /**
     * Called as the toolbar is filled in, which Sync does more than once per screen.
     *
     * <p>The whole of what a mirrored thread's heading needs is in {@link MirroredToolbar} —
     * the order line, the name, the author's picture, and the service's own mark — since each
     * of the four has to be undone as well as done and one bar is reused for every screen.
     */
    public static void settleSortLabel(Object toolbar) {
        MirroredToolbar.settle(toolbar);
    }

    /**
     * Called where the video viewer asks whether what it is about to play is a Reddit video.
     *
     * @return Sync's own answer for everything but a mirror, and <b>no</b> for one.
     *
     *         <p><b>A mirrored video plays in the feed and would not play in the viewer.</b>
     *         Sync decides what a post is by its host, so a mirrored video carries
     *         `v.redd.it` as a parameter the instance ignores — without it the post is drawn as
     *         a link to a website rather than as something to play. The cost is that the viewer
     *         reads the same address and concludes it is streaming from Reddit, which means
     *         fetching a DASH manifest: measured as `InvalidResponseCodeException: Response
     *         code: 403` out of `ParsingLoadable`, drawn as <i>COULD NOT LOAD VIDEO</i>.
     *
     *         <p>The two players disagree because they ask different questions. The one in the
     *         feed goes through `xc.a`, which wants `v.redd.it` <i>and</i> `.mpd` before it
     *         builds a manifest source and so falls through to playing the file directly. The
     *         viewer asks only whether the address holds `v.redd.it` at all. Answering that one
     *         question for our own addresses puts the viewer on the same path as the feed, and
     *         changes nothing whatever for Reddit's own videos.
     */
    public static boolean readsAsRedditVideo(@Nullable String address) {
        try {
            // **Every mirrored site, not just the first one that needed this.** Asking only
            // about Instagram meant an address on any other instance fell through to the test
            // below, found the borrowed `v.redd.it` marker in it, and was rebuilt into a Reddit
            // address that resolves nowhere -- which is the whole of why a mirrored X video
            // could not be played. Measured: the player was handed
            // `https://v.redd.it/HBXscuR_HAOYNdOP.mp4%3Ftag=29/HLSPlaylist.m3u8`.
            if (Mirrored.isOurAddress(address)) {
                return false;
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not read the video address: " + ex);
        }
        return address != null && address.contains(A_REDDIT_VIDEO);
    }

    /**
     * @return Whether the viewer should play this address as it stands.
     *
     *         <p>The viewer dispatches by host — Reddit, Twitter, Streamable, Gfycat, Redgifs —
     *         and anything it does not know falls through to being fetched as a picture, which
     *         for a video is answered with <i>GLIDE FAILED TO GRAB THIS IMAGE</i>. A mirrored
     *         video is served by the reader's own instance and is a plain file, so it wants the
     *         path the viewer already keeps for exactly that.
     */
    public static boolean playsDirectly(@Nullable String address) {
        try {
            return Mirrored.isAVideoOfOurs(address);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not read the video address: " + ex);
            return false;
        }
    }

    /** @return The view this one holds under that name, by the name rather than a number. */
    @Nullable
    private static View within(View root, String named) {
        int which = root.getResources().getIdentifier(
                named, "id", root.getContext().getPackageName());
        return which == 0 ? null : root.findViewById(which);
    }

    /**
     * Called as a comment's row is filled in, before its strip of buttons is shown.
     *
     * <p>Tapping a comment opens a strip under it offering an upvote, a downvote, a save and a
     * reply, none of which a mirror can carry — every one of them is refused at the wire, and
     * the strip is the one place they are offered without a menu being opened first. The rest
     * of the strip stays: the author, a translation and the overflow all work.
     *
     * <p>Hidden only, and never shown again by us. Sync decides the visibility of these buttons
     * from the comment as it binds, so putting one back would be this bundle overruling a
     * decision it knows nothing about.
     */
    public static void settleCommentActions(Object holder, @Nullable xa.d comment) {
        try {
            if (holder == null || comment == null || !Mirrored.is(comment.U())) {
                return;
            }
            for (String named : CANNOT_WORK) {
                View button = heldBy(holder, named);
                if (button == null) {
                    continue;
                }
                // Deferred, as the chip is: Sync sets what these show further down the same
                // method, so whichever of us went last would win.
                button.post(() -> button.setVisibility(View.GONE));
            }
        } catch (Throwable ex) {
            // A button that refuses politely is far better than a thread that will not draw.
            Logger.printInfo(() -> "mirrored: could not settle the comment buttons: " + ex);
        }
    }

    /** @return A view the holder keeps under this name, or null where it keeps none. */
    @Nullable
    private static View heldBy(Object holder, String named) {
        for (Class<?> within = holder.getClass(); within != null; within = within.getSuperclass()) {
            try {
                Field found = within.getDeclaredField(named);
                found.setAccessible(true);
                Object held = found.get(holder);
                return held instanceof View ? (View) held : null;
            } catch (NoSuchFieldException keepLooking) {
                // Declared further up, or not at all.
            } catch (Throwable ex) {
                return null;
            }
        }
        return null;
    }

    /**
     * Called as Sync is about to choose the badge drawn over a post's picture.
     *
     * @return Whether this bundle has drawn it, in which case Sync must choose nothing.
     *
     *         <p>Sync picks the badge from the address of the media, which is how it tells a
     *         Reddit video from a Redgifs one — and a mirrored video is handed to it under
     *         Reddit's own video host, because that is what makes Sync play it rather than draw
     *         it as a link. The cost would be a badge reading <i>reddit</i> over a mirrored
     *         video, on either service: both mirrors write the same marker, so the test is the
     *         marker rather than one of the two.
     *
     *         <p>So that one case is answered with the plain video badge Sync already carries
     *         for everything it cannot name. Everything else about a mirror is left alone: a
     *         carousel keeps the album badge, which says something true.
     *
     *         <p><b>Sync asks this in two of the six shapes.</b> `IndicatorView.b` is reached
     *         from `SimpleHolder.h`, `CardImageHolder.h` and `SmartMediaView.b`, and measured
     *         across all six on a mirrored feed it runs in Cards and Slides and in none of the
     *         other four — so a shape drawing no badge at all is Sync, not this.
     */
    public static boolean settleBadge(Object indicator, @Nullable xa.d post) {
        try {
            if (!(indicator instanceof ImageView) || post == null || !Mirrored.is(post.U())) {
                return false;
            }
            String media = post.e1();
            if (media == null || !media.contains(A_REDDIT_VIDEO)) {
                return false;
            }
            ImageView badge = (ImageView) indicator;
            int plain = badge.getResources().getIdentifier(
                    A_PLAIN_VIDEO, "drawable", badge.getContext().getPackageName());
            if (plain == 0) {
                return false;
            }
            badge.setImageResource(plain);
            badge.setVisibility(View.VISIBLE);
            return true;
        } catch (Throwable ex) {
            // Sync's own badge is a far better outcome than a feed that will not draw.
            Logger.printInfo(() -> "mirrored: could not settle the badge: " + ex);
            return false;
        }
    }

    /**
     * Called in place of Sync asking a post whether it is archived, where the answer decides
     * whether to badge it beside the title.
     *
     * <p>A mirrored post is marked archived, which is how Sync is made to withhold voting and
     * replying without anything of ours touching its views — and which is also what the strip
     * above the post is drawn from, worded to say where the post really lives. The badge is the
     * one place that claim is left in Reddit's terms, beside a title, where it reads as a fact
     * about a Reddit post. Nothing archived this one; it is not on Reddit at all.
     *
     * <p><b>The answer is replaced rather than the drawing skipped.</b> The method draws the
     * title first and the badges after, so the guard would have to sit in the middle — and the
     * branch that reaches that point is adjusted past anything inserted there, so a guard put
     * in the middle is simply jumped over. Replacing the question with this one leaves every
     * branch exactly where it was.
     */
    public static boolean archivedBadge(@Nullable xa.d post) {
        try {
            return post != null && post.d() && !Mirrored.is(post.U());
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not read the archived badge: " + ex);
            return false;
        }
    }

    /** The same, for the locked badge that sits beside it. */
    public static boolean lockedBadge(@Nullable xa.d post) {
        try {
            return post != null && post.m0() && !Mirrored.is(post.U());
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not read the locked badge: " + ex);
            return false;
        }
    }

    /**
     * Called as the comments are asked to reply, from wherever the asking came from.
     *
     * @return Whether this bundle has answered it, in which case Sync must do nothing more.
     */
    public static boolean declinesReply(Object comments) {
        try {
            ya.c thread = threadIn(comments);
            String id = thread == null ? null : thread.e0().U();
            String why = Mirrored.whyNot(id, Mirrored.Ability.REPLY);
            if (why == null) {
                return false;
            }
            Logger.printInfo(() -> "mirrored: declined a reply to " + id);
            gb.p.d(app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.said(why));
            return true;
        } catch (Throwable ex) {
            // Letting Sync open its own composer is a better outcome than a thread that throws;
            // the reply itself is refused at the wire in any case.
            Logger.printInfo(() -> "mirrored: could not answer the reply: " + ex);
            return false;
        }
    }

    /**
     * @return The thread the comments are about, found by its type rather than its field's name,
     *         which is the minifier's and changes with every build of the app.
     */
    @Nullable
    private static ya.c threadIn(Object comments) throws Exception {
        for (Class<?> within = comments.getClass(); within != null; within = within.getSuperclass()) {
            for (Field each : within.getDeclaredFields()) {
                if (!ya.c.class.isAssignableFrom(each.getType())) {
                    continue;
                }
                each.setAccessible(true);
                ya.c thread = (ya.c) each.get(comments);
                if (thread != null) {
                    return thread;
                }
            }
        }
        return null;
    }

}
