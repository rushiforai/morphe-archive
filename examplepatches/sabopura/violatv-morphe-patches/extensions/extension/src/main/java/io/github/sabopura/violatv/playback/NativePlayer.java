package io.github.sabopura.violatv.playback;

import java.util.concurrent.ConcurrentHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature B1. Twitch decides per channel whether a live stream opens in its React Native
 * "Ultralight" theatre or in the Android one, and a server experiment moves some accounts to the
 * React Native one, where ViolaTV's playback and ad features do not reach. While the switch is on,
 * every channel gets the decision Twitch gives a channel that is not live, which keeps the Android
 * player; background React Native theatre preloads are stopped so they cannot play hidden audio under
 * the Android player, and stuck or fallback-only native stream preloads fall back to Twitch's direct
 * stream query instead of freezing on an empty player shell.
 */
public final class NativePlayer {
    private static final int FEATURE = Features.PLAYBACK_NATIVE_PLAYER;
    static final String FALLBACK_SIMPLE_NAME = "ChannelNameOnlyFallbackStreamModel";

    private NativePlayer() {
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** Hook (ReplaceReturn of Twitch's theatre route decision). */
    public static Object route(Object decision) {
        try {
            if (on()) {
                stopRnBackgroundPlayers();
                return refused();
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return decision;
    }

    /** Hook (SkipIf at the entry of TwitchRNTheatreVideoPreloader.preload): skips warming an unused RN player while on. */
    public static boolean skipRnPreload() {
        try {
            return on();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    /**
     * Hook (ReplaceCalls of BehaviorSubject.onNext in StreamPreloader's response handler): turns a
     * ChannelNameOnlyFallbackStreamModel preload result into Empty so the Android theatre fetches the full StreamModel.
     */
    public static void emitPreloadState(Object subject, Object state) {
        Object next = state;
        try {
            if (on()) next = sanitizePreloadState(state);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        subjectOnNext(subject, next);
    }

    /**
     * Hook (ReplaceCalls of ConcurrentHashMap.get in StreamPreloader.observeStream, withThis = true): evicts orphaned
     * Loading entries whose disposable was cleared or disposed, and fallback-only entries that lack a StreamModel.
     */
    public static Object readStreamPreload(Object preloader, ConcurrentHashMap<?, ?> observers, Object key) {
        Object observer = null;
        boolean read = false;
        try {
            observer = observers.get(key);
            read = true;
            if (on() && observer != null && key != null && isStaleObserver(observer, streamCacheOf(preloader), key)) {
                observers.remove(key, observer);
                return null;
            }
        } catch (Throwable error) {
            if (!read) throw error;
            Guard.failed(FEATURE, error);
        }
        return observer;
    }

    /**
     * Hook (ReplaceCalls of ConcurrentHashMap.get in SingleStreamPlayerPresenter's manifest loader, withThis = true):
     * evicts orphaned Loading token preloads whose disposable was cleared or disposed.
     */
    public static Object readTokenPreload(Object livePresenter, ConcurrentHashMap<?, ?> observers, Object key) {
        Object observer = null;
        boolean read = false;
        try {
            observer = observers.get(key);
            read = true;
            if (on() && observer != null && key != null) {
                Object preloader = preloaderOfPresenter(livePresenter);
                if (preloader != null && isStaleObserver(observer, tokenCacheOf(preloader), key)) {
                    observers.remove(key, observer);
                    return null;
                }
            }
        } catch (Throwable error) {
            if (!read) throw error;
            Guard.failed(FEATURE, error);
        }
        return observer;
    }

    static void stopRnBackgroundPlayers() {
        Object feed = feedRegistry();
        if (feed != null) pauseFeedPlayer(feed);
        Object holder = preloadHolder();
        if (holder != null) {
            Object host = hostPreloadOwner();
            if (host != null) cancelPreload(holder, host);
            Object surface = surfacePreloadOwner();
            if (surface != null) cancelPreload(holder, surface);
        }
    }

    static Object sanitizePreloadState(Object state) {
        if (state == null) return null;
        try {
            if (isFallbackStream(loadedValueOf(state))) {
                Object empty = emptyPreloadState();
                if (empty != null) return empty;
            }
        } catch (ClassCastException notLoaded) {
            // Not a Loaded wrapper; pass through unchanged.
        }
        return state;
    }

    static boolean isStaleObserver(Object observer, Object cache, Object key) {
        Object subject = subjectOfObserver(observer);
        Object state = subject == null ? null : currentSubjectValue(subject);
        if (state == null) return false;
        try {
            if (isFallbackStream(loadedValueOf(state))) return true;
        } catch (ClassCastException notLoaded) {
            // Not a Loaded wrapper; check if it is an orphaned Loading state.
        }
        if (!String.valueOf(state).startsWith("Loading(")) return false;
        ConcurrentHashMap<?, ?> disposables = cache == null ? null : disposablesOfCache(cache);
        Object disposable = disposables == null ? null : disposables.get(key);
        return disposable == null || isDisposed(disposable);
    }

    static boolean isFallbackStream(Object value) {
        return value != null && FALLBACK_SIMPLE_NAME.equals(value.getClass().getSimpleName());
    }

    /** A bridge: the patch fills this with a read of the decision for a channel that is not live. */
    static Object refused() {
        return null;
    }

    /** A bridge: FeedPlayerRegistry.INSTANCE. */
    static Object feedRegistry() {
        return null;
    }

    /** A bridge: FeedPlayerRegistry.pauseActiveFeedPlayer(). */
    static void pauseFeedPlayer(Object registry) {
    }

    /** A bridge: PreloadHolder.INSTANCE. */
    static Object preloadHolder() {
        return null;
    }

    /** A bridge: PreloadOwner.Host. */
    static Object hostPreloadOwner() {
        return null;
    }

    /** A bridge: PreloadOwner.Surface. */
    static Object surfacePreloadOwner() {
        return null;
    }

    /** A bridge: PreloadHolder.cancel(PreloadOwner). */
    static void cancelPreload(Object holder, Object owner) {
    }

    /** A bridge: StateObserver's BehaviorSubject field. */
    static Object subjectOfObserver(Object observer) {
        return null;
    }

    /** A bridge: BehaviorSubject.onNext(Object). */
    static void subjectOnNext(Object subject, Object value) {
    }

    /** A bridge: BehaviorSubject.getValue(). */
    static Object currentSubjectValue(Object subject) {
        return null;
    }

    /** A bridge: PreloadState.Empty singleton. */
    static Object emptyPreloadState() {
        return null;
    }

    /** A bridge: PreloadState.Loaded value field. */
    static Object loadedValueOf(Object loaded) {
        return null;
    }

    /** A bridge: StreamPreloader's stream model cache field. */
    static Object streamCacheOf(Object preloader) {
        return null;
    }

    /** A bridge: StreamPreloader's playback token cache field. */
    static Object tokenCacheOf(Object preloader) {
        return null;
    }

    /** A bridge: PreloadCache's active Disposables map field. */
    static ConcurrentHashMap<?, ?> disposablesOfCache(Object cache) {
        return null;
    }

    /** A bridge: SingleStreamPlayerPresenter's StreamPreloader field. */
    static Object preloaderOfPresenter(Object livePresenter) {
        return null;
    }

    /** A bridge: RxJava Disposable.isDisposed(). */
    static boolean isDisposed(Object disposable) {
        return false;
    }
}
