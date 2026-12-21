package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * The route decision, RN background player cleanup, and native StreamPreloader recovery with the switch on, off, and on error.
 */
public class NativePlayerTest {
    private static final Object REACT_NATIVE = "Route";

    static final class ChannelNameOnlyFallbackStreamModel {
    }

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(Features.DEFAULT_ON.clone());
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    @Test
    public void onEveryChannelGetsTheAndroidPlayersDecision() {
        assertNull(NativePlayer.route(REACT_NATIVE));
        assertTrue(NativePlayer.skipRnPreload());
    }

    @Test
    public void offTwitchsDecisionStands() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.PLAYBACK_NATIVE_PLAYER] = false;
        switches(values);
        assertSame(REACT_NATIVE, NativePlayer.route(REACT_NATIVE));
        assertFalse(NativePlayer.skipRnPreload());
    }

    @Test
    public void aFailureKeepsTwitchsDecisionAndStopsTheFeature() throws ReflectiveOperationException {
        assertTrue(Features.CORE_SELF_REPAIR < Features.PLAYBACK_NATIVE_PLAYER);
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.PLAYBACK_NATIVE_PLAYER));
        assertSame(REACT_NATIVE, NativePlayer.route(REACT_NATIVE));
        switches(Features.DEFAULT_ON.clone());
        assertTrue(Guard.failed(Features.PLAYBACK_NATIVE_PLAYER));
        assertSame(REACT_NATIVE, NativePlayer.route(REACT_NATIVE));
        assertFalse(NativePlayer.skipRnPreload());

        reset();
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.PLAYBACK_NATIVE_PLAYER));
        assertFalse(NativePlayer.skipRnPreload());
        switches(Features.DEFAULT_ON.clone());
        assertTrue(Guard.failed(Features.PLAYBACK_NATIVE_PLAYER));
    }

    @Test
    public void routingStopsRnFeedAndPreloadPlayersAndSanitizesStaleNativePreloads() throws ReflectiveOperationException {
        // Empty bridge stubs return safe defaults before patching.
        assertNull(NativePlayer.feedRegistry());
        NativePlayer.pauseFeedPlayer(null);
        assertNull(NativePlayer.preloadHolder());
        assertNull(NativePlayer.hostPreloadOwner());
        assertNull(NativePlayer.surfacePreloadOwner());
        NativePlayer.cancelPreload(null, null);
        assertNull(NativePlayer.subjectOfObserver(null));
        NativePlayer.subjectOnNext(null, null);
        assertNull(NativePlayer.currentSubjectValue(null));
        assertNull(NativePlayer.emptyPreloadState());
        assertNull(NativePlayer.loadedValueOf(null));
        assertNull(NativePlayer.streamCacheOf(null));
        assertNull(NativePlayer.tokenCacheOf(null));
        assertNull(NativePlayer.disposablesOfCache(null));
        assertNull(NativePlayer.preloaderOfPresenter(null));
        assertFalse(NativePlayer.isDisposed(null));

        Object feed = new Object();
        Object holder = new Object();
        Object hostOwner = "Host";
        Object surfaceOwner = "Surface";
        Object refusedDecision = "Refused";
        try (MockedStatic<NativePlayer> bridges = mockStatic(NativePlayer.class, CALLS_REAL_METHODS)) {
            bridges.when(NativePlayer::refused).thenReturn(refusedDecision);
            bridges.when(NativePlayer::feedRegistry).thenReturn(feed);
            bridges.when(NativePlayer::preloadHolder).thenReturn(holder);
            bridges.when(NativePlayer::hostPreloadOwner).thenReturn(hostOwner);
            bridges.when(NativePlayer::surfacePreloadOwner).thenReturn(surfaceOwner);
            assertSame(refusedDecision, NativePlayer.route(REACT_NATIVE));
            bridges.verify(() -> NativePlayer.pauseFeedPlayer(feed), times(1));
            bridges.verify(() -> NativePlayer.cancelPreload(holder, hostOwner), times(1));
            bridges.verify(() -> NativePlayer.cancelPreload(holder, surfaceOwner), times(1));

            // Null owners are skipped safely when holder is non-null.
            bridges.when(NativePlayer::hostPreloadOwner).thenReturn(null);
            bridges.when(NativePlayer::surfacePreloadOwner).thenReturn(null);
            assertSame(refusedDecision, NativePlayer.route(REACT_NATIVE));

            // emitPreloadState converts Loaded(ChannelNameOnlyFallbackStreamModel) -> Empty, while passing StreamModel & Loading through.
            Object subject = new Object();
            Object emptyState = "Empty";
            Object fallbackLoaded = "LoadedFallback";
            Object normalLoaded = "LoadedStream";
            Object loadingState = "Loading(resourceId=null)";
            bridges.when(NativePlayer::emptyPreloadState).thenReturn(emptyState);
            bridges.when(() -> NativePlayer.loadedValueOf(fallbackLoaded)).thenReturn(new ChannelNameOnlyFallbackStreamModel());
            bridges.when(() -> NativePlayer.loadedValueOf(normalLoaded)).thenReturn("RealStreamModel");
            bridges.when(() -> NativePlayer.loadedValueOf(loadingState)).thenThrow(new ClassCastException("not Loaded"));

            NativePlayer.emitPreloadState(subject, fallbackLoaded);
            bridges.verify(() -> NativePlayer.subjectOnNext(subject, emptyState), times(1));
            NativePlayer.emitPreloadState(subject, normalLoaded);
            bridges.verify(() -> NativePlayer.subjectOnNext(subject, normalLoaded), times(1));
            NativePlayer.emitPreloadState(subject, loadingState);
            bridges.verify(() -> NativePlayer.subjectOnNext(subject, loadingState), times(1));
            NativePlayer.emitPreloadState(subject, null);
            bridges.verify(() -> NativePlayer.subjectOnNext(subject, null), times(1));

            // If emptyPreloadState() bridge is null, fallbackLoaded is kept unchanged instead of emitting null.
            bridges.when(NativePlayer::emptyPreloadState).thenReturn(null);
            assertSame(fallbackLoaded, NativePlayer.sanitizePreloadState(fallbackLoaded));
            bridges.when(NativePlayer::emptyPreloadState).thenReturn(emptyState);

            // While feature is off, emitPreloadState passes fallbackLoaded untouched.
            boolean[] offValues = Features.DEFAULT_ON.clone();
            offValues[Features.PLAYBACK_NATIVE_PLAYER] = false;
            switches(offValues);
            NativePlayer.emitPreloadState(subject, fallbackLoaded);
            bridges.verify(() -> NativePlayer.subjectOnNext(subject, fallbackLoaded), times(1));
            switches(Features.DEFAULT_ON.clone());

            // Twitch's own exception inside subjectOnNext propagates once without tripping Guard; ViolaTV error trips Guard.
            IllegalStateException rxErr = new IllegalStateException("rx");
            bridges.when(() -> NativePlayer.subjectOnNext(subject, normalLoaded)).thenThrow(rxErr);
            try {
                NativePlayer.emitPreloadState(subject, normalLoaded);
                fail("must propagate Twitch's onNext error");
            } catch (IllegalStateException expected) {
                assertSame(rxErr, expected);
            }
            assertFalse(Guard.failed(Features.PLAYBACK_NATIVE_PLAYER));
            bridges.when(() -> NativePlayer.loadedValueOf(fallbackLoaded)).thenThrow(new RuntimeException("bad bridge"));
            bridges.when(() -> NativePlayer.subjectOnNext(any(), any())).thenAnswer(c -> null);
            NativePlayer.emitPreloadState(subject, fallbackLoaded);
            assertTrue("ViolaTV sanitize failure trips Guard and passes Twitch's original state to subjectOnNext",
                    Guard.failed(Features.PLAYBACK_NATIVE_PLAYER));
            bridges.verify(() -> NativePlayer.subjectOnNext(subject, fallbackLoaded), times(2));
            reset();

            // readStreamPreload & readTokenPreload evict orphaned Loading and Loaded(ChannelNameOnlyFallbackStreamModel),
            // while keeping active in-flight Loading and valid Loaded(StreamModel).
            Object preloader = new Object();
            Object presenter = new Object();
            Object streamCache = new Object();
            Object tokenCache = new Object();
            ConcurrentHashMap<String, Object> streamDisposables = new ConcurrentHashMap<>();
            ConcurrentHashMap<String, Object> tokenDisposables = new ConcurrentHashMap<>();
            bridges.when(() -> NativePlayer.streamCacheOf(preloader)).thenReturn(streamCache);
            bridges.when(() -> NativePlayer.tokenCacheOf(preloader)).thenReturn(tokenCache);
            bridges.when(() -> NativePlayer.preloaderOfPresenter(presenter)).thenReturn(preloader);
            bridges.when(() -> NativePlayer.disposablesOfCache(streamCache)).thenReturn((ConcurrentHashMap) streamDisposables);
            bridges.when(() -> NativePlayer.disposablesOfCache(tokenCache)).thenReturn((ConcurrentHashMap) tokenDisposables);

            Object obsFallback = new Object();
            Object subFallback = new Object();
            bridges.when(() -> NativePlayer.subjectOfObserver(obsFallback)).thenReturn(subFallback);
            bridges.when(() -> NativePlayer.currentSubjectValue(subFallback)).thenReturn(fallbackLoaded);
            bridges.when(() -> NativePlayer.loadedValueOf(fallbackLoaded)).thenReturn(new ChannelNameOnlyFallbackStreamModel());

            Object obsOrphan = new Object();
            Object subOrphan = new Object();
            bridges.when(() -> NativePlayer.subjectOfObserver(obsOrphan)).thenReturn(subOrphan);
            bridges.when(() -> NativePlayer.currentSubjectValue(subOrphan)).thenReturn(loadingState);

            Object obsActive = new Object();
            Object subActive = new Object();
            Object liveDisp = new Object();
            Object deadDisp = new Object();
            bridges.when(() -> NativePlayer.subjectOfObserver(obsActive)).thenReturn(subActive);
            bridges.when(() -> NativePlayer.currentSubjectValue(subActive)).thenReturn(loadingState);
            bridges.when(() -> NativePlayer.isDisposed(liveDisp)).thenReturn(false);
            bridges.when(() -> NativePlayer.isDisposed(deadDisp)).thenReturn(true);

            Object obsValid = new Object();
            Object subValid = new Object();
            bridges.when(() -> NativePlayer.subjectOfObserver(obsValid)).thenReturn(subValid);
            bridges.when(() -> NativePlayer.currentSubjectValue(subValid)).thenReturn(normalLoaded);

            Object obsEmptySub = new Object();
            bridges.when(() -> NativePlayer.subjectOfObserver(obsEmptySub)).thenReturn(null);
            Object obsNullVal = new Object();
            Object subNullVal = new Object();
            bridges.when(() -> NativePlayer.subjectOfObserver(obsNullVal)).thenReturn(subNullVal);
            bridges.when(() -> NativePlayer.currentSubjectValue(subNullVal)).thenReturn(null);

            ConcurrentHashMap<String, Object> observers = new ConcurrentHashMap<>();
            observers.put("ch_fallback", obsFallback);
            observers.put("ch_orphan", obsOrphan);
            observers.put("ch_dead", obsActive);
            observers.put("ch_live", obsActive);
            observers.put("ch_valid", obsValid);
            observers.put("ch_nosub", obsEmptySub);
            observers.put("ch_nullval", obsNullVal);
            streamDisposables.put("ch_dead", deadDisp);
            streamDisposables.put("ch_live", liveDisp);

            assertNull(NativePlayer.readStreamPreload(preloader, observers, "ch_missing"));
            assertNull("fallback stream model evicted", NativePlayer.readStreamPreload(preloader, observers, "ch_fallback"));
            assertFalse(observers.containsKey("ch_fallback"));
            assertNull("orphaned Loading without disposable evicted", NativePlayer.readStreamPreload(preloader, observers, "ch_orphan"));
            assertFalse(observers.containsKey("ch_orphan"));
            assertNull("disposed Loading evicted", NativePlayer.readStreamPreload(preloader, observers, "ch_dead"));
            assertFalse(observers.containsKey("ch_dead"));
            assertSame("in-flight Loading retained", obsActive, NativePlayer.readStreamPreload(preloader, observers, "ch_live"));
            assertSame("valid StreamModel retained", obsValid, NativePlayer.readStreamPreload(preloader, observers, "ch_valid"));
            assertSame(obsEmptySub, NativePlayer.readStreamPreload(preloader, observers, "ch_nosub"));
            assertSame(obsNullVal, NativePlayer.readStreamPreload(preloader, observers, "ch_nullval"));

            // Null cache or null disposables map treats Loading as orphaned.
            assertTrue(NativePlayer.isStaleObserver(obsOrphan, null, "x"));
            Object nullMapCache = new Object();
            bridges.when(() -> NativePlayer.disposablesOfCache(nullMapCache)).thenReturn(null);
            assertTrue(NativePlayer.isStaleObserver(obsOrphan, nullMapCache, "x"));

            // readTokenPreload evicts orphaned Loading and retains active Loading; handles null preloader & switch off.
            ConcurrentHashMap<String, Object> tokenObservers = new ConcurrentHashMap<>();
            tokenObservers.put("tok_orphan", obsOrphan);
            tokenObservers.put("tok_live", obsActive);
            tokenDisposables.put("tok_live", liveDisp);
            assertNull(NativePlayer.readTokenPreload(presenter, tokenObservers, "tok_missing"));
            assertNull(NativePlayer.readTokenPreload(presenter, tokenObservers, "tok_orphan"));
            assertSame(obsActive, NativePlayer.readTokenPreload(presenter, tokenObservers, "tok_live"));
            bridges.when(() -> NativePlayer.preloaderOfPresenter(presenter)).thenReturn(null);
            assertSame(obsActive, NativePlayer.readTokenPreload(presenter, tokenObservers, "tok_live"));
            bridges.when(() -> NativePlayer.preloaderOfPresenter(presenter)).thenReturn(preloader);

            switches(offValues);
            tokenObservers.put("tok_off", obsOrphan);
            observers.put("ch_off", obsOrphan);
            assertSame(obsOrphan, NativePlayer.readStreamPreload(preloader, observers, "ch_off"));
            assertSame(obsOrphan, NativePlayer.readTokenPreload(presenter, tokenObservers, "tok_off"));
            switches(Features.DEFAULT_ON.clone());

            // Null key handling & pre-read vs post-read error handling (S10 contract).
            ConcurrentHashMap<?, ?> mockMap = mock(ConcurrentHashMap.class);
            when(mockMap.get(null)).thenReturn(obsOrphan);
            assertSame(obsOrphan, NativePlayer.readStreamPreload(preloader, mockMap, null));
            assertSame(obsOrphan, NativePlayer.readTokenPreload(presenter, mockMap, null));

            NullPointerException mapNpe = new NullPointerException("null key");
            when(mockMap.get("throw")).thenThrow(mapNpe);
            try {
                NativePlayer.readStreamPreload(preloader, mockMap, "throw");
                fail("must rethrow map.get failure");
            } catch (NullPointerException expected) {
                assertSame(mapNpe, expected);
            }
            try {
                NativePlayer.readTokenPreload(presenter, mockMap, "throw");
                fail("must rethrow map.get failure");
            } catch (NullPointerException expected) {
                assertSame(mapNpe, expected);
            }
            assertFalse(Guard.failed(Features.PLAYBACK_NATIVE_PLAYER));

            // Post-read error trips Guard and returns the observer already read from the map.
            bridges.when(() -> NativePlayer.streamCacheOf(preloader)).thenThrow(new IllegalStateException("broken cache"));
            observers.put("ch_err", obsOrphan);
            assertSame(obsOrphan, NativePlayer.readStreamPreload(preloader, observers, "ch_err"));
            assertTrue(Guard.failed(Features.PLAYBACK_NATIVE_PLAYER));

            reset();
            bridges.when(() -> NativePlayer.preloaderOfPresenter(presenter)).thenThrow(new IllegalStateException("broken presenter"));
            tokenObservers.put("tok_err", obsOrphan);
            assertSame(obsOrphan, NativePlayer.readTokenPreload(presenter, tokenObservers, "tok_err"));
            assertTrue(Guard.failed(Features.PLAYBACK_NATIVE_PLAYER));
        }
    }
}
