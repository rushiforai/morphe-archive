package app.yydarlinker.aicaptions.overlay;

import app.yydarlinker.caption.contracts.CaptionContracts.Reason;
import app.yydarlinker.aicaptions.CaptionAuxiliaryTimeline;
import app.yydarlinker.aicaptions.CaptionAuxiliaryCue;
import app.yydarlinker.aicaptions.appearance.ResolvedCaptionAppearance;
import app.yydarlinker.aicaptions.CaptionLanguageProfile;
import app.yydarlinker.aicaptions.CaptionCredentialRef;
import app.yydarlinker.aicaptions.CaptionDisplayPage;
import app.yydarlinker.aicaptions.CaptionEventTimeline;
import app.yydarlinker.aicaptions.CaptionLanguageProfile;
import app.yydarlinker.aicaptions.CaptionLinePlan;
import app.yydarlinker.aicaptions.CaptionPresentationBudget;
import app.yydarlinker.aicaptions.CaptionRenderSpec;
import app.yydarlinker.aicaptions.diagnostics.CaptionDiagnostics;
import app.yydarlinker.aicaptions.host.AiCaptionHook;
import app.yydarlinker.aicaptions.host.CaptionActions;
import app.yydarlinker.aicaptions.host.CaptionPlayer;
import app.yydarlinker.aicaptions.host.CaptionSurface;
import app.yydarlinker.aicaptions.host.NativeCaptionBridge;
import app.yydarlinker.aicaptions.settings.AiCaptionConfig;
import app.yydarlinker.aicaptions.settings.CaptionTextResolver;

import android.app.Activity;
import android.content.res.Configuration;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Layout;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.TextView;

import app.yydarlinker.caption.contracts.CaptionContracts;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Draws one caption event in one view. Layout never edits a translation or creates timeline events:
 * the pages come from the application, the player authority decides whether anything may show.
 */
public final class CaptionOverlay {
    private static final CaptionPageExecutor AUXILIARY_LAYOUTS = new CaptionPageExecutor();
    private static List<CaptionAuxiliaryCue> auxiliaryCues = List.of();
    private static String auxiliaryLanguage = "", auxiliaryState = "";
    private static long auxiliaryWakeTime, auxiliarySampleAt = -1, auxiliaryBoundary = -1, auxiliaryMaxSpan;
    private static Runnable firstAuxiliaryPage;
    private static CaptionPresentationBudget auxiliaryBudget;
    private static boolean layoutBilingual;
    private static volatile CaptionPresentationBudget groupingBudget;
    private static final Runnable AUXILIARY_FONT_READY = CaptionOverlay::requestVisualGeometry;
    private static final Runnable PRIMARY_FONT_READY = CaptionOverlay::invalidatePrimaryMeasurement;
    /** What the overlay needs to know about the session that owns the text it shows. */
    public interface RenderGuard {
        boolean isValid();

        default void onApplied() {}

        default boolean sourceOnly() { return false; }

        default boolean onDrawn() { return NativeCaptionBridge.suppressNativeDraw(); }

        default void onDisplayFault(RuntimeException fault) { throw fault; }

        default long displayPosition(long supplied) {
            return supplied;
        }

        default String identity() {
            return "";
        }

        default String session() {
            return "";
        }

        default long windowStart() {
            return -1;
        }

        default long windowEnd() {
            return -1;
        }

        default String blankReason() {
            return "";
        }

        /** Known when the guard was bound; never resolved on the render path. */
        default CaptionCredentialRef credential() {
            return CaptionCredentialRef.NONE;
        }
    }

    /**
     * Adjacent captions change text inside a box that stays up. A finished last page stays visible
     * for a short media time while the engine's next unit (or its hide) arrives, and a shown
     * caption stays while the next unit's pages are laid out off the main thread. Explicit hides,
     * seeks, owner changes and longer pauses still clear the box at once.
     */
    private static final long END_HOLD_MS = 800;

    private static final long SCAN_INTERVAL_MS = 500, DRAG_AFTER_MS = 350;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicLong COMMAND = new AtomicLong();
    private static final CaptionPageExecutor LAYOUTS = new CaptionPageExecutor();

    // ---- The views ----

    private static WeakReference<Activity> activityRef = new WeakReference<>(null);
    private static WeakReference<FrameLayout> hostRef = new WeakReference<>(null),
            anchorRef = new WeakReference<>(null);
    private static WeakReference<TextView> textRef = new WeakReference<>(null);

    // ---- What is to be shown ----

    private static RenderGuard currentGuard;
    /** Event, plan and invalidation state owned by the UI thread. */
    private static final class PendingPage {
        String text = "", identity = "", canonicalHash = "", layout = "";
        long start = -1, end = -1, position = -1;
        boolean status, waiting, dirty = true, contentNow, layoutFailed, retried, surfaceScanned;
        CaptionRenderSpec spec = CaptionRenderSpec.LEGACY;
        CaptionEventTimeline timeline;
        List<CaptionDisplayPage> pages = Collections.emptyList();

        boolean timed() {
            return start >= 0 && end > start;
        }

        void resetLayout(String key) {
            layout = key;
            layoutFailed = retried = false;
        }

        void invalidateContent() {
            dirty = contentNow = true;
        }
    }

    private static final PendingPage pending = new PendingPage();
    private static int shownPage = -1;
    private static String committedIdentity = "";
    private static CaptionDisplayPage committedPage;

    // ---- Layout and render bookkeeping ----

    /** Immutable geometry; background translation can measure without touching Views. */
    private static volatile CaptionPresentationBudget layoutBudget, planBudget;

    private static boolean reconcilingDisplayTime;
    private static long lastScan, layoutHoldSince = -1;
    private static String lastBlankIdentity, lastNotice = "", lastDisplayResult = "";
    private static String lastPresentationNotice = "";

    private static final Rect previous = new Rect();
    private static int previousScreenWidth;
    private static boolean previousShorts;
    private static CaptionPresentationDecision.Kind previousClass;

    /** Numerical presentation decisions; View lifetime and applied facts remain here. */
    private static final CaptionPresentationDecision presentationDecision =
            new CaptionPresentationDecision();

    private static int stableTextWidth;
    private static long nextPageAt;

    /** Numeric painted-size state; this View adapter owns only frame scheduling and drawing. */
    private static final CaptionGlyphTransition glyphTransition = new CaptionGlyphTransition();
    private static boolean glyphFrameScheduled;

    /** Size tier, resolved once per content commit. */
    private static int presentationTier = -1;
    /**
     * Glyph ink height of the layout currently on screen. Written only when a layout/page is
     * committed; the per-frame size law reads this cache instead of measuring the Paint.
     */
    static float layoutGlyphInkPx;
    private static final CaptionMirrorPresentation mirror = new CaptionMirrorPresentation();
    private static long dragPlacementRevision;
    private static View touchProxy, dragSource;
    private static final CaptionShortsTouch SHORTS_TOUCH = new CaptionShortsTouch();
    private static WeakReference<FrameLayout> touchHostRef = new WeakReference<>(null);

    /**
     * Geometry only moves the committed box. A new page plan is requested when the content changes,
     * when the mode model reports a new class, or when the committed plan cannot be reused. The
     * sheet animation itself never asks for a plan: its size is a draw-time transform.
     */
    private static final Rect videoGeometry = new Rect();
    private static int boxWidth, boxHeight, singleBoxWidth, nextLeft, nextTop;
    private static int bilingualVideoWidth, bilingualVideoHeight;
    /** The presentation class whose commit produced [boxWidth]; a later class is not fitted. */
    private static CaptionPresentationDecision.Kind boxClass;
    /** Width of the visible text box; the anchor itself stays full width for centering. */
    private static int contentWidth;
    private static boolean dragShorts, pressed, dragMoved;
    private static boolean deferredDragRender, deferredDragClear;
    private static float dragPosition;

    private static final CaptionBottomObstacles bottomObstacles = new CaptionBottomObstacles();
    private static final CaptionSurface.Projection controlProjection = new CaptionSurface.Projection();
    private static final PathInterpolator CONTROL_EASE = new PathInterpolator(.2f, 0f, 0f, 1f);
    private static final Choreographer.FrameCallback CONTROL_FRAME = CaptionOverlay::advanceControlShift;
    private static float controlShift, controlTarget, controlLimit, controlFrom;
    private static long controlStarted, lastControlFrame;
    private static long traversal;
    private static String controlsPhase = "UNKNOWN";
    private static int sampledBand = -1;
    private static String baselineSource = "DEFAULT";
    private static boolean controlAnimating, controlsVisible;

    /** One frame-aligned UI request; never postpones model authority, clear or quarantine. */
    private static volatile long playerRenderEpoch;

    private static Runnable playerRenderTask;
    private static WeakReference<View> playerFrameClock = new WeakReference<>(null);
    private static boolean applyingPlayerRender;
    private static float downY, dragStartCenter;
    private static int dragStartTop, dragStartShift;
    private static final Matrix DRAG_TO_GLOBAL = new Matrix(), DRAG_TO_PARENT = new Matrix();
    private static final float[] DRAG_VECTOR = new float[2];
    private static long downAt;
    private static boolean dragging;

    /**
     * Content and box geometry are applied in the animation phase, before the traversal that will
     * draw them. Pre-draw is kept for the draw-time transform only.
     */
    private static boolean beforeTraversalScheduled;
    private static boolean visualGeometryRequested;

    private static final Choreographer.FrameCallback BEFORE_TRAVERSAL =
            frameTimeNanos -> {
                beforeTraversalScheduled = false;
                boolean move = visualGeometryRequested;
                visualGeometryRequested = false;
                Activity owner = activityRef.get();
                if (owner == null || blocked() || guardInvalid() || nothingPending()) return;
                if (touchProxy == null) ensureTouchProxy(owner);
                advancePreparedPageIfDue();
                if (pending.contentNow) render();
                if (move) geometryFrame(true);
            };

    /**
     * The frame clock of the painted glyph transition. A step is advanced only by real frame times;
     * no timer decides a visual parameter.
     */
    private static final Choreographer.FrameCallback GLYPH_FRAME =
            frameTimeNanos -> {
                glyphFrameScheduled = false;
                advanceDisplayedGlyph(frameTimeNanos);
                Activity owner = activityRef.get();
                TextView text = textRef.get();
                if (owner != null && text != null) applyCommentScale(owner, text);
            };

    private static final Runnable HOLD_EXPIRY =
            () -> {
                pending.dirty = true;
                render();
            };

    private static final Runnable AUXILIARY_BOUNDARY = () -> {
        auxiliaryWakeTime = 0;
        if (!bilingualDrawAllowed() || textRef.get() == null) return;
        long at = currentGuard.displayPosition(pending.position);
        if (at != auxiliarySampleAt) requestVisualGeometry();
    };

    /** The long press itself arms the drag; a finger that never moves still gets its haptic. */
    private static final Runnable ARM_DRAG =
            () -> {
                FrameLayout host = hostRef.get(), anchor = anchorRef.get();
                TextView text = textRef.get();
                Rect video = liveVideoBounds();
                if (!pressed || blocked() || guardInvalid() || host == null || anchor == null
                        || text == null || video == null || video.isEmpty() || !anchorVisible()) return;
                dragStartTop = Math.round(anchor.getY()) - host.getScrollY();
                dragStartShift = Math.max(0, nextTop - dragStartTop);
                dragStartCenter = (mirror.active() ? nextTop : dragStartTop) + boxHeight / 2f;
                dragPosition = (dragStartCenter - video.top) / video.height();
                dragging = true;
                dragMoved = false;
                if (!mirror.active()) {
                    nextTop = dragStartTop;
                    resetControlAvoidance();
                }
                text.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            };

    private static final ViewTreeObserver.OnPreDrawListener WATCH =
            () -> {
                // Never measure, set text or change LayoutParams here: a layout started in
                // pre-draw can only be applied by the next traversal. Pre-draw reads the current
                // matrices and applies the draw-time scale/translation; content and box geometry
                // are queued for the next frame's animation phase.
                traversal++;
                if (pending.contentNow || nextPageDue()) requestBeforeTraversal();
                geometryFrame(false);
                // The caption must never cancel the window draw: a layout request belongs to the
                // next traversal, not to every other view on screen.
                return true;
            };

    private static boolean nextPageDue() {
        return nextPageAt > 0 && SystemClock.uptimeMillis() >= nextPageAt;
    }

    private static void requestBeforeTraversal() {
        if (beforeTraversalScheduled) return;
        beforeTraversalScheduled = true;
        Choreographer.getInstance().postFrameCallback(BEFORE_TRAVERSAL);
    }

    private static void requestVisualGeometry() {
        visualGeometryRequested = true;
        requestBeforeTraversal();
    }

    private CaptionOverlay() {}

    public static CaptionPresentationBudget budget() {
        return groupingBudget;
    }

    // ---- Authority ----

    /** Display permission and the compact quarantine live in the one player authority. */
    private static boolean suppressed() {
        return !CaptionPlayer.displayPermitted();
    }

    private static boolean guardedExpansion() {
        int state = CaptionPlayer.state();
        return state == CaptionPlayer.COMPACT
                || state == CaptionPlayer.TRANSITIONING_TO_REGULAR;
    }

    private static boolean miniplayer() {
        return CaptionPlayer.state() == CaptionPlayer.MINIPLAYER;
    }

    private static boolean drawBilingualProfile(CaptionStyledView text) {
        return text.hasBilingualPrimary();
    }

    private static boolean blocked() {
        return !AiCaptionHook.enabled() || NativeCaptionBridge.communityOwnsDisplay() || NativeCaptionBridge.ccState() != NativeCaptionBridge.ON
                || CaptionPlayer.shortsExitBlocked()
                || suppressed() || guardedExpansion();
    }

    private static boolean nothingPending() {
        return pending.text.isEmpty() && pending.identity.isEmpty();
    }

    private static boolean guardInvalid() {
        return currentGuard != null && !currentGuard.isValid();
    }

    private static void main(Runnable r) {
        if (Looper.myLooper() == Looper.getMainLooper()) r.run();
        else MAIN.post(r);
    }

    // ---- Commands ----

    public static void setAuxiliaryTimeline(CaptionAuxiliaryTimeline timeline, String language) {
        setAuxiliaryCues(language, timeline == null ? List.of() : timeline.timedText().stream().map(
                cue -> new CaptionAuxiliaryCue("cue-" + cue.startMs(), cue.startMs(), cue.endMs(),
                        cue.text(), false, null)).collect(java.util.stream.Collectors.toList()), null);
    }

    public static void setAuxiliaryCues(String language, List<CaptionAuxiliaryCue> cues, Runnable visible) {
        main(() -> {
            if (auxiliaryLanguage.equals(language) && auxiliaryCues.equals(cues)
                    && firstAuxiliaryPage == visible) return;
            boolean modeChanged = hasAuxiliary() != !language.isEmpty();
            if (!auxiliaryLanguage.equals(language)) {
                if (textRef.get() instanceof CaptionStyledView text) text.removeBilingual();
                auxiliaryState = "";
                AUXILIARY_LAYOUTS.retire();
            }
            auxiliaryLanguage = language;
            auxiliaryCues = List.copyOf(cues);
            auxiliaryMaxSpan = cues.stream().mapToLong(cue -> cue.end() - cue.start()).max().orElse(0);
            firstAuxiliaryPage = visible;
            cancelAuxiliaryWake();
            if (modeChanged && mirror.active()) invalidatePrimaryMeasurement();
            requestVisualGeometry();
        });
    }

    private static boolean hasAuxiliary() { return !auxiliaryLanguage.isEmpty(); }

    private static void invalidatePrimaryMeasurement() {
        pending.invalidateContent();
        nextPageAt = 0;
        requestBeforeTraversal();
    }

    private static boolean bilingualContract() {
        return mirror.active() && hasAuxiliary() && hasPendingTimedCaption() && !blocked();
    }

    private static void cancelAuxiliaryWake() {
        MAIN.removeCallbacks(AUXILIARY_BOUNDARY);
        auxiliaryWakeTime = 0;
        auxiliarySampleAt = auxiliaryBoundary = -1;
    }

    private static void scheduleAuxiliary(long at, long boundary) {
        boolean moving = at != auxiliarySampleAt;
        auxiliarySampleAt = at;
        if (auxiliaryBoundary == boundary && auxiliaryWakeTime != 0) return;
        auxiliaryBoundary = boundary;
        MAIN.removeCallbacks(AUXILIARY_BOUNDARY);
        auxiliaryWakeTime = 0;
        if (boundary > at && moving) {
            auxiliaryWakeTime = SystemClock.uptimeMillis() + Math.max(8, Math.min(boundary - at, 1000));
            MAIN.postAtTime(AUXILIARY_BOUNDARY, auxiliaryWakeTime);
        }
    }

    private static int auxiliaryInsertion(long at) {
        int lo = 0, hi = auxiliaryCues.size();
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (auxiliaryCues.get(mid).start() <= at) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    private static String auxiliaryKey(CaptionAuxiliaryCue cue, CaptionPresentationBudget budget) {
        return cue.id() + "|" + cue.start() + "|" + cue.end() + "|" + cue.text()
                + "|" + cue.authored() + "|" + cue.source() + "|" + budget.renderSpec.measurementKey()
                + "|" + budget.width + "|" + Float.floatToIntBits(budget.preferredPx);
    }

    private static java.util.function.Supplier<List<CaptionDisplayPage>> auxiliaryPlan(
            CaptionAuxiliaryCue cue, CaptionPresentationBudget budget) {
        var spec = cue.authored() ? budget.renderSpec.withAuthored() : budget.renderSpec;
        return () -> CaptionActions.displayPages(cue.text(), cue.start(), cue.end(), budget, spec, cue.timeline());
    }

    static boolean bilingualDrawAllowed() {
        return hasAuxiliary() && currentGuard != null && !guardInvalid() && !blocked()
                && !pending.waiting && !pending.status && pending.timed()
                && inWindow(currentGuard.displayPosition(pending.position));
    }

    private static void updateBilingual(FrameLayout anchor, CaptionStyledView text, Rect video, Rect image) {
        bilingualVideoWidth = video.width();
        bilingualVideoHeight = video.height();
        if (!mirror.active() || !bilingualDrawAllowed() || layoutBudget == null
                || !layoutBilingual) {
            if (text.removeBilingual()) anchor.invalidate();
            if (hasAuxiliary()) reportAuxiliary(text, !mirror.active() ? "MIRROR_INACTIVE"
                    : !bilingualDrawAllowed() ? "PRIMARY_NOT_TIMED" : "PLAN_PENDING", null, null, -1);
            return;
        }
        var style = mirror.appearance();
        var metrics = text.getResources().getDisplayMetrics();
        float size = mirror.rowSize(video, metrics, true);
        var spec = new CaptionRenderSpec(auxiliaryLanguage,
                CaptionLanguageProfile.fromCode(auxiliaryLanguage), false)
                .withTypeface(mirror.bilingualSecondary(AUXILIARY_FONT_READY));
        // Both rows share the committed box width. Each row has its own font and size.
        int inner = layoutBudget.width;
        var nextBudget = new CaptionPresentationBudget(inner, size, size, spec);
        if (auxiliaryBudget == null || auxiliaryBudget.width != inner || auxiliaryBudget.preferredPx != size
                || !auxiliaryBudget.renderSpec.measurementKey().equals(spec.measurementKey()))
            auxiliaryBudget = nextBudget;
        long at = currentGuard.displayPosition(pending.position);
        int after = auxiliaryInsertion(at);
        CaptionAuxiliaryCue active = null;
        for (int i = after - 1; i >= 0; i--) {
            var candidate = auxiliaryCues.get(i);
            if (candidate.end() > at) {
                active = candidate;
                break;
            }
            if (at - candidate.start() >= auxiliaryMaxSpan) break;
        }
        long next = after == auxiliaryCues.size() ? Long.MAX_VALUE : auxiliaryCues.get(after).start();
        CaptionDisplayPage page = null;
        int pageIndex = -1;
        long visit = CaptionPlayer.ownerEpoch();
        String reason = "NO_ACTIVE_CUE";
        if (active != null) {
            next = Math.min(next, active.end());
            String key = auxiliaryKey(active, auxiliaryBudget);
            var pages = AUXILIARY_LAYOUTS.get(key);
            if (pages == null) {
                page = text.heldPage(visit, auxiliaryLanguage, active.id(), active.text(), at);
                reason = page == null ? "PLAN_PENDING" : "PLAN_HOLD";
                if (page != null) next = Math.min(next, page.end);
                AUXILIARY_LAYOUTS.request(key, auxiliaryPlan(active, auxiliaryBudget),
                        ignored -> MAIN.post(CaptionOverlay::requestVisualGeometry));
            } else {
                pageIndex = CaptionPageExecutor.indexAt(pages, at);
                if (pageIndex >= 0) {
                    page = pages.get(pageIndex);
                    reason = "READY";
                    next = Math.min(next, page.end);
                } else {
                    reason = pages.isEmpty() ? "PLAN_EMPTY" : "PLAN_TIME_GAP";
                    for (var candidate : pages)
                        if (candidate.start > at) next = Math.min(next, candidate.start);
                }
            }
        }
        if (after < auxiliaryCues.size() && (active == null || page != null)) {
            var following = auxiliaryCues.get(after);
            AUXILIARY_LAYOUTS.prefetch(auxiliaryKey(following, auxiliaryBudget),
                    auxiliaryPlan(following, auxiliaryBudget));
        }
        boolean changed = text.preparePlannedBilingual(visit, auxiliaryLanguage,
                active == null ? null : active.id(), active == null ? null : active.text(),
                page, auxiliaryBudget, style);
        boolean fit = text.setBilingualSpace(bilingualSpace(anchor, video, image), text.getScaleY());
        scheduleAuxiliary(at, next == Long.MAX_VALUE ? -1 : next);
        if (changed || fit) anchor.invalidate();
        if (page != null && text.auxiliaryLines() == 0) reason = "SPACE_INSUFFICIENT";
        reportAuxiliary(text, reason, active, page, pageIndex);
        if (text.auxiliaryLines() > 0 && firstAuxiliaryPage != null) firstAuxiliaryPage.run();
    }

    private static void reportAuxiliary(CaptionStyledView text, String reason, CaptionAuxiliaryCue active,
            CaptionDisplayPage page, int pageIndex) {
        String state = "lines=" + text.auxiliaryLines() + ";reason=" + reason;
        if (!state.equals(auxiliaryState)) {
            auxiliaryState = state;
            String detail = state + ";unitId=" + (active == null ? "-" : active.id())
                    + ";primaryPage=" + shownPage + ";auxPage=" + pageIndex
                    + ";window=" + (page == null ? "-" : page.start + "-" + page.end);
            CaptionDiagnostics.activeCaption("AUX_PAGE", detail);
            CaptionDiagnostics.mark(text.getContext(), "AUX_PAGE", detail);
        }
    }

    private static float bilingualSpace(View anchor, Rect video, Rect image) {
        float bottom = video.bottom;
        if (!miniplayer() && controlsVisible && image != null && CaptionSurface.bottomControlsHost() != null)
            bottom = Math.min(bottom, bottomObstacles.bandTop(controlProjection, image));
        return bottom - video.top - 2 * dp(anchor.getContext(), 4);
    }

    /** Morphe's separate community caption layer has priority during its session. */
    public static void onCommunityCaptionOwnership(boolean active) {
        main(() -> {
            if (active) hideView();
            else render();
        });
    }

    private static boolean suspended;

    public static void suspend(Activity owner) {
        suspended = true;
        CaptionPlayer.setOwner(owner);
        if (activityRef.get() != owner) {
            if (activityRef.get() != null) {
                SHORTS_TOUCH.detach();
                detach();
            }
            activityRef = new WeakReference<>(owner);
        } else {
            // Keep the hidden anchor and finish any claimed touch stream on its original window.
            SHORTS_TOUCH.detachIfIdle();
            cancelAuxiliaryWake();
            FrameLayout host = hostRef.get();
            if (host != null && host.getViewTreeObserver().isAlive())
                host.getViewTreeObserver().removeOnPreDrawListener(WATCH);
        }
        invalidatePlayerRender();
        controlsVisible = false;
        CaptionSurface.activity(owner);
    }

    public static void setActivity(Activity a) {
        CaptionPlayer.setOwner(a);
        main(
                () -> {
                    suspended = false;
                    if (activityRef.get() != a) {
                        SHORTS_TOUCH.detach();
                        invalidatePlayerRender();
                        controlsVisible = false;
                        detach();
                    }
                    activityRef = new WeakReference<>(a);
                    CaptionSurface.activity(a);
                    FrameLayout host = hostRef.get();
                    if (host != null && host.getViewTreeObserver().isAlive()) {
                        host.getViewTreeObserver().removeOnPreDrawListener(WATCH);
                        host.getViewTreeObserver().addOnPreDrawListener(WATCH);
                    }
                    if (a != null) mirror.bind(a, CaptionOverlay::mirroredStyleChanged);
                    pending.dirty = true;
                    // The owner hook also runs before the host creates its decor.
                    Window window = a == null ? null : a.getWindow();
                    if (a == null || window != null && window.peekDecorView() != null) render();
                });
    }

    public static void showStatus(String s, RenderGuard g) {
        show(s, true, g, "", -1, -1, -1, false, CaptionRenderSpec.LEGACY, "", null);
    }

    public static void showWaitingEvent(
            String s, RenderGuard g, String id, long start, long end, long position) {
        show(s, false, g, id, start, end, position, true, CaptionRenderSpec.LEGACY, "", null);
    }

    static void showEvent(
            String text,
            RenderGuard guard,
            String id,
            long start,
            long end,
            long at,
            CaptionRenderSpec spec) {
        showEvent(text, guard, id, start, end, at, spec, null);
    }

    public static void showEvent(
            String text,
            RenderGuard guard,
            String id,
            long start,
            long end,
            long at,
            CaptionRenderSpec spec,
            CaptionEventTimeline sourceTimeline) {
        // A failed or withheld event carries no text and clears the box.
        if (text == null || text.trim().isEmpty()) {
            hide(guard);
            return;
        }
        // Previously the timed Unit constructor enforced this before checking the guard.
        if (start >= 0 && end > start) Objects.requireNonNull(id);
        show(
                text,
                false,
                guard,
                id,
                start,
                end,
                at,
                false,
                spec,
                CaptionContracts.hash(text),
                sourceTimeline);
    }

    private static void show(
            String s,
            boolean status,
            RenderGuard g,
            String id,
            long start,
            long end,
            long position,
            boolean waiting,
            CaptionRenderSpec spec,
            String canonicalHash,
            CaptionEventTimeline sourceTimeline) {
        if (g != null && !g.isValid()) return;
        long command = g == null ? COMMAND.incrementAndGet() : COMMAND.get();
        final long renderEpoch = playerRenderEpoch;
        main(
                () -> {
                    if (!accepts(g, command, renderEpoch)) return;
                    pending.spec = spec;
                    pending.canonicalHash = canonicalHash;
                    pending.timeline = sourceTimeline;
                    pending.text = s == null ? "" : s;
                    pending.identity = id;
                    pending.start = start;
                    pending.end = end;
                    pending.position = g == null ? position : g.displayPosition(position);
                    pending.pages = Collections.emptyList();
                    stableTextWidth = 0;

                    nextPageAt = 0;
                    shownPage = -1;
                    pending.status = status;
                    pending.waiting = waiting;
                    currentGuard = g;
                    pending.invalidateContent();
                    if (miniplayer()) NativeCaptionBridge.syncDrawOwnership();
                    render();
                    if (g != null) g.onApplied();
                });
    }

    /**
     * Is this queued command still current? A guarded command is current while its guard is valid;
     * an unguarded one only until a newer command arrived.
     */
    private static boolean accepts(RenderGuard guard, long command, long renderEpoch) {
        if (renderEpoch != playerRenderEpoch) return false;
        if (guard == null) return command == COMMAND.get();
        if (!guard.isValid()) return false;
        COMMAND.incrementAndGet();
        return true;
    }

    public static void hide(RenderGuard g) {
        if (g != null && !g.isValid()) return;
        long command = g == null ? COMMAND.incrementAndGet() : COMMAND.get();
        final long renderEpoch = playerRenderEpoch;
        main(
                () -> {
                    if (!accepts(g, command, renderEpoch)) return;
                    final long applyStarted = SystemClock.uptimeMillis();
                    invalidatePlayerRender();
                    forgetPending(g != null && !blocked());
                    currentGuard = g;
                    if (miniplayer()) NativeCaptionBridge.syncDrawOwnership();
                    if (g == null || blocked()) hideView();
                    else clearVisibleText(textRef.get());
                    if (g == null) return;
                    // The identity is diagnostic only: a blank is not a pending render.
                    pending.identity = g.identity();
                    pending.start = g.windowStart();
                    pending.end = g.windowEnd();
                    pending.position = g.displayPosition(pending.position);
                    displayResult(
                            activityRef.get(),
                            "empty",
                            g.blankReason(),
                            false,
                            0,
                            0,
                            "",
                            applyStarted);
                    pending.identity = "";
                    pending.start = -1;
                    pending.end = -1;
                    g.onApplied();
                });
    }

    static void clear() {
        clear(null);
    }

    /** Session cleanup cannot invalidate a newer session's queued render command. */
    public static void clear(RenderGuard guard) {
        if (guard != null && !guard.isValid()) return;
        long command = guard == null ? COMMAND.incrementAndGet() : COMMAND.get();
        main(
                () -> {
                    if (command != COMMAND.get() || guard != null && !guard.isValid()) return;
                    forgetPending(false);
                    invalidatePlayerRender();
                    pending.status = false;
                    currentGuard = null;
                    if (miniplayer()) NativeCaptionBridge.syncDrawOwnership();
                    hideView();
                });
    }

    private static void forgetPending(boolean keepGeometry) {
        pending.text = "";
        pending.start = -1;
        pending.end = -1;
        pending.identity = "";
        committedPage = null;
        committedIdentity = "";
        pending.timeline = null;
        pending.pages = Collections.emptyList();
        shownPage = -1;

        nextPageAt = 0;
        pending.resetLayout("");
        pending.contentNow = pending.surfaceScanned = false;
        if (!keepGeometry) resetGeometry();
    }

    public static void position(long position, RenderGuard owner) {
        if (owner != null && !owner.isValid()) return;
        main(
                () -> {
                    if (owner != null && !owner.isValid()) return;
                    long latest =
                            currentGuard != null && currentGuard.isValid()
                                    ? currentGuard.displayPosition(position)
                                    : owner == null ? position : owner.displayPosition(position);
                    long before = pending.position;
                    pending.position = latest;
                    if (hasAuxiliary() && (latest < before || auxiliaryBoundary >= 0
                            && latest >= auxiliaryBoundary || auxiliarySampleAt < 0))
                        requestVisualGeometry();
                    boolean timed = pending.timed();
                    if (layoutHoldSince >= 0 && committedPage != null && !committedPage.contains(latest)
                            || CaptionPageExecutor.indexAt(pending.pages, latest) != shownPage
                            || hasPendingTimedCaption()
                                    && (!ownsDisplayPosition(latest)
                                            || !ownsDisplayPosition(before))
                            || timed && (!inWindow(latest) || !inWindow(before))) {
                        pending.dirty = true;
                        render();
                    } else if (pending.surfaceScanned) {
                        render();
                    }
                });
    }

    private static ResolvedCaptionAppearance.Row officialRow() {
        return bilingualContract() ? mirror.appearance().bilingual().primary() : mirror.row();
    }

    private static boolean inWindow(long at) {
        return at >= pending.start && at < pending.end;
    }

    public static void resetFontSample() { mirror.clearSample(); }

    public static void nativeFont(android.view.View view, float raw, float applied, boolean dual, boolean ordinary) {
        if (mirror.sample(view, raw, applied, dual, ordinary))
            mirroredStyleChanged(java.util.EnumSet.of(CaptionMirrorPresentation.Change.MEASUREMENT));
    }

    private static void mirroredStyleChanged(
            java.util.EnumSet<CaptionMirrorPresentation.Change> changes) {
        View text = textRef.get();
        if (changes.contains(CaptionMirrorPresentation.Change.MEASUREMENT)) {
            LAYOUTS.retire();
            pending.resetLayout("");
            pending.pages = Collections.emptyList();
            nextPageAt = 0;
            pending.invalidateContent();
            requestBeforeTraversal();
        } else if (changes.contains(CaptionMirrorPresentation.Change.PAINT) && text != null) {
            ((CaptionStyledView) text).appearance(officialRow(), 0);
            if (hasAuxiliary()) requestVisualGeometry();
        }
        if (changes.contains(CaptionMirrorPresentation.Change.PLACEMENT)) requestVisualGeometry();
    }

    public static void resetCaptionPosition(Context context) {
        main(() -> {
            AiCaptionConfig.resetCaptionPositions(context);
            mirror.invalidateDragPosition();
            if (dragSource != null) cancelDrag();
            requestVisualGeometry();
        });
    }

    public static void refreshStyle(Context c) {
        main(
                () -> {
                    if (suspended) return;
                    // An explicit style refresh is not a player notification.
                    invalidatePlayerRender();
                    pending.invalidateContent();
                    render();
                });
    }

    /**
     * Geometry refresh only, and never during a player transition: the transition coordinator is
     * the single place that decides when a new surface may be discovered. Shorts keep their own
     * isolation, which is a surface fact rather than a player-transition fact.
     */
    public static void refreshSurface() { refreshSurface(false); }

    public static void refreshSurface(boolean beforeSelection) {
        main(
                () -> {
                    if (suspended) return;
                    FrameLayout host = hostRef.get();
                    if (host != null && host.isAttachedToWindow()
                            && host.getWindowVisibility() != View.VISIBLE) return;
                    CaptionPlayer.reconcileCurrentPlayerType();
                    if (CaptionPlayer.state() == CaptionPlayer.COMPACT) return;
                    boolean surfaceDirty = CaptionPlayer.consumeSurfaceDirty();
                    if (CaptionSurface.isShorts()) CaptionPlayer.noteShortsSurface();
                    else if (CaptionPlayer.state()
                            == CaptionPlayer.TRANSITIONING_TO_REGULAR) return;
                    // The throttle bounds repeated searches; a genuinely new player notification is
                    // a real surface change and replaces the throttled search instead of adding.
                    long now = SystemClock.uptimeMillis();
                    if (!surfaceDirty && now >= lastScan && now - lastScan < SCAN_INTERVAL_MS)
                        return;
                    // Pre-draw follows live transforms. Keep a bounded discovery pass for
                    // replacements that leave the old video plane attached and visible.
                    if (!surfaceDirty && now >= lastScan && now - lastScan < 4 * SCAN_INTERVAL_MS
                            && !miniplayer() && !CaptionSurface.isShorts() && anchorVisible()
                            && CaptionSurface.stableSurface()) return;
                    View prior = CaptionSurface.currentSurfaceView();
                    CaptionSurface.invalidateGeometry();
                    CaptionSurface.refresh();
                    lastScan = SystemClock.uptimeMillis();
                    // Let renderCaption's bounds/content checks skip unchanged layouts.
                    pending.dirty |= surfaceDirty || prior == null || prior != CaptionSurface.currentSurfaceView();
                    // The periodic scan precedes selection. Painting here can expire the old
                    // cue milliseconds before the same tick supplies its successor.
                    if (beforeSelection && pending.timed() && !blocked()) pending.surfaceScanned = true;
                    else render();
                });
    }

    /** Routes a raw player type into the authority, which alone decides display permission. */
    public static void setPlayerType(String type) {
        String previousType = CaptionPlayer.playerType();
        CaptionPlayer.onNotification(type);
        main(
                () -> {
                    if (!previousType.equals(CaptionPlayer.playerType())) controlHostChanged();
                    if (nothingPending() && !anchorVisible()) {
                        CaptionSurface.invalidateGeometry();
                        return;
                    }
                    final long applyStarted = SystemClock.uptimeMillis();
                    int state = CaptionPlayer.state();
                    if (state == CaptionPlayer.COMPACT
                            || state == CaptionPlayer.CLOSED) {
                        invalidatePlayerRender();
                        hideView();
                        displayResult(
                                activityRef.get(),
                                "suppressed",
                                "player_suppressed",
                                false,
                                0,
                                0,
                                "",
                                applyStarted);
                        return;
                    }
                    CaptionSurface.invalidateGeometry();
                    // The model event is the earliest evidence of the next reading mode. Prefetch
                    // the target page now, so the frame that commits the class finds it ready.
                    if (state == CaptionPlayer.REGULAR) prefetchPlayerClass(type);
                    pending.dirty = true;
                    requestPlayerRender();
                });
    }

    public static void traceDisplay(String event) {
        RenderGuard owner = currentGuard;
        CaptionDiagnostics.display(traversal, "visit=" + CaptionPlayer.ownerEpoch()
                + ";type=" + CaptionPlayer.playerType() + ";state=" + CaptionPlayer.stateName()
                + ";anchor=" + System.identityHashCode(anchorRef.get())
                + ";event=" + event + ";sourceOnly=" + (owner != null && owner.sourceOnly())
                + ";timed=" + pending.timed() + ";page=" + shownPage + ";visible=" + anchorVisible()
                + NativeCaptionBridge.drawState());
    }

    /** Main-thread constant-time retraction; accepted plans and positions are retained. */
    public static void denyDisplay(long ownerEpoch) {
        denyDisplay(ownerEpoch, Reason.DRAW_RELEASED);
    }

    public static void denyDisplay(long ownerEpoch, Reason reason) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(() -> denyDisplay(ownerEpoch, reason));
            return;
        }
        if (ownerEpoch != CaptionPlayer.ownerEpoch()) return;
        if (AiCaptionHook.enabled()) traceDisplay("DISPLAY_DENY_" + reason);
        invalidatePlayerRender();
        COMMAND.incrementAndGet();
        Choreographer clock = Choreographer.getInstance();
        clock.removeFrameCallback(BEFORE_TRAVERSAL);
        clock.removeFrameCallback(GLYPH_FRAME);
        beforeTraversalScheduled = visualGeometryRequested = false;
        MAIN.removeCallbacks(HOLD_EXPIRY);
        pending.resetLayout("");
        TextView text = textRef.get();
        stopDrag();
        SHORTS_TOUCH.detachIfIdle();
        removeTouchProxy();
        hideView();
        if (text != null) {
            text.cancelPendingInputEvents();
            text.clearFocus();
            text.setText("");
        }
        View anchor = anchorRef.get();
        if (anchor != null) {
            anchor.cancelPendingInputEvents();
            anchor.clearFocus();
            anchor.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        }
        pending.invalidateContent();
    }

    /** Lets a cleared session be observed again. */
    static void resetPresentationDedupForTests() {
        lastDisplayResult = "";
        lastNotice = "";
        lastPresentationNotice = "";
        lastBlankIdentity = null;
        lastScan = -SCAN_INTERVAL_MS;

        reconcilingDisplayTime = false;
    }

    // ---- Frame-aligned render ----

    private static void invalidatePlayerRender() {
        playerRenderEpoch++;
        View clock = playerFrameClock.get();
        if (playerRenderTask != null) {
            if (clock != null) clock.removeCallbacks(playerRenderTask);
            MAIN.removeCallbacks(playerRenderTask);
        }
        playerRenderTask = null;
        playerFrameClock.clear();
    }

    /** One render on the next frame; an authoritative transition supersedes a queued one. */
    public static void requestPlayerRender() {
        if (nothingPending() || blocked()) return;
        if (playerRenderTask != null) invalidatePlayerRender();
        Activity owner = activityRef.get();
        if (!usable(owner)) return;
        View clock = owner.getWindow().peekDecorView();
        if (clock == null) return;
        final long epoch = playerRenderEpoch;
        playerRenderTask =
                () -> {
                    // A stale callback has no attach/render/hide side effects.
                    if (epoch != playerRenderEpoch || activityRef.get() != owner || !usable(owner))
                        return;
                    playerRenderTask = null;
                    playerFrameClock.clear();
                    if (blocked() || guardInvalid() || nothingPending()) return;
                    applyingPlayerRender = true;
                    try {
                        render();
                    } finally {
                        applyingPlayerRender = false;
                    }
                    CaptionDiagnostics.mark(
                            owner,
                            "PLAYER_TRANSITION_RENDER_DISPATCH",
                            "type="
                                    + CaptionPlayer.playerType()
                                    + ";state=" + CaptionPlayer.stateName()
                                    + ";geometry_search_count=" + CaptionSurface.refreshSearchCount);
                };
        playerFrameClock = new WeakReference<>(clock);
        clock.postOnAnimation(playerRenderTask);
    }

    private static boolean usable(Activity owner) {
        return owner != null
                && !owner.isFinishing()
                && !owner.isDestroyed()
                && owner.getWindow() != null;
    }

    // ---- Attaching ----

    private static void hideView() {
        controlHostChanged();
        hideContent();
    }

    // A gap retires the current pixels and interaction, but the controls still own their motion.
    private static void hideContent() {
        cancelAuxiliaryWake();
        if (textRef.get() instanceof CaptionStyledView text) text.removeBilingual();
        removeTouchProxy();
        resetCommentScale(textRef.get());
        nextPageAt = 0;
        layoutHoldSince = -1;
        lastBlankIdentity = null;
        FrameLayout a = anchorRef.get();
        if (a != null) a.setVisibility(View.GONE);
    }

    /** Is the overlay anchor visible right now? */
    static boolean anchorVisible() {
        FrameLayout a = anchorRef.get();
        return a != null && a.getVisibility() == View.VISIBLE;
    }

    private static boolean committedCaptionVisible() {
        return currentGuard != null && !guardInvalid() && !blocked()
                && !pending.status && !pending.waiting && pending.timed()
                && (currentGuard.sourceOnly() || committedPage != null)
                && committedIdentity.equals(pending.identity) && shownText();
    }

    private static void failedCaptionLayout() {
        // A failed plan has no future ready callback. Allow a later successful render to reclaim.
        if (currentGuard != null && currentGuard.isValid()) NativeCaptionBridge.releaseFailedLayout();
    }

    private static boolean shownText() {
        TextView view = textRef.get();
        return anchorVisible() && view != null && view.getText().length() > 0;
    }

    private static void detach() {
        cancelAuxiliaryWake();
        controlHostChanged();
        FrameLayout h = hostRef.get(), a = anchorRef.get();
        if (h != null && h.getViewTreeObserver().isAlive())
            h.getViewTreeObserver().removeOnPreDrawListener(WATCH);
        if (a != null) {
            if (textRef.get() instanceof CaptionStyledView text) text.removeBilingual();
            if (a.getParent() instanceof ViewGroup) ((ViewGroup) a.getParent()).removeView(a);
            // A detached overlay never keeps a visible state: a later owner renders only after it
            // has proven a permitted player surface.
            a.setVisibility(View.GONE);
        }
        hostRef = new WeakReference<>(null);
        anchorRef = new WeakReference<>(null);
        textRef = new WeakReference<>(null);
        removeTouchProxy();
        previous.setEmpty();
        previousScreenWidth = 0;
        previousClass = null;
        presentationDecision.clear();
        lastScan = -SCAN_INTERVAL_MS;
        lastNotice = "";
        lastBlankIdentity = null;
        layoutBudget = null;
        groupingBudget = null;
        planBudget = null;
        pending.pages = Collections.emptyList();
        pending.resetLayout("");
        pending.contentNow = false;
        resetGeometry();
        shownPage = -1;
    }

    /**
     * The caption is a stable player-overlay layer, not a child of the video Surface ancestor. It
     * lives in YouTube's topmost player-overlay container: above the video and above the player
     * controls (a control may no longer cover the text), below the comment sheet, which remains a
     * later sibling of the player. Pinning this host means a fullscreen or comment transition
     * moves the already-laid-out box instead of re-attaching it to a rebuilt surface parent. The
     * activity content is only a last-resort host for the first frame before a player overlay
     * exists.
     */
    private static boolean attach(Activity a) {
        FrameLayout host = CaptionSurface.stableCaptionHost();
        if (host == null) host = CaptionSurface.captionHost();
        boolean videoLayer = host != null;
        if (host == null) {
            View content = a.findViewById(android.R.id.content);
            if (!(content instanceof FrameLayout)) return false;
            host = (FrameLayout) content;
        }
        boolean pinned = CaptionSurface.pinnedHost(host);
        boolean topmost = CaptionSurface.topmostOverlayHost(host);
        FrameLayout anchor = anchorRef.get();
        if (anchor != null && anchor.getParent() == host && host.isAttachedToWindow()) {
            ensureTouchProxy(a);
            return true;
        }
        if (anchor != null && anchor.getParent() instanceof ViewGroup) {
            // The player rebuilt its view tree. Keep the text and its view identity; move the
            // already-laid-out box instead of destroying it and flashing a fresh GONE anchor.
            if (!host.isAttachedToWindow()) return false;
            controlHostChanged();
            FrameLayout oldHost = hostRef.get();
            if (oldHost != null && oldHost != host
                    && oldHost.getViewTreeObserver().isAlive())
                oldHost.getViewTreeObserver().removeOnPreDrawListener(WATCH);
            ((ViewGroup) anchor.getParent()).removeView(anchor);
            ViewGroup.LayoutParams params = anchor.getLayoutParams();
            if (params == null) params = new FrameLayout.LayoutParams(1, 1);
            mountAnchor(host, anchor, params, pinned && !topmost);
            TextView text = textRef.get();
            host.getViewTreeObserver().addOnPreDrawListener(WATCH);
            Rect current = captionVideoBounds(host);
            if (current == null) current = CaptionSurface.refreshedVideoBounds(host);
            if (text != null && current != null && boxWidth > 0)
                placeVisibleText(a, anchor, text, boxWidth);
            videoGeometry.setEmpty();
            presentationDecision.resetSamples();
            previous.setEmpty();
            previousScreenWidth = 0;
            pending.dirty = true;
            ensureTouchProxy(a);
            return true;
        }
        detach();
        if (!host.isAttachedToWindow()) return false;
        anchor = new CaptionAnchor(a);
        // A fresh overlay starts hidden: only a render that passed the authority, guard and
        // geometry checks may show it, so a transition can never expose an unverified overlay.
        anchor.setVisibility(View.GONE);
        anchor.setTag("yydarlinker.ai.caption.anchor");
        // Only the outer coordinate system is physical LTR; the TextView keeps its target spec.
        anchor.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        anchor.setClipChildren(false);
        anchor.setClipToPadding(false);
        TextView text = new CaptionStyledView(a);
        text.setTag("yydarlinker.ai.caption.overlay");
        text.setTextColor(Color.WHITE);
        text.setGravity(Gravity.CENTER);
        text.setIncludeFontPadding(false);
        text.setPadding(dp(a, 6), dp(a, 4), dp(a, 6), dp(a, 4));
        text.setShadowLayer(dp(a, 1), 0, dp(a, 1), 0xD0000000);
        text.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);
        text.setSingleLine(false);
        text.setMaxLines(2);
        text.setEllipsize(null);
        text.setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE);
        text.setBreakStrategy(Layout.BREAK_STRATEGY_BALANCED);
        anchor.setOnTouchListener((view, event) -> !CaptionSurface.isShorts() && drag(view, event));
        anchor.addView(
                text,
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.TOP | Gravity.CENTER_HORIZONTAL));
        mountAnchor(host, anchor, new FrameLayout.LayoutParams(1, 1), pinned && !topmost);
        anchorRef = new WeakReference<>(anchor);
        textRef = new WeakReference<>(text);
        host.getViewTreeObserver().addOnPreDrawListener(WATCH);
        CaptionDiagnostics.mark(
                a,
                "CAPTION_LAYER",
                "layer="
                        + (videoLayer ? "video" : "activity")
                        + ";host=" + host.getClass().getSimpleName()
                        + ";width=" + host.getWidth()
                        + ";height=" + host.getHeight()
                        + ";children=" + host.getChildCount()
                        + ";" + CaptionPlayer.shortId());
        ensureTouchProxy(a);
        pending.dirty = true;
        return true;
    }

    /** Renders both rows in the same translated render node as the committed single row. */
    static final class CaptionAnchor extends FrameLayout {
        CaptionAnchor(Context context) { super(context); }

        @Override protected void measureChildWithMargins(View child, int widthSpec, int widthUsed,
                int heightSpec, int heightUsed) {
            // A smaller bilingual style must not constrain the committed single-row measurement.
            if (child instanceof CaptionStyledView text && drawBilingualProfile(text)) {
                heightSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
                heightUsed = 0;
            }
            super.measureChildWithMargins(child, widthSpec, widthUsed, heightSpec, heightUsed);
        }

        @Override protected void dispatchDraw(Canvas canvas) {
            if (getChildCount() > 0 && getChildAt(0) instanceof CaptionStyledView text
                    && drawBilingualProfile(text) && bilingualDrawAllowed()) {
                text.drawBilingual(canvas, getWidth() / 2f, getHeight() / 2f);
            } else {
                super.dispatchDraw(canvas);
            }
        }
    }

    private static void mountAnchor(FrameLayout host, FrameLayout anchor,
            ViewGroup.LayoutParams params, boolean atBack) {
        if (atBack) host.addView(anchor, 0, params);
        else host.addView(anchor, params);
        hostRef = new WeakReference<>(host);
    }


    private static boolean hasPendingTimedCaption() {
        // The canonical hash is installed with a real event, before displayPosition may reenter.
        // Status/waiting commands carry an empty hash; clear/hide also empty the text.
        return !pending.canonicalHash.isEmpty() && !pending.text.isEmpty()
                && pending.timed();
    }

    private static boolean ownsDisplayPosition(long at) {
        return hasPendingTimedCaption() && inWindow(at);
    }

    // ---- Holds ----

    private static boolean holdingEnd(long at) {
        boolean held =
                currentGuard != null
                        && currentGuard.isValid()
                        && hasPendingTimedCaption()
                        && !pending.status
                        && !pending.waiting
                        && pending.end > pending.start
                        && at >= pending.end
                        && at - pending.end < END_HOLD_MS
                        && shownPage >= 0
                        && shownPage == pending.pages.size() - 1
                        && shownText();
        if (held) {
            MAIN.removeCallbacks(HOLD_EXPIRY);
            MAIN.postDelayed(HOLD_EXPIRY, END_HOLD_MS + 20);
        }
        return held;
    }

    /**
     * A pending plan keeps the last committed page. This only records that the previous version is
     * being held; there is no timeout after which an empty box takes over.
     */
    private static boolean holdingLayout() {
        if (!shownText()) return false;
        if (layoutHoldSince < 0) layoutHoldSince = SystemClock.uptimeMillis();
        return true;
    }

    // ---- Pages ----

    /**
     * The identity of one page plan: the event, the measurement contract, the box width and the
     * reading size. Both the real request and the speculative player-type prefetch use it, so a
     * plan prepared before a mode event is the exact plan that mode's commit asks for.
     */
    private static String planKey(CaptionPresentationBudget budget, CaptionRenderSpec spec) {
        return pending.identity
                + "|" + pending.canonicalHash
                + "|" + pending.start
                + "|" + pending.end
                + "|" + spec.measurementKey()
                + "|" + budget.width
                + "|" + Float.floatToIntBits(budget.preferredPx)
                + "|" + Float.floatToIntBits(budget.minimumPx)
                + "|" + String.valueOf(pending.timeline);
    }

    /** The pages of the pending event; laid out off the main thread, empty until they are ready. */
    private static List<CaptionDisplayPage> currentPlan(
            CaptionPresentationBudget budget, CaptionRenderSpec spec) {
        String key = planKey(budget, spec);
        if (!key.equals(pending.layout)) {
            pending.resetLayout(key);
        }
        List<CaptionDisplayPage> ready = LAYOUTS.get(key);
        if (ready != null) {
            pending.layoutFailed = ready.isEmpty();
            return ready;
        }
        String identity = pending.identity;
        RenderGuard guard = currentGuard;
        long command = COMMAND.get();
        LAYOUTS.request(key, pendingPlan(budget, spec), (pages, queued, compute) -> {
            long postedAt = SystemClock.uptimeMillis();
            MAIN.post(() -> {
                long dispatch = SystemClock.uptimeMillis() - postedAt;
                boolean stale = command != COMMAND.get() || !key.equals(pending.layout)
                        || !identity.equals(pending.identity) || guard != currentGuard
                        || guard != null && !guard.isValid();
                if (queued + compute + dispatch >= 32)
                    CaptionDiagnostics.mark(activityRef.get(), "LAYOUT_DELAY", "id=" + identity
                            + ";queue_ms=" + queued + ";compute_ms=" + compute
                            + ";main_queue_ms=" + dispatch + ";stale=" + stale);
                if (stale) return;
                pending.layoutFailed = pages.isEmpty();
                pending.dirty = true;
                lastBlankIdentity = null;
                render();
            });
        });
        return Collections.emptyList();
    }

    /** The scheduled page boundary; no per-frame clock read is needed to find it. */
    private static void advancePreparedPageIfDue() {
        if (nextPageAt <= 0 || SystemClock.uptimeMillis() < nextPageAt) return;
        nextPageAt = 0;
        advancePreparedPage();
    }

    private static void scheduleNextPage(long at) {
        nextPageAt = 0;
        if (currentGuard == null
                || !currentGuard.isValid()
                || pending.pages.isEmpty()
                || shownPage < 0
                || shownPage >= pending.pages.size()) return;
        CaptionDisplayPage page = pending.pages.get(shownPage);
        long delay = Math.max(0, page.end - at);
        nextPageAt = SystemClock.uptimeMillis() + delay + 8;
    }

    /** Advances an already prepared page when its time arrives. */
    static void advancePreparedPage() {
        if (dragging) {
            deferredDragRender = true;
            deferredDragClear = false;
            return;
        }
        // Pages still being laid out belong to render(), which also holds the previous text.
        if (currentGuard == null
                || !currentGuard.isValid()
                || !hasPendingTimedCaption()
                || !anchorVisible()
                || pending.pages.isEmpty()) return;
        long at = currentGuard.displayPosition(pending.position);
        int next = CaptionPageExecutor.indexAt(pending.pages, at);
        pending.position = at;
        TextView text = textRef.get();
        if (next < 0 || !ownsDisplayPosition(at)) {
            if (holdingEnd(at)) {
                scheduleNextPage(at);
                return;
            }
            if (next < 0 && shownText() && inWindow(at)) {
                // A page boundary is a content change, not a reason to blank the box. The next
                // page will land before traversal; until then the last page stays painted.
                scheduleNextPage(at);
                return;
            }
            clearVisibleText(text);
            shownPage = -1;
            return;
        }
        if (next == shownPage) {
            scheduleNextPage(at);
            return;
        }
        if (layoutBilingual != bilingualContract() || planBudget != layoutBudget) {
            pending.invalidateContent();
            requestBeforeTraversal();
            return;
        }
        CaptionDisplayPage page = pending.pages.get(next);
        CaptionPresentationBudget budget = layoutBudget;
        if (text == null || budget == null) return;
        long applyStarted = SystemClock.uptimeMillis();
        int applied = applyPageText(text, page.text, budget.preferredPx, budget.width,
                budget.renderSpec, page.linePlan);
        if (applied < 0) {
            clearVisibleText(text);
            failedCaptionLayout();
            return;
        }
        Rect placement = videoGeometry.isEmpty()
                ? captionVideoBounds(hostRef.get()) : new Rect(videoGeometry);
        if (placement == null) placement = new Rect(previous);
        int planWidth = budget.width + text.getPaddingLeft() + text.getPaddingRight();
        int frameWidth = presentationDecision.frameWidth();
        int anchorWidth = !mirror.active() && frameWidth > 0
                ? Math.min(frameWidth, planWidth) : planWidth;
        if (!placement.isEmpty()) anchorWidth = Math.min(anchorWidth, placement.width());
        committedIdentity = pending.identity;
        committedPage = page;
        shownPage = next;
        commitPageBox(activityRef.get(), anchorRef.get(), text, anchorWidth, applied);
        text.invalidate();
        displayResult(
                activityRef.get(),
                "caption_page",
                "",
                true,
                budget.width,
                budget.preferredPx,
                "",
                applyStarted);
        scheduleNextPage(at);
    }

    /** Shorts captions may use the side bars above the comments, not just the scaled video image. */
    private static Rect captionVideoBounds(View host) {
        return captionVideoBounds(CaptionSurface.currentVideoBounds(host), host);
    }

    private static Rect captionVideoBounds(Rect image, View host) {
        if (image == null || host == null || !CaptionSurface.isShorts() || host.getWidth() <= 0)
            return image;
        int left = host.getPaddingLeft();
        int right = host.getWidth() - host.getPaddingRight();
        return right > left ? new Rect(left, image.top, right, image.bottom) : image;
    }

    // ---- Geometry clock ----

    private static void noteGeometry(Rect video) {
        if (!video.equals(videoGeometry)) videoGeometry.set(video);
    }

    /** Reads the cached video rectangle and moves the existing box; only on layout/motion. */
    private static void geometryFrame(boolean commitBilingual) {
        Activity a = activityRef.get();
        if (a == null) return;
        if (nothingPending() && !anchorVisible()) return;
        if (blocked()) {
            // Permission can disappear when Shorts detaches without a further time/type callback.
            // Returning alone leaves the last painted TextView on the Activity indefinitely.
            if (anchorVisible()) CaptionOverlay.denyDisplay(CaptionPlayer.ownerEpoch());
            return;
        }
        if (nothingPending() && !dragging) return;
        if (!anchorVisible() && !dragging) return;
        FrameLayout host = hostRef.get(), anchor = anchorRef.get();
        TextView text = textRef.get();
        if (guardInvalid() || host == null || anchor == null || text == null
                || !anchor.isShown() || !anchor.isAttachedToWindow() || host.getWidth() <= 0) {
            if (text instanceof CaptionStyledView styled) styled.removeBilingual();
            resetControlAvoidance();
            return;
        }
        Rect image;
        if (CaptionSurface.isShorts() || miniplayer()) {
            image = CaptionSurface.currentVideoBounds(host);
        } else {
            image = controlProjection.prepare(host)
                    ? CaptionSurface.projectedVideoBounds(controlProjection) : null;
        }
        Rect video = captionVideoBounds(image, host);
        if (video == null || video.isEmpty()
                || !miniplayer() && (video.width() < 50 || video.height() < 50)) {
            if (miniplayer()) denyDisplay(CaptionPlayer.ownerEpoch());
            if (text instanceof CaptionStyledView styled) styled.removeBilingual();
            resetControlAvoidance();
            return;
        }
        mirror.pollFont();
        if (dragging) return;
        noteGeometry(video);
        boolean replan = miniplayer()
                ? previous.width() != video.width() || previous.height() != video.height()
                : updatePresentationClass(video) || replanForStableVideo(a, text, video);
        if (replan) pending.invalidateContent();
        applyCommentScale(a, text);
        if (replan) {
            requestBeforeTraversal();
            return;
        }
        if (commitBilingual && singleBoxWidth > 0) {
            placeVisibleText(a, anchor, text, singleBoxWidth);
        } else if (hasAuxiliary() && (bilingualVideoWidth != video.width()
                || bilingualVideoHeight != video.height()
                || ((CaptionStyledView) text).bilingualFitChanged(
                        bilingualSpace(anchor, video, image), text.getScaleY()))) {
            requestVisualGeometry();
        }
        followVisibleTextTranslation(a, anchor, text, video, image);
    }

    /** Re-plan only after a settled width; pre-draw still delegates application to a frame. */
    private static boolean replanForStableVideo(Activity a, TextView text, Rect video) {
        int videoWidth = video.width();
        if (!presentationDecision.sampleStableWidth(videoWidth, boxWidth, text != null)) return false;
        float difference = Math.abs(videoWidth - boxWidth) / (float) boxWidth;
        int wide = presentationDecision.stableWide(videoWidth);
        int planPadding = wide >= presentationDecision.baseWidth()
                ? 0 : text.getPaddingLeft() + text.getPaddingRight();
        int previous = presentationDecision.frameWidth();
        if (!presentationDecision.replanStableWidth(wide, planPadding)) return false;
        int padding = text.getPaddingLeft() + text.getPaddingRight();
        CaptionDiagnostics.mark(
                a,
                "CAPTION_STABLE_REPLAN",
                "class="
                        + presentationDecision.currentClass()
                        + ";video_width=" + videoWidth
                        + ";class_width=" + presentationDecision.baseWidth()
                        + ";previous_width=" + previous
                        + ";plan_width=" + presentationDecision.frameWidth()
                        + ";difference=" + difference
                        + ";padding=" + padding);
        return true;
    }

    private static boolean computeTarget(
            Activity owner, Rect video, int width, int height, float drawnHeight) {
        if (owner == null || video == null || video.isEmpty() || width <= 0 || height <= 0)
            return false;
        boolean shorts = CaptionSurface.isShorts();
        float center;
        float saved = miniplayer() ? Float.NaN
                : dragging ? dragPosition : AiCaptionConfig.savedCaptionPosition(owner, shorts);
        boolean bilingual = bilingualContract();
        if (miniplayer()) {
            baselineSource = "MINI";
            center = video.bottom - dp(owner, 4) - drawnHeight / 2f;
        } else if (Float.isFinite(saved)) {
            baselineSource = "SAVED";
            center = video.top + video.height() * saved;
        } else if (mirror.active() && !mirror.automaticPosition(bilingual)) {
            baselineSource = "FIXED";
            center = mirror.fixedCenter(video, drawnHeight, dp(owner, 4), bilingual);
        } else {
            baselineSource = shorts ? "SHORTS" : "BOTTOM";
            center = CaptionMirrorPresentation.automaticCenter(video, drawnHeight, shorts);
        }
        int top = positionTop(owner, video, center, height, drawnHeight);
        int left = video.left + Math.round((video.width() - width) / 2f);
        // An unplanned box can still be wider than the video while the stable re-plan is being
        // prepared. Centering it (instead of clamping its left edge to the video) keeps the fitted
        // text on the video's center line; a left-aligned wider box is what put its right side
        // under the comment panel.
        nextLeft =
                width > video.width()
                        ? left
                        : Math.max(video.left, Math.min(left, video.right - width));
        controlLimit = Math.max(0, top + (height - drawnHeight) / 2f - video.top);
        nextTop = top;
        return true;
    }

    private static int positionTop(Context owner, Rect video, float center, int height, float drawnHeight) {
        int edge = dp(owner, 4);
        float inset = (height - drawnHeight) / 2f;
        int minimum = (int) Math.ceil(video.top + edge - inset);
        int maximum = (int) Math.floor(video.bottom - edge - height + inset);
        if (maximum < minimum) return Math.round(video.exactCenterY() - height / 2f);
        return Math.max(minimum, Math.min(maximum, Math.round(center - height / 2f)));
    }

    /**
     * The only placement allowed in pre-draw: translation. The anchor keeps the width, height and
     * margins the last content commit gave it; changing them here would request a layout that can
     * only be applied by the next traversal.
     */
    private static void followVisibleTextTranslation(
            Activity a, FrameLayout anchor, TextView text, Rect video, Rect image) {
        if (boxWidth <= 0 || boxHeight <= 0 || anchor == null) return;
        FrameLayout parent =
                anchor.getParent() instanceof FrameLayout ? (FrameLayout) anchor.getParent() : null;
        if (parent == null || parent != hostRef.get()) {
            // Pre-draw must never add/remove views. Ask for the next frame instead: render()
            // remounts the anchor and commits the new placement before that traversal.
            pending.invalidateContent();
            requestBeforeTraversal();
            return;
        }
        // Placement is in the anchor's own parent coordinates. Reading the video against any
        // other container (a stale hostRef) shifts the box by that container's inset.
        if (!computeTarget(a, video, boxWidth, boxHeight,
                boxHeight * text.getScaleY())) return;
        updateControlAvoidance(parent, text, image);
        int top = avoidedTop();
        CaptionPresentationDecision.translate(parent, anchor, nextLeft, top);
        CaptionDiagnostics.layout(traversal, CaptionPlayer.ownerEpoch(), controlsPhase, baselineSource,
                nextTop, sampledBand,
                Math.round(controlShift), Math.round(controlTarget), top, boxHeight);
    }

    /** Called on the main thread by the read-only player-controls observer. */
    public static void setPlayerControlsVisible(boolean visible, String phase) {
        controlsPhase = phase;
        if (controlsVisible == visible) return;
        controlsVisible = visible;
        if (!visible) {
            bottomObstacles.stop();
            sampledBand = -1;
            animateControlShift(0);
        }
        requestVisualGeometry();
    }

    private static void updateControlAvoidance(FrameLayout parent, TextView text, Rect video) {
        if (!controlsVisible || miniplayer() || CaptionSurface.isShorts()) return;
        View root = CaptionSurface.bottomControlsHost();
        // Losing the controls root for one traversal is not a hide notification.
        if (root == null || video == null || !root.isAttachedToWindow()) return;
        if (!bottomObstacles.observes(root)) {
            bottomObstacles.stop();
            bottomObstacles.start(root);
        }
        float center = nextTop + boxHeight / 2f;
        float halfHeight = boxHeight * text.getScaleY() / 2f;
        float captionTop = center - halfHeight;
        float captionBottom = center + halfHeight;
        float bandTop = bottomObstacles.bandTop(controlProjection, video);
        sampledBand = Float.isFinite(bandTop) ? Math.round(bandTop) : -1;
        boolean landscapeFullscreen = "WATCH_WHILE_FULLSCREEN".equals(CaptionPlayer.playerType())
                && parent.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        float margin = dp(parent.getContext(), landscapeFullscreen ? 8 : 4);
        controlLimit = Math.max(0, captionTop - video.top);
        float target = captionBottom <= bandTop ? 0
                : Math.min(controlLimit, captionBottom - bandTop + margin);
        if (!anchorVisible()) {
            // Re-entry after a real gap has no previous visible frame to animate from.
            cancelControlAnimation();
            controlShift = controlTarget = target;
        } else {
            animateControlShift(target);
        }
    }

    private static void animateControlShift(float target) {
        if (target == controlTarget && (controlAnimating || controlShift == target)) return;
        controlTarget = target;
        if (controlShift == target) {
            cancelControlAnimation();
            return;
        }
        controlFrom = controlShift;
        if (controlAnimating) {
            // Keep the scheduled callback and spend the actual time since its last sample.
            controlStarted = lastControlFrame;
            return;
        }
        lastControlFrame = controlStarted = -1;
        controlAnimating = true;
        Choreographer.getInstance().postFrameCallback(CONTROL_FRAME);
    }

    private static void advanceControlShift(long frameNanos) {
        lastControlFrame = frameNanos;
        if (controlStarted < 0) controlStarted = frameNanos;
        float fraction = Math.min(1f, (frameNanos - controlStarted) / 160_000_000f);
        controlShift = controlFrom + (controlTarget - controlFrom) * CONTROL_EASE.getInterpolation(fraction);
        applyControlTranslation();
        controlAnimating = fraction < 1f;
        if (controlAnimating) Choreographer.getInstance().postFrameCallback(CONTROL_FRAME);
    }

    /** A change of activity, player or Shorts page must discard the old view observations. */
    public static void controlHostChanged() {
        stopDrag();
        resetControlAvoidance();
    }

    private static void resetControlAvoidance() {
        bottomObstacles.stop();
        cancelControlAnimation();
        sampledBand = -1;
        boolean moved = controlShift != 0;
        controlShift = controlTarget = 0;
        if (moved) applyControlTranslation();
    }

    private static void cancelControlAnimation() {
        if (controlAnimating) Choreographer.getInstance().removeFrameCallback(CONTROL_FRAME);
        controlAnimating = false;
    }

    private static int avoidedTop() {
        return nextTop - Math.min(Math.round(controlShift), (int) controlLimit);
    }

    private static void applyControlTranslation() {
        FrameLayout anchor = anchorRef.get(), parent = hostRef.get();
        if (anchor != null && anchor.getParent() == parent)
            CaptionPresentationDecision.translate(parent, anchor, nextLeft, avoidedTop());
    }

    /**
     * A committed page is a content fact. When the presentation class is unchanged, a geometry
     * change only moves the box; it never re-paginates because a transient rectangle is narrower.
     * The class switch is the one event that asks for a new plan, and it follows a PlayerType
     * notification (or the first-frame fallback) rather than the animation's current rectangle.
     */
    private static boolean canReuseCommittedPage(
            float preferred, CaptionRenderSpec spec, boolean ownedCaption, int inner) {
        if (!ownedCaption
                || layoutBudget == null
                || planBudget != layoutBudget
                || pending.pages.isEmpty()
                || shownPage < 0
                || shownPage >= pending.pages.size()
                || contentWidth <= 0
                || !shownText()) return false;
        if (layoutBudget.preferredPx != preferred
                || layoutBudget.width != inner
                || !layoutBudget.renderSpec.measurementKey().equals(spec.measurementKey()))
            return false;
        CaptionDisplayPage page = pending.pages.get(shownPage);
        return page.linePlan != null
                && page.contains(pending.position)
                && ownsDisplayPosition(pending.position);
    }

    private static void resetGeometry() {
        videoGeometry.setEmpty();
        presentationDecision.resetSamples();
        boxWidth = 0;
        boxHeight = singleBoxWidth = 0;
        boxClass = null;
        contentWidth = 0;
        stableTextWidth = 0;

        nextPageAt = 0;
    }

    /** The player authority and display are sampled here; only the decision is delegated. */
    private static boolean updatePresentationClass(Rect video) {
        Activity a = activityRef.get();
        if (a == null || video == null) return false;
        DisplayMetrics metrics = a.getResources().getDisplayMetrics();
        int screenWidth = metrics.widthPixels, screenHeight = metrics.heightPixels;
        boolean shorts = CaptionSurface.isShorts();
        String type = !shorts && screenWidth > screenHeight
                ? CaptionPlayer.playerType() : "";
        CaptionPresentationDecision.Kind next = presentationDecision.classToCommit(
                video, screenWidth, screenHeight, shorts, type);
        return next != null
                && commitPresentationClass(a, next, video, screenWidth, screenHeight, shorts);
    }

    /**
     * The one continuous size law: r = on-screen video short side / screen short side.
     *
     * <p>At r = 1 (the video fills the short side) it is the full endpoint; at r = 9/16 it is the
     * detail endpoint; in between it is linear in that ratio. Both endpoints are the existing
     * reference sizes scaled from a 1264 px short side, so no class interpolation is needed and
     * the same expression holds in landscape and portrait.
     */
    static float glyphHeightPxForVideo(
            int tier, int screenWidth, int screenHeight, float videoShortOnScreen) {
        int screenShort = Math.min(screenWidth, screenHeight);
        if (screenShort <= 0) return 0f;
        float density = screenShort / CaptionPresentationDecision.REFERENCE_SHORT_SIDE_PX;
        float full = SubtitleStyleMetrics.fullScreenGlyphHeightPx(tier) * density;
        float detail = SubtitleStyleMetrics.detailGlyphHeightPx(tier) * density;
        float r = videoShortOnScreen / (float) screenShort;
        float t = clamp((1f - r) / (1f - 9f / 16f), 0f, 1f);
        return full + (detail - full) * t;
    }

    /** The text scale that maps the current layout size to [glyphPx] on screen; 0 means skip. */
    static float captionScale(float glyphPx, float glyphLocalPx, float anchorScale) {
        if (!(glyphPx > 0f) || !(glyphLocalPx > 0f) || !(anchorScale > 0f)) return 0f;
        float scale = glyphPx / (glyphLocalPx * anchorScale);
        return Float.isNaN(scale) || Float.isInfinite(scale) ? 0f : scale;
    }

    private static float clamp(float value, float minimum, float maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private static final Matrix ANCHOR_TO_GLOBAL = new Matrix(), SURFACE_TO_GLOBAL = new Matrix();
    private static final float[] MATRIX_VALUES = new float[9];

    /**
     * sqrt(|det|) of a global transform. A degenerate matrix (the animation has collapsed the
     * node) falls back to MSCALE_X; a non-positive result means "no evidence", not scale 1.
     */
    private static float matrixScale(Matrix matrix) {
        matrix.getValues(MATRIX_VALUES);
        float determinant =
                MATRIX_VALUES[Matrix.MSCALE_X] * MATRIX_VALUES[Matrix.MSCALE_Y]
                        - MATRIX_VALUES[Matrix.MSKEW_X] * MATRIX_VALUES[Matrix.MSKEW_Y];
        float scale = (float) Math.sqrt(Math.abs(determinant));
        if (!(scale > 0f) || Float.isNaN(scale) || Float.isInfinite(scale))
            scale = MATRIX_VALUES[Matrix.MSCALE_X];
        return scale > 0f && !Float.isNaN(scale) && !Float.isInfinite(scale) ? scale : 0f;
    }

    /**
     * The whole visual-size calculation. The outer anchor supplies the scale this layer inherits;
     * the surface supplies the video's current on-screen short side. The text's own scale is the
     * correction, so it never feeds back into the anchor matrix.
     */
    static void applyCommentScale(Activity a, TextView text) {
        applyCommentScale(
                a,
                anchorRef.get(),
                CaptionSurface.currentSurfaceView(),
                text,
                presentationTier);
    }

    static void applyCommentScale(
            Activity a, FrameLayout anchor, View surface, TextView text, int tier) {
        if (text == null || a == null || anchor == null || surface == null) return;
        if (tier < 0) return;
        DisplayMetrics metrics = a.getResources().getDisplayMetrics();
        int screenWidth = metrics.widthPixels, screenHeight = metrics.heightPixels;
        int screenShort = Math.min(screenWidth, screenHeight);
        int localShort = Math.min(surface.getWidth(), surface.getHeight());
        if (screenShort <= 0 || localShort <= 0) return;
        ANCHOR_TO_GLOBAL.reset();
        anchor.transformMatrixToGlobal(ANCHOR_TO_GLOBAL);
        float anchorScale = matrixScale(ANCHOR_TO_GLOBAL);
        if (anchorScale <= 0f) return;
        SURFACE_TO_GLOBAL.reset();
        surface.transformMatrixToGlobal(SURFACE_TO_GLOBAL);
        float surfaceScale = matrixScale(SURFACE_TO_GLOBAL);
        if (surfaceScale <= 0f) return;
        float glyphPx;
        if (text instanceof CaptionStyledView && mirror.active()) {
            glyphPx = layoutGlyphInkPx;
        } else if (CaptionSurface.isShorts()) {
            // Shorts keeps the detail endpoint it has always used, now against the same density.
            glyphPx =
                    SubtitleStyleMetrics.detailGlyphHeightPx(tier)
                            * screenShort
                            / CaptionPresentationDecision.REFERENCE_SHORT_SIDE_PX;
        } else {
            glyphPx =
                    glyphHeightPxForVideo(
                            tier,
                            screenWidth,
                            screenHeight,
                            localShort * surfaceScale);
        }
        // gLocal is the ink height cached when the layout was committed. This method runs in
        // pre-draw every frame and must not measure the Paint; a non-positive cache means no
        // layout has been committed yet, so keep the existing "skip, do not set scale" semantics.
        float glyphLocalPx = layoutGlyphInkPx;
        if (!(glyphLocalPx > 0f)) return;
        // The painted size follows the displayed glyph, not the instantaneous law target: a layout
        // inset can move the target by tens of percent in one frame, and the box must not jump.
        noteGlyphTarget(glyphPx);
        // While a new plan is being prepared the committed text can still be wider than the video.
        // A proportional draw-time fit keeps the already-laid-out text inside the video without
        // changing its line count or requesting a layout. The fit disappears when the re-plan
        // lands, because the new page plan is then narrower than the video.
        float fit = 1f;
        int videoWidth = videoGeometry.width();
        int contentWidth = stableTextWidth;
        if (boxClass == presentationDecision.currentClass()
                && contentWidth > 0
                && videoWidth > 0
                && videoWidth < contentWidth) fit = videoWidth / (float) contentWidth;
        float scale = captionScale(glyphTransition.displayedPx(), glyphLocalPx, anchorScale) * fit;
        if (!(scale > 0f) || Float.isNaN(scale) || Float.isInfinite(scale)) return;
        text.setPivotX(text.getWidth() / 2f);
        text.setPivotY(text.getHeight() / 2f);
        if (Math.abs(text.getScaleX() - scale) > .002f
                || Math.abs(text.getScaleY() - scale) > .002f) {
            text.setScaleX(scale);
            text.setScaleY(scale);
            if (text instanceof CaptionStyledView styled && styled.bilingualVisible()) anchor.invalidate();
        }
    }

    /**
     * Sets the target of the painted glyph. A change inside 2% is followed directly; a larger one
     * starts one linear transition of 180 ms. Starting a transition only
     * records a frame callback; the value itself is advanced by {@link #advanceDisplayedGlyph} on
     * frame times, never by a timer.
     */
    private static void noteGlyphTarget(float target) {
        if (glyphTransition.noteTarget(target)) scheduleGlyphFrame();
    }

    /** Advances numerical state, retaining Android callback coalescing in this adapter. */
    static boolean advanceDisplayedGlyph(long frameTimeNanos) {
        boolean needsFrame = glyphTransition.advance(frameTimeNanos);
        if (needsFrame) scheduleGlyphFrame();
        return needsFrame;
    }

    private static void scheduleGlyphFrame() {
        if (glyphFrameScheduled) return;
        glyphFrameScheduled = true;
        Choreographer.getInstance().postFrameCallback(GLYPH_FRAME);
    }

    /** The painted glyph height, for the frame-clock tests and diagnostics. */
    static float displayedGlyphPx() {
        return glyphTransition.displayedPx();
    }

    /** Starts a target without a View, so the frame-clock interpolation can be tested directly. */
    static void noteGlyphTargetForTests(float target) {
        noteGlyphTarget(target);
    }

    static void resetGlyphForTests() {
        resetDisplayedGlyph();
    }

    private static void resetDisplayedGlyph() {
        glyphTransition.reset();
        glyphFrameScheduled = false;
    }

    /** Ends a pending 180 ms step at its target; tests that assert final sizes use this. */
    static void settleDisplayedGlyphForTests() {
        glyphTransition.settle();
    }

    private static void resetCommentScale(TextView text) {
        resetDisplayedGlyph();
        if (text != null && (text.getScaleX() != 1f || text.getScaleY() != 1f)) {
            text.setScaleX(1f);
            text.setScaleY(1f);
        }
    }

    private static boolean commitPresentationClass(
            Activity a,
            CaptionPresentationDecision.Kind next,
            Rect video,
            int screenWidth,
            int screenHeight,
            boolean shorts) {
        TextView text = textRef.get();
        int padding =
                text == null
                        ? dp(a, 6) * 2
                        : text.getPaddingLeft() + text.getPaddingRight();
        int videoWidth = presentationDecision.prepareClassCommit(
                next, video, screenWidth, screenHeight, shorts);
        float classGlyph =
                CaptionPresentationDecision.glyphHeightPx(
                        AiCaptionConfig.displayStyle(a).captionSizeTier,
                        screenWidth,
                        screenHeight,
                        next);
        presentationDecision.finishClassCommit(next);
        stableTextWidth = 0;

        CaptionDiagnostics.mark(
                a,
                "CAPTION_PRESENTATION_CLASS",
                "class="
                        + next
                        + ";video=" + video.flattenToString()
                        + ";screen=" + screenWidth
                        + "x" + screenHeight
                        + ";full_width="
                        + CaptionPresentationDecision.referenceVideoWidth(screenWidth, screenHeight)
                        + ";layout_video_width=" + videoWidth
                        + ";class_frame_width=" + presentationDecision.frameWidth()
                        + ";glyph_height_px=" + classGlyph
                        + ";reduced_width=" + presentationDecision.reducedWidth()
                        + ";padding=" + padding);
        return true;
    }

    /**
     * Plans the page the model's next reading mode will need. A PlayerType event is the earliest
     * reliable statement of that mode, so this is the only speculative planning trigger; there is
     * no timer and no per-frame probe. The key mirrors the width/glyph decisions of render(), so
     * the commit asks for the plan this method already built.
     */
    private static void prefetchPlayerClass(String type) {
        Activity a = activityRef.get();
        if (a == null
                || mirror.active()
                || pending.status
                || pending.waiting
                || !hasPendingTimedCaption() || currentGuard == null || currentGuard.sourceOnly()) return;
        DisplayMetrics metrics = a.getResources().getDisplayMetrics();
        int screenWidth = metrics.widthPixels, screenHeight = metrics.heightPixels;
        boolean shorts = CaptionSurface.isShorts();
        CaptionPresentationDecision.Kind target =
                presentationDecision.prefetchClass(type, screenWidth, screenHeight, shorts);
        if (target == null || target == presentationDecision.currentClass()) return;
        TextView text = textRef.get();
        if (text == null) return;
        FrameLayout host = hostRef.get();
        Rect video = host == null ? null : captionVideoBounds(host);
        if (video == null && !videoGeometry.isEmpty()) video = new Rect(videoGeometry);
        if (video == null || video.width() <= 0) return;
        int padding = text.getPaddingLeft() + text.getPaddingRight();
        int width = presentationDecision.prefetchWidth(
                target, video, screenWidth, screenHeight, shorts);
        int inner = Math.max(1, width - padding);
        int tier =
                presentationTier >= 0
                        ? presentationTier
                        : AiCaptionConfig.displayStyle(a).captionSizeTier;
        CaptionRenderSpec spec = pending.spec.withPaint(text);
        CaptionPresentationBudget budget = classBudget(text, spec, inner, tier,
                screenWidth, screenHeight, target);
        String key = planKey(budget, spec);
        LAYOUTS.prefetch(key, pendingPlan(budget, spec));
    }

    private static java.util.function.Supplier<List<CaptionDisplayPage>> pendingPlan(
            CaptionPresentationBudget budget, CaptionRenderSpec spec) {
        String text = pending.text;
        long start = pending.start, end = pending.end;
        CaptionEventTimeline timeline = pending.timeline;
        return () -> CaptionActions.displayPages(text, start, end, budget, spec, timeline);
    }

    private static CaptionPresentationBudget classBudget(TextView text, CaptionRenderSpec spec,
            int width, int tier, int screenWidth, int screenHeight, CaptionPresentationDecision.Kind kind) {
        float preferred = SubtitleStyleMetrics.textSizePxForGlyphHeight(text.getPaint(),
                CaptionPresentationDecision.glyphHeightPx(tier, screenWidth, screenHeight, kind));
        float minimum = SubtitleStyleMetrics.textSizePxForGlyphHeight(text.getPaint(),
                CaptionPresentationDecision.glyphHeightPx(0, screenWidth, screenHeight, kind));
        return new CaptionPresentationBudget(width, minimum, preferred, spec);
    }

    // ---- Render ----

    private static void render() {
        if (suspended) return;
        RenderGuard owner = currentGuard;
        try {
            renderCaption();
            if (owner != null && owner == currentGuard && committedCaptionVisible()) {
                boolean acquiring = !NativeCaptionBridge.suppressNativeDraw();
                if (!owner.onDrawn()) {
                    hideView();
                    traceDisplay("REJECTED");
                } else if (acquiring) {
                    ensureTouchProxy(activityRef.get());
                    traceDisplay("ACQUIRED");
                }
            } else if (anchorVisible() && !NativeCaptionBridge.suppressNativeDraw()) {
                hideView();
                traceDisplay("UNMASKED");
            }
        } catch (RuntimeException fault) {
            if (!NativeCaptionBridge.suppressNativeDraw()) hideView();
            if (owner == null) throw fault;
            owner.onDisplayFault(fault);
        }
    }

    private static void renderCaption() {
        pending.surfaceScanned = false;
        final long applyStarted = SystemClock.uptimeMillis();
        boolean forceContent = pending.contentNow;
        pending.contentNow = false;
        Activity a = activityRef.get();
        if (guardInvalid()) {
            hideView();
            displayResult(a, "suppressed", "owner_invalid", false, 0, 0, "", applyStarted);
            return;
        }
        if (dragging && !blocked()) {
            deferredDragRender = true;
            deferredDragClear = false;
            return;
        }
        if (currentGuard != null) pending.position = currentGuard.displayPosition(pending.position);
        boolean timed = pending.timed();
        if (timed && !inWindow(pending.position)) {
            if (holdingEnd(pending.position)) return;
            TextView stale = textRef.get();
            if (stale != null) stale.setText("");
            shownPage = -1;
            hideContent();
            pending.dirty = true;
            displayResult(a, "empty", "outside_owned_window", false, 0, 0, "", applyStarted);
            return;
        }
        // A time expiry is authoritative even while a geometry frame is queued.
        if (playerRenderTask != null && !applyingPlayerRender) {
            requestPlayerRender();
            return;
        }
        if (a == null
                || a.isFinishing()
                || a.isDestroyed()
                || nothingPending()
                || miniplayer() && (pending.status || pending.waiting)
                || blocked()
                || guardInvalid()) {
            hideView();
            if (a != null && blocked())
                displayResult(a, "suppressed", "player_suppressed", false, 0, 0, "", applyStarted);
            return;
        }
        if (!attach(a)) return;
        FrameLayout host = hostRef.get(), anchor = anchorRef.get();
        TextView text = textRef.get();
        CaptionRenderSpec displaySpec = pending.spec;
        if (pending.status || pending.waiting) {
            String code = CaptionTextResolver.locale(a).toLanguageTag();
            displaySpec = new CaptionRenderSpec(code, CaptionLanguageProfile.fromCode(code), false);
        }
        displaySpec.apply(text);
        Rect b = captionVideoBounds(host);
        if (b == null || CaptionPlayer.consumeSurfaceDirty()) {
            // Rediscover a rebuilt surface, but never substitute the player container: that was a
            // one-frame geometry jump. No surface at all keeps the verified page where it is.
            CaptionSurface.refresh();
            lastScan = SystemClock.uptimeMillis();
            b = captionVideoBounds(host);
            if (b == null) b = captionVideoBounds(CaptionSurface.refreshedVideoBounds(host), host);
        }
        if (b == null || b.isEmpty() || !miniplayer() && (b.width() < 50 || b.height() < 50)) {
            // A player rebuild can expose no surface for a frame. Keep the already-verified page
            // in place instead of flashing it off; a real close/compact is handled by the
            // authority before this point.
            if (anchorVisible() && !miniplayer()) return;
            layoutBudget = null;
            groupingBudget = null;
            planBudget = null;
            hideView();
            return;
        }
        boolean shorts = CaptionSurface.isShorts();
        DisplayMetrics metrics = a.getResources().getDisplayMetrics();
        int screenWidth = metrics.widthPixels, screenHeight = metrics.heightPixels;
        noteGeometry(b);
        boolean classChanged = !miniplayer() && updatePresentationClass(b);
        if (classChanged) {
            forceContent = true;
            pending.contentNow = false;
        }
        if (!pending.dirty
                && !forceContent
                && !classChanged
                && b.equals(previous)
                && screenWidth == previousScreenWidth
                && shorts == previousShorts
                && presentationDecision.currentClass() == previousClass
                && (anchor.getVisibility() == View.VISIBLE
                        || anchor.getVisibility() == View.GONE
                                && pending.identity.equals(lastBlankIdentity))) return;
        previousShorts = shorts;
        previousClass = presentationDecision.currentClass();
        pending.dirty = false;
        previous.set(b);
        // A new surface is committed only outside a player transition.
        if (guardedExpansion() && !shorts) {
            hideView();
            return;
        }
        previousScreenWidth = screenWidth;
        AiCaptionConfig.Appearance cfg = AiCaptionConfig.displayStyle(a);
        // Resolve the tier once per content commit.
        presentationTier = cfg.captionSizeTier;
        int width =
                !miniplayer() && presentationDecision.frameWidth() > 0
                        ? presentationDecision.frameWidth()
                        : CaptionPresentationDecision.readingWidth(b.width(), shorts);
        // The committed class width is the stable reading width for this mode. A transition frame
        // must not narrow the plan: that would re-paginate the caption while the player animates.
        int automaticWidth = width;
        float singleSize = mirror.active() ? mirror.textSize(b, metrics) : 0f;
        float officialSize = singleSize;
        int officialPadding = 0;
        Typeface officialFont = null;
        boolean dual = bilingualContract();
        if (mirror.active()) {
            width = mirror.width(width, b.width(), dual, miniplayer());
            mirror.pollFont();
            officialFont = mirror.typeface();
            if (dual) {
                officialSize = mirror.rowSize(b, metrics, false);
                officialFont = mirror.bilingualPrimary(PRIMARY_FONT_READY);
            }
            officialPadding = mirror.padding(officialRow().edge(), metrics.density, officialSize);
            if (dual) officialPadding = Math.max(officialPadding, mirror.padding(
                    mirror.appearance().bilingual().secondary().edge(), metrics.density,
                    mirror.rowSize(b, metrics, true)));
        }
        width = Math.min(width, screenWidth);
        int padding = mirror.active() ? 2 * officialPadding : text.getPaddingLeft() + text.getPaddingRight();
        int inner = Math.max(1, width - padding);
        CaptionRenderSpec measuredSpec = mirror.active()
                ? displaySpec.withPaint(text, officialFont, dual
                        ? "dual/" + mirror.appearance().bilingual().primary().fontId() + "/" + officialPadding
                        : mirror.measurementIdentity(officialPadding))
                : displaySpec.withPaint(text);
        CaptionPresentationBudget nextBudget = mirror.active()
                ? new CaptionPresentationBudget(inner, officialSize, officialSize, measuredSpec)
                : classBudget(text, measuredSpec, inner, presentationTier, screenWidth, screenHeight,
                        presentationDecision.currentClass());
        float preferred = nextBudget.preferredPx, minimum = nextBudget.minimumPx;
        boolean caption = !pending.status && !pending.waiting && !pending.text.isEmpty();
        // Source cues and ASR windows are already segmented. Keep their exact text and
        // line breaks while applying the same temporal and surface gates as model pages.
        boolean ownedCaption = caption && timed && currentGuard != null && !currentGuard.sourceOnly();
        if (!forceContent
                && !classChanged
                && canReuseCommittedPage(preferred, measuredSpec, ownedCaption, inner)) {
            // The video moved or resized inside the same presentation class. Keep its page plan,
            // text width and line breaks; only the class-width centering anchor follows the video.
            placeVisibleText(a, anchor, text, width);
            showAnchor(anchor);
            return;
        }
        planBudget = nextBudget;
        float size = preferred;
        String shown = pending.text;
        String mode = pending.status ? "status" : "caption";
        pending.pages =
                ownedCaption ? currentPlan(planBudget, measuredSpec) : Collections.emptyList();
        shownPage =
                hasPendingTimedCaption() && !ownsDisplayPosition(pending.position)
                        ? -1
                        : CaptionPageExecutor.indexAt(pending.pages, pending.position);
        if (shownPage >= 0) {
            shown = pending.pages.get(shownPage).text;
            if (pending.pages.size() > 1) mode = "caption_page";
        } else if (!ownedCaption) {
            while (size > minimum && lineCount(shown, size, inner, measuredSpec) > 2)
                size = Math.max(minimum, size - .5f);
        }

        if (ownedCaption && !pending.pages.isEmpty()) {
            // The box width is the widest line of this event, so a page change never changes the
            // width. Its height is the current page's own line count: a one-line page must not
            // inherit two-line padding from a different page of the same event.
            int maxLine = 0;
            for (CaptionDisplayPage page : pending.pages) {
                if (page.linePlan == null) continue;
                maxLine =
                        Math.max(
                                maxLine,
                                (int)
                                        Math.ceil(
                                                Math.max(
                                                        page.linePlan.line1Px,
                                                        page.linePlan.line2Px)));
            }
            if (maxLine > 0) stableTextWidth = Math.min(inner, Math.max(1, maxLine + 2)) + padding;
        }
        String reason = shown.isEmpty() && currentGuard != null ? currentGuard.blankReason() : "";
        if (ownedCaption && pending.pages.isEmpty() && !pending.layoutFailed) {
            // Waiting is not a failed measurement. Keep only a still-owned, committed page.
            boolean hold = shownText() && committedIdentity.equals(pending.identity)
                    && committedPage != null && committedPage.contains(pending.position)
                    && ownsDisplayPosition(pending.position);
            if (hold) holdingLayout();
            else if (anchorVisible()) hideContent();
            displayResult(a, hold ? "caption_hold" : "layout_pending", "preparing_layout",
                    hold, inner, size, "", applyStarted);
            return;
        }
        if (ownedCaption && shownPage < 0) {
            shown = "";
            mode = "overflow_status";
            reason = pending.pages.isEmpty() ? "unprojectable_pixel_width" : "outside_owned_window";
        } else if (!ownedCaption && lineCount(shown, size, inner, measuredSpec) > 2) {
            shown = "";
            mode = "original_fallback";
        }
        if (mirror.active()) mirror.prepare(text, officialPadding, officialFont);
        text.setTextSize(TypedValue.COMPLEX_UNIT_PX, size);
        text.setSingleLine(false);
        text.setMaxLines(2);
        text.setEllipsize(null);
        text.setAutoSizeTextTypeWithDefaults(TextView.AUTO_SIZE_TEXT_TYPE_NONE);
        text.setTextColor(pending.status ? 0xE6FFFFFF : Color.WHITE);
        int compact = 0;
        if (!shown.isEmpty()) {
            CaptionLinePlan line = ownedCaption && shownPage >= 0
                    ? pending.pages.get(shownPage).linePlan : null;
            compact = applyPageText(text, shown, size, inner, measuredSpec, line);
            if (compact < 0) {
                shown = "";
                mode = "overflow_status";
                reason = "measurement_mismatch";
                if (ownedCaption && !retryLayout()) reason = "unprojectable_pixel_width";
            } else {
                applyCommentScale(a, text);
            }
        }
        String detail =
                "id="
                        + pending.identity
                        + ";mode=" + mode
                        + ";available_width_px=" + inner
                        + ";effective_frame_width_px="
                        + (inner + padding)
                        + ";measured_width_px="
                        + Math.max(0, compact);
        if (shown.isEmpty()) {
            clearVisibleText(text);
            if (caption && (!ownedCaption || pending.layoutFailed)) failedCaptionLayout();
            lastBlankIdentity = pending.identity;
            if (ownedCaption && !reason.isEmpty())
                presentationDiagnostics(
                        a, pending.text, preferred, inner, pending.end - pending.start, reason);
            if (mode.equals("overflow_status") && !detail.equals(lastNotice))
                CaptionDiagnostics.mark(a, "REBUILD_LAYOUT_FALLBACK", detail + ";reason=" + reason);
            lastNotice = detail;
            displayResult(a, mode, reason, false, inner, size, detail, applyStarted);
            return;
        }
        lastBlankIdentity = null;
        ((CaptionStyledView) text).appearance(officialRow(),
                SubtitleStyleMetrics.alpha(cfg.backgroundOpacity));
        // Time and owner are sampled again at UI application, after the potentially expensive
        // layout.
        if (currentGuard != null) {
            if (!currentGuard.isValid()) {
                clearVisibleText(text);
                displayResult(
                        a, "empty", "owner_invalid", false, inner, size, detail, applyStarted);
                return;
            }
            long latest = currentGuard.displayPosition(pending.position);
            if (timed && !inWindow(latest)) {
                pending.position = latest;
                text.setText("");
                shownPage = -1;
                hideContent();
                pending.dirty = true;
                displayResult(
                        a, "empty", "outside_owned_window", false, inner, size, "", applyStarted);
                return;
            }
            pending.position = latest;
            if (ownedCaption && CaptionPageExecutor.indexAt(pending.pages, latest) != shownPage) {
                pending.dirty = true;
                if (!reconcilingDisplayTime) {
                    reconcilingDisplayTime = true;
                    try {
                        render();
                    } finally {
                        reconcilingDisplayTime = false;
                    }
                } else {
                    clearVisibleText(text);
                    requestPlayerRender();
                }
                return;
            }
        }
        if (ownedCaption && text.getMeasuredHeight() > b.height()) {
            clearVisibleText(text);
            failedCaptionLayout();
            presentationDiagnostics(
                    a, shown, size, inner, pending.end - pending.start, "hard_textview_geometry");
            displayResult(
                    a, "empty", "hard_textview_geometry", false, inner, size, detail, applyStarted);
            return;
        }
        if (ownedCaption) {
            CaptionDisplayPage page = pending.pages.get(shownPage);
            presentationDiagnostics(
                    a,
                    shown,
                    size,
                    compact - text.getPaddingLeft() - text.getPaddingRight(),
                    page.end - page.start,
                    "");
        }
        // The page and its measured box are now the committed content. A later geometry frame may
        // move this box, but it may not re-wrap or re-paginate it while it still fits.
        committedIdentity = pending.identity;
        committedPage = ownedCaption ? pending.pages.get(shownPage) : null;
        layoutBudget = planBudget;
        layoutBilingual = dual;
        // Keep semantic grouping stable when only the secondary row is switched.
        if (dual) {
            int singleWidth = mirror.width(automaticWidth, b.width(), false, miniplayer());
            int singlePadding = mirror.padding(metrics.density, singleSize);
            var singleSpec = displaySpec.withPaint(text, mirror.typeface(),
                    mirror.measurementIdentity(singlePadding));
            groupingBudget = new CaptionPresentationBudget(
                    Math.max(1, Math.min(singleWidth, screenWidth) - 2 * singlePadding),
                    singleSize, singleSize, singleSpec);
        } else {
            groupingBudget = planBudget;
        }
        scheduleNextPage(pending.position);
        commitPageBox(a, anchor, text, width, compact);
        if (!bilingualDrawAllowed()) ((CaptionStyledView) text).removeBilingual();
        layoutHoldSince = -1;
        showAnchor(anchor);
        if ((mode.equals("original_fallback") || mode.equals("overflow_status"))
                && !detail.equals(lastNotice))
            CaptionDiagnostics.mark(a, "REBUILD_LAYOUT_FALLBACK", detail);
        lastNotice = detail;
        displayResult(
                a,
                mode,
                pending.waiting ? "pending_translation" : "",
                true,
                inner,
                size,
                detail,
                applyStarted);
    }

    /**
     * A page whose real measurement does not fit gets one fresh layout; a second failure marks it
     * unprojectable so the box stays honestly empty.
     *
     * @return false when it gave up
     */
    private static boolean retryLayout() {
        if (pending.retried) {
            pending.layoutFailed = true;
            return false;
        }
        pending.retried = true;
        LAYOUTS.remove(pending.layout);
        pending.dirty = true;
        final String identity = pending.identity;
        long command = COMMAND.get();
        MAIN.post(
                () -> {
                    if (command == COMMAND.get() && identity.equals(pending.identity)) {
                        pending.invalidateContent();
                        lastBlankIdentity = null;
                        render();
                    }
                });
        return true;
    }

    // ---- Measuring and placing ----

    /**
     * Both the ordinary render and the prepared-page advance apply the same content geometry.
     *
     * @return the box width in pixels, or -1 when the text does not fit even at full width
     */
    private static int applyPageText(TextView view, String text, float size, int width,
            CaptionRenderSpec spec, CaptionLinePlan line) {
        int fixedWidth = bilingualContract()
                ? width + view.getPaddingLeft() + view.getPaddingRight() : stableTextWidth;
        int applied = CaptionStyledView.applyVisibleText(view, text, size, width, spec, line, fixedWidth);
        if (applied >= 0)
            layoutGlyphInkPx = SubtitleStyleMetrics.measuredGlyphHeightPx(view.getPaint());
        return applied;
    }

    private static void clearVisibleText(TextView text) {
        if (dragging && !guardInvalid() && !blocked()) {
            deferredDragRender = false;
            deferredDragClear = true;
            nextPageAt = 0;
            return;
        }
        if (text != null) text.setText("");
        hideContent();
    }

    private static void commitPageBox(Activity owner, FrameLayout anchor, TextView text,
            int width, int measuredWidth) {
        contentWidth = Math.max(0, measuredWidth);
        placeVisibleText(owner, anchor, text, width);
    }

    private static void showAnchor(FrameLayout anchor) {
        if (anchor.getVisibility() == View.VISIBLE) return;
        anchor.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        anchor.setVisibility(View.VISIBLE);
    }

    private static void placeVisibleText(
            Activity owner, FrameLayout anchor, TextView text, int anchorWidthPx) {
        if (owner == null || anchor == null || text == null) return;
        FrameLayout parent =
                anchor.getParent() instanceof FrameLayout ? (FrameLayout) anchor.getParent() : null;
        if (parent == null || parent != hostRef.get()) {
            // The anchor was re-parented by a player rebuild. Placement must follow the real parent
            // (and its inset), so remount once before reading coordinates.
            if (!attach(owner)) return;
            anchor = anchorRef.get();
            text = textRef.get();
            parent =
                    anchor != null && anchor.getParent() instanceof FrameLayout
                            ? (FrameLayout) anchor.getParent()
                            : null;
            if (anchor == null || text == null || parent == null) return;
        }
        // Place against the anchor's actual parent. captionVideoBounds(parent) is
        // CaptionSurface.relative(surface, parent): using a stale hostRef here shifted the box by
        // the difference between the two containers.
        Rect video = captionVideoBounds(parent);
        if (video == null || video.isEmpty()) return;
        // Keep the committed/class width even when the video is temporarily narrower: shrinking
        // the anchor to the video here would cancel the very difference the stable re-plan needs
        // to see, and the draw-time fit already keeps the text inside the video until it lands.
        singleBoxWidth = Math.max(1, anchorWidthPx);
        CaptionStyledView styled = (CaptionStyledView) text;
        Rect image = CaptionSurface.currentVideoBounds(parent);
        updateBilingual(anchor, styled, video, image);
        boolean bilingualProfile = drawBilingualProfile(styled);
        int width = bilingualProfile ? styled.stackWidth() : singleBoxWidth;
        int height = bilingualProfile ? styled.stackHeight() : text.getMeasuredHeight();
        if (!computeTarget(owner, video, width, height, height * text.getScaleY())) return;
        boxWidth = width;
        boxHeight = height;
        if (!anchorVisible() && controlsVisible && !miniplayer() && !CaptionSurface.isShorts()
                && controlProjection.prepare(parent))
            updateControlAvoidance(parent, text, image);
        boxClass = presentationDecision.currentClass();
        CaptionPresentationDecision.position(parent, anchor, nextLeft, avoidedTop(), boxWidth, boxHeight);
        if (anchor.isLayoutRequested() || text.isLayoutRequested()
                || anchor.getWidth() != width || anchor.getHeight() != height
                || text.getWidth() != text.getMeasuredWidth()
                || text.getHeight() != text.getMeasuredHeight()) {
            // The player may defer its own traversal during fullscreen entry. Commit only our
            // measured subtree now: new text must never draw through the preceding page's bounds.
            // Geometry-only pre-draw uses translate(), and never enters this content commit.
            anchor.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            int left = parent.getPaddingLeft(), top = parent.getPaddingTop();
            anchor.layout(left, top, left + width, top + height);
            applyCommentScale(owner, text);
        }
    }

    private static int lineCount(String value, float sizePx, int width, CaptionRenderSpec spec) {
        return spec.layout(value, sizePx, width).getLineCount();
    }

    // ---- Diagnostics ----

    private static void displayResult(
            Activity a,
            String mode,
            String reason,
            boolean visible,
            int width,
            float size,
            String detail,
            long applyStarted) {
        if (a == null) return;
        TextView view = textRef.get();
        String shown = visible && view != null ? view.getText().toString() : "";
        String projection =
                "|font="
                        + (layoutBudget == null ? "" : layoutBudget.renderSpec.measurementKey())
                        + "|event=" + pending.identity
                        + "|owner=" + CaptionPlayer.ownerEpoch();
        String key =
                pending.identity
                        + "|" + mode
                        + "|" + reason
                        + "|" + visible
                        + "|" + shown
                        + "|" + shownPage
                        + "|" + width
                        + "|" + size
                        + projection;
        if (key.equals(lastDisplayResult)) return;
        lastDisplayResult = key;
        long elapsed = Math.max(0, SystemClock.uptimeMillis() - applyStarted);
        String result =
                (detail.isEmpty() ? "id=" + pending.identity + ";mode=" + mode : detail)
                        + ";ui_applied=true;visible=" + visible
                        + ";reason=" + reason
                        + ";render_position=" + pending.position
                        + ";window=" + pending.start
                        + "-" + pending.end
                        + ";applied_wall_ms=" + System.currentTimeMillis()
                        + ";applied_uptime_ms=" + SystemClock.uptimeMillis()
                        + ";dispatch_uptime_ms=" + applyStarted
                        + ";main_apply_elapsed_ms=" + elapsed
                        + ";desired_box_width_px="
                        + (view == null ? 0 : view.getLayoutParams().width)
                        + ";measured_box_width_px="
                        + (view == null ? 0 : view.getMeasuredWidth())
                        + ";laid_out_box_width_px="
                        + (view == null ? 0 : view.getWidth());
        CaptionCredentialRef credential =
                currentGuard == null ? CaptionCredentialRef.NONE : currentGuard.credential();
        CaptionDiagnostics.mark(a, "REBUILD_DISPLAY_RESULT", result, credential);
    }

    private static void presentationDiagnostics(
            Activity a, String shown, float size, int width, long duration, String reason) {
        String notice =
                pending.identity
                        + "|" + pending.spec.targetCode
                        + "|" + shown
                        + "|" + size
                        + "|" + width
                        + "|" + duration
                        + "|" + reason
                        + "|" + shownPage;
        if (notice.equals(lastPresentationNotice)) return;
        lastPresentationNotice = notice;
        CaptionDisplayPage page =
                shownPage >= 0 && shownPage < pending.pages.size()
                        ? pending.pages.get(shownPage)
                        : null;
        CaptionLanguageProfile profile = pending.spec.profile;
        int readingUnits = pending.spec.readingUnits(shown);
        double readingCps = duration > 0 ? readingUnits * 1000.0 / duration : 0;
        String detail =
                "id="
                        + pending.identity
                        + ";target_code=" + pending.spec.targetCode
                        + ";presentation_policy=" + pending.spec.presentationPolicy
                        + ";duration_ms=" + duration
                        + ";available_width_px=" + width
                        + ";reading_units=" + readingUnits
                        + ";reading_rate_limit=" + profile.referenceCps
                        + ";reading_cps="
                        + String.format(Locale.ROOT, "%.2f", readingCps)
                        + ";page_density_over_limit="
                        + (readingCps > profile.referenceCps)
                        + ";minimum_page_wall_ms=" + profile.minimumPageMs
                        + ";maximum_recommended_page_wall_ms=" + profile.softPageDurationMs
                        + ";page_duration_above_recommendation="
                        + (duration > profile.softPageDurationMs)
                        + (page == null
                                ? ""
                                : ";line1_px="
                                        + page.linePlan.line1Px
                                        + ";line2_px=" + page.linePlan.line2Px);
        if (reason.isEmpty())
            CaptionDiagnostics.mark(a, "REBUILD_PRESENTATION", detail + ";hard_reject=false");
        else
            CaptionDiagnostics.mark(
                    a, "REBUILD_PRESENTATION_HARD_REJECT", detail + ";reason=" + reason);
    }

    // ---- Dragging the caption vertically ----

    /**
     * The drag is a gesture over the current video rectangle, not over the last content commit. It
     * captures the live rectangle once and uses that same rectangle and orientation for both the
     * saved position and the placement, so a stale or newly migrated content rect cannot write the
     * portrait key while the placement reads the landscape one.
     */
    private static boolean drag(View v, MotionEvent e) {
        if (miniplayer() || blocked() || !NativeCaptionBridge.suppressNativeDraw() || currentGuard == null || guardInvalid())
            return false;
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                return captionHit(e) && beginDrag(v, e);
            case MotionEvent.ACTION_MOVE:
                if (dragSource != v) return false;
                moveDrag(e);
                return true;
            case MotionEvent.ACTION_UP:
                if (dragSource != v) return false;
                finishDrag(v);
                return true;
            case MotionEvent.ACTION_CANCEL:
                if (dragSource != v) return false;
                cancelDrag();
                return true;
            default:
                return false;
        }
    }

    private static boolean beginDrag(View source, MotionEvent e) {
        Activity a = activityRef.get();
        if (a == null || !anchorVisible() || blocked()) {
            stopDrag();
            return false;
        }
        Rect live = liveVideoBounds();
        if (live == null || live.height() <= 0 || live.width() <= 0) {
            stopDrag();
            return false;
        }
        dragPlacementRevision = mirror.placementRevision();
        dragShorts = CaptionSurface.isShorts();
        downY = e.getRawY();
        downAt = SystemClock.uptimeMillis();
        dragging = false;
        pressed = true;
        dragSource = source;
        ViewParent parent = source.getParent();
        if (!dragShorts && parent != null) parent.requestDisallowInterceptTouchEvent(true);
        MAIN.removeCallbacks(ARM_DRAG);
        MAIN.postDelayed(ARM_DRAG, DRAG_AFTER_MS);
        return true;
    }

    private static void moveDrag(MotionEvent e) {
        Activity a = activityRef.get();
        if (a == null || !pressed) return;
        if (!dragging && SystemClock.uptimeMillis() - downAt >= DRAG_AFTER_MS) {
            MAIN.removeCallbacks(ARM_DRAG);
            ARM_DRAG.run();
        }
        if (!dragging) return;
        FrameLayout host = hostRef.get(), anchor = anchorRef.get();
        TextView text = textRef.get();
        if (host == null || anchor == null || text == null || anchor.getParent() != host) return;
        DRAG_TO_GLOBAL.reset();
        host.transformMatrixToGlobal(DRAG_TO_GLOBAL);
        if (!DRAG_TO_GLOBAL.invert(DRAG_TO_PARENT)) return;
        DRAG_VECTOR[0] = 0;
        DRAG_VECTOR[1] = e.getRawY() - downY;
        DRAG_TO_PARENT.mapVectors(DRAG_VECTOR);
        Rect video = liveVideoBounds();
        if (video == null || video.isEmpty()) return;
        float center = dragStartCenter + DRAG_VECTOR[1];
        nextTop = positionTop(a, video, center, boxHeight, boxHeight * text.getScaleY());
        dragMoved |= nextTop != (mirror.active() ? dragStartTop + dragStartShift : dragStartTop);
        dragPosition = (nextTop + boxHeight / 2f - video.top) / video.height();
        if (mirror.active() && controlProjection.prepare(host)) {
            updateControlAvoidance(host, text, CaptionSurface.currentVideoBounds(host));
            cancelControlAnimation();
            controlShift = controlTarget;
        }
        CaptionPresentationDecision.translate(host, anchor, nextLeft, avoidedTop());
    }

    private static void stopDrag() {
        pressed = false;
        dragging = false;
        deferredDragClear = deferredDragRender = false;
        MAIN.removeCallbacks(ARM_DRAG);
        View source = dragSource;
        dragSource = null;
        if (!dragShorts && source != null) release(source);
    }

    private static void finishDrag(View v) {
        boolean wasDragging = dragging;
        boolean renderAfter = deferredDragRender;
        boolean clearAfter = deferredDragClear;
        Activity a = activityRef.get();
        if (wasDragging && a != null && !miniplayer() && !blocked() && !guardInvalid()) {
            if (dragMoved) {
                mirror.savePosition(a, dragPlacementRevision, dragShorts, dragPosition);
            } else if (dragStartShift > 0) {
                nextTop = dragStartTop + dragStartShift;
                controlShift = dragStartShift;
                if (!controlsVisible) animateControlShift(0);
            }
        }
        stopDrag();
        if (!wasDragging) return;
        if (clearAfter) {
            if (nothingPending()) resetGeometry();
            clearVisibleText(textRef.get());
        } else if (renderAfter) {
            pending.invalidateContent();
            render();
        }
        v.invalidate();
    }

    private static void cancelDrag() {
        boolean clearAfter = deferredDragClear;
        boolean redraw = dragging || deferredDragRender;
        stopDrag();
        if (clearAfter) {
            if (nothingPending()) resetGeometry();
            clearVisibleText(textRef.get());
        } else if (redraw) {
            pending.invalidateContent();
            requestBeforeTraversal();
            requestVisualGeometry();
        }
    }

    private static void release(View v) {
        if (v == null) return;
        ViewParent parent = v.getParent();
        if (parent != null) parent.requestDisallowInterceptTouchEvent(false);
    }

    /**
     * The invisible proxy lives in YouTube's top player-overlay container. It consumes DOWN only
     * inside the visible caption box; every other DOWN falls through to the player controls. This
     * is independent of the visual layer's z-order, so the caption can stay below the player UI
     * while still receiving the gesture.
     */
    private static void ensureTouchProxy(Activity a) {
        if (miniplayer()) {
            SHORTS_TOUCH.detachIfIdle();
            removeTouchProxy();
            return;
        }
        if (CaptionSurface.isShorts()) {
            removeTouchProxy();
            SHORTS_TOUCH.install(a.getWindow(), event -> {
                View anchor = anchorRef.get();
                return anchor != null && CaptionSurface.isShorts() && drag(anchor, event);
            });
            return;
        }
        SHORTS_TOUCH.detachIfIdle();
        FrameLayout visual = hostRef.get();
        FrameLayout host = CaptionSurface.touchHost();
        if (host == null || host == visual || blocked() || !NativeCaptionBridge.suppressNativeDraw()) {
            // The caption itself now lives in the topmost player-overlay container (above the
            // controls), so its own TextView is the drag target. A second full-screen proxy would
            // only add another view to hit-test and draw on every comments-sheet frame.
            removeTouchProxy();
            return;
        }
        FrameLayout current = touchHostRef.get();
        if (touchProxy != null && touchProxy.getParent() == host && current == host) return;
        removeTouchProxy();
        View proxy = new View(a);
        proxy.setTag("yydarlinker.ai.caption.touch");
        proxy.setBackgroundColor(Color.TRANSPARENT);
        proxy.setClickable(false);
        proxy.setFocusable(false);
        proxy.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        proxy.setOnTouchListener(CaptionOverlay::drag);
        host.addView(
                proxy,
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        touchProxy = proxy;
        touchHostRef = new WeakReference<>(host);
        CaptionDiagnostics.mark(
                a,
                "CAPTION_TOUCH_PROXY",
                "host="
                        + host.getClass().getSimpleName()
                        + ";" + host.getWidth()
                        + "x" + host.getHeight());
    }

    private static void removeTouchProxy() {
        if (touchProxy != null && touchProxy.getParent() instanceof ViewGroup)
            ((ViewGroup) touchProxy.getParent()).removeView(touchProxy);
        touchProxy = null;
        touchHostRef.clear();
    }

    private static boolean captionHit(MotionEvent e) {
        if (!(textRef.get() instanceof CaptionStyledView text) || !anchorVisible()) return false;
        View target = text;
        RectF bounds = new RectF(0, 0, text.getWidth(), text.getHeight());
        if (text.bilingualVisible()) {
            target = anchorRef.get();
            float x = target.getWidth() / 2f, y = target.getHeight() / 2f;
            float halfHeight = text.stackHeight() * text.getScaleY() / 2f;
            bounds.set(x + text.stackLeft(), y - halfHeight, x + text.stackRight(), y + halfHeight);
        }
        Matrix toGlobal = new Matrix();
        target.transformMatrixToGlobal(toGlobal);
        float[] origin = {0, 0};
        toGlobal.mapPoints(origin);
        int[] screen = new int[2];
        target.getLocationOnScreen(screen);
        toGlobal.mapRect(bounds);
        bounds.offset(screen[0] - origin[0], screen[1] - origin[1]);
        return bounds.contains(e.getRawX(), e.getRawY());
    }

    /** The rectangle the finger is really dragging over; never the stale content snapshot. */
    private static Rect liveVideoBounds() {
        FrameLayout host = hostRef.get();
        Rect live = host == null ? null : captionVideoBounds(host);
        if (live == null && host != null) live = CaptionSurface.refreshedVideoBounds(host);
        if (live != null) return live;
        return videoGeometry.isEmpty() ? null : new Rect(videoGeometry);
    }

    private static int dp(Context c, float x) {
        return Math.round(x * c.getResources().getDisplayMetrics().density);
    }
}
