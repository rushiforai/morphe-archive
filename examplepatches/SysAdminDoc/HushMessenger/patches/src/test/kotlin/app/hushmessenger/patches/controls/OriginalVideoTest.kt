package app.hushmessenger.patches.controls

import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import kotlin.test.AfterTest
import kotlin.test.Test
import app.morphe.patcher.patch.PatchException
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag
import app.hushmessenger.patches.StockFixtureCache

/** 591's size check before a re-encode, with its registers: the size is read first and moved above v15. */
internal val VIDEO_TRANSCODE_BODY = """
    const-string v0, "$VIDEO_PASSTHROUGH_MARK"
    iget-wide v2, v10, LX/e4V;->A09:J
    move-wide/from16 v16, v2
    if-lez v5, :other_checks
    int-to-long v3, v15
    iget-wide v11, v10, LX/e4V;->A08:J
    mul-long/2addr v3, v11
    const-wide/16 v11, 8000
    div-long/2addr v3, v11
    move v11, v5
    mul-int/lit16 v11, v11, 1000
    int-to-long v11, v11
    add-long/2addr v3, v11
    cmp-long v11, v16, v3
    if-ltz v11, :keep
    goto :encode
    :other_checks
    return-void
    :keep
    const/4 v4, 0x0
    return-void
    :encode
    return-void
""".trimIndent()

private fun Method.code() = implementation!!.instructions.toList()
private fun Method.strings() = code().mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }

/**
 * The size is copied over the used-up limit, the compare result goes through the helper with it, and every stock
 * instruction stays in place. [target] is where the stock branch landed before the edit.
 */
private fun assertPassthroughHook(before: List<Instruction>, target: Int, after: List<Instruction>, site: Int, message: String) {
    val cmp = before[site] as ThreeRegisterInstruction
    assertEquals(Opcode.CMP_LONG, before[site].opcode, message)
    assertEquals(Opcode.MOVE_WIDE_FROM16, after[site + 1].opcode, message)
    val copy = after[site + 1] as TwoRegisterInstruction
    assertEquals(listOf(cmp.registerC, cmp.registerB), listOf(copy.registerA, copy.registerB), message)
    val call = after[site + 2] as FiveRegisterInstruction
    assertEquals("$SETTINGS->videoPassthrough(IJ)I", (call as ReferenceInstruction).reference.toString(), message)
    assertEquals(Opcode.INVOKE_STATIC, after[site + 2].opcode, message)
    // The helper takes the compare's own result and the size, and its answer goes back into the result.
    assertEquals(listOf(cmp.registerA, cmp.registerC, cmp.registerC + 1), listOf(call.registerC, call.registerD, call.registerE), message)
    assertEquals(Opcode.MOVE_RESULT, after[site + 3].opcode, message)
    assertEquals(cmp.registerA, (after[site + 3] as OneRegisterInstruction).registerA, message)
    assertEquals(before, after.filterIndexed { i, _ -> i !in site + 1..site + 3 }, message)
    assertEquals(Opcode.IF_LTZ, after[site + 4].opcode, message)
    assertTrue(target >= 0, message)
    assertEquals(if (target > site) target + 3 else target, after.branchTarget(site + 4), message)
}

class OriginalVideoTest {
    @AfterTest fun reset() { activeProfile = SYNTHETIC_PROFILE }

    private fun transcoder(body: String) = listOf(fixtureClass(MEDIA_TRANSCODER, listOf(fixtureMethod(VIDEO_TRANSCODE, body, registers = 24))))

    private fun changed(old: String, new: String): String {
        val replaced = VIDEO_TRANSCODE_BODY.replace(old, new)
        assertTrue(replaced != VIDEO_TRANSCODE_BODY, "A lookalike that changes nothing proves nothing: $old")
        return replaced
    }

    @Test fun theSizeCheckAsksTheSwitchAndKeepsEveryStockInstruction() {
        val inPlace = changed("iget-wide v2, v10, LX/e4V;->A09:J\nmove-wide/from16 v16, v2", "iget-wide v7, v10, LX/e4V;->A09:J")
            .replace("cmp-long v11, v16, v3", "cmp-long v11, v7, v3")
        for (body in listOf(VIDEO_TRANSCODE_BODY, inPlace)) {
            val found = mirroredControls(transcoder(body))
            validateControls(found, setOf(ORIGINAL_VIDEO))
            val method = found.getValue(ORIGINAL_VIDEO).single() as MutableMethod
            val before = method.code()
            val site = before.indexOfFirst { it.opcode == Opcode.CMP_LONG }
            val target = before.branchTarget(site + 1)
            injectControl(ORIGINAL_VIDEO, mapOf(ORIGINAL_VIDEO to listOf(method)))
            assertPassthroughHook(before, target, method.code(), site, "fixture at $site")
        }
    }

    @Test fun anyOtherSizeCheckIsRefused() {
        val cases = mapOf(
            "another margin" to changed("mul-int/lit16 v11, v11, 1000", "mul-int/lit16 v11, v11, 1001"),
            "a flipped branch" to changed("if-ltz v11, :keep", "if-gez v11, :keep"),
            "a margin added from another pair" to changed("add-long/2addr v3, v11", "add-long/2addr v3, v13"),
            "another divisor" to changed("const-wide/16 v11, 8000", "const-wide/16 v11, 8192"),
            "a size written twice" to changed("if-lez v5, :other_checks\n", "if-lez v5, :other_checks\nif-eqz v0, :same\nconst-wide/16 v16, 0x0\n:same\n"),
            "half the size written over" to changed("int-to-long v3, v15", "const/16 v17, 0x0\nint-to-long v3, v15"),
            "a size that isn't read off the metadata" to changed("iget-wide v2, v10, LX/e4V;->A09:J", "const-wide/16 v2, 0x1"),
            "a size off another class" to changed("iget-wide v2, v10, LX/e4V;->A09:J", "iget-wide v2, v10, LX/dO2;->A09:J"),
            "the duration compared with itself" to changed("LX/e4V;->A09:J", "LX/e4V;->A08:J"),
            "other metadata by the time the duration is read" to changed("int-to-long v3, v15", "const/4 v10, 0x0\nint-to-long v3, v15"),
            "a limit something reads again" to changed(":encode\nreturn-void", ":encode\nlong-to-int v0, v3\nreturn-void"),
            "a way in past the compare" to changed("if-ltz v11, :keep", ":late\nif-ltz v11, :keep").replace(":other_checks\nreturn-void", ":other_checks\ngoto :late"),
        )
        for ((case, body) in cases) {
            assertFailsWith<PatchException>(case) { fixtureMethod(VIDEO_TRANSCODE, body, registers = 24).videoPassthroughSite() }
            // The worker is found by its id, so the refusal has to come before the first edit. CompatReport refuses it up front.
            val worker = mirroredControls(transcoder(body)).getValue(ORIGINAL_VIDEO).single() as MutableMethod
            val before = worker.code()
            assertFailsWith<PatchException>(case) { injectControl(ORIGINAL_VIDEO, mapOf(ORIGINAL_VIDEO to listOf(worker))) }
            assertEquals(before, worker.code(), case)
        }
    }

    @Tag("native") @Test fun everySupportedBuildHooksItsOneVideoSizeCheck() {
        val apks = stockApksByProfile()
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val transcoder = StockFixtureCache.classes(apk).single { it.type == MEDIA_TRANSCODER }
            val workers = transcoder.methods.filter { it.isVideoTranscode(it.strings()) }
            validateControls(mapOf(ORIGINAL_VIDEO to workers), setOf(ORIGINAL_VIDEO))
            val method = MutableMethod(workers.single())
            val before = method.code()
            val site = method.videoPassthroughSite()
            val target = before.branchTarget(site + 1)
            method.injectOriginalVideo()
            assertPassthroughHook(before, target, method.code(), site, code)
        }
    }
}
