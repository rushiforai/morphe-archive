package dev.jason.gboardpatches.extension.zhuyinbottomrow;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardZhuyinBottomRowWeightSettingsTest {
    @Test public void ensureDefaultsSeedsSevenSlotWeightsAndDisabledToggle() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardZhuyinBottomRowWeightSettings.ensureDefaults(preferences);
        assertFalse(GboardZhuyinBottomRowWeightSettings.readEnabled(preferences));
        assertEquals(GboardZhuyinBottomRowWeightSettings.DEFAULT_WEIGHT_SWITCH_TO_SYMBOL, GboardZhuyinBottomRowWeightSettings.readWeightSwitchToSymbol(preferences));
        assertEquals(GboardZhuyinBottomRowWeightSettings.DEFAULT_WEIGHT_A02, GboardZhuyinBottomRowWeightSettings.readWeightA02(preferences));
        assertEquals(GboardZhuyinBottomRowWeightSettings.DEFAULT_WEIGHT_SWITCH_TO_NEXT_LANGUAGE, GboardZhuyinBottomRowWeightSettings.readWeightSwitchToNextLanguage(preferences));
        assertEquals(GboardZhuyinBottomRowWeightSettings.DEFAULT_WEIGHT_SPACE, GboardZhuyinBottomRowWeightSettings.readWeightSpace(preferences));
        assertEquals(GboardZhuyinBottomRowWeightSettings.DEFAULT_WEIGHT_A06, GboardZhuyinBottomRowWeightSettings.readWeightA06(preferences));
        assertEquals(GboardZhuyinBottomRowWeightSettings.DEFAULT_WEIGHT_A08, GboardZhuyinBottomRowWeightSettings.readWeightA08(preferences));
        assertEquals(GboardZhuyinBottomRowWeightSettings.DEFAULT_WEIGHT_IME_ACTION, GboardZhuyinBottomRowWeightSettings.readWeightImeAction(preferences));
    }
    @Test public void recommendedWeightsOnlyShrinkSpaceAndDeleteAliasSlot() {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardZhuyinBottomRowWeightSettings.ensureDefaults(preferences);
        assertTrue(GboardZhuyinBottomRowWeightSettings.writeRecommendedWeights(preferences));
        assertEquals(GboardZhuyinBottomRowWeightSettings.DEFAULT_WEIGHT_SWITCH_TO_SYMBOL, GboardZhuyinBottomRowWeightSettings.readWeightSwitchToSymbol(preferences));
        assertEquals(GboardZhuyinBottomRowWeightSettings.DEFAULT_WEIGHT_A02, GboardZhuyinBottomRowWeightSettings.readWeightA02(preferences));
        assertEquals(GboardZhuyinBottomRowWeightSettings.DEFAULT_WEIGHT_SWITCH_TO_NEXT_LANGUAGE, GboardZhuyinBottomRowWeightSettings.readWeightSwitchToNextLanguage(preferences));
        assertEquals(GboardZhuyinBottomRowWeightSettings.RECOMMENDED_WEIGHT_SPACE, GboardZhuyinBottomRowWeightSettings.readWeightSpace(preferences));
        assertEquals(GboardZhuyinBottomRowWeightSettings.DEFAULT_WEIGHT_A06, GboardZhuyinBottomRowWeightSettings.readWeightA06(preferences));
        assertEquals(GboardZhuyinBottomRowWeightSettings.RECOMMENDED_WEIGHT_A08, GboardZhuyinBottomRowWeightSettings.readWeightA08(preferences));
        assertEquals(GboardZhuyinBottomRowWeightSettings.DEFAULT_WEIGHT_IME_ACTION, GboardZhuyinBottomRowWeightSettings.readWeightImeAction(preferences));
    }
    @Test public void sanitizeWeightClampsToSupportedRange() {
        assertEquals(GboardZhuyinBottomRowWeightSettings.MIN_WEIGHT, GboardZhuyinBottomRowWeightSettings.sanitizeWeight(0));
        assertEquals(200, GboardZhuyinBottomRowWeightSettings.sanitizeWeight(200));
        assertEquals(GboardZhuyinBottomRowWeightSettings.MAX_WEIGHT, GboardZhuyinBottomRowWeightSettings.sanitizeWeight(999));
    }
}
