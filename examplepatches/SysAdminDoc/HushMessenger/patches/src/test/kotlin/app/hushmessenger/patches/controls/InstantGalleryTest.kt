package app.hushmessenger.patches.controls

import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableExceptionHandler
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableTryBlock
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag
import app.hushmessenger.patches.StockFixtureCache

/** The shutter, the sender and the frame builder under synthetic names, which the synthetic profile keeps. */
internal const val SYNTHETIC_INSTANT_SHUTTER = "LX/VKA;->A09(LX/UL0;LX/XZ1;Z)V"
internal const val SYNTHETIC_INSTANT_SENDER = "LX/VKA;->A0A(Landroid/graphics/Bitmap;LX/XZ1;)Z"
internal const val SYNTHETIC_INSTANT_BUILDER = "LX/T5d;->A00(LX/2rP;Z)LX/LOG;"
/** The shutter ring keeps its real name in every build, so the synthetic profile names it the same way. */
internal const val SYNTHETIC_INSTANT_RING = "$INSTANT_RING->onLayout(ZIIII)V"

private const val CONTROLLER = "LX/VKA;"
private const val OPERATION = "LX/XZ1;"
private const val CAPTURE_OWNER = "LX/VKB;"
private const val CAPTURE_ID = "$CAPTURE_OWNER->EKR(LX/2rP;)V"
private const val CAPTURE_RESULT = "LX/2rP;"
private const val FRAME_OWNER = "LX/T5d;"
private const val SEND_OWNER = "LX/Tk7;"
private const val FRAME = "LX/LOG;"
private const val PAIR = "LX/037;"
private const val BITMAP = "Landroid/graphics/Bitmap;"
private const val HELPER = "$CAPTURE_OWNER->A00($CAPTURE_RESULT${CAPTURE_OWNER}Z)$PAIR"
private const val LISTENER_INIT = "$CAPTURE_OWNER-><init>($CONTROLLER$OPERATION)V"
private const val RESULT_GETTER = "$CAPTURE_RESULT->A09()Ljava/lang/Object;"
private const val STATIC_GETTER = "LX/T5e;->A0S($CAPTURE_RESULT)$BITMAP"
private const val SHUTTER_CALL = "Lapp/hushmessenger/extension/InstantGallery;->shutter(Ljava/lang/Object;Ljava/lang/Object;)I"
private const val ANSWER_CALL = "Lapp/hushmessenger/extension/InstantGallery;->answer(Ljava/lang/Object;)I"
private const val FRAME_CALL = "Lapp/hushmessenger/extension/InstantGallery;->frame($BITMAP)$BITMAP"
private const val RING_CALL = "Lapp/hushmessenger/extension/InstantGalleryButton;->ring(Landroid/view/View;)V"

/** 591's ImmersiveCenterRing.onLayout cut down (7 registers, so p0 is v1): it reads its size and keeps a radius. */
private val RING_BODY = """
    iget v0, p0, $INSTANT_RING->A0A:F
    iput v0, p0, $INSTANT_RING->A01:F
    return-void
""".trimIndent()

/** 591's Xuk.A09 cut down (8 registers, so p0 is v4 and the operation p2 v6): it builds a capture listener and starts the capture. */
private val SHUTTER_BODY = """
    new-instance v0, $CAPTURE_OWNER
    invoke-direct {v0, p0, p2}, $LISTENER_INIT
    invoke-virtual {p1, v0}, LX/UL0;->A05(Ljava/lang/Object;)V
    return-void
""".trimIndent()

/** 591's Xuk.A0A cut down (8 registers, so p0 is v5 and the operation p2 v7): it wraps the Bitmap and hands it straight to the listener's helper. */
private val SENDER_BODY = """
    new-instance v0, $CAPTURE_OWNER
    invoke-direct {v0, p0, p2}, $LISTENER_INIT
    new-instance v1, $CAPTURE_RESULT
    invoke-direct {v1, p1}, $CAPTURE_RESULT-><init>($BITMAP)V
    const/4 v2, 0x0
    invoke-static {v1, v0, v2}, $HELPER
    move-result-object v1
    const/4 v0, 0x1
    return v0
""".trimIndent()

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

private fun shutter(body: String = SHUTTER_BODY, id: String = SYNTHETIC_INSTANT_SHUTTER, registers: Int = 8) =
    fixtureMethod(id, body, registers, AccessFlags.PUBLIC.value or AccessFlags.FINAL.value)

private fun sender(body: String = SENDER_BODY, id: String = SYNTHETIC_INSTANT_SENDER, registers: Int = 8,
    flags: Int = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value) = fixtureMethod(id, body, registers, flags)

private fun callback(body: String = CALLBACK_BODY, id: String = CAPTURE_ID, registers: Int = 7,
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

private fun ring(body: String = RING_BODY, id: String = SYNTHETIC_INSTANT_RING) =
    fixtureMethod(id, body, 7, AccessFlags.PUBLIC.value)

private fun fixture(
    capture: MutableMethod = callback(),
    help: MutableMethod = helper(),
    build: MutableMethod? = builder(),
    controller: List<MutableMethod> = listOf(shutter(), sender()),
    layout: MutableMethod? = ring(),
): List<MutableClass> = listOfNotNull(fixtureClass(CONTROLLER, controller), fixtureClass(CAPTURE_OWNER, listOf(capture, help)),
    build?.let { fixtureClass(FRAME_OWNER, listOf(it)) }, layout?.let { fixtureClass(INSTANT_RING, listOf(it)) })

/** The controller, the capture listener, the frame builder and the shutter ring, for the complete discovery fixture. */
internal fun instantGalleryFixture(): List<MutableClass> = fixture()

private fun Method.code() = implementation!!.instructions.toList()

private fun Instruction.reference() = (this as? ReferenceInstruction)?.reference?.toString()

private val ALL = listOf(SYNTHETIC_INSTANT_SHUTTER, SYNTHETIC_INSTANT_SENDER, SYNTHETIC_INSTANT_BUILDER, SYNTHETIC_INSTANT_RING)

class InstantGalleryTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    private fun found(classes: List<MutableClass>) = findControls(classes).getValue(INSTANT_GALLERY).map { it.hookId() }

    @Test fun findsTheShutterTheSenderTheFrameBuilderAndTheRing() {
        assertEquals(ALL, found(fixture()))
        validateControls(findControls(fixture()), setOf(INSTANT_GALLERY))
        assertEquals(ALL.toSet(), SYNTHETIC_PROFILE.hooks.getValue(INSTANT_GALLERY))
        assertEquals(setOf("LX/Xuk;->A09(LX/ULO;LX/XZP;Z)V", "LX/Xuk;->A0A(Landroid/graphics/Bitmap;LX/XZP;)Z",
            "LX/Ur8;->A00(LX/34A;LX/OdB;LX/ULO;LX/Wwa;JZZZ)LX/Wpw;", SYNTHETIC_INSTANT_RING), BASE_PROFILE.hooks.getValue(INSTANT_GALLERY))
        assertEquals(listOf(InstantFrameRead(4, 2), InstantFrameRead(10, 4)), builder().validateInstantGallery())
        assertEquals(emptyList(), shutter().validateInstantGallery())
        assertEquals(emptyList(), sender().validateInstantGallery())
        assertEquals(emptyList(), ring().validateInstantGallery())
    }

    // 588's arm64 builds read the photo through a static getter handed the result, and Redex may bring that back.
    @Test fun aStaticGetterReadIsSwappedToo() {
        val build = builder(builderBody { "invoke-static {p0}, $STATIC_GETTER\nmove-result-object $it" })
        assertEquals(ALL, found(fixture(build = build)))
        assertEquals(listOf(InstantFrameRead(3, 2), InstantFrameRead(8, 4)), build.validateInstantGallery())
    }

    // Two locals are enough for the entry check, even when the method itself uses them.
    @Test fun aShutterAndSenderWithTwoLocalsAreTaken() {
        val tight = listOf(shutter(registers = 6), sender(registers = 5))
        assertEquals(ALL, found(fixture(controller = tight)))
        for (method in tight) assertEquals(emptyList(), method.validateInstantGallery())
    }

    @Test fun lookalikesAreNotFound() {
        val otherHelper = "LX/VKC;->A00($CAPTURE_RESULT${CAPTURE_OWNER}Z)$PAIR"
        val cases = mapOf(
            "no photo_copy log" to fixture(help = helper(HELPER_BODY.replace("\"$INSTANT_PHOTO_COPY\"", "\"photo_paste\""))),
            "a static callback" to fixture(callback(CALLBACK_BODY.replace("p1", "p0"), flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)),
            "a callback of two parameters" to fixture(callback(id = "$CAPTURE_OWNER->EKR(${CAPTURE_RESULT}I)V", registers = 8)),
            "a helper of another class" to fixture(callback(CALLBACK_BODY.replace(HELPER, otherHelper))),
            "the helper handed this first" to fixture(callback(CALLBACK_BODY.replace("{p1, p0, v0}", "{p0, p1, v0}"))),
            "the builder call outside the try" to fixture(help = helper(from = 5)),
            "a handler for less than Exception" to fixture(help = helper(caught = "Ljava/lang/IllegalArgumentException;")),
            "the builder handed something else" to fixture(help = helper(HELPER_BODY.replace("move-object v2, p0", "move-object v2, v3"))),
            "no builder in the dex" to fixture(build = null),
            "a sender that skips the helper" to fixture(controller = listOf(shutter(), sender(SENDER_BODY.replace(HELPER, otherHelper)))),
            "a sender that builds no listener" to fixture(controller = listOf(shutter(),
                sender(SENDER_BODY.replace("new-instance v0, $CAPTURE_OWNER", "new-instance v0, LX/VKC;")))),
            "two senders" to fixture(controller = listOf(shutter(), sender(), sender(id = "$CONTROLLER->A0B($BITMAP$OPERATION)Z"))),
            "a static sender" to fixture(controller = listOf(shutter(), sender(SENDER_BODY.replace("p2", "p1").replace("{v1, p1}", "{v1, p0}"),
                flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value))),
            "no shutter" to fixture(controller = listOf(sender())),
            "a shutter that builds no listener" to fixture(controller = listOf(shutter(SHUTTER_BODY.replace("new-instance v0, $CAPTURE_OWNER",
                "new-instance v0, LX/VKC;")), sender())),
            "a shutter that calls the helper" to fixture(controller = listOf(shutter(SHUTTER_BODY.replace("return-void",
                "const/4 v1, 0x0\ninvoke-static {v1, v0, v1}, $HELPER\nreturn-void")), sender())),
            "a shutter without the operation" to fixture(controller = listOf(shutter(id = "$CONTROLLER->A09(LX/UL0;LX/XZ2;Z)V"), sender())),
            "two shutters" to fixture(controller = listOf(shutter(), shutter(id = "$CONTROLLER->A08(LX/UL0;LX/XZ1;Z)V"), sender())),
            "no shutter ring" to fixture(layout = null),
            "a ring whose layout takes other parameters" to fixture(layout = ring(id = "$INSTANT_RING->onLayout(IIII)V")),
        )
        for ((case, classes) in cases) {
            assertTrue(found(classes).isEmpty(), case)
            assertFailsWith<PatchException>(case) { validateControls(findControls(classes), setOf(INSTANT_GALLERY)) }
        }
    }

    // A hook the patch can't take as it is gets refused.
    @Test fun anotherShapeIsRefused() {
        val fiveReads = builder(builderBody { register ->
            if (register == "v2") listOf("v1", "v1", "v1", "v2").joinToString("\n") { resultRead(it) } else resultRead(register)
        })
        val landing = builder(builderBody().replace("if-nez p1, :second", "if-nez p1, :second\nif-eqz v0, :read_end")
            .replace("invoke-static {v2}, ", ":read_end\ninvoke-static {v2}, "))
        val noRead = builder(NO_READ_BODY)
        val oneLocal = shutter(registers = 5)
        val looped = shutter(":start\n" + SHUTTER_BODY.replace("return-void", "if-eqz v0, :start\nreturn-void"))
        val senderOneLocal = sender(registers = 4)
        val ringLooped = ring(":start\n" + RING_BODY.replace("return-void", "if-eqz v0, :start\nreturn-void"))
        val cases = listOf(
            Triple("a branch to the ring's start", fixture(layout = ringLooped), ringLooped),
            Triple("no photo read", fixture(build = noRead), noRead),
            Triple("five photo reads", fixture(build = fiveReads), fiveReads),
            Triple("a branch onto a read's end", fixture(build = landing), landing),
            Triple("a shutter with one local", fixture(controller = listOf(oneLocal, sender())), oneLocal),
            Triple("a branch to the shutter's start", fixture(controller = listOf(looped, sender())), looped),
            Triple("a sender with one local", fixture(controller = listOf(shutter(), senderOneLocal)), senderOneLocal),
        )
        for ((case, classes, bad) in cases) {
            assertEquals(ALL, found(classes), case)
            assertFailsWith<PatchException>(case) { bad.validateInstantGallery() }
        }
    }

    @Test fun theShutterAndTheSenderAskFirstAndEachReadGoesThroughTheExtension() {
        val shut = shutter()
        val send = sender()
        val build = builder()
        val layout = ring()
        val shutStock = shut.code()
        val sendStock = send.code()
        val stock = build.code()
        val ringStock = layout.code()
        injectControl(INSTANT_GALLERY, mapOf(INSTANT_GALLERY to listOf(shut, send, build, layout)))
        // #427: the ring hands itself to the extension first, in p0's own register, then lays out as Messenger wrote it.
        val placed = layout.code()
        val handed = placed[0] as RegisterRangeInstruction
        assertEquals(Opcode.INVOKE_STATIC_RANGE, placed[0].opcode)
        assertEquals(RING_CALL, placed[0].reference())
        assertEquals(1 to 1, handed.startRegister to handed.registerCount)
        assertEquals(ringStock.map { it.opcode }, placed.drop(1).map { it.opcode })
        // The shutter hands itself and its operation over before the capture starts, and returns when the gallery takes it.
        val held = shut.code()
        assertEquals(listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_FROM16, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ,
            Opcode.RETURN_VOID), held.take(6).map { it.opcode })
        assertEquals(listOf(0 to 4, 1 to 6), held.take(2).map { (it as TwoRegisterInstruction).registerA to it.registerB })
        assertEquals(SHUTTER_CALL, held[2].reference())
        // Off, Pause and safe mode fall through to the stock first instruction.
        assertEquals(6, held.branchTarget(4))
        assertEquals(shutStock.map { it.opcode }, held.drop(6).map { it.opcode })
        // The sender hands its operation over first and answers false for the held one, so the camera's close skips it.
        val gate = send.code()
        assertEquals(listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_4, Opcode.RETURN),
            gate.take(6).map { it.opcode })
        assertEquals(0 to 7, (gate[0] as TwoRegisterInstruction).let { it.registerA to it.registerB })
        assertEquals(ANSWER_CALL, gate[1].reference())
        assertEquals(6, gate.branchTarget(3))
        assertEquals(sendStock.map { it.opcode }, gate.drop(6).map { it.opcode })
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

    @Test fun aRefusedBuilderLeavesAllFourAsTheyWere() {
        val shut = shutter()
        val send = sender()
        val bad = builder(NO_READ_BODY)
        val layout = ring()
        val before = listOf(shut.code(), send.code(), bad.code(), layout.code())
        assertFailsWith<PatchException> { injectControl(INSTANT_GALLERY, mapOf(INSTANT_GALLERY to listOf(shut, send, bad, layout))) }
        assertEquals(before, listOf(shut.code(), send.code(), bad.code(), layout.code()))
    }

    @Tag("native") @Test fun everySupportedBuildHoldsTheShutterAndSwapsEachPhotoRead() {
        val apks = stockApksByProfile()
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val classes = StockFixtureCache.classes(apk)
            val hooks = findInstantGallery(classes)
            assertEquals(activeProfile.hooks.getValue(INSTANT_GALLERY), hooks.map { it.hookId() }.toSet(), code)
            validateControls(mapOf(INSTANT_GALLERY to hooks), setOf(INSTANT_GALLERY))
            assertEquals(1, hooks.count { AccessFlags.STATIC.isSet(it.accessFlags) }, code)
            assertEquals(hooks[0].definingClass, hooks[1].definingClass, code)
            for (hook in hooks) {
                val method = MutableMethod(hook)
                val before = method.code().map { it.opcode }.filter { it != Opcode.NOP }
                val reads = method.validateInstantGallery()
                method.injectInstantGallery(hooks)
                val after = method.code()
                if (hook.definingClass == INSTANT_RING) {
                    assertEquals(RING_CALL, after[0].reference(), code)
                    assertEquals(before, after.drop(1).map { it.opcode }.filter { it != Opcode.NOP }, code)
                    continue
                }
                if (!AccessFlags.STATIC.isSet(hook.accessFlags)) {
                    val call = if (hook.returnType == "Z") ANSWER_CALL to 1 else SHUTTER_CALL to 2
                    assertEquals(call.first, after[call.second].reference(), code)
                    assertEquals(before, after.drop(6).map { it.opcode }.filter { it != Opcode.NOP }, code)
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
