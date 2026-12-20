package dev.jason.gboardpatches.extension.zhuyinbottomrow;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.TestHost;
import org.junit.*;
import java.lang.reflect.Method;
import java.nio.file.*;
import java.util.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import static org.junit.Assert.*;
public final class GboardZhuyinBottomRowWeightSettingsFeatureTest {
    @Test public void disabledToggleKeepsWeightEditorsAndDangerRowsInactive() throws Exception {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardZhuyinBottomRowWeightSettings.ensureDefaults(preferences);
        TestHost host = new TestHost(preferences);
        GboardPatchesSettingsContract.Screen screen = new GboardZhuyinBottomRowWeightSettingsFeature(host.getContext()).buildScreen(host);
        GboardPatchesSettingsContract.ToggleRow enabledRow = findToggleRow(screen.getRows(), "Enabled"); assertNotNull(enabledRow);
        assertFalse(enabledRow.isChecked()); assertTrue(enabledRow.isEnabled());
        assertEquals("settings-previews/zhuyinbottomrow/enabled.png", assetPath(enabledRow.getPreviewSpec().getMediaItems().get(0)));
        for (GboardPatchesSettingsContract.Row row : screen.getRows()) {
            if (row == enabledRow) { continue; }
            assertFalse("Expected disabled row: " + row.getTitle(), row.isEnabled());
        }
    }
    @Test public void traditionalChineseCopyMatchesValidatedMorpheWording() {
        Locale originalLocale = Locale.getDefault(); Locale.setDefault(Locale.forLanguageTag("zh-Hant-TW"));
        try {
            InMemoryPrefs preferences = new InMemoryPrefs(); GboardZhuyinBottomRowWeightSettings.ensureDefaults(preferences);
            TestHost host = new TestHost(preferences);
            GboardZhuyinBottomRowWeightSettingsFeature feature = new GboardZhuyinBottomRowWeightSettingsFeature(host.getContext());
            GboardPatchesSettingsContract.Screen screen = feature.buildScreen(host); assertEquals("注音底排按鍵大小", feature.getEntryTitle());
            assertEquals("調整注音鍵盤底排 7 個按鍵 slot 的權重。", feature.getEntrySummary());
            assertEquals(listOf("行為", "權重", "進階"), sectionTitles(screen.getSections()));
            GboardPatchesSettingsContract.ToggleRow enabledRow = findToggleRow(screen.getRows(), "啟用"); assertNotNull(enabledRow);
            assertEquals("啟用自訂權重覆寫", enabledRow.getSummary());
            GboardPatchesSettingsContract.DangerRow applyRecommendedRow = findDangerRow(screen.getRows(), "套用推薦值"); assertNotNull(applyRecommendedRow);
            assertEquals("推薦：把空白鍵改成 200、刪除鍵改成 200，其餘保持預設。", applyRecommendedRow.getSummary());
            assertEquals("要把空白鍵設成 200、刪除鍵設成 200，並把其他注音底排 slot 還原成預設值嗎？", applyRecommendedRow.getConfirmMessage());
            GboardPatchesSettingsContract.DangerRow resetRow = findDangerRow(screen.getRows(), "重設為預設值"); assertNotNull(resetRow);
            assertEquals("把 7 個底排 slot 權重還原成原廠配置。", resetRow.getSummary());
            GboardPatchesSettingsContract.SelectorRow switchToSymbolRow = findSelectorRow(screen.getRows(), "?123"); assertNotNull(switchToSymbolRow);
            assertEquals("範圍：1-500。官方預設：150", switchToSymbolRow.getSummary());
        } finally { Locale.setDefault(originalLocale); }
    }
    @Test public void previewAssetExistsInPatchResources() {
        assertTrue(Files.exists(Path.of("..", "..", "patches", "src", "main", "resources", "settings-previews", "zhuyinbottomrow", "enabled.png")));
    }
    private static String assetPath(GboardPatchesSettingsContract.PreviewMedia previewMedia) throws Exception {
        Method method = previewMedia.getClass().getMethod("getAssetPath"); Object value = method.invoke(previewMedia);
        return value == null ? null : value.toString();
    }
    private static List<String> sectionTitles(List<GboardPatchesSettingsContract.Section> sections) {
        List<String> titles = new ArrayList<String>();
        for (GboardPatchesSettingsContract.Section section : sections) { titles.add(section.getTitle()); }
        return titles;
    }
    private static List<String> listOf(String... values) {
        List<String> result = new ArrayList<String>(); Collections.addAll(result, values); return result;
    }
    private static GboardPatchesSettingsContract.ToggleRow findToggleRow(List<GboardPatchesSettingsContract.Row> rows, String title) {
        for (GboardPatchesSettingsContract.Row row : rows) {
            if (row instanceof GboardPatchesSettingsContract.ToggleRow toggleRow && title.contentEquals(toggleRow.getTitle())) { return toggleRow; }
        }
        return null;
    }
    private static GboardPatchesSettingsContract.DangerRow findDangerRow(List<GboardPatchesSettingsContract.Row> rows, String title) {
        for (GboardPatchesSettingsContract.Row row : rows) {
            if (row instanceof GboardPatchesSettingsContract.DangerRow dangerRow && title.contentEquals(dangerRow.getTitle())) { return dangerRow; }
        }
        return null;
    }
    private static GboardPatchesSettingsContract.SelectorRow findSelectorRow(List<GboardPatchesSettingsContract.Row> rows, String title) {
        for (GboardPatchesSettingsContract.Row row : rows) {
            if (row instanceof GboardPatchesSettingsContract.SelectorRow selectorRow && title.contentEquals(selectorRow.getTitle())) {
                return selectorRow;
            }
        }
        return null;
    }
}
