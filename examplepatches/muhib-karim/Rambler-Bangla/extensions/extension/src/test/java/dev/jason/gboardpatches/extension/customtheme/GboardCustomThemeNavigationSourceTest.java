package dev.jason.gboardpatches.extension.customtheme;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.readMainSource;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardCustomThemeNavigationSourceTest {
    @Test public void settingsPageOwnsToggleAndRoutesToGalleryChild() throws Exception {
        String source = readMainSource("customtheme/" + "GboardCustomThemeSettingsFeature.java");
        assertContainsAll(source, "getNavigationChildren()", "new GboardPatchesSettingsContract.ToggleRow(");
        assertContainsAll(source, "new GboardPatchesSettingsContract.NavigationRow(", "GboardPatchesSettingsContract.openFeature(");
        assertContainsAll(source, "host, galleryFeature"); assertFalse(source.contains("CustomViewRow"));
    }
    @Test public void galleryIncludesPackOverviewAndSelectiveCacheDeletion() throws Exception {
        String source = readMainSource("customtheme/" + "GboardCustomThemeGalleryView.java");
        assertContainsAll(source, "buildPackPickerButton", "showPackChooser()", "showDeletePacksDialog()", "setMultiChoiceItems", "deletePackCache(");
    }
    @Test public void galleryViewLifecycleStaysBehindMainThreadCustomViewFactory() throws Exception {
        String feature = readMainSource("customtheme/" + "GboardCustomThemeGalleryFeature.java");
        String buildScreen = methodBody(feature, "public GboardPatchesSettingsContract.Screen buildScreen(", "    @Override\n    public void onHidden(");
        String createGallery = methodBody(feature, "private View createGalleryView(", "    private void showDeletePacksDialog()");
        assertContainsAll(buildScreen, "this::createGalleryView", "this::showDeletePacksDialog");
        assertContainsNone(buildScreen, "new GboardCustomThemeGalleryView", "closeGallery();");
        assertContainsAll(createGallery, "closeGallery();", "new GboardCustomThemeGalleryView(host)");
        assertContainsAll(feature, "activeGallery = null;", "gallery.close();");
    }
    @Test public void galleryAddsDeleteBeforeSharedRestartAndRestartsOnlyAfterCommit() throws Exception {
        String feature = readMainSource("customtheme/" + "GboardCustomThemeGalleryFeature.java");
        String gallery = readMainSource("customtheme/" + "GboardCustomThemeGalleryView.java");
        int install = gallery.indexOf("GboardCustomThemeInstaller.install"); int restart = gallery.indexOf("requestTargetRestart(host)");
        assertContainsAll(feature, "ToolbarIcon.DELETE", "SectionStyle.FULL_BLEED", "showDeletePacksDialog"); assertTrue(install >= 0);
        assertTrue(restart > install);
    }
    @Test public void galleryDownloadsPersistentPreviewsAndRefreshesInPlace() throws Exception {
        String gallery = readMainSource("customtheme/" + "GboardCustomThemeGalleryView.java");
        String repository = readMainSource("customtheme/" + "GboardCustomThemePreviewRepository.java");
        assertContainsAll(gallery, "startPreviewDownload()", "GboardCustomThemePreviewRepository.ensureInstalled", "rebuildGrid();");
        assertContainsAll(repository, "context.getFilesDir()", "SHA-256 mismatch"); assertFalse(gallery.contains("context.getAssets().open(assetPath)"));
    }
    @Test public void selectedPackAlwaysScrollsNextToPackPicker() throws Exception {
        String gallery = readMainSource("customtheme/" + "GboardCustomThemeGalleryView.java");
        String rebuildTabs = methodBody(gallery, "private void rebuildTabs()", "private void selectPack(");
        String selectPack = methodBody(gallery, "private void selectPack(", "private void showPackChooser() ");
        assertTrue(gallery.contains("private final HorizontalScrollView tabScroller;"));
        assertTrue(rebuildTabs.contains("tabScroller.post(this::scrollSelectedTabIntoView);"));
        assertContainsAll(gallery, "private void scrollSelectedTabIntoView()", "Math.min(target, maximum)");
        assertContainsAll(selectPack, "if (pack == selectedPack)", "tabScroller.post(this::scrollSelectedTabIntoView);");
    }
    @Test public void packStatusUsesContinuousMarqueeWhenTextOverflows() throws Exception {
        String gallery = readMainSource("customtheme/" + "GboardCustomThemeGalleryView.java");
        assertContainsAll(gallery, "status.setEllipsize(TextUtils.TruncateAt.MARQUEE);", "status.setMarqueeRepeatLimit(-1);");
        assertContainsAll(gallery, "status.setHorizontallyScrolling(true);", "status.setSelected(true);");
    }
    @Test public void galleryCallbacksHaveFeatureOwnedFailSafeBoundaries() throws Exception {
        String gallery = readMainSource("customtheme/" + "GboardCustomThemeGalleryView.java");
        assertContainsAll(gallery, "private void invokeSafely(Runnable callback)");
        assertContainsAll(gallery, "button.setOnClickListener(view -> invokeSafely(this::showPackChooser));");
        assertContainsAll(gallery, "tab.setOnClickListener(view -> invokeSafely(() -> selectPack(pack)));");
        assertContainsAll(gallery, "card.setOnClickListener(view -> invokeSafely(() -> apply(theme)));");
        assertContainsAll(gallery, "postSafely(() -> updatePreviewDownloadProgress");
    }
    @Test public void committedApplyRequestsRestartBeforeClosedViewGuard() throws Exception {
        String gallery = readMainSource("customtheme/" + "GboardCustomThemeGalleryView.java");
        int success = gallery.indexOf("// Restart after a committed install");
        int restart = gallery.indexOf("requestTargetRestart(host)", success); int closed = gallery.indexOf("if (closed) return;", restart);
        assertTrue(success >= 0); assertTrue(restart > success); assertTrue(closed > restart);
        assertFalse(gallery.contains("main.removeCallbacksAndMessages(null)"));
    }
    @Test public void closingGalleryDetachesCardsWithoutRecyclingDisplayedBitmaps() throws Exception {
        String gallery = readMainSource("customtheme/" + "GboardCustomThemeGalleryView.java");
        String close = methodBody(gallery, "void close()", "private void load()");
        String release = methodBody(gallery, "private void releasePreviews()", "private static String formatBytes(");
        assertTrue(close.contains("grid.removeAllViews();")); assertTrue(close.indexOf("grid.removeAllViews();") < close.indexOf("releasePreviews();"));
        assertFalse(release.contains(".recycle()"));
    }
    private static String methodBody(String source, String startMarker, String endMarker) {
        int start = source.indexOf(startMarker); int end = source.indexOf(endMarker, start + startMarker.length());
        assertTrue("Missing method start: " + startMarker, start >= 0); assertTrue("Missing method end: " + endMarker, end > start);
        return source.substring(start, end);
    }
}
