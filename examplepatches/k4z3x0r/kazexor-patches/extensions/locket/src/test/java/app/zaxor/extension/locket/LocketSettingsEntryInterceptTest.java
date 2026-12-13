/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketSettingsEntryInterceptTest.java
// Java / JUnit 4 / Regression tests for direct IntentModule deep-link interception (#83) and DM unread key persistence (#88)

package app.zaxor.extension.locket;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class LocketSettingsEntryInterceptTest {

    public static final class FakePromise {
        Object resolved;
        int resolveCount;

        public void resolve(Object value) {
            this.resolved = value;
            this.resolveCount++;
        }
    }

    @Test
    public void parseInternalRoute_recognizesExtrasAndQuickTabsAndIgnoresExternalUrls() {
        assertEquals("extras", LocketPatchesEntry.parseInternalRoute("com.locket.locket://x/extras"));
        assertEquals("extras", LocketPatchesEntry.parseInternalRoute("  COM.LOCKET.LOCKET://X/EXTRAS/?src=menu#top "));
        assertEquals("tab:camera", LocketPatchesEntry.parseInternalRoute("com.locket.locket://x/tab/camera"));
        assertEquals("tab:history", LocketPatchesEntry.parseInternalRoute("com.locket.locket://x/tab/history/"));
        assertEquals("tab:chat", LocketPatchesEntry.parseInternalRoute("com.locket.locket://x/tab/chat?ref=tile"));

        assertNull(LocketPatchesEntry.parseInternalRoute(null));
        assertNull(LocketPatchesEntry.parseInternalRoute(""));
        assertNull(LocketPatchesEntry.parseInternalRoute("https://locket.camera/invite"));
        assertNull(LocketPatchesEntry.parseInternalRoute("com.locket.locket://invite/abc123"));
        assertNull(LocketPatchesEntry.parseInternalRoute("com.locket.locket://x/unknown"));
        assertNull(LocketPatchesEntry.parseInternalRoute("com.locket.locket://x/tab/unknown"));
    }

    @Test
    public void interceptCanOpenUrl_resolvesTrueForInternalRoutesAndPassesThroughOthers() {
        FakePromise internalPromise = new FakePromise();
        assertTrue(LocketPatchesEntry.interceptCanOpenUrl("com.locket.locket://x/extras", internalPromise));
        assertEquals(1, internalPromise.resolveCount);
        assertEquals(Boolean.TRUE, internalPromise.resolved);

        FakePromise externalPromise = new FakePromise();
        assertFalse(LocketPatchesEntry.interceptCanOpenUrl("https://github.com/k4z3x0r/kazexor-patches", externalPromise));
        assertEquals(0, externalPromise.resolveCount);
        assertNull(externalPromise.resolved);
    }

    @Test
    public void interceptOpenUrl_consumesExtrasAndQuickTabRoutesAndResolvesPromise() {
        FakePromise extrasPromise = new FakePromise();
        assertTrue(LocketPatchesEntry.interceptOpenUrl(null, "com.locket.locket://x/extras", extrasPromise));
        assertEquals(1, extrasPromise.resolveCount);
        assertEquals(Boolean.TRUE, extrasPromise.resolved);

        FakePromise tabPromise = new FakePromise();
        assertTrue(LocketPatchesEntry.interceptOpenUrl(null, "com.locket.locket://x/tab/chat", tabPromise));
        assertEquals(1, tabPromise.resolveCount);
        assertEquals(Boolean.TRUE, tabPromise.resolved);

        FakePromise webPromise = new FakePromise();
        assertFalse(LocketPatchesEntry.interceptOpenUrl(null, "https://locket.camera", webPromise));
        assertEquals(0, webPromise.resolveCount);
    }

    @Test
    public void bridgeDispatcher_handlesSettingsTagAndDmUnreadKeysCleanly() {
        assertTrue(LocketBridgeDispatcher.dispatch(LocketBridgeDispatcher.TAG_SETTINGS));
        assertTrue(LocketBridgeDispatcher.dispatch("locket:settings:open"));
        assertFalse(LocketBridgeDispatcher.dispatch("VolumeKeyEvent"));

        String json = LocketBridgeDispatcher.updateGroupGhostUnreadJson("{}", "uid:dm_conv_123", 1745234567890L);
        assertTrue("DM uid: key must persist in unread map: " + json, json.contains("uid:dm_conv_123"));
        assertTrue("DM timestamp must persist: " + json, json.contains("1745234567890"));

        String withGroup = LocketBridgeDispatcher.updateGroupGhostUnreadJson(json, "grp_abc_456", 1745234599999L);
        assertTrue(withGroup.contains("uid:dm_conv_123"));
        assertTrue(withGroup.contains("grp_abc_456"));

        String clearedDm = LocketBridgeDispatcher.updateGroupGhostUnreadJson(withGroup, "uid:dm_conv_123", 0L);
        assertFalse("Cleared DM key must be removed: " + clearedDm, clearedDm.contains("uid:dm_conv_123"));
        assertTrue("Group key must remain intact: " + clearedDm, clearedDm.contains("grp_abc_456"));
    }

    @Test
    public void floatingHubPillDefaultsOffWhenNativeSettingsEntryInstalled() {
        assertFalse("Floating X0R pill must default OFF when native Settings row is installed (#116)",
                LocketPatchesSettings.defaultFloatingHubPillVisible(true));
        assertTrue("Floating X0R pill must auto-fallback ON only if native Settings row is absent",
                LocketPatchesSettings.defaultFloatingHubPillVisible(false));
        assertTrue(LocketPatchesEntry.getNativeSettingsTitle() != null
                && !LocketPatchesEntry.getNativeSettingsTitle().isEmpty());
        assertTrue(LocketPatchesEntry.getNativeSettingsSubtitle() != null
                && !LocketPatchesEntry.getNativeSettingsSubtitle().isEmpty());
    }
}
