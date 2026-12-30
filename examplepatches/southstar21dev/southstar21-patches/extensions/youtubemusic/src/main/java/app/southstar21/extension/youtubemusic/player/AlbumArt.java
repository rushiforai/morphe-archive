package app.southstar21.extension.youtubemusic.player;

import android.app.Activity;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import app.southstar21.extension.shared.settings.Dims;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.youtubemusic.settings.Settings;

/** Player tweaks: the album art hidden or resized in the full player and the mini player. */
final class AlbumArt {
    /** How much each of the full player's album art sizes scales the art. */
    private static final float[] COVER_SCALES = {1f, 0.9f, 0.8f, 0.7f};
    /** The mini player's album art sizes, in dp; YouTube Music's is 48dp. */
    private static final int[] MINI_COVER_DP = {40, 48, 56};
    private static final int YT_MINI_COVER_DP = 48;
    /** Views this changed and what they had, to give back when a setting is switched off. */
    private static final Map<View, Float> alphas = new WeakHashMap<>();
    /** The alpha this last gave each view, to notice YouTube Music changing it. */
    private static final Map<View, Float> givenAlphas = new WeakHashMap<>();
    private static final Map<View, int[]> slotParams = new WeakHashMap<>();
    private static final Map<View, Boolean> scaled = new WeakHashMap<>();

    private AlbumArt() {
    }

    static float density = 1f;
    /** Weak: found again whenever they're gone or off the window, never kept past their activity. */
    private static WeakReference<View> coverRef = new WeakReference<>(null), pagerRef = new WeakReference<>(null),
            thumbnailRef = new WeakReference<>(null), scrimRef = new WeakReference<>(null), miniPlayerRef = new WeakReference<>(null);

    /** The album art, or the video, in the player and the mini player. */
    static View cover() {
        return coverRef.get();
    }

    static View miniPlayer() {
        return miniPlayerRef.get();
    }

    /** @return whether this changed a layout, so the frame about to be drawn is out of date. */
    static boolean apply(Activity activity) {
        try {
            boolean relayout = PlayerTweaksPatch.layoutPending;
            PlayerTweaksPatch.layoutPending = false;
            View root = activity.getWindow().getDecorView();
            View cover = coverRef.get();
            if (relayout || cover == null || !cover.isAttachedToWindow()) {
                cover = find(root, PlayerTweaksPatch.coverId);
                coverRef = new WeakReference<>(cover);
                pagerRef = new WeakReference<>(find(root, PlayerTweaksPatch.pagerId));
                thumbnailRef = new WeakReference<>(find(root, PlayerTweaksPatch.thumbnailId));
                scrimRef = new WeakReference<>(find(root, PlayerTweaksPatch.scrimTopId));
                miniPlayerRef = new WeakReference<>(find(root, PlayerTweaksPatch.miniPlayerId));
                View bar = find(root, PlayerTweaksPatch.actionBarId);
                if (bar != null) PlayerTweaksPatch.actionBar = new WeakReference<>(bar);
            }
            boolean glass = LiquidGlassNavBarPatch.active();
            // A song, not a video: the video's thumbnail view is hidden while a video plays.
            View pager = pagerRef.get(), thumbnail = thumbnailRef.get();
            boolean song = thumbnail != null && thumbnail.getVisibility() == View.VISIBLE && !drawnByOthers(thumbnail);
            float open = openFraction();
            // The art fades between the mini player's choice and the full player's as it grows.
            // The mini player hides a video too (it has no room for it); the full player shows it.
            float miniAlpha = Settings.hideMiniCover() ? 0f : 1f;
            float playerAlpha = Settings.hidePlayerCover() && song ? 0f : 1f;
            float alpha = miniAlpha + (playerAlpha - miniAlpha) * open;
            setAlpha(cover, alpha);
            setAlpha(pager, playerAlpha == 0f ? alpha : 1f);
            scaleCover(open, song, glass);
            SpinningCover.apply(activity, root, cover, thumbnail, open, thumbnail != null && drawnByOthers(thumbnail),
                    relayout);

            boolean changed = false;
            if (relayout) {
                // YouTube Music's own mini player: the space for the art follows its size, or
                // closes up without it. With the Liquid Glass dock, the dock makes room instead.
                if (!glass) changed = sizeMiniSlots(root);
                View bar = PlayerTweaksPatch.actionBar.get();
                if (bar != null) IconOnlyButtons.centerIcons(bar, Settings.iconOnlyButtons());
                MiniPlayerSeek.setUpSeekButtons(root);
                ButtonSize.apply(root);
                QueueCovers.apply(root);
                SaveButton.apply(root);
                PlaybackSpeed.apply(activity, root);
            }
            return changed;
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Player tweaks", t);
            return false;
        }
    }

    /**
     * Whether another patch draws in the album art's place, which it makes see-through then: Morphe
     * Patches' Animated artwork, with a video over the whole player. It's in the same views as the
     * art, so sizing or hiding those would shrink the video too, to a box of the art's size.
     */
    private static boolean drawnByOthers(View thumbnail) {
        return thumbnail instanceof ImageView && ((ImageView) thumbnail).getImageAlpha() == 0;
    }

    /**
     * How far the player is open, from the art's size: 0 while it's the mini player's (48dp),
     * 1 once it has grown to three times that. YouTube Music sizes it as the player slides.
     */
    private static float openFraction() {
        View cover = coverRef.get();
        if (cover == null || cover.getWidth() == 0) return "MINIMIZED".equals(PlayerTweaksPatch.playerState) ? 0f : 1f;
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
        View cover = coverRef.get();
        if (cover == null) return;
        // The Liquid Glass dock has its own round art: its size isn't this one's.
        int miniSize = glass ? YT_MINI_COVER_DP : MINI_COVER_DP[clamp(Settings.miniCoverSize(), MINI_COVER_DP.length)];
        float miniScale = miniSize / (float) YT_MINI_COVER_DP;
        float playerScale = song ? COVER_SCALES[clamp(Settings.coverSize(), COVER_SCALES.length)] : 1f;
        // Across the whole top of the screen the art has no frame to be smaller in.
        playerScale += (1f - playerScale) * FullScreenArt.amount(scrimRef.get());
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
            cover.getLocationOnScreen(PlayerTweaksPatch.location);
            coverCenterY = PlayerTweaksPatch.location[1] + cover.getHeight() / 2;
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
            page.getLocationOnScreen(PlayerTweaksPatch.location);
            page.setPivotX(page.getWidth() / 2f);
            page.setPivotY(coverCenterY - (PlayerTweaksPatch.location[1] - page.getTranslationY()));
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
        found = findPagerList(pagerRef.get(), 0);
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

    static View find(View root, int id) {
        return id == 0 ? null : root.findViewById(id);
    }

    /**
     * One of the full player's playback buttons. The video's own controls, on the album art, have
     * some with the same ids, and come first.
     */
    static View findControl(View root, int id) {
        View controls = find(root, PlayerTweaksPatch.controlsId);
        View control = controls == null ? null : find(controls, id);
        return control != null ? control : find(root, id);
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
        View spacer = find(root, PlayerTweaksPatch.spacerId);
        boolean changed = sizeSlot(spacer, hide, size);
        if (changed) measureAgainOnceMoved(spacer);
        View pages = find(root, PlayerTweaksPatch.miniPagerId);
        if (pages instanceof ViewGroup && PlayerTweaksPatch.swipeArtId != 0) changed |= sizeSwipeArt((ViewGroup) pages, hide, size);
        return changed;
    }

    private static boolean sizeSwipeArt(ViewGroup group, boolean hide, int size) {
        boolean changed = false;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getId() == PlayerTweaksPatch.swipeArtId) changed |= sizeSlot(child, hide, size);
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
        int defaultSize = Dims.dp(density, YT_MINI_COVER_DP);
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
}
