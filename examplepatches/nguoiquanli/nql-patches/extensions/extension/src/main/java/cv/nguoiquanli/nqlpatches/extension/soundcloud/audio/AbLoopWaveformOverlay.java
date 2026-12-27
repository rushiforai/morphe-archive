package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.WeakHashMap;

/**
 * Interactive DAW-style A-B Loop markers & tight waveform-band highlight attached inside WaveformView.
 * - Un-squashes A/B pill badges, pointers, letters & tooltip when Lyrics compresses waveformContainer.
 * - Guards against single-frame scrollX/translationX double-counting jumps during resync ticks.
 * - Dragging works ONLY by grabbing the A or B flag badge itself.
 * - Clamps waveform scrolling strictly within [A, B] when "Play only A–B" is enabled.
 */
public final class AbLoopWaveformOverlay extends View {

    private static final String TAG = "morphe_ab_waveform_overlay";
    private static final int ACCENT = 0xFFFF6214;

    private static final WeakHashMap<View, AbLoopWaveformOverlay> OVERLAYS = new WeakHashMap<>();
    private static final WeakHashMap<View, Long> PAGE_DURATIONS = new WeakHashMap<>();
    private static final WeakHashMap<View, String> PAGE_URNS = new WeakHashMap<>();
    private static volatile WeakReference<View> lastSelectedPageRef = new WeakReference<>(null);

    private static final Paint GRAY_LAYER_PAINT = new Paint();
    private static volatile int idWaveformProgress;
    private static volatile int idWaveformLeft;
    private static volatile int idDragViewHolder;
    private static volatile int idDragView;
    private static volatile int idTrackPageWaveform;
    private static volatile boolean idsResolved;

    static {
        ColorMatrix cm = new ColorMatrix();
        cm.setSaturation(0f);
        float[] m = cm.getArray();
        for (int i = 0; i < 15; i++) m[i] *= 0.55f;
        GRAY_LAYER_PAINT.setColorFilter(new ColorMatrixColorFilter(cm));
        GRAY_LAYER_PAINT.setAlpha(145);
    }

    private final View waveformView;
    private final float density;

    private final Paint bandFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bracketPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lineHaloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tipBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tipStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF badgeRectA = new RectF();
    private final RectF badgeRectB = new RectF();
    private final RectF drawBadgeRect = new RectF();
    private final RectF hitRect = new RectF();
    private final RectF tipRect = new RectF();
    private final Path tipPath = new Path();

    private boolean isCurrentPage;
    private long pageDurationMs;
    private String pageUrn;
    private float bandTop;
    private float bandBottom;

    private int draggingHandle; // 0 = none, 1 = A, 2 = B
    private float lastScrollKey = Float.NaN;
    private float lastParentScaleY = 1f;
    private float lastParentInvY = 1f;
    private int lastRawScrollX = Integer.MIN_VALUE;
    private float lastRawTx = 0f;
    private long lastDrawnA = Long.MIN_VALUE;
    private long lastDrawnB = Long.MIN_VALUE;
    private boolean lastLoopOnly;
    private boolean lastEnabled;

    private final ViewTreeObserver.OnPreDrawListener scrollTracker = () -> {
        syncIfScrollChanged();
        return true;
    };

    private AbLoopWaveformOverlay(View waveformView) {
        super(waveformView.getContext());
        this.waveformView = waveformView;
        this.density = waveformView.getResources().getDisplayMetrics().density;
        setTag(TAG);

        bandFillPaint.setStyle(Paint.Style.FILL);
        bandFillPaint.setColor(0x20FF6214);

        bracketPaint.setStyle(Paint.Style.STROKE);
        bracketPaint.setStrokeWidth(1.6f * density);
        bracketPaint.setColor(ACCENT);

        lineHaloPaint.setStyle(Paint.Style.STROKE);
        lineHaloPaint.setStrokeWidth(3.4f * density);
        lineHaloPaint.setColor(0x70000000);

        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(1.8f * density);
        linePaint.setColor(ACCENT);

        badgeBgPaint.setStyle(Paint.Style.FILL);
        badgeBgPaint.setColor(ACCENT);

        badgeStrokePaint.setStyle(Paint.Style.STROKE);
        badgeStrokePaint.setStrokeWidth(1.1f * density);
        badgeStrokePaint.setColor(0xB8000000);

        badgeTextPaint.setColor(0xFFFFFFFF);
        badgeTextPaint.setTextAlign(Paint.Align.CENTER);
        badgeTextPaint.setTypeface(Typeface.DEFAULT_BOLD);
        badgeTextPaint.setTextSize(11f * density);

        tipBgPaint.setStyle(Paint.Style.FILL);
        tipBgPaint.setColor(0xEE141418);

        tipStrokePaint.setStyle(Paint.Style.STROKE);
        tipStrokePaint.setStrokeWidth(1.0f * density);
        tipStrokePaint.setColor(0xB8FF6214);

        setHapticFeedbackEnabled(true);
    }

    private static void ensureIds(Context ctx) {
        if (idsResolved || ctx == null) return;
        String pkg = ctx.getPackageName();
        idTrackPageWaveform = ctx.getResources().getIdentifier("track_page_waveform", "id", pkg);
        idWaveformProgress = ctx.getResources().getIdentifier("waveform_progress", "id", pkg);
        idWaveformLeft = ctx.getResources().getIdentifier("waveform_left", "id", pkg);
        idDragViewHolder = ctx.getResources().getIdentifier("drag_view_holder", "id", pkg);
        idDragView = ctx.getResources().getIdentifier("drag_view", "id", pkg);
        idsResolved = true;
    }

    // ------------------------------------------------------------ Attachment

    public static void attachToPage(View pageView, boolean isCurrent, long durationMs, String urn) {
        if (pageView == null) return;
        ensureIds(pageView.getContext());
        if (idTrackPageWaveform == 0) return;

        if (durationMs > 0L) {
            PAGE_DURATIONS.put(pageView, durationMs);
            if (isCurrent) AbLoopController.onTrackDurationKnown(durationMs);
        }
        if (urn != null && !urn.isEmpty()) {
            PAGE_URNS.put(pageView, urn);
        }

        if (pageView == lastSelectedPageRef.get()) {
            isCurrent = true;
        }

        View wf = pageView.findViewById(idTrackPageWaveform);
        if (!(wf instanceof ViewGroup)) return;

        AbLoopWaveformOverlay overlay = OVERLAYS.get(wf);
        if (overlay == null) {
            View existing = wf.findViewWithTag(TAG);
            if (existing instanceof AbLoopWaveformOverlay) {
                overlay = (AbLoopWaveformOverlay) existing;
            } else {
                overlay = new AbLoopWaveformOverlay(wf);
                ((ViewGroup) wf).addView(overlay, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            }
            OVERLAYS.put(wf, overlay);
        }
        overlay.isCurrentPage = isCurrent;
        if (durationMs > 0L) overlay.pageDurationMs = durationMs;
        if (urn != null && !urn.isEmpty()) overlay.pageUrn = urn;
        overlay.invalidate();
        wf.invalidate();
    }

    public static void onPageSelected(View pageView) {
        if (pageView == null) return;
        ensureIds(pageView.getContext());
        lastSelectedPageRef = new WeakReference<>(pageView);

        Long dur = PAGE_DURATIONS.get(pageView);
        String urn = PAGE_URNS.get(pageView);
        if (dur != null && dur > 0L) {
            AbLoopController.onTrackDurationKnown(dur);
        }

        attachToPage(pageView, true, dur != null ? dur : 0L, urn);

        View wf = idTrackPageWaveform != 0 ? pageView.findViewById(idTrackPageWaveform) : null;
        for (AbLoopWaveformOverlay ov : OVERLAYS.values()) {
            if (ov != null) {
                ov.isCurrentPage = (ov.waveformView == wf);
                ov.invalidate();
                ov.waveformView.invalidate();
            }
        }
    }

    public static void onPageDeselected(View pageView) {
        if (pageView == null || idTrackPageWaveform == 0) return;
        if (lastSelectedPageRef.get() == pageView) {
            lastSelectedPageRef.clear();
        }
        View wf = pageView.findViewById(idTrackPageWaveform);
        AbLoopWaveformOverlay ov = wf != null ? OVERLAYS.get(wf) : null;
        if (ov != null) {
            ov.isCurrentPage = false;
            ov.invalidate();
            wf.invalidate();
        }
    }

    public static void notifyLoopJumpedTo(long targetMs) {
        for (AbLoopWaveformOverlay ov : OVERLAYS.values()) {
            if (ov == null || !ov.isActiveForCurrentTrack()) continue;
            ov.lastRawScrollX = Integer.MIN_VALUE;
            ov.lastRawTx = 0f;
            ov.lastScrollKey = Float.NaN;

            long dur = ov.resolveDurationMs();
            float playable = ov.resolvePlayableWidth();
            if (idDragViewHolder != 0 && dur > 0L && playable > 0f) {
                View sv = ov.waveformView.findViewById(idDragViewHolder);
                if (sv != null) {
                    int targetScroll = (int) Math.round((Math.max(0L, Math.min(dur, targetMs)) / (double) dur) * playable);
                    sv.setTranslationX(0f);
                    sv.scrollTo(targetScroll, 0);
                }
            }
            ov.invalidate();
            ov.waveformView.invalidate();
        }
    }

    public static void refreshAll() {
        for (AbLoopWaveformOverlay ov : OVERLAYS.values()) {
            if (ov != null) {
                ov.lastScrollKey = Float.NaN;
                ov.invalidate();
                ov.waveformView.invalidate();
            }
        }
    }

    private boolean isActiveForCurrentTrack() {
        if (isCurrentPage) return true;
        String activeUrn = AudioProfileStore.getCurrentTrackUrn();
        return activeUrn != null && !activeUrn.isEmpty()
                && activeUrn.equals(pageUrn)
                && waveformView.isShown();
    }

    // ------------------------------------------------------------ Grayscale masking

    public static boolean shouldGrayMaskChild(View wfView, Canvas canvas, View child) {
        if (wfView == null || canvas == null || child == null) return false;
        ensureIds(wfView.getContext());
        AbLoopWaveformOverlay ov = OVERLAYS.get(wfView);
        if (ov == null || child == ov) return false;
        if (idDragViewHolder != 0 && child.getId() == idDragViewHolder) return false;
        if (!ov.isActiveForCurrentTrack()) return false;
        AudioSettingsSnapshot s = AudioProfileStore.getActiveSettings();
        return s.isAbLoopActive() && s.abLoopOnly && ov.resolveDurationMs() > 0L && ov.resolvePlayableWidth() > 0f;
    }

    public static void clipInsideRange(View wfView, Canvas canvas) {
        AbLoopWaveformOverlay ov = OVERLAYS.get(wfView);
        if (ov == null) return;
        AudioSettingsSnapshot s = AudioProfileStore.getActiveSettings();
        float xA = ov.timeToX(s.abPointAMs);
        float xB = ov.timeToX(s.abPointBMs);
        float left = Math.max(0f, Math.min(xA, xB));
        float right = Math.min(wfView.getWidth(), Math.max(xA, xB));
        canvas.clipRect(left, 0f, right, wfView.getHeight());
    }

    public static int saveGrayLayer(View wfView, Canvas canvas, boolean leftSide) {
        AbLoopWaveformOverlay ov = OVERLAYS.get(wfView);
        if (ov == null) return -1;
        AudioSettingsSnapshot s = AudioProfileStore.getActiveSettings();
        float w = wfView.getWidth();
        float h = wfView.getHeight();
        float xA = ov.timeToX(s.abPointAMs);
        float xB = ov.timeToX(s.abPointBMs);
        float left = leftSide ? 0f : Math.max(0f, Math.min(w, xB));
        float right = leftSide ? Math.max(0f, Math.min(w, xA)) : w;
        if (right - left <= 0.5f) return -1;
        int sc = canvas.saveLayer(left, 0f, right, h, GRAY_LAYER_PAINT);
        if (sc >= 0) {
            canvas.clipRect(left, 0f, right, h);
        }
        return sc;
    }

    // ------------------------------------------------------------ Lifecycle & Scroll Clamping

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnPreDrawListener(scrollTracker);
    }

    @Override
    protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnPreDrawListener(scrollTracker);
        super.onDetachedFromWindow();
    }

    private float readParentScaleY() {
        float sy = 1f;
        ViewParent p = waveformView.getParent();
        int hops = 0;
        while (p instanceof View && hops++ < 5) {
            sy *= ((View) p).getScaleY();
            p = p.getParent();
        }
        return sy < 0.1f ? 0.1f : sy;
    }

    private void syncIfScrollChanged() {
        if (!isActiveForCurrentTrack()) return;
        AudioSettingsSnapshot s = AudioProfileStore.getActiveSettings();

        if (s.isAbLoopActive() && s.abLoopOnly && draggingHandle == 0) {
            clampWaveformScrollIfNeeded(s);
        }

        float pScaleY = readParentScaleY();
        boolean show = s.abLoopEnabled && (s.abPointAMs >= 0L || s.abPointBMs >= 0L);
        float scrollKey = show ? readEffectiveScrollX() : Float.NaN;
        if (Float.compare(scrollKey, lastScrollKey) != 0
                || Math.abs(pScaleY - lastParentScaleY) > 0.005f
                || lastDrawnA != s.abPointAMs
                || lastDrawnB != s.abPointBMs
                || lastLoopOnly != s.abLoopOnly
                || lastEnabled != s.abLoopEnabled) {
            lastScrollKey = scrollKey;
            lastParentScaleY = pScaleY;
            lastDrawnA = s.abPointAMs;
            lastDrawnB = s.abPointBMs;
            lastLoopOnly = s.abLoopOnly;
            lastEnabled = s.abLoopEnabled;
            invalidate();
            waveformView.invalidate();
        }
    }

    private void clampWaveformScrollIfNeeded(AudioSettingsSnapshot s) {
        if (idDragViewHolder == 0) return;
        long dur = resolveDurationMs();
        float playable = resolvePlayableWidth();
        if (dur <= 0L || playable <= 0f) return;

        View sv = waveformView.findViewById(idDragViewHolder);
        if (sv == null) return;

        int minScroll = (int) Math.floor((s.abPointAMs / (double) dur) * playable);
        int maxScroll = (int) Math.ceil((s.abPointBMs / (double) dur) * playable);
        if (maxScroll < minScroll) maxScroll = minScroll;

        int cur = sv.getScrollX();
        if (cur < minScroll) {
            sv.setTranslationX(0f);
            sv.scrollTo(minScroll, 0);
        } else if (cur > maxScroll) {
            sv.setTranslationX(0f);
            sv.scrollTo(maxScroll, 0);
        }
    }

    // ------------------------------------------------------------ Tight Waveform Band Bounds & Drawing

    private void computeWaveformBand() {
        int h = getHeight();
        bandTop = 0f;
        bandBottom = h;
        if (h <= 0) return;

        View progress = idWaveformProgress != 0 ? waveformView.findViewById(idWaveformProgress) : null;
        View leftWf = idWaveformLeft != 0 ? waveformView.findViewById(idWaveformLeft) : null;

        if (progress != null && progress.getHeight() > 0 && progress.getHeight() < h * 0.55f) {
            bandTop = progress.getTop();
            bandBottom = progress.getBottom();
            return;
        }
        if (leftWf != null && leftWf.getHeight() > 0 && leftWf.getHeight() < h * 0.55f) {
            float topOff = progress != null ? progress.getTop() : 0f;
            bandTop = topOff + leftWf.getTop();
            bandBottom = topOff + leftWf.getBottom();
            return;
        }
        if (leftWf != null && leftWf.getPivotY() > 0f) {
            float py = leftWf.getPivotY();
            if (py > h * 0.50f && py < h) {
                float topOff = (progress != null ? progress.getTop() : 0f) + leftWf.getTop();
                float baseLine = topOff + py;
                bandTop = Math.max(0f, baseLine - 80f * density);
                bandBottom = Math.min(h, baseLine + 40f * density);
                return;
            }
            if (py > 20f * density && py < h * 0.35f) {
                bandBottom = h;
                bandTop = Math.max(0f, h - py * 1.62f);
                return;
            }
        }
        bandBottom = h;
        bandTop = Math.max(0f, h - 122f * density);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        badgeRectA.setEmpty();
        badgeRectB.setEmpty();

        if (!isActiveForCurrentTrack()) return;
        AudioSettingsSnapshot s = AudioProfileStore.getActiveSettings();
        if (!s.abLoopEnabled) return;
        if (s.abPointAMs < 0L && s.abPointBMs < 0L) return;
        if (resolveDurationMs() <= 0L || resolvePlayableWidth() <= 0f) return;

        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        computeWaveformBand();
        float top = bandTop;
        float bottom = bandBottom;
        float parentScaleY = readParentScaleY();
        float invY = 1f / parentScaleY;
        lastParentInvY = invY;

        boolean hasA = s.abPointAMs >= 0L;
        boolean hasB = s.abPointBMs >= 0L;
        float xA = hasA ? timeToX(s.abPointAMs) : -1f;
        float xB = hasB ? timeToX(s.abPointBMs) : -1f;

        // Highlight rectangle & brackets compress naturally along with waveformContainer.scaleY.
        if (hasA && hasB) {
            float l = Math.max(0f, Math.min(xA, xB));
            float r = Math.min(w, Math.max(xA, xB));
            if (r > l) {
                canvas.drawRect(l, top, r, bottom, bandFillPaint);
                canvas.drawLine(l, top, r, top, bracketPaint);
                canvas.drawLine(l, bottom - 0.8f * density, r, bottom - 0.8f * density, bracketPaint);
            }
        }

        float biasA = 0f;
        float biasB = 0f;
        if (hasA && hasB && Math.abs(xB - xA) < 28f * density) {
            float half = (28f * density - Math.abs(xB - xA)) * 0.5f;
            biasA = -half;
            biasB = half;
        }

        if (hasA && draggingHandle != 1) {
            drawMarker(canvas, xA, biasA, top, bottom, invY, "A", s.abPointAMs, false, badgeRectA);
        }
        if (hasB && draggingHandle != 2) {
            drawMarker(canvas, xB, biasB, top, bottom, invY, "B", s.abPointBMs, false, badgeRectB);
        }
        if (hasA && draggingHandle == 1) {
            drawMarker(canvas, xA, biasA, top, bottom, invY, "A", s.abPointAMs, true, badgeRectA);
        }
        if (hasB && draggingHandle == 2) {
            drawMarker(canvas, xB, biasB, top, bottom, invY, "B", s.abPointBMs, true, badgeRectB);
        }
    }

    private void drawMarker(
            Canvas canvas, float x, float badgeBiasX,
            float top, float bottom, float invY,
            String label, long ms, boolean showTip, RectF outLocalHitBadge
    ) {
        int w = getWidth();
        if (x < -30f * density || x > w + 30f * density) return;

        // Vertical marker line compresses with the waveform bars [top..bottom].
        canvas.drawLine(x, top, x, bottom, lineHaloPaint);
        canvas.drawLine(x, top, x, bottom, linePaint);

        float bw = 24f * density;
        float bh = 22f * density;
        float pointerH = 5f * density;
        float halfPtr = 4f * density;

        float bxCenter = x + badgeBiasX;
        float left = Math.max(2f * density, Math.min(w - bw - 2f * density, bxCenter - bw * 0.5f));
        float bBottom = top - pointerH;
        float bTop = bBottom - bh;

        // Store badge hit rect in local pre-scale view coordinates matching MotionEvent.getY().
        float localBottom = top - pointerH * invY;
        float localTop = localBottom - bh * invY;
        outLocalHitBadge.set(left, localTop, left + bw, localBottom);

        // Counter-scale vertically around anchor (x, top) so flag pill, pointer, letters & tooltip stay 1:1.
        canvas.save();
        canvas.scale(1f, invY, x, top);

        drawBadgeRect.set(left, bTop, left + bw, bBottom);

        tipPath.reset();
        float pLeft = Math.max(drawBadgeRect.left + 3f * density, Math.min(drawBadgeRect.right - 3f * density, x) - halfPtr);
        float pRight = Math.min(drawBadgeRect.right - 3f * density, Math.max(drawBadgeRect.left + 3f * density, x) + halfPtr);
        tipPath.moveTo(pLeft, bBottom - 1f * density);
        tipPath.lineTo(pRight, bBottom - 1f * density);
        tipPath.lineTo(x, top);
        tipPath.close();

        canvas.drawPath(tipPath, badgeBgPaint);
        canvas.drawRoundRect(drawBadgeRect, 6f * density, 6f * density, badgeBgPaint);
        canvas.drawRoundRect(drawBadgeRect, 6f * density, 6f * density, badgeStrokePaint);

        Paint.FontMetrics fm = badgeTextPaint.getFontMetrics();
        float textY = drawBadgeRect.centerY() - (fm.ascent + fm.descent) * 0.5f;
        canvas.drawText(label, drawBadgeRect.centerX(), textY, badgeTextPaint);

        if (showTip) {
            String txt = formatTimeCompact(ms);
            float tw = badgeTextPaint.measureText(txt) + 14f * density;
            float th = 22f * density;
            float tx = Math.max(4f * density, Math.min(w - tw - 4f * density, drawBadgeRect.centerX() - tw * 0.5f));
            float ty = drawBadgeRect.top - th - 6f * density;
            tipRect.set(tx, ty, tx + tw, ty + th);
            canvas.drawRoundRect(tipRect, 7f * density, 7f * density, tipBgPaint);
            canvas.drawRoundRect(tipRect, 7f * density, 7f * density, tipStrokePaint);
            canvas.drawText(txt, tipRect.centerX(),
                    tipRect.centerY() - (fm.ascent + fm.descent) * 0.5f, badgeTextPaint);
        }

        canvas.restore();
    }

    // ------------------------------------------------------------ Handle dragging (badge-only)

    private boolean hitsBadge(RectF badge, float x, float y) {
        if (badge.isEmpty()) return false;
        float padX = 6f * density;
        float padY = 6f * density * lastParentInvY;
        hitRect.set(badge.left - padX, badge.top - padY, badge.right + padX, badge.bottom + padY);
        return hitRect.contains(x, y);
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        if (!isActiveForCurrentTrack()) return false;
        AudioSettingsSnapshot s = AudioProfileStore.getActiveSettings();
        if (!s.abLoopEnabled) return false;
        if (s.abPointAMs < 0L && s.abPointBMs < 0L) return false;
        if (resolveDurationMs() <= 0L || resolvePlayableWidth() <= 0f) return false;

        int action = ev.getActionMasked();
        float x = ev.getX();
        float y = ev.getY();

        if (action == MotionEvent.ACTION_DOWN) {
            boolean hitA = hitsBadge(badgeRectA, x, y);
            boolean hitB = hitsBadge(badgeRectB, x, y);
            if (!hitA && !hitB) {
                return false;
            }
            if (hitA && hitB) {
                draggingHandle = Math.abs(x - badgeRectA.centerX()) <= Math.abs(x - badgeRectB.centerX()) ? 1 : 2;
            } else {
                draggingHandle = hitA ? 1 : 2;
            }
            disallowAllParents(true);
            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            invalidate();
            return true;
        }

        if (draggingHandle == 0) return false;

        if (action == MotionEvent.ACTION_MOVE) {
            long newMs = xToTime(x);
            AudioSettingsSnapshot cur = AudioProfileStore.getActiveSettings();
            if (draggingHandle == 1) {
                if (cur.abPointBMs >= 0L && newMs > cur.abPointBMs) {
                    draggingHandle = 2;
                    AbLoopController.setPoints(cur.abPointBMs, newMs);
                } else {
                    AbLoopController.setPointA(newMs);
                }
            } else {
                if (cur.abPointAMs >= 0L && newMs < cur.abPointAMs) {
                    draggingHandle = 1;
                    AbLoopController.setPoints(newMs, cur.abPointAMs);
                } else {
                    AbLoopController.setPointB(newMs);
                }
            }
            invalidate();
            waveformView.invalidate();
            return true;
        }

        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            draggingHandle = 0;
            disallowAllParents(false);
            if (s.abLoopOnly) {
                clampWaveformScrollIfNeeded(AudioProfileStore.getActiveSettings());
            }
            invalidate();
            return true;
        }
        return false;
    }

    private void disallowAllParents(boolean disallow) {
        ViewParent p = getParent();
        int hops = 0;
        while (p != null && hops++ < 8) {
            p.requestDisallowInterceptTouchEvent(disallow);
            p = p.getParent();
        }
    }

    // ------------------------------------------------------------ Coordinate math

    private long resolveDurationMs() {
        long d = AbLoopController.getDurationMs();
        if (d > 0L) return d;
        if (pageDurationMs > 0L) return pageDurationMs;
        Object base = PlaybackBridge.getActiveBaseExo();
        if (base != null) {
            Object exo = PlaybackBridge.getExoPlayerFromBase(base);
            if (exo != null) {
                long exoDur = PlaybackBridge.getExoDuration(exo);
                if (exoDur > 0L) {
                    AbLoopController.onTrackDurationKnown(exoDur);
                    return exoDur;
                }
            }
        }
        return 0L;
    }

    private float readEffectiveScrollX() {
        if (idDragViewHolder == 0) return 0f;
        View sv = waveformView.findViewById(idDragViewHolder);
        if (sv == null) return 0f;
        int sx = sv.getScrollX();
        float tx = sv.getTranslationX();
        // Guard against single-frame double-counting when SoundCloud updates scrollX before resetting translationX.
        if (lastRawScrollX != Integer.MIN_VALUE
                && sx > lastRawScrollX + (int) (8f * density)
                && tx < -4f * density
                && Math.abs(tx - lastRawTx) < 2f * density) {
            lastRawScrollX = sx;
            return sx;
        }
        lastRawScrollX = sx;
        lastRawTx = tx;
        return sx - tx;
    }

    private float resolvePlayableWidth() {
        if (idDragView == 0) return 0f;
        View dv = waveformView.findViewById(idDragView);
        if (dv == null) return 0f;
        return Math.max(0f, dv.getWidth() - waveformView.getWidth());
    }

    private float timeToX(long ms) {
        long dur = resolveDurationMs();
        float playable = resolvePlayableWidth();
        if (dur <= 0L || playable <= 0f) return 0f;
        float wfCenter = waveformView.getWidth() * 0.5f;
        float originX = wfCenter - readEffectiveScrollX();
        return (float) (originX + (ms / (double) dur) * playable);
    }

    private long xToTime(float x) {
        long dur = resolveDurationMs();
        float playable = resolvePlayableWidth();
        if (dur <= 0L || playable <= 0f) return 0L;
        float wfCenter = waveformView.getWidth() * 0.5f;
        float originX = wfCenter - readEffectiveScrollX();
        double frac = (x - originX) / playable;
        if (frac < 0.0) frac = 0.0;
        else if (frac > 1.0) frac = 1.0;
        return Math.round(frac * dur);
    }

    private static String formatTimeCompact(long ms) {
        long mins = ms / 60_000L;
        long secs = (ms % 60_000L) / 1000L;
        long cs = (ms % 1000L) / 10L;
        return String.format(Locale.US, "%d:%02d.%02d", mins, secs, cs);
    }
}