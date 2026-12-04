package dev.jason.gboardpatches.extension.manualincognito;

import org.junit.Assert;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class GboardManualIncognitoAutoAppsTest {
    @Test
    public void appsRoundTripWithLabelsAndOrder() {
        Map<String, String> apps = new LinkedHashMap<>();
        apps.put("com.bank", "My\tBank\n");
        apps.put("com.notes", "com.notes");
        Map<String, String> decoded = GboardManualIncognitoSettings.decodeApps(
                GboardManualIncognitoSettings.encodeApps(apps));
        Assert.assertEquals(List.of("com.bank", "com.notes"), List.copyOf(decoded.keySet()));
        Assert.assertEquals("My Bank", decoded.get("com.bank"));
        Assert.assertEquals("com.notes", decoded.get("com.notes"));
        Assert.assertTrue(GboardManualIncognitoSettings.decodeApps(null).isEmpty());
        Assert.assertEquals("com.raw",
                GboardManualIncognitoSettings.decodeApps("com.raw\n\n").get("com.raw"));
    }

    @Test
    public void recentAppsPutNewestFirstWithoutDuplicatesAndStayBounded() {
        Map<String, String> recent = new LinkedHashMap<>();
        for (int i = 0; i < 30; i++) recent.put("app" + i, "App " + i);
        Map<String, String> updated =
                GboardManualIncognitoSettings.withRecent(recent, "app5", "Five");
        Assert.assertEquals(GboardManualIncognitoSettings.MAX_RECENT_APPS, updated.size());
        Assert.assertEquals("app5", updated.keySet().iterator().next());
        Assert.assertEquals("Five", updated.get("app5"));
        Assert.assertEquals("app0", List.copyOf(updated.keySet()).get(1));
    }

    @Test
    public void listedAppsAreIncognitoEvenWithTheToggleOff() {
        GboardManualIncognitoSettings.RequestedPolicy policy =
                new GboardManualIncognitoSettings.RequestedPolicy(
                        true, false, false, false, Set.of("com.bank"));
        Assert.assertTrue(policy.appliesTo("com.bank"));
        Assert.assertFalse(policy.appliesTo("com.chat"));
        Assert.assertFalse(policy.appliesTo(null));
        Assert.assertTrue(policy.withManualRequested(true).appliesTo("com.chat"));
        Assert.assertTrue(policy.withManualRequested(true).autoApps.contains("com.bank"));
    }
}
