package hooman.morphe.patches.swiftkey.clipboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility

private const val ORDER = "Lapp/morphe/extension/swiftkey/PinnedClipboardOrder;"
private const val CLIP = "Lu90/v;"
private const val MODEL = "Lu90/o;"
private const val LOADER = "Lu90/l;"
private const val STORE = "Lu90/x;"
private const val ITEMS = "$STORE->a:Ljava/util/ArrayList;"
private const val ADD = "$STORE->a(I${CLIP})Z"
private const val LISTENER = "Lu90/j;"
private const val ADAPTER = "Lv90/f;"
private const val CHANGE = "$LISTENER->a(I)V"
private const val INSERT = "$LISTENER->h(I)V"
private const val MOVE = "$MODEL->e(IIZLpz/p0;)V"

private fun method(owner: String, name: String, type: String, vararg params: String) =
    Fingerprint(definingClass = owner, name = name, returnType = type, parameters = params.toList())

private fun MutableMethod.verifySize(registers: Int, size: Int) {
    if (implementation?.registerCount != registers || instructions.size != size)
        throw PatchException("SwiftKey clipboard instructions changed in $this")
}

private fun MutableMethod.verifyCall(index: Int, reference: String, vararg registers: Int) {
    val instruction = instructions[index]
    val call = instruction as? FiveRegisterInstruction
    if (call == null || (instruction as? ReferenceInstruction)?.reference?.toString() != reference ||
        call.registerCount != registers.size ||
        listOf(call.registerC, call.registerD, call.registerE, call.registerF, call.registerG)
            .take(registers.size) != registers.toList()
    ) throw PatchException("Unexpected clipboard call at $this#$index")
}

private fun MutableMethod.verifyInstruction(index: Int, opcode: Opcode, reference: String? = null) {
    val instruction = instructions[index]
    if (instruction.opcode != opcode ||
        (reference != null && (instruction as? ReferenceInstruction)?.reference?.toString() != reference)
    ) throw PatchException("Unexpected clipboard instruction at $this#$index")
}

@Suppress("unused")
val keepPinnedClipboardOnTopPatch = bytecodePatch(
    name = "Keep pinned clipboard items at top",
    description = "Keeps pinned clips above new copies in SwiftKey's clipboard. " +
        "You can still reorder clips within each group. Works independently of unlimited history.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)
    extendWith("extensions/swiftkey.mpe")
    execute {
        val add = method(MODEL, "a", "V", CLIP, "Lpz/p0;").method
        val move = method(MODEL, "e", "V", "I", "I", "Z", "Lpz/p0;").method
        val toggle = method(MODEL, "g", "V", "J").method
        val load = method(LOADER, "a", "V").method
        val cloudInsert = method("Lq90/i;", "h", "V", "I").method
        val cloudMerge = method("Lca0/c;", "invokeSuspend", "Ljava/lang/Object;", "Ljava/lang/Object;").method
        val adapter = mutableClassDefBy(ADAPTER)
        val tips = adapter.methods.single { it.name == "<init>" }
        val displayMove = method(ADAPTER, "i", "V", "I", "Z", "I").method
        val displayInsert = method(ADAPTER, "h", "V", "I").method
        val drag = method("Lv90/b;", "n", "Z", "Landroidx/recyclerview/widget/RecyclerView;",
            "Lra/p2;", "Lra/p2;").method

        add.verifySize(15, 140)
        add.verifyCall(114, ADD, 5, 6, 13)
        add.verifyCall(125, INSERT, 1, 6)
        move.verifySize(9, 35)
        move.verifyCall(13, "Ljava/util/ArrayList;->get(I)Ljava/lang/Object;", 1, 5)
        move.verifyCall(18, ADD, 0, 6, 1)
        toggle.verifySize(9, 46)
        toggle.verifyInstruction(15, Opcode.IPUT_BOOLEAN, "$CLIP->h:Z")
        toggle.verifyInstruction(24, Opcode.IF_NEZ)
        toggle.verifyCall(26, MOVE, 6, 8, 1, 3, 0)
        toggle.verifyInstruction(36, Opcode.IF_NEZ)
        toggle.verifyInstruction(37, Opcode.MOVE)
        toggle.verifyInstruction(38, Opcode.GOTO)
        toggle.verifyInstruction(39, Opcode.MOVE)
        toggle.verifyCall(40, CHANGE, 4, 5)
        load.verifySize(8, 120)
        load.verifyCall(101, ADD, 0, 4, 5)
        load.verifyInstruction(105, Opcode.IPUT_BOOLEAN, "$LOADER->b:Z")
        cloudInsert.verifySize(13, 40)
        cloudInsert.verifyInstruction(3, Opcode.IF_NEZ)
        cloudInsert.verifyInstruction(4, Opcode.CONST_4)
        cloudInsert.verifyCall(6, "$MODEL->c(I)$CLIP", 9, 12)
        cloudMerge.verifySize(7, 141)
        cloudMerge.verifyCall(96, "$MODEL->f($CLIP)V", 1, 2)
        cloudMerge.verifyInstruction(101, Opcode.INVOKE_INTERFACE, "Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;")
        cloudMerge.verifyCall(133, CHANGE, 3, 0)
        tips.verifySize(39, 127)
        tips.verifyCall(106, ADD, 9, 8, 10)
        tips.verifyCall(116, INSERT, 10, 8)
        drag.verifySize(6, 17)
        drag.verifyInstruction(6, Opcode.IPUT, "Lv90/b;->j:I")
        drag.verifyCall(14, MOVE, 0, 3, 4, 1, 5)

        val pinFlag = mutableClassDefBy(ORDER).methods.single { it.name == "isPinned" }
            .addFreeRegisters(1).first
        pinFlag.removeInstructions(0, pinFlag.instructions.size)
        pinFlag.addInstructions(0, """
            check-cast p0, $CLIP
            iget-boolean v0, p0, $CLIP->h:Z
            return v0
        """.trimIndent())

        // New pins go to zero. New ordinary clips go immediately below the pins.
        // Keep the actual insertion index in the register used by listeners.
        add.addInstructionsWithLabels(114, """
            iget-boolean v0, v13, $CLIP->h:Z
            if-nez v0, :insert
            iget-object v0, v5, $ITEMS
            invoke-static {v0}, $ORDER->firstUnpinned(Ljava/util/List;)I
            move-result v6
        """.trimIndent(), ExternalLabel("insert", add.getInstruction(114)))

        // Load old histories in their stored order, then stably group once before
        // making the populated model available to the views.
        load.addInstructions(105, """
            iget-object v3, v7, $LOADER->a:$STORE
            iget-object v3, v3, $ITEMS
            invoke-static {v3}, $ORDER->group(Ljava/util/List;)V
        """.trimIndent())

        // Once the flag is cleared, the number of remaining pins is the
        // destination. The native move reports matching old and new positions.
        toggle.replaceInstruction(39, "move v5, v1")
        toggle.replaceInstruction(38, "nop")
        toggle.replaceInstruction(37, "nop")
        toggle.replaceInstruction(36, "nop")
        toggle.replaceInstruction(24, "nop")
        toggle.addInstructionsWithLabels(24, """
            if-eqz v2, :move_clip
            iget-object v3, v6, $MODEL->e:$LOADER
            iget-object v3, v3, $LOADER->a:$STORE
            iget-object v3, v3, $ITEMS
            invoke-static {v3}, $ORDER->pinCount(Ljava/util/List;)I
            move-result v1
        """.trimIndent(), ExternalLabel("move_clip", toggle.getInstruction(25)))

        // Drag and accessibility moves can reorder a group, but only pin/unpin
        // (v7) can cross its boundary. Validate before mutating the list.
        move.addInstructionsWithLabels(13, """
            if-nez v7, :get_clip
            invoke-static {v1, v5, v6}, $ORDER->canMove(Ljava/util/List;II)Z
            move-result v2
            if-eqz v2, :ignore_move
        """.trimIndent(), ExternalLabel("get_clip", move.getInstruction(13)),
            ExternalLabel("ignore_move", move.getInstruction(34)))

        drag.replaceInstruction(6, "nop")
        drag.addInstructions(12, "iput v4, v2, Lv90/b;->j:I")
        drag.addInstructionsWithLabels(12, """
            iget-object v1, v0, $MODEL->e:$LOADER
            iget-object v1, v1, $LOADER->a:$STORE
            iget-object v1, v1, $ITEMS
            invoke-static {v1, v3, v4}, $ORDER->canMove(Ljava/util/List;II)Z
            move-result v1
            if-nez v1, :accept
            const/4 v1, 0x0
            return v1
        """.trimIndent(), ExternalLabel("accept", drag.getInstruction(12)))

        // The stock cloud uploader assumes newly copied clips always arrive at
        // index zero. Use the actual insertion index and keep its origin check.
        cloudInsert.replaceInstruction(4, "nop")
        cloudInsert.replaceInstruction(3, "nop")

        // Cloud merges can change pin flags in place. Regroup after their normal
        // insertion notifications, then refresh adapters instead of sending a
        // one-row update for a change that can reorder the whole clipboard.
        cloudMerge.addInstructionsWithLabels(133, """
            instance-of v4, v3, $ADAPTER
            if-eqz v4, :notify_listener
            check-cast v3, $ADAPTER
            iget-object v4, v3, $ADAPTER->t:Ljava/util/ArrayList;
            invoke-static {v4}, $ORDER->group(Ljava/util/List;)V
            invoke-virtual {v3}, $ADAPTER->n()V
            goto :next_listener
        """.trimIndent(), ExternalLabel("notify_listener", cloudMerge.getInstruction(133)),
            ExternalLabel("next_listener", cloudMerge.getInstruction(134)))
        cloudMerge.addInstructions(101, """
            iget-object v2, v1, $MODEL->e:$LOADER
            iget-object v2, v2, $LOADER->a:$STORE
            iget-object v2, v2, $ITEMS
            invoke-static {v2}, $ORDER->group(Ljava/util/List;)V
        """.trimIndent())

        // Built-in tips use a separate insertion path. Offset both the insert
        // and the UI notification by the number of pins, leaving their loop
        // counter intact.
        tips.replaceInstruction(116, "invoke-interface {v10, v11}, $INSERT")
        tips.replaceInstruction(106, "invoke-virtual {v9, v11, v10}, $ADD")
        tips.addInstructions(106, """
            iget-object v11, v9, $ITEMS
            invoke-static {v11}, $ORDER->firstUnpinned(Ljava/util/List;)I
            move-result v11
            add-int/2addr v11, v8
        """.trimIndent())

        // Search results are a separate list of the same clip objects. A model
        // index can be outside that list, so refresh its pinned grouping instead.
        fun refreshFiltered(method: MutableMethod) {
            val hook = """
                iget-boolean v0, p0, $ADAPTER->u:Z
                if-eqz v0, :normal
                iget-object v0, p0, $ADAPTER->t:Ljava/util/ArrayList;
                invoke-static {v0}, $ORDER->group(Ljava/util/List;)V
                invoke-virtual {p0}, $ADAPTER->n()V
                return-void
            """.trimIndent()
            method.addInstructionsWithLabels(0, hook, ExternalLabel("normal", method.getInstruction(0)))
        }
        refreshFiltered(displayMove.addFreeRegisters(1).first)
        refreshFiltered(displayInsert.addFreeRegisters(1).first)
        if (adapter.methods.any { it.name == "a" && it.parameterTypes == listOf("I") })
            throw PatchException("SwiftKey already overrides the clipboard row update")
        val displayChange = MutableMethod(ImmutableMethod(
            ADAPTER, "a", listOf(ImmutableMethodParameter("I", emptySet(), null)), "V",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, emptySet(), emptySet(),
            ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList()),
        ))
        displayChange.addInstructions(0, """
            invoke-super {p0, p1}, Lra/p1;->a(I)V
            return-void
        """.trimIndent())
        refreshFiltered(displayChange)
        adapter.methods.add(displayChange)
    }
}
