/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.Intent;
import android.net.Uri;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.settings.SettingsStatus;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, manifest = Config.NONE)
public class ShareLinksTest {
    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        SettingsStatus.sanitizeShareLinks = true;
        SettingsStatus.customSharingDomain = true;
        SharedPref.setBooleanPref(Settings.SANITIZE_SHARE_LINKS.key, true);
        SharedPref.setStringPref(Settings.EMBED_VIEWER_PROVIDER.key, "none");
        SharedPref.setStringPref(Settings.CUSTOM_SHARING_DOMAIN.key, "share.example.invalid");
    }

    @After
    public void tearDown() {
        SettingsStatus.sanitizeShareLinks = false;
        SettingsStatus.customSharingDomain = false;
        ReflectionHelpers.setField(ReflectionHelpers.getStaticField(SharedPref.class, "INSTANCE"), "sp", null);
    }

    @Test
    public void cleansInstagramBeforeChangingDomainsAndKeepsTheSelectedImageAndComment() {
        // An unknown parameter would survive if the custom domain were applied first.
        String url = "https://www.instagram.com/p/post/?igsh=abc&img_index=3&unknown=1"
                + "&comment_id=42&open_comments=1&utm_source=share#reply";
        assertEquals("https://share.example.invalid/p/post/?img_index=3&comment_id=42&open_comments=1#reply",
                Links.processSharedUrl(url));
    }

    @Test
    public void cleaningAndDomainReplacementWorkIndependently() {
        assertEquals("https://www.instagram.com/author/",
                Links.sanitizeSharedUrl("https://www.instagram.com/author/?igsh=abc"));

        String url = "https://instagram.com/stories/author/42/?igsh=abc&story_media_id=42";
        SettingsStatus.customSharingDomain = false;
        assertEquals("https://instagram.com/stories/author/42/?story_media_id=42",
                Links.processSharedUrl(url));

        SettingsStatus.sanitizeShareLinks = false;
        assertEquals(url, Links.processSharedUrl(url));

        SettingsStatus.customSharingDomain = true;
        String changed = "https://share.example.invalid/stories/author/42/?igsh=abc&story_media_id=42";
        assertEquals(changed, Links.processSharedUrl(url));

        SettingsStatus.sanitizeShareLinks = true;
        SharedPref.setBooleanPref(Settings.SANITIZE_SHARE_LINKS.key, false);
        assertEquals(changed, Links.processSharedUrl(url));
    }

    @Test
    public void externalLinksKeepTheirHostAndEncodedParameters() {
        String url = "https://instagram.com.example.invalid/watch?obrf=a&item=1%262"
                + "&vrfl=b&rpxt=c&item=3#part";
        assertEquals("https://instagram.com.example.invalid/watch?item=1%262&item=3#part",
                Links.processSharedUrl(url));
    }

    @Test
    public void embedViewerPresetRewritesReelsAndPostsOnly() {
        SharedPref.setStringPref(Settings.CUSTOM_SHARING_DOMAIN.key, "");
        SharedPref.setStringPref(Settings.EMBED_VIEWER_PROVIDER.key, "kkinstagram.com");

        assertEquals("https://kkinstagram.com/reel/abc123/",
                Links.processSharedUrl("https://www.instagram.com/reel/abc123/?igsh=xyz"));
        assertEquals("https://kkinstagram.com/creator/reel/abc123/",
                Links.processSharedUrl("https://www.instagram.com/creator/reel/abc123/?igsh=xyz"));
        assertEquals("https://kkinstagram.com/p/post123/?img_index=2",
                Links.processSharedUrl("https://www.instagram.com/p/post123/?igsh=xyz&img_index=2"));
        assertEquals("https://kkinstagram.com/creator/p/post123/",
                Links.processSharedUrl("https://www.instagram.com/creator/p/post123/?igsh=xyz"));
        assertEquals("https://www.instagram.com/username/",
                Links.processSharedUrl("https://www.instagram.com/username/?igsh=xyz"));
        assertEquals("https://kkinstagram.com/reel/abc123/",
                Links.rewriteClipboardText("https://www.instagram.com/reel/abc123/?igsh=xyz"));
        assertEquals(null, Links.rewriteClipboardText("check this https://www.instagram.com/reel/abc123/"));
        assertEquals(null, Links.rewriteClipboardText("https://youtu.be/abc?si=xyz"));
        assertEquals(null, Links.rewriteClipboardText("https://notinstagram.com/reel/abc123/?igsh=xyz"));

        SharedPref.setStringPref(Settings.EMBED_VIEWER_PROVIDER.key, Settings.EMBED_VIEWER_PROVIDER.defaultValue);
    }

    @Test
    public void instagramsOwnLinksStayInTheAppWhenLinksOpenExternally() {
        SettingsStatus.openLinksExternally = true;
        SharedPref.setBooleanPref(Settings.OPEN_LINKS_EXTERNALLY.key, true);
        try {
            Application app = RuntimeEnvironment.getApplication();
            assertTrue(Links.openExternally("https://l.instagram.com/?e=1&u="
                    + Uri.encode("https://www.instagram.com/reel/ABC/")));
            Intent own = Shadows.shadowOf(app).getNextStartedActivity();
            assertEquals(app.getPackageName(), own.getPackage());
            assertEquals("https://www.instagram.com/reel/ABC/", own.getDataString());

            assertTrue(Links.openExternally("https://l.instagram.com/?e=1&u="
                    + Uri.encode("https://notinstagram.com/reel/ABC/")));
            Intent other = Shadows.shadowOf(app).getNextStartedActivity();
            assertNull(other.getPackage());
        } finally {
            SettingsStatus.openLinksExternally = false;
        }
    }
}
