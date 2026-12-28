// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.messenger

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val CHAT = "Lapp/zaxor/extension/messenger/MessengerChat;"
private const val THREAD_KEY = "Lcom/facebook/messaging/model/threadkey/ThreadKey;"
private const val CONTEXT = "Landroid/content/Context;"
private const val STRING = "Ljava/lang/String;"
private const val UNSENT_EVENT = "com.facebook.xapp.messaging.threadview.messagelist.event.OnUnsentMessageDetected"

private fun fail(message: String): Nothing = throw PatchException("Messenger 348119500: $message")

private fun Method.strings() = implementation?.instructions
    ?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.orEmpty()

private fun Method.rowCalls(returns: String) = implementation!!.instructions.toList().withIndex().mapNotNull { (index, i) ->
    val ref = (i as? ReferenceInstruction)?.reference as? MethodReference
    if (ref != null && i.opcode.name.startsWith("invoke-interface") && ref.returnType == returns &&
        ref.parameterTypes.map { it.toString() } == listOf("I")
    ) index to ref else null
}

private fun Method.indexOfString(value: String) = implementation!!.instructions.indexOfFirst {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == value
}

val messengerShowUnsentPatch = patch(
    name = "Messenger Show Unsent Messages",
    description = "Keep the text of messages shown in a chat, and show it again if the sender unsends it. Only text seen on screen before the unsend is kept, unencrypted in app-private storage.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Chat")
    dependsOn(messengerSettingsPatch)
    execute {
        var describer: Method? = null
        var marshaller: Method? = null
        classDefForEach { cls ->
            for (method in cls.methods) {
                val strings = method.strings()
                if (strings.containsAll(listOf("isUnsent", "hasText", "isPlaceholder"))) {
                    if (describer != null) fail("expected one message row describer")
                    describer = method
                }
                if (marshaller == null && "Unable to marshall message with id %s" in strings) marshaller = method
            }
        }
        val rows = describer ?: fail("message row describer not found")
        val unsentAt = rows.indexOfString("isUnsent")
        val unsent = rows.rowCalls("Z").firstOrNull { it.first > unsentAt }?.second ?: fail("unsent getter not found")
        val rowType = unsent.definingClass
        val textAt = rows.indexOfString("hasText")
        val text = rows.rowCalls(STRING).lastOrNull { it.first < textAt && it.second.definingClass == rowType }?.second
            ?: fail("text getter not found")
        val byId = marshaller ?: fail("message marshaller not found")
        val idAt = byId.indexOfString("Unable to marshall message with id %s")
        val id = byId.rowCalls(STRING).lastOrNull { it.first < idAt && it.second.definingClass == rowType }?.second
            ?: fail("message ID getter not found")

        val implementers = mutableListOf<String>()
        classDefForEach { if (rowType in it.interfaces) implementers.add(it.type) }
        var texts = 0
        var flags = 0
        val idColumns = mutableSetOf<Int>()
        val unsentColumns = mutableSetOf<Int>()
        for (type in implementers) {
            for (method in mutableClassDefBy(type).methods) {
                if (method.implementation == null || method.parameterTypes.map { it.toString() } != listOf("I")) continue
                val literals = method.instructions.mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }
                if (method.name == id.name && method.returnType == STRING) idColumns.addAll(literals)
                val call = when {
                    method.name == text.name && method.returnType == STRING ->
                        "$CHAT->text(Ljava/lang/Object;I$STRING)$STRING" to "move-result-object"
                    method.name == unsent.name && method.returnType == "Z" -> {
                        unsentColumns.addAll(literals)
                        "$CHAT->unsent(Ljava/lang/Object;IZ)Z" to "move-result"
                    }
                    else -> continue
                }
                val registers = method.implementation!!.registerCount
                if (registers > 16) fail("row getter uses too many registers")
                // p0 and p1 are passed on at the exit, so nothing may have overwritten them.
                val overwritesRegister = method.instructions.any {
                    it.opcode.setsRegister() && (it as OneRegisterInstruction).registerA.let { written ->
                        written >= registers - 2 || (it.opcode.setsWideRegister() && written + 1 >= registers - 2)
                    }
                }
                if (overwritesRegister) fail("row getter ${type}->${method.name} overwrites a parameter")
                val returns = method.instructions.withIndex()
                    .filter { it.value.opcode == Opcode.RETURN || it.value.opcode == Opcode.RETURN_OBJECT }
                val exit = returns.singleOrNull() ?: fail("row getter ${type}->${method.name}: expected one return")
                val value = (exit.value as OneRegisterInstruction).registerA
                method.addInstructions(exit.index, "invoke-static {p0, p1, v$value}, ${call.first}\n${call.second} v$value")
                if (method.returnType == "Z") flags++ else texts++
            }
        }
        // The extension reads these two columns itself.
        if (idColumns != setOf(19) || unsentColumns != setOf(14)) fail("row columns moved: id=$idColumns unsent=$unsentColumns")
        if (texts == 0 || flags == 0) fail("no row getters patched")
    }
}

val messengerChatLockPatch = patch(
    name = "Messenger Lock Chats",
    description = "Ask for the screen lock before showing chats you locked from Messenger Patches. Their notifications still show the message.",
    default = false,
) {
    compatibleWith(messenger)
    category("Messenger · Chat")
    dependsOn(messengerSettingsPatch)
    execute {
        val screens = mutableListOf<Method>()
        classDefForEach { cls ->
            for (method in cls.methods) {
                val parameters = method.parameterTypes.map { it.toString() }
                if (method.name != "<init>" || THREAD_KEY !in parameters || parameters.firstOrNull() != CONTEXT) continue
                if (UNSENT_EVENT in method.strings()) screens.add(method)
            }
        }
        val screen = screens.singleOrNull() ?: fail("expected one conversation screen constructor, found ${screens.size}")
        val parameters = screen.parameterTypes.map { it.toString() }
        if (parameters.any { it == "J" || it == "D" }) fail("conversation screen: unexpected wide parameter")
        val key = parameters.indexOf(THREAD_KEY) + 1
        mutableClassDefBy(screen.definingClass).methods
            .single { it.name == "<init>" && it.parameterTypes.map { type -> type.toString() } == parameters }
            .addInstructions(
                0,
                """
                invoke-static/range {p1 .. p1}, $CHAT->screen($CONTEXT)V
                invoke-static/range {p$key .. p$key}, $CHAT->opened(Ljava/lang/Object;)V
                """,
            )
    }
}
