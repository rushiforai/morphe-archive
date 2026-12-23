package app.yydarlinker.aicaptions.host;

import app.yydarlinker.caption.contracts.CaptionContracts.Reason;
import app.yydarlinker.aicaptions.CaptionUrls;
import app.yydarlinker.aicaptions.TargetLanguage;
import app.yydarlinker.aicaptions.overlay.CaptionOverlay;

import androidx.annotation.Nullable;

import android.graphics.Matrix;
import android.graphics.Rect;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.WeakHashMap;

/** One committed selection per visit and a bounded handoff for an early native model. */
public final class NativeCaptionBridge {
    public static final int UNKNOWN = -1, USER_OFF = 0, OFF = USER_OFF, ON = 1,
            NATIVE_RESET = 2, SUPPRESSED = 3;
    private static final String DISABLE = "DISABLE_CAPTIONS_OPTION";
    private static final String AUTO_TRANSLATE = "AUTO_TRANSLATE_CAPTIONS_OPTION";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final LinkedHashMap<String, Applied> pending = new LinkedHashMap<>();
    private static final WeakHashMap<Object, OutputIntent> outputs = new WeakHashMap<>();
    private record FontSample(float raw, float applied, boolean dual, boolean ordinary) {}
    private static final WeakHashMap<View, FontSample> pendingFonts = new WeakHashMap<>();
    private static WeakReference<View> viewport = new WeakReference<>(null);
    private static float viewportSp;
    private static final ThreadLocal<WeakReference<View>> MEASURING_VIEWPORT = new ThreadLocal<>();

    private static final WeakHashMap<View, RendererMask> renderers = new WeakHashMap<>();
    private static volatile Selection current;
    private static volatile int ccState = UNKNOWN;
    private static volatile boolean overlayOwnsDraw, communityOwnsDisplay;
    private static WeakReference<Object> lastManager = new WeakReference<>(null);
    private static long revision;
    private static long outputRevision;
    private static boolean readingCatalog;
    private static final Matrix nativeToHost = new Matrix();
    private static final RectF nativeBounds = new RectF();
    private static Applied applied;
    private static NativeTrack publishedCarrier;

    private record NativeTrack(String url, String language, String id, TrackRequest request) {
        static NativeTrack read(Object track) {
            if (track == null) return new NativeTrack("", "", "", null);
            String descriptor = NativeCaptionBridge.url(track);
            return new NativeTrack(descriptor, NativeCaptionBridge.language(track),
                    vss(track), TrackRequest.from(descriptor));
        }

        boolean belongsTo(String video) { return request != null && video.equals(request.video()); }
    }

    private record Applied(WeakReference<Object> manager, String video, NativeTrack committed,
                           NativeTrack requested, boolean off,
                           boolean explicit, boolean unresolved, long outputRevision) {}

    private record OutputIntent(String video, NativeTrack source, TargetLanguage primaryTarget,
                                long revision) {}

    private NativeCaptionBridge() {}

    static final class Selection {
        final String url, target, trackId;
        final TrackRequest request;
        final boolean translated, off, explicit;
        final long revision;
        final WeakReference<Object> manager;

        Selection(Object owner, String url, TargetLanguage target, String trackId, TrackRequest request, boolean translated,
                boolean off, boolean explicit, long revision) {
            manager = new WeakReference<>(owner);
            this.url = url;
            this.trackId = trackId;
            this.request = request;
            this.target = target == null ? "" : target.code;
            this.translated = translated;
            this.off = off;
            this.explicit = explicit;
            this.revision = revision;
        }
    }

    public static int ccState() { return ccState; }
    public static void setCc(int state) {
        ccState = state;
    }

    static Selection selection() {
        Selection selected = current;
        return selected == null || selected.off || selected.target.isEmpty() ? null : selected;
    }

    static Object manager() { return applied == null ? null : applied.manager.get(); }
    static String recoveryVideo() {
        Object manager = lastManager.get();
        String model = manager == null ? "" : nativeModelVideo(manager);
        if (model != null && !model.isEmpty()) return model;
        return CaptionPlayer.officialVideo();
    }

    static void clearVisit(boolean replacing, boolean activityChanged) {
        setOverlayOwnsDraw(false);
        if (activityChanged || replacing) lastManager.clear();
        current = null;
        applied = null;
        publishedCarrier = null;
        ccState = UNKNOWN;
        if (!replacing) {
            pending.clear();
            outputs.clear();
        }
    }

    static void bindVisit(String video) {
        current = null;
        resetFonts();
        ccState = UNKNOWN;
        Applied early = pending.get(video);
        applied = null;
        pending.clear();
        Object manager = early == null ? null : early.manager.get();
        outputs.values().removeIf(intent -> !video.equals(intent.video));
        if (manager == null || !video.equals(nativeModelVideo(manager))) return;
        applied = early;
        current = resolve(early);
        publishedCarrier = early.committed;
        lastManager = early.manager;
        if (AiCaptionHook.enabled()) refreshCatalog();
        if (early.off || early.explicit && current != null) notifySelection(early.off, early.explicit);
    }

    /** Gate the public draw path. The view mask also covers ViewGroup's fast path. */
    public static boolean suppressNativeDraw() {
        return AiCaptionHook.enabled() && overlayOwnsDraw;
    }

    public static boolean communityOwnsDisplay() { return communityOwnsDisplay; }

    public static void onCommunityCaptionOwnership(boolean active) {
        AiCaptionHook.dispatchGlobal("community caption ownership", () -> {
            if (communityOwnsDisplay == active) return;
            communityOwnsDisplay = active;
            syncDrawOwnership();
            CaptionOverlay.onCommunityCaptionOwnership(active);
            CaptionSecondLine.reconcile();
        });
    }

    // A committed caption grants this session ownership through cue gaps and PiP transitions.
    private static long drawnGeneration = -1;

    static void onCaptionDrawn() {
        drawnGeneration = CaptionRuntimePorts.liveGeneration();
        syncDrawOwnership();
    }

    public static void syncDrawOwnership() {
        setOverlayOwnsDraw(CaptionSession.displayAllowed() && CaptionPlayer.maskPermitted()
                && !communityOwnsDisplay && CaptionRuntimePorts.sessionOwnsDisplay()
                && drawnGeneration >= 0 && drawnGeneration == CaptionRuntimePorts.liveGeneration());
    }

    public static void releaseFailedLayout() {
        // Overlay already cleared the failed page. Preserve its layout retry and dedup state.
        drawnGeneration = -1;
        updateDrawOwnership(false, false);
    }

    static void setOverlayOwnsDraw(boolean ownsDraw) {
        updateDrawOwnership(ownsDraw, true);
    }

    private static void updateDrawOwnership(boolean ownsDraw, boolean retract) {
        if (overlayOwnsDraw == ownsDraw && ownsDraw) return;
        boolean changed = overlayOwnsDraw != ownsDraw;
        overlayOwnsDraw = ownsDraw;
        if (!ownsDraw && changed && retract) CaptionOverlay.denyDisplay(CaptionPlayer.ownerEpoch());
        renderers.forEach((view, mask) -> {
            if (view != null && (ownsDraw ? view.isAttachedToWindow() : mask.masked)) mask.update(view, ownsDraw);
        });
    }

    /** The existing attach hook masks a replacement window before its first traversal. */
    public static void onNativeRendererAttached(View view) {
        if (!AiCaptionHook.installed()) return;
        AiCaptionHook.dispatch("onNativeRendererAttached", () -> {
            if (!view.isAttachedToWindow()) return;
            RendererMask mask = renderers.get(view);
            if (mask == null) {
                mask = new RendererMask(view);
                renderers.put(view, mask);
                view.addOnAttachStateChangeListener(mask);
            }
            mask.bind();
            FontSample first = pendingFonts.remove(view);
            if (first != null && AiCaptionHook.enabled())
                CaptionOverlay.nativeFont(view, first.raw, first.applied, first.dual, first.ordinary);
            mask.update(view, suppressNativeDraw());
        });
    }

    public static boolean observeFont() { return AiCaptionHook.enabled(); }

    public static void onFontSize(View view, float raw, float applied, boolean dual, boolean ordinary) {
        if (!AiCaptionHook.enabled()) return;
        AiCaptionHook.dispatch("native_font", () -> {
            if (!AiCaptionHook.enabled()) return;
            if (!view.isAttachedToWindow()) {
                pendingFonts.put(view, new FontSample(raw, applied, dual, ordinary));
                return;
            }
            RendererMask mask = renderers.get(view);
            if (mask != null) {
                mask.bind();
                CaptionOverlay.nativeFont(view, raw, applied, dual, ordinary);
            }
        });
    }

    static void resetFonts() {
        pendingFonts.clear();
        viewport.clear();
        CaptionOverlay.resetFontSample();
    }

    public static void onViewportMeasure(View parent) {
        if (!AiCaptionHook.enabled()) return;
        MEASURING_VIEWPORT.set(new WeakReference<>(parent));
    }

    public static void onViewportFont(float sp) {
        WeakReference<View> measured = MEASURING_VIEWPORT.get();
        MEASURING_VIEWPORT.remove();
        View parent = measured == null ? null : measured.get();
        if (parent == null || !AiCaptionHook.enabled()) return;
        AiCaptionHook.dispatch("viewport_font", () -> {
            if (!AiCaptionHook.enabled() || !Float.isFinite(sp) || sp <= 0) return;
            if (viewport.get() != parent || viewportSp != sp) {
                viewport = new WeakReference<>(parent);
                viewportSp = sp;
                CaptionOverlay.resetFontSample();
                CaptionOverlay.requestPlayerRender();
            }
        });
    }

    public static boolean ordinaryFonts() { return true; } // Bound at patch time.

    public static float fallbackSize(Rect video, android.util.DisplayMetrics metrics, int percent) {
        View active = viewport.get();
        if (!ordinaryFonts()) return android.util.TypedValue.applyDimension(
                android.util.TypedValue.COMPLEX_UNIT_SP,
                (active != null && active.isAttachedToWindow() ? viewportSp : 14f) * percent / 100f, metrics);
        if (active != null && active.isAttachedToWindow() && active.getMeasuredWidth() > 0
                && active.getMeasuredHeight() > 0)
            return app.yydarlinker.aicaptions.overlay.SubtitleStyleMetrics.officialSizePx(
                    active.getMeasuredWidth(), active.getMeasuredHeight(), percent, metrics);
        return app.yydarlinker.aicaptions.overlay.SubtitleStyleMetrics.officialSizePx(
                video.width(), video.height(), percent, metrics);
    }

    /** Projects a bounded caption window observed for the current player visit. */
    public static float nativeCaptionCenter(View host, Rect video) {
        if (selection() == null || CaptionSession.video().isEmpty()
                || host == null || !host.isAttachedToWindow()) return Float.NaN;
        float center = Float.NaN;
        long epoch = CaptionPlayer.ownerEpoch();
        for (var entry : renderers.entrySet()) {
            View view = entry.getKey();
            RendererMask mask = entry.getValue();
            if (view == null || mask.epoch != epoch || !CaptionSession.video().equals(mask.video)
                    || !view.isAttachedToWindow() || !view.isShown() || !view.isLaidOut()
                    || view.isLayoutRequested() || view.getRootView() != host.getRootView()) continue;
            nativeToHost.reset();
            view.transformMatrixToGlobal(nativeToHost);
            host.transformMatrixToLocal(nativeToHost);
            nativeBounds.set(0, 0, view.getWidth(), view.getHeight());
            nativeToHost.mapRect(nativeBounds);
            nativeBounds.offset(host.getScrollX(), host.getScrollY());
            if (nativeBounds.height() <= 0 || nativeBounds.height() > video.height() / 2f
                    || nativeBounds.width() <= 0 || !video.contains((int) nativeBounds.centerX(),
                            (int) nativeBounds.centerY())) continue;
            if (Float.isFinite(center)) return Float.NaN;
            center = nativeBounds.centerY();
        }
        return center;
    }

    /**
     * Compositing alpha masks the complete window, including children and its ViewGroupOverlay.
     * Keep visibility, layout, caption data and the official overlay's update hooks live.
     */
    private static final class RendererMask implements View.OnAttachStateChangeListener,
            ViewTreeObserver.OnPreDrawListener {
        private final WeakReference<View> viewRef;
        private boolean masked;
        private float restoreAlpha;
        private String video = "";
        private long epoch = -1;

        RendererMask(View view) { viewRef = new WeakReference<>(view); }

        void bind() {
            video = CaptionSession.video();
            epoch = CaptionPlayer.ownerEpoch();
        }

        private static float alpha(View view) {
            return Build.VERSION.SDK_INT >= 29 ? view.getTransitionAlpha() : view.getAlpha();
        }

        private static void alpha(View view, float value) {
            if (Build.VERSION.SDK_INT >= 29) view.setTransitionAlpha(value);
            else view.setAlpha(value);
        }

        void update(View view, boolean mask) {
            if (mask) {
                float current = alpha(view);
                if (!masked) {
                    restoreAlpha = current;
                    masked = true;
                    view.getViewTreeObserver().addOnPreDrawListener(this);
                }
                if (current != 0f) {
                    restoreAlpha = current;
                    alpha(view, 0f);
                }
            } else if (masked) {
                masked = false;
                view.getViewTreeObserver().removeOnPreDrawListener(this);
                // Zero may belong to the host. Never invent an opaque frame or
                // overwrite a newer host transition that raced the last pre-draw.
                if (restoreAlpha != 0f && alpha(view) == 0f) alpha(view, restoreAlpha);
                restoreAlpha = 0f;
                view.invalidate();
            }
        }

        @Override public boolean onPreDraw() {
            View view = viewRef.get();
            if (view != null) update(view, suppressNativeDraw());
            return true;
        }

        @Override public void onViewAttachedToWindow(View view) {
            bind();
            update(view, suppressNativeDraw());
        }

        @Override public void onViewDetachedFromWindow(View view) { update(view, false); }
    }

    /** Track identity shared by signed URLs, Cronet requests and official selection replays. */
    record TrackRequest(String video, String id, String language, String kind, String name, String target) {
        boolean sameRendition(TrackRequest other) {
            return other != null && video.equals(other.video) && id.equals(other.id)
                    && language.equalsIgnoreCase(other.language) && kind.equals(other.kind)
                    && name.equals(other.name);
        }

        static TrackRequest from(String url) {
            if (!CaptionUrls.isTimedText(url)) return null;
            try {
                Uri uri = Uri.parse(url);
                String video = field(uri, "v"), language = field(uri, "lang");
                if (video.isEmpty() || language.isEmpty()) return null;
                String id = field(uri, "id"), track = field(uri, "track_id");
                if (!id.isEmpty() && !track.isEmpty() && !id.equals(track)) return null;
                return new TrackRequest(video, id.isEmpty() ? track : id, language,
                        field(uri, "kind"), field(uri, "name"), field(uri, "tlang"));
            } catch (IllegalArgumentException malformed) {
                return null;
            }
        }

        private static String field(Uri uri, String key) {
            List<String> values = uri.getQueryParameters(key);
            if (values.size() > 1) throw new IllegalArgumentException(key);
            return values.isEmpty() ? "" : values.get(0);
        }
    }

    // The language lookup may synchronously call the observed list getter.
    // Both this lookup and refreshCatalog run on main. Nested reads are observations only.
    static Object readOriginalLanguage(Method reader, String video, Object manager)
            throws ReflectiveOperationException {
        if (readingCatalog) return null;
        readingCatalog = true;
        try {
            return reader.invoke(null, video, manager);
        } finally {
            readingCatalog = false;
        }
    }

    public static void onOriginalTrackList(@Nullable List<?> tracks) {
        if (!AiCaptionHook.enabled() || tracks == null) return;
        try {
            if (tracks.isEmpty()) return;
            List<?> observed = android.os.Looper.myLooper() == android.os.Looper.getMainLooper()
                    ? tracks : new ArrayList<>(tracks);
            AiCaptionHook.dispatch("onOriginalTrackList", () -> {
                if (!AiCaptionHook.enabled() || readingCatalog) return;
                String video = CaptionSession.video();
                var before = CaptionTracks.snapshot(video);
                if (!CaptionTracks.collect(observed, video)) return;
                catalogUpdated(video, before);
            });
        } catch (RuntimeException | LinkageError failure) {
            AiCaptionHook.failure("onOriginalTrackList", failure);
        }
    }

    /** Bound to the shared native dispatcher after its forced/default-track resolution. */
    public static void onNativeTrackApplied(@Nullable Object manager, @Nullable Object event) {} // Bound at patch time.

    public static void onNativeAppliedEvent(@Nullable Object manager, @Nullable Object committed, @Nullable Object requested,
            @Nullable Object origin, int reason, @Nullable String modelOwner) {
        if (!AiCaptionHook.installed() || modelOwner == null || modelOwner.isEmpty()) return;
        try {
            NativeTrack request = NativeTrack.read(requested), carrier = NativeTrack.read(committed);
            boolean explicit = reason == 1 || origin instanceof Enum<?>
                    && "PREFERRED_TRACK".equals(((Enum<?>) origin).name());
            // A missing carrier during model reset is different from the native disable option.
            boolean off = DISABLE.equals(request.language) || DISABLE.equals(carrier.language)
                    || explicit && requested == null && committed == null;
            AiCaptionHook.dispatch("onNativeAppliedEvent",
                    () -> commit(manager, modelOwner, carrier, request, off, explicit));
        } catch (RuntimeException | LinkageError failure) {
            AiCaptionHook.failure("onNativeAppliedEvent", failure);
        }
    }

    public static void onOfficialOutputRequested(Object manager, Object source, String target) {
        if (!AiCaptionHook.installed() || manager == null) return;
        try {
            String video = nativeModelVideo(manager);
            NativeTrack track = NativeTrack.read(source);
            TargetLanguage primary = TargetLanguage.fromCode(target);
            if (primary == null || !track.belongsTo(video) || !track.request.target().isEmpty()) return;
            AiCaptionHook.dispatch("official caption output", () -> {
                if (!video.equals(nativeModelVideo(manager))) return;
                outputs.put(manager, new OutputIntent(video, track, primary, ++outputRevision));
                republishOutput(manager, video);
            });
        } catch (RuntimeException | LinkageError failure) {
            AiCaptionHook.failure("onOfficialOutputRequested", failure);
        }
    }

    public static void onOfficialOutputCleared(Object manager) {
        if (!AiCaptionHook.installed() || manager == null) return;
        try {
            String video = nativeModelVideo(manager);
            AiCaptionHook.dispatch("official caption output reset", () -> {
                if (!video.equals(nativeModelVideo(manager))) return;
                OutputIntent previous = outputs.remove(manager);
                if (previous == null) return;
                // Morphe also clears the old value while replacing it inside requestOutput.
                // Publish the clear after that synchronous transaction has had time to finish.
                Applied expected = applied;
                MAIN.post(() -> AiCaptionHook.dispatch("official_output_clear", () -> {
                    if (applied == expected && !outputs.containsKey(manager))
                        republishOutput(manager, video);
                }));
            });
        } catch (RuntimeException | LinkageError failure) {
            AiCaptionHook.failure("onOfficialOutputCleared", failure);
        }
    }

    private static void republishOutput(Object manager, String video) {
        if (applied == null || applied.manager.get() != manager || applied.off
                || !CaptionSession.video().equals(video) || !video.equals(nativeModelVideo(manager))) return;
        publish(applied.unresolved && applied.explicit && outputs.containsKey(manager));
    }

    private static void commit(Object manager, String owner, NativeTrack committed,
            NativeTrack requested, boolean off, boolean explicit) {
        if (manager != null && !owner.equals(nativeModelVideo(manager))) return;
        boolean unresolved = AUTO_TRANSLATE.equals(requested.language)
                || AUTO_TRANSLATE.equals(committed.language);
        Applied prior = owner.equals(CaptionSession.video()) ? applied : pending.get(owner);
        if (!off && !explicit && prior != null && prior.manager.get() == manager && prior.unresolved)
            unresolved = true;
        if (off && manager != null) outputs.remove(manager);
        Applied next = new Applied(new WeakReference<>(manager), owner, committed,
                requested, off, explicit, unresolved, outputRevision);
        if (!owner.equals(CaptionSession.video())) {
            // A forced/default carrier must not erase a pending native disable decision.
            if (prior != null && prior.off && !explicit && prior.manager.get() == manager) return;
            if (!off && !unresolved && !committed.belongsTo(owner) && !requested.belongsTo(owner)) return;
            if (manager != null && CaptionSession.video().isEmpty()) lastManager = next.manager;
            pending.remove(owner);
            pending.put(owner, next);
            if (pending.size() > 6) pending.remove(pending.keySet().iterator().next());
            if (CaptionSession.video().isEmpty() && (CaptionPlayer.state() == CaptionPlayer.REGULAR
                    || CaptionPlayer.shortsRecoveryCandidate())) CaptionSession.observe();
            return;
        }
        if (manager != null) lastManager = next.manager;
        applied = next;
        publish(explicit);
    }

    private static TargetLanguage translatedTarget(NativeTrack track, String video) {
        return track.belongsTo(video) ? TargetLanguage.fromCode(track.request.target()) : null;
    }

    private static boolean sameSource(NativeTrack candidate, NativeTrack source) {
        if (candidate.request == null || source.request == null) return false;
        TrackRequest a = candidate.request, b = source.request;
        return a.video.equals(b.video) && a.id.equals(b.id) && a.kind.equals(b.kind)
                && a.name.equals(b.name) && a.language.equalsIgnoreCase(b.language)
                && Objects.equals(candidate.id, source.id);
    }

    private static Selection resolve(Applied event) {
        Object manager = event.manager.get();
        if (event.off) return new Selection(manager, "", null, "", null,
                false, true, event.explicit, ++revision);
        NativeTrack source = event.committed;
        TargetLanguage target = translatedTarget(event.requested, event.video);
        if (target != null) source = event.requested;
        boolean translated = target != null;
        OutputIntent intent = outputs.get(manager);
        if (intent != null && event.video.equals(intent.video)
                && (sameSource(event.committed, intent.source)
                    || event.unresolved && event.committed.request == null)
                && (!translated || intent.revision > event.outputRevision)) {
            target = intent.primaryTarget;
            source = intent.source;
            // A cached output can explicitly return to the carrier's original language.
            TargetLanguage original = TargetLanguage.fromCode(source.language);
            translated = original == null || !original.code.equals(target.code);
        }
        if (target == null) {
            target = translatedTarget(event.committed, event.video);
            translated = target != null;
        }
        if (target == null && !event.unresolved && source.belongsTo(event.video)
                && source.request.target().isEmpty())
            target = TargetLanguage.fromCode(source.language);
        if (target == null) return null;
        TargetLanguage descriptorTarget = translatedTarget(source, event.video);
        String descriptor = translated && (descriptorTarget == null || !descriptorTarget.code.equals(target.code))
                ? TargetLanguage.withCode(source.url, target.code) : source.url;
        return new Selection(manager, descriptor, target, source.id, TrackRequest.from(descriptor),
                translated, false, event.explicit, ++revision);
    }

    private static void publish(boolean explicit) {
        Selection previous = current;
        Selection next = resolve(applied);
        if (next == null) {
            current = null;
            setOverlayOwnsDraw(false);
            if (AiCaptionHook.enabled()) CaptionSession.nativeReset(applied.unresolved
                    ? Reason.NATIVE_SELECTION_UNRESOLVED : Reason.NATIVE_TRACK_RESET);
            return;
        }
        boolean off = next.off;
        NativeTrack carrier = applied.committed;
        boolean carrierChanged = publishedCarrier != null
                && (!Objects.equals(publishedCarrier.id, carrier.id)
                || !Objects.equals(publishedCarrier.request, carrier.request));
        publishedCarrier = carrier;
        boolean same = (!next.translated || !carrierChanged) && previous != null && previous.manager.get() == next.manager.get()
                && previous.off == off && previous.translated == next.translated
                && previous.target.equals(next.target) && Objects.equals(previous.trackId, next.trackId)
                && Objects.equals(previous.request, next.request);
        current = next;
        if (same) {
            // A replay may follow CC being enabled by an explicit selection.
            current = new Selection(next.manager.get(), next.url, TargetLanguage.fromCode(next.target),
                    next.trackId, next.request, next.translated, off, explicit, previous.revision);
            if (explicit && ccState != (off ? OFF : ON)) notifySelection(off, true);
            return;
        }
        if (off) setOverlayOwnsDraw(false);
        if (AiCaptionHook.enabled()) refreshCatalog();
        notifySelection(off, explicit);
    }

    private static void notifySelection(boolean off, boolean explicit) {
        if (AiCaptionHook.enabled()) CaptionSession.onNativeSelection(off, explicit);
        else if (explicit) ccState = off ? OFF : ON;
    }

    private static void catalogUpdated(String video, CaptionTracks.Snapshot before) {
        var after = CaptionTracks.snapshot(video);
        if (before == after || video.isEmpty()) return;
        long visit = CaptionPlayer.ownerEpoch();
        MAIN.post(() -> {
            if (visit == CaptionPlayer.ownerEpoch() && after == CaptionTracks.snapshot(video))
                AiCaptionHook.dispatch("catalogChanged", CaptionSession::observe);
        });
    }

    static void refreshCatalog() {
        Selection selected = current;
        Object manager = selected == null ? null : selected.manager.get();
        if (manager == null || !CaptionSession.video().equals(nativeModelVideo(manager))) return;
        readingCatalog = true;
        try {
            List<?> tracks = nativeTracks(manager);
            if (tracks == null) return;
            String video = CaptionSession.video();
            var before = CaptionTracks.snapshot(video);
            if (tracks.isEmpty()) CaptionTracks.register(video, Collections.emptyList(), true);
            else CaptionTracks.collect(tracks, video);
            catalogUpdated(video, before);
        } finally {
            readingCatalog = false;
        }
    }

    public interface CaptionModel {
        String patch_captionModelVideoId();
    }

    // Bound at patch time.
    public static String nativeModelVideo(@Nullable Object manager) { return ""; }
    @Nullable public static List<?> nativeTracks(Object manager) { return null; }
    public static String language(Object track) { return ""; }
    public static String vss(Object track) { return ""; }
    public static String url(Object track) { return ""; }
}
