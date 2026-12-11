/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/test/java/app/zaxor/extension/photos/PhotosMicroGMddBridgeTest.java
// Java / JUnit 4 / Pure JVM unit tests for MicroG-RE Phenotype MDD manifest augmentation & protobuf helpers

package app.zaxor.extension.photos;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class PhotosMicroGMddBridgeTest {

    private static String encodeFakeDataFileGroup(String groupName, String url) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] g = groupName.getBytes(StandardCharsets.UTF_8);
        out.write(0x0A);
        out.write(g.length);
        out.write(g, 0, g.length);
        byte[] u = url.getBytes(StandardCharsets.UTF_8);
        out.write(0x12);
        out.write(u.length);
        out.write(u, 0, u.length);
        return Base64.getEncoder().withoutPadding().encodeToString(out.toByteArray());
    }

    @Test
    public void testPhotosPhenotypeUriMatcher() {
        assertTrue(PhotosMicroGMddBridge.isPhotosPhenotypeUri(
                "app.revanced.android.gms.phenotype", "com.google.android.apps.photos"));
        assertTrue(PhotosMicroGMddBridge.isPhotosPhenotypeUri(
                "app.revanced.android.gms.phenotype", "com.google.android.apps.photos#com.google.android.apps.photos.x0r"));
        assertFalse(PhotosMicroGMddBridge.isPhotosPhenotypeUri(
                "app.revanced.android.gms.phenotype", "com.google.android.gms.clearcut_client"));
        assertFalse(PhotosMicroGMddBridge.isPhotosPhenotypeUri(
                "com.example.other", "com.google.android.apps.photos"));
        assertFalse(PhotosMicroGMddBridge.isPhotosPhenotypeUri(null, "com.google.android.apps.photos"));
    }

    @Test
    public void testUniversalVsTensorModelGroupFilter() {
        // Universal CPU/GPU groups must be kept
        assertTrue(PhotosMicroGMddBridge.isUniversalModelGroup("portrait_segmenter"));
        assertTrue(PhotosMicroGMddBridge.isUniversalModelGroup("portrait_preprocessed_image"));
        assertTrue(PhotosMicroGMddBridge.isUniversalModelGroup("landscape_preprocessed2_image"));
        assertTrue(PhotosMicroGMddBridge.isUniversalModelGroup("sky_preprocessed3_image"));
        assertTrue(PhotosMicroGMddBridge.isUniversalModelGroup("preprocessed6_image"));
        assertTrue(PhotosMicroGMddBridge.isUniversalModelGroup("buttercup"));
        assertTrue(PhotosMicroGMddBridge.isUniversalModelGroup("unblur_v2_gpu"));
        assertTrue(PhotosMicroGMddBridge.isUniversalModelGroup("unblur_v1_cpu"));
        assertTrue(PhotosMicroGMddBridge.isUniversalModelGroup("psyduck_gpu"));
        assertTrue(PhotosMicroGMddBridge.isUniversalModelGroup("udon"));

        // Tensor/Pixel-TPU-only variants must be excluded
        assertFalse(PhotosMicroGMddBridge.isUniversalModelGroup("unblur_v2_g5"));
        assertFalse(PhotosMicroGMddBridge.isUniversalModelGroup("unblur_v2_g6"));
        assertFalse(PhotosMicroGMddBridge.isUniversalModelGroup("best_take_g5"));
        assertFalse(PhotosMicroGMddBridge.isUniversalModelGroup("groundhog_p21"));
        assertFalse(PhotosMicroGMddBridge.isUniversalModelGroup("groundhog_p23"));
        assertFalse(PhotosMicroGMddBridge.isUniversalModelGroup("me3_pixel8"));
        assertFalse(PhotosMicroGMddBridge.isUniversalModelGroup("mochi_pixel6"));
        assertFalse(PhotosMicroGMddBridge.isUniversalModelGroup("preprocessed6_pixel6_image"));
        assertFalse(PhotosMicroGMddBridge.isUniversalModelGroup(""));
        assertFalse(PhotosMicroGMddBridge.isUniversalModelGroup(null));
    }

    @Test
    public void testAugmentFlagMapPreservesLiveServerAndFillsMissingUniversalModels() {
        byte[] live3015 = PhotosMicroGMddBridge.appendManifestFlagIds(
                new byte[0], Arrays.asList("45420912", "45634409"));
        String liveUdon = encodeFakeDataFileGroup("udon", "https://example.invalid/live-udon.enc");
        String compiledUdonOld = encodeFakeDataFileGroup("udon", "https://example.invalid/compiled-udon.enc");
        String compiledPortrait = encodeFakeDataFileGroup("portrait_segmenter", "https://example.invalid/portrait.enc");
        String compiledTensorOnly = encodeFakeDataFileGroup("unblur_v2_g6", "https://example.invalid/g6.enc");

        Map<String, String> liveMap = new HashMap<>();
        liveMap.put("3015", Base64.getEncoder().withoutPadding().encodeToString(live3015));
        liveMap.put("45420912", liveUdon);

        Map<String, String> compiledDefaults = new HashMap<>();
        compiledDefaults.put("45420912", compiledUdonOld);
        compiledDefaults.put("3016", compiledPortrait);
        compiledDefaults.put("45774183", compiledTensorOnly);

        Map<String, String> groupNames = new HashMap<>();
        groupNames.put("45420912", "udon");
        groupNames.put("3016", "portrait_segmenter");
        groupNames.put("45774183", "unblur_v2_g6");

        Map<String, String> merged = PhotosMicroGMddBridge.augmentFlagMapCore(liveMap, compiledDefaults, groupNames);
        assertEquals("Live server flag must NEVER be overwritten", liveUdon, merged.get("45420912"));
        assertEquals("Missing portrait_segmenter must be supplied from compiled defaults", compiledPortrait, merged.get("3016"));
        assertFalse("Tensor-only g6 variant must NOT be injected", merged.containsKey("45774183"));

        byte[] merged3015Bytes = PhotosMicroGMddBridge.decodeBase64Flexible(merged.get("3015"));
        assertNotNull(merged3015Bytes);
        Set<String> ids = PhotosMicroGMddBridge.parseManifestFlagIds(merged3015Bytes);
        assertTrue(ids.contains("45420912"));
        assertTrue(ids.contains("45634409"));
        assertTrue("Manifest 3015 must now include 3016", ids.contains("3016"));
        assertFalse("Manifest 3015 must not include Tensor-only flag", ids.contains("45774183"));
    }

    @Test
    public void testAugmentEmptyImmutableMapCreatesValidManifest() {
        String compiledPortrait = encodeFakeDataFileGroup("portrait_segmenter", "https://example.invalid/p.enc");
        Map<String, String> compiled = Collections.singletonMap("3016", compiledPortrait);
        Map<String, String> names = Collections.singletonMap("3016", "portrait_segmenter");

        Map<String, String> merged = PhotosMicroGMddBridge.augmentFlagMapCore(Collections.emptyMap(), compiled, names);
        assertEquals(compiledPortrait, merged.get("3016"));
        Set<String> ids = PhotosMicroGMddBridge.parseManifestFlagIds(
                PhotosMicroGMddBridge.decodeBase64Flexible(merged.get("3015")));
        assertEquals(Collections.singleton("3016"), ids);
    }

    @Test
    public void testNoOpWhenAllUniversalModelsAlreadyPresentInLiveServer() {
        byte[] live3015 = PhotosMicroGMddBridge.appendManifestFlagIds(
                new byte[0], Collections.singletonList("3016"));
        Map<String, String> liveMap = new HashMap<>();
        liveMap.put("3015", Base64.getEncoder().withoutPadding().encodeToString(live3015));
        liveMap.put("3016", encodeFakeDataFileGroup("portrait_segmenter", "https://example.invalid/live.enc"));

        Map<String, String> compiled = Collections.singletonMap("3016",
                encodeFakeDataFileGroup("portrait_segmenter", "https://example.invalid/old.enc"));
        Map<String, String> names = Collections.singletonMap("3016", "portrait_segmenter");

        Map<String, String> merged = PhotosMicroGMddBridge.augmentFlagMapCore(liveMap, compiled, names);
        assertSame("When live server already provides all universal flags, map must pass through untouched", liveMap, merged);
    }

    @Test
    public void testProtobufField1ExtractionAndMddEmptyBootstrap() {
        String b64 = encodeFakeDataFileGroup("portrait_segmenter", "https://example.invalid/model.enc");
        byte[] raw = PhotosMicroGMddBridge.decodeBase64Flexible(b64);
        assertEquals("portrait_segmenter", PhotosMicroGMddBridge.extractProtobufField1String(raw));

        long t0 = 1_796_900_000_000L;
        assertTrue("Empty gms_icing_mdd_groups must trigger bootstrap even if Phenotype XML is non-empty and recent",
                PhotosRuntime.shouldTriggerPhenotypeBootstrap(false, true, t0, t0 + 1_000L));
        assertFalse("Populated Phenotype + populated MDD within 24h must stay throttled",
                PhotosRuntime.shouldTriggerPhenotypeBootstrap(false, false, t0, t0 + 1_000L));
    }
}
