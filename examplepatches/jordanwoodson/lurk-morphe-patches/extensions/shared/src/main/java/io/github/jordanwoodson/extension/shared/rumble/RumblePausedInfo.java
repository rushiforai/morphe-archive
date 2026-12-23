package io.github.jordanwoodson.extension.shared.rumble;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.lang.ref.WeakReference;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Video info while paused, for Remote control (issue #113). Rumble's phone player shows its title and seek bar
 * only after a touch, so a video paused with a TV remote says nothing about itself. While the remote has the
 * video page's player paused, a bar over the bottom of the video shows the title, the channel, the position and
 * length and a progress line. A pause by a mouse pointer (an air mouse) shows it too, and on a device without a
 * touchscreen any pause does; a finger's doesn't. It goes when the video plays again (the remote's key, a touch or
 * Rumble itself), when the video's place on screen changes (full screen, the mini player, another page) and with
 * the switch.
 *
 * Nothing here takes touches or focus. The bar steps aside while Rumble's own controls or one of its sheets show.
 */
@SuppressWarnings("unused")
public final class RumblePausedInfo {
    static final String KEY = "remote_paused_info";

    private static final int REFRESH_MILLIS = 500;
    /** ProgressBar steps: fine enough for a line across a TV. */
    private static final int STEPS = 1000;
    /** The green of Rumble's own seek bar. */
    private static final int GREEN = 0xFF85C742;

    /** How long after a click of the pointer a pause still counts as the pointer's. */
    private static final long CLICK_MILLIS = 1000;
    /** Lets Rumble finish what stopped the video (another video, the page closing) before it counts as a pause. */
    private static final long SETTLE_MILLIS = 250;

    private static final Runnable REFRESH = RumblePausedInfo::refresh;
    private static final Runnable STOPPED = RumblePausedInfo::stopped;
    /** The main activity, from its last key or touch. */
    private static WeakReference<Activity> seen = new WeakReference<>(null);
    /** When the pointer's button was last let go, in uptime milliseconds, or 0. */
    private static long clickedAt;
    /** The main thread's handler, made when the bar first shows. */
    private static Handler main;

    /** What is on screen, or null. Main thread. */
    private static Panel panel;

    private RumblePausedInfo() {
    }

    private static final class Panel {
        final FrameLayout container;
        final View row;
        final ProgressBar bar;
        final TextView clock;
        final WeakReference<View> frame;
        final WeakReference<Object> player;
        final Rect place;

        Panel(FrameLayout container, View row, ProgressBar bar, TextView clock, View frame, Object player, Rect place) {
            this.container = container;
            this.row = row;
            this.bar = bar;
            this.clock = clock;
            this.frame = new WeakReference<>(frame);
            this.player = new WeakReference<>(player);
            this.place = place;
        }
    }

    /** Called by RumbleRemote and RumbleTouch with every key and touch the main activity gets. */
    static void seen(Activity activity) {
        if (seen.get() != activity) seen = new WeakReference<>(activity);
    }

    /** Called by RumbleTouch with every touch the main activity gets. */
    static void onTouch(Activity activity, MotionEvent event) {
        seen(activity);
        if (event.getActionMasked() == MotionEvent.ACTION_UP) {
            clickedAt = event.isFromSource(InputDevice.SOURCE_MOUSE) ? SystemClock.uptimeMillis() : 0;
        }
    }

    static {
        RumbleControls.onChange(RumblePausedInfo::controlsChanged);
    }

    /** Rumble's controls came or went: the bar steps aside or back at once, not at its next refresh. */
    private static void controlsChanged() {
        if (main == null || panel == null) return;
        main.removeCallbacks(REFRESH);
        main.post(REFRESH);
    }

    /** Injection point: the start of the player service listener's onIsPlayingChanged (a pause, a stall, the end). */
    public static void onPlayingChanged(boolean playing) {
        try {
            if (main != null) main.removeCallbacks(STOPPED);
            if (playing || !on()) return;
            Activity activity = seen.get();
            if (activity == null) return;
            boolean clicked = clickedAt > 0 && SystemClock.uptimeMillis() - clickedAt < CLICK_MILLIS;
            if (!clicked && activity.getResources().getConfiguration().touchscreen != Configuration.TOUCHSCREEN_NOTOUCH) {
                return;
            }
            if (main == null) main = new Handler(Looper.getMainLooper());
            main.postDelayed(STOPPED, SETTLE_MILLIS);
        } catch (Throwable t) {
            Logger.d("paused info: " + t);
        }
    }

    /** The player stopped, not by a finger: shows the bar when the video page's player is paused. */
    private static void stopped() {
        try {
            Activity activity = seen.get();
            if (activity == null || !on()) return;
            View[] frame = {null};
            Object player = RumbleRemote.pagePlayer(activity, frame);
            if (player == null || playing(player)) return;
            // A stream that buffers and a video that ended still want to play.
            Object media = media((View) frame[0].getParent());
            if (media == null || playWhenReady(media)) return;
            onRemote(activity, frame[0], player, true);
        } catch (Throwable t) {
            Logger.d("paused info: " + t);
        }
    }

    /** Whether Rumble's own controls or one of its sheets are up, which the bar must not lie over. */
    private static boolean covered(Object player) {
        return RumbleControls.over(player) || RumbleRemote.sheetOpen();
    }

    /**
     * Called by RumbleRemote, on the main thread, after it played, paused or skipped the video page's player whose
     * video {@code frame} shows; {@code paused} is the state it left the player in.
     */
    static void onRemote(Activity activity, View frame, Object player, boolean paused) {
        try {
            Panel shown = panel;
            if (paused && shown != null && on() && shown.frame.get() == frame && shown.player.get() == player
                    && frame != null && shown.place.equals(place(frame))) {
                // A skip while paused: the bar stays, with the new position.
                times(shown);
                return;
            }
            hide();
            if (paused && on() && activity != null && frame != null && player != null) show(activity, frame, player);
        } catch (Throwable t) {
            Logger.d("paused info: " + t);
            hide();
        }
    }

    private static boolean on() {
        return Settings.isRegistered(KEY) && Settings.isEnabled(KEY);
    }

    private static void show(Activity activity, View frame, Object player) {
        Rect place = place(frame);
        if (place == null || !(activity.getWindow().getDecorView() instanceof FrameLayout)) return;
        FrameLayout decor = (FrameLayout) activity.getWindow().getDecorView();
        float density = activity.getResources().getDisplayMetrics().density;
        int gap = Math.round(8 * density);

        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.VERTICAL);
        bar.setPadding(gap * 2, gap * 4, gap * 2, gap * 2);
        // Fades in from the top, dark behind the text, so it stays readable over a bright picture without a hard edge.
        bar.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x00000000, 0xB3000000, 0xE6000000}));

        Object video = video(player);
        String title = video == null ? null : title(video);
        String channel = video == null ? null : channel(video);
        if (!TextUtils.isEmpty(title)) {
            TextView view = text(activity, 18, Color.WHITE);
            view.setTypeface(Typeface.DEFAULT_BOLD);
            view.setMaxLines(2);
            view.setText(title);
            bar.addView(view, wrap());
        }
        if (!TextUtils.isEmpty(channel)) {
            TextView view = text(activity, 14, 0xFFD6D6D6);
            view.setMaxLines(1);
            view.setText(channel);
            bar.addView(view, wrap());
        }

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        ProgressBar progress = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(STEPS);
        progress.setIndeterminate(false);
        progress.setProgressTintList(ColorStateList.valueOf(GREEN));
        progress.setProgressBackgroundTintList(ColorStateList.valueOf(0x80FFFFFF));
        row.addView(progress, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView clock = text(activity, 14, Color.WHITE);
        clock.setMaxLines(1);
        LinearLayout.LayoutParams clockPlace = wrap();
        clockPlace.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        clockPlace.leftMargin = gap * 2;
        row.addView(clock, clockPlace);
        LinearLayout.LayoutParams rowPlace = wrap();
        rowPlace.topMargin = gap;
        bar.addView(row, rowPlace);

        // A container on the video's visible part, the bar along its bottom. Neither is clickable or focusable, so
        // touches and the D-pad focus pass through to Rumble.
        FrameLayout container = new FrameLayout(activity);
        container.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        container.addView(bar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        FrameLayout.LayoutParams at = new FrameLayout.LayoutParams(place.width(), place.height(), Gravity.TOP | Gravity.LEFT);
        at.leftMargin = place.left;
        at.topMargin = place.top;
        decor.addView(container, at);

        if (covered(player)) container.setVisibility(View.INVISIBLE);
        panel = new Panel(container, row, progress, clock, frame, player, place);
        times(panel);
        Logger.d("paused info: shown");
        if (main == null) main = new Handler(Looper.getMainLooper());
        main.postDelayed(REFRESH, REFRESH_MILLIS);
    }

    private static TextView text(Activity activity, int size, int color) {
        TextView view = new TextView(activity);
        view.setTextColor(color);
        view.setTextSize(size);
        view.setEllipsize(TextUtils.TruncateAt.END);
        view.setShadowLayer(4, 0, 1, 0xCC000000);
        return view;
    }

    private static LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    /** Twice a second while shown: the position (a skip moves it), and whether the bar still belongs there. */
    private static void refresh() {
        Panel shown = panel;
        if (shown == null) return;
        try {
            View frame = shown.frame.get();
            Object player = shown.player.get();
            if (frame == null || player == null || !on() || playing(player) || !shown.place.equals(place(frame))) {
                hide();
                return;
            }
            // The window's top layer is Lurk's, so the bar would lie over Rumble's controls and the rows of its
            // sheets (the player's menu): it steps aside while they are up and comes back when they go.
            shown.container.setVisibility(covered(player) ? View.INVISIBLE : View.VISIBLE);
            times(shown);
            main.postDelayed(REFRESH, REFRESH_MILLIS);
        } catch (Throwable t) {
            Logger.d("paused info: " + t);
            hide();
        }
    }

    private static void times(Panel shown) {
        View frame = shown.frame.get();
        Object media = frame != null && frame.getParent() instanceof View ? media((View) frame.getParent()) : null;
        Object position = media == null ? null : position(media);
        Object duration = media == null ? null : duration(media);
        String clock = position instanceof Long && duration instanceof Long ? clock((Long) position, (Long) duration) : null;
        if (clock == null) {
            // A live stream has no length: the title and channel stand alone.
            shown.row.setVisibility(View.GONE);
            return;
        }
        shown.row.setVisibility(View.VISIBLE);
        shown.clock.setText(clock);
        shown.bar.setProgress(progress((Long) position, (Long) duration));
    }

    static void hide() {
        if (main != null) main.removeCallbacks(REFRESH);
        Panel shown = panel;
        panel = null;
        if (shown != null && shown.container.getParent() instanceof ViewGroup) {
            ((ViewGroup) shown.container.getParent()).removeView(shown.container);
            Logger.d("paused info: hidden");
        }
    }

    /** The part of the video frame that is on screen, in the window's coordinates, or null when none is. */
    private static Rect place(View frame) {
        if (!frame.isShown() || !frame.isAttachedToWindow()) return null;
        Rect visible = new Rect();
        if (!frame.getGlobalVisibleRect(visible) || visible.isEmpty()) return null;
        return visible;
    }

    /** "0:12 / 1:43", or null without a length (a live stream, or a video that hasn't loaded). */
    static String clock(long position, long duration) {
        if (duration <= 0) return null;
        return time(Math.min(Math.max(position, 0), duration)) + " / " + time(duration);
    }

    /** Minutes and seconds, with hours from one hour on: 0:07, 12:34, 1:02:03. */
    static String time(long millis) {
        long seconds = Math.max(millis, 0) / 1000;
        long hours = seconds / 3600;
        long minutes = seconds / 60 % 60;
        String tail = (seconds % 60 < 10 ? ":0" : ":") + seconds % 60;
        return hours > 0 ? hours + (minutes < 10 ? ":0" : ":") + minutes + tail : minutes + tail;
    }

    /** The position as a share of the length, in the progress line's steps. */
    static int progress(long position, long duration) {
        if (duration <= 0) return 0;
        return (int) (Math.min(Math.max(position, 0), duration) * STEPS / duration);
    }

    // ---------------------------------------------------------------------------------------------
    // Replaced at patch time with calls to the player's, the video's and Media3's renamed methods.

    /** The video the player has loaded. */
    private static Object video(Object player) {
        return null;
    }

    private static String title(Object video) {
        return null;
    }

    private static String channel(Object video) {
        return null;
    }

    private static boolean playing(Object player) {
        return false;
    }

    /** The Media3 player a PlayerView shows, or null for any other view. */
    private static Object media(View view) {
        return null;
    }

    /** Whether the Media3 player is meant to play: false once it was paused. */
    private static boolean playWhenReady(Object media) {
        return false;
    }

    /** The Media3 player's position in milliseconds, as a Long. */
    private static Object position(Object media) {
        return null;
    }

    /** The Media3 player's duration in milliseconds, as a Long; negative while unknown. */
    private static Object duration(Object media) {
        return null;
    }
}
