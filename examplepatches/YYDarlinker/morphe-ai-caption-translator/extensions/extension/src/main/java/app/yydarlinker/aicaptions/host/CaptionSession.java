package app.yydarlinker.aicaptions.host;

import app.yydarlinker.caption.contracts.CaptionContracts.Reason;
import app.yydarlinker.aicaptions.overlay.CaptionOverlay;
import app.yydarlinker.aicaptions.appearance.MorpheCaptionStyleMirror;

import app.yydarlinker.aicaptions.CaptionUrls;
import app.yydarlinker.aicaptions.TranslationSettings;
import app.yydarlinker.aicaptions.SourceSelection;
import app.yydarlinker.aicaptions.diagnostics.CaptionDiagnostics;
import app.yydarlinker.aicaptions.settings.AiCaptionConfig;
import app.yydarlinker.aicaptions.settings.CaptionQuickToggle;
import app.yydarlinker.aicaptions.settings.CaptionStorage;
import app.yydarlinker.aicaptions.source.RawCaptionSource;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Coordinates the current visit, native selection and persistent AI switch. */
public final class CaptionSession {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile Context context;
    private static volatile String video = "";
    // Empty video means CLOSED. Only the main thread advances the owner generation.
    private static volatile long visitId;
    private static boolean exitPending;
    // The core revokes this generation synchronously on stop, including direct cache/config stops.
    private static long appliedGeneration = -1, appliedRevision = -1;

    private static boolean appliedLive() {
        return appliedGeneration >= 0 && appliedGeneration == CaptionRuntimePorts.liveGeneration();
    }
    private static NativeCaptionBridge.Selection appliedSelection;
    private static NativeCaptionBridge.TrackRequest appliedSource;
    private static boolean appliedSourceOnly;
    private static long requestEpoch = -1, requestRevision = -1;
    private static String sourceRequestUrl;
    private static Ready ready;
    private static Activation pendingActivation;
    private record Activation(long visit, long revision) {}
    private static volatile AuthorTrack authorTrack;
    static final ExecutorService CAPTION_TRACK_IO = Executors.newFixedThreadPool(2, job -> {
        Thread thread = new Thread(job, "native-caption-track");
        thread.setDaemon(true);
        return thread;
    });

    private CaptionSession() {}

    static String video() { return video; }

    static void bind(Activity activity) {
        context = activity.getApplicationContext();
        CaptionRuntimePorts.install(activity);
        if (AiCaptionHook.enabled()) start(activity);
        else suspend(activity);
        if (CaptionQuickToggle.shortsOpen()) CaptionPlayer.onShortsStateChanged(true);
        if (AiCaptionHook.enabled()) CaptionButton.findCurrent();
    }

    private static void start(Activity activity) {
        var styles = MorpheCaptionStyleMirror.get(activity);
        styles.setActive(true);
        CaptionSecondLine.bind(context);
        CaptionPlayer.observeMiniplayer(styles);
        CaptionRuntimePorts.start(activity);
    }

    private static void suspend(Activity activity) {
        MorpheCaptionStyleMirror.deactivate();
        CaptionPlayer.pauseObservers();
        CaptionOverlay.suspend(activity);
    }

    static long visitId() { return visitId; }

    static boolean confirmsExit(String type) {
        return "CLOSED".equals(type) || exitPending && "NONE".equals(type);
    }

    static boolean watchExit(String type, boolean shorts) {
        if (shorts || video.isEmpty()) return false;
        if (confirmsExit(type)) return true;
        if ("WATCH_WHILE_SLIDING_MINIMIZED_DISMISSED".equals(type)) exitPending = true;
        else if ("WATCH_WHILE_MAXIMIZED".equals(type) || "WATCH_WHILE_FULLSCREEN".equals(type)
                || "INLINE_MINIMAL".equals(type))
            exitPending = false;
        return false;
    }

    static void onShortsClosed() {
        close(Reason.SHORTS_CLOSED);
        CaptionPlayer.resetSurface(CaptionPlayer.COMPACT);
    }

    static void close(Reason reason) {
        boolean replacing = reason == Reason.VIDEO_REPLACED;
        if (video.isEmpty() && reason != Reason.ACTIVITY_REPLACED) return;
        if (!video.isEmpty()) {
            mark("VISIT_RETIRE", reason);
            cancelReady();
            video = "";
            exitPending = false;
            sourceRequestUrl = null;
            if (authorTrack != null) authorTrack.cancel();
            authorTrack = null;
            if (AiCaptionHook.enabled()) CaptionActions.deactivate(reason);
            CaptionButton.resetVisit();
            CaptionPlayer.resetClock();
        }
        if (!replacing) visitId++;
        if (AiCaptionHook.installed())
            NativeCaptionBridge.clearVisit(replacing, reason == Reason.ACTIVITY_REPLACED);
    }

    static void onVideo(String id) {
        String next = id == null ? "" : id.trim();
        if (next.isEmpty()) {
            close(Reason.VISIT_EXIT);
            CaptionPlayer.resetSurface(CaptionPlayer.CLOSED);
            return;
        }
        if (!next.equals(video)) {
            if (!video.isEmpty()) close(Reason.VIDEO_REPLACED);
            CaptionPlayer.resetSurface(CaptionPlayer.UNKNOWN);
            open(next);
        } else CaptionPlayer.reconcileCurrentPlayerTypeIfUnsettled();
        observe();
    }

    static void resumeVisit() {
        if (!video.isEmpty() || !AiCaptionHook.enabled()) return;
        String owner = NativeCaptionBridge.recoveryVideo();
        if (!owner.isEmpty()) open(owner);
    }

    private static void open(String owner) {
        visitId++;
        video = owner;
        CaptionPlayer.resetClock();
        CaptionButton.resetVisit();
        if (AiCaptionHook.enabled()) {
            CaptionActions.onVideoId(owner);
            CaptionDiagnostics.mark(context, "VISIT_OPEN", "visit=" + visitId);
        }
        NativeCaptionBridge.bindVisit(owner);
        if (AiCaptionHook.enabled()) CaptionButton.findCurrent();
    }

    private static void mark(String event, Reason reason) {
        CaptionDiagnostics.mark(context, event, "visit=" + visitId + ";reason=" + reason);
    }

    static void onTick() {
        CaptionPlayer.reconcileCurrentPlayerTypeIfUnsettled();
        if (CaptionPlayer.state() == CaptionPlayer.REGULAR || CaptionPlayer.shortsRecoveryCandidate())
            resumeVisit();
        if (CaptionPlayer.shortsRecoveryCandidate()) {
            CaptionPlayer.recoverShorts();
            reconcileShortsCc();
        }
        // A time sample can recover a missing activation, but never re-route a live row.
        NativeCaptionBridge.Selection selected = NativeCaptionBridge.selection();
        if (selected == null) return;
        if (!appliedLive() || appliedRevision != selected.revision) apply();
        else CaptionSecondLine.onCarrierReady(selected);
    }

    static void observe() {
        if (!AiCaptionHook.enabled()) return;
        onReady(false);
        reconcileShortsCc();
        apply();
    }

    static void onReady(boolean geometryChanged) {
        if (CaptionPlayer.shortsRecoveryCandidate() || CaptionPlayer.state() == CaptionPlayer.REGULAR)
            resumeVisit();
        if (!AiCaptionHook.enabled() || video.isEmpty()
                || !CaptionPlayer.shortsRecoveryCandidate()) return;
        long epoch = CaptionPlayer.ownerEpoch();
        if (ready != null && ready.epoch == epoch) {
            ready.geometryChanged |= geometryChanged;
            return;
        }
        cancelReady();
        ready = new Ready(epoch, geometryChanged);
        MAIN.post(ready);
    }

    private static void cancelReady() {
        if (ready != null) MAIN.removeCallbacks(ready);
        ready = null;
    }

    private static final class Ready implements Runnable {
        final long epoch;
        boolean geometryChanged;

        Ready(long epoch, boolean geometryChanged) {
            this.epoch = epoch;
            this.geometryChanged = geometryChanged;
        }

        public void run() {
            if (ready != this) return;
            try {
                if (epoch != CaptionPlayer.ownerEpoch() || !AiCaptionHook.enabled()
                        || !CaptionPlayer.shortsRecoveryCandidate()) return;
                if (geometryChanged) CaptionSurface.allowShortsReadyProbe();
                if (!CaptionPlayer.recoverShorts()) CaptionPlayer.waitForShortsLayout();
                reconcileShortsCc();
                apply();
            } finally {
                if (ready == this) ready = null;
            }
        }
    }

    private static void reconcileShortsCc() {
        if (!CaptionPlayer.shortsRecoveryCandidate() || !CaptionPlayer.displayPermitted()
                || !CaptionSurface.isShorts() || (NativeCaptionBridge.ccState() != NativeCaptionBridge.UNKNOWN
                && NativeCaptionBridge.ccState() != NativeCaptionBridge.NATIVE_RESET)
                || NativeCaptionBridge.selection() == null) return;
        onCcState(NativeCaptionBridge.ON);
    }

    static void onNativeSelection(boolean off, boolean explicit) {
        if (explicit) {
            onCcState(off ? NativeCaptionBridge.OFF : NativeCaptionBridge.ON);
        } else if (off) {
            nativeReset(Reason.NATIVE_SUPPRESSION_UNATTRIBUTED);
        } else if (NativeCaptionBridge.ccState() == NativeCaptionBridge.NATIVE_RESET
                && !CaptionPlayer.shortsRecoveryCandidate()) {
            // A Watch reset can only resume permission previously granted in this visit.
            onCcState(NativeCaptionBridge.ON);
        } else observe();
    }

    static void nativeReset(Reason reason) {
        int previous = NativeCaptionBridge.ccState();
        if (previous == NativeCaptionBridge.USER_OFF) return;
        if (reason == Reason.NATIVE_SUPPRESSION_UNATTRIBUTED)
            NativeCaptionBridge.setCc(NativeCaptionBridge.SUPPRESSED);
        else if (previous == NativeCaptionBridge.ON)
            NativeCaptionBridge.setCc(NativeCaptionBridge.NATIVE_RESET);
        mark("CC_DECISION", reason);
        if (pendingActivation != null || appliedSelection != null || authorTrack != null || CaptionRuntimePorts.liveGeneration() >= 0)
            CaptionActions.deactivate(reason);
    }

    static void onCcState(int state) {
        int previous = NativeCaptionBridge.ccState();
        NativeCaptionBridge.setCc(state);
        if (previous != state) mark("CC_DECISION", state == NativeCaptionBridge.ON
                ? Reason.CC_ENABLED : state == NativeCaptionBridge.USER_OFF
                ? Reason.USER_CC_OFF : Reason.NATIVE_SUPPRESSION_UNATTRIBUTED);
        if (!AiCaptionHook.enabled()) return;
        if (state == NativeCaptionBridge.ON) {
            backfillIntent();
            apply();
        } else if (previous != state) {
            NativeCaptionBridge.setOverlayOwnsDraw(false);
            CaptionActions.deactivate(state == NativeCaptionBridge.USER_OFF
                    ? Reason.USER_CC_OFF : Reason.NATIVE_SUPPRESSION_UNATTRIBUTED);
        }
    }

    static boolean displayAllowed() {
        return !video.isEmpty() && AiCaptionHook.enabled() && !CaptionPlayer.shortsExitBlocked()
                && NativeCaptionBridge.ccState() == NativeCaptionBridge.ON;
    }

    static boolean matchesRequest(String url) {
        NativeCaptionBridge.Selection selected = NativeCaptionBridge.selection();
        NativeCaptionBridge.TrackRequest request = NativeCaptionBridge.TrackRequest.from(url);
        return selected != null && request != null && video.equals(request.video())
                && request.equals(selected.request);
    }

    static void onTimedTextRequest(String url) {
        NativeCaptionBridge.Selection selected = NativeCaptionBridge.selection();
        if (selected == null || !matchesRequest(url)) return;
        long epoch = CaptionPlayer.ownerEpoch();
        if (requestEpoch == epoch && requestRevision == selected.revision) return;
        // A format-only replay does not consume the one refresh for this committed source.
        if (!selected.translated && !hasUpdatedCredentials(selected.url, url)) return;
        requestEpoch = epoch;
        requestRevision = selected.revision;
        sourceRequestUrl = selected.translated ? null : url;
        if (sourceRequestUrl != null && appliedLive() && appliedRevision == selected.revision)
            CaptionRuntimePorts.refreshSourceRequest(sourceRequestUrl);
        observe();
    }

    private static boolean hasUpdatedCredentials(String descriptor, String request) {
        Uri committed = Uri.parse(descriptor), observed = Uri.parse(request);
        for (String key : new String[] {"pot", "sig", "signature", "lsig"}) {
            String value = observed.getQueryParameter(key);
            if (value != null && !value.isEmpty() && !value.equals(committed.getQueryParameter(key)))
                return true;
        }
        return false;
    }

    static void retire(Reason reason) {
        pendingActivation = null;
        if (appliedSelection != null) mark("SESSION_RETIRE", reason);
        appliedGeneration = appliedRevision = -1;
        appliedSelection = null;
        appliedSource = null;
        if (authorTrack != null) {
            NativeCaptionBridge.Selection selected = NativeCaptionBridge.selection();
            if (authorTrack.source == null || selected == null
                    || !authorTrack.matches(CaptionPlayer.ownerEpoch(), selected.revision)) {
                authorTrack.cancel();
                authorTrack = null;
            }
        }
        CaptionSecondLine.clear();
    }

    static boolean reloadSelection() {
        if (!displayAllowed() || NativeCaptionBridge.selection() == null
                || pendingActivation == null && !appliedLive()) return false;
        CaptionActions.deactivate(Reason.CONFIGURATION_CHANGED);
        apply();
        return true;
    }

    private static void apply() {
        apply(null);
    }

    private static void apply(TranslationSettings settings) {
        if (!displayAllowed()) return;
        NativeCaptionBridge.Selection selected = NativeCaptionBridge.selection();
        if (selected == null) return;
        long epoch = CaptionPlayer.ownerEpoch();
        if (appliedLive() && appliedRevision == selected.revision) {
            CaptionSecondLine.reconcile();
            return;
        }
        if (pendingActivation != null && pendingActivation.visit == epoch
                && pendingActivation.revision == selected.revision) return;
        Intent intent = readIntent(context);
        if (!intent.enabled) return;
        if (appliedLive() && sameLogicalSelection(appliedSelection, selected)) {
            SourceSelection ownTrack = selected.translated ? CaptionTracks.ownTargetTrack(selected.url) : null;
            boolean sameAuthor = ownTrack != null && authorTrack != null
                    && authorTrack.finished && authorTrack.track.trackId.equals(ownTrack.trackId);
            boolean sourceOnly = !selected.translated || sameAuthor && authorTrack.source != null;
            String source = sourceOnly && sameAuthor ? ownTrack.url
                    : selected.translated ? CaptionTracks.preferredSource(selected.url) : selected.url;
            if ((ownTrack == null || sameAuthor) && appliedSourceOnly == sourceOnly && appliedSource != null
                    && appliedSource.sameRendition(NativeCaptionBridge.TrackRequest.from(source))) {
                appliedRevision = selected.revision;
                appliedSelection = selected;
                if (authorTrack != null) authorTrack.revision = selected.revision;
                CaptionSecondLine.activate(video, epoch, selected.revision,
                        sourceOnly ? appliedSource.language() : selected.target, sourceOnly, true);
                return;
            }
        }
        if (authorTrack != null && !authorTrack.matches(epoch, selected.revision)) {
            authorTrack.cancel();
            authorTrack = null;
        }
        SourceSelection own = selected.translated ? CaptionTracks.ownTargetTrack(selected.url) : null;
        if (own != null) {
            if (authorTrack == null || !authorTrack.matches(epoch, selected.revision)) {
                CaptionActions.deactivate(Reason.AUTHOR_TRACK_PROBE);
                AuthorTrack probe = new AuthorTrack(epoch, selected.revision, own);
                authorTrack = probe;
                Context app = context;
                CAPTION_TRACK_IO.execute(() -> probe.load(app));
                return;
            }
            if (!authorTrack.finished) return;
            if (authorTrack.source == null) own = null;
        }
        boolean sourceOnly = !selected.translated || own != null;
        String url = own != null ? own.url
                : selected.translated ? CaptionTracks.preferredSource(selected.url) : selected.url;
        if (!selected.translated && requestEpoch == epoch && requestRevision == selected.revision
                && sourceRequestUrl != null) url = sourceRequestUrl;
        if (!CaptionUrls.isTimedText(url)) {
            CaptionActions.deactivate(Reason.INVALID_SOURCE);
            return;
        }
        if (settings == null && !appliedLive()) {
            // Never let a late credential read revive a closed visit or an old selection.
            Activation request = new Activation(epoch, selected.revision);
            pendingActivation = request;
            CaptionRuntimePorts.prepareSettings(snapshot -> {
                if (pendingActivation != request) return;
                pendingActivation = null;
                var current = NativeCaptionBridge.selection();
                if (visitId == epoch && current != null && current.revision == request.revision
                        && displayAllowed()) apply(snapshot);
            });
            return;
        }
        // A reused generation can deliver source units synchronously during activation.
        var actual = NativeCaptionBridge.TrackRequest.from(url);
        CaptionSecondLine.activate(video, epoch, selected.revision,
                sourceOnly && actual != null ? actual.language() : selected.target, sourceOnly, false);
        long generation = CaptionRuntimePorts.activate(url, sourceOnly, settings, appliedGeneration);
        if (generation < 0) return;
        if (epoch != visitId || selected != NativeCaptionBridge.selection()
                || generation != CaptionRuntimePorts.liveGeneration()) {
            CaptionSecondLine.clear();
            return;
        }
        appliedGeneration = generation;
        appliedRevision = selected.revision;
        appliedSelection = selected;
        appliedSource = actual;
        appliedSourceOnly = sourceOnly;
        CaptionDiagnostics.mark(context, "INTENT_APPLY", "video=" + video + ";epoch=" + epoch
                + ";target=" + selected.target + ";translate=" + !sourceOnly
                + ";revision=" + intent.revision + ";selection=" + selected.revision);
    }

    static boolean sameLogicalSelection(NativeCaptionBridge.Selection before,
            NativeCaptionBridge.Selection after) {
        return before != null && after != null && before.translated == after.translated
                && before.target.equals(after.target) && before.request != null
                && before.request.sameRendition(after.request);
    }

    static RawCaptionSource.Source boundAuthorTrack(String url) {
        AuthorTrack bound = authorTrack;
        NativeCaptionBridge.Selection selection = NativeCaptionBridge.selection();
        return bound != null && selection != null && bound.matches(CaptionPlayer.ownerEpoch(), selection.revision)
                && bound.track.url.equals(url) ? bound.source : null;
    }

    private static final class AuthorTrack extends CaptionTrackLoad {
        final long epoch;
        volatile long revision;
        final SourceSelection track;
        volatile RawCaptionSource.Source source;
        boolean finished;

        AuthorTrack(long epoch, long revision, SourceSelection track) {
            this.epoch = epoch;
            this.revision = revision;
            this.track = track;
        }

        boolean matches(long epoch, long revision) {
            return this.epoch == epoch && this.revision == revision;
        }

        void load(Context context) {
            RawCaptionSource.Source loaded;
            try {
                loaded = RawCaptionSource.loadUploaded(context, track, this);
            } catch (Exception unavailable) {
                loaded = null;
            }
            RawCaptionSource.Source result = loaded;
            MAIN.post(() -> {
                if (authorTrack != this || isCancelled()) return;
                source = result;
                finished = true;
                apply();
            });
        }
    }

    public static boolean onUserSwitched(Context c, boolean enabled) {
        if (c == null) return false;
        AiCaptionHook.dispatchGlobal("AI caption toggle", () -> applyUserSwitch(c, enabled));
        return true;
    }

    private static void applyUserSwitch(Context c, boolean enabled) {
        saveIntent(c, enabled);
        AiCaptionConfig.saveEnabled(c, enabled);
        AiCaptionHook.enabled(enabled);
        if (!enabled) {
            CaptionOverlay.denyDisplay(CaptionPlayer.ownerEpoch(), Reason.ENGINE_DISABLED);
            NativeCaptionBridge.setOverlayOwnsDraw(false);
        }
        retire(enabled ? Reason.CONFIGURATION_CHANGED : Reason.ENGINE_DISABLED);
        cancelReady();
        if (AiCaptionHook.enabled()) {
            Activity owner = CaptionPlayer.activity();
            if (owner != null) start(owner);
            CaptionActions.refreshConfiguration(c);
            if (!video.isEmpty()) CaptionActions.onVideoId(video);
            CaptionPlayer.resumeObservers();
            NativeCaptionBridge.refreshCatalog();
            CaptionButton.findCurrent();
            reconcileShortsCc();
            apply();
        } else {
            CaptionButton.resetVisit();
            CaptionActions.deactivate(Reason.ENGINE_DISABLED);
            if (context != null) suspend(CaptionPlayer.activity());
        }
    }

    private static void backfillIntent() {
        if (!readIntent(context).enabled) saveIntent(context, true);
    }

    private static final class Intent {
        final boolean enabled;
        final long revision;

        Intent(boolean enabled, long revision) {
            this.enabled = enabled;
            this.revision = revision;
        }
    }

    private static Intent readIntent(Context c) {
        try {
            SharedPreferences prefs = CaptionStorage.SESSION.open(c);
            return new Intent(prefs.getBoolean("ai_enabled", false),
                    Math.max(0L, prefs.getLong("revision", 0L)));
        } catch (RuntimeException unavailable) {
            return new Intent(false, 0);
        }
    }

    private static void saveIntent(Context c, boolean enabled) {
        try {
            CaptionStorage.SESSION.open(c).edit()
                    .putBoolean("ai_enabled", enabled)
                    .putLong("revision", readIntent(c).revision + 1)
                    .putString("provenance", "USER")
                    .remove("target_language").remove("translate_target").apply();
        } catch (RuntimeException unavailable) {
            CaptionDiagnostics.mark(c, "INTENT_WRITE_FAILED", "caption session preference unavailable");
        }
    }
}
