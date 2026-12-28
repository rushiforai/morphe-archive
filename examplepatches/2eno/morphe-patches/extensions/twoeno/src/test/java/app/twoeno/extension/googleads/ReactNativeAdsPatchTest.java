package app.twoeno.extension.googleads;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.facebook.react.bridge.WritableMap;
import io.invertase.googlemobileads.common.ReactNativeAdView;
import org.junit.jupiter.api.Test;

/**
 * Tests the no-fill responses of {@link ReactNativeAdsPatch}.
 * <p>
 * The patched classes only exist inside the app, so the tests use fakes that
 * declare the exact method signatures the patch looks up via reflection and
 * record the calls. If a signature in the app (or in the fakes) drifts, the
 * reflective lookup fails and these tests fail as well.
 */
class ReactNativeAdsPatchTest {
    @Test
    void blockBannerAdAnswersTheAdRequestWithNoFill() {
        FakeViewManager viewManager = new FakeViewManager();
        ReactNativeAdView adView = new ReactNativeAdView();

        ReactNativeAdsPatch.blockBannerAd(viewManager, adView);

        assertSame(adView, viewManager.adView);
        assertEquals("onAdFailedToLoad", viewManager.eventName);
        assertEquals("no-fill", viewManager.data.getString("code"));
        assertEquals("Ad blocked", viewManager.data.getString("message"));
    }

    @Test
    void blockFullScreenAdSendsAnErrorEventForTheGivenRequest() {
        FakeFullScreenModule module = new FakeFullScreenModule();

        ReactNativeAdsPatch.blockFullScreenAd(module, 42, "ca-app-pub-3940286539294399/1033173712");

        assertEquals("error", module.eventName);
        assertEquals(42, module.requestId);
        assertEquals("ca-app-pub-3940286539294399/1033173712", module.adUnitId);
        assertEquals("no-fill", module.data.getString("code"));
        assertEquals("Ad blocked", module.data.getString("message"));
        assertNull(module.options);
    }

    @Test
    void blockNativeAdRejectsThePromiseWithNoFill() {
        FakePromise promise = new FakePromise();

        ReactNativeAdsPatch.blockNativeAd(promise);

        assertEquals("no-fill", promise.code);
        assertEquals("Ad blocked", promise.message);
        assertEquals("no-fill", promise.data.getString("code"));
        assertEquals("Ad blocked", promise.data.getString("message"));
    }

    /**
     * Records the {@code sendEvent} call of the banner ad view manager.
     */
    private static final class FakeViewManager {
        private ReactNativeAdView adView;
        private String eventName;
        private WritableMap data;

        public void sendEvent(ReactNativeAdView adView, String eventName, WritableMap data) {
            this.adView = adView;
            this.eventName = eventName;
            this.data = data;
        }
    }

    /**
     * Records the {@code sendAdEvent} call of the full screen ad module.
     */
    private static final class FakeFullScreenModule {
        private String eventName;
        private int requestId;
        private String adUnitId;
        private WritableMap data;
        private WritableMap options;

        public void sendAdEvent(String eventName, int requestId, String adUnitId,
                WritableMap data, WritableMap options) {
            this.eventName = eventName;
            this.requestId = requestId;
            this.adUnitId = adUnitId;
            this.data = data;
            this.options = options;
        }
    }

    /**
     * Records the {@code reject} call of the React Native promise.
     */
    private static final class FakePromise {
        private String code;
        private String message;
        private WritableMap data;

        public void reject(String code, String message, WritableMap data) {
            this.code = code;
            this.message = message;
            this.data = data;
        }
    }
}
