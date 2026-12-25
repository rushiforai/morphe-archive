package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.recordedHooks
import app.hushmessenger.patches.stockApksByProfile
import app.hushmessenger.tools.recordableHooks
import org.junit.jupiter.api.Tag

private const val PHOTO_RESIZER = "Lfixture/PhotoResizer;"
internal const val SYNTHETIC_STRIP_PHOTO_DETAILS =
    "$PHOTO_RESIZER->G93(Lcom/facebook/auth/usersession/FbUserSession;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/Object;"

/**
 * The resizer's tag copy cut down: the copy logged, the copy's tags opened, the orientation written unless there's
 * nothing to write, and the save both ways land on.
 */
internal val PHOTO_DETAILS_SAVE_BODY = """
    const-string v0, "copyExif from "
    new-instance v1, Landroid/media/ExifInterface;
    invoke-direct {v1, p3}, Landroid/media/ExifInterface;-><init>(Ljava/lang/String;)V
    if-eqz p2, :save
    const-string v2, "Orientation"
    invoke-virtual {v1, v2, p2}, Landroid/media/ExifInterface;->setAttribute(Ljava/lang/String;Ljava/lang/String;)V
    :save
    invoke-virtual {v1}, Landroid/media/ExifInterface;->saveAttributes()V
    const/4 v0, 0x0
    return-object v0
""".trimIndent()

/** getTranscodeConfig with the passthrough size it fills next to the native transcoder's switch, as 590's does. */
internal val PASSTHROUGH_CONFIG_BODY = TRANSCODE_CONFIG_BODY.replaceFirst("sget-object", "const-string v0, \"PASSTHROUGH_THRESHOLD_KB\"\nsget-object")

private fun photoDetailsSaveMethod(body: String = PHOTO_DETAILS_SAVE_BODY, flags: Int = AccessFlags.PUBLIC.value) =
    fixtureMethod(SYNTHETIC_STRIP_PHOTO_DETAILS, body, 8, flags)

internal fun stripPhotoDetailsFixture(method: MutableMethod = photoDetailsSaveMethod()): List<MutableClass> =
    listOf(fixtureClass(PHOTO_RESIZER, listOf(method)))

class StripPhotoDetailsTest {
    @AfterTest fun reset() { activeProfile = SYNTHETIC_PROFILE }

    private fun MutableMethod.code() = implementation!!.instructions.toList()
    private fun reference(at: Int, method: MutableMethod) = (method.code()[at] as? ReferenceInstruction)?.reference?.toString()
    private fun config() = fixtureMethod(TRANSCODE_CONFIG, PASSTHROUGH_CONFIG_BODY, 16)

    @Test fun thePhotosCopyGoesToTheExtensionRightBeforeItsTagsAreSaved() {
        val classes = stripPhotoDetailsFixture()
        assertEquals(listOf(SYNTHETIC_STRIP_PHOTO_DETAILS), findStripPhotoDetails(classes).map { it.hookId() })
        assertEquals(listOf(SYNTHETIC_STRIP_PHOTO_DETAILS), findControls(classes)[STRIP_PHOTO_DETAILS].orEmpty().map { it.hookId() })
        val method = classes.single().methods.single() as MutableMethod
        val before = method.code()
        val save = before.indexOfFirst { (it as? ReferenceInstruction)?.reference?.toString() == "Landroid/media/ExifInterface;->saveAttributes()V" }
        val skip = before.indexOfFirst { it.opcode == Opcode.IF_EQZ }
        assertEquals(save, before.branchTarget(skip))
        injectControl("strip_photo_details", mapOf(STRIP_PHOTO_DETAILS to listOf(method)))
        val code = method.code()
        assertEquals(before.size + 1, code.size)
        val call = code[save] as RegisterRangeInstruction
        assertEquals(Opcode.INVOKE_STATIC_RANGE, call.opcode)
        assertEquals(PHOTO_DETAILS_SCRUB, reference(save, method))
        assertEquals(1, call.startRegister)
        assertEquals(1, call.registerCount)
        assertEquals("Landroid/media/ExifInterface;->saveAttributes()V", reference(save + 1, method))
        // The jump past the orientation lands on the call, so a copy with nothing to write is cleaned too.
        assertEquals(save, code.branchTarget(skip))
        assertEquals(before.map { it.opcode }, code.filterIndexed { i, _ -> i != save }.map { it.opcode })
        injectControl("strip_photo_details", mapOf(STRIP_PHOTO_DETAILS to listOf(method)))
        assertEquals(code, method.code())
    }

    @Test fun aSaveThatIsntTheResizersTagCopyIsNeitherFoundNorHooked() {
        fun changed(old: String, new: String): MutableMethod {
            assertEquals(1, PHOTO_DETAILS_SAVE_BODY.split(old).size - 1, old)
            return photoDetailsSaveMethod(PHOTO_DETAILS_SAVE_BODY.replace(old, new))
        }
        val cases = mapOf(
            "no copy logged" to changed("copyExif from ", "copyXmp from "),
            "two saves" to changed("const/4 v0, 0x0", "invoke-virtual {v1}, Landroid/media/ExifInterface;->saveAttributes()V\nconst/4 v0, 0x0"),
            "a static copy" to photoDetailsSaveMethod(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value),
        )
        for ((case, method) in cases) {
            val classes = stripPhotoDetailsFixture(method)
            assertEquals(emptyList(), findStripPhotoDetails(classes).map { it.hookId() }, case)
            assertEquals(emptyList(), findControls(classes)[STRIP_PHOTO_DETAILS].orEmpty().map { it.hookId() }, case)
            val before = method.code()
            assertFailsWith<PatchException>(case) { injectControl("strip_photo_details", mapOf(STRIP_PHOTO_DETAILS to listOf(method))) }
            assertEquals(before, method.code(), case)
        }
    }

    /** The config goes to the extension in the return's place, next to Send photos at original quality's call either way round. */
    @Test fun theTranscodeConfigGoesToTheExtensionBeforeItsReturned() {
        val transcoder = listOf(fixtureClass(MEDIA_TRANSCODER, listOf(config())))
        assertEquals(listOf(TRANSCODE_CONFIG), findControls(transcoder)[PHOTO_DETAILS_CONFIG].orEmpty().map { it.hookId() })
        for (originalFirst in listOf(false, true)) {
            val method = config()
            val before = method.code()
            if (originalFirst) method.injectOriginalPhoto()
            injectControl("strip_photo_details", mapOf(PHOTO_DETAILS_CONFIG to listOf(method)))
            if (!originalFirst) method.injectOriginalPhoto()
            val code = method.code()
            assertEquals(before.size + 2, code.size, "original first: $originalFirst")
            val calls = code.indices.filter { (code[it] as? ReferenceInstruction)?.reference?.toString()?.endsWith("->transcodeConfig(Ljava/util/Map;)V") == true }
            assertEquals(2, calls.size)
            assertEquals(1, calls.count { reference(it, method) == PHOTO_DETAILS_CONFIG_CALL })
            for (at in calls) assertEquals(2, (code[at] as RegisterRangeInstruction).startRegister)
            assertEquals(Opcode.RETURN_OBJECT, code.last().opcode)
            assertEquals(2, (code.last() as OneRegisterInstruction).registerA)
            // The branch that skipped the put still lands on the first call, which took over the return's place.
            val skip = code.indexOfFirst { it is OffsetInstruction }
            assertEquals(calls.first(), code.branchTarget(skip))
            val again = method.code()
            injectControl("strip_photo_details", mapOf(PHOTO_DETAILS_CONFIG to listOf(method)))
            assertEquals(again, method.code())
        }
    }

    @Test fun aConfigWithoutThePassthroughSizeIsRefusedBeforeAnyEdit() {
        val cases = mapOf(
            "no passthrough size" to fixtureMethod(TRANSCODE_CONFIG, TRANSCODE_CONFIG_BODY, 16),
            "two returns" to fixtureMethod(TRANSCODE_CONFIG, PASSTHROUGH_CONFIG_BODY.replace("return-object v2", "if-eqz v1, :again\nreturn-object v2\n:again\nreturn-object v2"), 16),
            "another method" to fixtureMethod(TRANSCODE_CONFIG.replace("getTranscodeConfig", "getVideoConfig"), PASSTHROUGH_CONFIG_BODY, 16),
        )
        for ((case, method) in cases) {
            val before = method.code()
            assertFailsWith<PatchException>(case) { injectControl("strip_photo_details", mapOf(PHOTO_DETAILS_CONFIG to listOf(method))) }
            assertEquals(before, method.code(), case)
        }
        // The patch finds the stock config by its id and then refuses it before any edit, and CompatTool doesn't record it.
        val classes = listOf(fixtureClass(MEDIA_TRANSCODER, listOf(fixtureMethod(TRANSCODE_CONFIG, TRANSCODE_CONFIG_BODY, 16))))
        val stock = findControls(classes).getValue(PHOTO_DETAILS_CONFIG).single() as MutableMethod
        assertFailsWith<PatchException> { stock.validateHook(PHOTO_DETAILS_CONFIG) }
        assertEquals(emptySet(), recordableHooks(classes, PHOTO_DETAILS_CONFIG))
    }

    /** Each build's resizer save and transcode config, by the ids the profile records, take their calls. */
    @Tag("native") @Test fun everySupportedBuildHandsOverItsPhotoCopyAndConfig() {
        try {
            for (apk in stockApksByProfile()) {
                val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
                activeProfile = controlProfileFor(code)
                val classes = StockFixtureCache.classes(apk)
                val configId = "Lcom/facebook/msys/mci/transcoder/DefaultMediaTranscoder;->getTranscodeConfig()Ljava/util/Map;"
                val exifSave = "Landroid/media/ExifInterface;->saveAttributes()V"
                val save = MutableMethod(recordedHooks(apk, "strip_photo_details").single())
                val saveId = save.hookId()
                val config = MutableMethod(recordedHooks(apk, "photo_details_config").single { it.hookId() == configId })
                val stockSave = save.implementation!!.instructions.toList()
                val stockConfig = config.implementation!!.instructions.toList()
                val at = stockSave.indices.single { (stockSave[it] as? ReferenceInstruction)?.reference?.toString() == exifSave }
                val exif = (stockSave[at] as FiveRegisterInstruction).registerC
                val landings = stockSave.indices.filter { stockSave[it] is OffsetInstruction && stockSave.branchTarget(it) == at }
                injectControl("strip_photo_details", mapOf("strip_photo_details" to listOf(save), "photo_details_config" to listOf(config)))
                val saved = save.implementation!!.instructions.toList()
                assertEquals(stockSave.size + 1, saved.size, code)
                assertEquals(Opcode.INVOKE_STATIC_RANGE, saved[at].opcode, code)
                assertEquals("Lapp/hushmessenger/extension/PhotoDetails;->scrub(Landroid/media/ExifInterface;)V",
                    (saved[at] as ReferenceInstruction).reference.toString(), code)
                assertEquals(exif, (saved[at] as RegisterRangeInstruction).startRegister, code)
                assertEquals(1, (saved[at] as RegisterRangeInstruction).registerCount, code)
                assertEquals(exifSave, (saved[at + 1] as ReferenceInstruction).reference.toString(), code)
                for (from in landings) assertEquals(at, saved.branchTarget(from), code)
                val configured = config.implementation!!.instructions.toList()
                assertEquals(stockConfig.size + 1, configured.size, code)
                // The one return needn't be the last instruction: a branch can jump back to it from code placed after it.
                val ret = stockConfig.indices.single { stockConfig[it].opcode == Opcode.RETURN_OBJECT }
                val call = configured[ret]
                assertEquals("Lapp/hushmessenger/extension/PhotoDetails;->transcodeConfig(Ljava/util/Map;)V",
                    (call as ReferenceInstruction).reference.toString(), code)
                assertEquals((stockConfig[ret] as OneRegisterInstruction).registerA,
                    (call as RegisterRangeInstruction).startRegister, code)
                assertEquals(Opcode.RETURN_OBJECT, configured[ret + 1].opcode, code)
                assertEquals(setOf(saveId), activeProfile.hooks["strip_photo_details"], code)
                assertEquals(setOf(configId), activeProfile.hooks["photo_details_config"], code)
                assertEquals(listOf(saveId), findStripPhotoDetails(classes).map { it.hookId() }, code)
            }
        } finally {
            activeProfile = SYNTHETIC_PROFILE
        }
    }
}
