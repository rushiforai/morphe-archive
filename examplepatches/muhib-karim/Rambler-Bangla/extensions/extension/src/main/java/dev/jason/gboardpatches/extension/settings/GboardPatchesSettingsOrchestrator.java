package dev.jason.gboardpatches.extension.settings;

import java.util.*;

/** Owns settings host state transitions without depending on Android lifecycle or UI classes. */
public final class GboardPatchesSettingsOrchestrator<F, I> {
    public enum EffectKind {
        REQUEST_RENDER, APPLY_RENDER, APPLY_RECOVERY, REFRESH_DEPENDENCIES, SCROLL_TO_TOP,
        SCHEDULE_REFRESH, CANCEL_REFRESH, CANCEL_PENDING_RENDER, EXECUTE_INTENT, EXIT, SHOW_FATAL
    }

    public static final class Event<F, I> {
        private enum Kind { RESUME, PAUSE, REQUEST_RENDER, OPEN, REPLACE_PATH, SET_EXIT_ON_EMPTY_BACK_STACK, BACK, RENDER_READY, RENDER_FAILED, RECOVERY_READY, RECOVERY_FAILED, FATAL, FEATURE_INTENT, MODAL_SHOWN, MODAL_DISMISSED }
        private final Kind kind; private final F feature; private final List<F> path; private final int generation; private final long refreshIntervalMs; private final I payload; private final Boolean exitOnEmptyBackStack;
        private Event(Kind k, F f, List<F> p, int g, long r, I pay) { this(k, f, p, g, r, pay, null); }
        private Event(Kind k, F f, List<F> p, int g, long r, I pay, Boolean exitOnEmpty) { kind = k; feature = f; path = p; generation = g; refreshIntervalMs = r; payload = pay; exitOnEmptyBackStack = exitOnEmpty; }
        public static <F, I> Event<F, I> resume() { return simple(Kind.RESUME); }
        public static <F, I> Event<F, I> pause() { return simple(Kind.PAUSE); }
        public static <F, I> Event<F, I> requestRender() { return simple(Kind.REQUEST_RENDER); }
        public static <F, I> Event<F, I> open(F feature) { return new Event<>(Kind.OPEN, feature, Collections.emptyList(), 0, 0L, null); }
        public static <F, I> Event<F, I> replacePath(List<? extends F> p) { return new Event<>(Kind.REPLACE_PATH, null, p == null ? Collections.emptyList() : new ArrayList<>(p), 0, 0L, null); }
        public static <F, I> Event<F, I> replacePath(List<? extends F> p, boolean exitOnEmptyBackStack) { return new Event<>(Kind.REPLACE_PATH, null, p == null ? Collections.emptyList() : new ArrayList<>(p), 0, 0L, null, Boolean.valueOf(exitOnEmptyBackStack)); }
        public static <F, I> Event<F, I> setExitOnEmptyBackStack(boolean exitOnEmptyBackStack) { return new Event<>(Kind.SET_EXIT_ON_EMPTY_BACK_STACK, null, Collections.emptyList(), 0, 0L, null, Boolean.valueOf(exitOnEmptyBackStack)); }
        public static <F, I> Event<F, I> back() { return simple(Kind.BACK); }
        public static <F, I> Event<F, I> renderReady(int g, long ms) { return new Event<>(Kind.RENDER_READY, null, Collections.emptyList(), g, ms, null); }
        public static <F, I> Event<F, I> renderFailed(int g) { return new Event<>(Kind.RENDER_FAILED, null, Collections.emptyList(), g, 0L, null); }
        public static <F, I> Event<F, I> recoveryReady(int g, long ms) { return new Event<>(Kind.RECOVERY_READY, null, Collections.emptyList(), g, ms, null); }
        public static <F, I> Event<F, I> recoveryFailed(int g) { return new Event<>(Kind.RECOVERY_FAILED, null, Collections.emptyList(), g, 0L, null); }
        public static <F, I> Event<F, I> fatal() { return simple(Kind.FATAL); }
        public static <F, I> Event<F, I> featureIntent(I intent) { return new Event<>(Kind.FEATURE_INTENT, null, Collections.emptyList(), 0, 0L, intent); }
        public static <F, I> Event<F, I> modalShown() { return simple(Kind.MODAL_SHOWN); }
        public static <F, I> Event<F, I> modalDismissed() { return simple(Kind.MODAL_DISMISSED); }
        private static <F, I> Event<F, I> simple(Kind k) { return new Event<>(k, null, Collections.emptyList(), 0, 0L, null); }
    }

    public static final class Effect<F, I> {
        private final EffectKind kind; private final int generation; private final F feature; private final long delayMs; private final I payload;
        private Effect(EffectKind k, int g, F f, long d, I p) { kind = k; generation = g; feature = f; delayMs = d; payload = p; }
        public EffectKind getKind() { return kind; }
        public int getGeneration() { return generation; }
        public F getFeature() { return feature; }
        public long getDelayMs() { return delayMs; }
        public I getPayload() { return payload; }
    }

    public static final class State<F> {
        private final F current; private final List<F> backStack; private final int renderGeneration, modalCount;
        private final boolean resumed, fatal, exitOnEmptyBackStack; private final long refreshIntervalMs;
        private State(F c, List<F> bs, int rg, boolean res, int mc, long ri, boolean fat, boolean exitOnEmpty) {
            current = c; backStack = Collections.unmodifiableList(new ArrayList<>(bs)); renderGeneration = rg; resumed = res; modalCount = mc; refreshIntervalMs = ri; fatal = fat; exitOnEmptyBackStack = exitOnEmpty;
        }
        public F getCurrent() { return current; }
        public List<F> getBackStack() { return backStack; }
        public int getRenderGeneration() { return renderGeneration; }
        public boolean isResumed() { return resumed; }
        public int getModalCount() { return modalCount; }
        public long getRefreshIntervalMs() { return refreshIntervalMs; }
        public boolean isFatal() { return fatal; }
        public boolean isExitOnEmptyBackStack() { return exitOnEmptyBackStack; }
    }

    public static final class Transition<F, I> {
        private final State<F> state; private final List<Effect<F, I>> effects;
        private Transition(State<F> s, List<Effect<F, I>> e) { state = s; effects = Collections.unmodifiableList(new ArrayList<>(e)); }
        public State<F> getState() { return state; }
        public List<Effect<F, I>> getEffects() { return effects; }
    }

    private final List<F> backStack = new ArrayList<>();
    private F current; private int renderGeneration, modalCount; private boolean resumed, fatal, exitOnEmptyBackStack; private long refreshIntervalMs;

    public synchronized Transition<F, I> accept(Event<F, I> event) {
        if (event == null) return transition(Collections.emptyList());
        List<Effect<F, I>> effects = new ArrayList<>(); if (fatal) return transition(effects);
        switch (event.kind) {
            case RESUME: resumed = true; add(effects, EffectKind.REFRESH_DEPENDENCIES); requestRender(effects); break;
            case PAUSE: resumed = false; renderGeneration++; add(effects, EffectKind.CANCEL_PENDING_RENDER); cancelRefresh(effects); break;
            case REQUEST_RENDER: requestRender(effects); break;
            case OPEN:
                if (event.feature != null) { if (current == null) { backStack.clear(); exitOnEmptyBackStack = false; } else backStack.add(current); current = event.feature; navigationEffects(effects); }
                break;
            case REPLACE_PATH: replacePath(event.path, event.exitOnEmptyBackStack, effects); break;
            case SET_EXIT_ON_EMPTY_BACK_STACK:
                if (event.exitOnEmptyBackStack != null) exitOnEmptyBackStack = event.exitOnEmptyBackStack;
                break;
            case BACK:
                if (current == null || (backStack.isEmpty() && exitOnEmptyBackStack)) add(effects, EffectKind.EXIT);
                else { current = backStack.isEmpty() ? null : backStack.remove(backStack.size() - 1); navigationEffects(effects); }
                break;
            case RENDER_READY: applyReady(effects, EffectKind.APPLY_RENDER, event.generation, event.refreshIntervalMs); break;
            case RENDER_FAILED: if (event.generation == renderGeneration) add(effects, EffectKind.APPLY_RECOVERY); break;
            case RECOVERY_READY: applyReady(effects, EffectKind.APPLY_RECOVERY, event.generation, event.refreshIntervalMs); break;
            case RECOVERY_FAILED: if (event.generation == renderGeneration) enterFatal(effects); break;
            case FATAL: enterFatal(effects); break;
            case FEATURE_INTENT: if (event.payload != null) effects.add(new Effect<>(EffectKind.EXECUTE_INTENT, renderGeneration, current, 0L, event.payload)); break;
            case MODAL_SHOWN: modalCount++; cancelRefresh(effects); break;
            case MODAL_DISMISSED: if (modalCount > 0) modalCount--; scheduleRefreshIfAllowed(effects); break;
            default: break;
        }
        return transition(effects);
    }

    public synchronized State<F> snapshot() { return new State<>(current, backStack, renderGeneration, resumed, modalCount, refreshIntervalMs, fatal, exitOnEmptyBackStack); }

    private void applyReady(List<Effect<F, I>> e, EffectKind k, int g, long ms) {
        if (g != renderGeneration) return;
        refreshIntervalMs = Math.max(0L, ms); add(e, k); cancelRefresh(e); scheduleRefreshIfAllowed(e);
    }
    private void replacePath(List<F> path, Boolean exitOnEmpty, List<Effect<F, I>> effects) {
        List<F> clean = new ArrayList<>(); for (F f : path) if (f != null) clean.add(f);
        if (clean.isEmpty()) return;
        if (exitOnEmpty != null) exitOnEmptyBackStack = exitOnEmpty;
        backStack.clear(); backStack.addAll(clean.subList(0, clean.size() - 1)); current = clean.get(clean.size() - 1); navigationEffects(effects);
    }
    private void navigationEffects(List<Effect<F, I>> e) { add(e, EffectKind.REFRESH_DEPENDENCIES); add(e, EffectKind.SCROLL_TO_TOP); requestRender(e); }
    private void requestRender(List<Effect<F, I>> e) { renderGeneration++; add(e, EffectKind.REQUEST_RENDER); }
    private void scheduleRefreshIfAllowed(List<Effect<F, I>> e) { if (resumed && modalCount == 0 && refreshIntervalMs > 0L) e.add(new Effect<>(EffectKind.SCHEDULE_REFRESH, renderGeneration, current, refreshIntervalMs, null)); }
    private void cancelRefresh(List<Effect<F, I>> e) { e.add(new Effect<>(EffectKind.CANCEL_REFRESH, renderGeneration, current, refreshIntervalMs, null)); }
    private void enterFatal(List<Effect<F, I>> e) { fatal = true; renderGeneration++; cancelRefresh(e); add(e, EffectKind.SHOW_FATAL); }
    private void add(List<Effect<F, I>> e, EffectKind k) { e.add(new Effect<>(k, renderGeneration, current, 0L, null)); }
    private Transition<F, I> transition(List<Effect<F, I>> e) { return new Transition<>(snapshot(), e); }
}
