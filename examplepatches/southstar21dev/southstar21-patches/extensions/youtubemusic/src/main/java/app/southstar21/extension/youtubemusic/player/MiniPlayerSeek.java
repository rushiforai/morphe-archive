package app.southstar21.extension.youtubemusic.player;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import app.southstar21.extension.shared.settings.Dims;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.youtubemusic.settings.Settings;
import app.southstar21.extension.shared.settings.Tr;

/** Player tweaks: seeking from the mini player, with a long press on its previous and next buttons or a drag along its progress line. */
final class MiniPlayerSeek {
    /** How far each long press choice skips, in seconds. */
    private static final int[] SEEK_SECONDS = {0, 5, 10, 15};

    private MiniPlayerSeek() {
    }

    /** The buttons this gave a long press to. */
    private static final Map<View, Boolean> seekButtons = new WeakHashMap<>();

    /** How far a long press skips now (ms), 0 if it's off. */
    private static long seekStepMs() {
        int choice = Settings.miniSeek();
        return choice > 0 && choice < SEEK_SECONDS.length ? SEEK_SECONDS[choice] * 1000L : 0;
    }

    /**
     * A long press on the mini player's previous or next button (Morphe Patches adds them)
     * skips back or forward instead.
     */
    static void setUpSeekButtons(View root) {
        long step = seekStepMs();
        for (int id : new int[]{PlayerTweaksPatch.previousId, PlayerTweaksPatch.nextId}) {
            View button = AlbumArt.find(root, id);
            if (button == null) continue;
            boolean forward = id == PlayerTweaksPatch.nextId;
            if (step > 0) {
                if (seekButtons.containsKey(button)) continue;
                seekButtons.put(button, Boolean.TRUE);
                button.setOnLongClickListener(v -> longPressSeek(v, forward));
            } else {
                giveBack(button);
            }
        }
        // The full player's own, which are always there.
        boolean full = step > 0 && Settings.fullPlayerSeek();
        for (int id : new int[]{PlayerTweaksPatch.fullPreviousId, PlayerTweaksPatch.fullNextId}) {
            View button = AlbumArt.findControl(root, id);
            if (button == null) continue;
            if (!full) {
                giveBack(button);
            } else if (!seekButtons.containsKey(button)) {
                seekButtons.put(button, Boolean.TRUE);
                boolean forward = id == PlayerTweaksPatch.fullNextId;
                button.setOnLongClickListener(v -> longPressSeek(v, forward));
            }
        }
    }

    private static void giveBack(View button) {
        if (seekButtons.remove(button) == null) return;
        button.setOnLongClickListener(null);
        button.setLongClickable(false);
    }

    /**
     * A long press on a previous or next button in a mini player (YouTube Music's, or the
     * Liquid Glass bar's): skips back or forward by the chosen step. False if that's off.
     */
    static boolean longPressSeek(View button, boolean forward) {
        try {
            if (!PlayerTweaksPatch.isIncluded()) return false;
            long step = seekStepMs();
            Activity activity = PlayerTweaksPatch.installedOn.get();
            if (step == 0 || activity == null) return false;
            android.media.session.MediaController c = Playback.controller(activity);
            long position = Playback.position(c), duration = Playback.duration(c);
            if (position < 0) return false;
            HeldSeek seek = new HeldSeek(position, forward ? step : -step, duration);
            button.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            skip(activity, c, button, seek, duration);
            return true;
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Mini player seek", t);
            return false;
        }
    }

    /** One skip, and the next ones for as long as the button is held, if that's on. */
    private static void skip(Activity activity, android.media.session.MediaController c, View button, HeldSeek seek, long duration) {
        long target = seek.next();
        if (target < 0) return;
        c.getTransportControls().seekTo(target);
        if (!Settings.hideSeekNotice()) showSeekLabel(activity, seek.label(), button);
        if (!Settings.holdToSeek()) return;
        button.postDelayed(() -> {
            // Let go, off the screen, or already another song.
            if (!button.isPressed() || !button.isAttachedToWindow() || Playback.duration(c) != duration) return;
            skip(activity, c, button, seek, duration);
        }, HeldSeek.EVERY_MS);
    }

    // Dragging along the progress line.
    static final int DRAG_IDLE = 0, DRAG_MAYBE = 1, DRAG_SEEKING = 2;
    static int drag = DRAG_IDLE;
    private static float dragDownX, dragDownY;
    private static long dragDuration, lastSeekSent;
    private static final Rect miniBounds = new Rect();
    /** Where the song was as the glass bar's title was held, or -1 for a drag along the line. */
    private static long heldAt = -1;
    /** The title being touched, until it has been held long enough. */
    private static WeakReference<View> holding = new WeakReference<>(null);
    private static final Runnable hold = MiniPlayerSeek::held;

    /**
     * Called with each touch on the main layout before YouTube Music sees it. A sideways drag
     * that starts on the mini player's progress line (its bottom edge) seeks: from then on
     * the touches are this one's (YouTube Music gets a cancel, so its swipe between songs
     * doesn't start). Returns true for the touches this keeps.
     * <p>
     * The Liquid Glass mini player has no line, only a ring around its art, and a swipe on its
     * title changes the song: there, the title is held first, then dragged. The song moves from
     * where it was, a whole song for the title's width.
     */
    static boolean onMiniPlayerDrag(MotionEvent event) {
        return onDrag(event, null);
    }

    /** @param title the Liquid Glass bar's title for a touch on that bar, else null */
    private static boolean onDrag(MotionEvent event, View title) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            letGo();
            if (!Settings.miniDragSeek()) return false;
            if (title != null ? !onTitle(title, event) : LiquidGlassNavBarPatch.active() || !onProgressLine(event)) return false;
            Activity activity = PlayerTweaksPatch.installedOn.get();
            dragDuration = activity == null ? -1 : Playback.duration(Playback.controller(activity));
            if (dragDuration <= 0) return false;
            drag = DRAG_MAYBE;
            dragDownX = event.getRawX();
            dragDownY = event.getRawY();
            heldAt = -1;
            if (title != null) {
                holding = new WeakReference<>(title);
                title.postDelayed(hold, ViewConfiguration.getLongPressTimeout());
            }
            return false;
        }
        if (drag == DRAG_IDLE) return false;
        if (drag == DRAG_MAYBE) {
            if (action == MotionEvent.ACTION_MOVE) {
                float dx = event.getRawX() - dragDownX, dy = event.getRawY() - dragDownY;
                View mini = AlbumArt.miniPlayer();
                int slop = mini == null ? 24 : ViewConfiguration.get(mini.getContext()).getScaledTouchSlop();
                if (Math.abs(dy) > slop && Math.abs(dy) > Math.abs(dx)
                        || Math.abs(dx) > slop && holding.get() != null) {
                    // Up to the player, or a swipe to another song.
                    letGo();
                } else if (Math.abs(dx) > slop) {
                    drag = DRAG_SEEKING;
                    lastSeekSent = 0;
                    seekTo(event, false);
                    // YouTube Music's views had the touch so far: they get a cancel instead.
                    event.setAction(MotionEvent.ACTION_CANCEL);
                    return false;
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                letGo();
            }
            return false;
        }
        // Seeking.
        if (action == MotionEvent.ACTION_MOVE) {
            seekTo(event, false);
        } else if (action == MotionEvent.ACTION_UP) {
            seekTo(event, true);
            drag = DRAG_IDLE;
            hideSeekLabel();
        } else if (action == MotionEvent.ACTION_CANCEL) {
            drag = DRAG_IDLE;
            hideSeekLabel();
        }
        return true;
    }

    /** The finger left before it was a drag, or did something else: nothing seeks. */
    private static void letGo() {
        drag = DRAG_IDLE;
        View title = holding.get();
        holding.clear();
        if (title != null) title.removeCallbacks(hold);
        if (heldAt >= 0) hideSeekLabel();
        heldAt = -1;
    }

    /** The glass bar's title was held: a drag from now on seeks, from where the song is. */
    private static void held() {
        View title = holding.get();
        holding.clear();
        Activity activity = PlayerTweaksPatch.installedOn.get();
        if (title == null || activity == null || drag != DRAG_MAYBE) return;
        long position = Playback.position(Playback.controller(activity));
        if (position < 0) {
            drag = DRAG_IDLE;
            return;
        }
        heldAt = Math.min(position, dragDuration);
        title.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
        showSeekLabel(activity, Playback.format(heldAt) + " / " + Playback.format(dragDuration));
        TextView label = seekLabel.get();
        if (label != null) label.removeCallbacks(hideLabel);
    }

    /** The same for the Liquid Glass bar, which isn't in the main layout. */
    static boolean onSongBar(MotionEvent event) {
        try {
            View title = LiquidGlassNavBarPatch.songTitle();
            return title != null && onDrag(event, title);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Song bar touch", t);
            drag = DRAG_IDLE;
            return false;
        }
    }

    /** The finger is on the Liquid Glass bar's title. */
    private static boolean onTitle(View title, MotionEvent event) {
        if (title == null || !title.isShown() || title.getWidth() == 0) return false;
        title.getLocationOnScreen(PlayerTweaksPatch.location);
        miniBounds.set(PlayerTweaksPatch.location[0], PlayerTweaksPatch.location[1],
                PlayerTweaksPatch.location[0] + title.getWidth(), PlayerTweaksPatch.location[1] + title.getHeight());
        return miniBounds.contains((int) event.getRawX(), (int) event.getRawY());
    }

    /** The finger is on YouTube Music's mini player, near its bottom edge where the progress line is. */
    private static boolean onProgressLine(MotionEvent event) {
        View mini = AlbumArt.miniPlayer();
        if (mini == null || !mini.isShown() || mini.getAlpha() < 0.5f || mini.getWidth() == 0) return false;
        if (!PlayerTweaksPatch.playerClosed()) return false;
        mini.getLocationOnScreen(PlayerTweaksPatch.location);
        int bottom = PlayerTweaksPatch.location[1] + mini.getHeight();
        miniBounds.set(PlayerTweaksPatch.location[0], bottom - Dims.dp(AlbumArt.density, 28), PlayerTweaksPatch.location[0] + mini.getWidth(),
                bottom + Dims.dp(AlbumArt.density, 10));
        return miniBounds.contains((int) event.getRawX(), (int) event.getRawY());
    }

    /** Seeks to where the finger is along the mini player; while moving, at most every 120ms. */
    private static void seekTo(MotionEvent event, boolean last) {
        Activity activity = PlayerTweaksPatch.installedOn.get();
        if (activity == null || miniBounds.width() == 0 || dragDuration <= 0) return;
        long target = heldAt >= 0
                ? dragged(heldAt, event.getRawX() - dragDownX, miniBounds.width(), dragDuration)
                : dragged(0, event.getRawX() - miniBounds.left, miniBounds.width(), dragDuration);
        if (!last) target = Math.min(target, dragDuration - 1000);
        showSeekLabel(activity, Playback.format(target) + " / " + Playback.format(dragDuration));
        long now = SystemClock.uptimeMillis();
        if (!last && now - lastSeekSent < 120) return;
        lastSeekSent = now;
        android.media.session.MediaController c = Playback.controller(activity);
        if (c != null) c.getTransportControls().seekTo(Math.max(0, Math.min(target, dragDuration - 1000)));
    }

    /** Where a drag of {@code dx} from {@code from} ends in a song of {@code duration}, a whole song for {@code width}. */
    static long dragged(long from, float dx, int width, long duration) {
        return Math.max(0, Math.min(duration, from + (long) (dx / width * duration)));
    }

    private static WeakReference<TextView> seekLabel = new WeakReference<>(null);
    private static final Runnable hideLabel = MiniPlayerSeek::hideSeekLabel;

    /** A small pill above the mini player with where the song is going. */
    private static void showSeekLabel(Activity activity, String text) {
        showSeekLabel(activity, text, null);
    }

    /** The same, above the full player's seek bar if {@code button} is one of its buttons. */
    private static void showSeekLabel(Activity activity, String text, View button) {
        TextView label = seekLabel.get();
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null) return;
        if (label == null || label.getParent() != content) {
            label = new TextView(activity);
            label.setTextColor(Color.WHITE);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            label.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
            int ph = Dims.dp(AlbumArt.density, 14), pv = Dims.dp(AlbumArt.density, 6);
            label.setPadding(ph, pv, ph, pv);
            GradientDrawable pill = new GradientDrawable();
            pill.setColor(0xE6282828);
            pill.setCornerRadius(100 * AlbumArt.density);
            label.setBackground(pill);
            label.setElevation(8 * AlbumArt.density);
            content.addView(label, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
            seekLabel = new WeakReference<>(label);
        }
        // Above the mini player (or the Liquid Glass bar's title and buttons over the docked
        // player): its top, less a little.
        View mini = AlbumArt.miniPlayer();
        int above = Dims.dp(AlbumArt.density, 96);
        int top = Integer.MAX_VALUE;
        if (mini != null && mini.isShown()) {
            mini.getLocationOnScreen(PlayerTweaksPatch.location);
            top = PlayerTweaksPatch.location[1];
        }
        if (LiquidGlassNavBarPatch.isIncluded()) top = Math.min(top, LiquidGlassNavBarPatch.songBarTop());
        if (button != null && (button.getId() == PlayerTweaksPatch.fullPreviousId || button.getId() == PlayerTweaksPatch.fullNextId)) {
            View bar = AlbumArt.find(button.getRootView(), PlayerTweaksPatch.timeBarId);
            (bar != null ? bar : button).getLocationOnScreen(PlayerTweaksPatch.location);
            top = PlayerTweaksPatch.location[1];
        }
        if (top != Integer.MAX_VALUE) {
            int[] contentLocation = new int[2];
            content.getLocationOnScreen(contentLocation);
            above = contentLocation[1] + content.getHeight() - top + Dims.dp(AlbumArt.density, 12);
        }
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) label.getLayoutParams();
        if (lp.bottomMargin != above) {
            lp.bottomMargin = above;
            label.setLayoutParams(lp);
        }
        label.setText(Tr.t(text));
        label.setVisibility(View.VISIBLE);
        label.removeCallbacks(hideLabel);
        if (drag != DRAG_SEEKING) label.postDelayed(hideLabel, 900);
    }

    private static void hideSeekLabel() {
        TextView label = seekLabel.get();
        if (label != null) label.setVisibility(View.GONE);
    }
}
