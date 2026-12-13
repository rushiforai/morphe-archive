package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assumptions.assumeTrue
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

private const val TRANSLATOR = "LX/AWg;"
private const val PUSH_FIELDS = "LX/AY8;"
private const val BUILDER = "LX/32r;"
private const val PUSH_TOKEN = "$PUSH_FIELDS->A0C:Ljava/lang/String;"
internal const val SYNTHETIC_MESSAGE_LOG_MEDIA = "$TRANSLATOR->A01(${PARTICIPANT_INFO}LX/AWb;)$MESSAGE"

/**
 * The encrypted chat translator cut down to 588's picture block: the push's fields in v0, its attachment's pk in v1,
 * the builder in v6. The image check's answer in v2 picks the block, which checks the pk and the push's token are there
 * (each onto a throw), builds the in-app address and puts an ImageData from v2 right where the check lands.
 */
internal val ENCRYPTED_TRANSLATOR_BODY = """
    iget-object v0, p2, LX/AWb;->A04:$PUSH_FIELDS
    iget-object v1, v0, $PUSH_FIELDS->A06:Ljava/lang/Long;
    new-instance v6, $BUILDER
    invoke-direct {v6}, $BUILDER-><init>()V
    new-instance v2, $ENCRYPTED_ATTACHMENT
    invoke-direct {v2, v6}, $ENCRYPTED_ATTACHMENT-><init>($BUILDER)V
    invoke-static {v2}, LX/7gf;->A02($ENCRYPTED_ATTACHMENT)Z
    move-result v2
    if-eqz v2, :landing
    iget-object v7, p0, $TRANSLATOR->A01:$FB_USER_SESSION
    if-eqz v1, :no_pk
    invoke-virtual {v1}, Ljava/lang/Number;->longValue()J
    move-result-wide v11
    iget-object v9, v0, $PUSH_TOKEN
    if-eqz v9, :no_token
    iget-object v10, v0, $PUSH_FIELDS->A0B:Ljava/lang/String;
    sget-object v8, LX/9Nm;->A06:LX/9Nm;
    invoke-static/range {v7 .. v12}, LX/58Y;->A03(${FB_USER_SESSION}LX/9Nm;Ljava/lang/String;Ljava/lang/String;J)Landroid/net/Uri;
    move-result-object v3
    new-instance v2, $ENCRYPTED_IMAGE_DATA
    invoke-direct {v2}, $ENCRYPTED_IMAGE_DATA-><init>()V
    iput-object v2, v6, $BUILDER->A07:$ENCRYPTED_IMAGE_DATA
    :landing
    new-instance v5, $ENCRYPTED_ATTACHMENT
    invoke-direct {v5, v6}, $ENCRYPTED_ATTACHMENT-><init>($BUILDER)V
    const/4 v4, 0x0
    return-object v4
    :no_token
    invoke-static {}, LX/001;->A0Q()Ljava/lang/IllegalStateException;
    move-result-object v4
    throw v4
    :no_pk
    invoke-static {}, LX/001;->A0Q()Ljava/lang/IllegalStateException;
    move-result-object v4
    throw v4
""".trimIndent()

/** The translator class: one method loads its log tag, the other is the push's translation. */
internal fun encryptedTranslatorFixture(body: String = ENCRYPTED_TRANSLATOR_BODY, tag: String = ENCRYPTED_TRANSLATOR_TAG) =
    listOf(fixtureClass(TRANSLATOR, listOf(
        fixtureMethod("$TRANSLATOR->A00()V", "const-string v0, \"$tag\"\nreturn-void", 1),
        fixtureMethod(SYNTHETIC_MESSAGE_LOG_MEDIA, body, 16),
    )))

class MessageLogEncryptedMediaTest {
    @AfterTest fun reset() { activeProfile = SYNTHETIC_PROFILE; activeStringTables = emptyMap() }

    private fun MutableMethod.code() = implementation!!.instructions.toList()
    private fun translatorOf(classes: List<MutableClass>) = classes.single().methods.single { it.hookId() == SYNTHETIC_MESSAGE_LOG_MEDIA }
    private fun reference(at: Int, code: List<Instruction>) = (code[at] as ReferenceInstruction).reference.toString()
    private fun range(at: Int, code: List<Instruction>) = (code[at] as RegisterRangeInstruction).let { it.startRegister to it.registerCount }

    /**
     * The attachment goes to the extension before the image check. The check's answer goes to it next, and a -1 makes
     * the block's own two null checks at the decision, the pk as it's held and the token by the same read the block
     * makes, each going past the block where it fails. A changed answer goes in as a yes. The ImageData goes to the
     * extension right before the store, and nothing else moves.
     */
    @Test fun theTranslatorTakesTheNoteTheAnswerAndThePictureAroundItsOwnBlock() {
        val classes = encryptedTranslatorFixture()
        val found = mirroredControls(classes)
        assertEquals(activeProfile.hooks.getValue(MESSAGE_LOG_MEDIA).toList(), found.getValue(MESSAGE_LOG_MEDIA).map { it.hookId() })
        validateControls(found, setOf(MESSAGE_LOG_MEDIA))
        val translator = translatorOf(classes)
        val before = translator.code()
        injectControl(MESSAGE_LOG_MEDIA, mapOf(MESSAGE_LOG_MEDIA to listOf(translator)))
        val code = translator.code()
        assertEquals(before.take(6), code.take(6))
        assertEquals(ENCRYPTED_MEDIA_NOTE, reference(6, code))
        assertEquals(2 to 1, range(6, code))
        assertEquals(before.subList(6, 8), code.subList(7, 9))
        assertEquals(ENCRYPTED_MEDIA_DECISION, reference(9, code))
        assertEquals(2 to 1, range(9, code))
        assertEquals(listOf(Opcode.MOVE_RESULT, Opcode.IF_GEZ, Opcode.IF_EQZ, Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.CONST_16, Opcode.NOP),
            code.subList(10, 17).map { it.opcode })
        assertEquals(listOf(2, 2, 1), listOf(10, 11, 12).map { (code[it] as OneRegisterInstruction).registerA })
        assertEquals(16, code.branchTarget(11))
        val load = code[13] as TwoRegisterInstruction
        assertEquals(2 to 0, load.registerA to load.registerB)
        assertEquals(PUSH_TOKEN, reference(13, code))
        assertEquals(2, (code[14] as OneRegisterInstruction).registerA)
        assertEquals(2, (code[15] as OneRegisterInstruction).registerA)
        val landing = 34
        assertEquals(Opcode.NEW_INSTANCE, code[landing].opcode)
        assertEquals(listOf(landing, landing, landing), listOf(12, 14, 17).map { code.branchTarget(it) })
        assertEquals(before[8].opcode, code[17].opcode)
        assertEquals(before.subList(9, 21).map { it.opcode }, code.subList(18, 30).map { it.opcode })
        assertEquals(ENCRYPTED_MEDIA_PICTURE, reference(30, code))
        assertEquals(2 to 1, range(30, code))
        assertEquals(listOf(Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST, Opcode.IPUT_OBJECT), code.subList(31, 34).map { it.opcode })
        assertEquals(ENCRYPTED_IMAGE_DATA, reference(32, code))
        // The block's own checks still land on their throws.
        assertEquals(41, code.branchTarget(19))
        assertEquals(38, code.branchTarget(23))
        assertEquals(before.drop(22).map { it.opcode }, code.drop(34).map { it.opcode })
        injectControl(MESSAGE_LOG_MEDIA, mapOf(MESSAGE_LOG_MEDIA to listOf(translator)))
        assertEquals(code, translator.code())
    }

    /** 590 looks the translator's tag up in a Redex string table instead of loading it as a literal. */
    @Test fun aTagFromAStringTableMarksTheTranslator() {
        val table = "LX/19d;->A00(I)Ljava/lang/String;"
        val tabled = listOf(fixtureClass(TRANSLATOR, listOf(
            fixtureMethod("$TRANSLATOR->A00()V", listOf("const/16 v0, 0x228", "invoke-static {v0}, $table", "move-result-object v0", "return-void")
                .joinToString("\n"), 1),
            fixtureMethod(SYNTHETIC_MESSAGE_LOG_MEDIA, ENCRYPTED_TRANSLATOR_BODY, 16),
        )))
        assertEquals(emptyList(), findMessageLogMedia(tabled), "no table, no tag")
        activeStringTables = mapOf(table to mapOf(0x228 to ENCRYPTED_TRANSLATOR_TAG))
        assertEquals(listOf(SYNTHETIC_MESSAGE_LOG_MEDIA), findMessageLogMedia(tabled).map { it.hookId() })
        activeStringTables = mapOf(table to mapOf(0x229 to ENCRYPTED_TRANSLATOR_TAG))
        assertEquals(emptyList(), findMessageLogMedia(tabled), "another key")
    }

    @Test fun aTranslatorThatIsntShapedLikeTheBlockIsRefusedBeforeAnyEdit() {
        // A class that doesn't log as the translator isn't looked in at all.
        assertEquals(emptyList(), findMessageLogMedia(encryptedTranslatorFixture(tag = "SomeOtherTranslator")))
        // Each case's find text has to be in the body exactly once, so no case can run on the body unchanged.
        fun changed(vararg swaps: Pair<String, String>): List<MutableClass> {
            var body = ENCRYPTED_TRANSLATOR_BODY
            for ((old, new) in swaps) {
                assertEquals(1, body.split(old).size - 1, old)
                body = body.replace(old, new)
            }
            return encryptedTranslatorFixture(body)
        }
        val call = "invoke-static {v2}, LX/7gf;->A02($ENCRYPTED_ATTACHMENT)Z"
        val session = "iget-object v7, p0, $TRANSLATOR->A01:$FB_USER_SESSION"
        val cases = mapOf(
            "two image checks" to changed(session to "$call\nmove-result v2\nif-eqz v2, :landing\n$session"),
            "the ImageData goes in from another register" to changed("iput-object v2, v6" to "iput-object v3, v6"),
            "no address built" to changed("invoke-static/range {v7 .. v12}, LX/58Y;->A03(${FB_USER_SESSION}LX/9Nm;Ljava/lang/String;Ljava/lang/String;J)Landroid/net/Uri;\nmove-result-object v3\n" to ""),
            "a jump onto the check" to changed(call to ":again\n$call", "const/4 v4, 0x0\nreturn-object v4" to "if-nez v5, :again\nconst/4 v4, 0x0\nreturn-object v4"),
            "a branch in the block that doesn't throw" to changed("if-eqz v9, :no_token" to "if-eqz v9, :landing"),
            "the pk is written before its check" to changed(session to "iget-object v1, p0, $TRANSLATOR->A02:Ljava/lang/Long;\n$session"),
            "the push's fields are moved before the token read" to changed("invoke-virtual {v1}, Ljava/lang/Number;->longValue()J" to
                "iget-object v0, p2, LX/AWb;->A05:$PUSH_FIELDS\ninvoke-virtual {v1}, Ljava/lang/Number;->longValue()J"),
            "a throw inside the block" to changed("sget-object v8, LX/9Nm;->A06:LX/9Nm;" to
                "if-nez v10, :has_file\nthrow v10\n:has_file\nsget-object v8, LX/9Nm;->A06:LX/9Nm;"),
        )
        for ((case, classes) in cases) {
            // The Java mirror refuses it too: mirroredControls holds the two finders to the same answer.
            assertEquals(emptyList(), mirroredControls(classes)[MESSAGE_LOG_MEDIA].orEmpty(), case)
            val method = translatorOf(classes)
            val before = method.code()
            assertFailsWith<PatchException>(case) { injectControl(MESSAGE_LOG_MEDIA, mapOf(MESSAGE_LOG_MEDIA to listOf(method))) }
            assertEquals(before, method.code(), case)
        }
    }

    @Test fun everySupportedBuildRoutesItsTranslatorsPictureBlock() {
        val root = System.getenv("HUSH_NATIVE_FIXTURES")
        assumeTrue(root != null, "Set HUSH_NATIVE_FIXTURES to the exact stock fixture directory")
        val apks = Files.list(Path.of(root!!)).use { it.filter { p -> p.toString().endsWith(".apk") }.sorted().toList() }
        assertEquals(controlProfiles.size, apks.size)
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            val dex = DexFileFactory.loadDexContainer(apk.toFile(), Opcodes.forApi(35))
            val classes = dex.dexEntryNames.flatMap { dex.getEntry(it)!!.dexFile.classes }
            activeStringTables = redexStringTables(classes)
            val found = findMessageLogMedia(classes)
            assertEquals(controlProfiles.getValue(code.toInt()).hooks.getValue(MESSAGE_LOG_MEDIA).toList(), found.map { it.hookId() }, code)
            val translator = MutableMethod(found.single())
            val before = translator.code()
            translator.injectMessageLogMedia()
            val after = translator.code()
            // One note, eight at the decision with both guards (one a read), three at the store.
            assertEquals(before.size + 12, after.size, code)
            val decision = after.indexOfFirst { (it as? ReferenceInstruction)?.reference?.toString() == ENCRYPTED_MEDIA_DECISION }
            assertEquals(Opcode.IGET_OBJECT, after[decision + 4].opcode, code)
            val landing = after.branchTarget(decision + 3)
            assertEquals(landing, after.branchTarget(decision + 5), code)
            assertEquals(landing, after.branchTarget(decision + 8), code)
            assertEquals(ENCRYPTED_MEDIA_PICTURE, reference(landing - 4, after), code)
            assertTrue(reference(landing - 1, after).endsWith(":$ENCRYPTED_IMAGE_DATA"), code)
        }
    }
}
