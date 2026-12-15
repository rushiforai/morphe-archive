/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.DIM_READ_NOTIFICATIONS
import app.fakh.patches.shared.classesPrinting
import app.fakh.patches.shared.register
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val READ = "Lapp/fakh/extension/github/ReadNotifications;"

@Suppress("unused")
val dimReadNotificationsPatch = patch(
    name = "Dim read notifications",
    description = "Fades the text of notifications you have already read, as the website does.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Links and notifications")
    dependsOn(githubSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(DIM_READ_NOTIFICATIONS)
        val alpha = findAlpha()
        val modifier = alpha.returnType

        val item = classesPrinting("NotificationItemView(title=").singleOrNull()
            ?: throw PatchException("Notification item not found")
        // The flag is the boolean the model's toString prints after "isUnread=".
        val toString = item.methods.first { it.name == "toString" }
        val after = toString.instructions.indexOfFirst { it.string == ", isUnread=" }
        val unread = toString.instructions.drop(after + 1)
            .firstOrNull { it.opcode == Opcode.IGET_BOOLEAN }
            ?.let { (it as ReferenceInstruction).reference.toString() }
            ?: throw PatchException("Unread flag of a notification not found")

        // The row composable: it takes the item and builds the modifier its row is drawn with. Its two booleans are
        // whether it is selected and whether the list is selecting; the composables of its parts have none.
        val rows = mutableListOf<Target>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val types = method.parameterTypes.map(CharSequence::toString)
                if (AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                    types.lastOrNull() == "I" && item.type in types && types.count { it == "Z" } == 2 &&
                    method.paddedAt(modifier) != null
                ) {
                    rows += Target(classDef.type, method.signature)
                }
            }
        }
        val target = rows.singleOrNull() ?: throw PatchException("Notification row not found: $rows")
        val owner = mutableClassDefBy(target.type)
        val method = owner.methods.first { it.signature == target.signature }
        val padded = method.paddedAt(modifier)!!
        val register = (method.instructions[padded + 1] as OneRegisterInstruction).registerA
        val parameter = method.register(method.parameterTypes.map(CharSequence::toString).indexOf(item.type))

        owner.methods.add(
            ImmutableMethod(
                target.type,
                "fakhDimRead",
                listOf(ImmutableMethodParameter(modifier, null, null)),
                modifier,
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(2),
            ).toMutable().apply {
                addInstructions(0, "return-object p0")
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $READ->dims()Z
                        move-result v0
                        if-eqz v0, :keep
                        const v0, 0x3f19999a
                        invoke-static { p0, v0 }, ${alpha.definingClass}->${alpha.name}(${modifier}F)$modifier
                        move-result-object p0
                    """,
                    ExternalLabel("keep", getInstruction(0)),
                )
            },
        )
        // What follows the padding is drawn faded, and the row's own background is drawn before it.
        method.addInstructions(
            padded + 2,
            """
                invoke-static/range { v$register .. v$register }, ${target.type}->fakhDimRead($modifier)$modifier
                move-result-object v$register
            """,
        )
        method.addInstructions(
            0,
            """
                move-object/from16 v0, p$parameter
                iget-boolean v0, v0, $unread
                invoke-static { v0 }, $READ->unread(Z)V
            """,
        )
    }
}

/** The result of the last padding a row composable adds: the modifier its row is drawn with. */
private fun com.android.tools.smali.dexlib2.iface.Method.paddedAt(modifier: String) =
    instructions.indexOfLast { instruction ->
        instruction.method?.let { it.returnType == modifier && it.types == listOf(modifier, "F") } == true
    }.takeIf { it >= 0 && instructions.getOrNull(it + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT }
