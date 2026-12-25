package app.template.extension;

import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Small, reversible presentation refinements for Samsung Music 16.2.46.0 Now Playing.
 *
 * Only existing Samsung views are styled. Their parents, layout parameters, listeners,
 * playback callbacks, seek handling, and accessibility actions are left untouched.
 */
@SuppressWarnings({"unused", "WeakerAccess"})
public final class NowPlayingRefinementExtension {
    private static final String TAG = "NowPlayingRefinement";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    // IDs and include IDs verified from the Samsung Music 16.2.46.0 APK layouts.
    private static final int ALBUM_PAGER_ID = 0x7f0b02b3;
    private static final int ALBUM_TRANSITION_ID = 0x7f0b007e;
    private static final int TITLE_ID = 0x7f0b062d;
    private static final int ARTIST_ID = 0x7f0b00ad;
    private static final int SEEK_BAR_ID = 0x7f0b04f2;
    private static final int PREVIOUS_ID = 0x7f0b0470;
    private static final int PLAY_PAUSE_ID = 0x7f0b045e;
    private static final int NEXT_ID = 0x7f0b0409;

    private static final int FALLBACK_ACCENT = Color.rgb(106, 122, 151);
    private static final WeakHashMap<ViewGroup, PlayerState> STATES = new WeakHashMap<>();
    private static PlayerState activeState;

    private NowPlayingRefinementExtension() {
    }

    private static final class ButtonState {
        final WeakReference<View> view;
        final Drawable originalForeground;

        ButtonState(View button) {
            view = new WeakReference<>(button);
            originalForeground = button.getForeground();
        }
    }

    private static final class SeekBarState {
        final WeakReference<SeekBar> view;
        final ColorStateList progress;
        final ColorStateList background;
        final ColorStateList thumb;
        final Drawable originalThumb;

        SeekBarState(SeekBar seekBar) {
            view = new WeakReference<>(seekBar);
            progress = seekBar.getProgressTintList();
            background = seekBar.getProgressBackgroundTintList();
            thumb = seekBar.getThumbTintList();
            originalThumb = seekBar.getThumb();
        }
    }

    private static final class PlayerState {
        final WeakReference<ViewGroup> root;
        final WeakReference<Object> controller;
        final ArrayList<ButtonState> buttons = new ArrayList<>();
        final ArrayList<Runnable> pending = new ArrayList<>();
        WeakReference<View> albumPager = new WeakReference<>(null);
        WeakReference<TextView> artist = new WeakReference<>(null);
        ViewOutlineProvider originalOutlineProvider;
        boolean originalClipToOutline;
        boolean outlineCaptured;
        float originalArtistAlpha = 1.0f;
        boolean artistAlphaCaptured;
        SeekBarState seekBarState;

        Drawable originalRootBackground;
        AuroraMeshDrawable auroraBackground;
        boolean rootBackgroundCaptured;
        View.OnAttachStateChangeListener rootAttachListener;
        View.OnLayoutChangeListener rootLayoutListener;
        ViewTreeObserver.OnGlobalLayoutListener globalLayoutListener;
        ViewTreeObserver registeredTreeObserver;
        Drawable lastArtworkDrawable;
        boolean artworkSampled;
        boolean missingPlayerViewsLogged;
        boolean missingArtworkLogged;

        int accent = FALLBACK_ACCENT;
        boolean active = true;

        PlayerState(ViewGroup root, Object controller) {
            this.root = new WeakReference<>(root);
            this.controller = new WeakReference<>(controller);
        }
    }

    /**
     * Called at the beginning of Samsung's Full Player setup method.
     * Work is posted so Samsung finishes inflating its native player views first.
     */
    public static void attachAfter(Object controller, ViewGroup root) {
        if (controller == null || root == null) return;
        MAIN.post(() -> attachOnMain(controller, root));
    }

    private static void attachOnMain(Object controller, ViewGroup root) {
        if (Looper.myLooper() != Looper.getMainLooper()) return;

        PlayerState current = STATES.get(root);
        if (current != null && current.controller.get() != controller) {
            clearState(current);
            current = null;
        }

        if (activeState != null && activeState != current) {
            ViewGroup previousRoot = activeState.root.get();
            if (previousRoot != root) clearState(activeState);
        }

        PlayerState state = current;
        if (state == null) {
            state = new PlayerState(root, controller);
            STATES.put(root, state);
        }
        activeState = state;

        // Observe attachment before checking for native anchors. Samsung can
        // inflate this scene host while detached and attach its controls later.
        ensureRootAttachObserver(state, root);

        if (state.rootLayoutListener == null) {
            PlayerState attachedState = state;
            state.rootLayoutListener = (view, left, top, right, bottom,
                oldLeft, oldTop, oldRight, oldBottom) ->
                applyNativeViewStyling(attachedState);
            root.addOnLayoutChangeListener(state.rootLayoutListener);
        }
        if (state.globalLayoutListener == null) {
            PlayerState attachedState = state;
            state.globalLayoutListener = () -> applyNativeViewStyling(attachedState);
        }
        ensureGlobalLayoutObserver(state, root);

        // Samsung may attach the actual player scene after createUi returns.
        // Never paint a possibly empty scene host; wait until native player anchors exist.
        applyNativeViewStyling(state);
        scheduleRefresh(state, 280L);
        scheduleRefresh(state, 680L);
        scheduleRefresh(state, 1250L);
        scheduleRefresh(state, 1900L);
        scheduleRefresh(state, 2600L);
    }

    /** Called before Samsung processes metadata for the next track. */
    public static void onTrackChanged(Object controller) {
        MAIN.post(() -> {
            PlayerState state = activeState;
            if (state == null || !state.active || state.controller.get() != controller) return;
            // Keep the previous album's colour field during the metadata/artwork
            // hand-off. It is replaced only when the new real Drawable is ready,
            // avoiding a blue fallback flash between tracks.
            state.lastArtworkDrawable = null;
            state.artworkSampled = false;
            state.missingArtworkLogged = false;
            scheduleRefresh(state, 260L);
            scheduleRefresh(state, 700L);
            scheduleRefresh(state, 1250L);
            scheduleRefresh(state, 1900L);
        });
    }

    private static void scheduleRefresh(PlayerState state, long delayMs) {
        Runnable task = new Runnable() {
            @Override
            public void run() {
                state.pending.remove(this);
                if (!state.active || activeState != state) return;
                applyNativeViewStyling(state);
            }
        };
        state.pending.add(task);
        MAIN.postDelayed(task, delayMs);
    }

    private static void applyNativeViewStyling(PlayerState state) {
        ViewGroup root = state.root.get();
        if (root == null || !state.active) return;

        View pager = root.findViewById(ALBUM_PAGER_ID);
        View titleAnchor = root.findViewById(TITLE_ID);
        View seekAnchor = root.findViewById(SEEK_BAR_ID);
        View playbackAnchor = root.findViewById(PLAY_PAUSE_ID);
        View artworkAnchor = isUsableAnchor(pager)
            ? pager
            : root.findViewById(ALBUM_TRANSITION_ID);
        boolean rootReady = root.isAttachedToWindow()
            && root.getWidth() > 0 && root.getHeight() > 0;
        boolean artworkReady = isUsableAnchor(artworkAnchor);
        boolean titleOrSeekReady = isUsableAnchor(titleAnchor)
            || isUsableAnchor(seekAnchor);
        boolean playbackReady = isUsableAnchor(playbackAnchor);
        boolean hasNativePlayerTree = rootReady
            && artworkReady && titleOrSeekReady && playbackReady;
        if (!hasNativePlayerTree) {
            if (!state.missingPlayerViewsLogged) {
                Log.i(TAG, "Waiting for native Full Player anchors before applying Aurora; "
                    + "root=" + root.getClass().getName()
                    + ", children=" + root.getChildCount()
                    + ", artwork=" + (artworkAnchor != null)
                    + ", title=" + (titleAnchor != null)
                    + ", seek=" + (seekAnchor != null)
                    + ", play=" + (playbackAnchor != null));
                state.missingPlayerViewsLogged = true;
            }
            return;
        }

        ImageView artworkCandidate = !isUsableAnchor(pager)
            ? null
            : findLargestArtwork(pager, new long[] {0L});
        if (artworkCandidate == null || artworkCandidate.getDrawable() == null) {
            artworkCandidate = findLargestArtwork(root, new long[] {0L});
        }
        if (artworkCandidate == null || artworkCandidate.getDrawable() == null) {
            if (!state.missingArtworkLogged) {
                Log.i(TAG, "Waiting for the loaded album artwork before applying Aurora; root="
                    + root.getClass().getName());
                state.missingArtworkLogged = true;
            }
            return;
        }
        state.missingArtworkLogged = false;

        ensureAuroraBackground(state, root);
        ensureRootAttachObserver(state, root);
        if (isUsableAnchor(pager)) {
            // Keep Samsung's native album artwork ImageView and ScaleType untouched.
            // Only the existing pager viewport receives a reversible soft outline.
            applyRoundedArtworkClip(state, pager);
        }

        View titleView = root.findViewById(TITLE_ID);
        View artistView = root.findViewById(ARTIST_ID);
        if (artistView instanceof TextView) {
            TextView artist = (TextView) artistView;
            if (!state.artistAlphaCaptured || state.artist.get() != artist) {
                state.artist = new WeakReference<>(artist);
                state.originalArtistAlpha = artist.getAlpha();
                state.artistAlphaCaptured = true;
            }
            // Keep Samsung's native typeface, size, colour, text and accessibility semantics.
            artist.setAlpha(Math.min(state.originalArtistAlpha, 0.86f));
        }

        View seekView = root.findViewById(SEEK_BAR_ID);
        if (seekView instanceof SeekBar) {
            SeekBar seekBar = (SeekBar) seekView;
            if (state.seekBarState == null || state.seekBarState.view.get() != seekBar) {
                state.seekBarState = new SeekBarState(seekBar);
            }
        }

        rememberButton(state, root.findViewById(PREVIOUS_ID));
        rememberButton(state, root.findViewById(PLAY_PAUSE_ID));
        rememberButton(state, root.findViewById(NEXT_ID));

        refreshArtworkAccent(state);
    }

    private static void ensureAuroraBackground(PlayerState state, ViewGroup root) {
        if (state.auroraBackground != null) return;
        state.originalRootBackground = root.getBackground();
        state.rootBackgroundCaptured = true;
        state.auroraBackground = new AuroraMeshDrawable();
        root.setBackground(state.auroraBackground);
        boolean motionEnabled = root.getContext().getSharedPreferences(
            "happyman_patches", android.content.Context.MODE_PRIVATE
        ).getBoolean("aurora_motion_enabled", false);
        AuroraMeshDrawable.setGlobalMotionEnabled(motionEnabled);
        state.auroraBackground.setMotionEnabled(motionEnabled);
        Log.i(TAG, "Static artwork-derived Aurora background attached to Full Player");
    }

    private static void ensureRootAttachObserver(PlayerState state, ViewGroup root) {
        if (state.rootAttachListener != null) return;
        state.rootAttachListener = new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
                if (!state.active) return;
                if (state.auroraBackground != null) {
                    state.auroraBackground.setMotionEnabled(
                        AuroraMeshDrawable.isGlobalMotionEnabled()
                    );
                }
                ensureGlobalLayoutObserver(state, root);
                applyNativeViewStyling(state);
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
                if (state.auroraBackground != null) {
                    state.auroraBackground.setMotionEnabled(false);
                }
                if (state.registeredTreeObserver != null
                    && state.registeredTreeObserver.isAlive()
                    && state.globalLayoutListener != null) {
                    state.registeredTreeObserver.removeOnGlobalLayoutListener(
                        state.globalLayoutListener
                    );
                }
                state.registeredTreeObserver = null;
            }
        };
        root.addOnAttachStateChangeListener(state.rootAttachListener);
    }

    private static void ensureGlobalLayoutObserver(PlayerState state, ViewGroup root) {
        if (state.globalLayoutListener == null) return;
        ViewTreeObserver observer = root.getViewTreeObserver();
        if (!observer.isAlive() || state.registeredTreeObserver == observer) return;

        if (state.registeredTreeObserver != null
            && state.registeredTreeObserver.isAlive()) {
            state.registeredTreeObserver.removeOnGlobalLayoutListener(
                state.globalLayoutListener
            );
        }
        observer.addOnGlobalLayoutListener(state.globalLayoutListener);
        state.registeredTreeObserver = observer;
    }

    private static boolean isUsableAnchor(View view) {
        return view != null
            && view.getVisibility() == View.VISIBLE
            && view.getWidth() > 0
            && view.getHeight() > 0;
    }

    private static void applyRoundedArtworkClip(PlayerState state, View pager) {
        if (state.albumPager.get() == pager && state.outlineCaptured) return;

        View previousPager = state.albumPager.get();
        if (previousPager != null && state.outlineCaptured) {
            previousPager.setOutlineProvider(state.originalOutlineProvider);
            previousPager.setClipToOutline(state.originalClipToOutline);
        }

        state.albumPager = new WeakReference<>(pager);
        state.originalOutlineProvider = pager.getOutlineProvider();
        state.originalClipToOutline = pager.getClipToOutline();
        state.outlineCaptured = true;

        final float radius = dp(pager, 16.0f);
        pager.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                if (view.getWidth() <= 0 || view.getHeight() <= 0) {
                    outline.setEmpty();
                    return;
                }
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
        pager.setClipToOutline(true);
    }

    private static void rememberButton(PlayerState state, View button) {
        if (button == null) return;
        for (ButtonState saved : state.buttons) {
            if (saved.view.get() == button) return;
        }
        state.buttons.add(new ButtonState(button));
    }

    private static void refreshArtworkAccent(PlayerState state) {
        ViewGroup root = state.root.get();
        if (root == null) return;

        ImageView artwork = null;
        View pager = root.findViewById(ALBUM_PAGER_ID);
        if (pager != null) artwork = findLargestArtwork(pager, new long[] {0L});
        if (artwork == null) artwork = findLargestArtwork(root, new long[] {0L});

        if (artwork == null) {
            View transition = root.findViewById(ALBUM_TRANSITION_ID);
            if (transition instanceof ImageView) artwork = (ImageView) transition;
        }

        Drawable currentArtwork = artwork == null ? null : artwork.getDrawable();
        if (currentArtwork == null) {
            // Retain the last real artwork while Samsung's loader switches tracks.
            // Never replace a live backdrop with a generic fallback during this gap.
            return;
        }
        if (state.artworkSampled && state.lastArtworkDrawable == currentArtwork) return;
        state.lastArtworkDrawable = currentArtwork;
        state.artworkSampled = true;

        int nextAccent = sampleArtworkColor(currentArtwork);
        state.accent = muteAccent(nextAccent);
        if (state.auroraBackground != null) {
            state.auroraBackground.setArtwork(currentArtwork);
        }
        LibraryThemeRefinementExtension.updateActiveArtwork(currentArtwork);

        ColorStateList accentList = ColorStateList.valueOf(state.accent);
        ColorStateList trackList = ColorStateList.valueOf(Color.argb(66, 255, 255, 255));

        SeekBarState savedSeek = state.seekBarState;
        if (savedSeek != null) {
            SeekBar seekBar = savedSeek.view.get();
            if (seekBar != null) {
                seekBar.setProgressTintList(accentList);
                seekBar.setProgressBackgroundTintList(trackList);

                GradientDrawable circularThumb = new GradientDrawable();
                circularThumb.setShape(GradientDrawable.OVAL);
                circularThumb.setColor(Color.argb(244, 246, 248, 255));
                circularThumb.setStroke(
                    Math.round(dp(seekBar, 1.0f)),
                    Color.argb(112,
                        Color.red(state.accent),
                        Color.green(state.accent),
                        Color.blue(state.accent))
                );
                int thumbSize = Math.round(dp(seekBar, 18.0f));
                circularThumb.setSize(thumbSize, thumbSize);
                seekBar.setThumb(circularThumb);
                seekBar.setThumbTintList(null);
            }
        }

        int rippleColor = Color.argb(
            48,
            Color.red(state.accent),
            Color.green(state.accent),
            Color.blue(state.accent)
        );
        ColorStateList rippleList = ColorStateList.valueOf(rippleColor);
        for (ButtonState buttonState : state.buttons) {
            View button = buttonState.view.get();
            if (button != null) {
                GradientDrawable mask = new GradientDrawable();
                mask.setShape(GradientDrawable.OVAL);
                mask.setColor(Color.WHITE);
                // Foreground-only feedback preserves Samsung's background, icon and click listener.
                button.setForeground(new RippleDrawable(rippleList, null, mask));
            }
        }
    }

    private static ImageView findLargestArtwork(View view, long[] largestArea) {
        ImageView best = null;
        if (view instanceof ImageView) {
            ImageView image = (ImageView) view;
            long area = (long) image.getWidth() * (long) image.getHeight();
            if (image.getVisibility() == View.VISIBLE
                && image.getDrawable() != null
                && image.getWidth() >= dp(image, 32.0f)
                && image.getHeight() >= dp(image, 32.0f)
                && area > largestArea[0]) {
                largestArea[0] = area;
                best = image;
            }
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                ImageView candidate = findLargestArtwork(group.getChildAt(i), largestArea);
                if (candidate != null) best = candidate;
            }
        }
        return best;
    }

    private static int sampleArtworkColor(Drawable drawable) {
        final int sampleSize = 24;
        Bitmap bitmap = null;
        android.graphics.Rect oldBounds = new android.graphics.Rect(drawable.getBounds());
        try {
            bitmap = Bitmap.createBitmap(sampleSize, sampleSize, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            drawable.setBounds(0, 0, sampleSize, sampleSize);
            drawable.draw(canvas);

            int[] pixels = new int[sampleSize * sampleSize];
            bitmap.getPixels(pixels, 0, sampleSize, 0, 0, sampleSize, sampleSize);
            long red = 0L;
            long green = 0L;
            long blue = 0L;
            long count = 0L;
            for (int pixel : pixels) {
                if (Color.alpha(pixel) < 64) continue;
                red += Color.red(pixel);
                green += Color.green(pixel);
                blue += Color.blue(pixel);
                count++;
            }
            if (count == 0L) return FALLBACK_ACCENT;
            return Color.rgb((int) (red / count), (int) (green / count), (int) (blue / count));
        } catch (RuntimeException error) {
            Log.w(TAG, "Artwork tint sampling failed; using neutral accent", error);
            return FALLBACK_ACCENT;
        } finally {
            drawable.setBounds(oldBounds);
            if (bitmap != null && !bitmap.isRecycled()) bitmap.recycle();
        }
    }

    private static int muteAccent(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[1] = Math.max(0.24f, Math.min(0.54f, hsv[1] * 0.72f));
        hsv[2] = Math.max(0.42f, Math.min(0.68f, hsv[2] * 0.82f));
        return Color.HSVToColor(hsv);
    }

    /** Called at the start of Samsung's native Full Player scene teardown. */
    public static void detach(Object controller, ViewGroup root) {
        if (controller == null || root == null) return;
        MAIN.post(() -> {
            PlayerState state = STATES.get(root);
            if (state != null && state.controller.get() == controller) clearState(state);
        });
    }

    /** Final cleanup fallback when Samsung disposes the Full Player controller. */
    public static void release(Object controller) {
        if (controller == null) return;
        MAIN.post(() -> {
            ArrayList<PlayerState> matches = new ArrayList<>();
            for (Map.Entry<ViewGroup, PlayerState> entry : STATES.entrySet()) {
                PlayerState state = entry.getValue();
                if (state != null && state.controller.get() == controller) matches.add(state);
            }
            for (PlayerState state : matches) clearState(state);
        });
    }

    private static void clearState(PlayerState state) {
        if (state == null || !state.active) return;
        state.active = false;
        for (Runnable pending : new ArrayList<>(state.pending)) MAIN.removeCallbacks(pending);
        state.pending.clear();

        View pager = state.albumPager.get();
        if (pager != null && state.outlineCaptured) {
            pager.setOutlineProvider(state.originalOutlineProvider);
            pager.setClipToOutline(state.originalClipToOutline);
        }

        TextView artist = state.artist.get();
        if (artist != null && state.artistAlphaCaptured) {
            artist.setAlpha(state.originalArtistAlpha);
        }

        SeekBarState savedSeek = state.seekBarState;
        if (savedSeek != null) {
            SeekBar seekBar = savedSeek.view.get();
            if (seekBar != null) {
                seekBar.setProgressTintList(savedSeek.progress);
                seekBar.setProgressBackgroundTintList(savedSeek.background);
                seekBar.setThumb(savedSeek.originalThumb);
                seekBar.setThumbTintList(savedSeek.thumb);
            }
        }

        for (ButtonState savedButton : state.buttons) {
            View button = savedButton.view.get();
            if (button != null) button.setForeground(savedButton.originalForeground);
        }

        ViewGroup root = state.root.get();
        if (root != null) {
            if (state.auroraBackground != null) {
                state.auroraBackground.setMotionEnabled(false);
            }
            if (state.rootAttachListener != null) {
                root.removeOnAttachStateChangeListener(state.rootAttachListener);
            }
            if (state.rootLayoutListener != null) {
                root.removeOnLayoutChangeListener(state.rootLayoutListener);
            }
            if (state.globalLayoutListener != null
                && state.registeredTreeObserver != null
                && state.registeredTreeObserver.isAlive()) {
                state.registeredTreeObserver.removeOnGlobalLayoutListener(
                    state.globalLayoutListener
                );
            }
            state.registeredTreeObserver = null;
            if (state.rootBackgroundCaptured
                && root.getBackground() == state.auroraBackground) {
                root.setBackground(state.originalRootBackground);
            }
            STATES.remove(root);
        }
        if (activeState == state) activeState = null;
    }

    private static float dp(View view, float value) {
        return value * view.getResources().getDisplayMetrics().density;
    }
}
