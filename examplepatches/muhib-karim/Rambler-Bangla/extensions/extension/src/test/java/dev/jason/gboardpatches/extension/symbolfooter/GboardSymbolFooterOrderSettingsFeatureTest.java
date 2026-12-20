package dev.jason.gboardpatches.extension.symbolfooter;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.TestHost;
import org.junit.*;
import java.util.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import static org.junit.Assert.*;
public final class GboardSymbolFooterOrderSettingsFeatureTest {
    @Test public void screenUsesStableTraditionalChineseMorpheCopy() {
        Locale originalLocale = Locale.getDefault(); Locale.setDefault(Locale.forLanguageTag("zh-Hant-TW"));
        try {
            InMemoryPrefs preferences = new InMemoryPrefs(); GboardSymbolFooterOrderSettings.ensureDefaults(preferences);
            TestHost host = new TestHost(preferences); GboardSymbolFooterOrderSettingsFeature feature = new GboardSymbolFooterOrderSettingsFeature(null);
            assertEquals("表情符號、貼圖與 GIF 分頁順序", feature.getEntryTitle()); assertEquals("重新排序 Gboard「表情符號、貼圖與 GIF」面板底部的分頁。", feature.getEntrySummary());
            GboardPatchesSettingsContract.Screen screen = feature.buildScreen(host);
            assertEquals(Arrays.asList("目前設定", "行為", "進階"), sectionTitles(screen.getSections()));
            assertEquals("DetailRow", screen.getSections().get(0).getItems().get(0).getClass().getSimpleName());
            assertEquals("CommandRow", screen.getSections().get(1).getItems().get(0).getClass().getSimpleName());
            assertEquals("DangerRow", screen.getSections().get(2).getItems().get(0).getClass().getSimpleName());
            assertEquals("目前順序", screen.getSections().get(0).getItems().get(0).getTitle().toString());
            assertTrue(screen.getSections().get(0).getItems().get(0).getSummary().contains("貼圖"));
        } finally { Locale.setDefault(originalLocale); }
    }
    private static List<String> sectionTitles(List<GboardPatchesSettingsContract.Section> sections) {
        List<String> titles = new ArrayList<String>();
        for (GboardPatchesSettingsContract.Section section : sections) { titles.add(section.getTitle()); }
        return titles;
    }
}
