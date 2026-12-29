// SPDX-License-Identifier: GPL-3.0-or-later
package app.mypatches.patches.x.post

import app.mypatches.patches.shared.Constants.COMPATIBILITY_X
import app.mypatches.patches.shared.Constants.X_EXTENSION
import app.mypatches.patches.x.settings.includeInSettings
import app.mypatches.patches.x.settings.settingsPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS = "Lapp/mypatches/extension/x/ViewCount;"

/** X's switch that drops the view count from post action rows in favor of the Grok button. */
private const val GROK_REPLACES_VIEWS = "android_grok_replaces_view_count_enabled"

private object GrokReplacesViewCountFingerprint : Fingerprint(
    filters = listOf(string(GROK_REPLACES_VIEWS)),
)

/** `sget-object <InlineActionType>.<name>`; X keeps the enum's constant names. */
private fun Method.usesEnumConstant(name: String) =
    implementation?.instructions?.any {
        it.opcode == Opcode.SGET_OBJECT && it.getReference<FieldReference>()?.let { field ->
            field.name == name && field.type == field.definingClass
        } == true
    } == true

private fun isListAdd(reference: MethodReference?) =
    reference?.definingClass == "Ljava/util/ArrayList;" && reference.name == "add" && reference.returnType == "Z"

/**
 * X's action row builder, which copies the server's actions into the list to display:
 *
 *   for (entry in post.actions) {
 *       val type = entry.type
 *       ...
 *       if (dislikeReplacesViews && type == ViewCount)      // reply in a conversation, paid account
 *           result = Entry(if (isDownvoted) UndoDislike else Dislike)
 *       else if (grokReplacesViews && type == ViewCount)
 *           result = null
 *       ...
 *       if (result != null) list.add(result)
 *   }
 */
private object ActionRowBuilderFingerprint : Fingerprint(
    custom = { method, _ ->
        method.usesEnumConstant("ViewCount") &&
            method.usesEnumConstant("UndoDislike") &&
            method.usesEnumConstant("UndoRetweet") &&
            method.implementation!!.instructions.any { isListAdd(it.getReference<MethodReference>()) }
    },
)

@Suppress("unused")
val showViewCountPatch =
    patch(
        name = "Show view count",
        description = "Shows the view count below timeline posts and comments, where X replaces it with " +
            "the Grok or Dislike button.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_X)
        dependsOn(settingsPatch)
        extendWith(X_EXTENSION)

        execute {
            includeInSettings("showViewCount")

            // region Grok: read the switch as off while our setting is on

            GrokReplacesViewCountFingerprint.matchAll().forEach { match ->
                val method = match.method
                val instructions = method.instructions.toList()
                val keyIndex =
                    instructions.indexOfFirst { it.getReference<StringReference>()?.string == GROK_REPLACES_VIEWS }
                // repository.getBoolean/peekBoolean(key, false), right after the key and its default are loaded.
                val resultIndex =
                    (keyIndex + 1..minOf(keyIndex + 4, instructions.lastIndex - 1)).firstOrNull { index ->
                        instructions[index].getReference<MethodReference>()?.let {
                            it.returnType == "Z" &&
                                it.parameterTypes.map { type -> type.toString() } == listOf("Ljava/lang/String;", "Z")
                        } == true
                    }?.plus(1)
                if (resultIndex == null || instructions[resultIndex].opcode != Opcode.MOVE_RESULT) {
                    throw PatchException("X $GROK_REPLACES_VIEWS: unexpected read in $method")
                }
                val register = (instructions[resultIndex] as OneRegisterInstruction).registerA
                method.addInstructions(
                    resultIndex + 1,
                    """
                    invoke-static/range {v$register .. v$register}, $EXTENSION_CLASS->grokReplacesViewCount(Z)Z
                    move-result v$register
                    """.trimIndent(),
                )
            }

            // endregion

            // region Dislike: add the view count entry before the Dislike entry that replaces it

            val method = ActionRowBuilderFingerprint.method
            val instructions = method.instructions.toList()

            fun enumConstantAt(index: Int) =
                instructions[index].takeIf { it.opcode == Opcode.SGET_OBJECT }?.getReference<FieldReference>()?.name

            // if (type == ViewCount) whose branch creates the Dislike entry.
            val compareIndex =
                instructions.indices.filter { index ->
                    enumConstantAt(index) == "ViewCount" &&
                        instructions.getOrNull(index + 1)?.opcode == Opcode.IF_NE &&
                        (index + 2..minOf(index + 12, instructions.lastIndex)).any { enumConstantAt(it) == "UndoDislike" }
                }.singleOrNull()?.plus(1) ?: throw PatchException("X action row: Dislike replacement not found")

            val compare = instructions[compareIndex] as TwoRegisterInstruction
            val viewCountRegister = (instructions[compareIndex - 1] as OneRegisterInstruction).registerA
            val typeRegister = if (compare.registerA == viewCountRegister) compare.registerB else compare.registerA
            val enumType = instructions[compareIndex - 1].getReference<FieldReference>()!!.type

            // type = entry.type
            val entryRegister =
                instructions.take(compareIndex).lastOrNull {
                    it.opcode == Opcode.IGET_OBJECT &&
                        (it as TwoRegisterInstruction).registerA == typeRegister &&
                        it.getReference<FieldReference>()?.type == enumType
                }?.let { (it as TwoRegisterInstruction).registerB }
                    ?: throw PatchException("X action row: action entry not found")

            // list.add(result) at the end of the loop body.
            val add =
                instructions.drop(compareIndex).firstOrNull { isListAdd(it.getReference<MethodReference>()) }
                    as? FiveRegisterInstruction ?: throw PatchException("X action row: list.add not found")
            val listRegister = add.registerC

            if (entryRegister > 15 || listRegister > 15) {
                throw PatchException("X action row: registers v$listRegister, v$entryRegister exceed 4 bits")
            }
            method.addInstruction(
                compareIndex + 1,
                "invoke-static {v$listRegister, v$entryRegister}, " +
                    "$EXTENSION_CLASS->beforeDislike(Ljava/util/ArrayList;Ljava/lang/Object;)V",
            )

            // endregion
        }
    }
