package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableExceptionHandler
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableTryBlock
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assumptions.assumeTrue
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** The capture callback and the frame builder under synthetic names, which the synthetic profile keeps. */
internal const val SYNTHETIC_INSTANT_CAPTURE = "LX/VKB;->EKR(LX/2rP;)V"
internal const val SYNTHETIC_INSTANT_BUILDER = "LX/T5d;->A00(LX/2rP;Z)LX/LOG;"

private const val CAPTURE_OWNER = "LX/VKB;"
private const val CAPTURE_RESULT = "LX/2rP;"
private const val FRAME_OWNER = "LX/T5d;"
private const val SEND_OWNER = "LX/Tk7;"
private const val FRAME = "LX/LOG;"
private const val PAIR = "LX/037;"
private const val BITMAP = "Landroid/graphics/Bitmap;"
private const val HELPER = "$CAPTURE_OWNER->A00($CAPTURE_RESULT${CAPTURE_OWNER}Z)$PAIR"
private const val RESULT_GETTER = "$CAPTURE_RESULT->A09()Ljava/lang/Object;"
private const val STATIC_GETTER = "LX/T5e;->A0S($CAPTURE_RESULT)$BITMAP"
private const val CAPTURE_CALL = "Lapp/hushmessenger/extension/InstantGallery;->capture(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)I"
private const val FRAME_CALL = "Lapp/hushmessenger/extension/InstantGallery;->frame($BITMAP)$BITMAP"

/** 589's M3k.FG2 cut down (7 registers, so p0 is v5 and p1 v6): it hands the result and itself to the helper, then posts what comes back. */
private val CALLBACK_BODY = """
    const/4 v0, 0x0
    invoke-static {p0}, $CAPTURE_OWNER->A02($CAPTURE_OWNER)V
    invoke-static {p1, p0, v0}, $HELPER
    move-result-object v0
    if-eqz v0, :done
    iget-object v1, v0, $PAIR->first:Ljava/lang/Object;
    invoke-static {v1}, $CAPTURE_OWNER->A01(Ljava/lang/Object;)V
    :done
    return-void
""".trimIndent()

/** 589's M3k.A00 cut down (8 registers, so p0 is v5): it copies the result into the builder call's range and builds the frame. */
private val HELPER_BODY = """
    move-object/from16 v1, p1
    iget-object v3, v1, $CAPTURE_OWNER->A03:$SEND_OWNER
    const/4 v4, 0x0
    move-object v2, p0
    invoke-static {v2, p2}, $SYNTHETIC_INSTANT_BUILDER
    move-result-object v0
    invoke-static {v0}, LX/AO9;->A10(Ljava/lang/Object;)$PAIR
    move-result-object v0
    return-object v0
    move-exception v1
    const-string v0, "$INSTANT_PHOTO_COPY"
    invoke-static {v3, v0, v1}, $SEND_OWNER->A0X(${SEND_OWNER}Ljava/lang/String;Ljava/lang/Throwable;)V
    return-object v4
    invoke-static {v3}, $SEND_OWNER->A0I($SEND_OWNER)V
    return-object v4
""".trimIndent()

private fun resultRead(register: String) = "invoke-virtual {p0}, $RESULT_GETTER\nmove-result-object $register\ncheck-cast $register, $BITMAP"

/** 589's M47.A00 cut down (6 registers, so p0 is v4): one photo read on each of its two paths, the second into p0 itself. */
private fun builderBody(read: (String) -> String = ::resultRead) = """
    if-nez p1, :second
    FIRST_READ
    invoke-static {v2}, $FRAME_OWNER->A01($BITMAP)$FRAME
    move-result-object v0
    return-object v0
    :second
    SECOND_READ
    invoke-static {p0}, $FRAME_OWNER->A01($BITMAP)$FRAME
    move-result-object v0
    return-object v0
""".trimIndent().replace("FIRST_READ", read("v2")).replace("SECOND_READ", read("p0"))

/** The same builder with neither read cast to a Bitmap, so it has no photo read. */
private val NO_READ_BODY = builderBody().replace("check-cast v2, $BITMAP", "check-cast v2, Ljava/lang/String;")
    .replace("check-cast p0, $BITMAP", "check-cast p0, Ljava/lang/String;")

private fun callback(body: String = CALLBACK_BODY, id: String = SYNTHETIC_INSTANT_CAPTURE, registers: Int = 7,
    flags: Int = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value) = fixtureMethod(id, body, registers, flags)

/**
 * The helper built from [body], with one try from instruction [from] through its first return. Its handlers take an
 * OutOfMemoryError at the move-exception and then [caught] right after that handler's return, the way 589 lays it out.
 */
private fun helper(body: String = HELPER_BODY, caught: String? = "Ljava/lang/Exception;", from: Int = 3): MutableMethod {
    val plain = fixtureMethod(HELPER, body, 8, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
    val code = plain.implementation!!.instructions.toList()
    val address = IntArray(code.size + 1).also { for (i in code.indices) it[i + 1] = it[i] + code[i].codeUnits }
    val until = (from until code.size).first { code[it].opcode == Opcode.RETURN_OBJECT } + 1
    val oom = code.indexOfFirst { it.opcode == Opcode.MOVE_EXCEPTION }
    val failed = (oom until code.size).first { code[it].opcode == Opcode.RETURN_OBJECT } + 1
    val handlers = listOf(ImmutableExceptionHandler("Ljava/lang/OutOfMemoryError;", address[oom]), ImmutableExceptionHandler(caught, address[failed]))
    return MutableMethod(ImmutableMethod(plain.definingClass, plain.name, plain.parameters, plain.returnType, plain.accessFlags, null, null,
        ImmutableMethodImplementation(8, code, listOf(ImmutableTryBlock(address[from], address[until] - address[from], handlers)), null)))
}

private fun builder(body: String = builderBody()) =
    fixtureMethod(SYNTHETIC_INSTANT_BUILDER, body, 6, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)

private fun fixture(capture: MutableMethod = callback(), help: MutableMethod = helper(), build: MutableMethod? = builder()): List<MutableClass> =
    listOfNotNull(fixtureClass(CAPTURE_OWNER, listOf(capture, help)), build?.let { fixtureClass(FRAME_OWNER, listOf(it)) })

/** The callback, its helper and the frame builder, for the complete discovery fixture. */
internal fun instantGalleryFixture(): List<MutableClass> = fixture()

private fun Method.code() = implementation!!.instructions.toList()

private fun Instruction.reference() = (this as? ReferenceInstruction)?.reference?.toString()

private val BOTH = listOf(SYNTHETIC_INSTANT_CAPTURE, SYNTHETIC_INSTANT_BUILDER)

class InstantGalleryTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    private fun found(classes: List<MutableClass>) = mirroredControls(classes).getValue(INSTANT_GALLERY).map { it.hookId() }

    @Test fun findsTheCaptureCallbackAndItsFrameBuilder() {
        assertEquals(BOTH, found(fixture()))
        validateControls(mirroredControls(fixture()), setOf(INSTANT_GALLERY))
        assertEquals(BOTH.toSet(), SYNTHETIC_PROFILE.hooks.getValue(INSTANT_GALLERY))
        assertEquals(setOf("LX/SGI;->FPc(LX/2kQ;)V", "LX/SGX;->A00(LX/2kQ;LX/S4z;LX/Rgb;LX/RMf;JZZZ)LX/RGQ;"),
            BASE_PROFILE.hooks.getValue(INSTANT_GALLERY))
        assertEquals(listOf(InstantFrameRead(4, 2), InstantFrameRead(10, 4)), builder().validateInstantGallery())
        assertEquals(emptyList(), callback().validateInstantGallery())
    }

    // 588's arm64 builds read the photo through a static getter handed the result, and Redex may bring that back.
    @Test fun aStaticGetterReadIsSwappedToo() {
        val build = builder(builderBody { "invoke-static {p0}, $STATIC_GETTER\nmove-result-object $it" })
        assertEquals(BOTH, found(fixture(build = build)))
        assertEquals(listOf(InstantFrameRead(3, 2), InstantFrameRead(8, 4)), build.validateInstantGallery())
    }

    // Three locals are enough for the entry check, even when the callback itself uses two.
    @Test fun aCallbackWithThreeLocalsIsTaken() {
        val capture = callback(registers = 5)
        assertEquals(BOTH, found(fixture(capture)))
        assertEquals(emptyList(), capture.validateInstantGallery())
    }

    @Test fun lookalikesAreNotFound() {
        val cases = mapOf(
            "no photo_copy log" to fixture(help = helper(HELPER_BODY.replace("\"$INSTANT_PHOTO_COPY\"", "\"photo_paste\""))),
            "a static callback" to fixture(callback(CALLBACK_BODY.replace("p1", "p0"), flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)),
            "two parameters" to fixture(callback(id = "$CAPTURE_OWNER->EKR(${CAPTURE_RESULT}I)V", registers = 8)),
            "a value returned" to fixture(callback(id = "$CAPTURE_OWNER->EKR($CAPTURE_RESULT)Z")),
            "a helper of another class" to fixture(callback(CALLBACK_BODY.replace(HELPER, "LX/VKC;->A00($CAPTURE_RESULT${CAPTURE_OWNER}Z)$PAIR"))),
            "the helper handed this first" to fixture(callback(CALLBACK_BODY.replace("{p1, p0, v0}", "{p0, p1, v0}"))),
            "the builder call outside the try" to fixture(help = helper(from = 5)),
            "a handler for less than Exception" to fixture(help = helper(caught = "Ljava/lang/IllegalArgumentException;")),
            "the builder handed something else" to fixture(help = helper(HELPER_BODY.replace("move-object v2, p0", "move-object v2, v3"))),
            "no builder in the dex" to fixture(build = null),
        )
        for ((case, classes) in cases) {
            assertTrue(found(classes).isEmpty(), case)
            assertFailsWith<PatchException>(case) { validateControls(mirroredControls(classes), setOf(INSTANT_GALLERY)) }
        }
    }

    // A callback or builder the patch can't take as it is gets refused, and CompatReport refuses the build the same way
    // (found() checks the two agree).
    @Test fun anotherShapeIsRefused() {
        val fiveReads = builder(builderBody { register ->
            if (register == "v2") listOf("v1", "v1", "v1", "v2").joinToString("\n") { resultRead(it) } else resultRead(register)
        })
        val landing = builder(builderBody().replace("if-nez p1, :second", "if-nez p1, :second\nif-eqz v0, :read_end")
            .replace("invoke-static {v2}, ", ":read_end\ninvoke-static {v2}, "))
        val noRead = builder(NO_READ_BODY)
        val twoLocals = callback(registers = 4)
        val looped = callback(":start\n" + CALLBACK_BODY.replace(":done\nreturn-void", ":done\ngoto :start"))
        val cases = listOf(
            Triple("no photo read", fixture(build = noRead), noRead),
            Triple("five photo reads", fixture(build = fiveReads), fiveReads),
            Triple("a branch onto a read's end", fixture(build = landing), landing),
            Triple("two locals", fixture(twoLocals), twoLocals),
            Triple("a branch to the start", fixture(looped), looped),
        )
        for ((case, classes, bad) in cases) {
            assertEquals(BOTH, found(classes), case)
            assertFailsWith<PatchException>(case) { bad.validateInstantGallery() }
        }
    }

    @Test fun theCaptureAsksFirstAndEachReadGoesThroughTheExtension() {
        val capture = callback()
        val build = builder()
        val before = capture.code()
        val stock = build.code()
        injectControl(INSTANT_GALLERY, mapOf(INSTANT_GALLERY to listOf(capture, build)))
        val code = capture.code()
        assertEquals(listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_FROM16, Opcode.CONST_STRING, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT,
            Opcode.IF_EQZ, Opcode.RETURN_VOID), code.take(7).map { it.opcode })
        assertEquals(listOf(0 to 5, 1 to 6), code.take(2).map { (it as TwoRegisterInstruction).registerA to it.registerB })
        assertEquals("EKR", ((code[2] as ReferenceInstruction).reference as StringReference).string)
        assertEquals(CAPTURE_CALL, code[3].reference())
        // Off, Pause and safe mode fall through to the stock first instruction.
        assertEquals(7, code.branchTarget(5))
        assertEquals(before.map { it.opcode }, code.drop(7).map { it.opcode })
        // Each read hands its photo to the extension, in the read's own register, before anything uses it. A back-out
        // throws from here into the helper's own drop of the capture.
        val frames = build.code()
        for ((at, register) in listOf(4 to 2, 12 to 4)) {
            val call = frames[at] as RegisterRangeInstruction
            assertEquals(FRAME_CALL, frames[at].reference())
            assertEquals(register to 1, call.startRegister to call.registerCount)
            assertEquals(Opcode.MOVE_RESULT_OBJECT, frames[at + 1].opcode)
            assertEquals(register, (frames[at + 1] as OneRegisterInstruction).registerA)
        }
        assertEquals(stock.map { it.opcode }, (frames.take(4) + frames.subList(6, 12) + frames.drop(14)).map { it.opcode })
        // The stock branch to the second path still lands on its read.
        assertEquals(9, frames.branchTarget(0))
    }

    @Test fun aRefusedBuilderLeavesBothAsTheyWere() {
        val capture = callback()
        val bad = builder(NO_READ_BODY)
        val before = capture.code()
        val stock = bad.code()
        assertFailsWith<PatchException> { injectControl(INSTANT_GALLERY, mapOf(INSTANT_GALLERY to listOf(capture, bad))) }
        assertEquals(before, capture.code())
        assertEquals(stock, bad.code())
    }

    @Test fun everySupportedBuildSwapsEachPhotoRead() {
        val root = System.getenv("HUSH_NATIVE_FIXTURES")
        assumeTrue(root != null, "Set HUSH_NATIVE_FIXTURES to the exact stock fixture directory")
        val apks = Files.list(Path.of(root!!)).use { it.filter { p -> p.toString().endsWith(".apk") }.sorted().toList() }
        assertEquals(controlProfiles.size, apks.size)
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val dex = DexFileFactory.loadDexContainer(apk.toFile(), Opcodes.forApi(35))
            val classes = dex.dexEntryNames.flatMap { dex.getEntry(it)!!.dexFile.classes }
            val hooks = findInstantGallery(classes)
            assertEquals(activeProfile.hooks.getValue(INSTANT_GALLERY), hooks.map { it.hookId() }.toSet(), code)
            validateControls(mapOf(INSTANT_GALLERY to hooks), setOf(INSTANT_GALLERY))
            assertEquals(1, hooks.count { AccessFlags.STATIC.isSet(it.accessFlags) }, code)
            for (hook in hooks) {
                val method = MutableMethod(hook)
                val before = method.code().map { it.opcode }.filter { it != Opcode.NOP }
                val reads = method.validateInstantGallery()
                method.injectInstantGallery()
                val after = method.code()
                if (!AccessFlags.STATIC.isSet(hook.accessFlags)) {
                    assertEquals(CAPTURE_CALL, after[3].reference(), code)
                    assertEquals(before, after.drop(7).map { it.opcode }.filter { it != Opcode.NOP }, code)
                    continue
                }
                val frames = after.indices.filter { after[it].reference() == FRAME_CALL }
                assertEquals(reads.sortedBy { it.at }.map { it.register }, frames.map { (after[it] as RegisterRangeInstruction).startRegister }, code)
                val kept = after.filterIndexed { i, _ -> i !in frames.flatMap { listOf(it, it + 1) } }
                assertEquals(before, kept.map { it.opcode }.filter { it != Opcode.NOP }, code)
            }
        }
    }
}
