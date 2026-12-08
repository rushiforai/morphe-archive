// patches/src/test/kotlin/app/zaxor/patches/locket/ui/CopyTextPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Long-press copy captions patch metadata & real-bundle HBC verification

package app.zaxor.patches.locket.ui

import app.zaxor.patches.locket.shared.Constants
import app.zaxor.patches.locket.shared.HbcTestFixtures
import app.zaxor.patches.locket.shared.SyntheticFunction
import app.zaxor.patches.locket.shared.hermes.HbcDocument
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.hermes.HermesPatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CopyTextPatchTest {

    @Test
    fun `patch declares metadata and defaults enabled`() {
        assertEquals("Long-press copy captions", copyTextPatch.name)
        assertEquals(Constants.CATEGORY_FEED_PRIVACY, copyTextPatch.category)
        assertTrue(copyTextPatch.default)
    }

    @Test
    fun `CopyText patches synthetic BasicCaptionOverlayWrapperForSentOverlayItem and getBodyText in CI`() {
        val strings = listOf(
            "BasicCaptionOverlayWrapperForSentOverlayItem",
            "getBodyText",
            "Caption",
            "View",
            "style",
            "children",
            "props",
            "type",
            "text",
            "content",
            "moment",
            "caption",
            "",
            "string",
            "onTouchStart",
            "onTouchEnd",
            "onTouchCancel",
            "locket",
            ":",
            "copy",
            "VolumeKeyModule",
            "addListener",
            "apply",
            "bind",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
        )
        fun sid(s: String) = strings.indexOf(s)
        fun u16(v: Int) = byteArrayOf((v and 0xFF).toByte(), ((v ushr 8) and 0xFF).toByte())

        val sentCaptionCode = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID, 2, 0, 0, *u16(sid("Caption")),
            HbcOpcodes.OP_GET_BY_ID, 6, 0, 1, *u16(sid("View")),
            HbcOpcodes.OP_NEW_OBJECT, 1,
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID, 1, 5, *u16(sid("style")),
            HbcOpcodes.OP_PUT_NEW_OWN_BY_ID, 1, 4, *u16(sid("children")),
            HbcOpcodes.OP_CALL3, 1, 7, 8, 6, 1,
            HbcOpcodes.OP_RET, 1,
        )
        val getBodyTextCode = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID, 1, 0, 0, *u16(sid("type")),
            HbcOpcodes.OP_GET_BY_ID, 2, 0, 1, *u16(sid("text")),
            HbcOpcodes.OP_GET_BY_ID, 3, 0, 2, *u16(sid("content")),
            HbcOpcodes.OP_RET, 2,
        )
        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(sid("BasicCaptionOverlayWrapperForSentOverlayItem"), sentCaptionCode, frameSize = 26, readCacheCount = 2),
                SyntheticFunction(sid("getBodyText"), getBodyTextCode, frameSize = 16, readCacheCount = 3),
            ),
        )
        val result = HermesPatcher.patch(bundle, HermesMutation.CopyText())
        assertEquals(2, result.appliedSites.size)
        assertTrue(result.appliedSites.any { it.label.endsWith(":BasicCaptionOverlayWrapperForSentOverlayItem") })
        assertTrue(result.appliedSites.any { it.label.endsWith(":getBodyText") })
        HbcTestFixtures.assertValidSha1Footer(result.bytes)
    }

    @Test
    fun `CopyText rewrites sent caption wrapper passively, leaves DynamicAnimatedText untouched, and composes with UnlimitedCaptions`() {
        val bundle = HbcTestFixtures.readRealBundleIfAvailable() ?: return
        val origDoc = HbcDocument.parse(bundle)
        val dynNameId = origDoc.resolveStringIds(setOf("DynamicAnimatedText")).getValue("DynamicAnimatedText")
        origDoc.indexWantedFunctions(setOf(dynNameId))
        val origDynFn = origDoc.functionsNamed(dynNameId).single()

        // Order A: UnlockUnlimitedCaptions -> CopyText
        val resultA = HermesPatcher.patch(
            bundle,
            listOf(
                HermesMutation.UnlockUnlimitedCaptions(),
                HermesMutation.CopyText(),
            ),
        )
        val copySitesA = resultA.appliedSites.filter { it.label.startsWith("CopyText") }
        assertEquals(2, copySitesA.size, "Expected 2 CopyText sites (BasicCaptionOverlayWrapperForSentOverlayItem + getBodyText).")
        assertTrue(copySitesA.any { it.label.endsWith(":BasicCaptionOverlayWrapperForSentOverlayItem") })
        assertTrue(copySitesA.any { it.label.endsWith(":getBodyText") })
        val patchedDocA = HbcDocument.parse(resultA.bytes)
        val patchedDynFn = patchedDocA.readFunctionMeta(origDynFn.index)
        assertEquals(origDynFn.codeOffset, patchedDynFn.codeOffset, "DynamicAnimatedText must remain 100% untouched.")
        assertEquals(origDynFn.codeSize, patchedDynFn.codeSize, "DynamicAnimatedText codeSize must remain unchanged.")

        // Order B: CopyText -> UnlockUnlimitedCaptions (commutative composition proof)
        val resultB = HermesPatcher.patch(
            bundle,
            listOf(
                HermesMutation.CopyText(),
                HermesMutation.UnlockUnlimitedCaptions(),
            ),
        )
        val copySitesB = resultB.appliedSites.filter { it.label.startsWith("CopyText") }
        assertEquals(2, copySitesB.size, "CopyText -> UnlockUnlimitedCaptions must also compose cleanly.")
        HbcTestFixtures.assertValidSha1Footer(resultA.bytes)
        HbcTestFixtures.assertValidSha1Footer(resultB.bytes)
    }
}
