package app.yydarlinker.aicaptions.host;

import app.yydarlinker.aicaptions.CaptionApiClient;
import app.yydarlinker.aicaptions.CaptionCredentialRef;
import app.yydarlinker.aicaptions.CaptionDisplayPage;
import app.yydarlinker.aicaptions.CaptionEventTimeline;
import app.yydarlinker.aicaptions.CaptionPresentationBudget;
import app.yydarlinker.aicaptions.CaptionRenderSpec;
import app.yydarlinker.aicaptions.RebuildApi;
import app.yydarlinker.aicaptions.RebuildController;
import app.yydarlinker.aicaptions.RebuildSource;
import app.yydarlinker.aicaptions.TranslationOutput;
import app.yydarlinker.aicaptions.TranslationPresentation;
import app.yydarlinker.aicaptions.TranslationRuntime;
import app.yydarlinker.aicaptions.TranslationSettings;
import app.yydarlinker.aicaptions.TranslationSourceAccess;
import app.yydarlinker.aicaptions.diagnostics.CaptionDiagnostics;
import app.yydarlinker.aicaptions.overlay.CaptionOverlay;
import app.yydarlinker.aicaptions.settings.AiCaptionConfig;
import app.yydarlinker.aicaptions.settings.ApiProfiles;
import app.yydarlinker.aicaptions.settings.CaptionStrings;
import app.yydarlinker.aicaptions.settings.ProviderModelCatalog;
import app.yydarlinker.aicaptions.settings.SecureApiKey;
import app.yydarlinker.aicaptions.source.RawCaptionSource;
import app.yydarlinker.aicaptions.source.SourceCaptionCache;

import android.app.Activity;
import android.content.Context;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.util.Log;

import app.yydarlinker.caption.contracts.CaptionContracts.*;

import java.util.List;

/** Binds the host controller, settings and overlay to the translation runtime. */
public final class CaptionRuntimePorts extends TranslationRuntime.Host
        implements CaptionPort,
                CaptionActions.SettingsServices,
                TranslationOutput.Sink {
    private static final CaptionRuntimePorts INSTANCE = new CaptionRuntimePorts();
    private static volatile Context context;
    // Credentials must never queue behind a slow authored-caption network fetch.
    private static final java.util.concurrent.ExecutorService SETTINGS_IO =
            java.util.concurrent.Executors.newSingleThreadExecutor(task -> {
                Thread thread = new Thread(task, "CaptionSettingsIO");
                thread.setDaemon(true);
                return thread;
            });
    private static String faultSession = "";
    private static int consecutiveDrawFaults;

    static void install(Activity activity) {
        context = activity.getApplicationContext();
        TranslationRuntime.install(INSTANCE);
        TranslationOutput.install(INSTANCE);
        CaptionActions.install(INSTANCE, INSTANCE);
    }

    static void start(Activity activity) {
        CaptionOverlay.setActivity(activity);
        RebuildController.activity(context);
    }

    @Override
    public void command(Action action, String value) {
        Context c = context;
        if (c == null) return;
        switch (action) {
            case ACTIVATE:
            case PREWARM:
            case SOURCE:
                if (selectionOn()) {
                    var selected = NativeCaptionBridge.selection();
                    long visit = CaptionPlayer.ownerEpoch();
                    prepareSettings(settings -> {
                        if (selectionOn() && visit == CaptionPlayer.ownerEpoch()
                                && selected == NativeCaptionBridge.selection())
                            RebuildController.activatePrepared(c, value, action == Action.SOURCE,
                                    action != Action.PREWARM, settings);
                    });
                }
                break;
            case DEACTIVATE:
                Reason reason = Reason.parse(value);
                CaptionSession.retire(reason);
                RebuildController.stop(reason);
                break;
            case VIDEO:
                if (value.isEmpty()) RebuildController.stop(Reason.VISIT_EXIT);
                else RebuildController.video(value);
                break;
            case PLAYER_TYPE:
                CaptionOverlay.setPlayerType(value);
                break;
            case CONFIGURATION:
                if (AiCaptionHook.enabled()) CaptionSecondLine.configurationChanged();
                if (!CaptionSession.reloadSelection()) RebuildController.refresh(c);
                CaptionOverlay.refreshStyle(c);
                break;
            case APPEARANCE:
            case POSITION_RESET:
                CaptionOverlay.refreshStyle(c);
                break;
            case CLEAR_CACHE:
                RebuildController.clearCache(c);
                break;
            case RECOVER:
                RebuildController.refresh(c);
                break;
            default:
                break;
        }
    }

    static long liveGeneration() { return RebuildController.liveGeneration(); }

    static void prepareSettings(java.util.function.Consumer<TranslationSettings> ready) {
        Context app = context;
        long queued = android.os.SystemClock.uptimeMillis();
        SETTINGS_IO.execute(() -> {
            long started = android.os.SystemClock.uptimeMillis();
            TranslationSettings snapshot;
            try {
                snapshot = INSTANCE.settings(app);
            } catch (RuntimeException | LinkageError failure) {
                AiCaptionHook.failure("activation_settings", failure);
                snapshot = new TranslationSettings(false, "", "", "", "", "");
            }
            long finished = android.os.SystemClock.uptimeMillis();
            if (finished - queued >= 32)
                CaptionDiagnostics.mark(app, "SETTINGS_DELAY", "queue_ms=" + (started - queued)
                        + ";read_ms=" + (finished - started));
            TranslationSettings result = snapshot;
            AiCaptionHook.dispatchGlobal("activation_settings", () -> ready.accept(result));
        });
    }

    static long activate(String url, boolean sourceOnly, TranslationSettings settings, long previous) {
        if (!INSTANCE.selectionOn()) return -1;
        long generation = settings == null
                ? RebuildController.reselect(context, url, sourceOnly, previous)
                : RebuildController.activatePrepared(context, url, sourceOnly, true, settings);
        if (generation >= 0) return generation;
        CaptionDiagnostics.mark(context, "SESSION_ACTIVATE", "visit=" + CaptionPlayer.ownerEpoch()
                + ";reason=" + Reason.ACTIVATION_FAILED);
        CaptionActions.deactivate(Reason.ACTIVATION_FAILED);
        return -1;
    }

    static void refreshSourceRequest(String url) {
        RebuildController.refreshSourceRequest(url);
    }

    static boolean sessionOwnsDisplay() {
        return RebuildController.ownsCaptionDisplay();
    }

    @Override
    protected void sessionDisplayChanged() {
        AiCaptionHook.dispatchGlobal("caption session display", () -> {
            if (RebuildController.visible() && !sessionOwnsDisplay()) CaptionOverlay.clear(null);
            NativeCaptionBridge.syncDrawOwnership();
        });
    }

    @Override
    public boolean active() {
        return sessionOwnsDisplay();
    }

    @Override
    public boolean ownsNativeTrack() {
        return RebuildController.ownsNativeTrack() || active();
    }

    @Override
    public String videoId() {
        return CaptionSession.video();
    }

    @Override
    public String restoreTarget(String url) {
        return url;
    }

    @Override
    public void playback(long at) {
        RebuildController.time(at);
    }

    @Override
    public TranslationSettings settings(Context c) {
        synchronized (ApiProfiles.LOCK) {
            AiCaptionConfig.RequestSettings read = AiCaptionConfig.requestSettings(c);
            AiCaptionConfig.ProviderSettings p = read.provider;
            return new TranslationSettings(
                    p.enabled,
                    p.baseUrl,
                    p.model,
                    p.prompt,
                    read.apiKey,
                    p.preferenceProvenance);
        }
    }

    private static TranslationSourceAccess.Source adapt(RawCaptionSource.Source source) {
        return source == null
                ? null
                : new TranslationSourceAccess.Source(
                        source.body,
                        source.document,
                        source.timingProfile,
                        source.timingQuality,
                        source.timingEvidence);
    }

    @Override
    protected TranslationSourceAccess.Source load(
            Context c, String url, boolean translate, CaptionApiClient.RequestControl control)
            throws Exception {
        RawCaptionSource.Source raw = translate ? null : CaptionSession.boundAuthorTrack(url);
        if (raw == null) raw = RawCaptionSource.load(c, url, translate, control);
        return adapt(raw);
    }

    @Override
    protected TranslationSourceAccess.Source reference(
            Context c, String url, RebuildSource primary, CaptionApiClient.RequestControl control)
            throws Exception {
        return adapt(RawCaptionSource.reference(c, url, primary, control));
    }

    @Override
    protected boolean selectionOn() {
        return CaptionSession.displayAllowed() && NativeCaptionBridge.selection() != null;
    }

    @Override
    protected String target() {
        NativeCaptionBridge.Selection selected = NativeCaptionBridge.selection();
        return selected == null ? "" : selected.target;
    }

    @Override
    protected boolean authoredTrack(String url) {
        return CaptionTracks.authored(url);
    }

    @Override
    protected boolean transitioning() {
        return CaptionPlayer.transitioning();
    }

    @Override
    protected long ownerEpoch() {
        return CaptionPlayer.ownerEpoch();
    }

    @Override
    protected PlaybackState playbackState() {
        Activity a = CaptionPlayer.activity();
        try {
            MediaController c = a == null ? null : a.getMediaController();
            return c == null || !a.getPackageName().equals(c.getPackageName())
                    ? null : c.getPlaybackState();
        } catch (RuntimeException unavailable) {
            return null;
        }
    }

    @Override
    protected TranslationRuntime.ClockSample clock(String owner) {
        return CaptionPlayer.clock(owner);
    }

    @Override
    protected String sourceKey(String url) {
        try {
            return SourceCaptionCache.key(url);
        } catch (Exception e) {
            return super.sourceKey(url);
        }
    }

    @Override
    protected String message(Context c, String key) {
        return CaptionStrings.get(c, key);
    }

    @Override
    protected void mark(Context c, String stage, String detail, CaptionCredentialRef ref) {
        CaptionDiagnostics.mark(c, stage, detail, ref);
    }

    @Override
    protected void clearSourceCache(Context c) {
        SourceCaptionCache.clear(c);
    }

    @Override
    protected void cacheClearFinished(Context c, boolean success) {
        android.widget.Toast.makeText(
                        c,
                        CaptionStrings.get(c, success ? "message_e8b2177e1cd3" : "config_operation_uncertain"),
                        android.widget.Toast.LENGTH_SHORT)
                .show();
    }

    @Override
    protected String redact(String text, String key, int limit) {
        return CaptionDiagnostics.redact(text, key, limit);
    }

    @Override
    protected String errorDetail(Throwable error) {
        return CaptionDiagnostics.errorDetail(error);
    }

    @Override
    public CaptionPresentationBudget budget() {
        return CaptionOverlay.budget();
    }

    /** The overlay's view of a render guard. */
    private static CaptionOverlay.RenderGuard guard(TranslationOutput.RenderGuard value) {
        return new CaptionOverlay.RenderGuard() {
            public boolean isValid() { return value.isValid(); }
            public void onApplied() { value.onApplied(); }
            public boolean sourceOnly() { return value.sourceOnly(); }
            public boolean onDrawn() {
                if (!value.isValid()) return false;
                NativeCaptionBridge.onCaptionDrawn();
                if (faultSession.equals(value.session())) consecutiveDrawFaults = 0;
                return NativeCaptionBridge.suppressNativeDraw();
            }
            public void onDisplayFault(RuntimeException fault) { displayFault(value, fault); }
            public long displayPosition(long supplied) { return value.displayPosition(supplied); }
            public String identity() { return value.identity(); }
            public String session() { return value.session(); }
            public long windowStart() { return value.windowStart(); }
            public long windowEnd() { return value.windowEnd(); }
            public String blankReason() { return value.blankReason(); }
            public CaptionCredentialRef credential() { return value.credential(); }
        };
    }

    @Override
    public void clear(TranslationOutput.RenderGuard g) {
        CaptionOverlay.clear(guard(g));
    }

    @Override
    public void hide(TranslationOutput.RenderGuard g) {
        display(g, () -> CaptionOverlay.hide(guard(g)));
    }

    @Override
    public void refreshSurface() {
        CaptionOverlay.refreshSurface(true);
    }

    @Override
    public void present(TranslationOutput.Frame frame) {
        // Worker completions cross the host handoff once, with independent source and display guards.
        AiCaptionHook.dispatch("caption frame", () -> TranslationOutput.Sink.super.present(frame));
    }

    @Override
    public void position(long at, TranslationOutput.RenderGuard g) {
        CaptionOverlay.position(at, guard(g));
    }

    @Override
    public void sourceUnits(app.yydarlinker.aicaptions.CaptionSourceUnits units, long at,
            TranslationOutput.RenderGuard owner) {
        AiCaptionHook.dispatch("auxiliary source window", () -> {
            if (owner.isValid()) CaptionSecondLine.onSourceUnits(units, at, owner::sourceGenerationValid);
        });
    }

    @Override
    public void showStatus(String text, TranslationOutput.RenderGuard g) {
        display(g, () -> CaptionOverlay.showStatus(text, guard(g)));
    }

    @Override
    public void showWaitingEvent(
            String text,
            TranslationOutput.RenderGuard g,
            String id,
            long start,
            long end,
            long at) {
        display(g, () -> CaptionOverlay.showWaitingEvent(text, guard(g), id, start, end, at));
    }

    @Override
    public void showEvent(String text, TranslationOutput.RenderGuard g, String id,
            long start, long end, long at, CaptionRenderSpec spec) {
        showEvent(text, g, id, start, end, at, spec, null);
    }

    @Override
    public void showEvent(
            String text,
            TranslationOutput.RenderGuard g,
            String id,
            long start,
            long end,
            long at,
            CaptionRenderSpec spec,
            CaptionEventTimeline sourceTimeline) {
        display(g, () -> {
            CaptionOverlay.showEvent(text, guard(g), id, start, end, at, spec, sourceTimeline);
        });
    }

    private static void display(TranslationOutput.RenderGuard owner, Runnable draw) {
        AiCaptionHook.dispatch("caption display", () -> {
            if (!owner.isValid()) return;
            if (!sessionOwnsDisplay()) {
                // Native already supplies this frame. Avoid resubmitting a waiting status every tick.
                owner.onApplied();
                return;
            }
            try {
                draw.run();
            } catch (RuntimeException fault) {
                displayFault(owner, fault);
            }
        });
    }

    private static void displayFault(TranslationOutput.RenderGuard owner, RuntimeException fault) {
        if (!owner.isValid()) return;
        if (!faultSession.equals(owner.session())) {
            faultSession = owner.session();
            consecutiveDrawFaults = 0;
        }
        // Retry one failed draw without flashing the source window. A second failure
        // without a successful draw ends display ownership for this session.
        boolean terminal = consecutiveDrawFaults >= 1;
        if (!owner.onDisplayFault(terminal)) return;
        consecutiveDrawFaults++;
        try {
            CaptionOverlay.clear(null);
        } finally {
            if (terminal || !owner.sourceOnly()) NativeCaptionBridge.setOverlayOwnsDraw(false);
            Log.w("AiCaptions", "caption display fault: " + fault.getClass().getName());
        }
    }

    @Override
    public List<CaptionDisplayPage> displayPages(
            String text,
            long start,
            long end,
            CaptionPresentationBudget geometry,
            CaptionRenderSpec spec) {
        return TranslationPresentation.pages(text, start, end, geometry, spec);
    }

    @Override
    public List<CaptionDisplayPage> displayPages(
            String text,
            long start,
            long end,
            CaptionPresentationBudget geometry,
            CaptionRenderSpec spec,
            CaptionEventTimeline sourceTimeline) {
        return TranslationPresentation.pages(text, start, end, geometry, spec, sourceTimeline);
    }

    @Override
    public List<String> models(String endpoint) throws Exception {
        AiCaptionConfig.ProviderSettings cfg = AiCaptionConfig.load(context);
        String profile = ApiProfiles.active(context);
        if (!endpoint.equals(cfg.baseUrl)) throw new IllegalStateException("profile_changed");
        return ProviderModelCatalog.fetch(
                endpoint,
                () -> {
                    synchronized (ApiProfiles.LOCK) {
                        AiCaptionConfig.ProviderSettings now = AiCaptionConfig.load(context);
                        if (!profile.equals(ApiProfiles.active(context))
                                || !cfg.baseUrl.equals(now.baseUrl)
                                || !cfg.credentialId.equals(now.credentialId))
                            throw new IllegalStateException("profile_changed");
                        return SecureApiKey.load(context);
                    }
                });
    }

    @Override
    public CaptionActions.ApiTestResult testApi() throws Exception {
        RebuildApi.TestResult result = RebuildApi.test(settings(context));
        return new CaptionActions.ApiTestResult(result.translation(), result.reasoningObserved());
    }
}
