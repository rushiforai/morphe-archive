package dev.jason.gboardpatches.extension.settings;

import android.view.inputmethod.EditorInfo;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import dev.jason.gboardpatches.extension.backuprestore.GboardPatchesBackupManager;
import dev.jason.gboardpatches.extension.backuprestore.GboardPersonalDictionaryBackupBridge;
import dev.jason.gboardpatches.extension.backuprestore.GboardPinnedClipboardBackupBridge;
import dev.jason.gboardpatches.extension.backuprestore.GboardStockSettingsBackupBridge;
import dev.jason.gboardpatches.extension.clipboard.GboardClipboardBackspaceButton;
import dev.jason.gboardpatches.extension.textshortcuts.GboardTextShortcutsRuntime;
import dev.jason.gboardpatches.extension.textshortcuts.GboardTextShortcutsSettings;
import dev.jason.gboardpatches.extension.longpressquickactions.GboardLongPressQuickActionsSettings;
import dev.jason.gboardpatches.extension.longpressquickactions.GboardWhatsAppEnterRuntime;
import dev.jason.gboardpatches.extension.toolbarroundchips.GboardToolbarRoundChipsSettings;

@RunWith(RobolectricTestRunner.class)
public final class GboardV419UnitTest {
    @Test
    public void whatsAppEnterRewritesOnlySendActionAndPreservesSearch() {
        Assert.assertTrue(GboardWhatsAppEnterRuntime.isWhatsAppPackage("com.whatsapp"));
        Assert.assertTrue(GboardWhatsAppEnterRuntime.isWhatsAppPackage("com.whatsapp.w4b"));
        Assert.assertFalse(GboardWhatsAppEnterRuntime.isWhatsAppPackage("com.google.android.youtube"));

        int sendOpts = EditorInfo.IME_ACTION_SEND | EditorInfo.IME_FLAG_NO_EXTRACT_UI;
        int rewritten = GboardWhatsAppEnterRuntime.rewriteImeOptions(sendOpts);
        Assert.assertEquals(EditorInfo.IME_ACTION_NONE, rewritten & EditorInfo.IME_MASK_ACTION);
        Assert.assertNotEquals(0, rewritten & EditorInfo.IME_FLAG_NO_ENTER_ACTION);
        Assert.assertNotEquals(0, rewritten & EditorInfo.IME_FLAG_NO_EXTRACT_UI);

        int searchOpts = EditorInfo.IME_ACTION_SEARCH;
        Assert.assertEquals(searchOpts, GboardWhatsAppEnterRuntime.rewriteImeOptions(searchOpts));
    }

    @Test
    public void v419DefaultsAndHighlightItemsAreRegistered() {
        Assert.assertFalse(GboardLongPressQuickActionsSettings.DEFAULT_WHATSAPP_ENTER_KEY);
        Assert.assertTrue(GboardToolbarRoundChipsSettings.DEFAULT_SMOOTH_SUGGESTIONS_ENABLED);

        boolean foundWa = false;
        boolean foundSmooth = false;
        for (GboardNewSettingsHighlight.Item item : GboardNewSettingsHighlight.getRegisteredItems()) {
            if (GboardNewSettingsHighlight.ITEM_WHATSAPP_ENTER_KEY.equals(item.id)) {
                foundWa = true;
                Assert.assertEquals("4.19.0", item.introducedVersion);
            }
            if (GboardNewSettingsHighlight.ITEM_SMOOTH_SUGGESTIONS.equals(item.id)) {
                foundSmooth = true;
                Assert.assertEquals("4.19.0", item.introducedVersion);
            }
        }
        Assert.assertTrue(foundWa);
        Assert.assertTrue(foundSmooth);
    }

    @Test
    public void clipboardMiddleColumnGroupShiftFitsPreviewAndMenuSideBySide() {
        // Middle column on 1080px screen: preview starts at 345px, menu ends at 1284px, 24px margin.
        float shift = GboardClipboardBackspaceButton.computeGroupHorizontalClampShift(345, 1284, 1080, 24);
        Assert.assertEquals(-228f, shift, 0.01f);

        // Left/right column with no right overflow: zero shift.
        Assert.assertEquals(0f,
                GboardClipboardBackspaceButton.computeGroupHorizontalClampShift(40, 980, 1080, 24), 0.01f);

        // Narrow screen where preview+menu exceeds screen width: never pushes preview past left margin.
        Assert.assertEquals(-176f,
                GboardClipboardBackspaceButton.computeGroupHorizontalClampShift(200, 1400, 1080, 24), 0.01f);
    }

    @Test
    public void textShortcutsValidationTokenExtractionAndCaseSensitivity() {
        Assert.assertTrue(GboardTextShortcutsSettings.isValidShortcut("адр"));
        Assert.assertTrue(GboardTextShortcutsSettings.isValidShortcut("/mail"));
        Assert.assertFalse(GboardTextShortcutsSettings.isValidShortcut("has space"));
        Assert.assertFalse(GboardTextShortcutsSettings.isValidShortcut(""));
        Assert.assertTrue(GboardTextShortcutsSettings.isValidPhrase("Line 1\nLine 2"));
        Assert.assertFalse(GboardTextShortcutsSettings.isValidPhrase("   "));

        Assert.assertEquals("адр", GboardTextShortcutsRuntime.extractTrailingToken("Привет адр"));
        Assert.assertEquals("/mail", GboardTextShortcutsRuntime.extractTrailingToken("/mail"));
        Assert.assertNull(GboardTextShortcutsRuntime.extractTrailingToken("hello "));

        Assert.assertEquals(" ", GboardTextShortcutsRuntime.resolveTriggerText(" ", 62));
        Assert.assertEquals(".", GboardTextShortcutsRuntime.resolveTriggerText(".", 56));
        Assert.assertNull(GboardTextShortcutsRuntime.resolveTriggerText("a", 29));
        Assert.assertTrue(GboardTextShortcutsRuntime.isBackspaceEvent(67, ""));
        Assert.assertTrue(GboardTextShortcutsRuntime.isBackspaceEvent(-10000, ""));
        Assert.assertEquals(GboardTextShortcutsSettings.MODE_SUGGESTION,
                GboardTextShortcutsSettings.DEFAULT_MODE);

        java.util.List<GboardTextShortcutsSettings.Entry> entries = java.util.List.of(
                new GboardTextShortcutsSettings.Entry("mail", "user@example.com"),
                new GboardTextShortcutsSettings.Entry("MAIL", "WORK@EXAMPLE.COM"));
        String json = GboardTextShortcutsSettings.encodeEntriesJson(entries);
        java.util.List<GboardTextShortcutsSettings.Entry> parsed =
                GboardTextShortcutsSettings.parseEntriesJson(json);
        Assert.assertEquals(2, parsed.size());
        Assert.assertEquals("user@example.com", parsed.get(0).phrase);
        Assert.assertEquals("WORK@EXAMPLE.COM", parsed.get(1).phrase);
    }

    @Test
    public void personalDictionaryBackupBridgeRoundTripsEntries() {
        GboardPersonalDictionaryBackupBridge.DictionaryEntry entry =
                new GboardPersonalDictionaryBackupBridge.DictionaryEntry("Привет!", "прв", "ru");
        Assert.assertEquals("ru / прв -> Привет!",
                GboardPersonalDictionaryBackupBridge.entryDisplayKey(entry));
        String encoded = GboardPersonalDictionaryBackupBridge.encodeEntry(entry);
        GboardPersonalDictionaryBackupBridge.DictionaryEntry decoded =
                GboardPersonalDictionaryBackupBridge.decodeEntry(encoded);
        Assert.assertNotNull(decoded);
        Assert.assertEquals("Привет!", decoded.word);
        Assert.assertEquals("прв", decoded.shortcut);
        Assert.assertEquals("ru", decoded.locale);

        GboardPinnedClipboardBackupBridge.PinnedItem pin =
                new GboardPinnedClipboardBackupBridge.PinnedItem("My pinned note", 123456L, 1);
        GboardPinnedClipboardBackupBridge.PinnedItem pinDecoded =
                GboardPinnedClipboardBackupBridge.decodeItem(
                        GboardPinnedClipboardBackupBridge.encodeItem(pin));
        Assert.assertNotNull(pinDecoded);
        Assert.assertEquals("My pinned note", pinDecoded.text);

        Assert.assertTrue(GboardStockSettingsBackupBridge.isSafeUserPreferenceKey("keyboard_height_ratio"));
        Assert.assertFalse(GboardStockSettingsBackupBridge.isSafeUserPreferenceKey("account_auth_token"));
        Assert.assertFalse(GboardStockSettingsBackupBridge.isSafeUserPreferenceKey("last_migration_timestamp"));
    }
}
