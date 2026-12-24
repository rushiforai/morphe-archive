package app.morphe.extension.soundcloud.patches;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.DecelerateInterpolator;

import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class DoubleTapSeekPatch {

    private static final long SEEK_SESSION_TIMEOUT_MS = 800L;
    private static final WeakHashMap<View, SeekTouchHandler> HANDLERS = new WeakHashMap<>();

    private static volatile long lastPositionMs = 0L;
    private static volatile long lastDurationMs = 0L;
    private static volatile long lastCreatedAtMs = 0L;
    private static volatile boolean lastIsPlaying = false;
    private static volatile float lastSpeed = 1.0f;

    private DoubleTapSeekPatch() {
    }

    /**
     * Returns the number of seconds to seek per tap.
     * Patched at build/patch time if the user customizes the patch option.
     */
    public static int getSeekSeconds() {
        return 10;
    }

    /**
     * Calls PlaySessionController.seekTo(long) on the given controller instance.
     * The method body is replaced at patch time with the resolved DEX interface call.
     */
    public static void invokeSeek(Object playSessionController, long positionMs) {
        // Replaced by DoubleTapSeekPatch.kt during bytecode patching.
    }

    /**
     * Hook called from TrackPagePresenter.c(View, PlayState, boolean).
     */
    public static void onPlayState(Object playState, boolean isCurrent) {
        if (!isCurrent || playState == null) {
            return;
        }
        extractAndUpdatePlayState(playState);
    }

    /**
     * Hook called from DefaultPlaySessionStateProvider.g(PlayStateCompatWrapper).
     */
    public static void onPlayStateActive(Object playState) {
        if (playState == null) {
            return;
        }
        extractAndUpdatePlayState(playState);
    }

    /**
     * Extracts fields from PlayState and calls onPlayStateChanged.
     * The method body is replaced at patch time with resolved PlayState interface calls.
     */
    private static void extractAndUpdatePlayState(Object playState) {
        long positionMs = 0L;
        long durationMs = 0L;
        long createdAtMs = 0L;
        boolean isPlaying = false;
        float speed = 1.0f;
        onPlayStateChanged(positionMs, durationMs, createdAtMs, isPlaying, speed);
    }

    /**
     * Called whenever SoundCloud updates the active track's playback state.
     */
    public static void onPlayStateChanged(
            long positionMs,
            long durationMs,
            long createdAtMs,
            boolean isPlaying,
            float speed
    ) {
        lastPositionMs = Math.max(0L, positionMs);
        if (durationMs > 0L) {
            lastDurationMs = durationMs;
        }
        lastCreatedAtMs = createdAtMs > 0L ? createdAtMs : System.currentTimeMillis();
        lastIsPlaying = isPlaying;
        lastSpeed = speed > 0f ? speed : 1.0f;
    }

    private static long getCurrentPositionMs() {
        long base = lastPositionMs;
        if (lastIsPlaying && lastCreatedAtMs > 0L) {
            long elapsed = Math.max(0L, System.currentTimeMillis() - lastCreatedAtMs);
            base += (long) (elapsed * lastSpeed);
        }
        if (base < 0L) {
            base = 0L;
        }
        long duration = lastDurationMs;
        if (duration > 0L && base > duration) {
            base = duration;
        }
        return base;
    }

    /**
     * Extracts PlaySessionController from a TrackPagePresenter instance.
     * The method body is replaced at patch time with the resolved DEX field access.
     */
    private static Object extractPlaySessionController(Object presenter) {
        return null;
    }

    /**
     * Attaches the YouTube-style double-tap seek handler to PlayerTrackArtworkView.
     * Other views passed through TrackPagePresenter's clickable loop are ignored.
     */
    public static void setupArtworkView(
            View view,
            View.OnClickListener clickListener
    ) {
        if (view == null || clickListener == null) {
            return;
        }
        if (!view.getClass().getName().endsWith("PlayerTrackArtworkView")) {
            return;
        }

        Object playSessionController = extractPlaySessionController(clickListener);
        if (playSessionController == null) {
            return;
        }

        SeekTouchHandler handler = HANDLERS.get(view);
        if (handler == null) {
            handler = new SeekTouchHandler(view, clickListener, playSessionController);
            HANDLERS.put(view, handler);
        } else {
            handler.updateReferences(clickListener, playSessionController);
        }
        view.setOnTouchListener(handler);
    }

    private static final class SeekTouchHandler implements View.OnTouchListener {
        private final View artworkView;
        private final GestureDetector gestureDetector;
        private final Handler mainHandler = new Handler(Looper.getMainLooper());
        private final int touchSlop;

        private View.OnClickListener clickListener;
        private Object playSessionController;
        private SeekOverlayView overlayView;

        private boolean isSeeking = false;
        private boolean ignoreNextUp = false;
        private int seekDirection = 0; // -1 = rewind (left), +1 = forward (right)
        private int accumulatedSeconds = 0;
        private long sessionBasePositionMs = 0L;
        private long lastTargetPositionMs = 0L;

        private float downX = 0f;
        private float downY = 0f;
        private boolean movedDuringTap = false;

        private final Runnable endSessionRunnable = new Runnable() {
            @Override
            public void run() {
                isSeeking = false;
                ignoreNextUp = false;
                seekDirection = 0;
                accumulatedSeconds = 0;
                if (overlayView != null) {
                    overlayView.fadeOut();
                }
            }
        };

        SeekTouchHandler(View artworkView, View.OnClickListener clickListener, Object playSessionController) {
            this.artworkView = artworkView;
            this.clickListener = clickListener;
            this.playSessionController = playSessionController;
            Context context = artworkView.getContext();
            this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();

            this.gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onDown(MotionEvent e) {
                    return true;
                }

                @Override
                public boolean onSingleTapConfirmed(MotionEvent e) {
                    if (!isSeeking && SeekTouchHandler.this.clickListener != null) {
                        SeekTouchHandler.this.clickListener.onClick(SeekTouchHandler.this.artworkView);
                    }
                    return true;
                }

                @Override
                public boolean onDoubleTap(MotionEvent e) {
                    int width = SeekTouchHandler.this.artworkView.getWidth();
                    if (width <= 0) {
                        return false;
                    }
                    int dir = (e.getX() < width * 0.5f) ? -1 : 1;
                    isSeeking = true;
                    ignoreNextUp = true;
                    seekDirection = dir;
                    accumulatedSeconds = 0;
                    sessionBasePositionMs = getCurrentPositionMs();
                    lastTargetPositionMs = sessionBasePositionMs;
                    performSeekStep(dir, e.getX(), e.getY());
                    return true;
                }
            });
        }

        void updateReferences(View.OnClickListener clickListener, Object playSessionController) {
            this.clickListener = clickListener;
            this.playSessionController = playSessionController;
        }

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            if (isSeeking) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    downX = event.getX();
                    downY = event.getY();
                    movedDuringTap = false;
                } else if (action == MotionEvent.ACTION_MOVE) {
                    float dx = event.getX() - downX;
                    float dy = event.getY() - downY;
                    if (dx * dx + dy * dy > (float) touchSlop * touchSlop) {
                        movedDuringTap = true;
                    }
                } else if (action == MotionEvent.ACTION_UP) {
                    if (ignoreNextUp) {
                        ignoreNextUp = false;
                    } else if (!movedDuringTap) {
                        int width = v.getWidth();
                        if (width > 0) {
                            int dir = (event.getX() < width * 0.5f) ? -1 : 1;
                            performSeekStep(dir, event.getX(), event.getY());
                        }
                    }
                } else if (action == MotionEvent.ACTION_CANCEL) {
                    ignoreNextUp = false;
                    movedDuringTap = true;
                }
                return true;
            }

            gestureDetector.onTouchEvent(event);
            return true;
        }

        private void performSeekStep(int dir, float tapX, float tapY) {
            if (dir != seekDirection) {
                seekDirection = dir;
                sessionBasePositionMs = lastTargetPositionMs;
                accumulatedSeconds = 0;
            }

            int stepSeconds = getSeekSeconds();
            if (stepSeconds <= 0) {
                stepSeconds = 10;
            }
            accumulatedSeconds += stepSeconds;

            long deltaMs = (long) seekDirection * accumulatedSeconds * 1000L;
            long targetMs = sessionBasePositionMs + deltaMs;
            if (targetMs < 0L) {
                targetMs = 0L;
            }
            long duration = lastDurationMs;
            if (duration > 0L && targetMs > duration) {
                targetMs = duration;
            }
            lastTargetPositionMs = targetMs;

            // Update cached state immediately so rapid sessions stay accurate.
            lastPositionMs = targetMs;
            lastCreatedAtMs = System.currentTimeMillis();

            Object controller = this.playSessionController;
            if (controller != null) {
                invokeSeek(controller, targetMs);
            }

            showOverlay(dir, accumulatedSeconds, tapX, tapY);

            mainHandler.removeCallbacks(endSessionRunnable);
            mainHandler.postDelayed(endSessionRunnable, SEEK_SESSION_TIMEOUT_MS);
        }

        private void showOverlay(int dir, int totalSeconds, float tapX, float tapY) {
            SeekOverlayView overlay = getOrAttachOverlay();
            if (overlay != null) {
                overlay.showSeek(dir, totalSeconds, tapX, tapY);
            }
        }

        private SeekOverlayView getOrAttachOverlay() {
            if (overlayView != null && overlayView.getParent() != null) {
                return overlayView;
            }
            ViewParent parent = artworkView.getParent();
            if (!(parent instanceof ViewGroup)) {
                return null;
            }
            ViewGroup container = (ViewGroup) parent;
            SeekOverlayView overlay = new SeekOverlayView(artworkView.getContext());
            overlay.setClickable(false);
            overlay.setFocusable(false);
            overlay.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            overlay.setElevation(100f);
            container.addView(
                    overlay,
                    new ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    )
            );
            this.overlayView = overlay;
            return overlay;
        }
    }

    /**
     * Lightweight YouTube-style seek feedback overlay drawn programmatically on Canvas.
     */
    private static final class SeekOverlayView extends View {
        private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ripplePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path clipPath = new Path();
        private final RectF ovalRect = new RectF();

        private int direction = 0; // -1 left, +1 right
        private String label = "";
        private float rippleX = 0f;
        private float rippleY = 0f;
        private float rippleProgress = 0f;
        private float overlayAlpha = 0f;

        private ValueAnimator rippleAnimator;
        private ValueAnimator fadeAnimator;

        SeekOverlayView(Context context) {
            super(context);
            float density = context.getResources().getDisplayMetrics().density;

            arcPaint.setColor(Color.argb(90, 0, 0, 0));
            arcPaint.setStyle(Paint.Style.FILL);

            ripplePaint.setColor(Color.argb(75, 255, 255, 255));
            ripplePaint.setStyle(Paint.Style.FILL);

            textPaint.setColor(Color.WHITE);
            textPaint.setTextSize(20f * density);
            textPaint.setFakeBoldText(true);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setShadowLayer(6f * density, 0f, 2f * density, Color.argb(180, 0, 0, 0));

            setVisibility(GONE);
        }

        void showSeek(int dir, int totalSeconds, float tapX, float tapY) {
            this.direction = dir;
            this.label = (dir < 0) ? ("\u00AB " + totalSeconds + "s") : (totalSeconds + "s \u00BB");
            this.rippleX = tapX;
            this.rippleY = tapY;

            if (fadeAnimator != null) {
                fadeAnimator.cancel();
            }
            overlayAlpha = 1f;
            setVisibility(VISIBLE);

            if (rippleAnimator != null) {
                rippleAnimator.cancel();
            }
            rippleAnimator = ValueAnimator.ofFloat(0f, 1f);
            rippleAnimator.setDuration(350L);
            rippleAnimator.setInterpolator(new DecelerateInterpolator());
            rippleAnimator.addUpdateListener(anim -> {
                rippleProgress = (Float) anim.getAnimatedValue();
                invalidate();
            });
            rippleAnimator.start();
            invalidate();
        }

        void fadeOut() {
            if (fadeAnimator != null) {
                fadeAnimator.cancel();
            }
            fadeAnimator = ValueAnimator.ofFloat(overlayAlpha, 0f);
            fadeAnimator.setDuration(220L);
            fadeAnimator.addUpdateListener(anim -> {
                overlayAlpha = (Float) anim.getAnimatedValue();
                if (overlayAlpha <= 0.01f) {
                    setVisibility(GONE);
                }
                invalidate();
            });
            fadeAnimator.start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (direction == 0 || overlayAlpha <= 0.01f) {
                return;
            }
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }

            clipPath.reset();
            if (direction < 0) {
                // Curved oval on the left side
                ovalRect.set(-w * 0.55f, -h * 0.12f, w * 0.45f, h * 1.12f);
            } else {
                // Curved oval on the right side
                ovalRect.set(w * 0.55f, -h * 0.12f, w * 1.55f, h * 1.12f);
            }
            clipPath.addOval(ovalRect, Path.Direction.CW);

            int saveCount = canvas.save();
            canvas.clipPath(clipPath);

            arcPaint.setAlpha((int) (90 * overlayAlpha));
            canvas.drawRect(0f, 0f, w, h, arcPaint);

            float maxRadius = w * 0.42f;
            float currentRadius = maxRadius * (0.15f + 0.85f * rippleProgress);
            int rippleAlpha = (int) (80 * (1f - rippleProgress * 0.65f) * overlayAlpha);
            ripplePaint.setAlpha(Math.max(0, rippleAlpha));
            canvas.drawCircle(rippleX, rippleY, currentRadius, ripplePaint);

            canvas.restoreToCount(saveCount);

            textPaint.setAlpha((int) (255 * overlayAlpha));
            float textX = (direction < 0) ? (w * 0.22f) : (w * 0.78f);
            float textY = h * 0.44f;
            canvas.drawText(label, textX, textY, textPaint);
        }
    }
}
