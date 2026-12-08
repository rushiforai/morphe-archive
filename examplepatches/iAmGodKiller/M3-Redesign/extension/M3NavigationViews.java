package app.morphe.extension.music.patches.miniplayer;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.RenderNode;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.ActionMode;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Custom views and window-callback helpers for M3NavigationFilter:
 * - PlayerPageOutlineProvider
 * - MiniBlurBackdropView
 * - MiniWaveSeekBarView
 * - M3NavCapsulesView
 * - PassiveScrollCallback
 */
final class M3NavigationViews {

    private M3NavigationViews() {}

    // Dynamic rounded-rect outline provider for native @id/player_page
    static final class PlayerPageOutlineProvider extends ViewOutlineProvider {
        private int l, t, r, b;
        private float radius;

        void set(int left, int top, int right, int bottom, float cornerRadius) {
            this.l = left; this.t = top; this.r = right; this.b = bottom; this.radius = cornerRadius;
        }

        @Override
        public void getOutline(View view, Outline outline) {
            outline.setRoundRect(l, t, Math.max(l, r), Math.max(t, b), Math.max(0f, radius));
        }
    }

    // Shared frosted glass blur + dynamic color tint inserted at index 0 of player_page
    static final class MiniBlurBackdropView extends View {
        private final int[] selfLoc = new int[2];
        private final int[] overlayLoc = new int[2];
        private final Paint tintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        MiniBlurBackdropView(Context context) {
            super(context);
            setWillNotDraw(false);
            tintPaint.setStyle(Paint.Style.FILL);
        }

        void updateTint(int colorWithAlpha, boolean blurUpdated) {
            boolean colorChanged = tintPaint.getColor() != colorWithAlpha;
            if (colorChanged) {
                tintPaint.setColor(colorWithAlpha);
            }
            if (colorChanged || blurUpdated) {
                invalidate();
            }
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            if (M3NavigationFilter.prefBlurRadiusDp > 0
                    && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                    && M3NavigationFilter.sharedBackdropBlurNode != null
                    && M3NavigationFilter.sharedBackdropBlurNode.hasDisplayList()
                    && canvas.isHardwareAccelerated()) {
                M3NavCapsulesView ov = M3NavigationFilter.overlayViewRef.get();
                if (ov != null) {
                    getLocationOnScreen(selfLoc);
                    ov.getLocationOnScreen(overlayLoc);
                    int save = canvas.save();
                    canvas.translate(
                            overlayLoc[0] - selfLoc[0],
                            (overlayLoc[1] + M3NavigationFilter.sharedBlurTopY) - selfLoc[1]
                    );
                    float s = M3NavigationFilter.BLUR_DOWNSCALE;
                    canvas.scale(s, s);
                    canvas.drawRenderNode(M3NavigationFilter.sharedBackdropBlurNode);
                    canvas.restoreToCount(save);
                }
            }
            canvas.drawRect(0f, 0f, getWidth(), getHeight(), tintPaint);
        }
    }

    // Lightweight M3 wave seekbar injected directly inside native @id/mini_player
    static final class MiniWaveSeekBarView extends View {
        private final Path wavePath = new Path();
        private final RectF thumbRect = new RectF();
        private final Paint activePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint inactivePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private float progress = 0f;
        private boolean playing = false;
        private float ampFraction = 0f;

        MiniWaveSeekBarView(Context context) {
            super(context);
            activePaint.setStyle(Paint.Style.STROKE);
            activePaint.setStrokeWidth(M3NavigationFilter.dpToPx(2.2f));
            activePaint.setStrokeCap(Paint.Cap.ROUND);
            activePaint.setStrokeJoin(Paint.Join.ROUND);

            inactivePaint.setStyle(Paint.Style.STROKE);
            inactivePaint.setStrokeWidth(M3NavigationFilter.dpToPx(2.0f));
            inactivePaint.setStrokeCap(Paint.Cap.ROUND);

            thumbPaint.setStyle(Paint.Style.FILL);
        }

        void update(float trackProgress, boolean isPlaying, int color) {
            float clamped = Math.max(0f, Math.min(1f, trackProgress));
            float nextAmp = this.ampFraction + ((isPlaying ? 1f : 0f) - this.ampFraction) * 0.22f;
            if (Math.abs(nextAmp - (isPlaying ? 1f : 0f)) < 0.005f) {
                nextAmp = isPlaying ? 1f : 0f;
            }
            boolean changed = Math.abs(clamped - this.progress) > 0.0005f
                    || this.playing != isPlaying
                    || Math.abs(nextAmp - this.ampFraction) > 0.001f
                    || activePaint.getColor() != color;
            this.progress = clamped;
            this.playing = isPlaying;
            this.ampFraction = nextAmp;
            if (activePaint.getColor() != color) {
                activePaint.setColor(color);
                thumbPaint.setColor(color);
                inactivePaint.setColor(M3NavigationFilter.withAlpha(color, 77));
            }
            if (changed) {
                invalidate();
            }
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            float startX = M3NavigationFilter.dpToPx(1f);
            float endX = getWidth() - M3NavigationFilter.dpToPx(2f);
            float totalW = endX - startX;
            if (totalW <= M3NavigationFilter.dpToPx(16f)) return;

            float cy = getHeight() * 0.5f;
            float thumbX = startX + totalW * progress;
            float activeW = thumbX - startX;

            if (activeW > M3NavigationFilter.dpToPx(2f)) {
                float maxAmp = M3NavigationFilter.dpToPx(2.2f) * ampFraction;
                if (maxAmp <= 0.15f) {
                    canvas.drawLine(startX, cy, thumbX, cy, activePaint);
                } else {
                    wavePath.reset();
                    float wavelength = M3NavigationFilter.dpToPx(14f);
                    float phase = (float) ((SystemClock.uptimeMillis() % 1100L) / 1100.0 * (Math.PI * 2.0));
                    float step = M3NavigationFilter.dpToPx(1.8f);
                    wavePath.moveTo(startX, cy + (float) Math.sin(-phase) * maxAmp);
                    for (float x = startX + step; x < thumbX; x += step) {
                        float angle = (float) (((x - startX) / wavelength) * (Math.PI * 2.0) - phase);
                        wavePath.lineTo(x, cy + (float) Math.sin(angle) * maxAmp);
                    }
                    float endAngle = (float) (((thumbX - startX) / wavelength) * (Math.PI * 2.0) - phase);
                    wavePath.lineTo(thumbX, cy + (float) Math.sin(endAngle) * maxAmp);
                    canvas.drawPath(wavePath, activePaint);
                }
            }

            float inactiveStart = thumbX + M3NavigationFilter.dpToPx(4.5f);
            if (inactiveStart < endX) canvas.drawLine(inactiveStart, cy, endX, cy, inactivePaint);

            float tw = M3NavigationFilter.dpToPx(1.5f), th = M3NavigationFilter.dpToPx(4.6f);
            thumbRect.set(thumbX - tw, cy - th, thumbX + tw, cy + th);
            canvas.drawRoundRect(thumbRect, tw, tw, thumbPaint);

            if (playing || ampFraction > 0.02f) postInvalidateOnAnimation();
        }
    }

    // Lightweight overlay for [Home], [Library], [Wavy Search], and last-played fallback when player is parked empty
    static final class M3NavCapsulesView extends View {
        private static final int TARGET_NONE = 0;
        private static final int TARGET_HOME = 1;
        private static final int TARGET_LIBRARY = 2;
        private static final int TARGET_SEARCH = 3;
        private static final int TARGET_IDLE_MINI = 4;
        private static final int TARGET_NATIVE_MINI = 5;

        private static final int MINI_GESTURE_PENDING = 0;
        private static final int MINI_GESTURE_HORIZONTAL = 1;
        private static final int MINI_GESTURE_VERTICAL = 2;

        final RectF homeRect = new RectF();
        final RectF miniRect = new RectF();
        final RectF libRect = new RectF();
        final RectF searchRect = new RectF();

        private final Path shapePath = new Path();
        private final Path wavyCirclePath = new Path();
        private final Path playTrianglePath = new Path();
        private final float[] radii = new float[8];
        private final int[] selfLoc = new int[2];

        private final Paint containerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint activeContainerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint searchContainerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fallbackPlusPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint playIconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final TextPaint idleTitlePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final TextPaint idleArtistPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);

        int currentContainerColor = M3NavigationFilter.DEFAULT_TONAL_CONTAINER;
        int currentActiveContainerColor = 0xFF423A52;
        int currentContentColor = 0xFFEAE6F2;
        private int currentSearchBgColor = 0xFFEAE6F2;

        private float barAlpha = 1f;
        private float searchAlpha = 1f;
        private boolean nativeMiniVisible = false;
        private String fallbackTitle = M3NavigationFilter.DEFAULT_FALLBACK_TITLE;
        private String fallbackArtist = M3NavigationFilter.DEFAULT_FALLBACK_ARTIST;
        private boolean useLibraryActionInRightSlot = false;
        boolean isMinimizedState = true;
        private boolean homeSelected = false;
        private boolean searchSelected = false;
        private boolean libSelected = false;

        @Nullable private Drawable homeIconDrawable;
        @Nullable private Drawable searchIconDrawable;
        @Nullable private Drawable libIconDrawable;
        @Nullable private Drawable libActionIconDrawable;
        @Nullable private Drawable cachedHomeIconSrc;
        @Nullable private Drawable cachedSearchIconSrc;
        @Nullable private Drawable cachedLibIconSrc;
        @Nullable private Drawable cachedLibActionIconSrc;
        private int cachedHomeIconTint = 0;
        private int cachedSearchIconTint = 0;
        private int cachedLibIconTint = 0;
        private int cachedLibActionIconTint = 0;
        private int lastContainerPaintColor = 0;
        private int lastActiveContainerPaintColor = 0;
        private int lastSearchContainerPaintColor = 0;
        private int lastOuterRoundnessPct = -1;
        private int lastInnerRoundnessPct = -1;

        private final int touchSlop;
        private float downX, downY;
        private long miniDownTimeMs;
        private int activeTouchTarget = TARGET_NONE;
        private int miniGestureMode = MINI_GESTURE_PENDING;

        boolean isTrackingNativeMiniTouch() {
            return activeTouchTarget == TARGET_NATIVE_MINI;
        }

        M3NavCapsulesView(Context context) {
            super(context);
            this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
            containerPaint.setStyle(Paint.Style.FILL);
            activeContainerPaint.setStyle(Paint.Style.FILL);
            searchContainerPaint.setStyle(Paint.Style.FILL);
            fallbackPlusPaint.setStyle(Paint.Style.STROKE);
            fallbackPlusPaint.setStrokeWidth(M3NavigationFilter.dpToPx(2.2f));
            fallbackPlusPaint.setStrokeCap(Paint.Cap.ROUND);
            playIconPaint.setStyle(Paint.Style.FILL);

            idleTitlePaint.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 13.5f, Resources.getSystem().getDisplayMetrics()));
            idleTitlePaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            idleTitlePaint.setTextAlign(Paint.Align.LEFT);

            idleArtistPaint.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 11.2f, Resources.getSystem().getDisplayMetrics()));
            idleArtistPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            idleArtistPaint.setTextAlign(Paint.Align.LEFT);
        }

        void updatePalette(int baseColor) {
            float[] hsv = new float[3];
            Color.colorToHSV(baseColor, hsv);
            int targetContainer = baseColor | 0xFF000000;
            int targetActive;
            int targetContent;
            if (hsv[2] < 0.55f) {
                targetActive = Color.HSVToColor(new float[]{hsv[0], Math.max(0.14f, Math.min(0.68f, hsv[1] * 1.05f)), Math.min(0.88f, Math.max(hsv[2] + 0.14f, 0.34f))});
                targetContent = Color.HSVToColor(new float[]{hsv[0], Math.max(0.06f, Math.min(0.24f, hsv[1] * 0.32f)), 0.96f});
            } else {
                targetActive = Color.HSVToColor(new float[]{hsv[0], Math.max(0.18f, Math.min(0.55f, hsv[1] * 1.15f)), Math.max(0.25f, hsv[2] - 0.14f)});
                targetContent = Color.HSVToColor(new float[]{hsv[0], Math.max(0.35f, Math.min(0.75f, hsv[1] * 0.85f)), 0.18f});
            }
            int targetSearchBg = M3NavigationFilter.prefInvertSearch
                    ? targetContent
                    : (searchSelected ? targetActive : targetContainer);

            currentContainerColor = M3NavigationFilter.blendArgb(currentContainerColor, targetContainer, 0.35f);
            currentActiveContainerColor = M3NavigationFilter.blendArgb(currentActiveContainerColor, targetActive, 0.35f);
            currentContentColor = M3NavigationFilter.blendArgb(currentContentColor, targetContent, 0.35f);
            currentSearchBgColor = M3NavigationFilter.blendArgb(currentSearchBgColor, targetSearchBg, 0.35f);

            int barFillAlpha = Math.round(255f * (Math.max(20, Math.min(100, M3NavigationFilter.prefBarOpacityPct)) / 100f));
            int searchFillAlpha = Math.round(255f * (Math.max(20, Math.min(100, M3NavigationFilter.prefSearchOpacityPct)) / 100f));

            containerPaint.setColor(M3NavigationFilter.withAlpha(currentContainerColor, barFillAlpha));
            activeContainerPaint.setColor(M3NavigationFilter.withAlpha(currentActiveContainerColor, barFillAlpha));
            searchContainerPaint.setColor(M3NavigationFilter.withAlpha(currentSearchBgColor, searchFillAlpha));
            fallbackPlusPaint.setColor(currentContentColor);
            playIconPaint.setColor(currentContentColor);
            idleTitlePaint.setColor(currentContentColor);
            idleArtistPaint.setColor(M3NavigationFilter.withAlpha(currentContentColor, 190));
        }

        boolean isTouchOnVisibleCapsule(float rawX, float rawY) {
            if (getVisibility() != VISIBLE || !isMinimizedState) return false;
            getLocationOnScreen(selfLoc);
            float lx = rawX - selfLoc[0], ly = rawY - selfLoc[1];
            if (searchAlpha > 0.35f && searchRect.contains(lx, ly)) return true;
            if (barAlpha > 0.35f) {
                return homeRect.contains(lx, ly) || libRect.contains(lx, ly) || miniRect.contains(lx, ly);
            }
            return false;
        }

        void updateState(
                @Nullable Drawable homeIcon,
                @Nullable Drawable searchIcon,
                @Nullable Drawable libIcon,
                @Nullable Drawable libActionIcon,
                boolean useLibAction,
                boolean isHomeSelected,
                boolean isSearchSelected,
                boolean isLibSelected,
                boolean isNativeMiniVisible,
                String lastTitle,
                String lastArtist,
                boolean isMinimized,
                float homeL, float homeT, float homeR, float homeB,
                float miniL, float miniT, float miniR, float miniB,
                float libL, float libT, float libR, float libB,
                float searchL, float searchT, float searchR, float searchB,
                float bAlpha,
                float sAlpha,
                boolean blurUpdated
        ) {
            String nextTitle = TextUtils.isEmpty(lastTitle) ? M3NavigationFilter.DEFAULT_FALLBACK_TITLE : lastTitle;
            String nextArtist = (lastArtist != null) ? lastArtist : "";

            boolean changed = blurUpdated
                    || Math.abs(this.barAlpha - bAlpha) > 0.002f
                    || Math.abs(this.searchAlpha - sAlpha) > 0.002f
                    || this.nativeMiniVisible != isNativeMiniVisible
                    || !TextUtils.equals(this.fallbackTitle, nextTitle)
                    || !TextUtils.equals(this.fallbackArtist, nextArtist)
                    || this.useLibraryActionInRightSlot != useLibAction
                    || this.isMinimizedState != isMinimized
                    || this.homeSelected != isHomeSelected
                    || this.searchSelected != isSearchSelected
                    || this.libSelected != isLibSelected
                    || rectChanged(homeRect, homeL, homeT, homeR, homeB)
                    || rectChanged(miniRect, miniL, miniT, miniR, miniB)
                    || rectChanged(libRect, libL, libT, libR, libB)
                    || rectChanged(searchRect, searchL, searchT, searchR, searchB)
                    || containerPaint.getColor() != lastContainerPaintColor
                    || activeContainerPaint.getColor() != lastActiveContainerPaintColor
                    || searchContainerPaint.getColor() != lastSearchContainerPaintColor
                    || M3NavigationFilter.prefBarOuterRoundnessPct != lastOuterRoundnessPct
                    || M3NavigationFilter.prefBarInnerRoundnessPct != lastInnerRoundnessPct;

            this.barAlpha = bAlpha;
            this.searchAlpha = sAlpha;
            this.nativeMiniVisible = isNativeMiniVisible;
            this.fallbackTitle = nextTitle;
            this.fallbackArtist = nextArtist;
            this.useLibraryActionInRightSlot = useLibAction;
            this.isMinimizedState = isMinimized;
            this.homeSelected = isHomeSelected;
            this.searchSelected = isSearchSelected;
            this.libSelected = isLibSelected;
            lastContainerPaintColor = containerPaint.getColor();
            lastActiveContainerPaintColor = activeContainerPaint.getColor();
            lastSearchContainerPaintColor = searchContainerPaint.getColor();
            lastOuterRoundnessPct = M3NavigationFilter.prefBarOuterRoundnessPct;
            lastInnerRoundnessPct = M3NavigationFilter.prefBarInnerRoundnessPct;

            int searchIconTint = M3NavigationFilter.prefInvertSearch ? currentContainerColor : currentContentColor;
            if (homeIcon != cachedHomeIconSrc || currentContentColor != cachedHomeIconTint) {
                cachedHomeIconSrc = homeIcon;
                cachedHomeIconTint = currentContentColor;
                homeIconDrawable = cloneAndTint(homeIcon, currentContentColor);
                changed = true;
            }
            if (searchIcon != cachedSearchIconSrc || searchIconTint != cachedSearchIconTint) {
                cachedSearchIconSrc = searchIcon;
                cachedSearchIconTint = searchIconTint;
                searchIconDrawable = cloneAndTint(searchIcon, searchIconTint);
                changed = true;
            }
            if (libIcon != cachedLibIconSrc || currentContentColor != cachedLibIconTint) {
                cachedLibIconSrc = libIcon;
                cachedLibIconTint = currentContentColor;
                libIconDrawable = cloneAndTint(libIcon, currentContentColor);
                changed = true;
            }
            if (libActionIcon != cachedLibActionIconSrc || currentContentColor != cachedLibActionIconTint) {
                cachedLibActionIconSrc = libActionIcon;
                cachedLibActionIconTint = currentContentColor;
                libActionIconDrawable = cloneAndTint(libActionIcon, currentContentColor);
                changed = true;
            }

            homeRect.set(homeL, homeT, homeR, homeB);
            miniRect.set(miniL, miniT, miniR, miniB);
            libRect.set(libL, libT, libR, libB);
            searchRect.set(searchL, searchT, searchR, searchB);
            if (changed) {
                invalidate();
            }
        }

        private static boolean rectChanged(RectF r, float l, float t, float ri, float b) {
            return Math.abs(r.left - l) > 0.5f || Math.abs(r.top - t) > 0.5f
                    || Math.abs(r.right - ri) > 0.5f || Math.abs(r.bottom - b) > 0.5f;
        }

        @Nullable
        private static Drawable cloneAndTint(@Nullable Drawable src, int tintColor) {
            if (src == null) return null;
            Drawable d = (src.getConstantState() != null)
                    ? src.getConstantState().newDrawable().mutate()
                    : src.mutate();
            d.setTint(tintColor);
            d.setAlpha(255);
            return d;
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (M3NavigationFilter.isForwardingMiniTouch) return false;
            int action = event.getActionMasked();
            if (activeTouchTarget == TARGET_NONE
                    && (getVisibility() != VISIBLE || getAlpha() <= 0.01f || !isMinimizedState)) {
                return false;
            }
            float x = event.getX(), y = event.getY();

            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    downX = event.getRawX();
                    downY = event.getRawY();
                    miniDownTimeMs = event.getDownTime();
                    activeTouchTarget = TARGET_NONE;
                    miniGestureMode = MINI_GESTURE_PENDING;
                    if (searchAlpha > 0.35f && searchRect.contains(x, y)) {
                        activeTouchTarget = TARGET_SEARCH;
                        return true;
                    }
                    if (barAlpha > 0.35f) {
                        if (homeRect.contains(x, y)) { activeTouchTarget = TARGET_HOME; return true; }
                        if (libRect.contains(x, y)) { activeTouchTarget = TARGET_LIBRARY; return true; }
                        if (miniRect.contains(x, y)) {
                            activeTouchTarget = nativeMiniVisible ? TARGET_NATIVE_MINI : TARGET_IDLE_MINI;
                            return true;
                        }
                    }
                    return false;

                case MotionEvent.ACTION_MOVE:
                    if (activeTouchTarget == TARGET_NATIVE_MINI) {
                        float dx = event.getRawX() - downX;
                        float dy = event.getRawY() - downY;
                        if (miniGestureMode == MINI_GESTURE_PENDING) {
                            if (Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy)) {
                                miniGestureMode = MINI_GESTURE_HORIZONTAL;
                                M3NavigationFilter.dispatchNativeMiniHorizontalSwipe(
                                        event, miniDownTimeMs, downX, downY, true);
                            } else if (Math.abs(dy) > touchSlop && Math.abs(dy) >= Math.abs(dx)) {
                                miniGestureMode = MINI_GESTURE_VERTICAL;
                                M3NavigationFilter.dispatchNativeMiniVerticalDrag(
                                        event, miniDownTimeMs, downX, downY, true);
                            }
                        } else if (miniGestureMode == MINI_GESTURE_HORIZONTAL) {
                            M3NavigationFilter.dispatchNativeMiniHorizontalSwipe(
                                    event, miniDownTimeMs, downX, downY, false);
                        } else if (miniGestureMode == MINI_GESTURE_VERTICAL) {
                            M3NavigationFilter.dispatchNativeMiniVerticalDrag(
                                    event, miniDownTimeMs, downX, downY, false);
                        }
                        return true;
                    }
                    return activeTouchTarget != TARGET_NONE;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    int target = activeTouchTarget;
                    int gesture = miniGestureMode;
                    activeTouchTarget = TARGET_NONE;
                    miniGestureMode = MINI_GESTURE_PENDING;
                    if (target == TARGET_NONE) return false;
                    if (target == TARGET_NATIVE_MINI) {
                        if (gesture == MINI_GESTURE_HORIZONTAL) {
                            M3NavigationFilter.dispatchNativeMiniHorizontalSwipe(
                                    event, miniDownTimeMs, downX, downY, false);
                        } else if (gesture == MINI_GESTURE_VERTICAL) {
                            M3NavigationFilter.dispatchNativeMiniVerticalDrag(
                                    event, miniDownTimeMs, downX, downY, false);
                        } else if (action == MotionEvent.ACTION_UP) {
                            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                            M3NavigationFilter.handleNativeMiniTap(event.getRawX(), event.getRawY());
                        }
                        M3NavigationFilter.resetNativeMiniGestureState();
                        return true;
                    }
                    boolean isTap = action == MotionEvent.ACTION_UP
                            && Math.hypot(event.getRawX() - downX, event.getRawY() - downY) < touchSlop * 1.5f;
                    if (isTap) {
                        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        if (target == TARGET_HOME) {
                            View tab = M3NavigationFilter.homeTabRef.get();
                            if (tab != null) tab.performClick();
                        } else if (target == TARGET_SEARCH) {
                            M3NavigationFilter.triggerNativeSearchClick(getRootView());
                        } else if (target == TARGET_LIBRARY) {
                            View fab = M3NavigationFilter.activeLibraryActionFabRef.get();
                            if (useLibraryActionInRightSlot && fab != null) fab.performClick();
                            else {
                                View tab = M3NavigationFilter.libraryTabRef.get();
                                if (tab != null) tab.performClick();
                            }
                        } else if (target == TARGET_IDLE_MINI) {
                            M3NavigationFilter.dispatchMediaPlayKey(getContext());
                        }
                    }
                    return true;
            }
            return false;
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            float barH = !homeRect.isEmpty() ? homeRect.height()
                    : (!libRect.isEmpty() ? libRect.height() : miniRect.height());
            float rOuter = M3NavigationFilter.resolveBarOuterCornerPx(barH);
            float rInner = M3NavigationFilter.resolveBarInnerCornerPx(barH);

            if (barAlpha > 0.01f) {
                int save = canvas.save();
                if (barAlpha < 0.99f) {
                    canvas.saveLayerAlpha(0, Math.max(0, homeRect.top - 4), getWidth(), getHeight(), Math.round(255 * barAlpha));
                }
                if (!homeRect.isEmpty()) {
                    drawSegment(canvas, homeRect, rOuter, rInner, rInner, rOuter, homeSelected ? activeContainerPaint : containerPaint);
                    float homeOpticalDx = computeOpticalCenterOffsetX(homeRect.width(), homeRect.height(), rOuter, rInner);
                    drawCenteredIcon(canvas, homeRect, homeIconDrawable, 24f, homeOpticalDx);
                }
                if (!nativeMiniVisible && !miniRect.isEmpty()) {
                    drawSegment(canvas, miniRect, rInner, rInner, rInner, rInner, containerPaint);
                    drawFallbackMiniTrack(canvas, miniRect);
                }
                if (!libRect.isEmpty()) {
                    drawSegment(canvas, libRect, rInner, rOuter, rOuter, rInner, libSelected ? activeContainerPaint : containerPaint);
                    float libOpticalDx = computeOpticalCenterOffsetX(libRect.width(), libRect.height(), rInner, rOuter);
                    if (useLibraryActionInRightSlot) {
                        if (libActionIconDrawable != null) drawCenteredIcon(canvas, libRect, libActionIconDrawable, 24f, libOpticalDx);
                        else drawFallbackPlus(canvas, libRect, libOpticalDx);
                    } else {
                        drawCenteredIcon(canvas, libRect, libIconDrawable, 24f, libOpticalDx);
                    }
                }
                canvas.restoreToCount(save);
            }

            if (searchAlpha > 0.01f && !searchRect.isEmpty()) {
                int save = canvas.save();
                if (searchAlpha < 0.99f) {
                    canvas.saveLayerAlpha(searchRect.left - 4, searchRect.top - 4, searchRect.right + 4, searchRect.bottom + 4, Math.round(255 * searchAlpha));
                }
                drawWavySearchButton(canvas, searchRect, searchContainerPaint);
                drawCenteredIcon(canvas, searchRect, searchIconDrawable, 28.5f, 0f);
                canvas.restoreToCount(save);
            }

            if (M3NavigationFilter.prefRotateSearch && searchAlpha > 0.01f) postInvalidateOnAnimation();
        }

        private void drawFallbackMiniTrack(Canvas canvas, RectF rect) {
            float padL = M3NavigationFilter.dpToPx(14f);
            float playAreaW = M3NavigationFilter.dpToPx(38f);
            float availW = Math.max(M3NavigationFilter.dpToPx(24f), rect.width() - padL - playAreaW);

            CharSequence titleEllip = TextUtils.ellipsize(fallbackTitle, idleTitlePaint, availW, TextUtils.TruncateAt.END);
            boolean hasArtist = !TextUtils.isEmpty(fallbackArtist);

            if (hasArtist) {
                CharSequence artistEllip = TextUtils.ellipsize(fallbackArtist, idleArtistPaint, availW, TextUtils.TruncateAt.END);
                Paint.FontMetrics tfm = idleTitlePaint.getFontMetrics();
                Paint.FontMetrics afm = idleArtistPaint.getFontMetrics();
                float titleH = tfm.descent - tfm.ascent;
                float artistH = afm.descent - afm.ascent;
                float gap = M3NavigationFilter.dpToPx(1.5f);
                float totalH = titleH + gap + artistH;
                float topY = rect.centerY() - totalH * 0.5f;
                canvas.drawText(titleEllip, 0, titleEllip.length(), rect.left + padL, topY - tfm.ascent, idleTitlePaint);
                canvas.drawText(artistEllip, 0, artistEllip.length(), rect.left + padL, topY + titleH + gap - afm.ascent, idleArtistPaint);
            } else {
                Paint.FontMetrics tfm = idleTitlePaint.getFontMetrics();
                float baseY = rect.centerY() - (tfm.ascent + tfm.descent) * 0.5f;
                canvas.drawText(titleEllip, 0, titleEllip.length(), rect.left + padL, baseY, idleTitlePaint);
            }

            // Subtle play triangle on right edge of fallback capsule
            float px = rect.right - playAreaW * 0.5f;
            float py = rect.centerY();
            float r = M3NavigationFilter.dpToPx(6.5f);
            playTrianglePath.reset();
            playTrianglePath.moveTo(px - r * 0.55f, py - r * 0.85f);
            playTrianglePath.lineTo(px + r * 0.95f, py);
            playTrianglePath.lineTo(px - r * 0.55f, py + r * 0.85f);
            playTrianglePath.close();
            canvas.drawPath(playTrianglePath, playIconPaint);
        }

        private void drawClippedBlur(Canvas canvas, Path clipTarget, @Nullable RenderNode blurNode, int blurRadiusDp) {
            if (blurRadiusDp <= 0 || Build.VERSION.SDK_INT < Build.VERSION_CODES.S
                    || blurNode == null || !blurNode.hasDisplayList()
                    || !canvas.isHardwareAccelerated()) return;
            int save = canvas.save();
            canvas.clipPath(clipTarget);
            canvas.translate(0, M3NavigationFilter.sharedBlurTopY);
            float s = M3NavigationFilter.BLUR_DOWNSCALE;
            canvas.scale(s, s);
            canvas.drawRenderNode(blurNode);
            canvas.restoreToCount(save);
        }

        private void drawSegment(Canvas canvas, RectF rect, float tl, float tr, float br, float bl, Paint fillPaint) {
            radii[0] = tl; radii[1] = tl; radii[2] = tr; radii[3] = tr;
            radii[4] = br; radii[5] = br; radii[6] = bl; radii[7] = bl;
            shapePath.reset();
            shapePath.addRoundRect(rect, radii, Path.Direction.CW);
            drawClippedBlur(canvas, shapePath, M3NavigationFilter.sharedBackdropBlurNode, M3NavigationFilter.prefBlurRadiusDp);
            canvas.drawPath(shapePath, fillPaint);
        }

        private void drawWavySearchButton(Canvas canvas, RectF rect, Paint fillPaint) {
            float cx = rect.centerX(), cy = rect.centerY();
            float outerR = Math.min(rect.width(), rect.height()) * 0.5f;
            float lobeFrac = Math.max(0f, Math.min(0.12f, M3NavigationFilter.prefSearchLobePermille / 1000f));
            float baseR = outerR * (1f - lobeFrac), amp = outerR * lobeFrac;
            long periodMs = Math.max(5000L, M3NavigationFilter.prefSearchRotationSec * 1000L);
            double rot = M3NavigationFilter.prefRotateSearch
                    ? (2.0 * Math.PI * (SystemClock.uptimeMillis() % periodMs)) / (double) periodMs : 0.0;

            wavyCirclePath.reset();
            for (int i = 0; i <= M3NavigationFilter.WAVY_CIRCLE_STEPS; i++) {
                double theta = (2.0 * Math.PI * i) / M3NavigationFilter.WAVY_CIRCLE_STEPS;
                float r = baseR + (float) Math.cos(M3NavigationFilter.WAVY_CIRCLE_LOBES * (theta - rot)) * amp;
                float px = cx + r * (float) Math.cos(theta);
                float py = cy + r * (float) Math.sin(theta);
                if (i == 0) wavyCirclePath.moveTo(px, py); else wavyCirclePath.lineTo(px, py);
            }
            wavyCirclePath.close();
            drawClippedBlur(canvas, wavyCirclePath, M3NavigationFilter.resolveSearchBlurNode(), M3NavigationFilter.prefSearchBlurRadiusDp);
            canvas.drawPath(wavyCirclePath, fillPaint);
        }

        /**
         * Horizontal area centroid offset relative to rect.centerX() for a rounded rectangle with
         * left corner radius rLeft and right corner radius rRight. Shifts icons away from rounder
         * outer edges so visual clearance feels balanced on all sides (0 when corners are equal).
         */
        static float computeOpticalCenterOffsetX(float width, float height, float rLeft, float rRight) {
            if (width <= 0f || height <= 0f) return 0f;
            float maxR = Math.min(width, height) * 0.5f;
            float rl = Math.max(0f, Math.min(maxR, rLeft));
            float rr = Math.max(0f, Math.min(maxR, rRight));
            if (rl + rr > width) {
                float scale = width / (rl + rr);
                rl *= scale;
                rr *= scale;
            }
            final float kArea = 0.21460184f; // 1 - pi/4
            final float kDist = 0.22338688f; // (5/6 - pi/4) / (1 - pi/4)
            float cutAreaL = 2f * kArea * rl * rl;
            float cutAreaR = 2f * kArea * rr * rr;
            float shapeArea = width * height - cutAreaL - cutAreaR;
            if (shapeArea <= 1e-3f) return 0f;
            float halfW = width * 0.5f;
            return (cutAreaL * (halfW - kDist * rl) - cutAreaR * (halfW - kDist * rr)) / shapeArea;
        }

        private void drawCenteredIcon(Canvas canvas, RectF rect, @Nullable Drawable icon, float sizeDp, float offsetX) {
            if (icon == null) return;
            int sz = Math.round(M3NavigationFilter.dpToPx(sizeDp));
            int cx = Math.round(rect.centerX() + offsetX);
            int cy = Math.round(rect.centerY());
            int left = cx - sz / 2;
            int top = cy - sz / 2;
            icon.setBounds(left, top, left + sz, top + sz);
            icon.draw(canvas);
        }

        private void drawFallbackPlus(Canvas canvas, RectF rect, float offsetX) {
            float cx = rect.centerX() + offsetX, cy = rect.centerY(), arm = M3NavigationFilter.dpToPx(8f);
            canvas.drawLine(cx - arm, cy, cx + arm, cy, fallbackPlusPaint);
            canvas.drawLine(cx, cy - arm, cx, cy + arm, fallbackPlusPaint);
        }
    }

    static final class PassiveScrollCallback implements Window.Callback {
        private final Window.Callback delegate;
        private final float scrollTriggerPx;
        private float anchorX, anchorY;
        private boolean tracking;

        PassiveScrollCallback(Window.Callback delegate) {
            this.delegate = delegate;
            this.scrollTriggerPx = M3NavigationFilter.dpToPx(M3NavigationFilter.SCROLL_TRIGGER_DP);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            if (event != null) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
                    M3NavigationFilter.isTouchDown = true;
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    M3NavigationFilter.isTouchDown = false;
                }
            }
            if (event == null || !M3NavigationFilter.prefEnabled || !M3NavigationFilter.isAutoHideEnabled()) {
                return delegate.dispatchTouchEvent(event);
            }
            M3NavCapsulesView overlay = M3NavigationFilter.overlayViewRef.get();
            boolean canTrack = overlay != null && overlay.getVisibility() == View.VISIBLE && overlay.isMinimizedState;

            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    anchorX = event.getRawX();
                    anchorY = event.getRawY();
                    tracking = canTrack && !overlay.isTouchOnVisibleCapsule(anchorX, anchorY);
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (tracking && canTrack) {
                        float dy = anchorY - event.getRawY();
                        float dx = event.getRawX() - anchorX;
                        long now = SystemClock.uptimeMillis();
                        if (Math.abs(dy) >= scrollTriggerPx * 0.35f && Math.abs(dy) > Math.abs(dx)) {
                            M3NavigationFilter.lastScrollActivityMs = now;
                        }
                        if (Math.abs(dy) >= scrollTriggerPx && Math.abs(dy) > Math.abs(dx) * 1.25f) {
                            if (now - M3NavigationFilter.lastScrollToggleTimeMs >= M3NavigationFilter.SCROLL_COOLDOWN_MS) {
                                if (dy > 0 && !M3NavigationFilter.isScrollHidden) {
                                    M3NavigationFilter.animateScrollHidden(true);
                                } else if (dy < 0 && M3NavigationFilter.isScrollHidden) {
                                    M3NavigationFilter.animateScrollHidden(false);
                                }
                            }
                            anchorX = event.getRawX();
                            anchorY = event.getRawY();
                        }
                    }
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    tracking = false;
                    break;
            }
            return delegate.dispatchTouchEvent(event);
        }

        @Override public boolean dispatchKeyEvent(KeyEvent e) { return delegate.dispatchKeyEvent(e); }
        @Override public boolean dispatchKeyShortcutEvent(KeyEvent e) { return delegate.dispatchKeyShortcutEvent(e); }
        @Override public boolean dispatchTrackballEvent(MotionEvent e) { return delegate.dispatchTrackballEvent(e); }
        @Override public boolean dispatchGenericMotionEvent(MotionEvent e) { return delegate.dispatchGenericMotionEvent(e); }
        @Override public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent e) { return delegate.dispatchPopulateAccessibilityEvent(e); }
        @Override public View onCreatePanelView(int id) { return delegate.onCreatePanelView(id); }
        @Override public boolean onCreatePanelMenu(int id, Menu m) { return delegate.onCreatePanelMenu(id, m); }
        @Override public boolean onPreparePanel(int id, View v, Menu m) { return delegate.onPreparePanel(id, v, m); }
        @Override public boolean onMenuOpened(int id, Menu m) { return delegate.onMenuOpened(id, m); }
        @Override public boolean onMenuItemSelected(int id, MenuItem item) { return delegate.onMenuItemSelected(id, item); }
        @Override public void onWindowAttributesChanged(WindowManager.LayoutParams a) { delegate.onWindowAttributesChanged(a); }
        @Override public void onContentChanged() { delegate.onContentChanged(); }
        @Override
        public void onWindowFocusChanged(boolean f) {
            if (!f) {
                M3NavigationFilter.isTouchDown = false;
            }
            delegate.onWindowFocusChanged(f);
        }
        @Override public void onAttachedToWindow() { delegate.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() { delegate.onDetachedFromWindow(); }
        @Override public void onPanelClosed(int id, Menu m) { delegate.onPanelClosed(id, m); }
        @Override public boolean onSearchRequested() { return delegate.onSearchRequested(); }
        @Override public boolean onSearchRequested(SearchEvent e) { return delegate.onSearchRequested(e); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback cb) { return delegate.onWindowStartingActionMode(cb); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback cb, int t) { return delegate.onWindowStartingActionMode(cb, t); }
        @Override public void onActionModeStarted(ActionMode m) { delegate.onActionModeStarted(m); }
        @Override public void onActionModeFinished(ActionMode m) { delegate.onActionModeFinished(m); }
    }
}
