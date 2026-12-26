// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.messenger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MessengerFeaturesTest {
    @Test public void pluginIsRefusedOnlyOnceItsGroupIsEnabled() {
        String ad = "com.facebook.messaging.business.ads.plugins.core.BusinessAdsCoreKillSwitch";
        assertFalse(MessengerFeatures.blocks(ad));
        MessengerFeatures.enableAds();
        assertTrue(MessengerFeatures.blocks(ad));
        assertFalse(MessengerFeatures.blocks("com.facebook.messaging.composer.Anything"));
    }

    @Test public void noPluginBelongsToTwoGroups() {
        int total = 0;
        java.util.Set<String> all = new java.util.HashSet<>();
        for (MessengerFeatures.Group group : MessengerFeatures.Group.values()) {
            total += group.plugins.size();
            all.addAll(group.plugins);
        }
        assertEquals(total, all.size());
    }

    @Test public void messageLogKeepsOneCopyAndTheNewestLines() {
        java.util.List<String> kept = java.util.Arrays.asList("a", "b");
        assertEquals(java.util.Arrays.asList("a", "b", "c"), MessengerLog.merge(kept, java.util.Arrays.asList("b", "c")));
        java.util.List<String> many = new java.util.ArrayList<>();
        for (int i = 0; i <= MessengerLog.LIMIT; i++) many.add("line" + i);
        assertEquals("line1", MessengerLog.merge(java.util.Collections.emptyList(), many).get(0));
        assertNull(MessengerLog.entry(0, "chat", null, ""));
        assertTrue(MessengerLog.entry(0, "chat", "chat", "a\nb").endsWith(" | chat: a b"));
    }

    @Test public void userInstalledAppsAreNotShared() {
        assertFalse(MessengerSystem.shared("com.example.bank", false));
        assertTrue(MessengerSystem.shared("com.example.bank", true));
        assertTrue(MessengerSystem.shared("com.facebook.katana", false));
    }

    static final class Card {
        final Object media = java.util.Arrays.asList("https://a.fbcdn.net/x/s160x160/t.jpg?k=1", "https://a.fbcdn.net/x/o.jpg");
        final Object authorUser = null;
        final String note = "hello";
    }

    @Test public void storyPickPrefersVideoThenOriginalPicture() {
        java.util.List<String> links = new java.util.ArrayList<>();
        MessengerStories.collect(new Card(), 0, new java.util.IdentityHashMap<>(), links);
        assertEquals("https://a.fbcdn.net/x/o.jpg", MessengerStories.pick(links));
        links.add("https://b.fbcdn.net/v/clip.mp4?oh=1");
        assertEquals("https://b.fbcdn.net/v/clip.mp4?oh=1", MessengerStories.pick(links));
        assertNull(MessengerStories.pick(java.util.Arrays.asList("https://example.com/a.jpg")));
    }

    @Test public void wordListAndReplyLimit() {
        assertTrue(MessengerNotifications.containsAny("Big SALE today", "loan, sale"));
        assertFalse(MessengerNotifications.containsAny("hello", " ,\n"));
        java.util.Map<String, Long> replied = new java.util.HashMap<>();
        assertTrue(MessengerNotifications.mayReply(replied, "a", 0));
        assertFalse(MessengerNotifications.mayReply(replied, "a", 60_000));
        assertTrue(MessengerNotifications.mayReply(replied, "a", 31 * 60_000L));
    }

    @Test public void refreshRateKeepsTheResolution() {
        float[][] modes = {{1080, 2340, 60}, {1440, 3120, 144}, {1080, 2340, 120}};
        assertEquals(2, MessengerWindow.fastest(modes, 1080, 2340));
        assertEquals(-1, MessengerWindow.fastest(modes, 720, 1600));
    }

    @Test public void unwrapsRedirectAndDropsTrackers() {
        assertEquals("https://example.com/a?id=1#top", MessengerLinks.external(
                "https://l.facebook.com/l.php?u=https%3A%2F%2Fexample.com%2Fa%3Fid%3D1%26fbclid%3Dx%26utm_source%3Dy%23top&h=z"));
        assertEquals("https://example.com/a", MessengerLinks.external("https://example.com/a?fbclid=x"));
    }

    @Test public void keepsAppAndNonWebLinksInside() {
        assertNull(MessengerLinks.external("https://www.facebook.com/someone"));
        assertNull(MessengerLinks.external("https://m.me/someone"));
        assertNull(MessengerLinks.external("fb-messenger://threads"));
        assertNull(MessengerLinks.external("not a link"));
        assertEquals("https://notfacebook.com/x", MessengerLinks.external("https://notfacebook.com/x"));
    }

    @Test public void voiceFileNameStaysFlat() {
        assertEquals(".._x.m4a", MessengerMedia.fileName("../x.m4a"));
        assertEquals("clip.m4a", MessengerMedia.fileName("clip"));
        assertNull(MessengerMedia.fileName(".."));
        assertNull(MessengerMedia.fileName(null));
    }
}
