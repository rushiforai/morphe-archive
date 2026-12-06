package app.southstar21.extension.youtubemusic.player;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Paint;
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
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Player tweaks: buttons under the song with only their icons, no album art in the player or
 * the mini player, the album art's size in both, bigger times under the seek bar, the player
 * staying open when a mix is started from it, and seeking from the mini player (a long press
 * on its previous and next buttons, or a drag along its progress line).
 * <p>
 * The buttons under the song (like, lyrics, comments, save, share, download, mix) are built by
 * YouTube Music's server driven UI (Litho), which draws the labels itself; there's no label view
 * to hide. Every text it builds passes through {@link #lithoText}, which leaves the labels of
 * this bar empty, and every layout style through {@link #layoutStyle}, which drops the labels'
 * margin and the buttons' minimum width, so each button is laid out around its icon.
 */
@SuppressWarnings("unused")
public final class PlayerTweaksPatch {
    /** The time sizes, in the menu's order, and how much each scales YouTube Music's 12sp. */
    public static final String[] TIME_SIZE_NAMES = {"Default", "Large", "Extra large"};
    private static final float[] TIME_SCALES = {1f, 1.3f, 1.6f};
    public static final String[] PROGRESS_BAR_NAMES = {"Default", "Thick", "Thicker"};
    /** How much thicker the seek bar is at rest; dragged, it grows by half as much again. */
    private static final float[] PROGRESS_BAR_SCALES = {1f, 1.6f, 2.2f};

    /** The album art's sizes in the full player, in the menu's order. */
    public static final String[] COVER_SIZE_NAMES = {"Default", "90%", "80%", "70%"};
    private static final float[] COVER_SCALES = {1f, 0.9f, 0.8f, 0.7f};

    /** The mini player's album art sizes, in the menu's order; YouTube Music's is 48dp. */
    public static final String[] MINI_COVER_SIZE_NAMES = {"Small", "Default", "Large"};
    private static final int[] MINI_COVER_DP = {40, 48, 56};
    private static final int YT_MINI_COVER_DP = 48;

    /** How far a long press on the mini player's previous and next buttons skips. */
    public static final String[] SEEK_NAMES = {"Off", "5 s", "10 s", "15 s"};
    private static final int[] SEEK_SECONDS = {0, 5, 10, 15};

    /** How long after a tap on a button under the song YouTube Music may not close the player. */
    private static final long MIX_GUARD_MS = 2000;

    private static WeakReference<Activity> installedOn = new WeakReference<>(null);
    private static boolean layoutPending = true;

    private static int coverId, pagerId, thumbnailId, spacerId, actionBarId, timeBarId;
    private static int miniPlayerId, miniPagerId, swipeArtId, previousId, nextId;

    /** Views this changed and what they had, to give back when a setting is switched off. */
    private static final Map<View, Float> alphas = new WeakHashMap<>();
    /** The alpha this last gave each view, to notice YouTube Music changing it. */
    private static final Map<View, Float> givenAlphas = new WeakHashMap<>();
    private static final Map<View, int[]> slotParams = new WeakHashMap<>();
    private static final Map<View, Boolean> scaled = new WeakHashMap<>();

    /** The time bar's text paints, with the size YouTube Music gave each. */
    private static final Map<Paint, Float> timePaints = new WeakHashMap<>();
    /** The typeface YouTube Music gave each of the time bar's text paints, to go back to. */
    private static final Map<Paint, android.graphics.Typeface> timeFaces = new WeakHashMap<>();

    /** The player's last state, by its enum name (MINIMIZED, MAXIMIZED_NOW_PLAYING...). */
    private static String playerState = "MINIMIZED";

    private static WeakReference<View> actionBar = new WeakReference<>(null);
    private static boolean actionTapDown;
    private static long lastActionTap;
    private static final Rect hit = new Rect();
    private static final int[] location = new int[2];

    private PlayerTweaksPatch() {
    }

    /** The patch makes this return true. */
    public static boolean isIncluded() {
        return false;
    }

    /** Whether the mini player's album art is hidden (the Liquid Glass dock makes no room for it then). */
    public static boolean miniCoverHidden() {
        return isIncluded() && Settings.hideMiniCover();
    }

    /** Called by YouTubeMusicHooks whenever the main activity gains or loses focus. */
    public static void onMainActivityReady(Activity activity) {
        try {
            if (installedOn.get() == activity) return;
            installedOn = new WeakReference<>(activity);
            coverId = LiquidGlassNavBarPatch.id(activity, "watch_fragment_container");
            pagerId = LiquidGlassNavBarPatch.id(activity, "player_view_pager_container");
            thumbnailId = LiquidGlassNavBarPatch.id(activity, "player_thumbnail");
            spacerId = LiquidGlassNavBarPatch.id(activity, "mini_player_watch_fragment_spacer");
            actionBarId = LiquidGlassNavBarPatch.id(activity, "video_action_bar");
            timeBarId = LiquidGlassNavBarPatch.id(activity, "time_bar");
            miniPlayerId = LiquidGlassNavBarPatch.id(activity, "mini_player");
            miniPagerId = LiquidGlassNavBarPatch.id(activity, "mini_player_view_pager_container");
            swipeArtId = LiquidGlassNavBarPatch.id(activity, "swipeable_mini_player_thumbnail_container");
            // Morphe Patches' buttons (Miniplayer previous and next buttons), if it's included.
            previousId = LiquidGlassNavBarPatch.id(activity, "mini_player_previous_button");
            nextId = LiquidGlassNavBarPatch.id(activity, "mini_player_next_button");
            density = activity.getResources().getDisplayMetrics().density;
            ViewTreeObserver observer = activity.getWindow().getDecorView().getViewTreeObserver();
            observer.addOnGlobalLayoutListener(() -> layoutPending = true);
            // A frame that would show a layout this just changed is skipped: the next one shows
            // the new layout (no flash of the art YouTube Music laid out).
            observer.addOnPreDrawListener(() -> !apply(activity));
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Player tweaks", t);
        }
    }

    /** A setting changed: applies it, or gives back what this changed. */
    public static void refresh() {
        Activity activity = installedOn.get();
        if (activity == null) return;
        layoutPending = true;
        refreshTimes(activity);
        View root = activity.getWindow().getDecorView();
        root.requestLayout();
        root.invalidate();
    }

    // region Album art

    private static float density = 1f;
    private static View cover, pager, thumbnail, miniPlayer;

    /** @return whether this changed a layout, so the frame about to be drawn is out of date. */
    private static boolean apply(Activity activity) {
        try {
            boolean relayout = layoutPending;
            layoutPending = false;
            View root = activity.getWindow().getDecorView();
            if (relayout || cover == null || !cover.isAttachedToWindow()) {
                cover = find(root, coverId);
                pager = find(root, pagerId);
                thumbnail = find(root, thumbnailId);
                miniPlayer = find(root, miniPlayerId);
                View bar = find(root, actionBarId);
                if (bar != null) actionBar = new WeakReference<>(bar);
            }
            boolean glass = LiquidGlassNavBarPatch.isIncluded();
            // A song, not a video: the video's thumbnail view is hidden while a video plays.
            boolean song = thumbnail != null && thumbnail.getVisibility() == View.VISIBLE;
            float open = openFraction();
            // The art fades between the mini player's choice and the full player's as it grows.
            // The mini player hides a video too (it has no room for it); the full player shows it.
            float miniAlpha = Settings.hideMiniCover() ? 0f : 1f;
            float playerAlpha = Settings.hidePlayerCover() && song ? 0f : 1f;
            float alpha = miniAlpha + (playerAlpha - miniAlpha) * open;
            setAlpha(cover, alpha);
            setAlpha(pager, playerAlpha == 0f ? alpha : 1f);
            scaleCover(open, song, glass);

            boolean changed = false;
            if (relayout) {
                // YouTube Music's own mini player: the space for the art follows its size, or
                // closes up without it. With the Liquid Glass dock, the dock makes room instead.
                if (!glass) changed = sizeMiniSlots(root);
                View bar = actionBar.get();
                if (bar != null) centerIcons(bar, Settings.iconOnlyButtons());
                setUpSeekButtons(root);
            }
            return changed;
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Player tweaks", t);
            return false;
        }
    }

    /**
     * How far the player is open, from the art's size: 0 while it's the mini player's (48dp),
     * 1 once it has grown to three times that. YouTube Music sizes it as the player slides.
     */
    private static float openFraction() {
        if (cover == null || cover.getWidth() == 0) return "MINIMIZED".equals(playerState) ? 0f : 1f;
        float mini = YT_MINI_COVER_DP * density;
        float t = (cover.getWidth() - mini * 1.25f) / (mini * 1.75f);
        return Math.max(0f, Math.min(1f, t));
    }

    /**
     * The art's size: the mini player's choice while it's small (grown from its top left corner,
     * where YouTube Music puts it on its slot, so it fills the slot), the full player's choice
     * once open (from its middle), and a blend of the two while the player slides.
     */
    private static void scaleCover(float open, boolean song, boolean glass) {
        if (cover == null) return;
        // The Liquid Glass dock has its own round art: its size isn't this one's.
        int miniSize = glass ? YT_MINI_COVER_DP : MINI_COVER_DP[clamp(Settings.miniCoverSize(), MINI_COVER_DP.length)];
        float miniScale = miniSize / (float) YT_MINI_COVER_DP;
        float playerScale = song ? COVER_SCALES[clamp(Settings.coverSize(), COVER_SCALES.length)] : 1f;
        float scale = miniScale + (playerScale - miniScale) * open;
        if (scale == 1f) {
            if (scaled.remove(cover) != null) {
                cover.setScaleX(1f);
                cover.setScaleY(1f);
            }
        } else {
            scaled.put(cover, Boolean.TRUE);
            cover.setPivotX(cover.getWidth() / 2f * open);
            cover.setPivotY(cover.getHeight() / 2f * open);
            if (cover.getScaleX() != scale) {
                cover.setScaleX(scale);
                cover.setScaleY(scale);
            }
        }
        // The neighbouring songs' art, while swiping in the full player, at the same size: each
        // page on its own (the pager would clip them at its scaled edges).
        ViewGroup pages = pagerPages();
        if (pages == null) return;
        boolean scalePages = open > 0f && playerScale != 1f;
        int coverCenterY = 0;
        if (scalePages) {
            cover.getLocationOnScreen(location);
            coverCenterY = location[1] + cover.getHeight() / 2;
        }
        for (int i = 0; i < pages.getChildCount(); i++) {
            View page = pages.getChildAt(i);
            if (!scalePages) {
                if (scaled.remove(page) != null) {
                    page.setScaleX(1f);
                    page.setScaleY(1f);
                }
                continue;
            }
            scaled.put(page, Boolean.TRUE);
            page.getLocationOnScreen(location);
            page.setPivotX(page.getWidth() / 2f);
            page.setPivotY(coverCenterY - (location[1] - page.getTranslationY()));
            if (page.getScaleX() != playerScale) {
                page.setScaleX(playerScale);
                page.setScaleY(playerScale);
            }
        }
    }

    private static WeakReference<ViewGroup> pagerPagesRef = new WeakReference<>(null);

    /** The full player's pager's pages (the ViewPager2's list), or null. */
    private static ViewGroup pagerPages() {
        ViewGroup found = pagerPagesRef.get();
        if (found != null && found.isAttachedToWindow()) return found;
        found = findPagerList(pager, 0);
        pagerPagesRef = new WeakReference<>(found);
        return found;
    }

    private static ViewGroup findPagerList(View view, int depth) {
        if (!(view instanceof ViewGroup) || depth > 6) return null;
        ViewGroup group = (ViewGroup) view;
        if (group.getClass().getName().endsWith("ViewPager2") && group.getChildCount() > 0
                && group.getChildAt(0) instanceof ViewGroup) {
            return (ViewGroup) group.getChildAt(0);
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            ViewGroup found = findPagerList(group.getChildAt(i), depth + 1);
            if (found != null) return found;
        }
        return null;
    }

    private static int clamp(int index, int length) {
        return index < 0 || index >= length ? (length > 1 ? 1 : 0) : index;
    }

    private static View find(View root, int id) {
        return id == 0 ? null : root.findViewById(id);
    }

    /** Fades a view to {@code alpha} times what YouTube Music gave it. */
    private static void setAlpha(View view, float alpha) {
        if (view == null) return;
        Float given = givenAlphas.get(view);
        // YouTube Music changed it since: that's its own value now.
        if (given != null && view.getAlpha() != given) alphas.put(view, view.getAlpha());
        if (alpha >= 1f) {
            Float original = alphas.remove(view);
            givenAlphas.remove(view);
            if (original != null && view.getAlpha() != original) view.setAlpha(original);
            return;
        }
        Float original = alphas.get(view);
        if (original == null) {
            original = view.getAlpha();
            alphas.put(view, original);
        }
        float value = original * alpha;
        givenAlphas.put(view, value);
        if (view.getAlpha() != value) view.setAlpha(value);
    }

    /**
     * Sizes the mini player's room for the art: its spacer (where YouTube Music puts the art)
     * and the art of the songs either side, which slide in while swiping between songs. Without
     * the art both close up, so the title starts at the left. Returns whether anything changed.
     */
    private static boolean sizeMiniSlots(View root) {
        boolean hide = Settings.hideMiniCover();
        int size = Math.round(MINI_COVER_DP[clamp(Settings.miniCoverSize(), MINI_COVER_DP.length)] * density);
        View spacer = find(root, spacerId);
        boolean changed = sizeSlot(spacer, hide, size);
        if (changed) measureAgainOnceMoved(spacer);
        View pages = find(root, miniPagerId);
        if (pages instanceof ViewGroup && swipeArtId != 0) changed |= sizeSwipeArt((ViewGroup) pages, hide, size);
        return changed;
    }

    private static boolean sizeSwipeArt(ViewGroup group, boolean hide, int size) {
        boolean changed = false;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getId() == swipeArtId) changed |= sizeSlot(child, hide, size);
            else if (child instanceof ViewGroup) changed |= sizeSwipeArt((ViewGroup) child, hide, size);
        }
        return changed;
    }

    /**
     * YouTube Music places the art where the spacer is as it measures the player, before the
     * spacer is laid out again: resized while the app runs, the art kept the old spacer's place
     * (too high, or running past the bottom) until the player opened. So once the spacer has
     * moved, the player is measured once more.
     */
    private static void measureAgainOnceMoved(View spacer) {
        spacer.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                v.removeOnLayoutChangeListener(this);
                v.post(v::requestLayout);
            }
        });
    }

    /**
     * Gives an art slot the chosen size, or none (and no margin after it) without the art; its
     * margin before it stays as the row's left padding. Returns whether it changed.
     */
    private static boolean sizeSlot(View slot, boolean hide, int size) {
        if (slot == null || !(slot.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return false;
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) slot.getLayoutParams();
        int[] original = slotParams.get(slot);
        int defaultSize = Math.round(YT_MINI_COVER_DP * density);
        if (!hide && size == defaultSize) {
            if (original == null) return false;
            slotParams.remove(slot);
            return setSlot(slot, lp, original[0], original[1], original[2]);
        }
        if (original == null) {
            original = new int[]{lp.width, lp.height, lp.getMarginEnd()};
            slotParams.put(slot, original);
        }
        return hide ? setSlot(slot, lp, 0, original[1], 0) : setSlot(slot, lp, size, size, original[2]);
    }

    private static boolean setSlot(View slot, ViewGroup.MarginLayoutParams lp, int width, int height, int marginEnd) {
        if (lp.width == width && lp.height == height && lp.getMarginEnd() == marginEnd) return false;
        lp.width = width;
        lp.height = height;
        lp.setMarginEnd(marginEnd);
        slot.setLayoutParams(lp);
        return true;
    }

    // endregion

    // region Seeking from the mini player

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
    private static void setUpSeekButtons(View root) {
        long step = seekStepMs();
        for (int id : new int[]{previousId, nextId}) {
            View button = find(root, id);
            if (button == null) continue;
            boolean forward = id == nextId;
            if (step > 0) {
                if (seekButtons.containsKey(button)) continue;
                seekButtons.put(button, Boolean.TRUE);
                button.setOnLongClickListener(v -> longPressSeek(v, forward));
            } else if (seekButtons.remove(button) != null) {
                button.setOnLongClickListener(null);
                button.setLongClickable(false);
            }
        }
    }

    /**
     * A long press on a previous or next button in a mini player (YouTube Music's, or the
     * Liquid Glass bar's): skips back or forward by the chosen step. False if that's off.
     */
    public static boolean longPressSeek(View button, boolean forward) {
        try {
            if (!isIncluded()) return false;
            long step = seekStepMs();
            Activity activity = installedOn.get();
            if (step == 0 || activity == null) return false;
            if (!Playback.seekBy(activity, forward ? step : -step)) return false;
            button.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            showSeekLabel(activity, (forward ? "+" : "−") + (step / 1000) + " s");
            return true;
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Mini player seek", t);
            return false;
        }
    }

    /** Whether long presses on the mini player's previous and next buttons skip (Liquid Glass asks). */
    public static boolean longPressSeekOn() {
        return isIncluded() && seekStepMs() > 0;
    }

    // Dragging along the progress line.
    private static final int DRAG_IDLE = 0, DRAG_MAYBE = 1, DRAG_SEEKING = 2;
    private static int drag = DRAG_IDLE;
    private static float dragDownX, dragDownY;
    private static long dragDuration, lastSeekSent;
    private static final Rect miniBounds = new Rect();

    /**
     * Called with each touch on the main layout before YouTube Music sees it. A sideways drag
     * that starts on the mini player's progress line (its bottom edge) seeks: from then on
     * the touches are this one's (YouTube Music gets a cancel, so its swipe between songs
     * doesn't start). Returns true for the touches this keeps.
     */
    private static boolean onMiniPlayerDrag(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            drag = DRAG_IDLE;
            if (!Settings.miniDragSeek() || LiquidGlassNavBarPatch.isIncluded() || !onProgressLine(event)) return false;
            Activity activity = installedOn.get();
            dragDuration = activity == null ? -1 : Playback.duration(Playback.controller(activity));
            if (dragDuration <= 0) return false;
            drag = DRAG_MAYBE;
            dragDownX = event.getRawX();
            dragDownY = event.getRawY();
            return false;
        }
        if (drag == DRAG_IDLE) return false;
        if (drag == DRAG_MAYBE) {
            if (action == MotionEvent.ACTION_MOVE) {
                float dx = event.getRawX() - dragDownX, dy = event.getRawY() - dragDownY;
                View mini = miniPlayer;
                int slop = mini == null ? 24 : ViewConfiguration.get(mini.getContext()).getScaledTouchSlop();
                if (Math.abs(dy) > slop && Math.abs(dy) > Math.abs(dx)) {
                    drag = DRAG_IDLE;
                } else if (Math.abs(dx) > slop) {
                    drag = DRAG_SEEKING;
                    lastSeekSent = 0;
                    seekTo(event, false);
                    // YouTube Music's views had the touch so far: they get a cancel instead.
                    event.setAction(MotionEvent.ACTION_CANCEL);
                    return false;
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                drag = DRAG_IDLE;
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

    /** The finger is on YouTube Music's mini player, near its bottom edge where the progress line is. */
    private static boolean onProgressLine(MotionEvent event) {
        View mini = miniPlayer;
        if (mini == null || !mini.isShown() || mini.getAlpha() < 0.5f || mini.getWidth() == 0) return false;
        if (!"MINIMIZED".equals(playerState)) return false;
        mini.getLocationOnScreen(location);
        int bottom = location[1] + mini.getHeight();
        miniBounds.set(location[0], bottom - Math.round(22 * density), location[0] + mini.getWidth(),
                bottom + Math.round(10 * density));
        return miniBounds.contains((int) event.getRawX(), (int) event.getRawY());
    }

    /** Seeks to where the finger is along the mini player; while moving, at most every 120ms. */
    private static void seekTo(MotionEvent event, boolean last) {
        Activity activity = installedOn.get();
        if (activity == null || miniBounds.width() == 0 || dragDuration <= 0) return;
        float fraction = (event.getRawX() - miniBounds.left) / miniBounds.width();
        fraction = Math.max(0f, Math.min(1f, fraction));
        long target = (long) (fraction * dragDuration);
        if (!last) target = Math.min(target, dragDuration - 1000);
        showSeekLabel(activity, Playback.format(target) + " / " + Playback.format(dragDuration));
        long now = SystemClock.uptimeMillis();
        if (!last && now - lastSeekSent < 120) return;
        lastSeekSent = now;
        android.media.session.MediaController c = Playback.controller(activity);
        if (c != null) c.getTransportControls().seekTo(Math.max(0, Math.min(target, dragDuration - 1000)));
    }

    private static WeakReference<TextView> seekLabel = new WeakReference<>(null);
    private static final Runnable hideLabel = PlayerTweaksPatch::hideSeekLabel;

    /** A small pill above the mini player with where the song is going. */
    private static void showSeekLabel(Activity activity, String text) {
        TextView label = seekLabel.get();
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null) return;
        if (label == null || label.getParent() != content) {
            label = new TextView(activity);
            label.setTextColor(Color.WHITE);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            label.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
            int ph = Math.round(14 * density), pv = Math.round(6 * density);
            label.setPadding(ph, pv, ph, pv);
            GradientDrawable pill = new GradientDrawable();
            pill.setColor(0xE6282828);
            pill.setCornerRadius(100 * density);
            label.setBackground(pill);
            label.setElevation(8 * density);
            content.addView(label, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
            seekLabel = new WeakReference<>(label);
        }
        // Above the mini player (or the Liquid Glass bar): its top, less a little.
        View mini = miniPlayer;
        int above = Math.round(96 * density);
        if (mini != null && mini.isShown()) {
            mini.getLocationOnScreen(location);
            int[] contentLocation = new int[2];
            content.getLocationOnScreen(contentLocation);
            above = contentLocation[1] + content.getHeight() - location[1] + Math.round(12 * density);
        }
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) label.getLayoutParams();
        if (lp.bottomMargin != above) {
            lp.bottomMargin = above;
            label.setLayoutParams(lp);
        }
        label.setText(text);
        label.setVisibility(View.VISIBLE);
        label.removeCallbacks(hideLabel);
        if (drag != DRAG_SEEKING) label.postDelayed(hideLabel, 900);
    }

    private static void hideSeekLabel() {
        TextView label = seekLabel.get();
        if (label != null) label.setVisibility(View.GONE);
    }

    // endregion

    // region Icon-only buttons

    private static final String ACTION_BAR_PATH = "video_action_bar.eml";

    /** Icons this moved to their button's middle. */
    private static final Map<View, Boolean> centered = new WeakHashMap<>();

    /**
     * Without its label a button keeps more padding after the icon than before it (room YouTube
     * Music leaves for the label), which leaves the icon left of the middle: each icon is moved
     * over to its button's middle.
     */
    private static void centerIcons(View view, boolean on) {
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        if (view.isClickable() && group.getChildCount() > 0) {
            View icon = group.getChildAt(0);
            // Only once the label is gone: YouTube Music builds the button again for that (on
            // the next song), and until then the label is still beside the icon. Without it,
            // what's right of the icon is its padding plus the label's small margin.
            int after = view.getWidth() - icon.getRight();
            float density = view.getResources().getDisplayMetrics().density;
            boolean labelGone = after - icon.getLeft() < 16 * density;
            if (on && labelGone) {
                float shift = (view.getWidth() - icon.getWidth()) / 2f - icon.getLeft();
                if (icon.getTranslationX() != shift) icon.setTranslationX(shift);
                centered.put(icon, Boolean.TRUE);
            } else if (centered.remove(icon) != null) {
                icon.setTranslationX(0f);
            }
            return;
        }
        for (int i = 0; i < group.getChildCount(); i++) centerIcons(group.getChildAt(i), on);
    }

    /** The context of the text being built on this thread (Litho builds on several). */
    private static final ThreadLocal<Object> textContext = new ThreadLocal<>();
    /** The context's field with the component's path ("...eml|..."), found once. */
    private static volatile java.lang.reflect.Field pathField;
    private static volatile boolean pathFieldSearched;

    /** Called by the patch right before a Litho text component builds its text. */
    public static void lithoTextContext(Object context) {
        textContext.set(context);
    }

    /**
     * Called by the patch with the text a Litho text component just built. Returns what to show:
     * nothing for the buttons under the song with icon-only buttons on, so YouTube Music lays
     * each button out around its icon alone.
     */
    public static CharSequence lithoText(CharSequence text) {
        try {
            if (!isIncluded() || text == null || text.length() == 0 || !Settings.iconOnlyButtons()) return text;
            Object context = textContext.get();
            if (context == null) return text;
            CharSequence path = path(context);
            // The buttons under the song, labels and counts alike; the bar is its own component.
            return path != null && startsWith(path, ACTION_BAR_PATH) ? "" : text;
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Litho text", t);
            return text;
        }
    }

    /**
     * The layout style's getters, by name: width check, width, height check, height, minimum
     * width check. The patch replaces this with the names it found, or "" if it found none.
     */
    public static String layoutStyleGetters() {
        return "";
    }

    private static String[] getters;
    /** An icon's size in the button bar, as the server gives it (an ImageType's width). */
    private static volatile Object iconSize;

    /**
     * Called by the patch with the layout style YouTube Music is about to give a component, the
     * component's context set just before, and the component's layout node. Returns the style
     * to use, or null for none. With icon-only buttons, under the button bar: no style for the
     * labels (their margin goes), no minimum width for the buttons, and the like button's
     * animation in a box the size of the other icons (the animation is drawn larger than its box,
     * centered, as before).
     */
    public static Object layoutStyle(Object original, Object node) {
        Object style = original;
        try {
            if (isIncluded() && style != null) {
                Object context = textContext.get();
                ButtonOrder.styling(context == null ? null : path(context), node);
            }
            return iconOnlyStyle(style);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Layout style", t);
            return style;
        }
    }

    private static Object iconOnlyStyle(Object style) {
        try {
            if (!isIncluded() || style == null || !Settings.iconOnlyButtons()) return style;
            Object context = textContext.get();
            CharSequence path = context == null ? null : path(context);
            if (path == null || !startsWith(path, ACTION_BAR_PATH)) return style;
            if (endsWith(path, "|TextType|")) return null;
            if (getters == null) {
                String names = layoutStyleGetters();
                getters = names.isEmpty() ? new String[0] : names.split(",");
            }
            if (getters.length != 5) return style;
            boolean image = endsWith(path, "|ImageType|");
            boolean likeBox = !image && isLikeBox(path.toString());
            Class<?>[] interfaces = style.getClass().getInterfaces();
            if (interfaces.length == 0) return style;
            return java.lang.reflect.Proxy.newProxyInstance(style.getClass().getClassLoader(), interfaces,
                    (proxy, method, args) -> {
                        String name = method.getName();
                        if (args == null || args.length == 0) {
                            if (name.equals(getters[4])) return false;
                            if (likeBox && iconSize != null) {
                                if (name.equals(getters[0]) || name.equals(getters[2])) return true;
                                if (name.equals(getters[1]) || name.equals(getters[3])) return iconSize;
                            }
                        }
                        Object result = method.invoke(style, args);
                        if (image && name.equals(getters[1]) && result != null) iconSize = result;
                        return result;
                    });
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Layout style", t);
            return style;
        }
    }

    private static final String LIKE_ICON_PATH = "|animated_like_icon.eml";
    /** The like and dislike pill's halves: "...|video_action_button_pill.eml-fe|id|" and three containers. */
    private static final String PILL_PATH = "|video_action_button_pill.eml";
    private static final String HALF_SUFFIX = "|ContainerType|ContainerType|ContainerType|";
    private static final byte[] THUMB_DOWN = "thumb_down".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);

    /**
     * Called by the component filter for each Litho component built. True for the halves of the
     * like and dislike pill, while the dislike button is hidden: {@link #hide} tells them apart
     * by their data (their paths are the same).
     */
    public static boolean mayHide(Object context) {
        try {
            if (!isIncluded() || !Settings.hideDislike()) return false;
            CharSequence path = path(context);
            if (path == null || !startsWith(path, ACTION_BAR_PATH) || !endsWith(path, HALF_SUFFIX)) return false;
            String text = path.toString();
            int pill = text.lastIndexOf(PILL_PATH);
            if (pill < 0) return false;
            // Right under the pill: its name, its id, then the three containers.
            int bars = 0;
            for (int i = pill + 1; i < text.length(); i++) if (text.charAt(i) == '|') bars++;
            return bars == 5;
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Hide dislike", t);
            return false;
        }
    }

    /**
     * The dislike half: its data names its icon (thumb_down, outlined or filled), and unlike the
     * like half (whose data names it too) it has no like animation. The line between the halves
     * goes too: the only one with next to no data.
     */
    public static boolean hide(Object context, byte[] data) {
        try {
            if (data == null || !mayHide(context)) return false;
            if (contains(data, LIKE_ANIMATION)) return false;
            return contains(data, THUMB_DOWN) || data.length <= DIVIDER_MAX_BYTES;
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Hide dislike", t);
            return false;
        }
    }

    private static final byte[] LIKE_ANIMATION =
            "like-button-animation".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
    /** The line between the halves has only its size and color (42 bytes on 9.46.51). */
    private static final int DIVIDER_MAX_BYTES = 64;

    private static boolean contains(byte[] data, byte[] wanted) {
        outer:
        for (int i = 0; i <= data.length - wanted.length; i++) {
            for (int k = 0; k < wanted.length; k++) {
                if (data[i + k] != wanted[k]) continue outer;
            }
            return true;
        }
        return false;
    }

    private static boolean endsWith(CharSequence text, String suffix) {
        int start = text.length() - suffix.length();
        if (start < 0) return false;
        for (int i = 0; i < suffix.length(); i++) {
            if (text.charAt(start + i) != suffix.charAt(i)) return false;
        }
        return true;
    }

    /** The like animation's box: the container right under animated_like_icon ("...eml-fe|id|ContainerType|"). */
    private static boolean isLikeBox(String path) {
        int start = path.lastIndexOf(LIKE_ICON_PATH);
        if (start < 0) return false;
        String rest = path.substring(start + 1);
        int bars = 0;
        for (int i = 0; i < rest.length(); i++) if (rest.charAt(i) == '|') bars++;
        return bars == 3 && rest.endsWith("|ContainerType|");
    }

    /** Without copying the path: this runs for every text YouTube Music builds. */
    private static boolean startsWith(CharSequence text, String prefix) {
        if (text.length() < prefix.length()) return false;
        for (int i = 0; i < prefix.length(); i++) {
            if (text.charAt(i) != prefix.charAt(i)) return false;
        }
        return true;
    }

    static CharSequence path(Object context) throws IllegalAccessException {
        java.lang.reflect.Field field = pathField;
        if (field == null) {
            if (pathFieldSearched) return null;
            for (java.lang.reflect.Field f : context.getClass().getDeclaredFields()) {
                if (f.getType() == StringBuilder.class) {
                    f.setAccessible(true);
                    field = f;
                    break;
                }
            }
            pathField = field;
            pathFieldSearched = true;
            if (field == null) return null;
        }
        return (CharSequence) field.get(context);
    }

    // endregion

    // region Times

    /**
     * Called by the patch each time YouTube Music sets up one of the time bar's text paints
     * (elapsed and total time): scales the size it gave to the chosen one.
     */
    public static void timeTextPaint(Paint paint) {
        try {
            if (!isIncluded() || paint == null) return;
            float base = paint.getTextSize();
            timePaints.put(paint, base);
            timeFaces.put(paint, paint.getTypeface());
            paint.setTextSize(base * timeScale());
            setTimeWeight(paint, paint.getTypeface());
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Player times", t);
        }
    }

    /** Gives a time paint YouTube Music's own typeface, or its bold, as chosen. */
    private static void setTimeWeight(Paint paint, android.graphics.Typeface own) {
        if (!Settings.timeBold()) {
            paint.setTypeface(own);
            paint.setFakeBoldText(false);
            return;
        }
        android.graphics.Typeface bold = android.graphics.Typeface.create(own, android.graphics.Typeface.BOLD);
        paint.setTypeface(bold);
        // A typeface with no bold of its own is thickened instead.
        paint.setFakeBoldText(bold == null || !bold.isBold());
    }

    // endregion

    // region Seek bar

    private static float seekBarScale() {
        int size = Settings.progressBar();
        return isIncluded() && size > 0 && size < PROGRESS_BAR_SCALES.length ? PROGRESS_BAR_SCALES[size] : 1f;
    }

    /** Replaced by the patch: whether the time bar draws its newer seek bar, which grows while dragged. */
    public static boolean seekBarGrows(View bar) {
        return false;
    }

    /** Replaced by the patch: sets the time bar's seek bar up again, as YouTube Music does when its style changes. */
    public static void seekBarSetUp(View bar) {
    }

    /** Called by the patch with the newer seek bar's height at rest, in pixels: gives back the chosen one. */
    public static int seekBarResting(View bar, int height) {
        try {
            if (!seekBarGrows(bar)) return height;
            return Math.round(height * seekBarScale());
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Seek bar", t);
            return height;
        }
    }

    /** Called by the patch with the newer seek bar's height while dragged, in pixels: gives back the chosen one. */
    public static int seekBarDragging(View bar, int height) {
        try {
            if (!seekBarGrows(bar)) return height;
            return Math.round(height * (1f + (seekBarScale() - 1f) / 2f));
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Seek bar", t);
            return height;
        }
    }

    /** Called by the patch with the plain seek bar's height, in pixels: gives back the chosen one. */
    public static int seekBarPlain(View bar, int height) {
        return Math.max(1, Math.round(height * seekBarScale()));
    }

    private static float timeScale() {
        int size = Settings.timeSize();
        return size >= 0 && size < TIME_SCALES.length ? TIME_SCALES[size] : 1f;
    }

    /** The seek bar thickness the time bar was last set up with here. */
    private static float shownSeekScale = 1f;

    private static void refreshTimes(Activity activity) {
        float scale = timeScale();
        for (Map.Entry<Paint, Float> entry : timePaints.entrySet()) {
            Paint paint = entry.getKey();
            if (paint == null) continue;
            paint.setTextSize(entry.getValue() * scale);
            if (timeFaces.containsKey(paint)) setTimeWeight(paint, timeFaces.get(paint));
        }
        View bar = find(activity.getWindow().getDecorView(), timeBarId);
        if (bar != null) {
            float seek = seekBarScale();
            if (seek != shownSeekScale) {
                shownSeekScale = seek;
                try {
                    // Its heights are taken when it's set up, so it's set up again with the new ones.
                    seekBarSetUp(bar);
                } catch (Throwable t) {
                    Log.e(YouTubeMusicHooks.TAG, "Seek bar", t);
                }
            }
            bar.requestLayout();
            bar.invalidate();
        }
    }

    // endregion

    // region Mix

    /**
     * Called by the patch with every touch on the main layout (the player and the pages under
     * it), before YouTube Music handles it: notes a tap on the buttons under the song, and
     * seeks for a drag along the mini player's progress line. Returns true for a touch this
     * keeps (YouTube Music doesn't see it then).
     */
    public static boolean onPlayerTouch(MotionEvent event) {
        try {
            if (!isIncluded() || event == null) return false;
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                actionTapDown = inActionBar(event);
                // Any other touch ends the guard: a swipe down or the collapse button closes the
                // player as usual.
                if (!actionTapDown) lastActionTap = 0;
            } else if (action == MotionEvent.ACTION_UP && actionTapDown) {
                actionTapDown = false;
                if (inActionBar(event)) lastActionTap = SystemClock.uptimeMillis();
            } else if (action == MotionEvent.ACTION_CANCEL) {
                actionTapDown = false;
            }
            return onMiniPlayerDrag(event);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Player tweaks touch", t);
            drag = DRAG_IDLE;
            return false;
        }
    }

    private static boolean inActionBar(MotionEvent event) {
        View bar = actionBar.get();
        if (bar == null || !bar.isShown() || bar.getWidth() == 0) return false;
        bar.getLocationOnScreen(location);
        hit.set(location[0], location[1], location[0] + bar.getWidth(), location[1] + bar.getHeight());
        return hit.contains((int) event.getRawX(), (int) event.getRawY());
    }

    /**
     * Called by the patch when YouTube Music moves the player to a new state (open, mini player,
     * closed...). Returns false to keep it where it is: YouTube Music minimizes the player right
     * after a mix is started from its button, which isn't what the button is for.
     */
    public static boolean allowPlayerState(Object state) {
        try {
            if (!isIncluded() || !(state instanceof Enum)) return true;
            String name = ((Enum<?>) state).name();
            if ("MINIMIZED".equals(name) && Settings.keepPlayerOnMix() && lastActionTap != 0
                    && SystemClock.uptimeMillis() - lastActionTap <= MIX_GUARD_MS) {
                Log.i(YouTubeMusicHooks.TAG, "Kept the player open after a button under the song");
                return false;
            }
            playerState = name;
            return true;
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Player state", t);
            return true;
        }
    }

    // endregion
}
