package dev.jason.gboardpatches.patches.gboard.features.zhuyintraditionalsimplifiedtoggle

import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.repoText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardZhuyinTraditionalSimplifiedTogglePatchShapeTest {
    @Test
    fun `softkey gesture and popup use exact generated 1853 descriptors`() {
        assertEquals("Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->s(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;J)Z", GboardVersionBindings.softKeyBind.reference)
        assertEquals("Lqil;->f(Lqin;Lqae;Lqbc;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;JZZIZJI)V", GboardVersionBindings.gestureDispatch.reference)
        assertEquals("Lqil;->n:Lqij;", GboardVersionBindings.gestureStockDelegateField.reference)
        assertEquals("Lqij;->o(Lqin;Lqae;Lqbc;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;JZZIZJI)V", GboardVersionBindings.gestureStockDispatch.reference)
        assertEquals("Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->b(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Landroid/view/View;FFLcom/google/android/libraries/inputmethod/metadata/ActionDef;[IZ)Lqbc;", GboardVersionBindings.zhuyinTogglePopupAction.reference)
    }

    @Test
    fun `softkey delegates copy incoming metadata and track the bound view`() {
        val source = repoText(SOFTKEY_PATH)
        assertTrue(source.contains("GboardSoftKeyFamilyFeature.ZHUYIN_TOGGLE"))
        assertTrue(source.contains("gboardSoftKeyFamilyFeaturePatch"))
        assertFalse(source.contains("addInstructions"))
        assertTrue(ZHUYIN_TOGGLE_PATCH_INCOMING_METADATA_DELEGATE.contains("move-result-object p1"))
        assertTrue(ZHUYIN_TOGGLE_PATCH_INCOMING_METADATA_DELEGATE.contains("check-cast p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;"))
    }

    @Test
    fun `dedicated popup patch owns no gesture helper behavior`() {
        val source = repoText(RUNTIME_PATH)
        listOf("gboardZhuyinTraditionalSimplifiedTogglePopupPatch", "applyZhuyinTogglePopupActionPatch", "MutableClass(ownerClass)").forEach { assertTrue(source.contains(it)) }
        listOf("ZHUYIN_TRADITIONAL_SIMPLIFIED_TOGGLE_RUNTIME_MAYBE_TOGGLE", "jasondevDispatchOrToggle", "Lqij;->o(").forEach { assertFalse(source.contains(it)) }
    }

    @Test
    fun `popup patches exact 1853 action before stock and has no old z path`() {
        val source = repoText(RUNTIME_PATH)
        listOf("GboardVersionBindings.zhuyinTogglePopupAction", "ZHUYIN_TRADITIONAL_SIMPLIFIED_TOGGLE_RUNTIME_PATCH_POPUP_ACTION", "PopupRegisterLayout.fromBinding()", "dependsOn(gboardPatchesExtensionCarrierPatch)")
            .forEach { assertTrue(source.contains(it)) }
        listOf("move-result-object p5", "check-cast p5, Lotk;", "SoftKeyboardView;->z", "name = \"z\"", "jasondevPatchTogglePopupMetadata")
            .forEach { assertFalse(source.contains(it)) }
    }

    @Test
    fun `toggle production sources contain no legacy 17010 descriptors or ids`() {
        val combined = repoText(SOFTKEY_PATH) + repoText(RUNTIME_PATH)
        listOf("Loaa;", "Loql;", "Lnzv;", "Lnxj;", "Lnxi;", "Lnye;", "Lnxl;", "Lnyf;", "0x7f0b23fd", "0x7f140969", "Lofi;", "Lofk;")
            .forEach { assertFalse("Found stale toggle token $it", combined.contains(it)) }
        val legacyOwner = Regex("""\b[A-Za-z_][A-Za-z0-9_]*\b""").findAll(combined).map { it.value }.firstOrNull { it.contains("ofi", ignoreCase = true) }
        assertTrue("Found active legacy owner identifier $legacyOwner", legacyOwner == null)
    }

    @Test
    fun `public patch keeps slide dependency with independent toggle contributions`() {
        val registry = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardPatchRegistry.kt")
        val wiring = repoText("patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/registry/GboardContributionWiring.kt")
        val patchStart = registry.indexOf("val gboardZhuyinQuickTraditionalSimplifiedTogglePatch")
        val patchEnd = registry.indexOf("val gboardCustomSymbolsPatch", patchStart)
        assertTrue(patchStart >= 0 && patchEnd > patchStart)
        val block = registry.substring(patchStart, patchEnd)
        assertTrue(block.contains("gboardZhuyinSlideInputPatch"))
        assertFalse(block.contains("gboardTopRowSwipeGesturePatch"))
        listOf("gboardZhuyinTraditionalSimplifiedToggleGesturePatch", "gboardZhuyinTraditionalSimplifiedToggleSoftKeyPatch", "gboardZhuyinTraditionalSimplifiedTogglePopupPatch")
            .forEach { assertTrue(wiring.contains(it)) }
    }

    private companion object {
        const val BASE = "patches/src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/zhuyintraditionalsimplifiedtoggle/"
        const val SOFTKEY_PATH = "${BASE}GboardZhuyinTraditionalSimplifiedToggleSoftKeyPatch.kt"
        const val RUNTIME_PATH = "${BASE}GboardZhuyinTraditionalSimplifiedToggleRuntimePatch.kt"
    }
}
