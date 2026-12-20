package dev.jason.gboardpatches.extension.zhuyinbottomrow;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardZhuyinBottomRowWeightRuntimeTest {
    @Test public void classifierAcceptsZhuyinPressTextWhenSlideActionExists() {
        assertTrue(GboardZhuyinBottomRowWeightRuntimeSupport.isZhuyinMetadata("A", "ㄅ", new String[0], true, false));
    }
    @Test public void classifierAcceptsSingleZhuyinLongPressTokenWhenSlideActionExists() {
        assertTrue(GboardZhuyinBottomRowWeightRuntimeSupport.isZhuyinMetadata("A", "a", new String[] {
            "ㄦ"
        }, false, true));
    }
    @Test public void classifierRejectsZhuyinMetadataWithoutSlideActions() {
        assertFalse(GboardZhuyinBottomRowWeightRuntimeSupport.isZhuyinMetadata("ㄅ", "ㄅ", new String[] {
            "ㄦ"
        }, false, false));
    }
    @Test public void classifierRejectsEnglishMetadataWithSlideAction() {
        assertFalse(GboardZhuyinBottomRowWeightRuntimeSupport.isZhuyinMetadata("q", "q", new String[] {
            "Q"
        }, true, false));
    }
    @Test public void normalFooterGuardRequiresDeleteSlotShapeAndZhuyinLabels() {
        assertTrue(GboardZhuyinBottomRowWeightRuntime.isNormalZhuyinFooter(new String[] {
            "key_pos_switch_to_symbol", "A02", "key_pos_switch_to_next_language", "key_pos_space", "A06", "key_pos_del", "key_pos_ime_action"
        }, "，", "注音", "ㄦ"));
        assertFalse(GboardZhuyinBottomRowWeightRuntime.isNormalZhuyinFooter(new String[] {
            "key_pos_switch_to_symbol", "A02", "key_pos_switch_to_next_language", "key_pos_space", "A06", "A08", "key_pos_ime_action"
        }, "，", "注音", "ㄦ"));
    }
    @Test public void settingsSnapshotReadsRecommendedDeleteAliasFromA08Key() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardZhuyinBottomRowWeightSettings.ensureDefaults(preferences);
        GboardZhuyinBottomRowWeightSettings.writeRecommendedWeights(preferences);
        GboardZhuyinBottomRowWeightRuntime.SettingsSnapshot snapshot = GboardZhuyinBottomRowWeightRuntime.settingsSnapshotFromPreferences(preferences, 123L);
        assertEquals(123L, snapshot.loadedAtElapsedMs); assertFalse(snapshot.enabled);
        assertEquals(GboardZhuyinBottomRowWeightSettings.RECOMMENDED_WEIGHT_SPACE, snapshot.spaceWeight);
        assertEquals(GboardZhuyinBottomRowWeightSettings.RECOMMENDED_WEIGHT_A08, snapshot.a08Weight);
    }
}
