package dev.utaa.linimal.extension.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import dev.utaa.linimal.extension.config.LinimalFeature;

public final class TutorialFlowTest {
    @Test
    public void stepsAdvanceAndRewindWithinBounds() {
        TutorialFlow flow = new TutorialFlow();

        assertEquals(TutorialFlow.Step.WELCOME, flow.getCurrentStep());
        assertEquals(0, flow.getCurrentIndex());
        assertEquals(5, flow.getTotalSteps());
        assertTrue(flow.isFirst());
        assertFalse(flow.isLast());
        assertFalse(flow.previous());

        assertTrue(flow.next());
        assertEquals(TutorialFlow.Step.QUICK_SETUP, flow.getCurrentStep());
        assertTrue(flow.next());
        assertEquals(TutorialFlow.Step.TIPS, flow.getCurrentStep());
        assertTrue(flow.next());
        assertEquals(TutorialFlow.Step.GITHUB_STAR, flow.getCurrentStep());
        assertFalse(flow.isLast());
        assertTrue(flow.next());
        assertEquals(TutorialFlow.Step.READY, flow.getCurrentStep());
        assertTrue(flow.isLast());
        assertFalse(flow.next());

        assertTrue(flow.previous());
        assertEquals(TutorialFlow.Step.GITHUB_STAR, flow.getCurrentStep());
    }

    @Test
    public void serializeAndRestoreRoundTripsAndFallsBackToWelcome() {
        TutorialFlow flow = new TutorialFlow();
        flow.next();
        flow.next();
        String saved = flow.serialize();

        TutorialFlow restored = new TutorialFlow();
        restored.restore(saved);
        assertEquals(TutorialFlow.Step.TIPS, restored.getCurrentStep());

        restored.restore("UNKNOWN_STEP");
        assertEquals(TutorialFlow.Step.WELCOME, restored.getCurrentStep());

        restored.restore(null);
        assertEquals(TutorialFlow.Step.WELCOME, restored.getCurrentStep());
    }

    @Test
    public void quickSetupEntriesIncludeOnlyInstalledFeaturesInCatalogOrder() {
        List<String> installed = Arrays.asList(
                LinimalFeature.EXTERNAL_BROWSER.getFeatureId(),
                LinimalFeature.AMOLED_THEME.getFeatureId(),
                LinimalFeature.READ_WITHOUT_RECEIPT.getFeatureId(),
                LinimalFeature.SMART_CHANNEL_ADS.getFeatureId());

        List<FeatureCatalog.Entry> entries = TutorialFlow.quickSetupEntries(installed);

        assertEquals(3, entries.size());
        assertEquals(LinimalFeature.READ_WITHOUT_RECEIPT, entries.get(0).getFeature());
        assertEquals(LinimalFeature.AMOLED_THEME, entries.get(1).getFeature());
        assertEquals(LinimalFeature.EXTERNAL_BROWSER, entries.get(2).getFeature());
        assertTrue(TutorialFlow.quickSetupEntries(Collections.emptyList()).isEmpty());
        assertTrue(TutorialFlow.quickSetupEntries(null).isEmpty());
    }
}
