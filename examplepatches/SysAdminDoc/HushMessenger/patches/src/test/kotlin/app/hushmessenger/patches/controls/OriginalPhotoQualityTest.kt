package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.recordedHooks
import app.hushmessenger.patches.stockApksByProfile
import org.junit.jupiter.api.Tag

/** getImageTranscodeQuality's HD branch cut down: Messenger's answer, the floor on it, and the return of the larger. */
internal val IMAGE_QUALITY_BODY = """
    const/16 v0, 0x46
    const/16 v1, 0x5a
    invoke-static {v0, v1}, Ljava/lang/Math;->max(II)I
    move-result v0
    return v0
""".trimIndent()

/** 590's register count: the bitmap and the extras are v11 and v12, so the call fits four bits. */
internal const val IMAGE_QUALITY_REGISTERS = 13

class OriginalPhotoQualityTest {
    @AfterTest fun reset() { activeProfile = SYNTHETIC_PROFILE }

    private fun MutableMethod.code() = implementation!!.instructions.toList()
    private fun quality(body: String = IMAGE_QUALITY_BODY, registers: Int = IMAGE_QUALITY_REGISTERS) =
        fixtureMethod(IMAGE_TRANSCODE_QUALITY, body, registers)

    @Test fun theHdAnswerGoesThroughTheExtensionOnItsWayOut() {
        val method = quality()
        val before = method.code()
        injectControl("original_photo", mapOf("original_photo" to listOf(method)))
        val code = method.code()
        val at = before.lastIndex
        assertEquals(before.size + 2, code.size)
        assertEquals(before.dropLast(1), code.take(at))
        val call = code[at] as FiveRegisterInstruction
        assertEquals(Opcode.INVOKE_STATIC, call.opcode)
        assertEquals(TRANSCODE_QUALITY_CALL, (call as ReferenceInstruction).reference.toString())
        assertEquals(listOf(0, 11, 12), listOf(call.registerC, call.registerD, call.registerE).take(call.registerCount))
        assertEquals(Opcode.MOVE_RESULT, code[at + 1].opcode)
        assertEquals(0, (code[at + 1] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.RETURN, code[at + 2].opcode)
        assertEquals(0, (code[at + 2] as OneRegisterInstruction).registerA)
        // A second pass changes nothing.
        injectControl("original_photo", mapOf("original_photo" to listOf(method)))
        assertEquals(code, method.code())
    }

    @Test fun anAnswerThatIsntShapedLikeTheHdFloorIsRefusedBeforeAnyEdit() {
        fun changed(old: String, new: String): String {
            assertEquals(1, IMAGE_QUALITY_BODY.split(old).size - 1, old)
            return IMAGE_QUALITY_BODY.replace(old, new)
        }
        val cases = mapOf(
            "another call before the return" to quality(changed("Ljava/lang/Math;->max(II)I", "Ljava/lang/Math;->min(II)I")),
            "the answer in another register" to quality(changed("return v0", "return v1")),
            "something jumps onto the return" to quality(changed("move-result v0\nreturn v0", "move-result v0\nif-eqz v1, :out\n:out\nreturn v0")),
            "the bitmap written over" to quality(changed("const/16 v1, 0x5a", "const/16 v11, 0x5a")),
            "the extras past v15" to quality(registers = 22),
        )
        for ((case, method) in cases) {
            val before = method.code()
            assertFailsWith<PatchException>(case) { injectControl("original_photo", mapOf("original_photo" to listOf(method))) }
            assertEquals(before, method.code(), case)
        }
    }

    /** Each build's transcoder, by the id the profile records, routes its HD answer through the extension before returning it. */
    @Tag("native") @Test fun everySupportedBuildHandsItsPhotoQualityOver() {
        try {
            for (apk in stockApksByProfile()) {
                val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
                activeProfile = controlProfileFor(code)
                val id = "Lcom/facebook/msys/mci/transcoder/DefaultMediaTranscoder;->getImageTranscodeQuality(Landroid/graphics/Bitmap;Ljava/util/Map;)I"
                assertEquals(true, activeProfile.hooks["original_photo"]?.contains(id), code)
                val method = MutableMethod(recordedHooks(apk, "original_photo").single { it.hookId() == id })
                val before = method.implementation!!.instructions.toList()
                val answer = (before.last() as OneRegisterInstruction).registerA
                injectControl("original_photo", mapOf("original_photo" to listOf(method)))
                val after = method.implementation!!.instructions.toList()
                val at = before.lastIndex
                assertEquals(before.size + 2, after.size, code)
                assertEquals(before.dropLast(1).map { it.opcode }, after.take(at).map { it.opcode }, code)
                val call = after[at] as FiveRegisterInstruction
                assertEquals(Opcode.INVOKE_STATIC, call.opcode, code)
                assertEquals("Lapp/hushmessenger/extension/OriginalPhoto;->transcodeQuality(ILandroid/graphics/Bitmap;Ljava/util/Map;)I",
                    (call as ReferenceInstruction).reference.toString(), code)
                assertEquals(listOf(answer, method.parameterRegister(1), method.parameterRegister(2)),
                    listOf(call.registerC, call.registerD, call.registerE).take(call.registerCount), code)
                assertEquals(Opcode.MOVE_RESULT, after[at + 1].opcode, code)
                assertEquals(answer, (after[at + 1] as OneRegisterInstruction).registerA, code)
                assertEquals(Opcode.RETURN, after[at + 2].opcode, code)
            }
        } finally {
            activeProfile = SYNTHETIC_PROFILE
        }
    }
}
