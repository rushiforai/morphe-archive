package dev.jason.gboardpatches.extension.japaneseqwertyglide;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class GboardSumireGlidePayloadTest {
    @Test
    public void bundledModelsInflateToTheirRecordedChecksums() throws Exception {
        Assert.assertEquals("22b521017bcaf502353b567ab65f6853743a0e1b193ede9c76a8b6657cf899dd",
                GboardSumireGlidePayload.MODEL_SHA256);
        Assert.assertEquals("a5d2ee4482aab4189abfc9dc3cf86ba2f5fe5dc9044a6658aecdc01de7c686a5",
                GboardSumireGlidePayload.LANGUAGE_MODEL_SHA256);
        Assert.assertEquals(GboardSumireGlidePayload.MODEL_SHA256, GboardSumireGlideNative.sha256(
                GboardSumireGlideNative.inflate(GboardSumireGlidePayload.MODEL)));
        Assert.assertEquals(GboardSumireGlidePayload.LANGUAGE_MODEL_SHA256, GboardSumireGlideNative.sha256(
                GboardSumireGlideNative.inflate(GboardSumireGlidePayload.LANGUAGE_MODEL)));
    }

    @Test
    public void bundledLibraryMatchesItsChecksumWhenPresent() throws Exception {
        if (GboardSumireGlidePayload.LIBRARY.length == 0) {
            return;
        }
        Assert.assertEquals(GboardSumireGlidePayload.LIBRARY_SHA256, GboardSumireGlideNative.sha256(
                GboardSumireGlideNative.inflate(GboardSumireGlidePayload.LIBRARY)));
    }
}
