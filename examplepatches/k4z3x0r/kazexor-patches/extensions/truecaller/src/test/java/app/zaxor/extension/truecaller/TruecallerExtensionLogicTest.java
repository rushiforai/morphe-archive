// extensions/truecaller/src/test/java/app/zaxor/extension/truecaller/TruecallerExtensionLogicTest.java
package app.zaxor.extension.truecaller;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class TruecallerExtensionLogicTest {

    @Before
    public void setUp() { TruecallerCore.clearForTests(); }

    @After
    public void tearDown() { TruecallerCore.clearForTests(); }

    @Test
    public void featureToggleResolverEnforcesAdsTelemetryAndNags() {
        TruecallerCore.markApplied(TruecallerCore.Feature.DISABLE_ADS.featureId);
        TruecallerCore.markApplied(TruecallerCore.Feature.DISABLE_TELEMETRY.featureId);
        TruecallerCore.markApplied(TruecallerCore.Feature.DISABLE_NAGS.featureId);

        assertEquals(0, TruecallerCore.resolveFeatureToggle("featureInterstitialAd"));
        assertEquals(1, TruecallerCore.resolveFeatureToggle("featureAdsOptimisationOnListView"));
        assertEquals(0, TruecallerCore.resolveFeatureToggle("featureAppsInstalledHeartbeat"));
        assertEquals(0, TruecallerCore.resolveFeatureToggle("featureRatingsAndReviewsSurveys"));
        assertEquals(-1, TruecallerCore.resolveFeatureToggle("unrelated_flag"));
    }
}
