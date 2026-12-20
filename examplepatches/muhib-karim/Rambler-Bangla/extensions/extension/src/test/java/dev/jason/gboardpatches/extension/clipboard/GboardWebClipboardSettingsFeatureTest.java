package dev.jason.gboardpatches.extension.clipboard;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.TestHost;
import org.junit.*;
import java.util.Collections;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.webclipboard.WebClipboardPairingBlockHistory;
import dev.jason.gboardpatches.extension.webclipboard.WebClipboardPairingGuard;
import dev.jason.gboardpatches.extension.webclipboard.WebClipboardPreferences;
import static org.junit.Assert.*;
public final class GboardWebClipboardSettingsFeatureTest {
    @Test public void webServerPortRemainsEditableWhenWebClipboardIsDisabled() {
        InMemoryPrefs preferences = new InMemoryPrefs(); WebClipboardPreferences.ensureDefaults(preferences);
        WebClipboardPreferences.setEnabled(preferences, false); TestHost host = new TestHost(preferences);
        GboardPatchesSettingsContract.Screen screen = new GboardWebClipboardSettingsFeature().buildScreen(host);
        GboardPatchesSettingsContract.SelectorRow portRow = findSelectorRow(screen, "Web server port");
        assertTrue("port row should remain editable when feature is off", portRow.isEnabled());
    }
    @Test public void headerCarriesTileRecommendationAndEnableRowDoesNotRepeatIt() {
        InMemoryPrefs preferences = new InMemoryPrefs(); WebClipboardPreferences.ensureDefaults(preferences); TestHost host = new TestHost(preferences);
        GboardPatchesSettingsContract.Screen screen = new GboardWebClipboardSettingsFeature().buildScreen(host);
        assertTrue(screen.getHeaderSummary().contains("Quick Settings Tile")); assertTrue(screen.getHeaderSummary().contains("Recommended"));
        assertEquals("", ((GboardPatchesSettingsContract.ToggleRow) screen.getRows().get(0)).getSummary());
    }
    @Test public void pairingCodeRowAcceptsACustomCodeOfLettersAndDigits() {
        InMemoryPrefs preferences = new InMemoryPrefs(); WebClipboardPreferences.setPairingCode(preferences, "1234");
        TestHost host = new TestHost(preferences); GboardPatchesSettingsContract.Screen screen = new GboardWebClipboardSettingsFeature().buildScreen(host);
        findSelectorRow(screen, "Pairing code").getAction().run(); host.textConsumer.accept("  AbCd1234efGH5678ijKL ");
        assertEquals("AbCd1234efGH5678ijKL", WebClipboardPreferences.getPairingCode(preferences));
    }
    @Test public void pairingCodeRowRejectsCodesOutsideTheAllowedShape() {
        InMemoryPrefs preferences = new InMemoryPrefs(); WebClipboardPreferences.setPairingCode(preferences, "1234");
        TestHost host = new TestHost(preferences); GboardPatchesSettingsContract.Screen screen = new GboardWebClipboardSettingsFeature().buildScreen(host);
        findSelectorRow(screen, "Pairing code").getAction().run();
        for (String rejected : new String[] {
            "", "123", "A".repeat(21), "12 34", "12-34", "pass word", "密碼1234"
        }) {
            try {
                host.textConsumer.accept(rejected); fail("accepted: " + rejected);
            } catch (IllegalArgumentException expected) { assertEquals("Enter 4 to 20 letters or digits.", expected.getMessage()); }
        }
        assertEquals("1234", WebClipboardPreferences.getPairingCode(preferences)); assertEquals(0, host.refreshes);
    }
    @Test public void securitySectionExplainsTheWrongCodeLimitBelowRegenerate() {
        InMemoryPrefs preferences = new InMemoryPrefs(); TestHost host = new TestHost(preferences);
        GboardPatchesSettingsContract.Screen screen = new GboardWebClipboardSettingsFeature().buildScreen(host);
        GboardPatchesSettingsContract.Row limitRow = findRow(screen, "Wrong code limit");
        assertTrue(limitRow instanceof GboardPatchesSettingsContract.DetailRow); assertTrue(limitRow.getSummary().contains("5 wrong pairing codes"));
        assertTrue(limitRow.getSummary().contains("blocked for 1 minute"));
        assertTrue(limitRow.getSummary().contains("off and on again clears all blocks"));
        assertEquals(rowIndex(screen, "Regenerate pairing code") + 1, rowIndex(screen, "Wrong code limit"));
        assertEquals(rowIndex(screen, "Wrong code limit") + 1, rowIndex(screen, "Blocked IP addresses (last 24 hours)"));
    }
    @Test public void blockedRecordRowSaysWhenNothingWasBlocked() {
        InMemoryPrefs preferences = new InMemoryPrefs(); TestHost host = new TestHost(preferences);
        GboardPatchesSettingsContract.Screen screen = new GboardWebClipboardSettingsFeature().buildScreen(host);
        assertEquals("No IP address was blocked in the last 24 hours.", findRow(screen, "Blocked IP addresses (last 24 hours)").getSummary());
    }
    @Test public void blockedRecordRowListsSourcesFromTheLastDayOnly() {
        InMemoryPrefs preferences = new InMemoryPrefs(); long nowMs = System.currentTimeMillis(); long dayMs = 24L * 60L * 60L * 1_000L;
        WebClipboardPreferences.recordPairingBlock(preferences, "192.168.1.99", nowMs - 2L * dayMs);
        WebClipboardPreferences.recordPairingBlock(preferences, "192.168.1.20", nowMs - 120_000L);
        WebClipboardPreferences.recordPairingBlock(preferences, "192.168.1.20", nowMs - 60_000L);
        WebClipboardPreferences.recordPairingBlock(preferences, "2001:db8:1:2::/64", nowMs - 30_000L); TestHost host = new TestHost(preferences);
        GboardPatchesSettingsContract.Screen screen = new GboardWebClipboardSettingsFeature().buildScreen(host);
        String[] lines = findRow(screen, "Blocked IP addresses (last 24 hours)").getSummary().split("\n"); assertEquals(2, lines.length);
        assertTrue(lines[0], lines[0].matches("\\d{2}-\\d{2} \\d{2}:\\d{2}  2001:db8:1:2::/64  \u00d71"));
        assertTrue(lines[1], lines[1].matches("\\d{2}-\\d{2} \\d{2}:\\d{2}  192\\.168\\.1\\.20  \u00d72"));
    }
    @Test public void unreadableBlockRecordStillRendersTheScreen() {
        InMemoryPrefs preferences = new InMemoryPrefs();
        preferences.edit().putString(WebClipboardPreferences.PREF_KEY_PAIRING_BLOCK_HISTORY, "<b>\t\t\n\tnot-a-number\t1\t2\n" + "x".repeat(40_000)).commit();
        TestHost host = new TestHost(preferences); GboardPatchesSettingsContract.Screen screen = new GboardWebClipboardSettingsFeature().buildScreen(host);
        assertEquals("No IP address was blocked in the last 24 hours.", findRow(screen, "Blocked IP addresses (last 24 hours)").getSummary());
    }
    @Test public void blockedRecordMarksSourcesThatAreStillBlocked() throws Exception {
        long[] nowMs = {
            1_000L
        };
        WebClipboardPairingGuard guard = new WebClipboardPairingGuard(new WebClipboardPairingGuard.Clock() {
            @Override public long monotonicMs() { return nowMs[0]; }
            @Override public long wallMs() { return 1_700_000_000_000L; }
        });
        java.net.InetAddress recorded = java.net.InetAddress.getByAddress(new byte[] {
            (byte) 192, (byte) 168, 1, 20
        });
        java.net.InetAddress unrecorded = java.net.InetAddress.getByAddress(new byte[] {
            (byte) 192, (byte) 168, 1, 21
        });
        for (int attempt = 0; attempt < 5; attempt++) {
            guard.authorize(recorded, "1234", "900" + attempt); guard.authorize(unrecorded, "1234", "900" + attempt);
        }
        nowMs[0] += 18_000L; String serialized = WebClipboardPairingBlockHistory.recordBlock("", "192.168.1.20", 1_700_000_000_000L);
        serialized = WebClipboardPairingBlockHistory.recordBlock(serialized, "10.0.0.7", 1_700_000_000_000L - 60_000L);
        String[] lines = GboardClipboardSyncSettingsSection.forTests().blockedSourcesDetail(WebClipboardPairingBlockHistory.parse(serialized, 1_700_000_000_000L), guard.activeBlocks()).split("\n");
        assertEquals(3, lines.length);
        assertTrue(lines[0], lines[0].matches("\\d{2}-\\d{2} \\d{2}:\\d{2}  192\\.168\\.1\\.20  \u00d71  blocked, 42 s left"));
        assertTrue(lines[1], lines[1].matches("\\d{2}-\\d{2} \\d{2}:\\d{2}  10\\.0\\.0\\.7  \u00d71"));
        assertEquals("192.168.1.21  blocked, 42 s left", lines[2]);
    }
    @Test public void blockedRecordShowsAtMostTwentySourcesAndCountsTheRest() {
        String serialized = "";
        for (int index = 0; index < 25; index++) {
            serialized = WebClipboardPairingBlockHistory.recordBlock(serialized, "10.0.0." + index, 1_700_000_000_000L + index);
        }
        String[] lines = GboardClipboardSyncSettingsSection.forTests().blockedSourcesDetail(WebClipboardPairingBlockHistory.parse(serialized, 1_700_000_000_100L), Collections.emptyList()).split("\n");
        assertEquals(21, lines.length);
        assertTrue(lines[0], lines[0].matches("\\d{2}-\\d{2} \\d{2}:\\d{2}  10\\.0\\.0\\.24  \u00d71"));
        assertEquals("\u2026 +5", lines[20]);
    }
    @Test public void blockedRecordHandlesMissingInputs() {
        assertEquals("No IP address was blocked in the last 24 hours.", GboardClipboardSyncSettingsSection.forTests().blockedSourcesDetail(null, null));
    }
    private static int rowIndex(GboardPatchesSettingsContract.Screen screen, String titlePrefix) {
        for (int index = 0; index < screen.getRows().size(); index++) {
            GboardPatchesSettingsContract.Row row = screen.getRows().get(index);
            if (row.getTitle().toString().startsWith(titlePrefix)) { return index; }
        }
        return -1;
    }
    private static GboardPatchesSettingsContract.Row findRow(GboardPatchesSettingsContract.Screen screen, String titlePrefix) {
        int index = rowIndex(screen, titlePrefix);
        if (index < 0) { throw new AssertionError("Missing row with title prefix: " + titlePrefix); }
        return screen.getRows().get(index);
    }
    private static GboardPatchesSettingsContract.SelectorRow findSelectorRow(GboardPatchesSettingsContract.Screen screen, String titlePrefix) {
        for (GboardPatchesSettingsContract.Row row : screen.getRows()) {
            if (row instanceof GboardPatchesSettingsContract.SelectorRow selectorRow && row.getTitle().toString().startsWith(titlePrefix)) {
                return selectorRow;
            }
        }
        throw new AssertionError("Missing selector row with title prefix: " + titlePrefix);
    }
}
