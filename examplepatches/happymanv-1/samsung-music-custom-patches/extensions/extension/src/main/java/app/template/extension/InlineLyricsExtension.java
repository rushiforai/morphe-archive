package app.template.extension;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.ContextWrapper;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.ScrollView;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.AlignmentSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Switch;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import java.util.ArrayList;

/**
 * Small, optional inline-lyrics overlay for Samsung Music 16.2.46.0.
 *
 * It reuses Samsung Music's own synced-lyrics data model and the same player
 * position source used by the app's Lyrics V3 controller. Reflection is used
 * because the app's internal model classes are not part of this extension's
 * compile-time API.
 */
@SuppressWarnings({"unused", "WeakerAccess"})
public final class InlineLyricsExtension {
    private static final String TAG = "InlineLyricsExtension";
    private static final long UPDATE_INTERVAL_MS = 250L;
    private static final int FALLBACK_GLASS_COLOR = Color.rgb(78, 55, 52);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<ViewGroup, FrameLayout> OVERLAYS = new WeakHashMap<>();
    private static final WeakHashMap<ViewGroup, ViewGroup> OVERLAY_HOSTS = new WeakHashMap<>();
    private static final WeakHashMap<ViewGroup, PlayerRootAttachListener> DETACH_LISTENERS =
        new WeakHashMap<>();
    private static final WeakHashMap<ViewGroup, CardPositionObserver> POSITION_OBSERVERS =
        new WeakHashMap<>();
    private static final int FULL_PLAYER_CONTENT_ROOT_VIEW_ID = 0x7f0b01b7;
    private static final int LIST_BUTTON_VIEW_ID = 0x7f0b032a;
    private static final int FAVORITE_BUTTON_VIEW_ID = 0x7f0b0270;
    private static final int ADD_TO_PLAYLIST_BUTTON_VIEW_ID = 0x7f0b006a;
    private static final int ALBUM_VIEW_PAGER_VIEW_ID = 0x7f0b02b3;
    private static final int ALBUM_TRANSITION_VIEW_ID = 0x7f0b007e;
    private static final int ARTIST_VIEW_ID = 0x7f0b00ad;
    // Used only to measure the marquee title bounds; the title view is never translated.
    private static final int PLAYER_TITLE_VIEW_ID = 0x7f0b062d;
    private static final int[] ACTION_ROW_ANCHOR_IDS = {
        LIST_BUTTON_VIEW_ID,
        FAVORITE_BUTTON_VIEW_ID,
        ADD_TO_PLAYLIST_BUTTON_VIEW_ID
    };
    // Samsung resizes/repositions album art and metadata between PAUSED and PLAYING.
    // These are layout-bound changes (not translations), so observe their real layout events.
    private static final int[] POSITION_CHANGE_ANCHOR_IDS = {
        ALBUM_VIEW_PAGER_VIEW_ID,
        ALBUM_TRANSITION_VIEW_ID,
        PLAYER_TITLE_VIEW_ID,
        ARTIST_VIEW_ID
    };

    private static volatile Object lyricsModel;
    // Keep the last non-null Lyrics V3 model across transient null callbacks during scene entry.
    private static volatile Object pendingLyrics;
    private static volatile long currentTrackId = Long.MIN_VALUE;
    private static ViewGroup activeRoot;
    private static TextView activeText;
    private static boolean tickerScheduled;
    private static String lastRenderFailureSignature;
    private static int lastRenderedLineIndex = Integer.MIN_VALUE;
    private static int activeGlassColor = FALLBACK_GLASS_COLOR;
    private static WeakReference<View> activeMiniPlayerView = new WeakReference<>(null);
    private static WeakReference<Object> activeMiniPlayerController = new WeakReference<>(null);
    private static WeakReference<Object> activeMiniPlayerAlbumController = new WeakReference<>(null);
    private static WeakReference<Object> activeFullPlayerController = new WeakReference<>(null);
    private static WeakReference<ViewGroup> fullPlayerRootRef = new WeakReference<>(null);
    // The DEX lifecycle receives the outer scene host; all player lookups use controller_root.
    private static WeakReference<ViewGroup> fullPlayerSceneHostRef = new WeakReference<>(null);
    private static boolean lyricsPanelOpen;
    private static Dialog lyricsDialog;
    private static AuroraMeshDrawable lyricsPanelAurora;
    private static ScrollView lyricsPanelScrollView;
    private static LinearLayout lyricsPanelRowsContainer;
    private static final ArrayList<TextView> LYRICS_PANEL_ROWS = new ArrayList<>();
    private static final ArrayList<Integer> LYRICS_PANEL_MODEL_INDICES = new ArrayList<>();
    private static Object lyricsPanelModel;
    private static int activeLyricsPanelIndex = Integer.MIN_VALUE;
    private static long manualLyricsScrollUntilUptimeMs;
    private static ValueAnimator lyricsAutoScrollAnimator;
    private static long lyricsAutoScrollGeneration;
    private static View lyricsPanelNativeView;
    private static int lyricsPanelNativeOriginalVisibility = -1;
    private static volatile long latestPlayerPositionMs = -1L;

    private static String latestCardLyric = "";
    private static int latestCardLineIndex = Integer.MIN_VALUE;
    private static WeakReference<ViewGroup> externalLyricsRoot = new WeakReference<>(null);
    private static WeakReference<TextView> externalLyricsTarget = new WeakReference<>(null);

    private static long fullPlayerAttachGeneration;
    private static boolean fullPlayerSceneActive;
    private static String lastNoLyricsDiagnosticSignature;

    private static int glassBlurRadiusDp = 18;
    private static int glassOpacityPercent = 32;
    // 0dp keeps the Mini Player rectangular; higher values round its outer surface.
    private static int miniPlayerCornerRadiusDp = 18;
    private static final WeakHashMap<View, GlassBackdropDrawable> GLASS_BACKDROPS = new WeakHashMap<>();
    private static final WeakHashMap<View, MiniPlayerGlassState> MINI_PLAYER_GLASS_STATES =
        new WeakHashMap<>();
    private static long miniPlayerAttachGeneration;

    private static final class MiniPlayerGlassState {
        final Drawable originalBackground;
        final ViewOutlineProvider originalOutlineProvider;
        final boolean originalClipToOutline;
        final float originalElevation;
        final ViewOutlineProvider glassOutlineProvider;
        float cornerRadiusPx;
        WeakReference<ViewGroup> parent = new WeakReference<>(null);
        GlassBackdropDrawable backdrop;

        MiniPlayerGlassState(View view) {
            originalBackground = view.getBackground();
            originalOutlineProvider = view.getOutlineProvider();
            originalClipToOutline = view.getClipToOutline();
            originalElevation = view.getElevation();

            cornerRadiusPx = dp(view.getContext(), miniPlayerCornerRadiusDp);
            glassOutlineProvider = new ViewOutlineProvider() {
                @Override
                public void getOutline(View target, Outline outline) {
                    if (target.getWidth() <= 0 || target.getHeight() <= 0) {
                        outline.setEmpty();
                        return;
                    }
                    float radius = Math.min(
                        cornerRadiusPx,
                        Math.min(target.getWidth(), target.getHeight()) / 2.0f
                    );
                    outline.setRoundRect(
                        0, 0, target.getWidth(), target.getHeight(), radius
                    );
                }
            };
        }
    }

    private static final class PlayerRootAttachListener
        implements View.OnAttachStateChangeListener {

        private final WeakReference<ViewGroup> rootRef;
        private final WeakReference<Object> controllerRef;
        private final Runnable pendingDetach;

        PlayerRootAttachListener(ViewGroup root, Object controller) {
            rootRef = new WeakReference<>(root);
            controllerRef = new WeakReference<>(controller);
            pendingDetach = () -> {
                ViewGroup currentRoot = rootRef.get();
                Object currentController = controllerRef.get();
                if (currentRoot == null || currentController == null
                    || !fullPlayerSceneActive
                    || fullPlayerRootRef.get() != currentRoot
                    || activeFullPlayerController.get() != currentController
                    || currentRoot.isAttachedToWindow()) return;

                // Scene transitions can temporarily detach and reattach the same
                // host. Only treat it as a real exit if it stays detached.
                fullPlayerSceneActive = false;
                dismissLyricsPanel();
                detach(currentRoot);
            };
        }

        boolean belongsTo(Object controller) {
            return controllerRef.get() == controller;
        }

        void cancelPendingDetach() {
            MAIN.removeCallbacks(pendingDetach);
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            cancelPendingDetach();
            ViewGroup root = rootRef.get();
            Object controller = controllerRef.get();
            if (root == null || controller == null) return;
            if (!fullPlayerSceneActive
                || fullPlayerRootRef.get() != root
                || activeFullPlayerController.get() != controller) return;
            attach(root);
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            ViewGroup root = rootRef.get();
            Object controller = controllerRef.get();
            if (root == null || controller == null
                || !fullPlayerSceneActive
                || fullPlayerRootRef.get() != root
                || activeFullPlayerController.get() != controller) return;

            // Do not tear down the lyrics layer on a transient detach during the
            // Full Player's scene/transition animation.
            cancelPendingDetach();
            MAIN.postDelayed(pendingDetach, 420L);
        }
    }

    private static final class CardPositionObserver {
        private final WeakReference<ViewGroup> playerRootRef;
        private final WeakReference<ViewGroup> overlayHostRef;
        private final WeakReference<FrameLayout> overlayRef;
        private final WeakReference<TextView> cardRef;
        private final ArrayList<WeakReference<View>> actionAnchors = new ArrayList<>();
        private final ArrayList<WeakReference<View>> positionChangeAnchors = new ArrayList<>();
        private String lastPositionSignature;

        private final View.OnLayoutChangeListener rootLayoutListener =
            (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                updateAnchorAndPosition();

        private final View.OnLayoutChangeListener hostLayoutListener =
            (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                updatePosition();

        private final View.OnLayoutChangeListener overlayLayoutListener =
            (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                updatePosition();

        private final View.OnLayoutChangeListener anchorLayoutListener =
            (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                updatePosition();

        private final View.OnLayoutChangeListener cardLayoutListener =
            (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                updatePosition();

        CardPositionObserver(
            ViewGroup playerRoot,
            ViewGroup overlayHost,
            FrameLayout overlay,
            TextView card
        ) {
            playerRootRef = new WeakReference<>(playerRoot);
            overlayHostRef = new WeakReference<>(overlayHost);
            overlayRef = new WeakReference<>(overlay);
            cardRef = new WeakReference<>(card);
            playerRoot.addOnLayoutChangeListener(rootLayoutListener);
            overlayHost.addOnLayoutChangeListener(hostLayoutListener);
            overlay.addOnLayoutChangeListener(overlayLayoutListener);
            card.addOnLayoutChangeListener(cardLayoutListener);
            updateAnchorAndPosition();
        }

        boolean belongsTo(
            ViewGroup playerRoot, ViewGroup overlayHost,
            FrameLayout overlay, TextView card
        ) {
            return playerRootRef.get() == playerRoot
                && overlayHostRef.get() == overlayHost
                && overlayRef.get() == overlay
                && cardRef.get() == card;
        }

        void refreshPosition() {
            updateAnchorAndPosition();
        }

        private boolean containsAnchor(ArrayList<View> views, View target) {
            for (View view : views) {
                if (view == target) return true;
            }
            return false;
        }

        private void updateAnchorAndPosition() {
            ViewGroup playerRoot = playerRootRef.get();
            if (playerRoot == null) return;

            synchronizeLayoutAnchors(playerRoot, ACTION_ROW_ANCHOR_IDS, actionAnchors);
            synchronizeLayoutAnchors(
                playerRoot, POSITION_CHANGE_ANCHOR_IDS, positionChangeAnchors
            );
            updatePosition();
        }

        private void synchronizeLayoutAnchors(
            ViewGroup playerRoot,
            int[] viewIds,
            ArrayList<WeakReference<View>> observed
        ) {
            ArrayList<View> nextAnchors = new ArrayList<>();
            for (int id : viewIds) {
                View candidate = playerRoot.findViewById(id);
                if (candidate != null && !containsAnchor(nextAnchors, candidate)) {
                    nextAnchors.add(candidate);
                }
            }

            for (WeakReference<View> reference : observed) {
                View previous = reference.get();
                if (previous != null && !containsAnchor(nextAnchors, previous)) {
                    previous.removeOnLayoutChangeListener(anchorLayoutListener);
                }
            }

            ArrayList<WeakReference<View>> refreshed = new ArrayList<>();
            for (View candidate : nextAnchors) {
                boolean alreadyObserved = false;
                for (WeakReference<View> reference : observed) {
                    if (reference.get() == candidate) {
                        alreadyObserved = true;
                        break;
                    }
                }
                if (!alreadyObserved) candidate.addOnLayoutChangeListener(anchorLayoutListener);
                refreshed.add(new WeakReference<>(candidate));
            }

            observed.clear();
            observed.addAll(refreshed);
        }

        private int bottomInRoot(ViewGroup playerRoot, View anchor, int[] rootPosition) {
            if (anchor == null || anchor.getVisibility() != View.VISIBLE
                || !anchor.isLaidOut() || anchor.getHeight() <= 0) {
                return Integer.MIN_VALUE;
            }
            int[] anchorPosition = new int[2];
            anchor.getLocationInWindow(anchorPosition);
            int topInRoot = anchorPosition[1] - rootPosition[1];
            int bottomInRoot = topInRoot + anchor.getHeight();
            // During the collapsed-to-expanded transition, Full Player metadata can
            // temporarily remain outside controller_root's 363px collapsed bounds.
            // Ignore those transitional coordinates until the native root has expanded.
            if (topInRoot < 0 || bottomInRoot > playerRoot.getHeight()) {
                return Integer.MIN_VALUE;
            }
            return bottomInRoot;
        }

        private void updatePosition() {
            ViewGroup playerRoot = playerRootRef.get();
            ViewGroup overlayHost = overlayHostRef.get();
            FrameLayout overlay = overlayRef.get();
            TextView card = cardRef.get();
            if (playerRoot == null || overlayHost == null || overlay == null || card == null
                || !playerRoot.isAttachedToWindow() || !overlayHost.isAttachedToWindow()
                || !overlay.isAttachedToWindow()
                || playerRoot.getWidth() <= 0 || playerRoot.getHeight() <= 0
                || overlay.getWidth() <= 0 || overlay.getHeight() <= 0) return;

            if (!isFullPlayerReady(playerRoot)) {
                if (overlay.getVisibility() != View.GONE) {
                    overlay.setVisibility(View.GONE);
                }
                return;
            }
            if (overlay.getVisibility() != View.VISIBLE) {
                overlay.setVisibility(View.VISIBLE);
            }

            ViewGroup.LayoutParams rawParams = card.getLayoutParams();
            // The card is inside our FrameLayout. Never cast Samsung's ConstraintLayout params.
            if (!(rawParams instanceof FrameLayout.LayoutParams)) return;

            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) rawParams;
            int height = playerRoot.getHeight();
            int[] rootPosition = new int[2];
            int[] overlayPosition = new int[2];
            playerRoot.getLocationInWindow(rootPosition);
            // LayoutParams are applied to children of this exact FrameLayout.
            // Measure this view's real window position instead of reconstructing
            // it from the parent's dimensions and padding.
            overlay.getLocationInWindow(overlayPosition);
            int overlayContentTopInRoot = overlayPosition[1] - rootPosition[1]
                + overlay.getPaddingTop();

            int actionRowTop = Integer.MAX_VALUE;
            int measuredAnchors = 0;
            // Keep the lyric card above all native action controls.
            for (WeakReference<View> reference : actionAnchors) {
                View anchor = reference.get();
                if (anchor == null || anchor.getVisibility() != View.VISIBLE
                    || anchor.getHeight() <= 0 || !anchor.isLaidOut()) continue;

                int[] anchorPosition = new int[2];
                anchor.getLocationInWindow(anchorPosition);
                int anchorTopInRoot = anchorPosition[1] - rootPosition[1];
                if (anchorTopInRoot < 0 || anchorTopInRoot > height) continue;
                actionRowTop = Math.min(actionRowTop, anchorTopInRoot);
                measuredAnchors++;
            }

            int cardHeight = card.getHeight() > 0
                ? card.getHeight()
                : card.getMeasuredHeight();
            if (cardHeight <= 0) cardHeight = dp(playerRoot.getContext(), 72);

            // The metadata must be measured from the real Full Player root, not
            // the smaller FrameLayout used only as the overlay drawing host.
            int metadataBottom = Integer.MIN_VALUE;
            metadataBottom = Math.max(metadataBottom, bottomInRoot(
                playerRoot, playerRoot.findViewById(PLAYER_TITLE_VIEW_ID), rootPosition
            ));
            metadataBottom = Math.max(metadataBottom, bottomInRoot(
                playerRoot, playerRoot.findViewById(ARTIST_VIEW_ID), rootPosition
            ));

            int gap = dp(playerRoot.getContext(), 8);
            int safeTop = Math.round(height * 0.12f);
            int safeBottom = Math.round(height * 0.88f);
            int minimumCardTop = safeTop;
            if (metadataBottom != Integer.MIN_VALUE) {
                minimumCardTop = Math.max(minimumCardTop, metadataBottom + gap);
            }

            int maximumCardTop = safeBottom - cardHeight;
            if (measuredAnchors > 0 && actionRowTop < height - dp(playerRoot.getContext(), 12)) {
                maximumCardTop = Math.min(maximumCardTop, actionRowTop - gap - cardHeight);
            }

            int desiredCardTop;
            if (maximumCardTop >= minimumCardTop) {
                desiredCardTop = minimumCardTop + (maximumCardTop - minimumCardTop) / 2;
            } else {
                // Never place the fixed three-line card over the native action row.
                // The previous fallback chose minimumCardTop, even when that
                // put the card below the maximum safe top and directly on top
                // of the playlist/favourite/plus controls.
                desiredCardTop = Math.max(0, maximumCardTop);
            }

            // Use an absolute top anchor relative to the actual overlay child.
            // This is the coordinate system FrameLayout.LayoutParams.topMargin uses.
            int desiredTopMargin = Math.max(
                dp(playerRoot.getContext(), 8),
                desiredCardTop - overlayContentTopInRoot
            );
            boolean cardParamsChanged = params.gravity
                    != (Gravity.TOP | Gravity.CENTER_HORIZONTAL)
                || Math.abs(params.topMargin - desiredTopMargin) >= 2
                || params.bottomMargin != 0;
            if (cardParamsChanged) {
                params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
                params.topMargin = desiredTopMargin;
                params.bottomMargin = 0;
                card.setLayoutParams(params);
            }

            String positionSignature = "root=" + playerRoot.getWidth() + "x" + playerRoot.getHeight()
                + " overlay=" + overlay.getWidth() + "x" + overlay.getHeight()
                + " overlayTop=" + overlayContentTopInRoot
                + " metadataBottom=" + metadataBottom
                + " actionRowTop=" + (measuredAnchors == 0 ? -1 : actionRowTop)
                + " cardHeight=" + cardHeight
                + " desiredRootTop=" + desiredCardTop
                + " topMargin=" + desiredTopMargin;
            if (!positionSignature.equals(lastPositionSignature)) {
                lastPositionSignature = positionSignature;
                Log.i(TAG, "Lyrics card position: " + positionSignature);
            }
        }

        void release() {
            ViewGroup playerRoot = playerRootRef.get();
            ViewGroup overlayHost = overlayHostRef.get();
            TextView card = cardRef.get();
            if (playerRoot != null) {
                playerRoot.removeOnLayoutChangeListener(rootLayoutListener);
            }
            if (overlayHost != null) {
                overlayHost.removeOnLayoutChangeListener(hostLayoutListener);
            }
            FrameLayout overlay = overlayRef.get();
            if (overlay != null) {
                overlay.removeOnLayoutChangeListener(overlayLayoutListener);
            }
            if (card != null) card.removeOnLayoutChangeListener(cardLayoutListener);
            for (WeakReference<View> reference : actionAnchors) {
                View anchor = reference.get();
                if (anchor != null) anchor.removeOnLayoutChangeListener(anchorLayoutListener);
            }
            for (WeakReference<View> reference : positionChangeAnchors) {
                View anchor = reference.get();
                if (anchor != null) anchor.removeOnLayoutChangeListener(anchorLayoutListener);
            }
            actionAnchors.clear();
            positionChangeAnchors.clear();
            lastPositionSignature = null;
            playerRootRef.clear();
            overlayHostRef.clear();
            overlayRef.clear();
            cardRef.clear();
        }
    }

    private static final Runnable TICKER = new Runnable() {
        @Override
        public void run() {
            renderCurrentLine();
            if (activeRoot != null) {
                MAIN.postDelayed(this, UPDATE_INTERVAL_MS);
            } else {
                tickerScheduled = false;
            }
        }
    };

    private static void enableNativeSyncedLyrics(View nativeLyricsView) {
        if (nativeLyricsView == null) return;
        try {
            Method method = findMethod(
                nativeLyricsView.getClass(),
                "setSyncedLyricEnabled",
                new Class<?>[] { boolean.class }
            );
            method.invoke(nativeLyricsView, true);
            Log.i(TAG, "Enabled Samsung LyricsView synced-line highlighting");
        } catch (Exception error) {
            Log.e(TAG, "Could not enable Samsung synced-line highlighting", error);
        }
    }

    /**
     * Waits for Samsung's real LyricsView to complete its first fullscreen measure/layout
     * before restarting its own Choreographer-driven sync loop. Calling f(0) from a plain
     * root.post() can run before the reparented RecyclerView has a usable viewport.
     */
    private InlineLyricsExtension() {
    }

    /**
     * Called at the beginning of Samsung Music's Full Player setup method.
     * Posting defers overlay creation until that method has finished adding its own views,
     * while preserving the original ViewGroup before Samsung Music reuses the parameter register.
     */
    public static void attachAfter(Object controller, ViewGroup sceneHost) {
        if (controller == null || sceneHost == null) return;

        ViewGroup previousRoot = fullPlayerRootRef.get();
        ViewGroup previousSceneHost = fullPlayerSceneHostRef.get();
        Object previousController = activeFullPlayerController.get();
        boolean startingNewScene = !fullPlayerSceneActive
            || previousSceneHost != sceneHost
            || previousController != controller;
        if (startingNewScene) {
            dismissLyricsPanel();
            if (previousRoot != null) {
                removeRootAttachListener(previousRoot);
                detach(previousRoot);
            }
            fullPlayerRootRef.clear();
        }

        final long requestGeneration = ++fullPlayerAttachGeneration;
        activeFullPlayerController = new WeakReference<>(controller);
        fullPlayerSceneHostRef = new WeakReference<>(sceneHost);
        fullPlayerSceneActive = true;
        loadGlassSettings(sceneHost.getContext());

        Runnable resolve = () ->
            resolveFullPlayerContentRoot(controller, sceneHost, requestGeneration, 0);
        if (!sceneHost.post(resolve)) {
            Log.w(TAG, "attachAfter: sceneHost.post returned false; posting on main handler");
            MAIN.post(resolve);
        }
    }

    /**
     * The DEX method receives the outer ContentFrameLayout, not Samsung's actual
     * player content container. Resolve controller_root first so duplicate resource
     * IDs in the Mini Player can never be selected by Full Player lookups.
     */
    private static void resolveFullPlayerContentRoot(
        Object controller, ViewGroup sceneHost, long requestGeneration, int attempt
    ) {
        if (requestGeneration != fullPlayerAttachGeneration
            || activeFullPlayerController.get() != controller
            || fullPlayerSceneHostRef.get() != sceneHost
            || !fullPlayerSceneActive) return;

        View candidate = sceneHost.getId() == FULL_PLAYER_CONTENT_ROOT_VIEW_ID
            ? sceneHost
            : sceneHost.findViewById(FULL_PLAYER_CONTENT_ROOT_VIEW_ID);
        if (candidate instanceof ViewGroup) {
            ViewGroup playerRoot = (ViewGroup) candidate;
            int sceneHeight = sceneHost.getHeight();
            boolean expanded = sceneHeight > 0 && playerRoot.getHeight() >= sceneHeight * 0.60f;
            if (!expanded) {
                if (attempt < 24) {
                    MAIN.postDelayed(
                        () -> resolveFullPlayerContentRoot(
                            controller, sceneHost, requestGeneration, attempt + 1
                        ),
                        120L
                    );
                } else {
                    Log.w(TAG, "controller_root did not reach expanded Full Player height; "
                        + "skipping inline lyrics rather than attaching over the Mini Player"
                        + ", root=" + playerRoot.getWidth() + "x" + playerRoot.getHeight()
                        + ", sceneHeight=" + sceneHeight);
                }
                return;
            }
            ViewGroup previousRoot = fullPlayerRootRef.get();
            if (previousRoot != null && previousRoot != playerRoot) {
                removeRootAttachListener(previousRoot);
                detach(previousRoot);
            }
            fullPlayerRootRef = new WeakReference<>(playerRoot);
            Log.i(TAG, "Resolved Full Player content root: id=0x"
                + Integer.toHexString(FULL_PLAYER_CONTENT_ROOT_VIEW_ID)
                + ", class=" + playerRoot.getClass().getName()
                + ", size=" + playerRoot.getWidth() + "x" + playerRoot.getHeight()
                + ", attached=" + playerRoot.isAttachedToWindow());
            ensureRootAttachListener(playerRoot, controller);
            attach(playerRoot, 0);
            return;
        }

        if (attempt < 24) {
            MAIN.postDelayed(
                () -> resolveFullPlayerContentRoot(
                    controller, sceneHost, requestGeneration, attempt + 1
                ),
                120L
            );
        } else {
            Log.w(TAG, "Could not resolve controller_root (id=0x"
                + Integer.toHexString(FULL_PLAYER_CONTENT_ROOT_VIEW_ID)
                + ") after 8 retries; refusing to attach lyrics to the outer scene host");
        }
    }

    /** Called after the Full Player scene has been attached. */
    public static void attach(ViewGroup root) {
        attach(root, 0);
    }

    private static void attach(ViewGroup root, int attempt) {
        if (root == null) return;
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(() -> attach(root, attempt));
            return;
        }

        Object controller = activeFullPlayerController.get();
        if (!fullPlayerSceneActive
            || controller == null || fullPlayerRootRef.get() != root) return;

        // Register before checking measurement so an initially detached scene can
        // resume when Samsung attaches it to the player host.
        ensureRootAttachListener(root, controller);

        if (!root.isAttachedToWindow() || root.getWidth() <= 0 || root.getHeight() <= 0) {
            scheduleAttachRetry(root, attempt, "Full Player host is not attached/measured");
            return;
        }
        if (!isFullPlayerReady(root)) {
            FrameLayout existingOverlay = OVERLAYS.get(root);
            if (existingOverlay != null && existingOverlay.getVisibility() != View.GONE) {
                existingOverlay.setVisibility(View.GONE);
            }
            scheduleAttachRetry(root, attempt,
                "controller_root is collapsed or list_button has not reached its expanded position");
            return;
        }

        ViewGroup overlayHost = findLyricsOverlayHost(root);
        if (overlayHost == null) {
            scheduleAttachRetry(root, attempt,
                "No safe full-size FrameLayout host found for the lyrics overlay");
            return;
        }

        if (activeRoot != null && activeRoot != root) {
            TextView oldText = activeText;
            if (oldText != null) GLASS_BACKDROPS.remove(oldText);
            removeOverlay(activeRoot);
        }

        TextView nextText;
        try {
            nextText = findOrCreateTextView(root, overlayHost);
            if (nextText == null) {
                scheduleAttachRetry(root, attempt, "Lyrics overlay host is not ready");
                return;
            }
        } catch (RuntimeException error) {
            Log.e(TAG, "attach: could not create overlay", error);
            activeRoot = null;
            activeText = null;
            return;
        }

        activeRoot = root;
        activeText = nextText;
        // The replacement Full Player may have registered its external capsule
        // before this independent lyrics overlay finished attaching. Rebind now
        // that activeRoot/activeText are authoritative.
        restoreExternalLyricsTarget();
        FrameLayout overlay = OVERLAYS.get(root);
        if (overlay != null) {
            ensureCardPositionObserver(root, overlayHost, overlay, nextText);
        }
        loadGlassSettings(root.getContext());

        // Keep Samsung's native album-art callback untouched; artwork taps do not open Lyrics.

        Log.i(TAG, "attach: overlay ready; root=" + root.getClass().getName()
            + ", host=" + overlayHost.getClass().getName()
            + ", rootSize=" + root.getWidth() + "x" + root.getHeight()
            + ", hostSize=" + overlayHost.getWidth() + "x" + overlayHost.getHeight());
        scheduleGlassTintUpdate(root, 180L);

        if (!lyricsPanelOpen && !tickerScheduled) {
            tickerScheduled = true;
            MAIN.removeCallbacks(TICKER);
            MAIN.post(TICKER);
        }
    }

    private static void scheduleAttachRetry(ViewGroup root, int attempt, String reason) {
        if (attempt >= 8) {
            Log.w(TAG, "attach: giving up after measured retries; " + reason
                + ", root=" + root.getClass().getName());
            return;
        }
        final long generation = fullPlayerAttachGeneration;
        MAIN.postDelayed(() -> {
            if (generation != fullPlayerAttachGeneration
                || !fullPlayerSceneActive
                || fullPlayerRootRef.get() != root
                || !root.isAttachedToWindow()) return;
            attach(root, attempt + 1);
        }, 140L);
    }

    /**
     * A Full Player is ready only when controller_root is expanded and its native
     * queue/action anchor is laid out in the player area. The Mini Player can reuse
     * several resource IDs, so every target lookup stays scoped to controller_root.
     */
    private static boolean isFullPlayerReady(ViewGroup root) {
        if (root == null || !root.isAttachedToWindow()
            || root.getWidth() <= 0 || root.getHeight() <= 0
            || root.getPaddingTop() > 0) return false;

        int screenHeight = root.getResources().getDisplayMetrics().heightPixels;
        if (screenHeight <= 0
            || root.getHeight() <= screenHeight * 0.60f) return false;

        View actionAnchor = root.findViewById(LIST_BUTTON_VIEW_ID);
        // FullPlayerReplacementExtension intentionally makes the original
        // list_button INVISIBLE after wiring its custom Queue mirror. Visibility
        // is therefore not a readiness signal here; the native anchor keeps its
        // measured bounds and is valid as long as its geometry is laid out in the
        // expanded player area.
        return actionAnchor != null
            && actionAnchor.isLaidOut()
            && actionAnchor.getHeight() > 0
            && actionAnchor.getTop() > 0;
    }

    private static void ensureRootAttachListener(ViewGroup root, Object controller) {
        synchronized (DETACH_LISTENERS) {
            PlayerRootAttachListener existing = DETACH_LISTENERS.get(root);
            if (existing != null && existing.belongsTo(controller)) {
                existing.cancelPendingDetach();
                return;
            }
            if (existing != null) {
                existing.cancelPendingDetach();
                root.removeOnAttachStateChangeListener(existing);
                DETACH_LISTENERS.remove(root);
            }
            PlayerRootAttachListener listener = new PlayerRootAttachListener(root, controller);
            root.addOnAttachStateChangeListener(listener);
            DETACH_LISTENERS.put(root, listener);
        }
    }

    private static void removeRootAttachListener(ViewGroup root) {
        if (root == null) return;
        PlayerRootAttachListener listener;
        synchronized (DETACH_LISTENERS) {
            listener = DETACH_LISTENERS.remove(root);
        }
        // Unregister unconditionally, even if Android is already dispatching detach.
        if (listener != null) {
            listener.cancelPendingDetach();
            root.removeOnAttachStateChangeListener(listener);
        }
    }

    private static void ensureCardPositionObserver(
        ViewGroup playerRoot,
        ViewGroup overlayHost,
        FrameLayout overlay,
        TextView card
    ) {
        CardPositionObserver existing = POSITION_OBSERVERS.get(overlayHost);
        if (existing != null
            && existing.belongsTo(playerRoot, overlayHost, overlay, card)) {
            existing.refreshPosition();
            return;
        }
        if (existing != null) {
            existing.release();
            POSITION_OBSERVERS.remove(overlayHost);
        }
        POSITION_OBSERVERS.put(
            overlayHost,
            new CardPositionObserver(playerRoot, overlayHost, overlay, card)
        );
    }

    private static void releaseCardPositionObserver(ViewGroup root) {
        CardPositionObserver observer = POSITION_OBSERVERS.remove(root);
        if (observer != null) observer.release();
    }

    /** Internal scene detach: remove our overlay immediately but preserve the Lyrics session. */
    public static void onFullPlayerSceneDetaching(
        Object controller, ViewGroup sceneContainer
    ) {
        if (controller == null || activeFullPlayerController.get() != controller) return;
        ViewGroup root = fullPlayerRootRef.get();
        fullPlayerSceneActive = false;
        fullPlayerAttachGeneration++;
        dismissLyricsPanel();
        if (root != null) {
            Log.i(TAG, "Full Player scene detaching; closing lyrics panel and removing inline overlay");
            detach(root);
        }
        fullPlayerRootRef.clear();
        fullPlayerSceneHostRef.clear();
    }

    /** Final disposal; unlike detachScene(), release() ends the Full Player controller. */
    public static void onFullPlayerReleased(Object controller) {
        if (controller == null || activeFullPlayerController.get() != controller) return;

        fullPlayerSceneActive = false;
        dismissLyricsPanel();
        ViewGroup root = fullPlayerRootRef.get();
        if (root != null) {
            removeRootAttachListener(root);
            detach(root);
        } else {
            MAIN.removeCallbacks(TICKER);
            tickerScheduled = false;
        }

        fullPlayerAttachGeneration++;
        fullPlayerSceneActive = false;
        activeRoot = null;
        activeText = null;
        fullPlayerRootRef.clear();
        fullPlayerSceneHostRef.clear();
        activeFullPlayerController = new WeakReference<>(null);
        lyricsModel = null;
        pendingLyrics = null;
        currentTrackId = Long.MIN_VALUE;
        latestPlayerPositionMs = -1L;
        lyricsPanelOpen = false;
        externalLyricsRoot = new WeakReference<>(null);
        externalLyricsTarget = new WeakReference<>(null);
        lastRenderedLineIndex = Integer.MIN_VALUE;
        lastRenderFailureSignature = null;
        Log.i(TAG, "Full Player released; inline lyrics session cleared");
    }

    /**
     * Deliberately leave Samsung's native album-art callback untouched.
     * Artwork taps must never be redirected to Lyrics V3.
     */
    public static void onAlbumViewCallbackInstalled(Object fullPlayer) {
        // No-op by design: preserve the stock Samsung album-art behavior.
    }

    /** Called for every Full Player metadata event. Samsung Music can repeat the
     * same metadata event, so clear the active model only when its media id changes.
     */
    public static void onMetadata(Object metadata) {
        if (metadata == null) {
            return;
        }
        try {
            long nextTrackId = ((Number) invoke(metadata, "a", new Class<?>[]{})).longValue();
            if (nextTrackId != currentTrackId) {
                Log.i(TAG, "metadata track changed; clearing previous lyric model");
                currentTrackId = nextTrackId;
                clearLyrics();
                ViewGroup root = activeRoot;
                if (root != null) {
                    scheduleGlassTintUpdate(root, 350L);
                }
                MAIN.postDelayed(InlineLyricsExtension::refreshLyricsPanelArtwork, 420L);
                MAIN.postDelayed(InlineLyricsExtension::refreshLyricsPanelArtwork, 900L);
                scheduleMiniPlayerTintUpdate(350L, miniPlayerAttachGeneration);
            }
        } catch (Exception ignored) {
            // Metadata inspection is best-effort; do not affect playback.
        }
    }

    /** Called after Samsung Music finishes loading a lyric model. */
    public static void setLyrics(Object model) {
        if (model == null) {
            Object retained = pendingLyrics;
            if (retained != null) {
                lyricsModel = retained;
                Log.i(TAG, "setLyrics received transient null; preserving pending model type="
                    + retained.getClass().getName() + ", track=" + currentTrackId);
                return;
            }
            clearLyrics();
            Log.i(TAG, "setLyrics called with null model and no pending model");
            return;
        }

        pendingLyrics = model;
        lyricsModel = model;
        latestCardLyric = "";
        latestCardLineIndex = Integer.MIN_VALUE;
        lastRenderedLineIndex = Integer.MIN_VALUE;
        lastRenderFailureSignature = null;
        lastNoLyricsDiagnosticSignature = null;
        Log.i(TAG, "setLyrics received model type=" + model.getClass().getName());
        ViewGroup root = activeRoot;
        if (root != null) {
            scheduleGlassTintUpdate(root, 120L);
        }
        MAIN.post(() -> {
            if (lyricsPanelOpen) {
                rebuildLyricsPanelRows();
                refreshLyricsPanelArtwork();
            }
            if (activeRoot != null && !lyricsPanelOpen) {
                renderCurrentLine();
                restoreExternalLyricsTarget();
            }
        });
        // Lyrics V3 can deliver the model before either UI host has completed its
        // first layout. Retry the first line render after Samsung's position model
        // and the replacement target have both settled.
        MAIN.postDelayed(() -> {
            if (!lyricsPanelOpen && activeRoot != null) {
                renderCurrentLine();
                restoreExternalLyricsTarget();
            }
        }, 140L);
        MAIN.postDelayed(() -> {
            if (!lyricsPanelOpen && activeRoot != null) {
                renderCurrentLine();
                restoreExternalLyricsTarget();
            }
        }, 360L);
        MAIN.postDelayed(InlineLyricsExtension::refreshLyricsPanelArtwork, 220L);
    }

    /** Clears the active model when a new track starts. */
    public static void clearLyrics() {
        lyricsModel = null;
        pendingLyrics = null;
        latestCardLyric = "";
        lastNoLyricsDiagnosticSignature = null;
        latestCardLineIndex = Integer.MIN_VALUE;
        TextView textView = activeText;
        if (textView != null) {
            textView.post(() -> {
                if (textView == activeText) {
                    textView.setText("");
                    hideText(textView);
                }
            });
        }
        MAIN.post(() -> {
            if (lyricsPanelOpen) rebuildLyricsPanelRows();
        });
    }

    /**
     * The overlay is attached only to a full-size FrameLayout. Adding a MATCH_PARENT
     * child to an arbitrary native ViewGroup can change LinearLayout/ConstraintLayout
     * measurement and squeeze the whole Full Player during repeated scene transitions.
     */
    private static ViewGroup findLyricsOverlayHost(ViewGroup root) {
        if (root == null || root.getWidth() <= 0 || root.getHeight() <= 0) return null;

        // Dev52 correctly scopes all player lookups to controller_root, but that
        // container is not necessarily a FrameLayout. Keep the overlay in the
        // original fullscreen ContentFrameLayout when it is a safe FrameLayout
        // ancestor; geometry and metadata remain measured against controller_root.
        ViewGroup sceneHost = fullPlayerSceneHostRef.get();
        if (sceneHost instanceof FrameLayout
            && sceneHost.isAttachedToWindow()
            && sceneHost.getWidth() >= root.getWidth() * 0.80f
            && sceneHost.getHeight() >= root.getHeight() * 0.80f
            && isViewDescendantOf(root, sceneHost)) {
            Log.i(TAG, "Using fullscreen scene FrameLayout as lyrics overlay host: "
                + sceneHost.getClass().getName()
                + ", hostSize=" + sceneHost.getWidth() + "x" + sceneHost.getHeight()
                + ", playerRoot=" + root.getWidth() + "x" + root.getHeight());
            return sceneHost;
        }

        // If controller_root itself is a FrameLayout, it remains the safest host.
        if (root instanceof FrameLayout) return root;
        if (root.getWidth() <= 0 || root.getHeight() <= 0) return null;

        ViewGroup[] best = new ViewGroup[] { null };
        long[] bestArea = new long[] { 0L };
        findLyricsOverlayHost(root, root, best, bestArea);
        if (best[0] == null) {
            Log.w(TAG, "No safe FrameLayout overlay host: sceneHost="
                + (sceneHost == null ? "null" : sceneHost.getClass().getName())
                + ", playerRoot=" + root.getClass().getName()
                + ", playerRootSize=" + root.getWidth() + "x" + root.getHeight());
        }
        return best[0];
    }

    private static boolean isViewDescendantOf(View child, ViewGroup ancestor) {
        View current = child;
        while (current != null) {
            if (current == ancestor) return true;
            if (!(current.getParent() instanceof View)) return false;
            current = (View) current.getParent();
        }
        return false;
    }

    private static void findLyricsOverlayHost(
        View view, ViewGroup root, ViewGroup[] best, long[] bestArea
    ) {
        if (view instanceof FrameLayout) {
            ViewGroup candidate = (ViewGroup) view;
            boolean fillsHost = candidate.getWidth() >= root.getWidth() * 0.80f
                && candidate.getHeight() >= root.getHeight() * 0.80f;
            int anchorCount = 0;
            for (int id : ACTION_ROW_ANCHOR_IDS) {
                if (candidate.findViewById(id) != null) anchorCount++;
            }
            long area = (long) candidate.getWidth() * candidate.getHeight();
            if (fillsHost && anchorCount >= 2 && area > bestArea[0]) {
                best[0] = candidate;
                bestArea[0] = area;
            }
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                findLyricsOverlayHost(group.getChildAt(i), root, best, bestArea);
            }
        }
    }

    private static TextView findOrCreateTextView(ViewGroup root, ViewGroup overlayHost) {
        FrameLayout overlay = OVERLAYS.get(root);
        ViewGroup savedHost = OVERLAY_HOSTS.get(root);
        if (overlay != null && savedHost == overlayHost
            && overlay.getParent() == overlayHost && overlay.getChildCount() > 0) {
            return (TextView) overlay.getChildAt(0);
        }

        if (overlay != null && savedHost != null && overlay.getParent() == savedHost) {
            releaseCardPositionObserver(savedHost);
            savedHost.removeView(overlay);
        }
        overlay = new FrameLayout(overlayHost.getContext());
        OVERLAYS.remove(root);
        OVERLAY_HOSTS.remove(root);
        Context context = overlayHost.getContext();
        overlay.setClipChildren(false);
        overlay.setClipToPadding(false);
        overlay.setClickable(false);
        overlay.setFocusable(false);
        // Keep the decorative layer itself neutral while exposing its clickable
        // lyrics card and language-free Full Lyrics action to accessibility services.
        overlay.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);

        // Use a FrameLayout-only host so this MATCH_PARENT overlay never participates
        // in Samsung's native list/constraint measurement or changes player bounds.
        overlayHost.addView(
            overlay,
            new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        );
        OVERLAYS.put(root, overlay);
        OVERLAY_HOSTS.put(root, overlayHost);

        TextView textView = new TextView(context);
        textView.setTextColor(Color.WHITE);
        textView.setTextSize(13.0f);
        textView.setGravity(Gravity.CENTER);
        textView.setMaxLines(4);
        textView.setMinLines(4);
        textView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        textView.setLineSpacing(dp(context, 2), 1.02f);
        textView.setPadding(dp(context, 18), dp(context, 4), dp(context, 18), dp(context, 4));
        textView.setClickable(true);
        textView.setFocusable(true);
        textView.setContentDescription("Three-line lyrics preview. Tap to open full lyrics.");
        textView.setOnClickListener(v -> openNativeLyrics());
        textView.setVisibility(View.GONE);
        textView.setShadowLayer(
            dp(context, 1),
            0.0f,
            dp(context, 1),
            Color.argb(72, 0, 0, 0)
        );

        // The real backdrop is recorded from the parent and clipped to this rounded card.
        GlassBackdropDrawable lyricGlass = new GlassBackdropDrawable(
            textView,
            overlayHost,
            overlay,
            activeGlassColor,
            Math.min(glassBlurRadiusDp, 12),
            Math.min(glassOpacityPercent, 24),
            dp(context, 26)
        );
        lyricGlass.setBorderAlpha(48);
        lyricGlass.setSheenAlpha(22);
        GLASS_BACKDROPS.put(textView, lyricGlass);
        textView.setBackground(lyricGlass);
        textView.setElevation(dp(context, 4));

        FrameLayout.LayoutParams textParams = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.TOP | Gravity.CENTER_HORIZONTAL
        );
        textParams.leftMargin = dp(context, 36);
        textParams.rightMargin = dp(context, 36);
        // CardPositionObserver assigns an absolute top margin from the measured
        // metadata/action-row gap on every attach and layout pass.
        textParams.topMargin = dp(context, 8);
        overlay.addView(textView, textParams);

        return textView;
    }

    /**
     * Styles the actual inflated Mini Player view held by the Samsung Music
     * controller (field k), not the external scene host (field j).
     */
    public static void styleMiniPlayer(Object controller) {
        if (controller == null) return;

        activeMiniPlayerController = new WeakReference<>(controller);
        final long generation = ++miniPlayerAttachGeneration;

        try {
            Object albumController = readField(controller, "m");
            if (albumController != null) {
                activeMiniPlayerAlbumController = new WeakReference<>(albumController);
            }
            Object host = readField(controller, "j");
            if (host instanceof View) {
                loadGlassSettings(((View) host).getContext());
            }
        } catch (Exception error) {
            Log.w(TAG, "styleMiniPlayer: could not read controller context", error);
        }

        // Samsung inflates the native Mini Player asynchronously. Never alter its
        // children or LayoutParams; wait only until the original container is measured.
        MAIN.postDelayed(() -> resolveMiniPlayerView(controller, generation, 0), 180L);
    }

    private static void resolveMiniPlayerView(Object controller, long generation, int attempt) {
        if (generation != miniPlayerAttachGeneration
            || activeMiniPlayerController.get() != controller) return;

        try {
            Object miniPlayerObject = readField(controller, "k");
            if (!(miniPlayerObject instanceof View)) {
                if (attempt < 4) {
                    MAIN.postDelayed(
                        () -> resolveMiniPlayerView(controller, generation, attempt + 1),
                        160L
                    );
                } else {
                    Log.w(TAG, "styleMiniPlayer: controller field k is not a View after retries");
                }
                return;
            }

            View miniPlayerView = (View) miniPlayerObject;
            if ((miniPlayerView.getWidth() <= 0 || miniPlayerView.getHeight() <= 0)
                && attempt < 4) {
                MAIN.postDelayed(
                    () -> resolveMiniPlayerView(controller, generation, attempt + 1),
                    160L
                );
                return;
            }

            activeMiniPlayerView = new WeakReference<>(miniPlayerView);
            applyMiniPlayerGlass(miniPlayerView);
        } catch (Exception error) {
            Log.e(TAG, "styleMiniPlayer: could not read Mini Player view", error);
        }
    }

    private static void scheduleMiniPlayerTintUpdate(long delayMs, long generation) {
        MAIN.postDelayed(() -> {
            if (generation != miniPlayerAttachGeneration) return;
            View miniPlayerView = activeMiniPlayerView.get();
            if (miniPlayerView != null && miniPlayerView.isAttachedToWindow()) {
                applyMiniPlayerGlass(miniPlayerView);
            }
        }, delayMs);
    }

    /** Called at the start of MiniPlayerAlbumSwitcher controller's metadata/artwork callback. */
    public static void onMiniPlayerAlbumUpdated(Object albumController) {
        if (albumController == null || activeMiniPlayerController.get() == null) return;
        activeMiniPlayerAlbumController = new WeakReference<>(albumController);

        // Glide loads asynchronously. Re-sample the displayed image after the
        // new drawable arrives, without replacing the existing glass drawable.
        long generation = miniPlayerAttachGeneration;
        scheduleMiniPlayerTintUpdate(420L, generation);
        scheduleMiniPlayerTintUpdate(860L, generation);
    }

    private static void applyMiniPlayerGlass(View miniPlayerView) {
        if (miniPlayerView == null) return;

        try {
            MiniPlayerGlassState state = MINI_PLAYER_GLASS_STATES.get(miniPlayerView);
            if (state == null) {
                state = new MiniPlayerGlassState(miniPlayerView);
                MINI_PLAYER_GLASS_STATES.put(miniPlayerView, state);
            }

            ImageView artwork = null;
            try {
                artwork = currentMiniPlayerArtwork();
            } catch (Exception error) {
                Log.w(TAG, "Could not read current album switcher image", error);
            }
            if (artwork == null || artwork.getDrawable() == null) {
                artwork = findLargestArtworkView(miniPlayerView, new long[] {0L});
            }

            int tint = artwork == null
                ? FALLBACK_GLASS_COLOR
                : sampleViewColor(artwork);
            // This method is running after Samsung's Mini Player album switcher
            // has supplied its current image. Use that exact drawable rather than
            // a possibly still-attached but hidden Full Player from the previous scene.
            if (artwork != null && artwork.getDrawable() != null) {
                LibraryThemeRefinementExtension.updateActiveArtwork(artwork.getDrawable());
            }
            float cornerRadius = dp(miniPlayerView.getContext(), miniPlayerCornerRadiusDp);
            state.cornerRadiusPx = cornerRadius;

            ViewGroup parent = miniPlayerView.getParent() instanceof ViewGroup
                ? (ViewGroup) miniPlayerView.getParent()
                : null;

            if (parent != null) {
                if (state.backdrop == null || state.parent.get() != parent) {
                    if (state.backdrop != null
                        && GLASS_BACKDROPS.get(miniPlayerView) == state.backdrop) {
                        GLASS_BACKDROPS.remove(miniPlayerView);
                    }

                    state.backdrop = new GlassBackdropDrawable(
                        miniPlayerView,
                        parent,
                        miniPlayerView,
                        tint,
                        glassBlurRadiusDp,
                        glassOpacityPercent,
                        cornerRadius
                    );
                    // A quieter edge and highlight keep the surface glass-like,
                    // not a bright bordered card.
                    state.backdrop.setBorderAlpha(58);
                    state.backdrop.setSheenAlpha(24);
                    state.parent = new WeakReference<>(parent);
                    GLASS_BACKDROPS.put(miniPlayerView, state.backdrop);
                } else {
                    state.backdrop.setTintColor(tint);
                    state.backdrop.setBlurRadiusDp(glassBlurRadiusDp);
                    state.backdrop.setOpacityPercent(glassOpacityPercent);
                    state.backdrop.setCornerRadiusPx(cornerRadius);
                }

                if (miniPlayerView.getBackground() != state.backdrop) {
                    miniPlayerView.setBackground(state.backdrop);
                }
            } else {
                // In unusual detached/fallback hosts use the same rounded tint
                // without attempting to record a backdrop.
                state.backdrop = null;
                state.parent.clear();
                GLASS_BACKDROPS.remove(miniPlayerView);
                GradientDrawable fallback =
                    createGlassBackground(tint, miniPlayerView.getContext());
                fallback.setCornerRadius(cornerRadius);
                miniPlayerView.setBackground(fallback);
            }

            // Only the outer native container is clipped. No inner button, artwork,
            // click listener, accessibility node, or native LayoutParams is changed.
            miniPlayerView.setOutlineProvider(state.glassOutlineProvider);
            miniPlayerView.setClipToOutline(true);
            miniPlayerView.invalidateOutline();
            miniPlayerView.setElevation(dp(miniPlayerView.getContext(), 3));
            miniPlayerView.invalidate();

            Log.i(TAG, "Mini Player glass refreshed; tint=#" + Integer.toHexString(tint));
        } catch (Exception error) {
            Log.e(TAG, "Mini Player glass styling failed", error);
        }
    }

    /** Restore the original native surface before Samsung detaches the Mini Player scene. */
    public static void onMiniPlayerSceneDetaching(Object controller, ViewGroup sceneContainer) {
        if (controller == null || activeMiniPlayerController.get() != controller) return;

        Runnable restore = () -> {
            if (activeMiniPlayerController.get() != controller) return;

            View miniPlayerView = activeMiniPlayerView.get();
            if (miniPlayerView == null) {
                try {
                    Object candidate = readField(controller, "k");
                    if (candidate instanceof View) miniPlayerView = (View) candidate;
                } catch (Exception error) {
                    Log.w(TAG, "Could not resolve Mini Player view during detach", error);
                }
            }

            if (miniPlayerView != null) restoreMiniPlayerGlass(miniPlayerView);

            // Invalidate queued artwork callbacks so they cannot restyle a detached view.
            miniPlayerAttachGeneration++;
            activeMiniPlayerView.clear();
            activeMiniPlayerController.clear();
            activeMiniPlayerAlbumController.clear();
            Log.i(TAG, "Mini Player native appearance restored on scene detach");
        };

        if (Looper.myLooper() == Looper.getMainLooper()) {
            restore.run();
        } else {
            MAIN.post(restore);
        }
    }

    private static void restoreMiniPlayerGlass(View miniPlayerView) {
        MiniPlayerGlassState state = MINI_PLAYER_GLASS_STATES.remove(miniPlayerView);
        if (state == null) return;

        if (state.backdrop != null
            && GLASS_BACKDROPS.get(miniPlayerView) == state.backdrop) {
            GLASS_BACKDROPS.remove(miniPlayerView);
        }

        miniPlayerView.setBackground(state.originalBackground);
        miniPlayerView.setOutlineProvider(state.originalOutlineProvider);
        miniPlayerView.setClipToOutline(state.originalClipToOutline);
        miniPlayerView.setElevation(state.originalElevation);
        miniPlayerView.invalidate();
    }

    /** Reads the exact current child of Samsung Music's MiniPlayerAlbumSwitcher. */
    private static ImageView currentMiniPlayerArtwork() throws Exception {
        Object albumController = activeMiniPlayerAlbumController.get();
        if (albumController == null) {
            Object controller = activeMiniPlayerController.get();
            if (controller == null) return null;
            albumController = readField(controller, "m");
        }
        Object albumSwitcher = readField(albumController, "a");
        Object currentView = invoke(albumSwitcher, "getCurrentView", new Class<?>[]{});
        return currentView instanceof ImageView ? (ImageView) currentView : null;
    }

    /**
     * Exposes the current Full Player / Mini Player artwork to other visual
     * surfaces. The drawable is read-only here; callers sample it immediately.
     */
    public static Drawable getCurrentArtworkDrawable() {
        // The visible Full Player is authoritative when open; otherwise use the
        // Mini Player's exact album-switcher image before searching its root.
        ViewGroup fullRoot = fullPlayerRootRef.get();
        // An attached Full Player root can remain in memory after collapse.
        // Only trust it while it is actually shown; otherwise its old album art
        // would permanently override the current Mini Player cover in the Library.
        if (fullPlayerSceneActive && fullRoot != null && fullRoot.isAttachedToWindow()
            && fullRoot.isShown() && fullRoot.getWindowVisibility() == View.VISIBLE
            && fullRoot.getAlpha() > 0.05f) {
            ImageView image = findLargestArtworkView(fullRoot, new long[] {0L});
            if (image != null && image.getDrawable() != null) return image.getDrawable();
        }

        try {
            ImageView miniArtwork = currentMiniPlayerArtwork();
            if (miniArtwork != null && miniArtwork.getDrawable() != null) {
                return miniArtwork.getDrawable();
            }
        } catch (Exception error) {
            Log.w(TAG, "Could not read exact Mini Player album artwork", error);
        }

        View miniRoot = activeMiniPlayerView.get();
        if (miniRoot != null) {
            ImageView image = findLargestArtworkView(miniRoot, new long[] {0L});
            if (image != null && image.getDrawable() != null) return image.getDrawable();
        }
        return null;
    }

    private static void scheduleGlassTintUpdate(ViewGroup root, long delayMs) {
        if (root == null) {
            return;
        }
        root.postDelayed(() -> updateGlassTint(root), delayMs);
    }

    private static void updateGlassTint(ViewGroup root) {
        if (root == null || root != activeRoot) {
            return;
        }

        ImageView artwork = findLargestArtworkView(root, new long[] { 0L });
        int sampledColor = artwork == null ? FALLBACK_GLASS_COLOR : sampleViewColor(artwork);
        activeGlassColor = sampledColor;
        TextView textView = activeText;
        if (textView != null) {
            GlassBackdropDrawable backdrop = GLASS_BACKDROPS.get(textView);
            if (backdrop != null) {
                backdrop.setTintColor(sampledColor);
            } else {
                textView.setBackground(createGlassBackground(sampledColor, root.getContext()));
            }
        }

        Log.i(TAG, "glass tint updated; source="
            + (artwork == null ? "fallback" : artwork.getClass().getName())
            + ", color=#" + Integer.toHexString(sampledColor));
    }

    private static ImageView findLargestArtworkView(View view, long[] largestArea) {
        ImageView best = null;
        if (view instanceof ImageView) {
            ImageView image = (ImageView) view;
            long area = (long) image.getWidth() * (long) image.getHeight();
            if (image.getVisibility() == View.VISIBLE
                && image.getDrawable() != null
                && image.getWidth() >= dp(image.getContext(), 32)
                && image.getHeight() >= dp(image.getContext(), 32)
                && area > largestArea[0]) {
                largestArea[0] = area;
                best = image;
            }
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                ImageView childBest = findLargestArtworkView(group.getChildAt(i), largestArea);
                if (childBest != null) {
                    best = childBest;
                }
            }
        }
        return best;
    }

    /**
     * Samples the largest visible artwork/background ImageView. This is done only
     * on attach and track changes, not on every lyric tick.
     */
    private static int sampleViewColor(ImageView imageView) {
        int sampleSize = 32;
        Bitmap sample = null;
        try {
            sample = Bitmap.createBitmap(sampleSize, sampleSize, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(sample);
            Drawable artwork = imageView.getDrawable();
            if (artwork == null) {
                return FALLBACK_GLASS_COLOR;
            }

            // Sample the artwork drawable itself, not ImageView.draw(). Drawing the
            // whole ImageView also includes its background, padding and overlays,
            // which can swamp the album-art colours with the old dark card colour.
            android.graphics.Rect oldBounds = new android.graphics.Rect(artwork.getBounds());
            artwork.setBounds(0, 0, sampleSize, sampleSize);
            artwork.draw(canvas);
            artwork.setBounds(oldBounds);

            long red = 0L;
            long green = 0L;
            long blue = 0L;
            long count = 0L;
            int[] pixels = new int[sampleSize * sampleSize];
            sample.getPixels(pixels, 0, sampleSize, 0, 0, sampleSize, sampleSize);
            for (int pixel : pixels) {
                if (Color.alpha(pixel) < 48) {
                    continue;
                }
                red += Color.red(pixel);
                green += Color.green(pixel);
                blue += Color.blue(pixel);
                count++;
            }

            if (count == 0L) {
                return FALLBACK_GLASS_COLOR;
            }

            int average = Color.rgb(
                (int) (red / count),
                (int) (green / count),
                (int) (blue / count)
            );
            float[] hsv = new float[3];
            Color.colorToHSV(average, hsv);
            // Preserve the artwork's hue while keeping the glass muted and readable.
            hsv[1] = Math.max(0.16f, Math.min(0.48f, hsv[1] * 1.18f));
            hsv[2] = Math.max(0.18f, Math.min(0.48f, hsv[2] * 0.78f));
            return Color.HSVToColor(hsv);
        } catch (RuntimeException error) {
            Log.w(TAG, "Could not sample artwork color; using fallback", error);
            return FALLBACK_GLASS_COLOR;
        } finally {
            if (sample != null && !sample.isRecycled()) {
                sample.recycle();
            }
        }
    }

    private static GradientDrawable createGlassBackground(int baseColor, Context context) {
        int highlight = blendColor(baseColor, Color.WHITE, 0.22f);
        int shadow = blendColor(baseColor, Color.BLACK, 0.16f);
        GradientDrawable background = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[] {
                withAlpha(highlight, 76),
                withAlpha(baseColor, 58),
                withAlpha(shadow, 72)
            }
        );
        background.setCornerRadius(dp(context, 22));
        background.setStroke(
            dp(context, 1),
            Color.argb(108, 255, 255, 255)
        );
        return background;
    }

    private static int blendColor(int from, int to, float amount) {
        float t = Math.max(0.0f, Math.min(1.0f, amount));
        int red = Math.round(Color.red(from) * (1.0f - t) + Color.red(to) * t);
        int green = Math.round(Color.green(from) * (1.0f - t) + Color.green(to) * t);
        int blue = Math.round(Color.blue(from) * (1.0f - t) + Color.blue(to) * t);
        return Color.rgb(red, green, blue);
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(
            alpha,
            Color.red(color),
            Color.green(color),
            Color.blue(color)
        );
    }

    /**
     * Removes only our extension-owned overlay when the Full Player scene exits.
     * The independent lyrics Dialog is dismissed before the player host is removed.
     */
    public static void detach(ViewGroup root) {
        if (root == null) return;
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(() -> detach(root));
            return;
        }

        if (fullPlayerRootRef.get() == root) {
            dismissLyricsPanel();
        }

        // The native Samsung LyricsView is never reparented or modified by this extension.
        // Detach only the extension-owned card and its listeners.
        TextView oldText = activeRoot == root ? activeText : null;
        if (oldText != null) {
            hideText(oldText);
            GLASS_BACKDROPS.remove(oldText);
        }
        removeOverlay(root);
        if (activeRoot == root) {
            activeRoot = null;
            activeText = null;
            MAIN.removeCallbacks(TICKER);
            tickerScheduled = false;
        }
    }

    private static void removeOverlay(ViewGroup root) {
        FrameLayout overlay = OVERLAYS.remove(root);
        ViewGroup host = OVERLAY_HOSTS.remove(root);
        if (host != null) releaseCardPositionObserver(host);
        if (host == null && overlay != null && overlay.getParent() instanceof ViewGroup) {
            host = (ViewGroup) overlay.getParent();
            releaseCardPositionObserver(host);
        }
        if (overlay != null && host != null && overlay.getParent() == host) {
            try {
                host.removeView(overlay);
            } catch (RuntimeException ignored) {
                // Detachment is best-effort; the player must remain unaffected.
            }
        }
    }

    private static void renderCurrentLine() {
        TextView textView = activeText;
        Object model = lyricsModel;
        if (textView == null) return;

        if (isNativeLyricsVisible() || lyricsPanelOpen) {
            hideText(textView);
            return;
        }
        if (model == null) {
            logNoLyricsStateOnce(textView, null, "lyricsModel=null");
            hideText(textView);
            return;
        }

        try {
            Object syncedFlag = invoke(model, "I", new Class<?>[]{});
            if (syncedFlag instanceof Boolean && !((Boolean) syncedFlag)) {
                renderPlainLyrics(model, textView);
                return;
            }

            long positionMs = readPlayerPositionMs();
            Object fullPlayer = activeFullPlayerController.get();
            if (fullPlayer == null) {
                hideText(textView);
                return;
            }
            Object lyricsController = readField(fullPlayer, "s");
            Object positionHelper = readField(lyricsController, "p");
            Object timingModel = readField(positionHelper, "b");
            int lineIndex = ((Number) invoke(
                timingModel, "u0", new Class<?>[]{long.class}, positionMs
            )).intValue();
            if (lineIndex < 0) {
                renderPlainLyrics(model, textView);
                return;
            }

            Object line = invoke(model, "t0", new Class<?>[]{int.class}, lineIndex);
            if (line == null) {
                renderPlainLyrics(model, textView);
                return;
            }

            String lyric = line.toString().trim();
            if (lyric.isEmpty()) {
                renderPlainLyrics(model, textView);
                return;
            }
            showCardText(textView, lyric, lineIndex);
        } catch (Exception error) {
            try {
                renderPlainLyrics(model, textView);
            } catch (Exception fallbackError) {
                Throwable cause = error instanceof InvocationTargetException
                    && ((InvocationTargetException) error).getCause() != null
                    ? ((InvocationTargetException) error).getCause()
                    : error;
                String signature = cause.getClass().getName() + ":" + cause.getMessage();
                if (!signature.equals(lastRenderFailureSignature)) {
                    lastRenderFailureSignature = signature;
                    Log.e(TAG, "renderCurrentLine failed; model="
                        + model.getClass().getName() + ", error=" + signature, cause);
                    Log.e(TAG, "Plain-lyrics fallback also failed", fallbackError);
                }
                hideText(textView);
            }
        }
    }

    private static void renderPlainLyrics(Object model, TextView textView) throws Exception {
        int count = ((Number) invoke(model, "getCount", new Class<?>[]{})).intValue();
        StringBuilder lines = new StringBuilder();
        int appended = 0;
        for (int i = 0; i < count && appended < 3; i++) {
            Object line = invoke(model, "t0", new Class<?>[]{int.class}, i);
            if (line == null) continue;
            String value = line.toString().trim();
            if (value.isEmpty()) continue;
            if (lines.length() > 0) lines.append('\n');
            lines.append(value);
            appended++;
        }
        if (lines.length() == 0) {
            logNoLyricsStateOnce(textView, model, "model contains no printable lyric rows");
            hideText(textView);
            return;
        }
        showCardText(textView, lines.toString(), -1);
    }

    private static void logNoLyricsStateOnce(
        TextView textView, Object model, String reason
    ) {
        String modelDescription = model == null
            ? "null"
            : model.getClass().getName() + "@"
                + Integer.toHexString(System.identityHashCode(model));
        String signature = currentTrackId + "|" + reason + "|" + modelDescription;
        if (signature.equals(lastNoLyricsDiagnosticSignature)) return;
        lastNoLyricsDiagnosticSignature = signature;

        ViewGroup root = activeRoot;
        FrameLayout overlay = root == null ? null : OVERLAYS.get(root);
        String overlayState = overlay == null
            ? "missing"
            : "visible=" + overlay.getVisibility()
                + ",size=" + overlay.getWidth() + "x" + overlay.getHeight()
                + ",clickable=" + overlay.isClickable()
                + ",focusable=" + overlay.isFocusable()
                + ",background=" + (overlay.getBackground() == null
                    ? "null" : overlay.getBackground().getClass().getName());
        String cardState = textView == null
            ? "missing"
            : "visibility=" + textView.getVisibility()
                + ",clickable=" + textView.isClickable()
                + ",focusable=" + textView.isFocusable()
                + ",size=" + textView.getWidth() + "x" + textView.getHeight();
        Log.w(TAG, "no-lyrics-state track=" + currentTrackId
            + ", reason=" + reason
            + ", model=" + modelDescription
            + ", root=" + (root == null ? "missing"
                : "attached=" + root.isAttachedToWindow()
                    + ",visibility=" + root.getVisibility()
                    + ",size=" + root.getWidth() + "x" + root.getHeight())
            + ", overlay={" + overlayState + "}"
            + ", card={" + cardState + "}");
    }

    private static String stripLeadingLrcTimestamps(String text) {
        if (text == null || text.isEmpty()) return "";
        return java.util.regex.Pattern.compile(
            "(?m)^\\s*(?:\\[\\d{1,2}:\\d{2}(?:\\.\\d{1,3})?\\]\\s*)+"
        ).matcher(text).replaceAll("");
    }

    private static void showCardText(TextView textView, String lyric, int lineIndex) {
        latestCardLyric = stripLeadingLrcTimestamps(lyric);
        latestCardLineIndex = lineIndex;
        CharSequence formatted = buildLyricsCardText(latestCardLyric, latestCardLineIndex);
        if (!android.text.TextUtils.equals(formatted, textView.getText())) {
            textView.setText(formatted);
        }

        TextView external = externalLyricsTargetForActiveRoot();
        CharSequence replacementFormatted =
            buildReplacementLyricsText(latestCardLyric, latestCardLineIndex);
        if (external != null && external != textView) {
            if (!android.text.TextUtils.equals(replacementFormatted, external.getText())) {
                external.setText(replacementFormatted);
            }
            if (external.getVisibility() != View.VISIBLE) {
                external.setVisibility(View.VISIBLE);
            }
            if (textView.getVisibility() != View.GONE) {
                textView.setVisibility(View.GONE);
            }
        }

        if (lineIndex != lastRenderedLineIndex) {
            Log.i(TAG, "Rendered Aurora lyric capsule; index=" + lineIndex
                + ", chars=" + latestCardLyric.length()
                + ", lines=" + (lineIndex >= 0 ? "3" : "plain"));
            lastRenderedLineIndex = lineIndex;
        }
        lastRenderFailureSignature = null;
        if (external == null || external == textView) {
            if (textView.getVisibility() != View.VISIBLE) {
                textView.setVisibility(View.VISIBLE);
            }
        } else if (textView.getVisibility() != View.GONE) {
            textView.setVisibility(View.GONE);
        }
    }

    /**
     * The card always shows the previous, active and next synced lines.
     * Selection still comes from Samsung's timing model; the active line is
     * highlighted exactly as before without changing the ticker or seek path.
     */
    private static CharSequence buildLyricsCardText(String currentLyric, int lineIndex) {
        return buildLyricsText(currentLyric, lineIndex, true, false);
    }

    /** Three-line synchronized capsule for the Full Player replacement. */
    private static CharSequence buildReplacementLyricsText(String currentLyric, int lineIndex) {
        return buildLyricsText(currentLyric, lineIndex, false, true);
    }

    private static CharSequence buildLyricsText(
        String currentLyric, int lineIndex, boolean includeHeading, boolean includeMusicNote
    ) {
        SpannableStringBuilder result = new SpannableStringBuilder();
        if (includeHeading) {
            String heading = "LYRICS\n";
            result.append(heading);
            result.setSpan(new RelativeSizeSpan(0.64f), 0, heading.length() - 1,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            result.setSpan(new ForegroundColorSpan(Color.argb(188, 238, 242, 250)),
                0, heading.length() - 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            result.setSpan(new StyleSpan(Typeface.BOLD), 0, heading.length() - 1,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        CharSequence body = currentLyric == null ? "" : currentLyric.trim();
        Object model = lyricsModel;
        if (lineIndex >= 0 && model != null) {
            try {
                int count = ((Number) invoke(model, "getCount", new Class<?>[]{})).intValue();
                int start = Math.max(0, Math.min(lineIndex - 1, count - 3));
                start = Math.max(0, start);
                int end = Math.min(count - 1, start + 2);
                SpannableStringBuilder threeLines = new SpannableStringBuilder();
                for (int i = start; i <= end; i++) {
                    Object line = invoke(model, "t0", new Class<?>[]{int.class}, i);
                    if (line == null) continue;
                    String value = line.toString().trim();
                    if (value.isEmpty()) continue;
                    if (threeLines.length() > 0) threeLines.append('\n');
                    if (i == lineIndex && includeMusicNote) {
                        int noteStart = threeLines.length();
                        threeLines.append("♪ ");
                        threeLines.setSpan(new ForegroundColorSpan(Color.WHITE),
                            noteStart, threeLines.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    }
                    int spanStart = threeLines.length();
                    threeLines.append(value);
                    int spanEnd = threeLines.length();
                    threeLines.setSpan(new ForegroundColorSpan(i == lineIndex
                            ? Color.WHITE : Color.argb(112, 224, 230, 242)),
                        spanStart, spanEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    if (i == lineIndex) {
                        threeLines.setSpan(new StyleSpan(Typeface.BOLD),
                            spanStart, spanEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    }
                }
                if (threeLines.length() > 0) body = threeLines;
            } catch (Exception error) {
                Log.w(TAG, "Could not build neighbouring lyric lines; showing current line", error);
            }
        }

        if (body.length() == 0) body = currentLyric == null ? "" : currentLyric;
        int bodyStart = result.length();
        result.append(body);
        if (result.length() > bodyStart && !(body instanceof Spanned)) {
            result.setSpan(new ForegroundColorSpan(Color.WHITE), bodyStart, result.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if (result.length() > 0) {
            result.setSpan(new AlignmentSpan.Standard(Layout.Alignment.ALIGN_CENTER),
                0, result.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return result;
    }

    private static boolean isNativeLyricsVisible() {
        Object controller = activeFullPlayerController.get();
        if (controller == null) return false;
        try {
            Object lyricsController = readField(controller, "s");
            Object nativeView = readField(lyricsController, "g");
            if (!(nativeView instanceof View)) return false;
            View view = (View) nativeView;
            // Samsung controls the native view's own visibility. The independent panel
            // reads the model and player position directly and does not depend on this flag.
            return view.getVisibility() == View.VISIBLE
                && view.isShown()
                && view.getAlpha() > 0.02f;
        } catch (Exception ignored) {
            return false;
        }
    }

    /**
     * Refresh the Full Lyrics backdrop only when the active track artwork changes.
     * AuroraMeshDrawable copies and blurs the cover, so the live Samsung Drawable
     * is never resized or reparented by this screen.
     */
    private static void refreshLyricsPanelArtwork() {
        AuroraMeshDrawable background = lyricsPanelAurora;
        if (background == null || !lyricsPanelOpen) return;

        Runnable update = () -> {
            if (background != lyricsPanelAurora || !lyricsPanelOpen) return;
            Drawable artwork = getCurrentArtworkDrawable();
            if (artwork != null) {
                background.setArtwork(artwork);
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            update.run();
        } else {
            MAIN.post(update);
        }
    }

    /** Opens the independent lyrics screen; Samsung's original LyricsView is never reparented. */
    private static void openNativeLyrics() {
        Dialog existing = lyricsDialog;
        if (existing != null && existing.isShowing()) return;

        Object model = lyricsModel;
        if (model == null) {
            logNoLyricsStateOnce(activeText, null, "full-lyrics-open-request");
            hideText(activeText);
            return;
        }
        try {
            int lyricCount = ((Number) invoke(
                model, "getCount", new Class<?>[]{}
            )).intValue();
            if (lyricCount <= 0) {
                logNoLyricsStateOnce(activeText, model, "full-lyrics-open-request-empty-model");
                hideText(activeText);
                return;
            }
        } catch (Exception error) {
            Log.w(TAG, "Cannot open full lyrics: model count is unavailable", error);
            hideText(activeText);
            return;
        }

        Object fullPlayer = activeFullPlayerController.get();
        ViewGroup root = fullPlayerRootRef.get();
        if (fullPlayer == null || root == null) {
            Log.w(TAG, "Cannot open lyrics panel: Full Player controller/root unavailable");
            return;
        }

        Activity activity = findActivity(root.getContext());
        if (activity == null || activity.isFinishing()) {
            Log.w(TAG, "Cannot open lyrics panel: Activity unavailable or finishing");
            return;
        }

        try {
            Object lyricsController = readField(fullPlayer, "s");
            Object candidate = readField(lyricsController, "g");
            if (candidate instanceof View) {
                lyricsPanelNativeView = (View) candidate;
                lyricsPanelNativeOriginalVisibility = lyricsPanelNativeView.getVisibility();
                // Keep the Samsung RecyclerView attached for its original row-click fallback.
                // No parent, LayoutParams, header, or click listener is modified.
                lyricsPanelNativeView.setVisibility(View.VISIBLE);
                enableNativeSyncedLyrics(lyricsPanelNativeView);
                try {
                    invoke(lyricsController, "f", new Class<?>[] { long.class }, 0L);
                } catch (Exception syncError) {
                    Log.w(TAG, "Samsung internal lyrics ticker could not be restarted; independent ticker remains active",
                        syncError);
                }
            }
        } catch (Exception error) {
            Log.e(TAG, "Could not prepare Samsung native LyricsView for seek fallback", error);
        }

        lyricsPanelOpen = true;
        hideText(activeText);
        MAIN.removeCallbacks(TICKER);
        tickerScheduled = false;

        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        AuroraMeshDrawable lyricsBackground = new AuroraMeshDrawable();
        Drawable activeArtwork = getCurrentArtworkDrawable();
        if (activeArtwork != null) {
            lyricsBackground.setArtwork(activeArtwork);
        }
        lyricsPanelAurora = lyricsBackground;
        panel.setBackground(lyricsBackground);
        panel.setPadding(dp(activity, 16), dp(activity, 8), dp(activity, 16), dp(activity, 12));
        panel.setOnApplyWindowInsetsListener((view, insets) -> {
            android.graphics.Insets systemBars = insets.getInsets(
                WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars()
            );
            // Edge-to-edge is intentional for the artwork glow; only the content
            // is inset so the header never enters the status bar and the final
            // lyric row remains above the gesture/navigation area.
            view.setPadding(
                dp(activity, 16),
                systemBars.top + dp(activity, 8),
                dp(activity, 16),
                systemBars.bottom + dp(activity, 12)
            );
            return insets;
        });

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView back = new TextView(activity);
        back.setText("‹");
        back.setTextSize(34);
        back.setTextColor(Color.WHITE);
        back.setGravity(Gravity.CENTER);
        back.setMinWidth(dp(activity, 48));
        back.setOnClickListener(v -> dismissLyricsPanel());

        TextView heading = new TextView(activity);
        heading.setText("Lyrics");
        heading.setTextSize(19);
        heading.setTextColor(Color.WHITE);
        heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        heading.setGravity(Gravity.CENTER_VERTICAL);

        header.addView(back, new LinearLayout.LayoutParams(dp(activity, 52), dp(activity, 54)));
        header.addView(heading, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.MATCH_PARENT, 1f
        ));

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setGravity(Gravity.CENTER_HORIZONTAL);
        scroll.addView(rows, new ScrollView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        scroll.setOnTouchListener((view, event) -> {
            int action = event.getActionMasked();
            long now = SystemClock.uptimeMillis();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                manualLyricsScrollUntilUptimeMs = now + 2600L;
                cancelLyricsAutoScroll();
            } else if (action == MotionEvent.ACTION_UP
                || action == MotionEvent.ACTION_CANCEL) {
                manualLyricsScrollUntilUptimeMs = now + 1800L;
            }
            return false;
        });

        panel.addView(header, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 58)
        ));
        panel.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ));

        Dialog dialog = new Dialog(activity, android.R.style.Theme_Material_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(panel);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setOnCancelListener(ignored ->
            Log.i(TAG, "lyrics-dialog cancel requested by user/system"));
        dialog.setOnDismissListener(ignored -> {
            Log.i(TAG, "lyrics-dialog onDismiss callback");
            onLyricsPanelDismissed();
        });

        lyricsDialog = dialog;
        lyricsPanelScrollView = scroll;
        lyricsPanelRowsContainer = rows;
        lyricsPanelModel = null;
        activeLyricsPanelIndex = Integer.MIN_VALUE;
        manualLyricsScrollUntilUptimeMs = 0L;

        try {
            dialog.show();
            Window window = dialog.getWindow();
            Log.i(TAG, "lyrics-dialog shown=" + dialog.isShowing()
                + ", window=" + (window != null)
                + ", activityFinishing=" + activity.isFinishing()
                + ", rootAttached=" + root.isAttachedToWindow());
            if (window != null) {
                window.setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT
                );
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                window.setDecorFitsSystemWindows(false);
                window.setStatusBarColor(Color.TRANSPARENT);
                window.setNavigationBarColor(Color.TRANSPARENT);
                window.setStatusBarContrastEnforced(false);
                window.setNavigationBarContrastEnforced(false);
                // Keep system icons white while allowing the album-derived glow
                // to continue beneath the transparent status/navigation bars.
                window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                );
                panel.requestApplyInsets();
            }

            rebuildLyricsPanelRows();
            if (window != null) {
                View decor = window.getDecorView();
                Log.i(TAG, "lyrics-dialog window-state decor="
                    + decor.getWidth() + "x" + decor.getHeight()
                    + ", decorVisibility=" + decor.getVisibility()
                    + ", decorBackground=" + (decor.getBackground() == null
                        ? "null" : decor.getBackground().getClass().getName())
                    + ", panelBackground=" + (panel.getBackground() == null
                        ? "null" : panel.getBackground().getClass().getName()));
            }
            MAIN.removeCallbacks(LYRICS_PANEL_TICKER);
            MAIN.post(LYRICS_PANEL_TICKER);
            Log.i(TAG, "Opened independent lyrics Dialog; Samsung LyricsView parent/LayoutParams untouched");
        } catch (Throwable error) {
            Log.e(TAG, "Could not display independent lyrics panel", error);
            dismissLyricsPanel();
        }
    }

    private static final Runnable LYRICS_PANEL_TICKER = new Runnable() {
        @Override
        public void run() {
            Dialog dialog = lyricsDialog;
            if (!lyricsPanelOpen || dialog == null || !dialog.isShowing()) return;
            updateLyricsPanel();
            MAIN.postDelayed(this, 100L);
        }
    };

    private static void rebuildLyricsPanelRows() {
        LinearLayout rows = lyricsPanelRowsContainer;
        if (rows == null) return;

        cancelLyricsAutoScroll();
        rows.removeAllViews();
        LYRICS_PANEL_ROWS.clear();
        LYRICS_PANEL_MODEL_INDICES.clear();
        activeLyricsPanelIndex = Integer.MIN_VALUE;

        Object model = lyricsModel;
        lyricsPanelModel = model;
        Context context = rows.getContext();
        if (model == null) {
            addLyricsPanelPlaceholder(rows, context, "No lyrics available");
            return;
        }

        try {
            int count = ((Number) invoke(model, "getCount", new Class<?>[]{})).intValue();
            int added = 0;
            for (int i = 0; i < count; i++) {
                Object line = invoke(model, "t0", new Class<?>[] { int.class }, i);
                if (line == null) continue;
                String value = line.toString().trim();
                if (value.isEmpty()) continue;

                TextView row = new TextView(context);
                row.setText(value);
                row.setTextSize(21);
                row.setTextColor(Color.rgb(222, 222, 230));
                row.setGravity(Gravity.CENTER);
                row.setPadding(dp(context, 18), dp(context, 17), dp(context, 18), dp(context, 17));
                row.setMinHeight(dp(context, 58));
                row.setIncludeFontPadding(true);
                row.setClickable(true);
                row.setFocusable(true);
                final int modelIndex = i;
                row.setOnClickListener(v -> seekLyricsPanelLine(modelIndex));
                rows.addView(row, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ));
                LYRICS_PANEL_ROWS.add(row);
                LYRICS_PANEL_MODEL_INDICES.add(i);
                added++;
            }
            if (added == 0) addLyricsPanelPlaceholder(rows, context, "No lyrics available");
        } catch (Exception error) {
            Log.e(TAG, "Could not build lyrics panel rows", error);
            addLyricsPanelPlaceholder(rows, context, "Could not read lyrics");
        }
    }

    private static void addLyricsPanelPlaceholder(
        LinearLayout rows, Context context, String value
    ) {
        TextView placeholder = new TextView(context);
        placeholder.setText(value);
        placeholder.setTextSize(18);
        placeholder.setTextColor(Color.LTGRAY);
        placeholder.setGravity(Gravity.CENTER);
        placeholder.setPadding(dp(context, 20), dp(context, 28), dp(context, 20), dp(context, 28));
        rows.addView(placeholder, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
    }

    private static void updateLyricsPanel() {
        if (!lyricsPanelOpen || lyricsDialog == null || !lyricsDialog.isShowing()) return;

        Object model = lyricsModel;
        if (model == null) {
            if (lyricsPanelModel != null) rebuildLyricsPanelRows();
            return;
        }
        if (model != lyricsPanelModel) rebuildLyricsPanelRows();

        Object fullPlayer = activeFullPlayerController.get();
        if (fullPlayer == null || LYRICS_PANEL_ROWS.isEmpty()) return;

        try {
            Object syncedFlag = invoke(model, "I", new Class<?>[]{});
            if (syncedFlag instanceof Boolean && !((Boolean) syncedFlag)) {
                setActiveLyricsPanelRow(-1, -1);
                return;
            }

            long positionMs = readPlayerPositionMs();
            Object lyricsController = readField(fullPlayer, "s");
            Object positionHelper = readField(lyricsController, "p");
            Object timingModel = readField(positionHelper, "b");
            int activeModelIndex = ((Number) invoke(
                timingModel, "u0", new Class<?>[] { long.class }, positionMs
            )).intValue();

            int rowIndex = -1;
            for (int i = 0; i < LYRICS_PANEL_MODEL_INDICES.size(); i++) {
                if (LYRICS_PANEL_MODEL_INDICES.get(i) == activeModelIndex) {
                    rowIndex = i;
                    break;
                }
            }
            setActiveLyricsPanelRow(activeModelIndex, rowIndex);
        } catch (Exception error) {
            Log.e(TAG, "Lyrics panel position/highlight update failed", error);
        }
    }

    private static void setActiveLyricsPanelRow(int modelIndex, int rowIndex) {
        if (modelIndex == activeLyricsPanelIndex) return;

        for (TextView row : LYRICS_PANEL_ROWS) {
            row.setTextColor(Color.rgb(222, 222, 230));
            row.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);
            row.setScaleX(1f);
            row.setScaleY(1f);
        }

        activeLyricsPanelIndex = modelIndex;
        if (rowIndex < 0 || rowIndex >= LYRICS_PANEL_ROWS.size()) return;

        TextView active = LYRICS_PANEL_ROWS.get(rowIndex);
        active.setTextColor(Color.rgb(104, 166, 255));
        active.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        active.setScaleX(1.02f);
        active.setScaleY(1.02f);

        ScrollView scroll = lyricsPanelScrollView;
        if (scroll != null && SystemClock.uptimeMillis() >= manualLyricsScrollUntilUptimeMs) {
            final int requestedIndex = modelIndex;
            scroll.post(() -> {
                if (!lyricsPanelOpen || scroll != lyricsPanelScrollView
                    || activeLyricsPanelIndex != requestedIndex) return;
                int target = active.getTop()
                    - Math.max(0, (scroll.getHeight() - active.getHeight()) / 2);
                animateLyricsPanelScrollTo(scroll, target);
            });
        }
    }

    private static void cancelLyricsAutoScroll() {
        lyricsAutoScrollGeneration++;
        ValueAnimator previous = lyricsAutoScrollAnimator;
        lyricsAutoScrollAnimator = null;
        if (previous != null) previous.cancel();
    }

    private static void animateLyricsPanelScrollTo(ScrollView scroll, int requestedTargetY) {
        if (scroll == null || !lyricsPanelOpen
            || scroll != lyricsPanelScrollView || scroll.getChildCount() == 0) return;

        View content = scroll.getChildAt(0);
        int maxScrollY = Math.max(0, content.getHeight() - scroll.getHeight());
        int targetY = Math.max(0, Math.min(maxScrollY, requestedTargetY));
        int startY = scroll.getScrollY();
        int distancePx = Math.abs(targetY - startY);
        if (distancePx <= dp(scroll.getContext(), 5)) return;

        cancelLyricsAutoScroll();
        final long generation = lyricsAutoScrollGeneration;
        float density = Math.max(0.5f,
            scroll.getResources().getDisplayMetrics().density);
        int distanceDp = Math.round(distancePx / density);
        long durationMs = Math.max(180L,
            Math.min(420L, 160L + Math.round(distanceDp * 1.35f)));

        ValueAnimator animator = ValueAnimator.ofInt(startY, targetY);
        animator.setDuration(durationMs);
        animator.setInterpolator(new DecelerateInterpolator(1.5f));
        animator.addUpdateListener(value -> {
            if (generation != lyricsAutoScrollGeneration
                || !lyricsPanelOpen || scroll != lyricsPanelScrollView) return;
            scroll.scrollTo(0, (Integer) value.getAnimatedValue());
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (lyricsAutoScrollAnimator == animator) {
                    lyricsAutoScrollAnimator = null;
                }
            }
        });
        lyricsAutoScrollAnimator = animator;
        animator.start();
        Log.d(TAG, "lyrics-auto-scroll from=" + startY
            + ",to=" + targetY + ",distanceDp=" + distanceDp
            + ",durationMs=" + durationMs);
    }

    private static void seekLyricsPanelLine(int modelIndex) {
        Object model = lyricsModel;
        if (model == null) return;

        try {
            Object line = invoke(model, "t0", new Class<?>[] { int.class }, modelIndex);
            if (line == null) return;
            long targetMs = ((Number) invoke(line, "j", new Class<?>[]{})).longValue();
            if (targetMs < 0L) targetMs = 0L;

            if (tryPlayerSourceSeek(targetMs)) {
                manualLyricsScrollUntilUptimeMs = 0L;
                Log.i(TAG, "Lyrics row seek dispatched through Samsung player source; line="
                    + modelIndex + ", targetMs=" + targetMs);
                return;
            }

            if (tryNativeLyricsRecyclerClick(modelIndex)) {
                manualLyricsScrollUntilUptimeMs = 0L;
                Log.i(TAG, "Lyrics row seek delegated to Samsung's original RecyclerView click; line="
                    + modelIndex);
                return;
            }

            Log.e(TAG, "Lyrics row seek unavailable: source seek and native row click both failed; line="
                + modelIndex);
        } catch (Exception error) {
            Log.e(TAG, "Could not seek to lyric line " + modelIndex, error);
        }
    }

    /** Sends a custom Full Player seek through Samsung's underlying player source API. */
    public static boolean seekFromCustomPlayer(long targetMs) {
        return tryPlayerSourceSeek(Math.max(0L, targetMs));
    }

    /**
     * Uses Samsung Music 16.2.46.0's exact FullPlayer transport controller:
     * FullPlayer.k.g is com.google.android.material.chip.f and seek(long)
     * delegates to player.source.v.h(int). This is the same entry point Samsung
     * uses for transport-level seeking; it does not touch the hidden native SeekBar.
     */
    private static boolean tryPlayerSourceSeek(long targetMs) {
        long bounded = Math.max(0L, Math.min(Integer.MAX_VALUE, targetMs));
        Object controller = activeFullPlayerController.get();
        if (controller != null) {
            try {
                Object transport = readField(controller, "g");
                Method seek = findMethod(transport.getClass(), "seek",
                    new Class<?>[] { long.class });
                seek.invoke(transport, bounded);
                Log.i(TAG, "Samsung FullPlayer transport seek(long) dispatched; targetMs="
                    + bounded + ", transport=" + transport.getClass().getName());
                return true;
            } catch (NoSuchFieldException | NoSuchMethodException unavailable) {
                Log.w(TAG, "FullPlayer transport seek(long) unavailable; trying native source.h(int)",
                    unavailable);
            } catch (Throwable error) {
                Log.e(TAG, "FullPlayer transport seek(long) failed; trying native source.h(int)",
                    error);
            }
        }

        // Exact fallback from chip.f.seek(long): service-v3.a.b -> player/x.a
        // -> player/k.b -> player/source/v.h(int).
        try {
            // The singleton accessor is field a on service.v3.a. Its player.x
            // instance is field b; player.x.a is player.k; player.k.b is source.v.
            Object service = readStaticField(
                "com.samsung.android.app.musiclibrary.core.service.v3.a", "a"
            );
            Object playerRepository = readField(service, "b");
            Object player = readField(playerRepository, "a");
            Object source = readField(player, "b");
            Method seek = findMethod(source.getClass(), "h", new Class<?>[] { int.class });
            seek.invoke(source, (int) bounded);
            Log.i(TAG, "Samsung player source.v.h(int) dispatched; targetMs=" + bounded);
            return true;
        } catch (Throwable error) {
            Log.e(TAG, "Samsung FullPlayer transport/source seek unavailable; targetMs="
                + bounded, error);
            return false;
        }
    }

    private static boolean invokeSeekIfPresent(Object target, String name, long targetMs) {
        try {
            Method method = findMethod(target.getClass(), name, new Class<?>[] { long.class });
            Object result = method.invoke(target, targetMs);
            return !(result instanceof Boolean) || (Boolean) result;
        } catch (NoSuchMethodException ignored) {
        } catch (Exception error) {
            Log.w(TAG, "Seek method " + target.getClass().getName() + "." + name + "(long) failed",
                error);
            return false;
        }

        if (targetMs <= Integer.MAX_VALUE) {
            try {
                Method method = findMethod(target.getClass(), name, new Class<?>[] { int.class });
                Object result = method.invoke(target, (int) targetMs);
                return !(result instanceof Boolean) || (Boolean) result;
            } catch (NoSuchMethodException ignored) {
            } catch (Exception error) {
                Log.w(TAG, "Seek method " + target.getClass().getName() + "." + name + "(int) failed",
                    error);
            }
        }
        return false;
    }

    private static boolean tryNativeLyricsRecyclerClick(int modelIndex) {
        View nativeView = lyricsPanelNativeView;
        Object model = lyricsModel;
        if (nativeView == null || model == null) return false;

        try {
            Object recycler = invoke(nativeView, "getRecyclerView", new Class<?>[]{});
            if (!(recycler instanceof View)) return false;
            Object adapter = invoke(recycler, "getAdapter", new Class<?>[]{});
            if (adapter == null) return false;

            int adapterCount = ((Number) invoke(adapter, "getItemCount", new Class<?>[]{})).intValue();
            int modelCount = ((Number) invoke(model, "getCount", new Class<?>[]{})).intValue();
            int adapterOffset = Math.max(0, adapterCount - modelCount);
            int offsetPosition = modelIndex + adapterOffset;
            if (offsetPosition < 0 || offsetPosition >= adapterCount) return false;
            int directPosition = modelIndex >= 0 && modelIndex < adapterCount
                ? modelIndex : offsetPosition;

            invoke(recycler, "scrollToPosition", new Class<?>[] { int.class }, offsetPosition);
            MAIN.postDelayed(() -> performNativeLyricsRecyclerClick(
                recycler, offsetPosition, directPosition, 0
            ), 120L);
            return true;
        } catch (Exception error) {
            Log.w(TAG, "Could not prepare Samsung native lyric row click", error);
            return false;
        }
    }

    private static void performNativeLyricsRecyclerClick(
        Object recycler, int adapterPosition, int fallbackPosition, int attempt
    ) {
        if (!lyricsPanelOpen || lyricsDialog == null || !lyricsDialog.isShowing()) return;

        try {
            Object holder = invoke(
                recycler, "findViewHolderForAdapterPosition",
                new Class<?>[] { int.class }, adapterPosition
            );
            if (holder != null) {
                // DEX inspection of Samsung Music 16.2.46.0 shows that its native
                // lyrics adapter installs the row OnClickListener on ViewHolder.v
                // (the lyric TextView), not reliably on ViewHolder.itemView.
                View lyricText = null;
                try {
                    Object target = readField(holder, "v");
                    if (target instanceof View) lyricText = (View) target;
                } catch (Exception error) {
                    Log.w(TAG, "Could not resolve Samsung native lyric TextView from holder.v", error);
                }

                if (lyricText != null && lyricText.performClick()) {
                    Log.i(TAG, "Performed Samsung native lyric TextView click; adapterPosition="
                        + adapterPosition + ", target=" + lyricText.getClass().getName());
                    return;
                }

                // Keep the container click as a compatibility fallback in case Samsung
                // changes the holder layout in a future app build.
                Object itemView = readField(holder, "itemView");
                if (itemView instanceof View && itemView != lyricText
                    && ((View) itemView).performClick()) {
                    Log.i(TAG, "Performed Samsung Lyrics itemView fallback click; adapterPosition="
                        + adapterPosition);
                    return;
                }
            }
        } catch (Exception error) {
            Log.w(TAG, "Native Lyrics RecyclerView click attempt failed", error);
        }

        if (attempt == 5 && fallbackPosition != adapterPosition) {
            try {
                invoke(recycler, "scrollToPosition", new Class<?>[] { int.class }, fallbackPosition);
            } catch (Exception ignored) {
            }
            MAIN.postDelayed(
                () -> performNativeLyricsRecyclerClick(recycler, fallbackPosition,
                    fallbackPosition, 0),
                120L
            );
            return;
        }

        if (attempt >= 6) {
            Log.e(TAG, "Could not activate Samsung's native lyric row click at adapter positions "
                + adapterPosition + " or " + fallbackPosition);
            return;
        }

        MAIN.postDelayed(
            () -> performNativeLyricsRecyclerClick(
                recycler, adapterPosition, fallbackPosition, attempt + 1
            ),
            90L
        );
    }

    private static void dismissLyricsPanel() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(InlineLyricsExtension::dismissLyricsPanel);
            return;
        }
        Dialog dialog = lyricsDialog;
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        } else if (lyricsPanelOpen || lyricsPanelNativeView != null) {
            onLyricsPanelDismissed();
        }
    }

    private static void onLyricsPanelDismissed() {
        Dialog dismissedDialog = lyricsDialog;
        View nativeViewBeforeRestore = lyricsPanelNativeView;
        int originalVisibilityBeforeRestore = lyricsPanelNativeOriginalVisibility;
        Log.i(TAG, "lyrics-dialog cleanup begin; showing="
            + (dismissedDialog != null && dismissedDialog.isShowing())
            + ", nativeView=" + (nativeViewBeforeRestore != null)
            + ", savedVisibility=" + originalVisibilityBeforeRestore);
        MAIN.removeCallbacks(LYRICS_PANEL_TICKER);
        cancelLyricsAutoScroll();
        lyricsPanelOpen = false;
        lyricsDialog = null;
        lyricsPanelScrollView = null;
        lyricsPanelRowsContainer = null;
        lyricsPanelModel = null;
        LYRICS_PANEL_ROWS.clear();
        LYRICS_PANEL_MODEL_INDICES.clear();
        activeLyricsPanelIndex = Integer.MIN_VALUE;
        manualLyricsScrollUntilUptimeMs = 0L;

        AuroraMeshDrawable oldBackground = lyricsPanelAurora;
        lyricsPanelAurora = null;
        if (oldBackground != null) {
            oldBackground.setVisible(false, false);
        }

        View nativeView = lyricsPanelNativeView;
        int originalVisibility = lyricsPanelNativeOriginalVisibility;
        lyricsPanelNativeView = null;
        lyricsPanelNativeOriginalVisibility = -1;
        if (nativeView != null && originalVisibility >= 0) {
            try {
                Log.i(TAG, "lyrics-dialog restoring native LyricsView visibility from="
                    + nativeView.getVisibility() + " to=" + originalVisibility
                    + ", attached=" + nativeView.isAttachedToWindow());
                nativeView.setVisibility(originalVisibility);
                Log.i(TAG, "lyrics-dialog native LyricsView restored visibility="
                    + nativeView.getVisibility());
            } catch (RuntimeException error) {
                Log.w(TAG, "Could not restore native LyricsView visibility after dialog close", error);
            }
        }

        if (fullPlayerSceneActive) {
            ViewGroup root = fullPlayerRootRef.get();
            if (root != null && root.isAttachedToWindow()) attach(root);
        }
        // attach(root) can recreate/reattach the native inline TextView. Rebind the
        // replacement capsule after that lifecycle work and restore the last active line.
        MAIN.postDelayed(InlineLyricsExtension::restoreExternalLyricsTarget, 180L);
        MAIN.postDelayed(InlineLyricsExtension::restoreExternalLyricsTarget, 420L);
        Log.i(TAG, "Independent lyrics Dialog closed; restored inline player card");
    }

    private static void loadGlassSettings(Context context) {
        if (context == null) return;
        android.content.SharedPreferences prefs = context.getSharedPreferences(
            "happyman_patches",
            Context.MODE_PRIVATE
        );
        glassBlurRadiusDp = Math.max(0, Math.min(40,
            prefs.getInt("glass_blur_radius", 18)));
        glassOpacityPercent = Math.max(0, Math.min(90,
            prefs.getInt("glass_opacity", 32)));
        miniPlayerCornerRadiusDp = Math.max(0, Math.min(28,
            prefs.getInt("glass_corner_radius", 18)));
        AuroraMeshDrawable.setGlobalMotionEnabled(
            prefs.getBoolean("aurora_motion_enabled", false)
        );
    }

    private static final String SETTINGS_CATEGORY_KEY = "happy_man_category";
    private static final String SETTINGS_ENTRY_KEY = "happy_man_patches";
    private static final String SETTINGS_PREFS = "happyman_patches";

    /**
     * Samsung's bundled AndroidX Preference classes are obfuscated. For this exact
     * APK, PreferenceFragmentCompat stores its PreferenceScreen at q.b.g and the
     * native group APIs are PreferenceGroup.H(CharSequence) / G(Preference).
     */
    public static void installSettingsEntry(Object fragment, View anchor) {
        if (fragment == null || anchor == null) return;
        Context context = anchor.getContext();
        MAIN.postDelayed(() -> tryInstallSettingsEntry(fragment, context, 0), 300L);
    }

    private static void tryInstallSettingsEntry(Object fragment, Context context, int attempt) {
        try {
            Object stateHolder = readField(fragment, "b");
            Object screen = readField(stateHolder, "g");
            if (screen == null) {
                retrySettingsInstall(fragment, context, attempt);
                return;
            }

            Class<?> preferenceClass = Class.forName("androidx.preference.Preference");
            Object category = invoke(
                screen, "H", new Class<?>[]{CharSequence.class}, SETTINGS_CATEGORY_KEY
            );
            if (category == null) {
                Class<?> categoryClass = Class.forName("androidx.preference.PreferenceCategory");
                category = categoryClass.getConstructor(Context.class).newInstance(context);
                setField(category, "l", SETTINGS_CATEGORY_KEY);
                setField(category, "h", "Happy Man");
                setField(category, "g", Integer.MAX_VALUE - 100);
                invoke(screen, "G", new Class<?>[]{preferenceClass}, category);
            }

            Object entry = invoke(
                screen, "H", new Class<?>[]{CharSequence.class}, SETTINGS_ENTRY_KEY
            );
            if (entry == null) {
                entry = preferenceClass.getConstructor(Context.class).newInstance(context);
                setField(entry, "l", SETTINGS_ENTRY_KEY);
                setField(entry, "h", "Appearance");
                setField(entry, "i", "Adjust glass blur, tint, Mini Player radius and Aurora movement.");
                setField(entry, "g", Integer.MAX_VALUE - 99);
                invoke(category, "G", new Class<?>[]{preferenceClass}, entry);
            }
            Log.i(TAG, "Happy Man settings installed using obfuscated Preference APIs");
        } catch (Throwable error) {
            Log.e(TAG, "Could not install Happy Man settings entry", error);
            retrySettingsInstall(fragment, context, attempt);
        }
    }

    private static void retrySettingsInstall(Object fragment, Context context, int attempt) {
        if (attempt < 10) {
            MAIN.postDelayed(
                () -> tryInstallSettingsEntry(fragment, context, attempt + 1),
                300L
            );
        } else {
            Log.w(TAG, "Happy Man settings entry was not installed after lifecycle retries");
        }
    }

    /** Only the Happy Man Patches row is consumed; every Samsung row remains untouched. */
    public static boolean onPreferenceClicked(Object fragment, Object preference) {
        if (fragment == null || preference == null) return false;
        try {
            Object key = readField(preference, "l");
            if (!SETTINGS_ENTRY_KEY.equals(key)) return false;
            Context context = (Context) readField(preference, "a");
            if (context == null) return false;
            showGlassSettingsDialog(context);
            return true;
        } catch (Throwable error) {
            Log.e(TAG, "Happy Man settings click failed; forwarding to Samsung", error);
            return false;
        }
    }

    private static void showGlassSettingsDialog(Context context) {
        android.content.SharedPreferences stored = context.getSharedPreferences(
            SETTINGS_PREFS, Context.MODE_PRIVATE
        );
        int savedBlur = stored.getInt("glass_blur_radius", 18);
        int savedOpacity = stored.getInt("glass_opacity", 32);
        int savedCornerRadius = Math.max(0, Math.min(28,
            stored.getInt("glass_corner_radius", 18)));
        boolean savedAuroraMotion = stored.getBoolean("aurora_motion_enabled", false);

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        int horizontalPadding = dp(context, 22);
        content.setPadding(horizontalPadding, dp(context, 14), horizontalPadding, dp(context, 8));

        TextView heading = new TextView(context);
        heading.setText("Glass appearance");
        heading.setTextSize(19);
        heading.setTypeface(heading.getTypeface(), Typeface.BOLD);
        content.addView(heading, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        TextView subtitle = new TextView(context);
        subtitle.setText("Tune the glass finish for the Mini Player and lyrics card. Corner radius applies to the Mini Player.");
        subtitle.setTextSize(12);
        subtitle.setAlpha(0.72f);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        subtitleParams.topMargin = dp(context, 3);
        content.addView(subtitle, subtitleParams);

        GlassPreviewView preview = new GlassPreviewView(context);
        preview.setContentDescription("Live Mini Player appearance preview");
        preview.setSettings(savedBlur, savedOpacity, savedCornerRadius);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 138)
        );
        previewParams.topMargin = dp(context, 16);
        previewParams.bottomMargin = dp(context, 18);
        content.addView(preview, previewParams);

        TextView blurLabel = new TextView(context);
        blurLabel.setText("Backdrop blur  •  " + savedBlur + " dp");
        blurLabel.setTextSize(13);
        content.addView(blurLabel, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        SeekBar blur = new SeekBar(context);
        blur.setMax(40);
        blur.setProgress(savedBlur);
        blur.setContentDescription("Backdrop blur");
        content.addView(blur, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        TextView opacityLabel = new TextView(context);
        opacityLabel.setText("Glass tint  •  " + savedOpacity + "%");
        opacityLabel.setTextSize(13);
        LinearLayout.LayoutParams opacityLabelParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        opacityLabelParams.topMargin = dp(context, 8);
        content.addView(opacityLabel, opacityLabelParams);

        SeekBar opacity = new SeekBar(context);
        opacity.setMax(90);
        opacity.setProgress(savedOpacity);
        opacity.setContentDescription("Glass tint opacity");
        content.addView(opacity, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        TextView cornerRadiusLabel = new TextView(context);
        cornerRadiusLabel.setText("Mini Player corner radius  •  " + savedCornerRadius + " dp");
        cornerRadiusLabel.setTextSize(13);
        LinearLayout.LayoutParams cornerRadiusLabelParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        cornerRadiusLabelParams.topMargin = dp(context, 8);
        content.addView(cornerRadiusLabel, cornerRadiusLabelParams);

        SeekBar cornerRadius = new SeekBar(context);
        cornerRadius.setMax(28);
        cornerRadius.setProgress(savedCornerRadius);
        cornerRadius.setContentDescription("Mini Player corner radius");
        content.addView(cornerRadius, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        LinearLayout motionRow = new LinearLayout(context);
        motionRow.setOrientation(LinearLayout.HORIZONTAL);
        motionRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams motionRowParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        motionRowParams.topMargin = dp(context, 14);
        motionRow.setPadding(0, dp(context, 4), 0, dp(context, 4));

        TextView motionLabel = new TextView(context);
        motionLabel.setText("Slow Aurora movement");
        motionLabel.setTextSize(14);
        motionLabel.setGravity(Gravity.CENTER_VERTICAL);
        motionRow.addView(motionLabel, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        ));

        Switch motionToggle = new Switch(context);
        motionToggle.setChecked(savedAuroraMotion);
        motionToggle.setContentDescription("Enable slow Aurora background movement");
        motionRow.addView(motionToggle, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        content.addView(motionRow, motionRowParams);

        TextView motionDescription = new TextView(context);
        motionDescription.setText("Off by default. The artwork colours remain static until enabled.");
        motionDescription.setTextSize(11);
        motionDescription.setAlpha(0.68f);
        LinearLayout.LayoutParams motionDescriptionParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        motionDescriptionParams.topMargin = dp(context, 1);
        content.addView(motionDescription, motionDescriptionParams);

        Runnable refreshPreview = () -> {
            blurLabel.setText("Backdrop blur  •  " + blur.getProgress() + " dp");
            opacityLabel.setText("Glass tint  •  " + opacity.getProgress() + "%");
            cornerRadiusLabel.setText(
                "Mini Player corner radius  •  " + cornerRadius.getProgress() + " dp"
            );
            preview.setSettings(
                blur.getProgress(), opacity.getProgress(), cornerRadius.getProgress()
            );
        };
        SeekBar.OnSeekBarChangeListener sliderListener = new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int value, boolean fromUser) {
                refreshPreview.run();
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        };
        blur.setOnSeekBarChangeListener(sliderListener);
        opacity.setOnSeekBarChangeListener(sliderListener);
        cornerRadius.setOnSeekBarChangeListener(sliderListener);
        refreshPreview.run();

        AlertDialog dialog = new AlertDialog.Builder(context)
            .setView(content)
            .setNegativeButton("Cancel", (d, which) ->
                updateGlassSettings(savedBlur, savedOpacity, savedCornerRadius, savedAuroraMotion))
            .setNeutralButton("Reset", null)
            .setPositiveButton("Save", (d, which) -> {
                int newBlur = blur.getProgress();
                int newOpacity = opacity.getProgress();
                int newCornerRadius = cornerRadius.getProgress();
                boolean newAuroraMotion = motionToggle.isChecked();
                stored.edit()
                    .putInt("glass_blur_radius", newBlur)
                    .putInt("glass_opacity", newOpacity)
                    .putInt("glass_corner_radius", newCornerRadius)
                    .putBoolean("aurora_motion_enabled", newAuroraMotion)
                    .apply();
                updateGlassSettings(newBlur, newOpacity, newCornerRadius, newAuroraMotion);
            })
            .create();
        dialog.setOnShowListener(ignored -> {
            android.widget.Button reset = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
            if (reset != null) {
                reset.setOnClickListener(view -> {
                    blur.setProgress(18);
                    opacity.setProgress(32);
                    cornerRadius.setProgress(18);
                    motionToggle.setChecked(false);
                });
            }
        });
        dialog.show();
    }

    /** Called by the Happy Man Patches settings page when the user confirms the sliders. */
    public static void updateGlassSettings(int blurRadiusDp, int opacityPercent) {
        updateGlassSettings(blurRadiusDp, opacityPercent, miniPlayerCornerRadiusDp);
    }

    /** Updates glass appearance while keeping the corner radius specific to the Mini Player. */
    public static void updateGlassSettings(
        int blurRadiusDp, int opacityPercent, int cornerRadiusDp
    ) {
        updateGlassSettings(
            blurRadiusDp, opacityPercent, cornerRadiusDp,
            AuroraMeshDrawable.isGlobalMotionEnabled()
        );
    }

    /** Settings entry point for the optional, disabled-by-default Aurora movement. */
    public static void updateGlassSettings(
        int blurRadiusDp, int opacityPercent, int cornerRadiusDp, boolean auroraMotionEnabled
    ) {
        glassBlurRadiusDp = Math.max(0, Math.min(40, blurRadiusDp));
        glassOpacityPercent = Math.max(0, Math.min(90, opacityPercent));
        miniPlayerCornerRadiusDp = Math.max(0, Math.min(28, cornerRadiusDp));
        AuroraMeshDrawable.setGlobalMotionEnabled(auroraMotionEnabled);

        synchronized (GLASS_BACKDROPS) {
            for (View target : new ArrayList<>(GLASS_BACKDROPS.keySet())) {
                GlassBackdropDrawable drawable = GLASS_BACKDROPS.get(target);
                if (drawable == null) continue;
                boolean lyricCard = target == activeText;
                drawable.setBlurRadiusDp(lyricCard
                    ? Math.min(glassBlurRadiusDp, 12)
                    : glassBlurRadiusDp);
                drawable.setOpacityPercent(lyricCard
                    ? Math.min(glassOpacityPercent, 24)
                    : glassOpacityPercent);
                if (lyricCard) {
                    drawable.setBorderAlpha(48);
                    drawable.setSheenAlpha(22);
                }
            }
        }
        if (activeRoot != null) activeRoot.invalidate();
        View mini = activeMiniPlayerView.get();
        if (mini != null) applyMiniPlayerGlass(mini);
    }

    private static void hideText(TextView textView) {
        if (textView != null && textView.getVisibility() != View.GONE) {
            textView.setVisibility(View.GONE);
        }
        TextView external = externalLyricsTargetForActiveRoot();
        if (external != null && external.getVisibility() != View.GONE) {
            external.setVisibility(View.GONE);
        }
    }

    private static TextView externalLyricsTargetForActiveRoot() {
        ViewGroup targetRoot = externalLyricsRoot.get();
        TextView target = externalLyricsTarget.get();
        if (target == null || targetRoot == null || targetRoot != activeRoot) return null;
        return target;
    }

    /**
     * Binds the active synchronized lyric renderer to the replacement capsule.
     * This is safe to call again after scene re-entry or the independent Lyrics dialog.
     */
    public static void setExternalLyricsTarget(ViewGroup root, TextView target) {
        if (root == null || target == null) return;
        // Store the target before either overlay has completed attach. Dev65 could
        // call this before InlineLyricsExtension.activeRoot was assigned; the early
        // return then lost the only binding attempt and left the capsule empty.
        externalLyricsRoot = new WeakReference<>(root);
        externalLyricsTarget = new WeakReference<>(target);
        Runnable bind = () -> bindExternalLyricsTargetOnMain(root, target);
        if (Looper.myLooper() == Looper.getMainLooper()) bind.run();
        else MAIN.post(bind);
        for (long delay : new long[] {120L, 300L, 620L}) {
            MAIN.postDelayed(() -> {
                if (externalLyricsRoot.get() == root
                    && externalLyricsTarget.get() == target
                    && activeRoot == root && root.isAttachedToWindow()
                    && !lyricsPanelOpen) {
                    bindExternalLyricsTargetOnMain(root, target);
                }
            }, delay);
        }
    }

    private static void bindExternalLyricsTargetOnMain(ViewGroup root, TextView target) {
        if (root == null || target == null) return;
        externalLyricsRoot = new WeakReference<>(root);
        externalLyricsTarget = new WeakReference<>(target);
        if (activeRoot == null || activeRoot != root) {
            Log.i(TAG, "external lyrics target retained until inline lyrics attach; root="
                + root.getClass().getName());
            return;
        }

        if (lyricsPanelOpen || isNativeLyricsVisible()) {
            target.setVisibility(View.GONE);
            Log.i(TAG, "external lyrics target bound but hidden while full lyrics are open");
            return;
        }

        TextView current = activeText;
        if (!latestCardLyric.isEmpty()) {
            target.setText(buildReplacementLyricsText(latestCardLyric, latestCardLineIndex));
            target.setVisibility(View.VISIBLE);
            if (current != null && current != target) current.setVisibility(View.GONE);
            Log.i(TAG, "external lyrics target restored from cached line; chars="
                + latestCardLyric.length() + ", line=" + latestCardLineIndex);
            return;
        }

        if (lyricsModel != null && current != null) {
            renderCurrentLine();
            if (!latestCardLyric.isEmpty() && !lyricsPanelOpen) {
                target.setText(buildReplacementLyricsText(latestCardLyric, latestCardLineIndex));
                target.setVisibility(View.VISIBLE);
                current.setVisibility(View.GONE);
            } else {
                target.setVisibility(View.GONE);
            }
            Log.i(TAG, "external lyrics target rebound from active lyrics model; visible="
                + (target.getVisibility() == View.VISIBLE));
        } else {
            target.setVisibility(View.GONE);
            Log.i(TAG, "external lyrics target bound; no active lyric line yet");
        }
    }

    private static void restoreExternalLyricsTarget() {
        ViewGroup root = externalLyricsRoot.get();
        TextView target = externalLyricsTarget.get();
        if (root == null || target == null || !root.isAttachedToWindow()
            || lyricsPanelOpen || activeRoot != root) return;
        bindExternalLyricsTargetOnMain(root, target);
    }

    /** Returns rendering to the built-in inline capsule when the replacement closes. */
    public static void clearExternalLyricsTarget(ViewGroup root) {
        if (root == null) return;
        MAIN.post(() -> {
            if (externalLyricsRoot.get() != root) return;
            TextView target = externalLyricsTarget.get();
            if (target != null) target.setVisibility(View.GONE);
            externalLyricsRoot = new WeakReference<>(null);
            externalLyricsTarget = new WeakReference<>(null);

            TextView current = activeText;
            if (activeRoot == root && current != null
                && !latestCardLyric.isEmpty() && !lyricsPanelOpen) {
                current.setText(buildLyricsCardText(latestCardLyric, latestCardLineIndex));
                current.setVisibility(View.VISIBLE);
            }
        });
    }

    /** Opens the original full-lyrics dialog from the replacement capsule. */
    public static void openFullLyricsFromCustomPlayer() {
        MAIN.post(InlineLyricsExtension::openNativeLyrics);
    }

    /**
     * Reads active track duration from Samsung's live source when MediaMetadata
     * does not supply METADATA_KEY_DURATION. Values are in milliseconds.
     */
    public static long readPlayerDurationMs() throws Exception {
        Object service = readStaticField(
            "com.samsung.android.app.musiclibrary.core.service.v3.a", "a"
        );
        Object playerRepository = readField(service, "b");
        Object player = readField(playerRepository, "a");
        Object source = readField(player, "b");
        if (source == null) return -1L;

        for (Method method : source.getClass().getMethods()) {
            String name = method.getName().toLowerCase(java.util.Locale.ROOT);
            if (method.getParameterTypes().length != 0 || !name.contains("duration")) continue;
            try {
                method.setAccessible(true);
                Object value = method.invoke(source);
                if (value instanceof Number && ((Number) value).longValue() > 0L) {
                    long duration = ((Number) value).longValue();
                    Log.i(TAG, "readPlayerDurationMs sourceMethod=" + method.getName()
                        + " durationMs=" + duration);
                    return duration;
                }
            } catch (Throwable ignored) {
            }
        }

        for (Class<?> type = source.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!field.getName().toLowerCase(java.util.Locale.ROOT).contains("duration")) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object value = field.get(source);
                    if (value instanceof Number && ((Number) value).longValue() > 0L) {
                        long duration = ((Number) value).longValue();
                        Log.i(TAG, "readPlayerDurationMs sourceField=" + field.getName()
                            + " durationMs=" + duration);
                        return duration;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return -1L;
    }

    /**
     * Mirrors Samsung Music 16.2.46.0's exact player-position repository chain:
     * service.v3.a singleton field a -> its player.x field b -> player.x.a
     * (player.k) -> player.k.b (player.source.v) -> source.position().
     */
    public static long readPlayerPositionMs() throws Exception {
        Object service = readStaticField(
            "com.samsung.android.app.musiclibrary.core.service.v3.a", "a"
        );
        Object playerRepository = readField(service, "b");
        Object player = readField(playerRepository, "a");
        Object source = readField(player, "b");
        Object position = invoke(source, "position", new Class<?>[]{});
        long value = ((Number) position).longValue();
        latestPlayerPositionMs = value;
        return value;
    }

    private static Object invoke(Object target, String name, Class<?>[] parameterTypes, Object... args)
        throws Exception {
        Method method = findMethod(target.getClass(), name, parameterTypes);
        return method.invoke(target, args);
    }

    private static Method findMethod(Class<?> type, String name, Class<?>[] parameterTypes)
        throws NoSuchMethodException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name, parameterTypes);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
            }

            for (Class<?> implementedInterface : current.getInterfaces()) {
                Method method = findInterfaceMethod(implementedInterface, name, parameterTypes);
                if (method != null) {
                    method.setAccessible(true);
                    return method;
                }
            }
        }
        throw new NoSuchMethodException(type.getName() + "." + name);
    }

    private static Method findInterfaceMethod(Class<?> type, String name, Class<?>[] parameterTypes) {
        try {
            return type.getDeclaredMethod(name, parameterTypes);
        } catch (NoSuchMethodException ignored) {
            for (Class<?> parent : type.getInterfaces()) {
                Method method = findInterfaceMethod(parent, name, parameterTypes);
                if (method != null) {
                    return method;
                }
            }
            return null;
        }
    }

    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = findField(target.getClass(), fieldName);
        field.set(target, value);
    }

    private static Object readStaticField(String className, String fieldName) throws Exception {
        Class<?> type = Class.forName(className);
        Field field = findField(type, fieldName);
        return field.get(null);
    }

    private static Object readField(Object target, String fieldName) throws Exception {
        Field field = findField(target.getClass(), fieldName);
        return field.get(target);
    }

    private static Field findField(Class<?> type, String fieldName) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(type.getName() + "." + fieldName);
    }

    private static Activity findActivity(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper wrapper) {
            if (current instanceof Activity activity) {
                return activity;
            }
            Context base = wrapper.getBaseContext();
            if (base == current) break;
            current = base;
        }
        return current instanceof Activity ? (Activity) current : null;
    }


    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
