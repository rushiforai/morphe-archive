package dev.cliplink.extension.android;

import org.junit.Assert;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

/** Tests for the helper functions that have no Android calls. */
public final class AndroidHelpersTest {
    @Test
    public void localNetworkPermissionIsRequiredOnlyOnNewPlatformAndTarget() {
        Assert.assertFalse(LocalNetworkPermission.isRequired(36, 37));
        Assert.assertFalse(LocalNetworkPermission.isRequired(37, 34));
        Assert.assertTrue(LocalNetworkPermission.isRequired(37, 37));
        Assert.assertTrue(LocalNetworkPermission.isRequired(40, 40));
    }

    @Test
    public void truncateKeepsShortTextAndCutsOnCharacterBorders() {
        Assert.assertEquals("Pixel 8", ClinkPrefs.truncateUtf8("Pixel 8", 64));
        String cut = ClinkPrefs.truncateUtf8("aé€😀", 8);
        Assert.assertEquals("aé€", cut);
        Assert.assertTrue(cut.getBytes(StandardCharsets.UTF_8).length <= 8);
        Assert.assertEquals("aé", ClinkPrefs.truncateUtf8("aé€😀", 5));
        Assert.assertEquals("", ClinkPrefs.truncateUtf8("😀", 3));
    }

    @Test
    public void mediaNamesMustBeSimpleFileNames() {
        Assert.assertTrue(ClinkMediaProvider.isSafeName("clip-1.png"));
        Assert.assertFalse(ClinkMediaProvider.isSafeName(null));
        Assert.assertFalse(ClinkMediaProvider.isSafeName(""));
        Assert.assertFalse(ClinkMediaProvider.isSafeName("../secret"));
        Assert.assertFalse(ClinkMediaProvider.isSafeName("a..b.png"));
        Assert.assertFalse(ClinkMediaProvider.isSafeName("dir/file.png"));
        Assert.assertFalse(ClinkMediaProvider.isSafeName(".hidden"));
    }

    @Test
    public void mediaTypeFollowsTheExtension() {
        Assert.assertEquals("image/png", ClinkMediaProvider.mimeForName("a.PNG"));
        Assert.assertEquals("image/jpeg", ClinkMediaProvider.mimeForName("a.jpeg"));
        Assert.assertEquals("image/webp", ClinkMediaProvider.mimeForName("a.webp"));
        Assert.assertEquals("application/octet-stream", ClinkMediaProvider.mimeForName("a.bin"));
    }

    @Test
    public void mediaAuthorityMatchesTheManifestPatch() {
        Assert.assertEquals("dev.cliplink.media", ClinkMediaProvider.AUTHORITY);
    }

    @Test
    public void phoneNamePrefersMeaningfulConfiguredThenGlobalDeviceNameThenBuild() {
        Assert.assertEquals("Work Pixel", ClinkPrefs.resolvePhoneName(
                "Work Pixel", "Owner's Pixel 8", "Google", "Pixel 8"));
        Assert.assertEquals("Owner's Pixel 8", ClinkPrefs.resolvePhoneName(
                "Phone", "Owner's Pixel 8", "Google", "Pixel 8"));
        Assert.assertEquals("Owner's Pixel 8", ClinkPrefs.resolvePhoneName(
                "  ", "Owner's Pixel 8", "Google", "Pixel 8"));
        Assert.assertEquals("Google Pixel 8", ClinkPrefs.resolvePhoneName(
                null, null, "Google", "Pixel 8"));
        Assert.assertEquals("Google Pixel 8", ClinkPrefs.resolvePhoneName(
                null, "", "Google", "Google Pixel 8"));
        Assert.assertEquals("Pixel 8", ClinkPrefs.resolvePhoneName(
                null, "unknown", "unknown", "Pixel 8"));
        Assert.assertEquals("Google", ClinkPrefs.resolvePhoneName(
                null, null, "Google", "unknown"));
        Assert.assertEquals("Phone", ClinkPrefs.resolvePhoneName(
                "Android", "Phone", "unknown", null));
    }
}
