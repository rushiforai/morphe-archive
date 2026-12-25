package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.recordedHooks
import app.hushmessenger.patches.stockApksByProfile
import app.hushmessenger.tools.recordableHooks
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag

/** The class holding the gallery send mediaCaptionGalleryFixture builds, the composer's bus and its text holder. */
private const val GALLERY_HOST = "LX/Q8g;"
private const val GALLERY_BUS = "LX/Q8b;"
private const val GALLERY_HOLDER = "LX/Q8t;"
internal const val SYNTHETIC_MEDIA_CAPTION_GALLERY = "$GALLERY_HOST->A05($GALLERY_BUS${GALLERY_HOLDER}Ljava/util/List;Z)V"
private const val GALLERY_LISTER = "LX/Q8r;->A00(Ljava/util/List;Z)Lcom/google/common/collect/ImmutableList;"
private const val GALLERY_TRIM = "LX/Q8d;->A0b(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;"
private const val GALLERY_MEDIA_SEND = "LX/Q8m;->A00(${GALLERY_BUS}Ljava/util/List;)V"
private const val GALLERY_TEXT_SEND = "$GALLERY_HOST->A0E(${GALLERY_BUS}Ljava/lang/CharSequence;)V"
private const val GALLERY_POST = "LX/Q8q;->A03($GALLERY_BUS$COMPOSER_EVENT)V"
private const val GALLERY_CLEAR = "Lcom/facebook/xapp/messaging/composer/text/event/ClearTextEvent;"
private const val GALLERY_HELPER_CALL =
    "$GALLERY_HOST->$MEDIA_CAPTION_GALLERY_HELPER(${GALLERY_BUS}Ljava/util/List;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;"

private const val GALLERY_READ = "invoke-interface {v9}, $GALLERY_HOLDER->getText()Ljava/lang/CharSequence;"
private const val GALLERY_TRIM_CALL = "invoke-static {v0}, $GALLERY_TRIM"
private const val GALLERY_LENGTH = "invoke-interface {v6}, Ljava/lang/CharSequence;->length()I"
private const val GALLERY_FLAG = "const/4 v4, 0x1"
private const val GALLERY_TEXT_CALL = "invoke-static {v8, v1}, $GALLERY_TEXT_SEND"

/**
 * The gallery send as 591 writes it (`LX/Pql;->A05`), cut down to the words: the media list, the box read and trimmed,
 * the media send and then the words after it (12 registers, p0 the bus is v8, p1 the text holder v9, p2 the picks v10).
 */
private val GALLERY_BODY = """
    invoke-static {v10, v11}, $GALLERY_LISTER
    move-result-object v7
    $GALLERY_READ
    move-result-object v0
    $GALLERY_TRIM_CALL
    move-result-object v6
    $GALLERY_LENGTH
    move-result v0
    $GALLERY_FLAG
    invoke-static {v8, v7}, $GALLERY_MEDIA_SEND
    if-eqz v0, :done
    const/4 v1, 0x0
    $GALLERY_TEXT_CALL
    sget-object v1, $GALLERY_CLEAR->A00:$GALLERY_CLEAR
    invoke-static {v8, v1}, $GALLERY_POST
    :done
    return-void
""".trimIndent()

private fun gallerySend(body: String = GALLERY_BODY) =
    fixtureMethod(SYNTHETIC_MEDIA_CAPTION_GALLERY, body, 12, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)

private fun galleryTextEvent(): MutableClass = fixtureClass(SEND_TEXT_EVENT, listOf(
    fixtureMethod(SEND_TEXT_EVENT_INIT, "return-void", 9, AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value)))

/**
 * The msys composer's gallery send (#195) and the composer's SendTextEvent. The complete discovery fixture leaves the
 * event out, since mediaCaptionChipFixture brings it.
 */
internal fun mediaCaptionGalleryFixture(send: Method? = gallerySend(), event: MutableClass? = galleryTextEvent()): List<MutableClass> =
    listOfNotNull(fixtureClass(GALLERY_HOST, listOfNotNull(send)), event)

/** [body] with the first [from] swapped for [to], checked to change something. */
private fun galleryBody(from: String, to: String) = GALLERY_BODY.replaceFirst(from, to).also { check(it != GALLERY_BODY) { "no $from" } }

private fun Method.galleryCode() = implementation!!.instructions.toList()

private fun Instruction.galleryCalled() = ((this as? ReferenceInstruction)?.reference as? MethodReference)
    ?.let { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" }

private fun Instruction.galleryRegisters(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> error("not a call: $opcode")
}

class MediaCaptionGalleryTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    private fun found(classes: List<MutableClass>) = findControls(classes).getValue(MEDIA_CAPTION_GALLERY).map { it.hookId() }.toSet()

    private fun sendOf(classes: List<MutableClass>) = classes.single { it.type == GALLERY_HOST }.methods.single() as MutableMethod

    @Test fun theGallerySendIsFoundAndRecorded() {
        val classes = mediaCaptionGalleryFixture()
        assertEquals(setOf(SYNTHETIC_MEDIA_CAPTION_GALLERY), found(classes))
        assertEquals(setOf(SYNTHETIC_MEDIA_CAPTION_GALLERY), recordableHooks(classes, MEDIA_CAPTION_GALLERY))
        validateControls(findControls(classes), setOf(MEDIA_CAPTION_GALLERY))
        // Right after the trim (index 6), the words in v6, the bus p0 (v8), the picks' list in v7, v0 and v4 written
        // before they're read, and the send's own post.
        val site = assertNotNull(sendOf(classes).mediaCaptionGallerySite())
        assertEquals(listOf(6, 6, 8, 7), listOf(site.at, site.text, site.bus, site.media))
        assertEquals(0 to 4, site.scratch)
        assertEquals(listOf(GALLERY_BUS, GALLERY_POST), listOf(site.busType, site.post))
    }

    @Test fun aSendThatNoLongerReadsLikeThatIsLeftAlone() {
        val cases = mapOf(
            "no SendTextEvent" to mediaCaptionGalleryFixture(event = null),
            "a second read of the box" to mediaCaptionGalleryFixture(gallerySend(galleryBody(":done\nreturn-void",
                ":done\n$GALLERY_READ\nmove-result-object v0\nreturn-void"))),
            "no static trim" to mediaCaptionGalleryFixture(gallerySend(galleryBody(GALLERY_TRIM_CALL,
                "invoke-interface {v0, v4, v4}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;"))),
            "no media list before the read" to mediaCaptionGalleryFixture(gallerySend(galleryBody(GALLERY_LISTER,
                "LX/Q8r;->A00(Ljava/util/List;Z)Ljava/lang/Object;"))),
            "the bus written before the hook" to mediaCaptionGalleryFixture(gallerySend("const/4 v8, 0x0\n$GALLERY_BODY")),
            "two posts" to mediaCaptionGalleryFixture(gallerySend(galleryBody(GALLERY_TEXT_CALL,
                "$GALLERY_TEXT_CALL\ninvoke-static {v8, v1}, LX/Q8s;->A03($GALLERY_BUS$COMPOSER_EVENT)V"))),
            "no free register after the trim" to mediaCaptionGalleryFixture(gallerySend(galleryBody(GALLERY_FLAG, "move v4, v0"))),
            "a branch onto the hook" to mediaCaptionGalleryFixture(gallerySend(galleryBody(GALLERY_LENGTH, ":trimmed\n$GALLERY_LENGTH")
                .replaceFirst(GALLERY_TEXT_CALL, "$GALLERY_TEXT_CALL\nif-nez v1, :trimmed"))),
        )
        for ((case, classes) in cases) {
            assertTrue(found(classes).isEmpty(), case)
            assertTrue(recordableHooks(classes, MEDIA_CAPTION_GALLERY).isEmpty(), case)
            assertFailsWith<PatchException>(case) { validateControls(findControls(classes), setOf(MEDIA_CAPTION_GALLERY)) }
        }
    }

    // #195: a photo picked in the gallery tray went out with the words under it, or after the upload.
    @Test fun theHookGoesRightAfterTheTrimAndTheWordsComeBackFromTheHelper() {
        val send = sendOf(mediaCaptionGalleryFixture())
        val before = send.galleryCode()
        injectControl(MEDIA_CAPTION, mapOf(MEDIA_CAPTION_GALLERY to listOf(send)))
        val code = send.galleryCode()
        assertEquals(before.size + 4, code.size)
        assertEquals(listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_FROM16, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT),
            code.subList(6, 10).map { it.opcode })
        // The bus (v8) into v0 and the picks (v7) into v4, both written again before the send reads them.
        assertEquals(listOf(0, 8, 4, 7), code.subList(6, 8).flatMap { (it as TwoRegisterInstruction).let { i -> listOf(i.registerA, i.registerB) } })
        assertEquals(GALLERY_HELPER_CALL, code[8].galleryCalled())
        assertEquals(listOf(0, 4, 6), code[8].galleryRegisters())
        assertEquals(6, (code[9] as OneRegisterInstruction).registerA)
        // Ahead of the media send and of the length the send asks of the words, so an empty answer reads as nothing typed.
        assertEquals(GALLERY_MEDIA_SEND, code[13].galleryCalled())
        assertEquals("Ljava/lang/CharSequence;->length()I", code[10].galleryCalled())
        assertEquals(listOf(6), code[10].galleryRegisters())
        assertStockKept(before, code.take(6) + code.drop(10), "gallery send")
        val skip = code.indexOfFirst { it.opcode == Opcode.IF_EQZ }
        assertTrue(code[(code[skip] as BuilderOffsetInstruction).target.location.index].opcode == Opcode.RETURN_VOID)
        assertTrue(send.gallerySendHooked())
    }

    @Test fun theHelperPostsWhatTheSendButtonPostsAndAnswersEmptyWords() {
        val site = assertNotNull(gallerySend().mediaCaptionGallerySite())
        val helper = mediaCaptionGalleryHelper(GALLERY_HOST, site)
        assertEquals(GALLERY_HELPER_CALL, helper.hookId())
        assertTrue(AccessFlags.STATIC.isSet(helper.accessFlags))
        assertEquals(12, helper.implementation!!.registerCount)
        val code = helper.galleryCode()
        assertEquals(listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_WIDE, Opcode.CONST_16,
            Opcode.CONST_4, Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT, Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT_RANGE,
            Opcode.INVOKE_STATIC, Opcode.CONST_STRING, Opcode.RETURN_OBJECT, Opcode.RETURN_OBJECT), code.map { it.opcode })
        // The extension gets the picks (p1, v10) and the words (p2, v11).
        assertEquals(GALLERY_SENDING_CALL, code[0].galleryCalled())
        assertEquals(listOf(10, 11), code[0].galleryRegisters())
        assertEquals(0, (code[1] as OneRegisterInstruction).registerA)
        assertTrue(code[(code[2] as BuilderOffsetInstruction).target.location.index] === code[15])
        // The send button's event: no text of its own, its defaults and the time, posted on the bus (p0, v9).
        assertEquals("Ljava/lang/System;->nanoTime()J", code[3].galleryCalled())
        assertEquals(7, (code[4] as OneRegisterInstruction).registerA)
        assertEquals(listOf(6, SEND_BUTTON_DEFAULTS), listOf((code[5] as OneRegisterInstruction).registerA, (code[5] as NarrowLiteralInstruction).narrowLiteral))
        assertEquals(SEND_TEXT_EVENT_INIT, code[11].galleryCalled())
        assertEquals((1..8).toList(), code[11].galleryRegisters())
        assertEquals(GALLERY_POST, code[12].galleryCalled())
        assertEquals(listOf(9, 1), code[12].galleryRegisters())
        // Empty words after the post, the words as they came otherwise.
        assertEquals("", ((code[13] as ReferenceInstruction).reference as StringReference).string)
        assertEquals(listOf(0, 0), listOf((code[13] as OneRegisterInstruction).registerA, (code[14] as OneRegisterInstruction).registerA))
        assertEquals(11, (code[15] as OneRegisterInstruction).registerA)
    }

    @Test fun aSecondPassLeavesTheHookAlone() {
        val send = gallerySend()
        send.injectMediaCaptionGallery()
        val hooked = send.galleryCode()
        send.validateHook(MEDIA_CAPTION_GALLERY)
        send.injectMediaCaptionGallery()
        assertEquals(hooked, send.galleryCode())
        assertEquals(1, send.galleryCode().count { it.galleryCalled() == GALLERY_HELPER_CALL })
    }

    @Tag("native") @Test fun everySupportedBuildsGallerySendTakesTheHookRightAfterItsTrim() {
        try {
            for (apk in stockApksByProfile()) {
                val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
                activeProfile = controlProfileFor(code)
                val classes = StockFixtureCache.classes(apk)
                val method = MutableMethod(recordedHooks(apk, MEDIA_CAPTION_GALLERY).single())
                val id = method.hookId()
                val site = assertNotNull(method.mediaCaptionGallerySite(), code)
                val before = method.galleryCode()
                injectControl(MEDIA_CAPTION, mapOf(MEDIA_CAPTION_GALLERY to listOf(method)))
                val after = method.galleryCode()
                assertEquals(before.size + 4, after.size, code)
                assertEquals("${method.definingClass}->$MEDIA_CAPTION_GALLERY_HELPER(${site.busType}Ljava/util/List;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;",
                    after[site.at + 2].galleryCalled(), code)
                assertEquals(listOf(site.scratch.first, site.scratch.second, site.text), after[site.at + 2].galleryRegisters(), code)
                assertEquals(site.text, (after[site.at + 3] as OneRegisterInstruction).registerA, code)
                assertEquals(before.take(site.at).map { it.opcode }, after.take(site.at).map { it.opcode }, code)
                assertEquals(before.drop(site.at).map { it.opcode }, after.drop(site.at + 4).map { it.opcode }, code)
                assertEquals(listOf(id), findMediaCaptionGallery(classes).map { it.hookId() }, code)
            }
        } finally {
            activeProfile = SYNTHETIC_PROFILE
        }
    }
}
