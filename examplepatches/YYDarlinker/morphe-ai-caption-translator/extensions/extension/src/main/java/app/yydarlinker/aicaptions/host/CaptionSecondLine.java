package app.yydarlinker.aicaptions.host;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import app.yydarlinker.aicaptions.CaptionAuxiliaryTimeline;
import app.yydarlinker.aicaptions.CaptionAuxiliaryCue;
import app.yydarlinker.aicaptions.TranslationPresentation;
import app.yydarlinker.aicaptions.CaptionSourceUnits;
import app.yydarlinker.aicaptions.SourceSelection;
import app.yydarlinker.aicaptions.appearance.MorpheCaptionStyleMirror;
import app.yydarlinker.aicaptions.diagnostics.CaptionDiagnostics;
import app.yydarlinker.aicaptions.overlay.CaptionOverlay;
import app.yydarlinker.aicaptions.host.CaptionSecondaryRouter.Choice;
import app.yydarlinker.aicaptions.host.CaptionSecondaryRouter.Mode;
import app.yydarlinker.aicaptions.source.RawCaptionSource;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.FutureTask;

/** Main-thread owner of the optional second caption row. */
final class CaptionSecondLine {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Method OFFICIAL_ORIGINAL = findOriginalLanguage();
    private static Context context;
    private static MorpheCaptionStyleMirror preferences;
    private static Visit visit;
    private static Load load;
    private static NativeCaptionBridge.Selection routedSelection;
    private static Choice failedTrack;
    private static CaptionSourceUnits sourceUnits;
    private static java.util.function.BooleanSupplier validWindow;
    private static long lastAt, switchAt;
    private static String sessionState = "";
    private static String routeState = "", switchState = "";

    private record Visit(String video, long epoch, long revision, String primary, boolean sourceOnly) {}

    private CaptionSecondLine() {}

    static void bind(Context app) {
        context = app;
        preferences = MorpheCaptionStyleMirror.get(app);
        preferences.observeLanguage(CaptionSecondLine::reconcile);
    }

    static void activate(String video, long epoch, long revision, String primary, boolean sourceOnly,
            boolean reuse) {
        if (!reuse) clear();
        visit = new Visit(video, epoch, revision, primary, sourceOnly);
        sessionState = "revision=" + revision + ";primary=" + tag(primary)
                + ";session=" + (reuse ? "reused;carrier=changed" : "new");
        switchEvent(sessionState);
        reconcile();
    }

    static void clear() {
        visit = null;
        routedSelection = null;
        sourceUnits = null;
        validWindow = null;
        lastAt = 0;
        routeState = switchState = sessionState = "";
        retract();
        CaptionOverlay.setAuxiliaryCues("", List.of(), null);
        CaptionDiagnostics.clearActiveCaption();
    }

    private static void retract() {
        failedTrack = null;
        if (load == null) return;
        load.cancel();
        load = null;
        CaptionOverlay.setAuxiliaryCues("", List.of(), null);
    }

    private static boolean ownsVisit() {
        NativeCaptionBridge.Selection selected = NativeCaptionBridge.selection();
        return visit != null && selected != null && CaptionSession.displayAllowed()
                && visit.video.equals(CaptionSession.video()) && visit.epoch == CaptionPlayer.ownerEpoch()
                && visit.revision == selected.revision;
    }

    private static String tag(String code) {
        return code.isEmpty() ? "" : Locale.forLanguageTag(code).stripExtensions().toLanguageTag();
    }

    private static void switchEvent(String detail) {
        switchAt = SystemClock.elapsedRealtime();
        switchState = detail;
        diagnostic("CAPTION_SWITCH", detail);
    }

    private static void diagnostic(String event, String detail) {
        CaptionDiagnostics.activeCaption(event, detail);
        CaptionDiagnostics.mark(context, event, detail);
    }

    private static void route(String path, String mode, String secondary, String catalog,
            String source, String original, SourceSelection track, String fallback) {
        String state = "epoch=" + visit.epoch + ";source=" + tag(source) + ";original=" + tag(original)
                + ";primary=" + tag(visit.primary) + ";secondary=" + tag(secondary)
                + ";path=" + path + ";mode=" + mode + ";catalog=" + catalog
                + ";trackKind=" + (track == null ? "NONE" : track.kind)
                + (fallback.isEmpty() ? "" : ";fallback=" + fallback);
        if (!routeState.equals(state)) {
            routeState = state;
            diagnostic("AUX_ROUTE", state);
        }
    }

    static Locale appLocale(Context context) {
        try {
            Object locale = Class.forName("app.morphe.extension.shared.requests.Requester")
                    .getMethod("getAppLocale").invoke(null);
            if (locale instanceof Locale app && !app.getLanguage().isEmpty()) return app;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            // Standalone hosts use the Android configuration.
        }
        var locales = context.getResources().getConfiguration().getLocales();
        return locales.isEmpty() ? Locale.getDefault() : locales.get(0);
    }

    static void reconcile() {
        if (!ownsVisit() || NativeCaptionBridge.communityOwnsDisplay()) {
            retract();
            return;
        }
        if (preferences == null) {
            Context app = context != null ? context : CaptionAddonSupport.context();
            if (app == null) return;
            bind(app);
        }
        routedSelection = NativeCaptionBridge.selection();
        var setting = preferences.secondaryLanguage();
        if (preferences.snapshot() == null || !setting.enabled() || setting.language().isEmpty()
                || "off".equalsIgnoreCase(setting.language())) {
            disable("off", "");
            return;
        }
        CaptionTracks.Snapshot catalog = CaptionTracks.snapshot(visit.video);
        String original = originalLanguage(visit.video, catalog.tracks);
        String language = switch (setting.language().toLowerCase(Locale.ROOT)) {
            case "video" -> original;
            case "default" -> appLocale(context).stripExtensions().toLanguageTag();
            default -> Locale.forLanguageTag(setting.language()).toLanguageTag();
        };
        if (language.isEmpty() || "und".equals(language)
                || matches(language, visit.primary)) {
            disable(language.isEmpty() ? "waiting_language" : "single_language", language);
            return;
        }
        var selected = NativeCaptionBridge.selection();
        boolean units = sourceUnits != null && validWindow != null && validWindow.getAsBoolean()
                && !sourceUnits.units().isEmpty();
        // A translated carrier may point at a different language than the adopted manual track.
        String source = visit.sourceOnly ? visit.primary : units ? sourceUnits.sourceLanguage()
                : selected.request != null ? selected.request.language() : "";
        var decision = CaptionSecondaryRouter.decide(language, source, original, units,
                catalog.complete, catalog.tracks, failedTrack);
        Choice choice = decision.choice();
        Mode mode = choice.mode();
        route(mode.path, mode.label, language, catalog.complete ? "ready" : "pending",
                source, original, decision.track(), decision.fallback());
        if (load == null || !load.choice.equals(choice)) {
            boolean switching = load == null || !load.choice.language().equals(language);
            if (load != null) load.cancel();
            if (switching) failedTrack = null;
            load = new Load(choice, decision.track());
            switchEvent(sessionState + ";dual=" + tag(language) + ";path=" + mode.path);
            // Even a same-language change of provider or track retires the preceding cues.
            boolean available = mode != Mode.WAIT && mode != Mode.UNAVAILABLE;
            CaptionOverlay.setAuxiliaryCues(available ? language : "", List.of(), load.visible);
        }
        var sample = CaptionPlayer.clock(visit.video);
        load.advance(sample.available ? sample.positionMs() : lastAt);
    }

    private static void disable(String reason, String language) {
        if (load != null) switchEvent(sessionState + ";dual=" + reason);
        retract();
        route(reason, reason, language, "-", "", "", null, "");
    }

    static void configurationChanged() {
        sourceUnits = null;
        validWindow = null;
        retract();
        reconcile();
    }

    static void onCarrierReady(NativeCaptionBridge.Selection selected) {
        // Rebind before the core publishes the next source window, even on same-revision replay.
        if (routedSelection != selected && ownsVisit()) reconcile();
    }

    static void onPlayback(long timeMs) {
        if (!ownsVisit() || NativeCaptionBridge.communityOwnsDisplay()) return;
        lastAt = timeMs;
        if (load != null) load.advance(timeMs);
    }

    static void onSourceUnits(CaptionSourceUnits units, long timeMs, java.util.function.BooleanSupplier valid) {
        if (!ownsVisit() || units.ownerEpoch() != visit.epoch || !units.video().equals(visit.video)) return;
        if (visit.sourceOnly && !matches(units.sourceLanguage(), visit.primary)) return;
        validWindow = valid;
        sourceUnits = units;
        lastAt = timeMs;
        reconcile();
    }

    static boolean matches(String track, String target) {
        return track.equalsIgnoreCase(target) || SourceSelection.sameWritingLanguage(track, target);
    }

    private static String originalLanguage(String video, List<SourceSelection> tracks) {
        Object manager = NativeCaptionBridge.manager();
        if (OFFICIAL_ORIGINAL != null) {
            try {
                Object code = NativeCaptionBridge.readOriginalLanguage(OFFICIAL_ORIGINAL, video, manager);
                if (code instanceof String language && !language.isEmpty()) return language;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
                AiCaptionHook.failure("original_language", unavailable);
            }
        }
        String found = "";
        for (SourceSelection track : tracks) {
            if (track.kind != SourceSelection.Kind.ASR) continue;
            if (!found.isEmpty() && !found.equalsIgnoreCase(track.language)) return "";
            found = track.language;
        }
        return found;
    }

    private static Method findOriginalLanguage() {
        String pkg = "app.morphe.extension.youtube.patches.captions.";
        try {
            Class<?> reader = Class.forName(pkg + "CaptionOriginalLanguage");
            Class<?> manager = Class.forName(pkg + "PreferredCaptionLanguagePatch$SubtitleManagerInterface");
            Method method = reader.getDeclaredMethod("forSecondaryCaption", String.class, manager);
            method.setAccessible(true);
            return method;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            return null;
        }
    }

    private static List<CaptionAuxiliaryCue> toCues(List<CaptionAuxiliaryTimeline.TimedText> timeline,
            String prefix, boolean authored) {
        var cues = new ArrayList<CaptionAuxiliaryCue>(timeline.size());
        for (var cue : timeline) {
            if (!cue.text().isBlank())
                cues.add(new CaptionAuxiliaryCue(prefix + cue.startMs(), cue.startMs(), cue.endMs(),
                        cue.text().strip(), authored, null));
        }
        cues.sort(java.util.Comparator.comparingLong(CaptionAuxiliaryCue::start));
        return List.copyOf(cues);
    }

    private static final class Load extends CaptionTrackLoad {
        final Choice choice;
        final SourceSelection track;
        final AuxOnlineWindow online;
        final Runnable retry = () -> {
            if (live() && ownsVisit()) advance(lastAt);
        };
        final Runnable visible = this::firstVisible;
        CaptionSourceUnits published;
        FutureTask<Void> task;
        List<CaptionAuxiliaryCue> authored;
        long retryAt;
        int failures;
        boolean firstVisible;
        String lastWork = "";
        final java.util.Map<String, String> onlineStates = new java.util.HashMap<>();

        Load(Choice choice, SourceSelection track) {
            this.choice = choice;
            this.track = track;
            online = choice.mode() == Mode.ONLINE ? new AuxOnlineWindow(choice.language(),
                    job -> MAIN.post(() -> {
                        if (live() && ownsVisit() && !NativeCaptionBridge.communityOwnsDisplay()
                                && validWindow != null && validWindow.getAsBoolean()) job.run();
                        else cancelOnline();
                    }), () -> advance(lastAt), this::onlineEvent) : null;
        }

        boolean live() { return !isCancelled() && load == this; }

        void firstVisible() {
            if (firstVisible || !live()) return;
            firstVisible = true;
            diagnostic("CAPTION_SWITCH", switchState + ";firstAuxMs="
                    + (SystemClock.elapsedRealtime() - switchAt));
        }

        void work(String phase, String detail) {
            if (phase.equals(lastWork)) return;
            lastWork = phase;
            diagnostic("AUX_WORK", "path=" + choice.mode().path + ";status=" + phase + ";" + detail);
        }

        private void onlineEvent(AuxOnlineClient.Event event) {
            if (!live()) return;
            String state = event.reason() + ";status=" + event.status();
            if (state.equals(onlineStates.put(event.stage(), state))) return;
            String name = "AUX_" + event.stage().toUpperCase(Locale.ROOT);
            diagnostic(name, "path=B;stage=" + event.stage() + ";reason=" + state
                    + (event.reason().equals("cooldown") ? ";remainingMs=" : ";ms=") + event.ms());
        }

        private void cancelOnline() {
            if (online != null) online.cancel();
        }

        void advance(long at) {
            lastAt = at;
            if (choice.mode() == Mode.UNAVAILABLE || choice.mode() == Mode.WAIT) return;
            if (track != null) {
                if (authored != null) return;
                if (task == null && SystemClock.elapsedRealtime() >= retryAt) fetch();
                return;
            }
            if (online != null) {
                if (validWindow == null || !validWindow.getAsBoolean()) {
                    cancelOnline();
                    onlineEvent(new AuxOnlineClient.Event("window", "invalid", 0, 0));
                    CaptionOverlay.setAuxiliaryCues(choice.language(), List.of(), visible);
                } else {
                    CaptionOverlay.setAuxiliaryCues(choice.language(), online.advance(sourceUnits, at), visible);
                }
                return;
            }
            CaptionSourceUnits snapshot = sourceUnits;
            if (snapshot != null && !snapshot.units().isEmpty()) {
                publishUnits(snapshot);
            } else {
                if (published != null) {
                    published = null;
                    CaptionOverlay.setAuxiliaryCues(choice.language(), List.of(), visible);
                }
            }
        }

        private void publishUnits(CaptionSourceUnits snapshot) {
            if (published == snapshot) return;
            if (!matches(snapshot.sourceLanguage(), choice.language())) {
                work("failed", "reason=source_mismatch");
                reconcile();
                return;
            }
            published = snapshot;
            var cues = new ArrayList<CaptionAuxiliaryCue>();
            for (var unit : snapshot.units()) {
                String text = unit.sourceText();
                if (text != null && !text.isBlank())
                    cues.add(new CaptionAuxiliaryCue(unit.unitId(), unit.startMs(), unit.endMs(),
                            text, false, unit));
            }
            CaptionOverlay.setAuxiliaryCues(choice.language(), cues, visible);
        }

        private void later(long delay, String reason) {
            if (reason != null) work(reason, "retryMs=" + delay);
            retryAt = SystemClock.elapsedRealtime() + delay;
            MAIN.removeCallbacks(retry);
            MAIN.postDelayed(retry, delay);
        }

        private void fetch() {
            enqueue(() -> {
                long started = SystemClock.elapsedRealtime();
                List<CaptionAuxiliaryCue> cues = List.of();
                String layer = "uploaded";
                try {
                    if (choice.mode() == Mode.A_TRACK) {
                        var parsed = RawCaptionSource.cachedOriginal(context, track);
                        layer = "disk";
                        if (parsed == null && !isCancelled()) {
                            parsed = RawCaptionSource.loadOriginal(context, track, this);
                            layer = "original_load";
                        }
                        if (parsed != null && !isCancelled())
                            cues = toCues(parsed.timedText(), "original-", true);
                    } else {
                        RawCaptionSource.Source raw = RawCaptionSource.loadUploaded(context, track, this);
                        if (raw != null && !isCancelled()) cues = TranslationPresentation.authoredCues(
                                raw.body, raw.document, raw.descriptor, choice.language());
                    }
                } catch (Exception | LinkageError unavailable) {
                    if (!isCancelled()) AiCaptionHook.failure("aux_track_fetch", unavailable);
                }
                var result = cues;
                String loadedFrom = layer;
                MAIN.post(() -> {
                    task = null;
                    if (!live() || !ownsVisit()) return;
                    if (result.isEmpty() && ++failures < 3) {
                        later(failures * 5000L, "upload_backoff");
                        return;
                    }
                    if (result.isEmpty()) {
                        work("failed", "reason=track_load_failed");
                        failedTrack = choice;
                        reconcile();
                        return;
                    }
                    authored = result;
                    work("complete", "ms=" + (SystemClock.elapsedRealtime() - started)
                            + ";cues=" + result.size() + ";layer=" + loadedFrom);
                    CaptionOverlay.setAuxiliaryCues(choice.language(), result, visible);
                });
            }, 1);
        }

        private void enqueue(Runnable job, int count) {
            task = CaptionAuxiliaryWork.submit(job);
            if (task == null) later(350, "queue_full");
            else work("queued", "count=" + count);
        }

        @Override void cancel() {
            super.cancel();
            cancelOnline();
            MAIN.removeCallbacks(retry);
            if (task != null) work("cancelled", "reason=selection");
            CaptionAuxiliaryWork.cancel(task);
        }
    }
}
