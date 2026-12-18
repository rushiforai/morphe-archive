/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 *
 * Every Telegram request funnels through ConnectionsManager.sendRequestInternal,
 * which serializes the TL object and calls native_sendRequest. A four-instruction
 * gate at its start asks GhostMode whether the request should stay on the phone.
 *
 * The same patch also adds a native "GHOST MODE" section header and "Ghost mode"
 * switch row to Telegraph's Chat settings screen (org.telegram.ui.TelegraphSettingsChatActivity,
 * 13.4.6.2): row count i+94 -> i+96 (header b-2, switch b-1), adapter Lsta.getItemViewType
 * marks the header as type 0 (Lwz4), Lsta.onBindViewHolder binds both rows, and the click
 * handler k1 toggles the setting through GhostMode.toggle(Context).
 */
package app.morphe.patches.telegraph

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegraph.signature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CONNECTIONS_MANAGER = "Lorg/telegram/tgnet/ConnectionsManager;"
private const val GHOST_MODE = "Lapp/morphe/extension/telegraph/ghost/GhostMode;"
private const val GHOST_MODE_DROP = "$GHOST_MODE->drop(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z"
private const val TELEGRAPH_CHAT_SETTINGS = "Lorg/telegram/ui/TelegraphSettingsChatActivity;"
private const val SETTINGS_ADAPTER = "Lsta;"
private const val SWITCH_CELL = "Lvva;"
private const val SECTION_HEADER_CELL = "Lwz4;"

@Suppress("unused")
val ghostModePatch = bytecodePatch(
    name = "Ghost mode",
    description = "Hides your online status and keeps messages unread until you reply in the chat. " +
        "Adds an on/off switch in Settings > Chat.",
    default = true
) {
    compatibleWith(TelegraphCompatibility.TELEGRAPH)
    dependsOn(spoofSignaturePatch)
    extendWith("extensions/extension.mpe")

    val sendRequestInternalFingerprint = Fingerprint(
        definingClass = CONNECTIONS_MANAGER,
        name = "sendRequestInternal",
        returnType = "V",
        parameters = listOf(
            "Lorg/telegram/tgnet/TLObject;",
            "Lorg/telegram/tgnet/RequestDelegate;",
            "Lorg/telegram/tgnet/RequestDelegateTimestamp;",
            "Lorg/telegram/tgnet/QuickAckDelegate;",
            "Lorg/telegram/tgnet/WriteToSocketDelegate;",
            "I",
            "I",
            "I",
            "Z",
            "I",
        ),
        filters = listOf(
            methodCall(
                definingClass = "Lorg/telegram/tgnet/TLObject;",
                name = "serializeToStream",
            ),
            methodCall(
                definingClass = CONNECTIONS_MANAGER,
                name = "native_sendRequest",
            ),
        ),
    )

    // Telegraph Settings > Chat screen (13.4.6.2)
    val chatSettingsCreateFingerprint = Fingerprint(
        definingClass = TELEGRAPH_CHAT_SETTINGS,
        name = "onFragmentCreate",
        returnType = "Z",
        parameters = emptyList(),
    )
    val chatSettingsAdapterFingerprint = Fingerprint(
        definingClass = SETTINGS_ADAPTER,
        name = "onBindViewHolder",
        returnType = "V",
        parameters = listOf("Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;", "I"),
    )
    val chatSettingsTypeFingerprint = Fingerprint(
        definingClass = SETTINGS_ADAPTER,
        name = "getItemViewType",
        returnType = "I",
        parameters = listOf("I"),
    )
    val chatSettingsClickFingerprint = Fingerprint(
        definingClass = TELEGRAPH_CHAT_SETTINGS,
        name = "k1",
        returnType = "V",
        parameters = listOf("Landroid/content/Context;", "Landroid/view/View;", "I"),
    )

    fun isCall(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction,
               owner: String, name: String): Boolean {
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        return reference?.definingClass == owner && reference.name == name
    }

    execute {
        // Fail early if the extension was not merged.
        mutableClassDefBy(GHOST_MODE)

        val method = sendRequestInternalFingerprint.method
        if (AccessFlags.STATIC.isSet(method.accessFlags)) {
            throw PatchException("ConnectionsManager.sendRequestInternal must be an instance method")
        }
        val implementation = method.implementation
            ?: throw PatchException("ConnectionsManager.sendRequestInternal has no implementation")

        // The gate writes v0 and passes p0..p2. Require a real local register so v0
        // cannot alias the manager/request/callback parameter registers.
        val parameterRegisters = 1 + method.parameterTypes.sumOf { parameter ->
            if (parameter.toString() == "J" || parameter.toString() == "D") 2 else 1
        }
        if (implementation.registerCount - parameterRegisters < 1) {
            throw PatchException("ConnectionsManager.sendRequestInternal has no local register for the gate")
        }

        // Idempotency: a second application must not stack gates, because the first
        // gate consumes the one-pass bypass and the second would drop the held read.
        val alreadyGated = implementation.instructions.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == GHOST_MODE && reference.name == "drop"
        }
        if (!alreadyGated) {
            val before = implementation.instructions.size
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range {p0 .. p2}, $GHOST_MODE_DROP
                    move-result v0
                    if-eqz v0, :ghost_send
                    return-void
                """,
                ExternalLabel("ghost_send", method.getInstruction(0)),
            )

            // Smali can silently drop an instruction it cannot build; require the whole gate.
            if (implementation.instructions.size - before != 4) {
                throw PatchException("Ghost mode request gate did not compile whole")
            }
        }

        // --- In-app switch row in Settings > Chat ---

        // 1. Grow the row list from i+94 to i+96: section header at b-2, switch at b-1.
        val create = chatSettingsCreateFingerprint.method
        val createInstructions = create.implementation?.instructions
            ?: throw PatchException("Telegraph chat settings onFragmentCreate has no implementation")
        var rowCountIndex = -1
        var rowCountLiteral = -1
        for (index in createInstructions.indices) {
            val instruction = createInstructions[index]
            if (instruction.opcode != Opcode.ADD_INT_LIT8) continue
            val literal = (instruction as? NarrowLiteralInstruction)?.narrowLiteral ?: continue
            if (literal !in 94..96) continue
            val next = createInstructions.getOrNull(index + 1)
            val field = (next as? ReferenceInstruction)?.reference as? FieldReference
            if (next?.opcode == Opcode.IPUT && field?.definingClass == TELEGRAPH_CHAT_SETTINGS && field.name == "b") {
                rowCountIndex = index
                rowCountLiteral = literal
                break
            }
        }
        if (rowCountIndex < 0) {
            throw PatchException("Telegraph chat settings row count (i+94) not found")
        }
        if (rowCountLiteral != 96) {
            val registers = create.getInstruction<TwoRegisterInstruction>(rowCountIndex)
            create.replaceInstruction(
                rowCountIndex,
                "add-int/lit8 v${registers.registerA}, v${registers.registerB}, 96",
            )
        }

        // 1b. Mark the header row (b-2) as view type 0 (section header cell).
        val typeMethod = chatSettingsTypeFingerprint.method
        val typeImplementation = typeMethod.implementation
            ?: throw PatchException("Telegraph chat settings adapter getItemViewType has no implementation")
        val typeAlreadyPatched = typeImplementation.instructions.take(4).any { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.IGET &&
                field?.definingClass == TELEGRAPH_CHAT_SETTINGS && field.name == "b"
        }
        if (!typeAlreadyPatched) {
            if (typeImplementation.registerCount < 3) {
                throw PatchException("Telegraph chat settings getItemViewType register count changed")
            }
            val originalFirst = typeMethod.getInstruction(0)
            val before = typeImplementation.instructions.size
            typeMethod.addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, $SETTINGS_ADAPTER->j:$TELEGRAPH_CHAT_SETTINGS
                    iget v0, v0, $TELEGRAPH_CHAT_SETTINGS->b:I
                    add-int/lit8 v0, v0, -2
                    if-ne p1, v0, :ghost_not_header
                    const/4 v0, 0x0
                    return v0
                """,
                ExternalLabel("ghost_not_header", originalFirst),
            )
            if (typeImplementation.instructions.size - before != 6) {
                throw PatchException("Ghost mode header view type did not compile whole")
            }
        }

        // 2. Bind the header row (b-2) and the switch row (b-1).
        val bind = chatSettingsAdapterFingerprint.method
        val bindImplementation = bind.implementation
            ?: throw PatchException("Telegraph chat settings adapter has no implementation")
        val bindAlreadyPatched = bindImplementation.instructions.any { isCall(it, GHOST_MODE, "isEnabled") }
        if (!bindAlreadyPatched) {
            if (bindImplementation.registerCount < 16) {
                throw PatchException("Telegraph chat settings adapter register count changed")
            }
            val originalFirst = bind.getInstruction(0)
            bind.addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, $SETTINGS_ADAPTER->j:$TELEGRAPH_CHAT_SETTINGS
                    iget v0, v0, $TELEGRAPH_CHAT_SETTINGS->b:I
                    add-int/lit8 v0, v0, -2
                    if-ne p2, v0, :ghost_not_header_row
                    iget-object v0, p1, Landroidx/recyclerview/widget/RecyclerView${'$'}ViewHolder;->itemView:Landroid/view/View;
                    check-cast v0, $SECTION_HEADER_CELL
                    const-string v1, "GHOST MODE"
                    invoke-virtual {v0, v1}, $SECTION_HEADER_CELL->setText(Ljava/lang/CharSequence;)V
                    return-void
                    :ghost_not_header_row
                    iget-object v0, p0, $SETTINGS_ADAPTER->j:$TELEGRAPH_CHAT_SETTINGS
                    iget v0, v0, $TELEGRAPH_CHAT_SETTINGS->b:I
                    add-int/lit8 v0, v0, -1
                    if-ne p2, v0, :ghost_not_row
                    iget-object v0, p1, Landroidx/recyclerview/widget/RecyclerView${'$'}ViewHolder;->itemView:Landroid/view/View;
                    check-cast v0, $SWITCH_CELL
                    iget-object v1, p0, $SETTINGS_ADAPTER->i:Landroid/content/Context;
                    invoke-static {v1}, $GHOST_MODE->isEnabled(Landroid/content/Context;)Z
                    move-result v3
                    const-string v1, "Ghost mode"
                    const-string v2, "Hide online status and keep messages unread until you reply in the chat."
                    const/4 v4, 0x1
                    const/4 v5, 0x1
                    invoke-virtual/range {v0 .. v5}, $SWITCH_CELL->h(Ljava/lang/String;Ljava/lang/String;ZZZ)V
                    return-void
                """,
                ExternalLabel("ghost_not_row", originalFirst),
            )
            val bindPatched = bind.implementation!!.instructions
            if (!bindPatched.any { isCall(it, GHOST_MODE, "isEnabled") } ||
                !bindPatched.any { isCall(it, SWITCH_CELL, "h") } ||
                !bindPatched.any { isCall(it, SECTION_HEADER_CELL, "setText") }) {
                throw PatchException("Ghost mode section header did not compile whole")
            }
        }

        // 3. Toggle the setting when the new row is clicked.
        val click = chatSettingsClickFingerprint.method
        val clickImplementation = click.implementation
            ?: throw PatchException("Telegraph chat settings click handler has no implementation")
        val clickAlreadyPatched = clickImplementation.instructions.any { isCall(it, GHOST_MODE, "toggle") }
        if (!clickAlreadyPatched) {
            if (clickImplementation.registerCount < 37 || clickImplementation.instructions.size <= 4) {
                throw PatchException("Telegraph chat settings click handler shape changed")
            }
            val originalAfterPrologue = click.getInstruction(4)
            click.addInstructionsWithLabels(
                4,
                """
                    iget v3, v0, $TELEGRAPH_CHAT_SETTINGS->b:I
                    add-int/lit8 v3, v3, -1
                    if-ne v2, v3, :ghost_click_stock
                    invoke-static {v1}, $GHOST_MODE->toggle(Landroid/content/Context;)Z
                    move-result v3
                    check-cast v7, $SWITCH_CELL
                    invoke-virtual {v7, v3}, $SWITCH_CELL->setChecked(Z)V
                    return-void
                """,
                ExternalLabel("ghost_click_stock", originalAfterPrologue),
            )
            val clickPatched = click.implementation!!.instructions
            if (!clickPatched.any { isCall(it, GHOST_MODE, "toggle") } ||
                !clickPatched.any { isCall(it, SWITCH_CELL, "setChecked") }) {
                throw PatchException("Ghost mode switch toggle did not compile whole")
            }
        }
    }
}
