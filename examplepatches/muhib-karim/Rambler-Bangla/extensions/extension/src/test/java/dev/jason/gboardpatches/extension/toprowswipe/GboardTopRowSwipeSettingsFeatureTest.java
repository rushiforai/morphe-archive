package dev.jason.gboardpatches.extension.toprowswipe;
import org.junit.*;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.util.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import static org.junit.Assert.*;
public final class GboardTopRowSwipeSettingsFeatureTest {
    @Test public void entryUsesSnippetsAndScriptsTraditionalChineseCopy() {
        Locale originalLocale = Locale.getDefault(); Locale.setDefault(Locale.forLanguageTag("zh-Hant-TW"));
        try {
            GboardTopRowSwipeSettingsFeature feature = new GboardTopRowSwipeSettingsFeature(null); assertEquals("常用片段與腳本", feature.getEntryTitle());
        } finally { Locale.setDefault(originalLocale); }
    }
    @Test public void dialogStringsUseStableTraditionalChineseCopy() {
        Locale originalLocale = Locale.getDefault(); Locale.setDefault(Locale.forLanguageTag("zh-Hant-TW"));
        try {
            GboardTopRowSwipeStrings strings = GboardTopRowSwipeStrings.from(null); assertEquals("行為", strings.sectionBehavior);
            assertEquals("使用 JavaScript", strings.editorUseJavaScriptLabel); assertEquals("Timeout（ms）", strings.editorTimeoutLabel);
            assertEquals("已解鎖", strings.editorUnlockedState); assertEquals("重設", strings.resetButton);
        } finally { Locale.setDefault(originalLocale); }
    }
    @Test public void toolbarPanelPreviewImageIsPackagedAndReferenced() throws Exception {
        String previewPath = "settings-previews/keyboard/gboard_top_row_toolbar_panel_preview.png";
        assertTrue(Files.exists(java.nio.file.Path.of("..", "..", "patches", "src", "main", "resources", previewPath)));
        assertFalse(Files.exists(java.nio.file.Path.of("..", "..", "patches", "src", "main", "resources", "settings-previews", "keyboard", "gboard_top_row_swipe_enabled_preview.mp4")));
        String slotRows = new String(Files.readAllBytes(java.nio.file.Path.of("src/main/java/dev/jason/gboardpatches/extension/toprowswipe/" + "GboardTopRowSwipeSlotRows.java")), java.nio.charset.StandardCharsets.UTF_8);
        assertTrue(slotRows.contains("\"" + previewPath + "\""));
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
}
