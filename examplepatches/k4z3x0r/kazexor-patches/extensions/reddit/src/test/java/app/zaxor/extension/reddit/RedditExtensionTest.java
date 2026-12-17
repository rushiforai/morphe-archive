/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/reddit/src/test/java/app/zaxor/extension/reddit/RedditExtensionTest.java

package app.zaxor.extension.reddit;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RedditExtensionTest {

    @Before
    public void setUp() {
        RedditSettings.clearTestState();
    }

    @Test
    public void floatingPillDefaultsOffAndUnappliedFeaturesStayInactive() {
        assertFalse(RedditSettings.isFloatingPillEnabled());
        assertFalse(RedditSettings.isApplied(RedditPatchFeature.TELEMETRY_SHIELD));
        assertFalse(RedditSettings.isActive(RedditPatchFeature.TELEMETRY_SHIELD));
        RedditSettings.markApplied(RedditPatchFeature.TELEMETRY_SHIELD.id);
        assertTrue(RedditSettings.isApplied(RedditPatchFeature.TELEMETRY_SHIELD));
        assertTrue(RedditSettings.isActive(RedditPatchFeature.TELEMETRY_SHIELD));
    }

    @Test
    public void linkSanitizerStripsTrackersAndDetectsPunycode() {
        String clean = RedditLinkSanitizer.sanitizeUrl("https://example.com/post?id=42&utm_source=app&fbclid=xyz");
        assertEquals("https://example.com/post?id=42", clean);
        assertEquals(
                "https://www.reddit.com/r/android/comments/abc123/test/",
                RedditLinkSanitizer.sanitizeUrl("https://www.reddit.com/r/android/comments/abc123/test/?utm_source=share&share_id=zzz&rdt=48123&$deep_link=true")
        );
        assertEquals(
                "https://github.com/k4z3x0r/kazexor-patches",
                RedditLinkSanitizer.sanitizeUrl("https://out.reddit.com/t3_abc?url=https%3A%2F%2Fgithub.com%2Fk4z3x0r%2Fkazexor-patches&token=123&utm_name=ios")
        );
        assertEquals(
                "https://vxreddit.com/r/android/comments/abc123/test/",
                RedditLinkSanitizer.sanitizeShareUrl("https://www.reddit.com/r/android/comments/abc123/test/?share_id=1&rdt=2", "vxreddit.com")
        );
        assertTrue(RedditLinkSanitizer.isSuspiciousPhishingUrl("https://xn--pypal-4ve.com/login"));
        assertFalse(RedditLinkSanitizer.isSuspiciousPhishingUrl("https://example.com/safe"));
    }

    @Test
    public void autoModCollapserCollapsesOncePerCommentAndAllowsManualExpand() {
        RedditSettings.markApplied(RedditPatchFeature.AUTOMOD_COLLAPSER.id);
        Object autoModComment = new FakeComment("AutoModerator", true, "moderator");
        Object normalComment = new FakeComment("kazexor_user", false, null);

        assertTrue(RedditHooks.resolveCommentCollapsed(autoModComment, false));
        // Second evaluation on the same instance yields false so user tap-to-expand stays responsive.
        assertFalse(RedditHooks.resolveCommentCollapsed(autoModComment, false));
        assertFalse(RedditHooks.resolveCommentCollapsed(normalComment, false));
    }

    @Test
    public void deletedCommentVaultCachesAndRestoresDeletedText() {
        RedditSettings.markApplied(RedditPatchFeature.RECOVER_DELETED_CONTENT.id);
        String original = "Important technical explanation here";
        assertEquals(original, RedditPowerToolsEngine.cacheAndRecoverCommentBody("c_999", original));
        String restored = RedditPowerToolsEngine.cacheAndRecoverCommentBody("c_999", "[deleted]");
        assertTrue(restored.contains(original));
        assertTrue(restored.contains("Restored"));
    }

    @Test
    public void metricsAndFeedAutoRefreshHooksRespectAppliedAndToggleState() {
        assertEquals(Long.valueOf(420L), RedditHooks.resolveLinkViewCount(420L));
        assertFalse(RedditHooks.shouldBlockFeedAutoRefresh());

        RedditSettings.markApplied(RedditPatchFeature.HIDE_METRICS_AND_COUNTS.id);
        RedditSettings.setFeatureEnabled(RedditPatchFeature.HIDE_METRICS_AND_COUNTS, true);
        assertEquals(null, RedditHooks.resolveLinkViewCount(420L));

        RedditSettings.markApplied(RedditPatchFeature.DISABLE_FEED_AUTO_REFRESH.id);
        assertTrue(RedditHooks.shouldBlockFeedAutoRefresh());
    }

    @Test
    public void feedFilterStudioSuppressesNsfwReadAndCrosspostWhenEnabled() {
        FakeLink nsfwReadCrosspost = new FakeLink(true, true, "t3_orig");
        assertFalse(RedditFeedFilterStudio.shouldSuppressLinkModel(nsfwReadCrosspost));

        RedditSettings.markApplied(RedditPatchFeature.STRICT_NSFW_BLOCKER.id);
        RedditSettings.setFeatureEnabled(RedditPatchFeature.STRICT_NSFW_BLOCKER, true);
        assertTrue(RedditFeedFilterStudio.shouldSuppressLinkModel(nsfwReadCrosspost));

        RedditFeedFilterStudio.invalidateCompiledRules();
        RedditSettings.setFeatureEnabled(RedditPatchFeature.STRICT_NSFW_BLOCKER, false);
        RedditSettings.markApplied(RedditPatchFeature.HIDE_READ_POSTS.id);
        RedditSettings.setFeatureEnabled(RedditPatchFeature.HIDE_READ_POSTS, true);
        assertTrue(RedditFeedFilterStudio.shouldSuppressLinkModel(nsfwReadCrosspost));

        RedditFeedFilterStudio.invalidateCompiledRules();
        RedditSettings.setFeatureEnabled(RedditPatchFeature.HIDE_READ_POSTS, false);
        RedditSettings.markApplied(RedditPatchFeature.HIDE_CROSSPOSTS.id);
        RedditSettings.setFeatureEnabled(RedditPatchFeature.HIDE_CROSSPOSTS, true);
        assertTrue(RedditFeedFilterStudio.shouldSuppressLinkModel(nsfwReadCrosspost));
    }

    public static final class FakeLink {
        private final boolean over18;
        private final boolean read;
        private final String crosspostParentId;

        FakeLink(boolean over18, boolean read, String crosspostParentId) {
            this.over18 = over18;
            this.read = read;
            this.crosspostParentId = crosspostParentId;
        }

        public boolean getOver18() {
            return over18;
        }

        public boolean isRead() {
            return read;
        }

        public String getCrosspostParentId() {
            return crosspostParentId;
        }
    }

    public static final class FakeComment {
        private final String author;
        private final boolean stickied;
        private final String distinguished;

        FakeComment(String author, boolean stickied, String distinguished) {
            this.author = author;
            this.stickied = stickied;
            this.distinguished = distinguished;
        }

        public String getAuthor() {
            return author;
        }

        public boolean getStickied() {
            return stickied;
        }

        public String getDistinguished() {
            return distinguished;
        }
    }
}
