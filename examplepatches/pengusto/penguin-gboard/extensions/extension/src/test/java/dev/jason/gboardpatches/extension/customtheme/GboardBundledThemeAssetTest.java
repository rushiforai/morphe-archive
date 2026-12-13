package dev.jason.gboardpatches.extension.customtheme;

import org.junit.Assert;
import org.junit.Test;

public final class GboardBundledThemeAssetTest {
    @Test
    public void bundledAssetMustStayInsideTheThemePackDirectory() {
        Assert.assertTrue(GboardCustomThemeCatalog.isBundledPackAsset(
                "gboard-custom-themes/packs/penguin-glass.zip"));
        Assert.assertFalse(GboardCustomThemeCatalog.isBundledPackAsset(
                "gboard-custom-themes/packs/../../outside.zip"));
        Assert.assertFalse(GboardCustomThemeCatalog.isBundledPackAsset(
                "gboard-custom-themes/other/penguin-glass.zip"));
        Assert.assertFalse(GboardCustomThemeCatalog.isBundledPackAsset(
                "gboard-custom-themes/packs/evil\\outside.zip"));
    }
}
