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
    public void firstRunAndManualLaunchUseTheFullGuideEvenAfterAnUpdate() {
        TutorialFlow first = new TutorialFlow(true, true, null);
        TutorialFlow manual = new TutorialFlow(false, false, null);
        assertEquals(TutorialFlow.Step.WELCOME, first.getCurrentStep());
        assertEquals(5, first.getTotalSteps());
        assertEquals(TutorialFlow.Step.WELCOME, manual.getCurrentStep());
        assertEquals(5, manual.getTotalSteps());
        manual.restore("UPDATES");
        assertEquals(TutorialFlow.Step.WELCOME, manual.getCurrentStep());
    }

    @Test
    public void updateHasOnlyOnePageAndRestoresWithoutEnteringTheGuide() {
        TutorialFlow flow = new TutorialFlow(true, false, null);
        assertEquals(TutorialFlow.Step.UPDATES, flow.getCurrentStep());
        assertEquals(1, flow.getTotalSteps());
        assertFalse(flow.next());
        assertFalse(flow.previous());
        assertEquals(TutorialFlow.Step.UPDATES, new TutorialFlow(true, false, flow.serialize()).getCurrentStep());
        assertEquals(TutorialFlow.Step.READY, new TutorialFlow(true, false, "READY").getCurrentStep());
    }

    @Test
    public void updateListsOnlyChangesAfterTheLastSeenVersion() {
        List<String> installed = Arrays.asList(LinimalFeature.AMOLED_THEME.getFeatureId(),
                LinimalFeature.KEEP_UNSENT_MESSAGES.getFeatureId());
        UpdateNotes latest = UpdateNotes.since("0.18.0");
        assertEquals(3, latest.items.size());
        assertEquals("送信取消時の案内を非表示", latest.items.get(0).title);
        assertTrue(latest.items.get(0).description.contains("取消履歴"));
        assertEquals("フォントのプレビュー", latest.items.get(1).title);
        assertTrue(latest.items.get(1).description.contains("取り込んだフォント"));
        assertEquals("アプリアイコンの維持", latest.items.get(2).title);
        assertTrue(latest.items.get(2).description.contains("カスタムフォント"));
        List<String> entryOnly = Collections.singletonList(LinimalFeature.FONT_SETTINGS_ENTRY.getFeatureId());
        assertEquals(1, latest.newFeatures(entryOnly).size());
        assertEquals(LinimalFeature.FONT_SETTINGS_ENTRY, latest.newFeatures(entryOnly).get(0).getFeature());
        List<String> promotionOnly = Collections.singletonList(LinimalFeature.FONT_PREMIUM_PROMOTION.getFeatureId());
        assertEquals(1, latest.newFeatures(promotionOnly).size());
        assertEquals(LinimalFeature.FONT_PREMIUM_PROMOTION, latest.newFeatures(promotionOnly).get(0).getFeature());
        assertTrue(latest.newFeatures(installed).isEmpty());
        // 検証版で旧ガイドや案内だけを閉じても、公開版と同じ変更内容を確認できます。
        for (String previous : Arrays.asList("0.18.0-unsend.1", "0.18.0-dev", "0.17.01-dev", "0.19.0")) {
            UpdateNotes notes = UpdateNotes.since(previous);
            assertEquals(previous, latest.items, notes.items);
            assertTrue(previous, notes.newFeatures(installed).isEmpty());
            assertEquals(previous, 1, notes.newFeatures(entryOnly).size());
            assertEquals(previous, 1, notes.newFeatures(promotionOnly).size());
        }
        UpdateNotes skipped = UpdateNotes.since("0.17.0");
        assertEquals(5, skipped.items.size());
        assertEquals(latest.items, skipped.items.subList(0, latest.items.size()));
        assertEquals("トーク内のカメラ", skipped.items.get(3).title);
        assertTrue(skipped.items.get(3).description.contains("AMOLED"));
        assertEquals("更新時のご案内", skipped.items.get(4).title);
        assertTrue(skipped.newFeatures(installed).isEmpty());
        for (String previous : Arrays.asList("0.17.0-camera.1", "0.17.0-camera.2", "0.17.0-dev")) {
            assertEquals(previous, skipped.items, UpdateNotes.since(previous).items);
        }

        // チュートリアル導入前の既存ユーザー。設定済みの別機能や未適用の機能は並べません。
        UpdateNotes legacy = UpdateNotes.since(null);
        assertEquals(5, legacy.items.size());
        assertEquals(1, legacy.newFeatures(installed).size());
        assertEquals(1, UpdateNotes.since("0.16.0").newFeatures(installed).size());
        assertEquals(LinimalFeature.KEEP_UNSENT_MESSAGES, legacy.newFeatures(installed).get(0).getFeature());
        assertTrue(legacy.newFeatures(Collections.singletonList(LinimalFeature.AMOLED_THEME.getFeatureId())).isEmpty());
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
