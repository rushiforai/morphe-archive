package app.morphe.extension.newx.updates;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.json.JSONException;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public final class UpdateManifestTest {
    private static final String CERT_A =
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
    private static final String CERT_B =
            "fedcba9876543210fedcba9876543210fedcba9876543210fedcba9876543210";
    private static final String FILE_HASH =
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";

    @Test
    public void parsesR2SchemaAndDropsNonHttpsUrls() throws Exception {
        String json = "{"
                + "\"schemaVersion\":1,"
                + "\"patchVersion\":\"v3.8.0\","
                + "\"appVersion\":\"12.51.0-prod.01\","
                + "\"publishedAt\":\"2026-12-16T09:00:00Z\","
                + "\"changelog\":\"In-app updater\","
                + "\"releaseUrl\":\"https://github.com/mjyoke1111/mjyoke-morphe-patches/releases/tag/v3.8.0\","
                + "\"artifacts\":["
                + "  {"
                + "    \"id\":\"clone-arm64-v8a\","
                + "    \"flavor\":\"clone\","
                + "    \"packageName\":\"com.twitter.android.xenhanced\","
                + "    \"abi\":\"arm64-v8a\","
                + "    \"versionCode\":2147483647,"
                + "    \"certSha256\":\"01:23:45:67:89:AB:CD:EF:01:23:45:67:89:AB:CD:EF:01:23:45:67:89:AB:CD:EF:01:23:45:67:89:AB:CD:EF\","
                + "    \"apkUrl\":\"https://updates.example.com/releases/v3.8.0/x-enhanced-clone.apk\","
                + "    \"sha256\":\"" + FILE_HASH + "\","
                + "    \"sizeBytes\":152000000"
                + "  },"
                + "  {"
                + "    \"id\":\"standard-arm64-v8a\","
                + "    \"flavor\":\"standard\","
                + "    \"packageName\":\"com.twitter.android\","
                + "    \"abi\":\"arm64-v8a\","
                + "    \"versionCode\":2147483647,"
                + "    \"certSha256\":\"" + CERT_A + "\","
                + "    \"apkUrl\":\"https://updates.example.com/releases/v3.8.0/x-enhanced-standard.apk\","
                + "    \"sha256\":\"" + FILE_HASH + "\","
                + "    \"sizeBytes\":151000000"
                + "  },"
                + "  {"
                + "    \"id\":\"insecure-http\","
                + "    \"packageName\":\"com.twitter.android.xenhanced\","
                + "    \"abi\":\"armeabi-v7a\","
                + "    \"apkUrl\":\"http://updates.example.com/insecure.apk\""
                + "  },"
                + "  {"
                + "    \"id\":\"insecure-file\","
                + "    \"packageName\":\"com.twitter.android\","
                + "    \"abi\":\"universal\","
                + "    \"apkUrl\":\"file:///sdcard/bad.apk\""
                + "  }"
                + "]"
                + "}";

        UpdateManifest manifest = UpdateManifest.parse(json);
        assertEquals("3.8.0", manifest.patchVersion);
        assertEquals("12.51.0-prod.01", manifest.appVersion);
        assertEquals("In-app updater", manifest.changelog);
        assertEquals(2, manifest.artifacts.size());
        assertEquals(CERT_A, manifest.artifacts.get(0).certSha256);
        assertEquals(FILE_HASH, manifest.artifacts.get(0).sha256);
        assertEquals(2147483647L, manifest.artifacts.get(0).versionCode);
    }

    @Test
    public void parsesGitHubLatestReleaseFallbackAndRejectsInvalidJson() throws Exception {
        String ghJson = "{"
                + "\"tag_name\":\"v3.8.0\","
                + "\"published_at\":\"2026-12-16T09:05:00Z\","
                + "\"body\":\"## Changes\\n* Added updater\","
                + "\"html_url\":\"https://github.com/mjyoke1111/mjyoke-morphe-patches/releases/tag/v3.8.0\""
                + "}";

        UpdateManifest manifest = UpdateManifest.parse(ghJson);
        assertEquals("3.8.0", manifest.patchVersion);
        assertEquals("", manifest.appVersion);
        assertTrue(manifest.artifacts.isEmpty());
        assertEquals(
                "https://github.com/mjyoke1111/mjyoke-morphe-patches/releases/tag/v3.8.0",
                manifest.releaseUrl
        );

        assertThrows(JSONException.class, () -> UpdateManifest.parse(""));
        assertThrows(JSONException.class, () -> UpdateManifest.parse("{}"));
    }

    @Test
    public void versionComparisonAndUpdateAvailabilityWorkAcrossFormats() {
        assertTrue(UpdateManifest.compareVersions("3.8.0", "3.7.0") > 0);
        assertEquals(0, UpdateManifest.compareVersions("v3.8.0", "3.8.0"));
        assertTrue(UpdateManifest.compareVersions("12.52.0-prod.01", "12.51.0-prod.01") > 0);
        assertTrue(UpdateManifest.compareVersions("12.51.0-prod.02", "12.51.0-prod.01") > 0);
        assertTrue(UpdateManifest.compareVersions("3.8.0-dev.1", "3.8.0") < 0);

        UpdateManifest samePatchNewerApp = new UpdateManifest(
                "3.8.0",
                "12.52.0-prod.01",
                "",
                "",
                "",
                Collections.emptyList()
        );
        assertTrue(samePatchNewerApp.isUpdateAvailable("3.8.0", "12.51.0-prod.01"));
        assertFalse(samePatchNewerApp.isUpdateAvailable("3.8.0", "12.52.0-prod.01"));
        assertFalse(samePatchNewerApp.isUpdateAvailable("3.9.0", "12.51.0-prod.01"));
        assertTrue(samePatchNewerApp.isUpdateAvailable("3.7.0", "12.51.0-prod.01"));
    }

    @Test
    public void selectsMatchingArtifactAndEnforcesCertAndVersionCode() {
        UpdateManifest.Artifact cloneArt = new UpdateManifest.Artifact(
                "clone",
                "clone",
                "com.twitter.android.xenhanced",
                "arm64-v8a",
                2147483647L,
                CERT_A,
                "https://updates.example.com/clone.apk",
                FILE_HASH,
                1000L
        );
        UpdateManifest.Artifact stdArt = new UpdateManifest.Artifact(
                "std",
                "standard",
                "com.twitter.android",
                "arm64-v8a",
                312520001L,
                CERT_A,
                "https://updates.example.com/std.apk",
                FILE_HASH,
                1000L
        );
        UpdateManifest manifest = new UpdateManifest(
                "3.8.0",
                "12.52.0-prod.01",
                "",
                "",
                "",
                Arrays.asList(cloneArt, stdArt)
        );

        UpdateManifest.ArtifactMatch readyClone = manifest.selectArtifact(
                "com.twitter.android.xenhanced",
                Arrays.asList("arm64-v8a", "armeabi-v7a"),
                CERT_A,
                2147483647L
        );
        assertEquals(UpdateManifest.MatchStatus.READY_IN_PLACE, readyClone.status);
        assertNotNull(readyClone.artifact);
        assertEquals("clone", readyClone.artifact.id);

        UpdateManifest.ArtifactMatch certMismatch = manifest.selectArtifact(
                "com.twitter.android.xenhanced",
                Collections.singletonList("arm64-v8a"),
                CERT_B,
                2147483647L
        );
        assertEquals(UpdateManifest.MatchStatus.CERT_MISMATCH, certMismatch.status);
        assertNotNull(certMismatch.artifact);

        UpdateManifest.ArtifactMatch downgrade = manifest.selectArtifact(
                "com.twitter.android",
                Collections.singletonList("arm64-v8a"),
                CERT_A,
                2147483647L
        );
        assertEquals(UpdateManifest.MatchStatus.VERSION_DOWNGRADE, downgrade.status);
        assertNotNull(downgrade.artifact);

        UpdateManifest.ArtifactMatch wrongAbi = manifest.selectArtifact(
                "com.twitter.android.xenhanced",
                Collections.singletonList("x86_64"),
                CERT_A,
                2147483647L
        );
        assertEquals(UpdateManifest.MatchStatus.NO_DIRECT_APK, wrongAbi.status);
        assertNull(wrongAbi.artifact);
    }
}
