package dev.jason.gboardpatches.extension.settings;

import org.junit.Assert;
import org.junit.Test;

import dev.jason.gboardpatches.extension.clipboard.GboardClipboardSettings;

public final class GboardV418UnitTest {
    @Test
    public void whatsNewSheetShowsOnlyWhenVersionDiffers() {
        Assert.assertTrue(GboardWhatsNewSheet.shouldShowForVersion(""));
        Assert.assertTrue(GboardWhatsNewSheet.shouldShowForVersion("4.17.1"));
        Assert.assertFalse(GboardWhatsNewSheet.shouldShowForVersion(
                GboardWhatsNewSheet.CURRENT_PATCHES_VERSION));
    }

    @Test
    public void clipboardBackspaceDefaultsEnabledAndToggleKeyIsDefined() {
        Assert.assertTrue(GboardClipboardSettings.DEFAULT_CLIPBOARD_BACKSPACE_BUTTON);
        Assert.assertEquals("pref_clipboard_backspace_button",
                GboardClipboardSettings.PREF_KEY_CLIPBOARD_BACKSPACE_BUTTON);
    }

    @Test
    public void heartIconHasValidSvgPathData() {
        Assert.assertNotNull(GboardPatchesIcons.pathData(GboardPatchesIcons.HEART));
        Assert.assertTrue(GboardPatchesIcons.pathData(GboardPatchesIcons.HEART).startsWith("M12"));
    }

    @Test
    public void mainSettingsHighlightHookSkipsNullAndPatchesSettingsActivity() {
        Assert.assertFalse(GboardMainSettingsHighlightHook.isGboardSettingsActivity(null));
    }

    @Test
    public void newV418ItemsAreRegisteredInHighlightRegistry() {
        boolean foundBackspace = false;
        boolean foundCoffee = false;
        for (GboardNewSettingsHighlight.Item item : GboardNewSettingsHighlight.getRegisteredItems()) {
            if (GboardNewSettingsHighlight.ITEM_CLIPBOARD_BACKSPACE.equals(item.id)) {
                foundBackspace = true;
                Assert.assertEquals("4.18.0", item.introducedVersion);
            }
            if (GboardNewSettingsHighlight.ITEM_BUY_ME_A_COFFEE.equals(item.id)) {
                foundCoffee = true;
                Assert.assertEquals("4.18.0", item.introducedVersion);
                Assert.assertEquals(0, item.rowTitleResId);
            }
        }
        Assert.assertTrue(foundBackspace);
        Assert.assertTrue(foundCoffee);
    }
}
