package me.toidicakhia.extension.tdtu.m3e.screens;

import static me.toidicakhia.extension.tdtu.m3e.screens.M3eCampusScreen.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class M3eCampusRestoreTest {
    @Test
    void onlyADestroyedPortalOrHandbookIsRestored() {
        assertTrue(needsWebViewRestore(MODE_WEBVIEW, false, false));
        assertTrue(needsWebViewRestore(MODE_HANDBOOK, false, false));
        assertFalse(needsWebViewRestore(MODE_WEBVIEW, true, false));
        assertFalse(needsWebViewRestore(MODE_HANDBOOK, false, true));
        for (int mode : new int[]{MODE_HUB, MODE_ID_PASS, MODE_TUITION, MODE_DRL,
                MODE_PROFILE, MODE_MOODLE, MODE_REGULATIONS}) {
            assertFalse(needsWebViewRestore(mode, false, false), "mode " + mode);
        }
    }
}
