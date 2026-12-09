// extensions/twitter/src/test/java/app/zaxor/extension/twitter/TwitterExtensionLogicTest.java
package app.zaxor.extension.twitter;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class TwitterExtensionLogicTest {

    @Before
    public void setUp() { TwitterCore.clearForTests(); }

    @After
    public void tearDown() { TwitterCore.clearForTests(); }

    @Test
    public void featureSwitchOverridesAndLinkCleaner() {
        TwitterCore.markApplied(TwitterCore.Feature.REMOVE_ADS.featureId);
        TwitterCore.markApplied(TwitterCore.Feature.CLEAR_TRACKING_PARAMS.featureId);
        TwitterCore.markApplied(TwitterCore.Feature.DISABLE_TELEMETRY.featureId);

        assertFalse(TwitterCore.overrideFeatureSwitch("ssp_ads_dsp_client_context_enabled", true));
        assertFalse(TwitterCore.overrideFeatureSwitch("feature_switches_configs_crashlytics_enabled", true));
        assertTrue(TwitterCore.overrideFeatureSwitch("unrelated_feature", true));

        assertEquals("https://x.com/user/status/12345",
                TwitterCore.transformShareUrl("https://x.com/user/status/12345?s=20&t=abc123&utm_source=share"));
    }
}
