package app.tweakbox.patches.reddit.chat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MARKS = "Lapp/tweakbox/extension/reddit/ChatReadActions;"
private const val SHEET = "Lcom/reddit/matrix/feature/chat/sheets/chatactions/ChatActionsBottomSheetScreen;"
private const val CLICK = "Lkotlin/jvm/functions/Function0;"

private object MessageSheetFingerprint : Fingerprint(
    definingClass = SHEET,
    parameters = listOf("L", "L", "L", "I"),
    returnType = "V",
)

private object DismissMessageFingerprint : Fingerprint(
    definingClass = SHEET.dropLast(1) + "\$onInitialize\$1\$1;",
    name = "invoke", returnType = "V",
    filters = listOf(methodCall(definingClass = "Lcom/reddit/screen/ComposeBottomSheetScreen;", returnType = "V")),
)

private object MessageActionsFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        literal(0x20699d57),
        methodCall(definingClass = "Lkotlin/collections/builders/ListBuilder;", name = "build"),
    ),
)

private object ReadSummaryFingerprint : Fingerprint(
    filters = listOf(string("RoomSummary(roomId="), fieldAccess(type = "Ljava/lang/String;", opcode = Opcode.IGET_OBJECT)),
)

private object UnreadBadgeFingerprint : Fingerprint(
    parameters = listOf("L", "Z", "L", "L", "I"), returnType = "V",
    filters = listOf(literal(-1378474063), fieldAccess(opcode = Opcode.IGET_OBJECT), fieldAccess(opcode = Opcode.IGET_BOOLEAN)),
)

private object MessageDividerFingerprint : Fingerprint(
    strings = listOf("com.reddit.persistent_messaging_settings"),
    filters = listOf(
        literal(0x646bef9b),
        methodCall(parameters = listOf("I"), returnType = "V"),
        fieldAccess(type = TIMELINE_EVENT, opcode = Opcode.IGET_OBJECT),
        literal(0x646ce92b),
        methodCall(parameters = listOf("I"), returnType = "V"),
        methodCall(parameters = listOf("L", "L", "I"), returnType = "V"),
    ),
)

private object IncomingReadFingerprint : Fingerprint(
    parameters = listOf("Lorg/matrix/android/sdk/internal/database/RoomSessionDatabase;", "Ljava/lang/String;", "Ljava/util/Map;", "Z", "L"),
    strings = listOf("m.read", "thread_id"),
)

internal fun installReadActions(message: String) {
    IncomingReadFingerprint.method.addInstruction(0, "invoke-static/range {p2 .. p2}, $MARKS->received(Ljava/lang/String;)V")
    MessageSheetFingerprint.method.addInstruction(0,
        "invoke-static/range {p0 .. p0}, $MARKS->sheet(Ljava/lang/Object;)V")
    val close = (DismissMessageFingerprint.match().instructionMatches.single().instruction as ReferenceInstruction).reference
    replaceBridge(MARKS, "dismiss", 0) {
        """
            check-cast p0, $SHEET
            invoke-virtual {p0}, $close
            return-void
        """
    }
    val menu = MessageActionsFingerprint.match()
    check(menu.method.parameterTypes.first().toString() == message)
    val ctor = menu.method.implementation!!.instructions.filterIsInstance<ReferenceInstruction>()
        .map { it.reference }.filterIsInstance<MethodReference>().distinct().single {
            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString).let { args ->
                args.size == 5 && args[1] == "I" && args[2] == CLICK && args.last() == "I"
            }
        }
    val icon = ctor.parameterTypes.first()
    val iconCtor = Fingerprint(definingClass = icon.toString(), name = "<init>", parameters = listOf("J", "I", "Z")).originalMethod
    replaceBridge(MARKS, "action", 7) {
        """
            new-instance v1, $icon
            const-wide v2, 0x1400000014L
            const/4 v4, 0x1
            invoke-direct {v1, v2, v3, p0, v4}, $iconCtor
            new-instance v0, ${ctor.definingClass}
            move v2, p1
            move-object v3, p2
            const/4 v4, 0x0
            const/16 v5, 0x18
            invoke-direct/range {v0 .. v5}, $ctor
            return-object v0
        """
    }
    val build = menu.instructionMatches.last()
    val list = build.instruction.registersUsed.first()
    val scratch = menu.method.findFreeRegister(build.index)
    menu.method.addInstructions(build.index, """
        move-object/from16 v$scratch, p0
        invoke-static {v$list, v$scratch}, $MARKS->insert(Ljava/util/List;Ljava/lang/Object;)V
    """)
    val badge = UnreadBadgeFingerprint.match()
    val room = badge.instructionMatches[1].fieldReference
    val flag = badge.instructionMatches.last()
    val value = (flag.instruction as TwoRegisterInstruction).registerA
    val id = ReadSummaryFingerprint.match().instructionMatches.last().fieldReference
    check(room.type == id.definingClass)
    replaceBridge(MARKS, "roomId", 0) {
        """
            check-cast p0, ${room.definingClass}
            iget-object p0, p0, $room
            iget-object p0, p0, $id
            return-object p0
        """
    }
    val temp = badge.method.findFreeRegister(flag.index + 1)
    badge.method.addInstructions(flag.index + 1, """
        move-object/from16 v$temp, p0
        invoke-static {v$temp, v$value}, $MARKS->unread(Ljava/lang/Object;Z)Z
        move-result v$value
    """)
    // At the start of Reddit's message column, after its optional day separator.
    // Keep the original username, timestamp and native unread branches untouched.
    val column = MessageDividerFingerprint.match()
    check(column.method.parameterTypes.first().toString() == message)
    val steps = column.instructionMatches
    val divider = (steps[5].instruction as ReferenceInstruction).reference as MethodReference
    check(divider.definingClass == column.method.definingClass)
    replaceBridge(MARKS, "divider", 2) {
        """
            check-cast p0, ${divider.parameterTypes[1]}
            const/4 v0, 0x0
            const/4 v1, 0x0
            invoke-static {v0, p0, v1}, $divider
            return-void
        """
    }
    val end = steps[4]
    val composer = end.instruction.registersUsed.first()
    val tempRow = column.method.findFreeRegister(end.index + 1)
    column.method.addInstructions(end.index + 1, """
        move-object/from16 v$tempRow, p0
        invoke-static {v$tempRow, v$composer}, $MARKS->footer(Ljava/lang/Object;Ljava/lang/Object;)V
    """)
    val event = (steps[2].instruction as TwoRegisterInstruction).registerB
    val start = steps[1].instruction.registersUsed.first()
    column.method.addInstruction(steps[2].index,
        "invoke-static {v$event, v$start}, $MARKS->before(Ljava/lang/Object;Ljava/lang/Object;)V")
}
