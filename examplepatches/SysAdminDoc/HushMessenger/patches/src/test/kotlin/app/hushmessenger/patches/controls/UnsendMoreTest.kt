package app.hushmessenger.patches.controls

import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag
import app.hushmessenger.patches.StockFixtureCache

private const val UM_KIND = "LX/UmKind;"
private const val UM_LISTENER = "LX/UmListener;"
private const val UM_HOLDER = "LX/UmHolder;"
private const val UM_CONTROLLER = "LX/UmController;"
private const val UM_CALLBACK = "LX/UmCallback;"
private const val UM_CHECK = "LX/UmCheck;"
private const val UM_REFUSED_OWNER = "LX/UmRefused;"
private const val UM_HELPER = "LX/UmHelper;"
private const val UM_BUILDER = "LX/UmBuilder;"
private const val UM_FRAGMENT = "Landroidx/fragment/app/Fragment;"
private const val UM_STRING = "Ljava/lang/String;"
private const val UM_ON_CLICK = "Landroid/content/DialogInterface\$OnClickListener;"
private const val UM_PUBLIC = 0x1
private const val UM_PUBLIC_STATIC = 0x9

internal const val SYNTHETIC_UNSEND_MORE_CREATE = "$UNSEND_DIALOG->onCreate(Landroid/os/Bundle;)V"
internal const val SYNTHETIC_UNSEND_MORE_PICK = "$CONFIRM_DIALOG->A1o()V"
internal const val SYNTHETIC_UNSEND_MORE_SUCCESS = "$UM_CALLBACK->onSuccess()V"
internal const val SYNTHETIC_UNSEND_MORE_FAILURE = "$UM_CALLBACK->Ede(Ljava/lang/String;Z)V"

/** The sites in the order the finder hands them over: the dialog, its middle button, the unsend's success and failure. */
private val UM_SITES = listOf(SYNTHETIC_UNSEND_MORE_CREATE, SYNTHETIC_UNSEND_MORE_PICK, SYNTHETIC_UNSEND_MORE_SUCCESS, SYNTHETIC_UNSEND_MORE_FAILURE)

private const val UM_UNSEND = "$UM_CONTROLLER->A02(Landroid/content/Context;$FB_USER_SESSION${MESSAGE}ZZ)V"
private const val UM_REFUSED = "$UM_REFUSED_OWNER->A04($MESSAGE)Z"
private const val UM_CHECK_ID = "$UM_CHECK->A00($FB_USER_SESSION$UM_HELPER$MESSAGE$THREAD_SUMMARY)Z"
private const val UM_PARAMS_INIT = "$CONFIRM_PARAMS-><init>($UM_KIND$UM_KIND$UM_STRING$UM_STRING$UM_STRING$UM_STRING${UM_STRING}Z)V"
private const val UM_LABEL_FIELD = "$CONFIRM_PARAMS->A05:$UM_STRING"
private const val UM_HOLDER_FIELD = "$UNSEND_DIALOG->A00:$UM_HOLDER"
private const val UM_CONTROLLER_FIELD = "$UM_HOLDER->A00:$UM_CONTROLLER"
private const val UM_SESSION_FIELD = "$UNSEND_DIALOG->A01:$FB_USER_SESSION"
private const val UM_MESSAGE_FIELD = "$UNSEND_DIALOG->A02:$MESSAGE"
private const val UM_FLAG_FIELD = "$UNSEND_DIALOG->A04:Z"
private const val UM_ARGUMENTS_FIELD = "$UM_FRAGMENT->mArguments:Landroid/os/Bundle;"
private const val UM_GET_BOOLEAN = "Landroid/os/BaseBundle;->getBoolean(Ljava/lang/String;Z)Z"
private const val UM_PARAMS_CALL = "invoke-direct/range {v0 .. v8}, $UM_PARAMS_INIT"
private const val UM_LABEL_READ = "iget-object v2, v1, $UM_LABEL_FIELD"
private const val UM_REFUSAL = "invoke-static {p2}, $UM_REFUSED\nmove-result v0\nif-nez v0, :no\n"
private const val UM_ID_HELPER_OWNER = "LX/UmSenderId;"
private const val UM_ID_HELPER = "$UM_ID_HELPER_OWNER->A00($PARTICIPANT_INFO)$UM_STRING"
private const val UM_FACTORY = "$UM_LISTENER->A00(Ljava/lang/Object;I)$UM_LISTENER"
private const val UM_INLINE_LISTENER = "new-instance v3, $UM_LISTENER\nconst/4 v4, 0x1\ninvoke-direct {v3, p0, v4}, $UM_LISTENER-><init>(Ljava/lang/Object;I)V"
private const val UM_INLINE_ID = "iget-object v0, v0, $PARTICIPANT_INFO->A0F:$USER_KEY\niget-object v0, v0, $USER_KEY->id:$UM_STRING"

/** The params' constructor: the title and the middle button's label kept in their fields. */
private val UM_PARAMS_BODY = """
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    iput-object p3, p0, $CONFIRM_PARAMS->A07:$UM_STRING
    iput-object p5, p0, $UM_LABEL_FIELD
    return-void
""".trimIndent()

/** The unsend dialog's onCreate: params with no middle label (v5), and a branch past the call that has to keep its landing. */
private val UM_CREATE_BODY = """
    invoke-super {p0, p1}, $CONFIRM_DIALOG->onCreate(Landroid/os/Bundle;)V
    new-instance v0, $CONFIRM_PARAMS
    sget-object v1, $UM_KIND->A00:$UM_KIND
    move-object v2, v1
    const-string v3, "Unsend"
    const-string v4, "Unsend for everyone?"
    const/4 v5, 0x0
    const-string v6, "Cancel"
    const/4 v7, 0x0
    const/4 v8, 0x0
    $UM_PARAMS_CALL
    if-eqz p1, :keep
    const/4 v9, 0x1
    :keep
    iput-object v0, p0, $CONFIRM_DIALOG->A00:$CONFIRM_PARAMS
    return-void
""".trimIndent()

/** The unsend dialog's confirm: the cutover flag off its arguments, then Messenger's unsend with the dialog's own flag. */
private val UM_CONFIRM_BODY = """
    iget-object v0, p0, $UM_HOLDER_FIELD
    iget-object v1, p0, $UM_SESSION_FIELD
    iget-object v2, p0, $UM_ARGUMENTS_FIELD
    const/4 v4, 0x0
    if-eqz v2, :read
    const-string v3, "isCutoverThread"
    invoke-virtual {v2, v3, v4}, $UM_GET_BOOLEAN
    move-result v4
    :read
    invoke-virtual {p0}, $UM_FRAGMENT->requireContext()Landroid/content/Context;
    move-result-object v9
    iget-object v8, v0, $UM_CONTROLLER_FIELD
    move-object v10, v1
    iget-object v11, p0, $UM_MESSAGE_FIELD
    move v12, v4
    iget-boolean v13, p0, $UM_FLAG_FIELD
    invoke-virtual/range {v8 .. v13}, $UM_UNSEND
    return-void
""".trimIndent()

/** The confirm dialog's builder: the middle label goes on a button whose listener is made for case 1. */
private val UM_BUILDER_BODY = """
    new-instance v0, $UM_BUILDER
    iget-object v1, p0, $CONFIRM_DIALOG->A00:$CONFIRM_PARAMS
    $UM_LABEL_READ
    if-eqz v2, :no_middle
    new-instance v3, $UM_LISTENER
    const/4 v4, 0x1
    invoke-direct {v3, p0, v4}, $UM_LISTENER-><init>(Ljava/lang/Object;I)V
    invoke-virtual {v0, v3, v2}, $UM_BUILDER->A00(${UM_ON_CLICK}Ljava/lang/CharSequence;)V
    :no_middle
    const/4 v0, 0x0
    return-object v0
""".trimIndent()

/** The listener's onClick: case 0 is the confirm, case 1 the middle button. */
private val UM_LISTENER_BODY = """
    iget v0, p0, $UM_LISTENER->A00:I
    packed-switch v0, :cases
    return-void
    :positive
    iget-object v1, p0, $UM_LISTENER->A01:Ljava/lang/Object;
    check-cast v1, $CONFIRM_DIALOG
    invoke-virtual {v1}, $CONFIRM_DIALOG->A1n()V
    return-void
    :middle
    iget-object v1, p0, $UM_LISTENER->A01:Ljava/lang/Object;
    check-cast v1, $CONFIRM_DIALOG
    invoke-virtual {v1}, $CONFIRM_DIALOG->A1o()V
    return-void
    :cases
    .packed-switch 0x0
        :positive
        :middle
    .end packed-switch
""".trimIndent()

/** Messenger's unsend: the message's id read first, then the callback its answer goes to. */
private val UM_UNSEND_BODY = """
    iget-object v0, p3, $MESSAGE->A1m:$UM_STRING
    new-instance v1, $UM_CALLBACK
    return-void
""".trimIndent()

private val UM_FAILURE_BODY = """
    const-string v0, "$UNSEND_FAILURE"
    return-void
""".trimIndent()

/** Messenger's can-unsend check, cut down to its message reads: refused, the unsend state, the server id, the sender. */
private val UM_CHECK_BODY = UM_REFUSAL + """
    iget-object v0, p2, $MESSAGE->A28:$UM_STRING
    if-eqz v0, :mine_check
    const-string v1, "can_unsend"
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :no
    :mine_check
    iget-object v0, p2, $MESSAGE->A1m:$UM_STRING
    if-eqz v0, :no
    const-string v1, "mid."
    invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :no
    iget-object v0, p2, $MESSAGE->A0T:$PARTICIPANT_INFO
    if-nez v0, :sender
    iget-object v0, p2, $MESSAGE->A0U:$PARTICIPANT_INFO
    :sender
    iget-object v0, v0, $PARTICIPANT_INFO->A0F:$USER_KEY
    iget-object v0, v0, $USER_KEY->id:$UM_STRING
    if-eqz v0, :no
    const/4 v0, 0x1
    return v0
    :no
    const/4 v0, 0x0
    return v0
""".trimIndent()

/** The listener's own factory, which 497's builders call instead of making it in place. */
private val UM_FACTORY_BODY = """
    new-instance v0, $UM_LISTENER
    invoke-direct {v0, p0, p1}, $UM_LISTENER-><init>(Ljava/lang/Object;I)V
    return-object v0
""".trimIndent()

/** The sender's id read in a helper of its own, the way 497's can-unsend check does it. */
private val UM_ID_HELPER_BODY = """
    if-eqz p0, :none
    iget-object v0, p0, $PARTICIPANT_INFO->A0F:$USER_KEY
    iget-object v0, v0, $USER_KEY->id:$UM_STRING
    return-object v0
    :none
    const/4 v0, 0x0
    return-object v0
""".trimIndent()

/** The builder as 497 has it: the middle button's listener comes from the listener's factory. */
private fun umFactoryBuilder() = changed(UM_BUILDER_BODY, UM_INLINE_LISTENER, "const/4 v4, 0x1\ninvoke-static {p0, v4}, $UM_FACTORY\nmove-result-object v3")

/** The can-unsend check as 497 has it: the sender's id comes from the helper. */
private fun umHelperCheck() = changed(UM_CHECK_BODY, UM_INLINE_ID, "invoke-static {v0}, $UM_ID_HELPER\nmove-result-object v0")

private fun umField(owner: String, name: String, type: String, flags: Int = UM_PUBLIC) = ImmutableField(owner, name, type, flags, null, null, null)

/**
 * The unsend dialog with its confirm dialog, params, builder and listener, Messenger's unsend with its callback, and the
 * can-unsend check, beside [messageLogFixture] and [quietSenderFixture], whose Message and ParticipantInfo it reads.
 */
internal fun unsendMoreFixture(
    create: String = UM_CREATE_BODY,
    confirm: String = UM_CONFIRM_BODY,
    builder: String = UM_BUILDER_BODY,
    listener: String = UM_LISTENER_BODY,
    paramsCtor: String = UM_PARAMS_BODY,
    unsend: String = UM_UNSEND_BODY,
    failure: String = UM_FAILURE_BODY,
    check: String = UM_CHECK_BODY,
    factory: String = UM_FACTORY_BODY,
    idHelper: String = UM_ID_HELPER_BODY,
    pick: String = "return-void",
    pickRegisters: Int = 1,
    successRegisters: Int = 3,
    dialogSuper: String = CONFIRM_DIALOG,
    sessionFlags: Int = UM_PUBLIC,
    userIdFlags: Int = UM_PUBLIC,
): List<MutableClass> = listOf(
    fixtureClass(UNSEND_DIALOG, listOf(
        fixtureMethod(SYNTHETIC_UNSEND_MORE_CREATE, create, registers = 12),
        fixtureMethod("$UNSEND_DIALOG->A1n()V", confirm, registers = 15),
    ), superclass = dialogSuper, extraFields = listOf(umField(UNSEND_DIALOG, "A00", UM_HOLDER),
        umField(UNSEND_DIALOG, "A01", FB_USER_SESSION, sessionFlags), umField(UNSEND_DIALOG, "A02", MESSAGE), umField(UNSEND_DIALOG, "A04", "Z"))),
    fixtureClass(CONFIRM_DIALOG, listOf(
        fixtureMethod(SYNTHETIC_UNSEND_MORE_PICK, pick, registers = pickRegisters),
        fixtureMethod("$CONFIRM_DIALOG->A1n()V", "return-void", registers = 2),
        fixtureMethod("$CONFIRM_DIALOG->A0w(Landroid/os/Bundle;)Landroid/app/Dialog;", builder, registers = 7),
    ), superclass = UM_FRAGMENT, extraFields = listOf(umField(CONFIRM_DIALOG, "A00", CONFIRM_PARAMS))),
    fixtureClass(CONFIRM_PARAMS, listOf(fixtureMethod(UM_PARAMS_INIT, paramsCtor, registers = 9)),
        extraFields = listOf(umField(CONFIRM_PARAMS, "A05", UM_STRING), umField(CONFIRM_PARAMS, "A07", UM_STRING))),
    fixtureClass(UM_LISTENER, listOf(
        fixtureMethod("$UM_LISTENER-><init>(Ljava/lang/Object;I)V", "invoke-direct {p0}, Ljava/lang/Object;-><init>()V\nreturn-void", registers = 3),
        fixtureMethod("$UM_LISTENER->onClick(Landroid/content/DialogInterface;I)V", listener, registers = 5),
        fixtureMethod(UM_FACTORY, factory, registers = 3, flags = UM_PUBLIC_STATIC),
    ), interfaces = listOf(UM_ON_CLICK), extraFields = listOf(umField(UM_LISTENER, "A00", "I"), umField(UM_LISTENER, "A01", "Ljava/lang/Object;"))),
    fixtureClass(UM_HOLDER, extraFields = listOf(umField(UM_HOLDER, "A00", UM_CONTROLLER))),
    fixtureClass(UM_CONTROLLER, listOf(fixtureMethod(UM_UNSEND, unsend, registers = 8))),
    fixtureClass(UM_CALLBACK, listOf(
        fixtureMethod(SYNTHETIC_UNSEND_MORE_SUCCESS, "return-void", registers = successRegisters),
        fixtureMethod(SYNTHETIC_UNSEND_MORE_FAILURE, failure, registers = 5),
    )),
    fixtureClass(UM_CHECK, listOf(fixtureMethod(UM_CHECK_ID, check, registers = 7, flags = UM_PUBLIC_STATIC))),
    fixtureClass(UM_REFUSED_OWNER, listOf(fixtureMethod(UM_REFUSED, "const/4 v0, 0x0\nreturn v0", registers = 2, flags = UM_PUBLIC_STATIC))),
    fixtureClass(UM_ID_HELPER_OWNER, listOf(fixtureMethod(UM_ID_HELPER, idHelper, registers = 2, flags = UM_PUBLIC_STATIC))),
    fixtureClass(USER_KEY, extraFields = listOf(umField(USER_KEY, "id", UM_STRING, userIdFlags))),
    fixtureClass(UM_FRAGMENT, extraFields = listOf(umField(UM_FRAGMENT, "mArguments", "Landroid/os/Bundle;"))),
)

/** Everything the recipe reads: the unsend's classes, and the message log's for the text and the sender. */
private fun umClasses(classes: List<MutableClass> = unsendMoreFixture()): List<MutableClass> = messageLogFixture() + quietSenderFixture() + classes

/** The extension's stub as it ships: static, answering nothing. */
internal fun unsendMoreStub(id: String): MutableMethod = pinnedBarStub(id)

private fun umSite(classes: List<ClassDef>, id: String): MutableMethod =
    classes.flatMap { it.methods }.single { it.hookId() == id } as MutableMethod

private fun MutableMethod.umCode() = implementation!!.instructions.toList()

private fun List<Instruction>.umNoNops() = filter { it.opcode != Opcode.NOP }

/** 591's armeabi-v7a middle button handler: another confirm dialog's own handler folded in behind a type check, nothing for the rest. */
private val UM_MERGED_PICK_BODY = """
    instance-of v0, p0, LX/PaymentsConfirm;
    if-eqz v0, :other
    invoke-virtual {p0}, $CONFIRM_DIALOG->A1n()V
    :other
    return-void
""".trimIndent()

private fun Instruction.umRef() = (this as? ReferenceInstruction)?.reference?.toString()

/** The field and method references, in order. */
private fun List<Instruction>.umMembers() =
    mapNotNull { (it as? ReferenceInstruction)?.reference?.takeIf { r -> r is FieldReference || r is MethodReference }?.toString() }

private fun Instruction.umArgs(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

private val UM_TABLES = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA)

private fun List<Instruction>.umBranches() = indices
    .filter { this[it] is BuilderOffsetInstruction && this[it].opcode !in UM_TABLES }
    .associateWith { (this[it] as BuilderOffsetInstruction).target.location.index }

/** Each stock branch moved by [size] wherever it or its landing sits at or past [at]. */
private fun Map<Int, Int>.umShifted(at: Int, size: Int) =
    entries.associate { (from, to) -> (if (from >= at) from + size else from) to (if (to >= at) to + size else to) }

private fun changed(body: String, from: String, to: String): String {
    assertEquals(1, body.split(from).size - 1, from)
    return body.replace(from, to)
}

private fun injectUnsendMore(sites: List<MutableMethod>) = injectControl(UNSEND_MORE, mapOf(UNSEND_MORE to sites))

/** Two instructions in front of the params call: the extension's label off p0, into the register the call takes it in. */
private fun assertLabelHook(method: MutableMethod, before: List<Instruction>, branches: Map<Int, Int>, label: String) {
    val at = before.indices.single { before[it].umRef()?.startsWith("$CONFIRM_PARAMS-><init>(") == true }
    val register = before[at].umArgs()[5]
    val after = method.umCode()
    assertEquals(before.umNoNops().size + 2, after.umNoNops().size, label)
    assertEquals(Opcode.INVOKE_STATIC_RANGE, after[at].opcode, label)
    assertEquals(UNSEND_MORE_LABEL, after[at].umRef(), label)
    assertEquals(listOf(method.parameterRegister(0)), after[at].umArgs(), label)
    assertEquals(Opcode.MOVE_RESULT_OBJECT, after[at + 1].opcode, label)
    assertEquals(register, (after[at + 1] as OneRegisterInstruction).registerA, label)
    assertSame(before[at], after[at + 2], label)
    assertTrue(at + 2 !in method.jumpTargets() && at !in method.jumpTargets(), "$label: nothing jumps past the label read")
    assertStockKept(before.umNoNops(), (after.take(at) + after.drop(at + 2)).umNoNops(), label)
    assertEquals(branches.umShifted(at, 2), after.umBranches(), "$label: stock branches")
    assertEquals(1, after.count { it.umRef() == UNSEND_MORE_LABEL }, label)
}

/**
 * An empty handler gets one call in front of its return, told the dialog. A merged one gets four instructions: the
 * extension asked with the dialog, and a return when it took the tap.
 */
private fun assertPickHook(method: MutableMethod, before: List<Instruction>, branches: Map<Int, Int>, label: String) {
    val after = method.umCode()
    assertEquals(Opcode.INVOKE_STATIC_RANGE, after[0].opcode, label)
    assertEquals(UNSEND_MORE_PICKED, after[0].umRef(), label)
    assertEquals(listOf(method.parameterRegister(0)), after[0].umArgs(), label)
    assertEquals(1, after.count { it.umRef() == UNSEND_MORE_PICKED }, label)
    if (before.size == 1) {
        assertEquals(listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.RETURN_VOID), after.map { it.opcode }, label)
        assertSame(before[0], after[1], label)
        return
    }
    assertEquals(before.umNoNops().size + 4, after.umNoNops().size, label)
    assertEquals(Opcode.MOVE_RESULT, after[1].opcode, label)
    assertEquals(0, (after[1] as OneRegisterInstruction).registerA, label)
    assertEquals(Opcode.IF_EQZ, after[2].opcode, label)
    assertEquals(4, (after[2] as BuilderOffsetInstruction).target.location.index, "$label: a no goes on to the stock handler")
    assertEquals(Opcode.RETURN_VOID, after[3].opcode, label)
    assertSame(before[0], after[4], label)
    assertStockKept(before.umNoNops(), after.drop(4).umNoNops(), label)
    assertEquals(branches.umShifted(0, 4), after.umBranches() - 2, "$label: stock branches")
}

/** Three instructions at the top: the callback copied into v0, how it went into v1, and the call. */
private fun assertAnswerHook(method: MutableMethod, before: List<Instruction>, branches: Map<Int, Int>, went: Int, label: String) {
    val after = method.umCode()
    assertEquals(before.umNoNops().size + 3, after.umNoNops().size, label)
    assertEquals(Opcode.MOVE_OBJECT_FROM16, after[0].opcode, label)
    assertEquals(listOf(0, method.parameterRegister(0)), (after[0] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) }, label)
    assertEquals(Opcode.CONST_4, after[1].opcode, label)
    assertEquals(listOf(1, went), listOf((after[1] as OneRegisterInstruction).registerA, (after[1] as NarrowLiteralInstruction).narrowLiteral), label)
    assertEquals(UNSEND_MORE_FINISHED, after[2].umRef(), label)
    assertEquals(listOf(0, 1), after[2].umArgs(), label)
    assertSame(before[0], after[3], label)
    assertStockKept(before.umNoNops(), after.drop(3).umNoNops(), label)
    assertEquals(branches.umShifted(0, 3), after.umBranches(), "$label: stock branches")
    assertEquals(1, after.count { it.umRef() == UNSEND_MORE_FINISHED }, label)
}

private fun assertAllFourHooks(sites: List<MutableMethod>, before: List<List<Instruction>>, branches: List<Map<Int, Int>>, label: String) {
    assertLabelHook(sites[0], before[0], branches[0], label)
    assertPickHook(sites[1], before[1], branches[1], label)
    assertAnswerHook(sites[2], before[2], branches[2], 1, "$label success")
    assertAnswerHook(sites[3], before[3], branches[3], 0, "$label failure")
}

class UnsendMoreTest {
    @BeforeTest fun profile() {
        activeProfile = SYNTHETIC_PROFILE
    }

    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
        unsendMoreRecipe = null
        messageLogContract = null
        quietChatContract = null
        activeStringTables = emptyMap()
    }

    @Test fun theFinderAndItsMirrorTakeTheDialogItsMiddleButtonAndTheUnsendsAnswer() {
        val found = mirroredControls(umClasses())
        assertEquals(UM_SITES.toSet(), found.getValue(UNSEND_MORE).map { it.hookId() }.toSet())
        validateControls(found, setOf(UNSEND_MORE))
    }

    // 590 (UnsendMessageDialogFragment.A1z) looks the cutover flag's key up in a string table.
    @Test fun aCutoverKeyFromAStringTableCounts() {
        val keys = "LX/8Uu;->A00(I)Ljava/lang/String;"
        val table = fixtureClass("LX/8Uu;", listOf(fixtureMethod(keys, """
            packed-switch p0, :keys
            const-string v0, ""
            return-object v0
            :group
            const-string v0, "isGroupThread"
            return-object v0
            :cutover
            const-string v0, "isCutoverThread"
            return-object v0
            :keys
            .packed-switch 0x6c0
                :group
                :cutover
            .end packed-switch
        """.trimIndent(), 1, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)))
        fun pooled(key: Int) = changed(UM_CONFIRM_BODY, "const-string v3, \"isCutoverThread\"", "const/16 v3, $key\ninvoke-static {v3}, $keys\nmove-result-object v3")
        val found = mirroredControls(umClasses(unsendMoreFixture(confirm = pooled(0x6c1))) + table)
        assertEquals(UM_SITES.toSet(), found.getValue(UNSEND_MORE).map { it.hookId() }.toSet())
        validateControls(found, setOf(UNSEND_MORE))
        // Another key, or no table to read it in, isn't the cutover flag.
        val cases = mapOf(
            "another key" to umClasses(unsendMoreFixture(confirm = pooled(0x6c0))) + table,
            "no table" to umClasses(unsendMoreFixture(confirm = pooled(0x6c1))),
        )
        for ((case, classes) in cases) assertEquals(emptyList(), mirroredControls(classes).getValue(UNSEND_MORE).map { it.hookId() }, case)
    }

    @Test fun a497BuildsFactoryListenerAndSenderIdHelperResolveTheSame() {
        val inline = assertNotNull(resolveUnsendMore(umClasses())).sender
        val shapes = listOf(
            "the listener from its factory" to unsendMoreFixture(builder = umFactoryBuilder()),
            "the sender id from a helper" to unsendMoreFixture(check = umHelperCheck()),
            "both" to unsendMoreFixture(builder = umFactoryBuilder(), check = umHelperCheck()),
        )
        for ((shape, fixture) in shapes) {
            val found = mirroredControls(umClasses(fixture))
            assertEquals(UM_SITES.toSet(), found.getValue(UNSEND_MORE).map { it.hookId() }.toSet(), shape)
            val sender = assertNotNull(resolveUnsendMore(umClasses(fixture)), shape).sender
            assertEquals(listOf(inline.refused, inline.allowed, inline.serverId, inline.preferred, inline.fallback, inline.userKey, inline.userId),
                listOf(sender.refused, sender.allowed, sender.serverId, sender.preferred, sender.fallback, sender.userKey, sender.userId), shape)
        }
    }

    @Test fun theRecipeNamesTheUnsendAndWhatTheCanUnsendCheckReads() {
        val recipe = assertNotNull(resolveUnsendMore(umClasses()))
        assertEquals(UM_SITES, recipe.sites.map { it.hookId() })
        assertEquals(listOf(UM_HOLDER_FIELD, UM_CONTROLLER_FIELD, UM_SESSION_FIELD, UM_FLAG_FIELD, UM_ARGUMENTS_FIELD, UM_UNSEND),
            listOf(recipe.holder, recipe.controller, recipe.session, recipe.flag, recipe.arguments, recipe.unsend))
        assertEquals("$MESSAGE->A1m:$UM_STRING", recipe.messageId)
        assertEquals(listOf("$MESSAGE->A0n:$SECRET_STRING", "$SECRET_STRING->A00:$UM_STRING"), listOf(recipe.textBody, recipe.textSecret))
        val sender = recipe.sender
        assertEquals(listOf(UM_REFUSED, "$MESSAGE->A28:$UM_STRING", "$MESSAGE->A1m:$UM_STRING", "$MESSAGE->A0T:$PARTICIPANT_INFO",
            "$MESSAGE->A0U:$PARTICIPANT_INFO", "$PARTICIPANT_INFO->A0F:$USER_KEY", "$USER_KEY->id:$UM_STRING"),
            listOf(sender.refused, sender.allowed, sender.serverId, sender.preferred, sender.fallback, sender.userKey, sender.userId))
    }

    @Test fun eachHookGoesInWhereItsStockSiteIs() {
        val classes = umClasses()
        assertEquals(UM_SITES, findUnsendMore(classes).map { it.hookId() })
        val sites = UM_SITES.map { umSite(classes, it) }
        val before = sites.map { it.umCode() }
        // Branch targets are live labels, so their stock landings are read before anything goes in.
        val branches = before.map { it.umBranches() }
        assertTrue(branches[0].isNotEmpty())
        injectUnsendMore(sites)
        assertAllFourHooks(sites, before, branches, "fixture")
        // The onCreate's middle label is v5, the sixth register of the params call.
        assertEquals(5, (sites[0].umCode()[11] as OneRegisterInstruction).registerA)
    }

    @Test fun theMergedMiddleButtonAsksTheExtensionAndKeepsItsOwnBranches() {
        val classes = umClasses(unsendMoreFixture(pick = UM_MERGED_PICK_BODY, pickRegisters = 2))
        val found = mirroredControls(classes)
        assertEquals(UM_SITES.toSet(), found.getValue(UNSEND_MORE).map { it.hookId() }.toSet())
        validateControls(found, setOf(UNSEND_MORE))
        val sites = UM_SITES.map { umSite(classes, it) }
        val before = sites.map { it.umCode() }
        val branches = before.map { it.umBranches() }
        assertTrue(branches[1].isNotEmpty())
        injectUnsendMore(sites)
        assertAllFourHooks(sites, before, branches, "merged")
        val once = sites.map { it.umCode() }
        injectUnsendMore(sites)
        assertEquals(once.map { it.size }, sites.map { it.umCode().size }, "second pass")
    }

    @Test fun aSecondPassLeavesEveryHookAlone() {
        val classes = umClasses()
        findUnsendMore(classes)
        val sites = UM_SITES.map { umSite(classes, it) }
        injectUnsendMore(sites)
        val once = sites.map { it.umCode() }
        injectUnsendMore(sites)
        for (site in sites) site.injectUnsendMore()
        val twice = sites.map { it.umCode() }
        for ((a, b) in once.zip(twice)) {
            assertEquals(a.size, b.size)
            a.zip(b).forEachIndexed { i, (x, y) -> assertSame(x, y, "instruction $i") }
        }
    }

    @Test fun aBuildOfAnotherShapeGetsNoHooks() {
        val cases = listOf(
            "the middle label kept nowhere" to unsendMoreFixture(paramsCtor = changed(UM_PARAMS_BODY, "iput-object p5,", "iput-object p4,")),
            "the middle label read twice" to unsendMoreFixture(builder = changed(UM_BUILDER_BODY, UM_LABEL_READ, "$UM_LABEL_READ\n$UM_LABEL_READ")),
            "a listener made for a case it lacks" to unsendMoreFixture(builder = changed(UM_BUILDER_BODY, "const/4 v4, 0x1", "const/4 v4, 0x2")),
            "a factory listener made for a case it lacks" to unsendMoreFixture(builder = changed(umFactoryBuilder(), "const/4 v4, 0x1", "const/4 v4, 0x2")),
            "a listener factory that does more than make it" to unsendMoreFixture(builder = umFactoryBuilder(),
                factory = changed(UM_FACTORY_BODY, "return-object v0", "iput p1, v0, $UM_LISTENER->A00:I\nreturn-object v0")),
            "a sender id helper that does more than read the id" to unsendMoreFixture(check = umHelperCheck(),
                idHelper = changed(UM_ID_HELPER_BODY, "return-object v0\n:none", "invoke-static {p0}, $UM_REFUSED_OWNER->log(Ljava/lang/Object;)V\nreturn-object v0\n:none")),
            "the middle case calling the confirm the unsend dialog has" to unsendMoreFixture(listener = changed(UM_LISTENER_BODY,
                "invoke-virtual {v1}, $CONFIRM_DIALOG->A1o()V", "invoke-virtual {v1}, $CONFIRM_DIALOG->A1n()V")),
            "a branch onto the params call" to unsendMoreFixture(create = changed(UM_CREATE_BODY, "const/4 v8, 0x0\n",
                "const/4 v8, 0x0\nif-eqz p1, :site\nconst/4 v9, 0x1\n:site\n")),
            "two params made in onCreate" to unsendMoreFixture(create = changed(UM_CREATE_BODY, UM_PARAMS_CALL, "$UM_PARAMS_CALL\n$UM_PARAMS_CALL")),
            "the unsend dialog under another class" to unsendMoreFixture(dialogSuper = "Ljava/lang/Object;"),
            "no cutover flag" to unsendMoreFixture(confirm = changed(UM_CONFIRM_BODY, "\"isCutoverThread\"", "\"isGroupThread\"")),
            "the last flag not off the dialog" to unsendMoreFixture(confirm = changed(UM_CONFIRM_BODY, "iget-boolean v13, p0, $UM_FLAG_FIELD", "const/4 v13, 0x0")),
            "the unsend reading the thread first" to unsendMoreFixture(unsend = "iget-object v0, p3, $MESSAGE->A0e:$THREAD_KEY_TYPE\n$UM_UNSEND_BODY"),
            "the answer going to another callback" to unsendMoreFixture(unsend = changed(UM_UNSEND_BODY, "new-instance v1, $UM_CALLBACK",
                "new-instance v1, Ljava/lang/Object;")),
            "no failure log" to unsendMoreFixture(failure = changed(UM_FAILURE_BODY, UNSEND_FAILURE, "UnsendMessageUIController::other")),
            "a middle button that does something" to unsendMoreFixture(pick = "invoke-virtual {p0}, $CONFIRM_DIALOG->A1n()V\nreturn-void"),
            "a merged middle button with no local" to unsendMoreFixture(pick = UM_MERGED_PICK_BODY.replace("v0", "p0")),
            "a merged middle button asking about another object" to unsendMoreFixture(pick = changed(UM_MERGED_PICK_BODY,
                "instance-of v0, p0", "instance-of v0, v1"), pickRegisters = 3),
            "a merged middle button that knows the unsend dialog" to unsendMoreFixture(pick = changed(UM_MERGED_PICK_BODY,
                "LX/PaymentsConfirm;", UNSEND_DIALOG), pickRegisters = 2),
            "one local in the success" to unsendMoreFixture(successRegisters = 2),
            "a private account field" to unsendMoreFixture(sessionFlags = AccessFlags.PRIVATE.value),
            "a private user id" to unsendMoreFixture(userIdFlags = AccessFlags.PRIVATE.value),
            "the check without its refusal" to unsendMoreFixture(check = changed(UM_CHECK_BODY, UM_REFUSAL, "")),
            "the check reading one sender twice" to unsendMoreFixture(check = changed(UM_CHECK_BODY,
                "iget-object v0, p2, $MESSAGE->A0U:$PARTICIPANT_INFO", "iget-object v0, p2, $MESSAGE->A0T:$PARTICIPANT_INFO")),
            "the check without its server id test" to unsendMoreFixture(check = changed(UM_CHECK_BODY, "\"mid.\"", "\"m.\"")),
        )
        for ((case, fixture) in cases) {
            val classes = umClasses(fixture)
            assertEquals(emptyList(), findUnsendMore(classes).map { it.hookId() }, case)
            assertNull(unsendMoreRecipe, case)
            assertEquals(emptyList(), mirroredControls(classes).getValue(UNSEND_MORE).map { it.hookId() }, case)
        }
        // Without the message log's contract there's no text to list the messages by.
        assertNull(resolveUnsendMore(umClasses(), log = null))
        assertEquals(emptyList(), findUnsendMore(umClasses(), log = null))
    }

    @Test fun aMethodThatChangedAfterDiscoveryIsRefusedAndLeftAsItWas() {
        val classes = umClasses()
        findUnsendMore(classes)
        val cases = listOf(
            Triple("the dialog without its params call", 0, fixtureMethod(SYNTHETIC_UNSEND_MORE_CREATE, "return-void", registers = 12)),
            Triple("the middle button that does something", 1, fixtureMethod(SYNTHETIC_UNSEND_MORE_PICK,
                "invoke-virtual {p0}, $CONFIRM_DIALOG->A1n()V\nreturn-void", registers = 1)),
            Triple("the success with one local", 2, fixtureMethod(SYNTHETIC_UNSEND_MORE_SUCCESS, "return-void", registers = 2)),
            Triple("the failure without its log", 3, fixtureMethod(SYNTHETIC_UNSEND_MORE_FAILURE, "const-string v0, \"other\"\nreturn-void", registers = 5)),
        )
        for ((case, slot, changedMethod) in cases) {
            val sites = UM_SITES.indices.map { if (it == slot) changedMethod else MutableMethod(umSite(classes, UM_SITES[it])) }
            val before = sites.map { it.umCode() }
            assertFailsWith<PatchException>(case) { injectUnsendMore(sites) }
            assertEquals(before, sites.map { it.umCode() }, case)
        }
    }

    @Test fun theStubsAreFilledInWithThisBuildsUnsendAndReads() {
        val recipe = assertNotNull(resolveUnsendMore(umClasses()))
        val built = unsendMoreBuilders(recipe) { unsendMoreStub(it) }
        assertEquals(UNSEND_MORE_STUBS, built.map { it.first.hookId() })
        assertEquals(UNSEND_MORE_STUBS, built.map { it.second.hookId() })
        assertTrue(built.all { AccessFlags.STATIC.isSet(it.second.accessFlags) })
        val (sent, read, said, from) = built.map { it.second.umCode() }

        assertEquals(listOf(recipe.holder, recipe.controller, recipe.session, recipe.arguments, UM_GET_BOOLEAN, recipe.flag, recipe.unsend),
            sent.umMembers())
        val unsend = sent.single { it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
        assertEquals((5..10).toList(), unsend.umArgs())
        val flagRead = sent.indexOfFirst { it.opcode == Opcode.IGET_BOOLEAN }
        assertEquals(mapOf(sent.indexOfFirst { it.opcode == Opcode.IF_EQZ } to flagRead), sent.umBranches(), "no arguments skip to the flag")

        assertEquals(listOf(recipe.messageId), read.umMembers())
        assertEquals(listOf(Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT), read.map { it.opcode })

        assertEquals(listOf(recipe.textBody, recipe.textSecret), said.umMembers())
        assertEquals(setOf(said.lastIndex), said.umBranches().values.toSet(), "no text answers null")

        val check = recipe.sender
        assertEquals(listOf(check.refused, check.allowed, "Ljava/lang/String;->equals(Ljava/lang/Object;)Z", check.serverId,
            "Ljava/lang/String;->startsWith(Ljava/lang/String;)Z", check.preferred, check.fallback, check.userKey, check.userId), from.umMembers())
        val readId = from.indexOfFirst { it.umRef() == check.serverId }
        val readUser = from.indexOfFirst { it.umRef() == check.fallback } + 1
        val branches = from.umBranches()
        assertEquals(8, branches.size)
        assertEquals(setOf(readId, readUser, from.lastIndex), branches.values.toSet())
        assertEquals(Opcode.RETURN_OBJECT, from.last().opcode)
        // Only the user id read writes the answer, so every other way out answers null.
        assertEquals(listOf(check.userId), from.filter { it.opcode == Opcode.IGET_OBJECT && (it as OneRegisterInstruction).registerA == 0 }
            .map { it.umRef() })
    }

    @Test fun aChangedOrMissingStubStopsTheBuild() {
        val recipe = assertNotNull(resolveUnsendMore(umClasses()))
        for (id in UNSEND_MORE_STUBS) {
            val body = if (id == UNSEND_MORE_SEND) "nop\nreturn-void" else "const/4 v0, 0x1\nreturn-object v0"
            val cases = listOf<Pair<String, (String) -> MutableMethod?>>(
                "not static" to { s -> if (s == id) pinnedBarStub(s, flags = UM_PUBLIC) else unsendMoreStub(s) },
                "private" to { s -> if (s == id) pinnedBarStub(s, flags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value) else unsendMoreStub(s) },
                "with a body" to { s -> if (s == id) pinnedBarStub(s, body = body) else unsendMoreStub(s) },
                "missing" to { s -> if (s == id) null else unsendMoreStub(s) },
            )
            for ((case, stub) in cases) assertFailsWith<PatchException>("$id $case") { unsendMoreBuilders(recipe, stub) }
        }
    }

    @Tag("native") @Test fun everySupportedBuildGetsAllFourHooksAndItsStubs() {
        val apks = stockApksByProfile()
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val classes = StockFixtureCache.classes(apk)
            // 590 looks the cutover flag's key up in a string table, which findControls reads before it asks the finder.
            activeStringTables = redexStringTables(classes)
            val found = findUnsendMore(classes)
            val recipe = assertNotNull(unsendMoreRecipe, code)
            assertEquals(activeProfile.hooks.getValue(UNSEND_MORE), found.map { it.hookId() }.toSet(), code)
            validateControls(mapOf(UNSEND_MORE to found), setOf(UNSEND_MORE))
            val sites = found.map { MutableMethod(it) }
            val before = sites.map { it.umCode() }
            val branches = before.map { it.umBranches() }
            injectUnsendMore(sites)
            assertAllFourHooks(sites, before, branches, code)
            injectUnsendMore(sites)
            // The middle button gets one instruction when Messenger left it empty and four when it's merged.
            assertEquals(listOf(2, if (before[1].size == 1) 1 else 4, 3, 3).zip(before).map { (added, stock) -> stock.umNoNops().size + added },
                sites.map { it.umCode().umNoNops().size }, "$code second pass")
            assertEquals(UNSEND_MORE_STUBS, unsendMoreBuilders(recipe) { unsendMoreStub(it) }.map { it.second.hookId() }, code)
        }
    }
}
