package app.yydarlinker.aicaptions.host;

import app.yydarlinker.aicaptions.CaptionUrls;
import app.yydarlinker.aicaptions.TargetLanguage;
import app.yydarlinker.aicaptions.overlay.CaptionOverlay;

import androidx.annotation.Nullable;

import android.net.Uri;
import android.os.Build;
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
    public static final int UNKNOWN = -1, OFF = 0, ON = 1;
    private static final String DISABLE = "DISABLE_CAPTIONS_OPTION";
    private static final String AUTO_TRANSLATE = "AUTO_TRANSLATE_CAPTIONS_OPTION";
    private static final LinkedHashMap<String, Selection> pending = new LinkedHashMap<>();
    private static final WeakHashMap<View, RendererMask> renderers = new WeakHashMap<>();
    private static volatile Selection current;
    private static volatile int ccState = UNKNOWN;
    private static volatile boolean overlayOwnsDraw, communityOwnsDisplay;
    private static String foreground = "";
    private static long revision;
    private static boolean readingCatalog;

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
    public static void setCc(int state) { ccState = state; }

    static Selection selection() {
        Selection selected = current;
        return selected == null || selected.off || selected.target.isEmpty() ? null : selected;
    }

    static void clearVisit() {
        setOverlayOwnsDraw(false);
        foreground = "";
        current = null;
        ccState = UNKNOWN;
        pending.clear();
    }

    static void onVideo(String video) {
        if (foreground.equals(video)) return;
        setOverlayOwnsDraw(false);
        foreground = video;
        current = null;
        ccState = UNKNOWN;
        Selection early = pending.get(video);
        pending.clear();
        Object manager = early == null ? null : early.manager.get();
        if (manager == null || !video.equals(nativeModelVideo(manager))) return;
        current = early;
        if (early.explicit) ccState = early.off ? OFF : ON;
        if (AiCaptionHook.enabled()) refreshCatalog();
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
        });
    }

    static void syncDrawOwnership() {
        setOverlayOwnsDraw(CaptionSession.displayAllowed() && CaptionPlayer.displayPermitted()
                && !communityOwnsDisplay && CaptionRuntimePorts.sessionOwnsDisplay());
    }

    static void setOverlayOwnsDraw(boolean ownsDraw) {
        if (overlayOwnsDraw == ownsDraw) return;
        overlayOwnsDraw = ownsDraw;
        renderers.forEach((view, mask) -> {
            if (view != null && view.isAttachedToWindow()) mask.update(view, ownsDraw);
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
            mask.update(view, suppressNativeDraw());
        });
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

        RendererMask(View view) { viewRef = new WeakReference<>(view); }

        private static float alpha(View view) {
            return Build.VERSION.SDK_INT >= 29 ? view.getTransitionAlpha() : view.getAlpha();
        }

        private static void alpha(View view, float value) {
            if (Build.VERSION.SDK_INT >= 29) view.setTransitionAlpha(value);
            else view.setAlpha(value);
        }

        void update(View view, boolean mask) {
            if (mask) {
                if (!masked) {
                    restoreAlpha = alpha(view);
                    masked = true;
                    view.getViewTreeObserver().addOnPreDrawListener(this);
                }
                float current = alpha(view);
                if (current != 0f) {
                    restoreAlpha = current;
                    alpha(view, 0f);
                }
            } else if (masked) {
                masked = false;
                view.getViewTreeObserver().removeOnPreDrawListener(this);
                if (alpha(view) == 0f) alpha(view, restoreAlpha);
                view.invalidate();
            }
        }

        @Override public boolean onPreDraw() {
            View view = viewRef.get();
            if (view != null) update(view, suppressNativeDraw());
            return true;
        }

        @Override public void onViewAttachedToWindow(View view) { update(view, suppressNativeDraw()); }

        @Override public void onViewDetachedFromWindow(View view) { update(view, false); }
    }

    /** Track identity shared by signed URLs, Cronet requests and official selection replays. */
    record TrackRequest(String video, String id, String language, String kind, String name, String target) {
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

    /** Morphe Dual can commit a source carrier while retaining a different logical primary. */
    private static final class OfficialPrimary {
        private record Methods(Method primary, Method dualEnabled, Class<?> carrierType) {}

        private static final Methods METHODS = find();

        private static Methods find() {
            for (String pkg : List.of("app.morphe.extension.youtube.patches.captions.",
                    "app.morphe.extension.youtube.patches.")) {
                try {
                    Class<?> input = Class.forName(pkg + "PreferredCaptionLanguagePatch$CaptionTrackInterface");
                    Class<?> tracks = Class.forName(pkg + "CaptionTracks");
                    Method primary = tracks.getDeclaredMethod("primaryTrack", input);
                    Method dualEnabled = tracks.getDeclaredMethod("dualCaptionEnabled");
                    primary.setAccessible(true);
                    dualEnabled.setAccessible(true);
                    return new Methods(primary, dualEnabled, input);
                } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
                    // Captions is optional. The native committed track is the fallback.
                }
            }
            return null;
        }

        static Object resolve(Object carrier) {
            if (METHODS != null && METHODS.carrierType.isInstance(carrier)) {
                try {
                    TrackRequest request = TrackRequest.from(url(carrier));
                    if (request != null && request.target().isEmpty()
                            && Boolean.TRUE.equals(METHODS.dualEnabled.invoke(null))) {
                        Object primary = METHODS.primary.invoke(null, carrier);
                        if (primary != null) return primary;
                    }
                } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
                    // Use the committed carrier if the optional bridge is unavailable.
                }
            }
            return carrier;
        }
    }

    public static void onOriginalTrackList(@Nullable List<?> tracks) {
        if (!AiCaptionHook.enabled() || tracks == null || tracks.isEmpty()) return;
        List<?> observed = android.os.Looper.myLooper() == android.os.Looper.getMainLooper()
                ? tracks : new ArrayList<>(tracks);
        AiCaptionHook.dispatch("onOriginalTrackList", () -> {
            if (!AiCaptionHook.enabled() || readingCatalog) return;
            if (CaptionTracks.collect(observed, foreground)) CaptionSession.observe();
        });
    }

    /** Bound to the shared native dispatcher after its forced/default-track resolution. */
    public static void onNativeTrackApplied(@Nullable Object manager, @Nullable Object event) {} // Bound at patch time.

    public static void onNativeAppliedEvent(@Nullable Object manager, @Nullable Object committed, @Nullable Object requested,
            @Nullable Object origin, int reason, @Nullable String modelOwner) {
        if (!AiCaptionHook.installed() || modelOwner == null || modelOwner.isEmpty()) return;
        // Resolve Dual's logical primary before a later native event can change it.
        // A committed forced track must never override a requested Off.
        Object primary = OfficialPrimary.resolve(committed);
        AiCaptionHook.dispatch("onNativeAppliedEvent",
                () -> commit(manager, primary, off(requested) || off(committed), origin, reason, modelOwner));
    }

    private static boolean off(@Nullable Object track) {
        return track == null || DISABLE.equals(language(track));
    }

    private static void commit(Object manager, Object primary, boolean off,
            Object origin, int reason, String owner) {
        if (manager != null && !owner.equals(nativeModelVideo(manager))) return;
        String selectedUrl = off ? "" : url(primary);
        String language = off ? "" : language(primary);
        if (AUTO_TRANSLATE.equals(language)) return;
        TrackRequest request = off ? null : TrackRequest.from(selectedUrl);
        TargetLanguage target = request == null ? null : TargetLanguage.fromCode(request.target());
        boolean translated = target != null;
        if (!off && request != null && request.target().isEmpty()) target = TargetLanguage.fromCode(language);
        if (!off && (request == null || !owner.equals(request.video()) || target == null)) {
            if (owner.equals(foreground)) {
                current = null;
                setOverlayOwnsDraw(false);
                if (AiCaptionHook.enabled()) CaptionActions.deactivateAfterNativeReset();
            }
            return;
        }
        String targetCode = target == null ? "" : target.code;
        String trackId = off ? "" : vss(primary);
        boolean explicit = reason == 1 || origin instanceof Enum<?>
                && "PREFERRED_TRACK".equals(((Enum<?>) origin).name());
        Selection previous = current;
        boolean same = owner.equals(foreground) && previous != null && previous.off == off
                && previous.target.equals(targetCode)
                && Objects.equals(previous.trackId, trackId)
                && Objects.equals(previous.request, request);
        Selection next = new Selection(manager, selectedUrl, target, trackId, request, translated, off, explicit,
                same ? previous.revision : ++revision);
        if (!owner.equals(foreground)) {
            pending.remove(owner);
            pending.put(owner, next);
            if (pending.size() > 6) pending.remove(pending.keySet().iterator().next());
            return;
        }
        current = next;
        if (same) {
            // A replay may follow CC being enabled by an explicit selection.
            if (explicit && ccState != (off ? OFF : ON)) CaptionSession.onNativeSelection(off, true);
            return;
        }
        if (off || !translated) setOverlayOwnsDraw(false);
        if (AiCaptionHook.enabled()) refreshCatalog();
        CaptionSession.onNativeSelection(off, explicit);
    }

    static void refreshCatalog() {
        Selection selected = current;
        Object manager = selected == null ? null : selected.manager.get();
        if (manager == null || !foreground.equals(nativeModelVideo(manager))) return;
        readingCatalog = true;
        try {
            List<?> tracks = nativeTracks(manager);
            if (tracks == null) return;
            if (tracks.isEmpty()) CaptionTracks.register(foreground, Collections.emptyList(), true);
            else CaptionTracks.collect(tracks, foreground);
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
