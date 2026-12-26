package app.godusopp.patches.websankul

import app.godusopp.patches.websankul.misc.disableUpdatesAndPopupsPatch
import app.godusopp.patches.websankul.screenshots.allowScreenshotsAndRecordingPatch
import app.godusopp.patches.websankul.security.bypassSecurityChecksPatch
import app.godusopp.patches.websankul.shared.Constants
import app.godusopp.patches.websankul.shared.FLAG_SECURE
import app.godusopp.patches.websankul.shared.stripFlagSecureWindowCalls
import app.godusopp.patches.websankul.watermarks.hideWatermarksPatch
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21s
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WebSankulPatchesTest {

    @Test
    fun allWebSankulPatchesMatchTargetMetadata() {
        val patches = listOf(
            allowScreenshotsAndRecordingPatch,
            hideWatermarksPatch,
            bypassSecurityChecksPatch,
            disableUpdatesAndPopupsPatch,
        )

        assertEquals(4, patches.distinctBy { it.name }.size)

        patches.forEach { p ->
            assertTrue(p.default)
            val compat = p.compatibility.orEmpty().single()
            assertEquals(Constants.COMPATIBILITY_WEBSANKUL.packageName, compat.packageName)
            assertEquals("co.nick.uzlji", compat.packageName)
            assertEquals(ApkFileType.APK, compat.apkFileType)
            assertEquals(FormFactor.MOBILE, compat.formFactor)
            assertTrue(compat.targets.any { it.version == "3.7.10" && it.minSdk == 24 })
        }
    }

    @Test
    fun stripFlagSecureOnlyNopsFlagSecureAndPreservesOtherWindowFlags() {
        val setFlagsRef = ImmutableMethodReference(
            "Landroid/view/Window;",
            "setFlags",
            listOf("I", "I"),
            "V",
        )
        val clearFlagsRef = ImmutableMethodReference(
            "Landroid/view/Window;",
            "clearFlags",
            listOf("I"),
            "V",
        )

        val method = MutableMethod(
            ImmutableMethod(
                "Lcom/appx/core/activity/TestScreen;",
                "onCreate",
                listOf(ImmutableMethodParameter("Landroid/view/Window;", null, null)),
                "V",
                AccessFlags.PROTECTED.value,
                null,
                null,
                ImmutableMethodImplementation(
                    4,
                    listOf(
                        ImmutableInstruction21s(Opcode.CONST_16, 0, FLAG_SECURE),
                        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 3, 0, 0, 0, 0, setFlagsRef),
                        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 3, 0, 0, 0, 0, clearFlagsRef),
                        ImmutableInstruction21s(Opcode.CONST_16, 1, 1024),
                        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 3, 1, 1, 0, 0, setFlagsRef),
                        ImmutableInstruction10x(Opcode.RETURN_VOID),
                    ),
                    null,
                    null,
                ),
            ),
        )

        val stripped = method.stripFlagSecureWindowCalls()
        assertEquals(1, stripped)

        val insns = method.implementation!!.instructions
        assertEquals(Opcode.NOP, insns[1].opcode)
        assertEquals(Opcode.INVOKE_VIRTUAL, insns[2].opcode) // clearFlags(8192) preserved
        assertEquals(Opcode.INVOKE_VIRTUAL, insns[4].opcode) // setFlags(1024, 1024) preserved
    }
}
